package io.github.imnotstable.msc.protocol.op;

import io.github.imnotstable.msc.protocol.Limits;
import io.github.imnotstable.msc.protocol.world.BlockGrid;
import io.github.imnotstable.msc.protocol.world.BlockPos;
import io.github.imnotstable.msc.protocol.world.Region;
import java.util.List;
import java.util.Objects;

/**
 * Every operation the core can ask an agent to run, with its parameter and result types.
 *

 * <p>Required parameters are checked when the request is decoded, so a missing one comes back
 * as {@code invalid_params} before any handler runs.
 *
 * <p>Agents do the minimum inside the server (read and write blocks, run commands). Everything that
 * shapes output for the AI, such as text slices, summaries and log condensing, happens in the core.
 * Block states are vanilla strings such as {@code minecraft:stone} or
 * {@code minecraft:oak_stairs[facing=north]}.
 */
public final class Ops {
    private Ops() {
    }

    /** Parameters for operations that take none. */
    public record Empty() {
    }

    // ---- server ---------------------------------------------------------------------------

    /** Basic facts about the running server. */
    public static final OpSpec<Empty, ServerInfo> SERVER_INFO =
            new OpSpec<>("server.info", Empty.class, ServerInfo.class);

    /** {@code worldAge} is the first world's age in ticks; null when the agent is older or cannot say. */
    public record ServerInfo(String platform, String platformVersion, String minecraftVersion,
                             List<String> worlds, int onlinePlayers, double tps, Long worldAge) {
    }

    /** Run a console command and capture what it printed. */
    public static final OpSpec<CommandParams, CommandResult> SERVER_COMMAND =
            new OpSpec<>("server.command", CommandParams.class, CommandResult.class);

    public record CommandParams(String command) {
        public CommandParams {
            Objects.requireNonNull(command, "command");
        }
    }

    /**
     * @param output the feedback lines, at most {@link Limits#MAX_RESULT_TEXT_CHARS} characters in all (each line
     *               counts one more). The line that crosses it is cut with {@link Limits#cut}; lines after it are
     *               left out and {@link #cutLine} ends the output.
     */
    public record CommandResult(boolean success, List<String> output) {
        /** The last line of an output that left lines out. */
        public static String cutLine(long linesLeftOut) {
            return "[output cut at " + Limits.MAX_RESULT_TEXT_CHARS + " characters: " + linesLeftOut + " more line"
                    + (linesLeftOut == 1 ? "" : "s") + " not shown]";
        }
    }

    // ---- world: read ----------------------------------------------------------------------

    /** Read the blocks (and optionally entities) of a region, at most {@code Limits.MAX_REGION_VOLUME}. */
    public static final OpSpec<ReadParams, ReadResult> WORLD_READ =
            new OpSpec<>("world.read", ReadParams.class, ReadResult.class);

    /**
     * @param includeSigns     also report the text of signs in the region (see {@link SignText}); off by default
     * @param includeBlockData also give each block with block entity data (chest items, sign text, a spawner's mob)
     *                         its own palette entry: the state, then the data as SNBT, as {@code /setblock} takes it,
     *                         such as {@code minecraft:chest[facing=north]{Items:[...]}}. Null means off and is left
     *                         out of the frame, so older frames are unchanged; {@code false} is stored as null.
     */
    public record ReadParams(Region region, boolean includeEntities, boolean includeSigns, Boolean includeBlockData) {
        public ReadParams {
            Objects.requireNonNull(region, "region");
            includeBlockData = Boolean.TRUE.equals(includeBlockData) ? Boolean.TRUE : null;
        }

        public ReadParams(Region region, boolean includeEntities, boolean includeSigns) {
            this(region, includeEntities, includeSigns, null);
        }

        public ReadParams(Region region, boolean includeEntities) {
            this(region, includeEntities, false);
        }

        /** Whether block entity data was asked for. */
        public boolean blockData() {
            return Boolean.TRUE.equals(includeBlockData);
        }
    }

    /** @param signs signs with text, only when asked for with {@code includeSigns}; never null */
    public record ReadResult(BlockGrid grid, List<EntitySummary> entities, List<SignText> signs) {
        public ReadResult {
            entities = entities == null ? List.of() : entities;
            signs = signs == null ? List.of() : List.copyOf(signs);
        }

        public ReadResult(BlockGrid grid, List<EntitySummary> entities) {
            this(grid, entities, List.of());
        }
    }

