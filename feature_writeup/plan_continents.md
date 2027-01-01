<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Continents: size, distance and an offset for the chosen seed (2026-12-30)

**Type:** plan ([layout.md](todo/layout.md) type b). How the pack makes land and sea, how to change it, and how to bring a chosen place to 0, 0.
Rows: `biomes #34` to `#36`. Open decisions: [plan_continents_decisions.md](plan_continents_decisions.md). Belongs to
[plan_server_world.md](plan_server_world.md); the preview tool is [plan_seed_preview.md](plan_seed_preview.md).

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| CNT-1 | "id like to adjust the continent generation. first identify all the sources and what they do to continents" | Section 1 | 2026-12-30 | chat 2026-12-30 |
| CNT-2 | "generate many previews with varying stages of continent closeness and size (2d grid) at large sizes to see the overall patterns. just use land/water for now" | Section 2 | 2026-12-30 | chat 2026-12-30 |
| CNT-3 | "what about an offset in the worldgen for a single seed?" | Section 4 | 2026-12-30 | chat 2026-12-30 |
| CNT-4 | "this should be shipped as a list of paired seeds and offsets in config so any seed can and no seed always is" | Section 4: a list in the config; a seed that is not in it is never moved | 2026-12-30 | chat 2026-12-30 |
| CNT-5 | "i didnt like any of the previews", "i like the shape and closeness of the continents" | Size and coast shape stay as they are today; the four sheets of 2.1 are out | 2026-12-30 | chat 2026-12-30 |
| CNT-6 | "id like closeness to be slightly pushed out and id really like to stop sprawling small connections between large bodies of land (overall look more jigsaw than web)" | Section 2.2; strength open in CNT-D1 | 2026-12-30 | chat 2026-12-30 |
| CNT-7 | "i like c on the first seed, generate me several seeds at a wider range than the 4 per seed, and give me a render for a slightly smaller continent size and a larger seperation distance" | C is the base; section 2.3 with setting D | 2026-12-30 | chat 2026-12-30 |
| CNT-8 | "id like islands to tend to be clumped closer together into larger islands, small and medium size islands should still exist" | Section 2.5 | 2026-12-30 | chat 2026-12-30 |
| CNT-9 | "use strong, use d" | Setting D (2.3) with strongly clumped islands (2.5) (answers CNT-D1, CNT-D2) | 2026-12-30 | chat 2026-12-30 |
| CNT-10 | "generate me a grid of 10k seeds (new, random) with biome colors" | Section 2.6: 16 random seeds, each inside a border of 10,000 | 2026-12-30 | chat 2026-12-30 |
| CNT-11 | "i dont like the seas in that" (a version with deeper seas and many more rare islands) | Seas keep their present depth; section 3, step 3 | 2026-12-30 | chat 2026-12-30 |
| CNT-12 | "id like to tune how rivers are placed, can you breakdown the current mods affecting placement?" | Section 5; what changes is section 7 | 2026-12-30 | chat 2026-12-30 |
| CNT-13 | "define dunes behavior, id like to see what they look like" | Section 6; chosen in CNT-23 | 2026-12-30 | chat 2026-12-30 |
| CNT-14 | "mountain ranges are placed first. lakes are placed next (increase frequency, moderate variations (few vs many, biome weights/cancels) on their location. rivers and ponds are placed next, rivers start at the ocean and try to connect to another ocean (a minimum distance away) while connecting through lakes at low cost and through mountains at high cost (pathfinding algo needed, simple is better), rivers that fail to meet ocean/lake/river will end in a pond (find best place along branch to place pond). random ponds and lakes still spawn" | Section 7, replaces the wishes of section 5 | 2026-12-30 | chat 2026-12-30 |
| CNT-15 | "2 dune biomes/biome types should spawn with 1 of the 2 dune types, and these dune biome types should frequently spawn together" | Both kinds of dunes, each with its own biome, as neighbors: section 6; the biomes are in CNT-23 | 2026-12-30 | chat 2026-12-30 |
| CNT-16 | "actually just cancel the current mountain range placements placement tweaks" | Mountains stay where today's generation puts them; no planned ranges, valleys or links between ranges. This replaces "mountain ranges are placed first" in CNT-14; the rest of CNT-14 stands | 2026-12-30 | chat 2026-12-30 |
| CNT-17 | "rivers should run into the ocean earlier if their path brings them closer to it than their target. rivers should be curvier, but i like the connection logic. increase pond/river branch and failure rate"; "curves need to be fewer and bigger"; "rivers on small pieces of land should cancel, high terrain should also present a high cost for rivers"; "coast rivers are seen and should cancel as soon as touching the ocean"; "underground rivers should be rare but present" | Section 7, steps 3 to 7 | 2026-12-30 | chat 2026-12-30 |
| CNT-18 | "id like more river branches that end in ponds. also include rivers that just end, these should be semi common, all of the rivers look too 'correct' now"; "i dont want rivers that dry up to continue either" | Section 7, steps 5 to 7: a dry end is final and keeps clear of other water | 2026-12-30 | chat 2026-12-30 |
| CNT-19 | "rivers are too close together in some cases, a crossed river should cancel and merge, and rivers that dont cross should avoid turning near other rivers" | Section 7, step 8 | 2026-12-30 | chat 2026-12-30 |
| CNT-20 | "increase pond frequency at high heights, increase lake frequency on islands"; "ponds seem to clump together, and ive noticed a pond in a lake" | Section 7, steps 2 and 9 | 2026-12-30 | chat 2026-12-30 |
| CNT-21 | "1.5x rivers and give me some larger renders of new seeds" | Section 7: 0.55 km of river per square kilometer of land instead of 0.36; four new seeds (answers CNT-D3) | 2026-12-30 | chat 2026-12-30 |
| CNT-22 | "give me seperate pic renders for slightly and moderatly larger continent size with similar oceann and island placement for a check" | Section 2.7; chosen in CNT-24 | 2026-12-30 | chat 2026-12-30 |
| CNT-23 | "apply the cnt d4/5 rec" | Dunes: `minecraft:desert` with low ridges, `terralith:ancient_sands` with steep hills, as neighbors, both with a larger share (section 6). Rivers through high ground: an open valley or gorge up to about 110, a tunnel above that; Tectonic's own tunnel rivers off (section 7) (answers CNT-D4, CNT-D5) | 2026-12-30 | chat 2026-12-30 |
| CNT-24 | "use slightly larger" | Landmasses about 14 % larger than setting D, same places (2.7) (answers CNT-D6) | 2026-12-30 | chat 2026-12-30 |
| CNT-25 | "blend the shallow to deep sea to be much more gradual so the inner most only is deep, shoot for 35% deep" | Section 2.8; read as 35 % of the sea, not of the map | 2026-12-30 | chat 2026-12-30 |
| CNT-26 | "im still seeing coastal rivers, and id like river branches to cancel/seperate from each other farther" | Section 7, steps 4, 6 and 8 | 2026-12-30 | chat 2026-12-30 |
| CNT-27 | "deep sea % can be raised to ~45/50 percent of ocean biomes" | Section 2.8: 47 % on average, counted in ocean biomes; replaces the 35 % of CNT-25 | 2026-12-30 | chat 2026-12-30 |
| CNT-28 | "rivers should have lower frequency in arid biomes, and higher frequency in wet biomes (high cost vs low cost, weigh starting and ending positions higher or lower)" | Section 2.12, rivers | 2026-12-30 | chat 2026-12-30 |
| CNT-29 | "keep ocean skirt at ~1k width on each side"; "keeping 500 blocks of ocean skirt always and pulling the continents back for about 1k before that (should still have some variation in that 1k, not every continent should extend to that edge just because of current behavior)" | Always sea within 500 blocks of the border; land pulled back between 500 and 1,500; narrows the 1,000 to 3,000 of SWR-16 | 2026-12-30 | chat 2026-12-30 |
| CNT-30 | "climate should get colder north and warmer south"; "keep climate bands bendy, and allow mountain ranges to draw/affect these curves" | Section 2.12, climate | 2026-12-30 | chat 2026-12-30 |
| CNT-31 | "deep sea should be the entire edge of the skirt, with a lowered chance in the center mass (25%)" | In the clustered world only; elsewhere CNT-27 stands | 2026-12-30 | chat 2026-12-30 |
| CNT-32 | "this new pangea style generation (1 clustered land mass, floating in vast ocean, similar to legacy console generation) should be disabled by default and enabled for the server seed picking" | A setting, off by default | 2026-12-30 | chat 2026-12-30 |
| CNT-33 | "turn down the deep ocean tuning; the outward deep oecan should start later (shallower oceans extend further out toward borders and outward from islands), and inner deep oceans should be clumpped closer together as blobs in the points furthest from land" | Section 2.13; replaces the 25 % of CNT-31, the deep edge stays | 2026-12-30 | chat 2026-12-30 |
| CNT-34 | "boost rivers in wetlands more, including more pond failures and shorted links added between rivers afterwards" | Section 2.13 | 2026-12-30 | chat 2026-12-30 |
| CNT-35 | "mark frozen biomes as a blue ice color. the center temperate band should be larger"; "a biome/river/lake/mountain_ranges render with the climate bands outlined too" | Section 2.13 | 2026-12-30 | chat 2026-12-30 |
| CNT-36 | "land size % needs to increased, i still like the seperation but and want increased continent size so less continents are spawned" | Section 2.13; in the clustered world only | 2026-12-30 | chat 2026-12-30 |
| CNT-37 | "use 33, 37, 38, 32 for biome color and detailed" | The four seeds drawn, from a sheet of eight | 2026-12-30 | chat 2026-12-30 |
| CNT-38 | "temp bands should be flatter and smooth/sinelike, hot and frozen should get minimum band sizes on land as well" | Section 2.13, climate; replaces the way mountains bend the bands in 2.12 (CNT-30): they now only draw the lines a little | 2026-12-30 | chat 2026-12-30 |
| CNT-39 | "frozen biomes should be blue ice color, colder biomes always with snowy are white like snow, to show the temp contrast better" | Section 2.13, colors | 2026-12-30 | chat 2026-12-30 |
| CNT-40 | "the temperate band should be shrunk so its neighbors can get slightly larger"; "investigate bending temp bands around coast lines instead of mountain lines" | Section 2.14, climate; replaces the wide temperate band of CNT-35 | 2026-12-30 | chat 2026-12-30 |
| CNT-41 | "cold biomes have too many river pond ends and deserts too few rrivers overall, jungle rivers should cut throguh mountains and high terrain easier" | Section 2.14, rivers | 2026-12-30 | chat 2026-12-30 |
| CNT-42 | "id like snowy biomes white, forzen biomes blue ice" | Section 2.14, colors; replaces the color rule of CNT-39 | 2026-12-30 | chat 2026-12-30 |
| CNT-43 | "temp bands can bend around land more than the bend allows now, and connect and follow mountain ranges to set biome temps"; "dont connect to mostly vertical, dont connect to circular ranges, band can connect to and disconnect from when needed (not follow entire length)"; "they should get more budget to follow a mountain horizontally if the start/end or connect/disconnect points are within their range, while still avoiding LONG vertical ranges that extend accross band ranges" | Section 2.14, climate; replaces CNT-38 where it kept the lines flat | 2026-12-30 | chat 2026-12-30 |
| CNT-44 | North-south breaks ("more vertical breaks than horizontal breaks") were tried and turned down: "land seems to be borken up how i dont want. id like land to be frequently connected horizontally, with frequent horizontal seperation lines"; then "horizontal breaks are too smooth, allow large vertical swing and start/end point differences, reduce number to 1 or 2 per seed"; "breaks should be in random positions" | Section 2.14, breaks | 2026-12-30 | chat 2026-12-30 |
| CNT-45 | "continents are still too connected; the seperatiobn lines look good but they are very conneccted horizontally and natural 'random' seperation should be introduced more" | Section 2.14, cracks; eases the fewer, larger continents of CNT-36 | 2026-12-30 | chat 2026-12-30 |
| CNT-46 | "climate lines can follow break lines for further and higher/lower before breaking off, climate lines need to be somewhere between curviness now and original curviness that went back on itself, climate band start and end point can and should be at different vertical positions so the lines take unique routes"; "when a temp band follows a coast it should follow the center of the ocean between 2 bodies or a certain distance from the coast" | Section 2.14, climate | 2026-12-30 | chat 2026-12-30 |
| CNT-47 | "that looks great", "but keep going" | The shapes of [land_breaks_31_38.png](seed_preview/land_breaks_31_38.png) are accepted; eight seeds in full | 2026-12-30 | chat 2026-12-30 |
| CNT-48 | "use warm ocean up to the border on the warmest south end, keep luke warm on the east and west edges" | Section 2.14, sea; the floor along the south border stays deep, only the biome is Warm Ocean | 2026-12-30 | chat 2026-12-30 |
| CNT-49 | "temp lines following mountain ranges should follow extremely close so either side of the mountain is different. breaks and joins should connect and disconnect cleanly" | Section 2.15, climate lines | 2026-12-30 | chat 2026-12-30 |
| CNT-50 | "temp lines following coasts should follow more clean and aggressively, avoiding crossing any land when possible" | Section 2.15, climate lines; tightens CNT-46 | 2026-12-30 | chat 2026-12-30 |
| CNT-51 | "biome lines should also be seperated by mountain ranges and waterline seperations aggressively, and softer seperation accross rivers (so rivers should be placed before biomes" | Section 2.15, order and biome areas | 2026-12-30 | chat 2026-12-30 |
| CNT-52 | "those look great, lets use 34,35,36 for some biome tuning work and keep the rest of the seeds for comparison later" | Section 2.16; the grid of 2.15 stays as the comparison | 2026-12-30 | chat 2026-12-30 |
| CNT-53 | "deserts/arid of certain types, like red sand, sand, terra cotta etc should spawn near each other in warm regions, instead of every warm biome being likely next to each other. sand should be the most common, with red sand and terra cotta at about equal rates" | Section 2.16, dry provinces | 2026-12-30 | chat 2026-12-30 |
| CNT-54 | "investigate the orange/red biomes in the warm (not hot) regions of the map now, and move some to the hot reagion" | Section 2.16, warm band | 2026-12-30 | chat 2026-12-30 |
| CNT-55 | "pond offshoots should have a minimum distance of river length between them before they can spawn to spread them out (avoid any clustering)" | Section 2.16, ponds; eases the extra ponds of CNT-33 | 2026-12-30 | chat 2026-12-30 |
| CNT-56 | "build seeds (with the boxed generation) so that nearly every biome generates within the border"; a survey of the biomes with the outliers, and maps with one color per biome, families in similar shades | Section 2.17; how to cover the missing ones is 2.18 | 2026-12-30 | chat 2026-12-30 |
| CNT-57 | "deserts look good. terracotta should render differently on the detail map" | 2.16 accepted; the detail map gets a color of its own for terracotta | 2026-12-30 | chat 2026-12-30 |
| CNT-58 | "jungle biomes and savanna biomes should clump together like the desert biomes do as well. biomes within these families should clump together by height, light rocky jungle and jungle mountains, or fractured savanna and savanna slopes" | Section 2.18, families | 2026-12-30 | chat 2026-12-30 |
| CNT-59 | "group forests, plains, swamp, flower, rock together within their climates, with sub groupings within them like gravel vs stone or lowlands vs highlands, the flower biomes of plains are groups but not part of the forest family. ice and snow biomes should be grouped, with forests and flats being grouped for snowy and extreme vs flat for ice" | Section 2.18, families | 2026-12-30 | chat 2026-12-30 |
| CNT-60 | "reduce the rates of the too common biomes to allow space for others, adjust the cold curve to allow snowy badlands and wintry forests to spawn" | Section 2.18, shares and cold | 2026-12-30 | chat 2026-12-30 |
| CNT-61 | "add weights for small to medium islands farm from existing coasts (can get much closer to border too) that allows mushrooms fields and less common mirage isles to spawn, give warped mesas a similar behavior to this in warm oceans with a greater chance the farther south"; "set all of these as a 'rare island' family for visualizations. dont include alpha islands" | Section 2.18, rare islands; eases the 500 blocks of CNT-29 for these islands only | 2026-12-30 | chat 2026-12-30 |
| CNT-62 | "every skyland should get rare chance to spawn in oceans especially deep with the goal of 1-2 small/medium clump of each season spread accross the map" | Section 2.18, rare islands; replaces the cut to 0.15 inside the border | 2026-12-30 | chat 2026-12-30 |
| CNT-63 | "up to 1 small volcano mountain island, with a volcaniccrater peak, should be weighted to spawn far from coasts with softer border restirctions in warm oceans" | Section 2.18, volcanic | 2026-12-30 | chat 2026-12-30 |
| CNT-64 | "scarlet mountains should spawn as cold mountain at farest north peaks or small islands far from north coasts more frequent further north" | Section 2.18, volcanic | 2026-12-30 | chat 2026-12-30 |
| CNT-65 | "basalt cliffs should spawn as farest south cliffs/peaks, with a bonus for overhanging the southern most edge of the land, and far south small islands without border restirctions" | Section 2.18, volcanic | 2026-12-30 | chat 2026-12-30 |
| CNT-66 | "yellowstone should have 1-2 small pockets distributed in forest clumps in the cold reagion" | Section 2.18, volcanic | 2026-12-30 | chat 2026-12-30 |
| CNT-67 | "dont generate anything yet" | Rules and definitions only until the owner says so | 2026-12-30 | chat 2026-12-30 |
| CNT-68 | "drop near the coast for flower forest, drop wet from amethyst canyon, drop wet from siberian grove" | Section 2.18, scarce biomes | 2026-12-30 | chat 2026-12-30 |
| CNT-69 | "add reigions of boosted overall height and more mountain ranges in northern blocks of cold and freezing to cover some scares biomes" | Section 2.19, high north; strength is CNT-D15 | 2026-12-30 | chat 2026-12-30 |
| CNT-70 | "emerald peaks should take the same place as scarlet mountains" | Northernmost peaks and small northern islands, with CNT-64 (answers CNT-D11) | 2026-12-30 | chat 2026-12-30 |
| CNT-71 | "yellowstone should spawn more frequently in mountains and surround a caldera, tiny caldera pockets should spawn in yellow stone" | Section 2.19; replaces the forest pockets of CNT-66; size is CNT-D17 | 2026-12-30 | chat 2026-12-30 |
| CNT-72 | "place clearings sprinkled through forest blobs where they fit and loosen their height requirements" | Section 2.19 (answers CNT-D13) | 2026-12-30 | chat 2026-12-30 |
| CNT-73 | "prevent cold from spilling into frozen, and prevent spill overall" | No spill in any band (answers CNT-D9) | 2026-12-30 | chat 2026-12-30 |
| CNT-74 | "keep basalt clifs in warm, grouped with tall jungle biomes on coasts, and with volcano biomes" | Section 2.19; replaces CNT-65 | 2026-12-30 | chat 2026-12-30 |
| CNT-75 | "only volcanos on island with a rare chance for small volcano peak and crater in jungle mountains (similar to the smallest rounded mountain ranges, make crator 'valley' small radius and potentially very deep and surrounded by volcano mountain peaks at highest points)" | Section 2.19 (answers CNT-D10) | 2026-12-30 | chat 2026-12-30 |
| CNT-76 | "flower forests are in flower family, and flowers are grouped by forest or open within these families" | Answers CNT-D12 | 2026-12-30 | chat 2026-12-30 |
| CNT-77 | "when rendering, group subfamilies with close shades, and other subgroups in the same family as a similar color but visibly different" | Column `map_color` of [biome_groups.csv](seed_preview/biome_groups.csv) | 2026-12-30 | chat 2026-12-30 |
| CNT-78 | "150 blocks is the minimum distance from the border for all land" | Replaces the 500 blocks of CNT-29 (answers CNT-D14); the usual pull-back is CNT-D16 | 2026-12-30 | chat 2026-12-30 |
| CNT-79 | "group hot, warm, temperate, cold, and freezing together on the chart. biomes can be grouped if similar family" | Chart in section 2.20 | 2026-12-30 | chat 2026-12-30 |
| CNT-80 | "raise the badlands sand height to 90 and apply the jagged sand dune pattern, increase badlands terracotta heights by 1.5x average" | Section 2.20 (answers part of CNT-D7); the dunes are Terralith's steep kind of section 6. How they fit the limit: CNT-D26, CNT-D27 | 2026-12-30 | chat 2026-12-30 |
| CNT-81 | "red oasis should be entirely red sand and count so in biome distribution, merge and fix the terallith sandstone rules" | Section 2.20; when to change the pack: CNT-D29 | 2026-12-30 | chat 2026-12-30 |
| CNT-82 | "2 rec, 3 rec" | CNT-D15 a: two or three raised regions, mountains about 25 % of frozen and cold land, coastlines stay. CNT-D16 a: only headlands and islands come as close as 150 blocks | 2026-12-30 | chat 2026-12-30 |
| CNT-83 | "4 1-3 patches" | Yellowstone: 1 to 3 patches per map, each around a caldera (CNT-D17) | 2026-12-30 | chat 2026-12-30 |
| CNT-84 | "jungle mountains more common on seeds but high seperation, shallow crator of 20 up to 60 deep and even deeper if crater biome starts occupying the sloped down walls, needs an in game check" | Jungle volcanoes, section 2.20 (CNT-D18); count is CNT-D30 | 2026-12-30 | chat 2026-12-30 |
| CNT-85 | "6 rec, 7 rec, 8 rec with weighted toward single larger swamp, lower freq rock, and lower freq but many small flower" | CNT-D19 a, CNT-D20, CNT-D21 a with these weights; how much lower is CNT-D32 | 2026-12-30 | chat 2026-12-30 |
| CNT-86 | "9 rec, 10 rec, 11 rarer, 12 rec" | CNT-D22 a, CNT-D23 a, CNT-D24 b (0.3 %), CNT-D25 a | 2026-12-30 | chat 2026-12-30 |
| CNT-87 | "no generation yet" | Still rules and estimates only | 2026-12-30 | chat 2026-12-30 |
| CNT-88 | "use 190 for badlands peaks but include variation between todays and the highest"; chosen: 190 as the tallest average | The stretch varies from 1 to 1.5 from place to place (CNT-D26); tops flatten above y 230 | 2026-12-30 | chat 2026-12-30 |
| CNT-89 | "take the jagged dune pattern and lower it to be used at the current red sand height (peaks should add to height, but 'entrance' into jagged dune biomes would be entering at the bottom of a dune)" | CNT-D27: the foot of a dune lies at today's red sand height (y 74), the crests rise from there, always red sand. Not visible in the previews | 2026-12-30 | chat 2026-12-30 |
| CNT-90 | "badlands is a terra cotta biome. all these changes will be built at once, old world generation will probably break" | CNT-D28 a; CNT-D29: the red oasis fix comes with the rest | 2026-12-30 | chat 2026-12-30 |
| CNT-91 | "swamps can be at sea level and on coasts, with a bonus for a blob of swamp to be on the coast. 2-3 swamp blobs should exist, and these will seperate by mangrove/swamp and mix what can be" | CNT-D31: one mangrove blob in the warm band, one or two of swamp mixed with orchid swamp in the cold and temperate ones; no other swamps | 2026-12-30 | chat 2026-12-30 |
| CNT-92 | "7 rec, plus a larger blob of varied flower biomes, 8 rec, 9 rec, 10 rec" | CNT-D32 a, CNT-D33 a, CNT-D34 a, CNT-D35 a. "5 rec" (CNT-D30) is replaced by CNT-95 | 2026-12-30 | chat 2026-12-30 |
| CNT-93 | "ra[r]e snowy summits at the highest mountains, mostly rocky peaks. cold gets mostly snowy peaks and rocky peaks at lower peaks. temperate and cold mountains should get a tree line and a snow line; forest biomes dont grow after a certain height (lower in cold ), and peaks are snowy after the snow line (also lower in cold). cold should have most mountains out of any temp band"; "temperate peaks that arent snowy should be stone, no frozen peaks in temperate" | Section 2.21 | 2026-12-30 | chat 2026-12-30 |
| CNT-94 | Flower patches: "they need to be fewer and 4x larger with about the same area"; "flower biomes should be rarer in cold and just as common in temperate" | 450 to 950 blocks across; 3 % of the cold band (was 7.5), 9.5 % of the temperate one | 2026-12-30 | chat 2026-12-30 |
| CNT-95 | "id like the only volcano biome to be the island, remove the inland volcano"; "limit volcano to 1 island, the island should have a sharp decrease in placement cost as farther south"; "spawn the volcano islands off of jungle globs for a starting point, and dont allow past ~halfway down the hot sea" | Section 2.21; replaces the jungle volcanoes of CNT-75 and CNT-84 | 2026-12-30 | chat 2026-12-30 |
| CNT-96 | "basalt cliffs should also occupy long thin stretches of jungle coast" | Section 2.21, with the patches of CNT-74 | 2026-12-30 | chat 2026-12-30 |
| CNT-97 | "highlight the jungle flower biomes in a purple outline, give them their own subgroul that behaves like flower in temperate but in jungles" | Amethyst rainforest and amethyst canyon: subgroup "flower" of the jungle family | 2026-12-30 | chat 2026-12-30 |
| CNT-98 | "id like to expand the border to 16k wide" | Border 16,000 x 40,000 (was 15,000 wide) | 2026-12-31 | chat 2026-12-31 |
| CNT-99 | "soften the cutoff for land so is almost always naturally stops before hitting the land cuttoff, keep the current land cutofff and border buffer" | Section 2.22: the pull on land starts farther inside; the line where land is cut off and the 500 blocks of sea stay | 2026-12-31 | chat 2026-12-31 |
| CNT-100 | "id like the small islands added with rare biomes to be generated from the worldgen instead; soften the land canceling and apply a harsh island modifier to anything past the cancel to allow small islands near the land border. occupy these islands with the special biomes when possible, rare biomes from their tempurature otherwise"; then "islands too close to the border and getting cut off, too many overall", "shapes are good though" | Section 2.22: islands come from the land noise, few, clear of the border. Replaces the drawn islands of CNT-57 to CNT-67 and 2.21 | 2026-12-31 | chat 2026-12-31 |
| CNT-101 | "increase the treeline in cold to 156 and snowline to ~175" | Cold band: tree line y 156 (was 138), snow line y 175 (was 160) | 2026-12-31 | chat 2026-12-31 |
| CNT-102 | "i like seed 35, but i want the other 2 to be tweaked so they get every biome too" | A biome that is missing gets one patch in its own band and height; all 113 land biomes on seeds 34 to 36 | 2026-12-31 | chat 2026-12-31 |
| CNT-103 | "why arent the dunes and the red oasis sand visibe here? i dont minde these rivers" | Dunes are now in the ground of the preview; red oasis shows as a biome only, its sand is a block change. River rules stay | 2026-12-31 | chat 2026-12-31 |
| CNT-104 | "id like basalt coasts in jungles, some are nearandthick but a thin strip of basalt cliffs touching the ocean in cliff/beach height should be a common jungle feature, adapt this with the last attempt at thin basalt cliffs" | Section 2.23: a thin strip at the water along 65 % of the jungle coast, thick patches as before. Replaces the strips of CNT-96 | 2026-12-31 | chat 2026-12-31 |
| CNT-105 | "boost swamp rate, swamps should be temperate and warm" | Section 2.23: two blobs of mangrove in the warm band, two or three of swamp and orchid swamp in the temperate one, none in the cold one. Replaces the 2 to 3 blobs of 2.21 | 2026-12-31 | chat 2026-12-31 |
| CNT-106 | "lower the basalt coast freq to about 40%, thin most of the coasts to the thinnest seen around the curves of the corners, and merge to few and medium sized basalt patches instead" | Section 2.25: strips on 40 % of the jungle coast, mostly 20 blocks wide; at most four thick patches. Replaces the shares of CNT-104 | 2026-12-31 | chat 2026-12-31 |
| CNT-107 | "increase gravel beach, snowy beach, and white cliffs to be semicommon shores", "normal beaches shouldnt be rare" | Section 2.25: shares per climate band of the low and the high coast; white cliffs become a shore | 2026-12-31 | chat 2026-12-31 |
| CNT-108 | "make red oasis one of the rarer red sand biomes, split some of the desert biome land out into the rarest vanilla sand biomes" | Red oasis: patches in ancient sands and badlands. Desert gives land to sandstone valley, desert spires and desert oasis ("vanilla sand" read as plain, not red, sand) | 2026-12-31 | chat 2026-12-31 |
| CNT-109 | "increase the moonlight grove and painted mountain freqs but keep them small/rare" | About 0.4 % each, in 6 to 9 small patches (with CNT-107 and CNT-108 answers CNT-D36) | 2026-12-31 | chat 2026-12-31 |
| CNT-110 | "expand the warm band slightly by shifting it out of temperate and cold" | Section 2.25: the warm band takes about 4 % of the land from the temperate one, and that one about 1.5 % from the cold one | 2026-12-31 | chat 2026-12-31 |
| CNT-111 | "painted mountains and moonlight grove should get a normal freq boost, not extra random patches" | More weight in their own groups; the added patches of CNT-109 are gone | 2026-12-31 | chat 2026-12-31 |
| CNT-112 | "lower swamps in temperate slightly" | Temperate swamp blobs 1.5 to 2.2 km² (was 2.0 to 2.9); mangrove stays | 2026-12-31 | chat 2026-12-31 |
| CNT-113 | "seed 35 should attempt to have the old savanna/jungle layout, with savannah on the west and jungle on the east roughly" | A wish list per seed (`SIDE` in `layout.py`): which family of a band lies east and which west | 2026-12-31 | chat 2026-12-31 |
| CNT-114 | "lets wait in the rivers til the flip" | River rules unchanged in this round; CNT-D37 | 2026-12-31 | chat 2026-12-31 |
| CNT-115 | "i like all 3, keep these for references in structure building" | Seeds 34, 35, 36 as of round nine (2.26), rivers included, are kept: section 2.27 (closes CNT-D37 with "leave them") | 2026-12-31 | chat 2026-12-31 |
| CNT-116 | "generate me a grid of 8 new seeds, using a flat painted warm/cold/lukewarm ocean, desert, mesa, jungle, savanna, forest, plains, swamp, mountain, cold, frozen, special distinct color painting at low quality, for quick eval of general biome generation" | Section 2.27, seeds 39 to 46 | 2026-12-31 | chat 2026-12-31 |
| CNT-117 | "keep crimson and emerald peaks out of volcanic, they should always be drawn as stone" | Scarlet mountains and emerald peaks: family Rock, stone colors on every map | 2026-12-31 | chat 2026-12-31 |
| CNT-118 | "communicate the color painting rules to the structure visualizer and tell them to use those colors" | "Flat colors" in section 2.27; the structure maps use the same ones | 2026-12-31 | chat 2026-12-31 |
| CNT-119 | "simple and full visual ... each part of the overlay should be toggleable and rebuilt on its own and quickly. families should take args to void out ... sections of the map should be able to rendered and generated in higher detail ... wilderness outline on a map with the full biome colors, include elevation" | `tools/world_map.py`, section 2.28; its soft colors replace the bright ones of CNT-118 on the structure maps | 2026-12-31 | chat 2026-12-31 |
| CNT-120 | "floating islands need to have a boost for spawning away from spawn, linearly increasing vertically away but not horizontal" | Skylands: the chance of a place grows evenly with its distance north or south of spawn, section 2.29 | 2026-12-31 | chat 2026-12-31 |
| CNT-121 | "climate bands that are too small should take chunks of the next continent" | Section 2.29 (answers CNT-D38 with a) | 2026-12-31 | chat 2026-12-31 |
| CNT-122 | "dont render the ridge/water/temp lines outside of the colored bioems when doing isolation"; "the gray out is too bright, do a darker gray" | Section 2.28, gray | 2026-12-31 | chat 2026-12-31 |
| CNT-123 | "dont draw the temp band line for any of these structure visuals, keep them for the biome stuff" | Section 2.28: climate lines only with `+climate` | 2026-12-31 | chat 2026-12-31 |
| CNT-124 | "hatching and cross hatching should be an option to enable when needed, detailed" | Section 2.28, `--hatch` | 2026-12-31 | chat 2026-12-31 |
| CNT-125 | "pin seed 39, 45 as interesting seeds taht should be used in previews" | "dont generate those seeds now, just use them in the future in grid previes": grid previews show seeds 34, 35, 36, 39 and 45 from the next one on, section 2.29 | 2026-12-31 | chat 2026-12-31 |
| CNT-126 | "wilderness needs to cover entire mountain ranges and high/fast changes in altitude. wilderness can leave small holes where flat/even patches are. steep coasts should be wilderness, shallow coasts are valid for settled and eventually placed outlines, any thing above the snowline is wilderness, basalt biomes are wilderness, give me a new wilderness map" | On the map: "looking good", "not too aggressive". Rules and values in section 2.28 | 2026-12-31 | chat 2026-12-31 |
| CNT-127 | "settled land should be pulled in now. pull the edges in a bit by making changes in elevation more costly. allow more holes in settled to account for small obstacles/forks/island and water etc. lakes should all be wilderness up to their shore. settled marks should center around a river intersection/cluster/lakes or spread out from a coast, with increasing cost for distance and terrain change. the largest possible settled areas get extra cost benefits to grow larger than others would. smaller settled areas can be made as well. few large settlements exist, with usually in the tempreate/warm/cold, sometimes in the deserts/hot, and never in the frozen. more smaller settlements exist, with many moderate/small sized in the temperate, fewer moderate sized in warm, fewer smaller sized in frozen and deserts, and fewer moderate + many small sized in cold. geneate me a new region map" | Section 2.30 | 2026-12-31 | chat 2026-12-31 |
| CNT-128 | "carve some non-wilderness out of the default wilderness frozen where land is flat and bonus if near mountain ranges" | Section 2.28, wilderness table; replaces the part of STP-36 that made all frozen land wilderness | 2026-12-31 | chat 2026-12-31 |
| CNT-129 | "regenerate the region map, designate temperate, desert, red desert, terracotta, dry, wet, cold, frozen, swamp, mushroom, settled region, founded region inherits type from settled" | Section 2.30, types | 2026-12-31 | chat 2026-12-31 |
| CNT-130 | "build swamps as wilderness, widen the holes left by elivation obstacles, widen a hole around ponds and lakes" | Sections 2.28 (biome list) and 2.30 (holes) | 2026-12-31 | chat 2026-12-31 |
| CNT-131 | "start drawing the 'founding' area, which is a tigher corridoor around rivers, surrounding lakes and ponds, and spreading accross the length of coasts. this should look weblike, and will be the places a settlement or meta structure can attempt to start placing" | Section 2.30, founding area (the start area of STP-38) | 2026-12-31 | chat 2026-12-31 |
| CNT-132 | "settlement meta structures should place first. place largest/most complex first, most of them should pick the widest open spot in the biggest settled area (most settlements with subsettlements are here, seiged settlements are smaller (and more frequently remote) and settlements using the castles and forts without sub settlements try to fit a spot that will cover their footprint which is more predictable), place the anchor and build it out first. i know there is a limit to how large a streuture can be chunk wise, id like you to find the points for the largest possible metastructures and mark a max chunk size box around them" | Section 2.31. Lifts STP-19 for this step | 2026-12-31 | chat 2026-12-31 |
| CNT-133 | "undo the region map paleness and make the settled color pale instead" | Region map: land in full color, settled areas pale, founding areas in the full color of their type | 2026-12-31 | chat 2026-12-31 |
| CNT-134 | "metastructures should find the chunk that has the most founder land and settled land in the max size around it, and choose the starting point as somewhere between the center and the closest body of water in the max size (if there is water, and if the center isnt on top of water. other wise just place towards center and or away from the water where possible" | Section 2.31, `settle_at()`; replaces the widest open spot of CNT-132 | 2026-12-31 | chat 2026-12-31 |
| CNT-135 | "settlements building should have low cost to building bridges over rivers. metastructure anchors also get a high path budget, and their path style is usually a stone/brick and new towns and towers village path pattern that looks 'fancy'" | Section 2.32, `tools/structure_paths.py`; which pavement: CNT-D40 | 2026-12-31 | chat 2026-12-31 |
| CNT-136 | "increase the lone castle and fort settlements, with higher spawns in extreme wilderness as well as islands" | Section 2.31: 5 castles and 12 or 13 forts per world, before 1 and 3. Widens STP-69 (small temperate islands) | 2026-12-31 | chat 2026-12-31 |
| CNT-137 | "terralith fortified, mediterranean, iberian, and wooded badlands camp can spawn in savannas" | Answers CNT-D39. Both Terralith fortified villages. In the map rules (`savanna`), in the pack with the structure build | 2026-12-31 | chat 2026-12-31 |
| CNT-138 | "drop fortified desert village and bandlands from savana" | Takes both out of all savanna biomes, savanna badlands too for the desert village. Changes CNT-137 (only the fortified village is left of the two) and STP-55 (badlands village rarer in savanna) | 2026-12-31 | chat 2026-12-31 |
| CNT-139 | "village path surface is a worldgen item that needs to be solved, depends on climate and size" | Section 2.33, row `structure-rates-and-groups #17`; table of blocks: CNT-D40 | 2026-12-31 | chat 2026-12-31 |
| CNT-140 | "the oceans need to be tuned so thin seperation between continents results in little to no deep ocean, average seperation between continents results in strips of deep ocean between (1/3 shallow, 1/3 deep, 1/3 shallow), and far separation between continents should results in blobs of deep ocean that start a certain distance from shores. the border deep ocean tuning can be adjusted to spawn more deep ocean if needed" | Section 2.34. Replaces the pools of CNT-33 in the center; the deep edge stays | 2026-12-31 | chat 2026-12-31 |
| CNT-141 | "sea depth trial is approved, the ~50 percent deep/shallow split is good" | Section 2.34 as drawn: thin under 700 blocks, far over 2,100 (answers CNT-D42) | 2027-01-01 | chat 2027-01-01 |
| CNT-142 | "straight lines in the world gen, like on the volcano in seed 35, should be identified why they spawn and remove the" | Section 2.35 | 2027-01-01 | chat 2027-01-01 |
| CNT-143 | "volcano crater shape gets skewed with the straight line fix, crators should be round or ovals until in game eval" | Nothing moves in craters and 40 blocks around; section 2.35 | 2027-01-01 | chat 2027-01-01 |
| CNT-144 | "straight line fixes look good otherwise" | CNT-142 settled | 2027-01-01 | chat 2027-01-01 |

