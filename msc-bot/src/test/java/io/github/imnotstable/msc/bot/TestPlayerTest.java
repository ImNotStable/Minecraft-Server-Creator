package io.github.imnotstable.msc.bot;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundSystemChatPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundSetTimePacket;
import org.geysermc.mcprotocollib.network.packet.Packet;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.ServerboundChatCommandPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.ServerboundPlayerLoadedPacket;
import net.kyori.adventure.key.Key;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.GameMode;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.PlayerSpawnInfo;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.PositionElement;
import org.geysermc.mcprotocollib.protocol.data.game.ClientCommand;
import org.geysermc.mcprotocollib.protocol.data.game.level.notify.EnterCreditsValue;
import org.geysermc.mcprotocollib.protocol.data.game.level.notify.GameEvent;
import org.geysermc.mcprotocollib.protocol.data.game.level.notify.RespawnScreenValue;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.player.ClientboundPlayerCombatKillPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundGameEventPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.ServerboundClientCommandPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.player.ServerboundMovePlayerPosRotPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundLoginPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundRespawnPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.player.ClientboundPlayerPositionPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.player.ClientboundSetHealthPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.border.ClientboundInitializeBorderPacket;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.inventory.ClientboundContainerSetContentPacket;
import org.geysermc.mcprotocollib.protocol.data.game.entity.type.EntityType;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.ClientboundAddEntityPacket;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(value = 5, unit = TimeUnit.MINUTES, threadMode = Timeout.ThreadMode.SEPARATE_THREAD) // a hang fails
class TestPlayerTest {
    private static ClientboundPlayerPositionPacket teleport(double x, double y, double z, PositionElement... relative) {
        return new ClientboundPlayerPositionPacket(2, x, y, z, 0, 0, 0, 0, 0, relative);
    }

