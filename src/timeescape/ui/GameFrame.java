package timeescape.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import timeescape.core.GameSession;
import timeescape.core.GameState;
import timeescape.system.DialogueCatalog;

/** Window composition, visual operations and screen navigation only. */
public final class GameFrame extends JFrame implements GameView {
    private static final String MENU="menu",GAME="game";
    private final CardLayout cardLayout=new CardLayout();
    private final JPanel cards=new JPanel(cardLayout),gameRoot=new JPanel(new BorderLayout());
    private final GamePreparation preparation=new GamePreparation();
    private final GameController controller;
    private final MainMenuPanel mainMenu;
    private GameMenuOverlay continueSlots;
    private GameScenePanel scene;
    private GameHud hud;
    private GameViewUpdater viewUpdater;
    private EndingEchoScreen endingScreen;
    private ContinueFadePanel continueFade;
    private CommonTravelPanel commonTravel;
    private Runnable commonTravelCleanup;
    private final GameInputPolicy inputPolicy;

    public GameFrame(){
        super("TIME_ESCAPE");setCursor(GameCursors.normal());setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1020,650));setSize(1500,880);setLocationRelativeTo(null);
        inputPolicy=GameInputPolicy.install(this,event->{
            if(scene==null)return;
            scene.handleShiftKey(event,javax.swing.SwingUtilities.getWindowAncestor(event.getComponent())==this
                &&scene.isShowing()&&(endingScreen==null||!endingScreen.active()));
        });
        controller=new GameController(this,new GameSession(),PuzzleDialogs.launchers(this));
        mainMenu=new MainMenuPanel(controller);cards.add(mainMenu,MENU);cards.add(gameRoot,GAME);
        setContentPane(cards);cardLayout.show(cards,MENU);controller.initialize();
        addWindowListener(new WindowAdapter(){
            @Override public void windowOpened(WindowEvent e){controller.windowOpened();}
            @Override public void windowClosing(WindowEvent e){dispose();}
            @Override public void windowDeactivated(WindowEvent e){if(hud!=null)hud.cancelItemDrag();}
        });
    }
    @Override public void dispose(){if(controller==null)super.dispose();else controller.requestClose();}
    @Override public void disposeWindow(){inputPolicy.close();super.dispose();}
    @Override public void setWindowEnabled(boolean enabled){if(!enabled&&hud!=null)hud.cancelItemDrag();setEnabled(enabled);}
    @Override public void prepareResources(){mainMenu.prepareEffects();preparation.prepare();}
    @Override public CompletableFuture<Boolean> prepareGameView(){
        return preparation.readyOnEdt().thenApply(weather->{
            if(controller.isClosing())return false;if(hud==null)initUI(weather);return true;
        });
    }
    private void initUI(LabWindowWeather weather){
        scene=new GameScenePanel(controller::sceneClicked,weather);
        InventoryPanel inventory=new InventoryPanel(controller::itemClicked);
        MissionPanel missions=new MissionPanel();inventory.setReadListener(controller::save);
        hud=new GameHud(scene,missions,inventory,()->hud.openHelp(),controller::resetGame,controller::showMainMenu);
        hud.setItemInstaller(controller::prepareSpareInstall);
        viewUpdater=new GameViewUpdater(scene,missions,hud,inventory);
        hud.setTransitionSettings(mainMenu::isTransitionAnimationEnabled,mainMenu::setTransitionAnimation);
        hud.setAsyncSaveSlots(controller::summaries,controller::saveManualSlot,controller::loadSlot);
        gameRoot.add(hud,BorderLayout.CENTER);gameRoot.revalidate();
    }
    private GameMenuOverlay ensureContinueSlots(){
        if(continueSlots==null){
            continueSlots=new GameMenuOverlay(mainMenu,this::closeContinueSlots,()->{},()->{});
            continueSlots.setAsyncSaveSlots(controller::summaries,slot->CompletableFuture.completedFuture(false),controller::loadSlot);
            continueSlots.setNewGameAction(mainMenu::startConfirmedNewGame);
            continueSlots.setTransitionSettings(mainMenu::isTransitionAnimationEnabled,mainMenu::setTransitionAnimation);
            setGlassPane(continueSlots);
        }return continueSlots;
    }
    private void closeContinueSlots(){
        if(continueSlots==null||continueSlots.isBusy())return;continueSlots.release();setInputBlocked(false);
        if(mainMenu.isShowing())mainMenu.requestFocusInWindow();else if(scene!=null)scene.requestFocusInWindow();
    }
    @Override public void showSlots(String page){ensureContinueSlots().open(page);}
    @Override public void showMainMenu(){cardLayout.show(cards,MENU);}
    @Override public void showGame(){cardLayout.show(cards,GAME);}
    @Override public CompletableFuture<Boolean> revealLoadedGame(java.util.function.BooleanSupplier restore){
        // Only main-menu Continue uses this effect; in-game Load keeps its existing behavior.
        if(!mainMenu.isShowing())return GameView.super.revealLoadedGame(restore);
        if(continueFade!=null)return CompletableFuture.completedFuture(false);
        var root=getRootPane();var previous=getGlassPane();boolean visible=previous.isVisible();
        var snapshot=new java.awt.image.BufferedImage(Math.max(1,root.getWidth()),Math.max(1,root.getHeight()),java.awt.image.BufferedImage.TYPE_INT_RGB);
        var graphics=snapshot.createGraphics();root.printAll(graphics);graphics.dispose();
        CompletableFuture<Boolean> result=new CompletableFuture<>();
        var focus=java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager();
        java.awt.KeyEventDispatcher keys=e->focus.getFocusedWindow()==this;
        continueFade=new ContinueFadePanel(snapshot,()->{
            boolean success=restore.getAsBoolean();
            if(success){if(continueSlots!=null)continueSlots.release();setInputBlocked(true);}
            return success;
        },(success,error)->{
            continueFade=null;focus.removeKeyEventDispatcher(keys);
            setGlassPane(previous);previous.setVisible(!success&&visible);
            setInputBlocked(!success&&visible);
            if(success&&scene!=null)scene.requestFocusInWindow();else previous.requestFocusInWindow();
            if(error!=null)result.completeExceptionally(error);else result.complete(success);
        });
        setInputBlocked(true);setGlassPane(continueFade);continueFade.setVisible(true);
        focus.addKeyEventDispatcher(keys);continueFade.start();return result;
    }
    @Override public void setContinueAvailable(boolean available){mainMenu.setContinueAvailable(available);}
    @Override public void setInputBlocked(boolean blocked){if(scene!=null)scene.setInputBlocked(blocked);}
    @Override public boolean hasGameView(){return hud!=null;}
    @Override public boolean isTravelling(){return commonTravel!=null||continueFade!=null||(endingScreen!=null&&endingScreen.active())||(hud!=null&&hud.isTravelling());}
    @Override public void restoreScene(GameState state){scene.setEra(state.era());scene.restorePowered(state.powered());}
    @Override public void refresh(GameState state,boolean selected){viewUpdater.refresh(state,selected);}
    @Override public void showMessage(String text){if(hud!=null)hud.showMessage(text);}
    @Override public void showExplanation(String text){if(hud!=null)hud.showExplanation(text);}
    @Override public void closeNotebook(){hud.closeNotebook();}
    @Override public void dismissDialogue(){hud.dismissDialogue();}
    @Override public void cancelTravel(){if(commonTravel!=null){commonTravel.cancel();commonTravelCleanup.run();}if(continueFade!=null)continueFade.cancel();if(hud!=null)hud.cancelFirstTravel();if(endingScreen!=null){endingScreen.cancel();if(scene!=null)scene.setInputBlocked(false);}}
    @Override public void showTimeTravel(Runnable restore,Runnable arrival,Runnable finished){
        hud.closeNotebook();hud.dismissDialogue();scene.setInputBlocked(true);
        var before=captureTravelView();int header=javax.swing.SwingUtilities.convertPoint(scene,0,0,gameRoot).y;
        restore.run();gameRoot.validate();var after=captureTravelView();
        // State/save commit is independent of successful sound playback or finishing the effect.
        var previous=getGlassPane();boolean previousVisible=previous.isVisible(),resizable=isResizable();
        var focus=java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager();
        java.awt.KeyEventDispatcher keys=e->focus.getFocusedWindow()==this;
        boolean[] cleaned={false};commonTravelCleanup=()->{
            if(cleaned[0])return;cleaned[0]=true;commonTravel=null;commonTravelCleanup=null;
            focus.removeKeyEventDispatcher(keys);setGlassPane(previous);previous.setVisible(previousVisible);setResizable(resizable);scene.setInputBlocked(false);scene.requestFocusInWindow();
        };
        commonTravel=new CommonTravelPanel(before,after,header,new CommonTravelPanel.Sound(){
            public void start(){timeescape.system.GameAudio.get().startCommonTravel();}
            public double seconds(){return timeescape.system.GameAudio.get().commonTravelSeconds();}
            public void stop(){timeescape.system.GameAudio.get().stopCommonTravel();}
        },arrival,()->{commonTravelCleanup.run();finished.run();});
        setResizable(false);setGlassPane(commonTravel);commonTravel.setVisible(true);focus.addKeyEventDispatcher(keys);commonTravel.start();
    }
    private java.awt.image.BufferedImage captureTravelView(){
        var image=new java.awt.image.BufferedImage(Math.max(1,gameRoot.getWidth()),Math.max(1,gameRoot.getHeight()),java.awt.image.BufferedImage.TYPE_INT_RGB);
        var g=image.createGraphics();try{gameRoot.printAll(g);}finally{g.dispose();}return image;
    }
    @Override public void openMemo(){hud.openCipherMemo();}
    @Override public void openResearchMemo(){hud.openResearchMemo();}
    @Override public void startFailure(Runnable completed){hud.startFirstTravel(completed);}
    @Override public void showOpeningTutorial(){hud.showOpeningTutorial(DialogueCatalog.standard().scene("intro.start"));}
    @Override public void showFailureDialogue(){hud.showDialogue(DialogueCatalog.standard().scene("intro.failure"));}
    @Override public void showStoryDialogue(String sceneId){hud.showDialogue(DialogueCatalog.standard().scene(sceneId));}
    @Override public void openDevice(GameState state,boolean selected,Runnable changed,Runnable intro){
        if(intro==null)new DeviceDialog(this,state,selected,changed).setVisible(true);
        else new DeviceDialog(this,state,selected,changed,intro).setVisible(true);
    }
    timeescape.puzzle.PuzzleResult playEndingPuzzle(){
        if(endingScreen!=null&&endingScreen.active())return timeescape.puzzle.PuzzleResult.CANCELLED;
        hud.closeNotebook();hud.dismissDialogue();scene.setInputBlocked(true);
        endingScreen=new EndingEchoScreen(this);
        try{return endingScreen.play();}finally{if(!endingScreen.active())scene.setInputBlocked(false);}
    }
    @Override public void showEndingStory(){showEndingSequence(DialogueCatalog.standard().scene("ending.completed"));}
    @Override public void showEnding(){showEndingSequence(java.util.List.of());}
    private void showEndingSequence(java.util.List<String> pages){
        Runnable cleanup=()->{if(scene!=null)scene.setInputBlocked(false);};
        if(endingScreen!=null&&endingScreen.active())endingScreen.finishSequence(pages,controller::showMainMenu,cleanup);
        else{
            scene.setInputBlocked(true);endingScreen=new EndingEchoScreen(this);
            endingScreen.showSequence(DevicePanel.capture(gameRoot),pages,controller::showMainMenu,cleanup);
        }
    }
    @Override public void showSaveFailure(Path path){SaveFailureDialog.show(this,path);}
    @Override public void showPreparationFailure(){PreparationFailureDialog.show(this,PreparationFailurePanel.Kind.RESOURCES);}
    @Override public void showBackupRecovered(){BackupRecoveryDialog.show(this);}
    @Override public boolean confirmExit(){return ExitConfirmDialog.confirm(this);}
}
