package local.kids;

import java.util.Random;

public final class PuzzleDeckTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        for (int size : new int[]{1, 2, 3, 32, 34, 36, 60, 80}) {
            PuzzleDeck deck = new PuzzleDeck(size, new Random(710 + size), null);
            check(deck.next() == 0, "first picture must be Titipo");
            deck = new PuzzleDeck(size, new Random(710 + size), null);
            int previous = -1;
            for (int cycle = 0; cycle < 30; cycle++) {
                boolean[] seen = new boolean[size];
                for (int position = 0; position < size; position++) {
                    int next = deck.next();
                    check(next >= 0 && next < size, "range");
                    check(!seen[next], "duplicate in cycle");
                    check(size == 1 || next != previous, "adjacent repeat");
                    seen[next] = true;
                    previous = next;
                    // model leaving and reopening after each displayed picture
                    deck = new PuzzleDeck(size, new Random(cycle * size + position), deck.save());
                }
            }
        }
        PuzzleDeck original = new PuzzleDeck(34, new Random(12), null);
        for (int i = 0; i < 9; i++) original.next();
        PuzzleDeck restored = new PuzzleDeck(34, new Random(99), original.save());
        for (int i = 9; i < 34; i++) check(original.next() == restored.next(), "restore remaining order");
        for (String invalid : new String[]{"", "broken", "2:1:0:0:0", "2:8:0:0:1", "2:1:1:0:1", "34:0:-1:0"}) {
            check(new PuzzleDeck(2, new Random(4), invalid).next() == 0, "invalid state fallback");
        }
        PuzzleDeck changedCount = new PuzzleDeck(3, new Random(1), original.save());
        check(changedCount.next() == 0, "changed catalog fallback");
        PuzzleDeck featured = new PuzzleDeck(60, new Random(710), null, 32, 48);
        check(featured.next() == 0 && featured.next() == 32 && featured.next() == 48, "opening themes");
        for (int stop = 0; stop <= 32; stop++) {
            boolean[] seen = new boolean[60];
            PuzzleDeck small = new PuzzleDeck(32, new Random(stop), null);
            for (int i = 0; i < stop; i++) seen[small.next()] = true;
            PuzzleDeck grown = new PuzzleDeck(60, new Random(4), small.save());
            check(small.current() == grown.current(), "lost current puzzle after catalog growth");
            for (int i = stop; i < 60; i++) {
                int id = grown.next();
                check(!seen[id], "catalog growth repeated a puzzle");
                seen[id] = true;
            }
        }
        boolean rejected = false;
        try { new PuzzleDeck(0, new Random(1), null); }
        catch (IllegalArgumentException expected) { rejected = true; }
        check(rejected, "empty deck rejected");
        for (int pixels : new int[]{180, 240}) {
            for (int grid = 2; grid <= 5; grid++) {
                check(pixels % grid == 0, "provided art divides into every supported grid");
            }
        }
        PuzzleDeck.Progress progress = new PuzzleDeck.Progress(2);
        for (int expected = 2; expected <= 5; expected++) {
            check(progress.side() == expected, "automatic difficulty progression");
            progress.next(false);
            check(progress.side() == expected, "skip keeps difficulty");
            progress.solved();
            check(progress.side() == expected, "solved picture stays at current size");
            check(progress.reached() == Math.min(5, expected + 1), "persist unlocked level on solve");
            progress.next(true);
        }
        for (int i = 0; i < 10; i++) {
            progress.solved();
            progress.next(true);
            check(progress.side() == 5, "subsequent pictures stay five by five");
        }
        progress.easier();
        check(progress.side() == 4 && progress.reached() == 5, "easier replay preserves achievement");
        progress.next(false);
        check(progress.side() == 4, "skip easier replay keeps chosen size");
        progress.easier();
        progress.easier();
        progress.easier();
        check(progress.side() == 2 && progress.reached() == 5, "easier replay has safe lower bound");
        PuzzleDeck.Progress reopened = new PuzzleDeck.Progress(progress.reached());
        check(reopened.side() == 5, "reopening restores reached difficulty");
        reopened.restoreSide(3);
        check(reopened.side() == 3 && reopened.reached() == 5, "recreation keeps easier replay");
        check(new PuzzleDeck.Progress(-7).side() == 2, "invalid low progress");
        check(new PuzzleDeck.Progress(90).side() == 5, "invalid high progress");
        System.out.println("PuzzleDeckTest passed");
    }
}
