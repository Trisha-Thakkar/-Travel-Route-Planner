package com.example.travelrouteplanner.unit;

import com.example.travelrouteplanner.model.City;
import com.example.travelrouteplanner.model.PathResult;
import com.example.travelrouteplanner.model.TravelGraph;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public final class DijkstraTest {

  @Test
  void lineGraph_findsShortestPath() {
    TravelGraph g = new TravelGraph();
    g.addCity(new City("A", "A", 0, 0));
    g.addCity(new City("B", "B", 0, 0));
    g.addCity(new City("C", "C", 0, 0));

    g.addBidirectionalRoute("A", "B", 1.0);
    g.addBidirectionalRoute("B", "C", 2.0);

    PathResult r = g.shortestPath("A", "C");
    assertTrue(r.isFound());
    assertEquals(3.0, r.getTotalDistance(), 1e-9);
    assertEquals(List.of("A", "B", "C"), r.getPath().stream().map(City::getId).toList());
  }

  @Test
  void triangleGraph_avoidsExpensiveDirectEdge() {
    TravelGraph g = new TravelGraph();
    g.addCity(new City("A", "A", 0, 0));
    g.addCity(new City("B", "B", 0, 0));
    g.addCity(new City("C", "C", 0, 0));

    g.addBidirectionalRoute("A", "B", 1.0);
    g.addBidirectionalRoute("B", "C", 1.0);
    g.addBidirectionalRoute("A", "C", 5.0);

    PathResult r = g.shortestPath("A", "C");
    assertTrue(r.isFound());
    assertEquals(2.0, r.getTotalDistance(), 1e-9);
    assertEquals(List.of("A", "B", "C"), r.getPath().stream().map(City::getId).toList());
  }

  @Test
  void disconnectedGraph_returnsNotFound() {
    TravelGraph g = new TravelGraph();
    g.addCity(new City("A", "A", 0, 0));
    g.addCity(new City("B", "B", 0, 0));
    g.addCity(new City("C", "C", 0, 0));

    g.addBidirectionalRoute("A", "B", 1.0);

    PathResult r = g.shortestPath("A", "C");
    assertFalse(r.isFound());
    assertTrue(Double.isInfinite(r.getTotalDistance()));
    assertEquals(List.of(), r.getPath());
  }

  @Test
  void startEqualsEnd_returnsZeroDistance() {
    TravelGraph g = new TravelGraph();
    g.addCity(new City("A", "A", 0, 0));

    PathResult r = g.shortestPath("A", "A");
    assertTrue(r.isFound());
    assertEquals(0.0, r.getTotalDistance(), 1e-9);
    assertEquals(List.of("A"), r.getPath().stream().map(City::getId).toList());
  }
}
