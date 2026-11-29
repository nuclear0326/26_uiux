package timeescape.testutil;
import timeescape.core.GameState;
/** Explicit new prerequisite setup for existing downstream regression scenarios. */
public final class ExpandedProgress {
 public static void beforeBlueprint(GameState s){
  if(!s.roomUnlocked("past_1"))throw new IllegalStateException("complete initial module repair first");
  if(!s.roomId().equals("past_1"))s.enterRoom("past_1");
  archive(s);s.complete("PZ032");s.complete("PZ027");s.enterRoom("present_1");s.complete("PZ023");
 }
 public static void diagnosis(GameState s){if(s.catalog().steps().containsKey("PZ028")&&!s.diagnosticSatisfied())s.complete("PZ028");}
 public static void coordinates(GameState s){
  if(s.done("PZ011"))return;
  String room=s.roomId();beforeBlueprint(s);s.complete("PZ008");diagnosis(s);s.complete("PZ011");
  if(!room.equals(s.roomId()))s.enterRoom(room);
 }
 public static void future(GameState s){
  coordinates(s);if(!s.roomId().equals("past_1"))s.enterRoom("past_1");
  s.complete("PZ002");repair(s);s.enterRoom("future_1");
 }
 public static void archive(GameState s){if(s.roomId().equals("past_1")&&s.done("GATE001")){s.complete("ACT_READ_PAST_MEMO");s.complete("PZ022");s.complete("ACT_READ_ARCHIVE");}}
 public static void bench(GameState s){if(s.isWatchRepaired()||!s.catalog().steps().containsKey("PZ033"))return;s.complete("PZ033");s.complete("PZ029");}
 public static void repair(GameState s){archive(s);bench(s);s.repairWatch();}
 public static void beforeOutput(GameState s){
  if(s.coreSeparationSatisfied())return;
  String room=s.roomId();if(!room.equals("future_1"))throw new IllegalStateException("future fixture only");
  s.enterRoom("past_1");archive(s);s.complete("PZ032");s.complete("PZ027");s.enterRoom("present_1");s.complete("PZ023");s.enterRoom("future_1");s.complete("PZ024");
 }
 public static void core(GameState s){beforeOutput(s);s.collectCorePart();if(!s.isCoreInstalled()){s.complete("PZ025");s.complete("PZ031");s.complete("PZ026");}}
}
