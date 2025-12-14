package com.example.travelrouteplanner.ui.view;

import com.example.travelrouteplanner.model.City;
import com.example.travelrouteplanner.model.PathResult;
import com.example.travelrouteplanner.model.Route;
import com.example.travelrouteplanner.model.TravelGraph;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Canvas-like pane that visualizes the graph. Nodes are draggable.
 */
public final class GraphCanvas extends Pane {
  private final Map<String, Circle> nodeById = new HashMap<>();
  private final Map<String, Line> edgeByKey = new HashMap<>();

  private Timeline pulseTimeline;

  public GraphCanvas() {
    setPickOnBounds(true);
  }

  /**
   * Render the graph from scratch.
   */
  public void render(TravelGraph graph) {
    getChildren().clear();
    nodeById.clear();
    edgeByKey.clear();

    // Ensure nodes have positions.
    for (City c : graph.getCitiesById().values()) {
      if (c.getX() == 0 && c.getY() == 0) {
        c.setX(120 + Math.random() * 600);
        c.setY(120 + Math.random() * 350);
      }
    }

    // Draw unique undirected edges.
    Set<String> seen = new HashSet<>();
    for (String fromId : graph.getCityIds()) {
      for (Route r : graph.getOutgoingRoutes(fromId)) {
        String key = undirectedKey(r.getFromId(), r.getToId(), r.getDistance());
        if (seen.contains(key)) {
          continue;
        }
        seen.add(key);

        City a = graph.getCity(r.getFromId());
        City b = graph.getCity(r.getToId());
        if (a == null || b == null) continue;

        Line line = new Line(a.getX(), a.getY(), b.getX(), b.getY());
        line.getStyleClass().add("graph-edge");
        Tooltip.install(line, new Tooltip(
            a.getName() + " <-> " + b.getName() + " (" + r.getDistance() + ")"));
        edgeByKey.put(key, line);
        getChildren().add(line);
      }
    }

    // Draw nodes.
    for (City c : graph.getCitiesById().values()) {
      Group node = createNode(c);
      getChildren().add(node);
    }

    toFront();
  }

  public void clearHighlights() {
    for (Line e : edgeByKey.values()) {
      e.getStyleClass().remove("path-highlight");
      e.setOpacity(1.0);
    }
  }

  public void highlightPath(PathResult result) {
    clearHighlights();
    if (result == null || !result.isFound() || result.getPath().size() < 2) {
      return;
    }

    for (int i = 0; i < result.getPath().size() - 1; i++) {
      City a = result.getPath().get(i);
      City b = result.getPath().get(i + 1);

      // Distance is not embedded in PathResult; highlight any edge between a/b.
      // Since there may be multiple edges, choose the first key match.
      String matchKey = edgeByKey.keySet().stream()
          .filter(k -> k.startsWith(min(a.getId(), b.getId()) + "::" + max(a.getId(), b.getId()) + "::"))
          .findFirst()
          .orElse(null);

      if (matchKey == null) continue;
      Line e = edgeByKey.get(matchKey);
      if (e == null) continue;
      e.getStyleClass().add("path-highlight");

      // Animation: subtle pulse.
      Timeline tl = new Timeline(
          new KeyFrame(Duration.ZERO, new KeyValue(e.opacityProperty(), 1.0)),
          new KeyFrame(Duration.millis(250), new KeyValue(e.opacityProperty(), 0.55)),
          new KeyFrame(Duration.millis(500), new KeyValue(e.opacityProperty(), 1.0))
      );
      tl.setCycleCount(4);
      tl.play();
    }
  }

  public void playIntroPulse() {
    if (pulseTimeline != null) {
      pulseTimeline.stop();
    }

    pulseTimeline = new Timeline(
        new KeyFrame(Duration.ZERO, e -> setOpacity(1.0)),
        new KeyFrame(Duration.millis(120), e -> setOpacity(0.97)),
        new KeyFrame(Duration.millis(240), e -> setOpacity(1.0))
    );
    pulseTimeline.setCycleCount(2);
    pulseTimeline.play();
  }

  private Group createNode(City city) {
    Circle circle = new Circle(city.getX(), city.getY(), 18);
    circle.getStyleClass().add("graph-node");

    Text label = new Text(city.getX() + 22, city.getY() + 4, city.getName());
    label.getStyleClass().add("graph-node-label");

    Tooltip.install(circle, new Tooltip(city.getName() + " (" + city.getId() + ")"));

    Group group = new Group(circle, label);

    nodeById.put(city.getId(), circle);

    DragState drag = new DragState();

    group.setOnMouseEntered(e -> setCursor(Cursor.HAND));
    group.setOnMouseExited(e -> setCursor(Cursor.DEFAULT));

    group.setOnMousePressed(e -> {
      drag.dx = circle.getCenterX() - e.getX();
      drag.dy = circle.getCenterY() - e.getY();
      e.consume();
    });

    group.setOnMouseDragged(e -> {
      double nx = e.getX() + drag.dx;
      double ny = e.getY() + drag.dy;

      circle.setCenterX(nx);
      circle.setCenterY(ny);

      label.setX(nx + 22);
      label.setY(ny + 4);

      city.setX(nx);
      city.setY(ny);

      updateEdgesFromCity(city.getId());
      e.consume();
    });

    return group;
  }

  private void updateEdgesFromCity(String cityId) {
    Circle c = nodeById.get(cityId);
    if (c == null) return;

    for (Map.Entry<String, Line> entry : edgeByKey.entrySet()) {
      String key = entry.getKey();
      if (!key.contains(cityId)) continue;

      Line line = entry.getValue();
      String[] parts = key.split("::");
      if (parts.length < 3) continue;

      String aId = parts[0];
      String bId = parts[1];

      Circle a = nodeById.get(aId);
      Circle b = nodeById.get(bId);
      if (a == null || b == null) continue;

      line.setStartX(a.getCenterX());
      line.setStartY(a.getCenterY());
      line.setEndX(b.getCenterX());
      line.setEndY(b.getCenterY());
    }
  }

  private static String undirectedKey(String a, String b, double d) {
    return min(a, b) + "::" + max(a, b) + "::" + d;
  }

  private static String min(String a, String b) {
    return a.compareTo(b) <= 0 ? a : b;
  }

  private static String max(String a, String b) {
    return a.compareTo(b) <= 0 ? b : a;
  }

  private static final class DragState {
    double dx;
    double dy;
  }
}
