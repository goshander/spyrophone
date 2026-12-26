package local.kids;

public final class SettingsHoldTest {
    private static void test(boolean flag) {
        if (!flag) throw new AssertionError("Unexpected settings gesture");
    }

    public static void main(String[] args) {
        SettingsHold hold = new SettingsHold();
        test(!hold.active() && !hold.take(8000));
        for (int i = 0; i < 12; i++) {
            hold.start(SettingsHold.SCREEN, 500L * i);
            test(!hold.take(500L * i + 200));
            hold.cancel();
        }
        test(!hold.take(9000));
        hold.start(SettingsHold.SCREEN, 11000);
        test(hold.matches(SettingsHold.SCREEN) && !hold.matches(82));
        test(hold.remaining(12000) == 2000 && !hold.take(13999));
        test(hold.take(14000) && !hold.take(17000) && !hold.active());
        hold.start(82, 20000);
        hold.cancel();
        test(!hold.take(23000));
        hold.start(82, 26000);
        hold.start(SettingsHold.SCREEN, 28000);
        test(!hold.take(29000) && hold.take(31400));
        System.out.println("SettingsHoldTest passed 3 s, cancel, restart, single trigger and quick taps");
    }
}
