package io.github.imnotstable.msc.textures;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A review of textures and a pack in the shape of the build review (ADR 0131): measurements of what is drawn, never a
 * target look, and every finding names its fix. List only: no finding stops a pack build.
 */
public final class TextureReview {
    /** One finding: a short name, what was measured, and the fix that changes the measurement. */
    public record Finding(String name, String measured, String fix) {
        /** The short form the open-review list shows. */
        public String shortText() {
            return name + " " + measured;
        }

        @Override
        public String toString() {
            return name + ": " + measured + ". Fix: " + fix;
        }
    }

    /** Share of opaque pixels unlike all their neighbours above which a texture is speckled. */
    static final double SPECKLE = 0.30;
    /** Shortest same-colour diagonal run that counts as a drawn stroke (3 let 4-colour noise pass; p77). */
    static final int STROKE_RUN = 4;
    /** Share one colour may take of the opaque pixels. */
    static final double FLAT = 0.70;
    /** Spread of brightness (5th to 95th percentile, 0-255) below which a texture is mush at 16 px. */
    static final int MIN_CONTRAST = 32;
    /** Most see-through pixels a block texture may have before they read as holes. */
    static final double HOLES = 0.25;
    /** Taller than a line of text, a glyph overlaps the line above it. */
    static final int HUD_LINE = 9;
    /** Smallest textures judged: under 64 opaque pixels there is nothing to measure. */
    private static final int MIN_PIXELS = 64;

    private static final Pattern TEXTURE = Pattern.compile("assets/([^/]+)/textures/((?:block|item)/.+)\\.png");
    private static final Pattern MODEL = Pattern.compile("assets/([^/]+)/models/((?:block|item)/.+)\\.json");
    private static final Pattern FONT = Pattern.compile("assets/[^/]+/font/.+\\.json");

    private TextureReview() {
    }

    /**
     * The findings for one texture. Animated strips are judged on their first frame; {@code block} adds the checks
     * that only a tiling block needs.
     */
    public static List<Finding> texture(Texture strip, boolean block) {
        Texture t = strip.height() > strip.width() && strip.height() % strip.width() == 0 ? frame(strip) : strip;
        List<Finding> out = new ArrayList<>();
        int opaque = t.opaqueCount();
        if (opaque >= MIN_PIXELS) {
            colors(t, opaque, out);
            double speckle = speckle(t, opaque);
            if (speckle > SPECKLE) {
                out.add(new Finding("speckle", pct(speckle) + " of pixels differ from every neighbour",
                        "draw in clusters: grow each tone into 2-4 pixel patches or lines (grain, strata), not "
                                + "single pixels; texture rows= again"));
            }
            if (out.stream().noneMatch(f -> f.name().equals("flat fill"))) {
                int spread = contrast(t);
                if (spread < MIN_CONTRAST) {
                    out.add(new Finding("low contrast", "brightness spread " + spread + " of 255",
                            "darken the shadow tone and lighten the highlight until they differ by at least "
                                    + MIN_CONTRAST + "; it must read at 16 px"));
                }
            }
        }
        if (block) {
            holes(t, out);
            seams(t, opaque, out);
        }
        return out;
    }

    private static void colors(Texture t, int opaque, List<Finding> out) {
        Map<Integer, Integer> uses = new HashMap<>();
        for (int y = 0; y < t.height(); y++) {
            for (int x = 0; x < t.width(); x++) {
                int c = t.get(x, y);
                if (Colors.alpha(c) != 0) {
                    uses.merge(c, 1, Integer::sum);
                }
            }
        }
        int top = uses.values().stream().max(Integer::compare).orElse(0);
        if ((double) top / opaque > FLAT) {
            out.add(new Finding("flat fill", pct((double) top / opaque) + " of pixels are one colour",
                    "add 2 more tones (a darker and a lighter one) and place them as grain, scratches or a "
                            + "dither; texture rows= again"));
            return;
        }
        int most = Math.max(24, t.width() * 3 / 2);
        if (uses.size() > most) {
            out.add(new Finding("too many colors", uses.size() + " colors in " + t.width() + " px (at most " + most + ")",
                    "merge near-identical tones into a 4-8 colour palette"));
        } else if (uses.size() < 3 && t.width() >= 16) {
            out.add(new Finding("too few colors", uses.size() + " colors", "shade it with 3-4 tones: outline, shadow, "
                    + "base, highlight"));
        }
    }

