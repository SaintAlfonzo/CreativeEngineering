<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Rivers and streams that follow the ground (2026-12-31)

**Type:** plan ([layout.md](todo/layout.md) type b). Streams and rivers that run downhill from high ponds and lakes, and sea level rivers that stay on
low, flat ground. It takes over the water rules of [plan_continents.md](plan_continents.md) section 7 (CNT-14 to CNT-41); land, ranges, climate and biomes stay there.
Row: `biomes #35`. Open decisions: [plan_rivers_decisions.md](plan_rivers_decisions.md).

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| RIV-1 | "an eval temperate continent of a seed focused on about 1kx1k with mountains, plains, forests, cliffs etc. generate me a topo map of this area and i will tune the visual for further use" | Section 1; the look is tuned in `seed_preview/topo_style.json` | 2026-12-31 | chat 2026-12-31 |
| RIV-2 | "draw the vanilla river placement and current river plus mountain ranges placement using the current overlay settings" | Section 2 | 2026-12-31 | chat 2026-12-31 |
| RIV-3 | "integrate rivers with the different height terrain to prevent all from cutting down to sea level" | Goal of this plan | 2026-12-31 | chat 2026-12-31 |
| RIV-4 | "downward flowing streams starting from high starting ponds and merging/following terrain as they go" | Kind 1: streams | 2026-12-31 | chat 2026-12-31 |
| RIV-5 | "smoother downward flowing larger rivers from high starting lakes that merge into ponds/lakes and have streams split off" | Kind 2: large rivers | 2026-12-31 | chat 2026-12-31 |
| RIV-6 | "sea level rivers should still flow between coasts and sea level lakes, but have much higher cost to cutting through higher terrain, a high priority to follow flat ground, and a higher chance to punch underground rivers through mountains/sharp increases in terrain than cut valleys through medium terrain" | Kind 3: sea level rivers. Changes CNT-23 (open gorge up to y 110, tunnel above) | 2026-12-31 | chat 2026-12-31 |
| RIV-7 | "investigate other mods that add these features, investigate the content and changes they make and rules they apply, integration w/ existing world gen" | Section 4 | 2026-12-31 | chat 2026-12-31 |
| RIV-8 | "Mix" (answer to RIV-D1) | Most rivers cross the plains at ground level and fall to the sea near the coast. A few main rivers per continent stay at sea level from coast to coast, in a wide gentle valley or a tunnel | 2026-12-31 | AskUserQuestion 2026-12-31 |
| RIV-9 | "mountain lakes create flowing rivers, which will connect with the sea level rivers/lakes when possible" | Section 5 | 2026-12-31 | AskUserQuestion 2026-12-31 |
| RIV-10 | "flowing streams are created from mountain ponds or by splitting off above sea level rivers (flowing or still). flowing streams can flow into or out of other flowing streams and into ponds/lakes/flowing_still_rivers/sea level rivers" | Section 5 | 2026-12-31 | AskUserQuestion 2026-12-31 |
| RIV-11 | "streams can have 2+ arms that split off and rejoin later, and some may continue on without rejoining" | Section 5 | 2026-12-31 | AskUserQuestion 2026-12-31 |
| RIV-12 | "'springs' or small water sources in high places that wouldnt support a pond, coming from a rocky mount/crack with magma bubble columns buried under it should be investigated and added later" | Later, a row of its own: `biomes #38` | 2026-12-31 | AskUserQuestion 2026-12-31 |
| RIV-13 | "underground rivers should have a low cost to splitting off and following mountain ranges, or to create a short split off through steep terrain on a coast to connect to an ocean" | Section 5 | 2026-12-31 | AskUserQuestion 2026-12-31 |
| RIV-14 | "use the line look, do light coloring based on the steepness of the terrain . use a 4x4k view" | Section 1; replaces the 1,000 x 1,000 view of RIV-1 (answers RIV-D7) | 2026-12-31 | chat 2026-12-31 |
| RIV-15 | "when flowing, rivers will prefer to run north to south" | Section 5: a lower cost toward the south, for rivers and streams above sea level | 2026-12-31 | chat 2026-12-31 |
| RIV-16 | "drop the color from the topo for now, draw high line granularity so steep portions are much darker with obvious contrast between steepnesses" | Section 1; replaces the coloring of RIV-14 | 2026-12-31 | chat 2026-12-31 |
| RIV-17 | "dont include dark every 20, draw to every 2 blocks with very thin lines and only darken local peaks", "increase resolution if needed" | Section 1. Read as: the tops of hills and ranges are dark, everything else has even thin lines | 2026-12-31 | chat 2026-12-31 |
| RIV-18 | "try every 3 blocks for the render" | A line every 3 blocks instead of 2 | 2026-12-31 | chat 2026-12-31 |
| RIV-19 | "id like to use the streams reflowing design for flowing water" | Section 7. A height planned for every column, ordinary spilling over steps, banks and pools. Design from its public docs, changelogs and the paper it names; its jar is not read (section 4). Answers RIV-D2 | 2026-12-31 | chat 2026-12-31 |
| RIV-20 | "the stream/water mod will ultimately be its own that implements sea level rivers, underground rivers, flowing streams, flowing rivers, elevated static rivers (can still have current, but water blocks not flowing), waterfalls, and lake/pond/spring sources. each of the features i listed should be built on its own in the mod, and look to the other mods for guidance/understanding if needed" | A mod of its own, Creative Streams. Answers RIV-D3 | 2026-12-31 | chat 2026-12-31 |
| RIV-21 | "rivers and streams will be a multistep process, starting with drawing the sea level rivers, and high lake and pond sources" | Order, step 4 | 2026-12-31 | chat 2026-12-31 |
| RIV-22 | "moving surface and push. only sea level rivers should be still for now" | Flowing water moves visibly and pushes, on level ground too. Read together with RIV-25: sea level rivers have a still surface and the weakest push | 2026-12-31 | AskUserQuestion 2026-12-31 |
| RIV-23 | "every tweak to water blocks in this mod should be implemented in their own water block, river or stream water (identical to water in as many ways as possible, always converted to vanilla water on pickup) to avoid integration issues with other mods using water" | Section 7 | 2026-12-31 | AskUserQuestion 2026-12-31 |
| RIV-24 | "elevated flat rivers with current are ok, but flowing rivers at shallowest curve should be more common w/ the downward carve flowing rivers get" | On nearly level ground a river gets a gentle fall of its own by cutting its bed down along the way; dead level stretches are the exception | 2026-12-31 | AskUserQuestion 2026-12-31 |
| RIV-25 | "sea level rivers have smallest current, these rivers flow towards spawn when possible. elevated rivers have current based on height and size. lakes have current near their outlet, and ponds have the same to a smaller effect" | Section 7. RIV-15 (north to south) stays for water above sea level | 2026-12-31 | AskUserQuestion 2026-12-31 |
| RIV-26 | "underground rivers should have strong currents that slow boat travel significantly in 1 direction, these should follow mountain ranges instead of toward spawn, split offs to create enterances and exits to coasts and sea level rivers are common" | Section 7, with RIV-13 | 2026-12-31 | AskUserQuestion 2026-12-31 |
| RIV-27 | "flowing water should push bobbers, increase bite chance based on speed, and change fish bubble behavior to follow; stardew fishing freezes bobber in place for minigame" | Section 7 | 2026-12-31 | AskUserQuestion 2026-12-31 |
| RIV-28 | "every water with current, based on current speed, extend to ie waterwheel. mark a note to integrate ie waterwheel as a latergame electricity wheel and update its texture to look more advanced and require more metal" | Create and Immersive Engineering wheels turn by the speed of the current. The later wheel: `engineering-recipes #9` | 2026-12-31 | AskUserQuestion 2026-12-31 |
| RIV-29 | "pack world, open interface, endless generation made later by cutting and simplifying logic that wont be adapted from the pack world" | Section 7 | 2026-12-31 | AskUserQuestion 2026-12-31 |
| RIV-30 | "y 95" | Sea level rivers: open valley up to there, tunnel from there up. Replaces y 110 of CNT-23 | 2026-12-31 | AskUserQuestion 2026-12-31 |
| RIV-31 | "Mixed by terrain" | Valley sides 1 in 4 on open plains, up to 1 in 2 near hills and forest | 2026-12-31 | AskUserQuestion 2026-12-31 |
| RIV-32 | "give me 20, 30 and 40 k renders, in several different rolls (3x3)" | Section 6; the number itself is RIV-D8 | 2026-12-31 | AskUserQuestion 2026-12-31 |
| RIV-33 | "Natural hollows, deepened" | High lakes and ponds; section 6 | 2026-12-31 | AskUserQuestion 2026-12-31 |
| RIV-34 | "rivers have a higher cost to go underground of highlands (not mountains), and should prioritize going around" | Section 6: a tunnel costs 22 per block in highland, 7 in mountains. Mountain = high ground within 350 blocks of a range line | 2026-12-31 | chat 2026-12-31 |
| RIV-35 | "id like the 4kx4k continent from before, and 2 more from 2 other seeds, to each have 3 seperate river rolls with these current rules in the topo render developed for it" | Section 6, three pictures | 2026-12-31 | chat 2026-12-31 |
| RIV-36 | "i like 1 per 20k, frozen rivers should be less common (40k)" | One river per 20 km2 of land, per 40 km2 of frozen land. Answers RIV-D8 | 2026-12-31 | chat 2026-12-31 |
| RIV-37 | "keep temperate for the 3 seeds now, other climate tuning will be later and based on temperate" | The trial stays in the temperate band; other bands later, starting from its values | 2026-12-31 | chat 2026-12-31 |
| RIV-38 | "id like rare huge lakes to be possible, but keep a normal cap" | Cap 600 blocks. A hollow between 600 and 2,000 wide has a 12 % chance to stay one lake | 2026-12-31 | chat 2026-12-31 |
| RIV-39 | "rivers and streams shoulnd be placable in survival, in creative a body of water can be updated with a creative tool attacking a body of water (river or stream builder, glint on blue/green recolored stick)" | Section 7; `biomes #39` | 2026-12-31 | chat 2026-12-31 |
| RIV-40 | "lets just use seed 34 for now" | Section 6.0: only seed 34 until the rules stand | 2026-12-31 | chat 2026-12-31 |
| RIV-41 | "underground rivers should have a low cost to start at points where mountain ranges meet oceans" | Section 6.0 | 2026-12-31 | chat 2026-12-31 |
| RIV-42 | "underground rivers should have a lower cost to split off, even lower if it is a shorter connection between a lake/ocean/surface river/other_underground_river_or_close_enough_to_loop" | Section 6.0 | 2026-12-31 | chat 2026-12-31 |
| RIV-43 | "redo the lakes to match closer to reach generation, and update top with the real impact of the basins" | Section 6.0. Read as: lakes like the real generation, and their basins cut into the topographic map | 2026-12-31 | chat 2026-12-31 |
| RIV-44 | "rivers that route out to the ocean at cliffs (and running as surface rivers up to it) can be placed as waterfalls if the height is too high to cut down" | Section 6.0: a river above sea level that reaches the coast at y 73 or higher falls into the sea; below that it is cut down | 2026-12-31 | chat 2026-12-31 |
| RIV-45 | "waterfalls should generate whenever a river flowing cant flow downward smoothly, and are very steep water blocks rolling over each other like a steep stream" | Sections 6.0 and 7: everywhere along a flowing river, not only at the coast | 2026-12-31 | chat 2026-12-31 |
| RIV-46 | "with a note to add shear and overhand waterfalls later" | Later: `biomes #40`. Read as: sheer and overhanging | 2026-12-31 | chat 2026-12-31 |
| RIV-47 | "underground rivers should mostly connect to surface level lakes and rivers" | Section 6.0: links to the coast or between tunnels never outnumber those to lakes and rivers | 2026-12-31 | chat 2026-12-31 |
| RIV-48 | "mark a note to add underground rivers that start at sea level and connect to lakes straight at their level if possible or turn up near the end to connect to the bed of the lake (and flood the end of the river tunnel)" | Later, after elevated static rivers: `biomes #41` | 2026-12-31 | chat 2026-12-31 |
| RIV-49 | "underground rivers should sometimes surface and run at a 45 degree angle upward straight and surfacing as a sea level river to connect to other sea level rivers or lake edges directly. these wait on elevated static rivers" | Later: `biomes #41`; depth of such a tunnel: RIV-D10 | 2026-12-31 | chat 2026-12-31 |
| RIV-50 | "the visualizations should include anything but sea level water now" | Read as "should not include anything but": maps with still water only (`--static`), confirmed by RIV-53 | 2026-12-31 | chat 2026-12-31 |
| RIV-51 | "underground rivers should be allowed to meander a decent amount near the ridgeline, especially if to connect to another body through a different method, as long as the vertical seperation is still mountainous/highlands" | Section 6.0 | 2026-12-31 | chat 2026-12-31 |
| RIV-52 | "i like the underground rolls of a and b. the only issue i see in these is the small underground river on roll b, branches can be short but individual underground rivers must be much longer" | Section 6.0: rolls 1 and 2 of seed 34 are the reference; an underground river that touches no other is at least 800 blocks long | 2026-12-31 | chat 2026-12-31 |
| RIV-53 | "dont include the mountain lakes or ponds, or the flowing rivers until the static water is finished" | Maps show still water only (`--static`); confirms the reading of RIV-50 | 2026-12-31 | chat 2026-12-31 |
| RIV-54 | "climbing rivers should only climb in highland biomes, up to flat rivers on tall flat ground" | Section 6.0. Replaces the climb to a sea level river in RIV-49 and answers RIV-D10: the tunnels stay at sea level | 2026-12-31 | chat 2026-12-31 |
| RIV-55 | "dont include waterfalls and elevated rivers in the previews" | Maps show water at sea level only: sea, lakes, rivers, underground rivers (`--static`) | 2026-12-31 | chat 2026-12-31 |
| RIV-56 | "in the future, these elevated rivers will only come from flowing rivers at height that level out when they path through flatt land, and these flowing rivers will come from elevated lakes" | Section 7: lake above sea level -> flowing river -> still river on flat ground. No still river starts from a tunnel | 2026-12-31 | chat 2026-12-31 |
| RIV-57 | "the 'climbing' rivers just refers to the tunnel path; the water flows downward at a 45 degree angle, with current flowing downward and toward the downward tunnels as well" | Section 7: a tunnel drains a still river down into an underground river | 2026-12-31 | chat 2026-12-31 |
| RIV-58 | "the underground river part itself must be at least half the length of the southwestern most under river to spawn, and elevated still rivers can only attatch to already existing under rivvers" | Section 6.0: that river is 868 blocks long, so at least 434; replaces the 800 of RIV-52. Branches may still be short | 2026-12-31 | chat 2026-12-31 |
| RIV-59 | "mark a note to investigate very slow wavelike currents in the ocean for anything not in motion toward spawn" | `biomes #42`. Read as: what does not move by itself drifts toward spawn | 2026-12-31 | chat 2026-12-31 |
| RIV-60 | "give me a rough group of 10x10k seeds (6 seeds) to preview this generation with" | Section 6.0, seeds 34 to 36 and 47 to 49 | 2026-12-31 | chat 2026-12-31 |
| RIV-61 | "all sea level lakes, large to medium, should spawn from the real terrain building instead of placed" | Section 6.0: the land value of the terrain is lowered there, nothing is placed | 2026-12-31 | chat 2026-12-31 |
| RIV-62 | "id like rolls to look like the middle where a large and a small lake connect through sea level rivers with some frequency" | Section 6.0: a large lake without company gets a smaller one nearby in 65 % of cases, and lakes link to each other first | 2026-12-31 | chat 2026-12-31 |
| RIV-63 | "elevated lakes, even slightly above sea level, are placed as features later" | Not drawn; replaces "a lake on a river's way is cut down to sea level" | 2026-12-31 | chat 2026-12-31 |
| RIV-64 | "surface lakes should spawn before surface rivers, as surface rivers should route between surface lakes and seas" | Section 6.0, order of work | 2026-12-31 | chat 2026-12-31 |
| RIV-65 | "placed lakes should look like the generated ones in shore and bed patterns" | For the elevated lakes, when they are built: same noise for shore and bed | 2026-12-31 | chat 2026-12-31 |
| RIV-66 | "dont place ponds yet" | None placed; natural basins under 120 blocks wide are not drawn as water | 2026-12-31 | chat 2026-12-31 |
| RIV-67 | "seed 48 has a river that curves around a bay and gets cutoff at the sharp curve, this river should have canceled earlier" | Section 6.0: a river that comes within 400 blocks of the sea ends there | 2026-12-31 | chat 2026-12-31 |
| RIV-68 | "underground vs part covered river is important for generation, but not for the decision making now. make all underground rivers purple in visuals" | One color and one legend entry, `tools/topo_map.py` | 2026-12-31 | chat 2026-12-31 |
| RIV-69 | "surface lakes placed during world gen, surface lakes draw rivers to the ocean in lowest cost path, low cost continent rivers are drawn connecting to lakes and existing rivers (only a start point far from lakes is given, a low cost path must find a valid endpoint, which are coasts beyond a min distance, exisitng lakes and rivers, cutting through mountains is a last case resort but can be done at high cost), underground rivers are drawn as very low cost paths starting at coast-mountain edges and weaving through mountain ranges to another mountain-coast or underground river endpoint, then links between underground rivers and uncovered rivers/lakes/near_coasts are drawn" | The order of section 6.0. The start of a continent river is read as a point on the coast | 2026-12-31 | chat 2026-12-31 |
| RIV-70 | "some lakes should not get rivers, these must be passed in the lake-to-ocean draw and missed by chance by other river draws" | Section 6.0: 30 % of the lakes, 10 % of those from 350 blocks wide | 2026-12-31 | chat 2026-12-31 |
| RIV-71 | "the SW underground river in roll 2 attatches to a river and the lake it connects to, underground river links should prefer coast cliffs (not mountains), then rivers+lakes, while also prioritizing points far from each other distance wise and network wise (not connected to 2 objects that are already linked closely)" | Section 6.0, links | 2026-12-31 | chat 2026-12-31 |
| RIV-72 | "the purple underground river should be a full line instead of dotted and turn pink when it breaks through into an uncovered river in future renders" | `tools/topo_map.py`; the pink parts have a valley cut into the ground | 2026-12-31 | chat 2026-12-31 |
| RIV-73 | "ranges that only meet the sea at 1 point can still get underground rivers as long as the rivers can split a low distance cost path off the mountain range and into a sea or lake (short uncovered river sections are allowed to connect to lakes and coasts)" | Section 6.0, underground rivers | 2026-12-31 | chat 2026-12-31 |
| RIV-74 | "a minimum mountain range length is required before it can have an underground river" | 1,500 blocks of range lines that hang together | 2026-12-31 | chat 2026-12-31 |
| RIV-75 | "continent rivers do start at coasts. slightly increase the number of continent rivers" | One river per 16 km² instead of 20 | 2026-12-31 | chat 2026-12-31 |
| RIV-76 | "lower the rate of mountain underground rivers" | A chance of 40 % per place where a range meets the sea | 2026-12-31 | chat 2026-12-31 |
| RIV-77 | "elevated lakes on plains/flats/shortly above sealevel are next aftter this is complete" | Order, step 5 | 2026-12-31 | chat 2026-12-31 |
| RIV-78 | "roll 1 shouldnt have a double underground tunnel, these long tunnels should have minimum seperation between each other if they dont merge" | 600 blocks, except where two tunnels join | 2026-12-31 | chat 2026-12-31 |
| RIV-79 | "all non flat water should be an outline instead of filled in fully, and should be hatched to point toward the way the water is desending, with closer or further apart hatching representing sharper or shallower flow" | `tools/topo_map.py`: arrowheads, one per block of fall (per 2 on the six seeds) | 2027-01-01 | chat 2027-01-01 |
| RIV-80 | "slightly elevated lakes should first have a very low cost check (low length, low block cut count) for a flowing river. then they check for the closest low cost route to a lower river or lake, at this point only sea level water, and build it as a flowing river" | Section 6.0, flowing rivers. The first check is read as: to any lower water, the sea included | 2027-01-01 | chat 2027-01-01 |
| RIV-81 | "rivers and lakes have a higher cost budget to connect to from elevated lakes" | Section 6.0: about four times the length and three and a half times the digging of the first check | 2027-01-01 | chat 2027-01-01 |
| RIV-82 | "looks good" | The first layer of flowing rivers stands: a first check that may end in the sea, and about 4 in 10 of these lakes without a river | 2027-01-01 | chat 2027-01-01 |
| RIV-83 | "lakes would be placed at increasing heights and then have the river connections built, but these lakes are the 'peak' for this test and ponds are placed after lakes" | Order of work in 6.0. In the mod: all lakes first, from low to high, then their rivers. In the trial no lakes higher than these | 2027-01-01 | chat 2027-01-01 |
| RIV-84 | "draw streams as thinner, green lines of the same style and ponds as green" | `tools/topo_map.py` | 2027-01-01 | chat 2027-01-01 |
| RIV-85 | "lakes should identify near (horizontally, plus minimum distance below) locations where ponds could be placed, prefering existing bowl formations in the land but placing in flat space is done if unavailible, and drawing a stream to the location" | Section 6.0, ponds | 2027-01-01 | chat 2027-01-01 |
| RIV-86 | "lakes can have several streams coming from them, up to 3 for now" | Section 6.0: 1 to 3 ponds are looked for per lake; single streams count toward the 3 | 2027-01-01 | chat 2027-01-01 |
| RIV-87 | "after ponds are individual streams, which can cut aggressive shortcuts between flowing/static rivers and lakes" | Section 6.0, single streams. Read as: a stream always falls, so it starts at a lake, flowing river or pond above sea level, and never ends in the sea | 2027-01-01 | chat 2027-01-01 |
| RIV-88 | "streams from lakes/rivers/ponds should have a high chance of connecting to nearby ponds if possible" | Section 6.0: 90 % look for a lower pond within 900 blocks of way first | 2027-01-01 | chat 2027-01-01 |
| RIV-89 | "pond connections to lakes should try to spread out with a high cost to staying near and to merge streams into a stream that splits off to 2 streams when needed in these cases" | Section 6.0, streams | 2027-01-01 | chat 2027-01-01 |
| RIV-90 | "ponds should also try to spread away from lakes, other ponds, and already placed streams when placing" | Section 6.0, ponds | 2027-01-01 | chat 2027-01-01 |
| RIV-91 | "nearly level streams need an in game check, assume they are fine for now" | No least slope in this round (dialog). In-game check, section 7. If it fails: lakes and ponds deeper, with the ground around them dug out | 2027-01-01 | chat 2027-01-01 |
| RIV-92 | "pond size and stream length needs an in game check" | Section 7 | 2027-01-01 | chat 2027-01-01 |
| RIV-93 | "next up is pond sources, which are ponds that can spawn at higher altitudes and create streams to other ponds/streams/rivers/lakes, and spawn more frequently as terrain gets higher up to the tree line (behavior beyond there is handled in the mountain river and stream work)" | Section 6.0, source ponds | 2027-01-01 | chat 2027-01-01 |
| RIV-94 | "generate lake sources and all their downstream up to y100 as well as the new source ponds up to y100" | Water of lakes and source ponds at y 100 at most. Rivers may now end in lower lakes and rivers above sea level | 2027-01-01 | chat 2027-01-01 |
| RIV-95 | Dialog: source ponds "Medium" | About 1 per 10 km² near sea level, rising to 1 per 2 km² at y 100 | 2027-01-01 | chat 2027-01-01 |
| RIV-96 | "more lakes higher up when possible, but softer gain and a decreasing chance after the tree line" | Section 6.0: extra lakes between y 85 and 100; the fall above the tree line comes with the mountain work | 2027-01-01 | chat 2027-01-01 |
| RIV-97 | Dialog: a stream that forks to two ponds "Counts as one" | The limit of 3 counts streams that leave the shore of a lake | 2027-01-01 | chat 2027-01-01 |
| RIV-98 | "im forgetting elevated rivers, these should come from elevated lakes, and flow flat horizontally for as long as possible with short sharp flows" | Section 6.0, elevated rivers: replaces the evenly spread fall of the first layer (RIV-79 to RIV-81) | 2027-01-01 | chat 2027-01-01 |
| RIV-99 | "oceans shouldnt be skipped for streams" | The sea counts as an end of a stream, and brings back source ponds whose only lower water is the sea. To be built when streams are taken up again (RIV-101) | 2027-01-01 | chat 2027-01-01 |
| RIV-100 | "streams and forks look good, in game check is needed for next tuning steps on distance and separation" | Section 7, in-game checks | 2027-01-01 | chat 2027-01-01 |
| RIV-101 | "next id like ponds and streams pinned for now" | Their rules stay as they are; not drawn in this round (`tools/topo_map.py --ponds` turns them on) | 2027-01-01 | chat 2027-01-01 |
| RIV-102 | "lakes/elevated rivers to be generated up to full the tree line with the defined rules" | Section 6.0: lakes up to y 156 (RIV-96), rivers out of them, tunnels down into underground rivers that are there already (RIV-54, RIV-57, RIV-58) | 2027-01-01 | chat 2027-01-01 |
| RIV-103 | "current speed, which will differ by depth and distance to the bank, is pinned for later after generation is complete" | Section 7, water table | 2027-01-01 | chat 2027-01-01 |
| RIV-104 | "id like to do in game checks of the new generation before going any further", "in a stripped down instance so everything touched can be loaded to evaluate" | Section 8: preview worlds | 2027-01-01 | chat 2027-01-01 |
| RIV-105 | "ponds and streams come after this river eval" | Confirms RIV-101 | 2027-01-01 | chat 2027-01-01 |
| RIV-106 | "closed lake rate is ok, if lake rate is increased then closed rate should be increased" | 18 of 111 lakes without a river stay; the share grows with the number of lakes | 2027-01-01 | chat 2027-01-01 |
| RIV-107 | "underground river draining isnt implemented yet and will be built after the current eval and before ponds/streams are evaled" | The tunnels down of section 6.0 are left out of the preview worlds | 2027-01-01 | chat 2027-01-01 |
| RIV-108 | "allow it to only generate (and stop any generation after) up to a certain point of a seed": "Continent outline" | One continent and 256 blocks of sea around it; outside it nothing is ever generated | 2027-01-01 | chat, AskUserQuestion 2027-01-01 |
| RIV-109 | "Roll 2" | Seed 34, the whole evaluation continent; started by the owner ("i do later") | 2027-01-01 | AskUserQuestion 2027-01-01 |
| RIV-110 | "Trees and plants", "Caves and ravines" | No structures, no creatures | 2027-01-01 | AskUserQuestion 2027-01-01 |
| RIV-111 | "Vanilla flowing water, frozen" | Level stretches are still water, drops are sloped flowing water that stays as laid | 2027-01-01 | AskUserQuestion 2027-01-01 |
| RIV-112 | "Own small mod" | Creative Preview (`creativepreview`), needs only Tectonic and Terralith; replaces Creative Devtools as the place of `performance-and-server #69` | 2027-01-01 | AskUserQuestion 2027-01-01 |
| RIV-113 | "dh and xaeros, plus flying in spectator at high speeds" | Mods of the instance; `/cpreview speed` | 2027-01-01 | AskUserQuestion 2027-01-01 |
| RIV-114 | "do a smaller 1k by 1k pregen test on a different seed first for me to join the game and preview" | Seed 35 around x -2,080, z 1,650: lake at y 111, its elevated river, a sea level river | 2027-01-01 | AskUserQuestion 2027-01-01 |
| RIV-115 | "raise the ground for the fix as well" | RIV-D11: the real generation raises the ground by 4.3 blocks, so that the game matches the maps; built with the continents (`biomes #34`). The preview worlds have it already | 2027-01-01 | chat 2027-01-01 |
| RIV-116 | "update it with the smaller world and prepare it to generate the first version of seed 35" | Instance with the test world, and the whole west continent of seed 35, roll 1, before seed 34 roll 2 (RIV-109) | 2027-01-01 | chat 2027-01-01 |
| RIV-117 | "river and stream beds and banks need better block palettes" | Section 9.1, draft | 2027-01-01 | chat 2027-01-01 |
| RIV-118 | "rivers and lakes should blend with the terrain around them more, rounding out the river banks and smoothing out the greater area around the lakes" | Section 9.2, draft | 2027-01-01 | chat 2027-01-01 |
| RIV-119 | "a stone pattern not blended with the hill is south of that lake"; "dont build anything yet" | Section 9.3; analysis only until RIV-D12 to RIV-D15 are answered | 2027-01-01 | chat 2027-01-01 |
| RIV-120 | "rivers/streams should be placed before placed features so they dont get cut off" | Water and ground are finished before any plant, rock or tree; section 11, step 4 | 2027-01-01 | notes 2027-01-01 |
| RIV-121 | "rivers and streams need thickness variation, both a global range for an entire length and local variation in coastline shape on both sided" | Section 10 (size) and 9.2 (each side has its own noise) | 2027-01-01 | notes 2027-01-01 |
| RIV-122 | "need to blend rivers/streams with sides so overall land looks blended and bank sides can be jumped onto (no sunked water, check screenshots)" | The first block beside the water is at most one block over it, along the whole river | 2027-01-01 | notes 2027-01-01 |
| RIV-123 | "certain placed features should avoid placing over water, like bolders" | Section 11, step 4 | 2027-01-01 | notes 2027-01-01 |
| RIV-124 | "naturally generated trees should avoid growing short over rivers, growing close to banks is ok if trunk is tall before leaves start, mangrove rivers are an exception" | No leaves low over the water, except in mangrove rivers | 2027-01-01 | notes 2027-01-01 |
| RIV-125 | "in river/stream debris is placed as its own feature step, with appropriate size and depth boulders/fallen logs/small ruins/ancient remains (corpse)" | A step of its own after the other features. The remains are the pack's ancient corpses. Near tunnel forks: boulders and more ship debris, which may stick out of the water | 2027-01-01 | notes 2027-01-01 |
| RIV-126 | "dotted island channels are seen along some coasts, long island arm chains that petter out in long lines need removal" | Islets under 1,000 blocks close to a coast are sunk; also his note on "tiny islands and underwater peaks along many shores in lines" | 2027-01-01 | notes 2027-01-01 |
| RIV-127 | "stony shores are cliff overhangs, great candidates for overhang waterfalls into the sea" | In the next test (dialog); moves that part of `biomes #40` forward | 2027-01-01 | notes 2027-01-01, AskUserQuestion 2027-01-01 |
| RIV-128 | "flowing rivers should be wider and deeper, cut slope down at river/lake connections to ease into riverbed/sides" | Sizes: RIV-163. Mouths widen and slope down | 2027-01-01 | notes 2027-01-01 |
| RIV-129 | "render downward/flowing water as white on xaeros map, still doesnt count" | With our own water blocks, not in the next test (RIV-161) | 2027-01-01 | notes 2027-01-01 |
| RIV-130 | "rebuild boat/stream interaction on new water blocks, like other stream mod" | With our own water blocks, not in the next test (RIV-161) | 2027-01-01 | notes 2027-01-01 |
| RIV-131 | "placed lake cuts into cave w/o proper walls or floor thick stone shell placed around the water" | A thick shell that runs into the rock around it, for lakes and for tunnels; no upper shell where a tunnel enters an open cave; holes in wall and roof stay allowed | 2027-01-01 | notes 2027-01-01 |
| RIV-132 | "remove vanilla random water patches, identify biomes where these are intentional or should otherwise stay" | Kept in biomes built around them: swamps, oases, hot springs, calderas, ice marsh, cave biomes (agent default, unconfirmed) | 2027-01-01 | notes 2027-01-01 |
| RIV-133 | "rivers fork too cleanly, overall shape and coastal shape of forks needs to be more random" | Section 11, step 2 | 2027-01-01 | notes 2027-01-01 |
| RIV-134 | "river tunnels are too clean ... smaller mouth that increases in height when entered ... wavy + random bulge variations, random width and depth variation, increase minimum tunnel thickness between top and surface above" | Sizes: RIV-162 | 2027-01-01 | notes 2027-01-01 |
| RIV-135 | "some (33% of coverage, in patches near underground river intersections and enterances with a lower chance in between) under ground rivers should be covered in moss on the roofs, with vines and glowberries" | Lush stretches: moss, vines, glow berries, grass, dripleaf and azalea on moss patches along the sides and on uneven walls, more mossy stone of Immersive Weathering in bed, banks, walls and roof. Other stretches: patches of glow lichen | 2027-01-01 | notes 2027-01-01 |
| RIV-136 | "river connection lines at near perpendicular angles (like a T) can fail to stop before bulging out the other side" | Joins end at the middle line of the other river, at a shallow angle, and nothing is drawn past it | 2027-01-01 | notes 2027-01-01 |
| RIV-137 | "river connection lines have failed to connect" | Every end is checked against the real ground: water, sea or pond, otherwise the river is dropped or led on | 2027-01-01 | notes 2027-01-01 |
| RIV-138 | "continent rivers still draw along coasts instead of canceling and connecting once getting an ocean at a coast" | RIV-67 did not catch it: 580 blocks of one river run within 200 blocks of the sea | 2027-01-01 | notes 2027-01-01 |
| RIV-139 | "continent rivers leave terrain way too stair-step ... shrink 'valley' width ... different carve patterns for different biomes" | Widths: RIV-160 | 2027-01-01 | notes 2027-01-01 |
| RIV-140 | "dont build upper under ground river shell if the space it enters is open cave" | With RIV-131 | 2027-01-01 | notes 2027-01-01 |
| RIV-141 | "add boosts and additions to certain ores on the walls/roofs/bed of underground rivers in certain biomes" | 3 times the usual amount in the outer 3 blocks, in patches, also outside the usual heights of the ore (dialog). Iron: mountains. Emerald: taiga, cold highlands. Gold: desert, terracotta highlands. Redstone: savanna. Lapis: jungle | 2027-01-01 | notes 2027-01-01, AskUserQuestion 2027-01-01 |
| RIV-142 | "some underground tunnels should look for nearby open open spaces and carve walls/ceiling out for them or draw cave paths to the open space from the walls" | Section 11, step 3 | 2027-01-01 | notes 2027-01-01 |
| RIV-143 | "some rivers deeper than sea level, start at ocean floors at varing heights, surface rivers flow into these lower rivers, underground waterfalls that spill into caverns ... pin to cave update" | The whole item waits for the cave update (read so in the dialog, not picked for the next test) | 2027-01-01 | notes 2027-01-01 |
| RIV-144 | "break sides of underground river basins if the water will spill into another basin, and sometimes break out if water will flow out into an open cavern" | Section 11, step 3 | 2027-01-01 | notes 2027-01-01 |
| RIV-145 | "underground river not punching through cliff wall to ocean is observed" | Three tunnel ends stop 7 to 21 blocks short of open water | 2027-01-01 | notes 2027-01-01 |
| RIV-146 | "elevated rivers can meet the ocean at cliffs through underground rivers (punching through high land behind a cliff) and end at a waterfall" | Section 11, step 3 | 2027-01-01 | notes 2027-01-01 |
| RIV-147 | "try to prevent small patches spread along large vertical distances ... keep grass patches and other similar block variation patches on flatish ground" | Surface patches only where the ground is nearly flat; cliff faces keep the cliff's block | 2027-01-01 | notes 2027-01-01 |
| RIV-148 | "cliff biomes should run further into the ocean, so blocks encountered at the water edge and a skirt several blocks out will be the cliff materials" | A skirt of 8 to 16 blocks (agent default, unconfirmed) | 2027-01-01 | notes 2027-01-01 |
| RIV-149 | "some lavendar valley and blooming valley ... mountains are extremely chunky and block like" | Cause open: the height map has flat ground at y 70 there, the game builds up to y 130. First thing to find out | 2027-01-01 | notes 2027-01-01 |
| RIV-150 | "jagged peaks get cut off at y319, can world height be increased?" | Top of the overworld at y 384 (dialog), new worlds only. To check: mods and settings that expect 320, Distant Horizons, our snow lines | 2027-01-01 | notes 2027-01-01, AskUserQuestion 2027-01-01 |
| RIV-151 | "rocky mountains are flat? ... great place to put large lakes and frozen lakes, with rivers that flow from them ... boost frequency" | Real plateaus of the terrain formula; they stay as they are. About 2 of 3 that are wide enough get a large lake, frozen in cold biomes with melted ice at the river mouths (dialog). Adds lakes above the tree line to RIV-102 | 2027-01-01 | notes 2027-01-01, AskUserQuestion 2027-01-01 |
| RIV-152 | "thin slice 'vertical pancake' islands are common, these should be wider or shorter" | The 6 larger ones are widened or lowered, the small ones sunk (RIV-126). They stand where Tectonic's rule for sea cliffs applies | 2027-01-01 | notes 2027-01-01 |
| RIV-153 | "white cliff air pockets spawn at coast cliffs, arent filled with water below sea level and growing trees" | 169 dry holes below sea level, at the coast and along the sea level rivers: closed, or filled when they are open to the sea or a river | 2027-01-01 | notes 2027-01-01 |
| RIV-154 | "next test will be 3 rolls of 5kx5k seed 35, the portion thats been reviewed consistantly, with rivers and lake frequency much higher for fault checking" | Dialog: "both, 5x5.9k, only generate 1 at first, prepare the instance to generate this while not in a generated world (to save resources)"; about 3 times the density, only for the test. Box x -5,900 to -900, z -700 to 5,200 | 2027-01-01 | notes 2027-01-01, AskUserQuestion 2027-01-01 |
| RIV-155 | "deep and shallow beds, waterlines, shore, bank top should all have their own palettes per climate or biome, where biome overrides; use the frayed edges; implement the blocks following the water; implement the river bank shaping from other mods" | Section 9 as drafted, different sides in bends included (answers RIV-D14) | 2027-01-01 | notes 2027-01-01 |
| RIV-156 | "make some lakes more bowl shaped on their bottom, and give lakes and ponds their own bed/bank/waterline blocks by climate/biome, with biome overriding" | Section 9.1 and 9.2 | 2027-01-01 | notes 2027-01-01 |
| RIV-157 | "soften everywhere" | Answers RIV-D12 | 2027-01-01 | notes 2027-01-01 |
| RIV-158 | "only reshape out to 40, but this should be smooth and random between the lake and existing terrain. keep lakes lifted and potentially larger when needed" | Answers RIV-D13 | 2027-01-01 | notes 2027-01-01 |
| RIV-159 | Dialog: palettes from vanilla, Immersive Weathering and Twigs | Answers RIV-D15; both mods go into the preview instance | 2027-01-01 | AskUserQuestion 2027-01-01 |
| RIV-160 | Dialog: "rec, but jungle tweak needs in game check and later tweaks for those climate tweaks" | Valley width on each side: plains 80 to 120, forest 40 to 60, hills 25 to 40, stone 10 to 20 and deep. Open up to ground at y 95, in stone y 130, in jungle y 170, above that a tunnel. Changes RIV-30, answers RIV-D6; jungle to be looked at in the game | 2027-01-01 | AskUserQuestion 2027-01-01 |
| RIV-161 | Dialog, additions in the next test: only overhang waterfalls | Own water blocks with current, ponds and streams, and rivers below sea level wait | 2027-01-01 | AskUserQuestion 2027-01-01 |
| RIV-162 | "medium, but small width and bulges, shinks of the same magnitude of bulges make the tunnel smaller in parts but never close it" | Mouth 7 to 10 wide, inside 10 to 24, bulges up to 32, pinches by as much; heights of the medium size: mouth 5 to 7, inside 8 to 22; depth 3 to 7; at least 8 blocks of rock over the roof | 2027-01-01 | AskUserQuestion 2027-01-01 |
| RIV-163 | "variation between 6 to 20, 2 to 5 deep depending on width, flow rate is based on the average cross sectional area of the flow", lakes with a size by volume, sections, forks, current | The flow model, section 10 | 2027-01-01 | AskUserQuestion 2027-01-01 |
| RIV-164 | Dialog: lake with inflow "own volume plus inflow" | Section 10. A lake that is too small for its outflow is enlarged; joining rivers add up | 2027-01-01 | AskUserQuestion 2027-01-01 |
| RIV-165 | "drop the 'water speed' value", "rename current speed to water speed and current effect to current speed", continental and underground rivers, sinks, sea level links | Section 10 | 2027-01-01 | AskUserQuestion 2027-01-01 |
| RIV-166 | "apply a 'shallowing' function to straights after a certain length", "straights that get shallow enough should end in a pond equivelent to their flow rate"; dialog: starts at 150, pond near 600 | Section 10. Read as: only rivers above sea level, because continental rivers keep their flow rate | 2027-01-01 | AskUserQuestion 2027-01-01 |
| RIV-167 | Dialog: cross section by flow rate alone; only the continental river leaving a lake is at least as large as the one coming in; links run toward the nearest sink | Section 10 | 2027-01-01 | AskUserQuestion 2027-01-01 |
| RIV-168 | "fences, slabs and other partial blocks should spawn waterlogged when in water" | **Request.** Every block of ours that can hold water does | 2027-01-02 | notes 2027-01-02 |
| RIV-169 | "spawn wooden debris resting on riverbeds in rivers, not sticking up. bury partially and destroy whats buried if needed" | **Request.** Wood lies on the bed, partly sunk into it, never upright. Changes RIV-125, where ship wood could stick out of the water | 2027-01-02 | notes 2027-01-02 |
| RIV-170 | "blend blocks used for mossy side of water edge or outer shell side with the plain stone revealed from cuts ... lush underground greenery blocks dont blend well" | **Fix.** Mossy and lush blocks thin out in patches into the plain stone over several blocks (12.1 no. 9) | 2027-01-02 | notes 2027-01-02 |
| RIV-171 | "only allow lush underground caves under y100+ ground and at very high underground river mouth entrances" | **Request.** Limits RIV-135. Forks under lower ground: RIV-D16 | 2027-01-02 | notes 2027-01-02 |
| RIV-172 | "underground river cuts are better but still too clean" | **Fix.** More noise of a size between single blocks and bulges, on walls, roof and floor | 2027-01-02 | notes 2027-01-02 |
| RIV-173 | "edges of rivers and lakes still needs better blending, river cut doesnt go all the way through lake bed to ends of rivers get shallow mount" | **Fix.** No step or lip: the river's bed runs on through the lake's edge down to the lake's bed (12.1 no. 4) | 2027-01-02 | notes 2027-01-02 |
| RIV-174 | "reduce spore blossom and roots freq, glowberry vine freq and length (1-3 blocks to start) and regular vines to lush underground rivers" | **Unclear (RIV-D17).** Fewer of all; glow berries 1 to 3 long. Reading of the last part: RIV-D17 | 2027-01-02 | notes 2027-01-02 |
| RIV-175 | "replace most sunken logs in rivers/lakes with driftwood" | **Request.** Driftwood of Upgrade Aquatic, which the pack has and the preview instance does not: RIV-D18 | 2027-01-02 | notes 2027-01-02 |
| RIV-176 | "reduce mountain plataue size and make it less flat, for ones like the largest continue generating mountain higher until the plateu is ~1/2 the size of the largest" | **Unclear (RIV-D22).** Changes RIV-151 ("they stay as they are"). Target: no plateau with more than half the flat area of today's largest; to be measured first. With `biomes #34` | 2027-01-02 | notes 2027-01-02 |
| RIV-177 | "reduce the regularness of mountain lakes and make them deeper, mountain plataue lake was observed at no more than 5 blocks deep but veryvery wide across" | **Fix.** Seen right: 4 to 6.5 deep at 145 to 311 wide (12.1 no. 5). Depths: RIV-D19 | 2027-01-02 | notes 2027-01-02 |
| RIV-178 | "blend flat cuts next to underground river into stone better" | **Fix.** No flat cut floors beside a tunnel: they blend into the stone around (12.1 no. 6) | 2027-01-02 | notes 2027-01-02 |
| RIV-179 | "straight regular pillar was observed intruding on an underground river, is this a pinch? needs way better blending" | **Fix.** No straight, regular pillar in a tunnel: uneven and blended. Probably a pinch, not proven (12.1 no. 8) | 2027-01-02 | notes 2027-01-02 |
| RIV-180 | "add pillars jutting out of the center of the widest parts of underground rivers, some are spikes about halfway up and the others are larger pillars that connect to the ceiling ... more common in wider bulges" | **Request.** Found to build on: the large dripstone feature with its own blocks, which Terralith uses for its ice and frostfire cave pillars (floor to roof or broken off, size by cave height). Terralith's highland pillar is a small patch feature for the surface | 2027-01-02 | notes 2027-01-02 |
| RIV-181 | "grass patch spread over slope seed on rocky mountain" | **Fix.** No grass patches on steep rocky slopes. RIV-147 did not catch it: its rule covers our patches, this one is Terralith's surface (section 9.3) | 2027-01-02 | notes 2027-01-02 |
| RIV-182 | "placed features in rivers should be buried 1-3 blocks more on average" | **Request.** Dial: burial depth | 2027-01-02 | notes 2027-01-02 |
| RIV-183 | "block palettes being used by rivers/streams etc needs review but placement looks good now" | **Request.** Review the block palettes of rivers and streams; their placement stays. Form of the review: RIV-D20 | 2027-01-02 | notes 2027-01-02 |
| RIV-184 | "continent river ... shores are varied but its a very predictible variation, it needs some randomness like real minecraft shores ... first flat block level above water is way to flat and uniform in width ... the overall river thickness should differ because both river sides are fluctuating with randomness and without regard for the other side" | **Fix.** Each side gets its own noise of several sizes, modeled on vanilla shores; the flat strip changes in width down to nothing; the blend above the water is softer and keeps more of the old ground | 2027-01-02 | notes 2027-01-02 |
| RIV-185 | "continetal rivers should get a budget to add tighter bends that can loop back and forth through low cost terrain while still reaching their destination ... weavyness is a new dial" | **Request.** Dial: weavyness, extra length a continental river may spend on bends in cheap, flat land | 2027-01-02 | notes 2027-01-02 |
| RIV-186 | "give continental rivers a sharper drop deeper channel in the middle at times" | **Request.** A deeper channel in stretches, not everywhere | 2027-01-02 | notes 2027-01-02 |
| RIV-187 | "riverbank mounds observed" | **Fix.** No mounds on river banks (12.1 no. 10, cause open) | 2027-01-02 | notes 2027-01-02 |
| RIV-188 | "underground river entrances into tall terrain pushes the entrance back too far, the entrance should be further forward and the land above and around it should fill out to cover the cave and the entrance instead of sinking it in, this dial is underground river entrance sink" | **Request.** Dial: underground river entrance sink. Measured in 12.2 | 2027-01-02 | notes 2027-01-02 |
| RIV-189 | "river and underground river blending into environment could be better, shell shape looks good but outer shell exposed to air from underneith and sides should fill up and out in random piling to fill out, any other strat to achieve better blending of these 'floating basins'" | **Fix.** Strategies: 12.3 | 2027-01-02 | notes 2027-01-02 |
| RIV-190 | "large lakes made from worldgen and filled basins need to be much deeper, basin filling with water should carve out the center and up toward edges to make look like an actual lake" | **Request.** A bowl from the middle to the shore in place of a flat bed. Depths: RIV-D19 | 2027-01-02 | notes 2027-01-02 |
| RIV-191 | "rivers shouldnt run in a perfectly or near perfectly straight lines for too long, especially on n-s w-e lines ... broken up with small angle changes and waving shores" | **Fix.** Longest straight becomes a limit, tighter along x and z | 2027-01-02 | notes 2027-01-02 |
| RIV-192 | "river flows also dont connect all the way through lake banks" | **Fix.** Same as RIV-173, for flowing rivers | 2027-01-02 | notes 2027-01-02 |
| RIV-193 | "sunk boulders and sunk logs shouldnt overhang blocks in the river by sitting on the bed" | **Fix.** Each column of a boulder or log goes down to its own bed | 2027-01-02 | notes 2027-01-02 |
| RIV-194 | "river flows need more shape variation and randomness on their banks and depth" | **Fix.** As RIV-184, for flowing rivers | 2027-01-02 | notes 2027-01-02 |
| RIV-195 | "some large boulders can be placed in the middle or edges of rivers, flows or not, as obstacles as long as a boat can navigate around them" | **Request.** At least 3 blocks of open water stay free beside them (agent default, unconfirmed) | 2027-01-02 | notes 2027-01-02 |
| RIV-196 | "t junction slight cut is still present, it can probably be hidden by random shore noise now but see about stopping connecting rivers at the halfway line of the river they join" | **Fix.** The joining river stops at the middle line of the other, rounded end and valley too (RIV-136 ended the line only there), and the blend around the join is not choppy | 2027-01-02 | notes 2027-01-02 |
| RIV-197 | "moss and mossy blocks in beds and banks should be common in flowery biomes" | **Request.** A palette family of its own for flowery biomes | 2027-01-02 | notes 2027-01-02 |
| RIV-198 | "lake beds should extend farther up the shore" | **Request.** Lake shores get the bed's blocks over more than the waterline | 2027-01-02 | notes 2027-01-02 |
| RIV-199 | "can be very different/forced in some biomes" | **Unclear (RIV-D23).** Read as: single biomes may get palettes far from their family's (the table can do it already). Which biomes is not said | 2027-01-02 | notes 2027-01-02 |
| RIV-200 | "some lakes are very angular and straight lined" | **Fix.** 12.1 no. 7 | 2027-01-02 | notes 2027-01-02 |
| RIV-201 | "under the river support has similar weirdness to the river bank mounds, but the shape overall is good" | **Unclear (RIV-D24).** Read as: the underside of the shell keeps its shape and loses its flat walls and pits, as with RIV-187 and RIV-189 | 2027-01-02 | notes 2027-01-02 |
| RIV-202 | "decrease wood/boulder rate in rivers and lakes" | **Request.** Half of today to start (agent default, unconfirmed). Dial: debris rate | 2027-01-02 | notes 2027-01-02 |
| RIV-203 | "flat walled pillars and holes are observed around continental rivers" | **Fix.** No flat-walled pillars or pits beside continental rivers (12.1 no. 2 and no. 10) | 2027-01-02 | notes 2027-01-02 |
| RIV-204 | "some underground rivers roofs are very flat at mouth entrance, unblended terrain the roof could have been in was observed" | **Fix.** No flat roofs at tunnel mouths; the ground the roof could have used is used and blended (12.1 no. 3) | 2027-01-02 | notes 2027-01-02 |
| RIV-205 | "cliff blending is way off. the biome skirt to water is working, but the skirt should continue to follow the terrain downward and swap blocks, not generate new land at the bottom of the coasts" | **Fix.** 12.1 no. 1. The skirt only swaps blocks of ground that is there | 2027-01-02 | notes 2027-01-02 |
| RIV-206 | "rocky mountains and other mountains should generate peaks when possible. even when large plataues are present, these should be around or next to a peak in the mountain that reaches higher" | **Fix.** With `biomes #34` | 2027-01-02 | notes 2027-01-02 |
| RIV-207 | "a rocky mountain 'slope' was observed, where the entire biome was a slant toward a cliffs edge, these should be potential mountain types and tuned to reach higher and steeper. remember for these mountain tunes that the world height is increased" | **Request.** The slant stays as one type of mountain, higher and steeper, up to the new top at y 384. With `biomes #34` | 2027-01-02 | notes 2027-01-02 |
| RIV-208 | "more weirdness at river intersections" | **Fix.** River intersections blend without walls or scars (12.1 no. 2) | 2027-01-02 | notes 2027-01-02 |
| RIV-209 | "freeflows should have some variation in shore width/shape along their length, especially in straight portions, but not with a lot of" | **Unclear (RIV-D21).** The sentence stops there: RIV-D21 | 2027-01-02 | notes 2027-01-02 |
| RIV-210 | "make under ground river t intersections high priority for lush, deeper water, higher ceilings" | **Request.** Forks come first for lush places; also deeper water and a higher roof. See RIV-D16 | 2027-01-02 | notes 2027-01-02 |
| RIV-211 | "strange lake clipping by river observed" | **Unclear (RIV-D25).** Read as: the river should enter the lake without cutting pieces off it (12.1 no. 11, cause open) | 2027-01-02 | notes 2027-01-02 |
| RIV-212 | "place features after all water is complete, spawn fewer features in flows" | **Request.** All water is finished before any feature is placed, and flowing rivers get fewer features. Preview: a chunk gets all its water before its plants and debris, but its neighbors may not yet; to check. Also holds for the real generation | 2027-01-02 | notes 2027-01-02 |
| RIV-213 | "strange blending on mountain lake" | **Unclear (RIV-D26).** Read as: no hard rim or wall around the mountain lake (12.1 no. 11, cause open) | 2027-01-02 | notes 2027-01-02 |
| RIV-214 | "choppy coasts are still there, but better" | **Unclear (RIV-D27).** Read as: coasts still need smoothing (partly the new strips of land, 12.1 no. 1, the rest open) | 2027-01-02 | notes 2027-01-02 |
| RIV-215 | "rounded square chunk patterns are spawning underwater near these cliffs" | **Fix.** No rounded square patterns under water (12.1 no. 11, cause open) | 2027-01-02 | notes 2027-01-02 |
| RIV-216 | "check several cross section layers of the underground river entrances, the entrances is stretched over about 30 blocks at at angle usually" | **Fix.** Entrances not stretched along the river. Confirmed: 40 blocks at y 65, 36 at y 70, 27 at y 76, 11 at y 82 (section 12.2) | 2027-01-02 | chat 2027-01-02 |

