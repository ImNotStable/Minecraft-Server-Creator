package io.github.imnotstable.msc.stdlib.minestom;

import io.github.imnotstable.msc.stdlib.cmd.CommandTree;
import io.github.imnotstable.msc.stdlib.geom.Cuboid;
import io.github.imnotstable.msc.stdlib.geom.Region;
import io.github.imnotstable.msc.stdlib.geom.Vec3;
import io.github.imnotstable.msc.stdlib.text.Messages;
import io.github.imnotstable.msc.stdlib.text.Text;
import io.github.imnotstable.msc.stdlib.ui.Bar;
import io.github.imnotstable.msc.stdlib.ui.Feedback;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.MinecraftServer;
import net.minestom.server.color.TeamColor;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.GameMode;
import net.minestom.server.entity.Player;
import net.minestom.server.entity.PlayerHand;
import net.minestom.server.entity.metadata.display.AbstractDisplayMeta;
import net.minestom.server.entity.metadata.display.TextDisplayMeta;
import net.minestom.server.event.player.PlayerMoveEvent;
import net.minestom.server.event.player.PlayerSpawnEvent;
import net.minestom.server.event.player.PlayerUseItemEvent;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.listener.PlayerPositionListener;
import net.minestom.server.network.packet.client.play.ClientPlayerPositionPacket;
import net.minestom.server.potion.Potion;
import net.minestom.server.potion.PotionEffect;
import net.minestom.server.network.packet.server.play.SystemChatPacket;
import net.minestom.testing.Env;
import net.minestom.testing.EnvTest;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.random.RandomGenerator;

import static org.assertj.core.api.Assertions.assertThat;

@EnvTest
class MinestomToolkitTest {
    @Test
    void hologramsBoardsAndFeedback(Env env) {
        Stdlib.init(env.process());
        Instance world = env.createFlatInstance();
        Player p = env.createPlayer(world, new Pos(0, 42, 0));
        Hologram h = Hologram.spawn(world, new Pos(0, 44, 0), "<gold>Top", "<gray>1. Alex");
        assertThat(h.entity().getInstance()).isSameAs(world);
        h.remove();
        int[] calls = {0};
        var board = Boards.show(p, "<gold>Game", pl -> List.of("Kills: " + calls[0]++, "", "end"), 5);
        assertThat(board.getLines()).hasSize(3);
        for (int i = 0; i < 6; i++) {
            env.tick();
        }
        assertThat(calls[0]).isGreaterThan(1);
        Boards.hide(p);
        Feedback.message(p, "ok");
        Feedback.title(p, "<gold>Hi", "<gray>there");
    }

    @Test
    void hologramBillboardAndValidReadBack(Env env) {
        Stdlib.init(env.process());
        Instance world = env.createFlatInstance();
        Hologram h = Hologram.spawn(world, new Pos(0, 44, 0), "<gold>Top");
        var meta = (TextDisplayMeta) h.entity().getEntityMeta();
        assertThat(meta.getBillboardRenderConstraints()).isEqualTo(AbstractDisplayMeta.BillboardConstraints.CENTER);
        h.billboard(AbstractDisplayMeta.BillboardConstraints.FIXED);
        assertThat(meta.getBillboardRenderConstraints()).isEqualTo(AbstractDisplayMeta.BillboardConstraints.FIXED);
        assertThat(h.valid()).isTrue();
        h.remove();
        assertThat(h.valid()).isFalse();
    }

    @Test
    void regionsGetRegionPlayersAndBypass(Env env) {
        Stdlib.init(env.process());
        Instance world = env.createFlatInstance();
        Player p = env.createPlayer(world, new Pos(5, 42, 5));
        var area = Regions.define("arena", world, Cuboid.of(Vec3.ZERO, new Vec3(10, 100, 10))).bypass("arena.build");
        assertThat(Regions.get("arena")).isSameAs(area);
        assertThat(Regions.get("none")).isNull();
        assertThat(area.region().contains(new Vec3(5, 5, 5))).isTrue();
        assertThat(area.players()).containsExactly(p);
        p.teleport(new Pos(50, 42, 5)).join();
        assertThat(area.players()).isEmpty();
        var perms = io.github.imnotstable.msc.stdlib.perm.Permissions.memory();
        Cmd.permissions(perms);
        try {
            assertThat(Regions.bypasses(p, area)).isFalse();
            perms.grant(p.getUuid(), "arena.build");
            assertThat(Regions.bypasses(p, area)).isTrue();
        } finally {
            Cmd.permissions(null);
        }
    }

