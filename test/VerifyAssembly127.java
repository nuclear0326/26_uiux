package timeescape.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import javax.swing.*;
import javax.imageio.ImageIO;
import timeescape.core.*;
import timeescape.puzzle.*;
import timeescape.system.*;

/** Production model, real mouse input and isolated reward/save integration, without a game window. */
public final class VerifyAssembly127 {
    static int checks;
    static void ok(boolean b,String m){if(!b)throw new AssertionError(m);checks++;}
    static int[] solution(FutureAssemblyPuzzle p)throws Exception{var f=FutureAssemblyPuzzle.class.getDeclaredField("solution");f.setAccessible(true);return ((int[])f.get(p)).clone();}
    static void mouse(JButton b,int id,int button){b.dispatchEvent(new MouseEvent(b,id,0,id==MouseEvent.MOUSE_PRESSED&&button==1?InputEvent.BUTTON1_DOWN_MASK:0,b.getWidth()/2,b.getHeight()/2,1,false,button));}
    static void click(JButton b){mouse(b,MouseEvent.MOUSE_PRESSED,1);mouse(b,MouseEvent.MOUSE_RELEASED,1);}
    static void size(FuturePuzzlePanel p,int w,int h){p.setSize(w,h);VerifyClock125.layout(p);VerifyClock125.layout(p);}
    static void solveByClicks(FuturePuzzlePanel p)throws Exception{
        int[] goal=solution(p.assemblyModel);
        for(int i=0;i<FutureAssemblyPuzzle.COUNT;i++){int n=0;while(p.assemblyModel.ports(i)!=goal[i]&&n++<4)click(p.assemblyBoard.cell(i));ok(p.assemblyModel.ports(i)==goal[i],"solvable by rotation only: "+i);}
    }
    static void model()throws Exception{
        FutureAssemblyPuzzle p=new FutureAssemblyPuzzle();int[] before=p.snapshot(),goal=solution(p);
        ok(before.length==25&&FutureAssemblyPuzzle.SIZE==5&&!p.solved()&&FutureAssemblyPuzzle.isComplete(goal),"25 modules start unsolved, known connected solution exists");
        int sum=0,changed=0;
        for(int i=0;i<FutureAssemblyPuzzle.COUNT;i++){
            sum+=Integer.bitCount(goal[i]);if(before[i]!=goal[i])changed++;
            int r=i/5,c=i%5;ok(goal[i]>0,"no blank modules");
            ok(!(r==0&&(goal[i]&1)!=0)&&!(c==0&&(goal[i]&8)!=0)&&!(r==4&&(goal[i]&4)!=0)&&!(c==4&&(goal[i]&2)!=0),"solution stays inside board");
            for(int n=0;n<4;n++){p.rotate(i);ok(Integer.bitCount(p.ports(i))==Integer.bitCount(before[i]),"rotation preserves module contacts");}
            ok(Arrays.equals(before,p.snapshot()),"four rotations restore exactly; other modules unchanged");
        }
        ok(sum==48&&changed>=13,"connected spanning tree, meaningful initial rotation mix");
        ok(!p.rotate(-1)&&!p.rotate(25)&&Arrays.equals(before,p.snapshot()),"invalid cells ignored");
        before[0]=0;ok(p.ports(0)!=0,"snapshot is defensive");before=p.snapshot();
        int[] disconnected=new int[25];for(int i=0;i<FutureAssemblyPuzzle.COUNT;i++)disconnected[i]=i%5==0?2:i%5==4?8:10;
        ok(!FutureAssemblyPuzzle.isComplete(disconnected),"all contacts matched but five disconnected chains must fail");
        int[] bad=goal.clone();bad[0]|=1;ok(!FutureAssemblyPuzzle.isComplete(bad),"open outer edge fails");
        bad=goal.clone();bad[12]^=2;ok(!FutureAssemblyPuzzle.isComplete(bad),"unmatched interior edge fails");
        ok(!FutureAssemblyPuzzle.isComplete(null)&&!FutureAssemblyPuzzle.isComplete(new int[24]),"malformed board fails");
        for(int i=0;i<FutureAssemblyPuzzle.COUNT;i++)for(int n=0;n<4&&p.ports(i)!=goal[i];n++)p.rotate(i);
        ok(p.solved(),"entire initial board can be solved without moving pieces");p.reset();ok(Arrays.equals(before,p.snapshot()),"reset restores initial scramble");
    }
    static void image(FuturePuzzlePanel p,int w,int h,String file)throws Exception{
        size(p,w,h);VerifyLogin102.bounds(p);VerifyPuzzleLayout106.textBounds(p);
        BufferedImage im=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);Graphics2D g=im.createGraphics();p.printAll(g);g.dispose();
        Path dir=timeescape.testutil.ArtifactPaths.output("v155-preview");Files.createDirectories(dir);ImageIO.write(im,"png",dir.resolve(file+".png").toFile());
    }
    static void panels()throws Exception{
        GameFonts.installDefaults();
        for(int[] sz:new int[][]{{1000,820},{900,760}}){
            int[] done={0},closed={0};FuturePuzzlePanel p=new FuturePuzzlePanel("PZ025",()->done[0]++,()->closed[0]++);image(p,sz[0],sz[1],"initial-"+sz[0]);
            ok(p.assemblyBoard.getComponentCount()==25,"25 clickable modules, no rotation buttons");var initial=p.assemblyModel.snapshot();
            for(int i=0;i<FutureAssemblyPuzzle.COUNT;i++){
                JButton cell=p.assemblyBoard.cell(i);ok(cell.getWidth()>=75&&cell.getWidth()==cell.getHeight(),"readable square tile size");
                click(cell);ok(p.assemblyModel.ports(i)==FutureAssemblyPuzzle.clockwise(initial[i]),"real click rotates clockwise");
                for(int n=0;n<3;n++)click(cell);
            }
            ok(Arrays.equals(initial,p.assemblyModel.snapshot())&&done[0]==0,"all clicks preserve puzzle until confirmed");
            mouse(p.assemblyBoard.cell(0),MouseEvent.MOUSE_PRESSED,3);mouse(p.assemblyBoard.cell(0),MouseEvent.MOUSE_RELEASED,3);ok(Arrays.equals(initial,p.assemblyModel.snapshot()),"right click ignored");
            p.action.doClick(0);ok(done[0]==0,"incorrect circuit no completion");
            JButton stale=p.assemblyBoard.cell(5);mouse(stale,MouseEvent.MOUSE_PRESSED,1);VerifyExpanded123.button(p,"future-reset").doClick(0);size(p,sz[0],sz[1]);mouse(stale,MouseEvent.MOUSE_RELEASED,1);stale.doClick(0);ok(Arrays.equals(initial,p.assemblyModel.snapshot()),"reset rejects old module callbacks");
            solveByClicks(p);ok(p.assemblyModel.solved()&&done[0]==0,"correct circuit waits for explicit verification");image(p,sz[0],sz[1],"connected-"+sz[0]);
            p.action.doClick(0);p.action.doClick(0);p.developerSkip();click(p.assemblyBoard.cell(0));VerifyExpanded123.button(p,"future-reset").doClick(0);ok(done[0]==1&&p.assemblyModel.solved(),"completion once, late clicks and reset ignored");
            FuturePuzzlePanel cancel=new FuturePuzzlePanel("PZ025",()->done[0]++,()->closed[0]++);size(cancel,sz[0],sz[1]);click(cancel.assemblyBoard.cell(3));int[] state=cancel.assemblyModel.snapshot();cancel.cancelSession();click(cancel.assemblyBoard.cell(3));cancel.action.doClick(0);cancel.developerSkip();ok(done[0]==1&&Arrays.equals(state,cancel.assemblyModel.snapshot()),"cancel rejects input and rewards");
            FuturePuzzlePanel close=new FuturePuzzlePanel("PZ025",()->done[0]++,()->closed[0]++);VerifyExpanded123.button(close,"조사 종료").doClick(0);close.action.doClick(0);close.developerSkip();ok(closed[0]==1&&done[0]==1,"exit only cancels");
            FuturePuzzlePanel skip=new FuturePuzzlePanel("PZ025",()->done[0]++,()->{});skip.developerSkip();skip.developerSkip();ok(done[0]==2,"existing cheat completes once");
        }
    }
    public static void main(String[] args)throws Exception{
        ok(GraphicsEnvironment.isHeadless(),"no game window");model();GameState state=VerifyClock125.ready();state.complete("PZ023");timeescape.testutil.ExpandedProgress.future(state);state.complete("PZ024");state.complete("PZ030");var before=state.snapshot();
        SaveSlots disk=new SaveSlots(Files.createTempDirectory("assembly127-"),ProgressCatalog.standard());SaveQueue queue=new SaveQueue(disk);AtomicInteger saves=new AtomicInteger();AtomicReference<CompletableFuture<Void>> pending=new AtomicReference<>();
        SwingUtilities.invokeAndWait(()->{try{
            panels();
            PuzzleRunner cancel=new PuzzleRunner(Map.of("future_assembly",step->{FuturePuzzlePanel p=new FuturePuzzlePanel("PZ025",()->{throw new AssertionError("partial completion");},()->{});size(p,1000,820);click(p.assemblyBoard.cell(3));p.cancelSession();p.action.doClick(0);return PuzzleResult.CANCELLED;}),()->state,()->true,step->{throw new AssertionError("cancel saved");});
            ok(cancel.run("PZ025")==PuzzleRunner.Outcome.CANCELLED&&state.snapshot().equals(before)&&!disk.store(SaveSlots.Slot.AUTO).exists(),"partial exit does not consume components or save");
            GameState expected=GameState.restore(ProgressCatalog.standard(),before);expected.complete("PZ025");
            PuzzleRunner runner=new PuzzleRunner(Map.of("future_assembly",step->{
                int[] done={0};FuturePuzzlePanel p=new FuturePuzzlePanel("PZ025",()->done[0]++,()->{});size(p,1000,820);p.action.doClick(0);ok(done[0]==0&&state.snapshot().equals(before),"failed verification no reward");
                try{solveByClicks(p);}catch(Exception ex){throw new RuntimeException(ex);}ok(done[0]==0&&state.has("CORE")&&state.has("STABILIZER")&&saves.get()==0,"aligned board has not consumed components or saved");p.action.doClick(0);p.action.doClick(0);return PuzzleResult.from(done[0]==1);
            }),()->state,()->true,step->{saves.incrementAndGet();pending.set(queue.saveAuto(state.snapshot(),true));});
            ok(runner.run("PZ025")==PuzzleRunner.Outcome.COMPLETED&&state.snapshot().equals(expected.snapshot()),"same catalog effects after new puzzle completion");runner.run("PZ025");
            ok(saves.get()==1&&!state.has("CORE")&&!state.has("STABILIZER")&&state.has("CORE_ASSEMBLY")&&state.isItemUnread("CORE_ASSEMBLY")&&state.available("PZ031"),"components consumed, unread combined part granted, next puzzle open, one autosave");
        }catch(Exception e){throw new RuntimeException(e);}});
        pending.get().get(5,TimeUnit.SECONDS);queue.close();GameState loaded=disk.load(SaveSlots.Slot.AUTO).state();ok(loaded.snapshot().equals(state.snapshot())&&loaded.available("PZ031"),"reload preserves completion, rewards and next stage");
        System.out.println("PASS "+checks+" circuit, mouse input, boundary, connectivity, reward and save checks");
    }
}
