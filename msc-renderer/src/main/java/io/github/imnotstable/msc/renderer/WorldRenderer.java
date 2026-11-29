package io.github.imnotstable.msc.renderer;

import io.github.imnotstable.msc.protocol.Limits;
import io.github.imnotstable.msc.protocol.world.BlockGrid;
import io.github.imnotstable.msc.protocol.world.Region;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.TreeSet;
import java.util.stream.IntStream;
import javax.imageio.ImageIO;

/**
 * Renders a block grid to a PNG so an AI can look at a build. Pure Java, no GPU and no window:
 * safe on headless servers and CI. Thread-safe; keep one instance so resolved blocks and textures
 * stay cached (until the {@link TextureSource#stamp() texture source changes}).
 *
 * <pre>{@code
 * WorldRenderer renderer = new WorldRenderer(new PackTextures(List.of(packFolder)));
 * RenderResult image = renderer.render(grid, View.parse("iso"), RenderOptions.defaults());
 * }</pre>
 */
public final class WorldRenderer {
    private static final int MARGIN = 0xffffff;
    private static final int INK = 0x202020;
    private static final double MAX_PIXELS_PER_BLOCK = 32;
    private static final double ISO_PITCH = 30;

    private final Looks looks;

    /** A renderer that draws every block in its table colour. */
    public WorldRenderer() {
        this(TextureSource.none());
    }

    public WorldRenderer(TextureSource textures) {
        this.looks = new Looks(Objects.requireNonNull(textures, "textures"));
    }

    /**
     * Renders one view of a grid. The grid may be larger than one protocol read (the caller stitches
     * reads together); "leave unchanged" cells (-1) are drawn as air.
     */
    public RenderResult render(BlockGrid grid, View view, RenderOptions options) {
        return render(grid, view, options, List.of());
    }

    /**
     * Renders one view with markers drawn over it, numbered in list order (see {@link Marker}). Markers stay drawn
     * when blocks are in front of them, but hollow or faded; the caption says which are behind blocks and which
     * fall outside the image.
     */
    public RenderResult render(BlockGrid grid, View view, RenderOptions options, List<Marker> markers) {
        return draw(grid, view, options, markers).result();
    }

    /**
     * A player's screen: the eye view at 16:9 with {@code hud} drawn over it where the client puts it at GUI scale 2
     * (ADR 0152), and {@code markers} (the entities the player was sent) as numbered dots under the HUD. {@code width}
     * is the image width; the height is 9/16 of it.
     */
    public RenderResult renderScreen(BlockGrid grid, View.Camera eye, HudOverlay.Screen hud, int width,
                                     List<Marker> markers) {
        return draw(grid, eye, RenderOptions.defaults().withMaxSize(width).withRulers(false), markers, hud).result();
    }

    /** A render with the labels its placement step put on the image and the marker dots under them. */
    record Drawn(RenderResult result, List<Labels.Label> labels, List<Labels.Rect> dots) {
    }

    Drawn draw(BlockGrid grid, View view, RenderOptions options, List<Marker> markers) {
        return draw(grid, view, options, markers, null);
    }

    /** {@code hud}, when not null, makes a camera frame 16:9 and is drawn over the image last. */
    private Drawn draw(BlockGrid grid, View view, RenderOptions options, List<Marker> markers, HudOverlay.Screen hud) {
        Region region = grid.region();
        Frame frame = switch (view) {
            case View.Ortho ortho -> orthoFrame(ortho, region, options);
            case View.Isometric iso -> isoFrame(iso, region, options);
            case View.Camera camera -> cameraFrame(camera, region, options, hud != null);
        };
        if (Math.max(frame.imageW, frame.imageH) > options.maxSize()) {
            throw new IllegalStateException("a " + frame.imageW + "x" + frame.imageH + " frame is over the "
                    + options.maxSize() + " px budget");
        }
        Look[] palette = looks.resolve(grid.palette());
        int[] pixels = new int[frame.imageW * frame.imageH];
        java.util.Arrays.fill(pixels, MARGIN);
        long[] seen = new long[palette.length + 1];
        int n = options.smooth() ? 2 : 1;
        boolean heightCue = view instanceof View.Ortho(View.Side from) && from == View.Side.TOP;
        IntStream.range(0, frame.h).parallel().forEach(row -> {
            Tracer tracer = new Tracer(region.sizeX(), region.sizeY(), region.sizeZ(), grid.blocks(), palette,
                    options.shadows(), options.outlines(), heightCue);
            long[] rowSeen = new long[seen.length];
            double[] ray = new double[6];
            for (int col = 0; col < frame.w; col++) {
                int rs = 0;
                int gs = 0;
                int bs = 0;
                for (int s = 0; s < n * n; s++) {
                    frame.ray(col + (s % n + 0.5) / n, row + (s / n + 0.5) / n, ray);
                    int rgb = tracer.trace(ray[0], ray[1], ray[2], ray[3], ray[4], ray[5], frame.footprint, frame.footprintPerT);
                    rs += (rgb >> 16) & 0xff;
                    gs += (rgb >> 8) & 0xff;
                    bs += rgb & 0xff;
                    if (s == 0) {
                        rowSeen[tracer.firstHit < 0 ? palette.length : tracer.firstHit]++;
                    }
                }
                int samples = n * n;
                pixels[(frame.offY + row) * frame.imageW + frame.offX + col] =
                        ((rs / samples) << 16) | ((gs / samples) << 8) | (bs / samples);
            }
            synchronized (seen) {
                for (int i = 0; i < seen.length; i++) {
                    seen[i] += rowSeen[i];
                }
            }
        });
        // Marks (ticks, dots) are drawn as they come; all text goes through one placement step and is drawn last.
        Labels labels = new Labels(frame.imageW, frame.imageH);
        if (frame.ruler != null) {
            frame.ruler.draw(pixels, frame, labels);
        }
        if (!frame.corners.isEmpty()) {
            drawCorners(pixels, frame, labels);
        }
        String markerText = "";
        if (!markers.isEmpty()) {
            Tracer tracer = new Tracer(region.sizeX(), region.sizeY(), region.sizeZ(), grid.blocks(), palette, false,
                    false, false);
            markerText = "\n" + drawMarkers(pixels, frame, region, markers, tracer, labels);
        }
        labels.drawAll(pixels);
        if (hud != null) {
            HudOverlay.draw(pixels, frame.imageW, frame.imageH, hud);
            frame.caption += " HUD drawn over it as a client at GUI scale 2 places it, in plain shapes and a pixel font"
                    + " (not the client's font).";
        }
        BufferedImage image = new BufferedImage(frame.imageW, frame.imageH, BufferedImage.TYPE_INT_RGB);
        image.setRGB(0, 0, frame.imageW, frame.imageH, pixels, 0, frame.imageW);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            ImageIO.write(image, "png", out);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        int tokens = (int) Math.ceil(frame.imageW * frame.imageH / 750.0);
        String caption = frame.caption + " " + frame.imageW + "x" + frame.imageH + " px, about " + tokens
                + " tokens.\n" + visible(palette, seen, (long) frame.w * frame.h) + markerText;
        return new Drawn(new RenderResult(out.toByteArray(), frame.imageW, frame.imageH, caption, tokens),
                labels.labels(), labels.dots());
    }

