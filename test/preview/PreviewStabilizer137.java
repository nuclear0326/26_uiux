package timeescape.ui;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import javax.swing.*;

/** Offscreen preview of the real component before and after installation. */
public final class PreviewStabilizer137 {
 static Path out;static int index;static CoreSeparationPanel panel;
 static void frame(int n)throws Exception{BufferedImage full=VerifyArchiveLock133.paint(panel,1280,950);BufferedImage scaled=new BufferedImage(960,713,BufferedImage.TYPE_INT_RGB);Graphics2D g=scaled.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);g.drawImage(full,0,0,960,713,null);g.dispose();for(int i=0;i<n;i++)ImageIO.write(scaled,"png",out.resolve("frames").resolve(String.format("%04d.png",index++)).toFile());}
 static BufferedImage snap(String name)throws Exception{var image=VerifyArchiveLock133.paint(panel,1280,950);ImageIO.write(image,"png",out.resolve(name).toFile());return image;}
 public static void main(String[] args)throws Exception{if(!GraphicsEnvironment.isHeadless())throw new IllegalStateException("Preview only");out=Path.of(args[0]);Files.createDirectories(out.resolve("frames"));SwingUtilities.invokeAndWait(()->{try{
  GameFonts.installDefaults();panel=new CoreSeparationPanel(()->{throw new AssertionError("Installation alone cannot complete");},()->{});BufferedImage before=snap("01-new-part.png");frame(12);
  VerifyCoreSeparation137.event(panel,MouseEvent.MOUSE_PRESSED,174,780);
  for(int i=0;i<=24;i++){double t=i/24.;t=t*t*(3-2*t);VerifyCoreSeparation137.event(panel,MouseEvent.MOUSE_DRAGGED,174+6*t,780-254*t);frame(1);}
  VerifyCoreSeparation137.event(panel,MouseEvent.MOUSE_RELEASED,180,526);if(!panel.model.connected()||panel.model.count()!=0||panel.model.solved())throw new AssertionError("Connection state changed");BufferedImage seated=snap("02-seated.png");frame(22);
  BufferedImage compare=new BufferedImage(1000,650,BufferedImage.TYPE_INT_RGB);Graphics2D g=compare.createGraphics();LabTheme.quality(g);g.setColor(PuzzleWorkspace.BACK);g.fillRect(0,0,1000,650);g.setColor(LabTheme.TEXT);g.setFont(GameFonts.title(25));g.drawString("장착 전",44,47);g.drawString("장착 후",544,47);
  // Same viewport in both columns, showing both the socket and the resting component.
  g.drawImage(before,44,75,444,613,90,360,380,750,null);g.drawImage(seated,544,75,944,613,90,360,380,750,null);g.dispose();ImageIO.write(compare,"png",out.resolve("installation-detail.png").toFile());panel.removeNotify();System.out.println("Rendered stabilizer installation with real input; no game or completion.");
 }catch(Exception e){throw new RuntimeException(e);}});}
}
