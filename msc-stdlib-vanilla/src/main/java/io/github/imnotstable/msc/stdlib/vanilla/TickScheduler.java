package io.github.imnotstable.msc.stdlib.vanilla;

import io.github.imnotstable.msc.stdlib.sched.Scheduler;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** {@link Scheduler} on the server tick: the loader's {@code Stdlib.init} calls {@link #tick} at the end of each. */
public final class TickScheduler implements Scheduler {
    private static final System.Logger LOG = System.getLogger("msc.scheduler");
    private static final ExecutorService ASYNC = Executors.newVirtualThreadPerTaskExecutor();
    private final ConcurrentLinkedQueue<Entry> added = new ConcurrentLinkedQueue<>();
    private final List<Entry> tasks = new ArrayList<>();
    private long now;

    private static final class Entry implements Task {
        final Runnable task;
        final long period;
        final StackTraceElement origin;
        long due;
        volatile boolean cancelled;

        Entry(Runnable task, long due, long period) {
            this.task = task;
            this.origin = origin();
            this.due = due;
            this.period = period;
        }

        @Override
        public void cancel() {
            cancelled = true;
        }

        @Override
        public boolean cancelled() {
            return cancelled;
        }
    }

    /** Runs on the next tick (Minecraft's server thread). */
    @Override
    public Executor sync() {
        return r -> later(0, r);
    }

    @Override
    public Executor async() {
        return ASYNC;
    }

    @Override
    public Task later(long delayTicks, Runnable task) {
        return add(new Entry(task, delayTicks, -1));
    }

    @Override
    public Task repeat(long delayTicks, long periodTicks, Runnable task) {
        return add(new Entry(task, delayTicks, Math.max(1, periodTicks)));
    }

    /** The first stack frame outside this class and the {@code Scheduler} defaults: who scheduled the task. */
    private static StackTraceElement origin() {
        return StackWalker.getInstance().walk(f -> f
                .filter(x -> !x.getClassName().startsWith(TickScheduler.class.getName())
                        && !x.getClassName().equals(Scheduler.class.getName()))
                .findFirst()).map(StackWalker.StackFrame::toStackTraceElement).orElse(null);
    }

    private Task add(Entry e) {
        added.add(e);
        return e;
    }

    /** One server tick: runs what is due. Delays count from the tick after scheduling. */
    public void tick() {
        for (Entry e; (e = added.poll()) != null; ) {
            e.due += now;
            tasks.add(e);
        }
        for (Entry e : List.copyOf(tasks)) {
            if (e.cancelled) {
                tasks.remove(e);
            } else if (e.due <= now) {
                try {
                    e.task.run();
                } catch (RuntimeException ex) {
                    // One bad task must not stall the others: log it and go on, as Paper and Minestom do.
                    LOG.log(System.Logger.Level.ERROR, "Scheduled task from " + e.origin + " threw", ex);
                }
                if (e.period < 0 || e.cancelled) {
                    tasks.remove(e);
                } else {
                    e.due = now + e.period;
                }
            }
        }
        now++;
    }
}
