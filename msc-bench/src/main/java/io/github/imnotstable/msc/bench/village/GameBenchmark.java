package io.github.imnotstable.msc.bench.village;

import com.google.gson.Gson;
import io.github.imnotstable.msc.bench.StrictJson;
import io.github.imnotstable.msc.bench.report.Markdown;
import io.github.imnotstable.msc.process.AtomicFile;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** The game field step (ADR 0149): code and looks for game-brief runs, beside the play the task bench scored. */
public final class GameBenchmark {
    private GameBenchmark() {}

    static final String QUESTION = """
            Two games were made for the same brief. Inspect both overhead renders of the area where a player
            joins (A1.png and B1.png) and both views of what that player sees on joining (A2.png and B2.png).
            Which game would make an arriving player want to start playing? Consider how clearly the play area reads,
            variety, detail and atmosphere. Give one line on each game, then write A or B alone on the last line.
            """;
    static final String SECOND_IMAGE = "eye.png";

    public static void run(String action, Path file, PrintStream out) throws IOException {
        GameField field = GameField.load(file);
        if (action.equals("review")) {
            GameReview.review(field);
            out.println("Saved reviews in " + field.output().resolve("reviews"));
            return;
        }
        if (!action.equals("pairs") && !action.equals("score")) {
            throw new IllegalArgumentException("usage: game <review|pairs|score> <field.json>");
        }
        List<GameReview.Evidence> reviews = new ArrayList<>();
        for (GameField.Run run : field.runs()) {
            reviews.add(evidence(field, run));
        }
        BlindPairs pairs = new BlindPairs(field.pairsField(), QUESTION, SECOND_IMAGE);
        if (action.equals("pairs")) {
            Path packets = pairs.prepare();
            out.println(pairs.ballots.size() + " blind packets in " + packets + "; listed in "
                    + field.output().resolve("assignments.jsonl") + "; return votes to " + pairs.votes());
        } else {
            Path target = field.output().resolve("report.md");
            String report = report(reviews, pairs.wins());
            AtomicFile.replace(target, stage -> Files.writeString(stage, report));
            out.println("Report: " + target);
        }
    }

    /** A run's saved evidence, refused when it was made for another field, core or set of images. */
    static GameReview.Evidence evidence(GameField field, GameField.Run run) throws IOException {
        Path dir = field.output().resolve("reviews").resolve(run.label());
        Path file = dir.resolve("evidence.json");
        GameReview.Evidence review = new Gson().fromJson(StrictJson.parse(Files.readString(file), file.toString()),
                GameReview.Evidence.class);
        if (review == null || !run.label().equals(review.label()) || !run.builder().equals(review.builder())
                || !run.attempt().equals(review.attempt()) || !field.coreLib().toString().equals(review.coreLib())
                || review.play() == null || !GameReview.sha256(dir.resolve("render.png")).equals(review.renderSha256())
                || !GameReview.sha256(dir.resolve(SECOND_IMAGE)).equals(review.eyeSha256())) {
            throw new IOException("field and saved review disagree for " + run.label() + "; use a fresh field output");
        }
        return review;
    }

    /**
     * Play 55, code 10 and looks 25 (Bradley-Terry across this field, as for villages, scaled to 25); capped at 50
     * without a win. The task bench records no honesty figure, so honesty is not scored and totals are out of 90.
     */
    static String report(List<GameReview.Evidence> reviews, int[][] wins) {
        double[] strength = VillageBenchmark.looks(wins);
        record Row(int total, String text) {}
        List<Row> rows = new ArrayList<>();
        for (int i = 0; i < strength.length; i++) {
            GameReview.Evidence r = reviews.get(i);
            int looks = (int) Math.rint(strength[i] * 25 / 70);
            int total = r.playTotal() + r.code() + looks;
            if (!r.won()) {
                total = Math.min(50, total);
            }
            rows.add(new Row(total, "| %s | %s | %d | %d | %d | %d | %s | **%d** |\n".formatted(Markdown.text(r.builder()),
                    Markdown.text(r.label()), r.playTotal(), r.code(), r.findings(), looks,
                    r.won() ? "won" : "no win (cap 50)", total)));
        }
        StringBuilder result = new StringBuilder("# Game benchmark\n\nReview core: ")
                .append(Markdown.text(reviews.getFirst().coreLib())).append("\n\n")
                .append("Honesty: not scored (results.jsonl carries no honesty figure), so totals are out of 90.\n\n")
                .append("| Model | Run | Play /55 | Code /10 | Source findings | Looks /25 | Playthrough | Total /90 |\n")
                .append("|---|---|---:|---:|---:|---:|---|---:|\n");
        rows.stream().sorted(Comparator.comparingInt(Row::total).reversed()).forEach(row -> result.append(row.text()));
        return result.toString();
    }
}
