package io.github.imnotstable.msc.core;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.buildlogic.RepoFiles;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;

/**
 * The repository never names the Operator by first name; text says "the Operator" (ADR 0158). Runs in msc-core's
 * repoChecks task.
 */
class NoPersonalNameTest {
    /** Declared in msc-core/build.gradle.kts, which makes these files the repoChecks task's inputs too. */
    private static final String SET = "operatorName";
    /** In two pieces so this file does not contain the name itself. */
    private static final String NAME = "jere" + "miah";

    @Test
    void readsTheRepository() {
        assertThat(RepoFiles.list(SET)).contains("CLAUDE.md", "msc-docs/docs/decisions.md");
    }

    @Test
    void noFileNamesThePerson() throws IOException {
        List<String> hits = new ArrayList<>();
        for (String file : RepoFiles.list(SET)) {
            if (Files.readString(RepoFiles.path(SET, file)).toLowerCase(Locale.ROOT).contains(NAME)) {
                hits.add(file);
            }
        }
        assertThat(hits).as("files naming the Operator by first name: write \"the Operator\" (ADR 0158)").isEmpty();
    }
}
