package timeescape.scene;

import timeescape.core.GameState;
import timeescape.model.Era;

/** Derived from existing progress; no new save fields or interaction rules. */
public enum InteractionHint {
    NONE, LATER, READY;

    /** Past progression is sequential: future tasks must not look active before their prerequisites. */
    public boolean retainsLight(Era era) {
        return this == READY || (this == LATER && era != Era.PAST);
    }

    public static InteractionHint of(GameState state, String object) {
        if (state.introPresent()) {
            if (object.equals("CASE")) return state.has("DEVICE") ? NONE : READY;
            if (object.equals("POWER")) return NONE;
            return NONE;
        }
        if (state.era()==Era.PAST && object.equals("PAST_MEMO")) return state.done("PZ022")||state.done("ACT_READ_PAST_MEMO")?NONE:state.available("ACT_READ_PAST_MEMO")?READY:LATER;
        if(object.equals("PAST_PRECISION") && state.isWatchRepaired())return NONE;
        boolean powered = state.era()!=Era.PRESENT || state.powered() || object.equals("POWER");
        var item=state.catalog().items().get(object);
        if(item!=null && item.room().equals(state.roomId())) {
            if(state.has(object) || (!item.blockedBy().isBlank() && state.done(item.blockedBy()))) return NONE;
            return powered && state.canCollect(object) ? READY : LATER;
        }
        var next=state.nextObjectStep(object);
        if(next.isEmpty()) return NONE;
        var step=next.get();
        return powered && !step.automatic() && state.available(step.id()) ? READY : LATER;
    }
}
