package local.kids;

import java.util.Arrays;

public final class RailJourneyTest {
    private static final int[] LEGS = {2, 3, 1, 3, 1};
    private static final int[] LENGTHS = {684, 720, 1548, 756, 2052};
    private static final int[] MEETINGS = {2, 2, 5, 2, 7};
    private static final int[] LEGACY_LENGTHS = {335, 355, 768, 370, 1024};
    private static final int[] COACHES = {-1, -1, 8, 12, 13, 7, 14};
    private static final int[][] LOCAL_ENGINES = {
            {0, 3}, {6, 4}, {2, 5}, {4, 6}, {5, 0}, {6, 2}, {1, 4}, {3, 1}
    };

    private static void test(boolean flag, String reason) {
        if (!flag) throw new AssertionError(reason);
    }

    private static RailJourney resume(RailJourney j) {
        RailJourney saved = new RailJourney(j.seed, j.route, j.leg, j.passengers(), j.distance);
        saved.restoreMotion(j.pass, j.consist != null, j.visitorX,
                j.phase == RailJourney.GOODBYE ? j.farewell : -1, j.hop, j.speed);
        return saved;
    }

    private static void smoothJourney() {
        for (int route = 0; route < RailJourney.ROUTES; route++) {
            RailJourney j = new RailJourney(7, route, 0, 0, 0);
            int sky = 0;
            test(j.legs() == LEGS[route] && j.length() == LENGTHS[route], "unexpected route dimensions");
            for (int leg = 0; leg < j.legs(); leg++) {
                j.leg = leg;
                int track = 0;
                float progress = 0;
                for (int i = 0; i <= 4 * j.length(); i++) {
                    j.distance = i / 4f;
                    int x = j.trainLeft();
                    int rail = j.trackOffset();
                    int next = j.backgroundOffset();
                    test(x == 15 && x + 202 == 217, "train drifted or lost space ahead of its nose");
                    test(rail == Math.round(j.distance), "moving camera changed rail speed");
                    test(rail >= track && rail <= track + 1, "track jumped or rolled backwards");
                    test(next >= sky && next - sky <= 2 * (rail - track), "panorama jumped or reversed");
                    test(j.progress() >= progress && j.progress() - progress <= .25f / j.length() + .000001f,
                            "progress jumped or reversed");
                    if (i == 0 || i == 4 * j.length()) test(x == 15, "jump at station");
                    sky = next;
                    track = rail;
                    progress = j.progress();
                }
                test(track == j.length() && track % 36 == 0, "station cut a wheel revolution short");
                test(progress == 1, "station did not complete its progress meter");
            }
            test(sky == RailJourney.PANORAMA_TRAVEL && sky == 1128, "route does not reach final landmark");
        }
    }

    private static void pauseAndRestore() {
        RailJourney j = new RailJourney(7, 2, 0, 0, 0);
        j.board(2);
        j.step(.2f);
        j.board(1);
        j.board(0);
        j.step(.1f);
        RailJourney saved = resume(j);
        test(saved.phase == RailJourney.BOARD && Arrays.equals(saved.hop, j.hop), "cut boarding short");
        for (int i = 0; i < 10; i++) {
            saved.step(.05f);
            j.step(.05f);
        }
        test(saved.phase == RailJourney.RIDE && saved.speed > 0 && saved.speed < 56,
                "ride did not accelerate smoothly after restored boarding");
        test(saved.distance == j.distance && saved.speed == j.speed, "boarding restore changed departure");

        for (int i = 0; i < 200 && j.consist == null; i++) j.step(.033f);
        test(j.consist != null && !j.signal, "first visitor sounded as it spawned");
        for (int i = 0; i < 10 && !j.signal; i++) {
            saved = resume(j);
            test(!saved.signal && saved.pass == 1 && saved.visitorTravel() == j.visitorTravel()
                    && Arrays.equals(saved.consist, j.consist) && saved.smile() == j.smile(),
                    "visitor changed during pause before horn");
            saved.step(.033f);
            j.step(.033f);
            test(saved.distance == j.distance && saved.speed == j.speed && saved.visitorX == j.visitorX
                    && saved.signal == j.signal, "restored ride changed pace or missed the horn");
        }
        test(j.signal, "visitor failed to reach horn marker");
        saved = resume(j);
        test(!saved.signal, "restore replayed horn immediately");
        for (int i = 0; i < 500 && saved.consist != null; i++) {
            saved.step(.033f);
            test(!saved.signal, "resume sounded the same visitor twice");
        }
        test(saved.pass == 1 && saved.consist == null, "visitor failed to leave");
        j = resume(saved);
        j.step(.033f);
        test(j.pass == 1 && j.consist == null && !j.signal, "visitor replayed after leaving");

        for (int i = 0; i < 1500 && j.phase == RailJourney.RIDE; i++) j.step(.033f);
        j = resume(j);
        test(j.phase == RailJourney.GOODBYE && j.consist == null, "visitor frozen at destination");
        j.step(.39f);
        j = resume(j);
        test(j.phase == RailJourney.GOODBYE && j.farewell == .39f, "lost farewell");
        j.step(2);
        test(j.phase == RailJourney.GOODBYE, "farewell skipped");
        j.step(.1f);
        test(j.route == 3 && j.phase == RailJourney.BOARD, "failed to advance");
    }