    @Test
    void theBotSendsTheVanillaOfflineUuidForItsName() {
        java.util.UUID alex = java.util.UUID.nameUUIDFromBytes(
                "OfflinePlayer:Alex".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        assertThat(TestPlayer.protocol("Alex").getProfile().getId()).isEqualTo(alex);
        assertThat(TestPlayer.protocol("Alex").getProfile().getName()).isEqualTo("Alex");
        assertThat(TestPlayer.protocol("Steve").getProfile().getId()).isNotEqualTo(alex);
    }

    @Test
    void aTeleportEndsAWalkButACorrectionDoesNot() {
        TestPlayer p = Players.at(new FlatWorld(), null, 0.5, 1, 0.5);
        Script.Step walk = Script.parse("goto 40.5,1,0.5");
        p.begin(walk);
        p.tick();
        p.receive(teleport(0.5, 0, 0, PositionElement.Y, PositionElement.Z)); // relative y and z: x=0.5, back
        p.tick();
        assertThat(walk.resultNow()).isNull();
        p.receive(teleport(100.5, 1, 0.5));
        assertThat(walk.resultNow()).isEqualTo("moved by server to 100.50,1.00,0.50 (100.0 blocks)");
        assertThat(p.body.x).isEqualTo(100.5);
    }

    @Test
    void keepsTheBlocksThePlayerStoodInForObjectiveChecks() {
        TestPlayer p = Players.at(new FlatWorld(), null, 0.5, 1, 0.5);
        Players.drive(p, Script.parse("goto 3.5,1,0.5"), 200);
        assertThat(p.visited()).contains("w 0 1 0", "w 1 1 0", "w 2 1 0", "w 3 1 0");
    }

    @Test
    void tpReportsWhetherTheServerMovedThePlayer() {
        List<Packet> sent = new ArrayList<>();
        TestPlayer p = Players.at(new FlatWorld(), null, 0.5, 1, 0.5, sent);
        Script.Step tp = Script.parse("tp 2.5,101,2.5");
        p.begin(tp);
        p.tick();
        assertThat(sent).contains(new ServerboundChatCommandPacket("tp MscTester 2.5 101.0 2.5"));
        p.receive(teleport(2.5, 101, 2.5));
        p.tick();
        assertThat(tp.resultNow()).isEqualTo("moved to 2.50,101.00,2.50");
        // A server with no /tp command (Minestom without the agent's) answers nothing: say so, not "sent".
        assertThat(Players.drive(p, Script.parse("tp 9,101,9"), 100))
                .isEqualTo("no teleport happened: the server did not move the player (it may have no /tp command)");
    }

    @Test
    void relativeTeleportsAddToThePosition() {
        TestPlayer p = Players.at(new FlatWorld(), null, 0.5, 1, 0.5);
        p.receive(teleport(1, 5, -2, PositionElement.X, PositionElement.Y, PositionElement.Z));
        assertThat(new double[] {p.body.x, p.body.y, p.body.z}).containsExactly(1.5, 6, -1.5);
    }

    @Test
    void dyingStopsTheStepAndARespawnRevives() throws InterruptedException {
        TestPlayer p = Players.at(new FlatWorld(), null, 0.5, 1, 0.5);
        p.clock = () -> 0L;
        Script.Step walk = Script.parse("goto 40.5,1,0.5");
        p.begin(walk);
        p.receive(new ClientboundSetHealthPacket(20, 20, 5));
        p.receive(new ClientboundSetHealthPacket(12, 20, 5));
        p.receive(new ClientboundSetHealthPacket(0, 20, 5));
        assertThat(walk.resultNow()).isEqualTo("stopped: died");
        assertThat(p.dead()).isTrue();
        p.receive(new ClientboundSetHealthPacket(20, 20, 5));
        p.receive(new ClientboundRespawnPacket(spawn("minecraft:overworld"), false, false));
        assertThat(p.dead()).isFalse();
        assertThat(p.run(List.of(), "w")).startsWith("""
                  [damage] health 20.0 -> 0.0 in 2 hits over 0.0 s
                  [healed] health 20.0
                  [respawned]
                MscTester at 0.50,1.00,0.50""");
    }

    @Test
    void consecutiveDamageUsesTheFirstHealthAndTimeUntilAnotherEvent() {
        TestPlayer p = Players.at(new FlatWorld(), null, 0.5, 1, 0.5);
        long[] now = {1_000_000_000L};
        p.clock = () -> now[0];
        p.receive(new ClientboundSetHealthPacket(20, 20, 5));
        for (int health : new int[] {16, 13, 10, 7, 4, 1}) {
            p.receive(new ClientboundSetHealthPacket(health, 20, 5));
            // Increases below full health between hits are not logged.
            p.receive(new ClientboundSetHealthPacket(health + 1, 20, 5));
            now[0] += 620_000_000L;
        }
        p.event("[actionbar] Retreat");
        p.receive(new ClientboundSetHealthPacket(1, 20, 5));
        StringBuilder out = new StringBuilder();
        p.drainEvents(out);
        assertThat(out.toString()).isEqualTo("""
                  [damage] health 20.0 -> 1.0 in 6 hits over 3.1 s
                  [actionbar] Retreat
                  [damage] health 2.0 -> 1.0
                """);

        p.receive(new ClientboundSetHealthPacket(0, 20, 5));
        out.setLength(0);
        p.drainEvents(out);
        assertThat(out.toString()).isEqualTo("  [damage] health 1.0 -> 0.0\n");
    }

    @Test
    void deathChatIsOnlyDroppedForTheBotThatDied() {
        Text.useLang(Map.of());
        try {
            for (boolean chatFirst : List.of(false, true)) {
                TestPlayer own = Players.at(new FlatWorld(), null, 0.5, 1, 0.5);
                TestPlayer other = Players.at(new FlatWorld(), null, 0.5, 1, 0.5);
                Component message = Component.translatable("death.attack.mob", Component.text("MscTester"),
                        Component.translatable("entity.minecraft.slime"));
                ClientboundSystemChatPacket chat = new ClientboundSystemChatPacket(message, false);
                if (chatFirst) {
                    own.receive(chat);
                }
                own.receive(new ClientboundPlayerCombatKillPacket(0, message));
                if (!chatFirst) {
                    own.receive(chat);
                }
                other.receive(chat);
                StringBuilder out = new StringBuilder();
                own.drainEvents(out);
                other.drainEvents(out);
                assertThat(out.toString()).isEqualTo("""
                          [death] death.attack.mob (MscTester, slime)
                          [chat] death.attack.mob (MscTester, slime)
                        """);
            }
        } finally {
            Text.useLang(null);
        }
    }

    private static final Packet RESPAWN = new ServerboundClientCommandPacket(ClientCommand.PERFORM_RESPAWN);

    @Test
    void leavingTheEndAsksToRespawnAtOnceWhetherOrNotTheCreditsWouldShow() throws InterruptedException {
        // Through the exit portal the server takes the player out of the End and waits for this request (#302).
        for (EnterCreditsValue credits : EnterCreditsValue.values()) {
            List<Packet> sent = new ArrayList<>();
            TestPlayer p = TestPlayer.offline("MscTester", new FlatWorld(), null, sent);
            p.receive(login("minecraft:the_end"));
            p.receive(teleport(0.5, 1, 0.5));
            p.useWorld("w");
            Script.Step walk = Script.parse("goto 40.5,1,0.5");
            Script.Step wait = Script.parse("wait 100");
            p.begin(walk);
            sent.clear();
            p.receive(new ClientboundGameEventPacket(GameEvent.WIN_GAME, credits));
            assertThat(sent).as("%s", credits).containsExactly(RESPAWN);
            assertThat(walk.resultNow()).isEqualTo("stopped: left the End through the exit portal");
            p.begin(wait);
            for (int i = 0; i < 40; i++) {
                p.tick();
            }
            assertThat(sent).as("in no world: no moves, no second request").containsExactly(RESPAWN);
            assertThat(wait.resultNow()).as("a step not aimed at a place goes on").isNull();
            p.receive(new ClientboundRespawnPacket(spawn("minecraft:overworld"), false, false));
            p.receive(teleport(8.5, 1, 8.5));
            p.tick();
            assertThat(sent).contains(ServerboundPlayerLoadedPacket.INSTANCE)
                    .hasAtLeastOneElementOfType(ServerboundMovePlayerPosRotPacket.class);
            p.await(wait, java.time.Duration.ZERO);
            assertThat(p.run(List.of(), "w")).startsWith("  [left the End] through the exit portal"
                    + (credits == EnterCreditsValue.FIRST_TIME ? ", credits skipped" : "") + "\n"
                    + "  [changed world] minecraft:overworld\nMscTester at 8.50,1.00,8.50");
        }
    }

    @Test
    void creditsOutsideTheEndHoldMovesOnlyUntilTheWaitWhenNoRespawnComes() throws InterruptedException {
        // Paper's showWinScreen and Minestom's WIN_GAME keep the player where it is and ignore the respawn request:
        // the player plays on after the wait instead of freezing (#319).
        List<Packet> sent = new ArrayList<>();
        TestPlayer p = Players.at(new FlatWorld(), null, 0.5, 1, 0.5, sent);
        Script.Step walk = Script.parse("goto 40.5,1,0.5");
        p.begin(walk);
        p.receive(new ClientboundGameEventPacket(GameEvent.WIN_GAME, EnterCreditsValue.FIRST_TIME));
        assertThat(walk.resultNow()).as("not in the End: the walk goes on").isNull();
        assertThat(p.life()).isEqualTo(Life.State.CREDITS);
        sent.clear();
        for (int i = 1; i < Life.CREDITS_WAIT; i++) {
            p.tick();
        }
        assertThat(sent).as("held while the server may still respawn it").isEmpty();
        p.await(walk, java.time.Duration.ZERO);
        assertThat(Players.drive(p, Script.parse("forward 10"), 400)).matches("moved [1-9][.0-9]* blocks");
        assertThat(p.life()).isEqualTo(Life.State.ALIVE);
        assertThat(sent).hasAtLeastOneElementOfType(ServerboundMovePlayerPosRotPacket.class).doesNotContain(RESPAWN);
        assertThat(p.run(List.of(), "w")).startsWith("""
                  [credits] the server sent the win screen, credits skipped
                  [credits closed] no respawn came; playing on where the player is
                """);
    }

    @Test
    void theKillMessageAloneIsADeath() {
        // The vanilla client takes the kill message as its death, so a server may send no health 0 before it.
        List<Packet> sent = new ArrayList<>();
        TestPlayer p = Players.at(new FlatWorld(), null, 0.5, 1, 0.5, sent);
        Script.Step walk = Script.parse("goto 40.5,1,0.5");
        p.begin(walk);
        p.receive(new ClientboundPlayerCombatKillPacket(99, net.kyori.adventure.text.Component.text("not me")));
        assertThat(p.dead()).isFalse();
        p.receive(new ClientboundPlayerCombatKillPacket(0, net.kyori.adventure.text.Component.text("fell")));
        assertThat(p.dead()).isTrue();
        assertThat(walk.resultNow()).isEqualTo("stopped: died");
        assertThat(respawnTick(p, sent)).isEqualTo(Life.RESPAWN_DELAY);
        p.receive(new ClientboundSetHealthPacket(0, 20, 5)); // the health that follows is the same death
        assertThat(sent).containsOnlyOnce(RESPAWN);
    }

    @Test
    void withNoDeathScreenTheDeadRespawnOnTheNextTick() {
        // Table: what the server says about the death screen, at login then by game event, and when the dead ask.
        record Row(boolean screenAtLogin, RespawnScreenValue event, int tick) {
        }
        for (Row row : List.of(new Row(true, null, Life.RESPAWN_DELAY), new Row(false, null, 1),
                new Row(true, RespawnScreenValue.IMMEDIATE_RESPAWN, 1),
                new Row(false, RespawnScreenValue.ENABLE_RESPAWN_SCREEN, Life.RESPAWN_DELAY))) {
            List<Packet> sent = new ArrayList<>();
            TestPlayer p = TestPlayer.offline("MscTester", new FlatWorld(), null, sent);
            p.receive(login("minecraft:overworld").withEnableRespawnScreen(row.screenAtLogin()));
            p.receive(teleport(0.5, 1, 0.5));
            p.useWorld("w");
            if (row.event() != null) {
                p.receive(new ClientboundGameEventPacket(GameEvent.IMMEDIATE_RESPAWN, row.event()));
            }
            p.receive(new ClientboundSetHealthPacket(0, 20, 5));
            assertThat(respawnTick(p, sent)).as("%s", row).isEqualTo(row.tick());
        }
    }

    /** The tick on which the dead player asks to respawn, within 40; -1 when it does not. */
    private static int respawnTick(TestPlayer p, List<Packet> sent) {
        for (int i = 1; i <= 40; i++) {
            p.tick();
            if (sent.contains(RESPAWN)) {
                return i;
            }
        }
        return -1;
    }

    @Test
    void tellsTheServerItLoadedAfterEveryRespawn() {
        // Until the client says it loaded, a server ignores its moves and the player cannot die, even by /kill;
        // Paper restarts that wait on a world change too (#253).
        List<Packet> sent = new ArrayList<>();
        TestPlayer p = Players.at(new FlatWorld(), null, 0.5, 1, 0.5, sent);
        assertThat(sent).containsOnlyOnce(ServerboundPlayerLoadedPacket.INSTANCE);
        sent.clear();
        p.receive(teleport(5.5, 1, 0.5));
        assertThat(sent).doesNotContain(ServerboundPlayerLoadedPacket.INSTANCE);
        p.receive(new ClientboundRespawnPacket(spawn("minecraft:the_nether"), false, false));
        p.receive(teleport(0.5, 100, 0.5));
        assertThat(sent).containsOnlyOnce(ServerboundPlayerLoadedPacket.INSTANCE);
        sent.clear();
        p.receive(new ClientboundSetHealthPacket(0, 20, 5));
        p.receive(new ClientboundRespawnPacket(spawn("minecraft:overworld"), false, false));
        p.receive(teleport(9.5, -60, -9.5));
        assertThat(sent).containsOnlyOnce(ServerboundPlayerLoadedPacket.INSTANCE);
    }

    @Test
    void eventsBetweenCallsKeepOnlyTheNewest()throws InterruptedException {
        TestPlayer p = Players.at(new FlatWorld(), null, 0.5, 1, 0.5);
        for (int i = 0; i < 100_000; i++) {
            p.event("[actionbar] tick " + i);
        }
        assertThat(p.pendingEvents()).isEqualTo(TestPlayer.MAX_EVENTS);
        String out = p.run(List.of(), "w");
        assertThat(out).startsWith("  [actionbar] tick " + (100_000 - TestPlayer.MAX_EVENTS) + "\n")
                .contains("  (" + (100_000 - 40) + " more)\n");
    }

    @Test
    void followsThePlayerIntoAnotherWorld() throws InterruptedException {
        FlatWorld blocks = new FlatWorld();
        List<String> planned = new ArrayList<>();
        TestPlayer p = Players.at(blocks, (world, from, to, notes) -> {
            planned.add(world);
            return List.of(new int[] {0, 1, 0, 'w'}, new int[] {1, 1, 0, 'w'});
        }, 0.5, 1, 0.5);
        p.receive(login("minecraft:overworld"));
        p.receive(new ClientboundRespawnPacket(spawn("minecraft:the_nether"), false, false));
        p.receive(teleport(0.5, 1, 0.5));
        assertThat(p.run(List.of(), "w")).startsWith("  [changed world] minecraft:the_nether\n")
                .doesNotContain("[respawned]");
        assertThat(Players.drive(p, Script.parse("jump"), 100)).startsWith("rose");
        assertThat(blocks.regions.getLast().world()).isEqualTo("w_nether");
        assertThat(Players.drive(p, Script.parse("walk 1,1,0"), 100)).startsWith("reached");
        assertThat(planned).containsExactly("w_nether");
        p.receive(new ClientboundRespawnPacket(spawn("minecraft:arena"), false, false));
        p.receive(teleport(1.5, 1, 0.5)); // the respawned player moves once the server places it
        p.useWorld("w");
        assertThat(Players.drive(p, Script.parse("jump"), 100)).startsWith("rose");
        assertThat(blocks.regions.getLast().world()).isEqualTo("minecraft:arena");
    }

    @Test
    void asksTheLocatorWhichMinestomInstanceThePlayerIsIn() throws InterruptedException {
        // Minestom moves a player between two instances of one dimension with no Respawn and no world border reset:
        // only a position sync; and its instances have names of their own, whatever their dimension.
        FlatWorld blocks = new FlatWorld();
        String[] at = {"lobby"};
        List<String> asked = new ArrayList<>();
        TestPlayer p = TestPlayer.offline("MscTester", blocks, null, (player, pos) -> {
            asked.add(player + " " + pos.x() + "," + pos.y() + "," + pos.z());
            return at[0];
        }, new ArrayList<>());
        p.receive(login("minecraft:the_nether"));
        p.receive(teleport(0.5, 1, 0.5));
        p.useWorld("w");
        assertThat(Players.drive(p, Script.parse("jump"), 100)).startsWith("rose");
        assertThat(blocks.regions.getLast().world()).isEqualTo("lobby");
        // A walk under way when the server moves the player stops, and the next action asks again.
        Script.Step walk = Script.parse("goto 40.5,1,0.5");
        p.begin(walk);
        p.tick();
        at[0] = "arena";
        p.receive(teleport(100.5, 1, 0.5));
        p.tick();
        assertThat(walk.resultNow()).startsWith("moved by server");
        assertThat(Players.drive(p, Script.parse("jump"), 100)).startsWith("rose");
        assertThat(blocks.regions.getLast().world()).isEqualTo("arena");
        // A swap to an instance at the same spot sends no teleport at all: each call asks once.
        at[0] = "arena2";
        p.run(List.of(), "w");
        assertThat(Players.drive(p, Script.parse("jump"), 100)).startsWith("rose");
        assertThat(blocks.regions.getLast().world()).isEqualTo("arena2");
        assertThat(asked).containsExactly("MscTester 0,1,0", "MscTester 100,1,0", "MscTester 100,1,0");
    }

    @Test
    void aTeleportKeepsThePlayerFallingWhileTheLocatorAnswers() throws InterruptedException {
        // A plugin teleports the player into the air during a wait: it falls at once, and the locator's answer (here
        // another Minestom instance) arrives without a new step.
        FlatWorld blocks = new FlatWorld();
        java.util.concurrent.CountDownLatch answer = new java.util.concurrent.CountDownLatch(1);
        List<String> asked = java.util.Collections.synchronizedList(new ArrayList<>());
        TestPlayer p = TestPlayer.offline("MscTester", blocks, null, (player, pos) -> {
            asked.add(pos.y() + "");
            if (asked.size() == 1) {
                return "lobby";
            }
            answer.await();
            return "arena";
        }, new ArrayList<>());
        p.receive(login("minecraft:overworld"));
        p.receive(teleport(0.5, 1, 0.5));
        p.useWorld("world");
        Script.Step wait = Script.parse("wait 100");
        p.begin(wait);
        p.tick();
        p.receive(teleport(0.5, 20, 0.5));
        for (int i = 0; i < 40; i++) {
            p.tick();
        }
        assertThat(p.body.y).isEqualTo(1);
        assertThat(p.body.onGround).isTrue();
        assertThat(p.view().world()).isEqualTo("lobby");
        answer.countDown();
        until(() -> p.view().world().equals("arena"));
        assertThat(wait.resultNow()).isNull();
        assertThat(asked).containsExactly("1", "20");
    }

    @Test
    void aRespawnWaitsForTheLocatorAloneThenFalls() throws InterruptedException {
        // A dimension change stops the simulation, as the old world is surely wrong, only until the locator answers.
        FlatWorld blocks = new FlatWorld();
        TestPlayer p = TestPlayer.offline("MscTester", blocks, null,
                (player, pos) -> pos.y() > 5 ? "nether_arena" : "world", new ArrayList<>());
        p.receive(login("minecraft:overworld"));
        p.receive(teleport(0.5, 1, 0.5));
        p.useWorld("world");
        Script.Step wait = Script.parse("wait 100");
        p.begin(wait);
        p.receive(new ClientboundRespawnPacket(spawn("minecraft:the_nether"), false, false));
        assertThat(p.view()).isNull();
        p.receive(teleport(0.5, 10, 0.5));
        until(() -> p.view() != null);
        assertThat(p.view().world()).isEqualTo("nether_arena");
        for (int i = 0; i < 40; i++) {
            p.tick();
        }
        assertThat(p.body.y).isEqualTo(1);
        assertThat(blocks.regions.getLast().world()).isEqualTo("nether_arena");
        assertThat(wait.resultNow()).isNull();
    }

    /** Wait up to five seconds for an answer from the locator's thread. */
    private static void until(java.util.function.BooleanSupplier done) throws InterruptedException {
        long end = System.nanoTime() + 5_000_000_000L;
        while (!done.getAsBoolean() && System.nanoTime() < end) {
            Thread.sleep(1);
        }
        assertThat(done.getAsBoolean()).isTrue();
    }

    @Test
    void aWorldBorderAloneIsNoWorldChange() {
        // Paper sends one for a per-player border, with the player staying where it is.
        FlatWorld blocks = new FlatWorld();
        List<String> asked = new ArrayList<>();
        TestPlayer p = TestPlayer.offline("MscTester", blocks, null, (player, pos) -> {
            asked.add(player);
            return "world";
        }, new ArrayList<>());
        p.receive(login("minecraft:overworld"));
        p.receive(teleport(0.5, 1, 0.5));
        p.useWorld("world");
        Script.Step walk = Script.parse("goto 40.5,1,0.5");
        p.begin(walk);
        p.tick();
        p.receive(new ClientboundInitializeBorderPacket(0, 0, 6e7, 6e7, 0, 29_999_984, 5, 15));
        p.tick();
        assertThat(walk.resultNow()).isNull();
        assertThat(p.view()).isNotNull();
        assertThat(asked).hasSize(1);
    }

    @Test
    void goesByTheDimensionWhenTheLocatorFindsThePlayerNowhere() {
        FlatWorld blocks = new FlatWorld();
        TestPlayer p = TestPlayer.offline("MscTester", blocks, null, (player, pos) -> null, new ArrayList<>());
        p.receive(login("minecraft:the_nether"));
        p.receive(teleport(0.5, 1, 0.5));
        p.useWorld("w");
        assertThat(Players.drive(p, Script.parse("jump"), 100)).startsWith("rose");
        assertThat(blocks.regions.getLast().world()).isEqualTo("w_nether");
    }

    static ClientboundLoginPacket login(String world) {
        return new ClientboundLoginPacket(7, false, new Key[] {Key.key(world)}, 20, 10, 10, false, true, false,
                spawn(world), false, false);
    }

    static PlayerSpawnInfo spawn(String world) {
        return new PlayerSpawnInfo(0, Key.key(world), 0, GameMode.SURVIVAL, GameMode.SURVIVAL, false, false, null, 0, 63);
    }

    @Test
    void aPackNeedsPackMetaAtTheZipRoot() throws IOException {
        assertThat(TestPlayer.hasPackMeta(zip("pack.mcmeta"))).isTrue();
        assertThat(TestPlayer.hasPackMeta(zip("mypack/pack.mcmeta"))).isFalse();
        assertThat(TestPlayer.hasPackMeta("not a zip".getBytes(java.nio.charset.StandardCharsets.UTF_8))).isFalse();
    }

    @Test
    void aPackDownloadThatStallsFailsInsteadOfHanging() throws Exception {
        try (io.github.imnotstable.msc.process.StallingHttpServer server =
                     new io.github.imnotstable.msc.process.StallingHttpServer(100_000, 10, java.time.Duration.ZERO)) {
            org.assertj.core.api.Assertions.assertThatThrownBy(() -> TestPlayer.checkPack(server.url("/pack.zip"),
                    null, java.time.Duration.ofMillis(500)))
                    .hasMessageStartingWith("download from 127.0.0.1 stalled");
        }
    }

    @Test
    void aPackBehindARedirectLoadsLikeOnAClient() throws Exception {
        byte[] pack = zip("pack.mcmeta");
        com.sun.net.httpserver.HttpServer server = com.sun.net.httpserver.HttpServer.create(
                new java.net.InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/release/pack.zip", x -> {
            x.getResponseHeaders().add("Location", "/cdn/pack.zip");
            x.sendResponseHeaders(302, -1);
            x.close();
        });
        server.createContext("/cdn/pack.zip", x -> {
            x.sendResponseHeaders(200, pack.length);
            x.getResponseBody().write(pack);
            x.close();
        });
        server.start();
        try {
            String url = "http://127.0.0.1:" + server.getAddress().getPort() + "/release/pack.zip";
            TestPlayer.PackCheck check = TestPlayer.checkPack(url, null);
            assertThat(check.ok()).isTrue();
            assertThat(check.result()).startsWith("HTTP 200, " + pack.length + " bytes");
        } finally {
            server.stop(0);
        }
    }

