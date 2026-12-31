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
