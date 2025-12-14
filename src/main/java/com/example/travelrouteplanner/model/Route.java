package com.example.travelrouteplanner.model;

import java.util.Objects;

/**
 * Directed edge between two cities.
 */
public final class Route {
  private final String fromId;
  private final String toId;
  private final double distance;

  public Route(String fromId, String toId, double distance) {
    this.fromId = Objects.requireNonNull(fromId, "fromId").trim();
    this.toId = Objects.requireNonNull(toId, "toId").trim();
    this.distance = distance;

    if (this.fromId.isEmpty() || this.toId.isEmpty()) {
      throw new IllegalArgumentException("Route endpoints must not be empty");
    }
    if (distance < 0) {
      throw new IllegalArgumentException("Distance must be >= 0");
    }
  }

  public String getFromId() {
    return fromId;
  }

  public String getToId() {
    return toId;
  }

  public double getDistance() {
    return distance;
  }

  @Override
  public String toString() {
    return fromId + " -> " + toId + " (" + distance + ")";
  }
}
