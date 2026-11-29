package io.github.imnotstable.msc.core;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.imnotstable.msc.core.server.MachineEula;
import io.github.imnotstable.msc.process.ServerPropertiesFile;
import io.github.imnotstable.msc.templates.Templates;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipFile;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * ADR 0091 against local fakes: what server_export writes for Docker and Pterodactyl, what it leaves behind, and its
 * refusals. A real run of both exports on omen is in the ADR.
 */
class ServerExportTest {
    private static FakeDownloads downloads;

    @TempDir
    Path dir;

    @BeforeAll
    static void serve() throws IOException {
        downloads = FakeDownloads.start();
    }

    @AfterAll
    static void stop() {
        downloads.close();
    }

    private CoreHarness harness(String name) throws Exception {
        Path home = dir.resolve("home");
        return new CoreHarness(Files.createDirectories(dir.resolve(name)), c -> downloads.apply(c)
                .withProxySecret(home.resolve(".msc/velocity.secret")).withMachineEula(MachineEula.forHome(home)));
    }

    /** A Paper server with an own plugin, one installed from Modrinth (recorded), the agent and a world. */
    private static void paperServer(Path run) throws IOException {
        Files.writeString(run.resolve("plugins/MyGame.jar"), "own");
        Files.writeString(run.resolve("plugins/msc-agent-paper.jar"), "agent");
        Files.writeString(run.resolve("plugins/Chunky-1.5.jar"), "chunky");
        Files.writeString(run.resolve(".msc-plugins"), "modrinth:chunky Chunky-1.5.jar\n");
        Files.createDirectories(run.resolve("world/region"));
        Files.writeString(run.resolve("world/level.dat"), "level");
        Files.createDirectories(run.resolve("logs"));
        Files.writeString(run.resolve("logs/latest.log"), "log");
        ServerPropertiesFile.set(run.resolve(ServerPropertiesFile.NAME), java.util.Map.of("server-ip", "127.0.0.1",
                "online-mode", "false", "resource-pack", "http://127.0.0.1:8123/pack.zip"));
    }

    @Test
    void dockerShipsTheServerWithUpdatesAndBackups() throws Exception {
        try (CoreHarness h = harness("paper")) {
            h.ok("server_setup", "platform", "paper");
            Path run = dir.resolve("paper/run");
            paperServer(run);
            String out = h.ok("server_export");
            assertThat(out).startsWith("exported paper for Docker Compose into export/docker")
                    .contains("plugins copied: MyGame.jar").contains("kept up to date by the image: chunky")
                    .contains("backups: itzg/mc-backup every").contains("the world (world) stays behind")
                    .contains("resource-pack pointed at MSC's local pack host");
            Path ex = dir.resolve("paper/export/docker");
            assertThat(ex.resolve("docker-compose.yml")).content().contains("image: itzg/minecraft-server:java25")
                    .contains("TYPE: PAPER\n      VERSION: \"" + FakeDownloads.MINECRAFT + "\"")
                    .contains("MODRINTH_PROJECTS: \"chunky\"").contains("EULA: \"${EULA:-FALSE}\"")
                    .contains("  mc-backups:\n    image: itzg/mc-backup");
            assertThat(ex.resolve(".env")).content().contains("EULA=FALSE\n").containsPattern("RCON_PASSWORD=[0-9a-f]{32}");
            assertThat(names(ex.resolve("data/plugins"))).containsExactly("MyGame.jar");
            assertThat(ex.resolve("data/world")).doesNotExist();
            assertThat(ex.resolve("data/logs")).doesNotExist();
            assertThat(ex.resolve("data/paper.jar")).doesNotExist();
            assertThat(ServerPropertiesFile.read(ex.resolve("data/" + ServerPropertiesFile.NAME)))
                    .containsEntry("online-mode", "true").containsEntry("server-ip", "")
                    .containsEntry("resource-pack", "");
            // A folder with files is never written into.
            assertThat(h.error("server_export")).contains("is not empty: export into a new folder (dir=)");
            // The world on request: only with the server stopped, which it is here.
            h.ok("server_export", "dir", "export/with-world", "world", true);
            assertThat(dir.resolve("paper/export/with-world/data/world/level.dat")).hasContent("level");
        }
    }

