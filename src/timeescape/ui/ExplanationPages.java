package timeescape.ui;

import java.util.ArrayList;
import java.util.List;

/** Short readable pages for on-demand references, separate from saved story IDs. */
final class ExplanationPages {
    static final int LIMIT=100;
    private ExplanationPages() {}
    static List<String> split(String text) {
        List<String> pages=new ArrayList<>();
        for(String paragraph:text.strip().split("\\n\\s*\\n")) {
            String rest=paragraph.strip();
            while(rest.length()>LIMIT) {
                int end=rest.lastIndexOf(' ',LIMIT);
                if(end<1)end=LIMIT;
                // Do not separate a supplementary character if unusually long text has no spaces.
                if(Character.isHighSurrogate(rest.charAt(end-1)))end--;
                pages.add(rest.substring(0,end).strip());
                rest=rest.substring(end).strip();
            }
            if(!rest.isBlank())pages.add(rest);
        }
        return List.copyOf(pages);
    }
}