## 1. The evaluation area

Seed 34, x -4,000 to 0, z -5,400 to -1,400, in the temperate band. It holds a curved range up to y 236, the basin at y 80 behind it, plains, forest, swamp, a large and three small lakes,
flat and steep coasts. Found by measuring every 1,000 x 1,000 window of seeds 34 to 36; the best one lies in its middle (x -2,700 to -1,700, z -3,500 to -2,500).

![Evaluation area](seed_preview/topo_34_eval.png)

Look: `lines`, a thin height line every 3 blocks without colors, so land gets darker only where the lines crowd. Dark lines: the last 9 blocks below a local peak (the highest
point within 220 blocks, at least 34 above the lowest land). 4,800 pixels wide; `--size 1300 --px 1560` draws a section in the same scale within seconds. `steep` (light colors by steepness), `height` and `cover` (forest, plains, swamp, rock) stay as options.

`tools/topo_map.py` draws them (`--help`). Every value of the look is in [topo_style.json](seed_preview/topo_style.json); `--set contour=5 shade=0.3` tries one without
editing. Rivers, lakes, ponds and ranges are the overlays of `tools/world_map.py`, unchanged.

The ground is the rough one: the pack's own noises, one value per 4 blocks. Trees, overhangs, caves and the last blocks of sharp peaks are missing.

