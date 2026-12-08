package com.melody;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;

/** Immutable song information: changing a playlist never changes an audio file. */
public final class Song {
    private static final Set<String> EXTENSIONS = Set.of("mp3", "wav", "m4a", "aif", "aiff");
    private final Path path;

    public Song(Path path) { this.path = path.toAbsolutePath().normalize(); }
    public Path getPath() { return path; }
    public String getTitle() { return path.getFileName().toString(); }
    public static boolean isSupported(Path path) {
        if (path.getFileName() == null) return false;
        String name = path.getFileName().toString();
        int dot = name.lastIndexOf('.');
        return dot >= 0 && EXTENSIONS.contains(name.substring(dot + 1).toLowerCase(Locale.ROOT));
    }
    @Override public String toString() { return getTitle(); }
    @Override public boolean equals(Object other) {
        return other instanceof Song song && path.equals(song.path);
    }
    @Override public int hashCode() { return path.hashCode(); }
}
