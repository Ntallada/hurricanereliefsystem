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
        App.setRoot("VolunAvailableRequests/AvailableRequests");
    }

    @FXML
    public void openProfile() throws IOException {
        App.setRoot("VolunProfile/VolunteerProfile");
    }
}

/* Probably update this soon */