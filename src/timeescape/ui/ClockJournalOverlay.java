package timeescape.ui;
import java.awt.*;import java.awt.event.*;import javax.swing.*;

/** Read-only local journal. Does not open the research notebook or a native window. */
final class ClockJournalOverlay extends JPanel {
 final JPanel paper=new JPanel(new BorderLayout(0,18));
 final JButton dismiss=new JButton("×"),back=new JButton("시계로 돌아가기");
 final JTextArea text=new JTextArea(ClockResearch.JOURNAL);
 ClockJournalOverlay(Runnable close){
  setLayout(new GridBagLayout());setOpaque(false);setFocusable(true);setFocusCycleRoot(true);setFocusTraversalPolicy(new LayoutFocusTraversalPolicy());
  addMouseListener(new MouseAdapter(){});addMouseMotionListener(new MouseMotionAdapter(){});addMouseWheelListener(MouseWheelEvent::consume);
  paper.setBackground(new Color(17,27,32));paper.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(111,103,82)),BorderFactory.createEmptyBorder(22,28,24,28)));
  JPanel heading=new JPanel(new BorderLayout());heading.setOpaque(false);JLabel title=new JLabel("연구 기록일지");title.setFont(GameFonts.title(26));title.setForeground(LabTheme.TEXT);heading.add(title);
  dismiss.setName("clock-journal-close");dismiss.setFont(GameFonts.button(28));dismiss.setForeground(LabTheme.TEXT);dismiss.setBorder(BorderFactory.createEmptyBorder(0,12,0,0));dismiss.setContentAreaFilled(false);dismiss.setCursor(GameCursors.interact());dismiss.setToolTipText("일지 닫기");dismiss.getAccessibleContext().setAccessibleName("일지 닫기");dismiss.addActionListener(e->close.run());heading.add(dismiss,BorderLayout.EAST);paper.add(heading,BorderLayout.NORTH);
  JPanel body=new JPanel(new BorderLayout(0,20));body.setOpaque(false);JLabel source=new JLabel("과거 연구 기록 / 시계형 기록함 보관 지침");source.setFont(GameFonts.body(16));source.setForeground(PuzzleWorkspace.ACCENT);body.add(source,BorderLayout.NORTH);
  text.setFont(GameFonts.body(19));text.setForeground(LabTheme.TEXT);text.setEditable(false);text.setFocusable(false);text.setOpaque(false);text.setLineWrap(true);text.setWrapStyleWord(true);text.setMargin(new Insets(12,0,8,0));NotebookWordWrap.apply(text);
  JScrollPane scroll=new JScrollPane(text);scroll.setBorder(BorderFactory.createEmptyBorder());scroll.setOpaque(false);scroll.getViewport().setOpaque(false);scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);body.add(scroll);paper.add(body,BorderLayout.CENTER);
  JPanel bottom=new JPanel(new BorderLayout(20,0));bottom.setOpaque(false);JLabel note=new JLabel("닫아도 조정한 바늘 위치는 유지됩니다.");note.setFont(GameFonts.body(14));note.setForeground(LabTheme.MUTED);bottom.add(note);PuzzleChrome.styleButton(back);back.setName("clock-journal-back");back.addActionListener(e->close.run());bottom.add(back,BorderLayout.EAST);paper.add(bottom,BorderLayout.SOUTH);add(paper);
  getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke("ESCAPE"),"dismiss");getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke("ESCAPE"),"dismiss");getActionMap().put("dismiss",new AbstractAction(){public void actionPerformed(ActionEvent e){close.run();}});setVisible(false);
 }
 @Override public void doLayout(){paper.setPreferredSize(new Dimension(Math.min(760,Math.max(300,getWidth()-64)),Math.min(510,Math.max(300,getHeight()-72))));super.doLayout();}
 @Override protected void paintComponent(Graphics raw){Graphics2D g=(Graphics2D)raw.create();g.setColor(new Color(0,0,0,180));g.fillRect(0,0,getWidth(),getHeight());g.dispose();}
}
