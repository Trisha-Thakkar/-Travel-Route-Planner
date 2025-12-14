package com.example.travelrouteplanner.pattern.strategy;

import com.example.travelrouteplanner.model.City;
import com.example.travelrouteplanner.model.PathResult;
import com.example.travelrouteplanner.model.Route;
import com.example.travelrouteplanner.model.TravelGraph;

import java.util.*;

/**
 * STRATEGY PATTERN: A* (A-Star) Algorithm Implementation
 * 
 * Optimized shortest path using heuristic (Haversine distance).
 * Faster than Dijkstra for geographic data with coordinates.
 * 
 * Demonstrates: Strategy Pattern, Polymorphism, Liskov Substitution Principle
 */
public class AStarStrategy implements PathfindingStrategy {

    @Override
    public PathResult findPath(TravelGraph graph, String startId, String endId) {
        Objects.requireNonNull(graph, "graph");
        Objects.requireNonNull(startId, "startId");
        Objects.requireNonNull(endId, "endId");

        City startCity = graph.getCity(startId);
        City endCity = graph.getCity(endId);

        if (startCity == null || endCity == null) {
            return PathResult.notFound();
        }

        if (startId.equals(endId)) {
            return PathResult.found(List.of(startCity), 0.0);
        }

        // Check if we can use A* (need coordinates)
        if (!endCity.hasLatLon()) {
            // Fall back to Dijkstra behavior (heuristic = 0)
            return findPathWithoutHeuristic(graph, startId, endId);
        }

        Map<String, Double> gScore = new HashMap<>();
        Map<String, Double> fScore = new HashMap<>();
        Map<String, String> prev = new HashMap<>();

        for (String id : graph.getCityIds()) {
            gScore.put(id, Double.POSITIVE_INFINITY);
            fScore.put(id, Double.POSITIVE_INFINITY);
        }

        gScore.put(startId, 0.0);
        fScore.put(startId, heuristic(startCity, endCity));

        PriorityQueue<NodeScore> openSet = new PriorityQueue<>();
        openSet.add(new NodeScore(startId, fScore.get(startId)));

        Set<String> closedSet = new HashSet<>();

        while (!openSet.isEmpty()) {
            NodeScore current = openSet.poll();

            if (current.cityId().equals(endId)) {
                return reconstructPath(graph, prev, endId, gScore.get(endId));
            }

            if (closedSet.contains(current.cityId()))
                continue;
            closedSet.add(current.cityId());

            for (Route edge : graph.getOutgoingRoutes(current.cityId())) {
                if (closedSet.contains(edge.getToId()))
                    continue;

                double tentativeG = gScore.get(current.cityId()) + edge.getDistance();

                if (tentativeG < gScore.get(edge.getToId())) {
                    prev.put(edge.getToId(), current.cityId());
                    gScore.put(edge.getToId(), tentativeG);

                    City neighbor = graph.getCity(edge.getToId());
                    double h = neighbor != null && neighbor.hasLatLon()
                            ? heuristic(neighbor, endCity)
                            : 0.0;
                    fScore.put(edge.getToId(), tentativeG + h);

                    openSet.add(new NodeScore(edge.getToId(), fScore.get(edge.getToId())));
                }
            }
        }

        return PathResult.notFound();
    }

    /**
     * Heuristic function: Haversine distance (straight-line).
     */
    private double heuristic(City from, City to) {
        if (!from.hasLatLon() || !to.hasLatLon())
            return 0.0;

        double lat1 = Math.toRadians(from.getLatitude());
        double lat2 = Math.toRadians(to.getLatitude());
        double dLat = lat2 - lat1;
        double dLon = Math.toRadians(to.getLongitude() - from.getLongitude());

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return 6371.0 * c; // Earth radius in km
    }

    private PathResult findPathWithoutHeuristic(TravelGraph graph, String startId, String endId) {
        // Delegate to Dijkstra when no heuristic available
        return new DijkstraStrategy().findPath(graph, startId, endId);
    }

    private PathResult reconstructPath(TravelGraph graph, Map<String, String> prev, String endId, double totalDist) {
        ArrayDeque<String> stack = new ArrayDeque<>();
        String cur = endId;
        stack.push(cur);
        while (prev.containsKey(cur)) {
            cur = prev.get(cur);
            stack.push(cur);
        }

        List<City> path = new ArrayList<>();
        while (!stack.isEmpty()) {
            path.add(graph.getCity(stack.pop()));
        }

        return PathResult.found(path, totalDist);
    }

    @Override
    public String getAlgorithmName() {
        return "A* (A-Star) Algorithm";
    }

    @Override
    public String getTimeComplexity() {
        return "O(E log V) with heuristic optimization";
    }

    private record NodeScore(String cityId, double fScore) implements Comparable<NodeScore> {
        @Override
        public int compareTo(NodeScore other) {
            return Double.compare(this.fScore, other.fScore);
        }
    }
}