    @Test
    void testBotsAreDroppedAndLeftoversListedNotChanged() throws Exception {
        try (CoreHarness h = harness("leftovers")) {
            h.ok("server_setup", "platform", "paper");
            Path run = dir.resolve("leftovers/run");
            paperServer(run);
            // The names player_test joined as: MscTester and Ann are bots, Mscott is a real player.
            Files.createDirectories(dir.resolve("leftovers/.msc"));
            Files.writeString(dir.resolve("leftovers/.msc/test-bots.txt"), "MscTester\nAnn\n");
            Files.writeString(run.resolve("ops.json"),
                    "[{\"name\":\"MscTester\",\"level\":4},{\"name\":\"Ann\"},{\"name\":\"Mscott\"}]");
            Files.writeString(run.resolve("whitelist.json"), "[{\"name\":\"MscTester\"}]");
            // The 26.x layout, as a real Paper 26.3 world has it: saved data per dimension, namespaced snake_case
            // gamerules with booleans as bytes, forced chunks as chunk tickets.
            Path overworld = Files.createDirectories(run.resolve("world/dimensions/minecraft/overworld/data/minecraft"));
            Path nether = Files.createDirectories(run.resolve("world/dimensions/minecraft/the_nether/data/minecraft"));
            nbt(overworld.resolve("game_rules.dat"), Map.of("data", Map.of("minecraft:advance_time", (byte) 0,
                    "minecraft:pvp", (byte) 1, "minecraft:random_tick_speed", 3, "minecraft:max_entity_cramming", 8,
                    "somemod:custom", (byte) 0)));
            nbt(nether.resolve("game_rules.dat"), Map.of("data", Map.of("minecraft:keep_inventory", (byte) 1)));
            // Vanilla, Fabric and NeoForge keep one file for the whole server.
            nbt(Files.createDirectories(run.resolve("world/data/minecraft")).resolve("game_rules.dat"),
                    Map.of("data", Map.of("minecraft:spawn_mobs", (byte) 0)));
            Map<String, Object> forced = Map.of("type", "minecraft:forced", "chunk_pos", new int[] {0, 0},
                    "level", 31, "ticks_left", Long.MIN_VALUE);
            Map<String, Object> other = Map.of("type", "minecraft:portal", "chunk_pos", new int[] {1, 0},
                    "level", 31, "ticks_left", 300L);
            nbt(overworld.resolve("chunk_tickets.dat"), Map.of("data", Map.of("tickets",
                    List.of(forced, forced, other))));
            nbt(nether.resolve("chunk_tickets.dat"), Map.of("data", Map.of("tickets", List.of(forced))));
            String out = h.ok("server_export");
            assertThat(out).contains("test bots dropped from ops.json: MscTester, Ann")
                    .contains("test bots dropped from whitelist.json: MscTester")
                    .contains("gamerule advance_time is false in world (default true): server_command \"gamerule "
                            + "advance_time true\"")
                    .contains("server_command \"gamerule max_entity_cramming 24\"")
                    .contains("server_command \"gamerule spawn_mobs true\"")
                    .contains("gamerule keep_inventory is true in world (minecraft:the_nether) (default false): "
                            + "server_command \"execute in minecraft:the_nether run gamerule keep_inventory false\"")
                    .doesNotContain("gamerule pvp").doesNotContain("random_tick_speed").doesNotContain("custom")
                    .contains("2 forceloaded chunk(s) in world: server_command \"forceload remove all\"")
                    .contains("1 forceloaded chunk(s) in world (minecraft:the_nether): server_command \"execute in "
                            + "minecraft:the_nether run forceload remove all\"");
            Path ex = dir.resolve("leftovers/export/docker/data");
            assertThat(ex.resolve("ops.json")).content().contains("Mscott").doesNotContain("MscTester")
                    .doesNotContain("Ann");
            assertThat(ex.resolve("whitelist.json")).content().isEqualTo("[]");
            // Listed, not changed: the dev server's files keep them.
            assertThat(run.resolve("ops.json")).content().contains("MscTester");
        }
    }

