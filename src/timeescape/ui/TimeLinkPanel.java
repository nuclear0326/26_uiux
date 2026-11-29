package timeescape.ui;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import java.awt.event.*;
import timeescape.puzzle.TimeLinkPuzzle;

/** Shared game host, local reversible drag state, single completion callback. */
public final class TimeLinkPanel extends RepairPuzzlePanel {
 static final BufferedImage metal=ModuleHousing.image();
 final TimeLinkPuzzle model=new TimeLinkPuzzle();
 final Board board=new Board();
 final JButton reference=new JButton("설계도 보기"),reset=new JButton("초기화"),check=new JButton("연결 검사");
 boolean showingReference,accepted;int dragging;double dragX,dragY;
 String message="송신과 회수 주소를 복원하면 세 시간대의 경로가 연결됩니다.";
 public TimeLinkPanel(Runnable solved,Runnable close){super(solved,close);
  setLayout(new BorderLayout(0,12));add(PuzzleWorkspace.header("시간 연결 복구","미래 / 중앙 코어 제어 장치",this::closePuzzle),BorderLayout.NORTH);
  JPanel actions=PuzzleWorkspace.buttons(reference,reset,check);actions.setPreferredSize(new Dimension(330,42));
  add(PuzzleWorkspace.surface(board,"설계도의 주소 규약에 맞춰\n세 시간대의 연결을 복구하세요.","주소칩을 슬롯으로 드래그하세요.\n배치한 칩도 다시 옮길 수 있습니다.",actions),BorderLayout.CENTER);
  JPanel surface=(JPanel)((BorderLayout)getLayout()).getLayoutComponent(BorderLayout.CENTER);
  JPanel strip=(JPanel)((BorderLayout)surface.getLayout()).getLayoutComponent(BorderLayout.SOUTH);
  for(int i=0;i<2;i++){Component section=strip.getComponent(i);section.setPreferredSize(new Dimension(i==0?180:195,section.getPreferredSize().height));}
  reference.addActionListener(e->{if(isFinished())return;dragging=0;showingReference=!showingReference;reference.setText(showingReference?"설계도 닫기":"설계도 보기");reset.setEnabled(!showingReference);check.setEnabled(!showingReference);board.repaint();});
  reset.addActionListener(e->{if(isFinished()||showingReference)return;dragging=0;model.reset();message="주소칩을 다시 배치하세요.";board.repaint();});
  check.addActionListener(e->{if(isFinished()||showingReference||dragging!=0)return;if(model.correct()){accepted=true;message="시간 연결 복구 완료. 최종 파동 동기화가 열렸습니다.";board.repaint();solve();}else{message="설계도의 주소 규약과 일치하지 않습니다. 배치를 다시 확인하세요.";board.repaint();}});
  getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE,0),"link-escape");getActionMap().put("link-escape",new AbstractAction(){public void actionPerformed(ActionEvent e){if(isFinished())return;if(dragging!=0){dragging=0;board.repaint();}else if(showingReference)reference.doClick(0);else closePuzzle();}});
 }
 @Override protected void skipStage(){if(!showingReference){dragging=0;accepted=true;solve();}}
 static Rectangle slotRect(int i){return new Rectangle(182+(i/2)*380,160+(i%2)*108,160,79);}
 static int trayIndex(int chip){int[] order={4,1,6,3,5,2};for(int i=0;i<6;i++)if(order[i]==chip)return i;throw new IllegalArgumentException();}
 static Rectangle trayRect(int chip){return new Rectangle(74+trayIndex(chip)*180,532,150,74);}

 static final Color TEXT=new Color(233,230,213),MUTED=new Color(158,176,178),CYAN=new Color(96,209,220),GOLD=new Color(206,163,87);
 static void text(Graphics2D g,String t,int x,int y,int sz,Color c){g.setFont(GameFonts.body(sz));g.setColor(c);g.drawString(t,x,y);}
 static void centered(Graphics2D g,String t,int x,int y,int size,Color c){g.setFont(GameFonts.body(size));g.setColor(c);g.drawString(t,x-g.getFontMetrics().stringWidth(t)/2,y);}
 static void chip(Graphics2D g,int x,int y,int number){
  g.setColor(new Color(0,0,0,130));g.fillRoundRect(x+3,y+5,150,72,7,7);
  g.drawImage(metal,x,y,150,70,null);
  g.setColor(new Color(15,22,25,140));g.fillRoundRect(x+21,y+14,107,42,4,4);
  for(int i=0;i<6;i++){g.setColor(new Color(170,140,88));g.fillRect(x+30+i*16,y+66,8,8);}
  g.setFont(GameFonts.button(29));String s=String.format("%02d",number);g.setColor(TEXT);g.drawString(s,x+75-g.getFontMetrics().stringWidth(s)/2,y+45);
 }
 final class Board extends JPanel {
  Board(){setFocusable(true);MouseAdapter input=new MouseAdapter(){
   public void mousePressed(MouseEvent e){if(isFinished()||showingReference||!SwingUtilities.isLeftMouseButton(e))return;Point2D p=logical(e.getPoint());dragging=0;for(int n=1;n<=6;n++){int slot=model.slotOf(n);if((slot<0?trayRect(n):slotRect(slot)).contains(p)){dragging=n;dragX=p.getX();dragY=p.getY();requestFocusInWindow();break;}}repaint();}
   public void mouseDragged(MouseEvent e){if(isFinished()||showingReference||dragging==0)return;Point2D p=logical(e.getPoint());dragX=p.getX();dragY=p.getY();repaint();}
   public void mouseReleased(MouseEvent e){if(dragging==0)return;int chip=dragging;dragging=0;if(!isFinished()&&!showingReference&&SwingUtilities.isLeftMouseButton(e)){Point2D p=logical(e.getPoint());for(int i=0;i<6;i++)if(slotRect(i).contains(p)){model.place(chip,i);repaint();return;}if(new Rectangle(38,481,1144,141).contains(p))model.place(chip,-1);}repaint();}
  };addMouseListener(input);addMouseMotionListener(input);addFocusListener(new FocusAdapter(){public void focusLost(FocusEvent e){dragging=0;repaint();}});}
  double scale(){return Math.min(getWidth()/1220.,getHeight()/660.);}
  Point2D logical(Point p){double s=scale();return new Point2D.Double((p.x-(getWidth()-1220*s)/2)/s,(p.y-(getHeight()-660*s)/2)/s);}
  Point screen(double x,double y){double s=scale();return new Point((int)Math.round((getWidth()-1220*s)/2+x*s),(int)Math.round((getHeight()-660*s)/2+y*s));}

  protected void paintComponent(Graphics raw){super.paintComponent(raw);Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);double s=Math.min(getWidth()/1220.,getHeight()/660.);g.translate((getWidth()-1220*s)/2,(getHeight()-660*s)/2);g.scale(s,s);
   text(g,"주소칩 "+model.count()+" / 6 장착",32,37,17,MUTED);text(g,accepted?"시간 연결 복구 완료":"시간 경로 연결 대기",996,37,17,GOLD);
   g.setColor(accepted?new Color(82,163,140):new Color(29,41,46));g.setStroke(new BasicStroke(10));g.drawLine(223,409,995,409);for(int cx:new int[]{224,604,984})g.drawLine(cx,365,cx,409);
   String[] eras={"과거","현재","미래"};
   for(int i=0;i<3;i++){
    int x=74+i*380;g.setColor(new Color(0,0,0,80));g.fillRoundRect(x+3,76,303,305,10,10);g.drawImage(metal,x,68,300,310,null);
    g.setColor(new Color(5,16,22,80));g.fillRoundRect(x+15,83,270,280,7,7);
    g.setFont(GameFonts.title(27));g.setColor(TEXT);g.drawString(eras[i],x+150-g.getFontMetrics().stringWidth(eras[i])/2,121);
    for(int r=0;r<2;r++){
     int yy=160+r*108;text(g,r==0?"송신":"회수",x+27,yy+40,20,MUTED);
     g.setColor(new Color(6,12,15));g.fillRoundRect(x+108,yy,160,79,7,7);g.setColor(new Color(87,94,89));g.drawRoundRect(x+108,yy,160,79,7,7);
     g.setColor(new Color(0,0,0,150));g.fillRoundRect(x+113,yy+5,150,8,3,3);
     g.setColor(new Color(56,66,67));g.fillRect(x+120,yy+57,136,5);
     for(int n=0;n<6;n++){g.setColor(new Color(115,105,82));g.fillRect(x+135+n*18,yy+64,8,7);}
     int value=model.at(i*2+r);
     if(value!=0&&value!=dragging){Graphics2D seated=(Graphics2D)g.create();seated.translate(x+113,yy+5);seated.scale(.96,.90);chip(seated,0,0,value);seated.dispose();}else centered(g,"칩을 끼우세요",x+188,yy+39,15,new Color(104,120,125));
    }
   }
   centered(g,message,610,449,17,MUTED);
   g.setColor(new Color(11,21,27));g.fillRoundRect(38,481,1144,141,8,8);g.setColor(PuzzleWorkspace.LINE);g.drawRoundRect(38,481,1144,141,8,8);text(g,"주소칩",62,508,16,CYAN);
   int[] numbers={4,1,6,3,5,2};for(int i=0;i<6;i++)if(model.slotOf(numbers[i])<0&&dragging!=numbers[i])chip(g,74+i*180,532,numbers[i]);
   if(dragging!=0)chip(g,(int)dragX-75,(int)dragY-35,dragging);
   if(showingReference)paintReference(g);g.dispose();
  }
  void paintReference(Graphics2D g){
   g.setColor(new Color(2,9,13,220));g.fillRect(0,0,1220,660);
   g.setColor(new Color(29,39,42));g.fillRoundRect(175,75,870,500,10,10);g.setStroke(new BasicStroke(2));g.setColor(GOLD);g.drawRoundRect(175,75,870,500,10,10);
   g.setFont(GameFonts.title(27));g.setColor(TEXT);g.drawString("코어 설계도 / 시간 주소 규약",216,128);
   text(g,"주소칩 01~06은 각각 한 번만 사용합니다.",216,174,19,MUTED);g.setColor(PuzzleWorkspace.LINE);g.drawLine(216,200,1002,200);
   String[] rules={"각 시간대의 송신 주소는 회수 주소보다 작다.","현재 송신에는 가장 낮은 주소를 사용한다.","과거 송신, 현재 회수, 미래 송신은 차례로 1씩 커진다.","미래 회수 주소는 과거 회수 주소의 바로 다음이다."};
   for(int i=0;i<4;i++){int y=252+i*63;g.setColor(GOLD);g.drawLine(216,y-7,230,y-7);text(g,rules[i],246,y,21,TEXT);}
   text(g,"닫아도 칩 배치는 유지됩니다. 정답은 연결 검사에서 확인합니다.",216,537,17,MUTED);
  }
 }
}
