package local.kids;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.view.View;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.ImageView;
import android.widget.LinearLayout;
import java.util.Random;

public class More extends Activity {
    private static final int INPUT_ALPHA = 155;
    private static final int WATCH_ALPHA = 48;
    private static final int WINS_PER_BOARD = 3;
    private static final int[] SEQUENCE_LENGTHS = {1, 2, 3, 2, 3, 4, 2, 3, 4, 5};
    private static final String WINS_KEY = "crystal-wins";
    private static final int[] GEMS = {
        R.drawable.gem0, R.drawable.gem1, R.drawable.gem2, R.drawable.gem3,
        R.drawable.gem4, R.drawable.gem5, R.drawable.gem6, R.drawable.gem7,
        R.drawable.gem8, R.drawable.gem9, R.drawable.gem10, R.drawable.gem11,
        R.drawable.gem12, R.drawable.gem13, R.drawable.gem14, R.drawable.gem15
    };
    private static final String[] GEM_NAMES = {
        "Красное сердце", "Синий алмаз", "Зеленый кристалл", "Желтая звезда",
        "Лунный серп", "Оранжевый треугольник", "Бирюзовая капля", "Розовый цветок",
        "Золотое солнце", "Красный восьмиугольник", "Голубая снежинка", "Зеленый клевер",
        "Фиолетовая бабочка", "Синий квадрат", "Янтарная молния", "Розовая корона"
    };
    private final Handler handler = new Handler();
    private final Random random = new Random();
    private final ImageView[] tiles = new ImageView[GEMS.length];
    private final int[] sequence = new int[SEQUENCE_LENGTHS[SEQUENCE_LENGTHS.length - 1]];
    private Tile message;
    private LinearLayout board;
    private Butterfly butterfly;
    private Tile replay;
    private int boardSize;
    private int wins;
    private int length;
    private int step;
    private int showing;
    private boolean locked;
    private boolean active;
    private boolean destroyed;
    private Runnable pending;
    private long remaining;
    private long due;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(8, 4, 8, 4);
        root.setBackgroundColor(0xff171452);
        setContentView(root);
        Tile back = new Tile(this);
        back.setText("Назад");
        back.setBackgroundResource(R.drawable.frame2);
        root.addView(back, new LinearLayout.LayoutParams(-1, 44));
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) { Sound.tap(); finish(); }
        });
        boolean catchGame = getIntent().getIntExtra("game", 2) == 2;
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(header, new LinearLayout.LayoutParams(-1, catchGame ? 44 : 52));
        message = new Tile(this);
        message.setFocusable(false);
        message.setTextSize(0, 17);
        message.setTextColor(0xffffedbc);
        header.addView(message, new LinearLayout.LayoutParams(0, -1, 1));
        if (catchGame) {
            butterfly = new Butterfly(this, message);
            LinearLayout.LayoutParams meadow = new LinearLayout.LayoutParams(224, 224);
            meadow.gravity = Gravity.CENTER_HORIZONTAL;
            root.addView(butterfly, meadow);
            return;
        }

        replay = new Tile(this);
        replay.setText("Подсказка");
        replay.setContentDescription("Показать еще раз");
        replay.setTextSize(0, 15);
        replay.jewel(0xff5634aa);
        replay.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                if (active && !locked) {
                    Sound.tap();
                    showSequence();
                }
            }
        });
        header.addView(replay, new LinearLayout.LayoutParams(94, 40));
        board = new LinearLayout(this);
        board.setOrientation(LinearLayout.VERTICAL);
        root.addView(board, new LinearLayout.LayoutParams(-1, 0, 1));
        wins = Math.max(0, Math.min(SEQUENCE_LENGTHS.length - 1,
                getPreferences(MODE_PRIVATE).getInt(WINS_KEY, 0)));
        newSequence();
    }

    private void buildBoard(int side) {
        boardSize = side;
        board.removeAllViews();
        int padding = side == 2 ? 8 : 3;
        for (int r = 0; r < side; r++) {
            LinearLayout row = new LinearLayout(this);
            board.addView(row, new LinearLayout.LayoutParams(-1, 0, 1));
            for (int c = 0; c < side; c++) {
                final int index = r * side + c;
                ImageView tile = tiles[index] = new ImageView(this);
                tile.setSoundEffectsEnabled(false);
                tile.setImageResource(GEMS[index]);
                tile.setContentDescription(GEM_NAMES[index]);
                tile.setPadding(padding, padding, padding, padding);
                tile.setFocusable(true);
                LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(0, -1, 1);
                size.setMargins(3, 3, 3, 3);
                row.addView(tile, size);
                tile.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View view) { repeat(index); }
                });
                tile.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                    public void onFocusChange(View view, boolean focused) {
                        if (focused && !locked) pulse(view);
                    }
                });
            }
        }
    }

    private void pulse(View view) {
        ScaleAnimation pulse = new ScaleAnimation(.8f, 1, .8f, 1,
                Animation.RELATIVE_TO_SELF, .5f, Animation.RELATIVE_TO_SELF, .5f);
        pulse.setDuration(240);
        view.startAnimation(pulse);
    }

    private void newSequence() {
        int side = Math.min(4, 2 + wins / WINS_PER_BOARD);
        if (boardSize != side) buildBoard(side);
        int cells = side * side;
        length = SEQUENCE_LENGTHS[wins];
        for (int i = 0; i < length; i++) {
            int value = random.nextInt(i == 0 ? cells : cells - 1);
            if (i > 0 && value >= sequence[i - 1]) value++;
            sequence[i] = value;
        }
        showSequence();
    }

    private void showSequence() {
        locked = true;
        step = 0;
        showing = 0;
        dim(WATCH_ALPHA);
        replay.setVisibility(View.INVISIBLE);
        message.setText("Смотри!");
        later(new Runnable() { public void run() { flash(); } }, 650);
    }

    private void dim(int alpha) {
        for (int i = 0; i < boardSize * boardSize; i++) {
            ImageView tile = tiles[i];
            tile.setAlpha(alpha);
            tile.setBackgroundDrawable(null);
        }
    }

    private void glow(ImageView tile) {
        GradientDrawable halo = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xfffffee7, 0xffffc452, 0x00ffca72});
        halo.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        halo.setGradientRadius(Math.max(1f, Math.min(tile.getWidth(), tile.getHeight()) / 2f));
        tile.setAlpha(255);
        tile.setBackgroundDrawable(halo);
        pulse(tile);
    }

    private void flash() {
        ImageView tile = tiles[sequence[showing]];
        glow(tile);
        message.setText("Смотри " + (showing + 1) + " из " + length);
        Sound.note(sequence[showing]);
        later(new Runnable() {
            public void run() {
                dim(WATCH_ALPHA);
                showing++;
                if (showing < length) {
                    later(new Runnable() { public void run() { flash(); } }, 400);
                } else {
                    later(new Runnable() {
                        public void run() {
                            locked = false;
                            dim(INPUT_ALPHA);
                            message.setText("Повтори!");
                            replay.setVisibility(View.VISIBLE);
                        }
                    }, 450);
                }
            }
        }, 850);
    }

    private void repeat(int index) {
        if (!active) return;
        if (locked) {
            Sound.tap();
            return;
        }
        dim(INPUT_ALPHA);
        glow(tiles[index]);
        Sound.note(index);
        if (index != sequence[step]) {
            replay.setVisibility(View.INVISIBLE);
            message.setText("Еще раз!");
            locked = true;
            later(new Runnable() { public void run() { showSequence(); } }, 750);
            return;
        }
        step++;
        if (step < length) {
            message.setText("Дальше!");
            later(new Runnable() { public void run() { dim(INPUT_ALPHA); } }, 450);
            return;
        }
        locked = true;
        replay.setVisibility(View.INVISIBLE);
        message.setText("Молодец!");
        if (wins < SEQUENCE_LENGTHS.length - 1) {
            wins++;
            getPreferences(MODE_PRIVATE).edit().putInt(WINS_KEY, wins).apply();
        }
        later(new Runnable() {
            public void run() {
                Sound.win();
                dim(WATCH_ALPHA);
                later(new Runnable() { public void run() { newSequence(); } }, 930);
            }
        }, 470);
    }

    private void later(final Runnable action, long delay) {
        if (pending != null) handler.removeCallbacks(pending);
        pending = new Runnable() {
            public void run() {
                pending = null;
                if (!destroyed) action.run();
            }
        };
        remaining = delay;
        if (active) schedule();
    }

    private void schedule() {
        due = SystemClock.uptimeMillis() + remaining;
        handler.postAtTime(pending, due);
    }

    @Override protected void onResume() {
        super.onResume();
        active = true;
        Sound.resume(this);
        if (butterfly != null) butterfly.start();
        if (pending != null) schedule();
    }

    @Override protected void onPause() {
        active = false;
        if (butterfly != null) butterfly.stop();
        if (pending != null) {
            handler.removeCallbacks(pending);
            remaining = Math.max(0L, due - SystemClock.uptimeMillis());
        }
        Sound.pause();
        super.onPause();
    }

    @Override protected void onDestroy() {
        destroyed = true;
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    @Override public void onBackPressed() {
        Sound.tap();
        super.onBackPressed();
    }
}
