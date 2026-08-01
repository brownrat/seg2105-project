package com.brownrat.eventplanner.ui;

import com.brownrat.eventplanner.service.EventService;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Separator;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.BorderPane;
import java.util.Optional;

import com.brownrat.eventplanner.model.Event;
import com.brownrat.eventplanner.service.ValidationException;
import com.brownrat.eventplanner.ui.dialog.EventDialog;
import javafx.scene.layout.VBox;

public class MainWindow extends BorderPane {

    private final EventService eventService;

    private Button newButton;
    private Button editButton;
    private Button deleteButton;

    private Label statusLabel;

    public MainWindow() {

        eventService = new EventService();

        createMenu();
        createToolbar();
        createCenter();
        createStatusBar();
    }

    private void createMenu() {

    	MenuItem exitItem = new MenuItem("Exit");
    	exitItem.setOnAction(e -> javafx.application.Platform.exit());

    	Menu fileMenu = new Menu("File");
    	fileMenu.getItems().add(exitItem);

        Menu helpMenu = new Menu("Help");
        helpMenu.getItems().add(new MenuItem("About"));

        MenuBar menuBar = new MenuBar(fileMenu, helpMenu);

        setTop(menuBar);
    }

    private void createToolbar() {

        newButton = new Button("New Event");
        editButton = new Button("Edit");
        deleteButton = new Button("Delete");

        editButton.setDisable(true);
        deleteButton.setDisable(true);

        ToolBar toolBar =
                new ToolBar(
                        newButton,
                        editButton,
                        deleteButton
                );
        
        newButton.setOnAction(e -> createNewEvent());

        VBox top = new VBox(getTop(), toolBar);

        setTop(top);
    }

    private void createCenter() {

        Label placeholder =
                new Label("Calendar will appear here.");

        BorderPane.setMargin(placeholder, new Insets(20));

        setCenter(placeholder);
    }

    private void createStatusBar() {

        statusLabel = new Label("Ready");

        BorderPane.setMargin(statusLabel, new Insets(5));

        setBottom(statusLabel);
    }
    
    private void createNewEvent() {

        EventDialog dialog = new EventDialog();

        Optional<Event> result = dialog.showAndWait();

        result.ifPresent(event -> {

            try {

                int id = eventService.createEvent(event);

                statusLabel.setText(
                        "Event #" + id + " created successfully."
                );

                // Later:
                // refreshCalendar();

            } catch (ValidationException ex) {

                statusLabel.setText(ex.getMessage());

            } catch (Exception ex) {

                ex.printStackTrace();

                statusLabel.setText(
                        "Unable to save event."
                );
            }

        });
    }
}