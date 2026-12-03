package com.controllers;

import java.io.IOException;

import com.gpprelief.App;

import javafx.fxml.FXML;

public class AccountOverviewController {

    @FXML
    private void goPersonalDetails() throws IOException {
        App.setRoot("personaldetails");
    }

    @FXML
    private void goFamilyMembers() throws IOException {
        App.setRoot("familymembers");
    }

    @FXML
    private void goChangePassword() throws IOException {
        App.setRoot("changepassword");
    }

    @FXML
    private void goRegisterFamilyMember() throws IOException {
        App.setRoot("registerfamilymember");
    }

    @FXML
    private void goHome() throws IOException {
        App.setRoot("home");
    }

    @FXML
    private void goRequests() throws IOException {
        App.setRoot("requests");
    }

    @FXML
    private void goShelters() throws IOException {
        App.setRoot("shelters");
    }
}
