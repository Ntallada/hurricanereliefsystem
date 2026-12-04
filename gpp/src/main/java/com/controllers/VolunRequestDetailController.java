package com.controllers;

import java.io.IOException;
import javafx.fxml.FXML;
import com.gpprelief.App;

public class VolunRequestDetailController {

    @FXML
    public void acceptRequest() throws IOException {
        App.setRoot("VolunOnTheWay/OnTheWay");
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
