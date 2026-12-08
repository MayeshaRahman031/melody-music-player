# Melody — Java Music Player

## UI update

This edition adds a Spotify-inspired dark interface with green accents, original
vector icons, a library sidebar, searchable song rows, and a persistent player bar.
The Melody branding is retained. No new runtime dependencies are required.

### Update your existing installation

1. Close Melody.
2. Extract this ZIP into `E:\` so the files merge into `E:\MusicPlayer`.
3. Choose **Replace the files in the destination** when Windows asks.
4. Launch `E:\MusicPlayer\run.bat` again. The launcher recompiles the updated code.

Do not delete the existing project folder during the update.

### New interactions

- Search filters song filenames instantly without changing the saved playlist.
- Drag local audio files into the window to add them.
- Right-click a song to play it or remove it from the playlist.
- The current track is highlighted in green; the record rotates during playback.
- Mute restores your previous volume when clicked again.
- Hover over icon-only buttons for tooltips.
- Ctrl+O adds songs; Ctrl+S saves; Ctrl+F focuses search; Ctrl+M toggles mute.
- Space toggles playback while the song list or main view has focus. When a
  button has focus, Space activates that button; text fields keep normal typing.

---

A small beginner university project using Java OOP and JavaFX. Local music only,
with no account, database, web server, advertisements, or bundled audio library.
The source ZIP excludes Java, Maven, JavaFX binaries and build output to stay small.

## Start on Windows

1. Install a **64-bit JDK 17 or JDK 21** if you do not already have one. A JRE alone
   is not enough. The installer should add Java to PATH and set JAVA_HOME.
   Official download: https://adoptium.net/temurin/releases/
2. Extract the ZIP into `E:\`. Its `MusicPlayer` folder should then be at
   **`E:\MusicPlayer`**. Verify that `E:\MusicPlayer\pom.xml` exists.
3. Double-click **`E:\MusicPlayer\run.bat`**.
4. Keep internet connected on the first run. The launcher downloads portable
   Maven into `.tools` and Maven obtains JavaFX and its dependencies. This may
   take a few minutes. Later runs reuse the downloads.
5. Click **Add songs**, select audio files, and double-click a song to play it.

The launcher uses Windows PowerShell, included with Windows 10/11. Its execution
policy option applies only to that process; it does not alter the machine policy.
It does not request administrator access or install software system-wide.
Build tools and dependencies add disk usage after setup; the small ZIP is source
code, not a self-contained executable. JavaFX is the only runtime library family.
JUnit is used only for tests.

## Controls

- **Play/Pause** operates on the selected song, or the current song if no new song is selected.
- **Stop** stops playback and returns to the beginning.
- **Next** moves forward. At the end, manually pressing Next starts another cycle.
- **Previous** returns to the previously played song; before history exists it
  selects the previous item in playlist order.
- Drag or click the progress slider to seek. Move Volume to adjust loudness.
- **Shuffle** visits each remaining track once per cycle. Changing the playlist,
  choosing a song manually, or pressing Previous starts a fresh shuffle cycle.
- **Repeat off** stops at the end of the queue. **Repeat song** repeats the current
  song automatically. **Repeat playlist** starts another cycle.
  Previous/Next deliberately navigate even when Repeat song is selected.
- **Save playlist** creates a UTF-8 `.m3u8` file. **Load playlist** replaces the
  current queue after asking about unsaved edits.
- Playlists store absolute file locations, not audio copies. Moving the audio
  requires adding it again. Missing/unsupported entries are skipped on loading.
- **Remove** only removes a playlist entry. It never deletes the original file.
- In the song list: Enter plays the selection; Delete removes it. Standard Tab
  navigation and arrow-key slider controls are available.

## Audio formats

MP3 and uncompressed PCM WAV are the easiest formats to start with. The file picker
also accepts M4A (AAC) and AIFF (PCM). Playback depends on the file's actual encoding
and platform media support; an extension alone is not enough. FLAC and OGG are not
supported by this project. No songs are included.

## Open in an IDE

Open `E:\MusicPlayer` as a Maven project in IntelliJ IDEA, VS Code, or another
Java-capable IDE. Select JDK 17 or 21. Launch `com.melody.Launcher`, or use the Maven
command below. You do not need a separate JavaFX SDK or manually configured JARs.

If Maven is already installed, use Command Prompt:

```bat
cd /d E:\MusicPlayer
mvn clean test
mvn javafx:run
```

Once the run goal and its dependencies have been downloaded, offline operation is
available with `mvn -o javafx:run`, or the portable equivalent:

```bat
.tools\apache-maven-3.9.9\bin\mvn.cmd -o javafx:run
```

## Project files

```text
MusicPlayer/
  run.bat                 Launch on Windows
  test.bat                Run automated tests
  build.bat               Test and package the code
  pom.xml                 Maven dependencies and build settings
  scripts/run.ps1         JDK check and portable Maven launcher
  src/main/java/com/melody/
    Launcher.java         Entry point
    MelodyApp.java        JavaFX interface and event handlers
    Icons.java            Original vector control icons
    Song.java             Immutable song data
    Playlist.java         Song collection
    MusicPlayer.java      Audio playback service
    PlaylistStorage.java  Read/write local playlists
    PlaybackMode.java     Track-selection interface
    SequentialMode.java   Sequential strategy
    ShuffleMode.java      Shuffle strategy
    RepeatMode.java       Repeat options
  src/main/resources/com/melody/style.css
  src/test/java/com/melody/   Automated model and storage tests
  docs/DESIGN.md             OOP explanation and UML
  docs/TESTING.md            Validation and manual checks
```

`build.bat` creates a small JAR in `target`, but that JAR does **not** include JavaFX
or a Java runtime. Use `run.bat` to launch. This keeps the project easy to read and
avoids a large platform-specific installer.

## Troubleshooting

- **JDK missing / wrong version:** install JDK 17 or 21, reopen the terminal, and
  check `java -version` and `javac -version`. Both should report 17 or newer.
- **A launcher window reports a download error:** check internet connectivity or
  the university network's proxy settings, then run again. See Maven's official
  proxy guide if needed: https://maven.apache.org/guides/mini/guide-proxies.html
- **PowerShell blocked by an organization policy:** do not change that policy.
  Use an approved Maven installation and the IDE/Command Prompt instructions.
- **A song will not play:** test an ordinary MP3 or PCM WAV; check that Windows can
  play it, the file still exists, and the audio device works.
- **No sound:** check both the app slider and Windows volume mixer/output device.
- **“JavaFX runtime components are missing”:** run via `run.bat` or `mvn javafx:run`,
  rather than double-clicking the build JAR.

## References

- JavaFX Maven setup: https://openjfx.io/openjfx-docs/
- JavaFX media formats: https://openjfx.io/javadoc/17/javafx.media/javafx/scene/media/package-summary.html
- JavaFX MediaPlayer: https://openjfx.io/javadoc/17/javafx.media/javafx/scene/media/MediaPlayer.html

Versions are pinned in `pom.xml` for reproducibility, rather than tracking latest
releases. This project does not claim to ship the latest JavaFX version.
