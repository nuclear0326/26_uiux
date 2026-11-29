package timeescape.ui;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

/** Only dismisses the failure notice; callers retain their original preparation lifecycle. */
final class PreparationFailureDialog extends JDialog {
    private PreparationFailurePanel content;
    static void show(Component parent,PreparationFailurePanel.Kind kind){
        Window owner=parent instanceof Window window?window:SwingUtilities.getWindowAncestor(parent);
        new PreparationFailureDialog(owner,kind).setVisible(true);
    }
    private PreparationFailureDialog(Window owner,PreparationFailurePanel.Kind kind){
        super(owner,"준비 실패",ModalityType.APPLICATION_MODAL);setUndecorated(true);setResizable(false);setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JComponent root=owner instanceof RootPaneContainer rc?(JComponent)rc.getContentPane():null;
        BufferedImage background;int header=0;
        if(root!=null&&root.isShowing()){
            background=ExitConfirmDialog.captureVisible(root);setBounds(new Rectangle(root.getLocationOnScreen(),root.getSize()));
            GameScenePanel scene=DevicePanel.findScene(root);if(scene!=null&&scene.isShowing())header=SwingUtilities.convertPoint(scene,0,0,root).y;
        }else{background=new BufferedImage(900,650,BufferedImage.TYPE_INT_RGB);setSize(900,650);setLocationRelativeTo(owner);}
        content=new PreparationFailurePanel(background,header,this::dispose,kind);setContentPane(content);setCursor(GameCursors.normal());
        addWindowListener(new WindowAdapter(){@Override public void windowOpened(WindowEvent e){content.confirm.requestFocusInWindow();}});
    }
    @Override public void dispose(){if(content!=null)content.cancelSession();super.dispose();}
}
