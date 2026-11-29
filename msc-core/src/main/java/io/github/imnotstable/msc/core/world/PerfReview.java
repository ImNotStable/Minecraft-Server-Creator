package io.github.imnotstable.msc.core.world;

import io.github.imnotstable.msc.core.agent.AgentHub;
import io.github.imnotstable.msc.core.backup.WorldFolders;
import io.github.imnotstable.msc.protocol.op.Ops;
import io.github.imnotstable.msc.protocol.world.BlockPos;
import io.github.imnotstable.msc.protocol.world.Region;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;
import java.util.zip.InflaterInputStream;

/**
 * server_profile review=true (ADR 0141): measured lag causes, each with the fix it names. It lists, never gates and
 * never changes the world: mspt from {@code tick query}, entities per loaded chunk and item entities from the agent
 * (every world it reports), block entities per chunk and always-active repeating command blocks from the saved region
 * files, forceloaded chunks from {@code chunk_tickets.dat} (every world folder and dimension: Paper's
 * {@code world_nether} and {@code world_the_end} folders, the 26.x {@code <world>/dimensions/<ns>/<dim>/} folders).
 */
public final class PerfReview {
    static final double TICK_BUDGET_MS = 50;
    static final int ENTITIES_PER_CHUNK = 50;
    static final int BLOCK_ENTITIES_PER_CHUNK = 100;
    static final int ITEM_ENTITIES = 200;
    static final int FORCED_CHUNKS = 64;
    /** Worlds named in the summary line; more (many plugin lobbies) are counted. */
    static final int SUMMARY_WORLDS = 5;
    /** Worst chunks named per finding. */
    static final int WORST = 3;
    /** Region files read in all, newest first: a big generated world has thousands, the loaded area is recent. */
    static final int MAX_REGION_FILES = 32;
    private static final int SEARCH_HALF = WorldService.MAX_ENTITY_SIDE / 2;
    private static final Pattern AVERAGE = Pattern.compile("Average time per tick: ([\\d.,]+)\\s*ms");
    private static final Pattern P95 = Pattern.compile("P95: ([\\d.,]+)\\s*ms");

    private PerfReview() {
    }

    /** Average and 95th percentile tick time in ms; {@code p95} is NaN when the output has no percentiles line. */
    record Tick(double average, double p95) {
    }

    /** A block entity of a saved chunk: id, position and, for command blocks, whether it is always active. */
    record BlockEntity(String id, int x, int y, int z, boolean auto) {
    }

    /** The review's text: one line per finding, or a line saying nothing is over a threshold. */
    public static String review(AgentHub hub, WorldService world, Path serverDir) throws InterruptedException, IOException {
        List<String> findings = new ArrayList<>();
        List<String> measured = new ArrayList<>();
        Tick tick = tick(command(hub, "tick query"));
        if (tick == null) {
            measured.add("mspt not measured (this server has no tick query)");
        } else {
            measured.add(String.format(Locale.ROOT, "mspt %.1f ms of %.0f", tick.average(), TICK_BUDGET_MS));
            findings.addAll(mspt(tick));
        }
        List<String> worlds = hub.call(Ops.SERVER_INFO, new Ops.Empty()).worlds();
        if (worlds == null || worlds.isEmpty()) {
            worlds = List.of(world.world(null));
        }
        int entities = 0;
        int items = 0;
        for (String name : worlds) {
            // shortcut: entities are searched in a 2048-block square around 0,0 of each world; widen when games
            // are built far from spawn.
            Region around = new Region(name, new BlockPos(-SEARCH_HALF, -4096, -SEARCH_HALF),
                    new BlockPos(SEARCH_HALF - 1, 4095, SEARCH_HALF - 1));
            Ops.EntitiesResult all;
            int dropped;
            try {
                all = world.entityInfos(around, null, Ops.EntitiesResult.MAX_ENTITIES);
                dropped = world.entityInfos(around, "minecraft:item", 1).total();
            } catch (RuntimeException e) {
                // One world the agent cannot search (unloaded, a mod's odd level) must not hide the others' findings.
                measured.add(name + ": entities not read (" + e.getMessage() + ")");
                continue;
            }
            String dimension = dimension(name, worlds.getFirst());
            findings.addAll(entities(all.entities(), all.total(), name, dimension));
            findings.addAll(items(dropped, name, dimension));
            entities += all.total();
            items += dropped;
        }
        measured.add(summary(entities, items, worlds));
        command(hub, "save-all flush"); // the files below are as last saved: save first so they are current
        Map<String, List<BlockEntity>> blockEntities = new LinkedHashMap<>();
        int skipped = blockEntities(serverDir,
                (where, b) -> blockEntities.computeIfAbsent(where, k -> new ArrayList<>()).add(b));
        blockEntities.forEach((where, list) -> {
            findings.addAll(blockEntityFindings(list, where));
            findings.addAll(commandBlocks(list, where));
        });
        for (String folder : WorldFolders.in(serverDir)) {
            findings.addAll(forced(ExportLeftovers.forcedChunks(serverDir, folder), folder));
        }
        StringBuilder out = new StringBuilder("lag review (list only, ").append(String.join(", ", measured)).append(')');
        if (skipped > 0) {
            out.append("; ").append(skipped).append(" older region file(s) not read");
        }
        if (findings.isEmpty()) {
            return out.append(": nothing over a threshold").toString();
        }
        findings.forEach(f -> out.append("\n- ").append(f));
        return out.toString();
    }

