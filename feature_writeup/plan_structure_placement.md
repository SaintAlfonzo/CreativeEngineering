<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Structure placement: maps and tuning (2026-12-31)

**Type:** plan ([layout.md](todo/layout.md) type b). Fast maps of where structures land on the clustered worlds of
[plan_continents.md](plan_continents.md), and the tuning done with them. Part of 1.4.0 (SWR-13 of [plan_server_world.md](plan_server_world.md)).
How placement works today: [structure_tuning.md](structure_tuning.md).

Rows: `python3 tools/todo.py find --plan plan_structure_placement.md --open`; also `performance-and-server #75`.
Open decisions: [plan_structure_placement_decisions.md](plan_structure_placement_decisions.md).

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| STP-1 | "fast visuals for a a set of a few seeds when tweaking spawning" | Section 2; the set is STP-9 | 2026-12-31 | chat 2026-12-31 |
| STP-2 | "water/land, biome by group (warm/normal/cold ocean and shallow vs deep ocean, desert, mesa, jungle, savannah, forest, plains, mountain, iceberg, etc)" | Base maps, section 2.1 | 2026-12-31 | chat 2026-12-31 |
| STP-3 | "when needed break downs by specific biomes groups (oak vs spruce vs birch etc, high vs low, dry vs wet, swamps vs non swamps, etc)" | Breakdown maps, section 2.1 | 2026-12-31 | chat 2026-12-31 |
| STP-4 | "as many visuals to be presaved as possbile, with structure points added on top" | Every base map is saved once per seed; only the points are drawn again | 2026-12-31 | chat 2026-12-31 |
| STP-5 | "mountains/rivers/lakes etc should be saved as a layer that can be printed on top too" | Transparent overlays, section 2.1 | 2026-12-31 | chat 2026-12-31 |
| STP-6 | "visualize and investigate structures by family, like aquatic holding ruin, dungeon, shipwreck, ship, sky etc." | Families, section 3 | 2026-12-31 | chat 2026-12-31 |
| STP-7 | "villager distribution and size w/ size of dot. or meta structure placement" | Views of section 3; where sizes come from is STP-D5 | 2026-12-31 | chat 2026-12-31 |
| STP-8 | "several other knobs and optimizations/tweaks i can make on the structure placement i already have and in new ways" | Section 5 | 2026-12-31 | chat 2026-12-31 |
| STP-9 | "use 34-36, generate 3 more that you think would be useful for testing/showcase or just unique" | The set is 34, 35, 36, 47, 48, 49 (section 1.2) | 2026-12-31 | chat 2026-12-31 |
| STP-10 | "frequency and scale of the structure closeness is going to need some in game eval and travel of these seeds" | Numbers from the map are only a start; the owner judges by traveling. How: STP-D14 | 2026-12-31 | chat 2026-12-31 |
| STP-11 | "every structure in a family should be placed at least once" | Goal for every seed used. How in the game: STP-D7, STP-D8 | 2026-12-31 | chat 2026-12-31 |
| STP-12 | "mushroom village rate will need to be increased, outer island gen may need to be tweaked so larger mushroom islands can spawn to hold villages and structures, remove mushroom restrictions on spawning near the border but keep restritions on spawning far from coasts" | Two larger mushroom islands per world, section 1.3; the village rate waits for the settlement step | 2026-12-31 | chat 2026-12-31 |
| STP-13 | "list the structures that cant generate and why" | Section 1.1; what to do with them: STP-D9 | 2026-12-31 | chat 2026-12-31 |
| STP-14 | "id like the new knobs built" | All of section 5.2. First in the map tool, then in Creative Worldgen in the form of STP-D7 | 2026-12-31 | chat 2026-12-31 |
| STP-15 | "crowded village areas will place as regions on the map, a first priority will be drawing these regions in ideal places. flat/clear and tame terrain attracts crowded areas, but random settlements can spawn anywhere" | Section 1.4; regions come before any other tuning | 2026-12-31 | chat 2026-12-31 |
| STP-16 | "wilderness regions of no settlements should also be placed before settlements, in loctions that are too extreme like mountain tops, floating islands, ice bergs or ice sheets, and list any others that dont support villagers" | Section 1.4; more biomes: STP-D10 | 2026-12-31 | chat 2026-12-31 |
| STP-17 | "the most frequent structures should be made  more rare to give space to rarer ones" | The `even_out` rule: a group's cut comes from its common kinds | 2026-12-31 | chat 2026-12-31 |
| STP-18 | "ocean needs to be much thinner, start w/ 2x on everything" | Every sea group keeps half of its starts, section 1.5 | 2026-12-31 | chat 2026-12-31 |
| STP-19 | "dont start on settlement placement yet" | Regions are drawn only; settlements keep today's settings on every map until the owner says go | 2026-12-31 | chat 2026-12-31 |
| STP-20 | "use topographic visuallizations for the settled zone maps" and "a unique color for each warm/cold/lukewarm ocean, desert, mesa, jungle, savanna, forest, plains, swamp, mountain, cold, frozen, special so they can easily be distinguished, with the topo info on top" | `regions` draws contour lines and peak heights over one flat color per kind. Colors and rules are those of the overworld previews ([plan_continents.md](plan_continents.md) 2.27, CNT-118), read from [map_kinds.csv](seed_preview/map_kinds.csv) and [biome_groups.csv](seed_preview/biome_groups.csv) | 2026-12-31 | chat 2026-12-31 |
| STP-21 | "render outlines on specific biomes, used to outline valid/invalid spawns, dont use a color fill for these. build these on command visual builds, keeping them small and cheap" | `outline`, section 2.2. Made on request into `seed_preview/on_request/`, not kept in git | 2026-12-31 | chat 2026-12-31 |
| STP-22 | "the location disqualifier should also prevent settlements from generating on small islands" | In the wilderness layer now: landmasses under 1 km², mushroom islands excepted (agent default, unconfirmed) | 2026-12-31 | chat 2026-12-31 |
| STP-23 | "most settlements should spawn near on or near a river or coast when possible" | Settled regions already weigh water twice as much as before; the settlements themselves in step 6 | 2026-12-31 | chat 2026-12-31 |
| STP-24 | "investigate building village paths out to rivers/coasts when not on water" | Investigation in step 6 | 2026-12-31 | chat 2026-12-31 |
| STP-25 | "current settlement density in settled areas is way too big, settled areas should have almost all the large settlement meta structures, with a high priority for other settlement meta structures" | Step 6, section 5.4 | 2026-12-31 | chat 2026-12-31 |
| STP-26 | "some meta structures, like the pillager raid, are more common on remote settlements" | Step 6, section 5.4 | 2026-12-31 | chat 2026-12-31 |
| STP-27 | "remote settlements wont place in or near a settled location. remote settlements have a greater minimum distance between them than settledarea settlements" | Step 6, section 5.4 | 2026-12-31 | chat 2026-12-31 |
| STP-28 | "some remote settlements can choose locations in otherwise unsettleable locations, like small islands or extreme mountains or cold; these settlements are small and attempt placement by finding the best locations in spawn barred places, these are a minority and should be called extreme settlements" | Step 6, section 5.4. Narrows STP-16: wilderness is empty except for these | 2026-12-31 | chat 2026-12-31 |

