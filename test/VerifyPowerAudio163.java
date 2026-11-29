package timeescape.system;
import java.util.concurrent.*;
import javax.swing.SwingUtilities;
public final class VerifyPowerAudio163 {
 static int checks;static void ok(boolean b,String s){if(!b)throw new AssertionError(s);checks++;}
 public static void main(String[] args)throws Exception{
  var backend=new VerifyAsyncAudio.Backend();var audio=new GameAudio(backend,false,new long[0]);
  SwingUtilities.invokeAndWait(audio::startPowerRestoration);VerifyAsyncAudio.drain(audio);var clip=backend.by.get("sfx/power_restore.wav");ok(clip.starts==1,"one original track");clip.us=910000;Thread.sleep(70);ok(audio.powerRestorationSeconds()==.91,"original sound clock");
  var gains=GameAudio.class.getDeclaredField("baseGains");gains.setAccessible(true);ok(((java.util.Map<?,?>)gains.get(audio)).get(clip.clip).equals(1f),"unity base gain preserves approved level");
  audio.stopPowerRestoration();VerifyAsyncAudio.drain(audio);ok(!clip.running&&audio.powerRestorationSeconds()==-1,"stop resets");audio.startPowerRestoration();VerifyAsyncAudio.drain(audio);ok(clip.starts==2&&clip.us==0&&backend.counts.get("sfx/power_restore.wav").get()==1,"new game can reuse original cached clip");clip.failPosition=true;Thread.sleep(70);ok(audio.powerRestorationSeconds()==-1,"lost device allows visual fallback");VerifyAsyncAudio.close(audio);ok(!backend.wrong.get()&&backend.all.stream().noneMatch(f->f.open),"worker-only access and cleanup");
  var broken=new GameAudio(path->{throw new IllegalStateException("simulated open failure");},false,new long[0]);broken.startPowerRestoration();VerifyAsyncAudio.drain(broken);ok(broken.powerRestorationSeconds()==-1,"open failure fallback");VerifyAsyncAudio.close(broken);
  var entered=new CountDownLatch(1);var release=new CountDownLatch(1);var lateBackend=new VerifyAsyncAudio.Backend();var late=new GameAudio(path->{entered.countDown();try{release.await(3,TimeUnit.SECONDS);}catch(Exception e){throw new RuntimeException(e);}return lateBackend.apply(path);},false,new long[0]);late.startPowerRestoration();ok(entered.await(2,TimeUnit.SECONDS)&&late.powerRestorationSeconds()==-2,"pending initialization");late.stopPowerRestoration();release.countDown();VerifyAsyncAudio.drain(late);ok(lateBackend.all.stream().allMatch(f->f.starts==0),"no late playback after restore/cancel");VerifyAsyncAudio.close(late);
  var disabled=new GameAudio(path->{throw new AssertionError("no device");},true,new long[0]);disabled.startPowerRestoration();ok(disabled.powerRestorationSeconds()==-1,"headless or disabled fallback");VerifyAsyncAudio.close(disabled);
  System.out.println("PASS "+checks+" original power audio timing/gain/cache/cancel/failure checks; fake devices only");
 }
}
