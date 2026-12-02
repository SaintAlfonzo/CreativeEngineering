<!-- SPDX-License-Identifier: GPL-3.0-only -->
# plan_1.3.1 3.3b F1 and F3: investigations and execution plan

Written 2026-12-01 for [plan_1.3.1.md](../plan_1.3.1.md) section 3.3b steps F1 and F3 (rulings U3 to U12 in section
3.1). Investigation only: nothing was edited, built or run. Row status lives in the TODO rows named per item.
Batch rows quoted below are in `tools/scratch_query/batches/r1201d/rows/<FILE>.qb` (the standing `testing/rows/`
queue was removed 2026-12-01); run logs are under `perf/runs/r1130w2/` and the reruns `perf/runs/r1201w2r1/`,
`r1201w2r2/`.

Two corrections to the plan's F1 text (provisional delegation: the brief was partly wrong):

- Wild crops are not placed by the Rustic member's `has_wild_*` biome tags (upstream leftovers, unused since the bake
  drops upstream's biome modifiers). Placement comes from `kubejs/data/creativedelight/kubejs/_worldgen/wild_crops.json`,
  turned into live tags `creativedelight:wild_crops/<key>` at load by `wild_crops.js`. No `tools/generators.json` entry
  writes them; `tools/gen_crop_worldgen_table.py` (not registered in generators.json) renders
  `feature_writeup/crops_by_biome.md` and `kubejs/exported/worldgen/crop_worldgen.json` from the same rules.
- The 2026-11-29 ruling moves only the peppers; coffee stays warm wet and cotton is already warm dry grassy (see F1.2).

## F1: rulings that are already clear

### F1.1 Weak Stomach (SQ-FGD-01, -10; `effect-text #3`)

Cause: Common `levelCaps` caps `minecraft:nausea=1` (`config/creativecommon-common.toml`), so the reaction gives Nausea I
(observed nausea/0, poison/1, weakness/1). Ruling U3 keeps the cap. Text to change from "Nausea II" to "Nausea I":

| File | Where |
|---|---|
| `tools/fungi_probe/fungi_probe.js` | lines 383 and 392: `hasEff(p, 'minecraft:nausea', 1)` -> amplifier 0 (poison and weakness stay 1) |
| `feature_writeup/fungi_delight.md` | line 118 (feature table), line 548 (test FGD-16) |
| `feature_writeup/effects.md` | line 174, both description cells |
| `kubejs/assets/creativeengineering/lang/en_us.json` | line 16, `effect.fungidelight.weak_stomach.description` (player text, JEED) |
| `RD.qb` SQ-FGD-10 `@pass` | "Nausea II, Poison II, Weakness II" -> "Nausea I, Poison II, Weakness II" |

The lang line is player-visible: one changelog bullet ("Weak Stomach description said Nausea II; it gives Nausea I").
No jar (pack resource and probe).

### F1.2 Wild crops (SQ-RD-26; `farming/wild-crops #10`)

Ruling (owner, 2026-11-29): both pepper features only in warm dry grassy (no deserts, no jungles); canopy heightmap
stays off; rewrite SQ-RD-26.

- Edit `kubejs/data/creativedelight/kubejs/_worldgen/wild_crops.json` row `bell_pepper`: `"where": ["warm wet !cliff"]`
  -> `["warm dry grassy"]` (the `giant_bell_pepper` row already is). `coffee` (`warm wet !cliff`) and `cotton`
  (`warm dry grassy`) stay. Warm dry grassy is 12 biomes in `biome_traits.json` (savanna family, wooded badlands,
  Terralith shrublands and arid highlands; no desert, which is sandy).
- Then `python3 tools/gen_crop_worldgen_table.py` (crops_by_biome.md, crop_worldgen.json); rebuild Creative Delight
  (`build.gradle` copies wild_crops.json into the jar). Rejoin a new world.
- Optional cleanup: the member's four `data/rusticdelight/tags/worldgen/biome/has_*.json` still list jungle/forest; no
  modifier reads them. Leave or empty them (decision D3).
