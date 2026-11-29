package timeescape.ui;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.lang.reflect.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import timeescape.model.Era;
import timeescape.system.ImageAssets;

/** Offline checks only. Never creates a window or initializes an audio player. */
public final class VerifyBackgroundMotion {
 static int checks;
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);checks++;}
 static Object get(Object o,String n)throws Exception{Field f=o.getClass().getDeclaredField(n);f.setAccessible(true);return f.get(o);}
 static void set(Object o,String n,Object v)throws Exception{Field f=o.getClass().getDeclaredField(n);f.setAccessible(true);f.set(o,v);}
 static BufferedImage render(BackgroundMotion motion,Era era,double time,float power){
  BufferedImage im=new BufferedImage(960,540,BufferedImage.TYPE_INT_RGB);Graphics2D g=im.createGraphics();
  g.drawImage(era==Era.PRESENT&&power==0?ImageAssets.presentOff():ImageAssets.background(era),0,0,960,540,null);
  g.scale(.5,.5);motion.draw(g,era,time,power);g.dispose();return im;
 }
 static long difference(BufferedImage a,BufferedImage b){long sum=0;for(int y=0;y<a.getHeight();y++)for(int x=0;x<a.getWidth();x++){int aa=a.getRGB(x,y),bb=b.getRGB(x,y);for(int s:new int[]{0,8,16})sum+=Math.abs((aa>>s&255)-(bb>>s&255));}return sum;}
 static BufferedImage panel(GameScenePanel p){p.setSize(960,540);BufferedImage i=new BufferedImage(960,540,1);Graphics2D g=i.createGraphics();p.paint(g);g.dispose();return i;}
 public static void main(String[] args)throws Exception{
  check(GraphicsEnvironment.isHeadless(),"headless required");Path output=args.length>0?Path.of(args[0]):timeescape.testutil.ArtifactPaths.output("v158-av-integration/background");Files.createDirectories(output);
  BackgroundMotion motion=new BackgroundMotion();
  for(Era e:Era.values()){
   BufferedImage a=render(motion,e,0,1),b=render(motion,e,4,1);
   check(difference(a,b)>100000,"visible animation in "+e);
   check(difference(b,render(motion,e,4,1))==0,"deterministic cached frame "+e);
   ImageIO.write(b,"png",output.resolve(e.name()+".png").toFile());
  }
  check(difference(render(motion,Era.PRESENT,0,0),render(motion,Era.PRESENT,4,0))==0,"power off has no ambient light");
  motion.clear();check(difference(render(motion,Era.PAST,4,1),render(new BackgroundMotion(),Era.PAST,4,1))==0,"cache reset is stable");
  long start=System.nanoTime();for(int n=0;n<24;n++)render(motion,Era.PAST,5+n/24.,1);
  System.out.println("Offline past draw mean ms: "+(System.nanoTime()-start)/24e6);
  SwingUtilities.invokeAndWait(()->{try{
   GameScenePanel p=new GameScenePanel(id->{throw new AssertionError("unexpected action");});p.restorePowered(true);
   for(Era e:Era.values()){
    p.setEra(e);set(p,"backgroundMotionSeconds",0.);BufferedImage a=panel(p);set(p,"backgroundMotionSeconds",4.);BufferedImage b=panel(p);
    check(difference(a,b)>100000,"scene uses motion "+e);
    check(!((Timer)get(p,"backgroundMotionTimer")).isRunning(),"hidden timer stopped");
   }
   p.setEra(Era.PRESENT);p.restorePowered(false);set(p,"backgroundMotionSeconds",0.);BufferedImage off=panel(p);set(p,"backgroundMotionSeconds",4.);
   check(difference(off,panel(p))==0,"scene blackout preserved");
   p.setInputBlocked(true);double t=(double)get(p,"backgroundMotionSeconds");
   Method update=GameScenePanel.class.getDeclaredMethod("updateBackgroundMotion");update.setAccessible(true);update.invoke(p);
   check(t==(double)get(p,"backgroundMotionSeconds"),"blocked animation frozen");check(!((Timer)get(p,"backgroundMotionTimer")).isRunning(),"blocked timer stopped");
   p.setInputBlocked(false);check(!((Timer)get(p,"backgroundMotionTimer")).isRunning(),"unblocking hidden scene does not start timer");
  }catch(Exception e){throw new RuntimeException(e);}});
  System.out.println("PASS "+checks+" background motion checks. No game, windows or audio.");
 }
}
