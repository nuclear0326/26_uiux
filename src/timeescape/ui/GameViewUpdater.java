package timeescape.ui;

import java.util.Objects;
import timeescape.core.GameState;

/** Refreshes existing views on the EDT. Does not own progress or request saves.
 * The current state is passed on each call so loading a save cannot leave stale references.
 */
final class GameViewUpdater {
    private final GameScenePanel scene;
    private final MissionPanel missions;
    private final GameHud hud;
    private final InventoryPanel inventory;

    GameViewUpdater(GameScenePanel scene, MissionPanel missions, GameHud hud,
                    InventoryPanel inventory) {
        this.scene=Objects.requireNonNull(scene);
        this.missions=Objects.requireNonNull(missions);
        this.hud=Objects.requireNonNull(hud);
        this.inventory=Objects.requireNonNull(inventory);
    }

    void refresh(GameState state, boolean spareSelected) {
        Objects.requireNonNull(state);
        hud.cancelItemDrag();
        scene.setEra(state.era());
        scene.setProgressHints(state);
        scene.setPowered(state.powered());
        missions.refresh(state);
        hud.setLocation(state.era().title(), state.locationTitle().replaceFirst("^.*? · ", ""));
        inventory.refresh(state, spareSelected);
    }

}
