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

/** One fixed core and the saved inputs of every entrant. Paths are relative to the field file. */
record VillageField(Path coreLib, Path output, List<Run> runs, List<String> judges, List<String> extraPairs, Path judgements) {
    record Run(String label, String builder, Path workspace, Path log) {}

    static VillageField load(Path file) throws IOException {
        JsonElement tree = StrictJson.parse(Files.readString(file), file.toString());
        if (!tree.isJsonObject()) {
            throw new IllegalArgumentException("expected a village field object in " + file);
        }
        UserJson json = UserJson.of(tree.getAsJsonObject(), "field ", Keys.of("coreLib", "output", "runs",
                "judges", "extraPairs", "judgements"));
        json.require("coreLib", "output", "judges", "runs");
        Path base = file.toAbsolutePath().getParent();
        Path output = resolve(base, json.path("output", null));
        List<Run> runs = new ArrayList<>();
        Set<String> labels = new HashSet<>();
        for (UserJson entry : json.exactObjects("runs", Keys.of("label", "builder", "workspace", "log"))) {
            entry.require("label", "builder", "workspace", "log");
            String label = entry.exactString("label", null);
            if (!label.matches("[A-Za-z0-9][A-Za-z0-9_-]*") || !labels.add(label.toLowerCase(Locale.ROOT))) {
                throw new IllegalArgumentException("each run needs a unique alphanumeric label (also allows - and _)");
            }
            String builder = model(entry.exactString("builder", null));
            Path workspace = resolve(base, entry.path("workspace", null));
            if (output.startsWith(workspace)) {
                throw new IllegalArgumentException("field output must be outside each saved workspace");
            }
            runs.add(new Run(label, builder, workspace, resolve(base, entry.path("log", null))));
        }
        List<String> judges = json.exactStrings("judges").stream().map(VillageField::model).distinct().toList();
        if (runs.size() < 2 || judges.isEmpty()) {
            throw new IllegalArgumentException("a village field needs at least two runs and one judge");
        }
        return new VillageField(resolve(base, json.path("coreLib", null)), output, List.copyOf(runs),
                judges, json.exactStrings("extraPairs", List.of()), json.has("judgements")
                        ? resolve(base, json.path("judgements", null)) : null);
    }

    private static String model(String value) {
        if (value.isBlank() || !value.equals(value.strip())) {
            throw new IllegalArgumentException("use a nonblank canonical model ID without surrounding spaces");
        }
        return value.toLowerCase(Locale.ROOT);
    }

    private static Path resolve(Path base, String value) {
        if (value.isBlank()) {
            throw new IllegalArgumentException("a village field path is empty");
        }
        return base.resolve(value).normalize();
    }
}
