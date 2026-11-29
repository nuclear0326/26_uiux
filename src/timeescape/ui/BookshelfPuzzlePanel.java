package timeescape.ui;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import timeescape.puzzle.BookshelfPuzzle;

/** Drag physical volumes between the work tray and shelf; reading preserves placement. */
public final class BookshelfPuzzlePanel extends RepairPuzzlePanel {
 final BookshelfPuzzle puzzle=new BookshelfPuzzle();
 final JPanel slots=BookShelfStyle.shelf(4),books=BookShelfStyle.shelf(5);
 final JButton[] slotButtons=new JButton[4];
 final java.util.Map<String,JButton> bookButtons=new java.util.LinkedHashMap<>();
 final JButton memoButton=new JButton("메모 보기"),reset=new JButton("초기화");
 final ResearchMemoOverlay memo=new ResearchMemoOverlay(this::closeMemo);
 private final BookShelfStyle.SpineButton ghost=new BookShelfStyle.SpineButton(true);
 private String selected,dragId;
 private Point pressed,pointer;
 private boolean dragging;
 final JLayeredPane workspace=new JLayeredPane(){
  public void doLayout(){for(Component c:getComponents())c.setBounds(0,0,getWidth(),getHeight());}
  protected void paintChildren(Graphics raw){super.paintChildren(raw);if(dragging&&pointer!=null&&!memo.isVisible()){
   Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);g.setComposite(AlphaComposite.SrcOver.derive(.90f));
   ghost.setSize(86,225);ghost.putClientProperty("bookId",dragId);ghost.putClientProperty("selected",true);g.translate(pointer.x-43,pointer.y-62);ghost.paint(g);g.dispose();
  }}
 };
 public BookshelfPuzzlePanel(Runnable solved,Runnable close){
  super(solved,close);add(PuzzleWorkspace.header("뒤바뀐 연구 서가","과거 / 연구실 자료실",this::closePuzzle),BorderLayout.NORTH);
  JPanel board=new JPanel(null){public void doLayout(){
   int row=Math.max(100,(getHeight()-20)/2);
   slots.setBounds(0,0,getWidth(),row);books.setBounds(0,row+20,getWidth(),row);
  }};board.setOpaque(false);books.putClientProperty("caption","정리할 책");
  for(int i=0;i<4;i++){final int at=i;JButton b=new BookShelfStyle.SpineButton(true);b.setName("bookshelf-slot-"+(i+1));b.putClientProperty("slotIndex",i+1);b.addActionListener(e->clickSlot(at));installDrag(b);slots.add(b);slotButtons[i]=b;}
  for(String id:java.util.List.of(BookshelfPuzzle.INCIDENT_REPORT,BookshelfPuzzle.SCHEMATIC,BookshelfPuzzle.GARDEN_GUIDE,BookshelfPuzzle.TIME_EXPERIMENT,BookshelfPuzzle.OBSERVATION)){JButton b=new BookShelfStyle.SpineButton(false);b.setName("book-"+id);b.putClientProperty("bookId",id);b.addActionListener(e->clickBook(id));b.setToolTipText(BookshelfPuzzle.detail(id));installDrag(b);books.add(b);bookButtons.put(id,b);}
  board.add(slots);board.add(books);
  action.setName("bookshelf-confirm");action.setText("복원 확인");action.addActionListener(e->verify());reset.addActionListener(e->{if(blocked())return;puzzle.reset();selected=null;cancelDrag();status.setText("책을 작업대로 돌려놓았습니다.");refreshBoard();});memoButton.addActionListener(e->openMemo());PuzzleChrome.styleButton(memoButton);
  JPanel surface=new JPanel(new BorderLayout(0,12));surface.setOpaque(false);surface.add(board);
  surface.add(footer(),BorderLayout.SOUTH);
  workspace.add(surface,Integer.valueOf(0));workspace.add(memo,Integer.valueOf(100));add(workspace);
  getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke("ESCAPE"),"bookshelf-back");getActionMap().put("bookshelf-back",new AbstractAction(){public void actionPerformed(ActionEvent e){if(memo.isVisible())closeMemo();else if(dragId!=null)cancelDrag();else closePuzzle();}});
  refreshBoard();
 }
 /** Compact shelf-specific footer; shared puzzle controls and completion callbacks stay intact. */
 private JPanel footer(){
  JLabel goalTitle=new JLabel("목표"),guideTitle=new JLabel("조작 안내");
  JLabel goal=new JLabel("메모의 단서에 맞춰 연구서 네 권을 꽂으세요.");
  JLabel guide=new JLabel("책을 드래그해 꽂거나 순서를 바꾸세요.");
  JPanel controls=PuzzleWorkspace.buttons(memoButton,reset,action);
  JPanel strip=new JPanel(null){
   public Dimension getPreferredSize(){return new Dimension(600,126);}
   public void doLayout(){int w=getWidth(),actions=Math.max(300,Math.min(455,(int)(w*.42))),left=w-actions-20;
    goalTitle.setBounds(5,12,left,22);goal.setBounds(5,38,left,25);
    guideTitle.setBounds(5,72,80,22);guide.setBounds(84,72,w-90,22);
    controls.setBounds(w-actions,20,actions,42);status.setBounds(5,100,w-10,23);
   }
   protected void paintComponent(Graphics g){super.paintComponent(g);g.setColor(new Color(70,77,69));g.drawLine(0,0,getWidth(),0);}
  };
  strip.setOpaque(false);strip.setName("bookshelf-bottom-strip");
  for(JLabel label:new JLabel[]{goalTitle,guideTitle}){label.setFont(GameFonts.button(15));label.setForeground(LabTheme.GOLD);strip.add(label);}
  for(JLabel label:new JLabel[]{goal,guide}){label.setFont(GameFonts.body(15));label.setForeground(LabTheme.TEXT);strip.add(label);}
  status.setFont(GameFonts.body(14));status.setForeground(LabTheme.MUTED);strip.add(status);strip.add(controls);return strip;
 }
 private boolean blocked(){return isFinished()||memo.isVisible();}
 private void installDrag(JButton b){b.setCursor(GameCursors.interact());MouseAdapter mouse=new MouseAdapter(){
  public void mousePressed(MouseEvent e){if(blocked()||!b.isEnabled()||!SwingUtilities.isLeftMouseButton(e))return;dragId=(String)b.getClientProperty("bookId");pressed=SwingUtilities.convertPoint(b,e.getPoint(),workspace);pointer=pressed;dragging=false;}
  public void mouseDragged(MouseEvent e){if(blocked()||dragId==null||(e.getModifiersEx()&MouseEvent.BUTTON1_DOWN_MASK)==0)return;pointer=SwingUtilities.convertPoint(b,e.getPoint(),workspace);if(!dragging&&pressed.distance(pointer)<5)return;dragging=true;b.getModel().setArmed(false);int target=slotAt(pointer);for(int i=0;i<4;i++)slotButtons[i].putClientProperty("selected",i==target);slots.repaint();workspace.repaint();}
  public void mouseReleased(MouseEvent e){if(dragId==null)return;if(dragging&&!blocked()){
    pointer=SwingUtilities.convertPoint(b,e.getPoint(),workspace);int at=slotAt(pointer);
    if(at>=0){puzzle.move(dragId,at);status.setText("책을 꽂았습니다. 배치를 확인하세요.");}
    else if(SwingUtilities.convertRectangle(books,BookShelfStyle.activeArea(books),workspace).contains(pointer)){puzzle.take(dragId);status.setText("책을 작업대로 꺼냈습니다.");}
    else status.setText("서가나 작업대에 놓으세요. 원래 배치를 유지합니다.");
    selected=null;
   }cancelDrag();refreshBoard();}
 };b.addMouseListener(mouse);b.addMouseMotionListener(mouse);}
 private int slotAt(Point point){for(int i=0;i<4;i++)if(SwingUtilities.convertRectangle(slotButtons[i].getParent(),slotButtons[i].getBounds(),workspace).contains(point))return i;return -1;}
 private void cancelDrag(){dragId=null;dragging=false;for(JButton b:slotButtons)b.putClientProperty("selected",false);workspace.repaint();}
 // Keyboard/click fallback remains available without replacing direct drag interaction.
 private void clickBook(String id){if(blocked()||dragging)return;selected=id;status.setText(BookshelfPuzzle.title(id)+" — "+BookshelfPuzzle.detail(id));refreshBoard();}
 private void clickSlot(int at){if(blocked()||dragging)return;if(selected==null){selected=puzzle.at(at);if(selected!=null)puzzle.take(selected);}else{puzzle.move(selected,at);selected=null;}refreshBoard();}
 void openMemo(){if(isFinished())return;cancelDrag();memo.open();refreshBoard();revalidate();repaint();}
 void closeMemo(){memo.setVisible(false);refreshBoard();memoButton.requestFocusInWindow();repaint();}
 private void verify(){if(blocked())return;if(!puzzle.full()){status.setText("연구서 네 권을 모두 꽂으세요.");return;}if(!puzzle.solved()){status.setText("배치가 맞지 않습니다. 메모를 확인하세요.");return;}solve();refreshBoard();}
 private void refreshBoard(){int count=0;for(int i=0;i<4;i++){String id=puzzle.at(i);if(id!=null)count++;JButton b=slotButtons[i];b.putClientProperty("bookId",id);b.setText(id==null?"칸 "+(i+1):BookshelfPuzzle.title(id));b.getAccessibleContext().setAccessibleName("서가 "+(i+1)+"번째 칸 "+b.getText());b.setEnabled(!blocked());b.repaint();}
  slots.putClientProperty("caption","연구 서가    "+count+" / 4");slots.repaint();for(var entry:bookButtons.entrySet()){String id=entry.getKey();JButton b=entry.getValue();b.putClientProperty("placed",puzzle.contains(id));b.putClientProperty("selected",id.equals(selected));b.setText(BookshelfPuzzle.title(id));b.setEnabled(!blocked()&&!puzzle.contains(id));b.repaint();}
  reset.setEnabled(!blocked());action.setEnabled(!blocked()&&puzzle.full());memoButton.setEnabled(!blocked());
 }
 @Override protected void skipStage(){if(blocked())return;puzzle.reset();for(int i=0;i<4;i++)puzzle.place(i,BookshelfPuzzle.solution().get(i));solve();refreshBoard();}
}
