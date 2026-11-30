package io.github.imnotstable.msc.core.world;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.imnotstable.msc.protocol.world.BlockPos;
import io.github.imnotstable.msc.protocol.world.Region;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GameObjectivesTest {
    private static final String DECLARED = """
            spawn: 0,1,0
            reach the vault: region 10,1,10 12,3,12
            find the key: item minecraft:tripwire_hook
            open the gate: block 5,1,5 lever[powered=true]
            win: score wins @bot >=1""";

    @TempDir
    Path dir;

    private GameObjectives objectives() {
        return new GameObjectives(() -> dir.resolve(GameObjectives.FILE),
                Clock.fixed(Instant.parse("2026-11-29T10:00:00Z"), ZoneOffset.UTC));
    }

    /** A game as the test player saw it after one run. */
    private record Game(Set<String> visited, Set<String> carried, String block, String score, Walker walker,
                        List<String> commands) implements GameObjectives.Probe {
        Game(Set<String> visited, Set<String> carried, String block, String score, String walk) {
            this(visited, carried, block, score, (s, g) -> walk, new ArrayList<>());
        }

        @Override
        public String player() {
            return "MscTester";
        }

        @Override
        public String world() {
            return "world";
        }

        @Override
        public String block(String world, BlockPos pos) {
            return block;
        }

        @Override
        public String command(String line) {
            commands.add(line);
            return score;
        }

        @Override
        public String walk(BlockPos spawn, Region goal) throws Exception {
            return walker.walk(spawn, goal);
        }
    }

    /** One bot's run. */
    private static String record(GameObjectives o, GameObjectives.Probe probe, Set<String> metBefore) {
        return o.record(List.of(probe), metBefore);
    }

    private static Set<String> metBefore(GameObjectives o, GameObjectives.Probe probe) {
        return o.metBefore(List.of(probe));
    }

    @FunctionalInterface
    private interface Walker {
        String walk(BlockPos spawn, Region goal) throws Exception;
    }

    @Test
    void aBotsNameFitsOnlyChecksThatDependOnTheBot() {
        assertThat(GameObjectives.parse("Ann: region 1,1,1 2,2,2", "world")).isInstanceOf(GameObjectives.ByBot.class);
        assertThat(GameObjectives.parse("Ann: score wins @bot >=1", "world").base())
                .isInstanceOf(GameObjectives.Score.class);
        assertThatThrownBy(() -> objectives().declare("lit: Ann: block 1,1,1 lever"))
                .hasMessageContaining("a bot's name fits region, item, seen and score @bot checks");
        assertThatThrownBy(() -> objectives().declare("x: Ann: score wins Bob >=1")).hasMessageContaining("bot's name");
        assertThatThrownBy(() -> objectives().declare("x: Ann: Bob: item stone")).hasMessageContaining("bot's name");
    }

    @Test
    void aServerWithoutScoreboardCommandPointsToSeenAndAVanillaAnswerStillCompares() throws Exception {
        GameObjectives.Score score = new GameObjectives.Score("wins", "@bot", ">=", 3);
        Game none = new Game(Set.of(), Set.of(), null, "Unknown command", null);
        assertThat(score.miss(none)).contains("none of").contains("seen check").doesNotContain("no wins score");
        Game badSyntax = new Game(Set.of(), Set.of(), null,
                "Unknown or incomplete command, see below for error", null);
        assertThat(score.miss(badSyntax)).isEqualTo("no wins score for MscTester").doesNotContain("none of");
        Game vanilla = new Game(Set.of(), Set.of(), null, "MscTester has 3 [wins]", null);
        assertThat(score.miss(vanilla)).isNull();
        Game low = new Game(Set.of(), Set.of(), null, "MscTester has 1 [wins]", null);
        assertThat(score.miss(low)).isEqualTo("wins is 1");
    }

    @Test
    void listsObjectivesUntilABotReachesThemAndACodeChangeReopensThem() {
        GameObjectives o = objectives();
        assertThat(o.line()).isEmpty();
        assertThat(o.declare(DECLARED)).contains("reach the vault, find the key, open the gate, win")
                .doesNotContain("spawn: x,y,z");
        assertThat(o.line()).startsWith("game objectives not played through (4;").contains("- win: never reached");

        Game nothing = new Game(Set.of("world 0 1 0"), Set.of(), "minecraft:lever[face=floor,powered=false]",
                "Can't get value of wins for MscTester; none is set", null);
        assertThat(record(o, nothing, Set.of())).isEqualTo("""
                objectives reached: none
                objectives not reached: reach the vault (the bot never stood in it this run); find the key (the bot \
                does not carry tripwire_hook); open the gate (5,1,5 is lever[face=floor,powered=false]); win (no wins \
                score for MscTester)""");
        assertThat(nothing.commands()).containsExactly("scoreboard players get MscTester wins");

        Game all = new Game(Set.of("world 0 1 0", "world 11 2 11"), Set.of("tripwire_hook", "stone"),
                "minecraft:lever[powered=true,face=floor]", "MscTester has 1 [wins]", null);
        assertThat(record(o, all, Set.of())).isEqualTo("objectives reached: reach the vault, find the key, open the gate, win");
        assertThat(o.line()).isEmpty();
        assertThat(o.list()).contains("- win (score wins @bot >=1): reached 2026-11-29");

        o.codeChanged();
        assertThat(o.line()).contains("- reach the vault: " + GameObjectives.REOPENED + " (2026-11-29)");
        // Declaring again with the same check keeps what was reached; a changed check starts over.
        o.declare(DECLARED.replace("score wins @bot >=1", "score wins @bot >=3"));
        assertThat(o.list()).contains("- win (score wins @bot >=3): never reached")
                .contains("- find the key (item minecraft:tripwire_hook): " + GameObjectives.REOPENED);
    }

    @Test
    void reportsARegionNoWalkablePathReachesFromSpawn() {
        GameObjectives o = objectives();
        o.declare("spawn: 0,1,0\nreach the vault: region 10,1,10 12,3,12");
        // Reached by a teleport, but no walk leads there: listed, not gated.
        String out = record(o, new Game(Set.of("world 11 1 11"), Set.of(), null, null,
                "not reachable from 0,1,0 to 11,1,11. Closest: 2,1,0\ngap to the east: 5 blocks"), Set.of());
        // A bot reached it, so the finding is the soft one: the world may differ from the walked one.
        assertThat(out).contains("reach the vault: a bot walked it (").endsWith("); the static check finds no path now: "
                + "the world may differ from the walked one").doesNotContain("no walkable path");
        assertThat(o.line()).contains("- reach the vault: reached; a bot walked it (");
        assertThat(o.list()).contains("a bot walked it (").doesNotContain("no walkable path");
        record(o, new Game(Set.of("world 11 1 11"), Set.of(), null, null, null), Set.of());
        assertThat(o.line()).isEmpty();
    }

    @Test
    void refusesChecksItCannotRead() {
        GameObjectives o = objectives();
        assertThatThrownBy(() -> o.declare("win: be awesome")).hasMessageContaining("the check is one of region");
        assertThatThrownBy(() -> o.declare("vault: region 1,2,3")).hasMessageContaining("the check is one of");
        assertThatThrownBy(() -> o.declare("just text")).hasMessageContaining("write \"name: check\"");
        assertThatThrownBy(() -> o.declare("spawn: 0,1,0")).hasMessageContaining("no objectives");
        assertThat(o.declare("key: item tripwire_hook")).contains("add \"spawn: x,y,z\"");
        assertThat(GameObjectives.none().line()).isEmpty();
        assertThatThrownBy(() -> o.declare("spawn: 0,1,0 world extra\nkey: item stone"))
                .hasMessageContaining("spawn: x,y,z [world]");
    }

    @Test
    void explainsHowToGiveTwoChecksTheirOwnObjectiveNames() {
        assertThatThrownBy(() -> objectives().declare("""
                gate open: Ann: seen title "Gate open"
                gate open: block 0,-58,6 air
                """)).isInstanceOf(IllegalArgumentException.class)
                .hasMessage("two objectives named gate open: each line is one objective with one check; "
                        + "give each its own name (gate open 1, gate open 2), "
                        + "and the game is done when both are reached");
    }

    /** A bot that was shown {@code seen} this run, as "channel text". */
    private record Shown(String player, Set<String> seen) implements GameObjectives.Probe {
        @Override
        public String world() {
            return "world";
        }

        @Override
        public Set<String> visited() {
            return Set.of();
        }

        @Override
        public Set<String> carried() {
            return Set.of();
        }

        @Override
        public String block(String world, BlockPos pos) {
            return null;
        }

        @Override
        public String command(String line) {
            return "";
        }

        @Override
        public String walk(BlockPos spawn, Region goal) {
            return null;
        }
    }

    @Test
    void readsSeenChecksAndRefusesAnUnknownChannel() {
        assertThat(GameObjectives.parse("seen title \"You win\"", "world"))
                .isEqualTo(new GameObjectives.Seen("title", "You win"));
        assertThat(GameObjectives.parse("Ann: seen chat \"a: b\"", "world").base())
                .isEqualTo(new GameObjectives.Seen("chat", "a: b"));
        assertThatThrownBy(() -> GameObjectives.parse("seen tablist \"x\"", "world")).hasMessageContaining("seen title|");
        assertThatThrownBy(() -> GameObjectives.parse("seen title You win", "world")).hasMessageContaining("one of");
        assertThatThrownBy(() -> GameObjectives.parse("seen title \" \"", "world")).hasMessageContaining("one of");
    }

    @Test
    void aSeenCheckReportsAnEarlierReachUntilACodeChange() {
        GameObjectives o = objectives();
        o.declare("win: seen title \"You win\"\nwave: Ann: seen sidebar \"§eWave 3\"");
        Shown ann = new Shown("Ann", Set.of("title §6You win!", "sidebar Wave 3 7"));
        Shown bob = new Shown("Bob", Set.of("chat You win", "sidebar Wave 3 7"));
        assertThat(o.metBefore(List.of(ann, bob))).isEmpty();
        assertThat(o.record(List.of(bob), Set.of())).isEqualTo("""
                objectives reached: none
                objectives not reached: win (the bot was not shown title "You win" this run); wave (Ann did not \
                play this run)""");
        assertThat(o.record(List.of(bob, ann), Set.of())).isEqualTo("objectives reached: win, wave");
        assertThat(o.record(List.of(new Shown("Ann", Set.of("title you win"))), Set.of())).isEqualTo("""
                objectives reached: none
                objectives already reached since the last code change (not again this run): win, wave""");

        o.codeChanged();
        assertThat(o.record(List.of(bob), Set.of())).isEqualTo("""
                objectives reached: none
                objectives not reached: win (the bot was not shown title "You win" this run); wave (Ann did not \
                play this run)""");
    }

    @Test
    void readsScoreLinesWithoutSpaces() {
        assertThat(GameObjectives.parse("score wins @bot>=3", "world"))
                .isEqualTo(new GameObjectives.Score("wins", "@bot", ">=", 3));
        assertThat(GameObjectives.parse("score wins Alex<2", "world"))
                .isEqualTo(new GameObjectives.Score("wins", "Alex", "<", 2));
    }

    @Test
    void countsABlockItemOrScoreOnlyWhenThisRunChangedIt() {
        GameObjectives o = objectives();
        o.declare("open the gate: block 5,1,5 lever[powered=true]\nfind the key: item tripwire_hook");
        Game open = new Game(Set.of(), Set.of("tripwire_hook"), "minecraft:lever[powered=true]", null, null);
        // Already met before the run (left by an earlier run, build_batch or server_command): not this run's doing.
        assertThat(metBefore(o, open)).containsExactlyInAnyOrder("open the gate", "find the key@msctester");
        assertThat(record(o, open, metBefore(o, open))).startsWith("objectives reached: none")
                .contains("open the gate (already met before this run");
        assertThat(o.list()).contains("open the gate (block 5,1,5 lever[powered=true]): never reached");
        // Not met before, met after: reached.
        Game closed = new Game(Set.of(), Set.of(), "minecraft:lever[powered=false]", null, null);
        assertThat(record(o, open, metBefore(o, closed)))
                .isEqualTo("objectives reached: open the gate, find the key");
    }

    @Test
    void anObjectiveNoBotReachedKeepsTheFlatNoPathLine() {
        GameObjectives o = objectives();
        o.declare("spawn: 0,1,0\nvault: region 10,1,10 12,3,12");
        assertThat(record(o, new Game(Set.of(), Set.of(), null, null, "not reachable from 0,1,0 to 11,1,11"), Set.of()))
                .endsWith("vault: no walkable path from spawn 0,1,0: not reachable from 0,1,0 to 11,1,11");
        assertThat(o.line()).contains("; no walkable path from spawn: not reachable");
    }

    @Test
    void saysWhyAWalkWasNotCheckedAndKeepsTheLastFinding() {
        GameObjectives o = objectives();
        o.declare("spawn: 0,0,0\nvault: region 10,1,10 12,3,12");
        Set<String> there = Set.of("world 11 1 11");
        record(o, new Game(there, Set.of(), null, null, "not reachable"), Set.of());
        // A spawn nobody can stand at is said, not passed; the last finding stays.
        String out = record(o, new Game(there, Set.of(), null, null, (s, g) -> {
            throw new IllegalStateException("nobody can stand at 0,0,0 (stone)");
        }, new ArrayList<>()), Set.of());
        assertThat(out).endsWith("vault: walk not checked: nobody can stand at 0,0,0 (stone)");
        assertThat(o.line()).contains("a bot walked it (").contains("the static check finds no path now");
        // An area too large is said and clears the finding; too far to read at all is silent.
        out = record(o, new Game(there, Set.of(), null, null, (s, g) -> {
            throw new Walk.Unchecked("area too large: edge");
        }, new ArrayList<>()), Set.of());
        assertThat(out).endsWith("vault: walk not checked: area too large: edge");
        assertThat(o.line()).isEmpty();
        out = record(o, new Game(there, Set.of(), null, null, (s, g) -> {
            throw new Walk.Unchecked(null);
        }, new ArrayList<>()), Set.of());
        assertThat(out).isEqualTo("objectives reached: vault");
    }

    @Test
    void aChangedOrRemovedSpawnDropsTheWalkFinding() {
        GameObjectives o = objectives();
        String vault = "\nvault: region 10,1,10 12,3,12";
        Set<String> there = Set.of("world 11 1 11");
        o.declare("spawn: 0,1,0" + vault);
        record(o, new Game(there, Set.of(), null, null, "not reachable"), Set.of());
        o.declare("spawn: 0,1,0" + vault);
        assertThat(o.line()).contains("the static check finds no path now");
        o.declare("spawn: 5,1,5" + vault);
        assertThat(o.line()).isEmpty();
        record(o, new Game(there, Set.of(), null, null, "not reachable"), Set.of());
        o.declare(vault.strip());
        assertThat(o.line()).isEmpty();
    }

    @Test
    void walksOnlyRegionsInTheSpawnsWorld() {
        GameObjectives o = objectives();
        o.declare("spawn: 0,1,0 world\nhell: region 10,1,10 12,3,12 the_nether");
        Game game = new Game(Set.of("the_nether 11 1 11"), Set.of(), null, null, (s, g) -> {
            throw new AssertionError("walked from another world");
        }, new ArrayList<>());
        assertThat(record(o, game, Set.of())).isEqualTo("objectives reached: hell");
    }

    @Test
    void aRunKeepsWhatWasDeclaredWhileItProbed() {
        GameObjectives o = objectives();
        o.declare("spawn: 0,1,0\nvault: region 10,1,10 12,3,12\nkey: item stone");
        // The spawn moves while the run walks: its finding was measured from the old spawn and is not written.
        Game game = new Game(Set.of("world 11 1 11"), Set.of("stone"), null, null, (s, g) -> {
            o.declare("spawn: 5,1,5\nvault: region 10,1,10 12,3,12\nkey: item stone");
            return "not reachable";
        }, new ArrayList<>());
        assertThat(record(o, game, Set.of())).startsWith("objectives reached: vault, key");
        assertThat(o.list()).contains("(spawn 5,1,5)").contains("vault (region 10,1,10 12,3,12): reached")
                .doesNotContain("no walkable path");
    }
}
