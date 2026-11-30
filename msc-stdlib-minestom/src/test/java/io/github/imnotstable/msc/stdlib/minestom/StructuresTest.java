package io.github.imnotstable.msc.stdlib.minestom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import net.kyori.adventure.nbt.BinaryTagIO;
import net.kyori.adventure.nbt.CompoundBinaryTag;
import net.kyori.adventure.nbt.ListBinaryTag;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.testing.Env;
import net.minestom.testing.EnvTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@EnvTest
class StructuresTest {
    private static final String STAIRS = "minecraft:oak_stairs[facing=east,half=bottom,shape=straight,waterlogged=false]";
    private static final String CHEST = "minecraft:chest[facing=north,type=single,waterlogged=false]";

    @TempDir
    Path dir;

    /**
     * A 3x2x2 build laid out as msc-core's Schematic.save writes it (Sponge version 2: gzip NBT, Palette, varint
     * BlockData, block entity data beside Pos and Id). The chest's palette index is 200, two varint bytes.
     */
    private Path schem(byte[] data) throws IOException {
        CompoundBinaryTag palette = CompoundBinaryTag.builder().putInt("minecraft:stone", 0).putInt(STAIRS, 1)
                .putInt("minecraft:air", 2).putInt(CHEST, 200).build();
        CompoundBinaryTag chest = CompoundBinaryTag.builder().putIntArray("Pos", new int[] {0, 1, 0})
                .putString("Id", "minecraft:chest").putString("Lock", "key").build();
        CompoundBinaryTag root = CompoundBinaryTag.builder().putInt("Version", 2).putInt("DataVersion", 5023)
                .putShort("Width", (short) 3).putShort("Height", (short) 2).putShort("Length", (short) 2)
                .putInt("PaletteMax", 4).put("Palette", palette).putByteArray("BlockData", data)
                .put("BlockEntities", ListBinaryTag.from(List.of(chest))).build();
        Path file = dir.resolve("arena.schem");
        BinaryTagIO.writer().write(root, file, BinaryTagIO.Compression.GZIP);
        return file;
    }

    // Cells x fastest, then z, then y. y=0: stone, stairs at x=2 z=1. y=1: air, the chest at x=0 z=0.
    private static final byte[] DATA = {0, 0, 0, 0, 0, 1, (byte) 0xC8, 0x01, 2, 2, 2, 2, 2};

    @Test
    void placesASavedBuildAcrossChunks(Env env) throws Exception {
        Path file = schem(DATA);
        assertThat(Structures.size(file)).isEqualTo(new Vec(3, 2, 2));
        Instance world = env.createFlatInstance();
        // x 15 to 17 spans chunks 0 and 1.
        CompletableFuture<Void> placed = Structures.place(world, file, new Vec(15, 50, 0));
        for (int i = 0; i < 500 && !placed.isDone(); i++) {
            env.tick();
            Thread.sleep(5);
        }
        placed.join();
        assertThat(world.getBlock(15, 50, 0).compare(Block.STONE)).isTrue();
        assertThat(world.getBlock(16, 50, 1).compare(Block.STONE)).isTrue();
        assertThat(world.getBlock(17, 50, 1).stateId()).isEqualTo(Block.fromState(STAIRS).stateId());
        Block chest = world.getBlock(15, 51, 0);
        assertThat(chest.stateId()).isEqualTo(Block.fromState(CHEST).stateId());
        assertThat(chest.nbt().getString("Lock")).isEqualTo("key");
        assertThat(chest.nbt().keySet()).doesNotContain("Pos", "Id");
        assertThat(world.getBlock(17, 51, 1).compare(Block.AIR)).isTrue();
    }

    /** Pins F2's likely cause: with no chunk loader, an unloaded chunk comes back as generated. */
    @Test
    void anUnloadedChunkLosesWhatWasPlaced(Env env) throws Exception {
        Path file = schem(DATA);
        Instance world = env.createFlatInstance();
        CompletableFuture<Void> placed = Structures.place(world, file, new Vec(15, 50, 0));
        for (int i = 0; i < 500 && !placed.isDone(); i++) {
            env.tick();
            Thread.sleep(5);
        }
        placed.join();
        assertThat(world.getBlock(16, 50, 1).compare(Block.STONE)).isTrue();
        world.unloadChunk(world.getChunk(1, 0));
        world.loadChunk(1, 0).join();
        assertThat(world.getBlock(16, 50, 1).compare(Block.AIR)).as("chunk 1 after reload").isTrue();
        assertThat(world.getBlock(15, 50, 0).compare(Block.STONE)).as("chunk 0 stayed loaded").isTrue();
    }

