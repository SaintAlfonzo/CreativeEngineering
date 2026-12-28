# Draft test rows for 1.4.0 build step 6

Written 2026-12-28. One section per step part; part 3 follows in the same files. Linted and dry-run only: no row has run.
Before a run, `tools/jarstamp.py pending` must not list `creativeCommon`, `creativeBrewing`, `creativeDelight`, `creativeCompat`,
`creativeDevtools`; for part 2 also `creativeEngineering`, `creativeAtmosphere`, `creativeWorldgen`, `solRaspberryPie` and
`creativeEquipment` (its jar comes with step 6 part 3; without it only the rods of `GT-311` fail).

## Boots and order

| Boot | File and rows | World | Dry-run minutes, without boots |
|---|---|---|---|
| H1 | [h_brewing_server.qb](h_brewing_server.qb), 7 rows | new superflat, or F1's server after all of `f_food.qb` (same prep, other area) | 5 to 8 |
| H2 | [h_client.qb](h_client.qb), 5 rows: all but `CQ-UI-06` | shared client launch, void capture world | 2 |
| H3 | same file: `CQ-UI-06` | a launch with the icon switched off | under 1 |
| D1 | [f_old_before.qb](f_old_before.qb) section 2, 1 row | the before boot of the wood world, before `d_wood_before.qb` | under 1 |
| D2 | [f_old_after.qb](f_old_after.qb) section 2, 1 row | the after boot of the wood world, last of all rows | 1 |
| E1 | [e_steady_after_step6.qb](e_steady_after_step6.qb), 6 rows | world A (superflat), any server with that prep; after the `c_gameplay.qb` rows | 10 to 15 |
| H4 | [h_engineering_server.qb](h_engineering_server.qb), 7 rows | world A, the same server as E1 or H1; `CR-126` last | 5 to 8 |
| H5 | [h_client.qb](h_client.qb) section 2, 4 rows | the H2 launch | 3 |
| B1 | [b_world.qb](b_world.qb), sections 1 and 2, 9 rows | one new world on seed 8675309; run the prep of section 2 | about 45000 Chunky chunks, hours |
| F2 | [f_world.qb](f_world.qb) section 2, 1 row | the F2 world: run the prep of section 2 on the same OUT, or a world of its own | one Chunky run of about 780 chunks |

`T=feature_writeup/todo/build_1_4_0/tests_draft`, from the repo root:

- H2: `run_captures.py serve`, then `qrun.py client GAME $T/h_client.qb RES --rows CQ-AL-103,CQ-AL-104,CQ-PO-42,CQ-WL-45,CQ-UI-05`.
- H3: `run_captures.py serve --config config/creativecommon-client.toml:window:icon=false`, then the same with `--rows CQ-UI-06`.
- `run_captures.py serve` has no help option: `serve --help` starts a client.

## Part 1: kegs, Dragon Brew, potions, scripts, window icon

Written against commit ad829293a. "Line" is the line of the table in [step6_1_results.md](../step6_1_results.md) section 6, counted
from 1.

| Test id | Line | What it proves | Boot | Judged by |
|---|---|---|---|---|
| AL-99 | 1, 2, 3, 5 | Loaded and unloaded equal; clock off; pause and resume; one Beer after 40 days, inputs used once | H1 | text |
| AL-100 | 2 | Jerky, a food result: equal on both; a full output slot pauses | H1 | text, one number for the owner |
| AL-101 | 13, section 2 | Times of 1, 2 and 4 days from eight recipes; Cyan Cheese on sugar, not on honey | H1 | text |
| AL-102 | 7, 8 | Dragon Brew in two steps, its effects, the tankard and the bottles | H1 | text |
| PO-41 | 11 | Both potions: brewing, times, no strong form | H1 | text |
| WL-44 | 17 | 29 budding blocks never drop; the tag of the WTHIT line | H1 | text |
| FO-89 | 9, 19, 20 | Dragon Tonic merge, no Bear Dust, the milk can | H1 | text |
| WG-42 | 16 | Frostfire Caves: no soul fire on the ice patches, lanterns stay | F2 | text |
| SWP-27, SWP-28 | 4, 9 | A Beer keg of the old jars at half time stays at half and brews on; Dragon Tonic merges on load | D1, D2 | text |
| CQ-AL-103 | 6 | Keg screen, WTHIT "Time left", JEI days | H2 | LOOK, progress by text |
| CQ-AL-104 | 10, 14 | Dragon Brew, coasters, four Keg fluids | H2 | LOOK, names and placing by text |
| CQ-PO-42 | 11 | Names and times of the bottles and arrows | H2 | text, JEI pages LOOK |
| CQ-WL-45 | 18 | "Doesn't drop" with and without Silk Touch | H2 | LOOK |
| CQ-UI-05, -06 | 15 | Window icon on and off | H2, H3 | text |

