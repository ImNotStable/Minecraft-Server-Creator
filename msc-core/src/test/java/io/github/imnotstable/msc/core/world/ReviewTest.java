package io.github.imnotstable.msc.core.world;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.protocol.world.BlockGrid;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReviewTest {
    /** ADR 0145: the record renders the text reviews gave as one string; every fixture is checked in ReviewFixtures. */
    @Test
    void renderGivesTodaysTextForTheFixtures() {
        assertThat(ReviewFixtures.GOLDEN).hasSizeGreaterThanOrEqualTo(20);
        BlockGrid box = BuildReviewTest.box("bricks");
        Review review = BuildReview.review(box);
        assertThat(review.render()).isEqualTo(ReviewFixtures.GOLDEN.get(OpenReviews.print(box, false)));
        assertThat(review.verdict()).isEqualTo("verdict: NOT DONE, 8 checks below the bar");
        assertThat(review.labels()).contains("flat walls", "bare base");
    }

    @Test
    void aFixKeepsItsLabelNumberAndPlaceWhateverItsTextHolds() {
        Review.Fix fix = Review.Fix.of("half doors: 2 (first at -3,64,12) lack their other half; see: below");
        assertThat(fix).isEqualTo(new Review.Fix("half doors", 2, "-3,64,12", fix.text()));
        assertThat(Review.Fix.of("flat roofs: pitch them").value()).isNull();
        assertThat(Review.Fix.of("stone is 72% of the build").label()).isEqualTo("stone is 72% of the build");
        Review review = Review.of("review: 1 block", List.of("floating: 5 blocks (at 1,2,3; 4,5,6)", "bare base: 40%"),
                true);
        assertThat(review.labels()).containsExactly("floating", "bare base");
        assertThat(review.score()).isEqualTo(45);
        assertThat(review.fixLine()).isEqualTo("fix first: 1) floating: 5 blocks (at 1,2,3; 4,5,6); 2) bare base: 40%; "
                + "then review this region again");
    }

    @Test
    void nothingToJudgeHasNoVerdictAndAPassHasThePassLine() {
        assertThat(Review.of("review: nothing built above the ground", List.of(), false).render())
                .isEqualTo("review: nothing built above the ground");
        assertThat(Review.of("review: nothing built above the ground\nland: flat 0%", List.of(), false).verdict())
                .isEqualTo(Review.PASS);
        assertThat(Review.of("review: 9 blocks", List.of(), true).passed()).isTrue();
    }
}
