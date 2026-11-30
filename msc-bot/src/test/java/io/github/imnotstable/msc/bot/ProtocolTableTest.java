package io.github.imnotstable.msc.bot;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * What the test player answers in each connection state, on each protocol version it speaks: what a server needs
 * from a client to keep treating it as a live player (#274). The same table holds for both versions.
 */
class ProtocolTableTest {
    static final String EXPECTED = """
            | state | server sends | bot answers |
            |---|---|---|
            | login | CustomQuery | CustomQueryAnswer |
            | login | CookieRequest | CookieResponse |
            | login | (21 ticks) | - |
            | configuration | CookieRequest | CookieResponse |
            | configuration | KeepAlive | KeepAlive |
            | configuration | Ping | Pong |
            | configuration | CodeOfConduct | AcceptCodeOfConduct |
            | configuration | SelectKnownPacks | SelectKnownPacks |
            | configuration | ResourcePackPush | ResourcePack(ACCEPTED), ResourcePack(FAILED_DOWNLOAD) |
            | configuration | FinishConfiguration | FinishConfiguration |
            | configuration | (21 ticks) | - |
            | play, before the first position | CookieRequest | CookieResponse |
            | play, before the first position | KeepAlive | KeepAlive |
            | play, before the first position | Ping | Pong |
            | play, before the first position | ResourcePackPush | ResourcePack(ACCEPTED), ResourcePack(FAILED_DOWNLOAD) |
            | play, before the first position | PlayerPosition | AcceptTeleportation, PlayerLoaded |
            | play, before the first position | ChunkBatchFinished | ChunkBatchReceived |
            | play, before the first position | SetHealth 0 | - |
            | play, before the first position | PlayerCombatKill | - |
            | play, before the first position | GameEvent WIN_GAME | ClientCommand(PERFORM_RESPAWN) |
            | play, before the first position | Respawn | - |
            | play, before the first position | StartConfiguration | ConfigurationAcknowledged |
            | play, before the first position | (21 ticks) | - |
            | play | CookieRequest | CookieResponse |
            | play | KeepAlive | KeepAlive |
            | play | Ping | Pong |
            | play | ResourcePackPush | ResourcePack(ACCEPTED), ResourcePack(FAILED_DOWNLOAD) |
            | play | PlayerPosition | AcceptTeleportation |
            | play | ChunkBatchFinished | ChunkBatchReceived |
            | play | SetHealth 0 | - |
            | play | PlayerCombatKill | - |
            | play | GameEvent WIN_GAME | ClientCommand(PERFORM_RESPAWN) |
            | play | Respawn | - |
            | play | StartConfiguration | ConfigurationAcknowledged |
            | play | (21 ticks) | MovePlayerPosRot, ClientTickEnd |
            | play, dead | CookieRequest | CookieResponse |
            | play, dead | KeepAlive | KeepAlive |
            | play, dead | Ping | Pong |
            | play, dead | ResourcePackPush | ResourcePack(ACCEPTED), ResourcePack(FAILED_DOWNLOAD) |
            | play, dead | PlayerPosition | AcceptTeleportation |
            | play, dead | ChunkBatchFinished | ChunkBatchReceived |
            | play, dead | SetHealth 0 | - |
            | play, dead | PlayerCombatKill | - |
            | play, dead | GameEvent WIN_GAME | ClientCommand(PERFORM_RESPAWN) |
            | play, dead | Respawn | - |
            | play, dead | StartConfiguration | ConfigurationAcknowledged |
            | play, dead | (21 ticks) | ClientCommand(PERFORM_RESPAWN) |
            | play, killed | CookieRequest | CookieResponse |
            | play, killed | KeepAlive | KeepAlive |
            | play, killed | Ping | Pong |
            | play, killed | ResourcePackPush | ResourcePack(ACCEPTED), ResourcePack(FAILED_DOWNLOAD) |
            | play, killed | PlayerPosition | AcceptTeleportation |
            | play, killed | ChunkBatchFinished | ChunkBatchReceived |
            | play, killed | SetHealth 0 | - |
            | play, killed | PlayerCombatKill | - |
            | play, killed | GameEvent WIN_GAME | ClientCommand(PERFORM_RESPAWN) |
            | play, killed | Respawn | - |
            | play, killed | StartConfiguration | ConfigurationAcknowledged |
            | play, killed | (21 ticks) | ClientCommand(PERFORM_RESPAWN) |
            | play, sent the credits | CookieRequest | CookieResponse |
            | play, sent the credits | KeepAlive | KeepAlive |
            | play, sent the credits | Ping | Pong |
            | play, sent the credits | ResourcePackPush | ResourcePack(ACCEPTED), ResourcePack(FAILED_DOWNLOAD) |
            | play, sent the credits | PlayerPosition | AcceptTeleportation |
            | play, sent the credits | ChunkBatchFinished | ChunkBatchReceived |
            | play, sent the credits | SetHealth 0 | - |
            | play, sent the credits | PlayerCombatKill | - |
            | play, sent the credits | GameEvent WIN_GAME | ClientCommand(PERFORM_RESPAWN) |
            | play, sent the credits | Respawn | - |
            | play, sent the credits | StartConfiguration | ConfigurationAcknowledged |
            | play, sent the credits | (21 ticks) | - |
            | play, respawned, before its position | CookieRequest | CookieResponse |
            | play, respawned, before its position | KeepAlive | KeepAlive |
            | play, respawned, before its position | Ping | Pong |
            | play, respawned, before its position | ResourcePackPush | ResourcePack(ACCEPTED), ResourcePack(FAILED_DOWNLOAD) |
            | play, respawned, before its position | PlayerPosition | AcceptTeleportation, PlayerLoaded |
            | play, respawned, before its position | ChunkBatchFinished | ChunkBatchReceived |
            | play, respawned, before its position | SetHealth 0 | - |
            | play, respawned, before its position | PlayerCombatKill | - |
            | play, respawned, before its position | GameEvent WIN_GAME | ClientCommand(PERFORM_RESPAWN) |
            | play, respawned, before its position | Respawn | - |
            | play, respawned, before its position | StartConfiguration | ConfigurationAcknowledged |
            | play, respawned, before its position | (21 ticks) | - |
            | re-configuration | CookieRequest | CookieResponse |
            | re-configuration | KeepAlive | KeepAlive |
            | re-configuration | Ping | Pong |
            | re-configuration | CodeOfConduct | AcceptCodeOfConduct |
            | re-configuration | SelectKnownPacks | SelectKnownPacks |
            | re-configuration | ResourcePackPush | ResourcePack(ACCEPTED), ResourcePack(FAILED_DOWNLOAD) |
            | re-configuration | FinishConfiguration | FinishConfiguration |
            | re-configuration | (21 ticks) | - |
            | re-configuration while dead | CookieRequest | CookieResponse |
            | re-configuration while dead | KeepAlive | KeepAlive |
            | re-configuration while dead | Ping | Pong |
            | re-configuration while dead | CodeOfConduct | AcceptCodeOfConduct |
            | re-configuration while dead | SelectKnownPacks | SelectKnownPacks |
            | re-configuration while dead | ResourcePackPush | ResourcePack(ACCEPTED), ResourcePack(FAILED_DOWNLOAD) |
            | re-configuration while dead | FinishConfiguration | FinishConfiguration |
            | re-configuration while dead | (21 ticks) | - |
            | play after re-configuration, before its position | CookieRequest | CookieResponse |
            | play after re-configuration, before its position | KeepAlive | KeepAlive |
            | play after re-configuration, before its position | Ping | Pong |
            | play after re-configuration, before its position | ResourcePackPush | ResourcePack(ACCEPTED), ResourcePack(FAILED_DOWNLOAD) |
            | play after re-configuration, before its position | PlayerPosition | AcceptTeleportation, PlayerLoaded |
            | play after re-configuration, before its position | ChunkBatchFinished | ChunkBatchReceived |
            | play after re-configuration, before its position | SetHealth 0 | - |
            | play after re-configuration, before its position | PlayerCombatKill | - |
            | play after re-configuration, before its position | GameEvent WIN_GAME | ClientCommand(PERFORM_RESPAWN) |
            | play after re-configuration, before its position | Respawn | - |
            | play after re-configuration, before its position | StartConfiguration | ConfigurationAcknowledged |
            | play after re-configuration, before its position | (21 ticks) | - |
            | play after re-configuration | CookieRequest | CookieResponse |
            | play after re-configuration | KeepAlive | KeepAlive |
            | play after re-configuration | Ping | Pong |
            | play after re-configuration | ResourcePackPush | ResourcePack(ACCEPTED), ResourcePack(FAILED_DOWNLOAD) |
            | play after re-configuration | PlayerPosition | AcceptTeleportation |
            | play after re-configuration | ChunkBatchFinished | ChunkBatchReceived |
            | play after re-configuration | SetHealth 0 | - |
            | play after re-configuration | PlayerCombatKill | - |
            | play after re-configuration | GameEvent WIN_GAME | ClientCommand(PERFORM_RESPAWN) |
            | play after re-configuration | Respawn | - |
            | play after re-configuration | StartConfiguration | ConfigurationAcknowledged |
            | play after re-configuration | (21 ticks) | MovePlayerPosRot, ClientTickEnd |
            | play after re-configuration while dead | CookieRequest | CookieResponse |
            | play after re-configuration while dead | KeepAlive | KeepAlive |
            | play after re-configuration while dead | Ping | Pong |
            | play after re-configuration while dead | ResourcePackPush | ResourcePack(ACCEPTED), ResourcePack(FAILED_DOWNLOAD) |
            | play after re-configuration while dead | PlayerPosition | AcceptTeleportation |
            | play after re-configuration while dead | ChunkBatchFinished | ChunkBatchReceived |
            | play after re-configuration while dead | SetHealth 0 | - |
            | play after re-configuration while dead | PlayerCombatKill | - |
            | play after re-configuration while dead | GameEvent WIN_GAME | ClientCommand(PERFORM_RESPAWN) |
            | play after re-configuration while dead | Respawn | - |
            | play after re-configuration while dead | StartConfiguration | ConfigurationAcknowledged |
            | play after re-configuration while dead | (21 ticks) | MovePlayerPosRot, ClientTickEnd |
            """;

    @Test
    void answersInEveryStateOnTheBuiltInProtocol() throws Exception {
        assertThat(Wire.table()).isEqualTo(EXPECTED);
    }

    @Test
    void answersInEveryStateOnThePreviousProtocol() throws Exception {
        assertThat(onThePreviousProtocol("table")).isEqualTo(EXPECTED);
    }

    @Test
    void returnsTurnReportsAcrossThePreviousProtocolClassLoader() throws Exception {
        assertThat(onThePreviousProtocol("turnReport")).isInstanceOfSatisfying(Bot.TurnReport.class, report -> {
            assertThat(report.status().line()).startsWith("MscTester at ");
            assertThat(report.timing().line("", true)).contains("wall-clock");
        });
    }

    /** Run the static Wire method {@code method} with the previous MCProtocolLib, in its own class loader. */
    static Object onThePreviousProtocol(String method) throws Exception {
        Path protocols = Path.of(System.getProperty("msc.bot.protocols"));
        List<URL> urls = new ArrayList<>();
        urls.add(TestPlayer.class.getProtectionDomain().getCodeSource().getLocation());
        urls.add(Wire.class.getProtectionDomain().getCodeSource().getLocation());
        try (Stream<Path> files = Files.walk(protocols)) {
            for (Path jar : files.filter(p -> p.toString().endsWith(".jar")).sorted().toList()) {
                urls.add(jar.toUri().toURL());
            }
        }
        try (Bots.ChildFirst loader = new Bots.ChildFirst(urls.toArray(URL[]::new), Wire.class.getClassLoader())) {
            assertThat(loader.loadClass(TestPlayer.class.getName()).getMethod("minecraftVersion").invoke(null))
                    .isNotEqualTo(TestPlayer.minecraftVersion());
            var table = loader.loadClass(Wire.class.getName()).getDeclaredMethod(method);
            table.setAccessible(true);
            return table.invoke(null);
        }
    }
}
