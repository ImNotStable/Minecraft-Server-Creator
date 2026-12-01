package io.github.imnotstable.msc.stdlib.ui;

import io.github.imnotstable.msc.stdlib.sched.Scheduler;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * The repeating jobs of a live menu (a timer, a cycling icon): {@link #start} schedules them when the first viewer
 * opens the menu, {@link #stop} cancels them when the last one closes, so no task outlives the menu.
 */
public final class Refreshers {
    private record Job(long ticks, Runnable run) {}

    private final List<Job> jobs = new ArrayList<>();
    private final List<Scheduler.Task> tasks = new ArrayList<>();

    /** Runs {@code job} every {@code ticks} (at least 1) while the menu is open. */
    public void add(long ticks, Runnable job) {
        jobs.add(new Job(Math.max(1, ticks), job));
    }

    /**
     * Schedules the jobs unless they already run. A menu can end without a close event (a player switches to another
     * menu, or disconnects), so each job first asks {@code open} and stops them all on its first run when it is false.
     */
    public void start(Scheduler scheduler, BooleanSupplier open) {
        if (tasks.isEmpty()) {
            jobs.forEach(j -> tasks.add(scheduler.repeat(j.ticks, j.ticks, () -> {
                if (open.getAsBoolean()) {
                    j.run.run();
                } else {
                    stop();
                }
            })));
        }
    }

    public void stop() {
        tasks.forEach(Scheduler.Task::cancel);
        tasks.clear();
    }

    public boolean running() {
        return !tasks.isEmpty();
    }
}
