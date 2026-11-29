package timeescape.system;

import java.nio.file.Files;
import java.nio.file.Path;

/** Text-only override location. Never reads or writes game progress. */
final class TextFiles {
    private TextFiles() {}
    static Path externalDirectory() {
        String configured=System.getProperty("timeescape.textDir");
        if(configured!=null&&!configured.isBlank())return Path.of(configured);
        try {
            Path location=Path.of(TextFiles.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            return Files.isRegularFile(location)?location.getParent().resolve("text"):null;
        } catch(java.net.URISyntaxException|IllegalArgumentException ex) {
            System.err.println("Cannot locate external text: "+ex.getMessage());return null;
        }
    }
}
