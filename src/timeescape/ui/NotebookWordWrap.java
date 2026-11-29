package timeescape.ui;

import javax.swing.JTextArea;
import javax.swing.plaf.basic.BasicTextAreaUI;
import javax.swing.text.BadLocationException;
import javax.swing.text.Element;
import javax.swing.text.View;
import javax.swing.text.WrappedPlainView;

/** Keep Korean space-delimited words together without changing text, font or layout. */
final class NotebookWordWrap {
    private NotebookWordWrap() { }
    static void apply(JTextArea text) {
        text.setUI(new BasicTextAreaUI() {
            @Override public View create(Element element) {
                return new WrappedPlainView(element, true) {
                    @Override protected int calculateBreakPosition(int start, int limit) {
                        int end = super.calculateBreakPosition(start, limit);
                        if (end <= start || end >= getDocument().getLength()) return end;
                        try {
                            String part = getDocument().getText(start, end - start + 1);
                            int boundary = end - start;
                            if (Character.isWhitespace(part.charAt(boundary))
                                    || Character.isWhitespace(part.charAt(boundary - 1))) return end;
                            while (boundary > 0 && !Character.isWhitespace(part.charAt(boundary - 1))) boundary--;
                            // An individual word wider than the entire line must still make progress.
                            return boundary > 0 ? start + boundary : end;
                        } catch (BadLocationException ignored) {
                            return end;
                        }
                    }
                };
            }
        });
    }
}
