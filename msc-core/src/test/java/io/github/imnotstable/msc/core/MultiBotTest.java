package io.github.imnotstable.msc.core;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.bot.Bot;
import io.github.imnotstable.msc.core.tools.PlayerToolsAccess;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** ADR 0142: player_test keeps several named bots; a line "Name: action" runs on that bot. */
class MultiBotTest {
    @TempDir
    Path workspace;
    private CoreHarness h;

    @BeforeEach
    void start() throws Exception {
        h = new CoreHarness(workspace).withAgent();
    }

    @AfterEach
    void stop() throws Exception {
        h.close();
    }

    private FakeBot adopt(String name) {
        FakeBot bot = new FakeBot(name);
        PlayerToolsAccess.adopt(h.core.players(), bot);
        return bot;
    }

    @Test
    void eachLineRunsOnTheBotItNamesAndChatShowsOnce() {
        FakeBot ann = adopt("Ann");
        FakeBot bob = adopt("Bob");
        String out = h.ok("player_test", "actions", List.of("Ann: say hi", "ann: jump", "Bob: wait 5", "Ann: wait 1"));
        assertThat(ann.runs).containsExactly(List.of("say hi", "jump"), List.of("wait 1"));
        assertThat(bob.runs).containsExactly(List.of("wait 5"));
        assertThat(out).contains("[Ann]\n  [chat] <Ann> hi\nAnn ran 2", "[Bob]\nBob ran 1", "[Ann]\nAnn ran 1")
                .containsOnlyOnce("[chat] <Ann> hi");
    }

    @Test
    void aJoinedBotWithoutActionsStillReportsAndLeaveDropsOnlyThisCallsBots() {
        FakeBot ann = adopt("Ann");
        FakeBot bob = adopt("Bob");
        assertThat(h.ok("player_test", "join", "Ann\nBob")).contains("[Ann]\n  [chat] <Ann> hi\nAnn ran 0\n[Bob]\nBob ran 0");
        assertThat(h.ok("player_test", "join", List.of("Bob"), "leave", true)).contains("left the server");
        assertThat(bob.closed).isTrue();
        assertThat(ann.closed).isFalse();
        assertThat(PlayerToolsAccess.joined(h.core.players())).isTrue();
    }

    @Test
    void refusesANinthBotBeforeAnythingRuns() {
        List<FakeBot> bots = new ArrayList<>();
        for (int i = 1; i <= 8; i++) {
            bots.add(adopt("Bot" + i));
        }
        assertThat(h.error("player_test", "actions", List.of("Bot1: jump", "Zed: jump")))
                .startsWith("error: 9 test players; at most 8 stay joined at once. Joined now: Bot1, Bot2")
                .contains("player_test join=[\"<name>\"] leave=true");
        assertThat(bots.getFirst().runs).isEmpty();
        assertThat(h.error("player_test", "actions", List.of("Bot1:"))).contains("no action after the name");
    }

    @Test
    void aKickNamesTheBot() {
        adopt("Ann");
        FakeBot bob = adopt("Bob");
        bob.kickOnRun = true;
        assertThat(h.error("player_test", "actions", List.of("Ann: jump", "Bob: jump")))
                .startsWith("error: the test player Bob was kicked: banned").contains("Ann ran 1");
    }

    @Test
    void anObjectiveThatNamesABotCountsOnlyForThatBot() {
        h.ok("msc_status", "objectives", "flag: Bob: item diamond\nany key: item tripwire_hook");
        FakeBot ann = adopt("Ann");
        FakeBot bob = adopt("Bob");
        ann.gets = Set.of("diamond", "tripwire_hook");
        assertThat(h.ok("player_test", "actions", "Ann: jump"))
                .contains("objectives reached: any key\nobjectives not reached: flag (Bob did not play this run)");
        bob.gets = Set.of("diamond");
        assertThat(h.ok("player_test", "actions", "Bob: jump")).contains("objectives reached: flag");
    }

    @Test
    void aBotThatMeetsAnObjectiveCountsThoughAnotherMetItBefore() {
        h.ok("msc_status", "objectives", "key: item tripwire_hook");
        FakeBot ann = adopt("Ann");
        FakeBot bob = adopt("Bob");
        ann.gets = Set.of("tripwire_hook");
        h.ok("player_test", "actions", "Ann: jump");
        bob.gets = Set.of("tripwire_hook");
        assertThat(h.ok("player_test", "actions", List.of("Ann: jump", "Bob: jump"))).contains("objectives reached: key");
        assertThat(h.ok("player_test", "actions", List.of("Ann: jump", "Bob: jump")))
                .contains("key (already met before this run");
    }

    @Test
    void aSeenObjectiveCountsWhatEachBotWasShownThisRunEveryRun() {
        h.ok("msc_status", "objectives", "win: Bob: seen title \"You win\"\nwave 3: seen sidebar \"Wave 3\"");
        FakeBot ann = adopt("Ann");
        FakeBot bob = adopt("Bob");
        ann.shows = Set.of("sidebar Wave 3 7", "title You win");
        assertThat(h.ok("player_test", "actions", "Ann: jump"))
                .contains("objectives reached: wave 3\nobjectives not reached: win (Bob did not play this run)");
        bob.shows = Set.of("title §6You win!");
        assertThat(h.ok("player_test", "actions", "Bob: jump")).contains("objectives reached: win");
        // Never met before a run: the next run that shows it again counts again.
        assertThat(h.ok("player_test", "actions", "Bob: jump")).contains("objectives reached: win")
                .doesNotContain("already met");
        // What an earlier call showed does not count in this one.
        bob.shows = Set.of();
        assertThat(h.ok("player_test", "actions", "Bob: jump")).contains("win (the bot was not shown title");
    }

    @Test
    void anActionWithAColonIsATypoNotABot() {
        assertThat(h.error("player_test", "actions", List.of("wait: 5")))
                .isEqualTo("error: \"wait: 5\": wait is an action, not a bot; did you mean \"wait 5\"?");
        assertThat(PlayerToolsAccess.joined(h.core.players())).isFalse();
    }

    /** A joined bot that reports its name, echoes one chat line and carries what it gets once it has run. */
    private static final class FakeBot implements Bot {
        final String name;
        final List<List<String>> runs = new ArrayList<>();
        Set<String> gets = Set.of();
        Set<String> carried = Set.of();
        Set<String> shows = Set.of();
        Set<String> seen = Set.of();
        boolean kickOnRun;
        boolean kicked;
        boolean closed;

        FakeBot(String name) {
            this.name = name;
        }

        @Override
        public String name() {
            return name;
        }

        @Override
        public boolean connected() {
            return !kicked && !closed;
        }

        @Override
        public String disconnectReason() {
            return kicked ? "banned" : null;
        }

        @Override
        public String run(List<String> lines, String world) {
            runs.add(List.copyOf(lines));
            carried = gets;
            seen = new java.util.HashSet<>(seen);
            seen.addAll(shows); // kept until clearSeen, as a real bot keeps what it saw
            kicked = kickOnRun;
            return "  [chat] <Ann> hi\n" + name + " ran " + lines.size() + "\n";
        }

        @Override
        public Set<String> carried() {
            return carried;
        }

        @Override
        public Set<String> seen() {
            return seen;
        }

        @Override
        public void clearSeen() {
            seen = Set.of();
        }

        @Override
        public void close() {
            closed = true;
        }
    }
}
