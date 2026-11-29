package io.github.imnotstable.msc.core.tools;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.core.server.Platform;
import io.github.imnotstable.msc.core.world.WorldService;
import io.github.imnotstable.msc.protocol.world.Region;
import java.util.List;
import org.junit.jupiter.api.Test;

/** ADR 0150: a stop on Minestom names the build edits it loses; other platforms and runs without edits say nothing. */
class LostBuildsTest {
    private static final Region BOX = Region.of("minecraft:overworld", 4, -60, 4, 14, -57, 8);

    @Test
    void minestomRunWithEditsNamesThem() {
        assertThat(ServerRun.lostBuilds(Platform.MINESTOM, new WorldService.Applied(List.of("e1", "e2"), 1234, BOX)))
                .isEqualTo("Minestom keeps no world: the 1,234 blocks build tools set this run (edits e1, e2, region "
                        + "minecraft:overworld 4,-60,4 14,-57,8) are gone after this stop; structure_save that region to a "
                        + ".schem and place it in main with Structures.place at its min corner 4,-60,4");
        assertThat(ServerRun.lostBuilds(Platform.MINESTOM,
                new WorldService.Applied(List.of("e1", "e3", "e4", "e7"), 9, BOX))).contains("(edits e1 to e7 (4 edits)");
    }

    @Test
    void otherPlatformsAndRunsWithoutEditsSayNothing() {
        assertThat(ServerRun.lostBuilds(Platform.PAPER, new WorldService.Applied(List.of("e1"), 5, BOX))).isNull();
        assertThat(ServerRun.lostBuilds(Platform.MINESTOM, null)).isNull();
    }
}
