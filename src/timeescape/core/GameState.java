package timeescape.core;
import timeescape.system.GameText;

import java.util.*;
import timeescape.model.Era;

/** Mutable progress; content rules and disk persistence are separate services. */
public final class GameState {
    private final ProgressCatalog catalog;
    private final Set<String> completed = new HashSet<>();
    private final Set<String> items = new HashSet<>();
    private final Set<String> unreadItems = new HashSet<>();
    private final Set<String> flags = new HashSet<>();
    private final Set<String> unlockedRooms = new HashSet<>();
    private String roomId;

    public GameState() { this(ProgressCatalog.standard()); }
    /** New scenario entry. The plain constructor remains the legacy/save hydration baseline. */
    public static GameState newGame() {
        GameState state = new GameState();
        state.complete("INTRO_START");
        return state;
    }
    public boolean introScenario() { return done("INTRO_START"); }
    public boolean introPresent() { return introScenario() && era() == Era.PRESENT && !done("ACT_FIRST_TRAVEL") && !done("ACT_START_FAILURE"); }
    /** Only an unmigrated retired opening uses the old disabled-device presentation. */
    public boolean firstTravelComplete() { return introScenario() && done("ACT_FIRST_TRAVEL") && !prototypeFailed(); }
    public boolean prototypeFailed() { return done("ACT_START_FAILURE"); }
    public String introGoal() {
        if(prototypeFailed() && era()==Era.PAST) return GameText.get("progress_message.001");
        if(prototypeFailed() && era()==Era.PRESENT) return !powered()?GameText.get("progress_message.002"):canDepart()?GameText.get("progress_message.003"):GameText.get("progress_message.004");
        return introPresent() ? (has("DEVICE")
            ? GameText.get("progress_message.005")
            : GameText.get("progress_message.006"))
            : GameText.get("progress_message.007");
    }
    public void takePrototype() { complete("TUT001"); }
    /** The prototype fails in the present; later repairs unlock the normal past gate. */
    public void usePrototype() {
        if (!introPresent() || !available("ACT_START_FAILURE"))
            throw new IllegalStateException(GameText.get("progress_message.008"));
        complete("ACT_START_FAILURE");
    }
    public GameState(ProgressCatalog catalog) {
        this.catalog = Objects.requireNonNull(catalog);
        flags.add(StoryProgress.VERSION);
        roomId = catalog.initialRoom();
        unlockedRooms.add(roomId);
        settleAutomaticSteps();
    }
    public ProgressCatalog catalog() { return catalog; }
    public String roomId() { return roomId; }
    public Era era() { return catalog.rooms().get(roomId).era(); }
    public String locationTitle() { return catalog.rooms().get(roomId).title(); }
    public boolean has(String id) { return items.contains(id); }
    public boolean isItemUnread(String id) { return unreadItems.contains(id); }
    public boolean markItemRead(String id) { return unreadItems.remove(id); }
    private void acquire(String id) { if(items.add(id)) unreadItems.add(id); }
    public boolean flag(String id) { return flags.contains(id); }
    void enableStoryTracking(){flags.add(StoryProgress.VERSION);}
    public boolean markDialogueShown(String scene){String flag=StoryProgress.flagFor(scene);enableStoryTracking();return flags.add(flag);}
    public boolean dialogueShown(String scene){return flag(StoryProgress.flagFor(scene));}
    public boolean roomUnlocked(String id) { return unlockedRooms.contains(id); }
    public boolean done(String id) {
        if (id.equals("PZ005")) id = "M_DEVICE"; // Legacy alias; never a second progress entry.
        final String key = id;
        if (catalog.missions().stream().anyMatch(m -> m.id().equals(key)))
            return completed.containsAll(catalog.mission(key).completion());
        return completed.contains(id);
    }
    public boolean diagnosticSatisfied(){return done("PZ028") || done("PZ011") || isWatchRepaired();}
    /** Legacy earned cores remain valid without replaying acquisition or inventing new completion IDs. */
    public boolean coreSeparationSatisfied(){return done("PZ030")||done("PZ003")||done("PZ025")||done("PZ026");}
    public boolean timeLinksSatisfied(){return done("PZ031")||done("PZ026")||isCoreInstalled()||isEscaped();}
    private boolean retiredCoreStep(String id){return catalog.steps().containsKey("PZ030") && (id.equals("PZ003") || (id.equals("PZ030")&&coreSeparationSatisfied()));}
    private boolean requirementsMet(ProgressCatalog.Step step){
        if(completed.containsAll(step.requires()))return true;
        return step.id().equals("PZ025")&&done("PZ003")&&step.requires().stream().filter(id->!id.equals("PZ030")).allMatch(this::done);
    }
    public boolean available(String id) {
        if(retiredCoreStep(id))return false;
        if(id.equals("PZ031")&&timeLinksSatisfied())return false;
        if(id.equals("PZ028") && diagnosticSatisfied())return false;
        if(id.equals("ACT_FIRST_TRAVEL"))return false; // Retired action retained for save hydration only.
        if (!introScenario() && (id.equals("TUT001") || id.equals("ACT_FIRST_TRAVEL") || id.equals("ACT_START_FAILURE"))) return false;
        if (introPresent() && !Set.of("TUT001", "ACT_START_FAILURE").contains(id)) return false;
        // Only the retired direct-to-past opening remains gated. The current failure
        // scenario resumes normal repair and future unlock after reaching the past.
        if (firstTravelComplete() && !prototypeFailed() && Set.of("ACT_REPAIR", "GATE002").contains(id)) return false;
        if (isWatchRepaired() && Set.of("PZ033","PZ029").contains(id)) return false;
        ProgressCatalog.Step step = catalog.steps().get(id);
        // Pre-expansion saves retain their earned final core without replaying new puzzles.
        if (id.equals("ACT_INSTALL") && done("PZ003") && !done("PZ024") && has("CORE"))
            return step != null && !done(id) && roomId.equals(step.room());
        return step != null && !completed.contains(id) && roomId.equals(step.room())
            && (step.mission().isBlank() || !missionLocked(step.mission()))
            && (requirementsMet(step) || (id.equals("PZ009") && done("PZ008")) || (id.equals("PZ029") && done("PZ011") && step.requires().stream().filter(key->!key.equals("PZ028")).allMatch(this::done)))
            && items.containsAll(step.items());
    }
    public void complete(String id) {
        if (!catalog.steps().containsKey(id)) throw new IllegalArgumentException("Unknown step: " + id);
        if (completed.contains(id)) return;
        if (!available(id)) throw new IllegalStateException(GameText.get("progress_message.009") + id);
        apply(catalog.steps().get(id));
        settleAutomaticSteps();
    }
    private void apply(ProgressCatalog.Step step) {
        if (!completed.add(step.id())) return;
        if (step.id().equals("ACT_INSTALL")) { items.remove("CORE"); unreadItems.remove("CORE"); }
        items.removeAll(step.consume());
        unreadItems.removeAll(step.consume());
        step.grant().forEach(this::acquire);
        flags.addAll(step.flags());
        unlockedRooms.addAll(step.unlock());
    }
    private void settleAutomaticSteps() {
        boolean changed;
        do {
            changed = false;
            for (ProgressCatalog.Step step : catalog.steps().values()) {
                if (step.automatic() && available(step.id())) { apply(step); changed = true; }
            }
        } while (changed);
    }
    /** Pickup gate shared by clicks and hints. Old saves already repairing may continue. */
    public boolean canCollect(String id) {
        var item=catalog.items().get(id);
        if(introPresent() || item==null || !roomId.equals(item.room()))return false;
        boolean legacyRepair=Set.of("CASE","CELL","MODULE").contains(id) && done("PZ008");
        return completed.containsAll(item.requires()) || legacyRepair;
    }
    public void collect(String id) {
        if (introPresent()) throw new IllegalStateException(introGoal());
        ProgressCatalog.Item item = catalog.items().get(id);
        if (item == null) throw new IllegalArgumentException("Unknown item: " + id);
        if (!canCollect(id))
            throw new IllegalStateException(GameText.get("progress_message.010") + id);
        if (!item.blockedBy().isBlank() && completed.contains(item.blockedBy())) return;
        acquire(id);
        settleAutomaticSteps();
    }
    public boolean canEnter(String destination) {
        return unlockedRooms.contains(destination) && catalog.rooms().get(roomId).exits().contains(destination);
    }
    public void enterRoom(String destination) {
        if (!canEnter(destination)) throw new IllegalStateException(GameText.get("progress_message.011") + destination);
        roomId = destination;
        settleAutomaticSteps();
    }
    public boolean missionLocked(String id) {
        // Saves already inside the repair branch keep their earned progress.
        if(id.equals("M_DEVICE") && done("PZ008"))return false;
        return !completed.containsAll(catalog.mission(id).requires());
    }
    public int missionCompletedCount(String id) {
        return (int) catalog.missionSteps(id).stream().filter(s -> done(s.id())).count();
    }
    public Optional<ProgressCatalog.Step> nextStep(String mission) {
        List<ProgressCatalog.Step> pending = catalog.missionSteps(mission).stream().filter(s -> !done(s.id())).toList();
        // Select a ready dependency, not merely the next display-order number.
        return pending.stream().filter(s -> completed.containsAll(s.requires())).findFirst()
            .or(() -> pending.stream().findFirst());
    }
    public String missionNext(String id) {
        if(prototypeFailed() && powered() && id.equals("M_USB") && done("PZ006") && !done("PZ001")) return GameText.get("progress_message.012");
        if(id.equals("M_USB") && powered() && !has("CIPHER_TABLE") && !done("PZ006"))return GameText.get("progress_message.013");
        if (missionLocked(id)) return catalog.mission(id).requires().stream().filter(key -> !done(key))
            .sorted().map(key -> catalog.steps().get(key).prompt()).findFirst().orElse("");
        if (done(id)) return catalog.mission(id).finishedText();
        return nextStep(id).map(step -> !items.containsAll(step.items()) && !step.itemPrompt().isBlank()
            ? step.itemPrompt() : step.prompt()).orElse("");
    }
    public List<ProgressCatalog.Step> objectSteps(String object) {
        return catalog.steps().values().stream()
            .filter(s -> s.room().equals(roomId) && s.object().equals(object) && !done(s.id()))
            .filter(s -> !s.id().equals("PZ028") || !diagnosticSatisfied())
            .filter(s -> !retiredCoreStep(s.id()))
            .filter(s -> !s.id().equals("PZ031") || !timeLinksSatisfied())
            .sorted(Comparator.comparingInt(ProgressCatalog.Step::order).thenComparing(ProgressCatalog.Step::id)).toList();
    }
    public Optional<ProgressCatalog.Step> nextObjectStep(String object) {
        List<ProgressCatalog.Step> pending = objectSteps(object);
        return pending.stream().filter(this::requirementsMet).findFirst()
            .or(() -> pending.stream().findFirst());
    }

