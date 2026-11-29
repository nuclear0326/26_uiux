package timeescape.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.function.BooleanSupplier;
import javax.swing.*;

/** HUD-layer drop target, never a modal dialog. Progress and saving remain in ItemUseHandler. */
final class ItemInstallOverlay extends JComponent {
    private static final Color INK=new Color(241,229,205),MUTED=new Color(188,184,173),GOLD=new Color(234,196,129),GREEN=new Color(150,201,173);
    private final Runnable cancelled;
    private BooleanSupplier commit;
    private Rectangle note=new Rectangle();
    final Rectangle2D panel=new Rectangle2D.Double(),target=new Rectangle2D.Double();
    private final Rectangle2D close=new Rectangle2D.Double();
    private Point pointer=new Point();
    private boolean dragging,success;
    private double scale=1;
    private final Timer notice=new Timer(2000,e->clear());
    ItemInstallOverlay(Runnable cancelled){
        this.cancelled=cancelled;setVisible(false);setOpaque(false);setCursor(GameCursors.interact());notice.setRepeats(false);
        addMouseListener(new MouseAdapter(){public void mousePressed(MouseEvent e){if(dragging&&close.contains(e.getPoint()))cancelled.run();}});
        addMouseMotionListener(new MouseMotionAdapter(){public void mouseDragged(MouseEvent e){move(e.getPoint());}});
    }
    boolean active(){return dragging;}
    @Override public void setBounds(int x,int y,int w,int h){if(dragging&&(w!=getWidth()||h!=getHeight()))cancelled.run();super.setBounds(x,y,w,h);}
    void begin(Rectangle notebook,Point point,BooleanSupplier action){
        clear();note=new Rectangle(notebook);pointer=new Point(point);commit=action;dragging=true;geometry();setVisible(true);repaint();
    }
    void move(Point p){if(dragging){pointer=new Point(p);repaint();}}
    BooleanSupplier release(Point p){
        if(!dragging)return null;
        BooleanSupplier action=target.contains(p)?commit:null;clear();return action;
    }
    void clear(){notice.stop();dragging=success=false;commit=null;setVisible(false);}
    void showSuccess(Rectangle notebook){clear();note=new Rectangle(notebook);success=true;setVisible(true);notice.restart();repaint();}
    @Override public boolean contains(int x,int y){return dragging&&super.contains(x,y);}
    @Override public void removeNotify(){clear();super.removeNotify();}
    void geometry(){
        double available=Math.max(260,note.x),w=Math.min(790,available-44),h=Math.min(700,getHeight()-42);
        scale=Math.max(.35,Math.min(w/790,h/700));w=790*scale;h=700*scale;
        double x=(available-w)/2,y=(getHeight()-h)/2;
        panel.setRect(x,y,w,h);target.setRect(x+120*scale,y+158*scale,550*scale,420*scale);close.setRect(x+w-48*scale,y+12*scale,36*scale,36*scale);
    }
    private static void icon(Graphics2D g,String id,double x,double y,double size){Graphics2D a=(Graphics2D)g.create();a.translate(x,y);a.scale(size/90,size/90);InventoryPanel.paintItem(a,id,12,22);a.dispose();}
    private static void center(Graphics2D g,String s,int x,int y,int size,Color color){g.setFont(GameFonts.body(size));g.setColor(color);g.drawString(s,x-g.getFontMetrics().stringWidth(s)/2,y);}
    @Override protected void paintComponent(Graphics raw){
        Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);
        if(success){
            double z=Math.min(1,Math.max(.6,note.x/520.));int x=Math.max(12,note.x-(int)(490*z)),y=26;
            g.translate(x,y);g.scale(z,z);g.setColor(new Color(5,7,9,225));g.fillRoundRect(0,0,455,124,14,14);g.setColor(new Color(138,142,125,100));g.drawRoundRect(0,0,455,124,14,14);icon(g,"DEVICE",10,20,85);g.setFont(GameFonts.button(21));g.setColor(GREEN);g.drawString("대체 부품 장착 완료",110,47);g.setFont(GameFonts.body(17));g.setColor(INK);g.drawString("미래 좌표가 개방되었습니다.",110,82);g.dispose();return;
        }
        if(!dragging){g.dispose();return;}geometry();
        Area shade=new Area(new Rectangle(0,0,getWidth(),getHeight()));shade.subtract(new Area(note));g.setColor(new Color(0,0,0,110));g.fill(shade);
        Graphics2D a=(Graphics2D)g.create();a.translate(panel.getX(),panel.getY());a.scale(scale,scale);
        a.setColor(new Color(5,7,9,227));a.fillRoundRect(0,0,790,700,18,18);a.setColor(new Color(150,145,133,100));a.drawRoundRect(0,0,790,700,18,18);
        a.setFont(GameFonts.title(32));a.setColor(INK);String title="손목 시간여행 장치";a.drawString(title,395-a.getFontMetrics().stringWidth(title)/2,62);
        a.setColor(new Color(156,146,123,130));a.drawLine(100,90,690,90);center(a,"조정된 대체 부품을 장착할 수 있습니다.",395,133,19,GOLD);
        boolean over=target.contains(pointer);a.setColor(over?new Color(116,172,133,30):new Color(174,141,80,18));a.fillRoundRect(120,158,550,420,30,30);a.setColor(over?GREEN:new Color(209,177,117,165));a.setStroke(new BasicStroke(1.6f,0,0,1,new float[]{7,8},0));a.drawRoundRect(120,158,550,420,30,30);a.setStroke(new BasicStroke(1));
        icon(a,"DEVICE",180,154,430);center(a,over?"놓으면 장착됩니다":"장치 위에 놓아 장착",395,616,23,over?GREEN:GOLD);center(a,"다른 곳에 놓거나 Esc를 누르면 취소됩니다.",395,650,17,MUTED);
        a.setStroke(new BasicStroke(3,1,1));a.setColor(INK);a.drawLine(754,25,767,38);a.drawLine(767,25,754,38);a.dispose();
        icon(g,"TUNED_SPARE",pointer.x-82*scale,pointer.y-70*scale,165*scale);g.dispose();
    }
}
