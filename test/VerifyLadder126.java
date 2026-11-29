package timeescape.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import timeescape.core.*;
import timeescape.puzzle.*;
import timeescape.system.*;

/** Real input and completion callbacks, entirely offscreen with isolated save files. */
public final class VerifyLadder126 {
    static int checks;
    static void ok(boolean b,String message){if(!b)throw new AssertionError(message);checks++;}
    static void size(FuturePuzzlePanel p,int w,int h){p.setSize(w,h);VerifyClock125.layout(p);VerifyClock125.layout(p);}
    static void click(FuturePuzzlePanel p,int row,int gap){Point q=p.ladderBoard.gapCenter(row,gap);p.ladderBoard.dispatchEvent(new MouseEvent(p.ladderBoard,MouseEvent.MOUSE_PRESSED,0,InputEvent.BUTTON1_DOWN_MASK,q.x,q.y,1,false,MouseEvent.BUTTON1));}
    static void model(){
        FutureLadderPuzzle p=new FutureLadderPuzzle();int fixed=0;
        for(int r=0;r<8;r++)for(int gap=0;gap<4;gap++)if(p.fixed(r,gap)){fixed++;ok(!p.toggle(r,gap)&&p.present(r,gap),"fixed rung cannot be removed");}
        ok(fixed==8&&p.route().receiver()==4,"exactly eight fixed rungs; initial route is not a win");
        ok(!p.toggle(-1,0)&&!p.toggle(8,0)&&!p.toggle(1,-1)&&!p.toggle(1,4),"invalid input ignored");
        int wins=0;
        for(int arrangement=0;arrangement<625;arrangement++){
            p.reset();int code=arrangement;
            for(int r=1;r<8;r+=2){int choice=code%5-1;code/=5;if(choice>=0)p.toggle(r,choice);}
            var route=p.route();if(route.receiver()==2)wins++;
            ok(route.receiver()>=0&&route.receiver()<5,"receiver within board");
            for(int i=1;i<route.points().size();i++){
                var a=route.points().get(i-1);var b=route.points().get(i);
                ok(a.lane()==b.lane()||a.row()==b.row(),"no diagonal shortcuts");
                if(a.row()==b.row())ok(p.present((int)a.row()-1,(int)Math.min(a.lane(),b.lane())),"horizontal energy follows installed rung");
            }
            ok(route.at(100).lane()==route.receiver()&&route.at(-1).row()==0,"route endpoints clamped");
        }
        ok(wins>0&&wins<625,"solvable but not every placement wins");
        p.reset();p.toggle(1,0);ok(p.route().receiver()==2,"known valid path reaches goal");
        var frozen=p.route();p.toggle(1,1);ok(frozen.receiver()==2,"route snapshot immutable");
        p.reset();ok(p.fixed(0,0)&&!p.present(1,1),"reset preserves fixed rungs only");
    }
    static void image(FuturePuzzlePanel p,int w,int h,String name)throws Exception{
        size(p,w,h);VerifyLogin102.bounds(p);VerifyPuzzleLayout106.textBounds(p);
        BufferedImage im=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);Graphics2D g=im.createGraphics();p.printAll(g);g.dispose();
        Path dir=timeescape.testutil.ArtifactPaths.output("v126-ladder");Files.createDirectories(dir);ImageIO.write(im,"png",dir.resolve(name+".png").toFile());
    }
    static void panels()throws Exception{
        GameFonts.installDefaults();
        for(int[] sz:new int[][]{{1000,820},{900,760}}){
            int[] done={0};FuturePuzzlePanel p=new FuturePuzzlePanel("PZ024",()->done[0]++,()->{});image(p,sz[0],sz[1],"initial-"+sz[0]);
            for(int row=0;row<8;row+=2)for(int gap=0;gap<4;gap++){click(p,row,gap);ok(!p.ladderModel.editable(row),"fixed row click blocked");}
            click(p,1,0);ok(p.ladderModel.present(1,0),"click places rung");click(p,1,1);ok(!p.ladderModel.present(1,0)&&p.ladderModel.present(1,1),"one editable rung per row");click(p,1,1);ok(!p.ladderModel.present(1,1),"repeat click removes editable rung");
            p.action.doClick(0);p.advanceFall(.45);ok(done[0]==0&&!p.action.isEnabled(),"animation does not complete early or retrigger");click(p,1,0);ok(!p.ladderModel.present(1,0),"input locked while falling");image(p,sz[0],sz[1],"energy-"+sz[0]);
            p.advanceFall(100);ok(done[0]==0&&p.action.isEnabled(),"wrong receiver does not complete and can retry");
            p.action.doClick(0);VerifyExpanded123.button(p,"future-reset").doClick(0);p.advanceFall(100);ok(done[0]==0&&p.action.isEnabled()&&p.ladderModel.route().receiver()==4,"reset during fall cancels stale completion");
            click(p,1,0);p.action.doClick(0);p.advanceFall(.4);ok(done[0]==0,"valid route still waits for receiver");p.advanceFall(100);p.advanceFall(100);p.developerSkip();ok(done[0]==1,"normal arrival once only");p.removeNotify();
            FuturePuzzlePanel cancel=new FuturePuzzlePanel("PZ024",()->done[0]++,()->{});size(cancel,sz[0],sz[1]);click(cancel,1,0);cancel.action.doClick(0);cancel.cancelSession();cancel.advanceFall(100);cancel.developerSkip();ok(done[0]==1&&VerifyExpanded123.get(cancel,"fallTimer")==null,"cancel stops animation and stale reward");cancel.removeNotify();
            FuturePuzzlePanel close=new FuturePuzzlePanel("PZ024",()->done[0]++,()->{});size(close,sz[0],sz[1]);click(close,1,0);close.action.doClick(0);VerifyExpanded123.button(close,"조사 종료").doClick(0);close.advanceFall(100);ok(done[0]==1&&VerifyExpanded123.get(close,"fallTimer")==null,"exit stops timer without reward");
            FuturePuzzlePanel skip=new FuturePuzzlePanel("PZ024",()->done[0]++,()->{});skip.developerSkip();skip.developerSkip();ok(done[0]==2,"developer skip still completes once");
        }
    }
    public static void main(String[] args)throws Exception{
        ok(GraphicsEnvironment.isHeadless(),"no game window");model();
        GameState state=VerifyClock125.ready();state.complete("PZ023");timeescape.testutil.ExpandedProgress.future(state);var before=state.snapshot();
        SaveSlots disk=new SaveSlots(Files.createTempDirectory("ladder126-"),ProgressCatalog.standard());SaveQueue queue=new SaveQueue(disk);
        AtomicInteger saves=new AtomicInteger();AtomicReference<CompletableFuture<Void>> pending=new AtomicReference<>();
        SwingUtilities.invokeAndWait(()->{try{
            panels();
            GameState expected=GameState.restore(ProgressCatalog.standard(),before);expected.complete("PZ024");
            PuzzleRunner runner=new PuzzleRunner(Map.of("future_ladder",step->{
                int[] done={0};FuturePuzzlePanel p=new FuturePuzzlePanel("PZ024",()->done[0]++,()->{});size(p,1000,820);
                p.action.doClick(0);p.advanceFall(100);ok(done[0]==0&&state.snapshot().equals(before)&&saves.get()==0,"failed route no reward or save");
                click(p,1,0);p.action.doClick(0);p.advanceFall(.6);ok(!state.has("STABILIZER")&&!state.done("PZ024")&&saves.get()==0,"during fall no reward or save");
                p.advanceFall(100);p.advanceFall(100);p.removeNotify();return PuzzleResult.from(done[0]==1);
            }),()->state,()->true,step->{saves.incrementAndGet();pending.set(queue.saveAuto(state.snapshot(),true));});
            ok(runner.run("PZ024")==PuzzleRunner.Outcome.COMPLETED&&state.snapshot().equals(expected.snapshot()),"unchanged catalog reward effects");runner.run("PZ024");
            ok(saves.get()==1&&state.has("STABILIZER")&&state.isItemUnread("STABILIZER")&&state.available("PZ030"),"one save, unread item and next stage open");
        }catch(Exception e){throw new RuntimeException(e);}});
        pending.get().get(5,TimeUnit.SECONDS);queue.close();GameState loaded=disk.load(SaveSlots.Slot.AUTO).state();ok(loaded.snapshot().equals(state.snapshot())&&loaded.available("PZ030"),"reload retains completed puzzle, reward, unread and next stage");
        System.out.println("PASS "+checks+" fixed rung, route, input, animation, reward, auto-save and reload checks");
    }
}
