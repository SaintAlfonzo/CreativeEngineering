# Draft test rows for 1.4.0 build step 6

Written 2026-12-28. One section per step part. Linted and dry-run only: no row has run.
Before a run, `tools/jarstamp.py pending` must not list `creativeCommon`, `creativeBrewing`, `creativeDelight`, `creativeCompat`,
`creativeDevtools`; for part 2 also `creativeEngineering`, `creativeAtmosphere`, `creativeWorldgen`, `solRaspberryPie` and
`creativeEquipment`; for part 3a
`creativeEquipment` and `creativeCommon` together; for parts 3b and 3c `creativeCompat` and `creativeDelight` together (the 3b rows
expect the fixes of 3c); for part 3d the new `creativeCompat`, or the tags in `kubejs/data` promise what the jar does not do. `EF-62`, `ST-342` and `SQ-PTH-31` expect the fixes of part 3b (`creativeAtmosphere`, `creativeWorldgen`).

## Boots and order

| Boot | File and rows | World | Dry-run minutes, without boots |
|---|---|---|---|
| H1 | [h_brewing_server.qb](h_brewing_server.qb), 7 rows | new superflat, or F1's server after all of `f_food.qb` (same prep, other area) | 5 to 8 |
| H2 | [h_client.qb](h_client.qb), 5 rows: all but `CQ-UI-06` | shared client launch, void capture world | 2 |
| H3 | same file: `CQ-UI-06` | a launch with the icon switched off | under 1 |
| D1 | [f_old_before.qb](f_old_before.qb) sections 2 and 3, 2 rows | the before boot of the wood world, before `d_wood_before.qb`; its prep copies the Rare Ice jar from `disabledmods/` | 1 |
| D2 | [f_old_after.qb](f_old_after.qb) sections 2 and 3, 2 rows | the after boot of the wood world, last of all rows | 1 |
| E1 | [e_steady_after_step6.qb](e_steady_after_step6.qb), 6 rows | world A (superflat), any server with that prep; after the `c_gameplay.qb` rows | 10 to 15 |
| H4 | [h_engineering_server.qb](h_engineering_server.qb), 7 rows | world A, the same server as E1 or H1; `CR-126` last | 5 to 8 |
| H5 | [h_client.qb](h_client.qb) section 2, 4 rows | the H2 launch | 3 |
| I1 | [i_equipment_server.qb](i_equipment_server.qb), 14 rows | world A, any server with that prep (it installs [equipment_probe.js](equipment_probe.js)) | 8 to 23 |
| I2 | [i_client.qb](i_client.qb), 5 rows | the H2 launch | 4 |
| J1 | [j_compat_server.qb](j_compat_server.qb), 13 rows | a **new** superflat world where no dragon was killed; `SQ-CMP-81` to `-85` first and in order | 11 to 25 |
| J2 | [j_client.qb](j_client.qb), 5 rows | the H2 launch, as long as no other row killed the dragon there | 5 |
| K1 | [k_tweaks_server.qb](k_tweaks_server.qb), 6 rows | world A, any server with that prep (it installs [tweaks_probe.js](tweaks_probe.js)) | 4 to 8 |
| K2 | [k_client.qb](k_client.qb) section 2, 7 rows | the H2 launch, if that one is started with the probe (below) | 5 to 25 |
| K3 | same file, section 1: `CQ-CMP-98` | its own launch **with Distant Horizons** | 4 to 8 |
| K4 | same file, section 3: `CQ-CMP-106`, then `CQ-CMP-101` again | its own launch: slime names swapped, GUI scale 4 | 2 |
| L1 | [l_dyeing_server.qb](l_dyeing_server.qb), 13 rows | world A, any server with that prep (it installs [dye_probe.js](dye_probe.js)) | 8 to 34 |
| L2 | [l_client.qb](l_client.qb), 3 rows | the H2 launch, if that one is started with the dye probe (below) | 5 |
| B1 | [b_world.qb](b_world.qb), sections 1 and 2, 9 rows | one new world on seed 8675309; run the prep of section 2 | about 45000 Chunky chunks, hours |
| F2 | [f_world.qb](f_world.qb) sections 2 and 3, 2 rows | the F2 world: run the preps of both sections on the same OUT before its first boot, or a world of its own | Chunky runs of about 780 and twice 2300 chunks |

