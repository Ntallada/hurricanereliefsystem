package com.controllers;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import com.gpprelief.App;

public class AvailableRequestsController {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> distanceBox, typeBox;
    @FXML private VBox groceryCard, transportCard, shelterCard;
    @FXML private Label requestCount, messageLabel;

    @FXML
    public void initialize() {

        distanceBox.getItems().addAll(
            "Within 3 mi",
            "Within 5 mi",
            "Within 10 mi"
        );

        typeBox.getItems().addAll(
            "All types",
            "Supply delivery",
            "Transport",
            "Shelter support"
        );

        distanceBox.setValue("Within 10 mi");
        typeBox.setValue("All types");

        searchField.textProperty().addListener(
            (obs, oldValue, newValue) -> filterRequests()
        );

        distanceBox.setOnAction(event -> filterRequests());
        typeBox.setOnAction(event -> filterRequests());
    }

    @FXML
    public void filterRequests() {

        String search = searchField.getText().toLowerCase().trim();
        String type = typeBox.getValue();

        boolean grocery =
            ("All types".equals(type) || "Supply delivery".equals(type))
            && "groceries for a neighbor supply delivery community center oak street".contains(search);

        boolean transport =
            ("All types".equals(type) || "Transport".equals(type))
            && "ride to a shelter transport pine street community center".contains(search);

        boolean shelter =
            ("All types".equals(type) || "Shelter support".equals(type))
            && "help sort relief supplies shelter support northside high school".contains(search);

        if ("Within 3 mi".equals(distanceBox.getValue())) {
            transport = false;
            shelter = false;
        }

        groceryCard.setVisible(grocery);
        groceryCard.setManaged(grocery);

        transportCard.setVisible(transport);
        transportCard.setManaged(transport);

        shelterCard.setVisible(shelter);
        shelterCard.setManaged(shelter);

        int count = 0;

        if (grocery) {
            count++;
        }

        if (transport) {
            count++;
        }

        if (shelter) {
            count++;
        }

        requestCount.setText(count + " nearby requests");
    }

    @FXML
    public void viewGrocery() throws IOException {
        App.setRoot("VolunRequestDetails/RequestDetails");
    }

    @FXML
    public void viewTransport() {
        messageLabel.setText("Ride to a shelter selected.");
        messageLabel.setVisible(true);
        messageLabel.setManaged(true);
    }

    @FXML
    public void viewShelter() {
        messageLabel.setText("Shelter support selected.");
        messageLabel.setVisible(true);
        messageLabel.setManaged(true);
    }

    @FXML
    public void openProfile() throws IOException {
        App.setRoot("VolunProfile/VolunteerProfile");
    }

    @FXML
    private void goHome() throws IOException {
        App.setRoot("welcome");
    }

    @FXML
    private void goRequests() throws IOException {
        App.setRoot("request");
    }

    @FXML
    private void goShelters() throws IOException {
        App.setRoot("shelters");
    }
}
