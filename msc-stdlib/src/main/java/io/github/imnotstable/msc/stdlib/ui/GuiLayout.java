package io.github.imnotstable.msc.stdlib.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;

/**
 * The platform-neutral half of a menu's symbol layout: rows of nine characters, each character your own symbol for
 * a kind of slot. The Gui of each platform binds items and handlers to the symbols; this only finds the slots.
 * There are no stock layouts (ADR 0106).
 */
public final class GuiLayout {
    private final String[] rows;

    public GuiLayout(String... rows) {
        if (rows.length < 1 || rows.length > 6) {
            throw new IllegalArgumentException("A layout has 1 to 6 rows: " + rows.length);
        }
        this.rows = rows.clone();
    }

    /** The slots of {@code symbol}, left to right then top to bottom; columns past the ninth are ignored. */
    public List<Integer> slots(char symbol) {
        List<Integer> out = new ArrayList<>();
        for (int r = 0; r < rows.length; r++) {
            for (int c = 0; c < Math.min(9, rows[r].length()); c++) {
                if (rows[r].charAt(c) == symbol) {
                    out.add(r * 9 + c);
                }
            }
        }
        return out;
    }

    /** Frame numbers 0, 1 ... {@code frames - 1}, 0, 1 ...: one per call, for an animation's icons. */
    public static IntSupplier cycle(int frames) {
        if (frames < 1) {
            throw new IllegalArgumentException("An animation needs at least one frame");
        }
        int[] next = {0};
        return () -> next[0]++ % frames;
    }
}
