package io.github.imnotstable.msc.stdlib.minestom;

import net.kyori.adventure.nbt.BinaryTagIO;
import net.kyori.adventure.nbt.CompoundBinaryTag;
import net.kyori.adventure.nbt.ListBinaryTag;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.instance.Chunk;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.batch.AbsoluteBlockBatch;
import net.minestom.server.instance.block.Block;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Builds saved with {@code structure_save} (Sponge schematics, {@code .schem}) set into an instance. Minestom keeps no
 * world: what build tools set is gone after a restart, so the server's main places its saved builds on every start
 * (ADR 0150). Reads Sponge versions 2 and 3: blocks, air included, and block entity data; not entities. A .schem
 * keeps no position: place it at the min corner (lowest x, y and z) of the region {@code structure_save} was given.
 *
 * To restore a saved build at startup, wait for placement only after the server has started and off the
 * tick thread. If you call {@link #place(Instance, Path, Point) place} before {@code server.start}, let
 * startup continue and chain any work that needs the build from the returned future.
 *
 */
public final class Structures {
    private Structures() {}

    /** A read schematic: its size and one block per cell, x fastest, then z, then y. */
    private record Schem(int sx, int sy, int sz, Block[] blocks) {}

    /** Width, height and length (x, y, z) of the schematic in {@code file}. */
    public static Vec size(Path file) throws IOException {
        Schem s = read(file);
        return new Vec(s.sx(), s.sy(), s.sz());
    }

    /**
     * Sets the schematic in {@code file} at its lowest corner {@code origin} once all covered chunks load. Platform: the whole batch is
     * placed at once and the future cannot fail after the {@link IOException} check; Paper and vanilla place 8192 blocks per tick and
     * their future can finish later and fail on a block entity.
     * After the blocks are set, an instance tick completes the future. Waiting for it before {@code server.start}
     * or on the tick thread can prevent that tick. The future completes after every covered chunk holds its blocks.
     * Placing does not keep the chunks loaded: tick code that reaches one nobody holds throws
     * {@code NullPointerException: Unloaded chunk}, so load the chunks it uses first.
     * An unloaded chunk comes back as generated: placed blocks are lost.
     */
    public static CompletableFuture<Void> place(Instance instance, Path file, Point origin) throws IOException {
        Schem s = read(file);
        int ox = origin.blockX();
        int oy = origin.blockY();
        int oz = origin.blockZ();
        AbsoluteBlockBatch batch = new AbsoluteBlockBatch();
        int i = 0;
        for (int y = 0; y < s.sy(); y++) {
            for (int z = 0; z < s.sz(); z++) {
                for (int x = 0; x < s.sx(); x++) {
                    batch.setBlock(ox + x, oy + y, oz + z, s.blocks()[i++]);
                }
            }
        }
        List<CompletableFuture<Chunk>> loads = new ArrayList<>();
        for (int cx = ox >> 4; cx <= (ox + s.sx() - 1) >> 4; cx++) {
            for (int cz = oz >> 4; cz <= (oz + s.sz() - 1) >> 4; cz++) {
                loads.add(instance.loadChunk(cx, cz));
            }
        }
        CompletableFuture<Void> done = new CompletableFuture<>();
        CompletableFuture.allOf(loads.toArray(new CompletableFuture<?>[0]))
                .thenRun(() -> batch.unsafeApply(instance, _ -> done.complete(null)))
                .exceptionally(e -> {
                    done.completeExceptionally(e);
                    return null;
                });
        return done;
    }

    private static Schem read(Path file) throws IOException {
        CompoundBinaryTag root = BinaryTagIO.unlimitedReader().read(file, BinaryTagIO.Compression.GZIP);
        // Version 3 nests everything under "Schematic"; version 2 is the root itself.
        if (root.get("Schematic") instanceof CompoundBinaryTag v3) {
            root = v3;
        }
        int sx = root.getInt("Width") & 0xFFFF;
        int sy = root.getInt("Height") & 0xFFFF;
        int sz = root.getInt("Length") & 0xFFFF;
        boolean v3 = root.get("Blocks") instanceof CompoundBinaryTag;
        CompoundBinaryTag blocksTag = v3 ? root.getCompound("Blocks") : root;
        CompoundBinaryTag paletteTag = blocksTag.getCompound("Palette");
        byte[] data = blocksTag.getByteArray(v3 ? "Data" : "BlockData");
        ListBinaryTag entities = blocksTag.getList("BlockEntities");
        long volume = (long) sx * sy * sz;
        // Every cell takes at least one byte of data, so this also caps what a broken header can make us allocate.
        if (volume == 0 || volume > data.length) {
            throw new IOException(file.getFileName() + " is not a Sponge schematic (size " + sx + "x" + sy + "x" + sz
                    + ", " + data.length + " bytes of block data)");
        }
        // Indices are dense in files core and WorldEdit write; a gap is tolerated, an index past every state is not.
        int max = -1;
        for (String state : paletteTag.keySet()) {
            max = Math.max(max, paletteTag.getInt(state, -1));
        }
        Block[] palette = new Block[Math.min(max + 1, Block.statesCount())];
        for (String state : paletteTag.keySet()) {
            int index = paletteTag.getInt(state, -1);
            Block block = Block.fromState(state);
            if (index < 0 || index >= palette.length || block == null) {
                throw new IOException(file.getFileName() + ": palette entry " + state + " = " + index
                        + " is not a block state this Minestom knows");
            }
            palette[index] = block;
        }
        Block[] blocks = new Block[(int) volume];
        int pos = 0;
        for (int i = 0; i < blocks.length; i++) {
            int value = 0;
            int shift = 0;
            int b;
            do {
                if (pos >= data.length || shift > 28) {
                    throw new IOException(file.getFileName() + ": block data ends early or is broken at cell " + i);
                }
                b = data[pos++];
                value |= (b & 0x7F) << shift;
                shift += 7;
            } while ((b & 0x80) != 0);
            if (value >= palette.length || palette[value] == null) {
                throw new IOException(file.getFileName() + ": cell " + i + " uses palette index " + value
                        + ", which the palette lacks");
            }
            blocks[i] = palette[value];
        }
        for (int e = 0; e < entities.size(); e++) {
            CompoundBinaryTag entry = entities.getCompound(e);
            int[] p = entry.getIntArray("Pos");
            if (p.length != 3 || p[0] < 0 || p[0] >= sx || p[1] < 0 || p[1] >= sy || p[2] < 0 || p[2] >= sz) {
                continue;
            }
            // Version 2 keeps the data beside Pos and Id, version 3 under Data.
            CompoundBinaryTag nbt = entry.get("Data") instanceof CompoundBinaryTag d ? d
                    : entry.remove("Pos").remove("Id");
            int cell = (p[1] * sz + p[2]) * sx + p[0];
            blocks[cell] = blocks[cell].withNbt(nbt);
        }
        return new Schem(sx, sy, sz, blocks);
    }
}
