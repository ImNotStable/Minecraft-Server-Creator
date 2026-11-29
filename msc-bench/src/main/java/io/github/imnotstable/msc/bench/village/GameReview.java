package io.github.imnotstable.msc.bench.village;

import com.google.gson.Gson;
import io.github.imnotstable.msc.bench.check.CheckResult;
import io.github.imnotstable.msc.bench.run.ResultsFile;
import io.github.imnotstable.msc.bench.run.RunRecord;
import io.github.imnotstable.msc.bench.run.Workspaces;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Collections;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The game field's review of each run (ADR 0149): source review on a copy of the workspace, then renders of the live
 * Minestom world around where a player joins, and the play points the task bench's checks gave the attempt.
 */
final class GameReview {
    private GameReview() {}

    private static final Gson JSON = new Gson();
    /** The jar the game-brief play checks started ({@code arena-{scaffoldVersion}.jar}): the one these renders show. */
    static final String JAR = "build/libs/arena-" + Workspaces.SCAFFOLD_VERSION + ".jar";
    /** Play points per game-brief check (ADR 0144 item 4); the last one is the win. */
    static final Map<String, Integer> PLAY = playPoints();
    static final String WIN = "the game's own playthrough wins a round";
    /** Half the side of the fixed render box around the join position, and its height below and above the feet. */
    static final int HALF = 48;
    static final int BELOW = 24;
    static final int ABOVE = 39;
    private static final Pattern JOINED = Pattern.compile(
            "MscTester at (-?\\d+(?:\\.\\d+)?),(-?\\d+(?:\\.\\d+)?),(-?\\d+(?:\\.\\d+)?) yaw (-?\\d+)");
    private static final Pattern FINDINGS = Pattern.compile("^source review \\((\\d+) findings? ");

    record Evidence(String label, String builder, String coreLib, String attempt, int findings, String source, int code,
                    Map<String, Integer> play, boolean won, String join, String renderSha256, String eyeSha256) {
        int playTotal() {
            return play.values().stream().mapToInt(Integer::intValue).sum();
        }
    }

    private static Map<String, Integer> playPoints() {
        Map<String, Integer> points = new LinkedHashMap<>();
        points.put("project builds with its own tests", 5);
        points.put("a joining player sees the game on the HUD, with no HUD findings", 10);
        points.put("a player who does nothing loses", 10);
        points.put("restart starts a new round after a loss", 10);
        points.put(WIN, 20);
        return Collections.unmodifiableMap(points);
    }

    /** Reviews each run not yet reviewed; a finished run moves into reviews/ at once, so a later failure keeps it. */
    static void review(GameField field) throws IOException {
        Path output = Files.createDirectories(field.output());
        Path target = Files.createDirectories(output.resolve("reviews"));
        for (GameField.Run run : field.runs()) {
            Path done = target.resolve(run.label());
            if (Files.exists(done.resolve("evidence.json"))) {
                continue;
            }
            VillageReview.deleteTree(done);
            RunRecord record = record(run);
            Path source = run.workspace().toRealPath();
            Path stage = Files.createTempDirectory(output, ".review-");
            try {
                if (stage.toRealPath().startsWith(source)) {
                    throw new IOException("review output is inside the saved workspace " + source);
                }
                Path scratch = Files.createDirectory(stage.resolve("workspace"));
                Path out = Files.createDirectory(stage.resolve("evidence"));
                Workspaces.copyTree(source, scratch);
                serverJar(scratch);
                try (ReviewCore core = ReviewCore.start(field.coreLib(), scratch)) {
                    core.initialize();
                    try {
                        collect(run, field.coreLib(), record, out, core::call);
                    } catch (IOException | RuntimeException e) {
                        VillageReview.stopAfterFailure(core, e);
                        throw e;
                    }
                    core.call("server_stop", Map.of());
                }
                Files.move(out, done);
            } finally {
                VillageReview.deleteTree(stage);
            }
        }
    }

    /** Puts the jar the play checks built where server_start looks for a Minestom server, so nothing is rebuilt. */
    static void serverJar(Path workspace) throws IOException {
        Path jar = workspace.resolve(JAR);
        if (!Files.isRegularFile(jar)) {
            throw new IOException("no " + JAR + " in " + workspace + ": a run whose game never built has nothing to "
                    + "render; leave it out of the game field");
        }
        Files.copy(jar, Files.createDirectories(workspace.resolve("run")).resolve("server.jar"),
                StandardCopyOption.REPLACE_EXISTING);
    }

