package timeescape.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import timeescape.model.Era;
import timeescape.scene.*;
import timeescape.system.*;

/** Verify 4K source rendering against unchanged logical interaction coordinates. No game window. */
public final class VerifyPastBackground151 {
 static int checks;
 static void ok(boolean b,String m){if(!b)throw new AssertionError(m);checks++;}
 static Object field(Object o,String n)throws Exception{var f=o.getClass().getDeclaredField(n);f.setAccessible(true);return f.get(o);}
 static BufferedImage paint(JComponent c,int w,int h,int dpi){
  c.setSize(w,h);VerifyArchiveLock133.layout(c);VerifyArchiveLock133.layout(c);
  var im=new BufferedImage(w*dpi,h*dpi,BufferedImage.TYPE_INT_RGB);var g=im.createGraphics();g.scale(dpi,dpi);c.printAll(g);g.dispose();return im;
 }
 static void write(BufferedImage im,Path p)throws Exception{ImageIO.write(im,"png",p.toFile());}
 static Point findVisibleInterior(Hotspot h,GameScenePanel scene){
  Rectangle r=SceneViewport.safeZoom(scene.getWidth(),scene.getHeight(),Era.PAST),b=h.bounds();
  for(int y=b.y+4;y<b.y+b.height-4;y+=3)for(int x=b.x+4;x<b.x+b.width-4;x+=3){
   if(!h.contains(x,y)||!h.contains(x-3,y)||!h.contains(x+3,y)||!h.contains(x,y-3)||!h.contains(x,y+3))continue;
   int sx=r.x+(int)Math.round(x*r.width/1920.),sy=r.y+(int)Math.round(y*r.height/1080.);
   if(sx>3&&sy>3&&sx<scene.getWidth()-3&&sy<scene.getHeight()-3)return new Point(sx,sy);
  }
  throw new AssertionError("No visible interior: "+h.id());
 }
 static void click(GameScenePanel s,Point p){s.dispatchEvent(new MouseEvent(s,MouseEvent.MOUSE_CLICKED,System.currentTimeMillis(),0,p.x,p.y,1,false,MouseEvent.BUTTON1));}
 static void tick(GameScenePanel scene)throws Exception{
  javax.swing.Timer timer=(javax.swing.Timer)field(scene,"hoverTimer");for(int n=0;n<7;n++)for(var l:timer.getActionListeners())l.actionPerformed(new ActionEvent(timer,0,"test"));timer.stop();
 }
 public static void main(String[] args)throws Exception{
  ok(GraphicsEnvironment.isHeadless(),"headless only");
  BufferedImage image=ImageAssets.background(Era.PAST);
  ok(image.getWidth()==3840&&image.getHeight()==2160,"4K 16:9 past source");
  ok(image==ImageAssets.background(Era.PAST),"single shared decoded source");
  BufferedImage raw;try(var in=ImageAssets.class.getResourceAsStream("/assets/images/past.png")){raw=ImageIO.read(in);}
  for(int y=0;y<2160;y+=13)for(int x=0;x<3840;x+=17)ok(raw.getRGB(x,y)==image.getRGB(x,y),"source read without obsolete patch at "+x+","+y);
  raw.flush();
  ok(ImageAssets.background(Era.PRESENT).getWidth()==1672&&ImageAssets.background(Era.FUTURE).getWidth()==1920,"other eras unchanged size");
  SwingUtilities.invokeAndWait(()->{try{
   GameFonts.installDefaults();Path out=timeescape.testutil.ArtifactPaths.output("v151-preview");Files.createDirectories(out);
   java.util.List<String> hits=new ArrayList<>();var scene=new GameScenePanel(hits::add);scene.setEra(Era.PAST);
   for(int[] size:new int[][]{{1280,720},{1920,1080},{2560,1440},{1440,900},{2560,1080}}){
    scene.setSize(size[0],size[1]);
    for(Hotspot h:HotspotCatalog.of(Era.PAST)){
     Point p=findVisibleInterior(h,scene);int count=hits.size();click(scene,p);
     ok(hits.size()==count+1&&hits.get(count).equals(h.id()),"same logical click "+h.id()+" at "+Arrays.toString(size));
     scene.setInputBlocked(true);click(scene,p);ok(hits.size()==count+1,"blocked interaction");scene.setInputBlocked(false);
    }
    BufferedImage render=paint(scene,size[0],size[1],1);ok(render.getWidth()==size[0],"viewport rendered");render.flush();
   }
   var hi=paint(scene,1280,720,2);var cache=(ScaledBackground)field(scene,"backgroundCache");var scaled=(BufferedImage)field(cache,"scaled");
   ok(scaled.getWidth()==2560&&scaled.getHeight()==1440,"HiDPI cache uses device pixels");hi.flush();
   var normal=paint(scene,1920,1080,1);var base=new ScaledBackground().get(image,1920,1080);
   var cached=(BufferedImage)field(cache,"scaled");
   for(int y=0;y<1080;y+=23)for(int x=0;x<1920;x+=29)ok(cached.getRGB(x,y)==base.getRGB(x,y),"approved motion must not replace or tint high-resolution background cache");
   var expected=new BufferedImage(1920,1080,BufferedImage.TYPE_INT_RGB);var eg=expected.createGraphics();eg.drawImage(base,0,0,null);
   new BackgroundMotion().draw(eg,Era.PAST,0,1);eg.dispose();
   for(int y=0;y<1080;y+=23)for(int x=0;x<1920;x+=29)ok(normal.getRGB(x,y)==expected.getRGB(x,y),"only approved v158 overlay may differ from original background");
   var state=VerifyArchiveLock133.before();var snapshot=state.snapshot();scene.setProgressHints(state);
   var mission=new MissionPanel();mission.refresh(state);var inventory=new InventoryPanel(id->{});inventory.refresh(state,false);
   var hud=new GameHud(scene,mission,inventory,()->{},()->{},()->{});hud.setLocation("과거","연구실");
   write(paint(hud,1920,1152,1),out.resolve("01-applied-normal.png"));
   scene.getActionMap().get("revealObjects").actionPerformed(new ActionEvent(scene,0,""));tick(scene);
   write(paint(hud,1920,1152,1),out.resolve("02-applied-shift.png"));
   scene.getActionMap().get("hideObjects").actionPerformed(new ActionEvent(scene,0,""));tick(scene);
   ok((Float)field(scene,"revealContrast")==0f,"release fully restores original");
   var released=paint(scene,1920,1080,1);for(int y=0;y<1080;y+=31)for(int x=0;x<1920;x+=37)ok(released.getRGB(x,y)==normal.getRGB(x,y),"release pixel parity");
   ok(snapshot.equals(state.snapshot()),"render/reveal do not mutate progress or inventory");
   BufferedImage zones=paint(scene,1920,1080,1);var g=zones.createGraphics();g.setStroke(new BasicStroke(2));g.setFont(GameFonts.body(18));
   for(Hotspot h:HotspotCatalog.of(Era.PAST)){g.setColor(new Color(100,235,225,180));g.draw(h.shape());Rectangle b=h.bounds();g.setColor(Color.WHITE);g.drawString(h.id(),b.x,Math.max(20,b.y-6));}g.dispose();write(zones,out.resolve("03-hotspot-check.png"));
   var endImages=EndingEchoPanel.loadImages();ok(endImages[0]==image,"ending shares high resolution past source");
   var ending=new EndingEchoPanel(()->{});ending.ready(endImages);write(paint(ending,1280,720,1),out.resolve("04-ending-compatibility.png"));ending.cancel();
   TimeTravelPanel.loadThumbnails();
   hud.removeNotify();
   System.out.println("PASS "+checks+" 4K source, cache, HiDPI, unchanged logical input, blocked input, reveal release, ending and thumbnail checks. No game launched.");
  }catch(Exception e){throw new RuntimeException(e);}});
 }
}
