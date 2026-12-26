package local.kids;

import java.util.Random;

final class PairDeck {
    static final int CATALOG_SIZE = 48;
    static final int HINT = -1;
    private static final int BEGINNER_LEVELS = 3;
    private static final int BEGINNER_PAIRS = 4;
    private static final int ADVANCED_PAIRS = 8;
    private final long seed;

    PairDeck(long seed) {
        this.seed = seed;
    }

    static int side(int level) {
        return level <= BEGINNER_LEVELS ? 3 : 4;
    }

    static int pairs(int level) {
        return level <= BEGINNER_LEVELS ? BEGINNER_PAIRS : ADVANCED_PAIRS;
    }

    int[] faces(int level) {
        long offset = level <= BEGINNER_LEVELS
                ? (level - 1L) * BEGINNER_PAIRS
                : BEGINNER_LEVELS * BEGINNER_PAIRS + (level - BEGINNER_LEVELS - 1L) * ADVANCED_PAIRS;
        int[] faces = new int[pairs(level)];
        long cycle = offset / CATALOG_SIZE;
        int[] order = cycleOrder(cycle);
        int start = (int) (offset % CATALOG_SIZE);
        int available = Math.min(faces.length, CATALOG_SIZE - start);
        System.arraycopy(order, start, faces, 0, available);
        if (available < faces.length) {
            System.arraycopy(cycleOrder(cycle + 1), 0, faces, available, faces.length - available);
        }
        return faces;
    }

    int[] board(int level) {
        int side = side(level);
        int[] cards = new int[side * side];
        int playable = pairs(level) * 2;
        for (int i = 0; i < playable; i++) cards[i] = i / 2;
        shuffle(cards, playable, new Random(seed ^ (0x9e3779b97f4a7c15L * level)));
        if (playable < cards.length) {
            int center = cards.length / 2;
            System.arraycopy(cards, center, cards, center + 1, playable - center);
            cards[center] = HINT;
        }
        return cards;
    }

    private int[] cycleOrder(long cycle) {
        int[] order = permutation(cycle);
        if (cycle == 0) return order;
        int[] previous = permutation(cycle - 1);
        int[] previousPosition = new int[CATALOG_SIZE];
        for (int i = 0; i < previous.length; i++) previousPosition[previous[i]] = i;
        // the boundary lands four cards into an eight-pair round, after the three beginner rounds
        int overlap = BEGINNER_LEVELS * BEGINNER_PAIRS % ADVANCED_PAIRS;
        int protectedCount = overlap + ADVANCED_PAIRS;
        // keep the split round and both neighboring rounds free of adjacent repeats
        int next = protectedCount;
        for (int i = 0; i < protectedCount; i++) {
            int limit = CATALOG_SIZE - (i < overlap ? protectedCount : overlap);
            if (previousPosition[order[i]] < limit) continue;
            while (previousPosition[order[next]] >= limit) next++;
            swap(order, i, next++);
        }
        return order;
    }

    private int[] permutation(long cycle) {
        int[] order = new int[CATALOG_SIZE];
        for (int i = 0; i < order.length; i++) order[i] = i;
        shuffle(order, order.length, new Random(seed + 0x632be59bd9b4e019L * cycle));
        return order;
    }

    private static void shuffle(int[] items, int size, Random random) {
        for (int i = size - 1; i > 0; i--) swap(items, i, random.nextInt(i + 1));
    }

    private static void swap(int[] items, int left, int right) {
        int item = items[left];
        items[left] = items[right];
        items[right] = item;
    }
}
