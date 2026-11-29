package timeescape.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

/** Ending content; confirm requests the host transition. Completion and saves stay external. */
final class EndingPanel extends JPanel {
    private static final String TITLE="시간 좌표 제한 해제", MESSAGE="이제 기록된 좌표를 넘어, 원하는 시점으로 이동할 수 있다.";
    final JButton confirm;
    private final BufferedImage background;
    final Rectangle panel=new Rectangle();
    private final Runnable close;
    private boolean finished;
    private Font titleFont,bodyFont;
    EndingPanel(BufferedImage background,int header,Runnable close){
        this.close=close;this.background=background;
        setLayout(null);setBackground(new Color(5,7,9));setCursor(GameCursors.normal());
        confirm=button("확인",true);confirm.setToolTipText("메인 화면으로 돌아가기");
        confirm.addActionListener(e->finish());
        add(confirm);setFocusCycleRoot(true);setFocusTraversalPolicy(new LayoutFocusTraversalPolicy());
        getAccessibleContext().setAccessibleName(TITLE);getAccessibleContext().setAccessibleDescription(MESSAGE+" 기록되지 않은 시간으로도 이동할 수 있다.");
    }
    void cancelSession(){finished=true;}
    private void finish(){if(finished||!confirm.isEnabled())return;finished=true;close.run();}
    private JButton button(String text,boolean primary){
        JButton b=new JButton(text){@Override protected void paintComponent(Graphics raw){
            Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);
            g.setColor(primary||getModel().isRollover()||isFocusOwner()?DevicePanel.GOLD:DevicePanel.INK);
            if(getText().isEmpty()){g.setStroke(new BasicStroke(2.7f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));int x=getWidth()/2,y=getHeight()/2;g.drawLine(x-5,y-5,x+5,y+5);g.drawLine(x+5,y-5,x-5,y+5);}
            else{g.setFont(getFont());FontMetrics fm=g.getFontMetrics();g.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,(getHeight()-fm.getHeight())/2+fm.getAscent());}g.dispose();
        }};
        b.setOpaque(false);b.setContentAreaFilled(false);b.setBorderPainted(false);b.setFocusPainted(false);b.setRolloverEnabled(true);b.setCursor(GameCursors.interact());
        b.getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke("ENTER"),"activate");b.getActionMap().put("activate",new AbstractAction(){public void actionPerformed(ActionEvent e){b.doClick(0);}});return b;
    }
    private final BufferedImage[] eras={timeescape.system.ImageAssets.background(timeescape.model.Era.PAST),timeescape.system.ImageAssets.background(timeescape.model.Era.PRESENT),timeescape.system.ImageAssets.background(timeescape.model.Era.FUTURE)};
    private double scale(){return Math.min(getWidth()/1440.0,getHeight()/810.0);}
    private int sx(double x){return (int)Math.round((getWidth()-1440*scale())/2+x*scale());}
    private int sy(double y){return (int)Math.round((getHeight()-810*scale())/2+y*scale());}
    @Override public void doLayout(){
        double s=scale();panel.setBounds(sx(130),sy(50),(int)(1180*s),(int)(710*s));
        titleFont=GameFonts.title((float)(46*s));bodyFont=GameFonts.body((float)(23*s));
        confirm.setBounds(sx(610),sy(704),(int)(220*s),(int)(52*s));confirm.setFont(GameFonts.button((float)(25*s)));
    }
    private void centered(Graphics2D g,String value,Font f,Color c,int x,int y){g.setFont(f);g.setColor(c);g.drawString(value,x-g.getFontMetrics().stringWidth(value)/2,y);}
    private void cover(Graphics2D g,BufferedImage im,int x,int y,int w,int h){Shape clip=g.getClip();g.clipRect(x,y,w,h);double s=Math.max(w/(double)im.getWidth(),h/(double)im.getHeight());int iw=(int)Math.ceil(im.getWidth()*s),ih=(int)Math.ceil(im.getHeight()*s);g.drawImage(im,x+(w-iw)/2,y+(h-ih)/2,iw,ih,null);g.setClip(clip);}
    @Override protected void paintComponent(Graphics raw){
        super.paintComponent(raw);Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        if(background!=null)g.drawImage(background,0,0,getWidth(),getHeight(),null);else cover(g,eras[2],0,0,getWidth(),getHeight());g.setColor(new Color(3,8,10,166));g.fillRect(0,0,getWidth(),getHeight());
        g.translate(sx(0),sy(0));g.scale(scale(),scale());
        g.setPaint(new GradientPaint(0,0,new Color(2,6,8,170),0,430,new Color(2,6,8,0)));g.fillRect(0,0,1440,430);
        g.setPaint(new GradientPaint(0,590,new Color(2,6,8,0),0,810,new Color(2,6,8,190)));g.fillRect(0,590,1440,220);
        Color ivory=new Color(234,225,204),muted=new Color(176,184,180),gold=new Color(212,182,123);
        centered(g,"시간이동장치 완성",GameFonts.body(18),gold,720,124);
        centered(g,TITLE,GameFonts.title(46),ivory,720,196);
        g.setColor(new Color(212,182,123,110));g.drawLine(590,226,850,226);
        centered(g,"모든 시간대로 이어지는 연결이 안정되었다.",GameFonts.body(23),ivory,720,279);
        centered(g,MESSAGE,GameFonts.body(23),ivory,720,316);
        centered(g,"기록된 좌표",GameFonts.body(17),muted,720,373);
        String[] names={"과거","현재","미래"};int[] coordinates={408,720,1032};
        for(int i=0;i<3;i++){
            int x=coordinates[i];
            centered(g,names[i],GameFonts.body(18),ivory,x,403);
            cover(g,eras[i],x-76,418,152,86);
            g.setColor(new Color(3,8,10,28));g.fillRect(x-76,418,152,86);
            g.setColor(new Color(168,154,119,120));g.setStroke(new BasicStroke(1));g.drawRect(x-76,418,152,86);
        }
        // Open-ended calibrated time axis. Thin end marks recede instead of stopping at three eras.
        int cy=545;
        for(int x=128;x<1312;x++){
            double fade=Math.min(1,Math.min((x-128)/160.,(1312-x)/160.));
            g.setColor(new Color(212,182,123,(int)(110*fade)));g.drawLine(x,cy-1,x,cy+1);
            if((x-128)%16==0){int half=(x-128)%80==0?20:9;g.setColor(new Color(212,182,123,(int)(150*fade)));g.drawLine(x,cy-half,x,cy+half);}
        }
        g.setColor(new Color(235,220,184));g.setStroke(new BasicStroke(1.5f));
        for(int x:coordinates){g.drawLine(x,cy-29,x,cy+29);g.fillOval(x-3,cy-3,6,6);}
        centered(g,"모든 시간 좌표",GameFonts.title(29),ivory,720,606);
        centered(g,"기록되지 않은 시간으로도 이동할 수 있다.",GameFonts.body(19),gold,720,642);
        g.setColor(new Color(212,182,123,95));g.drawLine(665,693,775,693);
        g.dispose();
    }
    boolean textFits(){
        // Text is drawn on the scaled 1440x810 canvas; measure with those same logical fonts.
        return getFontMetrics(GameFonts.title(46)).stringWidth(TITLE)<1140
            &&getFontMetrics(GameFonts.body(23)).stringWidth(MESSAGE)<1140
            &&getFontMetrics(GameFonts.body(19)).stringWidth("기록되지 않은 시간으로도 이동할 수 있다.")<1140;
    }
}
