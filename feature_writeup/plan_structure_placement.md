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
| STP-11 | "every structure in a family should be placed at least once" | Goal for every seed used. How in the game: STP-D7, STP-30 | 2026-12-31 | chat 2026-12-31 |
| STP-12 | "mushroom village rate will need to be increased, outer island gen may need to be tweaked so larger mushroom islands can spawn to hold villages and structures, remove mushroom restrictions on spawning near the border but keep restritions on spawning far from coasts" | Two larger mushroom islands per world, section 1.3; the village rate waits for the settlement step | 2026-12-31 | chat 2026-12-31 |
| STP-13 | "list the structures that cant generate and why" | Section 1.1; what to do with them: STP-D9 | 2026-12-31 | chat 2026-12-31 |
| STP-14 | "id like the new knobs built" | All of section 5.2. First in the map tool, then in Creative Worldgen in the form of STP-D7 | 2026-12-31 | chat 2026-12-31 |
| STP-15 | "crowded village areas will place as regions on the map, a first priority will be drawing these regions in ideal places. flat/clear and tame terrain attracts crowded areas, but random settlements can spawn anywhere" | Section 1.4; regions come before any other tuning | 2026-12-31 | chat 2026-12-31 |
| STP-16 | "wilderness regions of no settlements should also be placed before settlements, in loctions that are too extreme like mountain tops, floating islands, ice bergs or ice sheets, and list any others that dont support villagers" | Section 1.4; more biomes: STP-31, STP-D10 | 2026-12-31 | chat 2026-12-31 |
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
| STP-29 | "structure gen is wide open at this point, so i want to do the same as worldgen and basically tune every world to generate structures in a way i like" | Every family gets rules by place, not only fewer starts; section 5.5 | 2026-12-31 | chat 2026-12-31 |
| STP-30 | "a last pass of missed structures should be attempted after it failed to place at least once" | After all other placing, each kind still missing gets one more try at a fitting place. Closes STP-D8; details STP-D18 | 2026-12-31 | chat 2026-12-31 |
| STP-31 | "dark forest, warped mesa, certain flowers (lay them out, what they have, the tweaks ive made), jungle mountain, canyons, spires, caldera, white cliffs are wilderness, identify others" | Added: dark forest, warped mesa, jungle mountains, desert canyon, bryce canyon, amethyst canyon, desert spires, caldera, white cliffs (stony and windswept spires, ice spikes and glacial chasm were in). Flowers: STP-D17; others: STP-D10 | 2026-12-31 | chat 2026-12-31 |
| STP-32 | "settlements wait until wilderness is correct" | Order: wilderness, then settled regions, then settlements | 2026-12-31 | chat 2026-12-31 |
| STP-33 | "sky villages can float over land or sea, and have a higher chance over sea (set by a short-moderate distance from a shore, keep away from border)" | Section 5.5. Closes STP-D12; numbers STP-D23 | 2026-12-31 | chat 2026-12-31 |
| STP-34 | "shipwrecks will spawn near certain land biomes by type and frequency, ruins spawn at different freqs in differrent families/biomes, houses/camps do the same" | Section 5.5; STP-D19 to D22. Replaces STP-D13 | 2026-12-31 | chat 2026-12-31 |
| STP-35 | "way signs will come after settled areas" | Way signs are placed after settlements | 2026-12-31 | chat 2026-12-31 |
| STP-36 | "granite cliffs, rocky mountains, pained mountians, snowy badlands, rocky jungle, yellowstone, mangrove swamp, ice marsh, all frozen biomes, gravel desert are all wilderness, as are amethyst canyon and rainforest, moonlight grove and valley, lavender forest and valley, sakura grove and valley are wilderness, the other flowers are settled" | In the rules. "All frozen biomes" = all land of the frozen band (agent reading, unconfirmed). Closes STP-D10, D17 | 2026-12-31 | chat 2026-12-31 |
| STP-37 | "the settled area is where villages and settlements can extend to and place valid (ensure this is reflected in plataue check)" | No piece of a settlement outside its settled area; the game's ground check (earth fill, [structure_tuning.md](structure_tuning.md) 3.13 and 3.28) has to use the same border. That this is the check meant is unconfirmed | 2026-12-31 | chat 2026-12-31 |
| STP-38 | "valid village start locations are tigher, in a smaller perimiter of the settled area (unless touching coast) or a certain distance from a river/lake_or_bigger, this may look more weblike than a blob but dont tighten the web too much to restrict most of the placement" | A second, smaller area inside the settled one, section 5.4; not drawn yet ("no starting outline yet") | 2026-12-31 | chat 2026-12-31 |
| STP-39 | "metastructuets will try to place first in the start region, then extra settlements, and any other sttlement adjacent structures (like way signs, later) and then other structure types" | Order of placing, section 5.4 | 2026-12-31 | chat 2026-12-31 |
| STP-40 | "come to me if a pass doesnt find a fit" | The last pass never loosens a rule by itself; it lists what is missing and why. Closes STP-D18 | 2026-12-31 | chat 2026-12-31 |
| STP-41 | "i want work done on these seeds first, but then after im satisfied with generation i with that style/mechanic of spawning structures to be applied to every generated world" | Seeds 34 to 36 first. The rules end up in Creative Worldgen for any seed, so nothing may depend on a list made by hand. Closes STP-D7 | 2026-12-31 | chat 2026-12-31 |
| STP-42 | "d19 rec. d20 rec." | Ships and wrecks by the nearest land, section 5.5; most within 600 blocks of a coast, few to 1,500, almost none beyond | 2026-12-31 | chat 2026-12-31 |
| STP-43 | "pin the rest" | The other open decisions wait (agent reading: pinned = parked) | 2026-12-31 | chat 2026-12-31 |
| STP-44 | "draw me a map of the 3 seeds in the new syle communicated with you to draw the biome families with elevation with a wilderness gray overlay and a settled outline"; "add a wilderness outline to the map" | `regions` draws on the base map of `tools/world_map.py` | 2026-12-31 | chat 2026-12-31 |
| STP-45 | "can you update these worlds to include the larger mushroom islands?" | Two islands per world in the layers of seeds 34 to 36, the smaller at least 0.65 km², nothing else changed, section 1.3. Closes STP-D15 | 2026-12-31 | chat 2026-12-31 |
| STP-46 | "drop classic village and outpost" | Turned off in `structure_groups.json` | 2026-12-31 | chat 2026-12-31 |
| STP-47 | "give me iso renders and blocklists of iberian, nilotic, rustic structures, moss house, aether and undergarden, carp house, eugenes castle" | `tools/structure_render.py`, section 1.6; what happens with them: STP-D9 | 2026-12-31 | chat 2026-12-31 |
| STP-48 | "botinist houses and greenhouses, as well as other structures identified as floral, have a higher chance of spawning in flower biomes" | Group `floral`: five botanist houses, small villager greenhouse, flower house; a slot keeps its house in every case in flower biomes and in 30 % of the cases elsewhere. Snowy and desert botanist houses only in their own land (agent default, unconfirmed) | 2026-12-31 | chat 2026-12-31 |
| STP-49 | "ensure underground cabins are spawning when undergorund structure work is tackled, and before 1.4.0" | TODO row, target 1.4.0 | 2026-12-31 | chat 2026-12-31 |
| STP-50 | "ensure the mangrove pillager tower can spawn, identify why its being canceled (probably waterfill)" | Not canceled: water fill does not check it and earth fill lets it stand in water. Its rate was the cause, about 0.03 towers per world; now about 2.5 | 2026-12-31 | chat 2026-12-31 |
| STP-51 | "snowy village structures join all snowy/cold villages (find any frozen/truely snow villages)" | Viking (snowy taiga), grove and snowy slopes villages also in the cold land without snow (`land/taiga`). Truly snowy: only the vanilla snowy village, 22 % snow and ice; it stays on snow (agent reading) | 2026-12-31 | chat 2026-12-31 |
| STP-52 | "jungle village structures are all merged" | Both jungle villages and both outposts already share all eight jungle biomes; nothing to change | 2026-12-31 | chat 2026-12-31 |
| STP-53 | "badlands villages can spawn in deserts (give me iso render, may fit savanna better)" | Badlands and wooded badlands villages added to `land/desert`; savanna: STP-D25 | 2026-12-31 | chat 2026-12-31 |
| STP-54 | "wilderness needs to cover entire mountain ranges and high/fast changes in altitude ... shallow coasts are valid for settled and eventually placed outlines, any thing above the snowline is wilderness, basalt biomes are wilderness" | Given in the terrain session, full text and values: CNT-126, [plan_continents.md](plan_continents.md) section 2.28 | 2026-12-31 | chat 2026-12-31 |
| STP-55 | "badlands villages should spawn in any red sand biomes and rarer in savannas or deserts" | Every slot in red sand, 3 of 10 elsewhere (new rule `biome_chance`; the 0.3 is an agent default, unconfirmed); its outpost the same. Closes STP-D25 | 2026-12-31 | chat 2026-12-31 |
| STP-56 | "carp houses should be swapped for existing fish in the pack for now and integrated later when fishing work is done (mark a row in the plan)" | The carp house is already in the pack as the cod pond (cod, pike, perch; 86 % the same blocks). The mod's other fish houses had empty water; they get pike, perch and sea turtles, and blocks of the pack. Later: `structure-rates-and-groups #14` | 2026-12-31 | chat 2026-12-31 |
| STP-57 | "wooded badlands structure is a remote camp and can spawn anywhere that group can" | Moved from the settlements to group `remote`, new biome fit `land/remote`; its pillager camp has the same biomes | 2026-12-31 | chat 2026-12-31 |
| STP-58 | "moss house should spawn more frequently in flower biomes and rarer in forests" | In group `floral`: flower biomes and forests, 30 % as often in forests | 2026-12-31 | chat 2026-12-31 |
| STP-59 | "beautify botinist take their biome wood type first, then flower biomes if possible ... "only botanists with wood that fit will spawn in a biome, including flower" | Oak, acacia and spruce houses only where that wood grows, the sandstone one in deserts; flower biomes count only if the wood fits. Replaces the biome part of STP-48 | 2026-12-31 | chat 2026-12-31 |
| STP-60 | "swap the snow base on snowy structures when they dont spawn in snowy biomes, add all of the snowy structures that arent constructed from ice or snow, remove any snow, and put them in cold/spruce village pools" | 19 wooden houses of the vanilla snowy village join the taiga village, 6 small ones also the old growth taiga and Viking villages, all without snow (`pool_additions.json`; list and weights are agent defaults, unconfirmed). Snowy tents stand on grass and also in taiga. No other structure with a snow base stands outside snowy biomes | 2026-12-31 | chat 2026-12-31 |
| STP-61 | "add the swamp village to swamps, it looks sunken already but ensure mud paths are supported by dirt under them with some grass around them and most of the rest of teh base being sunk" | It was in swamps already, its houses level with the ground. Streets get dirt under them where the ground is up to 4 blocks lower, and grass on 45 % of the water beside them; over deeper water the plank bridge stays (numbers are agent defaults, unconfirmed) | 2026-12-31 | chat 2026-12-31 |
| STP-62 | "iberian villages should spawn in any temperate or warm (not hot) biomes, and rustic should spawn in any temperate or cold. the pillager outposts follow the villages spawns" | New biome fits `land/temperate_warm` (23 biomes) and `land/temperate_cold` (38); swamps and jungles left out (agent default, unconfirmed) | 2026-12-31 | chat 2026-12-31 |
| STP-63 | "jungle villages should spawn in jungles with few restrictions (can spawn in wilderness, use many trys to place village and to place parts within village, allow more terrain carving than other villages, etc) ... "all jungle villages should be clumped in spawning at any jungle under the same conditions" | Not built: `structure-rates-and-groups #11` | 2026-12-31 | chat 2026-12-31 |
| STP-64 | "pillager outpost in the swamp should also be sunk ... "mangrove tower should be sunk" | Outpost starts 1 block lower, tower 2 (depths are agent defaults, unconfirmed). The water around them stays, closed rooms stay dry | 2026-12-31 | chat 2026-12-31 |
| STP-65 | "mushroom biomes and other large edge islands are being pushed too far into the border and cut off as squares. put distance between special biomes like floating islands and special islands ... "mushroom islands should be wilderness, as should floating islands and any other special islands" | On the maps: 2,500 blocks apart, 400 or more from the border, mushroom islands 600; all of them wilderness (section 1.3). In the generator: `structure-rates-and-groups #15` | 2026-12-31 | chat 2026-12-31 |
| STP-66 | "the towns and towers path behavior from various village types should be swapped for the palette of other villages and swapped into them at random based on village styles that match and size for constructed palettes" | Not built: `structure-rates-and-groups #10` | 2026-12-31 | chat 2026-12-31 |
| STP-67 | "nilotic should spawn in the most extreme jungle spaces in small clumps with few skirt/beard blocks added to build out the terrain" | Biomes set: jungle mountains, rocky jungle, amethyst canyon and rainforest (`land/jungle_extreme`). Clumps and skirt not built: `structure-rates-and-groups #12` | 2026-12-31 | chat 2026-12-31 |
| STP-68 | "rustic outpost should spawn more frequently in flower biomes" | Every slot in flower biomes, half elsewhere (the half is an agent default, unconfirmed) | 2026-12-31 | chat 2026-12-31 |
| STP-69 | "eugenes castle should spawn on small temperate islands and can deform them and smooth to place, the more the castle fills the footprint the better, encourage placing castle at high point of island and keeping high when deforming to place" | Not built: `structure-rates-and-groups #13` | 2026-12-31 | chat 2026-12-31 |
| STP-70 | "mushroom villages and swamp villages are going to get their own settled land search before settlements are placed" | On the maps, before the other settled areas: up to 4 swamp and 3 mushroom areas per world. Closes STP-D26 | 2026-12-31 | chat 2026-12-31 |
| STP-71 | "shipwrecks can be beached, frozen (elevated in iceberg ice or otherwise on top of ice sheets), sunk, or floating" | Four positions, section 5.6 | 2026-12-31 | chat 2026-12-31 |
| STP-72 | "on top of this they are full (or near full), partial, and debris" | Three states, combined with every position, section 5.6 | 2026-12-31 | chat 2026-12-31 |
| STP-73 | "pillager boats should spawn more frequently the further from shore an ocean point is, while villager boats should spawn more frequently close to shore" | Section 5.6. For pillager ships this replaces the distances of STP-42; ships by kind of coast stay as in STP-42 | 2026-12-31 | chat 2026-12-31 |
| STP-74 | "a small portion of pillager boats will be placed in rivers in remote/wilderness land" | Section 5.6 | 2026-12-31 | chat 2026-12-31 |
| STP-75 | "a small portion will spawn shortly off the shore of beach/coast villages" | Pillager boats, section 5.6 | 2026-12-31 | chat 2026-12-31 |
| STP-76 | "certain islands should spawn as ship graveyards, which means many shipwrecks and debris spawn near it and the few hundred blocks around it" | Section 5.6; number of islands: STP-D27 | 2026-12-31 | chat 2026-12-31 |
| STP-77 | "certain shipwreck and debris patches should be added in random areas, location tbd" | Places wait for the owner; not in the trial | 2026-12-31 | chat 2026-12-31 |
| STP-78 | "ruins and fortresses are pinned for now, ships and the ocean depth is the focus" | No change to sea ruins, fortresses and monuments; sea depth: CNT-140 of [plan_continents.md](plan_continents.md) | 2026-12-31 | chat 2026-12-31 |
| STP-79 | "graveyard islands should usually surround unique islands like volcanos, mirage isles, scarlet//emerald mountains, mushroom islands, etc." | Section 5.6; warped mesa counts as unique too (agent default, unconfirmed) | 2027-01-01 | chat 2027-01-01 |
| STP-80 | "use biome color with a depth tint applied for the water color now, gray out the land"; "draw debris as small brown squares, wrecks as brown squares, pillagers as red squares, villager boats as green squares, villager rafts as small purple squares, pillager boats at coastal villages as orange squares, all coastal villages as yellow stars, other as pink squares. draw meta structures as the combination of their parts with a square outline around where they were placed" | Look of the sea maps, `structures_src/ocean_ships.py` | 2027-01-01 | chat 2027-01-01 |
| STP-81 | "keep drift wood in shallow oceans, reduce driftwood rate significantly (2-3x thinge in the shallows, none in deep), warm oceans near mangrove swamps and jungle biomes have a large portion of the driftwood in a world, no driftwood should spawn in coasts off of deserts, low rate of driftwood in savannahs temperate cold and frozen, driftwood floatillas are very rare and found farthest from coast of driftwood" | Section 5.6, driftwood (answers STP-D30) | 2027-01-01 | chat 2027-01-01 |
| STP-82 | "ship graveyards should spawn over a wider area, and 1-3 should spawn around some special islands according to their size. other ship graveyards are rare, concentrated in coral reefs and coasts off of the high cliff biomes" | Section 5.6, graveyards (answers STP-D27, STP-D31). Replaces the random wreck groups of today | 2027-01-01 | chat 2027-01-01 |
| STP-83 | "2/3 or shipwrecks should spawn in shallow oceans, and wreck size should be roughly tuned so debris spawns closer to shore and on shores and larger pieces spawn further out the larger they are, with decent variation so farther from coast still has a spreading of debris and mostly full pieces can still spawn on shores (rare)" | Section 5.6, wrecks; the two thirds count partial and mostly full wrecks at sea (agent reading, unconfirmed) | 2027-01-01 | chat 2027-01-01 |
| STP-84 | "deep oceans can have wrecks, but they tend to have a semicommon mild variation of a blanket of debris sunk to the bottom, with infrequent larger wrecks sprinkled about. debris should become a thicker blanket when near the world boarder, similar to coast frequency" | Section 5.6, wrecks | 2027-01-01 | chat 2027-01-01 |
| STP-85 | "reduce total ships to 0.75x" | Three quarters of the first trial, river and village boats included (answers STP-D28) | 2027-01-01 | chat 2027-01-01 |
| STP-86 | "make raft squares normal sized, drop ocean monuments from the vis, split wrecks vs inhabitedin the vis, only use seed 35" | Look of the sea maps: one map each for inhabited ships, wrecks and driftwood | 2027-01-01 | chat 2027-01-01 |
| STP-87 | "draw a pink outline of the coral reefs and a red shading on the edge of cliff coasts on the wrecks map" | Same; render the three sizes as debris, partial and mostly full; sunk round, frozen a pentagon, beached a square on the land it lies on | 2027-01-01 | chat 2027-01-01 |
| STP-88 | "wreck mix will be further tuned after visials" | STP-D29 waits for the maps | 2027-01-01 | chat 2027-01-01 |
| STP-89 | "driftwood looks good" | Driftwood of section 5.6 stays as drawn | 2027-01-01 | chat 2027-01-01 |
| STP-90 | "increase raft rate by 1.5x, add a minimum distance from the coast, and soften their shallow ocean prefference" | Section 5.6, inhabited ships; rafts have a rule of their own | 2027-01-01 | chat 2027-01-01 |
| STP-91 | "villager ships need metastructures and should spawn in higher frequencies toward east-west 0, and should reattempt placement into shallow ocean once after placed in a deep oecan" | Section 5.6: merchant convoy and floating market are new; more near x = 0 | 2027-01-01 | chat 2027-01-01 |
| STP-92 | "pillager boats should incrase their minumum distance from shores, spawn more frequently at large north-south distances, attempt to re-place in a deep ocean once after placement in a shallow ocean" | Section 5.6: 500 blocks, more toward the north and south border | 2027-01-01 | chat 2027-01-01 |
| STP-93 | "pillager ships at coast villages should prefer pillager metastructures and get a good deal of them on the map" | Section 5.6: three in four are fleets, about a third of all fleets on the map | 2027-01-01 | chat 2027-01-01 |
| STP-94 | "more debris should end up on beaches and coasts but wrecks are otherwise ready for an in game look" | Section 5.6; answers STP-D29: the mix stays as drawn, debris at the coast up | 2027-01-01 | chat 2027-01-01 |
| STP-95 | "many wrecks, debris partial and full, should be buried when on the beach, with the top 10-25% sticking out" | Section 5.6, structures; "many" is seven in ten (agent default, unconfirmed) | 2027-01-01 | chat 2027-01-01 |
| STP-96 | "villager/merchant metastructures should sometimes spawn just next to sky island and sky villages" | Section 5.6, next round; noted, not built | 2027-01-01 | chat 2027-01-01 |
| STP-97 | "pillager metastructures should have a chance to spawn in important (narrow but connecting through to other water bodies) corridors/intersections of shallow oceans, positioned to block a large amount of space in the river (with softened coast closeness, still a minumum distance to prevent ships from touching land)" | Section 5.6, next round; an exception to STP-92; noted, not built | 2027-01-01 | chat 2027-01-01 |
| STP-98 | "shipwrecks should follow the wood of their closest coast ~50% of the time and be random otherwise, debris is 25% closest coast and 75% random" | Section 5.6, next round; noted, not built | 2027-01-01 | chat 2027-01-01 |
| STP-99 | "pillager ships shouldnt have wood variations, but villager ships do, and about 2 thirds of ships should match their coast wood" | Section 5.6, next round; the two thirds read as villager ships, since pillager ships have one wood; noted, not built | 2027-01-01 | chat 2027-01-01 |
| STP-100 | "ghost ships should be a new wreck variation, which are still floating ships with no mobs and different (little, old) loot, these should be copied from existing ships and given manual tweaks to make old before making spawn in world. ghost ships spawn around mushroom and mirage islands, and near the world border rarely (1-3 per world), pin this with the other custom structure work" | Pinned: `structure-rates-and-groups #22`, with `update-plans #3` | 2027-01-01 | chat 2027-01-01 |
| STP-101 | "floating market is approved, can spawn in shallows, these are the right ship structures" | Section 5.6; floating market and merchant convoy stand | 2027-01-01 | chat 2027-01-01 |
| STP-102 | "ships should follow the nearest coast ... when i said ships by coast, i mean wood type, not ship type" | Wood by the nearest coast. Takes back the ship types by coast of STP-42; wrecks by kind of coast stay | 2027-01-01 | chat 2027-01-01 |
| STP-103 | "1-3 is total per world" | Ghost ships, STP-100 | 2027-01-01 | chat 2027-01-01 |
| STP-104 | "pillager unwrecked ships should always follow the nearest coast" | Their wood; the other pillager ships keep their one wood (STP-99) | 2027-01-01 | chat 2027-01-01 |
| STP-105 | "use a 500 block safe distance around spawn to start (radius) and draw it on the visualizations" | No pillager ship inside; a ring on every ship map | 2027-01-01 | chat 2027-01-01 |
| STP-106 | "fleets are 2-5 ships, larger in deeper oceans" | Section 5.6 | 2027-01-01 | chat 2027-01-01 |
| STP-107 | "sky island/village ships should be out from under the footprint of the floating structure, no other requirement on placement other than being relatively close" | 40 to 150 blocks from the edge; answers STP-96 | 2027-01-01 | chat 2027-01-01 |
| STP-108 | "medium and large villages on the coast should spawn 1-3 villager ships depending on size" | Medium 1, large 2, towns and fortified villages 3 (agent default, unconfirmed) | 2027-01-01 | chat 2027-01-01 |
| STP-109 | "rafts always match coast wood, leave out of frozen seas but make a note to add frozen versions of rafts and other ships, in and on the ice" | Section 5.6; frozen ships: `structure-rates-and-groups #23` | 2027-01-01 | chat 2027-01-01 |
| STP-110 | "rafts have a low chance to spawn in the largest lakes, and a rare chance to spawn in the largest sea level rivers, including underground" | 30 % per lake from 0.1 km², 10 % per river from 3,000 blocks (agent default, unconfirmed) | 2027-01-01 | chat 2027-01-01 |
| STP-111 | "lakes and rivers should have rare debris on the bottom of them matching their nearest climate wood" | Section 5.6 | 2027-01-01 | chat 2027-01-01 |
| STP-112 | "set debris to be 50% nearest coast in oceans" | Replaces the 25 % of STP-98 | 2027-01-01 | chat 2027-01-01 |
| STP-113 | "the largest sea level rivers should spawn debris and partial sunk wrecks at and around its river mouth" | Section 5.6 | 2027-01-01 | chat 2027-01-01 |
| STP-114 | "driftwood is always the driftwood wood type, river mouths in biomes with boosted driftwood get even more driftwood and have long wide fans of driftwood spreading out" | Section 5.6 | 2027-01-01 | chat 2027-01-01 |
| STP-115 | "downstream sea level temperate rivers should spawn smaller driftwood fans" | Section 5.6 | 2027-01-01 | chat 2027-01-01 |
| STP-116 | "Sea ruins, fossils, underwater meteorites, Ocean fortresses and monuments, Ocean cabins are pinned for the next round of ocean structure tuning, not here" | `structure-rates-and-groups #24` | 2027-01-01 | chat 2027-01-01 |
| STP-117 | "the metastructures of pillagers blocking canals should have debris and partial wrecks on both sides of them" | Section 5.6, straits (STP-97) | 2027-01-01 | chat 2027-01-01 |
| STP-118 | "pillager ships should spawn at fort islands and villager ships and castle islands" | Section 5.6 | 2027-01-01 | chat 2027-01-01 |
| STP-119 | "add a very rare chance for whole ship wrecks to spawn anywhere in sand desert biomes with ~5-10% exposed, 1-3 per world" | Section 5.6; on the map, the structure is not built | 2027-01-01 | chat 2027-01-01 |
| STP-120 | "volcano biomes spawn many volcanic runes around them (standard runes with magma in them)" | Read as ruins; waits for the ruins round, `structure-rates-and-groups #24` | 2027-01-01 | chat 2027-01-01 |
| STP-121 | "a infrequent blanket of driftwood should cover the footprint and a skirt of all the floating islands" | On the sea under sky islands, in deep water too; an exception to STP-81 | 2027-01-01 | chat 2027-01-01 |
| STP-122 | "keep for eval, most of these seem to be from metastructures. break up the pillager metastructure placement pattern (a straight line of 5 is seen), and soften its north/south preference and give them a far far east and west boost, up to the end of average land generation" | Ship totals stay for now. Softens STP-92. Read as: the boost grows to 5,400 blocks east and west, the mean end of land on nine worlds, and stays level beyond | 2027-01-01 | AskUserQuestion 2027-01-01 |
| STP-123 | "longship, blocky pillager ship, warship, t&t pillager ship should not have biome variants. trading ship, ship village, all rafts can get wood swaps based on nearest coast and new versions if none exist" | Section 5.6, wood; wrecks: STP-128 | 2027-01-01 | AskUserQuestion 2027-01-01 |
| STP-124 | "size for now, partial has rare treasure, mark the position treasure recs as a creative loot item" | Section 5.6, loot; by position: `loot-tables #10` | 2027-01-01 | AskUserQuestion 2027-01-01 |
| STP-125 | "already noted. pillager ships without wood variants dont get one" | No ship type is tied to a climate or depth | 2027-01-01 | AskUserQuestion 2027-01-01 |
| STP-126 | "Fewer: 20% and 10%" | Share of the wreck pieces in frozen seas that lie on the ice, shallow and deep | 2027-01-01 | AskUserQuestion 2027-01-01 |
| STP-127 | "soften blocking attempts, should just be a cluster at or in the mouth or rivers and forks. stagger position and keep all parallel but facing different directions." | Replaces the line across a strait of STP-97; section 5.6 | 2027-01-01 | AskUserQuestion 2027-01-01 |
| STP-128 | "wrecks also get wood swaps, 75% on land or inland water, follows the villager ship swap rate otherwise" | Section 5.6, wood; closes STP-D32. Replaces the 50 % of STP-98 for wrecks, and "always" for debris in lakes and rivers (STP-111). Debris in the sea stays at the 50 % of STP-112 (agent reading, unconfirmed) | 2027-01-01 | chat 2027-01-01 |
| STP-129 | "forts should spawn a minimum distance away from other villaers, and choose islands that arent occupied by villages" | 600 blocks from any village, town or castle; no village on a fort's island. The 600 is an agent default, unconfirmed. On the maps (`metas()` of `tools/structure_map.py`) | 2027-01-01 | chat 2027-01-01 |
| STP-130 | "villager ships shoul avoid spawning near forts and pillager boats unless part of a metastructure" | Villager ships and rafts keep 500 blocks away, else they are left out (the 500 and the rafts are agent defaults, unconfirmed). Inside one group it does not apply | 2027-01-01 | chat 2027-01-01 |
| STP-131 | "a raiding party metastructure, 1-3 villager ships/rafts and 1-3 pillager ships close together with 1-2 sunk whole ships should be a meta structure in deep oceans, 3-6 per world" | Section 5.6 | 2027-01-01 | chat 2027-01-01 |
| STP-132 | "incrase the pillager free zone, which will apply to all pillager structures, should be increased to a 1500 block radius" | Ships, forts, sieges, outposts and pillager camps. Replaces the 500 blocks of STP-105 | 2027-01-01 | chat 2027-01-01 |
| STP-133 | "straight lines in the world gen, like on the volcano in seed 35, should be identified why they spawn and remove the" | CNT-142 of [plan_continents.md](plan_continents.md), section 2.35 | 2027-01-01 | chat 2027-01-01 |
| STP-134 | "pillager blockades should spawn in the middle of straights and the ships should spread out more than other pillager ship meta structures" | Section 5.6. The pattern of STP-127 stays (staggered, parallel, facing both ways); only distance and place change | 2027-01-01 | chat 2027-01-01 |
| STP-135 | "soften the pillager north/south pull again" | 1.35 times as likely at the north and south border as in the middle (1.9 before) | 2027-01-01 | chat 2027-01-01 |
| STP-136 | "increase the number of villager ships, decrease the number of pillager ships, the count of villager pillager and rafts should be about equal" | About 260 of each on seed 35 (331, 240 and 224 before); answers the totals left open in STP-122 | 2027-01-01 | chat 2027-01-01 |
| STP-137 | "rafts need more variation in their placement, a grid pattern is visible now" | Rafts leave the ships' slots: starts anywhere at sea, 130 blocks apart or more, in busy and empty patches. The patches are an agent default, unconfirmed | 2027-01-01 | chat 2027-01-01 |
| STP-138 | "forts spawning places other than islands and coasts isnt handled here, these will place in the same step (and be tuned in structure/dungeon tuning) but dont attract pillager ships to spawn in the closest oceans like coast/island forts do" | Coast and island forts get 1 to 3 pillager ships; inland forts get none and are off the ship maps. Coast: up to 300 blocks from the sea, agent default, unconfirmed | 2027-01-01 | chat 2027-01-01 |
| STP-139 | "pillager and villager weights look good" | STP-135 and STP-136 settled | 2027-01-01 | chat 2027-01-01 |
| STP-140 | "rafts only have a 200 block seperation from pillager ships and forts" | 200 for rafts; villager ships keep 500. Changes STP-130 | 2027-01-01 | chat 2027-01-01 |
| STP-141 | "mark a note that the straights/choke points that blockades identify should spawn pillager camps around them more frequently, during surface structure work" | Later: `structure-rates-and-groups #26` | 2027-01-01 | chat 2027-01-01 |
| STP-142 | "next up is the rest of the water structures and feautes. lay out everything left in the water and ill give them families and visualization rules, in the same style ast the s35 water visuals" | Section 5.7. Ends the pins of STP-78, STP-86 and STP-116 | 2027-01-01 | chat 2027-01-01 |
| STP-143 | "dont generate any graphics yet, regenerate the ships graphics that changed when the rest of the ocean graphics are made" | The ship pictures still show the sixth round | 2027-01-01 | chat 2027-01-01 |
| STP-144 | "coastal forts should only be 150 blocks from sea, island forts can be closer. show just these forts, like the coastal villages, in the visuals when they are generated" | Coast fort: 150 blocks or less from the sea. Changes the 300 of STP-138. Inland forts stay off the sea maps | 2027-01-01 | chat 2027-01-01 |
| STP-145 | "counts on ships look good" | 259 / 260 / 258 settled | 2027-01-01 | chat 2027-01-01 |
| STP-146 | "ocean monument spawning is first. these should only spawn in deep oceans, and have a higher frequency farther from coast" | Section 5.8. Deep warm sea counts as deep (vanilla leaves it out): agent default, unconfirmed | 2027-01-01 | chat 2027-01-01 |
| STP-147 | "ocean monuments sshould ahve at least 750 blocks of seperation, and have an average seperation of 1500 blocks" | Section 5.8. Average read as the mean distance to the nearest other monument | 2027-01-01 | chat 2027-01-01 |
| STP-148 | "monuments should spawn on or shortly above the sea bed, without huge pillars lifting the monument to the surface" | Section 5.8; needs code: `structure-rates-and-groups #27` | 2027-01-01 | chat 2027-01-01 |
| STP-149 | "after that is underwater ruins and other structures, break down all of the sources/categories of these and some iso renders to show the categories for me to give rules on" | Section 5.9; rules open: STP-D32 | 2027-01-01 | chat 2027-01-01 |
| STP-150 | "monuments should spawn in deep warm oceans, and spawn in deep frozen oceans as frozen monuments" | Section 5.8; confirms deep warm of STP-146. Frozen: Philip's frozen prismarine, frozen prismarine bricks, frozen dark prismarine and frozen sea lantern, one for each block of a monument. `structures/new #6` | 2027-01-01 | chat 2027-01-01 |
| STP-151 | "ruin guardian statue shouldnt spawn" | Taken out of Philip's ocean ruins | 2027-01-01 | chat 2027-01-01 |
| STP-152 | "big mossy should be frozen - temperate (cold), all the minecraft warms should be in warm/hot (warm) and the minecraft colds in cold. hopo cold is in cold, and hopo warm is in warm" | Cold: frozen, cold and normal sea; warm: lukewarm and warm, deep warm too. Vanilla lays the brick, cracked and mossy version of a cold ruin on top of each other, so mossy ones cannot stand alone | 2027-01-01 | chat 2027-01-01 |
| STP-153 | "philips ruins ocean ruin 1-11 should generate in any climate, with the gravel/sand swapped for the local seabed, the ruins with prismarine only spawn in deep oceans, and ruins with sandstone only spawn in warm oceans" | Section 5.10. Prismarine: 1, 2, 3, 5, 6, 7, 8, 11. Sandstone: 9, 10. Neither: 4. Traces ignored: six sandstone blocks in 8, one prismarine block in 10. Strictness: STP-164 | 2027-01-01 | chat 2027-01-01 |
| STP-154 | "hopo large sunk towns and buildings only spawn in deep oceans, and the size/connecteness and freq needs to be tuned further" | Deep warm included. Sizes: STP-167 | 2027-01-01 | chat 2027-01-01 |
| STP-155 | "ocean fortresses should only spawn in deep oceans and swap the gravel/sand for the local seabed, and spawn in the same pools/rules as ocean monuments (swap to frozen prismarine as well) at a lower frequency, about a third of all monuments" | One pool with the monuments and the same distances; one site in three is a fortress. Frozen stairs, slabs and walls do not exist: STP-165 | 2027-01-01 | chat 2027-01-01 |
| STP-156 | "hopo fossils should spawn 50-75% covered, most commonly in deep and warm oceans, but in any ocean biome" | Read as: most in deep seas and in warm seas. Sunk by half to three quarters of their height; the four flat ones (9, 16, 17, 19) get seabed strewn over as much of them | 2027-01-01 | chat 2027-01-01 |
| STP-157 | "ocean cabin should spawn in deep oceans, with the sand swapped for the local seabed, and relatively common to offset the hidden aspect" | Needs the sea floor as its height instead of y 24 to 44, its cover level with the seabed | 2027-01-01 | chat 2027-01-01 |
| STP-158 | "metastructures should follow their anchor structure" | Groups appear where and as often as their main structure; anchors: STP-168, STP-169 | 2027-01-01 | chat 2027-01-01 |
| STP-159 | "all ruins have a small minumum distance from shore (100 blocks)" | Fossils and cabins as well: agent default, unconfirmed | 2027-01-01 | chat 2027-01-01 |
| STP-160 | "small ruins should spawn relatively uniformly with slight denser and thinner areas in shallow oceans, and less frequently in deep oceans" | Section 5.10; numbers: trial | 2027-01-01 | chat 2027-01-01 |
| STP-161 | "ocean meteroites almost exclusively spawn in deep oceans" | Hit ruins and monuments, and lone meteorites at sea (4 on seed 35 today) | 2027-01-01 | chat 2027-01-01 |
| STP-162 | "sunken towns (in deep oceans only) should spawn in clusters" | Section 5.10 | 2027-01-01 | chat 2027-01-01 |
| STP-163 | "break down any structures not ruled on or potential holes you see" | Section 5.11; STP-D33 to STP-D39 | 2027-01-01 | chat 2027-01-01 |
| STP-164 | "prismarine ruins should only spawn in deep oceans, and the prismarine rule holds here" | Any prismarine: deep only. Of Philip's ruins only 4 stands in cold shallows; 4, 9 and 10 in warm ones. Answers STP-D33 | 2027-01-01 | chat 2027-01-01 |
| STP-165 | "mark a building update plan to implement the frozen prismarine variants and swap on world gen, only use the frozen monument structure for this now" | New frozen stairs, slabs and walls with the swap for everything else: `new-blocks #7` in [plan_update_building.md](plan_update_building.md). Now: monuments in deep frozen sea only (`structures/new #6`); fortresses stay normal prismarine until then. Answers STP-D34, changes STP-155 | 2027-01-01 | chat 2027-01-01 |
| STP-166 | "keep the current loot dist for the towns, tuning and accounting for the large number of chests will be handled in creative loot" | No containers taken out; noted for Creative Loot: `loot-tables #11` | 2027-01-01 | chat 2027-01-01 |
| STP-167 | "use the proposed town clumpings, with small town structures sprinkled through deep oceans as well" | A large town (8 to 12 buildings) in the middle of each cluster, small ones (2 to 5) around it, and 45 lone ones of 1 to 3 buildings per world (number: agent default, unconfirmed). Answers STP-D35 | 2027-01-01 | chat 2027-01-01 |
| STP-168 | "towns, fortresses, and monuments should get the small debris around them, no others" | 2 or 3 small ruins around each. Philip's ruins and lone town buildings get none. Answers STP-D36 | 2027-01-01 | chat 2027-01-01 |
| STP-169 | "metastructures of small+large vanilla and adjacent ruins aref sprinkled in the highest frequency small ruins areas" | Section 5.10: 30 per world in the densest fifth of the sea, one big vanilla ruin with 2 to 4 small ones beside it | 2027-01-01 | chat 2027-01-01 |
| STP-170 | "meteorites should hit 2-5 monuments and fortresses combined" | Section 5.12. Ruins and towns are no longer hit | 2027-01-01 | chat 2027-01-01 |
| STP-171 | "ocean meterorites on the seabed or partially buried (no crator) are the most common, at 10-15 per world for now" | Section 5.12; half of them buried: agent default, unconfirmed | 2027-01-01 | chat 2027-01-01 |
| STP-172 | "3-5 underwater crator meterorites are in each world, which get special rules" | Section 5.12 | 2027-01-01 | chat 2027-01-01 |
| STP-173 | "these place at the deepest parts of deep oceans farthest from shore, and spawn with a wide, flat crator that digs out the deep ocean deeper, these are placed very early so the impact ... can be felt by vegitation, structures, and other featuers" | A step of the terrain itself, before biomes, structures and plants; where it reaches into shallow sea, that turns into deep sea. The world border counts as a shore (agent default, unconfirmed): STP-D40 | 2027-01-01 | chat 2027-01-01 |
| STP-174 | "mark these on a meteroite map with different dots for surface/buried, and the outline of the crator ... with the center marked, and struct monuments/forts marked, on the topo map of the oceans" | [meteorites_35.png](seed_preview/meteorites_35.png); the one sea map drawn before the others | 2027-01-01 | chat 2027-01-01 |
| STP-175 | "identify the ruins w/ magma blocks iun them and give me iso renders by family" | Section 5.14; which ones stand around volcanoes: STP-D42 | 2027-01-01 | chat 2027-01-01 |
| STP-176 | "buried treasure should mostly spawn in hot and warm coastal beaches, with a boost to small islands and tiny land patches far from other coasts ... a low number of gravel and non-coastal beaches can spawn treasure chests" | Section 5.13. Answers part of STP-D38 | 2027-01-01 | chat 2027-01-01 |
| STP-177 | "ensure buried treasure chests are buried at least 8 blocks from water and below sand, and buried shallow at 2-3 blocks deep" | Needs code: vanilla digs down to the first stone under the sand | 2027-01-01 | chat 2027-01-01 |
| STP-178 | "keep monuments and fortresses 1000 (radius) blocks from spawn, ship villages and villager ships 250 blocks from monuments (rafts exempt)" | Monuments and fortresses both; floating markets are ship villages. Rafts inside a villager group go with it. Answers part of STP-D39 | 2027-01-01 | chat 2027-01-01 |
| STP-179 | "villager ships and metastructures shouldnt spawn near graveyards, rafts also exempt" | 300 blocks from every wreck of a graveyard: agent default, unconfirmed | 2027-01-01 | chat 2027-01-01 |
| STP-180 | "coral reefs are only in shallow warm and spawn in large blobs 50-100 blocks from coasts with usual density, with about 33% of shallow warm covered by them" | Section 5.13. Read as: a reef starts 50 to 100 blocks off the coast and reaches out from there; the strip of 50 to 100 blocks alone is 11 to 14 % of the shallow warm sea | 2027-01-01 | chat 2027-01-01 |
| STP-181 | "all icons are square for now" | All sea maps. Answers the symbol part of STP-D32 | 2027-01-01 | chat 2027-01-01 |
| STP-182 | "ice bergs spawn more frequently farther north, and the icicles are also more common farther north on ice sheets" | Section 5.13 | 2027-01-01 | chat 2027-01-01 |
| STP-183 | "sea pickles should spawn uniformly in warm/hot oceans and more frequent at shallow depths, still common up to the shallow portions of reefs, and less common spread about the rest" | Section 5.13. Warm and hot read as the lukewarm and warm shallow sea | 2027-01-01 | chat 2027-01-01 |
| STP-184 | "break down the kelp variations and existing rules, mark a note to ensure all kelp is interchangable and mark any recipes that require 1 specific kelp" | Section 5.15; the kelp review is its own TODO row | 2027-01-01 | chat 2027-01-01 |
| STP-185 | "seagrass spawns commonly in rivers and streams (part of the bed and bank work)" | With `biomes #35`, section 9 of [plan_rivers.md](plan_rivers.md) | 2027-01-01 | chat 2027-01-01 |
| STP-186 | "sea grapes are pinned to the kelp review" | With the kelp row | 2027-01-01 | chat 2027-01-01 |
| STP-187 | "seashells spawn most common in warm/hot beaches and shallows, with a lower chance for temperate beaches/shallows and a very low chance on cold beaches/shallows and deep oceans" | Section 5.13 | 2027-01-01 | chat 2027-01-01 |
| STP-188 | "prismarine geodes only spawn in deep oceans rarely, with many common around monuments and a few common around fortresses" | Section 5.13 | 2027-01-01 | chat 2027-01-01 |
| STP-189 | "ancient corpses should be randomly distributed anywhere on the ocean floor 100+ blocks away from a shore, 2/3 in deep oceans and 1/3 in shallow" | Section 5.13; how many: STP-D46 | 2027-01-01 | chat 2027-01-01 |
| STP-190 | "seafloor work is tied to riverbed work" | Sand, gravel and clay of the sea floor come from the same block bands as the river beds (`biomes #35`) | 2027-01-01 | chat 2027-01-01 |
| STP-191 | "ocean ravines should have a high chance for magma blocks at the bottom of them, similar to the original update aquatic generation. these ravines are common at the borders of deep and shallow oceans" | Section 5.13; Upgrade Aquatic's ravines: STP-D44 | 2027-01-01 | chat 2027-01-01 |
| STP-192 | "blackstone large boulder globs are imbedded in the ocean floor, spekeled with magma blocks, and have a patchy top surfrace of magma, and spawn in clumps very common in volcanic biomes or as clusters under floating islands and sprinkled in deep oceans" | Section 5.13; sizes and numbers: STP-D45 | 2027-01-01 | chat 2027-01-01 |
| STP-193 | "other plants are pinned until the rest of the generation is finished" | Beach, river and lake plants | 2027-01-01 | chat 2027-01-01 |
| STP-194 | "deepslate cabins are left for underground work" | About 15,400 under the sea | 2027-01-01 | chat 2027-01-01 |
| STP-195 | "break down more holes and questions" | STP-D40 to STP-D49 | 2027-01-01 | chat 2027-01-01 |
| STP-196 | "make the impact craters larger and slightly deeper. world border gounds as a shore" | 0.6 to 1.3 km², 1,100 to 1,500 blocks long; floor 20 blocks under the deep floor around it (depth: agent default, unconfirmed). Section 5.12. Answers part of STP-D40 | 2027-01-01 | chat 2027-01-01 |
| STP-197 | "double the current meteorite size on these large impact crators" | AE2's 4 to 16 blocks across become 8 to 32, for the impact craters only | 2027-01-01 | chat 2027-01-01 |
| STP-198 | "volcano coasts get extra of the 8 warm ruins with magma, but also the rest of the warm ocean structures" | Section 5.14: 10 to 20 ruins with magma, 10 to 16 other warm ruins and 3 to 6 fossils per volcano (the last two numbers: agent default, unconfirmed). Answers STP-D42 | 2027-01-01 | chat 2027-01-01 |
| STP-199 | "render each of the kelp blocks and item sets in a grid" | [kelp_sets.png](renders/structures/kelp_sets.png) | 2027-01-01 | chat 2027-01-01 |
| STP-200 | "ocean crators are supposed to be old, so structures and plants have no different in spawning" | Impact craters count as normal deep sea; only the meteorite itself keeps 60 blocks free. Answers STP-D41 | 2027-01-01 | chat 2027-01-01 |
| STP-201 | "make ~5 of the small meteorites have a smaller crater around it, which should be void of structures and very low on features and plants" | 5 of the 10 to 15, crater 120 to 200 blocks wide and 8 deep (size: agent default, unconfirmed); no structure within 20 blocks of it | 2027-01-01 | chat 2027-01-01 |
| STP-202 | "boost treasures to 150, allow a 2.5k search radius for treasure maps and give them a dialoge on search failure 'you can't seem to determine the location from here'" | Section 5.13. Answers STP-D43 | 2027-01-01 | chat 2027-01-01 |
| STP-203 | "make a note that lootr and treasure maps should be integrated so treasure maps always prefer a chest that hasnt been opened, but will fallback to an opened one if none are found. treasure maps should never find a chest the player using it has already opened, failure dialoge is preferred here" | Section 5.13; `lootr #3` | 2027-01-01 | chat 2027-01-01 |
| STP-204 | "make the ravine changes" | 1 in 30 chunks within 150 blocks of the line between deep and shallow sea, 1 in 200 elsewhere, deep warm sea included; half of the floor magma; none in impact craters. Answers STP-D44 | 2027-01-01 | chat 2027-01-01 |
| STP-205 | "ravines should be placed before structures ... and ruins should avoid spawning on/in these ravines with a small minimum seperation" | Order of section 5.13; 12 blocks between a structure and the edge of a ravine (agent default, unconfirmed), for every structure on the sea floor | 2027-01-01 | chat 2027-01-01 |
| STP-206 | "floating boats/rafts should avoid placement on top of these ravines" | 25 blocks from the middle line for ships, 17 for rafts; they move to the nearest free place. Partial and full wrecks 30, debris may lie in ravines (wrecks: agent default, unconfirmed, STP-D53) | 2027-01-01 | chat 2027-01-01 |
| STP-207 | "draw magma ravines in the ocean visuals" | On every sea map. Read as the go for the remaining sea maps too (STP-143, STP-D49): three maps and close-ups of seed 35, ship maps redrawn | 2027-01-01 | chat 2027-01-01 |
| STP-208 | "implement magma boulders rec" | STP-D45 a; section 5.13 | 2027-01-01 | chat 2027-01-01 |
| STP-209 | "keep ocean ancient corpes to 500" | Two thirds deep, one third shallow as before. Answers STP-D46 | 2027-01-01 | chat 2027-01-01 |
| STP-210 | "the rest of the kelp recipe recs should be followed" | STP-D47 a: places by climate, one tag for all recipes but the blocks of each kelp; section 5.15 | 2027-01-01 | chat 2027-01-01 |
| STP-211 | "iimplement rec d48" | Towns 300 blocks from ship graveyards, no ruins on coral reefs, none in lakes and rivers for now | 2027-01-01 | chat 2027-01-01 |
| STP-212 | "prompt for more open items" | STP-D50 to STP-D57 | 2027-01-01 | chat 2027-01-01 |
| STP-213 | "1 in 120 chunks" | Ravines within 150 blocks of the line between deep and shallow sea; replaces the 1 in 30 of STP-204. Answers STP-D51 | 2027-01-01 | AskUserQuestion 2027-01-01 |
| STP-214 | "No ravines in reefs" | 20 blocks between a ravine and a reef. Answers STP-D52 | 2027-01-01 | AskUserQuestion 2027-01-01 |
| STP-215 | "One per world at the edge" | One of the 3 to 5 impact craters cuts into the shallows, 250 blocks or more from a shore. Answers STP-D50 | 2027-01-01 | AskUserQuestion 2027-01-01 |
| STP-216 | "Avoid ravines ... a few hang in one as well" | Partial and full wrecks keep clear, debris may lie in ravines, and 3 to 6 full wrecks per world hang in one (number: agent default, unconfirmed). Answers STP-D53 | 2027-01-01 | AskUserQuestion 2027-01-01 |
| STP-217 | "30% of cold, 20% of warm, half in deep. vanilla kelp is on warm temperate and cold, polar kelp in frozen and cold, ochre in temperate and warm, tounge in warm and hot" | Section 5.15. Cold read as frozen to temperate sea, warm as lukewarm, hot as warm sea. Replaces the places of STP-210. Answers STP-D54 | 2027-01-01 | AskUserQuestion 2027-01-01 |
| STP-218 | "thorny (which should have hurt like berry bushes to swim through, and slow down even more than other kelps when implemented) should spawn off the coasts of volcano, crimson/emerald peak, in ship graveyards, around ocean monuments and fortresses, under floating islands ..., at the edges of the world border, and in mangrove coasts, and replaces all other kelp in those locations" | Section 5.15; damage and slowdown: `ocean-foods #7`. Crimson peak read as the scarlet mountains | 2027-01-01 | AskUserQuestion 2027-01-01 |
| STP-219 | "under floating islands (which should no longer be locations for boats and their metastructures to collect)" | No merchants beside sky islands, no boats within 40 blocks of their footprint; replaces that part of STP-96 and STP-101 to STP-121. Merchants beside sky villages stay | 2027-01-01 | AskUserQuestion 2027-01-01 |
| STP-220 | "5,000 for monuments" | Monument maps of villagers reach 5,000 blocks: they already did, the game counts the radius in steps of 32 chunks (up to 51,200 blocks), so nothing changes. Hopo's maps work like treasure maps. Answers STP-D55 | 2027-01-01 | AskUserQuestion 2027-01-01 |
| STP-221 | "Find a different one" | A second treasure map skips treasures this player already has a map to. Answers STP-D56 | 2027-01-01 | AskUserQuestion 2027-01-01 |
| STP-222 | "Treasure maps and kelp recipes" | Built now: `lootr #3`, `ocean-foods #6` (recipe part). Answers STP-D57 | 2027-01-01 | AskUserQuestion 2027-01-01 |
| STP-223 | "thorny kelp patches on the edges are too large, these should be just within 250 blocks of the world border with some noise. thorny kelp around islands also sticks close" | Border strip 70 to 250 blocks wide, wavering; 30 to 120 blocks off the coasts of volcanoes, scarlet mountains, emerald peaks and mangrove swamps (30 to 120 and 70: agent default, unconfirmed). Replaces the 300 of STP-218 | 2027-01-01 | chat 2027-01-01 |
| STP-224 | "cold ocean is any ocean in the cold band or deep oceans in the temperate band, warm is the warm and hot bands (so lukewarm and warm oceans), hot is warm ocean in the hot band" | The words for every rule of the sea. Frozen stays its own; the shallow temperate sea is in between: kelp share of the cold sea (30 %), vanilla and ochre (agent default, unconfirmed). Section 5.15; [bands and ocean biomes of seed 35](seed_preview/sea_35_climate.png) | 2027-01-01 | chat 2027-01-01 |
| STP-225 | "attempt to generate more small islands near coasts in shallows (but about at least 50 blocks away) and between other bodies of water that dont have deep water between them and as outer small and tiny islands around rare islands" | Read as: off coasts, between two lands with only shallow water between, and around the rare islands. Section 5.16 | 2027-01-01 | chat 2027-01-01 |
| STP-226 | "place magma rocks around the entirety of the large craters half buried, and sprinkle a few around each smaller meteorite" | One every 20 to 34 blocks along the whole edge, 3 to 6 around each other meteorite (numbers: agent default, unconfirmed). Section 5.12 | 2027-01-01 | chat 2027-01-01 |
| STP-227 | "cap all map searchs at 5k blocks" | Unread maps, villagers' maps, all other loot maps. /locate, eyes of ender and dolphins are no maps and keep their reach. Built: `lootr #3` | 2027-01-01 | chat 2027-01-01 |
| STP-228 | "cache the search failure ranges on treasure maps as nbt so future searches can check quicker, cache slightly within the actual search distance" | Built: `lootr #3`; 128 blocks within | 2027-01-01 | chat 2027-01-01 |
| STP-229 | "increase the buried treasures affinity for islands, increase the minimum seperation of treasure chests ... give buried treasure maps a tooltip about lots of treasure being buried where its warm" | Islands under 0.3 km² 70 times (was 25), tiny ones 300 times (was 60), 350 blocks apart (was 150) (numbers: agent default, unconfirmed). Tooltip built: `lootr #3` | 2027-01-01 | chat 2027-01-01 |
| STP-230 | "confirm fishing nets catch kelp by the biome the user/block is in" | They did not, any of the five came up everywhere. Built: by the biome of the plant that is searched: `ocean-foods #6` | 2027-01-01 | chat 2027-01-01 |
| STP-231 | "mark a note to expand hopos maps to many other structure families, including a peculiar map, which points to special structures like mushroom island villages, remote forts, struct monuments/fortresses (if the strike occured correctly, skip if meteorite placement was skipped), ship graveyards, volcano crater, mirage isles, desert buiried ship wreck, etc" | Row `loot-tables #12` | 2027-01-01 | chat 2027-01-01 |
| STP-232 | "in the future, villages will place before ships, and coastal villages will be determined by the village after building its roads and self tagging based on ocean distance" | Row `structure-rates-and-groups #32` | 2027-01-01 | chat 2027-01-01 |
| STP-233 | "remove ravines from future visuals like this" | No ravines on the sea and ship maps; the rules stay | 2027-01-01 | chat 2027-01-01 |
| STP-234 | "close STP-D16" | Closed without thinning further | 2027-01-01 | chat 2027-01-01 |
| STP-235 | "ocean cabins should mostly spawn in deep oceans with a few in shallower parts, 5:1" | As many cabins as before, one in six in shallow sea (agent reading: counted by cabins, not by area). Section 5.10 | 2027-01-02 | chat 2027-01-02 |
| STP-236 | "kelp barriers need to be arder, i see polar kelp extending into temperate. normal kelp should only grow in deep oceans in warm band and nowhere in hot band. tounge kelp should only grow in shallow oceans of warm band. polar kelp should only grow in deep oceans of cold and nowhere in temperate. ochre should only spawn in the deep oceans of the hot band and anywhere in warm" | By temperature band, with a hard line between two bands. Replaces the places of STP-217 and the words of STP-224 for kelp. Polar stays in the whole frozen sea, which no ruling changes (agent reading, unconfirmed); the shallow sea of the hot band has no kelp besides thorny. Section 5.15 | 2027-01-02 | chat 2027-01-02 |
| STP-237 | "sea grapes spawn wherever normal kelp spawns, as singular plants within patches of kelp, so a large patch of kelp has 3-6 sea grapes in it. ensure sea grapes stem texture is the same palette as kelp and give a kelp for every block of stem broken when harvesting" | Places: section 5.15, large from 0.02 km² on (agent default, unconfirmed). Stem and kelp drop built, [ocean_delight.md](ocean_delight.md) "Kelp" | 2027-01-02 | chat 2027-01-02 |
| STP-238 | "magma rocks near small meteorites should be scattered nearby and half buried, not surrounding" | 3 to 7 to one side of each meteorite (numbers: agent default, unconfirmed). Replaces that part of STP-226. Section 5.12 | 2027-01-02 | chat 2027-01-02 |
| STP-239 | "the magma rocks should be a semithin blanket over the large craters, not a perimiter" | About one rock every 35 blocks over the whole floor, uneven (density: agent default, unconfirmed). Replaces that part of STP-226. Section 5.12 | 2027-01-02 | chat 2027-01-02 |
| STP-240 | "sky islands should have 3-8 clusters of magma rocks under them, entirely under their footprint" | Every rock 10 blocks or more inside the footprint. Replaces the 1 to 3 of STP-208 | 2027-01-02 | chat 2027-01-02 |
| STP-241 | "corridor blocking seems to be off in this render, the usual spots are open and bays seem to be defended more" | The small islands of STP-225 made a channel of every gap beside them: 1 strait was left of 8. They count as water there now; a fork has to join waters that are 2,500 blocks apart without it; 35 % of the straits instead of 30 %. Section 5.6 | 2027-01-02 | chat 2027-01-02 |
| STP-242 | "cliffs collecting large shipwrecks closer to them should be significantly stronger compared to elsewhere close to coasts" | Lone partial and full wrecks: up to 14 times the best rate elsewhere, within about 250 blocks (numbers: agent default, unconfirmed). Section 5.6 | 2027-01-02 | chat 2027-01-02 |
| STP-243 | "loose driftwood around jungle and mangrove coasts (not river mouths) should be increased by 3x" | Added on top, none taken from other coasts. Section 5.6 | 2027-01-02 | chat 2027-01-02 |
| STP-244 | "driftwood places last so everything else can be placed without canceling" | Driftwood keeps 30 blocks from ships, villages and wrecks at the surface and nothing gives way to it. Section 5.6 | 2027-01-02 | chat 2027-01-02 |
| STP-245 | "buried treasure needs to be made significantly better to justify long distances, multiply loot table yield by 3x for now but mark a note in creative loot to make it more unique, with some chests holding lesser loot and another treasure map" | Built, [creative_loot.md](creative_loot.md) 2e; note: `loot-tables #13` | 2027-01-02 | chat 2027-01-02 |
| STP-246 | "cap dolphin search, and cap eye of ender search and mark a note in creative magic to determine if this will be an issue" | The same 5,000 blocks as maps (agent reading), built, [creative_loot.md](creative_loot.md) 2e; note: `magic-recipes #4` | 2027-01-02 | chat 2027-01-02 |
| STP-247 | "lower the ship and raft rate in iced over water to 0.35x" | Every group of ships in the frozen sea, shallow and deep, ships off villages too; blockades stay. Rafts already do not start there (STP-109), which stays. Section 5.6 | 2027-01-02 | chat 2027-01-02 |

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
3. **The world is finite, so rare kinds can be missing.** Counted again with the settings after STP-55 to STP-70 on eleven worlds (34 to 36, 39, 45, 47 to 49 and three
   random seeds: 928990717423884246, 2684286551336394920, 57193613370739455), 30 random grids each. Land kinds outside ruins and dungeons: 192. Eight average below one per world:

   | Member | Mean per world | Worlds without it | Cause |
   |---|---:|---:|---|
   | T&T snowy beach outpost | 0.11 | 89 % | 2.7 km² of snowy beach |
   | Meteor shower | 0.12 | 89 % | rare version of a meteorite |
   | Farmer's aquaculture house (beach) | 0.16 | 85 % | frequency 0.03 |
   | Cherry pillager tower | 0.40 | 66 % | 3.1 km² of sakura land |
   | Desert pillager tower | 0.45 | 63 % | weight 3 |
   | Mushroom fields village | 0.46 | 62 % | 3.0 km², frequency 0.16 |
   | Fisher campsite | 0.64 | 54 % | beaches only, weight 15 |
   | Flower forest village | 0.75 | 50 % | 12.9 km², frequency 0.42 |
   | Forest house (Simply Houses) | 1.02 | 40 % | frequency 0.12; the fort, chapel and stonemason the same |

   With its own grid every world lacks 8 to 15 kinds, seeds 34, 35 and 36 lack 9, 8 and 8. Only the End pillager tower never appears, as meant: it belongs to the End.
   No kind at sea, among ruins or among surface dungeons is below 6 per world. Not counted: Nether, End, underground, and starts canceled by terrain or overlaps.

