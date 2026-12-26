package local.kids;

final class GemFlight {
    static final int COUNT = 5;
    static final float CELEBRATION = 2.2f;
    private static final int[][] COURSES = {
        {150, 103, 148, 201, 140},
        {107, 157, 211, 154, 104},
        {206, 155, 101, 127, 191},
        {142, 205, 154, 98, 137},
        {116, 187, 126, 212, 148},
        {180, 99, 178, 126, 211},
        {151, 223, 162, 97, 185}
    };

    final float[] x = new float[COUNT];
    final float[] y = new float[COUNT];
    final boolean[] taken = new boolean[COUNT];
    final int[] collection = new int[COUNT];
    int wave;
    int collected;
    float reward;
    float heroX = 71;
    float heroY = 151;
    float aimX = heroX;
    float aimY = heroY;
    private float idle = 3;
    private int guided = -1;

    GemFlight(int level, String saved) {
        wave = Math.max(0, level);
        if (saved != null && saved.length() <= COUNT) {
            for (int i = 0; i < saved.length(); i++) {
                int index = saved.charAt(i) - '0';
                if (index < 0 || index >= COUNT || taken[index]) {
                    collected = 0;
                    break;
                }
                taken[index] = true;
                collection[collected++] = index;
            }
        }
        if (collected == COUNT) nextWave();
        else arrange();
    }

    String save() {
        StringBuilder saved = new StringBuilder(COUNT);
        for (int i = 0; i < collected; i++) saved.append(collection[i]);
        return saved.toString();
    }

    int nextLevel() {
        return wave == Integer.MAX_VALUE ? 0 : wave + 1;
    }

    private void nextWave() {
        wave = nextLevel();
        collected = 0;
        reward = 0;
        idle = 3;
        arrange();
    }

    private void arrange() {
        for (int i = 0; i < COUNT; i++) taken[i] = false;
        for (int i = 0; i < collected; i++) taken[collection[i]] = true;
        float next = 148;
        for (int i = 0; i < COUNT; i++) {
            x[i] = next;
            y[i] = COURSES[wave % COURSES.length][i];
            if (!taken[i]) next += 74;
        }
    }

    void aim(float px, float py) {
        guided = -1;
        aimX = Math.max(44, Math.min(196, px));
        aimY = Math.max(101, Math.min(218, py));
        idle = 0;
    }

    void touch(float px, float py) {
        // guide a slightly imprecise tap to the moving jewel
        for (int i = 0; i < COUNT; i++) {
            if (taken[i] || x[i] < -8 || x[i] > 248) continue;
            float dx = x[i] - px, dy = y[i] - py;
            if (dx * dx + dy * dy <= 30 * 30) {
                aim(x[i] - 8, y[i]);
                guided = i;
                return;
            }
        }
        aim(px, py);
    }

    boolean waiting() { return idle >= 2.3f && reward == 0; }

    int step(float dt, boolean held) {
        if (held) idle = 0;
        else idle += dt;
        if (idle > 1.4f || reward > 0) aimX = 71;
        if (reward > 0) aimY = 151;
        float easing = Math.min(1, dt * 7);
        heroX += (aimX - heroX) * easing;
        heroY += (aimY - heroY) * easing;
        if (reward > 0) {
            reward -= dt;
            if (reward <= 0) nextWave();
            return -1;
        }

        // keep a gem within easy reach while the child is thinking
        float end = 182;
        for (int i = 0; i < COUNT; i++) {
            if (taken[i]) continue;
            if (waiting() && x[i] >= 122 && x[i] <= 191) return -1;
            end = Math.max(end, x[i]);
        }
        float distance = dt * (33 + (wave % COURSES.length) * 2);
        int caught = -1;
        for (int i = 0; i < COUNT; i++) {
            if (taken[i]) continue;
            if (i == guided) x[i] += (aimX - x[i]) * easing;
            else x[i] -= distance;
            if (x[i] < -19) {
                end += 74;
                x[i] = end;
            }
            float dx = x[i] - heroX, dy = y[i] - heroY;
            if (caught < 0 && !waiting() && dx * dx + dy * dy < 32 * 32) {
                if (guided == i) guided = -1;
                taken[i] = true;
                collection[collected++] = i;
                if (collected == COUNT) reward = CELEBRATION;
                caught = i;
            }
        }
        return caught;
    }
}
