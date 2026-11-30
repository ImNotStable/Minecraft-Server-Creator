package io.github.imnotstable.msc.core.server;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.OptionalLong;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Who listens on a TCP port, asked of the OS ({@code netstat -ano -p tcp} on Windows, {@code ss -ltnp} elsewhere), so a
 * "port already in use" names the process instead of leaving the AI to find it. It only names; it never stops anything.
 */
public final class PortOwner {
    private static final Pattern NETSTAT = Pattern.compile("^\\s*TCP\\s+\\S+:(\\d+)\\s+\\S+\\s+LISTENING\\s+(\\d+)\\s*$");
    private static final Pattern SS = Pattern.compile("^LISTEN\\s+\\S+\\s+\\S+\\s+\\S*:(\\d+)\\s.*\\bpid=(\\d+)");

    private PortOwner() {
    }

    /** The pid listening on {@code port} in {@code netstat -ano -p tcp} output. */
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
            Process p = new ProcessBuilder(windows ? new String[] {"netstat", "-ano", "-p", "tcp"}
                    : new String[] {"ss", "-ltnp"}).redirectErrorStream(true).start();
            String out = new String(p.getInputStream().readAllBytes());
            if (!p.waitFor(5, TimeUnit.SECONDS) || p.exitValue() != 0) {
                return OptionalLong.empty();
            }
            return windows ? fromNetstat(out, port) : fromSs(out, port);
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
    public static String describe(int port, Path ownPidFile) {
        OptionalLong found = pidOn(port);
        return found.isEmpty() ? null : line(port, found.getAsLong(), ownPidFile);
    }

    static String line(int port, long pid, Path ownPidFile) {
        var handle = java.lang.ProcessHandle.of(pid);
        String name = handle.flatMap(h -> h.info().command()).map(c -> Path.of(c).getFileName().toString())
                .orElse("unknown");
        String started = handle.flatMap(h -> h.info().startInstant())
                .map(i -> ", started " + DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.systemDefault()).format(i))
                .orElse("");
        String who = "port " + port + " is held by PID " + pid + " (" + name + started + ")";
        Path folder = mscFolder(pid, ownPidFile);
        return folder == null ? who + "; not an MSC server: stop it yourself or set server-port"
                : who + "; an MSC server of " + folder + ": stop it there or set server-port";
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
