package com.brownrat.eventplanner.ui.dialog;

import java.time.LocalDate;
import java.time.LocalTime;

import com.brownrat.eventplanner.model.Attendee;
import com.brownrat.eventplanner.model.Event;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

public class EventDialog extends Dialog<Event> {

    private final TextField nameField = new TextField();
    private final DatePicker datePicker = new DatePicker();

    private final Spinner<Integer> startHour =
            new Spinner<>(0, 23, 9);

    private final Spinner<Integer> startMinute =
            new Spinner<>(0, 59, 0);

    private final Spinner<Integer> endHour =
            new Spinner<>(0, 23, 10);

    private final Spinner<Integer> endMinute =
            new Spinner<>(0, 59, 0);

    private final TextField locationField = new TextField();

    private final ListView<Attendee> attendeeList =
            new ListView<>(FXCollections.observableArrayList());
    
    private Event originalEvent;

    // constructor for creating a new event
    public EventDialog() {

        setTitle("New Event");
        setHeaderText("Enter event details");

        getDialogPane().getButtonTypes().addAll(
                ButtonType.OK,
                ButtonType.CANCEL);
        
        // minutes in 5-minute increments
        startMinute.setValueFactory(
        	    new SpinnerValueFactory.IntegerSpinnerValueFactory(
        	            0, 55, 0, 5));

        endMinute.setValueFactory(
        	    new SpinnerValueFactory.IntegerSpinnerValueFactory(
        	            0, 55, 0, 5));
        
        // date defaults to now
        datePicker.setValue(LocalDate.now());

        GridPane grid = new GridPane();

        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));

        int row = 0;

        grid.add(new Label("Name:"), 0, row);
        grid.add(nameField, 1, row++);

        grid.add(new Label("Date:"), 0, row);
        grid.add(datePicker, 1, row++);

        grid.add(new Label("Start time:"), 0, row);

        HBox startBox = new HBox(5,
                startHour,
                new Label(":"),
                startMinute);

        grid.add(startBox, 1, row++);

        grid.add(new Label("End time:"), 0, row);

        HBox endBox = new HBox(5,
                endHour,
                new Label(":"),
                endMinute);

        grid.add(endBox, 1, row++);

        grid.add(new Label("Location:"), 0, row);
        grid.add(locationField, 1, row++);

        attendeeList.setPrefHeight(120);

        Button addAttendeeButton = new Button("Add");
        Button removeAttendeeButton = new Button("Remove");

        removeAttendeeButton.setDisable(true);

        HBox attendeeButtons = new HBox(5,
                addAttendeeButton,
                removeAttendeeButton);

        grid.add(new Label("Attendees:"), 0, row);
        grid.add(attendeeList, 1, row++);
        grid.add(attendeeButtons, 1, row++);

        getDialogPane().setContent(grid);
        
        // add button
        addAttendeeButton.setOnAction(e -> {

            AttendeeDialog dialog = new AttendeeDialog();

            dialog.showAndWait().ifPresent(attendee ->
                    attendeeList.getItems().add(attendee));
        });
        
        // remove button
	    removeAttendeeButton.setOnAction(e -> {
	
	        Attendee selected = attendeeList
	                .getSelectionModel()
	                .getSelectedItem();
	
	        if (selected != null) {
	            attendeeList.getItems().remove(selected);
	        }
	    });

        setResultConverter(button -> {

            if (button != ButtonType.OK) {
                return null;
            }

            Event event = new Event();

            event.setName(nameField.getText());

            LocalDate date = datePicker.getValue();
            event.setDate(date);

            event.setStartTime(
                    LocalTime.of(
                            startHour.getValue(),
                            startMinute.getValue()));

            event.setEndTime(
                    LocalTime.of(
                            endHour.getValue(),
                            endMinute.getValue()));

            event.setLocation(locationField.getText());
            
            event.getAttendees().addAll(attendeeList.getItems());

            return event;
        });
    }
    
    // editing an existing event
    public EventDialog(Event event) {
    	// call default constructor
    	this();
    	
    	// change title
        setTitle("Edit Event");
    	
        // store original event
    	this.originalEvent = event;

        // populate fields with the selected event
    	nameField.setText(event.getName());

    	datePicker.setValue(event.getDate());

    	startHour.getValueFactory().setValue(event.getStartTime().getHour());
    	startMinute.getValueFactory().setValue(event.getStartTime().getMinute());

    	endHour.getValueFactory().setValue(event.getEndTime().getHour());
    	endMinute.getValueFactory().setValue(event.getEndTime().getMinute());

    	locationField.setText(event.getLocation());

    	attendeeList.getItems().addAll(event.getAttendees());

    	// return result
        setResultConverter(button -> {

            if (button != ButtonType.OK) {
                return null;
            }
            
	    	Event result;
	
	    	if (originalEvent == null) {
	    	    result = new Event();
	    	} else {
	    	    result = new Event();
	    	    result.setId(originalEvent.getId());
	    	}

            result.setName(nameField.getText());

            LocalDate date = datePicker.getValue();
            result.setDate(date);

            result.setStartTime(
                    LocalTime.of(
                            startHour.getValue(),
                            startMinute.getValue()));

            result.setEndTime(
                    LocalTime.of(
                            endHour.getValue(),
                            endMinute.getValue()));

            result.setLocation(locationField.getText());
            
            result.getAttendees().addAll(attendeeList.getItems());

            return result;
        });
    }
}