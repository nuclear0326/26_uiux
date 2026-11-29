package timeescape.ui;
import java.awt.*;import java.awt.event.*;import java.nio.file.*;import java.util.*;import java.util.concurrent.*;import java.util.concurrent.atomic.*;
import timeescape.core.*;import timeescape.puzzle.*;import timeescape.system.*;
public final class VerifyTimeLink138 {
 static int checks,solutions;static void ok(boolean b,String m){if(!b)throw new AssertionError(m);checks++;}
 static void perms(int[] a,int n){if(n==6){TimeLinkPuzzle m=new TimeLinkPuzzle();for(int i=0;i<6;i++)m.place(a[i],i);if(m.correct())solutions++;return;}for(int v=1;v<=6;v++){boolean used=false;for(int j=0;j<n;j++)if(a[j]==v)used=true;if(!used){a[n]=v;perms(a,n+1);}}}
 static GameState ready(){GameState s=VerifyCoreSeparation137.ready();s.complete("PZ030");s.complete("PZ025");return s;}
 static void event(TimeLinkPanel p,int type,double x,double y){Point pt=p.board.screen(x,y);p.board.dispatchEvent(new MouseEvent(p.board,type,1,type==MouseEvent.MOUSE_RELEASED?0:MouseEvent.BUTTON1_DOWN_MASK,pt.x,pt.y,1,false,type==MouseEvent.MOUSE_DRAGGED?MouseEvent.NOBUTTON:MouseEvent.BUTTON1));}
 static void drag(TimeLinkPanel p,int chip,int slot){int old=p.model.slotOf(chip);Rectangle a=old<0?TimeLinkPanel.trayRect(chip):TimeLinkPanel.slotRect(old);Rectangle b=slot<0?TimeLinkPanel.trayRect(chip):TimeLinkPanel.slotRect(slot);event(p,MouseEvent.MOUSE_PRESSED,a.getCenterX(),a.getCenterY());event(p,MouseEvent.MOUSE_DRAGGED,b.getCenterX(),b.getCenterY());event(p,MouseEvent.MOUSE_RELEASED,b.getCenterX(),b.getCenterY());}
 static void solution(TimeLinkPanel p){int[] a={2,5,1,3,4,6};for(int i=0;i<6;i++)drag(p,a[i],i);}
 static void panels()throws Exception{for(int[] size:new int[][]{{1400,980},{1000,820},{900,760}}){AtomicInteger solved=new AtomicInteger();TimeLinkPanel p=new TimeLinkPanel(solved::incrementAndGet,()->{});VerifyArchiveLock133.paint(p,size[0],size[1]);VerifyLogin102.bounds(p);VerifyPuzzleLayout106.textBounds(p);
 p.check.doClick(0);ok(solved.get()==0,"empty reject");
 for(int i=0;i<6;i++)drag(p,i+1,i);p.check.doClick(0);ok(solved.get()==0&&p.model.count()==6,"wrong full arrangement retained");p.reset.doClick(0);
 drag(p,2,0);Rectangle start=TimeLinkPanel.slotRect(0);event(p,MouseEvent.MOUSE_PRESSED,start.getCenterX(),start.getCenterY());event(p,MouseEvent.MOUSE_DRAGGED,-100,-100);event(p,MouseEvent.MOUSE_RELEASED,-100,-100);ok(p.model.at(0)==2,"outside drop cancelled");
 event(p,MouseEvent.MOUSE_PRESSED,start.getCenterX(),start.getCenterY());p.getActionMap().get("link-escape").actionPerformed(null);ok(p.dragging==0&&p.model.at(0)==2,"escape cancels drag");p.reset.doClick(0);
drag(p,2,0);p.reference.doClick(0);drag(p,5,1);p.developerSkip();ok(p.model.count()==1&&solved.get()==0,"reference blocks drag and skip");p.reference.doClick(0);ok(p.model.at(0)==2,"reference retains placement");drag(p,5,1);drag(p,2,1);ok(p.model.at(0)==5&&p.model.at(1)==2,"occupied swap");drag(p,5,-1);ok(p.model.count()==1,"return to tray");p.reset.doClick(0);solution(p);ok(p.model.correct()&&solved.get()==0,"no completion before inspection");
 p.check.doClick(0);p.check.doClick(0);p.developerSkip();ok(solved.get()==1,"one completion");drag(p,2,-1);ok(p.model.correct(),"finished board frozen");
 var cancelled=new TimeLinkPanel(solved::incrementAndGet,()->{});VerifyArchiveLock133.paint(cancelled,size[0],size[1]);solution(cancelled);cancelled.cancelSession();cancelled.check.doClick(0);cancelled.developerSkip();ok(solved.get()==1,"cancelled callback blocked");
 }}
 static void integration()throws Exception{
 var s=ready();ok(s.available("PZ031")&&!s.available("PZ026"),"required gate");ok(s.nextObjectStep("FUTURE_CORE").orElseThrow().id().equals("PZ031"),"object routes correctly");ok(TimeTravelGuide.goal(s).contains("시간 연결"),"goal updated");
 Path dir=Files.createTempDirectory("link138-");SaveSlots disk=new SaveSlots(dir,ProgressCatalog.standard());disk.saveManual(SaveSlots.Slot.ONE,s.snapshot());GameSession session=VerifyController99.edt(()->new GameSession(dir));var view=new VerifyController99.View();AtomicBoolean cancel=new AtomicBoolean(true);
 PuzzleRunner.Launcher launcher=step->{int[] n={0};TimeLinkPanel p=new TimeLinkPanel(()->n[0]++,()->{});VerifyArchiveLock133.paint(p,1000,820);solution(p);if(cancel.get()){p.cancelSession();return PuzzleResult.CANCELLED;}p.check.doClick(0);return PuzzleResult.from(n[0]==1);};
 GameController c=VerifyController99.edt(()->new GameController(view,session,Map.of("time_link",launcher),()->CompletableFuture.completedFuture(null),()->{}));
 try{
 VerifyController99.edt(()->c.loadSlot(SaveSlots.Slot.ONE)).get(10,TimeUnit.SECONDS);VerifyController99.edt(session::saveAuto).get(10,TimeUnit.SECONDS);var before=session.state().snapshot();
 VerifyController99.edt(()->{c.sceneClicked("FUTURE_CORE");return null;});VerifyController99.edt(session::summaries).get(10,TimeUnit.SECONDS);ok(before.equals(disk.load(SaveSlots.Slot.AUTO).state().snapshot()),"cancel preserves saved progress");
 cancel.set(false);int refresh=view.refreshes;VerifyController99.edt(()->{c.sceneClicked("FUTURE_CORE");return null;});VerifyController99.edt(session::summaries).get(10,TimeUnit.SECONDS);var after=session.state().snapshot();ok(view.refreshes==refresh+1&&session.state().done("PZ031")&&session.state().available("PZ026"),"single refresh and final gate");ok(after.items().equals(before.items())&&after.unreadItems().equals(before.unreadItems()),"no item consumption or grant");ok(disk.load(SaveSlots.Slot.AUTO).state().snapshot().equals(after),"autosave matches");
 VerifyController99.edt(()->c.saveManualSlot(SaveSlots.Slot.TWO)).get(10,TimeUnit.SECONDS);VerifyController99.edt(()->c.loadSlot(SaveSlots.Slot.TWO)).get(10,TimeUnit.SECONDS);ok(session.state().done("PZ031")&&session.state().available("PZ026"),"manual load keeps gate");
 var legacyDone=new HashSet<>(after.completed());legacyDone.remove("PZ031");legacyDone.add("PZ026");var old=GameState.restore(s.catalog(),new GameState.Snapshot(2,after.roomId(),legacyDone,after.items(),after.flags(),after.unlockedRooms(),after.unreadItems()));ok(!old.available("PZ031")&&old.available("ACT_INSTALL"),"old final completion not forced to replay");ok(old.objectSteps("FUTURE_CORE").stream().noneMatch(step->step.id().equals("PZ031")),"old completed object has no stale link highlight");
 }finally{VerifyController99.edt(()->{session.close();return null;});}
 }
 public static void main(String[] args)throws Exception{ok(GraphicsEnvironment.isHeadless(),"headless");perms(new int[6],0);ok(solutions==1,"unique solution among 720");VerifyController99.edt(()->{GameFonts.installDefaults();panels();return null;});integration();System.out.println("PASS "+checks+" time link model, input, reference, reward, autosave, load and legacy checks");}
}
