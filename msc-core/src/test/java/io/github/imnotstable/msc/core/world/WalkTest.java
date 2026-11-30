package io.github.imnotstable.msc.core.world;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.imnotstable.msc.bot.Footing;
import io.github.imnotstable.msc.core.tool.ToolException;
import io.github.imnotstable.msc.protocol.world.BlockGrid;
import io.github.imnotstable.msc.protocol.world.BlockPos;
import io.github.imnotstable.msc.protocol.world.Region;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import org.junit.jupiter.api.Test;

class WalkTest {
    private static final BlockPos FROM = new BlockPos(0, 1, 0);
    private static final BlockPos TO = new BlockPos(9, 1, 0);

    /** One row along x: the floor at y=0, then the layers above it, each 10 wide. */
    private static Walk row(String floor, String... above) {
        StringBuilder text = new StringBuilder("legend: #=stone f=oak_fence H=ladder i=iron_door L=lava\ny=0\n")
                .append(floor).append('\n');
        for (int y = 0; y < 4; y++) {
            text.append("y=").append(y + 1).append('\n').append(y < above.length ? above[y] : "..........").append('\n');
        }
        return new Walk(TextGrid.parse(text.toString(), "world", new BlockPos(0, 0, 0)));
    }

    @Test
    void walksAndStepsUp() {
        assertThat(row("##########").path(FROM, TO)).isEqualTo("reachable: 9 moves\nroute: 0,1,0 > 9,1,0");
        assertThat(row("##########", ".....#####").path(FROM, new BlockPos(9, 2, 0)))
                .isEqualTo("reachable: 9 moves, 1 up\nroute: 0,1,0 > 4,1,0 > 5,2,0 > 9,2,0");
        // The floor block itself is accepted as the position.
        assertThat(row("##########").path(new BlockPos(0, 0, 0), new BlockPos(9, 0, 0))).startsWith("reachable");
    }

    @Test
    void jumpsGapsUpToThreeAndNamesWiderOnes() {
        assertThat(row("###...####").path(FROM, TO)).startsWith("reachable: 6 moves, 1 jump (widest gap 3)");
        assertThat(row("###....###").path(FROM, TO)).isEqualTo("""
                not reachable from 0,1,0 to 9,1,0. Closest: 2,1,0
                gap to the east: 4 blocks without floor from 3,1,0; a jump clears 3 on the level, 2 going up a block""");
    }

    @Test
    void namesWallsFencesDoorsAndLava() {
        assertThat(row("##########", ".....#....", ".....#....").path(FROM, TO))
                .endsWith("wall to the east: stone at 5,1,0 (2 high; a jump climbs 1)");
        assertThat(row("##########", ".....f....").path(FROM, TO))
                .endsWith("wall to the east: oak_fence at 5,1,0 (fences and walls are too tall to jump onto)");
        assertThat(row("##########", ".....i....", ".....i....").path(FROM, TO)).endsWith("iron_door at 5,1,0 (opens only with redstone)");
        assertThat(row("##########", ".....#....", "..........", "....#.....").path(FROM, TO))
                .endsWith("(1 high, but no headroom to jump: stone above 4,1,0)");
        assertThat(row("#####L####", ".....L....").path(FROM, TO)).endsWith("lava at 5,1,0 to the east");
    }

    /** Three rows along x (z = 0 to 2) with the same floor and open air above, so the middle row is at no edge. */
    private static Walk wide(String floor) {
        StringBuilder text = new StringBuilder("legend: #=stone\ny=0\n").append((floor + "\n").repeat(3));
        for (int y = 1; y <= 4; y++) {
            text.append("y=").append(y).append('\n').append("..........\n".repeat(3));
        }
        return new Walk(TextGrid.parse(text.toString(), "world", new BlockPos(0, 0, 0)));
    }

