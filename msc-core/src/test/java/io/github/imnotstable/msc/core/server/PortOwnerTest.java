package io.github.imnotstable.msc.core.server;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.jar.Attributes;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PortOwnerTest {
    private static final String NETSTAT = """

            Active Connections

              Proto  Local Address          Foreign Address        State           PID
              TCP    0.0.0.0:135            0.0.0.0:0              LISTENING       1048
              TCP    0.0.0.0:25565          0.0.0.0:0              LISTENING       1234
              TCP    [::]:25566             [::]:0                 LISTENING       777
              TCP    [::]:25575             [::]:0                 LISTENING       4321
              TCP    127.0.0.1:255650       127.0.0.1:50000        ESTABLISHED     99
            """;
    private static final String SS = """
            State  Recv-Q Send-Q Local Address:Port Peer Address:Port Process
            LISTEN 0      4096   127.0.0.53%lo:53   0.0.0.0:*
            LISTEN 0      50                *:25565            *:*    users:(("java",pid=5678,fd=45))
            LISTEN 0      128             [::]:22              [::]:*    users:(("sshd",pid=900,fd=4))
            """;

    @Test
    void netstatNamesThePidOfTheListener() {
        assertThat(PortOwner.fromNetstat(NETSTAT, 25565)).hasValue(1234);
        assertThat(PortOwner.fromNetstat(NETSTAT, 25575)).hasValue(4321);
        assertThat(PortOwner.fromNetstat(NETSTAT, 25566)).hasValue(777);
        assertThat(PortOwner.fromNetstat(NETSTAT, 25567)).isEmpty();
        assertThat(PortOwner.fromNetstat(NETSTAT, 50000)).isEmpty();
    }

    @Test
    void ssNamesThePidOfTheListener() {
        assertThat(PortOwner.fromSs(SS, 25565)).hasValue(5678);
        assertThat(PortOwner.fromSs(SS, 22)).hasValue(900);
        assertThat(PortOwner.fromSs(SS, 53)).isEmpty();
    }

    @Test
    void aProcessNobodyKnowsIsNamedNotAnMscServer() {
        assertThat(PortOwner.line(25565, Long.MAX_VALUE, Path.of("no", ".msc", "server.pid"), Platform.PAPER))
                .startsWith("port 25565 is held by PID " + Long.MAX_VALUE + " (unknown)")
                .endsWith("not an MSC server: stop it yourself or set server-port");
    }

    @Test
    void minestomPointsToTheEnvironmentVariableAndMainClass() {
        assertThat(PortOwner.line(25565, Long.MAX_VALUE, Path.of("no", ".msc", "server.pid"), Platform.MINESTOM))
                .endsWith("stop it yourself, or set SERVER_PORT, or change the default "
                        + "in the main class's getOrDefault(\"SERVER_PORT\", ...)");
    }

    @Test
    void minestomCanLookUpTheHolderWithoutStartupLogs(@TempDir Path dir) throws IOException {
        Path run = Files.createDirectories(dir.resolve("servers/lobby"));
        Path workspace = dir.resolve("project");
        Path pkg = Files.createDirectories(workspace.resolve("src/main/java/example"));
        Files.writeString(pkg.resolve("LobbyServer.java"), """
                int port = Integer.parseInt(System.getenv().getOrDefault("SERVER_PORT", "25575"));
                """);
        Manifest manifest = new Manifest();
        manifest.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");
        manifest.getMainAttributes().put(Attributes.Name.MAIN_CLASS, "example.LobbyServer");
        try (JarOutputStream jar = new JarOutputStream(Files.newOutputStream(run.resolve("server.jar")), manifest)) {
            jar.finish();
        }
        Integer port = CrashTriage.gamePort(null, run, Platform.MINESTOM, workspace, null);
        assertThat(port).isEqualTo(25575);
        assertThat(PortOwner.fromNetstat(NETSTAT, port)).hasValue(4321);
    }
}
