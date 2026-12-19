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
- 11:42 runner B: drive r1218s2 started (user unit `r1218s2-drive`; `server_2.plan.rest.json`, 53 rows in 21 steps,
  driver estimate about 503 min), timer `scratch-check-r1218s2` with `--stall 5`; perf mark `r1218s2` in r1213b; 22 GB
  free; `game_jvms.sh` empty before the boot. RUNNER.md `Run: r1218s2` (r1218r1 line moved to `Previous:`).
- 12:32 r1218s2 steps 1 to 11 done (14 rows); judged 12:33 to 12:36 by one scratch-judge (no file edits): PASS 12,
  OWNER 1 (CMP-55: server half passes, stray bare after the restart; client half is the hand check), BATCH-FAULT 1
  (PF-43), FAIL 1 (SQ-NE-01). VBV-06 PASS: the rehearsal fix held.
- PF-43 (`r1211/blockcut.qb`): CRASH at boot 2 reclassified BATCH-FAULT, not simple. The row's `edit` step copies the
  stale `perf/runs/r1211w2/jars` set over `mods/`; it holds creativecalendar-1.0.0, which Creative Atmosphere's
  `mods.toml` refuses (`[0,0.0.1)`), so FML stops. Boot 1 is not the old-jar boot either: the installed Common already
  has the cut (`cdevtest state 232 0 90` air, no block entity), so the four captures stay unset. Needs a fresh
  old-Common jar set without calendar and re-derived counts (rewrite pass).
- SQ-NE-01 FAIL (`incubation-nests #1`, product): emu summoned 12:09:38 (PersistenceRequired), gone at the 12:09:41
  read with no death or damage line; no nest in 12000 ticks. Same symptom as r1209ff; suspects an entity-join or
  removal path on `alexsmobs:emu` (mob spawns, Atmosphere MobTemperature) or EmuNests / EntityEmuEggLayerMixin; not
  one clear spot.
- 13:07 r1218s2 steps 12 to 16 done (22 rows); judged 13:08 to 13:14 by three scratch-judge agents (one per file
  group: crops/S1_respite/compat_build, `r1206cs/csw.qb`, `r1211/csw_new.qb`). crops 4 PASS; CSW-11, CSW-27, CSW-73,
  CSW-92 PASS (CSW-11's `look` reworded in csw.qb: the bot is woken 0.5 s after the second sleep, the skip is never
  read).
- SQ-RSP-21 FAIL (cycle 2; product, `drinks #23`): rs6 passes now (the jar prints "whie gardening", the regex allows
  it); rs7 dies "withered away" (`damage-tags msgId='wither' amount=20`) after the evoker fangs, no witherRoots line.
- SQ-PET-79, SQ-PET-81 BATCH-FAULT, not simple (cycle 2, no third fix: cause unproven): `Summoned new ipga` / `ipt8`,
  then `@e[name=...]` finds nothing within seconds, no kill, despawn or damage line. Cats with the same NBT live at x
  44000 (`r1216p/whiskers.qb`, SQ-PET-50 PASS) and x 52010; these rows use x 153020 and 153220. Rewrite pass: move to
  a proven cat area, select by Tags, read the cat count right after the summon.
- BF-FIX CSW-17: base read 49.4 = 50 plus the day fluctuation (CS-196) -> expects accept base 45 to 54.9 with matching
  scale and Celsius; rerun queued.
- BF-FIX CSW-21: snow 33, 35, 0, 0; cold_sweat.md CSW-21 (CS-197) puts mid spring rain below y320, so y300 is bare ->
  counts `>0` twice, `0` twice; rerun queued.
- CSW-26 BATCH-FAULT, not simple: husks lose `/effect give` level effects within about 3 s (MobTemperature.levelEffect,
  CS-211, sets mobs to their felt level); all four hits equal. Needs a boot-time `[temperature.mobs]` off or an immune
  mob (rewrite pass).
- BF-FIX CSW-78: survival read 1 s after `gamemode survival` showed no effect; CS-136 waits out the 9 s swap cooldown ->
  `tickwarp 200` before the read; rerun queued. Doc: cold_sweat.md CSW-78 still says "returns at once" (stale vs CS-136).
- BF-FIX CSW-88: fridge cooling counts day time (CS-141) and the row has `doDaylightCycle false` -> `time add 24000`
  before the second opening; rerun queued.
- BF-FIX CSW-81: base 49.4 / 24.6 (day fluctuation on by default, CS-196; the row set a dead key `fluctuation`) and old
  region values -> `dayFluctuation false` for the exact reads, winter base 24.9 per the writeup; rerun queued.
- CSW-86 BATCH-FAULT, not simple (cycle 2): player half in range again (95, 82.5, 67.5, 82.5); the cod is gone at 40
  ticks too: the section prep has `spawn-animals=false`, which discards water animals a tick later (gotchas.md). Needs
  its own section with `spawn-animals=true` (shared prep, rule 11).
- CSW-85 FAIL (product, suspected; `temperature #73`): c85d stood 40 s in soul fire, no "discovered the floor was lava"
  and no death; c85 took one hotFloor hit (1.0) in about 4.5 s where CS-140's 1 hp/s gives about 4. Suspect
  `SoulFire.entityInside` (`tickCount % 20 == 0` gate) against a fake player that may not run `checkInsideBlocks` each
  tick; confirm bot vs product with a real player.
- CSW-93 FAIL (open: product or setup; `temperature #78`): zombie reads one level less extreme (cold at 5.0, warm at
  82.5, hot at 95), creeper chilly at 5.0 where the rule wants cold. Suspects the roofed pen reading under the set
  value, or UndeadClothes dressing the zombie. Two diagnostic `elementstemp` reads added; rerun queued for evidence.
- PF-43, CSW-26, CSW-86, SQ-PET-79, -81 left for a rewrite pass. Rerun list `perf/runs/r1218/rerun.txt`: CSW-17, -21,
  -78, -81, -88, -93.
- 13:59 r1218s2 finished, 21/21 steps; JVMs down; the drive set RUNNER.md idle, runner B re-claimed it. Steps 17 to 21:
  SQ-ATM-70, SQ-PET-20, -27 to -30, -32, CSW-225 (rehearsal fix held), CSW-227 PASS.
- 13:59 runner B: drive r1218L started early (user unit `r1218L-drive`; `long.plan.rest.json`, 4 rows in 2 steps),
  timer `scratch-check-r1218L --stall 5`, perf mark `r1218L`; 20 GB free. Its files (`r1212L/ST.qb`,
  `r1201d/rows/EFB.qb`) share nothing with the server_2 fixes, so the server_2 judging runs beside it and the
  server_2 reruns go after it as `r1218r2` (with any long-drive fixes).
- 14:00 to 14:07 steps 19 to 21 judged by two scratch-judge agents (`r1218/dated.qb`, `r1218/atmosphere.qb`).
- EF-42 BATCH-FAULT, not simple (cycle 2): early reads now work (pufferfish bot toxin:0 59 ticks, no poison; cave spider
  bot poison 127, no toxin; zombie none), but the bee bot shows no poison in 8 reads, the lionfish bot drowned in the
  2-deep pool (air -14, health 15.3, no mob hit), the rattlesnake bot stays at 20 and the villager has no effect 9 s
  after its puffed pufferfish (as in r1218reh). No hit is proven, so no third fix. Rewrite pass: reads of the villager's
  Health, the bee's presence, lionfish and rattlesnake positions, a raised lionfish pool. Open product question:
  villager Toxin (effects.md EF-42) never seen in two runs.
- BF-FIX CSW-237: the PLY..SKY captures ran before the `/elementstemp` replies (server 11 s behind) -> a `waitlog` on
  the readout before each of the 7 captures; rerun queued.
- BF-FIX CSW-238 (depth part): the andesite locate gave y64, above depthTopY 48 (`TempCurves.overworld`), so the
  readout says `surface` by design -> probe at y40; rerun queued. Ledge snow part not simple: reads 0 at y41; probable
  cause `placeSnowInBlockNaturally = true` (SrmSnowfall puts layers into the stone ledge itself), needs a held-layer
  probe; it will fail again on that part.
- BF-FIX CSW-228: N6 read 12.44 after 3.7 s of drain at 0.67 a second between N5 and N6 -> N6 range 10 to 15.9; rerun
  queued.
- BF-FIX CSW-230: Late Spring day 8 noon 57.3 = 50 + 17.5 x 5/12 (third of 6 gradient days, CS-138); the 1.5-above
  check belongs to day 6 -> the row also reads day 6 noon; rerun queued. Doc: cold_sweat.md CSW-230 "the day before
  Early Summer about 1.5 above 50" should say the third day before (the day before reads 7.3 above).
- BF-FIX CSW-231: the P stage warped 200 ticks (others 900), all six bots still at 35 -> `tickwarp 900`; rerun queued.
  PC1 (ice shard left it at 35) and PI1 (icicle `state` at y66 read air) may still fail: judge on the rerun.
- CSW-235 PASS (45.0, 17.5, 82.0, 96.0, 99.0; control natspawn spider n=866, cold none).
- 14:50 r1218L finished, 2/2 steps; JVMs down; the drive set RUNNER.md idle, runner B re-claimed it. 14:51 rerun drive
  r1218r2 started (user unit `r1218r2-drive`; `perf/runs/r1218/rerun_r1218r2.plan.json`, list copied to
  `rerun_r1218r2.txt`: the 11 server_2 fixes, 13 rows with setup rows, 4 steps, driver estimate to 18:58), timer
  `--stall 5`, perf mark `r1218r2`. `rerun.txt` emptied.
- 14:52 to 14:54 r1218L judged by one scratch-judge: SQ-EFB-05 PASS (kept over 60:40: 0; kept 50:50 to 60:40: 0;
  basewater 0, waterbelow 0). SQ-EFB-03, SQ-EFB-04: log halves pass (over6 0; kept mound starts witch_hut [147,-41]
  2 mound columns, ancient_dungeon [147,-74] 1; ruins ruin_cluster [3,-110], ruin_scatter [5,-96], field_stone_ruins
  [20,-106]); the side views stay owner looks (client).
- BF-FIX ST-240: exit 1 from `castles 1 kept 1` read right after the two r 400 squares (only the highlands castle
  [122,88]); the castle locate generated 17 more later in the row (16 of 18 kept, 89%, doc: at least half) -> count
  shell moved after the `efb_judge.py under` probe (`r1212L/ST.qb`); rerun queued as r1218r3
  (`perf/runs/r1218L/rerun.txt`). Look 1 PASS from text: plains square 0 castles, highlands 1 kept (0 air, 0 mound);
  world-wide 2 CANCELLED, both too wet ([352,354], [513,490]); no cancel on air, so no case for dropping
  `land/highlands`.
- 15:36 r1218r2 finished, 4/4 steps (13 rows); JVMs down; RUNNER.md re-claimed. 15:37 drive r1218r3 started (ST-240
  alone, `perf/runs/r1218/rerun_r1218r3.plan.json`, user unit `r1218r3-drive`, timer `--stall 5`, perf mark). 15:37 to
  15:40 r1218r2 judged by two scratch-judge agents (cycle 2 for every row).
- r1218r2 PASS: CSW-17, CSW-21 (snow 34, 34, 0, 0 per CS-197), CSW-78 (creative none; survival cold; after35 cold),
  CSW-88 (wetness 0.990, 0.986), CSW-230 (Mid Spring day 4 bases 52.0 day, 52.8 night; day 5 9 am new pick 47.7; day 6
  noon 51.5, day 8 noon 57.3, Early Summer day 4 67.5, Mid Winter 24.9).
- BF-FIX CSW-81 (cycle 3): the `== 3` count at x 18599 also matched the five later fluctuation reads (3 + 5 = 8) -> the
  fluctuation reads moved to x 18601 (same plains); queued for r1218r4. Their values (48.7, 46.4, 50.0, 49.6, 49.9)
  already answer the look.
- BF-FIX CSW-93 (cycle 3; setup, not product): the diagnostic reads show the sealed pen is a room: World 21.9 at set
  5.0, 78.1 at set 95 (room pull 16.9 both ways), which explains the zombie one level less extreme and the creeper
  chilly -> `setblock 18977 64 17004 minecraft:air` after the hollow fill (one open block, no room; cold_sweat.md
  CSW-67); queued for r1218r4. Not a product finding unless the rerun still differs.
- CSW-228 FAIL (product; `temperature #102`; owner question): the sprout points drain 9.3 -> 0.8 over 15 s, but the
  body never moves: O15/O16 read 20.0 (writeup about 30), Q reads 62 to 63.3 (67.5 cap never reached). Each sprout
  step adds 2 points per 3 s and the 3 s body drift (`BodyTemperature.onPlayerTick`, DRIFT_SECONDS 3) pulls it back
  before the next step. cold_sweat.md CSW-228 and CS-195 say "10 in all on top of its drift". Suspects
  `BodyTemperature.soulSproutSecond` (drift ordering), `ClothingRules.soulSproutStep`.
- CSW-231 BATCH-FAULT, not simple (cycle 2): the hits act as documented (snowball 35 -> 32, ice ball -> 29, stray
  arrow 20 -> 17.5, Parched arrow 40 -> 46, shield bot held at 35), but three faults remain: the P stage's `time set
  midnight` adds time -15 (bots settle at 35, not 50), the icicle `setblock` has no state (reads air at once; needs
  `[vertical_direction=down,thickness=tip]`), and the `alexsmobs:ice_shard` summon left p231c at 35 (probe or
  product, unproven). Rewrite pass.
- CSW-237 BATCH-FAULT, not simple (cycle 2): the waitlog fix worked (plains, taiga, desert, badlands, savanna captured);
  `locate biome` from 0 100 0 finds no `terralith:mountain_steppe` or `terralith:skylands`, so MS/SK cascade. Also the
  Mid Winter noon expect `base 24\.9,` is too exact (read 24.6; doc: never above 24.9), and savanna Late Winter rain
  counted 1 snow where 0 is expected (unproven). Rewrite pass.
- CSW-238 BATCH-FAULT, not simple (cycle 2): troughs, fungal 50.0 and the cave list pass; ledges y40, y32, y20 snow 0
  (held layers, known); `/elementstemp` at y40 prints `World 32.5 chilly ... : cave` (another listed cave, deep dark
  is 32.5), not the andesite `: depth`. Rewrite: scan y 30 to 46 for the andesite spot, count held layers.
- 15:47 r1218r3 STALL event: the boot had failed at 15:37:47 (`Failed to start the minecraft server`,
  `RuntimeException: Couldn't watch config file`, caused by `IOException: User limit of inotify watches reached`;
  copy `perf/runs/r1218r3/crash/boot_inotify_latest.log`). The JVM stayed up without a `Done (` line. 15:49 `drive stop
  r1218r3` (the driver killed its own JVM 3223668; step failed, resumable). Environment fault, not fixable in-run: the
  user's inotify watches are at 65643 of `max_user_watches` 65536; 11 older Claude editor sessions (not this run's)
  watch the repo tree at about 5,200 to 5,400 each (development/, kubejs/, tools/, feature_writeup/, config/), and
  raising the limit needs root. Every later boot (worldgen and client drives too) will fail the same way until
  watches free up (sessions closed, or `sysctl fs.inotify.max_user_watches` raised by the owner). Watching for 300
  free watches until 16:15, then deferring ST-240 (r1218r3 resumable) and CSW-81, CSW-93 (`perf/runs/r1218/rerun.txt`).
- 16:18 inotify watches still at 65643 of 65536 after 25 minutes: ST-240 (drive r1218r3, stopped, `drive resume r1218r3`
  once watches are free), CSW-81 and CSW-93 (cycle 3 fixes made, in `perf/runs/r1218/rerun.txt`) deferred. TODO
  write-back for r1218s2, r1218L and r1218r2 done (`tools/scratch_query/batches/r1218/writeback.py`, 46 rows logged);
  S+ on `blockrunner #33`, `crops #65`, `seasons #4`, `temperature #1`, `mob-and-block-tweaks #7`, `mobs/tweaks #10`,
  `mod-integration #129`, `#130`, `#131`, `#134`, `#137`, `#244`. Product FAIL evidence logged on `incubation-nests #1`,
  `drinks #23`, `temperature #73`, `#102`. All JVMs down; RUNNER.md left claimed for the orchestrator.
- 2026-12-18 16:35 environment fault cleared: boots failed 15:37 to 16:30 on the user's inotify watch limit (65536; 32 stale
  editor sessions held about 58,000 watches). The owner raised `fs.inotify.max_user_watches` to 524288 and had the
  stale sessions closed (owner, 2026-12-18); 7307 watches in use after. Runner C resumes r1218r3, then the CSW-81 and
  CSW-93 reruns and worldgen.
- 16:31 runner C: `game_jvms.sh` empty, inotify limit 524288, 17.6 GB free (`qclean.py --old` finds nothing to
  free). `drive resume r1218r3` (ST-240, cycle 2 of its fix), timer `--stall 5`, perf mark `r1218r3 resume`.
- 16:35 r1218r3 boot `Done (212.6s)`, no inotify error; ST-240 running.
- 16:53 r1218r3 finished, 1/1 step; JVMs down; RUNNER.md re-claimed (Run: r1218r4). ST-240 PASS (cycle 2, judged by a
  scratch-judge): all checks passed with the count after the probe; look from text: plains square 0 castles, highlands
  square 1 kept ([122,88], 0 air, 0 mound); world-wide 18 castles, 16 kept, 2 CANCELLED both too wet ([352,354],
  [513,490]), 0 on air or mound; no case for dropping `land/highlands`.
- 16:55 rerun drive r1218r4 started (user unit `r1218r4-drive`; CSW-81, CSW-93, cycle 3 of each; list copied to
  `perf/runs/r1218/rerun_r1218r4.txt`, plan `rerun_r1218r4.plan.json`, 3 rows with the setup row); `rerun.txt` emptied;
  timer `--stall 5`, perf mark `r1218r4`.
- 16:57 r1218r4 finished, 1/1 step (3 rows); JVMs down. Judged by a scratch-judge (cycle 3, the last):
  CSW-81 PASS (fluctuation reads at x 18601: 48.7, 46.4, 50.0, 49.6, 49.9; exact-read count at x 18599 = 3).
  CSW-93 ends at the 3-cycle cap, BATCH-FAULT (not product): the opened block removed the room pull (no room term in
  `/elementstemp`), but the pen keeps its stone roof and the roof term pulls 7.5 toward comfortable (cold_sweat.md):
  set 5.0 reads World 12.1 cold (zombie `cold`, creeper `chilly`, never freezing; Health 20.0 both reads), set 95 reads
  87.1 hot (zombie `hot`, never burning). Rewrite pass: open the pen's top, or set values that stay freezing and
  burning after the 7.5 roof pull; keep the 17.5 step, which passed. No further rerun this run.
- 17:01 worldgen drive r1218w started (user unit `r1218w-drive`, `perf/runs/r1218/worldgen.plan.rest.json`, 21 rows in
  11 steps, fresh world per group), timer `--stall 5`, perf mark `r1218w`; 16 GB free.
- 17:30 r1218w steps 1 to 4 judged by a scratch-judge (cycle 1): SQ-EFB-00 PASS; CSW-29 PASS (grace_left 71880 ->
  67020 -> 66900 after the rejoin, not reset); SQ-FTH-36 PASS (cow cell beef 3; player-killed villager left no flesh
  mob); CSW-55 PASS (spawn_water frozen_ocean on the cod, warm_ocean on the tropical fish).
- BF-FIX CSW-54: pen 1 sat at y120 to y121, far above the snowy plains ground, so the animals felt the height (R8,
  cold_sweat.md): chicken `freezing` instead of `chilly`, wolf `chilly` -> the row captures the column's surface y
  (`TS`, from `/elementstemp`) and builds pad, summons, permafrost, bot and reads at `TS+1` to `TS+5` (`r1206cs/csw.qb`,
  lint clean); queued in `perf/runs/r1218/rerun.txt` (cycle 2). The frozen peaks pen passed.
- 17:42 r1218w steps 5 and 6 judged (cycle 1): CSW-82 PASS (ice marsh pad ages 1:35, 2:21, 3:9, 4:2, max 4, not 12
  to 18; climate cold, season type COLD); CSW-94 PASS (13 villagers health 20 = max, acclimation 2.5; desert clothes);
  FBB-40 PASS (surface 8.2 to 8.3 crystals per chunk, snowy_plains 0; ice caves 1036 on packed ice, snow block,
  permafrost; frozen ocean 44: 28 on packed ice, 16 on plain ice; none on logs, leaves, water). Owner question (doc vs
  code): CSW-94's `acclimation_max` reads 45.0 on villagers (`MobParams` villagerAcclimation 45, Elements toml 45);
  cold_sweat.md CSW-94 says at most 30.
- BF-FIX CSW-98: the row expected the old cold-only gear (vindicator without boots, witch in leather, plains pillager
  empty); `MobRules.HUMANOID_GEAR` and user_checks.md CSW-98 (CS-121, CS-175 rulings) give every piece in every
  climate, witch robes plus the apprentice hat -> c98v, c98w, c98q expects rewritten to the rulings
  (`r1211/csw_new.qb`, lint clean); queued (cycle 2). Doc finding: cold_sweat.md CSW-98 still describes the old design.
- 18:01 r1218w step 7 judged (cycle 1): SQ-EFB-01 PASS (spawn probe 6 starts, `done=1`, skipped 0; spawn not ocean,
  so no square-tile rerun); SQ-EFB-11 PASS (98 `under` lines, vslog 5 pairs, 0 flagged; only 5 of the asked 20 pairs
  survive the `--except` filter, most starts being ocean, underground, sky or dungeon: thin sample). Vslog pairs
  (logged water / air; probe water-below max / over6): aquacultures_common -42 33 0/0, 0/0; forest_ruins ruin_7
  -14 19 0/0, 0/0; village_plains -25 32 0/0, 0/0; mini_clock_tower -19 9 0/0, 0/0; fresh_watchtower -19 30 0/6, 0/0.
- 18:17 r1218w step 8: SRM-40 PASS (17 checks). 18:26 STALL event (6 min, step 9): CSW-43 is inside `cdevtest tickwarp
  72000` (started 18:18:34, row wait cap 3600 s), JVM busy (127 to 190 % CPU): a known quiet operation inside its cap,
  not a hang; left running.
- 18:33 the 72000-tick warp ended (879.6 s, 81.9 tps); 24000 ticks 293 s. 18:39 step 9 done; judged (cycle 1):
  CSW-02, CSW-28 PASS; CSW-24 PASS (Body 37.4 -> 28.1 over about 116 ticks = 1.56 x; drift factors bare 1.56, snow
  2.34, iron 0.60 as the doc says, leather 0.40; the death reset needs a real client death); CSW-43 PASS (acclimation
  6.18 after 3 desert days, 6.17 after death, 2.83 after a snow day). CSW-22 BATCH-FAULT, not simple: lush_caves gave
  0 cells in the 5x5x3 grid (dripstone 31 of 31 read 32.5 chilly cave), and every y-60 column is a Terralith cave
  biome (deep_caves, mantle_caves), so the `: depth` count at y-60 is 0 (y32, y-16 depth lines present); the row's own
  note (2026-12-14) already calls it a sampling fault. Owner question: fixed-seed spots, or drop the lush and y-60
  checks.
