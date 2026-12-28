# wild-flowers-system

> Wild flower tuning: wild_flowers.json (Botania palettes per biome, pack flower patches, existing-feature scale/remove, Flower Patch share/sizes) applied by worldgen/wild_flowers.js; flowers.md (FL-); Creative Common switch source only

Moved from agent memory 2026-11-16 (last edited there 2026-10-08). Repo status docs win over any status line here.

Writeup: [flowers.md](../flowers.md) (tests FL-), generated report `flowers_by_biome.md`, test
`tools/test_wild_flowers.sh`. Config `kubejs/generation_scripts/worldgen/wild_flowers.json`, applied by
`kubejs/server_scripts/worldgen/wild_flowers.js`.

- After changing a flower feature or updating mods, rerun `tools/gen_wild_flowers.py`: existing features are rebuilt
  from its `flower_features.json` snapshot (KubeJS can't read jars), so the old version stays live otherwise.
- Keep all 16 Botania colors findable (check sections 1 to 3 of the report).

Related: [vegetation-worldgen-system](vegetation-worldgen-system.md), [iw-soil-wild-plants](iw-soil-wild-plants.md), [moobloom-variants](moobloom-variants.md).
