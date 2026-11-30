package io.github.imnotstable.msc.bot;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TextTest {
    /** A small language file written here, not Mojang's: only the shape of its format strings. */
    private static final String LANG = """
            {"death.attack.mob": "%1$s was slain by %2$s", "entity.minecraft.zombie": "Zombie",
             "test.order": "%2$s then %1$s, %s%%"}""";

    @AfterEach
    void noLanguageFile() {
        Text.useLang(Map.of());
    }

    @Test
    void deathMessagesReadFromTheClientJarsLanguageFile(@TempDir Path dir) throws IOException {
        Path jar = dir.resolve("client.jar");
        try (OutputStream file = Files.newOutputStream(jar); ZipOutputStream zip = new ZipOutputStream(file)) {
            zip.putNextEntry(new ZipEntry("assets/minecraft/lang/en_us.json"));
            zip.write(LANG.getBytes(StandardCharsets.UTF_8));
        }
        Text.useLang(Text.readLang(jar));
        Component death = Component.translatable("death.attack.mob", Component.text("Ann"),
                Component.translatable("entity.minecraft.zombie"));
        assertThat(Text.plain(death)).isEqualTo("Ann was slain by Zombie");
        assertThat(Text.plain(Component.translatable("test.order", Component.text("a"), Component.text("b"))))
                .isEqualTo("b then a, a%");
    }

    @Test
    void aMissingArgumentShowsTheTemplateUnchangedAsTheClientDoes() {
        Text.useLang(Map.of("death.attack.mob", "%1$s was slain by %2$s"));
        Component death = Component.translatable("death.attack.mob", Component.text("Ann")); // Minestom: no killer
        assertThat(Text.plain(death)).startsWith("%1$s was slain by %2$s")
                .endsWith("without its arguments; players see it so too: give them in your code)");
        Component full = Component.translatable("death.attack.mob", Component.text("Ann"), Component.text("Zombie"));
        assertThat(Text.plain(full)).isEqualTo("Ann was slain by Zombie");
    }

    @Test
    void withoutAClientJarATranslationReadsAsItsKeyAndArguments(@TempDir Path dir) {
        Text.useLang(Text.readLang(dir.resolve("missing.jar")));
        Component death = Component.translatable("death.attack.mob", Component.text("Ann"), Component.text("Zombie"));
        assertThat(Text.plain(death)).isEqualTo("death.attack.mob (Ann, Zombie)");
    }
    @Test
    void menuTitlesTurnBareKeysIntoWords() {
        assertThat(Text.title(Component.translatable("entity.minecraft.villager.farmer"))).isEqualTo("Farmer");
        assertThat(Text.title(Component.translatable("container.ender_chest"))).isEqualTo("Ender chest");
        assertThat(Text.title(Component.translatable("x.y", "Shop"))).isEqualTo("Shop");
        assertThat(Text.title(Component.text("Shop"))).isEqualTo("Shop");
    }

    @Test
    void chatTranslationsReadLikeTheClientShowsThem() {
        Component name = Component.text("MscMatrix");
        Component said = Component.text("matrix hello");
        assertThat(Text.plain(Component.translatable("chat.type.text", name, said))).isEqualTo("<MscMatrix> matrix hello");
        assertThat(Text.plain(Component.translatable("chat.type.announcement", Component.text("Server"), said)))
                .isEqualTo("[Server] matrix hello");
        assertThat(Text.plain(Component.translatable("chat.type.emote", name, Component.text("waves"))))
                .isEqualTo("* MscMatrix waves");
        assertThat(Text.plain(Component.translatable("some.key", name))).isEqualTo("some.key (MscMatrix)");
    }
}