    /**
     * The text on one sign. Only signs with some text are reported. Each line is cut to
     * {@link Limits#MAX_SIGN_LINE_CHARS} with {@link Limits#cut}.
     *
     * @param front the four front lines as plain text, blank lines as {@code ""}
     * @param back  the four back lines, or null when the back is blank
     */
    public record SignText(int x, int y, int z, List<String> front, List<String> back) {
        /** Most signs one read returns. */
        public static final int MAX_SIGNS = 1000;

        public SignText {
            front = lines(front);
            back = back == null || isBlank(back) ? null : lines(back);
        }

        /** A sign's text, or null when both sides are blank, so agents can drop it. */
        public static SignText of(int x, int y, int z, List<String> front, List<String> back) {
            boolean frontBlank = front == null || isBlank(front);
            boolean backBlank = back == null || isBlank(back);
            return frontBlank && backBlank ? null : new SignText(x, y, z, front, back);
        }

        /** Whether a block state such as {@code minecraft:oak_wall_hanging_sign[facing=north]} is a sign. */
        public static boolean isSign(String state) {
            if (state == null) {
                return false;
            }
            int end = state.indexOf('[');
            return (end < 0 ? state : state.substring(0, end)).endsWith("_sign");
        }

        /**
         * Positions of the sign blocks in a grid, so an agent looks up block entities only where a sign is,
         * at most {@link #MAX_SIGNS}.
         */
        public static List<BlockPos> positions(BlockGrid grid) {
            boolean[] sign = new boolean[grid.palette().size()];
            boolean any = false;
            for (int i = 0; i < sign.length; i++) {
                sign[i] = isSign(grid.palette().get(i));
                any |= sign[i];
            }
            List<BlockPos> out = new java.util.ArrayList<>();
            if (!any) {
                return out;
            }
            Region r = grid.region();
            int[] blocks = grid.blocks();
            for (int i = 0; i < blocks.length && out.size() < MAX_SIGNS; i++) {
                if (blocks[i] >= 0 && sign[blocks[i]]) {
                    int x = i % r.sizeX();
                    int z = (i / r.sizeX()) % r.sizeZ();
                    int y = i / (r.sizeX() * r.sizeZ());
                    out.add(r.min().offset(x, y, z));
                }
            }
            return out;
        }

        private static List<String> lines(List<String> lines) {
            List<String> out = new java.util.ArrayList<>(4);
            if (lines != null) {
                for (int i = 0; i < Math.min(4, lines.size()); i++) {
                    out.add(lines.get(i) == null ? "" : Limits.cut(lines.get(i), Limits.MAX_SIGN_LINE_CHARS));
                }
            }
            while (out.size() < 4) {
                out.add("");
            }
            return List.copyOf(out);
        }

        private static boolean isBlank(List<String> lines) {
            return lines.stream().allMatch(l -> l == null || l.isBlank());
        }
    }

    /** @param name cut to {@link Limits#MAX_TEXT_CHARS} with {@link Limits#cut}; null when it has none */
    public record EntitySummary(String type, double x, double y, double z, String name) {
        public EntitySummary {
            name = Limits.cut(name, Limits.MAX_TEXT_CHARS);
        }
    }

    /**
     * List the entities in a region with what a game check needs: type, name, scoreboard tags, health and position.
     * Unlike {@link #WORLD_READ} it reads no blocks, so the region may be far larger than
     * {@code Limits.MAX_REGION_VOLUME}. Only loaded chunks are searched.
     */
    public static final OpSpec<EntitiesParams, EntitiesResult> WORLD_ENTITIES =
            new OpSpec<>("world.entities", EntitiesParams.class, EntitiesResult.class);

    /**
     * @param type  only entities of this type, such as {@code minecraft:zombie}; null for all
     * @param limit most entities to return; {@code total} still counts them all
     */
    public record EntitiesParams(Region region, String type, int limit) {
        public EntitiesParams {
            Objects.requireNonNull(region, "region");
        }
    }

    public record EntitiesResult(List<EntityInfo> entities, int total) {
        /** Most entities one answer carries. */
        public static final int MAX_ENTITIES = 1000;

        /**
         * What every agent answers: {@code found} sorted by type, then x, z and y, cut to {@code limit} (at most
         * {@link #MAX_ENTITIES}; 0 or less means that maximum) and to {@link Limits#MAX_RESULT_TEXT_CHARS} of names
         * and tags, with {@code total} counting them all. Fewer entities than {@code total} marks the cut.
         */
        public static EntitiesResult of(List<EntityInfo> found, int limit) {
            int max = limit <= 0 ? MAX_ENTITIES : Math.min(limit, MAX_ENTITIES);
            List<EntityInfo> sorted = found.stream().sorted(java.util.Comparator.comparing(EntityInfo::type)
                    .thenComparingDouble(EntityInfo::x).thenComparingDouble(EntityInfo::z)
                    .thenComparingDouble(EntityInfo::y)).limit(max).toList();
            long text = 0;
            int fit = 0;
            for (EntityInfo e : sorted) {
                text += e.textChars();
                if (text > Limits.MAX_RESULT_TEXT_CHARS) {
                    break;
                }
                fit++;
            }
            return new EntitiesResult(sorted.subList(0, fit), found.size());
        }
    }

