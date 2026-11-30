package io.github.imnotstable.msc.core.e2e;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.core.e2e.McpStdioClient.Result;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;

/**
 * A real Minestom server driven end to end through the installed core over MCP stdio, the way Claude Code drives it:
 * scaffold minestom-server, dev_cycle (Gradle build, deploy, start), build_batch, world_slice, world_summary,
 * world_render, player_test (a real client joins), world_entities, an unchanged dev_cycle (no restart), an edit and a dev_cycle (restart), server_logs and
 * server_stop, then stdin closes and the core exits. Minestom has no EULA, so CI can run it. Run with {@code ./gradlew :msc-core:e2eTest}.
 */
@Tag("e2e")
class MinestomEndToEndTest {
    private static final Duration SHORT = Duration.ofSeconds(60);
    /** dev_cycle runs the scaffolded project's own Gradle wrapper: a cold runner downloads Gradle and Minestom. */
    private static final Duration BUILD = Duration.ofMinutes(15);

    private final List<String> transcript = new ArrayList<>();

    @Test
    void scaffoldsBuildsRunsBuildsInAndPlaysAMinestomGame(@TempDir Path workspace) throws Exception {
        drive(workspace, this::run);
    }

    /**
     * PR #145: player_test fresh=true on a real Minestom server. Off by default (a live check, not a CI one): run with
     * {@code ./gradlew :msc-core:e2eTest -Pmsc.e2e.fresh=true --tests '*MinestomEndToEndTest.fresh*'}.
     */
    @Test
    @EnabledIfSystemProperty(named = "msc.e2e.fresh", matches = "true")
    void freshRejoinsTwiceWithOnlyTheJoinKitAtSpawn(@TempDir Path workspace) throws Exception {
        drive(workspace, this::fresh);
    }

    /**
     * ADR 0152: player_test view on a real Minestom server with a sidebar, a boss bar and a title. Off by default (a
     * live check): {@code ./gradlew :msc-core:e2eTest -Pmsc.e2e.view=true --tests '*MinestomEndToEndTest.view*'}.
     * The first image is copied to build/e2e/view.png.
     */
    @Test
    @EnabledIfSystemProperty(named = "msc.e2e.view", matches = "true")
    void viewRendersTwoSpotsWithSidebarAndBossBar(@TempDir Path workspace) throws Exception {
        drive(workspace, this::view);
    }

    /**
     * Proposal 43: inventory as the first action after a join lists the join kit, and a death by a zombie reads as the
     * client shows it when MSC_CLIENT_JAR names the user's client jar. Off by default (a live check):
     * {@code ./gradlew :msc-core:e2eTest -Pmsc.e2e.joinDeath=true --tests '*MinestomEndToEndTest.joinKit*'}.
     */
    @Test
    @EnabledIfSystemProperty(named = "msc.e2e.joinDeath", matches = "true")
    void joinKitAndZombieDeathReadAsThePlayerSeesThem(@TempDir Path workspace) throws Exception {
        drive(workspace, this::joinDeath);
    }

    private interface Body {
        void run(McpStdioClient core, Path workspace) throws Exception;
    }

    private void drive(Path workspace, Body body) throws Exception {
        Path install = Path.of(System.getProperty("msc.e2e.install", "")).toAbsolutePath();
        assertThat(install.resolve("lib")).as("installDist output (set msc.e2e.install)").isDirectory();
        Path stderr = workspace.resolve("core-stderr.log");
        Path java = Path.of(System.getProperty("java.home"), "bin", "java");
        ProcessBuilder pb = new ProcessBuilder(java.toString(), "-cp",
                install.resolve("lib") + File.separator + "*", "io.github.imnotstable.msc.core.Main")
                .directory(workspace.toFile())
                .redirectError(stderr.toFile());
        Map<String, String> env = pb.environment();
        env.put("MSC_WORKSPACE", workspace.toString());
        env.put("MSC_JAVA", java.toString());
        try (McpStdioClient core = new McpStdioClient(pb.start())) {
            try {
                body.run(core, workspace);
                // Closing stdin ends the session; the core stops cleanly.
                assertThat(core.closeAndWait(SHORT)).as("core exit code").isZero();
            } catch (Throwable t) {
                writeReport(stderr);
                // The last tool results here; all of them are in build/e2e/transcript.txt.
                List<String> last = transcript.subList(Math.max(0, transcript.size() - 3), transcript.size());
                throw new AssertionError(t.getMessage() + "\n--- last tool results ---\n" + String.join("\n", last)
                        + "\n--- core stderr (tail) ---\n" + tail(stderr, 30), t);
            }
        }
        writeReport(stderr);
    }

