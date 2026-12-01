package io.github.imnotstable.msc.stdlib;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.imnotstable.msc.stdlib.util.ChunkHolds;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

class ChunkHoldsTest {
    final ChunkHolds<String> holds = new ChunkHolds<>();
    final List<String> log = new ArrayList<>();

    @Test
    void theLastReleaseDropsTheHoldWeTook() {
        holds.acquire("0,0", () -> log.add("take"));
        holds.acquire("0,0", () -> log.add("take"));
        holds.release("0,0", () -> log.add("drop"));
        assertThat(log).containsExactly("take");
        holds.release("0,0", () -> log.add("drop"));
        assertThat(log).containsExactly("take", "drop");
    }

    @Test
    void aHoldSomeoneElseTookIsLeftAlone() {
        holds.acquire("0,0", () -> false);
        holds.release("0,0", () -> log.add("drop"));
        assertThat(log).isEmpty();
    }

    @Test
    void anExtraReleaseChangesNothing() {
        holds.release("0,0", () -> log.add("drop"));
        holds.acquire("0,0", () -> true);
        holds.release("0,0", () -> log.add("drop"));
        holds.release("0,0", () -> log.add("drop"));
        assertThat(log).containsExactly("drop");
    }

    @Test
    void drainTakenDropsOnlyWhatWeTookAndForgetsEverything() {
        holds.acquire("0,0", () -> true);
        holds.acquire("1,1", () -> false);
        holds.drainTaken(k -> log.add(k));
        assertThat(log).containsExactly("0,0");
        holds.release("0,0", () -> log.add("drop"));
        assertThat(log).containsExactly("0,0");
    }
}
