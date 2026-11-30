package com.controllers;

import java.io.File;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;
import com.gpprelief.App;

public class PhotoVerificationController {

    @FXML private ComboBox<String> idType;
    @FXML private Label frontStatus, backStatus, selfieStatus, messageLabel;
    @FXML private CheckBox consentCheckBox;
    private File frontPhoto, backPhoto, selfiePhoto;

    @FXML
    public void initialize() {

        idType.getItems().addAll(
            "Driver's license",
            "State ID",
            "Passport"
        );

        idType.setValue("Driver's license");

        frontStatus.setText("No photo selected");
        backStatus.setText("No photo selected");
        selfieStatus.setText("No selfie selected");
        consentCheckBox.setSelected(false);
    }

    private File selectPhoto() {

        FileChooser chooser = new FileChooser();

        chooser.setTitle("Select Photo");

        chooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter(
                "Images", "*.jpg", "*.jpeg", "*.png"
            )
        );

        return chooser.showOpenDialog(idType.getScene().getWindow());
    }

    @FXML
    public void uploadFront() {

        File file = selectPhoto();

        if (file != null) {
            frontPhoto = file;
            frontStatus.setText(file.getName());
        }
    }

    @FXML
    public void uploadBack() {

        File file = selectPhoto();

        if (file != null) {
            backPhoto = file;
            backStatus.setText(file.getName());
        }
    }

    @FXML
    public void uploadSelfie() {

        File file = selectPhoto();

        if (file != null) {
            selfiePhoto = file;
            selfieStatus.setText(file.getName());
        }
    }

    @FXML
    public void submitID() throws IOException {

        if (frontPhoto == null ||
            backPhoto == null ||
            selfiePhoto == null) {

            messageLabel.setText("Please select all photos.");

        } else if (!consentCheckBox.isSelected()) {

            messageLabel.setText("Please consent to the identity check.");

        } else {

            App.setRoot("VolunPreferences/VolunteerPreferences");
        }
    }

    @FXML
    public void backToAccount() throws IOException {
        App.setRoot("VolunCreateAccount/CreateAccount");
    }
}