    private static void noWaves(RailJourney j) {
        for (int seat = 0; seat < j.seat.length; seat++) {
            test(j.wave(seat) == 0, "passenger waved without a passing train");
        }
    }

    private static void passengerWaves() {
        RailJourney j = new RailJourney(7, 2, 0, 0, 0);
        noWaves(j);
        board(j);
        noWaves(j);
        int[] wavingSeats = {0, 1, 2, 0, 1};
        int encounters = 0;
        int completedGreetings = 0;
        float previousWave = 0;
        boolean restoredGreeting = false;
        for (int i = 0; i < 1500 && j.phase == RailJourney.RIDE; i++) {
            j.step(.033f);
            if (j.consist == null) {
                if (completedGreetings < encounters) {
                    test(previousWave == 1, "greeting did not finish before the visitor left");
                    completedGreetings++;
                    previousWave = 0;
                }
                noWaves(j);
                continue;
            }
            int wavingSeat = wavingSeats[j.pass - 1];
            float wave = j.wave(wavingSeat);
            if (j.pass > encounters) {
                test(j.pass == encounters + 1 && wave == 0, "greeting started as the visitor spawned");
                encounters++;
            }
            test(wave >= previousWave && wave <= 1, "greeting progress jumped backwards or exceeded its range");
            for (int seat = 0; seat < j.seat.length; seat++) {
                if (seat != wavingSeat) test(j.wave(seat) == 0, "the wrong passenger greeted the visitor");
            }
            if (!restoredGreeting && wave > .25f && wave < .75f) {
                RailJourney saved = resume(j);
                test(saved.wave(wavingSeat) == wave && !saved.signal, "restore restarted the greeting or horn");
                saved.step(.033f);
                j.step(.033f);
                test(saved.wave(wavingSeat) == j.wave(wavingSeat) && saved.wave(wavingSeat) > wave,
                        "restored greeting did not continue at the same pace");
                restoredGreeting = true;
                wave = j.wave(wavingSeat);
            }
            previousWave = wave;
        }
        test(restoredGreeting && completedGreetings == wavingSeats.length && j.phase == RailJourney.GOODBYE,
                "ride did not cover greeting restore, all encounters, and arrival");
        noWaves(j);
        j.step(RailJourney.FAREWELL);
        test(j.phase == RailJourney.BOARD, "ride did not return to boarding after arrival");
        noWaves(j);
    }

