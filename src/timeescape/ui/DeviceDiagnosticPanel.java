package timeescape.ui;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import javax.swing.*;

/** Production drag diagnostic; common runner owns completion, inventory and saving. */
public final class DeviceDiagnosticPanel extends RepairPuzzlePanel {
 private static final class Art {static final BufferedImage IMAGE=load();static BufferedImage load(){try(var in=DeviceDiagnosticPanel.class.getResourceAsStream("/assets/images/diagnostic_coupling.png")){if(in==null)throw new IllegalStateException("Missing diagnostic drawing");return ImageIO.read(in);}catch(java.io.IOException e){throw new IllegalStateException(e);}}}
 final timeescape.puzzle.DeviceDiagnosticPuzzle model=new timeescape.puzzle.DeviceDiagnosticPuzzle();
 final Timer finishTimer=new Timer(2200,e->commitIfReady());
 final JButton reset=new JButton("초기화");

 final Board board=new Board();
 int active=-1,grabOffset,dragStart;String status="축 끝, 접점, 파형을 직접 움직여 비교하세요.";
 public DeviceDiagnosticPanel(Runnable solved,Runnable close){
  super(solved,close);setLayout(new BorderLayout(0,12));finishTimer.setRepeats(false);
  add(PuzzleWorkspace.header("장치 진단과 오차 분석","현재 / 연구실 PC",this::closeDiagnostic),BorderLayout.NORTH);
  reset.addActionListener(e->{if(isFinished()||model.solved())return;model.reset();active=-1;status="축 끝, 접점, 파형을 직접 움직여 비교하세요.";board.repaint();});
  getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke("ESCAPE"),"diagnostic-close");getActionMap().put("diagnostic-close",new AbstractAction(){public void actionPerformed(ActionEvent e){if(active>=0)cancelDrag();else closeDiagnostic();}});