    @Test
    void teleportEntersAndLeavesOnTheNextTick(Env env) {
        Stdlib.init(env.process());
        Instance world = env.createFlatInstance();
        List<String> seen = new ArrayList<>();
        Regions.define("arena", world, Cuboid.of(Vec3.ZERO, new Vec3(10, 100, 10)))
                .onEnter(p -> seen.add("enter")).onLeave(p -> seen.add("leave"));
        Player p = env.createPlayer(world, new Pos(15, 42, 5));
        env.tick();
        assertThat(seen).isEmpty();

        p.teleport(new Pos(5, 42, 5)).join();
        env.tick();
        assertThat(seen).containsExactly("enter");

        p.teleport(new Pos(6, 42, 5)).join();
        env.tick();
        assertThat(seen).containsExactly("enter");

        p.teleport(new Pos(15, 42, 5)).join();
        env.tick();
        assertThat(seen).containsExactly("enter", "leave");
    }

    @Test
    void removingAreaFiresOnLeaveOnceForPlayersInside(Env env) {
        Stdlib.init(env.process());
        Instance world = env.createFlatInstance();
        List<Player> left = new CopyOnWriteArrayList<>();
        Regions.define("arena", world, Cuboid.of(Vec3.ZERO, new Vec3(10, 100, 10))).onLeave(left::add);
        Player inside = env.createPlayer(world, new Pos(5, 42, 5));
        env.createPlayer(world, new Pos(15, 42, 5));
        env.tick();

        Regions.remove("arena");
        assertThat(left).containsExactly(inside);
        Regions.remove("arena");
        inside.teleport(new Pos(15, 42, 5)).join();
        env.tick();

        assertThat(left).containsExactly(inside);
    }

    @Test
    void removingAreaAfterMovementRecordsDepartureStillFiresLeaveOnce(Env env) {
        Stdlib.init(env.process());
        Instance world = env.createFlatInstance();
        List<Player> left = new ArrayList<>();
        Regions.define("arena", world, Cuboid.of(Vec3.ZERO, new Vec3(10, 100, 10))).onLeave(left::add);
        Regions.define("lobby", world, Cuboid.of(new Vec3(11, 0, 0), new Vec3(20, 100, 10)))
                .onEnter(p -> Regions.remove("arena"));
        Player player = env.createPlayer(world, new Pos(5, 42, 5));
        env.tick();

        // The enter callback removes the old definition after movement commits and before leave callbacks run.
        player.teleport(new Pos(15, 42, 5)).join();
        env.tick();

        assertThat(Regions.get("arena")).isNull();
        assertThat(left).containsExactly(player);
        env.tick();
        assertThat(left).containsExactly(player);
    }

    @Test
    void definingAnOverlappingRegionOnlyFiresTheNewEnterCallback(Env env) {
        Stdlib.init(env.process());
        Instance world = env.createFlatInstance();
        Cuboid bounds = Cuboid.of(Vec3.ZERO, new Vec3(10, 100, 10));
        List<Player> spawnEntered = new ArrayList<>();
        Regions.define("spawn", world, bounds).onEnter(spawnEntered::add);
        Pos position = new Pos(5, 42, 5);
        Player player = env.createPlayer(world, position);
        env.tick();
        assertThat(spawnEntered).containsExactly(player);

        List<Player> arenaEntered = new ArrayList<>();
        Regions.define("arena", world, bounds).onEnter(arenaEntered::add);
        assertThat(arenaEntered).isEmpty();
        env.tick();
        assertThat(player.getPosition()).isEqualTo(position);
        assertThat(spawnEntered).containsExactly(player);
        assertThat(arenaEntered).containsExactly(player);
    }

