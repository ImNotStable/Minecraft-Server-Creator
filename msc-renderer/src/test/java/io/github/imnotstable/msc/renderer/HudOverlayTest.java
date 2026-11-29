package io.github.imnotstable.msc.renderer;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Each HUD element lands where a client at GUI scale 2 draws it; checked by region, no golden image (ADR 0152). */
class HudOverlayTest {
    private static final int W = 512;
    private static final int H = 288;
    private static final int SKY = 0x6688aa;

    private static int[] drawn(HudOverlay.Screen screen) {
        int[] pixels = new int[W * H];
        Arrays.fill(pixels, SKY);
        HudOverlay.draw(pixels, W, H, screen);
        return pixels;
    }

    /** True when some pixel in [x0, x1) x [y0, y1) is not sky. */
    private static boolean marked(int[] pixels, int x0, int y0, int x1, int y1) {
        for (int y = y0; y < y1; y++) {
            for (int x = x0; x < x1; x++) {
                if (pixels[y * W + x] != SKY) {
                    return true;
                }
            }
        }
        return false;
    }

    @Test
    void elementsSitWhereTheClientPutsThem() {
        List<String> hotbar = List.of("diamond_sword", "", "", "", "", "", "", "", "");
        int[] full = drawn(new HudOverlay.Screen(List.of("Arena", "Kills 3", "Time 1:20"),
                List.of(new HudOverlay.Bar("Boss", 0.5f)), null, null, "Score 10", hotbar, 0));
        assertThat(marked(full, W * 3 / 4, H / 3, W, H * 2 / 3)).as("sidebar right-centre").isTrue();
        assertThat(marked(full, W / 3, 0, W * 2 / 3, 20)).as("boss bar top-centre").isTrue();
        assertThat(marked(full, W / 3, H - 42, W * 2 / 3, H - 34)).as("action bar above the hotbar").isTrue();
        assertThat(marked(full, W / 3, H - 12, W * 2 / 3, H)).as("hotbar bottom-centre").isTrue();
        assertThat(marked(full, 0, 0, W / 4, H / 4)).as("top-left stays clear").isFalse();
        assertThat(marked(full, W / 3, H / 3, W * 2 / 3, H * 2 / 3)).as("centre clear without a title").isFalse();

        int[] bare = drawn(new HudOverlay.Screen(List.of(), List.of(), "Round 2", "Fight", null, hotbar, 0));
        assertThat(marked(bare, W / 3, H / 3, W * 2 / 3, H * 2 / 3)).as("title centre").isTrue();
        assertThat(marked(bare, W * 3 / 4, H / 3, W, H * 2 / 3)).as("no sidebar").isFalse();
        assertThat(marked(bare, W / 3, 0, W * 2 / 3, 20)).as("no boss bar").isFalse();
    }

    @Test
    void slotsShowInitials() {
        assertThat(HudOverlay.initials("diamond_sword")).isEqualTo("DS");
        assertThat(HudOverlay.initials("bow")).isEqualTo("BO");
        assertThat(HudOverlay.initials("Kit Selector")).isEqualTo("KS");
    }

    @Test
    void screenIsSixteenByNine() {
        Scenes scene = new Scenes(0, 0, 0, 15, 15, 15).fill(0, 0, 0, 15, 0, 15, "stone");
        RenderResult r = new WorldRenderer().renderScreen(scene.grid(), new View.Camera(8, 3, 8, 0, 30, 70),
                new HudOverlay.Screen(List.of(), List.of(), null, null, null, List.of(), 0), 512);
        assertThat(r.width()).isEqualTo(512);
        assertThat(r.height()).isEqualTo(288);
        assertThat(r.caption()).contains("HUD drawn over it");
    }
}
