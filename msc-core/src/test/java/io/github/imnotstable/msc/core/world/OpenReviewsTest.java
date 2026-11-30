package io.github.imnotstable.msc.core.world;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.protocol.world.BlockGrid;
import io.github.imnotstable.msc.protocol.world.Region;
import java.util.List;
import org.junit.jupiter.api.Test;

class OpenReviewsTest {
    private static final Review FAILED = Review.of("review: 10 blocks", List.of("bare base: add a plinth (trim "
            + "at=base)", "floating: 3 blocks (at 1,2,3; 4,5,6)"), true);
    private static final Review PASSED = Review.of("review: 10 blocks", List.of(), true);

    @Test
    void textureReviewsAreListedAndCountedButNeverHoldTheGate() {
        OpenReviews open = new OpenReviews();
        assertThat(open.count()).isEmpty();
        for (String name : new String[] {"a", "b", "c", "d"}) {
            open.recordTexture("assets/msc/textures/item/" + name + ".png", java.util.List.of("speckle 40%"));
        }
        assertThat(open.count()).startsWith("4 texture or pack reviews still failing");
        assertThat(open.line()).contains("item/a.png: speckle 40%");
        assertThat(open.gate(Region.of("msc:a", 0, 60, 0, 10, 70, 10))).isNull();
        open.replaceTextures(java.util.Map.of("assets/msc/textures/item/b.png", java.util.List.of("flat fill 90%")));
        assertThat(open.count()).startsWith("1 texture or pack review still failing");
        open.recordTexture("assets/msc/textures/item/b.png", java.util.List.of());
        assertThat(open.line()).isEmpty();
    }

    @Test
    void aFailedReviewStaysListedUntilTheSameRegionPasses() {
        OpenReviews open = new OpenReviews();
        Region hut = Region.of("msc:a", 0, 60, 0, 10, 70, 10);
        open.record(hut, FAILED);
        open.record(Region.of("msc:b", 0, 60, 0, 10, 70, 10), FAILED);
        assertThat(open.count()).isEqualTo("2 reviews still failing (msc_status lists them): the work is not done");
        assertThat(open.line()).startsWith("reviews still failing (2;")
                .contains("\n- msc:a 0,60,0 10,70,10: bare base, floating");
        // A wider region that passes does not settle it: run 8 widened regions until one passed.
        open.record(Region.of("msc:a", -5, 50, -5, 20, 90, 20), PASSED);
        assertThat(open.line()).startsWith("reviews still failing (2;");
        open.record(hut, PASSED);
        assertThat(open.line()).startsWith("reviews still failing (1;").doesNotContain("msc:a");
        open.record(Region.of("msc:b", 0, 60, 0, 10, 70, 10), PASSED);
        assertThat(open.line()).isEmpty();
    }

    @Test
    void aFailingReviewReplacesNearIdenticalFailuresInsideItButAPassingOneSettlesNoOther() {
        OpenReviews open = new OpenReviews();
        open.record(Region.of("msc:a", -17, -61, -18, 17, -50, 17), FAILED);
        open.record(Region.of("msc:a", -17, -61, -19, 17, -50, 17), FAILED);
        assertThat(open.line()).startsWith("reviews still failing (1;").contains("-17,-61,-19");
        // Too far apart (3 blocks a side) or outside the new region: both stay listed.
        open.record(Region.of("msc:a", -17, -61, -22, 17, -50, 17), FAILED);
        open.record(Region.of("msc:a", -17, -61, -19, 17, -50, 17), FAILED);
        assertThat(open.line()).startsWith("reviews still failing (2;");
        // A passing wider region settles only its own region (ADR 0095).
        open.record(Region.of("msc:a", -18, -62, -20, 18, -49, 18), PASSED);
        assertThat(open.line()).startsWith("reviews still failing (2;");
    }

