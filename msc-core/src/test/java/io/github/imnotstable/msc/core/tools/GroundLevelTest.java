package io.github.imnotstable.msc.core.tools;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class GroundLevelTest {
    @Test
    void groundIsTheMostCommonHeightNotWhatWasBuiltOnIt() {
        // A tower at 0,0 on superflat ground.
        assertThat(ServerRun.groundLevel(new int[] {120, 118, -61, -61, -61, 100})).isEqualTo(-61);
        assertThat(ServerRun.groundLevel(new int[] {70, 64, 64, 70})).isEqualTo(64);
        assertThat(ServerRun.groundLevel(new int[] {5})).isEqualTo(5);
    }

    @Test
    void flatArrayGivesOldGroundLine() {
        // Flat terrain (all or >=90% within 1 block of mode)
        int[] flat = new int[100];
        for (int i = 0; i < 90; i++) {
            flat[i] = -60;
        }
        for (int i = 90; i < 100; i++) {
            flat[i] = -59;
        }
        assertThat(ServerRun.formatGroundLine("world", flat, -60))
                .isEqualTo("world world: ground is y=-60 (most common top block around 0,0; build from y=-59)");
    }

    @Test
    void hillArrayGivesRangeAndOriginHeightAndHeightmapHint() {
        // Hill/shaped land: tops -58..-33 (most common -58), -41 at 0,0
        int[] shaped = new int[64 * 64];
        // 50% at -58 (flat rim), 50% shaped up to -33
        for (int i = 0; i < shaped.length / 2; i++) {
            shaped[i] = -58;
        }
        for (int i = shaped.length / 2; i < shaped.length; i++) {
            shaped[i] = -33;
        }
        assertThat(ServerRun.formatGroundLine("world", shaped, -41))
                .isEqualTo("world world: shaped land around 0,0: tops y -58..-33 (most common -58), y -41 at 0,0; read world_heightmap before placing builds");
    }

    @Test
    void shapedLandOmitsOriginHeightWhenOriginNotInMap() {
        // Hill/shaped land without origin height (e.g. yAtOrigin is null)
        int[] shaped = new int[] {-58, -33, -40, -50};
        assertThat(ServerRun.formatGroundLine("world", shaped, null))
                .isEqualTo("world world: shaped land around 0,0: tops y -58..-33 (most common -58); read world_heightmap before placing builds");
    }
}
