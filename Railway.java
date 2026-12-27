package local.kids;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

final class Railway extends View implements Runnable {
    private static final int[] SCENES = {
        R.drawable.scene0, R.drawable.scene1, R.drawable.scene2, R.drawable.scene3, R.drawable.scene4
    };
    private static final int[] STATIONS = {
        R.drawable.depot, R.drawable.depot1, R.drawable.depot2, R.drawable.depot3, R.drawable.depot4
    };
    private static final int[] TRAINS = {
        R.drawable.railfriend0, R.drawable.railfriend1, R.drawable.railfriend2, R.drawable.railfriend3,
        R.drawable.railfriend4, R.drawable.railfriend5, R.drawable.railfriend6, R.drawable.railfriend7,
        R.drawable.railfriend8, R.drawable.railfriend9, R.drawable.railfriend10, R.drawable.railfriend11,
        R.drawable.railfriend12, R.drawable.railfriend13, R.drawable.railfriend14
    };
    private static final int[] GUESTS = {
        R.drawable.train1, R.drawable.train2, R.drawable.train3, R.drawable.train4, R.drawable.train5,
        R.drawable.train6, R.drawable.train7, R.drawable.train8, R.drawable.train9
    };
    private static final int[][] FACES = {
        {7, 18, 38, 23}, {12, 9, 39, 24}, {13, 14, 44, 27},
        {10, 12, 41, 27}, {18, 17, 43, 23}, {14, 13, 42, 26},
        {20, 10, 43, 26}, {17, 14, 40, 25}, {17, 12, 41, 26}
    };
    // top, width, height and four left edges inside the window frames
    private static final int[] EXPRESS = {9, 9, 7, 19, 30, 42, 54};
    private static final int[] PINK = {11, 9, 8, 18, 30, 41, 53};
    private static final int[] BLUE = {10, 9, 8, 18, 30, 42, 54};
    private static final int[] VINTAGE = {12, 8, 8, 16, 27, 38, 48};
    private static final int HEIGHT = 276, RAIL = 185, FAR_RAIL = 108;
    private static final int FRAME_MS = 34;
    private final Rail parent;
    private final RailJourney trip;
    private final Bitmap[] friends = pictures(GUESTS);
    private final Bitmap[] visitors = pictures(TRAINS);
    private final Bitmap[] portraits = new Bitmap[GUESTS.length];
    private final Bitmap engine = picture(R.drawable.rail_lead);
    private final Bitmap carriage = picture(R.drawable.rail_coach);
    private final Bitmap smiles = picture(R.drawable.rail_smile);
    private final Bitmap riders = picture(R.drawable.rail_riders);
    private final Bitmap paws = picture(R.drawable.rail_paws);
    private final Bitmap marker = Bitmap.createScaledBitmap(engine, 34, 25, true);
    private final RailWheels wheels = new RailWheels(picture(R.drawable.rail_wheel13),
            picture(R.drawable.rail_wheel11));
    private final Bitmap bridge = picture(R.drawable.viaduct);
    private Bitmap station;
    private final Bitmap balloon = picture(R.drawable.balloon);
    private final Bitmap leaf = picture(R.drawable.leaf);
    private final Bitmap snowman = picture(R.drawable.snow_friend);
    private final Bitmap whale = picture(R.drawable.sea_whale);
    private final Bitmap gullUp = picture(R.drawable.gull_up);
    private final Bitmap gullDown = picture(R.drawable.gull_down);
    private final Bitmap butterflyUp = picture(R.drawable.butterfly0_open);
    private final Bitmap butterflyDown = picture(R.drawable.butterfly0_closed);
    private final Rect source = new Rect();
    private final Rect destination = new Rect();
    private final Paint brush = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final RectF rect = new RectF();
    private final Path corners = new Path();
    private final Bitmap frontTrack = tracks(18, 16);
    private final Bitmap backTrack = tracks(12, 9);
    private Bitmap scenery;
    private int landscape = -1;
    private long last;
    private boolean running;
    private float clock;
    private float whistle;
    private int downPhase;
    private int startGuest;

