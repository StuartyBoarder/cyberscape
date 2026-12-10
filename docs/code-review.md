# Code review — 3 November 2026

Scope: `src/main/kotlin` and `src/test/kotlin` on branch `test/ext-tests`
(head `ecdc32a`), covering the three new test files as well as the
surrounding production code.

Overall the model/view separation is clear, validation is centralised in
`LandscapeData`, and the test suite uses JUnit 5 with Kotest assertions
consistently. The findings below are ordered by impact.

## High priority

### 1. Generation blocks the JavaFX application thread

**Where:** `CyberScapeController.kt:18-20`, `:65-78`, `:136-152`

The controller's KDoc claims it "runs the generation pipeline off the
JavaFX application thread", but `generate()` calls `World.complete()` and
`World.begun(...).generateNextLevel()` directly on the FX thread.
`open()` likewise runs `World.fromFile()` on the FX thread.

At `lod = 9` a world is ~263k vertices plus ~263k colours; the dialog
allows `lod = 10`, which is ~1M each. The window will freeze while the
world is built.

**Suggested fix:** run generation and file loading in a
`javafx.concurrent.Task<World>` on an executor and update the view from
`setOnSucceeded`, with an error alert in `setOnFailed`.

```kotlin
val task = Task<World>() {
    override fun call() = World.complete(data)
}
task.setOnSucceeded { world = task.value; view.showScene(task.value) }
executor.execute(task)
```

### 2. `FormExtTest` will probably fail on the Linux CI runner

**Where:** `src/test/kotlin/com/sw/cyberscape/ext/FormExtTest.kt`,
`.gitlab-ci.yml`

`FormExtTest` calls `Platform.startup {}` in `@BeforeAll`. The CI image is
`amazoncorretto` with no display and `./gradlew build` runs the tests, so
the JavaFX Linux toolkit cannot initialise there. The test passes locally
on macOS but is not headless-safe.

**Suggested fix:** pick one of:

- run the test job under `xvfb-run` after installing
  `xorg-x11-server-Xvfb`;
- tag JavaFX tests with `@Tag("ui")`, exclude them from the default
  `test` task, and run them separately with a display;
- use Monocle headless if a build compatible with JavaFX 28-ea exists.

The `Screen.updateAdapterOrdinals` NPE seen locally is another sign the
toolkit is unhappy inside a test JVM.

### 3. `DoubleGrid` min/max go stale when a cell is overwritten

**Where:** `src/main/kotlin/com/sw/cyberscape/model/grid/DoubleGrid.kt:23-34`

`set` only widens the tracked range:

```kotlin
if (value < min) min = value
if (value > max) max = value
```

Overwriting the current minimum with a larger value leaves `min` too low,
so `HeightmapSampler` normalises against the wrong range. Generation
currently writes each cell once, but the class is public and mutable, and
the README's planned terrain editing depends on overwriting cells.

**Suggested fix:** recompute when the overwritten cell was the current
minimum or maximum, or explicitly reject overwrites. Add a test for
"shrinks the tracked range when the extreme is overwritten".

### 4. No cross-field validation for sea and snow

**Where:** `LandscapeData.kt:21-27`, `ColorSampler.kt:13-16`

Each field is validated independently, but `ColorSampler` assumes
`sea + SAND_BAND < snow - ROCK_BAND`. The dialogs let the user set snow
below sea and produce nonsensical colour bands with no error.

**Suggested fix:** add `require(sea < snow) { "sea must be below snow" }`
to `LandscapeData.init`, possibly with a margin for the blend bands. Add
tests for `sea == snow` and `sea > snow`.

## Medium priority

### 5. `Settings` I/O is global, silent and hard to test

**Where:** `Settings.kt:61-80`

- `SETTINGS_FILE` is always `settings.json` relative to the process
  working directory, so settings depend on where the app is launched.
- `readSettings` uses `runCatching`, which catches every `Throwable`
  (including `OutOfMemoryError`), and silently falls back to defaults
  without logging.

**Suggested fix:** inject the path (`readSettings(file: File = ...)`, or a
small `SettingsStore`), log failures at warn level, and catch only
`IOException` and `SerializationException`.

### 6. `ColorSampler` repeats work per pixel

**Where:** `ColorSampler.kt:5-14`

`sandLine` and `rockLine` are recomputed on every `colorAt` call, and
`World.buildColors` creates a new sampler for every level. The
`landscapeData` field is a `var` but never mutated.

**Suggested fix:** make the field a `val` and compute both lines once in
`init` (or in the constructor).

### 7. `HeightmapSampler` wraps a pure function in an object

**Status:** Fixed on 16 November 2026. `sampleAltitude` is now a top-level
extension in `HeightmapExt.kt`, the unused import is gone, and the
one-nanometre sentinel was removed: the function clamps to `sea` and
`ColorSampler` treats `altitude <= sea` as water. `HeightmapExtTest`
covers the normalisation and clamping behaviour.

