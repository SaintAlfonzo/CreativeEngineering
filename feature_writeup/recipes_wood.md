# Wood recipes: bark from stripping, sawdust, ash, mulch soils, saw shapes, soot

Part of backlog row 20 (recipe progression), split per folder. This one covers `kubejs/data/creativeengineering/kubejs/wood/`. The IE
Sawmill's per-blade recipes (which replace IE's own log and plank sawmill recipes) are in
[engineering.md](engineering.md) 2.1; the composter table in [composting.md](composting.md).

## 0. At a glance

| Part | Status |
|---|---|
| Bark: stripping a log on the Create saw or Farmer's Delight cutting board gives that species' Immersive Weathering bark; bark reattaches for 6 species | DEPLOYED (in the 2026-09-27 initial commit; shipped since 1.0.3) |
| Sawdust (IE wood dust) from logs, planks, stairs, fences, slabs and Create scrap wood; ash, creosote sawdust, wood pellets, mud -> dirt | DEPLOYED; IE plank crushing missing (F1) |
| Compost, fertile soil and nulch from mulches and bark | DEPLOYED |
| Create saw: planks -> every wood shape for 13 species; IE sawmill door and stair recipes removed | DEPLOYED |
| Soot from Sooty Chimneys scraping (75 % / 50 %); torches ×12 from animal fat | DEPLOYED |
| Removed woods: Upgrade Aquatic's river wood merged into oak; its tree is the Mulberry tree (oak trunk, mulberry leaves and vines); Quark azalea wood was merged into oak 2026-11-02 (shipped 1.2.00) and is restored 2026-11-07 (`farming/trees #7`, RW-29) | BUILT 2026-10-22 (KubeJS + datapack; Creative Common `MulberrySapling` in the `mods/` jar of 11:06, md5 b5f60533, and the newer `build/libs` one; not in `server_mods/`); shipped in 1.1.01 (2026-10-22); scratch server PASSED 2026-10-22 (SQ-RW-00 to SQ-RW-04, second bulk run); RW-15, RW-16, RW-18 to RW-20 in game |

- **Pending:** smoked wood (RW-23 to RW-26) and bark leather (RW-27), built 2026-10-30. Scratch r1031 (2026-10-31):
  SQ-RW-23 FAILED: the `#creativecommon:smokable/*` shape tags included Botania, driftwood, crimson and warped.
  FIXED 2026-11-01 (`engineering/dreams-and-desires #10`, owner call): the 13 tags are now an allow-list of the seven
  vanilla overworld woods (oak, spruce, birch, jungle, acacia, dark oak, mangrove), no modded or nether wood;
  SQ-RW-23 to rerun; SQ-RW-25,
  -26, -27 PASSED; SQ-RW-24 (filling fluid amounts) client check pending. D&D woods removed: SQ-RW-28 PASSED. Removed woods (2.6) shipped in 1.1.01; scratch server PASSED 2026-10-22 (SQ-MB, `tools/farm_worldgen_probe.js`); RW-15, RW-16, RW-18 to RW-20 in game. RW-01 to RW-10 have never been run. Findings F1 to F6 (section 4); none needs
  a decision, F1 is a bug.
- **Files to open:** [bark.js](../kubejs/data/creativeengineering/kubejs/wood/bark.js), [sawdust.js](../kubejs/data/creativeengineering/kubejs/wood/sawdust.js),
  [wood_types.js](../kubejs/data/creativeengineering/kubejs/wood/wood_types.js), [ash.js](../kubejs/data/creativeengineering/kubejs/wood/ash.js),
  [removed_woods.js](../kubejs/startup_scripts/removed/removed_woods.js) (+ [server side](../kubejs/server_scripts/wood/removed_woods.js)).
- **Knobs:** CEConfig `[worldgen.systems] mulberrySapling` (2.6). Server scripts (`/reload`); removed woods need a restart.

## 1. Overview

Wood is the first resource every player processes, and the mods each have their own idea of it: Create's saw strips logs
and cuts planks, Farmer's Delight strips logs with an axe on the cutting board and gives generic tree bark, IE's sawmill
does both and gives sawdust, Immersive Weathering adds a bark item per species. The pack routes all of them to one set
of by-products: species bark from stripping, IE sawdust from crushing, and soil and fuel made from those.

## 2. Reference

### 2.1 Bark (`bark.js`)

| Machine | Log -> | Wood -> |
|---|---|---|
| Create saw | stripped log + 50 % bark | stripped wood + 75 % bark |
| Farmer's Delight cutting board (axe) | stripped log + 50 % bark | stripped wood + 75 % bark |
| Cutting board, Quark hollow log | | that species' bark |
| IE sawmill | [engineering.md](engineering.md) 2.1 | |

