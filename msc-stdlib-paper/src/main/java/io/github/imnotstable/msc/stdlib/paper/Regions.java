package io.github.imnotstable.msc.stdlib.paper;

import io.github.imnotstable.msc.stdlib.ui.Feedback;
import io.github.imnotstable.msc.stdlib.geom.Region;
import io.papermc.paper.event.player.PlayerFlowerPotManipulateEvent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.block.data.Directional;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Painting;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockBurnEvent;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.block.BlockPistonEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.BlockSpreadEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.hanging.HangingBreakEvent;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Named areas with rules and enter/leave actions: spawn protection, arenas, shops, safe zones, music zones. Areas are
 * {@link Region}s from msc-stdlib ({@code Cuboid}, {@code Region.sphere}, {@code Region.cylinder}) in one world.
 *
 * <pre>{@code
 * Regions.define("spawn", "world", Cuboid.of(new Vec3(-30, 0, -30), new Vec3(30, 320, 30)))
 *         .noBuild().noPvp().noDamage()
 *         .onEnter(p -> Feedback.actionBar(p, "<green>Entering spawn"))
 *         .onLeave(p -> Feedback.actionBar(p, "<gray>Leaving spawn"));
 * Regions.at(player.getLocation())   // regions a location is in
 * }</pre>
 * Players with {@code <regions bypass permission>} ({@link Area#bypass}) ignore the build rule. {@code noBuild} stops
 * breaking and placing blocks, using buckets, and damaging or editing item frames, paintings and armor stands.
 * It also protects farmland, signs and flower pots, and blocks fire, pistons, explosions, dispensers and liquid inflow.
 */
public final class Regions {
    private static final Map<String, Area> AREAS = new ConcurrentHashMap<>();
    private static final Map<UUID, Set<String>> INSIDE = new ConcurrentHashMap<>();
    private static boolean listening;

    private Regions() {}

    /** One named area and its rules. */
    public static final class Area {
        private final String name;
        private final String world;
        private final Region region;
        private final List<Consumer<Player>> enter = new CopyOnWriteArrayList<>();
        private final List<Consumer<Player>> leave = new CopyOnWriteArrayList<>();
        private boolean noBuild;
        private boolean noPvp;
        private boolean noDamage;
        private String bypass = "";

        private Area(String name, String world, Region region) {
            this.name = name;
            this.world = world;
            this.region = region;
        }

        /**
         * Stops block break and place in the area.
         * Platform: also buckets, fire, pistons, explosions, dispensers, item frames, paintings, armour stands,
         * water and lava inflow, farmland, signs, flower pots.
         */
        public Area noBuild() {
            this.noBuild = true;
            return this;
        }

        public Area noPvp() {
            this.noPvp = true;
            return this;
        }

        /** Players inside take no damage, except void and {@code /kill}. */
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
         * Runs when the player enters. Platform: fires within one tick of the block change, also on teleport,
         * and ignores moves another plugin cancelled.
         */
        public Area onEnter(Consumer<Player> action) {
            enter.add(action);
            return this;
        }

        /**
         * Runs when the player leaves. Platform: fires within one tick of the block change, also on teleport,
         * and ignores moves another plugin cancelled.
         */
        public Area onLeave(Consumer<Player> action) {
            leave.add(action);
            return this;
        }

        public boolean contains(Location l) {
            return l.getWorld() != null && l.getWorld().getName().equals(world)
                    && region.contains(Locations.vec(l));
        }

        public String name() {
            return name;
        }

        public Region region() {
            return region;
        }

        /** Players inside now. */
        public List<Player> players() {
            return Stdlib.plugin().getServer().getOnlinePlayers().stream().filter(p -> contains(p.getLocation()))
                    .map(p -> (Player) p).toList();
        }
    }

    public static Area define(String name, String world, Region region) {
        listen();
        Area a = new Area(name, world, region);
        AREAS.put(name, a);
        return a;
    }

    /** Players inside get onLeave. */
    public static void remove(String name) {
        Area area = AREAS.remove(name);
        if (area == null) {
            return;
        }
        List<UUID> leaving = new ArrayList<>();
        INSIDE.forEach((id, areas) -> {
            if (areas.remove(name)) {
                leaving.add(id);
            }
        });
        for (UUID id : leaving) {
            Player player = Bukkit.getPlayer(id);
            if (player != null) {
                area.leave.forEach(action -> action.accept(player));
            }
        }
    }

    public static Area get(String name) {
        return AREAS.get(name);
    }

    /** Every area {@code location} is in. */
    public static List<Area> at(Location location) {
        return AREAS.values().stream().filter(a -> a.contains(location)).toList();
    }

    private static boolean denied(Location l, java.util.function.Predicate<Area> rule) {
        return AREAS.values().stream().anyMatch(a -> rule.test(a) && a.contains(l));
    }

    /** Runs enter and leave actions for a player now at {@code to}. */
    static void update(Player p, Location to) {
        Set<String> now = new HashSet<>();
        for (Area a : AREAS.values()) {
            if (a.contains(to)) {
                now.add(a.name);
            }
        }
        Set<String> before = INSIDE.put(p.getUniqueId(), new HashSet<>(now));
        if (before == null) {
            before = Set.of();
        }
        for (String n : now) {
            Area a = AREAS.get(n);
            if (a != null && !before.contains(n)) {
                a.enter.forEach(c -> c.accept(p));
            }
        }
        for (String n : before) {
            Area a = AREAS.get(n);
            if (a != null && !now.contains(n)) {
                a.leave.forEach(c -> c.accept(p));
            }
        }
    }

    private static synchronized void listen() {
        if (listening) {
            return;
        }
        listening = true;
        var plugin = Stdlib.plugin();
        plugin.getServer().getPluginManager().registerEvents(new Listener() {
            @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
            public void move(PlayerMoveEvent e) {
                if (e.hasChangedBlock()) {
                    update(e.getPlayer(), e.getTo());
                }
            }

            @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
            public void teleport(PlayerTeleportEvent e) {
                update(e.getPlayer(), e.getTo());
            }

            @EventHandler
            public void quit(PlayerQuitEvent e) {
                INSIDE.remove(e.getPlayer().getUniqueId());
            }

            @EventHandler(ignoreCancelled = true)
            public void breakBlock(BlockBreakEvent e) {
                if (noBuildForPlayer(e.getBlock(), e.getPlayer())) {
                    e.setCancelled(true);
                }
            }

            @EventHandler(ignoreCancelled = true)
            public void place(BlockPlaceEvent e) {
                if (noBuildForPlayer(e.getBlock(), e.getPlayer())) {
                    e.setCancelled(true);
                }
            }

            @EventHandler(ignoreCancelled = true)
            public void bucketEmpty(PlayerBucketEmptyEvent e) {
                bucket(e);
            }

            @EventHandler(ignoreCancelled = true)
            public void bucketFill(PlayerBucketFillEvent e) {
                bucket(e);
            }

            private void bucket(PlayerBucketEvent e) {
                if (noBuildForPlayer(e.getBlock(), e.getPlayer())
                        || noBuildForPlayer(e.getBlockClicked(), e.getPlayer())) {
                    e.setCancelled(true);
                }
            }

            @EventHandler(ignoreCancelled = true)
            public void ignite(BlockIgniteEvent e) {
                Player player = e.getPlayer();
                if (denied(center(e.getBlock()), a -> a.noBuild && (player == null || !bypasses(player, a)))) {
                    e.setCancelled(true);
                }
            }

            @EventHandler(ignoreCancelled = true)
            public void burn(BlockBurnEvent e) {
                if (noBuild(e.getBlock())) {
                    e.setCancelled(true);
                }
            }

            @EventHandler(ignoreCancelled = true)
            public void spread(BlockSpreadEvent e) {
                if (Tag.FIRE.isTagged(e.getNewState().getType()) && noBuild(e.getBlock())) {
                    e.setCancelled(true);
                }
            }

            @EventHandler(ignoreCancelled = true)
            public void flow(BlockFromToEvent e) {
                Block source = e.getBlock();
                if (source.getType() != Material.DRAGON_EGG && noBuild(e.getToBlock()) && !noBuild(source)) {
                    e.setCancelled(true);
                }
            }

            @EventHandler(ignoreCancelled = true)
            public void extend(BlockPistonExtendEvent e) {
                if (noBuild(e.getBlock().getRelative(e.getDirection()))) {
                    e.setCancelled(true);
                } else {
                    piston(e, e.getBlocks());
                }
            }

            @EventHandler(ignoreCancelled = true)
            public void retract(BlockPistonRetractEvent e) {
                piston(e, e.getBlocks());
            }

            private void piston(BlockPistonEvent e, List<Block> moved) {
                if (moved.stream().anyMatch(block -> noBuild(block) || noBuild(block.getRelative(e.getDirection())))) {
                    e.setCancelled(true);
                }
            }

            @EventHandler(ignoreCancelled = true)
            public void blockExplode(BlockExplodeEvent e) {
                e.blockList().removeIf(this::noBuild);
            }

            @EventHandler(ignoreCancelled = true)
            public void entityExplode(EntityExplodeEvent e) {
                e.blockList().removeIf(this::noBuild);
            }

            @EventHandler(ignoreCancelled = true)
            public void dispense(BlockDispenseEvent e) {
                if (e.getBlock().getBlockData() instanceof Directional data
                        && noBuild(e.getBlock().getRelative(data.getFacing()))) {
                    e.setCancelled(true);
                }
            }

            @EventHandler(ignoreCancelled = true)
            public void interactWithBlock(PlayerInteractEvent e) {
                Block block = e.getClickedBlock();
                if (block == null) {
                    return;
                }
                if (e.getAction() == Action.PHYSICAL && block.getType() == Material.FARMLAND
                        && noBuildForPlayer(block, e.getPlayer())) {
                    e.setCancelled(true);
                }
                if (e.getAction() == Action.RIGHT_CLICK_BLOCK && e.getItem() instanceof ItemStack item
                        && changesSign(item.getType()) && block.getState() instanceof Sign
                        && noBuildForPlayer(block, e.getPlayer())) {
                    e.setCancelled(true);
                }
            }

            private boolean changesSign(Material material) {
                return material == Material.GLOW_INK_SAC || material == Material.INK_SAC
                        || material == Material.HONEYCOMB || material.name().endsWith("_DYE");
            }

            @EventHandler(ignoreCancelled = true)
            public void manipulateFlowerPot(PlayerFlowerPotManipulateEvent e) {
                if (noBuildForPlayer(e.getFlowerpot(), e.getPlayer())) {
                    e.setCancelled(true);
                }
            }

            @EventHandler(ignoreCancelled = true)
            public void changeFarmland(EntityChangeBlockEvent e) {
                Block block = e.getBlock();
                if (block.getType() == Material.FARMLAND
                        && (e.getEntity() instanceof Player player ? noBuildForPlayer(block, player) : noBuild(block))) {
                    e.setCancelled(true);
                }
            }

            @EventHandler(ignoreCancelled = true)
            public void editSign(SignChangeEvent e) {
                if (noBuildForPlayer(e.getBlock(), e.getPlayer())) {
                    e.setCancelled(true);
                }
            }

            private boolean noBuildForPlayer(Block block, Player player) {
                return denied(center(block), a -> a.noBuild && !bypasses(player, a));
            }

            private boolean noBuild(Block block) {
                return denied(center(block), a -> a.noBuild);
            }

            @EventHandler(ignoreCancelled = true)
            public void breakHanging(HangingBreakEvent e) {
                if (!(e.getEntity() instanceof ItemFrame || e.getEntity() instanceof Painting)) {
                    return;
                }
                Player player = e instanceof HangingBreakByEntityEvent byEntity ? attackingPlayer(byEntity.getRemover()) : null;
                if (decorationProtected(e.getEntity(), player)) {
                    e.setCancelled(true);
                }
            }

            @EventHandler(ignoreCancelled = true)
            public void interactWithFrame(PlayerInteractEntityEvent e) {
                if (e.getRightClicked() instanceof ItemFrame frame && decorationProtected(frame, e.getPlayer())) {
                    e.setCancelled(true);
                }
            }

            @EventHandler(ignoreCancelled = true)
            public void damageDecoration(EntityDamageByEntityEvent e) {
                if (!(e.getEntity() instanceof ItemFrame || e.getEntity() instanceof ArmorStand)) {
                    return;
                }
                Player player = attackingPlayer(e.getDamager());
                if (player != null && decorationProtected(e.getEntity(), player)) {
                    e.setCancelled(true);
                }
            }

            @EventHandler(ignoreCancelled = true)
            public void manipulateArmorStand(PlayerArmorStandManipulateEvent e) {
                if (decorationProtected(e.getRightClicked(), e.getPlayer())) {
                    e.setCancelled(true);
                }
            }

            private boolean decorationProtected(Entity entity, Player player) {
                return denied(entity.getLocation(), a -> a.noBuild && (player == null || !bypasses(player, a)));
            }

            @EventHandler(ignoreCancelled = true)
            public void pvp(EntityDamageByEntityEvent e) {
                if (e.getEntity() instanceof Player victim && byPlayer(e.getDamager())
                        && denied(victim.getLocation(), a -> a.noPvp)) {
                    e.setCancelled(true);
                }
            }

            @EventHandler(ignoreCancelled = true)
            public void damage(EntityDamageEvent e) {
                if (e.getEntity() instanceof Player p && !voidOrKill(e.getCause())
                        && denied(p.getLocation(), a -> a.noDamage)) {
                    e.setCancelled(true);
                }
                if (e.getEntity() instanceof ArmorStand stand && !(e instanceof EntityDamageByEntityEvent)
                        && (e.getCause() == EntityDamageEvent.DamageCause.BLOCK_EXPLOSION
                                || e.getCause() == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION)
                        && decorationProtected(stand, null)) {
                    e.setCancelled(true);
                }
            }
        }, plugin);
    }

    /** The one point a block is tested at on every platform: its centre. */
    static Location center(Block b) {
        return new Location(b.getWorld(), b.getX() + 0.5, b.getY() + 0.5, b.getZ() + 0.5);
    }

    /** A player, or a projectile a player shot. */
    static boolean byPlayer(Entity damager) {
        return attackingPlayer(damager) != null;
    }

    private static Player attackingPlayer(Entity damager) {
        if (damager instanceof Player player) {
            return player;
        }
        return damager instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter ? shooter : null;
    }

    /** Void and {@code /kill} go through {@code noDamage}, as vanilla's bypass-invulnerability damage does. */
    static boolean voidOrKill(EntityDamageEvent.DamageCause cause) {
        return cause == EntityDamageEvent.DamageCause.VOID || cause == EntityDamageEvent.DamageCause.KILL;
    }

    private static boolean bypasses(Player p, Area a) {
        return !a.bypass.isEmpty() && p.hasPermission(a.bypass);
    }

    static synchronized void reset() {
        listening = false;
        AREAS.clear();
        INSIDE.clear();
    }
}