**Structures that cannot generate** (state before STP-55 to STP-70; the Iberian, Nilotic and rustic villages, their outposts and the moss house have biomes since then):

| Structures | Why |
|---|---|
| T&T classic village and outpost | Turned off (STP-46). They list only `biomesoplenty:origin_valley` and `terralith:alpha_islands`; the first is not in the pack, the second not in the clustered world |
| T&T iberian village and outpost | Dry warm grassland and shrubland of Biomes O' Plenty, BYG, Traverse, Jermsy and Wythers (12 biomes, none in the pack) |
| T&T nilotic village | Six flooded jungles and savannas of Wythers, not in the pack |
| T&T rustic village and outpost | 14 autumn forests of Biomes O' Plenty, BYG, Traverse, Wythers and others, none in the pack |
| Farmer's Structures moss house (`cooks_moss`) | Lists only `minecraft:cherry_grove`, which 1.19.2 does not have |
| Farmer's Structures Aether and Undergarden houses | Only in dimensions the pack does not have; also turned off |
| Seven ruined portals, Unwrecked Ships' Nether ship | Turned off by the pack |
| Vanilla stronghold and fortress, Better Dungeons' small Nether dungeon | Stopped in code by the mods that replace them |
| Vanilla shipwreck and beached shipwreck, Farmer's carp house, Terralith's underground cabin, Nullscape's phantom nest | In no structure set, so nothing ever rolls for them |

