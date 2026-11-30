package io.github.imnotstable.msc.core.tools;

import java.nio.file.Path;
import java.util.function.BiPredicate;

/** Exposes package-private helpers of {@link LifecycleTools} to tests in other packages. */
public final class LifecycleToolsAccess {
    private LifecycleToolsAccess() {
    }

    public static String deployName(Path jar, Path project) {
        return DevCycle.deployName(jar, project);
    }

    /** Who holds a port for server_stop and server_start, instead of the OS's answer; null: the OS's. */
    public static void portLookup(java.util.function.Function<Integer, String> lookup) {
        ServerRun.portLookup = lookup;
    }

    /** How dev_cycle on this thread tells two names of one file apart; null: the file system's answer. */
    public static void sameFile(BiPredicate<Path, Path> sameFile) {
        DevCycle.sameFileForTests(sameFile);
    }
}
