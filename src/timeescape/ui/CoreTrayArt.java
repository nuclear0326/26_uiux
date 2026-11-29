package timeescape.ui;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

/** Shared approved tray artwork. Cutouts are cached once, not rebuilt during dragging. */
final class CoreTrayArt {
    static final BufferedImage ORIGINAL=load("core_tray.png"),EMPTY=load("core_tray_empty.png");
    static final Shape CORE=coreShape();
    static final Shape MODULE=poly(165,425,222,425,222,449,238,449,245,462,245,622,229,622,229,655,163,655,163,623,143,623,143,462,151,450,165,450);
    static final Shape TOP_LEFT=poly(459,292,547,292,547,305,600,305,600,350,574,350,574,427,519,427,519,352,459,352);
    static final Shape BOTTOM_LEFT=poly(459,674,519,674,519,600,575,600,575,653,600,653,600,714,547,714,547,726,459,726);
    static final Shape[] LATCHES={TOP_LEFT,mirror(TOP_LEFT),BOTTOM_LEFT,mirror(BOTTOM_LEFT)};
    static final BufferedImage CORE_IMAGE=cut(CORE),MODULE_IMAGE=cut(MODULE);
    static final BufferedImage[] LATCH_IMAGES={cut(LATCHES[0]),cut(LATCHES[1]),cut(LATCHES[2]),cut(LATCHES[3])};
    private static BufferedImage load(String name){try(var in=CoreTrayArt.class.getResourceAsStream("/assets/images/"+name)){if(in==null)throw new IllegalStateException(name);BufferedImage image=ImageIO.read(in);if(image==null)throw new IllegalStateException(name);return image;}catch(java.io.IOException e){throw new IllegalStateException(name,e);}}
    private static Shape coreShape(){Area a=new Area(new RoundRectangle2D.Double(337,441,834,155,64,64));a.add(new Area(new RoundRectangle2D.Double(381,405,62,108,22,22)));a.add(new Area(new RoundRectangle2D.Double(1066,405,64,108,22,22)));return a;}
    static Shape poly(int... xy){Path2D p=new Path2D.Double();p.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)p.lineTo(xy[i],xy[i+1]);p.closePath();return p;}
    static Shape mirror(Shape shape){return new AffineTransform(-1,0,0,1,1532,0).createTransformedShape(shape);}
    private static BufferedImage cut(Shape shape){Rectangle b=shape.getBounds();BufferedImage im=new BufferedImage(b.width,b.height,BufferedImage.TYPE_INT_ARGB);Graphics2D g=im.createGraphics();LabTheme.quality(g);g.translate(-b.x,-b.y);g.setColor(Color.WHITE);g.fill(shape);g.setComposite(AlphaComposite.SrcIn);g.drawImage(ORIGINAL,0,0,null);g.dispose();return im;}
    static void latch(Graphics2D g,int i,double dx){Rectangle b=LATCHES[i].getBounds();g.drawImage(LATCH_IMAGES[i],(int)Math.round(b.x+dx),b.y,null);}
    static AffineTransform liftTransform(double fraction){double t=Math.max(0,Math.min(1,fraction));AffineTransform a=new AffineTransform();a.translate(754,520-110*t);a.scale(1+.08*t,1+.08*t);a.translate(-754,-520);return a;}
    static void core(Graphics2D g,double fraction){double t=Math.max(0,Math.min(1,fraction));if(t>0){for(int i=8;i>=0;i--){g.setColor(new Color(0,0,0,(int)(5+8*t)));g.fillOval(350-i*3,520-i,808+i*6,76+i*3);}}Graphics2D p=(Graphics2D)g.create();p.transform(liftTransform(t));Rectangle b=CORE.getBounds();p.drawImage(CORE_IMAGE,b.x,b.y,null);p.dispose();}
    static void module(Graphics2D g,double cx,double cy,int width,int height){g.drawImage(MODULE_IMAGE,(int)Math.round(cx-width/2.),(int)Math.round(cy-height/2.),width,height,null);}
    static void seatedModule(Graphics2D g){Rectangle b=MODULE.getBounds();g.drawImage(MODULE_IMAGE,b.x,b.y,null);g.setColor(new Color(109,195,178,140));g.fillRoundRect(177,585,27,5,3,3);}
    static void inventoryModule(Graphics2D g,int x,int y){module(g,x+33,y+22,37,84);}
}