    /** Every tool result, as an AI would have seen it, and the core's stderr to build/e2e/ (a CI artifact). */
    private void writeReport(Path stderr) throws IOException {
        String dir = System.getProperty("msc.e2e.report");
        if (dir == null) {
            return;
        }
        Path out = Files.createDirectories(Path.of(dir));
        Files.writeString(out.resolve("transcript.txt"), String.join("\n\n", transcript) + "\n");
        if (Files.exists(stderr)) {
            Files.copy(stderr, out.resolve("core-stderr.log"), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private void run(McpStdioClient core, Path workspace) throws Exception {
        core.initialize();

        ok(core, "project_scaffold", SHORT, "name", "E2eGame", "dir", "game", "template", "minestom-server");
        assertThat(ok(core, "server_setup", SHORT, "platform", "minestom").text()).contains("no EULA step");

        // Build, deploy and start: the server reports ready with the agent connected.
        assertThat(ok(core, "dev_cycle", BUILD, "project", "game").text())
                .contains("build ok").contains("server ready").contains("agent connected");

        // Build in the world the template made (superflat, grass at y=-61).
        Result batch = ok(core, "build_batch", SHORT, "steps", """
                fill 4,-60,4 8,-58,8 stone_bricks hollow
                set 6,-57,6 glowstone
                cylinder 14,-60,6 r=2 h=3 oak_planks""");
        assertThat(batch.text()).containsPattern("e\\d+");

        assertThat(ok(core, "world_slice", SHORT, "region", "4,-60,4 8,-58,8").text())
                .contains("stone_bricks");
        assertThat(ok(core, "world_slice", SHORT, "region", "6,-57,6 6,-57,6").text()).contains("glowstone");
        ok(core, "world_summary", SHORT, "region", "0,-64,0 20,-50,20");

        Result render = ok(core, "world_render", SHORT, "region", "0,-62,0 20,-55,20", "size", 128);
        assertThat(render.images()).as("world_render returns one PNG").hasSize(1);

        // A real client joins, moves and looks around; it stays until leave.
        Result played = ok(core, "player_test", Duration.ofMinutes(2), "actions",
                new String[] {"tp 0.5,-60,0.5", "wait 10", "goto 2,-60,2", "say hello from e2e", "entities"},
                "name", "MscE2e", "leave", false);
        assertThat(played.text()).contains("joined as MscE2e");
        // server_export drops exactly the names player_test recorded (ADR 0136).
        assertThat(workspace.resolve(".msc/test-bots.txt")).content().isEqualTo("MscE2e\n");

        assertThat(ok(core, "world_entities", SHORT, "region", "-16,-64,-16 16,-40,16").text()).contains("MscE2e");
        // #626: the joined player's gamemode goes to a server with no gamemode command, and the result says so,
        // naming the bot it is about (ADR 0142: player_test can drive several).
        assertThat(ok(core, "player_test", SHORT, "actions", new String[] {"wait 5"}, "name", "MscE2e",
                "gamemode", "creative", "leave", true).text())
                .startsWith("MscE2e: game mode left to the server: it has no gamemode command\n");

        // Nothing changed: the same jar, so the server keeps running.
        assertThat(ok(core, "dev_cycle", BUILD, "project", "game").text()).contains("jar unchanged")
                .doesNotContain("server ready");

        // The edit-test loop a second time: an edit, a rebuild and a restart. The bare template keeps no world, so the
        // restarted server has a fresh one.
        Path main = workspace.resolve("game/src/main/java/com/example/e2egame/E2eGameServer.java");
        Files.writeString(main, Files.readString(main).replace("        server.start(",
                "        System.out.println(\"e2e edit loaded\");\n        server.start("));
        // The restart drops the build, and the result names it (ADR 0150).
        assertThat(ok(core, "dev_cycle", BUILD, "project", "game").text()).contains("server ready")
                .contains("Minestom keeps no world: the ");
        assertThat(ok(core, "world_slice", SHORT, "region", "6,-57,6 6,-57,6").text()).doesNotContain("glowstone");

        // The server's own output, as the AI reads it; the edit's line is in it.
        assertThat(ok(core, "server_logs", SHORT, "mode", "tail", "lines", 20, "all", true).text()).contains("e2e edit loaded");
        assertThat(ok(core, "server_stop", SHORT).text()).contains("stopped");
    }

    /** A game whose join handler gives a compass; "zombie" in chat has a zombie kill the player. */
    private void joinDeath(McpStdioClient core, Path workspace) throws Exception {
        core.initialize();
        ok(core, "project_scaffold", SHORT, "name", "E2eDeath", "dir", "game", "template", "minestom-server");
        ok(core, "server_setup", SHORT, "platform", "minestom");
        Path main = workspace.resolve("game/src/main/java/com/example/e2edeath/E2eDeathServer.java");
        Files.writeString(main, Files.readString(main).replace("        // Minecraft Server Creator's agent", """
                        var events = MinecraftServer.getGlobalEventHandler();
                        events.addListener(net.minestom.server.event.player.PlayerSpawnEvent.class, e -> {
                            if (e.isFirstSpawn()) {
                                e.getPlayer().getInventory().addItemStack(net.minestom.server.item.ItemStack.of(
                                        net.minestom.server.item.Material.COMPASS));
                            }
                        });
                        events.addListener(net.minestom.server.event.player.PlayerChatEvent.class, e -> {
                            if (e.getRawMessage().equals("zombie")) {
                                var player = e.getPlayer();
                                var zombie = new net.minestom.server.entity.EntityCreature(
                                        net.minestom.server.entity.EntityType.ZOMBIE);
                                zombie.setInstance(player.getInstance(), player.getPosition().add(2, 0, 0));
                                player.damage(new net.minestom.server.entity.damage.EntityDamage(zombie, 1000));
                            }
                        });

                        // Minecraft Server Creator's agent"""));
        assertThat(ok(core, "dev_cycle", BUILD, "project", "game").text()).contains("server ready");
        String played = ok(core, "player_test", Duration.ofMinutes(2), "actions",
                new String[] {"inventory", "say zombie", "wait 40"}, "name", "MscDeath", "leave", false).text();
        // Minestom sends the kill message a tick after the health that ended the wait: the next call reports it.
        played += ok(core, "player_test", Duration.ofMinutes(2), "actions", new String[] {"wait 20"},
                "name", "MscDeath").text();
        assertThat(played).as("inventory as the first action should list the join kit").contains("compass")
                .contains("[death] ");
        if (System.getenv("MSC_CLIENT_JAR") != null) {
            // Minestom's own Damage.buildDeathMessage passes only the player's name, one argument short of the
            // template: the client then shows the template unchanged, and so does the report.
            assertThat(played).as("the death message as the client shows it from the client jar's language file")
                    .contains("[chat] %1$s was slain by %2$s").doesNotContain("death.attack.mob");
        }
        assertThat(ok(core, "server_stop", SHORT).text()).contains("stopped");
    }

    /**
     * A game whose join handler gives a compass and logs join and quit with the UUID; "loot" in chat adds a diamond.
     * Two fresh runs in a row: each rejoins, the old player's quit is logged before the new join, the inventory is the
     * join kit alone and the bot stands at the spawn line.
     */
    private void fresh(McpStdioClient core, Path workspace) throws Exception {
        core.initialize();
        ok(core, "project_scaffold", SHORT, "name", "E2eFresh", "dir", "game", "template", "minestom-server");
        ok(core, "server_setup", SHORT, "platform", "minestom");
        Path main = workspace.resolve("game/src/main/java/com/example/e2efresh/E2eFreshServer.java");
        Files.writeString(main, Files.readString(main).replace("        // Minecraft Server Creator's agent", """
                        var events = MinecraftServer.getGlobalEventHandler();
                        events.addListener(net.minestom.server.event.player.PlayerSpawnEvent.class, e -> {
                            if (e.isFirstSpawn()) {
                                e.getPlayer().getInventory().addItemStack(net.minestom.server.item.ItemStack.of(
                                        net.minestom.server.item.Material.COMPASS));
                                System.out.println("e2e join " + e.getPlayer().getUsername() + " " + e.getPlayer().getUuid());
                            }
                        });
                        events.addListener(net.minestom.server.event.player.PlayerDisconnectEvent.class, e ->
                                System.out.println("e2e quit " + e.getPlayer().getUsername() + " " + e.getPlayer().getUuid()));
                        events.addListener(net.minestom.server.event.player.PlayerChatEvent.class, e -> {
                            if (e.getRawMessage().equals("loot")) {
                                e.getPlayer().getInventory().addItemStack(net.minestom.server.item.ItemStack.of(
                                        net.minestom.server.item.Material.DIAMOND));
                            }
                        });

                        // Minecraft Server Creator's agent"""));
        assertThat(ok(core, "dev_cycle", BUILD, "project", "game").text()).contains("server ready");
        ok(core, "msc_status", SHORT, "objectives", new String[] {"spawn: 3,-60,3", "kit: item compass"});

        String first = ok(core, "player_test", Duration.ofMinutes(2), "actions",
                new String[] {"say loot", "wait 60", "inventory"}, "name", "MscFresh", "leave", false).text();
        assertThat(first).contains("diamond").contains("compass");
        for (int round = 1; round <= 2; round++) {
            String again = ok(core, "player_test", Duration.ofMinutes(2), "actions",
                    new String[] {"wait 40", "inventory"}, "name", "MscFresh", "fresh", true, "leave", false).text();
            assertThat(again).as("round " + round).contains("fresh: rejoined MscFresh").contains("at spawn 3,-60,3")
                    .contains("compass").doesNotContain("diamond");
        }
        String log = ok(core, "server_logs", SHORT, "mode", "tail", "lines", 200, "all", true).text();
        List<String> lines = log.lines().filter(l -> l.contains("e2e join ") || l.contains("e2e quit ")).toList();
        transcript.add("> join/quit order\n" + String.join("\n", lines));
        // Three joins (first, two fresh) and two quits between them: join, quit, join, quit, join.
        assertThat(lines).hasSize(5);
        for (int i = 0; i < lines.size(); i++) {
            assertThat(lines.get(i)).as("line " + i).contains(i % 2 == 0 ? "e2e join MscFresh " : "e2e quit MscFresh ");
        }
        assertThat(ok(core, "server_stop", SHORT).text()).contains("stopped");
    }

    private void view(McpStdioClient core, Path workspace) throws Exception {
        core.initialize();
        ok(core, "project_scaffold", SHORT, "name", "E2eView", "dir", "game", "template", "minestom-server");
        ok(core, "server_setup", SHORT, "platform", "minestom");
        Path main = workspace.resolve("game/src/main/java/com/example/e2eview/E2eViewServer.java");
        Files.writeString(main, Files.readString(main).replace("        // Minecraft Server Creator's agent", """
                        MinecraftServer.getGlobalEventHandler().addListener(
                                net.minestom.server.event.player.PlayerSpawnEvent.class, e -> {
                                    if (!e.isFirstSpawn()) {
                                        return;
                                    }
                                    var p = e.getPlayer();
                                    var side = new net.minestom.server.scoreboard.Sidebar(
                                            net.kyori.adventure.text.Component.text("E2E Arena"));
                                    side.createLine(new net.minestom.server.scoreboard.Sidebar.ScoreboardLine(
                                            "kills", net.kyori.adventure.text.Component.text("Kills: 3"), 2));
                                    side.createLine(new net.minestom.server.scoreboard.Sidebar.ScoreboardLine(
                                            "time", net.kyori.adventure.text.Component.text("Time: 1:20"), 1));
                                    side.addViewer(p);
                                    p.showBossBar(net.kyori.adventure.bossbar.BossBar.bossBar(
                                            net.kyori.adventure.text.Component.text("Wave 2"), 0.6f,
                                            net.kyori.adventure.bossbar.BossBar.Color.RED,
                                            net.kyori.adventure.bossbar.BossBar.Overlay.PROGRESS));
                                    p.sendActionBar(net.kyori.adventure.text.Component.text("Score 10"));
                                    // In front of the view's look 45 (towards -x, +z): a zombie and a named villager.
                                    var at = p.getPosition();
                                    new net.minestom.server.entity.Entity(net.minestom.server.entity.EntityType.ZOMBIE)
                                            .setInstance(p.getInstance(), at.add(-4, 0, 5));
                                    var shop = new net.minestom.server.entity.Entity(
                                            net.minestom.server.entity.EntityType.VILLAGER);
                                    shop.setCustomName(net.kyori.adventure.text.Component.text("Shopkeeper"));
                                    shop.setCustomNameVisible(true);
                                    shop.setInstance(p.getInstance(), at.add(-7, 0, 4));
                                });

                        // Minecraft Server Creator's agent"""));
        assertThat(ok(core, "dev_cycle", BUILD, "project", "game").text()).contains("server ready");
        Result seen = ok(core, "player_test", Duration.ofMinutes(2), "actions",
                new String[] {"wait 20", "look 45 15", "view", "forward 12", "view"}, "name", "MscView", "leave", true);
        assertThat(seen.images()).hasSize(2).doesNotHaveDuplicates().allSatisfy(png -> assertThat(png).isNotEmpty());
        assertThat(seen.text()).containsSubsequence("view 1 (step 3,", "view 2 (step 5,")
                .contains("512x288, blocks as at this step; sidebar 2 lines, 1 boss bar")
                .contains("approximate client screen: entities this client saw at each view step")
                .contains("forward 12: moved")
                .doesNotContain("forward 12: moved 0.00 blocks")
                .contains("\nmarkers: ").contains("zombie").contains("villager \"Shopkeeper\"")
                .contains("saved: ");
        String saved = seen.text().lines().filter(l -> l.startsWith("saved: ")).findFirst().orElseThrow()
                .substring("saved: ".length()).strip();
        String report = System.getProperty("msc.e2e.report");
        if (report != null) {
            Files.copy(Path.of(saved), Files.createDirectories(Path.of(report)).resolve("view.png"),
                    StandardCopyOption.REPLACE_EXISTING);
        }
        assertThat(ok(core, "server_stop", SHORT).text()).contains("stopped");
    }

    private Result ok(McpStdioClient core, String tool, Duration timeout, Object... args) throws Exception {
        Result r = core.call(tool, timeout, args);
        transcript.add("> " + tool + (r.error() ? " (error)" : "") + "\n" + r.text());
        assertThat(r.error()).as(tool + " failed: " + r.text()).isFalse();
        return r;
    }

    private static String tail(Path file, int lines) {
        try {
            if (!Files.exists(file)) {
                return "(no " + file.getFileName() + ")";
            }
            List<String> all = Files.readAllLines(file, StandardCharsets.UTF_8);
            return String.join("\n", all.subList(Math.max(0, all.size() - lines), all.size()));
        } catch (IOException e) {
            return "(cannot read " + file + ": " + e.getMessage() + ")";
        }
    }
}
