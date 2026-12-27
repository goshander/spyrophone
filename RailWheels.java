package local.kids;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;

final class RailWheels {
    private static final int FRAMES = 32;
    private static final int[][] HUBS = {
        {30, 38, 55, 63}, {27, 35, 52, 60}, {40, 54, 62}, {28, 35, 55, 61},
        {30, 37, 54, 61}, {28, 36, 54, 62}, {26, 35, 43}, {15, 21, 49, 55},
        {15, 40}, {16, 48}, {15, 47}, {15, 48}, {15, 21, 49, 55},
        {15, 21, 49, 55}, {15, 21, 49, 55}
    };
    private final Paint metal = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Rect slice = new Rect();
    private final Rect target = new Rect();
    private final Bitmap lead;
    private final Bitmap coach;
    private final Bitmap driver = strip(9);
    private final Bitmap bogie = strip(5);
    private final float[] crankX = new float[FRAMES], crankY = new float[FRAMES];

    RailWheels(Bitmap lead, Bitmap coach) {
        this.lead = lead;
        this.coach = coach;
        for (int i = 0; i < FRAMES; i++) {
            double angle = 2 * Math.PI * i / FRAMES;
            crankX[i] = 2.4f * (float) Math.cos(angle);
            crankY[i] = 2.4f * (float) Math.sin(angle);
        }
    }

    // a brass counterweight helps the small passing wheels stand out
    private Bitmap strip(int size) {
        Bitmap sheet = Bitmap.createBitmap(size * FRAMES, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(sheet);
        float c = size * .5f;
        float rim = c - .95f;
        RectF inset = new RectF(-rim + .45f, -rim + .45f, rim - .45f, rim - .45f);
        for (int i = 0; i < FRAMES; i++) {
            canvas.save();
            canvas.translate(i * size + c, c);
            metal.setColor(0xff14172d);
            canvas.drawCircle(0, 0, c - .1f, metal);
            if (size > 5) {
                metal.setColor(0xff9aabc6);
                canvas.drawCircle(0, 0, rim, metal);
                metal.setColor(0xff253352);
                canvas.drawCircle(0, 0, rim - .8f, metal);
            }
            canvas.rotate(360f * i / FRAMES);
            if (size > 5) {
                metal.setStrokeWidth(1);
                metal.setColor(0xffccdcf0);
                canvas.drawLine(0, -rim, 0, rim, metal);
                canvas.drawLine(-rim, 0, 0, 0, metal);
                metal.setColor(0xffffa933);
                canvas.drawArc(inset, -46, 92, true, metal);
                metal.setColor(0xfffff1af);
                canvas.drawCircle(rim * .62f, 0, .8f, metal);
            } else {
                metal.setColor(0xffffd677);
                canvas.drawCircle(1.3f, 0, .89f, metal);
            }
            metal.setColor(0xffeff8ff);
            canvas.drawCircle(0, 0, .72f, metal);
            canvas.restore();
        }
        return sheet;
    }

    private static int frame(float travel, int circumference) {
        return Math.round(travel * FRAMES / circumference) & (FRAMES - 1);
    }

    private void wheel(Canvas canvas, Bitmap strip, int index, int x, int y) {
        int size = strip.getHeight();
        index &= FRAMES - 1;
        slice.set(index * size, 0, (index + 1) * size, size);
        int left = x - size / 2, top = y - size / 2;
        target.set(left, top, left + size, top + size);
        canvas.drawBitmap(strip, slice, target, null);
    }

    void train(Canvas canvas, int front, int back, int rail, float travel) {
        int index = frame(travel, 36);
        wheel(canvas, lead, index, front + 14, rail - 7);
        wheel(canvas, lead, index + 4, front + 40, rail - 7);
        wheel(canvas, coach, index + 6, back + 21, rail - 6);
        wheel(canvas, coach, index + 10, back + 89, rail - 6);
    }

    void visitor(Canvas canvas, int id, int left, int rail, float travel) {
        int[] hubs = HUBS[id];
        boolean large = id >= 8 && id <= 11;
        if (id == 6) {
            steam(canvas, left, rail - 6, frame(travel, 29));
            return;
        }
        int y = rail - (large ? (id == 8 ? 5 : 6) : id == 12 ? 3 : 4);
        int index = frame(travel, large ? 30 : 19);
        for (int x : hubs) wheel(canvas, large ? driver : bogie, index, left + x, y);
    }

    private void steam(Canvas canvas, int left, int y, int index) {
        // cover the parked rod, then pin the moving rod to the three revolving drivers
        metal.setColor(0xff171629);
        canvas.drawRect(left + 25, y - 1, left + 45, y + 2, metal);
        for (int x : HUBS[6]) wheel(canvas, driver, index, left + x, y);
        float start = left + 26.5f + crankX[index], height = y + .5f + crankY[index];
        metal.setStrokeWidth(2.4f);
        metal.setColor(0xff472431);
        canvas.drawLine(start, height, start + 17, height, metal);
        metal.setStrokeWidth(1.3f);
        metal.setColor(0xffecf4ff);
        canvas.drawLine(start, height, start + 17, height, metal);
        metal.setColor(0xffffc452);
        for (int x : HUBS[6]) canvas.drawCircle(start + x - 26, height, 1.25f, metal);
    }
}