## 1. What makes the continents

One number per place, "continentalness", decides land or sea. It is made in this order:

| Step | Source | File | What it does to continents |
|---|---|---|---|
| 1 | Minecraft | `minecraft:overworld/continents` | Reads the noise at a quarter of the coordinates. **This stretch sets the size** |
| 2 | Tectonic | `minecraft:noise/continentalness` | The waves themselves: about 4,000 blocks for the longest, then 2,000, 1,000, 500 and smaller. The strong middle waves make the many bays and straits. Terralith has its own version; Tectonic's wins |
| 3 | Minecraft | `minecraft:shift_x`, `shift_z` | Wobbles all climate noises by a few blocks |
| 4 | Tectonic | `tectonic:overworld/continents` | A curve that bends the number: lowers the sea and pushes land up. **It sets how much is land** |
| 5 | Tectonic | `minecraft:overworld/noise_router/continents` | Moves the coast by a hair at cliffs, by height |
| 6 | Terralith | the biome list | Sea biomes below -0.2, coasts to -0.11, inland above; rare islands (mirage isles, mushroom fields) below -1.05 |
| 7 | Tectonic | `minecraft:overworld/offset` | Ground height from the same number; `deeper_oceans` in `config/tectonic.json` deepens the sea and moves no coast |

Checked and without influence on where land is:

