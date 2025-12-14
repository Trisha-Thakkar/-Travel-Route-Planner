package com.example.travelrouteplanner.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Minimal geocoder backed by OpenStreetMap Nominatim.
 */
public final class GeocodingService {
  private final HttpClient http = HttpClient.newBuilder()
      .connectTimeout(Duration.ofSeconds(10))
      .build();

  private final Gson gson = new Gson();

  public record LatLon(double lat, double lon) {}

  public LatLon geocodeFirst(String query) {
    try {
      String q = URLEncoder.encode(query, StandardCharsets.UTF_8);
      // Nominatim search endpoint: JSON array.
      URI uri = URI.create("https://nominatim.openstreetmap.org/search?format=json&limit=1&q=" + q);

      HttpRequest req = HttpRequest.newBuilder(uri)
          // Nominatim requires a valid User-Agent.
          .header("User-Agent", "travel-route-planner/1.0 (JavaFX)")
          .timeout(Duration.ofSeconds(20))
          .GET()
          .build();

      HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
      if (resp.statusCode() != 200) {
        return null;
      }

      JsonArray arr = gson.fromJson(resp.body(), JsonArray.class);
      if (arr == null || arr.isEmpty()) {
        return null;
      }

      JsonObject first = arr.get(0).getAsJsonObject();
      if (first == null || !first.has("lat") || !first.has("lon")) {
        return null;
      }

      double lat = Double.parseDouble(first.get("lat").getAsString());
      double lon = Double.parseDouble(first.get("lon").getAsString());
      return new LatLon(lat, lon);
    } catch (Exception e) {
      return null;
    }
  }
}
