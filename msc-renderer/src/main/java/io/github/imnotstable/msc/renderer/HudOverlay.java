package io.github.imnotstable.msc.renderer;

import java.util.List;
import java.util.Locale;

/**
 * Draws a player's HUD over a rendered eye view where the vanilla client puts it at GUI scale 2 on a 16:9 screen
 * (ADR 0152): sidebar right-centre, boss bars top-centre, title and subtitle centre, action bar and held item name
 * above the hotbar. Plain shapes and {@link PixelFont} stand in for the client's textures and font: positions and
 * sizes are close, the look of the glyphs is not. It judges nothing.
 */
public final class HudOverlay {
    /** GUI units across a 1920-pixel-wide screen at GUI scale 2; the image maps onto it. */
    private static final double GUI_WIDTH = 960;
    private static final int TEXT = 0xffffff;
    /** The client's red for sidebar scores. */
    static final int SCORE = 0xff5555;
    private static final int SHADOW = 0x3f3f3f;
    private static final int SLOT_EDGE = 0x8b8b8b;
    private static final int BAR_BACK = 0x3a1a3a;
    private static final int BAR_FILL = 0xe050e0;

    /**
     * What is on the screen besides the world.
     *
     * @param sidebar   the sidebar's title (its score ignored) then its lines, top first; empty for none
     * @param title     the title, or null; {@code subtitle} and {@code actionBar} likewise
     * @param hotbar    the nine slots' item names, "" for empty
     * @param selected  the held slot, 0 to 8
     */
    public record Screen(List<Row> sidebar, List<Bar> bossBars, String title, String subtitle, String actionBar,
                         List<String> hotbar, int selected) {
        public Screen {
            sidebar = List.copyOf(sidebar);
            bossBars = List.copyOf(bossBars);
            hotbar = List.copyOf(hotbar);
        }
    }

    /** A sidebar row: its text and the score drawn right-aligned in red, null for none. */
    public record Row(String text, String score) {
    }

    /** A boss bar: title and fill, 0 to 1. */
    public record Bar(String title, float progress) {
    }

    private final int[] pixels;
    private final int width;
    private final int height;
    /** Image pixels per GUI unit. */
    private final double s;
    private final int font;

    private HudOverlay(int[] pixels, int width, int height) {
        this.pixels = pixels;
        this.width = width;
        this.height = height;
        this.s = width / GUI_WIDTH;
        this.font = fontFor(8);
    }

    /** Draws {@code screen} over an image of {@code width} x {@code height} RGB pixels. */
    static void draw(int[] pixels, int width, int height, Screen screen) {
        HudOverlay hud = new HudOverlay(pixels, width, height);
        hud.hotbar(screen.hotbar(), screen.selected());
        hud.bossBars(screen.bossBars());
        hud.sidebar(screen.sidebar());
        if (screen.actionBar() != null) {
            hud.centred(screen.actionBar(), height - hud.px(72), hud.font);
        }
        if (screen.title() != null) {
            hud.centred(screen.title(), height / 2 - hud.px(40), hud.fontFor(32));
        }
        if (screen.subtitle() != null) {
            hud.centred(screen.subtitle(), height / 2 + hud.px(10), hud.fontFor(16));
        }
    }

    /** A font scale whose glyphs are about {@code guiPixels} GUI units tall. */
    private int fontFor(double guiPixels) {
        return Math.max(1, (int) Math.round(guiPixels * s / PixelFont.HEIGHT));
    }

    private int px(double gui) {
        return (int) Math.round(gui * s);
    }

    private int lineHeight(int scale) {
        return Math.max((PixelFont.HEIGHT + 2) * scale, px(9));
    }

    /** The hotbar: nine slots, the held one outlined, each with its item's initials; the held item's name above. */
    private void hotbar(List<String> slots, int selected) {
        double gw = width / s;
        double left = (gw - 182) / 2;
        double top = height / s - 22;
        blend(px(left), px(top), px(182), px(22), 0x000000, 0x80);
        for (int i = 0; i < 9; i++) {
            int x = px(left + 1 + i * 20);
            int y = px(top + 1);
            outline(x, y, px(20), px(20), SLOT_EDGE);
            String name = i < slots.size() ? slots.get(i) : "";
            if (!name.isEmpty()) {
                String initials = initials(name);
                int w = PixelFont.width(initials, font);
                shadowed(initials, x + (px(20) - w) / 2, y + (px(20) - PixelFont.HEIGHT * font) / 2, font);
            }
        }
        if (selected >= 0 && selected < 9) {
            outline(px(left - 1 + selected * 20), px(top - 1), px(24), px(24), TEXT);
            String held = selected < slots.size() ? slots.get(selected) : "";
            if (!held.isEmpty()) {
                centred(held, height - px(59), font);
            }
        }
    }

