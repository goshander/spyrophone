package local.kids;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Bundle;
import android.graphics.drawable.GradientDrawable;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.FrameLayout;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import static local.kids.BookCatalog.*;

public class ColorBook extends Activity {
    private static final int ORIGINAL_PICTURES = 8;
    private static final int MIN_NEW_REQUIRED_AREA = 100;
    private static final int[] PALETTE = {
        0xffed588b, 0xffff9756, 0xffffde5a, 0xff78d26a, 0xff5898ed, 0xffab7dfa,
        0xffe53640, 0xffac6847, 0xff249458, 0xff45e1d5, 0xff4349b9, 0xffffffff
    };
    private static final String[] NAMES = {
        "Розовый", "Оранжевый", "Желтый", "Зеленый", "Голубой", "Сиреневый",
        "Красный", "Коричневый", "Темно-зеленый", "Бирюзовый", "Синий", "Белый"
    };
    private final Swatch[] swatches = new Swatch[PALETTE.length];
    private SharedPreferences preferences;
    private FrameLayout pages;
    private LinearLayout drawing;
    private LinearLayout album;
    private int albumPage;
    private Paper paper;
    private Tile undo;
    private Bitmap bitmap;
    private int[] pixels;
    private ColorRegions regions;
    private int picture;
    private int color;
    private boolean previewDirty;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        preferences = getSharedPreferences("color-book", MODE_PRIVATE);
        picture = preferences.getInt("picture", 0);
        if (picture < 0 || picture >= PICTURES.length) picture = 0;
        if (state != null) {
            int savedColor = state.getInt("color", 0);
            if (savedColor >= 0 && savedColor < PALETTE.length) color = savedColor;
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(5, 3, 5, 3);
        root.setBackgroundColor(0xff171452);
        drawing = root;
        pages = new FrameLayout(this);
        pages.addView(drawing, new FrameLayout.LayoutParams(-1, -1));
        setContentView(pages);

        LinearLayout toolbar = new LinearLayout(this);
        root.addView(toolbar, new LinearLayout.LayoutParams(-1, 44));
        Tile back = action(toolbar, "Назад", 56);
        undo = action(toolbar, "Отмена", 65);
        Tile browse = action(toolbar, "Альбом", 65);
        Tile next = action(toolbar, "»", 36);
        next.setTextSize(0, 24);
        next.setContentDescription("Следующий рисунок");
        browse.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                Sound.tap();
                showAlbum(albumPage);
            }
        });
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                Sound.tap();
                finish();
            }
        });
        undo.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                if (!regions.canUndo()) return;
                regions.undo();
                Sound.tap();
                saveDrawing();
            }
        });
        next.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                Sound.tap();
                selectDrawing(BookCatalog.next(picture));
            }
        });

        paper = new Paper();
        root.addView(paper, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout palette = null;
        for (int i = 0; i < swatches.length; i++) {
            if (i % 6 == 0) {
                palette = new LinearLayout(this);
                root.addView(palette, new LinearLayout.LayoutParams(-1, 38));
            }
            final int choice = i;
            Swatch swatch = new Swatch(i);
            swatch.setFocusable(true);
            swatch.setSoundEffectsEnabled(false);
            swatch.setOnClickListener(new View.OnClickListener() {
                public void onClick(View view) {
                    color = choice;
                    Sound.tap();
                    updateSwatches();
                }
            });
            swatches[i] = swatch;
            palette.addView(swatch, new LinearLayout.LayoutParams(0, -1, 1));
        }
        updateSwatches();
        loadDrawing();
        albumPage = state == null ? 0 : state.getInt("albumPage", 0);
        if (state != null && state.getBoolean("albumShown", false)) showAlbum(albumPage);
    }

    private void selectDrawing(int sheet) {
        hideAlbum();
        albumPage = indexOf(sheet) / PAGE_SIZE;
        if (sheet == picture) return;
        storePreview();
        picture = sheet;
        preferences.edit().putInt("picture", picture).apply();
        loadDrawing();
    }

    private void hideAlbum() {
        if (album != null) {
            pages.removeView(album);
            album = null;
        }
        drawing.setVisibility(View.VISIBLE);
    }

    private void showAlbum(int page) {
        final int count = ORDER.length / PAGE_SIZE;
        albumPage = (page + count) % count;
        if (album != null) pages.removeView(album);
        drawing.setVisibility(View.GONE);
        album = new LinearLayout(this);
        album.setOrientation(LinearLayout.VERTICAL);
        album.setBackgroundColor(0xff171452);
        album.setPadding(4, 2, 4, 2);
        LinearLayout header = new LinearLayout(this);
        album.addView(header, new LinearLayout.LayoutParams(-1, 41));
        Tile close = action(header, "Назад", 70);
        close.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                Sound.tap();
                hideAlbum();
            }
        });
        Tile title = new Tile(this);
        title.setText("Мой альбом");
        title.setTextColor(0xffffedbe);
        title.setFocusable(false);
        header.addView(title, new LinearLayout.LayoutParams(0, -1, 160));
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 2;
        LinearLayout row = null;
        for (int i = 0; i < PAGE_SIZE; i++) {
            if (i % 3 == 0) {
                row = new LinearLayout(this);
                album.addView(row, new LinearLayout.LayoutParams(-1, 0, 1));
            }
            final int sheet = ORDER[albumPage * PAGE_SIZE + i];
            RoundedImage card = new RoundedImage(this, 7);
            card.setFocusable(true);
            card.setContentDescription("Раскраска " + (sheet + 1));
            card.setPadding(3, 3, 3, 3);
            GradientDrawable border = new GradientDrawable();
            border.setCornerRadius(7);
            border.setColor(0xffffffff);
            if (sheet == picture) {
                border.setStroke(3, 0xffffbf39);
                card.setImageBitmap(bitmap);
            } else {
                Bitmap painted = null;
                if (hasPaint(sheet)) {
                    border.setStroke(3, 0xff62dcdc);
                    File file = previewFile(sheet);
                    if (file != null && file.isFile()) painted = BitmapFactory.decodeFile(file.getPath());
                }
                card.setImageBitmap(painted != null ? painted
                        : BitmapFactory.decodeResource(getResources(), PICTURES[sheet], options));
            }
            card.setBackgroundDrawable(border);
            card.setOnClickListener(new View.OnClickListener() {
                public void onClick(View view) {
                    Sound.tap();
                    selectDrawing(sheet);
                }
            });
            LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(0, -1, 1);
            size.setMargins(2, 2, 2, 2);
            row.addView(card, size);
        }
        LinearLayout footer = new LinearLayout(this);
        album.addView(footer, new LinearLayout.LayoutParams(-1, 42));
        Tile prev = action(footer, "«", 70);
        prev.setContentDescription("Предыдущая страница");
        prev.setTextSize(0, 25);
        Tile number = new Tile(this);
        number.setText((albumPage + 1) + " / " + count);
        number.setTextColor(0xffffedbe);
        number.setFocusable(false);
        footer.addView(number, new LinearLayout.LayoutParams(0, -1, 88));
        Tile next = action(footer, "»", 70);
        next.setTextSize(0, 25);
        next.setContentDescription("Следующая страница");
        prev.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                Sound.tap();
                showAlbum(albumPage - 1);
            }
        });
        next.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                Sound.tap();
                showAlbum(albumPage + 1);
            }
        });
        pages.addView(album, new FrameLayout.LayoutParams(-1, -1));
    }

    private Tile action(LinearLayout toolbar, String title, int weight) {
        Tile button = new Tile(this);
        button.setText(title);
        button.setTextSize(0, 14);
        button.setSingleLine(true);
        button.jewel(0xff653bb3);
        LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(0, -1, weight);
        size.setMargins(1, 0, 1, 0);
        toolbar.addView(button, size);
        return button;
    }

    private void updateSwatches() {
        for (int i = 0; i < swatches.length; i++) {
            swatches[i].setContentDescription(NAMES[i] + (i == color ? ", выбран" : ""));
            swatches[i].invalidate();
        }
    }

    private String drawingKey() {
        return "sheet-" + picture;
    }

    private boolean hasPaint(int sheet) {
        String saved = preferences.getString("sheet-" + sheet, "");
        for (int i = 0; i < saved.length(); i++) if (saved.charAt(i) != '-') return true;
        return false;
    }

    private File previewFile(int sheet) {
        File directory = getCacheDir();
        return directory == null ? null : new File(directory, "drawing-" + sheet + ".png");
    }

    // a tiny disposable preview keeps the album from flood-filling twelve full pictures at once
    private void storePreview() {
        if (!previewDirty) return;
        previewDirty = false;
        File file = previewFile(picture);
        if (file == null) return;
        if (!hasPaint(picture)) {
            file.delete();
            return;
        }
        Bitmap small = Bitmap.createScaledBitmap(bitmap, 56, 56, true);
        try {
            FileOutputStream output = new FileOutputStream(file);
            try {
                if (!small.compress(Bitmap.CompressFormat.PNG, 100, output)) file.delete();
            } finally {
                output.close();
            }
        } catch (IOException ignored) {
            file.delete();
        } finally {
            if (small != bitmap) small.recycle();
        }
    }

    private void loadDrawing() {
        Bitmap source = BitmapFactory.decodeResource(getResources(), PICTURES[picture]);
        int width = source.getWidth();
        int height = source.getHeight();
        int[] original = new int[width * height];
        source.getPixels(original, 0, width, 0, 0, width, height);
        source.recycle();
        String saved = preferences.getString(drawingKey(), null);
        regions = picture < ORIGINAL_PICTURES
                ? new ColorRegions(width, height, original, PALETTE, saved)
                : new ColorRegions(width, height, original, PALETTE, saved, MIN_NEW_REQUIRED_AREA);
        if (bitmap == null || bitmap.getWidth() != width || bitmap.getHeight() != height) {
            bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            pixels = new int[original.length];
        }
        refreshDrawing();
    }

    private void refreshDrawing() {
        regions.draw(pixels);
        bitmap.setPixels(pixels, 0, bitmap.getWidth(), 0, 0, bitmap.getWidth(), bitmap.getHeight());
        paper.setContentDescription("Раскраска " + (picture + 1) + " из " + PICTURES.length);
        paper.invalidate();
        undo.setEnabled(regions.canUndo());
        undo.setTextColor(regions.canUndo() ? 0xffffffff : 0xffb7aed3);
    }

    private void saveDrawing() {
        preferences.edit().putString(drawingKey(), regions.save()).apply();
        previewDirty = true;
        refreshDrawing();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putInt("color", color);
        state.putInt("albumPage", albumPage);
        state.putBoolean("albumShown", album != null);
        super.onSaveInstanceState(state);
    }

    @Override protected void onResume() {
        super.onResume();
        Sound.resume(this);
    }

    @Override protected void onPause() {
        Sound.pause();
        storePreview();
        super.onPause();
    }

    private final class Paper extends View {
        private final RectF bounds = new RectF();
        private final Matrix transform = new Matrix();
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private Bitmap drawnBitmap;
        private BitmapShader shader;
        private boolean tracking;
        private float startX;
        private float startY;

        Paper() {
            super(ColorBook.this);
        }

        @Override protected void onDraw(Canvas canvas) {
            if (bitmap == null) return;
            if (drawnBitmap != bitmap) {
                drawnBitmap = bitmap;
                shader = new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                paint.setShader(shader);
            }
            float scale = Math.min((getWidth() - 8f) / bitmap.getWidth(), (getHeight() - 8f) / bitmap.getHeight());
            if (scale <= 0) return;
            float width = bitmap.getWidth() * scale;
            float height = bitmap.getHeight() * scale;
            float left = (getWidth() - width) / 2f;
            float top = (getHeight() - height) / 2f;
            bounds.set(left, top, left + width, top + height);
            transform.setScale(scale, scale);
            transform.postTranslate(left, top);
            shader.setLocalMatrix(transform);
            canvas.drawRoundRect(bounds, 12, 12, paint);
        }

        @Override public boolean onTouchEvent(MotionEvent event) {
            float x = event.getX();
            float y = event.getY();
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    tracking = bounds.contains(x, y);
                    startX = x;
                    startY = y;
                    return tracking;
                case MotionEvent.ACTION_UP:
                    boolean tapped = tracking && Math.abs(startX - x) <= 16 && Math.abs(startY - y) <= 16;
                    tracking = false;
                    if (tapped && bounds.contains(x, y)) colorAt(x, y);
                    return true;
                case MotionEvent.ACTION_POINTER_DOWN:
                case MotionEvent.ACTION_CANCEL:
                    tracking = false;
                    return true;
                default:
                    return true;
            }
        }

        private void colorAt(float x, float y) {
            int column = (int) ((x - bounds.left) * bitmap.getWidth() / bounds.width());
            int row = (int) ((y - bounds.top) * bitmap.getHeight() / bounds.height());
            boolean alreadyComplete = regions.complete();
            if (regions.fill(column, row, color)) {
                if (!alreadyComplete && regions.complete()) Sound.win();
                else Sound.tap();
                saveDrawing();
            } else {
                Sound.tap();
            }
        }
    }

    private final class Swatch extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int index;

        Swatch(int index) {
            super(ColorBook.this);
            this.index = index;
        }

        @Override protected void onFocusChanged(boolean focused, int direction, android.graphics.Rect bounds) {
            super.onFocusChanged(focused, direction, bounds);
            invalidate();
        }

        @Override protected void onDraw(Canvas canvas) {
            float x = getWidth() / 2f;
            float y = getHeight() / 2f;
            float radius = Math.max(0, Math.min(x, y) - 5);
            paint.setColor(isFocused() || index == color ? 0xfffdf4d7 : 0xff5d5198);
            canvas.drawCircle(x, y, radius, paint);
            paint.setColor(PALETTE[index]);
            canvas.drawCircle(x, y, Math.max(0, radius - (index == color ? 4 : 2)), paint);
            if (index == color) {
                paint.setColor(index >= 6 && index != 9 && index != 11 ? 0xffffffff : 0xff2e2257);
                paint.setStrokeWidth(3.5f);
                paint.setStrokeCap(Paint.Cap.ROUND);
                canvas.drawLine(x - 6, y, x - 2, y + 4, paint);
                canvas.drawLine(x - 2, y + 4, x + 7, y - 5, paint);
            }
        }
    }

    @Override public void onBackPressed() {
        Sound.tap();
        if (album != null) hideAlbum();
        else super.onBackPressed();
    }
}
