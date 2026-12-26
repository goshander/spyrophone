package local.kids;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RectF;
import android.widget.ImageView;

final class RoundedImage extends ImageView {
    private final Path outline = new Path();
    private final Path imageOutline = new Path();
    private final RectF bitmapBounds = new RectF();
    private final int radius;
    RoundedImage(Context context) { this(context, 3); }
    RoundedImage(Context context, int radius) {
        super(context);
        this.radius = radius;
        setSoundEffectsEnabled(false);
    }
    @Override protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        outline.reset();
        outline.addRoundRect(new RectF(0, 0, width, height), radius, radius, Path.Direction.CW);
    }
    @Override public void draw(Canvas canvas) {
        int saved = canvas.save();
        canvas.clipPath(outline);
        super.draw(canvas);
        canvas.restoreToCount(saved);
    }
    @Override protected void onDraw(Canvas canvas) {
        if (getDrawable() == null) return;
        bitmapBounds.set(getDrawable().getBounds());
        getImageMatrix().mapRect(bitmapBounds);
        bitmapBounds.offset(getPaddingLeft(), getPaddingTop());
        imageOutline.reset();
        imageOutline.addRoundRect(bitmapBounds, radius, radius, Path.Direction.CW);
        int saved = canvas.save();
        canvas.clipPath(imageOutline);
        super.onDraw(canvas);
        canvas.restoreToCount(saved);
    }
}
