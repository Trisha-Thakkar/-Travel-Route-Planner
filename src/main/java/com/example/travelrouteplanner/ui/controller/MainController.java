package com.example.travelrouteplanner.ui.controller;

import com.example.travelrouteplanner.model.City;
import com.example.travelrouteplanner.model.PathResult;
import com.example.travelrouteplanner.model.Route;
import com.example.travelrouteplanner.persistence.sqlite.SQLiteGraphPersistence;
import com.example.travelrouteplanner.service.GeoUtils;
import com.example.travelrouteplanner.service.GeocodingService;
import com.example.travelrouteplanner.service.GraphService;
import com.example.travelrouteplanner.ui.view.GraphCanvas;
import javafx.animation.PauseTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.concurrent.Task;
import javafx.concurrent.Worker;
import javafx.scene.layout.Pane;
import javafx.scene.shape.SVGPath;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.FileChooser;
import javafx.util.Duration;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * UI controller (MVC controller). Delegates all graph operations to
 * {@link GraphService}.
 */
public final class MainController {
  private final GraphService graphService = new GraphService();
  private final GraphCanvas canvas = new GraphCanvas();
  private final GeocodingService geocodingService = new GeocodingService();

  // Geocoding cache for performance
  private final Map<String, GeocodingService.LatLon> geocodeCache = new ConcurrentHashMap<>();

  // Thread pool for background tasks
  private final ExecutorService executor = Executors.newCachedThreadPool(r -> {
    Thread t = new Thread(r, "geocoder-worker");
    t.setDaemon(true);
    return t;
  });

  @FXML
  private Pane graphPane;
  @FXML
  private WebView mapWebView;

  private boolean mapReady;
  private PathResult lastPathResult;

  @FXML
  private Button importButton;
  @FXML
  private Button exportButton;
  @FXML
  private Button loadButton;
  @FXML
  private Button saveButton;
  @FXML
  private Button sampleButton;
  @FXML
  private Button clearButton;

  @FXML
  private ComboBox<String> citySelectCombo;
  @FXML
  private TextField cityNameField;
  @FXML
  private Button addCityButton;

  @FXML
  private ComboBox<City> routeFromCombo;
  @FXML
  private ComboBox<City> routeToCombo;
  @FXML
  private TextField distanceField;
  @FXML
  private Button addRouteButton;

  @FXML
  private ComboBox<String> algorithmCombo;
  @FXML
  private Label algorithmInfoLabel;

  @FXML
  private ComboBox<City> pathStartCombo;
  @FXML
  private ComboBox<City> pathEndCombo;
  @FXML
  private Button findPathButton;
  @FXML
  private Label totalDistanceLabel;
  @FXML
  private ListView<String> pathListView;

  @FXML
  private void initialize() {
    // Embed the graph canvas.
    graphPane.getChildren().add(canvas);
    canvas.prefWidthProperty().bind(graphPane.widthProperty());
    canvas.prefHeightProperty().bind(graphPane.heightProperty());

    initMapWebView();
    wireTooltipsAndIcons();
    setupCitySelection();
    setupAlgorithmSelection();
    setupAutoDistanceCalculation();
    refreshUiFromGraph();

    // Brief on-load animation cue.
    PauseTransition pt = new PauseTransition(Duration.millis(250));
    pt.setOnFinished(e -> canvas.playIntroPulse());
    pt.play();
  }

