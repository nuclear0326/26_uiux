package timeescape.ui;

import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

/** Immutable artwork shared by assembly and time-link boards. Never draw into it. */
final class ModuleHousing {
    private ModuleHousing() { }
    private static final class Holder {
        static final BufferedImage IMAGE=load();
        private static BufferedImage load() {
            try(var in=ModuleHousing.class.getResourceAsStream("/assets/images/assembly_module_body.png")) {
                if(in==null)throw new IOException("Missing module housing");
                BufferedImage image=ImageIO.read(in);
                if(image==null)throw new IOException("Invalid module housing");
                return image;
            }catch(IOException e){throw new IllegalStateException(e);}
        }
    }
    static BufferedImage image(){return Holder.IMAGE;}
}
