package io.github.imnotstable.msc.core.tools;

import io.github.imnotstable.msc.core.CoreConfig;
import io.github.imnotstable.msc.core.agent.AgentHub;
import io.github.imnotstable.msc.core.server.Profiler;
import io.github.imnotstable.msc.core.server.ServerManager;
import io.github.imnotstable.msc.core.tool.ToolException;
import io.github.imnotstable.msc.core.world.PerfReview;
import io.github.imnotstable.msc.core.world.WorldService;
import io.github.imnotstable.msc.protocol.op.Ops;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/**
 * {@code server_profile} (ADR 0090): a Java Flight Recorder profile of the running server, read into a few lines;
 * {@code review=true} adds measured lag findings (ADR 0141).
 */
final class ServerProfile {
    static final int MAX_SECONDS = 120;

    private ServerProfile() {
    }

    static String run(CoreConfig config, AgentHub hub, ServerManager server, WorldService world, int seconds,
                      boolean review) throws IOException, InterruptedException {
        ProcessHandle process = server.runningProcess().orElseThrow(() -> new ToolException(
                "the server is not running: server_start, load it (player_test, a game), then server_profile"));
        Path file = config.dataDir().resolve("profile").resolve("server.jfr");
        Profiler.Recording r = Profiler.record(process, seconds, file);
        String tps = null;
        if (hub.current() != null) {
            try {
                double t = hub.call(Ops.SERVER_INFO, new Ops.Empty()).tps();
                tps = t > 0 ? String.format(Locale.ROOT, "TPS %.1f", t) : null;
            } catch (Exception e) {
                // The agent's answer is a bonus: the profile stands without it.
            }
        }
        try {
            String report = Profiler.report(r, config.serverDir(), server.platform(), tps)
                    + "\nrecording: " + config.workspace().relativize(file).toString().replace('\\', '/')
                    + " (JDK Mission Control opens it)";
            if (!review) {
                return report;
            }
            // List only (ADR 0141): findings for the AI to weigh, never a gate on dev_cycle or a build.
            return report + "\n" + (hub.current() == null ? "lag review: no agent connected; server_wait for it, then "
                    + "server_profile review=true" : PerfReview.review(hub, world, config.serverDir()));
        } finally {
            if (Files.size(file) > 200L << 20) {
                Files.delete(file); // shortcut: a huge recording is not kept; profile shorter to keep one
            }
        }
    }
}
