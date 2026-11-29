package timeescape.ui;
import timeescape.system.GameText;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/** Shared, readable research clue. Room and puzzle use the same text and paper. */
final class ResearchMemoOverlay extends JPanel {
 static final String CLUE=GameText.get("research_memo.001");
 final NotebookStyle.Paper paper=new NotebookStyle.Paper();
 final JButton close=NotebookStyle.closeButton();
 final JTextArea copy=NotebookStyle.text(CLUE,20);
 ResearchMemoOverlay(Runnable dismiss){
  setOpaque(false);setLayout(null);setVisible(false);setFocusCycleRoot(true);setFocusTraversalPolicy(new LayoutFocusTraversalPolicy());
  addMouseListener(new MouseAdapter(){});addMouseMotionListener(new MouseMotionAdapter(){});addMouseWheelListener(MouseWheelEvent::consume);
  paper.setLayout(new BorderLayout(0,26));paper.setBorder(BorderFactory.createEmptyBorder(32,38,34,38));
  JPanel top=new JPanel(new BorderLayout());top.setOpaque(false);JLabel title=new JLabel(GameText.get("research_memo.002"));title.setFont(GameFonts.title(28));title.setForeground(NotebookStyle.INK);top.add(title);
  close.setPreferredSize(new Dimension(36,36));close.getAccessibleContext().setAccessibleName(GameText.get("research_memo.003"));close.addActionListener(e->dismiss.run());top.add(close,BorderLayout.EAST);paper.add(top,BorderLayout.NORTH);
  NotebookWordWrap.apply(copy);paper.add(copy);JLabel foot=new JLabel(GameText.get("research_memo.004"));foot.setFont(GameFonts.body(15));foot.setForeground(NotebookStyle.INK);paper.add(foot,BorderLayout.SOUTH);add(paper);
  getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke("ESCAPE"),"close-memo");getActionMap().put("close-memo",new AbstractAction(){public void actionPerformed(ActionEvent e){dismiss.run();}});
 }
 public void doLayout(){double s=Math.max(.55,Math.min(1.35,Math.min(getWidth()/1000.,getHeight()/720.)));NotebookScale.apply(paper,s);int w=(int)Math.round(650*s),h=(int)Math.round(480*s);paper.setBounds((getWidth()-w)/2,(getHeight()-h)/2,w,h);}
 void open(){setVisible(true);doLayout();close.requestFocusInWindow();repaint();}
 protected void paintComponent(Graphics raw){Graphics2D g=(Graphics2D)raw.create();g.setColor(new Color(0,0,0,165));g.fillRect(0,0,getWidth(),getHeight());g.dispose();}
}