- `horizontal_mountain_scale` and `terrain_scale` in Tectonic's settings: mountains only.
- The pack's noise settings in `kubejs/data`: ore veins, surface and vertical detail.
- The pack's biome balancing: biome shares within land and sea.
- Biomes O' Plenty and Nullscape: Nether and End. Blueprint swaps biomes, not land.
- Rivers cut land apart too (3 % of the area) but come from the erosion and ridge noises.

**Proof:** steps 1 to 4 rebuilt outside the game with Minecraft's own noise classes give the value the game measured at all 20,000 points of the world dump (within the 0.01 of step 5). Sea
below -0.2 equals an ocean biome at 98.8 % of them.

## 2. The previews

Real noise of the pack, land and sea only, no rivers. Each picture is 80,000 x 80,000 blocks; the square is a border of 8,000.

### 2.1 First round: size, amount of land, coast shape (not chosen, CNT-5)

| Sheet | Shows |
|---|---|
| [continent_grid.png](seed_preview/continent_grid.png) | 5 sizes by 6 amounts of land, seed of the measured world |
| [continent_grid_seed2.png](seed_preview/continent_grid_seed2.png) | The same with another seed |
| [continent_grid_calm.png](seed_preview/continent_grid_calm.png) | The same with calmer coasts |
| [continent_shapes.png](seed_preview/continent_shapes.png) | 4 coast shapes by 5 sizes, at 42 % land |

What they show:

- **Amount of land decides whether there are continents.** Today 57 % is land and 81 % of it hangs together. At 50 % the largest piece holds 39 %, at 42 % only 16 %.
- **Size** stretches land and sea alike. Shares, and how connected the land is, change little.
- **Coast shape** is the third control. Weaker middle waves close bays and small lakes, so land gets wider at the same size.
- Less land also makes each continent smaller; more size makes up for it.

Averages of 12 seeds. "Across" is the length of a straight line over land or sea, as seen from a random spot. "Whole" counts continents of at least 60 square
kilometers that fit completely inside a border of 8,000, per 80,000 x 80,000 map:

| Setting | Land across | Sea across | Largest piece | Whole |
|---|---|---|---|---|
| **Today:** size x1, 57 % land | 4,100 | 2,800 | 81 % | 0.0 |
| Size x1, 42 % land | 3,000 | 3,900 | 16 % | 0.8 |
| Size x2, 42 % land | 5,500 | 7,500 | 31 % | 0.3 |
| Size x1.5, 34 % land, calm | 5,400 | 10,200 | 18 % | 1.6 |
| **Size x2, 42 % land, calm** | 8,000 | 10,700 | 40 % | 1.0 |
| Size x2, 34 % land, calm | 7,000 | 13,000 | 21 % | 1.5 |
| Size x3, 42 % land, calm | 11,600 | 15,200 | 53 % | 0.7 |

### 2.2 Second round: today's continents without the thin links (CNT-6)

The seed of the measured world and a second one, 40,000 x 40,000 blocks each.

| Sheet | Shows |
|---|---|
| [continent_bodies.png](seed_preview/continent_bodies.png), [second seed](seed_preview/continent_bodies_seed2.png) | Every separate landmass in its own color: today and the settings A, B and C |
| [continent_links.png](seed_preview/continent_links.png), [second seed](seed_preview/continent_links_seed2.png) | 3 amounts of land by 4 widths of link, in green and blue |
| [continent_links_what_goes.png](seed_preview/continent_links_what_goes.png) | The land that is cut, marked |

![From web to jigsaw](seed_preview/continent_bodies.png)

A link is a strip of land narrower than the given width that joins two bodies of at least one square kilometer each, which do not meet otherwise within 1,500
blocks. Only links go; headlands and small islands stay. Averages of 12 seeds; "bodies" are landmasses of at least 20 square kilometers in the map:

| Setting | Map changed | Largest piece of all land | Bodies | Land across | Sea across |
|---|---|---|---|---|---|
| Today | | 81 % | 3 | 3,900 | 2,700 |
| A: 55 % land, links under 800 cut | 3 % | 36 % | 8 | 3,700 | 2,900 |
| **B: as A, each cut widened by 300 blocks on every side** | 4 % | 36 % | 8 | 3,700 | 2,900 |
| C: 53 % land, links under 1,000 cut, widened | 7 % | 24 % | 9 | 3,600 | 3,200 |

- Cutting the links does the work: under 800 blocks they are 0.9 % of the map, and without them the largest piece falls from 81 to 42 % with no other change. More sea alone (55 %) only gets to 72 %.
- Cutting all thin land instead (headlands and islands too) removes 6 % and separates no better.

### 2.3 Third round: six seeds, 80,000 x 80,000 blocks each (CNT-7)

| Sheet | Setting |
|---|---|
| [continent_wide_C.png](seed_preview/continent_wide_C.png) | C, as in 2.2 |
| [continent_wide_D.png](seed_preview/continent_wide_D.png) | D: continents at 85 % size, 50 % land before the cut, links under 1,000 cut and widened, and at least 1,000 blocks of sea between landmasses of 5 square kilometers or more |

Averages of the six seeds; landmasses count from 20 square kilometers, the last row from 5:

| | C | D |
|---|---|---|
| Land | 50 % | 44 % |
| Landmasses per map | 29 | 36 |
| Middle landmass | 52 square kilometers | 41 square kilometers |
| Largest, share of all land | 14 % | 6 % |
| Land across | 3,800 | 3,100 |
| Landmasses with a neighbor nearer than 400 / 900 blocks (3 seeds) | 50 % / 90 % | 0 % / 0 % |

D needs one more step in the code than C: next to the links it also finds the narrow seas between two landmasses and widens them. In the open sea nothing changes.

### 2.4 Where the thin links come from

Continentalness is a sum of waves of about 4,000, 2,000, 1,000 and 500 blocks and finer. Measured on six seeds, as height above the sea level of the number:

| | In the landmasses | In the links |
|---|---|---|
| Large waves (4,000 and 2,000) | +0.29 | +0.03 |
| Middle waves (1,000 and 500) | +0.04 | +0.07 |

A link lies where the slopes of two landmasses meet in a saddle, right at sea level. Whether the saddle is land is then decided by the middle waves: 38 % of the link area would be sea without them. No mod or
file places links on purpose. Tectonic's noise makes the middle waves twice as strong as the smooth case would be, so it has many of them, along with the bays the owner likes. That is why the links are
cut by themselves instead of weakening those waves.

### 2.5 Clumped islands (CNT-8)

| Sheet | Shows |
|---|---|
| [continent_islands.png](seed_preview/continent_islands.png) | Setting C on two seeds: islands as they are, gently and strongly clumped, colored by size |
| [continent_islands_wide_C.png](seed_preview/continent_islands_wide_C.png), [D](seed_preview/continent_islands_wide_D.png) | Strongly clumped on the six seeds, 80,000 x 80,000 blocks each |

![Clumped islands](seed_preview/continent_islands.png)

After the landmasses are finished, and only in open sea away from them (from 600 blocks in C, 1,000 in D):

1. A slow swell of its own, about 4,000 blocks long, raises and lowers the sea floor. Where it rises, neighboring islands grow together; where it falls, small ones sink.
2. Sea narrower than 400 blocks between two islands is filled.

Averages of the six seeds, per 80,000 x 80,000 map:

| | C, as they are | C, gentle | C, strong | D, as they are | D, strong |
|---|---|---|---|---|---|
| Small islands, 0.1 to 1 square kilometers | 244 | 220 | 210 | 305 | 247 |
| Medium, 1 to 5 | 67 | 56 | 52 | 86 | 60 |
| Large, 5 to 20 | 32 | 29 | 30 | 47 | 37 |
| Landmasses, from 20 | 29 | 34 | 34 | 36 | 45 |
| Land | 49.6 % | 50.9 % | 51.0 % | 43.7 % | 45.1 % |

The number of large islands hardly rises because the largest ones pass 20 square kilometers and count as landmasses: about 5 more per map in C, 9 in D. Tried and dropped: letting strips
of land between islands stay when links are cut. Islands then joined the landmasses together again.

### 2.6 The chosen setting on 16 new seeds, in biome colors (CNT-9, CNT-10)

[seeds_16.png](seed_preview/seeds_16.png): 16 random seeds, each the whole world inside a border of 10,000 (20,000 x 20,000 blocks), one point per 31 blocks.

![16 new seeds](seed_preview/seeds_16.png)

- Biomes and rough heights are worked out from the seed without the game, from the pack's own files. Against the 20,000 measured points of the world dump, 98.6 %
  of the biomes are the same; the rest lie mostly at coasts and rivers. The new continents themselves have not run in the game yet.
- Land 38 to 53 %, largest landmass 28 to 87 square kilometers, 0.1 to 1.1 % of the map in the range of the rare ocean islands (1.0 % in the dump).

Ocean biomes, average of the 16 seeds in percent of the map; in brackets the same seeds with today's generation (owner's question, 2026-12-30):

| Sea | Shallow | Deep | Together | Share of all ocean |
|---|---|---|---|---|
| Normal | 8.9 (5.5) | 10.6 (9.9) | 19.5 (15.4) | 36 % (37 %) |
| Cold | 5.6 (3.5) | 6.7 (6.2) | 12.4 (9.7) | 23 % (23 %) |
| Lukewarm | 5.4 (3.2) | 6.6 (5.5) | 12.0 (8.7) | 22 % (21 %) |
| Frozen | 3.4 (2.3) | 3.8 (3.3) | 7.2 (5.6) | 13 % (13 %) |
| Warm | 2.8 (2.2) | none in the game | 2.8 (2.2) | 5 % (5 %) |
| **All** | 26.1 (16.7) | 27.8 (24.8) | 53.9 (41.5) | |

The split into shallow and deep changed later: section 2.8.

### 2.7 Larger continents, same places (CNT-22)

**Chosen: slightly larger (CNT-24).** The pictures of the three sizes are in the git history (`rivers_seed_17*.png` and `rivers_seed_18*.png` of 2026-12-30).

| Four new seeds | Setting D | Slightly larger | Moderately larger |
|---|---|---|---|
| Landmass area | 1 | 1.14 (1.10 to 1.20) | 1.28 (1.22 to 1.33) |
| Land, percent of the map | 46 | 52 | 57 |
| Land limit used for the growth (`bigger.py`) | 0.50 | 0.68 | 0.84 |

- The noise and its size stay, so everything keeps its place. Each landmass grows outward into the shallow sea around it; no land of setting D is lost.
- Kept open: 1,000 blocks of sea between landmasses, 600 between two parts of the same landmass, 400 around islands from 0.1 square kilometers where the sea was that wide before.
  On the four seeds no two landmasses join and no island is swallowed.
- The larger the growth, the more the kept sea looks like a canal: at "moderately larger" some islands near a coast lie in ring-shaped channels.
- The percentages in the pictures are measured on the finished ground and differ by up to 3 points from the table.

### 2.8 A gradual sea (CNT-25, CNT-27)

Today the floor drops in one step: about y 50 near land, about y 8 beyond, and the deep sea often starts 100 to 300 blocks from the coast. About half of the sea was deep
(44 to 55 % on eight seeds).

- The depth follows the distance to land: 60 at the coast, 53 at 90 blocks, 43 at 220, 32 at 360, 17 at 580, 8 from about 870.
- The deep ocean biomes start at about 360 blocks. That makes 47 % of the ocean biomes deep on average over eight seeds, 40 to 51 % by seed: more where the seas are wide
  (`calib.py`). Before CNT-27 they started at 510 blocks: 33 % of the ocean biomes. The pictures of 2.9 and section 7 still show that; land and rivers are the same.
- The distance is stretched and shrunk by up to 45 % in slow bends, so the lines do not just repeat the coast. Islands count as land; specks under 0.05 square kilometers
  only have a small shallow ring.
- Warm ocean has no deep kind, so its innermost part stays warm ocean. Ocean monuments need a deep ocean biome: fewer places for them.
- In the game: the continents number of the sea is set from the distance in the same step as the links, and the sea part of Tectonic's height curve gets an even slope.

### 2.9 Wide maps with mountain and river lines

64,000 x 64,000 blocks of the four new seeds (asked for by the owner, 2026-12-30), all rules of 2.7, 2.8 and section 7, the border of 10,000 marked:
[17](seed_preview/wide_seed_17.png), [18](seed_preview/wide_seed_18.png), [19](seed_preview/wide_seed_19.png), [20](seed_preview/wide_seed_20.png).

| Seed | Land | Landmasses from 20 square kilometers | Largest | Rivers per square kilometer of land |
|---|---|---|---|---|
| 17 | 51 % | 34 | 350 | 0.38 km |
| 18 | 50 % | 36 | 157 | 0.43 km |
| 19 | 53 % | 35 | 382 | 0.42 km |
| 20 | 53 % | 39 | 162 | 0.40 km |

The same maps in biome colors, without and with the lines (asked for by the owner, 2026-12-30):

| Seed | Height colors, lines | Biome colors | Biome colors, lines |
|---|---|---|---|
| 17 | [picture](seed_preview/wide_seed_17.png) | [picture](seed_preview/wide_seed_17_biomes.png) | [picture](seed_preview/wide_seed_17_biomes_lines.png) |
| 18 | [picture](seed_preview/wide_seed_18.png) | [picture](seed_preview/wide_seed_18_biomes.png) | [picture](seed_preview/wide_seed_18_biomes_lines.png) |
| 19 | [picture](seed_preview/wide_seed_19.png) | [picture](seed_preview/wide_seed_19_biomes.png) | [picture](seed_preview/wide_seed_19_biomes_lines.png) |
| 20 | [picture](seed_preview/wide_seed_20.png) | [picture](seed_preview/wide_seed_20_biomes.png) | [picture](seed_preview/wide_seed_20_biomes_lines.png) |

