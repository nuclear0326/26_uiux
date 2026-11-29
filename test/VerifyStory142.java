package timeescape.ui;
import java.util.*;import java.util.concurrent.atomic.AtomicInteger;
import timeescape.core.*;import timeescape.system.*;import timeescape.puzzle.*;
import static timeescape.ui.VerifyController99.edt;
import static timeescape.ui.VerifyController99.waitFor;

/** Real event routing and disk snapshots; fake puzzle windows, no application launch. */
public final class VerifyStory142 {
 static int checks;
 static void ok(boolean b,String m){if(!b)throw new AssertionError(m);checks++;}
 static void solve(VerifyController99.Fixture x,String id)throws Exception{
  int before=x.view.refreshes;ok(edt(()->x.c.runPuzzle(id))==PuzzleRunner.Outcome.COMPLETED,"complete "+id);x.drain();
  ok(x.view.refreshes==before+1,"one completion refresh/save route "+id);
  String story=StoryProgress.COMPLETIONS.get(id);if(story!=null)ok(x.session.state().dialogueShown(story),"stored dialogue "+id);
  var snapshot=x.session.state().snapshot();int count=x.view.stories.size();
  ok(edt(()->x.c.runPuzzle(id))==PuzzleRunner.Outcome.IGNORED,"repeat ignored "+id);
  waitFor(edt(()->x.c.loadSlot(SaveSlots.Slot.AUTO)));x.drain();
  ok(x.session.state().snapshot().equals(snapshot)&&count==x.view.stories.size(),"disk reload retains flags and never replays "+id);
 }
 static void travel(VerifyController99.Fixture x,String room)throws Exception{
  edt(()->{x.c.itemClicked("DEVICE");new DeviceActions(x.session.state(),false,()->{},x.view.changed,null).travelTo(room);return null;});x.drain();
  ok(x.session.state().roomId().equals(room),"arrived "+room);
 }
 public static void main(String[] args)throws Exception{
  try(var x=new VerifyController99.Fixture()){
   edt(()->{x.c.startGame();return null;});x.drain();ok(x.session.state().dialogueShown("intro.start"),"intro stored");
   edt(()->{x.c.sceneClicked("CASE");x.c.itemClicked("DEVICE");x.view.intro.run();x.view.arrival.run();return null;});x.drain();
   ok(x.view.failures==1&&x.session.state().dialogueShown("intro.failure"),"failure stored at real event");
   solve(x,"PZ004");edt(()->{x.c.sceneClicked("MEMO");return null;});solve(x,"PZ006");solve(x,"PZ001");
   edt(()->{x.c.sceneClicked("USB");return null;});solve(x,"PZ007");
   solve(x,"PZ021");edt(()->{for(String id:List.of("CASE","CELL","MODULE"))x.c.sceneClicked(id);return null;});solve(x,"PZ010");
   ok(!x.session.state().dialogueShown("travel.past.first"),"unlock and reload do not count as actual arrival");
   var early=x.session.state().snapshot();var earlyFlags=new HashSet<>(early.flags());earlyFlags.removeAll(StoryProgress.flags());
   var legacyEarly=GameState.restore(x.session.state().catalog(),new GameState.Snapshot(2,early.roomId(),early.completed(),early.items(),earlyFlags,early.unlockedRooms(),early.unreadItems()));
   ok(legacyEarly.dialogueShown("travel.past.first")&&legacyEarly.dialogueShown("repair.module")&&!legacyEarly.dialogueShown("research.core.clue")&&!legacyEarly.dialogueShown("travel.future.first"),"partial old save suppresses only elapsed events/open-era arrivals");
   travel(x,"past_1");ok(x.session.state().dialogueShown("travel.past.first"),"first past arrival stored");
   waitFor(edt(()->x.c.saveManualSlot(SaveSlots.Slot.TWO)));int savedScenes=x.view.stories.size();
   waitFor(edt(()->x.c.loadSlot(SaveSlots.Slot.TWO)));x.drain();
   ok(x.session.state().dialogueShown("travel.past.first")&&savedScenes==x.view.stories.size(),"manual slot keeps seen arrival without replay");
   int n=x.view.stories.size();travel(x,"present_1");travel(x,"past_1");ok(x.view.stories.size()==n,"past revisits silent");
   edt(()->{x.c.sceneClicked("PAST_MEMO");return null;});solve(x,"PZ022");edt(()->{x.c.itemClicked("ARCHIVE_LOG");return null;});x.drain();n=x.view.stories.size();
   ok(x.session.state().dialogueShown("research.core.clue"),"read event stored");
   edt(()->{x.c.itemClicked("ARCHIVE_LOG");return null;});ok(x.view.stories.size()==n,"re-read silent");
   solve(x,"PZ032");solve(x,"PZ027");travel(x,"present_1");solve(x,"PZ023");solve(x,"PZ008");solve(x,"PZ028");solve(x,"PZ011");
   travel(x,"past_1");solve(x,"PZ002");solve(x,"PZ033");solve(x,"PZ029");
   ok(!x.session.state().dialogueShown("repair.stabilized"),"tuning is not installation");
   edt(()->{x.c.itemClicked("TUNED_SPARE");x.c.itemClicked("DEVICE");new DeviceActions(x.session.state(),true,()->{},x.view.changed,null).activate();return null;});x.drain();
   ok(x.session.state().dialogueShown("repair.stabilized")&&!x.session.state().has("TUNED_SPARE"),"actual installation commits story and consumption");
   travel(x,"future_1");ok(x.session.state().dialogueShown("travel.future.first"),"actual future arrival");
   n=x.view.stories.size();travel(x,"past_1");travel(x,"future_1");ok(x.view.stories.size()==n,"future revisits silent");
   solve(x,"PZ024");solve(x,"PZ030");solve(x,"PZ025");solve(x,"PZ031");solve(x,"PZ026");
   ok(x.session.state().isEscaped()&&x.view.ends==1,"ending commits once before presentation");
   ok(new HashSet<>(x.view.stories).size()==12&&x.view.stories.size()==12,"all twelve non-intro scenes exactly once");
   for(String id:StoryProgress.SCENES)ok(x.session.state().dialogueShown(id),"all thirteen persisted "+id);
   var snap=x.session.state().snapshot();var oldFlags=new HashSet<>(snap.flags());oldFlags.removeAll(StoryProgress.flags());
   GameState old=GameState.restore(x.session.state().catalog(),new GameState.Snapshot(2,snap.roomId(),snap.completed(),snap.items(),oldFlags,snap.unlockedRooms(),snap.unreadItems()));
   ok(old.snapshot().completed().equals(snap.completed())&&old.snapshot().items().equals(snap.items())&&old.snapshot().unreadItems().equals(snap.unreadItems())&&old.snapshot().unlockedRooms().equals(snap.unlockedRooms()),"legacy migration preserves gameplay and unread state");
   for(String id:StoryProgress.SCENES)ok(!old.markDialogueShown(id),"legacy past events never replay "+id);
   ok(GameState.restore(old.catalog(),old.snapshot()).snapshot().equals(old.snapshot()),"legacy migration idempotent");
   edt(()->{x.c.resetGame();return null;});ok(!x.session.state().dialogueShown("travel.past.first")&&!x.session.state().dialogueShown("ending.completed"),"new game resets presentation records");
  }
  edt(()->{GameState s=GameState.newGame();GameScenePanel scene=new GameScenePanel(id->{});MissionPanel m=new MissionPanel();InventoryPanel i=new InventoryPanel(id->{});GameHud h=new GameHud(scene,m,i,()->{},()->{},()->{});AtomicInteger ended=new AtomicInteger();
   h.showDialogue(DialogueCatalog.standard().scene("ending.completed"),ended::incrementAndGet);
   ok(ended.get()==0,"ending notice waits for dialogue");h.dialogue.revealAll();h.dialogue.advance();ok(ended.get()==0,"page one does not close ending");h.dialogue.revealAll();h.dialogue.advance();h.dialogue.advance();ok(ended.get()==1,"ending callback once after last page");
   h.showDialogue(DialogueCatalog.standard().scene("ending.completed"),ended::incrementAndGet);h.dismissDialogue();h.dialogue.advance();ok(ended.get()==1,"load/new session dismissal cancels stale ending callback");h.removeNotify();return null;});
  System.out.println("PASS "+checks+" one-shot scene, actual arrival, installation, ending ordering and persistent legacy/new save checks; no game windows.");
 }
}
