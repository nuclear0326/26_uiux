package timeescape.ui;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

/** Static dial artwork is cached separately from the moving opaque hands. */
final class ClockDialRenderer {
    private ClockDialRenderer() { }
    static final double HOUR_LENGTH=.55, MINUTE_LENGTH=.73;
    private static final class Texture {
        static final BufferedImage IMAGE=load();
        private static BufferedImage load(){
            try(var in=ClockDialRenderer.class.getResourceAsStream("/assets/images/clock_focus_body.png")){
                if(in==null)throw new IOException("Missing clock body");
                BufferedImage image=ImageIO.read(in);if(image==null)throw new IOException("Invalid clock body");return image;
            }catch(IOException e){throw new IllegalStateException(e);}
        }
    }
    record Geometry(double cx,double cy,double size,double radius) { }
    static Geometry geometry(int w,int h){double size=Math.max(1,Math.min(w,h)-8);return new Geometry(w/2.0,h/2.0,size,size*.375);}
    static BufferedImage face(int pixels){
        BufferedImage image=new BufferedImage(pixels,pixels,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=image.createGraphics();LabTheme.quality(g);g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(Texture.IMAGE,0,0,pixels,pixels,null);double r=pixels*.375,c=pixels/2.0;
        g.setColor(new Color(45,37,27));
        for(int i=0;i<60;i++){
            double a=i*Math.PI/30,outer=r*.97,inner=r*(i%5==0?.91:.94);
            g.setStroke(new BasicStroke((float)Math.max(1,pixels*(i%5==0?.0035:.0015))));
            g.draw(new Line2D.Double(c+Math.sin(a)*inner,c-Math.cos(a)*inner,c+Math.sin(a)*outer,c-Math.cos(a)*outer));
        }
        g.setFont(GameFonts.title((float)(r*.17)));
        for(int i=1;i<=12;i++){
            double a=i*Math.PI/6;int x=(int)Math.round(c+Math.sin(a)*r*.79),y=(int)Math.round(c-Math.cos(a)*r*.79);
            FontMetrics fm=g.getFontMetrics();LabTheme.center(g,Integer.toString(i),x,y+(fm.getAscent()-fm.getDescent())/2);
        }
        g.dispose();return image;
    }
    static void hand(Graphics2D target,Geometry d,double angle,boolean hour,boolean active){
        Graphics2D g=(Graphics2D)target.create();g.translate(d.cx,d.cy);g.rotate(angle);
        double length=d.radius*(hour?HOUR_LENGTH:MINUTE_LENGTH),half=d.radius*(hour?.015:.009);
        Path2D p=new Path2D.Double();p.moveTo(0,-length);p.lineTo(half,-length*.32);p.lineTo(half*.65,length*.07);p.lineTo(-half*.65,length*.07);p.lineTo(-half,-length*.32);p.closePath();
        Graphics2D shadow=(Graphics2D)g.create();shadow.translate(1.6,2.1);shadow.setColor(new Color(0,0,0,60));shadow.fill(p);shadow.dispose();
        if(active){g.setColor(new Color(188,139,57,90));g.setStroke(new BasicStroke(5));g.draw(p);}
        g.setPaint(new GradientPaint((float)-half,0,new Color(20,22,20),(float)half,0,new Color(67,62,49)));g.fill(p);
        g.setColor(new Color(24,24,20));g.setStroke(new BasicStroke(.8f));g.draw(p);g.dispose();
    }
    static void hub(Graphics2D g,Geometry d){
        float r=(float)Math.max(4,d.radius*.034);g.setPaint(new RadialGradientPaint(new Point2D.Double(d.cx-1,d.cy-1),r,new float[]{0,1},new Color[]{new Color(156,119,65),new Color(47,36,23)}));
        g.fill(new Ellipse2D.Double(d.cx-r,d.cy-r,r*2,r*2));g.setColor(new Color(36,29,21));g.draw(new Ellipse2D.Double(d.cx-r,d.cy-r,r*2,r*2));
    }
}
