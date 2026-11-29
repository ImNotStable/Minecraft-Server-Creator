package io.github.imnotstable.msc.core.world;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * A review of the AI's own plugin or mod source (ADR 0133), run by {@code dev_cycle}: pattern checks over
 * {@code src/main/java} for the bugs a player meets after a restart or under load. Every finding names its fix. List
 * only, no gate: {@code msc_status} and {@code dev_cycle} show them with the open reviews. Comments and string
 * literals are blanked first, and a check fires once per file, to keep false positives low.
 */
public final class SourceReview {
    /** One finding: the check, {@code file:line}, what is wrong and the fix. */
    public record Finding(String check, String where, String problem, String fix) {
    }

    static final int MAX_FILES = 400;
    static final long MAX_BYTES = 300_000;
    static final int SHOWN = 6;

    private static final Pattern BLOCKING = Pattern.compile("Thread\\.sleep\\(|HttpRequest\\.newBuilder|HttpURLConnection"
            + "|\\.openConnection\\(|\\.openStream\\(|DriverManager\\.getConnection\\(|Files\\.(?:read\\w*|write\\w*|copy"
            + "|lines|list|walk|newBuffered(?:Reader|Writer))\\(|new (?:FileReader|FileWriter|FileInputStream|FileOutputStream)\\b");
    private static final Pattern ASYNC = Pattern.compile("Async|CompletableFuture|new Thread\\b|Executor|\\bsubmit\\(|\\bvirtual\\b|Thread\\.ofVirtual");
    /** World, entity and inventory changes that must run on the server thread (Bukkit, Yarn and Mojang names). */
    private static final Pattern WORLD_MUTATOR = Pattern.compile("\\.(?:setType|setBlock|setBlockData|setBlockState|setBlockAndUpdate|teleport"
            + "|spawnEntity|spawn|addFreshEntity|addItem|setItem|setHealth|damage|addPassenger|dropItem|dropItemNaturally)\\(");
    /** A call whose lambda runs on another thread. */
    private static final Pattern ASYNC_CALL = Pattern.compile("\\w*Asynchronously|supplyAsync|runAsync|startVirtualThread|then\\w*Async");
    /** A call whose lambda runs back on the server thread (Paper, Folia, modded); execute and submit count only on a server. */
    private static final Pattern SYNC_CALL = Pattern.compile("runTask|runTaskLater|runTaskTimer|callSyncMethod|scheduleSyncDelayedTask|scheduleSyncRepeatingTask");
    private static final Pattern CONTINUATION = Pattern.compile("then(?:Accept|Apply|Run|Compose|Combine|AcceptBoth)|whenComplete|handle");
    private static final Pattern MAIN_EXECUTOR = Pattern.compile("(?i)server|::execute|mainthread|runTask\\(");
    private static final Pattern TICK = Pattern.compile("@EventHandler|\\b(?!\\w*(?:Stopping|Stopped|Starting|Started|Shutdown|Initializ\\w*|Setup)\\w*Event\\b)\\w+Event\\s+\\w+\\s*\\)$|"
            + "\\baddListener\\(|ServerTickEvents|\\b(?!ServerLifecycleEvents|CommandRegistrationCallback)\\w+(?:Events|Callback)\\.[A-Z_]+\\.register\\(|"
            + "\\.(?:runTask|runTaskTimer|runTaskLater|scheduleSyncDelayedTask|scheduleSyncRepeatingTask|scheduleNextTick|buildTask)\\(|"
            + "getGlobalRegionScheduler|TickEvent|\\bBukkitRunnable\\b|\\bvoid run\\(\\)$");
    private static final Pattern JOIN = Pattern.compile("PlayerJoinEvent|PlayerLoginEvent|PlayerSpawnEvent|AsyncPlayerConfigurationEvent|"
            + "PlayerLoggedInEvent|PlayerConnectionEvent|ServerPlayConnectionEvents\\.JOIN|\\.JOIN\\b|\\bPostLoginEvent|\\bLoginEvent|ServerConnectedEvent");
    private static final Pattern REGISTER = Pattern.compile("registerEvents\\(|(?<![\\w.])\\w*[Gg]lobal\\w*(?:\\(\\))?\\s*\\.addListener\\(|"
            + "getGlobalEventHandler\\(\\)\\s*\\.addListener\\(|getEventManager\\(\\)\\s*\\.register\\(|\\b\\w+Events\\.[A-Z_]+\\.register\\(|EVENT_BUS\\.register\\(|registerListener\\(");
    private static final Pattern REPEATING = Pattern.compile("runTaskTimer(?:Asynchronously)?\\(|scheduleSyncRepeatingTask\\(|"
            + "scheduleAsyncRepeatingTask\\(|\\.runAtFixedRate\\(|\\.runTimer\\(|\\.repeat\\(|\\.scheduleAtFixedRate\\(|\\.scheduleWithFixedDelay\\(");
    private static final Pattern POOL = Pattern.compile("new Timer\\(|Executors\\.new\\w*(?:Scheduled|Thread|Cached|Fixed)\\w*\\(");
    private static final Pattern STOPS = Pattern.compile("\\.cancel\\(|cancelTasks?\\(|\\.shutdown(?:Now)?\\(|\\.close\\(\\)|\\.purge\\(");
    /** A method header's name; constructors (capitalised) and control statements are skipped by the caller. */
    private static final Pattern METHOD = Pattern.compile("(\\w+)\\s*\\([^()]*\\)\\s*(?:throws\\s+[\\w.,\\s]+)?$");
    private static final Pattern CONTROL = Pattern.compile("if|for|while|switch|catch|synchronized|try|return|new");
    private static final Pattern ROUND = Pattern.compile("(?i)restart|round|reset|countdown|wave|begin(?:round|game)|newgame|startgame");
    private static final Pattern NEW_INSTANCE = Pattern.compile("createInstanceContainer\\(|createSharedInstance\\(|\\bcreateWorld\\(|new WorldCreator\\(");
    private static final Pattern INSTANCE_REMOVED = Pattern.compile("unregisterInstance\\(|unloadWorld\\(");
    private static final Pattern LISTENER_REMOVED = Pattern.compile("removeListener\\(|removeChild\\(|HandlerList\\.unregisterAll\\(|\\.unregister\\(");
    private static final Pattern COMMAND_CLASS = Pattern.compile("class\\s+(\\w+)\\s+extends\\s+(?:[\\w.]+\\.)?Command\\b");
    private static final Pattern STDIN = Pattern.compile("\\bSystem\\.in\\b");
    /** A method that runs once at startup, before any player has loaded a chunk. */
    private static final Pattern STARTUP = Pattern.compile("^main$|(?i)create|setup|init|build|arena|map|world|lobby|course");
    private static final Pattern CHUNK_LOADS = Pattern.compile("loadChunk\\(|loadOptionalChunk\\(|setChunkLoader\\(");
    /** Minestom calls that fail on an unloaded chunk; setBlock only when auto chunk load is off, apply only on a block batch. */
    private static final Pattern CHUNK_USE = Pattern.compile("\\.getBlock\\(\\s*[^)\\s]|\\.(?:unsafeApply|apply|setBlock)\\(");
    /** A block or chunk batch declared by type or with var and new. */
    private static final Pattern BATCH_DECL = Pattern.compile("\\b\\w*(?:Block|Chunk)Batch\\s+(\\w+)\\s*=|\\bvar\\s+(\\w+)\\s*=\\s*new\\s+\\w*(?:Block|Chunk)Batch\\(");
    private static final Pattern NEW_BATCH = Pattern.compile("new\\s+\\w*(?:Block|Chunk)Batch\\([^;]*\\)$");
    // Events that fire once per hand (checked: Paper 26.3, Minestom 2026.10.07, NeoForge 26.3.0.102, Forge 66.1.9, Fabric API 0.166.0).
    private static final Pattern PER_HAND = Pattern.compile("\\bPlayerInteractEvent\\.(?:RightClickBlock|RightClickItem|EntityInteract(?:Specific)?)\\b"
            + "|\\bPlayerInteract(?:At)?(?:Entity)?Event\\b(?!\\s*\\.(?!class\\b))|\\bPlayer(?:BlockInteract|UseItem|EntityInteract|UseItemOnBlock)Event\\b"
            + "|\\b(?:RightClick(?:Block|Item)|EntityInteract(?:Specific)?)(?=\\.BUS\\b)|\\bUse(?:Block|Item|Entity)Callback\\b");
    private static final Pattern READS_HAND = Pattern.compile("getHand\\(|EquipmentSlot\\.(?:OFF_)?HAND\\b|PlayerHand\\.(?:MAIN|OFF)\\b"
            + "|InteractionHand\\.(?:MAIN|OFF)_HAND\\b|Action\\.(?:PHYSICAL\\b|LEFT_CLICK_)|setCancell?ed\\(\\s*true|InteractionResult\\.(?:SUCCESS\\w*|CONSUME|FAIL)\\b");
    private static final Pattern FABRIC_HAND = Pattern.compile("Callback\\.EVENT\\.register\\(\\s*\\(\\s*[^,()]+,[^,()]+,\\s*(?:\\w+\\s+)?(\\w+)");
    private static final Pattern STATE = Pattern.compile("(?:Map|Set)<\\s*(?:UUID|Player|ServerPlayer|ServerPlayerEntity)\\b[^;=]*?>\\s+(\\w+)\\s*(?:=|;)");
    private static final Pattern PLAYER_KEY = Pattern.compile("(?:Map|Set)<\\s*(?:Player|ServerPlayer|ServerPlayerEntity)\\b[^;=]*?>\\s+(\\w+)\\s*(?:=|;)");
    private static final Pattern QUIT = Pattern.compile("PlayerQuitEvent|PlayerDisconnectEvent|PlayerLoggedOutEvent|\\.DISCONNECT\\b|\\bDisconnectEvent");
    private static final Pattern STATE_NAME = Pattern.compile("(?i)score|point|coin|balance|money|level|xp|death|progress|rank|quest|stash|home|warp|claim|profile|inventor|saved|data|record");
    private static final Pattern TRANSIENT_NAME = Pattern.compile("(?i)cooldown|cache|temp|pending|session|lock|timer|task|queue|visible|hidden|online|metadata");
    private static final Pattern PERSISTS = Pattern.compile("saveConfig\\(|\\.save\\(|YamlConfiguration|Files\\.write\\w*\\(|FileWriter|FileOutputStream|Gson|toJson|"
            + "ObjectOutputStream|DataOutputStream|PersistentDataContainer|PersistentData|\\.getPersistentData|NbtIo|SavedData|PersistentState|"
            + "DriverManager|\\.store\\(|Codec|setDirty|markDirty|AtomicFile|getConfig\\(\\)\\.set\\(");
    private static final Pattern FRAMEWORK_SAVE = Pattern.compile("SavedData|PersistentState|PersistentDataContainer|PersistentData|setDirty|markDirty");
    private static final Pattern SHUTDOWN = Pattern.compile("void onDisable\\s*\\(|SERVER_STOPPING|SERVER_STOPPED|ServerStoppingEvent|ServerStoppedEvent|"
            + "buildShutdownTask|addShutdownTask|addShutdownHook|onProxyShutdown|ProxyShutdownEvent|void onShutdown");
    private static final Pattern SAVES = Pattern.compile("(?i)save|store|write|flush|persist|serializ|toJson|dump");
    private static final Pattern COMMAND = Pattern.compile("boolean onCommand\\(|\\bCommand\\b|\\.executes\\(|\\.addSyntax\\(|\\.setDefaultExecutor\\(|"
            + "\\bexecute\\(\\s*(?:final\\s+)?(?:CommandSender|CommandContext|CommandSourceStack|CommandSource|Invocation|Player)\\b|BasicCommand");
    private static final Pattern WORLD_CHANGE = Pattern.compile("\\.setType\\(|\\.setBlockData\\(|\\.setBlock\\(|\\.setBlockState\\(|createExplosion\\(|"
            + "\\.setTime\\(|\\.setStorm\\(|strikeLightning\\w*\\(|dispatchCommand\\(|\\.setOp\\(|\\.setGameMode\\(|\\.setWeather\\(|"
            + "\\.spawnEntity\\(|\\.addEntity\\(|\\.setGameRule\\(|\\.setDifficulty\\(|\\.getWorld\\(\\)\\.spawn\\(");
    private static final Pattern PERMISSION = Pattern.compile("(?i)hasPermission|isOp\\(|permission|\\.requires\\(|setCondition\\(|canUseCommands|hasPermissionLevel|Permissions\\.");

