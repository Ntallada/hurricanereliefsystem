package com.controllers;

import com.gpprelief.App;
import com.model.HurricaneReliefFacade;
import com.model.Shelter;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.io.Reader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class SheltersController {

    // View Panes
    @FXML private ScrollPane mapOverviewPane;
    @FXML private ScrollPane browseListPane;
    @FXML private ScrollPane searchFiltersPane;
    @FXML private ScrollPane filteredResultsPane;
    @FXML private ScrollPane shelterDetailsPane;

    // Map & Overview Controls
    @FXML private Pane mapContainer;
    @FXML private Pane mapCanvas;
    @FXML private WebView shelterMapWebView;
    @FXML private StackPane pin1;
    @FXML private StackPane pin2;
    @FXML private Label selectedMapPinLabel;
    @FXML private TextField mapSearchField;
    @FXML private Label overviewCountLabel;
    @FXML private VBox overviewShelterList;

    // Browse List Controls
    @FXML private TextField browseSearchField;
    @FXML private Label browseCountLabel;
    @FXML private Label browseSortLabel;
    @FXML private VBox browseShelterList;

    // Search & Filters Controls
    @FXML private TextField filterLocationField;
    @FXML private Button radius5Btn;
    @FXML private Button radius10Btn;
    @FXML private Button radius25Btn;
    @FXML private Button servicePetBtn;
    @FXML private Button serviceFamilyBtn;
    @FXML private Button serviceMealsBtn;
    @FXML private Button serviceAccessBtn;
    @FXML private Button sortDistanceBtn;
    @FXML private Button sortNameBtn;
    @FXML private Button applyFiltersButton;

    // Filtered Results Controls
    @FXML private Label filteredSubtitleLabel;
    @FXML private TextField filteredLocationDisplay;
    @FXML private FlowPane activeFilterChipsPane;
    @FXML private Label filteredCountLabel;
    @FXML private Label filteredSortLabel;
    @FXML private VBox filteredShelterList;

    // Details Controls
    @FXML private Label detailNameLabel;
    @FXML private Label detailCategoryLabel;
    @FXML private Label detailDistanceLabel;
    @FXML private Label detailDescriptionLabel;
    @FXML private Label detailFeature1Label;
    @FXML private Label detailFeature2Label;
    @FXML private Label detailAddressLabel;

    // Map & Filter State
    private double zoomLevel = 1.0;
    private double dragStartX;
    private double dragStartY;
    private WebEngine mapEngine;
    private boolean mapPageLoaded = false;

    private final List<ShelterItem> allShelters = new ArrayList<>();
    private final Set<String> activeServices = new LinkedHashSet<>();
    private int selectedRadiusMiles = 5;
    private String sortBy = "DISTANCE"; // "DISTANCE" or "NAME"
    private String searchQuery = "";
    private ShelterItem selectedShelter;
    private ScrollPane previousPane;

    public static class ShelterItem {
        public final int id;
        public final String name;
        public final String category;
        public final double distanceMiles;
        public final String address;
        public final String phone;
        public final String description;
        public final List<String> features;
        public final double latitude;
        public final double longitude;

        public ShelterItem(int id, String name, String category, double distanceMiles,
                           String address, String phone, String description, List<String> features,
                           double latitude, double longitude) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.distanceMiles = distanceMiles;
            this.address = address;
            this.phone = phone;
            this.description = description;
            this.features = features;
            this.latitude = latitude;
            this.longitude = longitude;
        }
    }

    @FXML
    public void initialize() {
        loadSheltersFromFacade();
        if (!allShelters.isEmpty()) {
            selectedShelter = allShelters.get(0);
            if (selectedMapPinLabel != null) {
                selectedMapPinLabel.setText(selectedShelter.id + "  " + selectedShelter.name);
            }
        }
        previousPane = mapOverviewPane;

        clipMapToContainer();
        enableMapPanning();
        initWebMap();
        wireSearchBars();
        refreshAllViews();
    }

    private void initWebMap() {
        if (shelterMapWebView == null) return;

        if (mapCanvas != null) {
            mapCanvas.setPickOnBounds(false);
            mapCanvas.setMouseTransparent(true);
            mapCanvas.setStyle("-fx-background-color: transparent;");
        }
        shelterMapWebView.setStyle("-fx-background-color: transparent;");

        mapEngine = shelterMapWebView.getEngine();
        URL mapUrl = App.class.getResource("map.html");
        if (mapUrl == null) {
            mapUrl = SheltersController.class.getResource("/com/gpprelief/map.html");
        }

        if (mapUrl != null) {
            mapEngine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
                if (newState == Worker.State.SUCCEEDED) {
                    mapPageLoaded = true;
                    syncMapWithShelters(false);
                }
            });
            mapEngine.load(mapUrl.toExternalForm());
        }
    }

    private String formatAddressString(String fullAddress) {
        if (fullAddress == null || fullAddress.isBlank()) {
            return "1 Vendue Range, Charleston, SC 29401";
        }
        return fullAddress.trim();
    }

    private void syncMapWithShelters(boolean showRouteToSelected) {
        if (!mapPageLoaded || mapEngine == null) return;

        List<ShelterItem> matches = getFilteredShelters();
        StringBuilder jsArray = new StringBuilder("[");
        for (int i = 0; i < matches.size(); i++) {
            ShelterItem item = matches.get(i);
            if (i > 0) jsArray.append(",");
            jsArray.append("{")
                    .append("\"id\":").append(item.id).append(",")
                    .append("\"name\":\"").append(escapeJs(item.name)).append("\",")
                    .append("\"address\":\"").append(escapeJs(formatAddressString(item.address))).append("\",")
                    .append("\"latitude\":").append(item.latitude).append(",")
                    .append("\"longitude\":").append(item.longitude)
                    .append("}");
        }
        jsArray.append("]");

        String script = "if (typeof window.showLocations === 'function') { "
                + "window.showLocations(" + jsArray + "); "
                + "}";

        try {
            mapEngine.executeScript(script);
            if (showRouteToSelected && selectedShelter != null) {
                String routeScript = "if (typeof window.showRoute === 'function') { "
                        + "window.showRoute([[32.7765, -79.9311], ["
                        + selectedShelter.latitude + ", " + selectedShelter.longitude + "]]); "
                        + "}";
                mapEngine.executeScript(routeScript);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String escapeJs(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\").replace("'", "\\'").replace("\"", "\\\"");
    }

    private void loadSheltersFromFacade() {
        allShelters.clear();
        List<JSONObject> rawJsonList = readRawJsonList();
        Map<String, JSONObject> rawJsonByName = new HashMap<>();
        for (JSONObject obj : rawJsonList) {
            String jsonName = getString(obj, "name", "");
            if (!jsonName.isEmpty()) {
                rawJsonByName.put(jsonName.toLowerCase(), obj);
            }
        }

        HurricaneReliefFacade facade = HurricaneReliefFacade.getInstance();
        List<Shelter> facadeShelters = facade.getShelters();

        if (facadeShelters != null && !facadeShelters.isEmpty()) {
            int index = 1;
            for (Shelter s : facadeShelters) {
                if (s == null) continue;

                String rawName = s.getName() != null ? s.getName() : "Unnamed Shelter";
                Shelter matchedShelter = facade.getShelterByName(rawName);
                String name = (matchedShelter != null && matchedShelter.getName() != null)
                        ? matchedShelter.getName()
                        : rawName;

                JSONObject extra = rawJsonByName.get(name.toLowerCase());

                String location = getString(extra, "location", "Address unavailable");
                String status = getString(extra, "status", "OPEN");
                String phone = getString(extra, "phone", "(843) 555-010" + index);
                double distance = getDouble(extra, "distanceMiles", Math.round((1.2 + (index - 1) * 1.2) * 10.0) / 10.0);
                long occupancy = getLong(extra, "occupancy", 0);
                long capacity = getLong(extra, "capacity", 0);
                boolean petFriendly = getBoolean(extra, "petFriendly", false);
                boolean hasMedical = getBoolean(extra, "hasMedicalStaff", false);
                boolean mealsAvailable = getBoolean(extra, "mealsAvailable", "OPEN".equalsIgnoreCase(status));
                boolean accessibleEntrance = getBoolean(extra, "accessibleEntrance", hasMedical);
                boolean isFamilyShelter = name.toLowerCase().contains("family")
                        || (extra != null && extra.get("occupants") instanceof JSONArray occArr && !occArr.isEmpty());

                List<String> features = new ArrayList<>();
                if (petFriendly) features.add("Pet-friendly");
                if (isFamilyShelter) features.add("Family area");
                if (mealsAvailable) features.add("Meals");
                if (accessibleEntrance) features.add("Accessible entrance");
                if (hasMedical) features.add("Medical staff");

                String description = status
                        + " · Occupancy " + occupancy + "/" + capacity
                        + (petFriendly ? " · Pet-friendly" : " · No pets")
                        + (hasMedical ? " · Medical staff on site" : "");

                double lat = getDouble(extra, "latitude", 32.7765 + (index - 1) * 0.015);
                double lng = getDouble(extra, "longitude", -79.9311 - (index - 1) * 0.015);

                allShelters.add(new ShelterItem(
                        index++,
                        name,
                        hasMedical ? "Medical shelter" : "Emergency shelter",
                        distance,
                        location,
                        phone,
                        description,
                        features,
                        lat,
                        lng
                ));
            }
        } else {
            int index = 1;
            for (JSONObject obj : rawJsonList) {
                String name = getString(obj, "name", "Unnamed Shelter");
                String location = getString(obj, "location", "Address unavailable");
                String status = getString(obj, "status", "OPEN");
                String phone = getString(obj, "phone", "(843) 555-010" + index);
                double distance = getDouble(obj, "distanceMiles", Math.round((1.2 + (index - 1) * 1.2) * 10.0) / 10.0);
                long occupancy = getLong(obj, "occupancy", 0);
                long capacity = getLong(obj, "capacity", 0);
                boolean petFriendly = getBoolean(obj, "petFriendly", false);
                boolean hasMedical = getBoolean(obj, "hasMedicalStaff", false);
                boolean mealsAvailable = getBoolean(obj, "mealsAvailable", "OPEN".equalsIgnoreCase(status));
                boolean accessibleEntrance = getBoolean(obj, "accessibleEntrance", hasMedical);
                boolean isFamilyShelter = name.toLowerCase().contains("family")
                        || (obj.get("occupants") instanceof JSONArray arr && !arr.isEmpty());

                List<String> features = new ArrayList<>();
                if (petFriendly) features.add("Pet-friendly");
                if (isFamilyShelter) features.add("Family area");
                if (mealsAvailable) features.add("Meals");
                if (accessibleEntrance) features.add("Accessible entrance");
                if (hasMedical) features.add("Medical staff");

                String description = status
                        + " · Occupancy " + occupancy + "/" + capacity
                        + (petFriendly ? " · Pet-friendly" : " · No pets")
                        + (hasMedical ? " · Medical staff on site" : "");

                double lat = getDouble(obj, "latitude", 32.7765 + (index - 1) * 0.015);
                double lng = getDouble(obj, "longitude", -79.9311 - (index - 1) * 0.015);

                allShelters.add(new ShelterItem(
                        index++,
                        name,
                        hasMedical ? "Medical shelter" : "Emergency shelter",
                        distance,
                        location,
                        phone,
                        description,
                        features,
                        lat,
                        lng
                ));
            }
        }
    }

    private List<JSONObject> readRawJsonList() {
        List<JSONObject> list = new ArrayList<>();
        JSONParser parser = new JSONParser();
        List<Path> paths = List.of(
                Path.of("json/shelters.json"),
                Path.of("gpp/json/shelters.json"),
                Path.of("src/main/resources/json/shelters.json")
        );

        for (Path p : paths) {
            if (Files.exists(p)) {
                try (Reader reader = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
                    Object parsed = parser.parse(reader);
                    if (parsed instanceof JSONArray arr) {
                        for (Object item : arr) {
                            if (item instanceof JSONObject obj) {
                                list.add(obj);
                            }
                        }
                        break;
                    }
                } catch (Exception ignored) {
                    // Fall through to next candidate path
                }
            }
        }
        return list;
    }

    private String getString(JSONObject obj, String key, String fallback) {
        if (obj == null) return fallback;
        Object val = obj.get(key);
        return val != null ? val.toString() : fallback;
    }

    private boolean getBoolean(JSONObject obj, String key, boolean fallback) {
        if (obj == null) return fallback;
        Object val = obj.get(key);
        return val instanceof Boolean b ? b : fallback;
    }

    private double getDouble(JSONObject obj, String key, double fallback) {
        if (obj == null) return fallback;
        Object val = obj.get(key);
        return val instanceof Number n ? n.doubleValue() : fallback;
    }

    private long getLong(JSONObject obj, String key, long fallback) {
        if (obj == null) return fallback;
        Object val = obj.get(key);
        return val instanceof Number n ? n.longValue() : fallback;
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
        if (zoomLevel <= 1.0 && mapCanvas != null) {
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
        if (!allShelters.isEmpty()) {
            selectShelterPin(allShelters.get(0), pin1, pin2);
        }
    }

    @FXML
    private void handlePin2Click() {
        if (allShelters.size() > 1) {
            selectShelterPin(allShelters.get(1), pin2, pin1);
        }
    }

    private void selectShelterPin(ShelterItem item, StackPane activePin, StackPane inactivePin) {
        selectedShelter = item;
        if (selectedMapPinLabel != null) {
            selectedMapPinLabel.setText(item.id + "  " + item.name);
        }
        if (activePin != null) {
            activePin.setScaleX(1.25);
            activePin.setScaleY(1.25);
        }
        if (inactivePin != null) {
            inactivePin.setScaleX(1.0);
            inactivePin.setScaleY(1.0);
        }
        syncMapWithShelters(false);
    }

    private void wireSearchBars() {
        if (mapSearchField != null) {
            mapSearchField.textProperty().addListener((obs, o, n) -> {
                searchQuery = n == null ? "" : n.trim();
                if (browseSearchField != null && !browseSearchField.getText().equals(searchQuery)) {
                    browseSearchField.setText(searchQuery);
                }
                refreshAllViews();
            });
        }
        if (browseSearchField != null) {
            browseSearchField.textProperty().addListener((obs, o, n) -> {
                searchQuery = n == null ? "" : n.trim();
                if (mapSearchField != null && !mapSearchField.getText().equals(searchQuery)) {
                    mapSearchField.setText(searchQuery);
                }
                refreshAllViews();
            });
        }
    }

    private List<ShelterItem> getFilteredShelters() {
        String q = searchQuery.toLowerCase();
        return allShelters.stream()
                .filter(s -> s.distanceMiles <= selectedRadiusMiles)
                .filter(s -> q.isEmpty()
                        || s.name.toLowerCase().contains(q)
                        || s.address.toLowerCase().contains(q)
                        || s.features.stream().anyMatch(f -> f.toLowerCase().contains(q)))
                .filter(s -> activeServices.isEmpty() || s.features.containsAll(activeServices))
                .sorted(sortBy.equals("NAME")
                        ? Comparator.comparing(s -> s.name)
                        : Comparator.comparingDouble(s -> s.distanceMiles))
                .collect(Collectors.toList());
    }

    private void refreshAllViews() {
        List<ShelterItem> matches = getFilteredShelters();

        boolean match1 = matches.stream().anyMatch(s -> s.id == 1);
        boolean match2 = matches.stream().anyMatch(s -> s.id == 2);
        setNodeVisible(pin1, match1);
        setNodeVisible(pin2, match2);

        if (overviewCountLabel != null) {
            overviewCountLabel.setText(matches.size() + (matches.size() == 1 ? " result" : " results") + " · availability is not live");
        }
        if (browseCountLabel != null) {
            browseCountLabel.setText(matches.size() + " nearby " + (matches.size() == 1 ? "shelter" : "shelters"));
        }
        String sortLabelText = sortBy.equals("NAME") ? "A–Z" : "Nearest first";
        if (browseSortLabel != null) browseSortLabel.setText(sortLabelText);
        if (filteredSortLabel != null) filteredSortLabel.setText(sortLabelText);

        if (applyFiltersButton != null) {
            applyFiltersButton.setText("Show " + matches.size() + (matches.size() == 1 ? " shelter →" : " shelters →"));
        }
        if (filteredSubtitleLabel != null) {
            filteredSubtitleLabel.setText(matches.size() + (matches.size() == 1 ? " match" : " matches") + " within " + selectedRadiusMiles + " miles");
        }
        if (filteredCountLabel != null) {
            filteredCountLabel.setText(matches.size() + (matches.size() == 1 ? " shelter found" : " shelters found"));
        }

        populateCardContainer(overviewShelterList, matches, true, false);
        populateCardContainer(browseShelterList, matches, false, false);
        populateCardContainer(filteredShelterList, matches, false, true);
        rebuildActiveFilterChips();
        syncMapWithShelters(false);
    }

    private void populateCardContainer(VBox container, List<ShelterItem> shelters, boolean compactOverview, boolean showMatchHighlight) {
        if (container == null) return;
        container.getChildren().clear();

        for (ShelterItem s : shelters) {
            VBox card = new VBox(10);
            card.getStyleClass().add("shelter-card");
            card.setPadding(new Insets(14));

            HBox topRow = new HBox(10);
            topRow.setAlignment(Pos.CENTER_LEFT);

            if (compactOverview) {
                Label numBadge = new Label(String.valueOf(s.id));
                numBadge.setStyle("-fx-background-color: #0B5ED7; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 14; -fx-min-width: 26; -fx-min-height: 26; -fx-alignment: center;");
                topRow.getChildren().add(numBadge);
            }

            VBox infoCol = new VBox(3);
            HBox.setHgrow(infoCol, Priority.ALWAYS);

            if (!compactOverview) {
                HBox catRow = new HBox();
                Label catLabel = new Label(s.category.toUpperCase());
                catLabel.setStyle("-fx-text-fill: #0B5ED7; -fx-font-weight: bold; -fx-font-size: 10px;");
                Region sp = new Region();
                HBox.setHgrow(sp, Priority.ALWAYS);
                Label distLabel = new Label(s.distanceMiles + " mi");
                distLabel.getStyleClass().add("muted-text");
                catRow.getChildren().addAll(catLabel, sp, distLabel);
                infoCol.getChildren().add(catRow);
            }

            HBox titleRow = new HBox();
            titleRow.setAlignment(Pos.CENTER_LEFT);
            Label nameLabel = new Label(s.name);
            nameLabel.getStyleClass().add("card-title");
            titleRow.getChildren().add(nameLabel);

            if (compactOverview) {
                Region sp = new Region();
                HBox.setHgrow(sp, Priority.ALWAYS);
                Label dist = new Label(s.distanceMiles + " mi");
                dist.getStyleClass().add("muted-text");
                titleRow.getChildren().addAll(sp, dist);
            }

            Label featuresLabel = new Label(String.join(" · ", s.features));
            featuresLabel.getStyleClass().add("card-subtitle");
            infoCol.getChildren().addAll(titleRow, featuresLabel);

            if (showMatchHighlight && !activeServices.isEmpty()) {
                Label matchNote = new Label("✓ Matches your " + String.join(", ", activeServices).toLowerCase() + " filter");
                matchNote.setStyle("-fx-text-fill: #0B5ED7; -fx-font-size: 11px;");
                infoCol.getChildren().add(matchNote);
            }

            topRow.getChildren().add(infoCol);
            card.getChildren().add(topRow);

            if (compactOverview) {
                HBox bottomRow = new HBox();
                bottomRow.setAlignment(Pos.CENTER_LEFT);
                Label badge = new Label(s.category);
                badge.getStyleClass().add("tag-badge");
                Region sp = new Region();
                HBox.setHgrow(sp, Priority.ALWAYS);
                Button detailsBtn = new Button("View details →");
                detailsBtn.getStyleClass().add("details-btn");
                detailsBtn.setOnAction(e -> openShelterDetails(s, mapOverviewPane));
                bottomRow.getChildren().addAll(badge, sp, detailsBtn);
                card.getChildren().add(bottomRow);
            } else {
                Button btn = new Button("View shelter →");
                btn.setMaxWidth(Double.MAX_VALUE);
                btn.getStyleClass().add("details-btn");
                btn.setOnAction(e -> openShelterDetails(s, filteredResultsPane.isVisible() ? filteredResultsPane : browseListPane));
                card.getChildren().add(btn);
            }

            container.getChildren().add(card);
        }
    }

    private void rebuildActiveFilterChips() {
        if (activeFilterChipsPane == null) return;
        activeFilterChipsPane.getChildren().clear();

        for (String service : new ArrayList<>(activeServices)) {
            Button chip = new Button(service + "  ✕");
            chip.getStyleClass().add("chip-btn-selected");
            chip.setOnAction(e -> {
                activeServices.remove(service);
                syncFilterButtonsUI();
                refreshAllViews();
            });
            activeFilterChipsPane.getChildren().add(chip);
        }
    }

    private void setNodeVisible(Node node, boolean visible) {
        if (node != null) {
            node.setVisible(visible);
            node.setManaged(visible);
        }
    }

    // --- Navigation Between the 5 Shelter Screens ---
    private void switchVisiblePane(ScrollPane target) {
        ScrollPane[] panes = { mapOverviewPane, browseListPane, searchFiltersPane, filteredResultsPane, shelterDetailsPane };
        for (ScrollPane p : panes) {
            if (p != null) {
                boolean show = (p == target);
                p.setVisible(show);
                p.setManaged(show);
                if (show) p.setVvalue(0);
            }
        }
    }

    @FXML private void showMapOverview() { switchVisiblePane(mapOverviewPane); }
    @FXML private void showBrowseListView() { switchVisiblePane(browseListPane); }

    @FXML
    private void openFiltersView() {
        syncFilterButtonsUI();
        refreshAllViews();
        switchVisiblePane(searchFiltersPane);
    }

    @FXML
    private void applyAndShowFilteredResults() {
        if (filteredLocationDisplay != null && filterLocationField != null) {
            String loc = filterLocationField.getText().trim();
            filteredLocationDisplay.setText(loc.isEmpty() ? "Current location" : loc);
        }
        refreshAllViews();
        switchVisiblePane(filteredResultsPane);
    }

    private void openShelterDetails(ShelterItem shelter, ScrollPane returnTo) {
        this.selectedShelter = shelter;
        this.previousPane = returnTo;

        if (detailNameLabel != null) detailNameLabel.setText(shelter.name);
        if (detailCategoryLabel != null) detailCategoryLabel.setText(shelter.category);
        if (detailDistanceLabel != null) detailDistanceLabel.setText(shelter.distanceMiles + " mi away");
        if (detailDescriptionLabel != null) detailDescriptionLabel.setText(shelter.description);
        if (detailAddressLabel != null) detailAddressLabel.setText(shelter.address);
        if (detailFeature1Label != null) detailFeature1Label.setText(!shelter.features.isEmpty() ? shelter.features.get(0) : "General shelter");
        if (detailFeature2Label != null) detailFeature2Label.setText(shelter.features.size() > 1 ? shelter.features.get(1) : "Open access");

        switchVisiblePane(shelterDetailsPane);
    }

    @FXML
    private void goBackFromDetails() {
        switchVisiblePane(previousPane != null ? previousPane : browseListPane);
    }

    @FXML
    private void handleViewOnMapFromDetails() {
        switchVisiblePane(mapOverviewPane);
        if (selectedShelter != null) {
            if (selectedShelter.id == 1) {
                selectShelterPin(selectedShelter, pin1, pin2);
            } else {
                selectShelterPin(selectedShelter, pin2, pin1);
            }
            if (selectedMapPinLabel != null) {
                selectedMapPinLabel.setText(selectedShelter.id + "  " + selectedShelter.name);
            }
            syncMapWithShelters(true);
            zoomLevel = 1.2;
            applyZoom();
        }
    }

    @FXML
    private void handleContactShelter() {
        if (selectedShelter == null) return;
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Contact Shelter");
        alert.setHeaderText(selectedShelter.name);
        alert.setContentText("Address: " + selectedShelter.address + "\nPhone: " + selectedShelter.phone + "\n\nPlease call ahead to confirm current capacity and check-in rules.");
        alert.showAndWait();
    }

    // --- Filter & Sort Button Handlers ---
    @FXML
    private void handleUseCurrentLocation() {
        if (filterLocationField != null) filterLocationField.setText("Current location (Charleston, SC)");
    }

    @FXML private void selectRadius5() { selectedRadiusMiles = 5; syncFilterButtonsUI(); refreshAllViews(); }
    @FXML private void selectRadius10() { selectedRadiusMiles = 10; syncFilterButtonsUI(); refreshAllViews(); }
    @FXML private void selectRadius25() { selectedRadiusMiles = 25; syncFilterButtonsUI(); refreshAllViews(); }

    @FXML private void togglePetFriendly() { toggleService("Pet-friendly"); }
    @FXML private void toggleFamilyArea() { toggleService("Family area"); }
    @FXML private void toggleMeals() { toggleService("Meals"); }
    @FXML private void toggleAccessible() { toggleService("Accessible entrance"); }

    private void toggleService(String service) {
        if (activeServices.contains(service)) activeServices.remove(service);
        else activeServices.add(service);
        syncFilterButtonsUI();
        refreshAllViews();
    }

    @FXML private void selectSortDistance() { sortBy = "DISTANCE"; syncFilterButtonsUI(); refreshAllViews(); }
    @FXML private void selectSortName() { sortBy = "NAME"; syncFilterButtonsUI(); refreshAllViews(); }

    @FXML
    private void resetAllFilters() {
        selectedRadiusMiles = 5;
        activeServices.clear();
        sortBy = "DISTANCE";
        searchQuery = "";
        if (filterLocationField != null) filterLocationField.clear();
        if (mapSearchField != null) mapSearchField.clear();
        if (browseSearchField != null) browseSearchField.clear();
        syncFilterButtonsUI();
        refreshAllViews();
    }

    private void syncFilterButtonsUI() {
        setChipSelected(radius5Btn, selectedRadiusMiles == 5, "5 miles");
        setChipSelected(radius10Btn, selectedRadiusMiles == 10, "10 miles");
        setChipSelected(radius25Btn, selectedRadiusMiles == 25, "25 miles");

        setChipSelected(servicePetBtn, activeServices.contains("Pet-friendly"), "Pet-friendly");
        setChipSelected(serviceFamilyBtn, activeServices.contains("Family area"), "Family area");
        setChipSelected(serviceMealsBtn, activeServices.contains("Meals"), "Meals");
        setChipSelected(serviceAccessBtn, activeServices.contains("Accessible entrance"), "Accessible entrance");

        setChipSelected(sortDistanceBtn, sortBy.equals("DISTANCE"), "Distance");
        setChipSelected(sortNameBtn, sortBy.equals("NAME"), "Name");
    }

    private void setChipSelected(Button btn, boolean selected, String label) {
        if (btn == null) return;
        btn.getStyleClass().removeAll("chip-btn", "chip-btn-selected");
        btn.getStyleClass().add(selected ? "chip-btn-selected" : "chip-btn");
        btn.setText(selected ? "✓ " + label : label);
    }

    // --- Bottom Navigation Bar Handlers ---
    @FXML
    private void goToHome() {
        try {
            App.setRoot("welcome");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void goToRequests() {
        try {
            App.setRoot("request");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void goToAccount() {
        try {
            App.setRoot("accountoverview");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}