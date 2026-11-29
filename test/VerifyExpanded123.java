package timeescape.ui;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.*;
import javax.imageio.ImageIO;
import timeescape.core.*;
import timeescape.model.Era;
import timeescape.puzzle.*;
import timeescape.system.*;
import timeescape.scene.*;

public final class VerifyExpanded123 {
 static int checks;
 static void ok(boolean b,String m){if(!b)throw new AssertionError(m);checks++;}
 static JButton button(Container c,String name){for(Component x:c.getComponents()){if(x instanceof JButton b&&(name.equals(b.getName())||name.equals(b.getText())))return b;if(x instanceof Container cc){JButton b=button(cc,name);if(b!=null)return b;}}return null;}
 static Object get(Object o,String field)throws Exception{var f=o.getClass().getDeclaredField(field);f.setAccessible(true);return f.get(o);}
 static void roundtrip(GameState s)throws Exception{var store=new SaveStore(Files.createTempDirectory("expanded123-"),s.catalog());store.save(s.snapshot());ok(store.load().orElseThrow().state().snapshot().equals(s.snapshot()),"disk roundtrip includes items, read state, flags and completed IDs");}
 static GameState past(){GameState s=VerifyDevice114.ready();s.moveToPast();return s;}
 static void flow()throws Exception{
  for(boolean bookFirst:new boolean[]{true,false}){
   try(var h=new VerifyInteractions97.Host()){
    h.current=past();var scene=new SceneInteractionHandler(h);var items=new ItemUseHandler(h);
    scene.interact("PAST_MEMO");scene.interact(bookFirst?"PAST_BOOKSHELF":"PAST_SPARE");ok(!h.current.available("ACT_REPAIR"),"one past branch never opens repair");
    scene.interact(bookFirst?"PAST_SPARE":"PAST_BOOKSHELF");ok(!h.current.available("ACT_REPAIR"),"journal must be read");
    int saves=h.saves;items.use("ARCHIVE_LOG");ok(h.saves==saves+1&&!h.current.available("ACT_REPAIR"),"read journal saves once but cannot bypass current revisit");items.use("ARCHIVE_LOG");ok(h.saves==saves+1,"reread no duplicate save");
    ok(InteractionHint.of(h.current,"PAST_BOOKSHELF")==InteractionHint.NONE&&InteractionHint.of(h.current,"PAST_MEMO")==InteractionHint.NONE,"completed bookshelf and clue stop glowing");
    var travel=new TimeTravelController(h.current);ok(!travel.canTravelTo("future_1"),"future cannot bypass current revisit");
    scene.interact("PAST_ARCHIVE");scene.interact("PAST_BLUEPRINT");travel.travelTo("present_1");ok(InteractionHint.of(h.current,"PRESENT_CLOCK")==InteractionHint.READY,"clock ready on revisit");
    scene.interact("PRESENT_CLOCK");ok(h.current.has("CLOCK_RECORD")&&h.current.isItemUnread("CLOCK_RECORD"),"clock reward unread");scene.interact("WORKBENCH");ok(h.current.done("PZ008")&&!h.current.available("PZ002"),"blueprint before coordinates");scene.interact("PRESENT_PC");ok(h.current.done("PZ028")&&h.current.has("CALIBRATION_RECORD"),"PC diagnosis opens coordinates");scene.interact("WORKBENCH");travel.travelTo("past_1");scene.interact("PAST_SPARE");scene.interact("PAST_PRECISION");scene.interact("PAST_PRECISION");h.current.repairWatch();travel.travelTo("future_1");
    for(String id:new String[]{"PZ024","PZ030","PZ025","PZ031","PZ026"}){
     ok(h.current.nextObjectStep("FUTURE_CORE").orElseThrow().id().equals(id),"central object selects "+id);
     h.outcome=PuzzleResult.CANCELLED;var snapshot=h.current.snapshot();scene.interact("FUTURE_CORE");ok(snapshot.equals(h.current.snapshot()),"cancel does not complete "+id);
     h.outcome=PuzzleResult.SOLVED;saves=h.saves;scene.interact("FUTURE_CORE");ok(h.current.done(id)&&h.saves==saves+1,"one completion and save "+id);
     if(id.equals("PZ025"))ok(!h.current.has("CORE")&&!h.current.has("STABILIZER")&&h.current.has("CORE_ASSEMBLY")&&!new DeviceActions(h.current,false,()->{},()->{},null).isActionEnabled(),"assembly consumes components and cannot install early");
     if(!id.equals("PZ026"))ok(!h.current.available("ACT_INSTALL"),"partial puzzle never opens final install");
     h.roundTrip();travel=new TimeTravelController(h.current);
    }
    ok(!h.current.has("CORE_ASSEMBLY")&&h.current.available("ACT_INSTALL"),"socket consumes core and opens install");
    h.current.markItemRead("CLOCK_RECORD");roundtrip(h.current);
    h.current.installCorePart();h.current.escape();var before=h.current.snapshot();travel.travelTo("past_1");travel.travelTo("present_1");travel.travelTo("future_1");ok(before.equals(h.current.snapshot()),"round trip never repeats rewards or ending");
   }
  }
  GameState legacy=GameState.restore(ProgressCatalog.standard(),new GameState.Snapshot(2,"future_1",Set.of("PZ003"),Set.of("DEVICE","CORE"),Set.of(),Set.of("present_1","past_1","future_1"),Set.of("CORE")));
  ok(legacy.available("ACT_INSTALL")&&!legacy.done("PZ024"),"old core keeps earned ending without fake new completions");legacy.installCorePart();ok(!legacy.has("CORE")&&!legacy.isItemUnread("CORE"),"old core consumed exactly once");legacy.escape();roundtrip(legacy);
 }
 static void render(RepairPuzzlePanel p,String name)throws Exception{p.setSize(1000,820);VerifyDevice114.layout(p);BufferedImage im=new BufferedImage(1000,820,BufferedImage.TYPE_INT_RGB);Graphics2D g=im.createGraphics();p.printAll(g);g.dispose();Path dir=timeescape.testutil.ArtifactPaths.output("v123-preview");Files.createDirectories(dir);ImageIO.write(im,"png",dir.resolve(name+".png").toFile());}
 static void panels()throws Exception{
  GameFonts.installDefaults();
  int[] solved={0};BookshelfPuzzlePanel books=new BookshelfPuzzlePanel(()->solved[0]++,()->{});render(books,"01-bookshelf");int i=0;for(String id:BookshelfPuzzle.solution()){button(books,"book-"+id).doClick(0);button(books,"bookshelf-slot-"+(++i)).doClick(0);}button(books,"bookshelf-confirm").doClick(0);button(books,"bookshelf-confirm").doClick(0);ok(solved[0]==1,"bookshelf normal completion once");
  ClockFocusPanel clock=new ClockFocusPanel(()->solved[0]++,()->{});render(clock,"02-clock");VerifyClock125.drag(clock,ClockFocusPanel.Hand.HOUR,10);VerifyClock125.drag(clock,ClockFocusPanel.Hand.MINUTE,10);button(clock,"시각 확인").doClick(0);ok(solved[0]==2,"normal clock solve from journal");
  FuturePuzzlePanel ladder=new FuturePuzzlePanel("PZ024",()->solved[0]++,()->{});render(ladder,"03-ladder");VerifyLadder126.click(ladder,1,0);button(ladder,"future-action").doClick(0);ladder.advanceFall(100);ok(solved[0]==3,"ladder normal route reaches receiver");ladder.removeNotify();
  FuturePuzzlePanel assembly=new FuturePuzzlePanel("PZ025",()->solved[0]++,()->{});render(assembly,"04-assembly");VerifyAssembly127.solveByClicks(assembly);button(assembly,"future-action").doClick(0);ok(solved[0]==4,"assembly normal check");
  VerifyEnding128.panelChecks();

 }
 public static void main(String[] args)throws Exception{flow();SwingUtilities.invokeAndWait(()->{try{panels();}catch(Exception ex){throw new RuntimeException(ex);}});System.out.println("PASS "+checks+" expanded progression, real callbacks, disk saves, legacy saves, panel rules and cancellation checks");}
}
