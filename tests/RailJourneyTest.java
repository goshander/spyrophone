package local.kids;

import java.util.Arrays;

public final class RailJourneyTest {
    private static void test(boolean flag, String reason) {
        if (!flag) throw new AssertionError(reason);
    }

    private static RailJourney resume(RailJourney j) {
        RailJourney saved = new RailJourney(j.seed, j.route, j.leg, j.passengers(), j.distance, j.found);
        saved.restoreMotion(j.pass, j.consist != null, j.visitorX,
                j.phase == RailJourney.GOODBYE ? j.farewell : -1, j.hop, j.speed);
        return saved;
    }

    private static void smoothJourney() {
        for (int route = 0; route < RailJourney.ROUTES; route++) {
            RailJourney j = new RailJourney(7, route, 0, 0, 0, 0);
            int sky = 0;
            for (int leg = 0; leg < j.legs(); leg++) {
                j.leg = leg;
                int track = 0;
                for (int i = 0; i <= 4 * j.length(); i++) {
                    j.distance = i / 4f;
                    int x = j.trainLeft();
                    int rail = j.trackOffset();
                    int next = j.backgroundOffset();
                    test(x >= 9 && x <= 28 && x + 202 <= 240, "main train beyond viewport");
                    test(rail >= track && rail <= track + 1, "track jumped or rolled backwards");
                    test(next >= sky && next - sky <= rail - track, "panorama outran rails");
                    if (i == 0 || i == 4 * j.length()) test(x == 9, "jump at station");
                    sky = next;
                    track = rail;
                }
                test(track == j.length(), "station misalignment");
            }
            test(sky == 480, "route does not reach final landmark");
        }
    }

    private static void pauseAndRestore() {
        RailJourney j = new RailJourney(7, 2, 0, 0, 0, 0);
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
        test(saved.phase == RailJourney.RIDE && saved.speed > 0 && saved.speed < 48,
                "ride did not accelerate smoothly after restored boarding");
        test(saved.distance == j.distance && saved.speed == j.speed, "boarding restore changed departure");
        for (int i = 0; i < 200 && j.consist == null; i++) j.step(.033f);
        test(j.consist != null, "missing first visitor");
        saved = resume(j);
        test(saved.pass == 1 && saved.visitorX == j.visitorX && Arrays.equals(saved.consist, j.consist),
                "visitor moved during pause");
        j.step(.033f);
        saved.step(.033f);
        test(saved.distance == j.distance && saved.speed == j.speed && saved.visitorX == j.visitorX,
                "restored ride did not resume at the same pace");
        for (int i = 0; i < 500 && j.consist != null; i++) j.step(.033f);
        test(j.pass == 1 && j.consist == null, "visitor failed to leave");
        j = resume(j);
        j.step(.033f);
        test(j.pass == 1 && j.consist == null, "visitor replayed on restore");
        for (int i = 0; i < 1000 && j.phase == RailJourney.RIDE; i++) {
            j.step(.033f);
            if (j.star() == 2) j.catchStar();
        }
        j = resume(j);
        test(j.hasStar(2) && !j.hasStar(0) && !j.hasStar(1), "wrong medal lit");
        test(j.phase == RailJourney.GOODBYE && j.consist == null, "visitor frozen at destination");
        j.step(.39f);
        j = resume(j);
        test(j.phase == RailJourney.GOODBYE && j.farewell == .39f, "lost farewell");
        j.step(2);
        test(j.phase == RailJourney.GOODBYE, "farewell skipped");
        j.step(.1f);
        test(j.route == 3 && j.phase == RailJourney.BOARD && j.found == 0, "failed to advance");
    }

    private static void oldSaves() {
        RailJourney j = new RailJourney(7, 2, 0, 57, 768, 5);
        test(j.phase == RailJourney.GOODBYE && j.farewell == 0 && j.pass == 3,
                "v2 save at destination did not start farewell");
        test(j.passengers() == 57 && j.found == 5, "v2 save lost passengers or stars");
        j.step(RailJourney.FAREWELL);
        test(j.route == 3 && j.phase == RailJourney.BOARD, "v2 save stalled at destination");
        j = new RailJourney(7, 2, 0, 57, 150, 0);
        j.restoreMotion(-1, false, 0, -1, new float[3], 0);
        j.step(.1f);
        test(j.pass == 1 && j.consist == null && j.distance > 150, "v2 mid-ride save replayed visitor");
        j = new RailJourney(7, 0, 1, 57, 150, 0);
        j.restoreMotion(0, false, 0, -1, new float[3], 0);
        j.step(.1f);
        test(j.pass == 1 && j.consist == null, "old short route replayed earlier encounter");
    }

