package com.example.travelrouteplanner.pattern.builder;

import com.example.travelrouteplanner.model.City;

/**
 * BUILDER PATTERN: City Builder
 * 
 * Fluent API for constructing City objects step by step.
 * Handles optional parameters elegantly.
 * 
 * Demonstrates: Builder Pattern, Fluent Interface, Immutability
 */
public final class CityBuilder {

    private String id;
    private String name;
    private double x = 100;
    private double y = 100;
    private Double latitude;
    private Double longitude;

    private CityBuilder() {
    }

    /**
     * Start building a new City.
     */
    public static CityBuilder create() {
        return new CityBuilder();
    }

    /**
     * Set the city ID (required).
     */
    public CityBuilder id(String id) {
        this.id = id;
        return this;
    }

    /**
     * Set the city name (required).
     */
    public CityBuilder name(String name) {
        this.name = name;
        return this;
    }

    /**
     * Set the graph canvas X position.
     */
    public CityBuilder x(double x) {
        this.x = x;
        return this;
    }

    /**
     * Set the graph canvas Y position.
     */
    public CityBuilder y(double y) {
        this.y = y;
        return this;
    }

    /**
     * Set both X and Y positions.
     */
    public CityBuilder position(double x, double y) {
        this.x = x;
        this.y = y;
        return this;
    }

    /**
     * Set the latitude coordinate.
     */
    public CityBuilder latitude(double lat) {
        this.latitude = lat;
        return this;
    }

    /**
     * Set the longitude coordinate.
     */
    public CityBuilder longitude(double lon) {
        this.longitude = lon;
        return this;
    }

    /**
     * Set both latitude and longitude.
     */
    public CityBuilder coordinates(double lat, double lon) {
        this.latitude = lat;
        this.longitude = lon;
        return this;
    }

    /**
     * Build the City object.
     * 
     * @throws IllegalStateException if required fields are missing
     */
    public City build() {
        validate();
        return new City(id, name, x, y, latitude, longitude);
    }

    private void validate() {
        if (id == null || id.isBlank()) {
            throw new IllegalStateException("City ID is required");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalStateException("City name is required");
        }
    }

    /**
     * Create a copy builder from an existing city.
     */
    public static CityBuilder from(City city) {
        return CityBuilder.create()
                .id(city.getId())
                .name(city.getName())
                .position(city.getX(), city.getY())
                .latitude(city.getLatitude() != null ? city.getLatitude() : 0)
                .longitude(city.getLongitude() != null ? city.getLongitude() : 0);
    }
}
