package timeescape.ui;

import java.awt.GraphicsEnvironment;
import java.nio.file.Files;
import java.util.*;
import timeescape.core.*;
import timeescape.system.*;

/** Real state, device actions and disk persistence, without a game window. */
public final class VerifyProgressCompatibility139 {
    static int checks;
    static void ok(boolean value,String why){if(!value)throw new AssertionError(why);checks++;}
    static GameState.Snapshot retired(int version,String room){
        return new GameState.Snapshot(version,room,Set.of("INTRO_START","TUT001","ACT_FIRST_TRAVEL"),
            Set.of("DEVICE"),Set.of("intro_power_on","device_broken"),Set.of("present_1","past_1"),
            version==2?Set.of("DEVICE"):Set.of());
    }
    static void migrated(){
        for(int version:new int[]{1,2})for(String room:List.of("present_1","past_1")){
            var old=retired(version,room);var s=GameState.restore(ProgressCatalog.standard(),old);var now=s.snapshot();
            ok(now.items().equals(old.items())&&now.unreadItems().equals(old.unreadItems()),"items and read markers preserved");
            ok(now.roomId().equals(room)&&now.unlockedRooms().equals(old.unlockedRooms()),"location and opened rooms preserved");
            var added=new HashSet<>(now.completed());added.removeAll(old.completed());
            ok(now.completed().containsAll(old.completed())&&added.equals(Set.of("ACT_START_FAILURE")),"failure alias only, no invented puzzle completion");
            ok(now.flags().containsAll(old.flags())&&s.prototypeFailed()&&!s.firstTravelComplete(),"retired history retained but active failure migrated");
            ok(!s.done("GATE001")&&!s.roomUnlocked("future_1")&&!s.available("PZ022"),"initial repair and research not bypassed");
            ok(!s.powered(),"old opening cannot pretend the unrestored present is powered");
            ok(GameState.restore(s.catalog(),now).snapshot().equals(now),"repeated restore is idempotent");
            String destination=room.equals("past_1")?"present_1":"past_1";
            ok(new TimeTravelController(s).canTravelTo(destination),"already opened destinations usable");
            ok(TimeTravelGuide.goal(s).contains(room.equals("past_1")?"현재로":"배전함"),"actual first task shown");
        }
        var fresh=GameState.newGame();var snap=fresh.snapshot();
        ok(GameState.restore(fresh.catalog(),snap).snapshot().equals(snap),"new opening unchanged");
    }
    static void travel(GameState s,String destination){
        int[] changed={0};var actions=new DeviceActions(s,false,()->{},()->changed[0]++,null);
        ok(actions.canTravelTo(destination),"device can select "+destination);actions.travelTo(destination);
        ok(changed[0]==1&&s.roomId().equals(destination),"device change callback exactly once");
    }
    static void legacyFullRoute()throws Exception{
        var disk=new SaveSlots(Files.createTempDirectory("compat139-"),ProgressCatalog.standard());
        var old=retired(2,"past_1");disk.saveManual(SaveSlots.Slot.ONE,old);
        GameState s=disk.load(SaveSlots.Slot.ONE).state();travel(s,"present_1");
        for(String id:List.of("PZ004","ACT_GET_CIPHER","PZ006","PZ001"))s.complete(id);
        s.collect("USB");s.complete("PZ007");s.complete("PZ021");
        for(String id:List.of("CASE","CELL","MODULE"))s.collect(id);s.complete("PZ010");
        ok(s.done("GATE001")&&!s.roomUnlocked("future_1"),"initial repair earns past gate only");
        travel(s,"past_1");for(String id:List.of("ACT_READ_PAST_MEMO","PZ022","ACT_READ_ARCHIVE","PZ032","PZ027"))s.complete(id);
        travel(s,"present_1");for(String id:List.of("PZ023","PZ008","PZ028","PZ011"))s.complete(id);
        travel(s,"past_1");for(String id:List.of("PZ002","PZ033","PZ029"))s.complete(id);
        int[] changed={0};var repair=new DeviceActions(s,true,()->{},()->changed[0]++,null);
        ok(repair.isActionEnabled(),"migrated device permits real part installation");repair.activate();
        ok(changed[0]==1&&s.isWatchRepaired()&&!s.has("TUNED_SPARE")&&s.roomUnlocked("future_1"),"repair consumes part and opens future");
        travel(s,"future_1");for(String id:List.of("PZ024","PZ030","PZ025","PZ031","PZ026"))s.complete(id);
        s.installCorePart();s.escape();
        ok(s.isEscaped()&&!s.has("CORE_ASSEMBLY")&&s.done("ACT_FIRST_TRAVEL"),"retired opening reaches ending, history retained");
        var expected=s.snapshot();disk.saveManual(SaveSlots.Slot.TWO,expected);
        ok(disk.load(SaveSlots.Slot.TWO).state().snapshot().equals(expected),"completed progress survives disk reload");
        ok(disk.load(SaveSlots.Slot.ONE).state().snapshot().equals(GameState.restore(s.catalog(),old).snapshot()),"other slot not changed");
        for(String destination:List.of("present_1","past_1","future_1"))travel(s,destination);
        ok(s.snapshot().equals(expected),"revisits do not repeat rewards or consumption");
    }
    static GameState withoutResearch(GameState s){
        var snap=s.snapshot();var completed=new HashSet<>(snap.completed());completed.removeAll(Set.of("PZ032","PZ027"));
        var items=new HashSet<>(snap.items());items.removeAll(Set.of("CORE_BLUEPRINT","CORE_BLUEPRINT_PIECES"));
        var unread=new HashSet<>(snap.unreadItems());unread.retainAll(items);
        return GameState.restore(s.catalog(),new GameState.Snapshot(2,snap.roomId(),completed,items,snap.flags(),snap.unlockedRooms(),unread));
    }
    static void missingResearch()throws Exception{
        // A genuine downstream checkpoint with clock/report/USB, before new research existed.
        var s=withoutResearch(VerifyDeviceDiagnostic136.ready());var before=s.snapshot();
        ok(s.done("PZ023")&&s.done("PZ008")&&!s.available("PZ028"),"old clock and blueprint completion retained");
        ok(TimeTravelGuide.goal(s).contains("왼쪽 맨 위 서랍")&&s.snapshot().equals(before),"guide resolves missing prerequisite with actual drawer location without changing state");
        travel(s,"past_1");s.complete("PZ032");ok(TimeTravelGuide.goal(s).contains("복원"),"after archive, next missing blueprint is shown");
        s.complete("PZ027");ok(TimeTravelGuide.goal(s).contains("현재 PC"),"after research, diagnosis becomes the objective");
        travel(s,"present_1");ok(s.available("PZ028"),"following guide actually enables diagnosis");
        s.complete("PZ028");ok(TimeTravelGuide.goal(s).contains("시간 좌표"),"new report advances goal");
        s.complete("PZ011");ok(TimeTravelGuide.goal(s).contains("황동 장치"),"coordinates advance to past repair");
        var disk=new SaveSlots(Files.createTempDirectory("goal139-"),s.catalog());disk.saveManual(SaveSlots.Slot.ONE,s.snapshot());
        var loaded=disk.load(SaveSlots.Slot.ONE).state();ok(loaded.snapshot().equals(s.snapshot())&&TimeTravelGuide.goal(loaded).equals(TimeTravelGuide.goal(s)),"goal and records stable after reload");
        var future=withoutResearch(VerifyCoreSeparation137.ready());
        ok(!future.available("PZ030")&&TimeTravelGuide.goal(future).contains("서류 보관함"),"missing research also identified for future extraction");
        var snap=future.snapshot();var completed=new HashSet<>(snap.completed());completed.add("PZ003");var items=new HashSet<>(snap.items());items.add("CORE");
        var earned=GameState.restore(future.catalog(),new GameState.Snapshot(2,snap.roomId(),completed,items,snap.flags(),snap.unlockedRooms(),snap.unreadItems()));
        ok(earned.available("PZ025")&&TimeTravelGuide.goal(earned).contains("결합"),"earned legacy core does not require replaying new research");
    }
    public static void main(String[] args)throws Exception{
        ok(GraphicsEnvironment.isHeadless(),"no game window");migrated();legacyFullRoute();missingResearch();
        VerifyRevisitProgression.fullRoute();
        System.out.println("PASS "+checks+" compatibility, full retired/new routes, real device actions, items, prerequisite hints and disk reload checks; no game launched");
    }
}
