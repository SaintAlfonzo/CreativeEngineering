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
| `dij.c` | The route search of `route.py`; build with `gcc -O2 -shared -fPIC -o dij.so dij.c -lm` |
| `sea.py`, `calib.py` | Gradual sea floor, and the distance that makes 35 % of it deep |
| `coast.py`, `apart.py` | How much of the rivers runs along the coast, and how far they are from each other |
| `bigger.py`, `merge.py` | Larger landmasses in the same places, and the check that none join |
| `grounds.py`, `routebig.py` | The four new seeds (`../rivers_seed_*.png`) |
| `routewide.py`, `contours.py` | The wide maps (`../wide_seed_*.png`), one landmass at a time; the lines of the mountain chains |
| `scan.py` | Looks for random seeds with a compact continent at 0, 0 that ends inside the border |
| `fine.py`, `finepic.py` | One seed in detail (`../seed_21_*.png`): one point per 10 blocks, then the continent sizes, biome colors and detailed map |
| `waterpic.py` | Biome colors with only rivers, lakes and the ponds at the end of a river (`../seed_22_biomes_water.png`); run `fine.py` for the seed first |
| `colors.py`, `tops.py` | The biome colors (`COL`); `seeds16.py` looks for them in a folder `viz` next to the programs' folder |
| `bounds.py` | The clustered world (`BOUNDS=1`, off by default): pull on land near the border, breaks and cracks, climate lines, deep sea along the border, river weights by biome group |
| `areas.py`, `own.c` | Biome areas that end at ranges, water, climate lines and rivers (`AREA`, `UNLIKE`, `FROM`); build with `gcc -O2 -shared -fPIC -o own.so own.c -lm` |
| `desert.py` | Dry provinces of one family each and the biome tables per band (`DESERT`, `FAM`, `MOVE`); `DESERT['on']=False` gives the biomes of 2.15 |
| `desertstat.py`, `groundnow.py`, `ground_of.py` | Shares of the dry families, distances between ponds along the rivers; top blocks in hot land from the pack's surface rules |
| `families.py`, `famgrid.py` | Biome families with one color per biome, and the map of several seeds (`../biome_families_34_36.png`) |
| `survey.py`, `surveycsv.py` | Share, patches and bands of every land biome per seed; joined tables (`../biome_survey_*.csv`) |
| `needs.py`, `groups.py` | From finished worlds: height, spill and climate needs of every land biome; the families of the next round (`../biome_groups.csv`) |
| `heightchart.py`, `groundby.py` | Average height of all land biomes by family (`../biome_heights.png`), and the map colors per subgroup; height and top blocks of badlands and red oasis |
| `bandheights.py`, `targets.py`, `bandchart.py`, `groundmix.py` | Land heights per climate band; expected height and target share of every biome (`../biome_targets.csv`); the chart (`../biome_heights_by_band.png`); expected top blocks of the hot band |
| `layout.py`, `famcol.py`, `layoutstat.py`, `spill.py` | Which biome lies where: families, height tiers, patches, blobs, islands, dunes (sections 2.21, 2.22); one color per biome; facts of finished worlds; biomes outside their climate band |
| `areastat.py` | How often the biome differs on both sides of ranges and rivers, and on open land |
| `pangea.py`, `pangeapic.py`, `pangeastat.py` | Works out one seed that way, draws it (`../seed_*_clustered_*.png`; `seed_22_clustered_world.png` is from the version of commit dca7b3252), measures it |
| `wetter.py` | More side rivers with ponds and short links in wet land, after `route.py` |
| `landlines.py` | Land, water and climate lines of many seeds without ground (`../land_breaks_31_38.png`), about 100 seconds for eight |
| `quick.py` | Rough look at many seeds in 16 flat colors, without rivers (`../quick_seeds_39_46.png`) |
| `noise_rivers.py` | Ground with the river beds of the ridge noise, that noise and plain Minecraft's, for `tools/topo_map.py --water noise` |
| `sea_rivers.py` | Trial of Creative Streams: sea level rivers by number and roll, high lakes and ponds (`../sea_rivers_34_count.png`), also used by `tools/topo_map.py --water trial` (`../topo_*_rolls.png`); prices in `KN` |
| `lake_basins.py` | Sea level lakes made by the terrain: lowers the land value at chosen spots and works out the ground anew; `tools/topo_map.py --water trial` runs it and keeps the result in `tools/.world_map` |
| `water_net.py` | Lakes with real basins, underground rivers and links, (`../topo_six_seeds.png`, `../topo_34_still.png`), still rivers on highlands, flowing rivers with waterfalls (`../topo_34_water.png`, `../topo_34_cliff.png`), on top of `sea_rivers.py` |
| `high_lakes.py` | Lakes above sea level up to the tree line, on fairly flat ground: basins of `lake_basins.py` lifted to the height of the spot; used by `water_net.py` |
| `flowing.py` | Elevated rivers out of those lakes: three checks with a budget of length and blocks dug, level stretches with short drops, tunnels down into underground rivers; used by `water_net.py` |
| `ponds.py` | Ponds near the lakes above sea level: hollows of the ground first, else a dent in flat ground; used by `water_net.py` |
| `streams.py` | Streams from those lakes to their ponds, then single streams as shortcuts to lower water; used by `water_net.py` |
| `detail.py` | Finer ground of one section for `tools/world_map.py --step` |
| `world_export.py` | World file of one seed and roll for the mod Creative Preview (`plan_rivers.md` section 8): `world_export.py 34 --roll 2 --land -3400 -3000 --name s34_r2 --out DIR`; `--box X0 X1 Z0 Z1` for a section |
| `world_check.py` | Compares a finished preview world with its file: ground, water heights, open places; `--png` draws it from above |
| `region_look.py` | Top view and cuts straight from the region files of a preview world: `region_look.py OUT X Z HALF cut x AT cut z AT` |
| `entrances.py` | How far the entrances of underground rivers are sunk and stretched, with cuts at five heights (`plan_rivers.md` 12.2): `entrances.py OUT.png` |
| `biomecolors.py`, `mkcolors.py` | Color, kind and land share of every biome; from them `../map_colors.csv` and the soft colors in `../map_kinds.csv` |
| `skytry.py` | Skylands by distance from spawn, old rule against new, many draws (needs the old `layout.py` as `layout_r9.py`) |
| `refworld.py` | Compact copy of a finished world for other tools (`../reference_seed_*.npz`) |
| `coastpic.py` | The jungle coast with the most basalt of each seed, up close (`../basalt_coast_34_36.png`) |
| `worldsize.py` | KB on disk per finished chunk of a save, and the size of Distant Horizons' file |
| `land7.py` | Land shapes of several seeds, and how much of the line where land is cut off touches land |
| `pangeagrid.py` | Several worlds side by side (`../clustered_31_38_grid.png`, `../clustered_34_36_grid.png`); run `pangea.py` for each first |
| `skirt.py` | Ocean biomes along the border by climate band |
| `scan8.py`, `pick8.py`, `landtest.py` | Looks for seeds with large separate continents; the sheet of eight (`../clustered_seeds_31_38.png`); compares continent sizes |
| `rtest.py`, `bandtest.py`, `offcheck.py` | Choice of the river weights; land per climate band and what the climate lines run along; with `BOUNDS` off rivers, lakes and ponds come out as before |
| `seeds_named.txt` | The seeds by number, from 17 (goes into `data/`) |
| `oceans.py` | Ocean biome shares of the 16 seeds, new and today |
| `feat.py` | The feature mode trial (`../feature_mode_trial.png`) |

`climate.py` and `seeds16.py` also need the jars of Tectonic and Terralith unpacked, and the biome colors of `../biome_colors.csv`.

The last step of a world, the bend that takes away straight coasts (CNT-142), is `../structures_src/bend.py`; `../structures_src/export.py` runs it when it saves the layers.
