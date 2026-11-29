package io.github.imnotstable.msc.bench.check;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.bench.run.Workspaces;
import io.github.imnotstable.msc.process.rcon.RconClient;
import io.github.imnotstable.msc.templates.TemplateVariables;
import io.github.imnotstable.msc.templates.Templates;
import java.io.IOException;
import java.net.ServerSocket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;

/**
 * The player check against a real scaffolded Minestom game (proposal 34): the game's own MSC agent answers the check's
 * world reads, the test player is stopped by a 3-high wall that flat ground would not have, and the game's console
 * commands, game mode and op level still work with the agent awake. Off by default, since it builds a whole game with
 * Gradle and starts its server: {@code ./gradlew :msc-bench:test -Pmsc.bench.e2e=true --tests '*GameAgentE2eTest'}.
 */
@EnabledIfSystemProperty(named = "msc.bench.e2e", matches = "true")
class GameAgentE2eTest {

    /**
     * A one-room test of the check, not a game to ship: spawn at x 0, a 3-high stone wall across the way at x 4, and a
     * round won by reaching x 10. The game sets adventure mode and op level 4 on join, and reads its console itself as
     * the game brief asks, so the agent's own console reader runs beside it.
     */
    private static String arena(int port) {
        return """
                package bench.arena;

                import io.github.imnotstable.msc.agent.minestom.MscAgent;
                import java.io.BufferedReader;
                import java.io.IOException;
                import java.io.InputStreamReader;
                import java.nio.charset.StandardCharsets;
                import java.util.Map;
                import java.util.concurrent.ConcurrentHashMap;
                import net.minestom.server.MinecraftServer;
                import net.minestom.server.command.builder.Command;
                import net.minestom.server.command.builder.arguments.ArgumentType;
                import net.minestom.server.coordinate.Pos;
                import net.minestom.server.entity.GameMode;
                import net.minestom.server.entity.Player;
                import net.minestom.server.event.player.AsyncPlayerConfigurationEvent;
                import net.minestom.server.event.player.PlayerDisconnectEvent;
                import net.minestom.server.event.player.PlayerMoveEvent;
                import net.minestom.server.event.player.PlayerSpawnEvent;
                import net.minestom.server.instance.InstanceContainer;
                import net.minestom.server.instance.LightingChunk;
                import net.minestom.server.instance.block.Block;

                public final class ArenaServer {
                    private static final Map<String, String> STATE = new ConcurrentHashMap<>();

                    private ArenaServer() {
                    }

                    public static void main(String[] args) {
                        MinecraftServer server = MinecraftServer.init();
                        InstanceContainer world = MinecraftServer.getInstanceManager().createInstanceContainer();
                        world.setChunkSupplier(LightingChunk::new);
                        world.setGenerator(unit -> unit.modifier().fillHeight(-64, -60, Block.GRASS_BLOCK));
                        world.loadChunk(0, -1).join();
                        world.loadChunk(0, 0).join();
                        for (int z = -6; z <= 6; z++) {
                            for (int y = -60; y <= -58; y++) {
                                world.setBlock(4, y, z, Block.STONE);
                            }
                            world.setBlock(10, -61, z, Block.GOLD_BLOCK);
                        }
                        var events = MinecraftServer.getGlobalEventHandler();
                        events.addListener(AsyncPlayerConfigurationEvent.class, e -> {
                            e.setSpawningInstance(world);
                            e.getPlayer().setRespawnPoint(new Pos(0.5, -60, 0.5));
                        });
                        events.addListener(PlayerSpawnEvent.class, e -> {
                            Player p = e.getPlayer();
                            p.setGameMode(GameMode.ADVENTURE);
                            p.setPermissionLevel(4);
                            STATE.put(p.getUsername(), "playing");
                        });
                        events.addListener(PlayerDisconnectEvent.class, e -> System.out.printf(
                                "%%s left at x %%.2f%%n", e.getPlayer().getUsername(), e.getPlayer().getPosition().x()));
                        events.addListener(PlayerMoveEvent.class, e -> {
                            if (e.getNewPosition().x() >= 10) {
                                STATE.replace(e.getPlayer().getUsername(), "playing", "won");
                            }
                        });

                        Command game = new Command("game");
                        var what = ArgumentType.Word("what").from("state", "status");
                        var name = ArgumentType.Word("player");
                        game.addSyntax((sender, c) -> {
                            String n = c.get(name);
                            if (c.get(what).equals("state")) {
                                sender.sendMessage(n + ": " + STATE.getOrDefault(n, "unknown"));
                                return;
                            }
                            Player p = MinecraftServer.getConnectionManager().getOnlinePlayerByUsername(n);
                            sender.sendMessage(p == null ? n + ": offline"
                                    : n + ": mode " + p.getGameMode() + ", op " + p.getPermissionLevel());
                        }, what, name);
                        MinecraftServer.getCommandManager().register(game);

                        MscAgent.name(world, "world");
                        MscAgent.start();

                        Thread console = new Thread(ArenaServer::console, "arena-console");
                        console.setDaemon(true);
                        console.start();
                        server.start("127.0.0.1", %d);
                        System.out.println("Arena ready");
                    }

                    private static void console() {
                        var commands = MinecraftServer.getCommandManager();
                        try (var in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
                            for (String line; (line = in.readLine()) != null; ) {
                                if (line.strip().equals("stop")) {
                                    MinecraftServer.stopCleanly();
                                    return;
                                }
                                String command = line.strip();
                                MinecraftServer.getSchedulerManager().scheduleNextTick(
                                        () -> commands.execute(commands.getConsoleSender(), command));
                            }
                        } catch (IOException e) {
                            System.err.println("console closed: " + e.getMessage());
                        }
                    }
                }
                """.formatted(port);
    }

