package io.github.imnotstable.msc.core.tools;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.gson.JsonObject;
import io.github.imnotstable.msc.core.CoreConfig;
import io.github.imnotstable.msc.core.metrics.ToolLog;
import io.github.imnotstable.msc.core.server.Platform;
import io.github.imnotstable.msc.core.tool.ToolRegistry;
import java.io.OutputStream;
import java.lang.classfile.ClassFile;
import java.lang.constant.ClassDesc;
import java.lang.constant.ConstantDescs;
import java.lang.constant.MethodTypeDesc;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ApiToolsTest {
    private static final String STDLIB = "io.github.imnotstable.msc.stdlib.";
    private static final String SPAWN_NOTE = "- void spawn()  // Creates a display. Platform: Keeps its chunk loaded.";
    private static final String REMOVE_NOTE = "- void remove()  // Undoes spawn. Platform: Releases its chunk.";
    private static final String NOTES_HEADING = "Platform notes (libs/stdlib/API.md):";

    @TempDir
    Path dir;

    @Test
    void theIndexFollowsThePlatformAndANewerJar() throws Exception {
        Path files = dir.resolve("gradle/caches/modules-2/files-2.1");
        Path paper = jar(files.resolve("io.papermc.paper/paper-api/1.0/h/paper-api-1.0.jar"), "org.bukkit.PaperThing");
        jar(files.resolve("net.minestom/minestom/1.0/h/minestom-1.0.jar"), "net.minestom.MinestomThing");
        CoreConfig config = CoreConfig.forWorkspace(dir.resolve("ws")).withGradleUserHome(dir.resolve("gradle"));
        ApiTools api = new ApiTools(config);

        assertThat(api.index().search("thing", null, 5, 100)).contains("org.bukkit.PaperThing");
        Platform.remember(config, Platform.MINESTOM);
        assertThat(api.index().search("thing", null, 5, 100)).contains("net.minestom.MinestomThing").doesNotContain("Paper");

        Platform.remember(config, Platform.PAPER);
        api.index();
        Path newer = jar(files.resolve("io.papermc.paper/paper-api/2.0/h/paper-api-2.0.jar"), "org.bukkit.NewerThing");
        Files.setLastModifiedTime(newer, FileTime.fromMillis(Files.getLastModifiedTime(paper).toMillis() + 60_000));
        assertThat(api.index().search("thing", null, 5, 100)).contains("org.bukkit.NewerThing");
    }

    @Test
    void theWorkspacesStdlibJarsAreIndexedToo() throws Exception {
        Path files = dir.resolve("gradle/caches/modules-2/files-2.1");
        jar(files.resolve("io.papermc.paper/paper-api/1.0/h/paper-api-1.0.jar"), "org.bukkit.PaperThing");
        Path ws = dir.resolve("ws");
        jar(ws.resolve("libs/repo/io/github/msc-stdlib/1.0/msc-stdlib-1.0.jar"), "io.github.msc.stdlib.Hologram");
        jar(ws.resolve("libs/repo/io/github/msc-stdlib/1.0/msc-stdlib-1.0-sources.jar"), "io.github.msc.stdlib.Skipped");
        ApiTools api = new ApiTools(CoreConfig.forWorkspace(ws).withGradleUserHome(dir.resolve("gradle")));

        assertThat(api.index().search("hologram", null, 5, 100)).contains("io.github.msc.stdlib.Hologram");
        assertThat(api.index().search("skipped", null, 5, 100)).doesNotContain("Skipped");
    }

    @Test
    void onlyTheNewestStdlibVersionIsIndexed() throws Exception {
        jar(dir.resolve("gradle/caches/modules-2/files-2.1/io.papermc.paper/paper-api/1.0/h/paper-api-1.0.jar"), "org.bukkit.PaperThing");
        Path ws = dir.resolve("ws");
        Path stdlib = ws.resolve("libs/repo/io/github/msc-stdlib");
        jar(stdlib.resolve("1.9/msc-stdlib-1.9.jar"), "io.github.msc.stdlib.OldHologram");
        jar(stdlib.resolve("1.10/msc-stdlib-1.10.jar"), "io.github.msc.stdlib.NewHologram");
        jar(ws.resolve("libs/repo/io/github/msc-stdlib-paper/1.2/msc-stdlib-paper-1.2.jar"), "io.github.msc.stdlib.PaperHologram");
        ApiTools api = new ApiTools(CoreConfig.forWorkspace(ws).withGradleUserHome(dir.resolve("gradle")));

        // 1.10 is newer than 1.9 although it sorts first as text; the other artifact keeps its only version.
        assertThat(api.index().search("hologram", null, 5, 100))
                .contains("io.github.msc.stdlib.NewHologram", "io.github.msc.stdlib.PaperHologram")
                .doesNotContain("OldHologram");
    }

    @Test
    void apiClassReadsPlatformNotesFromTheResolvedStdlibSection() throws Exception {
        ToolRegistry registry = apiClassRegistry(STDLIB + "paper.Hologram");
        writeApi("## minestom.Hologram\n" + REMOVE_NOTE + "\n## paper.Hologram<T extends Record> — A display.\n"
                + SPAWN_NOTE + "\n# Other notes\n" + REMOVE_NOTE);

        assertThat(apiClass(registry, "hologram", null)).endsWith(NOTES_HEADING + "\n" + SPAWN_NOTE);
    }

    @Test
    void apiClassWithoutNotesInItsSectionKeepsTheClassCard() throws Exception {
        ToolRegistry registry = apiClassRegistry(STDLIB + "paper.Hologram");
        String original = apiClass(registry, "Hologram", null);
        writeApi("## paper.Hologram\n- void spawn()  // Creates a display.\n## paper.OtherType\n" + REMOVE_NOTE);

        assertThat(apiClass(registry, "paper.Hologram", null)).isEqualTo(original);
    }

    @Test
    void apiClassWithoutAnApiFileKeepsTheClassCard() throws Exception {
        ToolRegistry registry = apiClassRegistry(STDLIB + "paper.Hologram");

        assertThat(apiClass(registry, "Hologram", null))
                .isEqualTo("class " + STDLIB + "paper.Hologram\nvoid spawn()\nvoid remove()");
    }

    @Test
    void apiClassFiltersPlatformNotesByMemberName() throws Exception {
        ToolRegistry registry = apiClassRegistry(STDLIB + "paper.Hologram");
        writeApi("## Hologram\n" + SPAWN_NOTE + "\n" + REMOVE_NOTE);

        assertThat(apiClass(registry, STDLIB + "paper.Hologram", "SPAWN"))
                .endsWith(NOTES_HEADING + "\n" + SPAWN_NOTE).doesNotContain(REMOVE_NOTE);
    }

    @Test
    void apiClassIgnoresStdlibNotesForAnExternalClassWithTheSameName() throws Exception {
        ToolRegistry registry = apiClassRegistry("org.bukkit.Hologram");
        writeApi("## Hologram\n" + SPAWN_NOTE);

        assertThat(apiClass(registry, "Hologram", null)).doesNotContain(NOTES_HEADING, SPAWN_NOTE);
    }

    private ToolRegistry apiClassRegistry(String className) throws Exception {
        Path files = dir.resolve("gradle/caches/modules-2/files-2.1");
        Path platformJar = files.resolve("io.papermc.paper/paper-api/1.0/h/paper-api-1.0.jar");
        Path ws = dir.resolve("ws");
        if (className.startsWith(STDLIB)) {
            jar(platformJar, "org.bukkit.PaperThing");
            jar(ws.resolve("libs/repo/io/github/msc-stdlib/1.0/msc-stdlib-1.0.jar"), className, "spawn", "remove");
        } else {
            jar(platformJar, className, "spawn", "remove");
        }
        ToolRegistry registry = new ToolRegistry(new ToolLog(null));
        new ApiTools(CoreConfig.forWorkspace(ws).withGradleUserHome(dir.resolve("gradle"))).register(registry);
        return registry;
    }

    private void writeApi(String markdown) throws Exception {
        Path api = dir.resolve("ws/libs/stdlib/API.md");
        Files.createDirectories(api.getParent());
        Files.writeString(api, markdown);
    }

    private static String apiClass(ToolRegistry registry, String name, String filter) {
        JsonObject args = new JsonObject();
        args.addProperty("name", name);
        if (filter != null) {
            args.addProperty("filter", filter);
        }
        ToolRegistry.Result result = registry.call("api_class", args);
        assertThat(result.ok()).as("api_class response: %s", result.text()).isTrue();
        return result.text();
    }

    private static Path jar(Path jar, String className, String... members) throws Exception {
        Files.createDirectories(jar.getParent());
        byte[] bytes = ClassFile.of().build(ClassDesc.of(className), cb -> {
            cb.withFlags(ClassFile.ACC_PUBLIC);
            for (String member : members) {
                cb.withMethodBody(member, MethodTypeDesc.of(ConstantDescs.CD_void), ClassFile.ACC_PUBLIC,
                        code -> code.return_());
            }
        });
        try (OutputStream out = Files.newOutputStream(jar); JarOutputStream zip = new JarOutputStream(out)) {
            zip.putNextEntry(new JarEntry(className.replace('.', '/') + ".class"));
            zip.write(bytes);
            zip.closeEntry();
        }
        return jar;
    }
}
