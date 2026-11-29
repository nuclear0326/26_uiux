package timeescape.ui;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.Set;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import timeescape.core.*;
import timeescape.model.Era;

public final class VerifyTimeTravel122 {
    static int checks;
    static void ok(boolean b,String message){if(!b)throw new AssertionError(message);checks++;}
    static void blocked(Runnable r){try{r.run();throw new AssertionError("unexpected allowed travel");}catch(IllegalStateException expected){checks++;}}
    static void unchangedProgress(GameState.Snapshot a,GameState.Snapshot b){
        ok(a.completed().equals(b.completed())&&a.items().equals(b.items())&&a.flags().equals(b.flags())&&a.unlockedRooms().equals(b.unlockedRooms())&&a.unreadItems().equals(b.unreadItems()),"travel only changes room, never rewards or flags");
    }
    static void models(){
        GameState opening=GameState.newGame();opening.takePrototype();var tc=new TimeTravelController(opening);var snap=opening.snapshot();
        for(String id:new String[]{"present_1","past_1","future_1","missing"}){ok(!tc.canTravelTo(id),"tutorial never bypassed");blocked(()->new TimeTravelController(opening).travelTo(id));}
        ok(snap.equals(opening.snapshot()),"blocked travel is read only");
        opening.usePrototype();ok(!new TimeTravelController(opening).canTravelTo("past_1"),"failed prototype cannot travel before repairing");
        GameState s=VerifyDevice114.ready();tc=new TimeTravelController(s);snap=s.snapshot();tc.travelTo("past_1");unchangedProgress(snap,s.snapshot());
        ok(tc.canTravelTo("present_1")&&!tc.canTravelTo("future_1"),"can return from past before future unlocked");
        blocked(()->new TimeTravelController(s).travelTo("past_1"));blocked(()->new TimeTravelController(s).travelTo("future_1"));
        tc.travelTo("present_1");ok(s.powered()&&s.done("PZ021")&&!s.available("PZ004")&&!s.available("PZ021"),"return keeps light and completed puzzles");
        ok(TimeTravelGuide.goal(s).equals("과거로 이동해 책상 오른쪽 연구 메모를 읽으세요."),"return goal directs travel to the required past memo");
        timeescape.testutil.ExpandedProgress.coordinates(s);tc.travelTo("past_1");s.collectSparePart();timeescape.testutil.ExpandedProgress.archive(s);tc.travelTo("present_1");
        ok(!s.available("ACT_REPAIR")&&TimeTravelGuide.goal(s).contains("과거로"),"spare only installed in past");
        blocked(s::repairWatch);tc.travelTo("past_1");timeescape.testutil.ExpandedProgress.repair(s);snap=s.snapshot();
        for(String source:new String[]{"present_1","past_1","future_1"}){
            if(!s.roomId().equals(source))tc.travelTo(source);
            for(String dest:new String[]{"present_1","past_1","future_1"}){
                if(dest.equals(source)){ok(!tc.canTravelTo(dest),"same destination disabled");continue;}
                tc.travelTo(dest);unchangedProgress(snap,s.snapshot());tc.travelTo(source);
            }
        }
        if(s.era()!=Era.PAST)timeescape.testutil.ExpandedProgress.coordinates(s);tc.travelTo("past_1");s.collectSparePart();timeescape.testutil.ExpandedProgress.archive(s);ok(!s.hasSparePart(),"consumed spare cannot be farmed");
        tc.travelTo("future_1");timeescape.testutil.ExpandedProgress.core(s);tc.travelTo("present_1");blocked(s::installCorePart);blocked(s::escape);
        ok(TimeTravelGuide.goal(s).contains("미래로"),"core objective points back to future");
        tc.travelTo("future_1");s.installCorePart();tc.travelTo("past_1");blocked(s::escape);tc.travelTo("future_1");timeescape.testutil.ExpandedProgress.core(s);ok(!s.hasCorePart(),"consumed core cannot be farmed");s.escape();
        snap=s.snapshot();tc.travelTo("present_1");unchangedProgress(snap,s.snapshot());ok(TimeTravelGuide.goal(s).contains("완성"),"ending remains completed on return");
        var legacy=GameState.restore(s.catalog(),new GameState.Snapshot(1,s.roomId(),s.snapshot().completed(),s.snapshot().items(),s.snapshot().flags(),s.snapshot().unlockedRooms()));
        ok(new TimeTravelController(legacy).canTravelTo("past_1"),"v1 save remains supported");
        var retired=GameState.restore(s.catalog(),new GameState.Snapshot(2,"past_1",Set.of("INTRO_START","TUT001","ACT_FIRST_TRAVEL"),Set.of("DEVICE"),Set.of("intro_power_on","device_broken"),Set.of("present_1","past_1"),Set.of()));
        ok(new TimeTravelController(retired).canTravelTo("present_1")&&retired.done("ACT_FIRST_TRAVEL")&&retired.prototypeFailed(),"retired opening preserves history and permits returning for repair");
    }
    static void travel(VerifyInteractions97.Host h,String destination)throws Exception{
        var handler=new ItemUseHandler(h);handler.use("DEVICE");int saves=h.saves;var before=h.current.snapshot();h.events.clear();int[] close={0};
        DeviceActions a=new DeviceActions(h.current,h.deviceSelection,()->close[0]++,h.changed,null);
        SwingUtilities.invokeAndWait(()->{a.travelTo(destination);a.travelTo(destination);});
        ok(close[0]==1&&h.saves==saves+1,"single close and autosave for destination selection");unchangedProgress(before,h.current.snapshot());
        ok(h.events.contains("closeNote")&&h.events.contains("era:"+h.current.era())&&h.events.contains("sound:time_travel"),"all directions refresh audio and close notebook");
        ok(h.events.stream().filter(e->e.equals("sound:time_travel")).count()==1,"one warp sound");
        h.roundTrip();ok(h.current.roomId().equals(destination),"autosave reload keeps selected destination");
    }
    static void integration()throws Exception{
        try(var h=new VerifyInteractions97.Host()){
            h.current=VerifyDevice114.ready();travel(h,"past_1");travel(h,"present_1");travel(h,"past_1");
            timeescape.testutil.ExpandedProgress.coordinates(h.current);h.current.collectSparePart();timeescape.testutil.ExpandedProgress.archive(h.current);timeescape.testutil.ExpandedProgress.repair(h.current);travel(h,"future_1");timeescape.testutil.ExpandedProgress.core(h.current);travel(h,"present_1");travel(h,"future_1");
            new ItemUseHandler(h).use("DEVICE");var a=new DeviceActions(h.current,false,()->{},h.changed,null);a.activate();ok(h.current.isCoreInstalled()&&!h.current.hasCorePart(),"existing install action still consumes once");h.roundTrip();
            travel(h,"past_1");travel(h,"future_1");new ItemUseHandler(h).use("DEVICE");a=new DeviceActions(h.current,false,()->{},h.changed,null);a.activate();ok(h.endings==1&&h.current.isEscaped(),"existing ending path remains");h.roundTrip();
        }
    }
    static void visuals(Path out)throws Exception{
        GameFonts.installDefaults();TimeTravelPanel.loadThumbnails();
        GameState s=VerifyDevice114.ready();
        for(int[] size:new int[][]{{1440,875},{900,600},{600,500}}){
            int[] calls={0};DeviceActions a=new DeviceActions(s,false,()->calls[0]++,()->calls[0]++,null);
            var p=new TimeTravelPanel(new BufferedImage(size[0],size[1],BufferedImage.TYPE_INT_RGB),65,a,()->calls[0]++);p.setSize(size[0],size[1]);p.doLayout();
            ok(p.layoutFits(),"responsive bounds and button text "+size[0]);ok(p.cards[0].isEnabled()&&!p.cards[1].isEnabled()&&!p.cards[2].isEnabled(),"past available current and future disabled");
            var before=s.snapshot();p.cards[2].doClick(0);ok(!p.move.isEnabled(),"locked picture cannot select");p.cards[0].doClick(0);ok(p.move.isEnabled()&&before.equals(s.snapshot())&&calls[0]==0,"selecting card never travels or saves");
            p.getActionMap().get("close").actionPerformed(new ActionEvent(p,0,""));p.move.doClick(0);ok(calls[0]==1&&s.snapshot().equals(before),"Escape and late move are safe");
        }
        for(int index=0;index<3;index++){
            GameState state=VerifyDevice114.ready();if(index>0)state.moveToPast();if(index==2){timeescape.testutil.ExpandedProgress.coordinates(state);state.collectSparePart();timeescape.testutil.ExpandedProgress.archive(state);timeescape.testutil.ExpandedProgress.repair(state);state.moveToFuture();}
            final GameState sample=state;
            BufferedImage bg=VerifyDevice114.room(state,1440,875,false);int[] changes={0};
            var panel=new TimeTravelPanel(bg,65,new DeviceActions(state,false,()->changes[0]++,()->changes[0]++,null),()->{});
            panel.setSize(1440,875);panel.doLayout();panel.cards[index==0?0:1].doClick(0);
            BufferedImage image=new BufferedImage(1440,875,BufferedImage.TYPE_INT_RGB);Graphics2D g=image.createGraphics();panel.printAll(g);g.dispose();
            ImageIO.write(image,"png",out.resolve(String.format("%02d-time-selection.png",index+1)).toFile());ok(changes[0]==0,"preview never launches game or mutates progress");
            if(index<2){Rectangle card=panel.cards[2].getBounds();Color pixel=new Color(image.getRGB(card.x+30,card.y+30));ok(Math.max(pixel.getRed(),Math.max(pixel.getGreen(),pixel.getBlue()))<12,"locked image almost invisible");}
        }
    }
    public static void main(String[] args)throws Exception{
        ok(GraphicsEnvironment.isHeadless(),"no game window");models();integration();Path out=timeescape.testutil.ArtifactPaths.output("v122-preview");Files.createDirectories(out);
        TimeTravelPanel.loadThumbnails();SwingUtilities.invokeAndWait(()->{try{visuals(out);}catch(Exception e){throw new RuntimeException(e);}});
        System.out.println("PASS "+checks+" travel, save/load, callbacks, gates, no duplicate rewards, UI and locked-image checks");
    }
}
