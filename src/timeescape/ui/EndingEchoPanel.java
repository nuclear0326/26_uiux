package timeescape.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import java.util.function.LongSupplier;
import javax.swing.*;
import timeescape.puzzle.EndingEchoPuzzle;
import timeescape.model.Era;
import timeescape.system.ImageAssets;

/** Actual fullscreen ending, rendered from cached era images with two wave controls. */
final class EndingEchoPanel extends JPanel {
    static final int STABLE_MILLIS=650;
    private static final Color IVORY=new Color(234,225,204),MUTED=new Color(162,179,178),GOLD=new Color(218,180,117),BLUE=new Color(115,203,220);
    final EndingEchoPuzzle model=new EndingEchoPuzzle();
    interface Sound {
        default void start(double frequency,double phase){} default void update(double frequency,double phase){}
        default void complete(){} default void pause(boolean value){} default void close(){}
    }
    private static final Sound SILENT=new Sound(){};
    private final Sound sound;
    private final Runnable solved;
    private final LongSupplier clock;
    private final Timer timer;
    private BufferedImage[] images,scaled;
    private BufferedImage softFuture;
    private int cachedW,cachedH,marginX,marginY,drag=-1,selected;
    private long started,frozenAt,matchedAt=-1;
    private boolean cancelled,suspended;
    private double seconds;
    EndingEchoPanel(Runnable solved){this(solved,System::nanoTime);}
    EndingEchoPanel(Runnable solved,LongSupplier clock){this(solved,clock,SILENT);}
    EndingEchoPanel(Runnable solved,LongSupplier clock,Sound sound){
        this.solved=solved;this.clock=clock;this.sound=sound;
        setOpaque(true);setBackground(Color.BLACK);setFocusable(true);setCursor(GameCursors.normal());
        putClientProperty("explicitTabControl",true);
        getAccessibleContext().setAccessibleName("시간 파동 동기화");
        timer=new Timer(33,e->advance());timer.setCoalesce(true);
        addMouseListener(new MouseAdapter(){
            @Override public void mousePressed(MouseEvent e){
                if(!interactive()||!SwingUtilities.isLeftMouseButton(e))return;
                for(int i=0;i<2;i++)if(hitBounds(i).contains(e.getPoint())){
                    drag=selected=i;matchedAt=-1;requestFocusInWindow();move(e);break;
                }
            }
            @Override public void mouseReleased(MouseEvent e){if(SwingUtilities.isLeftMouseButton(e)&&drag>=0){move(e);drag=-1;advance();}}
        });
        addMouseMotionListener(new MouseMotionAdapter(){@Override public void mouseDragged(MouseEvent e){if(drag>=0)move(e);}});
        addFocusListener(new FocusAdapter(){@Override public void focusLost(FocusEvent e){pauseInteraction();}@Override public void focusGained(FocusEvent e){resumeInteraction();}});
        addMouseWheelListener(e->e.consume());
    }
    static BufferedImage[] loadImages(){return new BufferedImage[]{ImageAssets.background(Era.PAST),ImageAssets.background(Era.PRESENT),ImageAssets.background(Era.FUTURE)};}
    void ready(BufferedImage[] loaded){
        if(cancelled||images!=null)return;
        if(loaded==null||loaded.length!=3)throw new IllegalArgumentException("Three era backgrounds required");
        for(BufferedImage image:loaded)if(image==null)throw new IllegalArgumentException("Missing era background");
        images=loaded.clone();started=clock.getAsLong();sound.start(model.control(0),model.control(1));timer.start();repaint();
    }
    private boolean interactive(){return !cancelled&&!suspended&&images!=null&&!model.frozen();}
    private double scale(){return Math.min(getWidth()/1280.0,getHeight()/720.0);}
    private double left(){return (getWidth()-1280*scale())/2;}
    private double top(){return (getHeight()-720*scale())/2;}
    Rectangle sliderBounds(int i){double s=scale();return new Rectangle((int)Math.round(left()+868*s),(int)Math.round(top()+(i==0?532:603)*s),(int)Math.round(272*s),Math.max(1,(int)Math.round(24*s)));}
    private Rectangle hitBounds(int i){Rectangle r=sliderBounds(i);r.grow((int)(18*scale()),(int)(10*scale()));return r;}
    private void move(MouseEvent e){if(interactive()&&drag>=0&&scale()>0){model.setControl(drag,((e.getX()-left())/scale()-868)/272);matchedAt=-1;repaint();}}
    void pauseInteraction(){suspended=true;drag=-1;matchedAt=-1;sound.pause(true);}
    void resumeInteraction(){suspended=false;matchedAt=-1;sound.pause(false);}
    void handleKey(KeyEvent e){
        if(!interactive()||e.getID()!=KeyEvent.KEY_PRESSED)return;
        if(e.getKeyCode()==KeyEvent.VK_TAB){selected=1-selected;repaint();return;}
        double value=model.control(selected);
        switch(e.getKeyCode()){
            case KeyEvent.VK_LEFT,KeyEvent.VK_DOWN->value-=.02;
            case KeyEvent.VK_RIGHT,KeyEvent.VK_UP->value+=.02;
            case KeyEvent.VK_HOME->value=0;
            case KeyEvent.VK_END->value=1;
            default->{return;}
        }
        model.setControl(selected,value);matchedAt=-1;advance();
    }
    void advance(){
        if(cancelled||images==null)return;
        if(model.frozen()){if(frozenSeconds()>=1.3)timer.stop();repaint();return;}
        seconds=(clock.getAsLong()-started)/1e9;
        sound.update(model.control(0),model.control(1));
        if(!suspended&&drag<0&&model.aligned()){
            if(matchedAt<0)matchedAt=clock.getAsLong();
            if((clock.getAsLong()-matchedAt)/1_000_000>=STABLE_MILLIS&&model.freeze())finish();
        }else matchedAt=-1;
        repaint();
    }
    void skip(){if(!cancelled&&images!=null&&model.skip())finish();}
    private void finish(){frozenAt=clock.getAsLong();drag=-1;sound.update(model.control(0),model.control(1));sound.complete();repaint();solved.run();}
    private double frozenSeconds(){return (clock.getAsLong()-frozenAt)/1e9;}
    int holdRemainingMillis(){return (int)Math.max(0,3000-(clock.getAsLong()-frozenAt)/1_000_000);}
    boolean frozen(){return model.frozen();}
    boolean running(){return timer.isRunning();}
    void cancel(){if(cancelled)return;cancelled=true;sound.close();model.cancel();timer.stop();images=null;scaled=null;softFuture=null;drag=-1;}
    @Override public void removeNotify(){cancel();super.removeNotify();}
    private void cache(){
        if(scaled!=null&&cachedW==getWidth()&&cachedH==getHeight())return;
        cachedW=getWidth();cachedH=getHeight();marginX=(int)Math.ceil(cachedW*40/1280.0);marginY=(int)Math.ceil(cachedH*16/720.0);
        int w=cachedW+2*marginX,h=cachedH+2*marginY;scaled=new BufferedImage[3];
        for(int i=0;i<3;i++){
            scaled[i]=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
            double fit=Math.max(w/(double)images[i].getWidth(),h/(double)images[i].getHeight());
            int iw=(int)Math.ceil(images[i].getWidth()*fit),ih=(int)Math.ceil(images[i].getHeight()*fit);
            Graphics2D g=scaled[i].createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);g.drawImage(images[i],(w-iw)/2,(h-ih)/2,iw,ih,null);g.dispose();
        }
        softFuture=softenFuture(scaled[2]);
    }
    /** Cached once per viewport size, never filtered during animation frames. */
    static BufferedImage softenFuture(BufferedImage source){
        int w=Math.max(5,source.getWidth()/12),h=Math.max(5,source.getHeight()/12);
        BufferedImage small=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=small.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);g.drawImage(source,0,0,w,h,null);g.dispose();
        float[] kernel={1f/16,4f/16,6f/16,4f/16,1f/16};
        small=new ConvolveOp(new Kernel(5,1,kernel),ConvolveOp.EDGE_NO_OP,null).filter(small,null);
        small=new ConvolveOp(new Kernel(1,5,kernel),ConvolveOp.EDGE_NO_OP,null).filter(small,null);
        BufferedImage soft=new BufferedImage(source.getWidth(),source.getHeight(),BufferedImage.TYPE_INT_RGB);
        g=soft.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);g.drawImage(small,0,0,soft.getWidth(),soft.getHeight(),null);g.dispose();return soft;
    }
    private double layer(Graphics2D g,BufferedImage image,double weight,double total,int x,int y){
        if(weight<=0)return total;
        g.setComposite(AlphaComposite.SrcOver.derive((float)(weight/(total+weight))));
        g.drawImage(image,x,y,null);return total+weight;
    }
    private void text(Graphics2D g,String value,Font font,Color color,int x,int y,boolean center){g.setFont(font);g.setColor(color);g.drawString(value,center?x-g.getFontMetrics().stringWidth(value)/2:x,y);}
    @Override protected void paintComponent(Graphics raw){
        super.paintComponent(raw);if(getWidth()<1||getHeight()<1)return;
        Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);
        paintBackground(g);
        g.setComposite(AlphaComposite.SrcOver);
        g.translate(left(),top());g.scale(scale(),scale());
        text(g,images==null?"마지막 장치 준비 중":model.frozen()?"시간 좌표가 안정되었습니다":"시간 파동을 동기화하세요",GameFonts.title(28),IVORY,640,100,true);
        double fade=model.frozen()?Math.max(0,Math.min(1,(frozenSeconds()-.65)/.65)):0;
        float alpha=(float)(1-fade*fade*(3-2*fade));
        if(images!=null&&alpha>0){g.setComposite(AlphaComposite.SrcOver.derive(alpha));controls(g);}
        g.dispose();
    }
    private void paintBackground(Graphics2D g){
        if(images!=null){
            cache();double total=0;
            // Effective initial contribution: past44%, present44%, blurred future12%.
            for(int i=0;i<3;i++){
                double w=model.weight(i);if(w==0)continue;
                double[] xy=model.offset(i,seconds);
                int x=-marginX+(int)Math.round(xy[0]*getWidth()/1280.0),y=-marginY+(int)Math.round(xy[1]*getHeight()/720.0);
                if(i==2){
                    double clear=model.clarity();
                    total=layer(g,softFuture,w*(1-clear),total,x,y);
                    total=layer(g,scaled[i],w*clear,total,x,y);
                }else total=layer(g,scaled[i],w,total,x,y);
            }
        }
        g.setComposite(AlphaComposite.SrcOver);
    }
    BufferedImage backgroundSnapshot(){
        BufferedImage snapshot=new BufferedImage(Math.max(1,getWidth()),Math.max(1,getHeight()),BufferedImage.TYPE_INT_RGB);
        Graphics2D g=snapshot.createGraphics();LabTheme.quality(g);paintBackground(g);g.dispose();return snapshot;
    }
    private void controls(Graphics2D g){
        g.setColor(new Color(10,18,22,242));g.fillRoundRect(42,455,1196,237,12,12);g.setColor(new Color(130,125,103,180));g.setStroke(new BasicStroke(1));g.drawRoundRect(42,455,1196,237,12,12);
        text(g,"시간 파동",GameFonts.title(23),IVORY,76,493,false);
        String[] names={"과거","현재","미래"};Color[] cc={GOLD,IVORY,BLUE};
        for(int i=0;i<3;i++){int x=268+i*108;g.setColor(cc[i]);g.setStroke(new BasicStroke(2));g.drawLine(x,485,x+21,485);text(g,names[i],GameFonts.body(17),cc[i],x+29,491,false);}
        String status=model.frozen()?"동기화 완료":model.aligned()?"안정화 중":model.matched(0)?"위상 조정":model.matched(1)?"주기 재조정 필요":"연동 조절";
        text(g,status,GameFonts.button(19),MUTED,1097,493,true);
        int x=77,y=517,w=675,h=119;
        g.setColor(new Color(7,16,20,210));g.fillRoundRect(x,y,w,h,5,5);g.setStroke(new BasicStroke(1));g.setColor(new Color(50,70,76,160));
        for(int n=1;n<6;n++)g.drawLine(x+n*w/6,y+7,x+n*w/6,y+h-7);g.drawLine(x+8,y+h/2,x+w-8,y+h/2);
        for(int i=0;i<(model.frozen()?1:3);i++){
            Path2D path=new Path2D.Double();int layer=model.frozen()?2:i;
            for(int k=0;k<=w-20;k++){double yy=y+h/2-model.wave(layer,k/(double)(w-20),seconds)*36;if(k==0)path.moveTo(x+10+k,yy);else path.lineTo(x+10+k,yy);}
            g.setStroke(new BasicStroke(2.2f));g.setColor(model.frozen()?IVORY:cc[i]);g.draw(path);
        }
        for(int i=0;i<2;i++)slider(g,i);
        String hint=model.frozen()?"세 시간대의 파동이 하나로 일치했습니다":model.aligned()?"조절기를 놓으면 동기화가 고정됩니다":"두 조절기가 함께 움직입니다. 번갈아 미세 조정하세요";
        text(g,hint,GameFonts.body(19),IVORY,640,671,true);
    }
    private void slider(Graphics2D g,int i){
        int y=i==0?544:615;double x=868+272*model.control(i);
        boolean linked=drag>=0&&drag!=i&&!model.frozen();
        text(g,i==0?"주기":"위상",GameFonts.button(20),IVORY,795,y+6,false);
        g.setColor(new Color(60,76,79));g.setStroke(new BasicStroke(5,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.drawLine(868,y,1140,y);
        g.setColor(new Color(121,139,141));g.setStroke(new BasicStroke(1));for(int n=0;n<=8;n++)g.drawLine(868+n*34,y+10,868+n*34,y+14);
        if(linked){g.setColor(new Color(115,203,220,140));g.draw(new Ellipse2D.Double(x-15,y-15,30,30));}
        g.setColor(new Color(13,21,24));g.fill(new Ellipse2D.Double(x-10,y-10,20,20));g.setColor(linked?BLUE:model.matched(i)?IVORY:GOLD);g.setStroke(new BasicStroke(2));g.draw(new Ellipse2D.Double(x-9,y-9,18,18));g.drawLine((int)x,y-5,(int)x,y+5);
        text(g,linked?"연동":model.matched(i)?"일치":"조정",GameFonts.body(16),linked?BLUE:MUTED,1162,y+5,false);
    }
}
