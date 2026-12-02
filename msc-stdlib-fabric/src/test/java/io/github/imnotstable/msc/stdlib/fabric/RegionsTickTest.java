package io.github.imnotstable.msc.stdlib.fabric;

import io.github.imnotstable.msc.stdlib.geom.Cuboid;
import io.github.imnotstable.msc.stdlib.geom.Vec3;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.dedicated.DedicatedPlayerList;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class RegionsTickTest {
    @Test
    void positionChangesBetweenTicksEnterAndLeaveOnce() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        Stdlib.init();

        // Set up the state the tick hook reads without starting a server.
        var server = allocate(DedicatedServer.class);
        var players = allocate(DedicatedPlayerList.class);
        var level = allocate(ServerLevel.class);
        var player = allocate(ServerPlayer.class);
        player.setUUID(UUID.randomUUID());
        setField(Level.class, level, "dimension", Level.OVERWORLD);
        setField(Entity.class, player, "level", level);
        setField(PlayerList.class, players, "players", List.of(player));
        server.setPlayerList(players);

        String name = "tick-arena";
        List<String> seen = new ArrayList<>();
        Regions.define(name, Level.OVERWORLD, Cuboid.of(Vec3.ZERO, new Vec3(10, 100, 10)))
                .onEnter(p -> seen.add("enter")).onLeave(p -> seen.add("leave"));
        try {
            tick(server, player, new Vec3(15, 42, 5));
            assertThat(seen).isEmpty();
            tick(server, player, new Vec3(5, 42, 5));
            assertThat(seen).containsExactly("enter");
            tick(server, player, new Vec3(6, 42, 5));
            assertThat(seen).containsExactly("enter");
            tick(server, player, new Vec3(15, 42, 5));
            assertThat(seen).containsExactly("enter", "leave");
        } finally {
            Regions.left(player.getUUID());
            Regions.remove(name);
        }
    }

    @Test
    void removingAreaFiresOnLeaveOnceForPlayersInside() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        Stdlib.init();

        var server = allocate(DedicatedServer.class);
        var players = allocate(DedicatedPlayerList.class);
        var level = allocate(ServerLevel.class);
        var inside = allocate(ServerPlayer.class);
        var outside = allocate(ServerPlayer.class);
        inside.setUUID(UUID.randomUUID());
        outside.setUUID(UUID.randomUUID());
        setField(Level.class, level, "dimension", Level.OVERWORLD);
        setField(Entity.class, inside, "level", level);
        setField(Entity.class, outside, "level", level);
        setField(PlayerList.class, players, "playersByUUID",
                Map.of(inside.getUUID(), inside, outside.getUUID(), outside));
        setField(PlayerList.class, players, "players", List.of(inside, outside));
        server.setPlayerList(players);

        String name = "remove-arena";
        List<ServerPlayer> left = new ArrayList<>();
        Regions.define(name, Level.OVERWORLD, Cuboid.of(Vec3.ZERO, new Vec3(10, 100, 10))).onLeave(left::add);
        try {
            setPosition(outside, new Vec3(15, 42, 5));
            tick(server, inside, new Vec3(5, 42, 5));

            Regions.remove(name);
            assertThat(left).singleElement().isSameAs(inside);
            Regions.remove(name);
            tick(server, inside, new Vec3(15, 42, 5));

            assertThat(left).singleElement().isSameAs(inside);
        } finally {
            Regions.left(inside.getUUID());
            Regions.left(outside.getUUID());
            Regions.remove(name);
        }
    }

    private static void tick(DedicatedServer server, ServerPlayer player, Vec3 position) throws ReflectiveOperationException {
        setPosition(player, position);
        ServerTickEvents.END_SERVER_TICK.invoker().onEndTick(server);
    }

    private static void setPosition(ServerPlayer player, Vec3 position) throws ReflectiveOperationException {
        var at = Locations.minecraft(position);
        setField(Entity.class, player, "position", at);
        setField(Entity.class, player, "blockPosition", BlockPos.containing(at));
    }

    private static <T> T allocate(Class<T> type) throws ReflectiveOperationException {
        var unsafe = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
        unsafe.setAccessible(true);
        Object allocator = unsafe.get(null);
        return type.cast(allocator.getClass().getMethod("allocateInstance", Class.class).invoke(allocator, type));
    }

    private static void setField(Class<?> owner, Object target, String name, Object value)
            throws ReflectiveOperationException {
        var field = owner.getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }
}
