package io.github.imnotstable.msc.core.tools;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.templates.Templates;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** ADR 0130: a Minestom project's agent in libs/ follows the core's, so a protocol change does not lock it out. */
class DevCycleMinestomAgentTest {
    @TempDir
    Path project;

    @Test
    void anOlderAgentInLibsIsReplacedAndACurrentOneIsLeft() throws Exception {
        Path jar = Files.createDirectories(project.resolve("libs")).resolve("msc-agent-minestom.jar");
        Files.writeString(jar, "an agent from an older core");
        assertThat(DevCycle.refreshMinestomAgent(project)).isTrue();
        assertThat(Files.readAllBytes(jar)).as("libs/ must hold the agent the templates ship")
                .isEqualTo(Templates.file(Templates.MINESTOM_SERVER, "libs/msc-agent-minestom.jar"));
        assertThat(DevCycle.refreshMinestomAgent(project)).isFalse();
    }

    @Test
    void aProjectWithoutTheAgentIsLeftAlone() throws Exception {
        assertThat(DevCycle.refreshMinestomAgent(project)).isFalse();
        assertThat(project.resolve("libs")).doesNotExist();
    }
}
