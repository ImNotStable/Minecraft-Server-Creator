package io.github.imnotstable.msc.core;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.core.tool.Budget;
import io.github.imnotstable.msc.core.tool.Tool;
import java.nio.file.Path;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** msc_status guide= serves each guide, and every tool a guide or the MCP instructions name exists (ADR 0068). */
class GuidesTest {
    /** Words shaped like tool names: a known prefix, an underscore, more letters. */
    private static final Pattern TOOLISH = Pattern.compile(
            "\\b(?:build|world|structure|texture|model|player|server|msc|dev|api|project)_[a-z_]+\\b");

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
    void everyGuideLoadsAndNamesOnlyRealTools() {
        Set<String> tools = h.core.registry().tools().stream().map(Tool::name).collect(Collectors.toSet());
        for (String topic : new String[] {"build", "textures", "pack", "ux", "atmosphere", "game"}) {
            // ADR 0081: every page fits a result's cap, ends by naming the next, and together they hold the whole guide.
            StringBuilder all = new StringBuilder(h.ok("msc_status", "guide", topic));
            for (int page = 2; all.toString().contains(" page=" + page + " (has "); page++) {
                all.setLength(all.lastIndexOf("\n\n[page "));
                String next = h.ok("msc_status", "guide", topic, "page", page);
                assertThat(next).hasSizeLessThanOrEqualTo(io.github.imnotstable.msc.core.tool.Budget.DEFAULT_CHARS)
                        .doesNotContain("[truncated");
                all.append("\n\n").append(next);
            }
            String guide = all.toString();
            assertThat(guide).doesNotContain("[truncated");
            assertThat(guide).startsWith(topic.equals("ux") ? "UX GUIDE" : topic.toUpperCase(java.util.Locale.ROOT)
                    .replaceAll("S$", "") + " GUIDE");
            Matcher m = TOOLISH.matcher(guide);
            while (m.find()) {
                assertThat(tools).as("%s guide names %s", topic, m.group()).contains(m.group());
            }
        }
        assertThat(h.error("msc_status", "guide", "music")).contains("guide is one of build, textures, pack, ux, atmosphere, game, not \"music\"");
    }

    @Test
    void everyGuidePageWithItsFooterFitsTheResultBudget() {
        for (String topic : new String[] {"build", "textures", "pack", "ux", "atmosphere", "game"}) {
            String p1 = h.ok("msc_status", "guide", topic);
            assertThat(p1).as("%s page 1", topic).hasSizeLessThanOrEqualTo(Budget.DEFAULT_CHARS);
            int pages = p1.contains("[page 1 of ") ? Integer.parseInt(p1.replaceAll("(?s).*\\[page 1 of (\\d+);.*", "$1")) : 1;
            for (int page = 2; page <= pages; page++) {
                assertThat(h.ok("msc_status", "guide", topic, "page", page)).as("%s page %d", topic, page)
                        .hasSizeLessThanOrEqualTo(Budget.DEFAULT_CHARS);
            }
        }
    }

    @Test
    void buildGuideAllowsExplicitFalseStats() {
        assertThat(h.ok("msc_status", "guide", "build", "stats", false))
                .isEqualTo(h.ok("msc_status", "guide", "build"));
    }

    @Test
    void pageFooterListsExactlyTheNextPagesSectionsAndTheLastHasNone() {
        String p1 = h.ok("msc_status", "guide", "build");
        java.util.regex.Matcher m = Pattern.compile("page=2 \\(has ([^)]*)\\), or section=<name> for one\\]$").matcher(p1);
        assertThat(m.find()).as(p1.substring(p1.length() - 200)).isTrue();
        String p2 = h.ok("msc_status", "guide", "build", "page", 2);
        java.util.List<String> names = java.util.List.of(m.group(1).split(", "));
        assertThat(p2).startsWith(names.get(0));
        for (String n : names) {
            assertThat(h.ok("msc_status", "guide", "build", "section", n)).startsWith(n).isSubstringOf(p2);
        }
        int last = Integer.parseInt(p1.replaceAll("(?s).*\\[page 1 of (\\d+);.*", "$1"));
        assertThat(h.ok("msc_status", "guide", "build", "page", last)).doesNotContain("[page ");
    }

    @Test
    void sectionReturnsOneSectionAndAnUnknownOneListsNames() {
        String one = h.ok("msc_status", "guide", "build", "section", "detail pass");
        assertThat(one).startsWith("DETAIL PASS").doesNotContain("PALETTE");
        assertThat(h.error("msc_status", "guide", "build", "section", "NOPE"))
                .contains("no section \"NOPE\"").contains("PALETTE, DETAIL PASS");
        assertThat(h.error("msc_status", "guide", "build", "section", " ")).contains("no section");
        assertThat(h.ok("msc_status", "guide", "build", "section", "weather"))
                .startsWith("weather is not a section; it is in DETAIL STEPS:").contains("- weather X,Y,Z");
    }

    @Test
    void gameGuideCoversGameCraftAndTheResetBeforeAPlaythrough() {
        for (String s : new String[] {"CORE LOOP", "WIN AND LOSE", "FIRST MINUTE", "PACING", "FEEDBACK", "FAIRNESS"}) {
            assertThat(h.ok("msc_status", "guide", "game", "section", s)).startsWith(s);
        }
        assertThat(h.ok("msc_status", "guide", "game", "section", "PLAY IT"))
                .contains("sword's full recharge; on Minestom only if your game adds a cooldown")
                .contains("The dev world is superflat, and in survival it spawns slimes and night mobs (not on Minestom, which spawns none)");
        assertThat(h.ok("msc_status", "guide", "game", "section", "RESET BEFORE EACH PLAYTHROUGH"))
                .contains("scoreboard players reset MscTester");
    }

    @Test
    void everyFindingGuideSectionExists() {
        for (String[] e : io.github.imnotstable.msc.core.world.BuildReview.guideSections()) {
            String[] ref = e[1].split("/");
            assertThat(h.ok("msc_status", "guide", ref[0], "section", ref[1])).startsWith(ref[1]);
        }
        assertThat(io.github.imnotstable.msc.core.world.BuildReview.guideFor("half doors: 1"))
                .isEqualTo("build/DETAIL PASS");
    }
}
