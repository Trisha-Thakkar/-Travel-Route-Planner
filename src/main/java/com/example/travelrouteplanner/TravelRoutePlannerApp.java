package com.example.travelrouteplanner;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Main JavaFX application (View bootstrap).
 */
public final class TravelRoutePlannerApp extends Application {

  @Override
  public void start(Stage stage) throws Exception {
    FXMLLoader loader = new FXMLLoader(getClass().getResource(
        "/com/example/travelrouteplanner/ui/view/MainView.fxml"));
    Parent root = loader.load();

    Scene scene = new Scene(root, 1200, 720);
    scene.getStylesheets().add(getClass().getResource(
        "/com/example/travelrouteplanner/ui/css/theme.css").toExternalForm());

    stage.setTitle("Travel Route Planner");
    stage.setScene(scene);
    stage.show();
  }

  public static void main(String[] args) {
    launch(args);
  }
}
