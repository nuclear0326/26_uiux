package timeescape.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

/** Shared read-only notice for resource and intro preparation failures. */
final class PreparationFailurePanel extends MenuNoticePanel {
    enum Kind {
        RESOURCES("게임 리소스를 준비하지 못했습니다."), INTRO("시작 연출을 준비하지 못했습니다.");
        final String message;
        Kind(String message){this.message=message;}
    }
    private static final String TITLE="준비 실패";
    private final String message;
    private Font titleFont,bodyFont;
    PreparationFailurePanel(BufferedImage background,int header,Runnable close,Kind kind){
        super(background,header,close,TITLE,kind.message);
        message=kind.message;
    }
    @Override public void doLayout(){
        int w=Math.min(520,Math.max(280,getWidth()-40)),h=Math.min(320,Math.max(280,getHeight()-header-40));
        panel.setBounds((getWidth()-w)/2,header+(getHeight()-header-h)/2,w,h);
        float scale=Math.min(1,w/520f);titleFont=GameFonts.title(29*scale);bodyFont=GameFonts.body(18*scale);
        confirm.setBounds(panel.x+w/2-90,panel.y+h-80,180,40);
        confirm.setFont(GameFonts.button(23*scale));dismiss.setBounds(panel.x+w-47,panel.y+6,40,40);
    }
    @Override protected void paintComponent(Graphics raw){
        super.paintComponent(raw);Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setColor(new Color(155,155,148,150));g.drawLine(panel.x+panel.width/6,panel.y+88,panel.x+panel.width*5/6,panel.y+88);
        center(g,TITLE,panel.y+62,titleFont,DevicePanel.INK);
        center(g,message,panel.y+143,bodyFont,DevicePanel.INK);
        center(g,"배포 파일을 확인해 주세요.",panel.y+176,GameFonts.body(17*Math.min(1,panel.width/520f)),DevicePanel.BODY);
        g.dispose();
    }
    boolean textFits(){return getFontMetrics(titleFont).stringWidth(TITLE)<panel.width-70&&getFontMetrics(bodyFont).stringWidth(message)<panel.width-40&&panel.y+176+getFontMetrics(bodyFont).getDescent()<confirm.getY()-10;}
}
