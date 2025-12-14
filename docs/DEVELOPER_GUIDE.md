# Developer Guide

## Architecture (strict MVC)
- **Model**: `City`, `Route`, `TravelGraph`, `PathResult`
- **Service/Controller layer**: `GraphService`
- **Persistence**: JSON (`JsonGraphPersistence`) and SQLite (`SQLiteGraphPersistence`)
- **View**: JavaFX (FXML + Controller + CSS)

The UI controller (`MainController`) should never implement graph algorithms or read/write storage directly; it calls `GraphService` and persistence adapters.

## Adding a new persistence backend
1. Create a new adapter in `com.example.travelrouteplanner.persistence.*`.
2. Keep a small, focused surface area: `load()` and `save(TravelGraph)`.
3. If you need extra capabilities (e.g., versioning), add a new port interface rather than bloating the existing one.

## Adding new graph algorithms
- Put algorithms inside `TravelGraph` (or a new `GraphAlgorithms` class in the model package).
- Keep methods deterministic and unit-testable (no JavaFX / UI dependencies).
- Add unit tests under `src/test/java/.../unit`.

## UI tips
- `GraphCanvas` is responsible for rendering and hit/drag interactions.
- Keep FXML purely as layout; logic lives in the controller.
- Maintain accessibility: labels for fields, sensible focus order, and avoid relying only on color.
