package timeescape.ui;
import timeescape.system.GameText;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import javax.swing.SwingUtilities;
import timeescape.core.GameSession;
import timeescape.core.GameState;
import timeescape.model.Era;
import timeescape.puzzle.PuzzleRunner;
import timeescape.system.AudioSettings;
import timeescape.system.GameAudio;
import timeescape.system.SaveSlots;

/** Coordinates user actions and lifecycle; the view never owns progress or saves. */
final class GameController implements InteractionHost, MainMenuPanel.MenuActions {
    private final GameView view;
    private final GameSession session;
    private final PuzzleRunner puzzles;
    private final SceneInteractionHandler sceneInteractions;
    private final ItemUseHandler itemUses;
    private final Supplier<CompletableFuture<Void>> saveSettings;
    private final Runnable shutdownAudio;
    private final java.util.function.Consumer<String> sound;
    private boolean closing,starting,loading,spareSelected;

    GameController(GameView view,GameSession session,Map<String,PuzzleRunner.Launcher> launchers){
        this(view,session,launchers,()->AudioSettings.get().save(),()->GameAudio.get().shutdown());
    }
    GameController(GameView view,GameSession session,Map<String,PuzzleRunner.Launcher> launchers,
                   Supplier<CompletableFuture<Void>> saveSettings,Runnable shutdownAudio){
        this(view,session,launchers,saveSettings,shutdownAudio,effect->GameAudio.get().play(effect));
    }
    GameController(GameView view,GameSession session,Map<String,PuzzleRunner.Launcher> launchers,
                   Supplier<CompletableFuture<Void>> saveSettings,Runnable shutdownAudio,java.util.function.Consumer<String> sound){
        this.sound=Objects.requireNonNull(sound);
        this.view=Objects.requireNonNull(view);this.session=Objects.requireNonNull(session);
        this.saveSettings=Objects.requireNonNull(saveSettings);this.shutdownAudio=Objects.requireNonNull(shutdownAudio);
        puzzles=new PuzzleRunner(launchers,session::state,()->!closing,this::onPuzzleCompleted);
        sceneInteractions=new SceneInteractionHandler(this);itemUses=new ItemUseHandler(this);
    }
    void initialize(){view.setContinueAvailable(session.anySave());updateSaveAvailability();SwingUtilities.invokeLater(()->{if(!closing)GameAudio.get().menu();});}
    void windowOpened(){if(!closing)view.prepareResources();}
    boolean isClosing(){return closing;}
    void sceneClicked(String id){sceneInteractions.interact(id);}
    void itemClicked(String id){itemUses.use(id);}
    java.util.function.BooleanSupplier prepareSpareInstall(){return itemUses.prepareSpareInstall();}
    CompletableFuture<List<SaveSlots.Summary>> summaries(){return session.summaries();}

    void requestClose(){
        if(closing)return;closing=true;view.setWindowEnabled(false);view.cancelTravel();
        session.saveAuto().thenCompose(v->saveSettings.get()).whenComplete((ignored,error)->{
            if(error!=null){closing=false;view.setWindowEnabled(true);view.showSaveFailure(session.autoSaveFile());return;}
            session.close();shutdownAudio.run();view.disposeWindow();
        });
    }
    CompletableFuture<Boolean> loadSlot(SaveSlots.Slot slot){
        if(closing||loading)return CompletableFuture.completedFuture(false);
        loading=true;
        return session.prepareLoad(slot).thenCompose(result->view.prepareGameView().thenCompose(ready->{
            if(closing||!ready)return CompletableFuture.completedFuture(false);
            return view.revealLoadedGame(()->{
                if(closing||!session.applyLoaded(result))return false;
                spareSelected=false;view.dismissDialogue();view.restoreScene(session.state());
                log(slot.title()+GameText.get("record.001"));refresh();view.showGame();audioEra(session.state().era());return true;
            }).thenApply(success->{if(success&&!closing&&result.recoveredFromBackup())view.showBackupRecovered();return success;});
        })).whenComplete((success,error)->loading=false);
    }
    CompletableFuture<Boolean> saveManualSlot(SaveSlots.Slot slot){
        if(closing)return CompletableFuture.completedFuture(false);
        return session.saveManual(slot).thenApply(ok->{if(!closing&&ok)view.setContinueAvailable(session.anySave());return ok;});
    }
    @Override public void save(){
        if(closing||!session.started())return;
        session.saveAuto().whenComplete((ignored,error)->{
            if(closing)return;if(error!=null)view.showSaveFailure(session.autoSaveFile());
            else view.setContinueAvailable(session.anySave());
        });
    }
    private void updateSaveAvailability(){session.refreshAvailability().thenRun(()->{if(!closing)view.setContinueAvailable(session.anySave());});}
    void resetGame(){
        if(closing)return;session.startNew();view.restoreScene(session.state());spareSelected=false;view.closeNotebook();
        log(session.state().introGoal());session.state().markDialogueShown("intro.start");refresh();play("ui_click");view.showOpeningTutorial();
    }
    void showMainMenu(){view.closeNotebook();view.setContinueAvailable(session.anySave());updateSaveAvailability();view.showMainMenu();GameAudio.get().menu();}
    @Override public boolean confirmNewGame(){
        if(closing||starting)return false;if(!session.autoExists())return true;
        view.setInputBlocked(true);view.showSlots("newgame");return false;
    }
    @Override public void startGame(){
        if(closing||starting)return;starting=true;
        view.prepareGameView().whenComplete((ready,error)->{
            starting=false;if(closing)return;if(error!=null){view.showPreparationFailure();return;}if(!ready)return;
            session.startNew();view.restoreScene(session.state());spareSelected=false;view.setContinueAvailable(true);
            log(session.state().introGoal());session.state().markDialogueShown("intro.start");refresh();view.showGame();audioEra(session.state().era());view.showOpeningTutorial();
        });
    }
    @Override public void continueGame(){if(closing||starting)return;save();view.setInputBlocked(true);view.showSlots("load");}
    @Override public void showSettings(){if(closing||starting)return;view.setInputBlocked(true);view.showSlots("settings");}
    @Override public void exitGame(){if(view.confirmExit())requestClose();}

