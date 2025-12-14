package com.example.travelrouteplanner.persistence;

import com.example.travelrouteplanner.model.TravelGraph;

/**
 * Persistence port for saving/loading a TravelGraph.
 */
public interface GraphPersistence {
  TravelGraph load();
  void save(TravelGraph graph);
}
