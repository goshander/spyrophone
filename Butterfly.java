package local.kids;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import java.util.Random;

final class Butterfly extends View {
    private static final long FRAME_MS = 32;
    private static final long REWARD_MS = 500;
    private static final float OPEN_WIDTH = 64;
    private static final float HIT_RADIUS = 46;
    private static final int CATCHES_PER_MEADOW = 10;
    private static final int[] MEADOWS = {
        R.drawable.meadow, R.drawable.meadow1, R.drawable.meadow2,
        R.drawable.meadow3, R.drawable.meadow4, R.drawable.meadow5
    };
    private static final int[] DRIFT_COLORS = {
        0xaaffed97, 0xaaffbbd7, 0x99aefafd, 0xaaffae48, 0xbbf6fbff, 0xbbeed27b
    };

    private static final int[][] WINGS = {
        {R.drawable.butterfly0_open, R.drawable.butterfly0_closed},
        {R.drawable.butterfly1_open, R.drawable.butterfly1_closed},
        {R.drawable.butterfly2_open, R.drawable.butterfly2_closed},
        {R.drawable.butterfly3_open, R.drawable.butterfly3_closed},
        {R.drawable.butterfly4_open, R.drawable.butterfly4_closed},
        {R.drawable.butterfly5_open, R.drawable.butterfly5_closed},
        {R.drawable.butterfly6_open, R.drawable.butterfly6_closed},
        {R.drawable.butterfly7_open, R.drawable.butterfly7_closed},
        {R.drawable.butterfly8_open, R.drawable.butterfly8_closed},
        {R.drawable.butterfly9_open, R.drawable.butterfly9_closed},
        {R.drawable.butterfly10_open, R.drawable.butterfly10_closed},
        {R.drawable.butterfly11_open, R.drawable.butterfly11_closed}
    };

    private static final class Flyer {
        int species = -1;
        float phase;
        float x;
        float y;
    }

    private final SharedPreferences progress;
    private final Tile message;
    private final Flyer[] flyers = {new Flyer(), new Flyer()};
    private final Random random = new Random();
    private final Bitmap[][] wings = new Bitmap[WINGS.length][2];
    private final Paint meadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint wingPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint haloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint driftPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF field = new RectF();
    private final RectF sprite = new RectF();
    private final Matrix meadowMatrix = new Matrix();
    private BitmapShader meadow;
    private int meadowWidth;
    private int meadowHeight;
    private int meadowIndex = -1;
    private final Runnable tick = new Runnable() {
        public void run() {
            if (!active) return;
            long now = SystemClock.uptimeMillis();
            advance(Math.min(now - lastTick, 75));
            lastTick = now;
            invalidate();
            postDelayed(this, FRAME_MS);
        }
    };

    private long lastTick;
    private long flapTime;
    private long rewardTime;
    private boolean active;
    private int downHit = -1;
    private int rewarded = -1;
    private int catches;
    private int usedSpecies;

    Butterfly(Context context, Tile message) {
        super(context);
        this.message = message;
        progress = context.getSharedPreferences("butterflies", Context.MODE_PRIVATE);
        catches = Math.max(0, progress.getInt("catches", 0));
        selectSpecies(0);
        selectSpecies(1);
        flyers[1].phase = 2.4f;
        updateMeadow();
        updateMessage();
        setContentDescription("Поймать бабочку");
        setFocusable(true);
        setSoundEffectsEnabled(false);
        setOnClickListener(new OnClickListener() {
            public void onClick(View view) {
                if (active && rewarded < 0) catchButterfly(0);
            }
        });
    }

    void start() {
        if (active) return;
        active = true;
        lastTick = SystemClock.uptimeMillis();
        postDelayed(tick, FRAME_MS);
        invalidate();
    }

    void stop() {
        active = false;
        downHit = -1;
        removeCallbacks(tick);
    }

    @Override protected void onDetachedFromWindow() {
        stop();
        super.onDetachedFromWindow();
    }