## 1. The trial

Today's settings, nothing changed, on the three worlds of round seven (seed 35 looks different since round nine):

![Seed 34](seed_preview/structures_trial_34.png)

[Seed 35](seed_preview/structures_trial_35.png), [seed 36](seed_preview/structures_trial_36.png). Programs and saved layers:
[structures_src](seed_preview/structures_src/README.md).

| Speed | |
|---|---|
| Saving the layers of one finished world | 6 to 9 s, 1 MB; once per seed |
| All 19 Overworld groups on three seeds | 4 s together |
| Four-panel picture of a seed | 1.2 s |
| 60 worlds (3 maps, 20 rolls each), for averages | 38 s |

So a changed setting shows on three seeds in about 5 seconds.

**Exact:** grid slots, weighted pick, frequency roll, meta share, exclusion zones, all from the pack's own files through `tools/structure_tuning_sim.js`.
**Rough:** the biome is read on the surface at the middle of the chunk; the peaceful radius uses distances between starts.
**Missing:** overlap between ranked structures, earth and water fill, surface checks, real sizes, rivers as a biome, cave biomes.
So real counts are lower, and underground groups cannot be judged yet.

Checked against the pack's estimator (`tools/gen_structure_groups.py`), anchors only: all 10 surface groups without hostile members within 5 %, eight of them within 1 %.
Hostile groups are 6 to 44 % lower, because the estimator leaves the peaceful radius out. Not compared with a generated world yet (step 3).

