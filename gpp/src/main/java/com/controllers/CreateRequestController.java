package com.controllers;

import java.io.IOException;
import com.gpprelief.App;
import com.model.HurricaneReliefFacade;
import com.model.UrgencyLevel;
import com.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class CreateRequestController {

    @FXML private TextField txt_name;
    @FXML private TextField txt_location;
    @FXML private TextField txt_people;
    @FXML private ComboBox<String> cmb_aid;
    @FXML private ComboBox<String> cmb_medical;
    @FXML private ComboBox<String> cmb_pets;
    @FXML private TextField txt_petname;
    @FXML private ComboBox<String> cmb_pettype;
    @FXML private ComboBox<UrgencyLevel> cmb_urgency;
    @FXML private TextArea txt_notes;

    @FXML
    private void initialize() {
        cmb_aid.getItems().addAll("Food", "Water", "Shelter", "Medical", "Transportation", "Other");
        cmb_medical.getItems().addAll("Yes", "No");
        cmb_pets.getItems().addAll("Yes", "No");
        cmb_pettype.getItems().addAll("Dog", "Cat", "Other");
        cmb_urgency.getItems().addAll(UrgencyLevel.values());

        User current = HurricaneReliefFacade.getInstance().getCurrentUser();
        if (current != null) {
            txt_name.setText(current.getFirstName() + " " + current.getLastName());
        }
        txt_name.setEditable(false);

        setPetFieldsEnabled(false);
        cmb_pets.setOnAction(e -> setPetFieldsEnabled("Yes".equals(cmb_pets.getValue())));
    }

    private void setPetFieldsEnabled(boolean enabled) {
        txt_petname.setDisable(!enabled);
        cmb_pettype.setDisable(!enabled);
    }

    @FXML
    private void submit() throws IOException {
        String location = txt_location.getText().trim();
        String aid = cmb_aid.getValue();
        UrgencyLevel urgency = cmb_urgency.getValue();

        if (location.isEmpty() || aid == null || urgency == null
                || cmb_medical.getValue() == null || cmb_pets.getValue() == null) {
            showError("Please fill out every required field.");
            return;
        }

        int people;
        try {
            people = Integer.parseInt(txt_people.getText().trim());
        } catch (NumberFormatException e) {
            showError("Number of people must be a whole number.");
            return;
        }
        if (people < 1) {
            showError("Number of people must be at least 1.");
            return;
        }

        boolean hasPets = "Yes".equals(cmb_pets.getValue());
        String petName = hasPets ? txt_petname.getText().trim() : "";
        String petType = hasPets ? cmb_pettype.getValue() : "";
        if (hasPets && (petName.isEmpty() || petType == null)) {
            showError("Enter your pet's name and type.");
            return;
        }

        boolean medical = "Yes".equals(cmb_medical.getValue());

        var request = HurricaneReliefFacade.getInstance().submitRequest(
            location, aid, txt_notes.getText().trim(), urgency, people, medical, petName, petType);

        if (request == null) {
            showError("Only victims can submit a relief request.");
            return;
        }
        App.setRoot("request");
    }

    @FXML
    private void discard() throws IOException {
        App.setRoot("request");
    }

    @FXML
    private void goHome() throws IOException {
        App.setRoot("accountoverview");
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
    @FXML
    private void goShelters() throws IOException {
        App.setRoot("shelters");
    }

    @FXML
    private void goAccount() throws IOException {
        App.setRoot("accountoverview");  
    }
}