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
        return Builder.drawJoined(new Step.Group(parsed).bounds(), parsed, NothingPlacedNoteTest::world).stepNotes();
    }

    @Test
    void baseTrimOnBrickWallsAboveGrassAddsNoNote() throws Exception {
        assertThat(notes("""
                fill -1,-1,-1 4,-1,4 grass_block
                fill 0,0,0 3,1,3 stone_bricks
                trim 0,0,0 3,1,3 stone_brick_slab at=base
                """)).isEmpty();
    }

    @Test
    void baseTrimWarnsWhenItsBoxIncludesAHill() throws Exception {
        List<Step> parsed = new BuildScript("world", null).parse("""
                fill -2,-1,-1 4,-1,4 grass_block
                fill 0,0,0 3,1,3 stone_bricks
                fill -1,0,0 -1,0,3 dirt
                fill -1,1,0 -1,1,3 grass_block
                trim -1,0,0 3,1,3 stone_brick_slab at=base
                """);
        Canvas canvas = Builder.drawJoined(new Step.Group(parsed).bounds(), parsed, NothingPlacedNoteTest::world);
        assertThat(canvas.stepNotes()).containsExactly("step 5 trim at=base: 8 of its blocks land on ground, "
                + "not on the building; set the box to the building's footprint");
        assertThat(canvas.planned(-2, 0, -1)).contains("stone_brick_slab");
    }

    @Test
    void baseTrimOnCobblestoneWallsAboveStoneAddsNoNote() throws Exception {
        assertThat(notes("""
                fill -1,-1,-1 4,-1,4 stone
                fill 0,0,0 3,1,3 cobblestone
                trim 0,0,0 3,1,3 stone_brick_slab at=base
                """)).isEmpty();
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
                "step 1 outline on a box 1 block high is the whole layer; walls gives the ring");
        assertThat(notes("fill 0,0,0 0,5,9 stone_bricks outline")).containsExactly(
                "step 1 outline on a box 1 block wide is the whole box; outline needs a box at least 3 thick on each side");
    }

    @Test
    void clumpWithOneBlockPointsAtMixesOnlyWithReplace() throws Exception {
        assertThat(notes("fill 0,0,0 3,3,3 stone clump=3")).isEmpty();
        assertThat(notes("fill 0,0,0 3,3,3 stone clump=3 replace=air")).singleElement().asString()
                .startsWith("step 1 clump= arranges a mix; with one block every match is replaced");
    }

    @Test
    void fillNotesAreStepNotesNotDetailBlocks() throws Exception {
        List<Step> parsed = new BuildScript("world", null).parse("fill 0,0,0 9,0,9 stone_bricks outline");
        Canvas canvas = Builder.drawJoined(new Step.Group(parsed).bounds(), parsed, NothingPlacedNoteTest::world);
        assertThat(canvas.notes()).isEmpty();
        assertThat(canvas.stepNotes()).hasSize(1);
    }

    @Test
    void topTrimUnderARoofNamesTheAtThatWouldPlace() throws Exception {
        assertThat(notes("""
                fill -1,-1,-1 4,-1,4 grass_block
                fill 0,0,0 3,1,3 stone_bricks
                fill 0,2,0 3,2,3 stone_bricks
                trim 0,0,0 3,1,3 stone_brick_slab at=top
                """)).singleElement().asString()
                .isEqualTo("step 4 trim placed nothing: no top edge in its box (a block with open air above, "
                        + "not under a roof); at=base would place 20, at=band level=1 would place 20");
    }
}
