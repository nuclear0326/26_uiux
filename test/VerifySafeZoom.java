package timeescape.ui;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import javax.swing.*;
import timeescape.model.Era;
import timeescape.scene.*;

/** Offscreen geometry, real hit tests and production HUD previews. No game/native window/audio. */
public final class VerifySafeZoom {
    static int checks;
    static void ok(boolean b,String message){if(!b)throw new AssertionError(message);checks++;}
    static void protectedOnScreen(Rectangle r,Rectangle b,int w,int h){
        double x=r.x+b.x*r.width/1920.,y=r.y+b.y*r.height/1080.;
        double right=r.x+b.getMaxX()*r.width/1920.,bottom=r.y+b.getMaxY()*r.height/1080.;
        ok(x>=-1e-8&&y>=-1e-8&&right<=w+1e-8&&bottom<=h+1e-8,"protected edge clipped "+w+"x"+h+" "+r+" "+b);
    }
    static void geometry(){
        for(Era era:Era.values())for(int w=320;w<=3840;w+=97)for(int h=240;h<=2160;h+=83){
            Rectangle safe=SceneViewport.protectedBounds(era),r=SceneViewport.safeZoom(w,h,era),fit=SceneViewport.fit(w,h);
            protectedOnScreen(r,safe,w,h);
            if(era==Era.PAST)protectedOnScreen(r,new Rectangle(1152,18,252,510),w,h);
            for(Hotspot hotspot:HotspotCatalog.of(era))protectedOnScreen(r,hotspot.bounds(),w,h);
            ok(Math.abs(r.width*1080.-r.height*1920.)<1920,"aspect ratio within rounding");
            ok(r.width>=fit.width-1&&r.height>=fit.height-1,"never smaller than original full-room fit");
            double cover=Math.max(w/1920.,h/1080.),limit=Math.min((w-1)/(double)safe.width,(h-1)/(double)safe.height);
            ok(Math.abs(r.width-1920*Math.min(cover,limit))<1.001,"largest safe zoom up to cover");
            ok(r.equals(SceneViewport.safeZoom(w,h,era)),"camera stable on repeated calls");
        }
        for(Era era:Era.values()){
            ok(SceneViewport.safeZoom(0,900,era).isEmpty()&&SceneViewport.safeZoom(900,0,era).isEmpty(),"zero size safe");
            ok(SceneViewport.safeZoom(1920,1080,era).equals(new Rectangle(0,0,1920,1080)),"16:9 unchanged");
        }
        ok(SceneViewport.safeZoom(2560,1080,Era.PRESENT).width==2560,"current ultrawide fills width safely");
        ok(SceneViewport.safeZoom(1020,900,Era.PRESENT).height<900,"narrow current retains necessary bars to protect case");
    }
    static void scene()throws Exception{
        var hits=new ArrayList<String>();var scene=new GameScenePanel(hits::add);
        var hit=GameScenePanel.class.getDeclaredMethod("hitTest",Point.class);hit.setAccessible(true);
        var view=GameScenePanel.class.getDeclaredMethod("displayRect");view.setAccessible(true);
        try{
            for(Era era:Era.values())for(int[] size:new int[][]{{800,900},{1020,900},{1280,720},{1920,1080},{2560,1080},{3840,1080}}){
                scene.setEra(era);scene.setSize(size[0],size[1]);Rectangle r=SceneViewport.safeZoom(size[0],size[1],era);
                ok(r.equals(view.invoke(scene)),"input/render shared camera");
                if(era==Era.PAST)protectedOnScreen(r,new Rectangle(1152,18,252,510),size[0],size[1]);
                for(Hotspot hotspot:HotspotCatalog.of(era)){
                    protectedOnScreen(r,hotspot.bounds(),size[0],size[1]);Rectangle b=hotspot.bounds();Point selected=null;
                    for(int y=b.y+3;y<b.y+b.height-3&&selected==null;y+=3)for(int x=b.x+3;x<b.x+b.width-3&&selected==null;x+=3){
                        if(!hotspot.contains(x,y))continue;
                        Point p=new Point(r.x+(int)Math.round(x*r.width/1920.),r.y+(int)Math.round(y*r.height/1080.));
                        Hotspot found=(Hotspot)hit.invoke(scene,p);if(found!=null&&found.id().equals(hotspot.id()))selected=p;
                    }
                    ok(selected!=null,"clickable interior: "+hotspot.id());int before=hits.size();
                    scene.dispatchEvent(new MouseEvent(scene,MouseEvent.MOUSE_CLICKED,0,0,selected.x,selected.y,1,false,MouseEvent.BUTTON1));
                    ok(hits.size()==before+1&&hits.getLast().equals(hotspot.id()),"actual click dispatch: "+hotspot.id());
                }
                Rectangle before=(Rectangle)view.invoke(scene);scene.setProgressHints(timeescape.core.GameState.newGame());
                scene.restorePowered(false);ok(before.equals(view.invoke(scene)),"progress and blackout do not change camera");
                scene.restorePowered(true);
            }
            Path out=timeescape.testutil.ArtifactPaths.output("safe-zoom-preview");Files.createDirectories(out);
            var state=timeescape.core.GameState.newGame();var missions=new MissionPanel();missions.refresh(state);var inventory=new InventoryPanel(id->{});inventory.refresh(state,false);
            var hud=new GameHud(scene,missions,inventory,()->{},()->{},()->{},sound->{});
            try{for(Era era:Era.values())for(int[] size:new int[][]{{1020,900},{1920,1080},{2560,1080}}){
                scene.setEra(era);scene.restorePowered(true);hud.setLocation(era==Era.PRESENT?"현재":era==Era.PAST?"과거":"미래","연구실");
                hud.setSize(size[0],size[1]);VerifySettings92.layout(hud);VerifySettings92.layout(hud);
                var image=new BufferedImage(size[0],size[1],BufferedImage.TYPE_INT_RGB);var g=image.createGraphics();hud.printAll(g);g.dispose();
                ImageIO.write(image,"png",out.resolve(era+"-"+size[0]+"x"+size[1]+".png").toFile());
            }}finally{hud.removeNotify();}
        }finally{scene.removeNotify();}
    }
    public static void main(String[] args)throws Exception{
        ok(GraphicsEnvironment.isHeadless(),"headless required");geometry();
        SwingUtilities.invokeAndWait(()->{try{GameFonts.installDefaults();scene();}catch(Exception e){throw new RuntimeException(e);}});
        System.out.println("PASS "+checks+" safe crop/zoom, all-era objects, actual clicks, stable progress camera and offline previews.");
    }
}
