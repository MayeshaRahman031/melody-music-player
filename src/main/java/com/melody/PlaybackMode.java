package com.melody;

/** Polymorphism: the player can swap track-selection strategies. */
public interface PlaybackMode {
    /** Returns -1 when the queue has ended and repeating is disabled. */
    int nextIndex(int current, int size, boolean repeatAll);
    void reset();
}
