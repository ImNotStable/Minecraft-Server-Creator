package io.github.imnotstable.msc.core.world;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.protocol.world.BlockGrid;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Runs a review for the fixtures of {@code BuildReviewTest} and {@code LandReviewTest} and fails if a fix line has no
 * guide section (ADR 0135), or if the review's text differs from {@code review-golden.txt}: the text each fixture gave
 * when reviews were still built as one string (ADR 0145). A wording change on purpose updates its entry there.
 */
final class ReviewFixtures {
    /** Review text by the fixture's {@link OpenReviews#print} ({@code === <print>} lines start each entry). */
    static final Map<Long, String> GOLDEN = golden();

    private ReviewFixtures() {}

    static String review(BlockGrid grid) {
        return review(grid, false);
    }

    static String review(BlockGrid grid, boolean devFloor) {
        Review record = BuildReview.review(grid, devFloor);
        // A finding with no colon has its whole text as label, numbers included, so it could never stall (ADR 0145).
        assertThat(record.fixes()).allMatch(f -> f.text().contains(":"), "every finding has a colon after its label");
        String review = record.render();
        String golden = GOLDEN.get(OpenReviews.print(grid, devFloor));
        if (golden != null) {
            assertThat(review).as("review text differs from review-golden.txt").isEqualTo(golden);
        }
        int at = review.indexOf("\nguides: ");
        if (at >= 0) {
            assertThat(review.substring(at)).as("a fix line fell to the default section; map it in GUIDE_SECTIONS: " + review)
                    .doesNotContain("build/DONE MEANS");
        }
        return review;
    }

    private static Map<Long, String> golden() {
        try (InputStream in = ReviewFixtures.class.getResourceAsStream("review-golden.txt")) {
            String text = new String(in.readAllBytes(), StandardCharsets.UTF_8).replace("\r", "");
            Map<Long, String> out = new HashMap<>();
            for (String entry : text.split("(?m)^=== ")) {
                int nl = entry.indexOf('\n');
                if (nl > 0) {
                    out.put(Long.parseLong(entry.substring(0, nl)), entry.substring(nl + 1).stripTrailing());
                }
            }
            return out;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