    private static List<String> command(AgentHub hub, String command) throws InterruptedException {
        try {
            Ops.CommandResult r = hub.call(Ops.SERVER_COMMAND, new Ops.CommandParams(command));
            return r.success() ? r.output() : List.of();
        } catch (RuntimeException e) {
            return List.of(); // Minestom has neither command: the review goes on without them
        }
    }

    /** Reads {@code tick query} output (vanilla en_us text, the console's language); null when it is not there. */
    static Tick tick(List<String> output) {
        String text = String.join("\n", output);
        Matcher avg = AVERAGE.matcher(text);
        if (!avg.find()) {
            return null;
        }
        Matcher p95 = P95.matcher(text);
        return new Tick(number(avg.group(1)), p95.find() ? number(p95.group(1)) : Double.NaN);
    }

    private static double number(String s) {
        return Double.parseDouble(s.replace(',', '.'));
    }

    static List<String> mspt(Tick t) {
        if (t.average() > TICK_BUDGET_MS) {
            return List.of(String.format(Locale.ROOT, "mspt %.1f ms over the last ~5 s is over the %.0f ms budget: the "
                    + "server falls behind (TPS under 20); fix the top owners and areas the profile above names",
                    t.average(), TICK_BUDGET_MS));
        }
        if (t.p95() > TICK_BUDGET_MS) {
            return List.of(String.format(Locale.ROOT, "mspt averages %.1f ms but 1 tick in 20 takes over %.1f ms (P95): "
                    + "lag spikes; spread periodic work (saves, scans, waves) over several ticks", t.average(), t.p95()));
        }
        return List.of();
    }

    /** What the entity counts cover: loaded chunks near 0,0 only, so a farm far out is not seen. */
    static String summary(int entities, int items, List<String> worlds) {
        return entities + " entities and " + items + " items in loaded chunks within " + SEARCH_HALF
                + " blocks of 0,0 in " + (worlds.size() <= SUMMARY_WORLDS ? String.join(", ", worlds)
                : String.join(", ", worlds.subList(0, SUMMARY_WORLDS)) + " and " + (worlds.size() - SUMMARY_WORLDS)
                        + " more");
    }

    /**
     * The dimension id of a world name the agents report: Paper's Bukkit names, which the mod agents copy
     * ({@code world}, {@code world_nether}, {@code world_the_end}), or an id itself.
     */
    static String dimension(String name, String first) {
        if (name.contains(":")) {
            return name;
        }
        if (name.equals(first)) {
            return ExportLeftovers.OVERWORLD;
        }
        if (name.equals(first + "_nether")) {
            return "minecraft:the_nether";
        }
        if (name.equals(first + "_the_end")) {
            return "minecraft:the_end";
        }
        // shortcut: another Paper world is taken to have Bukkit's default key minecraft:<name>; read its folder's
        // dimensions/ entry if plugins key worlds otherwise.
        return "minecraft:" + name.toLowerCase(Locale.ROOT);
    }

    /**
     * {@code y=<min>,dy=<height - 1>} for a kill box spanning the dimension's height (26.3 DimensionTypes: the
     * overworld -64 to 319, the Nether and End 0 to 255); any other dimension gets every height a dimension may have.
     */
    static String heightBox(String dimension) {
        return switch (dimension) {
            case ExportLeftovers.OVERWORLD -> "y=-64,dy=383";
            case "minecraft:the_nether", "minecraft:the_end" -> "y=0,dy=255";
            default -> "y=-2032,dy=4063";
        };
    }

