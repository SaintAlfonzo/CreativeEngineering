# Draft test rows for 1.4.0 build step 6

Written 2026-12-28. One section per step part; parts 2 and 3 follow in the same files. Linted and dry-run only: no row has run.
Before a run, `tools/jarstamp.py pending` must not list `creativeCommon`, `creativeBrewing`, `creativeDelight`, `creativeCompat` or
`creativeDevtools`.

## Boots and order

| Boot | File and rows | World | Dry-run minutes, without boots |
|---|---|---|---|
| H1 | [h_brewing_server.qb](h_brewing_server.qb), 7 rows | new superflat, or F1's server after all of `f_food.qb` (same prep, other area) | 5 to 8 |
| H2 | [h_client.qb](h_client.qb), 5 rows: all but `CQ-UI-06` | shared client launch, void capture world | 2 |
| H3 | same file: `CQ-UI-06` | a launch with the icon switched off | under 1 |
| D1 | [f_old_before.qb](f_old_before.qb) section 2, 1 row | the before boot of the wood world, before `d_wood_before.qb` | under 1 |
| D2 | [f_old_after.qb](f_old_after.qb) section 2, 1 row | the after boot of the wood world, last of all rows | 1 |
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

## Older rows that are wrong now

[rows_to_correct_step6.csv](rows_to_correct_step6.csv): 18 entries, found by searching, not by running. Drafts `FO-83` and `KT-39` are corrected already.
Most are keg rows that wait in game ticks or stop the day clock: a keg now needs `/time add`, and a keg set up with `FermentTime` needs
`FermentTimeTotal` beside it.
