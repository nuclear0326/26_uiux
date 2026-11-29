package timeescape.ui;

import java.awt.*;
import java.awt.event.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import javax.swing.*;
import javax.imageio.ImageIO;
import timeescape.core.*;
import timeescape.puzzle.*;
import timeescape.scene.InteractionHint;
import timeescape.system.*;

public final class VerifyCoreSeparation137 {
 static int checks;
 static void ok(boolean value,String why){if(!value)throw new AssertionError(why);checks++;}
 static <T>T edt(Callable<T> f)throws Exception{return VerifyController99.edt(f);}
 static <T>T waitFor(CompletableFuture<T> f)throws Exception{return f.get(12,TimeUnit.SECONDS);}
 static GameState ready(){GameState s=VerifyClock125.ready();s.complete("PZ023");timeescape.testutil.ExpandedProgress.future(s);s.complete("PZ024");return s;}
 static void event(CoreSeparationPanel p,int type,double x,double y){Point a=p.board.imageScreen(x,y);p.board.dispatchEvent(new MouseEvent(p.board,type,System.currentTimeMillis(),type==MouseEvent.MOUSE_RELEASED?0:MouseEvent.BUTTON1_DOWN_MASK,a.x,a.y,1,false,type==MouseEvent.MOUSE_DRAGGED?MouseEvent.NOBUTTON:MouseEvent.BUTTON1));}
 static void drag(CoreSeparationPanel p,double x,double y,double dx,double dy){event(p,MouseEvent.MOUSE_PRESSED,x,y);event(p,MouseEvent.MOUSE_DRAGGED,dx,dy);event(p,MouseEvent.MOUSE_RELEASED,dx,dy);}
 static void connect(CoreSeparationPanel p){drag(p,CoreSeparationPanel.PART_X,CoreSeparationPanel.PART_Y,180,526);ok(p.model.connected(),"real stabilizer drop connects");}
 static void latch(CoreSeparationPanel p,int i){int x=i%2==0?500:1030,y=i<2?320:700;drag(p,x,y,x+CoreSeparationPuzzle.direction(i)*112,y);ok(p.model.released(i),"real latch drag releases "+i);}
 static void unlock(CoreSeparationPanel p){connect(p);for(int i:new int[]{2,0,3,1})latch(p,i);}
 static void commit(CoreSeparationPanel p){for(var l:p.finishTimer.getActionListeners())l.actionPerformed(new ActionEvent(p,0,"test"));}
 static void model(){var m=new CoreSeparationPuzzle();ok(!m.release(2,112)&&!m.extract(250),"must stabilize first");m.connect();ok(!m.release(0,112)&&!m.release(2,20),"dependency and full travel required");for(int i:new int[]{2,0,3,1})ok(m.release(i,112),"ordered release");ok(!m.solved()&&!m.extract(70),"unlocked or partial extract not completed");ok(m.extract(250)&&m.solved()&&!m.extract(250),"single final extraction");m.reset();ok(!m.connected()&&m.count()==0&&!m.solved(),"reset local state");}
 static void panels()throws Exception{
  Path out=timeescape.testutil.ArtifactPaths.output("v154-preview");Files.createDirectories(out);
  for(int[] size:new int[][]{{1280,950},{1000,820},{900,760}}){
   AtomicInteger completed=new AtomicInteger(),closed=new AtomicInteger();var p=new CoreSeparationPanel(completed::incrementAndGet,closed::incrementAndGet);var initial=VerifyArchiveLock133.paint(p,size[0],size[1]);VerifyLogin102.bounds(p);VerifyPuzzleLayout106.textBounds(p);if(size[0]==1280)ImageIO.write(initial,"png",out.resolve("01-applied.png").toFile());
   drag(p,500,700,388,700);ok(!p.model.connected()&&p.model.count()==0,"latches blocked before connection");drag(p,CoreSeparationPanel.PART_X,CoreSeparationPanel.PART_Y,400,800);ok(!p.model.connected(),"wrong socket no connection");connect(p);
   drag(p,500,320,388,320);ok(p.model.count()==0,"wrong order no release");drag(p,500,700,470,700);ok(p.model.count()==0,"short latch returns");
   event(p,MouseEvent.MOUSE_PRESSED,500,700);event(p,MouseEvent.MOUSE_DRAGGED,388,700);p.getActionMap().get("core-close").actionPerformed(null);ok(p.model.count()==0&&p.active<0&&closed.get()==0,"Esc cancels active drag only");
   event(p,MouseEvent.MOUSE_PRESSED,500,700);event(p,MouseEvent.MOUSE_DRAGGED,388,700);p.board.dispatchEvent(new MouseEvent(p.board,MouseEvent.MOUSE_RELEASED,1,0,-2,-2,1,false,MouseEvent.BUTTON1));ok(p.model.count()==0,"release outside cancels");
   latch(p,2);p.reference.doClick(0);ok(p.showingReference,"reference in same panel");drag(p,500,320,388,320);ok(p.model.count()==1,"reference blocks board input");p.reference.doClick(0);ok(p.model.connected()&&p.model.count()==1,"closing reference retains state");
   p.reset.doClick(0);ok(!p.model.connected()&&p.model.count()==0,"reset all local progress");unlock(p);ok(completed.get()==0&&!p.finishTimer.isRunning(),"all four latches give no completion or reward");
   var beforeLift=VerifyArchiveLock133.paint(p,size[0],size[1]); if(size[0]==1280)ImageIO.write(beforeLift,"png",out.resolve("02-unlocked.png").toFile());
   drag(p,750,520,1000,520);ok(!p.model.solved(),"old horizontal extraction no longer completes");
   drag(p,750,520,750,650);ok(!p.model.solved(),"downward movement cannot extract");
   event(p,MouseEvent.MOUSE_PRESSED,750,520);event(p,MouseEvent.MOUSE_DRAGGED,750,270);p.getActionMap().get("core-close").actionPerformed(null);ok(!p.model.solved()&&p.active<0,"Esc during full lift does not grant");
   event(p,MouseEvent.MOUSE_PRESSED,750,520);event(p,MouseEvent.MOUSE_DRAGGED,750,270);event(p,MouseEvent.MOUSE_RELEASED,750,470);ok(!p.model.solved(),"release rechecks current vertical distance");
   if(size[0]==1280){p.reference.doClick(0);ImageIO.write(VerifyArchiveLock133.paint(p,1280,950),"png",out.resolve("04-reference.png").toFile());p.reference.doClick(0);}
   drag(p,750,520,750,470);ok(!p.model.solved(),"partial extraction cancels");drag(p,750,520,750,270);ok(p.model.solved()&&completed.get()==0&&p.finishTimer.isRunning(),"extraction schedules result only");
   var afterLift=VerifyArchiveLock133.paint(p,size[0],size[1]); Point wall0=SwingUtilities.convertPoint(p.board,p.board.imageScreen(1260,300),p),wall1=SwingUtilities.convertPoint(p.board,p.board.imageScreen(1480,720),p); boolean same=true; for(int yy=wall0.y;yy<wall1.y;yy++)for(int xx=wall0.x;xx<wall1.x;xx++)if(beforeLift.getRGB(xx,yy)!=afterLift.getRGB(xx,yy))same=false;ok(same,"right wall pixels remain unchanged during extraction");
   if(size[0]==1280)ImageIO.write(VerifyArchiveLock133.paint(p,1280,950),"png",out.resolve("03-extracted.png").toFile());commit(p);commit(p);p.developerSkip();ok(completed.get()==1,"completion callback exactly once");p.removeNotify();
   var cancel=new CoreSeparationPanel(completed::incrementAndGet,closed::incrementAndGet);VerifyArchiveLock133.paint(cancel,size[0],size[1]);unlock(cancel);drag(cancel,750,520,750,270);cancel.cancelSession();commit(cancel);cancel.developerSkip();ok(completed.get()==1,"cancelled final timer cannot grant");cancel.removeNotify();
   var skip=new CoreSeparationPanel(completed::incrementAndGet,()->{});skip.developerSkip();skip.developerSkip();ok(completed.get()==2,"developer shortcut completes once");
  }
 }
 static void flow()throws Exception{
  GameState s=ready();ok(s.available("PZ030")&&!s.available("PZ003")&&!s.available("PZ025"),"new extraction replaces temporary output gate");ok(s.nextObjectStep("FUTURE_CORE").orElseThrow().id().equals("PZ030")&&InteractionHint.of(s,"FUTURE_CORE")==InteractionHint.READY,"correct object and highlight");
  var before=s.snapshot();s.complete("PZ030");ok(s.has("CORE")&&s.isItemUnread("CORE")&&s.has("STABILIZER")&&s.has("CORE_BLUEPRINT")&&s.available("PZ025"),"core reward with retained evidence/stabilizer and next gate");ok(s.snapshot().items().size()==before.items().size()+1,"only one item added");var once=s.snapshot();s.complete("PZ030");s.collectCorePart();ok(s.snapshot().equals(once),"cannot farm core");
  var oldCompleted=new HashSet<>(once.completed());oldCompleted.remove("PZ030");oldCompleted.add("PZ003");var old=new GameState.Snapshot(2,once.roomId(),oldCompleted,once.items(),once.flags(),once.unlockedRooms(),once.unreadItems());var legacy=GameState.restore(s.catalog(),old);ok(legacy.snapshot().equals(old)&&legacy.available("PZ025")&&!legacy.available("PZ030")&&legacy.nextObjectStep("FUTURE_CORE").orElseThrow().id().equals("PZ025"),"old acquired core continues without mutation or replay");legacy.complete("PZ025");ok(!legacy.has("CORE")&&!legacy.has("STABILIZER")&&legacy.has("CORE_ASSEMBLY"),"legacy combination cost unchanged");
  s.complete("PZ025");ok(!s.has("CORE")&&!s.has("STABILIZER")&&s.has("CORE_BLUEPRINT")&&s.has("CORE_ASSEMBLY"),"new core consumed at combination only");
 }
 static void integration()throws Exception{
  Path dir=Files.createTempDirectory("core137-");SaveSlots disk=new SaveSlots(dir,ProgressCatalog.standard());disk.saveManual(SaveSlots.Slot.ONE,ready().snapshot());GameSession session=edt(()->new GameSession(dir));var view=new VerifyController99.View();AtomicBoolean cancelled=new AtomicBoolean(true);AtomicInteger calls=new AtomicInteger();
  PuzzleRunner.Launcher launcher=step->{calls.incrementAndGet();int[] n={0};var p=new CoreSeparationPanel(()->n[0]++,()->{});VerifyArchiveLock133.paint(p,1000,820);unlock(p);if(cancelled.get()){p.cancelSession();return PuzzleResult.CANCELLED;}drag(p,750,520,750,270);commit(p);return PuzzleResult.from(n[0]==1);};
  GameController controller=edt(()->new GameController(view,session,Map.of("core_separation",launcher),()->CompletableFuture.completedFuture(null),()->{}));GameState.Snapshot expected;
  try{waitFor(edt(()->controller.loadSlot(SaveSlots.Slot.ONE)));waitFor(edt(session::saveAuto));var before=session.state().snapshot();edt(()->{controller.sceneClicked("FUTURE_CORE");return null;});waitFor(edt(session::summaries));ok(before.equals(disk.load(SaveSlots.Slot.AUTO).state().snapshot()),"cancel after all latches still no reward/autosave change");cancelled.set(false);int refresh=view.refreshes;edt(()->{controller.itemClicked("STABILIZER");return null;});waitFor(edt(session::summaries));expected=session.state().snapshot();ok(session.state().done("PZ030")&&view.refreshes==refresh+1,"inventory launcher yields one completion refresh");ok(disk.load(SaveSlots.Slot.AUTO).state().snapshot().equals(expected),"actual controller auto saves core and unlock");waitFor(edt(()->controller.saveManualSlot(SaveSlots.Slot.TWO)));int count=calls.get();edt(()->{controller.itemClicked("STABILIZER");return null;});ok(calls.get()==count,"completed extraction not replayed");}finally{edt(()->{session.close();return null;});}
  for(var slot:java.util.List.of(SaveSlots.Slot.AUTO,SaveSlots.Slot.TWO)){GameSession fresh=edt(()->new GameSession(dir));var c=new GameController(new VerifyController99.View(),fresh,Map.of("core_separation",launcher),()->CompletableFuture.completedFuture(null),()->{});try{waitFor(edt(()->c.loadSlot(slot)));ok(fresh.state().snapshot().equals(expected)&&fresh.state().available("PZ025")&&fresh.state().isItemUnread("CORE"),"new session restore core and unread + next gate "+slot);}finally{edt(()->{fresh.close();return null;});}}
 }
 static void actualTimer()throws Exception{CompletableFuture<Boolean> done=new CompletableFuture<>();AtomicInteger count=new AtomicInteger();var p=edt(()->{var a=new CoreSeparationPanel(()->{count.incrementAndGet();done.complete(true);},()->{});VerifyArchiveLock133.paint(a,1000,820);unlock(a);drag(a,750,520,750,270);return a;});ok(waitFor(done)&&count.get()==1,"real result timer fires without game window");edt(()->{p.removeNotify();return null;});}
 static void Rectangle2DCheck(){
  var b=CoreTrayArt.liftTransform(1).createTransformedShape(CoreTrayArt.CORE).getBounds2D();ok(b.getMinX()>275&&b.getMaxX()<1220,"lift stays inside tray side walls");
  ok(CoreTrayArt.MODULE_IMAGE.getWidth()<CoreTrayArt.MODULE_IMAGE.getHeight(),"module matches narrow socket proportions");
 }
 public static void main(String[] args)throws Exception{ok(GraphicsEnvironment.isHeadless(),"offscreen only");model();flow();Rectangle2DCheck();edt(()->{GameFonts.installDefaults();panels();return null;});integration();actualTimer();System.out.println("PASS "+checks+" core extraction input, dependency, cancellation, completion, autosave, reload and legacy checks; no game launch.");}
}
