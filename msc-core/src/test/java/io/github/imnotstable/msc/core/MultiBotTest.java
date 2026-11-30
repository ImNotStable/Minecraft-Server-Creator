package io.github.imnotstable.msc.core;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.bot.Bot;
import io.github.imnotstable.msc.core.tool.Budget;
import io.github.imnotstable.msc.core.tools.PlayerToolsAccess;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.LongSupplier;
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
    void anUnnamedWaitStaysWithThePreviousBot() {
        List<FakeBot> joined = new ArrayList<>();
        PlayerToolsAccess.rejoin(h.core.players(), name -> {
            FakeBot bot = new FakeBot(name);
            joined.add(bot);
            return bot;
        });

        h.ok("player_test", "actions", List.of("Ann: wait 1", "Bob: wait 1", "wait 2"));

        assertThat(joined).extracting(bot -> bot.name).containsExactly("Ann", "Bob");
        assertThat(joined.getLast().runs).containsExactly(List.of("wait 1", "wait 2"));
    }

    @Test
    void leadingUnnamedWaitsUseTheFirstNamedBot() {
        FakeBot ann = adopt("Ann");
        PlayerToolsAccess.rejoin(h.core.players(), FakeBot::new);

        assertThat(h.ok("player_test", "actions", List.of("WAIT,1", "wait 2", "Ann: jump")))
                .doesNotContain("joined as MscTester");
        assertThat(ann.runs).containsExactly(List.of("WAIT,1", "wait 2", "jump"));
    }

    @Test
    void anUnnamedAttackStillJoinsTheFallbackBotAndExplainsWhy() {
        PlayerToolsAccess.rejoin(h.core.players(), FakeBot::new);

        assertThat(h.ok("player_test", "actions", List.of("Ann: wait 1", "attack")))
                .contains("joined as MscTester; MscTester joined for 1 unnamed line (line 2: attack); name it to keep it out");
    }

    @Test
    void aJoinedBotWithoutActionsStillReportsAndLeaveDropsOnlyThisCallsBots() {
        FakeBot ann = adopt("Ann");
        FakeBot bob = adopt("Bob");
        assertThat(h.ok("player_test", "join", "Ann\nBob"))
                .containsSubsequence("[Ann]\n  [chat] <Ann> hi\nAnn ran 0\nAnn at ", "\n[Bob]\nBob ran 0");
        assertThat(h.ok("player_test", "join", List.of("Bob"), "leave", true)).contains("left the server");
        assertThat(bob.closed).isTrue();
        assertThat(ann.closed).isFalse();
        assertThat(PlayerToolsAccess.joined(h.core.players())).isTrue();
    }

    @Test
    void alternatingTurnsReportEachStateChangeAndOneTotalPerBot() {
        h.ok("msc_status", "objectives", "win: seen title \"You win\"");
        adopt("Ann").shows = Set.of("title You win");
        adopt("Bob");
        String out = h.ok("player_test", "actions", List.of("Ann: wait 1", "Bob: wait 1",
                "Ann: wait 1", "Bob: wait 1", "Ann: jump", "Bob: wait 1", "Ann: wait 1", "Bob: wait 1",
                "Ann: wait 1", "Bob: wait 1"));

        assertThat(out.lines().filter(line -> line.startsWith("["))).containsExactly(
                "[Ann]", "[Bob]", "[Ann]", "[Bob]", "[Ann]", "[Bob]", "[Ann]", "[Bob]", "[Ann]", "[Bob]");
        assertThat(out.lines().filter(line -> line.contains(" at "))).containsExactly(
                "Ann at 0,60,0 yaw 10 pitch 1 on ground, health 20.0, food 20",
                "Bob at 0,60,0 yaw 10 pitch 1 on ground, health 20.0, food 20",
                "Ann at 1,60,0 yaw 30 pitch 3 on ground, health 20.0, food 20");
        assertThat(out.lines().filter(line -> line.startsWith("time:"))).containsExactly(
                "time: Ann, 1.5 s wall-clock, 30 server ticks (from the server) in Ann's turns",
                "time: Bob, 1.5 s wall-clock, 30 server ticks (from the server) in Bob's turns");
        assertThat(out).endsWith("\nobjectives reached: win");
    }

    @Test
    void aCutReportKeepsEveryBotsFinalStatusTimingAndObjectives() {
        h.ok("msc_status", "objectives", "win: seen title \"You win\"");
        FakeBot ann = adopt("Ann");
        FakeBot bob = adopt("Bob");
        ann.shows = Set.of("title You win");
        ann.detail = bob.detail = "event ".repeat(140).stripTrailing();
        String out = h.ok("player_test", "actions", List.of("Ann: wait 1", "Bob: wait 1",
                "Ann: wait 1", "Bob: wait 1", "Ann: wait 1", "Bob: wait 1", "Ann: wait 1", "Bob: wait 1",
                "Ann: jump", "Bob: jump"));

        assertThat(out).startsWith("[Ann]\n").hasSizeLessThanOrEqualTo(Budget.DEFAULT_CHARS)
                .containsSubsequence("[truncated:", "\nAnn at 1,60,0 yaw 50 pitch 5",
                        "\nBob at 1,60,0 yaw 50 pitch 5", "\ntime: Ann, 1.5 s", "\ntime: Bob, 1.5 s")
                .endsWith("\nobjectives reached: win");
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
                .contains("objectives reached: none\n"
                        + "objectives already reached since the last code change (not again this run): key");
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
        assertThat(h.ok("player_test", "actions", "Bob: jump")).contains("objectives reached: none\n"
                + "objectives already reached since the last code change (not again this run): win, wave 3");
    }

    @Test
    void anActionWithAColonIsATypoNotABot() {
        assertThat(h.error("player_test", "actions", List.of("wait: 5")))
                .isEqualTo("error: \"wait: 5\": wait is an action, not a bot; did you mean \"wait 5\"?");
        assertThat(PlayerToolsAccess.joined(h.core.players())).isFalse();
    }

    /** A joined bot that reports its name, echoes one chat line and carries what it gets once it has run. */
    @Test
    void freshResetsEveryBotOfTheCallThenRejoinsItBeforeItsActions() {
        h.ok("msc_status", "objectives", "spawn: 0,-60,0 world_nether\nwin: item diamond");
        FakeBot ann = adopt("Ann");
        adopt("Bob");
        List<FakeBot> rejoined = new ArrayList<>();
        PlayerToolsAccess.rejoin(h.core.players(), name -> {
            FakeBot bot = new FakeBot(name);
            rejoined.add(bot);
            return bot;
        });
        String out = h.ok("player_test", "actions", "Ann: jump", "join", List.of("Bob"), "fresh", true);
        assertThat(out).startsWith("fresh: reset and rejoined Ann, Bob (scores, items, effects, xp, health, food, "
                + "at spawn 0,-60,0 world_nether)\n");
        assertThat(h.agent.commands).containsSubsequence("scoreboard players reset Ann", "clear Ann", "effect clear Ann",
                "xp set Ann 0 levels", "xp set Ann 0 points", "effect give Ann minecraft:instant_health 1 20 true",
                "effect give Ann minecraft:saturation 1 20 true", "execute in minecraft:the_nether run tp Ann 0 -60 0",
                "scoreboard players reset Bob");
        // The old bots left and new ones joined, so the game's join handler gave its kit to the clean player.
        assertThat(ann.closed).isTrue();
        assertThat(ann.runs).isEmpty();
        assertThat(rejoined).extracting(b -> b.name).containsExactly("Ann", "Bob");
        assertThat(rejoined.getFirst().runs).containsExactly(List.of("jump"));
    }

    @Test
    void freshWithoutASpawnLineUsesTheWorldSpawnTheBotWasSent() {
        FakeBot ann = adopt("Ann");
        PlayerToolsAccess.rejoin(h.core.players(), FakeBot::new);
        ann.worldSpawn = "3,-60,-4 minecraft:overworld";
        assertThat(h.ok("player_test", "actions", "Ann: jump", "fresh", true)).contains("at world spawn 3,-60,-4");
        assertThat(h.agent.commands).contains("execute in minecraft:overworld run tp Ann 3 -60 -4");
    }

    @Test
    void freshOnMinestomRejoinsEachBotThenOnlyTeleportsItToSpawn() throws Exception {
        io.github.imnotstable.msc.core.server.Platform.remember(h.core.config(),
                io.github.imnotstable.msc.core.server.Platform.MINESTOM);
        h.ok("msc_status", "objectives", "spawn: 0,41,0\nwin: item diamond");
        FakeBot ann = adopt("Ann");
        adopt("Bob");
        List<FakeBot> rejoined = new ArrayList<>();
        PlayerToolsAccess.rejoin(h.core.players(), name -> {
            FakeBot bot = new FakeBot(name);
            rejoined.add(bot);
            return bot;
        });
        int before = h.agent.commands.size();
        String out = h.ok("player_test", "actions", "Ann: jump", "join", List.of("Bob"), "fresh", true);
        assertThat(out).startsWith("fresh: rejoined Ann, Bob (a new Minestom player: items, effects, health; "
                + "at spawn 0,41,0)\n");
        // No vanilla reset: the new player is the reset, and the agent's dev tp is the only command.
        assertThat(h.agent.commands.subList(before, h.agent.commands.size()))
                .filteredOn(c -> !c.startsWith("op ")).containsExactly("tp Ann 0 41 0", "tp Bob 0 41 0");
        assertThat(ann.closed).isTrue();
        assertThat(ann.runs).isEmpty();
        assertThat(rejoined).extracting(b -> b.name).containsExactly("Ann", "Bob");
        assertThat(rejoined.getFirst().runs).containsExactly(List.of("jump"));
    }

    @Test
    void freshOnMinestomSaysWhenTheGamesOwnTpRefusesTheMove() throws Exception {
        io.github.imnotstable.msc.core.server.Platform.remember(h.core.config(),
                io.github.imnotstable.msc.core.server.Platform.MINESTOM);
        h.ok("msc_status", "objectives", "spawn: 0,41,0\nwin: item diamond");
        adopt("Ann");
        PlayerToolsAccess.rejoin(h.core.players(), FakeBot::new);
        // The game registered its own tp with another syntax: an error that is not "unknown command".
        h.agent.reply = c -> c.startsWith("tp ") ? new io.github.imnotstable.msc.protocol.op.Ops.CommandResult(false,
                List.of("Usage: /tp <arena>", "arenas: red, blue")) : null;
        assertThat(h.ok("player_test", "actions", "Ann: jump", "fresh", true)).startsWith("fresh: rejoined Ann (a new "
                + "Minestom player: items, effects, health; not moved: tp failed: Usage: /tp <arena>)\n");
    }

    @Test
    void freshOnMinestomWithoutASpawnLineRunsNoCommand() throws Exception {
        io.github.imnotstable.msc.core.server.Platform.remember(h.core.config(),
                io.github.imnotstable.msc.core.server.Platform.MINESTOM);
        FakeBot ann = adopt("Ann");
        ann.worldSpawn = "3,-60,-4 minecraft:overworld";
        PlayerToolsAccess.rejoin(h.core.players(), FakeBot::new);
        int before = h.agent.commands.size();
        assertThat(h.ok("player_test", "actions", "Ann: jump", "fresh", true))
                .contains("fresh: rejoined Ann (a new Minestom player: items, effects, health; not moved: no spawn known)");
        assertThat(h.agent.commands.subList(before, h.agent.commands.size())).noneMatch(c -> c.startsWith("tp "));
        assertThat(ann.closed).isTrue();
    }

    private static final class FakeBot implements Bot {
        final String name;
        final List<List<String>> runs = new ArrayList<>();
        Set<String> gets = Set.of();
        Set<String> carried = Set.of();
        Set<String> shows = Set.of();
        Set<String> seen = Set.of();
        String worldSpawn;
        String detail = "";
        int position;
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
        public <E extends Exception> TurnReport runTurn(List<String> lines, String world, StepListener<E> result,
                                                        LongSupplier serverAge, int firstStep) {
            String text = run(lines, world).stripTrailing();
            if (lines.contains("jump")) {
                position++;
            }
            Status status = new Status(name + " at " + position + ",60,0",
                    " yaw " + runs.size() * 10 + " pitch " + runs.size(), " on ground, health 20.0, food 20");
            Timing timing = new Timing(300_000_000L, 6, true, null, null, List.of());
            return new TurnReport(detail.isEmpty() ? text : text + "\n" + detail, status, timing);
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
        public String worldSpawn() {
            return worldSpawn;
        }

        @Override
        public void close() {
            closed = true;
        }
    }
}