    private static byte[] zip(String name) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZipOutputStream out = new ZipOutputStream(bytes)) {
            out.putNextEntry(new ZipEntry(name));
            out.write('{');
            out.closeEntry();
        }
        return bytes.toByteArray();
    }

    @Test
    void timeLineGivesCallLengthFirstScreensAfterJoinAndDeaths() throws InterruptedException {
        TestPlayer p = Players.at(new FlatWorld(), null, 0.5, 1, 0.5);
        long[] now = {1_000_000_000L};
        p.clock = () -> now[0];
        p.receive(login("minecraft:overworld"));
        p.receive(new ClientboundSetTimePacket(5_000, Map.of()));
        now[0] += 400_000_000L;
        p.receive(new org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.title.ClientboundSetTitleTextPacket(
                net.kyori.adventure.text.Component.text("Arena")));
        now[0] += 50_000_000_000L;
        p.receive(new ClientboundPlayerCombatKillPacket(7, net.kyori.adventure.text.Component.text("fell")));
        now[0] += 2_000_000_000L;
        p.receive(new ClientboundSetTimePacket(6_048, Map.of()));
        assertThat(p.timeLine(1_000_000_000L, 5_000, true)).isEqualTo("\ntime: 52.4 s wall-clock, 1048 server ticks "
                + "in this call; after join: title 0.4 s (\"Arena\"); deaths at 50.4 s");
        // The next call: the join is told once, the deaths were the last call's, a call with no steps says nothing.
        assertThat(p.run(List.of(), "w")).doesNotContain("time:");
        assertThat(p.timeLine(now[0], 6_048, true)).isEqualTo("\ntime: 0.0 s wall-clock, 0 server ticks in this call");
    }

    @Test
    void timeLineSaysTheTicksAreUnknownWhenWorldAgeStallsBeyondTwoSeconds() {
        TestPlayer p = Players.at(new FlatWorld(), null, 0.5, 1, 0.5);
        long[] now = {0};
        p.clock = () -> now[0];
        p.receive(new ClientboundSetTimePacket(5_000, Map.of()));
        for (int i = 0; i < 40; i++) {
            p.tick();
        }
        now[0] = 2_000_000_000L;
        assertThat(p.timeLine(0L, 5_000, true)).isEqualTo("\ntime: 2.0 s wall-clock, 0 server ticks in this call");

        now[0] = 3_000_000_000L;
        p.receive(new ClientboundSetTimePacket(5_000, Map.of()));
        assertThat(p.timeLine(0L, 5_000, true)).isEqualTo(
                "\ntime: 3.0 s wall-clock, server ticks unknown (the server's time updates did not advance) in this call");
    }

    @Test
    void timeLineSaysTheTicksAreUnknownWithoutAWorldTimePacket() {
        TestPlayer p = Players.at(new FlatWorld(), null, 0.5, 1, 0.5);
        p.clock = () -> 0L;
        String unknown = "\ntime: 0.0 s wall-clock, server ticks unknown (no world-time packet came before the call) "
                + "in this call";
        assertThat(p.timeLine(0L, -1, true)).isEqualTo(unknown);
        p.receive(new ClientboundSetTimePacket(40, Map.of())); // the first one came during the call: still no start
        assertThat(p.timeLine(0L, -1, true)).isEqualTo(unknown);
    }

    @Test
    void timeLinePrefersTheServersTicksWhenAvailable() {
        TestPlayer p = Players.at(new FlatWorld(), null, 0.5, 1, 0.5);
        p.clock = () -> 0L;
        assertThat(p.timeLine(0L, -1, true, 600)).isEqualTo(
                "\ntime: 0.0 s wall-clock, 600 server ticks (from the server) in this call");
        p.receive(new ClientboundSetTimePacket(5_040, Map.of()));
        assertThat(p.timeLine(0L, 5_000, true, 600)).isEqualTo(
                "\ntime: 0.0 s wall-clock, 600 server ticks (from the server) in this call");
        assertThat(p.timeLine(0L, 5_000, true, -1)).isEqualTo("\ntime: 0.0 s wall-clock, 40 server ticks in this call");
        assertThat(p.timeLine(0L, -1, true, -1)).contains("server ticks unknown");
    }

    @Test
    void timeLineUsesServerTicksWhenPacketsDidNotAdvanceDuringAShortTurn() {
        TestPlayer p = Players.at(new FlatWorld(), null, 0.5, 1, 0.5);
        p.clock = () -> 300_000_000L;
        p.receive(new ClientboundSetTimePacket(5_000, Map.of()));
        assertThat(p.timeLine(0L, 5_000, true, 6)).isEqualTo(
                "\ntime: 0.3 s wall-clock, 6 server ticks (from the server) in this call");
    }

    @Test
    void inventoryRightAfterAJoinWaitsForTheKit() throws InterruptedException {
        TestPlayer p = Players.at(new FlatWorld(), null, 0.5, 1, 0.5);
        p.receive(login("minecraft:overworld"));
        p.receive(teleport(0.5, 1, 0.5));
        Script.Step inventory = Script.parse("inventory");
        p.begin(inventory);
        for (int i = 0; i < 3; i++) {
            p.tick();
        }
        assertThat(inventory.resultNow()).as("inventory reported before the join kit came").isNull();
        ItemStack[] kit = new ItemStack[46];
        kit[36] = new ItemStack(1, 1);
        p.receive(new ClientboundContainerSetContentPacket(0, 1, kit, null));
        p.tick();
        assertThat(inventory.resultNow()).contains("hotbar: 1 stone");
    }

    @Test
    void inventoryAfterAJoinWithNoContentsSaysNoneSent() throws InterruptedException {
        TestPlayer p = Players.at(new FlatWorld(), null, 0.5, 1, 0.5);
        p.receive(login("minecraft:overworld"));
        p.receive(teleport(0.5, 1, 0.5));
        assertThat(Players.drive(p, Script.parse("inventory"), 40))
                .contains("inventory: none sent yet (20 ticks after join)");
    }

    @Test
    void healthIsReportedOnlyOnceTheServerSentIt() throws InterruptedException {
        TestPlayer p = Players.at(new FlatWorld(), null, 0.5, 1, 0.5);
        assertThat(p.status()).contains("health not sent yet");
        p.receive(new ClientboundSetHealthPacket(15, 20, 5));
        assertThat(p.status()).contains("health 15.0, food 20");
        assertThat(p.run(List.of(), "w")).as("the starting health is not damage").doesNotContain("[damage]");
        p.receive(new ClientboundSetHealthPacket(-1, 20, 5));
        assertThat(p.status()).contains("health -1.0 (below 0: the server sent it)");
    }

    @Test
    void aViewHoldsTheTrackedEntitiesNearTheEyeButNotThePlayer() {
        TestPlayer p = Players.at(new FlatWorld(), null, 0.5, 1, 0.5); // entity id 0 until a login says otherwise
        p.receive(new ClientboundAddEntityPacket(0, java.util.UUID.randomUUID(), EntityType.PLAYER, 0.5, 1, 0.5, 0, 0, 0));
        p.receive(new ClientboundAddEntityPacket(7, java.util.UUID.randomUUID(), EntityType.ZOMBIE, 0.5, 1, 10.5, 0, 0, 0));
        p.receive(new ClientboundAddEntityPacket(8, java.util.UUID.randomUUID(), EntityType.COW, 60.5, 1, 0.5, 0, 0, 0));
        assertThat(p.screen().entities()).containsExactly(new Screen.Entity("zombie", null, 0.5, 1, 10.5));
    }
}
