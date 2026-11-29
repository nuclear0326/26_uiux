package timeescape.ui;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.*;
import javax.imageio.ImageIO;
import timeescape.core.*;

public final class VerifyPreparation120 {
 static int checks;
 static void ok(boolean b,String s){if(!b)throw new AssertionError(s);checks++;}
 static <T>T edt(Callable<T> c)throws Exception{return VerifyController99.edt(c);}
 static Object field(Object o,String name)throws Exception{Field f=MainMenuPanel.class.getDeclaredField(name);f.setAccessible(true);return f.get(o instanceof Menu m?m.panel:o);}
 static void preparation(Menu p,CompletableFuture<Void> future)throws Exception{Object atmosphere=field(p,"atmosphere");Field f=MenuAtmosphere.class.getDeclaredField("preparation");f.setAccessible(true);f.set(atmosphere,future);}
 static void close(PreparationFailurePanel p,int mode){switch(mode){case 0->p.confirm.doClick(0);case 1->p.dismiss.doClick(0);case 2->p.getActionMap().get("close").actionPerformed(null);default->p.confirm.getActionMap().get("activate").actionPerformed(null);}}
 static class Menu {
  final MainMenuPanel panel;
  int notices,closes;final int mode;
  Menu(AtomicInteger starts,int mode){this.mode=mode;panel=new MainMenuPanel(new MainMenuPanel.MenuActions(){public void startGame(){starts.incrementAndGet();}public void continueGame(){}public void showSettings(){}public void exitGame(){throw new AssertionError("unexpected exit");}},this::showIntroPreparationFailure);}
  void startConfirmedNewGame(){panel.startConfirmedNewGame();}
  void showIntroPreparationFailure(){
   try{ok(SwingUtilities.isEventDispatchThread(),"intro notice on EDT");ok(!(Boolean)field(this,"preparingTransition")&&field(this,"pending")==null,"failure clears preparation without starting transition");
    notices++;PreparationFailurePanel p=new PreparationFailurePanel(new BufferedImage(900,650,BufferedImage.TYPE_INT_RGB),0,()->closes++,PreparationFailurePanel.Kind.INTRO);close(p,mode);p.confirm.doClick(0);p.dismiss.doClick(0);p.cancelSession();
   }catch(Exception e){throw new RuntimeException(e);}
  }
 }
 public static void main(String[] args)throws Exception{
  ok(GraphicsEnvironment.isHeadless(),"no game windows or audio");
  for(int mode=0;mode<4;mode++){
   final int chosen=mode;AtomicInteger starts=new AtomicInteger();Menu menu=edt(()->new Menu(starts,chosen));
   edt(()->{preparation(menu,CompletableFuture.failedFuture(new IllegalStateException("intro failure")));menu.startConfirmedNewGame();return null;});
   ok(menu.notices==1&&menu.closes==1&&starts.get()==0,"immediate failure only closes notice");
   CompletableFuture<Void> pending=new CompletableFuture<>();edt(()->{preparation(menu,pending);menu.startConfirmedNewGame();menu.startConfirmedNewGame();return null;});
   ok(menu.notices==1,"duplicate start waits for pending preparation");pending.completeExceptionally(new IllegalStateException("async failure"));VerifyExit116.waitUntil(()->menu.notices==2);
   ok(menu.closes==2&&starts.get()==0,"async failure also leaves menu usable");
   edt(()->{preparation(menu,CompletableFuture.completedFuture(null));menu.startConfirmedNewGame();ok(field(menu,"pending")!=null,"explicit retry retains original success path");Method advance=MainMenuPanel.class.getDeclaredMethod("advance",double.class);advance.setAccessible(true);advance.invoke(menu.panel,MenuStartTimeline.END_AT+1);return null;});
   ok(starts.get()==1,"successful retry calls action once after transition");
   Path dir=Files.createTempDirectory("preparation120-");GameSession session=edt(()->new GameSession(dir));var view=new VerifyController99.View();AtomicInteger notices=new AtomicInteger(),closes=new AtomicInteger();
   GameView proxy=(GameView)Proxy.newProxyInstance(GameView.class.getClassLoader(),new Class<?>[]{GameView.class},(object,method,params)->{
    if(method.getName().equals("showPreparationFailure")){
     var snapshot=session.state().snapshot();notices.incrementAndGet();PreparationFailurePanel p=new PreparationFailurePanel(new BufferedImage(900,650,BufferedImage.TYPE_INT_RGB),0,closes::incrementAndGet,PreparationFailurePanel.Kind.RESOURCES);
     close(p,chosen);p.confirm.doClick(0);p.dismiss.doClick(0);p.cancelSession();ok(snapshot.equals(session.state().snapshot()),"resource notice preserves progress");return null;
    }return method.invoke(view,params);
   });
   GameController controller=edt(()->new GameController(proxy,session,Map.of()));
   try{
    edt(()->{view.ready=CompletableFuture.failedFuture(new IllegalStateException("resources"));controller.startGame();return null;});
    ok(notices.get()==1&&closes.get()==1&&!session.started()&&!view.disposed&&!Files.exists(session.autoSaveFile()),"resource failure never starts, saves or exits game");
    edt(()->{view.ready=CompletableFuture.completedFuture(true);controller.startGame();return null;});session.saveAuto().get(5,TimeUnit.SECONDS);
    ok(session.started()&&view.screen.equals("game")&&view.tutorials==1,"resource retry retains original start flow");
   }finally{edt(()->{session.close();return null;});}
  }
  Path out=timeescape.testutil.ArtifactPaths.output("v120-preview");Files.createDirectories(out);
  edt(()->{GameFonts.installDefaults();for(var kind:PreparationFailurePanel.Kind.values())for(int[] size:new int[][]{{1440,810},{900,650},{600,500}}){
   MainMenuPanel menu=VerifyExit116.menu();menu.setSize(size[0],size[1]);PreparationFailurePanel p=new PreparationFailurePanel(ExitConfirmDialog.captureVisible(menu),0,()->{throw new AssertionError();},kind);
   var image=VerifyAccident94.paint(p,size[0],size[1]);ok(p.textFits()&&p.panel.contains(p.confirm.getBounds())&&p.panel.contains(p.dismiss.getBounds()),"text and controls fit");
   ImageIO.write(image,"png",out.resolve(kind.name().toLowerCase()+"-"+size[0]+".png").toFile());
  }
  int[] calls={0};PreparationFailurePanel p=new PreparationFailurePanel(new BufferedImage(600,500,BufferedImage.TYPE_INT_RGB),0,()->calls[0]++,PreparationFailurePanel.Kind.INTRO);p.cancelSession();p.confirm.doClick(0);ok(calls[0]==0,"disposed notice ignores late input");return null;});
  System.out.println("PASS "+checks+" preparation errors, confirm/X/Esc/Enter, duplicate starts, async failure, explicit retry and layout checks; no game launched.");
 }
}