    @Override public GameState state(){return session.state();}
    @Override public boolean blocked(){return closing||loading||!view.hasGameView()||view.isTravelling();}
    @Override public boolean isCurrent(GameState expected){return !closing&&session.isCurrent(expected);}
    @Override public boolean spareSelected(){return spareSelected;}
    @Override public void selectSpare(boolean selected){spareSelected=selected;}
    @Override public void log(String text){view.showMessage(text);}
    @Override public void explain(String text){view.showExplanation(text);}
    @Override public void refresh(){view.refresh(session.state(),spareSelected);save();}
    @Override public void refreshWithStory(String scene){
        boolean show=scene!=null&&session.state().markDialogueShown(scene);
        refresh();
        if(show){if(scene.equals("intro.failure"))view.showFailureDialogue();else view.showStoryDialogue(scene);}
    }
    @Override public void play(String effect){sound.accept(effect);}
    @Override public void completeTravel(String story){
        GameState travelling=session.state();
        boolean show=story!=null&&travelling.markDialogueShown(story);
        view.showTimeTravel(()->{view.restoreScene(travelling);refresh();},
            ()->{if(!closing&&session.isCurrent(travelling))audioEra(travelling.era());},
            ()->{if(!closing&&session.isCurrent(travelling)&&show)view.showStoryDialogue(story);});
    }
    @Override public void audioEra(Era era){GameAudio.get().era(era);}
    @Override public void openMemo(){view.openMemo();}
    @Override public void openResearchMemo(){view.openResearchMemo();}
    @Override public void closeNotebook(){view.closeNotebook();}
    @Override public void startFailure(Runnable completed){view.startFailure(completed);}
    @Override public void showFailureDialogue(){view.showFailureDialogue();}
    @Override public void showEnding(){view.showEnding();}
    @Override public void finishEnding(){
        boolean story=session.state().markDialogueShown("ending.completed");
        refresh();if(story)view.showEndingStory();else view.showEnding();
    }
    @Override public void openDevice(GameState state,boolean selected,Runnable changed,Runnable intro){view.openDevice(state,selected,changed,intro);}
    @Override public PuzzleRunner.Outcome runPuzzle(String id){return puzzles.run(id);}

    /** Exactly one progress notification and autosave path for every solved puzzle kind. */
    private void onPuzzleCompleted(timeescape.core.ProgressCatalog.Step step) {
        if(step.id().equals("PZ026")){
            // Preserve historical IDs and flags in saves, committing the final chain once.
            session.state().installCorePart();
            session.state().escape();
            log(GameText.get("record.002"));
            finishEnding();return;
        }
            log(switch (step.id()) {
                case "PZ001" -> session.state().prototypeFailed()?GameText.get("record.003"):GameText.get("record.004");
                case "PZ004" -> GameText.get("record.005");
                case "PZ006" -> GameText.get("record.006");
                case "PZ007" -> GameText.get("record.007");
                case "PZ021" -> GameText.get("record.008");
                case "PZ002" -> GameText.get("record.009");
                case "PZ033" -> GameText.get("record.010");
                case "PZ029" -> GameText.get("record.011");
                case "PZ003" -> GameText.get("record.012");
                case "PZ027" -> GameText.get("record.013");
                case "PZ032" -> GameText.get("record.014");
                case "PZ022" -> GameText.get("record.015");
                case "PZ023" -> GameText.get("record.016");
                case "PZ008" -> GameText.get("record.017");
                case "PZ028" -> GameText.get("record.018");
                case "PZ010" -> GameText.get("record.019");
                case "PZ011" -> GameText.get("record.020");
                case "PZ024" -> GameText.get("record.021");
                case "PZ030" -> GameText.get("record.022");
                case "PZ031" -> GameText.get("record.023");
                case "PZ025" -> GameText.get("record.024");
                default -> step.mission().isBlank() ? step.name() + GameText.get("record.025") : session.state().missionNext(step.mission());
            });
            if (step.id().equals("PZ002")) play("item_pickup");
            if (step.id().equals("PZ003") || step.id().equals("PZ030")) play("core_pickup");
        refreshWithStory(timeescape.core.StoryProgress.COMPLETIONS.get(step.id()));
    }
}
