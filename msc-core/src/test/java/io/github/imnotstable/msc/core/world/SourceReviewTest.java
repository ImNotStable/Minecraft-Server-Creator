package io.github.imnotstable.msc.core.world;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SourceReviewTest {
    @TempDir
    Path dir;

    private List<SourceReview.Finding> scan(String source) throws IOException {
        Path file = dir.resolve("src/main/java/demo/Main.java");
        Files.createDirectories(file.getParent());
        Files.writeString(file, source);
        return SourceReview.scan(dir);
    }

    private static String paper(String body) {
        return "package demo; import org.bukkit.*; import java.util.*; public class Main extends JavaPlugin {\n" + body + "\n}";
    }

    private static List<String> checks(List<SourceReview.Finding> found) {
        return found.stream().map(SourceReview.Finding::check).toList();
    }

    @Test
    void sleepInAnEventHandlerIsFlaggedWithItsFix() throws IOException {
        var found = scan(paper("@EventHandler public void onJoin(PlayerJoinEvent e) {\n Thread.sleep(500);\n }"));
        assertThat(checks(found)).containsExactly("blocking");
        assertThat(found.get(0).where()).isEqualTo("demo/Main.java:3");
        assertThat(found.get(0).fix()).contains("runTaskAsynchronously");
    }

    @Test
    void blockingCallOffTheMainThreadIsNotFlagged() throws IOException {
        assertThat(scan(paper("@EventHandler public void onJoin(PlayerJoinEvent e) {\n"
                + " Bukkit.getScheduler().runTaskAsynchronously(this, () -> { Thread.sleep(5); Files.readString(null); });\n }"))).isEmpty();
        assertThat(scan(paper("void load() { Files.readString(null); }"))).isEmpty();
    }

    @Test
    void blockingInASyncRepeatingTaskIsFlagged() throws IOException {
        assertThat(checks(scan(paper("void start() { getServer().getScheduler().runTaskTimer(this, () -> {\n"
                + " new URL(\"x\").openStream(); }, 0, 20); }")))).containsExactly("blocking");
    }

    @Test
    void sleepInACommentOrStringIsIgnored() throws IOException {
        assertThat(scan(paper("@EventHandler public void onJoin(PlayerJoinEvent e) {\n // Thread.sleep(5)\n log(\"Thread.sleep(5)\"); }"))).isEmpty();
    }

    @Test
    void fabricTickEventWithHttpIsFlagged() throws IOException {
        var found = scan("package demo; import net.fabricmc.api.*; class M { void init() {\n"
                + " ServerTickEvents.END_SERVER_TICK.register(server -> {\n  HttpRequest.newBuilder(); });\n } }");
        assertThat(checks(found)).containsExactly("blocking");
        assertThat(found.get(0).fix()).contains("server.execute");
    }

    @Test
    void minestomListenerWithSleepIsFlagged() throws IOException {
        var found = scan("package demo; import net.minestom.server.*; class M { void init() {\n"
                + " handler.addListener(PlayerChatEvent.class, event -> {\n  Thread.sleep(10); });\n } }");
        assertThat(checks(found)).containsExactly("blocking");
        assertThat(found.get(0).fix()).contains("virtual thread");
    }

    @Test
    void listenerRegisteredOnEveryJoinIsFlagged() throws IOException {
        var found = scan(paper("@EventHandler public void onJoin(PlayerJoinEvent e) {\n getServer().getPluginManager().registerEvents(new Other(), this); }"));
        assertThat(checks(found)).containsExactly("listener-leak");
        assertThat(found.get(0).fix()).contains("once at startup");
    }

    @Test
    void listenerRegisteredAtStartupOrOnAPlayerNodeIsFine() throws IOException {
        assertThat(scan(paper("public void onEnable() { getServer().getPluginManager().registerEvents(new Other(), this); }"))).isEmpty();
        assertThat(scan("package demo; import net.minestom.server.*; class M { void init() {\n"
                + " global.addListener(PlayerSpawnEvent.class, event -> {\n  event.getPlayer().eventNode().addListener(PlayerChatEvent.class, c -> {}); });\n } }")).isEmpty();
    }

    @Test
    void minestomGlobalListenerOnSpawnIsFlagged() throws IOException {
        assertThat(checks(scan("package demo; import net.minestom.server.*; class M { void init() {\n"
                + " MinecraftServer.getGlobalEventHandler().addListener(PlayerSpawnEvent.class, event -> {\n"
                + "  MinecraftServer.getGlobalEventHandler().addListener(PlayerChatEvent.class, c -> {}); });\n } }")))
                .containsExactly("listener-leak");
    }

    @Test
    void repeatingTaskStartedOnEveryJoinIsFlagged() throws IOException {
        var found = scan(paper("@EventHandler public void onJoin(PlayerJoinEvent e) {\n new BukkitRunnable() { public void run() {} }.runTaskTimer(this, 0, 20); }"));
        assertThat(checks(found)).containsExactly("task-leak");
    }

    @Test
    void repeatingTaskInOnEnableIsLeftToThePlatform() throws IOException {
        assertThat(scan(paper("public void onEnable() { getServer().getScheduler().runTaskTimer(this, () -> {}, 0, 20); }"))).isEmpty();
    }

    @Test
    void executorNeverShutDownIsFlaggedAndShutDownIsNot() throws IOException {
        assertThat(checks(scan(paper("ScheduledExecutorService pool = Executors.newScheduledThreadPool(1);"))))
                .containsExactly("task-leak");
        assertThat(scan(paper("ScheduledExecutorService pool = Executors.newScheduledThreadPool(1);\n public void onDisable() { pool.shutdownNow(); }"))).isEmpty();
    }

    @Test
    void worldChangingCommandWithoutPermissionIsFlagged() throws IOException {
        var found = scan(paper("public boolean onCommand(CommandSender s, Command c, String l, String[] a) {\n"
                + " ((Player) s).getWorld().getBlockAt(0, 0, 0).setType(Material.AIR); return true; }"));
        assertThat(checks(found)).containsExactly("permission");
        assertThat(found.get(0).fix()).contains("plugin.yml");
    }

    @Test
    void worldChangingCommandWithAPermissionCheckIsFine() throws IOException {
        assertThat(scan(paper("public boolean onCommand(CommandSender s, Command c, String l, String[] a) {\n"
                + " if (!s.hasPermission(\"x.y\")) return true;\n s.getWorld().getBlockAt(0, 0, 0).setType(Material.AIR); return true; }"))).isEmpty();
    }

    @Test
    void permissionDeclaredInPluginYmlCountsAsACheck() throws IOException {
        Files.createDirectories(dir.resolve("src/main/resources"));
        Files.writeString(dir.resolve("src/main/resources/plugin.yml"), "commands:\n  nuke:\n    permission: x.nuke\n");
        assertThat(scan(paper("public boolean onCommand(CommandSender s, Command c, String l, String[] a) {\n"
                + " s.getWorld().createExplosion(0, 0, 0, 4f); return true; }"))).isEmpty();
    }

    @Test
    void fabricCommandWithoutRequiresIsFlaggedWithRequiresIsNot() throws IOException {
        String bad = "package demo; import net.fabricmc.api.*; class M { void init() {\n"
                + " dispatcher.register(CommandManager.literal(\"day\").executes(ctx -> {\n  ctx.getSource().getWorld().setTime(0); return 1; }));\n } }";
        assertThat(checks(scan(bad))).containsExactly("permission");
        assertThat(scan(bad.replace("literal(\"day\")", "literal(\"day\").requires(s -> s.hasPermissionLevel(2))"))).isEmpty();
    }

    @Test
    void playerDataOnlyInMemoryIsFlagged() throws IOException {
        var found = scan(paper("private final Map<UUID, Integer> coins = new HashMap<>();"));
        assertThat(checks(found)).containsExactly("state");
        assertThat(found.get(0).problem()).contains("coins").contains("lost at every restart");
        assertThat(found.get(0).fix()).contains("onDisable");
    }

    @Test
    void cooldownMapsAreTransientAndNotFlagged() throws IOException {
        assertThat(scan(paper("private final Map<UUID, Long> cooldowns = new HashMap<>();"))).isEmpty();
    }

    @Test
    void stateSavedOnlyOutsideShutdownIsFlagged() throws IOException {
        String state = "private final Map<UUID, Integer> coins = new HashMap<>();\n void write() { Files.writeString(p, \"x\"); }\n";
        assertThat(checks(scan(paper(state + "public void onDisable() { getLogger().info(\"bye\"); }")))).containsExactly("state");
        assertThat(scan(paper(state + "public void onDisable() { write(); }"))).isEmpty();
    }

    @Test
    void platformDataStoresCountAsSaved() throws IOException {
        assertThat(scan(paper("private final Map<UUID, Integer> coins = new HashMap<>();\n"
                + " void put(Player p) { p.getPersistentDataContainer(); }"))).isEmpty();
    }

    @Test
    void findingsShowInTheOpenWorkLineAndClearOnTheNextScan() throws IOException {
        SourceReview review = new SourceReview();
        assertThat(review.line()).isEmpty();
        scan(paper("@EventHandler public void onJoin(PlayerJoinEvent e) { Thread.sleep(5); }"));
        review.scanProject(dir);
        assertThat(review.line()).startsWith("source review (1 finding").contains("demo/Main.java:").contains("Fix: ");
        scan(paper("void ok() {}"));
        review.scanProject(dir);
        assertThat(review.line()).isEmpty();
    }

    @Test
    void aProjectWithoutSourceHasNoFindings() {
        assertThat(SourceReview.scan(dir)).isEmpty();
    }
}
