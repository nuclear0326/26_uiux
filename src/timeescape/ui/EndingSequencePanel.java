package timeescape.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.function.LongSupplier;
import javax.swing.*;

/** One fullscreen background from synchronization through dialogue and ending. No saves. */
final class EndingSequencePanel extends JPanel {
    enum Phase { DIALOGUE, REVEAL, READY, OUT, BLACK, MENU, FINISHED, CANCELLED }
    static final double REVEAL_SECONDS=1.0,OUT_SECONDS=.70,BLACK_SECONDS=.15,MENU_SECONDS=.90;
    private final BufferedImage background;
    private BufferedImage revealLayer;
    private final List<String> pages;
    private final LongSupplier clock;
    private final Runnable menu,finished;
    final DialogueOverlay dialogue=new DialogueOverlay();
    final EndingPanel ending;
    private final Timer timer=new Timer(16,e->advance());
    private Phase phase=Phase.DIALOGUE;
    private long since;
    private boolean started,menuCalled,finishedCalled;
    EndingSequencePanel(BufferedImage background,List<String> pages,Runnable menu,Runnable finished){this(background,pages,menu,finished,System::nanoTime);}
    EndingSequencePanel(BufferedImage background,List<String> pages,Runnable menu,Runnable finished,LongSupplier clock){
        this.background=background;this.pages=List.copyOf(pages);this.menu=menu;this.finished=finished;this.clock=clock;
        setOpaque(false);setLayout(null);setFocusable(true);setCursor(GameCursors.normal());
        ending=new EndingPanel(background,0,this::confirm);ending.setOpaque(false);ending.setVisible(false);ending.confirm.setEnabled(false);
        add(ending);add(dialogue);
        // Block underlying game/menu input until the black cover has fully faded away.
        addMouseListener(new MouseAdapter(){});addMouseMotionListener(new MouseMotionAdapter(){});addMouseWheelListener(e->e.consume());
    }
    void start(){
        if(started||phase==Phase.CANCELLED)return;started=true;
        if(pages.isEmpty())reveal();else{change(Phase.DIALOGUE);dialogue.open(pages,this::reveal);}
        timer.start();requestFocusInWindow();
    }
    private void change(Phase next){phase=next;since=clock.getAsLong();}
    private double elapsed(){return Math.max(0,(clock.getAsLong()-since)/1e9);}
    static double smooth(double value){value=Math.max(0,Math.min(1,value));return value*value*(3-2*value);}
    private void reveal(){if(phase==Phase.CANCELLED)return;dialogue.dismiss();ending.setVisible(true);change(Phase.REVEAL);}
    private void confirm(){if(phase!=Phase.READY)return;ending.confirm.setEnabled(false);change(Phase.OUT);}
    Phase phase(){return phase;}
    double endingOpacity(){return phase==Phase.REVEAL?smooth(elapsed()/REVEAL_SECONDS):phase==Phase.DIALOGUE?0:1;}
    double blackOpacity(){return switch(phase){case OUT->smooth(elapsed()/OUT_SECONDS);case BLACK->1;case MENU->1-smooth(elapsed()/MENU_SECONDS);default->0;};}
    void advance(){
        switch(phase){
            case REVEAL->{if(elapsed()>=REVEAL_SECONDS){change(Phase.READY);ending.confirm.setEnabled(true);ending.confirm.requestFocusInWindow();}}
            case OUT->{if(elapsed()>=OUT_SECONDS)change(Phase.BLACK);}
            case BLACK->{if(elapsed()>=BLACK_SECONDS){change(Phase.MENU);ending.setVisible(false);if(!menuCalled){menuCalled=true;menu.run();}}}
            case MENU->{if(elapsed()>=MENU_SECONDS){change(Phase.FINISHED);timer.stop();if(!finishedCalled){finishedCalled=true;finished.run();}}}
            default->{}
        }
        repaint();
    }
    void handleKey(KeyEvent e){
        if(e.getID()!=KeyEvent.KEY_RELEASED)return;
        if(e.getKeyCode()==KeyEvent.VK_ENTER||e.getKeyCode()==KeyEvent.VK_SPACE){
            if(phase==Phase.DIALOGUE)dialogue.advance();else if(phase==Phase.READY)ending.confirm.doClick(0);
        }
    }
    void cancel(){phase=Phase.CANCELLED;timer.stop();dialogue.dismiss();ending.cancelSession();}
    @Override public void removeNotify(){cancel();super.removeNotify();}
    @Override public void doLayout(){dialogue.setBounds(0,0,getWidth(),getHeight());ending.setBounds(0,0,getWidth(),getHeight());ending.doLayout();}
    @Override protected void paintComponent(Graphics raw){
        if(phase==Phase.MENU||phase==Phase.FINISHED||phase==Phase.CANCELLED)return;
        Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);
        g.drawImage(background,0,0,getWidth(),getHeight(),null);g.dispose();
    }
    @Override protected void paintChildren(Graphics raw){
        if(phase==Phase.MENU||phase==Phase.FINISHED||phase==Phase.CANCELLED)return;
        if(phase!=Phase.REVEAL){super.paintChildren(raw);return;}
        double opacity=endingOpacity();if(opacity<=0)return;
        // Fade the complete ending as one layer; Swing child painting can reset composites.
        if(revealLayer==null||revealLayer.getWidth()!=getWidth()||revealLayer.getHeight()!=getHeight()){
            revealLayer=new BufferedImage(getWidth(),getHeight(),BufferedImage.TYPE_INT_ARGB);
            Graphics2D layer=revealLayer.createGraphics();ending.printAll(layer);layer.dispose();
        }
        Graphics2D g=(Graphics2D)raw.create();g.setComposite(AlphaComposite.SrcOver.derive((float)opacity));g.drawImage(revealLayer,0,0,null);g.dispose();
    }
    @Override public void paint(Graphics raw){
        super.paint(raw);double opacity=blackOpacity();if(opacity<=0)return;
        Graphics2D g=(Graphics2D)raw.create();g.setComposite(AlphaComposite.SrcOver.derive((float)opacity));g.setColor(Color.BLACK);g.fillRect(0,0,getWidth(),getHeight());g.dispose();
    }
}
