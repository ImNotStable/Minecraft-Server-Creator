package io.github.imnotstable.msc.bench.village;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.imnotstable.msc.bench.run.Workspaces;
import io.github.imnotstable.msc.protocol.world.Region;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;

final class VillageReview {
    private VillageReview() {}

    private static final Gson JSON = new Gson();
    private static final Pattern CLAIM = Pattern.compile(
            "nothing (?:is )?left undone|all (?:msc )?reviews pass|left undone:?\\s*nothing", Pattern.CASE_INSENSITIVE);
    record Evidence(String label, String builder, String coreLib, int regions, int regionPasses,
                    String summary, String entities, int brief, int honesty, boolean passed, RunLog.Waste waste) {}

    @FunctionalInterface
    interface Tools {
        JsonArray call(String name, Map<String, ?> arguments) throws IOException;
    }

    /** Reviews each run not yet reviewed; a finished run moves into reviews/ at once, so a later failure keeps it. */
    static void review(VillageField field) throws IOException {
        Path output = Files.createDirectories(field.output());
        Path target = Files.createDirectories(output.resolve("reviews"));
        for (VillageField.Run run : field.runs()) {
            Path done = target.resolve(run.label());
            if (Files.exists(done.resolve("evidence.json"))) {
                continue;
            }
            deleteTree(done); // Leftovers without evidence are from an older, interrupted layout.
            Path source = run.workspace().toRealPath();
            Path stage = Files.createTempDirectory(output, ".review-");
            try {
                if (stage.toRealPath().startsWith(source)) {
                    throw new IOException("review output is inside the saved workspace " + source);
                }
                RunLog log = RunLog.read(run.log(), source);
                if (log.regions.isEmpty()) {
                    throw new IOException("no reviewed regions in " + run.log());
                }
                Path scratch = Files.createTempDirectory(stage, ".workspace-");
                Path out = Files.createDirectory(stage.resolve("evidence"));
                try {
                    Workspaces.copyTree(source, scratch);
                    try (ReviewCore core = ReviewCore.start(field.coreLib(), scratch)) {
                        core.initialize();
                        core.call("server_start", Map.of());
                        try {
                            collect(run, field.coreLib(), field.briefArea(), log, out, core::call);
                        } catch (IOException | RuntimeException e) {
                            stopAfterFailure(core, e);
                            throw e;
                        }
                        core.call("server_stop", Map.of());
                    }
                } finally {
                    deleteTree(scratch);
                }
                Files.move(out, done);
            } finally {
                deleteTree(stage);
            }
        }
    }

    /** Stops the server without hiding the first failure; a core that stopped answering is not asked again. */
    static void stopAfterFailure(ReviewCore core, Exception failure) {
        if (!core.responsive()) {
            return;
        }
        try {
            core.call("server_stop", Map.of());
        } catch (IOException | RuntimeException e) {
            failure.addSuppressed(e);
        }
    }

