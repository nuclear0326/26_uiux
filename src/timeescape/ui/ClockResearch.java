package timeescape.ui;
import timeescape.system.GameText;

/** Shared evidence copy for puzzle, inventory and completed research. */
final class ClockResearch {
 static final String JOURNAL=GameText.get("research.001");
 static final String ARCHIVE=GameText.get("research.ARCHIVE", JOURNAL);
 static final String RECORD=GameText.get("research.004");
 private ClockResearch(){}
}