Beautify's five botanist houses were on this list because the mod ships their biome tags empty; they have biomes since STP-48.

Not dead: waystone ruins and meteor shower (the first reader missed a tag). The map cannot judge Farmer's sushi house (needs a river, which the map has only as a line) and cave structures.
Eugene's castle is not dead either: `eugene:castle` was split into the red roof castle (settlement), the undead castle (surface dungeon) and the ruined drum tower (ruin).

### 1.2 Seeds

34, 35 and 36 are the owner's references. 47 is an archipelago of ten landmasses, the largest 36 km²; 48 a supercontinent of 249 km²; 49 five middling landmasses with the
longest coast (376 km) of 48 seeds looked at. Numbers 39 to 46 belong to [plan_continents.md](plan_continents.md).

### 1.3 Special islands

Mushroom islands, sky islands and mirage isles keep their distance (STP-65): 2,500 blocks from each other, 400 or more from the border, large mushroom islands 600. All of them are wilderness.
Each of the worlds 34 to 36 has two large mushroom islands (STP-45); their old small mushroom spots stay.

| Seed | Larger, km² at x, z | Smaller, km² at x, z | Sky islands moved |
|---|---|---|---|
| 34 | 1.30 at 4100, 6940 | 0.70 at -20, 11200 | summer |
| 35 | 1.25 at 2960, -1260 | 0.69 at 6960, 4420 | winter |
| 36 | 1.30 at 5560, -6820 | 0.69 at 6920, -3200 | spring, summer, autumn, both winters |

