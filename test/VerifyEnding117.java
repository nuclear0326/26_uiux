package timeescape.ui;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.lang.reflect.Proxy;
import java.nio.file.*;
import javax.swing.*;
import javax.imageio.ImageIO;
import timeescape.core.*;

public final class VerifyEnding117 {
 static int checks;
 static void ok(boolean b,String message){if(!b)throw new AssertionError(message);checks++;}
 static void close(EndingPanel p,int mode){switch(mode){case 0->p.confirm.doClick(0);case 1->p.confirm.getActionMap().get("activate").actionPerformed(null);default->p.cancelSession();}}
 public static void main(String[] args)throws Exception{
  ok(GraphicsEnvironment.isHeadless(),"no game windows");
  BufferedImage blank=new BufferedImage(900,650,BufferedImage.TYPE_INT_RGB);
  for(int mode=0;mode<3;mode++){
   final int selected=mode;
   try(var h=new VerifyInteractions97.Host()){
    h.current=VerifyDevice114.ready();h.current.moveToPast();timeescape.testutil.ExpandedProgress.coordinates(h.current);h.current.collectSparePart();timeescape.testutil.ExpandedProgress.archive(h.current);timeescape.testutil.ExpandedProgress.repair(h.current);h.current.moveToFuture();timeescape.testutil.ExpandedProgress.core(h.current);h.current.installCorePart();
    int[] closed={0};
    InteractionHost proxy=(InteractionHost)Proxy.newProxyInstance(InteractionHost.class.getClassLoader(),new Class<?>[]{InteractionHost.class},(object,method,params)->{
     if(method.getName().equals("showEnding")){
      h.showEnding();ok(h.current.isEscaped()&&h.saves==1&&h.refreshes==1,"completion and one save request before notice");
      var snapshot=h.current.snapshot();int eventCount=h.events.size();
      EndingPanel panel=new EndingPanel(blank,65,()->closed[0]++);close(panel,selected);panel.confirm.doClick(0);panel.cancelSession();
      ok(closed[0]==(selected==2?0:1),"confirm Enter and cancellation request at most one transition");
      ok(snapshot.equals(h.current.snapshot())&&h.events.size()==eventCount&&h.saves==1,"notice close cannot mutate progress or resave");return null;
     }
     return method.invoke(h,params);
    });
    SwingUtilities.invokeAndWait(()->{
     ItemUseHandler items=new ItemUseHandler(proxy);items.use("DEVICE");
     DeviceActions a=new DeviceActions(h.deviceState,h.deviceSelection,()->{},h.changed,h.intro);a.activate();a.activate();
    });
    ok(h.endings==1&&h.saves==1,"no repeated ending or save");h.roundTrip();ok(h.current.isEscaped(),"ending persisted after reload");
   }
  }
  Path out=timeescape.testutil.ArtifactPaths.output("v157-preview");Files.createDirectories(out);
  SwingUtilities.invokeAndWait(()->{try{
   GameFonts.installDefaults();GameState s=VerifyDevice114.ready();timeescape.testutil.ExpandedProgress.coordinates(s);s.moveToPast();s.collectSparePart();timeescape.testutil.ExpandedProgress.archive(s);timeescape.testutil.ExpandedProgress.repair(s);s.moveToFuture();timeescape.testutil.ExpandedProgress.core(s);s.installCorePart();s.escape();
   var snapshot=s.snapshot();
   for(int[] size:new int[][]{{1440,810},{960,540},{1920,1080},{1440,875},{900,650},{600,500}}){
    EndingPanel p=new EndingPanel(VerifyDevice114.room(s,size[0],size[1],false),65,()->{throw new AssertionError("render must not close");});p.setSize(size[0],size[1]);p.doLayout();
    ok(p.textFits()&&p.panel.contains(p.confirm.getBounds()),"text and controls fit");
    ok(p.getComponentCount()==1&&p.getActionMap().get("close")==null,"confirm only, no X or Escape close");
    ok(p.getAccessibleContext().getAccessibleName().equals("시간 좌표 제한 해제"),"approved ending title");
    ok(p.getAccessibleContext().getAccessibleDescription().contains("기록되지 않은 시간으로도 이동할 수 있다."),"approved final sentence");
    ok(p.confirm.getText().equals("확인")&&p.confirm.getToolTipText().contains("메인"),"confirm requests host menu transition");
    BufferedImage im=new BufferedImage(size[0],size[1],BufferedImage.TYPE_INT_RGB);Graphics2D g=im.createGraphics();p.printAll(g);g.dispose();ImageIO.write(im,"png",out.resolve("ending-"+size[0]+"x"+size[1]+".png").toFile());
   }
   ok(snapshot.equals(s.snapshot()),"preview does not mutate progress");
  }catch(Exception e){throw new RuntimeException(e);}});
  System.out.println("PASS "+checks+" ending acknowledgment, one completion/autosave before notice, reload and responsive layout checks; no game launched.");
 }
}
