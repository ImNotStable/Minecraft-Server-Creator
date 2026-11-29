package io.github.imnotstable.msc.renderer;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.renderer.ModelTextures.Ref;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Test packs are written here; no Mojang file is used. */
class ModelTexturesTest {
    @TempDir
    Path pack;

    private void file(String path, String text) throws IOException {
        Path file = pack.resolve("assets/" + path);
        Files.createDirectories(file.getParent());
        Files.writeString(file, text);
    }

    private void png(String path, int rgb) throws IOException {
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int i = 0; i < 256; i++) {
            image.setRGB(i % 16, i / 16, 0xff000000 | rgb);
        }
        Path file = pack.resolve("assets/minecraft/textures/" + path + ".png");
        Files.createDirectories(file.getParent());
        ImageIO.write(image, "png", file.toFile());
    }

    private int renderTopCentre(PackTextures textures, String block) {
        Scenes s = new Scenes(0, 0, 0, 0, 0, 0).set(0, 0, 0, block);
        RenderResult result = new WorldRenderer(textures).render(s.grid(), View.parse("top"),
                new RenderOptions(64, false, false, false, false));
        BufferedImage image = Scenes.decode(result);
        return image.getRGB(image.getWidth() / 2, image.getHeight() / 2);
    }

    @Test
    void magmaBlockUsesThePacksMagmaTextureNamedByItsModel() throws IOException {
        file("minecraft/blockstates/magma_block.json", "{\"variants\":{\"\":{\"model\":\"minecraft:block/magma_block\"}}}");
        file("minecraft/models/block/magma_block.json",
                "{\"parent\":\"minecraft:block/cube_all\",\"textures\":{\"all\":\"minecraft:block/magma\"}}");
        png("block/magma", 0x00ff00);
        try (PackTextures textures = new PackTextures(List.of(pack))) {
            assertThat(Scenes.green(renderTopCentre(textures, "magma_block"))).isGreaterThan(150);
            assertThat(Scenes.red(renderTopCentre(textures, "magma_block"))).isLessThan(60);
        }
    }

    @Test
    void withoutABlockstateMagmaBlockFindsTheMagmaTextureByName() throws IOException {
        png("block/magma", 0x00ff00);
        try (PackTextures textures = new PackTextures(List.of(pack))) {
            assertThat(Scenes.green(renderTopCentre(textures, "magma_block"))).isGreaterThan(150);
            assertThat(Scenes.red(renderTopCentre(textures, "magma_block"))).isLessThan(60);
        }
        assertThat(BlockColors.candidates("slime_block")).startsWith("slime_block", "slime");
    }

    @Test
    void parentChainAndHashReferencesResolvePerFace() throws IOException {
        file("minecraft/blockstates/pillar.json", "{\"variants\":{\"axis=x\":{\"model\":\"block/pillar_x\"},"
                + "\"axis=y\":[{\"model\":\"block/pillar\"},{\"model\":\"block/other\"}]}}");
        file("minecraft/models/block/pillar.json",
                "{\"parent\":\"block/column\",\"textures\":{\"end\":\"block/cap\",\"side\":\"block/bark\"}}");
        file("minecraft/models/block/column.json", "{\"parent\":\"block/cube\",\"textures\":{\"up\":\"#end\","
                + "\"north\":\"#side\",\"down\":\"#end\",\"end\":\"block/not_used\"}}");
        file("minecraft/models/block/cube.json", "{\"elements\":[{\"faces\":{\"up\":{\"texture\":\"#up\"},"
                + "\"north\":{\"texture\":\"#north\"},\"down\":{\"texture\":\"#down\"}}}]}");
        try (PackTextures textures = new PackTextures(List.of(pack))) {
            ModelTextures models = new ModelTextures(textures);
            BlockState state = BlockState.parse("pillar[axis=y]");
            assertThat(models.texture(state, BlockColors.TOP)).contains(new Ref("minecraft", "block/cap"));
            assertThat(models.texture(state, BlockColors.SIDE)).contains(new Ref("minecraft", "block/bark"));
            assertThat(models.texture(state, BlockColors.BOTTOM)).contains(new Ref("minecraft", "block/cap"));
        }
    }

    @Test
    void aSideKeyWinsOverTheFrontFacingNorth() throws IOException {
        file("minecraft/blockstates/kiln.json", "{\"variants\":{\"facing=east\":{\"model\":\"block/kiln\",\"y\":90}}}");
        file("minecraft/models/block/kiln.json", "{\"textures\":{\"side\":\"block/kiln_side\",\"front\":"
                + "\"block/kiln_front\"},\"elements\":[{\"faces\":{\"north\":{\"texture\":\"#front\"}}}]}");
        try (PackTextures textures = new PackTextures(List.of(pack))) {
            assertThat(new ModelTextures(textures).texture(BlockState.parse("kiln[facing=east]"), BlockColors.SIDE))
                    .contains(new Ref("minecraft", "block/kiln_side"));
        }
    }

    @Test
    void brokenOrMissingModelsFallBackToTheNameGuess() throws IOException {
        // Multipart whose model's parent is missing and names no texture; a blockstate that is not JSON.
        file("minecraft/blockstates/odd_fence.json",
                "{\"multipart\":[{\"apply\":{\"model\":\"block/odd_post\"}}]}");
        file("minecraft/models/block/odd_post.json", "{\"parent\":\"block/nowhere\"}");
        file("minecraft/blockstates/odd_wall.json", "{not json");
        png("block/odd_fence", 0x00ff00);
        png("block/odd_wall", 0x00ff00);
        png("block/stone", 0x00ff00);
        try (PackTextures textures = new PackTextures(List.of(pack))) {
            assertThat(new ModelTextures(textures).texture(BlockState.parse("odd_fence"), BlockColors.SIDE)).isEmpty();
            assertThat(Scenes.green(renderTopCentre(textures, "odd_fence"))).isGreaterThan(150);
            assertThat(Scenes.green(renderTopCentre(textures, "odd_wall"))).isGreaterThan(150);
            // No blockstate at all: today's candidates.
            assertThat(Scenes.green(renderTopCentre(textures, "stone"))).isGreaterThan(150);
        }
    }

    @Test
    void multipartUsesItsFirstPartAndAnEndlessParentLoopStops() throws IOException {
        file("minecraft/blockstates/rail_post.json",
                "{\"multipart\":[{\"apply\":{\"model\":\"block/rail_post\"}},{\"apply\":{\"model\":\"block/x\"}}]}");
        file("minecraft/models/block/rail_post.json", "{\"parent\":\"block/rail_post\",\"textures\":{\"all\":\"block/iron\"}}");
        try (PackTextures textures = new PackTextures(List.of(pack))) {
            assertThat(new ModelTextures(textures).texture(BlockState.parse("rail_post"), BlockColors.TOP))
                    .contains(new Ref("minecraft", "block/iron"));
        }
    }
}
