package io.github.imnotstable.msc.bench.run;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Proxy;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/** Windows reuses pids, so a parent chain can loop; the ancestor walk must end (it hung BenchRunnerTest). */
class AncestorLoopTest {

    /** A process whose parent is {@code parentPid}, whose parent is this one again. */
    private static ProcessHandle handle(long pid, long parentPid) {
        return (ProcessHandle) Proxy.newProxyInstance(ProcessHandle.class.getClassLoader(),
                new Class<?>[] {ProcessHandle.class}, (proxy, method, args) -> switch (method.getName()) {
                    case "pid" -> pid;
                    // 1 -> 2 -> 1 -> ...: a loop with no end
                    case "parent" -> Optional.of(handle(parentPid, pid));
                    case "hashCode" -> Long.hashCode(pid);
                    case "equals" -> proxy == args[0];
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }

    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    void aParentLoopEndsTheWalk() {
        assertThat(AttemptProcesses.isAncestor(handle(99, 98), handle(1, 2))).isFalse();
        assertThat(AttemptProcesses.isAncestor(handle(2, 1), handle(1, 2))).isTrue();
    }
}
