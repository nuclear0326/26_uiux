package timeescape.ui;
import java.awt.*;import java.awt.event.*;import java.awt.image.BufferedImage;import java.nio.file.*;import java.util.HashSet;import java.util.concurrent.atomic.AtomicInteger;import javax.imageio.ImageIO;import javax.swing.*;import timeescape.puzzle.ArchiveLockPuzzle;

/** Gate-relative geometry, actual body drag events and unchanged explicit completion. */
public final class VerifyArchiveNotches149 {
 static int checks;
 static void ok(boolean b,String why){if(!b)throw new AssertionError(why);checks++;}
 static void event(ArchiveLockPanel p,int id,int pin,double y){VerifyArchiveLock133.event(p,id,p.board.screen(ArchiveLockArt.XS[pin],y+28));}
 static void bodyDrag(ArchiveLockPanel p,int pin,double at,double notch){double shift=notch-p.model.position(pin);event(p,MouseEvent.MOUSE_PRESSED,pin,at);event(p,MouseEvent.MOUSE_DRAGGED,pin,at+shift);event(p,MouseEvent.MOUSE_RELEASED,pin,at+shift);}
 static BufferedImage render(ArchiveLockPanel p,int w,int h){return VerifyArchiveLock133.paint(p,w,h);}
 static void model(){
  ArchiveLockPuzzle m=new ArchiveLockPuzzle();HashSet<Double> gates=new HashSet<>(),tops=new HashSet<>();
  for(int i=0;i<5;i++){
   ok(m.bodyTop(i)==145&&m.bodyBottom(i)==325,"same initial bodies, different cut gates");gates.add(m.position(i));
   ok(Math.abs(m.position(i)-225)>7,"no initially solved pin");
   m.adjust(i,-10000);ok(m.bodyTop(i)>=78,"body stays above rail top");m.adjust(i,10000);ok(m.bodyBottom(i)<=383,"body stays inside rail bottom");
   m.adjust(i,217.9);ok(!m.release(i),"just above tolerance does not fix");m.adjust(i,232.1);ok(!m.release(i),"just below tolerance does not fix");
   m.adjust(i,225+(i%2==0?-7:7));ok(m.release(i)&&m.position(i)==225,"same central target and tolerance");tops.add(m.bodyTop(i));
   ok(m.bodyBottom(i)-m.bodyTop(i)==180,"constant body length");ok(m.position(i)-m.bodyTop(i)==ArchiveLockPuzzle.gateOffset(i),"fixed gate offset");
  }
  ok(gates.size()==5&&tops.size()==5&&m.allFixed(),"five original gate heights and five completed body heights");m.reset();ok(m.fixedCount()==0&&m.bodyTop(0)==145,"reset restores original geometry");
 }
 static void panels(Path out)throws Exception{
  for(int[] size:new int[][]{{900,760},{1100,820},{1200,900}}){
   AtomicInteger solved=new AtomicInteger();ArchiveLockPanel p=new ArchiveLockPanel(solved::incrementAndGet,()->{});render(p,size[0],size[1]);
   // Former hit box extends above pin 1 and below pin 2. Empty rail must not grab them.
   bodyDrag(p,0,120,225);bodyDrag(p,1,350,225);ok(p.model.fixedCount()==0&&p.model.bodyTop(0)==145&&p.model.bodyTop(1)==145,"empty former hit areas excluded");
   for(int i=0;i<5;i++){double at=i%2==0?p.model.bodyTop(i)+12:p.model.bodyBottom(i)-12;bodyDrag(p,i,at,225);ok(p.model.fixed(i),"body edge drag preserves grab offset at "+size[0]+" pin "+i);}
   ok(solved.get()==0&&p.action.isEnabled(),"five fixed pins wait for Open");p.action.doClick(0);p.action.doClick(0);p.developerSkip();ok(solved.get()==1,"open invokes completion exactly once");
   ArchiveLockPanel fresh=new ArchiveLockPanel(()->{},()->{});render(fresh,size[0],size[1]);bodyDrag(fresh,0,fresh.model.bodyTop(0)+12,207);ok(!fresh.model.fixed(0)&&fresh.model.bodyTop(0)==145,"wrong drop resets only grabbed body");
   event(fresh,MouseEvent.MOUSE_PRESSED,0,fresh.model.bodyBottom(0)-12);event(fresh,MouseEvent.MOUSE_DRAGGED,0,300);fresh.cancelDrag();ok(fresh.model.bodyTop(0)==145,"cancel restores pin body");
  }
  ArchiveLockPanel p=new ArchiveLockPanel(()->{throw new AssertionError("preview does not grant reward");},()->{});
  ImageIO.write(render(p,1100,820),"png",out.resolve("01-applied-before.png").toFile());
  for(int i:new int[]{0,2})bodyDrag(p,i,p.model.bodyTop(i)+12,225);
  double from=p.model.bodyBottom(3)-12;event(p,MouseEvent.MOUSE_PRESSED,3,from);event(p,MouseEvent.MOUSE_DRAGGED,3,from+247-p.model.position(3));
  ImageIO.write(render(p,1100,820),"png",out.resolve("02-applied-adjusting.png").toFile());p.cancelDrag();
  for(int i=0;i<5;i++)if(!p.model.fixed(i))bodyDrag(p,i,p.model.bodyBottom(i)-12,225);
  ImageIO.write(render(p,1100,820),"png",out.resolve("03-applied-aligned.png").toFile());
  var room=VerifyDevice114.room(VerifyArchiveLock133.before(),1440,960,false);var g=room.createGraphics();g.drawImage(render(p,1100,820),170,90,null);g.dispose();ImageIO.write(room,"png",out.resolve("04-applied-fullscreen.png").toFile());
 }
 public static void main(String[] args)throws Exception{
  ok(GraphicsEnvironment.isHeadless(),"no game window");model();Path out=timeescape.testutil.ArtifactPaths.output("v149-preview");Files.createDirectories(out);
  SwingUtilities.invokeAndWait(()->{try{GameFonts.installDefaults();panels(out);}catch(Exception e){throw new RuntimeException(e);}});
  System.out.println("PASS "+checks+" gate offsets, body limits, actual drag hitboxes, tolerance, reset/cancel, single completion and applied renders. No game launched.");
 }
}
