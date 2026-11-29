package timeescape.ui;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.lang.reflect.Proxy;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.BooleanSupplier;
import javax.swing.*;
import timeescape.core.*;
import timeescape.system.*;

/** Fake-clock panel tests and real isolated save/controller flow; no windows/devices. */
public final class VerifyContinueFade161 {
 static int checks;
 static void ok(boolean value,String text){if(!value)throw new AssertionError(text);checks++;}
 static <T>T edt(Callable<T> task)throws Exception{return VerifyController99.edt(task);}
 static <T>T waitFor(CompletableFuture<T> task)throws Exception{return task.get(10,TimeUnit.SECONDS);}
 static BufferedImage render(ContinueFadePanel p,Color under){BufferedImage b=new BufferedImage(p.getWidth(),p.getHeight(),BufferedImage.TYPE_INT_RGB);var g=b.createGraphics();g.setColor(under);g.fillRect(0,0,b.getWidth(),b.getHeight());p.printAll(g);g.dispose();return b;}
 static void pixels(BufferedImage b,Color color,String message){for(int y=0;y<b.getHeight();y+=13)for(int x=0;x<b.getWidth();x+=13)if(b.getRGB(x,y)!=color.getRGB())throw new AssertionError(message);checks++;}
 static void panels(){
  for(int[] size:new int[][]{{1280,720},{1500,880},{1920,1080},{1700,720}}){
   AtomicLong clock=new AtomicLong();AtomicInteger restores=new AtomicInteger(),finishes=new AtomicInteger();Color old=new Color(180,145,100),saved=new Color(25,40,51);
   BufferedImage source=new BufferedImage(size[0],size[1],BufferedImage.TYPE_INT_RGB);var g=source.createGraphics();g.setColor(old);g.fillRect(0,0,size[0],size[1]);g.dispose();
   ContinueFadePanel[] ref=new ContinueFadePanel[1];
   ContinueFadePanel p=new ContinueFadePanel(source,()->{pixels(render(ref[0],saved),Color.BLACK,"restore only under full black");restores.incrementAndGet();return true;},(success,error)->{ok(success&&error==null,"successful finish");finishes.incrementAndGet();},clock::get);ref[0]=p;p.setSize(size[0],size[1]);p.start();p.start();
   pixels(render(p,saved),old,"original selection visible before fade");clock.set(100_000_000);ok(Math.abs(p.blackOpacity()-.5)<1e-8,"half out");p.advance();ok(restores.get()==0,"no early state change");
   clock.set(200_000_000);p.advance();ok(restores.get()==1&&p.phase()==ContinueFadePanel.Phase.IN,"one restore at black");pixels(render(p,saved),Color.BLACK,"full black after swap");
   clock.set(400_000_000);p.advance();ok(Math.abs(p.blackOpacity()-.5)<1e-8,"half in");
   clock.set(600_000_000);p.advance();pixels(render(p,saved),saved,"exact saved screen including blackout");p.advance();p.cancel();ok(restores.get()==1&&finishes.get()==1,"exactly once cleanup");
  }
  for(int mode=0;mode<3;mode++){
   int test=mode;AtomicLong clock=new AtomicLong();AtomicInteger restored=new AtomicInteger(),finished=new AtomicInteger();
   ContinueFadePanel p=new ContinueFadePanel(new BufferedImage(2,2,1),()->{restored.incrementAndGet();if(test==2)throw new IllegalStateException("test");return false;},(success,error)->{ok(!success,"cancel/failure not success");ok((error!=null)==(test==2),"error propagated");finished.incrementAndGet();},clock::get);
   p.start();if(mode==0)p.cancel();else{clock.set(200_000_000);p.advance();}p.cancel();p.advance();ok(finished.get()==1&&restored.get()==(mode==0?0:1),"no replay after cancel/failure");
  }
 }
 static void controller()throws Exception{
  GameState dark=GameState.newGame();dark.takePrototype();dark.usePrototype();
  GameState lit=GameState.newGame();lit.takePrototype();lit.usePrototype();lit.complete("PZ004");
  GameState past=VerifyDevice114.ready();past.moveToPast();GameState future=VerifyEnding128.ready();
  for(GameState expected:new GameState[]{dark,lit,past,future}){
   Path dir=Files.createTempDirectory("continue161-");SaveSlots slots=new SaveSlots(dir,ProgressCatalog.standard());slots.saveManual(SaveSlots.Slot.ONE,expected.snapshot());
   GameSession session=edt(()->new GameSession(dir));AtomicReference<BooleanSupplier> restore=new AtomicReference<>();CompletableFuture<Boolean> reveal=new CompletableFuture<>();CountDownLatch prepared=new CountDownLatch(1);AtomicInteger refresh=new AtomicInteger(),shown=new AtomicInteger(),story=new AtomicInteger();
   GameView view=(GameView)Proxy.newProxyInstance(GameView.class.getClassLoader(),new Class<?>[]{GameView.class},(proxy,method,args)->{
    return switch(method.getName()){
     case "prepareGameView"->CompletableFuture.completedFuture(true);
     case "revealLoadedGame"->{restore.set((BooleanSupplier)args[0]);prepared.countDown();yield reveal;}
     case "hasGameView","confirmExit"->true;
     case "isTravelling"->false;
     case "refresh"->{refresh.incrementAndGet();yield null;}
     case "showGame"->{shown.incrementAndGet();yield null;}
     case "showOpeningTutorial","showFailureDialogue","showStoryDialogue","showEndingStory","showEnding"->{story.incrementAndGet();yield null;}
     default->null;
    };
   });
   GameController c=edt(()->new GameController(view,session,Map.of(),()->CompletableFuture.completedFuture(null),()->{},effect->{}));
   var before=edt(()->session.state().snapshot());CompletableFuture<Boolean> pending=edt(()->c.loadSlot(SaveSlots.Slot.ONE));ok(prepared.await(10,TimeUnit.SECONDS),"load prepared");
   ok(edt(()->session.state().snapshot()).equals(before)&&refresh.get()==0,"no state replacement before black");ok(!waitFor(edt(()->c.loadSlot(SaveSlots.Slot.ONE))),"duplicate blocked");
   ok(edt(()->restore.get().getAsBoolean()),"restore accepted");ok(!pending.isDone(),"load UI busy until reveal finished");
   edt(()->{reveal.complete(true);return null;});ok(waitFor(pending),"load succeeds");waitFor(edt(session::saveAuto));
   ok(edt(()->session.state().snapshot()).equals(expected.snapshot()),"progress/items/rooms/dialogue flags/power unchanged");ok(slots.load(SaveSlots.Slot.AUTO).state().snapshot().equals(expected.snapshot()),"autosave preserved");ok(refresh.get()==1&&shown.get()==1&&story.get()==0,"one refresh, no introduction or ending replay");
   edt(()->{session.close();return null;});
  }
 }
 public static void main(String[] args)throws Exception{
  ok(GraphicsEnvironment.isHeadless(),"no windows");edt(()->{panels();return null;});controller();System.out.println("PASS "+checks+" continue fade, blackout, four-era save/controller checks; no game/audio launched");
 }
}
