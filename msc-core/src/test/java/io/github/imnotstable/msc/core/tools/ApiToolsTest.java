package io.github.imnotstable.msc.core.tools;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.core.CoreConfig;
import io.github.imnotstable.msc.core.server.Platform;
import java.io.OutputStream;
import java.lang.classfile.ClassFile;
import java.lang.constant.ClassDesc;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ApiToolsTest {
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

    private static Path jar(Path jar, String className) throws Exception {
        Files.createDirectories(jar.getParent());
        byte[] bytes = ClassFile.of().build(ClassDesc.of(className), cb -> cb.withFlags(ClassFile.ACC_PUBLIC));
        try (OutputStream out = Files.newOutputStream(jar); JarOutputStream zip = new JarOutputStream(out)) {
            zip.putNextEntry(new JarEntry(className.replace('.', '/') + ".class"));
            zip.write(bytes);
            zip.closeEntry();
        }
        return jar;
    }
}
