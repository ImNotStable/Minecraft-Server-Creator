package io.github.imnotstable.msc.core.world;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.github.imnotstable.msc.process.AtomicFile;
import io.github.imnotstable.msc.protocol.world.BlockPos;
import io.github.imnotstable.msc.protocol.world.Region;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A game's objectives (ADR 0132), in the plan ledger's folder ({@code .msc/objectives.json}): the agent names each in
 * its own words with a check it picks, and {@code player_test} records which ones its bot reached. MSC only measures:
 * it never writes an objective. A code change ({@code dev_cycle}) reopens every reached objective, as an edit reopens a
 * passed build review (ADR 0096), and {@code msc_status} and {@code dev_cycle} list the open ones. List only, no gate.
 */
public final class GameObjectives {
    /** The file in a workspace's {@code .msc} folder, beside the build ledger. */
    public static final String FILE = "objectives.json";
    static final int MAX = 30;
    static final int MAX_NAME = 40;
    static final int MAX_CHECK = 200;
    /** Open objectives a status line names before it points at the full list. */
    static final int SHOWN = 8;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Pattern LINE = Pattern.compile("^\\s*(?:[-*]|\\d+[.)])?\\s*([^:\\n]{1,40}):\\s*(.+)$");
    private static final Pattern SCORE = Pattern.compile("(\\S+)\\s+([^\\s<>=]+)\\s*(>=|<=|=|>|<)\\s*(-?\\d+)");
    /** A check for one bot: "Ann: region ...", as a player_test action line names its bot. */
    private static final Pattern BY_BOT = Pattern.compile("([A-Za-z0-9_]{3,16}):\\s*(.+)");
    private static final Pattern UNKNOWN_COMMAND =
            Pattern.compile("(?i)unknown (or incomplete )?command|unrecognized command");
    private static final Pattern SCORE_ANSWER = Pattern.compile("has (-?\\d+) \\[");
    private static final Pattern SEEN = Pattern.compile("(\\S+)\\s+\"(.+)\"");
    private static final Pattern CODES = Pattern.compile("§.");
    static final Set<String> CHANNELS = Set.of("title", "subtitle", "chat", "actionbar", "sidebar", "bossbar");
    private static final String CHECKS = "region x,y,z x,y,z [world], block x,y,z id[props] [world], item id, "
            + "score objective holder >=N (holder @bot is the test player), or seen title|subtitle|chat|actionbar|"
            + "sidebar|bossbar \"text\" (shown to the bot this run); \"Name: check\" holds only for that bot";
    private static final String ALREADY = "already met before this run, so this run did not do it: reset it, then "
            + "play it";
    static final String REOPENED = "reached before the last code change";

    /**
     * One objective. {@code reached}: the date a bot last reached it, null if never; {@code stale}: a code change came
     * after; {@code walk}: why no walkable path leads from spawn to its region, null when one does or it is no region.
     */
    record Objective(String name, String check, String reached, boolean stale, String walk) {
        boolean open() {
            return reached == null || stale;
        }

        Objective withWalk(String why) {
            return new Objective(name, check, reached, stale, why);
        }
    }

    /** What the file holds: where players start ("x,y,z" or "x,y,z world", for the walk check) and the objectives. */
    record Data(String spawn, List<Objective> objectives) {
        Data {
            objectives = objectives == null ? new ArrayList<>() : new ArrayList<>(objectives);
        }
    }

    /** What a check needs from the game after a {@code player_test} run: one per bot that played it. */
    public interface Probe {
        /** The test player's name, for {@code @bot}. */
        String player();

        /** The world the test player plays in, for checks that name none. */
        String world();

        /** Feet blocks the player stood in this run, as "world x y z". */
        Set<String> visited();

        /** Item ids the player carries. */
        Set<String> carried();

        /** Texts shown to the player this run, as "channel text" with formatting codes stripped. */
        default Set<String> seen() {
            return Set.of();
        }

        /** The block state at one position. */
        String block(String world, BlockPos pos) throws Exception;

        /** A console command's answer. */
        String command(String line) throws Exception;

        /**
         * Null when a player at {@code spawn} can walk into {@code goal}, else why not; {@link Walk.Unchecked} when it
         * cannot tell.
         */
        String walk(BlockPos spawn, Region goal) throws Exception;
    }

