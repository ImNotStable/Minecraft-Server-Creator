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

    @Test // also: a server-lifetime start() timer is not a round timer
    void blockingInASyncRepeatingTaskIsFlagged() throws IOException {
        assertThat(checks(scan(paper("void start() { getServer().getScheduler().runTaskTimer(this, () -> {\n"
                + " new URL(\"x\").openStream(); }, 0, 20); }")))).containsExactly("blocking");
    }

    @Test
    void sleepInACommentOrStringIsIgnored() throws IOException {
        assertThat(scan(paper("@EventHandler public void onJoin(PlayerJoinEvent e) {\n // Thread.sleep(5)\n log(\"Thread.sleep(5)\"); }"))).isEmpty();
    }

    private static final String ASYNC_GIVE = "@EventHandler void onJoin(PlayerJoinEvent e) {\n"
            + " Bukkit.getScheduler().runTaskAsynchronously(this, () -> {\n var kit = load(e.getPlayer());\n";

    @Test
    void inventoryChangeInsidePaperAsyncTaskIsFlaggedWithItsFix() throws IOException {
        var found = scan(paper(ASYNC_GIVE + " e.getPlayer().getInventory().addItem(kit); }); }"));
        assertThat(checks(found)).containsExactly("async-world");
        assertThat(found.get(0).where()).endsWith(":5");
        assertThat(found.get(0).problem()).contains("addItem", "runTaskAsynchronously");
        assertThat(found.get(0).fix()).contains("runTask(plugin");
    }

    @Test
    void changeHandedBackToTheServerThreadIsNotFlagged() throws IOException {
        assertThat(scan(paper(ASYNC_GIVE + " Bukkit.getScheduler().runTask(this, () -> e.getPlayer().getInventory().addItem(kit)); }); }")))
                .isEmpty();
        assertThat(scan(paper(ASYNC_GIVE + " getServer().getGlobalRegionScheduler().run(this, t -> e.getPlayer().teleport(spawn)); }); }")))
                .isEmpty();
    }

    @Test
    void fabricContinuationOfAnAsyncStageNeedsTheServerExecutor() throws IOException {
        String f = "package demo; import net.fabricmc.api.*; class M { void place(MinecraftServer server, ServerWorld world) {\n"
                + " CompletableFuture.supplyAsync(() -> load())";
        var found = scan(f + ".thenAccept(r -> world.setBlockState(r, STONE)); } }");
        assertThat(checks(found)).containsExactly("async-world");
        assertThat(found.get(0).fix()).contains("server.execute");
        assertThat(scan(f + ".thenAcceptAsync(r -> world.setBlockState(r, STONE), server::execute); } }")).isEmpty();
        assertThat(scan(f + ".thenAccept(r -> server.execute(() -> world.setBlockState(r, STONE))); } }")).isEmpty();
    }

    @Test
    void inventoryChangeInsideNewThreadIsFlagged() throws IOException {
        var found = scan(paper("@EventHandler void onJoin(PlayerJoinEvent e) {\n"
                + " new Thread(() -> e.getPlayer().getInventory().addItem(x)).start(); }"));
        assertThat(checks(found)).containsExactly("async-world");
        assertThat(found.get(0).problem()).contains("inside new Thread");
    }

    @Test
    void asyncWorldLeavesBlockingCallsAndMessagesAlone() throws IOException {
        assertThat(scan(paper(ASYNC_GIVE + " Files.readString(null); e.getPlayer().sendMessage(kit); }); }"))).isEmpty();
    }

    @Test
    void asyncWorldHonoursTheOkMarker() throws IOException {
        assertThat(scan("// msc-review-ok: async-world, the inventory is a detached copy\n"
                + paper(ASYNC_GIVE + " e.getPlayer().getInventory().addItem(kit); }); }"))).isEmpty();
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
        assertThat(review.line()).startsWith("source review (1 finding").contains("\n- [blocking] demo/Main.java:").contains("Fix: ");
        scan(paper("void ok() {}"));
        review.scanProject(dir);
        assertThat(review.line()).isEmpty();
    }

    @Test
    void aProjectWithoutSourceHasNoFindings() {
        assertThat(SourceReview.scan(dir)).isEmpty();
    }

    private static String neo(String body) {
        return "package demo; import net.neoforged.neoforge.event.*; class M {\n" + body + "\n}";
    }

    @Test
    void neoForgeStopHandlerSaveIsNotBlockingButAChatHandlerIs() throws IOException {
        assertThat(scan(neo("@SubscribeEvent void onStopping(ServerStoppingEvent e) {\n Files.writeString(p, d); }"))).isEmpty();
        var found = scan(neo("@SubscribeEvent void onChat(ServerChatEvent e) {\n Thread.sleep(5); }"));
        assertThat(checks(found)).containsExactly("blocking");
        assertThat(found.get(0).fix()).contains("server.execute");
    }

    @Test
    void forgeStateWithoutSavingIsFlaggedWithItsStopHook() throws IOException {
        var found = scan("package demo; import net.minecraftforge.fml.*; class M {\n private final Map<UUID, Integer> coins = new HashMap<>(); }");
        assertThat(checks(found)).containsExactly("state");
        assertThat(found.get(0).fix()).contains("ServerStoppingEvent");
    }

    private static String velocity(String body) {
        return "package demo; import com.velocitypowered.api.event.*; class M {\n" + body + "\n}";
    }

    @Test
    void velocityShutdownSaveAndInitLoadAreFineAndNothingIsTickBlocking() throws IOException {
        assertThat(scan(velocity("@Subscribe void onInit(ProxyInitializeEvent e) {\n Files.readString(p); }\n"
                + "@Subscribe void onStop(ProxyShutdownEvent e) {\n Files.writeString(p, d); }\n"
                + "@Subscribe void onJoin(PostLoginEvent e) {\n Files.readString(p); }"))).isEmpty();
    }

    @Test
    void velocityListenerRegisteredOnLoginIsFlagged() throws IOException {
        var found = scan(velocity("@Subscribe void onLogin(PostLoginEvent e) {\n server.getEventManager().register(this, new Other()); }"));
        assertThat(checks(found)).containsExactly("listener-leak");
    }

    @Test
    void waterfallListenerRegisteredOnLoginIsFlaggedAndStopHookIsOnDisable() throws IOException {
        String w = "package demo; import net.md_5.bungee.api.*; class M {\n";
        var found = scan(w + "@EventHandler void onLogin(PostLoginEvent e) {\n getProxy().getPluginManager().registerListener(this, new Other()); }\n}");
        assertThat(checks(found)).containsExactly("listener-leak");
        found = scan(w + " private final Map<UUID, Integer> coins = new HashMap<>(); }");
        assertThat(found.get(0).fix()).contains("onDisable");
    }

    @Test
    void commandExecutorOnAPaperMainClassIsNotACommand() throws IOException {
        assertThat(scan("package demo; import org.bukkit.*; class Main extends JavaPlugin implements CommandExecutor, Listener {\n"
                + "@EventHandler void onBreak(BlockBreakEvent e) {\n e.getBlock().setType(Material.AIR); }\n}")).isEmpty();
    }

    @Test
    void fabricJoinCallbackWithHttpIsFlaggedButStopCallbackSaveIsNot() throws IOException {
        String f = "package demo; import net.fabricmc.api.*; class M { void init() {\n";
        assertThat(checks(scan(f + " ServerPlayConnectionEvents.JOIN.register((h, s, srv) -> {\n  HttpRequest.newBuilder(); });\n } }")))
                .containsExactly("blocking");
        assertThat(scan(f + " ServerLifecycleEvents.SERVER_STOPPING.register(server -> {\n  Files.writeString(p, d); });\n } }")).isEmpty();
    }

    @Test
    void perRoundMapsAreNotGameState() throws IOException {
        assertThat(scan(paper("private final Map<UUID, Integer> roundKills = new HashMap<>();\n private final Set<UUID> winners = new HashSet<>();"))).isEmpty();
    }

    @Test
    void reviewOkMarkerKeepsThatCheckOffTheList() throws IOException {
        assertThat(scan(paper("// msc-review-ok: blocking, a one-off\n@EventHandler public void onJoin(PlayerJoinEvent e) {\n Thread.sleep(5); }"))).isEmpty();
        assertThat(scan(paper("// msc-review-ok: state\nprivate final Map<UUID, Integer> coins = new HashMap<>();"))).isEmpty();
        assertThat(checks(scan(paper("// msc-review-ok: state\n@EventHandler public void onJoin(PlayerJoinEvent e) {\n Thread.sleep(5); }"))))
                .containsExactly("blocking");
    }

    @Test
    void stateKeyedByThePlayerObjectIsFlaggedWhenPlayersJoinOrQuit() throws IOException {
        String quit = "\n@EventHandler public void onQuit(PlayerQuitEvent e) { }";
        var found = scan(paper("private final Map<Player, Integer> lives = new HashMap<>();" + quit));
        assertThat(checks(found)).containsExactly("player-key");
        assertThat(found.get(0).where()).isEqualTo("demo/Main.java:2");
        assertThat(found.get(0).problem()).contains("(lives)");
        assertThat(found.get(0).fix()).contains("getUniqueId()");
        assertThat(checks(scan(paper("private final Map<Player, Integer> lives = new WeakHashMap<>();" + quit)))).containsExactly("player-key");
        assertThat(scan(paper("private final Map<UUID, Integer> lives = new HashMap<>();" + quit))).isEmpty();
        assertThat(scan(paper("private final Set<Player> alive = new HashSet<>();"))).isEmpty();
        assertThat(scan(paper("// msc-review-ok: player-key, cleared each round\nprivate final Set<Player> alive = new HashSet<>();" + quit))).isEmpty();
    }

    @Test
    void playerKeyFixNamesThePlatformsUuidGetter() throws IOException {
        var found = scan("package demo; import net.minestom.server.*; class M { Map<Player, Integer> lives = new HashMap<>();\n"
                + " void init() { handler.addListener(PlayerDisconnectEvent.class, e -> lives.remove(e.getPlayer())); } }");
        assertThat(checks(found)).containsExactly("player-key");
        assertThat(found.get(0).fix()).contains("getUuid()");
        String fabric = "package demo; import net.fabricmc.api.*; class M { void init() { ServerPlayConnectionEvents.DISCONNECT.register((h, s) -> { }); }\n";
        assertThat(scan(fabric + " Map<ServerPlayerEntity, Integer> lives = new HashMap<>(); }").get(0).fix()).contains("getUuid()");
        assertThat(scan(fabric + " Map<ServerPlayer, Integer> lives = new HashMap<>(); }").get(0).fix()).contains("getUUID()");
    }

    private static String minestom(String body) {
        return "package demo; import net.minestom.server.*; class Game { Task task;\n" + body + "\n}";
    }

    @Test
    void repeatingTimerInARoundStartWithNoCancelIsFlagged() throws IOException {
        var found = scan(minestom("void startRound() {\n task = MinecraftServer.getSchedulerManager().buildTask(() -> tick())\n"
                + "  .repeat(TaskSchedule.seconds(1)).schedule(); }"));
        assertThat(checks(found)).containsExactly("round-timer");
        assertThat(found.get(0).where()).isEqualTo("demo/Main.java:4");
        assertThat(found.get(0).problem()).contains("startRound");
    }

    @Test
    void roundTimerWithACancelInTheFileIsNotFlagged() throws IOException {
        assertThat(scan(minestom("void startRound() {\n if (task != null) task.cancel();\n"
                + " task = scheduler.buildTask(() -> tick()).repeat(TaskSchedule.seconds(1)).schedule(); }"))).isEmpty();
    }

    @Test
    void repeatOutsideARoundMethodOrOnAStringIsNotFlagged() throws IOException {
        assertThat(scan(minestom("void spawnParticles() {\n scheduler.buildTask(() -> puff()).repeat(TaskSchedule.tick(5)).schedule(); }"))).isEmpty();
        assertThat(scan(minestom("void startGame() {\n broadcast(\"-\".repeat(30)); }"))).isEmpty();
    }

    @Test
    void roundTimerHonoursTheOkMarker() throws IOException {
        assertThat(scan(minestom("// msc-review-ok: round-timer, one timer for the whole server\n"
                + "void startRound() {\n scheduler.buildTask(() -> tick()).repeat(TaskSchedule.seconds(1)).schedule(); }"))).isEmpty();
    }

    @Test
    void bukkitRunTaskTimerInARestartIsFlagged() throws IOException {
        var found = scan(paper("public void restartGame() {\n Bukkit.getScheduler().runTaskTimer(this, () -> countdown--, 0, 20); }"));
        assertThat(checks(found)).containsExactly("round-timer");
    }

    private static final String GAME_COMMAND = "package demo; import net.minestom.server.command.builder.Command;\n"
            + "class GameCommand extends Command { GameCommand() { super(\"game\");\n";

    @Test
    void minestomCommandWithSyntaxesAndNoDefaultExecutorIsFlagged() throws IOException {
        var found = scan(GAME_COMMAND + " addSyntax((s, c) -> restart(), ArgumentType.Literal(\"restart\")); } }");
        assertThat(checks(found)).containsExactly("command-usage");
        assertThat(found.get(0).problem()).contains("GameCommand");
        assertThat(found.get(0).fix()).contains("setDefaultExecutor");
    }

    @Test
    void commandWithADefaultExecutorOrOnPaperIsNotFlagged() throws IOException {
        assertThat(scan(GAME_COMMAND + " setDefaultExecutor((s, c) -> s.sendMessage(\"/game restart\"));\n"
                + " addSyntax((s, c) -> restart(), ArgumentType.Literal(\"restart\")); } }")).isEmpty();
        assertThat(scan(paper("class GameCommand extends Command { GameCommand() { addSyntax((s, c) -> {}); } }"))).isEmpty();
    }

    @Test
    void commandUsageHonoursTheOkMarker() throws IOException {
        assertThat(scan("// msc-review-ok: command-usage, usage comes from the parent command\n"
                + GAME_COMMAND + " addSyntax((s, c) -> restart(), ArgumentType.Literal(\"restart\")); } }")).isEmpty();
    }

    private static final String STDIN_MAIN = "public static void main(String[] args) {\n"
            + " new Thread(() -> { var in = new BufferedReader(new InputStreamReader(System.in)); }).start(); }";

    @Test
    void minestomMainReadingStdinIsFlagged() throws IOException {
        var found = scan(minestom(STDIN_MAIN));
        assertThat(checks(found)).containsExactly("stdin-reader");
        assertThat(found.get(0).where()).endsWith(":3");
        assertThat(found.get(0).fix()).contains("getCommandManager");
    }

    @Test
    void stdinReaderHonoursTheOkMarkerAndIsMinestomOnly() throws IOException {
        assertThat(scan("// msc-review-ok: stdin-reader, the agent is not installed here\n" + minestom(STDIN_MAIN))).isEmpty();
        assertThat(scan(paper(STDIN_MAIN))).isEmpty();
        assertThat(scan(minestom("public static void main(String[] args) {\n MinecraftServer.init().start(\"0.0.0.0\", 25565); }"))).isEmpty();
    }

    private static final String BATCH_MAIN = "public static void main(String[] args) {\n var batch = new AbsoluteBlockBatch();\n"
            + " batch.setBlock(0, 40, 0, Block.STONE);\n batch.apply(instance, () -> {});";

    @Test
    void minestomStartupBatchWithoutLoadingChunksIsFlagged() throws IOException {
        var found = scan(minestom(BATCH_MAIN + " }"));
        assertThat(checks(found)).containsExactly("unloaded-chunk");
        assertThat(found.get(0).where()).endsWith(":5");
        assertThat(found.get(0).problem()).contains("main");
        assertThat(found.get(0).fix()).contains("loadChunk");
    }

    @Test
    void startupGetBlockAndSetBlockWithAutoLoadOffAreFlagged() throws IOException {
        assertThat(checks(scan(minestom("static Instance createWorld(InstanceManager m) {\n if (instance.getBlock(0, 40, 0).isAir()) {} }"))))
                .containsExactly("unloaded-chunk");
        assertThat(checks(scan(minestom("void buildArena() {\n instance.enableAutoChunkLoad(false);\n instance.setBlock(0, 40, 0, Block.STONE); }"))))
                .containsExactly("unloaded-chunk");
    }

    @Test
    void loadedChunksAutoLoadingSetBlockGeneratorsAndHandlersAreNotFlagged() throws IOException {
        assertThat(scan(minestom(BATCH_MAIN.replace("var batch", "instance.loadChunk(0, 0).join();\n var batch") + " }"))).isEmpty();
        assertThat(scan(minestom("public static void main(String[] args) {\n instance.setBlock(0, 40, 0, Block.STONE); }"))).isEmpty();
        assertThat(scan(minestom("public static void main(String[] args) {\n instance.enableAutoChunkLoad(false);\n"
                + " instance.setGenerator(unit -> unit.modifier().setBlock(0, 40, 0, Block.STONE)); }"))).isEmpty();
        assertThat(scan(minestom("public static void main(String[] args) {\n var batch = new AbsoluteBlockBatch();\n"
                + " handler.addListener(PlayerBlockBreakEvent.class, e -> {\n batch.apply(instance, null); }); }"))).isEmpty();
        assertThat(scan(minestom("void onBreak(PlayerBlockBreakEvent e) {\n var b = new AbsoluteBlockBatch(); b.apply(instance, null); }"))).isEmpty();
    }

    @Test
    void onlyApplyOnABatchIsFlaggedNotAFunctionApply() throws IOException {
        var found = scan(minestom("public static void main(String[] args) {\n var config = parser.apply(args);\n"
                + " var batch = new AbsoluteBlockBatch();\n batch.apply(instance, null); }"));
        assertThat(checks(found)).containsExactly("unloaded-chunk");
        assertThat(found.get(0).where()).endsWith(":5");
        assertThat(checks(scan(minestom("void buildArena() {\n new AbsoluteBlockBatch().apply(instance, null); }"))))
                .containsExactly("unloaded-chunk");
        assertThat(scan(minestom("public static void main(String[] args) {\n var config = parser.apply(args);\n"
                + " handler.addListener(PlayerBlockBreakEvent.class, e -> {\n var batch = new AbsoluteBlockBatch();\n"
                + " batch.apply(instance, null); }); }"))).isEmpty();
    }

    @Test
    void unloadedChunkHonoursTheOkMarkerAndIsMinestomOnly()throws IOException {
        assertThat(scan("// msc-review-ok: unloaded-chunk, a player is always near spawn\n" + minestom(BATCH_MAIN + " }"))).isEmpty();
        assertThat(scan(paper(BATCH_MAIN + " }"))).isEmpty();
    }

    @Test
    void instanceMadeEveryRoundAndNeverRemovedIsFlagged() throws IOException {
        String start = "void startRound() {\n arena = MinecraftServer.getInstanceManager().createInstanceContainer(); }";
        assertThat(checks(scan(minestom(start)))).containsExactly("round-instance");
        assertThat(scan(minestom(start + "\n void endRound() { MinecraftServer.getInstanceManager().unregisterInstance(arena); }"))).isEmpty();
        assertThat(checks(scan(paper("public void resetArena() {\n arena = Bukkit.createWorld(new WorldCreator(\"arena\")); }"))))
                .containsExactly("round-instance");
    }

    @Test
    void listenerRegisteredEveryRoundAndNeverRemovedIsFlagged() throws IOException {
        String add = "MinecraftServer.getGlobalEventHandler().addListener(PlayerDeathEvent.class, e -> score++);";
        var found = scan(minestom("void newRound() {\n " + add + " }"));
        assertThat(checks(found)).containsExactly("round-listener");
        assertThat(found.get(0).problem()).contains("newRound");
        assertThat(scan(minestom("public static void main(String[] args) {\n " + add + " }"))).isEmpty();
        assertThat(scan(paper("public void onEnable() { getServer().getPluginManager().registerEvents(this, this); }"))).isEmpty();
        assertThat(scan(minestom("void newRound() {\n " + add + " }\n void endRound() { handler.removeListener(listener); }"))).isEmpty();
    }

    @Test
    void roundInstanceAndListenerHonourTheOkMarkers() throws IOException {
        assertThat(scan(minestom("// msc-review-ok: round-instance, one arena per match by design\n"
                + "// msc-review-ok: round-listener, the node dies with the instance\n"
                + "void startRound() {\n arena = MinecraftServer.getInstanceManager().createInstanceContainer();\n"
                + " MinecraftServer.getGlobalEventHandler().addListener(PlayerDeathEvent.class, e -> {}); }"))).isEmpty();
    }

    private static final String PAPER_INTERACT = "@EventHandler public void onUse(PlayerInteractEvent e) {\n";
    private static final String MINESTOM_INTERACT = "void init() { handler.addListener(PlayerBlockInteractEvent.class, e -> {\n";

    @Test
    void paperInteractHandlerWithoutAHandCheckIsFlagged() throws IOException {
        String give = " e.getPlayer().getInventory().addItem(new ItemStack(Material.DIAMOND)); }";
        var found = scan(paper(PAPER_INTERACT + give));
        assertThat(checks(found)).containsExactly("interact-hand");
        assertThat(found.get(0).where()).isEqualTo("demo/Main.java:2");
        assertThat(found.get(0).problem()).contains("PlayerInteractEvent");
        assertThat(found.get(0).fix()).contains("EquipmentSlot.HAND");
        assertThat(scan(paper(PAPER_INTERACT + " if (e.getHand() != EquipmentSlot.HAND) return;\n" + give))).isEmpty();
        assertThat(scan(paper(PAPER_INTERACT + " e.setCancelled(true);\n" + give))).isEmpty();
        // pressure plates and left clicks fire once: the getHand() of a PHYSICAL event is null
        assertThat(scan(paper(PAPER_INTERACT + " if (e.getAction() != Action.PHYSICAL) return;\n checkpoint++; }"))).isEmpty();
        assertThat(scan(paper(PAPER_INTERACT + " if (e.getAction() == Action.LEFT_CLICK_BLOCK) count++; }"))).isEmpty();
    }

    @Test
    void minestomInteractListenerWithoutAHandCheckIsFlagged() throws IOException {
        String give = " e.getPlayer().getInventory().addItemStack(seed); }); }";
        var found = scan(minestom(MINESTOM_INTERACT + give));
        assertThat(checks(found)).containsExactly("interact-hand");
        assertThat(found.get(0).fix()).contains("PlayerHand.MAIN");
        assertThat(scan(minestom(MINESTOM_INTERACT + " if (e.getHand() != PlayerHand.MAIN) return;\n" + give))).isEmpty();
    }

    @Test
    void moddedInteractHandlersNameTheirMainHand() throws IOException {
        var neo = scan("package demo; import net.neoforged.bus.api.*; class M {\n"
                + "@SubscribeEvent static void use(PlayerInteractEvent.RightClickBlock e) {\n e.getEntity().addItem(seed); } }");
        assertThat(checks(neo)).containsExactly("interact-hand");
        assertThat(neo.get(0).fix()).contains("InteractionHand.MAIN_HAND");
        String fabric = "package demo; import net.fabricmc.api.*; class M { void init() {\n"
                + "UseBlockCallback.EVENT.register((player, level, hand, hit) -> {\n";
        var found = scan(fabric + " player.addItem(seed); return InteractionResult.PASS; }); } }");
        assertThat(checks(found)).containsExactly("interact-hand");
        assertThat(found.get(0).fix()).contains("return InteractionResult.PASS");
        assertThat(scan(fabric + " if (hand == OFF) return InteractionResult.PASS; player.addItem(seed); return InteractionResult.PASS; }); } }")).isEmpty();
    }

    @Test
    void interactHandHonoursTheOkMarkerAndSkipsOtherEvents() throws IOException {
        assertThat(scan(paper("// msc-review-ok: interact-hand, both hands on purpose\n" + PAPER_INTERACT + " count++; }"))).isEmpty();
        assertThat(scan(paper("@EventHandler public void onJoin(PlayerJoinEvent e) {\n e.getPlayer().sendMessage(\"hi\"); }"))).isEmpty();
        assertThat(scan(paper("@EventHandler public void onHit(PlayerInteractEvent.LeftClickBlock e) {\n count++; }"))).isEmpty();
    }

    @Test
    void textBlocksAndCharLiteralsAreBlanked() {
        assertThat(SourceReview.blank("var s = \"\"\"\n Thread.sleep(5)\n \"\"\"; char q = '\"'; call();"))
                .doesNotContain("sleep").contains("call();");
    }
}