## 2. Rivers today and in the current design

![Rivers around the evaluation area](seed_preview/topo_34_rivers.png)

- **Left, rivers by noise:** the vanilla rule as the pack generates it today, on the pack's ground with its beds. The land shape is the planned one of seed 34, not
  that of a world made today. Purple: where plain Minecraft's noise would put rivers for the same seed; Tectonic doubles its wave length.
- **Right, current design:** the routes, lakes and ponds of plan_continents.md section 7, as saved in the layers of seed 34. Their beds are not in the ground yet.
- Both stand at sea level everywhere. The basin at y 80 has no river that drains it: the noise cuts it open to y 59, the design tunnels through both ranges.

## 3. What the ground allows

Measured on the saved layers (one point per 20 blocks).

**The lowland is a shelf at about y 82.** Sea level is 63, so a sea level river across ordinary plains is a trench about 20 blocks deep.

| Ground under the planned routes, before the bed is cut | Seed 34 | 35 | 36 |
|---|---:|---:|---:|
| Up to y 78 (cut of 15 or less) | 16 % | 9 % | 8 % |
| 78 to 93 (cut of 15 to 30) | 51 % | 50 % | 49 % |
| 93 to 110 (gorge) | 14 % | 15 % | 14 % |
| Above 110 (tunnel) | 20 % | 26 % | 30 % |

