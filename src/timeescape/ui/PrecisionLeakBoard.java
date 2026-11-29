package timeescape.ui;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.function.BooleanSupplier;
import javax.swing.*;
import timeescape.puzzle.PrecisionBenchPuzzle;

/** Repair-only drawing, logical hit testing and drag input; no progression mutation. */
final class PrecisionLeakBoard extends JPanel {
 static final Color GOLD=LabTheme.GOLD,TEXT=LabTheme.TEXT,MUTED=LabTheme.MUTED,GREEN=LabTheme.GREEN;
 static final int[][] JOINT={{460,465},{666,464},{723,351}};
 static final int[] TRAY={305,479,653,827,1001};
 static final double[] GASKET_RADII={76,105,132,105,105};
 static final double[] GASKET_THICKNESS={.267,.267,.267,.42,.23};
 final PrecisionBenchPuzzle model;
 final Runnable changed;
 final BooleanSupplier finished;
 final Timer timer;
 boolean pumping,fromFitted;
 int dragging=-1;
 double dragX,dragY,pressY;
 long lastTick;
 String message="손잡이를 아래로 드래그한 뒤 놓아 누출을 확인하세요.";
 PrecisionLeakBoard(PrecisionBenchPuzzle model,BooleanSupplier finished,Runnable changed){
  this.model=model;this.finished=finished;this.changed=changed;setBackground(PuzzleWorkspace.BACK);setName("precision-leak-board");setCursor(GameCursors.interact());
  timer=new Timer(33,e->{long now=System.nanoTime();double dt=lastTick==0?0:(now-lastTick)/1e9;lastTick=now;if(finished.getAsBoolean()||!isShowing()){stop();return;}advance(dt);});
  addHierarchyListener(e->{if((e.getChangeFlags()&HierarchyEvent.SHOWING_CHANGED)!=0){if(isShowing()&&!finished.getAsBoolean()&&model.testing()){lastTick=System.nanoTime();timer.start();}else stop();}});
  MouseAdapter input=new MouseAdapter(){
   public void mousePressed(MouseEvent e){if(finished.getAsBoolean()||!SwingUtilities.isLeftMouseButton(e))return;Point2D p=logical(e.getPoint());double x=p.getX(),y=p.getY();
    if(model.selected()<0){
     if(new Rectangle(180,130,180,170).contains(x,y)){pumping=true;pressY=dragY=y;dragX=x;return;}
     for(int i=0;i<3;i++)if(Point2D.distance(x,y,JOINT[i][0],JOINT[i][1])<=36){if(model.inspect(i))message="크기와 형태를 비교해 패킹을 끼우세요.";else message="먼저 펌프로 가압해 누출 위치를 확인하세요.";changed.run();return;}
    }else{
     for(int i=0;i<5;i++)if(new Rectangle(TRAY[i]-70,467,140,123).contains(x,y)&&model.packingAvailable(i)){dragging=i;fromFitted=false;dragX=x;dragY=y;repaint();return;}
     if(Point2D.distance(x,y,635,251)<=150&&model.fitted(model.selected())>=0){dragging=model.fitted(model.selected());fromFitted=true;dragX=x;dragY=y;repaint();}
    }
   }
   public void mouseDragged(MouseEvent e){if(finished.getAsBoolean()){cancelDrag();return;}Point2D p=logical(e.getPoint());dragX=p.getX();dragY=p.getY();repaint();}
   public void mouseReleased(MouseEvent e){if(!SwingUtilities.isLeftMouseButton(e))return;if(finished.getAsBoolean()){cancelDrag();return;}Point2D p=logical(e.getPoint());
    if(pumping){if(p.getY()-pressY>=55){model.pump();lastTick=System.nanoTime();if(isShowing())timer.start();message=model.allSealed()?"손잡이를 놓았습니다. 압력이 유지되는지 확인합니다.":"공기가 새는 연결부를 눌러 확대하세요.";}else message="손잡이를 조금 더 아래로 당겼다가 놓으세요.";pumping=false;}
    if(dragging>=0){
     if(Point2D.distance(p.getX(),p.getY(),635,251)<=135){if(!fromFitted)model.install(dragging);}
     else if(fromFitted&&new Rectangle(235,467,906,123).contains(p)){model.remove();}
     dragging=-1;fromFitted=false;
    }
    changed.run();
   }
  };addMouseListener(input);addMouseMotionListener(input);
 }
 void advance(double seconds){if(finished.getAsBoolean())return;model.advance(seconds);if(model.ready())message="세 연결부를 밀봉했습니다. 압력이 안정적으로 유지됩니다.";if(!model.testing()){timer.stop();lastTick=0;}changed.run();}
 void cancelDrag(){pumping=false;dragging=-1;fromFitted=false;repaint();}
 void stop(){timer.stop();lastTick=0;cancelDrag();}
 @Override public void removeNotify(){stop();super.removeNotify();}
 double scale(){return Math.min(getWidth()/1220.,getHeight()/600.);}
 Point2D logical(Point p){double s=scale();return s<=0?new Point2D.Double(-1000,-1000):new Point2D.Double((p.x-(getWidth()-1220*s)/2)/s,(p.y-(getHeight()-600*s)/2)/s);}
 Point screen(double x,double y){double s=scale();return new Point((int)Math.round((getWidth()-1220*s)/2+x*s),(int)Math.round((getHeight()-600*s)/2+y*s));}
 protected void paintComponent(Graphics raw){super.paintComponent(raw);Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);double z=scale();if(z<=0){g.dispose();return;}g.translate((getWidth()-1220*z)/2,(getHeight()-600*z)/2);g.scale(z,z);if(model.selected()>=0)install(g);else diagnose(g);g.dispose();}
 static void largeGasket(Graphics2D g,int x,int y,int packing,boolean selected){gasket(g,x,y,GASKET_RADII[packing],packing==3?1:packing==4?2:0,selected);}
 static void t(Graphics2D g,String s,int x,int y,int z,Color c){g.setFont(GameFonts.body(z));g.setColor(c);g.drawString(s,x,y);}
 static void c(Graphics2D g,String s,int x,int y,int z,Color v){g.setFont(GameFonts.body(z));g.setColor(v);LabTheme.center(g,s,x,y);}
 static void line(Graphics2D g,int x,int y,int xx,int yy,Color col){g.setColor(col);g.setStroke(new BasicStroke(1.5f));g.drawLine(x,y,xx,yy);}
 static void gasket(Graphics2D g,double x,double y,double r,int kind,boolean selected){
  double thick=r*(kind==2?.23:kind==1?.42:.267);
  Area ring=new Area(new Ellipse2D.Double(x-r,y-r,r*2,r*2));ring.subtract(new Area(new Ellipse2D.Double(x-r+thick,y-r+thick,2*(r-thick),2*(r-thick))));
  g.setPaint(new GradientPaint((float)(x-r),(float)(y-r),new Color(146,115,75),(float)(x+r),(float)(y+r),new Color(56,42,28)));g.fill(ring);
  g.setColor(new Color(204,171,112));g.setStroke(new BasicStroke(1.2f));g.draw(ring);
  if(kind==1){g.setColor(new Color(52,38,24));g.setStroke(new BasicStroke(4));g.draw(new Ellipse2D.Double(x-r+6,y-r+6,2*r-12,2*r-12));}
  if(kind==2){g.setColor(new Color(219,180,109));for(int i=0;i<4;i++){double a=i*Math.PI/2;g.fill(new Ellipse2D.Double(x+Math.cos(a)*(r-6)-3,y+Math.sin(a)*(r-6)-3,6,6));}}
  if(selected){g.setColor(GOLD);g.setStroke(new BasicStroke(2));g.draw(new Ellipse2D.Double(x-r-8,y-r-8,2*r+16,2*r+16));}
 }
 static void jet(Graphics2D g,int x,int y,double angle){
  Graphics2D a=(Graphics2D)g.create();a.translate(x,y);a.rotate(angle);
  for(int k=-2;k<=2;k++){Path2D p=new Path2D.Double();p.moveTo(0,k*2);p.curveTo(15,k*3,38,k*9,68,k*11);a.setPaint(new GradientPaint(0,0,new Color(198,221,217,220),70,0,new Color(198,221,217,0)));a.setStroke(new BasicStroke(k==0?3.2f:1.7f,1,1));a.draw(p);}a.dispose();
  g.setColor(new Color(234,193,112));g.setStroke(new BasicStroke(2));g.drawOval(x-7,y-7,14,14);
 }
 static void arrow(Graphics2D g,int x,int y,int xx,int yy,Color c){g.setColor(c);g.setStroke(new BasicStroke(2.5f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.drawLine(x,y,xx,yy);double a=Math.atan2(yy-y,xx-x);for(double d:new double[]{-.6,.6})g.draw(new Line2D.Double(xx,yy,xx-13*Math.cos(a+d),yy-13*Math.sin(a+d)));}
  void diagnose(Graphics2D g){
   t(g,!model.ready()?"01 / 누출 확인":"03 / 밀봉 후 재점검",28,34,19,GOLD);
   t(g,!model.ready()?"가압하면 새는 연결부가 드러납니다.":"손잡이를 놓아도 압력이 유지됩니다.",28,65,17,MUTED);
   Graphics2D a=(Graphics2D)g.create();a.translate(125,-25);a.scale(1.3,1.3);PrecisionBenchArt.paint(a,model.inlet(),model.pressure(),false,-1);a.dispose();
   c(g,"주입 압력",499,112,17,MUTED);c(g,"고정 압력",725,83,17,MUTED);
   if(!model.ready()){
    arrow(g,160,165,160,260,GOLD);t(g,"손잡이 드래그",61,291,16,GOLD);
    for(int i=0;i<3;i++)if(model.discovered(i)&&!model.sealed(i)&&model.pressure()>.05)jet(g,JOINT[i][0],JOINT[i][1],new double[]{-2.15,-.45,-.2}[i]);
    line(g,450,465,237,390,GOLD);t(g,"01",201,385,18,GOLD);
    line(g,672,468,1010,440,GOLD);t(g,"02",1021,445,18,GOLD);
    line(g,731,346,876,312,GOLD);t(g,"03",886,317,18,GOLD);
    t(g,model.testing()?(model.allSealed()?"압력 유지 확인 중":"압력이 빠지는 중"):model.allSealed()?"재가압 필요":"펌프로 가압하세요",1012,182,17,GOLD);
    t(g,"연결부를 눌러",1012,217,16,TEXT);t(g,"확대하세요.",1012,244,16,TEXT);
    if(model.testing()&&!model.allSealed())arrow(g,835,206,835,256,new Color(212,162,98));
   }else{
    for(int[] p:new int[][]{{460,465},{666,464},{723,351}}){g.setColor(new Color(37,46,34));g.fillOval(p[0]-10,p[1]-10,20,20);g.setColor(GREEN);g.setStroke(new BasicStroke(2));g.drawOval(p[0]-10,p[1]-10,20,20);g.drawLine(p[0]-5,p[1],p[0]-1,p[1]+4);g.drawLine(p[0]-1,p[1]+4,p[0]+6,p[1]-5);}
    t(g,"누출 없음",1012,182,18,GREEN);t(g,"고정 압력 유지",1012,218,16,TEXT);
   }
   t(g,message,28,581,17,model.ready()?GREEN:MUTED);
   if(pumping){g.setColor(GOLD);g.fillOval(151,165+(int)Math.min(95,Math.max(0,dragY-pressY))-7,16,16);}
  }
  void install(Graphics2D g){
   t(g,"02 / 연결부 밀봉",28,34,19,GOLD);t(g,"압력을 뺀 상태에서 패킹을 끼웁니다.",28,65,17,MUTED);
   // Unmodified equipment provides context; enlargement is a purpose-built readable diagram.
   Graphics2D a=(Graphics2D)g.create();a.translate(6,103);a.scale(.58,.58);PrecisionBenchArt.paint(a,0,0,false,-1);a.dispose();
   g.setColor(GOLD);g.setStroke(new BasicStroke(2));int j=model.selected();int[] jp=JOINT[j];int mx=(int)(28+(jp[0]-174)*.58/1.3), my=(int)(144+(jp[1]-66)*.58/1.3);g.drawOval(mx-20,my-20,40,40);line(g,mx+20,my,315,332,GOLD);line(g,315,332,426,222,GOLD);
   t(g,"연결부 "+(model.selected()+1),62,402,18,GOLD);t(g,"확대한 모습",62,429,16,MUTED);
   // Front face of brass fitting with exposed annular groove.
   int x=635,y=251,r=150; int wanted=new int[]{1,3,4}[model.selected()]; double hole=GASKET_RADII[wanted]*(1-GASKET_THICKNESS[wanted]);
   g.setPaint(new LinearGradientPaint(x-r,y-r,x+r,y+r,new float[]{0,.3f,.65f,1},new Color[]{new Color(82,55,29),new Color(190,149,84),new Color(107,72,36),new Color(205,165,96)}));g.fillOval(x-r,y-r,r*2,r*2);
   g.setColor(new Color(221,186,126));g.setStroke(new BasicStroke(2));g.drawOval(x-r,y-r,r*2,r*2);
   g.setColor(new Color(35,27,21));g.fillOval(x-109,y-109,218,218);
   g.setColor(new Color(177,134,73));g.fill(new Ellipse2D.Double(x-hole,y-hole,2*hole,2*hole));g.setColor(new Color(11,16,17));g.fillOval(x-57,y-57,114,114);
   for(int i=0;i<6;i++){double ang=i*Math.PI/3;int bx=x+(int)(Math.cos(ang)*129),by=y+(int)(Math.sin(ang)*129);g.setColor(new Color(47,36,26));g.fillOval(bx-6,by-6,12,12);line(g,bx-3,by-2,bx+3,by+2,new Color(202,167,105));}
   line(g,710,175,825,127,GOLD);t(g,"패킹 홈",838,132,18,GOLD);
   t(g,"지름과 두께를",1000,222,18,TEXT);t(g,"홈에 맞추세요.",1000,253,18,TEXT);
   if(wanted==3){g.setColor(new Color(150,118,73));g.setStroke(new BasicStroke(2));g.drawOval(x-101,y-101,202,202);}
   if(wanted==4){g.setColor(new Color(12,17,18));for(int k=0;k<4;k++){double ang=k*Math.PI/2;g.fillOval(x+(int)(Math.cos(ang)*99)-8,y+(int)(Math.sin(ang)*99)-8,16,16);}}
   int fitted=model.fitted(model.selected());
   if(fitted>=0&&!(dragging>=0&&fromFitted))largeGasket(g,x,y,fitted,false);
   if(fitted>=0&&dragging<0)c(g,model.sealed(model.selected())?"홈에 밀착되었습니다. 재가압으로 확인하세요.":"홈과 맞지 않습니다. 패킹을 다시 꺼내세요.",760,423,17,model.sealed(model.selected())?GREEN:GOLD);
   line(g,28,448,1192,448,new Color(65,84,87));t(g,"패킹 트레이",28,483,17,GOLD);
   int[] xs={305,479,653,827,1001};int[] rs={27,37,47,38,32};
   for(int i=0;i<5;i++){g.setStroke(new BasicStroke(1));g.setColor(new Color(21,30,32));g.fillRoundRect(xs[i]-70,467,140,123,8,8);g.setColor(new Color(65,80,79));g.drawRoundRect(xs[i]-70,467,140,123,8,8);
    if(!model.packingAvailable(i)||dragging==i){g.setColor(new Color(90,94,81));g.setStroke(new BasicStroke(1.3f,0,0,1,new float[]{3,5},0));g.drawOval(xs[i]-rs[i],525-rs[i],rs[i]*2,rs[i]*2);g.setStroke(new BasicStroke(1));}else gasket(g,xs[i],525,rs[i],i==3?1:i==4?2:0,false);
    c(g,new String[]{"작은 평패킹","중간 평패킹","큰 평패킹","두꺼운 패킹","턱이 있는 패킹"}[i],xs[i],580,14,dragging==i?GOLD:MUTED);
   }
   if(dragging>=0)largeGasket(g,(int)dragX,(int)dragY,dragging,true);

  }
}