    private final Supplier<Path> file;
    private final Clock clock;

    /** {@code file} gives the path each time (the workspace can change); null keeps nothing. */
    public GameObjectives(Supplier<Path> file) {
        this(file, Clock.systemUTC());
    }

    GameObjectives(Supplier<Path> file, Clock clock) {
        this.file = file;
        this.clock = clock;
    }

    public static GameObjectives none() {
        return new GameObjectives(() -> null);
    }

    /**
     * Saves the objectives, one per line {@code "name: check"}, with an optional {@code "spawn: x,y,z [world]"} line.
     * An objective kept under the same name and check keeps what was reached, and its walk finding while the spawn
     * stays the same. Throws with the line it cannot read.
     */
    public synchronized String declare(String text) {
        Path path = file.get();
        if (path == null) {
            throw new IllegalArgumentException("no workspace: objectives are kept in its .msc folder");
        }
        String spawn = null;
        Map<String, String> checks = new LinkedHashMap<>();
        for (String raw : text.split("\\R")) {
            if (raw.isBlank()) {
                continue;
            }
            Matcher m = LINE.matcher(raw);
            if (!m.matches()) {
                throw new IllegalArgumentException("\"" + raw.strip() + "\": write \"name: check\", the check one of "
                        + CHECKS);
            }
            String name = m.group(1).strip();
            String check = m.group(2).strip();
            if (name.equalsIgnoreCase("spawn")) {
                String[] at = check.split("\\s+");
                if (at.length > 2) {
                    throw new IllegalArgumentException("\"" + raw.strip() + "\": write \"spawn: x,y,z [world]\"");
                }
                spawn = Coords.show(Coords.pos(at[0])) + (at.length == 2 ? " " + at[1] : "");
                continue;
            }
            if (check.length() > MAX_CHECK) {
                throw new IllegalArgumentException(name + ": the check is longer than " + MAX_CHECK + " characters");
            }
            parse(check, "world");
            if (checks.put(name, check) != null) {
                throw new IllegalArgumentException("two objectives named " + name
                        + ": each line is one objective with one check; give each its own name ("
                        + name + " 1, " + name + " 2), and the game is done when both are reached");
            }
        }
        if (checks.isEmpty()) {
            throw new IllegalArgumentException("no objectives: one line per objective, \"name: check\", the check one "
                    + "of " + CHECKS);
        }
        if (checks.size() > MAX) {
            throw new IllegalArgumentException(checks.size() + " objectives; at most " + MAX);
        }
        Data old = readOrEmpty(path);
        List<Objective> kept = new ArrayList<>();
        boolean moved = !Objects.equals(old.spawn(), spawn);
        checks.forEach((name, check) -> {
            Objective same = old.objectives().stream().filter(o -> o.name().equals(name) && o.check().equals(check))
                    .findFirst().orElse(null);
            // A walk finding was measured from the old spawn: a new or removed spawn drops it.
            kept.add(same == null ? new Objective(name, check, null, false, null) : moved ? same.withWalk(null) : same);
        });
        String failed = write(path, new Data(spawn, kept));
        if (failed != null) {
            throw new IllegalArgumentException("objectives not saved: " + failed);
        }
        return "objectives saved in " + path + ": " + String.join(", ", checks.keySet())
                + (spawn == null ? "\nadd \"spawn: x,y,z\" (where players start) for a walk check of each region" : "")
                + "\nplayer_test records which ones the bot reaches; msc_status lists the rest";
    }

