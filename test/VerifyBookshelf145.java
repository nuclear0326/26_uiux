package timeescape.ui;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import timeescape.core.*;
import timeescape.puzzle.BookshelfPuzzle;
import timeescape.scene.InteractionHint;
import timeescape.system.SaveStore;

public final class VerifyBookshelf145 {
 static int checks;static Path out;
 static void ok(boolean b,String m){if(!b)throw new AssertionError(m);checks++;}
 static BufferedImage render(JComponent c,int w,int h){c.setSize(w,h);VerifySettings92.layout(c);VerifySettings92.layout(c);BufferedImage im=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);Graphics2D g=im.createGraphics();LabTheme.quality(g);c.printAll(g);g.dispose();return im;}
 static void save(JComponent c,int w,int h,String name)throws Exception{ImageIO.write(render(c,w,h),"png",out.resolve(name+".png").toFile());}
 static void mouse(JButton b,int event,Point p){b.dispatchEvent(new MouseEvent(b,event,System.currentTimeMillis(),event==MouseEvent.MOUSE_DRAGGED?MouseEvent.BUTTON1_DOWN_MASK:0,p.x,p.y,1,false,event==MouseEvent.MOUSE_DRAGGED?MouseEvent.NOBUTTON:MouseEvent.BUTTON1));}
 static void drag(JButton from,Component to){Point p=SwingUtilities.convertPoint(to,to.getWidth()/2,to.getHeight()/2,from);mouse(from,MouseEvent.MOUSE_PRESSED,new Point(from.getWidth()/2,from.getHeight()/2));mouse(from,MouseEvent.MOUSE_DRAGGED,p);mouse(from,MouseEvent.MOUSE_RELEASED,p);}
 static void flow()throws Exception{
  try(var host=new VerifyInteractions97.Host()){
   host.current=VerifyExpanded123.past();var scene=new SceneInteractionHandler(host);int saves=host.saves;
   ok(!host.current.available("PZ022")&&InteractionHint.of(host.current,"PAST_BOOKSHELF")==InteractionHint.LATER,"shelf requires memo");
   scene.interact("PAST_BOOKSHELF");ok(!host.current.done("PZ022")&&!host.current.has("ARCHIVE_LOG"),"click cannot bypass clue");
   scene.interact("PAST_MEMO");ok(host.current.done("ACT_READ_PAST_MEMO")&&host.current.available("PZ022")&&host.saves==saves+1,"first memo read unlocks and saves once");
   scene.interact("PAST_MEMO");ok(host.saves==saves+1,"reread does not save again");host.roundTrip();ok(host.current.available("PZ022"),"loaded memo state unlocks shelf");
   scene.interact("PAST_BOOKSHELF");ok(host.current.has("ARCHIVE_LOG")&&!host.current.available("PZ032"),"shelf grants journal but reading is still required");
   var snap=host.current.snapshot();var done=new java.util.HashSet<>(snap.completed());done.remove("ACT_READ_PAST_MEMO");GameState legacy=GameState.restore(host.current.catalog(),new GameState.Snapshot(2,snap.roomId(),done,snap.items(),snap.flags(),snap.unlockedRooms(),snap.unreadItems()));
   ok(legacy.done("PZ022")&&legacy.has("ARCHIVE_LOG")&&legacy.available("ACT_READ_ARCHIVE"),"completed legacy shelf remains completed");
  }
 }
 public static void main(String[] args)throws Exception{out=timeescape.testutil.ArtifactPaths.output("v145-preview");Files.createDirectories(out);flow();
  SwingUtilities.invokeAndWait(()->{try{
   GameFonts.installDefaults();for(int[] size:new int[][]{{1000,820},{900,760}}){
    int[] solved={0};BookshelfPuzzlePanel p=new BookshelfPuzzlePanel(()->solved[0]++,()->{});save(p,size[0],size[1],"01-shelf-"+size[0]);
    JButton a=p.bookButtons.get(BookshelfPuzzle.SCHEMATIC),b=p.bookButtons.get(BookshelfPuzzle.OBSERVATION);
    drag(a,p.slotButtons[0]);drag(b,p.slotButtons[1]);ok(p.puzzle.at(0).equals(BookshelfPuzzle.SCHEMATIC)&&p.puzzle.at(1).equals(BookshelfPuzzle.OBSERVATION),"real mouse drag places two books");
    drag(p.slotButtons[0],p.slotButtons[1]);ok(p.puzzle.at(0).equals(BookshelfPuzzle.OBSERVATION)&&p.puzzle.at(1).equals(BookshelfPuzzle.SCHEMATIC),"occupied slot swaps without losing a volume");
    drag(p.slotButtons[1],p.books);ok(!p.puzzle.contains(BookshelfPuzzle.SCHEMATIC),"drag to tray removes volume");
    mouse(p.slotButtons[0],MouseEvent.MOUSE_PRESSED,new Point(20,20));mouse(p.slotButtons[0],MouseEvent.MOUSE_DRAGGED,new Point(-600,-500));mouse(p.slotButtons[0],MouseEvent.MOUSE_RELEASED,new Point(-600,-500));ok(p.puzzle.at(0).equals(BookshelfPuzzle.OBSERVATION),"outside drop cancels");
    p.memoButton.doClick(0);save(p,size[0],size[1],"02-reference-"+size[0]);VerifyLogEvidence109.fit(p.memo);ok(p.memo.isVisible()&&!p.reset.isEnabled(),"memo blocks puzzle input");p.developerSkip();ok(solved[0]==0,"cheat cannot complete behind memo");p.memo.close.doClick(0);ok(p.puzzle.at(0).equals(BookshelfPuzzle.OBSERVATION),"memo close keeps placement");
    drag(p.slotButtons[0],p.slotButtons[1]);drag(a,p.slotButtons[0]);drag(p.bookButtons.get(BookshelfPuzzle.TIME_EXPERIMENT),p.slotButtons[2]);drag(p.bookButtons.get(BookshelfPuzzle.INCIDENT_REPORT),p.slotButtons[3]);
    ok(p.puzzle.solved()&&solved[0]==0,"full correct placement waits for confirm");save(p,size[0],size[1],"03-arranged-"+size[0]);p.action.doClick(0);p.developerSkip();ok(solved[0]==1,"reward callback only once");
   }
   GameState state=VerifyExpanded123.past();GameScenePanel scene=new GameScenePanel(id->{});scene.setEra(state.era());scene.setProgressHints(state);MissionPanel m=new MissionPanel();m.refresh(state);InventoryPanel inv=new InventoryPanel(id->{});inv.refresh(state,false);GameHud hud=new GameHud(scene,m,inv,()->{},()->{},()->{});hud.setLocation("과거","연구실");render(hud,1440,900);hud.openResearchMemo();save(hud,1440,900,"04-room-memo");ok(!hud.noteButton.isEnabled(),"room memo blocks controls");hud.getActionMap().get("closeNotebook").actionPerformed(null);ok(!hud.researchMemo.isVisible()&&hud.noteButton.isEnabled(),"Escape restores room input");hud.removeNotify();
   System.out.println("PASS "+checks+" memo prerequisite/save/legacy and real drag/swap/cancel/reference/lifecycle checks; no windows.");
  }catch(Exception e){throw new RuntimeException(e);}});
 }
}
