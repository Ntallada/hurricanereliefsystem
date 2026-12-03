package com.controllers;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import com.gpprelief.App;

public class OnTheWayController {

    @FXML private Label messageLabel;

    @FXML
    public void openNavigation() {
        showMessage("Navigation is not available yet.");
    }

    @FXML
    public void callMaya() {
        showMessage("Calling is not available yet.");
    }

    @FXML
    public void messageMaya() {
        showMessage("Messaging is not available yet.");
    }

    @FXML
    public void contactSupport() {
        showMessage("Contact volunteer support.");
    }

    private void showMessage(String message) {
        messageLabel.setText(message);
        messageLabel.setVisible(true);
        messageLabel.setManaged(true);
    }

    @FXML
    public void arrived() throws IOException {
        App.setRoot("VolunOnSite/OnSite");
    }

    @FXML
    public void backToRequests() throws IOException {
        App.setRoot("VolunAvailableRequests/AvailableRequests");
    }

    @FXML
    public void openProfile() throws IOException {
        App.setRoot("VolunProfile/VolunteerProfile");
    }
}