    /** Writes a gzipped NBT file of the tags the world files hold. */
    private static void nbt(Path file, Map<String, Object> root) throws IOException {
        try (java.io.DataOutputStream out = new java.io.DataOutputStream(new java.util.zip.GZIPOutputStream(
                Files.newOutputStream(file)))) {
            out.writeByte(10);
            out.writeUTF("");
            compound(out, root);
        }
    }

    private static int tag(Object v) {
        return switch (v) {
            case Byte b -> 1;
            case Integer i -> 3;
            case Long l -> 4;
            case String s -> 8;
            case List<?> l -> 9;
            case int[] i -> 11;
            default -> 10;
        };
    }

    private static void compound(java.io.DataOutputStream out, Map<?, ?> map) throws IOException {
        for (Map.Entry<?, ?> e : map.entrySet()) {
            out.writeByte(tag(e.getValue()));
            out.writeUTF((String) e.getKey());
            payload(out, e.getValue());
        }
        out.writeByte(0);
    }

    private static void payload(java.io.DataOutputStream out, Object v) throws IOException {
        switch (v) {
            case Byte b -> out.writeByte(b);
            case Integer i -> out.writeInt(i);
            case Long l -> out.writeLong(l);
            case String s -> out.writeUTF(s);
            case List<?> l -> {
                out.writeByte(l.isEmpty() ? 0 : tag(l.getFirst()));
                out.writeInt(l.size());
                for (Object x : l) {
                    payload(out, x);
                }
            }
            case int[] a -> {
                out.writeInt(a.length);
                for (int x : a) {
                    out.writeInt(x);
                }
            }
            default -> compound(out, (Map<?, ?>) v);
        }
    }

    @Test
    void pterodactylGetsAnEggAndTheFiles() throws Exception {
        try (CoreHarness h = harness("ptero")) {
            h.ok("server_setup", "platform", "paper");
            paperServer(dir.resolve("ptero/run"));
            assertThat(h.ok("server_export", "target", "pterodactyl")).contains("egg-paper.json")
                    .contains("plugins in the zip: Chunky-1.5.jar, MyGame.jar");
            Path ex = dir.resolve("ptero/export/pterodactyl");
            JsonObject egg = JsonParser.parseString(Files.readString(ex.resolve("egg-paper.json"))).getAsJsonObject();
            assertThat(egg.getAsJsonObject("meta").get("version").getAsString()).isEqualTo("PTDL_v2");
            assertThat(egg.get("startup").getAsString()).endsWith("-jar {{SERVER_JARFILE}} nogui");
            assertThat(egg.getAsJsonObject("scripts").getAsJsonObject("installation").get("script").getAsString())
                    .contains("https://fill.papermc.io/v3/projects/paper/versions/${VERSION}/builds/latest");
            assertThat(egg.getAsJsonArray("variables").get(0).getAsJsonObject().get("default_value").getAsString())
                    .isEqualTo(FakeDownloads.MINECRAFT);
            assertThat(egg.getAsJsonObject("config").get("stop").getAsString()).isEqualTo("stop");
            try (ZipFile zip = new ZipFile(ex.resolve("server-files.zip").toFile())) {
                assertThat(zip.getEntry("plugins/MyGame.jar")).isNotNull();
                assertThat(zip.getEntry("plugins/msc-agent-paper.jar")).isNull();
                assertThat(zip.getEntry("server.properties")).isNotNull();
            }
        }
    }

