package timeescape.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import timeescape.model.Era;
import timeescape.system.ImageAssets;

/** Actual v164/new renderers compared offline. No native windows or audio devices. */
public final class VerifyBackgroundPreparation165 {
 static int checks;
 static void ok(boolean b,String s){if(!b)throw new AssertionError(s);checks++;}
 static BufferedImage render(Object motion,Era era,double t,float power,int width,int height)throws Exception{
  BufferedImage image=new BufferedImage(width,height,BufferedImage.TYPE_INT_RGB);Graphics2D g=image.createGraphics();
  g.drawImage(era==Era.PRESENT&&power==0?ImageAssets.presentOff():ImageAssets.background(era),0,0,width,height,null);
  g.scale(width/1920.,height/1080.);
  Method draw=motion.getClass().getDeclaredMethod("draw",Graphics2D.class,Era.class,double.class,float.class);draw.setAccessible(true);draw.invoke(motion,g,era,t,power);g.dispose();return image;
 }
 static boolean identical(BufferedImage a,BufferedImage b){return Arrays.equals(a.getRGB(0,0,a.getWidth(),a.getHeight(),null,0,a.getWidth()),b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth()));}
 static long fingerprint(BackgroundMotionData.Fixed d){long h=Arrays.hashCode(d.base);for(float[] mask:d.masks)h=h*31+Arrays.hashCode(mask);for(float[] a:new float[][]{d.ring,d.halo,d.ca,d.sa,d.cyan})h=h*31+Arrays.hashCode(a);return h*31+Arrays.hashCode(d.ringIndices);}
 static long bytes(BackgroundMotionData.Fixed d){long b=d.base.length*4L;for(float[] a:d.masks)b+=a.length*4L;for(double[] a:d.lamps)b+=a.length*8L;for(float[] a:new float[][]{d.ring,d.halo,d.ca,d.sa,d.cyan})if(a!=null)b+=a.length*4L;if(d.ringIndices!=null)b+=d.ringIndices.length*4L;return b;}
 static double[] preparationTimes(Object renderer)throws Exception{
  Method prepare=renderer.getClass().getDeclaredMethod("prepare",Era.class);prepare.setAccessible(true);double[] times=new double[12];
  for(int i=0;i<times.length;i++){long start=System.nanoTime();prepare.invoke(renderer,Era.values()[i%3]);times[i]=(System.nanoTime()-start)/1e6;}
  return times;
 }
 static double median(double[] a){double[] copy=a.clone();Arrays.sort(copy);return (copy[copy.length/2-1]+copy[copy.length/2])/2;}
 public static void main(String[] args)throws Exception {
  ok(GraphicsEnvironment.isHeadless(),"headless required");Path output=timeescape.testutil.ArtifactPaths.output("v165-preparation");Files.createDirectories(output);
  long start=System.nanoTime();var future=BackgroundMotionData.prepareAsync();
  ok(future==BackgroundMotionData.prepareAsync(),"one preparation shared by repeated requests");
  var data=future.get(30,TimeUnit.SECONDS);double initial=(System.nanoTime()-start)/1e6;
  ok(data.size()==3,"all eras prepared");long[] fingerprints=new long[3];long total=0;
  for(Era era:Era.values()){ok(BackgroundMotionData.forEra(era)==data.get(era),"reuse same era data");fingerprints[era.ordinal()]=fingerprint(data.get(era));total+=bytes(data.get(era));}
  var preparation=new GamePreparation();preparation.readyOnEdt().thenAccept(weather->{ok(SwingUtilities.isEventDispatchThread(),"view publication stays on EDT");ok(BackgroundMotionData.prepareAsync().isDone(),"fixed data ready before scene publication");}).get(30,TimeUnit.SECONDS);
  BackgroundMotion current=new BackgroundMotion();LegacyBackgroundMotion164 old=new LegacyBackgroundMotion164();int frames=0;
  for(Era era:Era.values())for(double t:new double[]{0,.041,.042,.5,1.25,4,12,28})for(float power:era==Era.PRESENT?new float[]{0,.35f,1}:new float[]{1}){
   BufferedImage a=render(old,era,t,power,960,540),b=render(current,era,t,power,960,540);ok(identical(a,b),"pixel parity "+era+" "+t+" "+power);frames++;
   if(t==4&&power==1)ImageIO.write(b,"png",output.resolve(era.name()+".png").toFile());
  }
  for(Era era:Era.values()){
   ok(identical(render(old,era,2.125,1,1440,810),render(current,era,2.125,1,1440,810)),"large frame parity "+era);frames++;
   current.clear();ok(identical(render(old,era,4,1,960,540),render(current,era,4,1,960,540)),"clear/revisit parity "+era);frames++;
   ok(fingerprint(data.get(era))==fingerprints[era.ordinal()],"drawing/clear never mutate shared data");
  }
  double[] before=preparationTimes(new LegacyBackgroundMotion164()),after=preparationTimes(new BackgroundMotion());
  String report="frames_identical="+frames+"\ninitial_worker_ms="+initial+"\nfixed_arrays_bytes="+total+"\nold_era_prepare_median_ms="+median(before)+"\nnew_era_prepare_median_ms="+median(after)+"\nold_samples="+Arrays.toString(before)+"\nnew_samples="+Arrays.toString(after)+"\n";
  Files.writeString(output.resolve("comparison.txt"),report);System.out.println(report);
  System.out.println("PASS "+checks+" background preparation/reuse/scene readiness/pixel parity checks. No game/windows/audio.");
 }
}
