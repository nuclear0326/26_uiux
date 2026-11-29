package timeescape.ui;

import java.nio.file.Files;
import java.util.*;
import timeescape.core.*;
import timeescape.puzzle.*;
import timeescape.scene.InteractionHint;
import timeescape.system.SaveStore;

/** Uses real progression, scene routing and completion callbacks without opening windows. */
public final class VerifyRevisitProgression {
 static int checks;
 static void ok(boolean value,String message){if(!value)throw new AssertionError(message);checks++;}
 static void blocked(Runnable action){try{action.run();throw new AssertionError("unexpected progression");}catch(IllegalStateException expected){checks++;}}
 static void reload(VerifyInteractions97.Host h)throws Exception{var before=h.current.snapshot();h.roundTrip();ok(before.equals(h.current.snapshot()),"every milestone survives disk load exactly");}
 static void solve(VerifyInteractions97.Host h,SceneInteractionHandler scene,String object,String id)throws Exception{
  var before=h.current.snapshot();int saves=h.saves;
  h.outcome=PuzzleResult.CANCELLED;h.runner.run(id);ok(before.equals(h.current.snapshot())&&saves==h.saves,"cancel cannot reward or save "+id);
  h.outcome=PuzzleResult.SOLVED;scene.interact(object);ok(h.lastPuzzle.equals(id)&&h.current.done(id)&&h.saves==saves+1,"correct next puzzle and single save "+id);reload(h);
 }
 static void travel(VerifyInteractions97.Host h,String room)throws Exception{
  ItemUseHandler items=new ItemUseHandler(h);items.use("DEVICE");int saves=h.saves;
  new DeviceActions(h.current,false,()->{},h.changed,null).travelTo(room);
  ok(h.current.roomId().equals(room)&&h.saves==saves+1,"travel callback saves selected room");reload(h);
 }
 static void fullRoute()throws Exception{
  try(var h=new VerifyInteractions97.Host()){
   var scene=new SceneInteractionHandler(h);var items=new ItemUseHandler(h);
   h.current.takePrototype();h.current.usePrototype();
   solve(h,scene,"POWER","PZ004");scene.interact("MEMO");
   solve(h,scene,"PRESENT_PC","PZ006");solve(h,scene,"PRESENT_PC","PZ001");
   scene.interact("USB");solve(h,scene,"PRESENT_PC","PZ007");
   ok(!h.current.canCollect("CASE")&&!h.current.available("PZ008"),"analysis gates repair materials; no early blueprint");
   solve(h,scene,"PRESENT_PC","PZ021");
   ok(h.current.has("FAULT_REPORT")&&!h.current.available("PZ008")&&!h.current.available("PZ011"),"report opens initial repair only");
   for(String id:List.of("CASE","CELL","MODULE"))scene.interact(id);
   solve(h,scene,"WORKBENCH","PZ010");
   ok(h.current.canDepart()&&!h.current.done("PZ008")&&!h.current.done("PZ011")&&!h.current.has("CASE"),"past opens after assembly without revisit puzzles");
   ok(InteractionHint.of(h.current,"WORKBENCH")==InteractionHint.LATER,"later workbench has light only");
   travel(h,"past_1");blocked(()->h.current.complete("PZ002"));
   ok(!h.current.canEnter("future_1")&&InteractionHint.of(h.current,"PAST_SPARE")==InteractionHint.LATER,"past first visit cannot bypass return");
   scene.interact("PAST_MEMO");solve(h,scene,"PAST_BOOKSHELF","PZ022");items.use("ARCHIVE_LOG");reload(h);solve(h,scene,"PAST_ARCHIVE","PZ032");solve(h,scene,"PAST_BLUEPRINT","PZ027");
   ok(!h.current.available("ACT_REPAIR")&&!h.current.roomUnlocked("future_1"),"journal alone never opens future");
   travel(h,"present_1");ok(TimeTravelGuide.goal(h.current).contains("벽시계"),"return starts at clock");
   solve(h,scene,"PRESENT_CLOCK","PZ023");
   ok(h.current.available("PZ008")&&!h.current.available("PZ011"),"clock opens blueprint only");
   h.events.clear();scene.interact("PRESENT_PC");items.use("FAULT_REPORT");
   ok(h.events.stream().filter(e->e.startsWith("log:")).allMatch(e->e.contains("설계도")),"PC and report follow revisit objective rather than suggesting another departure");
   solve(h,scene,"WORKBENCH","PZ008");
   ok(h.current.available("PZ028")&&!h.current.available("PZ011"),"blueprint opens diagnosis before coordinates");
   solve(h,scene,"PRESENT_PC","PZ028");
   ok(h.current.available("PZ011")&&!h.current.roomUnlocked("future_1"),"diagnosis opens coordinates only");
   solve(h,scene,"WORKBENCH","PZ011");
   ok(!h.current.roomUnlocked("future_1")&&TimeTravelGuide.goal(h.current).contains("과거로"),"coordinates still need past repair");
   travel(h,"past_1");solve(h,scene,"PAST_SPARE","PZ002");
   solve(h,scene,"PAST_PRECISION","PZ033");solve(h,scene,"PAST_PRECISION","PZ029");items.use("TUNED_SPARE");items.use("DEVICE");int saves=h.saves;
   new DeviceActions(h.current,h.deviceSelection,()->{},h.changed,null).activate();
   ok(h.current.isWatchRepaired()&&h.current.roomUnlocked("future_1")&&!h.current.has("SPARE")&&h.saves==saves+1,"repair consumes part and opens future once");reload(h);
   travel(h,"future_1");
   for(String id:List.of("PZ024","PZ030","PZ025","PZ031","PZ026"))solve(h,scene,"FUTURE_CORE",id);
   h.current.installCorePart();h.current.escape();h.refresh();reload(h);
   var before=h.current.snapshot();travel(h,"present_1");travel(h,"past_1");travel(h,"future_1");
   ok(h.current.snapshot().equals(before),"all rooms remain revisitable without repeating rewards");
  }
 }
 static void compatibility()throws Exception{
  String old=Files.readString(java.nio.file.Path.of("test/fixtures/progression-before-revisit.properties"));
  var previous=ProgressCatalog.read(new java.io.StringReader(old));
  GameState s=new GameState(previous);for(String id:List.of("PZ004","ACT_GET_CIPHER","PZ006","PZ001"))s.complete(id);
  s.collect("USB");s.complete("PZ007");s.complete("PZ021");s.complete("PZ008");
  for(String id:List.of("CASE","CELL","MODULE"))s.collect(id);s.complete("PZ010");
  var oldSave=s.snapshot();var store=new SaveStore(Files.createTempDirectory("revisit-legacy-"),ProgressCatalog.standard());store.save(oldSave);
  var resumed=store.load().orElseThrow().state();
  ok(resumed.done("PZ008")&&resumed.roomUnlocked("past_1")&&resumed.done("GATE001"),"old assembly checkpoint gains earned past gate without replaying blueprint");
  ok(oldSave.items().equals(resumed.snapshot().items())&&oldSave.unreadItems().equals(resumed.snapshot().unreadItems())&&oldSave.flags().equals(resumed.snapshot().flags()),"migration cannot consume or regrant items or reset read flags");
  var once=resumed.snapshot();ok(once.equals(GameState.restore(resumed.catalog(),once).snapshot()),"gate reconciliation is idempotent");
  s.complete("PZ011");s.moveToPast();s.complete("PZ002");s.complete("PZ022");s.complete("ACT_READ_ARCHIVE");timeescape.testutil.ExpandedProgress.bench(s);s.repairWatch();s.moveToFuture();
  var unlocked=s.snapshot();ok(GameState.restore(ProgressCatalog.standard(),unlocked).snapshot().equals(unlocked),"old unlocked future and completed puzzles remain intact");
 }
 public static void main(String[] args)throws Exception{fullRoute();compatibility();System.out.println("PASS "+checks+" revisit route, callbacks, cancellation, save and legacy checks; no game launched");}
}
