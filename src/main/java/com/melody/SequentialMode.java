package com.melody;

public final class SequentialMode implements PlaybackMode {
    @Override public int nextIndex(int current, int size, boolean repeatAll) {
        if (size == 0) return -1;
        if (current + 1 < size) return current + 1;
        return repeatAll ? 0 : -1;
    }
    @Override public void reset() { /* No queue state is needed. */ }
}