    @Override protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        field.set(0, 0, width, height);
        fitMeadow();
        position();
    }

    private void updateMeadow() {
        int index = catches / CATCHES_PER_MEADOW % MEADOWS.length;
        if (index == meadowIndex) return;
        meadowIndex = index;
        Bitmap lawn = BitmapFactory.decodeResource(getResources(), MEADOWS[index]);
        meadowWidth = lawn.getWidth();
        meadowHeight = lawn.getHeight();
        meadow = new BitmapShader(lawn, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        meadowPaint.setShader(meadow);
        fitMeadow();
    }

    private void fitMeadow() {
        if (field.width() <= 0 || field.height() <= 0) return;
        meadowMatrix.setScale(field.width() / meadowWidth, field.height() / meadowHeight);
        meadow.setLocalMatrix(meadowMatrix);
    }

    private void updateMessage() {
        message.setText(catches == 0 ? "Поймай бабочку!" : "Поймано " + catches);
    }

    private void selectSpecies(int index) {
        Flyer flyer = flyers[index];
        int excluded = speciesMask(flyer.species) | speciesMask(flyers[1 - index].species);
        int available = ((1 << WINGS.length) - 1) & ~(usedSpecies | excluded);
        if (available == 0) {
            usedSpecies = excluded;
            available = ((1 << WINGS.length) - 1) & ~excluded;
        }
        int choice = random.nextInt(Integer.bitCount(available));
        while (choice-- > 0) available &= available - 1;
        flyer.species = Integer.numberOfTrailingZeros(available);
        usedSpecies |= speciesMask(flyer.species);
        Bitmap[] poses = wings[flyer.species];
        if (poses[0] == null) {
            poses[0] = BitmapFactory.decodeResource(getResources(), WINGS[flyer.species][0]);
            poses[1] = BitmapFactory.decodeResource(getResources(), WINGS[flyer.species][1]);
        }
    }

    private int speciesMask(int species) {
        return species < 0 ? 0 : 1 << species;
    }

    private int flyerCount() {
        int displayedCatches = catches - (rewarded >= 0 ? 1 : 0);
        int round = displayedCatches % CATCHES_PER_MEADOW;
        return displayedCatches >= CATCHES_PER_MEADOW && round >= 3 && round <= 6 ? 2 : 1;
    }

    private void advance(long elapsed) {
        flapTime += elapsed;
        if (rewarded >= 0) {
            rewardTime = Math.max(0, rewardTime - elapsed);
            if (rewardTime > 0) return;
            selectSpecies(rewarded);
            flyers[rewarded].phase += 1.65f;
            rewarded = -1;
            updateMeadow();
            updateMessage();
        }
        float speed = .71f + .026f * Math.min(catches, 22);
        flyers[0].phase += elapsed * speed / 1000;
        flyers[1].phase += elapsed * speed * .91f / 1000;
        position();
    }

    private void position() {
        float width = field.width();
        float height = field.height();
        float spanY = Math.max(0, height / 2 - 42);
        int count = flyerCount();
        for (int i = 0; i < count; i++) {
            Flyer flyer = flyers[i];
            float center = count == 1 ? width / 2 : width * (.27f + .46f * i);
            float spanX = count == 1 ? Math.max(0, width / 2 - 42) : width * .071f;
            flyer.x = center + spanX * (float) Math.sin(flyer.phase);
            flyer.y = height / 2 + spanY * (float) Math.sin(flyer.phase * 1.51f - .4f);
        }
    }

    @Override protected void onDraw(Canvas canvas) {
        canvas.drawRoundRect(field, 12, 12, meadowPaint);
        drawDrift(canvas);
        float displayScale = Math.min(1, Math.min(field.width(), field.height()) / 140);
        for (int i = 0; i < flyerCount(); i++) drawFlyer(canvas, i, displayScale);
    }

    private void drawDrift(Canvas canvas) {
        int color = DRIFT_COLORS[meadowIndex];
        float width = field.width();
        float height = field.height();
        boolean pond = meadowIndex == 2;
        boolean snow = meadowIndex == 4;
        boolean fireflies = meadowIndex == 5;
        driftPaint.setStyle(pond ? Paint.Style.STROKE : Paint.Style.FILL);
        driftPaint.setStrokeWidth(1);
        for (int i = 0; i < 5; i++) {
            float drift = ((flapTime + i * 1430L) % 7600) / 7600f;
            float pulse = (float) Math.sin(drift * Math.PI);
            float sway = .028f * (float) Math.sin(drift * Math.PI * 2);
            float x = width * (.09f + i * .20f + sway);
            float y = height * (i % 2 == 0 ? .08f + .16f * drift : .92f - .16f * drift);
            driftPaint.setColor(color);
            driftPaint.setAlpha((int) ((color >>> 24) * pulse));
            if (pond) {
                float radius = 2 + 8 * drift;
                sprite.set(x - radius, y - radius / 2, x + radius, y + radius / 2);
                canvas.drawOval(sprite, driftPaint);
            } else if (snow || fireflies) {
                if (snow) {
                    x = width * ((i % 2 == 0 ? .08f : .91f) + sway);
                    y = height * (.08f + .84f * drift);
                }
                canvas.drawCircle(x, y, 1 + pulse * 1.6f, driftPaint);
            } else {
                sprite.set(x - 3, y - 2, x + 3, y + 2);
                canvas.save();
                canvas.rotate(drift * 190 + i * 31, x, y);
                canvas.drawOval(sprite, driftPaint);
                canvas.restore();
            }
        }
    }

    private void drawFlyer(Canvas canvas, int index, float displayScale) {
        Flyer flyer = flyers[index];
        boolean celebrating = rewarded == index;
        float fold = .5f - .5f * (float) Math.cos(((flapTime + index * 190) % 560) * Math.PI / 280);
        if (celebrating) {
            fold = 0;
            haloPaint.setColor(0x66fff1a7);
            canvas.drawCircle(flyer.x, flyer.y, 37 * displayScale, haloPaint);
        } else if (index == 0 && isFocused() && !isInTouchMode()) {
            haloPaint.setColor(0x55ffffff);
            canvas.drawCircle(flyer.x, flyer.y, 36 * displayScale, haloPaint);
        }
        float width = OPEN_WIDTH * (1 - .58f * fold) * displayScale;
        float height = OPEN_WIDTH * .82f * displayScale;
        Bitmap pose = wings[flyer.species][fold < .60f ? 0 : 1];
        sprite.set(flyer.x - width / 2, flyer.y - height / 2, flyer.x + width / 2, flyer.y + height / 2);
        canvas.save();
        canvas.rotate(celebrating ? 0 : 16 * (float) Math.cos(flyer.phase), flyer.x, flyer.y);
        canvas.drawBitmap(pose, null, sprite, wingPaint);
        canvas.restore();
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        if (!active) return false;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downHit = rewarded < 0 ? hit(event) : -1;
                return true;
            case MotionEvent.ACTION_UP:
                int target = downHit >= 0 ? downHit : hit(event);
                if (rewarded < 0 && target >= 0) {
                    if (target == 0) performClick();
                    else catchButterfly(target);
                } else {
                    Sound.tap();
                }
                downHit = -1;
                return true;
            case MotionEvent.ACTION_CANCEL:
                downHit = -1;
                return true;
            default:
                return true;
        }
    }

    @Override public boolean performClick() {
        return super.performClick();
    }

    private int hit(MotionEvent event) {
        int target = -1;
        float best = HIT_RADIUS * HIT_RADIUS;
        for (int i = 0; i < flyerCount(); i++) {
            float dx = event.getX() - flyers[i].x;
            float dy = event.getY() - flyers[i].y;
            float distance = dx * dx + dy * dy;
            if (distance <= best) {
                best = distance;
                target = i;
            }
        }
        return target;
    }

    private void catchButterfly(int index) {
        if (catches < Integer.MAX_VALUE) catches++;
        progress.edit().putInt("catches", catches).apply();
        rewarded = index;
        rewardTime = REWARD_MS;
        message.setText("Поймала!");
        Sound.win();
        invalidate();
    }
}
