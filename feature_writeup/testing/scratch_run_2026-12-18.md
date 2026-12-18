<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2026-12-18 (r1218): unattended build-then-test

**Type:** run doc (skill `scratch-test`, bulk run). The owner asked for an unattended run: build the open rows of the
plans below, then scratch-test them, fix simple bugs and batch faults in-run, rerun, and watch system resources.
Model: [scratch_run_2026-12-16.md](scratch_run_2026-12-16.md).

## Owner answers (front-load round, 2026-12-18)

- Scope: [plan_scratch_fixes_1213.md](../plan_scratch_fixes_1213.md) (build and test) and
  [plan_scratch_fixes_1210.md](../plan_scratch_fixes_1210.md) (test only) are in, although the TODO notes page lists
  them under "In progress" and "To do" (owner, 2026-12-18).
- `temperature #167`: Chilled and Warmed are exact copies of the Chilly and Warm effect icons (CA-41).
- `temperature #168`: Create 0.5.1 gauge art copied unchanged; full row built (CA-42).
- Finish-off D5: left open for a later session.
- `mob-and-block-tweaks #16`: R21 was already ruled (owner, 2026-12-17); built as written.

## 0. Performance capture

The perf session `r1213b` (opened 2026-12-13 by another run) is still open and its collector still records every
scratch server, so no new session could start (`perf_session.sh start` refuses while one is open). This run marks
segments in it (`perf_session.sh mark "r1218 ..."`); it is not this run's to stop. Its folder holds 28 GB.

## 1. Scope

Plans: [plan_finish_off.md](../plan_finish_off.md), [plan_creative_atmosphere.md](../plan_creative_atmosphere.md),
[plan_creative_oxidation.md](../old_plans_need_execute/plan_creative_oxidation.md),
[plan_pet_overhaul.md](../plan_pet_overhaul.md), [plan_curios_inventory.md](../plan_curios_inventory.md) (gameplay
checks only), [plan_scratchpad_1214.md](../plan_scratchpad_1214.md),
[plan_bug_session_1216.md](../plan_bug_session_1216.md), [plan_dated_fixes.md](../plan_dated_fixes.md),
[plan_scratch_fixes_1213.md](../plan_scratch_fixes_1213.md), [plan_scratch_fixes_1210.md](../plan_scratch_fixes_1210.md)
(test only).

Build (clear and local rows): Creative Atmosphere `temperature #110`, `#132`, `#166`, `#167`, `#168`,
`misc-gameplay #18`; Creative Compat `mob-and-block-tweaks #17`, `mod-integration #242`, `mob-and-block-tweaks #20`;
config, KubeJS and tooling `mob-and-block-tweaks #15`, `#16`, `jei-coverage #46`, `mod-integration #244`,
`texture-tooling #8`; Java `mod-integration #245`, `pillagers #11` (investigate, fix only when local).

Not built (design, new feature, owner art or owner step; each row gets a log line): Pinned rows; curios build rows
`creative-compat-publish #63` to `#65`, `mod-integration #136`; `mod-integration #210`, `#211`, `#213`, `#214`,
`#229`, `#246`, `#247`, `mob-and-block-tweaks #18`, `#19`, `interface #42`, `#43`, `texture-tooling #9`,
`performance-and-server #8`, `#29`, `#49`, `#51`, `pack/server #21`, `process #11`, `creativebrewing/publish #3`,
`blocks/flower-pots #10`, `ports/fungiport #2`, `terrain-adaptation #2`.

Test: every Testing row of the plans above with an open tier.

## 2. Build phase

- 2026-12-18 08:55 Creative Atmosphere build (agent, installed `creativeatmosphere-1.0.0.jar` 1.0.0+604ca562c.dirty-796960):
  - `temperature #166`: heater full air 1000 [2000] (CA-36); SQ-ATM-67 (batches/r1218/atmosphere_build.qb); SQ-ATM-51 pass updated.
  - `temperature #167`: Chilled and Warmed icons are exact copies of the Chilly and Warm icons (CA-41); user check only.
  - `temperature #168`: wall Thermometer gauge (needle on a half dial in Create's gauge art, WTHIT line, Create hover
    label; CA-38, CA-42); SQ-ATM-68; ATM-06 and its look-at lines in user_checks.md.
  - `temperature #110`: water mobs read their water against their spawn water, fish buckets carry it (R18); CSW-55
    rewritten (batches/r1206cs/csw.qb), SQ-ATM-69.
  - `temperature #132`: animals feel height, freezing reachable, animal frost only in the frozen-biome tag or on a frost
    block (R8, R11); CSW-54 rewritten (batches/r1206cs/csw.qb).
  - `misc-gameplay #18`: no Create: Gravity falling effect anywhere (CA-35); SQ-ATM-70 (edits Create: Gravity's server
    config and restarts twice).
  - Agent defaults: [plan_creative_atmosphere_decisions.md](../plan_creative_atmosphere_decisions.md), "Defaults of the r1218 build".

