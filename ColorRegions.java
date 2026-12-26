package local.kids;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;

final class ColorRegions {
    private static final int PAPER_THRESHOLD = 218;
    private static final int MIN_TARGET = 8;
    private static final int DEFAULT_UNDO_LIMIT = 24;
    private final int width;
    private final int height;
    private final int[] source;
    private final int[] regions;
    private final int[] paintRegions;
    private final boolean[] essential;
    private final int[] colors;
    private final int[] palette;
    private final int undoLimit;
    private final ArrayDeque<Stroke> history = new ArrayDeque<Stroke>();

    ColorRegions(int width, int height, int[] source, int[] palette, String saved) {
        this(width, height, source, palette, saved, Math.max(12, source.length / 1600));
    }

    ColorRegions(int width, int height, int[] source, int[] palette, String saved, int minRequiredArea) {
        this.width = width;
        this.height = height;
        this.source = source;
        this.palette = palette;
        regions = new int[source.length];
        int[] queue = new int[source.length];
        ArrayList<Boolean> large = new ArrayList<Boolean>();
        large.add(Boolean.FALSE);
        for (int start = 0; start < regions.length; start++) {
            if (regions[start] != 0 || !paper(start)) continue;
            int id = large.size();
            int size = 1;
            boolean exterior = false;
            queue[0] = start;
            regions[start] = id;
            for (int i = 0; i < size; i++) {
                int pixel = queue[i];
                int x = pixel % width;
                int y = pixel / width;
                exterior |= x == 0 || x == width - 1 || y == 0 || y == height - 1;
                if (x > 0) size = visit(pixel - 1, id, queue, size);
                if (x + 1 < width) size = visit(pixel + 1, id, queue, size);
                if (y > 0) size = visit(pixel - width, id, queue, size);
                if (y + 1 < height) size = visit(pixel + width, id, queue, size);
            }
            if (exterior || size < MIN_TARGET || size > regions.length * 0.9f) {
                for (int i = 0; i < size; i++) regions[queue[i]] = -1;
            } else {
                large.add(Boolean.valueOf(size >= minRequiredArea));
            }
        }
        paintRegions = regions.clone();
        for (int i = 0; i < paintRegions.length; i++) {
            if (paintRegions[i] != 0 || shade(source[i]) == 0) continue;
            int x = i % width;
            int y = i / width;
            paintRegions[i] = neighboringRegion(x, y);
        }
        colors = new int[large.size()];
        undoLimit = Math.max(DEFAULT_UNDO_LIMIT, (colors.length - 1) * 2);
        essential = new boolean[large.size()];
        Arrays.fill(colors, -1);
        for (int i = 1; i < essential.length; i++) essential[i] = large.get(i).booleanValue();
        if (saved != null && saved.length() == colors.length - 1) {
            for (int i = 1; i < colors.length; i++) {
                int color = saved.charAt(i - 1) - 'a';
                if (color >= 0 && color < palette.length) colors[i] = color;
            }
        }
    }

    private boolean paper(int index) {
        return shade(source[index]) >= PAPER_THRESHOLD;
    }

    private static int shade(int pixel) {
        return Math.min((pixel >> 16) & 255, Math.min((pixel >> 8) & 255, pixel & 255));
    }

    private int visit(int pixel, int id, int[] queue, int size) {
        if (regions[pixel] != 0 || !paper(pixel)) return size;
        regions[pixel] = id;
        queue[size] = pixel;
        return size + 1;
    }

    private int neighboringRegion(int x, int y) {
        int region = 0;
        for (int row = Math.max(0, y - 1); row <= Math.min(height - 1, y + 1); row++) {
            for (int column = Math.max(0, x - 1); column <= Math.min(width - 1, x + 1); column++) {
                int adjacent = regions[row * width + column];
                if (adjacent < 0 || adjacent > 0 && region > 0 && adjacent != region) return 0;
                if (adjacent > 0) region = adjacent;
            }
        }
        return region;
    }

    boolean fill(int x, int y, int color) {
        if (x < 0 || y < 0 || x >= width || y >= height || color < 0 || color >= palette.length) return false;
        int region = paintRegions[y * width + x];
        if (region <= 0 || colors[region] == color) return false;
        if (history.size() == undoLimit) history.removeFirst();
        history.addLast(new Stroke(region, colors[region]));
        colors[region] = color;
        return true;
    }

    boolean canUndo() {
        return !history.isEmpty();
    }

    void undo() {
        Stroke stroke = history.pollLast();
        if (stroke != null) colors[stroke.region] = stroke.color;
    }

    boolean complete() {
        boolean any = false;
        for (int region = 1; region < colors.length; region++) {
            if (!essential[region]) continue;
            if (colors[region] < 0) return false;
            any = true;
        }
        return any;
    }

    String save() {
        StringBuilder saved = new StringBuilder(colors.length - 1);
        for (int i = 1; i < colors.length; i++) {
            saved.append(colors[i] < 0 ? '-' : (char) ('a' + colors[i]));
        }
        return saved.toString();
    }

    void draw(int[] pixels) {
        for (int i = 0; i < pixels.length; i++) {
            int region = paintRegions[i];
            int color = region > 0 ? colors[region] : -1;
            pixels[i] = color < 0 ? source[i] : tint(palette[color], shade(source[i]));
        }
    }

    private static int tint(int color, int shade) {
        int red = ((color >> 16) & 255) * shade / 255;
        int green = ((color >> 8) & 255) * shade / 255;
        int blue = (color & 255) * shade / 255;
        return 0xff000000 | red << 16 | green << 8 | blue;
    }

    private static final class Stroke {
        final int region;
        final int color;

        Stroke(int region, int color) {
            this.region = region;
            this.color = color;
        }
    }
}
