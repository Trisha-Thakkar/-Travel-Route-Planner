package com.example.travelrouteplanner.persistence.sqlite;

import com.example.travelrouteplanner.model.City;
import com.example.travelrouteplanner.model.TravelGraph;
import com.example.travelrouteplanner.persistence.GraphPersistence;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Embedded SQLite persistence.
 */
public final class SQLiteGraphPersistence implements GraphPersistence {
  private final Path dbPath;

  public SQLiteGraphPersistence(Path dbPath) {
    this.dbPath = dbPath;
  }

  private Connection open() throws SQLException {
    Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath.toAbsolutePath());
    SQLiteSchema.ensureSchema(conn);
    return conn;
  }

  @Override
  public TravelGraph load() {
    TravelGraph g = new TravelGraph();

    try (Connection conn = open()) {
      // Cities
      try (PreparedStatement ps = conn.prepareStatement("SELECT id, name, x, y, lat, lon FROM cities")) {
        try (ResultSet rs = ps.executeQuery()) {
          while (rs.next()) {
            Double lat = getNullableDouble(rs, "lat");
            Double lon = getNullableDouble(rs, "lon");

            g.addCity(new City(
                rs.getString("id"),
                rs.getString("name"),
                rs.getDouble("x"),
                rs.getDouble("y"),
                lat,
                lon
            ));
          }
        }
      }

      // Routes
      try (PreparedStatement ps = conn.prepareStatement("SELECT from_id, to_id, distance FROM routes")) {
        try (ResultSet rs = ps.executeQuery()) {
          while (rs.next()) {
            String from = rs.getString("from_id");
            String to = rs.getString("to_id");
            double d = rs.getDouble("distance");
            if (g.getCity(from) != null && g.getCity(to) != null) {
              // Stored as directed; service/UI use bidirectional edges, so we'll add both.
              g.addBidirectionalRoute(from, to, d);
            }
          }
        }
      }

    } catch (SQLException e) {
      throw new RuntimeException("Failed to load graph from SQLite: " + dbPath, e);
    }

    return g;
  }

  @Override
  public void save(TravelGraph graph) {
    try (Connection conn = open()) {
      conn.setAutoCommit(false);

      try (PreparedStatement delRoutes = conn.prepareStatement("DELETE FROM routes");
           PreparedStatement delCities = conn.prepareStatement("DELETE FROM cities")) {
        delRoutes.executeUpdate();
        delCities.executeUpdate();
      }

      try (PreparedStatement insertCity = conn.prepareStatement(
          "INSERT INTO cities(id, name, x, y, lat, lon) VALUES(?, ?, ?, ?, ?, ?)")) {
        for (City c : graph.getCitiesById().values()) {
          insertCity.setString(1, c.getId());
          insertCity.setString(2, c.getName());
          insertCity.setDouble(3, c.getX());
          insertCity.setDouble(4, c.getY());

          if (c.getLatitude() == null) {
            insertCity.setNull(5, java.sql.Types.REAL);
          } else {
            insertCity.setDouble(5, c.getLatitude());
          }

          if (c.getLongitude() == null) {
            insertCity.setNull(6, java.sql.Types.REAL);
          } else {
            insertCity.setDouble(6, c.getLongitude());
          }

          insertCity.addBatch();
        }
        insertCity.executeBatch();
      }

      try (PreparedStatement insertRoute = conn.prepareStatement(
          "INSERT INTO routes(from_id, to_id, distance) VALUES(?, ?, ?)")) {
        for (String fromId : graph.getCityIds()) {
          for (var r : graph.getOutgoingRoutes(fromId)) {
            insertRoute.setString(1, r.getFromId());
            insertRoute.setString(2, r.getToId());
            insertRoute.setDouble(3, r.getDistance());
            insertRoute.addBatch();
          }
        }
        insertRoute.executeBatch();
      }

      conn.commit();
    } catch (SQLException e) {
      throw new RuntimeException("Failed to save graph to SQLite: " + dbPath, e);
    }
  }

  private static Double getNullableDouble(ResultSet rs, String column) throws SQLException {
    Object v = rs.getObject(column);
    if (v == null) {
      return null;
    }
    if (v instanceof Number n) {
      return n.doubleValue();
    }
    try {
      return Double.parseDouble(v.toString());
    } catch (Exception e) {
      return null;
    }
  }
}
