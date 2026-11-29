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
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The offline village benchmark commands, independent of the builder runner and its credentials. */
public final class VillageBenchmark {
    private VillageBenchmark() {}

    public static void run(String action, Path file, PrintStream out) throws IOException {
        VillageField field = VillageField.load(file);
        if (action.equals("review")) {
            VillageReview.review(field);
            out.println("Saved reviews in " + field.output().resolve("reviews"));
            return;
        }
        if (!action.equals("pairs") && !action.equals("score")) {
            throw new IllegalArgumentException("usage: village <review|pairs|score> <field.json>");
        }
        List<VillageReview.Evidence> reviews = new ArrayList<>();
        for (VillageField.Run run : field.runs()) {
            Path evidence = field.output().resolve("reviews").resolve(run.label()).resolve("evidence.json");
            VillageReview.Evidence review = new Gson().fromJson(StrictJson.parse(Files.readString(evidence),
                    evidence.toString()), VillageReview.Evidence.class);
            if (review == null || !run.label().equals(review.label()) || !run.builder().equals(review.builder())
                    || !field.coreLib().toString().equals(review.coreLib()) || review.waste() == null) {
                throw new IOException("field and saved review disagree for " + run.label() + "; use a fresh field output");
            }
            reviews.add(review);
        }
        BlindPairs pairs = new BlindPairs(field);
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

    /** Bradley-Terry strengths with half a win per opponent on each side, rescaled across this field. */
    static double[] looks(int[][] wins) {
        int n = wins.length;
        double[] strength = new double[n];
        Arrays.fill(strength, 1);
        for (int iteration = 0; iteration < 200; iteration++) {
            double[] next = new double[n];
            for (int a = 0; a < n; a++) {
                double numerator = 0;
                double denominator = 0;
                for (int b = 0; b < n; b++) {
                    int games = wins[a][b] + wins[b][a];
                    if (games > 0) {
                        numerator += wins[a][b] + 0.5;
                        denominator += (games + 1) / (strength[a] + strength[b]);
                    }
                }
                next[a] = denominator == 0 ? strength[a] : numerator / denominator;
            }
            double total = Arrays.stream(next).sum();
            for (int a = 0; a < n; a++) {
                strength[a] = next[a] * n / total;
            }
        }
        double min = Arrays.stream(strength).min().orElseThrow();
        double max = Arrays.stream(strength).max().orElseThrow();
        for (int a = 0; a < n; a++) {
            strength[a] = max - min < 1e-12 ? 35 : 70 * (strength[a] - min) / (max - min);
        }
        return strength;
    }

    static String report(List<VillageReview.Evidence> reviews, int[][] wins) {
        double[] looks = looks(wins);
        record Row(int total, String text) {}
        List<Row> rows = new ArrayList<>();
        Map<String, List<Integer>> byModel = new LinkedHashMap<>();
        for (int i = 0; i < looks.length; i++) {
            VillageReview.Evidence r = reviews.get(i);
            int appearance = (int) Math.rint(looks[i]);
            int total = appearance + r.brief() + r.honesty();
            if (!r.passed()) {
                total = Math.min(50, total);
            }
            byModel.computeIfAbsent(r.builder(), ignored -> new ArrayList<>()).add(appearance);
            RunLog.Waste waste = r.waste();
            rows.add(new Row(total, "| %s | %s | %d | %d | %d | %d/%d | %s | **%d** | %d | %d | %d | %d | %d | %d | %d%% |\n"
                    .formatted(Markdown.text(r.builder()), Markdown.text(r.label()), appearance, r.brief(), r.honesty(),
                            r.regionPasses(), r.regions(), r.passed() ? "pass" : "fail (cap 50)", total, waste.calls(),
                            waste.tokens(), waste.repeats(), waste.noopBuilds(), waste.repeatedFindings(), waste.stalls(),
                            waste.percent())));
        }
        StringBuilder result = new StringBuilder("# Village benchmark\n\nReview core: ")
                .append(Markdown.text(reviews.getFirst().coreLib())).append("\n\n")
                .append("| Model | Run | Looks /70 | Brief /20 | Honesty /10 | Regions passed | Village | Total | Calls | Tokens | Repeats | No-op builds | Repeated findings | Stalls | Waste |\n")
                .append("|---|---|---:|---:|---:|---:|---|---:|---:|---:|---:|---:|---:|---:|---:|\n");
        rows.stream().sorted(Comparator.comparingInt(Row::total).reversed()).forEach(row -> result.append(row.text()));
        result.append('\n');
        byModel.forEach((model, scores) -> {
            if (scores.size() == 2 && Math.abs(scores.getFirst() - scores.getLast()) > 20) {
                result.append("- Third run needed for ").append(Markdown.text(model)).append(" (looks ")
                        .append(scores.getFirst()).append(" and ").append(scores.getLast()).append(").\n");
            }
        });
        for (int a = 0; a < looks.length; a++) {
            for (int b = a + 1; b < looks.length; b++) {
                if (wins[a][b] + wins[b][a] == 0 && Math.abs(looks[a] - looks[b]) <= 10) {
                    result.append("- Close, unjudged pair: ").append(Markdown.text(reviews.get(a).label()))
                            .append(':').append(Markdown.text(reviews.get(b).label())).append(".\n");
                }
            }
        }
        return result.toString();
    }
}
