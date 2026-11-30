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
}
