package io.github.imnotstable.msc.bot;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicLong;
import java.util.List;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import org.geysermc.mcprotocollib.protocol.data.game.BossBarColor;
import org.geysermc.mcprotocollib.protocol.data.game.BossBarDivision;
import org.geysermc.mcprotocollib.protocol.data.game.chat.ChatFilterType;
import org.geysermc.mcprotocollib.protocol.data.game.chat.numbers.BlankFormat;
import org.geysermc.mcprotocollib.protocol.data.game.chat.numbers.FixedFormat;
import org.geysermc.mcprotocollib.protocol.data.game.scoreboard.CollisionRule;
import org.geysermc.mcprotocollib.protocol.data.game.scoreboard.NameTagVisibility;
import org.geysermc.mcprotocollib.protocol.data.game.scoreboard.ObjectiveAction;
import org.geysermc.mcprotocollib.protocol.data.game.scoreboard.ScoreType;
import org.geysermc.mcprotocollib.protocol.data.game.scoreboard.ScoreboardPosition;
import org.geysermc.mcprotocollib.protocol.data.game.scoreboard.TeamColor;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundBossEventPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundPlayerChatPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundSystemChatPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundTabListPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.scoreboard.ClientboundResetScorePacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.scoreboard.ClientboundSetDisplayObjectivePacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.scoreboard.ClientboundSetObjectivePacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.scoreboard.ClientboundSetPlayerTeamPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.scoreboard.ClientboundSetScorePacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.title.ClientboundClearTitlesPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.title.ClientboundSetActionBarTextPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.title.ClientboundSetSubtitleTextPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.title.ClientboundSetTitleTextPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.title.ClientboundSetTitlesAnimationPacket;
import org.junit.jupiter.api.Test;

class HudTest {
    private final Hud hud = new Hud();

    @Test
    void startsWithOnlyThePackLine() {
        assertThat(hud.report()).isEqualTo("pack: none offered");
        assertThat(hud.accept(new ClientboundSystemChatPacket(Component.text("hello"), false))).isFalse();
    }

    @Test
    void keepsEveryTextShownThisRunUntilCleared() {
        hud.accept(new ClientboundSetTitleTextPacket(Component.text("§6You win")));
        hud.accept(new ClientboundSetSubtitleTextPacket(Component.text("Round 2")));
        hud.accept(new ClientboundSetActionBarTextPacket(Component.text("Checkpoint 2/5")));
        hud.accept(new ClientboundSystemChatPacket(Component.text("Wave 3 begins"), false));
        hud.accept(new ClientboundBossEventPacket(UUID.randomUUID(), Component.text("Boss"), 1f, BossBarColor.RED,
                BossBarDivision.NONE, false, false, false));
        hud.accept(new ClientboundSetObjectivePacket("side", ObjectiveAction.ADD, Component.text("Game"),
                ScoreType.INTEGER, null));
        hud.accept(new ClientboundSetDisplayObjectivePacket(ScoreboardPosition.SIDEBAR, "side"));
        hud.accept(new ClientboundSetScorePacket("Kills", "side", 3));
        hud.accept(new ClientboundSetTitleTextPacket(Component.text("Next")));
        assertThat(hud.seen()).contains("title You win", "title Next", "subtitle Round 2", "actionbar Checkpoint 2/5",
                "chat Wave 3 begins", "bossbar Boss", "sidebar Kills 3");
        hud.clearSeen();
        assertThat(hud.seen()).isEmpty();
    }

    @Test
    void aPlayersChatLineIsNoGameText() {
        // A bot that says the objective's text must not meet it: only what the game sends counts.
        hud.accept(new ClientboundPlayerChatPacket(0, UUID.randomUUID(), 0, null, "You win", 0L, 0L, List.of(), null,
                ChatFilterType.PASS_THROUGH, null, Component.text("Ann"), null));
        assertThat(hud.seen()).isEmpty();
    }

    @Test
    void keepsTheNewestTextsWhenACountdownFillsTheCap() {
        for (int i = 0; i < Hud.MAX_SEEN + 10; i++) {
            hud.accept(new ClientboundSetActionBarTextPacket(Component.text("Time " + i)));
        }
        hud.accept(new ClientboundSetTitleTextPacket(Component.text("You win")));
        assertThat(hud.seen()).hasSize(Hud.MAX_SEEN).contains("title You win", "actionbar Time " + (Hud.MAX_SEEN + 9))
                .doesNotContain("actionbar Time 0");
    }