Species: oak, spruce, birch, dark oak, acacia, jungle, mangrove, crimson, warped, Architect's Palette twisted, Quark
blossom, ancient, azalea, Upgrade Aquatic driftwood (2026-10-23: Abnormals Delight's cutting-board and Create's compat
saw recipes replaced, IW driftwood bark); bamboo on the saw only. Reattach (shapeless bark + stripped log -> log, bark + stripped wood ->
wood, bark + log -> wood) for mangrove, twisted, blossom, ancient, azalea and bamboo, the species that had it before.
Create's, Farmer's Delight's, Quark Delight's and Abnormals Delight's (driftwood) own stripping recipes are removed; FD's tree bark -> paper is removed.

### 2.2 Sawdust and what it makes (`sawdust.js`)

| Input | Create crushing (also millstone) | IE crusher |
|---|---|---|
| Any log, large scrap wood | 2 + 50 % | 3 (logs: see F1) |
| Planks | 1 + 50 % | none (F1) |
| Stairs, fences, medium and small scrap wood | 1 + 25 % | 2 |
| Slab | 75 % | 1 |

- Sawdust or creosote sawdust -> smelt to ash.
- 3 mud + sawdust -> 4 dirt.
- Creosote sawdust: spout or Bottler, 250 mB creosote per sawdust.
- Wood pellets: 4 sawdust + 4 creosote sawdust -> 4 by hand, 6 by mixing.
- Create's scrap wood crushing and FD's compost from rotten flesh and from tree bark are removed.

### 2.3 Soils

| Output | By hand | By mixing |
|---|---|---|
| Compost ×1 | dirt + 3 brown mulch (or bark) + 3 bone mulch + 2 waste mulch | dirt + 2 brown mulch (or bark) + 2 bone + 2 waste |
| Fertile soil ×6 | 3 rich soil + one of each mulch (brown or bark, bone, waste, green, fungus, fertilizer) | 2 rich soil + the same |
| Fertile soil ×3 | 3 rich soil + 3 of one base mulch (brown or bark, bone, waste) + green, fungus, fertilizer | 2 rich soil + the same |
| Fertile soil ×1 | 3 rich soil, shapeless, hand only (2026-11-07, `farming/crops #41`) | none |
| Nulch block ×6 (Immersive Weathering) | 3 netherrack, 2 scales, ash, magma cream, nether wart, blaze powder | 2 netherrack, 1 scale, the rest |

Immersive Weathering's mulch block and nulch block recipes are removed. The mulches are `#forge:mulch/*`.

### 2.4 Saw shapes (`wood_types.js`)

The Create saw cuts planks into every shape for the 13 species: vertical planks, stairs, fence, fence gate, door,
trapdoor, ladder, button, pressure plate, sign, railing (1 each), slab and vertical slab (2 each). Shapes a species lacks
are `i.na` in the table and skipped. IE's sawmill door and stairs recipes for the 9 vanilla species and Quark Engineering's
slab, log, door and (since 2026-10-23) stairs sawmill recipes for the Quark three are removed (F5); its bookshelf
recipes stay.

### 2.5 Soot and torches (`ash.js`)

- Sooty Chimneys: scraping a dirty chimney with an axe gives Immersive Weathering soot: 75 % for brick, cobblestone, mud
  brick and stone brick chimneys, 50 % for copper, iron and terracotta (the mod's own recipes replaced).
- 12 torches from animal fat over a stick; Delightful's torch from animal oil bottle removed.

### 2.6 Removed woods (`removed_woods.js`)

A removed wood is merged into oak with the item merge system ([item_merges.md](item_merges.md)): every block, item and
other mod's variant of it is listed as purged id -> oak twin in `startup_scripts/removed/removed_woods.js`
(`global.removedWoods`), which joins `global.itemMerges` and `global.removedItems`. So the purged items are hidden in
JEI, lose their tags, drop their oak twin as loot (old placed blocks too), and turn into it in a player's inventory.
`server_scripts/wood/removed_woods.js` first removes every recipe that makes a purged item (one OR-filter pass), so the
merge's input swap is all that runs on the rest and no duplicate oak recipes appear. Reuse it for the next wood
(driftwood, C&C azalea): one more key in `global.removedWoods`.

**River (Upgrade Aquatic), 2026-10-22, recipes/wood #3.** 92 ids: UA's 28 (logs, woods, planks and shapes, boards,
bookshelf, ladder, chests, posts, beehive, 4 boats), Every Compat's 57 (Another Furniture, Architect's Palette,
Beautify, Create windows, Decorative Blocks, Handcrafted, Lightman's Currency, Quark, Storage Drawers, Twigs),
Dramatic Doors' 2, Supplementaries' 2, Supp Squared's item shelf, Abnormals Delight's cabinet and Immersive
Weathering's bark. Twins: the same shape in oak from the same mod (Every Compat's per mod); bookshelf, ladder,
beehive, UA's chests -> vanilla; UA boards -> Architect's Palette oak boards; the large and furnace boats -> Boatload's
oak ones; the item shelf -> Supplementaries' (oak). Every Compat keeps registering the river blocks
(`config/everycomp-wood_types.toml` unchanged), so worlds that hold them don't lose blocks. Since the block cut (2026-12,
perf.md) Every Compat's 57 are no longer registered; old worlds get the driftwood twin (`swaps/block_cuts.json`).

