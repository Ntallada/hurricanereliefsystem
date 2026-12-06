package com.controllers;

import java.io.IOException;
import com.gpprelief.App;
import com.model.HurricaneReliefFacade;
import com.model.ReliefRequest;
import com.model.Volunteer;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class WelcomeController {

    @FXML private Label lbl_welcome, roleLabel, summaryTitle, summaryText;
    @FXML private Button primaryButton;

    private String primaryTarget = "request";

    @FXML
    private void initialize() {
        var facade = HurricaneReliefFacade.getInstance();
        var user = facade.getCurrentUser();

        lbl_welcome.setText("Welcome, " + user.getFirstName() + "!");

        String fullName = user.getFirstName() + " " + user.getLastName();
        boolean isVolunteer = user instanceof Volunteer;
        boolean isManager = user.getClass().getSimpleName().equals("ShelterManager");

        int active = 0;     // active requests this person can see
        int open = 0;       // active and nobody has accepted yet
        int mine = 0;       // victim: own active requests / volunteer: ones they accepted
        int accepted = 0;   // victim: own requests a volunteer has accepted

        for (ReliefRequest r : facade.getAllRequests()) {
            String status = r.getStatus();
            if ("COMPLETED".equalsIgnoreCase(status) || "CANCELLED".equalsIgnoreCase(status)) {
                continue;
            }
            active++;
            if (r.getVolunteerId() == null) {
                open++;
            }
            if (isVolunteer) {
                if (r.getVolunteerId() != null && r.getVolunteerId().equals(user.getId())) {
                    mine++;
                }
            } else if (!isManager && fullName.equals(r.getVictimName())) {
                mine++;
                if (r.getVolunteerId() != null) {
                    accepted++;
                }
            }
        }

        if (isVolunteer) {
            roleLabel.setText("Volunteer");
            summaryTitle.setText(open + (open == 1 ? " request needs" : " requests need") + " help");
            summaryText.setText(mine > 0
                ? "You are helping with " + mine + " right now."
                : "Pick one to accept and head out.");
            primaryButton.setText("Find a request");
            primaryTarget = "request";
        } else if (isManager) {
            roleLabel.setText("Shelter manager");
            summaryTitle.setText(active + (active == 1 ? " active request" : " active requests"));
            summaryText.setText("Review requests and keep your shelters up to date.");
            primaryButton.setText("View requests");
            primaryTarget = "request";
        } else {
            roleLabel.setText("Victim account");
            if (mine == 0) {
                summaryTitle.setText("No active requests");
                summaryText.setText("If you need help, send a request and volunteers nearby will see it.");
                primaryButton.setText("Request help");
                primaryTarget = "createrequest";
            } else {
                summaryTitle.setText("You have " + mine + (mine == 1 ? " active request" : " active requests"));
                summaryText.setText(accepted > 0
                    ? "A volunteer has accepted " + accepted + " of them."
                    : "Waiting for a volunteer to accept.");
                primaryButton.setText("View my requests");
                primaryTarget = "request";
            }
        }
    }

    @FXML private void primaryAction() throws IOException { App.setRoot(primaryTarget); }
    @FXML private void goRequests() throws IOException { App.setRoot("request"); }
    @FXML private void goShelters() throws IOException { App.setRoot("shelters"); }
    @FXML private void goAccount() throws IOException { App.setRoot("accountoverview"); }

    @FXML
    private void logout() throws IOException {
        HurricaneReliefFacade.getInstance().logout();
        App.setRoot("login");
    }
}
