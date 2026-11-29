package timeescape.ui;

import java.awt.*;
import java.awt.image.BufferedImage;

/** Maintenance layout, distinct from the earlier theoretical core cross-section. */
final class CoreMaintenanceDrawing {
    private static final Color INK=new Color(65,54,39);
    private static final class Holder {static final BufferedImage IMAGE=create();}
    static BufferedImage image(){return Holder.IMAGE;}
    private static void text(Graphics2D g,String s,int x,int y,int size){g.setFont(GameFonts.body(size));g.setColor(INK);g.drawString(s,x,y);}
    private static void arrow(Graphics2D g,int x,int y,int xx){g.setColor(INK);g.setStroke(new BasicStroke(2));g.drawLine(x,y,xx,y);int d=xx<x?1:-1;g.drawLine(xx,y,xx+d*9,y-6);g.drawLine(xx,y,xx+d*9,y+6);}
    private static void latch(Graphics2D g,int x,int y,boolean left,String name){g.setColor(INK);g.setStroke(new BasicStroke(2));g.drawRoundRect(x-65,y-15,130,30,8,8);g.drawRoundRect(x-24,y-23,48,46,4,4);for(int yy=y-12;yy<=y+12;yy+=8)g.drawLine(x-16,yy,x+16,yy);text(g,name,x-7,y-34,20);arrow(g,x+(left?-30:30),y,x+(left?-95:95));}
    private static BufferedImage create(){BufferedImage im=new BufferedImage(1160,535,BufferedImage.TYPE_INT_RGB);Graphics2D g=im.createGraphics();LabTheme.quality(g);g.drawImage(NotebookStyle.PAPER_IMAGE,0,0,1160,535,null);g.setColor(new Color(82,63,32,18));g.fillRect(0,0,1160,535);g.setFont(GameFonts.title(26));g.setColor(INK);g.drawString("코어 보호 장치 / 분리 절차",30,48);text(g,"안정화 연결과 보호 잠금 해제 절차",30,79,18);
        g.setColor(INK);g.setStroke(new BasicStroke(2));g.drawRoundRect(30,106,740,306,12,12);g.drawRoundRect(174,213,550,100,24,24);g.drawRoundRect(191,225,516,76,24,24);g.drawLine(242,227,242,298);g.drawLine(655,227,655,298);text(g,"에너지 코어",395,273,22);
        g.drawRoundRect(52,193,76,148,7,7);for(int x=64;x<=106;x+=21)g.drawRect(x,202,8,21);for(int y=245;y<310;y+=19)g.drawRoundRect(65,y,49,9,3,3);text(g,"입력",72,368,18);
        latch(g,302,163,true,"B");latch(g,619,163,false,"D");latch(g,302,363,true,"A");latch(g,619,363,false,"C");
        text(g,"잠금 해제의 선행 관계",811,139,22);text(g,"A를 풀어 B의 걸림 해제",811,193,20);text(g,"B를 풀어 C의 걸림 해제",811,237,20);text(g,"C를 풀어 D의 걸림 해제",811,281,20);text(g,"화살표 방향으로 이동",811,355,19);
        g.setColor(new Color(128,102,69));g.drawLine(30,435,1130,435);text(g,"마지막 동작",38,469,19);text(g,"네 잠금을 푼 뒤 코어를 트레이 면에서 들어 올린다.",199,469,22);text(g,"손잡이를 잡고 위로 끌어 코어를 꺼내세요.",199,506,19);g.dispose();return im;}
}
