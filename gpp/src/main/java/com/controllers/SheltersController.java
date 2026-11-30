package com.controllers;

import com.gpprelief.App;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

public class SheltersController {

    @FXML private Pane mapContainer;
    @FXML private Pane mapCanvas;
    @FXML private StackPane pin1;
    @FXML private StackPane pin2;
    @FXML private Label selectedMapPinLabel;
    @FXML private Label resultsCountLabel;
    @FXML private TextField searchField;
    @FXML private VBox shelterListContainer;
    @FXML private VBox shelterCard1;
    @FXML private VBox shelterCard2;

    private double zoomLevel = 1.0;
    private double dragStartX;
    private double dragStartY;
    private boolean filterActive = false;

    @FXML
    public void initialize() {
        clipMapToContainer();
        enableMapPanning();

        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        }
    }

    private void clipMapToContainer() {
        if (mapContainer == null || mapCanvas == null) return;

        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(mapContainer.widthProperty());
        clip.heightProperty().bind(mapContainer.heightProperty());
        clip.setArcWidth(32);
        clip.setArcHeight(32);
        mapContainer.setClip(clip);

        mapCanvas.prefWidthProperty().bind(mapContainer.widthProperty());
        mapCanvas.prefHeightProperty().bind(mapContainer.heightProperty());
    }

    private void enableMapPanning() {
        if (mapCanvas == null) return;

        mapCanvas.setOnMousePressed((MouseEvent e) -> {
            dragStartX = e.getSceneX() - mapCanvas.getTranslateX();
            dragStartY = e.getSceneY() - mapCanvas.getTranslateY();
        });

        mapCanvas.setOnMouseDragged((MouseEvent e) -> {
            double nextX = e.getSceneX() - dragStartX;
            double nextY = e.getSceneY() - dragStartY;

            double maxOffsetX = Math.max(60.0, (mapCanvas.getWidth() * (zoomLevel - 1.0)) / 2.0 + 40.0);
            double maxOffsetY = Math.max(45.0, (mapCanvas.getHeight() * (zoomLevel - 1.0)) / 2.0 + 30.0);

            mapCanvas.setTranslateX(Math.max(-maxOffsetX, Math.min(maxOffsetX, nextX)));
            mapCanvas.setTranslateY(Math.max(-maxOffsetY, Math.min(maxOffsetY, nextY)));
        });
    }

    @FXML
    private void handleZoomIn() {
        zoomLevel = Math.min(1.75, Math.round((zoomLevel + 0.15) * 100.0) / 100.0);
        applyZoom();
    }

    @FXML
    private void handleZoomOut() {
        zoomLevel = Math.max(0.85, Math.round((zoomLevel - 0.15) * 100.0) / 100.0);
        applyZoom();
        if (zoomLevel <= 1.0) {
            mapCanvas.setTranslateX(0);
            mapCanvas.setTranslateY(0);
        }
    }

    private void applyZoom() {
        if (mapCanvas == null) return;
        mapCanvas.setScaleX(zoomLevel);
        mapCanvas.setScaleY(zoomLevel);
    }

    @FXML
    private void handlePin1Click() {
        selectShelter(1, "Community Center", pin1, pin2);
    }

    @FXML
    private void handlePin2Click() {
        selectShelter(2, "Northside High School", pin2, pin1);
    }

    private void selectShelter(int number, String name, StackPane activePin, StackPane inactivePin) {
        if (selectedMapPinLabel != null) {
            selectedMapPinLabel.setText(number + " " + name);
        }
        if (activePin != null) {
            activePin.setScaleX(1.25);
            activePin.setScaleY(1.25);
        }
        if (inactivePin != null) {
            inactivePin.setScaleX(1.0);
            inactivePin.setScaleY(1.0);
        }
    }

    @FXML
    private void handleFilterClick() {
        filterActive = !filterActive;
        applyFilters();
    }

    private void applyFilters() {
        String q = (searchField == null || searchField.getText() == null)
                ? ""
                : searchField.getText().trim().toLowerCase();

        boolean match1 = q.isEmpty()
                || "community center".contains(q)
                || "oak park".contains(q)
                || "meals".contains(q)
                || "accessible".contains(q);

        boolean match2 = q.isEmpty()
                || "northside high school".contains(q)
                || "family area".contains(q)
                || "pet-friendly".contains(q);

        // Example toggle filter: when active, keep only pet-friendly / family shelters or reset
        if (filterActive && q.isEmpty()) {
            match1 = false;
            match2 = true;
        }

        setNodeVisible(pin1, match1);
        setNodeVisible(shelterCard1, match1);

        setNodeVisible(pin2, match2);
        setNodeVisible(shelterCard2, match2);

        int count = (match1 ? 1 : 0) + (match2 ? 1 : 0);
        if (resultsCountLabel != null) {
            resultsCountLabel.setText(count + (count == 1 ? " result" : " results"));
        }
    }

    private void setNodeVisible(javafx.scene.Node node, boolean visible) {
        if (node != null) {
            node.setVisible(visible);
            node.setManaged(visible);
        }
    }

    @FXML
    private void handleViewShelter1() {
        handlePin1Click();
        // TODO: Navigate to Shelter 1 details view using App.setRoot(...)
    }

    @FXML
    private void handleViewShelter2() {
        handlePin2Click();
        // TODO: Navigate to Shelter 2 details view using App.setRoot(...)
    }

    @FXML
    private void handleMenuClick() {
        // TODO: Open navigation drawer / menu
    }

    @FXML
    private void handleNotificationsClick() {
        // TODO: Open hurricane/shelter alerts dialog
    }

    @FXML
    private void goToHome() {
        try {
            App.setRoot("home");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void goToRequests() {
        try {
            App.setRoot("requests");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void goToAccount() {
        try {
            App.setRoot("account");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}