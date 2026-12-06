package com.controllers;

import java.io.IOException;
import com.gpprelief.App;
import com.model.HurricaneReliefFacade;
import com.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class AccountScreenController {

    @FXML private PasswordField currentPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private Label holderNameLabel;

    // each account screen only has some of these fields, so skip the missing ones
    @FXML
    private void initialize() {
        User current = HurricaneReliefFacade.getInstance().getCurrentUser();
        if (current == null) {
            return;
        }
        String fullName = current.getFirstName() + " " + current.getLastName();
        if (fullNameField != null) {
            fullNameField.setText(fullName);
        }
        if (emailField != null) {
            emailField.setText(current.getEmail());
        }
        if (phoneField != null) {
            phoneField.setText(current.getPhoneNumber());
        }
        if (holderNameLabel != null) {
            holderNameLabel.setText(fullName);
        }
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

    @FXML
    private void goAccount() throws IOException {
        App.setRoot("accountoverview");
    }

    @FXML
    private void goFamilyMembers() throws IOException {
        App.setRoot("familymembers");
    }

    @FXML
    private void goRegisterFamilyMember() throws IOException {
        App.setRoot("registerfamilymember");
    }

    // moves on to the confirmation screen; the family member is not stored yet
    @FXML
    private void submitFamilyMember() throws IOException {
        App.setRoot("familymemberadded");
    }

    // returns to the overview; the details are not stored yet
    @FXML
    private void savePersonalDetails() throws IOException {
        App.setRoot("accountoverview");
    }

    // checks the form, then shows the confirmation; the password is not changed yet
    @FXML
    private void updatePassword() throws IOException {
        String current = currentPasswordField.getText();
        String next = newPasswordField.getText();
        String confirm = confirmPasswordField.getText();

        if (current.isEmpty() || next.isEmpty() || confirm.isEmpty()) {
            showError("Please fill out every field.");
            return;
        }
        if (next.length() < 8) {
            showError("New password must be at least 8 characters.");
            return;
        }
        if (!next.equals(confirm)) {
            showError("The new passwords do not match.");
            return;
        }
        App.setRoot("passwordupdated");
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
