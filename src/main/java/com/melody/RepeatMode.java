package com.melody;

public enum RepeatMode {
    OFF("Repeat off"), ONE("Repeat song"), ALL("Repeat playlist");
    private final String label;
    RepeatMode(String label) { this.label = label; }
    @Override public String toString() { return label; }
}
