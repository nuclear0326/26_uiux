package timeescape.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Point2D;
import javax.swing.*;
import timeescape.puzzle.ArchiveLockPuzzle;

/** Approved instrument panel. Only the Open action commits completion. */
public final class ArchiveLockPanel extends RepairPuzzlePanel {
    final ArchiveLockPuzzle model=new ArchiveLockPuzzle();
    final Board board=new Board();
    final JButton reset=new JButton("초기화");
    private int dragging=-1;
    private double grab;
    private String message="위치가 다른 홈들을 가운데 기준선에 맞추세요.";

    public ArchiveLockPanel(Runnable solved,Runnable close){
        super(solved,close);setLayout(new BorderLayout(0,16));
        add(PuzzleWorkspace.header("연구 보관함 잠금 해제","과거 / 연구실 서류 보관함",this::closePuzzle),BorderLayout.NORTH);
        action.setText("보관함 열기");action.setName("archive-open");action.addActionListener(e->open());
        reset.setName("archive-reset");reset.addActionListener(e->{if(isFinished())return;dragging=-1;model.reset();message="위치가 다른 홈들을 가운데 기준선에 맞추세요.";refresh();});
        JPanel actions=new JPanel(new BorderLayout(0,12));actions.setOpaque(false);status.setFont(GameFonts.body(15));actions.add(status,BorderLayout.NORTH);actions.add(PuzzleWorkspace.buttons(reset,action),BorderLayout.SOUTH);
        add(PuzzleWorkspace.surface(board,"걸쇠 5개를 고정해\n보관함을 여세요.","걸쇠를 위아래로 드래그하세요.\n홈이 맞으면 놓아서 고정합니다.",actions),BorderLayout.CENTER);
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke("ESCAPE"),"archive-close");
        getActionMap().put("archive-close",new AbstractAction(){public void actionPerformed(ActionEvent e){if(isFinished())return;cancelDrag();closePuzzle();}});
        refresh();
    }
    void refresh(){status.setText("걸쇠 고정 "+model.fixedCount()+" / 5");status.setForeground(model.allFixed()?LabTheme.GREEN:LabTheme.TEXT);action.setEnabled(!isFinished()&&model.allFixed());board.repaint();}
    void open(){if(isFinished()||!model.allFixed())return;cancelDrag();reset.setEnabled(false);action.setEnabled(false);solve();}
    void cancelDrag(){if(dragging>=0)message="걸쇠를 다시 잡고 조정하세요.";model.cancelDrag(dragging);dragging=-1;board.repaint();}
    @Override protected void skipStage(){if(isFinished())return;cancelDrag();for(int i=0;i<ArchiveLockPuzzle.COUNT;i++)if(!model.fixed(i)){model.adjust(i,ArchiveLockPuzzle.TARGET);model.release(i);}refresh();open();}
    @Override public void removeNotify(){cancelDrag();super.removeNotify();}
    final class Board extends JPanel {
        Board(){
            setName("archive-lock-board");setFocusable(true);setCursor(GameCursors.interact());
            addFocusListener(new FocusAdapter(){public void focusLost(FocusEvent e){cancelDrag();}});
            addComponentListener(new ComponentAdapter(){public void componentResized(ComponentEvent e){cancelDrag();}public void componentHidden(ComponentEvent e){cancelDrag();}});
            MouseAdapter input=new MouseAdapter(){
                public void mousePressed(MouseEvent e){
                    if(isFinished()||!SwingUtilities.isLeftMouseButton(e))return;
                    Point2D q=logical(e.getPoint());if(q==null)return;
                    for(int i=0;i<5;i++)if(!model.fixed(i)&&Math.abs(q.getX()-ArchiveLockArt.XS[i])<=42&&q.getY()>=model.bodyTop(i)+28&&q.getY()<=model.bodyBottom(i)+28){
                        requestFocusInWindow();dragging=i;grab=q.getY()-28-model.position(i);message="홈이 기준선에 맞으면 마우스를 놓으세요.";repaint();return;
                    }
                }
                public void mouseDragged(MouseEvent e){
                    if(isFinished()||dragging<0||(e.getModifiersEx()&MouseEvent.BUTTON1_DOWN_MASK)==0)return;
                    Point2D q=logical(e.getPoint());if(q==null)return;model.adjust(dragging,q.getY()-28-grab);
                    double distance=model.position(dragging)-ArchiveLockPuzzle.TARGET;
                    message=Math.abs(distance)<=ArchiveLockPuzzle.TOLERANCE?"홈이 맞았습니다. 놓아서 고정하세요.":distance<0?"너무 높습니다. 조금 내려서 맞추세요.":"걸쇠를 조금 더 올려서 맞추세요.";repaint();
                }
                public void mouseReleased(MouseEvent e){
                    if(!SwingUtilities.isLeftMouseButton(e)||dragging<0)return;
                    if(isFinished()){cancelDrag();return;}
                    if(!contains(e.getPoint())){cancelDrag();message="걸쇠를 다시 잡고 조정하세요.";refresh();return;}
                    boolean fixed=model.release(dragging);dragging=-1;
                    message=model.allFixed()?"모든 홈이 가운데 기준선에 맞았습니다. 보관함을 여세요.":fixed?"걸쇠가 고정되었습니다. 나머지 걸쇠를 맞추세요.":"홈이 맞지 않았습니다. 해당 걸쇠를 다시 조정하세요.";refresh();
                }
            };addMouseListener(input);addMouseMotionListener(input);
        }
        double scale(){return Math.min(getWidth()/1040.0,getHeight()/530.0);}
        Point2D logical(Point p){double s=scale();return s<=0?null:new Point2D.Double((p.x-(getWidth()-1040*s)/2)/s,(p.y-(getHeight()-530*s)/2)/s);}
        Point screen(double x,double y){double s=scale();return new Point((int)Math.round((getWidth()-1040*s)/2+x*s),(int)Math.round((getHeight()-530*s)/2+y*s));}
        @Override protected void paintComponent(Graphics raw){super.paintComponent(raw);Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);double s=scale();if(s>0){g.translate((getWidth()-1040*s)/2,(getHeight()-530*s)/2);g.scale(s,s);ArchiveLockArt.paint(g,model,dragging,message);}g.dispose();}
    }
}