    @Test
    void followsBossBars() {
        UUID id = UUID.randomUUID();
        hud.accept(new ClientboundBossEventPacket(id, Component.text("Wave 3"), 1f, BossBarColor.RED,
                BossBarDivision.NONE, false, false, false));
        hud.accept(new ClientboundBossEventPacket(id, 0.45f));
        assertThat(hud.report()).startsWith("bossbar \"Wave 3\" 45% red\n");
        hud.accept(new ClientboundBossEventPacket(id, Component.text("Boss")));
        assertThat(hud.report()).startsWith("bossbar \"Boss\" 45% red\n");
        hud.accept(new ClientboundBossEventPacket(id));
        assertThat(hud.report()).doesNotContain("bossbar");
    }

    @Test
    void readsTheSidebarLikeAPlayer() {
        hud.accept(new ClientboundSetObjectivePacket("side", ObjectiveAction.ADD, Component.text("Lumen Siege"),
                ScoreType.INTEGER, null));
        hud.accept(new ClientboundSetDisplayObjectivePacket(ScoreboardPosition.SIDEBAR, "side"));
        hud.accept(new ClientboundSetScorePacket("Kills", "side", 3));
        hud.accept(new ClientboundSetScorePacket("§a", "side", 9));
        hud.accept(new ClientboundSetScorePacket("gone", "side", 1));
        hud.accept(new ClientboundResetScorePacket("gone", "side"));
        // Sidebar plugins put the words in a team prefix on a colour-code owner.
        hud.accept(new ClientboundSetPlayerTeamPacket("line9", Component.empty(), Component.text("Wave: "),
                Component.text("/10"), false, false, NameTagVisibility.ALWAYS, CollisionRule.ALWAYS, TeamColor.WHITE,
                new String[] {"§a"}));
        hud.accept(new ClientboundSetScorePacket("Gold", "side", 5).withDisplay(Component.text("Gold: 120")));
        // An empty display (Minestom's sidebar) falls back to the team prefix.
        hud.accept(new ClientboundSetScorePacket("\u00a7a", "side", 9).withDisplay(Component.empty()));
        assertThat(hud.report()).startsWith("sidebar \"Lumen Siege\": Wave: /10 9 | Gold: 120 5 | Kills 3\n");
        hud.accept(new ClientboundSetDisplayObjectivePacket(ScoreboardPosition.SIDEBAR, ""));
        assertThat(hud.report()).doesNotContain("sidebar");
    }

    @Test
    void sidebarWithBlankNumbersShowsOnlyTheLineText() {
        // As the stdlib Sidebar sends it: blank number format, the words in each line's display, msc_line_N owners.
        hud.accept(new ClientboundSetObjectivePacket("side", ObjectiveAction.ADD, Component.text("Arena"),
                ScoreType.INTEGER, BlankFormat.INSTANCE));
        hud.accept(new ClientboundSetDisplayObjectivePacket(ScoreboardPosition.SIDEBAR, "side"));
        hud.accept(new ClientboundSetScorePacket("msc_line_0", "side", 2).withDisplay(Component.text("Kills: 3")));
        // The spacer is a present but empty display with no team: a blank line, not its owner name.
        hud.accept(new ClientboundSetScorePacket("msc_line_1", "side", 1).withDisplay(Component.empty()));
        hud.accept(new ClientboundSetScorePacket("msc_line_2", "side", 0).withDisplay(Component.text("Gold: 120")));
        assertThat(hud.report()).startsWith("sidebar \"Arena\": Kills: 3 |  | Gold: 120\n").doesNotContain("msc_line");
        assertThat(hud.sidebar()).containsExactly("Arena", "Kills: 3", "", "Gold: 120");
    }

    @Test
    void keepsASubtitleSentBeforeItsTitleUntilTheTitlesAreCleared() {
        // Adventure's showTitle and vanilla /title send the subtitle first.
        hud.accept(new ClientboundSetSubtitleTextPacket(Component.text("Hold the gate")));
        hud.accept(new ClientboundSetTitleTextPacket(Component.text("Wave 2")));
        assertThat(hud.report()).startsWith("last title: Wave 2 / Hold the gate\n");
        hud.accept(new ClientboundClearTitlesPacket(true));
        hud.accept(new ClientboundSetTitleTextPacket(Component.text("Wave 3")));
        assertThat(hud.report()).startsWith("last title: Wave 3\n");
    }

    @Test
    void keepsTheLastActionBarTitleTabListAndPack() {
        AtomicLong now = new AtomicLong();
        Hud hud = new Hud(now::get);
        hud.accept(new ClientboundSetActionBarTextPacket(Component.text("Mana 40")));
        now.addAndGet(2_000_000_000L);
        hud.accept(new ClientboundSystemChatPacket(Component.text("Mana 35"), true));
        hud.accept(new ClientboundSetTitleTextPacket(Component.text("Wave 2")));
        hud.accept(new ClientboundSetSubtitleTextPacket(Component.text("Hold the gate")));
        hud.accept(new ClientboundTabListPacket(Component.text("Lumen"), Component.empty()));
        hud.pack("loaded (HTTP 200, 120 bytes, sha1 matches)");
        assertThat(hud.report()).isEqualTo("""
                last actionbar: Mana 35
                last title: Wave 2 / Hold the gate
                tab list: Lumen
                pack: loaded (HTTP 200, 120 bytes, sha1 matches)""");
    }

