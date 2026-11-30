package com.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import java.io.File;

public class PhotoVerificationController {
    
    @FXML 
    private ComboBox<String> idType;
    @FXML
    private Label frontStatus, backStatus, selfieStatus, messageLabel;
    @FXML
    private CheckBox consentCheckBox;

    private File frontPhoto;
    private File backPhoto;
    private File selfiePhoto;

    @FXML
    public void initialize() {
        idType.getItems().addAll(
            "Driver's license",
            "State ID",
            "Passport"
        );

        idType.setValue("Driver's license");
    }

    @FXML
    public void uploadFront() {
        File file = selectPhoto();

        if (file != null) {
            frontPhoto = file;
            frontStatus.setText("Selected: " + file.getName());
        }
    }

    @FXML
    public void uploadBack() {
        File file = selectPhoto();

        if (file != null) {
            backPhoto = file;
            backStatus.setText("Selected: " + file.getName());
        }
    }

    @FXML
    public void uploadSelfie() {
        File file = selectPhoto();

        if (file != null) {
            selfiePhoto = file;
            selfieStatus.setText("Selected: " + file.getName());
        }
    }

    private File selectPhoto() {
        FileChooser chooser = new FileChooser();

        chooser.setTitle("Select Photo");

        chooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter(
                "Images", "*.jpg", "*.jpeg", "*.png"
            )
        );

        return chooser.showOpenDialog(
            idType.getScene().getWindow()
        );
    }

    @FXML
    public void submitID() {

        if (frontPhoto == null ||
            backPhoto == null ||
            selfiePhoto == null) {

            messageLabel.setText("Please select all required photos.");

        } else if (!consentCheckBox.isSelected()) {
            messageLabel.setText("Please consent to the identity check.");

        } else {
            messageLabel.setText("Form completed successfully!");
        }
    }
}
