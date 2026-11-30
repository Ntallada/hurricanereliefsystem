package com.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;

public class CreateAccountController {

    @FXML 
    private TextField fullNameField, emailField, phoneField, zipField;
    @FXML 
    private PasswordField passwordField, confirmPasswordField;
    @FXML 
    private CheckBox ageCheckBox, termsCheckBox;
    @FXML 
    private Label messageLabel;

    @FXML public void createAccount() {

        if (fullNameField.getText().isEmpty() ||
            emailField.getText().isEmpty() ||
            phoneField.getText().isEmpty() ||
            zipField.getText().isEmpty() ||
            passwordField.getText().isEmpty()) {

            messageLabel.setText("Please fill in all fields.");

        } else if (!passwordField.getText().equals(
            confirmPasswordField.getText())) {
            messageLabel.setText("Passwords do not match.");

        } else if (!ageCheckBox.isSelected() ||
            !termsCheckBox.isSelected()) {

            messageLabel.setText("Please accept both requirements.");

        } else {
            messageLabel.setText("Account created successfully!");
        }
    }
}
