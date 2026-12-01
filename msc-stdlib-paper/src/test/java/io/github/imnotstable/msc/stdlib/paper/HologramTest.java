package io.github.imnotstable.msc.stdlib.paper;

import static org.assertj.core.api.Assertions.assertThat;

import org.bukkit.Location;
import org.bukkit.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;

class HologramTest {
    World world;

    @BeforeEach
    void start() {
        var server = MockBukkit.mock();
        Stdlib.init(MockBukkit.createMockPlugin());
        world = server.addSimpleWorld("lobby");
    }

    @AfterEach
    void stop() {
        MockBukkit.unmock();
    }

    private int tickets() {
        return world.getPluginChunkTickets().values().stream().mapToInt(java.util.Collection::size).sum();
    }

    @Test
    void theTicketStaysUntilTheLastHologramInTheChunkIsRemoved() {
        Hologram a = Hologram.spawn(new Location(world, 1, 65, 1), "a");
        Hologram b = Hologram.spawn(new Location(world, 2, 65, 2), "b");
        assertThat(tickets()).isEqualTo(1);
        a.remove();
        assertThat(tickets()).isEqualTo(1);
        a.remove(); // a second remove must not count twice
        assertThat(tickets()).isEqualTo(1);
        b.remove();
        assertThat(tickets()).isZero();
    }

    @Test
    void aTicketTheGameHeldFirstIsKept() {
        world.addPluginChunkTicket(0, 0, Stdlib.plugin());
        Hologram.spawn(new Location(world, 1, 65, 1), "a").remove();
        assertThat(tickets()).isEqualTo(1);
    }
}
