package io.github.imnotstable.msc.bench.village;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import io.github.imnotstable.msc.bench.check.Check;
import io.github.imnotstable.msc.bench.check.CheckResult;
import io.github.imnotstable.msc.bench.run.ResultsFile;
import io.github.imnotstable.msc.bench.run.RunRecord;
import io.github.imnotstable.msc.bench.task.TaskLoader;
import io.github.imnotstable.msc.buildlogic.RepoFiles;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The game field's review steps with a fake core (ADR 0149): no server, no model. */
class GameReviewTest {
    @TempDir Path dir;
    private static final Gson JSON = new Gson();

    static RunRecord record(String mode, int repeat, boolean won) {
        List<CheckResult> checks = new ArrayList<>();
        GameReview.PLAY.keySet().forEach(name -> checks.add(new CheckResult(name, !name.equals(GameReview.WIN) || won, "")));
        checks.set(1, CheckResult.fail(checks.get(1).name(), "HUD FINDING")); // HUD 10 lost
        return new RunRecord(GameField.TASK, "game", mode, repeat, "2026-11-29T12:00:00Z", won, 0, false, 0, null, null,
                null, checks);
    }

    private static JsonArray text(String text) {
        return JSON.toJsonTree(List.of(Map.of("type", "text", "text", text))).getAsJsonArray();
    }

    private GameReview.Evidence collect(String source, List<String> calls, List<Map<String, ?>> renders) throws IOException {
        VillageReview.Tools core = (name, args) -> {
            calls.add(name);
            return switch (name) {
                case "msc_status" -> {
                    assertThat(args).isEqualTo(Map.of("source", true));
                    yield text(source);
                }
                case "player_test" -> {
                    assertThat(args).isEqualTo(Map.of("actions", List.of("wait 60"), "leave", true));
                    yield text("MscTester at 0.50,-60.00,0.50 yaw 0 pitch 0 on ground, health 20.0, food 20\n"
                            + "MscTester at 10.50,-60.00,-3.20 yaw 90 pitch 0 on ground, health 20.0, food 20");
                }
                case "world_render" -> {
                    renders.add(args);
                    yield JSON.toJsonTree(List.of(Map.of("type", "text", "text", "caption"),
                            Map.of("type", "image", "mimeType", "image/png", "data", "AQI="))).getAsJsonArray();
                }
                default -> text("ok");
            };
        };
        GameReview.collect(new GameField.Run("west", "first", dir.resolve("results.jsonl"), "toolset-1"), dir,
                record("toolset", 1, false), dir, core);
        return JSON.fromJson(Files.readString(dir.resolve("evidence.json")), GameReview.Evidence.class);
    }

    @Test void rendersAFixedBoxAndTheEyeViewAroundWhereThePlayerJoined() throws IOException {
        List<String> calls = new ArrayList<>();
        List<Map<String, ?>> renders = new ArrayList<>();
        GameReview.Evidence evidence = collect("source review (2 findings in your plugin or mod code, ...):\n- a\n- b",
                calls, renders);
        assertThat(calls).containsExactly("msc_status", "server_start", "player_test", "world_render", "world_render");
        assertThat(renders.getFirst()).isEqualTo(Map.of("region", "-38,-84,-52 57,-21,43", "view", "iso", "size", 1024,
                "entities", true));
        assertThat(renders.getLast()).isEqualTo(Map.of("region", "-38,-84,-52 57,-21,43", "view",
                "eye 10.50,-58.38,-3.20 yaw 90 pitch 15", "size", 1024, "entities", true));
        assertThat(evidence.findings()).isEqualTo(2);
        assertThat(evidence.code()).isEqualTo(6);
        assertThat(evidence.playTotal()).isEqualTo(25); // build 5, idle 10, restart 10; HUD and win failed
        assertThat(evidence.won()).isFalse();
        assertThat(evidence.renderSha256()).isEqualTo(GameReview.sha256(dir.resolve("render.png")))
                .isEqualTo(evidence.eyeSha256());
    }

    @Test void playPointsNameTheShippedGameBriefChecksInOrder() throws IOException {
        assertThat(TaskLoader.load(RepoFiles.dir("bundledTasks", "msc-bench/tasks").resolve(GameField.TASK)).checks())
                .extracting(Check::name).containsExactlyElementsOf(GameReview.PLAY.keySet());
        assertThat(GameReview.PLAY.values().stream().mapToInt(Integer::intValue).sum()).isEqualTo(55);
        assertThat(GameReview.JAR).isEqualTo("build/libs/arena-1.0.0.jar");
    }

    @Test void refusesAnAttemptWhoseChecksNoLongerMatchThePlayPoints() {
        RunRecord renamed = new RunRecord(GameField.TASK, "game", "toolset", 1, "", true, 0, false, 0, null, null, null,
                List.of(CheckResult.pass("project builds", "")));
        VillageReview.Tools core = (name, args) -> name.equals("world_render")
                ? JSON.toJsonTree(List.of(Map.of("type", "image", "mimeType", "image/png", "data", "AQI="))).getAsJsonArray()
                : text(name.equals("msc_status") ? "source review: no findings" : "MscTester at 0.50,-60.00,0.50 yaw 0 pitch 0");
        assertThatThrownBy(() -> GameReview.collect(new GameField.Run("west", "first", dir.resolve("results.jsonl"),
                "toolset-1"), dir, renamed, dir, core)).hasMessageContaining("differ from GameReview.PLAY");
    }

    @Test void codeIsTenLessTwoPerFindingAndNeverBelowZero() throws IOException {
        assertThat(collect("source review: no findings", new ArrayList<>(), new ArrayList<>()).code()).isEqualTo(10);
        assertThat(collect("source review (7 findings in your plugin or mod code", new ArrayList<>(), new ArrayList<>())
                .code()).isZero();
        assertThatThrownBy(() -> GameReview.findings("source review: no src/main/java in /x"))
                .hasMessageContaining("no source review");
    }

    @Test void readsTheAttemptsPlayChecksFromItsResults() throws IOException {
        Path results = dir.resolve("results.jsonl");
        ResultsFile.append(results, record("toolset", 1, false));
        ResultsFile.append(results, new RunRecord("other", "code", "toolset", 1, "", true, 0, false, 0, null, null, null,
                List.of()));
        ResultsFile.append(results, record("toolset", 1, true));
        ResultsFile.append(results, record("baseline", 1, false));
        assertThat(GameReview.record(new GameField.Run("a", "m", results, "toolset-1")).passed()).isTrue();
        assertThat(GameReview.record(new GameField.Run("a", "m", results, "toolset-1-try2")).passed()).isTrue();
        assertThat(GameReview.record(new GameField.Run("a", "m", results, "baseline-1")).passed()).isFalse();
        assertThatThrownBy(() -> GameReview.record(new GameField.Run("a", "m", results, "toolset-2")))
                .hasMessageContaining("no game-brief attempt toolset-2");
    }

    @Test void putsTheCheckedJarWhereServerStartLooksAndRefusesARunThatNeverBuilt() throws IOException {
        assertThatThrownBy(() -> GameReview.serverJar(dir)).hasMessageContaining("leave it out of the game field");
        Files.createDirectories(dir.resolve(GameReview.JAR).getParent());
        Files.writeString(dir.resolve(GameReview.JAR), "jar");
        Files.createDirectories(dir.resolve("run"));
        Files.writeString(dir.resolve("run/server.jar"), "older dev_cycle jar");
        GameReview.serverJar(dir);
        assertThat(dir.resolve("run/server.jar")).hasContent("jar");
    }
}
