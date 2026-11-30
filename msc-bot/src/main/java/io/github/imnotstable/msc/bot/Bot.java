package io.github.imnotstable.msc.bot;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.LongSupplier;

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

    /** One action's outcome, with a screen when the action was a view. */
    record StepResult(String text, boolean ok, Screen screen, boolean miss) {
        public StepResult(String text, boolean ok, Screen screen) {
            this(text, ok, screen, false);
        }

        public static StepResult miss(String reason) {
            return new StepResult("miss: " + reason, true, null, true);
        }
    }

    @FunctionalInterface
    interface StepListener<E extends Exception> {
        void accept(StepResult result) throws E;
    }

    /** Reports each finished step before starting the next one, without chat or other server events. */
    default <E extends Exception> String run(List<String> lines, String world, StepListener<E> result)
            throws InterruptedException, E {
        return run(lines, world);
    }

    /**
     * As {@link #run(List, String, StepListener)}; {@code serverAge} reads the server's world age in ticks (-1 when
     * unknown) before and after the call, for a time line the bot's own world-time packets cannot fill.
     */
    default <E extends Exception> String run(List<String> lines, String world, StepListener<E> result,
                                             LongSupplier serverAge) throws InterruptedException, E {
        return run(lines, world, result);
    }

    /** Starts a cue window with a step number shared by every bot. A new bot also counts cues from its join. */
    default void startScript(AtomicInteger stepNumber, boolean joinedThisCall) {
    }

    /** The names of every test player of this session, this one included: a bare attack or look skips them. */
    default void fellows(Set<String> names) {
    }

    /** Ends the cue window and releases its history. */
    default void endScript() {
    }

    /**
     * Report a turn with its status and timing separate from actions and events; firstStep is the first action's
     * number in the player_test script.
     */
    default <E extends Exception> TurnReport runTurn(List<String> lines, String world, StepListener<E> result,
                                                    LongSupplier serverAge, int firstStep) throws InterruptedException, E {
        return new TurnReport(run(lines, world, result, serverAge), null, null);
    }

    record TurnReport(String text, Status status, Timing timing) {
    }

    record Status(String position, String facing, String condition) {
        public boolean sameState(Status other) {
            return other != null && position.equals(other.position) && condition.equals(other.condition);
        }

        public String line() {
            return position + facing + condition;
        }
    }

    /** Timing of one turn, or of several turns by the same player. Death offsets use that player's active time. */
    record Timing(long elapsed, long ticks, boolean fromServer, String unknown, String afterJoin, List<Long> deaths) {
        public Timing plus(Timing next) {
            List<Long> combined = new ArrayList<>(deaths);
            for (long death : next.deaths) {
                combined.add(elapsed + death);
            }
            return new Timing(elapsed + next.elapsed, ticks + next.ticks, fromServer && next.fromServer,
                    unknown != null ? unknown : next.unknown,
                    afterJoin != null ? afterJoin : next.afterJoin, combined);
        }

        public String line(String player, boolean stepped) {
            if (!stepped && afterJoin == null && deaths.isEmpty()) {
                return "";
            }
            String count = unknown != null ? "server ticks unknown (" + unknown + ")" : ticks + " server ticks"
                    + (fromServer ? " (from the server)" : "");
            String scope = player.isEmpty() ? "in this call" : "in " + player.replaceAll(", *$", "") + "'s turns";
            StringBuilder line = new StringBuilder("time: ").append(player).append(Hud.seconds(elapsed))
                    .append(" wall-clock, ").append(count).append(" ").append(scope);
            if (afterJoin != null) {
                line.append("; after join: ").append(afterJoin);
            }
            if (!deaths.isEmpty()) {
                line.append("; deaths at ").append(String.join(", ", deaths.stream().map(Hud::seconds).toList()));
            }
            return line.toString();
        }
    }

    /**
     * The blocks the player's feet stood in during the last {@link #run}, as "world x y z", for objective checks
     * (ADR 0132). Empty for a bot that does not keep them.
     */
    default Set<String> visited() {
        return Set.of();
    }

    /**
     * Texts the game showed the player since it joined or since {@link #clearSeen}, as "channel text" with formatting
     * codes stripped; channel is title, subtitle, chat (system chat), actionbar, sidebar or bossbar. For seen
     * objectives (ADR 0132).
     */
    default Set<String> seen() {
        return Set.of();
    }

    /** Forget what {@link #seen} holds: called at the start of each player_test call for a bot already joined. */
    default void clearSeen() {
    }

    /** The item ids the player carries now (held, hotbar, backpack, worn), such as "diamond". */
    default Set<String> carried() {
        return Set.of();
    }

    /** The world spawn the server sent, as "x,y,z dimension", or null before it came or for a bot that does not keep it. */
    default String worldSpawn() {
        return null;
    }

    @Override
    void close();
}
