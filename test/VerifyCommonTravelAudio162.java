package timeescape.system;
import java.awt.GraphicsEnvironment;
import java.util.concurrent.*;
import javax.swing.SwingUtilities;

/** Uses the existing fake Clip backend only, never selects a real audio device. */
public final class VerifyCommonTravelAudio162 {
 static int checks;static void ok(boolean b,String s){if(!b)throw new AssertionError(s);checks++;}
 public static void main(String[] args)throws Exception{
  ok(GraphicsEnvironment.isHeadless(),"headless");var b=new VerifyAsyncAudio.Backend();var a=new GameAudio(b,false,new long[0]);
  for(int n=1;n<=3;n++){
   SwingUtilities.invokeAndWait(a::startCommonTravel);VerifyAsyncAudio.drain(a);var clip=b.by.get("sfx/time_travel_common.wav");ok(clip.starts==n&&clip.us==0,"first/revisit start same clip from zero");clip.us=900000;Thread.sleep(70);ok(a.commonTravelSeconds()==.9,"sound clock at arrival");a.era(timeescape.model.Era.PAST);VerifyAsyncAudio.drain(a);ok(clip.running,"era ambience switch retains travel tail");a.stopCommonTravel();VerifyAsyncAudio.drain(a);ok(!clip.running&&a.commonTravelSeconds()==-1,"stop resets");
  }
  ok(b.counts.get("sfx/time_travel_common.wav").get()==1,"mixed track cached");ok(!b.by.containsKey("sfx/time_travel.wav"),"no duplicate original effect");
  a.startCommonTravel();VerifyAsyncAudio.drain(a);b.by.get("sfx/time_travel_common.wav").failPosition=true;Thread.sleep(70);ok(a.commonTravelSeconds()==-1,"device loss enables visual fallback");VerifyAsyncAudio.close(a);ok(!b.wrong.get(),"device calls remain off EDT");ok(b.all.stream().noneMatch(f->f.open),"all fake clips released");
  var disabled=new GameAudio(path->{throw new AssertionError("must not open");},true,new long[0]);disabled.startCommonTravel();ok(disabled.commonTravelSeconds()==-1,"disabled safe");VerifyAsyncAudio.close(disabled);
  var failed=new GameAudio(path->{throw new IllegalStateException("simulated failure");},false,new long[0]);failed.startCommonTravel();VerifyAsyncAudio.drain(failed);ok(failed.commonTravelSeconds()==-1,"open failure fallback");VerifyAsyncAudio.close(failed);
  var entered=new CountDownLatch(1);var release=new CountDownLatch(1);var delayedBackend=new VerifyAsyncAudio.Backend();var delayed=new GameAudio(path->{entered.countDown();try{release.await(3,TimeUnit.SECONDS);}catch(Exception e){throw new RuntimeException(e);}return delayedBackend.apply(path);},false,new long[0]);
  delayed.startCommonTravel();ok(entered.await(2,TimeUnit.SECONDS),"async open started");ok(delayed.commonTravelSeconds()==-2,"pending clock");delayed.stopCommonTravel();release.countDown();VerifyAsyncAudio.drain(delayed);ok(delayedBackend.all.stream().allMatch(f->f.starts==0),"cancel suppresses late playback");VerifyAsyncAudio.close(delayed);
  System.out.println("PASS "+checks+" common soundtrack fake-device clock, revisit, cancellation and failure checks; no actual playback");
 }
}