### 1.1 What it shows

Mean of 60 rolls inside the border of 16,000 x 40,000; land is 43 to 47 %.

| Group | Per world | | Group | Per world |
|---|---:|---|---|---:|
| Settlements | 342 | | Sea ruins and wrecks | 13,542 |
| Pillager settlements | 713 | | Driftwood | 2,425 |
| Ruins on land | 3,235 | | Ships | 615 |
| Lone houses and camps | 1,231 | | Ocean monuments | 29 |
| Entrance dungeons | 837 | | Way signs | 2,682 |
| Surface dungeons | 454 | | Sky | 421 |
| Witch huts | 159 | | Desert, jungle temples | 31, 37 |
| Vehicles | 65 | | Dead wood | 1,286 |

1. **The sea is the most crowded place.** Sea ruins and wrecks alone are 40 for every settlement.
2. **There is no wilderness.** The next settlement is about 610 to 630 blocks away (median), and 0 to 2 % of the land is more than 1,500 blocks from one.
   Every climate band has about the same density, 9 to 15 per 10 km².
3. **The world is finite, so rare kinds can be missing.** Ten surface members average below one per world:

   | Member | Mean per world | Worlds without it |
   |---|---:|---:|
   | T&T snowy beach outpost | 0.07 | 93 % |
   | Farmer's aquaculture house (beach) | 0.18 | 83 % |
   | Cherry pillager tower | 0.28 | 73 % |
   | Mushroom fields village | 0.35 | 68 % |
   | Mushroom fields outpost | 0.47 | 57 % |
   | Fisher campsite | 0.78 | 43 % |
   | Flower house | 0.83 | 47 % |
   | Desert pillager tower | 0.90 | 43 % |
   | Flower forest village | 0.98 | 37 % |
   | Forest house (Simply Houses) | 0.98 | 35 % |


**Structures that cannot generate** (biomes of the live game, `kubejs/exported/worldgen/structuregen.json`):

| Structures | Why |
|---|---|
| T&T classic village and classic outpost | Only on Terralith's alpha islands, which the clustered world does not have |
| T&T iberian, nilotic and rustic villages; iberian and rustic outposts | Only biomes of worldgen mods the pack does not have |
| Beautify's five botanist houses (desert, plains, savanna, snowy, taiga) | Beautify ships their biome tags empty |
| Farmer's Structures moss house (`cooks_moss`) | Only in cherry groves, which 1.19.2 does not have |
| Farmer's Structures Aether and Undergarden houses | Only in dimensions the pack does not have; also turned off |
| Seven ruined portals, Unwrecked Ships' Nether ship | Turned off by the pack |
| Vanilla stronghold and fortress, Better Dungeons' small Nether dungeon | Stopped in code by the mods that replace them |
| Vanilla shipwreck and beached shipwreck, Farmer's carp house, Terralith's underground cabin, Nullscape's phantom nest, Eugene's castle | In no structure set, so nothing ever rolls for them |

Not dead: waystone ruins and meteor shower (the first reader missed a tag). The map cannot judge Farmer's sushi house (needs a river, which the map has only as a line) and cave structures.

### 1.2 Seeds

34, 35 and 36 are the owner's references. 47 is an archipelago of ten landmasses, the largest 36 km²; 48 a supercontinent of 249 km²; 49 five middling landmasses with the
longest coast (376 km) of 48 seeds looked at. Numbers 39 to 46 belong to [plan_continents.md](plan_continents.md).

### 1.3 Mushroom islands

The clustered world gave mushroom fields one small natural island. The change makes two islands of their own, 450 blocks or more from every coast as before, but allowed near the border.
Results on the six seeds: the larger one 1.0 to 1.5 km², the smaller one 0.3 to 0.8 km²; 1,960 blocks or more from the next coast (scraps of their own beside them not counted) and 100 to 240 blocks from the border; ground 66 to 73 high.
Everything else keeps its random numbers, but 3 to 5 % of the map of seeds 34 to 36 still differs from the references, mostly one biome for a similar one.
Patch, not applied: [mushroom_islands.patch](seed_preview/structures_src/mushroom_islands.patch).