    private static final int MAX_MARKERS = 40;
    private static final int MAX_TEXT_CHARS = 20;
    private static final int MAX_TEXT_LINES = 4;
    private static final int HOLOGRAM_BOX = 0x262626;
    private static final int HOLOGRAM_INK = 0xffffff;
    private static final int SIGN_BOX = 0xeedcb0;
    private static final int SIGN_EDGE = 0x6b4f2a;

    private static int colour(Marker.Kind kind) {
        return switch (kind) {
            case PLAYER -> 0x3070ff;
            case HOSTILE -> 0xe02828;
            case CREATURE -> 0x30c048;
            case OBJECT -> 0xf0c020;
            case OTHER -> 0xff00ff;
            case TEXT -> 0x808080;
            case SIGN -> 0xc8a060;
        };
    }

    private static String legend(Marker.Kind kind) {
        return switch (kind) {
            case PLAYER -> "blue dot = player";
            case HOSTILE -> "red dot = hostile";
            case CREATURE -> "green dot = creature";
            case OBJECT -> "yellow dot = object";
            case OTHER -> "magenta dot = other";
            case TEXT -> "dark box = floating text";
            case SIGN -> "light box = sign text";
        };
    }

    /**
     * Draws the markers and returns their caption line. Entities are numbered dots one block above their feet, on
     * the body; holograms and signs are text boxes, moved up or down when they would cover another marker, or a
     * numbered dot when there is no room. Markers behind solid blocks are drawn hollow or faded. Every dot is drawn
     * before any text, and each number goes beside its dot where it fits whole, off every dot and label; a number
     * with no such spot is left out and the caption says so.
     */
    private static String drawMarkers(int[] pixels, Frame frame, Region region, List<Marker> markers, Tracer tracer,
            Labels labels) {
        int font = frame.imageW >= 384 ? 2 : 1;
        java.util.Set<Integer> outside = new java.util.TreeSet<>();
        java.util.Set<Integer> hidden = new java.util.TreeSet<>();
        java.util.Set<Integer> crowded = new java.util.TreeSet<>();
        java.util.EnumSet<Marker.Kind> kinds = java.util.EnumSet.noneOf(Marker.Kind.class);
        int shown = Math.min(markers.size(), MAX_MARKERS);
        int[][] at = new int[shown][];
        boolean[] behind = new boolean[shown];
        boolean[] dotted = new boolean[shown];
        for (int i = 0; i < shown; i++) {
            Marker m = markers.get(i);
            kinds.add(m.kind());
            boolean textual = textual(m);
            double[] p = {m.x() - region.min().x(), m.y() - region.min().y() + (textual ? 0 : 1.0),
                    m.z() - region.min().z()};
            int[] point = project(frame, p);
            if (point == null || point[0] < 0 || point[1] < 0 || point[0] >= frame.imageW || point[1] >= frame.imageH) {
                outside.add(i + 1);
                continue;
            }
            at[i] = point;
            // A sign's own block (post and board) sits around its anchor and must not hide its text.
            behind[i] = behind(frame, tracer, p, m.kind() == Marker.Kind.SIGN);
            if (behind[i]) {
                hidden.add(i + 1);
            }
            if (!textual) {
                dotted[i] = true;
                labels.dot(dotBox(point, font));
            }
        }
        // Text boxes after every entity dot is known, so they move off the dots. One with no room becomes a dot,
        // and the boxes are placed again so none sits on that new dot.
        int mark = labels.mark();
        List<Runnable> moved = new ArrayList<>();
        boolean again = true;
        while (again) {
            again = false;
            labels.reset(mark);
            moved.clear();
            for (int i = 0; i < shown; i++) {
                if (at[i] != null && !dotted[i] && textual(markers.get(i))
                        && !placeText(pixels, frame, at[i], font, i + 1, markers.get(i), behind[i], labels, moved)) {
                    dotted[i] = true;
                    labels.dot(dotBox(at[i], font));
                    again = true;
                }
            }
        }
        moved.forEach(Runnable::run);
        for (int i = 0; i < shown; i++) {
            if (dotted[i]) {
                drawDot(pixels, frame, at[i], font, colour(markers.get(i).kind()), behind[i]);
            }
        }
        for (int i = 0; i < shown; i++) {
            if (dotted[i]) {
                Labels.Label number = Labels.Label.line(Labels.Kind.NUMBER, i + 1, Integer.toString(i + 1), font, font,
                        MARGIN, INK);
                if (labels.place(number, true, numberSpots(at[i], font, number.box())) == null) {
                    crowded.add(i + 1);
                }
            }
        }
        for (int i = shown; i < markers.size(); i++) {
            kinds.add(markers.get(i).kind());
        }
        StringBuilder sb = new StringBuilder("Markers, numbered (");
        sb.append(kinds.stream().map(WorldRenderer::legend).collect(java.util.stream.Collectors.joining(", ")))
                .append("): ");
        for (int i = 0; i < shown; i++) {
            Marker m = markers.get(i);
            sb.append(i == 0 ? "" : "; ").append(i + 1).append(' ').append(m.label()).append(" at ")
                    .append(coord(m.x())).append(',').append(coord(m.y())).append(',').append(coord(m.z()));
        }
        sb.append('.');
        if (markers.size() > shown) {
            // Only counts per type: numbers past the drawn ones would point at nothing in the image.
            java.util.Map<String, Integer> rest = new java.util.TreeMap<>();
            for (Marker m : markers.subList(shown, markers.size())) {
                rest.merge(m.label().split(" ", 2)[0], 1, Integer::sum);
            }
            sb.append(' ').append(markers.size() - shown).append(" more not drawn: ")
                    .append(rest.entrySet().stream().map(e -> e.getValue() + " " + e.getKey())
                            .collect(java.util.stream.Collectors.joining(", ")))
                    .append("; world_entities lists entities.");
        }
        if (!outside.isEmpty()) {
            sb.append(" Outside the image: ").append(numbers(outside)).append('.');
        }
        if (!hidden.isEmpty()) {
            sb.append(" Behind blocks (hollow or faded): ").append(numbers(hidden)).append('.');
        }
        if (!crowded.isEmpty()) {
            sb.append(" Dots too crowded for their number: ").append(numbers(crowded)).append('.');
        }
        return sb.toString();
    }