**Water that simply runs downhill** (every cell drains to its lowest neighbor, hollows filled; temperate band, seeds 34 and 35):

| | Catchment (km2) | Water level, median | Above y 70 | Drop in steps steeper than 1 in 4 |
|---|---|---:|---:|---:|
| Streams | 0.05 to 0.5 | 82 | 93, 77 % | 50, 50 % |
| Rivers | 0.5 to 3 | 81, 82 | 82, 86 % | 39, 19 % |
| Large rivers | above 3 | 82 | 89, 97 % | 18, 28 % |

- Rivers fall to the sea close to it: at their mouths the water stands at 75 about 100 blocks upstream, 79 at 250 blocks, 81 at 550.
- So a downhill river is nearly level across the plains and needs falls or a steep last stretch near the coast.
- 14 % of the land lies in closed hollows deeper than 2 blocks, 7 % deeper than 8: natural places for ponds and lakes.

## 4. River mods

Read in source on 2026-12-31; all rules, constants and links: [river_mods.md](briefs/river_mods.md). Nothing was run.

| Mod | License, versions | What it does | For us |
|---|---|---|---|
| **Dynamic Waters** 15.1 | MPL-2.0 (9 files EUPL-1.2, 2 MIT); Forge from 1.20.1 | Fills hollows and sends water downhill on the real terrain, streams merge into rivers 2.5 to 13 blocks wide; lakes in hollows; lowland rivers at the height of the land in flat steps; vanilla water, sealed banks, currents, falls and rapids | Open and works on any terrain. The part that places and seals the water can be ported |
| **Streams Reflowing** 2.17 | All Rights Reserved; from 1.20.1 | Same idea, planned per 768 blocks; lakes, cascades | Design for flowing water (RIV-19), from public sources only |
| **Streams** 0.4.9 (1.12) and 1.0 beta (26.2) | MIT, Scala | Old: own water blocks with a real slope. New: main rivers at sea level, side streams in steps | Idea only |
| **FreeTerraForged** | MIT; 1.21.1 | Solves a whole continent at once, no seams | Same unit as our plan; needs its own terrain |
| **TerraFirmaCraft** | EUPL-1.2 | River network with currents, sea level only | Idea only |
| **Tectonic 3** | MIT; 1.20.1 and up | Tunnel shapes for underground rivers | Shapes only |

