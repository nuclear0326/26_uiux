package timeescape.ui;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

/** Only dismisses the acknowledgment; backup loading and persistence stay with the caller. */
final class BackupRecoveryDialog extends JDialog {
    private BackupRecoveryPanel content;
    static void show(Component parent){
        Window owner=parent instanceof Window window?window:SwingUtilities.getWindowAncestor(parent);
        new BackupRecoveryDialog(owner).setVisible(true);
    }
    private BackupRecoveryDialog(Window owner){
        super(owner,"저장 복구",ModalityType.APPLICATION_MODAL);setUndecorated(true);setResizable(false);setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JComponent root=owner instanceof RootPaneContainer rc?(JComponent)rc.getContentPane():null;
        BufferedImage background;int header=0;
        if(root!=null&&root.isShowing()){
            background=ExitConfirmDialog.captureVisible(root);setBounds(new Rectangle(root.getLocationOnScreen(),root.getSize()));
            GameScenePanel scene=DevicePanel.findScene(root);if(scene!=null&&scene.isShowing())header=SwingUtilities.convertPoint(scene,0,0,root).y;
        }else{background=new BufferedImage(900,650,BufferedImage.TYPE_INT_RGB);setSize(900,650);setLocationRelativeTo(owner);}
        content=new BackupRecoveryPanel(background,header,this::dispose);setContentPane(content);setCursor(GameCursors.normal());
        addWindowListener(new WindowAdapter(){@Override public void windowOpened(WindowEvent e){content.confirm.requestFocusInWindow();}});
    }
    @Override public void dispose(){if(content!=null)content.cancelSession();super.dispose();}
}