Misc build agent (2026-12-18), batch [r1218/misc_build.qb](../../tools/scratch_query/batches/r1218/misc_build.qb) (lint clean):

- 2026-12-18 09:00 `mob-and-block-tweaks #15`, `#16`: `config/pdgamerules-common.toml` holds only Nether `doMobLoot = "true"`
  (Kiwi rewrites an empty file with the example; agent default in plan_bug_session_1216_decisions.md); copy in configs_edited. MT-66, S.
- 2026-12-18 09:00 `jei-coverage #46`: JEI information pages for the backpack skin removal and the String Light Cord pattern; Creative
  Common, Engineering and Equipment installed. JC-35, C (user_checks.md).
- 2026-12-18 09:00 `mod-integration #244`: the three Design n' Decor containers removed (list, recipes; a broken one drops an Item
  Vault, agent default in plan_scratchpad_1214_decisions.md). VBV-06, S and C.
- 2026-12-18 09:00 `mod-integration #245`: wrench turn keeps the items (`VaultTurnContents`); backportedVibrantVaults -02 installed. VBV-07, S.
- 2026-12-18 09:00 `texture-tooling #8`: the copper rule of `texture_provenance.py` skips one-color edits and non-copper sources;
  `--commits` passes; Complete (no game test).
- 2026-12-18 09:00 `pillagers #11`: investigated, left open. Cause: the spawn box pools (spawn_boxes.json) name only vanilla illagers and
  the ships' vanilla spawners are filtered out; which modded types join which pools is a design decision (row log).

Compat build agent (2026-12-18), batch [r1218/compat_build.qb](../../tools/scratch_query/batches/r1218/compat_build.qb) (lint: no
E, 4 W of the usual kind):

- 2026-12-18 09:13 `mod-integration #242` (PET-60): cat gender off (Cozy `genderSystemEnabled = false`, configs_edited copy),
  no gender in the Cat Care Guide; any two tame cats breed. PETS-17, SQ-PET-79, CQ-PET-17; S C. r1220a SQ-PET-73 asserts
  gender on and now fails by design.
- 2026-12-18 09:13 `mob-and-block-tweaks #17` (PET-61): cats play only with tag `creativecompat:cat_toys` (jar data plus
  pebbles and twigs in misctags.js); agent defaults D26 to D28 in plan_pet_overhaul_decisions.md. PETS-18, SQ-PET-80,
  SQ-PET-81; S. r1220a SQ-PET-64 still holds (a diamond is no toy either way).
- 2026-12-18 09:13 `mob-and-block-tweaks #20` (R109): worn armor counts for temperature where the clothes slot is empty and
  is drawn faded there (Creative Atmosphere and Creative Compat installed); agent defaults D161, D162 in
  plan_scratchpad_1214_decisions.md; misc_probe.js gets `/zmisc worn` and `/zmisc standin`. CMP-74, CMP-75, SQ-CMP-72,
  CQ-CMP-71; S C. Villager Inventory and Pets changelog bullets rewritten.

## 3. Jars

## 4. Order

Prepared offline 2026-12-18 08:40 to 09:25 by the plan agent (nothing booted). Scope taken: every TODO row in Testing whose
`plan` is one of section 1's plans, 506 rows at 09:30 (the build agents moved rows to Testing while this ran); 383 have
an open S or C tier. `plan_finish_off.md` has no Testing row. Rows whose `tests` field holds only test ids and no tier
letter (66, for example `SQ-VN-02`) are read as S and C open (noted in the row map). Test ids come from each row's
`tests`, `log`, `details`, `change` and the writeup lines naming it (`qbacklog.ids_for`). An id is skipped when its
newest PASS is later than the row's newest code-change log entry (same day: after the jar stamp in that entry, or a
newer log entry names the passing run); rows built in this run never skip. Tools:
[scope.py](../../tools/scratch_query/batches/r1218/scope.py) -> [lists.py](../../tools/scratch_query/batches/r1218/lists.py)
-> `qrerun.py perf/runs/r1218/ids_server.txt --out perf/runs/r1218/server_all.plan.json` ->
[mkplan.py](../../tools/scratch_query/batches/r1218/mkplan.py) (rerun all four after a late build log entry).

