package com.example.travelrouteplanner.service;

import com.example.travelrouteplanner.model.City;
import com.example.travelrouteplanner.model.PathResult;
import com.example.travelrouteplanner.model.TravelGraph;
import com.example.travelrouteplanner.pattern.factory.GraphEntityFactory;
import com.example.travelrouteplanner.pattern.observer.GraphObserver;
import com.example.travelrouteplanner.pattern.observer.GraphSubject;
import com.example.travelrouteplanner.pattern.strategy.AStarStrategy;
import com.example.travelrouteplanner.pattern.strategy.DijkstraStrategy;
import com.example.travelrouteplanner.pattern.strategy.PathfindingStrategy;
import com.example.travelrouteplanner.persistence.GraphPersistence;
import com.example.travelrouteplanner.persistence.json.JsonGraphPersistence;

import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;

/**
 * Application service for graph operations (the UI talks to this class).
 * 
 * DEMONSTRATES OOP PRINCIPLES:
 * - Strategy Pattern: Swappable pathfinding algorithms
 * - Observer Pattern: Event-driven updates to UI components
 * - Factory Pattern: Centralized object creation
 * - Encapsulation: All graph access through service methods
 * - Single Responsibility: Service coordinates, doesn't implement algorithms
 */
public final class GraphService {

  // ========== Core State ==========
  private final TravelGraph graph = new TravelGraph();

  // ========== OBSERVER PATTERN ==========
  private final GraphSubject graphSubject = new GraphSubject();

  // ========== STRATEGY PATTERN ==========
  private PathfindingStrategy pathfindingStrategy;

  /**
   * Available pathfinding strategies.
   */
  public enum Algorithm {
    DIJKSTRA, A_STAR
  }

  /**
   * Constructor with default A* algorithm (faster for geographic data).
   */
  public GraphService() {
    this.pathfindingStrategy = new AStarStrategy();
  }

  // ========== Strategy Pattern Methods ==========

  /**
   * Switch the pathfinding algorithm at runtime.
   * 
   * @param algorithm The algorithm to use
   */
  public void setAlgorithm(Algorithm algorithm) {
    this.pathfindingStrategy = switch (algorithm) {
      case DIJKSTRA -> new DijkstraStrategy();
      case A_STAR -> new AStarStrategy();
    };
  }

  /**
   * Get the current algorithm name.
   */
  public String getCurrentAlgorithmName() {
    return pathfindingStrategy.getAlgorithmName();
  }

  /**
   * Get the current algorithm time complexity.
   */
  public String getCurrentAlgorithmComplexity() {
    return pathfindingStrategy.getTimeComplexity();
  }

  // ========== Observer Pattern Methods ==========

  /**
   * Register an observer to receive graph change events.
   */
  public void addObserver(GraphObserver observer) {
    graphSubject.addObserver(observer);
  }

  /**
   * Unregister an observer.
   */
  public void removeObserver(GraphObserver observer) {
    graphSubject.removeObserver(observer);
  }

  // ========== Graph Access ==========

  public TravelGraph getGraph() {
    return graph;
  }

  public void clear() {
    graph.clear();
    graphSubject.notifyGraphCleared();
  }

  // ========== City Operations ==========

  /**
   * Add a city using Factory pattern for ID generation.
   */
  public City addCity(String name, double x, double y) {
    String id = slugToId(name);

    // Ensure uniqueness
    if (graph.getCitiesById().containsKey(id)) {
      id = id + "-" + UUID.randomUUID().toString().substring(0, 6);
    }

    City city = GraphEntityFactory.createCity(id, name, x, y);
    graph.addCity(city);
    graphSubject.notifyCityAdded(city);
    return city;
  }

  /**
   * Add a city with coordinates.
   */
  public City addCityWithCoords(String name, double x, double y, double lat, double lon) {
    String id = slugToId(name);

    if (graph.getCitiesById().containsKey(id)) {
      id = id + "-" + UUID.randomUUID().toString().substring(0, 6);
    }

    City city = GraphEntityFactory.createCityFull(id, name, x, y, lat, lon);
    graph.addCity(city);
    graphSubject.notifyCityAdded(city);
    return city;
  }

  // ========== Route Operations ==========

  /**
   * Add a bidirectional route using Factory pattern.
   */
  public void addRouteBidirectional(String fromId, String toId, double distance) {
    var route = GraphEntityFactory.createRoute(fromId, toId, distance);
    graph.addBidirectionalRoute(fromId, toId, distance);
    graphSubject.notifyRouteAdded(route);
  }

  /**
   * Add a route with auto-calculated distance.
   */
  public void addRouteBidirectionalAuto(String fromId, String toId) {
    City from = graph.getCity(fromId);
    City to = graph.getCity(toId);

    if (from == null || to == null) {
      throw new IllegalArgumentException("Both cities must exist");
    }

    if (!from.hasLatLon() || !to.hasLatLon()) {
      throw new IllegalArgumentException("Both cities must have coordinates for auto-distance");
    }

    var route = GraphEntityFactory.createRouteAutoDistance(from, to);
    graph.addBidirectionalRoute(fromId, toId, route.getDistance());
    graphSubject.notifyRouteAdded(route);
  }

  // ========== Pathfinding (Strategy Pattern) ==========

  /**
   * Find shortest path using the current strategy.
   */
  public PathResult shortestPath(String fromId, String toId) {
    return pathfindingStrategy.findPath(graph, fromId, toId);
  }

  // ========== Persistence ==========

  public void load(GraphPersistence persistence) {
    graph.copyFrom(persistence.load());
    graphSubject.notifyGraphLoaded();
  }

  public void save(GraphPersistence persistence) {
    persistence.save(graph);
  }

  public void importJson(Path jsonPath) {
    load(new JsonGraphPersistence(jsonPath));
  }

  public void exportJson(Path jsonPath) {
    new JsonGraphPersistence(jsonPath).save(graph);
  }

  // ========== Utility ==========

  private static String slugToId(String name) {
    String slug = name.trim().toUpperCase(Locale.ROOT)
        .replaceAll("[^A-Z0-9]+", "_")
        .replaceAll("^_+|_+$", "");
    return slug.isEmpty() ? "CITY" : slug;
  }
}
