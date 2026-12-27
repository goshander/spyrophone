package local.kids;

import java.util.Random;

final class RailJourney {
    static final int BOARD = 0, RIDE = 1, GOODBYE = 3;
    static final int ROUTES = 5;
    static final float HOP = .52f;
    static final float FAREWELL = 2.45f;
    private static final int[] VERSION_3_LENGTH = {335, 355, 768, 370, 1024};
    // each leg covers whole revolutions and whole sleeper periods on both tracks
    private static final int[] LENGTH = {684, 720, 1548, 756, 2052};
    static final int PANORAMA_TRAVEL = 1368 - 240;
    private static final int[] LEGS = {2, 3, 1, 3, 1};
    private static final int[] TRIP = {0, 2, 5, 6, 9};
    private static final float SPEED = 56, ACCELERATION = 40, BRAKING = 38;
    private static final int VISITOR_START = 241, CAR_WIDTH = 70;
    private static final int SIGNAL_X = 211;
    private static final int[] VISITOR_SPEED = {64, 65, 64, 88, 68, 72, 58};
    final int[] seat = {-1, -1, -1};
    final float[] hop = new float[3];
    final int[] guests = new int[3];
    final int[][] schedule = new int[7][];
    private static final int[] COACH = {-1, -1, -1, 12, 13, 7, 14};
    private static final int[][] SHORT_TRAINS = {
            {0, 3}, {6, 4}, {2, 5}, {4, 6}, {5, 0}, {6, 2}, {1, 4}, {3, 1}
    };
    private static final int[][] LOCAL = {
            {0, 9, 10, 11}, {1, 11, 9, 10}, {2, 8},
            {3, COACH[3], COACH[3]}, {4, COACH[4], COACH[4]},
            {5, COACH[5], COACH[5]}, {6, COACH[6], COACH[6]}
    };
    int route, leg, phase, boarded;
    long seed;
    float distance, speed, farewell;
    int pass;
    float visitorX;
    int[] consist;
    boolean signal;

    static float savedDistance(int route, float distance, int length) {
        if (route < 0 || route >= ROUTES) return 0;
        if (length <= 0) length = VERSION_3_LENGTH[route];
        if (length == LENGTH[route]) return distance;
        return Math.min(1, distance / length) * LENGTH[route];
    }

    RailJourney(long seed, int route, int leg, int passengers, float distance) {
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
        if (express()) return schedule[((route == 2 ? 0 : 3) + encounter) % schedule.length];
        int shortTrip = TRIP[route] + leg - (route > 2 ? 1 : 0);
        return LOCAL[SHORT_TRAINS[shortTrip][encounter]];
    }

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
            } else if (engine == 2) schedule[i] = LOCAL[engine];
            else schedule[i] = random.nextBoolean() ? LOCAL[engine] : new int[]{engine, COACH[engine]};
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
    int passes() { return route == 2 ? 5 : route == 4 ? 7 : 2; }

    // keep the camera fixed to the coach, leaving room ahead of the cab
    int trainLeft() { return 15; }
    int trackOffset() { return Math.round(distance); }
    float visitorTravel() { return visitorX + distance; }

    int smile() {
        if (consist == null) return 0;
        float travel = Math.min(VISITOR_START - visitorX, visitorX + 68);
        return Math.max(0, Math.min(3, (int) (travel / 14)));
    }

    float wave(int seatIndex) {
        if (consist == null || phase != RIDE || seatIndex != (pass + route + leg) % 3) return 0;
        return Math.max(0, Math.min(1, (220 - visitorX) / 240));
    }

    int backgroundOffset() {
        return Math.round(PANORAMA_TRAVEL * (leg + trackOffset() / (float) length()) / legs());
    }

    private float passDistance() { return 58 + pass * (length() - 58f) / passes(); }

    boolean board(int index) {
        if (phase != BOARD || index < 0 || index >= 3 || seat[index] != -1) return false;
        seat[index] = boarded++;
        hop[index] = HOP;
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
        boarded = pass = 0;
        consist = null;
        assignGuests();
        for (int i = 0; i < 3; i++) {
            seat[i] = -1;
            hop[i] = 0;
        }
    }

    void step(float dt) {
        signal = false;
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
            float previousX = visitorX;
            visitorX -= VISITOR_SPEED[consist[0]] * dt + (distance - previous);
            signal = previousX > SIGNAL_X && visitorX <= SIGNAL_X;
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
