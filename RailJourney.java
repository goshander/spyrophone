package local.kids;

import java.util.Random;

final class RailJourney {
    static final int BOARD = 0, RIDE = 1, GOODBYE = 3;
    static final int ROUTES = 5;
    static final float HOP = .52f;
    static final float FAREWELL = 2.45f;
    private static final int[] LENGTH = {335, 355, 768, 370, 1024};
    private static final int[] LEGS = {2, 3, 1, 3, 1};
    private static final int[] TRIP = {0, 2, 5, 6, 9};
    private static final float SPEED = 48, ACCELERATION = 34, BRAKING = 32;
    private static final int VISITOR_START = 241, CAR_WIDTH = 70;
    final int[] seat = {-1, -1, -1};
    final float[] hop = new float[3];
    final int[] guests = new int[3];
    final int[][] schedule = new int[7][];
    private static final int[][] SHORT_TRAINS = {
            {0, 9, 10, 11}, {3, 7}, {2, 8}, {4, 7},
            {5, 7, 7}, {6, 7}, {1, 11, 9, 10}, {3, 7, 7}
    };
    int route, leg, phase, boarded, found;
    long seed;
    float distance, speed, farewell;
    int pass;
    float visitorX;
    int[] consist;

    RailJourney(long seed, int route, int leg, int passengers, float distance, int found) {
        this.seed = seed;
        this.route = route >= 0 && route < ROUTES ? route : 0;
        this.leg = leg >= 0 && leg < legs() ? leg : 0;
        timetable();
        assignGuests();
        for (int i = 0; i < 3; i++) {
            int guest = ((passengers >>> (i * 2)) & 3) - 1;
            if (guest < 0 || seat[guest] != -1) break;
            seat[guest] = boarded++;
        }
        if (boarded == 3) {
            this.distance = distance > 0 ? Math.min(length(), distance) : 0;
            this.found = found & 7;
            phase = this.distance >= length() ? GOODBYE : RIDE;
            // older saves only recorded distance, avoid replaying earlier encounters
            while (pass < passes() && this.distance >= passDistance()) pass++;
        }
    }

    void restoreMotion(int passed, boolean visible, float x, float goodbye, float[] remaining, float restoredSpeed) {
        for (int i = 0; i < hop.length; i++) {
            if (seat[i] >= 0 && remaining[i] > 0) {
                hop[i] = Math.min(HOP, remaining[i]);
                if (distance == 0) phase = BOARD;
            }
        }
        if (phase == GOODBYE && goodbye >= 0) farewell = Math.min(FAREWELL, goodbye);
        if (phase != RIDE) return;
        if (restoredSpeed >= 0) speed = Math.min(SPEED, restoredSpeed);
        if (passed < pass || passed > passes()) return;
        pass = passed;
        if (visible && pass > 0) {
            int[] train = visitorTrain(pass - 1);
            if (x >= -train.length * CAR_WIDTH && x <= VISITOR_START) {
                consist = train;
                visitorX = x;
            }
        }
    }

    private int[] visitorTrain(int encounter) {
        if (express()) return schedule[(route == 2 ? 0 : 3) + encounter];
        int shortTrip = TRIP[route] + leg - (route > 2 ? 1 : 0);
        return SHORT_TRAINS[shortTrip];
    }

    boolean hasStar(int index) { return (found & (1 << index)) != 0; }

    private static void shuffle(int[] list, int from, int to, Random random) {
        for (int i = to - 1; i > from; i--) {
            int index = from + random.nextInt(i - from + 1);
            int swap = list[i];
            list[i] = list[index];
            list[index] = swap;
        }
    }

    private void timetable() {
        Random random = new Random(seed);
        int[] engines = {2, 3, 4, 5, 6, 0, 1};
        shuffle(engines, 0, 5, random);
        shuffle(engines, 5, 7, random);
        int freight = engines[5];
        engines[5] = engines[2];
        engines[2] = freight;
        shuffle(engines, 0, 3, random);
        shuffle(engines, 3, 7, random);
        for (int i = 0; i < engines.length; i++) {
            int engine = engines[i];
            if (engine < 2) {
                schedule[i] = new int[]{engine, 9, 10, 11};
                shuffle(schedule[i], 1, 4, random);
            } else if (engine == 2) schedule[i] = new int[]{2, 8};
            else schedule[i] = random.nextBoolean() ? new int[]{engine, 7, 7} : new int[]{engine, 7};
        }
    }

