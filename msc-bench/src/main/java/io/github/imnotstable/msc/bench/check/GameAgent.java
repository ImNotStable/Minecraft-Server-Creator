package io.github.imnotstable.msc.bench.check;

import io.github.imnotstable.msc.bench.Text;
import io.github.imnotstable.msc.bot.BlockSource;
import io.github.imnotstable.msc.protocol.op.Ops;
import io.github.imnotstable.msc.protocol.transport.CoreServer;
import io.github.imnotstable.msc.protocol.transport.RequestHandler;
import io.github.imnotstable.msc.protocol.world.BlockGrid;
import io.github.imnotstable.msc.protocol.world.Region;
import java.io.IOException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.HexFormat;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * The player check's stand-in for core: the game's jar carries the MSC agent, which connects to whatever
 * {@code MSC_CORE_ADDRESS} and {@code MSC_TOKEN} name, so the check listens on a loopback port with a fresh token and
 * reads the game's real blocks through it for the test player (proposal 34, ADR 0144). The token goes to the server
 * only through its environment and is never printed.
 */
final class GameAgent implements AutoCloseable {

    /** How long the check waits for the agent after the server is ready before it falls back to flat ground. */
    static final Duration WAIT = Duration.ofSeconds(15);

    private static final Duration READ_TIMEOUT = Duration.ofSeconds(30);

    private final CompletableFuture<CoreServer.AgentSession> first = new CompletableFuture<>();
    /** The newest session: an agent that reconnects replaces the one before. */
    private volatile CoreServer.AgentSession latest;
    private final String token;
    private final CoreServer server;

    GameAgent() throws IOException {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        token = HexFormat.of().formatHex(bytes);
        server = CoreServer.start(0, token, RequestHandler.none(), new CoreServer.AgentListener() {
            @Override
            public void connected(CoreServer.AgentSession session) {
                latest = session;
                first.complete(session);
            }
        }, Duration.ofSeconds(10));
    }

    /** {@code builder}, with the environment that points the game's agent at this listener. */
    ProcessBuilder environment(ProcessBuilder builder) {
        builder.environment().put("MSC_CORE_ADDRESS", server.address());
        builder.environment().put("MSC_TOKEN", token);
        return builder;
    }

    /**
     * Where the test player's blocks come from: the game's agent, or {@code fallback} when there is none. An agent
     * that leaves or fails a read mid-script hands over to {@code fallback} for the rest of the check, so a correct
     * game does not fail for it; {@link #note()} says which happened.
     */
    final class Blocks {
        private final boolean fromAgent;
        private final BlockSource fallback;
        private volatile String failure;

        private Blocks(boolean fromAgent, BlockSource fallback) {
            this.fromAgent = fromAgent;
            this.fallback = fallback;
        }

        BlockSource source() {
            return fromAgent ? this::read : fallback;
        }

        /** {@code blocks: agent}, {@code blocks: flat} or {@code blocks: agent then flat (<why>)}. */
        String note() {
            String why = failure;
            return !fromAgent ? "blocks: flat" : why == null ? "blocks: agent" : "blocks: agent then flat (" + why + ")";
        }

        private BlockGrid read(Region region) throws Exception {
            if (failure == null) {
                CoreServer.AgentSession session = latest;
                try {
                    return session.connection().call(Ops.WORLD_READ, new Ops.ReadParams(region, false), READ_TIMEOUT)
                            .get().grid();
                } catch (InterruptedException e) {
                    throw e;
                } catch (Exception e) {
                    Throwable cause = e instanceof ExecutionException && e.getCause() != null ? e.getCause() : e;
                    failure = session.connection().isOpen() && session == latest
                            ? "read failed: " + Text.singleLine(String.valueOf(cause.getMessage()), 80)
                            : "agent left";
                }
            }
            return fallback.read(region);
        }
    }

    /**
     * The game's blocks read through its agent ({@code blocks: agent}), or {@code fallback} ({@code blocks: flat})
     * when no agent connected within {@code wait} or it cannot read the world.
     */
    Blocks blocks(Duration wait, BlockSource fallback) throws InterruptedException {
        CoreServer.AgentSession session;
        try {
            session = first.get(Math.max(0, wait.toMillis()), TimeUnit.MILLISECONDS);
        } catch (ExecutionException | TimeoutException e) {
            return new Blocks(false, fallback);
        }
        return new Blocks(session.agent().operations().contains(Ops.WORLD_READ.name()), fallback);
    }

    @Override
    public void close() {
        try {
            server.close();
        } catch (IOException e) {
            // The listener is gone either way; nothing the check reports depends on it.
        }
    }
}