    /** {@code // msc-review-ok: <check>} in a file keeps that check's finding out of the list; read before comments are blanked. */
    private static final Pattern OK_MARKER = Pattern.compile("msc-review-ok:\\s*([\\w-]+)");

    private record Block(String header, int start, int end) {
    }

    private volatile List<Finding> open = List.of();

    /** Scans {@code project} and keeps the findings; a project that cannot be read leaves none. */
    public void scanProject(Path project) {
        open = scan(project);
    }

    /** The findings of the last scan for msc_status and dev_cycle; empty when there are none. */
    public String line() {
        return line(open);
    }

    /** {@code found} as dev_cycle and msc_status print it; empty when there are none. */
    public static String line(List<Finding> found) {
        if (found.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder("source review (" + found.size() + " finding" + (found.size() == 1 ? "" : "s")
                + " in your plugin or mod code, from pattern checks; each names its fix; list only):");
        for (int i = 0; i < found.size(); i++) {
            if (i == SHOWN) {
                out.append("\n- ").append(found.size() - SHOWN).append(" more: fix these, then dev_cycle again");
                break;
            }
            Finding f = found.get(i);
            out.append("\n- [").append(f.check()).append("] ").append(f.where()).append(": ").append(f.problem()).append(". Fix: ").append(f.fix());
        }
        return out.toString();
    }

    public static List<Finding> scan(Path project) {
        Path src = project.resolve("src").resolve("main");
        if (!Files.isDirectory(src.resolve("java"))) {
            return List.of();
        }
        List<Finding> out = new ArrayList<>();
        Map<Path, String> files = new HashMap<>();
        Map<Path, Set<String>> okChecks = new HashMap<>();
        try (Stream<Path> walk = Files.walk(src.resolve("java"))) {
            for (Path p : walk.filter(f -> f.toString().endsWith(".java")).limit(MAX_FILES).toList()) {
                if (Files.size(p) <= MAX_BYTES) {
                    String raw = Files.readString(p, StandardCharsets.UTF_8);
                    files.put(p, blank(raw));
                    Set<String> ok = new HashSet<>();
                    Matcher marker = OK_MARKER.matcher(raw);
                    while (marker.find()) {
                        ok.add(marker.group(1));
                    }
                    okChecks.put(p, ok);
                }
            }
        } catch (IOException | RuntimeException e) {
            return List.of();
        }
        String all = String.join("\n", files.values());
        boolean yamlPermission = hasYamlPermission(src);
        String family = family(all);
        boolean joinOrQuit = JOIN.matcher(all).find() || QUIT.matcher(all).find();
        boolean instanceRemoved = INSTANCE_REMOVED.matcher(all).find();
        boolean listenerRemoved = LISTENER_REMOVED.matcher(all).find();
        for (Map.Entry<Path, String> e : files.entrySet()) {
            List<Finding> mine = new ArrayList<>();
            fileChecks(src.relativize(e.getKey()).toString().replace('\\', '/').replaceFirst("^java/", ""), e.getValue(), family, yamlPermission, joinOrQuit, instanceRemoved, listenerRemoved, mine);
            mine.removeIf(f -> okChecks.get(e.getKey()).contains(f.check()));
            out.addAll(mine);
        }
        projectChecks(files, okChecks, all, family, out);
        out.sort((a, b) -> a.where().compareTo(b.where()));
        return out;
    }

    private static boolean hasYamlPermission(Path src) {
        for (String name : new String[] {"plugin.yml", "paper-plugin.yml", "bungee.yml"}) {
            try {
                if (Files.readString(src.resolve("resources").resolve(name)).contains("permission:")) {
                    return true;
                }
            } catch (IOException e) {
                // no such file
            }
        }
        return false;
    }

    private static void fileChecks(String name, String text, String family, boolean yamlPermission, boolean joinOrQuit,
            boolean instanceRemoved, boolean listenerRemoved, List<Finding> out) {
        List<Block> blocks = blocks(text);
        Matcher b = BLOCKING.matcher(text);
        // A proxy has no tick thread and Velocity's scheduler is a thread pool, so blocking is not judged there.
        while (!family.equals("velocity") && !family.equals("waterfall") && b.find()) {
            List<String> headers = enclosing(blocks, b.start());
            if (headers.stream().noneMatch(h -> ASYNC.matcher(h).find()) && headers.stream().anyMatch(h -> TICK.matcher(h).find())) {
                out.add(new Finding("blocking", where(name, text, b.start()), "blocking call (" + b.group().replaceAll("[(\\\\]", "")
                        + ") on the tick thread or in an event handler, which freezes the server while it waits",
                        "run it " + off(family) + " and hand the result back to the server thread"));
                break;
            }
        }
        Matcher am = WORLD_MUTATOR.matcher(text);
        // Minestom is left out: its instances and entities take changes from other threads (acquirable model).
        while (Set.of("paper", "fabric", "forge", "neoforge").contains(family) && am.find()) {
            String async = asyncCall(text, am.start());
            if (async != null) {
                out.add(new Finding("async-world", where(name, text, am.start()), am.group().substring(1, am.group().length() - 1)
                        + " runs on another thread inside " + async + ": world, entity and inventory changes must run on the server thread "
                        + "(Paper throws \"Asynchronous ...!\", modded servers race)", "do the slow part async and apply the result with "
                        + (family.equals("paper") ? "Bukkit.getScheduler().runTask(plugin, () -> ...) (Folia: the region or entity scheduler)"
                        : "server.execute(() -> ...)")));
                break;
            }
        }
        Matcher r = REGISTER.matcher(text);
        while (r.find()) {
            if (enclosing(blocks, r.start()).stream().anyMatch(h -> JOIN.matcher(h).find())) {
                out.add(new Finding("listener-leak", where(name, text, r.start()), "a listener is registered inside a player join handler, "
                        + "so every join adds another copy", "register it once at startup (onEnable, mod init, server start)"));
                break;
            }
        }
        Matcher t = REPEATING.matcher(text);
        while (t.find()) {
            if (enclosing(blocks, t.start()).stream().anyMatch(h -> JOIN.matcher(h).find())) {
                out.add(new Finding("task-leak", where(name, text, t.start()), "a repeating task is started in a player join handler, "
                        + "so every join starts another that nothing stops", "keep one task for all players, or keep the handle and cancel it on quit"));
                break;
            }
        }
        Matcher rt = REPEATING.matcher(text);
        while (!STOPS.matcher(text).find() && rt.find()) {
            String method = roundMethod(blocks, rt.start());
            // "-".repeat(30) builds a banner line in many a round start; it is String.repeat, not a timer.
            if (method != null && text.charAt(Math.max(0, rt.start() - 1)) != '"') {
                out.add(new Finding("round-timer", where(name, text, rt.start()), "a repeating task is started in " + method
                        + " and nothing cancels the previous one, so each restart adds another timer (a countdown ticks twice as fast after one restart)",
                        "keep the task in a field and cancel it before starting a new one, and when the round ends"));
                break;
            }
        }
        Matcher ni = NEW_INSTANCE.matcher(text);
        while (!instanceRemoved && ni.find()) {
            String method = roundMethod(blocks, ni.start());
            if (method != null) {
                out.add(new Finding("round-instance", where(name, text, ni.start()), "a new instance or world is made every round (in " + method
                        + ") and the old one is never removed, so each restart keeps another world in memory and ticking",
                        "unregister the previous instance (unregisterInstance / unloadWorld) when the round ends, or reuse one and reset its blocks"));
                break;
            }
        }
        Matcher rl = REGISTER.matcher(text);
        while (!listenerRemoved && rl.find()) {
            String method = roundMethod(blocks, rl.start());
            if (method != null) {
                out.add(new Finding("round-listener", where(name, text, rl.start()), "a listener is registered every round (in " + method
                        + ") and never removed, so after a restart each event is handled twice",
                        "register once at startup and check the round state inside, or keep the round's EventNode and remove it when the round ends"));
                break;
            }
        }
        Matcher cc = COMMAND_CLASS.matcher(text);
        // Minestom answers input no syntax matches only through the default executor; Paper prints plugin.yml's usage itself.
        if (family.equals("minestom") && cc.find() && text.contains("addSyntax(") && !text.contains("setDefaultExecutor(")) {
            out.add(new Finding("command-usage", where(name, text, cc.start()), "command " + cc.group(1) + " has syntaxes but no default executor: "
                    + "a player who types it without the right arguments gets no answer",
                    "setDefaultExecutor((sender, ctx) -> sender.sendMessage(<usage in your own words>))"));
        }
        Matcher in = STDIN.matcher(text);
        // On Minestom the MSC agent's Console reads stdin (ADR 0073); a second reader takes lines meant for it.
        if (family.equals("minestom") && in.find()) {
            out.add(new Finding("stdin-reader", where(name, text, in.start()), "reads standard input, which the MSC agent's console already reads: "
                    + "lines the agent should get (server_command, stop) can go to your reader instead",
                    "register the command with MinecraftServer.getCommandManager() and drop the reader"));
        }
        Matcher uc = CHUNK_USE.matcher(text);
        // Checked in Minestom 2026.10.07-26.2: getBlock throws "Unloaded chunk", a block batch skips the chunk with a log
        // warning, setBlock loads the chunk itself unless auto chunk load is off, a generator unit runs inside chunk loading.
        while (family.equals("minestom") && !CHUNK_LOADS.matcher(text).find() && uc.find()) {
            String call = uc.group();
            if (call.contains("apply") && !batchReceiver(text, uc.start()) || call.contains("setBlock") && !text.contains("enableAutoChunkLoad(false")
                    || text.startsWith("modifier()", Math.max(0, uc.start() - 10))) {
                continue;
            }
            String method = startupMethod(text, blocks, uc.start());
            if (method != null) {
                out.add(new Finding("unloaded-chunk", where(name, text, uc.start()), "uses blocks in " + method + " at startup, where no chunk is "
                        + "loaded yet: Minestom's getBlock throws Unloaded chunk, a block batch skips those chunks with only a log warning, "
                        + "and setBlock fails with auto chunk load off",
                        "load the chunks first: instance.loadChunk(cx, cz) for each chunk you touch, then use the blocks when the futures complete"));
                break;
            }
        }
        for (Block h : blocks) {
            Matcher ev = PER_HAND.matcher(h.header());
            if (ev.find() && !readsHand(h, text.substring(h.start(), h.end()))) {
                out.add(new Finding("interact-hand", where(name, text, h.start()), "handles " + ev.group()
                        + " without checking the hand: it fires once per hand, so a real client can run it twice per click (the test bot sends one)",
                        "return unless the hand is the main hand (" + mainHand(ev.group(), family) + "), or handle both on purpose"));
                break;
            }
        }
        Matcher w = WORLD_CHANGE.matcher(text);
        while (w.find()) {
            if (enclosing(blocks, w.start()).stream().anyMatch(h -> COMMAND.matcher(h).find())
                    && !yamlPermission && !PERMISSION.matcher(text).find()) {
                out.add(new Finding("permission", where(name, text, w.start()), "a command changes the world (" + w.group().replaceAll("[(\\\\]", "")
                        + ") and the file has no permission check, so every player can run it", "add a permission check: " + permission(family)));
                break;
            }
        }
        Matcher k = PLAYER_KEY.matcher(text);
        if (joinOrQuit && k.find()) {
            out.add(new Finding("player-key", where(name, text, k.start()), "per-player state (" + k.group(1) + ") is keyed by the Player object: "
                    + "a player who rejoins is a new object, so their state is lost and the old one is kept in memory",
                    "key it by the player's UUID (" + (k.group().contains("ServerPlayerEntity") ? "getUuid()" : switch (family) {
                        case "minestom" -> "getUuid()";
                        case "fabric", "neoforge", "forge" -> "getUUID()";
                        default -> "getUniqueId()";
                    })
                    + "); remove entries in the quit handler only for state that should end when they leave"));
        }
        Matcher p = POOL.matcher(text);
        if (p.find() && !STOPS.matcher(text).find()) {
            out.add(new Finding("task-leak", where(name, text, p.start()), "a timer or thread pool is created and never cancelled or shut down, "
                    + "so it keeps running after the plugin or mod stops", "shut it down in the stop hook (" + stopHook(family) + ")"));
        }
    }

    private static void projectChecks(Map<Path, String> files, Map<Path, Set<String>> okChecks, String all, String family, List<Finding> out) {
        // Paper cancels a plugin's tasks itself on disable, so a repeating task is only flagged where each join starts one.
        Matcher s = STATE.matcher(all);
        String field = null;
        while (s.find()) {
            if (STATE_NAME.matcher(s.group(1)).find() && !TRANSIENT_NAME.matcher(s.group(1)).find()) {
                field = s.group(1);
                break;
            }
        }
        if (field == null) {
            return;
        }
        for (Map.Entry<Path, String> e : files.entrySet()) {
            if (okChecks.get(e.getKey()).contains("state")) {
                continue;
            }
            Matcher m = Pattern.compile("\\b" + field + "\\s*(?:=|;)").matcher(e.getValue());
            if (!m.find() || !STATE.matcher(e.getValue()).find()) {
                continue;
            }
            String where = where(e.getKey().getFileName().toString(), e.getValue(), m.start());
            if (!PERSISTS.matcher(all).find()) {
                out.add(new Finding("state", where, "game state (" + field + ") lives only in memory and is lost at every restart if it must survive one",
                        "save it to a file or the platform's data store and load it at startup, " + stopHook(family)));
            } else if (!FRAMEWORK_SAVE.matcher(all).find() && !savesOnShutdown(all)) {
                out.add(new Finding("state", where, "game state (" + field + ") is saved somewhere but nothing saves it when the server stops, "
                        + "so changes since the last save are lost", "save it in the stop hook (" + stopHook(family) + ")"));
            }
            return;
        }
    }

    private static boolean savesOnShutdown(String text) {
        List<Block> blocks = blocks(text);
        Matcher m = SHUTDOWN.matcher(text);
        while (m.find()) {
            int i = m.end();
            while (i < text.length() && text.charAt(i) != '{' && text.charAt(i) != ';') {
                i++;
            }
            int to = i;
            for (Block b : blocks) {
                if (b.start() == i) {
                    to = b.end();
                    break;
                }
            }
            if (SAVES.matcher(text.substring(m.start(), Math.min(text.length(), to + 1))).find()) {
                return true;
            }
        }
        return false;
    }

    /** Whether a per-hand handler's body reads the hand, cancels, or (Fabric) uses its hand parameter. */
    private static boolean readsHand(Block handler, String body) {
        Matcher param = FABRIC_HAND.matcher(handler.header());
        return READS_HAND.matcher(body).find() || param.find() && Pattern.compile("\\b" + param.group(1) + "\\b").matcher(body).find();
    }

    private static String mainHand(String event, String family) {
        if (event.startsWith("Use")) {
            return "if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;";
        }
        if (event.startsWith("PlayerInteract") && !event.contains(".") && !family.equals("forge") && !family.equals("neoforge")) {
            return "if (event.getHand() != EquipmentSlot.HAND) return;";
        }
        return event.startsWith("Player") && !event.startsWith("PlayerInteract")
                ? "if (event.getHand() != PlayerHand.MAIN) return;" : "if (event.getHand() != InteractionHand.MAIN_HAND) return;";
    }

    /** The headers of the blocks around {@code pos}, outermost first. */
    private static List<String> enclosing(List<Block> blocks, int pos) {
        List<String> out = new ArrayList<>();
        for (Block b : blocks) {
            if (b.start() < pos && pos < b.end()) {
                out.add(b.header());
            }
        }
        return out;
    }

    /** The innermost method around {@code pos} when its name says it starts or resets a round, else null. */
    private static String roundMethod(List<Block> blocks, int pos) {
        List<String> headers = enclosing(blocks, pos);
        for (int i = headers.size() - 1; i >= 0; i--) {
            Matcher m = METHOD.matcher(headers.get(i));
            if (m.find() && !CONTROL.matcher(m.group(1)).matches() && Character.isLowerCase(m.group(1).charAt(0))) {
                return ROUND.matcher(m.group(1)).find() ? m.group(1) : null;
            }
        }
        return null;
    }

    /**
     * The call whose lambda runs {@code pos} on another thread, judged innermost call first, or null when there is none or a
     * hop back to the server thread comes first.
     */
    private static String asyncCall(String text, int pos) {
        List<Integer> open = new ArrayList<>();
        for (int i = 0; i < pos; i++) {
            if (text.charAt(i) == '(') {
                open.add(i);
            } else if (text.charAt(i) == ')' && !open.isEmpty()) {
                open.remove(open.size() - 1);
            }
        }
        for (int k = open.size() - 1; k >= 0; k--) {
            int paren = open.get(k);
            int from = paren;
            while (from > 0 && Character.isJavaIdentifierPart(text.charAt(from - 1))) {
                from--;
            }
            String call = text.substring(from, paren);
            String receiver = qualifier(text, from);
            if (SYNC_CALL.matcher(call).matches()) {
                return null;
            }
            if (call.matches("execute|submit|run|runDelayed|runAtFixedRate|runNow")) {
                if (receiver.contains("Async")) {
                    return call;
                }
                // Folia's global, region and entity schedulers, and a modded server's own executor.
                if (MAIN_EXECUTOR.matcher(receiver).find() || receiver.contains("Scheduler")) {
                    return null;
                }
                if (!call.startsWith("run")) {
                    return "an executor's " + call;
                }
            } else if (call.endsWith("Async") && call.startsWith("then")) {
                if (MAIN_EXECUTOR.matcher(lastArgument(text, paren)).find()) {
                    return null;
                }
                return call;
            } else if (ASYNC_CALL.matcher(call).matches()) {
                return call;
            } else if (call.equals("Thread") && text.substring(Math.max(0, from - 8), from).matches("(?s).*\\bnew\\s+")) {
                return "new Thread";
            } else if (CONTINUATION.matcher(call).matches() && ASYNC_CALL.matcher(receiver).find()) {
                // A plain continuation runs on the thread that completed the async stage.
                return call + " after an async stage";
            }
        }
        return null;
    }

    /** The receiver chain written before the call name at {@code from}, such as {@code Bukkit.getScheduler().}; "" when there is none. */
    private static String qualifier(String text, int from) {
        int i = from;
        while (i > 0) {
            char c = text.charAt(i - 1);
            if (Character.isJavaIdentifierPart(c) || c == '.' || Character.isWhitespace(c)) {
                i--;
            } else if (c == ')') {
                int depth = 0;
                do {
                    char d = text.charAt(--i);
                    depth += d == ')' ? 1 : d == '(' ? -1 : 0;
                } while (depth > 0 && i > 0);
            } else {
                break;
            }
        }
        return text.substring(i, from).strip();
    }

    /** The last top-level argument of the call opened at {@code paren}, or "" when it has fewer than two. */
    private static String lastArgument(String text, int paren) {
        int depth = 0;
        int comma = -1;
        for (int i = paren + 1; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '(' || c == '{' || c == '[') {
                depth++;
            } else if (c == ')' || c == '}' || c == ']') {
                if (depth-- == 0) {
                    return comma < 0 ? "" : text.substring(comma + 1, i);
                }
            } else if (c == ',' && depth == 0) {
                comma = i;
            }
        }
        return "";
    }

