package timeescape.ui;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Area;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import timeescape.core.GameState;
import timeescape.model.Era;
import timeescape.scene.*;

/** Uses actual scene hit testing and masks without creating a native window or audio player. */
public final class VerifyPastHints168 {
 static int checks;static Path out;
 static void ok(boolean value,String why){if(!value)throw new AssertionError(why);checks++;}
 static Object field(Object o,String name)throws Exception{var f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}
 static void set(Object o,String name,Object value)throws Exception{var f=o.getClass().getDeclaredField(name);f.setAccessible(true);f.set(o,value);}
 static BufferedImage render(JComponent p,int w,int h){p.setSize(w,h);VerifyViewUpdater96.layout(p);VerifyViewUpdater96.layout(p);var image=new BufferedImage(w,h,1);var g=image.createGraphics();p.printAll(g);g.dispose();return image;}
 static void expect(GameState s,String...ready){
  Set<String> expected=Set.of(ready);var before=s.snapshot();var loaded=GameState.restore(s.catalog(),before);
  for(Hotspot h:HotspotCatalog.of(Era.PAST)){
   InteractionHint hint=InteractionHint.of(s,h.id());ok(hint.retainsLight(Era.PAST)==expected.contains(h.id()),"correct light for "+h.id()+" at "+Arrays.toString(ready));
   ok((hint==InteractionHint.READY)==expected.contains(h.id()),"particles and light agree");
   ok(InteractionHint.of(loaded,h.id())==hint,"loaded state has same guidance");
  }
  ok(s.snapshot().equals(before),"guidance never modifies progress");
 }
 static void saveScene(GameState s,String file)throws Exception{
  GameScenePanel scene=new GameScenePanel(id->{});scene.setEra(Era.PAST);scene.restorePowered(true);scene.setProgressHints(s);
  MissionPanel mission=new MissionPanel();mission.refresh(s);InventoryPanel inv=new InventoryPanel(id->{});inv.refresh(s,false);
  GameHud hud=new GameHud(scene,mission,inv,()->{},()->{},()->{});hud.setLocation("과거","연구실");
  set(scene,"revealHeld",true);set(scene,"revealContrast",1f);set(scene,"particlePhase",1.2);
  ImageIO.write(render(hud,1440,875),"png",out.resolve(file+".png").toFile());hud.removeNotify();
 }
 public static void main(String[] args)throws Exception{
  ok(GraphicsEnvironment.isHeadless(),"headless required");out=timeescape.testutil.ArtifactPaths.output("v168-preview");Files.createDirectories(out);
  SwingUtilities.invokeAndWait(()->{try{
   GameFonts.installDefaults();GameState s=VerifyDevice114.ready();s.moveToPast();expect(s,"PAST_MEMO");saveScene(s,"01-first-visit-memo");
   java.util.List<String> hits=new ArrayList<>();GameScenePanel scene=new GameScenePanel(hits::add);scene.setEra(Era.PAST);scene.restorePowered(true);scene.setProgressHints(s);
   Hotspot memo=HotspotCatalog.of(Era.PAST).stream().filter(h->h.id().equals("PAST_MEMO")).findFirst().orElseThrow();
   for(Hotspot h:HotspotCatalog.of(Era.PAST))if(h!=memo){Area overlap=new Area(memo.shape());overlap.intersect(new Area(h.shape()));ok(overlap.isEmpty(),"memo does not steal "+h.id());}
   for(int[] size:new int[][]{{1920,1080},{1440,900},{1280,720},{2560,1080}}){
    scene.setSize(size[0],size[1]);Rectangle viewport=SceneViewport.safeZoom(size[0],size[1],Era.PAST);int visible=0;
    for(int[] xy:new int[][]{{1500,846},{1650,875},{1500,930},{1430,965},{1620,1008}}){
     ok(memo.contains(xy[0],xy[1]),"cover sample is inside silhouette");
     int x=viewport.x+(int)Math.round(xy[0]*viewport.width/1920.),y=viewport.y+(int)Math.round(xy[1]*viewport.height/1080.);
     if(!scene.contains(x,y))continue;visible++;int before=hits.size();scene.dispatchEvent(new MouseEvent(scene,MouseEvent.MOUSE_CLICKED,0,0,x,y,1,false,MouseEvent.BUTTON1));
     ok(hits.size()==before+1&&hits.get(before).equals("PAST_MEMO"),"visible cover is clickable at "+size[0]);
    }
    ok(visible>=3,"multiple visible cover samples tested");
   }
   for(int[] xy:new int[][]{{1420,840},{1680,1050},{1500,1060},{1320,890}})ok(!memo.contains(xy[0],xy[1]),"desk and nearby blueprint excluded");
   scene.setSize(1920,1080);scene.setInputBlocked(true);int before=hits.size();scene.dispatchEvent(new MouseEvent(scene,MouseEvent.MOUSE_CLICKED,0,0,1500,930,1,false,MouseEvent.BUTTON1));ok(hits.size()==before,"modal interaction remains blocked");scene.setInputBlocked(false);
   set(scene,"revealContrast",1f);set(scene,"revealHeld",true);render(scene,1920,1080);
   BufferedImage mask=(BufferedImage)field(scene,"contrastMask");
   ok((mask.getRGB(1500/2,846/2)>>>24)==0,"upper notebook retains original brightness");
   for(int[] xy:new int[][]{{1160,780},{1740,690},{610,892},{1300,890},{1500,1060}})ok((mask.getRGB(xy[0]/2,xy[1]/2)>>>24)>=127,"unavailable device or old memo area remains 50 percent dim");
   BufferedImage detail=render(scene,1920,1080);var crop=new BufferedImage(1040,640,1);var g=crop.createGraphics();g.drawImage(detail,0,0,1040,640,1230,760,1750,1080,null);g.dispose();ImageIO.write(crop,"png",out.resolve("02-memo-detail.png").toFile());
   BufferedImage outline=render(scene,1920,1080);g=outline.createGraphics();g.setColor(new Color(110,218,230));g.setStroke(new BasicStroke(3));g.draw(memo.shape());g.dispose();ImageIO.write(outline,"png",out.resolve("03-click-outline.png").toFile());
   scene.removeNotify();
   s.complete("ACT_READ_PAST_MEMO");expect(s,"PAST_BOOKSHELF");saveScene(s,"04-after-memo");
   s.complete("PZ022");expect(s);s.complete("ACT_READ_ARCHIVE");expect(s,"PAST_ARCHIVE");s.complete("PZ032");expect(s,"PAST_BLUEPRINT");s.complete("PZ027");expect(s);
   s.enterRoom("present_1");for(String id:new String[]{"PZ023","PZ008","PZ028","PZ011"})s.complete(id);s.enterRoom("past_1");expect(s,"PAST_SPARE");saveScene(s,"05-after-present-calibration");
   s.complete("PZ002");expect(s,"PAST_PRECISION");s.complete("PZ033");expect(s,"PAST_PRECISION");s.complete("PZ029");expect(s);s.complete("ACT_REPAIR");expect(s);
   ok(InteractionHint.LATER.retainsLight(Era.PRESENT)&&InteractionHint.LATER.retainsLight(Era.FUTURE),"other eras retain previous policy");
   System.out.println("PASS "+checks+" timeline, reload, shared silhouette, actual click scaling, non-overlap and mask checks; no game window.");
  }catch(Exception e){throw new RuntimeException(e);}});
 }
}
