package timeescape.ui;
import java.awt.*;
import java.awt.event.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import javax.imageio.ImageIO;
import timeescape.core.*;
import timeescape.model.Era;
import timeescape.puzzle.*;
import timeescape.scene.*;
import timeescape.system.*;
public final class VerifyPrecisionBench135 {
 static int checks;
 static void ok(boolean v,String message){if(!v)throw new AssertionError(message);checks++;}
 static <T>T edt(Callable<T> f)throws Exception{return VerifyController99.edt(f);}
 static <T>T waitFor(CompletableFuture<T> f)throws Exception{return f.get(10,TimeUnit.SECONDS);}
 static GameState ready(){GameState s=VerifyDevice114.ready();s.moveToPast();timeescape.testutil.ExpandedProgress.coordinates(s);s.complete("PZ002");return s;}
 static void event(PrecisionBenchPanel p,int id,double x,double y){Point q=p.leakBoard.screen(x,y);p.leakBoard.dispatchEvent(new MouseEvent(p.leakBoard,id,System.currentTimeMillis(),id==MouseEvent.MOUSE_RELEASED?0:MouseEvent.BUTTON1_DOWN_MASK,q.x,q.y,1,false,id==MouseEvent.MOUSE_DRAGGED?MouseEvent.NOBUTTON:MouseEvent.BUTTON1));}
 static void drag(PrecisionBenchPanel p,double x,double y,double xx,double yy){event(p,MouseEvent.MOUSE_PRESSED,x,y);event(p,MouseEvent.MOUSE_DRAGGED,xx,yy);event(p,MouseEvent.MOUSE_RELEASED,xx,yy);}
 static void pump(PrecisionBenchPanel p){drag(p,230,180,230,260);}
 static void joint(PrecisionBenchPanel p,int j){int[] q=PrecisionLeakBoard.JOINT[j];event(p,MouseEvent.MOUSE_PRESSED,q[0],q[1]);event(p,MouseEvent.MOUSE_RELEASED,q[0],q[1]);}
 static void fit(PrecisionBenchPanel p,int joint,int packing){joint(p,joint);drag(p,PrecisionLeakBoard.TRAY[packing],525,635,251);p.action.doClick(0);}
 static void normalRepair(PrecisionBenchPanel p){pump(p);for(int j=0;j<3;j++)fit(p,j,new int[]{1,3,4}[j]);pump(p);p.leakBoard.advance(1.21);p.action.doClick(0);}
 static void model(){
  var m=new PrecisionBenchPuzzle();ok(!m.inspect(0)&&!m.ready(),"find leakage before inspection");m.pump();m.advance(.4);ok(m.pressure()<2.4&&!m.ready(),"pressure leaks");m.inspect(0);ok(m.pressure()==0&&!m.testing(),"opening vents pressure");m.install(0);m.closeInspection();m.pump();m.advance(2);ok(!m.ready()&&m.pressure()==0,"wrong packing fails retest");
  m.inspect(0);ok(m.remove()==0&&m.packingAvailable(0),"removed packing returns to tray");m.install(1);m.closeInspection();m.inspect(1);ok(!m.install(1),"cannot duplicate a packing");m.install(3);m.closeInspection();m.inspect(2);m.install(4);m.closeInspection();ok(m.allSealed()&&!m.ready(),"fitting alone cannot complete");
  m.pump();m.advance(1);ok(!m.ready(),"must hold pressure long enough");m.advance(.21);ok(m.ready()&&m.pressure()==2.1,"fresh pressure hold completes verification");m.inspect(2);ok(!m.ready(),"reopening invalidates verification");m.remove();m.closeInspection();m.pump();m.advance(2);ok(!m.ready(),"removed gasket causes leak again");m.reset();ok(m.sealedCount()==0&&!m.discovered(0)&&!m.ready(),"reset fully clears repair state");
 }
 static void panels()throws Exception{
  for(int[] size:new int[][]{{1280,900},{1120,820},{1000,820},{900,760}}){
   AtomicInteger n=new AtomicInteger(),closed=new AtomicInteger();var p=PrecisionBenchPanel.repair(n::incrementAndGet,closed::incrementAndGet);VerifyArchiveLock133.paint(p,size[0],size[1]);VerifyLogin102.bounds(p);VerifyPuzzleLayout106.textBounds(p);
   p.confirm();ok(n.get()==0,"empty repair cannot finish");drag(p,230,180,230,195);ok(!p.model.discovered(0),"click or short drag does not pump");pump(p);ok(p.model.discovered(0),"pump uses actual drag input");
   joint(p,0);ok(p.model.selected()==0,"scaled joint hit testing");drag(p,305,525,635,251);ok(p.model.fitted(0)==0&&!p.model.sealed(0),"wrong gasket can be removed");
   drag(p,635,251,479,525);ok(p.model.fitted(0)==-1&&p.model.packingAvailable(0),"drag installed gasket back to tray");
   drag(p,479,525,1150,400);ok(p.model.fitted(0)==-1&&p.model.packingAvailable(1),"invalid drop returns to tray");
   event(p,MouseEvent.MOUSE_PRESSED,479,525);p.getActionMap().get("bench-close").actionPerformed(null);ok(p.leakBoard.dragging==-1&&p.model.selected()==0&&closed.get()==0,"escape cancels drag first");
   p.getActionMap().get("bench-close").actionPerformed(null);ok(p.model.selected()==-1&&closed.get()==0,"escape closes enlargement without closing puzzle");
   for(int j=0;j<3;j++)fit(p,j,new int[]{1,3,4}[j]);ok(p.model.allSealed()&&!p.action.isEnabled()&&n.get()==0,"all gaskets still require retest");pump(p);p.leakBoard.advance(.5);ok(!p.action.isEnabled(),"early completion blocked");p.leakBoard.advance(.71);ok(p.action.isEnabled()&&n.get()==0,"verification waits for explicit completion");p.action.doClick(0);p.confirm();p.developerSkip();p.reset.doClick(0);ok(n.get()==1&&!p.leakBoard.timer.isRunning(),"completion once and animation stopped");
   var cancel=PrecisionBenchPanel.repair(n::incrementAndGet,closed::incrementAndGet);VerifyArchiveLock133.paint(cancel,size[0],size[1]);cancel.getActionMap().get("bench-close").actionPerformed(null);cancel.developerSkip();pump(cancel);ok(closed.get()==1&&n.get()==1&&!cancel.model.discovered(0),"escape cancels without progress");
   var t=PrecisionBenchPanel.tuning(n::incrementAndGet,()->{});VerifyArchiveLock133.paint(t,size[0],size[1]);VerifyLogin102.bounds(t);VerifyPuzzleLayout106.textBounds(t);t.sliders[0].setValue(42);t.confirm();ok(n.get()==1,"one dimension cannot finish");t.sliders[1].setValue(68);ok(n.get()==1&&t.action.isEnabled(),"tuning requires confirmation");t.action.doClick(0);t.developerSkip();ok(n.get()==2,"tuning one-shot");
  }
 }
 static void progression(){
  var s=ready();ok(s.available("PZ033")&&!s.available("PZ029")&&!s.available("ACT_REPAIR"),"bench gates tuning and installation");ok(InteractionHint.of(s,"PAST_PRECISION")==InteractionHint.READY,"repair highlight");var inv=s.snapshot().items();s.complete("PZ033");ok(s.snapshot().items().equals(inv)&&s.flag("precision_bench_ready"),"repair no item grant or consumption");ok(s.available("PZ029")&&!s.available("ACT_REPAIR"),"next puzzle available on same object");ok(s.nextObjectStep("PAST_PRECISION").orElseThrow().id().equals("PZ029"),"object routes next stage");
  var repaired=s.snapshot();var missingDiagnostic=new HashSet<>(repaired.completed());missingDiagnostic.remove("PZ028");var blocked=GameState.restore(s.catalog(),new GameState.Snapshot(2,repaired.roomId(),missingDiagnostic,repaired.items(),repaired.flags(),repaired.unlockedRooms(),repaired.unreadItems()));ok(blocked.available("PZ029"),"legacy coordinate completion retains diagnostic compatibility");missingDiagnostic.remove("PZ011");blocked=GameState.restore(s.catalog(),new GameState.Snapshot(2,repaired.roomId(),missingDiagnostic,repaired.items(),repaired.flags(),repaired.unlockedRooms(),repaired.unreadItems()));ok(!blocked.available("PZ029"),"bench repair cannot bypass missing coordinate and diagnostic progress");
  s=GameState.restore(s.catalog(),s.snapshot());ok(s.available("PZ029")&&s.flag("precision_bench_ready"),"reload retains bench unlock");s.complete("PZ029");ok(!s.has("SPARE")&&s.has("TUNED_SPARE")&&s.isItemUnread("TUNED_SPARE")&&!s.isItemUnread("SPARE"),"atomic adjusted part reward");ok(InteractionHint.of(s,"PAST_PRECISION")==InteractionHint.NONE&&s.available("ACT_REPAIR"),"finished highlight removed and device allowed");s.repairWatch();ok(!s.hasSparePart()&&s.roomUnlocked("future_1"),"adjusted part consumed once on device");
  var snap=s.snapshot();ok(GameState.restore(s.catalog(),snap).snapshot().equals(snap),"restoration preserves complete state");
  var completed=new HashSet<>(snap.completed());completed.remove("PZ033");completed.remove("PZ029");var flags=new HashSet<>(snap.flags());flags.remove("precision_bench_ready");var legacy=new GameState.Snapshot(2,snap.roomId(),completed,snap.items(),flags,snap.unlockedRooms(),snap.unreadItems());var old=GameState.restore(s.catalog(),legacy);ok(old.snapshot().equals(legacy)&&old.roomUnlocked("future_1")&&InteractionHint.of(old,"PAST_PRECISION")==InteractionHint.NONE,"old repaired saves remain complete without retroactive rewards");
  s=ready();s.enterRoom("present_1");ok(!s.available("PZ033")&&!s.available("PZ029"),"room enforced");
 }
 static void integration()throws Exception{
  Path dir=Files.createTempDirectory("bench135-");SaveSlots disk=new SaveSlots(dir,ProgressCatalog.standard());disk.saveManual(SaveSlots.Slot.ONE,ready().snapshot());GameSession session=edt(()->new GameSession(dir));var view=new VerifyController99.View();AtomicBoolean cancel=new AtomicBoolean(true);AtomicInteger launches=new AtomicInteger();
  PuzzleRunner.Launcher launcher=step->{launches.incrementAndGet();AtomicInteger solved=new AtomicInteger();var p=step.id().equals("PZ033")?PrecisionBenchPanel.repair(solved::incrementAndGet,()->{}):PrecisionBenchPanel.tuning(solved::incrementAndGet,()->{});VerifyArchiveLock133.paint(p,1000,820);if(cancel.get()){p.cancelSession();p.developerSkip();return PuzzleResult.CANCELLED;}if(step.id().equals("PZ033"))normalRepair(p);else p.developerSkip();p.developerSkip();return PuzzleResult.from(solved.get()==1);};
  GameController c=edt(()->new GameController(view,session,Map.of("precision_repair",launcher,"spare_tuning",launcher),()->CompletableFuture.completedFuture(null),()->{}));
  try{waitFor(edt(()->c.loadSlot(SaveSlots.Slot.ONE)));waitFor(edt(session::saveAuto));var before=session.state().snapshot();edt(()->{c.sceneClicked("PAST_PRECISION");return null;});waitFor(edt(session::summaries));ok(disk.load(SaveSlots.Slot.AUTO).state().snapshot().equals(before),"cancel no autosaved reward");cancel.set(false);
   for(String id:new String[]{"PZ033","PZ029"}){int r=view.refreshes;edt(()->{c.sceneClicked("PAST_PRECISION");return null;});waitFor(edt(session::summaries));ok(session.state().done(id)&&view.refreshes==r+1,"one controller refresh per puzzle");ok(disk.load(SaveSlots.Slot.AUTO).state().snapshot().equals(session.state().snapshot()),"actual autosave "+id);}
   var state=disk.load(SaveSlots.Slot.AUTO).state();disk.saveManual(SaveSlots.Slot.TWO,state.snapshot());ok(disk.load(SaveSlots.Slot.TWO).state().available("ACT_REPAIR"),"manual save retains next gate");int n=launches.get();edt(()->{c.sceneClicked("PAST_PRECISION");return null;});ok(launches.get()==n,"completed bench doesn't replay");
  }finally{edt(()->{session.close();return null;});}
 }
 static void images()throws Exception{
  Path out=timeescape.testutil.ArtifactPaths.output("v152-preview");Files.createDirectories(out);var p=PrecisionBenchPanel.repair(()->{},()->{});VerifyArchiveLock133.paint(p,1280,900);pump(p);p.leakBoard.advance(.4);ImageIO.write(VerifyArchiveLock133.paint(p,1280,900),"png",out.resolve("01-leak-applied.png").toFile());
  joint(p,0);event(p,MouseEvent.MOUSE_PRESSED,479,525);event(p,MouseEvent.MOUSE_DRAGGED,833,335);ImageIO.write(VerifyArchiveLock133.paint(p,1280,900),"png",out.resolve("02-packing-applied.png").toFile());event(p,MouseEvent.MOUSE_RELEASED,635,251);ImageIO.write(VerifyArchiveLock133.paint(p,1280,900),"png",out.resolve("03-fitted-applied.png").toFile());p.action.doClick(0);fit(p,1,3);fit(p,2,4);pump(p);p.leakBoard.advance(1.21);ImageIO.write(VerifyArchiveLock133.paint(p,1280,900),"png",out.resolve("04-retest-applied.png").toFile());
  var t=PrecisionBenchPanel.tuning(()->{},()->{});t.sliders[0].setValue(42);ImageIO.write(VerifyArchiveLock133.paint(t,1120,820),"png",out.resolve("06-tuning-preserved.png").toFile());

  GameState s=ready();GameScenePanel scene=new GameScenePanel(id->{});scene.setEra(Era.PAST);scene.setProgressHints(s);scene.restorePowered(s.powered());MissionPanel missions=new MissionPanel();missions.refresh(s);InventoryPanel inv=new InventoryPanel(id->{});inv.refresh(s,false);GameHud hud=new GameHud(scene,missions,inv,()->{},()->{},()->{});hud.setLocation("과거","연구실");ImageIO.write(VerifyArchiveLock133.paint(hud,1600,965),"png",out.resolve("00-object-applied.png").toFile());
  var reveal=GameScenePanel.class.getDeclaredField("revealContrast");reveal.setAccessible(true);reveal.setFloat(scene,1);ImageIO.write(VerifyArchiveLock133.paint(hud,1600,965),"png",out.resolve("04-object-shift.png").toFile());reveal.setFloat(scene,0);s.complete("PZ033");scene.setProgressHints(s);missions.refresh(s);hud.openNotebook("missions");ImageIO.write(VerifyArchiveLock133.paint(hud,1600,965),"png",out.resolve("05-next-goal.png").toFile());hud.removeNotify();
 }
 public static void main(String[] args)throws Exception{ok(GraphicsEnvironment.isHeadless(),"no game window");model();progression();edt(()->{GameFonts.installDefaults();panels();images();return null;});integration();System.out.println("PASS "+checks+" bench repair, tuning, real hit tests, cancellation, reward, legacy saves and autosave checks. No game launched.");}
}

