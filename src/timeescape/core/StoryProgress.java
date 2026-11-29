package timeescape.core;

import java.util.*;

/** Presentation-only flags in the existing save format; never unlocks gameplay. */
public final class StoryProgress {
    public static final String VERSION="story_tracking_142";
    public static final Map<String,String> COMPLETIONS=Map.ofEntries(
        Map.entry("INTRO_START","intro.start"),Map.entry("ACT_START_FAILURE","intro.failure"),
        Map.entry("PZ021","repair.analysis"),Map.entry("PZ010","repair.module"),
        Map.entry("ACT_READ_ARCHIVE","research.core.clue"),Map.entry("PZ027","research.core.blueprint"),
        Map.entry("PZ023","research.clock.record"),Map.entry("PZ028","repair.diagnostic"),Map.entry("PZ011","repair.coordinates"),
        Map.entry("ACT_REPAIR","repair.stabilized"),Map.entry("PZ031","ending.synchronize"),
        Map.entry("ACT_ESCAPE","ending.completed"));
    public static final Set<String> SCENES;
    static {Set<String> all=new HashSet<>(COMPLETIONS.values());all.add("travel.past.first");all.add("travel.future.first");SCENES=Set.copyOf(all);}
    public static String flagFor(String scene){if(!SCENES.contains(scene))throw new IllegalArgumentException("Unknown story scene: "+scene);return "story_seen_"+scene.replace('.','_');}
    public static Set<String> flags(){Set<String> all=new HashSet<>();all.add(VERSION);for(String id:SCENES)all.add(flagFor(id));return all;}
    static void migrateLegacy(GameState state){
        if(state.flag(VERSION))return;
        // Older saves did not track visits. Suppress retrospective arrival dialogue for
        // already-open eras rather than guessing whether the player visited and returned.
        COMPLETIONS.forEach((step,scene)->{if(state.done(step))state.markDialogueShown(scene);});
        if(state.roomUnlocked("past_1"))state.markDialogueShown("travel.past.first");
        if(state.roomUnlocked("future_1"))state.markDialogueShown("travel.future.first");
        state.enableStoryTracking();
    }
    private StoryProgress(){}
}
