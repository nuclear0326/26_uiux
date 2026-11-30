package timeescape.ui;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.beans.PropertyChangeListener;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.swing.*;

/** Filters window-family input before Swing focus traversal and button bindings. */
final class GameInputPolicy implements KeyEventDispatcher, AutoCloseable {
    private final Predicate<Component> owns;
    private final Consumer<KeyEvent> observer;
    private boolean escapeHeld, installed;
    private final KeyboardFocusManager focus=KeyboardFocusManager.getCurrentKeyboardFocusManager();
    private final PropertyChangeListener focusChanged=this::focusChanged;
    private void focusChanged(java.beans.PropertyChangeEvent event){SwingUtilities.invokeLater(()->{
        Window window=focus.getFocusedWindow();
        if(installed&&(window==null||!owns.test(window)))reset();
    });}

    GameInputPolicy(Predicate<Component> owns,Consumer<KeyEvent> observer){this.owns=owns;this.observer=observer;}
    static GameInputPolicy install(Window owner,Consumer<KeyEvent> observer){
        GameInputPolicy policy=new GameInputPolicy(component->{
            Window window=component instanceof Window w?w:SwingUtilities.getWindowAncestor(component);
            for(;window!=null;window=window.getOwner())if(window==owner)return true;
            return false;
        },observer);
        policy.installed=true;
        policy.focus.addKeyEventDispatcher(policy);
        policy.focus.addPropertyChangeListener("focusedWindow",policy.focusChanged);
        return policy;
    }
    @Override public boolean dispatchKeyEvent(KeyEvent event){
        if(event.getID()==KeyEvent.KEY_RELEASED&&event.getKeyCode()==KeyEvent.VK_ESCAPE)escapeHeld=false;
        if(!owns.test(event.getComponent()))return false;
        observer.accept(event);
        if(event.getKeyCode()==KeyEvent.VK_ESCAPE&&event.getID()==KeyEvent.KEY_PRESSED){
            if(escapeHeld)return consume(event);
            escapeHeld=true;
        }
        // Explicit puzzle controls remain usable; ordinary Tab never traverses buttons.
        if(event.getKeyCode()==KeyEvent.VK_TAB||event.getKeyChar()=='\t'){
            if(event.getComponent() instanceof JComponent c&&Boolean.TRUE.equals(c.getClientProperty("explicitTabControl")))return false;
            return consume(event);
        }
        if(event.getComponent() instanceof AbstractButton&&
            (event.getKeyCode()==KeyEvent.VK_SPACE||event.getKeyChar()==' '))return consume(event);
        return false;
    }
    private static boolean consume(KeyEvent event){event.consume();return true;}
    void reset(){escapeHeld=false;}
    @Override public void close(){
        if(installed){focus.removeKeyEventDispatcher(this);focus.removePropertyChangeListener("focusedWindow",focusChanged);installed=false;}
        reset();
    }
}
