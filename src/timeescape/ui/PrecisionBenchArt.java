package timeescape.ui;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

/** One cached illustration; gauges and selection indicators remain native, crisp and dynamic. */
final class PrecisionBenchArt {
    static final double SCALE=.40;
    private static final BufferedImage BODY=load();
    static BufferedImage load(){try(var in=PrecisionBenchArt.class.getResourceAsStream("/assets/images/precision_bench_body.png")){if(in==null)throw new IllegalStateException("Missing precision bench");return ImageIO.read(in);}catch(java.io.IOException e){throw new IllegalStateException(e);}}
    static Polygon poly(int... p){Polygon v=new Polygon();for(int i=0;i<p.length;i+=2)v.addPoint(p[i],p[i+1]);return v;}
    static Shape silhouette(){
        Area a=new Area(poly(20,150,75,110,212,191,218,232,314,277,334,372,350,460,405,470,438,887,475,914,474,955,126,955,126,905,170,867,172,495,190,460,260,459,263,375,289,375,281,299,187,250,164,249,45,192));
        a.add(new Area(new Ellipse2D.Double(478,184,291,300)));a.add(new Area(new Rectangle(590,462,65,306)));
        a.add(new Area(new Ellipse2D.Double(826,70,464,468)));a.add(new Area(new Rectangle(1028,515,62,241)));
        a.add(new Area(new Rectangle(401,727,1095,91)));a.add(new Area(new RoundRectangle2D.Double(716,630,232,296,24,24)));
        a.add(new Area(poly(1053,856,1118,840,1118,680,1185,681,1193,711,1315,711,1320,680,1392,680,1392,843,1466,862,1466,955,1053,955)));
        return a;
    }
    static void paint(Graphics2D raw,double left,double right,boolean tuning,int selection){
        Graphics2D g=(Graphics2D)raw.create();g.translate(38,70);g.scale(SCALE,SCALE);
        g.clip(silhouette());g.drawImage(BODY,0,0,null);g.setClip(null);
        dial(g,624,335,114,left,tuning);dial(g,1058,305,188,right,tuning);
        if(selection>=0){g.setColor(LabTheme.GOLD);g.setStroke(new BasicStroke(3));Shape s=switch(selection){case 0->new RoundRectangle2D.Double(528,716,67,110,12,12);case 1->new RoundRectangle2D.Double(706,620,248,312,16,16);default->new Ellipse2D.Double(822,66,472,476);};g.draw(s);}
        g.dispose();
    }
    private static void dial(Graphics2D g,int x,int y,int r,double value,boolean tuning){
        g.setColor(new Color(49,40,27));g.setStroke(new BasicStroke(2));
        int ticks=tuning?40:30,divisions=tuning?4:3;
        for(int i=0;i<=ticks;i++){double a=Math.toRadians(140+i*260.0/ticks);double ro=r-12,ri=ro-(i%5==0?17:8);g.draw(new Line2D.Double(x+Math.cos(a)*ri,y+Math.sin(a)*ri,x+Math.cos(a)*ro,y+Math.sin(a)*ro));}
        for(int i=0;i<=divisions;i++){double a=Math.toRadians(140+i*260.0/divisions);g.setFont(GameFonts.body(27));String n=""+(tuning?i*25:i);int xx=(int)(x+Math.cos(a)*(r-45)),yy=(int)(y+Math.sin(a)*(r-45));g.drawString(n,xx-g.getFontMetrics().stringWidth(n)/2,yy+9);}
        double a=Math.toRadians(140+Math.max(0,Math.min(3,value))*260/3);g.setStroke(new BasicStroke(4,1,1));g.draw(new Line2D.Double(x-Math.cos(a)*12,y-Math.sin(a)*12,x+Math.cos(a)*(r-32),y+Math.sin(a)*(r-32)));g.fillOval(x-7,y-7,14,14);
    }
}
