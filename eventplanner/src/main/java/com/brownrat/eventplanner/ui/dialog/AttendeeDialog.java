package com.brownrat.eventplanner.ui.dialog;

import com.brownrat.eventplanner.model.Attendee;

import javafx.geometry.Insets;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

public class AttendeeDialog extends Dialog<Attendee> {

    private final TextField nameField = new TextField();
    private final TextField emailField = new TextField();

    public AttendeeDialog() {

        setTitle("Add Attendee");
        setHeaderText("Enter attendee information");

        getDialogPane().getButtonTypes().addAll(
                ButtonType.OK,
                ButtonType.CANCEL);

        GridPane grid = new GridPane();

        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);

        grid.add(new Label("Email:"), 0, 1);
        grid.add(emailField, 1, 1);

        getDialogPane().setContent(grid);

        setResultConverter(button -> {

            if (button != ButtonType.OK) {
                return null;
            }

            String email = emailField.getText();

            if (email != null && email.isBlank()) {
                email = null;
            }

            return new Attendee(
                    nameField.getText(),
                    email);
        });
    }
    
    public AttendeeDialog(Attendee attendee) {

        this();

        if (attendee != null) {
            nameField.setText(attendee.getName());
            emailField.setText(attendee.getEmail());
        }
    }
}