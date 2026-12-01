package com.kisa.ui;

import javafx.beans.property.ObjectProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

public class HeaderView extends HBox {

    private final Label dayOfWeek = new Label();
    private final Label month = new Label();
    private final Label dayOfMonth = new Label();

    public HeaderView(ObjectProperty<LocalDate> selectedDate, PetView pet) {
        getStyleClass().add("header");
        setAlignment(Pos.TOP_LEFT);

        dayOfWeek.getStyleClass().add("header-day");
        month.getStyleClass().add("header-month");
        dayOfMonth.getStyleClass().add("header-date");

        VBox date = new VBox(dayOfWeek, month, dayOfMonth);
        date.setAlignment(Pos.TOP_CENTER);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        getChildren().addAll(date, spacer, pet);

        selectedDate.addListener((obs, old, value) -> show(value));
        show(selectedDate.get());
    }

    private void show(LocalDate date) {
        dayOfWeek.setText(date.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.getDefault()).toUpperCase());
        month.setText(date.getMonth().getDisplayName(TextStyle.SHORT, Locale.getDefault()).toUpperCase());
        dayOfMonth.setText(String.valueOf(date.getDayOfMonth()));
    }
}
