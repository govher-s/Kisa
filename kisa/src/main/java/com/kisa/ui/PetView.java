package com.kisa.ui;

import com.kisa.model.Mood;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public class PetView extends StackPane {

    private static final String IMAGE = "/com/kisa/catCalio.png";

    private final Tooltip tooltip = new Tooltip();

    public PetView() {
        ImageView image = new ImageView(new Image(PetView.class.getResourceAsStream(IMAGE)));
        image.setFitWidth(150);
        image.setPreserveRatio(true);
        image.setSmooth(true);
        getChildren().add(image);
        Tooltip.install(this, tooltip);
    }

    public void setMood(Mood mood) {
        tooltip.setText(mood.getMessage());
    }
}
