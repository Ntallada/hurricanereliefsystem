package com.controllers;

import java.io.IOException;

import com.gpprelief.App;
import com.model.HurricaneReliefFacade;
import com.model.ShelterManager;
import com.model.User;
import com.model.Victim;
import com.model.Volunteer;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class AccountOverviewController {

    @FXML private Label greetingLabel;
    @FXML private Label nameLabel;
    @FXML private Label emailLabel;
    @FXML private Label householdLabel;
    @FXML private Button volunteerProfileButton;

    @FXML
    private void initialize() {
        User current = HurricaneReliefFacade.getInstance().getCurrentUser();

        boolean isVolunteer = current instanceof Volunteer;
        volunteerProfileButton.setVisible(isVolunteer);
        volunteerProfileButton.setManaged(isVolunteer);

        if (current == null) {
            greetingLabel.setText("Hi!");
            nameLabel.setText("Not logged in");
            emailLabel.setText("");
            householdLabel.setText("");
            return;
        }

        greetingLabel.setText("Hi, " + current.getFirstName() + "!");
        nameLabel.setText(current.getFirstName() + " " + current.getLastName());
        emailLabel.setText(current.getEmail());

        if (current instanceof Victim) {
            householdLabel.setText("Victim account");
        } else if (current instanceof Volunteer) {
            householdLabel.setText("Volunteer account");
        } else if (current instanceof ShelterManager) {
            householdLabel.setText("Shelter manager account");
        } else {
            householdLabel.setText("Account");
        }
    }

    @FXML
    private void goVolunteerProfile() throws IOException {
        App.setRoot("VolunProfile/VolunteerProfile");
    }

    @FXML
    private void goPersonalDetails() throws IOException {
        App.setRoot("peronsaldetails");
    }

    @FXML
    private void goFamilyMembers() throws IOException {
        App.setRoot("familymembers");
    }

    @FXML
    private void goChangePassword() throws IOException {
        App.setRoot("changepassword");
    }

    @FXML
    private void goRegisterFamilyMember() throws IOException {
        App.setRoot("registerfamilymember");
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
