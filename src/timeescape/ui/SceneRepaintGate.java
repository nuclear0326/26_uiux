package timeescape.ui;

/** EDT-only gate: update every effect, but submit at most one repaint before painting. */
final class SceneRepaintGate {
    private final Runnable repaint;
    private boolean pending;

    SceneRepaintGate(Runnable repaint) {
        this.repaint = java.util.Objects.requireNonNull(repaint);
    }

    void request() {
        if (pending) return;
        pending = true;
        try {
            repaint.run();
        } catch (RuntimeException | Error failure) {
            pending = false;
            throw failure;
        }
    }

    /** A paint consumes the latest state. Also reset when detached or hidden. */
    void frameStarted() {
        pending = false;
    }
}
