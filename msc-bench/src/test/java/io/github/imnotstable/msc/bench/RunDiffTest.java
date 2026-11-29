package io.github.imnotstable.msc.bench;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.imnotstable.msc.bench.check.CheckResult;
import io.github.imnotstable.msc.bench.report.RunDiff;
import io.github.imnotstable.msc.bench.run.AgentResult;
import io.github.imnotstable.msc.bench.run.ResultsFile;
import io.github.imnotstable.msc.bench.run.RunRecord;
import io.github.imnotstable.msc.bench.run.ToolStats;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RunDiffTest {

    @TempDir
    Path dir;

    private static RunRecord attempt(String task, String model, boolean passed, int turns, int renders) {
        return new RunRecord(task, "build", "toolset", 1, "2026-11-29T10:00:00Z", passed, 100_000, false, 0, null,
                new AgentResult(true, false, turns, 1000, 1000, 0, 0, 500, 0.50, model, List.of()),
                new ToolStats(renders, 0, 0, 0, 0, 0,
                        renders == 0 ? Map.of() : Map.of("world_render", new ToolStats.PerTool(renders, 0, 0, 0))),
                List.of(new CheckResult("walls", passed, ""), new CheckResult("roof", true, "")));
    }

    @Test
    void namesAFallingPassRateAndTheCheckThatBroke() {
        RunDiff diff = RunDiff.compare(
                List.of(attempt("build-hut", "opus", true, 10, 4), attempt("build-hut", "opus", true, 10, 4)),
                List.of(attempt("build-hut", "opus", true, 20, 0), attempt("build-hut", "opus", false, 30, 0)));

        assertThat(diff.regressions()).isEqualTo(2);
        assertThat(diff.markdown())
                .contains("| before | opus | 2/2 |", "| after | opus | 1/2 |")
                .contains("| build-hut | toolset | 2/2 → 1/2 | 4/4 → 3/4 | 10 → 25 (+150%) |")
                .contains("- build-hut (toolset): pass rate 2/2 → 1/2")
                .contains("- build-hut (toolset): check walls passed in every before attempt, failed after")
                .contains("- build-hut (toolset): world_render 4.0 → 0.0");
    }

    @Test
    void anImprovementAndATaskOnlyAfterAreNoRegressionButDifferentModelsAreNamed() {
        RunDiff diff = RunDiff.compare(
                List.of(attempt("build-hut", "opus", false, 10, 1)),
                List.of(attempt("build-hut", "sonnet", true, 10, 1), attempt("new-task", "sonnet", true, 5, 0)));

        assertThat(diff.regressions()).isZero();
        assertThat(diff.markdown())
                .startsWith("# Run comparison\n\nBefore: 1 attempts, opus. After: 2 attempts, sonnet. Regressions: 0.\n\n"
                        + "Models differ: before opus, after sonnet; a change may be the model, not your edit.")
                .contains("## Regressions\n\nNone.")
                .contains("- build-hut (toolset): pass rate 0/1 → 1/1")
                .contains("## Only in the after run\n\n- new-task (toolset): only after")
                .contains("where the effort moved.\n\nNo change.");
    }

    @Test
    void aTaskMissingAfterIsARegression() {
        // An after run stopped by a usage limit records only its first attempts: it must not pass.
        RunDiff diff = RunDiff.compare(
                List.of(attempt("build-hut", "opus", true, 10, 1), attempt("old-task", "opus", true, 5, 0)),
                List.of(attempt("build-hut", "opus", true, 10, 1)));

        assertThat(diff.regressions()).isEqualTo(1);
        assertThat(diff.markdown()).doesNotContain("Models differ")
                .contains("- old-task (toolset): ran before, missing after (the after run stopped early or left it out)");
    }

    @Test
    void anAttemptWithoutAModelSaysSo() {
        RunRecord unmeasured = new RunRecord("build-hut", "build", "toolset", 1, "2026-11-29T10:00:00Z", false, 0,
                false, -1, "setup failed", AgentResult.UNKNOWN, ToolStats.NONE, List.of());
        RunDiff diff = RunDiff.compare(List.of(unmeasured), List.of(unmeasured));

        assertThat(diff.markdown()).contains("| before | not reported | 0/1 |")
                .contains("| build-hut | toolset | 0/1 → 0/1 | 0/0 → 0/0 | - → - | - → - | - → - | - → - |");
    }

    @Test
    void diffCommandExitsFailedOnARegression() throws IOException {
        Path before = runDir("before", attempt("build-hut", "opus", true, 10, 0));
        Path after = runDir("after", attempt("build-hut", "opus", false, 10, 0));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        int exit = Main.run(new String[] {"diff", before.toString(), after.toString()},
                new PrintStream(out, true, StandardCharsets.UTF_8));

        assertThat(exit).isEqualTo(Main.FAILED);
        assertThat(out.toString(StandardCharsets.UTF_8)).startsWith("# Run comparison");
        assertThat(Main.run(new String[] {"diff", before.toString(), before.toString()},
                new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8))).isEqualTo(Main.OK);
    }

    @Test
    void diffCommandRefusesAFolderWithoutResults() {
        assertThatThrownBy(() -> Main.run(new String[] {"diff", dir.toString(), dir.toString()},
                new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8)))
                .isInstanceOf(IOException.class).hasMessageContaining("has no results.jsonl");
        assertThatThrownBy(() -> Main.run(new String[] {"diff", dir.toString()},
                new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8)))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("usage: diff <beforeRunDir> <afterRunDir>");
    }

    private Path runDir(String name, RunRecord... records) throws IOException {
        Path run = Files.createDirectory(dir.resolve(name));
        for (RunRecord r : records) {
            ResultsFile.append(run.resolve(ResultsFile.NAME), r);
        }
        return run;
    }
}