**Where:** `HeightmapExt.kt` (previously `HeightmapSampler.kt:3`,
`:11-21`)

`sampleAltitude` is stateless, so the member extension forced callers
into `with(HeightmapSampler)`, including the tests. The file also carried
an unused `KotlinLogging` import.

**Suggested fix:** make it a top-level extension:

```kotlin
fun DoubleGrid.sampleAltitude(x: Int, y: Int, sea: Double): Double
```

The former `sea - 0.000000001` sentinel existed only so `ColorSampler`'s
`altitude < sea` check recognised water. That was hidden coupling between
two model classes. The fix returns `sea` and uses `<=` in
`ColorSampler`.

### 8. `World.complete` rebuilds intermediate geometry

**Where:** `World.kt:45-49`, `:85-88`

`complete` loops `generateNextLevel()`, and every step calls `refresh()`,
which rebuilds the vertex and colour grids. For `lod = 9` this is roughly
33% extra allocation over building only the final grid.

**Suggested fix:** generate the terrain to completion first, then
construct `World` once:

```kotlin
fun complete(data: LandscapeData): World {
    val terrain = DiamondSquareFractalGrid(data)
    while (!terrain.isComplete) terrain.generateNextLevel()
    return World(terrain)
}
```

Also lower the "Filling in vertices"/"Filling in colors" logs at `:56`
and `:67` from `info` to `debug`; they currently fire twice per level.

### 9. README does not match the code

**Where:** `README.md:3`, `:10-23`, `:64`

- Says landscapes persist "via Jackson records"; the code uses
  kotlinx.serialization.
- References `LandscapeType`, `World.beginLandscape`,
  `World.saveLandscape` and `CyberScape.colour`; actual names are
  `LandscapeData`, `World.begun`, `World.saveTo` and `CyberScape.color`.
- Calls the top ribbon a "sidebar".
- Says views never touch the model, while `showScene` and `SceneView`
  accept a `World`.

## Low priority

- **Duplicate grids:** `Point3DGrid` and `RGBGrid` are identical apart
  from the element type (`Point3DGrid.kt:5-41`, `RGBGrid.kt:5-42`). A
  generic `Grid<T>` would remove ~30 lines and keep bounds messages
  consistent.
- **Seed field duplication:** the same digit-only `TextFormatter` regex is
  built in `CyberScape.kt:67-74` and `CreateLandscapeDialog.kt:26-34`,
  and `"\\d*".toRegex()` compiles on every keystroke. Extract a shared
  `seedField()` helper and one `Regex`.
- **Controller reaches into the view:** `view.sceneView.pan/zoom/orbit`
  and `view.sceneView.colored = false`
  (`CyberScapeController.kt:139`, `:231-247`) bypass the `CyberScape` API
  described in the README. Expose those operations on the view.
- **Missing save extension:** `save()` does not append `.landscape`
  (`CyberScapeController.kt:86-89`), while the open dialog filters on
  `*.landscape`, so a file saved as `foo` will not appear in it.
- **Camera allocations:** `SceneView.updateCamera` creates new `Rotate`
  objects on every pan/zoom/orbit (`SceneView.kt:256-262`). Cache the
  pitch and yaw rotations and update `angle`.
- **Scene graph built before `start`:** `CyberScape` constructs menus,
  buttons, `SceneView` and `SunIndicator` in field initialisers, i.e.
  before `Application.start`, when JavaFX does not guarantee the FX
  thread. Moving construction into `start` would also resolve the
  `lateinit stage` TODO at `CyberScape.kt:44-45`.
- **Docs nits:** `SunPosition.kt:27` uses Java `{@link}` syntax in Kotlin
  KDoc; `DiamondSquareFractalGrid.kt:27` says "perbutatuion"; old
  `<CODE>` Javadoc tags could become backticks.
- **Unused import:** `Point3D.kt:3` imports
  `java.lang.IllegalArgumentException`.
- **Brittle assertion:** `WorldTest.kt:186` hardcodes `steps == 33`, which
  is tied to the fixture's `lod = 5`. Deriving it from `1 shl lod` keeps
  the test honest.

## Test gaps

| Class | Untested behaviour |
| --- | --- |
| `Settings` | defaults fallback, write/read round-trip, conversion methods |
| `LandscapeData` | init validation and JSON round-trip |
| `LandscapeDataField` | metadata for the lighting fields |
| `SceneView` | camera pan/zoom/orbit and geometry construction |
| `LabeledSlider` | slider bounds and value formatting |

`Settings` needs the path injection from item 5 before it can be tested
cleanly.

## Suggested order of work

1. Fix the CI/JavaFX test setup so the new tests are trustworthy.
2. Move generation and file loading off the FX thread.
3. Fix `DoubleGrid` min/max and add the regression test.
4. Add sea/snow cross-field validation and tests.
5. Inject the settings file path and add `Settings` tests.
6. Apply the design cleanups (`HeightmapSampler`, `ColorSampler`,
   `World.complete`, grid duplication).
7. Refresh the README.
