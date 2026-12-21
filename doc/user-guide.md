# Brewday user guide

Brewday is a process-centric brewing application. A recipe is a graph of process steps. Each step takes one or more volumes, changes them, and produces output volumes that later steps can use. This lets a recipe split, combine, and reuse volumes, including parti-gyle batches, split boils, and multi-stage fermentation.

## Install and start

Brewday packages are available for Linux and Windows.

- Linux: extract the Linux archive and run `bin/Brewday` inside the `Brewday` application directory.
- Windows: run the Windows installer or executable produced for Windows.
- Staging zip: run `java -jar brewday.jar` from the extracted directory with JDK 21 or newer.

The application stores its database as JSON files. The About screen shows the database directory and the log file location.

## Build a recipe

1. Open **Brewing > Recipes** and add a recipe.
2. Choose an equipment profile for the recipe.
3. Add process steps in the recipe editor. A new step tries to connect to an unconsumed output volume of a suitable type.
4. Add ingredients on the steps that use them, such as fermentables and water on a mash, hops on a boil, and yeast on fermentation.
5. Check the process graph and the output volumes. Rename an output volume from its tile when a later step should refer to it by a clearer name.
6. Select **OK** to apply the editor draft to the recipe.
7. Select **Save All** to write the database to disk.

Process templates store a reusable sequence of steps. Apply a template when starting a recipe that follows a familiar process.

## Recipes and batches

A recipe describes the intended process. A batch records one brewing of a recipe, including its date, measurements, and whether inventory was consumed.

Enter measured gravities on the batch. When the final gravity is measured and an original gravity is measured, including a measured pre-boil gravity, the batch analysis reports measured alcohol by volume and attenuation.

## Save, undo, and backups

Changes stay in memory until **Save All** writes every database file. **Undo All** reloads the files from disk and discards unsaved changes. Both actions ask for confirmation.

Save All writes each JSON file to a temporary file and then replaces the live file. Before a full save, the previous JSON files are copied to the `backup` folder inside the database directory. If a file cannot be read, it can be restored manually from that folder. Restore Backup on the local storage settings screen replaces the live database with that previous revision.

Cancelling a recipe or batch editor that has unsaved draft changes asks before discarding them.

Renaming a reference ingredient, water, or style updates recipes, process templates, inventory, and batch volumes that refer to the old name. Renaming a recipe updates batches that use it. Renaming an equipment profile updates recipes that use it.

Optional Git sync commits the JSON files after they are written. A Git failure does not undo a successful JSON save. The JSON files are the source of truth.

## Known limitations

- Fermentation results use heuristic estimates for yeast activity, blends, and chained fermentation phases.
- Colour uses the Morey equation at mash volume and an empirical adjustment at the boil. Fermentables measured by volume are converted with an approximation.
- Heating keeps the volume constant, so volume lost to evaporation during heating is not modelled.
- Hop utilisation carried from mash and lauter into later steps can make iso-alpha mass and reported IBU differ.
- A step error is recorded in the process log, and later steps still run, so metrics after that error can be unreliable.
- BeerXML is supported for import. Brewday does not export BeerXML.
- Only one previous backup revision is kept.
- Database files in `sensitive/` are outside the JSON backup.