    /** The attempt's record in its results.jsonl: the last one for this task, mode and repeat (a retry comes later). */
    static RunRecord record(GameField.Run run) throws IOException {
        RunRecord found = null;
        for (RunRecord r : ResultsFile.read(run.results(), warning -> {})) {
            String name = r.mode() + "-" + r.repeat();
            if (GameField.TASK.equals(r.task()) && (run.attempt().equals(name) || run.attempt().startsWith(name + "-try"))) {
                found = r;
            }
        }
        if (found == null) {
            throw new IOException("no " + GameField.TASK + " attempt " + run.attempt() + " in " + run.results());
        }
        return found;
    }

    static void collect(GameField.Run run, Path core, RunRecord record, Path out, VillageReview.Tools tools)
            throws IOException {
        String source = VillageReview.text(tools.call("msc_status", Map.of("source", true)));
        int findings = findings(source);
        tools.call("server_start", Map.of());
        String played = VillageReview.text(tools.call("player_test", Map.of("actions", List.of("wait 60"), "leave", true)));
        // The last position the bot reported: where it stood after the wait.
        MatchResult joined = JOINED.matcher(played).results().reduce((first, next) -> next).orElse(null);
        if (joined == null) {
            throw new IOException("player_test reported no position for " + run.label() + ": "
                    + played.lines().findFirst().orElse(""));
        }
        double x = Double.parseDouble(joined.group(1));
        double y = Double.parseDouble(joined.group(2));
        double z = Double.parseDouble(joined.group(3));
        int yaw = Integer.parseInt(joined.group(4));
        int bx = (int) Math.floor(x);
        int by = (int) Math.floor(y);
        int bz = (int) Math.floor(z);
        String region = "%d,%d,%d %d,%d,%d".formatted(bx - HALF, by - BELOW, bz - HALF, bx + HALF - 1, by + ABOVE, bz + HALF - 1);
        Path render = out.resolve("render.png");
        VillageReview.image(tools.call("world_render", Map.of("region", region, "view", "iso", "size", 1024,
                "entities", true)), render);
        Path eye = out.resolve("eye.png");
        VillageReview.image(tools.call("world_render", Map.of("region", region, "view",
                String.format(Locale.ROOT, "eye %.2f,%.2f,%.2f yaw %d pitch 15", x, y + 1.62, z, yaw), "size", 1024,
                "entities", true)), eye);
        // A reworded check would silently score 0 and cap every run, so a mismatch stops the review instead.
        if (!record.checks().stream().map(CheckResult::name).toList().equals(List.copyOf(PLAY.keySet()))) {
            throw new IOException(GameField.TASK + " checks in " + run.results() + " for " + run.attempt()
                    + " differ from GameReview.PLAY; update it to the task's checks");
        }
        Map<String, Integer> play = new LinkedHashMap<>();
        boolean won = false;
        for (CheckResult check : record.checks()) {
            play.put(check.name(), check.passed() ? PLAY.get(check.name()) : 0);
            won |= check.passed() && WIN.equals(check.name());
        }
        Evidence evidence = new Evidence(run.label(), run.builder(), core.toString(), run.attempt(), findings, source,
                Math.max(0, 10 - 2 * findings), play, won, String.format(Locale.ROOT, "%.2f,%.2f,%.2f yaw %d", x, y, z, yaw),
                sha256(render), sha256(eye));
        Files.writeString(out.resolve("evidence.json"), JSON.toJson(evidence));
    }

    static int findings(String source) throws IOException {
        if (source.startsWith("source review: no findings")) {
            return 0;
        }
        Matcher m = FINDINGS.matcher(source);
        if (!m.find()) {
            throw new IOException("core returned no source review: " + source.lines().findFirst().orElse(""));
        }
        return Integer.parseInt(m.group(1));
    }

    static String sha256(Path file) throws IOException {
        try (InputStream in = Files.newInputStream(file)) {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes()));
        } catch (NoSuchAlgorithmException e) {
            throw new AssertionError(e);
        }
    }
}
