package io.github.imnotstable.msc.stdlib.fabric;

import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SoundsPacketTest {
    @BeforeAll
    static void boot() {
        Bootstrap.bootStrap();
    }

    @Test
    void packSoundKeepsItsNamespace() {
        var packet = Sounds.packet("mygame:ui.click", 0, 64, 0, 1f, 1f, 1L);
        assertThat(packet.getSound().value().location().toString()).isEqualTo("mygame:ui.click");
    }

    @Test
    void bareKeyIsVanilla() {
        var packet = Sounds.packet("block.amethyst_block.chime", 0, 64, 0, 1f, 1f, 1L);
        assertThat(packet.getSound().value().location().toString()).isEqualTo("minecraft:block.amethyst_block.chime");
    }
}
