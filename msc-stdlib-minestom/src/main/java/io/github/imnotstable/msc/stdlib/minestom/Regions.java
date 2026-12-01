package io.github.imnotstable.msc.stdlib.minestom;

import io.github.imnotstable.msc.stdlib.geom.Region;
import net.minestom.server.coordinate.Point;
import net.minestom.server.entity.Player;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.event.entity.EntityDamageEvent;
import net.minestom.server.event.player.PlayerBlockBreakEvent;
import net.minestom.server.event.player.PlayerBlockPlaceEvent;
import net.minestom.server.event.player.PlayerDisconnectEvent;
import net.minestom.server.event.player.PlayerMoveEvent;
import net.minestom.server.instance.Instance;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Named areas of an instance with rules and enter/leave actions: spawn protection, arenas, safe zones.
 *
 * <pre>{@code
 * Regions.define("spawn", world, Cuboid.of(new Vec3(-30, 0, -30), new Vec3(30, 320, 30)))
 *         .noBuild().noPvp().onEnter(p -> Feedback.actionBar(p, "<green>Spawn"));
 * }</pre>
 *
 * Players with the {@link Area#bypass} permission ({@link Cmd#permissions}) ignore the build rule. {@code noPvp} cancels
 * {@link EntityDamageEvent}s a player or a player's projectile causes; a game that deals damage itself without that
 * event asks {@link #pvpAllowed}. Minestom has no bucket logic of its own, so {@code noBuild} covers what the server
 * does: break and place. Fire spread, pistons and explosions are not stopped: turn them off or add your own listener.
 */
public final class Regions {
    private static final Map<String, Area> AREAS = new ConcurrentHashMap<>();
    private static final Map<UUID, Set<String>> INSIDE = new ConcurrentHashMap<>();
    private static boolean listening;

    private Regions() {}

    public static final class Area {
        private final String name;
        private final Instance instance;
        private final Region region;
        private final List<Consumer<Player>> enter = new CopyOnWriteArrayList<>();
        private final List<Consumer<Player>> leave = new CopyOnWriteArrayList<>();
        private boolean noBuild;
        private boolean noPvp;
        private boolean noDamage;
        private String bypass = "";

        private Area(String name, Instance instance, Region region) {
            this.name = name;
            this.instance = instance;
            this.region = region;
        }

        /** Stops block break and place in the area. Platform: nothing else is stopped (fire spread, pistons, explosions), and no buckets exist to stop. */
        public Area noBuild() {
            this.noBuild = true;
            return this;
        }

        public Area noPvp() {
            this.noPvp = true;
            return this;
        }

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
         * Runs when the player enters; leaving is {@link #onLeave}. Platform: both fire when the player's block changes, not on a
         * teleport (the next move notices), and cancelled moves still count.
         */
        public Area onEnter(Consumer<Player> action) {
            enter.add(action);
            return this;
        }

        /** Runs when the player leaves; see {@link #onEnter} for when it fires on this platform. */
        public Area onLeave(Consumer<Player> action) {
            leave.add(action);
            return this;
        }

        public boolean contains(Instance in, Point p) {
            return in == instance && region.contains(Locations.vec(p));
        }

        public String name() {
            return name;
        }

        public Region region() {
            return region;
        }

        /** Players inside now. */
        public List<Player> players() {
            return instance.getPlayers().stream().filter(p -> contains(instance, p.getPosition())).toList();
        }
    }

    public static Area define(String name, Instance instance, Region region) {
        listen();
        Area a = new Area(name, instance, region);
        AREAS.put(name, a);
        return a;
    }

    public static void remove(String name) {
        AREAS.remove(name);
    }

    public static Area get(String name) {
        return AREAS.get(name);
    }

    public static List<Area> at(Instance instance, Point p) {
        return AREAS.values().stream().filter(a -> a.contains(instance, p)).toList();
    }

    static void update(Player p, Instance instance, Point to) {
        Set<String> now = new HashSet<>();
        AREAS.values().stream().filter(a -> a.contains(instance, to)).forEach(a -> now.add(a.name));
        Set<String> before = INSIDE.getOrDefault(p.getUuid(), Set.of());
        now.stream().filter(n -> !before.contains(n)).forEach(n -> AREAS.get(n).enter.forEach(c -> c.accept(p)));
        before.stream().filter(n -> !now.contains(n)).map(AREAS::get).filter(java.util.Objects::nonNull)
                .forEach(a -> a.leave.forEach(c -> c.accept(p)));
        INSIDE.put(p.getUuid(), now);
    }

    private static boolean denied(Instance in, Point p, java.util.function.Predicate<Area> rule) {
        return AREAS.values().stream().anyMatch(a -> rule.test(a) && a.contains(in, p));
    }

    static boolean bypasses(Player p, Area a) {
        return !a.bypass.isEmpty() && Cmd.permitted(p, a.bypass);
    }

    private static synchronized void listen() {
        if (listening) {
            return;
        }
        listening = true;
        var events = Stdlib.events();
        events.addListener(PlayerMoveEvent.class, e -> {
            if (!e.getNewPosition().sameBlock(e.getPlayer().getPosition())) {
                update(e.getPlayer(), e.getInstance(), e.getNewPosition());
            }
        });
        events.addListener(PlayerDisconnectEvent.class, e -> INSIDE.remove(e.getPlayer().getUuid()));
        events.addListener(PlayerBlockBreakEvent.class, e -> {
            if (denied(e.getInstance(), e.getBlockPosition().add(0.5, 0.5, 0.5), a -> a.noBuild && !bypasses(e.getPlayer(), a))) {
                e.setCancelled(true);
            }
        });
        events.addListener(PlayerBlockPlaceEvent.class, e -> {
            if (denied(e.getInstance(), e.getBlockPosition().add(0.5, 0.5, 0.5), a -> a.noBuild && !bypasses(e.getPlayer(), a))) {
                e.setCancelled(true);
            }
        });
        events.addListener(EntityDamageEvent.class, e -> {
            if (e.getEntity() instanceof Player p && p.getInstance() != null && !allowed(p, e.getDamage())) {
                e.setCancelled(true);
            }
        });
    }

    /** Void and {@code /kill} go through {@code noDamage}; a player's hit or projectile is stopped by {@code noPvp}. */
    static boolean allowed(Player victim, net.minestom.server.entity.damage.Damage damage) {
        boolean bypass = DamageType.OUT_OF_WORLD.equals(damage.getType()) || DamageType.GENERIC_KILL.equals(damage.getType());
        boolean byPlayer = damage.getAttacker() instanceof Player;
        return victim.getInstance() == null
                || !denied(victim.getInstance(), victim.getPosition(), a -> (a.noDamage && !bypass) || (a.noPvp && byPlayer));
    }

    /** For a game that deals damage without {@link EntityDamageEvent}: false where {@link Area#noPvp} covers {@code victim}. */
    public static boolean pvpAllowed(Player victim) {
        return victim.getInstance() == null || !denied(victim.getInstance(), victim.getPosition(), a -> a.noPvp);
    }

    static synchronized void reset() {
        listening = false;
        AREAS.clear();
        INSIDE.clear();
    }
}
