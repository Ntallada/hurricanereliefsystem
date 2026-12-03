package com.controllers;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import com.gpprelief.App;

public class VolunteerProfileController {

    @FXML private ToggleButton availableToggle;
    @FXML private Label availabilityLabel;

    @FXML
    public void changeAvailability() {

        if (availableToggle.isSelected()) {
            availableToggle.setText("ON");
            availabilityLabel.setText("Receive nearby requests that match your skills.");
        } else {
            availableToggle.setText("OFF");
            availabilityLabel.setText("You are currently unavailable.");
        }
    }

    @FXML
    public void findRequest() throws IOException {
        App.setRoot("VolunAvailableRequests/AvailableRequests");
    }

    @FXML
    public void editProfile() throws IOException {
        App.setRoot("VolunPreferences/VolunteerPreferences");
    }
}
