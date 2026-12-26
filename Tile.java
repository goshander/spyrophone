package local.kids;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.TextView;

class Tile extends TextView {
    private static Typeface font;
    static Typeface font(Context context) {
        if (font == null) font = Typeface.createFromAsset(context.getAssets(), "kurale.ttf");
        return font;
    }

    Tile(Context context) {
        super(context);
        setSoundEffectsEnabled(false);
        setTypeface(font(context), Typeface.BOLD);
        setGravity(Gravity.CENTER);
        setFocusable(true);
        setIncludeFontPadding(false);
        setTextColor(Color.WHITE);
        setTextSize(0, 20);
    }

    void jewel(int color) {
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{color | 0x303030, color, 0xff000000 | ((color & 0xfefefe) >> 1)});
        bg.setCornerRadius(18);
        bg.setStroke(3, 0xffffce66);
        setBackgroundDrawable(bg);
    }

    public void draw(Canvas canvas) {
        canvas.save();
        if (isPressed() || (isFocused() && !isInTouchMode())) canvas.scale(.94f,.94f,getWidth()/2f,getHeight()/2f);
        super.draw(canvas);

        canvas.restore();
    }
}