- Row rewrite (RD.qb SQ-RD-26): jungle box expects wild_bell_peppers 0 and bell_pepper_red_block 0, coffee recorded
  (the jungle zero for coffee is the known canopy placement, C4 of plan_post_scratch_1115.md); savanna box expects
  wild_bell_peppers >= 1 and records cotton (r1130w2 found savanna cotton 0 in a 96 x 96 box: rarity, not this ruling;
  decision D4). Fix the shell exit-1 tail so the row ends PASS/FAIL, not HARNESS.
- Changelog: "Wild bell peppers grow in warm dry grassy biomes (savannas, shrublands), not jungles."

### F1.3 Iron door and the rusty audit (SQ-OXD-14; `mod-integration #62`, `#34`)

`kubejs/data/creativeengineering/kubejs/metal/misc_metal_crafts.js` lines 57 to 72: one `R.bulk('createSplashing', ...)`
(NCH, args output-first), 11 entries, iron or sheet metal -> Dustrial Decor rusty. The header comment "Rust -> clean
washing" is wrong (it is clean -> rusty); fix it. Conflicts with Creative Oxidation (`creativeoxidation/aging.js`
lines 63 to 77, IW chains for cut iron, plate iron, iron bars, door, trapdoor):

- line 60 `[i.rusty_iron_door, i.iron_door, e]`: the SQ-OXD-14 FAIL. Delete (ruling U4).
- line 61 `[i.rusty_iron_trapdoor, i.iron_trapdoor, e]`: same conflict with `creativeoxidation:...iron_trapdoor_exposed`.
  Delete too (decision D1, recommended).
- line 71 `tall_iron_door -> tall_rusty_iron_door` ("Broken?"): no oxidation chain for Dramatic Doors; keep.
- The iron block and sheet metal entries have no oxidation chain; keep.

Hand-craft rule (ruling U4), through NCH in the same file: `R.shapeless(<rusty>, [<IW stage>], e, ...)` per stage,
ids from `global.item` (keys exist: `i.exposed_iron_door`, `i.weathered_iron_door`, `i.rusted_iron_door`, trapdoor the
same, `i.rusty_iron_door`, `i.rusty_iron_trapdoor`, `i.short_*`/`i.tall_*` door keys).

IW iron stage -> rusty counterpart:

| IW family (exposed, weathered, rusted; waxed variants too) | Dustrial Decor (or DD-based) rusty counterpart |
|---|---|
| `immersive_weathering:*_iron_door` | `dustrial_decor:rusty_iron_door` |
| `immersive_weathering:*_iron_trapdoor` | `dustrial_decor:rusty_iron_trapdoor` |
| `dramaticdoors:short_*_iron_door`, `tall_*_iron_door` (IW stages) | `dramaticdoors:short_rusty_iron_door`, `tall_rusty_iron_door` |
| `immersive_weathering:*_iron_bars` | none (DD has no rusty bars) |
| `immersive_weathering:*_cut_iron` (+ slab, stairs, vertical slab) | none direct (nearest `rusty_iron_block` for the full block only) |
| `immersive_weathering:*_plate_iron` (+ slab, stairs, vertical slab) | none in DD (nearest: DD `rusty_sheet_metal_plating` family, or Quark `rusty_iron_plate` family) |

Audit: every Dustrial Decor rusty id in `kubejs/exported/items_by_mod/dustrial_decor.json` (19) against the loaded
recipe list `kubejs/exported/recipes/all.csv` (2026-12-01). DD's own recipes for the base rusty items are removed in
`misc_metal_crafts.js` lines 19 to 35.

