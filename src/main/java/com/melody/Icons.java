package com.melody;

import javafx.scene.layout.Pane;
import javafx.scene.shape.SVGPath;
import javafx.scene.transform.Scale;

/** Small original vector icons. No image files, icon fonts, or extra dependencies. */
public final class Icons {
    private Icons() { }
    public static Pane of(String name, double size) {
        String data = switch (name) {
            case "play" -> "M8 5 L19 12 L8 19 Z";
            case "pause" -> "M8 5 L8 19 M16 5 L16 19";
            case "next" -> "M5 5 L15 12 L5 19 Z M19 5 L19 19";
            case "previous" -> "M19 5 L9 12 L19 19 Z M5 5 L5 19";
            case "stop" -> "M6 6 H18 V18 H6 Z";
            case "plus" -> "M12 5 V19 M5 12 H19";
            case "music" -> "M9 17 V5 L20 3 V15 M9 8 L20 6 M9 17 C9 21 2 22 2 18 C2 15 9 14 9 17 M20 15 C20 19 13 20 13 16 C13 13 20 12 20 15";
            case "library" -> "M4 4 V20 M9 4 V20 M14 5 L19 4 L22 19 L17 20 Z";
            case "search" -> "M16 10 A6 6 0 1 1 4 10 A6 6 0 1 1 16 10 M15 15 L21 21";
            case "folder" -> "M3 7 V4 H10 L13 7 H21 V20 H3 Z";
            case "save" -> "M4 3 H17 L21 7 V21 H3 V3 Z M7 3 V9 H16 V3 M7 21 V14 H17 V21";
            case "trash" -> "M3 6 H21 M9 6 V3 H15 V6 M6 6 L7 21 H17 L18 6 M10 10 V17 M14 10 V17";
            case "shuffle" -> "M3 6 H5 C10 6 14 18 19 18 H21 M18 15 L21 18 L18 21 M3 18 H5 C7 18 9 15 10 13 M14 9 C16 6 17 6 21 6 M18 3 L21 6 L18 9";
            case "repeat" -> "M4 10 V7 Q4 5 7 5 H20 M17 2 L20 5 L17 8 M20 14 V17 Q20 19 17 19 H4 M7 16 L4 19 L7 22";
            case "volume" -> "M3 9 H7 L12 5 V19 L7 15 H3 Z M16 8 Q20 12 16 16 M19 5 Q25 12 19 19";
            case "mute" -> "M3 9 H7 L12 5 V19 L7 15 H3 Z M17 9 L22 15 M22 9 L17 15";
            case "headphones" -> "M3 14 V11 A9 9 0 0 1 21 11 V14 M3 12 H7 V21 H3 Z M17 12 H21 V21 H17 Z";
            case "close" -> "M6 6 L18 18 M18 6 L6 18";
            case "keyboard" -> "M2 5 H22 V19 H2 Z M6 9 H7 M11 9 H12 M16 9 H17 M6 13 H7 M11 13 H12 M16 13 H17 M7 16 H17";
            default -> "M12 3 V15 M12 20 V21";
        };
        SVGPath path = new SVGPath(); path.setContent(data); path.getStyleClass().add("icon-path");
        path.getTransforms().add(new Scale(size / 24, size / 24));
        Pane pane = new Pane(path);
        pane.setMinSize(size, size); pane.setPrefSize(size, size); pane.setMaxSize(size, size);
        pane.setMouseTransparent(true);
        return pane;
    }
}
