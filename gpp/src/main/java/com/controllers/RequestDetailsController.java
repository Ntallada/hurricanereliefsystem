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
import java.util.UUID;
import com.model.Gps;
import com.model.UserList;
import com.model.Volunteer;
import javafx.concurrent.Task;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;

public class RequestDetailsController {

    @FXML private Label lbl_status;
    @FXML private Label lbl_aid;
    @FXML private Label lbl_who;
    @FXML private Label lbl_location;
    @FXML private Label lbl_medpets;
    @FXML private Label lbl_urgency;
    @FXML private Button btn_cancel;
    @FXML private VBox box_eta;
    @FXML private StackPane map_box;
    @FXML private Label lbl_eta;

    @FXML
    private void initialize() {
        ReliefRequest r = SelectedRequest.get();
        if (r == null) {
            lbl_status.setText("No request selected");
            btn_cancel.setVisible(false);
            btn_cancel.setManaged(false);
            box_eta.setVisible(false);
            box_eta.setManaged(false);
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
        showEta(r);
    }

        
        private void showEta(ReliefRequest r) {
            UUID volunteerId = r.getVolunteerId();
            if (r.isEmsCalled() || volunteerId == null) {
                lbl_eta.setText(r.viewETA());
                map_box.setVisible(false);
                map_box.setManaged(false);
                return;
            }
    
            User found = UserList.getInstance().getUserById(volunteerId);
            if (!(found instanceof Volunteer)) {
                lbl_eta.setText(r.viewETA());
                map_box.setVisible(false);
                map_box.setManaged(false);
                return;
            }
    
            String name = found.getFirstName();
            String from = found.getCurrentLocation();
            String to = r.getLocation();
    
            drawMap(name);
            lbl_eta.setText("Checking how far " + name + " is...");
    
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
                    lbl_eta.setText(name + " is on the way to " + to + ". Distance is unavailable right now.");
                } else {
                    int minutes = (int) Math.max(1, Math.round(miles / 35.0 * 60.0));
                    lbl_eta.setText(String.format("%s is %.1f miles away, about %d min (estimate).", name, miles, minutes));
                }
            });
            task.setOnFailed(e -> lbl_eta.setText(r.viewETA()));
    
            Thread worker = new Thread(task);
            worker.setDaemon(true);
            worker.start();
        }
    
        // illustrative map: a dotted route between the volunteer and you
        private void drawMap(String volunteerName) {
            Pane canvas = new Pane();
            Line route = new Line();
            route.setStroke(Color.web("#0B5ED7"));
            route.setStrokeWidth(2);
            route.getStrokeDashArray().addAll(8.0, 6.0);
    
            Circle volunteerPin = new Circle(9, Color.web("#0B5ED7"));
            Circle victimPin = new Circle(9, Color.web("#B0373B"));
    
            Label volunteerLabel = new Label(volunteerName);
            Label victimLabel = new Label("You");
            volunteerLabel.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #0B1F44;");
            victimLabel.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #0B1F44;");
    
            canvas.getChildren().addAll(route, volunteerPin, victimPin, volunteerLabel, victimLabel);
    
            Runnable layout = () -> {
                double w = canvas.getWidth();
                double h = canvas.getHeight();
                double vx = w * 0.18, vy = h * 0.68;
                double yx = w * 0.82, yy = h * 0.32;
                volunteerPin.setCenterX(vx);
                volunteerPin.setCenterY(vy);
                victimPin.setCenterX(yx);
                victimPin.setCenterY(yy);
                route.setStartX(vx);
                route.setStartY(vy);
                route.setEndX(yx);
                route.setEndY(yy);
                volunteerLabel.setLayoutX(vx - 20);
                volunteerLabel.setLayoutY(vy + 12);
                victimLabel.setLayoutX(yx - 10);
                victimLabel.setLayoutY(yy + 12);
            };
            canvas.widthProperty().addListener((o, a, b) -> layout.run());
            canvas.heightProperty().addListener((o, a, b) -> layout.run());
    
            map_box.getChildren().setAll(canvas);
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