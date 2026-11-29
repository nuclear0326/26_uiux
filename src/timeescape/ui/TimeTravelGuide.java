package timeescape.ui;
import timeescape.system.GameText;
import timeescape.core.GameState;
import timeescape.model.Era;
final class TimeTravelGuide {
    private TimeTravelGuide(){}
    static String goal(GameState s){
        if(s.isEscaped())return GameText.get("goal.001");
        if(s.isCoreInstalled())return GameText.get("goal.002");
        if((s.done("PZ003")&&!s.done("PZ024")&&s.has("CORE"))||s.flag("core_inserted"))return GameText.get("goal.003");
        // The retired opening may already have unlocked the past before initial repair.
        // Room access alone must not imply that the first present mission was completed.
        if(!s.done("GATE001")) {
            if(s.era()!=Era.PRESENT)return GameText.get("goal.004");
            if(!s.powered())return GameText.get("goal.005");
            if(!s.done("PZ021"))return s.usbNext();
            if(!s.done("PZ010"))return s.deviceNext();
        }
        if(!s.done("PZ022")&&!s.done("ACT_READ_PAST_MEMO"))return s.era()==Era.PAST?GameText.get("goal.006"):GameText.get("goal.007");
        if(!s.done("PZ022"))return s.era()==Era.PRESENT?GameText.get("goal.008"):GameText.get("goal.009");
        if(!s.done("ACT_READ_ARCHIVE"))return GameText.get("goal.010");
        // Old clock completion does not supply the blueprint needed by diagnosis/extraction.
        // Already-earned legacy cores and completed diagnoses do not need replay instead.
        boolean needsBlueprint=!s.done("PZ023")||!s.diagnosticSatisfied()||!s.coreSeparationSatisfied();
        if(needsBlueprint&&!s.done("PZ032"))return GameText.get("goal.011");
        if(needsBlueprint&&!s.done("PZ027"))return GameText.get("goal.012");
        if(!s.done("PZ023"))return s.era()==Era.PRESENT?GameText.get("goal.013"):GameText.get("goal.014");
        if(!s.done("PZ008"))return GameText.get("goal.015");
        if(!s.diagnosticSatisfied()) {
            if(!s.has("USB"))return GameText.get("goal.016");
            return GameText.get("goal.017");
        }
        if(!s.done("PZ011"))return GameText.get("goal.018");
        if(!s.isWatchRepaired()){
            if(!s.hasSparePart())return GameText.get("goal.019");
            if(!s.done("PZ033"))return (s.era()==timeescape.model.Era.PAST?GameText.get("goal.bench.here"):GameText.get("goal.bench.return"));
            if(!s.done("PZ029"))return (s.era()==timeescape.model.Era.PAST?GameText.get("goal.tuning.here"):GameText.get("goal.tuning.return"));
            return GameText.get("goal.026");
        }
        if(!s.done("PZ024"))return GameText.get("goal.027");
        if(!s.coreSeparationSatisfied())return GameText.get("goal.028");
        if(!s.done("PZ025"))return GameText.get("goal.029");
        if(!s.done("PZ031")&&!s.done("PZ026"))return GameText.get("goal.030");
        return GameText.get("goal.031");
    }
}