    /** Share of opaque pixels whose colour differs from every orthogonal neighbour inside the texture, not counting
     *  pixels in a same-colour diagonal run of {@link #STROKE_RUN} or more (a drawn stroke). */
    static double speckle(Texture t, int opaque) {
        int lone = 0;
        int[][] ortho = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int y = 0; y < t.height(); y++) {
            for (int x = 0; x < t.width(); x++) {
                int c = t.get(x, y);
                if (Colors.alpha(c) == 0) {
                    continue;
                }
                boolean like = false;
                for (int[] s : ortho) {
                    like |= t.inside(x + s[0], y + s[1]) && t.get(x + s[0], y + s[1]) == c;
                }
                if (!like && !diagonalStroke(t, x, y, c)) {
                    lone++;
                }
            }
        }
        return (double) lone / opaque;
    }

    private static boolean diagonalStroke(Texture t, int x, int y, int c) {
        // Runs along the (1, 1) axis
        int run1 = 1 + countRun(t, x, y, 1, 1, c) + countRun(t, x, y, -1, -1, c);
        if (run1 >= STROKE_RUN) {
            return true;
        }
        // Runs along the (1, -1) axis
        int run2 = 1 + countRun(t, x, y, 1, -1, c) + countRun(t, x, y, -1, 1, c);
        return run2 >= STROKE_RUN;
    }

    private static int countRun(Texture t, int x, int y, int dx, int dy, int c) {
        int count = 0;
        int nx = x + dx;
        int ny = y + dy;
        while (t.inside(nx, ny) && t.get(nx, ny) == c) {
            count++;
            nx += dx;
            ny += dy;
        }
        return count;
    }

    /** Brightness spread of the opaque pixels, 5th to 95th percentile. */
    static int contrast(Texture t) {
        List<Integer> luma = new ArrayList<>();
        for (int y = 0; y < t.height(); y++) {
            for (int x = 0; x < t.width(); x++) {
                int c = t.get(x, y);
                if (Colors.alpha(c) != 0) {
                    luma.add(luma(c));
                }
            }
        }
        luma.sort(Integer::compare);
        return luma.get((int) ((luma.size() - 1) * 0.95)) - luma.get((int) ((luma.size() - 1) * 0.05));
    }

    private static void holes(Texture t, List<Finding> out) {
        int clear = 0;
        for (int y = 0; y < t.height(); y++) {
            for (int x = 0; x < t.width(); x++) {
                clear += Colors.alpha(t.get(x, y)) < 0xFF ? 1 : 0;
            }
        }
        double share = (double) clear / (t.width() * t.height());
        if (clear > 0 && share <= HOLES) {
            out.add(new Finding("alpha holes", clear + " see-through pixels (" + pct(share) + ") in a block texture",
                    "fill them with the base tone; a block is solid unless most of it is glass, leaves or a plant"));
        }
    }

    private static void seams(Texture t, int opaque, List<Finding> out) {
        int w = t.width();
        int h = t.height();
        if (w != h || w < 8 || opaque < w * h * 0.95) {
            return;
        }
        double inside = 0;
        double across = 0;
        double wrap = 0;
        double drop = 0;
        for (int i = 0; i < w; i++) {
            wrap += distance(t.get(0, i), t.get(w - 1, i));
            drop += distance(t.get(i, 0), t.get(i, h - 1));
            for (int j = 0; j < w - 1; j++) {
                inside += distance(t.get(j, i), t.get(j + 1, i));
                across += distance(t.get(i, j), t.get(i, j + 1));
            }
        }
        double n = (double) w * (w - 1);
        // Each pair of opposite edges is held against the pixel steps along the same axis.
        boolean sideways = wrap / w - 1.6 * inside / n >= drop / w - 1.6 * across / n;
        double edges = (sideways ? wrap : drop) / w;
        double typical = (sideways ? inside : across) / n;
        if (edges > typical * 1.6 + 16) {
            out.add(new Finding("tiling seam", "the " + (sideways ? "left and right" : "top and bottom")
                    + " edges differ by " + Math.round(edges) + " where neighbouring pixels differ by "
                    + Math.round(typical),
                    "redraw the first and last " + (sideways ? "column" : "row") + " as a continuation of the "
                            + "one across the edge, so the tile repeats without a line"));
        }
    }

    /**
     * The pack-wide findings, as pack-relative path to findings: every block and item texture reviewed, models and
     * textures nothing references, ids that point at missing files, and glyphs taller than a line of text.
     * The {@code minecraft} namespace is vanilla and skipped.
     */
    public static Map<String, List<Finding>> pack(Map<String, byte[]> files) {
        Map<String, List<Finding>> out = new TreeMap<>();
        for (Map.Entry<String, byte[]> e : files.entrySet()) {
            Matcher m = TEXTURE.matcher(e.getKey());
            if (m.matches() && !m.group(1).equals("minecraft")) {
                try {
                    out.computeIfAbsent(e.getKey(), k -> new ArrayList<>())
                            .addAll(texture(Texture.readPng(e.getValue()), m.group(2).startsWith("block/")));
                } catch (TextureException ignored) {
                    // PackLint reports an unreadable texture
                }
            }
        }
        PackLint.Report lint = PackLint.check(files);
        for (PackLint.Finding f : lint.findings()) {
            if (f.missing()) {
                String what = FONT.matcher(f.path()).matches() ? "glyph" : f.path().contains("/items/") ? "item_model"
                        : "model";
                out.computeIfAbsent(f.path(), k -> new ArrayList<>()).add(new Finding("missing file",
                        what + " reference: " + f.message(), "write the file with " + (f.message().contains("texture")
                        || f.message().contains(".png") ? "texture" : "model_create or pack_asset")
                        + ", or change the id to one that exists"));
            } else if (f.message().equals("not used by any model in the pack")) {
                out.computeIfAbsent(f.path(), k -> new ArrayList<>()).add(new Finding("unreferenced texture",
                        "no model uses it", "model_create a model that uses it, or delete the file"));
            }
        }
        unreferencedModels(files, out);
        tallGlyphs(files, out);
        out.values().removeIf(List::isEmpty);
        return out;
    }

    private static void unreferencedModels(Map<String, byte[]> files, Map<String, List<Finding>> out) {
        Set<String> named = new HashSet<>();
        for (Map.Entry<String, byte[]> e : files.entrySet()) {
            if (e.getKey().startsWith("assets/") && e.getKey().endsWith(".json")) {
                strings(PackLint.quietJson(e.getValue()), named);
            }
        }
        for (String path : files.keySet()) {
            Matcher m = MODEL.matcher(path);
            if (m.matches() && !m.group(1).equals("minecraft") && !named.contains(m.group(1) + ":" + m.group(2))) {
                out.computeIfAbsent(path, k -> new ArrayList<>()).add(new Finding("unreferenced model",
                        "no item definition, blockstate or model names it",
                        "model_create item=... to give it an item definition, or delete the file"));
            }
        }
    }

    /** Every string in a JSON value, qualified as a resource id. */
    private static void strings(JsonElement e, Set<String> out) {
        if (e == null) {
            return;
        }
        if (e.isJsonPrimitive() && e.getAsJsonPrimitive().isString()) {
            out.add(PackLint.qualify(e.getAsString()));
        } else if (e instanceof JsonObject o) {
            o.entrySet().forEach(x -> strings(x.getValue(), out));
        } else if (e instanceof JsonArray a) {
            a.forEach(x -> strings(x, out));
        }
    }

    private static void tallGlyphs(Map<String, byte[]> files, Map<String, List<Finding>> out) {
        for (Map.Entry<String, byte[]> e : files.entrySet()) {
            if (!FONT.matcher(e.getKey()).matches() || !(PackLint.quietJson(e.getValue()) instanceof JsonObject font)
                    || !(font.get("providers") instanceof JsonArray providers)) {
                continue;
            }
            for (JsonElement p : providers) {
                if (p instanceof JsonObject o && o.has("height") && o.get("height").isJsonPrimitive()
                        && o.get("height").getAsJsonPrimitive().isNumber() && o.get("height").getAsInt() > HUD_LINE) {
                    out.computeIfAbsent(e.getKey(), k -> new ArrayList<>()).add(new Finding("tall glyph",
                            "height " + o.get("height").getAsInt() + " is taller than a text line (" + HUD_LINE + ")",
                            "set height to " + HUD_LINE + " or less and redraw the glyph at that size, or place it "
                                    + "with a negative ascent where nothing else is on the line"));
                }
            }
        }
    }

    /** The first square frame of an animation strip. */
    private static Texture frame(Texture strip) {
        Texture f = new Texture(strip.width(), strip.width());
        for (int y = 0; y < f.height(); y++) {
            for (int x = 0; x < f.width(); x++) {
                f.set(x, y, strip.get(x, y));
            }
        }
        return f;
    }

    private static int luma(int argb) {
        return (int) Math.round(0.299 * ((argb >> 16) & 0xFF) + 0.587 * ((argb >> 8) & 0xFF) + 0.114 * (argb & 0xFF));
    }

    private static int distance(int a, int b) {
        return (Math.abs(((a >> 16) & 0xFF) - ((b >> 16) & 0xFF)) + Math.abs(((a >> 8) & 0xFF) - ((b >> 8) & 0xFF))
                + Math.abs((a & 0xFF) - (b & 0xFF))) / 3;
    }

    private static String pct(double share) {
        return String.format(Locale.ROOT, "%d%%", Math.round(share * 100));
    }
}
