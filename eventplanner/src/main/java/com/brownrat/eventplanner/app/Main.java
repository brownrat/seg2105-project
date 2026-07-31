package com.brownrat.eventplanner.app;

import java.time.LocalDate;
import java.time.LocalTime;

import com.brownrat.eventplanner.dao.DatabaseInitializer;
import com.brownrat.eventplanner.dao.EventDAO;
import com.brownrat.eventplanner.model.Attendee;
import com.brownrat.eventplanner.model.Event;
import com.brownrat.eventplanner.service.ValidationException;
import com.brownrat.eventplanner.service.ValidationService;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        stage.setTitle("Event Planner");

        Scene scene = new Scene(new Label("Hello, Event Planner!"), 400, 300);

        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {

        DatabaseInitializer.initialize();
        EventDAO dao = new EventDAO();

        Event event = new Event();

        event.setDate(LocalDate.now().minusDays(0));
        event.setEndTime(LocalTime.now().minusHours(0));
        event.setStartTime(LocalTime.now().minusHours(1));
        event.setName("12345678901234567890123456789012345678901234567890"
        		+ "123456789012345678901234567890123456789012345678901234567890");

        try {

            new ValidationService().validate(event);

            System.out.println("Valid");

        } catch (ValidationException e) {

            System.out.println(e.getMessage());

        }

        launch(args);
    }
}