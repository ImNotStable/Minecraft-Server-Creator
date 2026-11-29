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
        return field(judges, "one", "two");
    }

    private Path field(List<String> judges, String westBuilder, String eastBuilder) throws IOException {
        Path file = dir.resolve("field.json");
        Files.writeString(file, JSON.toJson(Map.of("coreLib", "core/lib", "output", "out",
                "runs", List.of(run("west", westBuilder), run("east", eastBuilder)), "judges", judges,
                "extraPairs", List.of("east:west"), "briefArea", "0,0 10,10")));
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
        Map<String, Path> paths = packetPaths(field);
        for (BlindPairs.Ballot ballot : pairs.ballots) {
            Path packet = paths.get(ballot.id());
            assertThat(ballot.judge()).isEqualTo("three");
            try (var files = Files.list(packet)) {
                assertThat(files.map(p -> p.getFileName().toString()).toList())
                        .containsExactlyInAnyOrder("A1.png", "A2.png", "B1.png", "B2.png", "question.txt");
            }
            assertThat(Files.readString(packet.resolve("question.txt"))).doesNotContain("west", "east", "three");
            String a = field.runs().get(ballot.a()).label();
            assertThat(Files.readString(packet.resolve("A1.png"))).isEqualTo(a + "-render");
            Files.writeString(field.output().resolve("votes").resolve(ballot.id() + ".json"),
                    JSON.toJson(Map.of("judge", "three", "answer", a.equals("west") ? "A" : "B")));
        }
        VillageReview.deleteTree(paths.values().iterator().next().getParent());
        VillageBenchmark.run("pairs", file, System.out); // Retrying preserves ballots already returned.
        VillageReview.deleteTree(packetPaths(field).values().iterator().next().getParent());
        VillageBenchmark.run("score", file, System.out);
        String report = Files.readString(field.output().resolve("report.md"));
        assertThat(report).contains("| west | 70 | 20 | 10 | 1/2 | fail (cap 50) | **50** |")
                .contains("| east | 0 | 20 | 10 | 1/2 | pass | **30** |")
                .contains("| 10 | 500 | 2 | 1 | 1 | 3 | 40% |");
    }

    private static Map<String, Path> packetPaths(VillageField field) throws IOException {
        Map<String, Path> paths = new java.util.HashMap<>();
        for (String line : Files.readAllLines(field.output().resolve("assignments.jsonl"))) {
            Map<?, ?> row = JSON.fromJson(line, Map.class);
            paths.put((String) row.get("packet"), Path.of((String) row.get("path")));
        }
        return paths;
    }

    @Test void packetsLiveOutsideTheOutputSoAJudgeCannotReachLabelsOrBuilders() throws IOException {
        VillageField field = VillageField.load(field(List.of("three")));
        Path packets = new BlindPairs(field).prepare();
        try {
            Path output = field.output().toAbsolutePath().normalize();
            Path root = packets.toAbsolutePath().normalize();
            assertThat(root.startsWith(output) || output.startsWith(root)).isFalse();
            try (var files = Files.walk(packets)) {
                assertThat(files.filter(Files::isRegularFile).map(p -> p.getFileName().toString()).distinct())
                        .containsExactlyInAnyOrder("A1.png", "A2.png", "B1.png", "B2.png", "question.txt");
            }
            assertThat(packetPaths(field).values()).allMatch(p -> p.getParent().equals(packets));
            assertThat(field.output().resolve("packets")).doesNotExist();
        } finally {
            VillageReview.deleteTree(packets);
        }
    }

    @Test void aJudgeOfTheSameModelFamilyAsABuilderIsNeverUsed() throws IOException {
        Path file = field(List.of("claude-opus-5-5-20261101", "opus", "gpt-9"), "claude-opus-5-5", "two");
        assertThat(new BlindPairs(VillageField.load(file)).ballots).extracting(BlindPairs.Ballot::judge)
                .containsOnly("gpt-9");
        Path selfOnly = field(List.of("claude-opus-5-5-20261101", "opus"), "claude-opus-5-5", "two");
        assertThatThrownBy(() -> new BlindPairs(VillageField.load(selfOnly)))
                .hasMessageContaining("no independent judge");
    }

    @Test void aFailingRunIsCappedAtFiftyAndAPassingOneIsNot() {
        var waste = new RunLog.Waste(0, 0, 0, 0, 0, 0);
        var failed = new VillageReview.Evidence("low", "one", "core", 1, 0, "", "", 20, 10, false, waste);
        var passed = new VillageReview.Evidence("high", "two", "core", 1, 1, "", "", 20, 10, true, waste);
        // No games: both get 35 looks, so 65 before the cap.
        String report = VillageBenchmark.report(List.of(failed, passed), new int[][]{{0, 0}, {0, 0}});
        assertThat(report).contains("| low | 35 | 20 | 10 | 0/1 | fail (cap 50) | **50** |")
                .contains("| high | 35 | 20 | 10 | 1/1 | pass | **65** |");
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
        VillageReview.deleteTree(pairs.prepare());
        assertThatThrownBy(pairs::wins).hasMessageContaining("missing vote");
        Path vote = pairs.votes().resolve(pairs.ballots.getFirst().id() + ".json");
        Files.writeString(vote, JSON.toJson(Map.of("judge", "one", "answer", "A")));
        assertThatThrownBy(pairs::wins).hasMessageContaining("assigned independent judge");
        Files.writeString(vote, JSON.toJson(Map.of("judge", "three", "answer", "Both look similar")));
        assertThatThrownBy(() -> VillageBenchmark.run("score", file, System.out)).hasMessageContaining("A or B");
        assertThat(field.output().resolve("report.md")).doesNotExist();
    }

    @Test void savedVotesMustMatchTheOrderedPairAndTheAssignedJudge() throws IOException {
        VillageField f = VillageField.load(field(List.of("three")));
        Path saved = dir.resolve("judgements.jsonl");
        VillageField cached = new VillageField(f.coreLib(), f.output(), f.runs(), f.judges(), f.extraPairs(), saved,
                f.briefArea());
        String west = new BlindPairs(cached).fingerprints.get(0);
        String east = new BlindPairs(cached).fingerprints.get(1);
        Files.write(saved, List.of(vote("west", "east", "three", "A", west, east), vote("east", "west", "one", "B", east, west)));
        assertThatThrownBy(() -> new BlindPairs(cached).wins()).hasMessageContaining("missing vote");
        Files.writeString(saved, vote("east", "west", "three", "A", east, west) + "\n", java.nio.file.StandardOpenOption.APPEND);
        assertThat(VillageBenchmark.looks(new BlindPairs(cached).wins())).containsExactly(35, 35);
    }

    @Test void savedVotesForOtherImagesOrAnotherQuestionAreIgnored() throws IOException {
        VillageField f = VillageField.load(field(List.of("three")));
        Path saved = dir.resolve("judgements.jsonl");
        VillageField cached = new VillageField(f.coreLib(), f.output(), f.runs(), f.judges(), f.extraPairs(), saved,
                f.briefArea());
        String west = new BlindPairs(cached).fingerprints.get(0);
        String east = new BlindPairs(cached).fingerprints.get(1);
        // Old images (a re-review renders new ones), another question, and the archive's hashless format.
        Files.write(saved, List.of(vote("west", "east", "three", "A", "old", east),
                vote("east", "west", "three", "A", east, west).replace(BlindPairs.QUESTION_HASH, "judge.py prompt"),
                JSON.toJson(Map.of("a", "east", "b", "west", "judge", "three", "answer", "A"))));
        assertThatThrownBy(() -> new BlindPairs(cached).wins()).hasMessageContaining("missing vote");
        Files.write(saved, List.of(vote("west", "east", "three", "A", west, east), vote("east", "west", "three", "A", east, west)));
        assertThat(new BlindPairs(cached).wins()).isDeepEqualTo(new int[][]{{0, 1}, {1, 0}});
    }

    private static String vote(String a, String b, String judge, String answer, String imagesA, String imagesB) {
        return JSON.toJson(Map.of("a", a, "b", b, "judge", judge, "answer", "Some detail.\n**" + answer + "**",
                "imagesA", imagesA, "imagesB", imagesB, "question", BlindPairs.QUESTION_HASH));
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
