package timeescape.ui;

import java.awt.*;
import java.awt.geom.*;

/** Small paper fragments, drawn with the notebook's existing ink and paper palette. */
final class BlueprintPiecesIcon {
    private BlueprintPiecesIcon(){}
    static void paint(Graphics2D raw,int x,int y){
        Graphics2D g=(Graphics2D)raw.create();g.translate(x,y);LabTheme.quality(g);
        for(int i=0;i<3;i++){
            Graphics2D p=(Graphics2D)g.create();p.translate(8+i*6,7+i*5);p.rotate((i-1)*.16,30,29);
            Polygon paper=new Polygon(new int[]{0,53,59,54,59,49,42,33,25,18,11,0},new int[]{0,0,8,15,23,32,29,39,44,49,53,49},12);
            p.setColor(new Color(24,22,15,65));p.translate(2,3);p.fill(paper);p.translate(-2,-3);
            p.setPaint(new GradientPaint(0,0,new Color(221,202,158),60,54,new Color(158,130,85)));p.fill(paper);p.setColor(new Color(99,82,52));p.draw(paper);p.clip(paper);
            p.setColor(new Color(65,78,73,165));p.setStroke(new BasicStroke(1));p.drawOval(16,13,25,25);p.drawOval(22,19,13,13);p.drawLine(0,26,16,26);p.drawLine(41,26,59,26);p.drawLine(28,0,28,13);p.drawLine(28,38,28,52);p.drawLine(7,7,50,7);p.drawLine(5,44,50,44);p.drawRect(5,12,6,5);p.dispose();
        }
        g.dispose();
    }
}
