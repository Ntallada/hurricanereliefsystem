package com.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;

public class VolunteerPreferences {
    
    @FXML
    private ToggleGroup vehicleGroup;
    @FXML
    private TextField modelField, colorField, plateField;
    @FXML
    private TextField zipField, emergencyField;
    @FXML
    private ComboBox<String> seatsBox, radiusBox;
    @FXML
    private CheckBox licenseCheckBox;
    @FXML
    private CheckBox supplyCheckBox, transportCheckBox;
    @FXML
    private Label messageLabel;

    @FXML
    public void initialize() {

        seatsBox.getItems().addAll(
            "0 available",
            "1 available",
            "2 available",
            "3 available",
            "4 available",
            "5 available"
        );

        radiusBox.getItems().addAll(
            "5 miles",
            "10 miles",
            "15 miles",
            "20 miles",
            "25 miles"
        );

        seatsBox.setValue("3 available");
        radiusBox.setValue("10 miles");
    }

    @FXML
    public void finishProfile() {

        if (vehicleGroup.getSelectedToggle() == null) {
            messageLabel.setText("Please select a vehicle type.");

        } else if (zipField.getText().isEmpty() ||
                emergencyField.getText().isEmpty()) {

            messageLabel.setText("Please fill in all required fields.");

        } else if (!supplyCheckBox.isSelected() &&
                !transportCheckBox.isSelected()) {

            messageLabel.setText("Please select a way to help.");

        } else {
            messageLabel.setText("Volunteer profile completed!");
        }
    }
}
