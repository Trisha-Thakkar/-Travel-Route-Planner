package com.example.travelrouteplanner.model;

import java.util.Objects;

/**
 * Represents a city node in the travel network graph.
 */
public final class City {
  private final String id;
  private final String name;

  /**
   * X/Y are persisted primarily for visualization layout (graph canvas).
   */
  private double x;
  private double y;

  /**
   * Optional real-world coordinates (WGS84). Null means unknown.
   */
  private Double latitude;
  private Double longitude;

  public City(String id, String name, double x, double y) {
    this(id, name, x, y, null, null);
  }

  public City(String id, String name, double x, double y, Double latitude, Double longitude) {
    this.id = Objects.requireNonNull(id, "id").trim();
    this.name = Objects.requireNonNull(name, "name").trim();
    this.x = x;
    this.y = y;
    this.latitude = latitude;
    this.longitude = longitude;

    if (this.id.isEmpty()) {
      throw new IllegalArgumentException("City id must not be empty");
    }
    if (this.name.isEmpty()) {
      throw new IllegalArgumentException("City name must not be empty");
    }
  }

  public String getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public double getX() {
    return x;
  }

  public double getY() {
    return y;
  }

  public void setX(double x) {
    this.x = x;
  }

  public void setY(double y) {
    this.y = y;
  }

  public Double getLatitude() {
    return latitude;
  }

  public Double getLongitude() {
    return longitude;
  }

  public void setLatitude(Double latitude) {
    this.latitude = latitude;
  }

  public void setLongitude(Double longitude) {
    this.longitude = longitude;
  }

  public boolean hasLatLon() {
    return latitude != null && longitude != null;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof City city)) return false;
    return id.equals(city.id);
  }

  @Override
  public int hashCode() {
    return id.hashCode();
  }

  @Override
  public String toString() {
    return name + " (" + id + ")";
  }
}
