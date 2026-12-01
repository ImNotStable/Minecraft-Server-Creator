package io.github.imnotstable.msc.stdlib.util;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Counts what holds each chunk loaded (a hologram, say), so the last release lets go and no earlier one does. The first
 * holder of a key runs {@code take}; if it returns false the chunk was already held by someone else (the game's own
 * ticket or forced flag), and the last release leaves that hold alone. For platform adapters; games rarely need it.
 *
 * @param <K> a chunk key: the world and the chunk coordinates
 */
public final class ChunkHolds<K> {
    private final Map<K, int[]> held = new HashMap<>(); // {count, 1 if we took the hold}

    /** Counts one more holder of {@code key}; {@code take} runs for the first and says whether it took the hold. */
    public synchronized void acquire(K key, BooleanSupplier take) {
        int[] h = held.computeIfAbsent(key, k -> new int[2]);
        if (h[0]++ == 0 && take.getAsBoolean()) {
            h[1] = 1;
        }
    }

    /** Counts one holder less; {@code drop} runs for the last one, only if {@code acquire} took the hold. */
    public synchronized void release(K key, Runnable drop) {
        int[] h = held.get(key);
        if (h != null && --h[0] == 0) {
            held.remove(key);
            if (h[1] == 1) {
                drop.run();
            }
        }
    }

    /** Calls {@code drop} for every key whose hold we took, then forgets all holds: for shutdown, when the game saves them. */
    public synchronized void drainTaken(Consumer<K> drop) {
        held.forEach((k, h) -> {
            if (h[1] == 1) {
                drop.accept(k);
            }
        });
        held.clear();
    }
}
