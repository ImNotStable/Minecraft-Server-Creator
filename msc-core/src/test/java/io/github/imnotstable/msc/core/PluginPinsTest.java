package io.github.imnotstable.msc.core;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.buildlogic.RepoFiles;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * settings.gradle.kts cannot read the version catalog, so it pins the plugins that declare repositories by hand. Each
 * pin must equal its catalog version, or Renovate can move one and not the other. Runs in msc-core's repoChecks task.
 */
class PluginPinsTest {
    /** Declared in msc-core/build.gradle.kts, which makes these files the repoChecks task's inputs too. */
    private static final String SET = "pluginPins";
    private static final Pattern PIN = Pattern.compile("id[(]\"([^\"]+)\"[)]\\s*version\\s*\"([^\"]+)\"");
    /** Settings plugin id to the catalog version key it must equal. */
    private static final Map<String, String> PINNED = Map.of(
            "net.fabricmc.fabric-loom-repositories", "fabric-loom",
            "net.neoforged.moddev.repositories", "moddev");

    @Test
    void settingsPinsEqualTheCatalog() throws IOException {
        String settings = Files.readString(RepoFiles.path(SET, "settings.gradle.kts"));
        String catalog = Files.readString(RepoFiles.path(SET, "gradle/libs.versions.toml"));
        PINNED.forEach((id, key) -> {
            String pinned = pinned(settings, id);
            String cataloged = catalogVersion(catalog, key);
            assertThat(pinned).as("settings.gradle.kts has no pin for %s", id).isNotNull();
            assertThat(cataloged).as("gradle/libs.versions.toml has no version %s", key).isNotNull();
            assertThat(pinned)
                    .as("settings.gradle.kts pins %s at %s but gradle/libs.versions.toml %s is %s: change both",
                            id, pinned, key, cataloged)
                    .isEqualTo(cataloged);
        });
    }

    @Test
    void readsPinsAndCatalogVersions() {
        assertThat(pinned("id(\"a.b\") version \"1.2\"", "a.b")).isEqualTo("1.2");
        assertThat(pinned("id(\"a.b\") version \"1.2\"", "a.c")).isNull();
        assertThat(catalogVersion("x = \"1\"\nmoddev = \"2.0\"  # note", "moddev")).isEqualTo("2.0");
        assertThat(catalogVersion("xmoddev = \"1\"", "moddev")).isNull();
    }

    private static String pinned(String settings, String id) {
        Matcher m = PIN.matcher(settings);
        while (m.find()) {
            if (m.group(1).equals(id)) {
                return m.group(2);
            }
        }
        return null;
    }

    private static String catalogVersion(String catalog, String key) {
        Matcher m = Pattern.compile("(?m)^" + Pattern.quote(key) + "\\s*=\\s*\"([^\"]+)\"").matcher(catalog);
        return m.find() ? m.group(1) : null;
    }
}
