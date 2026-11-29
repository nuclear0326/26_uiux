package timeescape.ui;
import java.awt.GraphicsEnvironment;
import java.nio.file.*;
import java.lang.reflect.*;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import javax.swing.*;
import timeescape.core.*;
import timeescape.model.Era;
import timeescape.puzzle.*;
import timeescape.system.*;

public final class VerifyPowerRestoration163 {
 static int checks;static void ok(boolean b,String s){if(!b)throw new AssertionError(s);checks++;}
 static final class Sound implements PowerRestorationPlayback.Sound{int starts,stops;double time=-1;public void start(){starts++;}public double seconds(){return time;}public void stop(){stops++;}}
 static <T>T edt(Callable<T> task)throws Exception{return VerifyController99.edt(task);}
 static Object field(Object o,String name)throws Exception{var f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}
 static void tick(GameScenePanel p)throws Exception{var m=GameScenePanel.class.getDeclaredMethod("updateLighting");m.setAccessible(true);m.invoke(p);}
 static void timelines()throws Exception{
  try(var in=PowerRestoration.class.getResourceAsStream("/assets/audio/power_restore_curve.txt")){var values=new String(in.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8).lines().mapToDouble(Double::parseDouble).toArray();for(int i=0;i<=400;i++)ok(Math.abs(PowerRestoration.level(i*.01)-values[i])<1e-6,"approved curve sample");}
  for(int mode=0;mode<4;mode++){
   var sound=new Sound();sound.time=mode==0?-1:mode==1?-2:0;var now=new AtomicLong();var follower=new PowerRestorationPlayback(sound,now::get);follower.start();follower.start();ok(sound.starts==1,"idempotent start");
   if(mode==3){sound.time=.91;now.set(100_000_000);ok(follower.seconds()==.91,"follows audio rather than wall time");follower.cancel();follower.cancel();ok(sound.stops==1,"idempotent stop");continue;}
   double result=0;for(int i=1;i<=140;i++){now.set(i*50_000_000L);result=follower.seconds();}ok(result>=4,"silent/pending/stalled clock reaches full brightness");follower.cancel();
  }
  var sound=new Sound();var now=new AtomicLong();var p=new GameScenePanel(id->{},new LabWindowWeather(),new PowerRestorationPlayback(sound,now::get));p.setEra(Era.PRESENT);p.restorePowered(false);p.setPowered(true);p.setPowered(true);ok(sound.starts==1,"one restoration for changed flag only");
  sound.time=.91;now.set(100_000_000);tick(p);ok(Math.abs((Float)field(p,"lightLevel")-PowerRestoration.level(.91))<1e-6,"actual scene follows sound cue");
  p.restorePowered(true);ok(sound.stops==1&&(Float)field(p,"lightLevel")==1&&!((Timer)field(p,"lightingTimer")).isRunning(),"load settles and stops current effect");p.setPowered(true);p.setEra(Era.PAST);p.setEra(Era.PRESENT);p.restorePowered(true);ok(sound.starts==1,"reload/revisit never replays");
  p.restorePowered(false);p.setPowered(true);p.removeNotify();ok(sound.starts==2&&sound.stops==2,"hidden/removed scene cancels sound");
 }
 static void flow()throws Exception{
  Path dir=Files.createTempDirectory("power163-");var slots=new SaveSlots(dir,ProgressCatalog.standard());var dark=GameState.newGame();dark.takePrototype();dark.usePrototype();slots.saveManual(SaveSlots.Slot.ONE,dark.snapshot());
  var sound=new Sound();var scene=edt(()->new GameScenePanel(id->{},new LabWindowWeather(),new PowerRestorationPlayback(sound,System::nanoTime)));
  var updater=edt(()->{var inventory=new InventoryPanel(id->{});var missions=new MissionPanel();var hud=new GameHud(scene,missions,inventory,()->{},()->{},()->{},effect->{});return new GameViewUpdater(scene,missions,hud,inventory);});
  var session=edt(()->new GameSession(dir));var refresh=new AtomicInteger();var result=new AtomicReference<>(PuzzleResult.CANCELLED);
  GameView view=(GameView)Proxy.newProxyInstance(GameView.class.getClassLoader(),new Class<?>[]{GameView.class},(p,m,a)->switch(m.getName()){
   case "hasGameView","confirmExit"->true;case "isTravelling"->false;case "prepareGameView"->CompletableFuture.completedFuture(true);
   case "revealLoadedGame"->CompletableFuture.completedFuture(((java.util.function.BooleanSupplier)a[0]).getAsBoolean());
   case "restoreScene"->{GameState s=(GameState)a[0];scene.setEra(s.era());scene.restorePowered(s.powered());yield null;}
   case "refresh"->{updater.refresh((GameState)a[0],(boolean)a[1]);refresh.incrementAndGet();yield null;}
   default->null;
  });
  String kind=dark.catalog().steps().get("PZ004").kind();var controller=edt(()->new GameController(view,session,Map.of(kind,step->result.get()),()->CompletableFuture.completedFuture(null),()->{},effect->{}));
  ok(edt(()->controller.loadSlot(SaveSlots.Slot.ONE)).get(8,TimeUnit.SECONDS),"dark fixture loaded");ok(sound.starts==0,"no sound on loading blackout");var before=edt(()->session.state().snapshot());int count=refresh.get();
  ok(edt(()->controller.runPuzzle("PZ004"))==PuzzleRunner.Outcome.CANCELLED,"unfinished wires cancel");ok(edt(()->session.state().snapshot()).equals(before)&&sound.starts==0&&refresh.get()==count,"no reward, restore sound or refresh before full completion");
  result.set(PuzzleResult.SOLVED);ok(edt(()->controller.runPuzzle("PZ004"))==PuzzleRunner.Outcome.COMPLETED,"full wires complete");ok(sound.starts==1&&refresh.get()==count+1,"one sound and one completion refresh");
  edt(session::saveAuto).get(8,TimeUnit.SECONDS);var saved=slots.load(SaveSlots.Slot.AUTO).state();ok(saved.done("PZ004")&&saved.powered(),"completed puzzle and power autosaved before sound ends");
  ok(edt(()->controller.runPuzzle("PZ004"))==PuzzleRunner.Outcome.IGNORED&&sound.starts==1,"no duplicate completion");
  ok(edt(()->controller.loadSlot(SaveSlots.Slot.AUTO)).get(8,TimeUnit.SECONDS),"restored save loaded");ok(sound.starts==1&&edt(()->session.state().snapshot()).equals(saved.snapshot()),"reload retains progress/items with no effect replay");
  edt(()->{scene.removeNotify();session.close();return null;});
 }
 public static void main(String[] args)throws Exception{ok(GraphicsEnvironment.isHeadless(),"headless only");edt(()->{timelines();return null;});flow();System.out.println("PASS "+checks+" approved curve/audio clock, cancellation, actual completion/auto-save/reload checks; no game or device");}
}
