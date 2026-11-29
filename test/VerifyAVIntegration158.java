package timeescape.ui;

import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import javax.sound.sampled.AudioSystem;
import timeescape.core.*;
import timeescape.model.Era;
import timeescape.puzzle.PuzzleResult;
import timeescape.system.SaveSlots;

/** Real handlers and offscreen components; sound events are captured, never played. */
public final class VerifyAVIntegration158 {
 static int checks;
 static void ok(boolean value,String message){if(!value)throw new AssertionError(message);checks++;}
 static <T>T edt(Callable<T> action)throws Exception{return VerifyController99.edt(action);}
 static <T>T waitFor(CompletableFuture<T> future)throws Exception{return VerifyController99.waitFor(future);}
 static long count(List<String> events,String name){return events.stream().filter(name::equals).count();}
 static void menus()throws Exception{
  List<String> sounds=new ArrayList<>();GameScenePanel scene=new GameScenePanel(id->{});
  GameHud hud=new GameHud(scene,new MissionPanel(),new InventoryPanel(id->{}),()->{},()->{},()->{},sounds::add);
  try{
   VerifyItemDrag153.render(hud,1280,800);hud.openNotebook("records");
   VerifyItemDrag153.render(hud,1280,800);ok(sounds.isEmpty(),"opening notebook is silent");
   hud.openNotebook("inventory");hud.notebook.finishTurn();ok(sounds.equals(List.of("notebook_turn")),"B4 once per actual page turn");
   hud.openNotebook("inventory");VerifyItemDrag153.render(hud,1280,800);ok(sounds.size()==1,"same page and repaint are silent");
   hud.openNotebook("records");hud.notebook.finishTurn();hud.closeNotebook();ok(count(sounds,"notebook_turn")==2,"reverse turn once, closing silent");
   hud.openGameMenu();hud.openGameMenu();ok(count(sounds,"ui_click")==1,"E2 only on hidden-to-visible menu transition");
   var busy=GameMenuOverlay.class.getDeclaredField("busy");busy.setAccessible(true);busy.setBoolean(hud.gameMenu,true);
   hud.closeGameMenu();ok(hud.gameMenu.isVisible()&&count(sounds,"file_select")==0,"busy menu cannot close or sound");
   busy.setBoolean(hud.gameMenu,false);hud.closeGameMenu();hud.closeGameMenu();ok(count(sounds,"file_select")==1,"E3 exactly once on actual close");
   hud.dialogue.setVisible(true);hud.openGameMenu();ok(count(sounds,"ui_click")==1,"blocked menu emits no sound");hud.dialogue.setVisible(false);
  }finally{hud.removeNotify();}
 }
 static void attachment()throws Exception{
  try(var ui=new VerifyItemDrag153.Ui(1280,800)){
   var row=ui.begin();ui.drop(row,new Point(10,10));ok(count(ui.host.events,"sound:item_use")==0,"outside drop silent");
   row=ui.begin();ui.esc();ui.drop(row,ui.target());ok(count(ui.host.events,"sound:item_use")==0,"cancel and late release silent");
   row=ui.begin();ui.drop(row,ui.target());ok(count(ui.host.events,"sound:item_use")==1,"successful real drag plays combined I3/V1 once");
   ok(count(ui.host.events,"sound:device_repair")==0&&ui.host.saves==1,"no previous repair sound or duplicate save");
   ui.host.current=GameState.restore(ui.host.current.catalog(),ui.host.current.snapshot());ok(ui.items.prepareSpareInstall()==null&&count(ui.host.events,"sound:item_use")==1,"restoring completed snapshot does not replay attachment");
  }
  try(var host=new VerifyInteractions97.Host()){
   host.current=VerifyItemDrag153.ready();var items=new ItemUseHandler(host);items.use("TUNED_SPARE");
   ok(count(host.events,"sound:item_use")==0,"selection alone is not attachment");
   items.use("DEVICE");var actions=new DeviceActions(host.deviceState,host.deviceSelection,()->{},host.changed,host.intro);int saves=host.saves;
   actions.activate();actions.activate();ok(count(host.events,"sound:item_use")==1&&host.saves==saves+1,"legacy button attachment commits sound and save once");
  }
 }
 static void finalCore()throws Exception{
  Path dir=Files.createTempDirectory("av158-core-");SaveSlots disk=new SaveSlots(dir,ProgressCatalog.standard());
  disk.saveManual(SaveSlots.Slot.ONE,VerifyEnding128.ready().snapshot());GameSession session=edt(()->new GameSession(dir));
  var view=new VerifyController99.View();List<String> sounds=new ArrayList<>();AtomicBoolean cancel=new AtomicBoolean(true);
  GameController controller=edt(()->new GameController(view,session,Map.of("future_socket",step->{
   if(cancel.get())return PuzzleResult.CANCELLED;
   AtomicLong time=new AtomicLong();AtomicBoolean solved=new AtomicBoolean();
   EndingEchoPanel panel=new EndingEchoPanel(()->solved.set(true),time::get);
   try{panel.ready(EndingEchoPanel.loadImages());VerifyEnding128.paint(panel,1120,630);VerifyEnding128.solve(panel,time);return PuzzleResult.from(solved.get());}
   finally{panel.cancel();}
  }),()->CompletableFuture.completedFuture(null),()->{},sounds::add));
  try{
   waitFor(edt(()->controller.loadSlot(SaveSlots.Slot.ONE)));edt(()->{controller.sceneClicked("FUTURE_CORE");return null;});
   ok(count(sounds,"item_use")==0&&session.state().has("CORE_ASSEMBLY"),"cancelled ending does not consume or sound");
   cancel.set(false);int refresh=view.refreshes;edt(()->{controller.sceneClicked("FUTURE_CORE");return null;});waitFor(edt(controller::summaries));
   ok(count(sounds,"item_use")==0&&count(sounds,"device_repair")==0,"ending uses frequency feedback, not mechanical attachment");
   ok(session.state().isEscaped()&&!session.state().has("CORE_ASSEMBLY")&&view.ends==1&&view.refreshes==refresh+1,"latest ending chain and one refresh preserved");
   var saved=session.state().snapshot();ok(disk.load(SaveSlots.Slot.AUTO).state().snapshot().equals(saved),"autosave contains full ending state");
   edt(()->{controller.runPuzzle("PZ026");return null;});waitFor(edt(()->controller.loadSlot(SaveSlots.Slot.AUTO)));
   ok(count(sounds,"item_use")==0&&view.ends==1&&session.state().snapshot().equals(saved),"repeat and load replay neither sound nor ending");
  }finally{edt(()->{session.close();return null;});}
 }
 static final class VisibleHost extends javax.swing.JPanel {
  boolean showing;public boolean isShowing(){return showing;}
 }
 static Object field(Object obj,String name)throws Exception{var f=GameScenePanel.class.getDeclaredField(name);f.setAccessible(true);return f.get(obj);}
 static void lifecycle()throws Exception{
  GameScenePanel scene=new GameScenePanel(id->{});scene.setEra(Era.PAST);VisibleHost host=new VisibleHost();host.add(scene);
  var sync=GameScenePanel.class.getDeclaredMethod("syncBackgroundMotion");sync.setAccessible(true);
  var update=GameScenePanel.class.getDeclaredMethod("updateBackgroundMotion");update.setAccessible(true);
  var timer=(javax.swing.Timer)field(scene,"backgroundMotionTimer");
  try{
   sync.invoke(scene);ok(!timer.isRunning(),"hidden scene timer stopped");host.showing=true;scene.addNotify();sync.invoke(scene);ok(timer.isRunning(),"visible lightweight scene timer starts without a window");
   var tick=GameScenePanel.class.getDeclaredField("backgroundMotionTick");tick.setAccessible(true);tick.setLong(scene,System.nanoTime()-500_000_000L);
   double before=(double)field(scene,"backgroundMotionSeconds");update.invoke(scene);double now=(double)field(scene,"backgroundMotionSeconds");
   ok(now>before&&now-before<=.100001,"large elapsed time capped to avoid jump");
   scene.setInputBlocked(true);update.invoke(scene);ok(!timer.isRunning()&&(double)field(scene,"backgroundMotionSeconds")==now,"modal input block freezes motion");
   scene.setInputBlocked(false);ok(timer.isRunning(),"visible unblock resumes");host.showing=false;sync.invoke(scene);ok(!timer.isRunning(),"hidden scene stops again");
  }finally{scene.removeNotify();ok(!timer.isRunning(),"removal stops timer");}
 }
 static void assets()throws Exception{
  for(String name:List.of("notebook_turn","item_use")){
   try(var stream=AudioSystem.getAudioInputStream(Path.of("src/assets/audio/sfx/"+name+".wav").toFile())){
    ok(stream.getFormat().getSampleRate()==44100&&stream.getFrameLength()>0,"approved WAV decodes without audio device");
   }
  }
  for(String name:List.of("NOTEBOOK_MENU_CREDITS.txt","ITEM_USE_CREDITS.txt"))ok(Files.size(Path.of("src/assets/audio/"+name))>100,"credits retained");
 }
 public static void main(String[] args)throws Exception{
  ok(GraphicsEnvironment.isHeadless(),"headless required");assets();edt(()->{GameFonts.installDefaults();menus();attachment();lifecycle();return null;});finalCore();
  System.out.println("PASS "+checks+" approved AV integration, real drag, fullscreen ending, save/load and timer assertions; no windows or audio device playback.");
 }
}