    /** A 40x4x40 build (chunks -1 to 1 in x and z from origin -8) placed on ten fresh generated instances. */
    @Test
    void everyBlockIsSetWhenAMultiChunkPlacementCompletes(Env env) throws Exception {
        int sx = 40;
        int sy = 4;
        int sz = 40;
        byte[] data = new byte[sx * sy * sz];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i % 2);
        }
        CompoundBinaryTag palette = CompoundBinaryTag.builder().putInt("minecraft:stone", 0)
                .putInt("minecraft:dirt", 1).build();
        CompoundBinaryTag root = CompoundBinaryTag.builder().putInt("Version", 2).putInt("DataVersion", 5023)
                .putShort("Width", (short) sx).putShort("Height", (short) sy).putShort("Length", (short) sz)
                .put("Palette", palette).putByteArray("BlockData", data)
                .put("BlockEntities", ListBinaryTag.from(List.of())).build();
        Path file = dir.resolve("big.schem");
        BinaryTagIO.writer().write(root, file, BinaryTagIO.Compression.GZIP);
        for (int run = 0; run < 10; run++) {
            Instance world = env.process().instance().createInstanceContainer();
            world.setGenerator(unit -> unit.modifier().fillHeight(0, 40, Block.GRASS_BLOCK));
            CompletableFuture<Void> placed = Structures.place(world, file, new Vec(-8, 50, -8));
            for (int i = 0; i < 500 && !placed.isDone(); i++) {
                env.tick();
                Thread.sleep(5);
            }
            placed.join();
            int i = 0;
            int wrong = 0;
            for (int y = 0; y < sy; y++) {
                for (int z = 0; z < sz; z++) {
                    for (int x = 0; x < sx; x++) {
                        Block want = data[i++] == 0 ? Block.STONE : Block.DIRT;
                        if (!world.getBlock(-8 + x, 50 + y, -8 + z).compare(want)) {
                            wrong++;
                        }
                    }
                }
            }
            assertThat(wrong).as("run %d: blocks not set when the future completed", run).isZero();
        }
    }

    /** Version 3, as WorldEdit writes it: everything under Schematic, blocks under Blocks, entity data under Data. */
    @Test
    void placesVersionThree(Env env) throws Exception {
        CompoundBinaryTag chest = CompoundBinaryTag.builder().putIntArray("Pos", new int[] {1, 0, 0})
                .putString("Id", "minecraft:chest")
                .put("Data", CompoundBinaryTag.builder().putString("Lock", "v3").build()).build();
        CompoundBinaryTag blocks = CompoundBinaryTag.builder()
                .put("Palette", CompoundBinaryTag.builder().putInt("minecraft:stone", 0).putInt(CHEST, 1).build())
                .putByteArray("Data", new byte[] {0, 1}).put("BlockEntities", ListBinaryTag.from(List.of(chest)))
                .build();
        CompoundBinaryTag schematic = CompoundBinaryTag.builder().putInt("Version", 3).putInt("DataVersion", 5023)
                .putShort("Width", (short) 2).putShort("Height", (short) 1).putShort("Length", (short) 1)
                .put("Blocks", blocks).build();
        Path file = dir.resolve("v3.schem");
        BinaryTagIO.writer().write(CompoundBinaryTag.builder().put("Schematic", schematic).build(), file,
                BinaryTagIO.Compression.GZIP);
        assertThat(Structures.size(file)).isEqualTo(new Vec(2, 1, 1));
        Instance world = env.createFlatInstance();
        CompletableFuture<Void> placed = Structures.place(world, file, new Vec(0, 50, 0));
        for (int i = 0; i < 500 && !placed.isDone(); i++) {
            env.tick();
            Thread.sleep(5);
        }
        placed.join();
        assertThat(world.getBlock(0, 50, 0).compare(Block.STONE)).isTrue();
        assertThat(world.getBlock(1, 50, 0).stateId()).isEqualTo(Block.fromState(CHEST).stateId());
        assertThat(world.getBlock(1, 50, 0).nbt().getString("Lock")).isEqualTo("v3");
    }

    @Test
    void refusesBrokenBlockData() throws IOException {
        // 11 bytes for 12 cells; then 12 bytes whose last varint never ends.
        Path file = schem(new byte[] {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0});
        assertThatThrownBy(() -> Structures.size(file)).isInstanceOf(IOException.class)
                .hasMessageContaining("is not a Sponge schematic");
        Path cut = schem(new byte[] {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, (byte) 0x80});
        assertThatThrownBy(() -> Structures.size(cut)).isInstanceOf(IOException.class)
                .hasMessageContaining("ends early");
    }
}