    Railway(Rail parent, RailJourney trip) {
        super(parent);
        this.parent = parent;
        this.trip = trip;
        setSoundEffectsEnabled(false);
        setClickable(true);
        setFocusable(true);
        corners.setFillType(Path.FillType.EVEN_ODD);
        corners.addRect(0, 0, 240, HEIGHT, Path.Direction.CW);
        corners.addRoundRect(new RectF(0, 0, 240, HEIGHT), 10, 10, Path.Direction.CW);
        for (int i = 0; i < friends.length; i++) {
            int[] face = FACES[i];
            Bitmap portrait = Bitmap.createBitmap(23, 13, Bitmap.Config.ARGB_8888);
            Rect src = new Rect(face[0], face[1], face[0] + face[2], face[1] + face[3]);
            new Canvas(portrait).drawBitmap(friends[i], src, new Rect(0, 0, 23, 13), brush);
            portraits[i] = portrait;
        }
    }

    private Bitmap picture(int id) { return BitmapFactory.decodeResource(getResources(), id); }

    private Bitmap[] pictures(int[] ids) {
        Bitmap[] result = new Bitmap[ids.length];
        for (int i = 0; i < ids.length; i++) result[i] = picture(ids[i]);
        return result;
    }

    private void selectScenery() {
        if (trip.route == landscape) return;
        landscape = trip.route;
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inPreferredConfig = Bitmap.Config.RGB_565;
        options.inDither = true;
        scenery = BitmapFactory.decodeResource(getResources(), SCENES[landscape], options);
        station = picture(STATIONS[landscape]);
    }