    /** Chunks over {@link #ENTITIES_PER_CHUNK}, worst first, each with its commonest type and the command to clear it. */
    static List<String> entities(List<Ops.EntityInfo> listed, int total, String world, String dimension) {
        Map<Long, Map<String, Integer>> perChunk = new HashMap<>();
        for (Ops.EntityInfo e : listed) {
            perChunk.computeIfAbsent(chunk(Math.floorDiv((int) Math.floor(e.x()), 16), Math.floorDiv((int) Math.floor(e.z()), 16)),
                    k -> new TreeMap<>()).merge(e.type(), 1, Integer::sum);
        }
        String counted = listed.size() < total ? " (first " + listed.size() + " of " + total + " counted)" : "";
        return worst(perChunk, ENTITIES_PER_CHUNK).stream().map(c -> {
            Map.Entry<String, Integer> top = commonest(perChunk.get(c));
            int x = (int) (c >> 32) * 16;
            int z = (int) (long) c * 16;
            return sum(perChunk.get(c)) + " entities in chunk at x " + x + " z " + z + " of " + world + counted
                    + ", mostly " + BlockNames.brief(top.getKey()) + " (" + top.getValue() + "): cap the spawner, farm "
                    + "or breeding there; server_command \"" + ExportLeftovers.in(dimension) + "kill @e[type="
                    + top.getKey() + ",x=" + x + ",z=" + z + "," + heightBox(dimension) + ",dx=15,dz=15]\" clears them";
        }).toList();
    }

    static List<String> items(int items, String world, String dimension) {
        if (items <= ITEM_ENTITIES) {
            return List.of();
        }
        return List.of(items + " item entities on the ground in " + world + " (over " + ITEM_ENTITIES + "): find what "
                + "drops them (a farm, a clear or explosion that kept drops); server_command \""
                + ExportLeftovers.in(dimension) + "kill @e[type=item]\" clears them");
    }

    /** Chunks over {@link #BLOCK_ENTITIES_PER_CHUNK} block entities, worst first. */
    static List<String> blockEntityFindings(List<BlockEntity> all, String world) {
        Map<Long, Map<String, Integer>> perChunk = new HashMap<>();
        for (BlockEntity b : all) {
            perChunk.computeIfAbsent(chunk(b.x() >> 4, b.z() >> 4), k -> new TreeMap<>()).merge(b.id(), 1, Integer::sum);
        }
        return worst(perChunk, BLOCK_ENTITIES_PER_CHUNK).stream().map(c -> {
            Map.Entry<String, Integer> top = commonest(perChunk.get(c));
            return sum(perChunk.get(c)) + " block entities in chunk at x " + (int) (c >> 32) * 16 + " z "
                    + (int) (long) c * 16 + " of " + world + ", mostly " + BlockNames.brief(top.getKey()) + " ("
                    + top.getValue() + "): ticking ones (hoppers, furnaces, spawners) cost every tick; use fewer there "
                    + "or move the logic into code";
        }).toList();
    }

    /** Repeating command blocks set to Always Active: they run their command every tick. */
    static List<String> commandBlocks(List<BlockEntity> all, String world) {
        List<BlockEntity> auto = all.stream()
                .filter(b -> b.auto() && b.id().equals("minecraft:repeating_command_block")).toList();
        if (auto.isEmpty()) {
            return List.of();
        }
        List<String> at = auto.stream().limit(WORST).map(b -> b.x() + "," + b.y() + "," + b.z()).toList();
        return List.of(auto.size() + " always-active repeating command block(s) in " + world + " run every tick (at "
                + String.join("; ", at) + (auto.size() > WORST ? "; ..." : "") + "): move the logic into plugin or "
                + "mod code, or set them to Needs Redstone and power them only when needed");
    }

    static List<String> forced(Map<String, Long> perDimension, String world) {
        List<String> out = new ArrayList<>();
        perDimension.forEach((dim, n) -> {
            if (n > FORCED_CHUNKS) {
                out.add(n + " forceloaded chunks in " + ExportLeftovers.where(world, dim) + " (over " + FORCED_CHUNKS
                        + "), each ticks with no player near: keep only the game area; server_command \""
                        + ExportLeftovers.in(dim) + "forceload query\" lists them, \"forceload remove <from> <to>\" "
                        + "frees the rest");
            }
        });
        return out;
    }

