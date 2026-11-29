package timeescape.ui;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.lang.reflect.Proxy;
import java.nio.file.*;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import timeescape.core.*;
import timeescape.system.*;

/** Offline timeline/render and real device/session tests; never creates a Window. */
public final class VerifyCommonTravel162 {
 static int checks;
 static void ok(boolean b,String s){if(!b)throw new AssertionError(s);checks++;}
 static BufferedImage picture(int w,int h,int offset){var b=new BufferedImage(w,h,1);for(int y=0;y<h;y++)for(int x=0;x<w;x++)b.setRGB(x,y,((x+offset)%256<<16)|((y+offset)%256<<8)|((x+y+offset)%256));return b;}
 static BufferedImage paint(CommonTravelPanel p){var b=new BufferedImage(p.getWidth(),p.getHeight(),1);var g=b.createGraphics();p.printAll(g);g.dispose();return b;}
 static void same(BufferedImage a,BufferedImage b,String message){for(int y=0;y<a.getHeight();y+=17)for(int x=0;x<a.getWidth();x+=17)ok(a.getRGB(x,y)==b.getRGB(x,y),message);}
 static final class Sound implements CommonTravelPanel.Sound{double position=-1;int starts,stops;public void start(){starts++;}public double seconds(){return position;}public void stop(){stops++;}}
 static void panelTests(){
  for(int[] size:new int[][]{{1280,720},{1920,1080},{1700,720}}){
   var source=picture(size[0],size[1],0);var target=picture(size[0],size[1],80);var sound=new Sound();var arrival=new AtomicInteger();var done=new AtomicInteger();var clock=new AtomicLong();
   var p=new CommonTravelPanel(source,target,66,sound,arrival::incrementAndGet,done::incrementAndGet,clock::get);p.setSize(size[0],size[1]);p.start();p.start();same(paint(p),source,"exact departure bounds");
   p.advance(.89);ok(arrival.get()==0,"no early arrival");var black=paint(p);ok((black.getRGB(size[0]/2,size[1]/2)&0xffffff)==0,"black covers era swap");p.advance(.9);p.advance(.91);ok(arrival.get()==1,"single arrival");p.advance(1.65);same(paint(p),target,"exact destination without scale jump");p.advance(2.85);p.advance(3);p.cancel();ok(done.get()==1&&sound.starts==1&&sound.stops==1,"single completion and soundtrack");
  }
  for(int mode=0;mode<4;mode++){
   var clock=new AtomicLong();var sound=new Sound();sound.position=mode==0?-1:mode==1?-2:0;var arrival=new AtomicInteger();var done=new AtomicInteger();
   var p=new CommonTravelPanel(picture(32,18,0),picture(32,18,80),2,sound,arrival::incrementAndGet,done::incrementAndGet,clock::get);p.start();
   if(mode==3){p.cancel();clock.set(9_000_000_000L);p.tick();ok(arrival.get()==0&&done.get()==0,"cancel never replays arrival or completion");continue;}
   for(int i=1;i<=160;i++){clock.set(i*50_000_000L);p.tick();}
   ok(p.finished()&&arrival.get()==1&&done.get()==1,"missing/pending/stalled audio cannot hang travel");
  }
  var clock=new AtomicLong();var sound=new Sound();sound.position=0;
  var p=new CommonTravelPanel(picture(32,18,0),picture(32,18,80),2,sound,()->{},()->{},clock::get);p.start();clock.set(100_000_000L);sound.position=.4;p.tick();ok(p.seconds()==.4,"visual clock follows actual audio");p.cancel();
 }
 static <T>T edt(Callable<T> t)throws Exception{return VerifyController99.edt(t);}
 static void flow()throws Exception{
  Path dir=Files.createTempDirectory("travel162-");var slots=new SaveSlots(dir,ProgressCatalog.standard());slots.saveManual(SaveSlots.Slot.ONE,VerifyDevice114.ready().snapshot());
  var session=edt(()->new GameSession(dir));AtomicReference<Runnable> changed=new AtomicReference<>(),arrival=new AtomicReference<>(),finish=new AtomicReference<>();var stories=new AtomicInteger();var refresh=new AtomicInteger();var effects=new java.util.ArrayList<String>();
  GameView view=(GameView)Proxy.newProxyInstance(GameView.class.getClassLoader(),new Class<?>[]{GameView.class},(proxy,m,a)->switch(m.getName()){
   case "hasGameView","confirmExit"->true;case "isTravelling"->false;case "prepareGameView"->CompletableFuture.completedFuture(true);
   case "revealLoadedGame"->CompletableFuture.completedFuture(((java.util.function.BooleanSupplier)a[0]).getAsBoolean());
   case "openDevice"->{changed.set((Runnable)a[2]);yield null;}
   case "showTimeTravel"->{((Runnable)a[0]).run();arrival.set((Runnable)a[1]);finish.set((Runnable)a[2]);yield null;}
   case "refresh"->{refresh.incrementAndGet();yield null;}
   case "showStoryDialogue"->{stories.incrementAndGet();yield null;}
   default->null;
  });
  var controller=edt(()->new GameController(view,session,Map.of(),()->CompletableFuture.completedFuture(null),()->{},effects::add));
  ok(edt(()->controller.loadSlot(SaveSlots.Slot.ONE)).get(10,TimeUnit.SECONDS),"fixture loaded");
  for(String destination:new String[]{"past_1","present_1","past_1"}){
   edt(()->{controller.itemClicked("DEVICE");return null;});int previousRefresh=refresh.get(),previousStory=stories.get();var prior=edt(()->session.state().snapshot());
   edt(()->{var device=new DeviceActions(session.state(),false,()->{},changed.get(),null);ok(!device.canTravelTo("future_1"),"future gate retained");device.travelTo("future_1");ok(session.state().snapshot().equals(prior),"locked travel has no changes");ok(device.canTravelTo(destination),"unlocked route");device.travelTo(destination);device.travelTo(destination);return null;});
   var committed=edt(()->session.state().snapshot());ok(refresh.get()==previousRefresh+1,"one refresh/save request per committed move");ok(stories.get()==previousStory,"story waits for soundtrack end");
   edt(session::saveAuto).get(10,TimeUnit.SECONDS);ok(slots.load(SaveSlots.Slot.AUTO).state().snapshot().equals(committed),"destination and flags persisted before effect finishes");
   edt(()->{arrival.get().run();finish.get().run();return null;});ok(edt(()->session.state().snapshot()).equals(committed),"arrival has no duplicate rewards, consumption or state changes");
   ok(stories.get()==1,"first-visit dialogue exactly once across revisits");
  }
  ok(!effects.contains("time_travel"),"old travel sound not duplicated with mixed track");edt(()->{session.close();return null;});
 }
 public static void main(String[] args)throws Exception{ok(GraphicsEnvironment.isHeadless(),"headless only");edt(()->{panelTests();return null;});flow();System.out.println("PASS "+checks+" common travel timeline/pixel, audio-fallback, device/session/save assertions; no game or audio devices");}
}
