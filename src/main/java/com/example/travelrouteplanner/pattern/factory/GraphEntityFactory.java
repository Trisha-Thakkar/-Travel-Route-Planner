package com.example.travelrouteplanner.pattern.factory;

import com.example.travelrouteplanner.model.City;
import com.example.travelrouteplanner.model.Route;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * FACTORY PATTERN: Graph Entity Factory
 * 
 * Centralized creation of City and Route objects.
 * Handles ID generation, validation, and default values.
 * 
 * Demonstrates: Factory Pattern, Encapsulation, DRY Principle
 */
public final class GraphEntityFactory {

    private static final AtomicInteger cityCounter = new AtomicInteger(1);
    private static final AtomicInteger routeCounter = new AtomicInteger(1);

    private GraphEntityFactory() {
        // Private constructor - static factory methods only
    }

    // ========== City Factory Methods ==========

    /**
     * Create a city with auto-generated ID.
     */
    public static City createCity(String name, double x, double y) {
        String id = "CITY-" + cityCounter.getAndIncrement();
        return new City(id, name, x, y);
    }

    /**
     * Create a city with specified ID.
     */
    public static City createCity(String id, String name, double x, double y) {
        return new City(id, name, x, y);
    }

    /**
     * Create a city with coordinates.
     */
    public static City createCityWithCoords(String name, double x, double y, double lat, double lon) {
        String id = "CITY-" + cityCounter.getAndIncrement();
        return new City(id, name, x, y, lat, lon);
    }

    /**
     * Create a city with full specification.
     */
    public static City createCityFull(String id, String name, double x, double y, Double lat, Double lon) {
        return new City(id, name, x, y, lat, lon);
    }

    // ========== Route Factory Methods ==========

    /**
     * Create a directed route.
     */
    public static Route createRoute(String fromId, String toId, double distance) {
        validateDistance(distance);
        return new Route(fromId, toId, distance);
    }

    /**
     * Create a route with auto-calculated distance (requires cities with
     * coordinates).
     */
    public static Route createRouteAutoDistance(City from, City to) {
        if (!from.hasLatLon() || !to.hasLatLon()) {
            throw new IllegalArgumentException("Both cities must have coordinates for auto-distance");
        }

        double distance = haversineKm(
                from.getLatitude(), from.getLongitude(),
                to.getLatitude(), to.getLongitude());

        return new Route(from.getId(), to.getId(), distance);
    }

    // ========== Validation ==========

    private static void validateDistance(double distance) {
        if (distance < 0) {
            throw new IllegalArgumentException("Distance cannot be negative: " + distance);
        }
        if (Double.isNaN(distance) || Double.isInfinite(distance)) {
            throw new IllegalArgumentException("Distance must be a valid number: " + distance);
        }
    }

    /**
     * Haversine formula for distance calculation.
     */
    private static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                        * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return 6371.0 * c;
    }

    /**
     * Reset counters (for testing).
     */
    public static void resetCounters() {
        cityCounter.set(1);
        routeCounter.set(1);
    }
}