    @Test
    void leavingAnAreaAfterDefiningAnotherFiresLeaveOnce(Env env) {
        Stdlib.init(env.process());
        Instance world = env.createFlatInstance();
        Cuboid bounds = Cuboid.of(Vec3.ZERO, new Vec3(10, 100, 10));
        List<Player> left = new ArrayList<>();
        Regions.define("arena", world, bounds).onLeave(left::add);
        Player player = env.createPlayer(world, new Pos(5, 42, 5));
        env.tick();

        Regions.define("spawn", world, bounds);
        player.teleport(new Pos(15, 42, 5)).join();
        env.tick();
        assertThat(left).containsExactly(player);
        env.tick();
        assertThat(left).containsExactly(player);
    }

    @Test
    void redefiningAnAreaDuringTheFirstScanRechecksThePlayer(Env env) {
        Stdlib.init(env.process());
        Instance world = env.createFlatInstance();
        Pos position = new Pos(5, 42, 5);
        Player player = env.createPlayer(world, position);
        Cuboid bounds = Cuboid.of(Vec3.ZERO, new Vec3(10, 100, 10));
        List<Player> entered = new ArrayList<>();
        Regions.define("arena", world, new Region() {
            @Override
            public boolean contains(Vec3 point) {
                // Replace the area after the update picked up the old definition.
                Regions.define("arena", world, bounds).onEnter(entered::add);
                return false;
            }

            @Override
            public Vec3 center() {
                return bounds.center();
            }

            @Override
            public Vec3 randomPoint(RandomGenerator random) {
                return bounds.randomPoint(random);
            }
        });

        env.process().eventHandler().call(new PlayerSpawnEvent(player, world, false));
        env.tick();
        assertThat(player.getPosition()).isEqualTo(position);
        assertThat(entered).containsExactly(player);
    }

    @Test
    void cancelledMoveDoesNotEnterOrLeave(Env env) {
        Stdlib.init(env.process());
        Instance world = env.createFlatInstance();
        List<String> seen = new ArrayList<>();
        Regions.define("arena", world, Cuboid.of(Vec3.ZERO, new Vec3(10, 100, 10)))
                .onEnter(p -> seen.add("enter")).onLeave(p -> seen.add("leave"));
        Pos outside = new Pos(15, 42, 5);
        Pos inside = new Pos(5, 42, 5);
        Player player = env.createPlayer(world, outside);
        env.tick();
        List<Pos> cancelled = new ArrayList<>();
        Stdlib.events().addListener(PlayerMoveEvent.class, event -> {
            cancelled.add(event.getNewPosition());
            event.setCancelled(true);
        });

        player.refreshReceivedTeleportId(player.getLastSentTeleportId());
        PlayerPositionListener.playerPositionListener(new ClientPlayerPositionPacket(inside, true, false), player);

        assertThat(cancelled).containsExactly(inside);
        assertThat(player.getPosition()).isEqualTo(outside);
        env.tick();
        assertThat(seen).isEmpty();
    }