- Biomes come from the pack's own files, as in 2.6, before any new balancing: the two dune biomes (CNT-23) still have today's small share.
- The red lines are the middle of today's mountain chains (CNT-16): where Tectonic's erosion noise is zero and the smoothed ground is above 112.
- Rivers and lakes are worked out landmass by landmass, as planned for the game (`routewide.py`), so inside the border they differ from the single pictures of section 7.
- Landmasses and largest are counted on the 72,000 x 72,000 blocks worked out; a landmass at the edge is counted with the part inside.

### 2.10 One seed in detail

Asked for by the owner, 2026-12-30: continent sizes, biome colors and a detailed map of one seed, 15,000 blocks out from 0, 0, with the border at 10,000. The first
try, seed 19, was turned down: "the center continent stretches too far out of the border and is too connected in that seed" (382 square kilometers, 164 of them inside).
Seed 21 (-6862878977486248364) replaces it, found by a short scan (`scan.py`).

| Picture | What it shows |
|---|---|
| [seed_21_continent_sizes.png](seed_preview/seed_21_continent_sizes.png) | Every landmass from 20 square kilometers in its own color, with its whole size and the part inside the border |
| [seed_21_biomes.png](seed_preview/seed_21_biomes.png) | Biome colors with relief |
| [seed_21_biomes_features.png](seed_preview/seed_21_biomes_features.png) | Biome colors with only mountain chains, the 60 highest peaks, rivers, lakes, ponds and plateaus |
| [seed_21_detailed.png](seed_preview/seed_21_detailed.png) | Heights, mountain chains, highest points, rivers, lakes, ponds, valleys and plateaus |

- The continent at 0, 0 has 55 square kilometers, all inside the border, with sea on every side. Two more (31 and 27) lie inside as good as whole. Parts of seven others
  reach in. 65 islands together have 25.
- Inside the border: 52 % land, 42 % of the ocean biomes deep (CNT-27; narrow seas, so less than the average of 47 %).
- The scan looks for a continent of 50 to 190 square kilometers at 0, 0 with at least 97 % of it inside the border. 4 of 12 random seeds had one, so such seeds are
  common. The best four: -6862878977486248364, -1168686547547086240 (92 square kilometers), -2420808735397926444 (108), -7057207634840124728 (63).
- One point per 10 blocks (`fine.py`), against 50 on the wide maps. Both agree: the same biome at every shared point, heights apart by 0.6 blocks (median).
- No area of the two dune biomes reaches 0.25 square kilometers in the whole picture, so the larger share for them (CNT-23) is needed.
- To fix when building: where a continent grows into open shallow sea, its tip can get straight edges like a diamond (seen near x 5,500, z 8,700). The growth has to
  spread evenly in all directions.

### 2.11 Seed 22: baseline before the world bounds

[seed_22_biomes_water.png](seed_preview/seed_22_biomes_water.png): biome colors with rivers, lakes and river ponds, all rules up to CNT-27, border of 10,000 (asked for
by the owner, 2026-12-30). Seed 546415150978914324, the first one drawn, not picked from a scan. The rectangle, ocean skirt and climate gradient of
[plan_server_world.md](plan_server_world.md) (SWR-14 to SWR-16) are not in it.

- Inside the border: 55 % land, 42 % of the ocean biomes deep, 98 km of rivers, 28 lakes, 7 river ponds. 0, 0 lies in the sea.
- Seven landmasses from 20 square kilometers reach in; six of them are cut by the border.

### 2.12 The clustered world (CNT-28 to CNT-32)

[seed_22_clustered_world.png](seed_preview/seed_22_clustered_world.png): the seed of 2.11 with the new rules, border of 15,000 x 40,000, long side north to south.
Off by default; with it off the preview gives the same land, rivers, lakes and ponds as before (`offcheck.py`). Numbers and strengths: `bounds.py`.

| Part | Rule in the preview | Seed 22 |
|---|---|---|
| Border | Within 500 blocks: always sea, outside too. From 1,500 to 500 a growing pull lowers the land number, with slow bends and stretches that are pulled back up to 600 more; corners rounded | Closest land 575 blocks; 45 % of the area inside is land, 269 square kilometers |
| Landmasses | Still separate, 1,000 blocks of sea between them (CNT-9); the pull works before links are cut and land grows, so those rules hold | Four from 20 square kilometers: 66, 62, 50, 27 |
| Deep sea | Starts 250 blocks from land in the skirt, 560 in the center; always deep within 250 blocks of the border. Warm sea has no deep kind, so there it becomes deep lukewarm ocean | Center 24 %, last 250 blocks 100 %, all together 45 % |
| Climate | Even slope from frozen to hot, plus slow bends and 28 % of today's noise. Mountain chains let little through, so the bands gather along them and bend through the gaps; high ground is colder | 35 % of the band lines on land lie at a chain, 16 % without the mountain rule. Mountains move a band by 440 blocks (median), up to 3,600 |
| Rivers | Groups from `season_types.json` and `biome_traits.json`. Arid, dry, neither, wet: cost of a step 2.5, 1.4, 0.7, 0.35; chance of a start 0.35, 0.75, 1.8, 4; ends in arid land avoided, in wet land preferred | 0.14, 0.33, 0.36, 0.50 km per square kilometer; the baseline has 0.42, 0.56, 0.38, 0.48. 89 km in all (baseline 98) |

- The climate has to be worked out for the whole area once, when the world is created, because the mountains act over long distances. It needs a border, so it only works in this mode.
- Hot land is wide in the south: sand and red sand cover most of the last quarter. The balancing of the biomes (step 4) has to be done again for this mode.
- The river draw depends on the number of the landmass, so any change to the land redraws them: two draws gave 89 and 100 km. In the game the number has to come from a fixed place of the landmass.
- 0, 0 lies in the sea on this seed. The offset (section 4) moves land, not the climate or the border.

### 2.13 The clustered world, second round (CNT-33 to CNT-39)

[Sheet of eight](seed_preview/clustered_seeds_31_38.png), picked from 24 random seeds (`scan8.py`: at least 45 % land, two or more large separate landmasses). Drawn in detail:

| Seed | Biome colors | With mountain chains and climate bands | Land | Landmasses from 20 square kilometers | Rivers |
|---|---|---|---|---|---|
| 33 (-4820532877448188927) | [picture](seed_preview/seed_33_clustered_world.png) | [picture](seed_preview/seed_33_clustered_bands.png) | 52 % | 148, 91, 43, 27 | 177 km |
| 37 (-3547588448145190194) | [picture](seed_preview/seed_37_clustered_world.png) | [picture](seed_preview/seed_37_clustered_bands.png) | 50 % | 134, 80, 65 | 174 km |
| 38 (7814605165438117413) | [picture](seed_preview/seed_38_clustered_world.png) | [picture](seed_preview/seed_38_clustered_bands.png) | 45 % | 81, 80, 64, 26 | 190 km |
| 32 (6998026078186806635) | [picture](seed_preview/seed_32_clustered_world.png) | [picture](seed_preview/seed_32_clustered_bands.png) | 46 % | 114, 74, 48, 20 | 151 km |

Seed 33 with the old generation: [seed_33_biomes_water.png](seed_preview/seed_33_biomes_water.png). Places do not match between the two, because the size of the continents changed.
The numbers of 2.12 are the first round; this table replaces them (`bounds.py`):

| Part | Now | Measured on the four seeds |
|---|---|---|
| Continents | Size 1.4 (was 0.85), 58 % land before the pull, growth to 70 %, 1,100 blocks of sea between landmasses, necks up to 1,500 blocks cut. Only landmasses keep apart; the rings around islands and between parts of one landmass are out, they looked like moats | 45 to 52 % land; three or four large landmasses. 10 of 24 random seeds passed the scan |
| Coast along the border | Never within 500 blocks; a second limit in bends of about 350 more, so no coast is cut straight | Closest land 575 blocks |
| Deep sea, border | A belt of about 430 blocks with bends, always the last 250 | 100 % of the last 250 |
| Deep sea, center | Round pools where the smoothed distance to land is over 880 blocks, at least 0.5 square kilometers | 12 to 18 % of the ocean biomes there |
| Climate | Four lines from west to east like sine waves (650 blocks high, 6,500 to 17,000 long), drawn up to about 700 blocks to nearby mountain chains and smoothed. Frozen and hot: aim for at least 14 % of the land each and at least 4,200 blocks of depth from the first land. Cold and warm: 5,200 blocks deep. Temperate: all between | Frozen 14 to 17 % of the land, cold 8 to 16, temperate 40 to 46, warm 13 to 17, hot 13 to 18. A line moves by 1,000 to 1,900 blocks from one side to the other |
| Colors | Ice blue: biomes of which at least three quarters of the climate entries are in the frozen climate (17). Snow white: the other biomes with snow all year, like peaks and slopes (9) | |
| Rivers | Arid, dry, neither, wet, wetland: step 5, 1.6, 0.8, 0.2, 0.15; start 0.1, 0.65, 1.3, 7, 9. Then `wetter.py`: in wet land short side rivers, mostly to a pond, then links between rivers | km per square kilometer: arid 0 to 0.20, dry 0.35 to 0.60, neither 0.58 to 0.63, wet 0.95 to 1.69, wetland 1.13 to 2.04 |

### 2.14 The clustered world, third round (CNT-40 to CNT-48)

- [Land, water and climate lines, seeds 31 to 38](seed_preview/land_breaks_31_38.png): the shapes the owner accepted (CNT-47).
- The same eight in full: drawn again with the rules of 2.15, see there; the picture of this round is in commit e8bbe0c43.

The table replaces the matching lines of 2.13; the pictures of single seeds in 2.12 and 2.13 show the rounds before. Everything else stays. Settings: `bounds.py`.

| Part | Now | Measured on the eight seeds |
|---|---|---|
| Land | 74 % land before the pull (was 58 %), because breaks and cracks take some away | 39 to 51 % land, three to six landmasses from 20 square kilometers |
| Breaks | One or two per seed from west to east at random heights, at least 8,000 blocks apart in the middle. Rough edges, 260 to 1,500 blocks half width, bends of up to several thousand blocks; one end lies 2,500 to 9,500 blocks farther north or south than the other. One in four has a land bridge | |
| Cracks | Random straits in any direction, pieces about 4,300 blocks across, 130 to 800 blocks half width; short pieces and small rings are left out | |
| Climate lines | The cheapest way from the west side to the east side over a map of costs: open sea, breaks and mountain ranges are cheap, land is dear. Each end has its own height (1,500 to 6,500 blocks apart). At sea a line keeps to the middle of a strait or 650 blocks from the coast. It may turn back a little on itself and keeps 1,900 blocks from the next line | 61 to 81 % of their length at sea, 9 to 25 % along ranges, 5 to 19 % over open land. Middle distance to the coast at sea 500 to 700 blocks |
| Ranges a line may follow | Stretches of at least 700 blocks that run more east-west than north-south (0.8 to 1). Left out: rings (ends of a 5,000 block stretch closer than half its length) and short ranges that run mostly north-south. A line gets on and off anywhere | |
| Bands | The starting lines move in up to eight steps until frozen has 13 % of the land, cold 14, temperate 26, warm 14, hot 13; frozen and hot count most when not all fit | Frozen 13 to 27 %, cold 13 to 27, temperate 22 to 33, warm 9 to 27, hot 14 to 29 |
| Desert rivers | Step 2 and start 0.6 (were 5 and 0.1). A landmass with at least 3 square kilometers of arid land tries up to four stronger settings until it has 0.28 km per square kilometer there | 0.19 to 0.57 km per square kilometer; ordinary land 0.48 to 0.61 |
| Rivers in frozen and cold land | A fifth of the side rivers that end in a pond go, three in ten main rivers dry up instead, no extra side rivers in wet land there | 6 to 20 river ponds per 100 km of river, other land 16 to 28 |
| Jungle rivers | High ground costs 13 % of the usual in and within 900 blocks of jungle; drawn as an open gorge up to 170 blocks high instead of a tunnel | 3 to 28 km of jungle river on ground above 110 |
| Sea in the hot band | Warm Ocean up to the south border, Deep Lukewarm Ocean along the west and east border; the floor is deep at all of them | 100 % each on seeds 31, 35 and 38, away from the corners |
| Colors | Ice blue: ice, frozen or glacial by name, and Siberian Taiga and Rocky Mountains, the frozen kinds without snow cover. White: every other snowy biome | |

North-south breaks gave more straits running north to south, but the owner turned them down (CNT-44); their code is gone.
The thin, straight slivers of land near the west and east border (seeds 36 and 37) are gone since 2.15.

### 2.15 The clustered world, fourth round (CNT-49 to CNT-51)

- [Seeds 31 to 38 in full](seed_preview/clustered_31_38_grid.png): biomes, rivers, lakes, mountain ranges, climate lines.

Replaces the matching lines of 2.14; everything else stays. Settings: `COAST` in `bounds.py`, `AREA`, `UNLIKE` and `FROM` in `areas.py`.

Order: ground -> climate lines -> biome areas -> draft biomes -> rivers -> biome areas again, now ending at rivers too -> biomes. The draft is needed because the number of rivers depends on how wet the land is.

| Part | Now | Measured on the eight seeds |
|---|---|---|
| Climate lines on a range | The line is the ridge line itself, and the temperature changes class exactly there. It follows a range for at least 450 blocks or not at all, and is smoothed only between ranges | 12 to 18 % of the length along ranges |
| Climate lines at sea | Land costs 45 times as much as open sea; a line keeps to the middle of a strait or about 650 blocks off the coast | 70 to 86 % of the length at sea, middle distance to the coast 600 to 670 blocks. Over open land 0 to 6 %, seed 31 18 %: its continent reaches from side to side and leaves no way around |
| Biome areas | Land is split into areas 1,200 to 2,500 blocks apart. Each has one humidity class and one variant, near what the noise gives there but unlike its neighbors | |
| What ends an area | Ranges, climate lines and water: hard. Rivers: soft, an area may reach across. Along a range an area starts on each side every 650 blocks, along a river every 1,700 blocks one time in three | The biome 100 blocks to both sides differs at 73 to 89 % of the places along ranges, 56 to 64 % along rivers, 39 to 42 % on open land. Before, on seeds 32, 35 and 36: 50 to 62, 47 to 53 and 49 to 51 % |
| Scraps near the border | Strips and specks that the border limit leaves along its edge turn into sea | Closest land 525 to 675 blocks from the border |
| Land | As before | 39 to 51 %. Frozen 13 to 28 %, cold 9 to 26, temperate 17 to 31, warm 9 to 34, hot 14 to 29 |
| Rivers | As before, on the new biomes | 121 to 216 km. Per square kilometer: arid land 0.25 to 0.63 km, ordinary land 0.41 to 0.63 |

Not met everywhere: cold (least 14 %), temperate (26) and warm (14) fall short on some seeds; keeping the lines off land comes first.
For the mod: climate lines, areas and rivers depend on the whole map, so they have to be worked out once when the world is made, not chunk by chunk.

### 2.16 Dry provinces, warm band, ponds (CNT-52 to CNT-55)

- [Biomes of seeds 34 to 36, one color each](seed_preview/biome_families_34_36.png), with the share of the land per biome and family.
- [The same three with rivers, ponds and ranges](seed_preview/clustered_34_36_grid.png). The [grid of 2.15](seed_preview/clustered_31_38_grid.png) shows them before.

| Part | Rule | Seeds 34, 35, 36: before -> now |
|---|---|---|
| Dry provinces | The hot band is split into provinces 2,000 to 3,400 blocks apart, each of one family; borders lie on the borders of biome areas. The family is picked to reach 50 % sand, 25 % red sand, 25 % terracotta and to suit the relief | Sand 40, 37, 26 -> 47, 51, 49 %. Red sand 22, 30, 32 -> 25, 22, 24 %. Terracotta 34, 31, 39 -> 25, 26, 25 %. Same family 1,000 blocks away: 37, 43, 39 -> 84, 73, 71 % |
| Families | Sand: desert, lush desert, desert canyon, oasis, spires, sandstone valley. Red sand: badlands, red oasis, ancient sands. Terracotta: eroded badlands, bryce canyon, painted mountains, wooded badlands, savanna badlands, white mesa | |
| Warm band | Hot land biomes cannot appear outside the hot band. Savanna badlands and white mesa move to the hot band; white mesa takes the flat ground of the terracotta provinces | Dry families in the warm band 11, 23, 22 -> 0 % |
| Ponds | Two side rivers with a pond leave at least 1,000 blocks of river apart, measured along the water through forks and links, and the ponds lie at least 700 blocks apart. Main rivers that end in a pond count too | River ponds 39, 52, 28 -> 27, 25, 19. Least distance along the river 316, 283, 448 -> 1,054, 1,114, 1,247 blocks. Rivers 213, 216, 136 -> 190, 195, 144 km |

**Why hot biomes were in the warm band.** The rarity solver gives some biomes a lower offset, and the game takes that as a bonus that also works outside their own climate box. Red oasis (0.21) and lush desert (0.23) against 0.27 for most warm biomes reach about 0.15 of temperature into the warm band. On the eight seeds 18 % of the warm band was foreign, nearly all of it hot. Still orange in the warm band, left there: savanna plateau (plain terracotta), granite cliffs and savanna slopes (granite).

**The ground does not follow yet (CNT-D7).** In all badlands kinds red sand only lies below y 74, higher up it is banded terracotta; Tectonic's land is higher almost everywhere. By top block hot land is now 43 to 45 % sand, 40 to 41 % terracotta and 2 to 5 % red sand, although the red sand biomes hold 22 to 26 %.

### 2.17 Survey of the land biomes (CNT-56)

Tables: [seeds 31 to 38 with the rules of 2.15](seed_preview/biome_survey_31_38.csv), [seeds 34 to 36 with the rules of 2.16](seed_preview/biome_survey_34_36.csv). Counted: 119 biomes that can lie on the surface, inside the border. Not counted: oceans, rivers and caves. "Present" = a patch of at least 200 x 200 blocks.

- Present per seed: 100 to 107 of 119 (31 to 38); 106, 102 and 105 on seeds 34, 35 and 36 now.

