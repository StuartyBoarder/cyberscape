# cyberscape

A JavaFX application that generates, colours and renders fractal landscapes using the diamond-square algorithm. Landscapes persist to disk as JSON via Jackson records.

## Architecture

The code follows a Model-View-Controller split:

- **Model** — `World` generates the landscape height map and its per-vertex base
  colours, with no dependency on JavaFX. `LandscapeData`, `LandscapeType`,
  `Terrain`/`DiamondSquareFractalGrid` sit beside it.
- **View** — `CyberScape` builds the window, menu, sidebar and scene area as a JavaFX
  scene graph themed by `app.css`; `SceneView` renders a `World` with the JavaFX 3D
  stack (a `SubScene` containing a `TriangleMesh` lit by ambient and directional
  lights) and owns the orbit/pan/zoom camera. Before it is coloured the terrain is a
  wireframe. Views never touch the model directly; they expose operations such as
  `showScene`, `showWelcome`, `colour` and `pan` for the controller to call.
- **Controller** — `CyberScapeController` handles every action and updates the view. It
  drives generation incrementally: after `World.beginLandscape`, the controller can step
  generation with `World.generateNextLevel()` / `CyberScape.updateTerrain()` (either
  manually via a Step button or automatically via an `AnimationTimer`). A small
  generation overlay lets the user play/pause and step through levels. It holds the
  session state (whether a landscape exists) and reads control values through the view.

## Logging

The application logs through SLF4J with Logback as the backend. A console
appender writes to standard output; configuration lives in
`src/main/resources/logback.xml`.

## Build and run

```sh
./gradlew run
```

The build pulls the platform-specific JavaFX artifacts (selected from the host OS and
architecture) and the `run` task places them on the module path, so the application
starts cleanly. `Launcher` is the entry point: a non-`Application` class that calls
`Application.launch`, which lets packaged distributions launch JavaFX from the classpath.

## Test

```sh
./gradlew test
```

Code coverage is measured with JaCoCo. `./gradlew jacocoTestReport` writes an HTML
report to `build/reports/jacoco/test/html/index.html` and an XML report used by the
CI pipeline for merge request annotations. `./gradlew jacocoCoverageSummary` prints the
line coverage percentage that GitLab shows in the merge request widget.

## Future work

### Editing the terrain during generation

Generation can now be paused and stepped, so the next step is to let the user edit the
grid between levels. That is feasible because each level only reads the previously
generated coarser lattice and never overwrites written points, so an edited point
propagates into all finer levels. It would need a `Terrain` setter writing a raw grid
cell (plus a `recomputeMinMax` call) and a view hit-test mapped to a lattice index via
`terrain.currentStep()`. Caveats:

- **Persistence**: `World.saveLandscape` stores only `LandscapeData` and regenerates from
  the seed, so hand-edited terrain would not survive save/load without persisting the grid.
- **Global rescale**: `recomputeMinMax` normalises altitude at read time, so one extreme
  edit re-scales and re-colours the whole terrain.
- **Forward-only**: editing a point after finer points were derived from it will not update
  those points. Re-sculpting them needs a rewind, which requires checkpointing the single
  sequential `Random` stream or deriving per-level randomness from the seed.

### Lighting and shadows

Lighting is handled by JavaFX 3D lights: an `AmbientLight` plus a `DirectionalLight`
whose direction is derived from the hour of day. JavaFX 3D has no shadow mapping, so
the terrain has no cast shadows. A future enhancement could render a shadow map with a
depth pass or bake the shadows into the diffuse texture once more.
