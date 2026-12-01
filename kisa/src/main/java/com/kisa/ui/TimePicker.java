package com.kisa.ui;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Pos;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;

import java.time.LocalTime;

public class TimePicker extends HBox {

    private final ObjectProperty<LocalTime> value = new SimpleObjectProperty<>();
    private final CheckBox enabled = new CheckBox("Set time");
    private final Spinner<Integer> hour = createSpinner(23, 1);
    private final Spinner<Integer> minute = createSpinner(59, 5);

    public TimePicker(LocalTime initial) {
        super(8);
        setAlignment(Pos.CENTER_LEFT);
        getStyleClass().add("time-picker");

        LocalTime start = initial != null ? initial : LocalTime.now().plusHours(1).withMinute(0);
        hour.getValueFactory().setValue(start.getHour());
        minute.getValueFactory().setValue(start.getMinute());
        enabled.setSelected(initial != null);

        Label colon = new Label(":");
        colon.getStyleClass().add("time-colon");
        HBox spinners = new HBox(4, hour, colon, minute);
        spinners.setAlignment(Pos.CENTER_LEFT);
        spinners.disableProperty().bind(enabled.selectedProperty().not());

        getChildren().addAll(enabled, spinners);

        enabled.selectedProperty().addListener((obs, old, on) -> update());
        hour.valueProperty().addListener((obs, old, v) -> update());
        minute.valueProperty().addListener((obs, old, v) -> update());
        update();
    }

    public ObjectProperty<LocalTime> valueProperty() { return value; }
    public LocalTime getValue() { return value.get(); }

    private void update() {
        value.set(enabled.isSelected() ? LocalTime.of(hour.getValue(), minute.getValue()) : null);
    }

    private static Spinner<Integer> createSpinner(int max, int step) {
        SpinnerValueFactory.IntegerSpinnerValueFactory factory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(0, max, 0, step);
        factory.setWrapAround(true);
        factory.setConverter(new StringConverter<>() {
            @Override
            public String toString(Integer v) {
                return v == null ? "" : String.format("%02d", v);
            }

            @Override
            public Integer fromString(String text) {
                try {
                    int parsed = Integer.parseInt(text.strip());
                    return Math.max(0, Math.min(max, parsed));
                } catch (NumberFormatException e) {
                    return factory.getValue();
                }
            }
        });

        Spinner<Integer> spinner = new Spinner<>(factory);
        spinner.setEditable(true);
        spinner.setPrefWidth(70);
        spinner.getStyleClass().add(Spinner.STYLE_CLASS_SPLIT_ARROWS_VERTICAL);
        spinner.getEditor().focusedProperty().addListener((obs, was, focused) -> {
            if (!focused) {
                spinner.increment(0);
            }
        });
        return spinner;
    }
}
