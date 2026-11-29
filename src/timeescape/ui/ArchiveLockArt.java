package timeescape.ui;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.Random;
import timeescape.puzzle.ArchiveLockPuzzle;
/** Original approved artwork, shared by live painting and headless previews. */
final class ArchiveLockArt {
 static final int[] XS={234,382,530,678,826};
 static void text(Graphics2D g,String s,int x,int y,int size,Color color){g.setFont(GameFonts.body(size));g.setColor(color);g.drawString(s,x,y);}
 static void center(Graphics2D g,String s,int x,int y,int size,Color color){g.setFont(GameFonts.button(size));g.setColor(color);LabTheme.center(g,s,x,y);}
 static void screw(Graphics2D g,int x,int y){g.setColor(new Color(9,14,16));g.fillOval(x-7,y-6,15,15);g.setPaint(new GradientPaint(x-6,y-6,new Color(132,124,104),x+6,y+6,new Color(48,51,45)));g.fillOval(x-6,y-7,13,13);g.setStroke(new BasicStroke(2));g.setColor(new Color(22,29,28));g.drawLine(x-3,y+3,x+3,y-3);}
 private static final java.util.Map<String,BufferedImage> GRAIN=new java.util.HashMap<>();
 static void texture(Graphics2D g,int x,int y,int w,int h,long seed){
  String key=w+":"+h+":"+seed;
  BufferedImage grain=GRAIN.computeIfAbsent(key,k->{BufferedImage im=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);Graphics2D p=im.createGraphics();Random rand=new Random(seed);
   for(int i=0;i<1400;i++){int px=rand.nextInt(w),py=rand.nextInt(h);p.setColor(new Color(193,172,128,rand.nextInt(15)+4));p.drawLine(px,py,px+rand.nextInt(12),py);}p.dispose();return im;});
  g.drawImage(grain,x,y,null);
 }
 static void pin(Graphics2D raw,int x,int notch,int type,int number){
  Graphics2D g=(Graphics2D)raw.create();int top=notch-ArchiveLockPuzzle.gateOffset(number-1),bottom=top+ArchiveLockPuzzle.BODY_HEIGHT;
  // Recess and guide rails are stationary; the pin and its notch move together.
  g.setPaint(new GradientPaint(x-53,0,new Color(7,13,16),x+52,0,new Color(31,40,41)));g.fillRoundRect(x-53,78,106,319,12,12);
  g.setColor(new Color(76,80,69));g.drawRoundRect(x-53,78,106,319,12,12);
  g.setColor(new Color(31,39,40));g.fillRect(x-33,91,66,292);
  g.setStroke(new BasicStroke(1));g.setColor(new Color(77,86,80));for(int y=100;y<=378;y+=18){g.drawLine(x-46,y,x-37,y);g.drawLine(x+37,y,x+46,y);}
  // Steel spring stays anchored to the housing.
  Path2D spring=new Path2D.Double();spring.moveTo(x,91);int end=Math.max(92,top-5);for(int j=0;top>96&&j<12;j++)spring.lineTo(x+(j%2==0?-13:13),92+(end-92)*j/11.0);spring.lineTo(x,top);
  g.setStroke(new BasicStroke(3));g.setColor(new Color(108,117,113));g.draw(spring);g.setStroke(new BasicStroke(1));
  Path2D p=new Path2D.Double();p.moveTo(x-24,top);p.lineTo(x+24,top);p.lineTo(x+29,top+6);p.lineTo(x+29,notch-9);p.lineTo(x+16,notch-9);p.lineTo(x+16,notch+9);p.lineTo(x+29,notch+9);p.lineTo(x+29,bottom-7);p.lineTo(x+22,bottom);p.lineTo(x-22,bottom);p.lineTo(x-29,bottom-7);p.lineTo(x-29,notch+9);p.lineTo(x-16,notch+9);p.lineTo(x-16,notch-9);p.lineTo(x-29,notch-9);p.lineTo(x-29,top+6);p.closePath();
  g.setColor(new Color(0,0,0,145));g.translate(4,5);g.fill(p);g.translate(-4,-5);
  g.setPaint(new LinearGradientPaint(x-29,0,x+29,0,new float[]{0,.22f,.55f,.83f,1},new Color[]{new Color(76,68,50),new Color(193,164,108),new Color(137,117,79),new Color(156,135,91),new Color(67,64,51)}));g.fill(p);
  g.setColor(type==1?new Color(144,199,167):type==2?LabTheme.GOLD:new Color(142,130,104));g.draw(p);
  Shape clip=g.getClip();g.clip(p);texture(g,x-29,top,58,bottom-top,21+number);g.setClip(clip);
  g.setColor(new Color(11,21,24));g.fillRoundRect(x-15,notch-7,30,14,3,3);g.setColor(type==1?LabTheme.GREEN:type==3?new Color(206,139,112):new Color(181,165,126));g.drawLine(x-15,notch+8,x+15,notch+8);
  center(g,String.format("%02d",number),x,55,17,LabTheme.TEXT);
  if(type==1){g.setColor(LabTheme.GREEN);g.setStroke(new BasicStroke(2));g.drawLine(x-12,410,x-5,416);g.drawLine(x-5,416,x+10,402);center(g,"고정",x,444,16,LabTheme.GREEN);}
  else if(type==2){center(g,"조정 중",x,444,16,LabTheme.GOLD);g.setColor(LabTheme.GOLD);g.drawLine(x+65,notch-36,x+65,notch+36);g.drawLine(x+60,notch-29,x+65,notch-36);g.drawLine(x+70,notch-29,x+65,notch-36);g.drawLine(x+60,notch+29,x+65,notch+36);g.drawLine(x+70,notch+29,x+65,notch+36);}
  else if(type==3)center(g,"너무 높음",x,444,16,new Color(216,151,120));
  else center(g,"미고정",x,444,16,LabTheme.MUTED);
  g.dispose();
 }
 static void target(Graphics2D g,int x1,int x2,int y){g.setColor(new Color(196,183,143,135));g.setStroke(new BasicStroke(1.2f,BasicStroke.CAP_BUTT,BasicStroke.JOIN_MITER,10,new float[]{5,6},0));g.drawLine(x1,y,x2,y);g.setStroke(new BasicStroke(1));}

 static void paint(Graphics2D g,ArchiveLockPuzzle model,int selected,String message){
   text(g,"내부 잠금장치",30,30,17,LabTheme.MUTED);
   g.setColor(new Color(0,0,0,120));g.fillRoundRect(53,58,947,439,22,22);
   g.setPaint(new GradientPaint(0,52,new Color(56,60,54),0,480,new Color(27,35,36)));g.fillRoundRect(45,50,950,438,16,16);texture(g,52,57,936,423,78);
   g.setColor(new Color(130,118,89));g.drawRoundRect(45,50,950,438,16,16);g.setColor(new Color(13,23,27));g.fillRoundRect(66,71,908,394,9,9);
   for(int x:new int[]{61,979})for(int y:new int[]{67,471})screw(g,x,y);
   g.translate(0,28);
   for(int i=0;i<5;i++)pin(g,XS[i],(int)Math.round(model.position(i)),model.fixed(i)?1:selected==i?(model.position(i)<218?3:2):0,i+1);
   target(g,85,954,225);
   g.setColor(LabTheme.GOLD);g.fillPolygon(new int[]{92,108,92},new int[]{217,225,233},3);text(g,"기준선",82,205,16,LabTheme.TEXT);
   if(selected>=0){int x=XS[selected],y=(int)model.bodyBottom(selected);
    g.setColor(new Color(179,184,172));g.setStroke(new BasicStroke(5,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.drawLine(x,y,x,y+17);g.drawLine(x,y+17,x+32,y+38);g.drawLine(x+32,y+38,x+81,y+38);
    g.setPaint(new GradientPaint(x+67,y+24,new Color(101,80,56),x+67,y+51,new Color(47,41,34)));g.fillRoundRect(x+67,y+26,91,24,8,8);g.setColor(new Color(142,118,81));g.setStroke(new BasicStroke(1));g.drawRoundRect(x+67,y+26,91,24,8,8);
   }
   g.translate(0,-28);center(g,message,520,519,17,model.allFixed()?LabTheme.GREEN:LabTheme.MUTED);
 }
}
