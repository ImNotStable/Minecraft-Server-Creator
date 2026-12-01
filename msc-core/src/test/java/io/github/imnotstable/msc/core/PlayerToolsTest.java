package io.github.imnotstable.msc.core;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.bot.Bot;
import io.github.imnotstable.msc.core.fixture.FakeServerMain;
import io.github.imnotstable.msc.core.tools.PlayerToolsAccess;
import io.github.imnotstable.msc.process.ClosedPort;
import io.github.imnotstable.msc.process.ServerAddress;
import io.github.imnotstable.msc.process.ServerPropertiesFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PlayerToolsTest {
    private static final String OBJECTIVES_NUDGE = "no game objectives declared: msc_status objectives=\"name: check\" "
            + "lets each run and dev_cycle say what a bot has reached (guide=game)";
    @TempDir
    Path workspace;

    @Test
    void savesPassingActionsAsSentAndReplaysEdits() throws Exception {
        Path project = Files.createDirectory(workspace.resolve("arena"));
        Path saved = project.resolve("playtests/lanterns.txt");
        List<String> ran = new ArrayList<>();
        List<String> sent = List.of("  Ann: wait 1  ", "Bob: jump", "Ann: wait 2");
        try (CoreHarness h = new CoreHarness(workspace).withAgent()) {
            PlayerToolsAccess.rejoin(h.core.players(), name -> new PlaytestBot(name, ran));
            assertThat(h.ok("player_test", "project", "arena", "save", "lanterns", "actions", sent))
                    .as("player_test save prints the absolute path of the saved file")
                    .contains("saved: " + saved.toAbsolutePath().normalize().toString().replace('\\', '/') + "\n")
                    .endsWith(OBJECTIVES_NUDGE);
            assertThat(Files.readAllLines(saved)).containsExactlyElementsOf(sent);
            assertThat(ran).containsExactly("Ann: wait 1", "Bob: jump", "Ann: wait 2");

            ran.clear();
            Files.writeString(saved, "Bob: wait 3\nAnn: jump\n");
            assertThat(h.ok("player_test", "project", "arena", "replay", "lanterns", "leave", true))
                    .doesNotContain(OBJECTIVES_NUDGE);
            assertThat(ran).containsExactly("Bob: wait 3", "Ann: jump");
            assertThat(h.core.players().joined()).isFalse();
        }
    }

    @Test
    void savesAndReplaysAttackMissesButRefusesAnUntilThatFails() throws Exception {
        Path saved = workspace.resolve("playtests/waves.txt");
        List<String> actions = List.of("attack zombie", "wait 1");
        try (CoreHarness h = new CoreHarness(workspace).withAgent()) {
            PlayerToolsAccess.rejoin(h.core.players(), name -> new PlaytestBot(name, new ArrayList<>()));
            h.ok("msc_status", "objectives", "spawn greeting: seen title \"Spawn ready\"");
            assertThat(h.ok("player_test", "save", "waves", "actions", actions))
                    .contains("playtests/waves.txt\n", "miss: no zombie within reach", "objectives reached: spawn greeting");
            assertThat(Files.readAllLines(saved)).containsExactlyElementsOf(actions);
            assertThat(h.ok("player_test", "replay", "waves")).contains("replay: 1 miss", "miss: no zombie within reach");
            assertThat(h.ok("player_test", "save", "waves", "actions", List.of("attack zombie", "until title Missing")))
                    .contains("playtest not saved: step 2 \"until title Missing\": not seen in 1200 ticks");
            assertThat(Files.readAllLines(saved)).containsExactlyElementsOf(actions);
        }
    }

    @ParameterizedTest
    @CsvSource(value = {"fell: landed at y=58.0", "timed out after 60s", "error: no block view", "the target left"},
            delimiter = '|')
    void aFailedRunKeepsTheLastPassingFile(String failure) throws Exception {
        Path folder = Files.createDirectory(workspace.resolve("playtests"));
        Path saved = Files.writeString(folder.resolve("lanterns.txt"), "wait 1\n");
        try (CoreHarness h = new CoreHarness(workspace).withAgent()) {
            PlayerToolsAccess.rejoin(h.core.players(), name -> new PlaytestBot(name, new ArrayList<>(), failure));
            assertThat(h.ok("player_test", "save", "lanterns", "actions", List.of("jump", "goto 10,64,3")))
                    .contains("playtest not saved: step 2 \"goto 10,64,3\": " + failure)
                    .doesNotContain(OBJECTIVES_NUDGE);
            assertThat(Files.readAllLines(saved)).containsExactly("wait 1");
            assertThat(h.error("player_test", "save", "new", "actions", List.of("jmup")))
                    .contains("playtest not saved", "unknown action");
            assertThat(folder.resolve("new.txt")).doesNotExist();
        }
    }

    @Test
    void captionsThreeViewsAcrossBotTurns() throws Exception {
        try (CoreHarness h = new CoreHarness(workspace).withAgent()) {
            PlayerToolsAccess.rejoin(h.core.players(), name -> new PlaytestBot(name, new ArrayList<>()));
            Path folder = Files.createDirectory(workspace.resolve("playtests"));
            Files.writeString(folder.resolve("views.txt"), "Ann: wait 1\nAnn: view\nBob: view\nAnn: VIEW\n");
            var result = h.call("player_test", "replay", "views");
            assertThat(result.ok()).as(result.text()).isTrue();
            assertThat(result.images()).hasSize(3);
            assertThat(result.text()).containsSubsequence("approximate client screen",
                    "view 1 (step 2, at 1.5,65.6,3.1, yaw 20)",
                    "view 2 (step 3, at 1.5,65.6,3.1, yaw 20)",
                    "view 3 (step 4, at 2.5,65.6,3.1, yaw 20)")
                    .contains("blocks as at this step").doesNotContain("not returned")
                    .endsWith(OBJECTIVES_NUDGE);
        }
    }

    @Test
    void keepsTheFirstThreeAndLastViewInALongPlaythrough() throws Exception {
        try (CoreHarness h = new CoreHarness(workspace).withAgent()) {
            PlayerToolsAccess.rejoin(h.core.players(), name -> new PlaytestBot(name, new ArrayList<>()));
            var result = h.call("player_test", "actions", List.of("view", "view", "view", "view", "view", "view", "wait 1"));
            assertThat(result.ok()).as(result.text()).isTrue();
            assertThat(result.images()).hasSize(4);
            assertThat(result.text()).containsSubsequence("view 1 (step 1,", "view 2 (step 2,", "view 3 (step 3,",
                    "view 6 (step 6,", "views 4-5 not returned: at most 4 per call")
                    .doesNotContain("view 4 (step", "view 5 (step");
        }
    }

    @Test
    void nudgesOnlyOncePerWorkspaceSession() throws Exception {
        try (CoreHarness h = new CoreHarness(workspace).withAgent()) {
            PlayerToolsAccess.rejoin(h.core.players(), name -> new PlaytestBot(name, new ArrayList<>()));
            assertThat(h.ok("player_test", "actions", List.of("wait 1"))).endsWith(OBJECTIVES_NUDGE);
            assertThat(h.ok("player_test", "actions", List.of("wait 1"))).doesNotContain(OBJECTIVES_NUDGE);
        }
    }

    @Test
    void doesNotNudgeWhenAnObjectiveIsDeclared() throws Exception {
        try (CoreHarness h = new CoreHarness(workspace).withAgent()) {
            PlayerToolsAccess.rejoin(h.core.players(), name -> new PlaytestBot(name, new ArrayList<>()));
            h.ok("msc_status", "objectives", "spawn greeting: seen title \"Spawn ready\"");
            assertThat(h.ok("player_test", "actions", List.of("wait 1")))
                    .contains("objectives reached: spawn greeting").doesNotContain(OBJECTIVES_NUDGE);
        }
    }

    @Test
    void aKickedRunDoesNotConsumeTheNudge() throws Exception {
        try (CoreHarness h = new CoreHarness(workspace).withAgent()) {
            PlayerToolsAccess.rejoin(h.core.players(), name -> new PlaytestBot(name, new ArrayList<>()));
            assertThat(h.error("player_test", "actions", List.of("say kick")))
                    .contains("was kicked").doesNotContain(OBJECTIVES_NUDGE);
            assertThat(h.ok("player_test", "actions", List.of("wait 1"))).endsWith(OBJECTIVES_NUDGE);
        }
    }

    @Test
    void needsARunningServer() throws Exception {
        try (CoreHarness h = new CoreHarness(workspace)) {
            assertThat(h.error("player_test", "actions", List.of("jump"))).contains("server_start");
        }
    }

    @Test
    void checksArgumentsBeforeJoining() throws Exception {
        try (CoreHarness h = new CoreHarness(workspace).withAgent()) {
            assertThat(h.error("player_test", "actions", List.of())).contains("actions is empty");
            assertThat(h.error("player_test", "actions", List.of("jump"), "name", "a b")).contains("3 to 16");
            assertThat(h.error("player_test", "actions", List.of("jump"), "gamemode", "spectator"))
                    .contains("survival, adventure or creative");
        }
    }

    /**
     * #717: every action is read before anything happens. With no player joined, a bad list is refused before the
     * join (nothing answers on the game port, which a join would report); with one joined, before its game mode
     * changes or any action runs.
     */
    @Test
    void aBadActionListJoinsNoOne() throws Exception {
        try (CoreHarness h = new CoreHarness(workspace).withAgent();
             ClosedPort _ = CoreHarness.noGameServer(h.core.config().serverDir())) {
            assertThat(h.error("player_test", "actions", List.of("say hi", "jmup"), "gamemode", "creative"))
                    .startsWith("error: unknown action \"jmup\"");
            assertThat(PlayerToolsAccess.joined(h.core.players())).isFalse();
            List<List<String>> runs = new ArrayList<>();
            PlayerToolsAccess.adopt(h.core.players(), new Bot() {
                @Override
                public String name() {
                    return "MscTester";
                }

                @Override
                public boolean connected() {
                    return true;
                }

                @Override
                public String disconnectReason() {
                    return null;
                }

                @Override
                public String run(List<String> lines, String world) {
                    runs.add(lines);
                    return "ran";
                }

                @Override
                public void close() {
                }
            });
            assertThat(h.error("player_test", "actions", List.of("jump", "slot 12"), "gamemode", "creative"))
                    .isEqualTo("error: slot is 1 to 9: slot 12");
            assertThat(runs).isEmpty();
            synchronized (h.agent) {
                assertThat(h.agent.commands).as("no op, no gamemode").isEmpty();
            }
        }
    }

    @Test
    void leavesTheVersionCheckToTheServerPing() throws Exception {
        // A 26.2 server (Minestom) is no longer refused up front: the test player pings it and picks its client.
        try (CoreHarness h = new CoreHarness(workspace).withAgent();
             ClosedPort closed = CoreHarness.noGameServer(h.core.config().serverDir())) {
            h.agent.minecraft = "26.2";
            assertThat(h.error("player_test", "actions", List.of("jump")))
                    .contains("no Minecraft server answers at 127.0.0.1:" + closed.port());
        }
    }

    @Test
    void joinsTheAnnouncedMinestomPortWithoutPropertiesAndReportsAnUnseenJoin() throws Exception {
        try (CoreHarness h = harnessWithRunningServer()) {
            assertThat(h.core.config().serverDir().resolve(ServerPropertiesFile.NAME)).doesNotExist();
            h.core.server().log().add("Minestom listening on 0.0.0.0:25566");
            List<ServerAddress> dialed = new ArrayList<>();
            PlayerToolsAccess.gameConnection(h.core.players(), (name, address) -> {
                dialed.add(address);
                return new PlaytestBot(name, new ArrayList<>());
            });

            String out = h.ok("player_test", "join", List.of("Alice", "Bobby"));

            assertThat(dialed).containsExactly(new ServerAddress("127.0.0.1", 25566),
                    new ServerAddress("127.0.0.1", 25566));
            assertThat(out.lines().filter(line -> line.contains("its agent saw no join"))).containsExactly(
                    "the server on port 25566 is not this project's dev server (its agent saw no join): "
                            + "stop the other server or check the port");
        }
    }

    @Test
    void usesThePaperAnnouncementThenFallsBackToPropertiesAfterRestart() throws Exception {
        try (CoreHarness h = harnessWithRunningServer();
             ClosedPort configured = CoreHarness.noGameServer(h.core.config().serverDir());
             ClosedPort announced = ClosedPort.reserve()) {
            var server = h.core.server();
            server.log().add("[12:00:01 INFO]: Starting Minecraft server on *:" + announced.port());
            assertThat(h.error("player_test", "actions", List.of("jump")))
                    .contains("no Minecraft server answers at 127.0.0.1:" + announced.port());

            assertThat(server.stop(Duration.ofSeconds(15))).isTrue();
            long readyBefore = h.core.hub().readyCount();
            assertThat(server.start(Duration.ofSeconds(30)).ready()).isTrue();
            assertThat(h.core.hub().awaitReady(readyBefore, Duration.ofSeconds(5))).isTrue();
            assertThat(h.error("player_test", "actions", List.of("jump")))
                    .contains("no Minecraft server answers at 127.0.0.1:" + configured.port());
        }
    }

    private CoreHarness harnessWithRunningServer() throws Exception {
        CoreHarness h = new CoreHarness(workspace, c -> c.withServerCommand(List.of(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", System.getProperty("java.class.path"), FakeServerMain.class.getName())));
        try {
            assertThat(h.core.server().start(Duration.ofSeconds(30)).ready()).isTrue();
            h.core.hub().require();
            return h;
        } catch (Exception | AssertionError e) {
            h.close();
            throw e;
        }
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            // #448: a wildcard server-ip was dialled as is, which Windows refuses; it means loopback, as for RCON.
            "server-ip=0.0.0.0|no Minecraft server answers at 127.0.0.1:{port}",
            "server-ip=|no Minecraft server answers at 127.0.0.1:{port}",
            // #448: a port the server cannot parse is its default 25565, not "error: internal: NumberFormatException".
            "server-port=abc|no Minecraft server answers at 127.0.0.1:25565",
            "server-port=70000|server-port=70000 in server.properties is not a port from 1 to 65535",
            "server-port=0|server-port=0 in server.properties is not a port from 1 to 65535",
            "motd=\\uZZZZ|cannot read server.properties"})
    void joinsWhereTheServerTakesPlayers(String line, String expected) throws Exception {
        try (CoreHarness h = new CoreHarness(workspace).withAgent();
             ClosedPort closed = CoreHarness.noGameServer(h.core.config().serverDir());
             ClosedPort _ = expected.contains(":25565") ? CoreHarness.holdDefaultPort(25565) : null) {
            Path props = h.core.config().serverDir().resolve(ServerPropertiesFile.NAME);
            // Appended after the held port, so a later server-port wins as it does for the server.
            Files.writeString(props, line + "\n", StandardOpenOption.APPEND);
            String error = h.error("player_test", "actions", List.of("jump"));
            assertThat(error).startsWith("error: ").doesNotContain("internal", "\n")
                    .contains(expected.replace("{port}", Integer.toString(closed.port())));
        }
    }
}