    @Test
    void threeFailingReviewsStopNewBuildsButNotFixes() {
        OpenReviews open = new OpenReviews();
        Region elsewhere = Region.of("msc:a", 500, 60, 500, 510, 70, 510);
        for (int i = 0; i < 2; i++) {
            open.record(Region.of("msc:a", i * 100, 60, 0, i * 100 + 10, 70, 10), FAILED);
        }
        assertThat(open.gate(elsewhere)).isNull();
        open.record(Region.of("msc:a", 200, 60, 0, 210, 70, 10), FAILED);
        assertThat(open.gate(elsewhere)).startsWith("nothing placed: 3 reviews still fail")
                .contains("- msc:a 200,60,0 210,70,10: bare base, floating");
        assertThat(open.gate(Region.of("msc:a", 205, 60, 5, 220, 70, 20))).isNull(); // fixing one of them
        assertThat(open.gate(Region.of("msc:b", 205, 60, 5, 220, 70, 20))).isNotNull(); // another world
    }

    @Test
    void aChangeMscCannotLocateIsRefusedByTheGateAndReopensChangedPassesAnywhere() {
        OpenReviews open = new OpenReviews();
        Region house = Region.of("msc:a", 0, 60, 0, 10, 70, 10);
        Region shed = Region.of("msc:b", 50, 60, 50, 60, 70, 60);
        open.record(house, PASSED);
        open.record(shed, PASSED);
        assertThat(open.gate(null)).isNull();
        open.reopen(null, java.util.Set.of(shed));
        assertThat(open.line()).contains("msc:a 0,60,0 10,70,10: edited since it passed").doesNotContain("msc:b");
        for (int i = 1; i < OpenReviews.GATE; i++) {
            open.record(Region.of("msc:a", i * 100, 60, 0, i * 100 + 10, 70, 10), FAILED);
        }
        assertThat(open.gate(null)).startsWith("nothing placed: 3 reviews still fail");
    }

    @Test
    void anUndoAsksForAReviewAgainAndDropsAnUndoneUnreviewedBuild() {
        OpenReviews open = new OpenReviews();
        Region hut = Region.of("msc:a", 0, 60, 0, 10, 70, 10);
        Region dock = Region.of("msc:a", 100, 60, 100, 120, 64, 110);
        open.record(hut, FAILED);
        open.edited(dock, OpenReviews.UNREVIEWED_BLOCKS);
        open.undone(Region.of("msc:a", 99, 60, 99, 121, 70, 111));
        assertThat(open.line()).contains("0,60,0 10,70,10: bare base, floating")
                .doesNotContain("never reviewed");
        open.undone(hut);
        assertThat(open.line()).contains("0,60,0 10,70,10: changed by an undo or backup since it failed");
        open.record(hut, Review.of("review: nothing built above the ground", List.of(), true));
        assertThat(open.line()).isEmpty();
    }

    @Test
    void failingReviewsFromTheLedgerAreOpenAgainAndARemovedWorldIsForgotten() {
        OpenReviews open = new OpenReviews();
        Region hut = Region.of("msc:a", 0, 60, 0, 10, 70, 10);
        Region passedSince = Region.of("msc:a", 50, 60, 50, 60, 70, 60);
        open.record(passedSince, PASSED);
        open.restore(java.util.Map.of(hut, java.util.List.of("bare base"), passedSince, java.util.List.of("bare base"),
                Region.of("msc:gone", 0, 0, 0, 1, 1, 1), java.util.List.of("floating")));
        assertThat(open.count()).startsWith("2 reviews still failing");
        open.forget("msc:gone");
        assertThat(open.line()).contains("msc:a 0,60,0 10,70,10: bare base").doesNotContain("msc:gone");
    }

