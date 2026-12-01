package io.github.imnotstable.msc.core.world;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.protocol.world.BlockGrid;
import io.github.imnotstable.msc.protocol.world.BlockPos;
import io.github.imnotstable.msc.protocol.world.Region;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class BuildReviewTest {
    /** An 11x11 floor of grass with a box of {@code wall} on it, 9 wide, 8 tall, hollow, flat-roofed. */
    static BlockGrid box(String wall) {
        return box(wall, wall);
    }

    /** The same box with its blocks alternating {@code a} and {@code b} like a checkerboard. */
    private static BlockGrid box(String a, String b) {
        return box(a, b, "");
    }

    /** The box with a layer above its roof: grass, fern, poppy and candle tops scattered over the roof's cells. */
    private static BlockGrid box(String a, String b, String tops) {
        StringBuilder text = new StringBuilder("legend: G=short_grass F=fern P=poppy C=candle g=grass_block #=" + a + " p=" + b + "\ny=0\n");
        text.append("ggggggggggg\n".repeat(11));
        for (int y = 1; y <= 8; y++) {
            text.append("y=").append(y).append("\n...........\n");
            for (int z = 1; z <= 9; z++) {
                boolean solid = y == 8 || z == 1 || z == 9;
                StringBuilder row = new StringBuilder(".");
                for (int x = 1; x <= 9; x++) {
                    boolean on = solid || x == 1 || x == 9;
                    row.append(!on ? '.' : (x + y + z) % 2 == 0 ? '#' : 'p');
                }
                text.append(row).append(".\n");
            }
            text.append("...........\n");
        }
        if (!tops.isEmpty()) {
            text.append("y=9\n...........\n");
            for (int z = 1; z <= 9; z++) {
                StringBuilder row = new StringBuilder(".");
                for (int x = 1; x <= 9; x++) {
                    row.append((x * 3 + z * 5) % 4 == 0 ? tops.charAt((x + z) % tops.length()) : '.');
                }
                text.append(row).append(".\n");
            }
            text.append("...........\n");
        }
        return TextGrid.parse(text.toString(), "world", new BlockPos(0, 64, 0));
    }

    @Test
    void aPlainBoxGetsEveryFixAndTheGroundIsLeftOut() {
        String review = ReviewFixtures.review(box("bricks"));
        assertThat(review).startsWith("review (ground up to y 64 left out): 305 blocks, 1 type: bricks 100%\n")
                .contains("detail blocks 0% (aim 12%+)", "lights 0")
                .contains("1) flat walls", "few shaped blocks", "only 1 block type:", "flat roofs")
                .doesNotContain("grass");
    }

    @Test
    void aMixedDetailedBuildPassesTheNumbers() {
        // Neighbours are always different kinds, stairs among them: no flat patch, plenty of detail, a shaped roof.
        StringBuilder text = new StringBuilder(
                "legend: a=stone_bricks b=cracked_stone_bricks c=mossy_stone_bricks d=andesite e=stone_brick_stairs "
                        + "f=lantern g=oak_planks h=soul_lantern\n");
        String kinds = "abcdefgh";
        for (int y = 0; y < 7; y++) {
            // A ring of air around the 5x5 build, so no layer looks like ground.
            text.append("y=").append(y).append("\n.......\n");
            for (int z = 0; z < 5; z++) {
                StringBuilder row = new StringBuilder(".");
                for (int x = 0; x < 5; x++) {
                    row.append(y == 6 ? 'e' : kinds.charAt((x + 2 * z + 3 * y) % kinds.length()));
                }
                text.append(row).append(".\n");
            }
            text.append(".......\n");
        }
        String review = ReviewFixtures.review(TextGrid.parse(text.toString(), "world", new BlockPos(0, 0, 0)));
        assertThat(review).contains("8 types", "flat wall faces 0% (aim at most 45%)", "shaped roof 100%", "2 light kinds")
                .endsWith("no number below the bar; now judge the render: silhouette, story, scale");
    }

    @Test
    void aMeasureBelowItsGateIsNotJudgedAndSaysSo() {
        // A 1x1 column has 12 wall faces and no wall tops: under every gate, so no percentage is shown for them.
        String review = ReviewFixtures.review(TextGrid.parse(
                "legend: a=stone_bricks\ny=0\n...\n.a.\n...\ny=1\n...\n.a.\n...\ny=2\n...\n.a.\n...\n",
                "world", new BlockPos(0, 0, 0)));
        assertThat(review).contains("flat wall faces not judged (12 faces, needs 20)",
                "speckled faces not judged (12 faces, needs 50)", "plain wall tops not judged (0 tops, needs 20)")
                .doesNotContain("aim under");
    }

    private static BlockGrid dock(char fill) {
        return dock(fill, 9, 4);
    }

    /** A sand seabed {@code size} wide, log posts every 4 up to a plank deck at y={@code deck}, {@code fill} around. */
    private static BlockGrid dock(char fill, int size, int deck) {
        StringBuilder text = new StringBuilder("legend: s=sand l=spruce_log p=spruce_planks w=water\ny=0\n");
        text.append(("s".repeat(size) + "\n").repeat(size));
        for (int y = 1; y <= deck; y++) {
            text.append("y=").append(y).append('\n');
            for (int z = 0; z < size; z++) {
                StringBuilder row = new StringBuilder();
                for (int x = 0; x < size; x++) {
                    boolean post = x % 4 == 0 && z % 4 == 0;
                    row.append(y == deck ? 'p' : post ? 'l' : fill);
                }
                text.append(row).append('\n');
            }
        }
        return TextGrid.parse(text.toString(), "world", new BlockPos(0, 60, 0));
    }

    @Test
    void dockPostsStandingInWaterHaveNoBareBase() {
        assertThat(ReviewFixtures.review(dock('.'))).contains("bare base: ");
        assertThat(ReviewFixtures.review(dock('w'))).doesNotContain("bare base: ");
    }

    @Test
    void aPierOverDeepWaterIsADeckNotAFlatRoof() {
        // Gemini 4 Hydrogen's pier was told to pitch its roof and plant flowers (ADR 0109); on dry land it would be.
        assertThat(ReviewFixtures.review(dock('w', 21, 7))).doesNotContain("flat roofs", "no plants", "bare base:");
        assertThat(ReviewFixtures.review(dock('.', 21, 7))).contains("flat roofs", "no plants");
    }

    @Test
    void aRandomMixOfClashingColoursIsSpeckledButNearTonesAreNot() {
        assertThat(ReviewFixtures.review(box("deepslate_bricks", "prismarine_bricks")))
                .contains("speckled walls", "speckled roof:").contains("then review this region again\nguides: ");
        assertThat(ReviewFixtures.review(box("stone_bricks", "mossy_stone_bricks"))).contains("speckled faces 0%",
                "speckled roof 0%").doesNotContain("speckled walls", "speckled roof:");
    }

    @Test
    void plantsAndCandlesOnARoofAreLookedThroughButAClashingRoofStillFails() {
        // The detail pass asks for them; they are not the roof's colour (shrine, review speckle 16% -> 37%).
        assertThat(ReviewFixtures.review(box("deepslate_tiles", "deepslate_tiles", "GFPC")))
                .contains("speckled roof 0%").doesNotContain("speckled roof:");
        assertThat(ReviewFixtures.review(box("deepslate_bricks", "prismarine_bricks", "GFPC")))
                .contains("speckled roof:");
    }

    @Test
    void slabsOnASlopeOutsideTheWallsDoNotCountAsRoof() {
        BlockGrid house = box("stone_bricks");
        Region r = house.region();
        int[] blocks = house.blocks().clone();
        List<String> palette = new ArrayList<>(house.palette());
        int slab = palette.size();
        palette.add("minecraft:stone_brick_slab[type=bottom]");
        int floorY = r.min().y();
        int grass = blocks[r.index(r.min().x(), floorY, r.min().z())];
        for (int z = r.min().z() + 1; z < r.max().z(); z++) {
            blocks[r.index(r.min().x() + 1, r.max().y(), z)] = slab;
        }
        assertThat(ReviewFixtures.review(new BlockGrid(r, palette, blocks))).contains("shaped roof 11%,");

        for (int z = r.min().z() + 1; z < r.max().z(); z++) {
            int height = 1 + (z - r.min().z() - 1) / 3;
            for (int y = 1; y <= height; y++) {
                blocks[r.index(r.max().x(), floorY + y, z)] = grass;
            }
            blocks[r.index(r.max().x(), floorY + height + 1, z)] = slab;
        }
        assertThat(ReviewFixtures.review(new BlockGrid(r, palette, blocks))).contains("shaped roof 11%,");
    }

    @Test
    void aTreeCanopyIsNotAFlatRoof() {
        StringBuilder text = new StringBuilder("legend: l=oak_log o=oak_leaves\n");
        for (int y = 0; y < 9; y++) {
            text.append("y=").append(y).append('\n');
            for (int z = 0; z < 5; z++) {
                text.append(y < 6 ? (z == 2 ? "..l.." : ".....") : "ooooo").append('\n');
            }
        }
        assertThat(ReviewFixtures.review(TextGrid.parse(text.toString(), "world", new BlockPos(0, 0, 0))))
                .doesNotContain("flat roofs");
    }

    @Test
    void aFailingReviewSaysNotDone() {
        assertThat(ReviewFixtures.review(box("bricks"))).contains("\nverdict: NOT DONE, 8 checks below the bar\nfix first: 1)");
    }

    @Test
    void naturalRockIsGroundNotABuild() {
        // A stone floor, a stone hill on the west half rising in solid columns, and a bricks hut on the east.
        StringBuilder text = new StringBuilder("legend: s=stone b=bricks\n");
        for (int y = 0; y <= 9; y++) {
            text.append("y=").append(y).append('\n');
            for (int z = 0; z < 11; z++) {
                StringBuilder row = new StringBuilder();
                for (int x = 0; x < 11; x++) {
                    boolean hill = x < 3 && y <= 2;
                    boolean hut = x >= 4 && y >= 1 && (y == 9 || x == 4 || x == 10 || z == 0 || z == 10);
                    row.append(y == 0 || hill ? 's' : hut ? 'b' : '.');
                }
                text.append(row).append('\n');
            }
        }
        String review = ReviewFixtures.review(TextGrid.parse(text.toString(), "world", new BlockPos(0, 64, 0)));
        assertThat(review).contains("1 type: bricks 100%").doesNotContain("stone ");
    }

    @Test
    void aStoneAndDirtHillWithAHutOnTopJudgesOnlyTheHut() {
        // A stone floor, a dirt-and-stone hill (stone over dirt) on the middle, and a stone_bricks hut on its top.
        StringBuilder text = new StringBuilder("legend: s=stone d=dirt k=stone_bricks c=coarse_dirt\n");
        for (int y = 0; y <= 8; y++) {
            text.append("y=").append(y).append('\n');
            for (int z = 0; z < 25; z++) {
                StringBuilder row = new StringBuilder();
                for (int x = 0; x < 25; x++) {
                    boolean hill = x >= 2 && x <= 22 && z >= 2 && z <= 22 && y >= 1 && y <= 3;
                    boolean hut = x >= 5 && x <= 19 && z >= 5 && z <= 19 && y >= 4
                            && (y == 8 || x == 5 || x == 19 || z == 5 || z == 19);
                    row.append(y == 0 ? 's' : hut ? 'k' : hill ? (y == 1 ? 'd' : y == 3 ? 'c' : 's') : '.');
                }
                text.append(row).append('\n');
            }
        }
        String review = ReviewFixtures.review(TextGrid.parse(text.toString(), "world", new BlockPos(0, 64, 0)));
        assertThat(review).contains("1 type: stone_bricks 100%").doesNotContain("stone ").doesNotContain("dirt");
        // No trim example box reaches the slopes: it stays within the hut's columns 5..19.
        java.util.regex.Matcher box = java.util.regex.Pattern.compile("trim (-?\\d+),(-?\\d+),(-?\\d+) (-?\\d+),(-?\\d+),(-?\\d+)")
                .matcher(review);
        while (box.find()) {
            assertThat(Integer.parseInt(box.group(1))).isGreaterThanOrEqualTo(4);
            assertThat(Integer.parseInt(box.group(4))).isLessThanOrEqualTo(20);
            assertThat(Integer.parseInt(box.group(3))).isGreaterThanOrEqualTo(4);
            assertThat(Integer.parseInt(box.group(6))).isLessThanOrEqualTo(20);
        }
    }

    /** A 25x25 stone-floored box with a house on grass: walls of {@code wall}, a solid roof, a door gap. */
    private static String houseOnGrass(String wall) {
        StringBuilder text = new StringBuilder("legend: g=grass_block w=" + wall + "\n");
        for (int y = 0; y <= 8; y++) {
            text.append("y=").append(y).append('\n');
            for (int z = 0; z < 25; z++) {
                StringBuilder row = new StringBuilder();
                for (int x = 0; x < 25; x++) {
                    boolean in = x >= 5 && x <= 19 && z >= 5 && z <= 19 && y >= 1;
                    boolean shell = in && (y == 8 || x == 5 || x == 19 || z == 5 || z == 19) && !(z == 5 && x == 12 && y <= 2);
                    row.append(y == 0 ? 'g' : shell ? 'w' : '.');
                }
                text.append(row).append('\n');
            }
        }
        return ReviewFixtures.review(TextGrid.parse(text.toString(), "world", new BlockPos(0, 64, 0)));
    }

    @Test
    void sandstoneTerracottaAndStoneHousesOnGrassAreStillJudged() {
        assertThat(houseOnGrass("sandstone")).contains("1 type: sandstone 100%");
        assertThat(houseOnGrass("white_terracotta")).contains("1 type: white_terracotta 100%");
        assertThat(houseOnGrass("stone")).contains("1 type: stone 100%");
    }

    @Test
    void aStoneHutOnAGrassHillIsStillJudged() {
        // A grass floor, a dirt hill topped with grass, and a stone hut on its top.
        StringBuilder text = new StringBuilder("legend: g=grass_block d=dirt s=stone\n");
        for (int y = 0; y <= 8; y++) {
            text.append("y=").append(y).append('\n');
            for (int z = 0; z < 25; z++) {
                StringBuilder row = new StringBuilder();
                for (int x = 0; x < 25; x++) {
                    boolean hill = x >= 2 && x <= 22 && z >= 2 && z <= 22 && y >= 1 && y <= 3;
                    boolean hut = x >= 5 && x <= 19 && z >= 5 && z <= 19 && y >= 4
                            && (y == 8 || x == 5 || x == 19 || z == 5 || z == 19);
                    row.append(y == 0 ? 'g' : hut ? 's' : hill ? (y == 3 ? 'g' : 'd') : '.');
                }
                text.append(row).append('\n');
            }
        }
        String review = ReviewFixtures.review(TextGrid.parse(text.toString(), "world", new BlockPos(0, 64, 0)));
        assertThat(review).contains("1 type: stone 100%").doesNotContain("dirt");
    }

    @Test
    void aHillWithPaintedStoneCliffsAndMossyOutcropsIsLand() {
        // A stone-cored hill with grass on top and two tiers whose rims are painted stone, some mossy cobblestone.
        StringBuilder text = new StringBuilder("legend: g=grass_block d=dirt s=stone m=mossy_cobblestone\n");
        for (int y = 0; y <= 7; y++) {
            text.append("y=").append(y).append('\n');
            for (int z = 0; z < 25; z++) {
                StringBuilder row = new StringBuilder();
                for (int x = 0; x < 25; x++) {
                    boolean t2 = x >= 9 && x <= 15 && z >= 9 && z <= 15;
                    boolean t1 = x >= 6 && x <= 18 && z >= 6 && z <= 18;
                    int h = t2 ? 7 : t1 ? 5 : x >= 2 && x <= 22 && z >= 2 && z <= 22 ? 3 : 0;
                    boolean rim = t2 ? x == 9 || x == 15 || z == 9 || z == 15 : t1 && (x == 6 || x == 18 || z == 6 || z == 18);
                    char c = y == 0 ? 'g' : y > h ? '.' : y < h ? 's' : rim ? (x % 2 == 0 ? 'm' : 's') : 'g';
                    row.append(c);
                }
                text.append(row).append('\n');
            }
        }
        String review = ReviewFixtures.review(TextGrid.parse(text.toString(), "world", new BlockPos(0, 64, 0)));
        assertThat(review).doesNotContain("stone").doesNotContain("cobblestone").doesNotContain("flat roofs");
    }

    @Test
    void aFortyFiveDegreeStoneSlopeAndALoneMossyBlockOnGrassAreLand() {
        // A dirt-cored pyramid with a stone surface dropping one block per column (drops of 1), and one mossy cobblestone on the flat; the summit is grass.
        StringBuilder text = new StringBuilder("legend: g=grass_block d=dirt s=stone m=mossy_cobblestone\n");
        for (int y = 0; y <= 7; y++) {
            text.append("y=").append(y).append('\n');
            for (int z = 0; z < 25; z++) {
                StringBuilder row = new StringBuilder();
                for (int x = 0; x < 25; x++) {
                    int edge = Math.min(Math.min(x, 24 - x), Math.min(z, 24 - z));
                    int h = x >= 2 && x <= 22 && z >= 2 && z <= 22 ? Math.min(7, edge - 1) : 0;
                    boolean lone = x == 1 && z == 12 && y == 1; // beside the foot of the slope, on the grass flat
                    row.append(lone ? 'm' : y == 0 ? 'g' : y > h ? '.' : y < h ? 'd' : h == 7 ? 'g' : 's');
                }
                text.append(row).append('\n');
            }
        }
        String review = ReviewFixtures.review(TextGrid.parse(text.toString(), "world", new BlockPos(0, 64, 0)));
        assertThat(review).doesNotContain("stone").doesNotContain("cobblestone").doesNotContain("flat roofs");
    }

    @Test
    void aDarkRoomAndALadderEndingInTheAirAreFlagged() {
        // A closed 12x12 stone_bricks room on a grass floor, no lights, a ladder on the wall from y 3 up.
        Region r = Region.of("world", 0, 0, 0, 13, 7, 13);
        int[] blocks = new int[Math.toIntExact(r.volume())];
        for (int y = 0; y <= 7; y++) {
            for (int z = 0; z <= 13; z++) {
                for (int x = 0; x <= 13; x++) {
                    boolean shell = y == 0 || y == 1 || y == 7 || x == 0 || x == 13 || z == 0 || z == 13;
                    blocks[r.index(x, y, z)] = y == 0 ? 1 : shell ? 2 : 0;
                }
            }
        }
        for (int y = 3; y <= 6; y++) {
            blocks[r.index(1, y, 5)] = 3;
        }
        BlockGrid grid = new BlockGrid(r, List.of("minecraft:air", "minecraft:grass_block", "minecraft:stone_bricks",
                "minecraft:ladder[facing=east,waterlogged=false]"), blocks);
        String review = ReviewFixtures.review(grid);
        assertThat(review).contains("dark rooms: 100% of the floor inside").contains("broken ladders: 1 (first at 1,3,5)");
        blocks[r.index(6, 6, 6)] = 4;
        blocks[r.index(1, 2, 5)] = 3;
        blocks[r.index(1, 1, 5)] = 2;
        String fixed = ReviewFixtures.review(new BlockGrid(r, List.of("minecraft:air", "minecraft:grass_block",
                "minecraft:stone_bricks", "minecraft:ladder[facing=east,waterlogged=false]", "minecraft:lantern"), blocks));
        assertThat(fixed).doesNotContain("dark rooms").doesNotContain("broken ladders");
    }

    @Test
    void leavesInWallsBoxyHedgesHangingWoolAndTrapdoorClumpsAreFlagged() {
        // Run 6's Havenfall: a hedge pillar of leaves, a tree pushed between two walls, a wool awning, a trapdoor facade.
        Region r = Region.of("world", 0, 0, 0, 19, 8, 19);
        int[] b = new int[Math.toIntExact(r.volume())];
        for (int y = 0; y <= 5; y++) {
            for (int z = 1; z <= 3; z++) {
                for (int x = 1; x <= 3; x++) {
                    b[r.index(x, y, z)] = 1; // the leaf pillar
                }
            }
        }
        for (int z = 8; z <= 17; z++) {
            for (int y = 0; y <= 6; y++) {
                b[r.index(8, y, z)] = 2; // a house's two walls, its roof, and a canopy inside under the roof
                b[r.index(10, y, z)] = 2;
            }
            b[r.index(9, 6, z)] = 1;
            for (int x = 8; x <= 10; x++) {
                b[r.index(x, 7, z)] = 2;
            }
        }
        for (int x = 14; x <= 16; x++) {
            for (int z = 14; z <= 15; z++) {
                b[r.index(x, 4, z)] = 3; // wool awning over air
            }
            for (int y = 1; y <= 3; y++) {
                b[r.index(x, y, 18)] = 4; // trapdoors on a wall
                b[r.index(x, y, 19)] = 2;
            }
        }
        BlockGrid grid = new BlockGrid(r, List.of("minecraft:air", "minecraft:oak_leaves", "minecraft:stone_bricks",
                "minecraft:white_wool", "minecraft:spruce_trapdoor[facing=north,half=bottom,open=true]"), b);
        String[] names = {null, "oak_leaves", "stone_bricks", "white_wool", "spruce_trapdoor"};
        assertThat(String.join("\n", BuildReview.masses(grid, names, new boolean[b.length])))
                .contains("leaves in walls: 10 leaf blocks").contains("stacked leaves:").contains("hanging wool: 6")
                .contains("trapdoor clumps: 9");
    }

    @Test
    void aHouseInARegionThatIsMostlyLandIsStillJudged() {
        // Seven layers of natural stone under a 12x12 bricks house: 92% of the blocks are land.
        Region r = Region.of("world", 0, 0, 0, 29, 16, 29);
        int[] b = new int[Math.toIntExact(r.volume())];
        for (int z = 0; z <= 29; z++) {
            for (int x = 0; x <= 29; x++) {
                for (int y = 0; y <= 6; y++) {
                    b[r.index(x, y, z)] = 1;
                }
                boolean in = x >= 9 && x <= 20 && z >= 9 && z <= 20;
                for (int y = 7; y <= 15 && in; y++) {
                    b[r.index(x, y, z)] = y == 15 || x == 9 || x == 20 || z == 9 || z == 20 ? 2 : 0;
                }
            }
        }
        String review = ReviewFixtures.review(new BlockGrid(r, List.of("minecraft:air", "minecraft:stone",
                "minecraft:bricks"), b));
        assertThat(review).doesNotContain("mostly land").contains("type: bricks 100%");
    }

    @Test
    void aTownSizedReviewJudgesEachBuildingOnItsOwn() {
        // A 60x60 grass town with three plain 6x6 bricks huts and a lone 5-tall log (a tree trunk, not a building).
        Region r = Region.of("world", 0, 0, 0, 59, 10, 59);
        int[] b = new int[Math.toIntExact(r.volume())];
        for (int z = 0; z <= 59; z++) {
            for (int x = 0; x <= 59; x++) {
                b[r.index(x, 0, z)] = 1;
                for (int[] hut : new int[][] {{5, 5}, {40, 40}, {5, 40}}) {
                    boolean in = x >= hut[0] && x < hut[0] + 6 && z >= hut[1] && z < hut[1] + 6;
                    boolean shell = x == hut[0] || x == hut[0] + 5 || z == hut[1] || z == hut[1] + 5;
                    for (int y = 1; y <= 7 && in; y++) {
                        b[r.index(x, y, z)] = shell || y == 7 ? 2 : 0;
                    }
                }
            }
        }
        for (int y = 1; y <= 5; y++) {
            b[r.index(25, y, 30)] = 3;
        }
        BlockGrid grid = new BlockGrid(r, List.of("minecraft:air", "minecraft:grass_block", "minecraft:bricks",
                "minecraft:oak_log[axis=y]"), b);
        assertThat(ReviewFixtures.review(grid)).contains("fix first: 1) buildings failing: 3 of 3 fail on their own "
                + "(world 4,0,4 11,10,11: ")
                .contains("dark streets: 100% of the open ground within 4 blocks of the buildings")
                .contains("look-alike buildings: 3 buildings share one footprint, height and main materials (bricks");
    }

    @Test
    void aBareBaseSaysWhereItRunsAndWhatToTry() {
        // Run 34 rebuilt whole houses after "bare base" and never touched the line itself (ADR 0112).
        assertThat(ReviewFixtures.review(box("bricks"))).contains("The bare line runs x 1..9, z 1..9 at y 65..65; "
                + "for example trim 1,65,1 9,66,9 <a stair or slab of your palette> at=base, then decorate "
                + "0,65,0 10,66,10 <your plants> on=ground");
    }

    @Test
    void anEmptyRegionSaysSo() {
        BlockGrid air = TextGrid.parse("legend: #=stone\ny=0\n...\n...", "world", new BlockPos(0, 0, 0));
        assertThat(ReviewFixtures.review(air)).isEqualTo("review: nothing built above the ground");
    }

    @Test
    void groundCoverAloneIsLandNotABuild() {
        StringBuilder text = new StringBuilder("legend: g=grass_block s=short_grass p=poppy\ny=0\n");
        text.append("ggggggggggg\n".repeat(11)).append("y=1\n");
        for (int z = 0; z < 11; z++) {
            text.append(z % 3 == 0 ? "sspsssspsss\n" : "s.s.s.s.s.s\n");
        }
        String review = ReviewFixtures.review(TextGrid.parse(text.toString(), "world", new BlockPos(0, 64, 0)));
        assertThat(review).startsWith("review: only plants above the ground").doesNotContain("flat roofs")
                .doesNotContain("no lights").doesNotContain("block types");
        assertThat(BuildReview.groundCover("mossy_stone_bricks")).isFalse();
        assertThat(BuildReview.groundCover("oak_leaves")).isFalse();
        assertThat(BuildReview.groundCover("moss_block")).isFalse();
        assertThat(BuildReview.groundCover("oak_sapling")).isTrue();
    }
}