    /** ADR 0102: the mod loaders install in a JDK image with the dev server's loader version; Minestom ships its jar. */
    @Test
    void everyServerPlatformGetsAnEgg() throws Exception {
        record Case(String platform, String jar, String script, String loader) {
        }
        for (Case c : List.of(
                new Case("neoforge", "server.jar", "--install-server . --server-jar", "neoforgeVersion"),
                new Case("forge", "forge-server.jar", "cp \"forge-${LOADER_VERSION}-shim.jar\"", "forgeVersion"),
                new Case("quilt", "quilt-server-launch.jar", "install server ${VERSION} ${LOADER_VERSION}",
                        "quiltLoaderVersion"))) {
            try (CoreHarness h = harness("egg-" + c.platform())) {
                h.ok("server_setup", "platform", c.platform());
                assertThat(h.ok("server_export", "target", "pterodactyl")).contains("egg-" + c.platform() + ".json")
                        .contains("with loader " + Templates.versions().get(c.loader()));
                JsonObject egg = JsonParser.parseString(Files.readString(dir.resolve("egg-" + c.platform()
                        + "/export/pterodactyl/egg-" + c.platform() + ".json"))).getAsJsonObject();
                JsonObject install = egg.getAsJsonObject("scripts").getAsJsonObject("installation");
                assertThat(install.get("container").getAsString()).isEqualTo("eclipse-temurin:25-jdk");
                assertThat(install.get("script").getAsString()).contains(c.script()).contains("apt-get install");
                List<String> vars = new ArrayList<>();
                egg.getAsJsonArray("variables").forEach(v -> vars.add(v.getAsJsonObject().get("env_variable")
                        .getAsString() + "=" + v.getAsJsonObject().get("default_value").getAsString()));
                assertThat(vars).contains("LOADER_VERSION=" + Templates.versions().get(c.loader()),
                        "SERVER_JARFILE=" + c.jar());
                assertThat(egg.get("features").toString()).contains("eula");
            }
        }
        try (CoreHarness h = harness("egg-minestom")) {
            h.ok("server_setup", "platform", "minestom");
            Files.writeString(dir.resolve("egg-minestom/run/server.jar"), "jar");
            assertThat(h.ok("server_export", "target", "pterodactyl")).contains("the project's jar in server-files.zip")
                    .contains("SERVER_IP and SERVER_PORT");
            Path ex = dir.resolve("egg-minestom/export/pterodactyl");
            JsonObject egg = JsonParser.parseString(Files.readString(ex.resolve("egg-minestom.json"))).getAsJsonObject();
            assertThat(egg.get("startup").getAsString()).endsWith("-jar {{SERVER_JARFILE}}");
            assertThat(egg.getAsJsonObject("config").get("startup").getAsString()).contains("Minestom listening on ");
            try (ZipFile zip = new ZipFile(ex.resolve("server-files.zip").toFile())) {
                assertThat(zip.getEntry("server.jar")).isNotNull();
            }
        }
    }

    @Test
    void aProxyNetworkIsOneComposeProject() throws Exception {
        try (CoreHarness h = harness("net")) {
            h.ok("server_setup", "platform", "velocity", "servers", "lobby\ngame", "acceptEula", true);
            assertThat(h.ok("server_export")).contains("servers/")
                    .contains("the proxy reaches them as <name>:25565");
            Path ex = dir.resolve("net/export/docker");
            assertThat(ex.resolve("docker-compose.yml")).content().contains("  proxy:\n    image: itzg/mc-proxy:java25")
                    .contains("      TYPE: VELOCITY\n").contains("  lobby:\n    image: itzg/minecraft-server:java25")
                    .contains("      - ./servers/game/data:/data\n").contains("  game-backups:\n")
                    .contains("\"25577:25577\"");
            assertThat(ex.resolve("data/velocity.toml")).content().contains("bind = \"0.0.0.0:25577\"")
                    .contains("lobby = \"lobby:25565\"").contains("game = \"game:25565\"");
            assertThat(ServerPropertiesFile.read(ex.resolve("servers/game/data/" + ServerPropertiesFile.NAME)))
                    .containsEntry("online-mode", "false").containsEntry("server-port", "25565");
            assertThat(h.error("server_export", "target", "pterodactyl", "dir", "export/p"))
                    .contains("a proxy network is several servers");
        }
    }

    @Test
    void refusalsChangeNothing() throws Exception {
        try (CoreHarness h = harness("refuse")) {
            assertThat(h.error("server_export", "target", "kubernetes"))
                    .isEqualTo("error: target must be docker or pterodactyl, not \"kubernetes\"");
            assertThat(dir.resolve("refuse/export")).doesNotExist();
        }
    }

    private static List<String> names(Path folder) throws IOException {
        List<String> out = new ArrayList<>();
        try (var s = Files.list(folder)) {
            s.filter(Files::isRegularFile).forEach(p -> out.add(p.getFileName().toString()));
        }
        return out;
    }
}