    /** True when a marker shows its words in a box rather than a numbered dot. */
    private static boolean textual(Marker m) {
        return (m.kind() == Marker.Kind.TEXT || m.kind() == Marker.Kind.SIGN) && !m.text().isEmpty();
    }

    private static String numbers(java.util.Set<Integer> numbers) {
        return numbers.stream().map(String::valueOf).collect(java.util.stream.Collectors.joining(", "));
    }

    /**
     * True when a solid block lies between a grid-local point and the camera. With {@code skipOwnCell} the block that
     * holds the point cannot hide it; its neighbours still can.
     */
    private static boolean behind(Frame frame, Tracer tracer, double[] p, boolean skipOwnCell) {
        double[] d;
        double distance;
        if (frame.perspective) {
            d = new double[] {frame.origin[0] - p[0], frame.origin[1] - p[1], frame.origin[2] - p[2]};
            distance = Math.sqrt(dot(d, d));
            if (distance < 1e-6) {
                return false;
            }
            d = new double[] {d[0] / distance, d[1] / distance, d[2] / distance};
        } else {
            d = new double[] {-frame.f[0], -frame.f[1], -frame.f[2]};
            distance = Double.POSITIVE_INFINITY;
        }
        int[] own = skipOwnCell ? new int[] {(int) Math.floor(p[0]), (int) Math.floor(p[1]), (int) Math.floor(p[2])}
                : null;
        return tracer.blocked(p[0], p[1], p[2], d[0], d[1], d[2], distance, own);
    }

    /** The square a dot covers, black rim included. */
    private static Labels.Rect dotBox(int[] at, int font) {
        int outer = 4 * font;
        return new Labels.Rect(at[0] - outer, at[1] - outer, 2 * outer + 1, 2 * outer + 1);
    }

    private static void drawDot(int[] pixels, Frame frame, int[] at, int font, int rgb, boolean hollow) {
        int dot = 3 * font;
        Labels.Rect rim = dotBox(at, font);
        PixelFont.fill(pixels, frame.imageW, frame.imageH, rim.x(), rim.y(), rim.w(), rim.h(), 0x000000);
        PixelFont.fill(pixels, frame.imageW, frame.imageH, at[0] - dot, at[1] - dot, 2 * dot + 1, 2 * dot + 1, rgb);
        if (hollow) {
            int inner = dot - font;
            PixelFont.fill(pixels, frame.imageW, frame.imageH, at[0] - inner, at[1] - inner, 2 * inner + 1,
                    2 * inner + 1, MARGIN);
        }
    }

