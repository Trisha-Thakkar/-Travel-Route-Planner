package com.example.travelrouteplanner.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * In-memory representation of a travel network as an adjacency-list graph.
 */
public final class TravelGraph {
  private final Map<String, City> citiesById = new HashMap<>();
  private final Map<String, List<Route>> adjacency = new HashMap<>();

  public void clear() {
    citiesById.clear();
    adjacency.clear();
  }

  /**
   * Deep-copies all cities and routes from another graph.
   */
  public void copyFrom(TravelGraph other) {
    Objects.requireNonNull(other, "other");
    clear();

    for (City c : other.citiesById.values()) {
      addCity(new City(c.getId(), c.getName(), c.getX(), c.getY(), c.getLatitude(), c.getLongitude()));
    }

    for (String fromId : other.adjacency.keySet()) {
      for (Route r : other.adjacency.getOrDefault(fromId, List.of())) {
        addDirectedRoute(r.getFromId(), r.getToId(), r.getDistance());
      }
    }
  }

  public void addCity(City city) {
    Objects.requireNonNull(city, "city");
    citiesById.put(city.getId(), city);
    adjacency.computeIfAbsent(city.getId(), ignored -> new ArrayList<>());
  }

  /**
   * Adds a directed route (A->B).
   */
  public void addDirectedRoute(String fromId, String toId, double distance) {
    ensureCityExists(fromId);
    ensureCityExists(toId);

    adjacency.computeIfAbsent(fromId, ignored -> new ArrayList<>())
        .add(new Route(fromId, toId, distance));
  }

  /**
   * Adds a bidirectional route (A<->B).
   */
  public void addBidirectionalRoute(String fromId, String toId, double distance) {
    addDirectedRoute(fromId, toId, distance);
    addDirectedRoute(toId, fromId, distance);
  }

  public Map<String, City> getCitiesById() {
    return Collections.unmodifiableMap(citiesById);
  }

  public List<Route> getOutgoingRoutes(String fromId) {
    return Collections.unmodifiableList(adjacency.getOrDefault(fromId, List.of()));
  }

  public City getCity(String cityId) {
    return citiesById.get(cityId);
  }

  public Set<String> getCityIds() {
    return Collections.unmodifiableSet(citiesById.keySet());
  }

  /**
   * Computes the shortest path using Dijkstra's algorithm.
   * Complexity: O(E log V) using a {@link PriorityQueue}.
   */
  public PathResult shortestPath(String startId, String endId) {
    Objects.requireNonNull(startId, "startId");
    Objects.requireNonNull(endId, "endId");
    ensureCityExists(startId);
    ensureCityExists(endId);

    if (startId.equals(endId)) {
      return PathResult.found(List.of(citiesById.get(startId)), 0.0);
    }

    Map<String, Double> dist = new HashMap<>();
    Map<String, String> prev = new HashMap<>();

    for (String id : citiesById.keySet()) {
      dist.put(id, Double.POSITIVE_INFINITY);
    }
    dist.put(startId, 0.0);

    PriorityQueue<NodeDist> pq = new PriorityQueue<>();
    pq.add(new NodeDist(startId, 0.0));

    Set<String> settled = new HashSet<>();

    while (!pq.isEmpty()) {
      NodeDist cur = pq.poll();

      // Skip stale queue entries.
      if (cur.distance() > dist.get(cur.cityId())) {
        continue;
      }
      if (settled.contains(cur.cityId())) {
        continue;
      }

      settled.add(cur.cityId());

      if (cur.cityId().equals(endId)) {
        break; // Early exit: end has the shortest distance finalized.
      }

      for (Route e : adjacency.getOrDefault(cur.cityId(), List.of())) {
        double alt = dist.get(cur.cityId()) + e.getDistance();
        if (alt < dist.get(e.getToId())) {
          dist.put(e.getToId(), alt);
          prev.put(e.getToId(), cur.cityId());
          pq.add(new NodeDist(e.getToId(), alt));
        }
      }
    }

    if (!prev.containsKey(endId)) {
      return PathResult.notFound();
    }

    // Reconstruct path.
    ArrayDeque<String> stack = new ArrayDeque<>();
    String cur = endId;
    stack.push(cur);
    while (prev.containsKey(cur)) {
      cur = prev.get(cur);
      stack.push(cur);
    }

    List<City> path = new ArrayList<>();
    while (!stack.isEmpty()) {
      path.add(citiesById.get(stack.pop()));
    }

    return PathResult.found(path, dist.get(endId));
  }

  private void ensureCityExists(String id) {
    if (!citiesById.containsKey(id)) {
      throw new IllegalArgumentException("Unknown city id: " + id);
    }
  }

  private record NodeDist(String cityId, double distance) implements Comparable<NodeDist> {
    @Override
    public int compareTo(NodeDist other) {
      return Double.compare(this.distance, other.distance);
    }
  }
}
