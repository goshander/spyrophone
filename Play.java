package local.kids;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.ImageView;
import android.widget.LinearLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class Play extends Activity {
    private static final int COLOR_SIDE = 5;
    private static final int COLOR_GOAL = 5;
    private static final String HINT_LABEL = "Подсказка. Показать все пары";
    private static final int[] PAIR_DRAWABLES = {
            R.drawable.pair0, R.drawable.pair1, R.drawable.pair2, R.drawable.pair3,
            R.drawable.pair4, R.drawable.pair5, R.drawable.pair6, R.drawable.pair7,
            R.drawable.pair8, R.drawable.pair9, R.drawable.pair10, R.drawable.pair11,
            R.drawable.pair12, R.drawable.pair13, R.drawable.pair14, R.drawable.pair15,
            R.drawable.pair16, R.drawable.pair17, R.drawable.pair18, R.drawable.pair19,
            R.drawable.pair20, R.drawable.pair21, R.drawable.pair22, R.drawable.pair23,
            R.drawable.pair24, R.drawable.pair25, R.drawable.pair26, R.drawable.pair27,
            R.drawable.pair28, R.drawable.pair29, R.drawable.pair30, R.drawable.pair31,
            R.drawable.pair32, R.drawable.pair33, R.drawable.pair34, R.drawable.pair35,
            R.drawable.pair36, R.drawable.pair37, R.drawable.pair38, R.drawable.pair39,
            R.drawable.pair40, R.drawable.pair41, R.drawable.pair42, R.drawable.pair43,
            R.drawable.pair44, R.drawable.pair45, R.drawable.pair46, R.drawable.pair47
    };
    private static final String[] PAIR_NAMES = {
            "Яблоко", "Морковка", "Виноград", "Арбуз",
            "Лимон", "Клубника", "Брокколи", "Апельсин",
            "Чашка", "Бутылка", "Сыр", "Кекс",
            "Мороженое", "Крендель", "Фруктовый лед", "Банан",
            "Пожарная машина", "Парусник", "Самолет", "Трактор",
            "Ракета", "Велосипед", "Экскаватор", "Подводная лодка",
            "Барабан", "Гитара", "Фотоаппарат", "Зонтик",
            "Сапог", "Замок", "Воздушный змей", "Грузовик",
            "Бабочка", "Тигренок", "Лягушка", "Осьминог",
            "Пингвин", "Краб", "Цыпленок", "Кит",
            "Лисенок", "Ежик", "Черепаха", "Улитка",
            "Божья коровка", "Попугай", "Слоненок", "Сова"
    };
    private final Handler handler = new Handler();
    private final Random random = new Random();
    private final int[] paints = {R.drawable.paint0, R.drawable.paint1, R.drawable.paint2,
            R.drawable.paint3, R.drawable.paint4, R.drawable.paint5};
    private final String[] names = {"Красный", "Синий", "Зеленый", "Желтый", "Фиолетовый", "Оранжевый"};
    private final ImageView[] stars = new ImageView[4];
    private final ImageView[] colorTiles = new ImageView[COLOR_SIDE * COLOR_SIDE];
    private final ImageView[] colorStars = new ImageView[COLOR_GOAL];
    private Bitmap[] faces;
    private ImageView[] cards;
    private int[] faceIds;
    private int[] values;
    private boolean[] matched;
    private PairDeck pairDeck;
    private ImageView headerHint;
    private Tile pairCount;
    private int level;
    private int colorsFound;
    private SharedPreferences progress;
    private Tile levelLabel;
    private LinearLayout board;
    private Tile message;
    private ImageView sample;
    private int first = -1;
    private int pairs;
    private int target = -1;
    private boolean preview;
    private boolean locked;
    private boolean active;
    private Runnable pending;
    private long remaining;
    private long due;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        boolean colors = getIntent().getIntExtra("game", 0) == 1;
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(8, 4, 8, 4);
        root.setBackgroundColor(0xff171452);
        setContentView(root);
        Tile back = new Tile(this);
        back.setText("Назад");
        back.setBackgroundResource(R.drawable.frame2);
        back.setSoundEffectsEnabled(false);
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) { Sound.tap(); finish(); }
        });
        root.addView(back, new LinearLayout.LayoutParams(-1, 44));
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(header, new LinearLayout.LayoutParams(-1, colors ? 68 : 40));
        message = new Tile(this);
        message.setTextColor(0xffffedbc);
        message.setFocusable(false);
        message.setTextSize(0, 17);
        board = new LinearLayout(this);
        board.setOrientation(LinearLayout.VERTICAL);
        root.addView(board, new LinearLayout.LayoutParams(-1, 0, 1));
        if (colors) {
            LinearLayout status = new LinearLayout(this);
            status.setOrientation(LinearLayout.VERTICAL);
            status.setGravity(Gravity.CENTER);
            header.addView(status, new LinearLayout.LayoutParams(0, -1, 1));
            status.addView(message, new LinearLayout.LayoutParams(-1, 25));
            LinearLayout meter = new LinearLayout(this);
            meter.setGravity(Gravity.CENTER);
            status.addView(meter, new LinearLayout.LayoutParams(-1, 22));
            for (int i = 0; i < colorStars.length; i++) {
                ImageView star = colorStars[i] = new ImageView(this);
                star.setImageResource(R.drawable.gem3);
                star.setPadding(2, 1, 2, 1);
                meter.addView(star, new LinearLayout.LayoutParams(22, 22));
            }
            sample = new ImageView(this);
            sample.setPadding(4, 4, 4, 4);
            frame(sample, true);
            sample.setFocusable(true);
            sample.setSoundEffectsEnabled(false);
            sample.setOnClickListener(new View.OnClickListener() {
                public void onClick(View view) {
                    if (!active) return;
                    Sound.tap();
                    pulse(view);
                    if (!locked) {
                        for (ImageView tile : colorTiles) {
                            if (Integer.valueOf(target).equals(tile.getTag())) pulse(tile);
                        }
                    }
                }
            });
            header.addView(sample, new LinearLayout.LayoutParams(74, 62));
            colorRound();
        } else {
            header.addView(message, new LinearLayout.LayoutParams(0, -1, 1));
            progress = getPreferences(MODE_PRIVATE);
            level = Math.max(1, progress.getInt("level", 1));
            long seed = progress.getLong("seed", random.nextLong());
            if (!progress.contains("seed")) progress.edit().putLong("seed", seed).apply();
            pairDeck = new PairDeck(seed);
            levelLabel = new Tile(this);
            levelLabel.setFocusable(false);
            levelLabel.setTextSize(0, 13);
            levelLabel.setSingleLine(true);
            header.addView(levelLabel, new LinearLayout.LayoutParams(50, -1));
            message.setTextSize(0, 15);
            message.setSingleLine(true);
            for (int i = 0; i < stars.length; i++) {
                stars[i] = new ImageView(this);
                stars[i].setImageResource(R.drawable.gem3);
                stars[i].setPadding(1, 1, 1, 1);
                header.addView(stars[i], new LinearLayout.LayoutParams(18, 21));
            }
            pairCount = new Tile(this);
            pairCount.setFocusable(false);
            pairCount.setTextSize(0, 16);
            pairCount.setSingleLine(true);
            header.addView(pairCount, new LinearLayout.LayoutParams(34, -1));
            headerHint = new RoundedImage(this, 10);
            bindHint(headerHint);
            header.addView(headerHint, new LinearLayout.LayoutParams(42, -1));
            pairRound();
        }
    }

    private void frame(ImageView image, boolean highlight) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xfffff8e6);
        bg.setCornerRadius(15);
        bg.setStroke(highlight ? 4 : 2, highlight ? 0xffffc345 : 0xffb7a5ed);
        image.setBackgroundDrawable(bg);
    }

    private void pulse(View view) {
        ScaleAnimation pulse = new ScaleAnimation(.8f, 1, .8f, 1,
                Animation.RELATIVE_TO_SELF, .5f, Animation.RELATIVE_TO_SELF, .5f);
        pulse.setDuration(230);
        view.startAnimation(pulse);
    }

    private ImageView tile(LinearLayout row, int margin) {
        return tile(row, margin, new RoundedImage(this));
    }

    private ImageView tile(LinearLayout row, int margin, ImageView button) {
        button.setFocusable(true);
        button.setSoundEffectsEnabled(false);
        button.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            public void onFocusChange(View view, boolean focused) {
                if (focused) pulse(view);
            }
        });
        LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(0, -1, 1);
        size.setMargins(margin, margin, margin, margin);
        row.addView(button, size);
        return button;
    }

    private LinearLayout row() {
        LinearLayout row = new LinearLayout(this);
        board.addView(row, new LinearLayout.LayoutParams(-1, 0, 1));
        return row;
    }

    private void loadFaces() {
        faceIds = pairDeck.faces(level);
        faces = new Bitmap[faceIds.length];
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = false;
        for (int i = 0; i < faces.length; i++) {
            faces[i] = BitmapFactory.decodeResource(getResources(), PAIR_DRAWABLES[faceIds[i]], options);
        }
    }

    private void releaseFaces() {
        if (cards != null) for (ImageView card : cards) card.setImageDrawable(null);
        if (faces != null) for (Bitmap face : faces) if (face != null) face.recycle();
        cards = null;
        faces = null;
    }

    private void bindHint(ImageView hint) {
        hint.setPadding(6, 6, 6, 6);
        hint.setImageResource(R.drawable.gem3);
        hint.setContentDescription(HINT_LABEL);
        hint.setFocusable(true);
        hint.setSoundEffectsEnabled(false);
        hint.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                if (!active) return;
                Sound.tap();
                if (pairs == faces.length) return;
                pulse(view);
                peek();
            }
        });
    }

    private void pairRound() {
        board.removeAllViews();
        releaseFaces();
        loadFaces();
        levelLabel.setText(level < 1000 ? "Ур. " + level : "999+");
        levelLabel.setContentDescription("Уровень " + level);
        first = -1;
        pairs = 0;
        locked = false;
        int side = PairDeck.side(level);
        boolean advanced = side == 4;
        headerHint.setVisibility(advanced ? View.VISIBLE : View.GONE);
        pairCount.setVisibility(advanced ? View.VISIBLE : View.GONE);
        updatePairCount();
        for (ImageView star : stars) {
            star.clearAnimation();
            star.setAlpha(60);
            star.setVisibility(advanced ? View.GONE : View.VISIBLE);
        }
        values = pairDeck.board(level);
        cards = new ImageView[values.length];
        matched = new boolean[values.length];
        for (int r = 0; r < side; r++) {
            LinearLayout row = row();
            for (int c = 0; c < side; c++) {
                final int index = r * side + c;
                ImageView card = cards[index] = tile(row, 3, new RoundedImage(this, 10));
                if (values[index] == PairDeck.HINT) {
                    bindHint(card);
                    continue;
                }
                card.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View view) { reveal(index); }
                });
            }
        }
        peek();
    }

    private void updatePairCount() {
        pairCount.setText(pairs + "/" + faces.length);
        pairCount.setContentDescription("Найдено пар " + pairs + " из " + faces.length);
    }

    private void peek() {
        if (pending != null) handler.removeCallbacks(pending);
        preview = true;
        locked = false;
        message.setText("Запомни!");
        for (int i = 0; i < cards.length; i++) {
            if (values[i] != PairDeck.HINT && !matched[i]) show(i);
        }
        later(new Runnable() { public void run() { closePreview(); } }, 2400);
    }

    private void closePreview() {
        preview = false;
        message.setText(first < 0 ? "Ищи пару" : "Где пара?");
        for (int i = 0; i < cards.length; i++) {
            if (values[i] != PairDeck.HINT && !matched[i] && first != i) hide(i);
        }
    }

    private void hide(int index) {
        cards[index].setBackgroundDrawable(null);
        cards[index].setPadding(0, 0, 0, 0);
        cards[index].setImageResource(R.drawable.card0);
        cards[index].setContentDescription("Карточка " + (index + 1));
    }

    private void show(int index) {
        ImageView card = cards[index];
        frame(card, matched[index]);
        card.setPadding(4, 4, 4, 4);
        card.setImageBitmap(faces[values[index]]);
        String name = PAIR_NAMES[faceIds[values[index]]];
        card.setContentDescription(matched[index] ? "Пара. " + name : name);
    }

    private void reveal(final int index) {
        if (!active) return;
        if (locked || matched[index] || first == index) {
            Sound.tap();
            return;
        }
        if (preview) {
            handler.removeCallbacks(pending);
            pending = null;
            closePreview();
        }
        show(index);
        pulse(cards[index]);
        if (first < 0) {
            Sound.tap();
            first = index;
            message.setText("Где пара?");
            return;
        }
        final int previous = first;
        first = -1;
        if (values[previous] == values[index]) {
            matched[previous] = matched[index] = true;
            show(previous);
            show(index);
            pulse(cards[previous]);
            if (faces.length == stars.length) {
                stars[pairs].setAlpha(255);
                pulse(stars[pairs]);
            }
            pairs++;
            updatePairCount();
            Sound.win();
            message.setText(pairs == faces.length ? "Все пары!" : "Есть пара!");
            if (pairs == faces.length) {
                locked = true;
                if (level < Integer.MAX_VALUE) level++;
                progress.edit().putInt("level", level).apply();
                later(new Runnable() { public void run() { pairRound(); } }, 1900);
            }
        } else {
            Sound.tap();
            locked = true;
            message.setText("Еще раз!");
            later(new Runnable() {
                public void run() {
                    hide(previous);
                    hide(index);
                    locked = false;
                    message.setText("Ищи пару");
                }
            }, 1100);
        }
    }

    private void colorRound() {
        board.removeAllViews();
        locked = false;
        colorsFound = 0;
        int next = random.nextInt(target < 0 ? paints.length : paints.length - 1);
        if (target >= 0 && next >= target) next++;
        target = next;
        message.setText("Найди такие");
        for (ImageView star : colorStars) {
            star.clearAnimation();
            star.setAlpha(55);
        }
        sample.setImageResource(paints[target]);
        updateColorHint();
        pulse(sample);
        ArrayList<Integer> order = new ArrayList<Integer>();
        for (int value = 0; value < paints.length; value++) {
            int copies = COLOR_GOAL - (value == target ? 0 : 1);
            for (int i = 0; i < copies; i++) order.add(Integer.valueOf(value));
        }
        Collections.shuffle(order, random);
        for (int r = 0; r < COLOR_SIDE; r++) {
            LinearLayout row = row();
            for (int c = 0; c < COLOR_SIDE; c++) {
                int index = r * COLOR_SIDE + c;
                int value = order.get(index).intValue();
                ImageView button = colorTiles[index] = tile(row, 2);
                frame(button, false);
                button.setPadding(3, 3, 3, 3);
                button.setImageResource(paints[value]);
                button.setContentDescription(names[value]);
                button.setTag(Integer.valueOf(value));
                button.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View view) {
                        pickColor((ImageView) view);
                    }
                });
            }
        }
    }

    private void updateColorHint() {
        sample.setContentDescription("Подсказка. " + names[target] + ". Найдено "
                + colorsFound + " из " + COLOR_GOAL);
    }

    private void pickColor(ImageView button) {
        if (!active) return;
        pulse(button);
        if (locked || !Integer.valueOf(target).equals(button.getTag())) {
            Sound.tap();
            if (!locked && button.getTag() != null) pulse(sample);
            return;
        }
        button.setTag(null);
        button.setImageResource(R.drawable.gem3);
        button.setPadding(6, 6, 6, 6);
        button.setContentDescription("Звезда найдена");
        frame(button, true);
        ImageView star = colorStars[colorsFound++];
        star.setAlpha(255);
        pulse(star);
        updateColorHint();
        locked = colorsFound == COLOR_GOAL;
        message.setText(locked ? "Все звезды!" : "Найди еще");
        Sound.win();
        if (locked) later(new Runnable() { public void run() { colorRound(); } }, 1700);
    }

    private void later(final Runnable action, long delay) {
        pending = new Runnable() {
            public void run() {
                pending = null;
                action.run();
            }
        };
        remaining = delay;
        if (active) schedule();
    }

    private void schedule() {
        due = SystemClock.uptimeMillis() + remaining;
        handler.postAtTime(pending, due);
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

    @Override protected void onResume() {
        super.onResume();
        active = true;
        Sound.resume(this);
        if (pending != null) schedule();
    }

    @Override public void onBackPressed() {
        Sound.tap();
        super.onBackPressed();
    }

    @Override protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (sample == null) releaseFaces();
        super.onDestroy();
    }
}
