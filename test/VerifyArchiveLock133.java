package timeescape.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import timeescape.core.*;
import timeescape.model.Era;
import timeescape.puzzle.*;
import timeescape.scene.*;
import timeescape.system.*;

/** Production panel events and real controller/save queue, never opens a window. */
public final class VerifyArchiveLock133 {
 static int checks;
 static void ok(boolean value,String message){if(!value)throw new AssertionError(message);checks++;}
 static <T>T edt(Callable<T> work)throws Exception{return VerifyController99.edt(work);}
 static <T>T waitFor(CompletableFuture<T> future)throws Exception{return future.get(10,TimeUnit.SECONDS);}
 static void layout(Container c){c.doLayout();for(Component child:c.getComponents())if(child instanceof Container a)layout(a);}
 static BufferedImage paint(JComponent c,int w,int h){c.setSize(w,h);layout(c);BufferedImage image=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);Graphics2D g=image.createGraphics();c.printAll(g);g.dispose();return image;}
 static void event(ArchiveLockPanel p,int id,Point at){p.board.dispatchEvent(new MouseEvent(p.board,id,System.currentTimeMillis(),id==MouseEvent.MOUSE_DRAGGED?MouseEvent.BUTTON1_DOWN_MASK:0,at.x,at.y,1,false,id==MouseEvent.MOUSE_DRAGGED?MouseEvent.NOBUTTON:MouseEvent.BUTTON1));}
 static void drag(ArchiveLockPanel p,int pin,double y){event(p,MouseEvent.MOUSE_PRESSED,p.board.screen(ArchiveLockArt.XS[pin],p.model.position(pin)+28));event(p,MouseEvent.MOUSE_DRAGGED,p.board.screen(ArchiveLockArt.XS[pin],y+28));event(p,MouseEvent.MOUSE_RELEASED,p.board.screen(ArchiveLockArt.XS[pin],y+28));}
 static GameState before(){GameState s=VerifyDevice114.ready();s.moveToPast();s.complete("ACT_READ_PAST_MEMO");s.complete("PZ022");s.complete("ACT_READ_ARCHIVE");return s;}
 static void rules(){
  var m=new ArchiveLockPuzzle();ok(m.fixedCount()==0&&!m.allFixed(),"fresh five independent pins");
  ok(!m.adjust(-1,225)&&!m.adjust(0,Double.NaN)&&!m.adjust(5,225)&&!m.release(5),"invalid input cannot mutate");
  m.adjust(0,225);ok(m.release(0)&&m.fixed(0),"aligned release fixes pin");ok(!m.adjust(0,300)&&!m.release(0),"fixed pin protected");
  m.adjust(1,217.9);ok(!m.release(1)&&m.fixedCount()==1&&m.position(1)==new ArchiveLockPuzzle().position(1),"overshoot resets only this pin");
  for(int i=1;i<5;i++){m.adjust(i,225+(i%2==0?7:-7));ok(m.release(i),"both tolerance boundaries accepted");}
  ok(m.allFixed(),"five aligned pins");m.reset();ok(m.fixedCount()==0,"reset clears partial state");
  var s=VerifyDevice114.ready();s.moveToPast();ok(!s.available("PZ032")&&InteractionHint.of(s,"PAST_ARCHIVE")==InteractionHint.LATER,"cabinet locked before journal");
  s.complete("ACT_READ_PAST_MEMO");s.complete("PZ022");ok(!s.available("PZ032"),"book possession alone is insufficient");s.complete("ACT_READ_ARCHIVE");
  ok(s.available("PZ032")&&InteractionHint.of(s,"PAST_ARCHIVE")==InteractionHint.READY,"journal read opens cabinet puzzle and highlight");
  s.enterRoom("present_1");ok(!s.available("PZ023"),"new runs cannot skip cabinet before clock");s.enterRoom("past_1");s.complete("PZ032");
  ok(s.has("CORE_BLUEPRINT_PIECES")&&s.isItemUnread("CORE_BLUEPRINT_PIECES")&&s.has("ARCHIVE_LOG")&&!s.roomUnlocked("future_1"),"pieces unread, journal preserved, no future reward");
  ok(InteractionHint.of(s,"PAST_ARCHIVE")==InteractionHint.NONE,"completed object stops highlighting");
  var snapshot=s.snapshot();s.complete("PZ032");ok(snapshot.equals(s.snapshot()),"completion cannot be farmed");
  ok(s.available("PZ027"),"cabinet unlocks core restoration");s.complete("PZ027");s.enterRoom("present_1");ok(s.available("PZ023"),"current route remains reachable after restoration");
 }
 static void panels()throws Exception{
  for(int[] size:new int[][]{{1120,820},{1000,820},{900,760}}){
   AtomicInteger solved=new AtomicInteger(),closed=new AtomicInteger();var p=new ArchiveLockPanel(solved::incrementAndGet,closed::incrementAndGet);paint(p,size[0],size[1]);
   ok(!p.action.isEnabled(),"open disabled initially");drag(p,0,225);ok(p.model.fixedCount()==1&&solved.get()==0,"real drag fixes without committing");
   drag(p,1,174);ok(p.model.fixedCount()==1&&p.model.position(1)==new ArchiveLockPuzzle().position(1),"wrong drag retains other pins");
   for(int i=1;i<5;i++)drag(p,i,225);
   ok(p.model.allFixed()&&p.action.isEnabled()&&solved.get()==0,"last pin only enables open");
   p.action.doClick(0);p.action.doClick(0);p.reset.doClick(0);p.developerSkip();drag(p,2,300);ok(solved.get()==1&&p.model.allFixed(),"one completion and finished input guarded");
   var cancel=new ArchiveLockPanel(()->{throw new AssertionError("cancel solved");},closed::incrementAndGet);paint(cancel,size[0],size[1]);drag(cancel,0,225);cancel.getActionMap().get("archive-close").actionPerformed(null);cancel.getActionMap().get("archive-close").actionPerformed(null);cancel.developerSkip();ok(closed.get()==1,"Escape closes exactly once");
   var fresh=new ArchiveLockPanel(()->{},()->{});ok(fresh.model.fixedCount()==0,"reopen discards partial puzzle state");
   paint(fresh,size[0],size[1]);event(fresh,MouseEvent.MOUSE_PRESSED,fresh.board.screen(234,301));event(fresh,MouseEvent.MOUSE_DRAGGED,fresh.board.screen(234,253));event(fresh,MouseEvent.MOUSE_RELEASED,new Point(-1,-1));ok(fresh.model.fixedCount()==0,"release outside board cannot fix pin");
   var skip=new ArchiveLockPanel(solved::incrementAndGet,()->{});skip.developerSkip();skip.developerSkip();ok(solved.get()==2,"shared developer skip completes once");
  }
 }
 static void controller()throws Exception{
  Path dir=Files.createTempDirectory("archive133-save-");SaveSlots disk=new SaveSlots(dir,ProgressCatalog.standard());GameState initial=before();disk.saveManual(SaveSlots.Slot.ONE,initial.snapshot());
  GameSession session=edt(()->new GameSession(dir));var view=new VerifyController99.View();AtomicBoolean cancel=new AtomicBoolean(true);AtomicInteger launches=new AtomicInteger();
  GameController controller=edt(()->new GameController(view,session,Map.of("archive_lock",step->{
   launches.incrementAndGet();AtomicInteger solved=new AtomicInteger();var p=new ArchiveLockPanel(solved::incrementAndGet,()->{});paint(p,1000,820);
   for(int i=0;i<(cancel.get()?2:5);i++)drag(p,i,225);
   ok(!session.state().done("PZ032")&&!session.state().has("CORE_BLUEPRINT_PIECES"),"partial and full alignment cannot grant before open");
   if(cancel.get()){p.cancelSession();return PuzzleResult.CANCELLED;}
   p.action.doClick(0);p.action.doClick(0);return PuzzleResult.from(solved.get()==1);
  }),()->CompletableFuture.completedFuture(null),()->{}));
  try{
   ok(waitFor(edt(()->controller.loadSlot(SaveSlots.Slot.ONE))),"load prerequisite checkpoint");waitFor(edt(session::saveAuto));var before=session.state().snapshot();
   edt(()->{controller.sceneClicked("PAST_ARCHIVE");return null;});waitFor(edt(session::saveAuto));ok(before.equals(session.state().snapshot()),"cancel has no completion or reward");
   cancel.set(false);int refreshes=view.refreshes;edt(()->{controller.sceneClicked("PAST_ARCHIVE");return null;});waitFor(edt(session::summaries));
   ok(session.state().done("PZ032")&&view.refreshes==refreshes+1&&session.state().has("CORE_BLUEPRINT_PIECES"),"real callback grants once and refreshes once");
   var loaded=disk.load(SaveSlots.Slot.AUTO).state();ok(loaded.snapshot().equals(session.state().snapshot()),"controller autosave includes reward and completed flag");
   int launchesBefore=launches.get();edt(()->{controller.sceneClicked("PAST_ARCHIVE");return null;});ok(launches.get()==launchesBefore,"completed object never relaunches");
   ok(loaded.isItemUnread("CORE_BLUEPRINT_PIECES"),"unread item persists on auto load");loaded.markItemRead("CORE_BLUEPRINT_PIECES");disk.saveManual(SaveSlots.Slot.TWO,loaded.snapshot());ok(!disk.load(SaveSlots.Slot.TWO).state().isItemUnread("CORE_BLUEPRINT_PIECES"),"read state persists in manual slot");
   ok(loaded.available("PZ027"),"next restoration stage survives reload");
   // Pre-feature saves at or after the clock retain earned progress without phantom rewards.
   var old=before();old=GameState.restore(old.catalog(),new GameState.Snapshot(2,"present_1",new HashSet<String>(){{addAll(initial.snapshot().completed());add("PZ023");}},Set.of("DEVICE","ARCHIVE_LOG","CLOCK_RECORD"),initial.snapshot().flags(),Set.of("present_1","past_1"),Set.of()));
   ok(old.available("PZ008")&&!old.has("CORE_BLUEPRINT_PIECES")&&TimeTravelGuide.goal(old).contains("보관함"),"old progress preserved; missing research is now explicitly guided without phantom rewards");
  }finally{edt(()->{session.close();return null;});}
 }
 static void images(Path out)throws Exception{
  Files.createDirectories(out);var p=new ArchiveLockPanel(()->{},()->{});paint(p,1000,820);drag(p,0,225);
  event(p,MouseEvent.MOUSE_PRESSED,p.board.screen(382,p.model.position(1)+28));event(p,MouseEvent.MOUSE_DRAGGED,p.board.screen(382,249+28));
  ImageIO.write(paint(p,1000,820),"png",out.resolve("01-puzzle-applied.png").toFile());event(p,MouseEvent.MOUSE_RELEASED,p.board.screen(382,277));
  for(int i=1;i<5;i++)drag(p,i,225);ImageIO.write(paint(p,1000,820),"png",out.resolve("02-puzzle-ready.png").toFile());
  GameState s=before();GameScenePanel scene=new GameScenePanel(id->{});scene.setEra(Era.PAST);scene.setProgressHints(s);scene.restorePowered(s.powered());MissionPanel missions=new MissionPanel();missions.refresh(s);InventoryPanel inventory=new InventoryPanel(id->{});inventory.refresh(s,false);GameHud hud=new GameHud(scene,missions,inventory,()->{},()->{},()->{});hud.setLocation("과거","연구실");
  BufferedImage screen=paint(hud,1440,960);ImageIO.write(screen,"png",out.resolve("00-object-location.png").toFile());
  var reveal=GameScenePanel.class.getDeclaredField("revealContrast");reveal.setAccessible(true);reveal.setFloat(scene,1);ImageIO.write(paint(hud,1440,960),"png",out.resolve("03-shift.png").toFile());reveal.setFloat(scene,0);
  Graphics2D g=screen.createGraphics();g.drawImage(paint(p,1000,820),220,70,null);g.dispose();ImageIO.write(screen,"png",out.resolve("04-fullscreen-ready.png").toFile());
  s.complete("PZ032");scene.setProgressHints(s);missions.refresh(s);inventory.refresh(s,false);hud.openNotebook("inventory");
  ImageIO.write(paint(hud,1440,960),"png",out.resolve("05-reward-inventory.png").toFile());hud.removeNotify();
 }
 public static void main(String[] args)throws Exception{
  ok(GraphicsEnvironment.isHeadless(),"never launches game or window");rules();edt(()->{GameFonts.installDefaults();panels();return null;});controller();edt(()->{images(timeescape.testutil.ArtifactPaths.output("v133-preview"));return null;});
  System.out.println("PASS "+checks+" lock model, real drag, lifecycle, controller, autosave, manual read state, old-save and screenshot checks. No game launched.");
 }
}
