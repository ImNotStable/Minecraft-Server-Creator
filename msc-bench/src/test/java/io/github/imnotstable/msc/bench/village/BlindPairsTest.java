package io.github.imnotstable.msc.bench.village;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.google.gson.Gson;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BlindPairsTest {
    @TempDir Path dir;
    private static final Gson JSON = new Gson();

    private Path field(List<String> judges) throws IOException {
        Path file = dir.resolve("field.json");
        Files.writeString(file, JSON.toJson(Map.of("coreLib", "core/lib", "output", "out",
                "runs", List.of(run("west", "one"), run("east", "two")), "judges", judges,
                "extraPairs", List.of("east:west"))));
        for (VillageField.Run run : VillageField.load(file).runs()) {
            Path review = Files.createDirectories(dir.resolve("out/reviews").resolve(run.label()));
            Files.writeString(review.resolve("render.png"), run.label() + "-render");
            Files.writeString(review.resolve("tour.png"), run.label() + "-tour");
            VillageReview.Evidence evidence = new VillageReview.Evidence(run.label(), run.builder(),
                    dir.resolve("core/lib").toString(), 2, 1, "summary", "", 20, 10, !run.label().equals("west"),
                    new RunLog.Waste(10, 500, 2, 1, 1, 3));
            Files.writeString(review.resolve("evidence.json"), JSON.toJson(evidence));
        }
        return file;
    }

    private static Map<String, String> run(String label, String model) {
        return Map.of("label", label, "builder", model, "log", "logs/" + label, "workspace", "worlds/" + label);
    }

    @Test void usesTheArchivedJudgeRingForAnEighteenRunField() {
        var ring = new java.util.ArrayList<>(java.util.stream.IntStream.range(0, 18).boxed().toList());
        VillageRing.shuffle(ring);
        assertThat(ring).containsExactly(5, 11, 16, 12, 13, 4, 9, 1, 7, 2, 6, 15, 17, 3, 8, 14, 10, 0);
    }

    @Test void writesTwoAnonymousPacketsAndScoresTheirReturnedVotes() throws IOException {
        Path file = field(List.of("one", "two", "three"));
        VillageField field = VillageField.load(file);
        VillageBenchmark.run("pairs", file, System.out);
        BlindPairs pairs = new BlindPairs(field);
        assertThat(pairs.ballots).hasSize(2);
        for (BlindPairs.Ballot ballot : pairs.ballots) {
            Path packet = field.output().resolve("packets").resolve(ballot.id());
            assertThat(ballot.judge()).isEqualTo("three");
            try (var files = Files.list(packet)) {
                assertThat(files.map(p -> p.getFileName().toString()).toList())
                        .containsExactlyInAnyOrder("A1.png", "A2.png", "B1.png", "B2.png", "question.txt");
            }
            assertThat(Files.readString(packet.resolve("question.txt"))).doesNotContain("west", "east", "three");
            String a = field.runs().get(ballot.a()).label();
            assertThat(Files.readString(packet.resolve("A1.png"))).isEqualTo(a + "-render");
            Files.writeString(packet.resolve("vote.json"),
                    JSON.toJson(Map.of("judge", "three", "answer", a.equals("west") ? "A" : "B")));
        }
        VillageBenchmark.run("pairs", file, System.out); // Retrying preserves ballots already returned.
        VillageBenchmark.run("score", file, System.out);
        String report = Files.readString(field.output().resolve("report.md"));
        assertThat(report).contains("| west | 70 | 20 | 10 | 1/2 | fail (cap 50) | **50** |")
                .contains("| east | 0 | 20 | 10 | 1/2 | pass | **30** |")
                .contains("| 10 | 500 | 2 | 1 | 1 | 3 | 40% |");
    }

    @Test void noIndependentJudgeRefusesThePairBeforeAnyPacketsArePublished() throws IOException {
        Path file = field(List.of("ONE", "two"));
        assertThatThrownBy(() -> VillageBenchmark.run("pairs", file, System.out))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("no independent judge");
        assertThat(dir.resolve("out/packets")).doesNotExist();
    }

    @Test void missingInvalidAndSelfVotesCannotPublishScores() throws IOException {
        Path file = field(List.of("three"));
        VillageField field = VillageField.load(file);
        BlindPairs pairs = new BlindPairs(field);
        pairs.prepare();
        assertThatThrownBy(pairs::wins).hasMessageContaining("missing vote");
        Path vote = field.output().resolve("packets").resolve(pairs.ballots.getFirst().id()).resolve("vote.json");
        Files.writeString(vote, JSON.toJson(Map.of("judge", "one", "answer", "A")));
        assertThatThrownBy(pairs::wins).hasMessageContaining("assigned independent judge");
        Files.writeString(vote, JSON.toJson(Map.of("judge", "three", "answer", "Both look similar")));
        assertThatThrownBy(() -> VillageBenchmark.run("score", file, System.out)).hasMessageContaining("A or B");
        assertThat(field.output().resolve("report.md")).doesNotExist();
    }

    @Test void savedVotesMustMatchTheOrderedPairAndTheAssignedJudge() throws IOException {
        VillageField f = VillageField.load(field(List.of("three")));
        Path saved = dir.resolve("judgements.jsonl");
        VillageField cached = new VillageField(f.coreLib(), f.output(), f.runs(), f.judges(), f.extraPairs(), saved);
        Files.write(saved, List.of(vote("west", "east", "three", "A"), vote("east", "west", "one", "B")));
        assertThatThrownBy(() -> new BlindPairs(cached).wins()).hasMessageContaining("missing vote");
        Files.writeString(saved, vote("east", "west", "three", "A") + "\n", java.nio.file.StandardOpenOption.APPEND);
        assertThat(VillageBenchmark.looks(new BlindPairs(cached).wins())).containsExactly(35, 35);
    }

    private static String vote(String a, String b, String judge, String answer) {
        return JSON.toJson(Map.of("a", a, "b", b, "judge", judge, "answer", "Some detail.\n**" + answer + "**"));
    }

    @Test void scoreNamesDivergentRunsAndClosePairsYetToMeet() {
        var waste = new RunLog.Waste(0, 0, 0, 0, 0, 0);
        var a = new VillageReview.Evidence("a", "same", "core", 1, 1, "", "", 20, 10, true, waste);
        var b = new VillageReview.Evidence("b", "same", "core", 1, 1, "", "", 20, 10, true, waste);
        var c = new VillageReview.Evidence("c", "other", "core", 1, 1, "", "", 20, 10, true, waste);
        String report = VillageBenchmark.report(List.of(a, b, c), new int[][]{{0, 2, 0}, {0, 0, 0}, {0, 2, 0}});
        assertThat(report).contains("Third run needed for same (looks 70 and 0)", "Close, unjudged pair: a:c");
    }
}
