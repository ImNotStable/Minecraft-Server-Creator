package io.github.imnotstable.msc.stdlib.vanilla;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.imnotstable.msc.stdlib.sched.Scheduler;
import io.github.imnotstable.msc.stdlib.world.Schem;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Builds saved with {@code structure_save} (Sponge schematics, {@code .schem}) set into a level: the arena reset on a
 * persistent world, where players broke or placed blocks (ADR 0150). Reads versions 2 and 3: blocks, air included, and
 * block entity data (signs, chests, ...); not entities. A .schem keeps no position: place it at the min corner (lowest
 * x, y and z) of the region {@code structure_save} was given. Call {@link Stdlib#init} first.
 */
public final class Structures {
    /** Blocks set per tick, so a large arena does not stall one. */
    static final int BLOCKS_PER_TICK = 8192;

    /** Clients are told, neighbours are not updated and a replaced container spills nothing: a rebuild, not a player edit. */
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SKIP_ON_PLACE
            | Block.UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS;

    private Structures() {}

    /** Width, height and length (x, y, z) of the schematic in {@code file}. */
    public static int[] size(Path file) throws IOException {
        Schem s = Schem.read(file);
        return new int[] {s.width(), s.height(), s.length()};
    }

    /**
     * Sets the schematic in {@code file} with its lowest corner at {@code x, y, z}, up to {@link #BLOCKS_PER_TICK}
     * blocks per tick on the server thread; the future completes once every block and block entity is set. Platform: Minestom places the whole
     * batch at once and cannot fail; here and on Paper the future can finish later and fail. A cell in
     * an unloaded chunk loads it on the spot (the first tick that touches it is slower). A file that is not a schematic,
     * or names a block this game lacks, throws {@link IOException} here, before anything changes. A block entity whose
     * data is missing or malformed completes the future exceptionally, naming the cells.
     */
    public static CompletableFuture<Void> place(ServerLevel level, Path file, int x, int y, int z) throws IOException {
        Schem s = Schem.read(file);
        BlockState[] blocks = new BlockState[s.palette().length];
        for (int i = 0; i < blocks.length; i++) {
            if (s.palette()[i] != null) { // null is a gap in the palette: no cell uses it (Schem checked)
                blocks[i] = parse(file, s.palette()[i]);
            }
        }
        CompletableFuture<Void> done = new CompletableFuture<>();
        Scheduler.Task[] task = new Scheduler.Task[1];
        int[] cell = {0};
        task[0] = Stdlib.scheduler().repeat(0, 1, () -> {
            try {
                int end = Math.min(s.states().length, cell[0] + BLOCKS_PER_TICK);
                BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
                for (; cell[0] < end; cell[0]++) {
                    int c = cell[0];
                    pos.set(x + c % s.width(), y + c / (s.width() * s.length()), z + c / s.width() % s.length());
                    level.setBlock(pos, blocks[s.states()[c]], FLAGS);
                }
                if (cell[0] < s.states().length) {
                    return;
                }
                task[0].cancel();
                List<String> failed = new ArrayList<>();
                for (Schem.BlockEntity be : s.blockEntities()) {
                    if (!merge(level, new BlockPos(x + be.x(), y + be.y(), z + be.z()), be.snbt())) {
                        failed.add((x + be.x()) + " " + (y + be.y()) + " " + (z + be.z()));
                    }
                }
                if (failed.isEmpty()) {
                    done.complete(null);
                } else {
                    done.completeExceptionally(new IllegalStateException(
                            "block entity data failed at " + failed.size() + " blocks: " + failed));
                }
            } catch (RuntimeException e) {
                task[0].cancel();
                done.completeExceptionally(e);
            }
        });
        return done;
    }

    private static BlockState parse(Path file, String state) throws IOException {
        StringReader reader = new StringReader(state);
        try {
            BlockState parsed = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK, reader, false).blockState();
            if (!reader.canRead()) {
                return parsed;
            }
        } catch (CommandSyntaxException e) {
            throw new IOException(file.getFileName() + ": palette entry " + state + " is not a block state this game knows", e);
        }
        throw new IOException(file.getFileName() + ": palette entry " + state + " has text after the block state");
    }

    /** What {@code /data merge block} does: the saved data with the patch merged in, loaded back. False on a failure. */
    private static boolean merge(ServerLevel level, BlockPos pos, String snbt) {
        BlockEntity entity = level.getBlockEntity(pos);
        if (entity == null) {
            return false;
        }
        try {
            CompoundTag patch = TagParser.parseCompoundFully(snbt);
            for (String key : List.of("id", "x", "y", "z")) {
                patch.remove(key);
            }
            CompoundTag merged = entity.saveWithFullMetadata(level.registryAccess()).copy().merge(patch);
            entity.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), merged));
            entity.setChanged();
            return true;
        } catch (CommandSyntaxException e) {
            return false;
        }
    }
}
