package com.melody;

import javafx.application.Application;
import javafx.animation.RotateTransition;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.io.File;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Locale;

/** Desktop view: library sidebar, searchable queue, and persistent player bar. */
public final class MelodyApp extends Application {
    private final Playlist playlist = new Playlist();
    private final PlaylistStorage storage = new PlaylistStorage();
    private final MusicPlayer player = new MusicPlayer();
    private PlaybackMode mode = new SequentialMode();
    private final Deque<Song> history = new ArrayDeque<>();
    private final ListView<Song> tracks = new ListView<>();
    private final Label title = new Label("Your next favorite moment.");
    private final Label subtitle = new Label("Choose a song to start listening");
    private final Label status = new Label("Drop audio files here, or choose Add songs.");
    private final Label count = new Label("0 songs");
    private final Label elapsed = new Label("0:00");
    private final Label total = new Label("0:00");
    private final Label playbackState = new Label("READY TO LISTEN");
    private final Slider progress = new Slider(0, 1, 0);
    private final Slider volume = new Slider(0, 100, 60);
    private final Button play = new Button("Play");
    private final Button heroPlay = new Button("Play music");
    private final Button mute = new Button();
    private final ToggleButton shuffle = new ToggleButton("Shuffle");
    private final ComboBox<RepeatMode> repeat = new ComboBox<>();
    private final TextField search = new TextField();
    private final Label emptyHeading = label("Make this space yours", "empty-title");
    private final Label emptyHint = label("Add songs or drop audio files into the window.", "muted");
    private RotateTransition recordMotion;
    private Stage stage;
    private Song current;
    private boolean dirty;
    private boolean updatingProgress;
    private double previousVolume = 60;
    private static final PseudoClass CURRENT = PseudoClass.getPseudoClass("current");

    @Override public void start(Stage stage) {
        this.stage = stage;
        repeat.getItems().setAll(RepeatMode.values()); repeat.setValue(RepeatMode.OFF);
        HBox workspace = new HBox(10, buildSidebar(), buildContent());
        HBox.setHgrow(workspace.getChildren().get(1), Priority.ALWAYS);
        workspace.setPadding(new Insets(10, 10, 0, 10));
        BorderPane root = new BorderPane(workspace);
        root.setBottom(buildPlayerBar());
        Scene scene = new Scene(root, 1150, 780);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        stage.setScene(scene); stage.setMinWidth(970); stage.setMinHeight(720);
        updateWindowTitle();
        stage.setOnCloseRequest(event -> { if (!confirmDiscard()) event.consume(); });
        player.setOnError(message -> {
            playbackState.setText("UNABLE TO PLAY"); status.setText(message); showError(message);
        });
        player.setOnFinished(this::finished);
        player.playingProperty().addListener((obs, old, playing) -> {
            play.setText(playing ? "Pause" : "Play");
            play.setGraphic(Icons.of(playing ? "pause" : "play", 19));
            heroPlay.setText(playing ? "Pause music" : "Play music");
            heroPlay.setGraphic(Icons.of(playing ? "pause" : "play", 20));
            playbackState.setText(playing ? "NOW PLAYING" : "PLAYBACK PAUSED");
            if (playing) recordMotion.play(); else recordMotion.pause();
            tracks.refresh();
        });
        player.durationProperty().addListener((obs, old, value) -> {
            total.setText(time(value.doubleValue())); progress.setMax(Math.max(1, value.doubleValue()));
            updateProgressColor();
        });
        player.secondsProperty().addListener((obs, old, value) -> {
            elapsed.setText(time(value.doubleValue()));
            if (!progress.isValueChanging() && !progress.isPressed()) {
                updatingProgress = true; progress.setValue(value.doubleValue()); updatingProgress = false;
            }
        });
        progress.disableProperty().bind(player.readyProperty().not().or(player.durationProperty().lessThanOrEqualTo(0)));
        progress.valueChangingProperty().addListener((obs, was, now) -> { if (!now) player.seek(progress.getValue()); });
        progress.valueProperty().addListener((obs, old, value) -> updateProgressColor());
        progress.setOnMouseReleased(event -> player.seek(progress.getValue()));
        progress.setOnKeyReleased(event -> { if (!updatingProgress) player.seek(progress.getValue()); });
        configureShortcuts(scene);
        root.setOnDragOver(event -> {
            if (event.getDragboard().hasFiles()) event.acceptTransferModes(TransferMode.COPY);
            event.consume();
        });
        root.setOnDragDropped(event -> {
            boolean hasFiles = event.getDragboard().hasFiles();
            if (hasFiles) importSongs(event.getDragboard().getFiles());
            event.setDropCompleted(hasFiles); event.consume();
        });
        stage.show();
    }

