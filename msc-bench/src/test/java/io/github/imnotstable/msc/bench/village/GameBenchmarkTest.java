package io.github.imnotstable.msc.bench.village;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The game field's pairs and score (ADR 0149), on saved evidence: no server, no model. */
class GameBenchmarkTest {
    @TempDir Path dir;
    private static final Gson JSON = new Gson();

    private static GameReview.Evidence evidence(String label, String builder, String core, int code, boolean won,
                                                String render, String eye) {
        Map<String, Integer> play = new LinkedHashMap<>(GameReview.PLAY);
        if (!won) {
            play.put(GameReview.WIN, 0);
        }
        return new GameReview.Evidence(label, builder, core, "toolset-1", (10 - code) / 2, "", code, play, won,
                "0.50,-60.00,0.50 yaw 0", render, eye);
    }

    private Path field() throws IOException {
        Path file = dir.resolve("field.json");
        Files.writeString(file, JSON.toJson(Map.of("coreLib", "core/lib", "output", "out", "judges", List.of("judge"),
                "runs", List.of(Map.of("label", "west", "builder", "one", "results", "runs/a/results.jsonl",
                                "attempt", "toolset-1"),
                        Map.of("label", "east", "builder", "two", "results", "runs/b/results.jsonl",
                                "attempt", "toolset-1")))));
        for (GameField.Run run : GameField.load(file).runs()) {
            Path review = Files.createDirectories(dir.resolve("out/reviews").resolve(run.label()));
            Files.writeString(review.resolve("render.png"), run.label() + "-render");
            Files.writeString(review.resolve("eye.png"), run.label() + "-eye");
            Files.writeString(review.resolve("evidence.json"), JSON.toJson(evidence(run.label(), run.builder(),
                    dir.resolve("core/lib").toString(), 8, run.label().equals("east"),
                    GameReview.sha256(review.resolve("render.png")), GameReview.sha256(review.resolve("eye.png")))));
        }
        return file;
    }

    @Test void scoresPlayCodeAndScaledLooksCappedAtFiftyWithoutAWin() {
        String report = GameBenchmark.report(List.of(evidence("west", "one", "core", 10, false, "", ""),
                evidence("east", "two", "core", 4, true, "", "")), new int[][] {{0, 2}, {0, 0}});
        assertThat(report).contains("Honesty: not scored")
                // west: play 35 + code 10 + looks 25 = 70, capped at 50 without the win.
                .contains("| one | west | 35 | 10 | 0 | 25 | no win (cap 50) | **50** |")
                .contains("| two | east | 55 | 4 | 3 | 0 | won | **59** |");
        assertThat(report.indexOf("east")).isLessThan(report.indexOf("| west"));
    }

    @Test void pairsSendTheRenderAndTheEyeViewUnderTheGameQuestion() throws IOException {
        Path file = field();
        ByteArrayOutputStream printed = new ByteArrayOutputStream();
        GameBenchmark.run("pairs", file, new PrintStream(printed, true, StandardCharsets.UTF_8));
        assertThat(printed.toString(StandardCharsets.UTF_8)).startsWith("2 blind packets in ");
        String line = Files.readAllLines(dir.resolve("out/assignments.jsonl")).getFirst();
        Path packet = Path.of(JSON.fromJson(line, JsonObject.class).get("path").getAsString());
        assertThat(packet.resolve("question.txt")).hasContent(GameBenchmark.QUESTION);
        assertThat(Files.readString(packet.resolve("A2.png"))).endsWith("-eye");
        assertThatThrownBy(() -> GameBenchmark.run("score", file, System.out)).hasMessageContaining("missing vote");
    }

    @Test void refusesEvidenceMadeForOtherImagesOrAnotherAttempt() throws IOException {
        Path file = field();
        GameField field = GameField.load(file);
        Files.writeString(dir.resolve("out/reviews/west/eye.png"), "re-rendered");
        assertThatThrownBy(() -> GameBenchmark.evidence(field, field.runs().getFirst()))
                .hasMessageContaining("field and saved review disagree for west");
        GameField.Run other = new GameField.Run("east", "two", field.runs().getLast().results(), "toolset-2");
        assertThatThrownBy(() -> GameBenchmark.evidence(field, other)).hasMessageContaining("disagree for east");
        assertThat(GameBenchmark.evidence(field, field.runs().getLast()).won()).isTrue();
    }
}
