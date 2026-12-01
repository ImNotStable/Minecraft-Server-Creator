package io.github.imnotstable.msc.core.tools;

import io.github.imnotstable.msc.bot.Bot;
import io.github.imnotstable.msc.bot.Bots;
import io.github.imnotstable.msc.bot.Screen;
import io.github.imnotstable.msc.core.CoreConfig;
import io.github.imnotstable.msc.core.agent.AgentHub;
import io.github.imnotstable.msc.core.building.Things;
import io.github.imnotstable.msc.core.tool.Args;
import io.github.imnotstable.msc.core.tool.Budget;
import io.github.imnotstable.msc.core.tool.Schema;
import io.github.imnotstable.msc.core.tool.Tool;
import io.github.imnotstable.msc.core.tool.ToolException;
import io.github.imnotstable.msc.core.tool.ToolRegistry;
import io.github.imnotstable.msc.core.world.GameObjectives;
import io.github.imnotstable.msc.core.world.Walk;
import io.github.imnotstable.msc.core.world.WorldService;
import io.github.imnotstable.msc.core.server.Platform;
import io.github.imnotstable.msc.core.server.ProxyForwarding;
import io.github.imnotstable.msc.core.server.ServerManager;
import io.github.imnotstable.msc.process.ServerAddress;
import io.github.imnotstable.msc.process.ServerPropertiesFile;
import io.github.imnotstable.msc.protocol.op.Ops;
import io.github.imnotstable.msc.protocol.world.BlockGrid;
import io.github.imnotstable.msc.protocol.world.BlockPos;
import io.github.imnotstable.msc.protocol.world.Region;
import io.github.imnotstable.msc.renderer.HudOverlay;
import io.github.imnotstable.msc.renderer.Marker;
import io.github.imnotstable.msc.renderer.RenderResult;
import io.github.imnotstable.msc.renderer.View;
import io.github.imnotstable.msc.renderer.WorldRenderer;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** A headless test player, so the AI can play what it built: walk, jump gaps, press buttons, fight, and read back. */
public final class PlayerTools implements AutoCloseable {
    /** Blocks around the two ends a walk route may wander through. */
    private static final int ROUTE_MARGIN = 16;
    /** How far from where the bot thinks it stands the agent looks for it: the server's position may lag a little. */
    static final int LOCATE_REACH = 4;
    static final String DEFAULT_BOT = "MscTester";
    private static final String PLAYER = "minecraft:player";
    /** In the workspace's .msc folder: every name player_test joined as, one per line; server_export drops them. */
    static final String BOTS_FILE = "test-bots.txt";
    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_]{3,16}");
    /** An action line for one bot: "Ann: walk 10,1,5". */
    private static final Pattern FOR_BOT = Pattern.compile("([A-Za-z0-9_]{3,16}):\\s*(.*)");
    private static final Pattern WAIT = Pattern.compile("(?is)wait(?:[\\s,].*)?");
    private static final Pattern LISTENING = Pattern.compile(
            "(?:Starting Minecraft server on|Minestom listening on) ([^\\s]+):([0-9]{1,5})\\s*$");
    /** Test players joined at once (ADR 0142). */
    static final int MAX_BOTS = 8;
    private final CoreConfig config;
    private final AgentHub hub;
    private final ServerManager server;
    private final WorldService worlds;
    private final WorldBackups backups;
    /**
     * Guards {@link #players} and {@link #closed}, never held across network I/O: {@link #close()} takes only this, so
     * it does not wait for a running player_test (which holds this object's monitor for its whole run).
     */
    private final Object slot = new Object();
    /** The joined test players by lowercased name, in joining order. */
    private final Map<String, Bot> players = new LinkedHashMap<>();
    private boolean closed;
    /** One PlayerTools instance owns one workspace session. */
    private boolean objectivesNudgeShown;
    private Instant playedLaunch;
    private static final String OBJECTIVES_NUDGE = "no game objectives declared: msc_status objectives=\"name: check\" "
            + "lets each run and dev_cycle say what a bot has reached (guide=game)";
    private final WorldRenderer renderer;

    PlayerTools(CoreConfig config, AgentHub hub, ServerManager server, WorldService worlds, WorldBackups backups) {
        this.config = config;
        this.hub = hub;
        this.server = server;
        this.worlds = worlds;
        this.backups = backups;
        this.renderer = WorldTools.renderer(config);
    }

    public void register(ToolRegistry registry) {
        registry.addImage("player_test",
                "Up to " + MAX_BOTS + " bots. Steps, damage, deaths, chat, HUD.",
                Schema.of().opt("actions", "strings", "\"Ann: jump\" runs on bot Ann. goto x,y,z|forward ticks [sprint] "
                                + "[jump], walk x,y,z (route), jump, look yaw pitch, lookat x,y,z, wait ticks, until chat|title|"
                                + "actionbar|sidebar|bossbar text|health<=N|near x,y,z|dead, use "
                                + "[x,y,z], attack|interact [type|name] (bare: not your fellow bots), click menu-slot|chat-text, slot 1-9, say text, "
                                + "/command, tp x,y,z, entities, inventory, hud, view (up to 4 images), close")
                        .opt("name", "string", "Bot of unnamed lines. Default MscTester")
                        .opt("join", "strings", "More bots")
                        .opt("gamemode", "string", "survival, adventure, creative. Default: the game's")
                        .opt("leave", "boolean", "Disconnect its bots after")
                        .opt("fresh", "boolean", "Reset its bots first: scores, items, xp, health, spawn")
                        .opt("save", "string", "Save playtests/<name>.txt (attack misses OK)")
                        .opt("replay", "string", "Run saved actions")
                        .opt("project", "string", "Save/replay project (default .)"),
                this::run);
    }

    private synchronized Tool.Output run(Args args) throws Exception {
        String save = args.str("save", null);
        String replay = args.str("replay", null);
        Playtest playtest = null;
        try {
            if (replay != null && (save != null || args.has("actions"))) {
                throw new ToolException("give replay or actions (with optional save)");
            }
            List<String> actions = args.strings("actions");
            Path file = null;
            if (save != null || replay != null) {
                Path project = args.path("project", ".", config.inWorkspace());
                file = Playtest.file(project, save != null ? save : replay);
                if (replay != null) {
                    actions = Playtest.read(file);
                } else if (actions.isEmpty()) {
                    throw new ToolException("give actions to save");
                }
            }
            playtest = new Playtest(actions);
            RunReport result = runActions(actions, args.strings("join"), args.str("name", DEFAULT_BOT),
                    args.str("gamemode", null), args.bool("fresh", false), args.bool("leave", false),
                    args.has("actions") || replay != null, playtest, true);
            String failure = playtest.failure();
            String saved = replay != null && playtest.hasMisses() ? "replay: " + playtest.missCount() + "\n" : "";
            if (save != null) {
                if (failure == null) {
                    Playtest.save(file, playtest.toSave());
                    // Absolute: the project argument defaults to the workspace, so a relative path left testers looking in the wrong folder.
                    saved = "saved: " + file.toAbsolutePath().normalize().toString().replace('\\', '/') + "\n";
                } else {
                    saved = "playtest not saved: " + failure + "\n";
                }
            }
            boolean nudge = failure == null && !result.proxy() && !objectivesNudgeShown
                    && worlds.objectives().isEmpty();
            Tool.Output output = result.output(saved, nudge ? OBJECTIVES_NUDGE : "");
            objectivesNudgeShown |= nudge;
            return output;
        } catch (InterruptedException e) {
            throw e;
        } catch (Exception e) {
            if (save != null) {
                String reason = Steps.reason(e);
                throw new ToolException("playtest not saved: " + (playtest == null ? reason : playtest.refused(reason)));
            }
            if (replay != null && e instanceof IOException io) {
                throw new ToolException("cannot replay " + replay + ": " + Steps.reason(io));
            }
            throw e;
        }
    }

    synchronized boolean playedSinceStart() {
        return playedLaunch != null && playedLaunch.equals(server.startedAt());
    }

    record SavedRun(String summary, boolean failed) {
    }

    synchronized SavedRun runSaved(Path file) throws InterruptedException {
        long start = System.nanoTime();
        Playtest playtest = null;
        String result;
        boolean failed;
        try {
            List<String> actions = Playtest.read(file);
            playtest = new Playtest(actions);
            runActions(actions, List.of(), DEFAULT_BOT, null, true, true, true, playtest, false);
            result = playtest.failure();
            failed = result != null;
            if (result == null) {
                result = "ok (" + actions.size() + (actions.size() == 1 ? " step, " : " steps, ")
                        + LogText.seconds((System.nanoTime() - start) / 1_000_000)
                        + (playtest.hasMisses() ? ", " + playtest.missCount() : "") + ")";
            }
        } catch (InterruptedException e) {
            throw e;
        } catch (Exception e) {
            result = playtest == null ? Steps.reason(e) : playtest.refused(Steps.reason(e));
            failed = true;
        }
        return new SavedRun(Playtest.summary(file, result), failed);
    }

    private RunReport runActions(List<String> actions, List<String> join, String name, String gamemode,
                                 boolean fresh, boolean leave, boolean actionsGiven, Playtest playtest,
                                 boolean showViews) throws Exception {
        synchronized (slot) {
            if (closed) {
                throw ToolException.workspaceClosed("player_test did not run");
            }
        }
        // Behind a proxy with a network (ADR 0088) the player joins the proxy, which has no agent: no block view.
        boolean proxy = Platform.current(config).proxy();
        // The same reason as the world tools give (#705, #723), else that this session's server has no agent (yet).
        boolean connected = proxy || hub.current() != null;
        String refused = proxy ? null : connected ? hub.stopping() : hub.refusal();
        if (!connected || refused != null) {
            throw new ToolException(refused != null ? refused
                    : "the server is not running with the agent. Start it with server_start first.");
        }
        if (actions.isEmpty() && join.isEmpty()) {
            throw new ToolException("actions is empty" + (actionsGiven ? "" : ": give actions, or join to only join"));
        }
        for (String n : concat(List.of(name), join)) {
            if (!NAME.matcher(n).matches()) {
                throw new ToolException("name must be 3 to 16 letters, digits or _: " + n);
            }
        }
        ScriptTurns script;
        try {
            script = turns(actions, name);
        } catch (IllegalArgumentException e) {
            throw new ToolException(e.getMessage());
        }
        List<Turn> turns = script.turns();
        // This call's bots, first spelling kept: the ones that act in order, then the ones only joined.
        Map<String, String> bots = new LinkedHashMap<>();
        turns.forEach(t -> bots.putIfAbsent(key(t.bot()), t.bot()));
        join.forEach(n -> bots.putIfAbsent(key(n), n));
        List<String> steps = turns.stream().flatMap(t -> t.lines().stream()).toList();
        // No game mode given: keep the one the game gives its players, which is what a play-test should see.
        if (gamemode != null && !List.of("survival", "adventure", "creative").contains(gamemode)) {
            throw new ToolException("gamemode must be survival, adventure or creative");
        }
        if (fresh && proxy) {
            throw new ToolException("fresh needs the backend's vanilla commands; behind the proxy reset with "
                    + "server_command \"@<backend> ...\"");
        }
        if (proxy) {
            if (gamemode != null) {
                throw new ToolException("gamemode is set on a backend behind the proxy: server_command \"@<backend> "
                        + "gamemode " + gamemode + " " + bots.values().iterator().next() + "\"");
            }
            for (String a : steps) {
                if (a.matches("(?i)(goto|walk|forward|jump)\\b.*")) {
                    throw new ToolException("\"" + a + "\": through the proxy the test player sees no blocks "
                            + "(the proxy has no agent), so it does not walk or jump; tp, /commands, use, interact, "
                            + "click, say, hud and inventory work");
                }
            }
        }
        // Every action is read before anything happens (#717): a refusal leaves no player joined, dropped, made op or
        // switched to another game mode, as build_batch checks every block name before it places one.
        try {
            playtest.check(steps);
        } catch (IllegalArgumentException e) {
            throw new ToolException(e.getMessage());
        }
        // Bots that left on their own are forgotten; the rest stay joined, so a call may not pass the cap (ADR 0142).
        Map<String, Bot> live = live();
        Set<String> after = new LinkedHashSet<>(live.keySet());
        after.addAll(bots.keySet());
        if (after.size() > MAX_BOTS) {
            throw new ToolException(after.size() + " test players; at most " + MAX_BOTS + " stay joined at once. "
                    + "Joined now: " + String.join(", ", live.values().stream().map(Bot::name).toList())
                    + ". Disconnect some first: player_test join=[\"<name>\"] leave=true");
        }
        // A player that uses, attacks or runs commands may change the world: a backup first, as for build_batch.
        String backup = proxy ? "" : steps.stream().anyMatch(a -> a.matches("(use|attack|interact)\\b.*"))
                ? backups.beforeEdit() : backups.beforeCommands(String.join("\n",
                        steps.stream().filter(a -> a.startsWith("/")).toList()));
        // The overworld; the test player asks worldOf which world the server put it in, else goes by the dimension.
        // Behind a proxy: none, so the player stands where the server puts it.
        List<String> worlds = proxy ? List.of() : hub.call(Ops.SERVER_INFO, new Ops.Empty()).worlds();
        String world = proxy ? null : worlds.isEmpty() ? "world" : worlds.getFirst();
        StringBuilder out = new StringBuilder(backup.isEmpty() ? "" : backup + "\n");
        Map<String, Bot> playing = new LinkedHashMap<>();
        AtomicInteger stepNumber = new AtomicInteger();
        Set<Integer> unconfirmedPorts = new LinkedHashSet<>();
        Instant launch = server.startedAt();
        try {
            for (Map.Entry<String, String> b : bots.entrySet()) {
                Bot bot = live.get(b.getKey());
                boolean joinedThisCall = bot == null;
                if (joinedThisCall) {
                    bot = joining.join(b.getValue(), proxy, gamemode, out, unconfirmedPorts);
                    List<Integer> unnamed = script.unnamedLines();
                    if (b.getValue().equalsIgnoreCase(name) && !unnamed.isEmpty()
                            && join.stream().noneMatch(name::equalsIgnoreCase)) {
                        int first = unnamed.getFirst();
                        out.append("; ").append(name).append(" joined for ").append(unnamed.size())
                                .append(unnamed.size() == 1 ? " unnamed line" : " unnamed lines")
                                .append(" (line ").append(first + 1).append(": ").append(actions.get(first).strip())
                                .append("); name ").append(unnamed.size() == 1 ? "it" : "them").append(" to keep it out");
                    }
                    out.append('\n');
                } else {
                    bot.clearSeen(); // seen objectives count this call's screens, a new bot's join included
                }
                playing.put(b.getKey(), bot);
                playedLaunch = launch;
                if (!fresh) {
                    bot.startScript(stepNumber, joinedThisCall);
                }
                if (!joinedThisCall && gamemode != null && !proxy) {
                    // Already joined: said only when the mode was not set, so the actions are not read as in that
                    // mode (#626).
                    String mode = gamemode(gamemode, bot.name());
                    if (!mode.equals(gamemode)) {
                        out.append(bot.name()).append(": ").append(mode).append('\n');
                    }
                }
            }
            if (fresh) {
                out.append(Platform.current(config) == Platform.MINESTOM ? freshMinestom(playing, gamemode, unconfirmedPorts)
                        : fresh(playing, gamemode, unconfirmedPorts)).append('\n');
                playing.values().forEach(bot -> bot.startScript(stepNumber, true));
            }
            for (int port : unconfirmedPorts) {
                out.append("the server on port ").append(port)
                        .append(" is not this project's dev server (its agent saw no join): ")
                        .append("stop the other server or check the port\n");
            }
            Set<String> mates = live().values().stream().map(Bot::name).collect(java.util.stream.Collectors.toSet());
            playing.values().forEach(bot -> bot.fellows(mates));
            // Block, item and score objectives already met count only if this run changes them (ADR 0132).
            List<GameObjectives.Probe> probes = proxy ? List.of()
                    : playing.values().stream().map(bot -> probe(bot, world)).toList();
            Set<String> metBefore = proxy ? Set.of() : this.worlds.objectives().metBefore(probes);
            TurnReports reports = new TurnReports(playing.size() > 1);
            Set<String> played = new HashSet<>();
            Views views = new Views(showViews ? steps : List.of(), world, proxy);
            for (Turn t : turns) {
                Bot bot = playing.get(key(t.bot()));
                play(bot, t.lines(), world, reports, out, playtest, views);
                played.add(key(t.bot()));
            }
            for (Map.Entry<String, Bot> b : playing.entrySet()) {
                if (!played.contains(b.getKey())) {
                    play(b.getValue(), List.of(), world, reports, out, playtest, views); // joined only: what it saw and where it stands
                }
            }
            // Which declared objectives this run reached (ADR 0132); behind a proxy there is no agent to check with.
            String goals = proxy ? "" : this.worlds.objectives().record(probes, metBefore);
            String left = null;
            if (leave) {
                playing.values().forEach(this::drop);
                left = playing.size() == 1 ? "left the server" : String.join(", ", playing.values().stream()
                        .map(Bot::name).toList()) + " left the server";
            }
            return views.report(out, reports, goals, left);
        } finally {
            playing.values().forEach(Bot::endScript);
            if (leave) {
                // Include a bot adopted before a join or a fresh rejoin failed.
                Map<String, Bot> joined = live();
                bots.keySet().forEach(n -> {
                    Bot bot = joined.get(n);
                    if (bot != null) {
                        drop(bot);
                    }
                });
            }
        }
    }

    static final String VIEW_CAPTION = "approximate client screen: entities this client saw at each view step "
            + "(numbered dots), pixel font; no health/xp bars or crosshair";
    private static final int MAX_VIEWS = 4;

    private record RunReport(StringBuilder body, TurnReports reports, String goals, String captions, String left,
                             boolean proxy, List<byte[]> images, int tokens) {
        Tool.Output output(String heading, String nudge) {
            String ending = lines(reports.summary(), goals, left, nudge);
            String text = reportText(heading + captions, body, ending, reports, Budget.DEFAULT_CHARS);
            return new Tool.Output(text, tokens, images);
        }
    }

    /** Keeps the final state, timings and objectives outside the part of the report that can be cut. */
    private static String reportText(String heading, StringBuilder out, String ending, TurnReports reports, int cap) {
        String body = out.toString().stripTrailing();
        int endingLength = ending.isEmpty() ? 0 : ending.length() + 1;
        if (heading.length() + body.length() + endingLength > cap && reports.multi) {
            ending = lines(reports.finalStatuses(), ending);
        }
        return new Budget.Parts().add(heading).cut(n -> Budget.truncate(body, n, FEWER))
                .text(cap, ending.isEmpty() ? null : ending, FEWER);
    }

    private static String lines(String... parts) {
        StringJoiner joined = new StringJoiner("\n");
        for (String part : parts) {
            if (part != null && !part.isEmpty()) {
                joined.add(part);
            }
        }
        return joined.toString();
    }

    private static final class TurnReports {
        private final boolean multi;
        private final Set<String> chat = new HashSet<>();
        private final Map<String, Bot.Status> statuses = new LinkedHashMap<>();
        private final Map<String, Bot.Timing> timings = new LinkedHashMap<>();
        private boolean stepped;

        TurnReports(boolean multi) {
            this.multi = multi;
        }

        void append(StringBuilder out, String name, Bot.TurnReport report, boolean hasSteps) {
            stepped |= hasSteps;
            Bot.Status status = report.status();
            Bot.Status previous = status == null ? null : statuses.put(name, status);
            if (report.timing() != null) {
                timings.merge(name, report.timing(), Bot.Timing::plus);
            }
            if (multi) {
                line(out, "[" + name + "]");
            }
            line(out, multi ? sharedChat(report.text(), chat) : report.text());
            if (multi && status != null && !status.sameState(previous)) {
                line(out, status.line());
            }
        }

        String finalStatuses() {
            return String.join("\n", statuses.values().stream().map(Bot.Status::line).toList());
        }

        String summary() {
            StringJoiner summary = new StringJoiner("\n");
            if (!multi && !statuses.isEmpty()) {
                summary.add(finalStatuses());
            }
            timings.forEach((name, timing) -> {
                String line = timing.line(multi ? name + ", " : "", multi || stepped);
                if (!line.isEmpty()) {
                    summary.add(line);
                }
            });
            return summary.toString();
        }

        private static void line(StringBuilder out, String text) {
            if (!text.isEmpty()) {
                if (!out.isEmpty() && out.charAt(out.length() - 1) != '\n') {
                    out.append('\n');
                }
                out.append(text);
            }
        }
    }

    private record PlayerView(RenderResult image, String markerLine) {
    }

    private record ViewFrame(int number, int step, Screen shot, BlockGrid blocks, List<Ops.SignText> signs) {
    }

    private final class Views {
        private final String world;
        private final boolean proxy;
        private final int lastViewStep;
        private final List<ViewFrame> frames = new ArrayList<>(MAX_VIEWS);
        private int count;
        private Screen proxyShot;

        Views(List<String> steps, String world, boolean proxy) {
            this.world = world;
            this.proxy = proxy;
            int last = steps.size();
            while (last > 0 && !Bots.isView(steps.get(last - 1))) {
                last--;
            }
            lastViewStep = last;
        }

        /** Runs on the script caller before it starts the next action. */
        void capture(int step, Screen shot) throws Exception {
            if (lastViewStep == 0 || shot == null) {
                return;
            }
            if (proxy) {
                proxyShot = shot;
                return;
            }
            int number = ++count;
            if (number < MAX_VIEWS || step == lastViewStep) {
                List<Ops.SignText> signs = new ArrayList<>();
                BlockGrid blocks = worlds.readAll(viewRegion(shot, world), WorldTools.MAX_RENDER_BLOCKS,
                        "player_test view", null, signs);
                frames.add(new ViewFrame(number, step, shot, blocks, signs));
            }
        }

        RunReport report(StringBuilder out, TurnReports reports, String goals, String left) throws Exception {
            StringBuilder captions = new StringBuilder();
            List<byte[]> images = new ArrayList<>();
            int tokens = 0;
            if (proxyShot != null) {
                captions.append("view: no image behind a proxy (no agent reads the world); ")
                        .append(proxyShot.summary()).append('\n');
            }
            if (!frames.isEmpty()) {
                captions.append(VIEW_CAPTION).append('\n');
                for (ViewFrame frame : frames) {
                    Screen shot = frame.shot();
                    PlayerView view = render(frame);
                    RenderResult image = view.image();
                    images.add(image.png());
                    tokens += image.estimatedTokens();
                    captions.append(String.format(Locale.ROOT,
                            "view %d (step %d, at %.1f,%.1f,%.1f, yaw %.0f): %dx%d, blocks as at this step; %s",
                            frame.number(), frame.step(), shot.x(), shot.eyeY(), shot.z(), shot.yaw(),
                            image.width(), image.height(), shot.summary()));
                    Path saved = WorldTools.saveRender(config.dataDir().resolve("renders"), image.png());
                    captions.append(view.markerLine()).append("\nsaved: ").append(saved).append('\n');
                }
                if (count > MAX_VIEWS) {
                    captions.append(count == MAX_VIEWS + 1 ? "view 4" : "views 4-" + (count - 1))
                            .append(" not returned: at most 4 per call\n");
                }
            }
            return new RunReport(out, reports, goals, captions.toString(), left, proxy, images, tokens);
        }
    }

    /** About this many characters of the renderer's marker list follow the caption. */
    static final int MARKER_CHARS = 160;

    /**
     * The renderer's numbered marker list from a render caption, without its colour legend and cut at an entry
     * boundary to about {@link #MARKER_CHARS}, as "\nmarkers: 1 zombie at 3,64,5; ...; +N more"; "" when nothing is
     * marked.
     */
    static String markerLine(String caption, int markerCount) {
        String prefix = "Markers, numbered (";
        int at = caption.indexOf(prefix);
        if (at < 0) {
            return "";
        }
        int end = caption.indexOf('\n', at);
        String line = caption.substring(caption.indexOf("): ", at) + 3, end < 0 ? caption.length() : end);
        if (line.length() > MARKER_CHARS) {
            int cut = line.lastIndexOf("; ", MARKER_CHARS);
            String kept = cut > 0 ? line.substring(0, cut) : line.substring(0, MARKER_CHARS);
            int keptCount = kept.split("; ").length;
            int leftOut = markerCount - keptCount;
            line = kept + "; +" + leftOut + " more";
        }
        return "\nmarkers: " + line;
    }

    /** Blocks this far around the eye, and half as far up and down, are drawn in a view. */
    static final int VIEW_REACH = 48;
    /** 16:9 at world_render's default width: about 200 image tokens. */
    static final int VIEW_WIDTH = 512;

    private static Region viewRegion(Screen shot, String fallbackWorld) {
        String in = shot.world() != null ? shot.world() : fallbackWorld;
        int x = (int) Math.floor(shot.x());
        int y = (int) Math.floor(shot.eyeY());
        int z = (int) Math.floor(shot.z());
        int up = VIEW_REACH / 2;
        return Region.of(in, x - VIEW_REACH, y - up, z - VIEW_REACH, x + VIEW_REACH, y + up, z + VIEW_REACH);
    }

    /** The player's screen from one view step, with the HUD placed as at GUI scale 2 (ADR 0152). */
    private PlayerView render(ViewFrame frame) {
        Screen shot = frame.shot();
        HudOverlay.Screen hud = new HudOverlay.Screen(shot.sidebar().stream()
                .map(r -> new HudOverlay.Row(r.text(), r.score())).toList(), shot.bossBars().stream()
                .map(b -> new HudOverlay.Bar(b.title(), b.progress())).toList(), shot.title(), shot.subtitle(),
                shot.actionBar(), shot.hotbar(), shot.selected());
        List<Ops.EntitySummary> seen = shot.entities().stream()
                .map(e -> new Ops.EntitySummary(e.type(), e.x(), e.y(), e.z(), e.name())).toList();
        List<Marker> markers = WorldTools.markers(seen, frame.signs());
        RenderResult image = renderer.renderScreen(frame.blocks(),
                new View.Camera(shot.x(), shot.eyeY(), shot.z(), shot.yaw(), shot.pitch(), 70), hud, VIEW_WIDTH, markers);
        return new PlayerView(image, markerLine(image.caption(), markers.size()));
    }

    /**
     * fresh=true: puts each bot's player state back before the actions (ADR 0147), at the objectives' spawn line, else
     * at the world spawn the bot was sent, then rejoins it so the game's join handler (a kit, effects) runs again on
     * the clean player. Blocks the game changed stay the game's to reset.
     */
    private String fresh(Map<String, Bot> playing, String gamemode, Set<Integer> unconfirmedPorts)
            throws Exception {
        String saved = worlds.objectives().spawn();
        List<String> where = new ArrayList<>();
        for (Map.Entry<String, Bot> b : playing.entrySet()) {
            Bot bot = b.getValue();
            String spawn = saved != null ? saved : bot.worldSpawn();
            for (String command : freshCommands(bot.name(), spawn)) {
                console(command);
            }
            drop(bot);
            b.setValue(joining.join(bot.name(), false, gamemode, new StringBuilder(), unconfirmedPorts));
            String at = spawn == null ? "not moved: no spawn known" : "at " + (saved != null ? "spawn " : "world spawn ")
                    + spawn;
            if (!where.contains(at)) {
                where.add(at);
            }
        }
        return "fresh: reset and rejoined " + String.join(", ", playing.values().stream().map(Bot::name).toList())
                + " (scores, items, effects, xp, health, food, " + String.join("; ", where) + ")";
    }

    /**
     * fresh=true on Minestom (ADR 0147): it has no vanilla commands, but each connection is a new player (empty
     * inventory, no effects, full health), so a rejoin is the reset. Then the agent's dev {@code tp} moves it to the
     * objectives' spawn line; that tp takes no world, so a spawn naming one leaves the bot where it joined.
     */
    private String freshMinestom(Map<String, Bot> playing, String gamemode, Set<Integer> unconfirmedPorts)
            throws Exception {
        String spawn = worlds.objectives().spawn();
        boolean move = spawn != null && !spawn.contains(" ");
        String where = spawn == null ? "not moved: no spawn known"
                : move ? "at spawn " + spawn : "not moved: Minestom spawn has no world";
        for (Map.Entry<String, Bot> b : playing.entrySet()) {
            Bot bot = b.getValue();
            drop(bot);
            b.setValue(joining.join(bot.name(), false, gamemode, new StringBuilder(), unconfirmedPorts));
            if (move) {
                Ops.CommandResult tp = hub.call(Ops.SERVER_COMMAND,
                        new Ops.CommandParams("tp " + bot.name() + " " + spawn.replace(',', ' ')));
                if (unknownCommand(tp)) {
                    where = "not moved: the server has no tp command (the agent registers one on dev servers)";
                } else if (!tp.success()) {
                    // A game's own tp with another syntax answers its own error (DevTeleport yields to it).
                    where = "not moved: tp failed: " + (tp.output().isEmpty() ? "no reply" : tp.output().getFirst());
                }
            }
        }
        return "fresh: rejoined " + String.join(", ", playing.values().stream().map(Bot::name).toList())
                + " (a new Minestom player: items, effects, health; " + where + ")";
    }

    /** The vanilla commands fresh=true runs for one bot; {@code spawn} is "x,y,z [world]" or null. */
    static List<String> freshCommands(String name, String spawn) {
        List<String> commands = new ArrayList<>(List.of("scoreboard players reset " + name, "clear " + name,
                "effect clear " + name, "xp set " + name + " 0 levels", "xp set " + name + " 0 points",
                // No command sets health or food: instant health heals 4 << 20, saturation adds 21 food; both end at once.
                "effect give " + name + " minecraft:instant_health 1 20 true",
                "effect give " + name + " minecraft:saturation 1 20 true"));
        if (spawn != null) {
            String[] at = spawn.split(" ", 2);
            String tp = "tp " + name + " " + at[0].replace(',', ' ');
            // A world (world_nether or minecraft:the_nether) picks the dimension; none leaves the bot's own.
            commands.add(at.length == 2 ? "execute in " + Things.dimension(at[1]) + " run " + tp : tp);
        }
        return commands;
    }

    /** Joins a bot and writes its join message without a line break. Tests can join without a game server. */
    interface Joining {
        Bot join(String name, boolean proxy, String gamemode, StringBuilder out, Set<Integer> unconfirmedPorts)
                throws Exception;
    }

    Joining joining = this::join;

    @FunctionalInterface
    interface GameConnection {
        Bot connectToGame(String name, boolean proxy, ServerAddress address) throws Exception;
    }

    GameConnection gameConnection = this::connectToGame;

    /** Consecutive action lines for one bot. */
    record Turn(String bot, List<String> lines) {
    }

    private record ScriptTurns(List<Turn> turns, List<Integer> unnamedLines) {
    }

    /**
     * Groups consecutive lines for a bot. In a named script, an unnamed wait uses the preceding bot, or the
     * first named bot at the start. Other unnamed actions use the fallback bot.
     */
    private static ScriptTurns turns(List<String> actions, String fallback) {
        String firstNamed = actions.stream().map(line -> FOR_BOT.matcher(line.strip()))
                .filter(Matcher::matches).map(m -> m.group(1)).findFirst().orElse(null);
        List<Turn> turns = new ArrayList<>();
        List<Integer> unnamedLines = new ArrayList<>();
        boolean fallbackNamed = false;
        for (int i = 0; i < actions.size(); i++) {
            String line = actions.get(i).strip();
            Matcher m = FOR_BOT.matcher(line);
            boolean named = m.matches();
            String bot = named ? m.group(1) : fallback;
            String step = named ? m.group(2).strip() : line;
            if (named && isAction(bot)) {
                // "wait: 5" is a typo, not a bot called wait: it would take one of the slots and skip the wait.
                throw new IllegalArgumentException("\"" + line + "\": " + bot + " is an action, not a bot; did you mean \""
                        + bot + " " + step + "\"?");
            }
            if (step.isEmpty()) {
                throw new IllegalArgumentException("\"" + line + "\": no action after the name; join=[\"" + bot
                        + "\"] joins a bot without one");
            }
            if (named) {
                fallbackNamed |= bot.equalsIgnoreCase(fallback);
            } else if (firstNamed != null && WAIT.matcher(step).matches()) {
                bot = turns.isEmpty() ? firstNamed : turns.getLast().bot();
            } else {
                unnamedLines.add(i);
            }
            if (!turns.isEmpty() && key(turns.getLast().bot()).equals(key(bot))) {
                turns.getLast().lines().add(step);
            } else {
                turns.add(new Turn(bot, new ArrayList<>(List.of(step))));
            }
        }
        return new ScriptTurns(turns, fallbackNamed ? List.of() : unnamedLines);
    }

    /** True when {@code word} is an action's name, such as wait or walk. */
    static boolean isAction(String word) {
        try {
            Bots.check(List.of(word));
            return true;
        } catch (IllegalArgumentException e) {
            return !String.valueOf(e.getMessage()).startsWith("unknown action");
        }
    }

    /** A bot's key: Minecraft names are one player whatever their case. */
    private static String key(String name) {
        return name.toLowerCase(Locale.ROOT);
    }

    private static List<String> concat(List<String> a, List<String> b) {
        List<String> all = new ArrayList<>(a);
        all.addAll(b);
        return all;
    }

    /** Joins {@code name}, makes it op and sets its game mode; says so in {@code out}. */
    private Bot join(String name, boolean proxy, String gamemode, StringBuilder out, Set<Integer> unconfirmedPorts)
            throws Exception {
        // Bots pings the server and picks the client for its version, or says which versions it speaks.
        ServerAddress address = proxy ? new ServerAddress("127.0.0.1",
                ProxyForwarding.listenPort(config.serverDir(), Platform.current(config))) : address();
        var agent = proxy || unconfirmedPorts.contains(address.port()) ? null : hub.current();
        var seen = agent == null ? null : hub.watchPlayerJoin(agent, name);
        Bot bot;
        try {
            bot = adopt(gameConnection.connectToGame(name, proxy, address));
            if (seen != null) {
                try {
                    seen.get(5, TimeUnit.SECONDS);
                } catch (TimeoutException e) {
                    if (hub.current() == agent) {
                        unconfirmedPorts.add(address.port());
                    }
                }
            }
        } catch (IllegalStateException e) {
            throw new ToolException(e.getMessage() + (e.getMessage().contains("not_whitelisted")
                    // whitelist add can't help: offline mode stores the lowercased name's UUID.
                    ? ". The whitelist is on: server_command \"whitelist off\", and set white-list=false"
                            + " in " + ServerPropertiesFile.NAME + " so it stays off"
                    : ""));
        } finally {
            if (seen != null) {
                seen.cancel(false);
            }
        }
        // A dev-server test player: op so commands and tp work, in the mode real players will have.
        // Minestom has only the commands the server registered, so these may not exist there.
        boolean op = !proxy && console("op " + name);
        remember(name);
        String mode = gamemode == null ? "the game's own mode" : gamemode(gamemode, name);
        out.append("joined as ").append(name).append(" (").append(mode)
                .append(op ? ", op" : proxy ? ", through the proxy; not op: server_command \"@<backend> op "
                        + name + "\"" : ", not op: the server has no op command").append(')');
        return bot;
    }

    private Bot connectToGame(String name, boolean proxy, ServerAddress address) throws Exception {
        Path protocols = config.installDir() == null ? null : config.installDir().resolve("bot");
        Duration timeout = Duration.ofSeconds(20);
        if (proxy) {
            return Bots.join(name, address.host(), address.port(), region -> {
                throw new IllegalStateException("the proxy has no world");
            }, null, null, timeout, protocols);
        }
        return Bots.join(name, address.host(), address.port(),
                region -> hub.call(Ops.WORLD_READ, new Ops.ReadParams(region, false)).grid(), this::route,
                (who, at) -> worldOf(hub.call(Ops.SERVER_INFO, new Ops.Empty()).worlds(), who, at,
                        region -> hub.call(Ops.WORLD_ENTITIES, new Ops.EntitiesParams(region, PLAYER, 0)).entities()),
                timeout, protocols);
    }

    /** The server's world age in ticks, or -1 when the agent is older or cannot say. */
    private long serverAge() {
        try {
            Long age = hub.call(Ops.SERVER_INFO, new Ops.Empty()).worldAge();
            return age == null ? -1 : age;
        } catch (RuntimeException e) {
            return -1;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return -1;
        }
    }

    /** Runs one bot's lines. A kick ends the call with what came before it. */
    private void play(Bot bot, List<String> lines, String world, TurnReports reports, StringBuilder out,
                      Playtest playtest, Views views) throws Exception {
        Bot.TurnReport report;
        try {
            playtest.startTurn();
            report = bot.runTurn(lines, world, result -> views.capture(playtest.result(result), result.screen()),
                    this::serverAge, playtest.nextStep());
        } catch (IllegalArgumentException e) {
            throw new ToolException(e.getMessage());
        }
        reports.append(out, bot.name(), report, !lines.isEmpty());
        if (!bot.connected()) {
            // A kick is a failed play-test, not a result: say so first and keep what happened before it.
            String why = bot.disconnectReason();
            drop(bot);
            synchronized (slot) {
                if (closed) {
                    throw ToolException.workspaceClosed("the test player was disconnected");
                }
            }
            // One budget (#473): the kick line and "error: " are kept, what happened before it gets the rest.
            String heading = "the test player " + (reports.multi ? bot.name() + " " : "") + "was kicked"
                    + (why != null ? ": " + why : "") + "\n";
            throw new ToolException(reportText(heading, out, reports.summary(), reports,
                    Budget.DEFAULT_CHARS - "error: ".length()));
        }
        playtest.finishTurn();
    }

    /** {@code report} without the chat lines already in {@code shown}, which gains the rest. */
    static String sharedChat(String report, Set<String> shown) {
        StringBuilder kept = new StringBuilder();
        for (String line : report.split("\n", -1)) {
            if (!line.strip().startsWith("[chat] ") || shown.add(line.strip())) {
                kept.append(line).append('\n');
            }
        }
        return kept.isEmpty() ? "" : kept.substring(0, kept.length() - 1);
    }

    /** Lists the entities of one type in a region; the agent's {@code world.entities}. */
    @FunctionalInterface
    interface EntityLookup {
        List<Ops.EntityInfo> find(Region region) throws Exception;
    }

    /**
     * The world in which the agent lists player {@code who} near {@code at}, or null. The bot cannot tell this from
     * its packets: Minestom moves a player between instances of one dimension without a Respawn and names its
     * instances its own way.
     */
    static String worldOf(List<String> worlds, String who, BlockPos at, EntityLookup players) throws Exception {
        for (String world : worlds) {
            Region near = Region.of(world, at.x() - LOCATE_REACH, at.y() - LOCATE_REACH, at.z() - LOCATE_REACH,
                    at.x() + LOCATE_REACH, at.y() + LOCATE_REACH, at.z() + LOCATE_REACH);
            for (Ops.EntityInfo e : players.find(near)) {
                if (who.equals(e.name())) {
                    return world;
                }
            }
        }
        return null;
    }

    /** What an objective check asks of the game after a run: the bot, a block, a console answer, a walk. */
    private GameObjectives.Probe probe(Bot bot, String world) {
        return new GameObjectives.Probe() {
            @Override
            public String player() {
                return bot.name();
            }

            @Override
            public String world() {
                return world;
            }

            @Override
            public java.util.Set<String> visited() {
                return bot.visited();
            }

            @Override
            public java.util.Set<String> seen() {
                return bot.seen();
            }

            @Override
            public java.util.Set<String> carried() {
                return bot.carried();
            }

            @Override
            public String block(String in, BlockPos p) throws Exception {
                return worlds.readAll(Region.of(in, p.x(), p.y(), p.z(), p.x(), p.y(), p.z()), 1, "objective")
                        .stateAt(p.x(), p.y(), p.z());
            }

            @Override
            public String command(String line) throws Exception {
                return String.join("\n", hub.call(Ops.SERVER_COMMAND, new Ops.CommandParams(line)).output());
            }

            @Override
            public String walk(BlockPos spawn, Region goal) throws Exception {
                Region area = around(goal.world(), spawn, goal.min(), goal.max());
                if (area.volume() > WorldService.MAX_BULK_VOLUME) {
                    throw new Walk.Unchecked(null); // too far apart to read in one go: no finding, nothing to say
                }
                return new Walk(worlds.readAll(area, WorldService.MAX_BULK_VOLUME, "objective walk")).reaches(spawn, goal);
            }
        };
    }

    /** A box holding {@code a}, {@code lo} and {@code hi} with a margin, shrunk until it can be read in one go. */
    private static Region around(String world, BlockPos a, BlockPos lo, BlockPos hi) {
        int margin = ROUTE_MARGIN;
        Region region;
        do {
            region = Region.of(world, Math.min(a.x(), lo.x()) - margin, Math.min(a.y(), lo.y()) - 4,
                    Math.min(a.z(), lo.z()) - margin, Math.max(a.x(), hi.x()) + margin,
                    Math.max(a.y(), hi.y()) + 4, Math.max(a.z(), hi.z()) + margin);
            margin /= 2;
        } while (region.volume() > WorldService.MAX_BULK_VOLUME && margin > 0);
        return region;
    }

    /** The walk action's route: world_summary path's search over the blocks around both ends, in the player's world. */
    private List<int[]> route(String world, BlockPos from, BlockPos to, List<String> notes) throws Exception {
        Region region = around(world, from, to, to);
        try {
            Walk walk = new Walk(worlds.readAll(region, WorldService.MAX_BULK_VOLUME, "walk"));
            try {
                return walk.steps(from, to);
            } finally {
                notes.addAll(walk.notes());
            }
        } catch (ToolException e) {
            // The region is ours, not the caller's: drop the advice about it.
            throw new ToolException(e.getMessage().replace(", and include the floor layer in the region", ""));
        }
    }

    /** Adds the name to {@link #BOTS_FILE} unless it is there. */
    private void remember(String name) throws IOException {
        Path file = config.dataDir().resolve(BOTS_FILE);
        if (!testBots(file).contains(name)) {
            Files.createDirectories(file.getParent());
            Files.writeString(file, name + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        }
    }

    /** The names {@link #BOTS_FILE} holds; none when it does not exist. */
    static Set<String> testBots(Path file) throws IOException {
        return Files.isRegularFile(file) ? Set.copyOf(Files.readAllLines(file).stream().filter(l -> !l.isBlank())
                .toList()) : Set.of();
    }

    /** Runs a console command; false only when the server has no such command (a repeated op also fails). */
    private boolean console(String command) throws Exception {
        return !unknownCommand(hub.call(Ops.SERVER_COMMAND, new Ops.CommandParams(command)));
    }

    /** True when the server answered that it has no such command. */
    private static boolean unknownCommand(Ops.CommandResult result) {
        String text = String.join(" ", result.output()).toLowerCase(java.util.Locale.ROOT);
        return !result.success() && text.contains("unknown") && text.contains("command");
    }

    /** Sets the test player's game mode; what {@link #gameModeSet} says came of it. */
    private String gamemode(String mode, String name) throws Exception {
        return gameModeSet(mode, hub.call(Ops.SERVER_COMMAND, new Ops.CommandParams("gamemode " + mode + " " + name)));
    }

    /** Longest server reply a failed gamemode line quotes. */
    private static final int REPLY_CHARS = 200;

    /**
     * What came of {@code gamemode <mode> <player>}, from the server's answer {@code result}: {@code mode} when it was
     * set, else why not. A server with no such command (Minestom has only the commands the project registers) leaves
     * the mode to the server; any other failure that says why quotes the server. A failure that says nothing counts as
     * set, as vanilla answers a player already in that mode (#626).
     */
    static String gameModeSet(String mode, Ops.CommandResult result) {
        if (unknownCommand(result)) {
            return "game mode left to the server: it has no gamemode command";
        }
        String reply = String.join(" ", result.output()).strip();
        if (result.success() || reply.isEmpty()) {
            return mode;
        }
        return "game mode not set to " + mode + ": " + (reply.length() > REPLY_CHARS
                ? reply.substring(0, REPLY_CHARS) + "..." : reply);
    }

    /**
     * Where the dev server takes players: its current launch announcement, or server-ip and server-port from
     * server.properties when it did not announce an address ({@link ServerAddress}).
     */
    private ServerAddress address() throws ToolException {
        for (String line : server.runningServerLog().reversed()) {
            Matcher match = LISTENING.matcher(line);
            if (match.find()) {
                String host = match.group(1);
                ServerAddress announced = ServerAddress.game(Map.of("server-ip", host.equals("*") ? "" : host,
                        ServerAddress.GAME_PORT_KEY, match.group(2)));
                if (announced != null) {
                    return announced;
                }
            }
        }
        Map<String, String> p;
        try {
            p = ServerPropertiesFile.read(config.serverDir().resolve(ServerPropertiesFile.NAME));
        } catch (IOException e) {
            throw new ToolException("cannot read " + ServerPropertiesFile.NAME + ": " + e.getMessage());
        }
        ServerAddress address = ServerAddress.game(p);
        if (address == null) {
            throw new ToolException(ServerAddress.GAME_PORT_KEY + "=" + p.get(ServerAddress.GAME_PORT_KEY) + " in "
                    + ServerPropertiesFile.NAME + " is not a port from 1 to 65535, so the server takes no players."
                    + " Set it to the port to join on and restart the server");
        }
        return address;
    }

    /** The joined test players still connected, by key; one that left on its own is dropped here. */
    private Map<String, Bot> live() {
        List<Bot> gone = new ArrayList<>();
        Map<String, Bot> live;
        synchronized (slot) {
            players.values().removeIf(b -> !b.connected() && gone.add(b));
            live = new LinkedHashMap<>(players);
        }
        gone.forEach(Bot::close);
        return live;
    }

    /**
     * Keep a player that just joined, unless the workspace closed while it joined: then it leaves at once, since
     * nothing would disconnect it later.
     */
    Bot adopt(Bot joined) {
        synchronized (slot) {
            if (!closed) {
                players.put(key(joined.name()), joined);
                return joined;
            }
        }
        joined.close();
        throw ToolException.workspaceClosed("the test player left again");
    }

    /** Disconnect {@code bot} and forget it if it is still the one joined under its name. */
    private void drop(Bot bot) {
        synchronized (slot) {
            players.remove(key(bot.name()), bot);
        }
        bot.close();
    }

    /** True while a test player is joined: a workspace switch says it left. */
    public boolean joined() {
        synchronized (slot) {
            return !players.isEmpty();
        }
    }

    /**
     * Disconnect the test players and refuse later play-tests. Does not wait for a running player_test: closing a
     * bot ends what it was doing.
     */
    @Override
    public void close() {
        synchronized (slot) {
            closed = true;
        }
        leave();
    }

    /** Disconnect every test player; a later player_test joins again (a switch away and back, #735). */
    public void leave() {
        List<Bot> left;
        synchronized (slot) {
            left = new ArrayList<>(players.values());
            players.clear();
        }
        left.forEach(Bot::close);
    }

    private static final String FEWER = "Use fewer actions per call.";
}