Lines without a row of their own: 12 (hidden mold and curds, the new names) is `RC-203` and `CQ-FO-86` of step 4d, written for this
state; 21 (Liquid Diet Log) is not covered: `CQ-RPI-132` drinks no item that has left the drinks tag.

### Questions and known states

- **One batch at most?** The brief and section 3 say that away time finishes at most the batch in the keg. `KegBrew.advance` goes on while
  inputs and room last, loaded or not. Drinks stop by themselves, as the tank then holds the result; Jerky does not: 12 beef should
  become 12 Jerky (four batches) in one absence. `AL-100` prints the number and fails only when the two kegs differ.
- **Soul fire left in Frostfire Caves:** the Frosted Dungeon, a structure of that biome, holds 28 soul fires on soul soil. B20 names the
  patches only, so `WG-42` counts the fire on blue ice and prints the rest.
- The Dragon Brew on a coaster shows the beer tankard until the owner takes the pink one.

### Rigs that were never tried

- The far kegs need their chunk to unload within 15 s; the rows check it by the answer "That position is not loaded".
- `data modify` on a keg stands in for a player's hand; the keg then needs 80 ticks to know its heat again (sleep 6).
- Four lit campfires around a keg for step 5 (hot), worked out from HeatRules; one campfire for step 4 as in older rows.
- [icon_check.py](icon_check.py) reads `_NET_WM_ICON` with `xprop` and `xwininfo`. Tried on other programs' windows, not on a client. It needs X11 or
  XWayland; under Xvfb it finds the window too.
- The JEI hover on the arrow: counted from an older shot at 960 x 540 GUI units. No tooltip in the shot is a rig fault.

### Only a person can judge

- The icon in the taskbar and dock (H2 only proves what the window hands over), and on Windows and macOS.
- Kegs over real sleep, and how four days feel.

### Not covered

- The clock modes other than the pack's (`WORLD_TIME`), kegs without Vinery, kegs in the Nether.
- Food type, diet, physics and placeable lists of the Dragon Brew (step 7).

## Part 2: Steady, coke oven, gear, leaf piles, spiders, world generation

Written against commit 93af0e299. "Test" is the row of the table in [step6_2_results.md](../step6_2_results.md) section 6.

| Test id | Test | What it proves | Boot | Judged by |
|---|---|---|---|---|
| EF-57, EF-58 | Steady walk | Webs, then 24 lanes with and without Steady | E1 | text; soap, spikes, basket LOOK |
| EF-59 | Steady start and end, Steady and Slowness | Speed attribute without moving; gains, holds and Slowness count; sprint while freezing | E1 | text |
| EF-60 | Steady jumps | Honey, snow, powder snow, Sticky, freezing, thick web | E1 | text |
| EF-61 | Steady fall | Same cushion as without, no lock in snow, Slow Falling kept | E1 | text |
| EF-62 | - | Two suspected bugs: razor wire and leaf thorns under Steady | E1 | text, FAIL expected |
| RC-204, RC-205 | Sawdust, partial, full output, hopper | Six ovens; totals through hoppers | H4 | text |
| GT-311, GT-312 | Gear upgrade | Eight crafts and one assembly | H4 | text |
| EF-63 | Tea pipe | Haste of about 20 s | H4 | text |
| PTH-31 | Spider paths | 11 corridors | H4 | text, razor wire times LOOK |
| CR-126 | Deep crops, crop seasons off | Wheat and Nether Wart at Y 47 and 48 | H4 | text |
| WG-43, ST-342 | Islands, island structure | Number and heights | B1 | text |
| ST-343 | Refinery | One ore a pile, by depth | B1 | text, shares LOOK |
| VH-38 | Flesh | None outside the Heap | B1 | text |
| WG-44 | Driftwood | Rates in the jar, counts per biome | B1 | text, counts LOOK |
| MND-61 (section 1) | - | Cave carrots, with the new numbers | B1 | text |
| CQ-BR-111, -112 | Leaf cross, fruit leaves | The captures the owner asked for | H5 | LOOK |
| CQ-EF-64 | Steady texts | Page, ladder, WTHIT, not sunk | H5 | LOOK |
| CQ-RC-206 | - | Half soaked Sawdust, oven screen | H5 | text, screen LOOK |

