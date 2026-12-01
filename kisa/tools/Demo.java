package com.kisa;

import com.kisa.model.Priority;
import com.kisa.model.Task;
import com.kisa.model.TaskStore;
import com.kisa.ui.MainView;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Opens Kisa with example tasks so the reminder and overdue alerts show up straight away. */
public class Demo extends Application {

    @Override
    public void start(Stage stage) {
        LocalDateTime now = LocalDateTime.now().withSecond(0).withNano(0);
        LocalDate today = now.toLocalDate();
        LocalDateTime soon = now.plusMinutes(10);
        LocalDateTime missed = now.minusHours(1);

        TaskStore store = new TaskStore();
        store.add(new Task("Submit report", Priority.HIGH, soon.toLocalDate(), soon.toLocalTime()));
        store.add(new Task("Call dentist", Priority.LOW, missed.toLocalDate(), missed.toLocalTime()));
        store.add(new Task("Study for CSC 464 exam", Priority.MEDIUM, today, LocalTime.of(23, 0)));
        store.add(new Task("Buy groceries", Priority.LOW, today));

        Scene scene = new Scene(new MainView(store), 380, 680);
        scene.getStylesheets().add(App.class.getResource("styles.css").toExternalForm());
        stage.setTitle("Kisa (demo)");
        stage.getIcons().add(new Image(App.class.getResourceAsStream("icon.png")));
        stage.setScene(scene);
        stage.setOnCloseRequest(e -> Platform.exit());
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