    /**
     * Feeds every block entity of the saved region files of every world folder ({@code region} folders at any depth,
     * so the 26.x per-dimension layout and the older one are both read) to {@code each}, with where it is: the folder,
     * and the dimension when not the overworld. Returns how many region files were left out by
     * {@link #MAX_REGION_FILES}.
     */
    static int blockEntities(Path serverDir, BiConsumer<String, BlockEntity> each) throws IOException {
        Map<Path, String> where = new HashMap<>();
        for (String folder : WorldFolders.in(serverDir)) {
            Path worldDir = serverDir.resolve(folder);
            try (Stream<Path> walk = Files.walk(worldDir, 7)) {
                walk.filter(p -> p.getFileName().toString().endsWith(".mca")
                                && p.getParent().getFileName().toString().equals("region"))
                        .forEach(p -> where.put(p, ExportLeftovers.where(folder, dimensionOf(worldDir, p.getParent()))));
            }
        }
        List<Path> files = where.keySet().stream()
                .sorted(Comparator.comparing(PerfReview::modified).reversed()).toList();
        for (Path file : files.subList(0, Math.min(files.size(), MAX_REGION_FILES))) {
            String at = where.get(file);
            chunks(Files.readAllBytes(file), chunk -> {
                if (chunk.get("block_entities") instanceof List<?> list) {
                    for (Object o : list) {
                        if (o instanceof Map<?, ?> m && m.get("id") instanceof String id && m.get("x") instanceof Integer x
                                && m.get("y") instanceof Integer y && m.get("z") instanceof Integer z) {
                            each.accept(at, new BlockEntity(id, x, y, z, m.get("auto") instanceof Byte b && b != 0));
                        }
                    }
                }
            });
        }
        return Math.max(0, files.size() - MAX_REGION_FILES);
    }

    /**
     * The dimension id of a {@code region} folder: {@code <ns>:<path>} under 26.x's {@code dimensions/<ns>/<path>/}
     * (DimensionType.getStorageFolder), the overworld for a {@code region} folder in the world folder itself, else
     * the folder's own path (a pre-26.1 {@code DIM-1}).
     */
    static String dimensionOf(Path worldDir, Path regionDir) {
        Path rel = worldDir.relativize(regionDir.getParent());
        if (rel.toString().isEmpty()) {
            return ExportLeftovers.OVERWORLD;
        }
        String path = rel.toString().replace('\\', '/');
        if (rel.getNameCount() >= 3 && rel.getName(0).toString().equals("dimensions")) {
            return rel.getName(1) + ":" + path.substring(path.indexOf('/', "dimensions/".length()) + 1);
        }
        return path;
    }

    /**
     * Each chunk of an Anvil region file: a 4 KiB table of sector offsets, then per chunk a length, a compression
     * byte and the NBT. shortcut: LZ4 (4) and oversized external (.mcc) chunks are skipped; read them if a world
     * setting (region-file-compression) or huge chunks make them common.
     */
    static void chunks(byte[] data, Consumer<Map<String, Object>> each) {
        if (data.length < 8192) {
            return;
        }
        ByteBuffer b = ByteBuffer.wrap(data);
        for (int i = 0; i < 1024; i++) {
            long offset = (b.getInt(i * 4) >>> 8) * 4096L;
            if (offset < 8192 || offset + 5 > data.length) {
                continue;
            }
            int length = b.getInt((int) offset);
            if (length < 1 || offset + 4 + length > data.length) {
                continue;
            }
            InputStream raw = new ByteArrayInputStream(data, (int) offset + 5, length - 1);
            try {
                InputStream in = switch (data[(int) offset + 4]) {
                    case 1 -> new GZIPInputStream(raw);
                    case 2 -> new InflaterInputStream(raw);
                    case 3 -> raw;
                    default -> null;
                };
                if (in != null) {
                    each.accept(Nbt.readPlain(in, Nbt.MAX_HEAP));
                }
            } catch (IOException e) {
                // A chunk mid-write or damaged: the review reads the rest.
            }
        }
    }

    private static long modified(Path p) {
        try {
            return Files.getLastModifiedTime(p).toMillis();
        } catch (IOException e) {
            return 0;
        }
    }

    private static long chunk(int cx, int cz) {
        return ((long) cx << 32) | (cz & 0xffffffffL);
    }

    private static List<Long> worst(Map<Long, Map<String, Integer>> perChunk, int threshold) {
        return perChunk.entrySet().stream().filter(e -> sum(e.getValue()) > threshold)
                .sorted(Comparator.comparingInt((Map.Entry<Long, Map<String, Integer>> e) -> sum(e.getValue())).reversed())
                .limit(WORST).map(Map.Entry::getKey).toList();
    }

    private static int sum(Map<String, Integer> counts) {
        return counts.values().stream().mapToInt(Integer::intValue).sum();
    }

    private static Map.Entry<String, Integer> commonest(Map<String, Integer> counts) {
        return counts.entrySet().stream().max(Map.Entry.comparingByValue()).orElseThrow();
    }
}
