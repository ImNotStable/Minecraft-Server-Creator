package io.github.imnotstable.msc.core;

import org.junit.jupiter.api.Timeout;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.core.building.BuildScript;
import io.github.imnotstable.msc.protocol.op.Ops;
import io.github.imnotstable.msc.protocol.world.BlockPos;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BuildToolsTest {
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

    /** A stop no longer reports edits a later structure_save held whole (#59); later or partly outside ones stay. */
    @Test
    void editsInsideALaterStructureSaveAreNotReportedAsLost() throws Exception {
        var world = new io.github.imnotstable.msc.core.world.WorldService(h.core.hub());
        var run = world.run();
        var inside = edit(world, run, "e1", 2, 2);
        var partly = edit(world, run, "e2", 8, 12);
        assertThat(world.applied().ids()).containsExactly(inside, partly);

        world.markSaved(io.github.imnotstable.msc.protocol.world.Region.of("world", 0, 0, 0, 10, 10, 10));
        assertThat(world.applied().ids()).containsExactly(partly);

        var later = edit(world, run, "e3", 3, 3);
        assertThat(world.applied().ids()).containsExactly(partly, later);
        world.markSaved(io.github.imnotstable.msc.protocol.world.Region.of("world", 0, 0, 0, 20, 10, 10));
        assertThat(world.applied()).isNull();
    }

    private static String edit(io.github.imnotstable.msc.core.world.WorldService world,
                               io.github.imnotstable.msc.core.world.WorldService.Run run, String agentEdit, int x1, int x2) {
        var box = io.github.imnotstable.msc.protocol.world.Region.of("world", x1, 1, 1, x2, 1, 1);
        var cells = new java.util.BitSet();
        cells.set(0, x2 - x1 + 1);
        return world.remember(List.of(agentEdit), new io.github.imnotstable.msc.core.world.Footprint(box, cells), run);
    }

    @Test
    void batchIsOneEditWithOneUndo() {
        String out = h.ok("build_batch", "steps", """
                # a room, a pillar and a door
                fill 0,64,0 4,67,4 stone_bricks hollow
                set 2,65,0 oak_door[facing=north,half=lower,hinge=left,open=false]
                set 2,66,0 oak_door[facing=north,half=upper,hinge=left,open=false]
                cylinder 10,64,10 r=1 h=3 oak_log[axis=y]
                """);
        assertThat(out).startsWith("edit e1: ").contains("region world 0,64,0 11,67,11").contains("stone_bricks 80");
        assertThat(h.agent.get(0, 64, 0)).isEqualTo("minecraft:stone_bricks");
        assertThat(h.agent.get(2, 65, 2)).isEqualTo("minecraft:air");
        assertThat(h.agent.get(2, 65, 0)).isEqualTo("minecraft:oak_door[facing=north,half=lower,hinge=left,open=false]");
        assertThat(h.agent.get(10, 66, 11)).isEqualTo("minecraft:oak_log[axis=y]");
        assertThat(h.ok("build_undo")).startsWith("undid e1");
        assertThat(h.agent.get(0, 64, 0)).isEqualTo("minecraft:air");
        assertThat(h.agent.get(2, 65, 0)).isEqualTo("minecraft:air");
        assertThat(h.ok("build_batch", "steps", "terrain 30,64,30 39,70,39 stone seed=1")).contains("terrain: land tops");
    }

    /**
     * ADR 0042: a block may carry block entity data; world_slice data=true shows it, and a slice pasted into a
     * structure step, a copy and a saved schematic all keep it.
     */
    @Test
    void blockEntityDataIsPlacedShownCopiedAndSaved() {
        String chest = "chest[facing=north]{Items:[{Slot:0b, id:\"minecraft:diamond\", count:3}], x:9}";
        assertThat(h.ok("build_batch", "steps", "set 0,64,0 " + chest + "\nset 1,64,0 chest[facing=north]"))
                .contains("blocks changed").doesNotContain("blocks:");
        String stored = "minecraft:chest[facing=north]{Items:[{Slot:0b,id:\"minecraft:diamond\",count:3}]}";
        assertThat(h.agent.get(0, 64, 0)).as("one spelling, without the position").isEqualTo(stored);

        String slice = h.ok("world_slice", "region", "0,64,0 1,64,0", "data", true, "states", true);
        assertThat(slice).endsWith("\ndata 0,64,0 {Items:[{Slot:0b,id:\"minecraft:diamond\",count:3}]}");
        assertThat(h.ok("world_slice", "region", "0,64,0 1,64,0")).doesNotContain("data");

        h.ok("build_batch", "steps", "structure 10,64,0 rotate=180\n" + slice + "\nend");
        assertThat(h.agent.get(11, 64, 0)).isEqualTo(stored.replace("north", "south"));
        h.ok("build_batch", "steps", "copy 0,64,0 1,64,0 to=20,64,0");
        assertThat(h.agent.get(20, 64, 0)).isEqualTo(stored);

        h.ok("structure_save", "region", "0,64,0 1,64,0", "file", "chests.schem");
        h.ok("build_batch", "steps", "structure 30,64,0 file=chests.schem");
        assertThat(h.agent.get(30, 64, 0)).isEqualTo(stored);
        assertThat(h.error("build_batch", "steps", "set 0,64,0 chest{Items:[}"))
                .contains("line 1").contains("bad SNBT");
    }

    /** ADR 0082: entities are summoned after the blocks, tagged, and build_undo removes them. */
    @Test
    void entitiesRunAfterTheBlocksAndUndoRemovesThem() {
        String out = h.ok("build_batch", "steps", "set 0,64,0 stone\nentity 0,65,0 cow still=true");
        assertThat(out).startsWith("edit e1: ").contains("1 of 1 command ran").contains("build_undo removes them");
        String summon = h.agent.commands.stream().filter(c -> c.contains(" summon ")).findFirst().orElseThrow();
        String tag = summon.replaceAll(".*\"msc_build\",\"([^\"]+)\".*", "$1");
        assertThat(h.ok("build_undo")).startsWith("undid e1");
        assertThat(h.agent.commands).contains("kill @e[tag=" + tag + "]");
        assertThat(h.ok("build_batch", "steps", "entity 0,65,0 cow")).startsWith("edit e2: no blocks");
    }

    @Test
    void badBlockNamesStopTheWholeBatchAndAreAllListed() {
        String err = h.error("build_batch", "steps", """
                fill 0,64,0 2,64,2 stone
                set 1,65,1 no_such_lamp
                disc 0,70,0 r=2 grass_block:5,no_such_moss:1
                """);
        assertThat(err).contains("nothing placed").contains("2 blocks are not valid")
                .contains("unknown block no_such_lamp").contains("unknown block no_such_moss");
        assertThat(h.agent.get(0, 64, 0)).isEqualTo("minecraft:air");
    }

    @Test
    void dryRunPlacesNothing() {
        String out = h.ok("build_batch", "steps", "disc 0,63,0 r=2 grass_block", "dryRun", true);
        assertThat(out).isEqualTo("dry run, nothing placed: 21 blocks in world -2,63,-2 2,63,2 size 5x1x5\n"
                + "blocks: grass_block 21\nblock names: all valid");
        assertThat(h.agent.get(0, 63, 0)).isEqualTo("minecraft:stone");
        assertThat(h.error("build_batch", "steps", "disc 0,63,0 r=2 no_such_grass", "dryRun", true))
                .contains("unknown block no_such_grass");
    }

    @Test
    void dryRunReportsAnEmptyDecorateStepOnItsOwnLine() {
        String out = h.ok("build_batch", "steps", """
                fill 0,64,0 9,64,9 stone_bricks
                decorate 0,64,0 9,64,9 lantern[hanging=false] on=top spacing=6
                """, "dryRun", true);
        assertThat(out.lines()).contains("step 2 decorate placed nothing: no top surface in its box "
                + "(on=top needs the air above a block inside the box; raise the box top)");
        assertThat(out).doesNotContain("would touch detail blocks");
    }

    @Test
    void editReportsAnEmptyReplaceStepOnItsOwnLine() {
        String out = h.ok("build_batch", "steps", """
                fill 0,64,0 9,64,9 stone_bricks
                fill 0,64,0 9,64,9 oak_planks replace=glass
                """);
        assertThat(out).startsWith("edit e1: 100 blocks changed").doesNotContain("Limit it with replace=");
        assertThat(out.lines()).contains("step 2 fill placed nothing: replace= matched no block in its box");
    }

    @Test
    void batchWithNoPlacementsStillNamesTheEmptyStep() {
        String steps = "fill 0,64,0 9,64,9 oak_planks replace=glass";
        for (boolean dryRun : List.of(true, false)) {
            String out = h.ok("build_batch", "steps", steps, "dryRun", dryRun);
            assertThat(out).startsWith("nothing to place:").endsWith(
                    "\nstep 1 fill placed nothing: replace= matched no block in its box");
        }
    }

    @Test
    void editListsEmptyStepsBeforeFittingsWarnings() {
        String out = h.ok("build_batch", "steps", """
                fill 0,64,0 9,64,9 stone_bricks
                fill 0,65,0 9,65,9 candle
                weather 0,64,0 9,66,9 amount=0 break=100
                fill 0,64,0 9,64,9 oak_planks replace=glass
                set 10,64,0 stone
                """);
        assertThat(out).contains("\nstep 4 fill placed nothing: replace= matched no block in its box"
                + "\nstep 3 weather: removed ", ". Limit it with replace=<the materials to age>; build_undo edit="
                + out.substring(5, out.indexOf(':')) + " undoes it.");
    }

    @Test
    void errorsNameTheLine() {
        assertThat(h.error("build_batch", "steps", "fill 0,64,0 1,64,1 stone\ncylinder 0,64,0 h=3 stone"))
                .isEqualTo("error: line 2 (cylinder 0,64,0 h=3 stone): cylinder needs r=N");
        assertThat(h.error("build_batch", "steps", "spiral 0,64,0 stone")).contains("unknown step \"spiral\"");
        assertThat(h.error("build_batch", "steps", "disc 0,64,0 r=3 stone dirt")).contains("did not understand \"dirt\"");
        assertThat(h.error("build_batch", "steps", "line 0,64,0 9,64,0 stone colour=red")).contains("line does not take colour=");
        assertThat(h.error("build_batch", "steps", "structure 0,64,0\nlegend: #=stone\ny=0\n#")).contains("no closing \"end\"");
        assertThat(h.error("build_batch", "steps", "bands 0,63,0 99999999999=sand"))
                .isEqualTo("error: line 1 (bands 0,63,0 99999999999=sand): band radius 99999999999 is above 1024");
        assertThat(h.error("build_batch", "steps", "bands 0,63,0 5=sand 999999999999999999999999=water"))
                .contains("line 1 (").contains("is above 1024");
    }

    @Test
    void refusedChanceNamesItsStepsAndSuggestsABlockMixForFill() {
        assertThat(h.error("build_batch", "steps", """
                fill 0,64,0 1,64,1 stone
                fill -13,-61,-13 13,-61,13 cracked_deepslate_tiles replace=deepslate_tiles chance=15
                """))
                .startsWith("error: line 2 (")
                .contains("fill does not take chance= (scatter, decorate, flora and paint take it)")
                .endsWith("for a share of blocks, give a mix: B like deepslate_tiles:85,cracked_deepslate_tiles:15");
        assertThat(h.agent.get(0, 64, 0)).isEqualTo("minecraft:air");
    }

    @Test
    void refusedChanceOnSetSuggestsAMixWithFill() {
        assertThat(h.error("build_batch", "steps", "set 0,64,0 stone chance=15"))
                .contains("set does not take chance= (scatter, decorate, flora and paint take it)")
                .endsWith("give a mix with fill: B like deepslate_tiles:85,cracked_deepslate_tiles:15");
    }

    @Test
    void refusedOptionNamesOtherStepsThatReadIt() {
        assertThat(h.error("build_batch", "steps", "fill 0,64,0 1,64,1 stone slope=10"))
                .endsWith("fill does not take slope= (paint and river take it)");
        assertThat(h.error("build_batch", "steps", "fill 0,64,0 1,64,1 stone chancee=15"))
                .endsWith("fill does not take chancee=");
    }

    /** A minimal valid step per verb; %s is where the option under test goes. */
    private static final Map<String, String> MINIMAL_STEPS = Map.ofEntries(
            Map.entry("fill", "fill 0,64,0 1,64,1 stone %s"),
            Map.entry("cylinder", "cylinder 0,64,0 r=2 h=2 stone %s"),
            Map.entry("ring", "ring 0,64,0 r=2 stone %s"),
            Map.entry("disc", "disc 0,64,0 r=2 stone %s"),
            Map.entry("sphere", "sphere 0,64,0 r=2 stone %s"),
            Map.entry("dome", "dome 0,64,0 r=2 stone %s"),
            Map.entry("line", "line 0,64,0 5,64,0 stone %s"),
            Map.entry("helix", "helix 0,64,0 r=2 h=4 stone %s"),
            Map.entry("bands", "bands 0,64,0 30=stone %s"),
            Map.entry("terrain", "terrain 0,64,0 8,64,8 stone %s"),
            Map.entry("path", "path 0,64,0 8,64,0 stone %s"),
            Map.entry("scatter", "scatter 0,64,0 8,64,8 stone %s"),
            Map.entry("trim", "trim 0,64,0 8,64,8 stone at=top %s"),
            Map.entry("decorate", "decorate 0,64,0 8,64,8 stone %s"),
            Map.entry("flora", "flora 0,64,0 8,64,8 grass_block %s"),
            Map.entry("smooth", "smooth 0,64,0 4,64,4 %s"),
            Map.entry("erode", "erode 0,64,0 4,64,4 %s"),
            Map.entry("blend", "blend 0,64,0 4,64,4 %s"),
            Map.entry("paint", "paint 0,64,0 4,64,4 stone %s"),
            Map.entry("river", "river 0,20,10 60,8,10 bed=gravel %s"),
            Map.entry("tunnel", "tunnel 0,64,0 8,64,0 %s"),
            Map.entry("cave", "cave 0,0,0 40,40,40 %s"),
            Map.entry("sign", "sign 0,1,0 oak_sign[rotation=0] %s"),
            Map.entry("banner", "banner 0,1,0 white_banner[rotation=0] patterns=stripe_top:white %s"),
            Map.entry("head", "head 0,1,0 player_head[rotation=0] player=Notch %s"),
            Map.entry("book", "book 0,1,0 lectern[facing=north,has_book=true] pages=a %s"),
            Map.entry("container", "container 0,1,0 chest[facing=north] items=bread:2 %s"),
            Map.entry("entity", "entity 0,65,0 cow %s"),
            Map.entry("frame", "frame 0,1,0 item=stone facing=north %s"),
            Map.entry("stand", "stand 0,1,0 %s"),
            Map.entry("biome", "biome 0,0,0 63,31,31 plains %s"),
            Map.entry("light", "light 0,1,0 4,4,4 glowstone %s"),
            Map.entry("image", "image 0,64,0 file=tmp.png w=2 %s"),
            Map.entry("weather", "weather 0,64,0 8,64,8 %s"),
            Map.entry("structure", "structure 0,64,0 %s\nlegend: #=stone\ny=0\n#\nend"),
            Map.entry("copy", "copy 0,64,0 1,64,0 to=5,64,5 %s"));

    /** The hint table must not promise an option its step refuses (a wrong hint costs a second refusal). */
    @Test
    void everyListedStepOptionIsAcceptedByItsStep() throws Exception {
        BufferedImage img = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);
        ImageIO.write(img, "png", workspace.resolve("tmp.png").toFile());
        List<String> wrong = new ArrayList<>();
        for (Map.Entry<String, List<String>> e : BuildScript.stepOptions()) {
            String template = MINIMAL_STEPS.get(e.getKey());
            assertThat(template).as("minimal step for " + e.getKey()).isNotNull();
            String control = h.call("build_batch", "steps", template.formatted("zzz=1")).text();
            if (!control.contains(e.getKey() + " does not take zzz=")) {
                wrong.add("MINIMAL STEP " + e.getKey() + ": " + control);
                continue;
            }
            for (String key : e.getValue()) {
                // grade= only reads on a gradient block, so give the step one.
                String step = key.equals("grade") ? template.replace(" stone", " stone>glass").replace(" grass_block", " grass_block>stone")
                        .replace(" glowstone", " glowstone>stone") : template;
                if (h.call("build_batch", "steps", step.formatted(key + "=1")).text()
                        .contains(e.getKey() + " does not take " + key + "=")) {
                    wrong.add(e.getKey() + " " + key);
                }
            }
        }
        assertThat(wrong).as("table options their step refuses").isEmpty();
    }

    @Test
    void replaceOnlyTouchesMatchingBlocks() {
        h.ok("build_batch", "steps", "set 0,64,0 glass");
        String out = h.ok("build_batch", "steps", "disc 0,64,0 r=1 sand replace=air");
        assertThat(out).contains("8 blocks changed");
        assertThat(h.agent.get(0, 64, 0)).isEqualTo("minecraft:glass");
        assertThat(h.agent.get(1, 64, 0)).isEqualTo("minecraft:sand");
    }

    @Test
    void undoSkipsPartsTheAgentNoLongerKeeps() {
        // Over 1,048,576 blocks: two agent parts, x 0..127 and x 128.
        h.ok("build_batch", "steps", "fill 0,64,0 128,127,127 glass");
        h.agent.forgetOldestEdit();
        assertThat(h.ok("build_undo", "edit", "e1"))
                .isEqualTo("undid e1 partly: 8192 blocks restored, 1 of 2 parts no longer kept by the server"
                        + " (it keeps the last 8,388,608 changed blocks)");
        assertThat(h.agent.get(128, 64, 0)).isEqualTo("minecraft:air");
        assertThat(h.agent.get(0, 64, 0)).isEqualTo("minecraft:glass");
        assertThat(h.error("build_undo", "edit", "e1")).contains("unknown edit e1");
    }

    @Test
    void undoKeepsTheRestAfterAFailedPart() {
        h.ok("build_batch", "steps", "fill 0,64,0 128,127,127 glass");
        h.ok("build_batch", "steps", "set 0,200,0 stone");
        h.agent.failUndo(0);
        assertThat(h.error("build_undo", "edit", "e1")).contains("timed out");
        h.agent.failUndo(1);
        assertThat(h.error("build_undo", "edit", "e1")).isEqualTo("error: undo of e1 stopped after 8192 blocks restored:"
                + " timed out; build_undo edit=e1 again undoes the rest");
        assertThat(h.agent.get(128, 64, 0)).isEqualTo("minecraft:air");
        assertThat(h.agent.get(0, 64, 0)).isEqualTo("minecraft:glass");
        assertThat(h.ok("build_undo", "edit", "e1")).isEqualTo("undid e1: 1048576 blocks restored");
        assertThat(h.agent.get(0, 64, 0)).isEqualTo("minecraft:air");
        assertThat(h.agent.get(128, 64, 0)).isEqualTo("minecraft:air");
    }

    @Test
    void replaceAlsoLimitsSetStructureAndCopy() {
        h.ok("build_batch", "steps", "set 0,64,0 glass\nset 1,64,0 glass");
        h.ok("build_batch", "steps", "set 0,64,0 torch replace=air\nset 0,65,0 torch replace=air");
        assertThat(h.agent.get(0, 64, 0)).isEqualTo("minecraft:glass");
        assertThat(h.agent.get(0, 65, 0)).isEqualTo("minecraft:torch");

        h.ok("build_batch", "steps", "structure 0,64,0 replace=air\nlegend: #=stone\ny=0\n###\nend");
        assertThat(h.agent.get(0, 64, 0)).isEqualTo("minecraft:glass");
        assertThat(h.agent.get(2, 64, 0)).isEqualTo("minecraft:stone");

        h.ok("build_batch", "steps", "copy 0,64,0 2,64,0 to=0,64,0 replace=stone");
        h.ok("build_batch", "steps", "set 1,64,5 sand\ncopy 0,64,0 2,64,0 to=0,64,5 replace=air");
        assertThat(h.agent.get(0, 64, 5)).isEqualTo("minecraft:glass");
        assertThat(h.agent.get(1, 64, 5)).isEqualTo("minecraft:sand");
        assertThat(h.agent.get(2, 64, 5)).isEqualTo("minecraft:stone");
    }

    @Test
    void stampRepeatsAndTurnsToFaceACentre() throws Exception {
        String tower = "legend: #=stone d=oak_stairs[facing=north,half=bottom]\ny=0\n#d#\n###\nend";
        String out = h.ok("build_batch", "steps",
                "structure 0,64,-10 10,64,0 0,64,10 -10,64,0 face=0,0 anchor=center\n" + tower);
        assertThat(out).startsWith("edit e1: 24 blocks changed");
        // The stair row (north side) of each copy points at the centre.
        assertThat(h.agent.get(0, 64, 9)).isEqualTo("minecraft:oak_stairs[facing=north,half=bottom]");
        assertThat(h.agent.get(0, 64, 10)).isEqualTo("minecraft:stone");
        assertThat(h.agent.get(0, 64, -10)).isEqualTo("minecraft:oak_stairs[facing=south,half=bottom]");
        assertThat(h.agent.get(0, 64, -11)).isEqualTo("minecraft:stone");
        assertThat(h.agent.get(9, 64, 0)).isEqualTo("minecraft:oak_stairs[facing=west,half=bottom]");
        assertThat(h.agent.get(-10, 64, 0)).isEqualTo("minecraft:oak_stairs[facing=east,half=bottom]");

        Files.writeString(workspace.resolve("post.txt"), "legend: #=oak_fence\ny=0\n#\ny=1\n#");
        h.ok("build_batch", "steps", "structure 0,70,0 repeat=5 step=4,0,0 file=post.txt");
        for (int i = 0; i < 5; i++) {
            assertThat(h.agent.get(4 * i, 71, 0)).isEqualTo("minecraft:oak_fence");
        }
        assertThat(h.agent.get(2, 70, 0)).isEqualTo("minecraft:air");
        assertThat(h.error("build_batch", "steps", "structure 0,64,0 repeat=3\n" + tower)).contains("step=");
        assertThat(h.error("build_batch", "steps", "structure 0,64,0 file=missing.txt")).contains("no file");
    }

    @Test
    void bigBuildsAreSplitButUndoneAsOne() {
        // The box spans more than one protocol call; only the two parts holding blocks are written.
        String out = h.ok("build_batch", "steps", "set 0,64,0 stone\nset 200,90,200 andesite");
        assertThat(out).startsWith("edit e1: 2 blocks changed");
        assertThat(h.agent.writes).hasSize(3);
        h.ok("build_undo", "edit", "e1");
        assertThat(h.agent.get(0, 64, 0)).isEqualTo("minecraft:air");
        assertThat(h.agent.get(200, 90, 200)).isEqualTo("minecraft:air");
        assertThat(h.error("build_batch", "steps", "fill 0,0,0 2000,10,2000 stone")).contains("Split it");
    }

    @Test
    void aPartThatTimesOutMidWayIsUndoneWithTheRest() {
        // Writes: the name check, the first part, then the second part, which times out after one block (#275).
        h.agent.timeOutWrite(2);
        String err = h.error("build_batch", "steps", "set 0,64,0 stone\nfill 200,90,200 201,90,201 andesite");
        // The agent's own undo id means nothing to build_undo, and the blocks are undone already (#292).
        assertThat(err).isEqualTo("error: agent answered timeout: main thread did not finish within 120s");
        assertThat(h.agent.writes).hasSize(3);
        assertThat(h.agent.get(0, 64, 0)).isEqualTo("minecraft:air");
        assertThat(h.agent.get(200, 90, 200)).isEqualTo("minecraft:air");
        assertThat(h.agent.blocks.values()).allMatch("minecraft:air"::equals);
    }

    @Test
    void aFailedCleanUpLeavesABuildUndoIdForWhatStayed() {
        // The second part times out after one block, then undoing that partial edit fails too (#292).
        h.agent.timeOutWrite(2);
        h.agent.failUndo(0);
        String err = h.error("build_batch", "steps", "set 0,64,0 stone\nfill 200,90,200 201,90,201 andesite");
        assertThat(err).isEqualTo("error: agent answered timeout: main thread did not finish within 120s;"
                + " undoing it failed (timed out), build_undo edit=e1 removes the rest");
        assertThat(h.agent.get(0, 64, 0)).isEqualTo("minecraft:air");
        assertThat(h.agent.get(200, 90, 200)).isEqualTo("minecraft:andesite");
        assertThat(h.ok("build_undo", "edit", "e1")).isEqualTo("undid e1: 1 blocks restored");
        assertThat(h.agent.blocks.values()).allMatch("minecraft:air"::equals);
    }

    /** The one answer of a build (or the undo of e1) over world 0,64,0 200,90,200 cut off by its server stopping. */
    private static String cutOff(String what) {
        return "error: " + what + " was cut off by the server stopping: world 0,64,0 200,90,200 may be partly changed, "
                + "by an amount that depends on what the server saved. world_summary there shows what stayed; then "
                + "build_undo backup= rolls the world back if a backup exists, or a build_batch over it sets the "
                + "blocks you want";
    }

    private static final String TWO_PARTS = "set 0,64,0 stone\nset 200,90,200 andesite";

    /**
     * #701, #702, #708: a build cut off by a server restart undoes nothing on the new server, which never had its parts
     * (and numbers its own edits from the start again), and names no id, which would be gone by the next call. The
     * part in flight may be half written, and what stays is what the server saved, so wherever it stops (in the first
     * part, between parts, in the last part) the answer is the same: the box may be partly changed, by an unknown
     * amount, and the way to look and back. Never a count, and never the transport's exception.
     */
    @Test
    void aBuildCutOffAnywhereGivesOneAnswerAndSendsTheNewServerNothing() throws Exception {
        List<Object> undos = new java.util.concurrent.CopyOnWriteArrayList<>();
        Runnable drop = () -> {
            throw new IllegalStateException("the server stopped before this part");
        };
        Runnable half = () -> {
            synchronized (h.agent) {
                h.agent.blocks.put(new BlockPos(200, 90, 200), "minecraft:dirt");
            }
            throw new IllegalStateException("the server stopped in this part");
        };
        // Before any part, in the first part (applied, never answered), between the parts, half-way through the last.
        for (var stop : List.of(Map.entry(1, drop), Map.entry(1, (Runnable) () -> { }), Map.entry(2, drop),
                Map.entry(2, half))) {
            String err = stoppedDuring(stop.getKey(), undos, stop.getValue(), () -> h.error("build_batch", "steps",
                    TWO_PARTS));
            assertThat(err).as("cut off at change %d", stop.getKey()).isEqualTo(cutOff("the build"));
            assertThat(h.error("build_undo")).contains("nothing to undo");
        }
        assertThat(undos).isEmpty();
        assertThat(h.agent.get(0, 64, 0)).isEqualTo("minecraft:stone");
        assertThat(h.agent.get(200, 90, 200)).isEqualTo("minecraft:dirt");
    }

    /** #701, #708: an undo cut off by a server restart gives the same answer, not its id: it is gone by the next call. */
    @Test
    void anUndoCutOffAnywhereGivesTheSameAnswerNotItsId() throws Exception {
        for (int nth = 1; nth <= 2; nth++) {
            String id = h.ok("build_batch", "steps", TWO_PARTS).substring(5, 7);
            String err = stoppedDuring(nth, new ArrayList<>(), () -> { }, () -> h.error("build_undo", "edit", id));
            assertThat(err).isEqualTo(cutOff("the undo of " + id));
            assertThat(h.error("build_undo", "edit", id)).contains("unknown edit " + id);
        }
    }

    /**
     * Send {@code call}, hold it at the agent at its {@code nth} write that places blocks or undo, restart the server
     * while it is held, then let it go, running {@code atStop} first where the agent would apply it (throw to apply
     * nothing): the call's answer. {@code undos} gets every undo the agent is sent.
     */
    private String stoppedDuring(int nth, List<Object> undos, Runnable atStop, Callable<String> call) throws Exception {
        CountDownLatch reached = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        CountDownLatch stopped = new CountDownLatch(1);
        AtomicInteger changes = new AtomicInteger();
        h.agent.beforeChange = p -> {
            if (p instanceof Ops.UndoParams) {
                undos.add(p);
            }
            boolean changing = p instanceof Ops.UndoParams
                    || p instanceof Ops.WriteParams w && Arrays.stream(w.grid().blocks()).anyMatch(b -> b >= 0);
            if (changing && changes.incrementAndGet() == nth) {
                reached.countDown();
                try {
                    release.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                try {
                    atStop.run();
                } finally {
                    stopped.countDown();
                }
            }
        };
        try (var calls = Executors.newVirtualThreadPerTaskExecutor()) {
            var answer = calls.submit(call);
            assertThat(reached.await(30, TimeUnit.SECONDS)).as("the call reached the agent").isTrue();
            h.stopServer(true);
            release.countDown();
            String text = answer.get(30, TimeUnit.SECONDS);
            assertThat(stopped.await(30, TimeUnit.SECONDS)).as("the agent let the change go").isTrue();
            return text;
        } finally {
            h.agent.beforeChange = p -> { };
        }
    }

    @Test
    @Timeout(10)
    void coordinatesAtTheIntLimitAreRefusedInsteadOfLoopingForever() {
        assertThat(h.error("build_batch", "steps", "fill 2147483647,64,0 2147483647,64,0 stone"))
                .contains("x=2147483647 is outside the world");
        assertThat(h.error("build_batch", "steps", "set 29999999,64,0 stone repeat=2 step=2,0,0"))
                .contains("x=30000001 is outside the world");
        assertThat(h.error("build_batch", "steps", "structure 29999999,64,0 repeat=2 step=2,0,0\nlegend: #=stone\n#\nend"))
                .contains("x=30000001 is outside the world");
    }
}
