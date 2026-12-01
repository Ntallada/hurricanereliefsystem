package com.controllers;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.ComboBox;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Label;
import com.gpprelief.App;

public class VolunteerPreferencesController {

    @FXML private ToggleGroup vehicleGroup;
    @FXML private TextField modelField, colorField, plateField;
    @FXML private TextField zipField, emergencyField;
    @FXML private ComboBox<String> seatsBox, radiusBox;
    @FXML private CheckBox licenseCheckBox, supplyCheckBox, transportCheckBox;
    @FXML private Label messageLabel;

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
    public void finishProfile() throws IOException {

        if (vehicleGroup.getSelectedToggle() == null) {

            messageLabel.setText("Please select a vehicle type.");

        } else if (zipField.getText().isBlank() ||
                emergencyField.getText().isBlank()) {

            messageLabel.setText("Please fill in all required fields.");

        } else if (!supplyCheckBox.isSelected() &&
                !transportCheckBox.isSelected()) {

            messageLabel.setText("Please select a way to help.");

        } else {

            App.setRoot("VolunProfile/VolunteerProfile");
        }
    }

    @FXML
    public void backToPhotoID() throws IOException {
        App.setRoot("VolunPhotoVerification/PhotoVerification");
    }
}