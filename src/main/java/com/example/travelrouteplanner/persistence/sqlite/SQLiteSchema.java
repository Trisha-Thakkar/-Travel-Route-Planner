package com.example.travelrouteplanner.persistence.sqlite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Centralized schema initialization for the embedded SQLite database.
 */
public final class SQLiteSchema {
  private SQLiteSchema() {}

  public static void ensureSchema(Connection conn) throws SQLException {
    try (Statement st = conn.createStatement()) {
      st.executeUpdate("CREATE TABLE IF NOT EXISTS cities (" +
          "id TEXT PRIMARY KEY, " +
          "name TEXT NOT NULL, " +
          "x REAL NOT NULL, " +
          "y REAL NOT NULL, " +
          "lat REAL NULL, " +
          "lon REAL NULL" +
          ")");

      // Backward compatibility: older DBs may not have lat/lon.
      ensureColumnExists(conn, "cities", "lat", "REAL");
      ensureColumnExists(conn, "cities", "lon", "REAL");

      st.executeUpdate("CREATE TABLE IF NOT EXISTS routes (" +
          "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
          "from_id TEXT NOT NULL, " +
          "to_id TEXT NOT NULL, " +
          "distance REAL NOT NULL, " +
          "FOREIGN KEY(from_id) REFERENCES cities(id), " +
          "FOREIGN KEY(to_id) REFERENCES cities(id)" +
          ")");

      st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_routes_from ON routes(from_id)");
      st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_routes_to ON routes(to_id)");
    }
  }

  private static void ensureColumnExists(Connection conn, String table, String column, String type) throws SQLException {
    if (columnExists(conn, table, column)) {
      return;
    }

    try (Statement st = conn.createStatement()) {
      st.executeUpdate("ALTER TABLE " + table + " ADD COLUMN " + column + " " + type + " NULL");
    }
  }

  private static boolean columnExists(Connection conn, String table, String column) throws SQLException {
    try (PreparedStatement ps = conn.prepareStatement("PRAGMA table_info(" + table + ")")) {
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          String name = rs.getString("name");
          if (column.equalsIgnoreCase(name)) {
            return true;
          }
        }
      }
    }
    return false;
  }
}
