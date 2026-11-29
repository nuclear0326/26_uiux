package timeescape.ui;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.function.BooleanSupplier;
import javax.swing.*;
import timeescape.puzzle.FutureAssemblyPuzzle;

/** Clickable metal cartridges. The circuit and its artwork share the same port mask. */
final class FutureAssemblyBoard extends JPanel {
    private final FutureAssemblyPuzzle model;
    private final BooleanSupplier locked;
    private final JButton[] cells=new JButton[FutureAssemblyPuzzle.COUNT];
    private final BufferedImage[] sprites=new BufferedImage[16];
    private int spritePixels,selected=-1;
    private boolean active=true;
    FutureAssemblyBoard(FutureAssemblyPuzzle model,BooleanSupplier locked,Runnable changed){
        this.model=model;this.locked=locked;setName("future-assembly-board");setLayout(null);setOpaque(false);setPreferredSize(new Dimension(900,570));
        for(int i=0;i<cells.length;i++){
            final int index=i;
            JButton b=new JButton(""){
                @Override protected void paintComponent(Graphics raw){
                    Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);
                    int pixels=Math.max(1,(int)Math.ceil(getWidth()*Math.abs(g.getTransform().getScaleX())));
                    g.drawImage(sprite(FutureAssemblyBoard.this.model.ports(index),pixels),0,0,getWidth(),getHeight(),null);
                    if(selected==index||getModel().isRollover()||isFocusOwner()){
                        g.setColor(locked.getAsBoolean()?new Color(135,125,106):new Color(235,210,157));g.setStroke(new BasicStroke(2));
                        g.draw(new RoundRectangle2D.Double(2,2,getWidth()-5,getHeight()-5,7,7));
                    }
                    g.dispose();
                }
            };
            b.setName("assembly-module-"+(i/FutureAssemblyPuzzle.SIZE+1)+"-"+(i%FutureAssemblyPuzzle.SIZE+1));b.setOpaque(false);b.setContentAreaFilled(false);b.setBorderPainted(false);b.setBorder(BorderFactory.createEmptyBorder());b.setFocusPainted(false);b.setRolloverEnabled(true);b.setCursor(GameCursors.interact());b.setToolTipText("클릭하여 시계 방향으로 90° 회전");
            b.addActionListener(e->{if(!active||locked.getAsBoolean())return;model.rotate(index);selected=index;describe(index);changed.run();repaint();});cells[i]=b;describe(i);add(b);
        }
    }
    private void describe(int i){
        StringBuilder s=new StringBuilder();int p=model.ports(i);
        if((p&1)!=0)s.append(" 위");if((p&2)!=0)s.append(" 오른쪽");if((p&4)!=0)s.append(" 아래");if((p&8)!=0)s.append(" 왼쪽");
        cells[i].getAccessibleContext().setAccessibleName((i/FutureAssemblyPuzzle.SIZE+1)+"행 "+(i%FutureAssemblyPuzzle.SIZE+1)+"열 모듈, 접점"+s+", 클릭 시 90도 회전");
    }
    record Geometry(int left,int top,int step,int tile,int side){}
    Geometry geometry(){
        int step=Math.max(1,Math.min(getWidth()-66,getHeight()-40)/FutureAssemblyPuzzle.SIZE),side=step*FutureAssemblyPuzzle.SIZE;
        return new Geometry((getWidth()-side)/2+12,(getHeight()-side)/2+14,step,Math.max(1,step-3),side);
    }
    @Override public void doLayout(){var d=geometry();for(int i=0;i<cells.length;i++)cells[i].setBounds(d.left+i%FutureAssemblyPuzzle.SIZE*d.step,d.top+i/FutureAssemblyPuzzle.SIZE*d.step,d.tile,d.tile);}
    JButton cell(int i){return cells[i];}
    void deactivate(){active=false;}
    @Override protected void paintComponent(Graphics raw){
        super.paintComponent(raw);Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);var d=geometry();
        g.setPaint(new GradientPaint(0,0,new Color(19,26,28),getWidth(),getHeight(),new Color(11,18,20)));g.fillRect(0,0,getWidth(),getHeight());
        g.setColor(new Color(0,0,0,95));g.fillRoundRect(d.left-9,d.top-5,d.side+16,d.side+14,12,12);
        g.setColor(new Color(32,38,38));g.fillRoundRect(d.left-7,d.top-7,d.side+11,d.side+11,10,10);
        g.setColor(new Color(104,109,103));g.drawRoundRect(d.left-7,d.top-7,d.side+11,d.side+11,10,10);
        g.setFont(GameFonts.title(18));g.setColor(LabTheme.TEXT);
        for(int i=0;i<FutureAssemblyPuzzle.SIZE;i++){LabTheme.center(g,Integer.toString(i+1),d.left+i*d.step+d.tile/2,d.top-17);LabTheme.center(g,Integer.toString(i+1),d.left-25,d.top+i*d.step+d.tile/2+6);}
        g.dispose();
    }
    private BufferedImage sprite(int mask,int pixels){
        if(spritePixels!=pixels){java.util.Arrays.fill(sprites,null);spritePixels=pixels;}
        if(sprites[mask]!=null)return sprites[mask];
        BufferedImage image=new BufferedImage(pixels,pixels,BufferedImage.TYPE_INT_ARGB);Graphics2D g=image.createGraphics();LabTheme.quality(g);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(ModuleHousing.image(),0,0,pixels,pixels,null);g.scale(pixels/100.0,pixels/100.0);
        Shape contact=contact(mask);
        Graphics2D shadow=(Graphics2D)g.create();shadow.translate(1.2,2);shadow.setColor(new Color(0,0,0,145));shadow.setStroke(new BasicStroke(4));shadow.draw(contact);shadow.fill(contact);shadow.dispose();
        g.setColor(new Color(80,42,23));g.setStroke(new BasicStroke(3.3f,BasicStroke.CAP_BUTT,BasicStroke.JOIN_ROUND));g.draw(contact);
        g.setPaint(new LinearGradientPaint(23,12,73,95,new float[]{0,.25f,.48f,.72f,1},new Color[]{new Color(239,181,109),new Color(177,103,54),new Color(226,158,86),new Color(245,194,125),new Color(155,83,40)}));g.fill(contact);
        g.setColor(new Color(255,216,153));g.setStroke(new BasicStroke(1.1f));g.draw(contact);
        Shape clip=g.getClip();g.clip(contact);g.setColor(new Color(91,47,26,27));for(int y=8;y<98;y+=5)g.drawLine(0,y,100,y);g.setClip(clip);
        g.dispose();sprites[mask]=image;return image;
    }
    private Shape contact(int mask){
        // Straight and corner strips retain square-cut ends, exactly at neighboring tile edges.
        Path2D p=new Path2D.Double();int count=Integer.bitCount(mask);
        if(count==2&&mask!=5&&mask!=10){
            int first=Integer.numberOfTrailingZeros(mask),second=Integer.numberOfTrailingZeros(mask&~(1<<first));
            double[][] ends={{50,3},{97,50},{50,97},{3,50}};
            p.moveTo(ends[first][0],ends[first][1]);p.lineTo(50+(ends[first][0]-50)*.24,50+(ends[first][1]-50)*.24);p.lineTo(50+(ends[second][0]-50)*.24,50+(ends[second][1]-50)*.24);p.lineTo(ends[second][0],ends[second][1]);
        }else{
            double[][] ends={{50,3},{97,50},{50,97},{3,50}};
            for(int dir=0;dir<4;dir++)if((mask&(1<<dir))!=0){p.moveTo(50,50);p.lineTo(ends[dir][0],ends[dir][1]);}
        }
        return new Area(new BasicStroke(13,BasicStroke.CAP_BUTT,BasicStroke.JOIN_MITER).createStrokedShape(p));
    }
}
