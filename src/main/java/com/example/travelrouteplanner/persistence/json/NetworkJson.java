package com.example.travelrouteplanner.persistence.json;

import com.example.travelrouteplanner.model.City;
import com.example.travelrouteplanner.model.Route;
import com.example.travelrouteplanner.model.TravelGraph;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class NetworkJson {
  List<CityJson> cities;
  List<RouteJson> routes;

  static NetworkJson fromGraph(TravelGraph g) {
    NetworkJson n = new NetworkJson();
    n.cities = new ArrayList<>();
    n.routes = new ArrayList<>();

    for (City c : g.getCitiesById().values()) {
      CityJson cj = new CityJson();
      cj.id = c.getId();
      cj.name = c.getName();
      cj.x = c.getX();
      cj.y = c.getY();
      cj.lat = c.getLatitude();
      cj.lon = c.getLongitude();
      n.cities.add(cj);
    }

    // Avoid duplicating bidirectional edges in export.
    Set<String> seen = new HashSet<>();
    for (String fromId : g.getCityIds()) {
      for (Route r : g.getOutgoingRoutes(fromId)) {
        String key = canonicalEdgeKey(r.getFromId(), r.getToId(), r.getDistance());
        if (seen.contains(key)) {
          continue;
        }

        RouteJson rj = new RouteJson();
        rj.from = r.getFromId();
        rj.to = r.getToId();
        rj.distance = r.getDistance();
        n.routes.add(rj);

        // Mark both directions as seen.
        seen.add(canonicalEdgeKey(r.getFromId(), r.getToId(), r.getDistance()));
        seen.add(canonicalEdgeKey(r.getToId(), r.getFromId(), r.getDistance()));
      }
    }

    return n;
  }

  private static String canonicalEdgeKey(String a, String b, double d) {
    return a + "|" + b + "|" + d;
  }
}

final class CityJson {
  String id;
  String name;
  double x;
  double y;
  Double lat;
  Double lon;
}

final class RouteJson {
  String from;
  String to;
  double distance;
}