    private VBox buildSidebar() {
        HBox brand = new HBox(10, Icons.of("headphones", 28), label("melody", "brand"));
        brand.setAlignment(Pos.CENTER_LEFT); brand.getStyleClass().add("brand-row");
        Label libraryLabel = label("Your library", "section-title"); libraryLabel.setGraphic(Icons.of("library", 20));
        Button add = action("Add songs", "plus", this::addSongs); add.getStyleClass().add("primary");
        Button open = action("Load playlist", "folder", this::loadPlaylist);
        Button save = action("Save playlist", "save", () -> savePlaylist());
        Button find = action("Search songs", "search", () -> search.requestFocus());
        for (Button button : List.of(add, open, save, find)) {
            button.setMaxWidth(Double.MAX_VALUE); button.setAlignment(Pos.CENTER_LEFT);
        }
        Region space = new Region(); VBox.setVgrow(space, Priority.ALWAYS);
        Label keys = label("A few shortcuts", "eyebrow"); keys.setGraphic(Icons.of("keyboard", 16));
        VBox shortcuts = new VBox(9, keys, label("Space   Play / pause", "muted"),
                label("Ctrl + O   Add songs", "muted"), label("Ctrl + F   Search", "muted"));
        Label offline = label("On your device", "device-label"); offline.setGraphic(Icons.of("music", 15));
        VBox sidebar = new VBox(16, brand, new Separator(), libraryLabel, new VBox(7, add, find, open, save), space, shortcuts, offline);
        sidebar.setPadding(new Insets(24, 18, 22, 18)); sidebar.getStyleClass().add("sidebar");
        sidebar.setMinWidth(218); sidebar.setPrefWidth(218); sidebar.setMaxWidth(218);
        return sidebar;
    }

    private VBox buildContent() {
        HBox top = new HBox(10, label("YOUR DAILY SOUNDTRACK", "eyebrow"), spacer(), label("LOCAL FILES", "badge"));
        top.setAlignment(Pos.CENTER_LEFT);
        StackPane record = createRecord();
        Label headline = label("Your music.\nYour moment.", "hero-title");
        count.getStyleClass().add("hero-count");
        heroPlay.setGraphic(Icons.of("play", 20)); heroPlay.getStyleClass().add("primary");
        heroPlay.setOnAction(event -> togglePlay());
        VBox heading = new VBox(10, label("PERSONAL PLAYLIST", "eyebrow"), headline,
                label("A good day starts with a great track.", "hero-description"), count, heroPlay);
        heading.setAlignment(Pos.CENTER_LEFT); HBox.setHgrow(heading, Priority.ALWAYS);
        HBox hero = new HBox(28, record, heading); hero.setAlignment(Pos.CENTER_LEFT); hero.getStyleClass().add("hero");
        hero.setMinHeight(250);
        search.setPromptText("Search your songs"); search.setAccessibleText("Search playlist");
        search.setPrefColumnCount(17); search.setMaxWidth(Double.MAX_VALUE);
        search.textProperty().addListener((obs, old, value) -> refreshTracks());
        Button clear = iconButton("Clear search", "close", () -> search.clear());
        clear.getStyleClass().add("clear-search");
        clear.visibleProperty().bind(search.textProperty().isNotEmpty());
        clear.managedProperty().bind(clear.visibleProperty());
        HBox searchBox = new HBox(7, Icons.of("search", 17), search, clear);
        HBox.setHgrow(search, Priority.ALWAYS); searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.getStyleClass().add("search-box"); searchBox.setMaxWidth(300);
        HBox.setHgrow(searchBox, Priority.ALWAYS);
        Button remove = action("Remove", "trash", this::removeSelected);
        remove.getStyleClass().add("quiet");
        remove.disableProperty().bind(tracks.getSelectionModel().selectedItemProperty().isNull());
        HBox toolbar = new HBox(14, label("Your playlist", "section-title"), spacer(), searchBox, remove);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        configureTracks();
        Label column = label("#       TITLE", "column-heading");
        Label type = label("FORMAT", "column-heading");
        HBox columns = new HBox(column, spacer(), type); columns.setPadding(new Insets(0, 26, 0, 16));
        status.getStyleClass().add("status"); status.setMaxWidth(Double.MAX_VALUE);
        VBox content = new VBox(17, top, hero, toolbar, columns, tracks, status);
        content.setPadding(new Insets(24, 24, 14, 24)); content.getStyleClass().add("content");
        content.setMinWidth(0); VBox.setVgrow(tracks, Priority.ALWAYS);
        return content;
    }

