package timeescape.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.swing.*;
import timeescape.core.GameState;
import timeescape.model.Era;
import timeescape.system.ImageAssets;

/** Menu-style destination picker. Paints existing room art without generating game assets. */
final class TimeTravelPanel extends JPanel {
    static final int LOCK_SHADE=247; // 97% black; the environment must not reveal locked content.
    private static final Era[] ERAS={Era.PAST,Era.PRESENT,Era.FUTURE};
    private static final String[] ROOMS={"past_1","present_1","future_1"};
    private static final Map<Era,BufferedImage> THUMBNAILS=new ConcurrentHashMap<>();
    final Rectangle panel=new Rectangle();
    final JButton cancel,move,progress,dismiss;
    final JButton[] cards=new JButton[3];
    private final DeviceActions actions;
    private final GameState state;
    private final BufferedImage original,blurred;
    private final int header;
    private String selected;
    private double scale=1;
    private boolean closed;

    TimeTravelPanel(BufferedImage background,int header,DeviceActions actions,Runnable onCancel){
        this.actions=actions;state=actions.state();original=background;this.header=Math.max(0,header);blurred=DevicePanel.blur(background,this.header);
        setLayout(null);setBackground(new Color(5,7,9));setFocusCycleRoot(true);setFocusTraversalPolicy(new LayoutFocusTraversalPolicy());
        Runnable close=()->{if(closed)return;closed=true;actions.cancel();onCancel.run();};
        cancel=button("취소",false);cancel.addActionListener(e->close.run());
        move=button("이동",true);move.setEnabled(false);move.addActionListener(e->{if(!closed&&selected!=null&&actions.canTravelTo(selected)){closed=true;actions.travelTo(selected);}});
        progress=button(progressName(),true);progress.setVisible(actions.hasProgressAction());progress.setEnabled(actions.isActionEnabled());
        progress.addActionListener(e->{if(!closed&&actions.hasProgressAction()&&actions.isActionEnabled()){closed=true;actions.activate();}});
        dismiss=button("×",false);dismiss.setBorderPainted(false);dismiss.getAccessibleContext().setAccessibleName("시간 이동 닫기");dismiss.addActionListener(e->close.run());
        for(int i=0;i<3;i++){
            final int index=i;cards[i]=new JButton(){@Override protected void paintComponent(Graphics raw){paintCard((Graphics2D)raw,index,this);}};
            JButton c=cards[i];c.setOpaque(false);c.setContentAreaFilled(false);c.setBorderPainted(false);c.setFocusPainted(false);c.setRolloverEnabled(true);
            c.setEnabled(actions.canTravelTo(ROOMS[i]));c.setCursor(c.isEnabled()?GameCursors.interact():GameCursors.normal());
            c.getAccessibleContext().setAccessibleName(ERAS[i].title()+" "+cardStatus(i));
            c.addActionListener(e->{if(!closed&&actions.canTravelTo(ROOMS[index])){selected=ROOMS[index];move.setEnabled(true);repaint();}});add(c);
        }
        for(JButton b:new JButton[]{cancel,move,progress,dismiss})add(b);
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke("ESCAPE"),"close");
        getActionMap().put("close",new AbstractAction(){public void actionPerformed(ActionEvent e){close.run();}});
        getAccessibleContext().setAccessibleName("시간 이동");
        if(THUMBNAILS.size()<3)new SwingWorker<Void,Void>(){
            protected Void doInBackground(){loadThumbnails();return null;}
            protected void done(){if(!closed)repaint();}
        }.execute();
    }
    static void loadThumbnails(){
        for(Era era:ERAS)THUMBNAILS.computeIfAbsent(era,e->{
            BufferedImage image=ImageAssets.background(e),small=new BufferedImage(500,282,BufferedImage.TYPE_INT_RGB);
            Graphics2D g=small.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(image,0,0,500,282,null);g.dispose();return small;
        });
    }
    private String progressName(){
        if(state.era()==Era.PAST)return "대체 부품 장착";
        return state.isCoreInstalled()?"최종 좌표 입력 및 탈출":"미래 핵심 부품 장착";
    }
    private String cardStatus(int i){
        if(state.roomId().equals(ROOMS[i]))return "현재 위치";
        if(!state.roomUnlocked(ROOMS[i]))return "미개방";
        return ROOMS[i].equals(selected)?"선택됨":actions.canTravelTo(ROOMS[i])?"이동 가능":"이동 불가";
    }
    private JButton button(String title,boolean primary){
        JButton b=new JButton(title){@Override protected void paintComponent(Graphics raw){
            Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);
            boolean x=getText().equals("×");Color color=isEnabled()?(primary||getModel().isRollover()||isFocusOwner()?DevicePanel.GOLD:DevicePanel.INK):new Color(112,111,105);
            if(!x){g.setColor(new Color(20,23,23,180));g.fillRoundRect(1,1,getWidth()-2,getHeight()-2,8,8);g.setColor(color);g.drawRoundRect(1,1,getWidth()-3,getHeight()-3,8,8);}
            g.setColor(color);g.setFont(getFont());FontMetrics fm=g.getFontMetrics();g.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,(getHeight()-fm.getHeight())/2+fm.getAscent());g.dispose();
        }};
        b.setContentAreaFilled(false);b.setOpaque(false);b.setBorderPainted(false);b.setFocusPainted(false);b.setCursor(GameCursors.interact());b.setRolloverEnabled(true);return b;
    }
    private void bounds(JComponent c,int x,int y,int w,int h){c.setBounds(panel.x+(int)(x*scale),panel.y+(int)(y*scale),(int)(w*scale),(int)(h*scale));}
    @Override public void doLayout(){
        scale=Math.min(1.15,Math.min(Math.max(1,getWidth()-24)/1120.0,Math.max(1,getHeight()-header-24)/620.0));
        panel.setBounds((getWidth()-(int)(1120*scale))/2,header+(getHeight()-header-(int)(620*scale))/2,(int)(1120*scale),(int)(620*scale));
        for(int i=0;i<3;i++)bounds(cards[i],45+350*i,140,330,310);
        bounds(progress,45,548,340,48);bounds(cancel,755,548,140,48);bounds(move,915,548,160,48);bounds(dismiss,1060,12,45,45);
        for(JButton b:new JButton[]{progress,cancel,move})b.setFont(GameFonts.button((float)(21*scale)));dismiss.setFont(GameFonts.button((float)(38*scale)));
    }
    private void paintCard(Graphics2D raw,int i,JButton button){
        Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);g.scale(button.getWidth()/330.0,button.getHeight()/310.0);
        Shape shape=new RoundRectangle2D.Double(1,1,328,308,12,12);g.setClip(shape);g.setColor(new Color(14,17,18));g.fillRect(0,0,330,310);
        BufferedImage image=THUMBNAILS.get(ERAS[i]);
        if(image!=null){g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);int width=384;g.drawImage(image,(330-width)/2,0,width,216,null);}
        boolean locked=!state.roomUnlocked(ROOMS[i]);
        if(locked){g.setColor(new Color(0,0,0,LOCK_SHADE));g.fillRect(0,0,330,216);g.setColor(new Color(150,148,139));g.setStroke(new BasicStroke(3));g.drawArc(153,78,24,30,0,180);g.fillRoundRect(148,92,34,29,5,5);g.setColor(new Color(24,26,27));g.fillOval(162,102,6,6);g.fillRect(164,106,2,6);}
        drawCenter(g,ERAS[i].title(),251,GameFonts.title(30),locked?DevicePanel.BODY:DevicePanel.INK,330);
        boolean chosen=ROOMS[i].equals(selected);
        drawCenter(g,(chosen?"✓  ":"")+cardStatus(i),286,GameFonts.button(18),chosen?DevicePanel.GOLD:DevicePanel.BODY,330);
        g.setClip(null);g.setColor(chosen?DevicePanel.GOLD:button.isFocusOwner()||button.getModel().isRollover()?new Color(151,139,115):new Color(79,78,68));g.setStroke(new BasicStroke(chosen?2:1));g.draw(shape);g.dispose();
    }
    private static void drawCenter(Graphics2D g,String s,int y,Font f,Color c,int width){g.setFont(f);g.setColor(c);g.drawString(s,(width-g.getFontMetrics().stringWidth(s))/2,y);}
    @Override protected void paintComponent(Graphics raw){
        super.paintComponent(raw);Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);
        if(header>0)g.drawImage(original,0,0,getWidth(),header,0,0,original.getWidth(),header,null);
        g.drawImage(blurred,0,header,getWidth(),getHeight()-header,null);g.setColor(new Color(0,0,0,105));g.fillRect(0,header,getWidth(),getHeight()-header);
        g.translate(panel.x,panel.y);g.scale(scale,scale);g.setColor(new Color(7,10,12,224));g.fillRoundRect(0,0,1120,620,20,20);g.setColor(new Color(143,125,93));g.drawRoundRect(0,0,1119,619,20,20);
        drawCenter(g,"시간 이동",66,GameFonts.title(38),DevicePanel.INK,1120);
        drawCenter(g,"이동할 시간대를 선택하세요.",105,GameFonts.body(20),DevicePanel.BODY,1120);
        g.setColor(new Color(90,86,74));g.drawLine(210,477,910,477);
        for(int i=0;i<3;i++){g.setColor(ROOMS[i].equals(selected)?DevicePanel.GOLD:new Color(137,131,113));g.fillOval(205+i*350,472,10,10);}
        String summary=selected==null?(state.roomUnlocked("past_1")?"열린 시간대는 다시 방문할 수 있습니다.":"로그 분석과 장치 수리를 완료하면 과거 좌표가 열립니다."):state.catalog().rooms().get(selected).era().title()+" 연구실로 이동합니다.";
        drawCenter(g,summary,518,GameFonts.body(19),DevicePanel.INK,1120);
        if(progress.isVisible()&&!progress.isEnabled()){
            g.setFont(GameFonts.body(14));g.setColor(DevicePanel.BODY);
            g.drawString(state.era()==Era.PAST?(state.hasSparePart()?"보관함에서 대체 부품을 먼저 선택하세요.":"과거의 황동 장치에서 대체 부품을 확보하세요."):"미래 실험 장치에서 핵심 부품을 확보하세요.",45,538);
        }
        g.dispose();
    }
    boolean layoutFits(){
        if(!new Rectangle(0,header,getWidth(),getHeight()-header).contains(panel))return false;
        for(JButton b:cards)if(!panel.contains(b.getBounds()))return false;
        for(JButton b:new JButton[]{cancel,move,progress,dismiss})if(b.isVisible()&&(!panel.contains(b.getBounds())||getFontMetrics(b.getFont()).stringWidth(b.getText())>b.getWidth()-4))return false;
        return true;
    }
}
