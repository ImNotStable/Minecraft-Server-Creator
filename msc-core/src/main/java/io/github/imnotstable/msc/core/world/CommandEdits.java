package io.github.imnotstable.msc.core.world;

import io.github.imnotstable.msc.protocol.world.Region;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * The console commands in a server_command call that change blocks, and where (ADR 0130): the review gate and the
 * passed reviews apply to them as to build_batch. A {@code fill}, {@code setblock} or {@code clone} at absolute
 * coordinates has a box; any other block-changing line ({@code place}, relative {@code ~ ^} coordinates, {@code
 * execute ... run}, a plugin's {@code //} command) has none: MSC cannot tell where it lands.
 */
public final class CommandEdits {
    /** Commands that change blocks somewhere, by their first word (namespace dropped). */
    private static final Set<String> CHANGE_BLOCKS = Set.of("fill", "setblock", "clone", "place", "execute");

    /** One block-changing command line and the box it changes, or null when MSC cannot tell. */
    public record Edit(String command, Region box) {
    }

    private CommandEdits() {
    }

    /**
     * The block-changing lines of {@code commands} (one per line, as server_command takes them) in the world {@code
     * world} gives; it is asked only when there is one. A world it cannot name (no agent connected: the commands go to
     * the console) leaves every box unknown.
     */
    public static List<Edit> of(String commands, java.util.function.Supplier<String> world) {
        List<Edit> lines = of(commands, (String) null);
        if (lines.isEmpty()) {
            return lines;
        }
        String name;
        try {
            name = world.get();
        } catch (RuntimeException e) {
            return lines;
        }
        return of(commands, name);
    }

    /** As {@link #of(String, java.util.function.Supplier)} in {@code world}; null leaves every box unknown. */
    public static List<Edit> of(String commands, String world) {
        List<Edit> out = new ArrayList<>();
        for (String line : commands.split("\\R")) {
            String c = line.strip();
            // A proxy's backend (@lobby ...) runs no agent and has no reviews (ADR 0088).
            if (c.isEmpty() || c.startsWith("@")) {
                continue;
            }
            c = c.startsWith("/") ? c.substring(1) : c;
            String[] w = c.split("\\s+");
            String verb = w[0].toLowerCase(Locale.ROOT);
            verb = verb.startsWith("minecraft:") ? verb.substring("minecraft:".length()) : verb;
            if (verb.startsWith("/")) {
                out.add(new Edit(c, null));
            } else if (CHANGE_BLOCKS.contains(verb) && !(verb.equals("execute") && !c.contains(" run "))) {
                out.add(new Edit(c, box(verb, w, world)));
            }
        }
        return out;
    }

    private static Region box(String verb, String[] w, String world) {
        if (world == null) {
            return null;
        }
        int[] n;
        switch (verb) {
            case "setblock" -> {
                n = ints(w, 3);
                return n == null ? null : Region.of(world, n[0], n[1], n[2], n[0], n[1], n[2]);
            }
            case "fill" -> {
                n = ints(w, 6);
                return n == null ? null : Region.of(world, n[0], n[1], n[2], n[3], n[4], n[5]);
            }
            case "clone" -> {
                // The destination: its lowest north-west corner, the size of the source.
                n = ints(w, 9);
                return n == null ? null : Region.of(world, n[6], n[7], n[8],
                        n[6] + Math.abs(n[3] - n[0]), n[7] + Math.abs(n[4] - n[1]), n[8] + Math.abs(n[5] - n[2]));
            }
            default -> {
                return null;
            }
        }
    }

    /** The {@code count} integers after the verb, or null when any is missing or relative. */
    private static int[] ints(String[] w, int count) {
        if (w.length < count + 1) {
            return null;
        }
        int[] out = new int[count];
        for (int i = 0; i < count; i++) {
            try {
                out[i] = Integer.parseInt(w[i + 1]);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return out;
    }
}
