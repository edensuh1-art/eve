package edu.augustana.csc305.project;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class ProjectApp extends Application {

    @Override public void start(Stage stage) throws IOException {
        Scene scene = new Scene(new HelloView(), 1000, 640);
        stage.setScene(scene);
        stage.setTitle("Tournament Manager");
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
