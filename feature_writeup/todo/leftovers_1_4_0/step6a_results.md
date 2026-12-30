<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 6a results: JEI coverage, `jei/jei-coverage #2` (2026-12-29)

Creative Compat is built with `--offline`, not installed. Nothing ran in a game.

Six new JEI tabs in the pack's own world-interaction form, no new category class. 108 new rows and one more in Block Dyeing.

## Built: recipe types that had no page

131 types are in the dump. 42 have no JEI category of the same name; 29 of those have an existing page under another name, 10 are below, 3 need none.

| Type (recipes) | Machine | Page |
|---|---|---|
| `immersiveengineering:generator_fuel` (5) | Diesel Generator | Fuel, Ammo and Upgrades: seconds and FE per bucket |
| `immersiveengineering:thermoelectric_source` (6) | Thermoelectric Generator | same tab: temperature and FE with the best opposite block; water and lava added |
| `immersiveengineering:fertilizer` (3) | Garden Cloche | same tab: 25% faster, one lasts 5 minutes |
| `immersiveengineering:windmill_biome` (1) | Windmill | same tab: 15% faster in ocean biomes |
| `pneumaticcraft:fuel_quality` (7) | Liquid Compressors, Kerosene Lamp | same tab: air per bucket and speed; lava added for hot fluids |
| `ae2:matter_cannon` (13) | Matter Cannon | same tab: damage and block hardness per ammo |
| `tempad:upgrade` (2) | Tempad Workstation | same tab |
| `immersivepetroleum:reservoir` (3) | Seismic Survey Tool, Derrick, Pumpjack | Underground Fluids: size, share of fields per dimension, trickle at the end |
| `brewinandchewin:keg_pouring` (8 of 30) | Keg | Filling and Pouring; the other 22 are drinks and cheeses on the Fermenting page |
| `botanypots:pot_interaction` (8) | Botany Pot | 5 tool rows in Hoe and Shovel Use, 3 pouring rows in Filling and Pouring |

Machines with no recipe type at all, same tab: Slice & Dice Sprinkler (water, fertilizer, lava, potions), The Dirty Stuff Workstation
(4 leaves make 1 Tobacco, 3 or fewer dry into Dried Tobacco Leafs).

## Built: world interactions