    /** Every objective with its state; empty when none were declared. */
    public synchronized String list() {
        Data data = readQuietly();
        if (data == null || data.objectives().isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder("game objectives" + (data.spawn() == null ? "" : " (spawn "
                + data.spawn() + ")") + ":");
        for (Objective o : data.objectives()) {
            out.append("\n- ").append(o.name()).append(" (").append(o.check()).append("): ").append(state(o));
            if (o.walk() != null) {
                out.append("; ").append(walkNote(o.reached(), o.walk()));
            }
        }
        return out.toString();
    }

    /** Whether the game has any declared objectives, including ones already reached. */
    public synchronized boolean isEmpty() {
        Data data = readQuietly();
        return data == null || data.objectives().isEmpty();
    }

    /** The saved "spawn:" line's value, "x,y,z [world]", else null. */
    public synchronized String spawn() {
        Data data = readQuietly();
        return data == null ? null : data.spawn();
    }

    /** The open objectives and walk findings for msc_status and dev_cycle; empty when there are none. */
    public synchronized String line() {
        Data data = readQuietly();
        if (data == null) {
            return "";
        }
        List<Objective> open = data.objectives().stream().filter(o -> o.open() || o.walk() != null).toList();
        if (open.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder("game objectives not played through (" + open.size() + "; the game is "
                + "not done until a player_test bot reaches each after the last code change):");
        for (int i = 0; i < open.size(); i++) {
            if (i == SHOWN) {
                out.append("\n- ").append(open.size() - SHOWN).append(" more: msc_status builds=true");
                break;
            }
            Objective o = open.get(i);
            out.append("\n- ").append(o.name()).append(": ").append(o.open() ? state(o) : "reached");
            if (o.walk() != null) {
                out.append("; ").append(walkNote(o.reached(), o.walk()));
            }
        }
        return out.toString();
    }

    /** A code change: every reached objective must be reached again. */
    public synchronized void codeChanged() {
        Path path = file.get();
        Data data = readQuietly();
        if (data == null || data.objectives().stream().noneMatch(o -> o.reached() != null && !o.stale())) {
            return;
        }
        List<Objective> all = data.objectives().stream()
                .map(o -> o.reached() == null ? o : new Objective(o.name(), o.check(), o.reached(), true, o.walk()))
                .toList();
        write(path, new Data(data.spawn(), all));
    }

    /**
     * Before a player_test run: the objectives whose block, item or score check the game already meets. The run cannot
     * count those, since blocks, scores and the bots' inventories carry over between runs and past a code change. A
     * check any bot may meet is kept per bot ("name@bot"), so one bot that met it before does not hide another that
     * meets it in this run.
     */
    public Set<String> metBefore(List<Probe> probes) {
        Data data = readQuietly();
        Set<String> met = new HashSet<>();
        if (data == null) {
            return met;
        }
        for (Objective o : data.objectives()) {
            try {
                Check check = parse(o.check(), probes.getFirst().world());
                if (check.base() instanceof InRegion || check.base() instanceof Seen) {
                    continue; // only this run's moves and screens count: never met before it
                }
                if (anyBot(check)) {
                    for (Probe p : probes) {
                        if (check.miss(p) == null) {
                            met.add(perBot(o.name(), p));
                        }
                    }
                } else if (miss(check, probes) == null) {
                    met.add(o.name());
                }
            } catch (Exception e) {
                // Unknown before the run: counted as not met, so the run can still reach it.
            }
        }
        return met;
    }

    /** True for a check any bot of the run may meet on its own: one that names no bot and depends on the bot. */
    private static boolean anyBot(Check check) {
        return check.perBot() && !(check instanceof ByBot);
    }

    /** The walk finding; softer when a bot did walk to the objective, since the world may have changed since. */
    private static String walkNote(String reached, String walk) {
        return reached == null ? "no walkable path from spawn: " + firstLine(walk) : "a bot walked it (" + reached
                + "); the static check finds no path now: the world may differ from the walked one";
    }

    private static String perBot(String objective, Probe probe) {
        return objective + "@" + probe.player().toLowerCase(Locale.ROOT);
    }

    /**
     * After a player_test run: checks each objective against the game, records the ones reached (one in
     * {@code metBefore}, from {@link #metBefore}, is not: this run did not change it), and runs the walk check for each
     * region. Returns lines for the result; empty when no objectives were declared. The game is probed outside the
     * lock, which covers only the merge and the write, so msc_status and dev_cycle do not wait on the walks.
     */
    public String record(List<Probe> probes, Set<String> metBefore) {
        Probe probe = probes.getFirst(); // world, blocks, console and walks are the same for every bot
        Data data = readQuietly();
        if (data == null || data.objectives().isEmpty()) {
            return "";
        }
        String[] at = data.spawn() == null ? null : data.spawn().split(" ", 2);
        BlockPos spawn = at == null ? null : Coords.pos(at[0]);
        String spawnWorld = at == null || at.length < 2 ? probe.world() : at[1];
        List<Objective> results = new ArrayList<>();
        List<String> reached = new ArrayList<>();
        Map<Objective, String> misses = new LinkedHashMap<>();
        List<String> findings = new ArrayList<>();
        for (Objective o : data.objectives()) {
            Check check = parse(o.check(), probe.world());
            String miss;
            try {
                // Only bots that did not meet it before the run can reach it in this run.
                List<Probe> fresh = anyBot(check) ? probes.stream()
                        .filter(p -> !metBefore.contains(perBot(o.name(), p))).toList() : probes;
                String now = fresh.isEmpty() ? ALREADY : miss(check, fresh);
                miss = now != null && fresh.size() < probes.size() ? ALREADY : now;
            } catch (Exception e) {
                miss = "could not check: " + e.getMessage();
            }
            if (miss == null && metBefore.contains(o.name())) {
                miss = ALREADY;
            }
            String walk = o.walk();
            if (spawn != null && check.base() instanceof InRegion r) {
                if (!r.region().world().equals(spawnWorld)) {
                    walk = null; // spawn is in another world: nothing to walk from
                } else {
                    try {
                        walk = probe.walk(spawn, r.region());
                        if (walk != null) {
                            findings.add(o.name() + ": " + (miss == null || o.reached() != null
                                    ? walkNote(miss == null ? today() : o.reached(), walk)
                                    : "no walkable path from spawn " + data.spawn() + ": " + firstLine(walk)));
                        }
                    } catch (Walk.Unchecked e) {
                        walk = null; // cannot tell: no finding rather than a wrong one
                        if (e.getMessage() != null) {
                            findings.add(o.name() + ": walk not checked: " + e.getMessage());
                        }
                    } catch (Exception e) {
                        // An unusable spawn or an agent error: said, and the last finding stays.
                        findings.add(o.name() + ": walk not checked: " + firstLine(String.valueOf(e.getMessage())));
                    }
                }
            }
            if (miss == null) {
                reached.add(o.name());
            } else {
                misses.put(o, miss);
            }
            results.add(new Objective(o.name(), o.check(), miss == null ? today() : null, false, walk));
        }
        Data current;
        String failed;
        synchronized (this) {
            current = readQuietly();
            failed = merge(current, data.spawn(), results);
        }
        List<String> alreadyReached = new ArrayList<>();
        List<String> open = new ArrayList<>();
        misses.forEach((objective, miss) -> {
            if (current != null && current.objectives().stream().anyMatch(o -> !o.open()
                    && o.name().equals(objective.name()) && o.check().equals(objective.check()))) {
                alreadyReached.add(objective.name());
            } else {
                open.add(objective.name() + " (" + miss + ")");
            }
        });
        StringBuilder out = new StringBuilder("objectives reached: ")
                .append(reached.isEmpty() ? "none" : String.join(", ", reached));
        if (!alreadyReached.isEmpty()) {
            out.append("\nobjectives already reached since the last code change (not again this run): ")
                    .append(String.join(", ", alreadyReached));
        }
        if (!open.isEmpty()) {
            out.append("\nobjectives not reached: ").append(String.join("; ", open));
        }
        for (String f : findings) {
            out.append('\n').append(f);
        }
        if (failed != null) {
            out.append("\nobjectives not saved: ").append(failed);
        }
        return out.toString();
    }

    /**
     * Writes a run's results into the file as it is now: an objective declared again meanwhile with another check keeps
     * its new state, and after a spawn change meanwhile the walk findings stay as declare left them. Null when written,
     * else why not.
     */
    private String merge(Data now, String spawn, List<Objective> results) {
        if (now == null) {
            return "the objectives file is gone or cannot be read";
        }
        boolean sameSpawn = Objects.equals(now.spawn(), spawn);
        List<Objective> all = now.objectives().stream().map(o -> results.stream()
                .filter(r -> r.name().equals(o.name()) && r.check().equals(o.check())).findFirst()
                .map(r -> {
                    String walk = sameSpawn ? r.walk() : o.walk();
                    return r.reached() != null ? new Objective(o.name(), o.check(), r.reached(), false, walk)
                            : o.withWalk(walk);
                }).orElse(o)).toList();
        return write(file.get(), new Data(now.spawn(), all));
    }

    private static String state(Objective o) {
        return o.reached() == null ? "never reached" : o.stale() ? REOPENED + " (" + o.reached() + ")"
                : "reached " + o.reached();
    }

    private static String firstLine(String text) {
        return text.replace('\n', ' ').strip();
    }

    /** A check the agent picked; {@code miss} is null when the game meets it, else what the bot found. */
    sealed interface Check permits InRegion, HasItem, BlockIs, Score, Seen, ByBot {
        String miss(Probe probe) throws Exception;

        /** The check without a bot's name. */
        default Check base() {
            return this;
        }

        /** True when the answer depends on which bot is asked; else the first one is asked alone. */
        default boolean perBot() {
            return true;
        }
    }

    /**
     * Null when the bots of a run meet {@code check}: one named bot must meet it itself, else any bot that played.
     * Otherwise the first bot's miss.
     */
    static String miss(Check check, List<Probe> probes) throws Exception {
        if (check instanceof ByBot b) {
            for (Probe p : probes) {
                if (p.player().equalsIgnoreCase(b.bot())) {
                    return b.check().miss(p);
                }
            }
            return b.bot() + " did not play this run";
        }
        String first = null;
        for (Probe p : check.perBot() ? probes : probes.subList(0, 1)) {
            String miss = check.miss(p);
            if (miss == null) {
                return null;
            }
            first = first == null ? miss : first;
        }
        return first;
    }

    /** A check only {@code bot} can meet. */
    record ByBot(String bot, Check check) implements Check {
        @Override
        public String miss(Probe probe) throws Exception {
            return check.miss(probe);
        }

        @Override
        public Check base() {
            return check;
        }
    }

    record InRegion(Region region) implements Check {
        @Override
        public String miss(Probe probe) {
            for (String v : probe.visited()) {
                String[] p = v.split(" ");
                if (p.length == 4 && p[0].equals(region.world()) && region.contains(Integer.parseInt(p[1]),
                        Integer.parseInt(p[2]), Integer.parseInt(p[3]))) {
                    return null;
                }
            }
            return "the bot never stood in it this run";
        }
    }

    record HasItem(String id) implements Check {
        @Override
        public String miss(Probe probe) {
            return probe.carried().contains(id) ? null : "the bot does not carry " + id;
        }
    }

    record BlockIs(String world, BlockPos pos, String id, List<String> props) implements Check {
        @Override
        public boolean perBot() {
            return false;
        }

        @Override
        public String miss(Probe probe) throws Exception {
            String state = String.valueOf(probe.block(world, pos));
            List<String> has = GameObjectives.props(state);
            boolean same = BlockNames.brief(BlockNames.id(state)).equals(id) && has.containsAll(props);
            return same ? null : Coords.show(pos) + " is " + BlockNames.brief(String.valueOf(state));
        }
    }

    record Score(String objective, String holder, String op, int value) implements Check {
        @Override
        public boolean perBot() {
            return holder.equals("@bot");
        }

        @Override
        public String miss(Probe probe) throws Exception {
            String who = holder.equals("@bot") ? probe.player() : holder;
            String answer = String.valueOf(probe.command("scoreboard players get " + who + " " + objective));
            Matcher m = SCORE_ANSWER.matcher(answer);
            if (!m.find()) {
                // Paper answers bad syntax with the same words, then "see below for error": that is not a missing command.
                if (UNKNOWN_COMMAND.matcher(answer).find() && !answer.contains("see below for error")) {
                    return "score checks need a scoreboard command, which this server has none of: check the sidebar or title text with a seen check instead";
                }
                return "no " + objective + " score for " + who;
            }
            int v = Integer.parseInt(m.group(1));
            boolean met = switch (op) {
                case ">=" -> v >= value;
                case "<=" -> v <= value;
                case ">" -> v > value;
                case "<" -> v < value;
                default -> v == value;
            };
            return met ? null : objective + " is " + v;
        }
    }

    /** Text shown on a channel this run: a case-sensitive part of it, formatting codes stripped. */
    record Seen(String channel, String text) implements Check {
        @Override
        public String miss(Probe probe) {
            String want = CODES.matcher(text).replaceAll("");
            for (String s : probe.seen()) {
                if (s.startsWith(channel + " ")
                        && CODES.matcher(s.substring(channel.length() + 1)).replaceAll("").contains(want)) {
                    return null;
                }
            }
            return "the bot was not shown " + channel + " \"" + text + "\" this run";
        }
    }

    /** Reads a check; {@code world} is used when the check names none. */
    static Check parse(String check, String world) {
        Matcher bot = BY_BOT.matcher(check.strip());
        if (bot.matches()) {
            Check one = parse(bot.group(2), world);
            if (!one.perBot() || one instanceof ByBot) {
                throw new IllegalArgumentException("\"" + check + "\": a bot's name fits region, item, seen and "
                        + "score @bot checks; this one is the same whichever bot plays");
            }
            return new ByBot(bot.group(1), one);
        }
        String[] w = check.strip().split("\\s+", 2);
        String kind = w[0].toLowerCase(Locale.ROOT);
        String rest = w.length > 1 ? w[1].strip() : "";
        String[] p = rest.split("\\s+");
        try {
            switch (kind) {
                case "region" -> {
                    if (p.length < 2 || p.length > 3) {
                        break;
                    }
                    return new InRegion(Coords.region(p.length == 3 ? p[2] : world, p[0] + " " + p[1]));
                }
                case "item" -> {
                    if (p.length != 1 || p[0].isEmpty()) {
                        break;
                    }
                    return new HasItem(BlockNames.brief(p[0]));
                }
                case "block" -> {
                    if (p.length < 2 || p.length > 3) {
                        break;
                    }
                    return new BlockIs(p.length == 3 ? p[2] : world, Coords.pos(p[0]),
                            BlockNames.brief(BlockNames.id(p[1])), props(p[1]));
                }
                case "score" -> {
                    Matcher m = SCORE.matcher(rest);
                    if (!m.matches()) {
                        break;
                    }
                    return new Score(m.group(1), m.group(2), m.group(3), Integer.parseInt(m.group(4)));
                }
                case "seen" -> {
                    Matcher m = SEEN.matcher(rest);
                    if (!m.matches() || !CHANNELS.contains(m.group(1)) || m.group(2).isBlank()) {
                        break;
                    }
                    return new Seen(m.group(1), m.group(2));
                }
                default -> {
                }
            }
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("\"" + check + "\": " + e.getMessage(), e);
        }
        throw new IllegalArgumentException("\"" + check + "\": the check is one of " + CHECKS);
    }

    /** A state's properties as "key=value", in any order. */
    static List<String> props(String state) {
        String s = BlockNames.withoutData(state);
        int open = s.indexOf('[');
        return open < 0 || !s.endsWith("]") || s.length() - open < 3 ? List.of()
                : List.of(s.substring(open + 1, s.length() - 1).replace(" ", "").split(","));
    }

    private String today() {
        return LocalDate.now(clock.withZone(ZoneOffset.UTC)).toString();
    }

    private Data readQuietly() {
        Path path = file.get();
        if (path == null || !Files.isRegularFile(path)) {
            return null;
        }
        try {
            return read(path);
        } catch (IOException | RuntimeException e) {
            return null; // an unreadable file is never overwritten by a status line
        }
    }

    private static Data readOrEmpty(Path path) {
        if (!Files.isRegularFile(path)) {
            return new Data(null, null);
        }
        try {
            return read(path);
        } catch (IOException | RuntimeException e) {
            throw new IllegalArgumentException(path + " cannot be read (" + e.getMessage() + "): fix or delete it");
        }
    }

    private static Data read(Path path) throws IOException {
        Data data = GSON.fromJson(Files.readString(path, StandardCharsets.UTF_8), Data.class);
        return data == null ? new Data(null, null) : data;
    }

    /** Null when written, else why not. */
    private static String write(Path path, Data data) {
        try {
            Files.createDirectories(path.getParent());
            AtomicFile.write(path, to -> Files.writeString(to, GSON.toJson(data) + "\n", StandardCharsets.UTF_8));
            return null;
        } catch (IOException | RuntimeException e) {
            return String.valueOf(e.getMessage());
        }
    }
}
