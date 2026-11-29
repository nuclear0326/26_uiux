package timeescape.ui;
import timeescape.system.GameText;

import java.util.List;
import timeescape.core.GameState;

/** Read-only presentation policy. Owned items and saved progress remain untouched. */
final class ArchivedResearch {
 static final List<String> IDS=List.of("USB","FAULT_REPORT","CIPHER_TABLE","ARCHIVE_LOG","CLOCK_RECORD","CALIBRATION_RECORD","CORE_BLUEPRINT");
 private ArchivedResearch(){}
 static boolean finished(GameState s,String id){
  if(!s.has(id)||!IDS.contains(id))return false;
  // Check every declared consumer, not current availability (another era can be locked).
  for(var step:s.catalog().steps().values())if(step.items().contains(id)&&!resolved(s,step.id()))return false;
  // Documents also explain these later tasks without being item gates themselves.
  return switch(id){
   case "ARCHIVE_LOG" -> resolved(s,"ACT_REPAIR");
   case "FAULT_REPORT" -> resolved(s,"PZ010");
   case "CALIBRATION_RECORD" -> resolved(s,"PZ029");
   case "CORE_BLUEPRINT" -> resolved(s,"PZ031");
   default -> true;
  };
 }
 private static boolean resolved(GameState s,String step){
  if(!s.catalog().steps().containsKey(step)||s.done(step))return true;
  return switch(step){
   case "PZ028" -> s.diagnosticSatisfied();
   case "PZ029" -> s.isWatchRepaired();
   case "PZ030" -> s.coreSeparationSatisfied();
   case "PZ031" -> s.timeLinksSatisfied();
   default -> false;
  };
 }
 static List<String> items(GameState s){return IDS.stream().filter(id->finished(s,id)).toList();}
 static String summary(String id){return switch(id){
  case "USB" -> GameText.get("archive.001");
  case "FAULT_REPORT" -> GameText.get("archive.002");
  case "CIPHER_TABLE" -> GameText.get("archive.003");
  case "ARCHIVE_LOG" -> GameText.get("archive.004");
  case "CLOCK_RECORD" -> GameText.get("archive.005");
  case "CALIBRATION_RECORD" -> GameText.get("archive.006");
  case "CORE_BLUEPRINT" -> GameText.get("archive.007");
  default -> "";
 };}
 static String content(String id){return switch(id){
  case "USB" -> GameText.get("archive.008");
  case "FAULT_REPORT" -> GameText.get("archive.009");
  case "CIPHER_TABLE" -> GameText.get("archive.010");
  case "ARCHIVE_LOG" -> GameText.get("archive.011") + ClockResearch.ARCHIVE;
  case "CLOCK_RECORD" -> GameText.get("archive.012") + ClockResearch.RECORD + GameText.get("archive.013");
  case "CALIBRATION_RECORD" -> GameText.get("archive.014");
  case "CORE_BLUEPRINT" -> GameText.get("archive.015");
  default -> "";
 };}
}