    /**
     * Spots for a dot's number, best first: right of the dot, left, above, below, the four diagonals, then the same
     * again one, two and three dots further out.
     */
    private static List<int[]> numberSpots(int[] at, int font, Labels.Rect label) {
        Labels.Rect dot = dotBox(at, font);
        List<int[]> spots = new ArrayList<>();
        for (int gap = 0; gap <= 3 * dot.w(); gap += dot.w()) {
            int right = dot.x() + dot.w() + gap;
            int left = dot.x() - label.w() - gap;
            int middleX = at[0] - label.w() / 2;
            int above = dot.y() - label.h() - gap;
            int below = dot.y() + dot.h() + gap;
            int middleY = at[1] - label.h() / 2;
            for (int[] spot : new int[][] {{right, middleY}, {left, middleY}, {middleX, above}, {middleX, below},
                    {right, above}, {right, below}, {left, above}, {left, below}}) {
                spots.add(spot);
            }
        }
        return spots;
    }

    /**
     * Places a marker's lines in a box: a hologram's above its anchor, a sign's centred on the block, or moved up or
     * down off other dots and labels (then adding to {@code moved} the mark that shows where it belongs). Returns
     * false, placing nothing, when the text is empty or no nearby spot is free.
     */
    private static boolean placeText(int[] pixels, Frame frame, int[] at, int font, int number, Marker m,
            boolean faded, Labels labels, List<Runnable> moved) {
        List<String> lines = textLines(m.text());
        if (lines.isEmpty()) {
            return false;
        }
        boolean sign = m.kind() == Marker.Kind.SIGN;
        int fill = sign ? SIGN_BOX : HOLOGRAM_BOX;
        int ink = sign ? INK : HOLOGRAM_INK;
        if (faded) {
            fill = mix(fill, MARGIN);
            ink = mix(ink, fill);
        }
        Labels.Label box = Labels.Label.box(number, lines, font, sign ? SIGN_EDGE : 0x000000, fill, ink);
        int boxW = box.box().w();
        int boxH = box.box().h();
        int x = Math.clamp(at[0] - boxW / 2, 0, Math.max(0, frame.imageW - boxW));
        int y0 = sign ? at[1] - boxH / 2 : at[1] - boxH - font;
        int step = boxH + font;
        for (int offset : new int[] {0, -step, step, -2 * step, 2 * step}) {
            int y = Math.clamp(y0 + offset, 0, Math.max(0, frame.imageH - boxH));
            if (labels.place(box, true, List.<int[]>of(new int[] {x, y})) != null) {
                if (offset != 0) {
                    // Moved off its spot: a small square shows where it belongs.
                    int edge = sign ? SIGN_EDGE : 0x000000;
                    moved.add(() -> PixelFont.fill(pixels, frame.imageW, frame.imageH, at[0] - font, at[1] - font,
                            2 * font + 1, 2 * font + 1, edge));
                }
                return true;
            }
        }
        return false;
    }

