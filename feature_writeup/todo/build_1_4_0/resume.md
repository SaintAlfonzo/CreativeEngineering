<!-- SPDX-License-Identifier: GPL-3.0-only -->
# 1.4.0 build: where to resume

**Update 2026-12-29 02:10: steps 1 to 7f are built, installed and committed; every server row, pair and client row of step 9 is done.** Left, in
this order: world generation (`f_world`, `b_crops`, `b_world`, started by `worldgen.sh`, results `perf/runs/r1228b/{f2,b2,b1}_res`),
the performance suite last and alone, then step 10. State and findings: [scratch_run_2026-12-28.md](../../testing/scratch_run_2026-12-28.md)
sections 3 and 4. Session role while a game runs: `test`, not `impl` (its Stop hook runs heavy checks beside the game). The text below is the
older state, kept for its paths and constraints.

State at the pause of 2026-12-28 20:30 (the owner reboots). Written for a **new agent that takes over** the run of
[plan_1.4.0_build.md](../../plan_1.4.0_build.md) and knows nothing of the earlier session.

## The task

The owner asked: "id like you to execute feature_writeup/plan_1.4.0_build.md". The plan's Execution prompt is the brief: read it, then
its rulings (B1 to B156, the newest wins), Agent defaults and Order table, then [agent_rules.md](agent_rules.md). Points that matter most:

- Its one question round is used up. Take the safest default, write it under "Agent defaults" in the plan, and go on.
- First action: `python3 tools/session_role.py impl`. One agent writes code at a time; one game JVM at a time.
- The plan authorizes throwaway servers and clients for step 9. Performance runs come last and alone.
- Never lose data: no item or block id goes without a swap entry (exceptions B33, B54, B81).
- The owner was asked to keep the game closed until told that the fixes are installed. Tell them when they are.
- The owner said they would get screenshots of CQ-FO-87 (whale oil boiling) from the client run.
- Subagents only where they bring no build or run risk (owner, 2026-12-27).

## State

| Step | State |
|---|---|
| 1 to 7, 6b, 8 | built, installed, committed (last: d6a8fd483, eaac2f36e) |
| 7b wood kitchen | written, not compiled by Gradle; look sheets accepted by the runner and linked to the owner, no answer needed |
| 7c rulings B123 to B144 | written, not built into jars; its riskier code was reviewed, nothing found |
| 7d doughs, B146 to B148 | written, not built. B145: the hammer part exists already, item frames taking fluids belongs to the `frames` update (CF87) |
| 7e courier and salt lick (B151 to B155) | **not started**, all questions answered: [art_7e.md](art_7e.md) |
| 7f whale oil boiling (B156) | **not started**: the plan's Order row; code in Creative Delight `fats/WhaleOilCauldron.java` |
| 9 tests | server boots D1, D2, J1, F1 with H1, A1 with K1 and L1, and C1 with E1, H4, I1 done; left: GR-57, SQ-PTH-31, G3, the reruns, every client, world generation and performance run |
| 10 | open |

**Nothing of 7b, 7c and 7d is installed or committed.** The sources are uncommitted in the tree; the edits to `kubejs/` and `config/` are held.

## Saved files (untracked, on disk)

`perf/runs/b140_resume/`; keep it until the steps are installed and committed.

| Path | What |
|---|---|
| `reports/previous_session_summary.md` | the earlier session's own summary: owner messages, constraints, errors and fixes, release notes. Read it once |
| `reports/step7b_report.md`, `step7c_report.md`, `step7d_report.md`, `wood_kit_report.md`, `test_runner_report.md` | the builders' and runner's full reports: defaults, test lines, player-visible changes, what was not verified |
| `uncommitted_files.csv` | every uncommitted file and the step it belongs to, sorted by name patterns: check the diff before staging. "not ours" stays out of every commit |
| `scratchpad/held_7c`, `held_7b`, `held_7d` | live-tree edits, each with `apply.py` (dry run; `--write` needs the go file) |
| `scratchpad/step7b_files.csv`, `step7d_files.csv`, `step7d_handover.md` | commit lists, dough handover |
| `scratchpad/rows.sh`, `stage.py`, `syncrows.py`, `newrows.py` | helpers for TODO rows and for staging one step's files; read them first, they expect the old temp folder |

`perf/runs/wood140/before_world/` and `before.json` are needed by the D2 rerun. The temp folder of the old session is gone after a reboot.

## Order of work

1. Steps 7e and 7f, one code agent at a time (they may also come after the install below, with a second install).
2. With no game or server up: create `go_7c`, `go_7b`, `go_7d` in `perf/runs/b140_resume/scratchpad/`, run each `apply.py` dry, then
   `--write`, in the order **7c, 7b, 7d**, and all of them **before** the build: the jars bundle these scripts. 7c's deletions (16 Fancy
   Crops files) only go together with the new Creative Delight jar. The last dry runs showed no conflict. After 7c run
   `gen_can_types.py` and `gen_crop_worldgen_table.py`, not `gen_soup_soft_fluids.py`.
3. Build (`./gradlew :<mod>:build --offline` from the repo root) and `installToMods`, in the background and without a timeout (3 to 6
   minutes each): creativeCommon first, then creativeCompat, creativeDelight, creativeAtmosphere, creativeEquipment, creativeBrewing,
   creativeWorldgen, creativeEngineering. "<refmap> is not in <jar>" is a stale cache: clean that member, build again. Check with
   `javap` that Creative Equipment's `setChanged` became `m_6596_`. Rerun the seven Creative Delight tests that were skipped for stale classes.
   `test_dyeing` fails on the sharestone until 7c's held tag is applied.
4. **Install, then commit** by path, one commit per step, generated output apart, and push to `agent_staging`. Files shared with the
   planning session (the plan, `plan_wood_kitchen.md`, `todo.csv`, `sources.csv`, `ledger.csv`) hold its uncommitted edits: commit only
   your own lines. The six `*_before_7d.png` under `textureswapper/baking/dough/` need `git add -f`; `renders/dough_review/*_src.png` are
   other mods' art and stay out.
5. `/dumpall` (`tools/dump_client.sh RUN --install`, claim RUNNER.md first), then the generators named in the three reports (physics audit,
   silk touch, block cuts, placeables, JEI order, food tables, dyeing JEI list, texture provenance).
6. The rest of step 9 by the [run doc](../../testing/scratch_run_2026-12-28.md) (section "Resume after the reboot" has the boot commands and
   the rerun list), then step 10 and the hand-over that the Execution prompt asks for.

Resources at the pause: 14 GB free disk (keep 8), 15 GB memory. No Gradle while a game is up.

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
To look at: Upgrade Aquatic clears a phantom's target while the player rested within 72000 ticks, so the five-night rule (B117) may not
hold when other players' sleep skips the nights. Unexplained: FO-84, a milked cow missing once after a restart, not repeated in two more tries.

## Docs left for step 10

- `owner_lists.md`: its questions are answered by B123 to B149.
- `dyeing.md` (gilded boilers 14 -> 16, DY-26), `kitchen.md` line 279 (names a deleted script), `salt.md` section 8 (B155).
- Seven old `sources.csv` rows of the removed crop PNGs.
- `unreleased.md`: the ice cave bullet still says rare ice forms there.
