package io.github.imnotstable.msc.stdlib.paper;

import io.github.imnotstable.msc.stdlib.ui.Bar;
import io.github.imnotstable.msc.stdlib.ui.Feedback;
import io.github.imnotstable.msc.stdlib.geom.Cuboid;
import io.github.imnotstable.msc.stdlib.geom.Vec3;
import io.github.imnotstable.msc.stdlib.text.Messages;
import io.github.imnotstable.msc.stdlib.text.Text;
import io.papermc.paper.event.player.PlayerFlowerPotManipulateEvent;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import org.bukkit.ExplosionResult;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Directional;
import org.bukkit.block.sign.Side;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.event.Event.Result;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.hanging.HangingBreakEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.ItemFrameMock;
import org.mockbukkit.mockbukkit.entity.LeashHitchMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PaperToolkitTest {
    ServerMock server;
    Plugin plugin;

    @BeforeEach
    void start() {
        server = MockBukkit.mock();
        plugin = MockBukkit.createMockPlugin();
        Stdlib.init(plugin);
    }

    @AfterEach
    void stop() {
        MockBukkit.unmock();
    }

    static List<BossBar> bars(PlayerMock p) {
        List<BossBar> out = new ArrayList<>();
        p.activeBossBars().forEach(out::add);
        return out;
    }

    static String next(PlayerMock p) {
        return Text.plain(p.nextComponentMessage());
    }

    InventoryClickEvent click(PlayerMock p, int slot) {
        InventoryClickEvent e = new InventoryClickEvent(p.getOpenInventory(), InventoryType.SlotType.CONTAINER, slot,
                ClickType.LEFT, InventoryAction.PICKUP_ALL);
        server.getPluginManager().callEvent(e);
        return e;
    }

    @Test
    void feedbackSendsTheLinesAsWritten() {
        PlayerMock p = server.addPlayer();
        Feedback.message(p, "<green>Bought <item>", "item", "a sword");
        assertThat(next(p)).isEqualTo("Bought a sword");
        Feedback.title(p, "<gold>Round <n>", "<gray>Go", "n", 2);
        Feedback.actionBar(p, "<yellow>Coins: <c>", "c", 5);
    }

    @Test
    void barsShowCountDownAndHide() {
        PlayerMock p = server.addPlayer();
        boolean[] done = {false};
        Bar timer = Bar.timer(Stdlib.scheduler(), List.of(p), "<yellow><time>", Duration.ofSeconds(2), BossBar.Color.YELLOW, () -> done[0] = true);
        assertThat(bars(p)).contains(timer.bossBar());
        server.getScheduler().performTicks(20);
        assertThat(timer.bossBar().progress()).isBetween(0.45f, 0.55f);
        server.getScheduler().performTicks(25);
        assertThat(done[0]).isTrue();
        assertThat(bars(p)).doesNotContain(timer.bossBar());
        Bar shown = Bar.create("<green>Saved", BossBar.Color.GREEN).show(p).hideAfter(Stdlib.scheduler(), Duration.ofSeconds(1));
        server.getScheduler().performTicks(21);
        assertThat(bars(p)).doesNotContain(shown.bossBar());
    }

    @Test
    void promptsTakeTheNextAnswerOrCancel() {
        PlayerMock p = server.addPlayer();
        List<String> got = new ArrayList<>();
        Prompt.ask(p, "Name?", Duration.ofSeconds(30), got::add, () -> got.add("cancelled"));
        assertThat(Prompt.waiting(p)).isTrue();
        assertThat(Prompt.answer(p, " Castle ")).isTrue();
        server.getScheduler().performOneTick();
        Prompt.ask(p, "Again?", Duration.ofSeconds(1), got::add, () -> got.add("timeout"));
        server.getScheduler().performTicks(21);
        assertThat(got).containsExactly("Castle", "timeout");
        assertThat(Prompt.answer(p, "late")).isFalse();
    }

    @Test
    void customItemsKeepTheirIdAndRunHandlers() {
        PlayerMock p = server.addPlayer();
        List<String> used = new ArrayList<>();
        CustomItems.register("wand", () -> ItemBuilder.of(Material.BLAZE_ROD).name("<yellow>Wand").build())
                .onUse(e -> used.add("use")).cooldown(Duration.ofSeconds(5)).undroppable();
        ItemStack wand = CustomItems.create("wand");
        assertThat(CustomItems.is(wand, "wand")).isTrue();
        assertThat(CustomItems.id(ItemStack.of(Material.STICK))).isEmpty();
        for (int i = 0; i < 2; i++) {
            PlayerInteractEvent e = new PlayerInteractEvent(p, Action.RIGHT_CLICK_AIR, wand, null,
                    org.bukkit.block.BlockFace.SELF, EquipmentSlot.HAND);
            server.getPluginManager().callEvent(e);
            assertThat(e.useItemInHand()).isEqualTo(org.bukkit.event.Event.Result.DENY);
        }
        assertThat(used).containsExactly("use"); // the second is inside the cooldown
    }

    @Test
    @SuppressWarnings("removal") // the only constructors that take a DamageSource
    void noPvpCoversArrowsNoDamageLetsVoidThroughBlocksTestedAtCentre() {
        World world = server.addSimpleWorld("world");
        PlayerMock shooter = server.addPlayer();
        PlayerMock victim = server.addPlayer();
        victim.teleport(new Location(world, 2000.5, 50.5, 2000.5));
        Regions.define("lobby", "world", io.github.imnotstable.msc.stdlib.geom.Region.sphere(new Vec3(2000.5, 50.5, 2000.5), 3.2))
                .noPvp().noDamage();
        org.bukkit.entity.Arrow arrow = world.spawn(new Location(world, 2000.5, 60, 2000.5), org.bukkit.entity.Arrow.class);
        arrow.setShooter(shooter);
        var hit = new org.bukkit.event.entity.EntityDamageByEntityEvent(arrow, victim,
                org.bukkit.event.entity.EntityDamageEvent.DamageCause.PROJECTILE, org.bukkit.damage.DamageSource.builder(
                        org.bukkit.damage.DamageType.ARROW).build(), 3);
        server.getPluginManager().callEvent(hit);
        assertThat(hit.isCancelled()).isTrue();
        var fall = new org.bukkit.event.entity.EntityDamageEvent(victim,
                org.bukkit.event.entity.EntityDamageEvent.DamageCause.VOID, org.bukkit.damage.DamageSource.builder(
                        org.bukkit.damage.DamageType.OUT_OF_WORLD).build(), 4);
        server.getPluginManager().callEvent(fall);
        assertThat(fall.isCancelled()).isFalse();
        // block (1997, 50, 2000): corner 3.5 from the middle, centre 3.0: inside by the centre only
        var edge = new BlockBreakEvent(world.getBlockAt(1997, 50, 2000), shooter);
        assertThat(Regions.at(Regions.center(edge.getBlock()))).hasSize(1);
        assertThat(Regions.at(edge.getBlock().getLocation())).isEmpty();
    }

    @Test
    void regionsRunEnterAndLeaveAndProtect() {
        World world = server.addSimpleWorld("world");
        PlayerMock p = server.addPlayer();
        List<String> seen = new ArrayList<>();
        Regions.define("spawn", "world", Cuboid.of(new Vec3(0, 0, 0), new Vec3(10, 100, 10))).noBuild()
                .onEnter(pl -> seen.add("enter")).onLeave(pl -> seen.add("leave"));
        Regions.update(p, new Location(world, 5, 64, 5));
        Regions.update(p, new Location(world, 6, 64, 5));
        Regions.update(p, new Location(world, 50, 64, 5));
        assertThat(seen).containsExactly("enter", "leave");
        Block block = world.getBlockAt(3, 64, 3);
        BlockBreakEvent e = new BlockBreakEvent(block, p);
        server.getPluginManager().callEvent(e);
        assertThat(e.isCancelled()).isTrue();
        assertThat(Regions.at(new Location(world, 1, 1, 1))).extracting(Regions.Area::name).containsExactly("spawn");
    }

    @Test
    void noBuildStopsBucketsInsideNotOutsideNotForBypass() {
        World world = server.addSimpleWorld("world");
        PlayerMock p = server.addPlayer();
        Regions.define("spawn", "world", Cuboid.of(new Vec3(0, 0, 0), new Vec3(10, 100, 10))).noBuild().bypass("spawn.build");
        var in = world.getBlockAt(3, 64, 3);
        var out = world.getBlockAt(50, 64, 50);
        var empty = new org.bukkit.event.player.PlayerBucketEmptyEvent(p, in, in, org.bukkit.block.BlockFace.UP,
                Material.WATER_BUCKET, new ItemStack(Material.WATER_BUCKET), org.bukkit.inventory.EquipmentSlot.HAND);
        server.getPluginManager().callEvent(empty);
        assertThat(empty.isCancelled()).isTrue();
        var fill = new org.bukkit.event.player.PlayerBucketFillEvent(p, in, in, org.bukkit.block.BlockFace.UP,
                Material.BUCKET, new ItemStack(Material.BUCKET), org.bukkit.inventory.EquipmentSlot.HAND);
        server.getPluginManager().callEvent(fill);
        assertThat(fill.isCancelled()).isTrue();
        var outside = new org.bukkit.event.player.PlayerBucketEmptyEvent(p, out, out, org.bukkit.block.BlockFace.UP,
                Material.WATER_BUCKET, new ItemStack(Material.WATER_BUCKET), org.bukkit.inventory.EquipmentSlot.HAND);
        server.getPluginManager().callEvent(outside);
        assertThat(outside.isCancelled()).isFalse();
        p.addAttachment(plugin, "spawn.build", true);
        var bypass = new org.bukkit.event.player.PlayerBucketEmptyEvent(p, in, in, org.bukkit.block.BlockFace.UP,
                Material.WATER_BUCKET, new ItemStack(Material.WATER_BUCKET), org.bukkit.inventory.EquipmentSlot.HAND);
        server.getPluginManager().callEvent(bypass);
        assertThat(bypass.isCancelled()).isFalse();
    }

    @Test
    void removingAreaFiresOnLeaveOnceForPlayersInside() {
        World world = server.addSimpleWorld("world");
        PlayerMock inside = server.addPlayer();
        PlayerMock outside = server.addPlayer();
        List<Player> left = new ArrayList<>();
        String name = "arena";
        var bounds = Cuboid.of(Vec3.ZERO, new Vec3(10, 100, 10));
        Regions.define(name, world.getName(), bounds).onLeave(left::add);
        Location insideLocation = new Location(world, 5, 42, 5);
        Regions.update(inside, insideLocation);
        Regions.update(outside, new Location(world, 15, 42, 5));

        Regions.remove(name);
        assertThat(left).containsExactly(inside);
        Regions.remove(name);
        List<Player> entered = new ArrayList<>();
        Regions.define(name, world.getName(), bounds).onEnter(entered::add);
        Regions.update(inside, insideLocation);

        assertThat(left).containsExactly(inside);
        assertThat(entered).containsExactly(inside);
    }

    @Test
    void noBuildStopsPlayerBreakingFrameInsideUnlessPlayerBypasses() {
        World world = server.addSimpleWorld("world");
        PlayerMock player = server.addPlayer();
        Regions.define("spawn", "world", Cuboid.of(new Vec3(0, 0, 0), new Vec3(10, 100, 10))).noBuild().bypass("spawn.build");
        var frame = new ItemFrameMock(server, UUID.randomUUID());
        var damage = DamageSource.builder(DamageType.PLAYER_ATTACK).withCausingEntity(player).build();

        frame.setLocation(new Location(world, 3, 64, 3));
        var inside = new HangingBreakByEntityEvent(frame, player, damage);
        server.getPluginManager().callEvent(inside);
        assertThat(inside.isCancelled()).isTrue();

        frame.setLocation(new Location(world, 50, 64, 50));
        var outside = new HangingBreakByEntityEvent(frame, player, damage);
        server.getPluginManager().callEvent(outside);
        assertThat(outside.isCancelled()).isFalse();

        frame.setLocation(new Location(world, 3, 64, 3));
        player.addAttachment(plugin, "spawn.build", true);
        var bypass = new HangingBreakByEntityEvent(frame, player, damage);
        server.getPluginManager().callEvent(bypass);
        assertThat(bypass.isCancelled()).isFalse();
    }

    @Test
    void noBuildStopsExplosionBreakingFrame() {
        World world = server.addSimpleWorld("world");
        Regions.define("spawn", "world", Cuboid.of(new Vec3(0, 0, 0), new Vec3(10, 100, 10))).noBuild();
        var frame = new ItemFrameMock(server, UUID.randomUUID());
        frame.setLocation(new Location(world, 3, 64, 3));
        var explosion = new HangingBreakEvent(frame, HangingBreakEvent.RemoveCause.EXPLOSION);

        server.getPluginManager().callEvent(explosion);

        assertThat(explosion.isCancelled()).isTrue();
    }

    @Test
    void noBuildAllowsBreakingLeashHitchInside() {
        World world = server.addSimpleWorld("world");
        Regions.define("spawn", "world", Cuboid.of(new Vec3(0, 0, 0), new Vec3(10, 100, 10))).noBuild();
        var hitch = new LeashHitchMock(server, UUID.randomUUID());
        hitch.setLocation(new Location(world, 3, 64, 3));
        var event = new HangingBreakEvent(hitch, HangingBreakEvent.RemoveCause.PHYSICS);

        server.getPluginManager().callEvent(event);

        assertThat(event.isCancelled()).isFalse();
    }

    @Test
    @SuppressWarnings("removal") // the only constructors that take a DamageSource
    void noBuildStopsBlockExplosionDamagingArmourStandInside() {
        World world = server.addSimpleWorld("world");
        Regions.define("spawn", "world", Cuboid.of(new Vec3(0, 0, 0), new Vec3(10, 100, 10))).noBuild();
        var stand = world.spawn(new Location(world, 3, 64, 3), ArmorStand.class);
        var source = DamageSource.builder(DamageType.EXPLOSION).build();
        var inside = new EntityDamageEvent(stand, EntityDamageEvent.DamageCause.BLOCK_EXPLOSION, source, 4);
        server.getPluginManager().callEvent(inside);
        assertThat(inside.isCancelled()).isTrue();

        stand.teleport(new Location(world, 50, 64, 50));
        var outside = new EntityDamageEvent(stand, EntityDamageEvent.DamageCause.BLOCK_EXPLOSION, source, 4);
        server.getPluginManager().callEvent(outside);
        assertThat(outside.isCancelled()).isFalse();
    }

    @Test
    void noBuildRemovesOnlyProtectedBlocksFromExplosion() {
        World world = server.addSimpleWorld("world");
        Regions.define("spawn", "world", Cuboid.of(new Vec3(0, 0, 0), new Vec3(9, 100, 10))).noBuild();
        Block inside = world.getBlockAt(9, 64, 3);
        Block outside = world.getBlockAt(10, 64, 3);
        var explosion = new BlockExplodeEvent(outside, outside.getState(),
                new ArrayList<>(List.of(inside, outside)), 1, ExplosionResult.DESTROY);

        server.getPluginManager().callEvent(explosion);

        assertThat(explosion.blockList()).containsExactly(outside);
        assertThat(explosion.isCancelled()).isFalse();
    }

    @Test
    void noBuildStopsIgnitionInsideUnlessPlayerBypasses() {
        World world = server.addSimpleWorld("world");
        PlayerMock player = server.addPlayer();
        Regions.define("spawn", "world", Cuboid.of(new Vec3(0, 0, 0), new Vec3(9, 100, 10))).noBuild().bypass("spawn.build");
        Block inside = world.getBlockAt(9, 64, 3);
        Block outside = world.getBlockAt(10, 64, 3);
        var cause = BlockIgniteEvent.IgniteCause.FLINT_AND_STEEL;

        var protectedIgnition = new BlockIgniteEvent(inside, cause, player);
        server.getPluginManager().callEvent(protectedIgnition);
        assertThat(protectedIgnition.isCancelled()).isTrue();

        var outsideIgnition = new BlockIgniteEvent(outside, cause, player);
        server.getPluginManager().callEvent(outsideIgnition);
        assertThat(outsideIgnition.isCancelled()).isFalse();

        player.addAttachment(plugin, "spawn.build", true);
        var bypassIgnition = new BlockIgniteEvent(inside, cause, player);
        server.getPluginManager().callEvent(bypassIgnition);
        assertThat(bypassIgnition.isCancelled()).isFalse();
    }

    @Test
    void noBuildStopsSignEditsInsideUnlessPlayerBypasses() {
        World world = server.addSimpleWorld("world");
        PlayerMock player = server.addPlayer();
        Regions.define("spawn", "world", Cuboid.of(new Vec3(0, 0, 0), new Vec3(9, 100, 10))).noBuild().bypass("spawn.build");
        Block sign = world.getBlockAt(9, 64, 3);
        sign.setType(Material.OAK_SIGN);
        List<Component> lines = List.of(Component.text("Edited"), Component.empty(), Component.empty(), Component.empty());

        var protectedEdit = new SignChangeEvent(sign, player, lines, Side.FRONT);
        server.getPluginManager().callEvent(protectedEdit);
        assertThat(protectedEdit.isCancelled()).isTrue();

        player.addAttachment(plugin, "spawn.build", true);
        var bypassEdit = new SignChangeEvent(sign, player, lines, Side.FRONT);
        server.getPluginManager().callEvent(bypassEdit);
        assertThat(bypassEdit.isCancelled()).isFalse();
    }

    @ParameterizedTest
    @EnumSource(value = Material.class, names = {"RED_DYE", "GLOW_INK_SAC", "INK_SAC", "HONEYCOMB"})
    void noBuildStopsSignItemChangesInsideUnlessPlayerBypasses(Material material) {
        World world = server.addSimpleWorld("world");
        PlayerMock player = server.addPlayer();
        Regions.define("spawn", "world", Cuboid.of(new Vec3(0, 0, 0), new Vec3(9, 100, 10))).noBuild().bypass("spawn.build");
        Block inside = world.getBlockAt(9, 64, 3);
        Block outside = world.getBlockAt(10, 64, 3);
        inside.setType(Material.OAK_SIGN);
        outside.setType(Material.OAK_SIGN);
        var item = new ItemStack(material);

        var protectedClick = new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, item,
                inside, BlockFace.UP, EquipmentSlot.HAND);
        server.getPluginManager().callEvent(protectedClick);
        assertThat(protectedClick.useInteractedBlock()).isEqualTo(Result.DENY);
        assertThat(protectedClick.useItemInHand()).isEqualTo(Result.DENY);

        var outsideClick = new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, item,
                outside, BlockFace.UP, EquipmentSlot.HAND);
        server.getPluginManager().callEvent(outsideClick);
        assertThat(outsideClick.useInteractedBlock()).isNotEqualTo(Result.DENY);
        assertThat(outsideClick.useItemInHand()).isNotEqualTo(Result.DENY);

        player.addAttachment(plugin, "spawn.build", true);
        var bypassClick = new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, item,
                inside, BlockFace.UP, EquipmentSlot.HAND);
        server.getPluginManager().callEvent(bypassClick);
        assertThat(bypassClick.useInteractedBlock()).isNotEqualTo(Result.DENY);
        assertThat(bypassClick.useItemInHand()).isNotEqualTo(Result.DENY);
    }

    @Test
    void noBuildStopsFarmlandTramplingInsideUnlessPlayerBypasses() {
        World world = server.addSimpleWorld("world");
        PlayerMock player = server.addPlayer();
        Regions.define("spawn", "world", Cuboid.of(new Vec3(0, 0, 0), new Vec3(9, 100, 10))).noBuild().bypass("spawn.build");
        Block inside = world.getBlockAt(9, 64, 3);
        Block outside = world.getBlockAt(10, 64, 3);
        inside.setType(Material.FARMLAND);
        outside.setType(Material.FARMLAND);

        var protectedInteract = new PlayerInteractEvent(player, Action.PHYSICAL, null, inside, BlockFace.UP, null);
        server.getPluginManager().callEvent(protectedInteract);
        assertThat(protectedInteract.useInteractedBlock()).isEqualTo(Result.DENY);

        var outsideInteract = new PlayerInteractEvent(player, Action.PHYSICAL, null, outside, BlockFace.UP, null);
        server.getPluginManager().callEvent(outsideInteract);
        assertThat(outsideInteract.useInteractedBlock()).isNotEqualTo(Result.DENY);

        player.addAttachment(plugin, "spawn.build", true);
        var bypassInteract = new PlayerInteractEvent(player, Action.PHYSICAL, null, inside, BlockFace.UP, null);
        server.getPluginManager().callEvent(bypassInteract);
        assertThat(bypassInteract.useInteractedBlock()).isNotEqualTo(Result.DENY);
    }

    @ParameterizedTest
    @CsvSource({"FLOWER_POT, true", "POTTED_POPPY, false"})
    void noBuildStopsFlowerPotManipulationInsideUnlessPlayerBypasses(Material material, boolean placing) {
        World world = server.addSimpleWorld("world");
        PlayerMock player = server.addPlayer();
        Regions.define("spawn", "world", Cuboid.of(new Vec3(0, 0, 0), new Vec3(9, 100, 10))).noBuild().bypass("spawn.build");
        Block inside = world.getBlockAt(9, 64, 3);
        Block outside = world.getBlockAt(10, 64, 3);
        inside.setType(material);
        outside.setType(material);
        var poppy = new ItemStack(Material.POPPY);

        var protectedManipulation = new PlayerFlowerPotManipulateEvent(player, inside, poppy, placing);
        server.getPluginManager().callEvent(protectedManipulation);
        assertThat(protectedManipulation.isCancelled()).isTrue();

        var outsideManipulation = new PlayerFlowerPotManipulateEvent(player, outside, poppy, placing);
        server.getPluginManager().callEvent(outsideManipulation);
        assertThat(outsideManipulation.isCancelled()).isFalse();

        player.addAttachment(plugin, "spawn.build", true);
        var bypassManipulation = new PlayerFlowerPotManipulateEvent(player, inside, poppy, placing);
        server.getPluginManager().callEvent(bypassManipulation);
        assertThat(bypassManipulation.isCancelled()).isFalse();
    }

    @ParameterizedTest
    @EnumSource(value = Material.class, names = {"FLOWER_POT", "POTTED_POPPY"})
    void noBuildAllowsHeldItemUseWhenRightClickingProtectedFlowerPot(Material material) {
        World world = server.addSimpleWorld("world");
        PlayerMock player = server.addPlayer();
        Regions.define("spawn", "world", Cuboid.of(new Vec3(0, 0, 0), new Vec3(9, 100, 10))).noBuild();
        Block pot = world.getBlockAt(9, 64, 3);
        pot.setType(material);
        player.setSneaking(true);

        var interact = new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, new ItemStack(Material.STONE),
                pot, BlockFace.EAST, EquipmentSlot.HAND);
        server.getPluginManager().callEvent(interact);
        assertThat(interact.useInteractedBlock()).isNotEqualTo(Result.DENY);
        assertThat(interact.useItemInHand()).isNotEqualTo(Result.DENY);
    }

    @Test
    void noBuildStopsMobsChangingFarmlandAndAllowsPlayerBypass() {
        World world = server.addSimpleWorld("world");
        PlayerMock player = server.addPlayer();
        Regions.define("spawn", "world", Cuboid.of(new Vec3(0, 0, 0), new Vec3(9, 100, 10))).noBuild().bypass("spawn.build");
        Block farmland = world.getBlockAt(9, 64, 3);
        farmland.setType(Material.FARMLAND);
        Zombie zombie = world.spawn(new Location(world, 9, 65, 3), Zombie.class);
        var dirt = Material.DIRT.createBlockData();

        var mobTrample = new EntityChangeBlockEvent(zombie, farmland, dirt);
        server.getPluginManager().callEvent(mobTrample);
        assertThat(mobTrample.isCancelled()).isTrue();

        player.addAttachment(plugin, "spawn.build", true);
        var bypassTrample = new EntityChangeBlockEvent(player, farmland, dirt);
        server.getPluginManager().callEvent(bypassTrample);
        assertThat(bypassTrample.isCancelled()).isFalse();
    }

    @Test
    void noBuildStopsPistonPushingAcrossBoundary() {
        World world = server.addSimpleWorld("world");
        Regions.define("spawn", "world", Cuboid.of(new Vec3(0, 0, 0), new Vec3(9, 100, 10))).noBuild();
        Block piston = world.getBlockAt(11, 64, 3);
        Block moved = world.getBlockAt(10, 64, 3);
        var extend = new BlockPistonExtendEvent(piston, List.of(moved), BlockFace.WEST);

        server.getPluginManager().callEvent(extend);

        assertThat(extend.isCancelled()).isTrue();
    }

    @ParameterizedTest
    @EnumSource(value = Material.class, names = {"WATER", "LAVA"})
    void noBuildStopsLiquidFlowingInFromOutside(Material liquid) {
        World world = server.addSimpleWorld("world");
        Regions.define("spawn", "world", Cuboid.of(new Vec3(0, 0, 0), new Vec3(9, 100, 10))).noBuild();
        Block outside = world.getBlockAt(10, 64, 3);
        Block inside = world.getBlockAt(9, 64, 3);
        outside.setType(liquid);
        var incoming = new BlockFromToEvent(outside, inside);
        var outsideFlow = new BlockFromToEvent(outside, world.getBlockAt(11, 64, 3));

        server.getPluginManager().callEvent(incoming);
        server.getPluginManager().callEvent(outsideFlow);

        assertThat(incoming.isCancelled()).isTrue();
        assertThat(outsideFlow.isCancelled()).isFalse();

        inside.setType(liquid);
        var insideFlow = new BlockFromToEvent(inside, world.getBlockAt(8, 64, 3));
        server.getPluginManager().callEvent(insideFlow);
        assertThat(insideFlow.isCancelled()).isFalse();
    }

    @Test
    void noBuildStopsPistonHeadExtendingIntoProtectedAir() {
        World world = server.addSimpleWorld("world");
        Regions.define("spawn", "world", Cuboid.of(new Vec3(0, 0, 0), new Vec3(9, 100, 10))).noBuild();
        Block piston = world.getBlockAt(10, 64, 3);
        var extend = new BlockPistonExtendEvent(piston, List.of(), BlockFace.WEST);

        server.getPluginManager().callEvent(extend);

        assertThat(extend.isCancelled()).isTrue();
    }

    @Test
    void noBuildStopsDispenserFacingIntoArea() {
        World world = server.addSimpleWorld("world");
        Regions.define("spawn", "world", Cuboid.of(new Vec3(0, 0, 0), new Vec3(9, 100, 10))).noBuild();
        Block dispenser = world.getBlockAt(10, 64, 3);
        Directional data = (Directional) Material.DISPENSER.createBlockData();
        data.setFacing(BlockFace.WEST);
        dispenser.setBlockData(data);
        var dispense = new BlockDispenseEvent(dispenser, new ItemStack(Material.WATER_BUCKET), new org.bukkit.util.Vector());

        server.getPluginManager().callEvent(dispense);

        assertThat(dispense.isCancelled()).isTrue();
    }

    @Test
    void menusHaveLayoutsThemesConfirmAndLiveUpdates() {
        PlayerMock p = server.addPlayer();
        List<String> clicks = new ArrayList<>();
        Gui gui = Gui.chest(3, Component.text("Kits")).layout(
                        "#########",
                        "# a   b #",
                        "#########")
                .bind('a', ItemStack.of(Material.IRON_SWORD), c -> clicks.add("a"))
                .bind('b', ItemStack.of(Material.BOW), c -> clicks.add("b"))
                .theme(new Gui.Theme(ItemBuilder.pane(Material.BLACK_STAINED_GLASS_PANE),
                        ItemBuilder.pane(Material.GRAY_STAINED_GLASS_PANE), null))
                .refreshEvery(5, g -> g.update(13, ItemStack.of(Material.CLOCK, server.getCurrentTick() % 60 + 1)))
                .open(p);
        assertThat(gui.slots('#')).hasSize(20);
        assertThat(gui.getInventory().getItem(0).getType()).isEqualTo(Material.BLACK_STAINED_GLASS_PANE);
        assertThat(gui.getInventory().getItem(12).getType()).isEqualTo(Material.GRAY_STAINED_GLASS_PANE);
        click(p, 11);
        click(p, 15);
        assertThat(clicks).containsExactly("a", "b");
        server.getScheduler().performTicks(6);
        assertThat(gui.getInventory().getItem(13).getType()).isEqualTo(Material.CLOCK);
        assertThat(gui.viewers()).containsExactly(p);
    }

    @Test
    void commandsRouteSubcommandsCheckArgsAndComplete() {
        PlayerMock p = server.addPlayer("Alex");
        server.addPlayer("Bo");
        List<String> ran = new ArrayList<>();
        Cmd party = Cmd.create("party").playerOnly()
                .sub(Cmd.create("invite").usage("<player>").tab(Cmd.Ctx::onlinePlayerNames)
                        .executes(c -> ran.add("invite " + c.argPlayer(0).getName())))
                .sub(Cmd.create("pay").executes(c -> ran.add("pay " + c.argInt(0))));
        party.run(p, new String[]{"invite", "Bo"}, "/party");
        party.run(p, new String[]{"pay", "x"}, "/party");
        party.run(p, new String[]{"invite"}, "/party");
        party.run(server.getConsoleSender(), new String[]{"pay", "1"}, "/party");
        assertThat(ran).containsExactly("invite Bo");
        assertThat(next(p)).isEqualTo("'x' is not a whole number.");
        assertThat(next(p)).isEqualTo("Missing argument 1. Usage: /party invite <player>");
        assertThat(party.complete(p, new String[]{"in"})).containsExactly("invite");
        assertThat(party.complete(p, new String[]{"invite", "b"})).containsExactly("Bo");
    }

    @Test
    void aFailedRunDoesNotSpendTheCooldown() {
        PlayerMock p = server.addPlayer();
        int[] runs = {0};
        Cmd cmd = Cmd.create("pay").cooldown(Duration.ofMinutes(1)).executes(c -> {
            if (runs[0]++ == 0) {
                throw new Cmd.Fail("bad amount");
            }
        });
        cmd.run(p, new String[0], "/pay");
        cmd.run(p, new String[0], "/pay"); // runs again, the first one failed
        cmd.run(p, new String[0], "/pay"); // now inside the wait
        assertThat(runs[0]).isEqualTo(2);
        assertThat(next(p)).isEqualTo("bad amount");
        assertThat(next(p)).startsWith("Wait ");
    }

    @Test
    void playersAndLanguages() {
        PlayerMock p = server.addPlayer();
        ItemStack stack = ItemStack.of(Material.STONE, 64);
        for (int i = 0; i < 36; i++) {
            p.getInventory().addItem(stack.clone());
        }
        assertThat(Players.freeSlots(p)).isZero();
        Players.give(p, ItemStack.of(Material.DIAMOND)); // fits nowhere in storage: dropped or put in the off hand
        p.setHealth(3);
        Players.heal(p);
        assertThat(p.getHealth()).isEqualTo(20);
        Lang lang = Lang.of(Messages.of("en", Map.of("hi", "<green>Hi <name>")));
        lang.send(p, "hi", "name", "Alex");
        assertThat(next(p)).isEqualTo("Hi Alex");
    }

    @Test
    void snapshotRestoreRoundTrip() {
        PlayerMock p = server.addPlayer();
        p.getInventory().setItem(3, ItemStack.of(Material.STONE, 5));
        p.getInventory().setHelmet(ItemStack.of(Material.IRON_HELMET));
        p.getInventory().setItemInOffHand(ItemStack.of(Material.SHIELD));
        p.setLevel(7);
        p.setExp(0.5f);
        p.setHealth(9);
        p.setFoodLevel(11);
        p.setSaturation(2f);
        p.setGameMode(GameMode.ADVENTURE);
        p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 600, 1));
        Location home = p.getLocation().clone();
        Players.Snapshot snap = Players.snapshot(p);
        Players.reset(p, GameMode.SURVIVAL);
        p.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 600, 0));
        p.teleport(home.clone().add(40, 0, 40));
        Players.restore(p, snap);
        assertThat(p.getInventory().getItem(3)).isEqualTo(ItemStack.of(Material.STONE, 5));
        assertThat(p.getInventory().getHelmet()).isEqualTo(ItemStack.of(Material.IRON_HELMET));
        assertThat(p.getInventory().getItemInOffHand()).isEqualTo(ItemStack.of(Material.SHIELD));
        assertThat(p.getLevel()).isEqualTo(7);
        assertThat(p.getExp()).isEqualTo(0.5f);
        assertThat(p.getHealth()).isEqualTo(9);
        assertThat(p.getFoodLevel()).isEqualTo(11);
        assertThat(p.getSaturation()).isEqualTo(2f);
        assertThat(p.getGameMode()).isEqualTo(GameMode.ADVENTURE);
        assertThat(p.hasPotionEffect(PotionEffectType.SPEED)).isTrue();
        assertThat(p.hasPotionEffect(PotionEffectType.BLINDNESS)).isFalse();
        assertThat(p.getLocation().distance(home)).isZero();
    }
}
