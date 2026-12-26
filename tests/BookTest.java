package local.kids;

import java.util.Arrays;

public final class BookTest {
    private static final int WHITE = 0xffffffff;
    private static final int INK = 0xff000000;
    private static final int SIZE = 24;
    private static final int[] PALETTE = {0xffed588b, 0xff5898ed};

    private static void require(boolean good, String message) {
        if (!good) throw new AssertionError(message);
    }

    private static void rectangle(int[] image, int x, int y, int width, int height, int color) {
        for (int row = y; row < y + height; row++) {
            Arrays.fill(image, row * SIZE + x, row * SIZE + x + width, color);
        }
    }

    public static void main(String[] args) {
        int[] source = new int[SIZE * SIZE];
        Arrays.fill(source, WHITE);
        rectangle(source, 1, 1, 12, 12, INK);
        rectangle(source, 2, 2, 10, 10, WHITE);
        rectangle(source, 16, 1, 6, 6, INK);
        rectangle(source, 17, 2, 4, 4, WHITE);

        ColorRegions page = new ColorRegions(SIZE, SIZE, source, PALETTE, null, 100);
        require(page.fill(18, 3, 0) && !page.complete(), "small area remains colorable");
        page.undo();
        require(!page.canUndo() && page.save().equals("--"), "undo clears optional color");
        require(page.fill(6, 6, 1) && page.complete(), "large area completes the page");
        int[] painted = new int[source.length];
        page.draw(painted);
        require(painted[0] == WHITE && painted[SIZE + 1] == INK, "protect exterior and outlines");
        require(painted[3 * SIZE + 18] == WHITE, "leave optional area blank");
        int[] restored = new int[source.length];
        ColorRegions reopened = new ColorRegions(SIZE, SIZE, source, PALETTE, page.save(), 100);
        reopened.draw(restored);
        require(reopened.complete() && Arrays.equals(painted, restored), "restore completed drawing");
        page.undo();
        require(!page.complete(), "undo reverses completion");

        ColorRegions legacy = new ColorRegions(SIZE, SIZE, source, PALETTE, null);
        require(legacy.fill(6, 6, 1) && !legacy.complete(), "legacy completion remains intact");
        require(legacy.fill(18, 3, 0) && legacy.complete(), "legacy small area still counts");
        System.out.println("Coloring optional areas, legacy completion, undo and save passed");
    }
}
