package com.example.travelrouteplanner.pattern.strategy;

import com.example.travelrouteplanner.model.City;
import com.example.travelrouteplanner.model.PathResult;
import com.example.travelrouteplanner.model.Route;
import com.example.travelrouteplanner.model.TravelGraph;

import java.util.*;

/**
 * STRATEGY PATTERN: Dijkstra's Algorithm Implementation
 * 
 * Classic shortest path algorithm using a priority queue.
 * Time Complexity: O(E log V) where E = edges, V = vertices
 * 
 * Demonstrates: Strategy Pattern, Encapsulation, Single Responsibility
 * Principle
 */
public class DijkstraStrategy implements PathfindingStrategy {

    @Override
    public PathResult findPath(TravelGraph graph, String startId, String endId) {
        Objects.requireNonNull(graph, "graph");
        Objects.requireNonNull(startId, "startId");
        Objects.requireNonNull(endId, "endId");

        if (graph.getCity(startId) == null || graph.getCity(endId) == null) {
            return PathResult.notFound();
        }

        if (startId.equals(endId)) {
            return PathResult.found(List.of(graph.getCity(startId)), 0.0);
        }

        Map<String, Double> dist = new HashMap<>();
        Map<String, String> prev = new HashMap<>();

        for (String id : graph.getCityIds()) {
            dist.put(id, Double.POSITIVE_INFINITY);
        }
        dist.put(startId, 0.0);

        PriorityQueue<NodeDistance> pq = new PriorityQueue<>();
        pq.add(new NodeDistance(startId, 0.0));

        Set<String> settled = new HashSet<>();

        while (!pq.isEmpty()) {
            NodeDistance cur = pq.poll();

            if (cur.distance() > dist.get(cur.cityId()))
                continue;
            if (settled.contains(cur.cityId()))
                continue;

            settled.add(cur.cityId());

            if (cur.cityId().equals(endId))
                break;

            for (Route e : graph.getOutgoingRoutes(cur.cityId())) {
                double alt = dist.get(cur.cityId()) + e.getDistance();
                if (alt < dist.get(e.getToId())) {
                    dist.put(e.getToId(), alt);
                    prev.put(e.getToId(), cur.cityId());
                    pq.add(new NodeDistance(e.getToId(), alt));
                }
            }
        }

        if (!prev.containsKey(endId)) {
            return PathResult.notFound();
        }

        // Reconstruct path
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

        return PathResult.found(path, dist.get(endId));
    }

    @Override
    public String getAlgorithmName() {
        return "Dijkstra's Algorithm";
    }

    @Override
    public String getTimeComplexity() {
        return "O(E log V)";
    }

    /**
     * Internal record for priority queue entries.
     */
    private record NodeDistance(String cityId, double distance) implements Comparable<NodeDistance> {
        @Override
        public int compareTo(NodeDistance other) {
            return Double.compare(this.distance, other.distance);
        }
    }
}
