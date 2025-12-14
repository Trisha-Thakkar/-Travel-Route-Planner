package com.example.travelrouteplanner.persistence.json;

import com.example.travelrouteplanner.model.City;
import com.example.travelrouteplanner.model.TravelGraph;
import com.example.travelrouteplanner.persistence.GraphPersistence;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * JSON persistence (import/export) using Gson.
 *
 * Schema:
 * { "cities": [{"id":"DXB","name":"Dubai","x":0,"y":0}], "routes": [{"from":"DXB","to":"AUH","distance":140.0}] }
 */
public final class JsonGraphPersistence implements GraphPersistence {
  private final Path jsonPath;
  private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

  public JsonGraphPersistence(Path jsonPath) {
    this.jsonPath = jsonPath;
  }

  @Override
  public TravelGraph load() {
    try (BufferedReader br = Files.newBufferedReader(jsonPath, StandardCharsets.UTF_8)) {
      NetworkJson network = gson.fromJson(br, NetworkJson.class);
      TravelGraph g = new TravelGraph();

      if (network != null && network.cities != null) {
        for (CityJson c : network.cities) {
          g.addCity(new City(c.id, c.name, c.x, c.y, c.lat, c.lon));
        }
      }
      if (network != null && network.routes != null) {
        for (RouteJson r : network.routes) {
          if (g.getCity(r.from) != null && g.getCity(r.to) != null) {
            g.addBidirectionalRoute(r.from, r.to, r.distance);
          }
        }
      }

      return g;
    } catch (IOException e) {
      throw new RuntimeException("Failed to load JSON: " + jsonPath, e);
    }
  }

  @Override
  public void save(TravelGraph graph) {
    NetworkJson network = NetworkJson.fromGraph(graph);

    try {
      Files.createDirectories(jsonPath.toAbsolutePath().getParent());
    } catch (IOException e) {
      throw new RuntimeException("Failed to create directories for: " + jsonPath, e);
    }

    try (BufferedWriter bw = Files.newBufferedWriter(jsonPath, StandardCharsets.UTF_8)) {
      gson.toJson(network, bw);
    } catch (IOException e) {
      throw new RuntimeException("Failed to save JSON: " + jsonPath, e);
    }
  }
}