| Dustrial Decor rusty id | Loaded recipe source now | IW stage that maps to it | IW hand-craft exists |
|---|---|---|---|
| `rusty_iron_door` | CE splashing from `iron_door` (to delete) | iron door stages | no |
| `rusty_iron_trapdoor` | CE splashing from `iron_trapdoor` (D1) | iron trapdoor stages | no |
| `rusty_iron_block` | CE splashing from `iron_block` | none (IW does not age iron blocks; D2) | no |
| `rusty_iron_ingot` (item) | none | none | no |
| `rusty_iron_nugget` (item) | none | none | no |
| `rusty_sheet_metal` (item) | none | none | no |
| `rusty_sheet_metal_door` | CE splashing from `sheet_metal_door` | none | no |
| `rusty_sheet_metal_trapdoor` | CE splashing from `sheet_metal_trapdoor` | none | no |
| `rusty_sheet_metal_treading` | CE splashing | none | no |
| `rusty_sheet_metal_walling` | CE splashing; DD from siding | none | no |
| `rusty_sheet_metal_siding` | CE splashing; DD from walling | none | no |
| `rusty_sheet_metal_paneling` | CE splashing | none | no |
| `rusty_sheet_metal_plating` | CE splashing | plate iron? (D2) | no |
| `rusty_sheet_metal_plating_slab` / `_stairs` / `_vertical_slab` | DD crafting from the plating | plate iron slab/stairs/vslab? (D2) | no |
| `rusty_sheet_metal_treading_slab` / `_stairs` / `_vertical_slab` | DD crafting from the treading | none | no |

Rusty ids with no IW hand-craft after the build: everything but the door and trapdoor (and the Dramatic Doors pair).
Rusty ids with no recipe source at all: `rusty_iron_ingot`, `rusty_iron_nugget`, `rusty_sheet_metal` (items only; their
DD recipes were removed on purpose with the rest of the rusty base set; decision D2b whether they should be removed
items).

Row (OXD.qb SQ-OXD-14): the two bare `expect immersive_weathering:exposed_*` lines matched rdetail lines. Use
`expect has the following entity data: \{id: "immersive_weathering:exposed_iron_door"` and the same for
`exposed_cut_iron`; add `reject entity data: \{id: "dustrial_decor:rusty_iron_door"`. A new row (or part) for the
hand-craft: `cdevtest makes rusty_iron_door` lists the IW stage recipes.
Changelog: "Iron doors and trapdoors on a fan's washing lane rust one stage (Exposed), not straight to Rusty; any
weathered iron door or trapdoor crafts into the Rusty one."

### F1.4 Steel plate block (SQ-SPF-61; `engineering-recipes #3`)

- `creativeengineering:steel_plate_block` (`i.plate_block_steel`) is registered in
  `development/creativeEngineering/src/main/resources/kubejs_startup/creativeengineering/items/plate_blocks.js` with
  cast iron, constantan, electrum, lead, netherite, nickel, silver, uranium, zinc and aluminum.
- It is the only steel plate block. `davebuildingmod:*_steel_plate` (16 ids, dbExtended jar) are Steel Pressure Plates
  (lang `block.davebuildingmod.<color>_steel_plate` = "<Color> Steel Pressure Plate"; recipes from steel seamless and
  dye). Other steel blocks are different things: IE `sheetmetal_steel` (4 plates), IE `storage_steel` (ingots).
- "Compressed steel plate block" reads as the same block: the plate block family copies Create Compressed's sheet
  blocks (`i.plate_block_copper` = `create_compressed:copper_sheet_block`, 9 sheets <-> 1 block; Create Compressed has no
  steel sheet block). The TODO row text already says "compressed (nine plates to one block and back)". Decision D5.
- Recipe: add to the `// ---------- Plate shapeless crafting ----------` bulk in
  `kubejs/data/creativeengineering/kubejs/metal/metal_base_materials.js` (around line 580):
  `[Item.of(i.plate_steel, 9), i.plate_block_steel, e]`, `[i.plate_block_steel, Item.of(i.plate_steel, 9), e]`
  (`i.plate_steel` = `immersiveengineering:plate_steel`).
- Finding: cast iron, constantan, electrum and netherite plate blocks have no recipe either (dict keys and plates exist:
  `i.plate_cast_iron`, `i.plate_constantan`, `i.plate_electrum`, `i.plate_netherite`). Decision D6 (recommended: same
  two lines each, same build).
- Row (SPF.qb SQ-SPF-61): `cdevtest makes aluminum_plate_block` back to `steel_plate_block`; count stays 8.
- Changelog: "Steel Plate Block: 9 Steel Plates craft one, and it crafts back into 9."