    /** Detached ID-based snapshot for inspection and save-file persistence. */
    public record Snapshot(int schemaVersion, String roomId, Set<String> completed,
                           Set<String> items, Set<String> flags, Set<String> unlockedRooms, Set<String> unreadItems) {
        public Snapshot(int version,String room,Set<String> completed,Set<String> items,Set<String> flags,Set<String> rooms) { this(version,room,completed,items,flags,rooms,Set.of()); }
        public Snapshot {
            completed = Set.copyOf(completed); items = Set.copyOf(items);
            flags = Set.copyOf(flags); unlockedRooms = Set.copyOf(unlockedRooms); unreadItems = Set.copyOf(unreadItems);
        }
    }
    public Snapshot snapshot() { return new Snapshot(2,roomId,completed,items,flags,unlockedRooms,unreadItems); }

    /** Restore values directly: never replay rewards, consumption or completion callbacks. */
    public static GameState restore(ProgressCatalog catalog, Snapshot snapshot) {
        if (snapshot.schemaVersion() != 1 && snapshot.schemaVersion() != 2) throw new IllegalArgumentException("Unsupported save version");
        if (!catalog.rooms().containsKey(snapshot.roomId())
            || !snapshot.unlockedRooms().contains(snapshot.roomId())
            || !snapshot.unlockedRooms().contains(catalog.initialRoom())
            || !catalog.rooms().keySet().containsAll(snapshot.unlockedRooms())
            || !catalog.steps().keySet().containsAll(snapshot.completed())
            || !catalog.items().keySet().containsAll(snapshot.items()))
            throw new IllegalArgumentException("Save references unavailable content");
        if (!snapshot.items().containsAll(snapshot.unreadItems()) || (snapshot.schemaVersion()==1 && !snapshot.unreadItems().isEmpty())) throw new IllegalArgumentException("Invalid unread items");
        Set<String> knownFlags = new HashSet<>(StoryProgress.flags());
        for (var step : catalog.steps().values()) knownFlags.addAll(step.flags());
        if (!knownFlags.containsAll(snapshot.flags())) throw new IllegalArgumentException("Unknown environment state");
        GameState result = new GameState(catalog);
        result.roomId = snapshot.roomId();
        result.completed.clear(); result.completed.addAll(snapshot.completed());
        result.items.clear(); result.items.addAll(snapshot.items());
        result.unreadItems.clear(); result.unreadItems.addAll(snapshot.unreadItems());
        result.flags.clear(); result.flags.addAll(snapshot.flags());
        result.unlockedRooms.clear(); result.unlockedRooms.addAll(snapshot.unlockedRooms());
        // Preserve the old trip, current room, inventory, read markers and earned progress.
        // Map its already-failed prototype to the current failure event without replaying
        // rewards or effects. The player can return to the present and finish normal repair.
        // Do not award GATE001 or any puzzle: those still require the real repair chain.
        if (result.firstTravelComplete()) {
            ProgressCatalog.Step failure = catalog.steps().get("ACT_START_FAILURE");
            if (failure != null) {
                result.completed.add(failure.id());
                result.flags.addAll(failure.flags());
            }
        }
        // A pre-reorder save may have assembled its module but not calibrated yet.
        // Grant only the newly earned room gate, never replay rewards or consumption.
        ProgressCatalog.Step pastGate = catalog.steps().get("GATE001");
        if (pastGate != null && !result.done("GATE001") && !result.firstTravelComplete()
                && !result.introPresent() && result.completed.containsAll(pastGate.requires())
                && result.items.containsAll(pastGate.items())) {
            result.completed.add(pastGate.id());
            result.unlockedRooms.addAll(pastGate.unlock());
        }
        StoryProgress.migrateLegacy(result);
        return result;
    }

