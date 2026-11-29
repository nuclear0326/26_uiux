package timeescape.ui;
import timeescape.system.GameText;
import timeescape.core.GameState;
import timeescape.core.TimeTravelController;
import timeescape.model.Era;

/** Existing device rules, independent of window creation for regression verification. */
final class DeviceActions {
    private final GameState state;
    private final boolean spareSelected;
    private final Runnable close,onChange,introTravel;
    private boolean closed;
    DeviceActions(GameState state,boolean selected,Runnable close,Runnable changed,Runnable intro){
        this.state=state;spareSelected=selected;this.close=close;onChange=changed;introTravel=intro;
    }
    GameState state(){return state;}
    boolean canTravelTo(String room){return !closed && new TimeTravelController(state).canTravelTo(room);}
    void travelTo(String room){
        if(!canTravelTo(room))return;
        new TimeTravelController(state).travelTo(room);
        closed=true;close.run();onChange.run();
    }
    boolean hasProgressAction(){
        return !state.isEscaped() && ((state.era()==Era.PAST && !state.isWatchRepaired()) || state.era()==Era.FUTURE);
    }
    void cancel(){closed=true;}
    void activate(){
        if(closed||!isActionEnabled())return;
        closed=true;
        if(state.introPresent()&&introTravel!=null){close.run();introTravel.run();return;}
        execute();close.run();onChange.run();
    }
    String describe() {
        if (state.roomUnlocked("past_1") && !state.firstTravelComplete()
                && (state.era()!=Era.FUTURE || !state.isCoreInstalled())) {
            return (state.roomUnlocked("future_1") ? GameText.get("device.001") : GameText.get("device.002"))
                + "\n\n" + TimeTravelGuide.goal(state);
        }
        if(state.prototypeFailed() && state.era()==Era.PAST && !state.isWatchRepaired()) return GameText.get("device.003")+TimeTravelGuide.goal(state);
        if (state.introPresent()) return GameText.get("device.004");
        if(state.prototypeFailed() && state.era()==Era.PRESENT) return state.canDepart()?GameText.get("device.005"):GameText.get("device.006");
        if (state.firstTravelComplete()) return GameText.get("device.007");
        if (state.era() == Era.PRESENT) {
            return GameText.get("device.008") + (state.usbComplete() ? GameText.get("device.009") : GameText.get("device.010"))
                + GameText.get("device.011") + (state.deviceComplete() ? GameText.get("device.009") : GameText.get("device.010"))
                + "\n\n" + (state.canDepart() ? GameText.get("device.012") : GameText.get("device.013"));
        }
        if (state.era() == Era.PAST && !state.isWatchRepaired()) {
            return GameText.get("device.014") + TimeTravelGuide.goal(state);
        }
        if (state.era() == Era.PAST) {
            return GameText.get("device.015");
        }
        if(!state.isCoreInstalled() && !state.available("ACT_INSTALL")) return TimeTravelGuide.goal(state);
        return state.isCoreInstalled()
            ? GameText.get("device.016")
            : state.hasCorePart()
                ? GameText.get("device.017")
                : GameText.get("device.018");
    }

    String actionName() {
        if (state.introPresent()) return GameText.get("device.019");
        if (state.firstTravelComplete()) return GameText.get("device.020");
        if (state.era() == Era.PRESENT) return GameText.get("device.021");
        if (state.era() == Era.PAST && !state.isWatchRepaired()) return GameText.get("device.022");
        if (state.era() == Era.PAST) return GameText.get("device.023");
        if (state.isCoreInstalled()) return GameText.get("device.024");
        return state.available("ACT_INSTALL") ? GameText.get("device.025") : GameText.get("device.026");
    }

    boolean isActionEnabled() {
        if (state.introPresent()) return state.canDepart();
        if (state.firstTravelComplete()) return false;
        if (state.era() == Era.PRESENT) return state.canDepart();
        if (state.era() == Era.PAST && !state.isWatchRepaired()) return state.available("ACT_REPAIR") && spareSelected;
        if (state.era() == Era.PAST) return state.canEnter("future_1");
        return state.available("ACT_INSTALL") || state.available("ACT_ESCAPE");
    }

    private void execute() {
        if (state.era() == Era.PRESENT) new TimeTravelController(state).travel();
        else if (state.era() == Era.PAST && !state.isWatchRepaired()) state.repairWatch();
        else if (state.era() == Era.PAST) new TimeTravelController(state).travel();
        else if (!state.isCoreInstalled()) state.installCorePart();
        else state.escape();
    }
}