| Outliers | Biomes | Cause |
|---|---|---|
| Never on any of the eight | Shield clearing, valley clearing | They need valley floors of the old rivers (weirdness below 0.05). The new rivers replaced those; the lowest value on land is 0.22 |
| Rare islands | Mushroom fields, mirage isles, alpha islands (2), warped mesa; skylands (4) | The first five need the rarest sea class, 0.04 to 1.3 square kilometers per seed, often without land. The skylands float over the sea and each needs one band and one humidity class; the preview draws sea there. They were cut to 0.15 on purpose |
| Too cold | Snowy badlands, wintry forest | They start at temperature -0.73; the frozen band ends at -0.72 |
| Scarce, under 0.15 % of the land, or missing on some seeds | Ashen savanna, jungle mountains, siberian grove, snowy shield, amethyst canyon, flower forest, grove, glacial chasm and others | Narrow climate boxes; whether an area lands in one is chance |
| Too common, over 3 % | Siberian taiga 4.8, lush desert 4.1, red oasis 3.6, lavender forest 3.1 % (31 to 38) | Low offsets, as in 2.16. 39 % of the lavender forest lies in the frozen band. Red oasis is down to 1.3 % on 34 to 36 |

### 2.18 Next round: families, rare islands, volcanic biomes (CNT-57 to CNT-67; rules only, nothing drawn)

Every biome with its family, subgroup, own bands and today's share, height and spill: [biome_groups.csv](seed_preview/biome_groups.csv). Shares below are % of all land on seeds 34 to 36.

**Families.** Each climate band is split into provinces of one family, as the deserts are. Inside a province the subgroups follow the lie of the land: high ones on ranges and plateaus, low ones below.

| Family | Subgroups | Land now | Mostly in |
|---|---|---:|---|
| Savanna | Low: savanna, brushland, shrubland, hot shrubland, arid highlands. High: plateau, slopes, fractured, windswept, ashen | 5.9 | warm |
| Jungle | Low: jungle, sparse, bamboo, tropical, amethyst rainforest and canyon. High: rocky jungle, jungle mountains | 7.2 | warm |
| Forest | Broadleaf, conifer, high (forested highlands, windswept forest, cloud forest, haze mountain) | 15.0 | cold, temperate |
| Plains | Low: plains, steppe, yosemite lowlands, rocky shrubland. High: the highlands, meadow, shield | 9.4 | cold, temperate |
| Flower | Open: sunflower plains, blooming valley and plateau, lavender, moonlight and sakura valley. Wooded: flower forest, sakura grove, lavender forest, moonlight grove (CNT-D12) | 9.1 | cold, temperate |
| Swamp | One group per band | 2.0 | cold to warm |
| Rock | Stone, gravel | 5.8 | cold to warm |
| Snowy | Forest, flat | 10.6 | frozen |
| Ice | Flat: ice marsh, ice spikes. Extreme: frozen peaks and cliffs, glacial chasm, snowy slopes, snowy badlands | 4.8 | frozen |

Names and height do not match today: jungle mountains and fractured savanna lie at y 74, the lowest of their families, rocky jungle and savanna slopes at 151 and 156. The same goes for windswept forest, hills and savanna (76 to 79). The climate table puts them on the flattest erosion class, which was broken ground in vanilla. Their rows move to the high classes. Heights are those of the preview, which knows no overhangs or jagged ground.

**Shares.** Siberian taiga 4.7 -> 2, lavender forest 4.2 -> 1.5, lush desert 3.8 -> 2.5. Red oasis is at 1.3 already. The room goes to the scarce biomes, each at least 0.2.

**Cold curve.** Wintry forest and snowy badlands start at temperature -0.73, the frozen band ends at -0.72. It works as a switch: on frozen land below that value they take about 25 and 22 %, and siberian taiga falls from 13 to 2 %. So the size of the coldest zone sets the share: the northernmost 20 % of the frozen land gives each about 0.8 % of all land.

**What the scarce biomes need.** Share of the land that meets each need; all at once is what counts.

| Biome | Band | Humidity | Relief | Other | All at once |
|---|---|---|---|---|---:|
| Ashen savanna | warm, 17 % | dry to middle, 48 | mountains, 12 | one side of the ridge noise, 49 | 0.08 |
| Snowy shield | cold, 23 | dry, 24 | mountains, 12 | | 0.08 |
| Siberian grove | cold, 23 | wet, 14 | mountains, 12 | one side of the ridge noise, 49 | 0.02 |
| Amethyst canyon | warm, 17 | wet, 14 | flat, 6 | inland, 72 | 0.02 |
| Fractured savanna | temperate and warm, 39 | dry, 37 | flattest, 4 | inland, 72 | 0.10 |
| Jungle mountains | temperate and warm, 39 | middle to wet, 63 | flattest, 4 | inland, 72 | 0.17 |
| Flower forest | temperate, 22 | driest but one, 10 | not mountains, 78 | near the coast, 27 | 0.12 |
| Wintry lowlands | frozen, 17 | middle to wet, 63 | plain, 9 | inland, 72 | 0.12 |
| Birch taiga | temperate, 22 | middle, 45 | mountains, 12 | | 0.21 |
| Lush valley | cold, 23 | wet, 21 | flat, 6 | inland, 72 | 0.21 |
| Grove | frozen to temperate, 63 | middle to wet, 63 | mountains, 12 | many rivals | 0.45 |
| Glacial chasm | frozen, 17 | any | flat, 10 | inland, 72; comes in large pieces, so all or nothing | 0.91 |

Relief is the bottleneck nearly everywhere: mountains cover 12 % of the land and the flattest class 4 %. In a family province a biome needs only its band and its subgroup, which removes the humidity and ridge conditions.

**Rare islands.** Own family in the pictures: mushroom fields, mirage isles, warped mesa, the four skylands. Alpha islands are out of the survey and the maps.

- Room: sea more than 1,500 blocks from land is 0.7 to 15 square kilometers in the warm band and 4 to 8 in the hot one. "Far" is therefore the farthest free place, not a fixed distance.
- Size: small 250 to 450 blocks across, medium 450 to 800.
- Mushroom fields 1 to 2 per map, any band. Mirage isles 0 to 1, frozen to temperate. Warped mesa 0 to 2, warm and hot sea, twice as likely at the south border as at the north edge of the warm band.
- Skylands float at y 210 (winter 250), so they need no ground: 1 to 2 clumps per season, three quarters over deep sea, never two of one season in the same half of the map. Winter over frozen and cold sea, summer over warm and hot, spring and autumn over the rest.

**Volcanic.** 4.7 % of the land now.

| Biome | What it is | Now | Rule |
|---|---|---|---|
| Volcanic peaks, volcanic crater | Basalt and blackstone mountain; the crater has lava lakes, lava flows and magma | 0.9 and 0.2 %, on warm ranges | Up to one volcano island of 600 to 900 blocks with a crater on top, in warm sea, as far from the coast as possible. The ranges: CNT-D10 |
| Scarlet mountains | Blackstone and red crimsite peaks with snow | 0.5 %, y 198 | Northernmost peaks and small islands off the north coast, more often farther north |
| Basalt cliffs | Basalt columns, no animals | 0.45 %, y 131, a warm biome | Moves to the hot band: southernmost cliffs and peaks, a bonus on the south edge of the land, and small islands down to the border |
| Yellowstone | Conifer forest with acid pools, vents and magma | 2.1 %, a quarter of it outside the cold band | One or two pockets of about 0.5 square kilometers inside cold forest provinces |
| Caldera | The crater of Yellowstone: a sunken peak of cobbled deepslate with small lakes, the same vents, magma and sand, but no trees | 0.3 %, y 175 | The highest part of a Yellowstone pocket (CNT-D11) |
| Emerald peaks | A bare snowy summit of tuff, stone and deepslate with emerald ore in the open, no animals | 0.3 %, y 198 | One of the peaks of the cold and frozen ranges (CNT-D11) |

**Spill.** A biome spills where it lies in a band none of its climate rows reach.

| Band | Foreign land in the band now | Mostly |
|---|---:|---|
| Frozen | 14.1 % | lavender forest 8.9, yellowstone 3.0, moonlight grove 0.8 |
| Cold | 4.1 % | rocky shrubland 1.4, frozen cliffs 0.8, sakura grove 0.7 |
| Temperate | 7.2 % | lavender forest 2.9, amethyst rainforest 0.9, savanna 0.6, volcanic peaks 0.5 |
| Warm | 0.5 % | frozen peaks on high ranges |
| Hot | 0.1 % | not counted: white mesa and savanna badlands, moved there on purpose |

The amount allowed is CNT-D9.

**Clearings.** Shield clearing and valley clearing are treeless grass, dirt and stone with the same features in both. They filled the gap the old rivers left in mountain valleys. No structure, mob or crop depends on them alone; only one flower mix is their own (shield clearing). CNT-D13.

### 2.19 Heights, red oasis, high north (CNT-68 to CNT-78; nothing drawn)

![Average height of the land biomes](seed_preview/biome_heights.png)

Where this section and 2.18 differ, this one counts.

**Dropped needs.** Land that fits, before -> after: flower forest without the coast 0.12 -> 0.67 %, amethyst canyon without wet 0.02 -> 0.58 %, siberian grove without wet 0.02 -> 0.17 %. Siberian grove still needs mountains in the cold band, so it gains most from the high north.

**High north.** Mountain relief covers 11 % of the frozen and 12 % of the cold land now, about as much as in the temperate band (10) and less than in the warm one (15). Ground above y 170 is 7 and 9 %. Biomes that need it: siberian grove, snowy shield, snowy maple forest, grove, scarlet mountains, emerald peaks, caldera.

**Volcanic biomes.**

- Volcano island: up to one, in warm sea, as in 2.18. No volcanic peaks on the warm ranges.
- Jungle volcano: a rare small cone in jungle mountains. The highest points are a ring of volcanic peaks; inside it lies a narrow, deep crater.
- Yellowstone: on mountains of the cold band, always around a caldera. Tiny calderas inside it.
- Basalt cliffs: coast of the warm band, next to rocky jungle and jungle mountains, and beside the volcanoes.
- Emerald peaks and scarlet mountains: northernmost peaks and small northern islands.

**Clearings.** Shield clearing in cold and valley clearing in temperate forest provinces, at any height.

**Savanna.** Subgroups by what the ground is, for the audit:

| Biome | Ground | Average height now | Group |
|---|---|---:|---|
| Ashen savanna | Gravel, blackstone, smooth basalt; baobabs, small bushes | 159 | high |
| Savanna slopes | Granite and stone; baobabs | 156 | high |
| Savanna plateau | Plain terracotta | 134 | high |
| Windswept savanna | Grass, stone, coarse dirt | 79 | low now, high next |
| Fractured savanna | Grass, coarse dirt, stone; stone spikes, tall trees | 76 | low now, high next |
| Brushland | Grass, some sand; boulders, tall grass | 102 | low |
| Arid highlands | Grass, packed mud, coarse dirt; small cliffs, dead bushes | 98 | low |
| Savanna | Grass | 94 | low |
| Hot shrubland | Grass, coarse dirt, granite | 94 | low |
| Shrubland | Grass, coarse dirt, tuff | 89 | low |

**Badlands and red oasis.** Both share one surface rule with eroded and wooded badlands, savanna badlands and snowy badlands.

| | Badlands | Red oasis |
|---|---|---|
| From | Minecraft; the pack uses Terralith's copy | Terralith |
| Land, seeds 34 to 36 | 12.2, 5.2, 6.2 square kilometers | 0.6, 4.6, 5.6 |
| Average height | 130; 3 % lies below y 74 | 107; none below y 74 |
| Top block above y 74 | Banded terracotta | Banded terracotta |
| Top block below y 74 | Red sand | Red sand |
| Under it | Banded terracotta down to y 63, orange terracotta just below the red sand | The same |
| Meant by Terralith | The same as now | Red sand, red sandstone about 15 blocks deep |
| Plants | Dry grass, dead bushes, cactus, sugar cane | Palms, moss, moss carpet, lily pads, dripleaf, flowers, cactus, sugar cane |
| Other | Extra gold ore | Small lakes, clay, patches of plain terracotta, desert wells, fossils |
| Mobs | The usual monsters | Husks, fewer zombies, rabbits |

Red oasis has its own rule for red sand and red sandstone, but it also stands in the shared badlands list, which comes first and wins. Terralith's own file has the same order, so this is not a pack edit. It costs the oasis its plants as well: the palms stand only on red sand, moss or grass, and the moss needs red sand, red sandstone or plain terracotta. Taking red oasis out of the shared list brings all of it back (CNT-D7).

### 2.20 Expected heights by climate band (CNT-79 to CNT-87; an estimate, nothing drawn)

![Expected land heights by climate band](seed_preview/biome_heights_by_band.png)

Every biome with its height now and expected, its share now and its target: [biome_targets.csv](seed_preview/biome_targets.csv).

How it is worked out: the land heights of each band on seeds 34 to 36 are measured. In frozen and cold land mountains are raised to 25 % of the land, and a third of the rest is lifted by 30 blocks. Then each band is filled from its highest ground down: peaks, high subgroups, low subgroups, swamp and coast. Dunes and volcano cones are not in it.

| Change | Average height now -> expected |
|---|---|
| High savanna | 128 -> 158 (fractured 76 -> 146, windswept 79 -> 150) |
| High jungle | 128 -> 159 (jungle mountains 77 -> 150) |
| High forest | temperate 91 -> 131, cold 95 -> 130 |
| Stone in cold land | 124 -> 161 (windswept hills and spires 78 -> 138) |
| Yellowstone | 124 -> 153 |
| Badlands | 130 -> 169 |
| Red oasis | 107 -> 103 |
| Low forest, plains and flowers | 93 to 106 -> about 92 |
| Swamp | 91 to 94 -> 75 to 80 |

**Badlands.** Red sand up to y 90 instead of 74, which is 21 to 24 % of its land. Above it the terracotta grows to 1.5 times its height over the sea; the estimate does the same for eroded and wooded badlands (CNT-D26).

**Red oasis.** It leaves the shared badlands list. One rule stays: red sand on top, red sandstone below for about 15 blocks, at every height. It counts fully as red sand.

**Top blocks of the hot band**, estimated with these rules: sand 47 %, terracotta 28, red sand 12, other 13. Red sand stays behind because four fifths of the badlands is still terracotta (CNT-D28).

**Craters.** Volcanic crater biome in the middle, volcanic peaks around it. Floor 20 to 60 blocks below the rim; deeper where the crater biome reaches onto the inner walls. In-game check once it is built: walk one crater, note rim, floor and lava, and whether the crater biome covers the walls.

### 2.21 The clustered world, fifth round: families and heights (CNT-88 to CNT-97)

![Biome families of seeds 34 to 36](seed_preview/biome_families_34_36_round5.png)

![Rivers, ranges and climate lines of seeds 34 to 36](seed_preview/clustered_34_36_round5.png)

Share, area and patches of every biome: [biome_survey_34_36_round5.csv](seed_preview/biome_survey_34_36_round5.csv). The rules of 2.18 to 2.20 are built into the preview here. Biomes no longer come from the climate table: `layout.py` gives every climate band provinces of one family, and inside a province the height decides.

| | Tree line | Snow line | Above the tree line |
|---|---:|---:|---|
| Cold | y 138 | y 160 | Bare rock, then snowy summits |
| Temperate | y 156 | y 206 | Bare rock; jagged peaks on the highest summits only. No frozen peaks |

The lines waver by a few blocks. Frozen peaks was in the temperate band because the vanilla table has rows for it there.

| | Seed 34 | Seed 35 | Seed 36 |
|---|---:|---:|---:|
| Land biomes present | 111 | 113 | 111 |
| Missing | mirage isles, warped mesa | none | lavender forest, moonlight grove |
| Land above y 150, frozen, cold, temperate, warm, hot (%) | 26, 28, 13, 13, 10 | 19, 28, 13, 25, 20 | 22, 31, 15, 16, 30 |
| Sand, red sand, terracotta (% of land) | 11.0, 5.0, 5.4 | 7.9, 5.1, 4.4 | 8.9, 4.8, 4.9 |
| Swamp blobs | 2 | 3 | 2 |
| Basalt along the jungle coast (km) | 10.5 | 12.0 | 9.8 |
| Rivers now, round four (km) | 165, 190 | 166, 195 | 104, 144 |

- Spill between bands: none.
- High north: three regions with added ranges, two in the cold band and one in the frozen one. Coasts stay. Cold heights are then stretched by 1.12 to 1.21, until the cold band leads.
- Volcano island: one, off a jungle coast, cheaper the farther south, never past the middle of the hot sea.
- Headlands and islands come as close as 150 blocks to the border.
- Frozen band of seed 36: the search for the climate lines used to stop at the first line that did not fit. It now tries half the step, which gives 30 % of the land.
- Rivers are 13 to 28 % shorter than in round four: more high ground, less wet land. The river rules are already raised.
- Not in the pictures: dunes, plants, the ground blocks.

### 2.22 The clustered world, sixth round: wider border, islands, every biome (CNT-98 to CNT-103)

![Biome families of seeds 34 to 36](seed_preview/biome_families_34_36_round6.png)

![Rivers, ranges and climate lines of seeds 34 to 36](seed_preview/clustered_34_36_round6.png)

Share, area and patches of every biome: [biome_survey_34_36_round6.csv](seed_preview/biome_survey_34_36_round6.csv).

| | Seed 34 | Seed 35 | Seed 36 |
|---|---:|---:|---:|
| Land biomes present, of 113 | 113 | 113 | 113 |
| Land, % of the box; km² (round five) | 47; 298 (314) | 42; 272 (281) | 43; 274 (283) |
| Land per band, frozen, cold, temperate, warm, hot (%) | 13, 27, 27, 12, 21 | 14, 23, 22, 24, 17 | 11, 34, 22, 16, 17 |
| Land above y 150, same order (%) | 25, 27, 15, 11, 9 | 13, 30, 13, 27, 21 | 11, 30, 16, 17, 29 |
| Cutoff line that still touches land (%) | 6.4 | 7.5 | 8.1 |
| Closest land to the border (blocks) | 430 | 350 | 150 |
| Rivers (km), ponds at their ends | 179, 24 | 181, 29 | 125, 20 |
| Dunes (km²) | 6.7 | 4.8 | 4.5 |