- **The jar of Streams Reflowing stays closed.** Its license gives no permission to decompile it for reuse, and its notice says that will never be given. It also says that ideas are free, and names
  the paper behind its core: [Plate-Local River Generation](https://arxiv.org/abs/2610.00301). Sources: that paper, the [public docs](https://github.com/nice-john/SR-Public), the changelogs.
- "Geolithic" streams: no mod of that name was found.
- **None of those read does this:** streams that leave a river and end elsewhere (water only merges); rivers from coast to coast through lakes; a tunnel that is
  chosen because it costs less than a valley. These three stay our own work.
- **With the existing generation:** Dynamic Waters replaces the function that holds the mountain rule of Tectonic (`minecraft:overworld/ridges`), which the biome list
  also reads. Our design leaves that noise alone and only keeps the old valleys out (section 7 of plan_continents.md, step 1).
- **Cost there:** new mountain chunks take about 1.5 times as long, by its author. Far terrain of Distant Horizons on Forge is not covered.
- **Why not all of it:** 64,000 lines, much of them for joining 1,024-block tiles it plans one by one. The clustered world is planned as a whole, so it has no such borders, and
  the preview has to follow the same rules as the game.

## 5. The water network (draft of the rules)

| Kind | Starts | Runs | Ends | Splits |
|---|---|---|---|---|
| Sea level river | Coast or sea level lake | Low, flat ground first; wide valley or tunnel, high price for cutting medium ground (RIV-6, RIV-8) | Coast or sea level lake | |
| Underground river | Leaves a sea level river, at a low price | Along a mountain range, or short and straight through a steep coast (RIV-13) | Sea, or another river | |
| Large river | Mountain lake (RIV-9) | Downhill, southward if it can (RIV-15); level across the plains at about y 82 | Sea level river or lake if one can be reached, otherwise the sea, a lake or a pond | Streams leave it |
| Stream | Mountain pond, or a river above sea level (RIV-10) | Downhill, southward if it can | Any other water | Two or more arms; some come back, some go on (RIV-11) |
| Spring | Rock on high ground | | | Later: RIV-12 |

Water never runs uphill: every arm that leaves a river has to end at the same height or lower. Strengths and numbers come from the trial.

## 6. Trial: sea level rivers, high lakes and ponds

### 6.0 Seed 34: lakes, underground rivers, elevated rivers, ponds and streams (RIV-40 to RIV-103)

![Six seeds, 10,000 x 10,000 each](seed_preview/topo_six_seeds.png)

Seed 34 up close, three rolls: [topo_34_still.png](seed_preview/topo_34_still.png). Set aside until the water at sea level is finished (RIV-53, RIV-55), older rules: [topo_34_water.png](seed_preview/topo_34_water.png) with
lakes and rivers above sea level, and the cliff with a waterfall of 73 blocks around x -3,290, z 2,210, [topo_34_cliff.png](seed_preview/topo_34_cliff.png).
Six seeds: one roll each, height lines every 12 blocks, one point per 10 blocks, each section placed where the temperate band is largest (seed 34: around the known area). Seeds 47 to 49 use the worlds of the structure maps.

Ponds and streams are parked (RIV-101): their rules below stay as they are, the maps show them only with `--ponds`. Water is worked out on the land before the coast step of `structures_src/bend.py` (CNT-142), which then bends land and water
together; `tools/topo_map.py` reads that land for seeds 34 to 36 from commit `dfeccb435`.

Scripts: `continents_src/lake_basins.py` (lakes), `sea_rivers.py` (rivers at sea level), `water_net.py` (the rest); numbers in their `KN`.

- **Order (RIV-69, RIV-77):** 1. lakes, as part of the terrain; 2. rivers of the lakes; 3. continent rivers; 4. underground rivers along the ranges; 5. links between those and lakes, surface rivers and near coasts; 6. lakes a little above sea level; 7. elevated rivers out of those; 8. ponds below those lakes, each with a stream; 9. source ponds; 10. their streams and the single streams, lowest start first (RIV-83, RIV-87, RIV-93).
- **Lakes at sea level** are terrain. The pack makes oceans where its land value falls below about -0.22 (inland median 0.13); where that happens inland, a lake with a natural shore and bed appears. To get more of them the
  value is lowered at chosen spots to about -0.26, fading out over two to three radii, and the ground is worked out anew with the pack's own noises. Spots: 70 % of the lakes of the old design that lie on ground below y 90,
  outside the ranges and 300 blocks or more from the sea; and a smaller one near a large lake that has no company (RIV-62). Up to 600 blocks wide, rarely up to 1,000. In the mod this is a term in the land value.

  | Seed | Land (km²) | Lakes from 120 blocks wide: before | now |
  |---|---:|---:|---:|
  | 34 | 302 | 15 | 27 |
  | 35 | 276 | 9 | 15 |
  | 36 | 279 | 8 | 11 |
  | 47 | 220 | 8 | 13 |
  | 48 | 298 | 10 | 17 |
  | 49 | 288 | 9 | 15 |

- **Rivers of the lakes:** the cheapest way to the sea or to another lake (half price, for RIV-62), at most 5,000 blocks and 40 % tunnel; every chain of lakes then reaches the sea where that is possible, a large one often
  twice. 30 % of the lakes are passed over (10 % from 350 blocks wide): this draw neither starts nor ends there, but a later river may still find them.
- **Continent rivers** fill up to one per 16 km² (RIV-75; a river of a lake counts in full from 1,500 blocks). Start: a point on the coast, at least 1,500 blocks from every lake and 1,000 from every river. End: the cheapest of a
  lake or river at least 1,200 blocks away, or a coast farther than 45 % of the landmass's width. They never cross a river or a lake. Price per block of tunnel: 12 in mountains, 22 in highland, flat low ground 1; at most half
  tunnel. Within 400 blocks of the sea a river ends there.
- **Two kinds of tunnel:** a sea level river passes under ground from y 95 on its way and comes out again; an underground river is a river of its own that follows a range below ground.
- **Underground rivers** start where a range line comes within 240 blocks of the sea, with a chance of 40 % per such place, and only where the range lines that hang together are at least 1,500 blocks long. They follow the range:
  up to 230 blocks to each side of the line cost the same, so they meander there, pulled toward sea level lakes and rivers nearby. They end where a range meets the sea again, or at another underground river.
- **Ranges with one end at the sea (RIV-73):** the river follows the range for at least 1,500 blocks (35 % of a long range), then leaves it by the cheapest way to a lake, a cliff, another coast or a river. At most 1,500 blocks lie
  off the range, and at least half of it under mountains.
- **Links** leave underground rivers, sea level rivers and lakes near high ground. Ends by price: a cliff at the coast outside the mountains (ground of y 90 or higher within 120 blocks of the shore) 1; a lake or river 1.2; a plain
  coast or a link between two tunnels 3.5. Once there are more than twice as many cliffs as lakes and rivers, a cliff costs 2.5. The price is divided by the distance between the end and the water the link leaves, so far ends win.
  - Two places that the water joins already within 3,500 blocks get no link (RIV-71), nor does a coast within 1,800 blocks of a mouth of the same water.
  - No detours: at most 1.7 times the shortest way between the two waters, plus 400 blocks. At least 900 blocks between the ends of two links; at most one link per 14 km².
- **Distance between tunnels (RIV-78):** 600 blocks; a tunnel comes closer only to join or leave another one.
- **Without a roof:** at most 600 blocks of a link or of a river off its range may lie under ground below y 95. Where the ground is below y 78 the river lies open in a valley of its own (pink on the maps).
- An underground river that touches no other and is shorter than 434 blocks is dropped; branches may be short. Rivers are worked out per landmass, more tries on more than 20 km², so they are the same whatever section a map shows.

  Roll 1, landmasses the sections touch: number of rivers before this round -> now.

  | Seed | Sea level rivers | Along ranges | Links |
  |---|---:|---:|---:|
  | 35 | 6 -> 8 | 15 -> 10 | 15 -> 5 |
  | 36 | 13 -> 15 | 14 -> 6 | 21 -> 8 |
  | 47 | 10 -> 10 | 20 -> 5 | 16 -> 7 |
  | 48 | 12 -> 15 | 23 -> 14 | 25 -> 15 |
  | 49 | 13 -> 16 | 20 -> 7 | 12 -> 9 |

  Of the 44 links now, 31 end at a cliff, 11 at a lake or river, 1 at a plain coast, 1 at another tunnel. Only one of these 42 range rivers has a single end at its range (seed 47, RIV-73).
- **Lakes a little above sea level** (RIV-63 to RIV-65, RIV-77; first version, `continents_src/high_lakes.py`) are placed last, as features:
  - Where: flat ground of y 65 to 96 (at most 9 blocks between the lowest and highest tenth around the lake), away from ranges, 350 blocks or more from the sea, 260 from a river or tunnel, 700 from another lake.
  - How many: about one per 12 km² of land; 130 to 560 blocks wide asked for. On the landmasses of the six maps 111 lakes with the extra ones below: 61 below y 80, 30 at y 80 to 99, 20 at y 100 to 149.
  - Extra lakes up to the tree line (RIV-96, RIV-94, RIV-102): on ground of y 86 to 160, water at y 156 at most, at 40 % of the usual rate at y 85, rising slowly to the usual rate at the tree line. What the ground has to offer
    gets looser with height: up to 12 blocks of difference around the lake at y 100, 30 at y 156; 350 blocks from a range line at y 100, 120 from y 120; widest asked for 560 at y 100, 260 at y 156. The 20 lakes from y 100 up
    are 89 to 480 wide, 180 in the middle case. Above the tree line the chance falls again (later).
  - Shape: the ground is worked out as if a sea level lake were there, with the same noises, and that basin is lifted to the height of the spot. Shore and bed are therefore those of a terrain lake. On seed 34 the middle
    depth is 5 to 9 blocks, like sea level lakes of that size (6 to 9).
  - Water level: 1 block under the lowest tenth of the ground around it, then lower until the shore closes, so no dams are needed. In the mod small gaps in the shore (up to 1 % of it on seed 34) have to be filled by a block or two.
- **Elevated rivers** (RIV-79 to RIV-81, RIV-98, RIV-102, `continents_src/flowing.py`): out of the lakes above sea level, lowest lake first, at most one each. Level for as long as possible, then a short, steep drop to the next
  level stretch. The water never rises.
  - First check, very cheap: at most 600 blocks long and 75,000 blocks dug, to the sea, a river or any lower lake, whichever costs least.
  - Second check, when the first finds nothing: at most 2,400 blocks long and 260,000 dug, from y 80 up 25 blocks longer and 3,000 more dug per block of height; only to a river or any lower lake. Lower lakes and elevated rivers
    count (RIV-94). Never through the sea, a higher lake or another elevated river; staying near another one costs up to five times as much. Over a tunnel only while the water stands at y 74 or higher.
  - Third check, from water at y 90 up: a tunnel down at 45 degrees into an underground river that is there already (RIV-54, RIV-57, RIV-58), with at least 5 blocks of rock above it.
  - Price: the way itself, more toward the north than the south (RIV-15), plus the blocks dug. Blocks dug = bed 2 deep and 8 to 16 wide (by the size of the lake) and banks that rise 1 in 2. The way never needs a cut of more than 18.
  - Level stretches: a drop falls up to 6 blocks per 10 of way, and each one saved may cost 8,000 more blocks dug. For that the water may lie up to 12 blocks deeper than the ground asks for. Drops under 3 blocks are avoided.
  - Six maps, roll 1, 111 lakes: 93 rivers, 18 lakes stay closed (4 of the 20 from y 100 up). 51 from the first check (38 to the sea, 12 to a river at sea level, 1 to another elevated river), 41 from the second (21 to a river and 11 to
    a lake at sea level, 8 to a lower lake above it, 1 to another elevated river), 1 drains into an underground river.
  - In the middle case a river is 550 long, 90 % of it level, with 2 drops and a longest level stretch of 370; the largest are 2,230 long, 10 drops and 1,530 level. Deepest cut 7 in the middle case, 20 at most.
  - Not in this layer: side arms, lakes above the tree line, current.
- **Ponds** (RIV-85, RIV-90, `continents_src/ponds.py`): every lake above sea level looks for 1, 2 or 3 places (30, 40, 30 %), 120 to 650 blocks from its shore, with water at least 2 blocks below its own, 110 from other water, 260 from
  another pond and 90 from a stream that is already planned, where a stream can get to. A place no stream reaches gets no pond.
  - First the hollows the ground already has, at least 1.5 deep. Water as high as the shore allows, lower where it would be wider than 130 blocks.
  - Otherwise flat ground (at most 6 blocks of difference around it): a soft dent 3.5 to 5.5 deep, up to 3 more where that is needed to get below the lake. The ground itself draws the shore, as for lakes (RIV-65).
  - In both groups the place farthest from the others wins: a place counts as worse within 300 blocks of the lake, 600 of another pond and 250 of a planned stream.
- **Source ponds** (RIV-93 to RIV-95): drawn over all land, 1 per 10 km² near sea level, rising to 1 per 2 km² at y 100 (35 % more spots are drawn, because about one in four has no way down). Within 200 blocks of the spot a natural
  hollow is taken, else flat ground; water at y 63 to 100, 110 from other water, 260 from other ponds. They may lie near ranges. Each needs a stream to lower water, up to 2,400 blocks long, 144,000 dug and 18 deep; without
  one it is not placed. Most failures up high are basins closed in by mountains, where only a cut of 30 to 40 blocks would get out.
  - Six maps, roll 1: 138 source ponds, 96 in natural hollows, 30 to 129 wide, water at y 68 to 100: 60 below y 80, 63 at y 80 to 89, 15 at y 90 to 100, where there is little land.
- **Streams, first layer** (`continents_src/streams.py`), 3 or 4 blocks wide with 1 block of water, banks that rise 1 in 1. They never rise, never cross other water, and end where the water is lower.
  - Lake to pond: at most 1,000 blocks long, 30,000 dug, 12 deep.
  - Spreading (RIV-89): right beside other water a stream costs up to six times as much, less with distance, nothing extra from 160 blocks. A lake's second or third pond stream may start at the lake or split off an earlier
    pond stream of that lake (at the price of 100 blocks), whichever is cheaper. So ponds in the same direction share one stream that forks; it counts as one of the 3 (RIV-97).
  - Single streams, lowest start first, so that higher ones can run into them: out of lakes (up to 3 from the shore, RIV-86), flowing rivers (one start per 400 blocks), ponds and source ponds (one, a second one in 25 %). 90 % look for
    a lower pond within 900 blocks of way first (RIV-88). Otherwise, in 60 % (ponds 85 %, source ponds always), they take the cheapest way to a river, lake or other stream, but only as a real shortcut: the way by water has
    to be at least 1.3 times longer, or there is none (RIV-87).
  - Aggressive means: up to 1,400 blocks long, 84,000 dug and 18 deep, digging at half the price of a stream to a pond, and a straighter line.
  - Six maps, roll 1: 138 ponds of lakes (lakes with 0, 1, 2, 3 ponds: 10, 37, 31, 13), 49 of them in natural hollows, and 447 streams: 173 out of source ponds, 159 out of lakes, 74 out of ponds, 35 out of flowing rivers,
    6 that split off a pond stream. 237 end in a pond, 90 in a river and 26 in a lake at sea level, 48 in another stream, 33 in a flowing river, 13 in a higher lake. In the middle case a stream to a pond of a lake is 410
    long and falls 2, one out of a source pond 400 long and falls 10 (up to 2,300 and 32). Ponds spread out, so few need a fork.
  - Not in this layer: arms that split off and rejoin on purpose, streams out of sea level water (it cannot fall), springs, water above y 100 and in mountains.
- **Still rivers above sea level** (older trial, not drawn; replaced by the elevated rivers above, RIV-98): in highland biomes, outside the ranges, where the ground differs by at most 28 blocks within 120; one
  height from end to end, cut up to about 17 deep. Both ends drain into underground rivers that are there already (RIV-58), straight down at 45 degrees. Room for them on seed 34: one of 370 blocks in the area, whose
  highland is hilly; 12 or 13 on the large land in the north, 330 to 1,570 blocks long, y 104 to 141 (counted before RIV-58).
- **Rivers above sea level** (older trial, not drawn; replaced by the elevated rivers above): one leaves every lake above sea level. It never rises, cuts at most 24 deep, and prefers south. On all of seed 34 about 50 per roll: 20 reach water at sea level, 18 the sea, 13
  another river or lake. 11 or 12 of those 18 or 19 reach the coast at y 73 or higher and fall; the highest starts at about y 138.
- **Waterfalls:** a flowing river goes down at most 1 block in 8, as plain water does. Where the ground is steeper, the bed is cut up to 10 blocks deep to keep that slope; what is still steeper, and at least 3 blocks high,
  is a waterfall. The same rule decides at the coast (RIV-44). In the area itself every river gets down smoothly; the cliff river drops 8 blocks over 50 below its lake and 73 over 90 at the cliff.
- Missing: streams into the sea (RIV-99), side arms, lakes and water above the tree line, springs.

### 6.1 Three areas, three rolls each (RIV-34 to RIV-38)

Drawn before the lakes of 6.0: the same command now draws all waters.

One river per 20 km2, on 4,000 x 4,000 blocks of temperate land. The valleys are cut into the ground: 1 in 4 on the plains, up to 1 in 2 near hills.

| Seed | Middle | Picture |
|---|---|---|
| 34 | -2,000, -3,400 | [topo_34_rolls.png](seed_preview/topo_34_rolls.png) |
| 35 | -3,100, 1,800 | [topo_35_rolls.png](seed_preview/topo_35_rolls.png) |
| 36 | 1,700, 3,300 | [topo_36_rolls.png](seed_preview/topo_36_rolls.png) |

![Seed 36](seed_preview/topo_36_rolls.png)

`python3 tools/topo_map.py 36 --at 1700 3300 --water trial --rolls 1 2 3 --px 2400` draws one. Whole worlds, three rolls each, with the old tunnel price of 7 and the new one of 22 in highland:

| Seed | Rivers | Length per roll | In tunnels, old / new | Under highland, old / new | Longest tunnel, old / new |
|---|---:|---:|---:|---:|---:|
| 34 | 13 to 14 | 94 km | 40 / 31 % | 18 / 6 % | 10.9 / 10.4 km |
| 35 | 11 to 12 | 81 km | 45 / 43 % | 22 / 8 % | 6.8 / 6.7 km |
| 36 | 11 to 12 | 78 km | 55 / 43 % | 21 / 7 % | 13.7 / 11.0 km |

- The longest tunnels now run under mountains. Nothing limits their length.
- Huge high lakes: 0 to 3 per world and roll, 1 on average, up to 2,000 blocks wide. None lies in the three areas.
- The sea level lakes are those of the old design, with their blocky outlines. They need the new rules too.
- Some rolls come out one river short, where no free start was found.

### 6.2 First round: how many (RIV-32)

Drawn before RIV-34 and RIV-38, with one tunnel price for all high ground.

![Nine maps of seed 34](seed_preview/sea_rivers_34_count.png)

One river per 20, 30 or 40 km2 of a landmass (rows), three random rolls (columns); landmasses from 9 km2. Script: `continents_src/sea_rivers.py`, prices in `KN`.

| One per | Rivers | Length | In tunnels | Longest tunnel |
|---|---:|---:|---:|---:|
| 20 km2 | 15 | 90 to 101 km | 37 to 46 % | 5.7 to 8.7 km |
| 30 km2 | 10 | 62 to 76 km | 25 to 40 % | 3.0 to 8.5 km |
| 40 km2 | 8 | 52 to 56 km | 26 to 40 % | 3.0 to 8.5 km |

- **Route:** coast to coast, or from a sea level lake to a coast (35 %). Low ground costs 1 per block, a cut grows with the square of its depth (about 8 at y 82), a tunnel costs 7 plus 600 per
  mouth, a strip of 500 blocks along the coast 4 times as much. The ground under the open valleys is at y 73 to 78 at the median, instead of 82; 6 to 8 % of their length is above y 85.
- **Long tunnels** lie under the northern highland, which is above y 95 almost from coast to coast.
- **High lakes and ponds** stand in natural hollows from y 110 up. Filled to the brim, one hollow is 3,650 blocks wide, so hollows wider than 600 blocks are filled less high, until they fall into smaller lakes.
  Kept with 900 blocks between lakes and 650 to a pond: 37 lakes (15 of them wider than 300 blocks) and 36 ponds. The same in all nine maps.
- Not drawn: side arms, underground branches, everything that flows. Valley sides (RIV-31) are not in the ground yet. Heights are one value per 20 blocks.

## 7. Creative Streams (design)

Mod id `creativestreams`. Each part is built on its own and has its own switch: sea level rivers, underground rivers, flowing streams, flowing rivers, elevated static rivers, waterfalls, sources (lakes, ponds, later springs).

- **Plan first.** The whole network of a landmass is worked out before its first chunk. Heights are fitted from the outlet upward; a side stream takes the height its main stream already has.
- **Terrain interface:** the planner asks for ground height, coast, biome and mountain ranges. First and only user for now: the clustered world. Endless land comes later with a simplified planner (RIV-29).
- **Water blocks:** river water and stream water, blocks of the mod. Proposal: the block is ours, but it reports Minecraft's own water as its fluid, so mods that ask for the fluid see plain water, and a
  bucket or pump takes plain water. To be proven first, with Create, Immersive Engineering and PneumaticCraft pumps.
- **Holding water in:** a bank one block above the water near every drop, a raised bank on the downhill side of a slope, new sources only where water is closed in on all four sides, a pool under each fall.
- **Waterfalls** are steep stretches of the same flowing water, step over step like a very steep stream, wherever a flowing river cannot go down smoothly (RIV-45). Later: sheer and overhanging falls (`biomes #40`).
- **Underground rivers, later** (after elevated static rivers, `biomes #41`): into a higher lake, level if possible, otherwise turning up near the end into its bed with the end of the tunnel flooded.
- **Elevated rivers** come out of elevated lakes: still, level stretches as long as the ground allows, joined by short, steep drops of flowing water (RIV-56, RIV-98).
- **Downward tunnels:** such a river may drain into an underground river that is there already, straight down at 45 degrees (RIV-54, RIV-58). The water flows down, and the current of the still
  river runs toward the tunnel (RIV-57).

- **In survival** nobody can place river or stream water: picking it up gives plain water. **In creative** two tools, the river builder and the stream builder, change a body of water when they attack it: a stick
  recolored blue and one recolored green, with the enchantment glint. Texture: the vanilla stick through `palette_swap.py`; the owner picks the palettes. Exact effect: RIV-D9.

| Water | Surface | Current | Direction |
|---|---|---|---|
| Flowing stream, flowing river | Moves | By slope, width and depth | Downhill, southward if it can |
| Elevated static river | Still | By height and size | Lower end |
| Sea level river | Still | Weakest | Toward spawn when possible |
| Underground river | Open | Strong: a boat is much slower against it | Along the mountain range |
| Lake, pond | Still | Near the outlet only; weaker in ponds | Outlet |

- **Water wheels:** Create 0.5.1.i reads the flow direction of the water around a wheel, not its strength (checked in the jar), so the speed needs a change of ours. Immersive Engineering's wheel: not looked at yet.
- **Fishing:** the current carries the bobber, a faster current means more bites, and the fish trail follows the bobber. Stardew Fishing holds the bobber still during its minigame: to be checked together.

**To check in the game** (first build with water in it): whether nearly level streams look right (a typical one falls 2 blocks in 300, RIV-91), pond size and stream length (RIV-92), distance between streams and ponds (RIV-100).
**Later, when generation is complete:** the speed of the current differs by depth and by distance to the bank (RIV-103).

## 8. Preview worlds in the game (RIV-104 to RIV-116)

The game builds the world of a map in a stripped instance. Nothing of it ships; the finished generation is step 6.

- **World file:** `continents_src/world_export.py` writes one seed and roll as a file: the land, range and erosion values the map was drawn with, the biomes, the outline, the basins of the lakes above sea level, and every river as a line
  with its water height and width. Adding a seed or a roll is one more file and a restart.
- **Creative Preview** (`development/creativePreview`, never in `mods/`): each file in `creativepreview/` of the instance is a dimension of that name with its own seed. The pack's formulas run with the file's values in the places of the three
  noises, so ground, cliffs and caves are the game's own. Then lakes and rivers are cut in, before grass and sand are laid.
  - Around river and lake water three blocks of rock stay closed, also where a cave would cut in. Tunnels are arches, 12 blocks high at most over the water.
  - Cave biomes, ores, dungeons, springs and lava lakes are left out. The game rules stop creatures, weather, daylight and random growth, so that the laid water stays still.
  - Commands: `/cpreview go <world>`, `speed <1 to 40>`, `pregen <world>`, `status`, `stop`, `list`. Several worlds are generated one after another; a stopped run goes on where it was.
- **Check:** `continents_src/world_check.py` reads the finished world and compares ground, water heights and open places with the file.
- **Instance:** `tools/preview_instance.py GAME_DIR` fills an empty instance (Minecraft 1.19.2, Forge 43.3.9) with ten mods, the pack's configs, the world files and a save of the same name. World files that are no longer used go to `creativepreview/old`. Distant Horizons only shows chunks that exist there.
  The player arrives as a spectator in an empty overworld, where a world that is not finished starts to generate by itself; once all are finished the player arrives in the first one. Run it again after a rebuild or a new world file; saves stay.
- **First world, 2027-01-01** (`s35_r1_lake111`, 1,232 x 1,024 blocks, seed 35): [from above](seed_preview/preview_s35_lake111_above.png), [in the game](seed_preview/preview_s35_lake111_game.png). Half of the ground is within 0.7 blocks of the
  map, all lake and river water stands at its height. At steep slopes nine of ten points are within 10 blocks.
- **Time and space, measured:** 41 to 46 chunks a second on a server, 32 to 37 in the client with the game open. The west continent of seed 35, roll 1 (`s35_r1`) has 141,514 chunks: about 70 minutes in the client, 2.1 GB.
  Seed 34 roll 2 (`s34_r2`) has 85,388: about 40 minutes, 1.3 GB.
- **Ground 4.3 blocks lower than on the maps.** Measured in a save of the pack (6,046 points, the same from y 64 to 160) and in a preview world. All continent and river maps show the ground too high by that much. The world files add it, so
  that the game shows the map. The real generation raises the ground by the same 4.3 (RIV-115).

## 9. Beds, banks and shores (RIV-117 to RIV-119, RIV-155 to RIV-159)

Measured in the test world on seed 35 ([lake from above](seed_preview/preview_s35_lake111_shore.png), 5 pixels per block). How other mods do it: [river_mods.md](briefs/river_mods.md) 2b.

| Seen | Measured | Cause |
|---|---|---|
| Plain beds and banks | Beds are 49 to 69 % dirt; 59 % of the first blocks beside the sea level river are grass, 87 % from the second on | Nothing of ours lays blocks: the land's own surface runs on under the water |
| Banks look the same everywhere | Sea level river, middle heights over the water: 1 block at 3 to 6 blocks out, 2 at 6 to 12, 5 at 12 to 24, 9 at 24 to 48; the same on both sides of a bend by construction | One fixed slope, no flat strip, no noise, no difference between inside and outside of a bend |
| Steep land around the lake | Ground 16 blocks over the water right at the shore (five other lakes on seeds 34 and 35: 3 to 5); south shore 16 up within 8 blocks | The water level follows the lowest tenth of the ground around it, and high lakes may stand on land with up to 30 blocks of difference. The basin is cut in, and the land around it is left as it was |
| Straight shores | East and south shore run along x and z; Of 91 lakes, 11 have more than 35 % of their shore along x or z (even would be 22 %, this lake has 27 %) | The lowered land value is kept on a grid of 50 blocks. Kinks are 1.4 times as strong on its lines, and a lake of 80 blocks is less than two cells wide |
| Gray patches with hard edges | Three bands: light gray terracotta, clay, cyan terracotta | Terralith's own surface of Temperate Highlands, one noise with three limits. In the pack today, wherever that biome is |
| Stone stripes on slopes | Rows of stone and grass, also beside the lake | Terralith's rule for steep ground looks at two neighbors only, so on even slopes it flips from step to step |

### 9.1 Blocks

- **Bands by distance from the water's edge:** deep bed, shallow bed (last 3 blocks), waterline (1 block), shore (1 to 3, changing along the river), bank top (up to 5), then the land's own ground. Wider for wider rivers, never more than about a tenth of the
  width.
- **Patches, not single blocks:** each band has a weighted mix laid in patches of 4 to 6 blocks. Half or more of the shore mix is "keep the ground that is there", so that the bank frays into the land.
- **By biome family** (forest, conifer, grassland, lush, cold, dry, desert, badlands, highland, beach), with own rows for single biomes. One CSV table.
- **By what the water does:** gravel and cobblestone at drops and narrow places, sand and gravel on the inside of bends, clay, mud and silt in still stretches and lakes, bare rock where the bank is steep.
- **Plants last:** grasses, ferns, cane and water plants, thinning out away from the water, from the biome's own list.

### 9.2 Shape

- **Rivers:** a flat strip one block over the water, half as wide as the river and changing by up to half; then a short bank up to 3 high; then a slope that starts at about 1 in 7 and slowly steepens until it meets the land. A noise shifts the whole profile by up
  to 6 blocks. Outside of a bend: steep, little strip. Inside: wide, flat bar.
- **Lakes, place:** the ground at the shore may stand at most about 6 blocks over the water in the middle case. Otherwise the level goes up, or the lake goes elsewhere.
- **Lakes, shore:** lowered land value on a grid of 10 instead of 50 blocks for small lakes, and the shoreline rounded.
- **Lakes, land around:** the same profile as for rivers, wider. The land is drawn toward it, fully at the shore and fading out to nothing within 40 blocks, with a noise of its own (RIV-158). Hills stay, walls become slopes. Large natural cliffs may stay on one side.

### 9.3 Terralith's patches

The bands and the stone stripes are not ours and show far from any water too. Borders of the bands get mixed in patches, and the rule for steep ground looks at the slope over several blocks. Everywhere in the pack (RIV-157).

## 10. Flows: how much water, how large, how fast (RIV-163 to RIV-167)

- **Flow:** the water between two joins, forks, lakes or ends. Its **flow rate** is its average cross section in blocks (a river 13 wide and 3 deep has about 40). It stays the same along the flow, except for shallowing.
- **Lake size** is the flow rate its outlets have on average, with some variation. It belongs to the volume of the lake: what flows in is added to its own share, and a lake too small for its outlet is enlarged. Ponds do the same for streams later.
- **Joins** add up. **Forks** make two new flows; the cheaper way gets more, in proportion to the costs. There are no forks into three, but two forks may be close together.
- **Sections:** every flow is cut into freeflows (falling) and straights (flat for 48 blocks or more; agent default, unconfirmed). Shorter flat pieces belong to the freeflow around them, and small drops far apart count as one freeflow. Every flow starts with a
  freeflow. Width, depth, drop and water speed hold for a whole section.
- **Cross section:** by the flow rate alone. The biome decides between wide and flat or narrow and deep. Flowing rivers: 6 to 20 wide, 2 to 5 deep.
- **Shallowing**, only above sea level: a straight longer than 150 blocks slowly gets wider, flatter and smaller in cross section; near 600 blocks it ends in a pond of its flow rate. A drop on the way starts a new section, with less flow if the water was already shallow.
- **Water speed** of a section: from flow rate, width and depth (deep and narrow is fast, wide and flat is slow). Freeflows multiply it by their drop, which is the height lost over the distance from start to end.
- **Current speed** of a column of water, in the game: water speed x depth of the column x distance from the middle x biome x weather (faster in rain, more in thunder). Too little becomes still. It moves entities, and sets the animation and the particles (foam, splash, mist, bubbles).
  Slower in plains, deserts, swamps, flower biomes and savannas; faster in jungles, cold biomes, badlands and mountains. Flowing water does not freeze. Needs our own water blocks.

| Kind | Flow rate | Direction | Lakes joined to it |
|---|---|---|---|
| Continental river (sea level) | One value from a range, the same from start to end | Toward spawn where possible | Enlarged early to fit, then sinks: they do not grow, and do not count in the sums. Only the river going on is at least as large as the one coming in |
| Underground river | From the size it was placed with; bulges and pinches are sections; more ground above it means faster water | Set last, as the sums need it | The same |
| Sea level link between lakes | From its source; adds less to a lake than other flows, and enlarges one only if it is much smaller than the flow | Toward the lake nearer to a sink; without a sink from the larger to the smaller lake | By the rules above, sinks excepted |
| River above sea level | From its lake | Down | By the rules above |

Enlarging a lake at sea level makes it wider and deeper; its water stays at sea level.

## 11. Next test world (RIV-120 to RIV-162)

Measured in the generated continent of seed 35, roll 1 ([fault map](seed_preview/preview_s35_r1_faults.png)): 179 islets under 1,000 blocks, 169 dry holes, 21 cut peaks, three tunnel ends short of the sea, one river that ends 65 blocks short of the next, one join that sticks out (the northernmost underground river at the continent river; point 10, moved there 2027-01-02).

Seed 35, x -5,900 to -900, z -700 to 5,200, lakes and rivers about 3 times as dense, top of the world at y 384. First one roll, then two more. Generation runs while the player waits in an empty place where nothing else loads.

| Step | What | Rulings |
|---|---|---|
| 1 | Ground: cause of the blocky cliffs, height 384, islets and thin islands, dry holes, cliff skirt, soft patches, no patches on steep faces | RIV-126, RIV-147 to RIV-150, RIV-152, RIV-153, RIV-157 |
| 2 | Network: flow rates and sections (section 10), lakes on plateaus, ends that reach their goal, joins and forks, no runs along coasts, denser | RIV-133, RIV-136 to RIV-138, RIV-145, RIV-151, RIV-154, RIV-163 to RIV-167 |
| 3 | Shape: banks, lake shores, valleys by biome, tunnels, shells, breakouts into caves, mouths, falls at cliffs | RIV-121, RIV-122, RIV-127, RIV-128, RIV-131, RIV-134, RIV-139, RIV-140, RIV-142, RIV-144, RIV-146, RIV-155, RIV-156, RIV-158, RIV-160, RIV-162 |
| 4 | Blocks: palettes, lush and dry tunnels, ores; trees, boulders and water patches that keep off; debris | RIV-120, RIV-123 to RIV-125, RIV-132, RIV-135, RIV-141, RIV-155, RIV-159 |
| 5 | Instance: generation from the empty place, Immersive Weathering and Twigs, one roll | RIV-154, RIV-159 |

Calculated water speeds are kept in the world file and can be shown by a command; the water itself stays frozen vanilla water. **Later:** own water blocks with current, white water on the map (`biomes #35`), ponds and streams, and rivers below sea level with the cave update (RIV-143).

### 11.1 Built (2027-01-02)

Map: [seed 35, roll 1, three times as dense](seed_preview/topo_35_dense_roll1.png). In the game: [rivers and lakes](seed_preview/preview_s35_n1_open.png), [tunnels, a mouth and a join](seed_preview/preview_s35_n1_tunnels.png).

- **World file `s35_n1`:** 94,552 chunks, 10 lakes above sea level (y 76 to 197), about 45 minutes and 2.7 GB (35 chunks a second on a server). Files of the version before (`s35_r1`) cannot be read any more.
- **Blocky cliffs (RIV-149), cause:** Tectonic's rugged land (`tectonic:overworld/wackiness`) is switched on by the sign of the ridge value. Our ridges jump from -0.22 to 0.22, so it starts at full strength from one block to the next.
  The preview fades it in over 130 blocks, at 0.8 of its strength. The real continents need the same (`biomes #34`).
- **Ends (`flows.py`, `tidy`):** every end meets the sea, a lake or another river, in the direction of that river. Rivers no longer run along a coast. One end outside the test area, at 6,860, 12,420, still meets nothing.
- **Tunnel mouths:** a valley ends where a tunnel begins. Without that rule the mouth of a river cut its wide valley into the mountain on both sides of its tunnel.
- **Water of the frozen plateau lake:** Immersive Weathering's icicles covered it in dense fields; they keep off lakes and rivers in the preview.
- **Waiting place:** Terralith replaces the overworld with its own, also in a world made as empty. Creative Preview now sets the empty one itself.

**Agent defaults, unconfirmed:** a straight starts at 48 blocks; plateaus need 110 blocks of flat ground at y 150 or more, two of three get a lake; valleys of tunnel mouths 28 blocks at most; rugged land at 0.8.

**Not built yet:** breakouts between basins (RIV-144); ways from tunnels into caves are alcoves only (RIV-142); forks differ only by rounding and wobble (RIV-133). Overhang waterfalls into the sea are built (RIV-127), but this roll has no river that reaches a high enough cliff.

## 12. The owner's look at `s35_n1` (RIV-168 to RIV-216)

The owner generated the world (94,552 chunks in 44 minutes, none failed) and flew over it on 2027-01-02. **Nothing of this section is built; it is the input for the next rivers session.** Pictures, each with place and time of the screenshot:
[tunnels T1 to T9](seed_preview/notes_s35_n1_tunnels.png), [joins J1 to J9](seed_preview/notes_s35_n1_joins.png), [banks and shells B1 to B9](seed_preview/notes_s35_n1_banks.png), [lakes L1 to L9](seed_preview/notes_s35_n1_lakes.png),
[coast and mountains C1 to C9](seed_preview/notes_s35_n1_coast.png).

Better than before, by the owner's words: tunnel cuts, shape of the shells, place of the block palettes, width of the continental valleys, coasts.

Each ruling from RIV-168 on is marked **Request** (something to add or change), **Fix** (an observation that should change) or **Unclear** (to be reviewed with the owner first, step 1 of 12.5).

### 12.1 Faults and causes

| No. | Seen | Cause | Sure? | Fix | Pictures |
|---|---|---|---|---|---|
| 1 | New land at the foot of sea cliffs | The rule that fills dry holes (RIV-153) also works along the open sea. It holds for 100, 97 and 76 % of the strips at the east, south and west coast, but for 16 to 44 % of all ground there | measured | Fill holes only where no open sea is near | C1 to C3 |
| 2 | V-shaped walls and scars where rivers meet | Only the nearest river sets level and valley, so two valleys of different height meet in a wall on the line halfway between them (-2,500, 1,877: valleys of 60 and 89 blocks) | measured | Blend all rivers nearby by weight | J1 to J6 |
| 3 | Flat roof at a tunnel mouth | The roof is cut at 8 blocks under the ground, so flat ground gives a flat roof | from the code | Roof keeps its own arch; ground over it is raised where it is too thin | T9 |
| 4 | Lip between river and lake, step at tunnel mouths | A river is not cut inside a lake. The lake is about 1 deep at its edge, and the river gets a quarter shallower at its end | from the code | Cut the river on into the lake, down to the lake's bed; no shallowing there | B7 to B9 |
| 5 | Wide, flat, shallow lakes | Depth is 4 to 9 by width, reached 26 blocks from the shore and level after that | measured | Bowl over the whole width, depth by RIV-D19 | L1 to L3 |
| 6 | Flat floors beside tunnels | The wall of a tunnel gets a solid floor at exactly y 62 where a cave opens above it | from the code | Floor height with noise, sloping up into the cave's wall | T2, T8 |
| 7 | Lakes with straight shores | Lowered land value on a grid of 50 blocks (section 9); the grid of 10 planned in 9.2 was not built | likely | Build it | L4 to L6 |
| 8 | Straight pillar in a tunnel | A pinch: the width falls by up to 11 blocks within 20 to 30 | likely, not proven | Longer, uneven pinches; wall noise over the full height | T7 |
| 9 | Mossy beside bare stone | Lush and ore blocks are laid only on the tunnel's own walls; caves and cuts next to it stay plain | from the code | Fade in patches into the stone around | T1 to T3 |
| 10 | Mounds and pits at banks | **Open.** Mounds at -3,754, -611 and -2,532, 1,437 have one river nearby only, so it is not no. 2 | open | First thing to find out | B1 to B3, J7, J8 |
| 11 | Lake clipped by a river, rim at the mountain lake, rounded squares under water | **Open** | open | Find out | J9, L7, L8, C6 |

### 12.2 Entrances of underground rivers (RIV-188, RIV-216)

[Cuts at five heights through four entrances](seed_preview/preview_s35_n1_entrances.png), made and measured with `seed_preview/continents_src/entrances.py`. Thirteen entrances could be read: nine inland, four at low ground or cliffs at the sea.

- **Sunk:** at eight of the nine inland entrances the roof starts 20 to 25 blocks behind the place where the plan starts the tunnel. That is the sum of two things: the open river runs 10 blocks into the tunnel's line, and no roof is allowed inside the open river's rounded end, 12 to 14 blocks more.
- **Cut too far back in the first place:** at all nine, the old hillside would have covered the tunnel with at least 4 blocks of rock from 37 blocks farther out, at seven of them from 70 blocks or more. The plan starts a tunnel by the height limits of RIV-160, not where the hill is high enough to
  cover one.
- **Stretched at an angle:** the cut narrows from its full width to the roof over 40 blocks at y 65, 36 at y 70, 27 at y 76 and 11 at y 82 (middle values). The valley ends by "how much nearer is the tunnel than the river", and the lines of equal difference run diagonally away from the mouth. The blocks follow
  that rule: nothing is cut where both are equally near, a third at 2 blocks of difference, 95 % at 14, all from 16 on.
- **Flat walls:** above about y 76 the whole hillside is cut away up to the roof's start, so the entrance stands in a wall 15 to 45 blocks high.

**Fix for the next session:** start the tunnel where the hill is as high as the roof plus the rock over it; end the open river there without overlap or rounded end; end the valley across the river's direction, over 6 to 10 blocks, each height with its own noise; then fill ground up over and around the mouth.
**Underground river entrance sink** is the distance between the foot of the hill and the roof's start: 0 = the mouth stands out of the hill, today 37 to more than 80. Start with 4 to 8 (agent default, unconfirmed).

### 12.3 Strategies for shells in open caves (RIV-189, RIV-201)

1. **Piles:** from the shell down to the cave's floor, a slope of rubble with an uneven edge, when the floor is at most about 12 blocks below.
2. **Ribs and pillars:** when the floor is deeper, uneven supports every 10 to 20 blocks, thick at both ends, from the same feature as the tunnel pillars (RIV-180).
3. **Grow into the wall:** when a cave wall is at most about 8 blocks beside the shell, close the gap.
4. **Hanging underside:** what stays free gets an uneven lower side with stone teeth in place of the smooth shell.
5. **Move the line:** tunnels cost more through large caves, so that fewer shells hang free at all.

Recommended: 1 to 4 in this order by the space that is there; 5 later, because it changes the map.

### 12.4 New dials

| Dial | What it does | Today | Start |
|---|---|---|---|
| Weavyness | Extra length a continental river may spend on bends in flat land | 0 | 25 % |
| Underground river entrance sink | 12.2 | 37 to over 80 | 4 to 8 |
| Lake depth | RIV-D19 | 4 to 9 | RIV-D19 |
| Debris rate | Boulders, wood, ruins, bones in rivers and lakes | 1 | 0.5, flowing rivers 0.25 |
| Burial depth | How deep debris sits in the bed | 0 | 1 to 3 |
| Longest straight | Longest stretch without a bend | none | 80, along x or z 40 |

All starting values are agent defaults, unconfirmed.

### 12.5 Order of work for the next session

| Step | What | Rulings |
|---|---|---|
| 1 | **Review the unclear rulings with the owner**: RIV-D17 and RIV-D21 to RIV-D27, and the clash of RIV-171 with RIV-210 (RIV-D16). Nothing that depends on one is built before it is answered | RIV-174, RIV-176, RIV-199, RIV-201, RIV-209, RIV-211, RIV-213, RIV-214 |
| 2 | Causes still open: no. 8, 10 and 11, features at chunk edges | RIV-179, RIV-187, RIV-203, RIV-211 to RIV-215 |
| 3 | Rules that make faults: dry holes at the sea, blending of several rivers, lake grid of 10, rivers cut on into lakes | RIV-173, RIV-192, RIV-196, RIV-200, RIV-205, RIV-208 |
| 4 | Entrances, roofs, shells, tunnel walls, pillars, forks | RIV-170, RIV-172, RIV-178 to RIV-180, RIV-188, RIV-189, RIV-201, RIV-204, RIV-210, RIV-216 |
| 5 | Lines and shores: weavyness, straights, own noise for each side, channels, flowing rivers; lake bowls | RIV-177, RIV-184 to RIV-186, RIV-190, RIV-191, RIV-194, RIV-209 |
| 6 | Debris and plants: waterlogged, lying, buried, fewer, driftwood, obstacles; lush limits; palettes | RIV-168, RIV-169, RIV-171, RIV-174, RIV-175, RIV-182, RIV-183, RIV-193, RIV-195, RIV-197 to RIV-199, RIV-202, RIV-212 |
| 7 | Mountains, with `biomes #34`: peaks, slanted mountains, smaller plateaus, grass on steep slopes | RIV-176, RIV-181, RIV-206, RIV-207 |
| 8 | Same box again, compared at the places of the pictures; then two more rolls | RIV-154 |

## Order

| Step | What | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | Topographic map tool, evaluation area, rivers today and planned | agent | 2026-12-31 | n/a | |
| 2 | River mods: rules, licenses, what can be used | agent | 2026-12-31 | n/a | |
| 3 | First questions; the look of the map; design of Creative Streams | owner | 2026-12-31 | n/a | |
| 4 | Trial in the preview: sea level rivers, high lakes and ponds (section 6), temperate | agent | 2026-12-31 | n/a | |
| 5 | Trial on seed 34: real lakes, underground rivers with links, still rivers above sea level (6.0); then, when the still water stands, lakes, ponds, flowing rivers and streams; then seeds 35 and 36 | agent | in part | n/a | step 4 |
| 5b | Preview worlds (section 8): a 1,000 x 1,000 test on seed 35, then its west continent, roll 1; seed 34 roll 2 later | agent, owner looks | 2027-01-01 | both worlds of seed 35 generated and looked at by the owner (RIV-120 to RIV-158) | |
| 5c | Next test world: sections 9 to 11, one roll first, then two more | agent, owner looks | 2027-01-02, first roll | generated and looked at by the owner 2027-01-02 (RIV-168 to RIV-216) | |
| 5d | Second version of the test world: section 12.5, then two more rolls | agent, owner looks | no | not run | first the review of the unclear rulings (12.5 step 1) |
| 6 | Creative Streams: water blocks with current, then each part of section 7 | agent | no | not run | step 5; `biomes #34` |

## Running changes

- 2026-12-31: plan made. Evaluation area, `tools/topo_map.py`, `noise_rivers.py`, four pictures, measurements of section 3.
- 2026-12-31: river mods read (section 4, [river_mods.md](briefs/river_mods.md)); questions RIV-D1 to RIV-D7.
- 2026-12-31: RIV-8 to RIV-15 recorded; maps redrawn at 4,000 x 4,000, steepness shown by the height lines alone (RIV-16); mod behavior side by side (river_mods.md 2a); draft of the network rules (section 5).
- 2026-12-31: RIV-19 to RIV-33: a mod of its own, Creative Streams (section 7); first trial of sea level rivers, high lakes and ponds, nine maps (section 6); RIV-D8 opened.
- 2026-12-31: RIV-34 to RIV-39: highland tunnels dearer, one river per 20 km2 (frozen 40), rare huge lakes, builder tools; three areas with three rolls each (section 6.1).
- 2026-12-31: RIV-40 to RIV-44: lakes with real basins, underground rivers along the ranges with links, rivers above sea level with falls at cliffs, on seed 34 (section 6.0).
- 2026-12-31: RIV-45 to RIV-51: waterfalls wherever a river cannot go down smoothly, meandering underground rivers that mostly link lakes and rivers, map of sea level water only; RIV-D10 opened.
- 2026-12-31: RIV-52 to RIV-54: short separate underground rivers dropped, still rivers on tall flat ground with climbing tunnels, maps with still water only; RIV-D10 answered.
- 2026-12-31: RIV-55 to RIV-60: maps without elevated rivers, six seeds of 10,000 x 10,000, least length 434, rivers per landmass; tunnels drain still rivers downward; ocean currents noted.
- 2026-12-31: RIV-61 to RIV-67: sea level lakes made by the terrain (`lake_basins.py`), lakes before rivers, rivers between lakes and seas, rivers end near a coast; both maps redrawn.
- 2026-12-31: RIV-68 to RIV-70: order and ends of the river draws, lakes passed over by chance, one color for everything under ground; both maps redrawn.
- 2026-12-31: RIV-71 to RIV-78: links between places that are far apart by water, cliffs first, 600 blocks between tunnels, ranges with one end at the sea, fewer range rivers, more continent rivers, open parts in pink; both maps redrawn.
- 2026-12-31: first version of the lakes a little above sea level (`high_lakes.py`), on both maps.
- 2027-01-01: RIV-79 to RIV-81: first layer of flowing rivers (`flowing.py`), drawn as an outline with arrowheads; both maps redrawn.
- 2027-01-01: RIV-82 to RIV-88: ponds below the lakes (`ponds.py`) and the first layer of streams (`streams.py`), both in green; both maps redrawn.
- 2027-01-01: RIV-89 to RIV-97: lakes up to y 100 and more of them higher up, rivers into lower lakes, ponds and streams that spread out or fork, source ponds; both maps redrawn.
- 2027-01-01: RIV-98 to RIV-103: lakes up to the tree line, elevated rivers with level stretches and short drops, tunnels down into underground rivers; ponds and streams parked; both maps redrawn.
- 2027-01-01: RIV-104 to RIV-114: world files and the mod Creative Preview, for looking at the rivers in the game (section 8); maps found to be 4.3 blocks too high (RIV-D11).
- 2027-01-01: test world on seed 35 finished, `tools/preview_instance.py`, file of seed 34 roll 2; holes in the outline of whole continents found in the client and fixed.
- 2027-01-01: RIV-115 and RIV-116: the real generation raises the ground by 4.3 blocks; file of the west continent of seed 35; the owner's instance filled.
- 2027-01-01: first notes of the owner on the test world (RIV-117 to RIV-119); causes measured, section 9 drafted, RIV-D12 to RIV-D15 opened.
- 2027-01-01: the owner's notes on the whole west continent taken in (RIV-120 to RIV-167), faults measured and mapped, flow model (section 10) and next test world (section 11) written; RIV-D6 and RIV-D12 to RIV-D15 answered.
- 2027-01-02: first roll of the next test world built (section 11.1): flow model, new beds, banks and tunnels, taller world, empty waiting place; map and pictures; point 10 of the fault map corrected by the owner.
- 2027-01-02: the owner looked at `s35_n1`; notes taken in (RIV-168 to RIV-216), causes, entrance measurements, dials and order of work in section 12; RIV-D16 to RIV-D21 opened. Saves and map data of the first preview worlds deleted; `s35_n1` stays.
- 2027-01-02: RIV-168 to RIV-216 marked Request, Fix or Unclear; RIV-D22 to RIV-D27 opened; their review is the first step of the next session.
