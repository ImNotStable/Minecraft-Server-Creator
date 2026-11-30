package io.github.imnotstable.msc.core;

import io.github.imnotstable.msc.bot.Bot;
import io.github.imnotstable.msc.bot.Screen;
import java.util.List;
import java.util.Set;

/** A bot that reports deterministic step results without a Minecraft connection. */
final class PlaytestBot implements Bot {
    private final String name;
    private final List<String> ran;
    private final String failure;
    private boolean connected = true;
    private int view;
    private Set<String> seen = Set.of();

    PlaytestBot(String name, List<String> ran) {
        this(name, ran, null);
    }

    PlaytestBot(String name, List<String> ran, String failure) {
        this.name = name;
        this.ran = ran;
        this.failure = failure;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public boolean connected() {
        return connected;
    }

    @Override
    public String disconnectReason() {
        return null;
    }

    @Override
    public String run(List<String> lines, String world) {
        return run(lines, world, ignored -> {});
    }

    @Override
    public <E extends Exception> String run(List<String> lines, String world, StepListener<E> result) throws E {
        StringBuilder report = new StringBuilder("chat: someone fell: this chat does not fail the playtest\n");
        for (String line : lines) {
            ran.add(name + ": " + line);
            if (line.equals("wait 1")) {
                seen = Set.of("title Spawn ready");
            }
            String problem = line.startsWith("goto ") ? failure
                    : line.equals("until title Missing") ? "not seen in 1200 ticks" : null;
            if (line.equals("say kick")) {
                connected = false;
            }
            String outcome = problem == null ? "ok" : problem;
            Screen shot = line.equalsIgnoreCase("view") ? new Screen(world, ++view + 0.5, 65.6, 3.1, 20, 0,
                    List.of(), List.of(), null, null, null, List.of(), 0, List.of()) : null;
            StepResult step = line.equals("attack zombie") ? StepResult.miss("no zombie within reach")
                    : new StepResult(outcome, problem == null, shot);
            result.accept(step);
            report.append(line).append(": ").append(step.text()).append('\n');
        }
        return report.toString();
    }

    @Override
    public Set<String> seen() {
        return seen;
    }

    @Override
    public void close() {
        connected = false;
    }
}
