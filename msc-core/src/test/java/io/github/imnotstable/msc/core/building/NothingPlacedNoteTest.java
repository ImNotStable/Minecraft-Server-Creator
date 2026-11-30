package io.github.imnotstable.msc.core.building;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.protocol.world.BlockGrid;
import io.github.imnotstable.msc.protocol.world.Region;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The canvas note a step adds when it placed nothing (proposal 94). */
class NothingPlacedNoteTest {
    private static BlockGrid world(Region r) {
        return new BlockGrid(r, List.of("minecraft:air"), new int[Math.toIntExact(r.volume())]);
    }

    private static List<String> notes(String steps) throws Exception {
        List<Step> parsed = new BuildScript("world", null).parse(steps);
        return Builder.drawJoined(new Step.Group(parsed).bounds(), parsed, NothingPlacedNoteTest::world).emptySteps();
    }

    @Test
    void decorateWhoseBoxEndsAtTheTopsNamesTheStep() throws Exception {
        assertThat(notes("""
                fill 0,0,0 9,0,9 stone_bricks
                decorate 0,0,0 9,0,9 lantern[hanging=false] on=top spacing=6
                """)).singleElement().asString()
                .startsWith("step 2 decorate placed nothing: no top surface in its box").contains("raise the box top");
    }

    @Test
    void decorateThatPlacesLanternsAddsNoNote() throws Exception {
        assertThat(notes("""
                fill 0,0,0 9,0,9 stone_bricks
                decorate 0,0,0 9,1,9 lantern[hanging=false] on=top spacing=6
                """)).isEmpty();
    }

    @Test
    void replaceThatMatchedNothingSaysSo() throws Exception {
        assertThat(notes("""
                fill 0,0,0 9,0,9 stone_bricks
                fill 0,0,0 9,0,9 oak_planks replace=glass
                """)).singleElement().asString()
                .isEqualTo("step 2 fill placed nothing: replace= matched no block in its box");
    }

    @Test
    void decorateWithReplaceAndBoxBelowTheTopsGivesBothReasons() throws Exception {
        assertThat(notes("""
                fill 0,0,0 9,1,9 stone_bricks
                decorate 0,0,0 9,0,9 lantern[hanging=false] on=top replace=stone_bricks
                """)).singleElement().asString()
                .startsWith("step 2 decorate placed nothing: replace= matched no block in its box, or no top surface")
                .contains("raise the box top");
    }
}