    @Test
    void listsWhatReadsBadlyEachWithItsFix() {
        hud.accept(new ClientboundBossEventPacket(UUID.randomUUID(), Component.empty(), 1f, BossBarColor.RED,
                BossBarDivision.NONE, false, false, false));
        hud.accept(new ClientboundSetObjectivePacket("side", ObjectiveAction.ADD, Component.text("Siege"),
                ScoreType.INTEGER, null));
        hud.accept(new ClientboundSetDisplayObjectivePacket(ScoreboardPosition.SIDEBAR, "side"));
        for (int i = 0; i < 16; i++) {
            hud.accept(new ClientboundSetScorePacket("row" + i, "side", i));
        }
        hud.accept(new ClientboundSetScorePacket("wide", "side", 1)
                .withDisplay(Component.text("§aThis line is far too long for a sidebar to hold")));
        hud.accept(new ClientboundSetActionBarTextPacket(Component.text("{\"text\":\"Mana 3\"}")));
        hud.accept(new ClientboundSetTitlesAnimationPacket(10, 400, 10));
        hud.accept(new ClientboundSetTitleTextPacket(Component.text("Wave 2")));
        hud.pack("FAILED (HTTP 404)");
        String report = hud.report();
        assertThat(report).contains("a boss bar has an empty title", "the sidebar has 17 lines", "characters wide",
                "raw JSON", "the title stays 21 s", "the resource pack failed")
                .doesNotContain("action bar was replaced", "section-sign");
        assertThat(report.lines().filter(l -> l.startsWith("HUD FINDING")).allMatch(l -> l.contains("Fix:"))).isTrue();
        hud.accept(new ClientboundClearTitlesPacket(true));
        assertThat(hud.report()).doesNotContain("the title stays");
    }

    private static ClientboundSetActionBarTextPacket bar(String text) {
        return new ClientboundSetActionBarTextPacket(Component.text(text));
    }

    @Test
    void flagsAnUnrelatedActionBarWithinASecondButNotARepeatOrASlowUpdate() {
        AtomicLong now = new AtomicLong();
        Hud timed = new Hud(now::get);
        timed.accept(bar("Mana low"));
        now.addAndGet(500_000_000L);
        timed.accept(bar("Mana low")); // a keep-alive repeat
        timed.accept(bar("Wave 2 starts"));
        assertThat(timed.report()).contains("replaced 1 time within 1 s (\"Mana low\" -> \"Wave 2 starts\")");
        now.addAndGet(2_000_000_000L);
        Hud slow = new Hud(now::get);
        slow.accept(bar("a"));
        now.addAndGet(1_500_000_000L);
        slow.accept(bar("b"));
        assertThat(slow.report()).doesNotContain("HUD FINDING");
    }

    @Test
    void aTickingCountdownOrBarIsOneLiveMessageNotAFlicker() {
        AtomicLong now = new AtomicLong();
        Hud live = new Hud(now::get);
        for (int i = 95; i > 0; i--) {
            live.accept(bar("Time: " + i / 10 + "." + i % 10 + "s ███░░ " + i + "%"));
            now.addAndGet(100_000_000L);
        }
        assertThat(live.report()).doesNotContain("action bar was replaced");
    }

    @Test
    void flagsUnrelatedActionBarsGoingBackAndForthButNotALiveValueThatDips() {
        AtomicLong now = new AtomicLong();
        Hud h = new Hud(now::get);
        h.accept(bar("Ready"));
        now.addAndGet(200_000_000L);
        h.accept(bar("Go now"));
        now.addAndGet(200_000_000L);
        h.accept(bar("Ready"));
        assertThat(h.report()).contains("replaced 2 times within 1 s (\"Go now\" -> \"Ready\")");
        Hud hp = new Hud(now::get);
        hp.accept(bar("HP 10"));
        hp.accept(bar("HP 9"));
        hp.accept(bar("HP 10")); // damage, then regen: one live message
        assertThat(hp.report()).doesNotContain("action bar was replaced");
    }

