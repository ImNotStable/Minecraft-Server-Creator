package io.github.imnotstable.msc.core;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.buildlogic.RepoFiles;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * Guides name stdlib classes and quote tool replies; both drifted before (guide audit, #257). Every stdlib class a
 * guide line names must exist in core msc-stdlib or in every adapter, unless the line names the platforms it applies
 * to, and every ALL-CAPS quoted reply must still be a string in msc-core or msc-bot. Runs in msc-core's repoChecks.
 */
class GuideNamesTest {
    /** Declared in msc-core/build.gradle.kts, which makes these files the repoChecks task's inputs too. */
    private static final String SET = "guideNames";
    private static final String GUIDES = "msc-core/src/main/resources/io/github/imnotstable/msc/core/guides/";
    /** Adapters a guide's plain sentence covers: the ones whose classes the guides name. */
    private static final List<String> ADAPTERS = List.of("paper", "minestom", "vanilla");
    private static final Pattern NAME = Pattern.compile("\\b([A-Z][A-Za-z0-9]*)(?:\\.([A-Za-z_][A-Za-z0-9_]*))?");
    private static final Pattern PLATFORM = Pattern.compile(
            "\\b(Paper|Purpur|Folia|Minestom|Fabric|NeoForge|Forge|Vanilla|Quilt|Velocity|Bungee\\w*)\\b");
    private static final Pattern REPLY = Pattern.compile("\"([A-Z]{3,}(?: [A-Z]{3,})*)\"");

    @Test
    void guidesNameOnlyStdlibClassesEveryPlatformHas() throws IOException {
        Map<String, Map<String, String>> classes = stdlibSources();
        List<String> problems = new ArrayList<>();
        for (String file : RepoFiles.list(SET)) {
            if (file.startsWith(GUIDES)) {
                problems.addAll(nameProblems(file.substring(GUIDES.length()),
                        Files.readString(RepoFiles.path(SET, file)), classes));
            }
        }
        assertThat(problems).as("guide names a stdlib class a platform lacks: say which platforms in the line, "
                + "or fix the name").isEmpty();
    }

    @Test
    void quotedRepliesAreStillInTheSources() throws IOException {
        StringBuilder sources = new StringBuilder();
        List<String> guides = new ArrayList<>();
        for (String file : RepoFiles.list(SET)) {
            String text = Files.readString(RepoFiles.path(SET, file));
            if (file.startsWith(GUIDES)) {
                guides.add(file.substring(GUIDES.length()));
                guides.add(text);
            } else if (file.startsWith("msc-core/src/main/java/") || file.startsWith("msc-bot/src/main/java/")) {
                sources.append(text);
            }
        }
        List<String> problems = new ArrayList<>();
        for (int i = 0; i < guides.size(); i += 2) {
            problems.addAll(replyProblems(guides.get(i), guides.get(i + 1), sources.toString()));
        }
        assertThat(guides).as("no guides read").isNotEmpty();
        assertThat(problems).as("guide quotes a reply no msc-core or msc-bot source contains").isEmpty();
    }

    @Test
    void findsMissingPlatformsMembersAndReplies() {
        Map<String, Map<String, String>> classes = Map.of(
                "Core", Map.of("core", "class Core { int size; }"),
                "Gui", Map.of("paper", "class Gui { class Theme {} }", "minestom", "class Gui {}",
                        "vanilla", "class Gui {}"),
                "Bar", Map.of("paper", "class Bar {}"));
        assertThat(nameProblems("g.md", "Use Core.nope, Gui.Theme and Bar.", classes)).hasSize(3)
                .anyMatch(p -> p.contains("g.md:1") && p.contains("Gui.Theme") && p.contains("minestom, vanilla"))
                .anyMatch(p -> p.contains("Bar") && p.contains("minestom, vanilla"))
                .anyMatch(p -> p.contains("Core.nope") && p.contains("core lack"));
        assertThat(nameProblems("g.md", "On Paper use Gui.Theme and Bar.\nCore.nope", classes)).hasSize(1);
        assertThat(replyProblems("g.md", "answers \"SAME\n RESULT\" or \"GONE\"", "x SAME RESULT: y"))
                .hasSize(1).allMatch(p -> p.contains("GONE"));
    }

    static List<String> nameProblems(String guide, String text, Map<String, Map<String, String>> classes) {
        List<String> out = new ArrayList<>();
        String[] lines = text.split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            if (PLATFORM.matcher(lines[i]).find()) {
                continue;
            }
            Matcher m = NAME.matcher(lines[i]);
            while (m.find()) {
                Map<String, String> by = classes.get(m.group(1));
                if (by == null) {
                    continue;
                }
                List<String> lacking = lacking(by, m.group(2));
                if (!lacking.isEmpty()) {
                    out.add(guide + ":" + (i + 1) + " names " + m.group().replaceAll("\\.$", "") + " which "
                            + String.join(", ", lacking) + " lack: " + lines[i].strip());
                }
            }
        }
        return out;
    }

    /** Platforms where the class (or its member, when named) is missing; core having it means every platform has it. */
    private static List<String> lacking(Map<String, String> by, String member) {
        List<String> platforms = by.containsKey("core") ? List.of("core") : ADAPTERS;
        List<String> out = new ArrayList<>();
        for (String platform : platforms) {
            String source = by.get(platform);
            if (source == null || (member != null && !source.contains(member))) {
                out.add(platform);
            }
        }
        return out;
    }

    static List<String> replyProblems(String guide, String text, String sources) {
        List<String> out = new ArrayList<>();
        Matcher m = REPLY.matcher(text.replaceAll("\\s+", " "));
        while (m.find()) {
            if (!sources.contains(m.group(1))) {
                out.add(guide + " quotes \"" + m.group(1) + "\" which no source contains");
            }
        }
        return out;
    }

    /** Class name to platform ("core", "paper", ...) to the concatenated source of that class's files there. */
    private static Map<String, Map<String, String>> stdlibSources() throws IOException {
        Map<String, Map<String, String>> out = new LinkedHashMap<>();
        for (String file : RepoFiles.list(SET)) {
            Matcher m = Pattern.compile("msc-stdlib(?:-(\\w+))?/src/main/java/.*?([A-Za-z0-9]+)\\.java").matcher(file);
            if (m.matches() && (m.group(1) == null || ADAPTERS.contains(m.group(1)))) {
                out.computeIfAbsent(m.group(2), k -> new LinkedHashMap<>())
                        .merge(m.group(1) == null ? "core" : m.group(1), Files.readString(RepoFiles.path(SET, file)),
                                String::concat);
            }
        }
        return out;
    }
}
