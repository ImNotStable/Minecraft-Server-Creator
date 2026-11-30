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
    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_-]{1,48}");

    private final List<String> actions;
    private int completed;
    private int misses;
    private boolean playing;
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
        return "playtest " + brief(name.substring(0, name.length() - SUFFIX.length()), 32) + ": " + brief(result, 80);
    }

    private static String brief(String text, int maxChars) {
        return Limits.shorten(text.replaceAll("[\\p{Cc}\\p{Zl}\\p{Zp}]+", " "), maxChars);
    }
}
