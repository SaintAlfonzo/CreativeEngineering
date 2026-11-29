# Worldgen mod guards and pack-only ids

Found 2026-11-28 on the flesh-mods port instance (no Farmer's, Fungi or Miner's Delight): world creation failed with
`Failed to validate datapack ... Unbound values in registry minecraft:worldgen/placed_feature: [creativeworldgen:wild/...]`
(23 mushroom and cave carrot features).

Cause: Creative Worldgen keeps worldgen that names another mod in `packs/<modid>/` (ModDataPacks, added only while that
mod is loaded), but under the `creativeworldgen` namespace. The worldgen server scripts' guard `modLoaded(id)` checked
only the namespace and always passed `creativeworldgen`, so mushroom_spawns.js wrote biome modifiers naming features
of off packs.

Fix: every guard (`_biome_rules.js`, `wild_flowers.js`, `bee_nests.js`, `mob_spawns.js`) calls
`global.CWG.idLoaded(id)` (startup `cwg_core.js`): namespace loaded, and `ModDataPacks.available(id)` (an id defined
only in packs whose mods are all off is unavailable). New pack-only ids need nothing extra; new guards must use
`global.CWG.idLoaded`, never a namespace check. Meta structure parts (`meta_structures.json`) resolve ids at runtime and
skip missing ones, so they need no guard.

Tests: the Rhino harnesses load the real `cwg_core.js` through `tools/worldgen_test_stubs/CwgStub.java` (same index
over the source `packs/`, mods in `missing=` count as off); `tools/test_mushroom_spawns.sh` step 6 runs with the three
mods missing and fails if any modifier names a gated feature.