    @Test
    void anEditAfterAPassReopensTheReviewItTouches() {
        OpenReviews open = new OpenReviews();
        Region house = Region.of("msc:a", 0, 60, 0, 10, 70, 10);
        Region other = Region.of("msc:a", 50, 60, 50, 60, 70, 60);
        open.record(house, PASSED);
        open.record(other, PASSED);
        open.edited(Region.of("msc:a", -20, 55, -20, 20, 80, 20)); // landscaping the town around the house
        assertThat(open.line()).contains("- msc:a 0,60,0 10,70,10: edited since it passed").doesNotContain("50,60,50");
        open.record(house, PASSED);
        assertThat(open.line()).isEmpty();
    }

    @Test
    void aBigBuildNoReviewCoversIsListedUntilReviewed() {
        OpenReviews open = new OpenReviews();
        open.edited(Region.of("msc:a", 0, 60, 0, 10, 62, 30), 120); // a dock deck
        open.edited(Region.of("msc:a", 11, 58, 0, 14, 62, 30), 60); // its posts, touching it: the same build
        open.edited(Region.of("msc:a", 100, 60, 100, 100, 61, 100), 2); // a sign: not a build
        assertThat(open.count()).isEqualTo("1 build never reviewed (msc_status lists them): the work is not done");
        assertThat(open.line()).startsWith("builds never reviewed (1;")
                .contains("- msc:a 0,58,0 14,62,30: never reviewed (180 blocks placed)").doesNotContain("100,60,100");
        open.record(Region.of("msc:a", -2, 55, -2, 16, 70, 32), FAILED);
        assertThat(open.line()).startsWith("reviews still failing (1;").doesNotContain("never reviewed");
        open.edited(Region.of("msc:a", 2, 60, 2, 8, 66, 8), 400); // fixing the failing build
        open.edited(Region.of("msc:a", 40, 60, 0, 50, 70, 10), 300); // a house 26 blocks away
        open.edited(Region.of("msc:a", 52, 60, 0, 60, 70, 10), 300); // its neighbour, a gap of 1 between
        assertThat(open.line()).contains("40,60,0 50,70,10: never reviewed", "52,60,0 60,70,10: never reviewed")
                .doesNotContain("2,60,2");
    }

    @Test
    void theSameFailureThreeTimesWithNoProgressIsAStall() {
        OpenReviews open = new OpenReviews();
        Region house = Region.of("msc:a", 0, 60, 0, 10, 70, 10);
        Review bare80 = Review.of("review: 10 blocks", List.of("bare base: 80% of the faces"), true);
        Review bare60 = Review.of("review: 10 blocks", List.of("bare base: 60% of the faces"), true);
        assertThat(open.recordAndCheck(house, bare80)).isEmpty();
        assertThat(open.recordAndCheck(house, bare60)).isEmpty(); // better: not counted
        assertThat(open.recordAndCheck(house, bare60)).isEmpty();
        assertThat(open.recordAndCheck(house, bare60)).startsWith("STALLED: this region has failed 3 reviews in a row "
                + "on the same findings (bare base)");
        assertThat(open.recordAndCheck(house, PASSED)).isEmpty();
        assertThat(open.recordAndCheck(house, bare60)).isEmpty(); // a fresh streak after a pass
    }

    @Test
    void aPassingReviewOfAPartLeavesTheWholeFailing() {
        OpenReviews open = new OpenReviews();
        open.record(Region.of("msc:a", 0, 60, 0, 100, 90, 100), FAILED);
        open.record(Region.of("msc:a", 0, 60, 0, 10, 70, 10), PASSED);
        assertThat(open.line()).contains("msc:a 0,60,0 100,90,100");
    }

    private static BlockGrid grid(Region region, String block) {
        int[] blocks = new int[(int) region.volume()];
        return new BlockGrid(region, java.util.List.of(block), blocks);
    }

