<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratchpad singles: open decisions

**Type:** decisions doc for [plan_scratchpad_1230.md](plan_scratchpad_1230.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

Kinds: **build** (needed before code), **clarify** (the note reads two ways or clashes), **idea** (optional expansion).

- **D1** (`misc-gameplay #27`) [build]: Slime jar: which jar (Supplementaries jar or a new one), which slimes fit (small only, magma cubes too), and what does the jar show in the slot (a slime chunk indicator)? Rec: Supplementaries jar; small slimes and magma cubes; in the slot it reacts in slime chunks. Answer:
- **D2** (`misc-gameplay #27`) [idea]: Other info items for the slot: barometer (weather), thermometer, calendar, depth meter, Serene Seasons clock? Rec: altimeter, clock, calendar, thermometer. Answer:
- **D3** (`misc-gameplay #27`) [build]: May several info items be worn at once (one slot each, or one slot that cycles)? Rec: two or three Compass slots renamed Info. Answer:
- **D4** (`misc-gameplay #27`) [clarify]: Sticky on hit: all slimes and magma cubes, how long, and does it slow only or also apply the sticky temperature effect? Rec: 5 s on hit, both. Answer:
- **D5** (`misc-gameplay #28`) [build]: Water through fences and gates: full source spreading through them, or flowing water only? Also bars, chains, walls, slabs, doors? Existing farms may flood. Rec: flowing water passes fences, gates and bars; no new sources. Answer:
- **D6** (`dyeing #12`) [clarify]: Bellows processing needs redstone pulses as today, or also a rotation input? Which block reach and time per item? Rec: redstone pulses, 1 block, about 3x slower than a fan. Answer:
- **D7** (`cooking-recipes #3`) [build]: Cauldron cooking: water cauldron over heat, throw ingredients, ladle with bowls? Does it replace the FD pot or add an early tier? Rec: early tier, slower, same recipes as the pot. Answer:
- **D8** (`cooking-recipes #3`) [clarify]: Remove the three canned bell pepper medleys (red, dark, pale), and keep the placeable and bowl forms? Rec: remove only the cans. Answer:
- **D9** (`cooking-recipes #3`) [build]: Ethanol: which new uses (fuel for engines and burners, solvent, sterilizer, drinks) and how good should the yield be? Rec: fuel and solvent; about twice the yield of the next crop. Answer:
- **D10** (`effects #35`) [clarify]: Tipsy and Intoxication: the merged effect takes which name and which behavior? Rec: keep Intoxication with levels; Tipsy becomes level I. Answer:
- **D11** (`tooltips #46`) [clarify]: Goggle stem tooltips: on which items, shown in item tooltips or WTHIT, and who writes the facts and jokes? Rec: materials and tubes, item tooltips, I draft and you edit. Answer:
- **D12** (`tooltips #46`) [clarify]: Tube naming: rename "electron tube" to "redstone tube" in names only, ids unchanged? Rec: names only. Answer:
- **D13** (`cooking-recipes #3`) [build]: Steel cauldron (storage only, new level indicators): how much does it hold against iron's 3 bottles, and any fluid an iron cauldron takes? Rec: 6 levels, same fluids. Answer:
- **D16** (`biomes #37`) [build]: Mining dimensions: one per material (wood, dirt, stone), how are they entered, and do they reset? Rec: three small flat biomes, a portal block each, no reset at first. Answer:
- **D17** (`biomes #37`) [idea]: Amplified terrain: one biome, a new dimension, or the End beyond a radius? Rec: End beyond a radius, after an investigation. Answer:
