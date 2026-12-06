package com.controllers;

import java.io.IOException;
import java.util.ArrayList;
import com.gpprelief.App;
import com.model.HurricaneReliefFacade;
import com.model.ReliefRequest;
import com.model.User;
import com.model.Victim;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class RequestsController {

    @FXML private VBox box_empty;
    @FXML private ScrollPane scroll_requests;
    @FXML private VBox list_requests;
    @FXML private VBox box_new;
    @FXML private Button btn_request;

    @FXML
    private void initialize() {
        HurricaneReliefFacade facade = HurricaneReliefFacade.getInstance();
        User current = facade.getCurrentUser();

        ArrayList<ReliefRequest> shown = new ArrayList<>();
        for (ReliefRequest r : facade.getAllRequests()) {
            String status = r.getStatus();
            boolean active = !"COMPLETED".equalsIgnoreCase(status) && !"CANCELLED".equalsIgnoreCase(status);
            boolean visibleToUser = !(current instanceof Victim) || isMine(r, current);
            if (active && visibleToUser) {
                shown.add(r);
            }
        }

        boolean hasRequests = !shown.isEmpty();
        boolean isVictim = current instanceof Victim;

        box_empty.setVisible(!hasRequests);
        box_empty.setManaged(!hasRequests);
        scroll_requests.setVisible(hasRequests);
        scroll_requests.setManaged(hasRequests);
        btn_request.setVisible(isVictim);
        btn_request.setManaged(isVictim);
        box_new.setVisible(hasRequests && isVictim);
        box_new.setManaged(hasRequests && isVictim);

        for (ReliefRequest r : shown) {
            list_requests.getChildren().add(buildRow(r));
        }
    }

    private boolean isMine(ReliefRequest r, User current) {
        String name = current.getFirstName() + " " + current.getLastName();
        return name.equals(r.getVictimName());
    }

    private HBox buildRow(ReliefRequest r) {
        HBox row = new HBox(8, cell(r.getVictimName()), cell(r.getAidType()), cell(r.getStatus()));
        row.setAlignment(Pos.CENTER);
        row.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-padding: 12;");
        row.setCursor(Cursor.HAND);
        row.setOnMouseClicked(e -> {
            System.out.println("row clicked");
            openDetails(r);
        });
        return row;
    }

    private Label cell(String text) {
        Label label = new Label(text == null ? "" : text);
        label.setStyle("-fx-text-fill: #0B1F44; -fx-font-size: 12px;");
        label.setMaxWidth(Double.MAX_VALUE);
        label.setAlignment(Pos.CENTER);
        HBox.setHgrow(label, Priority.ALWAYS);
        return label;
    }

    private void openDetails(ReliefRequest r) {
        try {
            SelectedRequest.set(r);
            App.setRoot("requestdetails");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void requestRelief() throws IOException {
        App.setRoot("createrequest");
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
        App.setRoot("accountoverview");  
    }
}