[special_islands.py](seed_preview/structures_src/special_islands.py) made these changes in the approved layers and has to run again after every new export of them.
For the generator itself: `structure-rates-and-groups #15`, and [mushroom_islands.patch](seed_preview/structures_src/mushroom_islands.patch), written against round nine, not applied.

### 1.4 Regions

Wilderness is drawn first, then the swamp and mushroom areas (STP-70), then the settled areas. Rules and values of wilderness and settled land:
[plan_continents.md](plan_continents.md) CNT-126 to CNT-131; it also gives every settled area a type and a founding area, where settlements may start (STP-38; not used by the placement yet). Numbers in [structure_map_rules.json](seed_preview/structure_map_rules.json).

![Wilderness and settled areas on seeds 34 to 36](seed_preview/structure_regions_34_36.png)

| Seed | Land km² | Wilderness | Settled | Areas |
|---|---:|---:|---:|---:|
| 34 | 300 | 60 % | 9 % | 39 |
| 35 | 274 | 64 % | 9 % | 36 |
| 36 | 277 | 68 % | 7 % | 35 |

[Seeds 47 to 49](seed_preview/structure_regions_47_49.png) still show the old look and rules.

Land of the village kinds (km² per world, mean of the three seeds):

| Village | Fitting biomes | Outside wilderness | In settled areas |
|---|---:|---:|---:|
| Mushroom | 3.0 | 0.2 | 0.8 |
| Nilotic | 15.4 | 0.2 | 0 |
| Beach | 9.7 | 6.0 | 0.2 |
| Vanilla snowy | 37.8 | 9.6 | 0.8 |
| Flower forest | 13.0 | 2.9 | 0.6 |
| Swamp | 12.3 | 0.4 | 1.1 |
| Jungle, sparse jungle | 23.6 | 5.4 | 1.2 |
| Viking, grove, snowy slopes | 85.8 | 34.2 | 5.2 |
| Badlands (red sand, desert, savanna) | 72.3 | 34.3 | 8.5 |
| Iberian | 59.9 | 37.4 | 12.3 |
| Rustic | 107.0 | 57.4 | 12.2 |

