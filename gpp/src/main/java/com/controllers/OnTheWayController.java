package com.controllers;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import com.gpprelief.App;
import com.model.Gps;
import com.model.HurricaneReliefFacade;
import com.model.ReliefRequest;
import com.model.User;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class OnTheWayController {

    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("h:mm a");

    @FXML private Label messageLabel;
    @FXML private Label stepLabel;
    @FXML private Label subtitleLabel;
    @FXML private Label minutesLabel;
    @FXML private Label etaLabel;
    @FXML private Label remainingLabel;
    @FXML private Label updatedLabel;
    @FXML private Label turnLabel;
    @FXML private Label turnDetailLabel;
    @FXML private Label dropoffLabel;
    @FXML private Label addressLabel;
    @FXML private Label noteLabel;
    @FXML private Button callButton;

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

        stepLabel.setText("ACTIVE REQUEST · #" + RequestInfo.shortId(r));
        subtitleLabel.setText(aid + " for " + first + " · On the way, step 2 of 3");
        dropoffLabel.setText("Drop-off · " + RequestInfo.orBlank(r.getVictimName()));
        addressLabel.setText(RequestInfo.orBlank(r.getLocation()));
        noteLabel.setText(aid + " · " + people + (people == 1 ? " person" : " people"));
        callButton.setText("Call " + first);

        minutesLabel.setText("—");
        etaLabel.setText("ETA —");
        remainingLabel.setText("Checking the distance...");
        updatedLabel.setText("");
        turnLabel.setText("Head to " + RequestInfo.orBlank(r.getLocation()));
        turnDetailLabel.setText("");

        User current = HurricaneReliefFacade.getInstance().getCurrentUser();
        if (current == null) {
            remainingLabel.setText("Distance unavailable right now");
            return;
        }

        String from = current.getCurrentLocation();
        String to = r.getLocation();

        // the map service is a web call, so run it off the main thread
        Task<Double> task = new Task<>() {
            @Override
            protected Double call() {
                return Gps.getDrivingDistance(from, to);
            }
        };
        task.setOnSucceeded(e -> {
            double miles = task.getValue();
            if (miles < 0) {
                remainingLabel.setText("Distance unavailable right now");
                return;
            }
            int minutes = (int) Math.max(1, Math.round(miles / 35.0 * 60.0));
            minutesLabel.setText(minutes + " min");
            etaLabel.setText("ETA " + LocalTime.now().plusMinutes(minutes).format(CLOCK));
            remainingLabel.setText(String.format("%.1f mi remaining", miles));
            updatedLabel.setText("Estimate updated " + LocalTime.now().format(CLOCK));
            turnDetailLabel.setText(String.format("Continue for %.1f mi to your destination.", miles));
        });
        task.setOnFailed(e -> remainingLabel.setText("Distance unavailable right now"));

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    @FXML
    public void openNavigation() {
        showMessage("Navigation is not available yet.");
    }

    // shows the victim's saved phone number; there is no calling feature
    @FXML
    public void callMaya() {
        ReliefRequest r = SelectedRequest.get();
        String phone = r == null ? null : RequestInfo.victimPhone(r.getVictimName());
        showMessage(phone == null ? "No phone number on file." : "Call " + r.getVictimName() + " at " + phone);
    }

    @FXML
    public void messageMaya() {
        ReliefRequest r = SelectedRequest.get();
        String phone = r == null ? null : RequestInfo.victimPhone(r.getVictimName());
        showMessage(phone == null ? "No phone number on file." : "Message " + r.getVictimName() + " at " + phone);
    }

    @FXML
    public void contactSupport() {
        showMessage("Contact volunteer support.");
    }

    private void showMessage(String message) {
        messageLabel.setText(message);
        messageLabel.setVisible(true);
        messageLabel.setManaged(true);
    }

    @FXML
    public void arrived() throws IOException {
        App.setRoot("VolunOnSite/OnSite");
    }

    @FXML
    public void backToRequests() throws IOException {
        App.setRoot("request");
    }

    @FXML
    public void openProfile() throws IOException {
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
