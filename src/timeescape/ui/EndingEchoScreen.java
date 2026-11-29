package timeescape.ui;

import java.awt.*;
import java.awt.event.*;
import java.util.concurrent.CompletableFuture;
import javax.swing.*;
import timeescape.puzzle.PuzzleResult;
import timeescape.system.DeveloperMode;
import timeescape.system.PuzzleSkipChord;

/** Hosts a puzzle on the existing frame glass pane. No additional Window is created. */
final class EndingEchoScreen {
    private final JFrame owner;
    private final Component previousGlass,previousFocus;
    private final boolean previousVisible,resizable;
    private final SecondaryLoop loop;
    private final EndingEchoPanel panel;
    private final timeescape.system.EndingSyncAudio sound=new timeescape.system.EndingSyncAudio();
    private final KeyboardFocusManager focus=KeyboardFocusManager.getCurrentKeyboardFocusManager();
    private final PuzzleSkipChord chord=new PuzzleSkipChord();
    private final KeyEventDispatcher keys;
    private final WindowAdapter windows;
    private PuzzleResult result=PuzzleResult.CANCELLED;
    private boolean released,endingScheduled;
    private Timer hold;
    private EndingSequencePanel sequence;
    private Runnable cleanup=()->{};
    EndingEchoScreen(JFrame owner){
        this.owner=owner;previousGlass=owner.getGlassPane();previousVisible=previousGlass.isVisible();previousFocus=focus.getFocusOwner();resizable=owner.isResizable();
        loop=Toolkit.getDefaultToolkit().getSystemEventQueue().createSecondaryLoop();
        panel=new EndingEchoPanel(()->{result=PuzzleResult.SOLVED;loop.exit();},System::nanoTime,new EndingEchoPanel.Sound(){
            public void start(double f,double p){sound.start(f,p);} public void update(double f,double p){sound.update(f,p);}
            public void complete(){sound.complete();} public void pause(boolean paused){sound.pause(paused);}
            public void close(){sound.close();}
        });
        keys=e->{
            if(released||focus.getFocusedWindow()!=owner){chord.reset();return false;}
            if(sequence!=null){sequence.handleKey(e);return true;}
            if(e.getID()==KeyEvent.KEY_PRESSED&&e.getKeyCode()==KeyEvent.VK_ESCAPE&&!panel.frozen())cancel();
            else if(DeveloperMode.TEMPORARY_PUZZLE_CHEAT&&chord.accept(e.getID(),e.getKeyCode(),e.isShiftDown()))panel.skip();
            else panel.handleKey(e);
            return true;
        };
        windows=new WindowAdapter(){@Override public void windowClosing(WindowEvent e){cancel();}@Override public void windowClosed(WindowEvent e){cancel();}@Override public void windowDeactivated(WindowEvent e){chord.reset();panel.pauseInteraction();}@Override public void windowActivated(WindowEvent e){panel.resumeInteraction();}};
    }
    PuzzleResult play(){
        if(!SwingUtilities.isEventDispatchThread())throw new IllegalStateException("EDT required");
        owner.setResizable(false);owner.setGlassPane(panel);panel.setVisible(true);panel.requestFocusInWindow();
        focus.addKeyEventDispatcher(keys);owner.addWindowListener(windows);
        CompletableFuture.supplyAsync(EndingEchoPanel::loadImages).whenComplete((images,error)->SwingUtilities.invokeLater(()->{
            if(released)return;
            if(error!=null){cancel();PreparationFailureDialog.show(owner,PreparationFailurePanel.Kind.RESOURCES);}
            else panel.ready(images);
        }));
        try{if(!loop.enter())cancel();}catch(RuntimeException ex){cancel();throw ex;}
        if(result!=PuzzleResult.SOLVED)release();
        return result;
    }
    boolean active(){return !released;}
    void finishSequence(java.util.List<String> pages,Runnable menu,Runnable cleanup){
        if(released||endingScheduled)return;endingScheduled=true;this.cleanup=cleanup;
        hold=new Timer(panel.holdRemainingMillis(),e->{
            if(released)return;
            java.awt.image.BufferedImage background=panel.backgroundSnapshot();
            panel.cancel();installSequence(background,pages,menu);
        });hold.setRepeats(false);hold.start();
    }
    void showSequence(java.awt.image.BufferedImage background,java.util.List<String> pages,Runnable menu,Runnable cleanup){
        if(released||endingScheduled)return;endingScheduled=true;this.cleanup=cleanup;
        owner.setResizable(false);focus.addKeyEventDispatcher(keys);owner.addWindowListener(windows);
        installSequence(background,pages,menu);
    }
    private void installSequence(java.awt.image.BufferedImage background,java.util.List<String> pages,Runnable menu){
        sequence=new EndingSequencePanel(background,pages,menu,this::release);
        sequence.setSize(owner.getContentPane().getSize());owner.setGlassPane(sequence);sequence.setVisible(true);sequence.doLayout();sequence.start();
    }
    void cancel(){loop.exit();release();}
    private void release(){
        if(released)return;released=true;if(hold!=null)hold.stop();panel.cancel();if(sequence!=null)sequence.cancel();
        focus.removeKeyEventDispatcher(keys);owner.removeWindowListener(windows);chord.reset();
        if(owner.getGlassPane()==panel||owner.getGlassPane()==sequence){owner.getGlassPane().setVisible(false);owner.setGlassPane(previousGlass);previousGlass.setVisible(previousVisible);}
        owner.setResizable(resizable);cleanup.run();
        if(previousFocus!=null&&previousFocus.isShowing())previousFocus.requestFocusInWindow();
    }
}
