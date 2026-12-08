# Design and OOP notes

## Responsibility of each class

| Class | Responsibility |
| --- | --- |
| Song | Encapsulates a normalized local path and filename. Immutable. |
| Playlist | Owns the song list, blocks duplicate entries, returns read-only snapshots. |
| PlaylistStorage | Saves and reloads UTF-8 M3U playlists. Saves through a temporary file. |
| MusicPlayer | Owns/disposes the native JavaFX MediaPlayer and exposes read-only state. |
| PlaybackMode | Defines the next-track selection contract. |
| SequentialMode | Selects the next index in order. |
| ShuffleMode | Randomizes unplayed indices and exhausts the queue once per cycle. |
| RepeatMode | Enum for off, current song, or whole playlist. |
| MelodyApp | Builds the JavaFX view and routes user actions to these classes. |
| Launcher | Plain Java main method. |
| Icons | Creates lightweight JavaFX vector icons, without fonts or image downloads. |

## OOP concepts used

**Encapsulation:** model fields are private. Playlist contents cannot be modified
through the getter. MusicPlayer hides native playback details.

**Abstraction:** the view calls methods such as load, toggle, seek, save and load
without implementing their internal work.

**Polymorphism:** MelodyApp holds a PlaybackMode reference that can refer to either
a SequentialMode or a ShuffleMode. Calling nextIndex dispatches to that strategy.

**Inheritance:** MelodyApp extends JavaFX Application and overrides start/stop.
The custom song list cell extends ListCell and overrides updateItem. The playback
strategies implement an interface; they are not subclasses of each other.

**Composition:** MelodyApp owns Playlist, PlaylistStorage and MusicPlayer objects.
Playlist contains Song objects.

## UML class diagram

```mermaid
classDiagram
    Application <|-- MelodyApp
    MelodyApp *-- Playlist
    MelodyApp *-- MusicPlayer
    MelodyApp *-- PlaylistStorage
    MelodyApp --> PlaybackMode
    Playlist o-- Song
    PlaybackMode <|.. SequentialMode
    PlaybackMode <|.. ShuffleMode
    class Song {
        -Path path
        +getPath() Path
        +getTitle() String
    }
    class Playlist {
        -List songs
        +add(Song) boolean
        +remove(Song) boolean
        +getSongs() List
    }
    class PlaybackMode {
        <<interface>>
        +nextIndex(int, int, boolean) int
        +reset() void
    }
    class MusicPlayer {
        +load(Song) void
        +toggle() void
        +stop() void
        +seek(double) void
        +close() void
    }
    class PlaylistStorage {
        +save(Path, List) void
        +load(Path) LoadResult
    }
```

## Runtime behavior

Only one native media player is active. Selecting a new song disposes the previous
player. Playback progress uses JavaFX property listeners, without a polling loop.
The interface and audio callbacks run on the JavaFX application thread. Playlist
files are restricted to 1 MB so this beginner implementation can use straightforward
synchronous file I/O. Very large music-library scanning is outside this project's scope.

Asterisk in the window title means unsaved playlist edits. Closing or loading a
new playlist asks whether to save them. Settings and last session are not saved
automatically. There is no network activity in the player itself; Maven downloads
dependencies during setup/build.

## UI edition

The main view uses a sidebar, a searchable playlist and a persistent playback bar.
Search changes the displayed list only; navigation and saving use the full model.
The record animation starts/stops from the audio service's playing property.
Icons use small SVG paths rendered by JavaFX itself. The UI uses no web view,
image assets, icon framework, or extra runtime dependency.
