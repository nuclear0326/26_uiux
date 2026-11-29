package timeescape.ui;

import java.awt.*;
import java.awt.event.*;
import timeescape.puzzle.FutureLadderPuzzle;
import timeescape.puzzle.FutureAssemblyPuzzle;
import javax.swing.*;

/** New future-era minigames; the existing 16-output puzzle is launched unchanged elsewhere. */
final class FuturePuzzlePanel extends RepairPuzzlePanel {
    private final String id;
    private final JPanel content=new JPanel(new BorderLayout(12,12));
    final FutureLadderPuzzle ladderModel=new FutureLadderPuzzle();
    FutureLadderBoard ladderBoard;
    private FutureLadderPuzzle.Route fallingRoute;
    private long fallStarted;
    private static final double UNITS_PER_SECOND=3.2;
    private Timer fallTimer;
    final FutureAssemblyPuzzle assemblyModel;
    FutureAssemblyBoard assemblyBoard;

    FuturePuzzlePanel(String id,Runnable solved,Runnable close){
        super(solved,close);if(!id.equals("PZ024")&&!id.equals("PZ025"))throw new IllegalArgumentException("Use fullscreen ending host");this.id=id;assemblyModel=id.equals("PZ025")?new FutureAssemblyPuzzle():null;resetState();content.setOpaque(false);buildContent();
        JButton reset=LabTheme.button("초기화");reset.setName("future-reset");
        reset.addActionListener(e->{if(isFinished())return;stopFall();resetState();buildContent();status.setText("배치를 다시 시작합니다.");});
        action.setName("future-action");action.setText(id.equals("PZ024")?"코어 낙하":"작동 확인");
        action.addActionListener(e->{if(isFinished())return;if(id.equals("PZ024"))dropCore();else checkAssembly();});
        buildCircuit(reset);
    }
    @Override protected void skipStage(){finish();}
    private static String title(String id){return switch(id){case "PZ024"->"시간 코어 사다리";case "PZ025"->"핵심 부품 결합";default->"시간 잔상 장착";};}
    private void resetState(){ladderModel.reset();fallingRoute=null;action.setEnabled(true);if(assemblyModel!=null)assemblyModel.reset();}
    private void buildContent(){if(assemblyBoard!=null)assemblyBoard.deactivate();content.removeAll();
        if(id.equals("PZ024")){
            ladderBoard=new FutureLadderBoard(ladderModel,()->isFinished()||fallingRoute!=null,status::setText);
            content.add(ladderBoard,BorderLayout.CENTER);
        }else if(id.equals("PZ025")){
            assemblyBoard=new FutureAssemblyBoard(assemblyModel,this::isFinished,()->status.setText(" "));
            content.add(assemblyBoard,BorderLayout.CENTER);
        }
        content.revalidate();content.repaint();}
    private void checkAssembly(){
        if(assemblyModel.solved()){status.setText("모든 모듈이 연결되었습니다. 핵심 부품 결합을 완료합니다.");finish();}
        else status.setText("모든 접점을 맞추고, 바깥으로 열린 접점 없이 하나로 연결하세요.");
    }
    private void dropCore(){
        if(isFinished()||fallingRoute!=null)return;
        fallingRoute=ladderModel.route();fallStarted=System.nanoTime();action.setEnabled(false);
        ladderBoard.showEnergy(fallingRoute,0);status.setText("파란 에너지가 연결 경로를 따라 이동합니다.");
        fallTimer=new Timer(16,e->advanceFall((System.nanoTime()-fallStarted)/1_000_000_000.0));
        fallTimer.setCoalesce(true);fallTimer.start();
    }
    /** Elapsed-time animation is independent of frame rate; also permits offscreen verification. */
    void advanceFall(double seconds){
        if(isFinished()){stopFall();return;}
        if(fallingRoute==null)return;
        double distance=Math.max(0,seconds)*UNITS_PER_SECOND;
        ladderBoard.showEnergy(fallingRoute,Math.min(distance,fallingRoute.length()));
        if(distance<fallingRoute.length())return;
        int receiver=fallingRoute.receiver();stopFall();
        if(receiver==FutureLadderPuzzle.TARGET){status.setText("목표 수신부 3에 도착했습니다. 시간 안정화 부품을 획득했습니다.");finish();}
        else {action.setEnabled(true);status.setText("수신부 "+(receiver+1)+"에 도착했습니다. 사다리 배치를 다시 조정하세요.");}
    }
    private void stopFall(){if(fallTimer!=null){fallTimer.stop();fallTimer=null;}fallingRoute=null;}
    private void closeFuture(){stopFall();closePuzzle();}
    private void buildCircuit(JButton reset){
        boolean assembly=id.equals("PZ025");
        JPanel header=PuzzleChrome.header(title(id),"미래 / 시간 장치 안정화","",this::closeFuture);
        header.remove(((BorderLayout)header.getLayout()).getLayoutComponent(BorderLayout.CENTER));add(header,BorderLayout.NORTH);add(content,BorderLayout.CENTER);
        JButton close=new JButton("조사 종료");close.addActionListener(e->closeFuture());
        JPanel buttons=new JPanel(new GridLayout(1,3,8,0));buttons.setOpaque(false);
        for(JButton b:new JButton[]{reset,action,close}){PuzzleChrome.styleButton(b);buttons.add(b);}
        JPanel strip=new JPanel(new GridBagLayout());strip.setOpaque(false);strip.setName(assembly?"assembly-support":"ladder-support");
        strip.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1,0,1,0,new Color(111,93,60)),BorderFactory.createEmptyBorder(12,10,12,10)));
        GridBagConstraints c=new GridBagConstraints();c.gridy=0;c.fill=GridBagConstraints.BOTH;c.weighty=1;c.gridx=0;c.weightx=.32;
        strip.add(circuitHelp("목표",assembly?"모든 모듈의 접점을\n하나로 연결하세요.":"코어를 수신부 3으로\n보내세요."),c);
        c.gridx=1;c.weightx=.40;c.insets=new Insets(0,12,0,12);
        strip.add(circuitHelp("조작 안내",assembly?"모듈 클릭으로 90° 회전":"빈 줄 클릭으로 배치\n다시 클릭하면 제거\n고정 사다리 변경 불가"),c);
        c.gridx=2;c.weightx=0;c.insets=new Insets(0,0,0,0);c.fill=GridBagConstraints.HORIZONTAL;strip.add(buttons,c);
        JPanel footer=new JPanel(new BorderLayout(0,7));footer.setOpaque(false);strip.setPreferredSize(new Dimension(850,assembly?92:116));footer.add(strip,BorderLayout.CENTER);
        status.setFont(GameFonts.body(14));status.setForeground(LabTheme.TEXT);footer.add(status,BorderLayout.NORTH);
        JLabel note=new JLabel("미완료 상태에서 나가면 이 퍼즐은 처음부터 시작합니다.",SwingConstants.CENTER);note.setFont(GameFonts.body(14));note.setForeground(LabTheme.MUTED);footer.add(note,BorderLayout.SOUTH);add(footer,BorderLayout.SOUTH);
    }
    private JPanel circuitHelp(String heading,String text){
        JPanel p=new JPanel(new BorderLayout(0,7));p.setOpaque(false);p.setPreferredSize(new Dimension(215,83));p.setMinimumSize(new Dimension(100,70));
        JLabel title=new JLabel(heading);title.setFont(GameFonts.button(17));title.setForeground(LabTheme.GOLD);p.add(title,BorderLayout.NORTH);
        JTextArea body=new JTextArea(text);body.setFont(GameFonts.body(14));body.setForeground(LabTheme.TEXT);body.setOpaque(false);body.setEditable(false);body.setFocusable(false);body.setLineWrap(true);body.setWrapStyleWord(true);p.add(body,BorderLayout.CENTER);return p;
    }
    private void finish(){stopFall();solve();}
    @Override public void removeNotify(){stopFall();super.removeNotify();}

}
