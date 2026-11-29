package timeescape.ui;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import timeescape.core.*;
import timeescape.puzzle.PuzzleRunner;
import timeescape.system.*;
import static timeescape.ui.VerifyController99.edt;
import static timeescape.ui.VerifyController99.waitFor;

/** Real controller/session/save path with frame-free launchers; no game or audio initialization. */
public final class VerifyRepairStory141 {
 static void ok(boolean value,String detail){if(!value)throw new AssertionError(detail);}
 public static void main(String[] args)throws Exception{
  for(String id:List.of("repair.analysis","repair.module")){
   var pages=DialogueCatalog.standard().scene(id);
   ok(pages.size()==2,"result and monologue pages: "+id);
   ok(!String.join("",pages).contains("에너지 코어"),"no premature future technology reveal");
  }
  try(var x=new VerifyController99.Fixture()){
   edt(()->{x.session.startNew();x.view.has=true;GameState s=x.session.state();
    s.complete("TUT001");s.usePrototype();s.complete("PZ004");s.complete("ACT_GET_CIPHER");s.complete("PZ006");s.complete("PZ001");s.collect("USB");s.complete("PZ007");return null;});
   int refresh=x.view.refreshes;
   ok(edt(()->x.c.runPuzzle("PZ021"))==PuzzleRunner.Outcome.COMPLETED,"analysis completes");
   x.drain();
   ok(x.view.stories.equals(List.of("repair.analysis")),"one analysis dialogue");
   ok(x.view.refreshes==refresh+1,"one completion refresh");
   GameState saved=new SaveSlots(x.dir,ProgressCatalog.standard()).load(SaveSlots.Slot.AUTO).state();
   ok(saved.has("FAULT_REPORT")&&saved.canCollect("CASE")&&!saved.done("PZ010"),"analysis reward and repair prerequisite saved before dialogue dismissal");
   ok(edt(()->x.c.runPuzzle("PZ021"))==PuzzleRunner.Outcome.IGNORED,"completed puzzle cannot replay dialogue/reward");
   edt(()->{for(String id:List.of("CASE","CELL","MODULE"))x.session.state().collect(id);return null;});
   ok(x.session.state().deviceNext().equals("작업대에서 손상된 모듈을 교체하세요."),"ready goal");
   refresh=x.view.refreshes;
   ok(edt(()->x.c.runPuzzle("PZ010"))==PuzzleRunner.Outcome.COMPLETED,"module completes");
   x.drain();
   ok(x.view.refreshes==refresh+1&&x.view.stories.equals(List.of("repair.analysis","repair.module")),"module presentation once after refresh");
   saved=new SaveSlots(x.dir,ProgressCatalog.standard()).load(SaveSlots.Slot.AUTO).state();
   ok(saved.done("PZ010")&&saved.roomUnlocked("past_1")&&!saved.roomUnlocked("future_1"),"past opens, future stays locked");
   ok(saved.has("DEVICE")&&!saved.has("CASE")&&!saved.has("CELL")&&!saved.has("MODULE"),"module consumes same materials");
   ok(TimeTravelGuide.goal(saved).equals("과거로 이동해 책상 오른쪽 연구 메모를 읽으세요."),"departure goal includes required memo");
   var before=saved.snapshot();
   waitFor(edt(()->x.c.loadSlot(SaveSlots.Slot.AUTO)));x.drain();
   ok(x.session.state().snapshot().equals(before),"reload preserves all progress");
   ok(x.view.stories.size()==2,"reload never replays story");
   edt(()->{var inv=new InventoryPanel(id->{});inv.refresh(x.session.state(),false);
    for(var c:inv.getComponents())if(c instanceof javax.swing.JButton b){
     if("DEVICE".equals(b.getName()))ok(b.getAccessibleContext().getAccessibleDescription().contains("추가 수리"),"device explanation reflects emergency repair");
     if("FAULT_REPORT".equals(b.getName()))ok(b.getAccessibleContext().getAccessibleDescription().contains("정밀 진단"),"report remains useful for revisit");
    }return null;});
  }
  System.out.println("PASS approved story, one completion presentation/refresh, rewards, consumed parts, travel gates and reload without replay; no game window.");
 }
}
