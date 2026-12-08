package com.melody;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/** UTF-8 M3U playlists store references to songs, never the audio itself. */
public final class PlaylistStorage {
    public record LoadResult(List<Song> songs, int skipped) { }

    public void save(Path target, List<Song> songs) throws IOException {
        target = target.toAbsolutePath();
        List<String> lines = new ArrayList<>();
        lines.add("#EXTM3U");
        for (Song song : songs) lines.add(song.getPath().toUri().toASCIIString());
        Path temporary = Files.createTempFile(target.getParent(), ".melody-", ".tmp");
        try {
            Files.write(temporary, lines, StandardCharsets.UTF_8);
            try {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally { Files.deleteIfExists(temporary); }
    }

    public LoadResult load(Path source) throws IOException {
        if (Files.size(source) > 1024 * 1024) throw new IOException("Choose a playlist smaller than 1 MB.");
        List<Song> songs = new ArrayList<>();
        int skipped = 0;
        for (String raw : Files.readAllLines(source, StandardCharsets.UTF_8)) {
            String line = raw.replace("\uFEFF", "").strip();
            if (line.isEmpty() || line.startsWith("#")) continue;
            try {
                Path path;
                if (line.regionMatches(true, 0, "file:", 0, 5)) path = Path.of(URI.create(line));
                else {
                    if (line.contains("://")) { skipped++; continue; }
                    path = Path.of(line);
                    if (!path.isAbsolute()) path = source.toAbsolutePath().getParent().resolve(path);
                }
                if (!Files.isRegularFile(path) || !Song.isSupported(path)) { skipped++; continue; }
                Song song = new Song(path);
                if (!songs.contains(song)) songs.add(song);
            } catch (IllegalArgumentException ex) { skipped++; }
        }
        return new LoadResult(List.copyOf(songs), skipped);
    }
}