    /** Whether the call at {@code dot} is made on a block or chunk batch: a name declared as one, or a new batch. */
    private static boolean batchReceiver(String text, int dot) {
        int statement = Math.max(text.lastIndexOf(';', dot), Math.max(text.lastIndexOf('{', dot), text.lastIndexOf('}', dot)));
        String receiver = text.substring(statement + 1, dot).strip();
        if (NEW_BATCH.matcher(receiver).find()) {
            return true;
        }
        receiver = receiver.replaceAll("(?s).*?(\\w+)$", "$1");
        Matcher d = BATCH_DECL.matcher(text);
        while (d.find()) {
            if (receiver.equals(d.group(1) != null ? d.group(1) : d.group(2))) {
                return true;
            }
        }
        return false;
    }

    /** The innermost method around {@code pos} when its name says it runs at startup, else null; code in a lambda runs later. */
    private static String startupMethod(String text, List<Block> blocks, int pos) {
        int statement = Math.max(text.lastIndexOf(';', pos), Math.max(text.lastIndexOf('{', pos), text.lastIndexOf('}', pos)));
        if (text.substring(statement + 1, pos).contains("->")) {
            return null;
        }
        // Innermost block first: blocks() lists a block when it closes.
        List<String> headers = enclosing(blocks, pos);
        for (int i = 0; i < headers.size(); i++) {
            if (headers.get(i).endsWith("->")) {
                return null;
            }
            Matcher m = METHOD.matcher(headers.get(i));
            if (m.find() && !CONTROL.matcher(m.group(1)).matches() && Character.isLowerCase(m.group(1).charAt(0))) {
                return STARTUP.matcher(m.group(1)).find() ? m.group(1) : null;
            }
        }
        return null;
    }