  JPanel actions=new JPanel(new BorderLayout());actions.setOpaque(false);actions.add(PuzzleWorkspace.buttons(reset),BorderLayout.SOUTH);
  add(PuzzleWorkspace.surface(board,"세 측정 윤곽을 기준에 맞춰\n장치의 오차를 진단하세요.","청록색 끝선과 파형을 드래그하세요.\n맞춘 뒤 놓으면 초록색으로 고정됩니다.",actions),BorderLayout.CENTER);
 }
 double value(int axis){return model.value(axis);}
 static void text(Graphics2D g,String s,int x,int y,int sz,Color c){g.setFont(GameFonts.body(sz));g.setColor(c);g.drawString(s,x,y);}
 void cancelDrag(){if(active>=0)model.moveTo(active,dragStart);active=-1;board.repaint();}
 void closeDiagnostic(){finishTimer.stop();cancelDrag();closePuzzle();}
 void commitIfReady(){finishTimer.stop();if(!isFinished()&&model.solved()){reset.setEnabled(false);solve();}}
 void release(){if(active<0||isFinished())return;int n=active;boolean matched=model.release(n);status=matched?new String[]{"축 길이 일치 / 보정값 −4","접점 간격 일치 / 보정값 +6","수신 시각 일치 / 보정값 −0.3초"}[n]:"기준선과 아직 차이가 있습니다. 다시 조정하세요.";active=-1;if(model.solved()){status="진단 완료 / 장치 보정 기록 작성";reset.setEnabled(false);finishTimer.restart();}board.repaint();}
 @Override protected void skipStage(){if(isFinished())return;cancelDrag();for(int i=0;i<3;i++){model.moveTo(i,timeescape.puzzle.DeviceDiagnosticPuzzle.target(i));model.release(i);}commitIfReady();}
 @Override public void removeNotify(){finishTimer.stop();cancelDrag();super.removeNotify();}
 final class Board extends JPanel {
  final Color cyan=new Color(100,221,231),gold=new Color(207,163,88),ink=new Color(59,48,33);
  Board(){setBackground(PuzzleWorkspace.BACK);MouseAdapter a=new MouseAdapter(){
   public void mousePressed(MouseEvent e){if(!SwingUtilities.isLeftMouseButton(e)||isFinished()||model.solved())return;requestFocusInWindow();Point p=logical(e.getPoint());if(p==null)return;
    for(int i=0;i<2;i++){int y=i==0?104:295;if(!model.aligned(i)&&Math.abs(p.x-model.position(i))<=13&&Math.abs(p.y-y)<=22){active=i;dragStart=model.position(i);grabOffset=p.x-model.position(i);break;}}
    if(active<0&&!model.aligned(2)&&p.x>=257&&p.x<=724&&Math.abs(p.y-waveY(p.x,model.position(2)))<=11){active=2;dragStart=model.position(2);grabOffset=p.x-model.position(2);}
   }
   public void mouseDragged(MouseEvent e){if(active<0||isFinished())return;Point p=logical(e.getPoint());model.moveTo(active,p.x-grabOffset);repaint();}
   public void mouseReleased(MouseEvent e){if(!SwingUtilities.isLeftMouseButton(e))return;if(!contains(e.getPoint()))cancelDrag();else release();}
  };addMouseListener(a);addMouseMotionListener(a);setFocusable(true);addFocusListener(new FocusAdapter(){public void focusLost(FocusEvent e){cancelDrag();}});}
  double scale(){return Math.min(getWidth()/1220.0,getHeight()/660.0);}
  Point logical(Point p){double s=scale();return s<=0?null:new Point((int)((p.x-(getWidth()-1220*s)/2)/s),(int)((p.y-(getHeight()-660*s)/2)/s));}
  Point screen(int x,int y){double s=scale();return new Point((int)((getWidth()-1220*s)/2+x*s),(int)((getHeight()-660*s)/2+y*s));}
  void rule(Graphics2D g,int x,int y1,int y2){g.setColor(gold);g.setStroke(new BasicStroke(2,0,0,10,new float[]{5,4},0));g.drawLine(x,y1,x,y2);g.setStroke(new BasicStroke(1));}
  void edge(Graphics2D g,int x,int y,boolean done){g.setColor(done?new Color(102,206,133):cyan);g.setStroke(new BasicStroke(4,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.drawLine(x,y-19,x,y+19);g.setStroke(new BasicStroke(1));}
  void card(Graphics2D g,int x,int y,int w,int h){g.setColor(new Color(21,36,43));g.fillRoundRect(x,y,w,h,7,7);g.setColor(PuzzleWorkspace.LINE);g.drawRoundRect(x,y,w,h,7,7);}
  protected void paintComponent(Graphics raw){super.paintComponent(raw);Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);double s=scale();if(s<=0){g.dispose();return;}g.translate((getWidth()-1220*s)/2,(getHeight()-660*s)/2);g.scale(s,s);
   g.drawImage(Art.IMAGE,24,18,728,485,null);text(g,"코어 결합부 / 실측 윤곽 대조",45,51,20,ink);
   // Both dimension corrections use 8 logical pixels per one unit.
   // Sheet dimensions: long upper overall arrow, short lower central dimension arrow.
   // The initial cyan span coincides with each complete printed dimension arrow.
   rule(g,timeescape.puzzle.DeviceDiagnosticPuzzle.target(0),83,125);rule(g,timeescape.puzzle.DeviceDiagnosticPuzzle.target(1),274,316);
   Color matched=new Color(102,206,133);
   g.setColor(model.aligned(0)?new Color(90,195,119,45):new Color(65,190,205,35));g.fillRect(118,100,model.position(0)-118,8);g.setColor(model.aligned(0)?matched:cyan);g.setStroke(new BasicStroke(2.5f));g.drawLine(118,104,model.position(0),104);g.drawLine(118,98,118,110);edge(g,model.position(0),104,model.aligned(0));
   g.setColor(model.aligned(1)?new Color(90,195,119,45):new Color(70,195,210,35));g.fillRect(326,291,model.position(1)-326,8);g.setColor(model.aligned(1)?matched:cyan);g.setStroke(new BasicStroke(2.5f));g.drawLine(326,295,model.position(1),295);g.drawLine(326,289,326,301);edge(g,model.position(1),295,model.aligned(1));
   label(g,"축 길이",String.format(java.util.Locale.ROOT,"%.1f",value(0)),58,430,model.aligned(0));label(g,"접점 간격",String.format(java.util.Locale.ROOT,"%.1f",value(1)),295,430,model.aligned(1));
   text(g,"화살표 전체 길이에서 시작 / 끝선을 옮겨 보정",45,487,14,ink);
   card(g,24,519,728,117);text(g,"신호 시각 대조",42,546,17,LabTheme.TEXT);
   for(int x=250;x<725;x+=30){g.setColor(new Color(42,62,67));g.drawLine(x,553,x,618);}wave(g,timeescape.puzzle.DeviceDiagnosticPuzzle.target(2),gold,0);wave(g,model.position(2),model.aligned(2)?new Color(102,206,133):cyan,0);
   text(g,String.format(java.util.Locale.ROOT,"수신 %.1f초",3.4+(model.position(2)-timeescape.puzzle.DeviceDiagnosticPuzzle.target(2))/150.0),42,587,20,model.aligned(2)?LabTheme.GREEN:cyan);text(g,"청록색 파형을 잡아 이동",42,616,14,LabTheme.MUTED);
   card(g,776,18,420,205);text(g,"확보한 자료",798,51,20,LabTheme.GOLD);text(g,"설계도",798,89,16,LabTheme.MUTED);text(g,"축 기준 42 / 접점 기준 68",916,89,16,LabTheme.TEXT);text(g,"USB 로그",798,128,16,LabTheme.MUTED);text(g,"실측 46 / 62 / 수신 3.7초",916,128,16,LabTheme.TEXT);text(g,"시계 기록",798,167,16,LabTheme.MUTED);text(g,"정상 수신 시각 3.4초",916,167,16,LabTheme.TEXT);text(g,"현재 안전 출력 80 / 전 시간대 요구 출력 100",798,202,15,LabTheme.MUTED);
   card(g,776,240,420,396);text(g,model.solved()?"진단 결과":"보정 기록",798,278,20,LabTheme.TEXT);
   String[] names={"축 길이","접점 간격","수신 시각"},changes={"−4","+6","−0.3초"};
   for(int i=0;i<3;i++){int yy=322+i*47;text(g,names[i],798,yy,17,LabTheme.MUTED);text(g,model.aligned(i)?"일치   "+changes[i]:(i<2?String.format(java.util.Locale.ROOT,"보정 %+.1f",value(i)-(i==0?46:62)):"비교 중"),1005,yy,18,model.aligned(i)?LabTheme.GREEN:LabTheme.TEXT);}
   g.setColor(PuzzleWorkspace.LINE);g.drawLine(798,438,1173,438);
   if(model.solved()){text(g,"보정된 좌표로 제한 이동 예상",798,474,18,LabTheme.GOLD);text(g,"보정하면 이동 손실을 줄일 수 있을 것이다.",798,512,17,LabTheme.TEXT);text(g,"특정 좌표로는 이동할 수 있을 것이다.",798,542,17,LabTheme.TEXT);text(g,"전 시간대 안정 운용에는 코어가 필요하다.",798,572,17,LabTheme.TEXT);text(g,"장치 보정 기록 작성 중",798,614,15,LabTheme.GREEN);}else{text(g,"두 치수선은 같은 보정 눈금을 사용합니다.",798,482,16,LabTheme.TEXT);text(g,"자료의 기준값을 보고 길이를 보정하세요.",798,516,16,LabTheme.MUTED);text(g,"기계 오차와 동력 한계를 따로 확인합니다.",798,608,14,LabTheme.MUTED);}
   text(g,status,28,655,14,LabTheme.MUTED);
   g.dispose();
  }
  void label(Graphics2D g,String name,String value,int x,int y,boolean good){g.setColor(new Color(35,43,42,235));g.fillRoundRect(x,y,214,37,5,5);text(g,name,x+12,y+25,16,LabTheme.TEXT);text(g,value+(good?"  일치":""),x+98,y+25,17,good?LabTheme.GREEN:cyan);}
  double waveY(double px,int anchor){double y=594;double[] centers={-181,-108,-24,58,142};double[] amplitudes={19,35,24,41,28};double[] widths={22,20,28,18,24};for(int i=0;i<centers.length;i++){double d=Math.abs(px-anchor-centers[i]);if(d<widths[i])y-=amplitudes[i]*(1-d/widths[i]);}return y;}
  void wave(Graphics2D g,int x,Color color,int delta){g.setColor(color);g.setStroke(new BasicStroke(2.3f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));Path2D p=new Path2D.Double();for(int px=257;px<=724;px++){double y=waveY(px,x);if(px==257)p.moveTo(px,y);else p.lineTo(px,y);}g.draw(p);}

 }
}
