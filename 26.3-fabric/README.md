# More Dyes for Minecraft Fabric 26.3

The Fabric version of More Dyes for Minecraft 26.3. It has everything the NeoForge 26.3 version has: 118 new
dyes, dyed blocks with their slabs, stairs and walls, dyed glass and panes, chests, signs, pistons, bookshelves,
crafting tables (and the crafting table slab), logs, planks, leaves, saplings, fences and flowers, dyed sheep, washing
blocks in a cauldron, dye trees and tulips in the world, and the Rechiseled data. It needs
[Fabric API](https://modrinth.com/mod/fabric-api). See [../26.3/README.md](../26.3/README.md) for how to play.

With Roughly Enough Items (REI) installed, its item list shows each kind of item as one collapsible entry holding all
of its colors, such as "Dyed Oak Planks", and the dyes as one "Mixed Dyes" entry. JEI and EMI have no such groups and
list every color on its own. REI is optional; to try it in the dev game, run
`./gradlew runClient -Precipe_viewer=true`.

## How it relates to the NeoForge version

The Java code started as a copy of the 26.1.2 Fabric version, brought up to date with the changes `../26.3` made
for Minecraft 26.3, and keeps its class names and Mojang names. The NeoForge registries,
events and config are replaced with Fabric API and a few mixins:

- `entity/DyedSheep` keeps a sheep's More Dyes color in a Fabric data attachment (saved, and synced to players), and
  swaps the vanilla wool a dyed sheep drops for its dyed wool with Fabric's loot drop event, where NeoForge uses an
  attachment and a global loot modifier. `mixin/SheepMixin` colors spawned and bred sheep, and
  `mixin/SheepRendererMixin` hands the color to the render state.
- `mixin/RecipeMapMixin` applies NeoForge's recipe priorities, so eight dyed planks make a dyed chest rather than
  a vanilla one. (26.3 builds the recipe map from the recipe registry, so it sorts that list as the map is made.)
- Dyed obsidian builds nether portals through the `minecraft:nether_portal_frame` block tag, and furnace fuels and
  compost chances are item components (set in `registry/ModItems`), so 26.3 needs no code for either.
- Dyed signs and beds are drawn by vanilla (26.3 draws beds from block models); the bed's frame takes the planks' color
  from `client/Tints.BedWood`.
- `world/ModWorldGen` adds the dye trees and tulips to the same biomes as NeoForge's biome modifier.
- `moredyes.accesswidener` opens up the vanilla lists of item tint and special item model types, which Fabric API has
  no registry for, and a few vanilla methods 26.x keeps private (registering an item, setting a block's flammability,
  the water cauldron's interactions, a shaped recipe's pattern).
- `handler/CauldronWashing` adds the washing interactions to vanilla's water cauldron dispatcher, as NeoForge's
  cauldron event does. Block tints use Fabric's `BlockColorRegistry` with 26.x's tint sources, and the chunk render
  layer of each block now comes from its textures, so no render layers are set.

The models, textures, language file, recipes, loot tables, tags, worldgen features and Rechiseled files are not copied:
the build reads them from `../26.3/src/main/resources` and `../26.3/src/generated/resources`, so this folder needs
the NeoForge folder next to it. NeoForge-only files are left out (the biome modifier and the loot modifier), the recipe
priorities go into the jar under `moredyes/fabric/` for the mod to read, and the dyed drawer recipes
are rewritten with Fabric's load conditions while building. To add a block, add it on the
NeoForge side, run its `tools/generate_resources.py`, and check that it registers here too.

The settings are in `config/moredyes.properties`: `sheep_spawn_chance` and `sheep_spawn_colors` (20% natural browns,
beiges and greys by default) and `rare_sheep_spawn_chance` and `rare_sheep_spawn_colors` (2% burgundy) set which More
Dyes colors wild sheep spawn with; see "Wild sheep colors" in the [main README](../README.md). The same file can turn off shapes, block types, world gen
and mod compat; see "Turning parts of the mod off" in the [main README](../README.md).

## Storage Drawers

If [Storage Drawers](https://modrinth.com/mod/storagedrawers) (its own Fabric version) is installed, its drawers come in
every color in all six sizes, as on NeoForge: craft any wooden drawer of a size with a dye. The code is in
`compat/storagedrawers`; the models, textures, tags and recipes are the NeoForge folder's. Storage Drawers makes its
block entity types from its list of drawer blocks while it initializes, and Fabric runs the mods' initializers in no set
order, so `StorageDrawersBlockEntitiesMixin` registers the dyed drawers from Storage Drawers' initializer, just before it
makes them. Those mixins are only applied when Storage Drawers is installed.

## Iron Chests

Iron Chests has no Fabric build for 26.3 (nor does the NeoForge 26.3 folder have dyed Iron Chests), so this version
has none either. The 26.1.2 Fabric version has them in `compat/ironchest`, ready to bring over once Iron Chests updates.

To run the game with Storage Drawers while developing, pass `-Pcompat_mods=true` to Gradle.

## For other mods

Other mods can use the colors through `net.neverandy.moredyes.api.MoreDyesAPI` (the exact color of any dye or dyed block, dyes by color, sheep colors, the nearest vanilla color) and the tags `moredyes:dyes` and `c:dyes`, which hold every dye. See [API.md](../API.md).

## Building

The mod needs Java 25. Minecraft 26.x ships without obfuscation, so the build uses Loom's plain plugin with no
mappings (Mojang's names are the game's own) and no remapping step.

- `./gradlew build` builds the mod jar into `build/libs` as `moredyes-<mod version>-26.3-fabric.jar`.
- `./gradlew runClient` and `./gradlew runServer` start the game with the mod.
- `./scripts/check-server-starts.sh` starts a server on a fresh world and fails if anything goes wrong while it loads.
- `./gradlew runClientGameTest` (needs a display) builds a scene of dyed blocks, chests, a sign, beds, a banner, a
  shulker box and dyed sheep in a
  creative world, checks the recipe priorities, fuels and compost chances, and saves screenshots to
  `build/run/clientGameTest/screenshots`. The test is in `src/gametest` and is not part of the mod jar.
