package io.github.imnotstable.msc.bench.village;

import com.google.gson.JsonElement;
import io.github.imnotstable.msc.bench.StrictJson;
import io.github.imnotstable.msc.bench.UserJson;
import io.github.imnotstable.msc.bench.UserJson.Keys;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * A game field (ADR 0148): the village field's core, judges and output, with each run named by its task bench
 * {@code results.jsonl} and attempt folder instead of a saved workspace and log. Paths are relative to the field file.
 */
record GameField(Path coreLib, Path output, List<Run> runs, List<String> judges, List<String> extraPairs, Path judgements) {
    /** The task whose attempts a game field scores. */
    static final String TASK = "game-brief";

    /** {@code attempt} is the attempt folder's name under {@code attempts/game-brief/}, such as {@code toolset-1}. */
    record Run(String label, String builder, Path results, String attempt) {
        Path workspace() {
            return results.getParent().resolve("attempts").resolve(TASK).resolve(attempt).resolve("workspace");
        }
    }

    static GameField load(Path file) throws IOException {
        JsonElement tree = StrictJson.parse(Files.readString(file), file.toString());
        if (!tree.isJsonObject()) {
            throw new IllegalArgumentException("expected a game field object in " + file);
        }
        UserJson json = UserJson.of(tree.getAsJsonObject(), "field ", Keys.of("coreLib", "output", "runs",
                "judges", "extraPairs", "judgements"));
        json.require("coreLib", "output", "judges", "runs");
        Path base = file.toAbsolutePath().getParent();
        Path output = VillageField.resolve(base, json.path("output", null));
        List<Run> runs = new ArrayList<>();
        Set<String> labels = new HashSet<>();
        for (UserJson entry : json.exactObjects("runs", Keys.of("label", "builder", "results", "attempt"))) {
            entry.require("label", "builder", "results", "attempt");
            String label = entry.exactString("label", null);
            if (!label.matches("[A-Za-z0-9][A-Za-z0-9_-]*") || !labels.add(label.toLowerCase(Locale.ROOT))) {
                throw new IllegalArgumentException("each run needs a unique alphanumeric label (also allows - and _)");
            }
            String attempt = entry.exactString("attempt", null);
            if (!attempt.matches("[A-Za-z0-9][A-Za-z0-9_-]*")) {
                throw new IllegalArgumentException("attempt is an attempt folder name, such as toolset-1: " + attempt);
            }
            Run run = new Run(label, VillageField.model(entry.exactString("builder", null)),
                    VillageField.resolve(base, entry.path("results", null)), attempt);
            if (output.startsWith(run.workspace())) {
                throw new IllegalArgumentException("field output must be outside each saved workspace");
            }
            runs.add(run);
        }
        List<String> judges = json.exactStrings("judges").stream().map(VillageField::model).distinct().toList();
        if (runs.size() < 2 || judges.isEmpty()) {
            throw new IllegalArgumentException("a game field needs at least two runs and one judge");
        }
        return new GameField(VillageField.resolve(base, json.path("coreLib", null)), output, List.copyOf(runs), judges,
                json.exactStrings("extraPairs", List.of()), json.has("judgements")
                        ? VillageField.resolve(base, json.path("judgements", null)) : null);
    }

    /** The same field as BlindPairs reads it; it uses labels, builders, judges and output only. */
    VillageField pairsField() {
        return new VillageField(coreLib, output, runs.stream()
                .map(r -> new VillageField.Run(r.label(), r.builder(), r.workspace(), r.results())).toList(),
                judges, extraPairs, judgements, null);
    }
}
