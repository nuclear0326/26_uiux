package timeescape.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import javax.swing.*;
import timeescape.core.*;
import timeescape.system.*;

/** Real mouse events on the production HUD, guarded action and disk persistence, no windows. */
public final class VerifyItemDrag153 {
 static int checks;
 static void ok(boolean value,String message){if(!value)throw new AssertionError(message);checks++;}
 static GameState ready(){GameState s=VerifyPrecisionBench135.ready();s.complete("PZ033");s.complete("PZ029");return s;}
 static <T>T edt(Callable<T> action)throws Exception{return VerifyController99.edt(action);}
 static BufferedImage render(JComponent p,int w,int h){return VerifyArchiveLock133.paint(p,w,h);}
 static final class Ui implements AutoCloseable {
  final VerifyInteractions97.Host host;
  final ItemUseHandler items;
  final GameScenePanel scene=new GameScenePanel(id->{});
  final MissionPanel mission=new MissionPanel();final InventoryPanel inventory;
  final GameHud hud;final GameViewUpdater views;
  final AtomicInteger clicks=new AtomicInteger();
  Ui(int w,int h)throws Exception{
   host=new VerifyInteractions97.Host();host.current=ready();items=new ItemUseHandler(host);
   inventory=new InventoryPanel(id->{clicks.incrementAndGet();items.use(id);});inventory.refresh(host.current,false);mission.refresh(host.current);
   scene.setEra(host.current.era());scene.setProgressHints(host.current);scene.restorePowered(host.current.powered());
   hud=new GameHud(scene,mission,inventory,()->{},()->{},()->{});views=new GameViewUpdater(scene,mission,hud,inventory);
   hud.setItemInstaller(()->{var action=items.prepareSpareInstall();return action==null?null:()->{boolean result=action.getAsBoolean();if(result)views.refresh(host.current,false);return result;};});
   hud.setLocation("과거","연구실");render(hud,w,h);hud.openNotebook("inventory");hud.notebook.finishTurn();render(hud,w,h);
  }
  JButton row(){return VerifyInventoryArchive147.button(inventory,"TUNED_SPARE");}
  Point inRow(JButton row,Point layerPoint){return SwingUtilities.convertPoint(hud.layers,layerPoint,row);}
  void event(JButton row,int id,Point p){row.dispatchEvent(new MouseEvent(row,id,System.currentTimeMillis(),id==MouseEvent.MOUSE_RELEASED?0:MouseEvent.BUTTON1_DOWN_MASK,p.x,p.y,1,false,id==MouseEvent.MOUSE_DRAGGED?MouseEvent.NOBUTTON:MouseEvent.BUTTON1));}
  JButton begin(){JButton row=row();event(row,MouseEvent.MOUSE_PRESSED,new Point(35,45));event(row,MouseEvent.MOUSE_DRAGGED,new Point(55,55));return row;}
  void drop(JButton row,Point layerPoint){Point p=inRow(row,layerPoint);event(row,MouseEvent.MOUSE_DRAGGED,p);event(row,MouseEvent.MOUSE_RELEASED,p);}
  Point target(){return new Point((int)hud.itemInstall.target.getCenterX(),(int)hud.itemInstall.target.getCenterY());}
  void esc(){hud.getActionMap().get("closeNotebook").actionPerformed(null);}
  public void close(){hud.removeNotify();host.close();}
 }
 static void handlers()throws Exception{
  try(var h=new VerifyInteractions97.Host()){
   h.current=ready();var items=new ItemUseHandler(h);var before=h.current.snapshot();var action=items.prepareSpareInstall();ok(action!=null&&h.current.snapshot().equals(before)&&h.saves==0,"preparing does not consume or save");
   h.current.enterRoom("present_1");ok(!action.getAsBoolean()&&h.current.has("TUNED_SPARE")&&h.saves==0,"drop checks current era again");ok(items.prepareSpareInstall()==null,"cannot start in wrong era");
   h.current=ready();action=items.prepareSpareInstall();h.current=ready();ok(!action.getAsBoolean()&&h.current.has("TUNED_SPARE"),"stale drag after load cannot affect replacement state");
   action=items.prepareSpareInstall();h.closing=true;ok(!action.getAsBoolean()&&h.saves==0,"closing blocks late drop");h.closing=false;
   action=items.prepareSpareInstall();h.travelling=true;ok(!action.getAsBoolean()&&h.saves==0,"transition blocks late drop");h.travelling=false;
   h.current=VerifyPrecisionBench135.ready();ok(h.current.has("SPARE")&&items.prepareSpareInstall()==null,"unadjusted spare not accepted");
   h.current=ready();var snap=h.current.snapshot();var completed=new java.util.HashSet<>(snap.completed());completed.remove("ACT_READ_ARCHIVE");h.current=GameState.restore(h.current.catalog(),new GameState.Snapshot(2,snap.roomId(),completed,snap.items(),snap.flags(),snap.unlockedRooms(),snap.unreadItems()));ok(items.prepareSpareInstall()==null,"missing journal prerequisite blocks installation");
   h.current=ready();action=items.prepareSpareInstall();ok(action.getAsBoolean()&&!action.getAsBoolean(),"drop commits only once");ok(h.saves==1&&h.refreshes==1&&!h.current.has("TUNED_SPARE")&&h.current.roomUnlocked("future_1"),"single refresh and autosave with consumption and future unlock");h.roundTrip();ok(h.current.isWatchRepaired()&&items.prepareSpareInstall()==null,"reload retains install and prevents repeat");
  }
 }
 static void inputs()throws Exception{
  for(int[] size:new int[][]{{1600,965},{1280,800},{1020,650}})try(Ui u=new Ui(size[0],size[1])){
   var snap=u.host.current.snapshot();JButton row=u.begin();ok(u.hud.itemInstall.active()&&!u.hud.noteButton.isEnabled(),"threshold opens overlay and blocks other actions");
   u.drop(row,new Point(10,10));ok(!u.hud.itemInstall.active()&&u.host.current.snapshot().equals(snap)&&u.host.saves==0&&u.clicks.get()==0,"outside drop cancels without consumption, click or save");
   row=u.begin();u.esc();u.drop(row,u.target());ok(u.host.current.snapshot().equals(snap)&&u.hud.notebook.isVisible()&&u.host.saves==0,"Esc cancels without closing notebook or late commit");
   row=u.begin();u.hud.itemInstall.setSize(u.hud.itemInstall.getWidth()-1,u.hud.itemInstall.getHeight());u.drop(row,new Point(400,400));ok(u.host.current.snapshot().equals(snap)&&!u.hud.itemInstall.active(),"resize cancels pending drop");render(u.hud,size[0],size[1]);
   row=u.begin();u.views.refresh(u.host.current,false);u.event(row,MouseEvent.MOUSE_DRAGGED,new Point(-20,30));u.event(row,MouseEvent.MOUSE_RELEASED,new Point(-20,30));ok(u.host.current.snapshot().equals(snap)&&!u.hud.itemInstall.active(),"refresh removes drag and detached source events are safe");
   render(u.hud,size[0],size[1]);row=u.begin();u.drop(row,u.target());ok(u.host.current.isWatchRepaired()&&!u.host.current.has("TUNED_SPARE")&&u.host.saves==1&&u.host.refreshes==1&&u.clicks.get()==0,"real drag commits once without ordinary click");ok(u.hud.noteButton.isEnabled()&&!u.hud.itemInstall.active(),"interaction restored after drop");
  }
  try(Ui u=new Ui(1280,800)){
   JButton row=u.row();u.event(row,MouseEvent.MOUSE_PRESSED,new Point(35,45));u.event(row,MouseEvent.MOUSE_RELEASED,new Point(35,45));ok(u.clicks.get()==1&&u.host.selected&&!u.hud.itemInstall.active(),"ordinary click still selects");
   row=u.begin();u.hud.closeNotebook();u.drop(row,new Point(400,400));ok(u.host.current.has("TUNED_SPARE")&&!u.host.current.isWatchRepaired(),"closing notebook cancels drag");
  }
 }
 static void controller()throws Exception{
  try(var f=new VerifyController99.Fixture()){
   var disk=new SaveSlots(f.dir,ProgressCatalog.standard());disk.saveManual(SaveSlots.Slot.ONE,ready().snapshot());
   VerifyController99.waitFor(edt(()->f.c.loadSlot(SaveSlots.Slot.ONE)));int refresh=f.view.refreshes;
   var action=edt(f.c::prepareSpareInstall);ok(edt(action::getAsBoolean),"real controller uses guarded drop action");
   VerifyController99.waitFor(edt(f.session::summaries));GameState saved=disk.load(SaveSlots.Slot.AUTO).state();
   ok(saved.isWatchRepaired()&&!saved.has("TUNED_SPARE")&&saved.roomUnlocked("future_1"),"real autosave has consumed item and unlock");ok(f.view.refreshes==refresh+1&&f.view.stories.equals(java.util.List.of("repair.stabilized")),"one view refresh and existing story retained");
   disk.saveManual(SaveSlots.Slot.TWO,saved.snapshot());VerifyController99.waitFor(edt(()->f.c.loadSlot(SaveSlots.Slot.TWO)));ok(edt(f.c::prepareSpareInstall)==null&&f.view.stories.size()==1,"manual reload does not repeat install or story");
   ok(edt(()->f.session.state().snapshot()).equals(saved.snapshot()),"manual reload preserves all saved state");
  }
 }
 static void images()throws Exception{
  Path out=timeescape.testutil.ArtifactPaths.output("v153-preview");Files.createDirectories(out);
  try(Ui u=new Ui(1600,965)){
   ImageIO.write(render(u.hud,1600,965),"png",out.resolve("01-before-applied.png").toFile());JButton row=u.begin();Point target=u.target();Point pos=new Point(target.x+90,target.y);
   u.event(row,MouseEvent.MOUSE_DRAGGED,u.inRow(row,pos));ImageIO.write(render(u.hud,1600,965),"png",out.resolve("02-drag-applied.png").toFile());
   u.drop(row,target);ImageIO.write(render(u.hud,1600,965),"png",out.resolve("03-installed-applied.png").toFile());
  }
 }
 public static void main(String[] args)throws Exception{
  ok(GraphicsEnvironment.isHeadless(),"no game or window execution");handlers();edt(()->{GameFonts.installDefaults();inputs();images();return null;});controller();System.out.println("PASS "+checks+" drag input, cancellation, stale sessions, legacy click, condition checks, completion and actual save/load assertions; game not launched.");
 }
}
