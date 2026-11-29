package timeescape.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import timeescape.core.*;
import timeescape.system.*;

public final class VerifyInventoryArchive147 {
 static int checks;static Path out;static GameState beforeDiagnosis;
 static void ok(boolean value,String why){if(!value)throw new AssertionError(why);checks++;}
 static void stage(GameState s,String id){s.complete(id);}
 static GameState copy(GameState s){return GameState.restore(s.catalog(),s.snapshot());}
 static GameState route(){
  GameState s=GameState.newGame();s.takePrototype();s.usePrototype();stage(s,"PZ004");s.collect("USB");stage(s,"ACT_GET_CIPHER");
  ok(ArchivedResearch.items(s).isEmpty(),"unused USB and cipher remain active");stage(s,"PZ006");ok(ArchivedResearch.finished(s,"CIPHER_TABLE"),"cipher archived only after login");
  for(String id:java.util.List.of("PZ001","PZ007","PZ021"))stage(s,id);
  ok(!ArchivedResearch.finished(s,"USB")&&!ArchivedResearch.finished(s,"FAULT_REPORT"),"analysis alone cannot archive later diagnostic inputs");
  for(String id:java.util.List.of("CASE","CELL","MODULE"))s.collect(id);stage(s,"PZ010");ok(!s.has("CASE")&&!s.has("CELL")&&!s.has("MODULE"),"original module consumption");
  s.enterRoom("past_1");for(String id:java.util.List.of("ACT_READ_PAST_MEMO","PZ022","ACT_READ_ARCHIVE","PZ032","PZ027"))stage(s,id);
  ok(!s.has("CORE_BLUEPRINT_PIECES")&&s.has("CORE_BLUEPRINT"),"original blueprint replacement");
  s.enterRoom("present_1");stage(s,"PZ023");stage(s,"PZ008");beforeDiagnosis=copy(s);stage(s,"PZ028");
  ok(ArchivedResearch.finished(s,"USB")&&ArchivedResearch.finished(s,"FAULT_REPORT"),"diagnosis completes USB and report use");
  ok(!ArchivedResearch.finished(s,"CLOCK_RECORD")&&!ArchivedResearch.finished(s,"CORE_BLUEPRINT"),"future uses prevent early archival");
  stage(s,"PZ011");ok(!ArchivedResearch.finished(s,"CALIBRATION_RECORD"),"spare tuning still needs correction record");s.enterRoom("past_1");
  for(String id:java.util.List.of("PZ002","PZ033","PZ029"))stage(s,id);
  ok(!s.has("SPARE")&&s.has("TUNED_SPARE")&&ArchivedResearch.finished(s,"CALIBRATION_RECORD"),"tuning consumes spare but archives correction evidence");
  ok(!ArchivedResearch.finished(s,"ARCHIVE_LOG"),"journal still explains final spare installation");stage(s,"ACT_REPAIR");
  ok(!s.has("TUNED_SPARE")&&ArchivedResearch.finished(s,"ARCHIVE_LOG"),"installation consumes tuned spare and finishes journal use");s.enterRoom("future_1");
  stage(s,"PZ024");ok(ArchivedResearch.finished(s,"CLOCK_RECORD"),"clock record remains until ladder solved");stage(s,"PZ030");
  ok(s.has("STABILIZER")&&s.has("CORE")&&!ArchivedResearch.finished(s,"CORE_BLUEPRINT"),"extraction preserves stabilizer and keeps later blueprint reference active");
  stage(s,"PZ025");ok(!s.has("STABILIZER")&&!s.has("CORE")&&s.has("CORE_ASSEMBLY"),"assembly consumes original materials");stage(s,"PZ031");
  ok(ArchivedResearch.items(s).size()==7,"all seven documents complete after time links");
  ok(!ArchivedResearch.finished(s,"DEVICE")&&!ArchivedResearch.finished(s,"CORE_ASSEMBLY"),"device and unconsumed assembly never archived");
  GameState ending=copy(s);stage(ending,"PZ026");ok(!ending.has("CORE_ASSEMBLY")&&ArchivedResearch.items(ending).size()==7,"ending consumption unchanged and evidence retained");
  // Restored snapshots lacking a consumer stay conservative even if later progress exists.
  var snap=s.snapshot();var steps=new HashSet<>(snap.completed());steps.remove("PZ024");GameState missing=GameState.restore(s.catalog(),new GameState.Snapshot(2,snap.roomId(),steps,snap.items(),snap.flags(),snap.unlockedRooms(),snap.unreadItems()));
  ok(!ArchivedResearch.finished(missing,"CLOCK_RECORD"),"pending consumer is not hidden by final-story progress");return s;
 }
 static JButton button(Container root,String name){JButton b=VerifyExpanded123.button(root,name);if(b==null)throw new AssertionError("Missing "+name);return b;}
 static void hover(JComponent c){c.dispatchEvent(new MouseEvent(c,MouseEvent.MOUSE_ENTERED,0,0,5,5,0,false));}
 static BufferedImage render(JComponent c,int w,int h){return VerifyBookshelf145.render(c,w,h);}
 static void save(GameHud hud,String name)throws Exception{
  BufferedImage im=render(hud,hud.getWidth(),hud.getHeight());ImageIO.write(im,"png",out.resolve(name+"-full.png").toFile());
  Rectangle bounds=SwingUtilities.convertRectangle(hud.notebook.getParent(),hud.notebook.getBounds(),hud);ImageIO.write(im.getSubimage(bounds.x,bounds.y,bounds.width,bounds.height),"png",out.resolve(name+".png").toFile());
 }
 static void fit(Container c){for(Component child:c.getComponents()){
  if(child instanceof JTextArea t&&t.getWidth()>0)ok(t.getPreferredSize().height<=t.getHeight(),"document text not clipped");
  if(child instanceof Container nested)fit(nested);
 }}
 public static void main(String[] args)throws Exception{
  if(args.length==1){GameState loaded=new SaveSlots(Path.of(args[0]),ProgressCatalog.standard()).load(SaveSlots.Slot.AUTO).state();ok(ArchivedResearch.items(loaded).size()==7&&!loaded.isItemUnread("USB")&&loaded.isItemUnread("FAULT_REPORT"),"fresh process classification and independent unread marks");System.out.println("PASS child archive restore");return;}
  out=timeescape.testutil.ArtifactPaths.output("v147-preview");Files.createDirectories(out);GameState state=route();
  for(String id:state.snapshot().items())if(!Set.of("USB","FAULT_REPORT").contains(id))state.markItemRead(id);
  var original=state.snapshot();Path temp=Files.createTempDirectory("archive147-");SaveSlots disk=new SaveSlots(temp,ProgressCatalog.standard());
  for(var slot:SaveSlots.Slot.values()){disk.store(slot).save(original);ok(disk.load(slot).state().snapshot().equals(original),"all slots preserve existing schema "+slot);}
  SaveQueue queue=new SaveQueue(disk);AtomicReference<CompletableFuture<Void>> saved=new AtomicReference<>();AtomicInteger reads=new AtomicInteger();
  SwingUtilities.invokeAndWait(()->{try{
   GameFonts.installDefaults();int[] actions={0},notices={0};InventoryPanel inv=new InventoryPanel(id->actions[0]++);inv.refresh(state,false);inv.setReadListener(()->{reads.incrementAndGet();saved.set(queue.saveAuto(state.snapshot(),false));});inv.setAcquisitionListener((id,name)->notices[0]++,()->{});
   GameScenePanel scene=new GameScenePanel(id->{});scene.setEra(state.era());MissionPanel mission=new MissionPanel();mission.refresh(state);GameHud hud=new GameHud(scene,mission,inv,()->{},()->{},()->{});hud.setLocation("미래","연구실");hud.setSize(1440,900);render(hud,1440,900);hud.openNotebook("inventory");hud.notebook.finishTurn();save(hud,"01-collapsed");
   ok(!inv.archiveExpanded()&&inv.hasUnreadArchive()&&inv.archivedIds().size()==7,"default collapsed and aggregate red dot");
   hover(button(inv,"inventory-archive-toggle"));button(inv,"inventory-archive-toggle").doClick(0);ok(state.snapshot().equals(original)&&reads.get()==0,"opening header never reads or saves all materials");save(hud,"02-expanded-unread");button(inv,"inventory-archive-toggle").doClick(0);ok(!inv.archiveExpanded()&&state.snapshot().equals(original),"collapse preserves every mark");button(inv,"inventory-archive-toggle").doClick(0);
   inv.setInteractionAllowed(()->false);hover(button(inv,"USB"));button(inv,"USB").doClick(0);ok(state.isItemUnread("USB")&&inv.readingDocument()==null,"blocked hover and click preserve data");inv.setInteractionAllowed(()->true);
   hover(button(inv,"USB"));ok(!state.isItemUnread("USB")&&state.isItemUnread("FAULT_REPORT")&&reads.get()==1&&inv.hasUnreadArchive(),"only hovered row acknowledged once");save(hud,"03-hovered-usb");
   for(String id:ArchivedResearch.IDS){button(inv,id).doClick(0);ok(id.equals(inv.readingDocument())&&actions[0]==0,"archive opens read-only reference without puzzle: "+id);render(hud,1440,900);if(id.equals("USB"))save(hud,"04-usb-reference");if(id.equals("CORE_BLUEPRINT"))save(hud,"05-blueprint-reference");button(inv,"archive-document-back").doClick(0);ok(inv.archiveExpanded(),"back returns to expanded archive");}
   ok(!inv.hasUnreadArchive(),"aggregate dot clears only after every unread document is read");var read=state.snapshot();inv.refresh(state,false);ok(state.snapshot().equals(read)&&notices[0]==0&&hud.itemNotice.pendingCount()==0,"refresh never regrants items or changes progress");
   for(int[] size:new int[][]{{1020,650},{1920,1080}}){render(hud,size[0],size[1]);save(hud,"06-expanded-"+size[0]);button(inv,"USB").doClick(0);render(hud,size[0],size[1]);fit(inv);button(inv,"archive-document-back").doClick(0);}
   GameState restored=GameState.restore(state.catalog(),original);inv.refresh(restored,false);ok(!inv.archiveExpanded()&&inv.hasUnreadArchive()&&restored.isItemUnread("USB"),"loading an older slot restores its own unread state and resets presentation");
   inv.refresh(beforeDiagnosis,false);button(inv,"USB").doClick(0);ok(actions[0]==1&&!inv.archivedIds().contains("USB"),"active USB retains original action before diagnosis");hud.removeNotify();
   GameState progressing=copy(beforeDiagnosis);InventoryPanel transition=new InventoryPanel(id->{});transition.refresh(progressing,false);java.util.List<String> gained=new ArrayList<>();transition.setAcquisitionListener((id,name)->gained.add(id),()->{});stage(progressing,"PZ028");transition.refresh(progressing,false);
   ok(gained.equals(java.util.List.of("CALIBRATION_RECORD")),"archive reclassification is not an acquisition notice");
  }catch(Exception e){throw new RuntimeException(e);}});
  if(saved.get()!=null)saved.get().get(10,TimeUnit.SECONDS);
  // Save a mixed read/unread archive and verify it outside this process as well.
  GameState mixed=GameState.restore(state.catalog(),original);mixed.markItemRead("USB");queue.saveAuto(mixed.snapshot(),false).get(10,TimeUnit.SECONDS);queue.saveManual(SaveSlots.Slot.TWO,mixed.snapshot()).get(10,TimeUnit.SECONDS);
  ok(!disk.load(SaveSlots.Slot.TWO).state().isItemUnread("USB")&&disk.load(SaveSlots.Slot.ONE).state().isItemUnread("USB"),"manual slots keep independent read states");queue.close();
  Process child=new ProcessBuilder(Path.of(System.getProperty("java.home"),"bin/java.exe").toString(),"-Djava.awt.headless=true","-cp",System.getProperty("java.class.path"),VerifyInventoryArchive147.class.getName(),temp.toString()).inheritIO().start();ok(child.waitFor()==0,"new process archive load");
  ok(state.snapshot().items().equals(original.items())&&state.snapshot().completed().equals(original.completed())&&state.snapshot().flags().equals(original.flags()),"archive interaction only changes acknowledged flags");
  System.out.println("PASS "+checks+" archive thresholds, consumers, retained items, read-only pages, hover persistence, all slots and process restart checks. No game windows.");
 }
}
