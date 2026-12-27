package local.kids;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import javax.imageio.ImageIO;

public final class CollectionTest {
    private static void require(boolean good, String message) {
        if (!good) throw new AssertionError(message);
    }

    private static BufferedImage image(String name) throws Exception {
        return ImageIO.read(new File("res/drawable-nodpi/" + name + ".png"));
    }

    private static void steelWheel(int size) throws Exception {
        BufferedImage art = image("rail_wheel" + size);
        int frames = 32, r = size / 2;
        require(art.getWidth() == frames * size && art.getHeight() == size, "broken wheel strip");
        double[] axial = new double[frames], diagonal = new double[frames];
        for (int y = -r; y <= r; y++) for (int x = -r; x <= r; x++) {
            int alpha = art.getRGB(r + x, r + y) >>> 24;
            if (Math.abs(x) == r && Math.abs(y) == r) require(alpha < 12, "square wheel corner");
            for (int f = 0; f < frames; f++) {
                int pixel = art.getRGB(f * size + r + x, r + y);
                require((pixel >>> 24) == alpha, "wheel outline wobbled");
                if (Math.hypot(x, y) >= r - .5) continue;
                int light = (pixel >>> 8) & 255;
                axial[f] += light * (x * x - y * y);
                diagonal[f] += light * 2 * x * y;
            }
        }
        // remove stationary lighting, then measure the crossbar angle modulo a half turn
        double a = Arrays.stream(axial).average().getAsDouble();
        double b = Arrays.stream(diagonal).average().getAsDouble();
        double previous = Math.atan2(diagonal[frames - 1] - b, axial[frames - 1] - a);
        for (int f = 0; f < frames; f++) {
            double angle = Math.atan2(diagonal[f] - b, axial[f] - a);
            double step = Math.toDegrees(Math.IEEEremainder(angle - previous, Math.PI * 2)) / 2;
            require(step > 8 && step < 15, "wheel paused, skipped or reversed at frame " + f);
            previous = angle;
        }
    }

