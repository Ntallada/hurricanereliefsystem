package com.controllers;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import com.gpprelief.App;
import com.model.HurricaneReliefFacade;
import com.model.ReliefRequest;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;

public class OnSiteController {

    @FXML private Label stepLabel;
    @FXML private Label subtitleLabel;
    @FXML private Label noticeLabel;
    @FXML private Label recipientLabel;
    @FXML private Label addressLabel;
    @FXML private Label noteLabel;
    @FXML private Label messageLabel;
    @FXML private Button callButton;
    @FXML private CheckBox collectedCheckBox;
    @FXML private CheckBox arrivedCheckBox;
    @FXML private CheckBox handoffCheckBox;

    // shows the request this volunteer accepted
    @FXML
    private void initialize() {
        ReliefRequest r = SelectedRequest.get();
        if (r == null) {
            subtitleLabel.setText("No request selected");
            return;
        }

        String first = RequestInfo.firstName(r.getVictimName());
        String aid = RequestInfo.orBlank(r.getAidType());
        int people = r.getNumberOfPeople();
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("h:mm a"));

        stepLabel.setText("ACTIVE REQUEST · #" + RequestInfo.shortId(r));
        subtitleLabel.setText(RequestInfo.orBlank(r.getLocation()) + " · Arrived at " + time);
        noticeLabel.setText("Let " + first + " know you're here and confirm the handoff before finishing.");
        recipientLabel.setText(RequestInfo.orBlank(r.getVictimName()) + " · " + aid);
        addressLabel.setText(RequestInfo.orBlank(r.getLocation()));
        noteLabel.setText(aid + " · " + people + (people == 1 ? " person" : " people"));
        callButton.setText("Call " + first);

        collectedCheckBox.setText("Collected everything for this request");
        handoffCheckBox.setText("Handed the aid to the recipient");
    }

    // marks the request completed for good, once all three items are confirmed
    @FXML
    private void completeRequest() throws IOException {
        if (!collectedCheckBox.isSelected() || !arrivedCheckBox.isSelected() || !handoffCheckBox.isSelected()) {
            messageLabel.setText("Please confirm all three items before completing.");
            return;
        }
        ReliefRequest r = SelectedRequest.get();
        if (r != null && HurricaneReliefFacade.getInstance().finishRequest(r)) {
            Alert done = new Alert(Alert.AlertType.INFORMATION,
                "Thank you for helping " + RequestInfo.firstName(r.getVictimName())
                + ". This request is now marked as completed.");
            done.setHeaderText("Request completed");
            done.showAndWait();
            App.setRoot("request");
        } else {
            messageLabel.setText("This request could not be completed.");
        }
    }

    @FXML
    private void callMaya() {
        ReliefRequest r = SelectedRequest.get();
        String phone = r == null ? null : RequestInfo.victimPhone(r.getVictimName());
        messageLabel.setText(phone == null ? "No phone number on file." : "Call " + r.getVictimName() + " at " + phone);
    }

    @FXML
    private void messageMaya() {
        ReliefRequest r = SelectedRequest.get();
        String phone = r == null ? null : RequestInfo.victimPhone(r.getVictimName());
        messageLabel.setText(phone == null ? "No phone number on file." : "Message " + r.getVictimName() + " at " + phone);
    }

    @FXML
    private void reportIssue() {
        messageLabel.setText("Reporting an issue is not available yet.");
    }

    @FXML
    private void backToRequests() throws IOException {
        App.setRoot("request");
    }

    @FXML
    private void openProfile() throws IOException {
        App.setRoot("VolunProfile/VolunteerProfile");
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
