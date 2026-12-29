<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2026-12-28 (r1228b): the superflat server rows of 1.4.0

Step 9 of [plan_1.4.0_build.md](../plan_1.4.0_build.md), authorized by the owner. The batches are corrected copies of the drafts in
[tests_draft](../todo/build_1_4_0/tests_draft/README.md), in `tools/scratch_query/batches/r1228b/`; its `boot.sh` prepares, boots and stops.
Results: `perf/runs/r1228b/<boot>_res/`. Targeted run, so no perf session.

## 1. Scope and order

D1 (wood and old world, old jars), D2 (the same world, current jars), J1, F1 with H1 and the step 7 rows, A1, C1 with E1, H4, I1, K1
and L1, then G3. Not in this run: world generation (B1, B2, F2), client and pair boots, performance.

New rows: `RC-207` and `FO-90` (`m_step7.qb`), `SWP-31` and `SWP-32` (`f_old_before.qb`, `f_old_after.qb`) for section 5 of
[step7_results.md](../todo/build_1_4_0/step7_results.md).

## 2. Run notes

- 15:17 claimed. `check_all.py --fast`: 1 FAIL, `test_lines` (line joins in 36 doc files), not about this run.
- `jarstamp.py pending`: `creativeCompat`, `creativeLoot` and `backportedPowerGrid`, dependency rebuilds without changes of their own.
- 15:24 D1 up: 23 jars of `jar_archive/pre_3c`, scripts and configs of commit `0cdd02ed5`, Rare Ice from `disabledmods/`.
- Pin check: it refused the Rare Ice jar, which has no `mod_sides.md` row. Added to the fixture list `EXTRAS` in `qpin.py` by its
  exact file name; the check stayed on (`--no-pin` not used).
- BF-FIX SWP-29, SWP-30: Rare Ice 0.5.1 has no item, and a block with nothing frozen in turns into ice by itself -> four filled blocks, no
  stacks; rerun PASS. So no old world can hold Rare Ice stacks.
- Correction from the spawning session, 15:28: `DY-18` and `DY-22` are fixed (commit `839002ffd`) and must pass; the notes in the L1 batch
  are corrected.

- BF-FIX PF-127: the wide gauge needs a curve radius of 16, not 10, and the narrow curve's block entity stands one block further ->
  positions and `wood_world.py lane_cmds` corrected; the saved world was repaired with `d_wood_curves.qb` (PF-127R), all six trains reach both ends.
- BF-FIX PF-128: Handcrafted's dining bench takes no cushion -> fixture corrected in `wood_world.py`; `known ok=566 bad=0`.
- 15:45 D1 down. 15:46 D2 up on a copy of that world.
- BF-FIX PF-129, SWP-30: "dummied id(s) handed back" is only logged for a save that was loaded once without the swap lists
  (`GameDataDummySwapMixin`) -> the rows expect the block remap line instead.
- D2 finding, PF-130 and PF-131: placed hanging signs of the cut woods lose text and item (section 3). Cause and fix: the spawning session.

- J1 first boot: `compat_probe.js` and `tweaks_probe.js` could not call `getLevel(ResourceKey)`, `getUUID()` of a bot or `entrySet()` in Rhino
  -> helpers, both copies (also `dye_probe.js`). A too short wait of the runner's own boot script stopped the first server; void results in
  `perf/runs/r1228b/j1_void/`.
- J1 finding, SQ-CMP-81, -82, -84: the End death rule never keeps anything, because YUNG's Better End Island leaves `PreviouslyKilled` true
  from the start (section 3). Fixed in source by the spawning session, waits for a build. The probe's `killed=` counts the Gateways list too now.