Counts: server ids 118, client ids 116 (111 capture, 5 pair or own launch), owner ids 72, deferred 2, ids skipped as
already passed 189; on 85 rows a tier can close without a run (row map note, tier not set here); 33 rows name no test
id at all. Lists (copies in `tools/scratch_query/batches/r1218/`):
[ids_server.txt](../../tools/scratch_query/batches/r1218/ids_server.txt),
[ids_client.txt](../../tools/scratch_query/batches/r1218/ids_client.txt),
[ids_owner.txt](../../tools/scratch_query/batches/r1218/ids_owner.txt),
[ids_deferred.txt](../../tools/scratch_query/batches/r1218/ids_deferred.txt),
[client_list.txt](../../tools/scratch_query/batches/r1218/client_list.txt),
[client_pair_list.txt](../../tools/scratch_query/batches/r1218/client_pair_list.txt),
[steps.csv](../../tools/scratch_query/batches/r1218/steps.csv) (every drive step with ids and minutes).

New rows written for writeup tests with no batch row (all lint 0 E, none run yet):
[atmosphere.qb](../../tools/scratch_query/batches/r1218/atmosphere.qb) (CSW-217, -225 to -231, -235, -237, -238, -240,
-242, -67; CSW-102 `@draft`), [atmosphere_misc.qb](../../tools/scratch_query/batches/r1218/atmosphere_misc.qb) (CWG-17,
FBB-39, LOOT-15, LOOT-16, SRM-39), [dated.qb](../../tools/scratch_query/batches/r1218/dated.qb) (EF-35, EF-37, EF-42),
[pets.qb](../../tools/scratch_query/batches/r1218/pets.qb) (PETS-05),
[scratchpad1214.qb](../../tools/scratch_query/batches/r1218/scratchpad1214.qb) (VBV-05). Tests that an older row already
runs: CR-47 SQ-W3D-13, VB-17 SQ-VB-51 and SQ-VN-18, VB-08 SQ-VB-45, CR-34 SQ-CR-42, OV-18 SQ-OV-02, ST-328 SQ-EFB rows.
EX-10, -13, -14, -16 and SN-16, -19 named in the Atmosphere rows are plan rulings, not the Exposure or Sticky Notes tests.
The build agents' rows are in the plans (`atmosphere_build.qb` SQ-ATM-67 to -70, `misc_build.qb` MT-66, VBV-06, -07,
`compat_build.qb` SQ-PET-79 to -81, SQ-CMP-72, rewritten CSW-54 and CSW-55 in `r1206cs/csw.qb`); their looks without a row
(ATM-06 runs as a client row; JC-35, CMP-74, CMP-75, CQ-CMP-71, CQ-PET-17, PETS-18) are owner ids. SQ-PET-73
(`r1220a/server.qb`, gender on) is `@superseded` by SQ-PET-79: gender is off again since 2026-12-18 (mod-integration #242).

| Step | Drive or list | Setup | Rows | Estimate |
|---|---|---|---|---|
| 0 | preflight (B1) | `qclean.py --old --apply --need 25` (16 GB free at 08:35), `check_all.py --fast`, `jarstamp.py pending`, `perf_session.sh start r1218`, RUNNER.md claim | - | 0.3 h |
| 1 | `qrun.py drive start r1218reh --plan-json perf/runs/r1218/all.plan.rehearse.json` | rehearsal: rows that never passed or last faulted, under 5 min each | 32 in 18 steps | 1.5 h |
| 2 | judge r1218reh, fix batch faults (run default 11), then `qrehearse.py perf/runs/r1218/server_1.plan.json --rest r1218reh` (same for server_2, worldgen) | the later drives lose the settled rows | - | 0.3 h |
| 3 | `r1218s1`: `server_1.plan.rest.json` | group A superflat; one-row steps, cheapest first | 26 in 23 steps | 1.9 h |
| 4 | `r1218s2`: `server_2.plan.rest.json` | group A and B; the new Atmosphere rows (in-row `qrun.py toml` + `/cdevreload elements`, 47 W cfgedit), compat build rows, pets | 67 in 22 steps (longest 49 min) | 4.3 h |
| 5 | `r1218wg`: `worldgen.plan.rest.json` | fresh world per group; CSW-240 restarts twice | 21 in 11 steps | 2.9 h |
| 6 | `r1218l`: `long.plan.json` | earth fill and structure tuning (EFB, ST) | 4 in 2 steps | 0.8 h |
| 7 | `client_chunks.py perf/runs/r1218/client_list.txt RES --chunk 12 -- --xmx 6G --drop "DistantHorizons*"` | CQ-SH-03b is line 1, alone on a fresh client (generators-and-tests #81) | 111 in 41 lines | 3.2 h |
| 8 | `qrun.py pair` per line of `client_pair_list.txt` | own server plus client; `rejoin.qb` rows are own launch | 5 in 3 lines | 0.5 h |

Total about 15.7 h of machine time; the rehearsal rows are not run again, so steps 3 to 5 shrink by about 1 h.

Pre-screen (`qprescreen.py --plan-json`, 09:20; outputs `perf/runs/r1218/prescreen_*.txt`): fixed before the run:
SQ-PET-10 (Nether forceload covered chunk 0 only, the glass box reaches -2: `forceload add -16 -16 15 15`,
`r1215p/pets2.qb`), SQ-ATM-28 (`@@code`, pass and reject named the removed `CreateGravityEndMixin`, now
`CreateGravityFallMixin`, CA-35; `r1217/run2_server.qb`), SQ-SRM-05 (`CalendarMixinPlugin` renamed
`AtmosphereMixinPlugin`; `r1201d/rows/SRM.qb`), CGE.qb `@@code` of SQ-CGE-17, -18 moved to Creative Atmosphere (lint E).
Deferred: SQ-ATM-01 (needs the old-jar world of `r1216e/atm_old.qb` and a jar swap: a hand-driven two-boot run) and
CSW-102 (`@draft`: no mod set drops only rare-ice). Left: 2 likely in server_2 are false positives (SQ-PET-79, -81:
the linter reads `cdevtest waitcount SEL 3 3 1200` as coordinates); 39 risk (cfgedit, waitlog, dead ids newer than the
dump: `creativeatmosphere:sticky`, `mob_temp_init`, `creativeworldgen:heap_teeth`); 78 stale rows (sources changed after
`@reviewed`, expected after this week's builds): the runner reads the diff of a stale row that faults.

Scratch-row TODO rows: `generators-and-tests #82` done offline (log on the row: 9 rows rewritten from the docs, 7
superseded); `generators-and-tests #81`: the driver did not hang, the client died under CQ-SH-03b both times (an
Immersive Engineering arc recycling crash after `/reload`, then out of memory); row cut to two `/reload` and one resource
reload, cause logged on the row.

## 5. Row map

[row_map.csv](../../tools/scratch_query/batches/r1218/row_map.csv): one line per TODO row with an open S or C tier
(383): plan, `tests`, server ids to run, client ids to run, owner ids, deferred ids, ids skipped as passed, and a note
(`tier can close: S` or `C` on 85 rows, `no test id found`, tier-less `tests` field). The drive step of each server id is
in [steps.csv](../../tools/scratch_query/batches/r1218/steps.csv); its batch file is in the plan JSON
(`perf/runs/r1218/*.plan.json`).

## 6. After the run

## 7. Run notes

- 2026-12-18 08:35 setup: session role impl; RUNNER.md idle; no game JVM; 12 cores, 10 GB RAM available, swap 4 of
  16 GB used, 16 GB disk free (10 GB threshold close: cleanup with `qclean.py --old` before the first boot). Resource
  watch: `LOADAVG=5 tools/scratch_query/resource_watch.sh 1500 8191 12 10 40` (mem under 1.5 GB, swap over 50%,
  5-minute load over 12, disk under 10 GB).
- 2026-12-18 08:40 build agents started (Creative Atmosphere; config, KubeJS, Vibrant Vaults, tooling, pillagers) and a
  batch-prep agent (offline). 28 rows not built got a log line (scope section). Cleanup `qclean.py --old --apply`
  then `--all --apply --need 28`: free 16.8 -> 28.1 GB (lists `perf/cleanup/2026-12-18_0838_old.csv`, `_all.csv`).
- 2026-12-18 09:45 build phase committed and pushed (commits f281c4e81 to 85d504ccf, 3a2bfd2a3). RUNNER.md claimed.
  Preflight: `check_all.py --fast` 87 run, 0 failed (after fixing iso_dates range lists, tab indent on three tags, one
  dated comment); `game_jvms.sh` empty; 27 GB free. Perf: segment mark in the open session r1213b (section 0).
- 09:33 runner A: rehearsal drive r1218reh started (user unit `r1218reh-drive`; 32 rows in 19 steps), check-in timer
  `scratch-check-r1218reh` with `--stall 5` (owner hang rule, this run: 5 minutes). The first `drive start` refused
  on the RUNNER.md claim after writing its state; the claim block got `Run: r1218reh` (the r1217bf line moved to
  `Previous:`) and the drive went on with `drive resume`. Perf mark `r1218reh` in session r1213b.
- 10:36 r1218reh finished, 19/19 steps; all JVMs down. 10:40 to 10:44 judged by four scratch-judge agents (split by
  batch file, one owner per `.qb`): PASS 13, FAIL 2 (CSW-87, SQ-NE-08), BATCH-FAULT 12, owner LOOK 5 (SQ-OV-02,
  PETS-05, BR-103, BR-104, CSW-226; marked OWNER so `qrehearse.py --rest` could run).
- BF-FIX SQ-CMP-72: worn and standin expects held; `zmisc close` cannot call `closeContainer` on a FakePlayer from Rhino
  -> step removed (the bot is removed right after); rerun in r1218s1.
- BF-FIX SQ-PET-79, SQ-PET-81: `summon minecraft:cat` left nothing for `@e[name=...]` -> summons use
  `cozys-improved-cats:improved_cat` as `r1205/C1_compat.qb` does (inferred, not proven); rerun in server_2.
- BF-FIX VBV-06: regex assumed `item_tags` right after `id` (the line has `block_tags=` between) -> `.*item_tags=-$`;
  rerun in server_2.
- BF-FIX CSW-225: same `block_tags` field in the white wool regex -> `.*item_tags=...`; rerun in server_2.
- BF-FIX CSW-86: player values a 95, b 82.5, c 67.5, d 82.5 in range; the burning cod was gone by the read at 200
  ticks -> read after `tickwarp 40`, selected by position; rerun in server_2.
- BF-FIX EF-42: reads came 12 to 44 s after the summons (villager Toxin and bee Poison expired; pufferfish 80 ticks
  under the 150 bound) -> zombie and villager reads first, bot reads `repeat 8`, pufferfish toxin 0 to 300 ticks;
  rerun in server_2.
- BF-FIX SQ-RSP-21: night mobs killed bot rs6 before the gardening message -> `doMobSpawning false`, noon, clear, area
  kill at the row start; rerun in server_2. rs7 died "withered away" (generic wither source): `drinks #23`.
- Not simple, left BATCH-FAULT and dropped from `server_2.plan.rest.json` (they would fault the same way):
  SQ-ATM-69 (the section `@@prep` has `spawn-animals=false`, so the dispensed fish are discarded; prep shared with
  SQ-ATM-67, -68, -70), CSW-229 (the row ignores the epic family pull to 50: Felsic and manasteel are epic; observed
  m229 16.25, a 18.44, b 27.5, d 50 fit it; needs a redesign), LOOT-15, LOOT-16 (bounds are creative_loot.md's; the
  igloo roll counts tag pieces from outside the cold pool, about +0.115 at every difficulty; `lootroll_share.py` needs
  an exclude or difference check).
- Product: CSW-87 FAIL (`temperature #74`): full slime set plus honey feet 76.44 vs dry full set 64.37 (cold_sweat.md:
  equal); 53.1 after climbing out vs about 56.9 documented. SQ-NE-08 FAIL (`incubation-nests #1`): fence goose egg
  lands outside the ring, FENCE_OK missing. Owner question SQ-OV-02: oven.md OV-18 "2 honey bottles in one slot" vs
  `baking.js` 1 bottle + 1 honeycomb.
- 10:44 `qrehearse.py --rest r1218reh`: server_1 18 of 26 rows, server_2 55 of 67 (51 after the four drops above),
  worldgen 21 of 21, long 4 of 4 (`perf/runs/r1218/*.plan.rest.json`). The rehearsal's fixed batch-fault rows are all
  in the server_1 or server_2 rest plans, so they rerun there (no separate rerun drive; `rerun.txt` emptied). TODO
  write-back done for the rehearsal rows; S+ on `mod-integration #165`, `#245`, `placeable-food #6`, `temperature #168`.
- 10:45 drive r1218s1 started (user unit `r1218s1-drive`; 19 rows in 15 steps), timer `--stall 5`; 24 GB free.
- 11:22 r1218s1 finished, 15/15 steps; JVMs down. 11:23 to 11:28 judged by two scratch-judge agents: PASS 16 (with
  SQ-CBO-13, a setup row of SQ-CBO-17 with log evidence only), FAIL 1 (SQ-FGD-20), BATCH-FAULT 3 (CSW-39, CSW-96,
  SQ-MCA-10). SQ-CMP-72 PASS: the rehearsal fix held.
- BF-FIX CSW-39: the reject `health=1?\d` was stale; spicy is a steady burn since CA-16 (2026-12-17), about 13 of 20
  after 400 ticks, only `spicy_burn` damage, no heatstroke -> `expect health=1[1-6] max=20` plus a heatstroke reject;
  rerun r1218r1.
- BF-FIX SQ-MCA-10: the shell read villager clothes from ArmorItems; since the clothing-slot rework (2026-12-17,
  design_mca_villager_inventory.md) own clothes live in ForgeData `creativecompat:clothes`; observed output matches the
  design -> shell check and `@pass` follow the design doc; rerun r1218r1.
- CSW-96: batch part fixed (novice hat armor 1 since GT-11, expect was 2), not rerun: product finding
  (`temperature #81`): c96a, b, c all read health 14 after a 6-damage `/effect give instant_damage`;
  `WitchHats.isTick` (4a80a8053, 2026-12-12) treats `DamageSource.MAGIC` as poison or wither tick damage, so `onHurt`
  skips it. Owner: should hats cut instant damage? (r1211w2b passed before that commit.)
- SQ-FGD-20 FAIL (`fungi-delight-port #1`): the wolf took the truffle (dog_hunting_timer 2650) but was never within 2
  of the spot in 10 polls over 150 ticks; failed the same way at 300 ticks in r1209ff; suspects `DogTruffleHuntGoal`.
- 11:29 rerun drive r1218r1 started (SQ-MCA-10, CSW-39; list copied to `perf/runs/r1218/rerun_r1218r1.txt`). TODO
  write-back for server_1 done; S+ on `biomes #25`, `performance-and-server #43`, `mod-integration #195`, `#199`,
  `vinery-port #6`, `mob-and-block-tweaks #20`.
- 11:39 r1218r1 finished, 2/2: CSW-39 PASS, SQ-MCA-10 PASS (S+ on `temperature #8`, `#124`). Server_1 done; all
  JVMs down. Rest plans for the next drives: `perf/runs/r1218/server_2.plan.rest.json` (51 rows; 7 rehearsal
  batch-fault fixes rerun there: SQ-PET-79, -81, VBV-06, CSW-225, CSW-86, EF-42, SQ-RSP-21),
  `worldgen.plan.rest.json` (21), `long.plan.rest.json` (4). No resource or stall event in any of the three drives.

## 8. Final verdicts

### 8.1 Rehearsal and server_1 (r1218reh, r1218s1, r1218r1)

Newest verdict of each row across the three drives (`qrun.py table`). The rehearsal BATCH-FAULT rows CSW-225, CSW-86,
EF-42, SQ-PET-79, SQ-PET-81, SQ-RSP-21 and VBV-06 are fixed and rerun in server_2; SQ-ATM-69, CSW-229, LOOT-15 and
LOOT-16 are not simple (run notes); CSW-96 is a product finding with its batch part fixed.

| ID | Result | Evidence |
|---|---|---|
| SQ-NE-08 | FAIL | no line matches /\] NE07 FENCE_OK\s*$/; open look 1: the wall goose's block lands two cells off the wall (60198 -60 52006 by DropSpot's order); a FAIL of CORNER_OK or FENCE_OK: read the scores NE07C/D/E, NE07I/O |
| SQ-ATM-28 | PASS | 4 checks passed |
| SQ-OV-02 | OWNER | server half PASS (apple pie takes 3 apples); honey cake bottle return needs a hand check; oven.md OV-18 says 2 honey bottles, baking.js takes 1 bottle + 1 honeycomb (owner ruling) (runner) |
| SQ-DDP-08 | PASS | 5 checks passed |
| BR-100 | PASS | bot lands y -59 and stays, y -58 after the walk (it climbs out; 331 ticks for 8.7 blocks); pigs 40 / 33 / 33 as expected |
| PETS-05 | OWNER | client look: 12 beds whole (user_checks.md) (runner) |
| VBV-05 | PASS | 10 checks passed |
| FBB-21 | PASS | 20 rolls leave 3 rotten flesh and 3 ice balls; Gave Sharp Icicle; hits 100 -> 97.5 -> 95 -> 92.5 -> 90 (+1.5 each), icicle Damage 1,2,3 then main hand empty after the 4th, SelectedItem gone |
| SQ-CMP-72 | PASS | ArmorItems has iron_boots and iron_chestplate; worn head=NONE chest=METAL legs=NONE feet=WARM_CHILLY; standin chest=minecraft:iron_chestplate others '-'; menu=open; every expect passed |
| VBV-06 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-18: tagsof prints block_tags between id and item_tags; log shows item_tags=-; regex anchored too tight; no line matches /verb=tagsof id=design_decor:red_container item_tags=-/ |
| VBV-07 | PASS | 11 checks passed |
| BR-103 | OWNER | fall speed not timed by the bot; client or owner check (runner) |
| BR-104 | OWNER | jump climb not timed by the bot; client or owner check (runner) |
| SQ-RSP-21 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-18: skeleton, zombie and creeper (night, mob spawning on) killed bot rs6 at 8 health before the roots did; rs7's death was the product 'withered away' (drinks #23) but rs6 inconclusive; fixed in S1_respite.qb (mob spawning off, noon, kill mobs), rerun; timeout 40 s waiting for /\brs6 wasn't careful whi(l)?e gardening/; timeout 120 s waiting for /\brs7 (wasn't careful .*whilst fighting/death\.attack\.farmersrespite\.witherRoots\.player)/; open look 1: RSP-15 wording ("wasn't careful while gardening", "... whilst fighting Evoker") on a client: the dedicated server prints the jar's text |
| SQ-PET-79 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-18: summon minecraft:cat is replaced by the Cozy cat; @e[name=ipga] found nothing (No entity was found); summon cozys-improved-cats:improved_cat instead; no line matches /verb=waitcount .*end=ok/; /(\[cdevtest\] .*(done=0/error=)/Unknown (item/block/block type)/Incorrect argument for command/Unknown or incomplete command/That position is not loaded)/ matched: [18Dec2026 10:07:03.435] [Server thread/INFO] [com.SaintAlfonzo.cdevperfbot.BotTestVerbs/]: [cdevtest] verb=pbot.interact bot=ipg79 error="CommandSyntaxException: No entity was found" |
| SQ-PET-80 | PASS | 3 checks passed |
| SQ-PET-81 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-18: same vanilla-cat summon, @e[name=ipt8] not found, cat never existed; waitcount itself works (end=timeout is the log line, expect wanted ok because the poppy stayed); no line matches /verb=waitcount .*end=ok/ |
| CSW-86 | BATCH-FAULT | reclassified from FAIL: runner judge 2026-12-18: cod unreadable after 200 ticks (burning heat likely killed it, 1 heart/3 s) and name selector; reads at 40 ticks by position; reran queued; no line matches /c86cod has the following entity data: .*creativeatmosphere:(burning/hot)/; FAIL: player temps a 95, b 82.5, c 67.5, d 82.5 all in range; cod read failed: entity gone after 200 ticks (No entity was found), rerun with 40 ticks and position selector |
| CSW-87 | FAIL | a 58.44 vs b 56.87; c 67.5 vs d 64.37; e 76.44 vs d 64.37 (full set plus honey adds 12; doc: adds nothing); a out 53.12 (not 50, not b's 56.87) |
| SQ-ATM-67 | PASS | hut 36.8C = room_500 36.8C (diff 0); hall_cold 13.4 < hall_1785 26.5 < room_500 36.8 |
| SQ-ATM-68 | PASS | hut gauge 71.025 > outside 9.39; room value 71.0 (within 0.1); outside 9.39 <= 25 |
| SQ-ATM-69 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-18: section @@prep leaves spawn-animals=false; ServerLevel discards WaterAnimal (tropical fish) a tick later, so summoned fish and dispensed fish were both gone (No entity was found); gotchas.md l.460. Fix = @@prep spawn-animals=true (section-shared prep, not simple by rule 11); no line matches /Tropical Fish has the following entity data: "minecraft:warm_ocean"/; no line matches /Tropical Fish has the following entity data: "minecraft:plains"/; open look 1: the dispensed fish's ActiveEffects: none, or a creativeatmosphere: chilly or colder effect |
| LOOT-15 | BATCH-FAULT | reclassified from HARNESS: runner judge 2026-12-18: bounds follow creative_loot.md (about 6 of 20) but the igloo roll line also holds tag pieces from sources outside the 30% cold pool (about +0.115 a roll at every difficulty: immersive_armors robes ~16%, wardrobe pieces ~7% in the items line; unscaled), so the share-by-tag metric is not the pool's share; needs a probe change (tool), not a row-only fix; shell exit 1: lootroll_share table=minecraft:chests/igloo_chest mark=L15-igloo rolls=1000 hits=429 share=0.429 min=0.22 max=0.38 members=21 ok=False; PASS: snowy 0.133 and desert 0.325 in bounds, plains 0; hot worn pieces: set_damage in pool (client look, not in the lootroll line) |
| LOOT-16 | BATCH-FAULT | reclassified from HARNESS: runner judge 2026-12-18: same as LOOT-15 igloo, constant +0.115 foreign tag hits unscaled by difficulty (hits peaceful-hard 0.319 vs 0.30 expected); order look PASSes; shell exit 1: lootroll_share table=minecraft:chests/igloo_chest mark=L16-peaceful rolls=1000 hits=588 share=0.588 min=0.37 max=0.53 members=21 ok=False; shell exit 1: lootroll_share table=minecraft:chests/igloo_chest mark=L16-easy rolls=1000 hits=412 share=0.412 min=0.22 max=0.38 members=21 ok=False; shell exit 1: lootroll_share table=minecraft:chests/igloo_chest mark=L16-normal rolls=1000 hits=336 share=0.336 min=0.16 max=0.29 members=21 ok=False; shell exit 1: lootroll_share table=minecraft:chests/igloo_chest mark=L16-hard rolls=1000 hits=269 share=0.269 min=0.09 max=0.21 members=21 ok=False; PASS: peaceful 0.588 > easy 0.412 > normal 0.336 > hard 0.269 falls in order |
| SRM-39 | PASS | lane 1 items snow_block:8 no snowball (64/8); lane 2 snow:16 unchanged; rdetail snow_block*1@0.125; no layer recipe |
| EF-35 | PASS | 14 checks passed |
| EF-37 | PASS | toxin on 6 of 20 pufferfish reads (25 % each, expected about 5), poison on 20 of 20, toxin 0 of 20 fugu rolls; tags checked |
| EF-42 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-18: reads came 12-44 s after the summons; pufferfish Toxin (15 s) read at 80 ticks left, below the batch's 150 lower bound, villager read after expiry; bee Poison (10 s) likely expired too; fixed in dated.qb (early reads, window up to 300), lionfish/rattlesnake still LOOK; no line matches /verb=player name=p42a effects=\S*creativecommon:toxin:0:(1[5-9]\d/2\d\d/300)\b/; no line matches /verb=player name=p42e effects=\S*minecraft:poison:/; no line matches /has the following entity data: \[.*"forge:id": "creativecommon:toxin"[^}]*Duration: (\d\d?/[12]\d\d/300)\b/; open look 1: EF-42: p42b (lionfish) and p42c (rattlesnake) reads show creativecommon:toxin:0 with up to 300 ticks and no minecraft:poison; no read with either = the mob never hit (AI), rerun or check in a client |
| CSW-217 | PASS | T1-T7 effects=-, T8 (9.55 s after swap back) cold back, T9-T11 cold; B2,B5,B8 change by 4.6875 (17.5>22.19>26.88>31.56), other reads equal |
| CSW-225 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-18: white_wool expect regex had item_tags directly after id=, but the tagsof line carries block_tags between; the item_tags list holds creativeatmosphere:insulation/wool (log), leather + kinds=28 with_insulators=0 passed. Regex fixed in atmosphere.qb, rerun queued; no line matches /verb=tagsof id=minecraft:white_wool item_tags=\S*creativeatmosphere:insulation/wool\b/ |
| CSW-226 | OWNER | c20 b226v = b226k 31.25; b226c values on the 50 side; c60 full leather 74.99 (code) vs writeup 67.5: owner rules (runner) |
| CSW-229 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-18: expectations ignore that Felsic and Botania manasteel are epic family (3 levels toward 50, 11.25 per piece, temperature_tags.js; plan: Felsic cold = as netherite). Observed m229 16.25, a 18.4375, b 27.5, d 50.0 equal the doc formula (epic pull, then Felsic cut under 25). Row needs redesign (metal control, expected values, floor test moot at target 50); not simple; no line matches /\] CSW229 m229 ([4]\.[5-9]/5\.[0-5])\d*d$/; no line matches /\] CSW229 f229a (9\.[6-9]/10\.[0-4])\d*d$/; no line matches /\] CSW229 f229b (14\.[6-9]/15\.[0-4])\d*d$/; no line matches /\] CSW229 f229d 25\.0d$/; no line matches /\] CSW229 f229d body 25\.0d$/ |
| SQ-CBP-01 | PASS | line prints: 21 left out by forge:conditions, item entries dropped {endersdelight=2}; loot errors=0 (count differs from r1126q2a 4, absent-mod set differs) |
| SQ-PF-17 | PASS | stage table (mods loaded 31.0 s, constructing 13.1), listeners, 226 startup scripts, saved data 86 reads with fixer line, data fixes, JEI client-only note all present |
| SQ-CBO-17 | PASS | 7 checks passed |
| SQ-CBB-03 | PASS | 6 checks passed |
| SQ-FGD-20 | FAIL | no line matches /verb=entities n=1 by_type=minecraft:wolf:1\b/ |
| SQ-ATM-51 | PASS | order open 9.4 < roof 31.9 < hut 41.8 < campfire 71.0; heater share 32.5 campfire, 18.2 hall_1785 (=32.5*1000/1785), 10.1 hall_3213 (Room of 3213, >0); bot 71.025 = room 71.0 |
| SQ-VB-51 | PASS | 5 checks passed |
| SQ-VH-35 | PASS | 4 checks passed |
| CSW-03 | PASS | 5 checks passed |
| CSW-39 | PASS | 10 checks passed |
| CSW-76 | PASS | 3 checks passed |
| CSW-96 | BATCH-FAULT | reclassified from FAIL: attrs expected armor 2, GT-11 (b14a5843f, 2026-12-17) made the novice hat armor 1 (fixed in batch); health: all three 14, hat cut missing, see report (not simple); no line matches /verb=attrs slot=head attribute=minecraft:generic\.armor op=ADDITION amount=2/; no line matches /name=c96b .* health=(14\.[6-9]/15(\.0)?)\d* max=20/; no line matches /name=c96c .* health=15\.[5-9]\d* max=20/; FAIL: 100 witches, Looting III: no apprentice/novice hat among drops; witch_hats.js says witches wear the hat (5% drop chance), loot table drops none, so the look is stale (not reached by kill verb) |
| CSW-97 | PASS | 8 checks passed |
| SQ-PET-01 | PASS | 8 checks passed |
| SQ-PET-10 | PASS | 4 checks passed |
| SQ-MCA-10 | PASS | 3 checks passed |
| SQ-VH-22 | PASS | bone counts layers 1-3 121, 22-24 134 (mid 132/105), floor layer 0 = 0, over stone 0 and place failed |

Counts: PASS 29, BATCH-FAULT 12, OWNER 5, FAIL 3