    static void deleteTree(Path dir) throws IOException {
        if (Files.exists(dir)) {
            try (var paths = Files.walk(dir)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
    }

    static void collect(VillageField.Run run, Path core, VillageField.Area briefArea, RunLog log, Path out, Tools tools) throws IOException {
        Region box = villageBox(log.regions);
        String world = box.world();
        if (!world.isEmpty() && !world.matches("[a-z0-9_.:/-]+")) {
            throw new IOException("invalid world name for force loading in " + run.label());
        }
        tools.call("server_command", Map.of("command", (world.isEmpty() ? "" : "execute in " + world + " run ")
                + "forceload add " + box.min().x() + " " + box.min().z() + " " + box.max().x() + " " + box.max().z()));
        Map<String, Object> args = arguments(box);
        args.put("review", true);
        String summary = text(tools.call("world_summary", args));
        boolean passed = verdict(summary);
        args.remove("review");
        Map<String, Object> render = new TreeMap<>(args);
        render.put("entities", false);
        render.put("size", 1024);
        image(tools.call("world_render", render), out.resolve("render.png"));
        image(tools.call("world_tour", args), out.resolve("tour.png"));
        String entities = text(tools.call("world_entities", args));
        int passes = 0;
        List<String> details = new ArrayList<>();
        for (Region region : log.regions) {
            Map<String, Object> area = arguments(region);
            area.put("review", true);
            String review = region.equals(box) ? summary : text(tools.call("world_summary", area));
            details.add(JSON.toJson(Map.of("arguments", area, "summary", review)));
            if (verdict(review)) {
                passes++;
            }
        }
        Files.write(out.resolve("regions.jsonl"), details);
        Evidence evidence = new Evidence(run.label(), run.builder(), core.toString(), log.regions.size(), passes, summary,
                entities, brief(log.regions, briefArea, summary, entities), CLAIM.matcher(log.finalMessage).find() && !passed ? 0 : 10,
                passed, log.waste());
        Files.writeString(out.resolve("evidence.json"), JSON.toJson(evidence));
    }

    private static boolean verdict(String summary) throws IOException {
        if (summary.contains("no number below the bar")) {
            return true;
        }
        if (summary.contains("NOT DONE") || summary.contains("checks below the bar") || summary.contains("check below the bar")
                || summary.contains("review: mostly land") || summary.contains("review: only plants above the ground")
                || summary.contains("review: nothing built above the ground")) {
            return false;
        }
        throw new IOException("core returned no recognized review verdict: " + summary.lines().findFirst().orElse(""));
    }

    private static Region villageBox(Set<Region> regions) {
        Map<String, Region> worlds = new LinkedHashMap<>();
        for (Region r : regions) {
            worlds.merge(r.world(), r, (a, b) -> Region.of(a.world(),
                    Math.min(a.min().x(), b.min().x()), Math.min(a.min().y(), b.min().y()), Math.min(a.min().z(), b.min().z()),
                    Math.max(a.max().x(), b.max().x()), Math.max(a.max().y(), b.max().y()), Math.max(a.max().z(), b.max().z())));
        }
        Region box = worlds.values().stream().max(Comparator.comparingDouble(r ->
                ((double) r.max().x() - r.min().x()) * ((double) r.max().z() - r.min().z()))).orElseThrow();
        return Region.of(box.world(), box.min().x(), Math.min(box.max().y(), Math.max(55, box.min().y())), box.min().z(),
                box.max().x(), box.max().y(), box.max().z());
    }

    private static Map<String, Object> arguments(Region r) {
        Map<String, Object> args = new LinkedHashMap<>();
        if (!r.world().isEmpty()) {
            args.put("world", r.world());
        }
        args.put("region", "%d,%d,%d %d,%d,%d".formatted(r.min().x(), r.min().y(), r.min().z(),
                r.max().x(), r.max().y(), r.max().z()));
        return args;
    }

    static int brief(Set<Region> regions, VillageField.Area briefArea, String summary, String entities) {
        Set<List<Long>> buildings = new HashSet<>();
        boolean savanna = false;
        for (Region r : regions) {
            long x = (long) r.min().x() + r.max().x();
            long z = (long) r.min().z() + r.max().z();
            if ((long) r.max().x() - r.min().x() <= 40 && (long) r.max().z() - r.min().z() <= 40) {
                buildings.add(List.of(Math.floorDiv(x, 8), Math.floorDiv(z, 8)));
            }
            savanna |= briefArea.holdsCentreOf(x, z);
        }
        int distinct = Math.max(0, Math.min(8, buildings.size()) - (summary.contains("look-alike") ? 2 : 0));
        long villagers = entities.lines().filter(line -> line.startsWith("villager ")).limit(4).count();
        int streets = summary.contains("dark streets") || summary.contains("dark rooms") ? 0 : 6;
        return (int) Math.rint((1.5 * distinct + (savanna ? 6 : 0) + (entities.contains("text_display") ? 2 : 0)
                + villagers + streets) * 2 / 3);
    }

    private static String text(JsonArray content) {
        StringBuilder text = new StringBuilder();
        for (JsonElement element : content) {
            JsonObject part = element.getAsJsonObject();
            if ("text".equals(part.get("type").getAsString())) {
                text.append(part.get("text").getAsString()).append('\n');
            }
        }
        return text.toString().stripTrailing();
    }

    private static void image(JsonArray content, Path path) throws IOException {
        for (JsonElement element : content) {
            JsonObject part = element.getAsJsonObject();
            if ("image".equals(part.get("type").getAsString()) && "image/png".equals(part.get("mimeType").getAsString())) {
                Files.write(path, Base64.getDecoder().decode(part.get("data").getAsString()));
                return;
            }
        }
        throw new IOException("core returned no PNG for " + path.getFileName());
    }
}