About 13 of the 60 km² of Iberian land lie in the cold band, where the same plains, forests and steppes grow (`structure-rates-and-groups #16`).

**Biomes no settlement accepted before STP-55:** dark forest, haze mountain, stony peaks, jagged peaks, stony spires, windswept spires, frozen peaks, glacial chasm, volcanic peaks, volcanic crater,
scarlet mountains, emerald peaks, basalt cliffs, the four skylands, stony shore, and the frozen seas. As a map: `outline 34 '!settlements'`.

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

### 1.6 Pictures of structures

`python3 tools/structure_render.py structure <id>` puts a structure together from the jars on flat ground and draws it from two corners, without the game; `pieces` draws every building on one sheet, `blocks` writes the block list. Entities, crops and trees are left out. Glassy white blocks belong to mods the pack does not have.

| Structure | Picture | Blocks not in the pack |
|---|---|---|
| Iberian village, outpost | [village](renders/structures/exclusives_village_iberian.png), [outpost](renders/structures/exclusives_pillager_outpost_iberian.png) | none |
| Nilotic village | [village](renders/structures/exclusives_village_nilotic.png) | none; three houses in its list are missing from the mod itself |
| Rustic village, outpost | [village](renders/structures/exclusives_village_rustic.png), [outpost](renders/structures/exclusives_pillager_outpost_rustic.png) | none |
| Moss house | [three variants](renders/structures/farmers_moss_house_pieces.png) | pink petals only (2 %) |
| Carp house | [three variants](renders/structures/farmers_carp_house_pieces.png) | tackle box and worm farm (under 1 %) |
| Aether houses | [three variants](renders/structures/farmers_aether_pieces.png) | 97 % |
| Undergarden houses | [five variants](renders/structures/farmers_undergarden_pieces.png) | 96 % |
| Eugene's castle | [castle](renders/structures/castle.png) | none |
| Mangrove pillager tower | [tower](renders/structures/mangrove_pillager_tower.png) | |
| Swamp village, outpost | [village](renders/structures/village_swamp.png), [outpost](renders/structures/pillager_outpost_swamp.png) | |
| Badlands, wooded badlands village | [badlands](renders/structures/village_badlands.png), [wooded](renders/structures/village_wooded_badlands.png) | |
| Snowy villages | [Viking](renders/structures/village_snowy_taiga.png), [grove](renders/structures/village_grove.png), [slopes](renders/structures/village_snowy_slopes.png), [vanilla, all houses](renders/structures/vanilla_snowy_village_pieces.png) | |
| Jungle villages | [jungle](renders/structures/village_jungle.png), [sparse jungle](renders/structures/village_sparse_jungle.png) | |
| Floral houses | [all seven](renders/structures/floral_houses.png) | |

Block lists: [requested_structures_blocks.csv](renders/structures/requested_structures_blocks.csv).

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

Two areas (STP-37, STP-38): the settled area is the limit for every piece; the start area inside it is smaller, but reaches the edge where that is a coast, and follows rivers and
lakes at a set distance. Order of placing (STP-39): settlement metas in the start area, more settlements, structures that belong to settlements (way signs later), then all other
families, and a last pass that reports what is still missing (STP-30, STP-40).

To investigate: paths from a village to the nearest river or coast when it does not stand on water.

### 5.5 Rules by place

Starts per 10 km² today, mean of the six seeds (`stats` settings, no trial rules). Except in desert and mesa, ruins hardly care where they are:

| Land | Ruins | Houses, camps | Pillagers |
|---|---:|---:|---:|
| Jungle | 141 | 10 | 23 |
| Swamp | 139 | 49 | 26 |
| Flower | 139 | 41 | 27 |
| Forest | 132 | 57 | 26 |
| Cold | 131 | 58 | 26 |
| Mountain | 129 | 30 | 15 |
| Plains | 128 | 60 | 24 |
| Frozen | 124 | 45 | 26 |
| Savanna | 121 | 54 | 28 |
| Mesa | 44 | 50 | 30 |
| Desert | 39 | 26 | 30 |

Ships by coast (STP-42; the ship types are taken back by STP-102, the wrecks stay): vanilla wrecks and trading ships off plains, forest and savanna; pillager ships and longships off cold and frozen coasts; warships and rafts off jungle
and swamp; graveyards off basalt cliffs, white cliffs and stony shores.

Today ships are even over all seas (17 per 10 km²), and so are sea ruins and wrecks (351 to 396). Sky villages: about 125 per world, two thirds over the sea, 44 % of those within 500 blocks of a shore.

### 5.6 Ships and wrecks (STP-71 to STP-78)

Today's sea, twelve worlds: [every kind with count, distance, depth and coast](seed_preview/ocean_structures.csv), [map of seed 34](seed_preview/ocean_structures_34.png),
[seed 35](seed_preview/ocean_structures_35.png). Against three censuses of the game: 0.73 ruins and wrecks per sea slot simulated, 0.72 built; ships 1.01 and 1.12 (34 ships).

**Who sails what** (read from the templates):

| Crew | Ships |
|---|---|
| Pillagers | T&T pillager ship, Blocky Siege's ship, longship, warship, and one in four Unwrecked Ships |
| Villagers | T&T ship village, trading ship, three rafts, and three in four Unwrecked Ships (merchant, privateer) |

Unwrecked Ships pick their crew inside the ship, so they have to be split in two before the distance rule can treat them apart.

**Wrecks: what exists.** Revamped Shipwrecks builds a wreck from a front, a middle and a back in eight wood pairs and six ways of lying. Each part comes from nearly whole to scattered: sunk, damaged, degraded, destroyed, debris.
One list mixes them all today.

**Structures built from it** (`tools/gen_wrecks.py` writes them into Creative Worldgen): `creativeworldgen:wreck/<position>_<size>`, twelve in all. Positions `sunk`, `beached`, `floating`, `frozen`; sizes `debris`, `partial`, `full`.
They only name the mod's templates and never copy them, and load only while Revamped Shipwrecks is installed (`packs/revamped_shipwrecks/`). They are in no structure set, so nothing generates by itself yet; `/place structure` shows them.

- **Mostly full:** a whole or damaged middle, with the bow and stern the mod gives it. **Partial:** a broken middle, or only a bow or stern. **Debris:** hull chunks, broken middles and loose planks.
- **Beached** (STP-95): seven in ten are buried. The depth follows from the height of each template, so a low hull shows 1 to 3 blocks and one with a mast more of the mast. Of 4,000 put together outside the game for each size, the buried ones show 22 to 25 % in the middle; 2 to 4 % of the partial and mostly full ones are under the sand completely. The others lie 2 to 4 blocks deep.
- **Sunk:** up to 3 blocks in the sea floor. **Floating:** 3 to 5 blocks under water, debris 1 or 2.
- **Frozen:** on the ice sheet at sea level. Up in an iceberg needs code, because the height of the ice is not known when a structure is placed.
- The mod's own beached wrecks go up to 15 blocks deep.

**Trial, seventh round** (ravines, STP-206; reefs, monuments and graveyards, STP-178 to STP-180; square marks, STP-181) on the approved sea depth (CNT-141), seed 35 without straight coasts (CNT-142): [inhabited ships](seed_preview/ships_35_inhabited.png), [wrecks](seed_preview/ships_35_wrecks.png), [wrecks from close up](seed_preview/ships_35_wrecks_close.png),
[driftwood](seed_preview/ships_35_driftwood.png), [the new places from close up](seed_preview/ships_35_places_close.png), [wood of the nearest coast](seed_preview/ships_35_wood.png), [counts](seed_preview/ships_35.csv).
**The pictures are one step behind** (STP-143): rafts, coast forts and the volcano's crater changed afterwards; the numbers below are the new ones. They are drawn again with the other ocean pictures.
Where no ruling names a number it is an agent default, unconfirmed; all of them stand at the top of `structures_src/ocean_ships.py`.

**Inhabited ships** (STP-73 to STP-75, STP-85, STP-90 to STP-93, STP-129 to STP-136)

| | Where | Seed 35 |
|---|---|---:|
| Pillager ships | 500 blocks or more from a shore; ten times as likely at 2,000 blocks as at a shore, 1.35 times at the north and south border as in the middle, four times from 5,400 blocks east or west on as at x = 0. A start in shallow water gets a second try in deep water | 66 starts, 19 of them fleets |
| Villager ships | Near the shore, falling off to 1,200 blocks; 4.7 times as likely at x = 0 as at the east and west border. A start in deep water gets a second try in shallow water | Left: 61 alone, 35 merchant convoys, 7 floating markets |
| Villager rafts | Anywhere 150 blocks or more from a shore, 130 from each other, slowly rarer up to 3,000 blocks; busy and empty patches about 1,100 blocks wide; none in frozen seas (STP-137) | 124 starts; left: 85 alone, 31 convoys |
| Raiding parties | Deep sea, 400 blocks or more from a shore, 700 from other pillagers, 2,500 from each other; 3 to 6 per world | 3 |
| Blockades in straits | Shallow channels between two shores 130 to 1,000 blocks apart, the way around 2,500 blocks or more, 3 km² of water or more on both sides; 35 % of them, longest way around first, 2,500 blocks apart. The added small islands count as water (STP-241) | 9 of 26 |
| Blockades where channels fork | Three or more channels from 160 blocks wide meet in shallow water, and without the fork two of them are 2,500 blocks or more apart, so that no bay counts (STP-241); half of them, at least one | 1 of 1 |
| Blockades at river mouths | Rivers from 3,000 blocks; three in ten, at least one | 4 |
| Pillagers off a coastal village | One in five villages, 240 to 420 blocks off the shore, three in four a fleet; none within 600 blocks of a blockade | 28 of 122 villages, 21 fleets |
| Villager ships off a coastal village | Medium 1, large 2, town or fortified village 3; 60 to 160 blocks off the shore. The village touches the coast | At 27 villages |
| Fort islands, coast forts, castle islands | 1 to 3 pillager ships off a fort, 1 or 2 villager ships off a castle, 100 to 240 blocks off the shore. Coast: fort up to 150 blocks from the sea (STP-144) | 4 and 1 forts, 3 castles; 8 forts inland have none |
| Beside sky villages | A merchant convoy 40 to 150 blocks from the edge, never below it; none beside sky islands any more (STP-219) | 6 |
| Rafts on large lakes, on large rivers | 30 % per lake from 0.1 km², 10 % per river from 3,000 blocks, tunnels included | 3, 2 |
| Pillager boats in wilderness rivers | Up to 10, at least 1,500 blocks apart, river at sea level, not on a lake | 10 |

