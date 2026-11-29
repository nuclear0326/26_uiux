package timeescape.ui;
import timeescape.system.GameText;
import java.util.Objects;
import timeescape.core.GameState;
import timeescape.model.Era;

/** Inventory actions. Delayed callbacks only affect the session that opened them. */
final class ItemUseHandler {
    private final InteractionHost host;
    ItemUseHandler(InteractionHost host){this.host=Objects.requireNonNull(host);}
    /** A drag carries no item ownership. Revalidate the exact originating session on drop. */
    java.util.function.BooleanSupplier prepareSpareInstall(){
        GameState state=host.state();
        if(host.blocked()||!state.has("DEVICE")||!state.available("ACT_REPAIR"))return null;
        DeviceActions actions=new DeviceActions(state,true,()->{},this::spareInstalled,null);
        if(!actions.isActionEnabled())return null;
        return new java.util.function.BooleanSupplier(){
            private boolean used;
            public boolean getAsBoolean(){
                if(used)return false;used=true;
                if(host.blocked()||!host.isCurrent(state)||!state.has("DEVICE")||!state.available("ACT_REPAIR")||!actions.isActionEnabled())return false;
                actions.activate();return state.isWatchRepaired();
            }
        };
    }
    private void spareInstalled(){
        host.selectSpare(false);host.play("item_use");
        host.log(GameText.get("item_use.001"));
        host.refreshWithStory("repair.stabilized");
    }
    void use(String id) {
        if(host.blocked())return;
        GameState state=host.state();
        switch (id) {
            case "CIPHER_TABLE" -> { if(state.has(id))host.openMemo(); }
            case "ARCHIVE_LOG" -> {
                if(!state.has(id))return;
                boolean firstRead=state.available("ACT_READ_ARCHIVE");
                if(firstRead)state.complete("ACT_READ_ARCHIVE");
                if(firstRead){host.log(GameText.get("item_use.002"));host.refreshWithStory("research.core.clue");}
                else host.explain(GameText.get("item_use.archive", ClockResearch.ARCHIVE));
            }
            case "CORE_BLUEPRINT_PIECES" -> {
                if(!state.has(id))return;
                if(state.available("PZ027")){host.closeNotebook();host.runPuzzle("PZ027");}
                else host.explain(GameText.get("item_use.004"));
            }
            case "CORE_BLUEPRINT" -> {if(state.has(id))host.explain(GameText.get("item_use.005"));}
            case "CLOCK_RECORD" -> host.explain(GameText.get("item_use.clock", ClockResearch.RECORD, TimeTravelGuide.goal(state)));
            case "STABILIZER" -> {
                if(!state.has(id))return;
                if(state.available("PZ030")){host.closeNotebook();host.runPuzzle("PZ030");}
                else host.explain(GameText.get("item_use.stabilizer", TimeTravelGuide.goal(state)));
            }
            case "CORE_ASSEMBLY" -> host.explain(GameText.get("item_use.008"));
            case "SPARE" -> {
                if(!state.has(id))return;
                if(state.available("PZ029")){host.closeNotebook();host.runPuzzle("PZ029");}
                else host.explain(TimeTravelGuide.goal(state));
            }
            case "TUNED_SPARE" -> {
                if(!state.has(id))return;
                host.selectSpare(!host.spareSelected());
                host.play("file_select");
                host.log(host.spareSelected() ? GameText.get("item_use.009") : GameText.get("item_use.010"));
                host.refresh();
            }
            case "CORE" -> { host.play("file_select"); host.explain(state.done("PZ030")?GameText.get("item_use.011"):state.done("PZ024")?GameText.get("item_use.012"):GameText.get("item_use.013")); }
            case "FAULT_REPORT" -> host.explain(GameText.get("item_use.report", state.roomUnlocked("past_1") ? TimeTravelGuide.goal(state) : state.deviceNext()));
            case "CALIBRATION_RECORD" -> {if(state.has(id))host.explain(GameText.get("item_use.calibration", TimeTravelGuide.goal(state)));}
            case "USB" -> {
                if(state.available("PZ028")){host.closeNotebook();host.runPuzzle("PZ028");return;}
                if(state.done("PZ028")){host.explain(GameText.get("item_use.016"));return;}
                if(state.available("PZ021")){host.closeNotebook();host.runPuzzle("PZ021");}
                else host.explain(state.done("PZ021")?GameText.get("item_use.017"):state.usbComplete()?GameText.get("item_use.018"):GameText.get("item_use.019"));
            }
            case "DEVICE" -> {
                if (!state.has("DEVICE")) { host.explain(GameText.get("item_use.020")); return; }
                if (state.introPresent() || state.firstTravelComplete()) {
                    Era before = state.era();
                    host.openDevice(state, host.spareSelected(), () -> {
                        if(!host.isCurrent(state))return;
                        if (before != state.era()) {
                            host.closeNotebook();
                            host.audioEra(state.era());
                            host.log(GameText.get("item_use.021"));
                        }
                        host.refresh();
                    }, () -> {
                        if(!host.isCurrent(state))return;
                        GameState departing=state;
                        host.startFailure(()->{
                            if(!host.isCurrent(departing))return;
                            state.usePrototype();
                            host.selectSpare(false);
                            host.audioEra(state.era());
                            host.log(state.introGoal());
                            host.refreshWithStory("intro.failure");
                        });
                    });
                    return;
                }
                host.play("ui_open");
                Era beforeEra = state.era();
                boolean repairedBefore = state.isWatchRepaired();
                boolean installedBefore = state.isCoreInstalled();
                boolean escapedBefore = state.isEscaped();
                host.openDevice(state, host.spareSelected(), () -> {
                        if(!host.isCurrent(state))return;
                    if(repairedBefore||!state.isWatchRepaired())host.selectSpare(false);
                    if (!escapedBefore && state.isEscaped()) {
                        host.play("ending");
                        host.log(GameText.get("item_use.022"));
                        // Commit UI and autosave before the modal ending message.
                        host.finishEnding();
                        return;
                    } else if (!installedBefore && state.isCoreInstalled()) {
                        host.play("item_use");
                        host.log(GameText.get("item_use.023"));
                    } else if (beforeEra != state.era()) {
                        host.closeNotebook();
                        host.log(state.era().title()+GameText.get("item_use.024")+TimeTravelGuide.goal(state));
                        host.completeTravel(state.era()==Era.PAST?"travel.past.first":state.era()==Era.FUTURE?"travel.future.first":null);
                        return;
                    } else if (!repairedBefore && state.isWatchRepaired()) {
                        spareInstalled();return;
                    }
                    String story=beforeEra!=state.era()?(state.era()==Era.PAST?"travel.past.first":state.era()==Era.FUTURE?"travel.future.first":null)
                        :!repairedBefore&&state.isWatchRepaired()?"repair.stabilized":null;
                    host.refreshWithStory(story);
                }, null);
            }
            default -> { }
        }
    }}
