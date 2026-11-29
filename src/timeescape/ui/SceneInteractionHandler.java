package timeescape.ui;
import timeescape.system.GameText;
import java.util.Objects;
import timeescape.core.GameState;
import timeescape.model.Era;

/** Scene clicks and pickup routing; puzzle completion still belongs to PuzzleRunner. */
final class SceneInteractionHandler {
    private final InteractionHost host;
    SceneInteractionHandler(InteractionHost host){this.host=Objects.requireNonNull(host);}
    void interact(String id) {
        if(host.blocked())return;
        GameState state=host.state();
        if (state.introPresent()) {
            if (id.equals("CASE") && !state.has("DEVICE")) {
                state.takePrototype();
                host.play("item_pickup");
                host.log(GameText.get("investigate.001"));
                host.refresh();
            } else host.explain(id.equals("POWER") ? GameText.get("investigate.002") + state.introGoal() : state.introGoal());
            return;
        }
        if (state.era() == Era.PRESENT && !state.powered() && !id.equals("POWER")) {
            host.explain(GameText.get("investigate.003"));
            return;
        }
        if (id.equals("MEMO") && state.era()==Era.PRESENT) {
            if(!state.done("ACT_GET_CIPHER")){state.complete("ACT_GET_CIPHER");host.play("item_pickup");host.log(GameText.get("investigate.004"));host.refresh();}
            host.openMemo();return;
        }
        if (id.equals("PAST_MEMO") && state.era()==Era.PAST) {
            if(!state.done("PZ022")&&!state.done("ACT_READ_PAST_MEMO")){
                if(!state.available("ACT_READ_PAST_MEMO")){host.explain(TimeTravelGuide.goal(state));return;}
                state.complete("ACT_READ_PAST_MEMO");host.log(GameText.get("investigate.005"));host.refresh();
            }
            host.openResearchMemo();return;
        }
        var item = state.catalog().items().get(id);
        if (item != null && state.roomId().equals(item.room())) {
            if(!state.canCollect(id)){
                host.explain(GameText.get("investigate.006"));
                return;
            }
            state.collect(id);
            host.log(GameText.get("investigate.007")+InventoryPanel.itemName(state,id)+". "+TimeTravelGuide.goal(state));
            host.refresh();
            return;
        }
        if(id.equals("PAST_PRECISION") && state.isWatchRepaired()) {host.explain(GameText.get("investigate.008"));return;}
        var pending = state.nextObjectStep(id);
        if (pending.isEmpty()) {
            host.explain(switch (id) {
                case "POWER" -> GameText.get("investigate.009");
                case "MEMO" -> GameText.get("investigate.010");
                case "PRESENT_PC" -> GameText.get("investigate.011")
                    + (state.roomUnlocked("past_1") ? TimeTravelGuide.goal(state) : state.deviceNext());
                case "WORKBENCH" -> state.roomUnlocked("past_1") ? TimeTravelGuide.goal(state) : state.deviceNext();
                case "PAST_PRECISION" -> GameText.get("investigate.012");
                case "PAST_BLUEPRINT" -> GameText.get("investigate.013");
                case "PAST_ARCHIVE" -> GameText.get("investigate.014") + TimeTravelGuide.goal(state);
                case "PAST_SPARE" -> GameText.get("investigate.015");
                case "FUTURE_CORE" -> GameText.get("investigate.016");
                default -> GameText.get("investigate.017");
            });
            return;
        }
        var step = pending.get();
        if (!state.available(step.id()) || step.automatic()) {
            if (state.roomUnlocked("past_1") && !state.firstTravelComplete()) host.explain(TimeTravelGuide.goal(state));
            else if (!step.mission().isBlank()) host.explain(state.missionNext(step.mission()));
            else host.explain(step.prompt().isBlank() ? GameText.get("investigate.018") : step.prompt());
            return;
        }
        if(host.runPuzzle(step.id()) != timeescape.puzzle.PuzzleRunner.Outcome.COMPLETED) host.refresh();
    }

}
