<!-- SPDX-License-Identifier: GPL-3.0-only -->
# How the continent pictures were made

Snapshot of the programs behind `continent_*.png`, `seeds_16.png` and `feature_mode_trial.png` (2026-12-30), kept because [plan_continents.md](../../plan_continents.md) section 3 has to give the same result.
Not a maintained tool; they ran in a scratch folder, and the paths in `lib.py` need setting before a new run.

| File | Does |
|---|---|
| `Cont.java` | Continentalness for any seed with Minecraft's noise classes, Tectonic's curve included |
| `links.py` | Thin land (`opened`) and the strips that join two bodies (`links`) |
| `wide.py` | Settings C and D (`SET`), the minimum distance between landmasses |
| `isl.py` | Clumped islands (`base`, `clump`); strengths in `islsheet.py` (`Q`) |
| `lib.py`, `draw2.py`, `look.py`, `islsheet.py` | Shared parts and drawing |
| `climate.py` | Reads the pack's own worldgen files and works out climate, rough height and biome for any seed; run alone, it checks itself against the world dump |
| `names.py`, `seeds16.py` | The noises needed, and the sheet of 16 seeds (`../seeds_16.png`) |
| `bed.py` | Ground height across a river line, by distance from the coast and the mountains |
| `dunes.py`, `dz.py`, `dunepic.py` | Dunes: check that the world has none, where each rule would place them, the picture `../dunes_two_kinds.png` |
| `route.py` | New water: lakes, river routes, ponds; the knobs are in `KN` and `WET` |
| `routepic.py`, `routesheet.py`, `routecmp.py`, `routestat.py` | Its pictures (`../rivers_new.png`, `../rivers_compare.png`) and measurements |
| `bigger.py`, `merge.py` | Larger landmasses in the same places, and the check that none join |
| `grounds.py`, `routebig.py` | The four new seeds and the larger continents (`../rivers_seed_*.png`) |
| `oceans.py` | Ocean biome shares of the 16 seeds, new and today |
| `feat.py` | The feature mode trial (`../feature_mode_trial.png`) |

`climate.py` and `seeds16.py` also need the jars of Tectonic and Terralith unpacked, and the biome colors of `../biome_colors.csv`.
