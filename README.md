![](data/img/brewday_splash.bmp)

Brewday is a beer brewing app that is process-centric instead of recipe-centric.

The recipe-centric UX approach and data models of all other available beer brewing apps haven't really changed since ProMash. Brewday attempts to put the focus on process design, rather than recipe design. It aims to support building process flows impossible with current software.

Examples of processes that are hard or impossible to represent in other brewing apps:

 * Parti-gyle brewing 
 * Splitting a batch at any stage, for example
     * Before the boil
     * After the boil
     * Before fermentation
 * Recombining any of the above after the are split and boiled, fermented, or otherwise processed
 * Freeze concentration after (or before) fermentation 
 * Arbitrarily complicated decoction mash schedules
 * Arbitrarily complicated fermentation schedules

Current status
--------------
Beta, version 0.93.

Brewday is used for day-to-day brewing. It is still a beta release on the way to 1.0. Keep your own copy of the database directory if the recipes and batches matter  
to you.

I have migrated all my brewing to Brewday.

License
-------
Brewday is licensed under the [GNU Affero General Public License v3.0](https://www.gnu.org/licenses/agpl-3.0.html) or later. A copy of the license text is included in [`LICENSE.TXT`](LICENSE.TXT) in this repository. If you run a modified version as a networked service so that users interact with it remotely, the AGPL requires you to offer corresponding source to those users (see section 13 of the license).

Running it
----------
* Grab the latest [release](https://github.com/alan-mcl/brewday/releases).
* Linux: extract the Linux archive and run `bin/Brewday` in the `Brewday` application directory.
* Windows: run the Windows installer or executable from the release.
* The staging zip runs with `java -jar brewday.jar` and needs JDK 21 or newer.

See the [user guide](doc/user-guide.md) for building a process, saving, batches, and known limitations.

Features
------------

- Process centric recipe design. Process steps can be combined in any way to create processes of arbitrary complexity. 
- Process templates can be saved for future use creating similar recipes.
- Equipment profiles
- Separation of recipes vs batches in a 1-to-many relationship. 
- Inventory management integrated with batches.
- Reference database of waters, water profiles, fermentables, hops, yeast, misc.
- Reference database of styles.
- BeerXML import. CSV import of batch data.
- Water Builder tool that uses linear programming to find water additions to fit a water profile.
- IBU calculation models: Tinseth, Rager, Garetz, Daniels
- Mash pH models: MpH, EZ Water
- The backend is json files in local storage, with optional sync to an external git.

Known limitations
-----------------
 * Fermentation results use heuristic estimates for yeast activity, blends, and chained fermentation phases.
 * Colour uses the Morey equation at mash volume and an empirical adjustment at the boil.
 * Heating keeps the volume constant, so evaporation during heating is not modelled.
 * Hop utilisation carried from mash and lauter can make iso-alpha mass and reported IBU differ.
 * BeerXML is import-only.
 * One previous backup revision is kept, and files in `sensitive/` are outside that backup.

Screenshots
-----------
**A generic all grain recipe featuring a step mash.**

![All grain step mash](doc/img/all_grain.png)

**A split batch**

Part of the process graph showing a post-mash split for separate fermentations.

![Split mash batch](doc/img/split_batch.png)

**Water builder vanity shot**

Look at that LP

![Water builder](doc/img/waterbuilder.png)
