package timeescape.ui;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

/** Only displays the existing save error; controller owns recovery and continuation. */
final class SaveFailureDialog extends JDialog {
    private SaveFailurePanel content;
    static void show(Frame owner,java.nio.file.Path path){new SaveFailureDialog(owner,path).setVisible(true);}
    private SaveFailureDialog(Frame owner,java.nio.file.Path path){
        super(owner,"저장 실패",true);setUndecorated(true);setResizable(false);setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JComponent root=owner instanceof RootPaneContainer rc?(JComponent)rc.getContentPane():null;
        BufferedImage background;int header=0;
        if(root!=null&&root.isShowing()){
            background=ExitConfirmDialog.captureVisible(root);setBounds(new Rectangle(root.getLocationOnScreen(),root.getSize()));
            GameScenePanel scene=DevicePanel.findScene(root);if(scene!=null&&scene.isShowing())header=SwingUtilities.convertPoint(scene,0,0,root).y;
        }else{background=new BufferedImage(900,650,BufferedImage.TYPE_INT_RGB);setSize(900,650);setLocationRelativeTo(owner);}
        content=new SaveFailurePanel(background,header,this::dispose,path);setContentPane(content);setCursor(GameCursors.normal());
        addWindowListener(new WindowAdapter(){@Override public void windowOpened(WindowEvent e){content.confirm.requestFocusInWindow();}});
    }
    @Override public void dispose(){if(content!=null)content.cancelSession();super.dispose();}
}
