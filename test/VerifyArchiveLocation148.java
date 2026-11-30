package timeescape.ui;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import javax.swing.*;
import timeescape.model.Era;
import timeescape.scene.*;

/** Actual scene input and reveal at the approved drawer, without a game window. */
public final class VerifyArchiveLocation148 {
 static int checks;
 static void ok(boolean b,String m){if(!b)throw new AssertionError(m);checks++;}
 static void field(Object o,String n,Object v)throws Exception{var f=o.getClass().getDeclaredField(n);f.setAccessible(true);f.set(o,v);}
 static Object field(Object o,String n)throws Exception{var f=o.getClass().getDeclaredField(n);f.setAccessible(true);return f.get(o);}
 static Point screen(GameScenePanel s,int x,int y){Rectangle r=SceneViewport.safeZoom(s.getWidth(),s.getHeight(),Era.PAST);return new Point(r.x+(int)Math.round(x*r.width/1920.),r.y+(int)Math.round(y*r.height/1080.));}
 static void click(GameScenePanel s,int x,int y){Point p=screen(s,x,y);s.dispatchEvent(new MouseEvent(s,MouseEvent.MOUSE_CLICKED,System.currentTimeMillis(),0,p.x,p.y,1,false,MouseEvent.BUTTON1));}
 static BufferedImage render(JComponent c,int w,int h){c.setSize(w,h);VerifyArchiveLock133.layout(c);VerifyArchiveLock133.layout(c);var im=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);var g=im.createGraphics();c.printAll(g);g.dispose();return im;}
 static void write(BufferedImage im,Path p)throws Exception{ImageIO.write(im,"png",p.toFile());}
 static int alpha(BufferedImage mask,int x,int y){return mask.getRGB(x/2,y/2)>>>24;}
 static void tick(GameScenePanel scene)throws Exception{Timer timer=(Timer)field(scene,"hoverTimer");for(int i=0;i<7;i++)for(ActionListener l:timer.getActionListeners())l.actionPerformed(new ActionEvent(timer,0,"test"));timer.stop();}
 public static void main(String[] args)throws Exception{
  ok(GraphicsEnvironment.isHeadless(),"no game window");
  SwingUtilities.invokeAndWait(()->{try{
   GameFonts.installDefaults();Path out=timeescape.testutil.ArtifactPaths.output("v148-preview");Files.createDirectories(out);
   Hotspot target=HotspotCatalog.of(Era.PAST).stream().filter(h->h.id().equals("PAST_ARCHIVE")).findFirst().orElseThrow();
   ok(target.contains(610,892)&&target.contains(690,935),"drawer front and handle are selectable");
   ok(!target.contains(700,1000)&&!target.contains(780,975)&&!target.contains(610,960),"old boundary and lower/neighboring drawers excluded");
   for(Hotspot h:HotspotCatalog.of(Era.PAST))if(h!=target){Area a=new Area(h.shape());a.intersect(new Area(target.shape()));ok(a.isEmpty(),"no collision with "+h.id());}
   AtomicInteger hits=new AtomicInteger();GameScenePanel scene=new GameScenePanel(id->{ok(id.equals("PAST_ARCHIVE"),"same interaction ID");hits.incrementAndGet();});scene.setEra(Era.PAST);
   for(int[] size:new int[][]{{1920,1080},{1440,900},{1280,720},{2560,1080}}){scene.setSize(size[0],size[1]);int before=hits.get();click(scene,610,892);click(scene,690,935);ok(hits.get()==before+2,"new drawer input at "+size[0]);click(scene,700,1000);click(scene,780,975);click(scene,610,960);ok(hits.get()==before+2,"old area inactive at "+size[0]);scene.setInputBlocked(true);click(scene,610,892);ok(hits.get()==before+2,"modal blocked input");scene.setInputBlocked(false);}
   var state=VerifyArchiveLock133.before();scene.setProgressHints(state);var snapshot=state.snapshot();
   ok(InteractionHint.of(state,target.id())==InteractionHint.READY,"unlocked cabinet ready");
   scene.getActionMap().get("revealObjects").actionPerformed(new ActionEvent(scene,0,""));tick(scene);render(scene,1920,1080);
   BufferedImage mask=(BufferedImage)field(scene,"contrastMask");ok(alpha(mask,610,892)==0,"drawer retains brightness");ok(alpha(mask,700,1020)>=120,"old lower region darkened");
   scene.getActionMap().get("hideObjects").actionPerformed(new ActionEvent(scene,0,""));tick(scene);ok((Float)field(scene,"revealContrast")==0f,"release restores original brightness");
   var mission=new MissionPanel();mission.refresh(state);var inventory=new InventoryPanel(id->{});inventory.refresh(state,false);var hud=new GameHud(scene,mission,inventory,()->{},()->{},()->{});hud.setLocation("과거","연구실");
   write(render(hud,1920,1152),out.resolve("01-applied-normal.png"));field(scene,"revealContrast",1f);field(scene,"revealHeld",true);field(scene,"particlePhase",1.15);write(render(hud,1920,1152),out.resolve("02-applied-shift.png"));
   BufferedImage detail=render(scene,1920,1080),crop=new BufferedImage(960,660,BufferedImage.TYPE_INT_RGB);var g=crop.createGraphics();g.drawImage(detail,0,0,960,660,450,750,930,1080,null);g.dispose();write(crop,out.resolve("03-applied-shift-detail.png"));
   ok(snapshot.equals(state.snapshot()),"view, clicks and reveal do not mutate progress");
   state.complete("PZ032");scene.setProgressHints(state);render(scene,1920,1080);ok(InteractionHint.of(state,target.id())==InteractionHint.NONE,"completed cabinet loses effect");ok(alpha((BufferedImage)field(scene,"contrastMask"),610,892)>=120,"completed cabinet has no reveal hole");
   var early=VerifyDevice114.ready();early.moveToPast();scene.setProgressHints(early);ok(InteractionHint.of(early,target.id())==InteractionHint.LATER,"journal prerequisite remains");render(scene,1920,1080);ok(alpha((BufferedImage)field(scene,"contrastMask"),610,892)==128,"locked past cabinet stays dimmed");
   hud.removeNotify();System.out.println("PASS "+checks+" actual scene clicks, viewport mapping, blocked input, ready/later/completed reveal and release checks. No game launched.");
  }catch(Exception e){throw new RuntimeException(e);}});
 }
}