    private static void oldSaves() {
        for (int route = 0; route < RailJourney.ROUTES; route++) {
            int length = LEGACY_LENGTHS[route];
            float distance = length * .375f;
            float migrated = RailJourney.savedDistance(route, distance, 0);
            test(migrated == LENGTHS[route] * .375f, "v2 save lost its fractional progress");
            test(RailJourney.savedDistance(route, distance, length) == migrated, "stored old length lost progress");
            test(RailJourney.savedDistance(route, 312.5f, 1000) == LENGTHS[route] * .3125f,
                    "v3 save ignored its stored route length");
            test(RailJourney.savedDistance(route, migrated, LENGTHS[route]) == migrated,
                    "current save was scaled again");
            RailJourney j = new RailJourney(7, route, 0, 57, migrated);
            int passed = j.pass;
            test(j.phase == RailJourney.RIDE && j.passengers() == 57 && passed > 0, "lost legacy ride state");
            j.restoreMotion(-1, true, 211, -1, new float[3], 0);
            j.step(.1f);
            test(j.pass == passed && j.consist == null && !j.signal && j.distance > migrated,
                    "legacy mid-ride save replayed a visitor");
            j = new RailJourney(7, route, 0, 57, RailJourney.savedDistance(route, length + 1, 0));
            test(j.phase == RailJourney.GOODBYE && j.farewell == 0 && j.pass == j.passes(),
                    "legacy save at destination did not start farewell");
            test(j.passengers() == 57 && j.distance == j.length(), "legacy save lost arrival state");
            j.step(RailJourney.FAREWELL);
            test(j.phase == RailJourney.BOARD, "legacy save stalled at destination");
        }
        test(RailJourney.savedDistance(-1, 100, 0) == 0, "invalid saved route retained distance");
    }

    private static void trainCars(int[] train, boolean local) {
        int engine = train[0];
        if (engine < 2) {
            int[] cars = Arrays.copyOfRange(train, 1, train.length);
            Arrays.sort(cars);
            test(Arrays.equals(cars, new int[]{9, 10, 11}), "missing cargo");
        } else if (engine == 2) {
            test(Arrays.equals(train, new int[]{2, 8}), "Fix is missing Lift");
        } else {
            test(train.length == 3 || (!local && train.length == 2), "wrong local coach count");
            for (int i = 1; i < train.length; i++) test(train[i] == COACHES[engine], "wrong coach livery");
        }
    }

    private static void timetable(RailJourney j) {
        boolean[] seen = new boolean[7];
        int cargo = 0;
        for (int i = 0; i < j.schedule.length; i++) {
            int[] train = j.schedule[i];
            int engine = train[0];
            test(!seen[engine], "repeated timetable engine");
            seen[engine] = true;
            trainCars(train, false);
            if (engine < 2) cargo++;
            if (i == 2) test(cargo == 1, "wrong night timetable");
        }
        test(cargo == 2, "wrong coast timetable");
    }

    private static void board(RailJourney j) {
        j.step(1);
        test(j.phase == RailJourney.BOARD && j.distance == 0, "departed without passengers");
        test(j.board(2) && !j.board(2) && j.board(1), "boarding order");
        test(Arrays.equals(j.seat, resume(j).seat), "lost partial boarding");
        j.step(RailJourney.HOP);
        test(j.phase == RailJourney.BOARD && j.distance == 0, "departed with missing passenger");
        j.board(0);
        j.step(.3f);
        test(j.phase == RailJourney.BOARD && j.distance == 0, "skipped boarding animation");
        j.step(.23f);
        test(j.phase == RailJourney.RIDE && !j.board(1), "did not depart automatically");
    }

