package timeescape.ui;
import java.awt.*;
import java.awt.event.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import javax.imageio.ImageIO;
import timeescape.core.*;
import timeescape.puzzle.*;
import timeescape.scene.*;
import timeescape.system.*;

public final class VerifyDeviceDiagnostic136 {
 static int checks;
 static void ok(boolean b,String s){if(!b)throw new AssertionError(s);checks++;}
 static <T>T edt(Callable<T> f)throws Exception{return VerifyController99.edt(f);}
 static <T>T waitFor(CompletableFuture<T> f)throws Exception{return f.get(12,TimeUnit.SECONDS);}
 static GameState ready(){var s=VerifyDevice114.ready();timeescape.testutil.ExpandedProgress.beforeBlueprint(s);s.complete("PZ008");return s;}
 static void event(DeviceDiagnosticPanel p,int type,int x,int y){Point a=p.board.screen(x,y);p.board.dispatchEvent(new MouseEvent(p.board,type,System.currentTimeMillis(),type==MouseEvent.MOUSE_RELEASED?0:MouseEvent.BUTTON1_DOWN_MASK,a.x,a.y,1,false,type==MouseEvent.MOUSE_DRAGGED?MouseEvent.NOBUTTON:MouseEvent.BUTTON1));}
 static void drag(DeviceDiagnosticPanel p,int axis){int x=p.model.position(axis),offset=axis==2?-108:0,y=axis==2?(int)p.board.waveY(x+offset,x):axis==0?91:282;event(p,MouseEvent.MOUSE_PRESSED,x+offset,y);ok(p.active==axis,"correct edge or wave hit");event(p,MouseEvent.MOUSE_DRAGGED,x+offset,y);ok(Math.abs(p.model.position(axis)-x)<=1,"grab preserves position at resized screens");event(p,MouseEvent.MOUSE_DRAGGED,DeviceDiagnosticPuzzle.target(axis)+offset,y);event(p,MouseEvent.MOUSE_RELEASED,DeviceDiagnosticPuzzle.target(axis)+offset,y);ok(p.model.aligned(axis),"real drag locks target");}
 static void commit(DeviceDiagnosticPanel p){for(var l:p.finishTimer.getActionListeners())l.actionPerformed(new ActionEvent(p,0,"timer"));}
 static void models(){var m=new DeviceDiagnosticPuzzle();ok(m.value(0)==46&&m.value(1)==62&&!m.solved(),"initial dimensions");for(int d:new int[]{-24,-8,8,24}){m.moveTo(0,656+d);m.moveTo(1,446+d);ok(m.correction(0)==m.correction(1),"common unit scale");}m.reset();ok(m.position(0)-DeviceDiagnosticPuzzle.target(0)==32&&DeviceDiagnosticPuzzle.target(1)-m.position(1)==48,"minus four / plus six distance ratio");m.moveTo(0,DeviceDiagnosticPuzzle.target(0)+4);ok(!m.release(0),"outside tolerance rejected");for(int i=0;i<3;i++){m.moveTo(i,DeviceDiagnosticPuzzle.target(i));m.release(i);}ok(m.solved()&&m.value(0)==42&&m.value(1)==68,"all dimensions solve");ok(!m.moveTo(0,0),"locked measurement cannot move");m.reset();ok(!m.solved(),"local reset");}
 static void panels()throws Exception{
  Path out=timeescape.testutil.ArtifactPaths.output("v136-preview");Files.createDirectories(out);
  for(int[] size:new int[][]{{1280,950},{1000,820},{900,760}}){
   AtomicInteger solved=new AtomicInteger(),closed=new AtomicInteger();var p=new DeviceDiagnosticPanel(solved::incrementAndGet,closed::incrementAndGet);
   var initial=VerifyArchiveLock133.paint(p,size[0],size[1]);VerifyLogin102.bounds(p);VerifyPuzzleLayout106.textBounds(p);
   if(size[0]==1280)ImageIO.write(initial,"png",out.resolve("01-diagnostic-applied.png").toFile());
   if(size[0]==1000)ImageIO.write(initial,"png",out.resolve("03-actual-window-size.png").toFile());
   int x=p.model.position(0);event(p,MouseEvent.MOUSE_PRESSED,x,104);event(p,MouseEvent.MOUSE_DRAGGED,x-15,104);p.getActionMap().get("diagnostic-close").actionPerformed(null);ok(p.active<0&&p.model.position(0)==x&&closed.get()==0,"escape cancels drag only");
   event(p,MouseEvent.MOUSE_PRESSED,x,104);event(p,MouseEvent.MOUSE_DRAGGED,x-15,104);p.board.dispatchEvent(new MouseEvent(p.board,MouseEvent.MOUSE_RELEASED,1,0,-1,-1,1,false,MouseEvent.BUTTON1));ok(p.model.position(0)==x&&!p.model.aligned(0),"outside release rolls back");
   for(int i=0;i<3;i++){drag(p,i);ok(solved.get()==0,"no reward until final result delay");if(i<2)ok(!p.finishTimer.isRunning(),"partial doesn't schedule completion");}
   ok(p.finishTimer.isRunning(),"final result schedules commit");
   if(size[0]==1280)ImageIO.write(VerifyArchiveLock133.paint(p,1280,950),"png",out.resolve("02-diagnostic-complete.png").toFile());
   commit(p);commit(p);p.developerSkip();ok(solved.get()==1,"completion fires once");p.removeNotify();
   var c=new DeviceDiagnosticPanel(solved::incrementAndGet,closed::incrementAndGet);VerifyArchiveLock133.paint(c,size[0],size[1]);drag(c,0);c.closeDiagnostic();c.developerSkip();commit(c);ok(solved.get()==1&&closed.get()==1,"close cannot grant");
   var d=new DeviceDiagnosticPanel(solved::incrementAndGet,()->{});d.developerSkip();d.developerSkip();ok(solved.get()==2,"developer skip uses one completion");
   var late=new DeviceDiagnosticPanel(solved::incrementAndGet,closed::incrementAndGet);VerifyArchiveLock133.paint(late,size[0],size[1]);for(int i=0;i<3;i++)drag(late,i);late.cancelSession();commit(late);ok(solved.get()==2,"cancelled result timer cannot complete disposed puzzle");
  }
 }
 static void flow()throws Exception{
  var s=ready();ok(s.available("PZ028")&&!s.available("PZ011"),"diagnosis gates coordinates");ok(InteractionHint.of(s,"PRESENT_PC")==InteractionHint.READY&&TimeTravelGuide.goal(s).contains("진단"),"PC and notebook direct diagnosis");var items=s.snapshot().items();s.complete("PZ028");ok(s.has("CALIBRATION_RECORD")&&s.isItemUnread("CALIBRATION_RECORD")&&s.available("PZ011"),"report and next stage");var added=new HashSet<>(s.snapshot().items());added.removeAll(items);ok(added.equals(Set.of("CALIBRATION_RECORD"))&&s.snapshot().items().containsAll(items),"source evidence retained, only report added");var once=s.snapshot();s.complete("PZ028");ok(once.equals(s.snapshot()),"duplicate completion no reward");s.complete("PZ011");s.enterRoom("past_1");s.complete("PZ002");s.complete("PZ033");ok(s.available("PZ029"),"report flow reaches same-bench tuning");
  var done=new HashSet<>(s.snapshot().completed());done.remove("PZ028");var owned=new HashSet<>(s.snapshot().items());owned.remove("CALIBRATION_RECORD");var unread=new HashSet<>(s.snapshot().unreadItems());unread.remove("CALIBRATION_RECORD");var snap=s.snapshot();var legacy=new GameState.Snapshot(2,snap.roomId(),done,owned,snap.flags(),snap.unlockedRooms(),unread);var old=GameState.restore(s.catalog(),legacy);ok(old.snapshot().equals(legacy)&&old.available("PZ029"),"old calibrated save unchanged and tuning available");old.enterRoom("present_1");ok(!old.available("PZ028")&&old.nextObjectStep("PRESENT_PC").isEmpty(),"old calibrated save doesn't reopen new diagnostic");
 }
 static void realTimer()throws Exception{
  CompletableFuture<Boolean> fired=new CompletableFuture<>();AtomicInteger calls=new AtomicInteger();
  DeviceDiagnosticPanel p=edt(()->{var v=new DeviceDiagnosticPanel(()->{calls.incrementAndGet();fired.complete(true);},()->{});VerifyArchiveLock133.paint(v,1000,820);for(int i=0;i<3;i++)drag(v,i);return v;});
  ok(waitFor(fired)&&calls.get()==1,"real Swing timer commits result without window");edt(()->{p.developerSkip();p.removeNotify();return null;});ok(calls.get()==1,"actual timer completion remains one-shot");
 }
 static void integration()throws Exception{
  Path dir=Files.createTempDirectory("diagnostic136-");SaveSlots disk=new SaveSlots(dir,ProgressCatalog.standard());disk.saveManual(SaveSlots.Slot.ONE,ready().snapshot());GameSession session=edt(()->new GameSession(dir));var view=new VerifyController99.View();AtomicBoolean cancel=new AtomicBoolean(true);AtomicInteger launches=new AtomicInteger();
  PuzzleRunner.Launcher launcher=step->{launches.incrementAndGet();AtomicInteger n=new AtomicInteger();var p=new DeviceDiagnosticPanel(n::incrementAndGet,()->{});VerifyArchiveLock133.paint(p,1000,820);drag(p,0);if(cancel.get()){p.cancelSession();return PuzzleResult.CANCELLED;}drag(p,1);drag(p,2);commit(p);ok(n.get()==1,"normal panel result");return PuzzleResult.SOLVED;};
  GameController c=edt(()->new GameController(view,session,Map.of("device_diagnostic",launcher),()->CompletableFuture.completedFuture(null),()->{}));GameState.Snapshot finalSave;
  try{waitFor(edt(()->c.loadSlot(SaveSlots.Slot.ONE)));waitFor(edt(session::saveAuto));var before=session.state().snapshot();edt(()->{c.sceneClicked("PRESENT_PC");return null;});waitFor(edt(session::summaries));ok(disk.load(SaveSlots.Slot.AUTO).state().snapshot().equals(before),"partial drag no reward or saved progress");cancel.set(false);int refresh=view.refreshes;edt(()->{c.itemClicked("USB");return null;});waitFor(edt(session::summaries));ok(session.state().done("PZ028")&&view.refreshes==refresh+1,"USB launch one completion refresh");finalSave=session.state().snapshot();ok(disk.load(SaveSlots.Slot.AUTO).state().snapshot().equals(finalSave),"automatic save after diagnosis");waitFor(edt(()->c.saveManualSlot(SaveSlots.Slot.TWO)));ok(disk.load(SaveSlots.Slot.TWO).state().snapshot().equals(finalSave),"manual save");int n=launches.get();edt(()->{c.sceneClicked("PRESENT_PC");c.itemClicked("USB");return null;});ok(launches.get()==n,"no replay after completion");}finally{edt(()->{session.close();return null;});}
  for(var slot:java.util.List.of(SaveSlots.Slot.AUTO,SaveSlots.Slot.TWO)){GameSession fresh=edt(()->new GameSession(dir));var v=new VerifyController99.View();GameController c2=edt(()->new GameController(v,fresh,Map.of("device_diagnostic",launcher),()->CompletableFuture.completedFuture(null),()->{}));try{waitFor(edt(()->c2.loadSlot(slot)));ok(fresh.state().snapshot().equals(finalSave)&&fresh.state().available("PZ011")&&fresh.state().isItemUnread("CALIBRATION_RECORD"),"reload retains diagnostic unlock and unread report "+slot);}finally{edt(()->{fresh.close();return null;});}}
 }
 public static void main(String[] args)throws Exception{ok(GraphicsEnvironment.isHeadless(),"no game window");models();flow();edt(()->{GameFonts.installDefaults();panels();return null;});integration();realTimer();System.out.println("PASS "+checks+" diagnostic drag, equal scale, cancellation, lifecycle, legacy saves, controller, automatic/manual save and reload checks. Game never launched.");}
}
