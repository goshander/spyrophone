package local.kids;

import java.util.Random;

final class PuzzleDeck {
    private final int count;
    private final Random random;
    private int[] order;
    private int cursor;
    private int last = -1;

    PuzzleDeck(int count, Random random, String saved) {
        this(count, random, saved, new int[0]);
    }

    PuzzleDeck(int count, Random random, String saved, int... featured) {
        if (count < 1 || random == null) throw new IllegalArgumentException();
        this.count = count;
        this.random = random;
        if (!restore(saved)) {
            shuffle();
            promote(0, 0);
            for (int i = 0; i < featured.length; i++) promote(i + 1, featured[i]);
        }
    }

    private void promote(int start, int picture) {
        for (int i = start; i < count; i++) {
            if (order[i] == picture) { swap(start, i); return; }
        }
    }

    int current() { return last; }

    int next() {
        if (cursor == count) shuffle();
        last = order[cursor++];
        return last;
    }

    String save() {
        StringBuilder text = new StringBuilder();
        text.append(count).append(':').append(cursor).append(':').append(last);
        for (int value : order) text.append(':').append(value);
        return text.toString();
    }

    private void shuffle() {
        order = new int[count];
        for (int i = 0; i < count; i++) order[i] = i;
        for (int i = count - 1; i > 0; i--) swap(i, random.nextInt(i + 1));
        if (count > 1 && order[0] == last) swap(0, 1 + random.nextInt(count - 1));
        cursor = 0;
    }

    private void swap(int a, int b) {
        int value = order[a];
        order[a] = order[b];
        order[b] = value;
    }

    private boolean restore(String saved) {
        if (saved == null) return false;
        try {
            String[] parts = saved.split(":");
            int oldSize = Integer.parseInt(parts[0]);
            if (oldSize < 1 || oldSize > count || parts.length != oldSize + 3) return false;
            int position = Integer.parseInt(parts[1]);
            int previous = Integer.parseInt(parts[2]);
            if (position < 0 || position > oldSize || previous < -1 || previous >= oldSize) return false;
            int[] restored = new int[count];
            boolean[] seen = new boolean[count];
            for (int i = 0; i < oldSize; i++) {
                int value = Integer.parseInt(parts[i + 3]);
                if (value < 0 || value >= oldSize || seen[value]) return false;
                seen[value] = true;
                restored[i] = value;
            }
            if (position == 0 ? previous != -1 : previous != restored[position - 1]) return false;
            order = restored;
            cursor = position;
            last = previous;
            // insert new entries only among the remaining unseen pictures
            for (int i = oldSize; i < count; i++) {
                order[i] = i;
                swap(i, cursor + random.nextInt(i - cursor + 1));
            }
            return true;
        } catch (NumberFormatException ignored) {
            return false;
        }
    }
    static final class Progress {
        private int reached;
        private int side;

        Progress(int savedReached) {
            reached = clamp(savedReached);
            side = reached;
        }

        int side() { return side; }
        int reached() { return reached; }
        void restoreSide(int savedSide) { side = Math.min(reached, clamp(savedSide)); }
        void solved() { reached = Math.max(reached, Math.min(5, side + 1)); }
        void next(boolean completed) { if (completed) side = Math.min(5, side + 1); }
        void easier() { side = Math.max(2, side - 1); }
        private static int clamp(int value) { return Math.max(2, Math.min(5, value)); }
    }

}
