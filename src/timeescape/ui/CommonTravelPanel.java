package timeescape.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.*;
import java.util.function.LongSupplier;
import javax.swing.*;

/** Approved common travel: identical audio/timeline for every unlocked destination. */
final class CommonTravelPanel extends JPanel {
    static final double ARRIVAL=.9,CLEAR=1.65,END=2.85;
    interface Sound { void start(); double seconds(); void stop(); }
    private final BufferedImage source,target,frame;
    private final int[] from,to,output;
    private final int w,h,header;
    private final Sound sound;
    private final Runnable arrival,finished;
    private final LongSupplier clock;
    private final Timer timer=new Timer(33,e->tick());
    private long last,waiting,progressAt;
    private double seconds,audioPrevious=-1;
    private boolean started,done,arrived,fallback;
    CommonTravelPanel(BufferedImage source,BufferedImage target,int header,Sound sound,Runnable arrival,Runnable finished){this(source,target,header,sound,arrival,finished,System::nanoTime);}
    CommonTravelPanel(BufferedImage source,BufferedImage target,int header,Sound sound,Runnable arrival,Runnable finished,LongSupplier clock){
        this.source=source;this.target=target;this.sound=sound;this.arrival=arrival;this.finished=finished;this.clock=clock;
        // Bound temporary distortion work; exact full-resolution target is restored at CLEAR.
        double scale=Math.min(1,1280.0/source.getWidth());w=Math.max(1,(int)Math.round(source.getWidth()*scale));h=Math.max(1,(int)Math.round(source.getHeight()*scale));this.header=(int)Math.round(header*scale);
        from=pixels(source,w,h);to=pixels(target,w,h);frame=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);output=((DataBufferInt)frame.getRaster().getDataBuffer()).getData();
        setOpaque(true);setBackground(Color.BLACK);setFocusable(true);setCursor(GameCursors.normal());
        addMouseListener(new MouseAdapter(){});addMouseMotionListener(new MouseMotionAdapter(){});addMouseWheelListener(e->e.consume());render();
    }
    private static int[] pixels(BufferedImage image,int w,int h){BufferedImage copy=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);Graphics2D g=copy.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);g.drawImage(image,0,0,w,h,null);g.dispose();return ((DataBufferInt)copy.getRaster().getDataBuffer()).getData();}
    static double smooth(double t){t=Math.max(0,Math.min(1,t));return t*t*(3-2*t);}
    void start(){if(started||done)return;started=true;last=waiting=progressAt=clock.getAsLong();sound.start();timer.start();requestFocusInWindow();}
    double seconds(){return seconds;}
    boolean finished(){return done;}
    void tick(){
        if(!started||done)return;long now=clock.getAsLong();double dt=Math.max(0,(now-last)/1e9);last=now;
        double audio=fallback?-1:sound.seconds();
        if(audio==-2){if((now-waiting)/1e9<2)return;fallback=true;sound.stop();audio=-1;}
        if(audio>=0&&audio>audioPrevious){seconds=Math.max(seconds,audio);audioPrevious=audio;progressAt=now;}
        else if(audio<0)seconds+=dt;
        else if((now-progressAt)/1e9>.5){fallback=true;sound.stop();seconds+=dt;}
        advance(seconds);
    }
    void advance(double value){
        if(done)return;seconds=Math.max(seconds,value);
        if(seconds>=ARRIVAL&&!arrived){arrived=true;arrival.run();}
        if(seconds>=END){done=true;timer.stop();sound.stop();finished.run();return;}
        render();repaint();
    }
    void cancel(){if(done)return;done=true;timer.stop();sound.stop();}
    @Override public void removeNotify(){cancel();super.removeNotify();}
    private static double channel(int color,int shift){return (color>>>shift)&255;}
    private double echo(int[] image,int at,int left,int right,int channel,double amount){return channel(image[at],channel)*(1-amount*1.5)+channel(image[left],channel)*amount+channel(image[right],channel)*amount*.5;}
    private void render(){
        if(seconds<=0||seconds>=CLEAR)return;
        boolean departing=seconds<ARRIVAL;int[] main=departing?from:to,other=departing?to:from;
        double strength=departing?smooth(seconds/.2)*(1-.15*smooth((seconds-.65)/.2)):1-smooth((seconds-.9)/.75);
        double amount=.32*strength,bleed=departing?.12*smooth((seconds-.25)/.3):.12*strength;
        double opacity=departing?1-smooth((seconds-.12)/.76):smooth((seconds-.92)/.73);
        int direction=departing?1:-1;
        for(int y=0;y<h;y++){
            double wave=Math.sin(y*720.0/h*.017-seconds*15)*10;
            int delta=(int)((wave+direction*18)*strength*w/1280.0),otherDelta=(int)((wave-direction*18)*strength*w/1280.0),row=y*w;
            for(int x=0;x<w;x++){
                int at=row+x;
                if(y<header){int color=main[at];output[at]=((int)Math.round(channel(color,16)*opacity)<<16)|((int)Math.round(channel(color,8)*opacity)<<8)|(int)Math.round(channel(color,0)*opacity);continue;}
                int left=row+Math.max(0,Math.min(w-1,x+delta)),right=row+Math.max(0,Math.min(w-1,x-delta));
                int ol=row+Math.max(0,Math.min(w-1,x+otherDelta)),orr=row+Math.max(0,Math.min(w-1,x-otherDelta));
                int color=0;
                for(int shift=0;shift<=16;shift+=8){double v=(echo(main,at,left,right,shift,amount)*(1-bleed)+echo(other,at,ol,orr,shift,amount)*bleed)*opacity;color|=Math.min(255,Math.max(0,(int)Math.round(v)))<<shift;}
                output[at]=color;
            }
        }
    }
    @Override protected void paintComponent(Graphics raw){super.paintComponent(raw);Graphics2D g=(Graphics2D)raw.create();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);g.drawImage(seconds<=0?source:seconds>=CLEAR?target:frame,0,0,getWidth(),getHeight(),null);g.dispose();}
}
