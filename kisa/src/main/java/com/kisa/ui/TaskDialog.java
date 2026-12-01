package com.kisa.ui;

import com.kisa.model.Priority;
import com.kisa.model.Task;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Window;

import java.time.LocalDate;
import java.time.LocalTime;

public class TaskDialog extends Dialog<Task> {

    public TaskDialog(Window owner, Task existing, LocalDate defaultDate) {
        initOwner(owner);
        setTitle(existing == null ? "New task" : "Edit task");
        setHeaderText(null);

        TextField title = new TextField(existing == null ? "" : existing.getTitle());
        title.setPromptText("What do you need to do?");
        ComboBox<Priority> priority = new ComboBox<>();
        priority.getItems().setAll(Priority.values());
        priority.setValue(existing == null ? Priority.MEDIUM : existing.getPriority());
        DatePicker date = new DatePicker(existing == null ? defaultDate : existing.getDate());
        TimePicker time = new TimePicker(existing == null ? null : existing.getTime());

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Task"), title);
        form.addRow(1, new Label("Priority"), priority);
        form.addRow(2, new Label("Date"), date);
        form.addRow(3, new Label("Time"), time);
        getDialogPane().setContent(form);
        getDialogPane().getStylesheets().addAll(owner.getScene().getStylesheets());

        ButtonType save = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);
        Node saveButton = getDialogPane().lookupButton(save);
        saveButton.disableProperty().bind(title.textProperty().isEmpty().or(date.valueProperty().isNull()));

        setResultConverter(button -> {
            if (button != save) {
                return null;
            }
            String text = title.getText().strip();
            LocalTime chosenTime = time.getValue();
            if (existing == null) {
                return new Task(text, priority.getValue(), date.getValue(), chosenTime);
            }
            existing.setTitle(text);
            existing.setPriority(priority.getValue());
            existing.setDate(date.getValue());
            existing.setTime(chosenTime);
            return existing;
        });

        Platform.runLater(title::requestFocus);
    }
}
