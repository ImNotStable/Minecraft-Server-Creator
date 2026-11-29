package io.github.imnotstable.msc.core;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.buildlogic.RepoFiles;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * CLAUDE.md sends readers to the Decisions table (decisions.md, ADR 0138) for the decisions, so every ADR in
 * msc-docs/docs/adr has a row or a mention there; ADR 0017 had none (#411). Every ADR states its status before its first section, and an ADR
 * that another one supersedes says so there, so an agent reading only the old ADR doesn't follow a dropped decision
 * (ADR 0128). Every table row is unique and has three cells, so a bad merge of the file shows. No two ADR files share a
 * number: two branches that each took the next free one merge cleanly into a clash only main shows (ADR 0151). Runs in
 * msc-core's repoChecks task.
 */
class DecisionsIndexTest {
    /** Declared in msc-core/build.gradle.kts, which makes these files the repoChecks task's inputs too. */
    private static final String SET = "decisions";
    private static final String DECISIONS = "msc-docs/docs/decisions.md";
    private static final Pattern ADR_FILE = Pattern.compile("msc-docs/docs/adr/(\\d{4})-[^/]+\\.md");
    private static final Pattern SUPERSEDES = Pattern.compile("\\bsupersedes\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern ADR_NUMBER = Pattern.compile("\\bADR (\\d{4})\\b");
    /** Clashes (file sets) older than this check, kept because many docs cite them by number (ADR 0151). */
    private static final Set<Set<String>> OLD_CLASHES = Set.of(Set.of(
            "msc-docs/docs/adr/0056-ci-speed-from-measurement.md",
            "msc-docs/docs/adr/0056-linux-ci-gates-merges-while-windows-runner-is-unproven.md"));

    @Test
    void readsTheDecisionsFileAndEveryAdr() {
        assertThat(RepoFiles.list(SET)).contains(DECISIONS, "msc-docs/docs/adr/0017-workspace-and-pack-lifetime.md",
                "msc-docs/docs/adr/0035-guard-tests-are-tripwires.md");
    }

    @Test
    void everyAdrHasARowOrMentionInTheDecisionsFile() throws IOException {
        String plan = Files.readString(RepoFiles.path(SET, DECISIONS));
        List<String> missing = RepoFiles.list(SET).stream().filter(f -> !mentioned(plan, f)).toList();
        assertThat(missing).as("ADRs with no row or mention in " + DECISIONS + ": add a row to its Decisions table that links "
                + "adr/<file> (CLAUDE.md: the decisions are in that table and in msc-docs/docs/adr)").isEmpty();
    }

    @Test
    void everyDecisionsRowIsUniqueWithThreeCells() throws IOException {
        assertThat(badRows(Files.readString(RepoFiles.path(SET, DECISIONS)))).as("rows of " + DECISIONS
                + " that repeat or lack three cells (| Area | Decision | Record |)").isEmpty();
    }

    /** Must flag: a row that repeats, and rows with two or four cells. */
    @Test
    void flagsBadRows() {
        String head = "| Area | Decision | Record |\n| --- | --- | --- |\n";
        assertThat(badRows(head + "| a | b | c |\n| a | b | c |\n| d | e |\n| f | g | h | i |\n"))
                .containsExactly("| a | b | c |", "| d | e |", "| f | g | h | i |");
        assertThat(badRows(head + "| a | b | c |\n| d | `x\\|y` | f |\n")).isEmpty();
    }

    /** Table rows (lines starting with a pipe) that occur twice or whose cell count is not three; {@code \|} is text. */
    private static List<String> badRows(String table) {
        List<String> bad = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String line : table.split("\n")) {
            if (line.startsWith("|") && (!seen.add(line) || line.split("(?<!\\\\)\\|", -1).length != 5)) {
                bad.add(line);
            }
        }
        return bad;
    }

    @Test
    void noTwoAdrsShareANumber() {
        assertThat(clashes(RepoFiles.list(SET))).as("ADR numbers used by two files: renumber the newer one (file, "
                + "decisions.md row and every 'ADR NNNN' mention); take numbers with "
                + ".claude/skills/adr/next-adr-number.sh")
                .isEmpty();
    }

    /** Must flag: two files with one number, naming both, and a third 0056; must not flag the old 0056 pair. */
    @Test
    void flagsASharedNumber() {
        String a = "msc-docs/docs/adr/0143-run-diff.md";
        String b = "msc-docs/docs/adr/0143-game-brief.md";
        assertThat(clashes(List.of(a, "msc-docs/docs/adr/0144-x.md", b, "msc-docs/docs/adr/README.md")))
                .containsExactly("0143: " + a + ", " + b);
        String old = "msc-docs/docs/adr/0056-ci-speed-from-measurement.md";
        String older = "msc-docs/docs/adr/0056-linux-ci-gates-merges-while-windows-runner-is-unproven.md";
        assertThat(clashes(List.of("msc-docs/docs/adr/0144-x.md", older, old))).isEmpty();
        assertThat(clashes(List.of(old, older, "msc-docs/docs/adr/0056-new.md"))).hasSize(1);
    }

    /** "NNNN: file, file" for each number more than one ADR file uses, outside {@link #OLD_CLASHES}. */
    private static List<String> clashes(List<String> files) {
        Map<String, List<String>> byNumber = new TreeMap<>();
        for (String file : files) {
            Matcher adr = ADR_FILE.matcher(file);
            if (adr.matches()) {
                byNumber.computeIfAbsent(adr.group(1), n -> new ArrayList<>()).add(file);
            }
        }
        List<String> clashes = new ArrayList<>();
        byNumber.forEach((n, named) -> {
            if (named.size() > 1 && !OLD_CLASHES.contains(Set.copyOf(named))) {
                clashes.add(n + ": " + String.join(", ", named));
            }
        });
        return clashes;
    }

    @Test
    void everyAdrStatesItsStatusBeforeItsFirstSection() throws IOException {
        List<String> missing = new ArrayList<>();
        for (Map.Entry<String, String> adr : heads().entrySet()) {
            if (!adr.getValue().contains("Status:")) {
                missing.add(adr.getKey());
            }
        }
        assertThat(missing).as("ADRs with no 'Status:' line before their first '## ' section").isEmpty();
    }

    @Test
    void aSupersededAdrSaysSo() throws IOException {
        assertThat(unmarked(heads())).as("ADRs another ADR supersedes whose own status doesn't say 'Superseded by "
                + "[ADR NNNN](...)' or 'Partly superseded by ...' (old ADR <- new ADR)").isEmpty();
    }

    /** Must flag: the new ADR supersedes 0072, whose status doesn't say so. */
    @Test
    void flagsAnUnmarkedSupersededAdr() {
        Map<String, String> heads = new TreeMap<>(Map.of(
                "0072", "# ADR 0072: Presets\n\nStatus: accepted, 2026-11-22.",
                "0106", "# ADR 0106: From scratch\n\nStatus: accepted. Supersedes [ADR 0072](0072-x.md) and the\nstyles "
                        + "of [ADR 0075](0075-y.md). Extends [ADR 0101](0101-z.md)."));
        assertThat(unmarked(heads)).containsExactly("0072 <- 0106", "0075 <- 0106");
    }

    /** Must not flag: an old ADR marked superseded or partly superseded, or an ADR that only extends another. */
    @Test
    void acceptsMarkedAdrs() {
        Map<String, String> heads = Map.of(
                "0072", "Status: accepted. Superseded by [ADR 0106](0106-from-scratch.md).",
                "0077", "Status: accepted. Partly superseded by [ADR 0103](0103-x.md): the `roof` step is gone.",
                "0101", "Status: accepted.",
                "0103", "Status: accepted. Extends [ADR 0101](0101-z.md); supersedes the `roof` step (ADR 0077).",
                "0106", "Status: accepted. Supersedes [ADR 0072](0072-x.md).");
        assertThat(unmarked(heads)).isEmpty();
    }

    /** Each ADR's text before its first {@code ## } section (title and status), by number. */
    private static Map<String, String> heads() throws IOException {
        Map<String, String> heads = new TreeMap<>();
        for (String file : RepoFiles.list(SET)) {
            Matcher adr = ADR_FILE.matcher(file);
            if (adr.matches()) {
                heads.put(adr.group(1), Files.readString(RepoFiles.path(SET, file)).split("\n## ", 2)[0]);
            }
        }
        return heads;
    }

    /** "old <- new" for each ADR named in a clause of a new ADR's head that says it supersedes, unmarked in its own. */
    private static List<String> unmarked(Map<String, String> heads) {
        List<String> unmarked = new ArrayList<>();
        heads.forEach((n, head) -> {
            for (String sentence : head.replaceAll("\\s+", " ").split("(?<=[.;]) ")) {
                if (!SUPERSEDES.matcher(sentence).find()) {
                    continue;
                }
                Matcher old = ADR_NUMBER.matcher(sentence);
                while (old.find()) {
                    String o = old.group(1);
                    if (!o.equals(n) && !heads.getOrDefault(o, "").toLowerCase(Locale.ROOT)
                            .contains("superseded")) {
                        unmarked.add(o + " <- " + n);
                    }
                }
            }
        });
        return unmarked;
    }

    /** Must flag: plans that do not mention ADR 0017. */
    @ParameterizedTest
    @ValueSource(strings = {"| Detach | ... | [ADR 0016](adr/0016-test-player.md) |", "ADR 00171", "see 0017",
            "[ADR 0018](adr/0018-playtest-tools.md)", "ADR 0117"})
    void flagsAPlanWithoutTheAdr(String plan) {
        assertThat(mentioned(plan, "msc-docs/docs/adr/0017-workspace-and-pack-lifetime.md")).isFalse();
    }

    /** Must not flag: a link, the number in text, or a file that is not an ADR. */
    @ParameterizedTest
    @ValueSource(strings = {"| Workspace | ... | [ADR 0017](adr/0017-workspace-and-pack-lifetime.md) |",
            "as ADR 0017 decided", "(ADR 0017)"})
    void acceptsAMention(String plan) {
        assertThat(mentioned(plan, "msc-docs/docs/adr/0017-workspace-and-pack-lifetime.md")).isTrue();
        assertThat(mentioned("", "msc-docs/docs/adr/README.md")).isTrue();
        assertThat(mentioned("", DECISIONS)).isTrue();
    }

    /** Whether {@code plan} links or names the ADR in {@code file}; true for a file that is not an ADR. */
    private static boolean mentioned(String plan, String file) {
        Matcher adr = ADR_FILE.matcher(file);
        if (!adr.matches()) {
            return true;
        }
        String n = adr.group(1);
        return plan.contains("adr/" + n + "-") || Pattern.compile("\\bADR " + n + "\\b").matcher(plan).find();
    }
}