- 18:51 STALL event (9 min, step 10, CSW-240): not a hang. `chunky world zztest:ice_caves` printed the usage line
  (`chunky world <world> - Set the world target`): the step's world has no `zztest:ice_caves` dimension (section 3's
  `@@prep` does not write it, unlike `r1217/server_b.qb`), so Chunky ran its 169 chunks in the overworld and the row
  waits out `waitlog Task finished for zztest:ice_caves 1800` (to about 19:12). Left running so the pond half still
  runs after the timeout; fix after the step ends (never edit a running step's rows).
- 19:12 CSW-240's first `restart` (after `probabilityOfRareIce=300`) failed the world load: `Value provider too high:
  256 [300-300]`, then `Exception reading ./r1218w_s09/level.dat ... Unbound values in registry ... placed_feature:
  [rare-ice:rare_ice]` (rare-ice builds its placed feature with `CountPlacement.of(probabilityOfRareIce)`, which
  allows at most 256); the JVM sat without `Done (`. 19:14 `drive stop r1218w`, killed the drive's own idle JVM 3665751
  (log copied to `perf/runs/r1218w/crash/CSW-240/restart1_latest.log`); the row was cut before a result, so it reruns
  on resume.
- BF-FIX CSW-240 (cycle 1, two faults proven from the log): (1) no `zztest:ice_caves` in the world -> the row writes
  the dimension file (the `r1217/server_b.qb` line) with an `edit` and a `restart` before the Chunky task; (2)
  `probabilityOfRareIce=300` -> 256, the mod's maximum (`r1218/atmosphere.qb`, lint clean). Doc finding: cold_sweat.md
  CSW-240 says 300, which no server can load. Scratch `s09/srv/config/rare-ice.properties` set back to 3. 19:15
  `drive resume r1218w` (user unit `r1218w-resume1`).
- 19:18 the row's dimension file worked (Chunky 169 chunks in `zztest:ice_caves`), the 256 restart booted (`Done`
  19:19). 19:27 step 10 done, judged: CSW-240 PASS (census packed_ice 160978, ice 4523, rare_ice 72 = 0.043 % of the
  cave ice, 57 of 72 beside packed ice, y -40 to -9; pond at 256: ice 244, rare 0; the writeup's "as often as in other
  ice" against Rare Ice's own veins is not measured). CSW-242 BATCH-FAULT -> BF-FIX CSW-242: capture RMY read the log
  before the lagged `/elementstemp` reply (server 392 ticks behind after the forceload; the reply came at 19:24:59 and
  matches) -> a `waitlog` on the reply before the capture (`r1218/atmosphere.qb`, lint clean); queued (cycle 2). The
  locate worked (rocky_mountains at 1856 164 1920).
- 19:33 r1218w finished, 11/11 steps (the drive set RUNNER.md idle; re-claimed). 19:38 `qclean.py --old --apply --need
  15` freed 1.3 GB (13.7 -> 15.0 GB). 19:40 worldgen rerun drive r1218r5 started (user unit `r1218r5-drive`; CSW-54,
  CSW-98, CSW-242, fresh world each, `perf/runs/r1218/rerun_r1218r5.plan.json`, list `rerun_r1218r5.txt`; prescreen 0
  likely), timer `--stall 5`, perf mark `r1218r5`; `rerun.txt` emptied.
- Step 11 judged (cycle 1): CWG-17 PASS (15 corpses, kit judge bad 0, worn gear, spruce logs and saplings, one
  waterskin each; offhand 4 copper shields, 6 torches, 5 food; main-hand tool 12 of 15; the one opened corpse holds
  igloo items: 4 gold nuggets, rotten flesh, a stone axe; the 2-in-3 share needs more opened corpses). FBB-39
  BATCH-FAULT, not simple: the check "packed ice more than permafrost" read 443702 vs 524647; a block-volume ratio
  does not measure the doc's "walls mostly packed ice" (a face property; the 2-block shell lies outward, floor cover
  replaces packed ice). The judge's loosening to `pi > 0.5 * pf` was reverted by the runner (it followed the output,
  not the docs; run default 11); rewrite: count air-adjacent wall faces by block. Cryosol 1040, rare ice 283, deep
  packed ice, control 0 and ores beside packed ice passed. The FBB-39 client half stays the owner's look.
- 19:46 r1218r5 step 1: CSW-54 (cycle 2) BATCH-FAULT, not simple, no further rerun: the cycle-1 fix's waitlog wanted
  `underground below -?\d+` but the reply reads `below y58` (timed out; the capture still set TS 74; regex fixed in
  `r1206cs/csw.qb`); and no animal had any temperature effect after 200 + 1200 warped ticks, at the ground pen (y75) and
  at the frozen peaks pen that passed in cycle 1 (five freezing reads at 17:17). The 200-tick warp ran at 9.4 tps and 3
  of the 7 acclimation writes 10 s after the summons found no entity: lag or the acclimation reset order, unproven.
  Rewrite pass: wait for each summon by tag, read acclimation before the warps.
- 19:49 r1218r5 CSW-98 PASS (10 checks, expects per CS-121, CS-175). 19:54 r1218r5 finished, 3/3 steps; JVMs down.
  CSW-242 PASS (cycle 2; judged by the runner from text: both `/elementstemp` lines name terralith:rocky_mountains,
  surface y179; snow layers settle in every season: mid spring 109, mid summer 105, mid autumn 101, mid winter 103).
- 20:02 TODO write-back for r1218r3, r1218r4, r1218w, r1218r5 (`writeback.py ... --runner "runner C"`, a new option;
  S+ on `mob-and-block-tweaks #15`, `#16`, `mod-integration #162`, `#163`, `temperature #6`, `#43`); doc findings
  and owner questions logged on `temperature #4`, `#79`, `#80`, `#105`, `mod-integration #162`. Verdicts in 8.3.
  All JVMs down; RUNNER.md left claimed for the orchestrator (Phase: worldgen done). Free disk 14 GB.
- 20:04 runner D: client block r1218c claimed (RUNNER.md `Run:` line). Preflight: `game_jvms.sh` empty; 12.5 GB
  memory available, swap 23 %, load 1, 21 GB free. `jarstamp.py pending` lists creativeCommon (built 09:08, installed
  08:59 dirty) while Atmosphere and Compat built after it are installed (gotcha r1220dc), and creativeLoot: the client
  gets the same Common and Loot builds the server drives pinned (`1.3.0+d42141bea.2612180908`, `1.0.0+782f5aa91`),
  copied to `perf/runs/r1218c/jars/` and passed with `--jar` (throwaway client only). Every client list line lints 0 E.
  Watch: `tools/scratch_query/client_watch.sh` (new: owner thresholds of this run and the 5-minute hang rule on the
  client's latest.log and row logs). 20:04 CQ-SH-03b alone on a fresh client (`client_chunks.py
  perf/runs/r1218c/list_sh.txt perf/runs/r1218c/client --chunk 1 -- --xmx 6G --drop "DistantHorizons*" --jar ...`).
- 20:10 CQ-SH-03b: the client lived through two `/reload` and one resource reload (no crash, no OutOfMemoryError);
  three `[jei] Armor Trims pages:` lines, no "no recipe category registered" line; text checks pass, the coast template
  page shot is the owner's look (`test_captures/judgement/qrun_r1217_client_res/`). 20:11 main list started
  (`client_chunks.py perf/runs/r1218c/client_list.txt perf/runs/r1218c/client --chunk 12 --from 2 -- ...`, same serve args).
- 20:19 client launch 1 (list lines 2 to 13) done; judged (scratch-judge): CQ-YMB-03, CQ-HTD-04, CQ-JT-01 PASS; 11 rows
  owner LOOK (every text check passes, shots open): YMB-05, YMB-09, YMB-14, CQ-CMP-36, -37, CQ-CEQ-02, CQ-HH-101,
  CQ-JW-02, CQ-OXD-01, CQ-PET-01, CQ-RE-01. No product FAIL.
- BF-FIX CQ-CS-08 (cycle 1): a `do do {"tooltip_text": ...}` step (`r1205/C1_gear.qb` line 88) failed to parse
  ("Expecting value: line 1 column 1", the r1215 "harness read error" too) -> extra `do` removed; queued in
  `perf/runs/r1218c/rerun_list.txt`. Stale look text: it still names the Face slot (Eyes and Mouth since 2026-12-14).
- 20:34 hang watch fired (5 min without a log write): not a hang. CQ-BUG-02 (`r1216b/bugs_client.qb`) waited out its
  `waitlog` (the flat capture world has no deep ocean: `locate biome` found none) and now sits in its own `sleep 480`;
  driver state SERVE, idle, ticking. The row is a planning fault of this list: it tests Distant Horizons on real
  terrain, and the list drops Distant Horizons on a flat world. Void here; it gets its own launch at the end
  (`--world-src` a group B server world, Distant Horizons kept).
- 20:42 client launch 2 (lines 14 to 25) done; judged (scratch-judge): SQ-MIN-05 PASS; owner LOOK (text checks pass,
  shots or hand looks open): CQ-SH-03, CQ-TTP-03, CQ-YMB-09, CQ-OXD-05, CQ-FX-03, CQ-CEN-02, CQ-BUG-01, CQ-FO-76 (57
  checks; the r1215 "likely product" is gone), FO-55, CQ-JC-02, CQ-JC-03 (no automated steps), CQ-OB-01, -03, CQ-PET-12,
  -14. CQ-BUG-02 void (above). CQ-FBB-35b, FBB-35, FBB-36: void, wrong launch (their batch wants a bare
  Frostbitten-only client in its own game dir with per-launch caches and configs; `creative-split #15` pins that
  flow until the owner asks; reclassified BATCH-FAULT "wrong launch", not rerun, deferred). Planning fault of the list
  (`lists.py` takes these batches' launch notes as shared-client rows); also CQ-CPT-02 (`r1221a/client.qb` header:
  "an OWN LAUNCH ... never in the shared list") is in line 32: void there, own launch at the end
  (`JAVA_TOOL_OPTIONS=-Dcreativeengineering.donorjars.nofetch=true`, no `upstream/via_romana-2.2.3` in the game dir).
- 21:26 client launch 3 (lines 26 to 37) done; judged by two scratch-judge agents: CQ-OXD-54, CSW-35 PASS; owner LOOK
  (text checks pass, shots open): CQ-OXD-10, -27, -36, -44, -46 to -53, CMP-53, FBB-01b, FBB-03b, CQ-ATM-01, CQ-ATM-05,
  CQ-CMP-70, CQ-NP-20, CQ-PRT-10, CQ-RCL-01 (Updated Engineering is in options.txt at exit; on during the row not
  proven), CQ-RCL-02, CQ-VBV-01, CQ-CMP-58, -59, -60, -63, -64, -65, CQ-CS-03, -16, -18, CQ-CSW-50, CSW-30, -31,
  -32, -33, -51, -53b. Void on the flat world (no `snowy_plains` to locate, dunes shots of void): CQ-ATM-02, -03,
  -04, -06, -07 -> `perf/runs/r1218c/rerun_world_b.txt` (one launch on a copy of a seed 8675309 world). Void launch:
  CQ-AFK-01 (the batch wants `afk.idleMinutes = 0`, the client had 10), CQ-CPT-01 (needs the Via Romana 2.2.3 donor
  in `upstream/`), CQ-CPT-02 (own launch). No product FAIL.
- Brief correction: the ATM-06 of `temperature #168` (Wall Thermometer gauge, creative_atmosphere.md) has no batch
  row; `lists.py` matched it to CQ-ATM-06 (desert dunes, `r1216g/atm_client.qb`) by id. The gauge stays the owner's
  look (user_checks.md, "ATM-06 Wall Thermometer gauge" and "ATM-06 look-at lines").
- BF-FIX FBB-07b (cycle 1): `target` reads missed, the eye stood in the floor (look from y 100, pitch 30) -> eye
  101.62, `at` on the block; queued.
- BF-FIX FBB-10b (cycle 3, the last): thin_1 and thin_2 icicle tips 5.6 and 6.3 blocks from the eye, past creative
  reach -> eye y 104.62 at z 0.5; queued.
- BF-FIX CSW-44 (cycle 1): netherite boots and the Felsic helmet read "Temperate clothing" (temperature #121, owner
  2026-12-14, took the pull-to-center families out of the cool tag); the row still expected "Cool clothing" -> those
  expects follow #121; queued. Doc finding: cold_sweat.md CSW-44 still lists netherite, echo, Felsic and dragon as
  "Cool clothing".
- 21:35 correction: CQ-CPT-01 had its donor (the capture game's `upstream/` is a link to the instance's `upstream/`,
  which holds `via_romana-2.2.3+1.20.1-forge.jar`): owner LOOK, not void. CQ-AFK-01 starts the test by command, so
  `idleMinutes = 10` mainly risks a stray test in other rows; rerun once with 0 anyway. End launches written to
  `tools/scratch_query/batches/r1218/client_end.sh` (rerun list, world_b, Distant Horizons, afk, CPT-02 with
  `JAVA_TOOL_OPTIONS=-Dcreativeengineering.donorjars.nofetch=true` and the game's `upstream` link swapped for a link
  folder without the donor for that launch only), then `pairs.sh` (two pair lines, then the rejoin own launches).
- 21:38 client launch 4 (lines 38 to 41) done, main list finished: no client crash, no OutOfMemoryError, no hang in
  four launches (12, 12, 12, 4 lines). Judged: CQ-NAM-17, CQ-CSW-89 PASS; owner LOOK (text checks pass, shots open):
  CQ-CRP-71, CQ-CSW-248, -249, CQ-DYE-31, CQ-GT-10, CQ-INT-36, -38, CQ-NB-04, CQ-NP-14, CQ-TT-27, CQ-CSW-96, -99,
  CQ-FBB-15, CSW-71, -72, -74, -79, -90, -91.
- BF-FIX CSW-75 (cycle 1): the Felsic tooltip reads `[25% less cold below -25]`, as cold_sweat.md CSW-75 says per
  piece (CS-135); the row expected `[full set: body never colder than N]` -> regex `\[\d+% less cold below ...\]`;
  queued.
- BF-FIX CQ-CSW-97 (cycle 1, cause inferred, not proven): `held` read main empty after a `/give` of 4 sharp icicles
  -> one `item replace ... weapon.mainhand with frostbittenbackport:sharp_icicle 4`; queued. If the rerun holds the
  sharp icicle, the swap is the product finding of r1211w2b (cold_sweat.md CSW-97).
- 21:39 end launches started (`client_end.sh worldb dh afk cpt02 rerun`).
- 21:47 world_b launch (copy of the r1218r5 s00 world, seed 8675309, Distant Horizons dropped): CQ-ATM-02, -03, -04,
  -06, -07 owner LOOK (all text checks pass; `snowy_plains` at 4640 3808; shots in
  `test_captures/judgement/qrun_r1216g_atm_client_res/`). 21:47 Distant Horizons launch for CQ-BUG-02.
- 21:58 Distant Horizons launch: CQ-BUG-02 owner LOOK (deep ocean at 3000 3000 on the seed 8675309 copy, 8 minutes of
  far terrain, both text checks pass; shots south and north in `test_captures/judgement/qrun_r1216b_bugs_client_res/`).
  The Distant Horizons client (6 GB) lived. 21:58 afk launch.
- 22:01 afk launch (`afk.idleMinutes = 0`): CQ-AFK-01 owner LOOK (16 text checks pass). 22:04 CQ-CPT-02 own launch:
  the launch log says `Not downloading donor jar via_romana-2.2.3+1.20.1-forge.jar: -Dcreativeengineering.donorjars.nofetch=true`
  and `[creativepaths] no Via Romana 2.2.3 art: the donor jar is not usable` (copy in
  `perf/runs/r1218c/client_cpt02/donor_lines.txt`); no screen opened on the sign click; the chat line is the owner's
  look (shot `qrun_r1221a_client_res/CQ-CPT-02_chat.png`). The game's `upstream` link was restored after it.
- 22:09 rerun launch (cycle-1 fixes): CQ-CS-08, CSW-44, FBB-07b, FBB-10b, CSW-75: every text check passes now, shots
  for the owner. CQ-CSW-97 FAIL again: `item replace ... sharp_icicle 4` was refused ("can only stack up to 1"), hand
  empty. BF-FIX CQ-CSW-97 (cycle 2, proven from the log): count 1 (`r1211/csw_client.qb`), rerun 2 at 22:10, then the
  pair lines and the rejoin launches (`pairs.sh`).
- 22:13 rerun 2: CQ-CSW-97 text checks pass (held main `immersive_weathering:icicle` after the one Sharp Icicle):
  owner LOOK for the tooltip shot. 22:13 pair crwe (`r1211/client_pair.qb` CQ-CR-112, CQ-WE-38; group B server in the
  scratchpad, client `CE_PAIR_XMX=5G`). 22:17 resource alert: memory available 1.38 GB (server RSS 5.9 GB, client
  4.9 GB, swap 25 %): the running pair finishes; the next launch waits for both JVMs to exit (memory comes back
  with them).
- 22:21 pair crwe done: CQ-CR-112 PASS (19 checks), CQ-WE-38 owner LOOK (7 text checks pass, shots open). Memory
  back to 12.3 GB available with both JVMs gone before the next prep (orchestrator note: the 22:05 to 22:20 dip under
  1.5 GB came from the pair's server 5.8 GB plus client 4.9 GB RSS). 22:21 pair srm (`r1205/C3_pair.qb` CQ-SRM-04).
- 22:26 pair srm: CQ-SRM-04 FAIL from text (judged by the runner): the survival client walking +x stops at x 71065.7
  y 101 against the 5-layer snow strip (from x 71066) and never reaches the snowy poppy, the same stop as r1211w3b;
  no rubber-banding line. SRM-07 and SRM-24 say snow is waded (walk-through), so on this reading 5 layers block the
  client: product, side unproven; logged on `mod-integration #16`. Memory dipped to 1.0 GB available during the pair
  (server RSS 6.6 GB, client 4.7 GB), back to 6 GB at 22:26 when it ended.
- 22:29 rejoin launches (`r1215/rejoin.qb`): CQ-CMP-56a setup PASS; save copied, served again with
  `curios:compass=false`; CQ-CMP-56b, CQ-CS-19 owner LOOK (text checks pass; shots `qrun_b_res/`). 22:32 all JVMs down.
- 22:38 verdicts in 8.4; TODO write-back (`writeback.py --client`, a new mode: newest verdict per id, tier C closed
  where every client id passed: `tooltips #28`, `ui/tooltips #14`, `crops #65`, `#66`, `#69`, `names #17`); doc
  finding on `temperature #28` (CSW-44 doc), the ATM-06 gap on `temperature #168`; 21 UI looks added to
  user_checks.md; two gotchas (capture `upstream/` link and own-launch headers; pair memory). Client block done.
- 2026-12-18 23:14 runner E (r1219 server drives, section 10.3): `game_jvms.sh` empty; 11.8 GB memory available, swap
  23 %, load 3.2, 20.6 GB free, inotify limit 524288. `jarstamp.py pending`: 4 built, not installed (backportedPowerGrid,
  creativeAtmosphere, creativeCompat, creativeLoot, all built 22:45 from b88cb28f6; prep_srv.sh swaps them in as
  usual). Session role left to the orchestrator. RUNNER.md `Run: r1219qreh`. Rehearsal drive r1219qreh started (user
  unit `r1219qreh-drive`; `perf/runs/r1219/server_all.plan.rehearse.json`, 20 rows in 16 steps, driver estimate 99
  min), timer `scratch-check-r1219qreh --stall 5`, perf mark `r1219qreh` in r1213b.
- 23:57 r1219qreh finished, 16/16 steps (43 min); JVMs down; judged by runner E as the steps ended: PASS 16,
  BATCH-FAULT 4 (8.5.1). All seven r1219 build rows PASS (SQ-CFR-09, SQ-EFX-19 to -21, SQ-JO-01, SQ-MG-66, -67).
- BF-FIX SQ-FGD-22 (cycle 1): 64 pigs; the expected 31 to 50 ignored the Hearth and Harvest truffle litter
  (hearth_and_harvest.md J1, J2: 1 to 3 extra on top of Fungi Delight's 0 to 2) -> 40 to 80 (`r1205/S2_fungi_food.qb`);
  rerun in r1219q1.
- BF-FIX CSW-229 (cycle 1): the r1218 rewrite's shell check printed `ok=True` only into `CSW-229.shell.txt`; the expect
  reads the server log -> the shell says its line into the log (`[qshell]`, as CSW-225; `r1218/atmosphere.qb`); rerun
  in r1219q1. Its look (full set 50 vs cold_sweat.md 25) stays for the owner.
- BF-FIX SQ-PET-81 (cycle 1, cause from the cat's last position): the cat ended 25 blocks from its owner,
  CatItemPlayGoal.free() needs 10 -> glass ring 11 x 11 and a cat position read (`r1218/compat_build.qb`); rerun in
  r1219q2.
- SQ-MS-01 BATCH-FAULT, not simple (docs and code disagree, as r1210u): plain `/dumpall` skips `/dumpspawns` since
  2026-11-22; mob_spawns.md MS-02 says it runs. Dropped from `server_1.plan.rest.json` (60 rows). Doc finding logged.
- 23:59 `qrehearse.py --rest r1219qreh`: server_1 61 of 73 rows (60 after the SQ-MS-01 drop, 32 steps; the four
  build rows SQ-CFR-09, SQ-JO-01, SQ-MG-66, -67 were in server_1, not server_2), server_2 13 of 17 (3 steps). The
  rehearsal's rerun list went into the rest plans (copy `perf/runs/r1219/rerun_r1219qreh_folded.txt`). Prescreen of
  the server_1 rest plan: 0 likely.
- 2026-12-19 00:01 runner E: drive r1219q1 started (user unit `r1219q1-drive`; `server_1.plan.rest.json`, 60 rows in 38
  steps), timer `--stall 5`, perf mark `r1219q1`; 20 GB free after `qclean.py --old --apply` (0.9 GB). Judged by runner E
  step by step. 01:41 finished, 38/38 (1 h 40 min against a 5 h driver estimate); no stall or resource event; JVMs down.
- Product FAILs: SQ-SPFX-06 (`mod-updates #3`: 13 dict ids of loaded mods missing at boot, Every Compat's Handcrafted
  Botania set and `quark:soul_compass`), SQ-DA-01 (`dishes/ocean #1`: no prismarine shard from the guardian table).
- BF-FIX SQ-BRA-03 (cycle 1): the audit read the instance's 2026-12-05 dump -> the row runs `/dumpsurface` itself
  (`r1201d/rows/BRA.qb`). BF-FIX CSW-93 (r1219 cycle 1): zombie sun-burned with the roof off -> carved pumpkin head
  (`r1211/csw_new.qb`). BF-FIX SQ-MS-02 (cycle 1): test rule stacks on the pack's cow_plains -> 16 -> 32
  (`r1205/S1_spawns.qb`; doc note for MS-09 in the runner log). All three queued in `perf/runs/r1219q1/rerun.txt`.
- CSW-231 not simple: the ice shard and icicle hits are unproven (no damage line); melee count widened in
  `r1218/atmosphere.qb`; left for a rewrite.
- 01:47 drive r1219q2 started (user unit `r1219q2-drive`; `server_2.plan.rest.json`, 13 rows in 3 steps, about 44
  min), timer `--stall 5`, perf mark `r1219q2`; 17 GB free; RUNNER.md `Run: r1219q2`.
- 02:14 r1219q2 finished, 3/3 steps (32 min); JVMs down. PASS 12, BATCH-FAULT 2
  (8.5.3); SQ-PET-81 PASS (rehearsal fix held).
- BF-FIX SQ-FTH-43 (cycle 1): Atmosphere's `freezing` level effect on the far Scuttler at y 200 hit a reject of any
  effect -> reject the buff ids 5 and 10 only (`r1201d/rows/FTH.qb`). BF-FIX SQ-FTH-42 (cycle 1): the plan took the
  older copy in `r1201d/rows/FTH.qb` (open platform; a Snatcher walked out of the loaded chunks and kept its record) ->
  closed room of `r1217/run2_server.qb` ported; the rerun plan takes the r1217 copy (newest).
- 02:16 rerun drive r1219qr started (user unit `r1219qr-drive`; `perf/runs/r1219/rerun_r1219qr.plan.json`: SQ-BRA-03,
  SQ-FTH-43, SQ-MS-02, CSW-93, SQ-FTH-42; list `perf/runs/r1219/rerun_r1219qr.txt`), timer `--stall 5`, perf mark.
- 02:33 r1219qr finished, 5/5 (17 min): SQ-FTH-42, SQ-FTH-43, SQ-MS-02 PASS; SQ-BRA-03 FAIL (product,
  `gameplay/blockrunner #2`: 104 untiered walkable blocks, 101 of them Create: Vibrant Vaults); CSW-93 FAIL (product or
  doc, `temperature #78`: mob level effects one level short of the World level with the setup now sound). No third
  fix cycle on either.
- 02:35 worldgen drive r1219qw started (user unit `r1219qw-drive`; `worldgen_1.plan.json`, 8 rows in 5 steps, driver
  estimate 166 min), timer `--stall 5`, perf mark `r1219qw`; 15 GB free; RUNNER.md `Run: r1219qw`.
- 2026-12-19 03:08 (runner E) r1219qw done: PASS 5, OWNER 1 (FBB-39 client look), BATCH-FAULT 2. BF-FIX CSW-54 (csw.qb: frozen peaks
  surface capture matched pen 1's reply, pen 2 sat 85 blocks under the peak surface) and CSW-58 (csw.qb: the blaze is fire family,
  row rewritten to writeup CSW-58). SQ-TIE-01: census baseline (perf/wgp, 2026-12-02) predates the sky island tags; worth a
  re-baseline after the next worldgen change.
- 2026-12-19 03:09 (runner E) r1219qwr started (CSW-54, CSW-58; csw.qb section 6).
- 2026-12-19 03:15 (runner E) r1219qwr done: CSW-54 and CSW-58 PASS (first fix cycle each).
- 2026-12-19 03:15 (runner E) r1219ql started (long_1: SQ-EFB-09).
- 2026-12-19 03:38 (runner E) r1219ql done: SQ-EFB-09 OWNER (mechanical half passes; the C8 badlands reading is in 8.5.7).
  r1219 server drives finished; all runner E JVMs down; totals in 8.5.8.
- 2026-12-19 03:49 runner F: client block claimed (RUNNER.md Runner, Run and Phase lines; claim kept for the
  orchestrator at the end). Preflight: `game_jvms.sh` empty; 11 GB memory available, swap 20 %, load 0.4; 12.8 GB free.
  `qclean.py --old` dry run: 0 paths (every r1219 run dir is kept as the live run RUNNER.md names; the r1218 dirs are
  trimmed already), so no `--apply`; free space stays above the 10 GB threshold. `jarstamp.py pending`:
  backportedPowerGrid, creativeAtmosphere, creativeCompat, creativeLoot built 22:45 (b88cb28f6), not installed; the
  client gets those builds (copies in `perf/runs/r1219/client_jars/`, `--jar`) as the server drives had them;
  creativeCommon and creativeBrewing are installed r1219 builds (22:56), so gotcha r1220dc does not apply. 428 jars in
  `mods/`. Every line of `perf/runs/r1219/client_list.txt` lints 0 E except CQ-CC13-02 (dead `@@code` paths, plan
  staleness only) and the RPS line (E pair). Launch-note read (gotcha r1218c): planning faults of the list, moved out of
  the shared client: CQ-TSY-01 (pair batch), CQ-IP-64 (pair half of IP-64), CQ-RPS-02, -09, -14, -15 (isolated pair,
  RPS.qb @@text), CQ-RPI-94 (own launch with `fleetFootedFov = 0.5`, RP.qb row header), CQ-CCB-03 (own bare launch on
  Common + Compat without JEI, @modset cpp_chain compat). Main list `perf/runs/r1219/client/main_list.txt` (55 lines, 5
  launches); runner script `tools/scratch_query/batches/r1219/client_runs.sh` (main, rpi94, ccb03, ff, pairs, ov03, rps,
  rerun). No perf session, as runner D's client block.
- 2026-12-19 03:57 runner F: main list started 03:49 (`client_runs.sh SCRATCH main`: `client_chunks.py
  perf/runs/r1219/client/main_list.txt perf/runs/r1219/client/main --chunk 12 -- --xmx 6G --drop "DistantHorizons*"
  --jar` x4); watch `client_watch.sh` (owner thresholds, 5-minute hang rule). 03:57 launch 1 (lines 1 to 12) done:
  CQ-CFR-02, CQ-MG-52 (r1219 build rows), CQ-EF-06 PASS; CQ-AL-01 PASS from text (runner F); owner LOOK (text checks
  pass, shots open): SQ-AC-04, CQ-JW-03, CQ-CPP-01, CQ-BM-15, CQ-CB-01, CQ-CM-42, CQ-CS-07, CQ-FCB-07. Two batch faults.
- 2026-12-19 03:57 runner F: BF-FIX CQ-ATM-11 (cycle 1, proven from the log): `item replace ... cold_sweat:thermometer
  4` was refused ("can only stack up to 1"), hand empty, and the first `use` after the 7886-block teleport found no
  block at 10 ticks (the second, short look did hit the hut wall) -> count 1, wait 80 ticks and look again before the
  first use (`r1218a/client.qb`); queued in `perf/runs/r1219/client/rerun_list.txt`. The `/elementstemp` reads ran:
  outside World 2.7 freezing (-47.3) on the winter night, hut room 64.2 warm.
- 2026-12-19 03:57 runner F: BF-FIX CQ-DCM-01 (cycle 1): `screen jei_recipes:create:potion` timed out after 601 ticks
  (no recipe screen for the plain potion fluid); the row's pass names the JEI fluid list -> inventory screen and
  `jei_search "@create potion"` expecting `create:potion` (`r1201d/rows/DCM.qb`); queued.
- 2026-12-19 04:14 runner F: 04:03 launch 2 (lines 13 to 24) done: CQ-MB-12, CQ-PL-03, CQ-PT-01 PASS; owner LOOK (text
  checks pass, shots open): CQ-IP-62, CQ-JC-06, CQ-KT-29, CQ-MJ-01, CQ-MXS-04, CQ-PO-01, CQ-PRI-02, CQ-RB-01, CQ-RDB-01.
  04:14 launch 3 (lines 25 to 36) done: every row owner LOOK (text checks pass, shots open): CQ-RW-29, CQ-SB-09,
  CQ-STL-01, CQ-TD-06, CQ-TTP-02, CQ-CC13-02, -05, CQ-CMP-30 to -33, CQ-BP-01, CQ-CN-01, CQ-DRK-01, -03, CQ-EF-01,
  CQ-TI-01, CQ-ELB-01, -16, -07, -24. No crash, no resource or hang alert.
- 2026-12-19 04:25 runner F: 04:23 launch 4 (lines 37 to 48) done: CQ-TT-05, -07 PASS; owner LOOK (text checks pass,
  shots open): CQ-ELB-45, CQ-HH-204, -401, CQ-OAT-01, CQ-TSK-01, CQ-RPI-52, CQ-SPC-01, CQ-RW-23, CQ-TX-01, -03,
  CQ-UI-02, -03, CQ-GF31-01, -05, -06, CQ-IDS-02, -03, -04, -06, CQ-DRK-02, CQ-FDB-01, CQ-MRD-01, CQ-ABD-01, CQ-LCA-02
  to -05. CQ-TT-04 BATCH-FAULT, wrong launch (needs `paletteDemo = true`, its @commands; the shared client had false):
  own launch `tt04` added. CQ-LCA-01 BATCH-FAULT, not simple, as r1210c: the log builds 71 compartment textures, the row
  and creative_delight.md 40.1 say 68 (doc and code disagree; owner question). BF-FIX CQ-FO-61 (cycle 1): a chest left
  by an earlier row of the FO line at 0 101 1 took the `target` -> the row clears the cells above its floor
  (`r1201d/rows/FO.qb`); queued. 04:24 the wrapper shell of the main list was stopped (its script file had been edited
  under it; client_chunks.py, pid 507088, runs on); the own launches are chained after it from a copy
  (`perf/runs/r1219/client/client_runs.run.sh tt04 rpi94 ccb03 ff`).
- 2026-12-19 04:43 runner F: 04:42 launch 5 (lines 49 to 55) done, main list finished: five launches, no client crash,
  no OutOfMemoryError, no hang or resource alert. CQ-RPI-100, -105, -99, CQ-FDI-09, CQ-FF-09 PASS; CQ-IDS-06 PASS from
  text (runner F); the rest owner LOOK (text checks pass; shots open, or hand looks: CQ-FTH-32 to -63 sound and feel
  checks, CQ-GF31-01, -05, CQ-RW-23, CQ-SPC-01, CQ-UI-03). BF-FIX CM-10, CQ-FF-10 (cycle 1, from the dark pizza_placed
  shot and `use` finding no block): the first look is a 14000-block teleport and the rows waited 10 ticks -> 80 ticks
  (`r1208/client_tail.qb`). BF-FIX CQ-PS15-06 (cycle 1): the Salt Melt tooltip has an [ItemModelComponent] first, the
  name is line 1, padded (gotcha r1211w2b) -> `\d: *Salt Melt *$`. BF-FIX CQ-RPS-16 (cycle 1): `Unknown recipe:
  solapplepie:food_book` is in the driver's cmd result line, not a [CHAT] line -> expect on the cmd line. All four
  queued. 04:42 own launches started (tt04, rpi94, ccb03, ff).
- 2026-12-19 04:53 runner F: 04:45 tt04 own launch (`--config
  config/creativecommon-common.toml:tooltips:paletteDemo=true`): CQ-TT-04 PASS (Legendary and Light Purple lines read).
  04:48 rpi94 own launch (`--config config/solraspberrypie-client.toml:effects:fleetFootedFov=0.5`): CQ-RPI-94
  BATCH-FAULT, not simple, doc and code disagree: the row, creative_compat.md (wave 2 carve, Carry-over) and
  raspberry_pie.md 12.2 say Compat carries the value into creativecompat-common.toml; the code since the Atmosphere
  split is Creative Atmosphere's `MovedKeys.carryFleetFooted` into creativeatmosphere-common.toml, which returns when
  that file already has [fleet_footed] (the carried creativeelements-common.toml section gives it in this pack), and no
  code removes the key from Raspberry Pie's file. Doc finding and owner question. 04:49 ccb03 own bare launch (Common,
  Compat, Atmosphere, Serene Seasons, KubeJS, Rhino, Architectury, Devtools; 420 `--drop`s, `--bare`): the client boots
  and serves; CQ-CCB-03 FAIL (product): `creativeatmosphere:kubejs/clothing_tooltips.js#49` and
  `jei_hidden_technical.js#5` (jar `assets/creativeatmosphere/kubejs/`, the latter generated by
  tools/item_physics_audit.py) throw `ReferenceError: "JEIEvents" is not defined` without JEI, which Atmosphere's
  mods.toml marks optional; evidence `perf/runs/r1219/client/ccb03/evidence/jeievents_lines.txt`. The row's pattern also
  matched the harmless `Loaded script ... jei_order.js` lines: narrowed to errors (`r1201d/rows/CCB.qb`), not rerun (the
  JEIEvents lines still fail it).
- 2026-12-19 04:54 runner F: 04:53 ff launch (r1219ff, section 9.1 step 2; `perf/runs/r1219ff/client/`, same serve args
  as the main list): CQ-MG-20, CQ-CM-33, CQ-POT-02 owner LOOK (every text check passes; shots in
  `test_captures/judgement/qrun_r1219ff_client_res/`). 04:53 rerun launch of the cycle-1 fixes, then the pair lines
  (CQ-TSY-01, CQ-IP-64, r1219ff CQ-OV-03, the isolated Raspberry Pie pair) started (`client_runs.run2.sh rerun pairs
  ov03 rps`); each pair waits for the previous JVMs to exit and for 8 GB available memory, client `CE_PAIR_XMX=5G`.
- 2026-12-19 05:01 runner F: 04:59 rerun launch (cycle-1 fixes, `perf/runs/r1219/client/rerun/`): CQ-RPS-16 PASS;
  CQ-FO-61, CQ-PS15-06 text checks pass now, owner LOOK on shots. Still failing: CQ-ATM-11, CM-10, CQ-FF-10, CQ-DCM-01.
  BF-FIX CQ-ATM-11 (cycle 2, proven: the use hit the right stone face with result PASS): `{"slot": 1}` selects the empty
  hotbar.1 (the step is 0-based, as `r1215/curios.qb`) -> slot 0 plus a `held` expect. BF-FIX CM-10, CQ-FF-10 (cycle 2;
  the cycle-1 wait was not the cause: the rerun's pizza_placed shot has the pizza in the crosshair): the look eyes 102.6
  and 102.2 put the feet into the y 100 floor (top 101), and after `gamemode survival` the `use` found no block -> eye
  102.62 (gotcha r1211w3a). CQ-DCM-01 BATCH-FAULT, not simple (second fault after one fix): `jei_search "@create
  potion"` read n 0; whether the search counts fluids is unproven; left for a rewrite. 05:00 pair runner script bug (the
  pair result folder was not made before its prep log, and `qmodset.py build` got the spec as one word): fixed in
  `client_runs.sh`, no JVM had started. Rerun 2 (ATM-11, CM-10, FF-10), then the pairs, started from
  `client_runs.run3.sh`.
- 2026-12-19 05:09 runner F: 05:05 rerun 2 (cycle-2 fixes): CQ-ATM-11, CM-10, CQ-FF-10 every text check passes now,
  owner LOOK on shots (ATM-11 reads: outside Temp 2.7 on the winter night, hut 64.2, outside 33.2 after the campfire).
  05:05 pair tsy (CQ-TSY-01, own group A server pid 585983, client pid 590500 at `CE_PAIR_XMX=5G`). Orchestrator memory
  alert during it: available RAM fell to 623 MB (swap 4.2 of 16 GB); at 05:09 1.5 GB available, swap 5.4 GB. The running
  pair finishes; a guard (`tools/scratch_query/batches/r1219/memguard.sh`, log `perf/runs/r1219/client/memguard_tsy.log`) stops only the pair's
  client by pid if memory stays under 1 GB for 5 minutes with swap still climbing; `client_runs.sh` starts each later
  pair only with the previous JVMs gone and at least 8 GB available (above the 1.5 GB hold).
- 2026-12-19 05:19 runner F: 05:09 pair tsy done: CQ-TSY-01 owner LOOK (every text check passes, JER villager shot
  open). 05:13 pair ip64: CQ-IP-64 BATCH-FAULT, stale row: it expected a non-operator in creative to see no
  operator-only items; item_physics.md IP-64 and 8 History (2026-12-13, R51 Q6) say creative players see them anywhere,
  also on a dedicated server, and the run shows exactly that (server: `The player is not an operator`, all four listed
  in creative). BF-FIX cycle 1: the row follows the doc's order (non-operator survival hidden, creative shown, survival
  hidden, op shown, deop hidden; `r1211/w2b_rows.qb`, @reviewed 2026-12-19). 05:18 pair ov03 (r1219ff): CQ-OV-03 BF-FIX
  cycle 1: over the lit campfire the cookie bake ended before the client opened the menu (slot 0 empty, slot 6 baking
  sheet, slot 9 `minecraft:cookie x12` read later; menu, slot sync and output on the client work) -> campfire placed
  unlit, lit after the slot reads (`r1205/C2_oven_pair.qb`; OvenHeat counts a lit block only while lit). Both reruns
  queued as their own pairs after the Raspberry Pie pair (`pair_rerun_list.txt`). Memory during the pairs: 794 to 949 MB
  available for about a minute each, swap 3.8 to 4.2 GB and flat; the guard never fired.
- 2026-12-19 05:39 runner F: 05:28 rps pair (`qmodset.py build ... rps only` + Common, Devtools, KubeJS, Rhino,
  Architectury; the client drops every other jar, `extraWidth = "x"`): CQ-RPS-02 PASS from text (45 checks, 'Unknown
  recipe: solapplepie:food_book'); CQ-RPS-09, -14, -15 owner LOOK on shots. 05:33 ip64r: CQ-IP-64 PASS from text (46
  checks: survival non-operator none, creative all four, survival none, op all four, deop none). 05:38 ov03r (r1219ff):
  CQ-OV-03 text checks pass (client slot 0 cookie dough, 6 baking sheet, 9 `minecraft:cookie x12` after the bake), owner
  LOOK on the GUI and JEI Baking shots. 05:38 client block done, all runner F JVMs down; verdicts in 8.6; 74 UI looks
  added to user_checks.md ("Client block r1219"); TODO log lines in `perf/runs/r1219/runner_f_log.csv` (the orchestrator
  writes them); four gotchas (r1219c). Free disk 11 GB.
- 2026-12-19 05:45 runner F: 05:44 CQ-CCB-03 rerun after the fix (orchestrator: Creative Atmosphere's
  clothing_tooltips.js and the generated jei_hidden_technical.js wrap their JEIEvents calls in
  `Platform.isLoaded('jei')`, generator tools/item_physics_audit.py too; jar 1.0.0+32407b7b6 installed 05:43): own bare
  launch as before on the installed Atmosphere (md5 of the client copy matches `mods/`), Compat build by `--jar`, 420
  drops; game_jvms.sh empty before, 9.4 GB available, 11 GB free. PASS: both scripts load, the shell grep for JEIEvents,
  jei_order errors and NoClassDefFound is empty; the only ERROR line is "Failed to get filter section from pack kubejs"
  (the emptied bare kubejs pack). Client log `perf/runs/r1219/client/ccb03r/client_latest.log`. JVM down.

## 8. Final verdicts

### 8.0 Summary per plan (finish doc pass)

Newest verdict of every id in 8.1 to 8.4, grouped by the plan of its row in
[row_map.csv](../../tools/scratch_query/batches/r1218/row_map.csv) (an id shared by rows of two plans counts in both;
235 ids, one setup row CQ-CMP-56a has no map row). LOOK is an owner look (client shots, hand checks) with every text
check passed. Deferred ids (never run, 2 in the row map, plus ST-240, CSW-81 and CSW-93 deferred by the inotify limit
and rerun in r1218r3 or left at the 3-cycle cap) are not counted.

| Plan | PASS | FAIL | BATCH-FAULT | OWNER | LOOK |
|---|---|---|---|---|---|
| [plan_finish_off.md](../plan_finish_off.md) | 0 | 0 | 0 | 0 | 0 (no open S or C row in the map; D5 left open by the owner) |
| [plan_creative_atmosphere.md](../plan_creative_atmosphere.md) | 47 | 4 | 14 | 4 | 34 |
| [plan_creative_oxidation.md](../old_plans_need_execute/plan_creative_oxidation.md) | 3 | 0 | 0 | 0 | 16 |
| [plan_pet_overhaul.md](../plan_pet_overhaul.md) | 18 | 0 | 2 | 1 | 3 |
| [plan_curios_inventory.md](../plan_curios_inventory.md) | 0 | 0 | 0 | 0 | 12 |
| [plan_scratchpad_1214.md](../plan_scratchpad_1214.md) | 7 | 0 | 0 | 0 | 20 |
| [plan_bug_session_1216.md](../plan_bug_session_1216.md) | 2 | 0 | 3 | 0 | 3 |
| [plan_dated_fixes.md](../plan_dated_fixes.md) | 16 | 0 | 2 | 0 | 15 |
| [plan_scratch_fixes_1213.md](../plan_scratch_fixes_1213.md) | 1 | 0 | 2 | 0 | 0 |
| [plan_scratch_fixes_1210.md](../plan_scratch_fixes_1210.md) | 4 | 4 | 0 | 1 | 7 |

Product FAILs left open with logged evidence: CSW-87 (`temperature #74`), CSW-228 (`temperature #102`), SQ-NE-08
(`incubation-nests #1`), SQ-NE-01, SQ-FGD-20 (`fungi-delight-port #1`), CQ-SRM-04 (`mod-integration #16`), and the
rest of the FAIL rows in 8.1 to 8.4. Rows whose every tier passed were set Complete in the TODO table (14 rows, list in
the report of the finish doc pass; each has a log line "r1218 finish pass").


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

## 9. Queued after this run: food and farming never-run pass (owner, 2026-12-18)

Owner request 2026-12-18 15:25: queue `performance-and-server #41`
([plan_scratch_food_farming.md](../plan_scratch_food_farming.md)) at the end of this run's build and test steps. Second
pass of that plan under its rulings (never-run ids only, server first, client only if the server pass finishes, about
16 h budget). Starts after section 8's write-back and the r1218 finish commit; own drives `r1219ff*`.

### 9.1 Prepared plans

Prepared offline 2026-12-18 15:30 to 16:10 by a prep agent (nothing booted, built or installed; no r1218 batch file
edited). Scope per the plan: `qfamily` rows tagged `*/*/food` or `*/*/farming`, newest copy of each id, no result in
any run doc or verdict file (NEVER), minus r1218's server and client ids (overlap 0). Tools:
[scope.py](../../tools/scratch_query/batches/r1219ff/scope.py) ->
[lists.py](../../tools/scratch_query/batches/r1219ff/lists.py) (outputs in `perf/runs/r1219ff/`, copies beside the
scripts).

**The scope is much smaller than the plan expected: 17 ids, 4 of them runnable.** Of the 2055 live food and farming
rows, 1772 last read PASS, 164 LOOK, 47 BATCH-FAULT, 43 FAIL, 5 OWNER, 3 NOT-RUN, 4 OPEN, OTHER or INCONCLUSIVE, 17 NEVER; all but NEVER stay out under
the never-run ruling (owner, 2026-12-09). The 152 old-format server ids deferred on 2026-12-09 are all `@superseded`
since 2026-12-11 (row rewrite passes `generators-and-tests #63`, `#64`), and every live row they point to has a result.
The 2026-12-09 client rows it did not reach have results now, except CQ-OV-03 and the 3 r1101 rows below.

| List | Ids | File |
|---|---|---|
| server | 0 | [ids_server.txt](../../tools/scratch_query/batches/r1219ff/ids_server.txt) |
| client | 4 (3 capture, 1 pair) | [ids_client.txt](../../tools/scratch_query/batches/r1219ff/ids_client.txt) |
| owner | 0 | [ids_owner.txt](../../tools/scratch_query/batches/r1219ff/ids_owner.txt) |
| deferred | 13 | [ids_deferred.txt](../../tools/scratch_query/batches/r1219ff/ids_deferred.txt) |

Batch work: CQ-MG-20, CQ-CM-33 and CQ-POT-02 lived only in the old-format `r1101/c1_client.qb` as "hand:" looks with
no steps and r1101 world targets; they are rewritten with capture-driver steps, same ids, in
[client.qb](../../tools/scratch_query/batches/r1219ff/client.qb) (JEI searches with reject and expect, a tooltip mod-name
read, five botanist workbenches read by `cdevtest be` before and after F3+T, shots for the looks; values from
item_merges.md 2.1, storage_delight.md STD-01 and flower_pots.md 3.1 and POT-08). CQ-OV-03
(`r1205/C2_oven_pair.qb`): stale W cleared after reading the 2026-12-10 oven.md diff (pie counts only; cookies and
slots unchanged, `@reviewed 2026-12-18`), `@group` names the pair (lint W `pair`).

| Step | Run | Lines | Estimate |
|---|---|---|---|
| 0 | preflight (B1): RUNNER.md claim, `check_all.py --fast`, `game_jvms.sh`, `df -h /`, `jarstamp.py pending` | - | 0.3 h |
| 1 | server drive: none (no runnable server id); no rehearsal plan (`qrehearse.py` takes a server plan) | 0 | 0 |
| 2 | `client_chunks.py perf/runs/r1219ff/client_list.txt RES -- --xmx 6G` (one capture launch; CQ-POT-02 last and alone: F3+T) | 2 lines, 3 rows | 0.3 h |
| 3 | `qrun.py pair OUT GAME tools/scratch_query/batches/r1205/C2_oven_pair.qb RES --rows CQ-OV-03` (own server plus client) | 1 line, 1 row | 0.3 h |
| 4 | judge, write back (B4 to B6) | - | 0.3 h |

Total about 1.2 h of the 16 h budget. The 2026-12-09 client lessons are covered by tooling added since: every
`qrun.py` client row starts with a `respawn` step (`generators-and-tests #58`), `client_chunks.py` runs the r1210c reset
batch before each line, and `run_captures.py serve` copies a fresh `flat_creative` world on every launch (the damaged
capture world is gone). None of the 4 rows goes to survival or can kill the player.

Pre-screen and lint (outputs `perf/runs/r1219ff/prescreen_client.txt`, `prescreen_pair.txt`): 0 likely, 0 risk, 0 stale;
`qrun.py lint` of both touched batch files 0 E, 0 W; `qrun.py dry`: client.qb 3 rows, 0.9 min of commands.

Deferred (reasons in ids_deferred.txt): SQ-HH-1542 to -1545, -1547 to -1549, -1551, -1552, -1554, -1557, retired
2026-11-14 (H&H tilled end stone and hops lattice removed; superseded by SQ-HH-1546, -1546b, -1546c and SQ-HOP-07 to
-11): their live copies in `r1201d/rows/HH.qb` have `## ID (retired ...)` headers with no ` | `, so `qfamily` keys them
apart and the stale raw copies in `r1111/hh_gear_raw.qb` count as newest. HH.qb is an r1218 batch file, so the header
fix waits: [deferred_fixes.md](../../perf/runs/r1219ff/deferred_fixes.md). SQ-PO-05 and CSW-53 are `@draft` rows that
need a new probe or devtools verb (a tool change, not simple under run default 11); CSW-53's file is also r1218's.

## 10. Queued after this run: 1.4.0 bugfixes and stale tests (owner, 2026-12-18)

Owner request 2026-12-18, folded in by the r1218 orchestrator: (A) 1.4.0 bug rows an agent can build without the owner,
(B) scratch tests that should run again (stale or never passed), (E) batch rows rewritten to the current jars and docs.
Prepared offline 2026-12-18 by a prep agent (nothing built or booted, nothing committed). Files: `perf/runs/r1219/`;
tools [scope.py](../../tools/scratch_query/batches/r1219/scope.py) -> [lists.py](../../tools/scratch_query/batches/r1219/lists.py)
-> `qrerun.py perf/runs/r1219/ids_server.txt --out perf/runs/r1219/server_all.plan.json` ->
[mkplan.py](../../tools/scratch_query/batches/r1219/mkplan.py) -> `qrehearse.py perf/runs/r1219/server_all.plan.json`
(rerun all four after a build or a row fix; `qlatest.py r1219 --since 2026-11-01` and `qlatest.py r1219/l1201 --since
2026-12-01` first: scope.py reads their `@code` change days). Drive names start `r1219q`: `r1219a` to `r1219f` are
taken by 2026-12-17 runs and `r1219ff` by section 9.

### 10.1 Build list (A)

Rule: `version` 1.4.0, status Bug, Planned or In Progress, `decisions` settled, details and log naming a clear, local
fix with no owner pick, look, art or approval. Plan rule (narrowest reading of the brief): rows whose `plan` is any plan
on the TODO notes page (every subsection under "Open plans, dont touch", so the To do plans too) or an r1218 plan are
out, as are the r1218 touched rows. 232 rows checked; 7 taken, 225 out:
[build_rows.csv](../../perf/runs/r1219/build_rows.csv), [build_excluded.csv](../../perf/runs/r1219/build_excluded.csv)
(food and farming plan 128, Pinned 34, read and left out 41, 1.3.1 plan 10, r1218 touched 6, Raspberry Pie plan 4,
publish readiness 1, finish-off plan 1).

| Code owner | Rows | Effort |
|---|---|---|
| Creative Brewing (Vinery member, Java) | `alcohol/vineryport #26` (planting page sized from its text) | S |
| Creative Common (+ Brewing `potions.js`) | `potions/potions #8` (ruled parts only), `gameplay/misc #2` (signal smoke from the rain-proof fuel tag, fuel block tooltip) | M, M |
| KubeJS pack scripts | `jei/jei-ordering #8` (knives by dimension), `ui/effects #1` (11 effect descriptions) | S, S |
| KubeJS pack scripts | `merges/materials #1` (Design n' Decor sheet merged into the cardboard), `merges/materials #2` (rope renames, tooltips, recipe) | M, M |

### 10.2 Test lists (B)

Rule: Testing rows with `version` 1.4.0+ (any plan: the brief's B names no plan exclusion) plus the rows r1218 built,
with an open S or C tier (1131 rows). Per test id: taken when never run, newest verdict not PASS, or the newest PASS is
older than the row's newest code-change log entry (verdict lines in the log are not changes) or the newest commit of
the row's own narrow `@code` mapping. FAIL and LOOK are taken only when code changed after them (else deferred: a rerun
would repeat them); BATCH-FAULT only when fixed since (qlatest `bf_fixed`, or [fixed.txt](../../perf/runs/r1219/fixed.txt)).
Left out: ids r1218 runs (its lists, plans and rerun lists), never-run food and farming ids (section 9), current PASSes.
Order: rows r1218 built, not passed, never run, then stale by age. Reasons per id: [why.csv](../../perf/runs/r1219/why.csv).

| List | Ids | Estimate |
|---|---|---|
| [ids_server.txt](../../perf/runs/r1219/ids_server.txt) | 80 (71 stale, 4 HARNESS, 2 FAIL with a later change, 2 never run, 1 fixed batch fault) | 4.3 h with boots |
| [ids_client.txt](../../perf/runs/r1219/ids_client.txt), [client_list.txt](../../perf/runs/r1219/client_list.txt) | 136 (130 never run) in 56 lines, no pair lines | 4.0 h (cap) |
| [ids_owner.txt](../../perf/runs/r1219/ids_owner.txt) | 224: 194 writeup tests with no batch row that read as a look, 17 client ids with no row, 12 `@owner` rows, 1 OWNER verdict | owner |
| [ids_deferred.txt](../../perf/runs/r1219/ids_deferred.txt) | 272: 247 open writeup tests with no batch row (a server row must be written), 9 open LOOKs with no change since (judge the old log), 8 drafts, 6 unfixed batch faults, 2 FAILs with no change since | - |
| [ids_cut.txt](../../perf/runs/r1219/ids_cut.txt) | 34 client ids past the 4 h cap (never run); the server list is under its 8 h cap | next pass |

### 10.3 Plans (C)

Steps cheapest first, one per file, section and world group; 4 min a boot plus each row's median time
([steps.csv](../../perf/runs/r1219/steps.csv)).

| Step | Drive or list | Rows | Estimate |
|---|---|---|---|
| 1 | `qrun.py drive start r1219qreh --plan-json perf/runs/r1219/server_all.plan.rehearse.json` (SQ-FTH-37, SQ-QN-02, SQ-SY-21, SQ-MS-01, SQ-FGD-22, SQ-IP-49) | 6 in 6 steps | 0.5 h |
| 2 | judge, fix, `qrehearse.py perf/runs/r1219/server_1.plan.json --rest r1219qreh` | - | 0.2 h |
| 3 | `r1219q1`: `server_1.plan.rest.json` | 73 in 38 steps | 3.6 h |
| 4 | `r1219qw`: `worldgen_1.plan.json` (SQ-SPFX-07, CSW-57, -58, -234, CR-119, SQ-TIE-01) | 6 in 4 steps | 0.5 h |
| 5 | `r1219ql`: `long_1.plan.json` (SQ-EFB-09) | 1 in 1 step | 0.4 h |
| 6 | `client_chunks.py perf/runs/r1219/client_list.txt RES --chunk 12 -- --xmx 6G --drop "DistantHorizons*"` | 136 in 56 lines | 4.0 h |

Total about 9.2 h of machine time. Pre-screen (`qprescreen.py --plan-json`, outputs `perf/runs/r1219/prescreen_*.txt`):
5 likely findings on 4 rows, all fixed (SQ-PST-08, SQ-PST-11, SQ-RPI-92 dead `@code` paths after the Atmosphere
move; SQ-QN-02 leaned on SQ-QN-01's bot and the zqn probe was never copied); now 0 likely, 17 risk, 39 stale, all
stale ones in r1218 files. Deferred to [deferred_fixes.md](../../perf/runs/r1219/deferred_fixes.md): those 39 stale
rows, SQ-CMP-40's `creativecompat-1.0.0.jar` shell (r1218 file) and 6 unfixed batch faults.

### 10.4 Rewritten rows (E)

[rewritten_rows.csv](../../perf/runs/r1219/rewritten_rows.csv) (id, file, action, why). Scope: the newest copy of the
rows in the r1219 lists, in batch files not held by r1218 (`perf/runs/r1219/r1218_files.txt`), the food and farming
pass (`food_pass_files.txt`) or another session's uncommitted edits (BBQ2, CDJ, FGD, HCS).

- Old versions: no row in those files pins an old jar in a check or a jar step (the old names left are `@@text` history
  or deliberate old-jar boots such as SQ-RPS's loose Apple Pie jar); 1 deferred (SQ-CMP-40).
- Stale rows: 30 marked `@reviewed 2026-12-18`, each with a comment naming the source change (doc archive and process
  edits, the Atmosphere rename, unrelated sections); 1 rewritten (SQ-QN-02: own bot, probe copied in `@@prep`). None
  needed a product log: no doc and code disagreement found (SQ-CGE-17: the writeup calls the dimension limit history in
  the pack, Common's mixin is unchanged and the row's set has no Atmosphere).
- Lint fixes in the same files (`qrun.py lint`: 0 E in every touched file): moved paths in `@code` (PSU, RP, SMK, BRA,
  RFX, C2_blockrunner), `## ID | (note)` headers (SQ-PSW-02 to -05), `@absent` for the renamed crop season tag
  (SQ-PST-02, -07).
- 39 stale rows deferred because r1218 holds their files (FTH 20, CMP 4, csw 4, csw_new 3, snow 2, OR1120 2, CBO, CEQ,
  S2_fungi_food, r1212fbb 1 each).

### 8.2 Server_2, long and reruns (r1218s2, r1218L, r1218r2; runner B)

Newest verdict of each row across the three drives (`qrun.py table`). Deferred by the inotify limit (run notes 15:47):
ST-240 (fixed, rerun pending in r1218r3), CSW-81 and CSW-93 (cycle 3 fixes, rerun pending). SQ-EFB-03 and SQ-EFB-04:
log halves pass, side views are owner looks (client). CMP-55: client half is the owner's hand check.

| ID | Result | Evidence |
|---|---|---|
| MT-66 | PASS | 6 checks passed |
| SQ-FTH-35 | PASS | 16 checks passed |
| SQ-SRM-05 | PASS | snow readback layers=1 after 60 s; moss fill replies: pad 1 = 1 (center only), pad 2 = 81 (>=3) |
| CMP-55 | OWNER | server half PASS: stray bare (empty hand/armor, CreativeCompatBare:1b, PersistenceRequired:1b) before and after restart, no NPE/SynchedEntityData trace; client half is the hand check CMP-55 in user_checks.md |
| SQ-PET-60 | PASS | 9 checks passed |
| SQ-PET-61 | PASS | 8 checks passed |
| PF-43 | BATCH-FAULT | CRASH: server crash file(s): crash-reports/crash-2026-12-18_12.04.00-fml.txt (evidence crash/PF-43); reclassified from CRASH: judge 2026-12-18: environment, not product. (1) the row's edit step copies the stale r1211w2 snapshot jars (perf/runs/r1211w2/jars, incl. creativecalendar-1.0.0.jar) over mods/; creativeatmosphere's mods.toml refuses any creativecalendar (versionRange [0,0.0.1)) -> FML 'Mod creativeatmosphere only supports creativecalendar 0 or above, and below 0.0.1' at load, no exception from our code. (2) boot 1 is not 'old jars': the installed Common 1.3.0 already has the cut, cdevtest state 232 0 90 = minecraft:air, inv reads 'no block entity', the four inv captures never set. Not simple: needs a fresh old-Common jar set without calendar and the 613 / 30000 expectations re-derived (rewrite pass); capture RCF: no line matches /verb=inv via=\S+ slots=\d+ filled=(\d+)/; capture RDF: no line matches /verb=inv via=\S+ slots=\d+ filled=(\d+)/; capture DCF: no line matches /verb=inv via=\S+ slots=\d+ filled=(\d+)/; capture BDF: no line matches /verb=inv via=\S+ slots=\d+ filled=(\d+)/; capture RCF, RDF, DCF, BDF unset (its row was skipped or failed); no 'Done (' within 900 s after the restart (srv/logs/latest.log) |
| SQ-PET-50 | PASS | 9 checks passed |
| SQ-PET-51 | PASS | 6 checks passed |
| SQ-NE-01 | FAIL | no line matches /verb=entities n=1 by_type=alexsmobs:emu:1\b/; no line matches /verb=waituntil .*end=ok/; count /verb=entities n=1 by_type=alexsmobs:emu:1\b/ = 0, wanted == 2; no line matches /verb=use .*alexsmobs:emu_egg/; emu summoned 12:09:38 (Summoned new Emu, PersistenceRequired) and gone by the 12:09:41 read (n=0), no death/damage line; no egg nest in 12000 ticks; break drops oak bark (NE-08 half fine). Same as r1209ff; cause unproven, treated as product |
| SQ-PET-40 | PASS | 5 checks passed |
| SQ-PET-44 | PASS | 16 probes: lying mean slsit 4.06, slstand 3.88, slaway 3.69 of 8 (3 to 5); slwild 0 of 4 in all 16 |
| VBV-06 | PASS | 7 checks passed |
| BR-99 | PASS | movement_speed attribute b99b 0.100078 vs b99a 0.105 = 0.953 (blockrunner.md 0.95x for 2 layers); walk ratios 0.901 / 0.405 / 0.315 within 0.06 of 0.953 / 0.406 / 0.3125 (checks passed); the dump prints only Base and value, no modifier list, so the 0.901 vs 0.953 gap (-0.052, in tolerance) is not explained by a modifier |
| SRM-05 | PASS | 12 checks passed |
| CR-112 | PASS | 13 checks passed |
| CR-117 | PASS | 24 checks passed |
| CR-118 | PASS | 15 checks passed |
| WE-37 | PASS | 14 checks passed |
| SQ-RSP-21 | FAIL | timeout 120 s waiting for /\brs7 (wasn't careful .*whilst fighting/death\.attack\.farmersrespite\.witherRoots\.player)/; judge 2026-12-18 cycle 2: product FAIL (drinks #23). rs6 passed ('rs6 wasn't careful whie gardening', jar typo whie). rs7 after evoker fangs (indirectMagic attacker=evoker) never got witherRoots.player: died 12:42:29 'rs7 withered away' (damage-tags msgId=wither amount=20, no farmersrespite.witherRoots line), generic Wither effect source; waitlog 120 s timed out. |
| SQ-PET-79 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-18 cycle 2: not simple. improved_cat summons (Summoned new ipga/ipgb) are gone within 7 s (data merge/pbot interact: No entity was found; waitcount type=improved_cat seen=0), same with vanilla cat in cycle 1. Cats with the same NBT survive at x 44000 (r1216p/whiskers.qb, SQ-PET-50) and 52010 (S4_drafts); this row/SQ-PET-81 use x 153020/153220. Suspected far coordinates or pen; cause unproven, so no fix. Next: move both rows to a proven cat area (x 44100 / 52100), add Tags and select by tag, add a read of @e[type=cozys-improved-cats:improved_cat] count right after the summon.; no line matches /verb=waitcount .*end=ok/; /(\[cdevtest\] .*(done=0/error=)/Unknown (item/block/block type)/Incorrect argument for command/Unknown or incomplete command/That position is not loaded)/ matched: [18Dec2026 12:46:13.295] [Server thread/INFO] [com.SaintAlfonzo.cdevperfbot.BotTestVerbs/]: [cdevtest] verb=pbot.interact bot=ipg79 error="CommandSyntaxException: No entity was found" |
| SQ-PET-81 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-18 cycle 2: not simple. ipt8 summoned at 153221.5 (Summoned new ipt8) but '@e[name=ipt8]' found nothing 6 s later, same vanishing cat as SQ-PET-79; poppy never moved (waitcount end=timeout seen=1 is the cat-absent result, expect wanted end=ok), diamond/iron/book kept. Suspected far coordinates; unproven. See SQ-PET-79 cause.; no line matches /verb=waitcount .*end=ok/ |
| CSW-11 | PASS | Body 1.6 freezing -> refused=OTHER_PROBLEM; Body 24.1 cold -> sleeping=true refused=no; wake follows; time skip not driven (woken 0.5 s later), look text corrected |
| CSW-17 | PASS | 9 checks passed |
| CSW-21 | PASS | counts 34,34,0,0 match CS-197 (winter snow all heights, mid spring bare at y260 and y300 below y320); spring readouts 11.3 and 10.0 cold |
| CSW-26 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-18: husks given warm/hot/burning/chilly/cold/freezing via /effect lose it again: MobTemperature.levelEffect (CS-211, mobs act at their scale level) removes level effects not matching the husk's felt level on its next reading; attribute get prints nothing, all four hits lose the same health 5.3136. Needs a rewrite (immune mob type or mobs.enabled off before boot), not simple; no line matches /for entity c26wa is 0\.05/; no line matches /for entity c26ho is 0\.1/; no line matches /for entity c26bu is 0\.6/; open look 1: CSW-26: the four Health lines (plain, chilly, cold, freezing): losses in the ratio 1 : 0.95 : 0.90 : 0.40 |
| CSW-27 | PASS | 9 checks passed |
| CSW-73 | PASS | cold b-a 11.25 (21.25 vs 10.0); hot b=a 67.05, d=e=50.0: plastic cooling stops at comfortable middle (CS-165), e 50.0 |
| CSW-78 | PASS | creative effects=-; survival read at once cold; after35 cold with body freezing 4.6 (cold or freezing allowed) |
| CSW-81 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-18 cycle 2: count == 3 also matched the five fluctuation reads at y70 (3 + 5 = 8); fluctuation reads moved to x 18601 in csw_new.qb, rerun; count /World \d+\.\d comfortable \/ .* at 18599 (50/70/120) 17007/ = 8, wanted == 3; open look 1: CSW-81: the last five World values (fluctuation on) differ from 47.0 and from each other by up to about 2 |
| CSW-85 | FAIL | no line matches /c85d discovered the floor was lava/; open look 1: CSW-85: c85 health below 20 |
| CSW-86 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-18: players a 95, b 82.5, c 67.5, d 82.5 in range; cod gone at 40 ticks too: gotchas.md prep_srv servers run spawn-animals=false and discard every WaterAnimal on the next tick (No entity was found). Needs its own section with @@prep spawn-animals=true (not a simple in-row fix); runner decides; no line matches /c86cod has the following entity data: .*creativeatmosphere:(burning/hot)/; open look 1: CSW-86: a >= 90, b 75 to 90, c 60 to 75, d 75 to 90 |
| CSW-88 | PASS | wetness c88 0.990, c88b 0.986, both above 0; freezing only on c88 |
| CSW-92 | PASS | c92s Health 16.0 then 14.0 10 s apart at the burning step; hot at comfortable, burning at 82.5 on all three |
| CSW-93 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-18 cycle 2: sealed pen is a room: World 21.9 at set 5.0 (room +16.9) and 78.1 at 95 (room -16.9), so mobs felt one level less extreme; setup, not product. Added one missing wall block (setblock 18977 64 17004 air, cold_sweat.md CSW-67) to csw_new.qb, rerun; no line matches /c93z has the following entity data: .*creativeatmosphere:freezing"/; no line matches /c93z has the following entity data: .*creativeatmosphere:burning"/; no line matches /c93c has the following entity data: .*creativeatmosphere:cold"/; open look 1: CSW-93: the two c93z Health values at freezing 10 s apart differ by about 2 |
| SQ-ATM-70 | PASS | 7 checks passed |
| SQ-PET-20 | PASS | 8 checks passed |
| SQ-PET-27 | PASS | 5 checks passed |
| SQ-PET-28 | PASS | 4 checks passed |
| SQ-PET-29 | PASS | 12 checks passed |
| SQ-PET-30 | PASS | 3 checks passed |
| SQ-PET-32 | PASS | 3 checks passed |
| EF-42 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-18 cycle 2: reads now early (pufferfish bot toxin 59 and 18 ticks, cave spider poison 127, zombie none) so the p42a, p42d and zombie halves pass; no hit proven for the bee (p42e only resistance in all 8 reads; bee never seen again), lionfish (p42b bot drowning in the 2-deep pool, air -14, health 15.3, no mob hit) or rattlesnake (p42c health 20); the MCA villager has no ActiveEffects 9 s after its puffed pufferfish (no hurt evidence, same in r1218reh). Mob AI or hit never confirmed, product Toxin.onMobPoison works for the pufferfish bot; not simple: needs Health/presence reads of the bee, lionfish, rattlesnake and villager, then a rerun or client check; no line matches /verb=player name=p42e effects=\S*minecraft:poison:/; no line matches /has the following entity data: \[.*"forge:id": "creativecommon:toxin"[^}]*Duration: (\d\d?/[12]\d\d/300)\b/; open look 1: EF-42: p42b (lionfish) and p42c (rattlesnake) reads show creativecommon:toxin:0 with up to 300 ticks and no minecraft:poison; no read with either = the mob never hit (AI), rerun or check in a client |
| CSW-237 | BATCH-FAULT | reclassified from HARNESS: judge 2026-12-18 cycle 2, not simple: locate biome terralith:mountain_steppe and terralith:skylands report 'Could not find a biome' from 0 100 0 (rare biomes, none in range), so MS/SK captures unset and 7+7 steps cascade; also (a) plains Mid Winter noon base reads 24.6 so expect 'base 24\.9,' is wrong (docs say never above 24.9), (b) saLW (savanna Late Winter, rain) counted snow 1 where expect says 0, cause unproven. All other 22 checks pass (plains, taiga, desert, badlands, savanna); capture MS: no line matches /The nearest terralith:mountain_steppe is at \[(-?\d+), (~/-?\d+), (-?\d+)\]/; placeholder MS1, MS3, MS1, MS3 unset (no capture in this batch, not in RES/vars.json); placeholder MS1, MS3 unset (no capture in this batch, not in RES/vars.json); timeout 60 s waiting for /\(terralith:mountain_steppe, \w+\) base .*surface y\d+/; capture MSY: no line matches /\S+ \(terralith:mountain_steppe, \w+\) base .*surface y(-?\d+)/; capture MSY, MSY unset (its row was skipped or failed); placeholder MS1, MS3, MS1, MS3 unset (no capture in this batch, not in RES/vars.json); capture MSY, MSY unset (its row was skipped or failed); placeholder MS1, MS3, MS1, MS3 unset (no capture in this batch, not in RES/vars.json); capture MSY unset (its row was skipped or failed); placeholder MS1, MS3 unset (no capture in this batch, not in RES/vars.json); timeout 30 s waiting for /\[starter-kit\] .* kit given to bms/; capture SK: no line matches /The nearest terralith:skylands is at \[(-?\d+), (~/-?\d+), (-?\d+)\]/; placeholder SK1, SK3, SK1, SK3 unset (no capture in this batch, not in RES/vars.json); placeholder SK1, SK3 unset (no capture in this batch, not in RES/vars.json); timeout 60 s waiting for /\(terralith:skylands, \w+\) base .*surface y\d+/; capture SKY: no line matches /\S+ \(terralith:skylands, \w+\) base .*surface y(-?\d+)/; capture SKY, SKY unset (its row was skipped or failed); placeholder SK1, SK3, SK1, SK3 unset (no capture in this batch, not in RES/vars.json); capture SKY, SKY unset (its row was skipped or failed); placeholder SK1, SK3, SK1, SK3 unset (no capture in this batch, not in RES/vars.json); capture SKY unset (its row was skipped or failed); placeholder SK1, SK3 unset (no capture in this batch, not in RES/vars.json); timeout 30 s waiting for /\[starter-kit\] .* kit given to bsk/; capture MSY, MSY unset (its row was skipped or failed); placeholder MS1, MS3, MS1, MS3 unset (no capture in this batch, not in RES/vars.json); capture MSY unset (its row was skipped or failed); placeholder MS1, MS3 unset (no capture in this batch, not in RES/vars.json); capture MSY unset (its row was skipped or failed); placeholder MS1, MS3 unset (no capture in this batch, not in RES/vars.json); capture MSY, MSY unset (its row was skipped or failed); placeholder MS1, MS3, MS1, MS3 unset (no capture in this batch, not in RES/vars.json); capture MSY unset (its row was skipped or failed); placeholder MS1, MS3 unset (no capture in this batch, not in RES/vars.json); capture MSY, MSY unset (its row was skipped or failed); placeholder MS1, MS3, MS1, MS3 unset (no capture in this batch, not in RES/vars.json); capture MSY unset (its row was skipped or failed); placeholder MS1, MS3 unset (no capture in this batch, not in RES/vars.json); capture MSY unset (its row was skipped or failed); placeholder MS1, MS3 unset (no capture in this batch, not in RES/vars.json); capture MSY, MSY unset (its row was skipped or failed); placeholder MS1, MS3, MS1, MS3 unset (no capture in this batch, not in RES/vars.json); capture MSY unset (its row was skipped or failed); placeholder MS1, MS3 unset (no capture in this batch, not in RES/vars.json); capture SKY, SKY unset (its row was skipped or failed); placeholder SK1, SK3, SK1, SK3 unset (no capture in this batch, not in RES/vars.json); capture SKY unset (its row was skipped or failed); placeholder SK1, SK3 unset (no capture in this batch, not in RES/vars.json); capture SKY unset (its row was skipped or failed); placeholder SK1, SK3 unset (no capture in this batch, not in RES/vars.json); capture SKY, SKY unset (its row was skipped or failed); placeholder SK1, SK3, SK1, SK3 unset (no capture in this batch, not in RES/vars.json); capture SKY unset (its row was skipped or failed); placeholder SK1, SK3 unset (no capture in this batch, not in RES/vars.json); capture SKY, SKY unset (its row was skipped or failed); placeholder SK1, SK3, SK1, SK3 unset (no capture in this batch, not in RES/vars.json); capture SKY unset (its row was skipped or failed); placeholder SK1, SK3 unset (no capture in this batch, not in RES/vars.json); capture SKY unset (its row was skipped or failed); placeholder SK1, SK3 unset (no capture in this batch, not in RES/vars.json); capture SKY, SKY unset (its row was skipped or failed); placeholder SK1, SK3, SK1, SK3 unset (no capture in this batch, not in RES/vars.json); capture SKY unset (its row was skipped or failed); placeholder SK1, SK3 unset (no capture in this batch, not in RES/vars.json); placeholder MS1, MS3, MS1, MS3 unset (no capture in this batch, not in RES/vars.json); placeholder SK1, SK3, SK1, SK3 unset (no capture in this batch, not in RES/vars.json); no line matches /\(minecraft:plains, mid_winter\) base 24\.9,/; no line matches /\] CSW237 msMSpnight tank \S+ snow [1-9]\d*$/; no line matches /\] CSW237 skMWnoon tank \S+ snow [1-9]\d*$/; no line matches /\] CSW237 msMSpnoon tank minecraft:water\S* snow 0$/; no line matches /\] CSW237 skMSpnight tank minecraft:water\S* snow 0$/; no line matches /\] CSW237 saLW tank minecraft:water\S* snow 0$/; open look 1: CSW-237: each `/elementstemp` after a check names the biome and sub-season asked for (a locate that landed on a neighbour biome's pad edge reads another biome) |
| CSW-238 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-18 cycle 2, not simple: ledges y40/y32/y20 count snow 0 (probe or product, held layers / placeSnowInBlockNaturally unproven); andesite /elementstemp at -384 40 320 prints 32.5 ': cave' (not ': depth'): the biome at y40 is a listed cave with 32.5, not andesite (locate gave y64, depth applies below y48), needs a y scan; troughs pass (y17 water, y10 empty); fungal 50.0 comfortable and caves n=18 pass; no line matches /\] CSW238 ledge y40 snow 1$/; no line matches /\] CSW238 ledge y32 snow 1$/; no line matches /World \S+ \w+ \/ .* at \S+ \S+ \S+: depth$/; open look 1: CSW-238: the andesite `/elementstemp` (after the andesite mark) is the `: depth` line and the fungal one the 50.0 line; both spots covered (not open to the sky) |
| CSW-225 | PASS | 5 checks passed |
| CSW-227 | PASS | 27 checks passed |
| CSW-228 | FAIL | product: sprout points drain 9.3 -> 0.8 over 15 s (seconds 13 -> 1) and a second sprout gives 11.8, but body never moves: N 93.3-95 (no fall), O15/O16 20.0 not about 30, Q 62-63.3 so the 67.5 cap is never reached; drift (3 s steps, perSecond 1) pulls back the 2 points a 3 s sprout step adds |
| CSW-230 | PASS | day 52.0/52.0/52.0 vs night 52.8/52.8 (10 pm, 11:30 pm); day 5 9 am base 47.7, a new pick; day 6 noon 51.5, day 8 noon 57.3, day 4 of Early Summer 67.5, Mid Winter 24.9 |
| CSW-231 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-18 cycle 2, not simple: (1) P stage sets 'time set midnight' so time -15 puts the six bots at 35 not 50 (PA0..PS0 35.0; snowball 32, ice ball 29 are -3 and -6 correct); ranges 47/44 unreachable; (2) icicle setblock without [vertical_direction=down,thickness=tip] reads air; (3) alexsmobs:ice_shard left p231c at 35 with no proof whether probe (summon Motion) or product; a second fault after one fix; no line matches /\] CSW231 PA1 p231a (46\.[5-9]/47\.[0-5])\d*d$/; no line matches /\] CSW231 PB1 p231b (43\.[5-9]/44\.[0-5])\d*d$/; no line matches /\] CSW231 PC1 p231c (43\.[5-9]/44\.[0-5])\d*d$/; no line matches /\] CSW231 PI1 p231i (43\.[5-9]/44\.[0-5])\d*d$/; count /p231m has the following entity data: (43\.[5-9]/44\.[0-5])\d*d/ = 0, wanted >= 1; /p231s has the following entity data: (?!(49\.[5-9]/50\.[0-5])\d*d)/ matched: [18Dec2026 15:06:50.985] [Server thread/INFO] [net.minecraft.server.MinecraftServer/]: p231s has the following entity data: 35.0d; FAIL: icicle state at y66 read air straight after setblock (default icicle state is vertical_direction up, unsupported), so no icicle hung; shield look otherwise met (p231s hit by a stray, health 16.9, body 35.0 held) |
| CSW-235 | PASS | elementstemp after each spider reads 45.0, 17.5, 82.0, 96.0, 99.0; control natspawn lists minecraft:spider (n=866), the cold run lists none (1 spider line in all) |
| ST-240 | BATCH-FAULT | reclassified from HARNESS: judge 2026-12-18: count shell ran right after the two r 400 squares, which held 1 castle ([122, 88], kept): 1 < 2 sample floor, not a product fault; whole log has 18 generation castles, 16 kept, 2 CANCELLED too wet (no air/mound cancel); fixed: count moved after the probe (ST.qb); shell exit 1: ST-240 castles 1 kept 1 [('122, 88', 'kept')]; PASS: log text: castle lines 18 (generation), 16 kept; cancels 2, both water (chunks 352,354: 511 over water, footprint 1723 water/208 ground; 513,490: 719 over water, 1463/472), 0 on air, 0 on mound; highest kept air 775 of 800 at 514,505 (192 mound of 400); in the two squares only [122,88] kept (0 air, 0 mound); probe 130,513 over6 0, air_max 0; one predicted-only line 401,536 cancelled air 1286/800 + mound 434/400 |
| SQ-EFB-03 | LOOK | open look 1: two kept mound starts (mound columns > 0 in their [earth-fill] line) from the side, client block or a spectator bot: an earth slope, no overhang, no stone pillar |
| SQ-EFB-04 | LOOK | open look 1: one camp and one ruin from the side: tents and plinths sit on the ground (judge list above: their over6 0) |
| SQ-EFB-05 | PASS | awk line: kept over 60:40: 0; kept 50:50 to 60:40: 0 (recorded count 0); no kept start over 60:40; probe basewater 0 (+40 excepted), waterbelow 0 (+27 excepted); gone: 5 CANCELLED, contradictions 0 |