| Thing | Page |
|---|---|
| Hoe (10 rows), shovel (11 rows) | Hoe and Shovel Use: vanilla, Botania, Lush Grass, Rich Soil, End Stone (Netherite Hoe or better), gravel, fodder, Vinery slabs, Immersive Weathering soils, snow, sand and smoldering wood, campfire ash, Adzuki Soil, full Niter Bedding, Silt Pots |
| Rich soil (12 rows) | Rich Soil: mushroom and fungus colonies, Mimicarnation, Mature Dandelion, bone meal effect, extra harvest per soil |
| Neapolitan cauldrons (5 rows) | Filling and Pouring: milk, dripstone milk, milk bottles, 8 ice creams into milkshakes, bottling |
| Map washing | Filling and Pouring: takes the markers off, uses one level; the map stays filled |
| Kitchen sink | Filling and Pouring: bottle and bucket, never runs out (Cooking for Blockheads; Vinery's sink is removed) |
| Vinery leaves | Harvesting by Hand: apples, cherries, 15% rotten cherry |
| Mushroom and fungus colonies with shears | Harvesting by Hand |
| Paint Arrow | Block Dyeing, one row that cycles the 16 colors |
| Balloon Arrow | Fuel, Ammo and Upgrades: lifts what it hits for 4 to 8 s |

**No new row, already shown:** Vinery grape bushes, stems, lattices and pruning (Grape Planting page); how Rich Soil and Rich Soul Soil are
made (Decomposition and Composition pages); sap and blubber cauldrons (information pages); hoe on muddy mangrove roots (Stripping).

## Findings

- **Quark's Map Washing is off.** Its overlap rule gives way to Supplementaries, so a filled map does not become an empty one; only
  markers wash off. The page shows that. To get empty maps back, set `Ignore Anti Overlap` for it in Quark's config; not changed.
- **80 cut Lightman's Currency blocks are still in the dump.** A full run of `gen_jei_world.py` puts them back into Block Dyeing and Soap
  Washing. Both files were put back to the committed version; run a fresh dump before the next full generator run.
- Botany Pots take only vanilla hoes and shovels (tag `bookshelf:hoes`), so those rows show only these.

## Skipped, and why

| Thing | Why |
|---|---|
| `controlengineering:component_cost` | the Engineer's Manual shows the cost with each part |
| `controlengineering:server_font_width` | technical |
| `unknown` (418) | nameless types whose recipes have pages: mechanical extruder, automatic cutting, warping |
| `immersiveengineering:mineral_mix`, `creativedelight:cauldron_boiling`, `vintageimprovements:auto_upgrade` | shown by the excavator veins tab, the Syrup and Whale Oil pages, the auto smithing tab |
| Create Liquid Fuel | its fuel files sit in a folder the game does not read; liquid blaze burner fuels have a page |
| ProjectRed fabrication, anvil books of Golden Food and Domestication Innovation | hardcoded, no recipe type; left out of this step |
| Botania flowers | ruling L7 |
| Decorative Blocks thatch with a hoe, dyeing the sink | small, not checked in full |

The full type list with its page or reason is [recipe_type_pages.csv](../../../tools/jei_world/recipe_type_pages.csv).

## Defaults and choices

| Choice | Value |
|---|---|
| Tab titles | Hoe and Shovel Use; Rich Soil; Filling and Pouring; Harvesting by Hand; Fuel, Ammo and Upgrades; Underground Fluids |
| Machine slot of a fuel or ammo row | found with "uses" on the machine, never with "recipe" |
| FE numbers | Immersive Engineering's default server settings (4096 FE a tick, thermoelectric output 1.0) |
| Soil bonuses | read from `config/creativedelight-common.toml` when generated, not live |
| "Mushroom colonies" information text | removed; the Rich Soil tab replaces it, also when `jeiInfoPages` is off |

## Tests

| Test | Setup | Action | Expected | Where |
|---|---|---|---|---|
| `test_jei_world.sh` (new) | dumps, tab files | every row of all 25 tabs; the six new ones in full | ids and tags exist, none removed or swapped away, no repeated row, notes fit 3 lines, generated files current, every recipe type has a page or a reason | headless, passed |
| JW-29 | JEI | open the six new tabs | titles, icons, rows drawn; no empty slots; nothing cut off | client look |
| JW-30 | JEI | uses, then recipe, on Diesel Generator, Garden Cloche, Matter Cannon, Sprinkler | uses lists the fuel tab; recipe does not | client look |
| JW-31 | JEI | uses on a Netherite Hoe; recipe on Tilled End Stone, Dirt Path Slab, Ash Pile | the Hoe and Shovel Use rows | client look |
| JW-32 | JEI | recipe on Strawberry Milkshake | ice cream and cauldron rows; cauldrons drawn as blocks, same flavor on both sides | client look |
| JW-33 | marked map, water cauldron | right-click | markers gone, map still filled, one level less | client |
| JW-34 | milk cauldron | use each ice cream, a glass bottle, Milk Bottle, bucket | as the page says; note if Farmer's Delight's Milk Bottle can be poured in | client |
| JW-35 | Workstation of The Dirty Stuff | 4 Tobacco Leafs, then 3 | 1 Tobacco; 3 Dried Tobacco Leafs | client |
| JW-36 | survival | Paint Arrow at wool, Balloon Arrow at a cow | wool takes the color; cow floats 4 to 8 s | client |
| JW-37 | grown apple and cherry tree with ripe leaves | right-click | 1 to 3 fruit, leaves grow back | client |
| JW-38 | JEI | uses on Brown Mushroom | one Rich Soil row, no "Mushroom colonies" text | client look |

Also passed: `check_all.py --fast --changed --code` (124 run, 0 failed, 4 skipped as slow), then those four
on their own (`test_frames`, `test_publish_pack`, `test_queue_rows`, `test_worldgen_tools`), `test_jei_order.sh`.

## Files

- Creative Compat: `WorldTab` (6 tabs), `WorldRow` (`fluids` list, `use` slots), `WorldInteractionCategory`, `en_us.json` (6 titles).
- `kubejs/assets/creativecommon/jei_world/`: `hoe_shovel`, `rich_soil`, `pouring`, `harvesting`, `machine_fuel`, `reservoirs` (new);
  `dyeing/manual.json`.
- `kubejs/assets/creativedelight/kubejs/fungidelight/jei_info.js`.
- Tools: `jei_world/tab_machines.py`, `tab_soil_yield.py`, `check.py`, `recipe_type_pages.csv`, `test_jei_world.sh` (new);
  `jei_world/common.py`, `check_all.py`.

**Jar to install:** `:creativeCompat:` (it also holds step 5b), then a restart. Without the new jar the six tabs do not show.

## Writeup lines to change

- `jei_coverage.md` section 3: "Not started" -> built, with the csv and the test; 4.3, 4.4, 4.8 and 4.9: mark what is built above.
- `jei_world_tabs.md` section 2: the six tabs; section 1: `fluids` and `use`; section 4: JW-29 to JW-38. `testing/user_checks.md`: the client looks.
- Both say the tabs are in Creative Common; they are in Creative Compat.
- `fungi_delight.md` "**JEI:**" paragraph (about line 399): the page is a Rich Soil row now.

## Changelog values

| Change | Old | New |
|---|---|---|
| JEI pages for machine fuel, fertilizer, ammo and Tempad upgrades | none | Fuel, Ammo and Upgrades |
| JEI pages for underground fluids | none | Underground Fluids |
| JEI pages for hoes and shovels, special soils, cauldrons, kegs and sinks, picking fruit | none | four tabs |
| Paint Arrow in JEI | none | Block Dyeing |

## Not verified

- Nothing was seen in a game: drawing, slot sizes, tab order. The tabs are not in `config/jei/recipe-category-sort-order.ini` yet; JEI adds them.
- Pages that exist but drop some of their recipes cannot be found without a client dump of JEI.
- Sulfuric diesel matches two generator fuels (285 and 322 ticks); the page shows its own, 285.
- Whether Farmer's Delight's Milk Bottle can be poured into a cauldron (JW-34).
