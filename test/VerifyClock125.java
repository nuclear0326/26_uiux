package timeescape.ui;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import timeescape.core.*;
import timeescape.puzzle.*;
import timeescape.system.*;

/** Dispatches real mouse events without creating windows or touching user saves. */
public final class VerifyClock125 {
 static int checks;
 static void ok(boolean b,String message){if(!b)throw new AssertionError(message);checks++;}
 static void layout(Container c){c.doLayout();for(Component x:c.getComponents())if(x instanceof Container child)layout(child);}
 static void size(ClockFocusPanel p,int w,int h){p.setSize(w,h);layout(p);layout(p);}
 static Point point(ClockFocusPanel p,double tick,double fraction){var d=p.dial.geometry();double angle=tick*Math.PI/6;return new Point((int)Math.round(d.cx()+Math.sin(angle)*d.radius()*fraction),(int)Math.round(d.cy()-Math.cos(angle)*d.radius()*fraction));}
 static void mouse(ClockFocusPanel p,int type,Point q,int button){p.dial.dispatchEvent(new MouseEvent(p.dial,type,0,(type==MouseEvent.MOUSE_PRESSED||type==MouseEvent.MOUSE_DRAGGED)&&button==1?InputEvent.BUTTON1_DOWN_MASK:0,q.x,q.y,1,false,type==MouseEvent.MOUSE_DRAGGED?0:button));}
 static Point start(ClockFocusPanel p,ClockFocusPanel.Hand hand){return point(p,hand==ClockFocusPanel.Hand.HOUR?(p.model.hour()%12)+p.model.minute()/60.0:p.model.minute()/5.0,hand==ClockFocusPanel.Hand.HOUR?.32:.70);}
 static Point target(ClockFocusPanel p,ClockFocusPanel.Hand hand,double value){return point(p,hand==ClockFocusPanel.Hand.HOUR?value+p.model.minute()/60.0:value/5.0,.78);}
 static void drag(ClockFocusPanel p,ClockFocusPanel.Hand hand,double value){mouse(p,MouseEvent.MOUSE_PRESSED,start(p,hand),1);Point q=target(p,hand,value);mouse(p,MouseEvent.MOUSE_DRAGGED,q,1);mouse(p,MouseEvent.MOUSE_RELEASED,q,1);}
 static void image(ClockFocusPanel p,int w,int h,String name)throws Exception{
  size(p,w,h);VerifyLogin102.bounds(p);VerifyPuzzleLayout106.textBounds(p);
  BufferedImage im=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);Graphics2D g=im.createGraphics();p.printAll(g);g.dispose();
  Path out=timeescape.testutil.ArtifactPaths.output("v125-clock");Files.createDirectories(out);ImageIO.write(im,"png",out.resolve(name+".png").toFile());
 }
 static void panels()throws Exception{
  GameFonts.installDefaults();
  for(int[] size:new int[][]{{1000,820},{900,760}}){
   int[] done={0},closed={0};ClockFocusPanel p=new ClockFocusPanel(()->done[0]++,()->closed[0]++);image(p,size[0],size[1],"initial-"+size[0]);
   ok(p.model.hour()==12&&p.model.minute()==0,"unchanged initial time");
   ok(p.dial.pick(point(p,0,.32))==ClockFocusPanel.Hand.HOUR&&p.dial.pick(point(p,0,.70))==ClockFocusPanel.Hand.MINUTE,"overlap inner selects hour, outer selects minute");
   for(int hour=1;hour<=12;hour++){drag(p,ClockFocusPanel.Hand.HOUR,hour);ok(p.model.hour()==hour&&p.model.minute()==0,"all hour ticks "+hour);}
   for(int minute=0;minute<60;minute+=5){drag(p,ClockFocusPanel.Hand.MINUTE,minute);ok(p.model.minute()==minute&&p.model.hour()==12,"all minute ticks "+minute);}
   drag(p,ClockFocusPanel.Hand.MINUTE,59.3);ok(p.model.minute()==0,"59 minute boundary rounds to 00 without carrying hour");
   drag(p,ClockFocusPanel.Hand.MINUTE,7.1);ok(p.model.minute()==5,"round down nearest tick");drag(p,ClockFocusPanel.Hand.MINUTE,7.9);ok(p.model.minute()==10,"round up nearest tick");
   drag(p,ClockFocusPanel.Hand.HOUR,11.95);ok(p.model.hour()==12,"hour wraps to 12");
   int hour=p.model.hour(),minute=p.model.minute();
   mouse(p,MouseEvent.MOUSE_PRESSED,start(p,ClockFocusPanel.Hand.MINUTE),1);mouse(p,MouseEvent.MOUSE_DRAGGED,point(p,5,.8),1);
   ok(p.model.minute()==minute&&!p.action.isEnabled(),"drag preview not committed or confirmable");mouse(p,MouseEvent.MOUSE_RELEASED,new Point(-20,-20),1);ok(p.model.hour()==hour&&p.model.minute()==minute&&p.action.isEnabled(),"outside release restores time");
   mouse(p,MouseEvent.MOUSE_PRESSED,start(p,ClockFocusPanel.Hand.MINUTE),1);mouse(p,MouseEvent.MOUSE_DRAGGED,point(p,8,.8),1);for(var f:p.dial.getFocusListeners())f.focusLost(new FocusEvent(p.dial,FocusEvent.FOCUS_LOST));mouse(p,MouseEvent.MOUSE_RELEASED,point(p,8,.8),1);ok(p.model.minute()==minute,"focus loss cancels pending drag");
   mouse(p,MouseEvent.MOUSE_PRESSED,start(p,ClockFocusPanel.Hand.HOUR),1);mouse(p,MouseEvent.MOUSE_DRAGGED,point(p,7,.8),1);p.dial.getActionMap().get("clock-escape").actionPerformed(null);ok(p.model.hour()==hour&&closed[0]==0,"Esc cancels drag, keeps puzzle");
   mouse(p,MouseEvent.MOUSE_PRESSED,point(p,0,0),1);mouse(p,MouseEvent.MOUSE_DRAGGED,point(p,5,.8),1);mouse(p,MouseEvent.MOUSE_RELEASED,point(p,5,.8),1);ok(p.model.hour()==hour&&p.model.minute()==minute,"hub does not accidentally select");
   mouse(p,MouseEvent.MOUSE_PRESSED,start(p,ClockFocusPanel.Hand.HOUR),3);mouse(p,MouseEvent.MOUSE_RELEASED,point(p,5,.8),3);ok(p.model.hour()==hour,"right click ignored");
   mouse(p,MouseEvent.MOUSE_PRESSED,start(p,ClockFocusPanel.Hand.MINUTE),1);mouse(p,MouseEvent.MOUSE_DRAGGED,point(p,8,.8),1);for(var l:p.dial.getComponentListeners())l.componentResized(new ComponentEvent(p.dial,ComponentEvent.COMPONENT_RESIZED));mouse(p,MouseEvent.MOUSE_RELEASED,point(p,8,.8),1);ok(p.model.minute()==minute,"resize cancels pending drag");
   p.reset.doClick(0);drag(p,ClockFocusPanel.Hand.HOUR,8);drag(p,ClockFocusPanel.Hand.MINUTE,20);image(p,size[0],size[1],"adjusted-"+size[0]);p.action.doClick(0);ok(done[0]==0,"wrong time not completed");
   mouse(p,MouseEvent.MOUSE_PRESSED,start(p,ClockFocusPanel.Hand.HOUR),1);mouse(p,MouseEvent.MOUSE_DRAGGED,point(p,5,.8),1);p.reset.doClick(0);mouse(p,MouseEvent.MOUSE_RELEASED,point(p,5,.8),1);ok(p.model.hour()==12&&p.model.minute()==0,"reset rejects stale release");
   drag(p,ClockFocusPanel.Hand.HOUR,10);drag(p,ClockFocusPanel.Hand.MINUTE,10);ok(p.model.solved()&&done[0]==0,"aligned still waits for confirm");p.action.doClick(0);p.action.doClick(0);p.developerSkip();drag(p,ClockFocusPanel.Hand.HOUR,6);p.reset.doClick(0);ok(done[0]==1&&p.model.solved(),"one-shot completion and stale input ignored");
   ClockFocusPanel cancelled=new ClockFocusPanel(()->done[0]++,()->closed[0]++);size(cancelled,size[0],size[1]);mouse(cancelled,MouseEvent.MOUSE_PRESSED,start(cancelled,ClockFocusPanel.Hand.HOUR),1);mouse(cancelled,MouseEvent.MOUSE_DRAGGED,point(cancelled,5,.8),1);cancelled.cancelSession();mouse(cancelled,MouseEvent.MOUSE_RELEASED,point(cancelled,5,.8),1);cancelled.developerSkip();ok(cancelled.model.hour()==12&&done[0]==1,"cancelled session blocks drag and skip");
   ClockFocusPanel skip=new ClockFocusPanel(()->done[0]++,()->{});size(skip,size[0],size[1]);skip.developerSkip();skip.developerSkip();ok(done[0]==2&&skip.model.solved(),"developer skip unchanged once");
   ClockFocusPanel esc=new ClockFocusPanel(()->{},()->closed[0]++);esc.dial.getActionMap().get("clock-escape").actionPerformed(null);esc.dial.getActionMap().get("clock-escape").actionPerformed(null);ok(closed[0]==1,"Esc without drag closes once");
  }
 }
 static GameState ready(){GameState state=VerifyDevice114.ready();state.moveToPast();state.complete("ACT_READ_PAST_MEMO");state.complete("PZ022");state.complete("ACT_READ_ARCHIVE");state.complete("PZ032");state.complete("PZ027");new TimeTravelController(state).travelTo("present_1");return state;}
 public static void main(String[] args)throws Exception{
  ok(GraphicsEnvironment.isHeadless(),"no windows");GameState state=ready();var before=state.snapshot();SaveSlots disk=new SaveSlots(Files.createTempDirectory("clock125-save"),ProgressCatalog.standard());SaveQueue queue=new SaveQueue(disk);AtomicInteger saves=new AtomicInteger();AtomicReference<CompletableFuture<Void>> pending=new AtomicReference<>();
  SwingUtilities.invokeAndWait(()->{try{
   panels();
   PuzzleRunner cancelled=new PuzzleRunner(Map.of("clock_focus",step->{ClockFocusPanel p=new ClockFocusPanel(()->{throw new AssertionError("partial solved");},()->{});size(p,1000,820);drag(p,ClockFocusPanel.Hand.HOUR,10);p.cancelSession();return PuzzleResult.CANCELLED;}),()->state,()->true,step->{throw new AssertionError("cancel saved");});
   ok(cancelled.run("PZ023")==PuzzleRunner.Outcome.CANCELLED&&state.snapshot().equals(before)&&!disk.store(SaveSlots.Slot.AUTO).exists(),"partial cancellation gives no reward or save");
   GameState expected=GameState.restore(ProgressCatalog.standard(),before);expected.complete("PZ023");
   PuzzleRunner runner=new PuzzleRunner(Map.of("clock_focus",step->{int[] done={0};ClockFocusPanel p=new ClockFocusPanel(()->done[0]++,()->{});size(p,1000,820);drag(p,ClockFocusPanel.Hand.HOUR,10);drag(p,ClockFocusPanel.Hand.MINUTE,10);ok(p.model.solved()&&done[0]==0&&saves.get()==0&&state.snapshot().equals(before),"correct hands alone grant nothing");p.action.doClick(0);p.action.doClick(0);return PuzzleResult.from(done[0]==1);}),()->state,()->true,step->{saves.incrementAndGet();pending.set(queue.saveAuto(state.snapshot(),true));});
   ok(runner.run("PZ023")==PuzzleRunner.Outcome.COMPLETED&&state.snapshot().equals(expected.snapshot()),"identical original completion effects");ok(state.has("CLOCK_RECORD")&&state.isItemUnread("CLOCK_RECORD")&&state.has("ARCHIVE_LOG"),"clock record unread and journal preserved");runner.run("PZ023");ok(saves.get()==1,"one automatic save");
  }catch(Exception e){throw new RuntimeException(e);}});
  pending.get().get(5,TimeUnit.SECONDS);queue.close();GameState loaded=disk.load(SaveSlots.Slot.AUTO).state();ok(loaded.snapshot().equals(state.snapshot()),"save reload keeps all progress and items");ok(loaded.available("PZ008")&&!loaded.roomUnlocked("future_1"),"reload opens blueprint, future still needs coordinates and repair");timeescape.testutil.ExpandedProgress.future(loaded);ok(loaded.available("PZ024"),"future receiver opens after complete revisit route");
  System.out.println("PASS "+checks+" drag, tick, cancellation, layout, reward, save and reload checks");
 }
}