  private void setupCitySelection() {
    // Populate city selection ComboBox with UAE locations
    citySelectCombo.setItems(FXCollections.observableArrayList(
        // Dubai
        "Dubai Marina",
        "Burj Khalifa",
        "Dubai Mall",
        "Palm Jumeirah",
        "JBR Beach",
        "Dubai Creek",
        "Dubai Airport (DXB)",
        "Dubai Frame",
        "Deira",
        "Jumeirah Beach",
        "Business Bay",
        "DIFC",
        "Mall of the Emirates",
        "Dubai Sports City",
        "Dubai Silicon Oasis",
        // Abu Dhabi
        "Abu Dhabi Corniche",
        "Louvre Abu Dhabi",
        "Sheikh Zayed Grand Mosque",
        "Ferrari World",
        "Yas Island",
        "Yas Marina Circuit",
        "Saadiyat Island",
        "Abu Dhabi Mall",
        "Al Maryah Island",
        // Sharjah
        "Sharjah Aquarium",
        "Sharjah Museum",
        "Al Noor Island",
        "Sharjah Corniche",
        // Al Ain
        "Al Ain Zoo",
        "Al Ain Oasis",
        "Jebel Hafeet",
        // Other Emirates
        "Ras Al Khaimah Beach",
        "Fujairah Fort",
        "Fujairah Beach",
        "Ajman Beach",
        "Umm Al Quwain",
        "Hatta Dam",
        "Khor Fakkan"));

    // When user selects from dropdown, fill the text field
    citySelectCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
      if (newVal != null && !newVal.isEmpty()) {
        cityNameField.setText(newVal);
      }
    });
  }

  private void setupAlgorithmSelection() {
    // Setup algorithm ComboBox with Strategy Pattern options
    algorithmCombo.setItems(FXCollections.observableArrayList(
        "A* (Faster)",
        "Dijkstra (Classic)"));
    algorithmCombo.setValue("A* (Faster)");
    algorithmInfoLabel.setText(graphService.getCurrentAlgorithmComplexity());

    algorithmCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
      if ("Dijkstra (Classic)".equals(newVal)) {
        graphService.setAlgorithm(GraphService.Algorithm.DIJKSTRA);
      } else {
        graphService.setAlgorithm(GraphService.Algorithm.A_STAR);
      }
      algorithmInfoLabel.setText(graphService.getCurrentAlgorithmComplexity());
    });
  }

  private void wireTooltipsAndIcons() {
    importButton.setTooltip(new Tooltip("Import a network JSON file"));
    exportButton.setTooltip(new Tooltip("Export the current network to JSON"));
    loadButton.setTooltip(new Tooltip("Load from embedded SQLite database"));
    saveButton.setTooltip(new Tooltip("Save to embedded SQLite database"));
    sampleButton.setTooltip(new Tooltip("Load the bundled UAE sample network"));
    clearButton.setTooltip(new Tooltip("Clear the current graph"));

    importButton.setGraphic(icon("M12 3h40v10H12z M30 15v26 M20 29l10 10 10-10"));
    exportButton.setGraphic(icon("M12 51h40V41H12z M30 49V23 M20 35l10-10 10 10"));
    saveButton.setGraphic(icon("M16 12h32v40H16z M22 12v14h20V12"));
    loadButton.setGraphic(icon("M16 12h32v40H16z M20 26h24 M20 34h24"));

    // Accessibility text.
    importButton.setAccessibleText("Import JSON");
    exportButton.setAccessibleText("Export JSON");
    loadButton.setAccessibleText("Load SQLite");
    saveButton.setAccessibleText("Save SQLite");
    sampleButton.setAccessibleText("Load UAE Sample");
    clearButton.setAccessibleText("Clear Graph");
  }

  private void setupAutoDistanceCalculation() {
    // Auto-calculate distance when route endpoints change
    routeFromCombo.valueProperty().addListener((obs, oldVal, newVal) -> updateAutoDistance());
    routeToCombo.valueProperty().addListener((obs, oldVal, newVal) -> updateAutoDistance());
  }

  private void updateAutoDistance() {
    City from = routeFromCombo.getValue();
    City to = routeToCombo.getValue();

    if (from == null || to == null || from.getId().equals(to.getId())) {
      return;
    }

    // Only auto-fill if both have coordinates and field is empty
    if (from.hasLatLon() && to.hasLatLon()) {
      String current = distanceField.getText() == null ? "" : distanceField.getText().trim();
      if (current.isEmpty()) {
        double distance = GeoUtils.haversineKm(
            from.getLatitude(), from.getLongitude(),
            to.getLatitude(), to.getLongitude());
        distanceField.setText(String.format("%.1f", distance));
      }
    }
  }

  private static SVGPath icon(String svgPathData) {
    SVGPath svg = new SVGPath();
    svg.setContent(svgPathData);
    svg.setScaleX(0.45);
    svg.setScaleY(0.45);
    svg.getStyleClass().add("button-icon");
    return svg;
  }

  @FXML
  private void onAddCity() {
    String name = cityNameField.getText() == null ? "" : cityNameField.getText().trim();
    if (name.isEmpty()) {
      return;
    }

    // Keep existing graph canvas behavior by assigning a layout position.
    double x = 80 + Math.random() * Math.max(200, canvas.getWidth() - 160);
    double y = 80 + Math.random() * Math.max(200, canvas.getHeight() - 160);

    // Check cache first
    GeocodingService.LatLon cached = geocodeCache.get(name.toLowerCase());
    if (cached != null) {
      City city = graphService.addCity(name, x, y);
      city.setLatitude(cached.lat());
      city.setLongitude(cached.lon());
      cityNameField.clear();
      refreshUiFromGraph();
      return;
    }

    // Disable button to prevent re-submission while searching
    addCityButton.setDisable(true);
    String originalText = addCityButton.getText();
    addCityButton.setText("Searching...");

    Task<GeocodingService.LatLon> task = new Task<>() {
      @Override
      protected GeocodingService.LatLon call() {
        return geocodingService.geocodeFirst(name);
      }
    };

    task.setOnSucceeded(event -> {
      GeocodingService.LatLon latLon = task.getValue();
      City city = graphService.addCity(name, x, y);

      if (latLon != null) {
        city.setLatitude(latLon.lat());
        city.setLongitude(latLon.lon());
        geocodeCache.put(name.toLowerCase(), latLon);
      }

      cityNameField.clear();
      refreshUiFromGraph();
      addCityButton.setDisable(false);
      addCityButton.setText(originalText);
    });

    task.setOnFailed(event -> {
      graphService.addCity(name, x, y);
      cityNameField.clear();
      refreshUiFromGraph();
      addCityButton.setDisable(false);
      addCityButton.setText(originalText);
    });

    executor.submit(task);
  }

  @FXML
  private void onAddRoute() {
    City from = routeFromCombo.getValue();
    City to = routeToCombo.getValue();
    if (from == null || to == null || from.getId().equals(to.getId())) {
      return;
    }

    Double distance = null;
    String raw = distanceField.getText() == null ? "" : distanceField.getText().trim();

    if (!raw.isEmpty()) {
      try {
        distance = Double.parseDouble(raw);
      } catch (Exception ignored) {
        distance = null;
      }
    }

    if (distance == null) {
      if (!from.hasLatLon() || !to.hasLatLon()) {
        return;
      }
      distance = GeoUtils.haversineKm(
          from.getLatitude(), from.getLongitude(),
          to.getLatitude(), to.getLongitude());
      distanceField.setText(String.format("%.1f", distance));
    }

    graphService.addRouteBidirectional(from.getId(), to.getId(), distance);
    distanceField.clear();
    refreshUiFromGraph();
  }

  @FXML
  private void onFindPath() {
    City start = pathStartCombo.getValue();
    City end = pathEndCombo.getValue();
    if (start == null || end == null) {
      return;
    }

    findPathButton.setDisable(true);
    findPathButton.setText("Finding...");

    PathResult result = graphService.shortestPath(start.getId(), end.getId());
    lastPathResult = result;

    if (!result.isFound()) {
      totalDistanceLabel.setText("Total: (no path)");
      pathListView.setItems(FXCollections.observableArrayList());
      canvas.clearHighlights();
      clearMapPath();
    } else {
      ObservableList<String> lines = FXCollections.observableArrayList();
      for (City c : result.getPath()) {
        lines.add(c.getName() + " (" + c.getId() + ")");
      }
      pathListView.setItems(lines);
      totalDistanceLabel.setText(String.format("Total: %.1f km", result.getTotalDistance()));

      canvas.highlightPath(result);
      highlightPathOnMap(result);
    }

    findPathButton.setDisable(false);
    findPathButton.setText("Find Shortest Path");
  }

  @FXML
  private void onClearGraph() {
    graphService.clear();
    lastPathResult = null;
    totalDistanceLabel.setText("Total: -");
    pathListView.setItems(FXCollections.observableArrayList());
    refreshUiFromGraph();
  }

  @FXML
  private void onLoadUaeSample() {
    Path tmp = copyClasspathResourceToTempFile("/data/uae_network.json", "uae_network", ".json");
    graphService.importJson(tmp);
    lastPathResult = null;
    totalDistanceLabel.setText("Total: -");
    pathListView.setItems(FXCollections.observableArrayList());
    refreshUiFromGraph();
  }

  @FXML
  private void onImportJson() {
    FileChooser fc = new FileChooser();
    fc.setTitle("Import Network JSON");
    fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON", "*.json"));
    var file = fc.showOpenDialog(graphPane.getScene().getWindow());
    if (file == null) {
      return;
    }

    graphService.importJson(file.toPath());
    lastPathResult = null;
    totalDistanceLabel.setText("Total: -");
    pathListView.setItems(FXCollections.observableArrayList());
    refreshUiFromGraph();
  }

  @FXML
  private void onExportJson() {
    FileChooser fc = new FileChooser();
    fc.setTitle("Export Network JSON");
    fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON", "*.json"));
    var file = fc.showSaveDialog(graphPane.getScene().getWindow());
    if (file == null) {
      return;
    }

    graphService.exportJson(file.toPath());
  }

  @FXML
  private void onLoadSqlite() {
    Path dbPath = Path.of("data", "travel-graph.db");
    graphService.load(new SQLiteGraphPersistence(dbPath));
    lastPathResult = null;
    totalDistanceLabel.setText("Total: -");
    pathListView.setItems(FXCollections.observableArrayList());
    refreshUiFromGraph();
  }

  @FXML
  private void onSaveSqlite() {
    Path dbPath = Path.of("data", "travel-graph.db");
    graphService.save(new SQLiteGraphPersistence(dbPath));
  }

  private void refreshUiFromGraph() {
    canvas.render(graphService.getGraph());
    syncMapFromGraph();

    var cities = graphService.getGraph().getCitiesById().values().stream()
        .sorted(Comparator.comparing(City::getName))
        .toList();

    routeFromCombo.setItems(FXCollections.observableArrayList(cities));
    routeToCombo.setItems(FXCollections.observableArrayList(cities));
    pathStartCombo.setItems(FXCollections.observableArrayList(cities));
    pathEndCombo.setItems(FXCollections.observableArrayList(cities));

    if (!cities.isEmpty() && routeFromCombo.getValue() == null) {
      routeFromCombo.setValue(cities.get(0));
    }
    if (!cities.isEmpty() && routeToCombo.getValue() == null) {
      routeToCombo.setValue(cities.get(Math.min(1, cities.size() - 1)));
    }
    if (!cities.isEmpty() && pathStartCombo.getValue() == null) {
      pathStartCombo.setValue(cities.get(0));
    }
    if (!cities.isEmpty() && pathEndCombo.getValue() == null) {
      pathEndCombo.setValue(cities.get(Math.min(1, cities.size() - 1)));
    }
  }

  private void initMapWebView() {
    if (mapWebView == null) {
      return;
    }

    WebEngine engine = mapWebView.getEngine();
    engine.setJavaScriptEnabled(true);

    engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
      if (newState == Worker.State.SUCCEEDED) {
        mapReady = true;
        syncMapFromGraph();
      }
    });

    var url = getClass().getResource("/com/example/travelrouteplanner/ui/map/map.html");
    if (url != null) {
      engine.load(url.toExternalForm());
    }
  }

  private void syncMapFromGraph() {
    if (!mapReady || mapWebView == null) {
      return;
    }

    WebEngine engine = mapWebView.getEngine();

    // Clear existing markers and routes
    engine.executeScript(
        "window.TravelRoutePlannerMap && window.TravelRoutePlannerMap.clearMarkers && window.TravelRoutePlannerMap.clearMarkers();");
    engine.executeScript(
        "window.TravelRoutePlannerMap && window.TravelRoutePlannerMap.clearRoutes && window.TravelRoutePlannerMap.clearRoutes();");
    engine.executeScript(
        "window.TravelRoutePlannerMap && window.TravelRoutePlannerMap.clearPath && window.TravelRoutePlannerMap.clearPath();");

    // Add all cities as markers
    for (City c : graphService.getGraph().getCitiesById().values()) {
      if (!c.hasLatLon()) {
        continue;
      }
      String id = escapeJs(c.getId());
      String name = escapeJs(c.getName());
      String js = String.format(
          "window.TravelRoutePlannerMap && window.TravelRoutePlannerMap.upsertCity && window.TravelRoutePlannerMap.upsertCity('%s','%s',%f,%f);",
          id, name, c.getLatitude(), c.getLongitude());
      engine.executeScript(js);
    }

    // Add all routes as polylines
    Set<String> drawnRoutes = new HashSet<>();
    for (String fromId : graphService.getGraph().getCityIds()) {
      City from = graphService.getGraph().getCity(fromId);
      if (from == null || !from.hasLatLon())
        continue;

      for (Route r : graphService.getGraph().getOutgoingRoutes(fromId)) {
        String key = fromId.compareTo(r.getToId()) < 0
            ? fromId + "|" + r.getToId()
            : r.getToId() + "|" + fromId;

        if (drawnRoutes.contains(key))
          continue;
        drawnRoutes.add(key);

        City to = graphService.getGraph().getCity(r.getToId());
        if (to == null || !to.hasLatLon())
          continue;

        String js = String.format(
            "window.TravelRoutePlannerMap && window.TravelRoutePlannerMap.addRoute && window.TravelRoutePlannerMap.addRoute('%s','%s',%f,%f,%f,%f,%f);",
            escapeJs(fromId), escapeJs(r.getToId()),
            from.getLatitude(), from.getLongitude(),
            to.getLatitude(), to.getLongitude(),
            r.getDistance());
        engine.executeScript(js);
      }
    }

    engine.executeScript(
        "window.TravelRoutePlannerMap && window.TravelRoutePlannerMap.fitToMarkers && window.TravelRoutePlannerMap.fitToMarkers();");

    // Re-highlight path if exists
    if (lastPathResult != null && lastPathResult.isFound()) {
      highlightPathOnMap(lastPathResult);
    }
  }

  private void highlightPathOnMap(PathResult result) {
    if (!mapReady || mapWebView == null || result == null || !result.isFound()) {
      return;
    }

    WebEngine engine = mapWebView.getEngine();

    // Build array of city IDs
    String cityIds = result.getPath().stream()
        .map(c -> "'" + escapeJs(c.getId()) + "'")
        .collect(Collectors.joining(","));

    String js = String.format(
        "window.TravelRoutePlannerMap && window.TravelRoutePlannerMap.highlightPath && window.TravelRoutePlannerMap.highlightPath([%s], %f);",
        cityIds, result.getTotalDistance());
    engine.executeScript(js);
  }

  private void clearMapPath() {
    if (!mapReady || mapWebView == null) {
      return;
    }
    WebEngine engine = mapWebView.getEngine();
    engine.executeScript(
        "window.TravelRoutePlannerMap && window.TravelRoutePlannerMap.clearPath && window.TravelRoutePlannerMap.clearPath();");
  }

  private static String escapeJs(String s) {
    if (s == null)
      return "";
    return s.replace("\\", "\\\\")
        .replace("'", "\\'")
        .replace("\n", " ")
        .replace("\r", " ");
  }

  private Path copyClasspathResourceToTempFile(String resourcePath, String prefix, String suffix) {
    try (InputStream in = getClass().getResourceAsStream(resourcePath)) {
      if (in == null) {
        throw new IllegalStateException("Missing classpath resource: " + resourcePath);
      }

      Path tmp = Files.createTempFile(prefix, suffix);
      Files.copy(in, tmp, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
      tmp.toFile().deleteOnExit();
      return tmp;
    } catch (IOException e) {
      throw new RuntimeException("Failed to read resource: " + resourcePath, e);
    }
  }
}
