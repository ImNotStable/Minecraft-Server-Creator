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
        assertThat(PerfReview.entities(listed, 62, "world")).singleElement().asString()
                .contains("61 entities in chunk at x 48 z -32 of world", "zombie (60)",
                        "kill @e[type=minecraft:zombie,x=48,y=-64,z=-32,dx=15,dy=383,dz=15]")
                .doesNotContain("counted");
        assertThat(PerfReview.entities(listed, 2000, "world")).singleElement().asString()
                .contains("first 62 of 2000 counted");
        assertThat(PerfReview.entities(listed.subList(60, 62), 2, "world")).isEmpty();
        assertThat(PerfReview.items(PerfReview.ITEM_ENTITIES)).isEmpty();
        assertThat(PerfReview.items(450)).singleElement().asString().contains("450 item entities", "kill @e[type=item]");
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

        List<PerfReview.BlockEntity> all = new ArrayList<>();
        assertThat(PerfReview.blockEntities(dir.resolve("world"), all::add)).isZero();
        assertThat(all).hasSize(104);
        assertThat(PerfReview.blockEntityFindings(all, "world")).singleElement().asString()
                .contains("101 block entities in chunk at x 16 z 32 of world", "hopper (101)");
        assertThat(PerfReview.commandBlocks(all, "world")).singleElement().asString()
                .contains("1 always-active repeating command block(s)", "3,70,4", "Needs Redstone");
        assertThat(PerfReview.blockEntities(dir.resolve("missing"), all::add)).isZero();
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