    /** One or two letters for a slot: the first letters of the name's words, else its first two letters. */
    static String initials(String name) {
        String[] words = name.strip().split("[\\s_:]+");
        String last = words[words.length - 1];
        String out = words.length > 1 ? "" + words[0].charAt(0) + last.charAt(0)
                : last.substring(0, Math.min(2, last.length()));
        return out.toUpperCase(Locale.ROOT);
    }

    private void bossBars(List<Bar> bars) {
        double gw = width / s;
        double left = (gw - 182) / 2;
        for (int i = 0; i < bars.size(); i++) {
            double top = 12 + i * 19;
            if (top >= height / s / 3) {
                break; // the client stops drawing bars at a third of the screen
            }
            Bar bar = bars.get(i);
            // The pixel font with its shadow is taller than the client's 9-unit gap: move the bar down, not into it.
            int titleH = (PixelFont.HEIGHT + 1) * font + 1;
            int y = px(top) + Math.max(0, titleH - px(9)) * (i + 1);
            PixelFont.fill(pixels, width, height, px(left), y, px(182), Math.max(2, px(5)), BAR_BACK);
            float fill = Math.clamp(bar.progress(), 0f, 1f);
            PixelFont.fill(pixels, width, height, px(left), y, Math.round(px(182) * fill), Math.max(2, px(5)),
                    BAR_FILL);
            centred(bar.title(), y - titleH, font);
        }
    }

    /**
     * The sidebar, right-centre: title row on a darker band, lines below it on a lighter one, each score right-aligned
     * in red with a gap before it, as the client lays it out.
     */
    private void sidebar(List<Row> rows) {
        if (rows.isEmpty()) {
            return;
        }
        String title = rows.getFirst().text();
        List<Row> lines = rows.subList(1, rows.size());
        int lh = lineHeight(font);
        int gap = PixelFont.width(": ", font);
        int textW = PixelFont.width(title, font);
        for (Row line : lines) {
            textW = Math.max(textW, PixelFont.width(line.text(), font)
                    + (line.score() == null ? 0 : gap + PixelFont.width(line.score(), font)));
        }
        int right = width - px(3);
        int left = right - textW;
        int bottom = height / 2 + lines.size() * lh / 3; // as the client: centred a third lower than half
        int top = bottom - lines.size() * lh;
        blend(left - px(2), top - lh, textW + px(4), lh, 0x000000, 0x66);
        blend(left - px(2), top, textW + px(4), lines.size() * lh, 0x000000, 0x4c);
        shadowed(title, left + (textW - PixelFont.width(title, font)) / 2, top - lh + (lh - PixelFont.HEIGHT * font) / 2,
                font);
        for (int i = 0; i < lines.size(); i++) {
            Row line = lines.get(i);
            int y = top + i * lh + (lh - PixelFont.HEIGHT * font) / 2;
            shadowed(line.text(), left, y, font, TEXT);
            if (line.score() != null) {
                shadowed(line.score(), right - PixelFont.width(line.score(), font), y, font, SCORE);
            }
        }
    }

    private void centred(String text, int y, int scale) {
        shadowed(text, (width - PixelFont.width(text, scale)) / 2, y, scale);
    }

    private void shadowed(String text, int x, int y, int scale) {
        shadowed(text, x, y, scale, TEXT);
    }

    private void shadowed(String text, int x, int y, int scale, int rgb) {
        PixelFont.draw(pixels, width, height, x + scale, y + scale, text, scale, SHADOW);
        PixelFont.draw(pixels, width, height, x, y, text, scale, rgb);
    }

    private void outline(int x, int y, int w, int h, int rgb) {
        PixelFont.fill(pixels, width, height, x, y, w, 1, rgb);
        PixelFont.fill(pixels, width, height, x, y + h - 1, w, 1, rgb);
        PixelFont.fill(pixels, width, height, x, y, 1, h, rgb);
        PixelFont.fill(pixels, width, height, x + w - 1, y, 1, h, rgb);
    }

    /** {@code rgb} over the image at {@code alpha} of 255, as the client's translucent bands. */
    private void blend(int x, int y, int w, int h, int rgb, int alpha) {
        for (int py = Math.max(0, y); py < Math.min(height, y + h); py++) {
            for (int px = Math.max(0, x); px < Math.min(width, x + w); px++) {
                int p = pixels[py * width + px];
                int r = ((p >> 16 & 0xff) * (255 - alpha) + (rgb >> 16 & 0xff) * alpha) / 255;
                int g = ((p >> 8 & 0xff) * (255 - alpha) + (rgb >> 8 & 0xff) * alpha) / 255;
                int b = ((p & 0xff) * (255 - alpha) + (rgb & 0xff) * alpha) / 255;
                pixels[py * width + px] = r << 16 | g << 8 | b;
            }
        }
    }
}