    @Test
    void reachesAnyBlockOfAnObjectiveRegion() throws Walk.Unchecked {
        // The region's middle (7,3,1) is in the air; standing anywhere in it counts.
        BlockPos from = new BlockPos(0, 1, 1);
        Region goal = Region.of("world", 6, 1, 1, 8, 5, 1);
        assertThat(wide("##########").reaches(from, goal)).isNull();
        assertThat(wide("###.......").reaches(from, goal))
                .startsWith("not reachable from 0,1,1 to 7,1,1. Closest: 2,1,1");
    }

    @Test
    void cannotTellWhenTheWalkGetsClosestAtTheEdgeOfTheBlocksRead() {
        // The goal lies past the blocks read: the way may go on beyond them, so no finding.
        Region past = Region.of("world", 12, 1, 1, 14, 2, 1);
        assertThatThrownBy(() -> wide("##########").reaches(new BlockPos(0, 1, 1), past))
                .isInstanceOf(Walk.Unchecked.class)
                .hasMessageStartingWith("area too large: the walk gets closest at 9,1,1");
    }

    @Test
    void stepsListEveryBlockWithItsMove() {
        java.util.List<int[]> steps = row("###...####", "........##").steps(FROM, new BlockPos(9, 2, 0));
        assertThat(steps.stream().map(s -> s[0] + "," + s[1] + (char) s[3]).toList())
                .containsExactly("0,1w", "1,1w", "2,1w", "6,1j", "7,1w", "8,2u", "9,2w");
        assertThatThrownBy(() -> row("###....###").steps(FROM, TO)).isInstanceOf(ToolException.class)
                .hasMessageContaining("gap to the east: 4 blocks");
    }

    @Test
    void climbsLaddersAndDropsSafely() {
        assertThat(row("##########", "....H#....", "....H#....", "....H#....").path(FROM, new BlockPos(5, 4, 0)))
                .isEqualTo("reachable: 6 moves, 2 up, 1 climbed or swum\nroute: 0,1,0 > 3,1,0 > 4,2,0 > 4,3,0 > 5,4,0");
        assertThat(row("##########", ".....#####", ".....#####").path(new BlockPos(9, 3, 0), new BlockPos(4, 1, 0)))
                .isEqualTo("reachable: 5 moves, 1 drop\nroute: 9,3,0 > 5,3,0 > 4,1,0");
    }

    @Test
    void refusesPlacesNobodyCanStand() {
        // A column with no floor at all: nothing to snap to, and no nearest spot to name.
        assertThatThrownBy(() -> row("#########.").path(FROM, new BlockPos(9, 3, 0))).isInstanceOf(ToolException.class)
                .hasMessageContaining("nobody can stand at 9,3,0").hasMessageNotContaining("nearest standing spot");
        assertThatThrownBy(() -> row("##########").path(new BlockPos(20, 1, 0), TO)).hasMessageContaining("outside the region");
    }

    @Test
    void snapsATargetInTheGroundUpOrInTheAirDown() {
        // x 9 is two blocks of stone above the floor: (9,1,0) is inside the ground, the nearest spot is y=3.
        Walk hill = row("##########", ".....#####", "......####");
        assertThat(hill.path(FROM, new BlockPos(9, 1, 0)))
                .startsWith("to 9,1,0: feet at y=3 (nearest standing spot in that column)\nreachable:");
        assertThat(hill.steps(FROM, new BlockPos(9, 1, 0)).getLast()).startsWith(9, 3, 0);
        assertThat(hill.notes()).containsExactly("to 9,1,0: feet at y=3 (nearest standing spot in that column)");
        Walk flat = row("##########");
        flat.steps(FROM, TO);
        assertThat(flat.notes()).isEmpty();
        // Two blocks up in the air over flat ground snaps down; a target that needs no move says nothing.
        assertThat(row("##########").path(FROM, new BlockPos(9, 3, 0))).isEqualTo(
                "to 9,3,0: feet at y=1 (nearest standing spot in that column)\nreachable: 9 moves\nroute: 0,1,0 > 9,1,0");
        assertThat(row("##########").path(FROM, TO)).doesNotContain("feet at");
    }

