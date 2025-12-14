package com.example.travelrouteplanner.pattern.observer;

import com.example.travelrouteplanner.model.City;
import com.example.travelrouteplanner.model.Route;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * OBSERVER PATTERN: Observable Graph Subject
 * 
 * Manages subscribers and notifies them of graph changes.
 * Thread-safe implementation using CopyOnWriteArrayList.
 * 
 * Demonstrates: Observer Pattern, Thread Safety, Single Responsibility
 */
public class GraphSubject {

    private final List<GraphObserver> observers = new CopyOnWriteArrayList<>();

    /**
     * Register an observer to receive graph events.
     * 
     * @param observer The observer to add
     */
    public void addObserver(GraphObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    /**
     * Unregister an observer.
     * 
     * @param observer The observer to remove
     */
    public void removeObserver(GraphObserver observer) {
        observers.remove(observer);
    }

    /**
     * Get the count of registered observers.
     */
    public int getObserverCount() {
        return observers.size();
    }

    // ========== Notification Methods ==========

    public void notifyCityAdded(City city) {
        for (GraphObserver obs : observers) {
            obs.onCityAdded(city);
        }
    }

    public void notifyCityRemoved(City city) {
        for (GraphObserver obs : observers) {
            obs.onCityRemoved(city);
        }
    }

    public void notifyRouteAdded(Route route) {
        for (GraphObserver obs : observers) {
            obs.onRouteAdded(route);
        }
    }

    public void notifyRouteRemoved(Route route) {
        for (GraphObserver obs : observers) {
            obs.onRouteRemoved(route);
        }
    }

    public void notifyGraphCleared() {
        for (GraphObserver obs : observers) {
            obs.onGraphCleared();
        }
    }

    public void notifyGraphLoaded() {
        for (GraphObserver obs : observers) {
            obs.onGraphLoaded();
        }
    }
}
