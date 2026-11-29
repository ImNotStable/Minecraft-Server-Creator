package io.github.imnotstable.msc.bench.check;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import com.google.gson.JsonParser;
import io.github.imnotstable.msc.bench.UserJson;
import io.github.imnotstable.msc.process.rcon.RconClient;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A player check's {@code scriptFile}: the agent's own playthrough, replayed only when it plays (ADR 0144). */
class PlayedScriptTest {

    @TempDir
    Path dir;

    @Test
    void skipsBlankLinesAndCommentsAndKeepsActions() throws IOException {
        Path file = dir.resolve("playthrough.txt");
        Files.writeString(file, "# win the round\r\n\nlook 90 0\n  forward 40 sprint  \nsay gg\nclick 3\n");

        assertThat(PlayerCheck.playedScript(file)).containsExactly("look 90 0", "forward 40 sprint", "say gg",
                "click 3");
    }

    @Test
    void refusesLinesThatSkipPlay() throws IOException {
        for (String line : new String[] {"tp 0 -60 0", "TP 1 2 3", "/game restart", "say /kill", "say  /op Steve",
                "click Win now", "click 3x"}) {
            Path file = dir.resolve("p.txt");
            Files.writeString(file, "wait 20\n" + line + "\n");

            assertThatThrownBy(() -> PlayerCheck.playedScript(file)).as(line).hasMessageContaining("skips play");
        }
    }

    @Test
    void refusesAMissingOrEmptyFile() throws IOException {
        assertThatThrownBy(() -> PlayerCheck.playedScript(dir.resolve("none.txt")))
                .hasMessageContaining("no script file");
        Path empty = dir.resolve("empty.txt");
        Files.writeString(empty, "# nothing\n\n");
        assertThatThrownBy(() -> PlayerCheck.playedScript(empty)).hasMessageContaining("no actions");
    }

    @Test
    void aCheckTakesScriptOrScriptFileNotBoth() {
        String both = """
                {"type":"player","jar":"a.jar","script":["wait 1"],"scriptFile":"p.txt","expect":["x"]}""";

        assertThatThrownBy(() -> Checks.parse(UserJson.of(JsonParser.parseString(both).getAsJsonObject(), "check.",
                Checks.KEYS), dir)).hasMessageContaining("not both");
    }

    @Test
    void aRefusedScriptFailsTheCheckBeforeAnyServerStarts() throws IOException {
        Files.createDirectories(dir.resolve("build"));
        Files.writeString(dir.resolve("build/game.jar"), "stands in for the server jar");
        Files.writeString(dir.resolve("playthrough.txt"), "tp 0 -60 40\n");
        String json = """
                {"type":"player","jar":"build/game.jar","command":["no-such-program"],"scriptFile":"playthrough.txt",
                 "expect":["x"]}""";
        Check check = Checks.parse(UserJson.of(JsonParser.parseString(json).getAsJsonObject(), "check.", Checks.KEYS),
                dir);

        CheckResult result = check.run(new CheckContext() {
            @Override
            public Path workspace() {
                return dir;
            }

            @Override
            public Map<String, String> placeholders() {
                return Map.of("serverPort", "1");
            }

            @Override
            public RconClient rcon() {
                throw new UnsupportedOperationException("a player check uses no RCON");
            }
        });

        assertThat(result.passed()).isFalse();
        assertThat(result.detail()).contains("skips play");
        assertThat(dir.resolve(PlayerCheck.SERVER_DIR)).doesNotExist();
    }

    @Test
    void aQuickWinFailsTheMinimumPlayTimeEvenPaddedWithWaits() {
        String quick = "forward 100: moved 21.60 blocks\nuntil chat Score: you win: seen at tick 4 (0.2s)\n";
        String padded = "wait 1200: waited 60.0s\nwait 1200: waited 60.0s\n" + quick;

        assertThat(PlayerCheck.tooShort(PlayerCheck.playSeconds(5.3, quick), 30))
                .isEqualTo("the playthrough wins in 5 s of play (wait and until time not counted); the brief asks for"
                        + " a round of at least 30 s of play");
        assertThat(PlayerCheck.playSeconds(125.3, padded)).isCloseTo(5.1, within(0.01));
        assertThat(PlayerCheck.tooShort(PlayerCheck.playSeconds(125.3, padded), 30)).contains("wins in 5 s");
    }

    @Test
    void aLongEnoughWalkPassesAndAMissedUntilStillCountsAsIdle() {
        String walk = "forward 800: moved 172.80 blocks\nuntil chat won max 200: not seen in 200 ticks; heard nothing\n";

        assertThat(PlayerCheck.playSeconds(50.2, walk)).isCloseTo(40.2, within(0.01));
        assertThat(PlayerCheck.tooShort(PlayerCheck.playSeconds(50.2, walk), 30)).isNull();
    }

    @Test
    void minSecondsNeedsAScriptFile() {
        String json = """
                {"type":"player","jar":"a.jar","script":["wait 1"],"minSeconds":30,"expect":["x"]}""";

        assertThatThrownBy(() -> Checks.parse(UserJson.of(JsonParser.parseString(json).getAsJsonObject(), "check.",
                Checks.KEYS), dir)).hasMessageContaining("\"minSeconds\" needs \"scriptFile\"");
    }
}