    /**
     * One entity.
     *
     * @param name      player name, custom name or a text display's text, cut to {@link Limits#MAX_TEXT_CHARS} with
     *                  {@link Limits#cut}; null when it has none
     * @param tags      scoreboard tags, empty when none; each cut like {@code name}
     * @param health    current health; null for entities that are not alive (items, displays, minecarts)
     * @param maxHealth maximum health; null like {@code health}
     */
    public record EntityInfo(String type, String uuid, double x, double y, double z, String name,
                             List<String> tags, Double health, Double maxHealth) {
        public EntityInfo {
            Objects.requireNonNull(type, "type");
            name = Limits.cut(name, Limits.MAX_TEXT_CHARS);
            tags = tags == null ? List.of()
                    : List.copyOf(tags.stream().map(t -> Limits.cut(t, Limits.MAX_TEXT_CHARS)).toList());
        }

        /** Characters of name and tags, what {@link EntitiesResult#of} budgets. */
        long textChars() {
            long n = name == null ? 0 : name.length();
            for (String t : tags) {
                n += t.length();
            }
            return n;
        }
    }

    /** Highest non-air block per column over an X-Z area. */
    public static final OpSpec<HeightmapParams, HeightmapResult> WORLD_HEIGHTMAP =
            new OpSpec<>("world.heightmap", HeightmapParams.class, HeightmapResult.class);

    /** {@code min} and {@code max} use only x and z; y is ignored. */
    public record HeightmapParams(String world, BlockPos min, BlockPos max) {
        public HeightmapParams {
            Objects.requireNonNull(world, "world");
            Objects.requireNonNull(min, "min");
            Objects.requireNonNull(max, "max");
        }
    }

    /** Heights in Z-then-X order (X changes fastest), one per column. */
    public record HeightmapResult(int minX, int minZ, int sizeX, int sizeZ, int[] heights) {
    }

    // ---- world: write ---------------------------------------------------------------------

    /**
     * Write a palette grid; cells set to -1 are left as they are. The one block-writing op: every build is a grid. A
     * palette entry may end in block entity data as SNBT ({@code minecraft:chest{Items:[...]}}), merged into the placed
     * block's data as {@code /data merge block} does; data on a block that keeps none is refused with
     * {@code invalid_params} before anything changes.
     */
    public static final OpSpec<WriteParams, EditResult> WORLD_WRITE =
            new OpSpec<>("world.write", WriteParams.class, EditResult.class);

    public record WriteParams(BlockGrid grid, boolean updatePhysics) {
        public WriteParams {
            Objects.requireNonNull(grid, "grid");
        }
    }

    /** Undo an earlier edit by the id it returned. */
    public static final OpSpec<UndoParams, EditResult> WORLD_UNDO =
            new OpSpec<>("world.undo", UndoParams.class, EditResult.class);

    public record UndoParams(String editId) {
        public UndoParams {
            Objects.requireNonNull(editId, "editId");
        }
    }

    /**
     * Result of every write.
     *
     * @param editId  id to pass to {@link #WORLD_UNDO}
     * @param changed number of blocks whose state actually changed
     */
    public record EditResult(String editId, long changed) {
    }

    // ---- resource pack --------------------------------------------------------------------

    /** Send a resource pack to online players and make it the default for new joins. */
    public static final OpSpec<PackParams, PackResult> PACK_APPLY =
            new OpSpec<>("pack.apply", PackParams.class, PackResult.class);

    /** {@code sha1} is the lowercase hex SHA-1 of the zip. */
    public record PackParams(String url, String sha1, boolean required) {
        public PackParams {
            Objects.requireNonNull(url, "url");
            Objects.requireNonNull(sha1, "sha1");
        }
    }

    public record PackResult(int playersSent) {
    }

    /** All operations, for capability lists and dispatch tables. */
    public static final List<OpSpec<?, ?>> ALL = List.of(
            SERVER_INFO, SERVER_COMMAND, WORLD_READ, WORLD_ENTITIES, WORLD_HEIGHTMAP,
            WORLD_WRITE, WORLD_UNDO, PACK_APPLY);

    /** Operation names, in the same order as {@link #ALL}. */
    public static List<String> names() {
        return ALL.stream().map(OpSpec::name).toList();
    }
}