### 1.4 Regions

Wilderness is drawn first: biomes that are too extreme, land above 140 to 160 blocks by climate band, steep land and
islands under 1 km²; frozen sea counts as wilderness too. Then settled regions
in the best places of what is left: flat, low, open, mild and near water. Every landmass of 14 km² or more gets one, then every climate band, then the best places until 20 % of
the free land is used. Regions are 2 to 7 km² and at least 1,100 blocks apart.

![Regions on seeds 34 to 36](seed_preview/structure_regions_34_36.png)

![Regions on seeds 47 to 49](seed_preview/structure_regions_47_49.png)

| Seed | Land km² | Wilderness | Settled | Regions |
|---|---:|---:|---:|---:|
| 34 | 300 | 18 % | 17 % | 12 |
| 35 | 274 | 22 % | 16 % | 9 |
| 36 | 276 | 23 % | 16 % | 11 |
| 47 | 218 | 31 % | 16 % | 8 |
| 48 | 296 | 28 % | 15 % | 10 |
| 49 | 286 | 24 % | 16 % | 9 |

**Biomes no settlement accepts today:** dark forest, haze mountain, stony peaks, jagged peaks, stony spires, windswept spires, frozen peaks, glacial chasm, volcanic peaks, volcanic crater,
scarlet mountains, emerald peaks, basalt cliffs, the four skylands, stony shore, and the frozen seas. All but dark forest and stony shore are in the wilderness list; it adds
frozen cliffs, snowy slopes and ice spikes. As a map: `outline 34 '!settlements'`.

### 1.5 Thinning, trial rules

Mean of the six seeds, all rules included. Nothing of this is in the pack. Pictures: [at sea](seed_preview/structure_compare_aquatic.png), [on land](seed_preview/structure_compare_land.png).

| Group | Today | Trial | | Group | Today | Trial |
|---|---:|---:|---|---|---:|---:|
| Sea ruins and wrecks | 13,792 | 6,916 | | Ruins on land | 3,123 | 1,540 |
| Ocean monuments | 25 | 12 | | Entrance dungeons | 811 | 402 |
| Ships | 626 | 311 | | Surface dungeons | 476 | 347 |
| Driftwood | 2,482 | 1,245 | | Pillager settlements | 688 | 486 |
| Dead wood | 1,193 | 598 | | Lone houses and camps | 1,180 | 702 |
| Way signs | 2,617 | 1,573 | | Sky | 428 | 299 |

Both pictures are still crowded with the trial rules. Six or seven kinds per seed got no start by chance and one fixed place instead.

Settlements, witch huts, vehicles and temples keep today's settings.

## 2. The tool

`tools/structure_map.py`, no game needed.

### 2.1 Saved once per seed

| Kind | Maps |
|---|---|
| Base | water and land; sea groups (frozen with icebergs, cold, normal, warm; each shallow and deep); land groups (desert, mesa, savanna, jungle, forest, conifer, plains, flowers, swamp, mountain, snowy, ice, volcanic, coast, rare islands); both together; the four colors of [plan_seed_preview.md](plan_seed_preview.md) |
| Breakdown | wood (oak, birch, dark oak, spruce, jungle, acacia, mangrove, cherry, none); height (five steps); dry, normal, wet; swamp or not; open, wooded, rocky ground; climate bands; every single biome |
| Overlay, transparent | rivers; lakes and ponds; ridges and summits; coast line; climate lines; height shading; floating skylands; border, scale and coordinates |
| Numbers, for rules and tables | distance to coast, river, lake and ridge; slope; sea depth; landmass number |

Breakdowns come from one table, a row per biome and a column per breakdown, `seed_preview/biome_classes.csv`. It starts from
[biome_groups.csv](seed_preview/biome_groups.csv) and the pack's own `land/*` fits; a new breakdown is a new column. About 40 MB for eight seeds (estimate from the trial).
When the clustered world changes, `structure_map.py layers` makes them again.

### 2.2 Drawn on every change

