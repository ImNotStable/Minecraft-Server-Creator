package io.github.imnotstable.msc.bot;

import java.util.List;
import java.util.Set;

/**
 * A joined test player. The core only talks to this interface, because a bot for an older protocol version is a
 * {@link TestPlayer} loaded in its own class loader (see {@link Bots}).
 */
public interface Bot extends AutoCloseable {
    String name();

    /** Still in the game: not kicked and the connection is open. */
    boolean connected();

    /** Why the player was disconnected, or null while connected. */
    String disconnectReason();

    /** Run script lines and report what happened, one line per step plus what the server said. */
    String run(List<String> lines, String world) throws InterruptedException;

    /**
     * The blocks the player's feet stood in during the last {@link #run}, as "world x y z", for objective checks
     * (ADR 0132). Empty for a bot that does not keep them.
     */
    default Set<String> visited() {
        return Set.of();
    }

    /**
     * Texts shown to the player during the last {@link #run}, as "channel text" with formatting codes stripped; channel
     * is title, subtitle, chat, actionbar, sidebar or bossbar. For seen objectives (ADR 0132).
     */
    default Set<String> seen() {
        return Set.of();
    }

    /** The item ids the player carries now (held, hotbar, backpack, worn), such as "diamond". */
    default Set<String> carried() {
        return Set.of();
    }

    @Override
    void close();
}
