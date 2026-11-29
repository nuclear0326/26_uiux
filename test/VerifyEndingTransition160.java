package timeescape.ui;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.concurrent.atomic.*;
import javax.swing.SwingUtilities;

/** Real panels and injected clocks only. No frame, dialog, game main or audio output. */
public final class VerifyEndingTransition160 {
 static int checks;static void ok(boolean b,String m){if(!b)throw new AssertionError(m);checks++;}
 static BufferedImage paint(javax.swing.JComponent p,int w,int h){p.setSize(w,h);p.doLayout();BufferedImage im=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);var g=im.createGraphics();g.setColor(Color.MAGENTA);g.fillRect(0,0,w,h);p.printAll(g);g.dispose();return im;}
 static void step(EndingSequencePanel p,AtomicLong clock,double seconds){clock.addAndGet(Math.round(seconds*1e9));p.advance();}
 static boolean same(BufferedImage a,BufferedImage b,int y0,int y1){for(int y=y0;y<y1;y++)for(int x=0;x<a.getWidth();x++)if(a.getRGB(x,y)!=b.getRGB(x,y))return false;return true;}
 static void test(){
  GameFonts.installDefaults();
  for(int[] size:new int[][]{{1280,720},{1500,880},{1920,1080},{1700,720}}){
   AtomicLong time=new AtomicLong();EndingEchoPanel echo=new EndingEchoPanel(()->{},time::get);echo.setSize(size[0],size[1]);echo.ready(EndingEchoPanel.loadImages());echo.skip();time.set(1_400_000_000L);echo.advance();
   BufferedImage frozen=echo.backgroundSnapshot();AtomicInteger menus=new AtomicInteger(),finishes=new AtomicInteger();
   EndingSequencePanel sequence=new EndingSequencePanel(frozen,List.of("완료 대사"),menus::incrementAndGet,finishes::incrementAndGet,time::get);sequence.setSize(size[0],size[1]);sequence.doLayout();sequence.start();
   try{
    var dialog=paint(sequence,size[0],size[1]);ok(same(frozen,dialog,0,size[1]/2),"exact same background pixels through dialogue; no header recrop");
    sequence.dialogue.revealAll();sequence.dialogue.advance();ok(sequence.phase()==EndingSequencePanel.Phase.REVEAL,"dialogue proceeds into reveal");
    var initial=paint(sequence,size[0],size[1]);ok(same(frozen,initial,0,size[1]),"zero-opacity ending starts at identical background");
    sequence.ending.confirm.doClick(0);ok(menus.get()==0&&sequence.phase()==EndingSequencePanel.Phase.REVEAL,"early click blocked");
    step(sequence,time,.5);ok(Math.abs(sequence.endingOpacity()-.5)<1e-9,"halfway ending fade");step(sequence,time,.5);
    ok(sequence.phase()==EndingSequencePanel.Phase.READY&&sequence.ending.confirm.isEnabled(),"confirm available after reveal");
    ok(sequence.ending.getComponentCount()==1&&sequence.ending.getActionMap().get("close")==null,"X and Escape action removed");
    sequence.handleKey(new KeyEvent(sequence,KeyEvent.KEY_RELEASED,0,0,KeyEvent.VK_ESCAPE,KeyEvent.CHAR_UNDEFINED));ok(sequence.phase()==EndingSequencePanel.Phase.READY,"Escape cannot bypass confirm transition");
    sequence.ending.confirm.doClick(0);sequence.ending.confirm.doClick(0);step(sequence,time,.35);ok(Math.abs(sequence.blackOpacity()-.5)<1e-9&&menus.get()==0,"fade to black before navigation");
    step(sequence,time,.35);ok(sequence.phase()==EndingSequencePanel.Phase.BLACK&&sequence.blackOpacity()==1&&menus.get()==0,"full black before menu swap");
    var black=paint(sequence,size[0],size[1]);ok(black.getRGB(size[0]/2,size[1]/2)==Color.BLACK.getRGB(),"opaque black frame");
    step(sequence,time,.15);ok(sequence.phase()==EndingSequencePanel.Phase.MENU&&menus.get()==1&&sequence.blackOpacity()==1,"menu switched while covered");
    step(sequence,time,.45);ok(Math.abs(sequence.blackOpacity()-.5)<1e-9&&finishes.get()==0,"menu revealed gradually");
    step(sequence,time,.45);step(sequence,time,3);ok(finishes.get()==1&&menus.get()==1,"single menu return and cleanup");
   }finally{sequence.cancel();echo.cancel();}
  }
  AtomicLong time=new AtomicLong();AtomicInteger events=new AtomicInteger();BufferedImage bg=new BufferedImage(100,100,BufferedImage.TYPE_INT_RGB);
  EndingSequencePanel noStory=new EndingSequencePanel(bg,List.of(),events::incrementAndGet,events::incrementAndGet,time::get);noStory.start();ok(noStory.phase()==EndingSequencePanel.Phase.REVEAL,"no-story ending uses same fade");noStory.cancel();step(noStory,time,10);ok(events.get()==0,"cancel stops callbacks");
  EndingSequencePanel late=new EndingSequencePanel(bg,List.of(),events::incrementAndGet,events::incrementAndGet,time::get);late.cancel();late.start();step(late,time,10);ok(events.get()==0&&late.phase()==EndingSequencePanel.Phase.CANCELLED,"cancel before start stays cancelled");
 }
 public static void main(String[] args)throws Exception{ok(GraphicsEnvironment.isHeadless(),"headless required");SwingUtilities.invokeAndWait(VerifyEndingTransition160::test);VerifyAVIntegration158.finalCore();System.out.println("PASS "+checks+" stable-background, fades, confirm-only, menu-once and cancellation checks plus completion/save/reload regression");}
}
