package local.kids;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class Bonus extends Activity {
    private static final int WINS_PER_LEVEL = 3;
    private static final int COUNT_OPTIONS = 10;
    private static final int STARS_PER_ROW = 5;
    private static final String ANIMAL_DECK_KEY = "match-deck";
    private static final int GOLD = 0xffffce72;
    private static final int CREAM = 0xffffe8be;
    private final Random random = new Random();
    private final Handler handler = new Handler();
    private final ImageView[] medals = new ImageView[WINS_PER_LEVEL];
    private SharedPreferences progress;
    private String progressKey;
    private PuzzleDeck animalDeck;
    private LinearLayout sample;
    private LinearLayout choices;
    private Tile message;
    private View lastMistake;
    private int target;
    private int wins;
    private boolean counting;
    private boolean locked;
    private boolean active;
    private Runnable pending;
    private long remaining;
    private long due;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        counting = getIntent().getIntExtra("game", 6) == 7;
        progressKey = counting ? "count" : "match";
        progress = getPreferences(MODE_PRIVATE);
        wins = progress.getInt(progressKey, 0);
        if (!counting) {
            animalDeck = new PuzzleDeck(PuzzleArt.ANIMALS.length, random,
                    progress.getString(ANIMAL_DECK_KEY, null));
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(8, 6, 8, 8);
        root.setBackgroundDrawable(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xff241654, 0xff191849, 0xff30224f}));
        setContentView(root);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(top, new LinearLayout.LayoutParams(-1, 42));
        Tile back = new Tile(this);
        back.setText("Назад");
        back.setTextSize(0, 17);
        back.setBackgroundDrawable(buttonFrame(0xff514272, GOLD));
        top.addView(back, new LinearLayout.LayoutParams(84, -1));
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                Sound.tap();
                finish();
            }
        });
        top.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1));
        for (int i = 0; i < medals.length; i++) {
            medals[i] = star();
            top.addView(medals[i], new LinearLayout.LayoutParams(25, 25));
        }

        message = new Tile(this);
        message.setFocusable(false);
        message.setSingleLine();
        message.setTextSize(0, 18);
        message.setTextColor(CREAM);
        root.addView(message, new LinearLayout.LayoutParams(-1, 36));

        sample = new LinearLayout(this);
        sample.setGravity(Gravity.CENTER);
        root.addView(sample, new LinearLayout.LayoutParams(-1, 0, 4));

        choices = new LinearLayout(this);
        choices.setOrientation(LinearLayout.VERTICAL);
        choices.setPadding(0, 8, 0, 0);
        root.addView(choices, new LinearLayout.LayoutParams(-1, 0, 5));
        round();
    }

    private ImageView star() {
        ImageView star = new ImageView(this);
        star.setImageResource(R.drawable.gem3);
        star.setScaleType(ImageView.ScaleType.FIT_CENTER);
        star.setPadding(2, 2, 2, 2);
        return star;
    }

    private void updateMedals(int count) {
        for (int i = 0; i < medals.length; i++) medals[i].setAlpha(i < count ? 255 : 70);
    }

    private void round() {
        locked = false;
        lastMistake = null;
        sample.removeAllViews();
        choices.removeAllViews();
        updateMedals(wins % WINS_PER_LEVEL);
        message.setText(counting ? "Сколько звезд?" : "Найди пару");

        if (counting) {
            countRound();
        } else {
            animalRound();
        }
    }

    private void countRound() {
        int previous = progress.getInt(progressKey + "-last", -1);
        target = random.nextInt(COUNT_OPTIONS);
        if (target == previous) target = (target + 1 + random.nextInt(COUNT_OPTIONS - 1)) % COUNT_OPTIONS;
        progress.edit().putInt(progressKey + "-last", target).apply();
        addSampleStars(target + 1);

        ArrayList<Integer> order = new ArrayList<Integer>();
        for (int value = 0; value < COUNT_OPTIONS; value++) order.add(value);
        Collections.shuffle(order, random);
        LinearLayout row = addRow();
        for (int i = 0; i < order.size(); i++) {
            if (i == STARS_PER_ROW) row = addRow();
            int value = order.get(i);
            Tile number = new Tile(this);
            number.setTextSize(0, 25);
            number.setText(String.valueOf(value + 1));
            number.setSingleLine();
            addChoice(row, number, value, -1);
        }
    }

    private void animalRound() {
        target = animalDeck.next();
        if (active) Sound.prepareAnimal(target);
        progress.edit().putString(ANIMAL_DECK_KEY, animalDeck.save()).apply();
        AnimalPicture example = new AnimalPicture(target);
        example.setContentDescription("Образец. " + PuzzleArt.ANIMAL_NAMES[target]);
        example.setPadding(5, 5, 5, 5);
        sample.addView(example, new LinearLayout.LayoutParams(116, -1));

        int level = Math.min(3, wins / WINS_PER_LEVEL);
        int size = level == 0 ? 3 : 2 * (level + 1);
        ArrayList<Integer> available = new ArrayList<Integer>();
        for (int i = 0; i < PuzzleArt.ANIMALS.length; i++) {
            if (i != target) available.add(i);
        }
        Collections.shuffle(available, random);
        ArrayList<Integer> order = new ArrayList<Integer>(available.subList(0, size - 1));
        order.add(target);
        Collections.shuffle(order, random);

        int columns = level == 0 ? size : size / 2;
        LinearLayout row = addRow();
        for (int i = 0; i < order.size(); i++) {
            if (i == columns) row = addRow();
            int value = order.get(i);
            AnimalPicture option = new AnimalPicture(value);
            option.setContentDescription(PuzzleArt.ANIMAL_NAMES[value]);
            option.setPadding(4, 4, 4, 4);
            addChoice(row, option, value, level == 0 ? 72 : -1);
        }
    }

    private void addSampleStars(int count) {
        LinearLayout group = new LinearLayout(this);
        group.setOrientation(LinearLayout.VERTICAL);
        group.setGravity(Gravity.CENTER);
        group.setBackgroundDrawable(frame(0xff383065, GOLD));
        group.setContentDescription("Звезд " + count);
        group.setPadding(8, 6, 8, 6);
        sample.addView(group, new LinearLayout.LayoutParams(198, -1));
        addStars(group, Math.min(count, STARS_PER_ROW));
        if (count > STARS_PER_ROW) addStars(group, count - STARS_PER_ROW);
    }

    private void addStars(LinearLayout group, int count) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        group.addView(row, new LinearLayout.LayoutParams(-1, 0, 1));
        for (int i = 0; i < count; i++) row.addView(star(), new LinearLayout.LayoutParams(35, -1));
    }

    private LinearLayout addRow() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        choices.addView(row, new LinearLayout.LayoutParams(-1, 0, 1));
        return row;
    }

    private void addChoice(LinearLayout row, View option, final int value, int height) {
        option.setFocusable(true);
        option.setSoundEffectsEnabled(false);
        option.setBackgroundDrawable(buttonFrame(0xff48417a, GOLD));
        LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(0, height, 1);
        size.setMargins(4, 4, 4, 4);
        row.addView(option, size);
        option.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) { choose(view, value); }
        });
    }

    private GradientDrawable frame(int color, int edge) {
        GradientDrawable background = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{color | 0x101010, color, 0xff000000 | ((color & 0xfefefe) >> 1)});
        background.setCornerRadius(12);
        background.setStroke(2, edge);
        return background;
    }

    private StateListDrawable buttonFrame(int color, int edge) {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed}, frame(0xff8274b6, CREAM));
        states.addState(new int[]{android.R.attr.state_focused}, frame(0xff6b559d, CREAM));
        states.addState(new int[]{}, frame(color, edge));
        return states;
    }

    private class AnimalPicture extends View {
        private final BitmapShader picture;
        private final int width;
        private final int height;
        private final Paint brush = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final RectF bounds = new RectF();

        AnimalPicture(int index) {
            super(Bonus.this);
            BitmapDrawable art = (BitmapDrawable) getResources().getDrawable(PuzzleArt.ANIMALS[index]);
            width = art.getBitmap().getWidth();
            height = art.getBitmap().getHeight();
            picture = new BitmapShader(art.getBitmap(), Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            brush.setShader(picture);
        }

        @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            int innerWidth = Math.max(0, w - getPaddingLeft() - getPaddingRight());
            int innerHeight = Math.max(0, h - getPaddingTop() - getPaddingBottom());
            float scale = Math.min(innerWidth / (float) width, innerHeight / (float) height);
            float left = (w - width * scale) / 2;
            float top = (h - height * scale) / 2;
            bounds.set(left, top, left + width * scale, top + height * scale);
            Matrix matrix = new Matrix();
            matrix.setScale(scale, scale);
            matrix.postTranslate(left, top);
            picture.setLocalMatrix(matrix);
        }

        @Override protected void onDraw(Canvas canvas) {
            canvas.drawRoundRect(bounds, 8, 8, brush);
        }
    }

    private void choose(View option, int value) {
        if (!active) return;
        if (locked) {
            if (counting) Sound.tap();
            return;
        }
        if (lastMistake != null) lastMistake.setBackgroundDrawable(buttonFrame(0xff48417a, GOLD));
        if (value != target) {
            Sound.tap();
            option.setBackgroundDrawable(buttonFrame(0xff6e486c, 0xffe6a693));
            lastMistake = option;
            message.setText("Попробуй еще");
            return;
        }
        locked = true;
        if (counting) Sound.win();
        else Sound.animal(target);
        option.setBackgroundDrawable(buttonFrame(0xff397a67, 0xff9aefbf));
        wins++;
        progress.edit().putInt(progressKey, wins).apply();
        int medalsEarned = (wins - 1) % WINS_PER_LEVEL + 1;
        updateMedals(medalsEarned);
        message.setText(medalsEarned == WINS_PER_LEVEL ? "Отлично! ★" : "Верно! ★");
        remaining = 1200;
        pending = new Runnable() {
            public void run() {
                pending = null;
                round();
            }
        };
        schedule();
    }

    private void schedule() {
        due = SystemClock.uptimeMillis() + remaining;
        handler.postAtTime(pending, due);
    }

    @Override protected void onResume() {
        super.onResume();
        active = true;
        Sound.resume(this);
        if (!counting) Sound.prepareAnimal(target);
        if (pending != null) schedule();
    }

    @Override protected void onPause() {
        active = false;
        if (pending != null) {
            handler.removeCallbacks(pending);
            remaining = Math.max(0L, due - SystemClock.uptimeMillis());
        }
        Sound.pause();
        super.onPause();
    }

    @Override protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    @Override public void onBackPressed() {
        Sound.tap();
        super.onBackPressed();
    }
}