Scripts: [steady_check.py](steady_check.py), [gameplay_check.py](gameplay_check.py), [structure_check.py](structure_check.py). The first and the
island and driftwood modes of the last were tried on made-up logs and an old world; the others never ran.

### Samples and expected numbers

| Row | Sample | Before | After | Bound and its error |
|---|---|---|---|---|
| WG-43 | 200 x 200 chunks | 17.7 islands | 3.9 | at most 9: wrong FAIL 0.7 %, missed 1.6 % |
| ST-342 | 12 placements | 135 to 165 above ground | y 150 to 230 | y 149 counts as right (question below) |
| ST-343 | 30 placements | 30 iron piles | 28, 21 and 51 % by band | every pile checked; shares printed |
| VH-38 | 7 x 7 chunks in each forest | 708 and 1803 flesh | 0 | none allowed |
| WG-44 | 1024 chunks a biome | tries: 8, 64, 512, 1024 (ocean, beach, river, swamp) | 2, 32, 256, 512 | only "not more than the tries"; no old count exists |
| MND-61 | about 3500 chunks | 5.2 % of moss | about 1.1 % | 0.3 to 2.5 % |

### Questions and known states

- **Steady and razor wire** (`EF-62`): Immersive Engineering divides the motion by 5 in `RazorWireBlockEntity.onEntityCollision`. No hook
  covers that, so Steady and the spiders are slowed there. The results count razor wire as canceled.
- **Steady and leaf thorns** (`EF-62`): `LeafThorns` lines 58 to 61 divide the speed by the pile's slowdown. A Steady walker in 6 or 7 layers
  reads as a sprinter and is pricked.
- **Hanging Cobweb is not in the pack:** `HeapAllowlist` drops it before it is registered. No row; the player-visible line is void.
- **Island structure one lower:** its lowest layer lies at y 149 to 229, as jigsaw pieces move by their ground level delta of 1.
- The results name a stone lane as control. Smooth stone has its own speed (1.05), so `EF-58` compares with grass.

### Rigs that were never tried

- The pump and open pipe (`EF-63`), the Spout over a Depot (`GT-312`), the hopper pair (`RC-205`): a setup check or the tank tells a dead
  rig from a wrong result.
- Spiders in roofed corridors with an iron golem without AI as target (`PTH-31`); the open corridor is the control.
- Bounds for the bot without Steady (`EF-58`, `EF-60`) are estimates; compare the pair.
- The flat dimensions `zztest:low` and `zztest:high` (`ST-342`, `ST-343`), and DEBUG lines of the islands in `logs/debug.log`.
- `CR-126` and `CQ-BR-111` edit a config while the game runs (lint warning `cfgedit`); both set it back.

### Not covered

- The leaf cross under shaders and for spectators; falling fruit leaves; Steady of another player seen by a client.
- Shift-clicking Sawdust into the coke oven screen; trim on worn armor (players cannot trim leather).
- Natural driftwood in the ocean: a rate of its own needs about 50000 chunks. Effect of `waterReach` 1 on structures.
- Islands over the peak biomes: `/place feature` skips that check, so only the natural ones of `WG-43` can show it.

## Older rows that are wrong now

[rows_to_correct_step6.csv](rows_to_correct_step6.csv): 34 entries (18 of part 1, 16 of part 2), found by searching, not by running.
Drafts `FO-83` and `KT-39` are corrected already.
Those of part 1 are mostly keg rows that wait in game ticks or stop the day clock: a keg now needs `/time add`, and a keg set up
with `FermentTime` needs `FermentTimeTotal` beside it.
