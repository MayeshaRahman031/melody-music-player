package com.melody;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PlaylistStorageTest {
    @TempDir Path folder;
    private final PlaylistStorage storage = new PlaylistStorage();
    @Test void unicodeAndSpacesRoundTripAndOverwrite() throws Exception {
        Song song = new Song(Files.createFile(folder.resolve("বাংলা song #1.mp3")));
        Path target = folder.resolve("songs.m3u8");
        storage.save(target, List.of(song));
        assertEquals(List.of(song), storage.load(target).songs());
        storage.save(target, List.of());
        assertTrue(storage.load(target).songs().isEmpty());
    }
    @Test void skipsMissingUnsupportedRemoteAndDuplicateEntries() throws Exception {
        Files.createFile(folder.resolve("good.wav")); Files.createFile(folder.resolve("bad.txt"));
        Path target = folder.resolve("songs.m3u8");
        Files.writeString(target, "\uFEFF#EXTM3U\ngood.wav\ngood.wav\nmissing.mp3\nbad.txt\nhttps://example.com/song.mp3\nfile:%broken\n");
        var loaded = storage.load(target);
        assertEquals(1, loaded.songs().size()); assertEquals(4, loaded.skipped());
    }
    @Test void rejectsOversizedPlaylist() throws Exception {
        Path target = folder.resolve("large.m3u8");
        Files.writeString(target, "x".repeat(1024 * 1024 + 1));
        assertThrows(java.io.IOException.class, () -> storage.load(target));
    }
}
