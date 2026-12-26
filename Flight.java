package local.kids;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.AsyncTask;
import android.graphics.RectF;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;

import static local.kids.GemFlight.COUNT;

public class Flight extends Activity {
    private FlightView flight;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        FrameLayout root = new FrameLayout(this) {
            @Override
            protected void onMeasure(int widthSpec, int heightSpec) {
                int width = MeasureSpec.getSize(widthSpec);
                int height = MeasureSpec.getSize(heightSpec);
                float scale = Math.min(width / 240f, height / 320f);
                Tile back = (Tile) getChildAt(1);
                FrameLayout.LayoutParams placement = (FrameLayout.LayoutParams) back.getLayoutParams();
                placement.width = Math.round(86 * scale);
                placement.height = Math.round(42 * scale);
                placement.leftMargin = Math.round((width - 240 * scale) / 2 + 5 * scale);
                placement.topMargin = Math.round((height - 320 * scale) / 2 + 4 * scale);
                if (back.getTextSize() != 17 * scale) back.setTextSize(0, 17 * scale);
                super.onMeasure(widthSpec, heightSpec);
            }
        };
        SharedPreferences progress = getPreferences(MODE_PRIVATE);
        flight = new FlightView(this, new GemFlight(progress.getInt("wave", 0),
                progress.getString("collection", "")));
        root.addView(flight, new FrameLayout.LayoutParams(-1, -1));
        Tile back = new Tile(this);
        back.setBackgroundResource(R.drawable.frame2);
        back.setText("Назад");
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Sound.tap();
                finish();
            }
        });
        root.addView(back, new FrameLayout.LayoutParams(86, 42, Gravity.TOP | Gravity.LEFT));
        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Sound.resume(this);
        flight.start();
    }

    @Override
    protected void onPause() {
        flight.stop();
        getPreferences(MODE_PRIVATE).edit().putInt("wave", flight.route.wave)
                .putString("collection", flight.route.save()).apply();
        Sound.pause();
        super.onPause();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (flight != null && flight.steer(event)) return true;
        return super.dispatchKeyEvent(event);
    }

    @Override
    public void onBackPressed() {
        Sound.tap();
        super.onBackPressed();
    }

    private static final class FlightView extends View {
        private static final int TICK_MS = 33;
        private static final float PICKUP_TIME = .54f;
        private static final int[] SKIES = {
            R.drawable.sky, R.drawable.day_sky, R.drawable.night_sky
        };
        private static final int[] WINGS = {
            R.drawable.spyro0, R.drawable.spyro1, R.drawable.spyro2, R.drawable.spyro3,
            R.drawable.spyro4, R.drawable.spyro5, R.drawable.spyro6, R.drawable.spyro7,
            R.drawable.spyro8, R.drawable.spyro9
        };
        private static final int[] GEM_FRAMES = {
            R.drawable.jewel0, R.drawable.jewel1, R.drawable.jewel2, R.drawable.jewel3
        };
        private static final float[] RAY_X = {1, .7f, 0, -.7f, -1, -.7f, 0, .7f};
        private static final float[] RAY_Y = {0, .7f, 1, .7f, 0, -.7f, -1, -.7f};

        private final GemFlight route;
        private final Bitmap[] skies = new Bitmap[SKIES.length];
        private final Bitmap[] dragon = new Bitmap[WINGS.length];
        private final Bitmap[] gems = new Bitmap[GEM_FRAMES.length];
        private final Bitmap[] clouds = new Bitmap[2];
        private final Bitmap gate;
        private final Bitmap glint;
        private final RectF bounds = new RectF();
        private final Paint brush = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final float[] lifts = new float[COUNT];
        private final float[] startX = new float[COUNT];
        private final float[] startY = new float[COUNT];
        private boolean running;
        private long lastFrame;
        private float clock;
        private float scroll;
        private float beat;
        private float arrival;
        private float scale = 1;
        private float offsetX;
        private float offsetY;
        private int finger = -1;
        private int directions;

        FlightView(Context context, GemFlight route) {
            super(context);
            this.route = route;
            setSoundEffectsEnabled(false);
            final int current = route.wave % SKIES.length;
            skies[current] = landscape(current);
            for (int i = 0; i < gems.length; i++) gems[i] = picture(GEM_FRAMES[i]);
            for (int i = 0; i < dragon.length; i++) dragon[i] = picture(WINGS[i]);
            clouds[0] = picture(R.drawable.cloud0);
            clouds[1] = picture(R.drawable.cloud1);
            gate = picture(R.drawable.gate);
            glint = picture(R.drawable.gem3);
            brush.setTypeface(Tile.font(context));
            brush.setTextAlign(Paint.Align.CENTER);
            setContentDescription("Летим за кристаллами! Веди Спайро пальцем");
            // decode the next two skies away from the render loop
            new AsyncTask<Void, Void, Bitmap[]>() {
                protected Bitmap[] doInBackground(Void... unused) {
                    Bitmap[] other = new Bitmap[SKIES.length];
                    for (int i = 0; i < other.length; i++) {
                        if (i != current) other[i] = landscape(i);
                    }
                    return other;
                }

                protected void onPostExecute(Bitmap[] other) {
                    for (int i = 0; i < skies.length; i++) {
                        if (other[i] != null) skies[i] = other[i];
                    }
                }
            }.execute();
        }

        private Bitmap picture(int id) {
            return BitmapFactory.decodeResource(getResources(), id);
        }

        private Bitmap landscape(int index) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            options.inDither = true;
            return BitmapFactory.decodeResource(getResources(), SKIES[index], options);
        }

        private final Runnable tick = new Runnable() {
            @Override
            public void run() {
                if (!running) return;
                long now = SystemClock.uptimeMillis();
                float dt = Math.min(0.10f, (now - lastFrame) / 1000f);
                lastFrame = now;
                advance(dt);
                invalidate();
                postDelayed(this, TICK_MS);
            }
        };

        void start() {
            running = true;
            lastFrame = SystemClock.uptimeMillis();
            post(tick);
        }

        void stop() {
            running = false;
            finger = -1;
            directions = 0;
            removeCallbacks(tick);
        }

        private void advance(float dt) {
            clock = (clock + dt) % 4096;
            scroll = (scroll + dt * (route.reward > 0 ? 56 : 21)) % 960;
            beat = (beat + dt * (route.aimY < route.heroY - 5 ? 29 : 21)) % 18;
            arrival = Math.max(0, arrival - dt);
            for (int i = 0; i < COUNT; i++) lifts[i] = Math.max(0, lifts[i] - dt);
            if (directions != 0 && finger < 0 && route.reward == 0) {
                int dx = (directions & 2) / 2 - (directions & 1);
                int dy = (directions & 8) / 8 - (directions & 4) / 4;
                route.aim(route.aimX + dx * 126 * dt, route.aimY + dy * 126 * dt);
            }
            int wave = route.wave;
            float previous = route.reward;
            int index = route.step(dt, finger >= 0 || directions != 0);
            if (index >= 0) {
                int slot = route.collected - 1;
                lifts[slot] = PICKUP_TIME;
                startX[slot] = route.x[index];
                startY[slot] = route.y[index];
                if (route.collected == COUNT) Sound.win();
                else Sound.note(gemType(index));
            }
            if (previous > 1.48f && route.reward <= 1.48f) Sound.portal();
            if (wave != route.wave) {
                arrival = .42f;
                int next = route.wave % skies.length;
                if (skies[next] == null) skies[next] = landscape(next);
            }
        }

        private int gemType(int index) {
            return (route.wave % gems.length + index) % gems.length;
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                finger = event.getPointerId(0);
                Sound.tap();
            }
            if (action == MotionEvent.ACTION_CANCEL) {
                finger = -1;
                return true;
            }
            int position = event.findPointerIndex(finger);
            if (position >= 0) {
                if (route.reward == 0) route.touch((event.getX(position) - offsetX) / scale,
                      (event.getY(position) - offsetY) / scale);
                if (action == MotionEvent.ACTION_UP
                        || (action == MotionEvent.ACTION_POINTER_UP
                        && position == event.getActionIndex())) {
                    finger = -1;
                    performClick();
                }
            }
            return true;
        }

        @Override
        public boolean performClick() {
            super.performClick();
            return true;
        }

        boolean steer(KeyEvent event) {
            int direction;
            switch (event.getKeyCode()) {
                case KeyEvent.KEYCODE_DPAD_LEFT: direction = 1; break;
                case KeyEvent.KEYCODE_DPAD_RIGHT: direction = 2; break;
                case KeyEvent.KEYCODE_DPAD_UP: direction = 4; break;
                case KeyEvent.KEYCODE_DPAD_DOWN: direction = 8; break;
                default: return false;
            }
            if (event.getAction() == KeyEvent.ACTION_DOWN) {
                if (event.getRepeatCount() == 0) Sound.tap();
                directions |= direction;
            } else {
                directions &= ~direction;
            }
            return true;
        }

        @Override
        protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
            scale = Math.min(width / 240f, height / 320f);
            offsetX = (width - 240 * scale) / 2;
            offsetY = (height - 320 * scale) / 2;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (offsetX != 0 || offsetY != 0) canvas.drawColor(0xff17163b);
            canvas.save();
            canvas.translate(offsetX, offsetY);
            canvas.scale(scale, scale);
            canvas.clipRect(0, 0, 240, 320);
            drawSky(canvas);
            for (int i = 0; i < COUNT; i++) {
                if (!route.taken[i] && route.x[i] > -20 && route.x[i] < 260) drawGem(canvas, i);
            }
            if (route.reward > 0) drawGate(canvas);
            drawSpyro(canvas);
            drawHud(canvas);
            canvas.restore();
        }

        private float smooth(float fraction) {
            float t = Math.max(0, Math.min(1, fraction));
            return t * t * (3 - 2 * t);
        }

        private void drawSky(Canvas canvas) {
            Bitmap sky = skies[route.wave % skies.length];
            int x = -Math.round(scroll);
            canvas.drawBitmap(sky, x, 0, null);
            if (x + sky.getWidth() < 240) canvas.drawBitmap(sky, x + sky.getWidth(), 0, null);
            for (int i = 0; i < clouds.length; i++) {
                // the two cloud lanes wrap only after a complete exit
                float drift = (clock * (i == 0 ? 32 : 46) + 52 + i * 143) % 368;
                canvas.drawBitmap(clouds[i], 271 - Math.round(drift), i == 0 ? 48 : 236, null);
            }
        }

        private void drawGate(Canvas canvas) {
            float progress = smooth((GemFlight.CELEBRATION - route.reward) / .86f);
            float x = 299 - progress * 126;
            canvas.save();
            canvas.rotate(clock * 33, x, 151);
            canvas.drawBitmap(gate, x - 52, 99, brush);
            canvas.restore();
            if (route.reward < .65f) {
                // reveal the next sky as the dragon reaches the ring
                Bitmap next = skies[route.nextLevel() % skies.length];
                if (next != null) {
                    brush.setAlpha(Math.round(255 * smooth(1 - route.reward / .65f)));
                    int left = -Math.round(scroll);
                    canvas.drawBitmap(next, left, 0, brush);
                    canvas.drawBitmap(next, left + next.getWidth(), 0, brush);
                    brush.setAlpha(255);
                }
            }
        }

        private void drawSpyro(Canvas canvas) {
            float through = route.reward <= 0 ? 0 : smooth((1.51f - route.reward) / .97f);
            float size = 1 - through;
            if (size <= 0) return;
            float x = route.heroX + through * (173 - route.heroX) - 117 * smooth(arrival / .42f);
            float y = route.heroY - 17 * (float)Math.sin(Math.PI * through)
                    + (float)Math.cos(beat * Math.PI / 9) * 2.2f;
            float pitch = Math.max(-11, Math.min(11, (route.aimY - route.heroY) * .19f));
            for (int i = 0; i < 3; i++) {
                float t = (clock * 1.65f + i / 3f) % 1;
                float point = (7 - t * 5) * size;
                picture(canvas, glint, x - (38 + 33 * t) * size,
                    y + (7 - pitch * .6f + 3 * (float)Math.sin(t * 11)) * size, point, point);
            }
            int pose = Math.abs(9 - (int) beat);
            if (size == 1 && Math.abs(pitch) < .5f) {
                canvas.drawBitmap(dragon[pose], Math.round(x) - 44, Math.round(y) - 30, null);
            } else {
                canvas.save();
                canvas.translate(x, y);
                canvas.rotate(pitch);
                canvas.scale(size, size);
                canvas.drawBitmap(dragon[pose], -44, -30, brush);
                canvas.restore();
            }
        }

        private void drawGem(Canvas canvas, int index) {
            float x = route.x[index];
            float y = route.y[index] + (float)Math.sin(clock * 3 + index) * 3;
            brush.setColor(0x64fff8dd);
            canvas.drawCircle(x, y, 16, brush);
            canvas.drawBitmap(gems[gemType(index)], Math.round(x)-16, Math.round(y)-16, null);
            float flash = (float)Math.sin(clock * 4 + index) * 4 + 3;
            if (flash > 1) picture(canvas, glint, x-10, y-14, flash, flash);
        }

        private void drawPickup(Canvas canvas, int slot) {
            float t = 1 - lifts[slot] / PICKUP_TIME;
            float eased = smooth(t);
            float dx = startX[slot], dy = startY[slot];
            float x = dx + (115 + slot * 25 - dx) * eased;
            float y = dy + (25 - dy) * eased - 24 * (float)Math.sin(Math.PI * t);
            float size = 32 - 12 * eased;
            float radius = 8 + 22 * t;
            brush.setColor(0xffffefb8);
            brush.setAlpha((int) (255 * (1 - t)));
            for (int i = 0; i < RAY_X.length; i++) {
                canvas.drawCircle(dx + radius * RAY_X[i], dy + radius * RAY_Y[i], 2.6f - t, brush);
            }
            picture(canvas, gems[gemType(route.collection[slot])], x - size/2, y - size/2, size, size);
        }

        private void drawHud(Canvas canvas) {
            panel(canvas, 100, 8, 233, 43);
            for (int i = 0; i < COUNT; i++) {
                float x = 115 + i * 25;
                if (i < route.collected && lifts[i] == 0) {
                    picture(canvas, gems[gemType(route.collection[i])], x - 10, 15, 20, 20);
                } else {
                    brush.setColor(0x80e7d5ff);
                    canvas.drawCircle(x, 25, 4, brush);
                }
            }
            for (int i = 0; i < route.collected; i++) {
                if (lifts[i] > 0) drawPickup(canvas, i);
            }
            if (route.reward > 0 || route.waiting()) {
                panel(canvas, 39, 276, 201, 313);
                brush.setColor(Color.WHITE);
                brush.setTextSize(17);
                canvas.drawText(route.reward > 0 ? "Все собрали!" : "Лови кристаллы!", 120, 301, brush);
            }
        }

        private void panel(Canvas canvas, float left, float top, float right, float bottom) {
            bounds.set(left, top, right, bottom);
            brush.setColor(0xd52b1c50);
            canvas.drawRoundRect(bounds, 14, 14, brush);
        }

        private void picture(Canvas canvas, Bitmap bitmap, float x, float y, float width, float height) {
            bounds.set(x, y, x + width, y + height);
            brush.setColor(Color.WHITE);
            canvas.drawBitmap(bitmap, null, bounds, brush);
        }
    }
}