    /**
     * Lines as the image shows them: formatting codes and symbols the pixel font has no glyph for (emoji, stars) gone,
     * blank lines dropped, each line and the count capped. An emoji drawn as "??" read like broken text (ADR 0078); the
     * caption keeps the full text.
     */
    static List<String> textLines(List<String> text) {
        List<String> out = new ArrayList<>();
        for (String raw : text) {
            String drawable = raw.replaceAll("§.", "").codePoints().filter(cp -> cp < 128 || Character.isLetterOrDigit(cp))
                    .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append).toString();
            String line = drawable.replaceAll("\u00a7.", "").strip().replaceAll("\\s+", " ");
            if (line.isEmpty()) {
                continue;
            }
            if (out.size() == MAX_TEXT_LINES) {
                out.set(MAX_TEXT_LINES - 1, cut(out.get(MAX_TEXT_LINES - 1) + " ..."));
                break;
            }
            out.add(cut(line));
        }
        return out;
    }

    /** A line of world text cut for the image, never through an emoji (#479). */
    private static String cut(String line) {
        return line.length() > MAX_TEXT_CHARS ? Limits.head(line, MAX_TEXT_CHARS - 2) + ".." : line;
    }

    /** Halfway between two colours. */
    private static int mix(int a, int b) {
        return (((a >> 16 & 0xff) + (b >> 16 & 0xff)) / 2) << 16 | (((a >> 8 & 0xff) + (b >> 8 & 0xff)) / 2) << 8
                | ((a & 0xff) + (b & 0xff)) / 2;
    }

    /** Image pixel of a grid-local point, or null when it is behind a perspective camera. Inverse of Frame.ray. */
    private static int[] project(Frame frame, double[] p) {
        double[] d = new double[3];
        for (int i = 0; i < 3; i++) {
            d[i] = p[i] - frame.origin[i];
        }
        double a = dot(d, frame.r);
        double b = dot(d, frame.u);
        if (frame.perspective) {
            double depth = dot(d, frame.f);
            if (depth <= 1e-6) {
                return null;
            }
            a /= depth;
            b /= depth;
        }
        int x = (int) Math.floor(frame.offX + frame.w / 2.0 + a * frame.scale);
        int y = (int) Math.floor(frame.offY + frame.h / 2.0 - b * frame.scale);
        return new int[] {x, y};
    }

    /** One decimal, none for whole numbers: 12.5, 65, -0.5. */
    private static String coord(double v) {
        double r = Math.round(v * 10) / 10.0;
        return r == Math.rint(r) ? Long.toString((long) r) : String.format(Locale.ROOT, "%.1f", r);
    }

    private static double dot(double[] a, double[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    /** "Visible: stone_bricks 41%, oak_planks 22%, ..." from what the first sample of each pixel hit. */
    private static String visible(Look[] palette, long[] seen, long total) {
        record Share(String name, long pixels) {
        }
        java.util.Map<String, Long> byName = new java.util.HashMap<>();
        TreeSet<String> guessed = new TreeSet<>();
        for (int i = 0; i < palette.length; i++) {
            if (palette[i] != null && seen[i] > 0) {
                byName.merge(palette[i].name, seen[i], Long::sum);
                if (!palette[i].knownColor) {
                    guessed.add(palette[i].name);
                }
            }
        }
        List<Share> shares = new ArrayList<>();
        byName.forEach((name, count) -> shares.add(new Share(name, count)));
        shares.sort((x, y) -> x.pixels() != y.pixels() ? Long.compare(y.pixels(), x.pixels()) : x.name().compareTo(y.name()));
        StringBuilder sb = new StringBuilder("Visible: ");
        if (shares.isEmpty()) {
            sb.append("nothing (the region is empty or the camera looks away from it)");
        }
        int listed = Math.min(8, shares.size());
        for (int i = 0; i < listed; i++) {
            sb.append(i == 0 ? "" : ", ").append(shares.get(i).name()).append(' ').append(percent(shares.get(i).pixels(), total));
        }
        if (shares.size() > listed) {
            sb.append(", ").append(shares.size() - listed).append(" more");
        }
        if (seen[palette.length] > 0 && !shares.isEmpty()) {
            sb.append("; empty ").append(percent(seen[palette.length], total));
        }
        sb.append('.');
        if (!guessed.isEmpty()) {
            sb.append(" No colour known for ").append(String.join(", ", guessed)).append(": drawn in a made-up colour.");
        }
        return sb.toString();
    }

    private static String percent(long part, long total) {
        long p = Math.round(100.0 * part / total);
        return p == 0 ? "<1%" : p + "%";
    }

    // ---- frames: camera plus image layout ----

    private static final class Frame {
        boolean perspective;
        /** Eye (perspective) or the point the image centre looks at (orthographic), grid-local. */
        double[] origin;
        double[] f;
        double[] r;
        double[] u;
        /** Orthographic: pixels per block. Perspective: half the image height divided by tan(fov / 2). */
        double scale;
        double back;
        int w;
        int h;
        int offX;
        int offY;
        int imageW;
        int imageH;
        double footprint;
        double footprintPerT;
        Ruler ruler;
        String caption;
        /** Isometric views: labelled corners of the region's box. */
        List<IsoCorner> corners = List.of();
        int cornerFont = 1;

        void ray(double px, double py, double[] out) {
            double a = (px - w / 2.0) / scale;
            double b = (h / 2.0 - py) / scale;
            if (perspective) {
                double[] d = Tracer.unit(f[0] + r[0] * a + u[0] * b, f[1] + r[1] * a + u[1] * b, f[2] + r[2] * a + u[2] * b);
                System.arraycopy(origin, 0, out, 0, 3);
                System.arraycopy(d, 0, out, 3, 3);
            } else {
                for (int i = 0; i < 3; i++) {
                    out[i] = origin[i] + r[i] * a + u[i] * b - f[i] * back;
                    out[3 + i] = f[i];
                }
            }
        }
    }

    private static Frame orthoFrame(View.Ortho view, Region region, RenderOptions options) {
        int sx = region.sizeX();
        int sy = region.sizeY();
        int sz = region.sizeZ();
        Frame frame = new Frame();
        Ruler ruler = new Ruler();
        String what;
        switch (view.from()) {
            case TOP -> {
                frame.f = new double[] {0, -1, 0};
                frame.r = new double[] {1, 0, 0};
                frame.u = new double[] {0, 0, -1};
                ruler.across(region.min().x(), region.max().x(), false);
                ruler.down(region.min().z(), region.max().z(), false);
                what = "Top view, north is up: x " + span(ruler, true) + " left to right, z " + span(ruler, false)
                        + " top to bottom";
            }
            case SOUTH -> {
                frame.f = new double[] {0, 0, -1};
                frame.r = new double[] {1, 0, 0};
                frame.u = new double[] {0, 1, 0};
                ruler.across(region.min().x(), region.max().x(), false);
                ruler.down(region.min().y(), region.max().y(), true);
                what = "South side, seen looking north: x " + span(ruler, true) + " left to right, y " + span(ruler, false)
                        + " top to bottom";
            }
            case NORTH -> {
                frame.f = new double[] {0, 0, 1};
                frame.r = new double[] {-1, 0, 0};
                frame.u = new double[] {0, 1, 0};
                ruler.across(region.min().x(), region.max().x(), true);
                ruler.down(region.min().y(), region.max().y(), true);
                what = "North side, seen looking south: x " + span(ruler, true) + " left to right, y " + span(ruler, false)
                        + " top to bottom";
            }
            case EAST -> {
                frame.f = new double[] {-1, 0, 0};
                frame.r = new double[] {0, 0, -1};
                frame.u = new double[] {0, 1, 0};
                ruler.across(region.min().z(), region.max().z(), true);
                ruler.down(region.min().y(), region.max().y(), true);
                what = "East side, seen looking west: z " + span(ruler, true) + " left to right, y " + span(ruler, false)
                        + " top to bottom";
            }
            default -> {
                frame.f = new double[] {1, 0, 0};
                frame.r = new double[] {0, 0, 1};
                frame.u = new double[] {0, 1, 0};
                ruler.across(region.min().z(), region.max().z(), false);
                ruler.down(region.min().y(), region.max().y(), true);
                what = "West side, seen looking east: z " + span(ruler, true) + " left to right, y " + span(ruler, false)
                        + " top to bottom";
            }
        }
        int cols = ruler.acrossMax - ruler.acrossMin + 1;
        int rows = ruler.downMax - ruler.downMin + 1;
        if (options.rulers()) {
            ruler.layout(options.maxSize());
            frame.offX = ruler.marginLeft;
            frame.offY = ruler.marginTop;
            frame.ruler = ruler;
        }
        double scale = Math.min((options.maxSize() - frame.offX) / (double) cols, (options.maxSize() - frame.offY) / (double) rows);
        // Whole pixels per block keep edges crisp; below 4 px that would waste too much of the budget.
        scale = scale >= 4 ? Math.min(Math.floor(scale), MAX_PIXELS_PER_BLOCK) : scale;
        frame.scale = scale;
        frame.w = side(cols * scale, options.maxSize() - frame.offX);
        frame.h = side(rows * scale, options.maxSize() - frame.offY);
        // Centre on the box so block edges land on whole pixels when the scale is whole.
        frame.origin = new double[] {
                sx / 2.0 + frame.r[0] * (frame.w / scale - cols) / 2 - frame.u[0] * (frame.h / scale - rows) / 2,
                sy / 2.0 + frame.r[1] * (frame.w / scale - cols) / 2 - frame.u[1] * (frame.h / scale - rows) / 2,
                sz / 2.0 + frame.r[2] * (frame.w / scale - cols) / 2 - frame.u[2] * (frame.h / scale - rows) / 2};
        frame.back = sx + sy + sz + 1;
        frame.footprint = 1 / scale;
        frame.imageW = frame.offX + frame.w;
        frame.imageH = frame.offY + frame.h;
        frame.caption = what + ", " + number(scale) + " px per block" + (frame.ruler != null ? ", coordinates on the rulers." : ".");
        return frame;
    }

    /**
     * Whole pixels for a length, at least 1 and at most {@code room}: the one size clamp every frame uses. The small
     * slack keeps floating-point noise (1568 / w * w = 1568.0000000002) from adding a pixel past the budget.
     */
    static int side(double length, int room) {
        return Math.clamp((long) Math.ceil(length - 1e-9), 1, Math.max(1, room));
    }

    private static String span(Ruler ruler, boolean across) {
        int min = across ? ruler.acrossMin : ruler.downMin;
        int max = across ? ruler.acrossMax : ruler.downMax;
        boolean flip = across ? ruler.acrossFlip : ruler.downFlip;
        return flip ? max + ".." + min : min + ".." + max;
    }

    /** A corner of the region's box, grid-local, with its block coordinates and where its label goes. */
    private record IsoCorner(double[] point, String text, int side) {
        static final int LEFT = 0;
        static final int RIGHT = 1;
        static final int BELOW = 2;
        static final int ABOVE = 3;
    }

    private static Frame isoFrame(View.Isometric view, Region region, RenderOptions options) {
        double yaw = switch (view.from()) {
            case SOUTH_EAST -> 135;
            case NORTH_EAST -> 45;
            case NORTH_WEST -> -45;
            case SOUTH_WEST -> -135;
        };
        Frame frame = new Frame();
        aim(frame, yaw, ISO_PITCH);
        int sx = region.sizeX();
        int sy = region.sizeY();
        int sz = region.sizeZ();
        double width = 0;
        double height = 0;
        for (int i = 0; i < 3; i++) {
            int size = i == 0 ? sx : i == 1 ? sy : sz;
            width += Math.abs(frame.r[i]) * size;
            height += Math.abs(frame.u[i]) * size;
        }
        int marginX = 0;
        int marginY = 0;
        if (options.rulers()) {
            int font = options.maxSize() >= 384 ? 2 : 1;
            List<IsoCorner> corners = isoCorners(frame, region);
            for (IsoCorner corner : corners) {
                if (corner.side() == IsoCorner.LEFT || corner.side() == IsoCorner.RIGHT) {
                    marginX = Math.max(marginX, PixelFont.width(corner.text(), font) + 3 * font);
                }
            }
            marginY = PixelFont.HEIGHT * font + 3 * font;
            // Labels may take at most half the image; small images go without.
            if (2 * marginX <= options.maxSize() / 2) {
                frame.corners = corners;
                frame.cornerFont = font;
            } else {
                marginX = 0;
                marginY = 0;
            }
        }
        double scale = Math.min(Math.min((options.maxSize() - 2 * marginX) / width,
                (options.maxSize() - 2 * marginY) / height), MAX_PIXELS_PER_BLOCK);
        frame.scale = scale;
        frame.w = side(width * scale, options.maxSize() - 2 * marginX);
        frame.h = side(height * scale, options.maxSize() - 2 * marginY);
        frame.origin = new double[] {sx / 2.0, sy / 2.0, sz / 2.0};
        frame.back = sx + sy + sz + 1;
        frame.footprint = 1 / scale;
        frame.offX = marginX;
        frame.offY = marginY;
        frame.imageW = frame.w + 2 * marginX;
        frame.imageH = frame.h + 2 * marginY;
        String corner = view.from().name().toLowerCase(Locale.ROOT).replace('_', '-');
        String towards = switch (view.from()) {
            case SOUTH_EAST -> "north-west";
            case NORTH_EAST -> "south-west";
            case NORTH_WEST -> "south-east";
            case SOUTH_WEST -> "north-east";
        };
        frame.caption = "Isometric view from the " + corner + " corner, looking " + towards + " and 30 degrees down, of "
                + box(region) + ", " + number(scale) + " px per block"
                + (frame.corners.isEmpty() ? "." : ", corners labelled with block coordinates x,y,z.");
        return frame;
    }

    /**
     * The four corners that frame an isometric image: the left, right and nearest corners of the floor, and the top
     * of the farthest edge.
     */
    private static List<IsoCorner> isoCorners(Frame frame, Region region) {
        int[] size = {region.sizeX(), region.sizeY(), region.sizeZ()};
        double[] left = null;
        double[] right = null;
        double[] near = null;
        double[] top = null;
        for (int cx = 0; cx <= 1; cx++) {
            for (int cz = 0; cz <= 1; cz++) {
                double[] floor = {cx * size[0], 0, cz * size[2]};
                double[] roof = {cx * size[0], size[1], cz * size[2]};
                if (left == null || dot(floor, frame.r) < dot(left, frame.r)) {
                    left = floor;
                }
                if (right == null || dot(floor, frame.r) > dot(right, frame.r)) {
                    right = floor;
                }
                if (near == null || dot(floor, frame.u) < dot(near, frame.u)) {
                    near = floor;
                }
                if (top == null || dot(roof, frame.u) > dot(top, frame.u)) {
                    top = roof;
                }
            }
        }
        return List.of(new IsoCorner(left, cornerText(left, region), IsoCorner.LEFT),
                new IsoCorner(right, cornerText(right, region), IsoCorner.RIGHT),
                new IsoCorner(near, cornerText(near, region), IsoCorner.BELOW),
                new IsoCorner(top, cornerText(top, region), IsoCorner.ABOVE));
    }

    /** Coordinates of the block that sits in a box corner. */
    private static String cornerText(double[] point, Region region) {
        int x = point[0] == 0 ? region.min().x() : region.max().x();
        int y = point[1] == 0 ? region.min().y() : region.max().y();
        int z = point[2] == 0 ? region.min().z() : region.max().z();
        return x + "," + y + "," + z;
    }

    /** Marks each corner and places its label beside it, or as near as fits inside the image. */
    private static void drawCorners(int[] pixels, Frame frame, Labels labels) {
        int font = frame.cornerFont;
        int textH = PixelFont.HEIGHT * font;
        for (IsoCorner corner : frame.corners) {
            int[] at = project(frame, corner.point());
            Labels.Label label = Labels.Label.line(Labels.Kind.CORNER, 0, corner.text(), font, 0, -1, INK);
            int w = label.box().w();
            int x;
            int y;
            switch (corner.side()) {
                case IsoCorner.LEFT -> {
                    x = at[0] - 2 * font - w;
                    y = at[1] - textH / 2;
                }
                case IsoCorner.RIGHT -> {
                    x = at[0] + 2 * font;
                    y = at[1] - textH / 2;
                }
                case IsoCorner.BELOW -> {
                    x = at[0] - w / 2;
                    y = at[1] + 2 * font;
                }
                default -> {
                    x = at[0] - w / 2;
                    y = at[1] - 2 * font - textH;
                }
            }
            PixelFont.fill(pixels, frame.imageW, frame.imageH, at[0] - font, at[1] - font, 2 * font, 2 * font, INK);
            labels.place(label, false, List.of(new int[] {x, y}, new int[] {
                    Math.clamp(x, 0, Math.max(0, frame.imageW - w)), Math.clamp(y, 0, Math.max(0, frame.imageH - textH))}));
        }
    }

    private static Frame cameraFrame(View.Camera view, Region region, RenderOptions options, boolean wide) {
        Frame frame = new Frame();
        frame.perspective = true;
        aim(frame, view.yaw(), Math.clamp(view.pitch(), -89.9, 89.9));
        frame.w = side(options.maxSize(), options.maxSize());
        frame.h = side(options.maxSize() * (wide ? 9 : 12) / 16, options.maxSize());
        double tanHalf = Math.tan(Math.toRadians(view.fov() / 2));
        frame.scale = frame.h / 2.0 / tanHalf;
        frame.origin = new double[] {view.x() - region.min().x(), view.y() - region.min().y(), view.z() - region.min().z()};
        frame.footprintPerT = 1 / frame.scale;
        frame.imageW = frame.w;
        frame.imageH = frame.h;
        frame.caption = "First-person view from " + number(view.x()) + "," + number(view.y()) + "," + number(view.z())
                + ", yaw " + number(view.yaw()) + ", pitch " + number(view.pitch()) + ", fov " + number(view.fov())
                + ", showing blocks inside " + box(region) + " only.";
        return frame;
    }

    /** Sets forward, right and up from Minecraft angles (yaw 0 = south, pitch 90 = down). */
    private static void aim(Frame frame, double yawDegrees, double pitchDegrees) {
        double yaw = Math.toRadians(yawDegrees);
        double pitch = Math.toRadians(pitchDegrees);
        double[] f = {-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch)};
        double[] r = Tracer.unit(-f[2], 0, f[0]);
        double[] u = {r[1] * f[2] - r[2] * f[1], r[2] * f[0] - r[0] * f[2], r[0] * f[1] - r[1] * f[0]};
        frame.f = f;
        frame.r = r;
        frame.u = u;
    }

    private static String box(Region region) {
        return region.min().x() + "," + region.min().y() + "," + region.min().z() + " "
                + region.max().x() + "," + region.max().y() + "," + region.max().z();
    }

    private static String number(double value) {
        return value == Math.rint(value) ? Long.toString((long) value) : String.format(Locale.ROOT, "%.2f", value);
    }

    // ---- rulers for top and side views ----

    private static final class Ruler {
        int acrossMin;
        int acrossMax;
        boolean acrossFlip;
        int downMin;
        int downMax;
        boolean downFlip;
        int fontScale;
        int marginLeft;
        int marginTop;

        /** Coordinates along the image's horizontal axis; {@code flip} when they fall from left to right. */
        void across(int min, int max, boolean flip) {
            acrossMin = min;
            acrossMax = max;
            acrossFlip = flip;
        }

        /** Coordinates along the image's vertical axis; {@code flip} when they fall from top to bottom. */
        void down(int min, int max, boolean flip) {
            downMin = min;
            downMax = max;
            downFlip = flip;
        }

        void layout(int maxSize) {
            fontScale = maxSize >= 384 ? 2 : 1;
            marginLeft = labelWidth(downMin, downMax) + 3 * fontScale;
            marginTop = PixelFont.HEIGHT * fontScale + 3 * fontScale;
        }

        private int labelWidth(int min, int max) {
            return Math.max(PixelFont.width(Integer.toString(min), fontScale), PixelFont.width(Integer.toString(max), fontScale));
        }

        /**
         * Draws a tick at each labelled column and row and places its label: centred on it, but moved inside the
         * image (and off the corner) when the end of the ruler would cut it. A label that would then cover its
         * neighbour is dropped.
         */
        void draw(int[] pixels, Frame frame, Labels labels) {
            int acrossStep = step((labelWidth(acrossMin, acrossMax) + 2 * fontScale) / frame.scale);
            int downStep = step((PixelFont.HEIGHT * fontScale + 2) / frame.scale);
            int textH = PixelFont.HEIGHT * fontScale;
            for (int i : endsFirst(acrossMax - acrossMin, acrossFlip ? acrossMax : acrossMin, acrossFlip ? -1 : 1,
                    acrossStep)) {
                int value = acrossFlip ? acrossMax - i : acrossMin + i;
                Labels.Label label = Labels.Label.line(Labels.Kind.RULER, 0, Integer.toString(value), fontScale, 0, -1,
                        INK);
                int centre = frame.offX + (int) ((i + 0.5) * frame.scale);
                // The top-left corner is empty, so the first label may lean into it.
                int x = Math.clamp(centre - label.box().w() / 2, 0, Math.max(0, frame.imageW - label.box().w()));
                labels.place(label, false, List.<int[]>of(new int[] {x, fontScale}));
                PixelFont.fill(pixels, frame.imageW, frame.imageH, centre, marginTop - fontScale, 1, fontScale, INK);
            }
            for (int i : endsFirst(downMax - downMin, downFlip ? downMax : downMin, downFlip ? -1 : 1, downStep)) {
                int value = downFlip ? downMax - i : downMin + i;
                Labels.Label label = Labels.Label.line(Labels.Kind.RULER, 0, Integer.toString(value), fontScale, 0, -1,
                        INK);
                int centre = frame.offY + (int) ((i + 0.5) * frame.scale);
                int y = Math.clamp(centre - textH / 2, frame.offY, Math.max(frame.offY, frame.imageH - textH));
                labels.place(label, false, List.<int[]>of(new int[] {marginLeft - 2 * fontScale - label.box().w(), y}));
                PixelFont.fill(pixels, frame.imageW, frame.imageH, marginLeft - fontScale, centre, fontScale, 1, INK);
            }
        }

        /**
         * Indexes 0..last whose coordinate (start + sign * index) is a multiple of step, the first and last of them
         * before the rest, so that when an end label is moved inside the image its neighbour gives way, not the end.
         */
        private static List<Integer> endsFirst(int last, int start, int sign, int step) {
            List<Integer> labelled = new ArrayList<>();
            for (int i = 0; i <= last; i++) {
                if (Math.floorMod(start + sign * i, step) == 0) {
                    labelled.add(i);
                }
            }
            if (labelled.size() > 2) {
                labelled.add(1, labelled.removeLast());
            }
            return labelled;
        }

        /** Smallest step from 1, 2, 5, 10, 20, 50, ... that is at least {@code blocks} wide. */
        private static int step(double blocks) {
            int[] bases = {1, 2, 5};
            for (int magnitude = 1; magnitude <= 100_000_000; magnitude *= 10) {
                for (int base : bases) {
                    if (base * magnitude >= blocks) {
                        return base * magnitude;
                    }
                }
            }
            return 1_000_000_000;
        }
    }
}
