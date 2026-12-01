package com.kisa.ui;

import com.kisa.model.Task;
import com.kisa.model.TaskStore;
import javafx.beans.property.ObjectProperty;
import javafx.collections.ListChangeListener;
import javafx.geometry.Pos;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TaskListView extends VBox {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final String FLAG_PATH = "M1 0 H3 V18 H1 Z M3 1 L14 5 L3 9 Z";

    private final ObjectProperty<LocalDate> selectedDate;
    private final TaskStore store;
    private final VBox rows = new VBox(10);

    public TaskListView(ObjectProperty<LocalDate> selectedDate, TaskStore store) {
        this.selectedDate = selectedDate;
        this.store = store;
        setSpacing(10);

        Label heading = new Label("Your tasks");
        heading.getStyleClass().add("section-title");

        ScrollPane scroll = new ScrollPane(rows);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("task-scroll");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        getChildren().addAll(heading, scroll);

        selectedDate.addListener((obs, old, value) -> refresh());
        store.getTasks().addListener((ListChangeListener<Task>) change -> refresh());
        refresh();
    }

    public void refresh() {
        List<Task> tasks = store.tasksOn(selectedDate.get());
        if (tasks.isEmpty()) {
            Label empty = new Label("Nothing planned. Tap + to add a task.");
            empty.getStyleClass().add("empty-label");
            rows.getChildren().setAll(empty);
            return;
        }
        rows.getChildren().setAll(tasks.stream().map(this::createRow).toList());
    }

    private HBox createRow(Task task) {
        CheckBox check = new CheckBox();
        check.setSelected(task.isDone());
        check.selectedProperty().addListener((obs, old, value) -> task.setDone(value));

        Label title = new Label(task.getTitle());
        title.getStyleClass().add("task-title");
        title.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(title, Priority.ALWAYS);

        boolean overdue = task.isOverdue(LocalDateTime.now());
        String timeText = task.getTime() == null ? "" : task.getTime().format(TIME);
        if (overdue) {
            timeText = timeText.isEmpty() ? "Overdue" : timeText + " · Overdue";
        }
        Label time = new Label(timeText);
        time.getStyleClass().add("task-time");
        time.setMinWidth(Region.USE_PREF_SIZE);
        time.setVisible(!timeText.isEmpty());
        time.setManaged(!timeText.isEmpty());

        SVGPath flag = new SVGPath();
        flag.setContent(FLAG_PATH);
        flag.getStyleClass().add("flag");

        HBox row = new HBox(12, check, title, time, flag);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().addAll("task-row", task.getPriority().getStyleClass());
        if (task.isDone()) {
            row.getStyleClass().add("done");
        }
        if (overdue) {
            row.getStyleClass().add("overdue");
        }

        MenuItem edit = new MenuItem("Edit");
        edit.setOnAction(e -> edit(task));
        MenuItem delete = new MenuItem("Delete");
        delete.setOnAction(e -> store.remove(task));
        ContextMenu menu = new ContextMenu(edit, delete);
        row.setOnContextMenuRequested(e -> menu.show(row, e.getScreenX(), e.getScreenY()));
        row.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2) {
                edit(task);
            }
        });
        return row;
    }

    private void edit(Task task) {
        new TaskDialog(getScene().getWindow(), task, task.getDate()).showAndWait();
    }
}
