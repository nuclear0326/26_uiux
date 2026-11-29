package timeescape.ui;

import java.awt.GraphicsEnvironment;
import java.util.concurrent.atomic.*;
import javax.swing.SwingUtilities;

/** Actual panel feedback lifecycle; callback capture only, no audio hardware. */
public final class VerifyEndingSound159 {
 static int checks;static void ok(boolean b,String s){if(!b)throw new AssertionError(s);checks++;}
 static final class Feedback implements EndingEchoPanel.Sound {
  int starts,updates,completed,closes,pauses;double f,p;
  public void start(double f,double p){starts++;this.f=f;this.p=p;}
  public void update(double f,double p){updates++;this.f=f;this.p=p;}
  public void complete(){completed++;}public void close(){closes++;}public void pause(boolean b){pauses++;}
 }
 public static void main(String[] args)throws Exception{
  ok(GraphicsEnvironment.isHeadless(),"headless only");
  SwingUtilities.invokeAndWait(()->{
   AtomicLong time=new AtomicLong();AtomicInteger solved=new AtomicInteger();Feedback s=new Feedback();
   EndingEchoPanel panel=new EndingEchoPanel(solved::incrementAndGet,time::get,s);
   try{
    panel.ready(EndingEchoPanel.loadImages());panel.ready(EndingEchoPanel.loadImages());ok(s.starts==1,"prepared sound starts once");
    panel.model.setControl(0,.5);panel.advance();ok(s.f==panel.model.control(0)&&s.p==panel.model.control(1),"audio receives both coupled control values");
    panel.pauseInteraction();panel.resumeInteraction();ok(s.pauses==2,"focus lifecycle forwards pause and resume");
    panel.skip();panel.skip();panel.advance();ok(s.completed==1&&solved.get()==1,"completion and sound commit once");
    ok(s.f==.72&&s.p==.46,"freeze sends final stable controls before END1");
   }finally{panel.cancel();panel.cancel();ok(s.closes==1,"cleanup idempotent");}
   Feedback no=new Feedback();EndingEchoPanel cancelled=new EndingEchoPanel(()->{throw new AssertionError("cancelled puzzle");},time::get,no);
   cancelled.cancel();cancelled.ready(EndingEchoPanel.loadImages());cancelled.skip();ok(no.starts==0&&no.completed==0&&no.closes==1,"late resources and completion after cancel silent");
  });
  // Reuse the actual runner/session/disk ending test with zero mechanical sound expected.
  VerifyAVIntegration158.finalCore();
  System.out.println("PASS "+checks+" panel lifecycle checks plus actual completion, item consumption, autosave and reload");
 }
}