Counts: PASS 36, BATCH-FAULT 12, FAIL 4, LOOK 2, OWNER 1

### 8.3 Reruns and worldgen (r1218r3, r1218r4, r1218w, r1218r5; runner C)

Newest verdict of each row across the four drives (`qrun.py table`). Worldgen r1218w: 21 rows, PASS 17, BATCH-FAULT 4 on
the first pass; reruns r1218r5 (CSW-54, CSW-98, CSW-242) gave CSW-98 and CSW-242 PASS. At the 3-cycle cap: CSW-93
(setup: the pen's roof term). Not simple, for a rewrite pass: CSW-22 (cave sampling, owner question), CSW-54 (cycle
2: no animal effects, cause unproven), FBB-39 (volume ratio does not measure the wall face). Product FAILs: none.
Owner looks left: FBB-39 client half, CSW-24 death reset (real client death), CSW-43 hover text (CQ-CSW-32b), CSW-98
drawn gear (user_checks.md). Doc findings: cold_sweat.md CSW-94 (30 vs 45 in code), CSW-98 (old gear design),
CSW-240 (300 cannot load; 256 is the maximum).

| ID | Result | Evidence |
|---|---|---|
| ST-240 | PASS | log text (server latest.log, generation lines): plains square (center -416,416 r400): 0 castles; highlands square (2128,1056 r400): 1 castle [122,88] kept (0 air, 0 mound, limit 400). World-wide 18 castle lines: 16 kept, 2 CANCELLED, both too wet (352,354: 511 over water, footprint 1723 water/208 ground; 513,490: 719 over water, 1463/472); cancels on air 0, on mound 0; max kept air 775 of 800 at 514,505 (192 mound). One predicted-only line 401,536 cancelled air 1286/800 + mound 434/400, not generated. Per-fit table: no air/mound cancel in highlands |
| CSW-81 | PASS | five fluctuation World values at x 18601 read 48.7, 46.4, 50.0, 49.6, 49.9: all differ from 47.0 (bar 46.4 vs 47.0 and each other) by up to about 3.6 below base 50, fluctuation present |
| CSW-93 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-18 cycle 3: the pen still has a stone roof, and the product's roof term pulls the read 7.5 toward comfortable (elementstemp: set 5.0 -> base 4.6, roof +7.5 -> World 12.1 cold, set 95 -> 94.6, roof -7.5 -> 87.1 hot), so the zombie never reached freezing or burning (hot step at 82.5 gave warm). Product consistent with doc. Rewrite: set the climate to about 0 and 100 (or leave the top open, no roof) so the read falls to freezing (<=10) and burning; cold_sweat.md CSW-93 thresholds; no line matches /c93z has the following entity data: .*creativeatmosphere:freezing"/; no line matches /c93z has the following entity data: .*creativeatmosphere:burning"/; no line matches /c93c has the following entity data: .*creativeatmosphere:cold"/; open look 1: CSW-93: the two c93z Health values at freezing 10 s apart differ by about 2 |
| SQ-EFB-00 | PASS | 1 check passed |
| CSW-29 | PASS | grace_left 71880 -> 67020 (4860 lower) -> 66900 after rejoin (not reset); temp_grace_seen 1b; freezing on, health 20; all expects passed |
| SQ-FTH-36 | PASS | cow cell: scp_6102 f36c and items beef:3 (chicken, feather too); player-killed villager at H1+9: no flesh mob within 14 of H1 (only f36z, f36h, f36v humanoids, f36k, f36c conversions); overworld cell only the Pincher (villager gone, no conversion) |
| CSW-54 | BATCH-FAULT | reclassified from FAIL: runner C 2026-12-18, cycle 2, not simple: (1) the cycle-1 fix's waitlog wanted 'underground below -?\d+' but the reply reads 'below y58' (timed out 60 s; the capture still set TS=74; regex fixed in csw.qb, no rerun); (2) unproven: no animal had any temperature effect after 200 + 1200 warped ticks, both at the snowy plains ground pen (y75) and at the frozen peaks pen that passed in cycle 1 (chicken, parrot, c54chick, c54wild, c54pet freezing there at 17:17); the server ran 9.4 tps in the 200-tick warp and 3 of the 7 acclimation writes 10 s after the summons said 'No entity was found'. Lag or the acclimation reset order, not proven; rewrite pass (wait for each summon by tag, read acclimation before the warps).; timeout 60 s waiting for /surface y-?\d+, underground below -?\d+/; no line matches /Chicken has the following entity data: \[.*"forge:id": "creativeatmosphere:chilly"/; no line matches /Parrot has the following entity data: \[.*"forge:id": "creativeatmosphere:freezing"/; no line matches /Parrot has the following entity data: .*temperature slowness/; no line matches /c54chick has the following entity data: \[.*"forge:id": "creativeatmosphere:freezing"/; no line matches /c54chick has the following entity data: (1[0-9]/[0-9])\.\d+f$/; no line matches /c54perm has the following entity data: \[.*"forge:id": "creativeatmosphere:freezing"/; no line matches /c54perm has the following entity data: (1[0-9]/[0-9])\.\d+f$/; no line matches /c54wild has the following entity data: \[.*"forge:id": "creativeatmosphere:freezing"/; no line matches /c54pet has the following entity data: \[.*"forge:id": "creativeatmosphere:freezing"/; no line matches /c54wild has the following entity data: (1[0-9]/[0-9])\.\d+f$/; open look 1: CSW-54: the entities nbt lines carry each mob's creativeatmosphere acclimation (ForgeData, 0 for the reset mobs) for the record |
| CSW-55 | PASS | ForgeData spawn_water: cod frozen_ocean, tropical fish warm_ocean; fish carries a freezing-side effect, cod none; all expects passed |
| CSW-82 | PASS | ages hist 1:35,2:21,3:9,4:2 (max 4, never above 6, no build-up to 12 or more); climate line cold (terralith:ice_marsh, mid_summer); season type=COLD; 5 min of warp had not settled the pad (mean 1.67), cap check holds |
| CSW-94 | PASS | all 13 villagers health=20 max=20; acclimation 2.5 (<=30); 8+ wear wardrobe desert clothes. Note: acclimation_max is 45 (villagerAcclimation default 45 in MobParams and config), writeup says 30: docs stale, owner question |
| CSW-98 | PASS | 10 checks passed |
| FBB-40 | PASS | surface dims 8.2-8.3 near-surface crystals per chunk, 99-100% chunks; snowy_plains 0; ice caves 1036 with supports packed_ice 6, snow_block 4, permafrost 2 (3 kinds >=3); frozen ocean n=44 on packed_ice 28, ice 16; no log/leaf/water |
| SQ-EFB-01 | PASS | verb done=1 starts=6 skipped=0 (not 0, spawn not ocean), full key line parsed, 77 earth-fill lines, efb_judge parsed 6 structures |
| SQ-EFB-11 | PASS | vslog pairs=5 flagged=0 (water/air logged vs probe water_max/over6 all 0/0 except one logged air 6 vs probe 0); 98 under start lines >=20; recount pass |
| SRM-40 | PASS | 17 checks passed |
| CSW-02 | PASS | 12 checks passed |
| CSW-22 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-18 cycle 1: sampling fault known (csw.qb @fails, deferred 2026-12-14): every y-60 column of the 5 plains samples is a Terralith cave biome (deep_caves/mantle_caves), so depth count at y-60 is 0; no lush_caves cell stored in the 5x5x3 grid (0 cells). Dripstone 31 cells read 32.5 cave OK; y32 and y-16 depth reads present. Needs owner-picked sampling method, not simple; shell exit 1: CSW-22 minecraft:lush_caves cells in sample 0 reading ('67.5', 'warm', 'cave') 0 others [] CSW-22 minecraft:dripstone_caves cells in sample 31 reading ('32.5', 'chilly', 'cave') 31 others []; count /World 8[4-8]\.\d \w+ \/ .* at \S+ -60 \S+: depth$/ = 0, wanted >= 1; open look 1: CSW-22: the cdevtest state biome at each depth read; a column whose biome there is not a listed cave reads `: depth` (plan 2.5) |
| CSW-24 | PASS | gametime 2945->3081 (136) with Body reads ~10 ticks inside each: 37.4->28.1 = 9.3 vs 1.56*~116/20=9.0; iron drift x0.60 (matches doc, no 0.80), leather x0.40, snow x2.34; death reset not checkable with bot (client row) |
| CSW-28 | PASS | 8 checks passed |
| CSW-43 | PASS | acclimation 6.18 after 3 days, 6.17 after death, 2.83 after 1 day in snow (closer to 0) |
| CSW-240 | PASS | runner C 2026-12-18 from text: census zztest:ice_caves 169 chunks packed_ice 160978, ice 4523, rare_ice 72 (0.043% of cave ice, small share), 57 of 72 beside packed ice (79%), y -40..-9; pond at probabilityOfRareIce=256: ice 244, rare 0. Writeup's 'as often as in other ice' (vs Rare Ice veins elsewhere) not measured |
| CSW-242 | PASS | runner C 2026-12-18 cycle 2, from text: both /elementstemp lines name terralith:rocky_mountains (early_spring, mid_winter; surface y179); snow layers settle in every season: mid_spring 109, mid_summer 105, mid_autumn 101, mid_winter 103 |
| CWG-17 | PASS | server half: 15 corpses, kit judge bad=0 (food 1-3, torches 2-6, worn tools, spruce logs/saplings, 1 waterskin); offhand 4 copper shield of 15 (0.27, no iron shield seen), 6 torch, 5 food; main-hand tool 12 of 15; open NBT: cold equipment plus 2 to 8 igloo items in about 2 of 3. Small sample; client-free |
| FBB-39 | BATCH-FAULT | reclassified from HARNESS: runner C 2026-12-18, cycle 1, not simple: the check 'packed ice more than permafrost' read 443702 vs 524647. The block-volume ratio does not measure the doc's 'walls mostly packed ice' (a face property: the 2-block shell lies outward, floor cover replaces packed ice), and loosening it to the observed ratio would follow the output, not the docs (run default 11). Rewrite: count air-adjacent wall faces by block. Cryosol 1040, rare ice 283, deep packed ice, control 0 and ores beside packed ice passed; by_depth 13+ only is the heightmap reference (harmless). Client half is the owner's look.; shell exit 1: FBB-39 packed_ice 443702 permafrost 524647 cryosol 1040 rare_ice 283 depth {'13+': 1002901}; open look 1: FBB-39 client half (owner, a client in a new world at `/locate biome terralith:cave/ice_caves`): dig into a wall -> packed ice 3 to 4 blocks, then permafrost to 5 or 6 blocks from the air, then stone; about one wall in five shows the permafrost; floors under 1 to 3 blocks of ice or snow block; cryosol on raised permafrost bumps; rare ice at Rare Ice's density (compare the rare ice count in rows/FBB-39.shell.txt with a plain ice biome) |

