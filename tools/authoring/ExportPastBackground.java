import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
/** Manual export of an approved restored image. No game startup or runtime filters. */
public final class ExportPastBackground {
 public static void main(String[] args) throws Exception {
  if(args.length!=2)throw new IllegalArgumentException("Input PNG and NEW output PNG required");
  Path input=Path.of(args[0]).toRealPath(),output=Path.of(args[1]).toAbsolutePath().normalize();
  if(Files.exists(output))throw new IllegalArgumentException("Refusing to overwrite an existing asset");
  BufferedImage source=ImageIO.read(input.toFile());
  if(source==null || Math.abs(source.getWidth()/(double)source.getHeight()-16.0/9)>0.005)throw new IllegalArgumentException("16:9 image required");
  // Export resolution, not a claim of native 4K generated detail. Geometry fills the same 16:9 logical scene.
  BufferedImage result=new BufferedImage(3840,2160,BufferedImage.TYPE_INT_RGB);
  Graphics2D g=result.createGraphics();
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
  g.setRenderingHint(RenderingHints.KEY_RENDERING,RenderingHints.VALUE_RENDER_QUALITY);
  g.drawImage(source,0,0,result.getWidth(),result.getHeight(),null);g.dispose();
  Files.createDirectories(output.getParent());
  if(!ImageIO.write(result,"png",output.toFile()))throw new IllegalStateException("PNG export failed");
  System.out.println("Restored source "+source.getWidth()+"x"+source.getHeight()+" -> bicubic export 3840x2160: "+output);
 }
}
