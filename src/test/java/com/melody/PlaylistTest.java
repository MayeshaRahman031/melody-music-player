package com.melody;

import org.junit.jupiter.api.Test;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class PlaylistTest {
    @Test void duplicatesAndImmutableSnapshot() {
        Playlist playlist = new Playlist(); Song song = new Song(Path.of("music", "test.mp3"));
        assertTrue(playlist.add(song));
        assertFalse(playlist.add(new Song(Path.of("music", ".", "test.mp3"))));
        var snapshot = playlist.getSongs();
        assertThrows(UnsupportedOperationException.class, () -> snapshot.clear());
        playlist.remove(song);
        assertEquals(1, snapshot.size()); assertEquals(0, playlist.size());
    }
    @Test void supportedExtensionsAreCaseInsensitive() {
        assertTrue(Song.isSupported(Path.of("SONG.MP3")));
        assertFalse(Song.isSupported(Path.of("song.flac")));
        assertFalse(Song.isSupported(Path.of("noextension")));
    }
}
