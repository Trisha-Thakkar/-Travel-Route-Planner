package com.example.travelrouteplanner;

/**
 * Separate launcher class to keep JavaFX startup compatible across different
 * packaging/runtime environments.
 */
public final class AppLauncher {
  private AppLauncher() {}

  public static void main(String[] args) {
    TravelRoutePlannerApp.main(args);
  }
}