    private Bitmap tracks(int pitch, int height) {
        Bitmap bitmap = Bitmap.createBitmap(240 + pitch, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        int width = bitmap.getWidth();
        int weight = pitch == 18 ? 3 : 2;
        brush.setColor(0x54332238);
        canvas.drawRect(0, 2, width, height, brush);
        for (int x = 0; x < width; x += pitch) {
            brush.setColor(0xff673a2b);
            canvas.drawRect(x, 0, x + pitch / 2, height, brush);
            brush.setColor(0xffbe7950);
            canvas.drawRect(x + 1, 0, x + pitch / 2 - 1, height - 2, brush);
        }
        for (int y : new int[]{1, height - weight - 2}) {
            brush.setColor(0xff35334b);
            canvas.drawRect(0, y, width, y + weight + 1, brush);
            brush.setColor(0xffe6f4fb);
            canvas.drawRect(0, y, width, y + 1, brush);
        }
        return bitmap;
    }

    void start() {
        selectScenery();
        running = true;
        last = SystemClock.uptimeMillis();
        run();
    }

    void pause() {
        running = false;
        removeCallbacks(this);
    }

    @Override public void run() {
        if (!running) return;
        long now = SystemClock.uptimeMillis();
        float dt = Math.min(.1f, (now - last) * .001f);
        last = now;
        clock = (clock + dt) % 4096;
        whistle = Math.max(0, whistle - dt);
        int previous = trip.phase;
        trip.step(dt);
        if (trip.signal) Sound.visitor(trip.consist[0]);
        if (previous != trip.phase) {
            selectScenery();
            if (trip.phase == RailJourney.RIDE) whistle();
            if (trip.phase == RailJourney.GOODBYE) Sound.win();
            parent.updatePanel();
        }
        invalidate();
        boolean busy = trip.phase == RailJourney.RIDE || trip.phase == RailJourney.GOODBYE
                || trip.hop[0] + trip.hop[1] + trip.hop[2] + whistle > 0;
        postDelayed(this, Math.max(1, (busy ? FRAME_MS : 64) - (SystemClock.uptimeMillis() - now)));
    }

    private void draw(Canvas canvas, Bitmap art, float x, float y, float w, float h) {
        rect.set(x, y, x + w, y + h);
        brush.setColor(0xffffffff);
        canvas.drawBitmap(art, null, rect, brush);
    }

    private static float smooth(float fraction) {
        float t = Math.max(0, Math.min(1, fraction));
        return t * t * (3 - 2 * t);
    }

    private void light(Canvas canvas, float x, float y, float radius) {
        brush.setColor(0x44fff499);
        canvas.drawCircle(x, y, radius, brush);
        brush.setColor(0x9ffff28e);
        canvas.drawCircle(x, y, radius * .55f, brush);
        brush.setColor(0xfffffee3);
        canvas.drawCircle(x, y, radius * .26f, brush);
    }

    private void puffs(Canvas canvas, float x, float y, int drift) {
        for (int i = 0; i < 3; i++) {
            float t = (clock + i * .33f) % 1;
            brush.setColor(0xbde9f0ff);
            brush.setAlpha((int) (192 * (1 - t)));
            canvas.drawCircle(x + t * drift, y - 18 * t, 2 + t * 5, brush);
        }
    }

    private void season(Canvas canvas, int offset) {
        switch (landscape) {
            case 0:
                canvas.drawBitmap(balloon, Math.round(252 - (71 + clock * 8 + offset * .25f) % 334),
                        8 + Math.round(4 * (float)Math.sin(clock * 1.7)), null);
                float y = 81 + 11 * (float)Math.sin(clock * 3);
                boolean open = clock % .26f < .13f;
                draw(canvas, open ? butterflyUp : butterflyDown,
                    (clock * 29 % 268) - 25, y, open ? 22 : 14, 18);
                break;
            case 1:
                for (int i = 0; i < 4; i++) {
                    float t = (clock * .26f + i * .25f) % 1;
                    float x = 260 - (i * 73 + 35 * t + offset * .3f) % 284;
                    canvas.save();
                    canvas.translate(x + 12 * (float)Math.sin(7 * t), t * 127 - 14);
                    canvas.rotate(340 * t);
                    canvas.drawBitmap(leaf, -8, -8, brush);
                    canvas.restore();
                }
                break;
            case 2:
                for (int i = 0; i < 6; i++) {
                    int x = 247 - ((i * 43 + offset / 3) % 264);
                    float radius = 1.8f + 1.6f * (float)Math.sin(clock * 3 + i * 7);
                    light(canvas, x, 8 + 7 * (i % 3), radius);
                }
                break;
            case 3:
                int snowX = 337 - offset;
                canvas.save();
                canvas.rotate((float)Math.sin(clock * 4) * 5, snowX + 16, 104);
                canvas.drawBitmap(snowman, snowX, 64, brush);
                canvas.restore();
                if (offset > 130 && offset < 402) puffs(canvas, 384 - offset, 43, 9);
                int snowOrigin = 248 - offset % 248;
                for (int i = 0; i < 21; i++) {
                    float descent = clock * (i % 2 == 0 ? 21 : 29) + i * 31;
                    brush.setColor(0xddffffff);
                    canvas.drawCircle((snowOrigin + 4 + i * 37 + descent / 5) % 248,
                            descent % 122, 1 + .6f * (i % 2), brush);
                }
                break;
            case 4:
                int beacon = 591 - offset;
                if (beacon < 256) light(canvas, beacon, 47, 6 + 4 * (float)Math.sin(clock * 3));
                float birdX = (clock * 28) % 335 - 27;
                canvas.drawBitmap(clock % .52f < .26f ? gullUp : gullDown,
                        Math.round(birdX), 7 + Math.round(4 * (float)Math.sin(clock * 2)), null);
                if (offset >= 206 && offset < 524) {
                    int base = 93;
                    float leap = (float)Math.sin(Math.PI * smooth((offset - 206) / 230f));
                    canvas.save();
                    canvas.clipRect(0, 0, 240, base);
                    canvas.drawBitmap(whale, 492 - offset, base - Math.round(leap * 34), null);
                    canvas.restore();
                }
                break;
        }
    }

    private void station(Canvas canvas, int left, boolean departure) {
        if (left > 240 || left < -166) return;
        int base = FAR_RAIL - 1;
        canvas.drawBitmap(station, left, base - station.getHeight(), null);
        if (landscape == 3) puffs(canvas, left + 66, base - 79, -8);
        if (landscape == 2) {
            float radius = 3.8f + .8f * (float)Math.sin(clock * 2);
            light(canvas, left + 47, base - 28, radius);
            light(canvas, left + 85, base - 28, radius);
        }
        int x = left + 143;
        brush.setColor(0xff363449);
        canvas.drawRect(x - 2, base - 20, x + 2, base + 3, brush);
        rect.set(x - 7, base - 42, x + 7, base - 15);
        canvas.drawRoundRect(rect, 5, 5, brush);
        boolean green = departure && trip.phase == RailJourney.RIDE;
        brush.setColor(green ? 0xff753e46 : 0xffff5847);
        canvas.drawCircle(x, base - 35, 4.5f, brush);
        brush.setColor(green ? 0xff8aff8a : 0xff3f7058);
        canvas.drawCircle(x, base - 23, 4.5f, brush);
        if (green) light(canvas, x - 1, base - 24, 2);
    }

    private void pass(Canvas canvas) {
        if (trip.consist == null) return;
        int left = Math.round(trip.visitorX);
        float travel = trip.visitorTravel();
        for (int i = 0; i < trip.consist.length; i++) {
            int id = trip.consist[i];
            Bitmap art = visitors[id];
            int top = FAR_RAIL - art.getHeight();
            if (left > -art.getWidth() && left < 241) {
                if (id == 6) puffs(canvas, left + 15, top, 23);
                if (i + 1 < trip.consist.length) {
                    int hitch = left + art.getWidth();
                    brush.setColor(0xff26253a);
                    canvas.drawRect(hitch - 6, FAR_RAIL - 9, hitch + 5, FAR_RAIL - 6, brush);
                }
                canvas.drawBitmap(art, left, top, null);
                wheels.visitor(canvas, id, left, FAR_RAIL, travel);
                if (id == 7 || id >= 12) passengers(canvas, id, left, top, i);
                if (id == 2 && clock % .6f < .28f) light(canvas, left + 29, top + 10, 5);
            }
            left += art.getWidth() - 1;
        }
    }

    private void passengers(Canvas canvas, int id, int left, int top, int car) {
        int[] windows = id == 12 ? EXPRESS : id == 13 ? PINK : id == 14 ? VINTAGE : BLUE;
        int start = (int) (trip.seed & 7) + trip.pass * 5 + trip.route + trip.leg * 3 + car * 4;
        int y = top + windows[0];
        for (int i = 0; i < 4; i++) {
            int face = (start + i) % 9;
            int x = left + windows[i + 3];
            int nod = ((Math.round(trip.visitorX) + 37 * face) & 127) < 38 ? 1 : 0;
            source.set(face * 10, 0, face * 10 + 10, 9 - nod);
            destination.set(x, y + nod, x + windows[1], y + windows[2]);
            brush.setColor(0xffffffff);
            canvas.drawBitmap(riders, source, destination, brush);
        }
    }

    private void smile(Canvas canvas, int front, int top) {
        int pose = trip.smile();
        if (trip.phase == RailJourney.GOODBYE || whistle > 0) pose = Math.max(pose, 2);
        brush.setColor(0xfffff9f1);
        canvas.drawRect(front + 63, top + 45, front + 80, top + 54, brush);
        source.set(18 * pose, 0, 18 * (pose + 1), 9);
        destination.set(front + 62, top + 45, front + 80, top + 54);
        canvas.drawBitmap(smiles, source, destination, null);
        if (pose >= 2) {
            brush.setColor(pose == 3 ? 0xbaff9487 : 0x7affab9e);
            rect.set(front + 55, top + 47, front + 62, top + 50);
            canvas.drawOval(rect, brush);
            rect.offset(25, 0);
            canvas.drawOval(rect, brush);
        }
    }

    private void train(Canvas canvas, int left) {
        int front = left + carriage.getWidth() - 2;
        int top = RAIL - engine.getHeight();
        canvas.drawBitmap(carriage, left, RAIL - carriage.getHeight(), null);
        canvas.drawBitmap(engine, front, top, null);
        wheels.train(canvas, front, left, RAIL, trip.distance);
        smile(canvas, front, top);
        if (whistle > 0 || landscape == 2) {
            float radius = whistle > 0 ? 6 + 3 * (float)Math.cos(whistle * 18) : 5;
            light(canvas, front + 68, top + 9, radius);
        }
        if (whistle > 0) {
            float radius = 9 + (.74f - whistle) * 13;
            brush.setStyle(Paint.Style.STROKE);
            brush.setStrokeWidth(1.7f);
            brush.setColor(0xffffefa3);
            brush.setAlpha(Math.min(255, (int) (whistle * 540)));
            rect.set(front + 68 - radius, top + 9 - radius, front + 68 + radius, top + 9 + radius);
            canvas.drawArc(rect, 210, 105, false, brush);
            rect.inset(-4, -4);
            canvas.drawArc(rect, 217, 91, false, brush);
            brush.setStrokeWidth(1);
            brush.setStyle(Paint.Style.FILL);
        }
        if (clock % 3.73f < .10f) {
            brush.setColor(0xfffff8f6);
            canvas.drawCircle(front + 59, top + 39.5f, 4.7f, brush);
            canvas.drawCircle(front + 82, top + 39.5f, 4.4f, brush);
            brush.setColor(0xff35213b);
            brush.setStyle(Paint.Style.STROKE);
            brush.setStrokeWidth(1.7f);
            rect.set(front + 55, top + 39, front + 63, top + 44);
            canvas.drawArc(rect, 195, 150, false, brush);
            rect.offset(23, 0);
            canvas.drawArc(rect, 195, 150, false, brush);
            brush.setStrokeWidth(1);
            brush.setStyle(Paint.Style.FILL);
        }
    }

    private void inWindow(Canvas canvas, int id, int seat, int window) {
        int top = RAIL - 31;
        if (trip.phase != RailJourney.RIDE) {
            canvas.drawBitmap(portraits[id], window - 12, top, null);
            return;
        }
        float motion = Math.min(1, trip.speed / 18);
        float nod = motion * .7f * (1 - (float)Math.cos(trip.distance * .083f + seat * 1.9f + id));
        float look = motion * .9f * (float)Math.sin(trip.distance * .044f + id * 1.7f);
        float wave = trip.wave(seat);
        float lift = smooth(Math.min(wave, 1 - wave) * 5);
        canvas.save();
        canvas.clipRect(window - 13, top, window + 13, top + 13);
        draw(canvas, portraits[id], window - 12 + look + lift, top + nod, 23, 13);
        if (lift > 0) {
            float x = window - 12 + 1.3f * (float)Math.sin(4 * Math.PI * wave);
            float y = top + 13 - 9 * lift;
            source.set(id * 8, 0, id * 8 + 8, 9);
            rect.set(x, y, x + 8, y + 9);
            canvas.drawBitmap(paws, source, rect, brush);
        }
        canvas.restore();
    }

    private void passenger(Canvas canvas, int i, int left) {
        int id = trip.guests[i];
        Bitmap guest = friends[id];
        int seat = trip.seat[i];
        int window = left + 24 + Math.max(0, seat) * 31;
        float progress = seat < 0 ? 0 : 1 - smooth(trip.hop[i] / RailJourney.HOP);
        if (trip.phase == RailJourney.GOODBYE) {
            progress = 1 - smooth((trip.farewell - i * .22f) / .64f);
        }
        if (progress >= 1) {
            inWindow(canvas, id, seat, window);
            return;
        }
        float platform = 40 + i * 80;
        float cx = platform + (window - platform) * progress;
        float h = 67 - 44 * progress;
        float w = h * guest.getWidth() / guest.getHeight();
        float hop = (float)Math.sin(Math.PI * progress);
        float top = 203 - 49 * progress - hop * 38;
        if (progress == 0) {
            brush.setColor(0x4c4a313e);
            rect.set(cx - w / 2, 261, cx + w / 2, 271);
            canvas.drawOval(rect, brush);
            float bounce = (float)Math.max(0, Math.sin(clock * 3.7f + i * 2));
            if (trip.phase == RailJourney.BOARD) {
                brush.setColor(0x75fff2a1);
                rect.inset(-3 * bounce, -1.5f);
                canvas.drawOval(rect, brush);
            }
            top -= bounce * (trip.phase == RailJourney.GOODBYE ? 7 : 3);
        }
        draw(canvas, guest, cx - w / 2, top, w, h);
    }

    private void progress(Canvas canvas) {
        float fraction = (trip.leg + trip.progress()) / trip.legs();
        rect.set(21, 231, 219, 246);
        brush.setColor(0xb0231b4d);
        canvas.drawRoundRect(rect, 8, 8, brush);
        rect.set(27, 236, 29 + 182 * fraction, 241);
        brush.setColor(0xffffd875);
        canvas.drawRoundRect(rect, 3, 3, brush);
        for (int i = 0; i <= trip.legs(); i++) {
            float x = 29 + 182 * i / trip.legs();
            brush.setColor(i <= trip.leg ? 0xffffe596 : 0xffdad4fa);
            canvas.drawCircle(x, 238.5f, 3, brush);
        }
        canvas.drawBitmap(marker, Math.round(12 + 182 * fraction), 224, null);
    }

    @Override protected void onDraw(Canvas canvas) {
        canvas.save();
        canvas.scale(getWidth()/240f, getHeight()/(float)HEIGHT);
        int offset = trip.backgroundOffset();
        int left = trip.trainLeft();
        int scroll = trip.trackOffset();
        canvas.drawBitmap(scenery, -offset, 0, null);
        brush.setColor(0xffffffff);
        season(canvas, offset);
        station(canvas, 38 - scroll, true);
        station(canvas, 38 + trip.length() - scroll, false);
        if (landscape == 4) {
            for (int x = -(scroll % bridge.getWidth()); x < 240; x += bridge.getWidth()) {
                canvas.drawBitmap(bridge, x, FAR_RAIL + 5, null);
            }
        }
        canvas.drawBitmap(backTrack, -(scroll % 12), FAR_RAIL - 1, null);
        pass(canvas);
        canvas.drawBitmap(frontTrack, -(scroll % 18), RAIL - 1, null);
        train(canvas, left);
        for (int i = 0; i < 3; i++) passenger(canvas, i, left);
        if (trip.phase == RailJourney.RIDE) progress(canvas);
        brush.setColor(0xff171452);
        canvas.drawPath(corners, brush);
        canvas.restore();
    }

    void whistle() {
        whistle = .74f;
        Sound.toot();
    }

    void board(int index) {
        if (trip.board(index)) {
            parent.updatePanel();
            Sound.note(index);
        } else Sound.tap();
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        float x = 240 * event.getX() / getWidth();
        float y = HEIGHT * event.getY() / getHeight();
        int index = Math.max(0, Math.min(2, (int) (x / 80)));
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            downPhase = trip.phase;
            startGuest = y >= 194 ? index : -1;
            if (trip.phase == RailJourney.RIDE) {
                if (y > FAR_RAIL && y < RAIL + 70) whistle();
                else Sound.tap();
            } else if (trip.phase == RailJourney.GOODBYE) Sound.tap();
        } else if (event.getActionMasked() == MotionEvent.ACTION_UP && downPhase == trip.phase) {
            if (trip.phase == RailJourney.BOARD) {
                if (startGuest >= 0) board(startGuest);
                else whistle();
            }
        }
        return true;
    }

    @Override public boolean performClick() {
        super.performClick();
        if (trip.phase == RailJourney.BOARD) {
            for (int i = 0; i < 3; i++) {
                if (trip.seat[i] == -1) { board(i); break; }
            }
        } else whistle();
        return true;
    }
}
