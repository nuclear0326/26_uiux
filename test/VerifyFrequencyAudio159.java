package timeescape.system;

import java.awt.GraphicsEnvironment;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/** Arithmetic and fake sink tests only: no AudioSystem line selection or playback. */
public final class VerifyFrequencyAudio159 {
 static int checks;static void ok(boolean b,String s){if(!b)throw new AssertionError(s);checks++;}
 static double sample(byte[] b,int i){return (short)((b[i*4]&255)|(b[i*4+1]<<8))/32768.;}
 static double rms(byte[] b,int start,int end){double sum=0;for(int i=start;i<end;i++)sum+=Math.pow(sample(b,i),2);return Math.sqrt(sum/(end-start));}
 static byte[] render(FrequencySyncSound s,double f,double p,double v,int count){byte[] b=new byte[count*4];s.render(b,count,f,p,v);return b;}
 static void synthesis()throws Exception{
  double[][] asset=EndingSyncAudio.readEnd1();ok(asset.length==105399,"approved END1 duration 2.39 seconds");
  var full=new FrequencySyncSound(asset);var half=new FrequencySyncSound(asset);var silent=new FrequencySyncSound(asset);
  render(full,.22,.80,1,44100);render(half,.22,.80,.5,44100);render(silent,.22,.80,0,44100);
  byte[] a=render(full,.22,.80,1,44100),b=render(half,.22,.80,.5,44100),c=render(silent,.22,.80,0,44100);
  ok(Math.abs(rms(b,0,44100)/rms(a,0,44100)-.5)<.001,"saved volume multiplier applied to PCM");ok(rms(c,0,44100)==0,"zero volume silent even without hardware gain control");
  var aligned=new FrequencySyncSound(asset);render(aligned,.72,.46,1,44100);byte[] stable=render(aligned,.72,.46,1,44100);
  double min=1,max=0;for(int i=0;i<10;i++){double level=rms(stable,i*4410,(i+1)*4410);min=Math.min(min,level);max=Math.max(max,level);}ok(max-min<.002,"aligned tone has stable envelope");
  var varied=new FrequencySyncSound(asset);render(varied,.22,.80,1,44100);byte[] unstable=render(varied,.22,.80,1,44100);
  min=1;max=0;for(int i=0;i<10;i++){double level=rms(unstable,i*4410,(i+1)*4410);min=Math.min(min,level);max=Math.max(max,level);}ok(max-min>.002,"mismatched controls retain audible beats");
  var one=new FrequencySyncSound(asset);var repeated=new FrequencySyncSound(asset);one.complete();repeated.complete();
  render(one,.72,.46,1,22050);render(repeated,.72,.46,1,22050);repeated.complete();
  ok(Arrays.equals(render(one,.72,.46,1,44100),render(repeated,.72,.46,1,44100)),"repeated complete does not restart confirmation or END1");
  render(one,.72,.46,1,44100);ok(!one.finished(),"tail retained through 2.50 seconds");render(one,.72,.46,1,4410);ok(one.finished(),"END1 session ends after tail");
  var with=new FrequencySyncSound(asset);var without=new FrequencySyncSound(new double[asset.length][2]);with.complete();without.complete();
  byte[] w=render(with,.72,.46,1,132300),z=render(without,.72,.46,1,132300);double diff=0;
  for(int i=0;i<5292;i++)diff=Math.max(diff,Math.abs(sample(w,i)-sample(z,i)));ok(diff==0,"no END1 before 120ms");
  double peak=0,err=0;for(int i=44100;i<100000;i++){peak=Math.max(peak,Math.abs(sample(w,i)));err=Math.max(err,Math.abs(sample(w,i)-sample(z,i)-asset[i-5292][0]*.60));}
  ok(err<.00007,"END1 unchanged with approved gain and exact sample timing");ok(peak<.8,"headroom prevents clipping");
  byte[] zero=render(full,.72,.46,0,44100);ok(rms(zero,22050,44100)==0,"mute fades to exact silence");
 }
 static void transport()throws Exception{
  AtomicInteger opens=new AtomicInteger();CountDownLatch wrote=new CountDownLatch(1),unblock=new CountDownLatch(1);AtomicBoolean sinkClosed=new AtomicBoolean();
  EndingSyncAudio sound=new EndingSyncAudio(()->{opens.incrementAndGet();return new EndingSyncAudio.Sink(){
   public void write(byte[] b,int n){wrote.countDown();try{unblock.await(3,TimeUnit.SECONDS);}catch(InterruptedException e){Thread.currentThread().interrupt();}}
   public void drain(){throw new AssertionError("Cancelled stream must not drain");}public void close(){sinkClosed.set(true);unblock.countDown();}
  };},()->1,false,new double[105399][2]);
  sound.start(.22,.80);sound.start(.22,.80);ok(wrote.await(2,TimeUnit.SECONDS),"async sink receives PCM");sound.pause(true);sound.update(.72,.46);sound.close();sound.close();sound.complete();sound.stopped().get(3,TimeUnit.SECONDS);
  ok(opens.get()==1&&sinkClosed.get(),"duplicate start / cancel closes single sink and unblocks writes");
  var cancelled=new EndingSyncAudio(()->{throw new AssertionError("No device after cancel");},()->1,false,null);cancelled.close();cancelled.start(.2,.8);cancelled.stopped().get(1,TimeUnit.SECONDS);checks++;
  var disabled=new EndingSyncAudio(()->{throw new AssertionError("Headless must not select a line");},()->1,true,null);disabled.start(.2,.8);disabled.complete();disabled.stopped().get(1,TimeUnit.SECONDS);disabled.close();checks++;
  var failed=new EndingSyncAudio(()->{throw new IllegalStateException("simulated unavailable device");},()->1,false,new double[1][2]);failed.start(.2,.8);failed.stopped().get(2,TimeUnit.SECONDS);failed.close();checks++;
  AtomicInteger drains=new AtomicInteger(),writes=new AtomicInteger();
  var complete=new EndingSyncAudio(()->new EndingSyncAudio.Sink(){public void write(byte[] b,int n){writes.incrementAndGet();}public void drain(){drains.incrementAndGet();}public void close(){}},()->.5,false,new double[105399][2]);
  complete.complete();complete.complete();complete.start(.72,.46);complete.stopped().get(3,TimeUnit.SECONDS);ok(drains.get()==1&&writes.get()>=255&&writes.get()<=258,"completion tail plays once then drains");complete.close();
 }
 public static void main(String[] a)throws Exception{ok(GraphicsEnvironment.isHeadless(),"headless only");synthesis();transport();System.out.println("PASS "+checks+" frequency synthesis, tail timing, volume, silent fake-device lifecycle assertions");}
}
