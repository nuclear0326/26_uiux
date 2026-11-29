package timeescape.ui;

import java.awt.GraphicsEnvironment;
import java.awt.image.BufferedImage;
import java.awt.event.ActionEvent;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.*;

/** Deterministic EDT checks only: no native peer, window, clock wait, or audio device. */
public final class VerifySceneRepaint166 {
    static int checks;
    static void ok(boolean value,String message) { if(!value)throw new AssertionError(message); checks++; }
    static Object get(Object object,String name)throws Exception {
        Field field=object.getClass().getDeclaredField(name);field.setAccessible(true);return field.get(object);
    }
    static void call(Object object,String name)throws Exception {
        Method method=object.getClass().getDeclaredMethod(name);method.setAccessible(true);method.invoke(object);
    }
    static void paint(GameScenePanel scene) {
        var image=new BufferedImage(960,540,BufferedImage.TYPE_INT_RGB);
        var graphics=image.createGraphics();scene.paint(graphics);graphics.dispose();
    }
    static final class Counter extends RepaintManager {
        JComponent target;int requests;
        @Override public void addDirtyRegion(JComponent c,int x,int y,int w,int h) {
            if(c==target) requests++;
            // Headless manual painting; do not dispatch a native paint.
        }
    }
    public static void main(String[] args)throws Exception {
        ok(GraphicsEnvironment.isHeadless(),"headless required");
        SwingUtilities.invokeAndWait(()->{try {
            AtomicInteger requests=new AtomicInteger();
            SceneRepaintGate gate=new SceneRepaintGate(requests::incrementAndGet);
            for(int frame=0;frame<100;frame++) {
                for(int effect=0;effect<4;effect++)gate.request();
                ok(requests.get()==frame+1,"one request per pending frame");
                gate.frameStarted();
            }
            gate.request();gate.frameStarted();gate.request();
            ok(requests.get()==102,"detached/hidden invalidation permits fresh request");
            AtomicInteger attempts=new AtomicInteger();
            SceneRepaintGate retry=new SceneRepaintGate(()->{if(attempts.incrementAndGet()==1)throw new IllegalStateException();});
            try{retry.request();throw new AssertionError("exception expected");}catch(IllegalStateException expected){}
            retry.request();ok(attempts.get()==2,"failed repaint can retry");
            RepaintManager previous=RepaintManager.currentManager(null);Counter counter=new Counter();
            RepaintManager.setCurrentManager(counter);
            try {
                GameScenePanel scene=new GameScenePanel(id->{});scene.setSize(960,540);scene.restorePowered(true);
                counter.target=scene;SceneRepaintGate sceneGate=(SceneRepaintGate)get(scene,"effectRepaint");
                Timer hover=(Timer)get(scene,"hoverTimer");
                ok(((Timer)get(scene,"backgroundMotionTimer")).getDelay()==42,"background delay unchanged");
                ok(((Timer)get(scene,"weatherTimer")).getDelay()==33,"weather delay unchanged");
                ok(((Timer)get(scene,"lightingTimer")).getDelay()==33,"lighting delay unchanged");
                ok(hover.getDelay()==40,"highlight delay unchanged");
                scene.getActionMap().get("revealObjects").actionPerformed(new ActionEvent(scene,0,""));hover.stop();counter.requests=0;
                for(int tick=0;tick<5;tick++) for(var listener:hover.getActionListeners())listener.actionPerformed(new ActionEvent(hover,0,""));
                ok(counter.requests==1,"highlight requests merged");
                ok((float)get(scene,"revealContrast")==1f,"all highlight updates retained");
                ok(Math.abs((double)get(scene,"particlePhase")-.225)<1e-9,"particle ticks retained");
                call(scene,"updateLighting");ok(counter.requests==1,"lighting shares pending request");
                paint(scene);sceneGate.request();ok(counter.requests==2,"painting consumes pending frame");
                scene.repaint();ok(counter.requests==3,"direct input repaint remains immediate");
                scene.getActionMap().get("hideObjects").actionPerformed(new ActionEvent(scene,0,""));hover.stop();
                for(int tick=0;tick<6;tick++) for(var listener:hover.getActionListeners())listener.actionPerformed(new ActionEvent(hover,0,""));
                ok((float)get(scene,"revealContrast")==0f,"release finishes at original brightness");
                ok(!hover.isRunning(),"last highlight frame does not require a running timer");
                paint(scene);counter.requests=0;sceneGate.request();ok(counter.requests==1,"final frame acknowledgement does not stall");
                scene.setInputBlocked(true);double t=(double)get(scene,"backgroundMotionSeconds");call(scene,"updateBackgroundMotion");
                ok(t==(double)get(scene,"backgroundMotionSeconds"),"blocked background time unchanged");
                call(scene,"updateWeather");ok(!((Timer)get(scene,"weatherTimer")).isRunning(),"hidden weather stays stopped");
                scene.restorePowered(false);hover.stop();
            } finally {RepaintManager.setCurrentManager(previous);}
        } catch(Exception e){throw new RuntimeException(e);}});
        System.out.println("PASS "+checks+" checks. Controlled 100-frame burst: 400 requests -> 100; not an FPS benchmark.");
    }
}
