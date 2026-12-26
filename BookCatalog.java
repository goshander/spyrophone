package local.kids;

final class BookCatalog {
    static final int PAGE_SIZE = 12;
    // keep the saved [sheet] number stable when inserting new favorites in the album
    static final int[] ORDER = {
        40, 41, 42, 43, 44, 45, 32, 33, 34, 35, 46, 47,
        0, 1, 2, 3, 4, 5, 6, 7, 36, 37, 38, 39,
        8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19,
        20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31
    };
    static final int[] PICTURES = {
        R.drawable.line0, R.drawable.line1, R.drawable.line2, R.drawable.line3,
        R.drawable.line4, R.drawable.line5, R.drawable.line6, R.drawable.line7,
        R.drawable.line8, R.drawable.line9, R.drawable.line10, R.drawable.line11,
        R.drawable.line12, R.drawable.line13, R.drawable.line14, R.drawable.line15,
        R.drawable.line16, R.drawable.line17, R.drawable.line18, R.drawable.line19,
        R.drawable.line20, R.drawable.line21, R.drawable.line22, R.drawable.line23,
        R.drawable.line24, R.drawable.line25, R.drawable.line26, R.drawable.line27,
        R.drawable.line28, R.drawable.line29, R.drawable.line30, R.drawable.line31,
        R.drawable.line32, R.drawable.line33, R.drawable.line34, R.drawable.line35,
        R.drawable.line36, R.drawable.line37, R.drawable.line38, R.drawable.line39,
        R.drawable.line40, R.drawable.line41, R.drawable.line42, R.drawable.line43,
        R.drawable.line44, R.drawable.line45, R.drawable.line46, R.drawable.line47
    };

    static int indexOf(int picture) {
        for (int i = 0; i < ORDER.length; i++) if (ORDER[i] == picture) return i;
        return 0;
    }

    static int next(int picture) {
        return ORDER[(indexOf(picture) + 1) % ORDER.length];
    }
}
