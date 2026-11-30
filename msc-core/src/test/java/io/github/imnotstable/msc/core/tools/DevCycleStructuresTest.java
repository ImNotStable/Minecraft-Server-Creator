package io.github.imnotstable.msc.core.tools;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** changedStructures: an unreadable folder is treated as unchanged and never fails dev_cycle. */
class DevCycleStructuresTest {
    @Test
    void anUnreadableFolderDoesNotFailTheWalk(@TempDir Path root) throws IOException {
        Files.writeString(root.resolve("a.schem"), "x");
        Path locked = Files.createDirectory(root.resolve("locked"));
        Files.writeString(locked.resolve("b.schem"), "x");
        try {
            Files.setPosixFilePermissions(locked, PosixFilePermissions.fromString("---------"));
        } catch (UnsupportedOperationException e) {
            assumeFalse(true, "no POSIX permissions here");
        }
        try {
            assumeFalse(Files.isReadable(locked), "running as a user that ignores permissions");
            assertThat(DevCycle.changedStructures(root, Instant.EPOCH)).containsExactly("a.schem");
        } finally {
            Files.setPosixFilePermissions(locked, PosixFilePermissions.fromString("rwx------"));
        }
    }

    @Test
    void findsNewSchemFilesOnly(@TempDir Path root) throws IOException {
        Files.writeString(root.resolve("a.schem"), "x");
        Files.writeString(root.resolve("b.txt"), "x");
        assertThat(DevCycle.changedStructures(root, Instant.EPOCH)).isEqualTo(List.of("a.schem"));
        assertThat(DevCycle.changedStructures(root, Instant.now().plusSeconds(60))).isEmpty();
    }
}