`T=feature_writeup/todo/build_1_4_0/tests_draft`, from the repo root:

- H2: `run_captures.py serve`, then `qrun.py client GAME $T/h_client.qb RES --rows CQ-AL-103,CQ-AL-104,CQ-PO-42,CQ-WL-45,CQ-UI-05`.
- H3: `run_captures.py serve --config config/creativecommon-client.toml:window:icon=false`, then the same with `--rows CQ-UI-06`.
- K2 to K4 need `P="--file $PWD/$T/tweaks_probe.js=kubejs/server_scripts/zz_tweaks_probe.js"` on the launch (the client's `kubejs` is a copy):
  - K2: `run_captures.py serve $P`, also good for H2, H5, I2 and J2; `--rows CQ-CMP-99,CQ-CMP-100,CQ-CMP-101,CQ-CMP-102,CQ-CMP-103,CQ-CMP-104,CQ-CMP-105`.
  - K3: `run_captures.py serve --dh --xmx 6G --option renderDistance=8 $P`, `--rows CQ-CMP-98`.
  - K4: `run_captures.py serve --option guiScale=4 --config 'config/creativecompat-common.toml:names:slimes="SLIMES"' $P`,
    `--rows CQ-CMP-106,CQ-CMP-101`, with a result folder of its own.
- L2 needs `--file $PWD/$T/dye_probe.js=kubejs/server_scripts/zz_dye_probe.js` on the launch; it goes beside the `$P` of K2 on the
  same line, so one launch serves H2, H5, I2, J2, K2 and L2.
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
| EF-62 | - | Razor wire and leaf thorns under Steady, as fixed in part 3b | E1 | text |
| RC-204, RC-205 | Sawdust, partial, full output, hopper | Six ovens; totals through hoppers | H4 | text |
| GT-311, GT-312 | Gear upgrade | Eight crafts and one assembly | H4 | text |
| EF-63 | Tea pipe | Haste of about 20 s | H4 | text |
| SQ-PTH-31 | Spider paths | 11 corridors, razor wire judged like webs | H4 | text |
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
| ST-342 | 12 placements | 135 to 165 above ground | y 150 to 230, 216 up over high ground | every one checked; 149 or 215 means a jar without part 3b |
| ST-343 | 30 placements | 30 iron piles | 28, 21 and 51 % by band | every pile checked; shares printed |
| VH-38 | 7 x 7 chunks in each forest | 708 and 1803 flesh | 0 | none allowed |
| WG-44 | 1024 chunks a biome | tries: 8, 64, 512, 1024 (ocean, beach, river, swamp) | 2, 32, 256, 512 | only "not more than the tries"; no old count exists |
| MND-61 | about 3500 chunks | 5.2 % of moss | about 1.1 % | 0.3 to 2.5 % |

### Questions and known states

- **Found by reading, fixed in part 3b:** razor wire slowed Steady players and spiders, leaf thorns took a Steady walker for a sprinter,
  the island structure lay one block too low. `EF-62`, `SQ-PTH-31` and `ST-342` expect the fixed state.
- **Hanging Cobweb is not in the pack:** `HeapAllowlist` drops it before it is registered. No row; the player-visible line is void.
- The results name a stone lane as control. Smooth stone has its own speed (1.05), so `EF-58` compares with grass.

### Rigs that were never tried

- The pump and open pipe (`EF-63`), the Spout over a Depot (`GT-312`), the hopper pair (`RC-205`): a setup check or the tank tells a dead
  rig from a wrong result.
- Spiders in roofed corridors with an iron golem without AI as target (`SQ-PTH-31`); the open corridor is the control.
- Bounds for the bot without Steady (`EF-58`, `EF-60`) are estimates; compare the pair.
- The flat dimensions `zztest:low` and `zztest:high` (`ST-342`, `ST-343`), and DEBUG lines of the islands in `logs/debug.log`.
- `CR-126` and `CQ-BR-111` edit a config while the game runs (lint warning `cfgedit`); both set it back.

### Not covered

- The leaf cross under shaders and for spectators; falling fruit leaves; Steady of another player seen by a client.
- Shift-clicking Sawdust into the coke oven screen; trim on worn armor (players cannot trim leather).
- Natural driftwood in the ocean: a rate of its own needs about 50000 chunks. Effect of `waterReach` 1 on structures.
- Islands over the peak biomes: `/place feature` skips that check, so only the natural ones of `WG-43` can show it.

## Part 3a: shields, gear, grindstone, Bottled Air

Written against commit d96b62213. "Test" is the row of the table in [step6_3a_results.md](../step6_3a_results.md) section 7.

| Test id | Test | What it proves | Boot | Judged by |
|---|---|---|---|---|
| SH-48, SH-49 | 1 | The table of section 2: 19 kinds of hit on eight tiers; under 1 becomes 0 | I1 | text |
| SH-50 | 2 | Behind, above, below, a fall, a saw in front and behind | I1 | text |
| SH-51 | 2, 3 | Falling anvil, lava, burning, powder snow, poison, TNT as the game deals them | I1 | text |
| GT-313, GT-314 | 4, 5 | Echo hits; Haste standing, crouching, switched, beside a potion | I1 | text |
| GT-315, GT-316 | 6, 7 | Tooth knife against armor and a shield; bow, crossbow, trident against the plain ones | I1 | text |
| GT-317 | 8, 9, section 3 | Uses, enchantability, rarity, horse armor, End knives | I1 | text |
| GR-54, GR-55 | 10 to 14 | Click repair, material, refusals, gamerule, deployer | I1 | text |
| GR-56 | 17 | 64 stone counted over ten ways to take or leave them | I1 | text |
| GR-57 | 15, 16 | Enchantment, contents, experience, empty name, two items | I1 | text |
| SQ-CEQ-09 | 19 | Air, no water bottle touched, breaks | I1 | text |
| CQ-GR-58 | 15, 16, 18 | Name box and the key E | I2 | text, box LOOK |
| CQ-GR-59 | 11 to 13 | Refusal message, planks, JEI page | I2 | text, message and page LOOK |
| CQ-GT-318 | 8 | JEI tooltips of seven items | I2 | text, colors LOOK |
| CQ-GT-319 | 20 | 20, 25 and 41 armor points | I2 | LOOK |
| CQ-BP-06 | 21 | Storage pot skin | I2 | LOOK |

[equipment_check.py](equipment_check.py) was tried on made-up logs. The probe was only parsed, with the pack's Rhino; it moves to
`tools/scratch_query/` with the rows (until then the linter does not know `/zeq`: 134 warnings).

### Questions and known states

- Renaming a stack (`GR-56`) looked like it would double it under Pollen's `GrindstoneMenuResultSlotMixin`; it does not. In the Forge class
  `ForgeHooks.onGrindstoneTake` empties both inputs and `onTake` returns before Pollen's code. Clicked through outside the game with Pollen's
  logic mixed in: 22 cases, nothing doubled. The row stays as the check in game.
- Magic for the Dragon Tooth Knife means witches and Magic Resistance weaken it; no row.
- Dragon horse armor: 15 is below the old 18; the owner's question on its recipe is in the results, section 9.

### Rigs that were never tried

- Hits by `/zeq table` are dealt through KubeJS `attack(source, amount)`; each table has a bot without a shield as control. `SH-51` repeats the
  main ones with real sources.
- The name goes in through the menu's `creativeequipment$setName`, not the packet; the packet is in `CQ-GR-58`.
- Bots draw the crossbow in 30 ticks and stand in powder snow for up to 40 s (`GT-316`, `SH-51`).
- Whether Detail Armor Bar draws points that no worn piece gives (`CQ-GT-319`).

### Not covered

- The grindstone screen without Engineers GUIs (needs a launch with another resource pack), runes of Quark on ground items.
- Biomancy spikes, saw blades that run, seething and freezing fans as blocks; the tables use their damage ids.
- Worn skins, and contents in the placed storage pot (known gap).

## Part 3b: End death, pets, waystones, Rare Ice, FTB, fixes

Written against commit 992cc467e. "Test" is the row of the table in [step6_3b_results.md](../step6_3b_results.md) section 5.

| Test id | Test | What it proves | Boot | Judged by |
|---|---|---|---|---|
| SQ-CMP-81 | End death keeps, vanishing | 23 stacks (armor, offhand, Curios, cosmetic armor, wallet, filled backpack) and 30 levels, two deaths, a relog | J1 | text |
| SQ-CMP-82 | End death, held stack | Cursor and crafting grid, also with a full inventory: each once | J1 | text |
| SQ-CMP-83 | Death elsewhere, End death off | Overworld, Nether, two deaths in one tick, Overworld after the End, switch off: corpse | J1 | text |
| SQ-CMP-84 | - | Logged out while dead; dragon killed between death and respawn | J1 | text |
| SQ-CMP-85 | End death after the kill | A corpse with everything | J1 | text |
| PETS-19, PETS-20 | Pet without a bed, feeding, new pet, drum | Never wanders without a bed | J1 | text |
| PETS-21, PETS-22 | Wolf on guard, marking, neutral mobs, guard is saved | Distances, one mark in 10 s, chunk unload | J1 | text |
| PETS-23, PETS-24 | Guard ends, goose and gorilla, Cozy cat, cat on guard | Click, potato, own sitting; follow and mark | J1 | text, cat's glow LOOK |
| SQ-CMP-86 | Waystone, wrong and right tool | Hand to netherite, survival and creative | J1 | text |
| SQ-CMP-87 | FTB commands, force loading | Six work, eight are gone, no force loading | J1 | text |
| SWP-29, SWP-30 | Rare Ice gone | Four blocks, a chest and a bot, before and after | D1, D2 | text |
| CQ-CMP-88 | End death, held stack, line once | The same on a real client | J2 | text, line LOOK |
| CQ-PETS-25 | Mounts | Click mounts, sneak and click guards; the lines | J2 | text, lines LOOK |
| CQ-CMP-89 | Waystone list | 14 of 15 on the first page | J2 | LOOK |
| CQ-CMP-90 | Vines | Color of the grass | J2 | LOOK |
| CQ-CMP-91 | Claims on the map | Color, edge, tooltip, change at once | J2 | LOOK |

Razor wire and thorns are `EF-62` and `SQ-PTH-31` (part 2), the sky island is `ST-342`. The probe [compat_probe.js](compat_probe.js) was only
parsed, with the pack's Rhino; it moves to `tools/scratch_query/` with the rows (until then the linter does not know `/zcp`).

### Questions and known states

Four bugs found by reading are fixed in part 3c, and the rows expect the fixed state: the End death line on a real client (`CQ-CMP-88`),
waystones broken by a bare hand or any tool (`SQ-CMP-86`), `/leaderboard` still there (`SQ-CMP-87`), and the guard of a goose
that the Command Drum did not end (`PETS-20`, now checked by text).

### Rigs that were never tried

- Bots die by `/kill` and respawn by a new login. `/pbot remove` in the tick of the death stands in for a logout on the death screen.
- The first dragon comes when a player is near 0, 0; `SQ-CMP-84` waits for it. `SQ-CMP-85` ends with `/end_island reset`.
- The probe fills backpack, Curios, cosmetic slots and wallet through their capabilities. A slot it cannot fill is a setup fault.
- A pet "that slept" gets its bed by data, not by a night. Sixteen waystones come from `setblock`.

### Not covered, by hand

- The real Respawn button after logging back in on the death screen.
- Claiming and unclaiming by the map's menu and by dragging, and the refusal for another dimension.
- A cat attacking a mob hooked with the feather; guard over a full server restart; guards that fly or swim; the gingerbread man.
- Vines in a swamp and a jungle: the capture world has one biome.
- Hotbar lines for bots: they have no screen.

## Part 3c: Wardrobe backpacks, corpses, feeder, jungle rivers, Nether fog, JEI, goggles

Written against commit 9b2b364b5. "Test" is the row of the table in [step6_3c_results.md](../step6_3c_results.md) section 5.

| Test id | Test | What it proves | Boot | Judged by |
|---|---|---|---|---|
| SQ-CMP-92 | Backpacks | All three kinds filled: use, place, open, pick up, break; items counted at every step; empty ones do not open | K1 | text |
| SQ-CMP-93 | Backpacks | Hopper, dropper and item handlers: out only | K1 | text |
| SQ-CMP-94, -95 | Corpse | 14 corpses hit 8 times; a real one with nothing but Curios | K1 | text |
| SQ-CMP-96 | Feeder | 13 cases, bottles counted, full inventory | K1 | text, the bird LOOK |
| SQ-CMP-97 | `/cc nv`, Squid | On, off, potion, permission; 0.6 blocks after a chunk reload | K1 | text |
| WG-45 | Jungle river | 6000 runs of the placement rules, then plants in generated chunks ([river_check.py](river_check.py)) | F2 | text |
| SQ-CMP-86, -87, PETS-20, CQ-CMP-88 | part 3b's test lines | The four fixes | J1, J2 | text, line LOOK |
| CQ-CMP-98 | Nether fog, Distant terrain | Five biomes; the wastes with and without fog on distant terrain | K3 | LOOK |
| CQ-CMP-99 | Search shortcuts, Fuel line, Slime names | Seven shortcuts and `@minecraft`, fuel times, new names | K2 | text, one LOOK |
| CQ-CMP-100 | Effect page | Dioxide, Collapsing, two long texts | K2 | LOOK |
| CQ-CMP-101 | Villager screen | Mild, cold, hot; two GUI scales | K2, K4 | LOOK |
| CQ-CMP-102 | Goggles | Tank, capacitor, kitchen station, furnace, with and without | K2 | LOOK |
| CQ-CMP-103 | Offhand map | At rest, standing and in a boat | K2 | LOOK |
| CQ-CMP-104 | Squid | Model against a block | K2 | LOOK, size by text |
| CQ-CMP-105 | Backpacks | The screen refuses items, gives them out, no ghost items | K2 | text |
| CQ-CMP-106 | Slime names | The other pair of names | K4 | text |

### Questions and known states

- **Fog on distant terrain** (section 7 of the results): the pair `nether_wastes` and `wastes_far_fogged` of `CQ-CMP-98` is for the owner.
- Ancient remains with Creative Loot's own mark still break at the first hit, with their items as drops, as before. `SQ-CMP-94`
  tests remains with Creative Compat's mark only.

### Rigs that were never tried

- The probe was only parsed with the pack's Rhino. It moves to `tools/scratch_query/` with the rows (until then the linter does not know `/zct`).
- `WG-45` uses two checkerboard dimensions, river with jungle and river with plains: `/place feature` skips the placement rules.
- `/zct vista` looks for the longest free view within 24 blocks. A shot against a near wall says nothing: move and shoot again.
- `CQ-CMP-101` waits 10 s for a new temperature. Judge the marks against the level word on the same screen.
- Filled backpacks are made by the probe, not taken from a 1.3.0 world. The save format is the same.

### Not covered, by hand

- Offhand map while walking, jumping, hurt or rowing; a villager shivering: motion is not judged from shots.
- Overworld after the Nether with Distant Horizons, and a look through a portal: the capture world is void (portal view: `CQ-CMP-41`).
- Fog with shaders; the Engineers GUI pack off for the villager screen; the electrified line of a powered wire; slime subtitles.
- A different `squidScale` on server and client; a river that runs through a natural jungle.

## Part 3d: dye and soap on placed blocks

Written against commit 978468138. "Test" is the row of the table in [step6_3d_results.md](../step6_3d_results.md) section 6.

| Test id | Test | What it proves | Boot | Judged by |
|---|---|---|---|---|
| DY-16 | DY-07 | 14 filled kinds: dye twice in two colors, area reloaded, soap twice, dye, break; items equal to an undyed twin | L1 | text |
| DY-17 | DY-07, Trader | The four Lightman's machines with stock, money, trade and name, the same walk, all parts | L1 | text |
| DY-18 | DY-07 | Campfire, soul campfire, tinted campfire with food. **Expected to fail**, see below | L1 | text |
| DY-19 | Open screen | A second player dyes and soaps a sack, shulker box, toolbox, present, machine that somebody has open | L1 | text |
| DY-20 | section 4 | Vault, shipping container, beds, skull candle unchanged; soapy air leaves owned blocks | L1 | text |
| DY-21 | Claims, Trader | Closed claim, reinforced block, another's machine: nothing changed or used; the owner can | L1 | text |
| DY-22 | Claims | A claim open for use but not for editing. **Expected to fail**, see below | L1 | text |
| DY-23 | Look (text half) | Every block of the pack with a color family, dye and soap, against the color tables | L1 | text, sums LOOK |
| DY-24 | Tools | All 295 unclean pairs but the waystone, shears, hoe, shovel; glow ink and glow wool | L1 | text |
| DY-25 | Look (text half) | Banners and flags, plain and patterned | L1 | text |
| DY-26 | Adapters | Families marked "read"; 12 blocks with a color of their own; water on a turtle | L1 | text |
| DY-27 | Pets | Wolf, cat, shiba, own and foreign; sheep | L1 | text |
| DY-28 | Sharestone | Link list per color, name, id, owner, reload; mossy waystone from either half | L1 | text |
| CQ-DY-29 | Look | 14 blocks as placed, dyed, soaped; food, sword, goods, water, stone still drawn | L2 | LOOK, ids by text |
| CQ-DY-30 | Look, Open screen | Clicks by hand: the client's own block and count | L2 | text |
| CQ-DY-31 | Open screen | A real client with a sack, shulker box or toolbox open while the block is dyed | L2 | text, two LOOKs |

### Questions and known states

Found by reading, not by running. CP = `development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat`.

- **Campfires take no dye in the pack** (`DY-18`): `CP/dyeing/BlockSwap.java`, `takes()`, wants every tag of the old block entity
  back. Unlit Campfire adds `CampfireLitTime` to vanilla campfires, which the tinted ones do not write. `tools/test_dyeing.sh` does not
  load Unlit Campfire. Soap on a tinted one works.
- **The same dye again on a tinted campfire is used up** (`DY-18`), and where a player may not build the click recolors it and drops the food
  (`DY-22`): `CP/dyeing/WorldDye.java` line 45 stops Tinted Campfires' own handler for `CampfireBlock` only, which tinted ones are not.
- **Create's free dye in a claim that is open for use** (`DY-22`): `WorldDye.dye` answers PASS where the player may not edit, then a
  toolbox or valve handle dyes itself. In a closed claim FTB Chunks stops the click first (`DY-21`).
- `DY-24` counts 335 good clicks. The number follows `unclean_blocks.csv`.

### Rigs that were never tried

- `dye_probe.js` was only parsed with the pack's Rhino. The linter warns about `/zdy` until the probe moves to `tools/scratch_query/`.
- The probe sets the FTB claim, the SecurityCraft owner, the shop's stock and the open claim through the mods' own classes.
  A failed owner line in `DY-21` points to the probe first.
- `DY-23` lays blocks without their other half and without support. A bad line of a door, lamp or wall block needs a look by hand first.
- `DY-26`: buffers and headstocks are set, not placed, when the hand cannot place them without a track.
- In `DY-19` the bots have menus but no screens; `CQ-DY-31` has a screen but only one real player.

### Not covered, by hand

- Flicker at the moment of the change, dye and soap sounds: not judged from shots.
- Two real clients, one with the screen open, and the terminal icon of a dyed machine for another player.
- A vault or shipping container of real size; hammocks and bedrolls; pets that stay linked to a dyed bed; using a dyed sharestone.
- The JEI dyeing and soap tabs: after `/dumpworldjei` (step 7). WorldEdit's hook on the block change.
- Chalk, crushed glow ink dye and the rest of DY-14: 1.4.1 or later.

## Older rows that are wrong now

[rows_to_correct_step6.csv](rows_to_correct_step6.csv): 70 entries (18 of part 1, 16 of part 2, 9 of part 3a, 10 of
part 3b, 8 of part 3c, 9 of part 3d), found by searching, not by running.
Drafts `FO-83` and `KT-39` are corrected already.
Those of part 1 are mostly keg rows that wait in game ticks or stop the day clock: a keg now needs `/time add`, and a keg set up
with `FermentTime` needs `FermentTimeTotal` beside it.
