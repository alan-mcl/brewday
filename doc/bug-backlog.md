# Bug Backlog

Shared backlog for bugs and follow-up fixes that agents can pick up in future 
sessions.

## How to Use

- Add newly discovered bugs as soon as they are confirmed.
- Keep entries concise and reproducible.
- Update status when work starts/finishes.
- Link to files/symbols, tests, or docs where relevant.

## Running Swing UI tests (headless / CI)

Swing/EWT tests need a working AWT display. On Linux without a physical display 
(including many CI agents), run the Ant test target under a virtual framebuffer, 
for example:

`xvfb-run -a ant test`

Without `DISPLAY` or Xvfb, the JVM may fail to initialize the toolkit before 
test classes can skip via `GraphicsEnvironment.isHeadless()`.

## Priority Guide

- `P0` Critical: crashes, data loss/corruption, broken save/load, materially wrong calculations.
- `P1` High: major feature blocked, severe incorrect behavior, significant import/export gaps.
- `P2` Medium: user-visible bug with viable workaround, process edge cases, incomplete modelling.
- `P3` Low: minor issue, polish, non-blocking inconsistency, likely dead code or test-only.

## Backlog

Status values: `Open`, `In Progress`, `Done`. Update status when work starts or finishes.

| ID  | Pri | Type      | Summary                                                       | Location                                                | Status   | Notes                                                                                                                                                                    |
|-----|-----|-----------|---------------------------------------------------------------|---------------------------------------------------------|----------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| T1  | P1  | bug       | Batch sort by date is not sorting chronologically             | `ui/swing/screens/BatchesScreen.java` visible Date column | Done     | Clicking the visible Date column sorted the `dd MMM yyyy` display text. The column now compares parsed dates. Regression: `BatchesScreenTest.visibleDateColumnSortsChronologically`. |
| T30 | P1  | bug       | Batch metrics: updating FG and OG doesn't recalc ABV          | `batch/BatchAnalyser.java`; `ui/swing/dialogs/SwingBatchEditorDialog.java` | Done     | Measurement edits now rerun the batch. Analysis reports measured ABV and attenuation when FG is measured and OG, including a measured pre-boil gravity, was measured. Regression: `BatchAbvMeasurementTest`. |
| T31 | P3  | TODO      | BeerXML import: BIAB mash infusion volume logic               | `importexport/beerxml/BeerXmlParser.java` ~490          | Open     | Previously shared ID `T1` with the two batch bugs above.                                                                                                                |
| T12 | P3  | TODO      | BeerXML import: yeast `times_cultured` and `max_reuse`        | `BeerXmlRecipesHandler.java` ~1116, 1120                | Open     | Metadata not imported                                                                                                                                                    |
| T17 | P2  | TODO      | Heating volume change not modelled                            | `process/Heat.java` ~96                                 | Open     |                                                                                                                                                                          |
| T23 | P3  | TODO      | Pass `ProcessLog` into `sortSteps`                            | `process/Volumes.java` `getVolumeByType`                | Done     | `getVolumeByType` called `recipe.sortSteps`, which reordered `recipe.steps` during lookup. Lookup now uses topological order without changing the step list. Regression: `VolumeLookupOrderTest`. |
| T24 | P3  | TODO      | Remove or implement dead `RecipeHandler.handleRecipe` stubs   | `BeerXmlRecipesHandler.java` ~314–366                   | Open     | `style`, `equipment`, `hops`, etc. handled via sub-handlers                                                                                                              |
| T25 | P3  | TODO      | `GoogleDriveBackend` empty todo                               | `test_data/gdrive/GoogleDriveBackend.java` ~215         | Open     | Test/support code only                                                                                                                                                   |
| H1  | P2  | Tech debt | Mash hop utilisation pass-through hack                        | `process/Mash.java` ~210                                | Open     | Related: `Lauter.java` ~127                                                                                                                                              |
| H2  | P2  | Tech debt | Lauter utilisation pass-through hack                          | `process/Lauter.java` ~127                              | Open     |                                                                                                                                                                          |
| H3  | P3  | Tech debt | Volume-type alignment hack                                    | `process/FluidVolumeProcessStep.java` ~45               | Open     |                                                                                                                                                                          |
| H4  | P3  | Tech debt | Volume→weight conversion hack in equations                    | `math/Equations.java` ~1368                             | Open     |                                                                                                                                                                          |
| H5  | P3  | Tech debt | BeerXML handler workarounds                                   | `BeerXmlRecipesHandler.java` ~120, 128                  | Open     | Commented as hacks in source                                                                                                                                             |
| F7  | P2  | TODO      | Ferment: open vs closed vessel, spunding, bottle conditioning | `process/Ferment.java`, `PackageStep`                   | Open     | Model CO₂ generation and headspace during ferment phases; current model sets equilibrium once then preserves across chained phases                                         |
| F2  | P3  | TODO      | No-fermentation phases may discard dormant yeast cultures     | `FermentationCalculator`, `FermentationResult`          | Open     | Distinguish "no attenuation" from "no surviving cultures"; cold conditioning and aging phases should preserve cultures                                                   |
| F3  | P3  | TODO      | Activity-state transitions too simplistic                     | `FermentationCalculator`                                | Open     | Current heuristics over-rely on attenuation completion and temp stress; later refine using activity rate, viability, flocculation and alcohol tolerance                  |
| F4  | P3  | TODO      | Generation numbering semantics may be off-by-one              | `YeastCulture`, `FermentationCalculator`                | Open     | Decide whether fresh commercial pitches are Generation 0 or Generation 1 before implementing starter/slurry workflows                                                    |
| F5  | P3  | TODO      | Blend attenuation weighting may over-favor dominant cultures  | `FermentationCalculator`                                | Open     | Current weighting uses `effectiveCells^1.2`; later consider softer weighting or phase/sugar-class-aware contribution models                                              |
| F6  | P2  | TODO      | Fermentation progress inferred only from attenuation outcome  | `FermentationCalculator`, `Volume` fermentation metrics | Open     | Future model should explicitly track remaining fermentable extract or attenuation potential across chained phases                                                        |
| T26 | P1  | bug       | Split step describe() looks up missing process label `split.perc.step.name` | `process/Split.java` ~224; `data/strings/process.properties` | Done     | Recipe tree labels call `step.describe()`. Split now describes percentage and absolute splits. |
| T27 | P1  | bug       | Combine step describe() looks up missing process label `combine.step.desc` | `process/Combine.java` ~364; `data/strings/process.properties` | Done     | Added `combine.step.desc` using the two input-volume names already passed by `describe()`. |
| T28 | P0  | bug       | Mash infusion describe() NPEs when calculated mashTemp is still null | `process/MashInfusion.java` ~244; `ui/swing/widgets/SwingRecipeTree.java` ~301 | Done     | `mashTemp` is computed in `apply()` and is not persisted. Recipe editor tree labels call `describe()` before rerun. describe() now falls back to the output mash volume, then to a label without temperature. Tree labels refresh after rerun. |
| T29 | P0  | bug       | Mash infusion clone drops water and other ingredient additions | `process/MashInfusion.java` clone(); recipe editor draft/OK and `Recipe` copy constructor | Done     | Infusion-step mashes lost subsequent rest water on editor OK, recipe duplicate, and scratch recipe copies. Clone now copies ingredient additions. Same-name mash/infusion clones also keep existing output volume names so renamed chained mash volumes stay linked. |
| T32 | P0  | bug       | JSON writes overwrite live files in place                     | `db/Database.java` `writeToDisk`                        | Done     | A crash during `FileWriter` output could leave truncated JSON. Writes now go to a sibling temporary file, are forced to disk, and replace the destination by rename. Regression: `DatabaseAtomicWriteTest`. |
| T33 | P1  | bug       | Lauter first-wort hops are mutated during a run and dropped on clone | `process/Lauter.java` `apply`, `clone`             | Done     | `apply` set recipe hop additions to 60 minutes. `clone` did not copy ingredient additions. Calculation uses a copy, and clone copies ingredients. Regression: `LauterFirstWortHopTest`. |
| T34 | P1  | bug       | New Combine step wires both inputs to the same wort           | `process/Combine.java` `Combine(Recipe)`                | Done     | Both inputs came from `getVolumeByType(WORT)`. The second input is now a different unconsumed wort, otherwise a distinct unconsumed beer volume. Regression: `CombineAutoWireTest`. |
| T35 | P1  | bug       | `ant test` omits existing JUnit classes                       | `build.xml` test target                                 | Done     | `ant test` discovers every compiled `*Test` class through `AllJUnitTests`. CI runs the suite under Xvfb.                                                                |
| T36 | P1  | bug       | Persisted JSON has no schema version                          | `db/Database.java`; database JSON files                 | Done     | `settings.json` stores `schemaVersion`. Load migrates version 0 to version 1 and rejects newer versions. Regression: `DatabaseSchemaMigrationTest`.                     |


