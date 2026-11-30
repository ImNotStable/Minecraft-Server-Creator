package io.github.imnotstable.msc.textures;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntBinaryOperator;
import org.junit.jupiter.api.Test;

class TextureReviewTest {
    private static Texture of(int size, IntBinaryOperator grey) {
        Texture t = new Texture(size, size);
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int v = grey.applyAsInt(x, y);
                t.set(x, y, 0xFF000000 | v << 16 | v << 8 | v);
            }
        }
        return t;
    }

    private static List<String> names(Texture t, boolean block) {
        return TextureReview.texture(t, block).stream().map(TextureReview.Finding::name).toList();
    }

    @Test
    void speckleIsPixelsUnlikeAllNeighbours() {
        assertThat(names(of(16, (x, y) -> 40 + 30 * ((x + 2 * y) % 5)), false)).contains("speckle");
        assertThat(names(of(16, (x, y) -> 40 + 60 * (((x / 4) + (y / 4)) % 3)), false)).doesNotContain("speckle");
    }

    @Test
    void diagonalLineArtIsNotFlaggedAsSpeckle() {
        Texture key = PaletteText.parse(
                List.of("o=#4a3210", "y=#e8b84a", "l=#ffe9a0", "d=#a8741f"),
                List.of(
                        "................",
                        "..oooo..........",
                        ".oyllyo.........",
                        "oyl..dyo........",
                        "oyl..dyo........",
                        ".oyyyyo.........",
                        "..ooyyoo........",
                        "....oylo........",
                        ".....oylo.......",
                        "......oylo......",
                        ".......oylo.....",
                        "........oyyo.oo.",
                        ".........oyyoyyo",
                        "..........oyyyo.",
                        "...........ooyo.",
                        "................"));
        assertThat(names(key, false)).doesNotContain("speckle");

        java.util.Random rnd = new java.util.Random(42);
        Texture noiseItem = of(16, (x, y) -> 40 + 35 * rnd.nextInt(6));
        assertThat(names(noiseItem, false)).contains("speckle");

        Texture noiseBlock = of(16, (x, y) -> 40 + 35 * rnd.nextInt(6));
        assertThat(names(noiseBlock, true)).contains("speckle");

        // seed 2: ~28% of pixels sit in a diagonal run at length 3 (passes), ~34% at length 4 (flagged), so lowering STROKE_RUN fails this
        java.util.Random rnd4 = new java.util.Random(2);
        Texture fourTone = of(16, (x, y) -> 40 + 60 * rnd4.nextInt(4));
        assertThat(names(fourTone, false)).contains("speckle");
    }

    @Test
    void flatFillAndLowContrast() {
        Texture flat = of(16, (x, y) -> x == 3 && y < 4 ? 90 : 128);
        assertThat(names(flat, false)).contains("flat fill").doesNotContain("low contrast");
        assertThat(names(of(16, (x, y) -> 120 + 6 * (((x / 4) + (y / 4)) % 3)), false)).containsExactly("low contrast");
    }

    @Test
    void colorCountOutOfRangeForSize() {
        assertThat(names(of(16, (x, y) -> x + 16 * y % 255), false)).contains("too many colors");
        Texture two = of(16, (x, y) -> x < 8 ? 40 : 200);
        assertThat(names(two, false)).contains("too few colors");
    }

    @Test
    void blockHolesNeedAFewTransparentPixels() {
        Texture t = of(16, (x, y) -> 40 + 60 * (((x / 4) + (y / 4)) % 3));
        t.set(5, 5, 0);
        assertThat(names(t, true)).contains("alpha holes");
        assertThat(names(t, false)).doesNotContain("alpha holes");
    }

    @Test
    void tilingSeamComparesOppositeEdges() {
        assertThat(names(of(16, (x, y) -> 10 + x * 14), true)).contains("tiling seam");
        assertThat(names(of(16, (x, y) -> (int) (128 + 100 * Math.sin(2 * Math.PI * x / 16)) + y % 2), true))
                .doesNotContain("tiling seam");
    }

    @Test
    void animationStripIsJudgedOnItsFirstFrame() {
        Texture strip = new Texture(16, 32);
        strip.draw(of(16, (x, y) -> 40 + 30 * ((x + 2 * y) % 5)), 0, 0);
        strip.draw(of(16, (x, y) -> 40 + 60 * (((x / 4) + (y / 4)) % 3)), 0, 16);
        assertThat(names(strip, false)).contains("speckle");
    }

    private static byte[] text(String s) {
        return s.getBytes(StandardCharsets.UTF_8);
    }

    @Test
    void packFindsUnreferencedMissingAndTallGlyphs() {
        Map<String, byte[]> files = new HashMap<>();
        files.put("pack.mcmeta", text("{\"pack\":{\"pack_format\":97,\"description\":\"x\"}}"));
        byte[] good = of(16, (x, y) -> 40 + 60 * (((x / 4) + (y / 4)) % 3)).toPng();
        files.put("assets/msc/textures/item/ruby.png", good);
        files.put("assets/msc/textures/item/lost.png", good);
        files.put("assets/msc/models/item/ruby.json", text("{\"parent\":\"minecraft:item/generated\","
                + "\"textures\":{\"layer0\":\"msc:item/ruby\"}}"));
        files.put("assets/msc/models/item/orphan.json", text("{\"parent\":\"minecraft:item/generated\","
                + "\"textures\":{\"layer0\":\"msc:item/ruby\"}}"));
        files.put("assets/msc/items/ruby.json", text("{\"model\":{\"type\":\"minecraft:model\",\"model\":\"msc:item/ruby\"}}"));
        files.put("assets/msc/items/gone.json", text("{\"model\":{\"type\":\"minecraft:model\",\"model\":\"msc:item/gone\"}}"));
        files.put("assets/msc/font/hud.json", text("{\"providers\":[{\"type\":\"bitmap\",\"file\":\"msc:font/coin.png\","
                + "\"height\":16,\"ascent\":8,\"chars\":[\"a\"]}]}"));
        Map<String, List<TextureReview.Finding>> found = TextureReview.pack(files);
        assertThat(found.get("assets/msc/textures/item/lost.png")).extracting(TextureReview.Finding::name)
                .containsExactly("unreferenced texture");
        assertThat(found.get("assets/msc/models/item/orphan.json")).extracting(TextureReview.Finding::name)
                .containsExactly("unreferenced model");
        assertThat(found.get("assets/msc/items/gone.json")).extracting(TextureReview.Finding::name)
                .containsExactly("missing file");
        assertThat(found.get("assets/msc/font/hud.json")).extracting(TextureReview.Finding::name)
                .contains("tall glyph", "missing file");
        assertThat(found).doesNotContainKeys("assets/msc/textures/item/ruby.png", "assets/msc/models/item/ruby.json");
    }
}