- **Coast:** the pull on land now fades over 2,600 blocks inside the 500 blocks of sea (was 1,000), and large landmasses stop growing before that, so most coasts end by themselves. The land shapes differ from round five near the west and east coasts, on seed 35 too.
- **Islands:** where the pull has removed land, peaks of the same noise come back as small islands: at most two in each fifth of the map from north to south, 2,600 blocks apart, 350 blocks or more from the border and weaker toward it. The 150 blocks on seed 36 are a headland.
- **Their biomes:** first the special ones (volcanic peaks, scarlet mountains, emerald peaks, warped mesa, mirage isles, mushroom fields), then rare ones of the island's climate band.
- **Every biome:** only seed 34 needed a placed patch (moonlight grove). The smallest are volcanic crater 0.05 km², caldera 0.09, volcanic peaks 0.18.
- **Blobs** of swamp and flowers start only where the land has room for them.
- **Dunes:** Terralith's steep kind, on ancient sands and the low red sand of badlands. The foot is at ground level, crests are up to 42 blocks, 9 in the middle.
- **Rivers follow the biomes.** Moving one flower blob on seed 35 redrew the biomes around it and took its rivers from 126 to 181 km with the same ground, because more jungle and red sand came to lie where rivers are frequent. A later change to the biomes changes the rivers too.
- Spill between bands: 0.01 km² on seed 34, less on the others; rounding at the edge.
- Not in the pictures: plants and the ground blocks.

### 2.23 The clustered world, seventh round: basalt coasts and swamps (CNT-104, CNT-105)

![Biome families of seeds 34 to 36](seed_preview/biome_families_34_36_round7.png)

![Rivers, ranges and climate lines of seeds 34 to 36](seed_preview/clustered_34_36_round7.png)

![Basalt on the jungle coast](seed_preview/basalt_coast_34_36.png)

Share, area and patches of every biome: [biome_survey_34_36_round7.csv](seed_preview/biome_survey_34_36_round7.csv).

| | Seed 34 | Seed 35 | Seed 36 |
|---|---:|---:|---:|
| Land biomes present, of 113 | 113 | 113 | 113 |
| Swamp family, % of land (sixth round) | 3.1 (1.3) | 4.3 (1.4) | 3.6 (2.2) |
| Swamp blobs, warm and temperate | 2, 2 | 2, 3 | 2, 2 |
| Jungle coast with a thin strip (%) | 64 | 64 | 64 |
| Thin strips, thick patches (km²) | 0.45, 1.39 | 0.41, 1.36 | 1.05, 1.27 |
| Rivers (km), ponds at their ends | 198, 22 | 172, 23 | 120, 19 |

- **Thin strips** are 40 to 60 blocks wide and touch the water. The ground is raised to 6 to 20 blocks above the sea; where the coast is already higher it stays, so the middle height is y 77 to 83. The ground behind is not changed.
- **The old strips** measured the distance to the sea on a grid of 40 blocks and stopped at 7 to 11 km of coast.
- **Swamps** are 2.0 to 2.9 km² each (was 1.6 to 2.2), at least 2,800 blocks apart, still better at a coast.
- **What else moved:** coast, ground and climate lines are those of 2.22. The biomes were dealt again where swamps came or went. The same biome as in 2.22 on seed 35: frozen 82 %, cold 59, temperate 38, warm 59, hot 90.

**Most common and rarest** (mean of the three seeds, % of land; the middle biome has 0.6):

| Most common | % | Rarest | % |
|---|---:|---|---:|
| Desert | 4.5 | Volcanic crater | 0.02 |
| Taiga | 3.6 | Volcanic peaks, gravel beach | 0.09 |
| Forest | 3.6 | Caldera, snowy beach | 0.11 |
| Plains | 3.5 | Mirage isles, snowy badlands, white cliffs | 0.17 |
| Red oasis | 2.9 | Mushroom fields | 0.19 |
| Forested highlands | 2.7 | Warped mesa | 0.20 |
| Old growth spruce taiga | 2.4 | Moonlight grove, snowy shield | 0.21 |

Skylands float and are not counted. What stands out is CNT-D36.

### 2.24 Size of the world on disk

Measured with `worldsize.py` on two saves of this pack: a finished chunk takes 9 to 10.5 KB at sea and 9 to 14 KB on land, Distant Horizons adds 1.8 to 3.6 KB. The 6.3 KB in [plan_server_world.md](plan_server_world.md) section 5 are too low.

| Border 16,000 x 40,000, all chunks generated | |
|---|---:|
| Chunks | 2,500,000 |
| Overworld | about 28 GB (24 to 31) |
| Distant Horizons | 4 to 9 GB |
| Together | 28 to 40 GB |

An estimate: the preview is not a world. Nether, End and what players build come on top.

### 2.25 The clustered world, eighth round: shores, sands, warm band (CNT-106 to CNT-110)

![Biome families of seeds 34 to 36](seed_preview/biome_families_34_36_round8.png)

![Rivers, ranges and climate lines of seeds 34 to 36](seed_preview/clustered_34_36_round8.png)

![Basalt on the jungle coast](seed_preview/basalt_coast_34_36_round8.png)

Share, area and patches of every biome: [biome_survey_34_36_round8.csv](seed_preview/biome_survey_34_36_round8.csv). All 113 land biomes are on all three seeds.

| % of land, round seven -> now | Seed 34 | Seed 35 | Seed 36 |
|---|---:|---:|---:|
| Warm band | 11.8 -> 15.7 | 23.9 -> 26.8 | 16.4 -> 18.9 |
| Temperate band | 27.4 -> 24.3 | 22.1 -> 20.8 | 21.7 -> 20.3 |
| Cold band | 26.7 -> 25.8 | 23.2 -> 21.7 | 33.7 -> 32.6 |
| Beach | 0.3 -> 1.5 | 0.4 -> 1.6 | 0.4 -> 1.7 |
| Gravel beach | 0.1 -> 0.8 | 0.1 -> 0.8 | 0.1 -> 0.7 |
| Snowy beach | 0.1 -> 0.8 | 0.1 -> 0.7 | 0.1 -> 0.7 |
| White cliffs | 0.1 -> 0.3 | 0.1 -> 0.3 | 0.3 -> 0.4 |
| Red oasis | 3.3 -> 0.8 | 2.8 -> 0.6 | 2.6 -> 0.8 |
| Ancient sands | 1.5 -> 3.0 | 1.5 -> 2.6 | 1.2 -> 2.2 |
| Desert | 5.6 -> 3.6 | 3.5 -> 2.6 | 4.3 -> 2.6 |
| Sandstone valley | 0.3 -> 1.1 | 0.2 -> 0.9 | 0.4 -> 1.0 |
| Desert spires | 0.5 -> 0.9 | 0.3 -> 0.7 | 0.3 -> 0.4 |
| Desert oasis | 0.6 -> 0.7 | 0.4 -> 0.6 | 0.4 -> 0.6 |
| Moonlight grove | 0.1 -> 0.4 | 0.2 -> 0.4 | 0.3 -> 0.4 |
| Painted mountains | 0.1 -> 0.4 | 0.2 -> 0.4 | 0.4 -> 0.4 |
| Basalt cliffs | 0.6 -> 0.5 | 0.6 -> 0.5 | 0.9 -> 0.4 |
| Rivers (km) | 198 -> 180 | 172 -> 142 | 120 -> 85 |

- **Basalt:** strips on 41, 41 and 39 % of the jungle coast, 20 blocks wide with some stretches of 40. They run into three or four thick patches of 0.3 to 0.45 km²; before there were five to eight smaller ones.
- **Low coasts** (ground under about y 84) get beach, gravel beach or snowy beach, 50 to 140 blocks wide. The ground there falls to y 65 to 77. No beach lies behind a basalt strip.
- **High coasts** of the cold and the temperate band get white cliffs, raised to at least y 79 to 93; stony shore stays in the temperate band and went from 0.6 to 0.2 %. White cliffs no longer grow on bare mountain tops.
- **Warm band:** moved starting lines had no use, because a line only jumps from one strait to the next: either nothing changes or a whole continent does (16 to 20 %). Now the line may go around a piece of land of the wanted size, on the cheapest way, so along necks and ranges. Frozen and hot keep their lines.
- **Biomes dealt again:** the families take other places where a band changes its shape. On seed 35 jungle and savanna changed sides; the same biome as in 2.23 is on 18 to 55 % of its land, by band.
- **Snowy badlands** stay at 0.1 to 0.3 %; they were in CNT-D36 but not in the answer.

### 2.26 The clustered world, ninth round: sides on seed 35 (CNT-111 to CNT-114)

![Biome families of seeds 34 to 36](seed_preview/biome_families_34_36_round9.png)

![Rivers, ranges and climate lines of seeds 34 to 36](seed_preview/clustered_34_36_round9.png)

Share, area and patches of every biome: [biome_survey_34_36_round9.csv](seed_preview/biome_survey_34_36_round9.csv). All 113 land biomes are on all three seeds.

| % of land, round eight -> now | Seed 34 | Seed 35 | Seed 36 |
|---|---:|---:|---:|
| Swamp and orchid swamp | 1.6 -> 1.2 | 2.6 -> 2.0 | 1.8 -> 1.4 |
| Painted mountains (round seven) | 0.4 -> 0.2 (0.1) | 0.4 -> 0.3 (0.2) | 0.4 -> 0.7 (0.4) |
| Moonlight grove (round seven) | 0.4 -> 0.4 (0.1) | 0.4 -> 0.4 (0.2) | 0.4 -> 0.5 (0.3) |
| Lavender forest | 0.4 -> 0.2 | 0.8 -> 0.2 | 1.0 -> 0.4 |
| Rivers (km) | 180 -> 181 | 142 -> 156 | 85 -> 102 |

- **Seed 35:** savanna lies in the west and jungle in the east again; the provinces are weighed by how far east or west they lie. The wish works on that seed only.
- **Painted mountains** share the bare tops of the badlands with badlands and wooded badlands, **moonlight grove** shares the wooded flower patches of the cold band with lavender forest: 6, 5 and 3 patches of one, 2 to 4 of the other.

### 2.27 Reference worlds, and eight new seeds in flat colors (CNT-115, CNT-116)

**References for structures:** [reference_seed_34.npz](seed_preview/reference_seed_34.npz), [reference_seed_35.npz](seed_preview/reference_seed_35.npz), [reference_seed_36.npz](seed_preview/reference_seed_36.npz), written by `refworld.py` from round nine (commit bbffb1c77). They do not change with later rounds.

- One point per 20 blocks, rows from north to south, columns from west to east; `z0`, `x0`: the middle of the first cell.
- `biome` (number in `names`), `height`, `band` (0 frozen to 4 hot), `lake`, `sky` (skylands above that cell, 0 = none).
- `river`: points (z, x) of all rivers one after another; `river_start`: where each one begins.

![Rough look at seeds 39 to 46](seed_preview/quick_seeds_39_46.png)

Made with `quick.py`: the rules of round nine on coarse ground (one point per 50 blocks), without rivers, about ten minutes for eight seeds. Cold and frozen are all the low land of those bands. The temperate sea is painted lukewarm, the frozen one cold. Shores take the color of the land behind them. Flower (also the jungle ones, 4 to 7 % of the land) and volcanic biomes (volcanic peaks, crater, caldera, basalt cliffs, yellowstone; 1 to 1.5 %) have their own colors (owner, 2026-12-31); special is what remains: rare islands and skylands. Scarlet mountains and emerald peaks are stone (CNT-117).

**Flat colors (CNT-118),** for every map that paints kinds of land. Colors: [map_kinds.csv](seed_preview/map_kinds.csv), column `rough_color` (`color` holds the soft ones of 2.28); kind of each land biome: column `map_kind` in [biome_groups.csv](seed_preview/biome_groups.csv). In this order:

1. Sea by climate band, whatever its biome or depth: frozen and cold -> cold ocean, temperate and warm -> lukewarm ocean, hot -> warm ocean.
2. Land takes the `map_kind` of its biome.
3. Forest, plains and cold in the cold band -> cold, in the frozen band -> frozen. All other kinds keep their color there.
4. `land behind` (beach, snowy beach, gravel beach, stony shore) takes the color of the nearest land that is not a shore.
5. Skylands are drawn last, as special.

Flat means one color per kind: no shading by height, no lighter or darker variants. For structure work the maps of 2.28 take its place.

| Seed | Land (%) | Frozen, cold, temperate, warm, hot (% of land) |
|---|---:|---|
| 39 | 41 | 21, 12, 21, 27, 19 |
| 40 | 50 | 16, 14, 27, 19, 24 |
| 41 | 45 | 15, 22, 25, 25, 13 |
| 42 | 42 | 16, 13, 36, 15, 20 |
| 43 | 41 | 23, 19, 20, 13, 25 |
| 44 | 36 | 20, 17, 22, 16, 25 |
| 45 | 38 | 10, 24, 28, 24, 13 |
| 46 | 41 | 15, 19, 27, 20, 19 |

- All 113 land biomes are on every one of the eight.
- Shares after round ten (2.29). Before it, some bands of 39, 40, 42 and 43 were very small.

### 2.28 The map tool: simple and full, overlays, sections (CNT-119)

`tools/world_map.py` draws the clustered worlds from their saved layers (`--help` lists everything). It replaces `clustered_34_36_round9.png` and the bright structure maps.

| Picture | Command after `python3 tools/world_map.py` |
|---|---|
| [Simple](seed_preview/map_simple_34_36.png) | `34 35 36 --show +climate` |
| [Full](seed_preview/map_full_34_36.png) | `34 35 36 --style full --show +climate` |
| [Wilderness, full colors, heights](seed_preview/map_wilderness_34_36.png) | `34 35 36 --style full --show +wilderness +contours +peaks --hatch 'wilderness=/'` |
| [Only some families in color](seed_preview/map_keep_34_36.png) | `34 35 36 --keep jungle swamp --hatch 'swamp=/,#e8dca8'` |
| [One section, finer ground, wilderness cross hatched](seed_preview/map_section_35.png) | `35 --at 4500 11000 --size 3200 --step 4 --show +wilderness +contours +peaks --hatch wilderness=x 'flower=.,#ffffff'` |

- **Colors:** full has the color of every biome ([map_colors.csv](seed_preview/map_colors.csv)). Simple has one color per kind ([map_kinds.csv](seed_preview/map_kinds.csv), `color`): the average of its biomes by land share, a little lighter and clearer. Flower, volcanic and special are set by hand, because their averages are a muddy gray-green.
- **Overlays:** relief, contours, peaks, coast, mountains, rivers, lakes, ponds, climate, sky, wilderness, settled, border. Each is a transparent picture of its own in `tools/.world_map/` (not tracked), drawn again only when its data, code or options change. `--split` writes them out one by one.
- **Gray:** `--void` turns kinds, families, subgroups or biomes gray, `--keep` everything else. Gray land has no relief. Ranges, water, climate and height lines are drawn only on the land that keeps its color.
- **Climate lines** are for the biome work: off unless `+climate` is given, never on pictures for structures.
- **Hatching:** `--hatch NAME=PATTERN[,color][,gap][,width]` over kinds, families, biomes, `wilderness`, `settled` or `sea`. Patterns: `/` `\` `-` `|`, crossed `x` `+`, dots `.`; doubled (`//`, `xx`) they lie twice as close.
- **Sections:** `--at` and `--size` enlarge a part of the saved layers. `--step` works out its ground anew from the pack's noises, and joins it to the saved heights. Biome borders, rivers and climate lines stay those of the saved layers.
- `--step` runs `detail.py` in the noise programs' folder, whose path is in `tools/.world_map/source.txt`.
- **Worlds:** seeds 34 to 36 are the approved ones of 2.27 (`seed_preview/layers/`); they are drawn when no seed is given, 39 and 45 as soon as they have layers. `--trial` takes the layers of the structure maps, which hold the larger mushroom islands (STP-D15) and seeds 47 to 49.
- [Settled areas from close up](seed_preview/map_settled_35.png): `35 --at -1000 11000 --size 5600 --show +wilderness +settled +contours --hatch 'settled=/,#ffe228' 'founding=x,#ffe228'`. The map of all three seeds is drawn by `python3 tools/structure_map.py regions 34 35 36`.
- Wilderness and settled regions come from `tools/structure_map.py`; the values are in [structure_map_rules.json](seed_preview/structure_map_rules.json), `regions.wild`.

Wilderness (CNT-126 to CNT-128, CNT-130), worked out on the 20-block cells of the layers. The shares overlap.

| Rule | Value | Share of the land, seeds 34, 35, 36 (%) |
|---|---|---:|
| Listed biomes (STP-31, STP-36), swamps (CNT-130) and frozen land that is not open | | 36, 40, 38 |
| Mountain ranges | From the ridge down to 30 % of the height between foot and crest, at most 900 blocks out | 42, 44, 48 |
| Fast change of height | 30 blocks or more within 100 blocks | 23, 26, 28 |
| Steep coasts | Land 26 blocks or more above the sea at the shore, and a fast change of height; other coasts stay open | 7, 9, 10 |
| Above the snow line | y 185 frozen, 175 cold, 206 temperate; none in warm and hot | 6, 5, 7 |
| Basalt biomes | Always | 1, 1, 1 |
| Flat patches left open inside it | 0.05 km2 or more, 13 blocks or less of change within 100 blocks | 2, 1, 1 |
| Frozen land left open (share of the frozen land) | 85 % flat ground (14 blocks or less within 100) in the 220 blocks around; down to 55 % near a mountain range, fading out over 2,000 blocks; pieces of 0.3 km2 or more | 13, 33, 26 |
| **All wilderness** | | **60, 65, 69** |

Every lake is wilderness up to its shore. Small islands are wilderness up to their coast. Settled areas: 2.30.

