package timeescape.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

/** Common acknowledgment only: never retries, saves, exits or changes game state. */
abstract class MenuNoticePanel extends JPanel {
    final JButton confirm, dismiss;
    final Rectangle panel = new Rectangle();
    final int header;
    private final BufferedImage original, blurred;
    private final Runnable close;
    private boolean finished;

    MenuNoticePanel(BufferedImage background, int header, Runnable close, String title, String message) {
        original=background; this.header=header; this.close=close; blurred=DevicePanel.blur(background,header);
        setLayout(null); setBackground(new Color(5,7,9)); setCursor(GameCursors.normal());
        confirm=button("확인",true); dismiss=button("",false);
        confirm.addActionListener(e->finish()); dismiss.addActionListener(e->finish());
        dismiss.setToolTipText("닫기 (Esc)"); dismiss.getAccessibleContext().setAccessibleName(title+" 닫기");
        add(confirm); add(dismiss); setFocusCycleRoot(true); setFocusTraversalPolicy(new LayoutFocusTraversalPolicy());
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke("ESCAPE"),"close");
        getActionMap().put("close",new AbstractAction(){public void actionPerformed(ActionEvent e){finish();}});
        getAccessibleContext().setAccessibleName(title); getAccessibleContext().setAccessibleDescription(message);
    }
    final void cancelSession(){finished=true;}
    private void finish(){if(finished)return;finished=true;close.run();}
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
    @Override protected void paintComponent(Graphics raw) {
        super.paintComponent(raw);
        Graphics2D g=(Graphics2D)raw.create(); LabTheme.quality(g);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        if(header>0)g.drawImage(original,0,0,getWidth(),header,0,0,original.getWidth(),header,null);
        g.drawImage(blurred,0,header,getWidth(),getHeight()-header,null);
        g.setColor(new Color(0,0,0,32));g.fillRect(0,header,getWidth(),getHeight()-header);
        g.setColor(new Color(0,0,0,30));g.fillRoundRect(panel.x-3,panel.y+5,panel.width+6,panel.height+4,24,24);
        g.setColor(new Color(5,7,9,199));g.fillRoundRect(panel.x,panel.y,panel.width,panel.height,20,20);
        g.setColor(new Color(151,151,145,90));g.drawRoundRect(panel.x,panel.y,panel.width-1,panel.height-1,20,20);
        g.dispose();
    }
    final void center(Graphics2D g,String text,int y,Font font,Color color){
        g.setColor(color);g.setFont(font);g.drawString(text,panel.x+(panel.width-g.getFontMetrics().stringWidth(text))/2,y);
    }
}
