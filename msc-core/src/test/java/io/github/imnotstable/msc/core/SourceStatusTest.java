package io.github.imnotstable.msc.core;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** msc_status source=true: dev_cycle's source review without a build, for the bench's game field (ADR 0149). */
class SourceStatusTest {
    @TempDir
    Path workspace;
    private CoreHarness h;

    @BeforeEach
    void start() throws Exception {
        h = new CoreHarness(workspace);
    }

    @AfterEach
    void stop() throws Exception {
        h.close();
    }

    @Test
    void reviewsTheWorkspaceSourceWithoutABuild() throws Exception {
        assertThat(h.ok("msc_status", "source", true)).startsWith("source review: no src/main/java in ");
        Path java = Files.createDirectories(workspace.resolve("src/main/java/demo"));
        Files.writeString(java.resolve("Main.java"), "package demo; public class Main {}\n");
        assertThat(h.ok("msc_status", "source", true)).isEqualTo("source review: no findings");
        Files.writeString(java.resolve("Main.java"), "package demo; import org.bukkit.*; public class Main extends "
                + "JavaPlugin {\n@EventHandler public void onJoin(PlayerJoinEvent e) {\n Thread.sleep(500);\n }\n}\n");
        assertThat(h.ok("msc_status", "source", true)).startsWith("source review (1 finding in ").contains("Main.java");
        assertThat(h.error("msc_status", "source", true, "stats", true))
                .contains("source and stats go in separate calls: msc_status takes one of guide, plan, objectives, builds, source or stats per call");
    }
}
