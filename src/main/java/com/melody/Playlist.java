package com.melody;

import java.util.ArrayList;
import java.util.List;

/** Encapsulates the collection; callers receive a read-only snapshot. */
public final class Playlist {
    private final List<Song> songs = new ArrayList<>();
    public boolean add(Song song) {
        if (songs.contains(song)) return false;
        return songs.add(song);
    }
    public boolean remove(Song song) { return songs.remove(song); }
    public void clear() { songs.clear(); }
    public List<Song> getSongs() { return List.copyOf(songs); }
    public Song get(int index) { return songs.get(index); }
    public int indexOf(Song song) { return songs.indexOf(song); }
    public int size() { return songs.size(); }
}