    @Test
    void theTestPlayerSeesTheRealWallThroughTheGamesAgent(@TempDir Path workspace) throws Exception {
        int port;
        try (ServerSocket free = new ServerSocket(0)) {
            port = free.getLocalPort();
        }
        Templates.scaffold("minestom-server", workspace, TemplateVariables.of("Arena").withPackageName("bench.arena")
                .withVersion(Workspaces.SCAFFOLD_VERSION).withServerPort(port));
        Files.writeString(workspace.resolve("src/main/java/bench/arena/ArenaServer.java"), arena(port));
        build(workspace);
        String java = ProcessHandle.current().info().command().orElse("java");
        PlayerCheck check = new PlayerCheck("wall e2e", "build/libs/arena-" + Workspaces.SCAFFOLD_VERSION + ".jar",
                List.of(java, "-Xmx512M", "-jar", "server.jar"), Integer.toString(port), "Steve",
                // Straight at the goal, jumping at the wall: a 3-high wall stops it, flat ground would not.
                List.of("goto 12.5,0.5 jump", "wait 20", "/game status Steve", "wait 20"), null,
                List.of("game state Steve"),
                Pattern.compile("Arena ready"),
                List.of(Pattern.compile("blocked: no progress"), Pattern.compile("(?m)Steve: playing\\s*$"),
                        Pattern.compile("Steve: mode ADVENTURE, op 4")),
                240);
        CheckResult result = check.run(new CheckContext() {
            @Override
            public Path workspace() {
                return workspace;
            }

            @Override
            public Map<String, String> placeholders() {
                return Map.of();
            }

            @Override
            public RconClient rcon() {
                throw new UnsupportedOperationException();
            }
        });
        String console = Files.readString(workspace.resolve(PlayerCheck.SERVER_DIR).resolve("console.log"));
        System.out.println("e2e: " + result);
        console.lines().filter(l -> l.contains("Steve") || l.contains("msc-agent") || l.contains("Arena ready"))
                .limit(12).forEach(l -> System.out.println("e2e console: " + l));

        assertThat(result.detail()).endsWith("blocks: agent");
        assertThat(result.passed()).as(result.detail()).isTrue();
    }

    /** Builds the game's jar with the project's own wrapper. shortcut: sh, so Linux or macOS only; omen runs it. */
    private static void build(Path workspace) throws IOException, InterruptedException {
        Path log = workspace.resolve("build.log");
        Process gradle = new ProcessBuilder("sh", "gradlew", "shadowJar", "--quiet",
                "--no-daemon")
                .directory(workspace.toFile()).redirectErrorStream(true).redirectOutput(log.toFile()).start();
        boolean done = gradle.waitFor(15, TimeUnit.MINUTES);
        String out = Files.readString(log);
        assertThat(done && gradle.exitValue() == 0).as("game build failed: %s",
                out.substring(Math.max(0, out.length() - 3000))).isTrue();
    }
}
