package io.github.imnotstable.msc.core.world;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.protocol.op.Ops;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.GZIPInputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PerfReviewTest {

    @Test
    void readsTickQueryAndFlagsSlowOrSpikyTicks() {
        // The 26.3 en_us text of tick query.
        List<String> out = List.of("Target tick rate: 20.0 per second.", "Average time per tick: 62.4ms (Target: 50.0ms)",
                "Percentiles: P50: 60.1ms P95: 80.2ms P99: 95.0ms. Sample: 100");
        PerfReview.Tick t = PerfReview.tick(out);
        assertThat(t).isEqualTo(new PerfReview.Tick(62.4, 80.2));
        assertThat(PerfReview.mspt(t)).singleElement().asString().contains("62.4 ms", "50 ms budget");
        assertThat(PerfReview.mspt(new PerfReview.Tick(20, 70))).singleElement().asString().contains("P95", "spikes");
        assertThat(PerfReview.mspt(new PerfReview.Tick(20, 30))).isEmpty();
        assertThat(PerfReview.tick(List.of("Unknown command"))).isNull();
    }

    @Test
    void namesTheWorstEntityChunkWithItsCommonestTypeAndAClearCommand() {
        List<Ops.EntityInfo> listed = new ArrayList<>();
        for (int i = 0; i < 60; i++) {
            listed.add(entity("minecraft:zombie", 50.5, -20.5)); // chunk 3,-2
        }
        listed.add(entity("minecraft:cow", 50, -20));
        listed.add(entity("minecraft:cow", 500, 500));
        String overworld = "minecraft:overworld";
        assertThat(PerfReview.entities(listed, 62, "world", overworld)).singleElement().asString()
                .contains("61 entities in chunk at x 48 z -32 of world", "zombie (60)",
                        "\"kill @e[type=minecraft:zombie,x=48,z=-32,y=-64,dy=383,dx=15,dz=15]")
                .doesNotContain("counted");
        assertThat(PerfReview.entities(listed, 2000, "world", overworld)).singleElement().asString()
                .contains("first 62 of 2000 counted");
        assertThat(PerfReview.entities(listed.subList(60, 62), 2, "world", overworld)).isEmpty();
        assertThat(PerfReview.entities(listed, 62, "world_nether", "minecraft:the_nether")).singleElement().asString()
                .contains("of world_nether", "\"execute in minecraft:the_nether run kill @e[type=minecraft:zombie,"
                        + "x=48,z=-32,y=0,dy=255,dx=15,dz=15]");
        assertThat(PerfReview.items(PerfReview.ITEM_ENTITIES, "world", overworld)).isEmpty();
        assertThat(PerfReview.items(450, "world", overworld)).singleElement().asString()
                .contains("450 item entities on the ground in world", "\"kill @e[type=item]");
        assertThat(PerfReview.items(450, "world_the_end", "minecraft:the_end")).singleElement().asString()
                .contains("in world_the_end", "\"execute in minecraft:the_end run kill @e[type=item]");
    }

    @Test
    void mapsWorldNamesToDimensionsWithTheirHeights() {
        assertThat(PerfReview.dimension("world", "world")).isEqualTo("minecraft:overworld");
        assertThat(PerfReview.dimension("world_nether", "world")).isEqualTo("minecraft:the_nether");
        assertThat(PerfReview.dimension("world_the_end", "world")).isEqualTo("minecraft:the_end");
        assertThat(PerfReview.dimension("mygame:arena", "world")).isEqualTo("mygame:arena");
        assertThat(PerfReview.dimension("Lobby", "world")).isEqualTo("minecraft:lobby");
        assertThat(PerfReview.heightBox("mygame:arena")).isEqualTo("y=-2032,dy=4063");
        List<Ops.EntityInfo> farm = new ArrayList<>();
        for (int i = 0; i < 51; i++) {
            farm.add(entity("minecraft:cow", 1, 1));
        }
        assertThat(PerfReview.entities(farm, 51, "lobby", PerfReview.dimension("lobby", "world"))).singleElement()
                .asString().contains("\"execute in minecraft:lobby run kill @e[type=minecraft:cow,x=0,z=0,"
                        + "y=-2032,dy=4063,dx=15,dz=15]");
        assertThat(PerfReview.summary(0, 0, List.of("w", "a", "b", "c", "d", "e", "f")))
                .endsWith("in w, a, b, c, d and 2 more");
        assertThat(PerfReview.summary(70, 3, List.of("world", "world_nether")))
                .isEqualTo("70 entities and 3 items in loaded chunks within 1024 blocks of 0,0 in world, world_nether");
    }

    @Test
    void readsBlockEntitiesAndAlwaysActiveCommandBlocksFromRegionFiles(@TempDir Path dir) throws IOException {
        List<Object> hoppers = new ArrayList<>();
        for (int i = 0; i < 101; i++) {
            hoppers.add(blockEntity("minecraft:hopper", 16 + i % 16, 64 + i / 16, 32, false));
        }
        byte[] gzip = nbt(Map.of("xPos", 1, "zPos", 2, "block_entities", hoppers));
        byte[] zlib = deflate(gunzip(nbt(Map.of("xPos", 0, "zPos", 0, "block_entities", List.of(
                blockEntity("minecraft:repeating_command_block", 3, 70, 4, true),
                blockEntity("minecraft:repeating_command_block", 5, 70, 4, false),
                blockEntity("minecraft:chain_command_block", 6, 70, 4, true))))));
        Path region = Files.createDirectories(dir.resolve("world/dimensions/minecraft/overworld/region"));
        Files.write(region.resolve("r.0.0.mca"), region(List.of(new Chunk(0, 2, zlib), new Chunk(33, 1, gzip))));

        // Fabric keeps every dimension in the one world folder; Paper gives the Nether its own folder.
        Path fabricNether = Files.createDirectories(dir.resolve("world/dimensions/minecraft/the_nether/region"));
        Files.write(fabricNether.resolve("r.0.0.mca"), region(List.of(new Chunk(0, 2, zlib))));
        Path paperNether = Files.createDirectories(dir.resolve("world_nether/dimensions/minecraft/the_nether/region"));
        Files.write(paperNether.resolve("r.0.0.mca"), region(List.of(new Chunk(33, 1, gzip))));

        Map<String, List<PerfReview.BlockEntity>> byWhere = new TreeMap<>();
        assertThat(PerfReview.blockEntities(dir, (w, b) -> byWhere.computeIfAbsent(w, k -> new ArrayList<>()).add(b)))
                .isZero();
        assertThat(byWhere).containsOnlyKeys("world", "world (minecraft:the_nether)",
                "world_nether (minecraft:the_nether)");
        List<PerfReview.BlockEntity> all = byWhere.get("world");
        assertThat(all).hasSize(104);
        assertThat(byWhere.get("world (minecraft:the_nether)")).hasSize(3);
        assertThat(byWhere.get("world_nether (minecraft:the_nether)")).hasSize(101);
        assertThat(PerfReview.blockEntityFindings(all, "world")).singleElement().asString()
                .contains("101 block entities in chunk at x 16 z 32 of world", "hopper (101)");
        assertThat(PerfReview.commandBlocks(all, "world")).singleElement().asString()
                .contains("1 always-active repeating command block(s)", "3,70,4", "Needs Redstone");
        assertThat(PerfReview.blockEntities(dir.resolve("missing"), (w, b) -> byWhere.clear())).isZero();
        assertThat(byWhere).isNotEmpty();
    }

    @Test
    void namesTheDimensionOfARegionFolder() {
        Path world = Path.of("world");
        assertThat(PerfReview.dimensionOf(world, world.resolve("region"))).isEqualTo("minecraft:overworld");
        assertThat(PerfReview.dimensionOf(world, world.resolve("dimensions/mygame/arenas/one/region")))
                .isEqualTo("mygame:arenas/one");
        assertThat(PerfReview.dimensionOf(world, world.resolve("DIM-1/region"))).isEqualTo("DIM-1");
    }

    @Test
    void flagsForceloadedChunksOverTheThreshold() {
        assertThat(PerfReview.forced(Map.of("minecraft:overworld", (long) PerfReview.FORCED_CHUNKS), "world")).isEmpty();
        assertThat(PerfReview.forced(Map.of("minecraft:the_nether", 300L), "world")).singleElement().asString()
                .contains("300 forceloaded chunks in world (minecraft:the_nether)",
                        "execute in minecraft:the_nether run forceload query");
    }

    private static Ops.EntityInfo entity(String type, double x, double z) {
        return new Ops.EntityInfo(type, null, x, 64, z, null, List.of(), null, null);
    }

    private static Map<String, Object> blockEntity(String id, int x, int y, int z, boolean auto) {
        return Map.of("id", id, "x", x, "y", y, "z", z, "auto", (byte) (auto ? 1 : 0));
    }

    private record Chunk(int slot, int compression, byte[] nbt) {
    }

    /** An Anvil region file: the offset table, then each chunk in its own 4 KiB-aligned sectors. */
    private static byte[] region(List<Chunk> chunks) {
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        ByteBuffer header = ByteBuffer.allocate(8192);
        int sector = 2;
        for (Chunk c : chunks) {
            int sectors = (c.nbt().length + 5 + 4095) / 4096;
            header.putInt(c.slot() * 4, sector << 8 | sectors);
            ByteBuffer b = ByteBuffer.allocate(sectors * 4096);
            b.putInt(c.nbt().length + 1).put((byte) c.compression()).put(c.nbt());
            body.writeBytes(b.array());
            sector += sectors;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.writeBytes(header.array());
        out.writeBytes(body.toByteArray());
        return out.toByteArray();
    }

    private static byte[] nbt(Map<String, Object> root) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Nbt.write(out, "", root);
        return out.toByteArray();
    }

    private static byte[] gunzip(byte[] gz) throws IOException {
        try (GZIPInputStream in = new GZIPInputStream(new ByteArrayInputStream(gz))) {
            return in.readAllBytes();
        }
    }

    private static byte[] deflate(byte[] raw) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (DeflaterOutputStream d = new DeflaterOutputStream(out)) {
            d.write(raw);
        }
        return out.toByteArray();
    }
}
