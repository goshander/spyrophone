package local.kids;

final class SettingsHold {
    static final int DURATION = 3000;
    static final int SCREEN = -1;
    private int source;
    private long started;

    void start(int input, long now) {
        source = input;
        started = now;
    }

    boolean active() { return source != 0; }
    boolean matches(int input) { return active() && source == input; }
    void cancel() { source = 0; }

    int remaining(long now) {
        if (!active()) return DURATION;
        return (int) Math.max(0, DURATION - Math.max(0, now - started));
    }

    boolean take(long now) {
        if (remaining(now) > 0) return false;
        cancel();
        return true;
    }
}
