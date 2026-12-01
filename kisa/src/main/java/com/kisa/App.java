package com.kisa;

import com.kisa.model.TaskStore;
import com.kisa.ui.MainView;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        MainView root = new MainView(new TaskStore());
        Scene scene = new Scene(root, 380, 680);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        stage.setTitle("Kisa");
        stage.getIcons().add(new Image(getClass().getResourceAsStream("icon.png")));
        stage.setMinWidth(340);
        stage.setMinHeight(560);
        stage.setScene(scene);
        // Closing the main window should also close any open desktop alerts.
        stage.setOnCloseRequest(e -> Platform.exit());
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
