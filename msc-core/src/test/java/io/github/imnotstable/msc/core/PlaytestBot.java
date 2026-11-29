package io.github.imnotstable.msc.core;

import io.github.imnotstable.msc.bot.Bot;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/** A bot that reports deterministic step results without a Minecraft connection. */
final class PlaytestBot implements Bot {
    private final String name;
    private final List<String> ran;
    private final String failure;
    private boolean connected = true;
    private Set<String> seen = Set.of();

    PlaytestBot(String name, List<String> ran) {
        this(name, ran, "ok");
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
    public String run(List<String> lines, String world, Consumer<String> result) {
        StringBuilder report = new StringBuilder("chat: someone fell: this chat does not fail the playtest\n");
        for (String line : lines) {
            ran.add(name + ": " + line);
            if (line.equals("wait 1")) {
                seen = Set.of("title Spawn ready");
            }
            String outcome = line.startsWith("goto ") ? failure : "ok";
            result.accept(outcome);
            report.append(line).append(": ").append(outcome).append('\n');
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