### 2.29 Round ten: small climate bands, skylands away from spawn, seeds for previews (CNT-120, CNT-121, CNT-125)

**Climate bands** (`TAKE` and `take()` in `bounds.py`). A band with less than three quarters of its least share takes a piece of the next continent, from the neighbor with more to spare. The line looks for necks and ranges. If the continent is solid, it crosses from one coast to the other. The neighbor keeps at least 88 % of its own least share. Share of the land, frozen to hot:

| Seed | Before (%) | Now (%) |
|---|---|---|
| 39 | 29, 4, 14, 33, 19 | 21, 12, 21, 27, 19 |
| 40 | 16, 29, 11, 19, 24 | 16, 14, 27, 19, 24 |
| 42 | 16, 7, 42, 9, 26 | 16, 13, 36, 15, 20 |
| 43 | 23, 19, 20, 9, 29 | 23, 19, 20, 13, 25 |

Seeds 34 to 36, 41 and 44 to 46 had no band that small, their lines are the same as before.

**Skylands** (`skies()` in `layout.py`). The farther north or south of spawn, the likelier a place, the likelier a second group of its season, and the larger the group, all growing evenly. East or west makes no difference. Each season stays in its climate bands, and groups still look for open sea. Average of 96 trial draws on six seeds, in square kilometers of skyland per 100 of open sea:

| Blocks north or south of spawn | 0 to 5,000 | 5,000 to 10,000 | 10,000 to 15,000 | 15,000 to 20,000 |
|---|---:|---:|---:|---:|
| Before | 0.58 | 0.58 | 0.31 | 0.57 |
| Now | 0.12 | 0.44 | 0.56 | 1.10 |

**Seeds for grid previews** from the next one on: 34, 35, 36, 39 and 45. 39 and 45 are not worked out in full yet (owner: not now). Once their layers are in `seed_preview/layers/`, `world_map.py` draws them too when no seed is given.

[Seeds 39 to 46](seed_preview/quick_seeds_39_46.png) show the new climate bands. Their skylands come from a first, weaker version of the rule.

### 2.30 Settled and founding areas (CNT-127, CNT-129 to CNT-131)

![Wilderness, settled and founding areas of seeds 34 to 36](seed_preview/structure_regions_34_36.png)

`settle()` in `tools/structure_map.py`, on 20-block cells; values in [structure_map_rules.json](seed_preview/structure_map_rules.json), `regions.settled`. The land of the swamp and mushroom villages is chosen before, by its own search (STP-70).

- **Start:** at water. A river junction counts most (1.0), then a river mouth (0.95), a lake (0.85), a group of rivers (up to 0.8), a shallow coast (0.6) and a single river (0.45). No start in a swamp.
- **Growth:** the cheapest ground first, until the cost or the size of the area is used up. Distance costs more the farther it is from the start. Slopes cost with the square of their height change and from 60 blocks ahead, so the edge stays off the foot of a hill. Climbing, height above or below the start, wooded land and river crossings cost too. Shallow coasts are cheap.
- **Holes:** bumps of 9 blocks or more between neighboring cells and 40 blocks around them, 60 blocks around a lake, 90 blocks around the middle of a pond, river forks, broad water. Wilderness stays out in any case.
- **Large areas** are placed first, where the land carries most, and grow at 60 % of the cost. At most 4 per world and 2 per climate band; hot land counts 0.4 in the choice, frozen land 0.
- **Distance to the next area:** 1,000 blocks for a large one, 550 moderate, 400 small. A landmass of 14 km2 or more without a settled area is preferred, and so is a type the world does not have yet.

| Seeds 34, 35, 36 | Frozen | Cold | Temperate | Warm | Hot |
|---|---|---|---|---|---|
| Large, 2.1 to 5.4 km2 | 0, 0, 0 | 0, 0, 2 | 2, 0, 1 | 1, 2, 0 | 1, 1, 0 |
| Moderate, 0.5 to 1.5 km2 | 0, 0, 0 | 1, 1, 1 | 4, 4, 3 | 2, 3, 2 | 1, 1, 1 |
| Small, 0.1 to 0.5 km2 | 2, 2, 2 | 8, 6, 9 | 7, 5, 5 | 2, 2, 2 | 3, 2, 2 |

Settled land in all, swamp and mushroom villages included: 9, 9 and 7 % of the land.

**Type** (`types()`): one per settled area. Swamp and mushroom areas come from their own search. Areas in the frozen and the cold band are frozen and cold. Every other area takes the type that most of its land has: forest and plains temperate, sand desert, red sand red desert, terracotta terracotta, savanna dry, jungle wet.

| Type | Areas, seeds 34, 35, 36 | km2 |
|---|---:|---:|
| Temperate | 13, 9, 9 | 13.3, 4.2, 5.9 |
| Desert | 2, 3, 2 | 4.8, 4.1, 1.5 |
| Red desert | 1, 0, 0 | 0.2, 0, 0 |
| Terracotta | 2, 1, 1 | 0.7, 0.2, 0.2 |
| Dry | 2, 4, 2 | 2.6, 9.1, 1.5 |
| Wet | 3, 3, 2 | 1.6, 1.1, 0.4 |
| Cold | 9, 7, 12 | 2.6, 1.8, 8.4 |
| Frozen | 2, 2, 2 | 0.4, 0.8, 0.6 |
| Swamp | 2, 4, 2 | 0.8, 1.4, 1.0 |
| Mushroom | 3, 3, 3 | 0.9, 0.8, 0.7 |

**Founding area** (`founding()`): where a settlement or a meta structure may start. It lies inside the settled area and has its type. It is the land within 100 blocks of a river, 140 blocks of the hole around a lake or pond, and 180 blocks of the coast. It keeps 40 blocks off the edge of the settled area, except at the water. Where that gives less than 18 % of an area, its strips get wider, up to three times. Swamp and mushroom areas below 18 % use their middle instead, and so does any other area that stays below about 5 %. It covers 28, 26 and 27 % of the settled land.

### 2.31 The largest settlements (CNT-132, CNT-134, CNT-136)

![Settled areas and largest settlements in the south of seed 35](seed_preview/structure_metas_35.png)

