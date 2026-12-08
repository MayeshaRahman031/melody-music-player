package com.melody;

import javafx.beans.property.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;
import java.nio.file.Files;
import java.util.function.Consumer;

/** Owns one native MediaPlayer at a time. All methods run on the JavaFX thread. */
public final class MusicPlayer {
    private MediaPlayer player;
    private final ReadOnlyBooleanWrapper playing = new ReadOnlyBooleanWrapper(false);
    private final ReadOnlyBooleanWrapper ready = new ReadOnlyBooleanWrapper(false);
    private final ReadOnlyDoubleWrapper seconds = new ReadOnlyDoubleWrapper(0);
    private final ReadOnlyDoubleWrapper duration = new ReadOnlyDoubleWrapper(0);
    private double volume = 0.6;
    private boolean ended;
    private Runnable onFinished = () -> { };
    private Consumer<String> onError = message -> { };

    public ReadOnlyBooleanProperty playingProperty() { return playing.getReadOnlyProperty(); }
    public ReadOnlyBooleanProperty readyProperty() { return ready.getReadOnlyProperty(); }
    public ReadOnlyDoubleProperty secondsProperty() { return seconds.getReadOnlyProperty(); }
    public ReadOnlyDoubleProperty durationProperty() { return duration.getReadOnlyProperty(); }
    public boolean isLoaded() { return player != null; }
    public void setOnFinished(Runnable action) { onFinished = action; }
    public void setOnError(Consumer<String> action) { onError = action; }

    public void load(Song song) {
        close();
        if (!Files.isRegularFile(song.getPath())) {
            onError.accept("This song has moved or was deleted. Add it again from its current location.");
            return;
        }
        try {
            Media media = new Media(song.getPath().toUri().toString());
            MediaPlayer loaded = new MediaPlayer(media);
            player = loaded;
            loaded.setVolume(volume);
            Runnable fail = () -> {
                if (player != loaded) return;
                close();
                onError.accept("Cannot play this file. Try an MP3 or PCM WAV file, or check your audio device.");
            };
            media.setOnError(fail);
            loaded.setOnError(fail);
            loaded.setOnReady(() -> {
                if (player != loaded) return;
                duration.set(finiteSeconds(loaded.getTotalDuration()));
                ready.set(true);
                loaded.play();
            });
            loaded.currentTimeProperty().addListener((obs, old, value) -> {
                if (player == loaded) seconds.set(finiteSeconds(value));
            });
            loaded.setOnPlaying(() -> { if (player == loaded) playing.set(true); });
            loaded.setOnPaused(() -> { if (player == loaded) playing.set(false); });
            loaded.setOnStopped(() -> { if (player == loaded) playing.set(false); });
            loaded.setOnEndOfMedia(() -> {
                if (player != loaded) return;
                loaded.pause();
                ended = true;
                playing.set(false);
                onFinished.run();
            });
            if (media.getError() != null || loaded.getError() != null) fail.run();
        } catch (RuntimeException ex) {
            close();
            onError.accept("Could not open this audio file. Its encoding may be unsupported.");
        }
    }
    public void toggle() {
        if (player == null || !ready.get()) return;
        if (playing.get()) player.pause();
        else {
            if (ended) { player.seek(Duration.ZERO); ended = false; }
            player.play();
        }
    }
    public void stop() {
        if (player == null) return;
        // Cancels pending autoplay if Stop is clicked while media is loading.
        if (!ready.get()) { close(); return; }
        player.stop();
        ended = false;
        seconds.set(0);
        playing.set(false);
    }
    public void replay() {
        if (player == null) return;
        ended = false;
        player.seek(Duration.ZERO);
        player.play();
    }
    public void seek(double value) {
        if (player != null && ready.get() && duration.get() > 0) {
            ended = false;
            player.seek(Duration.seconds(Math.max(0, Math.min(value, duration.get()))));
        }
    }
    public void setVolume(double value) {
        volume = Math.max(0, Math.min(1, value));
        if (player != null) player.setVolume(volume);
    }
    public void close() {
        MediaPlayer old = player;
        player = null;
        if (old != null) old.dispose();
        playing.set(false); ready.set(false); seconds.set(0); duration.set(0); ended = false;
    }
    private static double finiteSeconds(Duration time) {
        return time == null || time.isUnknown() || time.isIndefinite() ? 0 : Math.max(0, time.toSeconds());
    }
}
