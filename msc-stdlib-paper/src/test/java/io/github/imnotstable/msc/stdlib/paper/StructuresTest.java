package io.github.imnotstable.msc.stdlib.paper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.bukkit.Material;
import org.bukkit.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.zip.GZIPOutputStream;

class StructuresTest {
    @TempDir
    Path dir;

    ServerMock server;
    World world;
    final List<String> commands = new ArrayList<>();

    @BeforeEach
    void start() {
        server = MockBukkit.mock();
        Stdlib.init(MockBukkit.createMockPlugin());
        world = server.addSimpleWorld("arena");
        Structures.console = commands::add; // add returns true
    }

    @AfterEach
    void stop() {
        MockBukkit.unmock();
    }

    /**
     * A 3x2x2 Sponge version 2 build as msc-core's Schematic.save writes it: gzip NBT, Palette, varint BlockData and
     * a sign's block entity data beside Pos and Id. y=0 is stone, y=1 is air except a sign at x=0 z=0. The sign's
     * palette index is 200, two varint bytes.
     */
    private Path schem() throws IOException {
        return schem("minecraft:oak_sign[rotation=0,waterlogged=false]");
    }

    private Path schem(String signCell) throws IOException {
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
            tag(out, 3, "minecraft:stone", 0);
            tag(out, 3, "minecraft:air", 1);
            tag(out, 3, signCell, 200);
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

    private void run(CompletableFuture<Void> placed) {
        for (int i = 0; i < 50 && !placed.isDone(); i++) {
            server.getScheduler().performOneTick();
        }
        server.getScheduler().performOneTick(); // the ticket removal is a scheduled main-thread task
        placed.join();
    }

    @Test
    void placesStoneAndAirAcrossChunks() throws Exception {
        Path file = schem();
        assertThat(Structures.size(file)).containsExactly(3, 2, 2);
        // x 15 to 17 spans chunks 0 and 1; the world had dirt where the build holds air.
        world.getBlockAt(17, 51, 1).setType(Material.DIRT);
        world.getBlockAt(15, 51, 1).setType(Material.DIRT);
        run(Structures.place(world, file, 15, 50, 0));
        assertThat(world.getBlockAt(15, 50, 0).getType()).isEqualTo(Material.STONE);
        assertThat(world.getBlockAt(17, 50, 1).getType()).isEqualTo(Material.STONE);
        assertThat(world.getBlockAt(17, 51, 1).getType()).isEqualTo(Material.AIR);
        assertThat(world.getBlockAt(15, 51, 1).getType()).isEqualTo(Material.AIR);
        assertThat(world.getBlockAt(15, 51, 0).getType()).isEqualTo(Material.OAK_SIGN);
    }

    @Test
    void blockEntityDataIsMergedAtItsCell() throws Exception {
        run(Structures.place(world, schem(), 15, 50, 0));
        assertThat(commands).containsExactly(
                "execute in minecraft:arena run data merge block 15 51 0 {\"Note\":\"say \\\"hi\\\"\"}");
    }

    @Test
    void chunkTicketsAreHeldDuringPlacementAndDroppedAfter() throws Exception {
        CompletableFuture<Void> placed = Structures.place(world, schem(), 15, 50, 0);
        assertThat(world.getPluginChunkTickets()).isNotEmpty();
        run(placed);
        assertThat(world.getPluginChunkTickets()).isEmpty();
    }

    @Test
    void aChunkTicketedBeforePlaceKeepsItsTicket() throws Exception {
        world.addPluginChunkTicket(0, 0, Stdlib.plugin()); // the game's own ticket on chunk 0; place also covers chunk 1
        run(Structures.place(world, schem(), 15, 50, 0));
        assertThat(world.getPluginChunkTickets().get(Stdlib.plugin())).extracting(c -> c.getX() + "," + c.getZ())
                .containsExactly("0,0");
    }

    @Test
    void aCellWithoutABlockEntityCompletesExceptionallyAndDropsTickets() throws Exception {
        CompletableFuture<Void> placed = Structures.place(world, schem("minecraft:dirt"), 15, 50, 0); // no block entity at the cell
        assertThatThrownBy(() -> run(placed)).hasMessageContaining("data merge failed").hasMessageContaining("15 51 0");
        assertThat(world.getPluginChunkTickets()).isEmpty();
    }

    @Test
    void aBrokenFileFailsBeforeAnythingChanges() throws Exception {
        Path bad = dir.resolve("bad.schem");
        Files.writeString(bad, "not nbt");
        assertThatThrownBy(() -> Structures.place(world, bad, 0, 50, 0)).isInstanceOf(IOException.class)
                .hasMessageContaining("bad.schem");
    }
}
