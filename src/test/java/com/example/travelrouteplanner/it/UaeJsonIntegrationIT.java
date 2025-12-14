package com.example.travelrouteplanner.it;

import com.example.travelrouteplanner.model.City;
import com.example.travelrouteplanner.model.PathResult;
import com.example.travelrouteplanner.persistence.json.JsonGraphPersistence;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public final class UaeJsonIntegrationIT {

  @Test
  void loadsUaeSampleAndComputesKnownShortestPath() throws Exception {
    Path tmp = copyResourceToTemp("/data/uae_network.json");

    var g = new JsonGraphPersistence(tmp).load();

    PathResult r = g.shortestPath("AUH", "FUJ");
    assertTrue(r.isFound());

    // Expected: AUH -> DXB -> SHJ -> FUJ (140 + 25 + 110 = 275)
    assertEquals(List.of("AUH", "DXB", "SHJ", "FUJ"), r.getPath().stream().map(City::getId).toList());
    assertEquals(275.0, r.getTotalDistance(), 1e-9);
  }

  private static Path copyResourceToTemp(String resourcePath) throws Exception {
    try (InputStream in = UaeJsonIntegrationIT.class.getResourceAsStream(resourcePath)) {
      assertNotNull(in, "Missing test resource: " + resourcePath);
      Path tmp = Files.createTempFile("uae_network", ".json");
      Files.copy(in, tmp, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
      tmp.toFile().deleteOnExit();
      return tmp;
    }
  }
}