    private static RailJourney ride(RailJourney j, float dt, boolean intermittent, int shortTrip) {
        int passed = 0, horns = 0, smileFrames = 0;
        float brakingSpeed = Float.MAX_VALUE, topSpeed = 0;
        for (int frame = 0; frame < 3600 && j.phase == RailJourney.RIDE; frame++) {
            float step = intermittent && frame % 11 < 3 ? .1f : dt;
            float distance = j.distance;
            float speed = j.speed;
            float visitorX = j.visitorX;
            float visitorTravel = j.visitorTravel();
            int[] consist = j.consist;
            j.step(step);
            topSpeed = Math.max(topSpeed, j.speed);
            test(j.distance > distance && j.speed >= 0 && j.speed <= 56, "forward wheel travel stopped or reversed");
            test(j.distance - distance <= 56 * step + .003f, "forward wheel travel snapped");
            test(j.speed - speed <= 40 * step + .001f, "ride accelerated abruptly");
            float brakingTolerance = j.phase == RailJourney.GOODBYE ? .41f : .001f;
            test(speed - j.speed <= 38 * step + brakingTolerance, "ride braked abruptly");
            if (consist != null && j.pass == passed && j.consist != null) {
                test(j.visitorX < visitorX && j.visitorTravel() < visitorTravel,
                        "visitor wheels did not travel backwards along the track");
                test(j.signal == (visitorX > 211 && j.visitorX <= 211), "wrong horn crossing");
                smileFrames |= 1 << j.smile();
            }
            if (j.signal) horns++;
            if (consist != null && (j.consist == null || j.pass > passed)) {
                test(horns == passed && smileFrames == 15, "visitor missed a horn or smile pose");
                test(j.phase == RailJourney.RIDE, "visitor did not clear the scene before arrival");
                smileFrames = 0;
            }
            if (j.phase == RailJourney.RIDE && j.length() - j.distance < 15) {
                brakingSpeed = Math.min(brakingSpeed, j.speed);
            }
            if (j.pass > passed) {
                test(j.pass == passed + 1 && j.consist != null && j.visitorX == 241 && j.smile() == 0 && !j.signal,
                        "visitor appeared mid-pose or sounded before its marker");
                if (j.express()) {
                    int index = ((j.route == 2 ? 0 : 3) + passed) % j.schedule.length;
                    test(Arrays.equals(j.consist, j.schedule[index]), "express visitor ignored timetable");
                } else {
                    test(j.consist[0] == LOCAL_ENGINES[shortTrip][passed], "wrong short route visitor");
                }
                trainCars(j.consist, !j.express());
                passed++;
                RailJourney restored = resume(j);
                test(Arrays.equals(restored.consist, j.consist) && restored.visitorX == j.visitorX
                        && restored.speed == j.speed && !restored.signal, "lost motion on restore");
                j = restored;
            }
        }
        test(topSpeed == 56 && brakingSpeed < 25 && j.speed == 0, "ride did not cruise and slow before station");
        test(passed == j.passes() && passed == MEETINGS[j.route] && horns == passed && j.consist == null,
                "ride did not leave time for all visitors to pass before arrival");
        return j;
    }

    private static void loop(long seed, float dt, boolean intermittent) {
        RailJourney j = new RailJourney(seed, 0, 0, 0, 0);
        timetable(j);
        int shortTrip = 0;
        for (int route = 0; route < LEGS.length; route++) {
            for (int leg = 0; leg < LEGS[route]; leg++) {
                test(j.route == route && j.leg == leg && j.phase == RailJourney.BOARD, "wrong station");
                test(j.guests[0] != j.guests[1] && j.guests[0] != j.guests[2] && j.guests[1] != j.guests[2],
                        "duplicate guest");
                board(j);
                j = ride(j, dt, intermittent, shortTrip);
                if (!j.express()) shortTrip++;
                test(j.phase == RailJourney.GOODBYE && j.farewell == 0 && j.distance == j.length(),
                        "arrival stalled waiting for disembark action");
                test(j.boarded == 3 && resume(j).phase == j.phase, "lost arrival passengers");
                int station = j.backgroundOffset();
                j.step(RailJourney.FAREWELL - .01f);
                test(j.phase == RailJourney.GOODBYE, "farewell ended early");
                j.step(.02f);
                test(j.phase == RailJourney.BOARD && j.boarded == 0, "farewell did not clear the train");
                if (leg + 1 < LEGS[route]) test(j.backgroundOffset() == station, "panorama jumped at next station");
            }
        }
        test(shortTrip == LOCAL_ENGINES.length, "wrong number of short trips");
        test(j.route == 0 && j.leg == 0 && j.seed != seed, "replay repeated the timetable");
        timetable(j);
    }

    public static void main(String[] args) {
        smoothJourney();
        pauseAndRestore();
        passengerWaves();
        oldSaves();
        for (int seed = -16; seed < 100; seed++) {
            loop(seed, .033f, false);
            loop(seed, .1f, false);
            loop(seed, .016f, true);
        }
        System.out.println("RailJourneyTest passed 348 full tours with boarding, visitor horns and wheels, "
                + "braking, station alignment, pause and save migration, and checked passenger greetings");
    }
}
