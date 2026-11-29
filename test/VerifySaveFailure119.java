package timeescape.ui;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.lang.reflect.Proxy;
import java.nio.file.*;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.*;
import javax.imageio.ImageIO;
import timeescape.core.*;
import timeescape.system.*;

public final class VerifySaveFailure119 {
 static int checks;
 static void ok(boolean b,String m){if(!b)throw new AssertionError(m);checks++;}
 static <T>T edt(Callable<T> c)throws Exception{return VerifyController99.edt(c);}
 static void close(SaveFailurePanel p,int mode){switch(mode){case 0->p.confirm.doClick(0);case 1->p.dismiss.doClick(0);case 2->p.getActionMap().get("close").actionPerformed(null);default->p.confirm.getActionMap().get("activate").actionPerformed(null);}}
 public static void main(String[] args)throws Exception{
  ok(GraphicsEnvironment.isHeadless(),"headless only");BufferedImage blank=new BufferedImage(900,650,BufferedImage.TYPE_INT_RGB);
  for(int mode=0;mode<4;mode++){
   final int chosen=mode;Path dir=Files.createTempDirectory("save119-").resolve("blocked");GameSession session=edt(()->new GameSession(dir));Files.writeString(dir,"temporary failure fixture");
   var view=new VerifyController99.View();AtomicInteger shown=new AtomicInteger(),closed=new AtomicInteger(),shutdown=new AtomicInteger();
   GameView proxy=(GameView)Proxy.newProxyInstance(GameView.class.getClassLoader(),new Class<?>[]{GameView.class},(object,method,params)->{
    if(method.getName().equals("showSaveFailure")){
     ok(SwingUtilities.isEventDispatchThread(),"notice delivered on EDT");ok(view.enabled&&!view.disposed,"game active before notice");var before=session.state().snapshot();
     SaveFailurePanel p=new SaveFailurePanel(blank,65,closed::incrementAndGet,(Path)params[0]);ok(p.pathText.getText().equals(session.autoSaveFile().toString()),"actual failing path displayed");
     close(p,chosen);p.confirm.doClick(0);p.dismiss.doClick(0);p.cancelSession();ok(session.state().snapshot().equals(before)&&!view.disposed,"close does not mutate or exit");shown.incrementAndGet();return null;
    }return method.invoke(view,params);
   });
   GameController controller=edt(()->new GameController(proxy,session,Map.of(),()->CompletableFuture.completedFuture(null),shutdown::incrementAndGet));
   try{
    edt(()->{session.startNew();session.state().takePrototype();if(chosen%2==0)controller.save();else controller.requestClose();return null;});
    VerifyExit116.waitUntil(()->shown.get()==1);ok(closed.get()==1&&!controller.isClosing()&&shutdown.get()==0,"failure restores play and closes once");
    // Only remove the exact file created by this test, then prove that saving can recover.
    Files.delete(dir);edt(()->{session.state().usePrototype();controller.save();return null;});
    VerifyExit116.waitUntil(()->Files.exists(session.autoSaveFile()));
    session.saveAuto().get(5,TimeUnit.SECONDS);ok(shown.get()==1&&!view.disposed&&shutdown.get()==0,"continued progress saves without extra error or shutdown");
    ok(new SaveSlots(dir,ProgressCatalog.standard()).load(SaveSlots.Slot.AUTO).state().snapshot().equals(session.state().snapshot()),"continued state survives reload");
   }finally{edt(()->{session.close();return null;});}
  }
  Path out=timeescape.testutil.ArtifactPaths.output("v119-preview");Files.createDirectories(out);
  edt(()->{GameFonts.installDefaults();GameState state=VerifyAccident94.ready();
   Path actualExample=Path.of(System.getenv("LOCALAPPDATA"),"TimeEscape","save","v119.0","progress.save");
   for(int[] size:new int[][]{{1440,875},{900,650},{600,500}}){
    SaveFailurePanel p=new SaveFailurePanel(VerifyDevice114.room(state,size[0],size[1],false),65,()->{throw new AssertionError();},actualExample);
    BufferedImage im=VerifyAccident94.paint(p,size[0],size[1]);ok(p.textFits()&&p.panel.contains(p.confirm.getBounds())&&p.panel.contains(p.dismiss.getBounds())&&p.panel.contains(p.pathScroll.getBounds()),"layout fits");
    ImageIO.write(im,"png",out.resolve("save-failure-"+size[0]+".png").toFile());
    String longName="경로폴더/".repeat(50)+"progress.save";p.pathText.setText(longName);VerifyAccident94.paint(p,size[0],size[1]);
    ok(p.pathText.getText().equals(longName)&&p.pathScroll.getVerticalScrollBar().isVisible(),"long unicode paths retained and scrollable");
    p.pathText.setCaretPosition(p.pathText.getDocument().getLength());
   }
   int[] closes={0};var disposed=new SaveFailurePanel(blank,0,()->closes[0]++,Path.of("progress.save"));disposed.cancelSession();disposed.confirm.doClick(0);ok(closes[0]==0,"disposed panel ignores late input");return null;
  });
  System.out.println("PASS "+checks+" real save failure, exit failure, acknowledgment, continued play/save/reload and path layout checks; no game launched.");
 }
}
