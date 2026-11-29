package io.github.imnotstable.msc.bench.village;

import java.util.Collections;
import java.util.List;

/**
 * The seeded shuffle used by the archived Python judge. Java's Random chooses different opponents and would require
 * new votes for a previously completed field. Python seeds MT19937 with an integer key and draws high bits until the
 * index fits. This implementation needs only the original one-word seed.
 */
final class VillageRing {
    private static final int SEED = 20261125;
    private final int[] state = new int[624];
    private int cursor = state.length;

    private VillageRing() {
        state[0] = 19650218;
        for (int i = 1; i < state.length; i++) {
            state[i] = 1812433253 * mixed(state[i - 1]) + i;
        }
        int i = 1;
        for (int n = 0; n < state.length; n++) {
            state[i] = (state[i] ^ mixed(state[i - 1]) * 1664525) + SEED;
            i = advance(i);
        }
        for (int n = 1; n < state.length; n++) {
            state[i] = (state[i] ^ mixed(state[i - 1]) * 1566083941) - i;
            i = advance(i);
        }
        state[0] = Integer.MIN_VALUE;
    }

    private static int mixed(int value) {
        return value ^ (value >>> 30);
    }

    private int advance(int i) {
        if (i + 1 < state.length) {
            return i + 1;
        }
        state[0] = state[i];
        return 1;
    }

    private int nextWord() {
        if (cursor == state.length) {
            for (int i = 0; i < state.length; i++) {
                int both = (state[i] & Integer.MIN_VALUE) | (state[(i + 1) % state.length] & Integer.MAX_VALUE);
                state[i] = state[(i + 397) % state.length] ^ (both >>> 1) ^ ((both & 1) == 0 ? 0 : 0x9908b0df);
            }
            cursor = 0;
        }
        int word = state[cursor++];
        word ^= word >>> 11;
        word ^= (word << 7) & 0x9d2c5680;
        word ^= (word << 15) & 0xefc60000;
        return word ^ (word >>> 18);
    }

    static void shuffle(List<Integer> ring) {
        VillageRing random = new VillageRing();
        for (int n = ring.size(); n > 1; n--) {
            int shift = Integer.numberOfLeadingZeros(n);
            int index;
            do {
                index = random.nextWord() >>> shift;
            } while (index >= n);
            Collections.swap(ring, n - 1, index);
        }
    }
}
