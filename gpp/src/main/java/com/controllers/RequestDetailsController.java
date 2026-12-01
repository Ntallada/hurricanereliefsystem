package com.controllers;

import java.io.IOException;
import java.util.Optional;
import com.gpprelief.App;
import com.model.HurricaneReliefFacade;
import com.model.ReliefRequest;
import com.model.User;
import com.model.Victim;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

public class RequestDetailsController {

    @FXML private Label lbl_status;
    @FXML private Label lbl_aid;
    @FXML private Label lbl_who;
    @FXML private Label lbl_location;
    @FXML private Label lbl_medpets;
    @FXML private Label lbl_urgency;
    @FXML private Button btn_cancel;

    @FXML
    private void initialize() {
        ReliefRequest r = SelectedRequest.get();
        if (r == null) {
            lbl_status.setText("No request selected");
            btn_cancel.setVisible(false);
            btn_cancel.setManaged(false);
            return;
        }

        lbl_status.setText(statusText(r.getStatus()));
        lbl_aid.setText(orBlank(r.getAidType()));

        int people = r.getNumberOfPeople();
        lbl_who.setText(orBlank(r.getVictimName()) + " · " + people + (people == 1 ? " person" : " people"));
        lbl_location.setText(orBlank(r.getLocation()));

        String pets = "None";
        if (r.isPetNeeds()) {
            pets = orBlank(r.getPetType()) + " (" + orBlank(r.getPetName()) + ")";
        }
        lbl_medpets.setText("Medical attention: " + (r.isMedicalNeeded() ? "Yes" : "No") + " · Pets: " + pets);
        lbl_urgency.setText("Urgency: " + r.getUrgencyLevel());

        // only the victim who made an open request can cancel it
        User current = HurricaneReliefFacade.getInstance().getCurrentUser();
        boolean canCancel = current instanceof Victim
            && (current.getFirstName() + " " + current.getLastName()).equals(r.getVictimName())
            && !"COMPLETED".equalsIgnoreCase(r.getStatus())
            && !"CANCELLED".equalsIgnoreCase(r.getStatus());
        btn_cancel.setVisible(canCancel);
        btn_cancel.setManaged(canCancel);
    }

    @FXML
    private void cancelRequest() throws IOException {
        ReliefRequest r = SelectedRequest.get();
        if (r == null) {
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Are you sure you want to cancel this request?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        Optional<ButtonType> answer = confirm.showAndWait();
        if (answer.isEmpty() || answer.get() != ButtonType.YES) {
            return;
        }

        if (HurricaneReliefFacade.getInstance().cancelRequest(r)) {
            App.setRoot("request");
        } else {
            Alert error = new Alert(Alert.AlertType.ERROR, "This request could not be cancelled.");
            error.setHeaderText(null);
            error.showAndWait();
        }
    }

    private String statusText(String status) {
        if (status == null || status.isBlank()) {
            return "Submitted · awaiting review";
        }
        String s = status.trim().toUpperCase();
        if (s.equals("PENDING") || s.equals("SUBMITTED") || s.equals("OPEN") || s.equals("NEW")) {
            return "Submitted · awaiting review";
        }
        String pretty = s.replace('_', ' ').toLowerCase();
        return Character.toUpperCase(pretty.charAt(0)) + pretty.substring(1);
    }

    private String orBlank(String text) {
        return text == null ? "" : text;
    }

    @FXML
    private void goBack() throws IOException {
        App.setRoot("request");
    }

    @FXML
    private void goHome() throws IOException {
        App.setRoot("welcome");
    }
    @FXML
    private void goShelters() throws IOException {
        App.setRoot("shelters");
    }

    @FXML
    private void goAccount() throws IOException {
        App.setRoot("welcome");  
    }
}