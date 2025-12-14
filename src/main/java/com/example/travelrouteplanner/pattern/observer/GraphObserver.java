package com.example.travelrouteplanner.pattern.observer;

import com.example.travelrouteplanner.model.City;
import com.example.travelrouteplanner.model.Route;

/**
 * OBSERVER PATTERN: Graph Event Listener Interface
 * 
 * Allows components to subscribe to graph changes.
 * Demonstrates: Observer Pattern, Loose Coupling, Interface Segregation
 */
public interface GraphObserver {

    /**
     * Called when a city is added to the graph.
     */
    default void onCityAdded(City city) {
    }

    /**
     * Called when a city is removed from the graph.
     */
    default void onCityRemoved(City city) {
    }

    /**
     * Called when a route is added to the graph.
     */
    default void onRouteAdded(Route route) {
    }

    /**
     * Called when a route is removed from the graph.
     */
    default void onRouteRemoved(Route route) {
    }

    /**
     * Called when the entire graph is cleared.
     */
    default void onGraphCleared() {
    }

    /**
     * Called when the graph is fully loaded/replaced.
     */
    default void onGraphLoaded() {
    }
}
