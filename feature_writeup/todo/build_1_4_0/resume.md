<!-- SPDX-License-Identifier: GPL-3.0-only -->
# 1.4.0 build: where to resume

State at the pause of 2026-12-28 (reboot), for the session that runs [plan_1.4.0_build.md](../../plan_1.4.0_build.md).
Read the plan's Execution prompt first; its question round is used up, so nothing more is asked.

**Nothing of steps 7b, 7c and 7d is built, installed or committed.** Their sources are uncommitted in the tree. The installed
jars are those of step 7 (commit d6a8fd483).

## Saved outside the temp folder

`perf/runs/b140_resume/scratchpad/` (untracked) holds what the temp folder held: `held_7c`, `held_7b`, `held_7d` (live-tree edits,
each with `apply.py`), `step7b_files.csv`, `step7d_files.csv`, `step7d_handover.md`, `notes_after_servers.md`, `rows.sh`, `stage.py`.
Never delete it before the steps are installed. `perf/runs/wood140/` is needed for the D2 rerun.

## Order of work

1. Finish step 7d (B150, B145 to B148) from `step7d_handover.md`; then steps 7e (B151 to B155, [art_7e.md](art_7e.md)) and 7f
   (B156), one code agent at a time.
2. With no game or server up: create `go_7c`, `go_7b`, `go_7d` beside the held folders, run each `apply.py` dry, then `--write`, in
   the order 7c, 7b, 7d. The `DELETE.txt` of 7c (Fancy Crops files) only goes together with the new Creative Delight jar.
   After 7c: `gen_can_types.py`, `gen_crop_worldgen_table.py`; not `gen_soup_soft_fluids.py`.
3. Build and install creativeCommon, creativeCompat, creativeDelight, creativeAtmosphere, creativeEquipment, creativeBrewing,
   creativeWorldgen, creativeEngineering. Check with `javap` that Creative Equipment's `setChanged` became `m_6596_`. Install, then commit
   by path (step lists above; leave the owner's and the planning session's files out), then push.
4. `/dumpall`, then `item_physics_audit.py`, `gen_silk_touch_blocks.py`, `gen_block_cuts.py --check --blocks <dump>`, the placeable
   catalog, the JEI order test, the food tables and the dyeing JEI list.
5. The rerun list and the server boots left ([run doc](../../testing/scratch_run_2026-12-28.md)), then the client, world generation and
   performance runs of step 9, then step 10.

## Fixes that wait for the same install

| Fix | Where | Rerun |
|---|---|---|
| Hanging signs of cut woods kept no text or item | `SwapRemapper.java` | D2, whole |
| End death rule never kept anything | `EndDeath.java` | SQ-CMP-81 to -85, new world |
| `/leaderboard` worked although off | `FtbLeaderboardMixin.java` | SQ-CMP-87 |
| Dragon's breath lost its bottle in the keg | `neoCraftHelper.js`, `alcohol.js` | AL-102 |
| Canned Powdered Milk took only vanilla milk | `canning.js` | FO-89 |
| Red and black gilded boilers | `ColorFamilies.java` | DY-26 |
| Honey Bread took any bread | `bread_recipes.js`, `buzzier_bees/recipes.js` | passed 2026-12-28 |
| Crop looks above player packs, composter fire values | `WoodArt.java`, `WoodComposterBlock.java` | client look, none |

Rows that step 7c changes and that need a rerun: FO-82, MJ-27, WG-45, PETS-22, DY-28, CQ-DY-29, CQ-CMP-98, CQ-CMP-102, CQ-BP-06.
Unexplained: FO-84, a milked cow missing once after a restart, not repeated in two more tries.

## Docs left for step 10

- `owner_lists.md`: its questions are answered by B123 to B149.
- `dyeing.md` (gilded boilers 14 -> 16, DY-26), `kitchen.md` line 279 (names a deleted script), `salt.md` section 8 (B155).
- Seven old `sources.csv` rows of the removed crop PNGs.
- `unreleased.md`: the ice cave bullet still says rare ice forms there.
