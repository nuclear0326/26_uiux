package timeescape.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import javax.swing.*;
import timeescape.puzzle.FutureLadderPuzzle;

/** Cached metal board, direct gap input, and a localized moving energy pulse. */
final class FutureLadderBoard extends JPanel {
    private final FutureLadderPuzzle model;
    private final BooleanSupplier locked;
    private final Consumer<String> feedback;
    private BufferedImage surface;
    private int hoverRow=-1,hoverGap=-1;
    private FutureLadderPuzzle.Route route;
    private double travelled;
    FutureLadderBoard(FutureLadderPuzzle model,BooleanSupplier locked,Consumer<String> feedback){
        this.model=model;this.locked=locked;this.feedback=feedback;
        setName("future-ladder-board");setOpaque(false);setPreferredSize(new Dimension(900,500));
        setToolTipText("빈 줄의 레일 사이를 클릭해 배치하거나 제거합니다. 볼트가 있는 사다리는 고정되어 있습니다.");
        MouseAdapter mouse=new MouseAdapter(){
            @Override public void mousePressed(MouseEvent e){
                if(!SwingUtilities.isLeftMouseButton(e)||locked.getAsBoolean())return;
                int[] cell=cell(e.getPoint());if(cell==null)return;
                if(!model.editable(cell[0])){feedback.accept("볼트로 고정된 사다리는 변경할 수 없습니다.");return;}
                if(model.toggle(cell[0],cell[1])){clearEnergy();invalidateSurface();feedback.accept("배치를 마치면 코어 낙하를 누르세요.");}
            }
            @Override public void mouseMoved(MouseEvent e){
                int[] cell=cell(e.getPoint());hoverRow=cell==null?-1:cell[0];hoverGap=cell==null?-1:cell[1];
                setCursor(!locked.getAsBoolean()&&model.editable(hoverRow)?GameCursors.interact():GameCursors.normal());repaint();
            }
            @Override public void mouseExited(MouseEvent e){hoverRow=hoverGap=-1;repaint();}
        };
        addMouseListener(mouse);addMouseMotionListener(mouse);
    }
    record Geometry(double left,double gap,double top,double step,double bottom){
        double x(double lane){return left+lane*gap;}
        double y(double row){return top+row*step;}
    }
    Geometry geometry(){double left=Math.max(85,getWidth()*.115),right=getWidth()-Math.max(65,getWidth()*.09);double top=53,bottom=getHeight()-59;return new Geometry(left,(right-left)/4,top,(bottom-top)/9,bottom);}
    Point gapCenter(int row,int gap){var d=geometry();return new Point((int)Math.round(d.x(gap+.5)),(int)Math.round(d.y(row+1)));}
    private int[] cell(Point p){
        var d=geometry();if(d.step<=0||d.gap<=0)return null;
        int row=(int)Math.round((p.y-d.top)/d.step)-1,gap=(int)Math.floor((p.x-d.left)/d.gap);
        if(row<0||row>=8||gap<0||gap>=4||Math.abs(p.y-d.y(row+1))>Math.min(16,d.step*.38))return null;
        double offset=p.x-d.x(gap);return offset>14&&offset<d.gap-14?new int[]{row,gap}:null;
    }
    void invalidateSurface(){surface=null;repaint();}
    void showEnergy(FutureLadderPuzzle.Route route,double travelled){this.route=route;this.travelled=travelled;repaint();}
    void clearEnergy(){route=null;travelled=0;repaint();}
    @Override protected void paintComponent(Graphics raw){
        super.paintComponent(raw);Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);
        if(getWidth()<1||getHeight()<1){g.dispose();return;}
        double scale=Math.abs(g.getTransform().getScaleX());int pw=Math.max(1,(int)Math.ceil(getWidth()*scale)),ph=Math.max(1,(int)Math.ceil(getHeight()*scale));
        if(surface==null||surface.getWidth()!=pw||surface.getHeight()!=ph){
            surface=new BufferedImage(pw,ph,BufferedImage.TYPE_INT_RGB);Graphics2D s=surface.createGraphics();s.scale(scale,scale);LabTheme.quality(s);paintSurface(s);s.dispose();
        }
        g.drawImage(surface,0,0,getWidth(),getHeight(),null);var d=geometry();
        if(!locked.getAsBoolean()&&model.editable(hoverRow)&&hoverGap>=0){
            double x=d.x(hoverGap)+12,y=d.y(hoverRow+1);g.setColor(new Color(207,185,139,85));g.setStroke(new BasicStroke(2));g.draw(new RoundRectangle2D.Double(x,y-6,d.gap-24,12,3,3));
        }
        if(route!=null)paintEnergy(g,d);g.dispose();
    }
    private void paintSurface(Graphics2D g){
        int w=getWidth(),h=getHeight();var d=geometry();
        g.setPaint(new GradientPaint(0,0,new Color(22,29,30),w,h,new Color(12,19,21)));g.fillRect(0,0,w,h);
        g.setColor(new Color(196,205,199,5));for(int y=2;y<h;y+=3)g.drawLine(0,y,w,y);
        g.setColor(new Color(104,94,71));g.drawRoundRect(w/2-90,4,180,29,7,7);g.setFont(GameFonts.button(15));g.setColor(LabTheme.TEXT);LabTheme.center(g,"고정 사다리 8개",w/2,24);
        for(int row=0;row<8;row++){
            double y=d.y(row+1);g.setFont(GameFonts.body(17));g.setColor(LabTheme.TEXT);LabTheme.center(g,String.format(java.util.Locale.ROOT,"%02d",row+1),(int)d.left-44,(int)y+6);
            if(model.editable(row))for(int gap=0;gap<4;gap++){
                g.setColor(new Color(100,109,107));g.setStroke(new BasicStroke(1,0,0,10,new float[]{3,7},0));g.draw(new Line2D.Double(d.x(gap)+28,y,d.x(gap+1)-28,y));
            }
        }
        g.setStroke(new BasicStroke(1));
        for(int lane=0;lane<5;lane++){
            double x=d.x(lane);g.setColor(new Color(0,0,0,120));g.fill(new RoundRectangle2D.Double(x-13,d.top+4,29,d.bottom-d.top+7,9,9));
            g.setPaint(new LinearGradientPaint(new Point2D.Double(x-10,0),new Point2D.Double(x+10,0),new float[]{0,.18f,.4f,.7f,1},new Color[]{new Color(43,49,49),new Color(132,141,137),new Color(44,51,51),new Color(18,25,26),new Color(97,108,106)}));
            g.fill(new RoundRectangle2D.Double(x-10,d.top,20,d.bottom-d.top,7,7));g.setColor(new Color(10,17,19));g.fill(new RoundRectangle2D.Double(x-3,d.top+3,6,d.bottom-d.top-6,3,3));
            metal(g,x-19,d.top-9,38,16,false);bolt(g,x-13,d.top-1);bolt(g,x+13,d.top-1);
            metal(g,x-21,d.bottom-6,42,16,false);
            double rw=Math.min(110,d.gap*.80);metal(g,x-rw/2,d.bottom+12,rw,31,lane==2);
            g.setFont(GameFonts.button(15));g.setColor(lane==2?new Color(246,209,139):LabTheme.TEXT);LabTheme.center(g,"수신부 "+(lane+1),(int)x,(int)d.bottom+33);
        }
        for(int row=0;row<8;row++)for(int gap=0;gap<4;gap++)if(model.present(row,gap)){
            double x=d.x(gap)+8,y=d.y(row+1);boolean fixed=model.fixed(row,gap);
            metal(g,x,y-6,d.gap-16,12,!fixed);
            if(fixed){bolt(g,x+7,y);bolt(g,x+d.gap-23,y);}else{g.setColor(LabTheme.GOLD);g.draw(new Line2D.Double(x+7,y-3,x+7,y+3));g.draw(new Line2D.Double(x+d.gap-23,y-3,x+d.gap-23,y+3));}
        }
        double x=d.x(0),y=d.top-20;
        g.setPaint(new RadialGradientPaint(new Point2D.Double(x-5,y-6),23,new float[]{0,.25f,.68f,1},new Color[]{new Color(170,198,202),new Color(51,79,85),new Color(23,44,50),new Color(9,20,24)}));g.fill(new Ellipse2D.Double(x-16,y-16,32,32));g.setColor(new Color(139,157,155));g.draw(new Ellipse2D.Double(x-16,y-16,32,32));g.setColor(new Color(217,230,225,150));g.fill(new Ellipse2D.Double(x-7,y-11,5,3));
    }
    private void metal(Graphics2D g,double x,double y,double w,double h,boolean warm){
        g.setColor(new Color(0,0,0,105));g.fill(new RoundRectangle2D.Double(x+1,y+3,w,h,5,5));
        g.setPaint(new GradientPaint(0,(float)y,warm?new Color(104,93,69):new Color(117,126,122),0,(float)(y+h),new Color(28,35,36)));g.fill(new RoundRectangle2D.Double(x,y,w,h,4,4));g.setColor(warm?new Color(193,156,87):new Color(126,135,129));g.setStroke(new BasicStroke(1));g.draw(new RoundRectangle2D.Double(x,y,w,h,4,4));
        g.setColor(new Color(209,213,194,35));g.draw(new Line2D.Double(x+5,y+2,x+w-5,y+2));
    }
    private void bolt(Graphics2D g,double x,double y){
        g.setColor(new Color(12,18,19));g.fill(new Ellipse2D.Double(x-5,y-4,10,10));g.setPaint(new GradientPaint((float)x,(float)y-4,new Color(204,200,177),(float)x,(float)y+4,new Color(71,76,71)));g.fill(new Ellipse2D.Double(x-4,y-4,8,8));g.setColor(new Color(27,32,31));g.draw(new Line2D.Double(x-2,y+2,x+2,y-2));
    }
    private void paintEnergy(Graphics2D g,Geometry d){
        // Draw just the moving head and short tail, never the entire route.
        for(int i=0;i<22;i++){
            double distance=travelled-i*.018;if(distance<0)break;var p=route.at(distance);float a=(1-i/22f)*.55f;
            g.setColor(new Color(.08f,.66f,1f,a));double radius=5-i*.11;g.fill(new Ellipse2D.Double(d.x(p.lane())-radius,d.y(p.row())-radius,radius*2,radius*2));
        }
        var head=route.at(travelled);float x=(float)d.x(head.lane()),y=(float)d.y(head.row());
        g.setPaint(new RadialGradientPaint(x,y,19,new float[]{0,.19f,.4f,1},new Color[]{new Color(226,250,255),new Color(95,212,255,240),new Color(15,155,255,95),new Color(0,100,255,0)}));g.fill(new Ellipse2D.Float(x-19,y-19,38,38));
    }
}
