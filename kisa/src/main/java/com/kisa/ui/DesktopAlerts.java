package com.kisa.ui;

import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Small always-on-top windows stacked in the top-right corner of the screen, so alerts are visible
 * over every other app on the desktop, even when Kisa is minimised or behind other windows.
 * Each alert stays until it is clicked or closed by the app.
 */
public class DesktopAlerts {

    private static final double WIDTH = 320;
    private static final double MARGIN = 16;
    private static final double GAP = 10;
    private static final String STYLESHEET = DesktopAlerts.class.getResource("/com/kisa/styles.css").toExternalForm();

    private final Map<Object, Stage> open = new LinkedHashMap<>();

    public void show(Object key, String styleClass, String heading, String message) {
        close(key);

        Label title = new Label(heading);
        title.getStyleClass().add("alert-heading");
        Label body = new Label(message);
        body.getStyleClass().add("alert-message");
        body.setWrapText(true);
        Label hint = new Label("Click to dismiss");
        hint.getStyleClass().add("alert-hint");

        VBox box = new VBox(4, title, body, hint);
        box.getStyleClass().addAll("desktop-alert", styleClass);
        box.setPrefWidth(WIDTH);
        box.setMinWidth(WIDTH);
        box.setMaxWidth(WIDTH);
        box.setOnMouseClicked(e -> close(key));

        Scene scene = new Scene(box);
        scene.getStylesheets().add(STYLESHEET);

        Stage stage = new Stage(StageStyle.UNDECORATED);
        stage.setTitle("Kisa");
        stage.setAlwaysOnTop(true);
        stage.setResizable(false);
        stage.setScene(scene);
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        stage.setX(screen.getMaxX() - WIDTH - MARGIN);
        stage.setY(screen.getMinY() + MARGIN);

        open.put(key, stage);
        stage.show();
        stage.toFront();
        layout();
    }

    public void close(Object key) {
        Stage stage = open.remove(key);
        if (stage != null) {
            stage.close();
            layout();
        }
    }

    private void layout() {
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        double y = screen.getMinY() + MARGIN;
        for (Stage stage : open.values()) {
            stage.setX(screen.getMaxX() - stage.getWidth() - MARGIN);
            stage.setY(y);
            y += stage.getHeight() + GAP;
        }
    }
}
