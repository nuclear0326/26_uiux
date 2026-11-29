package timeescape.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.function.*;
import javax.swing.*;

/** Short load transition only. The state is restored once, under the black cover. */
final class ContinueFadePanel extends JPanel {
    static final double OUT_SECONDS=.2, IN_SECONDS=.4;
    enum Phase { OUT, IN, FINISHED }
    private final BufferedImage source;
    private final BooleanSupplier restore;
    private final BiConsumer<Boolean,Throwable> finished;
    private final LongSupplier clock;
    private final Timer timer=new Timer(16,e->advance());
    private Phase phase=Phase.OUT;
    private long since;
    private boolean started;
    ContinueFadePanel(BufferedImage source,BooleanSupplier restore,BiConsumer<Boolean,Throwable> finished){this(source,restore,finished,System::nanoTime);}
    ContinueFadePanel(BufferedImage source,BooleanSupplier restore,BiConsumer<Boolean,Throwable> finished,LongSupplier clock){
        this.source=source;this.restore=restore;this.finished=finished;this.clock=clock;
        setOpaque(false);setFocusable(true);setCursor(GameCursors.normal());
        addMouseListener(new MouseAdapter(){});addMouseMotionListener(new MouseMotionAdapter(){});addMouseWheelListener(e->e.consume());
    }
    void start(){if(started||phase==Phase.FINISHED)return;started=true;since=clock.getAsLong();timer.start();requestFocusInWindow();}
    Phase phase(){return phase;}
    private double elapsed(){return Math.max(0,(clock.getAsLong()-since)/1e9);}
    private static double smooth(double value){value=Math.max(0,Math.min(1,value));return value*value*(3-2*value);}
    double blackOpacity(){return phase==Phase.OUT?smooth(elapsed()/OUT_SECONDS):phase==Phase.IN?1-smooth(elapsed()/IN_SECONDS):0;}
    void advance(){
        if(!started||phase==Phase.FINISHED)return;
        if(phase==Phase.OUT&&elapsed()>=OUT_SECONDS){
            // No additional loading wait: disk/resources have already been prepared.
            try{
                if(!restore.getAsBoolean()){finish(false,null);return;}
                phase=Phase.IN;since=clock.getAsLong();
            }catch(RuntimeException error){finish(false,error);return;}
        }else if(phase==Phase.IN&&elapsed()>=IN_SECONDS)finish(true,null);
        repaint();
    }
    private void finish(boolean success,Throwable error){if(phase==Phase.FINISHED)return;phase=Phase.FINISHED;timer.stop();finished.accept(success,error);}
    void cancel(){finish(false,null);}
    @Override public void removeNotify(){cancel();super.removeNotify();}
    @Override protected void paintComponent(Graphics raw){
        if(phase==Phase.FINISHED)return;
        Graphics2D g=(Graphics2D)raw.create();
        if(phase==Phase.OUT)g.drawImage(source,0,0,getWidth(),getHeight(),null);
        g.setComposite(AlphaComposite.SrcOver.derive((float)blackOpacity()));g.setColor(Color.BLACK);g.fillRect(0,0,getWidth(),getHeight());g.dispose();
    }
}
