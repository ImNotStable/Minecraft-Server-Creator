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
record VillageField(Path coreLib, Path output, List<Run> runs, List<String> judges, List<String> extraPairs, Path judgements,
                    Area briefArea) {
    record Run(String label, String builder, Path workspace, Path log) {}

    /** The brief's land (savanna) on this field's seed: x and z bounds a building's centre must fall in. */
    record Area(int minX, int minZ, int maxX, int maxZ) {
        static Area parse(String value) {
            String[] corners = value.strip().split("\\s+");
            if (corners.length == 2) {
                String[] a = corners[0].split(",", -1);
                String[] b = corners[1].split(",", -1);
                if (a.length == 2 && b.length == 2) {
                    try {
                        int x1 = Integer.parseInt(a[0]);
                        int z1 = Integer.parseInt(a[1]);
                        int x2 = Integer.parseInt(b[0]);
                        int z2 = Integer.parseInt(b[1]);
                        return new Area(Math.min(x1, x2), Math.min(z1, z2), Math.max(x1, x2), Math.max(z1, z2));
                    } catch (NumberFormatException ignored) {
                        // Falls through to the usage message.
                    }
                }
            }
            throw new IllegalArgumentException("briefArea must be \"x1,z1 x2,z2\" block coordinates: " + value);
        }

        /** Whether a region's centre lies inside; works on doubled coordinates to stay in integers. */
        boolean holdsCentreOf(long doubledX, long doubledZ) {
            return doubledX >= 2L * minX && doubledX <= 2L * maxX && doubledZ >= 2L * minZ && doubledZ <= 2L * maxZ;
        }
    }

    /**
     * Whether two canonical model ids may name the same model: one contains the other, so a dated snapshot
     * (claude-opus-5-5-20261101) or a short alias (opus) still counts as claude-opus-5-5. Errs toward "same".
     */
    static boolean sameModel(String a, String b) {
        return a.contains(b) || b.contains(a);
    }

    static VillageField load(Path file) throws IOException {
        JsonElement tree = StrictJson.parse(Files.readString(file), file.toString());
        if (!tree.isJsonObject()) {
            throw new IllegalArgumentException("expected a village field object in " + file);
        }
        UserJson json = UserJson.of(tree.getAsJsonObject(), "field ", Keys.of("coreLib", "output", "runs",
                "judges", "extraPairs", "judgements", "briefArea"));
        json.require("coreLib", "output", "judges", "runs", "briefArea");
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
                        ? resolve(base, json.path("judgements", null)) : null,
                Area.parse(json.exactString("briefArea", null)));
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