| Command | Gives |
|---|---|
| `layers <seeds>` | Everything of 2.1 |
| `draw <family> [--base wood] [--over rivers,ridges]` | One picture with all seeds side by side |
| `watch <family>` | Draws again when a settings file is saved |
| `compare <seeds> [aquatic, land, settlements]` | Before and after beside each other. Built |
| `try <setting>=<value>` | The same, on a copy of the settings; the real files stay as they are |
| `stats <seeds>` | Counts today and with the trial rules, kinds that needed a place of their own. Built |
| `regions <seeds>` | Topographic map with wilderness and settled regions. Built |
| `outline <seeds> <names>` | Small map with lines, no fill, around the biomes of up to four names: a structure or group (where it may spawn), a map kind, a biome family or a biome; `!` in front for the land outside. 2 s, 6 s with structures. Built |
| `salts <seed>` | How many kinds the best of many random grids still misses. Built |
| `page` | One local web page: base, overlays and families as switches, names under the mouse |

More than about 1,500 points per seed are drawn as tiny dots or as density; the trial's first sea map could not be read.

## 3. Families

One table, `seed_preview/structure_families.csv`, made from the `type/*`, `dungeon/*` and `group/*` tags and then corrected by hand. A structure can be in several views.

| Family | Split into |
|---|---|
| Villagers | villages by style, fortified towns, companion villages, sky villages, lone houses, friendly camps. Dot size = houses or villagers |
| Aquatic | ruins, dungeons and monuments, shipwrecks, ships, rafts and driftwood, ocean cabins |
| Pillagers | towers, forts, camps, ships, vehicles, sieges |
| Dungeons | surface, entrance, temples, witch huts |
| Ruins | large, small, statues |
| Sky | balloons, sky temples, islands, meteorites |
| Small things | way signs, dead wood |
| Underground | dungeons, cabins, mineshafts, strongholds, ancient cities; after the cave biomes are in (step 6) |

| View | Shows |
|---|---|
| Metas | Every meta by kind, with a line from its anchor to its parts and companions; share of the anchors that became one |
| Conflicts | Starts dropped by exclusion, peaceful radius or a higher rank, and what dropped them |
| Empty land | Distance to the next settlement or any structure, as shading |
| Reach | Which kinds each landmass has, and which are missing |
| Pairs | Two families together, such as villages and pillagers, with the distance between them |

## 4. Numbers beside every picture

Count per seed (mean, lowest and highest over 20 rolls); per 10 km² of land it fits; per climate band and landmass; distance to the next of the same family and of the same kind;
share of land farther than 500, 1,000 and 2,000 blocks from one; kinds missing per world; starts lost and why; distance from spawn to the first one.

## 5. Knobs

### 5.1 In the pack today

| Knob | Does | Used now | Idea |
|---|---|---|---|
| `spacing`, `separation` | Number of slots; smallest gap | every group | Fewer, larger cells for settlements; `spacing` 68 halves them |
| `separation` close to `spacing` | Even, grid-like; far below it: random clumps | mixed | Clumpy ruins, even towns |
| `spread_type: triangular` | Slots gather in the middle of their cells | monuments | Landmarks |
| `weight`, `frequency` | Who wins a slot; how often it stays empty | every member | |
| `biome_frequency` | Rate by biome tag for a whole group | vehicles only | Fewer villages in ice and desert, more ruins in jungle, fewer wrecks in the deep |
| `exclusion_zone` | Keeps off another group's slots | three groups, all from settlements | Ruins off dungeons, sky off settlements |
| Peaceful radius | Hostile structures stay away | settlements 8, houses 3 chunks | By size: more around towns |
| `surface_min` | Prefers high ground | the bunker only | Towers and forts on heights |
| Meta `share`, `count`, `distance` | How many anchors become a meta, and how wide it is | 47 metas | Fewer but bigger |
| Companions | Villages in chunks of their own around a town | fortified towns only | Camps around a fort, wrecks around a monument, houses near a village |
| `salt` | Which random grid a group gets | fixed | See 5.3 |

### 5.2 New rules

All but the last three only remove starts, so no rate goes up. The map tests a rule before any Java is written.

