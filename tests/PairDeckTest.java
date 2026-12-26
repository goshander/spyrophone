package local.kids;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public final class PairDeckTest {
    public static void main(String[] args) {
        require(PairDeck.side(1) == 3 && PairDeck.side(2) == 3 && PairDeck.side(3) == 3,
                "first three levels remain 3 by 3");
        require(PairDeck.side(4) == 4 && PairDeck.side(100) == 4, "later levels use 4 by 4");
        for (long seed = -128; seed < 128; seed++) {
            PairDeck deck = new PairDeck(seed);
            Set<Integer> cycle = new HashSet<Integer>();
            Set<Integer> previous = new HashSet<Integer>();
            for (int level = 1; level <= 120; level++) {
                int[] faces = deck.faces(level);
                int[] caps = new int[faces.length];
                Set<Integer> current = new HashSet<Integer>();
                require(faces.length == (level <= 3 ? 4 : 8), "number of pairs");
                for (int face : faces) {
                    require(face >= 0 && face < PairDeck.CATALOG_SIZE, "resource range");
                    require(current.add(face), "repeat within a level");
                    require(!previous.contains(face), "repeat across neighboring levels");
                    require(cycle.add(face), "repeat within a full shuffle cycle");
                    if (cycle.size() == PairDeck.CATALOG_SIZE) cycle.clear();
                }
                previous = current;

                int[] board = deck.board(level);
                require(board.length == PairDeck.side(level) * PairDeck.side(level), "board has every cell");
                for (int i = 0; i < board.length; i++) {
                    int face = board[i];
                    if (level <= 3 && i == 4) {
                        require(face == PairDeck.HINT, "center hint on beginner boards");
                    } else {
                        require(face >= 0 && face < caps.length, "valid playable cell");
                        caps[face]++;
                    }
                }
                for (int count : caps) require(count == 2, "each face appears exactly twice");
                PairDeck reopened = new PairDeck(seed);
                require(Arrays.equals(faces, reopened.faces(level)), "stable faces after reopening");
                require(Arrays.equals(board, reopened.board(level)), "stable positions after reopening");
            }
        }
        PairDeck deck = new PairDeck(7);
        require(deck.faces(Integer.MAX_VALUE).length == 8, "level offset does not overflow");
        System.out.println("PairDeckTest passed");
    }

    private static void require(boolean passed, String message) {
        if (!passed) throw new AssertionError(message);
    }
}
