package io.github.imnotstable.msc.core;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.core.world.BuildLedger;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** ADR 0130: the review gate survives a core restart and holds for server_command as for build_batch. */
class ReviewGateBehaviourTest {
    @TempDir
    Path workspace;

    @Test
    void failingBuildsSavedByAnEarlierSessionStopCommandsThatBuildElsewhere() throws Exception {
        Path ledger = CoreConfig.forWorkspace(workspace).dataDir().resolve(BuildLedger.FILE);
        Files.createDirectories(ledger.getParent());
        StringBuilder builds = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            builds.append(i == 0 ? "" : ",").append("{\"id\":\"b").append(i + 1).append("\",\"world\":\"world\",")
                    .append("\"box\":\"").append(i * 100).append(",64,0 ").append(i * 100 + 4).append(",67,4\",")
                    .append("\"made\":\"2026-11-28\",\"reviewed\":\"2026-11-28\",\"status\":\"failing: bare base\"}");
        }
        Files.writeString(ledger, "{\"builds\":[" + builds + "]}");
        try (CoreHarness h = new CoreHarness(workspace).withAgent()) {
            assertThat(h.error("server_command", "command", "say hi\nfill 500 64 500 502 66 502 stone"))
                    .as("a fill away from every failing build must be refused while 3 reviews fail")
                    .startsWith("error: not run: fill 500 64 500 502 66 502 stone changes blocks at world 500,64,500")
                    .contains("3 reviews still fail");
            assertThat(h.error("server_command", "command", "setblock ~ ~1 ~ stone"))
                    .contains("where MSC cannot tell");
            assertThat(h.error("build_batch", "steps", "fill 500,64,500 502,66,502 stone"))
                    .contains("nothing placed: 3 reviews still fail");
            assertThat(h.ok("server_command", "command", "fill 1 64 1 2 65 2 stone")).doesNotContain("not run");
        }
    }
}
