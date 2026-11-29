package timeescape.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

/** Read-only save failure notice. Closing never retries, exits or changes progress. */
final class SaveFailurePanel extends MenuNoticePanel {
    private static final String TITLE="저장 실패", MESSAGE="진행 상황을 저장하지 못했습니다.";
    final JTextArea pathText=new JTextArea();
    final JScrollPane pathScroll=new JScrollPane(pathText);
    private final JLabel pathLabel=new JLabel("저장 위치",SwingConstants.CENTER);
    private Font titleFont,bodyFont;
    SaveFailurePanel(BufferedImage background,int header,Runnable close,java.nio.file.Path path){
        super(background,header,close,TITLE,MESSAGE);
        pathText.setText(path.toString());pathText.setEditable(false);pathText.setLineWrap(true);pathText.setWrapStyleWord(false);
        pathText.setBackground(new Color(17,19,21));pathText.setForeground(DevicePanel.BODY);pathText.setCaretColor(DevicePanel.INK);
        pathText.setBorder(BorderFactory.createEmptyBorder(2,10,2,10));pathText.getAccessibleContext().setAccessibleName("저장 실패 파일 경로");
        pathScroll.setBorder(BorderFactory.createEmptyBorder());pathScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        pathScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        pathScroll.getVerticalScrollBar().setUnitIncrement(16);pathScroll.getVerticalScrollBar().setBackground(new Color(17,19,21));
        pathLabel.setForeground(DevicePanel.BODY);add(pathLabel);add(pathScroll);
    }
    private int y(int offset){return panel.y+Math.round(offset*panel.height/410f);}
    @Override public void doLayout(){
        int w=Math.min(620,Math.max(280,getWidth()-40)),h=Math.min(410,Math.max(300,getHeight()-header-40));
        panel.setBounds((getWidth()-w)/2,header+(getHeight()-header-h)/2,w,h);
        float scale=Math.min(1,w/620f);titleFont=GameFonts.title(29*scale);bodyFont=GameFonts.body(17*scale);
        confirm.setBounds(panel.x+w/2-90,y(341),180,40);confirm.setFont(GameFonts.button(23*scale));dismiss.setBounds(panel.x+w-47,panel.y+6,40,40);
        pathLabel.setFont(GameFonts.body(14*scale));pathLabel.setBounds(panel.x+40,y(241),w-80,22);
        pathText.setFont(GameFonts.body(14*scale));pathScroll.setBounds(panel.x+40,y(268),w-80,y(319)-y(268));
    }
    @Override protected void paintComponent(Graphics raw){
        super.paintComponent(raw);Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setColor(new Color(155,155,148,150));g.drawLine(panel.x+panel.width/6,y(88),panel.x+panel.width*5/6,y(88));
        center(g,TITLE,y(62),titleFont,DevicePanel.INK);
        center(g,MESSAGE,y(137),GameFonts.body(18*Math.min(1,panel.width/620f)),DevicePanel.INK);
        center(g,"저장 위치의 쓰기 권한과 남은 공간을 확인해 주세요.",y(174),bodyFont,DevicePanel.BODY);
        center(g,"안내창을 닫으면 게임을 계속할 수 있습니다.",y(202),bodyFont,DevicePanel.BODY);
        g.setColor(new Color(17,19,21));g.fillRoundRect(panel.x+40,y(233),panel.width-80,y(324)-y(233),8,8);g.dispose();
    }
    boolean textFits(){return getFontMetrics(titleFont).stringWidth(TITLE)<panel.width-70&&getFontMetrics(bodyFont).stringWidth("저장 위치의 쓰기 권한과 남은 공간을 확인해 주세요.")<panel.width-40&&pathScroll.getY()+pathScroll.getHeight()<confirm.getY();}
}
