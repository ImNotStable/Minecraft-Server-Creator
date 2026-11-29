package io.github.imnotstable.msc.core.world;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.protocol.world.Region;
import org.junit.jupiter.api.Test;

class CommandEditsTest {
    @Test
    void blockChangingCommandsAtAbsoluteCoordinatesHaveTheirBox() {
        assertThat(CommandEdits.of("""
                fill 10 64 10 0 60 0 minecraft:stone
                /setblock 5 70 -3 minecraft:torch
                clone 0 60 0 4 62 4 100 60 100
                time set day
                say fill""", "msc:dev")).extracting(CommandEdits.Edit::box).containsExactly(
                Region.of("msc:dev", 0, 60, 0, 10, 64, 10), Region.of("msc:dev", 5, 70, -3, 5, 70, -3),
                Region.of("msc:dev", 100, 60, 100, 104, 62, 104));
    }

    @Test
    void blockChangingCommandsMscCannotLocateHaveNoBox() {
        assertThat(CommandEdits.of("""
                fill ~ ~ ~ ~5 ~5 ~5 stone
                minecraft:place structure village_plains
                execute in msc:peaks run setblock 0 70 0 stone
                //set stone
                execute if block 0 0 0 air
                @lobby fill 0 0 0 1 1 1 stone""", "msc:dev")).extracting(CommandEdits.Edit::box)
                .containsExactly(null, null, null, null);
    }
}
