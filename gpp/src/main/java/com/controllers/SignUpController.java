package com.controllers;

import java.io.IOException;
import com.gpprelief.App;
import com.model.HurricaneReliefFacade;
import com.model.Languages;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class SignUpController {

    private static final String ON = "-fx-background-color: #0860C7; -fx-text-fill: white; -fx-background-radius: 25; -fx-font-size: 13px; -fx-font-weight: bold;";
    private static final String OFF = "-fx-background-color: #E5ECF6; -fx-text-fill: #29476E; -fx-background-radius: 25; -fx-font-size: 13px;";

    @FXML private Button btn_help;
    @FXML private Button btn_volunteer;
    @FXML private TextField txt_fullname;
    @FXML private TextField txt_email;
    @FXML private TextField txt_phone;
    @FXML private PasswordField txt_password;
    @FXML private CheckBox chk_terms;

    private String type = "VICTIM";

    @FXML
    private void selectHelp() {
        type = "VICTIM";
        btn_help.setStyle(ON);
        btn_volunteer.setStyle(OFF);
    }

    @FXML
    private void selectVolunteer() {
        type = "VOLUNTEER";
        btn_volunteer.setStyle(ON);
        btn_help.setStyle(OFF);
    }

    @FXML
    private void createAccount() throws IOException {
        String fullName = txt_fullname.getText().trim();
        String email = txt_email.getText().trim();
        String phone = txt_phone.getText().trim();
        String password = txt_password.getText();

        if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
            showError("Please fill out every field.");
            return;
        }
        if (!email.contains("@")) {
            showError("Enter a valid email address.");
            return;
        }
        if (password.length() < 8) {
            showError("Password must be at least 8 characters.");
            return;
        }
        if (!chk_terms.isSelected()) {
            showError("You must agree to the Terms & Privacy Policy.");
            return;
        }

        String first = fullName;
        String last = "";
        int space = fullName.indexOf(' ');
        if (space > 0) {
            first = fullName.substring(0, space);
            last = fullName.substring(space + 1).trim();
        }

        HurricaneReliefFacade facade = HurricaneReliefFacade.getInstance();
        boolean ok = facade.signUp(type, first, last, 18, phone, email, password, Languages.ENGLISH, "");
        if (!ok) {
            showError("Could not create the account. That email may already be in use.");
            return;
        }
        if (facade.login(email, password)) {
            App.setRoot("VOLUNTEER".equals(type) ? "VolunPhotoID/PhotoVerify" : "accountoverview");
        } else {
            App.setRoot("login");
        }
    }

    @FXML
    private void goToLogin() throws IOException {
        App.setRoot("login");
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}