- **Frozen sea** (STP-247): 35 % of the ships that the same place would have without ice; 36 of 55 groups left out on seed 35, 36 of 51 and 23 of 35 on seeds 34 and 36. No rafts start there (STP-109).
- **All ships on the map:** pillagers 244, villagers 227, rafts 256 (259, 260 and 258 before STP-247). A ship village counts as one. The starts that give this (`SHIPS`) fit seed 35; in the game the three rates have to be set from a count over several seeds.
- **Pillager-free zone** (STP-132): 1,500 blocks around spawn for ships, forts, villages under siege, outposts, camps and siege vehicles. Nearest on seed 35: a ship at 1,651 blocks, a fort at 2,984.
- **Distance between villagers and pillagers** (STP-130, STP-140): villager ships keep 500 blocks from pillager ships and forts, rafts 200. The villagers give way: 49 groups left out on seed 35, 16 of them the ships of a village with pillagers off its shore or nearby. Nearest pairs left: 509 and 226 blocks.
- **No grid in the rafts** (STP-137): every raft start used to lie in the same 17 % of its 768-block cell, which drew the grid; now 15 % lie there, as chance has it. In the game: a set of their own with no separation and a low frequency, instead of a share of the ships' slots. Ships stay on the slots.
- **Raiding party** (STP-131): 1 to 3 villager ships or rafts within 60 blocks, 1 to 3 pillager ships around them within 150, 1 or 2 mostly full wrecks on the sea floor below.
- **Blockade** (STP-134): in the middle between the two shores. 2 to 5 ships about 105 blocks apart along the channel (fleets at sea from 44), staggered to both sides, all parallel, some facing the other way, 45 blocks or more off the land.
- **Forts** (STP-129): 600 blocks or more from any village, and alone on their island. On seed 35 three of the four fort islands also held a village and land forts stood 100 to 400 blocks from one; now 601 blocks at the least, 746 in the middle, all 13 forts still find a place on each of the seeds 34 to 36.
- **North and south** (STP-135): 35 % of the pillager starts lie in the northern and southern sixth of the world (51 % before), which hold 36 % of the sea: no pull is left to see on seed 35.
- **Second try:** once, up to 320 blocks away along each axis. Where that misses too, the ship stays where it was. 97 % of the pillager starts end up in deep water, 71 % of the villager starts in shallow water.
- **Merchant convoy:** 2 or 3 villager ships with up to 2 rafts. **Floating market:** the Towns & Towers ship village with 1 or 2 ships and 2 to 4 rafts, in shallow water too (STP-101).
- The [ship village](renders/structures/village_ocean.png) is 10 boats on 78 x 74 blocks and reaches 2 blocks under the surface block; [the whole market](renders/structures/floating_market_mock.png), put together for the picture. Its start pool is empty two times out of three, so only one start in three would build until that is changed. The maps do not count this.

**Wood** (STP-98, STP-99, STP-102, STP-104, STP-109, STP-112, STP-123, STP-128): the share that takes the wood of the nearest coast; the rest is random. The nearest coast is the nearest land biome behind the beach; its wood is an agent table (`wood_of`).

| | Wood of the nearest coast | Woods that exist |
|---|---|---|
| Partial and mostly full wrecks at sea | about two thirds, as villager ships | oak, spruce, birch, jungle, dark oak; the others by swapping the wood |
| Debris at sea | 50 % | the same |
| Every wreck piece on land (beach, desert), in lakes and in rivers | 75 % | the same |
| Villager ships | about two thirds | Unwrecked Ships in all seven; trading ship and ship village in one, the others by swapping the wood |
| Rafts | always | one, the others by swapping the wood |
| Pillager ships | Unwrecked Ships always; the others one wood | all seven; one |

[Every ship, and the coast it looks made for](renders/structures/ships_by_biome.png) (a proposal; no type is tied to a climate, STP-125).

**Loot of wrecks by size** (STP-124; not built). Today the chests come with the hull parts, and the position has no effect. By position: `loot-tables #10`.

| | Chests |
|---|---|
| Debris | None, rarely one with supplies |
| Partial | Supplies and map, rarely treasure |
| Mostly full | Supplies, map and treasure |

**Wrecks** (STP-71, STP-72, STP-83, STP-84)

| | Shallow sea | Deep sea | On land |
|---|---|---|---|
| Debris | 22 per km² at the shore, thinning out to 3.5 | Blanket of 3.5 per km², uneven (0.15 to 2.3 times that) | 451 |
| Partial | Most at about 280 blocks from the shore | Anywhere | 32 |
| Mostly full | Most at about 560 blocks | Anywhere | 6 |

- Near the border debris lies 14 per km² thick up to 600 blocks from it, and back to normal at 1,400.
- Partial and mostly full wrecks at sea: 67 % in shallow water. Middle distance from the shore there: debris 169 blocks, partial 244, mostly full 349.
- All pieces: 4,551 debris, 754 partial, 208 mostly full (83, 14 and 4 %), STP-94.
- **Cliffs** (STP-242): partial and full wrecks outside graveyards lie 11.6 per km² thick within 250 blocks of high cliffs and 1.7 off other coasts (seeds 34 and 36: 13.9 and 1.9, 11.1 and 1.4); 191 of 747 on seed 35. Graveyards off cliffs start within 300 blocks of them (450 before).
- Three in ten wrecks have 1 to 4 pieces of debris around them. In the frozen sea 20 % of the pieces in shallow and 10 % in deep water are frozen in (STP-126).
- **Blockades** (STP-117): 4 to 7 pieces on each side along the channel, one in three a partial wreck, 120 to 420 blocks away.
- **Raiding parties** (STP-131): 1 or 2 mostly full wrecks, sunk, within 120 blocks.
- **River mouths** (STP-113): rivers from 3,000 blocks; 7 to 13 pieces of debris and 1 to 3 partial wrecks, sunk, within 380 blocks. Of two sea ends the one nearer to spawn is the mouth (RIV-25).
- **Lakes and rivers** (STP-111): debris on the bed, 6 per km² of lake and one per 5,000 blocks of river; 17 and 34 on seed 35.
- **Deserts** (STP-119): 1 to 3 mostly full wrecks in sand deserts, 150 blocks or more from the sea and 2,500 from each other; 1 on seed 35.

**Graveyards** (STP-76, STP-79, STP-82): 16 to 28 pieces spread over up to 550 blocks around a point 150 to 450 blocks off the shore.

- Unique islands: three in five have any. 1 graveyard under 0.35 km², 2 under 0.8, 3 above. Seed 35: 9 graveyards around 5 of 8 islands.
- Elsewhere: 5 per world, in turn on coral reefs and off high cliffs, 1,800 blocks apart.
- **Coral reefs** grow in the shallow warm ocean where the game's own noise for corals is above zero; that noise is the same in every world. Worked out with it, seed 35 has 11 km² of reef.
- **High cliffs:** white, basalt, frozen, granite and Yosemite cliffs, stony shore, glacial chasm. Ground within 100 blocks of the sea is mostly above y 90 there, against y 68 on beaches.

**Driftwood** (STP-81): shallow sea only, 230 places where the first trial had 575 in the same water, 2.5 times fewer. One place is 1 to 4 logs; the logs exist, a structure that places so few does not.

- Ten times the rate off mangrove swamps and jungle in the lukewarm and the warm sea, and three times that since STP-243: 343 of 455 places on 9 % of the shallow water of seed 35 (225 places before). None off sand, red sand and gravel deserts. The same low rate off all other land.
- **Last of all** (STP-244): driftwood comes after every ship, wreck and structure, keeps 30 blocks from what floats or stands in the water, and nothing ever gives way to it.
- **Fans at river mouths** (STP-114, STP-115): 40 to 65 places up to 950 blocks out where the high rate holds, 9 to 15 places up to 380 blocks out at temperate rivers from 600 blocks; shallow water only. 3 and 7 on seed 35.
- **Under sky islands** (STP-121): 32 places per km² below the island and 120 blocks around it; 104 on seed 35.
- Flotillas: 6 per world, only in the tenth of that water farthest from the shore (500 to 630 blocks on seed 35).

**Pinned**

- **Ghost ships** (STP-100, STP-103): ships still afloat without mobs, with little and old loot. Copies of existing ships, made old by hand before any of them generates. Around mushroom and mirage islands, and rarely near the world border; 1 to 3 per world in all.
- **Ships in and on the ice** (STP-109): frozen versions of rafts and other ships, for the frozen seas.
- Not pinned any more: sea ruins, fossils, meteorites, fortresses, monuments and ocean cabins, section 5.7 (STP-142).

Villages stand where today's settings put them. River width is not checked; the smallest pillager ship is 28 x 11 blocks. Sea ruins, fortresses and monuments are not on these maps.

### 5.7 Everything else in the water (STP-142)

What the pack puts in the water besides ships, wrecks and driftwood. Rules since then: sections 5.10 to 5.15. Counts: seed 35 with the approved sea depth and today's rates, before terrain and overlaps cancel any.
Sea of seed 35: 366 km², shallow / deep per climate: frozen 36 / 40, cold 27 / 30, normal 54 / 65, lukewarm 31 / 31, warm 23 / 29 km².

**Structures**

