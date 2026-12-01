package com.kisa.ui;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/** Transparent overlay that stacks short on-screen messages at the top of the window. */
public class ToastLayer extends VBox {

    public ToastLayer() {
        setSpacing(8);
        setAlignment(Pos.TOP_CENTER);
        setPickOnBounds(false);
        getStyleClass().add("toast-layer");
    }

    /** A cheerful message that fades away by itself. */
    public void success(String message) {
        Label toast = createToast(message, "toast-success");
        FadeTransition in = fade(toast, 0, 1, 200);
        PauseTransition hold = new PauseTransition(Duration.seconds(2.2));
        FadeTransition out = fade(toast, 1, 0, 400);
        SequentialTransition sequence = new SequentialTransition(in, hold, out);
        sequence.setOnFinished(e -> getChildren().remove(toast));
        sequence.play();
    }

    private Label createToast(String message, String styleClass) {
        Label toast = new Label(message);
        toast.getStyleClass().addAll("toast", styleClass);
        toast.setWrapText(true);
        toast.setMaxWidth(320);
        toast.setOpacity(0);
        getChildren().add(toast);
        return toast;
    }

    private static FadeTransition fade(Label node, double from, double to, int millis) {
        FadeTransition fade = new FadeTransition(Duration.millis(millis), node);
        fade.setFromValue(from);
        fade.setToValue(to);
        return fade;
    }
}
