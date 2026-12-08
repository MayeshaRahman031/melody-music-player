package com.melody;

/** A plain Java entry point also usable from an IDE. */
public final class Launcher {
    private Launcher() { }
    public static void main(String[] args) {
        javafx.application.Application.launch(MelodyApp.class, args);
    }
}