The tree stays and is the **Mulberry tree**: river leaves, sapling, leaf pile, carpet, hedge and Immersive Weathering's
leaf pile are renamed Mulberry (`namechanges.js`; the potted sapling in `name_rules.json`). Its trunk is oak:
`development/creativeWorldgen/src/main/resources/packs/upgrade_aquatic/data/upgrade_aquatic/worldgen/configured_feature/river_tree.json` overrides UA's configured feature (UA's
`RIVER_TREE_CONFIG` with an oak log trunk: straight trunk 3+1+1, blob leaves radius 0). UA's placement
(`trees_river`, every `#minecraft:is_river` biome) is overridden by
`development/creativeWorldgen/src/main/resources/packs/upgrade_aquatic/data/upgrade_aquatic/worldgen/placed_feature/trees_river.json`: 8 tries per chunk (UA: 1, plus 2 in half the
chunks, about 2), same filters (dry column, OCEAN_FLOOR heightmap, biome), and its feature still hangs mulberry vines under 1 leaf in 6
(they need leaves or logs above, so oak is fine). The sapling: UA's `RiverTreeGrower` returns the built-in holder, which
the datapack doesn't reach in 1.19.2, so Creative Common `MulberrySapling` swaps it on Forge's `SaplingGrowTreeEvent` for
the datapack copy. Switch `[worldgen.systems] mulberrySapling` (off: UA's tree with river logs, which drop oak). The
mulberry hedge's recipe read `#upgrade_aquatic:river_logs` (empty now) and is re-added with an oak log (x2).
Leaf support (2026-11-02, `farming/trees #4`): Separated Leaves ships a rule for the river leaves that counts only
`#upgrade_aquatic:river_logs` as their log, so Mulberry Leaves on the oak trunk had no log in range and decayed (the
pack's leaf decay reads the same rules). The pack overrides that rule in
`kubejs/data/upgrade_aquatic/separated_leaves/river.json`: logs `#upgrade_aquatic:river_logs` and `#minecraft:oak_logs`.
Mulberry leaves still do not connect through other leaves (the rule's `leaves` list is unchanged). `/reload`; already
placed leaves recheck on their next block update or tick.

**Quark azalea wood: removed 2026-11-02 (`farming/trees #5`, shipped 1.2.00), restored 2026-11-07 (`farming/trees #7`).**
The removal turned Quark's `Azalea Wood` module off (oak trunk on the azalea tree) and merged 100 azalea wood ids into
oak (`removedWoods.azalea`: Quark's 27, Every Compat's 46, Lightman's Currency's 20, Dramatic Doors' 2, Supplementaries' 2,
Supp Squared's shelf, Abnormals Delight's cabinet, Immersive Weathering's bark), hid the six Railways azalea tracks and
pulled the three azalea racks from Creative Delight. Owner 2026-11-04: the removal was hasty, restore it. The restore
reverses all of it: module back on in `config/quark-common.toml` (backup in `configs_edited/root_config/` and the
CreEngServer mirror), so Quark puts its azalea log back as the azalea tree's trunk (`TreeFeatures.AZALEA_TREE`);
`removedWoods.azalea` and the six tracks are gone from `removed_woods.js` (Creative Common), so nothing is hidden,
tag-stripped, loot-swapped or turned into oak any more; the azalea rows are back in `wood_types.js`, `bark.js`,
`engineeringtags.js`, `fabric.js` (Creative Engineering scripts) and the CD `kitchen.js` rack list, and `azalea` is back
in Creative Delight's `RackWoods`, `ArtRecipes.PLANKS` (`quark:block/azalea_planks`) and `tools/gen_cfb_racks.py`
(`creativedelight:azalea_spice_rack`, `_tool_rack`, `_fruit_basket`, dict keys in `item_dict.js`; never released, so no
id swap). The merge was KubeJS only (pack group: recipes, loot, inventory), no world-side swap, so items already turned
into oak stay oak (owner Q11) and placed azalea blocks drop themselves again. The jar sawmill jsons for azalea were never
deleted and come back once the output purge stops naming them. Generated lists (`item_physics_families.json`,
`wthit/silk_touch_blocks.json`) were never regenerated during the removal and still name azalea wood; the next
`/dumpall` + `/cdevgen` keeps them in step. Restart (startup list, Quark config, three jars). Test RW-29.

**D&D woods (2026-10-31).** Create: Dreams & Desires rose, rubber and spirit wood have no source: the jar has no tree, sapling,
leaves or worldgen, no recipe or loot table outputs their logs, and nothing in the pack adds one (creative only). The three
sets are merged into oak the same way as river (`removedWoods.rose / rubber / spirit`, 82 ids each): the D&D blocks, Every
Compat variants, Supplementaries and Supp Squared signs and shelves, plus the Immersive Weathering bark (-> oak bark). Their
Railways tracks (18 ids, no oak twin) are only hidden and their recipes removed (`global.removedWoodTracks`). Smoked wood stays
(it has its own recipe, RW-23). Tests RW-28 and SQ-RW-28. TODO `engineering/dreams-and-desires #4`. Rose is cut whole
since `performance-and-server #44` (perf.md 11.4): its blocks, tracks and the other mods' rose variants never register, so
`removedWoods.rose` is gone and saves swap them to the same oak twins.

**Finding (scratch run 2026-10-22, SQ-RW-04): river trees almost never generate.** The override works through the
holder (UA's `trees_river` grew 90 river leaves, 21 oak logs, 0 river logs), but worldgen placed no river tree at three
sampled rivers: the feature needs dry land inside the river biome, and the samples had none (0 dry columns in 25 x 25).
Natural Mulberry trees are therefore rare (UA's placement, not the merge). Since then the try count is 4x (above); river biomes with no
dry land still get none, since the tree needs an open, dry column on sapling ground. The driftwood half of the cleanup is still
open: TODO `structures/contents #2`.

### 2.7 Washing to driftwood (1.4.0)

76 wooden forms (1188 items) wash into their driftwood version: one item tag (`creativeengineering:washes_to_driftwood/<form>`)
and one washing recipe per form. Not washed: storage drawers, beehives, Lightman's Currency traders and shelves, Redeco and
Storage Delight furniture. A washed item loses its name and other item data. Forms that had no driftwood recipe got one:
Handcrafted board (Create saw) and cupboard, the beehive (driftwood boards and honeycomb), and the Upgrade Aquatic boards
and Every Compat posts 1 to 1 from their twin and back. The four Lightman's Currency items have none.

## 3. What the pack changes

Species tables (`species`, `compatSpecies`) drive `R.bulk('remove' | 'createSaw' | 'fdCutting' | 'shapeless', ...)`. Ids
are NCH's generated ones, so they ignore counts (F1).

## 4. Limits and decisions

### Findings (2026-10-18)

- **F1.** FIXED 2026-10-19 ([plan_1.0.9.md](plans_archive/plan_1.0.9.md)). **IE crusher: planks have no recipe and logs probably give 2, not 3.** `sawdust.js` line 28 is
  `R.ieCrushing(Item.of(i.sawdust, 2), i.any_log, e)` where the pattern (and the Create line above it) says planks. NCH ids
  ignore counts, so both log recipes get the same id and the later one (2) most likely replaces the 3. Fix: `i.any_planks`.
  Check with RW-03.
- **F2. Soot scraping is raw code:** `ash.js` uses `e.remove` and `e.custom({type: 'sootychimneys:soot_scraping', ...})`
  directly; an NCH helper would fit the rule. The file is named for ash but holds soot and torches.
  FIXED 2026-10-27: `R.axeScraping(..., { soot: true })` and `R.remove`, chimneys in the item dict (pack_hygiene.md 14, PH-05).
- **F3. Define-once:** `ash.js` defines `i.any_animal_fat` locally (not in `item_dict.js`); `item_dict.js` itself defines
  `i.mulch_brown` four times and `i.any_bark` twice (same values).
- **F4. Twisted wood:** its cutting-board recipe is added without removing an original ("the original also had a bug
  here"), and it has no sawmill removal (`sawmill: false`); check JEI for a duplicate. Jar check 2026-10-21: no mod
  in the pack ships a twisted cutting-board recipe and IE has no twisted sawmill recipe, so there is no duplicate; the
  real one is IE's 7 vanilla `stripped_<x>_log` sawmill recipes next to the pack's identical ones
  ([briefs/recipes_wood.md](briefs/recipes_wood.md) #1). FIXED 2026-11-21 (TODO `recipes/wood #1`): the 7 IE ids join the
  sawmill removal list in `bark.js` (the pack's `creativeengineering:sawmill/stripped_<x>_log-<x>_planks` JSONs give the
  same 6 planks + wood dust, so nothing loses a recipe); the twisted comment is rewritten. RW-32.
- **F5.** FIXED 2026-10-23 (TODO `recipes/wood #2`): stairs removal added, driftwood bark done, comments rewritten;
  the `sawdust.js` note stays with `farming/composting #2`. **Leftover comments:** `wood_types.js` "(whatever the 4th line is below this)" (it is Quark Engineering's
  `sawmill/<name>/<name>_stairs`, still not removed); `sawdust.js` "Integrate nulch,
  move to compost file" ([composting.md](composting.md) F4); `bark.js` "Replace FD bark recipes with IW" only removes
  paper.
- **F6. Sawdust everywhere:** every wooden item in the shape tags crushes to sawdust, so any modded stairs or fence in
  `#minecraft:wooden_*` does too; intended.

### Known limits

- **Bark only 50-75 %** per log by machine; the axe in hand (vanilla stripping) gives none.

### Rejected options

- **FD's generic tree bark:** one bark item per species matches Immersive Weathering's blocks and the reattach recipes.

### Planned from the scratchpad (2026-10-24)

- [TODO](todo/todo.csv) `recipes/wood #4`: any tree bark ferments into leather (new recipes). Open: machine (Vintage Pickling Jar,
  recommended, or the Brewin' keg) and the bark count per leather. Plan: [recipes_wood](briefs/recipes_wood.md).
- [TODO](todo/todo.csv) `recipes/materials #7`: ferns count as grass, tall ferns as tall grass, and leaves match in many crafts.
  Today only the `forge:mulch/green` tag (grass, tall grass, fern, large fern; `wood_tags.js`) treats them alike. Open: which crafts.
  Plan: [recipes_materials](briefs/recipes_materials.md) `materials #7`.

## 5. File map

- [server_scripts/wood/](../kubejs/data/creativeengineering/kubejs/wood/): `bark.js`, `sawdust.js`, `wood_types.js`, `ash.js`,
  `removed_woods.js`.
- Removed woods: [startup_scripts/removed/removed_woods.js](../kubejs/startup_scripts/removed/removed_woods.js) (lists; keys in
  `item_dict.js` section "removed woods"), `development/creativeWorldgen/src/main/resources/packs/upgrade_aquatic/data/upgrade_aquatic/worldgen/configured_feature/river_tree.json`,
  Creative Common `worldgen/MulberrySapling.java` (+ `CEConfig` / `WorldgenConfig` `mulberrySapling`), names in
  `client_scripts/namechanges.js`.
- Related: [engineering.md](engineering.md) (sawmill), [composting.md](composting.md) (composter, mulch in the table).

## 6. Offline checks

None.

## 7. In-game test suite

- [x] **RW-01 Saw bark:** an oak log on the Create saw -> stripped oak log, about half the time oak bark. *2026-12-04 scratch server PASSED (r1204, SQ-W2D-09).*
- [x] **RW-02 Cutting board:** a spruce wood on the cutting board with an axe -> stripped spruce wood + spruce bark 3 times
  in 4. *2026-12-04 scratch server PASSED (r1204, SQ-W2D-09).*
- [ ] **RW-03 IE crusher (F1):** an oak log -> note 2 or 3 sawdust; oak planks -> note whether accepted.
- [x] **RW-04 Crushing wheels:** 10 planks -> about 15 sawdust; a millstone takes them too. *2026-12-04 scratch server PASSED (r1204, SQ-W4D-03).*
- [x] **RW-05 Reattach:** mangrove bark + stripped mangrove log -> mangrove log; oak bark + stripped oak log -> nothing. *2026-12-04 scratch server PASSED (r1204, SQ-W2D-09).*
- [x] **RW-06 Creosote sawdust:** spout 250 mB creosote on sawdust -> creosote sawdust; mix 4 + 4 -> 6 wood pellets. *2026-12-04 scratch server PASSED (r1204, SQ-W2D-09).*
- [x] **RW-07 Soils:** mixer recipe for compost and fertile soil ×6 -> as 2.3. *2026-12-04 scratch server PASSED (r1204, SQ-W2D-09).*
- [ ] **RW-32 One stripped-log sawmill recipe (F4):** JEI on a stripped oak or mangrove log in the IE sawmill -> one recipe (6 planks + wood dust), not two (SQ-RW-32).
- [ ] **RW-31 Rich soil to fertile soil:** 3 Rich Soil anywhere in the crafting grid -> 1 Fertile Soil; JEI shows it beside the mulch recipes.
- [x] **RW-08 Saw shapes:** blossom planks on the saw with a filter -> each shape in JEI, slabs ×2. *2026-12-04 scratch server PASSED (r1204, SQ-W3D-03).*
- [x] **RW-09 Soot:** scrape a dirty brick chimney with an axe 20 times -> about 15 soot. *2026-12-04 scratch server PASSED (r1204, SQ-W2D-09).*
- [x] **RW-10 Torch:** animal fat over a stick -> 12 torches. *2026-12-04 scratch server PASSED (r1204, SQ-W2D-09).*
- [ ] **RW-15 River set gone [game: JEI and names; the startup log lines: scratch server PASSED 2026-10-22, SQ-RW-00, 92 purged, no recipe makes one]:** JEI search `river` -> only Mulberry Leaves, Mulberry Sapling, Pile of Mulberry Leaves,
  Mulberry Leaf Carpet, Mulberry Hedge, Mulberry Leaf Pile (IW); the hedge recipe takes river leaves over an oak log (x2).
  The startup log shows `[removedWoods] 1 woods merged into oak` and no `[item_dict] Missing` line for river or oak ids.
- [ ] **RW-16 Mulberry tree [feature: scratch server PASSED 2026-10-22, SQ-RW-01, SQ-RW-04 through the holder / game: new chunks rarely have a river tree, see the 2.6 finding; driftwood half open, TODO `structures/contents #2`]:** `/place feature upgrade_aquatic:river_tree` on grass -> oak trunk, mulberry leaves, some
  mulberry vines; new chunks along a river show the same trees, about 4x as many as before on river banks (8 tries per
  chunk); `zfw rivertrees R` on a river with dry banks places some.
- [x] **RW-17 Mulberry sapling [scratch server PASSED 2026-10-22, SQ-RW-02, switch off gives river logs]:** bone-meal a Mulberry Sapling -> the oak-trunk tree (Creative Common `MulberrySapling`).
- [ ] **RW-18 Old river items [block drops: scratch server PASSED 2026-10-22, SQ-RW-03, x5 each]:** `/setblock ~ ~ ~ upgrade_aquatic:river_log` and break it -> an oak log;
  `/give @s upgrade_aquatic:river_planks 4` -> 4 oak planks in the inventory; same for river bark, a river cabinet and a river fence
  picked up from the ground. Not a grid craft: the swap runs on `PlayerEvents.inventoryChanged` (any filled slot of the player
  inventory that changes, and every filled slot at login; `server_scripts/other/item_merges.js`). River planks in a chest stay river planks
  until a player takes them. Every Compat's river items (`everycomp:hc/upgrade_aquatic/river_chair`) are not registered since the
  block cut ([perf.md](perf.md)): an old world's become the driftwood ones at load (PF-43).
- [ ] **RW-19 Mulberry names [game]:** the river leaves, sapling, potted sapling, leaf pile, carpet, hedge and the IW
  leaf pile show as Mulberry (Mulberry Leaves, Mulberry Sapling, ...) in hand, JEI and WTHIT; no "River" name left.
- [ ] **RW-20 Hedge recipe [scratch server PASSED 2026-10-22, SQ-RW-00, one recipe, oak log, x2 / game]:** JEI shows one Mulberry Hedge recipe: Mulberry Leaves over an
  Oak Log -> 2; `upgrade_aquatic:river_hedge` (the old recipe id) is gone.
- [ ] **RW-21 Driftwood bark:** a driftwood log on the cutting board with an axe -> stripped driftwood log, about half
  the time Driftwood Bark (no Tree Bark); driftwood (wood) -> 75 %; the same on the Create saw. JEI shows no Abnormals
  Delight driftwood cutting recipe.
- [ ] **RW-22 Quark stairs:** JEI -> blossom planks stairs -> U: no Quark Engineering sawmill recipe back to planks.
- [ ] **RW-23 Smoking:** *r1031 FAIL (SQ-RW-23), allow-list fix 2026-11-01, rerun.* oak, spruce and mangrove: log, wood, stripped, planks, stairs, door in a smoker (or Create fan with a Smoking Sail) -> the smoked version; all 13 shapes show a recipe in JEI listing only the seven vanilla overworld woods; crimson, warped, a Quark wood (azalea), Botania and driftwood planks are not accepted; a smoked log does not smoke into itself, vertical / polished planks are not accepted.
- [ ] **RW-24 Create filling:** oak planks + 125 mB creosote under a spout -> treated wood; spruce planks the same; smoked planks with 100 mB -> treated wood.
- [ ] **RW-25 IE bottling:** the same three cases in the Bottling Machine; smoked planks with 100 mB works, oak planks with 100 mB does not.
- [ ] **RW-26 No overlap:** JEI shows smoked planks only in the 100 mB recipes, and the createaddition recipe is gone.
- [ ] **RW-28 D&D woods gone [game]:** JEI search `rose`, `rubber`, `spirit`: no log, wood, planks, door, Every Compat furniture, sign, track or bark of those woods (rose gold, rose quartz, raw rubber and rubber blocks stay); the item list has no D&D bark. `/give @s create_dd:rubber_planks 4` gives 4 oak planks. Startup log: `[removedWoods] 3 woods merged into oak` (rose is cut whole, PF-121), no `[item_dict] Missing` line.
- [ ] **RW-27 Bark leather:** 4 bark (mixed species, also crimson scales and driftwood bark) + salt in the Pickling Jar -> 1 leather after 2400 ticks; non-bark logs do nothing.
- [ ] **RW-29 Azalea wood restored [game, after restart]:** JEI search `azalea`: Quark azalea log, wood, planks and
  shapes, door, boat, chest, sign, Every Compat furniture, Lightman's Currency displays, Railways azalea tracks,
  Immersive Weathering azalea bark and the Azalea Spice Rack, Tool Rack and Fruit Basket are listed, with recipes
  (planks from the log, sawmill, rack from azalea slabs). `/place feature minecraft:azalea_tree` and bone meal on an
  azalea bush: azalea log trunk. A Quark azalea log from `/give` stays an azalea log. An oak log made from azalea during
  the removal stays oak. The racks show azalea planks art.
- [ ] **RW-30 Mulberry leaves on oak [game]:** `/place feature upgrade_aquatic:river_tree` (or bone-meal a Mulberry Sapling),
  wait 2 minutes: no Mulberry Leaves decay. Break one leaf next to the trunk: the rest stay. Break the trunk: the leaves
  decay as other leaves do.

### 1.4.0 build tests (open)

Drafted rows, linted and dry-run only; none has run. Boot groups, setup and rigs: the
[draft READMEs](todo/build_1_4_0/tests_draft/README.md) of steps 1 to 6. Each line names its draft batch, which holds the setup.

- [ ] **RW-35:** ([a_data.qb](todo/build_1_4_0/tests_draft/a_data.qb)) Driftwood: 76 washing recipes, one per form, no item in two forms, the set craftable. Action: `/dumpfood`; `recipe_check.py driftwood`; `/dumptags item`; the `washes_to_driftwood` tags compared. Expected: every form washes into its driftwood item; the tags hold about 1188 items, none twice, no driftwood item, no storage drawer, beehive or coin trader.
- [ ] **RW-36:** ([a_data.qb](todo/build_1_4_0/tests_draft/a_data.qb)) Cherry, ancient, azalea, blossom and twisted: saw, bark, board and cupboard recipes. Action: `/dumpfood`; `recipe_check.py wood`; the IE sawmill recipes of cherry listed. Expected: the 34 listed recipes exist with their counts; IE sawmill makes cherry planks and the shapes by blade.
- [ ] **RW-37:** ([a_live.qb](todo/build_1_4_0/tests_draft/a_live.qb)) Encased Fan washing turns wood into driftwood, form by form. Action: four glass lanes: motor, Encased Fan, a water source, a stack on the ground in the stream (oak planks, spruce stairs, birch doors, dark oak trapdoors); 600 ticks; items read. Expected: every stack is the driftwood item of its own form, count kept.
- [x] **CQ-RW-38:** ([k_food.qb](../tools/scratch_query/batches/r0101/k_food.qb)) Wooden Water Bucket in the water bucket recipes, driftwood by washing, cherry in the sawmill. Expected: the Wooden Water Bucket has a crafting tab; driftwood planks have a washing tab; cherry planks have a sawmill recipe. (TODO `recipes/wood #5`) *2027-01-01 scratch client PASSED (r0101, CQ-RW-38).*

## 8. History

- By 2026-09-27 (initial git commit): the folder as it is; shipped with 1.0.3. Unchanged in git since.
- 2026-10-18: this writeup; findings F1 to F6; tests RW-01 to RW-10. No code changed.
- 2026-10-19: F1 fixed, `sawdust.js` crushes `i.any_planks` in the IE crusher ([plan_1.0.9.md](plans_archive/plan_1.0.9.md)). RW-03 checks it.
- 2026-10-22: removed woods (2.6), river wood merged into oak, the river tree renamed Mulberry with an oak trunk
  (datapack + Creative Common `MulberrySapling`). Tests RW-15 to RW-18.
- 2026-10-22 (doc audit): jar state corrected (`MulberrySapling` is in the `mods/` jar since 11:06); all 92 river ids
  in `item_dict.js` are in the removed list (checked); tests tagged scratch / game; RW-19, RW-20 added; scratch
  probe `tools/farm_worldgen_probe.js` (`zfw mulberry`, `zfw loot`, `zfw count`).
- 2026-10-22 (second bulk run): SQ-RW-00 to SQ-RW-04 PASS on the scratch server; RW-17 done. SQ-RW-04 found that
  river trees almost never generate (no dry land in the sampled river biomes, 2.6 finding); probe `zfw rivertrees R` added.
- 2026-10-22: `trees_river` placed feature overridden, 8 tries per chunk (was about 2), 4x the Mulberry trees by rivers.
- 2026-10-23: F5 fixed (`recipes/wood #2`): Quark Engineering stairs sawmill recipes removed, driftwood added to
  the bark species. Tests RW-21, RW-22. Not run in game.
- 2026-10-24: planned `recipes/wood #4` and `recipes/materials #7` added; no code changed.
- 2026-10-30: `server_scripts/wood/smoked_wood.js`: smoking recipes (200 ticks) for the 13 Dreams & Desires smoked blocks from
  any wood of the same shape (tags `creativecommon:smokable/<shape>`, built in `wood_tags.js` from the vanilla / forge wood tags,
  minus smoked, polished, vertical, beams, Botania woods); createaddition's treated-wood filling replaced by the same recipe over new tag
  `creativeengineering:unsmoked_planks` (125 mB), IE bottling mirror (125 mB), and smoked planks 100 mB in Create and IE.
  Smoked wood had no source before. Tests RW-23 to RW-26. Not run in game.
- 2026-10-30: `recipes/wood #4` built in `server_scripts/wood/bark.js`: Pickling Jar, 4 `#immersive_weathering:bark` + salt -> leather, 2400 ticks (`leather_from_bark`). RW-27; not run in game.
- 2026-11-01: `engineering/dreams-and-desires #10`: the 13 `creativecommon:smokable/<shape>` tags in `wood_tags.js`
  are built from an allow-list (item_dict keys of oak, spruce, birch, jungle, acacia, dark oak, mangrove) instead of the
  vanilla / forge wood tags minus exclusions; Botania, driftwood, Quark and every other modded wood and crimson / warped
  no longer smoke. RW-23 rewritten. `/reload`; not run in game.
- 2026-11-02: `farming/trees #5`: Quark azalea wood removed (module off, 100 ids merged into oak, 6 tracks hidden, azalea racks pulled
  from Creative Delight); the azalea tree has an oak trunk again, its leaves and flowers stay (owner, 2026-11-02). `farming/trees #4`: Separated Leaves rule for Mulberry Leaves also accepts oak logs
  (`kubejs/data/upgrade_aquatic/separated_leaves/river.json`). RW-29, RW-30; not run in game.
- 2026-11-07: `farming/trees #7`: azalea wood restored (reverses `farming/trees #5`; Quark module on, `removedWoods.azalea`
  and the six tracks dropped, rows back in the wood scripts, azalea racks back in Creative Delight). Items already turned
  into oak stay oak (owner Q11). RW-29 rewritten; not run in game.
- 2026-11-07: 3 Rich Soil craft 1 Fertile Soil, shapeless, hand only (`sawdust.js`, `farming/crops #41`, plan_farming_cooking_batch A7). RW-31.
- 2026-11-21: F4 fixed: IE's 7 vanilla stripped-log sawmill recipes removed, twisted cutting-board comment corrected (`bark.js`); Organic Compost dirt slot = `#creativedelight:compost_dirt` (`sawdust.js`, `farming/composting #5`). plan_owner_rows_1120.md G3. RW-32.

Scratch run r1126q (2026-11-26, [scratch_run_2026-11-26.md](testing/scratch_run_2026-11-26.md) 7.2): SQ-RW-24 PASS.
