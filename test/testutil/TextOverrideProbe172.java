package timeescape.ui;
import java.nio.file.*;
import java.util.*;
import javax.swing.*;
import timeescape.core.*;
import timeescape.system.*;

/** Headless child process, never a game/window entry point. */
public final class TextOverrideProbe172 {
 static void ok(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] args)throws Exception{
  ok(java.awt.GraphicsEnvironment.isHeadless(),"headless required");String marker=args[0];
  if(marker.equals("fallback")){ok(DialogueCatalog.standard().scene("intro.start").getFirst().contains("시험 준비"),"invalid dialogue restored");return;}
  GameState s=GameState.newGame();s.takePrototype();s.markDialogueShown("intro.start");var before=s.snapshot();
  SwingUtilities.invokeAndWait(()->{
   ok(InventoryPanel.itemName(s,"DEVICE").equals(marker+" 장치"),"actual item title uses external text");
   InventoryPanel inventory=new InventoryPanel(id->{});inventory.refresh(s,false);boolean found=false;
   for(var c:inventory.getComponents())if(c instanceof JButton b&&"DEVICE".equals(b.getName())){found=true;ok(b.getAccessibleContext().getAccessibleDescription().equals(marker+" 아이템 설명"),"actual item detail uses external text");}
   ok(found,"device row exists");
  });
  ok(DialogueCatalog.standard().scene("intro.start").getFirst().equals(marker+" 시작 대사"),"actual story uses external dialogue");
  ok(s.snapshot().equals(before),"rendering edited text preserves all state");
  var slots=new SaveSlots(Files.createTempDirectory("text-save172-"),s.catalog());slots.saveManual(SaveSlots.Slot.ONE,before);
  GameState restored=slots.load(SaveSlots.Slot.ONE).state();ok(restored.snapshot().equals(before)&&restored.dialogueShown("intro.start"),"text edit does not reset saved one-shot flag or inventory");
  s.usePrototype();for(String id:List.of("PZ004","ACT_GET_CIPHER","PZ006","PZ001"))s.complete(id);s.collect("USB");s.complete("PZ007");s.complete("PZ021");for(String id:List.of("CASE","CELL","MODULE"))s.collect(id);
  ok(s.deviceNext().equals(marker+" 작업대 목표"),"real next objective resolves external catalog text");
  ok(s.available("PZ010")&&!s.roomUnlocked("past_1"),"text did not bypass gate");s.complete("PZ010");
  ok(!s.has("CASE")&&!s.has("CELL")&&!s.has("MODULE")&&s.roomUnlocked("past_1")&&!s.roomUnlocked("future_1"),"same consumption and travel unlock after edited text");
  String value=GameText.get("item.DEVICE.name");Files.writeString(Path.of(System.getProperty("timeescape.textDir"),"messages.txt"),"[item.DEVICE.name]\n다음 실행부터\n");ok(GameText.get("item.DEVICE.name").equals(value),"text loaded once, no per-frame disk reads");
  System.out.println("PASS "+marker);
 }
}