    /** ADR 0119: a region whose blocks did not change since its last review gets that review back in a few lines. */
    @Test
    void anUnchangedRegionGetsItsLastVerdictInAFewLines() {
        OpenReviews open = new OpenReviews();
        Region hut = Region.of("msc:a", 0, 60, 0, 3, 63, 3);
        int[] reviews = {0};
        java.util.function.Supplier<Review> reviewer = () -> {
            reviews[0]++;
            return FAILED;
        };
        assertThat(open.review(hut, grid(hut, "minecraft:stone"), false, reviewer).text()).isEqualTo(FAILED.render());
        OpenReviews.Checked again = open.review(hut, grid(hut, "minecraft:stone"), false, reviewer);
        assertThat(again.text()).startsWith("UNCHANGED: no block in this region changed")
                .contains("\nverdict: NOT DONE, 2 checks below the bar\nfix first: 1) bare base")
                .doesNotContain("review: 10 blocks");
        assertThat(again.review()).isEqualTo(FAILED);
        assertThat(again.stall()).isEmpty();
        assertThat(reviews[0]).isEqualTo(1);
        // Unchanged re-reviews are not edits that failed: however many, they never make a stall.
        for (int i = 0; i < OpenReviews.STALL; i++) {
            assertThat(open.review(hut, grid(hut, "minecraft:stone"), false, reviewer).stall()).isEmpty();
        }
        // A changed block, or another floor, reviews again.
        open.review(hut, grid(hut, "minecraft:cobblestone"), false, reviewer);
        open.review(hut, grid(hut, "minecraft:cobblestone"), true, reviewer);
        assertThat(reviews[0]).isEqualTo(3);
        assertThat(open.line()).contains("msc:a 0,60,0 3,63,3: bare base, floating");
    }

    @Test
    void anUnchangedPassStillPassesAfterANoOpEditReopenedIt() {
        OpenReviews open = new OpenReviews();
        Region hut = Region.of("msc:a", 0, 60, 0, 3, 63, 3);
        Review pass = PASSED;
        open.review(hut, grid(hut, "minecraft:stone"), false, () -> pass);
        open.edited(hut);
        assertThat(open.line()).contains("edited since it passed");
        assertThat(open.review(hut, grid(hut, "minecraft:stone"), false, () -> pass).text())
                .startsWith("UNCHANGED:").contains("It passed and still passes");
        assertThat(open.line()).isEmpty();
    }

    @Test
    void aSecondReviewWithTheSameFindingsSaysSoBeforeItStalls() {
        OpenReviews open = new OpenReviews();
        Region hut = Region.of("msc:a", 0, 60, 0, 3, 63, 3);
        assertThat(open.review(hut, grid(hut, "minecraft:stone"), false, () -> FAILED).text()).isEqualTo(FAILED.render());
        OpenReviews.Checked second = open.review(hut, grid(hut, "minecraft:dirt"), false, () -> FAILED);
        assertThat(second.text()).startsWith("SAME FINDINGS: the edits since your last review of this region left "
                + "the same findings (bare base, floating)").endsWith(FAILED.render());
        assertThat(second.stall()).isEmpty();
        assertThat(open.review(hut, grid(hut, "minecraft:sand"), false, () -> FAILED).stall()).startsWith("STALLED: ");
    }

    /** ADR 0119: an edit whose box reaches over a passed build reopens it only when its blocks changed. */
    @Test
    void anEditBoxOverAnUnchangedPassKeepsIt() {
        OpenReviews open = new OpenReviews();
        Region house = Region.of("msc:a", 0, 60, 0, 3, 63, 3);
        Region shed = Region.of("msc:a", 10, 60, 0, 13, 63, 3);
        Review pass = PASSED;
        BlockGrid stone = grid(house, "minecraft:stone");
        open.review(house, stone, true, () -> pass);
        open.review(shed, grid(shed, "minecraft:stone"), false, () -> pass);
        Region landscaping = Region.of("msc:a", -5, 59, -5, 20, 60, 20);
        assertThat(open.touched(landscaping)).extracting(OpenReviews.Passed::region).containsExactly(house, shed);
        OpenReviews.Passed p = open.touched(landscaping).getFirst();
        assertThat(OpenReviews.print(stone, p.devFloor())).isEqualTo(p.print());
        open.edited(landscaping, 200, java.util.Set.of(house));
        assertThat(open.line()).contains("msc:a 10,60,0 13,63,3: edited since it passed").doesNotContain("0,60,0 3,63,3");
    }

