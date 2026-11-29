package timeescape.ui;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import javax.swing.*;

/** Records real panel mouse input and paint calls without Main, JFrame, audio or user saves. */
public final class PreviewCoreSeparation137 {
 static Path frames;
 static int frame;
 static Point cursor;
 static CoreSeparationPanel panel;
 static int completions;
 static void emit(int count)throws Exception{
  var image=VerifyArchiveLock133.paint(panel,1280,950);
  if(cursor!=null){Graphics2D g=image.createGraphics();LabTheme.quality(g);g.translate(cursor.x,cursor.y);Path2D pointer=new Path2D.Double();pointer.moveTo(0,0);pointer.lineTo(0,24);pointer.lineTo(7,18);pointer.lineTo(12,28);pointer.lineTo(17,25);pointer.lineTo(12,16);pointer.lineTo(22,15);pointer.closePath();g.setColor(new Color(7,12,15,230));g.setStroke(new BasicStroke(4));g.draw(pointer);g.setColor(new Color(240,236,218));g.fill(pointer);g.dispose();}
  BufferedImage scaled=new BufferedImage(960,713,BufferedImage.TYPE_INT_RGB);Graphics2D g=scaled.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);g.drawImage(image,0,0,960,713,null);g.dispose();for(int i=0;i<count;i++)ImageIO.write(scaled,"png",frames.resolve(String.format("%04d.png",frame++)).toFile());
 }
 static void pointer(double x,double y){cursor=SwingUtilities.convertPoint(panel.board,panel.board.imageScreen(x,y),panel);}
 static void drag(double x,double y,double endX,double endY,int duration)throws Exception{
  pointer(x,y);emit(3);VerifyCoreSeparation137.event(panel,MouseEvent.MOUSE_PRESSED,x,y);
  for(int i=0;i<=duration;i++){double t=i/(double)duration;t=t*t*(3-2*t);double mx=x+(endX-x)*t,my=y+(endY-y)*t;VerifyCoreSeparation137.event(panel,MouseEvent.MOUSE_DRAGGED,mx,my);pointer(mx,my);emit(1);}
  VerifyCoreSeparation137.event(panel,MouseEvent.MOUSE_RELEASED,endX,endY);emit(5);
 }
 public static void main(String[] args)throws Exception{
  if(!GraphicsEnvironment.isHeadless())throw new IllegalStateException("Headless only");frames=Path.of(args[0]);Files.createDirectories(frames);
  SwingUtilities.invokeAndWait(()->{try{
   GameFonts.installDefaults();panel=new CoreSeparationPanel(()->completions++,()->{});VerifyArchiveLock133.paint(panel,1280,950);emit(12);
   cursor=null;panel.reference.doClick(0);emit(26);panel.reference.doClick(0);emit(4);
   drag(CoreSeparationPanel.PART_X,CoreSeparationPanel.PART_Y,180,526,16);
   for(int i:new int[]{2,0,3,1}){double x=i%2==0?500:1030,y=i<2?320:700;drag(x,y,x+timeescape.puzzle.CoreSeparationPuzzle.direction(i)*112,y,12);}
   if(!panel.model.canExtract()||completions!=0)throw new AssertionError("no completion before extraction");
   drag(750,520,750,270,20);cursor=null;emit(17);VerifyCoreSeparation137.commit(panel);if(completions!=1)throw new AssertionError("actual completion callback");panel.removeNotify();
   System.out.println("Recorded "+frame+" frames of real panel interactions and one final callback, without game launch.");
  }catch(Exception e){throw new RuntimeException(e);}});
 }
}
