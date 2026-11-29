package timeescape.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.*;
import timeescape.puzzle.CoreSeparationPuzzle;

/** Approved tray artwork, draggable mechanisms and one shared completion callback. */
public final class CoreSeparationPanel extends RepairPuzzlePanel {
    private static final Color CYAN=new Color(96,209,220),GREEN=new Color(119,206,151);
    final CoreSeparationPuzzle model=new CoreSeparationPuzzle();
    final Board board=new Board();
    final JButton reset=new JButton("초기화"),reference=new JButton("정비 도면");
    final Timer finishTimer=new Timer(850,e->commit());
    static final int PART_X=1320,PART_Y=526,PART_W=94,PART_H=212;
    int active=-1;double startX,startY,travel,itemX=PART_X,itemY=PART_Y;
    boolean showingReference;
    String message="안정화 부품을 왼쪽 홈에 끼우세요.";
    // Image coordinates. Moving surfaces exclude the fixed horizontal rails.
    static final Shape[] LATCHES=CoreTrayArt.LATCHES;
    static final Shape CORE=CoreTrayArt.CORE;
    static final Rectangle2D SOCKET=new Rectangle2D.Double(119,426,140,230);
    public CoreSeparationPanel(Runnable solved,Runnable close){
        super(solved,close);setLayout(new BorderLayout(0,12));finishTimer.setRepeats(false);
        add(PuzzleWorkspace.header("에너지 코어 안전 분리","미래 / 코어 정비 트레이",this::closeTray),BorderLayout.NORTH);
        add(PuzzleWorkspace.surface(board,"잠금장치를 풀고\n에너지 코어를 꺼내세요.","부품과 잠금쇠를 드래그하세요.\n마지막에는 코어를 위로 들어 올리세요.",PuzzleWorkspace.buttons(reference,reset)),BorderLayout.CENTER);
        reset.addActionListener(e->{if(isFinished()||model.solved())return;cancelDrag();model.reset();showingReference=false;reference.setText("정비 도면");message="안정화 부품을 왼쪽 홈에 끼우세요.";board.repaint();});
        reference.addActionListener(e->{if(isFinished()||model.solved())return;cancelDrag();showingReference=!showingReference;reference.setText(showingReference?"도면 닫기":"정비 도면");board.repaint();});
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke("ESCAPE"),"core-close");getActionMap().put("core-close",new AbstractAction(){public void actionPerformed(ActionEvent e){if(active>=0)cancelDrag();else if(showingReference){showingReference=false;reference.setText("정비 도면");board.repaint();}else closeTray();}});
    }
    void cancelDrag(){active=-1;travel=0;itemX=PART_X;itemY=PART_Y;board.repaint();}
    void closeTray(){finishTimer.stop();cancelDrag();closePuzzle();}
    void commit(){finishTimer.stop();if(!isFinished()&&model.solved())solve();}
    void finalResult(){message="에너지 코어 확보 / 핵심 부품 결합을 진행할 수 있습니다.";reset.setEnabled(false);reference.setEnabled(false);finishTimer.restart();board.repaint();}
    @Override protected void skipStage(){if(isFinished())return;cancelDrag();model.connect();for(int i:new int[]{2,0,3,1})model.release(i,CoreSeparationPuzzle.LATCH_TRAVEL);model.extract(CoreSeparationPuzzle.EXTRACTION_TRAVEL);commit();}
    @Override public void removeNotify(){finishTimer.stop();cancelDrag();super.removeNotify();}
    final class Board extends JPanel {
        Board(){setBackground(PuzzleWorkspace.BACK);setFocusable(true);MouseAdapter input=new MouseAdapter(){
            public void mousePressed(MouseEvent e){if(!SwingUtilities.isLeftMouseButton(e)||isFinished()||model.solved()||showingReference)return;requestFocusInWindow();Point2D p=imagePoint(e.getPoint());if(p==null)return;travel=0;startX=p.getX();startY=p.getY();
                if(!model.connected()&&new Rectangle2D.Double(PART_X-PART_W/2,PART_Y-PART_H/2,PART_W,PART_H).contains(p)){active=4;return;}
                for(int i=0;i<4;i++){Shape hit=AffineTransform.getTranslateInstance(model.released(i)?CoreSeparationPuzzle.direction(i)*CoreSeparationPuzzle.LATCH_TRAVEL:0,0).createTransformedShape(LATCHES[i]);if(hit.contains(p)){if(model.canRelease(i)){active=i;message="잠금쇠를 바깥쪽 끝까지 미세요.";}else message=!model.connected()?"먼저 안정화 부품을 연결하세요.":model.released(i)?"이미 해제된 잠금쇠입니다.":"다른 잠금쇠에 걸려 있습니다. 정비 도면을 확인하세요.";repaint();return;}}
                if(CORE.contains(p)){if(model.canExtract()){active=5;message="코어 손잡이를 잡고 위로 들어 올리세요.";}else message="네 잠금쇠를 모두 해제해야 코어를 꺼낼 수 있습니다.";repaint();}
            }
            public void mouseDragged(MouseEvent e){if(active<0||isFinished())return;Point2D p=imagePoint(e.getPoint());if(p==null)return;if(active==4){itemX=PART_X+p.getX()-startX;itemY=PART_Y+p.getY()-startY;}else{double distance=active==5?startY-p.getY():(p.getX()-startX)*CoreSeparationPuzzle.direction(active);travel=Math.max(0,Math.min(active==5?CoreSeparationPuzzle.EXTRACTION_TRAVEL:CoreSeparationPuzzle.LATCH_TRAVEL,distance));}repaint();}
            public void mouseReleased(MouseEvent e){if(!SwingUtilities.isLeftMouseButton(e)||active<0)return;if(isFinished()||!contains(e.getPoint())){cancelDrag();return;}
                mouseDragged(e);if(active==4){if(SOCKET.contains(itemX,itemY)){model.connect();message="안정화 연결 완료 / 정비 도면을 보고 잠금쇠를 해제하세요.";}else message="안정화 부품을 왼쪽 홈에 맞춰 놓으세요.";}
                else if(active<4){boolean unlocked=model.release(active,travel);message=unlocked?(model.count()==4?"모든 잠금 해제 / 코어 손잡이를 잡고 위로 들어 올리세요.":"잠금 해제 / 다음 걸림 구조를 확인하세요."):"끝까지 밀어야 잠금쇠가 고정됩니다.";}
                else if(model.extract(travel)){finalResult();}else message="끝까지 들어 올린 뒤 놓으세요.";
                cancelDrag();
            }
        };addMouseListener(input);addMouseMotionListener(input);addFocusListener(new FocusAdapter(){public void focusLost(FocusEvent e){cancelDrag();}});}
        double scale(){return Math.min(getWidth()/1220.,getHeight()/660.);}
        Point2D imagePoint(Point p){double s=scale();if(s<=0)return null;return new Point2D.Double(((p.x-(getWidth()-1220*s)/2)/s-40)*1536/1140.,((p.y-(getHeight()-660*s)/2)/s+46)*1536/1140.);}
        Point imageScreen(double x,double y){double s=scale();return new Point((int)Math.round((getWidth()-1220*s)/2+(40+x*1140/1536.)*s),(int)Math.round((getHeight()-660*s)/2+(-46+y*1140/1536.)*s));}
        void text(Graphics2D g,String str,int x,int y,int size,Color color){g.setColor(color);g.setFont(GameFonts.body(size));g.drawString(str,x,y);}
        void stabilizer(Graphics2D device){
            if(model.connected()){CoreTrayArt.seatedModule(device);return;}
            device.setColor(new Color(0,0,0,60));device.fillRoundRect((int)itemX-PART_W/2+5,(int)itemY-PART_H/2+8,PART_W,PART_H,10,10);
            CoreTrayArt.module(device,itemX,itemY,PART_W,PART_H);
        }
        protected void paintComponent(Graphics raw){super.paintComponent(raw);Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);double s=scale();if(s<=0){g.dispose();return;}g.translate((getWidth()-1220*s)/2,(getHeight()-660*s)/2);g.scale(s,s);
            Graphics2D device=(Graphics2D)g.create();device.translate(40,-46);device.scale(1140/1536.,1140/1536.);
            device.drawImage(CoreTrayArt.EMPTY,0,0,1536,1024,null);
            for(int i=0;i<4;i++){
                double dx=(model.released(i)?CoreSeparationPuzzle.LATCH_TRAVEL:active==i?travel:0)*CoreSeparationPuzzle.direction(i);
                CoreTrayArt.latch(device,i,dx);
                if(model.released(i)||active==i){device.setColor(model.released(i)?GREEN:CYAN);device.setStroke(new BasicStroke(2));device.draw(AffineTransform.getTranslateInstance(dx,0).createTransformedShape(LATCHES[i]));}
                device.setFont(GameFonts.body(20));device.setColor(new Color(72,66,55));
                device.drawString(new String[]{"B","D","A","C"}[i],i%2==0?430:1105,i<2?310:733);
            }
            // Draw the lifted core last so it passes in front of the tray, never through its side wall.
            double lift=model.solved()?1:active==5?travel/CoreSeparationPuzzle.EXTRACTION_TRAVEL:0;
            CoreTrayArt.core(device,lift);
            stabilizer(device);
            device.dispose();
            g.setColor(PuzzleWorkspace.BACK);g.fillRect(0,0,1220,62);g.fillRect(0,603,1220,57);
            text(g,model.solved()?"에너지 코어 확보":model.connected()?"안정화 연결 완료":"안정화 부품 연결 대기",30,39,18,model.connected()?GREEN:LabTheme.GOLD);text(g,"잠금쇠 "+model.count()+" / 4",1010,39,18,LabTheme.MUTED);g.setColor(PuzzleWorkspace.LINE);g.drawLine(28,61,1190,61);text(g,message,30,640,16,model.solved()?GREEN:LabTheme.MUTED);
            if(showingReference)paintReference(g);g.dispose();
        }
        void paintReference(Graphics2D g){
            g.setColor(new Color(6,11,14,225));g.fillRect(0,62,1220,541);
            g.drawImage(CoreMaintenanceDrawing.image(),30,67,1160,535,null);
        }
    }
}
