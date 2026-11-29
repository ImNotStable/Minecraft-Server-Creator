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
    private record Game(Set<String> visited, Set<String> carried, String block, String score, String walk,
                        List<String> commands) implements GameObjectives.Probe {
        Game(Set<String> visited, Set<String> carried, String block, String score, String walk) {
            this(visited, carried, block, score, walk, new ArrayList<>());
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
        public String walk(BlockPos spawn, Region goal) {
            return walk;
        }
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
        assertThat(o.record(nothing)).isEqualTo("""
                objectives reached: none
                objectives not reached: reach the vault (the bot never stood in it this run); find the key (the bot \
                does not carry tripwire_hook); open the gate (5,1,5 is lever[face=floor,powered=false]); win (no wins \
                score for MscTester)""");
        assertThat(nothing.commands()).containsExactly("scoreboard players get MscTester wins");

        Game all = new Game(Set.of("world 0 1 0", "world 11 2 11"), Set.of("tripwire_hook", "stone"),
                "minecraft:lever[powered=true,face=floor]", "MscTester has 1 [wins]", null);
        assertThat(o.record(all)).isEqualTo("objectives reached: reach the vault, find the key, open the gate, win");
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
        String out = o.record(new Game(Set.of("world 11 1 11"), Set.of(), null, null,
                "not reachable from 0,1,0 to 11,1,11. Closest: 2,1,0\ngap to the east: 5 blocks"));
        assertThat(out).endsWith("reach the vault: no walkable path from spawn 0,1,0: not reachable from 0,1,0 to "
                + "11,1,11. Closest: 2,1,0 gap to the east: 5 blocks");
        assertThat(o.line()).contains("- reach the vault: reached; no walkable path from spawn");
        o.record(new Game(Set.of("world 11 1 11"), Set.of(), null, null, null));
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
    }
}