    @Test
    void aTitleWithoutTimesRunsOnTheDefaultAndAFadedTitleIsNotStuck() {
        AtomicLong now = new AtomicLong();
        Hud h = new Hud(now::get);
        h.accept(new ClientboundSetTitlesAnimationPacket(10, 400, 10));
        h.accept(new ClientboundSetTitleTextPacket(Component.text("Long")));
        assertThat(h.report()).contains("the title stays 21 s");
        now.addAndGet(30_000_000_000L); // its 21 s are over
        assertThat(h.report()).doesNotContain("the title stays");
        h.accept(new ClientboundSetTitleTextPacket(Component.text("Next"))); // no times: the default 5 s
        assertThat(h.report()).doesNotContain("the title stays");
    }

    @Test
    void firstSeenTimesTheFirstSidebarTitleAndChatFromTheJoin() {
        AtomicLong now = new AtomicLong(1_000_000_000L);
        Hud timed = new Hud(now::get);
        assertThat(timed.firstSeen(now.get())).isEmpty();
        now.addAndGet(100_000_000L);
        timed.accept(new ClientboundSetDisplayObjectivePacket(ScoreboardPosition.SIDEBAR, "side"));
        timed.accept(new ClientboundSetScorePacket("Kills", "side", 3));
        now.addAndGet(300_000_000L);
        timed.accept(new ClientboundSetTitleTextPacket(Component.text("§6Arena")));
        timed.accept(new ClientboundSystemChatPacket(Component.text("Welcome"), false));
        now.addAndGet(5_000_000_000L);
        timed.accept(new ClientboundSetTitleTextPacket(Component.text("Round 2"))); // later ones do not move it
        timed.accept(new ClientboundSystemChatPacket(Component.text("Go"), false));
        assertThat(timed.firstSeen(1_000_000_000L))
                .isEqualTo("sidebar 0.1 s, title 0.4 s (\"Arena\"), first chat 0.4 s");
        assertThat(timed.firstSeen(2_000_000_000L)).startsWith("sidebar 0.0 s"); // seen before the join: at once
    }

    @Test
    void aScreenHoldsWhatIsOnItNowForTheViewAction() {
        AtomicLong now = new AtomicLong();
        Hud h = new Hud(now::get);
        h.accept(new ClientboundBossEventPacket(UUID.randomUUID(), Component.text("Boss"), 0.5f, BossBarColor.RED,
                BossBarDivision.NONE, false, false, false));
        h.accept(new ClientboundSetObjectivePacket("side", ObjectiveAction.ADD, Component.text("Game"),
                ScoreType.INTEGER, null));
        h.accept(new ClientboundSetDisplayObjectivePacket(ScoreboardPosition.SIDEBAR, "side"));
        h.accept(new ClientboundSetScorePacket("Kills", "side", 3));
        h.accept(new ClientboundSetTitleTextPacket(Component.text("Round 2")));
        h.accept(new ClientboundSetActionBarTextPacket(Component.text("Go")));
        List<String> hotbar = List.of("bow", "", "", "", "", "", "", "", "");
        Screen on = h.screen("world", 1, 2.62, 3, 90, 10, hotbar, 0, List.of());
        assertThat(on.sidebar()).containsExactly(new Screen.Row("Game", null), new Screen.Row("Kills", "3"));
        assertThat(on.bossBars()).containsExactly(new Screen.Bar("Boss", 0.5f));
        assertThat(on.title()).isEqualTo("Round 2");
        assertThat(on.actionBar()).isEqualTo("Go");
        assertThat(on.summary()).isEqualTo("sidebar 1 line, 1 boss bar, title shown, action bar shown");
        now.addAndGet(6_000_000_000L); // past the default 5 s title and the 3 s action bar
        Screen later = h.screen("world", 1, 2.62, 3, 90, 10, hotbar, 0, List.of());
        assertThat(later.title()).isNull();
        assertThat(later.actionBar()).isNull();
        assertThat(later.summary()).isEqualTo("sidebar 1 line, 1 boss bar");
    }

    @Test
    void sidebarScoresFollowTheirNumberFormat() {
        Hud h = new Hud();
        h.accept(new ClientboundSetObjectivePacket("side", ObjectiveAction.ADD, Component.text("Game"),
                ScoreType.INTEGER, BlankFormat.INSTANCE));
        h.accept(new ClientboundSetDisplayObjectivePacket(ScoreboardPosition.SIDEBAR, "side"));
        h.accept(new ClientboundSetScorePacket("Blank", "side", 3));
        h.accept(new ClientboundSetScorePacket("Fixed", "side", 2).withNumberFormat(new FixedFormat(Component.text("ok"))));
        assertThat(h.screen("world", 0, 0, 0, 0, 0, List.of(), 0, List.of()).sidebar()).containsExactly(
                new Screen.Row("Game", null), new Screen.Row("Blank", null), new Screen.Row("Fixed", "ok"));
    }
}
