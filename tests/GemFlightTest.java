package local.kids;

public final class GemFlightTest {
    private static void test(boolean condition, String reason) {
        if (!condition) throw new AssertionError(reason);
    }

    private static void tick(GemFlight game, int frames, float dt, boolean held) {
        for (int i = 0; i < frames; i++) {
            game.step(dt, held);
            test(game.heroY >= 101 && game.heroY <= 218 && game.heroX >= 40 && game.heroX <= 200,
                    "dragon left the playable area");
            test(game.save().length() == game.collected, "invalid saved length");
        }
    }

    private static void play(float dt) {
        GemFlight game = new GemFlight(0, "");
        for (int wave = 0; wave < 21; wave++) {
            tick(game, 400, dt, false);
            test(game.wave == wave && game.collected == 0, "collected without the child");
            int taps = 0;
            for (int frame = 0; frame < 60 / dt && game.reward == 0; frame++) {
                if (frame % (int)(1.25f / dt) == 0) {
                    for (int i = 0; i < GemFlight.COUNT; i++) {
                        if (game.taken[i] || game.x[i] < 12 || game.x[i] > 222) continue;
                        game.touch(game.x[i] + 8, game.y[i] - 12);
                        taps++;
                        break;
                    }
                }
                int gem = game.step(dt, false);
                if (gem < 0) continue;
                test(game.taken[gem] && game.collection[game.collected - 1] == gem, "wrong jewel in HUD");
                GemFlight restored = new GemFlight(game.wave, game.save());
                if (game.collected == GemFlight.COUNT) {
                    test(restored.wave == wave + 1 && restored.collected == 0, "reward exit repeats level");
                } else {
                    test(restored.save().equals(game.save()) && restored.wave == wave, "lost gems on return");
                }
            }
            test(taps > 0 && game.reward > 0 && game.collected == 5, "unreachable reward");
            tick(game, (int) (GemFlight.CELEBRATION / dt) + 2, dt, false);
        }
    }

    public static void main(String[] args) {
        for (float dt : new float[]{.04f, .07f, .1f}) play(dt);
        GemFlight game = new GemFlight(0, "0134");
        game.aim(-10, 0);
        tick(game, 280, .04f, true);
        test(game.collected == 4 && game.x[2] > 0, "missing a gem should bring it back");
        tick(game, 400, .04f, false);
        test(game.x[2] >= 122 && game.x[2] <= 191, "last gem waits off screen");
        game.touch(game.x[2], game.y[2]);
        tick(game, 16, .04f, false);
        test(game.reward > 0 && game.collected == 5, "missed gem cannot be collected");
        for (int edge : new int[]{0, 240}) {
            game = new GemFlight(1, "1234");
            game.x[0] = edge;
            game.touch(edge, game.y[0] + 20);
            tick(game, 16, .04f, false);
            test(game.reward > 0, "tap at screen edge failed");
        }
        for (String invalid : new String[]{null, "11", "5", "a", "205", "012345"}) {
            game = new GemFlight(-4, invalid);
            test(game.save().equals("") && game.wave == 0, "bad progress was accepted");
            for (boolean found : game.taken) test(!found, "bad progress hid gem");
        }
        System.out.println("GemFlightTest passed 63 waves, idle, touch, missed jewels and resume");
    }
}
