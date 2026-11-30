package io.github.imnotstable.msc.core.building;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.core.world.BuildReview;
import io.github.imnotstable.msc.protocol.world.BlockGrid;
import io.github.imnotstable.msc.protocol.world.Region;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** Proposal 125: the review's own "trim ... at=base" example on a plateau must not float. */
class PlateauBaseTrimTest {
    private static final String PLATEAU = """
            fill 0,0,0 39,2,39 stone_bricks
            fill 0,3,0 39,6,39 stone_bricks
            fill -1,0,-1 -1,0,-1 air
            fill 40,0,40 40,0,40 air
            """;

    private static String review(String steps) throws Exception {
        List<Step> parsed = new BuildScript("world", null).parse(steps);
        Region bounds = new Step.Group(parsed).bounds();
        Canvas canvas = Builder.drawJoined(bounds, parsed, r -> new BlockGrid(r, List.of("minecraft:air"),
                new int[Math.toIntExact(r.volume())]));
        return BuildReview.review(canvas.grid(bounds)).render();
    }

    @Test
    void followingTheBareBaseExampleOnAPlateauLeavesNothingFloating() throws Exception {
        String steps = PLATEAU;
        String first = review(steps);
        Matcher m = Pattern.compile("for example (trim [-0-9, ]+) <a stair or slab of your palette> at=base").matcher(first);
        if (m.find()) {
            steps += m.group(1) + " stone_brick_slab at=base\n";
        }
        assertThat(review(steps)).doesNotContain("floating");
    }

    @Test
    void aRimOverADropIsNotWhereTheBuildMeetsTheGround() throws Exception {
        assertThat(review(PLATEAU)).doesNotContain("bare base: ");
    }
}