    // Compatibility facade: existing UI and its design remain unchanged.
    public boolean powered() { return (flag("intro_power_on") && !prototypeFailed()) || flag("power_restored"); }
    public boolean usbComplete() { return done("PZ007"); }
    public boolean deviceComplete() { return done("M_DEVICE"); }
    public boolean canDepart() { return introPresent() ? available("ACT_START_FAILURE") : usbComplete() && deviceComplete(); }
    public String usbNext() { return missionNext("M_USB"); }
    public String deviceNext() { return missionNext("M_DEVICE"); }
    public boolean hasSparePart() { return has("SPARE") || has("TUNED_SPARE"); }
    public boolean isWatchRepaired() { return flag("watch_repaired"); }
    public boolean isDiagnosisComplete() { return done("PZ001"); }
    public boolean hasCorePart() { return has("CORE_ASSEMBLY") || (!done("PZ024") && has("CORE")) || (flag("core_inserted") && !isCoreInstalled()); }
    public boolean isCoreInstalled() { return flag("core_installed"); }
    public boolean isEscaped() { return flag("escaped"); }
    public void completeDiagnosis() { complete("PZ001"); }
    public void collectSparePart() { complete("PZ002"); }
    public void repairWatch() { complete("ACT_REPAIR"); }
    public void collectCorePart() { if(!coreSeparationSatisfied())complete(catalog.steps().containsKey("PZ030")?"PZ030":"PZ003"); }
    public void installCorePart() { complete("ACT_INSTALL"); }
    public void escape() { complete("ACT_ESCAPE"); }
    public void moveToPast() {
        if (introPresent()) { usePrototype(); return; }
        if (era() != Era.PRESENT) throw new IllegalStateException(GameText.get("progress_message.014"));
        enterRoom("past_1");
    }
    public void moveToFuture() {
        if (era() != Era.PAST) throw new IllegalStateException(GameText.get("progress_message.015"));
        enterRoom("future_1");
    }
}
