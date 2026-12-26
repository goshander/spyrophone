package local.kids;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import java.util.Random;

public class Puzzle extends Activity {
    private final Random random = new Random();
    private int[] order;
    private int side = 2;
    private Bitmap[] pieces;
    private ImageView[] cells;
    private Bitmap source;
    private ImageView preview;
    private ImageView full;
    private LinearLayout grid;
    private Tile message;
    private Tile again;
    private Tile difficulty;
    private PuzzleDeck deck;
    private PuzzleDeck.Progress progress;
    private SharedPreferences preferences;
    private int picture;
    private int selected = -1;
    private boolean solved;
    private boolean hint;
    private boolean moved;
    private boolean active;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        preferences = getSharedPreferences("picture-puzzle", MODE_PRIVATE);
        progress = new PuzzleDeck.Progress(preferences.getInt("reached", 2));
        if (state != null) progress.restoreSide(state.getInt("side", progress.side()));
        else if (preferences.contains("board")) progress.restoreSide(preferences.getInt("side", progress.side()));
        side = progress.side();
        order = new int[side * side];
        pieces = new Bitmap[side * side];
        cells = new ImageView[side * side];
        deck = new PuzzleDeck(PuzzleArt.PICTURES.length, random, preferences.getString("deck", null), 32, 48);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(8, 4, 8, 4);
        root.setBackgroundColor(0xff171452);
        setContentView(root);
        Tile back = new Tile(this);
        back.setText("Назад");
        back.setTextSize(0, 17);
        back.setBackgroundResource(R.drawable.frame2);
        LinearLayout toolbar = new LinearLayout(this);
        root.addView(toolbar, new LinearLayout.LayoutParams(-1, 36));
        toolbar.addView(back, new LinearLayout.LayoutParams(0, -1, 1));
        difficulty = new Tile(this);
        difficulty.setTextSize(0, 15);
        difficulty.setBackgroundResource(R.drawable.frame2);
        toolbar.addView(difficulty, new LinearLayout.LayoutParams(0, -1, 1));
        difficulty.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                Sound.tap();
                changeDifficulty();
            }
        });
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) { Sound.tap(); finish(); }
        });
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(header, new LinearLayout.LayoutParams(-1, 38));
        message = new Tile(this);
        message.setFocusable(false);
        message.setTextSize(0, 16);
        message.setMaxLines(2);
        header.addView(message, new LinearLayout.LayoutParams(0, -1, 1));
        preview = new RoundedImage(this);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        preview.setPadding(3, 3, 3, 3);
        preview.setBackgroundColor(0xff5d5198);
        preview.setFocusable(true);
        preview.setContentDescription("Подсказка: показать целую картинку");
        header.addView(preview, new LinearLayout.LayoutParams(42, 38));
        preview.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                if (source == null || solved) return;
                Sound.tap();
                hint = !hint;
                paint();
            }
        });
        focus(preview);
        FrameLayout space = new FrameLayout(this);
        root.addView(space, new LinearLayout.LayoutParams(-1, 0, 1));
        Square square = new Square(this);
        FrameLayout.LayoutParams squareSize = new FrameLayout.LayoutParams(-1, -1, Gravity.CENTER);
        space.addView(square, squareSize);
        grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        square.addView(grid, new FrameLayout.LayoutParams(-1, -1));
        makeGrid();
        full = new RoundedImage(this, 7);
        full.setPadding(9, 9, 9, 9);
        full.setScaleType(ImageView.ScaleType.FIT_XY);
        full.setFocusable(true);
        full.setContentDescription("Целая картинка. Нажми, чтобы продолжить");
        full.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                Sound.tap();
                if (!hint) return;
                hint = false;
                paint();
            }
        });
        square.addView(full, new FrameLayout.LayoutParams(-1, -1));
        again = new Tile(this);
        again.setTextSize(0, 17);
        again.setBackgroundResource(R.drawable.frame2);
        root.addView(again, new LinearLayout.LayoutParams(-1, 36));
        again.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                Sound.tap();
                progress.next(solved);
                if (side != progress.side()) resizeGrid(progress.side());
                newPuzzle();
            }
        });
        int savedPicture = state == null ? preferences.getInt("picture", -1) : state.getInt("picture", -1);
        int[] savedOrder = state == null ? null : state.getIntArray("order");
        if (state == null && savedPicture == deck.current()) {
            String board = preferences.getString("board", "");
            if (board.length() == order.length) {
                savedOrder = new int[order.length];
                for (int i = 0; i < order.length; i++) savedOrder[i] = board.charAt(i) - 'A';
            }
        }
        if (savedPicture >= 0 && savedPicture < PuzzleArt.PICTURES.length && validOrder(savedOrder, side * side)) {
            picture = savedPicture;
            System.arraycopy(savedOrder, 0, order, 0, order.length);
            moved = state == null || state.getBoolean("moved", false);
            selected = state == null ? -1 : state.getInt("selected", -1);
            if (selected < -1 || selected >= order.length) selected = -1;
            solved = isSolved();
            hint = state != null && state.getBoolean("hint", false) && !solved;
            loadPicture();
            paint();
        } else newPuzzle();
    }

    private void makeGrid() {
        grid.removeAllViews();
        for (int r = 0; r < side; r++) {
            LinearLayout row = new LinearLayout(this);
            grid.addView(row, new LinearLayout.LayoutParams(-1, 0, 1));
            for (int c = 0; c < side; c++) {
                final int index = r * side + c;
                ImageView cell = new RoundedImage(this);
                cells[index] = cell;
                cell.setScaleType(ImageView.ScaleType.FIT_XY);
                cell.setFocusable(true);
                cell.setPadding(side >= 4 ? 1 : 2, side >= 4 ? 1 : 2, side >= 4 ? 1 : 2, side >= 4 ? 1 : 2);
                row.addView(cell, new LinearLayout.LayoutParams(0, -1, 1));
                cell.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View view) { choose(index); }
                });
                focus(cell);
            }
        }
    }

    private void changeDifficulty() {
        if (side == 2) {
            hint = !hint;
            paint();
            return;
        }
        progress.easier();
        resizeGrid(progress.side());
        shufflePieces();
        loadPicture();
        paint();
    }

    private void resizeGrid(int newSide) {
        for (ImageView cell : cells) cell.setImageDrawable(null);
        if (preview != null) preview.setImageDrawable(null);
        if (full != null) full.setImageDrawable(null);
        releaseImages();
        side = newSide;
        order = new int[side * side];
        pieces = new Bitmap[side * side];
        cells = new ImageView[side * side];
        makeGrid();
    }

    private void shufflePieces() {
        moved = false;
        selected = -1;
        solved = false;
        hint = false;
        for (int i = 0; i < order.length; i++) order[i] = i;
        if (side == 2) {
            int a = random.nextInt(order.length);
            int b = (a + 1 + random.nextInt(order.length - 1)) % order.length;
            order[a] = b;
            order[b] = a;
        } else {
            do {
                for (int i = order.length - 1; i > 0; i--) {
                    int j = random.nextInt(i + 1);
                    int temporary = order[i];
                    order[i] = order[j];
                    order[j] = temporary;
                }
            } while (isSolved());
        }
    }

    private void focus(View view) {
        view.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            public void onFocusChange(View item, boolean focused) {
                if (item == preview) item.setBackgroundColor(focused ? 0xffc7baff : 0xff5d5198);
                else paint();
            }
        });
    }

    private static boolean validOrder(int[] values, int count) {
        if (values == null || values.length != count) return false;
        boolean[] seen = new boolean[count];
        for (int value : values) {
            if (value < 0 || value >= count || seen[value]) return false;
            seen[value] = true;
        }
        return true;
    }

    private void newPuzzle() {
        selected = -1;
        solved = false;
        hint = false;
        picture = deck.next();
        preferences.edit().putString("deck", deck.save()).remove("board").remove("picture").apply();
        shufflePieces();
        loadPicture();
        paint();
    }

    private void loadPicture() {
        for (ImageView cell : cells) cell.setImageDrawable(null);
        preview.setImageDrawable(null);
        full.setImageDrawable(null);
        releaseImages();
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = false;
        options.inPreferredConfig = Bitmap.Config.RGB_565;
        source = BitmapFactory.decodeResource(getResources(), PuzzleArt.PICTURES[picture], options);
        if (source == null) return;
        int size = source.getWidth() / side;
        for (int i = 0; i < order.length; i++) {
            pieces[i] = Bitmap.createBitmap(source, (i % side) * size, (i / side) * size, size, size);
        }
        preview.setImageBitmap(source);
        full.setImageBitmap(source);
    }

    private void choose(int index) {
        if (!active || solved || hint || source == null) return;
        Sound.tap();
        if (selected < 0) selected = index;
        else if (selected == index) selected = -1;
        else {
            moved = true;
            int temporary = order[selected];
            order[selected] = order[index];
            order[index] = temporary;
            selected = -1;
            solved = isSolved();
            if (solved) {
                progress.solved();
                preferences.edit().putInt("reached", progress.reached()).apply();
                Sound.win();
            }
        }
        paint();
    }

    private boolean isSolved() {
        for (int i = 0; i < order.length; i++) if (order[i] != i) return false;
        return true;
    }

    private void paint() {
        if (message == null) return;
        if (preview != null) preview.setVisibility(solved ? View.INVISIBLE : View.VISIBLE);
        if (difficulty != null) {
            difficulty.setText(side == 2 ? (hint ? "Скрыть" : "Подсказка") : "Проще");
            difficulty.setEnabled(side > 2 || !solved);
            difficulty.setTextColor(!difficulty.isEnabled() ? 0xffc7baff : 0xffffffff);
            difficulty.setContentDescription(side == 2 ? (hint ? "Скрыть картинку" : "Показать картинку") : "Собрать эту картинку из меньшего числа частей, сохранив достижения");
        }
        message.setText(source == null ? "Выбери другую" : solved ? "Молодец!" : hint
                ? "Нажми на картинку" : selected >= 0 ? "Выбери второй" : "Собери " + side + "×" + side);
        if (again != null) again.setText(solved ? "Еще картинка" : "Другая картинка");
        for (int i = 0; i < order.length; i++) {
            if (cells[i] == null) continue;
            cells[i].setImageBitmap(pieces[order[i]]);
            cells[i].setBackgroundColor(i == selected ? 0xffffce46
                    : cells[i].isFocused() ? 0xffc7baff : 0xff171452);
            cells[i].setContentDescription("Кусочек " + (i + 1) + (i == selected ? ", выбран" : ""));
        }
        if (full != null) {
            full.setVisibility(solved || hint ? View.VISIBLE : View.GONE);
            full.setContentDescription(solved ? "Картинка собрана" : "Подсказка. Нажми, чтобы продолжить");
        }
        if (grid != null) grid.setVisibility(solved || hint ? View.INVISIBLE : View.VISIBLE);
    }

    @Override public void onBackPressed() {
        Sound.tap();
        if (hint) { hint = false; paint(); }
        else super.onBackPressed();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt("picture", picture);
        state.putInt("side", side);
        state.putIntArray("order", order.clone());
        state.putInt("selected", selected);
        state.putBoolean("hint", hint);
        state.putBoolean("moved", moved);
    }

    private void releaseImages() {
        for (int i = 0; i < pieces.length; i++) {
            if (pieces[i] != null) pieces[i].recycle();
            pieces[i] = null;
        }
        if (source != null) source.recycle();
        source = null;
    }

    @Override protected void onResume() {
        super.onResume();
        active = true;
        Sound.resume(this);
    }

    @Override protected void onPause() {
        active = false;
        SharedPreferences.Editor save = preferences.edit().putString("deck", deck.save());
        if (moved && !solved) {
            StringBuilder board = new StringBuilder(order.length);
            for (int value : order) board.append((char) ('A' + value));
            save.putInt("picture", picture).putInt("side", side).putString("board", board.toString());
        } else save.remove("board").remove("picture");
        save.apply();
        Sound.pause();
        super.onPause();
    }

    @Override protected void onDestroy() {
        for (ImageView cell : cells) if (cell != null) cell.setImageDrawable(null);
        if (preview != null) preview.setImageDrawable(null);
        if (full != null) full.setImageDrawable(null);
        releaseImages();
        super.onDestroy();
    }

    private static final class Square extends FrameLayout {
        Square(Context context) { super(context); }
        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            int side = Math.min(View.MeasureSpec.getSize(widthSpec), View.MeasureSpec.getSize(heightSpec));
            int exact = View.MeasureSpec.makeMeasureSpec(side, View.MeasureSpec.EXACTLY);
            super.onMeasure(exact, exact);
        }
    }
}
