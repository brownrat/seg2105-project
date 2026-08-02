package com.brownrat.eventplanner.ui;

import com.brownrat.eventplanner.service.EventService;

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.BorderPane;

import java.util.List;
import java.util.Optional;

import com.brownrat.eventplanner.model.Event;
import com.brownrat.eventplanner.service.ValidationException;
import com.brownrat.eventplanner.ui.dialog.EventDialog;
import com.calendarfx.model.Calendar;
import com.calendarfx.model.CalendarSource;
import com.calendarfx.model.Entry;
import com.calendarfx.view.CalendarView;

import javafx.scene.layout.VBox;

public class MainWindow extends BorderPane {

    private final EventService eventService;

    private Button newButton;
    private Button editButton;
    private Button deleteButton;

    private Label statusLabel;
    private final Calendar calendar = new Calendar("Events");
    private CalendarView calendarView;
    
    private Event selectedEvent;
    
    private TextField searchField;
    private Button clearSearchButton;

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

        searchField = new TextField();
        searchField.setPromptText("Search events...");

        clearSearchButton = new Button("Clear");

        editButton.setDisable(true);
        deleteButton.setDisable(true);

        ToolBar toolBar = new ToolBar(
                newButton,
                editButton,
                deleteButton,
                new Separator(),
                new Label("Search:"),
                searchField,
                clearSearchButton
        );
        
        // button functions
        newButton.setOnAction(e -> createNewEvent());
        editButton.setOnAction(e -> editSelectedEvent());
        deleteButton.setOnAction(e -> deleteSelectedEvent());
        
        // search functions
        searchField.setOnAction(e ->
        refreshCalendar(searchField.getText())
        		);
        
        clearSearchButton.setOnAction(e -> {

            searchField.clear();

            refreshCalendar();
        });
        
        searchField.textProperty().addListener((obs, oldValue, newValue) ->
        refreshCalendar(newValue)
        		);

        VBox top = new VBox(getTop(), toolBar);

        setTop(top);
    }

    private void createCenter() {
        
        calendarView = new CalendarView();
        
        calendarView.setEntryDetailsCallback(parameter -> {

            Entry<?> entry = parameter.getEntry();

            int id = Integer.parseInt(entry.getId());

            Event event = eventService.getEvent(id);
            
            selectedEvent = event;

            editButton.setDisable(false);
            deleteButton.setDisable(false);

            EventDialog dialog = new EventDialog(event);

            dialog.showAndWait().ifPresent(updatedEvent -> {

                try {

                    eventService.updateEvent(updatedEvent);

                    refreshCalendar();

                    statusLabel.setText("Event updated.");

                } catch (ValidationException ex) {

                    statusLabel.setText(ex.getMessage());
                }

            });

            // Tell CalendarFX we've handled it ourselves.
            return true;
        });

        calendar.setStyle(Calendar.Style.STYLE1);
        
        CalendarSource source = new CalendarSource("Event Planner");
        source.getCalendars().add(calendar);

        calendarView.getCalendarSources().add(source);

        setCenter(calendarView);
    }

    private void createStatusBar() {

        statusLabel = new Label("Ready");

        BorderPane.setMargin(statusLabel, new Insets(5));

        setBottom(statusLabel);
    }
    
    private void refreshCalendar() {
        refreshCalendar(null);
    }
    
    private void refreshCalendar(String searchText) {

        // Remove the existing entries
        calendar.clear();

        // Load all events from the database
        List<Event> events;

        if (searchText == null || searchText.isBlank()) {
            events = eventService.getAllEvents();
        } else {
            events = eventService.searchEvents(searchText);
        }

        for (Event event : events) {

            Entry<Event> entry = new Entry<>(event.getName());

            entry.changeStartDate(event.getDate());
            entry.changeEndDate(event.getDate());

            entry.changeStartTime(event.getStartTime());
            entry.changeEndTime(event.getEndTime());

            // Store the database ID for later editing/deleting
            entry.setId(String.valueOf(event.getId()));

            // Optional: store the whole Event object instead
            // entry.setUserObject(event);

            calendar.addEntry(entry);
        }

        statusLabel.setText(events.size() + " event(s) loaded.");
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

                refreshCalendar();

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
    
    // edit an existing event
    private void editSelectedEvent() {

        if (selectedEvent == null)
            return;

        EventDialog dialog = new EventDialog(selectedEvent);

        dialog.showAndWait().ifPresent(event -> {

            try {

                eventService.updateEvent(event);

                refreshCalendar();

                statusLabel.setText("Event updated.");

            } catch (ValidationException ex) {

                statusLabel.setText(ex.getMessage());

            }

        });
    }
    
    // delete an event
    private void deleteSelectedEvent() {

        if (selectedEvent == null)
            return;

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Delete Event");

        alert.setHeaderText("Delete \"" +
                selectedEvent.getName() + "\"?");

        alert.setContentText(
                "This action cannot be undone.");

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            eventService.deleteEvent(selectedEvent.getId());

            refreshCalendar();

            selectedEvent = null;

            editButton.setDisable(true);
            deleteButton.setDisable(true);

            statusLabel.setText("Event deleted.");
        }
    }
}