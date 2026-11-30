package io.github.imnotstable.msc.core.server;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.OptionalLong;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Who listens on a TCP port, asked of the OS ({@code netstat -ano} on Windows, {@code ss -ltnp} on Linux; elsewhere
 * nothing is found), so a "port already in use" names the process instead of leaving the AI to find it. It only names;
 * it never stops anything.
 */
public final class PortOwner {
    private static final Pattern NETSTAT = Pattern.compile("^\\s*TCP\\s+\\S+:(\\d+)\\s+(?:0\\.0\\.0\\.0|\\[::]):0\\s+\\S+\\s+(\\d+)\\s*$");
    private static final Pattern SS = Pattern.compile("^LISTEN\\s+\\S+\\s+\\S+\\s+\\S*:(\\d+)\\s.*\\bpid=(\\d+)");

    private PortOwner() {
    }

    /** The pid listening on {@code port} in {@code netstat -ano} output, IPv4 and IPv6 (a listener has foreign address 0.0.0.0:0 or [::]:0). */
    static OptionalLong fromNetstat(String text, int port) {
        return find(NETSTAT, text, port);
    }

    /** The pid listening on {@code port} in {@code ss -ltnp} output. */
    static OptionalLong fromSs(String text, int port) {
        return find(SS, text, port);
    }

    private static OptionalLong find(Pattern line, String text, int port) {
        for (String l : text.split("\\R")) {
            Matcher m = line.matcher(l);
            if (m.find() && Integer.parseInt(m.group(1)) == port) {
                return OptionalLong.of(Long.parseLong(m.group(2)));
            }
        }
        return OptionalLong.empty();
    }

    /** The pid listening on {@code port} now, empty when the OS tool is missing, fails or lists none. */
    public static OptionalLong pidOn(int port) {
        boolean windows = System.getProperty("os.name", "").toLowerCase().contains("win");
        try {
            // Output goes to a file so the wait is the limit: reading the pipe first blocks until the tool exits.
            Path file = Files.createTempFile("msc-port", ".txt");
            try {
                Process p = new ProcessBuilder(windows ? new String[] {"netstat", "-ano"} : new String[] {"ss", "-ltnp"})
                        .redirectErrorStream(true).redirectOutput(file.toFile()).start();
                if (!p.waitFor(5, TimeUnit.SECONDS)) {
                    p.destroyForcibly();
                    return OptionalLong.empty();
                }
                if (p.exitValue() != 0) {
                    return OptionalLong.empty();
                }
                String out = Files.readString(file, StandardCharsets.ISO_8859_1);
                return windows ? fromNetstat(out, port) : fromSs(out, port);
            } finally {
                Files.deleteIfExists(file);
            }
        } catch (IOException e) {
            return OptionalLong.empty();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return OptionalLong.empty();
        }
    }

    /**
     * {@code port 25565 is held by PID 1234 (java.exe, started 02:10); ...}, or null when nobody is found. An MSC
     * server (its folder's {@code .msc/server.pid} names the pid) is named by folder. shortcut: another workspace's
     * folder is read from /proc, so only on Linux; elsewhere it reads as not an MSC server.
     */
    public static String describe(int port, Path ownPidFile, Platform platform) {
        OptionalLong found = pidOn(port);
        return found.isEmpty() ? null : line(port, found.getAsLong(), ownPidFile, platform);
    }

    static String line(int port, long pid, Path ownPidFile, Platform platform) {
        var handle = java.lang.ProcessHandle.of(pid);
        String name = handle.flatMap(h -> h.info().command()).map(c -> Path.of(c).getFileName().toString())
                .orElse("unknown");
        String started = handle.flatMap(h -> h.info().startInstant())
                .map(i -> ", started " + DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.systemDefault()).format(i))
                .orElse("");
        String who = "port " + port + " is held by PID " + pid + " (" + name + started + ")";
        Path folder = mscFolder(pid, ownPidFile);
        String changePort = platform == Platform.MINESTOM
                ? ", or set SERVER_PORT, or change the default in the main class's getOrDefault(\"SERVER_PORT\", ...)"
                : " or set server-port";
        return folder == null ? who + "; not an MSC server: stop it yourself" + changePort
                : who + "; an MSC server of " + folder + ": stop it there" + changePort;
    }

    private static Path mscFolder(long pid, Path ownPidFile) {
        if (PidFile.names(ownPidFile, pid)) {
            return ownPidFile.toAbsolutePath().getParent().getParent();
        }
        try {
            Path cwd = Files.readSymbolicLink(Path.of("/proc", Long.toString(pid), "cwd"));
            return PidFile.names(cwd.resolve(".msc").resolve("server.pid"), pid) ? cwd : null;
        } catch (IOException | UnsupportedOperationException | SecurityException e) {
            return null;
        }
    }
}
