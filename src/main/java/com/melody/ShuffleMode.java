package com.melody;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Visits each remaining song once per shuffle cycle. */
public final class ShuffleMode implements PlaybackMode {
    private final List<Integer> remaining = new ArrayList<>();
    private int knownSize = -1;

    @Override public int nextIndex(int current, int size, boolean repeatAll) {
        if (size == 0) return -1;
        if (knownSize != size) refill(current, size);
        remaining.remove(Integer.valueOf(current));
        if (remaining.isEmpty()) {
            if (!repeatAll) return -1;
            if (size == 1) return 0;
            refill(current, size);
        }
        return remaining.remove(remaining.size() - 1);
    }
    private void refill(int current, int size) {
        remaining.clear();
        for (int i = 0; i < size; i++) if (i != current) remaining.add(i);
        Collections.shuffle(remaining);
        knownSize = size;
    }
    @Override public void reset() { remaining.clear(); knownSize = -1; }
}