    @Test
    void overlappingSpawnAndPollEnterOnce(Env env) throws Exception {
        Stdlib.init(env.process());
        Instance world = env.createFlatInstance();
        Player player = env.createPlayer(world, new Pos(5, 42, 5));
        CountDownLatch samplingSpawn = new CountDownLatch(1);
        CountDownLatch finishSpawn = new CountDownLatch(1);
        Thread tickThread = Thread.currentThread();
        Cuboid bounds = Cuboid.of(Vec3.ZERO, new Vec3(10, 100, 10));
        List<Player> entered = new CopyOnWriteArrayList<>();
        Regions.define("arena", world, new Region() {
            @Override
            public boolean contains(Vec3 point) {
                if (Thread.currentThread() != tickThread) {
                    samplingSpawn.countDown();
                    try {
                        if (!finishSpawn.await(5, TimeUnit.SECONDS)) {
                            throw new AssertionError("Spawn sample was not released");
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new AssertionError(e);
                    }
                }
                return bounds.contains(point);
            }

            @Override
            public Vec3 center() {
                return bounds.center();
            }

            @Override
            public Vec3 randomPoint(RandomGenerator random) {
                return bounds.randomPoint(random);
            }
        }).onEnter(entered::add);
        var spawn = CompletableFuture.runAsync(() ->
                env.process().eventHandler().call(new PlayerSpawnEvent(player, world, false)));
        try {
            assertThat(samplingSpawn.await(5, TimeUnit.SECONDS)).isTrue();
            env.tick();
        } finally {
            finishSpawn.countDown();
        }
        spawn.get(5, TimeUnit.SECONDS);
        assertThat(entered).containsExactly(player);
    }

    @Test
    void withoutPermissionsOperatorsPassAndFailMessagesAreMiniMessage(Env env) {
        Stdlib.init(env.process());
        var connection = env.createConnection();
        var chat = connection.trackIncoming(SystemChatPacket.class);
        Player p = connection.connect(env.createFlatInstance(), new Pos(0, 42, 0));
        assertThat(Cmd.permitted(p, "any.node")).isFalse();
        p.setPermissionLevel(2);
        assertThat(Cmd.permitted(p, "any.node")).isTrue();
        Cmd.register(CommandTree.create("oops").executes(c -> {
            throw new CommandTree.Fail("<red>bad");
        }));
        env.process().command().execute(p, "oops");
        chat.assertSingle(m -> assertThat(Text.plain(m.message())).isEqualTo("bad"));
    }

    @Test
    void freeSlotsCountsStorage(Env env) {
        Stdlib.init(env.process());
        Player p = env.createPlayer(env.createFlatInstance(), new Pos(0, 42, 0));
        assertThat(Players.freeSlots(p)).isEqualTo(36);
        p.getInventory().setItemStack(0, ItemStack.of(Material.STONE));
        p.getInventory().setItemStack(35, ItemStack.of(Material.STONE));
        p.setEquipment(net.minestom.server.entity.EquipmentSlot.HELMET, ItemStack.of(Material.IRON_HELMET)); // armor does not count
        assertThat(Players.freeSlots(p)).isEqualTo(34);
    }

    @Test
    void nametagsSetAndClear(Env env) {
        Stdlib.init(env.process());
        Instance world = env.createFlatInstance();
        Player p = env.createPlayer(world, new Pos(0, 42, 0));
        Nametags.set(p, "<red>[RED] ", "<gray> !", NamedTextColor.RED);
        var team = MinecraftServer.getTeamManager().getTeam("msc_" + p.getUuid().toString().substring(0, 12));
        assertThat(team).isNotNull();
        assertThat(team.getMembers()).containsExactly(p.getUsername());
        assertThat(team.getPrefix()).isEqualTo(Text.mm("<red>[RED] "));
        assertThat(team.getSuffix()).isEqualTo(Text.mm("<gray> !"));
        assertThat(team.getTeamColor()).isEqualTo(TeamColor.RED);
        Nametags.set(p, "", "", null);
        assertThat(team.getTeamColor()).isEqualTo(TeamColor.RED);
        Nametags.clear(p);
        assertThat(MinecraftServer.getTeamManager().exists(team)).isFalse();
    }

    @Test
    void customItemsRegionsPromptsAndBars(Env env) {
        Stdlib.init(env.process());
        Instance world = env.createFlatInstance();
        Player p = env.createPlayer(world, new Pos(0, 42, 0));
        List<String> seen = new ArrayList<>();
        CustomItems.register("dash", () -> ItemBuilder.of(Material.FEATHER).name("Dash").build())
                .onUse(e -> seen.add("use")).cooldown(Duration.ofSeconds(5));
        ItemStack dash = CustomItems.create("dash");
        assertThat(CustomItems.is(dash, "dash")).isTrue();
        for (int i = 0; i < 2; i++) {
            PlayerUseItemEvent e = new PlayerUseItemEvent(p, PlayerHand.MAIN, dash, 0);
            env.process().eventHandler().call(e);
            assertThat(e.isCancelled()).isTrue();
        }
        Regions.define("spawn", world, Cuboid.of(Vec3.ZERO, new Vec3(10, 100, 10))).noPvp()
                .onEnter(pl -> seen.add("enter")).onLeave(pl -> seen.add("leave"));
        env.tick();
        assertThat(Regions.pvpAllowed(p)).isFalse();
        // noPvp cancels a player's damage by itself, a mob's or the void's goes through
        Player attacker = env.createPlayer(world, new Pos(50, 42, 50));
        var byPlayer = new net.minestom.server.event.entity.EntityDamageEvent(p,
                net.minestom.server.entity.damage.Damage.fromPlayer(attacker, 2), null);
        env.process().eventHandler().call(byPlayer);
        assertThat(byPlayer.isCancelled()).isTrue();
        var byVoid = new net.minestom.server.event.entity.EntityDamageEvent(p,
                net.minestom.server.entity.damage.Damage.fromPosition(
                        net.minestom.server.entity.damage.DamageType.OUT_OF_WORLD, p.getPosition(), 2), null);
        env.process().eventHandler().call(byVoid);
        assertThat(byVoid.isCancelled()).isFalse();

        p.teleport(new Pos(50, 42, 5)).join();
        env.tick();
        Prompt.ask(p, "Name?", Duration.ofSeconds(30), a -> seen.add("answer " + a), () -> seen.add("cancel"));
        assertThat(Prompt.answer(p, "Castle")).isTrue();
        env.tick();

        boolean[] done = {false};
        Bar bar = Bar.timer(Stdlib.scheduler(), List.of(p), "<time>", Duration.ofMillis(500), BossBar.Color.RED,
                () -> done[0] = true);
        for (int i = 0; i < 15; i++) {
            env.tick();
        }
        assertThat(done[0]).isTrue();
        assertThat(bar.bossBar().progress()).isZero();
        assertThat(seen).containsExactly("use", "enter", "leave", "answer Castle");

        Lang lang = Lang.of(Messages.of("en", Map.of("hi", "Hi <name>")));
        assertThat(io.github.imnotstable.msc.stdlib.text.Text.plain(lang.get(p, "hi", "name", "Alex"))).isEqualTo("Hi Alex");
        assertThat(Players.give(p, ItemStack.of(Material.DIAMOND))).isTrue();
    }

    @Test
    void giveDropsWhatDoesNotFit(Env env) {
        Stdlib.init(env.process());
        Instance world = env.createFlatInstance();
        Player p = env.createPlayer(world, new Pos(0, 42, 0));
        for (int i = 0; i < 36; i++) {
            p.getInventory().setItemStack(i, ItemStack.of(Material.STONE, 64));
        }
        ItemStack extra = ItemStack.of(Material.DIAMOND, 3);
        assertThat(Players.give(p, extra)).isFalse();
        assertThat(world.getEntities()).anySatisfy(e ->
                assertThat(e).isInstanceOfSatisfying(net.minestom.server.entity.ItemEntity.class,
                        d -> assertThat(d.getItemStack()).isEqualTo(extra)));
    }

    @Test
    void snapshotRestoreRoundTrip(Env env) {
        Stdlib.init(env.process());
        Instance world = env.createFlatInstance();
        Pos home = new Pos(0, 42, 0);
        Player p = env.createPlayer(world, home);
        p.getInventory().setItemStack(3, ItemStack.of(Material.STONE, 5));
        p.setHelmet(ItemStack.of(Material.IRON_HELMET));
        p.setLevel(7);
        p.setExp(0.5f);
        p.setHealth(9);
        p.setFood(11);
        p.setFoodSaturation(2f);
        p.setGameMode(GameMode.ADVENTURE);
        p.addEffect(new Potion(PotionEffect.SPEED, 1, 600));
        Players.Snapshot snap = Players.snapshot(p);
        Players.reset(p, GameMode.SURVIVAL);
        p.addEffect(new Potion(PotionEffect.BLINDNESS, 0, 600));
        p.teleport(new Pos(40, 42, 40)).join();
        Players.restore(p, snap);
        assertThat(p.getInventory().getItemStack(3)).isEqualTo(ItemStack.of(Material.STONE, 5));
        assertThat(p.getHelmet()).isEqualTo(ItemStack.of(Material.IRON_HELMET));
        assertThat(p.getLevel()).isEqualTo(7);
        assertThat(p.getExp()).isEqualTo(0.5f);
        assertThat(p.getHealth()).isEqualTo(9f);
        assertThat(p.getFood()).isEqualTo(11);
        assertThat(p.getFoodSaturation()).isEqualTo(2f);
        assertThat(p.getGameMode()).isEqualTo(GameMode.ADVENTURE);
        assertThat(p.getActiveEffects()).extracting(e -> e.potion().effect()).containsExactly(PotionEffect.SPEED);
        assertThat(p.getPosition()).isEqualTo(home);
    }

    @Test
    void itemBuilderHideTooltipIsFullAndLoreListReplaces() {
        var td = net.minestom.server.component.DataComponents.TOOLTIP_DISPLAY;
        var ench = net.minestom.server.component.DataComponents.ENCHANTMENTS;
        ItemStack before = ItemBuilder.of(Material.STONE).flags(ench).hideTooltip().build();
        ItemStack after = ItemBuilder.of(Material.STONE).hideTooltip().flags(ench).build();
        for (ItemStack s : new ItemStack[] {before, after}) {
            assertThat(s.get(td).hideTooltip()).isTrue();
            assertThat(s.get(td).hiddenComponents()).contains(ench);
        }
        assertThat(ItemBuilder.pane(Material.GLASS_PANE).get(td).hideTooltip()).isTrue();
        ItemStack lored = ItemBuilder.of(Material.STONE).lore("<gray>a").lore("<gray>b").build();
        ItemStack again = ItemBuilder.from(lored).lore(java.util.List.of("<gray>c")).build();
        assertThat(again.get(net.minestom.server.component.DataComponents.LORE)).hasSize(1);
        assertThat(ItemBuilder.from(lored).lore("<gray>c").build().get(net.minestom.server.component.DataComponents.LORE)).hasSize(3);
        assertThat(ItemBuilder.from(lored).lore(java.util.List.of()).build()
                .get(net.minestom.server.component.DataComponents.LORE)).isNullOrEmpty();
    }

    @Test
    void itemBuilderEnchantFlagsHeadUnbreakableDataFrom() {
        var tag = net.minestom.server.tag.Tag.String("kit");
        ItemStack sword = ItemBuilder.of(Material.DIAMOND_SWORD)
                .enchant(net.minestom.server.item.enchant.Enchantment.SHARPNESS, 5)
                .flags(net.minestom.server.component.DataComponents.ENCHANTMENTS)
                .unbreakable().data(tag, "slayer").build();
        assertThat(sword.get(net.minestom.server.component.DataComponents.ENCHANTMENTS)
                .level(net.minestom.server.item.enchant.Enchantment.SHARPNESS)).isEqualTo(5);
        assertThat(sword.get(net.minestom.server.component.DataComponents.TOOLTIP_DISPLAY).hiddenComponents())
                .contains(net.minestom.server.component.DataComponents.ENCHANTMENTS);
        assertThat(sword.has(net.minestom.server.component.DataComponents.UNBREAKABLE)).isTrue();
        assertThat(ItemBuilder.read(sword, tag)).isEqualTo("slayer");
        ItemStack more = ItemBuilder.from(sword)
                .enchant(net.minestom.server.item.enchant.Enchantment.SMITE, 2).build();
        assertThat(more.get(net.minestom.server.component.DataComponents.ENCHANTMENTS).enchantments()).hasSize(2);
        assertThat(sword.get(net.minestom.server.component.DataComponents.ENCHANTMENTS).enchantments()).hasSize(1);
        var skin = new net.minestom.server.entity.PlayerSkin("tex", "sig");
        ItemStack head = ItemBuilder.head(skin).build();
        assertThat(head.material()).isEqualTo(Material.PLAYER_HEAD);
        assertThat(head.has(net.minestom.server.component.DataComponents.PROFILE)).isTrue();
    }
}