`metas()` in `tools/structure_map.py`, values in [structure_map_rules.json](seed_preview/structure_map_rules.json), `metas`. On the maps only: the game still uses its random grid. All points: [structure_meta_points.csv](seed_preview/structure_meta_points.csv). Measured sizes of settlements, forts and camps, 16 tries each: [structure_footprints.csv](seed_preview/structure_footprints.csv) (`structure_map.py footprints`; vanilla's villages need `structure_render.py vanilla` once).

**Size limit.** A chunk looks 8 chunks around itself for structures that reach into it. A meta structure therefore keeps its parts within 7 chunks of its start chunk: 15 x 15 chunks, 240 blocks. The villages of a town with villages are structures of their own, 4 to 6 chunks from the town and up to 8 chunks in reach: 29 x 29 chunks, 464 blocks in all.

| Order | Settlement | Box in chunks | Where | Seeds 34, 35, 36 |
|---:|---|---|---|---:|
| 1 | Town with 1 to 3 villages | 29 x 29 | Settled areas of 1 km2 or more, biggest first, one per 3 km2 and at most 2 each | 9, 6, 5 |
| 2 | Fortified town with ruins or camps | 15 x 15 | Settled areas of 0.5 km2 or more, one each, beside a town only where its box fits | 9, 10, 7 |
| 3 | Village under siege | 15 x 15 | One in a settled area, three remote, each in another climate; only villages that reach 80 blocks or less | 4, 4, 4 |
| 4 | Castle (45 x 42 blocks) | 4 x 4 | Up to 2 on small temperate islands (STP-69), 3 in deep wilderness, 1 on another island; temperate and warm band | 5, 5, 5 |
| 5 | Fort: bastille (99 x 99 blocks), forts of Towns & Towers (up to 44 x 35) | 8 x 8, 4 x 4 | 6 in deep wilderness, 4 on islands, 3 remote; at most 3 of one kind | 12, 13, 13 |

- **Best chunk:** the one whose largest box holds the most settled land; founding land counts twice. At least 70 % of the box has to be settled.
- **Start:** halfway from the best chunk to the nearest water in the box, on the nearest founding land where the anchor may stand, 40 blocks or more from the water. No water in the box: as close to the best chunk as possible. Best chunk on water: beside it, away from the water. Water is sea, lakes, ponds and rivers above ground.
- **Deep wilderness** is 300 blocks or more inside the wilderness; high ground first. **Islands** have 0.02 to 3 km2. **Remote** is open country outside the wilderness. Islands and remote spots lie 500 blocks or more from settled land. The ground under the footprint has to be level.
- **Climate bands** (STP-62): Iberian structures only in the temperate and warm band, rustic ones only in the cold and temperate band. Plains and forest grow in several bands, so the biome lists alone do not keep them apart (`bands` in the rules).
- **Savanna** (CNT-137, CNT-138): the fortified village, the Mediterranean and Iberian village and the wooded badlands camp. All of them: [savanna villages](renders/structures/savanna_villages.png).
- Villages with watchtowers, plain villages and all other structures come after these.

### 2.32 Streets of the towns (CNT-135)

![Streets and houses of the towns of seed 35](seed_preview/structure_streets_35.png)

Also [seed 34](seed_preview/structure_streets_34.png) and [seed 36](seed_preview/structure_streets_36.png). `tools/structure_paths.py`, drawn by `structure_map.py streets <seeds>`, values in the rules file, `paths`. A trial of how the towns should build, not the game's way today.

The pieces are the town's own puzzle pieces, joined as the game joins them. The game takes any piece that fits. Here every street piece that fits has a price from the ground under it, and cheap ones win more often:

| Ground | Price per block |
|---|---:|
| Founding area | 0.7 |
| River, as a bridge of planks, at most 64 blocks long | 0.8 |
| Settled area | 1 |
| Open land | 2 |
| Wilderness | 5 |
| Lake or sea | 8, never more than 15 % of a piece |

- Slopes above 12 % cost more, as do streets close together and turns on a bridge. Streets lean toward the nearest water.
- **Path budget:** 1,000 for a town with villages, 800 for a fortified town, 250 for a village under siege. The 46 towns of the three seeds get 899 to 1,730 blocks of street (middle 1,246) and 17 to 42 houses (middle 30); the same towns get about 310 to 380 blocks and 14 houses in the game today. 31 of them have a bridge. A town that uses less than 60 % of its budget is tried again, up to 4 times.
- **Order:** streets, then their ends, then houses. A street that ends over water is taken away. Houses need dry ground that rises 10 blocks or less, and each kind comes once before one comes twice.
- **Surface:** by climate and size, section 2.33.
- **Bridges** exist in the game already: Towns & Towers and vanilla turn street blocks over water into planks. The fortified villages have no such rule and need one.
- **Heights** count for the choice only: price of slopes, houses on ground that rises 10 blocks or less. The pieces themselves are laid flat: no steps in the streets, no height per house, no cutting or filling. The ground in the 15 x 15 chunk box rises 11 blocks for the middle town, 21 at most. Heights and water come from one value per 20 blocks, so small bumps are missing.
- **For the game:** the choice by price and the budget need Java in the jigsaw placement of Creative Worldgen; pavement and bridges are processor lists.

### 2.33 Street surface by climate and size (CNT-139)

![Proposed street surface of every climate and size](renders/structures/street_surfaces.png)

A trial on the maps, values in the rules file, `paths`: `surface` (blocks and their weights) and `gaps` (share of the edge blocks left out: small 40 %, medium 20 %, large none). The picture is drawn by `tools/structure_paths.py`.

| Size | Streets | Villages |
|---|---|---|
| Small | Trodden: dirt path, coarse dirt, mud | under 300 blocks of street; on the maps villages under siege |
| Medium | Gravel, cobblestone, packed mud | 300 to 800 blocks, most villages |
| Large | Paved: bricks and cut stone | over 800 blocks: towns with a path budget |

- Climate is the type of the settled area (2.30), so one village has one surface. Bridges keep planks.
- Today every village has a surface of its own, whatever its size: [village_streets_today.csv](seed_preview/village_streets_today.csv). Over water 15 of the 25 villages with streets lay planks; these do not: desert, fortified desert village, fortified village, mediterranean, swedish, forest, jungle, meadow, old growth taiga, sunflower plains.
- Desert and red desert are the weak spots: sandstone on sand hardly shows, the mixes with mud brick and granite look spotted.
- For the game: a step after the pieces are placed that swaps the street blocks, or one processor list for each climate and size. It meets `structure-rates-and-groups #10` (STP-66: street patterns swapped between villages); both should be one table.

### 2.34 Sea depth by the gap between continents (CNT-140)

Approved as drawn (CNT-141); not in the generator yet: [today and trial, seeds 34 to 36](seed_preview/ocean_depth_trial.png).

The gap at a point is its way over water to the nearest continent plus the way to the second nearest. Land from 2 km² on counts as a continent; smaller islands only have shallow water around them.

| Gap | Deep sea | Share of the gap that is deep, mean of twelve worlds |
|---|---|---:|
| Thin, under about 700 blocks | None | 0 % |
| Average, 700 to 2,100 | The middle third, so a strip | 31 % |
| Far, over 2,100 | Everything more than 700 blocks from a shore, so blobs | 44 % |

- The three cases run into each other without a step, and the lines bend by about 10 %. Patches under 0.15 km² are left out.
- Deep share of the sea: 19 % -> 54 %; away from the border (1,500 blocks) 11 % -> 38 %. CNT-27 wanted 45 to 50 % for normal worlds.
- Most of the rise is along the outer coasts, where no continent lies opposite: the far rule makes them deep from 700 blocks on, up to the border. CNT-33 wanted them shallower; CNT-140 allows more.
- The widths 700 and 2,100 are approved (CNT-141). Middle width of the gaps on seeds 34 to 36: 1,500 to 2,500 blocks.
- To build: `seafloor()` in `bounds.py`, which also sets the floor height.

### 2.35 Straight coasts (CNT-142)

[Seed 35 before and after](seed_preview/coast_bend_35.png).

**Why they were there.** Not from Minecraft's land noise: 3 % of its coast is straight (stays within 12 blocks of a line for 400 blocks). Three of our own steps cut land away afterwards:

- **Straits and breaks between continents** (`cracks()`, `rift()` in `bounds.py`). Their sides have no bends shorter than about 700 blocks, and they cut so steeply that the whole drop lies within one 50-block step. The coast then follows the cut and the 50-block grid instead of the land noise. The volcano's east shore was the side of such a strait, 600 blocks long. With these cuts 9 to 12 % of the coast is straight.
- **The border limit** (`limit()`): a floor of 520 blocks that it often reaches, straight along x = 7,500.
- **Strips of land left between two cuts**, two or three cells wide, drawn as dotted diagonal lines.

**What is done.** One last step on the finished world (`structures_src/bend.py`): strips up to 100 blocks wide that join nothing turn into sea, then the whole map is bent in waves of 480 and 210 blocks by about 60 blocks. Coasts, heights, biomes, climate lines, rivers and ponds move together.

| Seeds 34, 35, 36 | Before | After |
|---|---|---|
| Shores running exactly north-south or east-west for 500 blocks or more | 7, 11, 17 | 1, 0, 0 |
| The same for 300 blocks or more | 61, 68, 92 | 8, 15, 11 |
| Longest | 840, 1,260, 880 blocks | 620, 480, 480 |
| Land | 47.1, 43.1, 43.5 % | 47.0, 42.8, 43.3 % |

- Continents, rivers, ponds and the share of each climate band stay the same.
- **Why not in the cuts themselves:** tried with short waves on every cut. The coasts came out as good, but climate lines and biomes are worked out from the coast, so they were dealt anew: temperate land 22 -> 30 %, the volcano on another island, two lands joined.
- **In the game:** a shift of x and z in front of the land, climate and river fields, as Minecraft's own shift noise does. The strips need the cuts to meet without a gap. Row: `biomes #44`.
- **Craters stay round** (CNT-143): the bend stops at the volcano's crater and at calderas and comes back over the next 280 blocks. All three volcano craters have the shape they were made with, 97 to 99 % a circle or oval. Two small calderas in the mountains, one each on seeds 35 and 36, were made lopsided and stay so. The picture above still shows the skewed crater.
- Only the saved layers of seeds 34 to 36 are bent. Older pictures of these seeds, the topographic maps and `world_map.py --step` still show the world before this step, mostly less than 150 blocks off, 240 at most.

## 3. Changing it

In Creative Worldgen, as one step between Minecraft's continent function and Tectonic's curve, so that all users of the number (Tectonic, Terralith's arches and
islands, biomes) see the same coasts:

1. A small constant lowers the number: 57 -> 53 % land in C, 50 % in D, which also reads the noise at 85 % size. This alone would need only a data file.
2. The links need code, because a single place cannot know that it lies on one. The land is worked out on a coarse grid of 50 blocks per region, the links are
   found in it, and there the number is lowered smoothly to shallow sea. The result per region is kept in memory.
3. The islands (2.5) are worked out in the same regions, after the links. The swell may raise the sea floor and sink small islands, but never lowers
   open sea: a trial that did had 1 to 6 % of the map in the range of the rare islands and far more deep sea (CNT-11).
4. The ground is raised by 4.3 blocks (RIV-115, [plan_rivers.md](plan_rivers.md) section 8): the game builds it that much lower than all maps of this plan show it. The step goes into the height (`offset`), not into the land number.

- Each region must come out the same, whichever chunk asks first. Test: the same area generated in two orders.
- The cost is not known yet; it is measured before anything else, chunk generation with and without.
- The curve keeps today's mix of coast, inland and mountains, and the rare ocean islands. The bottom of a cut is a shallow strait, not deep sea.
- Rivers and mountains come from other noises: a mountain range that crossed a link now ends at the strait.

To expect:

- Existing worlds get hard edges where old and new chunks meet. For new worlds only.
- Biome shares move little: about 3 % of the map turns from land to sea.
- The biome balancing works from `/dumpclimate` samples. After the change: a new dump, then a restart.

## 4. The offset for a chosen seed

A list in Creative Worldgen's config, shipped with the pack: seed, x, z. A new world whose seed is in the list gets that place at 0, 0. All other seeds stay
as they are.

- **Where:** when the overworld is set up (`RandomState`), the seed is known. The climate noises (land, height zones, rivers, temperature, humidity) then read
  their place moved by x, z, the wobble of `shift_x` and `shift_z` included, and the link step of section 3 too.
- **The offset is stored in the world when it is created.** Later edits to the list do not touch existing worlds, and a world made before a seed was listed keeps
  its terrain. Otherwise an update of the config would tear a running world apart.
- **No cut-off world is needed.** New chunks fit as long as the mod stays in the pack, as with Tectonic and Terralith.
- 0, 0 stays the center for the End, world border, Chunky, Distant Horizons and strongholds, so the limit of plan_seed_preview.md 4.2 is gone.
- Small local detail (exact hills, caves, trees) and structures are not moved but made anew at 0, 0. The preview tool uses the same list.

Tried first with data files only (a fixed distance for every seed), moved by -4,500, 10,800: land and sea were the same at 99.6 % of a million points. The other
0.4 % lie at coasts: Minecraft moves every coast by a few blocks with a wobble noise, and data files cannot move the wobble itself. The code can, so
nothing differs any more.

## 5. Rivers: what places them

Row: `biomes #35`. A river runs where one noise, the ridge noise (`minecraft:ridge`), crosses zero. Nothing flows: there is no source and no mouth, and a line that
crosses zero closes on itself, which is why there are rings and loops.

| Mod | File | What it does to rivers |
|---|---|---|
| **Tectonic** | `minecraft:noise/ridge` | **Where they run.** Waves twice as long as Minecraft's and Terralith's: half as many rivers, about twice as far apart |
| **Tectonic** | `minecraft:overworld/offset` | **The bed.** Ground 59 at the line, 63 to 67 at 0.05, 70 to 86 at 0.1: about 4 blocks of water, about 35 to 40 blocks wide |
| **Tectonic** | `minecraft:overworld/ridges` | **None on the surface in the mountains.** Where the erosion noise is within 0.25 of zero the ridge value jumps over zero, so there is neither bed nor river biome |
| **Tectonic** | `underground_river/*` | Tunnels in y 48 to 76 there instead, along the same line. Switch `underground_rivers` in `config/tectonic.json` |
| **Terralith** | the biome list | River biome (normal, frozen, warm) where the ridge value is within 0.05. Its own ridge noise is overruled by Tectonic's |
| Creative Worldgen | `BiomeLayoutTuner` | Nothing: the balancing leaves rivers alone |
| The pack's `noise_settings` | sea level 63 | The water height |

Upgrade Aquatic, Creative Delight and Immersive Weathering only decorate river banks. No other mod moves rivers.

Measured on 10,000 x 10,000 blocks of seed 9, along the river line on land: 67 % open water, 27 % under mountains, 6 % dry. A third of the open water is not
river biome but swamp, yellowstone, oasis and others.

What can be tuned:

| Wish | Change | Side effect |
|---|---|---|
| More or fewer rivers | length of the noise's waves | hills beside rivers and the biome variants move too, since they read the same noise. Mountain chains and coasts stay: they come from other noises |
| Straighter or more winding | strength of the small waves | as above |
| Wider, narrower, deeper | the points of the curve near the line, and the 0.05 of the biome list | none |
| Fewer rings | code: drop small closed loops, as the thin land links are cut | none on other terrain |
| Surface rivers through mountains | the jump in `minecraft:overworld/ridges` and the curve | deep valleys through the chains; the tunnels go |
| Rivers alone, nothing else moved | a river noise of its own, read by curve and biome list | most work; all wishes above then work without side effects |

## 6. Dunes

Row: `biomes #36`. **The pack has none today.** Tectonic's setting `desert_dunes` is on, but with Terralith installed Tectonic loads another terrain curve that has no dunes
in it, and it sets Terralith's own dunes to nothing. The world dump agrees: its depth values fit the curve without dunes (spread 0.022) and not the one with them (0.094).

![Two kinds of dunes](seed_preview/dunes_two_kinds.png)

| | Tectonic | Terralith |
|---|---|---|
| Shape | long, low ridges in winding pairs, flat ground between | steep hills with sharp crests |
| Height | up to 15 blocks | up to about 75 blocks; lifts the whole desert by 40 to 50 |
| Distance between crests | about 200 to 300 blocks | about 200 to 400 blocks |
| How it is made | added to the ground height | a body of its own, standing on sand at sea level |
| Where, by its own rule | hot, flat, inland, away from rivers | hot, moderately flat, inland |
| Share of the map on the 16 new seeds | 0.14 % | 1.3 %, but nine tenths of it under the sea |

Neither rule reaches most deserts (1.5 % of the map), so the pack needs its own (CNT-15):

- Two dune biomes, one with low ridges and one with steep hills. The dunes follow the biome's climate range and fade out toward rivers, coasts, mountains and other biomes.
- They lie next to each other in the biome list: same hot and dry climate, one on each side of a single value, so that one mostly borders the other.
- Pure sand biomes today: `minecraft:desert` 0.16 % of the map, `terralith:ancient_sands` 0.06 %. Both would need a larger share, taken from the other hot
  biomes by the biome balancing. The dunes take only data files.

## 7. New water: lakes, routes, ponds (CNT-14)

| Picture | Shows |
|---|---|
| [rivers_compare.png](seed_preview/rivers_compare.png) | Today and new, the same 10,000 x 10,000 blocks |
| [rivers_new.png](seed_preview/rivers_new.png) | Four of the 16 seeds, 20,000 x 20,000 blocks each |
| [17](seed_preview/rivers_seed_17.png), [18](seed_preview/rivers_seed_18.png), [19](seed_preview/rivers_seed_19.png), [20](seed_preview/rivers_seed_20.png) | Four new random seeds, one large picture each (CNT-21) |

![Rivers today and new](seed_preview/rivers_compare.png)

Working model outside the game (`continents_src/route.py`). In this order, on the 50-block grid of the links and islands:

1. **Ground:** continents, mountains and hills as now (CNT-16). Today's river valleys are taken out by keeping the ridge value away from zero.
2. **Lakes:** one try per 1,500 x 1,500 blocks, at the lowest of six random places. Chance 62 %, times the biome (swamp 1.6, cold 1.25, most 1, mountains 0.35,
   savanna 0.3, deserts and badlands 0.06, beaches 0), times a slow random field from 0.25 to 1.9 that makes regions with few and with many. 70 to 260 blocks in
   radius. Islands of 0.3 to 12 square kilometers get tries of their own, one per 900 x 900 blocks, with a lake that fits the island.
3. **River mouths:** on every landmass from 9 square kilometers, unevenly spaced: 900 to 2,500 blocks apart.
4. **Route:** the cheapest way (Dijkstra) to a coast at least 3,000 blocks away. A step costs 1 on low ground, more with height (about 40 times at 160), much more near the
   coast, 0.15 in lakes, and a random share for bends. Of all coasts reached, the one with the lowest cost per distance wins.
   A river that comes closer to another coast than to its target runs out there, and it ends at the first touch of the sea. A river is cancelled when, apart from 600 blocks at each
   mouth, more than 12 % of it lies within 450 blocks of the coast, or when it never gets 650 blocks inland.
5. **Failures:** 20 % give up on the sea from the start, as does every river whose way costs more than 9 times flat ground: they go to the nearest lake or river, or
   inland to a pond at the lowest, flattest place of the last half. 36 % of the others stop at 30 to 80 % of their way (22 % of those bound for a lake or river):
   most dry up, the rest end in a pond.
6. **Branches:** wherever there is room, up to 2,000 blocks long: to a pond, a lake, or drying up. At least 850 blocks between two forks, and 500 from the coast. The end lies
   at least 600 blocks from other rivers on the grid. Branches can have branches.
7. **Dry ends:** the river thins out and does not come back. The end stays at least 350 blocks clear of all other water, and nothing branches off its second half.
8. **Drawn line:** wide curves of 1,300 to 2,400 blocks. A river that reaches another one ends there and merges; a branch that would return to its own river is dropped.
   Going near another river costs extra, and a curve that turns toward one is drawn again, flatter if needed.
   A branch that hits another river, or comes within 500 blocks of one more than 900 blocks from its fork, is cancelled.
9. **Ponds:** random, with biome and region as for lakes but a chance that grows with height (3.5 times at 120, 6 times at 170). At least 650 to 1,000 blocks apart, never in or
   beside a lake.

Measured inside the picture frames on the four seeds of `rivers_new.png`, in brackets on the four new seeds:

| | New | Today |
|---|---|---|
| Rivers per square kilometer of land | 0.41 km (0.40); 0.55 (0.44) before the rules of CNT-26 | about 1.4 km open water (seed 9 part) |
| How rivers and branches end | 20 from sea to sea, 53 join another, 16 in a lake, 40 in a pond, 25 dry up | rings and dead ends |
| Under ground higher than 100 / 110 | 13 to 21 % / 9 to 16 % of the length | |
| Within 450 blocks of the coast, mouths left out | 1.4 % of the length (1.3 %; 15.7 % before) | |
| Within 700 blocks of another river, 900 blocks away from any join | 2.8 % of the length (1.8 %; 6.0 % before); no crossings | |
| Nearest other fork or join, 10 % / median | 650 / 1,180 blocks (750 / 1,150; 180 / 730 before) | |
| Lakes | 44 to 53 per frame, 1.2 to 2.6 % of the land; on 64 of 149 islands of 0.3 to 12 square kilometers | few |
| Ponds per square kilometer | 0.76 above 110, 0.28 below; the next pond is about 1,030 blocks away (median) | |

"Before" is the version of CNT-21 on the new seeds.

In the game:

- One landmass is one unit: its lakes and rivers are worked out the first time a chunk of it is needed, then kept. The seed and the landmass decide the random
  numbers, so the order of chunks does not matter. The sea of at least 1,000 blocks around large landmasses keeps the units apart.
- The bed is today's (59 at the middle, banks as in section 5), by distance from the route. River biome in the bed, through the ridge value the biome list reads.
- River water stands at sea level 63 everywhere, so a route through high ground needs a gorge up to about 110 and a tunnel above that (CNT-23). Lakes on a route stand at 63 too; others may lie higher.
- Hills and biome variants keep the ridge noise and stay where they are.

## Order

| Step | What | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | Choose the strength: D, strong (CNT-9) | owner | nothing to build | done | |
| 2 | The link step in code, its speed, and the same result in any order; a loaded game against the preview | agent | no | not run | step 1; Creative Worldgen free (other session); free test machine |
| 2b | Lakes, river routes and ponds in the same regions (section 7); dunes with their two biomes (section 6) | agent | no | not run | step 2 |
| 3 | Offset list, stored per world; a listed, an unlisted and an old world | agent | no | not run | step 2 |
| 4 | New `/dumpclimate`, biome balancing | agent | no | not run | step 2 |
| 5 | Scan of seeds for a good continent anywhere; the chosen one goes into the list | agent, owner | no | not run | steps 3 and 4; preview tool |

Land and sea of an 80,000 x 80,000 map take 0.15 seconds outside the game, so step 5 can go through thousands of seeds before the game measures biomes for the best ones.

## Running changes

- 2026-12-30: plan written; sheets drawn with a program outside the repo. The seed in the world dump is rounded: `7379340783510277000` is really
  `7379340783510276805` (`biomes #33`).
- 2026-12-30: CNT-4 to CNT-6: size and coast shape stay, links are cut, offset as a config list. Second round of sheets (2.2).
- 2026-12-30: CNT-7: C is the base; six seeds at a wider range, setting D, and the source of the links (2.3, 2.4).
- 2026-12-30: CNT-8: clumped islands (2.5). The programs behind the pictures: [continents_src](seed_preview/continents_src/README.md).
- 2026-12-30: CNT-9 to CNT-11: D and strong chosen; 16 new seeds in biome colors (2.6).
- 2026-12-30: CNT-12, CNT-13: what places the rivers (5), dunes (6).
- 2026-12-30: CNT-14, CNT-15: rivers as routes between seas, after lakes (7); two dune biomes (6).
- 2026-12-30: CNT-16 to CNT-20: mountains stay as today; more pond branches, dry ends, merging and spacing of rivers, ponds on high ground, lakes on islands (7).
- 2026-12-30: CNT-21 to CNT-23: 1.5 times the rivers, four new seeds as large pictures, larger continents for a check (2.7), dune biomes and tunnels chosen.
- 2026-12-30: CNT-24 to CNT-26: slightly larger continents chosen, gradual sea with 35 % deep (2.8), no rivers along the coast, branches farther apart (7).
- 2026-12-30: one seed in detail, seed 21 (2.10). CNT-27: 47 % of the ocean biomes deep (2.8).
- 2026-12-30: seed 22, an unpicked random seed, drawn as the baseline for the world bounds (2.11).
- 2026-12-30: CNT-28 to CNT-32: the clustered world, drawn on seed 22 (2.12).
- 2026-12-30: CNT-33 to CNT-39: larger continents, wide temperate band, deep pools, wet land with more rivers; four seeds in detail (2.13).
- 2026-12-30: CNT-40 to CNT-48: random west-east breaks and cracks, climate lines that follow straits and ranges, desert and jungle rivers, Warm Ocean in the south; eight seeds (2.14).
- 2026-12-30: CNT-49 to CNT-51: climate lines on the ridge or at sea, biome areas that end at ranges, water and (softly) rivers, rivers before biomes; the eight seeds drawn again (2.15).
- 2026-12-30: CNT-52 to CNT-56: dry provinces, no hot biomes in the warm band, pond offshoots spread along the rivers, on seeds 34 to 36 (2.16); survey of the land biomes (2.17). Open: CNT-D7, CNT-D8.
- 2026-12-30: CNT-57 to CNT-67: rules for families, rare islands and volcanic biomes, needs of the scarce biomes, spill per band (2.18). Nothing drawn. Open: CNT-D7, CNT-D9 to CNT-D14.
- 2026-12-30: CNT-68 to CNT-78: height chart of all land biomes, what badlands and red oasis are made of, high north, volcanoes, clearings, no spill (2.19). Nothing drawn. Open: CNT-D7, CNT-D15 to CNT-D25.
- 2026-12-30: CNT-79 to CNT-87: expected heights by climate band and target shares (2.20). Nothing drawn. Open: CNT-D26 to CNT-D35.
- 2026-12-30: CNT-88 to CNT-97: families, tree and snow line, swamp and flower blobs, volcano island, basalt coasts; seeds 34 to 36 drawn with them (2.21). No open questions.
- 2026-12-31: CNT-98 to CNT-103: border 16,000 wide, softer coast limit, islands from the land noise, cold tree line 156 and snow line 175, dunes in the preview, every land biome on seeds 34 to 36 (2.22). No open questions.
- 2026-12-31: CNT-104, CNT-105: thin basalt strips along the jungle coast, more swamps in the temperate and warm bands (2.23); size of the world on disk (2.24). Open: CNT-D36.
- 2026-12-31: CNT-106 to CNT-110: fewer and thinner basalt coasts, shores by band, red oasis and desert smaller, a slightly larger warm band (2.25). No open questions.
- 2026-12-31: CNT-111 to CNT-114: painted mountains and moonlight grove by weight, smaller temperate swamps, savanna west and jungle east on seed 35 (2.26). Open: CNT-D37.
- 2026-12-31: CNT-115, CNT-116: seeds 34 to 36 kept as reference worlds for structures, eight new seeds in flat colors (2.27). Open: CNT-D38.
- 2026-12-31: CNT-117, CNT-118: scarlet mountains and emerald peaks drawn as stone, flat colors written down for the structure maps (2.27). Open: CNT-D38.
- 2026-12-31: CNT-119: map tool with a simple and a full look, separate overlays, gray families and finer sections (2.28). Open: CNT-D38.
- 2026-12-31: CNT-120 to CNT-125: small climate bands take a piece of the next continent, skylands away from spawn, seeds 39 and 45 pinned for previews (2.29); map tool: darker gray, lines only on kept land, climate lines on request, hatching (2.28). No open questions.
- 2026-12-31: CNT-126: wilderness over whole mountain ranges, steep land and steep coasts, land above the snow line and basalt, with flat patches left open (2.28). No open questions.
- 2026-12-31: CNT-127, CNT-128: settled areas from river junctions, lakes and coasts, in three sizes by climate band, with holes (2.30); lakes wilderness up to the shore, flat frozen land open (2.28). No open questions.
- 2026-12-31: CNT-129 to CNT-131: swamps wilderness, wider holes, ten types of settled areas, founding area along rivers, lakes, ponds and coasts (2.28, 2.30). No open questions.
- 2026-12-31: CNT-132, CNT-133: starts of the largest settlements with their size limits, measured footprints (2.31); region map in full color, settled areas pale. Open: CNT-D39.
- 2026-12-31: Iberian and rustic structures keep to their climate bands (STP-62); three forts changed type, no point moved.
- 2026-12-31: CNT-134 to CNT-137: towns start between the chunk with the most settled land and the nearest water, more castles and forts, streets with bridges and a path budget (2.31, 2.32), more villages in savanna. Open: CNT-D40.
- 2026-12-31: CNT-138, CNT-139: desert village and badlands village out of savanna, street surface by climate and size as a trial (2.33). Open: CNT-D40.
- 2026-12-31: CNT-140: sea depth by the gap between continents, trial on the saved layers (2.34). Row: `biomes #43`. Open: CNT-D40, CNT-D42.
- 2027-01-01: CNT-141: sea depth of 2.34 approved. Next: `seafloor()` of the generator (`biomes #43`). Open: CNT-D40.
- 2027-01-01: CNT-142: straight coasts explained and removed with a last step that bends the finished world; layers of seeds 34 to 36 replaced (2.35). Row: `biomes #44`. Open: CNT-D40.
- 2027-01-01: CNT-143: craters keep their round shape in the bend; layers of seeds 34 to 36 replaced again (2.35).