    private StackPane createRecord() {
        Circle disc = new Circle(70); disc.getStyleClass().add("disc");
        Circle groove1 = new Circle(57); groove1.getStyleClass().add("groove");
        Circle groove2 = new Circle(48); groove2.getStyleClass().add("groove");
        Circle middle = new Circle(24); middle.getStyleClass().add("disc-label");
        Circle hole = new Circle(5); hole.getStyleClass().add("disc-hole");
        Circle dot = new Circle(3); dot.getStyleClass().add("disc-hole"); dot.setTranslateY(-16);
        StackPane vinyl = new StackPane(disc, groove1, groove2, middle, hole, dot);
        vinyl.setMaxSize(150, 150);
        recordMotion = new RotateTransition(Duration.seconds(12), vinyl);
        recordMotion.setByAngle(360); recordMotion.setCycleCount(Animation.INDEFINITE);
        recordMotion.setInterpolator(Interpolator.LINEAR);
        StackPane art = new StackPane(vinyl);
        art.setMinSize(178,178); art.setPrefSize(178,178); art.setMaxSize(178,178);
        art.getStyleClass().add("cover-art");
        return art;
    }

    private void configureTracks() {
        VBox empty = new VBox(11, Icons.of("music", 35), emptyHeading, emptyHint);
        empty.setAlignment(Pos.CENTER); empty.getStyleClass().add("empty-state");
        tracks.setPlaceholder(empty); tracks.setMinHeight(80);
        tracks.setFixedCellSize(64);
        tracks.setCellFactory(view -> new ListCell<>() {
            @Override protected void updateItem(Song song, boolean empty) {
                super.updateItem(song, empty); setText(null);
                pseudoClassStateChanged(CURRENT, !empty && song != null && song.equals(current));
                if (empty || song == null) { setGraphic(null); setTooltip(null); setContextMenu(null); return; }
                boolean active = song.equals(current);
                Label number = label(String.format("%02d", playlist.indexOf(song) + 1), "track-number");
                number.setMinWidth(28);
                if (active) { number.setText(""); number.setGraphic(Icons.of(player.playingProperty().get() ? "volume" : "pause", 17)); }
                StackPane thumb = new StackPane(Icons.of("music", 19)); thumb.getStyleClass().add("track-art");
                thumb.setMinSize(38,38); thumb.setMaxSize(38,38);
                Label name = label(song.getTitle(), "track-title"); name.setMaxWidth(Double.MAX_VALUE);
                String parent = song.getPath().getParent() == null ? "Local audio" : song.getPath().getParent().getFileName() == null ? "Local audio" : song.getPath().getParent().getFileName().toString();
                Label folder = label(parent, "track-folder"); folder.setMaxWidth(Double.MAX_VALUE);
                VBox text = new VBox(3, name, folder); text.setMinWidth(0); HBox.setHgrow(text, Priority.ALWAYS);
                String filename = song.getTitle(); int dot = filename.lastIndexOf('.');
                Label format = label(dot < 0 ? "AUDIO" : filename.substring(dot+1).toUpperCase(Locale.ROOT), "format");
                format.setMinWidth(42);
                HBox row = new HBox(12, number, thumb, text, format); row.setAlignment(Pos.CENTER_LEFT);
                row.prefWidthProperty().bind(widthProperty().subtract(30));
                setGraphic(row); setTooltip(new Tooltip(song.getPath().toString()));
                MenuItem playItem = new MenuItem("Play song", Icons.of("play",16));
                playItem.setOnAction(event -> { mode.reset(); startSong(song, true); });
                MenuItem removeItem = new MenuItem("Remove from playlist", Icons.of("trash",16));
                removeItem.setOnAction(event -> { tracks.getSelectionModel().select(song); removeSelected(); });
                setContextMenu(new ContextMenu(playItem, removeItem));
            }
        });
        tracks.setOnMouseClicked(event -> { if (event.getClickCount() == 2) playSelection(); });
        tracks.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) { playSelection(); event.consume(); }
            if (event.getCode() == KeyCode.DELETE) { removeSelected(); event.consume(); }
        });
    }

    private VBox buildPlayerBar() {
        StackPane miniArt = new StackPane(Icons.of("music",24)); miniArt.getStyleClass().add("mini-art");
        miniArt.setMinSize(46,46); miniArt.setMaxSize(46,46);
        title.getStyleClass().add("now-title"); title.setMaxWidth(Double.MAX_VALUE);
        subtitle.getStyleClass().add("muted"); subtitle.setMaxWidth(Double.MAX_VALUE);
        VBox songText = new VBox(5, title, subtitle); songText.setMinWidth(0); HBox.setHgrow(songText, Priority.ALWAYS);
        HBox songInfo = new HBox(12, miniArt, songText); songInfo.setAlignment(Pos.CENTER_LEFT);
        songInfo.setMinWidth(150); songInfo.setPrefWidth(290);
        play.setGraphic(Icons.of("play",19)); play.getStyleClass().add("primary"); play.setMinWidth(102);
        play.setOnAction(event -> togglePlay());
        Button previous = action("Previous", "previous", this::previous); previous.getStyleClass().add("quiet");
        Button next = action("Next", "next", () -> next(false)); next.getStyleClass().add("quiet");
        Button stop = iconButton("Stop playback", "stop", () -> {
            player.stop(); playbackState.setText("PLAYBACK STOPPED"); status.setText("Playback stopped.");
        });
        HBox transport = new HBox(9, previous, play, next, stop); transport.setAlignment(Pos.CENTER);
        transport.setMinWidth(360); HBox.setHgrow(transport, Priority.ALWAYS);
        mute.setGraphic(Icons.of("volume",20)); mute.getStyleClass().add("icon-button");
        mute.setTooltip(new Tooltip("Mute / unmute (Ctrl + M)")); mute.setAccessibleText("Mute volume");
        mute.setOnAction(event -> toggleMute());
        volume.setPrefWidth(95); volume.setMinWidth(60); volume.setAccessibleText("Volume");
        Label percentage = label("60%", "muted"); percentage.setMinWidth(32);
        volume.valueProperty().addListener((obs, old, value) -> {
            player.setVolume(value.doubleValue()/100); percentage.setText(Math.round(value.doubleValue()) + "%");
            mute.setGraphic(Icons.of(value.doubleValue() == 0 ? "mute" : "volume",20));
            mute.setAccessibleText(value.doubleValue() == 0 ? "Unmute volume" : "Mute volume");
            colorSlider(volume, value.doubleValue()/100);
        });
        colorSlider(volume, .6);
        HBox loudness = new HBox(5, mute, volume, percentage); loudness.setAlignment(Pos.CENTER_RIGHT);
        loudness.setMinWidth(195);
        HBox main = new HBox(16, songInfo, transport, loudness); main.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(songInfo, Priority.ALWAYS);
        progress.setAccessibleText("Playback position"); HBox.setHgrow(progress, Priority.ALWAYS);
        elapsed.getStyleClass().add("time"); total.getStyleClass().add("time");
        HBox timeline = new HBox(12, elapsed, progress, total); timeline.setAlignment(Pos.CENTER);
        shuffle.setGraphic(Icons.of("shuffle",16)); shuffle.getStyleClass().add("mode-button");
        shuffle.setTooltip(new Tooltip("Toggle shuffle"));
        shuffle.setOnAction(event -> {
            mode = shuffle.isSelected() ? new ShuffleMode() : new SequentialMode();
            status.setText(shuffle.isSelected() ? "Shuffle on: every song gets its turn." : "Playing in playlist order.");
        });
        repeat.setCellFactory(list -> repeatCell()); repeat.setButtonCell(repeatCell());
        repeat.setAccessibleText("Repeat mode"); repeat.setPrefWidth(177);
        playbackState.getStyleClass().add("playback-state");
        HBox modes = new HBox(12, shuffle, repeat, spacer(), playbackState); modes.setAlignment(Pos.CENTER_LEFT);
        VBox bar = new VBox(9, timeline, main, modes); bar.getStyleClass().add("player-bar");
        bar.setPadding(new Insets(10, 26, 14, 26));
        return bar;
    }

    private ListCell<RepeatMode> repeatCell() {
        return new ListCell<>() {
            @Override protected void updateItem(RepeatMode item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.toString());
                setGraphic(empty || item == null ? null : Icons.of("repeat", 16));
            }
        };
    }
    private void toggleMute() {
        if (volume.getValue() > 0) { previousVolume = volume.getValue(); volume.setValue(0); }
        else volume.setValue(previousVolume > 0 ? previousVolume : 60);
    }
    private void updateProgressColor() { colorSlider(progress, progress.getValue()/progress.getMax()); }
    private static void colorSlider(Slider slider, double fraction) {
        double percent = Math.max(0, Math.min(100, fraction*100));
        slider.setStyle(String.format(Locale.ROOT,"-progress-fill: linear-gradient(to right, #1ed760 0%%, #1ed760 %.2f%%, #454545 %.2f%%, #454545 100%%);",percent,percent));
    }
    private void configureShortcuts(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            Node focus = scene.getFocusOwner();
            if (event.isControlDown()) {
                switch (event.getCode()) {
                    case O -> addSongs();
                    case S -> savePlaylist();
                    case F -> search.requestFocus();
                    case M -> toggleMute();
                    default -> { return; }
                }
                event.consume();
            } else if (event.getCode() == KeyCode.SPACE && !(focus instanceof TextInputControl)
                    && !(focus instanceof ButtonBase) && !(focus instanceof ComboBoxBase)) {
                togglePlay(); event.consume();
            }
        });
    }
    private static Region spacer() { Region region = new Region(); HBox.setHgrow(region, Priority.ALWAYS); return region; }
    private static Button action(String text, String icon, Runnable handler) {
        Button button = button(text, handler); button.setGraphic(Icons.of(icon,18)); return button;
    }
    private static Button iconButton(String text, String icon, Runnable handler) {
        Button button = action("",icon,handler); button.getStyleClass().add("icon-button");
        button.setAccessibleText(text); button.setTooltip(new Tooltip(text)); return button;
    }

    private void addSongs() {
        FileChooser chooser = new FileChooser(); chooser.setTitle("Add songs");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Audio files", "*.mp3", "*.wav", "*.m4a", "*.aif", "*.aiff", "*.MP3", "*.WAV", "*.M4A", "*.AIF", "*.AIFF"));
        List<File> files = chooser.showOpenMultipleDialog(stage);
        if (files == null) return;
        importSongs(files);
    }
    private void importSongs(List<File> files) {
        int added = 0;
        for (File file : files) if (file.isFile() && Song.isSupported(file.toPath()) && playlist.add(new Song(file.toPath()))) added++;
        if (added > 0) { setDirty(true); refreshTracks(); mode.reset(); }
        status.setText("Added " + added + " song(s). Duplicate entries are ignored.");
    }
    private void refreshTracks() {
        Song selected = tracks.getSelectionModel().getSelectedItem();
        String query = search.getText().strip().toLowerCase(Locale.ROOT);
        tracks.getItems().setAll(playlist.getSongs().stream()
                .filter(song -> song.getTitle().toLowerCase(Locale.ROOT).contains(query)).toList());
        emptyHeading.setText(query.isEmpty() ? "Make this space yours" : "No matching songs");
        emptyHint.setText(query.isEmpty() ? "Add songs or drop audio files into the window." : "Try another name or clear your search.");
        if (selected != null && tracks.getItems().contains(selected)) tracks.getSelectionModel().select(selected);
        else if (current != null && tracks.getItems().contains(current)) tracks.getSelectionModel().select(current);
        count.setText(playlist.size() + (playlist.size() == 1 ? " song" : " songs"));
    }
    private void playSelection() {
        Song selected = tracks.getSelectionModel().getSelectedItem();
        if (selected != null) { mode.reset(); startSong(selected, true); }
    }
    private void togglePlay() {
        Song selected = tracks.getSelectionModel().getSelectedItem();
        if (selected != null && !selected.equals(current)) { mode.reset(); startSong(selected, true); }
        else if (player.isLoaded()) player.toggle();
        else if (current != null) startSong(current, false);
        else if (playlist.size() > 0) startSong(playlist.get(0), false);
        else status.setText("Add a song to start listening.");
    }
    private void startSong(Song song, boolean remember) {
        if (remember && current != null && !current.equals(song)) {
            history.push(current);
            if (history.size() > 1000) history.removeLast();
        }
        current = song;
        if (tracks.getItems().contains(song)) { tracks.getSelectionModel().select(song); tracks.scrollTo(song); }
        else tracks.getSelectionModel().clearSelection();
        tracks.refresh();
        title.setText(song.getTitle()); title.setTooltip(new Tooltip(song.getTitle()));
        subtitle.setText("Local audio • " + song.getTitle().substring(song.getTitle().lastIndexOf('.') + 1).toUpperCase(Locale.ROOT));
        playbackState.setText("LOADING TRACK");
        status.setText("Selected: " + song.getTitle());
        player.load(song);
        if (!player.readyProperty().get() && player.isLoaded()) playbackState.setText("LOADING TRACK");
    }
    private void next(boolean automatic) {
        int index = mode.nextIndex(playlist.indexOf(current), playlist.size(), repeat.getValue() == RepeatMode.ALL);
        if (index < 0 && !automatic) {
            mode.reset();
            index = mode.nextIndex(playlist.indexOf(current), playlist.size(), true);
        }
        if (index >= 0) startSong(playlist.get(index), true);
        else {
            status.setText(playlist.size() == 0 ? "Add a song to start listening." : "Playlist finished. Press Play to replay the last song.");
            playbackState.setText(playlist.size() == 0 ? "READY TO LISTEN" : "PLAYLIST FINISHED");
        }
    }
    private void previous() {
        if (playlist.size() == 0) return;
        Song previous = history.isEmpty() ? playlist.get(Math.max(0, playlist.indexOf(current) - 1)) : history.pop();
        mode.reset(); startSong(previous, false);
    }
    private void finished() {
        if (repeat.getValue() == RepeatMode.ONE) player.replay();
        else next(true);
    }
    private void removeSelected() {
        Song selected = tracks.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        if (selected.equals(current)) resetPlayer();
        playlist.remove(selected); history.removeIf(selected::equals);
        mode.reset(); setDirty(true); refreshTracks();
        status.setText("Removed from the playlist. The audio file was kept.");
    }
    private void resetPlayer() {
        player.close(); current = null;
        title.setText("Your next favorite moment."); title.setTooltip(null);
        subtitle.setText("Choose a song to start listening"); playbackState.setText("READY TO LISTEN");
        recordMotion.stop();
    }
    private FileChooser playlistChooser(String heading) {
        FileChooser chooser = new FileChooser(); chooser.setTitle(heading);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("UTF-8 playlists", "*.m3u8"));
        return chooser;
    }
    private boolean savePlaylist() {
        FileChooser chooser = playlistChooser("Save playlist"); chooser.setInitialFileName("My Playlist.m3u8");
        File file = chooser.showSaveDialog(stage);
        if (file == null) return false;
        try {
            storage.save(file.toPath(), playlist.getSongs());
            setDirty(false); status.setText("Playlist saved: " + file.getName()); return true;
        } catch (IOException ex) { showError("Could not save the playlist. Check the folder and its permissions."); return false; }
    }
    private void loadPlaylist() {
        File file = playlistChooser("Load playlist").showOpenDialog(stage);
        if (file == null) return;
        try {
            PlaylistStorage.LoadResult result = storage.load(file.toPath());
            if (!confirmDiscard()) return;
            resetPlayer(); playlist.clear(); history.clear(); mode.reset();
            for (Song song : result.songs()) playlist.add(song);
            search.clear(); refreshTracks(); setDirty(false);
            status.setText("Loaded " + playlist.size() + " song(s). " + result.skipped() + " missing or unsupported entries skipped.");
        } catch (IOException ex) { showError("Could not read this playlist. Choose a UTF-8 .m3u8 file under 1 MB."); }
    }
    private boolean confirmDiscard() {
        if (!dirty) return true;
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.initOwner(stage); alert.setTitle("Save your playlist?");
        alert.setHeaderText("Your playlist has unsaved changes.");
        alert.setContentText("Save the playlist before continuing?");
        ButtonType save = new ButtonType("Save");
        ButtonType discard = new ButtonType("Discard");
        alert.getButtonTypes().setAll(save, discard, ButtonType.CANCEL);
        ButtonType answer = alert.showAndWait().orElse(ButtonType.CANCEL);
        return answer == discard || (answer == save && savePlaylist());
    }
    private void setDirty(boolean value) { dirty = value; updateWindowTitle(); }
    private void updateWindowTitle() { stage.setTitle("Melody - Music Player" + (dirty ? " *" : "")); }
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.initOwner(stage); alert.setTitle("Melody"); alert.setHeaderText("Something needs your attention"); alert.show();
    }
    private static Button button(String text, Runnable action) {
        Button button = new Button(text); button.setOnAction(event -> action.run()); return button;
    }
    private static Label label(String text, String style) {
        Label label = new Label(text); label.getStyleClass().add(style); return label;
    }
    private static String time(double seconds) {
        long value = (long) Math.max(0, seconds); return "%d:%02d".formatted(value / 60, value % 60);
    }
    @Override public void stop() { if (recordMotion != null) recordMotion.stop(); player.close(); }
}
