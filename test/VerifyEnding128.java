package timeescape.ui;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import timeescape.core.*;
import timeescape.puzzle.*;
import timeescape.system.*;

public final class VerifyEnding128 {
    static int checks;
    static void ok(boolean b,String m){if(!b)throw new AssertionError(m);checks++;}
    static <T>T edt(Callable<T> c)throws Exception{return VerifyController99.edt(c);}
    static <T>T waitFor(CompletableFuture<T> f)throws Exception{return f.get(10,TimeUnit.SECONDS);}
    static BufferedImage paint(EndingEchoPanel p,int w,int h){
        p.setSize(w,h);p.doLayout();BufferedImage im=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=im.createGraphics();p.printAll(g);g.dispose();return im;
    }
    static void click(EndingEchoPanel p,int button){p.dispatchEvent(new MouseEvent(p,MouseEvent.MOUSE_PRESSED,0,0,4,4,1,false,button));}
    static void drag(EndingEchoPanel p,int index,double value,boolean release){
        Rectangle r=p.sliderBounds(index);int y=(int)r.getCenterY(),x=r.x+(int)Math.round(value*r.width);
        p.dispatchEvent(new MouseEvent(p,MouseEvent.MOUSE_PRESSED,0,0,x,y,1,false,1));
        p.dispatchEvent(new MouseEvent(p,MouseEvent.MOUSE_DRAGGED,0,MouseEvent.BUTTON1_DOWN_MASK,x,y,0,false,0));
        if(release)p.dispatchEvent(new MouseEvent(p,MouseEvent.MOUSE_RELEASED,0,0,x,y,1,false,1));
    }
    static int alignControls(EndingEchoPanel p,boolean release){
        int last=0;
        for(int n=0;n<30&&!p.model.aligned();n++){last=n%2;drag(p,last,last==0?.72:.46,release);}
        ok(p.model.aligned(),"alternating real drags converge");return last;
    }
    static void solve(EndingEchoPanel p,AtomicLong time){
        alignControls(p,true);time.addAndGet(651_000_000L);p.advance();
    }
    static void modelChecks(){
        var m=new EndingEchoPuzzle();ok(!m.freeze(),"no completion at initial values");
        for(int i=0;i<3;i++)ok(Math.abs(m.weight(i)-(i==2?.12:.44))<1e-9,"initial future reduced to12 percent");
        m.setControl(0,.72);ok(m.matched(0)&&Math.abs(m.control(1)-.60)<1e-9&&!m.freeze(),"frequency moves phase by40 percent");
        m.setControl(1,.46);ok(!m.matched(0)&&Math.abs(m.control(0)-.643)<1e-9&&!m.freeze(),"phase disturbs previously matched frequency by55 percent");
        for(int n=0;n<20&&!m.aligned();n++)m.setControl(n%2,n%2==0?.72:.46);
        ok(m.aligned()&&m.freeze()&&!m.freeze()&&!m.skip(),"converge and freeze exactly once");
        for(int i=0;i<3;i++)ok(Math.hypot(m.offset(i,100)[0],m.offset(i,100)[1])==0,"locked layers stop moving");
        m.setControl(0,0);ok(m.aligned(),"completion locks controls");
        var cancelled=new EndingEchoPuzzle();cancelled.cancel();cancelled.setControl(0,.72);ok(cancelled.control(0)==.22&&cancelled.control(1)==.80&&!cancelled.freeze()&&!cancelled.skip(),"cancel rejects both mutations");
        var bounds=new EndingEchoPuzzle();bounds.setControl(0,Double.NaN);bounds.setControl(1,Double.POSITIVE_INFINITY);ok(bounds.control(0)==.22&&bounds.control(1)==.80,"nonfinite ignored");
        bounds.setControl(0,-2);double phase=bounds.control(1);bounds.setControl(0,-100);ok(bounds.control(0)==0&&bounds.control(1)==phase,"saturated movement does not keep changing peer");
        bounds.setControl(1,3);double frequency=bounds.control(0);bounds.setControl(1,10);ok(bounds.control(1)==1&&bounds.control(0)==frequency,"upper boundary uses actual delta only");
        var once=new EndingEchoPuzzle();var split=new EndingEchoPuzzle();once.setControl(0,.72);for(int n=1;n<=100;n++)split.setControl(0,.22+.50*n/100);
        ok(Math.abs(once.control(1)-split.control(1))<1e-9,"mouse sampling frequency cannot change coupling");
        for(int x=0;x<=10;x++)for(int y=0;y<=10;y++){
            var grid=new EndingEchoPuzzle();grid.setControl(0,x/10.);grid.setControl(1,y/10.);
            for(int n=0;n<30&&!grid.aligned();n++)grid.setControl(n%2,n%2==0?.72:.46);
            ok(grid.aligned(),"control extremes remain solvable");
        }
    }
    static void setValues(EndingEchoPuzzle m,double frequency,double phase)throws Exception{
        var f=EndingEchoPuzzle.class.getDeclaredField("values");f.setAccessible(true);double[] values=(double[])f.get(m);values[0]=frequency;values[1]=phase;
    }
    static void toleranceChecks()throws Exception{
        ok(EndingEchoPuzzle.MATCH_TOLERANCE==.015,"approved one and a half percent tolerance");
        for(int axis=0;axis<2;axis++)for(int sign:new int[]{-1,1}){
            var m=new EndingEchoPuzzle();double[] values={.72,.46};values[axis]+=sign*.015;
            setValues(m,values[0],values[1]);ok(m.aligned(),"inclusive tolerance boundary");
            values[axis]+=sign*.0001;setValues(m,values[0],values[1]);ok(!m.freeze(),"outside boundary rejected");
        }
        var near=new EndingEchoPuzzle();setValues(near,.734,.446);ok(near.aligned()&&near.freeze(),"old rejected offset now accepted");
        ok(near.control(0)==.72&&near.control(1)==.46,"completion still fixes exact target");
        var one=new EndingEchoPuzzle();setValues(one,.728,.48);ok(!one.freeze(),"both values must match");
    }
    static void panelChecks()throws Exception{
        GameFonts.installDefaults();BufferedImage[] images=EndingEchoPanel.loadImages();
        BufferedImage flat=new BufferedImage(1280,720,BufferedImage.TYPE_INT_RGB);Graphics2D fg=flat.createGraphics();fg.setColor(new Color(112,128,144));fg.fillRect(0,0,1280,720);fg.dispose();
        EndingEchoPanel clean=new EndingEchoPanel(()->{},()->0);clean.ready(new BufferedImage[]{flat,flat,flat});BufferedImage clear=paint(clean,1280,720);
        for(int x:new int[]{28,100,200,950,1070,1200})for(int y=10;y<60;y+=5)ok((clear.getRGB(x,y)&0xffffff)==0x708090,"upper background unobstructed");clean.cancel();
        AtomicLong time=new AtomicLong();AtomicInteger done=new AtomicInteger();
        EndingEchoPanel p=new EndingEchoPanel(done::incrementAndGet,time::get);
        click(p,1);p.skip();ok(done.get()==0,"loading rejects click and cheat");p.ready(images);paint(p,1280,720);
        time.set(10_000_000_000L);p.advance();click(p,1);ok(done.get()==0&&p.running(),"time and background clicks cannot solve");
        drag(p,0,.72,true);time.addAndGet(1_000_000_000L);p.advance();ok(done.get()==0&&p.model.matched(0),"frequency alone cannot finish");
        drag(p,1,.46,true);time.addAndGet(1_000_000_000L);p.advance();ok(done.get()==0&&!p.model.matched(0),"second control alone still cannot finish");
        int last=alignControls(p,false);time.addAndGet(2_000_000_000L);p.advance();ok(done.get()==0,"holding matched drag cannot finish");
        drag(p,last,p.model.control(last),true);time.addAndGet(649_000_000L);p.advance();ok(done.get()==0,"wait full stability interval");
        time.addAndGet(2_000_000L);p.advance();click(p,1);p.skip();ok(done.get()==1&&p.frozen()&&p.holdRemainingMillis()==3000,"one completion after stable release");
        time.addAndGet(1_400_000_000L);p.advance();BufferedImage frozen=paint(p,1280,720);ok(!p.running(),"timer stops after controls fade");
        time.addAndGet(100_000_000_000L);p.advance();BufferedImage still=paint(p,1280,720);
        ok(Arrays.equals(frozen.getRGB(0,0,1280,720,null,0,1280),still.getRGB(0,0,1280,720,null,0,1280)),"final pixels remain stable");
        for(int[] size:new int[][]{{1020,650},{1920,1080},{1600,900},{1800,750}}){
            paint(p,size[0],size[1]);ok(new Rectangle(0,0,size[0],size[1]).contains(p.sliderBounds(1)),"scaled controls remain in viewport");
        }
        p.cancel();ok(!p.running(),"cancel stops timer");
        EndingEchoPanel late=new EndingEchoPanel(done::incrementAndGet,time::get);late.cancel();late.ready(images);click(late,1);late.skip();ok(done.get()==1&&!late.running(),"late load cannot reopen cancelled puzzle");
        EndingEchoPanel skip=new EndingEchoPanel(done::incrementAndGet,time::get);skip.ready(images);skip.skip();skip.skip();ok(done.get()==2&&skip.frozen(),"cheat uses same completion once");skip.cancel();
        EndingEchoPanel removed=new EndingEchoPanel(done::incrementAndGet,time::get);removed.ready(images);removed.removeNotify();removed.skip();ok(!removed.running()&&done.get()==2,"remove releases timer and stale callbacks");
        EndingEchoPanel paused=new EndingEchoPanel(done::incrementAndGet,time::get);paused.ready(images);paint(paused,1020,650);alignControls(paused,true);paused.pauseInteraction();time.addAndGet(2_000_000_000L);paused.advance();ok(done.get()==2,"deactivated game cannot auto-complete");paused.resumeInteraction();paused.advance();time.addAndGet(651_000_000L);paused.advance();ok(done.get()==3,"reactivation restarts full stability wait");paused.cancel();
        JInternalFrame host=new JInternalFrame();EndingEchoPanel cover=new EndingEchoPanel(()->{});host.setGlassPane(cover);cover.setVisible(true);
        ok(EndingDialog.backgroundRoot(host)==cover,"ending notice uses fullscreen scene");cover.setVisible(false);ok(EndingDialog.backgroundRoot(host)==host.getContentPane(),"legacy ending uses ordinary background");cover.cancel();
    }
    static GameState ready(){
        GameState s=VerifyClock125.ready();s.complete("PZ023");timeescape.testutil.ExpandedProgress.future(s);
        s.complete("PZ024");s.complete("PZ030");s.complete("PZ025");s.complete("PZ031");return s;
    }
    static void progression()throws Exception{
        Path dir=Files.createTempDirectory("ending128-");SaveSlots disk=new SaveSlots(dir,ProgressCatalog.standard());GameState before=ready();disk.saveManual(SaveSlots.Slot.ONE,before.snapshot());
        GameSession session=edt(()->new GameSession(dir));VerifyController99.View view=new VerifyController99.View();
        AtomicBoolean cancel=new AtomicBoolean(true),stale=new AtomicBoolean(false);AtomicInteger launches=new AtomicInteger();
        GameController controller=edt(()->new GameController(view,session,Map.of("future_socket",step->{
            launches.incrementAndGet();if(stale.get()){session.startNew();return PuzzleResult.SOLVED;}
            if(cancel.get())return PuzzleResult.CANCELLED;
            AtomicLong time=new AtomicLong();AtomicBoolean solved=new AtomicBoolean();
            EndingEchoPanel p=new EndingEchoPanel(()->solved.set(true),time::get);p.ready(EndingEchoPanel.loadImages());
            paint(p,1120,630);click(p,1);ok(!solved.get()&&session.state().has("CORE_ASSEMBLY")&&!session.state().done("PZ026"),"premature click no consumption or ending");
            solve(p,time);p.cancel();
            return PuzzleResult.from(solved.get());
        }),()->CompletableFuture.completedFuture(null),()->{}));
        try{
            ok(waitFor(edt(()->controller.loadSlot(SaveSlots.Slot.ONE))),"pre-final old save loads");waitFor(edt(controller::summaries));
            GameState.Snapshot initial=session.state().snapshot();edt(()->{controller.sceneClicked("FUTURE_CORE");return null;});
            ok(session.state().snapshot().equals(initial)&&view.ends==0,"cancel preserves all progress");
            int refreshes=view.refreshes;cancel.set(false);edt(()->{controller.sceneClicked("FUTURE_CORE");return null;});
            ok(session.state().done("PZ026")&&session.state().done("ACT_INSTALL")&&session.state().done("ACT_ESCAPE")&&session.state().isEscaped(),"real controller commits final chain after synchronization");
            ok(!session.state().has("CORE_ASSEMBLY")&&!session.state().isItemUnread("CORE_ASSEMBLY")&&session.state().flag("core_inserted")&&session.state().isCoreInstalled(),"single consumption and all legacy flags");
            ok(view.ends==1&&view.refreshes==refreshes+1,"one ending and one refresh/autosave path");waitFor(edt(controller::summaries));
            GameState.Snapshot finalState=session.state().snapshot();ok(disk.load(SaveSlots.Slot.AUTO).state().snapshot().equals(finalState),"real autosave contains final ending flags");
            byte[] saved=Files.readAllBytes(session.autoSaveFile());edt(()->{controller.runPuzzle("PZ026");return null;});waitFor(edt(controller::summaries));
            ok(view.ends==1&&view.refreshes==refreshes+1&&Arrays.equals(saved,Files.readAllBytes(session.autoSaveFile())),"repeat completion causes no rewards, save or ending");
            ok(waitFor(edt(()->controller.loadSlot(SaveSlots.Slot.AUTO))),"ending autosave loads");
            ok(session.state().snapshot().equals(finalState)&&view.ends==1&&!session.state().available("PZ026"),"reload preserves ending without replaying notice");
            // Already completed v127 socket saves retain the old device finish path.
            GameState old=ready();old.complete("PZ026");ok(old.available("ACT_INSTALL"),"old socket completion can finish without replay");old.installCorePart();old.escape();ok(old.isEscaped(),"legacy completion still valid");
            ok(waitFor(edt(()->controller.loadSlot(SaveSlots.Slot.ONE))),"restore pre-final slot");stale.set(true);int ends=view.ends;
            edt(()->{controller.runPuzzle("PZ026");return null;});ok(!session.state().done("PZ026")&&view.ends==ends,"stale completion cannot affect replacement session");
        }finally{edt(()->{session.close();return null;});}
    }
    public static void main(String[] args)throws Exception{
        ok(GraphicsEnvironment.isHeadless(),"no game windows");modelChecks();toleranceChecks();
        edt(()->{panelChecks();return null;});progression();
        System.out.println("PASS "+checks+" fullscreen echo, wave controls, cancellation, frozen pixels, final chain, autosave and reload checks; game never launched.");
    }
}
