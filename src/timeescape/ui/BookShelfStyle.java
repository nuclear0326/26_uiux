package timeescape.ui;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.*;
import timeescape.puzzle.BookshelfPuzzle;

/** Visual-only bookshelf furniture and book spines. Rules and callbacks stay in the panel. */
final class BookShelfStyle {
    private BookShelfStyle() { }
    private static final class Textures {
        // Lazy and shared: no decoding during startup or repaint.
        static final BufferedImage SPINES = load();
        private static BufferedImage load() {
            try (var stream=BookShelfStyle.class.getResourceAsStream("/assets/images/bookshelf_spines.png")) {
                if(stream==null) throw new IOException("Missing bookshelf spine texture");
                BufferedImage image=ImageIO.read(stream);
                if(image==null) throw new IOException("Invalid bookshelf spine texture");
                return image;
            } catch(IOException ex) { throw new IllegalStateException(ex); }
        }
    }
    static JPanel shelf(int count) { return new Shelf(count); }
    /** Only the central interactive group accepts returned volumes. */
    static Rectangle activeArea(JPanel shelf) { return ((Shelf)shelf).activeArea(); }
    private static final class Shelf extends JPanel {
        private final int count;
        private BufferedImage furniture;
        Shelf(int count){super(null);this.count=count;setOpaque(false);}
        Rectangle activeArea(){
            int h=Math.max(40,getHeight()-46);
            int bw=Math.max(42,Math.min(94,(int)(h*.37)));
            bw=Math.min(bw,Math.max(1,(getWidth()-36)/count));
            return new Rectangle((getWidth()-bw*count)/2,28,bw*count,h);
        }
        @Override public void doLayout(){
            Rectangle area=activeArea();int bw=area.width/count;
            for(int i=0;i<getComponentCount();i++)getComponent(i).setBounds(area.x+i*bw,area.y,bw,area.height);
        }
        @Override protected void paintComponent(Graphics raw){
            if(getWidth()<1||getHeight()<1)return;
            if(furniture==null||furniture.getWidth()!=getWidth()||furniture.getHeight()!=getHeight()){
                furniture=new BufferedImage(getWidth(),getHeight(),BufferedImage.TYPE_INT_ARGB);
                Graphics2D bg=furniture.createGraphics();LabTheme.quality(bg);paintFurniture(bg);bg.dispose();
            }
            Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);g.drawImage(furniture,0,0,null);
            String caption=(String)getClientProperty("caption");
            if(caption!=null){g.setColor(new Color(19,20,17,230));g.fillRoundRect(16,16,170,28,4,4);g.setFont(GameFonts.button(16));g.setColor(LabTheme.GOLD);g.drawString(caption,27,36);}
            g.dispose();
        }
        private void paintFurniture(Graphics2D g){
            int w=getWidth(),h=getHeight(),bottom=h-18;
            g.setPaint(new GradientPaint(0,0,new Color(31,24,17),0,h,new Color(51,36,23)));g.fillRect(0,0,w,h);
            java.util.Random grain=new java.util.Random(count*19);
            for(int i=0;i<600;i++){int x=grain.nextInt(w);g.setColor(new Color(160,106,54,grain.nextInt(12)+4));g.drawLine(x,5,x+grain.nextInt(3),bottom);}
            g.setPaint(new GradientPaint(0,8,new Color(0,0,0,150),0,80,new Color(0,0,0,0)));g.fillRect(10,8,Math.max(0,w-20),80);
            Rectangle area=activeArea();
            decorations(g,14,area.x-3,bottom,count*17);
            decorations(g,area.x+area.width+2,w-14,bottom,count*17+10);
            for(int y:new int[]{0,bottom}){
                int trim=y==0?13:18;
                g.setPaint(new GradientPaint(0,y,new Color(132,93,49),0,y+trim,new Color(51,33,20)));g.fillRect(0,y,w,trim);
                g.setColor(new Color(183,139,77,160));g.drawLine(10,y+2,w-10,y+2);
            }
            g.setColor(new Color(38,27,18));g.fillRect(0,0,10,h);g.fillRect(w-10,0,10,h);
        }
        private void decorations(Graphics2D g,int x,int end,int bottom,int seed){
            java.util.Random random=new java.util.Random(seed);BufferedImage atlas=Textures.SPINES;
            int tallest=activeArea().height;
            while(x<end-5){
                int width=Math.min(27+random.nextInt(20),end-x),height=(int)(tallest*(.81+random.nextDouble()*.17));
                int y=bottom-height,index=random.nextInt(5),left=index*atlas.getWidth()/5,right=(index+1)*atlas.getWidth()/5;
                g.drawImage(atlas,x,y,x+width,bottom,left,0,right,atlas.getHeight(),null);
                g.setColor(new Color(7,11,10,random.nextBoolean()?82:112));g.fillRect(x,y,width,height);
                g.setColor(new Color(173,149,102,80));
                for(int i=0;i<2;i++){g.drawLine(x+5,y+30+i*4,x+width-6,y+30+i*4);g.drawLine(x+5,bottom-25-i*4,x+width-6,bottom-25-i*4);}
                x+=width+2;
            }
        }
    }
    static final class SpineButton extends JButton {
        private final boolean slot;
        SpineButton(boolean slot) {
            this.slot=slot;setOpaque(false);setContentAreaFilled(false);setBorderPainted(false);setFocusPainted(false);
            setRolloverEnabled(true);setBorder(BorderFactory.createEmptyBorder());setFont(GameFonts.button(15));
        }
        @Override protected void paintComponent(Graphics raw) {
            Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);
            int w=getWidth(),h=getHeight(); if(w<1||h<1){g.dispose();return;}
            String id=(String)getClientProperty("bookId");
            boolean placed=Boolean.TRUE.equals(getClientProperty("placed"));
            boolean selected=Boolean.TRUE.equals(getClientProperty("selected"));
            boolean active=isEnabled()&&(selected||getModel().isRollover()||isFocusOwner());
            int bh=Math.max(1,h-1),bw=Math.max(1,w-2);
            int x=0,y=0;
            if(placed&&!slot){
                g.setColor(new Color(0,0,0,65));g.fillRoundRect(x,y,bw,bh,5,5);
                g.setColor(new Color(143,119,83,100));g.drawRoundRect(x,y,bw,bh,5,5);
                g.dispose();return;
            }
            if(slot&&id==null) {
                g.setPaint(new GradientPaint(x,y,new Color(0,0,0,100),x+bw,y,new Color(7,5,3,25)));
                g.fillRoundRect(x,y,bw,bh,5,5);
                g.setColor(active?new Color(222,181,109):new Color(118,93,59,110));
                g.setStroke(new BasicStroke(active?1.5f:1f));g.drawRoundRect(x,y,bw,bh,5,5);
                g.setColor(new Color(206,192,165));g.setFont(GameFonts.body(14));
                LabTheme.center(g,String.format("%02d",getClientProperty("slotIndex")),w/2,y+bh/2+5);
            } else if(id!=null) {
                BufferedImage atlas=Textures.SPINES;int index=BookshelfPuzzle.books().indexOf(id);
                int left=index*atlas.getWidth()/5,right=(index+1)*atlas.getWidth()/5;
                g.setColor(new Color(0,0,0,110));g.fillRoundRect(x+4,y+3,bw,bh,8,8);
                Shape clip=new RoundRectangle2D.Double(x,y,bw,bh,7,7);g.clip(clip);
                g.drawImage(atlas,x,y,x+bw,y+bh,left,0,right,atlas.getHeight(),null);
                if(placed&&!slot){g.setColor(new Color(9,13,13,155));g.fill(clip);}
                g.setClip(null);
                if(active){g.setColor(new Color(245,208,137,40));g.setStroke(new BasicStroke(6));g.draw(clip);}
                g.setColor(active?new Color(244,211,150):new Color(134,102,59));g.setStroke(new BasicStroke(active?2:1));g.draw(clip);
                g.setColor(placed&&!slot?new Color(170,158,133):new Color(241,224,185));
                drawSymbol(g,index,w/2,y+(int)(bh*.18),Math.max(7,Math.min(11,bh/18)));
                String title=BookshelfPuzzle.title(id).replace(" ","");
                float size=Math.min(24f,Math.max(14f,bh*.60f/title.length()));
                g.setFont(GameFonts.title(size));int step=(int)(size*1.14f);
                int top=y+Math.max(38,(int)(bh*.36));
                for(int i=0;i<title.length();i++)LabTheme.center(g,title.substring(i,i+1),w/2,top+i*step);
            }
            g.dispose();
        }
    }
    private static void drawSymbol(Graphics2D g,int index,int cx,int cy,int r) {
        Graphics2D p=(Graphics2D)g.create();p.translate(cx,cy);p.setStroke(new BasicStroke(1.5f));
        switch(index) {
            case 0 -> {for(int i=0;i<8;i++){p.rotate(Math.PI/4);p.fillRect(-2,-r-1,4,5);}p.drawOval(-r+2,-r+2,2*r-4,2*r-4);p.fillOval(-3,-3,6,6);}
            case 1 -> {Path2D star=new Path2D.Double();for(int i=0;i<10;i++){double a=-Math.PI/2+i*Math.PI/5,rad=i%2==0?r:r*.43;double x=Math.cos(a)*rad,y=Math.sin(a)*rad;if(i==0)star.moveTo(x,y);else star.lineTo(x,y);}star.closePath();p.draw(star);}
            case 2 -> {p.drawLine(-r+2,-r,r-2,-r);p.drawLine(-r+2,r,r-2,r);Path2D hour=new Path2D.Double();hour.moveTo(-r+3,-r+2);hour.lineTo(r-3,-r+2);hour.lineTo(-r+3,r-2);hour.lineTo(r-3,r-2);hour.closePath();p.draw(hour);}
            case 3 -> {p.drawPolygon(new int[]{0,-r,r},new int[]{-r,r,r},3);}
            case 4 -> {p.drawLine(-r/2,r,r/2,-r);p.rotate(-.45);p.fillOval(-r/2,-r, r/2,r);p.fillOval(0,-r/3,r/2,r);p.fillOval(-r/2,0,r/2,r);}
            default -> { }
        }
        p.dispose();
    }
}
