package com.example.travelrouteplanner.model;

import java.util.Collections;
import java.util.List;

/**
 * Result object returned by shortest-path queries.
 */
public final class PathResult {
  private final boolean found;
  private final List<City> path;
  private final double totalDistance;

  private PathResult(boolean found, List<City> path, double totalDistance) {
    this.found = found;
    this.path = path;
    this.totalDistance = totalDistance;
  }

  public static PathResult notFound() {
    return new PathResult(false, List.of(), Double.POSITIVE_INFINITY);
  }

  public static PathResult found(List<City> path, double totalDistance) {
    return new PathResult(true, List.copyOf(path), totalDistance);
  }

  public boolean isFound() {
    return found;
  }

  public List<City> getPath() {
    return Collections.unmodifiableList(path);
  }

  public double getTotalDistance() {
    return totalDistance;
  }
}
