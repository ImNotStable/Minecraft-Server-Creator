package io.github.imnotstable.msc.stdlib.fabric;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.zip.GZIPOutputStream;

/** No ServerLevel exists without a running server: these cover the reader, the palette check and the tick loop's failure path. */
class StructuresTest {
    @TempDir
    Path dir;

    @BeforeAll
    static void boot() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    /**
     * A 3x2x2 Sponge version 2 build as msc-core's Schematic.save writes it: gzip NBT, Palette, varint BlockData and
     * a sign's block entity data beside Pos and Id. y=0 is stone, y=1 is air except a sign at x=0 z=0. The sign's
     * palette index is 200, two varint bytes.
     */
    private Path schem() throws IOException {
        return schem("minecraft:stone");
    }

    private Path schem(String stone) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(new GZIPOutputStream(bytes))) {
            out.writeByte(10);
            out.writeUTF("Schematic");
            tag(out, 3, "Version", 2);
            tag(out, 2, "Width", 3);
            tag(out, 2, "Height", 2);
            tag(out, 2, "Length", 2);
            out.writeByte(10);
            out.writeUTF("Palette");
            tag(out, 3, stone, 0);
            tag(out, 3, "minecraft:air", 1);
            tag(out, 3, "minecraft:oak_sign[rotation=0,waterlogged=false]", 200);
            out.writeByte(0);
            byte[] data = {0, 0, 0, 0, 0, 0, (byte) 0xC8, 0x01, 1, 1, 1, 1, 1};
            out.writeByte(7);
            out.writeUTF("BlockData");
            out.writeInt(data.length);
            out.write(data);
            out.writeByte(9);
            out.writeUTF("BlockEntities");
            out.writeByte(10);
            out.writeInt(1);
            out.writeByte(11);
            out.writeUTF("Pos");
            out.writeInt(3);
            out.writeInt(0);
            out.writeInt(1);
            out.writeInt(0);
            out.writeByte(8);
            out.writeUTF("Id");
            out.writeUTF("minecraft:sign");
            out.writeByte(8);
            out.writeUTF("Note");
            out.writeUTF("say \"hi\"");
            out.writeByte(0);
            out.writeByte(0);
        }
        Path file = dir.resolve("arena.schem");
        Files.write(file, bytes.toByteArray());
        return file;
    }

    private static void tag(DataOutputStream out, int type, String name, int value) throws IOException {
        out.writeByte(type == 2 ? 2 : 3);
        out.writeUTF(name);
        if (type == 2) {
            out.writeShort(value);
        } else {
            out.writeInt(value);
        }
    }

    @Test
    void sizeReadsTheHeader() throws Exception {
        assertThat(Structures.size(schem())).containsExactly(3, 2, 2);
    }

    @Test
    void aNonSchematicIsRejectedBeforeAnything() throws Exception {
        Path junk = Files.writeString(dir.resolve("junk.schem"), "not nbt");
        assertThatThrownBy(() -> Structures.place(null, junk, 0, 0, 0)).isInstanceOf(IOException.class);
    }

    @Test
    void anUnknownPaletteBlockIsRejectedBeforeAnything() throws Exception {
        Path bad = schem("minecraft:no_such_block");
        assertThatThrownBy(() -> Structures.place(null, bad, 0, 0, 0))
                .isInstanceOf(IOException.class).hasMessageContaining("minecraft:no_such_block");
    }

    @Test
    void aTickThatCannotSetBlocksFailsTheFuture() throws Exception {
        CompletableFuture<Void> placed = Structures.place(null, schem(), 0, 0, 0);
        Hooks.scheduler().tick();
        assertThat(placed).isCompletedExceptionally();
    }
}