| Structure | Seed 35 | Nearest of its kind, middle value | Sea | Size in blocks (long x high x wide) | Notes |
|---|---:|---:|---|---|---|
| Small ruins, cold (vanilla) | 1,663 | 193 | frozen, cold, normal | 1 to 9 houses | |
| Small ruins, warm (vanilla) | 1,258 | 152 | lukewarm, shallow warm | 1 to 9 houses | |
| Small ruins, cold (Hopo) | 1,696 | 187 | frozen, cold, normal | 7 x 7 x 7 | 40 kinds |
| Small ruins, warm (Hopo) | 1,162 | 160 | lukewarm, shallow warm | 9 x 7 x 8 | 40 kinds |
| Sea ruins (Philip's) | 1,901 | 225 | all | 10 x 7 x 10, up to 18 | 11 kinds and a guardian statue |
| Large ruins (Hopo) | 1,608 | 161 | deep, not warm | mostly 50 to 90 each way and 24 high, up to 160 | copper, coral, food, materials, prismarine, stone |
| Ocean fortress (Philip's) | 812 | 240 | deep, not warm | 55 x 21 x 43 | guardians and drowned |
| Fossils (Hopo) | 1,690 | 165 | cold and lukewarm, shallow and deep; shallow normal | 12 x 4 x 12, up to 26 | 20 kinds |
| Ocean monument (vanilla) | 68 | 1,075 | deep, not warm | 58 x 23 x 58 | guardians |
| Ocean cabin (Subterrestrial) | 14,912 | 96 | all | 11 x 5 x 7 | always between y 24 and 44, whatever the floor: buried in shallow sea, can hang in the water in the deep |
| Group: sunken ruin cluster | about 2,160 | | as its middle | | half of Hopo's large ruins, Philip's ruins and fortresses, with 2 or 3 small ruins |
| Group: underwater meteorite | about 430 | | as its middle | | one in ten of the same, hit by a sky stone meteorite |
| Group: struck monument | about 17 | | deep | | one in four monuments |

About 2.5 times as many deep-sea structures as before the sea depth was changed: on average about 335 fortresses and 28 monuments per world with the old depth, those in groups included ([old counts](seed_preview/ocean_structures.csv), which list groups apart).

**Features.** Tries per chunk from the worldgen files and the mods' code, as a number for seed 35 where they can be counted.

| Feature | Seed 35 | Where |
|---|---:|---|
| Icebergs, white | 18,500 | frozen, shallow and deep: 1 chunk in 16 |
| Icebergs, blue | 1,500 | the same: 1 in 200. Blue ice veins in the icebergs besides |
| Icicles, ice crystals, frost | everywhere | on the ice of the frozen sea |
| Coral reefs (trees, claws, mushrooms) | 11 km² | shallow warm sea, where the reef noise is above zero |
| Sea pickles | 5,500 patches | shallow warm sea |
| Kelp | forests by noise | cold, normal, lukewarm |
| Seagrass | everywhere | all but frozen, most in warm seas; rivers |
| Wild sea grapes | 11,100 | lukewarm, shallow warm: 1 in 30 |
| Seashells | 2 patches per chunk | all seas but deep warm; beaches and rivers |
| Sand, gravel and clay patches | 1 in 3, 1 in 5, 1 in 5 | sea floor, rivers |
| Magma with bubble columns | common | flooded caves under the floor, not on the floor itself |
| Prismarine geodes and large prismarine crystals | 20,400 tries | on the deep floor, not warm: 1 in 32 |
| Amethyst and ore geodes | | under the floor; 1 in 10 may break through |
| Prismarine coral (Upgrade Aquatic) | rare | caves that open to the sea |
| Ancient corpses | 37,400 | sea floor: most in deep cold (1 chunk in 16), fewest in shallow warm (1 in 290); none in deep warm |

**Rivers, lakes, shore**

| | Seed 35 | Where |
|---|---:|---|
| Seagrass, sugar cane, pickerelweed, flowering rush, river trees, firefly bushes, rice by jungle, duck and goose nests | not counted | rivers; the clustered world has rivers and lakes as lines and areas, not as biomes yet |
| Lakes and ponds | 0 | 3 km² of lakes, 29 ponds: nothing of their own besides the wreck debris and rafts of 5.6 |
| Aquaculture farms, cod and mixed (Farmer's Structures) | 82 | land; 7 of them within 150 blocks of the sea |
| Fisherman's houses, fish shop, fisher camp, beach aquaculture, sushi house | 14, 4; 7; 2; 0; 0 | land by the shore; the sushi house needs a river biome |
| Beach village, beach outposts | 4, 10 | beaches; part of settlements and pillagers |
| Beach plants, seashells, salt, moyai, turtles' beaches | not counted | beaches |

**Asked for or noted, not built:** ruins with magma around volcano biomes (STP-120), Philip's frozen ocean monument (`structures/new #6`), ocean currents (`biomes #42`), springs with bubble columns (`biomes #38`), ghost ships and frozen ships (pinned, 5.6).

**Found on the way**

- **Deep warm sea is nearly empty** (29 km² on seed 35): `minecraft:deep_warm_ocean` is Terralith's and missing from the tag `#minecraft:is_ocean`, and it is missing from the structures' biome lists too. It gets wrecks, Philip's ruins and cabins, but no other ruins, fossils, fortresses, monuments, corpses or seashells, and hardly any sea animals.
- Vanilla's and Hopo's small ruins do the same job in the same places: 5,779 in all, more than half of all sea ruins.

### 5.8 Ocean monuments (STP-146 to STP-148)

Counts from `structures_src/ocean_sites.py`; no picture yet (STP-143).

| Seeds 34, 35, 36 | |
|---|---|
| Monuments | 60, 55, 56 (68 on seed 35 with today's rates) |
| Distance to the nearest other | at least 806, 762, 784 blocks; mean 1,567, 1,573, 1,497 |
| Per 10 km² of deep sea, by distance from the shore: up to 600 / 1,000 / 1,500 blocks / beyond | 0.7 / 2.3 / 4.8 / 4.7; 0.7 / 2.3 / 4.4 / 5.6; 0.9 / 1.9 / 4.1 / 5.2 |

- **Place:** the whole building and 60 blocks around it lie in deep sea, 200 blocks or more from the border. The chance rises with the square of the distance up to 1,800 blocks from a shore. The 60, 200 and 1,800 are agent defaults, unconfirmed.
- **Today** they roll on a grid of 512 blocks with 112 blocks at least between two, wherever the deep sea is. In the game the new rule needs the placement code of `structure-rates-and-groups #5`.
- **Height:** vanilla always builds the monument from y 39 to 61, just under the surface, and fills columns from it down to the floor. Over a deep floor these are the huge pillars.
  Planned: move the whole building down when it is placed, onto the sea floor under it, so that columns only even out the slope. A few blocks above the floor at most; where the floor under the 58 x 58 blocks is too uneven, no monument.
  Also to move: its rooms, the guardians' area, the struck monument's meteorite, and the rebuild when a half-made monument is loaded from disk.

### 5.9 Sea ruins and other sea structures by source (STP-149)

[One of each in one scale](renders/structures/sea_structures_by_source.png), [cold beside warm](renders/structures/sea_ruins_cold_and_warm.png). Water is left out. Counts: section 5.7. Loot and mobs are what the mods' files hold.

| | Source and kind | Kinds | What it is | Sea | Loot and mobs | Picture |
|---|---|---|---|---|---|---|
| A | Vanilla, cold | 8 small, 4 big | Collapsed huts of stone brick, mossy and cracked, polished granite | frozen, cold, normal | a chest, drowned | [all](renders/structures/sea_ruins_vanilla_cold_pieces.png) |
| B | Vanilla, warm | 8 small, 4 big | The same in sandstone | lukewarm, shallow warm | a chest, drowned | [all](renders/structures/sea_ruins_vanilla_warm_pieces.png) |
| C | Hopo small, cold | 30 stone, 10 with copper roofs | Nearly whole huts, towers, pavilions | frozen, cold, normal | 2 containers, drowned in some | [all](renders/structures/sea_ruins_hopo_cold_pieces.png) |
| D | Hopo small, warm | 30 sandstone, 10 with copper roofs | The same in sandstone | lukewarm, shallow warm | 3 containers | [all](renders/structures/sea_ruins_hopo_warm_pieces.png) |
| E | Philip's, stone | 6 (1, 4, 5, 6, 10, 11) | Broken towers and rubble, one large castle | all | a chest in most; drowned or guardian spawners in some | [all of Philip's](renders/structures/sea_ruins_philips_pieces.png) |
| F | Philip's, prismarine | 4 (2, 3, 7, 8) | Arches, a broken dome | all | as above | the same |
| G | Philip's, sandstone | 1 (9) | Low walls | all, also frozen | as above | the same |
| H | Philip's, guardian statue | 1 | A guardian 18 blocks across, 1 in 12 of Philip's ruins | all | 5 chests, 2 guardian spawners | the same |
| I | Hopo large: sunken town | 20 buildings (a 21st, coral 4, is never picked), 2 streets | 2 to 11 buildings joined by lamp-lit streets, themes mixed: copper, coral, food, materials, prismarine | deep, not warm | about 18 containers per building, armed drowned | [town](renders/structures/underwater_ruins.png), [buildings](renders/structures/sea_ruins_hopo_large_pieces.png) |
| J | Philip's ocean fortress | 1 | A flat ruined hall with prismarine towers | deep, not warm | 11 chests, guardians and drowned | [fortress](renders/structures/ocean_fortress.png) |
| K | Hopo fossils | 20 | Skeletons, spines, skulls of bone blocks | cold, lukewarm, shallow normal | none | [all](renders/structures/sea_fossils_pieces.png) |
| L | Subterrestrial ocean cabin | 1 main room, 4 ends | Small prismarine shelter under sand | all | 1 or 2 chests | [cabin](renders/structures/ocean_cabin.png) |
| M | Groups | 3 | Ruin with small ruins around it, ruin with a meteorite, monument with a meteorite | | | none: the meteorite is made by code |

- **Cold and warm** differ in material only: stone brick against sandstone. Philip's ruins do not look at the climate: prismarine, stone and sandstone stand in every sea.
- **A and C, B and D** do the same job in the same seas.
- **The sunken towns** are the largest source of loot in the sea: about 1,600 on seed 35, one every 161 blocks, with about 90 containers each.
- Guardians and skeletons of the sunken towns never appear: the mod looks for them under a wrong path (`structure-contents #8`).

### 5.10 Sea ruins, towns, fortresses, fossils, cabins: trial (STP-150 to STP-162, STP-164 to STP-169)

[Map of seed 35](seed_preview/sea_35_ruins.png), [close-ups](seed_preview/sea_35_close.png), fossils and cabins on the [map of small finds](seed_preview/sea_35_finds.png). Counts from `structures_src/ocean_sites.py all <seed>`, maps from `structures_src/sea_maps.py`. Every number without a ruling is an agent default, unconfirmed, and stands at the top of these files.

| | Rule of the trial | Seeds 34, 35, 36 | Nearest of its kind, middle value | Today, seed 35 |
|---|---|---|---:|---:|
| Monuments | Section 5.8, two sites in three, 1,000 blocks or more from spawn | 37, 40, 36 | 1,177 to 1,650 | 68 |
| Fortresses | The same sites, one in three | 19, 20, 18 | 1,302 to 3,560 | 812 |
| Sunken towns | 12 clusters in deep sea, 2,500 blocks apart: one town of 8 to 12 buildings in the middle, 2 to 4 of 2 to 5 buildings around it, 170 to 420 blocks away; 300 from ship graveyards (STP-211) | 38, 39, 38 | 238 | 1,608 |
| Lone town buildings | 1 to 3 buildings, anywhere in deep sea, 600 apart | 45, 45, 45 | 1,519 | 0 |
| Small ruins | 6 per km² in shallow and 2 in deep sea; denser and thinner areas about 1,500 blocks wide, by about a third; none on coral reefs | 997, 1,113, 1,102 | 260 to 269 | 7,680 |
| of them vanilla / Hopo / Philip's | By climate; Philip's 5 % in cold shallows (only ruin 4 fits there), 15 % in warm shallows, 40 % in the deep | about 435 / 470 / 220 on seed 35 | | 2,921 / 2,858 / 1,901 |
| Small ruins around towns, fortresses and monuments | 2 or 3 each, 45 to 95 blocks from the edge | 244 on seed 35 | | part of the above |
| Ruin groups | One big vanilla ruin with 2 to 4 small ones 18 to 45 blocks beside it, in the densest fifth of the sea | 30, 30, 30 | 1,888 | 0 |
| Extra at volcanoes | Section 5.14 | 32, 36, 34 | | 0 |
| Fossils | Per km²: 0.8 in shallow cold sea, 2 in shallow warm and in deep sea, 3 in deep warm sea | 592, 585, 587 | 349 to 356 | 1,690 |
| Cabins | 4 per km² of deep sea make the number; five in six lie deep, one in six in shallow sea (STP-235) | 704, 726, 685 | 272 to 288 | 14,912 |

- All together about 2,500 to 2,660 per world, those around other structures not counted; one every 180 blocks.
- **Ravines come first** (STP-205): every structure keeps 12 blocks from their edge. 84 % of the sea is free for a small ruin, 50 % for a town.
- **Ruin groups** land in shallow sea only: small ruins are three times as dense there.
- **Water above:** at 100 blocks from the shore the sea is about 11 deep. Six small ruins are 10 to 13 blocks high; a ruin only stands where 2 blocks of water stay above it.
- **Local seabed:** ground matching (structure_tuning.md section 3.8) does this for grass and dirt already. It needs a second family for sand and gravel, in the lowest layers of Philip's ruins, fortresses and cabins. Ruin 1 also stands on dirt.
- **Deep warm sea** has to be added to the biome lists of all of these; it is missing from `#minecraft:is_ocean` too.

### 5.11 Without a rule, and holes (STP-163)

Answered by STP-164 to STP-211; STP-213 to STP-222 took the rest. Pinned: other plants (STP-193); cabins under the sea floor (STP-194; [pictures](renders/structures/ocean_cabins.png)).

### 5.12 Meteorites in the sea (STP-170 to STP-174, STP-196, STP-197, STP-200, STP-201, STP-215)

[Map of seed 35](seed_preview/meteorites_35.png), from `structures_src/sea_maps.py 35 meteorites`. Seven shades of the sea floor from the approved sea depth (CNT-141), three shallow and four deep; not blocks, since the floor is not generated with it yet.

| | Rule | Seeds 34, 35, 36 |
|---|---|---|
| Struck | 2 to 5 per world, any monument or fortress | 3, 4, 5 |
| On the floor or partly buried | 10 to 15 per world, almost only deep; 900 blocks apart, 250 from monuments, fortresses, towns and impact craters | 10, 10, 10; half buried |
| of them in a small crater | 5 per world, 120 to 200 blocks wide, 8 deep; no structures, hardly any features and plants | 5, 5, 5 |
| In an impact crater | 3 to 5 per world, 3,000 blocks apart, 1,000 from spawn, 500 from the border; meteorite 8 to 32 blocks across, twice AE2's | 3, 3, 5 |

- **Impact craters:** in the deepest sea farthest from every shore; the world border counts as one. 0.66 to 1.26 km², 1,100 to 1,540 blocks long and 770 to 1,140 wide, 20 blocks deeper than the deep floor around them. The shape grows from the middle over the deep floor, unevenly and slower over shallow
  floor, so that it follows the sea.
- **Order:** the impact crater is part of the terrain. Sea floor, biomes, plants and structures come after it as on any deep floor, since it is old: no thinner plants. What marks it is a thin, uneven blanket of half buried magma rocks over the whole floor, about one every 35 blocks, thinner toward the edge, none within 22 blocks of the meteorite and 90 of monuments and towns (STP-239): 1,538, 2,078 and 3,479 rocks on seeds 34 to 36.
- **One per world at the edge of the deep sea** (STP-215): its middle lies 180 to 300 blocks inside, and 43, 31 and 48 % of it is former shallow sea, now a deep bay that ends 250 blocks from the shore. The others stay 950 to 1,630 blocks from a shore.
- **Near each other meteorite** 3 to 7 of the same rocks lie strewn to one side, most within 90 blocks, not around it (STP-238).
- **Small craters** are fresh: placed with the meteorite, after towns and monuments and before all small ruins.

Row: `structure-rates-and-groups #29`.

### 5.13 Treasure and features of the sea (STP-176, STP-177, STP-180 to STP-192, STP-202 to STP-209)

Maps of seed 35: [sea floor](seed_preview/sea_35_floor.png) with reefs, boulders and kelp (ravines are left out, STP-233), [small finds](seed_preview/sea_35_finds.png), [close-ups](seed_preview/sea_35_close.png). Numbers without a ruling are agent defaults, unconfirmed. Today: section 5.7.

**Order on the sea floor:** impact craters, ravines, monuments and fortresses, towns, meteorites with small craters, volcano ruins, small ruins, fossils, cabins, geodes and corpses, boulders, reefs, kelp, sea grapes. Then ships: they see ravines and boulders. Driftwood last (STP-244).

| | Rule | Number |
|---|---|---|
| Buried treasure | Sandy beaches: warm and hot 1, temperate 0.12, cold 0.03; gravel beaches and sand at lakes and rivers 0.03. Islands under 0.3 km² 70 times, under 0.03 km² 300 times (STP-229). Chest 2 or 3 blocks under sand, 8 blocks or more from water; 350 blocks apart | 150 per world; on small islands 82, 99, 96 (seeds 34, 35, 36; before the new islands 20 on seed 35); warm sand 88, 68, 79 |
| Coral reefs | Shallow warm sea, blobs from 50 to 100 blocks off the coast outward, density as today | 33 % of it: 11.7, 7.4, 8.6 km² in 46, 32, 35 blobs |
| Icebergs | Frozen sea, more toward the north | today 1 chunk in 16; 1 in 10 at the north border, 1 in 40 at the south edge of the frozen sea |
| Icicles | Ice sheets, more toward the north | the same slope |
| Sea pickles | Lukewarm and warm shallow sea, by depth: most in the shallowest water, still many in the shallow part of reefs, few farther down | today 5,500 patches, warm only |
| Seashells | Warm and hot beaches and shallows 1, temperate 0.3, cold and deep sea 0.05 | against today's 2 patches per chunk |
| Prismarine geodes | Deep sea: rare; 4 to 8 within 120 blocks of a monument, 1 to 3 of a fortress | 1 per km² of deep sea; 483 on seed 35; today 20,400 tries |
| Ancient corpses | Sea floor 100 blocks or more from a shore, two thirds deep, one third shallow | 500 per world; today about 37,400 |
| Ravines with magma | 1 in 120 chunks within 150 blocks of the line between deep and shallow sea, 1 in 200 elsewhere, none within 20 blocks of a reef; half of the floor magma | 6,700, 7,500, 7,200 (today about 43,800) |
| Boulders of blackstone and magma | 6 to 14 blocks wide, sunk by a third to a half, in clumps of 3 to 7: 12 clumps within 500 blocks of each volcano, 3 to 8 under each floating island with every rock inside its footprint (STP-240), 60 in the deep; 100 blocks from ship groups, ports and straits, 40 from ravines (under sky islands 25, and ships do not count) | 451 in 116 clumps on seed 35 |
| Seagrass, sand, gravel, clay | With the river beds | `biomes #35` |

- **Ravines exist already, by the code of Upgrade Aquatic** (not looked at in the game): 1 chunk in 30 in every sea but the deep warm one, about 43,800 on seed 35. They start at y 38 to 58 and end at a flat floor at y 10, one block in four magma, the rest obsidian. A
  fifth to a quarter of them (8,600 to 11,400 per world) lie within 150 blocks of the border between deep and shallow.
- **How dense the ravines get:** about 4 % of the floor along the line between deep and shallow sea and 2 to 3 % elsewhere. A few whole wrecks per world hang in one (STP-216).
- **Magma makes whirlpools:** the bubble column over a magma block pulls boats and swimmers down, all the way to the surface. Boats of the pack stand 17 to 25 blocks from the middle of a ravine (STP-206): of about 800 on seed 35, 90 had to move, none was left out. None lie under sky islands either (STP-219). Players still sail over them.
- **Treasure maps** (STP-202, STP-203) lie in wrecks, vanilla's sea ruins and Hopo's copper, food and materials chests. Today the chest looks for the treasure when its loot is rolled (Async Locator, off the server thread), up to 50 chunks, and hands out a blank map when nothing is found.
  - A map needs the player who uses it, so it can only be resolved on use: the loot is an unread map; a right click searches 2,500 blocks around the player. Found: it turns into the normal map. Not found: it stays unread and says "You can't seem to determine the location from here".
  - Choice: nearest treasure nobody has opened, else nearest that others have opened, never one this player has opened or already has a map to (STP-221). Lootr keeps the players who opened a chest in the chest itself, so a far chest cannot be asked: Creative Loot keeps its own list of who opened which treasure ([creative_loot.md](creative_loot.md) 2e).
  - With 150 treasures 92 % of the sea and 93 % of the small ruins have one within 2,500 blocks (34 % of the sea within 800).
  - Villagers' monument maps: only 13 % of the coastal villages of seed 35 have a monument within 1,600 blocks, 45 % within 2,500, 93 % within 5,000: they have to reach 5,000 (STP-220). Corrected 2027-01-01: their radius of 100 counts steps of 32 chunks, so they reached up to 51,200 blocks; since 2027-01-02 no map searches farther than 5,000 (STP-227).

Rows: `structure-rates-and-groups #30` (treasure), `biomes #45` (features), `biomes #46` (ravines, boulders), `lootr #3` (treasure maps and Lootr).

### 5.14 Sea ruins with magma (STP-175)

| Family | Pieces with magma | Blocks each | Picture |
|---|---|---|---|
| Vanilla, cold, big | 12 of 12 | 1 to 5 | [cold](renders/structures/sea_ruins_magma_vanilla_cold.png) |
| Vanilla, cold, small | 17 of 24 | 1 to 4 | the same |
| Vanilla, warm, big | 4 of 4 | 2 to 5 | [warm](renders/structures/sea_ruins_magma_vanilla_warm.png) |
| Vanilla, warm, small | 4 of 8 (3, 4, 6, 8) | 1 to 5 | the same |
| Hopo, sunken town buildings | 3 of 21 (food 1, materials 1, prismarine 2) | 1 to 3 | [towns](renders/structures/sea_ruins_magma_hopo_towns.png) |
| Hopo small, Philip's ruins and fortress, fossils, cabin | none | | |

Each piece is drawn whole and cut open at its highest magma block. All three volcanoes of seeds 34 to 36 stand in lukewarm or warm sea, 1.9 to 2.8 km² of it within 500 blocks.

**Around each volcano** (STP-198), within 500 blocks and on top of the normal small ruins: 10 to 20 of vanilla's 8 warm pieces with magma, 10 to 16 others (vanilla's 4 warm pieces without magma, Hopo's small warm ruins, Philip's 4, 9 and 10), 3 to 6 fossils; 45 blocks apart. Seeds 34, 35, 36: 15 + 11 + 6, 15 + 15 + 6, 15 + 15 + 4. Row: `structure-rates-and-groups #31`.

### 5.15 Kelp (STP-184, STP-199, STP-210)

![The five kelps and their blocks](renders/structures/kelp_sets.png)

| Kelp | Grows today | Source in survival | Dried |
|---|---|---|---|
| Kelp (vanilla) | Cold, normal and lukewarm sea, shallow and deep, by a noise; not in frozen and warm | harvest, fishing net, loot, trade | yes |
| Ochre, polar, thorny, tongue kelp (Upgrade Aquatic) | nowhere | none: no worldgen, no trade, no loot | yes, the same dried kelp |

- **Blocks:** one storage block per kelp (9 each) and kelpy cobblestone and stone bricks in its color, with stairs, slabs, walls. Vanilla's sea ruins get the kelpy blocks of vanilla kelp in place of mossy ones.
- **Accept any kelp already:** the three ways of drying (one recipe each). The fishing net harvests all five.
- **Needed vanilla kelp only until 2027-01-01** (`ocean-foods #6`, now any kelp): shark tooth arrow (crafting, fletching table, engineer's blueprint), algal blend, overgrown algal bricks, gummies (pot and mixer), kelp encrusted cod, stuffed cod, steamed beef, two dishes of Hostile Delight (`csaladrecp`, `grossrecp`), Frost
  Fermenta, nautilus juice, nutrient paste and decomposing (Biomancy), the kelp crop of Botany Pots, four Yuushya recipes (`itemblock`, `primitive_31`, `showblock`, `textblock`).
- **Need one of the four, and should keep it:** its storage block and back, its kelpy cobblestone and stone bricks.
- **Lists with vanilla kelp only until then:** the plants tag of Create Crafts & Additions, the seed pouch, the kelp of the fishing net's loot. The flower box takes the other four, but not vanilla kelp.
- Sea grapes (STP-186): [textures](renders/structures/sea_grapes.png), stems in the colors of kelp since 2027-01-02. Row: `ocean-foods #6`.
- **Recipes:** one item tag with all five kelps, in every recipe of the third point above; the lists of the fifth point take all five as well, and the net finds all five ([ocean_delight.md](ocean_delight.md)). Botany Pots has one crop per kelp.
- **How much** (STP-217): 30 % of the shallow sea in the frozen, cold and temperate band, 20 % in the warm band, half as much in the deep.
- **Where** (STP-236), by temperature band, with a hard line between two bands; 60 blocks from reefs. Two kinds in one place form forests of their own, mixed at their edges.

| Band | Shallow sea | Deep sea |
|---|---|---|
| Frozen | polar | polar |
| Cold | kelp | polar, kelp |
| Temperate | kelp | kelp |
| Warm | ochre, tongue | kelp, ochre |
| Hot | none | ochre |

- **Sea grapes** (STP-237): single plants in the patches of normal kelp, 3 to 6 in each of 0.02 km² and more (140 x 140 blocks), fewer in smaller ones by their area, 18 blocks apart. Seeds 34 to 36: 3,827, 4,823 and 4,460. Read as one whole plant each, three stem blocks with the fruit on top (agent reading, unconfirmed). In the game they
  still grow wild on the floor of warm seas until the new kelp is in.
- **Thorny kelp** (STP-218) grows alone in its places and nowhere else: 30 to 120 blocks off the coasts of volcanoes, scarlet mountains, emerald peaks and mangrove swamps, 70 to 250 along the world border (both waver, STP-223), 60 blocks around the wrecks of ship graveyards, 150 around monuments and fortresses, under sky islands. There it is as thick in the deep as in the shallows
  (distances and thickness: agent default, unconfirmed). It hurts swimmers like a berry bush and slows them more than other kelp: `ocean-foods #7`.
- On seed 35 in km²: vanilla 34, polar 16, ochre 6, thorny 8, tongue 3, of 363 of sea.
- **The net** gives the kelps of the biome the plant stands in: as above, as far as the biome tells (deep lukewarm is the deep sea of the warm and the hot band: kelp and ochre); thorny kelp in the five biomes of its coasts; plain kelp everywhere else (STP-230).

### 5.16 Small islands (STP-225)

[small_islands.py](seed_preview/structures_src/small_islands.py) adds them to the approved layers, after `special_islands.py` and with the same duty: run it again after every new export. All numbers but the 50 blocks are agent defaults, unconfirmed. Small is 0.03 to 0.16 km² (200 to 450 blocks across), tiny 0.004 to 0.03.

| | Rule | Seeds 34, 35, 36 |
|---|---|---|
| Off coasts | Shallow sea 50 to 420 blocks from land of 1 km² and more, 0.55 per km² of it, 330 apart; 45 % small | 43, 49, 48 |
| Between two lands | Near the middle of water 260 to 1,300 blocks wide without deep sea between; 380 apart; 60 % small | 24, 24, 24 (the most allowed) |
| Around rare islands | 3 to 6 each, 50 to 420 blocks off; 30 % small. Mushroom islands, mirage isles and warped mesas pass their biome on, the others get a beach and the land of their climate | 29, 33, 39 |
| Together | At least 50 blocks of water on every side; 600 from the border, 160 from rivers, 400 from spawn; land 1 to 11 blocks high, beach of the climate around it | 96, 106, 111; about 3 km² |

Islands under 0.3 km² went from 23, 16, 24 to 119, 122, 135. They get no ship graveyards of their own. The maps of the land structures were not redrawn. Row: `biomes #47`.

### 5.17 Where the sea stands (2027-01-02)

Rules and maps of the sea are complete up to STP-247 on seed 35, counts on seeds 34 and 36. The next ocean session:

1. Answers to STP-D58 to STP-D63 ([decisions](plan_structure_placement_decisions.md)), then the maps again: `ocean_ships.py` draws the ship maps, `sea_maps.py 35` the others.
2. Results of the tests in the game: LOOT-17 to LOOT-27 ([creative_loot.md](creative_loot.md)), DA-16 to DA-19 ([ocean_delight.md](ocean_delight.md)).
3. The clustered world in the game (`biomes #34`). Nothing of sections 5.6 to 5.16 is placed there before it.
4. Then the placement rows, land and craters first: `biomes #47`, `structure-rates-and-groups #29`, `biomes #46`, `biomes #45`, `structure-rates-and-groups #30` and `#31`, kelp and sea grapes (`ocean-foods #6`, `#7`), villages before ships (`structure-rates-and-groups #32`), ships, driftwood last.

## 6. Accuracy

Order of gain: overlap and rank between groups with typical sizes; cave biomes; exact sizes; earth fill last, as a measured share per structure.
Check: one of the three seeds in the game with `/cwglocate census` over a few thousand chunks against the map. Until the clustered world is in the game, the check uses a normal
world and its own biome map; the placement code is the same.

## Order

| Step | What | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | Layers of the six seeds, regions, topographic map, outlines, thinning, `compare`, `stats` | agent | yes, `tools/structure_map.py` | run 2026-12-31 | |
| 2 | Owner agrees on the regions; special islands go into the clustered world | owner, agent | no | not run | `biomes #34` |
| 3 | The remaining rules of 5.2 in the map tool: height and slope, rivers and ridges, distance from spawn, maximum per world, clusters | agent | no | not run | |
| 4 | The rules in Creative Worldgen | agent | no | not run | `biomes #34` |
| 5 | Travel in the game, then tuning by family: aquatic, ruins and dungeons, pillagers, metas, sky | agent, owner | no | not run | step 4; STP-D14, D19 to D24 |
| 6 | Settlements (section 5.4) | agent, owner | no | not run | the owner's go (STP-19); STP-D5 |
| 7 | Overlap, rank and typical sizes; check against a census in the game | agent | no | not run | STP-D5; the owner's go for a scratch run |
| 8 | Other views of section 3, `watch`, `try`, `page`; underground with cave biomes | agent | no | not run | step 7 |
| 9 | Salt search and list for the final seed | agent | no | not run | final seed |

Seed choice (`performance-and-server #68`) can use `stats` from step 1 on: kinds missing per seed is one of its criteria.

## Running changes

- 2026-12-31: plan written after a trial on seeds 34 to 36 (section 1). No setting of the pack was changed.
- 2026-12-31: owner's answers taken in (STP-9 to STP-28). Map tool built; settlement work on hold. No setting of the pack was changed.
- 2026-12-31: STP-29 to STP-35 taken in; densities of today by land type measured. Nothing drawn or built.
- 2026-12-31: STP-36 to STP-44 taken in; wilderness list extended, regions drawn on the base map of `world_map.py`.
- 2026-12-31: STP-45 to STP-54 taken in. First settings of the pack changed: classic pair off, floral group, mangrove tower rate, villages in taiga and desert (`structure-rates-and-groups #6`). Larger mushroom islands in the layers, structure pictures, new wilderness on the region map.
- 2026-12-31: STP-55 to STP-70 taken in. Pack: `biome_chance`, `pool_additions.json`, wet ground for swamp structures, new biome fits, fish houses with fish (`structure-rates-and-groups #6`, how it works: [structure_tuning.md](structure_tuning.md) 3.36). Maps: special islands apart, swamp and mushroom areas of their own; the map tool reads the biomes of a structure from the pack files, so an edit shows without a game run. Open work: `#10` to `#15`.
- 2026-12-31: region map with types and founding areas (CNT-129 to CNT-131). Swamp and mushroom areas are settled and wilderness at once; the trial rates count them as settled.
- 2026-12-31: largest settlements placed on the map in the clustered world session (CNT-132, [plan_continents.md](plan_continents.md) 2.31; points: [structure_meta_points.csv](seed_preview/structure_meta_points.csv)). The map tool read an older version of worlds 34 to 36; it reads the approved layers now, numbers of 1.4 redone.
- 2026-12-31: savanna opened to both fortified villages and the Mediterranean and Iberian villages (CNT-137 of [plan_continents.md](plan_continents.md)), their outposts with them as in STP-62; the wooded badlands tents had it already (STP-57). Per world, seeds 34 to 36: fortified village 1.6 -> 2.3, fortified desert village 2.2 -> 2.8, vanilla savanna village 7.7 -> 3.7. Castles widened by CNT-136 (`#13`).
- 2026-12-31: all sea structures counted on twelve worlds; STP-71 to STP-78 taken in, ships on trial (section 5.6). Rows: `structure-rates-and-groups #18` to `#20`. No setting of the pack was changed.
- 2027-01-01: STP-79, STP-80: graveyards on unique islands, sea maps with new colors and symbols, wrecks and meta structures on the ship trial (section 5.6). Open: STP-D27 to STP-D31.
- 2027-01-01: STP-81 to STP-88: second round of the ship trial on seed 35, three maps (section 5.6). Open: STP-D29.
- 2027-01-01: STP-89 to STP-94: third round on seed 35; driftwood and wrecks settled on the map, ships with groups for villagers (section 5.6).
- 2027-01-01: STP-95; twelve wreck structures by size and position built, not in any structure set (section 5.6).
- 2027-01-01: STP-96 to STP-100 noted for the next round (sky villages, straits, wood by coast, ghost ships); nothing built.
- 2027-01-01: STP-101 to STP-121: fourth round on seed 35; straits, village ships, fort and castle islands, sky islands, river mouths, deserts and the wood of the coast on the map (section 5.6).
- 2027-01-01: STP-122 to STP-127: fifth round; fleets as staggered clusters in straits, forks and river mouths, more of them far east and west, fewer wrecks on the ice, loot by size (section 5.6).
- 2027-01-01: STP-128: wrecks get wood swaps; shares in section 5.6. The maps do not draw the wood of single pieces.
- 2027-01-01: STP-129 to STP-136: sixth round on seed 35; forts away from villages, villagers away from pillagers, raiding parties, blockades in the middle of real straits, 1,500 blocks without pillagers around spawn, equal numbers of ships (section 5.6). Settlement points of seeds 34 to 36 redone.
- 2027-01-01: STP-137 to STP-143: rafts off the grid, ships off coast forts, rafts 200 blocks from pillagers; everything else in the water laid out (section 5.7). No pictures. Open: STP-D32.
- 2027-01-01: STP-144 to STP-149: coast forts 150 blocks from the sea, ocean monuments on the sea bed of the far deep sea (5.8), sea ruins by source with pictures (5.9). Open: STP-D32.
- 2027-01-01: STP-150 to STP-163: rules for sea ruins, sunken towns, fortresses, fossils and cabins, placed on seeds 34 to 36 (5.10); what is still without a rule (5.11). Open: STP-D32 to STP-D39.
- 2027-01-01: STP-164 to STP-195: meteorites and craters on a map of the sea floor (5.12), treasure, reefs and features (5.13), ruins with magma (5.14), kelp (5.15); towns in sizes, lone buildings, ruin groups (5.10); villager ships away from monuments and graveyards (255 / 273 / 262 ships on seed 35). Ship pictures still wait (STP-143). Open: STP-D40 to STP-D49.
- 2027-01-01: STP-196 to STP-212: larger impact craters, small craters, ravines before structures, 150 treasures with maps that search 2,500 blocks, extra ruins at volcanoes, boulders, kelp by climate (5.10 to 5.15). Drawn on seed 35: three sea maps, close-ups, meteorites, kelp sheet; ship maps redrawn with square marks (255 / 279 / 263 ships).
- 2027-01-01: STP-213 to STP-222: fewer ravines and none in reefs, one crater at the edge of the deep sea, wrecks hanging in ravines, kelp by climate with thorny kelp at dangerous places, no boats at sky islands; all maps of seed 35 redrawn (255 / 279 / 266 ships). Treasure maps and kelp recipes go into the game first. Nothing open besides the pinned items.
- 2027-01-01: treasure maps (`lootr #3`) and kelp recipes (`ocean-foods #6`) built. STP-220 corrected: monument maps reach past 5,000 blocks already.
- 2027-01-02: STP-223 to STP-234: small islands in the layers of seeds 34 to 36, magma rocks at craters and meteorites, thorny kelp closer, treasure on islands, words for cold, warm and hot; all sea and ship maps of seed 35 redrawn without ravines (255 pillager ships, 274 villager ships, 253 rafts). Map searches capped and remembered, net by biome built.
- 2027-01-02: STP-235 to STP-247: blockades back in the straits (the small islands had hidden them), wrecks at cliffs, more driftwood off jungles, fewer ships in the ice, kelp by band, sea grapes, magma rocks over the craters; all sea and ship maps of seed 35 redrawn (244 pillager ships, 227 villager ships, 256 rafts). Built: treasure x3, eyes of ender and dolphins capped, sea grape stems.