Counts: PASS 20, BATCH-FAULT 4

### 8.4 Client block (r1218c, r1218p; runner D)

Capture client (flat void world, Distant Horizons dropped, 6 GB, Common and Loot builds `1.3.0+d42141bea.2612180908`,
`1.0.0+782f5aa91` as on the server drives): CQ-SH-03b alone, then 40 list lines in four launches (12, 12, 12, 4),
then own launches (world_b copy of a seed 8675309 world; Distant Horizons kept for CQ-BUG-02; `afk.idleMinutes = 0`;
CQ-CPT-02 without donor and downloads), the rerun launches and the pair lines (own group A / B server plus client)
with the two rejoin launches. Results `perf/runs/r1218c/client*/`, `perf/runs/r1218c/pair/`,
`perf/runs/r1218c/rejoin/`; shots `test_captures/judgement/qrun_*` (one folder per batch stem, `qrun_crwe` for the
pair). No client crash, no OutOfMemoryError, no hang (one 5-minute alert was CQ-BUG-02's own `sleep 480`).

Counts (117 ids, newest verdict): PASS 10 (one is the setup row CQ-CMP-56a), owner LOOK 103 (every text check passes;
the shots or hand looks are the owner's), FAIL 1 (CQ-SRM-04, `mod-integration #16`), void 3 (CQ-FBB-35b, FBB-35,
FBB-36: wrong launch, deferred; recorded as BATCH-FAULT), CRASH 0. BF-FIX: CQ-CS-08, CSW-44, CSW-75, FBB-07b
(cycle 1), CQ-CSW-97 (cycle 2), FBB-10b (cycle 3, the last); all six pass their text checks after the fix. UI
looks without a user_checks.md line got one (section "Client block r1218c").

| ID | Result | Evidence |
|---|---|---|
| CQ-CEN-02 | LOOK | open look 1: shots: no purple-black anywhere; each face one tile of the sheet (taped top, flap bottom, handles on north and south, labels on east and west, as CQ-CMP-09); the WTHIT overlay on face_north_wthit names We... |
| CQ-CEQ-02 | LOOK | open look 1: skin in hand and hotbar; then wear and place it by hand and look (third person, placed block) |
| CQ-CMP-36 | LOOK | open look 1: can_filled: the cobblestone and the apples are in the can's slots; can_reopened: all 27 slots empty; the stick stack held on the cursor at close is back in the inventory (clear line), nothing on the groun... |
| CQ-CMP-37 | LOOK | open look 1: item_can_sneak: the mod's own filter screen (one item filter slot, whitelist button); ultimate, liquid and energy cans: their usual screens with and without sneak (the screen_info lines in the row log) |
| CQ-HH-101 | LOOK | open look 1: shots: every stack size shows 1 to 4 waffles and the syrup layer on every size; eating the syrup layer (2 hunger) stays a hand check |
| CQ-JT-01 | PASS | 5 checks passed |
| SQ-MIN-05 | PASS | 2 checks passed |
| CQ-OB-01 | LOOK | open look 1: the Farmer's Delight "Clears 1 Effect" line shows on both (READ tooltip_text lines; shot for the layout) |
| CQ-OB-03 | LOOK | open look 1: the harvest tooltip lists the hats of #hearthandharvest:farmers_hats, no Summer Hat |
| CQ-JC-02 | LOOK | open look 1: hand: JEI and creative tab show the five, not escargot or maple cookie |
| CQ-JC-03 | LOOK | open look 1: hand: the lone-cookie row's note reads "These don't mix: one kind per jar." |
| CQ-OXD-01 | LOOK | open look 1: each shot: rows from near to far are unaffected, exposed, weathered, oxidized; every block shows the matching copper tint on its copper faces, no purple-black |
| CQ-RE-01 | LOOK | open look 1: shots: spruce cauldron body, five fluid colors at full height, the empty one shows its inner floor; hotbar: seven distinct bucket sprites and the cauldron item |
| CQ-TTP-03 | LOOK | open look 1: plain: gray wrapped description, no blue or aqua, no Hold Shift line; with Shift: PNC's aqua text (the two shots); Pressure Gauge Module the same by hand |
| YMB-05 | LOOK | open look 1: judge the shots |
| YMB-09 | LOOK | open look 1: the shot of JEI's @yuushya list shows the primitives (cube, cylinder, circle, triangle, chibi, anatomy; 32 in all, yuushya_modelling.md 2.4); the READ jei_search n counts every Yuushya item, not only prim... |
| CQ-YMB-03 | PASS | 14 checks passed |
| YMB-14 | LOOK | open look 1: judge the shots |
| CQ-FX-03 | LOOK | open look 1: case_filled_quark_buttons: Quark's sort button and search bar beside the case grid (READ widgets lists them); sort, the sort keybind, search dimming, deposit / restock (FX-22), a stack clicked onto the ca... |
| CQ-OXD-05 | LOOK | open look 1: staged rows on the Waxing and Scraping, Lightning and Soap pages (copper_casing_uses); the variant ids from the jei_search first= list, then WTHIT per stage by hand (place each id); OXD-09 memory over 5 m... |
| CQ-CS-08 | LOOK | open look 1: each item prints one gold "Slot:" line (count them in the READ lines; two lines = FAIL); after the pipe use the hand is empty and the curios list shows it in face; Curios screen names and icons (Hands, Fa... |
| CQ-SH-03 | LOOK | open look 1: netherite_shield_recipes and netherite_sword_recipes: an Item Upgrading page with the diamond item, the Netherite Upgrade Smithing Template and a netherite ingot, no two-slot Smithing page; iron_shield_us... |
| CQ-YMB-09 | LOOK | open look 1: the stonecutter shows the cube_0 options (31, scroll to count) |
| CQ-JW-02 | LOOK | open look 1: jw04: Lightning Conversion, four copper rows and sand -> vitrified sand 40% fulgurite; jw11_ham: Knife and Machete Drops pig row as the pass says; jw11_grass: three Grass Drops rows |
| CQ-CSW-50 | LOOK | open look 1: CQ-CSW-50: sparkles in glass_dark_a or _b; glass_recipe 8 glass + 1 diamond grit |
| CSW-30 | LOOK | open look 1: CSW-30: hot_nether sway, cold_end shivering, comfortable none; no Cold Sweat gauges in any shot (owner) |
| CSW-31 | LOOK | open look 1: CSW-31: hud_comfortable none, hud_cold one icon, hud_two_icons face plus globe (owner) |
| CSW-32 | LOOK | open look 1: CSW-32: hover the temperature icon (left of the offhand slot) in hover_inventory_open: no hover coordinates are known for the icon yet, so the owner hovers it by hand; the row records the screen |
| CSW-33 | LOOK | open look 1: CSW-33: breath puffs (End) and sweat drips (Nether) visible in third person (owner) |
| CSW-35 | PASS | 4 checks passed |
| CSW-44 | LOOK | open look 1: CSW-44: jei_iron_boots shows the Cool clothing information page |
| CSW-51 | LOOK | open look 1: CSW-51: soul_fire_row: the soul fire points down, the rest normal (owner) |
| CSW-53b | LOOK | open look 1: CSW-53b: the five WTHIT shots read as the pass says (owner) |
| CMP-53 | LOOK | open look 1: CMP-53 owner: frozen_corpses shows the three looks lying; the stray shots lose leg frost, then arm frost; WTHIT names "Frozen Corpse" (a data edit may not resync the corpse look: if the frost stays, take... |
| FBB-01b | LOOK | open look 1: FBB-01b owner: frostbitten_front and frostbitten_back show the 26.4 frost texture with the outer layer on arms and legs; the baby has the 26.4 baby texture and no frost layer; WTHIT reads "Frostbitten"; s... |
| FBB-03b | LOOK | open look 1: FBB-03b owner: freezing_overlay shows the full frost overlay; freezing_inventory the 26.4 snowflake icon; jei_freezing the Potion of Frost forms (45 s and 1:30); the JEED text by hand |
| FBB-07b | LOOK | open look 1: FBB-07b owner: blocks_row shows the 26.4 textures; the WTHIT shots name Snow Bricks and Packed Ice Bricks; jei_* shots list the sets; place and break sounds by hand (26.4 packed ice sounds) |
| FBB-10b | LOOK | open look 1: FBB-10b owner: wthit_thin_1 and _2 read "Icicle", _3 and _5 "Thin Icicle"; thick columns (placed by hand with Immersive Weathering's icicle item, about half come out thick) read "Icicle" then "Thick Icicl... |
| CQ-HTD-04 | PASS | 12 checks passed |
| CQ-OXD-10 | LOOK | open look 1: each copper_casing shot: the four stages tint in order on every face; no missing texture; list any shot with a render fault |
| CQ-OXD-27 | LOOK | open look 1: each copper_door shot: the four stages tint in order on every face; no missing texture; list any shot with a render fault |
| CQ-OXD-36 | LOOK | open look 1: each copper_coinstack_block shot: the four stages tint in order on every face; no missing texture; list any shot with a render fault |
| CQ-OXD-44 | LOOK | open look 1: each items shot: four rows tint in order on every item; no missing texture |
| CQ-CSW-89 | PASS | 4 checks passed |
| CQ-CSW-96 | LOOK | open look 1: CQ-CSW-96: tooltip_apprentice_hat shows +2 Armor; jei_gold_hat_recipe is a smithing page; hats_on_stands shows the pointed hat in four colors (owner) |
| CQ-CSW-97 | LOOK | open look 1: CQ-CSW-97: tooltip_icicle shows 3.5 Attack Damage and 2 Attack Speed (owner) |
| CQ-CSW-99 | LOOK | open look 1: CQ-CSW-99: inventory_frost_effect says Frost; hud_freezing and inventory_freezing_level say Freezing (owner) |
| CQ-FBB-15 | LOOK | open look 1: CQ-FBB-15: parched_and_skeleton shows the wrapped 26.4 Parched; wthit_parched reads Parched with 8 hearts (owner) |
| CSW-71 | LOOK | open look 1: CSW-71: sewing_boots shows the pack menu on Cold Sweat's background with the insulated boots on the right (owner) |
| CSW-72 | LOOK | open look 1: CSW-72: inventory_after_close holds one pair of leather boots and 2 feather fluff, nothing doubled (owner) |
| CSW-74 | LOOK | open look 1: CSW-74: the five JEI shots against the pass text (owner) |
| CSW-75 | LOOK | open look 1: CSW-75: the three tooltip shots read in F with the degree sign (owner) |
| CSW-79 | LOOK | open look 1: CSW-79: hud_cold has no top-right effect icon; inventory_cold no Cold entry, the pack widget only (owner; the hover by hand) |
| CSW-90 | LOOK | open look 1: CSW-90: the five HUD shots against the pass text (owner) |
| CSW-91 | LOOK | open look 1: CSW-91: the nine gauge shots against the pass text (owner) |
| CQ-OXD-46 | LOOK | open look 1: the inventory shot: ingot, nugget and crushed raw copper in Create 6.0.10 art |
| CQ-OXD-47 | LOOK | open look 1: the JEI shot: one copper nugget, Create 6 art |
| CQ-OXD-51 | LOOK | open look 1: the three shots: rows boiler up, boiler north, boiler east, bolt, floodlight (two off, two on), catwalks (singles west, 3 x 3 floor east); columns unaffected, exposed, weathered, oxidized (west to east) |
| CQ-FBB-35b | BATCH-FAULT | reclassified from FAIL: runner D judge, 2026-12-18, wrong launch: row needs its own bare Frostbitten-only launch (L3 offline / L4 retry / L5 local jar per client.qb header), shared full-pack client logs no Frostbitten... |
| FBB-35 | BATCH-FAULT | reclassified from FAIL: runner D judge, 2026-12-18, wrong launch: row needs its own bare Frostbitten-only launch (L3 offline / L4 retry / L5 local jar per client.qb header), shared full-pack client logs no Frostbitten... |
| FBB-36 | BATCH-FAULT | reclassified from FAIL: runner D judge, 2026-12-18, wrong launch: row needs its own bare Frostbitten-only launch (L3 offline / L4 retry / L5 local jar per client.qb header), shared full-pack client logs no Frostbitten... |
| CQ-OXD-48 | LOOK | open look 1: items_inventory: ladder, bars (flat), valve handle, backtank, shingles, slab, stairs, tiles in Create 6.0.10 art; backtank_worn_front and _back: the worn backtank in Create 6.0.10 art and shape |
| CQ-OXD-49 | LOOK | open look 1: the four shots: rows 2x2x2 tank (z -10), tank with engine on its north face (z -2), open door (z 5); columns unaffected, exposed, weathered, oxidized (west to east); whistles small, medium, large with ext... |
| CQ-OXD-50 | LOOK | open look 1: the shots: rows 3x3 catwalk (z -10), sheet metal stack (z -3), open locked door (z 4); columns unaffected, exposed, weathered, oxidized (west to east); clean_doors: copper door closed and open, trapdoor c... |
| CQ-FO-76 | LOOK | open look 1: CQ-FO-76: last_*: hotbar slots 6 to 8 (A, B, C) show onion, garlic, garlic overlays only; first_*: garlic, onion, the salt sparkle; slot 9 (old popcorn) shows both overlays in both sets; the held item mat... |
| FO-55 | LOOK | open look 1: FO-55: hotbar slots 1 to 6 (plain, cheese, onion, garlic, salted popcorn, salted beef): none, yellow, tan, pale pink, white, white sparkle in the top-right corner; the ground shot left to right the same;... |
| CQ-CMP-58 | LOOK | open look 1: judge the shots |
| CQ-CMP-59 | LOOK | open look 1: judge the shots |
| CQ-CMP-60 | LOOK | open look 1: judge the shots |
| CQ-CMP-63 | LOOK | open look 1: judge the shots |
| CQ-CMP-64 | LOOK | open look 1: judge the shots |
| CQ-CMP-65 | LOOK | open look 1: judge the shots |
| CQ-CS-03 | LOOK | open look 1: judge the shots |
| CQ-CS-16 | LOOK | open look 1: judge the shots |
| CQ-CS-18 | LOOK | open look 1: judge the shots |
| CQ-PET-01 | LOOK | open look 1: judge the shots |
| CQ-BUG-01 | LOOK | open look 1: judge the shots |
| CQ-BUG-02 | LOOK | open look 1: judge the shots |
| CQ-ATM-01 | LOOK | open look 1: hover_plain: surroundings above body, influences named without numbers; hover_thermometer: with numbers, warm and cold in the icons' colors; creative_plain: no icons |
| CQ-ATM-02 | LOOK | open look 1: drops_cold: light blue drops; drops_summer: clear or water colored drops; both far fewer and smaller than a full screen of water |
| CQ-ATM-03 | LOOK | open look 1: as @pass |
| CQ-ATM-04 | LOOK | open look 1: breath in one or two of the five shots; the hand moves between a, b and c |
| CQ-ATM-05 | LOOK | open look 1: as @pass |
| CQ-ATM-06 | LOOK | open look 1: as @pass |
| CQ-ATM-07 | LOOK | open look 1: as @pass; name plots that look wrong |
| CQ-CRP-71 | LOOK | open look 1: judge the shots |
| CQ-CSW-248 | LOOK | open look 1: judge the shots |
| CQ-CSW-249 | LOOK | open look 1: judge the shots |
| CQ-DYE-31 | LOOK | open look 1: judge the shots |
| CQ-GT-10 | LOOK | open look 1: judge the shots |
| CQ-INT-36 | LOOK | open look 1: pause: wrench right of the Options row, the book right of it, no other mod button but the one of Dreams & Desires above the wrench (D99); config_list: a list of mods |
| CQ-INT-38 | LOOK | open look 1: judge the shots |
| CQ-NAM-17 | PASS | 2 checks passed |
| CQ-NB-04 | LOOK | open look 1: judge the shots |
| CQ-NP-14 | LOOK | open look 1: judge the shots |
| CQ-TT-27 | LOOK | open look 1: judge the shots |
| CQ-OXD-52 | LOOK | open look 1: the six shots: columns unaffected, exposed, weathered, oxidized (west to east); each pair faces the camera and up |
| CQ-OXD-53 | LOOK | open look 1: the wthit_icon shot: the panel's item icon is tinted weathered |
| CQ-OXD-54 | PASS | 19 checks passed |
| CQ-SH-03b | LOOK | open look 1: coast_template_after_rebuilds: filled Armor Trimming pages |
| CQ-PET-12 | LOOK | open look 1: before, empty: the lock of the Raspberry Pie bar changes between the two; filled: the same lock state as in empty; search: the letter stands in JEI's search box (if it does not, the driver had no focus th... |
| CQ-PET-14 | LOOK | open look 1: p1 to p6: page number "of 12" to "of 16"; every page readable with no line cut off at the bottom; modes named Sit, Follow, Wander, Guard |
| CQ-AFK-01 | LOOK | open look 1: readable text, items not stretched, the world behind is blurred; nothing off the screen |
| CQ-CMP-70 | LOOK | open look 1: worn: iron chestplate on the chest, no leather tunic showing through it, leather boots on the feet; screen (237 px tall, layout as feature_writeup/renders/villager_inventory/engineers.png): plain wood bet... |
| CQ-CPT-01 | LOOK | open look 1: names and distance readable; frame not stretched; no purple and black |
| CQ-CPT-02 | LOOK | open look 1: the line with the file name and the official address is in the chat once |
| CQ-NP-20 | LOOK | open look 1: the line is there with the value 5; when the hover shot shows another line, move y |
| CQ-PRT-10 | LOOK | open look 1: off: stars behind a purple sheet, no Nether blocks, no flicker; the walk shows no loading screen (shot side shows no gap at the frame) |
| CQ-RCL-01 | LOOK | open look 1: compare with caves_and_chasms/ingot_drop_darkest.png and the bottom row of renders/owner_looks_1216.png |
| CQ-RCL-02 | LOOK | open look 1: compare with renders/rose_gold_decor.png |
| CQ-VBV-01 | LOOK | open look 1: compare with renders/item_vault_containers/looks.png |
| CQ-CR-112 | PASS | 19 checks passed |
| CQ-WE-38 | LOOK | open look 1: hud_* shots: SeasonHUD shows the red mushroom icon and "Fungal" in Autumn's color, day N / year length, in all three seasons; the island grass color does not change between hud_winter and hud_summer |
| CQ-SRM-04 | FAIL | runner D, 2026-12-18: the client never steps onto the 5-layer snow strip: walk 50 ticks forward stops at x 71065.7 y 101.000 (snow from x 71066, player box edge), so the snowy poppy at 71077 is not reached; same as r1... |
| CQ-CMP-56a | PASS | 7 checks passed |
| CQ-CMP-56b | LOOK | open look 1: judge the shots |
| CQ-CS-19 | LOOK | open look 1: judge the shots |

Counts: LOOK 103, PASS 10, BATCH-FAULT 3, FAIL 1

### Rewritten after r1218 (2026-12-18)

The batch rows rewritten before the follow-on passes are in
[rewritten_after_r1218.csv](../../perf/runs/r1219/rewritten_after_r1218.csv) (id, file, action, why). Their log text for
the TODO rows is in [rewrite_log.csv](../../perf/runs/r1219/rewrite_log.csv). In short:

- Animals discarded under `spawn-animals=false`: SQ-ATM-69, CSW-86, SQ-PET-79, SQ-PET-81 (sections now run `spawn-animals=true`).
- Room and roof pull: CSW-93 (roof off), CSW-95 (one wall block off).
- Config or state the row assumed: CSW-26 (mobs off by toml prep), CSW-54 (mobs summoned with the init flag set).
- Checks that measured the wrong quantity: CSW-229 (manasteel baseline), LOOT-15 and LOOT-16 (difficulty difference
  check), FBB-39 (air-facing faces), CSW-231 (noon kept, icicle state).
- Partial fixes: CSW-237, CSW-238. Text only: CQ-CS-08, CSW-57. Jar glob: SQ-CMP-40.
- New: CQ-ATM-11, the thermometer gauge client row (`temperature #168`).
- 38 stale rows were set `@reviewed 2026-12-18` with a reason comment. The HH.qb retired and `(rerun)` stub headers
  were fixed; the stubs got an `r` suffix so they no longer shadow the live rows.
- Left with cause: CSW-22, EF-42 and CSW-228 (owner answers), PF-43, FBB-35, FBB-36, CQ-FBB-35b, CQ-BUG-02, CQ-CPT-02.

### 8.5 r1219 server drives (runner E)

Section 10.3 steps 1 to 5. Newest verdict per row and drive (`qrun.py table perf/runs/<drive>/s*_res`); fixed batch
faults rerun in the later drive that holds the row (the rest plans keep them), so their rerun verdicts are in that
drive's table.

#### 8.5.1 Rehearsal r1219qreh (2026-12-18 23:14 to 23:57)

PASS 16, BATCH-FAULT 4 (3 fixed, rerun in server_1 and server_2; SQ-MS-01 not simple).

| ID | Result | Evidence |
|---|---|---|
| SQ-FTH-37 | PASS | f37 "was torn apart by a SCP-610-3 (Pincher)"; corpse (holds the cobblestone) and Flesh Humanoid both at -31.5 64 2.7; the respawned bot died twice more with a plain "died" (outside the row) |
| SQ-QN-02 | PASS | FALL_FLYING in both reads, y 117.2 -> 100.4 |
| SQ-SY-21 | PASS | 8 checks passed |
| SQ-MS-01 | BATCH-FAULT | not simple, docs and code disagree: plain `/dumpall` runs 22 dumps without `/dumpspawns` (dump_all.js runs the worldgen dumps only under `/dumpall full`, since 2026-11-22); mob_spawns.md and MS-02 say `/dumpall` includes it; dropped from the server_1 rest plan |
| SQ-FGD-22 | BATCH-FAULT | 64 pigs; the row's 31 to 50 left out the Hearth and Harvest truffle litter (hearth_and_harvest.md J1, J2); range now 40 to 80 from the docs; rerun in server_1 |
| SQ-IP-49 | PASS | water 0.0953, fire-resistance lava 0.0244 (0.26 x), Lava Swimmer 0.0953 (1.0 x) blocks per tick; both bots at 20 |
| CSW-26 | PASS | losses 5.904, 5.609, 5.314, 2.323: 1 : 0.95 : 0.90 : 0.39 |
| CSW-86 | PASS | 95.0, 82.5, 67.5, 82.5; cod effect `creativeatmosphere:burning` |
| CSW-229 | BATCH-FAULT | the computed check printed `ok=True` into the shell file, the expect read the server log; the line is now said into the log; rerun in server_1 |
| SQ-ATM-69 | PASS | dispensed fish warm_ocean with `creativeatmosphere:cold`, summoned fish plains, both Health 3.0 |
| LOOT-16 | PASS | shares 0.430, 0.298, 0.215, 0.143 in their bands, in order |
| SQ-PET-79 | PASS | 6 checks passed (third cat in 39 ticks) |
| SQ-PET-81 | BATCH-FAULT | the cat ended 25 blocks from its owner (CatItemPlayGoal needs 10), poppy untouched; a glass ring added; rerun in server_2 |
| SQ-CFR-09 | PASS | 4 `execute if block` tests passed (three signal fires, stone plain) |
| SQ-EFX-19 | PASS | 6 checks passed |
| SQ-EFX-20 | PASS | 3 checks passed |
| SQ-EFX-21 | PASS | 2 checks passed |
| SQ-JO-01 | PASS | 5 checks passed |
| SQ-MG-66 | PASS | 4 checks passed |
| SQ-MG-67 | PASS | 4 checks passed |

#### 8.5.2 Server_1 r1219q1 (2026-12-19 00:01 to 01:41)

60 rows in 38 steps (`server_1.plan.rest.json`; SQ-MS-01 dropped). PASS 51, FAIL 2, BATCH-FAULT 4, OWNER 2, LOOK 1.
SQ-FGD-22 (rehearsal fix) PASS with 69 pigs; CSW-229 (rehearsal fix) passes every check, its look is the owner's.

PASS (51, most on their checks; looks judged from the row logs): SQ-CMP-40, SQ-PL-01, CSW-77, SQ-CSN-01, SQ-CSN-02,
SQ-RFX-35, SQ-CEQ-08, SQ-FTH-32, SQ-DA-03, CSW-214, SQ-FGD-22, MS-27, MS-28, SQ-CMP-29, SQ-FTH-64, -64b, -64c, -64e,
SQ-FN-04, SQ-TI-00, SQ-CMP-44, SQ-FTH-51, SQ-BRA-01, SQ-BRA-05, SQ-SMK-01, SQ-CBO-13, SQ-FF-11, -12, -13, SQ-PRT-01,
SQ-DCM-02, SQ-CGE-17, FBB-41, CSW-83, CSW-95, SQ-CCO-12b to -12f, SQ-RPI-92, SQ-FTH-27 to -31, -50, -53, SRM-42, SRM-43,
SQ-CMP-45. Evidence per row: `qrun.py table perf/runs/r1219q1/s*_res`.

| ID | Result | Evidence |
|---|---|---|
| SQ-SPFX-06 | FAIL | product: the boot prints `[item_dict] Missing/invalid item IDs` with 13 ids of loaded mods: `quark:soul_compass` and 12 `everycomp:hc/botania/*` (dreamwood and livingwood furniture); no Missing list on 2026-12-01 (r1130w2) |
| SQ-DA-01 | FAIL | product: 5 `/loot` rolls of the guardian table gave 8 prismarine crystals, 3 Guardian Shells and no prismarine shard (row: shards 1 to 4 a roll; r1212w3 9 shards, r1130w2 14) |
| LOOT-15 | OWNER | text checks pass (igloo 0.319, snowy house 0.117, desert pyramid 0.286, plains house 0); worn hot pieces are a client chest look |
| CSW-229 | OWNER | every check passes after the fix; cold_sweat.md says four Felsic pieces hold 25, the full set reads 50.0 (epic family pull) |
| SQ-MDP-05 | LOOK | checks pass (hot_cocoa_cup unknown, 12 other ids given); the registry count 51 is read by SQ-CDJ-09b, not in this run |
| SQ-BRA-03 | BATCH-FAULT | read the instance's 2026-12-05 surface dump (SQ-BRA-02's `/dumpsurface` not in the plan); row now dumps itself; rerun |
| CSW-93 | BATCH-FAULT | open to the noon sky (r1219 rewrite) the NoAI zombie burned to death 2 s after its summon; it now wears a carved pumpkin; rerun |
| SQ-MS-02 | BATCH-FAULT | the pack's `cow_plains` rule doubles plains cows first, so the test rule records 16 -> 32 (MS-09 says 8 -> 16); row follows the rule table; rerun |
| CSW-231 | BATCH-FAULT | not simple: snowball, ice ball, stray and Parched arrows, shield as documented; the summoned ice shard and the unsupported Immersive Weathering icicle never hit (50.0, no damage line); melee hit 3 times before the first read (50 -> 32), count widened; rewrite pass |

#### 8.5.3 Server_2 r1219q2 (2026-12-19 01:42 to 02:14)

14 rows in 3 steps (`server_2.plan.rest.json`, 13 planned plus a row its section brings along). PASS 12, BATCH-FAULT 2 (both fixed, rerun in r1219qr). SQ-PET-81
(rehearsal fix, glass ring) PASS.

PASS: SQ-FTH-39, -40, -41, -44, -45, SQ-PET-81, SQ-PST-03 (winter/spring 0.43), SQ-PST-08, -09c, -10c, -11, -11b.

| ID | Result | Evidence |
|---|---|---|
| SQ-FTH-42 | BATCH-FAULT | one record stayed after the bot left (spawned=1, lf 183.3): a Snatcher walked off the open platform to y 190, outside the loaded chunks (kept on purpose, r1217); this older copy lacked r1217's closed room (ported); rerun |
| SQ-FTH-43 | BATCH-FAULT | near Scuttler: Strength and Regeneration amplifier 0, ambient, no particles; the far one had only Creative Atmosphere's `freezing` level effect (y 200), which the reject counted; reject now names the buff ids; rerun |

#### 8.5.4 Reruns r1219qr (2026-12-19 02:16 to 02:33)

The five server_1 and server_2 batch-fault fixes. PASS 3, FAIL 2 (product).

| ID | Result | Evidence |
|---|---|---|
| SQ-BRA-03 | FAIL | product: with its own `/dumpsurface` the audit lists 104 walkable blocks without a BlockRunner tier: 101 Create: Vibrant Vaults blocks (shipping containers, item vaults; added 2026-12-17) and creativeengineering industrial_iron_window, industrial_iron_window_pane, item_hatch |
| SQ-FTH-43 | PASS | near Scuttler Strength and Regeneration amplifier 0, ambient, no particles; far one no buff (only Atmosphere's freezing) |
| SQ-MS-02 | PASS | `test_cow_plains: scaled x2.0: 16 -> 32` after cow_plains; before lists cow weight 8 |
| CSW-93 | FAIL | product or doc (cycle 2, setup sound): World 4.6 freezing and 94.6 burning at the open pen, but the zombie shows cold, warm, hot (never freezing or burning) and the creeper chilly (never cold): one level short of cold_sweat.md CSW-93 at every stage; Health 20 at both freezing reads |
| SQ-FTH-42 | PASS | the r1217 closed-room copy: every record refunded after the bot left |

#### 8.5.5 worldgen_1 r1219qw (2026-12-19 02:35 to 03:08)

8 rows in 5 steps. PASS 5, OWNER 1, BATCH-FAULT 2 (both fixed, rerun in 8.5.6).

| ID | Result | Evidence |
|---|---|---|
| SQ-SPFX-07 | PASS | sky_island located 1039 blocks out; 517 grass blocks between y 100 and 250 around it; structure_tag_report.md lists it |
| FBB-39 | OWNER | server checks pass; the wall layering and density look is the client half |
| CR-119 | PASS | 22 checks passed |
| CSW-234 | PASS | 17 checks passed |
| CSW-54 | BATCH-FAULT | pen 2 was built at y81 inside the frozen peaks (surface y166, underground below y150): the second elementstemp waitlog and capture matched pen 1's snowy plains reply (y74), so the chicken read chilly underground and no frost damage reached c54chick or c54wild; c54perm (permafrost) took it (Health 2.0). Fix: match the frozen peaks reply only |
| CSW-57 | PASS | snow: a Frostbitten and a stray, no skeleton (the skeleton read freezing first); desert: a husk at 20/20 Health, no zombie |
| CSW-58 | BATCH-FAULT | the r1219 rewrite expected the player level effect on the blaze, but mob_temperature.csv makes the blaze fire family, which keeps Slowness III and Weakness I (writeup CSW-58: very slow and weak); the run matches the writeup: blaze Slowness III, Weakness I, Health 4.0; piglin freezing; Nether pair clean. Row rewritten to the writeup |
| SQ-TIE-01 | PASS | census 422 s (baseline 448), 0 false negatives, no locate reflection error; 6 sky structures differ in built count by 1 to 3 (sky temple, sky village, balloons): the baseline is from 2026-12-02, before the 2026-12-16 sky island biome tags; all other structures equal |

#### 8.5.6 Worldgen reruns r1219qwr (2026-12-19 03:09 to 03:15)

The two worldgen batch-fault fixes (csw.qb section 6). PASS 2.

| ID | Result | Evidence |
|---|---|---|
| CSW-54 | PASS | 27 checks with pen 2 on the frozen peaks surface: snowy plains chicken chilly, parrot freezing at Health 6.0, wolf and cow no level effect; c54chick, c54wild and c54pet freezing; c54chick and c54wild Health 4.0, c54pet 20.0; c54perm (permafrost) Health 4.0 |
| CSW-58 | PASS | snow: blaze Slowness III and Weakness I, Health 4.0 (fire family); piglin freezing with no plain effects; Nether pair carries no cold-side effect |

#### 8.5.7 long_1 r1219ql (2026-12-19 03:15 to 03:38)

1 row. OWNER 1.

| ID | Result | Evidence |
|---|---|---|
| SQ-EFB-09 | OWNER | mechanical half passes (26 checks): no foreign earth outside the exempt list in the snowy plains (5 starts), badlands (28) and volcanic peaks (9) squares; gravel and ring-matched dirt excepted. C8 reading, no verdict by design (plan_bug_session_1216.md C8): both badlands starts sit on a bryce canyon and sparse jungle edge (watchtower 7 and 2 chunks, jungle outpost 5 and 11); their rings mix grass, coarse dirt, podzol and leaves with orange terracotta; bases: watchtower grass 182, podzol 42, dirt 1; outpost grass 243, moss 68, dirt 67, coarse dirt 47; earth fill kept both (224 and 137 earth); ground matching reached one template near each and replaced nothing. The grass bases match the jungle side of the ring; whether the outpost's dirt is template base or fill is not separable from these lines |

#### 8.5.8 r1219 server totals (runner E)

Rehearsal 20 rows, server_1 rest 60 and server_2 rest 14 (the 3 rehearsal fixes folded in: 2 and 1), worldgen 8, long 1; reruns 7. Final per id
(100 ids): PASS 89, FAIL 4 (product: SQ-SPFX-06, SQ-DA-01, SQ-BRA-03, CSW-93), BATCH-FAULT left 2 (not simple: SQ-MS-01,
CSW-231), OWNER 4 (LOOT-15, CSW-229, FBB-39, SQ-EFB-09), LOOK 1 (SQ-MDP-05).

### 8.6 r1219 client block (runner F)

Capture client (flat void world, Distant Horizons dropped, 6 GB; the four r1219 builds the server drives swapped in,
backportedPowerGrid, creativeAtmosphere, creativeCompat, creativeLoot b88cb28f6, passed with `--jar` from
`perf/runs/r1219/client_jars/`; Common and Brewing are the installed r1219 builds). `perf/runs/r1219/client_list.txt`
(140 ids, 58 lines): 132 ids in `perf/runs/r1219/client/main_list.txt` (55 lines, five launches of 12, 12, 12, 12, 7),
the rest moved out as planning faults of the list (section 7): own launches tt04 (`paletteDemo = true`), rpi94
(`fleetFootedFov = 0.5`), ccb03 (bare, Common + Compat + Atmosphere without JEI), pairs tsy, ip64, rps (isolated Raspberry
Pie pair, `rps only` + 5 jars). r1219ff (section 9.1): its client list in one launch, CQ-OV-03 as a pair. Runner script
`tools/scratch_query/batches/r1219/client_runs.sh`; results `perf/runs/r1219/client/` and `perf/runs/r1219ff/client/`,
`perf/runs/r1219ff/pair/`; shots `test_captures/judgement/qrun_*` (one folder per batch stem; `qrun_tsy`, `qrun_ip64`,
`qrun_ip64r`, `qrun_rps`, `qrun_ov03`, `qrun_ov03r` for the pairs). Judged by runner F from the row logs: text-only
looks to PASS where the log proves them; shot looks stay LOOK for the owner; hand looks with no shot are OWNER. No client
crash, no OutOfMemoryError, no hang. Each pair dipped available memory to 0.8 to 1.0 GB for about a minute (swap flat at
3.8 to 4.2 GB); the guard never fired. UI looks without a user_checks.md line got one (section "Client block r1219").

#### 8.6.1 Main list (2026-12-19 03:49 to 04:42, five launches)

| ID | Result | Evidence |
|---|---|---|
| SQ-AC-04 | LOOK | open look 1: the HUD armor bar shows 40 (one extra row past 20; Detail Armor Bar style) |
| CQ-CC13-02 | LOOK | open look 1: ice_tooltip: the gray "Saltable" line under the name; salt_tooltip and salt_melt_tooltip: a gray "Usable on ice and snow" line under the name, no removed-item line on the salt dust |
| CQ-CC13-05 | LOOK | open look 1: potion_name: "Potion of Health Boost" as the item name, not a raw key |
| CQ-CMP-30 | LOOK | open look 1: salt_uses_off: no Seasoning page (salt's seasoning crafts on the Crafting / Mixing pages); tipped_arrow_off: no Tipped Arrows page (Crafting / Spout); canning and potion_buckets open; with the empty list the Seasoning and Tipped Arrows pages open too (a jei_category step that fails = page missing) |
| CQ-CMP-31 | LOOK | open look 1: the WTHIT run speed line on the powdered sugar block shows the 0.43x stuck multiplier (owner, 2026-11-25) (look_at_block; inside_block if WTHIT shows it from inside) |
| CQ-CMP-32 | LOOK | open look 1: the parts (Jump Boost and the mid-air jump line) listed under "When Applied:" as before |
| CQ-CMP-33 | LOOK | open look 1: names "Ancient Corpse" / "Ancient Remains" (shots and the entities line); both cookies in one jar (be line); sample_syringe_tab: the world tab shows the syringe as its icon and catalyst, no barrier icon |
| CQ-CM-42 | LOOK | open look 1: shots: 12 distinct woods next to vanilla's, fill at level 4 and the ready texture at level 8 in each; the WTHIT shot shows the level line |
| CQ-CPP-01 | LOOK | open look 1: jei_apple_cider: owner hovers or reads the cider fluid's tooltip (effect lines under the fluid name; not automated); descriptions (shell): Common and Engineering texts as in their gradle.properties; tips line counts 3 files; tea_pipe_hud: the Haste icon on the HUD while the open pipe spills tea (tank amount falling in `data get`) |
| CQ-CS-07 | LOOK | open look 1: WTHIT on the A1 wheat (30 -60 30): the crop's seasons and whether it is fertile or offseason here. hand: hover the three seeds (fertile / offseason seasons; grapes by biome; "Season: Nether") |
| CQ-DCM-01 | FAIL | screen: timeout after 601 ticks (fluid create:potion); open look 1: pack tooltip lines on the wool (the tooltip_text READ lines), asphalt flavour text stripped; create:potion shows in the JEI fluid list; JEI order unchanged against the last capture |
| CQ-DRK-01 | LOOK | open look 1: the inventory shot: 14 sprites (mug teas, bottle juices), none purple-black; tooltip READ lines give the names (Turnip Juice is the renamed `turnip_tea`; Sea Pickle Tea, Chorus Fruit Bubble Tea, Ice Berry Matcha and Chorus Tea are other mods' drinks renamed: hover them in JEI if wanted); the drinking shot shows the drink animation and `held` reads the emptied container afterwards |
| CQ-DRK-03 | LOOK | open look 1: shots: three tinted lemon juice glasses beside the lemon juice; the mixer and Kettle runs stay hand checks (the runner notes each output) |
| CQ-ABD-01 | LOOK | open look 1: furnace XP 0.35 on the perch and pike slices; Adzuki Curry grid recipe; milk: bucket + 4 bottles -> 4 Milk Bottles and back; driftwood door salvage and the pickerelweed pot recipes by JEI U by hand |
| CQ-DRK-02 | LOOK | open look 1: JEI shows the Bayberry Juice fluid by that name; fill the jar with a juice bottle by hand if the empty jar shot is all there is (pouring is a use with the bottle: CQ judge) |
| CQ-FDB-01 | LOOK | open look 1: the ten 1.3.4 icons, no purple squares; a Display Delight plate of Vegetable Soup and a can that borrows one of these icons show the new art (place one by hand if the shots do not include it) |
| CQ-FO-61 | FAIL | target: target: no line matches /block creativedelight:powdered_sugar/; open look 1: WTHIT reads "Powdered Sugar" with mod Creative Delight (not "Snow Block" / Minecraft); powder snow unchanged |
| CQ-MRD-01 | LOOK | open look 1: the held line after 30 ticks of use shows one toast gone (fast food: about 16 ticks); Cheese Toast shapeless Toast + Flaxen Cheese Wedge with its own sprite; the other toasts and the knives (2 / 4 mining speed) by hand |
| CQ-FTH-32 | LOOK | open look 1: JEI and names as in Pass; subtitles on (Options, Music and Sounds, Show Subtitles): flesh mob sounds read "Herpad growls" style |
| CQ-FTH-35 | LOOK | open look 1: shake, cloud, chunks, sound and model as in Pass |
| CQ-FTH-46 | LOOK | open look 1: pulse, drips, chunk drips, rings only on mains, emergence as in Pass |
| CQ-FTH-50 | LOOK | open look 1: feel, sound, drip, map color, Smite text and the Heap veins and globs as in Pass |
| CQ-FTH-54 | LOOK | open look 1: RECORD: whether the BOP creative tab is listed and its icon without Creative Flesh |
| CQ-FTH-55 | LOOK | open look 1: main menu reached and a world loaded; Living Flesh shows the owner's art in JEI (only a look: the recolors are D3) |
| CQ-FTH-56 | LOOK | open look 1: JEI, tabs and textures as in Pass; Cradle tribute message |
| CQ-FTH-63 | LOOK | open look 1: names, tooltip, /enchant results, JEED text, table and anvil behavior as in Pass |
| CQ-GF31-01 | LOOK | open look 1: hand: JEI uses of oak slab / stairs / door in the IE Sawmill: 2 / 3 / 4 sticks plus sawdust |
| CQ-GF31-05 | LOOK | open look 1: hand: hover it: "Points to any structure!" and "Not craftable" |
| CQ-GF31-06 | LOOK | open look 1: bark sides textured (no purple-black checker) on the log and the filled log (myrtrees has no rubberwood wood block) |
| CQ-HH-204 | LOOK | open look 1: mismatch shot: action bar "Fluid does not match!" in red; full shot: "Jug is full!" in red; the filled tooltip names the fluid |
| CQ-HH-401 | LOOK | open look 1: info page "Keeps animals near..." on the four unwaxed stages; scarecrow (hay bale + hat + sticks) and crow nest (straw + sticks) recipes and info pages, lang names (J59, HNH-55, S6) |
| CQ-IDS-02 | LOOK | open look 1: the 19 World tabs right after Tipped Arrows, the four Delight tabs where they were, Baking unchanged, pages filled (compare with the 2026-11-06 client captures) |
| CQ-IDS-03 | LOOK | open look 1: the title plaque stretches to fit the name (shot); the overflow file was written now and holds the chest entry |
| CQ-IDS-04 | LOOK | open look 1: the overflow tint draws over the armor bar (more than 20 points with Detail Armor Bar) |
| CQ-IDS-06 | PASS | runner F, 2026-12-19, text: the /cdevdumpicons chat line came (waitlog), the shell lists kubejs/exported/wthit_icons.json written within 3 minutes, the -Dcecapture.plan grep printed nothing; the driver loaded the world itself |
| CQ-KT-29 | LOOK | open look 1: 270/271 and 273/274 joined (no gap, handles in the middle, hinges outside), 276/277 apart; no checker texture |
| CQ-LCA-01 | BATCH-FAULT | reclassified from FAIL: runner F, 2026-12-19, not simple: the client log reads '[compartment art] 71 textures built from installed mods' (CompartmentArt), row and creative_delight.md 40.1 say 68 (19 x 3 + 11); doc and code disagree, owner question open since r1210c; boot log: no line matches /\[compartment art\] 68 textures built from installed mods/ |
| CQ-LCA-02 | LOOK | open look 1: textured like the art in textureswapper/rack/ (one row per kind, 10 woods), no purple-black; tool rack hooks grey |
| CQ-LCA-03 | LOOK | open look 1: nests and crates (top and side) as nests.md 4; eggs in nests: place them by hand once (the egg item per nest), no missing texture |
| CQ-LCA-04 | LOOK | open look 1: the built textures still drawn after the reload (the two shots match); the kubejs emu_eggs.png override (NE-10) needs a test copy of the owner's art in kubejs/assets: owner step |
| CQ-LCA-05 | LOOK | open look 1: both icons are the vanilla Resistance icon |
| CQ-MXS-04 | LOOK | open look 1: icon and name in the JEI shot; the info page is listed |
| CQ-PL-03 | PASS | 9 checks passed |
| CQ-PRI-02 | LOOK | open look 1: new texture, no magenta checker, edges tile seamlessly (an "Unknown block" = id differs: hand JEI search) |
| CQ-FCB-07 | LOOK | open look 1: shots: polished stone on every face of the three, no dark edge line or stretched strip; the carrot sits on the andesite board |
| CQ-PT-01 | PASS | 15 checks passed |
| CQ-RDB-01 | LOOK | open look 1: textures and names as before, the six pancake recolours, coaster pancakes (place each flavoured pancake on the coaster by hand) render without a magenta cube; the grep count 0 |
| CQ-RPI-52 | LOOK | open look 1: gate_overview: one line "5 more unique foods to activate diet" inside the page; ladder_0 / 10 / 50 / 100: five evenly spaced milestones with "..." or "<", a tick at each, icons below the "Highest" line; ladder_50 and ladder_50b: reached permanent buffs show the same icon; milestones: values and texts in one column each, reached unlocks struck through |
| CQ-RW-23 | LOOK | open look 1: hand: recipes_wood.md RW-23 to RW-26: smoker and a Create fan with a Smoking Sail on oak, spruce, azalea, crimson; spout and IE Bottling Machine creosote fills; JEI shows smoked planks only in the 100 mB recipes; 100 mB with plain oak planks does not work |
| CQ-SPC-01 | LOOK | open look 1: hand: drop each stack onto the pouch in the inventory: all three accepted (seed ids from the SQ-SPC-01 tag dump if one is unknown) |
| CQ-TD-06 | LOOK | open look 1: SeasonHUD "Autumn, Day 13/24 7:30 pm", Xaero time line "Day 253, 19:30", the world re-tints once. hand: calendar item tooltip Year 3 |
| CQ-OAT-01 | LOOK | open look 1: bushy at every stage; ripe two tall (VTD-78); an "Unknown block" or bad property = id or age range differs (record) |
| CQ-TSK-01 | LOOK | open look 1: textures present (treated_sticks.md TSK-01 to TSK-05) |
| CQ-TTP-02 | LOOK | open look 1: the Slot line is gold, under the name (stepstool shot); Simple Hats mask, Falconry Glove and Lightman's wallet: hover by hand once (ids not in this row) |
| CQ-TT-04 | BATCH-FAULT | reclassified from FAIL: runner F, 2026-12-19, wrong launch: the row needs a client with paletteDemo = true (its @commands); the shared client had false (config/creativecommon-common.toml), so only the Cold Sweat wool line showed; rerun on its own launch; no line matches /READ tooltip_text minecraft:white_wool \d+: .*Legendary/; no line matches /READ tooltip_text minecraft:white_concrete \d+: .*Light Purple/ |
| CQ-TT-05 | PASS | 3 checks passed |
| CQ-TT-07 | PASS | 8 checks passed |
| CQ-TX-01 | LOOK | open look 1: the four shots walk the four crops (coffee, bell, pale and dark pepper, two of each) through their stages under a high randomTickSpeed: no purple-black stage, none missing a texture |
| CQ-TX-03 | LOOK | open look 1: the white box on top has a texture and fills the block (CfB's own fridge_top, fridge_side, fridge_back) |
| CQ-UI-02 | LOOK | open look 1: WTHIT names, not translation keys, in each shot (an "Unknown block" chat error = crop id differs: read the id from the item_dict). hand: Amberveils, Ethereal Saffron, Chorusflame, Void Pepper Sprout the same way on end stone; hover the Ender's Delight dishes |
| CQ-UI-03 | LOOK | open look 1: hand: open the inventory, hover slot 1: "Requires a soul soil and the heat of the nether to grow" |
| CQ-RB-01 | LOOK | open look 1: two slot frames right of the output in both shots, the recipe book button present (open it by hand: GUI shifts); the oven, muffin bake (RB-12), plating flash (RB-14), pickling jar recycle (RB-16) and the dedicated-server half (RB-11, `qrun.py pair`) by hand |
| CQ-BP-01 | LOOK | open look 1: the basket in the held, dropped, framed and placed shots (no backpack model, no upgrade or tank drawing); the be line keeps CESkin; with allowEquip false (default) the shift-click leaves the chest slot (slot_item 6) empty. Hand half: pick the placed one up (skin kept), the Curios back slot, and allowEquip = true (Equipment toml) then worn in third person |
| CQ-CN-01 | LOOK | open look 1: the shell count is 0; the creativedelight canned_ reg n is near 202; after one serving the held can's Servings line is one lower than the given can's (READ lines). Golem colors, relog and upstream behavior (CN-04, CN-09) by hand: they need a live golem, dyes and a relog |
| CQ-EF-01 | LOOK | open look 1: effect_names_inventory shows both effect names (no `effect.` key); the searches for removed effects list nothing; the jeiRemove count is 0; JEED pages (R on each search hit's effect) read as the pass text: Long Reach, Comfort, Absorption, Teleport, Travel Fatigue, Caffeinated, Dolphin's Grace, Shocked, Horse Boost by hand with one shot each |
| CQ-TI-01 | LOOK | open look 1: the calendar tooltip READ against the first `/ccaltime` reply; the wine tooltip age after +8 days one month more, after +24 days level 1 (READ lines); `next day` moves the date by one day (SeasonHUD in the shot reads day 2); the cellar x2.0 (TI-12, TI-20) needs a dark rack: by hand or a follow-up row with racks under stone |
| CQ-AL-01 | PASS | runner F, 2026-12-19, text: Heating Cask has the keg heat source, stove and steam lines; Ice Crate the keg cold source line; keg with beer Tipsy (2:00), Intoxication (1:30) = beer tankard's; Aegis Wine Armor (1:30), Intoxication (1:30), Nausea (0:05) in that order |
| CQ-BM-15 | LOOK | open look 1: BM-16: MCA babies in MCA skins; BM-15: adults as vanilla, spawn egg icons fine |
| CQ-JC-06 | LOOK | open look 1: each shot as the pass text says; jc22: hover over the fluid is not shot (owner hand check if needed) |
| CQ-MJ-01 | LOOK | open look 1: MJ-01: three layers bottom to top cookie, lemon cookie, honey cookie; MJ-02: no apple; MJ-07: the same layers in hand, in the inventory and on the replaced jar; MJ-08: WTHIT "Contents: 1 Cookie, 1 Lemon Cookie, 1 Honey Cookie (3 / 12)"; MJ-10: old jar drawn with 5 cookies, WTHIT "Contents: Cookie (5 / 12)" |
| CQ-MB-12 | PASS | 6 checks passed |
| CQ-PO-01 | LOOK | open look 1: PO-08, PO-09, PO-11, PO-19, PO-23 as in the pass (PO-20 fluid tooltips are the hand check); PO-27: the Burrowing and Weak Stomach effect icons in the JEI list, a JEED Effect Info tab with the Burrowing description on the potion uses page; a category uid that JEI rejects (step fail) is a batch fault: read the uid from the JEI page title and fix the row |
| CQ-RW-29 | LOOK | open look 1: RW-19: every WTHIT name and the JEI list read Mulberry, no River |
| CQ-SB-09 | LOOK | open look 1: judge the shots |
| CQ-STL-01 | LOOK | open look 1: jei_stepstools: 16 stools in 16 colors; red_stepstool: the red tall stool model; curios_screen: a Feet slot with the boots icon |
| CQ-EF-06 | PASS | 14 checks passed |
| CQ-CB-01 | LOOK | open look 1: judge the shots |
| CQ-ELB-01 | LOOK | open look 1: ELB-01 owner: the zoom grows from I (shocked_one) to III (shocked_three); II also locks looking and the hotbar, III item use (by hand) |
| CQ-ELB-16 | LOOK | open look 1: ELB-16 owner: gloves on the arm in first person (glove_first_person, chestplate_first_person); the inventory doll shows them in third person (chestplate_inventory) |
| CM-10 | FAIL | use: use: no block targeted; wait: timeout after 601 ticks; click_slot: click_slot: no screen open; click_slot: click_slot: no screen open; click_slot: click_slot: no screen open; click_slot: click_slot: no screen open; click_slot: click_slot: no screen open; click_slot: click_slot: no screen open; click_slot: click_slot: no screen open; click_slot: click_slot: no screen open; slot_item: slot_item: no line matches /creativedelight:spruce_composter/; open look 1: CM-10: composter_polymorph shows the Polymorph button with Spruce Composter first, then Composter (open its list by hand if collapsed) |
| CQ-CDFL-03 | LOOK | open look 1: CQ-CDFL-02: jei_bone_broth shows the Bone Broth fluid as a tan soup, not purple-black or missing texture; the basin, the spout filling a bowl and the 250 mB spout and drain pages by hand |
| CQ-FDI-09 | PASS | 15 checks passed |
| CQ-FDI-10 | LOOK | open look 1: CQ-FDI-04: dict_page3 is two pages on from dict_page1; dict_back equals dict_page1 (stops at the first page); dietlog_page2 is the Diet Ladder page; page turn sound by hand |
| CQ-FDI-11 | LOOK | open look 1: CQ-FDI-01: uneaten_mod_name, _name, _easiest, _hardest in that order as @pass |
| CQ-FDI-12 | LOOK | open look 1: food-tuning #27 (raspberry_pie.md 12.7): eaten_highest_food lists the 5 eaten foods by hunger (bread first), eaten_highest_saturation by saturation points, eaten_highest_diversity by base diversity; the sort button icon differs per shot |
| CQ-FF-09 | PASS | 10 checks passed |
| CQ-FF-10 | FAIL | use: use: no block targeted; use: use: no block targeted; open look 1: CQ-FF-03: pizza_placed and pizza_bitten show the cheese pizza art (no missing texture), the bitten state with slices gone |
| CQ-FF-11 | LOOK | open look 1: baking/baked-goods #18 log: brownie_recipes shows the oven page with 2 beetroot + sugar + egg + dough + cocoa beans in the cake pan, and no crafting page |
| CQ-FF-13 | LOOK | open look 1: baking/baked-goods #19: quiche shows Brewin' quiche oven recipes, each with 2 filling items |
| CQ-FF-14 | LOOK | open look 1: dishes/ingredients #18: banana_bunch shows the cutting board page with 6 bananas out |
| CQ-FF-15 | LOOK | open look 1: CQ-FF-04: no barrier icon on either uses page; note the id of any recipe that still shows one (page through by hand when there is more than one page) |
| CQ-FF-16 | LOOK | open look 1: dishes/meals #23: fried_egg has the pot batch (oil + 3 eggs -> 3) and smoker / campfire pages, no furnace page; omelette the pot batch (4 fried eggs -> 4) |
| CQ-FF-17 | LOOK | open look 1: dishes/meals #44: stuffed_pumpkin shows one pot recipe (hover the recipe id by hand if two look alike) |
| CQ-FF-18 | LOOK | open look 1: dishes/meals #45: broccoli_soup's pot recipe shows cheese, no milk bottle or bucket |
| CQ-FF-19 | LOOK | open look 1: fruit #3: melon_uses a cutting page with 8 slices; melon_recipes a shapeless 9 slices; pineapple_uses one cutting page with 6 slices + 2 saplings |
| CQ-FO-72 | LOOK | open look 1: seasoning #28: each page shows a milling recipe giving 2 powder from 1 crop (onion, garlic, ghost pepper); the three sprites differ in color |
| CQ-FO-73 | LOOK | open look 1: dishes/ingredients #10 log: cooking_oil lists animal fat -> cooking oil and seed -> cooking oil; blubber_uses shows a knife cut to 2 animal fat and soap |
| CQ-FO-74 | LOOK | open look 1: CQ-FO-62: garlic_uses shows a page titled Flavor; nowhere "Seasoning"; the tooltip lines of a flavored popcorn ("Garlic: +2 saturation, Speed (0:10)") by hand |
| CQ-FO-75 | LOOK | open look 1: seasoning #27: each shot has a Flavor page with the sauce and a grilled skewer (flip to that tab by hand if another tab opens first) |
| CQ-GLD2-05 | LOOK | open look 1: CQ-GLD2-04: gilded_apple names the incomplete item "Incomplete Gilded Apple" (hover it by hand if the shot does not show the name) |
| CQ-GLD2-06 | LOOK | open look 1: food/types-and-tuning #22: golden_carrot shaped carrot + 8 nuggets; gilded_carrot a sequenced assembly with 8 loops, gold ingot and 125 mB |
| CQ-OB-05 | LOOK | open look 1: dishes/ingredients #43: cave_carrot_uses has a cutting board page with 2 veggie patties as output |
| CQ-PS15-06 | FAIL | tooltip_text: tooltip_text: no line matches / 0: .*Salt Melt$/; open look 1: salt_melt_recipe: a crafting recipe from 2 salt dust and 2 rock salt (plan_post_scratch_1115.md B6) |
| CQ-ROLL-14 | LOOK | open look 1: tooltips #20: chopstick_tooltip shows the mod name label once (at the bottom) and the chopsticks line once |
| CQ-RPI-100 | PASS | 11 checks passed |
| CQ-RPI-101 | LOOK | open look 1: CQ-RPI-64: dictionary_highest_diversity (first uneaten page) starts with dragon dishes at 9.38; if the shot is still the eaten page, flip by hand. The chocolate coin (no diversity line) and the candy are by hand (ids not in the dumps) |
| CQ-RPI-102 | LOOK | open look 1: tooltips #19 (plan_diet_books_r2.md ruling 20, 21): beef_tooltip reads name, the AppleSkin row (shanks then saturation icons), "Diversity: X", the Quark saturation word, then the rest; one shank row only |
| CQ-RPI-103 | LOOK | open look 1: food-tuning #61: bread_stage and bread_inventory are full tooltips (name, separator, shanks, Diversity line); the bug was launch dependent, so one clean launch is weak evidence (CQ-RPI-73 asks for three) |
| CQ-RPI-105 | PASS | 13 checks passed |
| CQ-RPI-106 | LOOK | open look 1: food-tuning #4: overview, ladder and effect_screen print 4.99 (never 5 or 5.00); the milestone at 5 is grayed on the ladder |
| CQ-RPI-107 | LOOK | open look 1: CQ-RPI-49: *_default vs *_edited: the diversity page smaller and further right, the ladder page larger and lower; bar and key hovers by hand |
| CQ-RPI-109 | LOOK | open look 1: CQ-RPI-53: as @pass; in ladder_low the unlocks reached at 30 keep the purple frame |
| CQ-RPI-110 | LOOK | open look 1: CQ-RPI-54 / CQ-RPI-31 with the pack gate of 5 (defaultconfigs minFoodsToActivate 5, GATE-1): the counts as @pass |
| CQ-RPI-111 | LOOK | open look 1: CQ-RPI-55: as @pass; the Change hover "5 foods age out" and the Drop hover matching the panel count by hand (hover targets need widget positions) |
| CQ-RPI-112 | LOOK | open look 1: food-tuning #20 / #21: as @pass |
| CQ-RPI-113 | LOOK | open look 1: CQ-RPI-59: grid_after has 5 fewer meals than grid_before, packed from the top left; if change_panel shows no confirm panel, the Change step missed: do it by hand |
| CQ-RPI-114 | LOOK | open look 1: food-tuning #18 / #47 / #48 / #60: as @pass (pages past the last Milestones page show the food history; ignore them) |
| CQ-RPI-115 | LOOK | open look 1: food-tuning #19 / #26: icon_fresh shows a fallback item, icon_eaten one of apple, bread, carrot, cookie, melon slice, cooked beef |
| CQ-RPI-117 | LOOK | open look 1: CQ-RPI-66: bonuses_40 shows the permanent Night Vision icon with a green bar (on); click it twice by hand for off / on |
| CQ-RPI-118 | LOOK | open look 1: CQ-RPI-44 / CQ-RPI-33: as @pass |
| CQ-RPI-119 | LOOK | open look 1: CQ-RPI-32: neither shot shows an Apple Pie benefits page |
| CQ-RPI-120 | LOOK | open look 1: CQ-RPI-65: pepper_meals shows three red slices; hover diversity (the family value) by hand |
| CQ-RPI-99 | PASS | 4 checks passed |
| CQ-RPS-16 | FAIL | no line matches /\[CHAT\].*Unknown recipe/ |
| CQ-ELB-07 | LOOK | open look 1: ELB-07 / ELB-29 owner: wthit_copper shows LV, live, conductivity 1.0 and 32 blocks; wthit_zinc and wthit_brass 1.0 and 32 (not live, no power); wthit_iron and wthit_steel 0.5 and 16 |
| CQ-ELB-24 | LOOK | open look 1: ELB-12 / ELB-24 owner: a gap under the ninth vertical pylon (pylon_vertical_gap) and before the ninth sideways one (pylon_sideways_gap); the sideways pylon's north and top faces show rubber at the fifth block, the tap connector sits on the seventh (pylon_sideways_rubber) |
| CQ-IP-62 | LOOK | open look 1: IP-62 owner: jei_yuushya shows Yuushya tools (color picker, history, position and rotation tools, sparking flame), no shape templates; jei_placeholder lists Botania's placeholder (READ jei_search "placeholder" first ids) |
| CQ-ELB-45 | LOOK | open look 1: CQ-ELB-45: tooltip_hv shows the line in gray; jei_info_hv is the pylons' information page with the HV sentence (owner) |
| CQ-ATM-11 | FAIL | use: use: no block targeted; target: target: no line matches /creativeatmosphere:thermometer/; target: target: no line matches /creativeatmosphere:thermometer/; no line matches /7886, 121, 5 has the following block data: (1?\d/2[0-5])(\.\d+)?f/; no line matches /7884, 122, 15 has the following block data: \d+(\.\d+)?f/; open look 1: CQ-ATM-11: housing, half dial and needle on every gauge shot; outside needle down, hut needle near horizontal or up, outside needle up after the campfire (third Temp read above the first); the *_look shots: WTHIT "Temperature: level (number)" and Create's hover box "Thermometer", "Temperature: number", "Comfort: level", numbers as the Temp reads |
| CQ-CFR-02 | PASS | 6 checks passed |
| CQ-JW-03 | LOOK | open look 1: each Grape Planting page: all lines inside the page box, none cut off, no overlap with the slots |
| CQ-MG-52 | PASS | 6 checks passed |

#### 8.6.2 Own launches (04:42 to 04:49)

| ID | Result | Evidence |
|---|---|---|
| CQ-TT-04 | PASS | 4 checks passed |
| CQ-RPI-94 | BATCH-FAULT | reclassified from FAIL: runner F, 2026-12-19, not simple (doc and code disagree): the row and creative_compat.md 6 (Carry-over) / raspberry_pie.md say Compat carries fleetFootedFov into creativecompat-common.toml; since the Atmosphere split the carry is Creative Atmosphere's MovedKeys.carryFleetFooted into creativeatmosphere-common.toml, and it skips when that file already has [fleet_footed], which the carried creativeelements-common.toml section always gives in this pack; no code removes the key from Raspberry Pie's file; shell exit 1: ; boot log: no line matches /\[swaps\] config \[effects\] fleetFootedFov = 0\.5 carried over from solraspberrypie-client\.toml to creativecompat-common\.toml \[fleet_footed\] fov/; open look 1: shots: the sprint_jump view is only slightly wider than sprint_ground (fov 0.5 = half the Fleet-Footed shift); the feel is the owner's live check (CQ-RPI-76) |
| CQ-CCB-03 | FAIL | product: without JEI, creativeatmosphere:kubejs/clothing_tooltips.js#49 and jei_hidden_technical.js#5 throw ReferenceError "JEIEvents" is not defined (Atmosphere marks JEI optional); perf/runs/r1219/client/ccb03/evidence/jeievents_lines.txt |

#### 8.6.3 Pairs (05:05 to 05:28; CQ-OV-03 is r1219ff)

| ID | Result | Evidence |
|---|---|---|
| CQ-TSY-01 | LOOK | open look 1: page through the JER villager category (widget from the `widgets` read, or by hand from the shots): Butcher with the six Barbeque's Delight seasonings and 64 salt at level 1; Mechanical Engineer, Hydraulic Engineer, Chef, Cleric as in economy/trades.js; Wandering Trader the pack list |
| CQ-IP-64 | BATCH-FAULT | reclassified from FAIL: runner F, 2026-12-19, stale row: it expected a non-operator in creative to see no operator items; item_physics.md IP-64 and 8 History (2026-12-13, R51 Q6): creative players see them anywhere, also on a dedicated server; the server deop said 'not an operator' and all four items listed in creative, as documented; rewritten to the doc's order (cycle 1), rerun; jei_search: jei_search: /minecraft:command_block\b/ matched: "command block" n 4 first minecraft:chain_command_block,minecraft:command_block,minecraft:command_block_minecart,minecraft:repeating_command_block; jei_search: jei_search: /minecraft:barrier\b/ matched: "barrier" n 6 first davebuildingmod:stripedblock,davebuildingmod:strippedblock_horizontal,davebuildingmod:stripedblock_middle,ftbquests:barrier,ftbquests:stage_barrier,minecraft:barrier; jei_search: jei_search: /create:creative_motor\b/ matched: "creative motor" n 1 first create:creative_motor; jei_search: jei_search: /minecraft:debug_stick\b/ matched: "debug" n 6 first ae2:debug_card,yuushya:debug_stick_item,powergrid:debug,citadel:debug,immersivepetroleum:debug,minecraft:debug_stick; jei_search: jei_search: /minecraft:command_block\b/ matched: "command block" n 4 first minecraft:chain_command_block,minecraft:command_block,minecraft:command_block_minecart,minecraft:repeating_command_block; jei_search: jei_search: /minecraft:debug_stick\b/ matched: "debug" n 6 first ae2:debug_card,yuushya:debug_stick_item,powergrid:debug,citadel:debug,immersivepetroleum:debug,minecraft:debug_stick; open look 1: CQ-IP-64: creative_not_op and creative_deop list no command blocks, creative_op does |
| CQ-RPS-02 | PASS | runner F, 2026-12-19, text (45 checks pass, as r1124w7): 'Unknown recipe: solapplepie:food_book' (Apple Pie's book recipe gone); book crafts read Diet Log, Liquid Diet Log and Food Dictionary; Controls entry not read here |
| CQ-RPS-09 | LOOK | open look 1: pickers: Regeneration I at 5 and 9 (gone from 13, flat Regeneration at 10), Jump Boost I, Luck I (gone from 17.5 up), Night Vision, Water Breathing, Fire Resistance, Jump Boost II as they unlock; Speed, Haste and Strength in no picker shot; nothing_eaten pages: the diversity icon is a vanilla seed (or rotten flesh / spider eye); div50 pages (Overview, Diet Ladder, Milestones): unlock icon an awkward potion, permanent-buff icon a diamond, slot icon an item frame; owner by hand on the div50 Overview page: hovering the Adjustment meal reads "This meal: 50" (its Full meal line the entry's own value), the same as the current diversity (raspberry-pie-publish #35, fixed 2026-11-25) |
| CQ-RPS-14 | LOOK | open look 1: after_drop3: slots 1 and 2 keep their effects, slot 3 empty and grayed; drop3_confirm lists slot 3 and its effect as lost, counts the lowered Adjustment entry in the foods-age-out line (not 0) and shows it with its icon marked as lowered (owner ruling N2, 2026-11-28); changed pages: the 5 oldest of the 17 foods gone from the Last meals grid and the history, E1 - E2 = what they gave (change1_confirm); death pages: grid and history empty; E3 = apple's full value (0.51; Apple Pie's own 0.52 shown rounded down) (an aged-out food counts in full again) |
| CQ-RPS-15 | LOOK | open look 1: nothing eaten, so every food is uneaten: hardest pages start with the enchanted golden apple (10), golden apple (4), then the 2s (cooked beef and porkchop before golden carrot: more hunger first), then the 1.0 foods by hunger; easiest pages the reverse by base diversity; diet_log_width: the Diet Log about 25% wider than the plain book (same as before); the grep shows HARDEST after EASIEST in the comment and the allowed values; tasted_page is the Already Tasted page (bread among its foods); tasted_hover shows the first food's tooltip (name, diversity, an Eaten line) like Not Yet Tried does |
| CQ-OV-03 | FAIL | slot_item: slot_item: no line matches /creativedelight:cookie_dough/; open look 1: OV-14: the GUI shows the slots and the cookies after the bake; the Baking page lists the oven recipes |

#### 8.6.4 r1219ff client launch (04:49 to 04:53)

| ID | Result | Evidence |
|---|---|---|
| CQ-CM-33 | LOOK | open look 1: jei_storagedelight: Storage Delight blocks in wood order, oak first, bamboo last, each half cabinet right after its cabinet |
| CQ-MG-20 | LOOK | open look 1: jei_chimpanzee and jei_neapolitan: no chimpanzee spawn egg or head; the chimpanzee banner pattern is there |
| CQ-POT-02 | LOOK | open look 1: workbenches_front and workbenches_top: poppy, oak sapling, fern, lilac each in the bench's small pot at about 2/3 size, turned with the bench's facing (north, east, south, west), the fern green; the fifth bench empty; workbenches_after_reload: the same four plants drawn |

#### 8.6.5 Reruns (fix cycles 1 and 2, 04:54 to 05:38)

BF-FIX cycle 1: CQ-ATM-11, CQ-DCM-01, CQ-FO-61, CM-10, CQ-FF-10, CQ-PS15-06, CQ-RPS-16, CQ-IP-64, CQ-OV-03; cycle 2:
CQ-ATM-11, CM-10, CQ-FF-10 (causes in section 7). Newest verdict per id:

| ID | Result | Evidence |
|---|---|---|
| CQ-DCM-01 | BATCH-FAULT | reclassified from FAIL: runner F, 2026-12-19, second fault after one fix, not simple: cycle 1 swapped the timed-out 'screen jei_recipes:create:potion' for jei_search '@create potion', which read n 0 (the empty search n 20808, items first); whether jei_search counts fluid ingredients, and the right search for Creative Brewing's per-potion create:potion stacks (potion_fluid_jei.js), is unproven; wool and asphalt tooltip reads pass; left for a rewrite; jei_search: jei_search: no line matches /create:potion/; open look 1: pack tooltip lines on the wool (the tooltip_text READ lines), asphalt flavour text stripped; create:potion shows in the JEI fluid list; JEI order unchanged against the last capture |
| CQ-FO-61 | LOOK | open look 1: WTHIT reads "Powdered Sugar" with mod Creative Delight (not "Snow Block" / Minecraft); powder snow unchanged |
| CM-10 | LOOK | open look 1: CM-10: composter_polymorph shows the Polymorph button with Spruce Composter first, then Composter (open its list by hand if collapsed) |
| CQ-FF-10 | LOOK | open look 1: CQ-FF-03: pizza_placed and pizza_bitten show the cheese pizza art (no missing texture), the bitten state with slices gone |
| CQ-PS15-06 | LOOK | open look 1: salt_melt_recipe: a crafting recipe from 2 salt dust and 2 rock salt (plan_post_scratch_1115.md B6) |
| CQ-RPS-16 | PASS | 36 checks passed |
| CQ-ATM-11 | LOOK | open look 1: CQ-ATM-11: housing, half dial and needle on every gauge shot; outside needle down, hut needle near horizontal or up, outside needle up after the campfire (third Temp read above the first); the *_look shots: WTHIT "Temperature: level (number)" and Create's hover box "Thermometer", "Temperature: number", "Comfort: level", numbers as the Temp reads |
| CQ-IP-64 | PASS | runner F, 2026-12-19, text: all 46 checks pass; every jei_search check in the doc's order (item_physics.md IP-64, R51 Q6): non-operator survival none of command block, barrier, creative motor, debug stick; creative all four; survival none; op all four; deop none |
| CQ-OV-03 | LOOK | open look 1: OV-14: the GUI shows the slots and the cookies after the bake; the Baking page lists the oven recipes |
| CQ-CCB-03 | PASS | rerun after the fix (05:44, `perf/runs/r1219/client/ccb03r/`): creativeatmosphere 1.0.0+32407b7b6 guards its JEIEvents calls; the bare no-JEI client loads both scripts, no JEIEvents, jei_order or NoClassDefFound error; only ERROR "Failed to get filter section from pack kubejs" (the emptied bare kubejs pack) |

#### 8.6.6 Totals (newest verdict per id)

| List | Ids | PASS | FAIL | BATCH-FAULT | OWNER (hand look) | LOOK (shots, owner) |
|---|---|---|---|---|---|---|
| r1219 client_list.txt | 140 | 20 | 0 | 3 (CQ-LCA-01, CQ-RPI-94, CQ-DCM-01) | 13 | 104 |
| r1219ff client list + pair | 4 | 0 | 0 | 0 | 0 | 4 |

Hand looks (OWNER): CQ-FTH-32, -35, -46, -50, -54, -55, -56, -63, CQ-GF31-01, -05, CQ-RW-23, CQ-SPC-01, CQ-UI-03.
Batch faults left (not simple): CQ-LCA-01 (71 against 68 compartment textures: doc and code disagree, owner question
since r1210c), CQ-RPI-94 (the fleetFootedFov carry moved to Creative Atmosphere; creative_compat.md and raspberry_pie.md
still name Compat, and the carry skips when [fleet_footed] exists), CQ-DCM-01 (second fault after one fix: how to read
create:potion in JEI's ingredient list). Product FAIL CQ-CCB-03 (Atmosphere's JEI scripts without a JEI guard) fixed by the orchestrator (`Platform.isLoaded('jei')` guards, also in tools/item_physics_audit.py; jar installed 2026-12-19 05:43): rerun PASS.

### 8.7 r1219 summary (finish doc pass, 2026-12-19)

Newest verdict per id of 8.5 and 8.6; `perf/runs/r1219/` and `perf/runs/r1219ff/`.

| Drive | Ids | PASS | FAIL | BATCH-FAULT | OWNER | LOOK |
|---|---|---|---|---|---|---|
| r1219 server (8.5.8) | 100 | 89 | 4 (SQ-SPFX-06, SQ-DA-01, SQ-BRA-03, CSW-93) | 2 (SQ-MS-01, CSW-231) | 4 (LOOT-15, CSW-229, FBB-39, SQ-EFB-09) | 1 (SQ-MDP-05) |
| r1219 client (8.6.6) | 140 | 20 | 0 | 3 (CQ-LCA-01, CQ-RPI-94, CQ-DCM-01) | 13 | 104 |
| r1219ff client + pair (8.6.4, 8.6.6) | 4 | 0 | 0 | 0 | 0 | 4 (CQ-CM-33, CQ-MG-20, CQ-POT-02, CQ-OV-03) |

Product FAIL CQ-CCB-03 (Atmosphere JEI scripts without a guard) was fixed in-run and passed the rerun (`creative-split #23`).

The seven r1219 build rows ([build_rows.csv](../../perf/runs/r1219/build_rows.csv)) and `creative-split #23`. Tests named
by a row's `queue` that no r1219 list ran (CQ-GAP-02, SQ-GAP-08, SQ-OM-05, SQ-OM-06, SQ-MG-16, SQ-MG-24) are not counted.

| Row | r1219 result | Status |
|---|---|---|
| `alcohol/vineryport #26` (grape planting page sized from its text) | CQ-JW-03 LOOK (owner: lines inside the page box) | Testing |
| `gameplay/misc #2` (signal smoke from coal and charcoal blocks, tooltip) | SQ-CFR-09 PASS, CQ-CFR-02 PASS; hay bale ruling in section 11 | Testing |
| `potions/potions #8` (ruled parts only) | SQ-EFX-19 PASS, SQ-EFX-20 PASS; ladder rungs and Stimulation in section 11 | Testing |
| `jei/jei-ordering #8` (knives by dimension) | SQ-JO-01 PASS | Testing |
| `ui/effects #1` (11 effect descriptions) | SQ-EFX-21 PASS | Testing |
| `merges/materials #1` (cardboard sheet merged) | SQ-MG-67 PASS | Testing |
| `merges/materials #2` (rope renames, tooltips, recipe) | SQ-MG-66 PASS, CQ-MG-52 PASS; rope arrows in section 11 | Testing |
| `creative-split #23` (Atmosphere JEI guard) | CQ-CCB-03 FAIL, fixed in-run, PASS on the rerun | Complete |

Rows set Complete by the r1219 finish pass (all tiers `+`, every id passed, no open look): `creative-split #23`,
`temperature #45`, `temperature #110`, `mob-and-block-tweaks #17`, `biomes #26` (each has a log line "r1219 finish
pass"). Rows with only `+` tiers kept Testing for an open owner look: `temperature #112` (CQ-CMP-14), `mod-integration #195`
(CQ-VH-23), `mod-integration #199` (R104 D128 not built, pinned).

## 11. Owner questions (collected at the finish doc pass, 2026-12-18)

Each is a doc and code disagreement or a design choice the runners could not rule; none was fixed by guessing. Answers
go to the plan's decisions file or the row named.

| Id | Question | Evidence |
|---|---|---|
| CSW-96 (`temperature #81`) | Should witch hats cut Instant Damage? `WitchHats.isTick` (4a80a8053, 2026-12-12) treats `DamageSource.MAGIC` as poison or wither tick damage, so `onHurt` skips a 6-damage `/effect give instant_damage`; c96a, b, c all read health 14 (run notes, CSW-96 bullet; 8.1) | 8.1 row CSW-96 |
| SQ-OV-02 | oven.md OV-18 says 2 honey bottles in one slot, `baking.js` takes 1 bottle + 1 honeycomb; which is right? Honey cake bottle return also needs a hand check | 8.1 row SQ-OV-02 |
| CSW-226 | Full leather at 60 reads 74.99 in code, writeup says 67.5 | 8.1 row CSW-226 |
| CSW-228 (`temperature #102`) | Soul sprout points drain but the body never moves: the 3 s drift pulls back the 2 points a 3 s step adds; cold_sweat.md CSW-228 and CS-195 say "10 in all on top of its drift". Fix the code (drift ordering, `BodyTemperature.soulSproutSecond`) or the doc? | 8.2 row CSW-228 |
| EF-42 | Villager Toxin after a puffed pufferfish never seen in two runs (effects.md EF-42); product or doc? Bee, lionfish and rattlesnake hits are unproven (rewrite pass) | 8.2 row EF-42 |
| CSW-94 | `acclimation_max` is 45 on villagers (`villagerAcclimation` 45 in MobParams and the Elements toml), cold_sweat.md says 30 | 8.3 row CSW-94 |
| CSW-98 | cold_sweat.md CSW-98 still describes the old cold-only gear; code and user_checks.md follow CS-121 and CS-175 (every piece in every biome). Update the doc? | 8.3 note |
| CSW-240 | cold_sweat.md says `probabilityOfRareIce` 300; the mod's maximum is 256 and 300 fails the world load. Correct the doc to 256? | 8.3 row CSW-240 |
| CSW-22 | Cave sampling: every y-60 column of the 5 plains samples is a Terralith cave biome and no lush_caves cell is stored; fixed-seed spots, or drop the lush and y-60 checks? | 8.3 row CSW-22 |
| `pillagers #11` | Spawn box pools (spawn_boxes.json) name only vanilla illagers and the ships' vanilla spawners are filtered; which modded types join which pools? | section 2, Misc build agent bullet |
| `engineering-recipes #6` | IE crash after `/reload` (`Empty array?`): cause is KubeJS `IngredientTagValueMixin` while `RecipesEventJS.instance` is set; proposed Creative Compat mixin deferring `ArcRecyclingCalculator$1` listeners needs Java and a jar rebuild. Build it? | todo.csv row `engineering-recipes #6` log (2026-12-18 diagnosis) |
| CSW-229 | cold_sweat.md says four Felsic pieces bring you to 25; Felsic is in the epic family and the code pulls to 50. Fix the doc to 50, or move Felsic out of the epic family? | [rewritten_after_r1218.csv](../../perf/runs/r1219/rewritten_after_r1218.csv) row CSW-229 (found in the r1219 rewrite pass) |
| CSW-93 (`temperature #78`, r1219) | Mobs stay one level short of cold_sweat.md CSW-93 at every stage in an open pen (zombie cold, warm, hot, never freezing or burning; creeper chilly, never cold) with World 4.6 and 94.6. Fix the stage thresholds in code or the doc? | 8.5.4 row CSW-93 |
| SQ-MS-01 (MS-02) | Plain `/dumpall` runs 22 dumps without `/dumpspawns` since 2026-11-22 (it needs `/dumpall full`); mob_spawns.md and MS-02 say it runs. Fix the doc or put `/dumpspawns` back in plain `/dumpall`? | 8.5.1 row SQ-MS-01 |
| SQ-BRA-03 (`gameplay/blockrunner #2`) | 104 walkable blocks have no BlockRunner tier: 101 Create: Vibrant Vaults (shipping containers, item vaults) plus pack iron window, pane and hatch blocks. Tier them (which tier), or exempt them? | 8.5.4 row SQ-BRA-03 |
| SQ-SPFX-06 (`mod-updates #3`) | 13 item_dict ids of loaded mods are missing at boot: `quark:soul_compass` and 12 `everycomp:hc/botania/*` (dreamwood, livingwood furniture). Drop them from the dict? | 8.5.2 row SQ-SPFX-06 |
| SQ-DA-01 (`dishes/ocean #1`) | The guardian table gave no prismarine shard in 5 rolls (8 crystals, 3 shells; r1212w3 had 9 shards). Cause unknown: table edit, mod update or a roll quirk; investigate? | 8.5.2 row SQ-DA-01 |
| SQ-TIE-01 | Census baseline (perf/wgp, 2026-12-02) predates the 2026-12-16 sky island biome tags; 6 sky structures differ by 1 to 3. Re-baseline now or after the next worldgen change? | 8.5.5 row SQ-TIE-01 |
| CQ-LCA-01 | The log builds 71 compartment textures, the doc says 68 (open since r1210c). Which is right? | 8.6.6 |
| CQ-RPI-94 | The `fleetFootedFov` carry moved to Creative Atmosphere; creative_compat.md and raspberry_pie.md still name Compat, and the carry skips when [fleet_footed] exists. Fix the docs or move the code back? | 8.6.6 |
| CQ-DCM-01 | How to read Creative Brewing's per-potion `create:potion` stacks in JEI (`jei_search '@create potion'` reads 0): rewrite the row with a different probe, or accept an owner look? | 8.6.5 row CQ-DCM-01 |
| `merges/materials #2` | Rope arrows "take the surviving rope": which of the four ropes that stay (Farmer's Delight, Supplementaries Rope Netting, Beautify Twine, Create) do rope arrows take (item_merges.md, MG-52)? | build_rows.csv row `merges/materials #2` |
| `gameplay/misc #2` | The hay bale rain check (the row's scope names hay bales as rain-proof fuel) against the 2026-11-02 SIGNAL_FIRE ruling (hay bale kept as the signal-fire base, only coal and charcoal blocks added): should hay bales also be rain-proof fuel? | build_rows.csv row `gameplay/misc #2` |
| `potions/potions #8` | Ladder rungs and the Stimulation supers stayed open when the ruled parts were built; rule them? | build_rows.csv row `potions/potions #8` |

Doc lines corrected to a ruling in this pass (no question): cold_sweat.md CSW-78 (returns after the 9 s swap cooldown,
CS-136), CSW-230 (third day before Early Summer, CS-138), CSW-44 (netherite and Felsic read "Temperate clothing",
`temperature #121`; echo and dragon pieces were not read).
