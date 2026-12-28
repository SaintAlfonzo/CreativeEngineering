# Draft test rows for 1.4.0 build step 5 (Raspberry Pie)

Written 2026-12-28 against commit e7124b43c. Linted and dry-run only: no row has run. "Line" is the line of the table in
[step5_results.md](../step5_results.md) section 4, counted from 1. Before a run, `tools/jarstamp.py pending` must
not list `solRaspberryPie`, `creativeCommon` or `creativeDevtools`.

## Boots and order

| Boot | File and rows | Launch |
|---|---|---|
| G1 | [g_rp_client.qb](g_rp_client.qb): CQ-RPI-129 to -132 | full pack client with the test ladder |
| G2 | same file: CQ-RPI-132 again, CQ-RPI-133 | the same, GUI scale 4 and the creative menu on |
| G3 | [g_rp_server.qb](g_rp_server.qb) section 1: SQ-RPS-17 | standalone server, two restarts |
| G4 | same file, section 2: CQ-RPS-17 | standalone server with a client joined |

Dry-run time without boots: 8 minutes for G1, 4 for G2, 1 to 20 for G3 (its two restarts), 1 for G4.

`T=feature_writeup/todo/build_1_4_0/tests_draft`, from the repo root:

- G1: `run_captures.py serve --file $T/g_rp_ladder.json=defaultconfigs/solraspberrypie/ladder.json`, then
  `qrun.py client GAME $T/g_rp_client.qb RES --rows CQ-RPI-129,CQ-RPI-130,CQ-RPI-131,CQ-RPI-132`. The launch makes the world new, so it is
  seeded with the test ladder; `CQ-RPI-129` reads the rung count from the log first.
- G2: add `--option guiScale=4 --config config/creativecommon-common.toml:creative_menu:disabled=false`; rows
  `CQ-RPI-132,CQ-RPI-133`. Only `CQ-RPI-133` needs the creative menu.

[g_rp_ladder.json](g_rp_ladder.json): 37 rungs; 5, 3, 5, 1 and 8 on the points 1 to 5, 15 on 30. A test file, never for the pack.

## Standalone rig (G3, G4)

The runner tools allow it; nothing has to be built.

- The set `rps only` of `tools/scratch_query/modsets/rps.toml` is Forge and the Raspberry Pie jar, without KubeJS, config or bots. That jar
  nests Apple Pie and Carrot Edition, so it is the shipped standalone state. A set with Apple Pie but without Carrot Edition does not
  exist and would need a jar without the nested one: not covered.
- G3: `qmodset.py build OUT LEVEL B rps only`, boot, `qrun.py run OUT $T/g_rp_server.qb RES --section 1`.
- G4: the capture driver needs Creative Devtools and Creative Common, so the row's `@modset` adds five jars on both sides:
  `qmodset.py build OUT LEVEL B SPEC` with that line, boot, then `qrun.py pair OUT GAME $T/g_rp_server.qb RES --section 2` with
  `--config config/creativecommon-common.toml:creative_menu:disabled=false` and one `--drop` for every other jar. The `--drop` list is
  the `mapfile` line in section 1 of `tools/scratch_query/batches/r1201d/rows/RPS.qb`.

## Rows

| Test id | Line | What it proves | Judged by |
|---|---|---|---|
| CQ-RPI-129 | 1, 2 | 3, 4, 5 and 8 icons on one point; blocks at both ends stay on the paper; hovers | LOOK (rung count by text) |
| CQ-RPI-130 | 5, 6 | Drop and change panel: sums, sources, columns, "+7"; cancel costs nothing; the drop takes slot 1's effect only | LOOK for the lists, text for the result |
| CQ-RPI-131 | 7 | Seven orders of the foods not eaten; the eaten list keeps its own | text (config file), LOOK for icon and order |
| CQ-RPI-132 | 8, 9 | Liquid Diet Log pages, 8 and 6 columns, small GUI | text for the stored drinks and the widgets' places, LOOK for the pages |
| CQ-RPI-133 | 10, 11 | Widget on the creative inventory tab only | text for click and lock key, LOOK for the lists |
| SQ-RPS-17 | 3, 4 | Standalone ladder order; an edited world ladder stays, an unedited one updates | text |
| CQ-RPS-17 | 1, 10, 11 | Standalone: 4 icons at 5, creative widget | text for the click, LOOK |

## Rigs that were never tried

- The hover places on the ladder page and in the panels are worked out from the code for `bookScale` 1.4, `extraWidth` 48 and three
  slots. A hover beside its icon is a rig fault: judge the plain shot and correct the numbers.
- The page order of the Food Dictionary (two pages, eaten, not eaten) in `CQ-RPI-131`.
- The widget is clicked at its place for a GUI of 480x270, 640x360 and 960x540, one after the other; the wrong places are empty.
- Config edits while the client runs (as in `CQ-RPI-108`): the 11 `cfgedit` lint warnings. A value not taken over shows in the shots.
- The shell steps of `SQ-RPS-17` ran on a made-up world folder only.

## Only a person can judge

- Dragging the widget on the creative screen, and whether it is still in place after a relog. The driver has no drag step; the row
  only moves it by config.
- Icons that swap once a second; the feel of the page arrows.

## Not covered

- A widget above or below the inventory that covers creative tabs, and diet effects on the Curios screen: known limits.
- The text drawn in the screens is not readable by the driver. `tools/test_rp_ladder.sh` checks the loss lines, icon cells, drink
  pages and sort orders without the game.

## Older rows that are wrong now

[rows_to_correct_step5.csv](rows_to_correct_step5.csv); `(check)` marks a suspicion. Found by searching, not by running.
