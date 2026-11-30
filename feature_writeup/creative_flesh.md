# Creative Flesh: the pack's flesh content in one mod

Written 2026-11-29 (plan_creative_flesh.md section 12, phase D1; TODO `mod-integration #47`).

Written for: the owner and agents working on the flesh mods. Own mod `creativeflesh` (development/creativeFlesh,
`creativeflesh-1.0.0.jar`, side both, GPL-3.0-only), package `com.SaintAlfonzo.creativeflesh`. Plan and rulings:
[plan_creative_flesh.md](plan_creative_flesh.md); Flesh That Hates report: [flesh_that_hates.md](flesh_that_hates.md);
the biome: [visceral_heap.md](visceral_heap.md). Test prefix `FTH-` (rows `feature_writeup/testing/rows/FTH.qb`).

## 0. At a glance

<!-- generated:status_index begin open_work sha1=3f7f5528c35e -->
**Open work** (generated from `todo/rows/*.csv` by `tools/status_index.py`; change a row with `tools/todo.py`). Status: 1 open TODO row (Testing 1), 0 Complete.

| Id | Status | Tests | Change |
|---|---|---|---|
| `mod-integration #47` | Testing | SQ-FTH-54, SQ-FTH-55, SQ-FTH-55b, CQ-FTH-55 | Creative Flesh mod: requires Creative Worldgen, Biomes O' Plenty, Flesh That Hates and Biomancy; the Visceral Heap and flesh features turn on only with it |
<!-- generated:status_index end open_work -->

- Requires Creative Common, Creative Compat, Creative Worldgen, Biomes O' Plenty, Architects' Palette, Flesh That Hates
  and Biomancy (all mandatory, AFTER; A2, R1). Flesh That Hates 1.0.1 and Biomancy 2.3.2.0 are untouched jars in
  `mods/`, never nested; both need GeckoLib 3.1.40 (`geckolib3`, already in the pack). Alex's Mobs and Creative
  Engineering stay optional.
- D1 (2026-11-29): the jar is the switch only. It registers nothing and has no mixins yet; it ships the owner's Living
  Flesh art (`assets/biomancy/textures/item/loot/living_flesh.png`, CC BY-NC 4.0 modified, `NOTICE-thirdparty-biomancy.txt`).
- Phases D2 to D7 (FTH removals, items, Harvesting, mobs, conversions, incubators) add their code here
  (plan section 12).

## 1. The gate (A3)

Creative Worldgen keeps the Biomes O' Plenty containment (registry and file allowlist, `visceralheap/`, the
TerraBlender stub) with or without Creative Flesh. Everything that makes the Heap part of the game turns on only while
`creativeflesh` is loaded:

| Part | Where | Switch |
|---|---|---|
| Heap in the Nether layout | `BiomeLayoutTuner.OPTIONAL_NAMESPACES` (Creative Worldgen) | `biomesoplenty` biomes need `biomesoplenty` and `creativeflesh` |
| Surface rule, biome tags (`is_nether`, `is_hot/nether`, `is_dry/nether`, bastion) | `packs/biomesoplenty+creativeflesh/` (Creative Worldgen) | `ModDataPacks`: every mod in the folder name loaded |
| Flesh recipes (crushing, milling, blood, cultivation) | `kubejs/data/creativeworldgen/kubejs/recipes/visceral_heap.js` | `// requires: creativeflesh` |
| Heap Ancient Remains | `loot/loot_config.json` `ancient_corpses.remains` (Creative Loot) | `"requires": ["biomesoplenty", "creativeflesh"]` |
| Flesh walk tiers (spongy, very sticky, wall slide) | `kubejs/data/creativecompat/kubejs/tags/blocktags.js` | `global.has('creativeflesh')` |
| Porous flesh jump factor | `kubejs/startup_scripts/changes/block_properties.js` | `Platform.isLoaded('creativeflesh')` |

Without Creative Flesh the BOP blocks (flesh, porous flesh, tendons, eyebulb, hair, pus bubble, blood) and the Heap
biome stay registered (containment unchanged) but never generate and have no recipes; flesh walks at the 1.00 tier of
the rest of BOP. Their axe, climbable and carver tags stay on (`tags/visceral_heap.js`). New gates: Java checks
`CreativeFlesh.loaded()` or `ModList.get().isLoaded("creativeflesh")` (Creative Worldgen does not compile against
Creative Flesh); KubeJS uses `// requires: creativeflesh`, `global.has('creativeflesh')` or `Platform.isLoaded`;
worldgen data naming it goes in a `packs/<mod>+creativeflesh/` folder.

BiomeLayoutTuner changed with this gate, so the shipped `biome_layout_cache.json.gz` no longer matches (agent note
biomelayouttuner-cache-key.md): the first full-pack boot solves again and rewrites it. Commit that file before a release.

## 2. Build

`./gradlew :creativeFlesh:build --offline`, `:creativeFlesh:installToMods`. Compiles against Creative Common, Compat and
Worldgen and the third-party jars in its git-ignored `libs/` (Flesh That Hates, Biomancy, Architects' Palette; listed in
`development/build_jars.csv`) plus BOP and GeckoLib from `development/creativeCommon/libs/`.

## 3. Licenses

Own code GPL-3.0-only. Flesh That Hates (Academic Free License 3.0) and Biomancy (MIT code, CC BY-NC 4.0 art) are
dependencies, not copied in (plan section 11). Modified art ships under its source license with a notice.

## 4. Tests

| ID | Check | Row |
|---|---|---|
| FTH-54 | Without Creative Flesh: no Heap, no flesh recipes, no log errors, Tendon Whip unchanged | SQ-FTH-54 |
| FTH-55 | With Creative Flesh: loads, Heap pack on, Heap locates; client boots | SQ-FTH-55, CQ-FTH-55 |
| FTH-55b | Flesh That Hates and Biomancy missing: FML names both | SQ-FTH-55b |