    private void assignGuests() {
        int trip = TRIP[route] + leg;
        int offset = (int) (seed & 7);
        for (int i = 0; i < guests.length; i++) guests[i] = (offset + 3 * trip + i + trip / 3) % 9;
    }

    int passengers() {
        int code = 0;
        for (int i = 0; i < seat.length; i++) if (seat[i] >= 0) code |= (i + 1) << (seat[i] * 2);
        return code;
    }

    int legs() { return LEGS[route]; }
    int length() { return LENGTH[route]; }
    boolean express() { return route == 2 || route == 4; }
    float progress() { return distance / length(); }
    int passes() { return route == 2 ? 3 : route == 4 ? 4 : 1; }

    // at a station both the camera and [seat] windows align with the following departure
    private float lead() {
        float u = Math.min(1f, Math.min(distance, length() - distance) / 88);
        return 19 * u * u * (3 - 2 * u);
    }

    int trainLeft() { return 9 + Math.round(lead()); }
    int trackOffset() { return Math.round(distance - lead()); }

    int backgroundOffset() {
        return Math.round(480f * (leg + trackOffset() / (float) length()) / legs());
    }

    private float passDistance() { return express() ? 100 + 218 * pass : 38; }

    boolean board(int index) {
        if (phase != BOARD || index < 0 || index >= 3 || seat[index] != -1) return false;
        seat[index] = boarded++;
        hop[index] = HOP;
        return true;
    }

    int star() {
        if (phase != RIDE) return -1;
        float slot = progress() * 3;
        int index = (int) slot;
        if (slot - index < .16f || slot - index > .94f || hasStar(index)) return -1;
        return index;
    }

    boolean catchStar() {
        int star = star();
        if (star < 0) return false;
        found |= 1 << star;
        return true;
    }

    private void nextTrip() {
        if (++leg == legs()) {
            leg = 0;
            if (++route == ROUTES) {
                route = 0;
                seed = new Random(seed).nextLong();
                timetable();
            }
        }
        phase = BOARD;
        distance = speed = farewell = 0;
        boarded = found = pass = 0;
        consist = null;
        assignGuests();
        for (int i = 0; i < 3; i++) {
            seat[i] = -1;
            hop[i] = 0;
        }
    }

    void step(float dt) {
        if (phase == BOARD) {
            boolean ready = boarded == 3;
            for (int i = 0; i < 3; i++) {
                hop[i] = Math.max(0, hop[i] - dt);
                if (hop[i] > 0) ready = false;
            }
            if (ready) phase = RIDE;
            return;
        }
        if (phase == GOODBYE) {
            farewell += dt;
            if (farewell >= FAREWELL) nextTrip();
            return;
        }
        float remaining = length() - distance;
        float oldSpeed = speed;
        float brakeStep = BRAKING * dt;
        // reserve stopping distance after the average-speed travel of this step
        float discriminant = brakeStep * brakeStep + 4 * (2 * BRAKING * remaining - brakeStep * oldSpeed);
        float brakeLimit = ((float) Math.sqrt(Math.max(0, discriminant)) - brakeStep) * .5f;
        float desired = Math.max(0, Math.min(SPEED, brakeLimit));
        speed += Math.max(-brakeStep, Math.min(ACCELERATION * dt, desired - speed));
        float previous = distance;
        distance = Math.min(length(), distance + (oldSpeed + speed) * .5f * dt);

        if (consist != null) {
            float pace = consist[0] == 3 ? 103 : 94;
            visitorX -= pace * dt + (distance - previous) * .55f;
            if (visitorX < -consist.length * CAR_WIDTH) consist = null;
        }
        if (consist == null && pass < passes() && distance >= passDistance()) {
            consist = visitorTrain(pass++);
            visitorX = VISITOR_START;
        }
        if (length() - distance <= .002f) {
            distance = length();
            speed = 0;
            phase = GOODBYE;
        }
    }
}
