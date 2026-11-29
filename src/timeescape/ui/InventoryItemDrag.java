package timeescape.ui;

import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.BooleanSupplier;
import javax.swing.JButton;
import javax.swing.SwingUtilities;

/** Small drag threshold preserves ordinary clicks. Ownership is never changed during a drag. */
final class InventoryItemDrag extends MouseAdapter {
    interface Target {
        boolean begin(JButton source,Point point);
        void move(JButton source,Point point);
        void drop(JButton source,Point point);
    }
    static final String SUPPRESS="item-drag-suppresses-click";
    private final JButton row;
    private final BooleanSupplier allowed;
    private final java.util.function.Supplier<Target> target;
    private Point pressed;
    private boolean attempted,accepted;
    InventoryItemDrag(JButton row,BooleanSupplier allowed,java.util.function.Supplier<Target> target){this.row=row;this.allowed=allowed;this.target=target;}
    @Override public void mousePressed(MouseEvent e){
        if(!SwingUtilities.isLeftMouseButton(e))return;
        row.putClientProperty(SUPPRESS,false);attempted=accepted=false;
        pressed=allowed.getAsBoolean()?e.getPoint():null;
    }
    @Override public void mouseDragged(MouseEvent e){
        if(pressed==null||(e.getModifiersEx()&MouseEvent.BUTTON1_DOWN_MASK)==0)return;
        if(!attempted&&pressed.distance(e.getPoint())>=7*NotebookScale.of(row)){
            attempted=true;row.putClientProperty(SUPPRESS,true);row.getModel().setArmed(false);
            Target t=target.get();accepted=allowed.getAsBoolean()&&t!=null&&t.begin(row,e.getPoint());
        }
        if(attempted)row.getModel().setArmed(false);
        if(accepted&&target.get()!=null)target.get().move(row,e.getPoint());
    }
    @Override public void mouseReleased(MouseEvent e){
        if(!SwingUtilities.isLeftMouseButton(e))return;
        boolean deliver=accepted;accepted=false;pressed=null;
        if(attempted){row.getModel().setArmed(false);row.getModel().setPressed(false);}
        if(deliver&&target.get()!=null)target.get().drop(row,e.getPoint());
        SwingUtilities.invokeLater(()->row.putClientProperty(SUPPRESS,false));
    }
}