### F1.5 Recipe-removal backlog (SQ-FCB-01; `tooling/generators-and-tests #3`)

`kubejs/startup_scripts/todo/recipes_to_remove.txt` is a stale log paste from the initial commit (it lists
`[jeiRemove]` hits of an old scan; no tool reads or writes it). The 45 refs come from the live `/recipescan`
(`kubejs/data/creativedevtools/kubejs/dump/recipe_scan.js`) in `perf/runs/r1201w2r1/s01_res/rows/SQ-FCB-01.log`:
"257 references to 143 removed items", of which 45 are `(output)` refs; the rest are inputs (mostly the Biomancy
digesting tags and the Diet Log, which is not this row's clause). The removed list is
`kubejs/startup_scripts/removed/removed_items.js` (pushed into `global.removedItems`).

Pattern already in use: `metal_base_materials.js` removes the VI / Create Addition rolling and pressing duplicates per
metal (zinc removes `vintageimprovements:rolling/zinc_ingot`, aluminum removes `.../rolling/aluminum_plate`, and so on);
the refs below are the ones that pattern missed. Recommendation key: **remove** = remove the recipe by id
(`R.bulk('remove', [[{ id: ... }, e], ...])`), **re-point** = `R.replaceOutput({ id: ... }, <removed>, <canonical>, e)`
(keeps the route, satisfies the strict row), **drop** = take the item off the removed list.

| # | Removed item | Recipe outputting it | Type | Call | Where / why |
|---|---|---|---|---|---|
| 1 | `cb_microblock:microblock` | `cb_microblock:microblock` | CB microblock special | remove | pack `server_scripts/other/dead_recipe_removal.js`; saws are removed too (D7) |
| 2 | `create_compressed:crushed_osmium_pile` | `create_compressed:crushed_raw_osmium_pile` | crafting | remove | dead_recipe_removal.js; no osmium in the pack |
| 3 | `create_compressed:crushed_platium_pile` | `create_compressed:crushed_raw_platinum_pile` | crafting | remove | same, no platinum |
| 4 | `create_compressed:crushed_quicksilver_pile` | `create_compressed:crushed_raw_quicksilver_pile` | crafting | remove | same, no quicksilver |
| 5 | `create_compressed:crushed_tin_pile` | `create_compressed:crushed_raw_tin_pile` | crafting | remove | same, no tin |
| 6 | `create_things_and_misc:brass_knife` | `create_things_and_misc:brass_knife_craft` | crafting | remove | dead_recipe_removal.js; Delightful brass knife is the pack's |
| 7 | `createaddition:electrum_ingot` | `createaddition:crafting/electrum_ingot` | crafting | remove | Engineering `metal_base_materials.js`; IE nugget -> ingot exists |
| 8 | `createaddition:electrum_ingot` | `createaddition:mixing/electrum` | Create mixing | re-point to `i.ingot_electrum` | the only Create-side electrum alloy (IE alloy smelter and arc furnace are the others); D8 |
| 9 | `createaddition:electrum_nugget` | `createaddition:crafting/electrum_nugget` | crafting | remove | IE has its own |
| 10 | `createaddition:electrum_rod` | `createaddition:rolling/electrum_ingot` | CA rolling | remove | zinc pattern (CA rolling removed per metal) |
| 11 | `createaddition:electrum_sheet` | `createaddition:pressing/electrum_ingot` | Create pressing | remove | sheet set, D9 |
| 12 | `createaddition:electrum_wire` | `createaddition:rolling/electrum_plate` | CA rolling | remove | zinc pattern |
| 13 | `createdeco:netherite_nugget` | `createdeco:netherite_nugget_from_netherite_ingot` | crafting | remove | canonical nugget is `create_crush_everything:netherite_shard` |
| 14 | `createdeco:netherite_sheet` | `minecraft:pressing/netherite_sheet` | Create pressing (Create Deco ships it under `minecraft:`) | remove | sheet set, D9 (re-point target `i.plate_netherite`) |
| 15 | `davebuildingmod:steel_block` | `davebuildingmod:rec_steel_block` | crafting | remove | dead_recipe_removal.js; IE steel block is canonical |
| 16 | `davebuildingmod:steel_ingot` | `davebuildingmod:rec_steel_ingot` | crafting | remove | same, IE steel ingot |
| 17 | `vintageimprovements:aluminum_rod` | `vintageimprovements:rolling/aluminum_ingot` | VI rolling | remove | aluminum block of metal_base_materials.js |
| 18 | `vintageimprovements:aluminum_sheet` | `vintageimprovements:pressing/aluminum_ingot` | VI pressing | remove | sheet set, D9 |
| 19 | `vintageimprovements:andesite_rod` | `vintageimprovements:rolling/andesite_alloy` | VI rolling | remove | Engineering, new andesite block in the file |
| 20 | `vintageimprovements:andesite_sheet` | `vintageimprovements:pressing/andesite_alloy` | VI pressing | remove | same |
| 21 | `vintageimprovements:andesite_wire` | `vintageimprovements:rolling/andesite_plate` | VI rolling | remove | same |
| 22 | `vintageimprovements:blaze_spring` | `vintageimprovements:coiling/blaze_rod` | VI coiling | remove | Engineering |
| 23 | `vintageimprovements:brass_wire` | `vintageimprovements:rolling/brass_plate` | VI rolling | remove | Engineering |
| 24 | `vintageimprovements:cast_iron_sheet` | `vintageimprovements:pressing/cast_iron_ingot` | VI pressing | remove | canonical `createdeco:cast_iron_sheet`; D9 |
| 25 | `vintageimprovements:cast_iron_wire` | `vintageimprovements:rolling/cast_iron_plate` | VI rolling | remove | Engineering |
| 26 | `vintageimprovements:constantan_rod` | `vintageimprovements:rolling/constantan_ingot` | VI rolling | remove | Engineering |
| 27 | `vintageimprovements:constantan_sheet` | `vintageimprovements:pressing/constantan_ingot` | VI pressing | remove | D9 |
| 28 | `vintageimprovements:lead_rod` | `vintageimprovements:rolling/lead_ingot` | VI rolling | remove | lead block of the file |
| 29 | `vintageimprovements:lead_sheet` | `vintageimprovements:pressing/lead_ingot` | VI pressing | remove | D9 |
| 30 | `vintageimprovements:netherite_rod` | `vintageimprovements:rolling/netherite_plate` | VI rolling | remove | Engineering |
| 31 | `vintageimprovements:netherite_wire` | `vintageimprovements:rolling/netherite_rod` | VI rolling | remove | Engineering |
| 32 | `vintageimprovements:nickel_rod` | `vintageimprovements:rolling/nickel_ingot` | VI rolling | remove | nickel block |
| 33 | `vintageimprovements:nickel_sheet` | `vintageimprovements:pressing/nickel_ingot` | VI pressing | remove | D9 |
| 34 | `vintageimprovements:refined_radiance_rod` | `vintageimprovements:rolling/refined_radiance` | VI rolling | remove | Engineering; no pack radiance rod |
| 35 | `vintageimprovements:refined_radiance_sheet` | `vintageimprovements:pressing/refined_radiance` | VI pressing | remove | same |
| 36 | `vintageimprovements:refined_radiance_wire` | `vintageimprovements:rolling/refined_radiance_plate` | VI rolling | remove | same |
| 37 | `vintageimprovements:shadow_steel_rod` | `vintageimprovements:rolling/shadow_steel` | VI rolling | remove | same for shadow steel |
| 38 | `vintageimprovements:shadow_steel_sheet` | `vintageimprovements:pressing/shadow_steel` | VI pressing | remove | same |
| 39 | `vintageimprovements:shadow_steel_wire` | `vintageimprovements:rolling/shadow_steel_plate` | VI rolling | remove | same |
| 40 | `vintageimprovements:silver_rod` | `vintageimprovements:rolling/silver_ingot` | VI rolling | remove | silver block |
| 41 | `vintageimprovements:silver_sheet` | `vintageimprovements:pressing/silver_ingot` | VI pressing | remove | D9 |
| 42 | `vintageimprovements:steel_rod` | `vintageimprovements:rolling/steel_ingot` | VI rolling | remove | Engineering, steel |
| 43 | `vintageimprovements:steel_wire` | `vintageimprovements:rolling/steel_plate` | VI rolling | remove | same |
| 44 | `vintageimprovements:uranium_rod` | `vintageimprovements:rolling/uranium_ingot` | VI rolling | remove | uranium block |
| 45 | `vintageimprovements:uranium_sheet` | `vintageimprovements:pressing/uranium_ingot` | VI pressing | remove | D9 |

No ref is a "drop from the list" call: every item has a canonical replacement in the dict, or belongs to a metal the
pack does not have. Removals by id go through NCH `R.bulk('remove', ...)`; the scan reads the live RecipeManager after
every removal, so there are no false positives. After the build, `/recipescan` should report 0 `(output)` refs;
delete `recipes_to_remove.txt` (stale, misleading) in the same change. Changelog only for D8 / D9 if a player route
changes (removals of hidden-item recipes are not player-visible).

## F3: diagnoses

### SQ-POT-04, -04v (`blocks/framed-and-decor #6`): batch fault, not product

Proof: `perf/runs/r1130w2/s62/srv/logs/latest.log` lines 6336 to 6370: the first `/pottest all` pass (row SQ-POT-02)
prints PASS PP-04 for all 8 holders, vanilla flower pot included; the second pass 6 s later (row SQ-POT-04) drops `[]`
everywhere. Cause: `qrun.py` releases a `forceload add` box after the last selected row whose coordinates fall inside
it (`qforceload.py`, docstring lines 36 to 38). SQ-POT-04 is just `pottest all` (the probe's spot, 300 200 300, is
internal), so the `forceload add 290 290 350 310` box of SQ-POT-02 is released before SQ-POT-04 runs. The probe
places blocks into a chunk that is no longer entity-accessible; the dropped ItemEntities are not returned by
`getEntitiesOfClass` (`tools/flower_pot_test/pot_probe.js` lines 75 to 95), so every break reads empty. Same cause
explains r1124fx ("[] on the second pottest") and r1126q.

Fix (POT.qb): SQ-POT-04 starts with `> forceload add 290 290 350 310` and `sleep 5` (its own box, released after it),
or reads PP-04 from the SQ-POT-02 pass. SQ-POT-04v (`cdevtest break` silent, empty log in r1130w2; in r1126q
`broken=true` 0) is not proven: rerun it first in its own boot step; if `broken=false` again, read the BreakEvent
cancel (fake player actor in `TestWorld.breakBlock`). flower_pots.md: record PP-04 as passing (first pass).

### SQ-MELT-01 (`creative-compat-publish #34`): row fault from an intended change

Since commit 64ea788ce (2026-11-28, creative-compat-publish #29) `salt:salt_block` random ticks (Compat
`extraRandomTickBlocks`) and dissolves in water, the changelog's "Salt Dust Blocks did not dissolve in water". In the
row, ice touching the salt melts to a water source first; the salt then dissolves, and the snow block, powder snow and
layer lose their salt neighbor and stay. Passed 2026-11-23, before that change.

Fix (MELT.qb SQ-MELT-01), per ruling U7: two salt cells. Cell A: salt with snow block, powder snow and a layer (no
ice) -> all three air, salt kept. Cell B, at least 3 blocks away: salt with ice -> ice becomes water, then the salt
dissolves (expect it gone, or record). `@pass` text says so. No code change.

### SQ-CWG-06 (`structures/metas #12`): product, cause narrowed, needs one logged repro

The fail is in `MetaStructure.findGenerationPoint` (Creative Worldgen,
`development/creativeWorldgen/src/main/java/com/SaintAlfonzo/creativeworldgen/worldgen/MetaStructure.java` lines 290
to 360): `/place` (vanilla `PlaceCommand`, biome predicate always true) reaches the anchor-less branch; the core part
`minecraft:desert_pyramid` (distance [0,0], tries 1) is built by `generate()` (line 461), which still applies the
part's own biome list and `StructureBiomeRules` (line 462); a core that does not fit fails the whole meta (line 350).
The located desert (`2752 70 6112`) is the desert's nearest edge point to the search origin; the chunk middle
(2760, 6120) can be outside desert. The pack's placement-priority and earth-fill hooks are on `tryGenerateStructure`,
not on `/place`, so they are not the cause. With the meta log off, the run printed no reason.

Fix: (1) repro with the meta log on (Creative Worldgen config, `metaStructures.log`), which prints
"core part ... placed 0 of at least 1" or the real reason; (2) product fix (recommended, owner wants `/place` to
succeed): a `PlaceCommand.placeStructure` mixin sets a forced flag that `generate()` reads to skip the parts' own biome
lists (vanilla `/place` ignores biomes), keeping each structure's own refusal. Row: keep the located desert.

### SQ-IP-15 (`generators-and-tests #50`): row measures the wrong entity

Allurement 3.2.1 `AllurementUtil.repelItem` (bytecode read 2026-12-01) finds the nearest LivingEntity within 5
blocks and moves the item away from it; the mob is never pushed. The golem's 42.58/40.26 in the earlier pass was its
own wandering. Fix (IP.qb): read the item, not the golem:
`> execute as @e[tag=ip15f] at @s unless entity @e[tag=ip15g,distance=..2] run say IP15 fleeting item moved away` and
`expect IP15 fleeting item moved away` (start distance 1.0); add `NoAI:1b` to the golem. `@pass`: "Fleeting item moves
away from the mob". No rerun needed before the edit.

### SQ-VDF-04 (`generators-and-tests #49`): product; same cause as SQ-FF-26

Not a stale dump: the 2026-12-01 dump (`kubejs/exported/recipes/all.csv`) and the r1201w2r2 rerun both lack
`creativedelight:createsequencedassembly/stuffed_zucchini_boat_sequenced_assembly`, while the bowl's
(`stuffed_zucchinis_...`) loads. The boat is the only assembly in `veggiesdelight/recipes.js` (line 106) with a
`{ fill: R.createFluidTag(f.t_milk, 250) }` step; the only other caller of that form, `F.muffinBake`
(`development/creativeDelight/src/main/resources/kubejs_startup/creativedelight/cd_food.js` line 187), has no loaded
muffin assembly either (all.csv: 0 muffin sequenced assemblies; F2's SQ-FF-26, `baking/baked-goods #2`). Assemblies
with `{ fill: Fluid.of(...) }` load (19 golden ones; cd_food.js line 37 documents `Fluid.of`). So `F.assemble` passes the
plain `{fluidTag, amount}` object to `e.recipes.create.filling`, kubejs-create reads it as the empty fluid, and NCH
`createSequencedAssembly` (neoCraftHelper.js line 2470) skips the whole assembly as absent (no log line at the default
level). Fix: decision D10. Tell the F2 agent (SQ-FF-26 shares it).

### Not-simple batch faults (`generators-and-tests #40`)

| Row | Cause | Fix |
|---|---|---|
| SQ-AR-01 | IE blueprint keeps its inputs in `IngredientWithSize[] inputs`; `getIngredients()` is empty, so `rdetail` prints `ingredients=-` | Creative Devtools `TestData.hiddenIngredients` (TestData.java about line 180): read field `inputs`; for an array, each element's `getBaseIngredient()` and `getCount()`, printed `Nx<ingredient>` (also helps other IE recipes) |
| SQ-WCD-04 | the section boots with the pack's `wildCrops = true`; no prep sets it off | move SQ-WCD-04 into its own `@@section` in RD.qb with `@@prep fresh` and `@@prep toml creativedelight-common.toml worldgen wildCrops false` (qrows.py PREP_ACTIONS) |
| SQ-SPF-40 | `PortalFailureHandler.tryFrame` (Creative Magic) converts only frame blocks orthogonally next to the interior; corner 30 -61 70 never turns | check `31 -61 70` (under the ignition point) with `execute if block ... run say SPF40 crying` plus an expect |
| SQ-SPF-52 | the stepstool is a Curios feet item; `item replace ... armor.feet` refuses it | `> curios replace feet 0 qa with creativeequipment:red_stepstool` (Curios 5.1.6.4 has `replace`), then `> curios list qa` or `data get entity qa ForgeCaps` and expect `red_stepstool` |
| SQ-VDF-04 | product (above) | after D10, the row is right as is |
| SQ-FCB-01 | product backlog (F1.5) | row stays strict |

## Build order (by jar)

1. Pack, no jar (`/reload`): `dead_recipe_removal.js` refs 1 to 6, 15, 16; lang `en_us.json` line 16; probe
   `fungi_probe.js`; docs (fungi_delight.md, effects.md); delete `recipes_to_remove.txt`.
2. Creative Engineering (`:creativeEngineering:build`, `installToMods`): `misc_metal_crafts.js` (door, trapdoor
   splashing out; IW -> rusty hand-crafts; comment); `metal_base_materials.js` (steel plate block, D6 blocks, refs 7
   to 14 and 17 to 45).
3. Creative Delight (`:creativeDelight:`): `wild_crops.json` bell pepper; `cd_food.js` `F.assemble` fill fix (D10
   option A, unless it goes into NCH); then `gen_crop_worldgen_table.py`.
4. Creative Common (`:creativeCommon:`), only if D10 lands in NCH.
5. Creative Devtools: `TestData` IE `inputs` (AR-01).
6. Creative Worldgen: CWG-06 after the logged repro.
7. Rows (r1201d): OXD.qb, SPF.qb (-40, -52, -61), POT.qb, MELT.qb, IP.qb, RD.qb (-26, WCD-04 section, FGD-10 text).
   Rerun: SQ-FGD-01, -10, SQ-RD-26, SQ-OXD-14, SQ-SPF-40, -52, -61, SQ-FCB-01, SQ-POT-04, -04v, SQ-MELT-01,
   SQ-CWG-06, SQ-IP-15, SQ-VDF-04, SQ-FF-26, SQ-AR-01, SQ-WCD-04.

## Decisions (recommended first)

- D1 Iron trapdoor splashing: delete like the door (same oxidation conflict) / keep.
- D2 IW cut iron and plate iron (and bars): no rusty counterpart, leave without a hand-craft / map plate iron to DD
  rusty sheet metal plating (+ slab, stairs, vertical slab) / map full blocks to `rusty_iron_block`.
- D2b `rusty_iron_ingot`, `rusty_iron_nugget`, `rusty_sheet_metal` with no source: add them to the removed list / give
  them a source.
- D2c Which IW stages hand-craft: exposed, weathered and rusted (not waxed) / all including waxed / rusted only.
- D3 Rustic member's unused `has_*` biome tags: leave / empty them.
- D4 SQ-RD-26 savanna cotton: record only / larger box with an expect.
- D5 "Compressed steel plate block" = the same block with the 9 <-> 1 recipe / a second block (needs texture and
  owner art).
- D6 Cast iron, constantan, electrum, netherite plate blocks: add the same 9 <-> 1 recipes now / separate row.
- D7 CB Microblock: remove its recipe (saws already removed) / bring microblocks back.
- D8 `createaddition:mixing/electrum`: re-point to IE electrum / remove.
- D9 VI and Create Addition pressing of sheets (refs 11, 14, 18, 24, 27, 29, 33, 41, 45): remove now / re-point to the
  canonical plate (this is the open plate-route question in `metal_base_materials.js`, gap 1).
- D10 Fluid-tag fill steps: A, `F.assemble` (or NCH `createSequencedAssembly`) builds a fill step with a fluid tag in a
  form kubejs-create accepts, and NCH logs a skipped assembly at INFO / B, use `Fluid.of(<milk fluid>, 250)` in both
  callers (loses the `#forge:milk` choice).
- D11 SQ-CWG-06: forced-place flag skipping part biome lists / only move the row's place point inside the desert.
