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
import timeescape.model.Era;
import timeescape.puzzle.*;
import timeescape.scene.*;
import timeescape.system.*;

/** Uses production drag events and controller/autosave without opening the game. */
public final class VerifyCoreBlueprint134 {
 static int checks;
 static void ok(boolean b,String why){if(!b)throw new AssertionError(why);checks++;}
 static <T>T edt(Callable<T> f)throws Exception{return VerifyController99.edt(f);}
 static <T>T waitFor(CompletableFuture<T> f)throws Exception{return f.get(10,TimeUnit.SECONDS);}
 static GameState ready(){GameState s=VerifyArchiveLock133.before();s.complete("PZ032");return s;}
 static void panels()throws Exception{
  for(int[] size:new int[][]{{1120,820},{1000,820},{900,760}}){
   AtomicInteger solved=new AtomicInteger(),closed=new AtomicInteger();var p=SchematicPuzzlePanel.core(solved::incrementAndGet,closed::incrementAndGet);
   VerifyArchiveLock133.paint(p,size[0],size[1]);VerifyLogin102.bounds(p);VerifyPuzzleLayout106.textBounds(p);
   p.verify();ok(solved.get()==0,"empty confirmation rejected");
   int first=p.model.pieceAt(9),second=p.model.pieceAt(10);VerifySchematic110.move(p,9,0);ok(p.model.pieceAt(0)==first,"drag to board");
   VerifySchematic110.move(p,10,0);ok(p.model.pieceAt(0)==second&&p.model.pieceAt(10)==first,"occupied cell swaps without losing pieces");
   VerifySchematic110.move(p,0,9);ok(p.model.pieceAt(9)==second&&p.model.pieceAt(0)<0,"placed piece returns to tray");
   int[] before=p.model.snapshot();VerifySchematic110.press(p,9);VerifySchematic110.event(p,MouseEvent.MOUSE_RELEASED,new Point(-10,-10));ok(Arrays.equals(before,p.model.snapshot()),"outside drop does nothing");
   VerifySchematic110.press(p,9);p.getActionMap().get("cancel-drag").actionPerformed(null);ok(closed.get()==0&&p.source<0,"first escape cancels drag");
   p.reset.doClick(0);ok(p.model.placed()==0,"reset retains all nine pieces");
   VerifySchematic110.assemble(p);VerifySchematic110.move(p,0,1);p.verify();ok(solved.get()==0&&p.model.placed()==9,"filled but wrong board cannot complete");
   VerifySchematic110.move(p,0,1);ok(p.model.solved()&&solved.get()==0,"arranging alone does not complete");
   p.action.doClick(0);p.verify();p.reset.doClick(0);p.developerSkip();VerifySchematic110.move(p,0,1);ok(solved.get()==1&&p.model.solved(),"confirm commits once and stale inputs ignored");
   var cancelled=SchematicPuzzlePanel.core(solved::incrementAndGet,closed::incrementAndGet);VerifyArchiveLock133.paint(cancelled,size[0],size[1]);VerifySchematic110.move(cancelled,9,0);cancelled.getActionMap().get("cancel-drag").actionPerformed(null);cancelled.developerSkip();ok(closed.get()==1&&solved.get()==1,"closing cannot complete");
   var reopened=SchematicPuzzlePanel.core(solved::incrementAndGet,()->{});ok(reopened.model.placed()==0,"reopen starts fresh");reopened.developerSkip();reopened.developerSkip();ok(solved.get()==2,"developer shortcut uses one completion");
  }
 }
 static void progression(){
  var before=VerifyArchiveLock133.before();ok(!before.available("PZ027")&&InteractionHint.of(before,"PAST_BLUEPRINT")==InteractionHint.LATER,"archive must be completed");
  before.complete("PZ032");ok(before.available("PZ027")&&before.has("CORE_BLUEPRINT_PIECES")&&InteractionHint.of(before,"PAST_BLUEPRINT")==InteractionHint.READY,"reward enables workbench");
  before.enterRoom("present_1");ok(!before.available("PZ027")&&!before.available("PZ023"),"no current completion or skipping restoration");before.enterRoom("past_1");
  var missing=GameState.restore(before.catalog(),new GameState.Snapshot(2,before.roomId(),before.snapshot().completed(),Set.of("DEVICE","ARCHIVE_LOG"),before.snapshot().flags(),before.snapshot().unlockedRooms(),Set.of()));
  ok(!missing.available("PZ027"),"completion ID alone cannot replace missing material");
  before.complete("PZ027");ok(!before.has("CORE_BLUEPRINT_PIECES")&&!before.isItemUnread("CORE_BLUEPRINT_PIECES")&&before.has("CORE_BLUEPRINT")&&before.isItemUnread("CORE_BLUEPRINT"),"atomic consumption and new unread reward");
  ok(before.has("ARCHIVE_LOG")&&!before.roomUnlocked("future_1")&&InteractionHint.of(before,"PAST_BLUEPRINT")==InteractionHint.NONE,"other inventory and future lock preserved");
  var snap=before.snapshot();before.complete("PZ027");ok(snap.equals(before.snapshot()),"completion cannot duplicate reward");before.enterRoom("present_1");ok(before.available("PZ023"),"next implemented stage opens");
  var old=ready();var done=new HashSet<>(old.snapshot().completed());done.add("PZ023");old=GameState.restore(old.catalog(),new GameState.Snapshot(2,"present_1",done,old.snapshot().items(),old.snapshot().flags(),old.snapshot().unlockedRooms(),old.snapshot().unreadItems()));
  ok(old.available("PZ008")&&!old.has("CORE_BLUEPRINT")&&TimeTravelGuide.goal(old).equals("과거 설계 작업대에서 코어 설계도를 복원하세요."),"old progress preserved while goal identifies pending blueprint restoration");
 }
 static void integration()throws Exception{
  Path dir=Files.createTempDirectory("core134-save-");SaveSlots disk=new SaveSlots(dir,ProgressCatalog.standard());disk.saveManual(SaveSlots.Slot.ONE,ready().snapshot());
  GameSession session=edt(()->new GameSession(dir));var view=new VerifyController99.View();AtomicBoolean cancel=new AtomicBoolean(true);AtomicInteger launches=new AtomicInteger();
  GameController controller=edt(()->new GameController(view,session,Map.of("core_blueprint",step->{
   launches.incrementAndGet();AtomicInteger solved=new AtomicInteger();var p=SchematicPuzzlePanel.core(solved::incrementAndGet,()->{});VerifyArchiveLock133.paint(p,1000,820);VerifySchematic110.move(p,9,0);p.verify();
   ok(session.state().has("CORE_BLUEPRINT_PIECES")&&!session.state().has("CORE_BLUEPRINT")&&solved.get()==0,"wrong confirmation never consumes material");
   if(cancel.get()){p.cancelSession();return PuzzleResult.CANCELLED;}
   VerifySchematic110.assemble(p);ok(session.state().has("CORE_BLUEPRINT_PIECES")&&!session.state().done("PZ027"),"complete layout still waits for confirmation");p.action.doClick(0);p.action.doClick(0);return PuzzleResult.from(solved.get()==1);
  }),()->CompletableFuture.completedFuture(null),()->{}));
  try{
   ok(waitFor(edt(()->controller.loadSlot(SaveSlots.Slot.ONE))),"loads v133-style archive checkpoint");waitFor(edt(session::saveAuto));var original=session.state().snapshot();
   edt(()->{controller.sceneClicked("PAST_BLUEPRINT");return null;});waitFor(edt(session::saveAuto));ok(original.equals(disk.load(SaveSlots.Slot.AUTO).state().snapshot()),"cancel preserves saved pieces");
   cancel.set(false);int refresh=view.refreshes;edt(()->{new ItemUseHandler(controller).use("CORE_BLUEPRINT_PIECES");return null;});waitFor(edt(session::summaries));
   ok(view.refreshes==refresh+1&&session.state().done("PZ027")&&!session.state().has("CORE_BLUEPRINT_PIECES")&&session.state().has("CORE_BLUEPRINT"),"item entry uses shared completion and one refresh");
   var loaded=disk.load(SaveSlots.Slot.AUTO).state();ok(loaded.snapshot().equals(session.state().snapshot())&&loaded.isItemUnread("CORE_BLUEPRINT"),"actual autosave retains replacement and unread reward");
   int calls=launches.get();edt(()->{controller.sceneClicked("PAST_BLUEPRINT");new ItemUseHandler(controller).use("CORE_BLUEPRINT_PIECES");new ItemUseHandler(controller).use("CORE_BLUEPRINT");return null;});ok(launches.get()==calls&&loaded.has("CORE_BLUEPRINT"),"stale item clicks and finished workbench cannot relaunch");
   loaded.markItemRead("CORE_BLUEPRINT");disk.saveManual(SaveSlots.Slot.TWO,loaded.snapshot());var manual=disk.load(SaveSlots.Slot.TWO).state();ok(!manual.isItemUnread("CORE_BLUEPRINT")&&!manual.has("CORE_BLUEPRINT_PIECES")&&manual.done("PZ027"),"manual load retains consumption and read state");
   manual.enterRoom("present_1");ok(manual.available("PZ023"),"next step remains open after reload");
  }finally{edt(()->{session.close();return null;});}
 }
 static void images()throws Exception{
  Path out=timeescape.testutil.ArtifactPaths.output("v134-preview");Files.createDirectories(out);var p=SchematicPuzzlePanel.core(()->{},()->{});VerifyArchiveLock133.paint(p,1000,820);
  for(int id:new int[]{0,3,6})for(int i=9;i<18;i++)if(p.model.pieceAt(i)==id){VerifySchematic110.move(p,i,id);break;}
  int from=-1;for(int i=9;i<18;i++)if(p.model.pieceAt(i)==2)from=i;VerifySchematic110.press(p,from);Point to=p.board.center(2);to.translate(12,10);VerifySchematic110.event(p,MouseEvent.MOUSE_DRAGGED,to);
  ImageIO.write(VerifyArchiveLock133.paint(p,1000,820),"png",out.resolve("01-drag-applied.png").toFile());p.cancelDrag();VerifySchematic110.assemble(p);
  ImageIO.write(VerifyArchiveLock133.paint(p,1000,820),"png",out.resolve("02-restored-applied.png").toFile());
  GameState s=ready();GameScenePanel scene=new GameScenePanel(id->{});scene.setEra(Era.PAST);scene.setProgressHints(s);scene.restorePowered(s.powered());MissionPanel missions=new MissionPanel();missions.refresh(s);InventoryPanel inv=new InventoryPanel(id->{});inv.refresh(s,false);GameHud hud=new GameHud(scene,missions,inv,()->{},()->{},()->{});hud.setLocation("과거","연구실");
  var screen=VerifyArchiveLock133.paint(hud,1440,960);Graphics2D g=screen.createGraphics();g.drawImage(VerifyArchiveLock133.paint(p,1000,820),220,70,null);g.dispose();ImageIO.write(screen,"png",out.resolve("00-fullscreen-applied.png").toFile());
  var reveal=GameScenePanel.class.getDeclaredField("revealContrast");reveal.setAccessible(true);reveal.setFloat(scene,1);ImageIO.write(VerifyArchiveLock133.paint(hud,1440,960),"png",out.resolve("03-object-shift.png").toFile());reveal.setFloat(scene,0);
  s.complete("PZ027");scene.setProgressHints(s);missions.refresh(s);inv.refresh(s,false);hud.openNotebook("inventory");ImageIO.write(VerifyArchiveLock133.paint(hud,1440,960),"png",out.resolve("04-blueprint-inventory.png").toFile());hud.removeNotify();
  var coreDrawing=CoreBlueprintDrawing.image();var currentDrawing=SchematicDrawing.create();
  ImageIO.write(coreDrawing,"png",out.resolve("05-core-drawing.png").toFile());ImageIO.write(currentDrawing,"png",out.resolve("06-current-drawing.png").toFile());
  var compare=new java.awt.image.BufferedImage(1240,670,java.awt.image.BufferedImage.TYPE_INT_RGB);Graphics2D cg=compare.createGraphics();LabTheme.quality(cg);cg.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);cg.setColor(LabTheme.BACK);cg.fillRect(0,0,1240,670);cg.setColor(LabTheme.TEXT);cg.setFont(GameFonts.title(23));cg.drawString("과거 에너지 코어 설계도",28,42);cg.drawString("현재 장치 설계도",652,42);cg.drawImage(coreDrawing,28,70,560,560,null);cg.drawImage(currentDrawing,652,70,560,560,null);cg.dispose();ImageIO.write(compare,"png",out.resolve("07-drawings-text-fixed.png").toFile());
 }
 public static void main(String[] args)throws Exception{
  ok(GraphicsEnvironment.isHeadless(),"no game windows");progression();edt(()->{GameFonts.installDefaults();panels();VerifyHighlight113.motion(ready());var completed=ready();completed.complete("PZ027");VerifyHighlight113.motion(completed);return null;});integration();edt(()->{images();return null;});System.out.println("PASS "+checks+" core drawing drag, swap, cancellation, atomic reward, autosave, manual load, old saves and screenshots. Game not launched.");
 }
}