    @Test
    void namesTheNearestStandingSpotBeyondTheSnapReach() {
        // A pillar of stone at x=9 with air only above y=5: the spot is y=6, out of the 4-block reach from y=1.
        String grid = """
                legend: #=stone
                y=0
                ##########
                y=1
                .........#
                y=2
                .........#
                y=3
                .........#
                y=4
                .........#
                y=5
                .........#
                y=6
                ..........
                y=7
                ..........
                """;
        Walk pillar = new Walk(TextGrid.parse(grid, "world", new BlockPos(0, 0, 0)));
        assertThatThrownBy(() -> pillar.path(FROM, new BlockPos(9, 1, 0))).isInstanceOf(ToolException.class)
                .hasMessageContaining("nobody can stand at 9,1,0")
                .hasMessageContaining("nearest standing spot in that column is y=6");
    }

    @Test
    void judgesBlocksByName() {
        assertThat(Walk.classify("minecraft:oak_door[half=lower,open=false]")).isEqualTo(Walk.classify("minecraft:stone"));
        assertThat(Walk.classify("minecraft:oak_door[half=lower,open=true]")).isEqualTo(Walk.classify("minecraft:air"));
        assertThat(Walk.classify("minecraft:oak_fence_gate[open=false]")).isEqualTo(Walk.classify("minecraft:oak_fence"));
        assertThat(Walk.classify("minecraft:red_carpet")).isEqualTo(Walk.classify("minecraft:air"));
        assertThat(Walk.classify("minecraft:oak_trapdoor[open=false]")).isEqualTo(Walk.classify("minecraft:oak_stairs"));
        assertThat(Walk.classify("minecraft:stone_slab[type=top]")).isEqualTo(Walk.classify("minecraft:stone"));
        assertThat(Walk.classify("minecraft:stone_slab[type=bottom]")).isEqualTo(Walk.classify("minecraft:oak_stairs"));
        assertThat(Walk.classify("minecraft:mushroom_stem")).isEqualTo(Walk.classify("minecraft:stone"));
        assertThat(Walk.classify("minecraft:torch")).isEqualTo(Walk.classify("minecraft:air"));
        assertThat(Walk.classify("minecraft:rail[shape=north_south]")).isEqualTo(Walk.classify("minecraft:air"));
        assertThat(Walk.classify("minecraft:candle[candles=1]")).isEqualTo(Walk.classify("minecraft:oak_stairs"));
        assertThat(Walk.classify("minecraft:mangrove_roots")).isEqualTo(Walk.classify("minecraft:stone"));
        assertThat(Walk.classify("minecraft:muddy_mangrove_roots")).isEqualTo(Walk.classify("minecraft:stone"));
        assertThat(Walk.classify("minecraft:crimson_roots")).isEqualTo(Walk.classify("minecraft:air"));
        assertThat(Walk.classify("mymod:glowing_moss")).isEqualTo(Walk.classify("minecraft:stone"));
    }

    @Test
    void plansWithTheShapesTheTestPlayerCollidesWith() {
        // Each block is passable for the route exactly when the test player's collision table lets it through.
        for (String state : List.of("minecraft:oak_door[half=lower,open=false]", "minecraft:oak_door[open=true]",
                "minecraft:spruce_fence_gate[open=false]", "minecraft:spruce_fence_gate[open=true]",
                "minecraft:iron_door[open=false]", "minecraft:cocoa[age=2]", "minecraft:end_rod",
                "minecraft:cactus_flower", "minecraft:red_candle[candles=2]", "minecraft:crimson_fungus",
                "minecraft:mangrove_propagule", "minecraft:mangrove_roots", "minecraft:crimson_roots",
                "minecraft:scaffolding", "minecraft:snow[layers=1]", "minecraft:white_carpet", "minecraft:poppy",
                "minecraft:twisting_vines_plant", "minecraft:oak_sign")) {
            boolean walkThrough = Walk.classify(state) == Walk.classify("minecraft:air")
                    || Walk.classify(state) == Walk.classify("minecraft:ladder");
            assertThat(walkThrough).as(state).isEqualTo(Footing.of(state) == Footing.OPEN);
        }
    }

