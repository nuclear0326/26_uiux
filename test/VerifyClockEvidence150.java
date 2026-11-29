package timeescape.ui;
import java.awt.*;import java.awt.event.*;import java.awt.image.BufferedImage;import java.nio.file.*;import java.util.*;import javax.imageio.ImageIO;import javax.swing.*;
import timeescape.core.*;import timeescape.system.*;import timeescape.puzzle.*;
import static timeescape.ui.VerifyController99.edt;import static timeescape.ui.VerifyController99.waitFor;

public final class VerifyClockEvidence150 {
 static int checks;
 static void ok(boolean b,String m){if(!b)throw new AssertionError(m);checks++;}
 static BufferedImage render(JComponent p,int w,int h){return VerifyArchiveLock133.paint(p,w,h);}
 static void save(JComponent p,int w,int h,Path out,String name)throws Exception{ImageIO.write(render(p,w,h),"png",out.resolve(name+".png").toFile());}
 static void panels(Path out)throws Exception{
  GameFonts.installDefaults();
  for(int[] size:new int[][]{{900,760},{1000,820},{1200,900}}){
   int[] done={0},closed={0};ClockFocusPanel p=new ClockFocusPanel(()->done[0]++,()->closed[0]++);VerifyClock125.size(p,size[0],size[1]);
   VerifyClock125.drag(p,ClockFocusPanel.Hand.HOUR,8);VerifyClock125.drag(p,ClockFocusPanel.Hand.MINUTE,20);p.journalButton.doClick(0);
   ok(p.journal.isVisible()&&!p.dial.isEnabled()&&!p.action.isEnabled()&&!p.reset.isEnabled(),"journal blocks all puzzle controls");
   VerifyClock125.drag(p,ClockFocusPanel.Hand.HOUR,10);p.action.doClick(0);p.reset.doClick(0);p.developerSkip();
   ok(p.model.hour()==8&&p.model.minute()==20&&done[0]==0&&closed[0]==0,"view, stale drag, reset and skip cannot change progress");
   render(p,size[0],size[1]);ok(p.journal.paper.getWidth()<=size[0]-60,"journal fits screen");
   ok(p.journal.text.getPreferredSize().height<=p.journal.text.getHeight(),"all journal clue text fits");
   p.journal.dismiss.doClick(0);ok(!p.journal.isVisible()&&p.action.isEnabled()&&p.dial.isEnabled()&&p.model.hour()==8&&p.model.minute()==20,"X returns to previous hands");
   p.openJournal();p.journal.back.doClick(0);ok(!p.journal.isVisible()&&closed[0]==0,"Back closes journal only");
   p.openJournal();p.getActionMap().get("clock-close").actionPerformed(null);ok(!p.journal.isVisible()&&closed[0]==0,"Escape closes journal only");
   // A pending preview drag is cancelled before reading; committed hand position survives.
   VerifyClock125.mouse(p,MouseEvent.MOUSE_PRESSED,VerifyClock125.start(p,ClockFocusPanel.Hand.MINUTE),1);VerifyClock125.mouse(p,MouseEvent.MOUSE_DRAGGED,VerifyClock125.point(p,8,.8),1);p.openJournal();
   VerifyClock125.mouse(p,MouseEvent.MOUSE_RELEASED,VerifyClock125.point(p,8,.8),1);p.closeJournal();ok(p.model.minute()==20,"late release cannot modify saved hand after opening journal");
   VerifyClock125.drag(p,ClockFocusPanel.Hand.HOUR,10);VerifyClock125.drag(p,ClockFocusPanel.Hand.MINUTE,10);p.openJournal();p.developerSkip();ok(done[0]==0,"correct time with journal still uncommitted");p.closeJournal();p.action.doClick(0);p.action.doClick(0);ok(done[0]==1,"same correct time completes once");
   p.openJournal();ok(!p.journal.isVisible(),"finished session cannot reopen reference");
  }
  ClockFocusPanel p=new ClockFocusPanel(()->{},()->{});VerifyClock125.size(p,1000,820);VerifyClock125.drag(p,ClockFocusPanel.Hand.HOUR,8);VerifyClock125.drag(p,ClockFocusPanel.Hand.MINUTE,20);
  save(p,1000,820,out,"01-clock-applied");p.openJournal();save(p,1000,820,out,"02-journal-applied");p.closeJournal();save(p,1000,820,out,"03-hands-retained");
  GameState s=VerifyClock125.ready();GameScenePanel scene=new GameScenePanel(id->{});scene.setEra(s.era());scene.restorePowered(s.powered());scene.setProgressHints(s);MissionPanel m=new MissionPanel();m.refresh(s);InventoryPanel inv=new InventoryPanel(id->{});inv.refresh(s,false);GameHud hud=new GameHud(scene,m,inv,()->{},()->{},()->{});hud.setLocation("현재","연구실");render(hud,1440,960);hud.openNotebook("records");save(hud,1440,960,out,"04-current-goal");hud.closeNotebook();
  hud.showDialogue(DialogueCatalog.standard().scene("research.clock.record"),()->{});hud.dialogue.revealAll();hud.dialogue.advance();hud.dialogue.revealAll();save(hud,1440,960,out,"05-clock-dialogue");hud.removeNotify();
 }
 static void persistence()throws Exception{
  try(var f=new VerifyController99.Fixture()){
   SaveSlots disk=new SaveSlots(f.dir,ProgressCatalog.standard());GameState ready=VerifyClock125.ready();disk.saveManual(SaveSlots.Slot.ONE,ready.snapshot());
   waitFor(edt(()->f.c.loadSlot(SaveSlots.Slot.ONE)));f.drain();int n=f.view.stories.size();
   ok(edt(()->f.c.runPuzzle("PZ023"))==PuzzleRunner.Outcome.COMPLETED,"real controller completes clock");f.drain();
   ok(f.view.stories.size()==n+1&&f.view.stories.get(n).equals("research.clock.record"),"new record scene once");
   var s=f.session.state();ok(s.has("CLOCK_RECORD")&&s.isItemUnread("CLOCK_RECORD")&&s.has("ARCHIVE_LOG")&&s.available("PZ008"),"reward, unread journal and next stage unchanged");
   ok(s.dialogueShown("research.clock.record"),"story presentation persisted");var snap=s.snapshot();
   waitFor(edt(()->f.c.saveManualSlot(SaveSlots.Slot.TWO)));waitFor(edt(()->f.c.loadSlot(SaveSlots.Slot.TWO)));f.drain();ok(f.session.state().snapshot().equals(snap)&&f.view.stories.size()==n+1,"manual load preserves all state without replay");
   ok(edt(()->f.c.runPuzzle("PZ023"))==PuzzleRunner.Outcome.IGNORED,"no repeated reward");
   GameState old=VerifyClock125.ready();old.complete("PZ023");disk.saveManual(SaveSlots.Slot.THREE,old.snapshot());waitFor(edt(()->f.c.loadSlot(SaveSlots.Slot.THREE)));f.drain();ok(f.session.state().done("PZ023")&&f.session.state().has("CLOCK_RECORD")&&f.view.stories.size()==n+1,"old completed clock save neither replays nor loses reward");
  }
 }
 public static void main(String[] args)throws Exception{
  ok(GraphicsEnvironment.isHeadless(),"no game window");ok(ClockResearch.JOURNAL.contains("10시 정각")&&ClockResearch.JOURNAL.contains("10분 후")&&!ClockResearch.JOURNAL.contains("10시 10분"),"derive target from evidence");
  ok(ClockResearch.RECORD.contains("3.4초")&&ClockResearch.RECORD.contains("세 번째 수신부"),"normal timing and future clue retained");
  ok(ArchivedResearch.content("ARCHIVE_LOG").contains(ClockResearch.JOURNAL)&&ArchivedResearch.content("CLOCK_RECORD").contains("3.4초"),"archived references match current text");
  ok(TimeTravelGuide.goal(VerifyClock125.ready()).equals("벽시계의 잠금을 풀어 정상 실험 기록을 확보하세요."),"present revisit goal");
  Path out=timeescape.testutil.ArtifactPaths.output("v150-preview");Files.createDirectories(out);edt(()->{panels(out);return null;});persistence();
  System.out.println("PASS "+checks+" local journal controls, retained hands, evidence text, one-time dialogue, reward and old/new save checks; game not launched.");
 }
}