    /** Every braced block with the statement text before its brace; the text has no comments or strings. */
    static List<Block> blocks(String text) {
        List<Block> out = new ArrayList<>();
        List<int[]> open = new ArrayList<>();
        List<String> headers = new ArrayList<>();
        int from = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '{') {
                open.add(new int[] {i});
                headers.add(text.substring(from, i).replaceAll("\\s+", " ").trim());
                from = i + 1;
            } else if (c == '}' && !open.isEmpty()) {
                int[] o = open.remove(open.size() - 1);
                out.add(new Block(headers.remove(headers.size() - 1), o[0], i));
                from = i + 1;
            } else if (c == ';') {
                from = i + 1;
            }
        }
        return out;
    }

    private static String where(String name, String text, int pos) {
        int line = 1;
        for (int i = 0; i < pos; i++) {
            if (text.charAt(i) == '\n') {
                line++;
            }
        }
        return name + ":" + line;
    }

    /** Comments and string or char literal contents become spaces; offsets and line breaks stay. */
    static String blank(String s) {
        StringBuilder b = new StringBuilder(s);
        int i = 0;
        while (i < b.length()) {
            char c = b.charAt(i);
            if (s.startsWith("//", i)) {
                for (; i < b.length() && b.charAt(i) != '\n'; i++) {
                    b.setCharAt(i, ' ');
                }
            } else if (s.startsWith("/*", i)) {
                int end = s.indexOf("*/", i + 2);
                end = end < 0 ? b.length() : end + 2;
                for (; i < end; i++) {
                    if (b.charAt(i) != '\n') {
                        b.setCharAt(i, ' ');
                    }
                }
            } else if (c == '"' || c == '\'') {
                boolean block = s.startsWith("\"\"\"", i);
                int end = i + (block ? 3 : 1);
                while (end < b.length() && !(block ? s.startsWith("\"\"\"", end) : s.charAt(end) == c)) {
                    end += s.charAt(end) == '\\' ? 2 : 1;
                    if (!block && end < s.length() && s.charAt(end) == '\n') {
                        break;
                    }
                }
                for (int k = i + 1; k < Math.min(end, b.length()); k++) {
                    if (b.charAt(k) != '\n') {
                        b.setCharAt(k, ' ');
                    }
                }
                i = end + (block ? 3 : 1);
            } else {
                i++;
            }
        }
        return b.toString();
    }

    private static String family(String all) {
        return all.contains("com.velocitypowered") ? "velocity" : all.contains("net.md_5.bungee") ? "waterfall"
                : all.contains("net.minestom") ? "minestom" : all.contains("net.neoforged") ? "neoforge"
                : all.contains("net.minecraftforge") ? "forge" : all.contains("net.fabricmc") || all.contains("org.quiltmc") ? "fabric"
                : all.contains("org.bukkit") || all.contains("io.papermc") ? "paper" : "";
    }

    private static String off(String family) {
        return switch (family) {
            case "paper" -> "off the main thread (Bukkit.getScheduler().runTaskAsynchronously, Folia getAsyncScheduler().runNow)";
            case "fabric", "neoforge", "forge" -> "off the server thread (CompletableFuture.supplyAsync) and apply the result with server.execute(...)";
            case "minestom" -> "on a virtual thread or CompletableFuture.runAsync and apply the result in a scheduler task";
            default -> "on another thread";
        };
    }

    private static String permission(String family) {
        return switch (family) {
            case "paper" -> "sender.hasPermission(\"yourplugin.cmd\") or Brigadier .requires(...), and declare it in plugin.yml";
            case "fabric", "neoforge", "forge" -> "Brigadier .requires(source -> source.hasPermission(2)) on the command";
            case "minestom" -> "a command condition (setCondition) or a check of the sender's own permission";
            case "velocity", "waterfall" -> "check source.hasPermission(\"yourplugin.cmd\") before acting";
            default -> "a permission or operator check before the change";
        };
    }

    private static String stopHook(String family) {
        return switch (family) {
            case "paper" -> "onDisable";
            case "fabric" -> "ServerLifecycleEvents.SERVER_STOPPING";
            case "neoforge", "forge" -> "ServerStoppingEvent";
            case "minestom" -> "SchedulerManager.buildShutdownTask";
            case "velocity" -> "ProxyShutdownEvent";
            case "waterfall" -> "onDisable";
            default -> "the platform's shutdown hook";
        };
    }
}