    private static void timetable(RailJourney j) {
        boolean[] seen = new boolean[7];
        int cargo = 0;
        for (int i = 0; i < j.schedule.length; i++) {
            int[] train = j.schedule[i];
            int engine = train[0];
            test(!seen[engine], "repeated engine");
            seen[engine] = true;
            if (engine == 2) test(Arrays.equals(train, new int[]{2, 8}), "Fix is missing Lift");
            if (engine < 2) {
                cargo++;
                int[] cars = Arrays.copyOfRange(train, 1, train.length);
                Arrays.sort(cars);
                test(Arrays.equals(cars, new int[]{9, 10, 11}), "missing cargo");
            }
            if (i == 2) test(cargo == 1, "wrong night timetable");
        }
        test(cargo == 2, "wrong coast timetable");
    }

    private static void loop(long seed, float dt, boolean collect) {
        RailJourney j = new RailJourney(seed, 0, 0, 0, 0, 0);
        timetable(j);
        int[] legs = {2, 3, 1, 3, 1};
        int shortTrip = 0;
        for (int route = 0; route < legs.length; route++) {
            for (int leg = 0; leg < legs[route]; leg++) {
                test(j.route == route && j.leg == leg && j.phase == RailJourney.BOARD, "wrong station");
                test(!j.catchStar(), "unexpected station action");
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
                test(j.phase == RailJourney.RIDE, "did not depart automatically");

                int passed = 0, catches = 0, engine = -1;
                float brakingSpeed = Float.MAX_VALUE;
                for (int frame = 0; frame < 1000 && j.phase == RailJourney.RIDE; frame++) {
                    float distance = j.distance;
                    float speed = j.speed;
                    float visitorX = j.visitorX;
                    int[] consist = j.consist;
                    j.step(dt);
                    test(j.distance >= distance && j.speed >= 0 && j.speed <= 48, "ride sped or reversed");
                    test(j.speed - speed <= 34 * dt + .001f, "ride accelerated abruptly");
                    test(speed - j.speed <= 32 * dt + .5f, "ride braked abruptly");
                    if (consist != null && j.consist == consist) test(j.visitorX < visitorX, "visitor froze");
                    if (j.phase == RailJourney.RIDE && j.length() - j.distance < 15) {
                        brakingSpeed = Math.min(brakingSpeed, j.speed);
                    }
                    if (collect && j.star() >= 0) {
                        test(j.catchStar() && !j.catchStar(), "duplicate star");
                        catches++;
                    }
                    if (j.consist != null && j.pass > passed) {
                        passed++;
                        engine = j.consist[0];
                        if (engine == 2) test(Arrays.equals(j.consist, new int[]{2, 8}), "Fix is missing Lift");
                        RailJourney restored = resume(j);
                        test(Arrays.equals(restored.consist, j.consist) && restored.visitorX == j.visitorX
                                && restored.speed == j.speed, "lost motion on restore");
                        j = restored;
                    }
                }
                if (!j.express() && shortTrip++ < 3) {
                    int[] firstEngines = {0, 3, 2};
                    test(engine == firstEngines[shortTrip - 1], "wrong early short route visitor");
                }
                test(brakingSpeed < 25 && j.speed == 0, "ride did not slow before destination");
                test(catches == (collect ? 3 : 0) && j.found == (collect ? 7 : 0), "wrong star results");
                test(passed == j.passes() && j.consist == null, "incomplete meeting");
                test(j.phase == RailJourney.GOODBYE && j.farewell == 0 && j.distance == j.length(),
                        "arrival stalled waiting for disembark action");
                test(j.boarded == 3 && resume(j).phase == j.phase, "lost arrival passengers");
                int station = j.backgroundOffset();
                j.step(RailJourney.FAREWELL - .01f);
                test(j.phase == RailJourney.GOODBYE, "farewell ended early");
                j.step(.02f);
                test(j.phase == RailJourney.BOARD && j.boarded == 0, "farewell did not clear the train");
                if (leg + 1 < legs[route]) test(j.backgroundOffset() == station, "panorama jumped at next station");
            }
        }
        test(shortTrip == 8, "wrong number of short trips");
        test(j.route == 0 && j.leg == 0 && j.seed != seed, "replay repeated the timetable");
        timetable(j);
    }

    public static void main(String[] args) {
        smoothJourney();
        pauseAndRestore();
        oldSaves();
        for (int seed = -16; seed < 100; seed++) {
            loop(seed, .033f, true);
            loop(seed, .1f, false);
        }
        System.out.println("RailJourneyTest passed 232 full tours, automatic departure and farewell, stars, brakes and resume");
    }
}
