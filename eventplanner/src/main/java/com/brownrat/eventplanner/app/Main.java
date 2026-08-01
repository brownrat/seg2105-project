package com.brownrat.eventplanner.app;

import com.brownrat.eventplanner.ui.MainWindow;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        MainWindow root = new MainWindow();

        Scene scene = new Scene(root, 1000, 700);

        stage.setTitle("Event Planner");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}