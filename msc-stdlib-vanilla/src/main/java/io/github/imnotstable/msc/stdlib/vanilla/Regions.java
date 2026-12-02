package io.github.imnotstable.msc.stdlib.vanilla;

import io.github.imnotstable.msc.stdlib.geom.Region;
import io.github.imnotstable.msc.stdlib.geom.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Named areas of a dimension with rules and enter/leave actions: spawn protection, arenas, safe zones. Positions are
 * checked every tick; {@code Stdlib.init()} routes block breaks, placements, attacks and damage here. Players with the
 * {@link Area#bypass} permission ignore the build rule. {@code noBuild} stops breaking and placing blocks, using buckets,
 * and attacking or interacting with item frames, paintings and armor stands. Fire spread, pistons, explosions and
 * dispensers are not stopped: turn them off with game rules or your own listener. {@code noPvp} also stops a
 * player's projectiles, through the damage hooks ({@link #canBeDamaged}).
 *
 * <pre>{@code
 * Regions.define("spawn", Level.OVERWORLD, Cuboid.of(new Vec3(-30, -64, -30), new Vec3(30, 320, 30)))
 *         .noBuild().noPvp().onEnter(p -> Feedback.actionBarPlain(p, "Spawn"));
 * }</pre>
 */
public final class Regions {
    private static final Map<String, Area> AREAS = new ConcurrentHashMap<>();
    private static final Map<UUID, Set<String>> INSIDE = new ConcurrentHashMap<>();
    private static final Map<UUID, Position> LAST_POSITIONS = new ConcurrentHashMap<>();
    private static volatile MinecraftServer server;

    private record Position(ResourceKey<Level> dimension, BlockPos block) {}

    private Regions() {}

    public static final class Area {
        private final String name;
        private final ResourceKey<Level> dimension;
        private final Region region;
        private final List<Consumer<ServerPlayer>> enter = new CopyOnWriteArrayList<>();
        private final List<Consumer<ServerPlayer>> leave = new CopyOnWriteArrayList<>();
        private boolean noBuild;
        private boolean noPvp;
        boolean noDamage;
        String bypass = "";

        private Area(String name, ResourceKey<Level> dimension, Region region) {
            this.name = name;
            this.dimension = dimension;
            this.region = region;
        }

        /** Stops block break and place in the area. Platform: also buckets, item frames, paintings and armour stands; fire, pistons, explosions and dispensers are not stopped. */
        public Area noBuild() {
            this.noBuild = true;
            return this;
        }

        public Area noPvp() {
            this.noPvp = true;
            return this;
        }

        /** No damage of any kind to players inside (fall, fire, mobs, players), as on Paper and Minestom. */
        public Area noDamage() {
            this.noDamage = true;
            return this;
        }

        /** Players with this permission may build anyway. */
        public Area bypass(String permission) {
            this.bypass = permission;
            return this;
        }

        /**
         * Runs when the player enters. Platform: fires within one tick of the block change, also on teleport.
         */
        public Area onEnter(Consumer<ServerPlayer> action) {
            enter.add(action);
            return this;
        }

        /** Runs when the player leaves. Platform: fires within one tick of the block change, also on teleport. */
        public Area onLeave(Consumer<ServerPlayer> action) {
            leave.add(action);
            return this;
        }

        public boolean contains(ResourceKey<Level> dim, Vec3 p) {
            return dim.equals(dimension) && region.contains(p);
        }

        public String name() {
            return name;
        }

        public Region region() {
            return region;
        }

        /** Players inside now; empty before the server has ticked once. */
        public List<ServerPlayer> players() {
            MinecraftServer s = server;
            return s == null ? List.of() : s.getPlayerList().getPlayers().stream()
                    .filter(p -> contains(p.level().dimension(), Locations.vec(p.position()))).toList();
        }
    }

    public static Area define(String name, ResourceKey<Level> dimension, Region region) {
        Area a = new Area(name, dimension, region);
        AREAS.put(name, a);
        LAST_POSITIONS.clear();
        return a;
    }

    /** Players inside get onLeave. */
    public static void remove(String name) {
        Area area = AREAS.remove(name);
        LAST_POSITIONS.clear();
        if (area == null) {
            return;
        }
        List<UUID> leaving = new ArrayList<>();
        INSIDE.forEach((id, areas) -> {
            if (areas.remove(name)) {
                leaving.add(id);
            }
        });
        MinecraftServer currentServer = server;
        if (currentServer == null) {
            return;
        }
        for (UUID id : leaving) {
            ServerPlayer player = currentServer.getPlayerList().getPlayer(id);
            if (player != null) {
                area.leave.forEach(action -> action.accept(player));
            }
        }
    }

    public static Area get(String name) {
        return AREAS.get(name);
    }

    /** Every area {@code p} is in. */
    public static List<Area> at(ResourceKey<Level> dim, Vec3 p) {
        return AREAS.values().stream().filter(a -> a.contains(dim, p)).toList();
    }

    static boolean denied(ResourceKey<Level> dim, Vec3 p, Predicate<Area> rule) {
        return AREAS.values().stream().anyMatch(a -> rule.test(a) && a.contains(dim, p));
    }

    /** False where a {@link Area#noBuild} area covers {@code pos}. */
    public static boolean canBuild(ResourceKey<Level> dim, BlockPos pos) {
        return !denied(dim, Locations.vec(pos), a -> a.noBuild);
    }

    /** Like {@link #canBuild(ResourceKey, BlockPos)} for a player, who may hold an area's {@link Area#bypass} permission. */
    public static boolean canBuild(Player player, BlockPos pos) {
        return canBuild(player, player.level().dimension(), Locations.vec(pos));
    }

    /** Whether the loader should allow a player to attack or interact with this entity. */
    public static boolean canModifyDecoration(Player player, Entity target) {
        return canModifyDecoration(player, target.level().dimension(), target.getType(), Locations.vec(target.position()));
    }

    static boolean canModifyDecoration(Player player, ResourceKey<Level> dim, EntityType<?> type, Vec3 position) {
        return (type != EntityTypes.ITEM_FRAME && type != EntityTypes.GLOW_ITEM_FRAME
                && type != EntityTypes.PAINTING && type != EntityTypes.ARMOR_STAND)
                || canBuild(player, dim, position);
    }

    private static boolean canBuild(Player player, ResourceKey<Level> dim, Vec3 position) {
        return !denied(dim, position,
                a -> a.noBuild && !(player instanceof ServerPlayer sp && !a.bypass.isEmpty() && Cmd.permitted(sp, a.bypass)));
    }

    /**
     * False when {@code stack} is a bucket and the block {@code player} aims at (fluids included) or the one next to
     * it on the aimed face is in a {@link Area#noBuild} area the player may not bypass. Hooks cancel the use on it.
     */
    public static boolean canUseBucket(Player player, ItemStack stack) {
        if (!(stack.getItem() instanceof BucketItem)) {
            return true;
        }
        HitResult hit = player.pick(player.blockInteractionRange(), 1.0f, true);
        return !(hit instanceof BlockHitResult b) || b.getType() == HitResult.Type.MISS
                || bucketAllowed(b.getBlockPos(), b.getDirection(), pos -> canBuild(player, pos));
    }

    /** A bucket empties into the clicked block's neighbour and fills from the clicked block: both must be buildable. */
    static boolean bucketAllowed(BlockPos clicked, Direction face, Predicate<BlockPos> canBuild) {
        return canBuild.test(clicked) && canBuild.test(clicked.relative(face));
    }

    /** False where a {@link Area#noPvp} area covers {@code victim}. */
    public static boolean canAttack(ServerPlayer victim) {
        return !denied(victim.level().dimension(), Locations.vec(victim.position()), a -> a.noPvp);
    }

    /**
     * False where {@code victim} may not take this damage: a {@link Area#noDamage} area (void and {@code /kill}, which
     * bypass invulnerability, still go through) or a {@link Area#noPvp} area when a player caused it, by hand or by
     * projectile. {@code Stdlib.init()} cancels the damage events on it.
     */
    public static boolean canBeDamaged(ServerPlayer victim, DamageSource source) {
        return damageAllowed(victim.level().dimension(), Locations.vec(victim.position()),
                source.is(DamageTypeTags.BYPASSES_INVULNERABILITY), source.getEntity() instanceof ServerPlayer);
    }

    static boolean damageAllowed(ResourceKey<Level> dim, Vec3 p, boolean bypassesInvulnerability, boolean byPlayer) {
        return !denied(dim, p, a -> (a.noDamage && !bypassesInvulnerability) || (a.noPvp && byPlayer));
    }

    static void checkPosition(ServerPlayer player, ResourceKey<Level> dim, BlockPos block,
                              net.minecraft.world.phys.Vec3 position) {
        UUID id = player.getUUID();
        Position previous = LAST_POSITIONS.get(id);
        if (previous != null && previous.dimension().equals(dim) && previous.block().equals(block)) {
            return;
        }
        LAST_POSITIONS.put(id, new Position(dim, block));
        Vec3 at = Locations.vec(position);
        Set<String> now = new HashSet<>();
        AREAS.values().stream().filter(a -> a.contains(dim, at)).forEach(a -> now.add(a.name));
        Set<String> before = INSIDE.getOrDefault(id, Set.of());
        INSIDE.put(id, new HashSet<>(now));
        now.stream().filter(n -> !before.contains(n)).map(AREAS::get).filter(java.util.Objects::nonNull)
                .forEach(a -> a.enter.forEach(c -> c.accept(player)));
        before.stream().filter(n -> !now.contains(n)).map(AREAS::get).filter(java.util.Objects::nonNull)
                .forEach(a -> a.leave.forEach(c -> c.accept(player)));
    }

    /** Called every server tick by {@code Stdlib}. */
    static void tick(MinecraftServer server) {
        Regions.server = server;
        if (AREAS.isEmpty()) {
            return;
        }
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            checkPosition(p, p.level().dimension(), p.blockPosition(), p.position());
        }
    }

    static void left(UUID player) {
        INSIDE.remove(player);
        LAST_POSITIONS.remove(player);
    }
}
