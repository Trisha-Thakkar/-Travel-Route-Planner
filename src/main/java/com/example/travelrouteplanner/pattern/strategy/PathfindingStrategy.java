package com.example.travelrouteplanner.pattern.strategy;

import com.example.travelrouteplanner.model.PathResult;
import com.example.travelrouteplanner.model.TravelGraph;

/**
 * STRATEGY PATTERN: Pathfinding Algorithm Interface
 * 
 * Allows swapping different pathfinding algorithms at runtime.
 * Demonstrates: Encapsulation, Polymorphism, Open/Closed Principle
 */
public interface PathfindingStrategy {

    /**
     * Find the optimal path between two cities.
     *
     * @param graph   The travel graph
     * @param startId Starting city ID
     * @param endId   Ending city ID
     * @return PathResult containing the path and total distance
     */
    PathResult findPath(TravelGraph graph, String startId, String endId);

    /**
     * Get the name of this algorithm for display.
     */
    String getAlgorithmName();

    /**
     * Get the time complexity of this algorithm.
     */
    String getTimeComplexity();
}
