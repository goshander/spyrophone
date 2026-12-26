package local.kids;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.ImageView;
import android.widget.LinearLayout;

public final class Instruments extends Activity {
    private static final int COLUMNS = 2;
    private static final int ROWS = 3;
    private static final int PER_PAGE = COLUMNS * ROWS;
    private static final int SWIPE_DISTANCE = 38;
    private static final int IVORY = 0xfffff7e5;
    private static final int INK = 0xff32214e;
    private static final int GOLD = 0xffffcf76;
    private static final int[] ART = {
            R.drawable.instrument0, R.drawable.instrument1, R.drawable.instrument2,
            R.drawable.instrument3, R.drawable.instrument4, R.drawable.instrument5,
            R.drawable.instrument6, R.drawable.instrument7, R.drawable.instrument8,
            R.drawable.instrument9, R.drawable.instrument10, R.drawable.instrument11,
            R.drawable.instrument12, R.drawable.instrument13, R.drawable.instrument14,
            R.drawable.instrument15, R.drawable.instrument16, R.drawable.instrument17,
            R.drawable.instrument18, R.drawable.instrument19, R.drawable.instrument20,
            R.drawable.instrument21, R.drawable.instrument22, R.drawable.instrument23
    };
    private static final String[] NAMES = {
            "Пианино", "Гитара", "Скрипка", "Барабан", "Труба", "Флейта",
            "Саксофон", "Арфа", "Бубен", "Ксилофон", "Балалайка", "Гармошка",
            "Треугольник", "Маракасы", "Колокольчик", "Тарелки", "Кастаньеты", "Бонго",
            "Виолончель", "Тромбон", "Кларнет", "Волынка", "Орган", "Банджо"
    };
    private static final int PAGES = ART.length / PER_PAGE;
    private final int[] boardLocation = new int[2];
    private LinearLayout board;
    private Tile previous;
    private Tile next;
    private PageIndicator indicator;
    private int page;
    private float downX;
    private float downY;
    private boolean maySwipe;
    private boolean swiping;
    private boolean active;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) page = Math.max(0, Math.min(PAGES - 1, state.getInt("page", 0)));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(7, 5, 7, 6);
        root.setBackgroundDrawable(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xff24164c, 0xff171944, 0xff372153}));
        setContentView(root);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(header, new LinearLayout.LayoutParams(-1, 39));
        Tile back = control("Назад", "Назад", 16);
        header.addView(back, new LinearLayout.LayoutParams(78, -1));
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) { onBackPressed(); }
        });
        Tile title = new Tile(this);
        title.setText("Музыка");
        title.setTextColor(GOLD);
        title.setTextSize(0, 22);
        title.setFocusable(false);
        header.addView(title, new LinearLayout.LayoutParams(0, -1, 1));

        board = new LinearLayout(this);
        board.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams boardSize = new LinearLayout.LayoutParams(-1, 0, 1);
        boardSize.setMargins(0, 3, 0, 3);
        root.addView(board, boardSize);

        LinearLayout footer = new LinearLayout(this);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(footer, new LinearLayout.LayoutParams(-1, 36));
        previous = new PageArrow(-1, "Предыдущая страница");
        next = new PageArrow(1, "Следующая страница");
        previous.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) { changePage(-1); }
        });
        next.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) { changePage(1); }
        });
        indicator = new PageIndicator();
        footer.addView(previous, new LinearLayout.LayoutParams(57, -1));
        footer.addView(indicator, new LinearLayout.LayoutParams(0, -1, 1));
        footer.addView(next, new LinearLayout.LayoutParams(57, -1));
        renderPage();
    }

    private Tile control(String label, String description, int size) {
        Tile button = new Tile(this);
        button.setText(label);
        button.setContentDescription(description);
        button.setTextSize(0, size);
        button.setTextColor(Color.WHITE);
        button.setBackgroundDrawable(buttonFrames(false));
        return button;
    }

    private StateListDrawable buttonFrames(boolean card) {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed},
                frame(card ? 0xffffebbd : 0xff776199, GOLD, 3));
        states.addState(new int[]{android.R.attr.state_focused},
                frame(card ? 0xfffff0ca : 0xff635185, GOLD, 3));
        states.addState(new int[]{}, frame(card ? IVORY : 0xff514272, card ? 0xffbd9ae5 : GOLD, 2));
        return states;
    }

    private GradientDrawable frame(int fill, int edge, int stroke) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(fill);
        background.setCornerRadius(13);
        background.setStroke(stroke, edge);
        return background;
    }

    private void renderPage() {
        board.removeAllViews();
        for (int row = 0; row < ROWS; row++) {
            LinearLayout strip = new LinearLayout(this);
            board.addView(strip, new LinearLayout.LayoutParams(-1, 0, 1));
            for (int col = 0; col < COLUMNS; col++) {
                int index = page * PER_PAGE + row * COLUMNS + col;
                LinearLayout.LayoutParams cardSize = new LinearLayout.LayoutParams(0, -1, 1);
                cardSize.setMargins(3, 3, 3, 3);
                strip.addView(instrumentCard(index), cardSize);
            }
        }
        previous.setVisibility(page > 0 ? View.VISIBLE : View.INVISIBLE);
        next.setVisibility(page + 1 < PAGES ? View.VISIBLE : View.INVISIBLE);
        indicator.setContentDescription("Страница " + (page + 1) + " из " + PAGES);
        indicator.invalidate();
    }

    private View instrumentCard(final int index) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setBackgroundDrawable(buttonFrames(true));
        card.setPadding(4, 3, 4, 4);
        card.setFocusable(true);
        card.setSoundEffectsEnabled(false);
        card.setContentDescription(NAMES[index]);

        ImageView picture = new ImageView(this);
        picture.setImageResource(ART[index]);
        picture.setScaleType(ImageView.ScaleType.FIT_CENTER);
        card.addView(picture, new LinearLayout.LayoutParams(-1, 0, 1));
        Tile label = new InstrumentLabel();
        label.setText(NAMES[index]);
        label.setTextColor(INK);
        label.setTextSize(0, 16);
        label.setSingleLine(true);
        label.setFocusable(false);
        card.addView(label, new LinearLayout.LayoutParams(-1, 20));
        card.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                if (!active) return;
                Sound.instrument(index);
                ScaleAnimation pulse = new ScaleAnimation(.94f, 1f, .94f, 1f,
                        Animation.RELATIVE_TO_SELF, .5f, Animation.RELATIVE_TO_SELF, .5f);
                pulse.setDuration(240);
                view.startAnimation(pulse);
            }
        });
        return card;
    }

    private final class PageArrow extends Tile {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path arrow = new Path();

        PageArrow(int direction, String description) {
            super(Instruments.this);
            setContentDescription(description);
            setBackgroundDrawable(buttonFrames(false));
            paint.setColor(GOLD);
            paint.setStrokeWidth(3.2f);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            arrow.moveTo(-9 * direction, 0);
            arrow.lineTo(9 * direction, 0);
            arrow.moveTo(direction, -8);
            arrow.lineTo(9 * direction, 0);
            arrow.lineTo(direction, 8);
        }

        @Override protected void onDraw(Canvas canvas) {
            canvas.save();
            canvas.translate(getWidth() / 2f, getHeight() / 2f);
            canvas.drawPath(arrow, paint);
            canvas.restore();
        }
    }

    private final class PageIndicator extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        PageIndicator() {
            super(Instruments.this);
            paint.setColor(GOLD);
            paint.setStrokeWidth(1.5f);
        }

        @Override protected void onDraw(Canvas canvas) {
            float spacing = 15f;
            float firstDot = (getWidth() - (PAGES - 1) * spacing) / 2f;
            for (int index = 0; index < PAGES; index++) {
                paint.setStyle(index == page ? Paint.Style.FILL : Paint.Style.STROKE);
                canvas.drawCircle(firstDot + index * spacing, getHeight() / 2f, 4f, paint);
            }
        }
    }

    private final class InstrumentLabel extends Tile {
        private static final float MAX_TEXT_SIZE = 16f;
        private final Paint measurePaint = new Paint();

        InstrumentLabel() {
            super(Instruments.this);
        }

        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            measurePaint.set(getPaint());
            measurePaint.setTextSize(MAX_TEXT_SIZE);
            float labelWidth = measurePaint.measureText(getText().toString());
            float availableWidth = MeasureSpec.getSize(widthSpec) - getPaddingLeft() - getPaddingRight();
            if (labelWidth > 0 && availableWidth > 0) {
                float fittingSize = MAX_TEXT_SIZE * Math.min(1f, availableWidth / labelWidth);
                setTextSize(0, fittingSize);
            }
            super.onMeasure(widthSpec, heightSpec);
        }
    }

    private void changePage(int direction) {
        int destination = page + direction;
        if (!active || destination < 0 || destination >= PAGES) return;
        page = destination;
        Sound.tap();
        renderPage();
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                board.getLocationOnScreen(boardLocation);
                downX = event.getRawX();
                downY = event.getRawY();
                maySwipe = downY >= boardLocation[1] && downY < boardLocation[1] + board.getHeight();
                swiping = false;
                break;
            case MotionEvent.ACTION_MOVE:
                if (swiping) return true;
                float across = Math.abs(event.getRawX() - downX);
                float down = Math.abs(event.getRawY() - downY);
                if (maySwipe && across >= SWIPE_DISTANCE && across > down * 1.4f) {
                    MotionEvent cancel = MotionEvent.obtain(event);
                    cancel.setAction(MotionEvent.ACTION_CANCEL);
                    super.dispatchTouchEvent(cancel);
                    cancel.recycle();
                    swiping = true;
                    return true;
                }
                break;
            case MotionEvent.ACTION_UP:
                if (swiping) {
                    float distance = event.getRawX() - downX;
                    swiping = false;
                    if (Math.abs(distance) >= SWIPE_DISTANCE) changePage(distance < 0 ? 1 : -1);
                    return true;
                }
                break;
            case MotionEvent.ACTION_POINTER_DOWN:
                maySwipe = false;
                break;
            case MotionEvent.ACTION_CANCEL:
                swiping = false;
                maySwipe = false;
                break;
        }
        return super.dispatchTouchEvent(event);
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putInt("page", page);
        super.onSaveInstanceState(state);
    }

    @Override protected void onResume() {
        super.onResume();
        active = true;
        Sound.resume(this);
    }

    @Override protected void onPause() {
        active = false;
        Sound.pause();
        super.onPause();
    }

    @Override public void onBackPressed() {
        Sound.tap();
        super.onBackPressed();
    }
}
