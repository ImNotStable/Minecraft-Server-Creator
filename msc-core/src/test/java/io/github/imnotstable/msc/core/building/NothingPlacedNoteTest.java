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

    @Test
    void decorateOnEdgeWithNoRoomSaysRoomsOnly() throws Exception {
        assertThat(notes("""
                fill 0,0,0 9,0,9 stone_bricks
                decorate 0,0,0 9,0,9 lantern[hanging=false] on=edge
                """)).singleElement().asString().contains("no indoor floor beside a wall in its box (edge and corner");
    }

    @Test
    void outlineOnOneLayerBoxPointsAtWalls() throws Exception {
        assertThat(notes("fill 0,0,0 9,0,9 stone_bricks outline")).containsExactly(
                "step 1: outline on a box 1 block high is the whole layer; walls gives the ring");
        assertThat(notes("fill 0,0,0 0,5,9 stone_bricks outline")).containsExactly(
                "step 1: outline on a box 1 block wide is the whole box; outline needs a box at least 3 thick on each side");
    }

    @Test
    void clumpWithOneBlockPointsAtMixesOnlyWithReplace() throws Exception {
        assertThat(notes("fill 0,0,0 3,3,3 stone clump=3")).isEmpty();
        assertThat(notes("fill 0,0,0 3,3,3 stone clump=3 replace=air")).singleElement().asString()
                .startsWith("step 1: clump= arranges a mix; with one block every match is replaced");
    }

    @Test
    void fillNotesAreStepNotesNotDetailBlocks() throws Exception {
        List<Step> parsed = new BuildScript("world", null).parse("fill 0,0,0 9,0,9 stone_bricks outline");
        Canvas canvas = Builder.drawJoined(new Step.Group(parsed).bounds(), parsed, NothingPlacedNoteTest::world);
        assertThat(canvas.notes()).isEmpty();
        assertThat(canvas.emptySteps()).hasSize(1);
    }
}
