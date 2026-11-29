package io.github.imnotstable.msc.core.world;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.protocol.world.BlockGrid;

/** Runs a review for the fixtures of {@code BuildReviewTest} and {@code LandReviewTest} and fails if a fix line has no guide section (ADR 0135). */
final class ReviewFixtures {
    private ReviewFixtures() {}

    static String review(BlockGrid grid) {
        return checked(BuildReview.review(grid));
    }

    static String review(BlockGrid grid, boolean devFloor) {
        return checked(BuildReview.review(grid, devFloor));
    }

    private static String checked(String review) {
        int at = review.indexOf("\nguides: ");
        if (at >= 0) {
            assertThat(review.substring(at)).as("a fix line fell to the default section; map it in GUIDE_SECTIONS: " + review)
                    .doesNotContain("build/DONE MEANS");
        }
        return review;
    }
}
