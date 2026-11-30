package io.github.imnotstable.msc.core.tools;

import io.github.imnotstable.msc.bot.Bot;
import io.github.imnotstable.msc.bot.Bots;
import io.github.imnotstable.msc.core.tool.ToolException;
import io.github.imnotstable.msc.protocol.Limits;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

/** A project's saved action list, and the first failure observed while executing it. */
final class Playtest {
    private static final String SUFFIX = ".txt";
    private static final Pattern SEEN = Pattern.compile("seen at tick (\\d+) .*");
    private static final Pattern UNTIL = Pattern.compile("(?i)\\s*(\\w+:\\s*)?until(\\s.*)?");
    private static final Pattern MAX = Pattern.compile("(?i).*\\bmax\\s+\\d+.*");
    private static final int MIN_MAX = 100;
    private static final int TICK_LIMIT = 20 * 60;
    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_-]{1,48}");

    private final List<String> actions;
    private int completed;
    private int misses;
    private boolean playing;
    /** Ticks each until step waited, by step index, read from its result text. */
    private final java.util.Map<Integer, Integer> waited = new java.util.HashMap<>();
    private String firstFailure;

    Playtest(List<String> actions) {
        this.actions = actions;
    }

    private static Path folder(Path project) {
        Path folder = project.resolve("playtests");
        if (Files.isSymbolicLink(folder)) {
            throw new ToolException("playtests must be a folder in the project");
        }
        return folder;
    }

    static Path file(Path project, String name) {
        if (!NAME.matcher(name).matches()) {
            throw new ToolException("playtest name must be 1 to 48 letters, digits, hyphens or underscores");
        }
        if (!Files.isDirectory(project)) {
            throw new ToolException("no project at " + project);
        }
        return folder(project).resolve(name + SUFFIX);
    }

    static List<Path> files(Path project) throws IOException {
        try (var entries = Files.list(folder(project))) {
            return entries.filter(p -> p.getFileName().toString().endsWith(SUFFIX))
                    .filter(p -> Files.isRegularFile(p, LinkOption.NOFOLLOW_LINKS)).sorted().toList();
        } catch (NoSuchFileException e) {
            return List.of();
        }
    }

    static List<String> read(Path file) throws IOException {
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            throw new ToolException("no saved playtest at playtests/" + file.getFileName());
        }
        List<String> actions = Files.readAllLines(file);
        if (actions.isEmpty()) {
            throw new ToolException("actions is empty");
        }
        for (int i = 0; i < actions.size(); i++) {
            if (actions.get(i).chars().anyMatch(Character::isISOControl)) {
                throw new ToolException("step " + (i + 1) + " contains a control character");
            }
        }
        return actions;
    }

    static void save(Path file, List<String> actions) throws IOException {
        OutputFile.replace(file, temp -> Files.writeString(temp, String.join("\n", actions) + "\n"));
    }

    /** The actions to save: each until without its own max gets one, 3 times the ticks it waited, 100 to 1200. */
    List<String> toSave() {
        List<String> out = new java.util.ArrayList<>(actions);
        waited.forEach((i, ticks) -> {
            String line = out.get(i);
            if (UNTIL.matcher(line).matches() && !MAX.matcher(line).matches()) {
                out.set(i, line.stripTrailing() + " max " + Math.min(TICK_LIMIT, Math.max(MIN_MAX, 3 * ticks)) + " saved");
            }
        });
        return out;
    }

    void check(List<String> steps) {
        for (int i = 0; i < steps.size(); i++) {
            try {
                Bots.check(List.of(steps.get(i)));
            } catch (IllegalArgumentException e) {
                firstFailure = failedStep(i, e.getMessage());
                throw e;
            }
        }
    }

    void startTurn() {
        playing = true;
    }

    void finishTurn() {
        playing = false;
    }

    int nextStep() {
        return completed + 1;
    }

    int result(Bot.StepResult result) {
        var seen = SEEN.matcher(result.text());
        if (seen.matches()) {
            waited.put(completed, Integer.parseInt(seen.group(1)));
        } else if (result.text().startsWith("already shown")) {
            waited.put(completed, 0);
        }
        if (result.miss()) {
            misses++;
        }
        if (firstFailure == null && !result.ok()) {
            firstFailure = failedStep(completed, result.text());
        }
        return ++completed;
    }

    String missCount() {
        return misses + (misses == 1 ? " miss" : " misses");
    }

    boolean hasMisses() {
        return misses > 0;
    }

    String failure() {
        return firstFailure == null && completed < actions.size()
                ? failedStep(completed, "step did not finish") : firstFailure;
    }

    String refused(String reason) {
        return firstFailure != null ? firstFailure
                : playing && completed < actions.size() ? failedStep(completed, reason) : reason;
    }

    private String failedStep(int index, String reason) {
        return "step " + (index + 1) + " \"" + brief(actions.get(index).strip(), 38) + "\": " + reason;
    }

    static String summary(Path file, String result) {
        String name = file.getFileName().toString();
        String head = "playtest " + brief(name.substring(0, name.length() - SUFFIX.length()), 32) + ": ";
        // The saved-limit note goes last and would be cut off, so shorten what comes before it instead.
        int note = result.indexOf(" (max from the saved run");
        if (note >= 0) {
            return head + brief(result.substring(0, note), 60) + " (max from the saved run; raise it in playtests/" + name
                    + " if the game is just slower)";
        }
        return head + brief(result, 80);
    }

    private static String brief(String text, int maxChars) {
        return Limits.shorten(text.replaceAll("[\\p{Cc}\\p{Zl}\\p{Zp}]+", " "), maxChars);
    }
}
