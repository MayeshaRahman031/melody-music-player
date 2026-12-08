# Testing

## Checks performed during preparation

- Maven compiled and packaged the project successfully with OpenJDK 17 on Linux.
- Eight JUnit tests passed with zero failures or errors.
- Tests cover duplicate prevention, immutable playlist snapshots, extension
  filtering, sequential boundaries, non-repeating shuffle cycles, empty/single
  queues, playlist round trips with Unicode/spaces, overwrite behavior, invalid
  entries, missing files, and oversized playlist rejection.
- The redesigned JavaFX interface was launched headlessly and inspected in empty,
  populated, and minimum-window layouts. Controls stayed inside the window.
- UI interaction checks passed for case-insensitive search, no results, clearing
  search, preserving playlist contents, mute/unmute, and shuffle mode switching.
- The Windows batch/PowerShell launchers were reviewed but could not be executed
  in this Linux environment. Windows audio playback has not been verified here.

The headless rendering helper is a development-only tool, not a project dependency.

## Run automated tests yourself

Double-click `test.bat`, or run `mvn test` from the project folder.
Test fixtures use placeholder files because storage tests do not decode audio.

## Manual acceptance checks on Windows

1. Launch with `run.bat`. Confirm that the interface appears without errors.
2. Add three real MP3 or PCM WAV files. Double-click one and verify sound.
3. Pause, resume, change volume, seek forward/back, stop, then play again.
4. Try Next and Previous, and select another track while one is playing.
5. Add the same file twice; it should appear only once.
6. Use short audio files to check automatic progression and final stopping.
7. Enable Shuffle; each song should play once in the current cycle.
8. Test Repeat song and Repeat playlist, including a playlist with only one song.
9. Save a playlist, load it, and check song order and filenames.
10. Remove a song and confirm that its original file still exists.
11. Close with unsaved edits and test Save, Discard, and Cancel.
12. Move one of the saved songs elsewhere and reload: the missing entry is skipped.
13. Test an invalid audio file with an accepted extension: expect a helpful error.
14. Stop or choose another song immediately during loading; the old track should
    not start playing later.


## Checks for the new interface

- Drop two audio files into the window and confirm they appear in the playlist.
- Search for a filename, then clear the search; the full queue should return.
- Right-click a song and try Play song and Remove from playlist.
- Play, pause and resume a real song; check both play buttons, row highlighting,
  and the record animation.
- Mute/unmute, seek, and resize the window.
- Try Ctrl+O, Ctrl+S, Ctrl+F and Ctrl+M. Type spaces in the search field; they
  should not trigger playback.
