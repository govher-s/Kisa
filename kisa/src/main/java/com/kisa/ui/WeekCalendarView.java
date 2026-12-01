package com.kisa.ui;

import com.kisa.model.TaskStore;
import javafx.beans.property.ObjectProperty;
import javafx.collections.ListChangeListener;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.Locale;

public class WeekCalendarView extends VBox {

    private static final DateTimeFormatter MONTH_YEAR = DateTimeFormatter.ofPattern("MMMM yyyy");

    private final ObjectProperty<LocalDate> selectedDate;
    private final TaskStore store;
    private final Label monthLabel = new Label();
    private final GridPane grid = new GridPane();

    public WeekCalendarView(ObjectProperty<LocalDate> selectedDate, TaskStore store) {
        this.selectedDate = selectedDate;
        this.store = store;
        getStyleClass().add("card");
        setSpacing(10);

        Button prev = new Button("‹");
        Button next = new Button("›");
        prev.getStyleClass().add("nav-button");
        next.getStyleClass().add("nav-button");
        prev.setOnAction(e -> selectedDate.set(selectedDate.get().minusWeeks(1)));
        next.setOnAction(e -> selectedDate.set(selectedDate.get().plusWeeks(1)));
        monthLabel.getStyleClass().add("month-label");

        Region left = new Region();
        Region right = new Region();
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);
        HBox nav = new HBox(prev, left, monthLabel, right, next);
        nav.setAlignment(Pos.CENTER);

        for (int i = 0; i < 7; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(100.0 / 7);
            column.setHalignment(HPos.CENTER);
            grid.getColumnConstraints().add(column);
        }
        grid.setVgap(6);

        getChildren().addAll(nav, grid);

        selectedDate.addListener((obs, old, value) -> refresh());
        store.getTasks().addListener((ListChangeListener<Object>) change -> refresh());
        refresh();
    }

    private void refresh() {
        LocalDate selected = selectedDate.get();
        LocalDate weekStart = selected.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        monthLabel.setText(selected.format(MONTH_YEAR));
        grid.getChildren().clear();

        for (int i = 0; i < 7; i++) {
            LocalDate date = weekStart.plusDays(i);

            Label name = new Label(date.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.getDefault()).toUpperCase());
            name.getStyleClass().add("weekday-label");
            grid.add(name, i, 0);

            Label number = new Label(String.valueOf(date.getDayOfMonth()));
            number.getStyleClass().add("day-number");
            if (date.equals(selected)) {
                number.getStyleClass().add("selected");
            } else if (date.equals(LocalDate.now())) {
                number.getStyleClass().add("today");
            }

            Region dot = new Region();
            dot.getStyleClass().add("task-dot");
            dot.setVisible(store.hasTasksOn(date));

            VBox cell = new VBox(3, number, dot);
            cell.setAlignment(Pos.TOP_CENTER);
            cell.getStyleClass().add("day-cell");
            cell.setOnMouseClicked(e -> selectedDate.set(date));
            grid.add(cell, i, 1);
        }
    }
}
