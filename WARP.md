# WARP.md

This file provides guidance to WARP (warp.dev) when working with code in this repository.

## Project overview
This is a **Java 17** + **JavaFX** desktop app that lets users build a travel network graph (cities + routes), compute shortest paths via **Dijkstra (O(E log V))**, and persist/import/export the graph via **SQLite** and **JSON**.

Key entrypoints:
- JavaFX launcher: `src/main/java/com/example/travelrouteplanner/AppLauncher.java` (delegates to `TravelRoutePlannerApp`)
- JavaFX app bootstrap (loads FXML/CSS): `src/main/java/com/example/travelrouteplanner/TravelRoutePlannerApp.java`

## Common commands (Maven)
This repo includes the Maven Wrapper.

Wrapper invocation:
- Windows (PowerShell/cmd): `./mvnw.cmd` (PowerShell may require the `./` prefix)
- macOS/Linux: `./mvnw`

Build:
- `./mvnw -q clean package`
- Skip tests: `./mvnw -q -DskipTests package`

Run the JavaFX app:
- `./mvnw -q javafx:run`

Run tests:
- Unit tests (Surefire): `./mvnw -q test`
- Unit + integration tests (Failsafe, runs `*IT.java`): `./mvnw -q verify`

Run a single test:
- Single unit test class: `./mvnw -q -Dtest=DijkstraTest test`
- Single unit test method: `./mvnw -q -Dtest=DijkstraTest#triangleGraph_avoidsExpensiveDirectEdge test`
- Single integration test class: `./mvnw -q -Dit.test=UaeJsonIntegrationIT verify`

Lint/format:
- No dedicated lint/format plugin is configured in `pom.xml` (no Checkstyle/SpotBugs/PMD). If you add one, document the command here.

## High-level architecture (strict MVC)
The code is intentionally layered; preserve these boundaries (also described in `docs/DEVELOPER_GUIDE.md`).

### Model (domain)
Location: `src/main/java/com/example/travelrouteplanner/model`
- `TravelGraph` is the in-memory adjacency-list graph:
  - `citiesById: Map<String, City>`
  - `adjacency: Map<String, List<Route>>`
  - `shortestPath(startId, endId)` implements Dijkstra and returns `PathResult`.
- `City` contains `id`, `name`, plus `x/y` coordinates (used for visualization layout and persisted).
- `Route` is a directed edge; UI/service typically add routes bidirectionally.
- `PathResult` is the output DTO for path queries (found flag, city list, total distance).

### Service layer (application API for UI)
Location: `src/main/java/com/example/travelrouteplanner/service`
- `GraphService` is the primary API the UI calls.
  - Owns a single `TravelGraph` instance and delegates graph operations to it.
  - Owns import/export/load/save operations by calling the persistence adapters.
  - Generates city IDs from names via a slugging strategy (and ensures uniqueness).

### Persistence (ports/adapters)
Location: `src/main/java/com/example/travelrouteplanner/persistence`
- Port: `GraphPersistence` with a small surface area: `load()` and `save(TravelGraph)`.
- Adapters:
  - JSON: `persistence/json/JsonGraphPersistence` (Gson). Uses `NetworkJson` as a DTO.
  - SQLite: `persistence/sqlite/SQLiteGraphPersistence` with schema initialization in `SQLiteSchema`.

Notes:
- The UI should not read/write storage directly; it should call `GraphService`, which calls a `GraphPersistence` implementation.
- SQLite default file path is `data/travel-graph.db` (created on first Save).

### UI (JavaFX)
Location: `src/main/java/com/example/travelrouteplanner/ui`
- Layout: `src/main/resources/com/example/travelrouteplanner/ui/view/MainView.fxml`
- Controller: `ui/controller/MainController`
  - Wires button actions (import/export JSON, load/save SQLite, add city/route, compute shortest path).
  - Delegates all graph operations to `GraphService`.
- Rendering/interaction: `ui/view/GraphCanvas`
  - Renders nodes/edges and provides hit/drag interactions.
  - Dragging nodes mutates the underlying `City.x/y` and updates drawn edges.

### Tests
Location: `src/test/java/com/example/travelrouteplanner`
- Unit tests: `unit/DijkstraTest` (tests `TravelGraph.shortestPath`).
- Integration tests: `it/UaeJsonIntegrationIT` (loads `src/test/resources/data/uae_network.json` via `JsonGraphPersistence` and checks a known shortest path).

## Repo docs worth referencing
- `README.md` (build/run/test commands, persistence notes)
- `docs/DEVELOPER_GUIDE.md` (layering rules + extension guidance)
- `docs/uml.puml` (UML overview of model/service/persistence relationships)