| Rule | Example | Needs |
|---|---|---|
| Distance to water or ridge | Fishing villages and ports within 200 blocks of a coast, watchtowers by a ridge, camps by rivers | The clustered world in the game (`biomes #34`) for rivers and ridges; coast works without |
| Height and slope band | Castles above 110, villages on flat ground | small |
| Sea depth and distance from the coast | Small wrecks near the coast, large ones and monuments in the deep | small |
| Same-kind gap | Two villages of one style at least 3,000 blocks apart, so travel shows new ones | small |
| Crowded and empty regions | A slow noise per family: settled land and wilderness | small |
| Edge gap by size | Gap measured from the outer walls, wider around towns | sizes (STP-D5) |
| Distance from spawn | Nothing hostile within 500 blocks; forts and dungeons more common farther out | small |
| Border margin | No start within 8 chunks of the border, where it would be cut off | small |
| Maximum per world or landmass | At most 3 mansions | the list of 5.3 |
| Minimum per world or landmass | At least one of every kind; one town on every large landmass | the list of 5.3 |
| Clusters | Ruined regions, a pillager front | medium; adds starts |

### 5.3 Because the seed and the border are fixed

- **Salt search.** `salt` is a number every structure set already has; it only decides which random grid the game rolls. Structures still spawn naturally, with the same rates and rules;
  it is a different draw of the same dice. For the chosen seed, thousands of salts per group are tried and the best kept: every kind present, no bare landmass, good distances. No code in the game and no
  change of any rate. Other seeds are not affected in any way they would notice.
- **A list for the rare ones.** Every place is known before the world exists. A short list of seed, structure and position guarantees the rare and unique ones,
  and the owner can move a dot by hand. Measured on seed 35, 60 grids: of 69 kinds of lone houses and camps the best grid misses 0, today's 2, the worst 5; of 44 pillager kinds 1, 5 and 5.
  Everything common stays on its grid. It needs a hook in Creative Worldgen, and `/locate` has to read it.
- **Everything as a list** is possible too, but other seeds would have none and every later change of the terrain would mean making it again. Not recommended.

### 5.4 Settlements (on hold, STP-19)

| Kind | Where | Which | Distance |
|---|---|---|---|
| Settled-area settlements | In the settled regions, most on or near a river or coast | Nearly all of the large settlement metas (fortified, town), other settlement metas with high priority | Far fewer than today; smallest gap of the three |
| Remote settlements | Outside, and not near, the settled regions | Plain villages; raids and sieges by pillagers more common | Larger gap than in settled regions |
| Extreme settlements | In barred places: small islands, extreme mountains, cold | Small ones only, a minority; each takes the best spot in its barred area | Rare |

To investigate: paths from a village to the nearest river or coast when it does not stand on water.

## 6. Accuracy

Order of gain: overlap and rank between groups with typical sizes; cave biomes; exact sizes; earth fill last, as a measured share per structure.
Check: one of the three seeds in the game with `/cwglocate census` over a few thousand chunks against the map. Until the clustered world is in the game, the check uses a normal
world and its own biome map; the placement code is the same.

## Order

| Step | What | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | Layers of the six seeds, regions, topographic map, outlines, thinning, `compare`, `stats` | agent | yes, `tools/structure_map.py` | run 2026-12-31 | |
| 2 | Owner agrees on the regions; mushroom change goes into the clustered world | owner, agent | no | not run | STP-D10, D11, D12, D15 |
| 3 | The remaining rules of 5.2 in the map tool: height and slope, rivers and ridges, distance from spawn, maximum per world, clusters | agent | no | not run | |
| 4 | The rules in Creative Worldgen | agent | no | not run | STP-D7, STP-D8; `biomes #34` |
| 5 | Travel in the game, then tuning by family: aquatic, ruins and dungeons, pillagers, metas, sky | agent, owner | no | not run | step 4; STP-D13, D14 |
| 6 | Settlements (section 5.4) | agent, owner | no | not run | the owner's go (STP-19); STP-D5 |
| 7 | Overlap, rank and typical sizes; check against a census in the game | agent | no | not run | STP-D5; the owner's go for a scratch run |
| 8 | Other views of section 3, `watch`, `try`, `page`; underground with cave biomes | agent | no | not run | step 7 |
| 9 | Salt search and list for the final seed | agent | no | not run | final seed |

Seed choice (`performance-and-server #68`) can use `stats` from step 1 on: kinds missing per seed is one of its criteria.

## Running changes

- 2026-12-31: plan written after a trial on seeds 34 to 36 (section 1). No setting of the pack was changed.
- 2026-12-31: owner's answers taken in (STP-9 to STP-28). Map tool built; settlement work on hold. No setting of the pack was changed.
