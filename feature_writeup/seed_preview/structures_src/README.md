<!-- SPDX-License-Identifier: GPL-3.0-only -->
# How the structure trial was made

Snapshot of the programs behind `../structures_trial_*.png` (2026-12-31), the start of the tool in
[plan_structure_placement.md](../../plan_structure_placement.md). Not a maintained tool.

| File | Does |
|---|---|
| `export.py` | One finished clustered world (`pangea.py` of [continents_src](../continents_src/README.md)) to one layer file; run from the instance folder with `LAYERS=<folder>` |
| `layers/seed_*.npz` | Layers of round nine with that patch, read by `tools/structure_map.py`; 1 MB per seed: biome, height, sea, lake, skyland and climate band per 20 blocks; rivers and ridges as lines (z, x), ponds |
| `roll.py` | Every group's grid on those layers. Needs `sim/`, the output folder of `tools/structure_tuning_sim.js`, beside it |
| `stat.py` | Counts, rare members, distances |
| `draw.py` | The pictures |
| `mushroom_islands.patch` | Change to `../continents_src/layout.py` (round nine) for two larger mushroom islands, also near the border; not applied until the owner has seen it (STP-D15) |
| `ocean_count.py`, `ocean_report.py`, `ocean_maps.py` | Counts, distances, depth and coast of every sea structure with today's settings (`../ocean_structures.csv`, `../ocean_structures_34.png`); `ocean_sizes.json` holds 24 built sizes per structure |
| `ocean_depth.py` | Trial of sea depth by the gap between continents (`../ocean_depth_trial.png`); knobs in `KN` |
| `small_islands.py` | More small islands in finished layers, after `special_islands.py`, once per file (STP-225) |
| `ocean_sites.py`, `sea_maps.py` | Everything else in the sea, and its maps of one seed (`../sea_35_*.png`, `../meteorites_35.png`) |
| `kelp_grid.py`, `magma_ruins.py`, `ocean_cabins.py`, `sea_grapes.py` | Sheets of blocks, textures and buildings in `../../renders/structures/` |
| `ocean_ships.py` | Trial of inhabited ships, wrecks and driftwood on seed 35 (`../ships_35_*.png`, counts in `../ships_35.csv`); all values at the top of the file. Needs the region files of `tools/structure_map.py regions` |
