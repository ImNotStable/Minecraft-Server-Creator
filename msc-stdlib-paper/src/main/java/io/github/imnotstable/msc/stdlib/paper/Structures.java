package io.github.imnotstable.msc.stdlib.paper;

import io.github.imnotstable.msc.stdlib.world.Schem;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.block.TileState;
import org.bukkit.block.data.BlockData;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Builds saved with {@code structure_save} (Sponge schematics, {@code .schem}) set into a world: the arena reset on a
 * persistent world, where players broke or placed blocks (ADR 0150). Reads versions 2 and 3: blocks, air included, and
 * block entity data (signs, chests, ...); not entities. A .schem keeps no position: place it at the min corner (lowest
 * x, y and z) of the region {@code structure_save} was given. Call {@link Stdlib#init} first.
 */
public final class Structures {
    /** Blocks set per tick, so a large arena does not stall one. */
    static final int BLOCKS_PER_TICK = 8192;

    /**
     * Runs a console command; tests replace it. Block entity data goes in with {@code data merge block}, whose success
     * is not readable (it throws "Nothing changed" when the data is unchanged, the normal arena reset), so the result
     * is ignored: malformed SNBT shows only in the console log.
     */
    static Consumer<String> console = cmd -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);

    private Structures() {}

    /** Width, height and length (x, y, z) of the schematic in {@code file}. */
    public static int[] size(Path file) throws IOException {
        Schem s = Schem.read(file);
        return new int[] {s.width(), s.height(), s.length()};
    }

    /**
     * Sets the schematic in {@code file} with its lowest corner at {@code x, y, z}: loads every chunk it covers first,
     * then sets up to {@link #BLOCKS_PER_TICK} blocks per tick on the main thread. The future completes once every
     * block and block entity is set. Platform: Minestom places the whole batch at once and cannot fail; here and on vanilla the future can finish later and fail. A block entity merge that fails completes it exceptionally, naming the cells. A file that is not a schematic, or names a block this server lacks, throws
     * {@link IOException} here, before anything changes. The chunks stay loaded (plugin tickets) until the future completes, failed or not;
     * chunks you ticketed yourself stay ticketed.
     */
    public static CompletableFuture<Void> place(World world, Path file, int x, int y, int z) throws IOException {
        Schem s = Schem.read(file);
        BlockData[] blocks = new BlockData[s.palette().length];
        for (int i = 0; i < blocks.length; i++) {
            if (s.palette()[i] == null) {
                continue; // a gap in the palette: no cell uses it (Schem checked)
            }
            try {
                blocks[i] = Bukkit.createBlockData(s.palette()[i]);
            } catch (IllegalArgumentException e) {
                throw new IOException(file.getFileName() + ": palette entry " + s.palette()[i]
                        + " is not a block state this server knows", e);
            }
        }
        List<CompletableFuture<?>> loads = new ArrayList<>();
        List<int[]> tickets = new ArrayList<>();
        for (int cx = x >> 4; cx <= (x + s.width() - 1) >> 4; cx++) {
            for (int cz = z >> 4; cz <= (z + s.length() - 1) >> 4; cz++) {
                // A ticket keeps the chunk loaded between ticks, so getBlockAt never reloads it synchronously.
                // Only ticket what is not ticketed yet: the plugin holds one ticket per chunk, so removing a ticket the game set would unload its arena.
                if (world.addPluginChunkTicket(cx, cz, Stdlib.plugin())) {
                    tickets.add(new int[] {cx, cz});
                }
                loads.add(world.getChunkAtAsync(cx, cz));
            }
        }
        CompletableFuture<Void> done = new CompletableFuture<>();
        // Chunk futures can fail off the main thread: drop the tickets from a scheduled main-thread task.
        done.whenComplete((v, e) -> Bukkit.getScheduler().runTask(Stdlib.plugin(),
                () -> tickets.forEach(t -> world.removePluginChunkTicket(t[0], t[1], Stdlib.plugin()))));
        CompletableFuture.allOf(loads.toArray(new CompletableFuture<?>[0])).whenComplete((v, e) -> {
            if (e != null) {
                done.completeExceptionally(e);
                return;
            }
            // Chunk futures may complete off the main thread: set blocks only from a scheduled main-thread task.
            new BukkitRunnable() {
                int cell;

                @Override
                public void run() {
                    try {
                        int end = Math.min(s.states().length, cell + BLOCKS_PER_TICK);
                        for (; cell < end; cell++) {
                            int cx = cell % s.width();
                            int cz = cell / s.width() % s.length();
                            int cy = cell / (s.width() * s.length());
                            world.getBlockAt(x + cx, y + cy, z + cz).setBlockData(blocks[s.states()[cell]], false);
                        }
                        if (cell < s.states().length) {
                            return;
                        }
                        cancel();
                        List<String> failed = new ArrayList<>();
                        for (Schem.BlockEntity be : s.blockEntities()) {
                            String at = (x + be.x()) + " " + (y + be.y()) + " " + (z + be.z());
                            // the same rule as the vanilla merge: no block entity there is a failure
                            if (!(world.getBlockAt(x + be.x(), y + be.y(), z + be.z()).getState(false) instanceof TileState)) {
                                failed.add(at);
                                continue;
                            }
                            console.accept("execute in " + world.getKey() + " run data merge block " + at + " "
                                    + be.snbt());
                        }
                        if (failed.isEmpty()) {
                            done.complete(null);
                        } else {
                            done.completeExceptionally(new IllegalStateException(
                                    "data merge failed at " + failed.size() + " block entities: " + failed));
                        }
                    } catch (RuntimeException ex) {
                        cancel();
                        done.completeExceptionally(ex);
                    }
                }
            }.runTaskTimer(Stdlib.plugin(), 0, 1);
        });
        return done;
    }
}
