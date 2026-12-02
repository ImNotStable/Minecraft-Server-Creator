package io.github.imnotstable.msc.stdlib.minestom;

import io.github.imnotstable.msc.stdlib.geom.Region;
import io.github.imnotstable.msc.stdlib.sched.Scheduler;
import net.minestom.server.coordinate.Point;
import net.minestom.server.entity.Player;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.event.entity.EntityDamageEvent;
import net.minestom.server.event.player.PlayerBlockBreakEvent;
import net.minestom.server.event.player.PlayerBlockPlaceEvent;
import net.minestom.server.event.player.PlayerDisconnectEvent;
import net.minestom.server.event.player.PlayerSpawnEvent;
import net.minestom.server.instance.Instance;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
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
 * Minestom has no built-in item frame, painting or armor stand interactions.
 */
public final class Regions {
    private static final Map<String, Area> AREAS = new ConcurrentHashMap<>();
    private static final Map<UUID, Presence> INSIDE = new ConcurrentHashMap<>();
    private static final AtomicLong DEFINITIONS = new AtomicLong();
    private static Scheduler.Task poll;

    private record Presence(Instance instance, Point point, Map<String, Area> areas, long definitions) {}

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
         * Runs when the player enters. Platform: fires within one tick of the block change, also on teleport.
         */
        public Area onEnter(Consumer<Player> action) {
            enter.add(action);
            return this;
        }

        /** Runs when the player leaves. Platform: fires within one tick of the block change, also on teleport. */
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
        // Recheck stationary players while keeping their previous area memberships.
        DEFINITIONS.incrementAndGet();
        return a;
    }

    /** Players inside get onLeave. */
    public static void remove(String name) {
        Area area = AREAS.remove(name);
        if (area == null) {
            return;
        }
        DEFINITIONS.incrementAndGet();
        List<UUID> leaving = new ArrayList<>();
        for (UUID id : INSIDE.keySet()) {
            INSIDE.computeIfPresent(id, (key, current) -> {
                if (!current.areas().containsKey(name)) {
                    return current;
                }
                Map<String, Area> remaining = new HashMap<>(current.areas());
                remaining.remove(name);
                leaving.add(key);
                return new Presence(current.instance(), current.point(), remaining, current.definitions());
            });
        }
        for (UUID id : leaving) {
            Player player = Stdlib.process().connection().getOnlinePlayerByUuid(id);
            if (player != null) {
                area.leave.forEach(action -> action.accept(player));
            }
        }
    }

    public static Area get(String name) {
        return AREAS.get(name);
    }

    public static List<Area> at(Instance instance, Point p) {
        return AREAS.values().stream().filter(a -> a.contains(instance, p)).toList();
    }

    private static void update(Player p) {
        UUID id = p.getUuid();
        while (true) {
            Presence previous = INSIDE.get(id);
            long definitions = DEFINITIONS.get();
            Instance instance = p.getInstance();
            Point to = p.getPosition();
            if (instance == null || (previous != null && previous.instance() == instance
                    && previous.definitions() == definitions && to.sameBlock(previous.point()))) {
                return;
            }
            Map<String, Area> now = new HashMap<>();
            AREAS.values().stream().filter(a -> a.contains(instance, to)).forEach(a -> now.put(a.name, a));
            Presence next = new Presence(instance, to, now, definitions);
            if (INSIDE.compute(id, (key, current) ->
                    current == previous && DEFINITIONS.get() == definitions ? next : current) != next) {
                continue;
            }
            // Only the thread that recorded the transition runs its callbacks.
            Map<String, Area> before = previous == null ? Map.of() : previous.areas();
            now.keySet().stream().filter(n -> !before.containsKey(n)).map(AREAS::get).filter(Objects::nonNull)
                    .forEach(a -> a.enter.forEach(c -> c.accept(p)));
            // A removed definition can still owe a callback for a transition we recorded.
            before.values().stream().filter(a -> !now.containsKey(a.name))
                    .forEach(a -> a.leave.forEach(c -> c.accept(p)));
            return;
        }
    }

    private static boolean denied(Instance in, Point p, java.util.function.Predicate<Area> rule) {
        return AREAS.values().stream().anyMatch(a -> rule.test(a) && a.contains(in, p));
    }

    static boolean bypasses(Player p, Area a) {
        return !a.bypass.isEmpty() && Cmd.permitted(p, a.bypass);
    }

    private static synchronized void listen() {
        if (poll != null) {
            return;
        }
        var events = Stdlib.events();
        events.addListener(PlayerSpawnEvent.class, e -> update(e.getPlayer()));
        events.addListener(PlayerDisconnectEvent.class, e -> INSIDE.remove(e.getPlayer().getUuid()));
        // Move events describe proposed positions. Poll the applied position after acceptance.
        poll = Stdlib.scheduler().repeat(1, 1, () -> {
            if (!AREAS.isEmpty()) {
                for (Player p : Stdlib.process().connection().getOnlinePlayers()) {
                    update(p);
                }
            }
        });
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
        if (poll != null) {
            poll.cancel();
            poll = null;
        }
        AREAS.clear();
        INSIDE.clear();
    }
}
