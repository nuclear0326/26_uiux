package timeescape.ui;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
/** Approved core cross-section, generated once and shared by puzzle and inventory. */
final class CoreBlueprintDrawing {
 private static final class Holder {static final BufferedImage IMAGE=create();}
 static BufferedImage image(){return Holder.IMAGE;}
 static final Color INK=new Color(62,55,41),FAINT=new Color(99,85,60,100);
 static void text(Graphics2D g,String s,int x,int y,int size,Color color){g.setFont(GameFonts.body(size));g.setColor(color);g.drawString(s,x,y);}
 static void route(Graphics2D g,int... xy){Path2D p=new Path2D.Double();p.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)p.lineTo(xy[i],xy[i+1]);g.draw(p);}
 static BufferedImage create(){
  BufferedImage im=new BufferedImage(1260,1260,BufferedImage.TYPE_INT_RGB);Graphics2D g=im.createGraphics();LabTheme.quality(g);g.scale(3,3);g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,RenderingHints.VALUE_FRACTIONALMETRICS_ON);
  // Existing notebook paper establishes the same age and material as the laboratory.
  BufferedImage paper=NotebookStyle.PAPER_IMAGE;
  g.drawImage(paper,0,0,420,420,60,70,paper.getWidth()-60,paper.getHeight()-70,null);
  g.setColor(new Color(81,63,33,24));g.fillRect(0,0,420,420);
  g.setColor(FAINT);g.setStroke(new BasicStroke(.65f));g.drawRect(15,15,390,390);
  for(int i=35;i<400;i+=20){g.setColor(new Color(96,78,48,16));g.drawLine(i,22,i,398);g.drawLine(22,i,398,i);}
  g.setFont(GameFonts.title(18));g.setColor(INK);g.drawString("에너지 코어",151,48);
  text(g,"코어 단면도",157,70,16,INK);
  g.setColor(INK);g.setStroke(new BasicStroke(1.5f));
  // The cutaway is asymmetric so continuation, not interchangeable rings, supplies clues.
  g.drawRoundRect(106,93,168,240,14,14);g.drawRoundRect(113,100,154,226,9,9);
  g.drawOval(126,137,128,158);g.drawOval(138,148,104,136);
  g.drawRect(171,171,39,85);g.drawOval(178,179,25,25);g.drawOval(178,218,25,25);
  g.setStroke(new BasicStroke(.8f));
  for(int y=154;y<282;y+=10){g.drawLine(120,y,132,y-6);g.drawLine(249,y,263,y-6);}
  for(int y=163;y<283;y+=18){g.drawArc(140,y,31,14,90,180);g.drawArc(210,y,31,14,-90,180);}
  for(int x:new int[]{120,260})for(int y:new int[]{109,316})g.drawOval(x-3,y-3,6,6);
  g.setStroke(new BasicStroke(1.3f));g.drawRect(163,87,54,13);g.drawRect(167,326,46,13);
  route(g,72,124,91,124,91,185,138,185);route(g,72,136,82,136,82,294,126,294);
  g.drawRect(29,101,43,55);for(int y=111;y<150;y+=8)g.drawLine(36,y,65,y);
  text(g,"입력",29,93,16,INK);
  g.drawRect(299,154,85,81);g.drawLine(308,223,375,223);g.drawLine(308,223,308,164);
  Path2D wave=new Path2D.Double();for(int x=0;x<64;x++){double y=193-20*Math.sin(x*.14);if(x==0)wave.moveTo(310+x,y);else wave.lineTo(310+x,y);}g.draw(wave);
  route(g,254,200,285,200,285,176,299,176);route(g,254,213,278,213,278,244,355,244,355,235);
  text(g,"안정화",307,267,16,INK);
  g.drawRect(317,55,62,54);for(int x=326;x<374;x+=9)g.drawArc(x,63,13,37,90,180);
  route(g,274,120,293,120,293,82,317,82);route(g,379,82,389,82,389,125,355,125,355,154);
  text(g,"출력",324,45,16,INK);
  g.drawOval(32,249,45,45);g.drawOval(41,258,27,27);g.drawLine(54,272,61,259);
  route(g,54,249,54,218,91,218);route(g,77,272,96,272,96,310,106,310);
  text(g,"압력",31,317,16,INK);
  g.drawRect(305,286,68,44);for(int x=314;x<367;x+=12){g.drawRect(x,295,6,26);}
  route(g,267,301,288,301,288,307,305,307);route(g,339,330,339,349,190,349,190,339);
  // Direction marks and fine dimension lines continue across piece boundaries.
  g.fillPolygon(new int[]{90,86,94},new int[]{184,176,176},3);g.fillPolygon(new int[]{287,279,279},new int[]{244,240,248},3);
  g.setColor(FAINT);g.setStroke(new BasicStroke(.7f));g.drawLine(106,89,106,77);g.drawLine(274,89,274,77);g.drawLine(106,82,274,82);
  for(int x:new int[]{106,274})g.drawLine(x-3,85,x+3,79);
  g.drawLine(190,110,190,329);g.drawLine(118,214,267,214);
  g.setColor(INK);g.drawRect(28,365,364,31);g.drawLine(140,365,140,396);g.drawLine(280,365,280,396);
  text(g,"이론 설계",37,387,16,INK);text(g,"제작 미완",169,387,16,INK);text(g,"설계 원본",305,387,16,INK);
  g.setColor(new Color(86,62,27,28));g.setStroke(new BasicStroke(1));g.drawLine(140,18,139,401);g.drawLine(280,18,281,401);g.drawLine(16,140,403,139);g.drawLine(16,280,403,281);
  g.dispose();return im;
 }
}
