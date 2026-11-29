package timeescape.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Line2D;
import java.awt.image.BufferedImage;
import javax.swing.*;
import timeescape.puzzle.ClockFocusPuzzle;

/** Drag input changes only the local clock. PuzzleRunner still owns rewards and persistence. */
public final class ClockFocusPanel extends RepairPuzzlePanel {
    final ClockFocusPuzzle model=new ClockFocusPuzzle();
    final Dial dial=new Dial();
    private final JLabel reading=new JLabel("설정 시각 12:00",SwingConstants.CENTER);
    final JButton reset=new JButton("초기화");
    final JPanel content=new JPanel(new BorderLayout(12,12));
    final ClockJournalOverlay journal=new ClockJournalOverlay(this::closeJournal);
    final JButton journalButton=new JButton("연구 일지 보기");
    private final java.util.IdentityHashMap<Component,Boolean> enabledBefore=new java.util.IdentityHashMap<>();
    private Component previousFocus;

    public ClockFocusPanel(Runnable solved,Runnable close){
        super(solved,close);setLayout(new BorderLayout());setBorder(BorderFactory.createEmptyBorder());PuzzleChrome.decorate(content);
        JLayeredPane layers=new JLayeredPane(){public void doLayout(){content.setBounds(0,0,getWidth(),getHeight());journal.setBounds(0,0,getWidth(),getHeight());journal.doLayout();}};
        layers.add(content,Integer.valueOf(0));layers.add(journal,Integer.valueOf(1));add(layers,BorderLayout.CENTER);
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke("ESCAPE"),"clock-close");
        getActionMap().put("clock-close",new AbstractAction(){public void actionPerformed(ActionEvent e){if(journal.isVisible())closeJournal();else if(dial.drag!=null)dial.cancelDrag();else closeClock();}});
        JPanel header=PuzzleChrome.header("시계 초점","현재 / 연구실 시계 잠금장치","",this::closeClock);
        header.remove(((BorderLayout)header.getLayout()).getLayoutComponent(BorderLayout.CENTER));
        content.add(header,BorderLayout.NORTH);
        JPanel board=new JPanel(new BorderLayout(0,4));board.setOpaque(false);
        reading.setName("clock-reading");reading.setFont(GameFonts.title(26));reading.setForeground(LabTheme.TEXT);reading.setPreferredSize(new Dimension(300,43));
        board.add(dial,BorderLayout.CENTER);board.add(reading,BorderLayout.SOUTH);content.add(board,BorderLayout.CENTER);
        action.setText("시각 확인");action.setName("clock-confirm");action.addActionListener(e->verify());
        reset.setName("clock-reset");reset.addActionListener(e->{if(!isFinished()&&!journal.isVisible()){dial.cancelDrag();model.setHour(12);model.setMinute(0);status.setText(" ");refresh();}});
        JButton exit=new JButton("조사 종료");exit.setName("clock-close");exit.addActionListener(e->closeClock());
        JPanel buttons=new JPanel(new GridLayout(1,3,8,0));buttons.setOpaque(false);
        for(JButton b:new JButton[]{reset,action,exit}){PuzzleChrome.styleButton(b);buttons.add(b);}
        JPanel strip=new JPanel(new GridBagLayout());strip.setOpaque(false);strip.setName("clock-support");
        strip.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1,0,1,0,new Color(111,93,60)),BorderFactory.createEmptyBorder(14,10,14,10)));
        GridBagConstraints c=new GridBagConstraints();c.gridy=0;c.fill=GridBagConstraints.BOTH;c.weighty=1;c.gridx=0;c.weightx=.34;
        JPanel goal=instructions("목표","연구 일지에서 정상 신호를\n확인한 시각을 찾아 맞추세요.");
        journalButton.setName("clock-journal-open");PuzzleChrome.styleButton(journalButton);journalButton.setPreferredSize(new Dimension(145,32));journalButton.addActionListener(e->openJournal());
        JPanel journalRow=new JPanel(new FlowLayout(FlowLayout.LEFT,0,0));journalRow.setOpaque(false);journalRow.add(journalButton);goal.add(journalRow,BorderLayout.SOUTH);goal.setPreferredSize(new Dimension(240,130));strip.add(goal,c);
        c.gridx=1;c.weightx=.36;c.insets=new Insets(0,14,0,14);
        strip.add(instructions("조작 안내","바늘을 드래그해 시각을 맞추세요.\n시침 1시간 / 분침 5분 단위"),c);
        c.gridx=2;c.weightx=0;c.insets=new Insets(0,0,0,0);c.fill=GridBagConstraints.HORIZONTAL;strip.add(buttons,c);
        JPanel footer=new JPanel(new BorderLayout(0,7));footer.setOpaque(false);strip.setPreferredSize(new Dimension(850,166));footer.add(strip,BorderLayout.CENTER);
        status.setFont(GameFonts.body(14));status.setForeground(LabTheme.TEXT);status.setText(" ");footer.add(status,BorderLayout.NORTH);
        JLabel note=new JLabel("미완료 상태에서 나가면 이 퍼즐은 처음부터 시작합니다.",SwingConstants.CENTER);note.setFont(GameFonts.body(14));note.setForeground(LabTheme.MUTED);footer.add(note,BorderLayout.SOUTH);content.add(footer,BorderLayout.SOUTH);
        refresh();
    }
    private JPanel instructions(String heading,String body){
        JPanel p=new JPanel(new BorderLayout(0,7));p.setOpaque(false);p.setPreferredSize(new Dimension(220,85));p.setMinimumSize(new Dimension(100,70));
        JLabel label=new JLabel(heading);label.setFont(GameFonts.button(17));label.setForeground(LabTheme.GOLD);p.add(label,BorderLayout.NORTH);
        JTextArea text=new JTextArea(body);text.setFont(GameFonts.body(14));text.setForeground(LabTheme.TEXT);text.setOpaque(false);text.setEditable(false);text.setFocusable(false);text.setLineWrap(true);text.setWrapStyleWord(true);p.add(text,BorderLayout.CENTER);return p;
    }
    private void refresh(){
        int hour=dial.drag==Hand.HOUR?dial.previewHour:model.hour(),minute=dial.drag==Hand.MINUTE?dial.previewMinute:model.minute();
        reading.setText(String.format(java.util.Locale.ROOT,"설정 시각 %02d:%02d",hour,minute));
        action.setEnabled(!isFinished()&&!journal.isVisible()&&dial.drag==null);dial.repaint();
    }
    private void closeClock(){if(journal.isVisible()){closeJournal();return;}dial.cancelDrag();closePuzzle();}
    private void verify(){
        if(isFinished()||journal.isVisible()||dial.drag!=null)return;
        if(model.solved()){status.setText("시계 기록이 열렸습니다.");solve();refresh();}
        else status.setText("아직 일치하지 않습니다. 연구 기록일지의 시각을 다시 확인하세요.");
    }
    @Override protected void skipStage(){if(isFinished()||journal.isVisible())return;dial.cancelDrag();model.setHour(10);model.setMinute(10);refresh();verify();}
    void openJournal(){
        if(isFinished()||journal.isVisible())return;dial.cancelDrag();
        previousFocus=KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();disableContent(content);
        journal.setVisible(true);journal.text.setCaretPosition(0);journal.dismiss.requestFocusInWindow();repaint();
    }
    private void disableContent(Container parent){for(Component c:parent.getComponents()){enabledBefore.put(c,c.isEnabled());c.setEnabled(false);if(c instanceof Container child)disableContent(child);}}
    void closeJournal(){
        if(!journal.isVisible())return;journal.setVisible(false);enabledBefore.forEach(Component::setEnabled);enabledBefore.clear();refresh();
        Component focus=previousFocus;previousFocus=null;
        if(!isFinished()){if(focus!=null&&focus.isEnabled()&&SwingUtilities.isDescendingFrom(focus,content))focus.requestFocusInWindow();else journalButton.requestFocusInWindow();}repaint();
    }
    @Override public void removeNotify(){dial.cancelDrag();closeJournal();super.removeNotify();}
    enum Hand { HOUR, MINUTE }
    final class Dial extends JComponent {
        private Hand drag;
        private int previewHour,previewMinute;
        private double dragAngle;
        private BufferedImage face;
        Dial(){
            setName("clock-dial");setOpaque(false);setFocusable(true);setPreferredSize(new Dimension(500,490));setCursor(GameCursors.normal());
            getAccessibleContext().setAccessibleName("시계 바늘 드래그: 안쪽 시침, 바깥쪽 분침");
            MouseAdapter mouse=new MouseAdapter(){
                @Override public void mousePressed(MouseEvent e){
                    if(isFinished()||journal.isVisible()||!isEnabled()||!SwingUtilities.isLeftMouseButton(e))return;
                    Hand selected=pick(e.getPoint());if(selected==null)return;
                    requestFocusInWindow();drag=selected;previewHour=model.hour();previewMinute=model.minute();dragAngle=angle(selected);status.setText(selected==Hand.HOUR?"시침 조절 중: 가까운 시간 눈금에 맞춰집니다.":"분침 조절 중: 가까운 5분 눈금에 맞춰집니다.");refresh();
                }
                @Override public void mouseDragged(MouseEvent e){if(drag==null)return;if(isFinished()||journal.isVisible()||(e.getModifiersEx()&InputEvent.BUTTON1_DOWN_MASK)==0){cancelDrag();return;}preview(e.getPoint());}
                @Override public void mouseReleased(MouseEvent e){
                    if(drag==null||!SwingUtilities.isLeftMouseButton(e))return;
                    if(isFinished()||journal.isVisible()||!valid(e.getPoint())){cancelDrag();return;}
                    preview(e.getPoint());Hand hand=drag;drag=null;
                    if(hand==Hand.HOUR)model.setHour(previewHour);else model.setMinute(previewMinute);
                    status.setText("시각을 맞춘 뒤 시각 확인을 누르세요.");refresh();
                }
                @Override public void mouseMoved(MouseEvent e){setCursor(!isFinished()&&pick(e.getPoint())!=null?GameCursors.interact():GameCursors.normal());}
                @Override public void mouseExited(MouseEvent e){if(drag==null)setCursor(GameCursors.normal());}
            };
            addMouseListener(mouse);addMouseMotionListener(mouse);
            addFocusListener(new FocusAdapter(){@Override public void focusLost(FocusEvent e){cancelDrag();}});
            addComponentListener(new ComponentAdapter(){@Override public void componentResized(ComponentEvent e){cancelDrag();}});
            getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke("ESCAPE"),"clock-escape");
            getActionMap().put("clock-escape",new AbstractAction(){@Override public void actionPerformed(ActionEvent e){if(journal.isVisible())closeJournal();else if(drag!=null)cancelDrag();else closeClock();}});
        }
        @Override public javax.accessibility.AccessibleContext getAccessibleContext(){if(accessibleContext==null)accessibleContext=new AccessibleJComponent(){};return accessibleContext;}
        ClockDialRenderer.Geometry geometry(){return ClockDialRenderer.geometry(getWidth(),getHeight());}
        double angle(Hand hand){return hand==Hand.MINUTE?model.minute()*Math.PI/30:((model.hour()%12)+model.minute()/60.0)*Math.PI/6;}
        private boolean valid(Point p){var d=geometry();double radius=Point.distance(p.x,p.y,d.cx(),d.cy());return contains(p)&&radius>d.radius()*.08&&radius<d.radius()*1.08;}
        Hand pick(Point p){
            if(!valid(p))return null;var d=geometry();double radius=Point.distance(p.x,p.y,d.cx(),d.cy()),tol=Math.max(11,d.radius()*.065);
            double hour=distance(p,Hand.HOUR),minute=distance(p,Hand.MINUTE);boolean h=hour<=tol,m=minute<=tol;
            if(h&&m)return radius<=d.radius()*ClockDialRenderer.HOUR_LENGTH*.90?Hand.HOUR:Hand.MINUTE;
            return h?Hand.HOUR:m?Hand.MINUTE:null;
        }
        private double distance(Point p,Hand hand){var d=geometry();double a=angle(hand),len=d.radius()*(hand==Hand.HOUR?ClockDialRenderer.HOUR_LENGTH:ClockDialRenderer.MINUTE_LENGTH);return Line2D.ptSegDist(d.cx(),d.cy(),d.cx()+Math.sin(a)*len,d.cy()-Math.cos(a)*len,p.x,p.y);}
        private void preview(Point p){
            if(!valid(p))return;var d=geometry();dragAngle=Math.atan2(p.x-d.cx(),d.cy()-p.y);if(dragAngle<0)dragAngle+=Math.PI*2;
            if(drag==Hand.MINUTE)previewMinute=Math.floorMod((int)Math.round(dragAngle/(Math.PI/6)),12)*5;
            else {int tick=Math.floorMod((int)Math.round((dragAngle-model.minute()*Math.PI/360)/(Math.PI/6)),12);previewHour=tick==0?12:tick;}
            refresh();
        }
        void cancelDrag(){if(drag!=null){drag=null;status.setText("드래그를 취소했습니다. 이전 시각을 유지합니다.");refresh();}}
        @Override public void removeNotify(){cancelDrag();super.removeNotify();}
        @Override protected void paintComponent(Graphics raw){
            Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);var d=geometry();
            int pixels=Math.max(1,(int)Math.ceil(d.size()*Math.abs(g.getTransform().getScaleX())));
            if(face==null||face.getWidth()!=pixels)face=ClockDialRenderer.face(pixels);
            int size=(int)d.size();g.drawImage(face,(int)(d.cx()-size/2.0),(int)(d.cy()-size/2.0),size,size,null);
            ClockDialRenderer.hand(g,d,drag==Hand.MINUTE?dragAngle:angle(Hand.MINUTE),false,drag==Hand.MINUTE);
            ClockDialRenderer.hand(g,d,drag==Hand.HOUR?dragAngle:angle(Hand.HOUR),true,drag==Hand.HOUR);
            ClockDialRenderer.hub(g,d);g.dispose();
        }
    }
}
