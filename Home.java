package local.kids;

import android.app.Activity;
import android.content.Intent;
import android.graphics.*;
import android.os.Bundle;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

public class Home extends Activity {
    private static final String[] NAMES = {
        "Пары", "Цвета", "Бабочка", "Кристаллы", "Титипо", "Пазлы", "Зверята", "Звезды",
        "Раскраска", "Спайро", "Музыка"
    };
    private static final Class<?>[] GAMES = {
        Play.class, Play.class, More.class, More.class, Rail.class, Puzzle.class, Bonus.class,
        Bonus.class, ColorBook.class, Flight.class, Instruments.class
    };
    private static final int[] ART = {
        R.drawable.menu0, R.drawable.meadow, R.drawable.menu2, R.drawable.menu3,
        R.drawable.card_train, R.drawable.menu5, R.drawable.menu6, R.drawable.menu7,
        R.drawable.menu1, R.drawable.card_spyro, R.drawable.card_music
    };
    private final SettingsHold hold = new SettingsHold();
    private Header header;
    private LinearLayout column;
    private boolean second;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setBackgroundColor(0xff171452);
        setContentView(column);
        header = new Header();
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(6, 3, 5, 2);
        column.addView(header, new LinearLayout.LayoutParams(-1, 0, 82));
        ImageView mascot = new ImageView(this);
        mascot.setImageResource(R.drawable.mascot);
        header.addView(mascot, new LinearLayout.LayoutParams(72, 72));
        LinearLayout words = new LinearLayout(this);
        words.setOrientation(LinearLayout.VERTICAL);
        header.addView(words, new LinearLayout.LayoutParams(0, -1, 1));
        ImageView title = new ImageView(this);
        title.setSoundEffectsEnabled(false);
        title.setImageResource(R.drawable.title);
        title.setContentDescription("Спайрофон");
        title.setPadding(4, 0, 0, 0);
        words.addView(title, new LinearLayout.LayoutParams(-1, 0, 1));
        Tile greeting = new Tile(this);
        greeting.setText("Привет Ульяна");
        greeting.setFocusable(false);
        greeting.setTextSize(0, 18);
        greeting.setTextColor(0xffffedc0);
        words.addView(greeting, new LinearLayout.LayoutParams(-1, 27));
        page(state != null && state.getBoolean("second", false));
    }

    private void page(boolean showSecond) {
        second = showSecond;
        column.removeViews(1, column.getChildCount() - 1);
        for (int r = 0; r < (second ? 2 : 3); r++) {
            LinearLayout row = new LinearLayout(this);
            row.setPadding(3, 0, 3, 0);
            column.addView(row, new LinearLayout.LayoutParams(-1, 0, second ? 74 : 196f / 3));
            for (int c = 0; c < 2; c++) {
                int index = r == 2 ? (c == 0 ? 8 : 10) : (second ? 4 : 0) + r * 2 + c;
                LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(0, -1, 1);
                size.setMargins(2, 1, 2, 3);
                row.addView(new Card(index), size);
            }
        }
        if (second) {
            LinearLayout.LayoutParams wide = new LinearLayout.LayoutParams(-1, 0, 48);
            wide.setMargins(5, 0, 5, 2);
            column.addView(new Card(9), wide);
        }
        Tile next = new Tile(this);
        next.setText(second ? "«   Назад" : "Еще игры   »");
        next.setTextSize(0, 17);
        next.setBackgroundResource(R.drawable.frame2);
        next.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { Sound.tap(); page(!second); }
        });
        column.addView(next, new LinearLayout.LayoutParams(-1, 0, 40));
    }

    private final class Card extends View {
        private final Bitmap image;
        private final Bitmap[] paints;
        private final Paint brush = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final RectF rect = new RectF();
        private final Rect letters = new Rect();
        private final Path clip = new Path();
        private final int index;
        private final boolean wide;

        Card(final int id) {
            super(Home.this);
            index = id;
            wide = id == 9;
            image = bitmap(ART[id]);
            paints = id == 1 ? new Bitmap[]{bitmap(R.drawable.paint0), bitmap(R.drawable.paint1),
                    bitmap(R.drawable.paint3)} : null;
            brush.setTypeface(Tile.font(Home.this));
            brush.setFakeBoldText(true);
            brush.setTextAlign(Paint.Align.CENTER);
            brush.setTextSize(wide ? 18 : 14);
            brush.getTextBounds(NAMES[id], 0, NAMES[id].length(), letters);
            setContentDescription(NAMES[id]);
            setFocusable(true);
            setSoundEffectsEnabled(false);
            setOnClickListener(new OnClickListener() {
                public void onClick(View v) {
                    cancelHold();
                    Sound.tap();
                    startActivity(new Intent(Home.this, GAMES[id]).putExtra("game", id));
                }
            });
        }

        private Bitmap bitmap(int resource) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            if (resource == R.drawable.meadow) options.inSampleSize = 2;
            return BitmapFactory.decodeResource(getResources(), resource, options);
        }

        @Override protected void onDraw(Canvas canvas) {
            int w = getWidth(), h = getHeight();
            int split = wide ? 90 : h - 23;
            int save = canvas.save();
            if (isPressed()) canvas.scale(.95f, .95f, w/2f, h/2f);
            rect.set(1, 1, w-1, h-1);
            clip.reset();
            clip.addRoundRect(rect, 10, 10, Path.Direction.CW);
            brush.setColor(0xff12103c);
            brush.setStyle(Paint.Style.FILL);
            canvas.drawRoundRect(rect, 10, 10, brush);
            int crop = canvas.save();
            canvas.clipPath(clip);
            if (wide) canvas.clipRect(0, 0, split, h);
            else canvas.clipRect(0, 0, w, split);
            float width = wide ? split : w;
            float height = wide ? h : split;
            float scale = Math.max(width/image.getWidth(), height/image.getHeight());
            float x = (width-image.getWidth()*scale)/2f;
            float y = (height-image.getHeight()*scale)/2f;
            rect.set(x, y, width-x, height-y);
            canvas.drawBitmap(image, null, rect, brush);
            if (paints != null) {
                for (int i = 0; i < paints.length; i++) {
                    int top = i == 1 ? 2 : 8;
                    rect.set(i*34+3, top, i*34+42, top+39);
                    canvas.drawBitmap(paints[i], null, rect, brush);
                }
            }
            canvas.restoreToCount(crop);
            brush.setColor(isFocused() && !isInTouchMode() ? 0xffffffff : 0xffffce66);
            brush.setStyle(Paint.Style.STROKE);
            brush.setStrokeWidth(1.7f);
            rect.set(1, 1, w-1, h-1);
            canvas.drawRoundRect(rect, 10, 10, brush);
            brush.setStrokeWidth(1f);
            if (wide) canvas.drawLine(split, 1, split, h-1, brush);
            else canvas.drawLine(1, split, w-1, split, brush);
            brush.setStyle(Paint.Style.FILL);
            brush.setColor(0xffffedbe);
            float textY = wide ? h/2f : (split+h)/2f;
            canvas.drawText(NAMES[index], wide ? (split+w)/2f : w/2f,
                    Math.round(textY - letters.exactCenterY()), brush);
            canvas.restoreToCount(save);
        }
    }

    private final class Header extends LinearLayout implements Runnable {
        private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF arc = new RectF();
        private float downX, downY;

        Header() {
            super(Home.this);
            setSoundEffectsEnabled(false);
            ring.setStyle(Paint.Style.STROKE);
            ring.setStrokeCap(Paint.Cap.ROUND);
            ring.setStrokeWidth(3);
        }

        @Override public boolean onTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            float x = event.getX(), y = event.getY();
            if (action == MotionEvent.ACTION_DOWN) {
                downX = x;
                downY = y;
                beginHold(SettingsHold.SCREEN, event.getEventTime());
            } else if (hold.matches(SettingsHold.SCREEN)) {
                if (action == MotionEvent.ACTION_CANCEL || event.getPointerCount() != 1
                        || x < 0 || x >= getWidth() || y < 0 || y >= getHeight()
                        || Math.abs(downX - x) > 18 || Math.abs(downY - y) > 18) {
                    cancelHold();
                } else if (action == MotionEvent.ACTION_UP) {
                    releaseHold(event.getEventTime());
                }
            }
            return true;
        }

        @Override protected void dispatchDraw(Canvas canvas) {
            super.dispatchDraw(canvas);
            if (!hold.active()) return;
            float y = getHeight() / 2f;
            arc.set(6, y - 36, 78, y + 36);
            ring.setColor(0x88382d64);
            canvas.drawOval(arc, ring);
            ring.setColor(0xffffd477);
            int remaining = hold.remaining(SystemClock.uptimeMillis());
            canvas.drawArc(arc, -90, 360f * (1f - remaining / (float) SettingsHold.DURATION), false, ring);
        }

        @Override public void run() {
            if (!hold.active()) return;
            long now = SystemClock.uptimeMillis();
            int remaining = hold.remaining(now);
            if (remaining == 0) releaseHold(now);
            else {
                invalidate();
                postDelayed(this, Math.min(50, remaining));
            }
        }
    }

    private void beginHold(int source, long now) {
        cancelHold();
        if (!hasWindowFocus()) return;
        hold.start(source, now);
        header.run();
    }

    private void releaseHold(long now) {
        boolean open = hold.take(now);
        cancelHold();
        if (open && hasWindowFocus()) {
            Sound.tap();
            startActivity(new Intent(Settings.ACTION_SETTINGS));
        }
    }

    private void cancelHold() {
        hold.cancel();
        if (header != null) {
            header.removeCallbacks(header);
            header.invalidate();
        }
    }

    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        int key = event.getKeyCode();
        // the system reserves [KEYCODE_HOME] on stock Gingerbread
        if (key == KeyEvent.KEYCODE_MENU || key == KeyEvent.KEYCODE_HOME) {
            if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
                beginHold(key, event.getEventTime());
            } else if (event.getAction() == KeyEvent.ACTION_UP && hold.matches(key)) {
                if (event.isCanceled()) cancelHold();
                else releaseHold(event.getEventTime());
            }
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (!focused) cancelHold();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putBoolean("second", second);
    }

    @Override protected void onResume() {
        super.onResume();
        Sound.resume(this);
    }

    @Override protected void onPause() {
        cancelHold();
        Sound.pause();
        super.onPause();
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        cancelHold();
        setIntent(intent);
        if (!intent.hasCategory(Intent.CATEGORY_HOME)) return;
        Sound.tap();
        if (second) page(false);
    }

    @Override public void onBackPressed() {
        Sound.tap();
        if (second) page(false);
        else if (!getIntent().hasCategory(Intent.CATEGORY_HOME)) finish();
    }
}