- 16:17 J1 again on a new world; two restarts for further probe faults (Cosmetic Armor's `setStackInSlot`, `hasTag()`, `getType()`,
  `distanceTo`, `getPersistentData()` is KubeJS's own compound), then a full pass from 16:35 on.
- A bot's respawn first logs the dead player in from its save. Its levels always stayed and a loss in the respawn half could not show, so
  `/zcp die` empties the bot at that login, as a real respawn starts.
- BF-FIX SQ-CMP-81 to -85: 20 stacks in a corpse, not 21 (FTB takes its quest book and gives it again); the items of a killed corpse are
  removed; the crafting table in the End is used in that dimension. BF-FIX all J1 rows: a cleanup `kill` with nothing to kill tripped the reject list.
- BF-FIX PETS-19 (Alex's Mobs: 1 follow, 2 stay), PETS-20 (the goose sits after the second strike, so two clicks), PETS-21 (a summoned iron golem
  became It Takes a Pillage's clay golem, which killed the Enderman -> `PlayerCreated`), PETS-22 (`due` read from Forge's data).
- The first pass ended with `/end_island reset`, which clears `PreviouslyKilled`. In that state SQ-CMP-81, -82 and -84 pass with the
  unfixed jar, so the rest of the rule works; their verdict files say BATCH-FAULT (false pass), the real result is the FAIL of the first pass.
- BF-FIX PETS-19 again: a crow that picked something up gives it back at the first click; a tame wolf loads with full health. BF-FIX PETS-24: a
  following cat strolls up to about 9 blocks off (five cats watched), so 10 blocks count; the old bed is removed first.
- `boot.sh prep` ran the whole preparation once per section and wiped the files of the section before; it now applies only the further actions.
- J1 finding, SQ-CMP-87: `/leaderboard` works after a server start although it is off (two starts checked); gone after `/reload` (section 3).
- 17:12 J1 down, F1 up (new world; `f_food`, then `h_brewing_server` and `m_step7`).
- BF-FIX ST-340: a jigsaw structure of size 0 never places its first piece -> size 1 with distance 1; needs a restart, then all eight counts as listed.
- BF-FIX LB-18 (the random box can serve its own apple), FO-82 (a goat gives Hearth & Harvest's goat milk), MG-70 (quotes around an item with
  tags), KT-38 (two slabs also make Display Delight's small food plate; Polymorph lets the player choose, so the rack recipes are read by id).
- FO-84 first pass: the milked cow was gone after the restart, everything else was there. The same row passed on the second try and four animals
  in the same chunk survived another restart. Cause not found; see section 3.
- H1 findings, AL-102 and FO-89 (section 3): dragon's breath loses its bottle in the keg, and its pour recipe is gone after `/reload`; Canned
  Powdered Milk takes only the vanilla bucket.
- BF-FIX AL-99: with no player online the day stands still (`time query` twice, 10 s apart), so a bot stands by. BF-FIX AL-100: the full keg is
  read twice. BF-FIX AL-102: Blindness is level 1, the pack's `levelCaps`.
- FO-84 again as an own row (4 cows and a sheep in new chunks, one milked, `/reload`, restart): all five were there with the milk. Not repeated.
- 18:08 F1 down, A1 up (new world; `a_data`, `a_live`, then `k_tweaks_server` and `l_dyeing_server`).
- AL-102 and FO-89 are fixed in source by the spawning session, not installed: rerun after the next Creative Common install. AL-100: an
  unloaded keg makes as many batches as a loaded one (default A24), so its result is right.
- BF-FIX all `/dumpfood` rows of a_data: the script logs its recipe count before the file is on disk; they now wait for the command's answer.
- BF-FIX RC-194, -195, -196, -198 (`expected_recipes.csv`, 29 rows): later steps removed the guardian sandwiches, let the Cheese Burger take any
  cheese and bake Banana Bread in the oven only; Prickly Pear Juice waits for Ecologics; recipe ids carry counts now. RC-198 meat pizza: `rdetail`
  prints three of 59 meats.
- A1 finding, RC-196: Honey Bread's grid still takes any `#forge:bread` (section 3).
- BF-FIX SQ-PSU-02 (eyes and mouth slots in place of the face slot), IP-71 (block tags are printed first), RC-199 (Vintage Delight's cheese slice is a
  removed item -> flaxen wedge), SQ-CFR-09 (a rice bale is a signal source by Farmer's Delight's own `CampfireBaleMixin`).
- `tweaks_probe.js`, `dye_probe.js`: `closeContainer` is `closeMenu` and `hurt` is `attack` in KubeJS; `ItemStack.is` is ambiguous.
- BF-FIX SQ-CMP-96 (Supplementaries places sticks, so a feather), SQ-CMP-97 (squids drop themselves whole by `miners_delight/loot.js`; `execute if
  block` says nothing about an unloaded chunk).
- `creativedelight` fix for RC-196 copied into the A1 server, `/reload`, row again: PASS.
- BF-FIX SQ-CMP-94 (items spilled by corpses of the row before), SQ-CMP-96 (a hummingbird feeder is waterlogged by default and drowned the bird).
- L1: chunks stay loaded for more than 20 s after `forceload remove` -> the unload checks wait 60 s and use `data get block` (DY-16 to -19, DY-28).
- BF-FIX DY-16 (`dye_probe.js`: hopper pot `ExportDelay`, valve handle turned by the click, drops named by their plain item), DY-19 (functions in a
  `case` are not hoisted), DY-23 (glazed terracotta is on Supplementaries' `clean_blacklist`, which the probe now follows as the clicks and the
  JEI list do), DY-26 (the diesel smokestack has no color, a click only switches it; the framed target is red as placed, so blue dye), DY-27 (Cozy's
  Improved Cats replaces a vanilla cat, so its own cat is summoned), DY-28 (spaces in the printed position).
- L1 finding, DY-26: red or black dye on a gilded boiler gives a gilded steel boiler (section 3).
- 19:08 A1 down. `DY-26`: the misspelled ids (`red_guilded_boiler`, `black_guilded_boiler`) are fixed in source by the spawning session; the
  row's line now asks for them, in both copies.
- 19:15 C1 up (new world; `c_gameplay`, `e_steady_after_step6`, `h_engineering_server`, `i_equipment_server`).
- BF-FIX EF-54: Upgrade Aquatic (`UAEvents.onEntityUpdate`) takes a phantom's target away while the player's time since rest is under 72000
  ticks, and `time add` does not move that count -> `/zph rest NAME TICKS` in `cc_phantom_probe.js`; then the phantom hits.
- BF-FIX EF-55: a frightened phantom flies about 80 blocks in its 10 s and stands still past the 4 chunks this server ticks -> a longer forceload.
  A named one turns back at 16 blocks and swings to about 12, so the bound is 9, not 14.
- BF-FIX MJ-22 (the count also sees the 4 iron dusts), RC-201 (`rdetail` prints 60 recipes at most), LTP-19 (a wrong command typed by the
  runner in the same console), RC-204 (quotes around an item with tags; the runner's own commands again), RC-205 (`items` without a radius).
- BF-FIX EF-58: snow melts beside a player in spring, so its lane is laid right before the walk; slime bound 0.85 (0.87 measured: the block's
  own small bounce). BF-FIX EF-62: the plain bot still stood in the razor wire when it was healed.
- BF-FIX GT-312: the Echo Chestplate is `create_deep_dark:echo_armor_chestplate`. BF-FIX SQ-PTH-31: some mobs take 9 s to see the golem -> 30 s.
- BF-FIX SH-48, SH-49, GT-313, GT-316 and SQ-PTH-31: a summoned iron golem became It Takes a Pillage's clay golem without its tags -> `PlayerCreated`.
- BF-FIX GR-57: `equipment_probe.js` could not call `setTag` -> `ItemStack.of`.
- C1 results: EF-54, EF-55, EF-58, EF-62, MJ-22, RC-201, LTP-19, RC-204, RC-205, GT-312, SH-48, SH-49, GT-313 and GT-316 pass after the
  corrections. BF-FIX RC-204: a chunk beside a forceloaded one stays loaded, so both areas go. BF-FIX SH-49: electric hits give Shocked, which
  lowers the shield, so they come last. BF-FIX SQ-PTH-31: a zombie does not see a golem's eyes under the 2-high ceiling -> a villager.
- 20:24 C1 stopped cleanly for a reboot of the machine (owner), RUNNER.md released.

### Resume after the reboot

- **Left:** `GR-57` and `SQ-PTH-31` (corrected, not rerun) on a new world, then boot G3 (`SQ-RPS-17`), then the final report. No world of C1
  is needed. The temporary `zz_` batches are deleted; the corrections are in the batch copies.
- **Files:** `perf/runs/r1228b/resume/` (helper scripts, `server_logs/`), `perf/runs/r1228b/*_res/` (row logs and verdicts),
  `perf/runs/wood140/before_world/` and `before.json` (needed by the D2 rerun). No server folder was kept.
- **Commands** from the repo root, `SP` = a scratch folder:
  `B=tools/scratch_query/batches/r1228b; bash $B/boot.sh prep $SP/r1228b/c2 world_c2 h_engineering_server:1 i_equipment_server:1; bash $B/boot.sh up $SP/r1228b/c2`,
  `bash $B/boot.sh run $SP/r1228b/c2 perf/runs/r1228b/c1_res h_engineering_server --rows SQ-PTH-31`, after its `totals:` line the same with
  `i_equipment_server --rows GR-57`, then `bash $B/boot.sh down $SP/r1228b/c2`.
  G3: `python3 tools/scratch_query/qmodset.py build $SP/r1228b/g3 world_g3 B rps only`, `boot.sh up`, then
  `python3 tools/scratch_query/qrun.py run $SP/r1228b/g3 $B/g_rp_server.qb perf/runs/r1228b/g3_res --section 1`.

**Rerun list** (after the next install of the jars):

| Boot | Rows | Why |
|---|---|---|
| D2 | the whole boot, from the saved `before_world` | hanging signs fixed |
| J1, new world | SQ-CMP-81 to -85, SQ-CMP-87 | End death and `/leaderboard` fixed; -85 kills the dragon |
| F1 with H1 | AL-102, FO-89 | keg and can recipes fixed |
| A1 with L1 | DY-26 | misspelled boiler ids fixed |
| step 7c | FO-82, MJ-27, WG-45 (with `river_check.py`), PETS-22, DY-28, CQ-DY-29, CQ-CMP-102, CQ-BP-06, CQ-CMP-98, CR-126 | the owner's rulings change what they expect |

RC-196 passed with the fixed scripts and needs no rerun.

**Keep for the D2 rerun with the fixed jar** (do not clean up): the world as D1 saved it, never loaded by D2,
`perf/runs/wood140/before_world/`, and its contents list `perf/runs/wood140/before.json`. The prep line of `d_wood_after.qb` copies the
world into each new D2 server.

### Resumed 2026-12-28 21:00: reruns on the jars of steps 7b to 7f

Boots: D1b (old jars, `d1b_res`), D2 (`d2b_res`), E2 (J1's section 1 with C1's and J1's corrected rows, `e2_res`), E1 (F1, H1, L1 and the
step 7 rows, `e1_res`). Verdicts: section 3, "Resumed run".

- D2: the licks of D1b were put into the wood world with `tools/scratch_query/merge_chunks.py`; the region file holds the keg and cheese chunks
  too, so it must not be copied whole.
- BF-FIX PF-131, PF-133: Supplementaries has one block entity type per hanging sign wood; two comparisons in one row are counted together.
- BF-FIX SWP-30: run it first on a fresh D2 world. PF-133 restarts the server (its boot log goes), and the ice melts.
- BF-FIX SQ-PTH-31: a spider may climb the side wall and hang under the corridor's ceiling before it reaches the block, also in the open
  corridor. The watch is 120 s now. Each kind of spider crossed each block at full pace on these jars, over four runs.
- BF-FIX DY-26: Dave's Building turns each placed old boiler into its steel one within 3 s, dyed or not. Dye is right on both; the row clicks at once.
- BF-FIX SWP-36: a fruit basket keeps its content under `ItemHandler`.
- BF-FIX: a returning bot gets no starter kit; the rows of `n_step7bcd.qb` and `l_dyeing_server.qb` accept the join line.
- FIXED FO-93: Suspicious Stew by the bucket did not craft into bowls (`stews.js` called item methods KubeJS renames); script only, no jar.
- The Discord removal (`releases #8`, another session) reached the test servers from E1 on.
- Upgrade Aquatic lets no phantom attack a player who rested within 72000 ticks. Five pack nights take longer, also when others sleep
  through them, so B117 holds.

## 3. Verdicts

### Resumed run, servers (2026-12-28 21:00 to 22:45): no FAIL left

- **D1b (old jars)**: PASS SWP-33, SWP-35A.
- **D2**: PASS PF-129, PF-130, PF-131, PF-132, PF-133, PF-134, PF-135, SWP-23, SWP-24, SWP-26, SWP-28, SWP-30, SWP-32, SWP-34, SWP-35.
- **E2 (J1 section 1, C1 and J1 reruns)**: PASS CR-126, GR-57, PETS-22, SQ-CMP-81, SQ-CMP-82, SQ-CMP-83, SQ-CMP-84, SQ-CMP-85, SQ-CMP-87; BATCH-FAULT SQ-PTH-31.
- **E1 (F1, H1, L1 reruns, steps 7b to 7f)**: PASS AL-102, CR-127, DY-26, DY-28, FO-82, FO-89, FO-91, FO-92, FO-93, FO-94, GLD-19, HNH-104,
  HNH-105, KT-40, KT-41, PETS-26, SHB-29; BATCH-FAULT SQ-PTH-31, SWP-36 (passes on P1).
- **G3 (standalone)**: PASS SQ-RPS-17.
- **P1**: PASS SWP-36.

The tables below are the first run; a row named above has its verdict from the resumed run.

### D1: 7 PASS, 0 FAIL, 3 BATCH-FAULT

PASS: PF-125, PF-126, SWP-22, SWP-25, SWP-27, SWP-29, SWP-31.

| ID | Result | Cause |
|---|---|---|
| PF-127 | BATCH-FAULT | runner 2026-12-28: wide curve radius 10 too tight, narrow curve block entity one block further; repaired by PF-127R |
| PF-127R | BATCH-FAULT | runner 2026-12-28: returning bot gets no kit; both wide curves and trains checked in the log; timeout 30 s waiting for /\[starter-kit\] .* kit given to wdtrk/ |
| PF-128 | BATCH-FAULT | runner 2026-12-28: second run, returning bots get no kit; every other check passed, known ok=566 bad=0; timeout 30 s waiting for /\[starter-kit\] .* kit given to wdpick/; timeout 30 s waiting for /\[starter-kit\] .* kit |

### D2: 7 PASS, 3 FAIL, 3 BATCH-FAULT

PASS: PF-132, PF-134, PF-135, SWP-23, SWP-24, SWP-26, SWP-32.

| ID | Result | Cause |
|---|---|---|
| PF-129 | BATCH-FAULT | wrong expectation, the dummied line only comes for a save loaded once without the lists (GameDataDummySwapMixin); 408 blocks and 460 items remapped, all other checks passed; boot log: no line matches /\[swaps\] \d+ dummi |
| PF-130 | FAIL | Hanging signs of six cut woods keep their old id (product bug, fixed in source) |
| PF-131 | FAIL | Hanging signs of the cut woods lose their text (the same bug) |
| PF-133 | FAIL | The same bug, contents check |
| SWP-28 | BATCH-FAULT | read before the keg's first clock step; checked by hand on the same server: 5573 of 9600 reads 56653 of 96000 after /time add 1000; Beer, inputs and merges passed |
| SWP-30 | BATCH-FAULT | ran after the four days of SWP-28, one of the four ice blocks had melted to water; reproduced with plain ice; order changed |

### J1: 9 PASS, 1 FAIL, 3 BATCH-FAULT

PASS: PETS-19, PETS-20, PETS-21, PETS-22, PETS-23, PETS-24, SQ-CMP-83, SQ-CMP-85, SQ-CMP-86.

| ID | Result | Cause |
|---|---|---|
| SQ-CMP-81 | BATCH-FAULT | 2026-12-28 scratch runner: false pass. This rerun followed /end_island reset, which clears PreviouslyKilled; on the new world the row FAILed (rows of j_compat_server.out, 16:35 to 16:40): nothing kept, PreviouslyKilled t |
| SQ-CMP-82 | BATCH-FAULT | 2026-12-28 scratch runner: false pass. This rerun followed /end_island reset, which clears PreviouslyKilled; on the new world the row FAILed (rows of j_compat_server.out, 16:35 to 16:40): nothing kept, PreviouslyKilled t |
| SQ-CMP-84 | BATCH-FAULT | 2026-12-28 scratch runner: false pass. This rerun followed /end_island reset, which clears PreviouslyKilled; on the new world the row FAILed (rows of j_compat_server.out, 16:35 to 16:40): nothing kept, PreviouslyKilled t |
| SQ-CMP-87 | FAIL | `/leaderboard` works after a server start although it is off (product bug, fixed in source) |

### F1 with H1 and m_step7: 33 PASS, 2 FAIL, 0 BATCH-FAULT

PASS: AL-100, AL-101, AL-99, BBQ-55, CR-123, CX-01, DF-12, DF-13, EDL-32, FO-81, FO-82, FO-83, FO-84, FO-86, FO-87, FO-88, FO-90, GLD-18, HNH-103, KT-38, LB-17, LB-18, MG-70, MJ-26, MJ-28, OV-44, PO-41, RC-202, RC-203, RC-207, ST-340, VTD-91, WL-44.

| ID | Result | Cause |
|---|---|---|
| AL-102 | FAIL | Dragon's breath gives no bottles back in the keg, the pour recipe fails after `/reload` (product bug, fixed in source) |
| FO-89 | FAIL | Canned Powdered Milk takes only the vanilla bucket (product bug, fixed in source) |

### A1 with K1 and L1: 45 PASS, 1 FAIL, 0 BATCH-FAULT

PASS: DY-16, DY-17, DY-18, DY-19, DY-20, DY-21, DY-22, DY-23, DY-24, DY-25, DY-27, DY-28, HTD-48, HTD-49, IP-71, MG-69, RC-193, RC-194, RC-195, RC-196, RC-197, RC-198, RC-199, RC-200, RE-49, RM-23, RW-35, RW-36, RW-37, SH-47, SQ-CFR-09, SQ-CMP-92, SQ-CMP-93, SQ-CMP-94, SQ-CMP-95, SQ-CMP-96, SQ-CMP-97, SQ-FP-02, SQ-OM-06, SQ-PSU-02, SQ-W3G-07, VD-55, VTD-88, VTD-89, VTD-90.

| ID | Result | Cause |
|---|---|---|
| DY-26 | FAIL | Red dye on a gilded boiler gives gilded steel, black nothing (product bug, fixed in source) |

### C1 with E1, H4 and I1: 40 PASS, 0 FAIL, 2 BATCH-FAULT

PASS: AE-35, AE-36, CR-126, EF-53, EF-54, EF-55, EF-56, EF-57, EF-58, EF-59, EF-60, EF-61, EF-62, EF-63, GR-54, GR-55, GR-56, GT-311, GT-312, GT-313, GT-314, GT-315, GT-316, GT-317, LTP-19, LTP-20, MJ-22, MJ-23, MJ-24, MJ-25, PO-39, PO-40, RC-201, RC-204, RC-205, SH-48, SH-49, SH-50, SH-51, SQ-CEQ-09.

| ID | Result | Cause |
|---|---|---|
| GR-57 | BATCH-FAULT | The runner stopped the server during the row (reboot); first run right, not rerun |
| SQ-PTH-31 | BATCH-FAULT | All nine spiders pass in time; zombie target corrected, not rerun |

J1: SQ-CMP-81, -82 and -84 failed in the first pass on the installed jar (End death keeps nothing, product bug, fixed in source); their
verdict files say BATCH-FAULT for a later false pass.

Minor findings: removed food on the ground leaves an empty item entity (D2); one milked cow was gone after a `/reload` and restart, not
repeated (FO-84); the Canned Goods golden can gives Absorption II and Regeneration III (FO-90); tag `curios:head` holds `minecraft:air` (A1).
Upgrade Aquatic keeps phantoms off a player who rested in the last 72000 ticks, whatever the pack's five sleepless nights say: this
shows only when nights are skipped by other players' sleep (EF-54).

## 4. Pair and client runs (2026-12-28 23:00 on)

Batches `f_client`, `g_rp_client`, `h_client`, `i_client`, `j_client`, `k_client` and the pair files `g_lb_server`, `g_rp_server`.
Launches: `shared` (41 rows), `gui4`, `icon`, `again`, `again4` (GUI scale 4), `g1b`, `g2`, `g2b` (diet screens with a test ladder), `pair2`,
`dh2` (Distant Horizons), `g4b` (pair), `g3b` and `last` (reruns). Pictures are never judged here: a row whose texts and log are right and whose
picture is open is OWNER, listed in [user_checks.md](user_checks.md) with its shots.

### Product faults found, all fixed

- **Creative Frames items broke the creative menu's FramedBlocks tab** (`Invalid item in FramedBlocks creative tab`): they have their own tab now.
- **Chopsticks page in JEI** ran past its edge: two lines a page. **Lunchbox order button** was narrower than its longest word.
- **Keg tooltip** had an empty "Served in:" line for a drink without a serving item (Dragon Tonic): the line is left out.
- **Diet effects stayed in the inventory's effect list beside the diet bar.** Cold Sweat stores the unfiltered list again right after the
  bar's filter ran, in survival as well. The filter works on the stored list now and applies after Cold Sweat
  (`EffectRenderingInventoryScreenMixin`); a screen without the bar lists every effect.

### Runner findings

- **The test launch dropped the launcher's own line of Java options** (`launch_client.py`): kept now.
- **Stutter had two causes**: a 4 GB heap with about 3.9 GB in use (159 full collections, 149 s of 10 min), and heavy checks beside the game.
  Test clients get 6 GB and 30 FPS now (`run_captures.py`); the session that runs a game declares the `test` role, so its Stop hook starts
  no lint. After that: no full collection in the first minutes, load 3 on 12 threads.
- **Hover shots** lost the pointer between two steps: `shot NAME hover=center:x,y` and `hover=gui:x,y` do both in one step.
- **A view probe without a limit hung the Distant Horizons launch**: the `vista` helper called `level.clip` from a script and generated Nether
  chunks until the heap was full. It walks at most 100 blocks now.
- `T` in the creative menu opens the Search tab (vanilla's chat key), so a row that presses Shift+T there opens its tab again.
- `screen inventory` in creative opens Building Blocks: use `creative:inventory`.

### Verdicts of the pair and client rows: no product FAIL left

- **PASS** (8): CQ-CMP-106, CQ-DY-30, CQ-UI-05, CQ-UI-06, LB-20, LB-21, LB-23, LB-24.
- **OWNER** (43, texts and log pass, picture open): BBQ-56, CQ-AL-103, CQ-AL-104, CQ-BR-111, CQ-BR-112, CQ-CMP-100, CQ-CMP-101, CQ-CMP-102, CQ-CMP-103, CQ-CMP-104, CQ-CMP-105, CQ-CMP-88, CQ-CMP-89, CQ-CMP-90, CQ-CMP-91, CQ-CMP-99, CQ-DY-29, CQ-DY-31, CQ-EF-64, CQ-FO-85, CQ-FO-86, CQ-FO-87, CQ-GR-58, CQ-GT-318, CQ-GT-319, CQ-HNH-106, CQ-PETS-25, CQ-PO-42, CQ-RC-206, CQ-RPI-129, CQ-RPI-130, CQ-RPI-131, CQ-RPI-132, CQ-RPI-133, CQ-RPS-17, CQ-SHB-30, CQ-WL-45, CR-125, DF-14, KT-39, LB-19, MJ-27, OV-43.

| ID | Result | Cause |
|---|---|---|
| CQ-BP-06 | BATCH-FAULT | The row looked for item names; the block stores slots. The corrected line matches the logged data, the shot shows the items |
| CQ-CMP-98 | BATCH-FAULT | The soul sand viewpoint fell outside its biome; four biomes and the far fog comparison are there |
| CQ-GR-59 | BATCH-FAULT | A pattern without the held item's data; its own log shows the right line |
| LB-22 | HARNESS | The runner's check script; the corrected one passes all five (`pair2_res/lb22_recheck.txt`) |
| LB-25 | known limit | Food is lost when a filled lunchbox is moved in the creative menu, as before 1.4.0 |

Also seen: the Food Dictionary lists removed foods as not eaten (`food-tuning #91`); JEI leaves the effect list's place empty when the
diet bar hides the list, which costs no entries.

## 5. World generation (2026-12-29 02:12 to 05:20; every row right, no open failure)

Fresh worlds, seed 8675309, one server after another: `f2` (stopped, no verdict), `b2` (`b_crops`), `b1` (`b_world`), `f3` (`f_world` corrected).

- BF-FIX `f_world`: section 1's `@@prep` held section 3's river dimensions, so its own were missing and Chunky ran in the overworld. The server
  waited 25 minutes; the watch now reports a log without new lines for 6 minutes.
- **B2**: CR-120 PASS. The other three rows stopped on single lines of `crop_check.py`, none a fault of the pack:
  - CR-121: an onion in the savanna stands beside onion crates and planted onions, a structure's farm. No Lychee at 22 tries: other trees
    in that jungle succeed at about 6 of 100, so chance; CR-128 grows one.
  - CR-122: no Mint, Cherry or Persimmon in the grove, whose ground is snow blocks. CR-129 looks for them in grassy mountains.
  - SQ-FGD-12m: no Cabbage at 13 tries in the dark forest, where other vegetables succeed at 3 to 18 of 100. Colonies: 8 and 24 of 1000 chunks.
  - The Huge Inky Cap found no room in the dark forest (0 of 42 tries; Huge Morel 17, mushroom fields 7): a question for the owner.
- **F3**: ST-341, WG-42 and CR-128 PASS.
  - CR-124: every crop line right but turnips on cliffs, 0. BF-FIX (product): `wild/turnips.json` had a floor feature that stone never
    accepts; it now lays coarse dirt on dirt and gravel on stone, as the beetroots do. CR-130 first ran on the old jar (`f4`,
    BATCH-FAULT: the wild crop features ship inside Creative Delight); with the rebuilt jar it passes: 17 turnips, 13 of them
    beside gravel (`f5`).
  - CR-129: Cherry 26867 leaves, Mint 2 plants in the forested highlands and 0 in the highlands (1681 chunks each). Both generate; the row's
    "more than 0" was too strict for 27 tries. The Mint rate is a question for the owner.
- WG-45 (`f3`): the world is right (rice in 4 chunks beside the jungle, none beside the plains); the probe's rate lines failed on a
  method closed to scripts. BF-FIX `tweaks_probe.js`; the rerun on the same world (`f3b_res`) passes: rice 81, extra
  cane 44 and usual cane 42 of 1000 tries in chunks of river and jungle, 0 for rice and extra cane elsewhere.
- **B1**: ST-338, MB-106, MND-61, ST-339, ST-342, ST-343, WG-43, VH-38 and WG-44 PASS. WG-43: 4 natural sky islands on 40000 chunks (3.9 expected, 17.7
  before), all over deep ocean, bottoms at y 165 to 222. ST-343: seven kinds of ore in the refinery piles, by depth. ST-339 is the locate check of the new structure rates, the same 257 x 257 chunks as before 1.4.0:

  | Structure | Before | Now | Expected | Bounds |
  |---|---|---|---|---|
  | Old refinery, half as common | 77 | 29 | 38 | 24 to 55 |
  | Shipwreck, 40 % | 19 | 7 | 8 | 2 to 14 |
  | Beached shipwreck, 40 % | 20 | 12 | 8 | 2 to 15 |
  | Driftwood flotilla, 1.8 times | 9 | 17 | 16 | 8 to 27 |
  | Jungle temples, all three | 23 | 6 | 4 | 0 to 12 |
  | Sieges, half as common | 9 | 4 | 4 | 0 to 10 |
  | Meteorite, about 1 per 600 x 600 chunks | 2 | 0 | 0 | 0 to 1 |
  | Floating island, a third | 1 | 1 | 0 | 0 to 2 |

- WG-44, first numbers for driftwood, chunks that hold any per 1000: one-biome worlds ocean 4.6, beach 0, swamp 5.5, river 1.1 (3 of 2706,
  two servers). The natural world of `b1` (40912 chunks): oceans 4 to 11 with the flotillas, beach 3.3, river 0 of 1111.
- `crop_check.py` prints LOW for a crop with none found where 10 or more tries were made.

## 6. Performance (2026-12-29 05:24 to 07:49, last and alone)

`perf_suite.py run general g140`, compared with `g1` (2026-10-28): 17 of 17 scenarios ok on the first attempt. Milliseconds per server tick:

| Scenario | g1 mean / p95 | g140 mean / p95 | Longest tick, g1 -> g140 | Entities |
|---|---|---|---|---|
| G02 idle, no player | 5.6 / 6.2 | 6.1 / 6.5 | 8 -> 8 | 288 -> 396 |
| S00 one player, flat site | 10.3 / 11.2 | 11.1 / 12.1 | 13 -> 19 | 1 |
| G08 500 dropped items | 14.5 / 15.4 | 14.1 / 14.9 | 22 -> 26 | 501 |
| G09 200 farm animals | 16.2 / 17.3 (`g1s`) | 18.1 / 19.0 | - | 201 -> 243 |
| G10 100 hostile mobs | 12.9 / 15.6 | 14.6 / 17.3 | 102 -> 114 | 101 |
| G11a 1024 hoppers | 13.8 / 22.2 | 15.0 / 25.6 | 97 -> 110 | 1 |
| G11b 256 furnaces | 10.7 / 11.5 | 11.6 / 12.3 | 16 -> 26 | 1 |
| G03a one player at spawn, day | 18.5 / 24.9 | 21.6 / 26.1 | 131 -> 147 | 401 -> 458 |
| G03b one player at spawn, night | 16.3 / 21.1 | 20.9 / 25.0 | 126 -> 135 | 357 -> 436 |
| G04 four players, 600 blocks apart | 50.1 / 61.2 | 50.6 / 57.9 | 1837 -> 425 | 1098 -> 822 |
| G06 save with four players | 49.9 / 62.3 | 49.8 / 57.1 | 123 -> 73 | 1046 -> 778 |
| G05a travel, 30 blocks/s | 29.0 / 51.8 | 30.3 / 52.5 | 220 -> 582 | 362 -> 437 |
| G05b travel, 14 blocks/s | 29.7 / 40.9 | 29.2 / 37.6 | 115 -> 77 | 472 -> 476 |
| G07 `/reload` | 18.5 / 24.5 | 21.4 / 25.8 | 330 -> 445 | 425 -> 502 |
| G12 two players, 45 minutes | 32.0 / 40.1 | 33.8 / 49.6 | 1704 -> 178 | 835 -> 625 |

- G12 does not drift (34.8 ms in the first five minutes, 32.9 in the last), and the heap after collection stays at 3.3 GB. In the normal
  world it is 2.9 to 3.5 GB, against 5.1 to 5.6 GB in `g1`.
- Boot of a new world 180 s, restarts 75 and 76 s.
- The 3 to 4.5 ms more at spawn: the recorder times every event listener since 2026-11-29, after `g1` was taken. In G03b its wrapper
  (`PerfListeners`) stands for 17 % of the samples and the hooks for 1.1 ms; without a recording it reads one flag per call. The rest goes with
  more creatures around the player (243 ticked per tick; 26 MCA villagers cost most, 2.7 ms of the 21). No fault found.
- `g1`'s own G09 pen was empty (`spawn-animals=false`), so G09 compares with its rerun `g1s`.
- Report: `perf/suite/g140/summary.md` (untracked, as all of `perf/`).

## 7. Last dump and checks (2026-12-29)

- `b140_dump4`: 27 of 28 dumps (the cave climate dump needs a normal world), 0 failed recipes.
- Block states: 758181 in 14765 blocks, against 763791 in 15115 blocks on 2026-12-23 (`state_ranges_sum.py`).
- `check_all --full`: 129 of 130, one FAIL: Canned Caviar and Canned Shrimp had no item physics material. The audit placed them (container);
  the two bottled stews stay containers by an override. The food type, family and diversity tables have both cans now.
