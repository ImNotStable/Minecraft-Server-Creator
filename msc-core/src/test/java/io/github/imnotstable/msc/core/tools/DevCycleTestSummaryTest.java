package io.github.imnotstable.msc.core.tools;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DevCycleTestSummaryTest {
    private static final long CHECK_STARTED = 1_800_000_000_000L;

    @TempDir
    Path project;

    @Test
    void sumsFreshReportsAtOrAfterCheckStart() throws IOException {
        report("First", CHECK_STARTED, 5, 0, 0);
        report("Second", CHECK_STARTED + 1000, 6, 0, 0);
        report("Old", CHECK_STARTED - 1000, 30, 0, 0);

        assertThat(DevCycle.testSummary(project, CHECK_STARTED)).isEqualTo("tests: 11 passed (2 classes)");
    }

    @Test
    void excludesSkippedTestsFromPassedCount() throws IOException {
        report("First", CHECK_STARTED, 12, 1, 0);

        assertThat(DevCycle.testSummary(project, CHECK_STARTED)).isEqualTo("tests: 11 passed, 1 skipped (1 class)");
    }

    @Test
    void excludesFailuresWhenGradleAllowsThem() throws IOException {
        report("First", CHECK_STARTED, 12, 0, 1);

        assertThat(DevCycle.testSummary(project, CHECK_STARTED)).isEqualTo("tests: 11 passed, 1 failed (1 class)");
    }

    @Test
    void oldReportsMeanGradleDidNotRerunTests() throws IOException {
        report("Old", CHECK_STARTED - 1000, 11, 0, 0);

        assertThat(DevCycle.testSummary(project, CHECK_STARTED))
                .isEqualTo("tests: up to date, Gradle did not rerun them (nothing they depend on changed)");
    }

    @Test
    void emptyOrMissingReportsMeanNoTests() throws IOException {
        assertThat(DevCycle.testSummary(project, CHECK_STARTED)).isEqualTo("tests: none in src/test");
        Files.createDirectories(project.resolve("build/test-results/test"));
        assertThat(DevCycle.testSummary(project, CHECK_STARTED)).isEqualTo("tests: none in src/test");
    }

    private void report(String name, long modified, int tests, int skipped, int failures) throws IOException {
        Path dir = Files.createDirectories(project.resolve("build/test-results/test"));
        Path report = Files.writeString(dir.resolve("TEST-" + name + ".xml"), """
                <?xml version="1.0" encoding="UTF-8"?>
                <testsuite name="%s" tests="%d" skipped="%d" failures="%d" errors="0">
                  <properties/>
                </testsuite>
                """.formatted(name, tests, skipped, failures));
        Files.setLastModifiedTime(report, FileTime.fromMillis(modified));
    }
}