    @Test
    void aClosedDoorBlocksTheRoute() {
        StringBuilder text = new StringBuilder("legend: #=stone d=oak_door[half=lower,open=false] "
                + "D=oak_door[half=upper,open=false]\ny=0\n##########\ny=1\n.....d....\ny=2\n.....D....\n");
        Walk walk = new Walk(TextGrid.parse(text.toString(), "world", new BlockPos(0, 0, 0)));
        assertThat(walk.path(FROM, TO)).endsWith("oak_door at 5,1,0 (closed; a walk opens nothing)");
    }


    @Test
    void walksUpTheMossmereHillFromTheFlatFloor() throws IOException {
        // The schematic the tester pasted at -16,-61,-3 on a flat floor at y -61; spawn and plate A as in its rerun.
        BlockGrid world = pasteOnFloor("mossmere-hill.schem", new BlockPos(-16, -61, -3),
                Region.of("world", -20, -61, -12, 20, -40, 44));
        assertThat(new Walk(world).path(new BlockPos(2, -60, -8), new BlockPos(0, -52, 7))).startsWith("reachable");
    }

    /** A flat stone floor at {@code at.y()} under open air in {@code area}, with a gzipped Sponge v2 schematic pasted in. */
    private static BlockGrid pasteOnFloor(String resource, BlockPos at, Region area) throws IOException {
        List<String> palette = new ArrayList<>(List.of("minecraft:stone"));
        int[] blocks = new int[(int) area.volume()];
        palette.add("minecraft:air");
        for (int y = at.y() + 1; y <= area.max().y(); y++) {
            for (int z = area.min().z(); z <= area.max().z(); z++) {
                for (int x = area.min().x(); x <= area.max().x(); x++) {
                    blocks[area.index(x, y, z)] = 1;
                }
            }
        }
        try (DataInputStream in = new DataInputStream(new GZIPInputStream(
                WalkTest.class.getResourceAsStream(resource)))) {
            in.readByte();
            in.readUTF(); // the root compound and its name
            int width = 0;
            int length = 0;
            Map<Integer, Integer> map = new HashMap<>();
            byte[] data = null;
            for (byte type; (type = in.readByte()) != 0; ) {
                String name = in.readUTF();
                switch (name) {
                    case "Width" -> width = in.readShort();
                    case "Length" -> length = in.readShort();
                    case "Palette" -> {
                        for (byte t; (t = in.readByte()) != 0; ) {
                            String state = in.readUTF();
                            map.put(in.readInt(), palette.size());
                            palette.add(state);
                        }
                    }
                    case "BlockData" -> {
                        data = new byte[in.readInt()];
                        in.readFully(data);
                    }
                    case "Version", "PaletteMax", "DataVersion" -> in.readInt();
                    case "Height" -> in.readShort();
                    case "BlockEntities" -> {
                        in.readByte();
                        in.readInt();
                    }
                    default -> throw new IOException("unexpected " + name + " of type " + type);
                }
            }
            int i = 0;
            for (int n = 0; i < data.length; n++) {
                int v = 0;
                for (int shift = 0; ; shift += 7) {
                    int b = data[i++];
                    v |= (b & 0x7f) << shift;
                    if ((b & 0x80) == 0) {
                        break;
                    }
                }
                int x = at.x() + n % width;
                int z = at.z() + n / width % length;
                int y = at.y() + n / (width * length);
                blocks[area.index(x, y, z)] = map.get(v);
            }
        }
        return new BlockGrid(area, palette, blocks);
    }
}
