package com.melody;

import org.junit.jupiter.api.Test;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;

class PlaybackModeTest {
    @Test void sequentialEndsOrWraps() {
        PlaybackMode mode = new SequentialMode();
        assertEquals(-1, mode.nextIndex(-1, 0, true));
        assertEquals(0, mode.nextIndex(-1, 3, false));
        assertEquals(2, mode.nextIndex(1, 3, false));
        assertEquals(-1, mode.nextIndex(2, 3, false));
        assertEquals(0, mode.nextIndex(2, 3, true));
    }
    @Test void shuffleVisitsEveryTrackExactlyOnce() {
        for (int attempt = 0; attempt < 100; attempt++) {
            PlaybackMode mode = new ShuffleMode();
            var seen = new HashSet<Integer>(); int current = 2; seen.add(current);
            for (int i = 0; i < 7; i++) {
                int next = mode.nextIndex(current, 8, false);
                assertTrue(next >= 0 && next < 8); assertTrue(seen.add(next)); current = next;
            }
            assertEquals(-1, mode.nextIndex(current, 8, false));
            int nextCycle = mode.nextIndex(current, 8, true);
            assertNotEquals(current, nextCycle);
        }
    }
    @Test void emptySingleAndResetShuffle() {
        PlaybackMode mode = new ShuffleMode();
        assertEquals(-1, mode.nextIndex(-1, 0, false));
        assertEquals(0, mode.nextIndex(-1, 1, false));
        assertEquals(-1, mode.nextIndex(0, 1, false));
        assertEquals(0, mode.nextIndex(0, 1, true));
        mode.reset(); assertEquals(0, mode.nextIndex(-1, 1, false));
    }
}
