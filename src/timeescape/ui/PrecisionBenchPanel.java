package timeescape.ui;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import javax.swing.*;
import timeescape.puzzle.*;

/** Two puzzles share the same object and one-shot completion path, not repair state. */
public final class PrecisionBenchPanel extends RepairPuzzlePanel {
 final PrecisionBenchPuzzle model=new PrecisionBenchPuzzle();
 final SpareTuningPuzzle tuningModel=new SpareTuningPuzzle();
 final boolean tuning;
 final Board board=new Board();
 final PrecisionLeakBoard leakBoard;
 final JButton reset=new JButton("초기화"),back=new JButton("장비로 돌아가기");
 final JSlider[] sliders={new JSlider(0,100,20),new JSlider(0,100,36)};
 String message="두 치수를 조정 기준에 맞춘 뒤 완료하세요.";
 public static PrecisionBenchPanel repair(Runnable solved,Runnable close){return new PrecisionBenchPanel(false,solved,close);}
 public static PrecisionBenchPanel tuning(Runnable solved,Runnable close){return new PrecisionBenchPanel(true,solved,close);}
 private PrecisionBenchPanel(boolean tuning,Runnable solved,Runnable close){
  super(solved,close);this.tuning=tuning;leakBoard=tuning?null:new PrecisionLeakBoard(model,this::isFinished,this::refresh);setLayout(new BorderLayout(0,16));
  add(PuzzleWorkspace.header(tuning?"대체 부품 정밀 조정":"정밀 조정대 수리","과거 / 연구실 정밀 조정대",this::closeBench),BorderLayout.NORTH);
  JPanel actions=new JPanel(new BorderLayout(0,12));actions.setOpaque(false);status.setFont(GameFonts.body(15));actions.add(status,BorderLayout.NORTH);actions.add(PuzzleWorkspace.buttons(reset,action),BorderLayout.SOUTH);
  reset.addActionListener(e->{if(isFinished())return;if(!tuning&&model.selected()>=0){back.doClick(0);return;}model.reset();tuningModel.reset();for(int i=0;i<2;i++)sliders[i].setValue(tuningModel.value(i));if(leakBoard!=null){leakBoard.cancelDrag();leakBoard.message="손잡이를 아래로 드래그한 뒤 놓아 누출을 확인하세요.";}message="초기 상태로 되돌렸습니다.";refresh();});
  back.addActionListener(e->{if(isFinished()||tuning)return;leakBoard.cancelDrag();model.closeInspection();leakBoard.message="펌프로 다시 가압해 밀봉 상태를 확인하세요.";refresh();});
  action.addActionListener(e->confirm());
  JPanel area=new JPanel(new BorderLayout());area.setOpaque(false);area.add(tuning?board:leakBoard);
  if(tuning){JPanel controls=new JPanel(new GridLayout(1,2,24,0));controls.setOpaque(false);controls.setBorder(BorderFactory.createEmptyBorder(4,35,18,35));for(int i=0;i<2;i++){final int axis=i;JPanel col=new JPanel(new BorderLayout(0,7));col.setOpaque(false);JLabel label=new JLabel(i==0?"축 길이 / 기준 42":"접점 간격 / 기준 68");label.setForeground(LabTheme.TEXT);label.setFont(GameFonts.button(16));col.add(label,BorderLayout.NORTH);JSlider slider=sliders[i];slider.setName("bench-axis-"+i);slider.setOpaque(false);slider.setForeground(LabTheme.GOLD);slider.setMajorTickSpacing(10);slider.setPaintTicks(true);slider.addChangeListener(e->{if(isFinished())return;tuningModel.set(axis,slider.getValue());refresh();});col.add(slider);controls.add(col);}area.add(controls,BorderLayout.SOUTH);}
  add(PuzzleWorkspace.surface(area,tuning?"두 치수를 기준에 맞춰\n대체 부품을 조정하세요.":"새는 연결부 세 곳을 밀봉해\n압력을 유지하세요.",tuning?"슬라이더로 치수를 조절하세요.\n두 값이 기준 ±2 안이면 확인합니다.":"손잡이를 당겨 가압하세요.\n패킹을 홈으로 끌어 넣으세요.\n다시 가압해 밀봉을 확인하세요.",actions),BorderLayout.CENTER);
  getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke("ESCAPE"),"bench-close");getActionMap().put("bench-close",new AbstractAction(){public void actionPerformed(ActionEvent e){if(!tuning&&(leakBoard.dragging>=0||leakBoard.pumping)){leakBoard.cancelDrag();return;}if(!tuning&&model.selected()>=0){back.doClick(0);return;}closeBench();}});refresh();
 }
 private void closeBench(){if(leakBoard!=null)leakBoard.stop();closePuzzle();}
 void confirm(){if(isFinished())return;if(tuning){if(tuningModel.solved())finish();else{message="두 치수를 기준에 맞춰주세요.";refresh();}}else if(model.selected()>=0){back.doClick(0);}else if(model.ready())finish();}
 private void finish(){reset.setEnabled(false);back.setEnabled(false);action.setEnabled(false);for(JSlider s:sliders)s.setEnabled(false);if(leakBoard!=null)leakBoard.stop();solve();}
 void refresh(){
  boolean inside=!tuning&&model.selected()>=0;
  status.setText(tuning?"축 "+tuningModel.value(0)+" / 간격 "+tuningModel.value(1):inside?"연결부 "+(model.selected()+1)+" / 패킹 장착":"밀봉 "+model.sealedCount()+" / 3"+(model.ready()?"   압력 유지 확인":model.testing()?"   압력 확인 중":""));
  status.setForeground((tuning?tuningModel.solved():model.ready())?LabTheme.GREEN:LabTheme.TEXT);
  reset.setText(inside?"돌아가기":"초기화");action.setText(tuning?"조정 완료":inside?"장착 확인":"수리 완료");
  action.setEnabled(!isFinished()&&(tuning?tuningModel.solved():inside?model.fitted(model.selected())>=0:model.ready()));
  if(leakBoard!=null)leakBoard.repaint();board.repaint();revalidate();
 }
 @Override protected void skipStage(){if(tuning){for(int i=0;i<2;i++)sliders[i].setValue(tuningModel.target(i));confirm();}else{model.closeInspection();model.reset();model.pump();for(int i=0;i<3;i++){model.inspect(i);model.install(new int[]{1,3,4}[i]);model.closeInspection();}model.pump();model.advance(PrecisionBenchPuzzle.HOLD_SECONDS);confirm();}}
    final class Board extends JPanel {
        Board(){setBackground(PuzzleWorkspace.BACK);setName("precision-bench-board");}
        double scale(){return Math.min(getWidth()/1040.0,getHeight()/535.0);}
        Point2D logical(Point p){double s=scale();return s<=0?null:new Point2D.Double((p.x-(getWidth()-1040*s)/2)/s,(p.y-(getHeight()-535*s)/2)/s);}
        Point screen(double x,double y){double s=scale();return new Point((int)((getWidth()-1040*s)/2+x*s),(int)((getHeight()-535*s)/2+y*s));}
        @Override protected void paintComponent(Graphics raw){super.paintComponent(raw);Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);double s=scale();if(s<=0){g.dispose();return;}g.translate((getWidth()-1040*s)/2,(getHeight()-535*s)/2);g.scale(s,s);
            text(g,tuning?"정밀 조정대 / 부품 치수 조정":"정밀 조정대 / 고정 압력 점검",36,30,16,LabTheme.MUTED);
            PrecisionBenchArt.paint(g,tuningModel.value(0)*.03,tuningModel.value(1)*.03,tuning,-1);
            String[] labels={"수동 펌프","연결부 패킹","역류 방지 밸브","고정 장치"};int[] xs={156,264,370,550};for(int i=0;i<4;i++){g.setFont(GameFonts.button(15));g.setColor(LabTheme.TEXT);LabTheme.center(g,labels[i],xs[i],485);}
            text(g,message,36,522,15,LabTheme.MUTED);records(g);g.dispose();}
        void records(Graphics2D g){int x=676,y=56,w=328;g.setColor(new Color(20,35,42));g.fillRoundRect(x,y,w,435,8,8);g.setColor(PuzzleWorkspace.LINE);g.drawRoundRect(x,y,w,435,8,8);text(g,tuning?"정밀 조정 기준":"검사 기록",x+22,y+32,19,LabTheme.TEXT);g.drawLine(x+20,y+47,x+w-20,y+47);
            if(tuning){String[] lines={"장치 보정 기록 / 치수 기준","축 길이       42 ± 2","접점 간격   68 ± 2","현재 축 길이       "+tuningModel.value(0),"현재 접점 간격   "+tuningModel.value(1),"두 치수를 모두 맞추세요.","완료 시 조정된 부품으로 교체됩니다."};for(int i=0;i<lines.length;i++)text(g,lines[i],x+22,y+84+i*42,16,i<3?LabTheme.GOLD:LabTheme.TEXT);return;}

        }
    }
    static void text(Graphics2D g,String text,int x,int y,int size,Color color){g.setFont(GameFonts.body(size));g.setColor(color);g.drawString(text,x,y);}
}



