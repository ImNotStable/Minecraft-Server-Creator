package io.github.imnotstable.msc.core.building;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.protocol.world.BlockGrid;
import io.github.imnotstable.msc.protocol.world.Region;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The note a reshaping step adds when it removes or moves fittings (candles, lanterns, ...). */
class DetailHitsTest {
    private static BlockGrid world(Region r) {
        int[] blocks = new int[Math.toIntExact(r.volume())];
        return new BlockGrid(r, List.of("minecraft:air"), blocks);
    }

    private static List<String> notes(String steps) throws Exception {
        List<Step> parsed = new BuildScript("world", null).parse(steps);
        return Builder.drawJoined(new Step.Group(parsed).bounds(), parsed, DetailHitsTest::world).notes();
    }

    @Test
    void weatherBreakOverACandleSaysSo() throws Exception {
        List<String> notes = notes("""
                fill 0,0,0 9,0,9 stone_bricks
                fill 0,1,0 9,1,9 candle
                weather 0,0,0 9,2,9 amount=0 break=100
                """);
        assertThat(notes).singleElement().asString().startsWith("step 3 weather: removed ").contains("candle at ");
    }

    @Test
    void replaceLeavesTheCandleAndSaysNothing() throws Exception {
        assertThat(notes("""
                fill 0,0,0 9,0,9 stone_bricks
                fill 0,1,0 9,1,9 candle
                weather 0,0,0 9,2,9 amount=0 break=100 replace=stone_bricks
                """)).isEmpty();
    }

    @Test
    void manyHitsShowFivePositionsAndACount() throws Exception {
        List<String> notes = notes("""
                fill 0,0,0 49,0,0 stone_bricks
                fill 0,1,0 49,1,0 lantern[hanging=false]
                weather 0,0,0 49,2,0 amount=0 break=100
                """);
        assertThat(notes).hasSize(1);
        String line = notes.getFirst();
        assertThat(line.split(",1,0", -1).length - 1).isLessThanOrEqualTo(5);
        assertThat(line).contains("lantern").contains(" fittings in all)");
    }

    @Test
    void paintLeavesFittingsAndPaintsTheFloorBeneath() throws Exception {
        List<Step> parsed = new BuildScript("world", null).parse("""
                fill 0,0,0 9,0,9 stone_bricks
                set 3,1,3 campfire[facing=north]
                set 5,1,5 lantern[hanging=false]
                paint 0,0,0 9,3,9 mud
                """);
        Canvas c = Builder.drawJoined(new Step.Group(parsed).bounds(), parsed, DetailHitsTest::world);
        assertThat(c.planned(3, 1, 3)).startsWith("minecraft:campfire");
        assertThat(c.planned(5, 1, 5)).startsWith("minecraft:lantern");
        assertThat(c.planned(3, 0, 3)).isEqualTo("minecraft:mud");
        assertThat(c.notes()).isEmpty();
    }

    @Test
    void paintCountsAsReshapingForTheSafetyNet() throws Exception {
        assertThat(DetailHits.reshapes(new BuildScript("world", null).parse("paint 0,0,0 3,3,3 mud").getFirst())).isTrue();
    }

    @Test
    void fullBlocksWithAFittingSubstringAreNotDetail() {
        assertThat(DetailHits.detail("minecraft:bedrock")).isFalse();
        assertThat(DetailHits.detail("minecraft:sea_lantern")).isFalse();
        assertThat(DetailHits.detail("minecraft:white_bed[part=head]")).isTrue();
        assertThat(DetailHits.detail("minecraft:soul_lantern")).isTrue();
        assertThat(DetailHits.detail("minecraft:heavy_weighted_pressure_plate")).isTrue();
        assertThat(DetailHits.detail("minecraft:oak_trapdoor")).isTrue();
    }
}