    public static void main(String[] args) throws Exception {
        steelWheel(13);
        steelWheel(11);
        Set<Integer> ids = new HashSet<Integer>();
        Set<Integer> pixels = new HashSet<Integer>();
        require(PuzzleArt.PICTURES.length == 60, "expected 60 distinct pictures");
        for (int id : PuzzleArt.PICTURES) {
            require(ids.add(id), "duplicate resource in puzzle deck");
            String name = null;
            for (java.lang.reflect.Field field : R.drawable.class.getFields()) {
                if (field.getInt(null) == id) name = field.getName();
            }
            BufferedImage art = image(name);
            require(art.getWidth() == 240 && art.getHeight() == 240, "incorrect shape " + name);
            require(pixels.add(Arrays.hashCode(art.getRGB(0,0,240,240,null,0,240))), "duplicate picture " + name);
        }
        require(PuzzleArt.ANIMALS.length == 36 && PuzzleArt.ANIMALS.length == PuzzleArt.ANIMAL_NAMES.length,
                "missing animal or label");
        Set<String> names = new HashSet<String>();
        for (int i = 0; i < PuzzleArt.ANIMALS.length; i++) {
            require(ids.add(PuzzleArt.ANIMALS[i]), "duplicate animal resource");
            require(names.add(PuzzleArt.ANIMAL_NAMES[i]), "duplicate animal name");
            require(PuzzleArt.ANIMALS[i] == R.drawable.class.getField("animal" + i).getInt(null),
                    "wrong portrait number");
            BufferedImage art = image("animal" + i);
            require(art.getWidth() == 108 && art.getHeight() == 108, "unexpected animal scale");
            require(pixels.add(Arrays.hashCode(art.getRGB(0,0,108,108,null,0,108))), "duplicate portrait");
        }
        for (int i = 0; i < PairDeck.CATALOG_SIZE; i++) {
            require(ids.add(R.drawable.class.getField("pair" + i).getInt(null)), "shared pair illustration");
            BufferedImage art = image("pair" + i);
            require(art.getWidth() == 108 && art.getHeight() == 108, "unexpected card scale");
            for (int x : new int[]{0,107}) for (int y : new int[]{0,107}) {
                require((art.getRGB(x,y) >>> 24) == 0, "square card corner");
            }
            require(pixels.add(Arrays.hashCode(art.getRGB(0,0,108,108,null,0,108))), "duplicate card");
        }
        for (int i = 0; i < 10; i++) {
            BufferedImage hero = image("spyro" + i);
            require(hero.getWidth() == 88 && hero.getHeight() == 64, "wrong wing pose size");
            require(pixels.add(Arrays.hashCode(hero.getRGB(0,0,88,64,null,0,88))), "duplicate wing pose");
            for (int x = 0; x < 88; x++) for (int y : new int[]{0,63}) {
                require((hero.getRGB(x,y) >>> 24) < 52, "clipped wing");
            }
            require((hero.getRGB(73,22) >>> 24) == 255, "eye moved between poses");
        }
        for (String tile : new String[]{"sky", "day_sky", "night_sky"}) {
            BufferedImage sky = image(tile);
            require(sky.getWidth() == 960 && sky.getHeight() == 320, "mismatched sky aspect");
            for (int i = 0; i < sky.getHeight(); i++) {
                require(sky.getRGB(0, i) == sky.getRGB(sky.getWidth() - 1, i), "sky seam in " + tile);
            }
        }

        int[] palette = {0xffed588b, 0xffff9756, 0xff5898ed};
        require(BookCatalog.PICTURES.length == 48 && BookCatalog.ORDER.length == 48
                && BookCatalog.ORDER.length % BookCatalog.PAGE_SIZE == 0, "missing album page");
        Set<Integer> album = new HashSet<Integer>();
        int sheet = 0;
        for (int i = 0; i < BookCatalog.PICTURES.length; i++) {
            require(sheet >= 0 && sheet < BookCatalog.PICTURES.length && album.add(sheet), "album cycle");
            sheet = BookCatalog.next(sheet);
            require(BookCatalog.PICTURES[i] == R.drawable.class.getField("line" + i).getInt(null),
                    "saved sheet no longer corresponds to its artwork");
            BufferedImage art = image("line" + i);
            int w = art.getWidth(), h = art.getHeight();
            int[] original = art.getRGB(0, 0, w, h, null, 0, w);
            require(pixels.add(Arrays.hashCode(original)), "duplicate coloring page");
            int minRequired = i < 8 ? Math.max(12, original.length / 1600) : 100;
            ColorRegions page = new ColorRegions(w, h, original, palette, null, minRequired);
            require(!page.complete() && !page.canUndo(), "blank page state");
            require(!page.fill(0, 0, 0), "page background must be protected");
            int count = 0;
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    if (!page.fill(x, y, 0)) continue;
                    if (count++ == 0) {
                        String red = page.save();
                        require(page.fill(x, y, 1), "recolor failed");
                        page.undo();
                        require(page.save().equals(red), "undo mismatch");
                    }
                }
            }
            require(page.complete() && count >= (i < 8 ? 6 : 4), "not enough separate fill areas on sheet " + i);
            int[] current = new int[w * h], restored = new int[w * h];
            page.draw(current);
            ColorRegions reopened = new ColorRegions(w, h, original, palette, page.save(), minRequired);
            reopened.draw(restored);
            require(reopened.complete() && Arrays.equals(current, restored), "restored artwork changed");
            for (int p = 0; p < original.length; p++) {
                if ((original[p] & 0xffffff) == 0) require(current[p] == original[p], "painted over outline");
            }
            while (page.canUndo()) page.undo();
            page.draw(current);
            require(Arrays.equals(original, current), "undo must restore page");
        }
        require(sheet == 0, "broken album wrap");
        System.out.println("Two 32-frame wheel cycles, 60 puzzles, 36 animals, 48 rounded pairs, 10 wing poses, seamless skies and 48 coloring pages passed");
    }
}
