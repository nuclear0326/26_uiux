package timeescape.ui;

import java.awt.Frame;
import java.util.Map;
import timeescape.puzzle.PuzzleResult;
import timeescape.puzzle.PuzzleRunner.Launcher;

/** Register UI implementations here; GameFrame does not branch on puzzle kinds. */
final class PuzzleDialogs {
    private PuzzleDialogs() { }
    static Map<String, Launcher> launchers(Frame owner) {
        return Map.ofEntries(
            Map.entry("time_link", step -> RepairPuzzleDialog.play(owner,step.name(),TimeLinkPanel::new)),
            Map.entry("core_separation", step -> RepairPuzzleDialog.play(owner,step.name(),CoreSeparationPanel::new)),
            Map.entry("device_diagnostic", step -> RepairPuzzleDialog.play(owner,step.name(),DeviceDiagnosticPanel::new)),
            Map.entry("precision_repair", step -> RepairPuzzleDialog.play(owner,step.name(),PrecisionBenchPanel::repair)),
            Map.entry("spare_tuning", step -> RepairPuzzleDialog.play(owner,step.name(),PrecisionBenchPanel::tuning)),
            Map.entry("core_blueprint", step -> RepairPuzzleDialog.play(owner,step.name(),SchematicPuzzlePanel::core)),
            Map.entry("archive_lock", step -> RepairPuzzleDialog.play(owner,step.name(),ArchiveLockPanel::new)),
            Map.entry("log_analysis", step -> RepairPuzzleDialog.play(owner, "사고 로그 분석", AccidentLogPanel::new)),
            Map.entry("present", step -> PresentPuzzleDialog.play(owner, step.id())),
            Map.entry("gears", step -> RepairPuzzleDialog.play(owner, "과거 | 시계태엽 고치기", GearsPuzzlePanel::new)),
            Map.entry("wires", step -> RepairPuzzleDialog.play(owner, "현재 | 배전함 배선 복구", WiresPuzzlePanel::new)),
            Map.entry("temporary_power", step -> PresentPuzzleDialog.play(owner, "PZ004", "미래 / 시간 출력 확보")),
            Map.entry("rush_hour", step -> ComputerPuzzleDialog.play(owner)),
            Map.entry("confirm", step -> UsbCopyDialog.play(owner)),
            Map.entry("bookshelf", step -> RepairPuzzleDialog.play(owner,"책장 속 연구 기록",BookshelfPuzzlePanel::new)),
            Map.entry("clock_focus", step -> RepairPuzzleDialog.play(owner,"시계 기록 복원",ClockFocusPanel::new)),
            Map.entry("future_ladder", step -> RepairPuzzleDialog.play(owner,step.name(),(solved,close)->new FuturePuzzlePanel(step.id(),solved,close))),
            Map.entry("future_assembly", step -> RepairPuzzleDialog.play(owner,step.name(),(solved,close)->new FuturePuzzlePanel(step.id(),solved,close))),
            Map.entry("future_socket", step -> ((GameFrame)owner).playEndingPuzzle()),
            Map.entry("action", step -> PuzzleResult.SOLVED)
        );
    }
}
