package com.kisa.ui;

import com.kisa.model.Mood;
import com.kisa.model.Task;
import com.kisa.model.TaskStore;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.ListChangeListener;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

public class MainView extends StackPane {

    private static final java.time.Duration REMINDER_LEAD = java.time.Duration.ofMinutes(30);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private enum AlertKind { DUE_SOON, OVERDUE }
    private record AlertKey(Task task, AlertKind kind) { }

    private final ObjectProperty<LocalDate> selectedDate = new SimpleObjectProperty<>(LocalDate.now());
    private final TaskStore store;
    private final PetView pet = new PetView();
    private final Label moodLabel = new Label();
    private final ToastLayer toasts = new ToastLayer();
    private final TaskListView tasks;
    private final DesktopAlerts alerts = new DesktopAlerts();
    /** Each alert only pops up once per deadline. */
    private final Set<Task> reminded = Collections.newSetFromMap(new IdentityHashMap<>());
    private final Set<Task> warned = Collections.newSetFromMap(new IdentityHashMap<>());

    public MainView(TaskStore store) {
        this.store = store;

        HeaderView header = new HeaderView(selectedDate, pet);
        WeekCalendarView calendar = new WeekCalendarView(selectedDate, store);
        calendar.managedProperty().bind(calendar.visibleProperty());

        Hyperlink calendarToggle = new Hyperlink();
        calendarToggle.getStyleClass().add("calendar-toggle");
        calendarToggle.textProperty().bind(calendar.visibleProperty()
                .map(visible -> (visible ? "▾" : "▸") + "  Calendar"));
        calendarToggle.setOnAction(e -> calendar.setVisible(!calendar.isVisible()));

        moodLabel.getStyleClass().add("mood-label");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox toggleRow = new HBox(calendarToggle, spacer, moodLabel);
        toggleRow.setAlignment(Pos.CENTER_LEFT);

        tasks = new TaskListView(selectedDate, store);
        VBox.setVgrow(tasks, Priority.ALWAYS);

        Button add = new Button("+");
        add.getStyleClass().add("add-button");
        add.setOnAction(e -> new TaskDialog(getScene().getWindow(), null, selectedDate.get())
                .showAndWait()
                .ifPresent(store::add));
        HBox addRow = new HBox(add);
        addRow.setAlignment(Pos.CENTER);

        VBox content = new VBox(14, header, toggleRow, calendar, tasks, addRow);
        content.getStyleClass().add("main");
        getChildren().addAll(content, toasts);

        store.getTasks().forEach(this::watch);
        store.getTasks().addListener((ListChangeListener<Task>) change -> {
            while (change.next()) {
                change.getAddedSubList().forEach(this::watch);
                change.getRemoved().forEach(this::forget);
            }
            checkDeadlines();
        });

        //check task deadlines for warnings
        Timeline clock = new Timeline(new KeyFrame(Duration.seconds(15), e -> {
            checkDeadlines();
            tasks.refresh();
        }));
        clock.setCycleCount(Timeline.INDEFINITE);
        clock.play();

        checkDeadlines();
    }

    private void watch(Task task) {
        task.doneProperty().addListener((obs, wasDone, isDone) -> {
            if (isDone && !wasDone) {
                toasts.success("Well done! \"" + task.getTitle() + "\" is finished!");
            }
        });
    }

    private void checkDeadlines() {
        LocalDateTime now = LocalDateTime.now();
        for (Task task : store.getTasks()) {
            AlertKey soonKey = new AlertKey(task, AlertKind.DUE_SOON);
            AlertKey overdueKey = new AlertKey(task, AlertKind.OVERDUE);

            if (task.isDueWithin(now, REMINDER_LEAD)) {
                if (reminded.add(task)) {
                    alerts.show(soonKey, "alert-reminder", "Deadline coming up", dueSoonMessage(task, now));
                }
            } else {
                // Done, moved further out, or now overdue: the reminder no longer applies.
                reminded.remove(task);
                alerts.close(soonKey);
            }

            if (task.isOverdue(now)) {
                if (warned.add(task)) {
                    alerts.show(overdueKey, "alert-overdue", "⚠  Overdue", "\"" + task.getTitle() + "\" wasn't done in time!");
                }
            } else {
                warned.remove(task);
                alerts.close(overdueKey);
            }
        }
        updateMood(now);
    }

    private static String dueSoonMessage(Task task, LocalDateTime now) {
        long minutes = Math.max(1, (long) Math.ceil(
                java.time.Duration.between(now, task.getDeadline()).getSeconds() / 60.0));
        String when = task.getTime() == null
                ? "by the end of today"
                : "at " + task.getTime().format(TIME);
        return "\"" + task.getTitle() + "\" is due " + when + " (in " + minutes + " min).";
    }

    private void forget(Task task) {
        reminded.remove(task);
        warned.remove(task);
        alerts.close(new AlertKey(task, AlertKind.DUE_SOON));
        alerts.close(new AlertKey(task, AlertKind.OVERDUE));
    }

    private void updateMood(LocalDateTime now) {
        Mood mood = store.moodAt(now);
        pet.setMood(mood);
        moodLabel.setText(mood.getMessage());
    }
}
