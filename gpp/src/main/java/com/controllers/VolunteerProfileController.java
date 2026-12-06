package com.controllers;

import java.io.IOException;
import java.util.ArrayList;
import com.gpprelief.App;
import com.model.HurricaneReliefFacade;
import com.model.ReliefRequest;
import com.model.Skill;
import com.model.User;
import com.model.Volunteer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.VBox;

public class VolunteerProfileController {

    @FXML private ToggleButton availableToggle;
    @FXML private Label availabilityLabel;
    @FXML private Label greetingLabel;
    @FXML private Label verifiedLabel;
    @FXML private Label idLabel;
    @FXML private Label hoursLabel;
    @FXML private Label completedLabel;
    @FXML private Label contactLabel;
    @FXML private Label vehicleLabel;
    @FXML private Label skillsLabel;
    @FXML private VBox activityCard;

    // fills the screen from the logged-in volunteer
    @FXML
    private void initialize() {
        HurricaneReliefFacade facade = HurricaneReliefFacade.getInstance();
        User current = facade.getCurrentUser();

        hoursLabel.setText("—");
        activityCard.setVisible(false);
        activityCard.setManaged(false);

        if (current == null) {
            return;
        }

        greetingLabel.setText("Hi, " + current.getFirstName());
        contactLabel.setText(current.getFirstName() + " " + current.getLastName() + " · " + current.getEmail());
        String id = current.getId().toString();
        idLabel.setText("ID: " + id.substring(0, 8).toUpperCase());

        int completed = 0;
        for (ReliefRequest request : facade.getAllRequests()) {
            if (request.getVolunteerId() != null && request.getVolunteerId().equals(current.getId())
                    && "COMPLETED".equalsIgnoreCase(request.getStatus())) {
                completed++;
            }
        }
        completedLabel.setText(String.valueOf(completed));

        if (current instanceof Volunteer) {
            Volunteer volunteer = (Volunteer) current;

            verifiedLabel.setText(volunteer.getBackgroundCheck() ? "✓ Verified volunteer" : "Background check pending");

            String vehicle = volunteer.getVehicle();
            vehicleLabel.setText(vehicle == null || vehicle.isBlank() ? "No vehicle on file" : vehicle);

            ArrayList<String> skills = new ArrayList<>();
            for (Skill skill : volunteer.getAssignedSkills()) {
                String name = skill.name().replace('_', ' ').toLowerCase();
                skills.add(Character.toUpperCase(name.charAt(0)) + name.substring(1));
            }
            skillsLabel.setText(skills.isEmpty() ? "No skills on file" : String.join(", ", skills));
        } else {
            verifiedLabel.setVisible(false);
            vehicleLabel.setVisible(false);
            skillsLabel.setVisible(false);
        }
    }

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
        App.setRoot("request");
    }

    @FXML
    public void editProfile() throws IOException {
        App.setRoot("VolunPreferences/VolunteerPreferences");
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
