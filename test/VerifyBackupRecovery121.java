package timeescape.ui;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.lang.reflect.Proxy;
import java.nio.file.*;
import java.util.Map;
import java.util.Arrays;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.*;
import javax.imageio.ImageIO;
import timeescape.core.*;
import timeescape.system.*;

public final class VerifyBackupRecovery121 {
 static int checks;
 static void ok(boolean b,String s){if(!b)throw new AssertionError(s);checks++;}
 static <T>T edt(Callable<T> c)throws Exception{return VerifyController99.edt(c);}
 static void close(BackupRecoveryPanel p,int mode){switch(mode){case 0->p.confirm.doClick(0);case 1->p.dismiss.doClick(0);case 2->p.getActionMap().get("close").actionPerformed(null);default->p.confirm.getActionMap().get("activate").actionPerformed(null);}}
 public static void main(String[] args)throws Exception{
  ok(GraphicsEnvironment.isHeadless(),"headless only");BufferedImage blank=new BufferedImage(900,650,BufferedImage.TYPE_INT_RGB);
  for(var slot:SaveSlots.Slot.values()){
   Path dir=Files.createTempDirectory("backup121-");SaveSlots disk=new SaveSlots(dir,ProgressCatalog.standard());SaveStore store=disk.store(slot);
   GameState original=VerifyAccident94.ready();var expected=original.snapshot();store.save(expected);original.complete("PZ021");store.save(original.snapshot());
   Path primary=store.file(),backup=primary.resolveSibling(primary.getFileName()+".bak");byte[] recovery=Files.readAllBytes(backup);
   // Only damage files created in this test's isolated temporary directory.
   if(slot==SaveSlots.Slot.TWO)Files.delete(primary);else Files.writeString(primary,"invalid primary fixture");
   GameSession session=edt(()->new GameSession(dir));var view=new VerifyController99.View();AtomicInteger notices=new AtomicInteger(),closes=new AtomicInteger();
   GameView proxy=(GameView)Proxy.newProxyInstance(GameView.class.getClassLoader(),new Class<?>[]{GameView.class},(object,method,params)->{
    if(method.getName().equals("showBackupRecovered")){
     ok(SwingUtilities.isEventDispatchThread(),"notice on EDT");ok(view.screen.equals("game")&&view.refreshes==1&&view.shown==session.state(),"recovery applied and refreshed before notice");
     ok(session.state().snapshot().equals(expected),"older backup state loaded including items flags and rooms");var before=session.state().snapshot();int refresh=view.refreshes;
     BackupRecoveryPanel panel=new BackupRecoveryPanel(blank,65,closes::incrementAndGet);close(panel,slot.ordinal()%4);panel.confirm.doClick(0);panel.dismiss.doClick(0);panel.cancelSession();
     ok(session.state().snapshot().equals(before)&&view.refreshes==refresh&&!view.disposed,"acknowledgment never mutates reloads or exits");notices.incrementAndGet();return null;
    }return method.invoke(view,params);
   });
   GameController controller=edt(()->new GameController(proxy,session,Map.of()));
   try{
    ok(edt(()->controller.loadSlot(slot)).get(5,TimeUnit.SECONDS),"controller load succeeds from backup");
    session.saveAuto().get(5,TimeUnit.SECONDS);ok(notices.get()==1&&closes.get()==1,"recovery acknowledgment once");
    ok(Arrays.equals(recovery,Files.readAllBytes(backup)),"backup not damaged by closing or autosave");
    ok(disk.load(SaveSlots.Slot.AUTO).state().snapshot().equals(expected),"existing post-load autosave preserves recovered state");
    edt(()->{session.state().complete("PZ021");return null;});session.saveAuto().get(5,TimeUnit.SECONDS);
    ok(disk.load(SaveSlots.Slot.AUTO).state().has("FAULT_REPORT"),"can continue and save after acknowledgment");
   }finally{edt(()->{session.close();return null;});}
  }
  for(boolean broken:new boolean[]{false,true}){
   Path dir=Files.createTempDirectory("backup121-edge-");SaveStore store=new SaveSlots(dir,ProgressCatalog.standard()).store(SaveSlots.Slot.ONE);store.save(VerifyAccident94.ready().snapshot());
   if(broken){Files.writeString(store.file(),"broken");Files.writeString(store.file().resolveSibling("slot1.save.bak"),"also broken");}
   GameSession session=edt(()->new GameSession(dir));var view=new VerifyController99.View();GameController c=edt(()->new GameController(view,session,Map.of()));var before=session.state().snapshot();
   try{
    try{boolean loaded=edt(()->c.loadSlot(SaveSlots.Slot.ONE)).get(5,TimeUnit.SECONDS);ok(!broken&&loaded,"healthy load succeeds");}
    catch(ExecutionException e){ok(broken,"both invalid files propagate failure");ok(!session.started()&&before.equals(session.state().snapshot())&&view.refreshes==0,"failed recovery never applies state");}
    ok(view.backups==0,"no success notice on healthy load or failed recovery");session.saveAuto().get(5,TimeUnit.SECONDS);
   }finally{edt(()->{session.close();return null;});}
  }
  Path out=timeescape.testutil.ArtifactPaths.output("v121-preview");Files.createDirectories(out);
  edt(()->{GameFonts.installDefaults();GameState s=VerifyAccident94.ready();for(int[] size:new int[][]{{1440,875},{900,650},{600,500}}){
   BackupRecoveryPanel p=new BackupRecoveryPanel(VerifyDevice114.room(s,size[0],size[1],false),65,()->{throw new AssertionError();});
   var image=VerifyAccident94.paint(p,size[0],size[1]);ok(p.textFits()&&p.panel.contains(p.confirm.getBounds())&&p.panel.contains(p.dismiss.getBounds()),"layout fits");ImageIO.write(image,"png",out.resolve("recovery-"+size[0]+".png").toFile());
  }
  int[] calls={0};BackupRecoveryPanel p=new BackupRecoveryPanel(blank,0,()->calls[0]++);p.cancelSession();p.confirm.doClick(0);ok(calls[0]==0,"disposed notice ignores late input");return null;});
  System.out.println("PASS "+checks+" real backup recovery in five slots, missing/damaged primary, acknowledgment, continued save, negative cases and layout; no game launched.");
 }
}