    /** ADR 0119: fewer floating blocks is progress, not a stall, though the number is not a percentage. */
    @Test
    void fewerFloatingBlocksIsNotAStall() {
        OpenReviews open = new OpenReviews();
        Region fields = Region.of("msc:a", 0, 60, 0, 30, 70, 30);
        for (int n : new int[] {80, 80, 20, 3}) {
            Review review = Review.of("review: 1364 blocks", List.of("floating: " + n + " blocks in 3 clumps touch "
                    + "nothing (at 1,2,3)"), true);
            String stall = open.recordAndCheck(fields, review);
            assertThat(stall).as("%d floating", n).isEmpty();
        }
    }

    /** ADR 0122: blocks changed but the review says exactly what it said: the short answer, not the whole review. */
    @Test
    void theSameResultAfterUnrelatedChangesIsShort() {
        OpenReviews open = new OpenReviews();
        Region hut = Region.of("msc:a", 0, 60, 0, 3, 63, 3);
        Review passing = PASSED;
        assertThat(open.review(hut, grid(hut, "minecraft:stone"), false, () -> passing).text()).isEqualTo(passing.render());
        assertThat(open.review(hut, grid(hut, "minecraft:dirt"), false, () -> passing).text())
                .startsWith("SAME RESULT: blocks here changed").contains("It passed and still passes");
    }

    /** ADR 0124: the failing list ends with the one call that re-checks them all. */
    @Test
    void theListOffersOneCallForEveryReCheck() {
        OpenReviews open = new OpenReviews();
        open.record(Region.of("msc:a", 0, 60, 0, 10, 70, 10), FAILED);
        open.record(Region.of("msc:a", 20, 60, 0, 30, 70, 10), FAILED);
        assertThat(open.line()).endsWith("\nre-check them in one call: world_summary world=msc:a "
                + "region=\"0,60,0 10,70,10; 20,60,0 30,70,10\" review=true");
    }

    /** Lanternfall: the same never-reviewed build printed in full each run as its block count grew (75054, 77488). */
    @Test
    void aGrowingBlockCountDoesNotMakeTheListChanged() {
        WorldService world = new WorldService(null);
        world.reviews().edited(Region.of("msc:a", 0, 60, 0, 10, 62, 30), 1000);
        assertThat(world.openWorkForCycle()).contains("(1000 blocks placed)");
        world.reviews().edited(Region.of("msc:a", 0, 60, 0, 10, 62, 30), 500);
        assertThat(world.openWorkForCycle()).isEqualTo("1 build never reviewed (msc_status lists them): the work is "
                + "not done (unchanged since your last dev_cycle)");
    }

    @Test
    void anUnchangedListIsOneLineInDevCycleAndFullAgainOnChangeOrEveryFifthRun() {
        WorldService world = new WorldService(null);
        assertThat(world.openWorkForCycle()).isEmpty();
        world.reviews().record(Region.of("msc:a", 0, 60, 0, 10, 70, 10), FAILED);
        String full = world.openWorkForCycle();
        assertThat(full).startsWith("reviews still failing (1;");
        assertThat(world.openWorkForCycle()).isEqualTo("1 review still failing (msc_status lists them): the work is "
                + "not done (unchanged since your last dev_cycle)");
        world.reviews().record(Region.of("msc:b", 0, 60, 0, 10, 70, 10), FAILED);
        assertThat(world.openWorkForCycle()).startsWith("reviews still failing (2;");
        for (int i = 1; i < WorldService.REPEAT_EVERY; i++) {
            assertThat(world.openWorkForCycle()).contains("unchanged since your last dev_cycle");
        }
        assertThat(world.openWorkForCycle()).startsWith("reviews still failing (2;");
        assertThat(world.openWork()).startsWith("reviews still failing (2;");
    }
}
