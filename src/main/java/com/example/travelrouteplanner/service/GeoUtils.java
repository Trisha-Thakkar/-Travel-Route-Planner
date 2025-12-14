package com.example.travelrouteplanner.service;

/**
 * Small geographic utilities.
 */
public final class GeoUtils {
  private GeoUtils() {}

  // Mean Earth radius in kilometers.
  private static final double EARTH_RADIUS_KM = 6371.0088;

  public static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
    double dLat = Math.toRadians(lat2 - lat1);
    double dLon = Math.toRadians(lon2 - lon1);

    double a = Math.pow(Math.sin(dLat / 2.0), 2)
        + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
        * Math.pow(Math.sin(dLon / 2.0), 2);

    double c = 2.0 * Math.asin(Math.sqrt(a));
    return EARTH_RADIUS_KM * c;
  }
}
