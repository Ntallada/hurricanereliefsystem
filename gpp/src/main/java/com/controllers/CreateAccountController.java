package com.controllers;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import com.gpprelief.App;

public class CreateAccountController {

    @FXML private TextField fullNameField, emailField, phoneField, zipField;
    @FXML private PasswordField passwordField, confirmPasswordField;
    @FXML private CheckBox ageCheckBox, termsCheckBox;
    @FXML private Label messageLabel;
    @FXML public void createAccount() throws IOException {

        if (fullNameField.getText().isBlank() ||
            emailField.getText().isBlank() ||
            phoneField.getText().isBlank() ||
            zipField.getText().isBlank() ||
            passwordField.getText().isBlank()) {

            messageLabel.setText("Please fill in all fields.");

        } else if (!passwordField.getText().equals(
                confirmPasswordField.getText())) {

            messageLabel.setText("Passwords do not match.");

        } else if (passwordField.getText().length() < 8) {

            messageLabel.setText("Password must have at least 8 characters.");

        } else if (!ageCheckBox.isSelected() ||
                !termsCheckBox.isSelected()) {

            messageLabel.setText("Please accept both requirements.");

        } else {

            App.setRoot("VolunPhotoVerification/PhotoVerification");
        }
    }

    @FXML
    public void goToLogin() throws IOException {
        App.setRoot("login");
    }
}