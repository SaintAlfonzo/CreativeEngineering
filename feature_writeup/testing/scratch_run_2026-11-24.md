# Scratch run 2026-11-24: r1124fx (failed rows with changed jars, then the publish gate and newest rows)

Owner priorities via the main session creativeengineering2-19 (orchestrator), skill `scratch-test` part B: (1) failed
rows whose jars changed or whose row text was reviewed since they failed, (2) the Wave 1/2 publish gate (Creative
Common, Creative Compat, Raspberry Pie; a later runner, after the wave 1/2 carve), (3) the newest rows until the owner
says stop. Results in `perf/runs/r1124fx*/`.

## 1. r1124fx phase 1: failed rows with a changed jar

Bulk model, scope = this phase. Runner: runner-1 for creativeengineering2-19. Judging by scratch-judge agents.
Perf capture on (session `r1124fx`).

### 1.1 Scope

- Taken: `perf/runs/r1124fx/phase1_plan.json`, 132 rows in 52 rows files, 59 drive steps (from 142 ids in
  `phase1_ids.txt`: failed rows with a jar rebuilt or the row text reviewed after the failure).
- Not taken (orchestrator): draft rows, superseded rows, one client row.

### 1.2 Jars and preflight

| jar | `mods/` stamp at preflight (00:40) |
|---|---|
| creativecommon | 1.3.0+9af9e36c4.dirty-979dc2.2611240023 (mid-carve, another session; pinned per step) |
| creativecompat | 1.0.0+9af9e36c4.dirty-63b4d2.2611240023 (mid-carve, another session; pinned per step) |
| solRaspberryPie | 1.0.0 (mods/ 2026-11-24 00:24; mid-carve, another session; pinned per step) |
| creativedelight | 1.1.0+9af9e36c4.dirty-54ba2a.2611240023 |
| creativebrewing | 1.0.0+ac5d4ff23.2611232324 |
| creativecalendar | mods/ 1.0.0+2e68d8807.2611230027; build 1.0.0+9af9e36c4.2611240022 swapped in by prep_srv |
| creativeloot | mods/ 1.0.0+ac5d4ff23.2611232324; build 1.0.0+9af9e36c4.2611240022 swapped in by prep_srv |
| creativeworldgen | 1.0.0+e6004091.2611221216 |
| creativeengineering | 2.0.0+d97a2c9d.dirty-034823.2611221220 |
| creativedevtools | 1.0.0+ac5d4ff23.2611232324 |

- 00:37 RUNNER.md idle -> claimed (Run r1124fx). `session_role.py test`. `game_jvms.sh` empty; `df -h /` 56 GB free.
- `check_all.py --fast`: 43 run, 0 failed.
- `jarstamp.py pending`: creativeCalendar, creativeLoot built, not installed (prep_srv swaps them in).
- Full-pack steps drop the 4 jars without a mod_sides.md row (DROPJARS chestbubblesrevived, kleeslabs, numarevive,
  prettybeaches; same as r1123cc/cd; the add-mod pass is the owner's).
- Perf session r1124fx open.

### 1.3 Steps

`qrun.py drive start r1124fx --plan-json perf/runs/r1124fx/phase1_plan.json` (state
`perf/runs/r1124fx/drive/state.json`); reruns via `perf/runs/r1124fx/rerun.txt`, skips in `drive/skip.txt`.

### 1.4 Run notes

- 00:45 pre-screen (`qprescreen.py --plan-json`): 59 steps, 35 likely on 31 rows. Fixed in the row steps (run default
  11, each lint-clean with its own selection):
  - captures moved into the row (the capturing rows are not in the selection): s1home `H` in SQ-MDP-14, SQ-MDP-16,
    SQ-VTD5-01, SQ-VTD8-01; the s1home summon in SQ-FDB-11; rhome `R` (with its forceload) in SQ-RSP-07; `FO` locate
    in SQ-HCS-03; `PL` locate in SQ-IWF-04; SQ-FGD-14 locates and pregenerates its four squares (DF, SW, TA, BI) as
    SQ-FGD-12 does.
  - forceloads added: SQ-WO-03, -04, -06, -08, -09, -34 (`30000 30000 30100 30040`); SQ-BRA-05 box widened to x 880
    (its fill starts at 890), SQ-BRA-06, -07 get the box (section 2 is its own step); SQ-PS15B-01 (`992 976 1231 1215`);
    SQ-PS15-14, SQ-PWG-82 (`1136 1850 1160 1915`); SQ-EF-05 (`2144 -2592` before its place structure); SQ-HH-228 (plus
    the hb1 bot if missing), SQ-HH-262 (SQ-HH-201's big forceload is not in the selection).
  - SQ-SPF-70 ruin_scatter locate waitlog names its target (risk finding).
  - Left as false positives (9): `locate` origins (SQ-EF-05, SQ-RD-26), a nether forceload read as overworld
    (SQ-SPD-08), a probe argument list (SQ-PTH-11), a bot `tp` (SQ-SPF-72), ids the dump lacks but that exist
    (minecraft:desert_pyramid structure, creativeworldgen:sky_island structure, minecraft:oak configured feature,
    `create:kjs_` recipe-id prefix). Stale rows not rewritten (run scope).

- 00:43 drive started detached (DROPJARS from `perf/runs/r1124fx/env.sh`, session runner-1): 75 steps, 160 rows
  (boot-phase setup rows joined), 0 skipped. Pace about 1.5 to 2 min per full-pack step, under 1 min per mod-set step.
- 01:20 judge-1 (scratch-judge) on steps 1 to 14 (18 rows): PASS 14, FAIL 2 (SQ-BRA-03, SQ-BRA-07), BATCH-FAULT 2.
  BF-FIX SQ-CBA-15: `port_chain instance` set runs creativeworldgen with `kubejs = probes`, so the pack's wild_crops
  data is absent and `[wild-crops] could not read` trips the TypeError grep -> filtered in the row; queued in
  rerun.txt. SQ-GLD2-03 BATCH-FAULT not simple: row greps `[golden values] 46`, log says 39 queued; golden_food.md
  says both 46 and 41 (honey bottle and milk bucket removed 2026-11-22): owner rules the count. No later planned row
  uses the same instance-set grep (CBB, CBO, CBP rows already passed).
- 01:58 judge-2 on steps 15 to 29 (34 rows): PASS 21, FAIL 7 (SQ-CDNS-11, SQ-EDL-04, SQ-HH-1232, -1273, -262, -1292,
  -227; all repeats of known findings or rows that expect a FAIL), BATCH-FAULT 4, INCONCLUSIVE 2 (SQ-CEN-05 boot-1
  chest absent in this step; SQ-CEQ-04 filling amount not printed). SQ-HH-228 PASS after the pre-run fix.
  BF-FIX SQ-CDJ4-08: old id incubation_additions:emu_nest -> creativedelight:emu_nest; queued.
  BF-FIX SQ-CM-01: Diet Log recipe is a shared use of every food -> `shared=[01]`; queued.
  BF-FIX SQ-CS-05: no forceload in the step (lived in SQ-CS-03/04) -> `forceload add 96 8 111 16`; queued.
  SQ-VTD8-01 BATCH-FAULT not simple: the step has no pre-boot vintagedelight-common.toml with remainderBuffer=false
  (needs a section `@@prep`), so the carry line never shows.
- 03:20 judge-3 on steps 30 to 45 (28 rows): PASS 8, FAIL 10 (SQ-JFP-01 to -04, SQ-LGM-07, SQ-POT-02, -04v, SQ-PTH-11
  repeats; SQ-POT-04 new symptom, SQ-IPO-02 truss read unverified), BATCH-FAULT 9, INCONCLUSIVE 1 (SQ-JFP-05: pump moves
  nothing in any JFP row). Pre-run fixes caused no failure.
  BF-FIX SQ-IWF-04: block_growths=false never set -> toml edit + restart in the row, restored at the end; queued.
  BF-FIX SQ-MCL-04: mobCapForceLevel=2 never set, no qa bot -> edit + restart, bot, restore; queued.
  BF-FIX SQ-PS15-07, SQ-PS15-01: expectations predate melting.md / salt.md (owner, 2026-11-17) -> rewritten from the docs; queued.
  BF-FIX SQ-PS15-14: Power Grid -19 jar not in srv mods (no PGJAR prep) -> `edit cp` of the gate jar + restart; queued.
  BF-FIX SQ-PS15B-01, -10, -12: section 1 server peaceful, summoned zombies discarded -> `difficulty normal`; queued.
  BF-FIX SQ-PST-10c: no player, forceloaded chunks get no random ticks -> bot s5pl spawned in the row; queued.
  SQ-PST-08, -09c, -11, -11b (PSU.qb, not in this run) likely have the same no-player fault: for a later rewrite pass.
- 05:15 judge-4 on steps 46 to 59 (planned 34: PASS 18, FAIL 5, BATCH-FAULT 8, HARNESS 1, INCONCLUSIVE 2; WO boot-phase
  setup 28: PASS 21, BATCH-FAULT 5, FAIL 1, INCONCLUSIVE 1). FAILs: SQ-FDB-11 (arrow kills drop no flesh or onion,
  new), SQ-MDP-14 (hopper under the copper pot pulls nothing, new), SQ-VP-08, SQ-NS-01, SQ-RFX-28 (repeats). SQ-RB-22
  HARNESS (no such recipe, repeat). INCONCLUSIVE SQ-FGD-14 (truffle dirt in terralith:haze_mountain: owner or biome tag
  check), SQ-RFX-02 (recipe dump diff needs an explanation pass). No pre-run fix caused a failure.
  BF-FIX SQ-PWG-82: source board built by unselected SQ-PWG-76 -> `zpwg9 board` in the row; queued.
  BF-FIX SQ-RSP-07: reject matched the remainder_buffer slot -> expect the empty kettle Inventory; queued.
  BF-FIX SQ-VTD5-01: pizza slices x4 -> x8 (changelog); queued (TNT not exploding still unproven).
  BF-FIX SQ-SPF-71: no bot qa or PL in its step -> self-contained setup; queued.
  BF-FIX SQ-WO-34: no bot G in boot 5 -> spawned in the row; queued.
  SQ-FDB-11 pumpkin expectation 4 -> 8 slices (changelog) and queued as a second look.
  Not simple: SQ-VP-03 (shared vintage_probe flags the salting mixes, salt.md S5), SQ-WO-04, -06 (tired sleep within
  the 2400-tick warp; needs a probe or config change). WO A2 setup rows lack the r1115 `pace 0.2`.
- 06:39 main drive done, 75/75 steps. 06:40 rerun drive r1124fxr started on `perf/runs/r1124fx/rerun.plan.json`
  (19 ids from rerun.txt, 13 sections; 52 rows with the WO boot-phase setup rows joined).
- 06:45 judge-5 on steps 60 to 75 (18 worldgen/long rows): PASS 2 (SQ-WO-35, SQ-RD-10), FAIL 3 (SQ-CWG-10
  build_deploy dry run: 7 kubejs files without a KUBEJS_CLASSES rule (repeat) and the 4 unlisted jars; SQ-SPF-70
  ruin_scatter overhangs, repeat of 2026-11-06; SQ-GFB-02 96 falling blocks, repeat), BATCH-FAULT 5, INCONCLUSIVE 7
  (SQ-CDM2-02, SQ-NEST-02, SQ-BLC-01, SQ-TER-06 sample too small, repeats; SQ-SPF-72 bot not lifted by Forgiving
  Void; SQ-TER-01 50 tagged vs 109 earlier, owner baseline; SQ-HCS-03 9 nests, about 20 expected on the forest
  share), OWNER 1 (SQ-META31-04 client look).
  BF-FIX SQ-EF-05: the pre-run forceload got 3 s, place still "not loaded"; ocean positions not forceloaded -> sleep 20
  and forceloads for all three places; queued in rerun2.txt.
  BF-FIX SQ-HH-304: forceload box 272 chunks (over 256) and a countset printed after the row -> 240-block boxes and a
  waitlog per countset; queued in rerun2.txt.
  BF-FIX SQ-RD-26: count boxes over the 262144-block verb limit -> z slices and a summing shell check; rerun2.txt.
  BF-FIX SQ-SB-04: bot qa spawned only in unselected SQ-SB-01 -> spawned in the row; rerun2.txt.
  SQ-HOP-06 not simple: no own steps, judged from SQ-HH-304's countsets in another step.
- 08:40 r1124fxr done (13/13 steps). judge-6 on its 19 ids: PASS 8 (SQ-CBA-15, SQ-PST-10c, SQ-CM-01, SQ-IWF-04,
  SQ-MCL-04, SQ-PS15B-12, SQ-PWG-82, SQ-RSP-07), FAIL 2 (SQ-PS15-07 one salt melt added no Damage; SQ-WO-34 gift gave
  oak_sapling x3 with saplingCount 1, new), BATCH-FAULT 9 (second faults, not fixed per default 11; causes in the
  verdicts for a rewrite pass): SQ-CDJ4-08 padded `Gave 1    [` regex; SQ-CS-05 still no player for random ticks;
  SQ-PS15-01 state=air count 6 not 4 (post-tick lines); SQ-PS15-14 source board only SQ-PWG-76 builds; SQ-PS15B-01,
  -10 zombies burn in daylight after `difficulty normal`; SQ-FDB-11 step peaceful; SQ-VTD5-01 TNT never ticks (no
  player/forceload); SQ-SPF-71 census printed nothing.
- 08:41 rerun drive r1124fxr2 started on rerun2.plan.json (SQ-EF-05, SQ-HH-304, SQ-RD-26, SQ-SB-04).

- 09:06 r1124fxr2 done (4/4). judge-7: SQ-EF-05 BATCH-FAULT (second fault: forceloaded chunks not full after 20 s
  under heavy worldgen; needs pregen before the places), SQ-HH-304 FAIL (wild_hops 0 at two 256-chunk sites, columns
  skipped 0), SQ-RD-26 FAIL (jungle wild bell peppers and coffee 0, savanna cotton 0), SQ-SB-04 FAIL (no evoker,
  illusioner at the meta pillager_tower_siege; T&T control tower spawns fine). HH-304 and RD-26 together suggest
  wild crops are not generating in the full pack: first thing for the next session.
- 09:10 perf session r1124fx stopped; summary `perf/sessions/r1124fx/summary.md`. All JVMs stopped (`game_jvms.sh` empty).

### 1.5 Final verdicts

Results in `perf/runs/r1124fx/sNN_res` (main drive), `perf/runs/r1124fxr/` (rerun 1) and `perf/runs/r1124fxr2/`
(rerun 2); `qrun.py table` on them prints the per-row table. A rerun verdict replaces the main-drive one.

132 planned rows: PASS 71, FAIL 31, BATCH-FAULT 16, INCONCLUSIVE 12, OWNER 1 (SQ-META31-04 client look), HARNESS 1
(SQ-RB-22, "no such recipe", repeat). Not run: CQ-CCB-03, CQ-TD-06 (client), SQ-SALT-01, SQ-SB-03 (not in the plan).

- FAIL: SQ-BRA-03, -07, SQ-CDNS-11, SQ-CWG-10, SQ-EDL-04, SQ-GFB-02, SQ-HH-227, -262, -304, -1232, -1273, -1292,
  SQ-IPO-02, SQ-JFP-01 to -04, SQ-LGM-07, SQ-MDP-14, SQ-NS-01, SQ-POT-02, -04, -04v, SQ-PS15-07, SQ-PTH-11, SQ-RD-26,
  SQ-RFX-28, SQ-SB-04, SQ-SPF-70, SQ-VP-08, SQ-WO-34.
- BATCH-FAULT (rewrite pass; causes in the verdict files and the notes above): SQ-CDJ4-08, SQ-CS-05, SQ-EF-05,
  SQ-FDB-11, SQ-GLD2-03, SQ-HOP-06, SQ-PS15-01, -14, SQ-PS15B-01, -10, SQ-SPF-71, SQ-VP-03, SQ-VTD5-01, SQ-VTD8-01,
  SQ-WO-04, -06.
- INCONCLUSIVE: SQ-BLC-01, SQ-CDM2-02, SQ-CEN-05, SQ-CEQ-04, SQ-FGD-14, SQ-HCS-03, SQ-JFP-05, SQ-NEST-02, SQ-RFX-02,
  SQ-SPF-72, SQ-TER-01, SQ-TER-06.

## 2. r1124nw phase 3: newest server rows

Bulk model, scope = this phase. Runner: runner-2 for creativeengineering2-19. Judging by scratch-judge agents. Perf
capture on (session `r1124nw`). Results in `perf/runs/r1124nw/`.

### 2.1 Scope

- Taken: `perf/runs/r1124nw/plan.json` (from `perf/runs/r1124fx/phase3_ids.txt`, 71 ids: sections dated 2026-11-21 or
  later, never / failed / jar-changed / stale), 69 rows in 26 drive steps.
- Not taken: SQ-FO-18, SQ-RFX-34 (draft); gate codes CC13, CMP, RPS, RPI (except SQ-RPI-14 in RP.qb), CPP, SMK and
  client rows (orchestrator).

### 2.2 Jars and preflight

| jar | `mods/` stamp at preflight (09:20) |
|---|---|
| creativecommon | 1.3.0+16c9e8ace.dirty-b5ca75.2611240104 (mid-carve, another session; pinned per step) |
| creativecompat | 1.0.0+16c9e8ace.2611240057 (mid-carve, another session; pinned per step) |
| solRaspberryPie | 1.0.0+9af9e36c4.dirty-5e614f.2611240022 (mid-carve, another session; pinned per step) |
| creativedelight | 1.1.0+16c9e8ace.dirty-078aab.2611240103 |
| creativebrewing | 1.0.0+ac5d4ff23.2611232324 |
| creativecalendar | mods/ 1.0.0+2e68d8807.2611230027; build 1.0.0+16c9e8ace.2611240057 swapped in by prep_srv |
| creativeloot | 1.0.0+16c9e8ace.dirty-68c76a.2611240102 |
| creativeengineering | 2.0.0+0f78d9277.2611240050 |
| creativeequipment | 1.0.0+933fe3b20.dirty-0fe1fd.2611231840 |
| creativeworldgen | 1.0.0+e6004091.2611221216 |
| creativedevtools | 1.0.0+ac5d4ff23.2611232324 |

- 09:18 RUNNER.md idle -> claimed (r1124nw runner-2); the driver rewrote the `Run:` line at start. `session_role.py
  test`. `game_jvms.sh` empty; `df -h /` 30 GB free.
- `check_all.py --fast`: 43 run, 1 FAIL `test_prefix_lint` (SQ-FCK-20, -21 defined twice in FCK.qb, lines 577/627 and
  1224/1231: another session's uncommitted queue edit; FCK not in this run; not fixed here).
- `jarstamp.py pending`: creativeCalendar built, not installed (prep_srv swaps it in).
- Full-pack steps drop the 4 jars without a mod_sides.md row (DROPJARS in `perf/runs/r1124nw/env.sh`, same as r1124fx).

### 2.3 Pre-screen and stale review (before the first boot)

`qprescreen.py --plan-json`: 22 likely on 9 rows, 51 stale. Reviewed by three helper agents (one owner per .qb) and the
runner; after it 0 likely, 0 stale, lint clean.
- Dead ids, newer than the dumps (all in the installed jars or tags built at load): `@absent` added in SQ-FF-17, -18,
  -20, -23, -26, -27, -31 and SQ-CEN-09.
- SQ-RFX-35: the two Create Central Kitchen tooltip mixins are client-only (`client` list of creativedelight.mixins.json),
  never applied on a dedicated server; pass now the six common mixins, the `grep -c` step a per-name count loop.
- SQ-RFX-33: look line names the composter move to `creativedelight:` (W2-9) and the box move to Engineering.
- SQ-RE-46: golden and gilded milk bucket removed (owner, 2026-11-22): its expect became a reject. Doc finding:
  `creative_delight_drinks.md` 273, 277 still describe the golden milk bucket.
- GSH section `@@sources` path follows glm_entries.json to Compat.
- Reviewed unchanged (`@reviewed 2026-11-24`): the other SQ-FF, SQ-GSH, SQ-SNP, SQ-LOOT-13, SQ-SMO, SQ-MJ, SQ-RE, SQ-FO,
  SQ-EN-25, SQ-RM-15, SQ-RW-32, SQ-CP-04, SQ-GR-45, SQ-RPI-14 (source changes were namespace moves, literal -> dict key
  sweeps, comment reflows or generated blocks).

### 2.4 Run notes

- 09:27 perf session r1124nw open; drive started detached (`qrun.py drive start r1124nw --plan-json
  perf/runs/r1124nw/plan.json --session runner-2`, DROPJARS from env.sh): 26 steps, 69 rows, 0 skipped. ETA 12:17.
- 09:47 steps 1 to 7 done (19 rows). 09:50 drive died during step 8's boot (FF.qb section 7): driver, server and perf
  collector gone with no crash report, hs_err or kernel OOM line. Cause (user journal 09:50:52): systemd-oomd killed the
  whole editor scope the session runs in (13652 processes); the driver, its server and the collector lived in that
  cgroup (setsid does not leave it). Found 18:55 by the orchestrator.
- 18:55 step 8's half boot moved to `perf/runs/r1124nw/s07_dead_0950` (discarded). A first `drive resume` (setsid) was
  stopped by the runner after the cause was found (it marked step 8 failed at prep; its server stopped cleanly);
  18:57 resumed as systemd user units outside the editor scope: `r1124nw-drive` (`qrun.py drive resume r1124nw`,
  DROPJARS as before) and `r1124nw-perfcollect` (perf collector, same session dir). Gotcha for gotchas.md: start long
  drives with `systemd-run --user`, not setsid, so an oomd kill of the editor does not take the run.
- 18:59 step 8 done on the resumed drive (FF section 7, 7 rows).
- judge-1 (scratch-judge) steps 1 to 7, 21 rows: PASS 14, FAIL 3, BATCH-FAULT 4.
  - FAIL SQ-CM-38: pumpkin pie on a Warped Composter accepted, not consumed, level stays 0 (TODO `composting #9`).
  - FAIL SQ-CM-41: acacia composter burns as fuel but the furnace smelts nothing (TODO `composting #10`).
  - FAIL SQ-FF-23: the three muffin and cupcake `*_sequenced_assembly` recipes do not exist (cd_food.js `muffinBake`
    `F.assemble`, runs only when `global.fluid.t_milk` is set); flour regex also corrected; rerun queued.
  - BF-FIX SQ-CM-37: no rdetail step for the ingredient look -> rdetail of the spruce shaped and shapeless recipes added.
  - BF-FIX SQ-DRK-09: `makes` regex field order (result before serializer) -> swapped.
  - BF-FIX SQ-DRK-11: bottle checked in the main hand, drink code gives it to the inventory -> `pbot inv` check for
    `glass_bottle*3`.
  - BF-FIX SQ-EN-25: `cdevtest uses` has no `max=` and no result field -> `makes` on the twisted button and pressure plate.
  - Reruns queued in `perf/runs/r1124nw/rerun.txt`: SQ-CM-37, SQ-DRK-09, SQ-DRK-11, SQ-EN-25, SQ-FF-23.
- 19:22 step 16 done. judge-2 (scratch-judge) steps 8 to 16, 24 rows: PASS 20, FAIL 1, BATCH-FAULT 1, LOOK 2 (owner,
  client).
  - FAIL SQ-FF-26: no orange cranberry muffin (or carrot muffin) `*_sequenced_assembly` recipe, only the baking one;
    same cause as SQ-FF-23 (cd_food.js `muffinBake`, `F.assemble` behind `t_milk`); TODO `baking/baked-goods #2`, `#30`.
  - BF-FIX SQ-FF-28: `rdetail vinegar_jar` matches recipe ids, not results -> `rdetail vinegar_from_apple`; rerun queued.
  - LOOK left for the owner (JEI, client): SQ-CP-04 (dirt slot cycles 8 blocks, podzol craft), SQ-GR-45 (dragon helmet
    3 loops, echo sword 500 mB); their server checks passed.
- 19:50 main drive done, 26/26 steps (the driver set RUNNER.md idle). judge-3 (scratch-judge) steps 17 to 26, 24 rows:
  PASS 15, FAIL 1, BATCH-FAULT 7, INCONCLUSIVE 1.
  - FAIL SQ-RE-40: the wooden cauldron refuses Hearth and Harvest's goat milk iron bucket (use PASS, level stays 0);
    3 of 4 iron scoops work. Suspect `WoodenCauldronBlock.java` (`FluidUtil.getFluidHandler`, that bucket has no fluid
    handler), creativeDelight farm/bucket. No TODO row yet.
  - BF-FIX SQ-POT-10: NBT printed with escaped quotes -> regex `PlantA:\\*"minecraft:poppy` (and PlantB).
  - BF-FIX SQ-RE-41: `mean=0.063` failed the non-zero lookahead -> `(?!0(\.0+)?\s)`.
  - BF-FIX SQ-RE-46: `cdevtest uses` has no `max=` -> removed from its 5 calls.
  - BF-FIX SQ-RFX-35: debug.log names mixins with a package prefix; the tobacco mixin applies only after a `canSurvive`
    call -> regex `(\S+\.)?` prefix, a tobacco block with a neighbor update before the count.
  - BF-FIX SQ-SMO-02: look had no evidence (bottle given to the inventory) -> `data get entity smo2 Inventory` plus an
    expect for `minecraft:glass_bottle`.
  - BATCH-FAULT, not simple (section `@@prep` shared): SQ-RE-44 needs `spawn-animals=true` on RE.qb section 2 (the
    summoned goat and cow were discarded; the drinks passed); SQ-SNP-04 needs `spawn-protection=16` on SNP.qb section 1
    (the non-op bot could pick the sack up at spawn-protection 0).
  - INCONCLUSIVE SQ-RFX-33: diffs against a stale `kubejs/exported` baseline (about 2026-11-17); needs a fresh
    `/dumpall` (TODO `publish-readiness #6`). Boot checks passed.
  - SQ-RPI-14 PASS at `83 rungs, 5 slots, 39 pool effects`; row text moved from 81/37 per raspberry_pie.md.
- 19:51 rerun drive r1124nwr started (systemd user unit `r1124nwr-drive`, `perf/runs/r1124nw/rerun_plan.json`, 11 rows
  in 10 steps: SQ-CM-37, SQ-DRK-09, -11, SQ-EN-25, SQ-FF-23, -28, SQ-POT-10, SQ-RE-41, -46, SQ-RFX-35, SQ-SMO-02).
- 20:15 rerun steps 1 to 8 done (step 8 rebooted once by the driver for the known Rhino tag-load flake). Pack changed
  mid-rerun: Creative Common 1.3.0+4fd51289e.dirty-10384c.2611242009 installed 20:12 (another session; steps 7 and 8
  on), Snow! Real Magic 6.5.4 put in `mods/` 20:14 (integration session, sides row present).
- 20:26, 20:36 rerun steps 9 (SQ-RFX-35) and 10 (SQ-SMO-02) failed, server not ready in 600 s: boot dies at mixin
  apply, `Mixin apply failed creativecompat.mixins.json:VanillaLightMeltMixin -> SnowLayerBlock: InvalidInjectionException
  @At("INVOKE") ... cannot inject` (Snow! Real Magic rewrites SnowLayerBlock). Finding for the Snow! Real Magic
  integration (Creative Compat `VanillaLightMeltMixin` vs that mod); logs kept in `perf/runs/r1124nwr/s08_srmcrash`,
  `s09_srmcrash`. Steps 9 and 10 resumed 20:37 on the run's known pack (DROPJARS adds `SnowRealMagic-*.jar`, unit
  `r1124nwr2-drive`).
- 20:41 rerun done (steps 9, 10 booted without Snow! Real Magic). judge-4 (scratch-judge) rerun steps 1 to 8 and the
  runner steps 9, 10: PASS 8 (SQ-CM-37, SQ-DRK-09, -11, SQ-FF-28, SQ-POT-10, SQ-RE-41, SQ-RFX-35, SQ-SMO-02), FAIL 1
  (SQ-FF-23, as expected), BATCH-FAULT 2 after one fix (not simple, rewrite pass): SQ-EN-25 (IE sawmill `rdetail` prints
  no `part=fields`, the fields look needs a capture or probe change), SQ-RE-46 (`uses` lines carry `alone=` between id
  and serializer; regex `id=\S+ alone=\S+ serializer=...`).
- 20:45 perf session r1124nw closed and reported (`perf/sessions/r1124nw/summary.md`); RUNNER.md released.

### 2.5 Final verdicts

69 rows (main drive, reruns counted once at their latest verdict): PASS 57, FAIL 5, BATCH-FAULT 4, LOOK 2 (owner),
INCONCLUSIVE 1. Tables: `qrun.py table perf/runs/r1124nw/s*_res` and `perf/runs/r1124nwr/s0*_res`.

- FAIL: SQ-CM-38 (TODO `composting #9`), SQ-CM-41 (`composting #10`), SQ-FF-23 and SQ-FF-26 (muffin sequenced
  assembly recipes missing; `baking/baked-goods #2`, `#30`), SQ-RE-40 (wooden cauldron refuses the Hearth and Harvest
  goat milk bucket; no TODO row yet).
- BATCH-FAULT (rewrite pass): SQ-EN-25, SQ-RE-46 (second fault after a fix), SQ-RE-44 (RE.qb section 2 needs
  `spawn-animals=true`), SQ-SNP-04 (SNP.qb section 1 needs `spawn-protection=16`).
- LOOK left for the owner (client JEI): SQ-CP-04, SQ-GR-45.
- INCONCLUSIVE: SQ-RFX-33 (needs a fresh `/dumpall` baseline, TODO `publish-readiness #6`).
- Other findings: Creative Compat `VanillaLightMeltMixin` crashes the boot with Snow! Real Magic 6.5.4 (installed 20:14);
  `creative_delight_drinks.md` 273, 277 still describe the removed golden milk bucket.

## 3. r1124p4 phase 4: next-newest server rows

Bulk model, scope = this phase. Runner: runner-3 for creativeengineering2-19. Judging by scratch-judge agents. Perf
session `r1124p4` (not opened yet). Results in `perf/runs/r1124p4/`.

### 3.1 Scope

- Taken: `perf/runs/r1124p4/plan.json` (from `perf/runs/r1124fx/phase4_ids.txt`, 91 ids: sections dated 2026-11-17 to
  2026-11-20, never / failed / jar-changed / stale; gate codes and client rows excluded), 87 rows in 31 drive steps.
- Not taken: SQ-BBQ2-08, SQ-LOOT-05, SQ-TN-11, SQ-TN-12 (draft).

### 3.2 Preflight

- 20:48 RUNNER.md idle -> claimed (r1124p4 runner-3). `session_role.py test`. `df -h /` 21 GB free.
- `check_all.py --fast`: 43 run, 0 failed (the SQ-FCK-20/-21 duplicate is fixed at HEAD), WARN dirty_tree only.
- `jarstamp.py pending` 20:52: creativeCalendar (built 1.0.0+16c9e8ace.2611240057, installed 1.0.0+2e68d8807.2611230027) and
  creativeCommon (built 1.3.0+edd3b66b9.2611242047, installed 1.3.0+ddd126587.2611242032) built, not installed.
  Creative Compat reinstalled 20:47 with the Snow! Real Magic fix (1.0.0+edd3b66b9, per the orchestrator).

### 3.3 Pre-screen and stale review (before the first boot)

`qprescreen.py --plan-json`: 6 likely on 5 rows, 2 risk, 69 stale. After it: 1 likely (accepted), 2 risk (accepted),
0 stale; lint 0 E on every touched file.
- Dead ids, false positives: `@absent` added in OR1120.qb on SQ-HTD-02 (incomplete item registered at load), SQ-CP-02
  (tag built at load), SQ-FF-15 (recipe id), SQ-CDFL-05 (fluid registered at load; the bucket is a negative check).
- SQ-UPG-13 "unloaded 3000 64 3000": the step is a `locate biome`, which works on unloaded chunks; left.
- SQ-PS15B-26, -27 cfgedit risk: the live config edit is what the rows test (Creative Common's own watcher); left.
- Rewritten by the stale helpers (three doc-pass agents, one owner per .qb): SQ-RFX-03, -08, -11 (look lines list the
  composter move to `creativedelight:`, the Cardboard Box move to Engineering, smoothie / half cabinet / bake additions;
  RFX-08 no longer claims zero `creativedelight:` ONLY_ lines); SQ-RFX-16 (fragments regex `\d+ files, \d+ entries, 0 gated
  off`; the log shows 10 files, 56 entries); SQ-FF-13 pass text slice nutrition 4 / 0.7 (pizza_values.js, plan R25);
  SQ-TL-10 (`t_bone_broth` line no longer expected after G2b); SQ-NCH-02 (no `in a result slot` line after G2).
- Reviewed unchanged (`@reviewed 2026-11-24`): the other RFX, FF, UPG (section 1), OR1120, FO, LOOT, EFX, ENC, PS15B,
  AV, DRK, EX, HH-1617, SWL, WT rows.
- Doc finding: `creative_loot.md` 71 to 76 says the fragments are "9 files, 56 entries"; the 2026-11-23 log shows 10 files
  (Compat glass shard fragment, wave 2 carve).

### 3.4 Run notes

- 20:52 PAUSED before the first boot, step 0 of 31, for the W-P7 publish gate (orchestrator message). No drive, no
  server, no perf session started; a game JVM at the instance root (pid 1174112, not this runner's) was up at 20:52.
  RUNNER.md released.
- Resume: `qrun.py drive start r1124p4 --plan-json perf/runs/r1124p4/plan.json --session runner-3` as a systemd user unit
  (`r1124p4-drive`), perf collector likewise (`perf_session.sh start r1124p4`); DROPJARS = the 4 jars of
  `perf/runs/r1124nw/env.sh` only (the Snow! Real Magic workaround is dropped: Compat 1.0.0+edd3b66b9 carries the fix).
  Rerun `qprescreen.py` first if rows changed meanwhile; recheck `jarstamp.py pending` and record the stamps.

## 4. r1124gate: W-P7 publish gate (Wave 1 and 2)

runner-4 for creativeengineering2-19. Owner request: the W-P7 gate of [plan_wave1_publish.md](../plans_archive/plan_wave1_publish.md)
and [plan_wave2_publish.md](../old_plans_need_execute/plan_wave2_publish.md) on the final jars. Results `perf/runs/r1124gate/`, perf session
r1124gate.

### 4.1 Scope

148 ids (`perf/runs/r1124gate/ids.txt`): CC13, CMP, CPP, RPS, SMK (T1) rows, the wave carve ids and held failed rows.
Not taken (wave session ruling): SQ-CEN-10, SQ-CMP-09s, CQ-CMP-09, SQ-PSM-08, SQ-CGE-15. CQ-RPI-90 is an owner row
(playtest list only). Snow! Real Magic stays in the pack (SQ-RFX-35 tests its boot fix).

### 4.2 Jars and preflight

| Jar | Stamp in mods/ (jarstamp.py, 21:10) |
|---|---|
| creativecommon-1.3.0.jar | 1.3.0+ddd126587.2611242032 |
| creativecompat-1.0.0.jar | 1.0.0+edd3b66b9.2611242047 |
| solRaspberryPie-1.0.0.jar | 1.0.0+8f883cd64.2611242037 |

All three match the brief. `check_all.py --fast`: first pass 1 FAIL (`test_queue_rows`, rendered queue behind the new
draft steps) -> `status_index.py` -> 43 run, 0 failed. `game_jvms.sh` empty, 21 GB free on /. DROPJARS as r1124nw
(`perf/runs/r1124gate/env.sh`: four new jars without a mod_sides.md row).

### 4.3 Drafts and pre-screen

- 21:00 to 21:10: four drafting agents wrote steps for 55 of 56 draft rows (MELT, GSH, SNP, CGE, CM; MT, FCK, WT, RP,
  CEN, LT; CMP; RPS, CC13, CPP), lint 0 E. Left draft: CQ-RPI-95 (needs two real players), CQ-RPI-90 (owner row). New
  modset `tools/scratch_query/modsets/loot_alone.toml` (SQ-WT-04). New sections: CM.qb 7 (SQ-CM-42 jar swap), CMP.qb 7
  (SQ-CMP-35 without trashcans), RPS.qb 9 (CQ-RPS-12 fixture).
- Plan `perf/runs/r1124gate/plan.json` (qrerun.py): 116 server rows in 45 sections; 31 client rows run after.
- qprescreen: 4 likely. Fixed before boot: SQ-LE-03 (unset {H} capture -> own home-marker capture in the row);
  SQ-TPF-10 (strike points unloaded -> forceload in the row); SQ-SMK-20 (`@absent` for the weathered cardboard box,
  an Engineering id since 2026-11-24, after the last /dumpall). Left: SQ-MELT-24 (End coordinates, the lint ignores
  `dim=`, false positive).

### 4.4 Run notes

- 21:11 RUNNER.md claimed (r1124p4 paused idle at 20:53, no game JVM).
- 21:13 perf session r1124gate open (systemd user scope `r1124gate-perf`); 21:14 drive started as user unit
  `r1124gate-drive` (`perf/runs/r1124gate/start_drive.sh`, log `drive_main.out`): 54 steps, 116 rows.

### 4.5 Verdicts (judged 2026-11-24, scratch-judge; rows of steps 1 to 19 and the finished part of step 20)

Counts: PASS 26, BATCH-FAULT 8, FAIL 3 (37 rows; 20 RES dirs `perf/runs/r1124gate/s00_res` to `s19_res`). No LOOK left open.
Rulings applied from `perf/runs/r1124gate/judge_rulings.txt`: SQ-CGE-17 and SQ-GSH-12 BATCH-FAULT (wrong modset). SQ-RPS-06/-08,
SQ-WT-04, SQ-GSH-08, SQ-MELT-23/-24 and CQ-RPS-03 are in unrun steps, so nothing to judge yet.

| ID | Result | Evidence |
|---|---|---|
| SQ-CEN-09 | PASS | makes line is the splashing recipe createsplashing/cardboard_box_to_weathered_cardboard_box (compat); trailing unknown-block-type line is a stray command |
| SQ-CGE-17 | BATCH-FAULT | reclassified from FAIL: modset wrong (Compat in the set), per wave 1/2 ruling |
| SQ-CGE-18 | PASS | judge low: 9 types ratio 0.200 End vs overworld; same with only overworld listed: ratio 1.000 |
| SQ-CM-38 | FAIL | 7 pies on a warped composter: use returns PASS, level stays 0; seeds reach only level 1 or 2 (known, TODO composting #9) |
| SQ-CM-41 | FAIL | furnace with acacia composter as fuel kept raw_iron*3 and the composter after tickwarp 1600 (known, TODO composting #10) |
| SQ-CM-43 | PASS | shaped recipe from 7 spruce slabs; creativedelight:composters n=13; creativecommon:composters n=0; reg creativecommon composters 0, creativedelight 12; empty spruce composter drops itself x20 |
| SQ-CM-42 | BATCH-FAULT | checks pass; closing reject regex matches boot-2 KubeJS recipe WARN noise (create:milling biomesoplenty Unknown item); anchor it to command replies |
| SQ-CMP-01 | BATCH-FAULT | shell exit only: cmp_mixin_check.py reports "applied twice" for the Low gravity mixins (one mixin, several target classes); tool false positive |
| SQ-CMP-03 | PASS | creativecompat jar-startup packs load, item_physics.js starts and loads ItemPhysicSplit |
| SQ-CMP-04 | PASS | dumpphysics ran: 20657 items, 1416 survive lava, ItemPhysicSplit loaded |
| SQ-CMP-05 | PASS | tnt item burned, fireproof netherite item survived (CMP lines) |
| SQ-CMP-06 | PASS | weathered cardboard box placed, no Unknown block/item/loot table; creativecompat:sinking block tag (CEN-09) and physics/floats item tag n=1089 (CM-43) |
| SQ-CMP-07 | PASS | 11 paintings log lines, no immersive paintings error (445-of-445 line not in the row log) |
| SQ-CMP-08 | PASS | 0 Error occurred while handling event; moved Compat scripts load |
| SQ-CMP-10 | PASS | [corpses] present: skeletonTime 168000, emptyDespawnTime 6000, netherWitherTime 24000, noDecayDimensions the_end |
| SQ-CMP-11 | PASS | c11a 1b, c11b 0b, DeathTime 563 at game time ~482 |
| SQ-CMP-13 | PASS | c13a 1b, c13b 2b, c13c 0b |
| SQ-CMP-16 | BATCH-FAULT | skeleton at -60 (PASS); player corpse at -54.5 after 5 s, still rising to -50: wait too short |
| SQ-CMP-17 | PASS | PASS: sectionedScreen = true, curioCap = 24; PASS: Stage 0b, EmptiedAt -1L |
| SQ-CMP-23 | BATCH-FAULT | 36 [mixins] keys, row says 32 (wave 2 added 4 melting switches; row text stale); cmp_mixin_check false positive as CMP-01 |
| SQ-CMP-24 | FAIL | both mixins switched off, 0 cast errors, but the floating snow layer at 0 120 0 did not stay (PASS r1123); Snow Real Magic 6.5.4 is in the set and may fall unsupported snow: product or stale row, owner to rule |
| SQ-CMP-25 | PASS | 4 script lines; jar crop recipes 39 = pack folder 39; 2 tags |
| SQ-CMP-27 | BATCH-FAULT | substance PASS (one carry-over line in qrun_boot1.log, pagesOff right, none after restart); bootexpect after restart reads boot 2 |
| SQ-CMP-28 | PASS | Botania vine fertile=false placed (SOLID_VINE_FERTILE_STATE), hops vine fertile -> unknown property error, HOPS_PLACED |
| SQ-CMP-34 | PASS | 5 checks passed |
| SQ-CMP-35 | PASS | no trashcans jar: 0, 0 mentions in log; boots to Done |
| SQ-CPP-01 | PASS | metal_dusts n=15 with IE dusts and zinc grit; bark n=20 IW barks; only tag errors are mekanism:mekasuit_helmet (creategoggles); removed = 3 + alexsmobs:fear |
| SQ-CPP-02 | PASS | zsa result echo_shovel enchantments=true name=true; selftest 0 fail |
| SQ-CPP-03 | PASS | bottle recipe swiftness regular -> Potion swiftness; refinery -> lingering swiftness |
| SQ-CPP-04 | PASS | 0 Error parsing recipe, 0 KubeJS ERROR lines, bottling recipe present |
| SQ-CPP-05 | PASS | 0 scrap errors, 0 KubeJS ERROR (apart from none), startup order ok |
| SQ-FCK-24 | PASS | 7 checks passed |
| SQ-FCK-25 | PASS | 7 checks passed |
| SQ-GSH-10 | PASS | pane gave 28 blue shards, framed glass 38 clear shards, no GlmMerge |
| SQ-GSH-11 | BATCH-FAULT | substance PASS (GlmMerge 191 entries, no glass_shards skip, pane 28 blue shards); expect ran before the loot line appeared (5 s late) |
| SQ-GSH-12 | BATCH-FAULT | reclassified from PASS: modset wrong (cc_only full, no Compat), per wave 1/2 ruling; log looked fine (no glass_shards line, glass 63 clear shards) |
| SQ-MELT-21 | PASS | merged line names [melting]; Compat saltRange = 2, endNoFire = false |

FAIL: SQ-CM-38 (known, composting #9), SQ-CM-41 (known, composting #10), SQ-CMP-24 (snow layer did not stay; suspected Snow Real Magic falling
unsupported snow, or a stale row: owner to rule; docs say it stays, the SRM rulings say it falls).
BATCH-FAULT causes, not fixed in-run because testing was stopped (rerun with the next drive): CGE-17 and GSH-12 modset; CM-42 reject regex too broad;
CMP-01 and CMP-23 `cmp_mixin_check.py` double-count (a tool change, not simple) and CMP-23 count 32 -> 36; CMP-16 wait 5 s -> about 12 s;
CMP-27 `bootexpect` -> `shell grep logs/qrun_boot1.log`; GSH-11 `waitlog` before the expect.

### 4.6 Stop note

- 22:12 owner: "gently stop testing". The drive was stopped at a row boundary after 19 of 54 steps; step 20 stopped mid-step and its
  unfinished rows are discarded (not judged). 34 server steps and all 31 client rows were not run.
- Resume: `qrun.py drive resume r1124gate` under systemd-run (as `perf/runs/r1124gate/start_drive.sh`). Perf summary:
  `perf/sessions/r1124gate/summary.md`.

### 4.7 Fixes after the stop (2026-11-24, findings session)

- BATCH-FAULT row fixes for SQ-CGE-17, SQ-CM-42, SQ-CMP-01 (`cmp_mixin_check.py` counts per mixin and target), -16, -23,
  -24 (moved to CMP.qb section 8, mod set `nosrm`; new SQ-CMP-38 for the Snow! Real Magic hand-over), -27, SQ-GSH-08,
  -12: written by another session (uncommitted at 22:40). SQ-GSH-11: `waitlog verb=loot` before the expect.
- SQ-CM-41 reclassified as a test fault: the row's `setblock` furnaces had no `CookTimeTotal` (0), and vanilla finishes an
  item only when the progress equals it, so the composter burned and nothing smelted. Row sets `CookTimeTotal:200`.
- SQ-CM-38 product cause: Creative Delight farmers member `FDBackportEvents.onPlacePumpkinPie` denied the block's use
  and placed the pie on top (the first use CONSUME at level 0, the rest PASS). Fixed (block use first unless sneaking),
  TODO `composting #9`; the row gained a sneaking placement check. Needs the Creative Delight rebuild in `mods/`.
- Rerun: SQ-CM-38, -41, -42, SQ-CGE-17, SQ-CMP-01, -16, -23, -24, -27, -38, SQ-GSH-08, -11, -12.

#### 4.7 After the stop (wave 1/2 session, 2026-11-24)

- New final jars installed: creativecommon 1.3.0+db212e956, creativecompat 1.0.0+db212e956 (Raspberry Pie unchanged, 8f883cd64). Changes: mod descriptions; owner ruling that Snow! Real Magic handles snow fall when loaded (TODO creative-compat-publish #12, new SQ-CMP-38; SQ-CMP-24, SQ-PS15B-13, -14, -19, -22 moved to a `nosrm` mod set).
- Row fixes in 9d855c389 (SQ-RPS-06/-08 superseded, CQ-CC13-02/-04 jars, SQ-WT-04, SQ-GSH-08/-11/-12, SQ-CGE-17, SQ-MELT-23/-24, CQ-RPS-03, SQ-CM-42, SQ-CMP-16/-23/-27; cmp_mixin_check.py counts per mixin-target pair).
- Rerun list for the resume (perf/runs/r1124gate/rerun.txt): SQ-CMP-01, -16, -23, -24, -27, SQ-CGE-17, SQ-GSH-11, -12, SQ-CM-42. The resumed drive runs on the db212e956 jars: rerun prescreen and jarstamp first, and re-plan (`qrerun.py`) since the jar stamps changed; the 26 PASSes on ddd126587 / edd3b66b9 stand unless qplan marks them jar-changed.

## 5. r1124w7: W-P7 resumed on the release jars

runner-w7 (scratch-test runner subagent) for the session orchestrating wave 1. Owner authorized the boots (2026-11-24,
chat). Results `perf/runs/r1124w7/`, perf session r1124w7.

### 5.1 Scope

r1124gate's 148 ids (`perf/runs/r1124gate/ids.txt`) minus the 26 rows that passed there (section 4.5), plus SQ-CMP-38 (new,
Snow! Real Magic hand-over): `perf/runs/r1124w7/ids.txt`. The 26 PASSes stand: from ddd126587 / edd3b66b9 to db212e956
Common changed only its version and description, Compat only the snow-fall hand-over (CreativeCompat.java,
CompatMixinPlugin.java, SnowLayerFallMixin.java, FallingLayers.java), which none of the 26 rows test. Plan
(`qrerun.py`, `perf/runs/r1124w7/plan.json`): 90 server rows in 40 steps; then client rows. Left out: SQ-RPS-06, -08
(superseded), CQ-RPI-90, -95 (draft: owner row, two real players), SQ-PS15B-14, -19, -22 (draft, nosrm mod set; not in
the gate scope, added and dropped).

### 5.2 Jars and preflight

| Jar | Stamp in mods/ (jarstamp.py, 23:00) | sha1 |
|---|---|---|
| creativecommon-1.3.0.jar | 1.3.0+db212e956.2611242239 | e267d26763f3e29de1c4bca661d931c5d4f80b0d |
| creativecompat-1.0.0.jar | 1.0.0+db212e956.2611242239 | ad4746c0c4ef238ff6acb1ae957767fd3d99dd2f |
| solRaspberryPie-1.0.0.jar | 1.0.0+8f883cd64.2611242037 | cb71f0ccc76834ef24e7b060c272dba62163941f |

All three match the brief and `jar_archive/installed.csv` (22:42, 22:44, 20:38). Creative Delight in mods/ is
1.1.0+2d9bb69dc (22:49, carries the SQ-CM-38 pumpkin pie fix). `jarstamp.py pending` lists 4 newer build/libs jars
(Common, Compat, Calendar, Loot at 2d9bb69dc), so the drive runs with `NOSWAP=1` (`perf/runs/r1124w7/env.sh`): the
installed release jars only. DROPJARS as r1124gate (4 jars without a mod_sides.md row). `check_all.py --fast`: 43 run,
0 failed. `game_jvms.sh` empty, 16 GB free on /.

Pre-screen (`perf/runs/r1124w7/prescreen.txt`): 1 likely (SQ-MELT-24 End coordinates, the known false positive), 2
risk (MT), 64 stale: 46 SMK smoke rows and the RPS rows, whose sources are whole jar trees or the removed
`solRaspberryPie/libs.csv` (no row reads it); left as they are.

### 5.3 Run notes

- 23:05 RUNNER.md claimed (state idle since 22:12, no game JVM).
- 23:06 perf session r1124w7 open (systemd user scope `r1124w7-perf`); 23:07 drive started as user unit `r1124w7-drive`
  (`perf/runs/r1124w7/start_drive.sh`, log `drive_main.out`): 40 steps, 90 rows.
- 23:08 drive restarted (the first unit start failed on a relative script path, nothing ran): 44 steps with the boots, 90
  rows. Step 1 prep log `swap: off (NOSWAP=1)`.
- 23:16 BF-FIX SQ-CM-38: the 7 pies took the Warped Composter to level 7 (each use CONSUME, the pie fix works), but the
  row read the state after `sleep 2`, when vanilla's scheduled tick had already turned 7 into ready 8 -> the level-7
  check reads the 7th use reply instead (CM.qb). Rerun at the end of the drive (`perf/runs/r1124w7/rerun.txt`).
  SQ-CM-41 PASS (the CookTimeTotal fix).
- 23:31 SQ-GSH-11 BATCH-FAULT (second fault after the r1124gate fix, so not rerun in-run): the added `waitlog [GlmMerge]`
  waits for a line logged at load ([main], before Done), so it timed out; substance passes (191 entries, no
  glass_shards skip, one stack of blue shards per pane). Row text fixed for the next run (waitlog removed, bootexpect
  reads the line).
- 23:58 BF-FIX SQ-PST-08, -11, -11b: spring and winter counts all 0 (no spread at all): forceloaded chunks with no player
  get no random ticks, the cause r1124fx found for SQ-PST-10c and flagged for these three -> the same bot `s5pl` on the
  pad for the ticking part (PSU.qb). Queued for the rerun.
- 00:02 SQ-PTH-29, -30 FAIL on checks, `[zpth] mod ... none found`: the summoned fox, bee and zombie are gone (the known
  r1124fx/r1124nw batch fault: mobs vanish in 2 to 4 s, section-level spawn props shared; not simple) -> BATCH-FAULT.
- 00:04 SQ-TI-00 BF-FIX: the `ClassNotFound ... net.minecraft.client` reject matched D&D's dedicated-server event scan
  (`ClassNotFoundException: net.minecraft.client.particle.TextureSheetParticle`, create_dd on the ERROR line; not ours;
  no other match in the log) -> excluded in RD.qb; queued. SQ-LE-03 FAIL, repeat of the r1124 finding: the dispensed
  Swiftness potion bucket makes no cloud (Creative Brewing `PotionBucketDispenser` / `potion_area.js`; not a wave 1 jar).
- 00:16 SQ-SG-02, -03: the unsheared control patches kept 24 of 24 again with bot `qa` on the pad (vanilla grass,
  lush grass, grass slab): repeat of TODO `creative-calendar #2` (grass does not spread on the full pack). FAIL, known.
- 00:3x BF-FIX SQ-SMK-56: 3 Raspberry Pie items, row said 2; the third is the hidden `diet_adjustment` entry documented in
  raspberry_pie.md -> count 3 and an id check (SMK.qb); queued.
- 00:5x SQ-TPF-10 FAIL: three 1-health cows killed by lightning (MC-206922 on in the shipped debugify.json), no item
  within 20 blocks (PASS r1113tpf). Debugify is a third-party jar, not a wave 1 jar; cause not analyzed (fire from the
  bolt, or the fix). SQ-TPF-18 BATCH-FAULT: the row expects the fix's saved `AABB`, but MC-2025 is off in the shipped
  debugify.json (thirdparty_fixes.md rule 2: base never reproduced); the row needs a fix-on config for its own boot or
  a base-only rewrite (not simple: section prep).
- 01:0x SQ-WT-04 FAIL: offer counts one above the row in both modes (Loot on, 25 + 5: 31 not 30; Loot off: 7 not 6);
  the loot_alone boot's config checks pass. The constant +1 with Loot off suggests another mod's wandering-trader
  offer (Forge `WandererTradesEvent`), so the row's count may be stale; not proven from the log (the row stores counts
  only), so reported, not edited. Creative Loot is a wave 2 jar.
- 01:1x SQ-MT-04, -05, -06 HARNESS (captures unset): the summoned squid, glow squid and cachalot whale
  (`PersistenceRequired`, forceloaded deep ocean, group B) answer "No entity was found" 1 s after `Summoned new ...`.
  Same pattern as SQ-PTH-29, -30 here and SQ-SMK-31 (r1124): summoned mobs disappear on scratch worlds, cause unknown
  (a join or tick remover). Treated as a finding, not a row fault: FAIL (uncertain), one TODO row for the shared cause.
- 01:28 drive r1124w7 done, 44/44 steps (01:08 to 01:28 the long rows: SQ-CMP-12 PASS; SQ-PSM-09 INCONCLUSIVE, after
  tickwarp 12000 only 7 glow squid, no squid or dolphins: too few natural mobs for a rate). judge-1 (scratch-judge) on
  steps 1 to 42: PASS 69, FAIL 9, BATCH-FAULT 7, HARNESS 3 (SQ-MT-04 to -06: qrun keeps HARNESS while captures are
  unset; their LOOK is filled FAIL, counted FAIL here). SQ-SMK-31 FAIL: the summoned moobloom is gone (the shared cause).
- 01:29 rerun drive `r1124w7r` started (user unit, `perf/runs/r1124w7/rerun.plan.json`): SQ-CM-38, SQ-PST-08, -11,
  -11b, SQ-TI-00, SQ-SMK-56.
- 01:45 rerun r1124w7r done (01:29 to 01:45, 4 steps): SQ-CM-38, SQ-PST-08, -11, SQ-TI-00, SQ-SMK-56 PASS. SQ-PST-11b
  FAIL on substance: winter/spring 0.25 (limit 0.35 to 0.85; r1124 0.20, r1120nv 0.88), the repeat of TODO
  `creative-calendar #1`. Its `no such bot` reject hit is the row's old `pbot remove s5pd` (a bot from SQ-PST-10, not
  in the selection): left as is.
- 01:47 client block 1: full-pack capture client (`run_captures.py serve`, the 4 unlisted jars dropped; 421 jars in
  GAME/mods start fine, so the 420-jar limit in gotchas.md no longer holds), pid 1841986. `qrun.py client` on CC13
  (CQ-CC13-01 to -04), CMP (CQ-CMP-14, -15, -18 to -22, -26, -30 to -33, -36, -37), CQ-CPP-01, CQ-MELT-02, CQ-CEN-02,
  CQ-LTP-17 -> `perf/runs/r1124w7/cli_res`.
- 01:58 client block 1 cascade: CQ-CPP-01's `look from "4 -60 5"` is the eye position, so the feet went into the grass;
  the player suffocated and the death screen timed out every later `screen` step (CQ-CPP-01, CQ-MELT-02, CQ-CEN-02).
  Rows before it were not affected. Player respawned (`tools/scratch_query/batches/r1124w7/respawn.qb`); look fixed;
  the three rerun -> `cli_res2`. judge-2 (scratch-judge) on cli_res / cli_res2: BF-FIX CQ-CMP-30 (salt:salt is merged
  into vintagedelight:salt_dust, no uses with Seasoning off -> salt_dust), CQ-CMP-33 names (read the kill replies),
  CQ-CEN-02 (look coordinates `.5` doubled by the driver), CQ-CPP-01 (stand on the open pipe end, x 3; files count 3);
  rerun -> `cli_res3`: CQ-CMP-30, CQ-CEN-02 LOOK (owner shots); CQ-CMP-33 FAIL (sample syringe JEI page);
  CQ-CPP-01 haste now arrives (amp 0), but the player died again of fall damage after `gamemode survival` at the
  previous row's height (second fault: row fixed with a floor `tp`, not rerun); the row stays FAIL on the version_filter
  reject below.
- Product finding (Creative Common 1.3.0+db212e956, a wave 1 jar): every client start logs `Loading tips: skipped
  loading_tips:version_filter: Missing tips, expected to find a JsonArray`. LoadingTips.java applies the file's `remove`
  list, then reads `tips`, which version_filter.json (W-P1 tip filter) lacks; the removals still apply (213 tips from 3
  files, 319 removed) but the WARN fires. CQ-LTP-17 and CQ-CPP-01 FAIL on it.
- 02:18 CQ-RPI-94: own capture client launch with `--config config/solraspberrypie-client.toml:effects:fleetFootedFov=0.5`
  (fresh config copy): the carry-over to Compat `[fleet_footed] fov = 0.5` and its removal from the Raspberry Pie toml
  pass; the shots stay for the owner. JFR dumped to `perf/runs/r1124w7/jfr/`. Client stopped 02:19.
- 02:20 Raspberry Pie isolated pair block (`qrun.py pair`, server `qmodset.py build` with NOSWAP=1: `rps only` +
  Common, Devtools, KubeJS, Rhino, Architectury; Common 1.3.0+db212e956, Raspberry Pie cb71f0cc; client drops the other
  419 jars) -> `perf/runs/r1124w7/pair_rps`. judge-3 (scratch-judge): CQ-RPS-02, -03, -15 row faults (tooltip regex
  anchor; bread 0.80 / apple 0.52 are Apple Pie's own values, q = hunger*(1+modifier)/2 then q/5, the row's 1.00 was
  stale; `extraWidth=-1` is clamped to 0 by Forge, a string value is reset to the default instead) fixed; CQ-RPS-14
  BATCH-FAULT (12 foods reach 7.12, only Regeneration I unlocked and already in slot 1, so the change picker is empty
  and no Confirm exists; needs a rewrite with more foods; the drop half passed). Rerun `pair_rps2` 02:41: CQ-RPS-03,
  -15 checks pass (`corrected from x to its default, 48`; shots for the owner); CQ-RPS-02 second regex fault (the
  driver matches the tooltip text without the `tooltip_text ID N:` prefix), substance right (Diet Log, Food
  Dictionary, Apple Pie's book recipe gone): BATCH-FAULT, expects fixed.
- 02:5x CQ-RPS-12: server folder `rpsB` with the `rps_fixture.py table` copy of the Raspberry Pie jar (instance jar
  untouched, sha1 cb71f0cc), re-pinned; pair run -> `perf/runs/r1124w7/pair_rps12`.
- 03:0x write-back: TODO rows set Complete (all their tests PASS): composting #9, #10, corpses #9, creative-common-publish
  #18, creative-compat-publish #1 to #6, #11, #12, creativesplit/compat #5, raspberry-pie-publish #4. Not set (their
  rows files hold another session's uncommitted edits): food-tuning #38, #39, #45 (SQ-RPS-01, -04, -07 PASS) and
  mod-integration #2 (SQ-TI-00 PASS). New Bug rows: creative-common-publish #21 (version_filter WARN), creative-compat-
  publish #14 (CQ-CMP-19 mana ring), #15 (CQ-CMP-33 syringe JEI page), #16 (CQ-CMP-37 sneak use), #17 (summoned mobs
  vanish). Logged: creative-calendar #1, #2, creative-common-publish #19, creative-compat-publish #9, raspberry-pie-
  publish #24, potions/potion-buckets #5. SQ-TPF-10 (Debugify MC-206922, largecontent/mod-additions #80) not logged.
- Perf: perf session r1124w7 closed, summary `perf/sessions/r1124w7/summary.md`; the first full-pack client closed without a
  JFR dump (missed), the CQ-RPI-94 client was dumped.

### 5.4 Verdicts

Latest result per row over `perf/runs/r1124w7/s00_res` to `s43_res`, rerun `perf/runs/r1124w7r/s00_res` to `s03_res`,
clients `cli_res`, `cli_res2`, `cli_res3`, `cli_rpi94`, pairs `pair_rps`, `pair_rps2`, `pair_rps12` (`qrun.py table`).
Counts (120 rows): PASS 77, FAIL 17 (SQ-MT-04 to -06 listed HARNESS by qrun: captures unset because the mobs vanished;
counted FAIL), BATCH-FAULT 4, LOOK 21 (owner shots), INCONCLUSIVE 1. With r1124gate's 26 standing PASSes (4.5): PASS 103.

| ID | Result | Evidence |
|---|---|---|
| SQ-CGE-17 | PASS | End listed: zombie and bot 0.016; only overworld listed: 0.08; 9 drop types ratio 1.000 (shell and log lines 53-54, 858-859) |
| SQ-CM-38 | PASS | runner-w7: Warped and vanilla composters both in 1 to 7 after 30 seeds, no steady bias over two runs (warped 3 / vanilla 1 in r1124w7, 2 / 5 here); 7 pies reach level 7, ready 8 after tickwarp, bone meal out, sneaking places the pie |
| SQ-CM-41 | PASS | 7 checks passed |
| SQ-CM-42 | PASS | boot 2 expects all passed: blocks, chest 2 birch (creativedelight), stand 1; swap remap bootexpects and no Missing/unknown composter line |
| SQ-CMP-01 | PASS | 3 checks passed |
| SQ-CMP-16 | PASS | PASS: c16a Pos y -60.0 (column floor, sunk); PASS: c16b Pos y -49.28 (water surface, floating) |
| SQ-CMP-23 | PASS | 36 true keys; skipped by gate 10 (same count as r1123 PASS), all absent-mod or client-only Breezy; no range or Breezy gate line |
| SQ-CMP-38 | PASS | handover line count 1; row bootexpect passed and the y 116 landing checks passed |
| SQ-CMP-27 | PASS | boot 1: one carry-over line; file has pagesOff = [seasoning, tipped_arrows] only; restart: 0 lines, same list |
| SQ-CMP-24 | PASS | 0 ClassCast/NoClassDef lines; SNOW_STAYED said; switched-off line bootexpect passed; no Snow Real Magic jar (0) |
| SQ-GSH-11 | BATCH-FAULT | reclassified from FAIL: runner-w7 2026-11-25: waitlog [GlmMerge] waits for a load-time line logged before Done; second fault, row text fixed, no rerun; timeout 60 s waiting for /\[GlmMerge\] \d+ entries/; PASS: GlmMerge line present, no glass_shards skip, one stack of blue shards (row batch-fault on waitlog only) |
| SQ-GSH-12 | PASS | 0 glass_shards lines; pane rolls=20 drops=-; glass drops quark:clear_shard:64 (40..80) |
| SQ-MELT-22 | PASS | carried-over line expected and matched; Compat toml created; printed keys saltRange = 2, endNoFire = false; Common has no [melting] |
| SQ-MELT-23 | PASS | bootexpect tag counts (35/40/123/44) and the six expects (salt 40, fire 123, saltable 44, meltable 35, old creativecommon tags n=0) all matched; melt expects passed |
| SQ-MELT-24 | PASS | all expects matched: true refused setblock, flint, kept soul fire; false placed both fires; sound not judged (hand) |
| SQ-PS15B-13 | PASS | 6 checks passed |
| SQ-PST-08 | PASS | 4 checks passed |
| SQ-PST-11 | PASS | 3 checks passed |
| SQ-PST-11b | FAIL | shell exit 1: PST11b: spring [71, 62, 53] mean 62.0; winter [10, 28, 8] mean 15.3; winter/spring 0.25 (pass 0.35-0.85); /(Unknown (item/block/block type/entity)/does not (have/accept)/Incorrect argument for command/Unknown or incomplete command/That position is not loaded/No player was found/no such bot/no such item/Invalid (block state/tag)/\[(zq/s5)\] (error/no player)/\[cdevtest\] .*(done=0/error=))/ matched: [25Nov2026 01:41:40.845] [Server thread/INFO] [net.minecraft.server.MinecraftServer/]: no such bot; PASS: runner-w7: season set back to mid_spring (row FAIL stands on the 0.25 ratio) |
| SQ-PTH-29 | FAIL | no line matches /\[zpth\] mod f29l .* mod=none/; no line matches /\[zpth\] mod b29l .* mod=none/; no line matches /\[zpth\] mod z29l .* mod=-/; no line matches /\[zpth\] mod f29s .* mod=-/; no line matches /\[zpth\] mod b29s .* mod=-/; no line matches /\[zpth\] mod z29s .* mod=-/; summoned mobs disappear on scratch worlds (shared cause, see run doc 5.3) |
| SQ-PTH-30 | FAIL | no line matches /has the following entity data: \[100[0-3]\./ |
| SQ-LE-03 | FAIL | no line matches /LE03 swiftness cloud/; no line matches /(?i)has the following entity data: .*(swiftness/minecraft:speed/Id: 1b)/ |
| SQ-TI-00 | PASS | runner-w7: creativecompat-common.toml [moss] tintStrength = 1.0, biomeTint = true |
| SQ-RFX-35 | PASS | all six counts 1 or more (Mmlib 2) |
| SQ-RPI-96 | PASS | 7 checks passed |
| SQ-RPS-01 | PASS | Diet ladder line once in latest.log (grep -c 1), text exact; reject checks clean |
| SQ-RPS-10 | PASS | 6 checks passed |
| SQ-RPS-07 | PASS | maxDiversity 11.9666 (fixture bread), summary line 1648 values, 3 ids skipped, no per-id warning for nosuchmod |
| SQ-RPS-04 | PASS | loose solapplepie-1.19.2-2.2.0.jar and solRaspberryPie-1.0.0.jar in mods; one solapplepie mod file, one Diet ladder line (bootexpect), Done reached |
| SQ-RPS-11 | PASS | no recipe parse or edible ingredient error; Done and ladder line bootexpects passed; crafting is CQ-RPS-12 (client, deferred) |
| SQ-RPS-13 | PASS | 6 checks passed |
| SQ-SG-02 | FAIL | unsheared control kept 24 of 24 (known TODO creative-calendar #2, grass does not spread on the full pack) |
| SQ-SG-03 | FAIL | count /Successfully filled 24 block/ = 4, wanted == 2; unsheared control kept 24 of 24 (known TODO creative-calendar #2) |
| SQ-SMK-01 | PASS | 11 checks passed |
| SQ-SMK-02 | PASS | 4 checks passed |
| SQ-SMK-03 | PASS | 4 checks passed |
| SQ-SMK-04 | PASS | 3 checks passed |
| SQ-SMK-33 | PASS | 11 checks passed |
| SQ-SMK-34 | PASS | 5 checks passed |
| SQ-SMK-35 | PASS | 5 checks passed |
| SQ-SMK-36 | PASS | 3 checks passed |
| SQ-SMK-37 | PASS | 12 checks passed |
| SQ-SMK-38 | PASS | 3 checks passed |
| SQ-SMK-39 | PASS | 3 checks passed |
| SQ-SMK-40 | PASS | 5 checks passed |
| SQ-SMK-51 | PASS | 5 checks passed |
| SQ-SMK-52 | PASS | 4 checks passed |
| SQ-SMK-53 | PASS | 3 checks passed |
| SQ-SMK-54 | PASS | 9 checks passed |
| SQ-SMK-55 | PASS | 2 checks passed |
| SQ-SMK-56 | PASS | 5 checks passed |
| SQ-SMK-05 | PASS | 8 checks passed |
| SQ-SMK-06 | PASS | 3 checks passed |
| SQ-SMK-07 | PASS | 3 checks passed |
| SQ-SMK-08 | PASS | 4 checks passed |
| SQ-SMK-09 | PASS | 9 checks passed |
| SQ-SMK-10 | PASS | 4 checks passed |
| SQ-SMK-11 | PASS | 4 checks passed |
| SQ-SMK-12 | PASS | 8 checks passed |
| SQ-SMK-13 | PASS | 4 checks passed |
| SQ-SMK-14 | PASS | 2 checks passed |
| SQ-SMK-15 | PASS | 6 checks passed |
| SQ-SMK-16 | PASS | 5 checks passed |
| SQ-SMK-17 | PASS | 2 checks passed |
| SQ-SMK-18 | PASS | 10 checks passed |
| SQ-SMK-19 | PASS | 3 checks passed |
| SQ-SMK-20 | PASS | 3 checks passed |
| SQ-SMK-21 | PASS | 8 checks passed |
| SQ-SMK-22 | PASS | 4 checks passed |
| SQ-SMK-23 | PASS | 2 checks passed |
| SQ-SMK-24 | PASS | 7 checks passed |
| SQ-SMK-25 | PASS | 6 checks passed |
| SQ-SMK-26 | PASS | 4 checks passed |
| SQ-SMK-27 | PASS | 3 checks passed |
| SQ-SMK-28 | PASS | 2 checks passed |
| SQ-SMK-29 | PASS | 9 checks passed |
| SQ-SMK-30 | PASS | 3 checks passed |
| SQ-SMK-31 | FAIL | no line matches /verb=entities n=1\b/ |
| SQ-SMK-32 | PASS | 2 checks passed |
| SQ-SNP-06 | PASS | 13 checks passed |
| SQ-TPF-10 | FAIL | no line matches /Test passed, count: [1-9]/ |
| SQ-TPF-18 | BATCH-FAULT | reclassified from FAIL: runner-w7 2026-11-25: MC-2025 off in the shipped debugify.json, row expects the fix's AABB; needs fix-on config or base-only rewrite, not simple; no line matches /has the following entity data/; FAIL: batch fault, see reclassify: MC-2025 off in shipped debugify.json |
| SQ-TPF-19 | PASS | 1 check passed |
| SQ-WT-03 | PASS | 7 checks passed |
| SQ-WT-04 | FAIL | no line matches /#a has 30 \[wt4\]/; no line matches /#b has 6 \[wt4\]/; /(Unknown (item/block/block type/entity)/Incorrect argument for command/Unknown or incomplete command/That position is not loaded/Found no elements matching)/ matched: [25Nov2026 01:03:27.627] [KubeJS Recipe Event Worker 0/WARN] [KubeJS Server/]: Error parsing recipe create:milling/compat/biomesoplenty/burning_blossom[create:milling]: {"type":"create:milling","condi |
| SQ-MT-04 | HARNESS | capture M4SA: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M4GA: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M4WA: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M4SB: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M4GB: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M4WB: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M4SC: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M4GC: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M4SD: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M4GD: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M4OR: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M4SE: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M4GE: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M4SF: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M4GF: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; placeholder M4WA1, M4WA2, M4WA3, M4WB1, M4WB2, M4WB3, M4OR1, M4OR2, M4OR3, M4SA1, M4SA2, M4SA3, M4SB1, M4SB2, M4SB3, M4SC1, M4SC2, M4SC3, M4SD1, M4SD2, M4SD3, M4SE1, M4SE2, M4SE3, M4SF1, M4SF2, M4SF3, M4GA1, M4GA2, M4GA3, M4GB1, M4GB2, M4GB3, M4GC1, M4GC2, M4GC3, M4GD1, M4GD2, M4GD3, M4GE1, M4GE2, M4GE3, M4GF1, M4GF2, M4GF3 unset (no capture in this batch, not in RES/vars.json); FAIL: summoned mobs disappear on scratch worlds (shared cause, see run doc 5.3) |
| SQ-MT-05 | HARNESS | capture M5QA: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M5WA: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M5HA: no line matches /entity data: (-?[\d.]+)f/; capture M5QB: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M5HB: no line matches /entity data: (-?[\d.]+)f/; capture M5WB: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M5QC: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M5QD: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M5HC: no line matches /entity data: (-?[\d.]+)f/; capture M5QE: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M5HD: no line matches /entity data: (-?[\d.]+)f/; capture M5HA, M5HB, M5HB, M5HC, M5HD unset (its row was skipped or failed); placeholder M5WA1, M5WA2, M5WA3, M5WB1, M5WB2, M5WB3, M5QA1, M5QA2, M5QA3, M5QB1, M5QB2, M5QB3, M5QC1, M5QC2, M5QC3, M5QD1, M5QD2, M5QD3, M5QE1, M5QE2, M5QE3 unset (no capture in this batch, not in RES/vars.json); FAIL: summoned mobs disappear on scratch worlds (shared cause, see run doc 5.3) |
| SQ-MT-06 | HARNESS | capture M6QA: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M6WA: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M6GA: no line matches /entity data: (-?[\d.]+)f/; capture M6HA: no line matches /entity data: (-?[\d.]+)f/; capture M6QB: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M6WB: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M6GB: no line matches /entity data: (-?[\d.]+)f/; capture M6HB: no line matches /entity data: (-?[\d.]+)f/; capture M6QC: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M6WC: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M6GC: no line matches /entity data: (-?[\d.]+)f/; capture M6HC: no line matches /entity data: (-?[\d.]+)f/; capture M6QD: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M6WD: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M6GD: no line matches /entity data: (-?[\d.]+)f/; capture M6HD: no line matches /entity data: (-?[\d.]+)f/; capture M6QE: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M6WE: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M6GE: no line matches /entity data: (-?[\d.]+)f/; capture M6HE: no line matches /entity data: (-?[\d.]+)f/; capture M6QF: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M6WF: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M6GF: no line matches /entity data: (-?[\d.]+)f/; capture M6HF: no line matches /entity data: (-?[\d.]+)f/; capture M6QG: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M6WG: no line matches /entity data: \[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]/; capture M6GG: no line matches /entity data: (-?[\d.]+)f/; capture M6HG: no line matches /entity data: (-?[\d.]+)f/; capture M6GA, M6GB, M6GC, M6GD, M6GE, M6GF, M6GG, M6HA, M6HB, M6HC, M6HD, M6HE, M6HF, M6HG unset (its row was skipped or failed); placeholder M6QA1, M6QA2, M6QA3, M6QB1, M6QB2, M6QB3, M6QC1, M6QC2, M6QC3, M6QD1, M6QD2, M6QD3, M6QE1, M6QE2, M6QE3, M6QF1, M6QF2, M6QF3, M6QG1, M6QG2, M6QG3, M6WA1, M6WA2, M6WA3, M6WB1, M6WB2, M6WB3, M6WC1, M6WC2, M6WC3, M6WD1, M6WD2, M6WD3, M6WE1, M6WE2, M6WE3, M6WF1, M6WF2, M6WF3, M6WG1, M6WG2, M6WG3 unset (no capture in this batch, not in RES/vars.json); FAIL: summoned mobs disappear on scratch worlds (shared cause, see run doc 5.3) |
| SQ-CMP-12 | PASS | 4 checks passed |
| SQ-PSM-09 | INCONCLUSIVE | runner-w7: after tickwarp 12000 only 0 squid, 7 glow squid (0 babies), 0 dolphins: too few natural mobs for a rate (needs 60+); no mobcap line read |
| CQ-CC13-01 | PASS | reload lines 01:48:58 (after the levelCaps edit; luck amp 2 -> 0) and 01:49:05 (after the revert; amp back to 2); the byte-identical rewrite between them logged no reload; count == 2 check passed; no failure lines |
| CQ-CC13-02 | LOOK | open look 1: ice_tooltip: the gray "Saltable" line under the name; salt and Salt Melt READ lines and shots: what the salt item says about its use (the code has no salt-item tooltip line, only the Saltable line on blocks and the JEI info page; a missing use line is a doc question, not a FAIL) |
| CQ-CC13-03 | LOOK | open look 1: hud and inventory_effects: Nausea without a level numeral, Speed shows III; potion_tooltip: "Nausea (1:00)" with no numeral; wine and JEI page not captured here (a JEED effect page has no driver screen; owner playtest) |
| CQ-CC13-04 | LOOK | open look 1: owner: per wood (planks row in front: spruce, birch, dark oak, jungle, acacia, mangrove, twisted, ancient, blossom, azalea, crimson, warped) the empty, filling (level 4) and ready (level 8) composters; the compost gaps take each plank's darkest shades, no missing texture; on approval the `sources.csv` composter rows go from `confirm` to `ok` |
| CQ-CEN-02 | LOOK | open look 1: shots: no purple-black anywhere; each face one tile of the sheet (taped top, flap bottom, handles on north and south, labels on east and west, as CQ-CMP-09); the WTHIT overlay on face_north_wthit names Weathered Cardboard Box and Creative Engineering; held and inventory icons show the box model; jei_recipe shows the splashing recipe and the box (hover its mod line by hand if JEI's mod name is not in the shot) |
| CQ-CMP-14 | LOOK | open look 1: armor_before: the corpse wears the iron armor and holds the sword; armor_after: no helmet, no sword, chestplate, leggings and boots still on; wither_corpse: a normal-size skeleton with the dark wither skeleton texture wearing the gold helmet |
| CQ-CMP-15 | PASS | final player line: botania:dodge_ring in curios:inventory ring Stacks slot 0, not in Inventory; chestplate in armor slot 102; slot_item 46 golden_helmet and slot 6 iron_chestplate checks passed |
| CQ-CMP-18 | LOOK | open look 1: sections_idle: top row 4 armor, 4 cosmetic (gold helmet leftmost, gold boots at the right end, the middle two show armor silhouettes), offhand at the right end; a Curios-style panel on the window's left edge with one slot per curio (back, belt, necklace, ring, ring); no Additional Items button; curio_hover: the tooltip names "Curio: Ring"; two_columns: 15 curios, a second column further left past 12 |
| CQ-CMP-19 | FAIL | slot_item: slot_item: no line matches /mana_ring/; open look 1: (a) the slot_item checks show the shift-clicked, dragged and hotbar-swapped items left their section slots and sit in the inventory with no tag (no nbt on the dragged ring and the swapped helmet); the shift-clicked dodge ring is in the first player line. (b) second player line: ring slot 0 holds aura_ring (put there after death), ring slot 1 mana_ring (its own index), dodge_ring in Inventory (its slot was taken), backpack in back, travel belt in belt, cloud pendant in necklace; the cosmetic helmet is back in its cosmetic slot. Hand: the extra Additional Items stack (no real-death source in this kit) |
| CQ-CMP-20 | LOOK | open look 1: corpse_gold: the corpse wears the gold helmet (its own cosmetic stack), not the leather one; corpse_iron: after the gold helmet was taken it shows the iron helmet; self_third_person: the living player still wears the leather cosmetic helmet and the corpse beyond it the iron one |
| CQ-CMP-21 | LOOK | open look 1: (with the CQ-CMP-18 shots) model_front / model_side: the corpse's player model shows the belt, the necklace and the elytra on its back over the iron chestplate; *_taken: elytra and belt gone, necklace still shown. Hand: one curio with its render toggled off does not show |
| CQ-CMP-22 | LOOK | open look 1: (with the CQ-CMP-18 shots) skeleton_dressed: the skeleton wears the gold helmet over the iron one, belt, necklace and the elytra over the chestplate; skeleton_taken: iron helmet shows, elytra gone; wither_dressed: the wither skeleton dressed the same. Hand: the render-toggled curio does not show |
| CQ-CMP-26 | LOOK | open look 1: (with the CQ-CMP-18 shots) own_wings: the living player's wings, left red, right the banner; skeleton_custom: the skeleton's wings show the same dye and banner; skeleton_vanilla: plain vanilla elytra wings |
| CQ-CMP-30 | LOOK | open look 1: salt_uses_off: no Seasoning page (salt's seasoning crafts on the Crafting / Mixing pages); tipped_arrow_off: no Tipped Arrows page (Crafting / Spout); canning and potion_buckets open; with the empty list the Seasoning and Tipped Arrows pages open too (a jei_category step that fails = page missing) |
| CQ-CMP-31 | LOOK | open look 1: the WTHIT run speed line on the powdered sugar block shows the 0.9 stuck multiplier (look_at_block; inside_block if WTHIT shows it from inside) |
| CQ-CMP-32 | LOOK | open look 1: the parts (Jump Boost and the mid-air jump line) listed under "When Applied:" as before |
| CQ-CMP-33 | FAIL | screen: timeout after 601 ticks; open look 1: names "Ancient Corpse" / "Ancient Remains" (shots and the entities line); both cookies in one jar (be line); sample_syringe_tab: the world tab shows the syringe as its icon and catalyst, no barrier icon |
| CQ-CMP-36 | LOOK | open look 1: can_filled: the cobblestone and the apples are in the can's slots; can_reopened: all 27 slots empty; the stick stack held on the cursor at close is back in the inventory (clear line), nothing on the ground; holding the cobblestone did not place it (first use with the stack opened the screen) |
| CQ-CMP-37 | FAIL | screen_info: screen_info: /deleted on close/ matched: net.minecraft.client.gui.screens.inventory.ContainerScreen title "Trash Can (deleted on close)"; open look 1: item_can_sneak: the mod's own filter screen (one item filter slot, whitelist button); ultimate, liquid and energy cans: their usual screens with and without sneak (the screen_info lines in the row log) |
| CQ-CPP-01 | FAIL | screen: timeout after 601 ticks; screen: timeout after 601 ticks; boot log: /Loading tips: skipped/Loading tips: built-in pack .* is missing/ matched: [01:47:20] [Render thread/WARN]: Loading tips: skipped loading_tips:version_filter: Missing tips, expected to find a JsonArray; open look 1: jei_apple_cider: owner hovers or reads the cider fluid's tooltip (effect lines under the fluid name; not automated); descriptions (shell): Common and Engineering texts as in their gradle.properties; tips line counts 3 files; tea_pipe_hud: the Haste icon on the HUD while the open pipe spills tea (tank amount falling in `data get`) |
| CQ-LTP-17 | FAIL | /Loading tips: (skipped/built-in pack .* is missing)/ matched: [02:01:21] [Render thread/WARN]: Loading tips: skipped loading_tips:version_filter: Missing tips, expected to find a JsonArray |
| CQ-MELT-02 | LOOK | open look 1: the driver steps passed (text "Saltable" on six saltable items, none on blue ice, permafrost, salt block); the shot shows the line gray under the name when hovered |
| CQ-RPI-94 | LOOK | open look 1: shots: the sprint_jump view is only slightly wider than sprint_ground (fov 0.5 = half the Fleet-Footed shift); the feel is the owner's live check (CQ-RPI-76) |
| CQ-RPS-02 | BATCH-FAULT | reclassified from FAIL: runner-w7 2026-11-25: second regex fault (the driver matches the tooltip text without the 'tooltip_text ID N:' prefix); substance PASS from the READ lines (Diet Log, Food Dictionary, Unknown recipe solapplepie:food_book); expects now 'Diet Log$' / 'Food Dictionary$'; tooltip_text: tooltip_text: no line matches /tooltip_text solapplepie:food_book 0: Diet Log$/; tooltip_text: tooltip_text: no line matches /tooltip_text solcarrot:food_book 0: Food Dictionary$/; PASS: runner-w7: server reply 'Unknown recipe: solapplepie:food_book'; the potato Diet Log craft passed in pair_rps (judge-3) |
| CQ-RPS-03 | LOOK | open look 1: the Diet Log diversity page shows the same total as `solrp diversity get` (bread 0.80 plus golden apple 4.00 at Apple Pie's decay weights) and the meal list shows bread and golden apple; cake has no item tooltip value (a placed block; Apple Pie counts its slices when eaten), so the cake read only shows its lines |
| CQ-RPS-05 | LOOK | open look 1: G1 above 0 and the gate shot shows no "Eat N more foods" line (gate open at the first meal); D1 from 33 meals (the oldest bread out of the 32-meal window); D2 = D1 minus what the 5 oldest window foods gave (respec_confirm lists them; after_respec pages no longer show them); D3 below D2 by the drop cost (drop_confirm); after death diversity 0.00 and the Diet Log pages empty |
| CQ-RPS-09 | LOOK | open look 1: pickers: Regeneration I at 5 and 9 (gone from 13, flat Regeneration at 10), Jump Boost I, Luck I (gone from 17.5 up), Night Vision, Water Breathing, Fire Resistance, Jump Boost II as they unlock; Speed, Haste and Strength in no picker shot; nothing_eaten pages: the diversity icon is a vanilla seed (or rotten flesh / spider eye); div50 pages (Overview, Diet Ladder, Milestones): unlock icon an awkward potion, permanent-buff icon a diamond, slot icon an item frame |
| CQ-RPS-14 | BATCH-FAULT | reclassified from FAIL: judge-w7 2026-11-25: change-slot-1 step ran at diversity 7.12 (12 foods); only Regeneration I is unlocked (Jump Boost I at 8.8) and slot 1 already holds it, so the change picker is empty, Button n 0 is Cancel, no confirm panel (shot change1_confirm). Needs more foods or another design (not simple: counts and expected aged-out numbers change). Drop part passed (27.49); click_widget: no widget labeled "Confirm"; open look 1: after_drop3: slots 1 and 2 keep their effects, slot 3 empty and grayed; drop3_confirm lists only slot 3 and its effect as lost; changed pages: the 5 oldest of the 12 foods gone from the Last meals grid and the history, E1 - E2 = what they gave (change1_confirm); death pages: grid and history empty; E3 = apple's full 1.00 (an aged-out food counts in full again) |
| CQ-RPS-15 | LOOK | open look 1: nothing eaten, so every food is uneaten: hardest pages start with the enchanted golden apple (10), golden apple (4), then the 2s (cooked beef and porkchop before golden carrot: more hunger first), then the 1.0 foods by hunger; easiest pages the reverse by base diversity; diet_log_width: the Diet Log about 25% wider than the plain book (same as before); the grep shows HARDEST after EASIEST in the comment and the allowed values |
| CQ-RPS-12 | LOOK | open look 1: liquid_log: the drinks newest first with the third drink (potion) on top, milk below it, still listed after the bread was eaten (the state sync without a drink list kept the client's list) |


FAIL, one line each:
- Wave 1 jars: CQ-LTP-17, CQ-CPP-01 (Creative Common: `Loading tips: skipped loading_tips:version_filter` WARN at every
  client start, creative-common-publish #21; CQ-CPP-01's tea pipe haste itself arrived in cli_res3); CQ-CMP-19 (Compat
  corpse screen: the cursor-swapped mana ring ends in no slot, #14); CQ-CMP-33 (Sample Syringe JEI uses page does not
  open, #15); CQ-CMP-37 (sneak use on the Item Trash Can opened the deleted-on-close screen; may be the driver's
  sneak timing, #16); SQ-MT-04 to -06, SQ-PTH-29, -30, SQ-SMK-31 (summoned mobs vanish within 1 to 4 s, cause unknown,
  #17; blocks the squid flee check of #9).
- Other jars, repeats: SQ-SG-02, -03 (grass does not spread, creative-calendar #2); SQ-PST-11b (winter/spring 0.25,
  creative-calendar #1); SQ-LE-03 (potion bucket dispenser cloud, potions/potion-buckets #5); SQ-TPF-10 (Debugify
  MC-206922: no drops after lightning); SQ-WT-04 (Creative Loot, wave 2: offer counts +1 in both modes,
  creative-common-publish #19).
BATCH-FAULT: SQ-GSH-11 (load-time waitlog; fixed, not rerun), SQ-TPF-18 (MC-2025 off in the shipped debugify.json),
CQ-RPS-02 (second regex fault; substance right; fixed), CQ-RPS-14 (needs more foods to unlock a second effect).
INCONCLUSIVE: SQ-PSM-09 (too few natural squid). Not run: CQ-RPI-90, -95 (draft), SQ-PS15B-14, -19, -22 (draft).

Owner shots (LOOK open): CQ-CC13-02, -03, -04, CQ-CEN-02, CQ-CMP-14, -18, -20, -21, -22, -26, -30, -31, -32, -36,
CQ-MELT-02, CQ-RPI-94, CQ-RPS-03, -05, -09, -12, -15 (`qrun.py judge RES` lists them; shots in
`test_captures/judgement/qrun_cli_res*`, `qrun_cli_rpi94`, `qrun_pair_rps*`).

Wave 1 for W-P8: not clear. Raspberry Pie has no product FAIL (its open items are owner shots and the CQ-RPS-14
rewrite). Creative Common has the version_filter WARN (cosmetic, the filter works). Creative Compat has CQ-CMP-19
(possible item loss in the corpse screen), CQ-CMP-33, the unproven CQ-CMP-37, and the shared mob-vanish cause; per
W-P7 a product fix sends the jar back to W-P6. Owner ruling needed on which of these block the upload.

## 6. r1125w1: wave 1 rerun of the fixed rows

runner-w1r (scratch-test runner subagent) for the session orchestrating wave 1. Owner authorized the boots (2026-11-24,
chat). Results `perf/runs/r1125w1/`. Short targeted run: perf capture skipped.

### 6.1 Scope and jars

The 11 rows section 5 failed and commits bb465ade3 / 697abc7d1 fixed (TODO creative-common-publish #21,
creative-compat-publish #14 to #17): server SQ-MT-04, -05, -06, SQ-PTH-29, -30, SQ-SMK-31 (drive r1125w1, 3 steps,
`perf/runs/r1125w1/plan.json` from `qrerun.py`); client CQ-LTP-17, CQ-CPP-01, CQ-CMP-19, -33, -37 (one full-pack capture
client). Cheap extra: CQ-CMP-18 (see 6.2).

| Jar | Stamp in mods/ (jarstamp.py, 10:16) | sha1 |
|---|---|---|
| creativecommon-1.3.0.jar | 1.3.0+bb465ade3.2611251007 | 17cf5f571b6ed72732174df1efb34cc07107776f |
| creativedevtools-1.0.0.jar | 1.0.0+bb465ade3.2611251007 | a60a0926e536587bac15ab9850996096a56eb1d2 |
| creativecompat-1.0.0.jar | 1.0.0+db212e956.2611242239 | ad4746c0c4ef238ff6acb1ae957767fd3d99dd2f |
| solRaspberryPie-1.0.0.jar | 1.0.0+8f883cd64.2611242037 | cb71f0ccc76834ef24e7b060c272dba62163941f |

`NOSWAP=1` (`perf/runs/r1125w1/env.sh`; build/libs holds a Compat bb465ade3 build that must not be used), step 1 prep
log `swap: off (NOSWAP=1)`; DROPJARS as r1124w7. The capture client's GAME/mods: `jarstamp.py diff mods GAME/mods` 0
own jars differ. `check_all.py --fast` 44 run, 0 failed. Disk: 3.8 GB free on / at the start (below the skill's 10 GB
line); the run fits (ended 3.1 GB), but pruning old run folders was refused by the permission classifier: `perf/runs/`
is 101 GB, `r1120nv` alone about 29 GB, 20 GB of it per-step `srv/kubejs` copies. Owner: clear it before the next bulk run.

### 6.2 Run notes

- 10:15 RUNNER.md claimed (idle since 03:15, no game JVM). 10:17 drive r1125w1 (user unit `r1125w1-drive`): 3 steps,
  6 rows; steps 1 and 2 group A with `@@prep spawn-animals=true` (PTH also `difficulty=normal`), step 3 group B.
- 10:22 step 1: the summoned mobs stay now (the #17 fix works). SQ-SMK-31 PASS. SQ-PTH-29: only `f29s` fails: the fox in
  5 snow layers stands on top (pos y -59.375, the layer height) and reads `mod=none`. `SnowLayers.standsOn` makes a light
  mob stand on top at any layer count, so the row's own hint (rerun at 3 layers) would not change it. The row and
  plan_passthrough's exempt note ("snow slows them", 2026-11-18) disagree with G11 (light mobs stand on top): FAIL, owner
  ruling, row not edited (creative-compat-publish #18). SQ-PTH-30 FAIL: the fox ends at x 1008.68, east of the 8-layer
  pile at x 1004 (also FAIL r1120nv): creative-compat-publish #19.
- 10:31 drive done. SQ-MT-04, -05, -06 LOOKs judged PASS from the shell lines (6.3). In SQ-MT-06 the whale and the
  grabbing squid swim together out of the forceloaded square within 10 s (z 200 to 210), so the 20 to 60 s reads are
  static; the 0 to 10 s window shows the grab (whale 141 -> 89 while the squid took 3).
- 10:34 capture client up (`run_captures.py serve`, the 4 unlisted jars dropped). game_jvms.sh listed short-lived
  headless RhinoRun / javac harness JVMs of the concurrent code session (instance cwd, seconds old); not game JVMs.
- 10:36 `cli_cmp`: CQ-CMP-19 run first in the fresh client: opening the corpse throws `IndexOutOfBoundsException: Index
  90 out of bounds for length 90` on every ContainerSetContent packet (the client's corpse menu is shorter than the
  server's), the screen wait times out and the slot reads fail. CQ-CMP-33, -37 LOOK (shots).
- 10:38 `cli_cmp2`: CQ-CMP-18 then CQ-CMP-19 in the same client (r1124w7's order): no exception, every CQ-CMP-19 check
  passes (shift-click quick move works). The first-open desync is a finding: creative-compat-publish #20.
- 10:41 `cli_ltp`: CQ-LTP-17 PASS (213 tips from 3 files, Common alone 396 from 2, back to 213; no `skipped` line).
  `cli_cpp`: CQ-CPP-01 all checks pass (Haste amp 0 arrives, no version_filter skip), LOOK for its shots.
- 10:44 client stopped; game_jvms.sh empty.

### 6.3 Verdicts

Latest result per row over `perf/runs/r1125w1/s00_res` to `s02_res`, `cli_cmp`, `cli_cmp2`, `cli_ltp`, `cli_cpp`
(`qrun.py table`). Counts (12 rows with the extra): PASS 6, FAIL 2, LOOK 4 (owner shots).

| ID | Result | Evidence |
|---|---|---|
| SQ-SMK-31 | PASS | 2 checks passed (the summoned moobloom stays) |
| SQ-MT-04 | PASS | 30 m: squid 25.4 -> 20.3, glow squid 31.9 -> 27.3 (no drift away); whale at 10: squid 14.7 -> 26.6, glow squid 18.1 -> 23.5 in 8 s; orca at 10 of the squid: 9.3 -> 7.8 (the glow squid was 29.5 off the orca) |
| SQ-MT-05 | PASS | 30 m: whale health 160 -> 160, squid did not close in (38.2 -> 44.3); after the tp the squid stays on the whale (2.6 -> 3.0 -> 3.1) and whale health 160 -> 117 -> 23 by 20 s |
| SQ-MT-06 | PASS | `[giant_squid]` grep 0; squid hp 31 -> 28 (whale hit it) while whale hp 141 -> 89 in 10 s; the pair stays together (5.2 -> 9.3) and leaves the forceloaded square, later reads static |
| SQ-PTH-29 | FAIL | f29s fox on top of 5 snow layers (y -59.375) reads mod=none; rest passes (f29l, b29l none; z29l -0.229; b29s, z29s -0.400). Row vs G11 disagree: creative-compat-publish #18 |
| SQ-PTH-30 | FAIL | fox at x 1008.68 after 1200 ticks, east of the x 1004 8-layer pile: creative-compat-publish #19 |
| CQ-LTP-17 | PASS | 9 checks passed |
| CQ-CPP-01 | LOOK | all checks pass (haste amp 0, 3 tip files, no skip); shots jei_apple_cider, tea_pipe_hud, tea_pipe_inventory in `test_captures/judgement/qrun_cli_cpp/` for the owner |
| CQ-CMP-19 | PASS | `cli_cmp2` (after CQ-CMP-18): slots 84, 85, 77 empty after take, shift, drag, swap; dodge ring hotbar 8, mana ring 9, helmet with `{Damage:0}` only; no creativecompat:curio / Cosmetic* keys; after Transfer Items ring 0 aura_ring, ring 1 mana_ring, backpack, belt, pendant, dodge ring in the inventory, helmet back in cosmetic slot 46. Alone in a fresh client (`cli_cmp`): FAIL on the menu desync (#20) |
| CQ-CMP-33 | LOOK | names in the summon replies (Ancient Corpse, Ancient Remains); jar holds maple and cherry cookie; the Sample Syringe tab opens (syringe icon and catalyst, 1/4 pages); shots in `test_captures/judgement/qrun_cli_cmp/` |
| CQ-CMP-37 | LOOK | sneak use on the Item Trash Can opens the filter screen (Filter row, whitelist button); other cans TrashCanWidgetContainerScreen; shots in `test_captures/judgement/qrun_cli_cmp/` |
| CQ-CMP-18 | LOOK | cheap extra (setup for CQ-CMP-19); shots in `test_captures/judgement/qrun_cli_cmp2/` |

TODO: creative-common-publish #21, creative-compat-publish #14, #17 Complete; #15, #16 logged (owner shots); new Bug rows
creative-compat-publish #18 (SQ-PTH-29 ruling), #19 (SQ-PTH-30 fox crosses deep pile), #20 (corpse menu desync on a
fresh client).

Wave 1 for W-P8: the four section 5 blockers are cleared (version_filter WARN gone; CQ-CMP-19, -33, -37 work; mob vanish
fixed). Open: owner shots CQ-CPP-01, CQ-CMP-18, -33, -37 (this section) and section 5's LOOKs; owner call on whether
creative-compat-publish #18 to #20 (Compat pass-through and corpse findings, not regressions of this fix set) block the
Compat upload.

## 7. r1125pub: wave 1 publish gate on the release jars

runner-pub (scratch-test runner subagent) for the session orchestrating the wave 1 publish (Creative Common 1.3.0,
Creative Compat 1.0.0, Raspberry Pie 1.0.0; W-P8 in [plan_wave1_publish.md](../plans_archive/plan_wave1_publish.md)). Owner authorized
the boots (2026-11-25, chat). Results `perf/runs/r1125pub/`, perf session r1125pub (bulk run, capture on).

### 7.1 Scope

`perf/runs/r1125pub/ids.txt`, 170 ids: r1124gate's 148 plus the Compat rows added since (SQ-SRM-*, SQ-IP-15 to -21,
SQ-PTH-11). Server plan (`qrerun.py`, `perf/runs/r1125pub/plan.json`): 132 rows, 58 drive steps with the boots. Client
rows after the server drive: the 32 CQ-* ids, CQ-CMP-19 first and alone in a fresh client (creative-compat-publish #20
fix, bfe2cde04). Key fixes verified: SQ-PTH-29 (fox on top of snow, G11), SQ-PTH-30 (fox does not cross the 8-layer
leaf pile), CQ-CMP-19.

### 7.2 Jars and preflight

| Jar | Stamp in mods/ (jarstamp.py, 12:47) | sha1 |
|---|---|---|
| creativecommon-1.3.0.jar | 1.3.0+527c190ee.2611251243 | 267de525164405536ba13f08e765ddafb46d5455 |
| creativecompat-1.0.0.jar | 1.0.0+527c190ee.2611251243 | c9da160950c426e94593f43687d7a590d819fecd |
| creativedevtools-1.0.0.jar | 1.0.0+527c190ee.2611251243 | 9f6042c10d1789fa82698210bdbedc23708ad7ce |
| solRaspberryPie-1.0.0.jar | 1.0.0+8f883cd64 (unchanged) | cb71f0ccc76834ef24e7b060c272dba62163941f |

`jarstamp.py pending`: Calendar and Loot have newer bfe2cde04 builds in build/libs. `NOSWAP=1`
(`perf/runs/r1125pub/env.sh`), as r1125w1 (6.1): Calendar has no source change since the installed 5729e53f7 build;
Loot is a wave 2 jar and the installed 16c9e8ace build is the one r1124w7 and r1125w1 ran. DROPJARS as r1124w7 (4
jars without a mod_sides.md row). `check_all.py --fast`: 44 run, 0 failed. `game_jvms.sh` empty, 86 GB free on /.

Pre-screen (`perf/runs/r1125pub/prescreen.txt`): 3 likely. SQ-SRM-03 fixed (its Nether `forceload add 0 0` did not
cover the `fill -1 100 -1 ...` corner in chunk -1: `forceload add -1 -1 1 1`). SQ-MELT-24 (End coordinates) and
SQ-PTH-11 (`zpth watchnew ... 100 1 1091.5 ...` read as a coordinate: ticks, interval, x) are false positives. 96 stale:
44 rows outside SMK and RPS (`perf/runs/r1125pub/stale_reviewed.txt`) set `@reviewed 2026-11-25` after the source
diffs since db212e956 were read: today's Compat changes are Snow! Real Magic parts A and B (new gated Srm mixins, an SRM
branch in `Melting`, salt source layer odds), item physics surface floating and families, the corpse screen and fox
leaf-pile fixes, and doc lines; none changes what those rows check (MixinSwitches unchanged: SQ-CMP-23 still 36 keys).
SMK (46, whole jar trees as sources) and RPS (6, the removed libs.csv) left as r1124w7 did. `prescreen2.txt` after: 2
likely (the false positives), 53 stale.

### 7.3 Run notes

- 12:47 RUNNER.md claimed (idle since 10:47, no game JVM).
- 12:51 perf session r1125pub open (systemd user scope `r1125pub-perf`); drive started as user unit `r1125pub-drive`
  (`perf/runs/r1125pub/start_drive.sh`, log `drive_main.out`): 58 steps, 132 rows. Driver ETA 20:22.
- 12:55 to 13:04 steps 1, 3, 4 (full pack) failed at boot: `Failed to load datapacks` (debug.log only; the driver reads it
  in latest.log as "not ready"), cause `NullPointerException ... Gson.getAdapter ... "p_13781_" is null` in
  `SimpleJsonResourceReloadListener.prepare`. Step 2 (cc_only set, no Creative Delight) booted. One jstack (step 4,
  `perf/runs/r1125pub/s03_jstack.txt`): main thread already returned. Cause: Creative Delight 1.1.0+bfe2cde04.dirty-0f95d5
  (installed 11:58, rabbit trap port): `RabbitTrapCatches` builds its static `INSTANCE` before the static `GSON`, so the
  listener's Gson is null; every full-pack boot fails, a client opening a world too. Product bug in a non-publish jar:
  TODO `mod-integration #27` (high), not fixed in-run. The `Couldn't read tag list creativecompat:physics/family/...`
  errors after it are a consequence (packs closed after the failure).
- 13:05 environment workaround (run default 2: jar set of the scratch srv): new `OVERRIDEJARS` option in
  `tools/scratch_query/prep_srv.sh` (copies a named jar over the srv/mods jar of the same name before the pin);
  `perf/runs/r1125pub/env.sh` sets it to the last good Creative Delight build, 1.1.0+cd71f1db5.dirty-624770 (sha1
  bf4c57f5, r1125w1's pinned copy kept as `perf/runs/r1125pub/jars/creativedelight-1.1.0.jar`; it carries the shipping
  bin, no rabbit trap and no Snow! Real Magic part B `SaltLayerBlock` overrides). SQ-SRM-10 (salt layers never scooped:
  the part B override is in that Creative Delight class) skipped (`drive/skip.txt`), deferred to a run on a fixed
  Creative Delight jar. SQ-CEN-09 (step 1) queued in `rerun.txt` before the cause was known; it reruns on the resume.
- 13:06 drive resumed (user unit `r1125pub-drive2`, `resume_drive.sh`); step 1 prep log `override: creativedelight-1.1.0.jar`,
  `Done (10.278s)` at 13:08.
- 13:19 SQ-CM-43 FAIL (product, Compat 527c190ee): `creativecompat:physics/floats` (n 7604) holds `minecraft:composter`
  but none of the 12 `creativedelight:*_composter`; item physics #2 (656eee24c) replaced the explicit composters floats
  line in `item_physics_tags.js` with generated families built from the 2026-11-19 dump, before the composters moved
  to Creative Delight. TODO `item-physics #8`. Rest of the row passes.
- 13:34 step 9 (CMP section 4: SQ-CMP-23, -25) boot crashed at mod construction: `ConcurrentModificationException` in Create: Dreams & Desires `DesiresCreate` init (the known third-party registration race, gotchas.md Boot and shutdown); the driver waits out its 600 s cap (wait_ready does not read crash-reports), so the step fails about 13:44. Rerun by `drive resume` at the end.
- 14:13 step 21 (IP section 1, new item physics rows): BF-FIX SQ-IP-18, -19: the height checks used `execute as @e[tag=X]
  if entity @s[y=..,dy=..]`, whose box sits at the command source (spawn) x/z, not the item, and the heights were one
  block low (the basin tops are y -55 blocks, so the surface is -54.11 = -55 + 8/9). The read values match the
  documented springs exactly: leaves and string -54.16 (skim depth 0.05), planks -54.26 (float 0.15), cobblestone -63;
  lava sword, crimson planks, netherite -54.19 (lava 0.08), diamond block -63, oak planks burned. Fix: `at @s` and the
  -54.x boxes (IP.qb); queued in `rerun.txt`. SQ-IP-20 FAIL (substance): leaves and planks both at -59.875 on a 3-layer
  snow (doc: leaves -59.625, planks -59.75), TODO `item-physics #9`; selector fixed too. SQ-IP-21 FAIL: rocket and ice
  still there after 6 s on a lit campfire, TODO `item-physics #10` (row placement not ruled out). SQ-IP-17 LOOK.
- 13:50 qdrive.py (scratch tooling, for the reruns and later drives; the running driver keeps its loaded copy):
  `wait_ready` returns at a `Crash report saved to` line instead of waiting out 600 s, and the one-reboot retry also
  covers the construction-time `ConcurrentModificationException` (`Failed to create mod instance`) flake.
- 14:2x BF-FIX SQ-MELT-23: boot line and tag counts stale since the Snow! Real Magic fold-in (+7 meltable, saltable, ultra-warm instant: 42 / 51 / 15); my preflight stale review marked it reviewed without checking the counts. Counts fixed (MELT.qb), queued.
- 14:37 SQ-PST-08, -11 PASS; SQ-PST-11b FAIL, winter/spring 0.30 (limit 0.35 to 0.85; r1124w7 0.25): repeat of TODO `creative-calendar #1` (the reject hit is the row's old `pbot remove s5pd`, as r1124w7).
- 14:46 SQ-LE-03 FAIL: repeat of TODO `potions/potion-buckets #5` (dispensed Swiftness potion bucket, no cloud; Creative Brewing, not a wave 1 jar).
- 15:00 SQ-SG-03 FAIL: the unsheared control patches kept 24 of 24 again (no spread on the full pack), repeat of TODO `creative-calendar #2`; SQ-SG-02 LOOK.
- 15:40 BF-FIX SQ-SRM-09: 5 -> 3 layers passes; no item left after the first scoop (the kill found none) while the far 1-layer scoop dropped its snowball: the survival bot 1.5 blocks from the pile picked the 2 snowballs up. `pbot pickup m9 off` added (SRM.qb), queued. SRM section 1: SQ-SRM-02, -03 (forceload fix), -04 PASS; -01, -05 LOOK. Section 2: SQ-SRM-08, -11 PASS.
- 15:4x SQ-TPF-10 FAIL: repeat of r1124w7 (lightning-killed cows drop nothing; Debugify MC-206922, `largecontent/mod-additions #80`; third-party, not wave 1).
- 15:59 SQ-WT-03 PASS; SQ-WT-04 FAIL as r1124w7: offers one above the row in both modes (Loot on 31 not 30, off 7 not 6), reject hit on the KubeJS recipe parse lines; tracked on TODO `creative-common-publish #19` (Creative Loot, wave 2). SQ-TPF-19 PASS; SQ-TPF-18 BATCH-FAULT as r1124w7 (MC-2025 off in the shipped Debugify config; not simple).
- 16:02 SQ-IP-15 FAIL (long-standing, r1102b, r1103w, r1106spf): Ascension sword stays on the ground at y -60; Fleeting pushed the golem (40.5,40.5 -> 44.6,37.4). Logged on TODO `items/item-physics #3`. Its 'plain on the ground' check has the same missing `at @s` as SQ-IP-18 (not fixed: second issue on a failing row). SQ-IP-16 LOOK.
- 16:26 drive r1125pub done 57/58; resumed 16:27 for step 9 (CMP-23, -25 booted clean, both LOOK); 16:28 58/58. Rerun drive `r1125pubr` (`rerun.plan.json`: SQ-IP-18, -19, SQ-MELT-23, SQ-SRM-09) started 16:29.
- 16:39 rerun r1125pubr done (3 steps): SQ-SRM-09 PASS (pickup off confirms the bot pickup cause); SQ-IP-18, -19, SQ-MELT-23 LOOK with every check passing.
- 16:41 client: a first `run_captures.py serve` started as a systemd service died with it (serve returns after the launch, the unit stopped and took the client): relaunched 16:44 in a user scope (`r1125pub-client2`), pid 3992220; GAME/mods = mods/ with the 4 unlisted jars dropped and the same Creative Delight override (`--jar`; `jarstamp.py diff`: only creativedelight differs). 16:46 `cli_cmp19`: CQ-CMP-19 first and alone in the fresh client: all 45 checks pass, no corpse IndexOutOfBounds (the #20 fix works); LOOK for shots.
- 16:53 owner-requested row change (relayed by the orchestrator): in CMP.qb every `> kill @e[type=corpse:corpse]` (21 lines) is followed by `sleep 1` and `> kill @e[type=item]` (a killed full corpse drops its inventory, the items piled up across the CQ-CMP rows). Rows touched: CQ-CMP-14 (3 kills), -15 (2), -18 (3), -19 (3), -20 (2), -21 (2), -22 (3), -26 (3). None skipped: no row reads item entities after a kill, and the client world has nothing else whose items a row checks, so the world-wide selector is safe. `qrun.py lint` 0 E (26 W, as before). These 8 rows had already run in `cli_cmp19` / `cli_cmp`: rerun after client block 1 -> `cli_cmp_r`.
- 16:47 to 16:59 client block 1 (`cli_block1.sh`): `cli_cmp` (13 CQ-CMP rows), `cli_cc13` (4), `cli_ltp`, `cli_melt`, `cli_cen`,
  `cli_cpp`: every check passes; CQ-LTP-17 PASS, the rest LOOK (shots for the owner and judges).
- 17:00 `cli_cmp_r` (the 8 rows with the owner's item cleanup): CQ-CMP-14, -15, -18, -20, -21, -22, -26 LOOK, every check
  passes. CQ-CMP-19 FAIL: in part (b) the corpse opens as `CorpseInventoryScreen` with no widgets, so `click_widget
  Transfer Items` fails and the golden helmet does not return to cosmetic slot 46. Rerun alone 17:03 (`cli_cmp19b`): same.
  With the cleanup the player dies with only section items (empty main inventory); before it, part (a)'s dropped items
  were most likely picked back up, so the 16:46 fresh run (and r1125w1) passed. Product finding in a publish jar (the
  creative-compat-publish #20 empty-main path): TODO `creative-compat-publish #21` (high). The 16:46 fresh-client result
  (no IndexOutOfBounds desync) still stands for #20's desync half.
- 17:06 CQ-RPI-94: own client launch (`--config config/solraspberrypie-client.toml:effects:fleetFootedFov=0.5`, fresh config copy, same jar set) -> `cli_rpi94`: 10 checks pass, LOOK (view shift shots). JFR dumped for both clients (`perf/runs/r1125pub/jfr/`).
- 17:08 to 17:35 Raspberry Pie isolated pair block (`qrun.py pair`, server `qmodset.py build` with NOSWAP=1: `rps only` +
  Common, Devtools, KubeJS, Rhino, Architectury in `perf/runs/r1125pub/rpsA`, Raspberry Pie cb71f0cc, Common 527c190ee;
  the client drops the other 419 jars, `rps_drops.txt`; three names with `[...]` turned into `?` globs after the first
  try aborted on them). `pair_rps`: CQ-RPS-02, -03, -05, -09 LOOK (every check passes); CQ-RPS-14 BATCH-FAULT as r1124w7
  (empty change picker, no Confirm; needs the rewrite); CQ-RPS-15 launched without its `--config extraWidth="x"` (runner
  error) -> `pair_rps15` with it: LOOK, every check passes. CQ-RPS-12: server `rpsB` with the `rps_fixture.py table`
  rps12 copy (srv copy sha1 689e2fbe, instance jar cb71f0cc untouched, re-pinned) -> `pair_rps12`: LOOK, 65 checks pass.
- SQ-IP-21 third check (campfire intact) was a regex fault too: the `state` value is quoted (`state="minecraft:campfire[...]"`);
  regex fixed in IP.qb, the campfire was intact. The row stays FAIL on the rocket and the ice.
- Perf: session r1125pub stopped 17:3x; `report` run (summary `perf/sessions/r1125pub/summary.md`). Client JFR dumps in
  `perf/runs/r1125pub/jfr/` (block 1 client and the CQ-RPI-94 client; the pair clients were stopped by `qrun.py pair`
  without a dump).
- 17:4x three scratch-judge agents judged all open LOOKs of the server rows (judge-r1125-a and the others). BF-FIX SQ-CMP-03, -06, -07 (CMP.qb) by the judges.
- 17:45 to 17:48 rerun drive `r1125pubr2` (same `env.sh`: NOSWAP, OVERRIDEJARS Creative Delight cd71f1db5): SQ-CMP-03 and -07 PASS; SQ-CMP-06 BATCH-FAULT (second fault: the server's copied `kubejs/exported` tag dump returns `{}` for item and block tags alike; the row needs a live tag read, not simple).
- 2026-11-25 write-back: SQ-SRM-05 FAIL (snowed pad 1 reports 81 grass, want 1; snow may have melted at randomTickSpeed 1000, not probed) logged as TODO `mod-integration #37`. SQ-MT-06 and SQ-PSM-09 stay INCONCLUSIVE (note only: a hungry whale hunt and mob counts too small). SQ-CPP-05 look text corrected (startup order is creativecommon, creativecompat_helpers, startup_scripts, creativecompat, ...); SQ-MELT-23 reclassify cause text corrected (MELT.qb, not RES.qb).

### 7.4 Verdicts

Latest result per row over `perf/runs/r1125pub/s00_res` to `s57_res`, `cli_cc13`, `cli_cen`, `cli_cpp`, `cli_ltp`, `cli_melt`,
`cli_rpi94`, `cli_cmp19`, `cli_cmp19b`, `cli_cmp`, `cli_cmp_r` (supersedes `cli_cmp` for CQ-CMP-14, -15, -18, -20 to -22, -26; with
`cli_cmp19b` for CQ-CMP-19), pairs `pair_rps`, `pair_rps15`, `pair_rps12`, reruns `perf/runs/r1125pubr/s00_res` to `s02_res` and
`perf/runs/r1125pubr2/s00_res` (`qrun.py table`, regenerated 2026-11-25 after the owner screenshot review, 7.5). Counts (165 rows): PASS 134, FAIL 16, INCONCLUSIVE 5, BATCH-FAULT 4, OWNER 1, LOOK 1. The owner's screenshot review is done (7.5); its judged rows are in the table; only CQ-CMP-26 stays LOOK. Folders reviewed (`test_captures/judgement/` folders `qrun_cli_cc13`,
`qrun_cli_cen`, `qrun_cli_cmp_r`, `qrun_cli_cmp`, `qrun_cli_cpp`, `qrun_cli_melt`, `qrun_cli_rpi94`, `qrun_pair_rps`,
`qrun_pair_rps15`, `qrun_pair_rps12`. Not run: SQ-SRM-10 (needs a fixed Creative Delight jar, 7.3), CQ-RPI-90, -95 (draft: owner
row, two real players).

**Wave 1 verdict.** Creative Compat is still blocked only by the earlier server and client findings: `creative-compat-publish #21` (CQ-CMP-19), `item-physics #8`, `#9`, `#10`
(SQ-CM-43, SQ-IP-20, SQ-IP-21) and `items/item-physics #3` (SQ-IP-15, long-standing). Disagreement for the owner, not resolved here:
the TODO row `items/item-physics #3` and `item_physics.md` line 28 say it is fixed (forced `isNoGravity` cause), while SQ-IP-15 still fails
this run (Ascension sword stays at y -60). Creative Common and Raspberry Pie: screenshot review done (7.5, owner, 2026-11-25), no blockers; its findings (salt tooltips, corpse names, trash can sneak menu, food adjustment hover) are non-blocking TODO rows. New FAIL without an earlier row: SQ-SRM-05 (`mod-integration #37`). Separate: the Creative Delight bfe2cde04 boot blocker
(`mod-integration #27`), worked around in this run by the cd71f1db5 override.

FAILs and faults, one line each:

- SQ-CM-43: Creative Delight composters missing from `creativecompat:physics/floats`: `item-physics #8`.
- SQ-IP-20: skimmers sink into snow layers like planks: `item-physics #9`. SQ-IP-21: rocket and ice on a lit campfire neither pop nor burn: `item-physics #10`.
- SQ-IP-15: Curse of Ascension item does not rise (long-standing): `items/item-physics #3`.
- CQ-CMP-19: empty-main corpse opens without Transfer Items: `creative-compat-publish #21`.
- SQ-SRM-05: `mod-integration #37`.
- SQ-PST-11b (`creative-calendar #1`), SQ-SG-02, -03 (`creative-calendar #2`), SQ-LE-03 (`potions/potion-buckets #5`), SQ-TPF-10 (`largecontent/mod-additions #80`), SQ-WT-04 (`creative-common-publish #19`): repeats, not wave 1 jars.
- BATCH-FAULT: SQ-CMP-06 (live tag read needed), SQ-PTH-11 (stale expectations vs the 2026-11-15 ruling), SQ-TPF-18 (MC-2025 off), CQ-RPS-14 (empty picker). INCONCLUSIVE: SQ-MT-06, SQ-PSM-09. OWNER: SQ-IP-19 (ash count not probed).

Boot blocker found and worked around: `mod-integration #27` (Creative Delight rabbit trap, every full-pack boot).

| ID | Result | Evidence |
|---|---|---|
| SQ-CEN-09 | PASS | one makes line: creativecompat:createsplashing/cardboard_box_to_weathered_cardboard_box_by_splashing, serializer create:splashing, result creativeengineering:weathered_cardboard_box*1; old Compat id unknown (judge-r1125-a) |
| SQ-CGE-17 | PASS | shell.txt: judge same PASS 9 types ratio 1.000; zombie and bot 0.016 in the End with End listed, 0.08 after gravityDimensions=overworld (judge-r1125-a) |
| SQ-CGE-18 | PASS | shell.txt: first judge low PASS 9 types ratio 0.200 (item 4.914 vs 24.570); second judge same PASS 9 types ratio 1.000 with overworld-only list (judge-r1125-a) |
| SQ-CM-38 | PASS | warped composter level 6, vanilla composter level 5 after 30 seeds; sneaking pie places farmersdelight:pumpkin_pie (judge-r1125-a) |
| SQ-CM-41 | PASS | 7 checks passed |
| SQ-CM-43 | FAIL | no line matches /verb=tag kind=item tag=creativecompat:physics/floats n=\d+ ids=(?=\S*creativedelight:spruce_composter\b)(?=\S*creativedelight:crimson_composter\b)(?=\S*creativedelight:warped_composter\b)(?=\S*creativedelight:twisted_composter\b)/; open look 1: recipe from 7 spruce slabs (rdetail line); composters tag 13, the Common tag empty, no creativecommon composter registered; floats holds the wood composters; an empty spruce composter drops itself |
| SQ-CM-42 | PASS | boot2 expects spruce/crimson/chest/stand matched; chest data creativedelight:birch_composter x2, stand hand x1; swaps 12 block + 12 item ids remapped; 0 Missing/unknown creativecommon composter lines (judge-r1125-a) |
| SQ-CMP-01 | PASS | 3 checks passed |
| SQ-CMP-03 | PASS | creativecompat 2 of 2 files loaded, helpers run, [item_physics] canonical tags line printed (item_physics.js#159) |
| SQ-CMP-04 | PASS | dumpphysics ran: 20659 items, 3464 survive lava, ItemPhysicSplit class loaded (judge-r1125-a) |
| SQ-CMP-05 | PASS | expects: CMP tnt item burned and CMP fireproof item survived both matched (judge-r1125-a) |
| SQ-CMP-06 | BATCH-FAULT | orchestrator 2026-11-25: block placed and creativeengineering:weathered_cardboard_box given; the tag read is from the server's copied kubejs/exported dump, which returns {} for item and block tags alike (second fault after the judge's fix): needs a live tag read (/cdevtest tag verb) instead of the dump; not simple |
| SQ-CMP-07 | PASS | [paintings] 445 of 445 modded painting variants built from 416 sources, no immersive_paintings load error |
| SQ-CMP-08 | PASS | 0 Error occurred while handling event / ReferenceError in server.log; compat scripts loaded (judge-r1125-a) |
| SQ-CMP-10 | PASS | shell: [corpses] at line 441, skeletonTime 168000, emptyDespawnTime 6000, netherWitherTime 24000, noDecayDimensions the_end (judge-r1125-a) |
| SQ-CMP-11 | PASS | c11a Stage 1b, c11b Stage 0b, c11b DeathTime 541L at game time 460 (judge-r1125-a) |
| SQ-CMP-13 | PASS | game time 2210; Stage lines in order 1b, 2b, 0b (judge-r1125-a) |
| SQ-CMP-16 | PASS | PASS: c16a Pos y -60.0 (column floor) (judge-r1125-a); PASS: c16b Pos y -49.28 (water surface); skeletonsSink = true, sinkSpeed = 0.1 (judge-r1125-a) |
| SQ-CMP-17 | PASS | PASS: shell: sectionedScreen = true, curioCap = 24 (judge-r1125-a); PASS: c17 {Remains: 0b, DeathTime: 3384L, Ancient: 0b, Stage: 0b, EmptiedAt: -1L} (judge-r1125-a) |
| SQ-CMP-23 | PASS | true keys 36; cmp_mixin_check listed 112 applied 99 skipped by gate 13, all absent-mod mixins (Copycat, Cozy, MCA, OreExcavation, Quark, SRM) plus client-only CorpseGuisMixin and Breezy; no FAIL line (judge-r1125-a) |
| SQ-CMP-25 | PASS | 4 script lines; pack 39 jar 39 tags 2 (judge-r1125-a) |
| SQ-CMP-27 | PASS | first boot carry-over lines 1; pagesOff = [seasoning, tipped_arrows], no old keys; latest.log after restart 0 carry-over lines (judge-r1125-a) |
| SQ-CMP-28 | PASS | SOLID_VINE_FERTILE_STATE and HOPS_PLACED said; hops_vine does not have property fertile (judge-r1125-a) |
| SQ-CMP-34 | PASS | 5 checks passed |
| SQ-CMP-35 | PASS | trashcans jar count 0; trash can mixin or class mentions in log 0 (judge-r1125-a) |
| SQ-CMP-24 | PASS | snowrealmagic jar count 0; ClassCastException/NoClassDefFoundError count 0; row expects (snow stayed) passed (judge-r1125-a) |
| SQ-CPP-01 | PASS | metal_dusts n=15 with IE dusts and zinc_grit, bark n=20 IW barks; tag load failures 2 as in r1123/r1124 (creategoggles mekanism); removed list present (judge-r1125-a) |
| SQ-CPP-02 | PASS | [zsa] result echo_shovel enchantments=true name=true; selftests all fail 0 (judge-r1125-a) |
| SQ-CPP-03 | PASS | bottle recipe iebottling/create_potion/minecraft_swiftness_regular -> swiftness potion; refinery -> LINGERING swiftness (276 lingerification recipes) (judge-r1125-a) |
| SQ-CPP-04 | PASS | 0 Error parsing recipe, 0 KubeJS [ERROR]; swiftness bottle recipe found (judge-r1125-a) |
| SQ-CPP-05 | PASS | physics/floats n=489; 0 scrap errors; 0 KubeJS ERROR in server and startup logs (startup order text in look is stale: real order is creativecommon, creativecompat_helpers, startup_scripts, creativecompat) (judge-r1125-a) |
| SQ-FCK-24 | PASS | 7 checks passed |
| SQ-FCK-25 | PASS | 7 checks passed |
| SQ-GSH-10 | PASS | pane 27 blue shards (20-40), framed glass 40 clear shards (20-60), no GlmMerge line |
| SQ-GSH-11 | PASS | GlmMerge line 191 entries, no glass_shards skip; pane 27 blue shards |
| SQ-GSH-12 | PASS | no glass_shards line; pane drops nothing, glass 64 clear shards (Quark 40-80) |
| SQ-IP-17 | PASS | 24 families, no tag error; counts same order as 9.7 (fewer items in scratch set) |
| SQ-IP-18 | PASS | leaves/string -54.16, planks -54.26, 5 s and 10 s equal, cobblestone -63; both IP18 says printed |
| SQ-IP-19 | OWNER | sword/crimson -54.19, diamond block -63, planks burned; no ash line ('IP19 ash left' absent, ash count not probed) |
| SQ-IP-20 | FAIL | no line matches /IP20 leaves on top/; leaves and planks both rest at -59.875 (want leaves -59.625, planks -59.75); not a probe fault |
| SQ-IP-21 | FAIL | no line matches /IP21 rocket gone/; no line matches /IP21 ice burned/; no line matches /\[cdevtest\] verb=state pos=360,-60,300 state=minecraft:campfire/; rocket not gone, ice not burned after 6 s (only iron survives); campfire-state regex also needed quoting (fixed in qb) |
| SQ-MELT-21 | PASS | merged line names [melting]; saltRange=2 endNoFire=false printed; old toml has no [melting] |
| SQ-MELT-22 | PASS | carried-over line names [melting]; COMPAT-TOML-CREATED; saltRange=2 endNoFire=false |
| SQ-MELT-23 | PASS | salt 40 fire 123 as dump; saltable 51 meltable 42 (boot line 42/51, moved by added mods per row note); old creativecommon tags 0; melts say OK |
| SQ-MELT-24 | PASS | true: setblock refused, flint refused, soul fire kept; false: both fires placed |
| SQ-PST-08 | PASS | 4 checks passed |
| SQ-PST-11 | PASS | 3 checks passed |
| SQ-PST-11b | FAIL | shell exit 1: PST11b: spring [84, 82, 77] mean 81.0; winter [26, 27, 19] mean 24.0; winter/spring 0.30 (pass 0.35-0.85); /(Unknown (item/block/block type/entity)/does not (have/accept)/Incorrect argument for command/Unknown or incomplete command/That position is not loaded/No player was found/no such bot/no such item/Invalid (block state/tag)/\[(zq/s5)\] (error/no player)/\[cdevtest\] .*(done=0/error=))/ matched: [25Nov2026 14:35:31.900] [Server thread/INFO] [net.minecraft.server.MinecraftServer/]: no such bot; open look 1: season left at mid_spring for the rest of the boot (SQ-PST rows end here) |
| SQ-PTH-11 | BATCH-FAULT | stale row: snowball/pearl from z 995.5 break in edge cell z 1000.7 (ruling plan_passthrough 2026-11-15), P ends at y -60 not in cube; q11 watch 300 t ends at y -56.94 before leaving; fb11 watch n=0. Not simple (expectations vs ruling) |
| SQ-PTH-29 | PASS | 6 checks passed |
| SQ-PTH-30 | PASS | 2 checks passed |
| SQ-LE-03 | FAIL | no line matches /LE03 swiftness cloud/; no line matches /(?i)has the following entity data: .*(swiftness/minecraft:speed/Id: 1b)/ |
| SQ-TI-00 | PASS | [moss] section present in creativecompat-common.toml (biomeTint, tintStrength in the same generated section; shell head cut the keys) |
| SQ-RFX-35 | PASS | all six class names count >0 (MmlibFoodPropertiesMixin 2) |
| SQ-RPI-96 | PASS | 7 checks passed |
| SQ-RPS-01 | PASS | one Diet ladder line in latest.log (grep -c 1), exact text |
| SQ-RPS-10 | PASS | 6 checks passed |
| SQ-RPS-07 | PASS | maxDiversity 11.9666; Diversity table summary: 3 ids skipped (mod not loaded); nosuchmod:thing not named |
| SQ-RPS-04 | PASS | loose solapplepie-1.19.2-2.2.0.jar beside solRaspberryPie-1.0.0.jar; one Diet ladder line; no duplicate error |
| SQ-RPS-11 | PASS | server checks pass (Done, ladder line, no recipe parse error); crafting is CQ-RPS-12 |
| SQ-RPS-13 | PASS | 6 checks passed |
| SQ-SG-02 | FAIL | unsheared patch also 24 of 24 (no spread; known TODO creative-calendar #2) |
| SQ-SG-03 | FAIL | count /Successfully filled 24 block/ = 4, wanted == 2; all four fills 24 (unsheared controls did not spread; known TODO creative-calendar #2) |
| SQ-SMK-01 | PASS | 11 checks passed |
| SQ-SMK-02 | PASS | 4 checks passed |
| SQ-SMK-03 | PASS | 4 checks passed |
| SQ-SMK-04 | PASS | 3 checks passed |
| SQ-SMK-33 | PASS | 11 checks passed |
| SQ-SMK-34 | PASS | 5 checks passed |
| SQ-SMK-35 | PASS | 5 checks passed |
| SQ-SMK-36 | PASS | 3 checks passed |
| SQ-SMK-37 | PASS | 12 checks passed |
| SQ-SMK-38 | PASS | 3 checks passed |
| SQ-SMK-39 | PASS | 3 checks passed |
| SQ-SMK-40 | PASS | 5 checks passed |
| SQ-SMK-51 | PASS | 5 checks passed |
| SQ-SMK-52 | PASS | 4 checks passed |
| SQ-SMK-53 | PASS | 3 checks passed |
| SQ-SMK-54 | PASS | 9 checks passed |
| SQ-SMK-55 | PASS | 2 checks passed |
| SQ-SMK-56 | PASS | 5 checks passed |
| SQ-SMK-05 | PASS | 8 checks passed |
| SQ-SMK-06 | PASS | 3 checks passed |
| SQ-SMK-07 | PASS | 3 checks passed |
| SQ-SMK-08 | PASS | 4 checks passed |
| SQ-SMK-09 | PASS | 9 checks passed |
| SQ-SMK-10 | PASS | 4 checks passed |
| SQ-SMK-11 | PASS | 4 checks passed |
| SQ-SMK-12 | PASS | 8 checks passed |
| SQ-SMK-13 | PASS | 4 checks passed |
| SQ-SMK-14 | PASS | 2 checks passed |
| SQ-SMK-15 | PASS | 6 checks passed |
| SQ-SMK-16 | PASS | 5 checks passed |
| SQ-SMK-17 | PASS | 2 checks passed |
| SQ-SMK-18 | PASS | 10 checks passed |
| SQ-SMK-19 | PASS | 3 checks passed |
| SQ-SMK-20 | PASS | 3 checks passed |
| SQ-SMK-21 | PASS | 8 checks passed |
| SQ-SMK-22 | PASS | 4 checks passed |
| SQ-SMK-23 | PASS | 2 checks passed |
| SQ-SMK-24 | PASS | 7 checks passed |
| SQ-SMK-25 | PASS | 6 checks passed |
| SQ-SMK-26 | PASS | 4 checks passed |
| SQ-SMK-27 | PASS | 3 checks passed |
| SQ-SMK-28 | PASS | 2 checks passed |
| SQ-SMK-29 | PASS | 9 checks passed |
| SQ-SMK-30 | PASS | 3 checks passed |
| SQ-SMK-31 | PASS | 2 checks passed |
| SQ-SMK-32 | PASS | 2 checks passed |
| SQ-SNP-06 | PASS | 13 checks passed |
| SQ-SRM-01 | PASS | [creativecalendar] SRM line once (the shell grep of 3 also counts 2 creativecompat lines); no injection failure |
| SQ-SRM-02 | PASS | 2 checks passed |
| SQ-SRM-03 | PASS | 1 check passed |
| SQ-SRM-04 | PASS | 2 checks passed |
| SQ-SRM-05 | FAIL | pad 1 (snowed) replace fill reports 81 grass (want 1); pad 2 81. Snow may have melted at rts 1000 (not probed) |
| SQ-SRM-08 | PASS | 2 checks passed |
| SQ-SRM-09 | PASS | 4 checks passed |
| SQ-SRM-11 | PASS | 4 checks passed |
| SQ-SRM-12 | PASS | 7 ice blocks of 50 columns (3 to 20) |
| SQ-TPF-10 | FAIL | no line matches /Test passed, count: [1-9]/ |
| SQ-TPF-18 | BATCH-FAULT | reclassified from FAIL: runner-pub, 2026-11-25: as r1124w7: the row expects the MC-2025 fix's saved AABB, but MC-2025 is off in the shipped debugify.json (thirdparty_fixes.md rule 2); needs a fix-on boot or a base-only rewrite (section prep, not simple); no line matches /has the following entity data/; open look 1: no "p2025-out" line in fix (an escape = MC-2025); base: any "p2025-out" = bug reproduced; a total below 25 with no "out" line is a death (r1114: cramming, suffocation), not the bug; the 12 "unloaded" checks print Test failed |
| SQ-TPF-19 | PASS | 1 check passed |
| SQ-WT-03 | PASS | 7 checks passed |
| SQ-WT-04 | FAIL | no line matches /#a has 30 \[wt4\]/; no line matches /#b has 6 \[wt4\]/; /(Unknown (item/block/block type/entity)/Incorrect argument for command/Unknown or incomplete command/That position is not loaded/Found no elements matching)/ matched: [25Nov2026 15:58:49.514] [KubeJS Recipe Event Worker 0/WARN] [KubeJS Server/]: Error parsing recipe create:milling/compat/biomesoplenty/burning_blossom[create:milling]: {"type":"create:milling","condi |
| SQ-IP-15 | FAIL | no line matches /IP15 ascension above start/; no line matches /IP15 plain on the ground/; Ascension sword stays at y -60 (not risen); Fleeting pushed golem 40.5/40.5 -> 44.6/37.4; plain/ascension says missing (volume selector without at @s); TODO items/item-physics #3 |
| SQ-IP-16 | PASS | dump yes, unclassified 366 (<650), netherite_scrap fire_resistant_item, block-item rows carry material/sound |
| SQ-MT-04 | PASS | squid 30 m 32.0->30.3; 10 m tp 15.3->31.8; orca at 10 stays 14.2->15.8; glow squid same pattern |
| SQ-MT-05 | PASS | 30 m: health 160 unchanged; 10 m: dist 6.0->5.5 no flight, whale hp 160->130->49 |
| SQ-MT-06 | INCONCLUSIVE | [giant_squid] absent (0); squid and whale hp unchanged in 60 s, whale swam off (76,57,-39 -> 112,58,-37) so no hunt; row says inconclusive, rerun when whale hungry |
| SQ-CMP-12 | PASS | 4 checks passed |
| SQ-PSM-09 | INCONCLUSIVE | counts too small: squid 0, glow squid 6 (1 baby), dolphin 0; no mobcap line recorded |
| CQ-CC13-01 | PASS | text: config reload logged at 16:53:40 after the levelCaps edit (luck amp 2 -> 0), none for the unchanged rewrite, one at 16:53:47 for the revert (luck amp 2); 2 reloads total |
| CQ-CC13-02 | FAIL | owner screenshot review 2026-11-25, non-blocking for wave 1: ice shows Saltable (ok); Salt Melt lacks a 'usable on ice and snow' line, the standard salt dust should have it too; the salt dust item shows the removed-item tooltip (owner) |
| CQ-CC13-03 | PASS | owner screenshot review 2026-11-25, non-blocking for wave 1: Nausea shows no level (owner) |
| CQ-CC13-04 | PASS | owner screenshot review 2026-11-25, non-blocking for wave 1: composters look good (owner) |
| CQ-CEN-02 | PASS | owner screenshot review 2026-11-25, non-blocking for wave 1: weathered cardboard box looks good (owner) |
| CQ-CPP-01 | PASS | owner screenshot review 2026-11-25, non-blocking for wave 1: Haste applies from the pumped tank and shows on the in-world UI (owner) |
| CQ-LTP-17 | PASS | 9 checks passed |
| CQ-MELT-02 | INCONCLUSIVE | owner screenshot review 2026-11-25, non-blocking for wave 1: the shot shows nothing (no tooltip captured) (owner) |
| CQ-RPI-94 | PASS | owner screenshot review 2026-11-25, non-blocking for wave 1: screenshot looks good; Fleet-Footed still needs the in-game feel check (CQ-RPI-76) (owner) |
| CQ-CMP-19 | FAIL | click_widget: no widgets (screen CorpseInventoryScreen); slot_item: slot_item: no line matches /golden_helmet/; open look 1: (a) the slot_item checks show the shift-clicked, dragged and hotbar-swapped items left their section slots and sit in the inventory with no tag (no nbt on the dragged ring and the swapped helmet); the shift-clicked dodge ring is in the first player line. (b) second player line: ring slot 0 holds aura_ring (put there after death), ring slot 1 mana_ring (its own index), dodge_ring in Inventory (its slot was taken), backpack in back, travel belt in belt, cloud pendant in necklace; the cosmetic helmet is back in its cosmetic slot. Hand: the extra Additional Items stack (no real-death source in this kit) |
| CQ-CMP-14 | PASS | owner screenshot review 2026-11-25, non-blocking for wave 1: corpses render correctly (owner) |
| CQ-CMP-15 | PASS | text: player nbt curios:inventory ring StacksHandler Stacks Slot 0 botania:dodge_ring, absent from Inventory (only iron_chestplate Slot 102); slot_item 46 golden_helmet ok earlier |
| CQ-CMP-18 | PASS | owner screenshot review 2026-11-25, non-blocking for wave 1: all curios and cosmetic armor show in the corpse (owner) |
| CQ-CMP-20 | PASS | owner screenshot review 2026-11-25, non-blocking for wave 1: the corpse's iron helmet shows once the gold helmet is removed (owner) |
| CQ-CMP-21 | INCONCLUSIVE | owner screenshot review 2026-11-25, non-blocking for wave 1: necklace renders on the corpse; belt and elytra inconclusive (owner) |
| CQ-CMP-22 | PASS | owner screenshot review 2026-11-25, non-blocking for wave 1: skeleton wears armor correctly (owner) |
| CQ-CMP-26 | LOOK | open look 1: (with the CQ-CMP-18 shots) own_wings: the living player's wings, left red, right the banner; skeleton_custom: the skeleton's wings show the same dye and banner; skeleton_vanilla: plain vanilla elytra wings |
| CQ-CMP-30 | PASS | owner screenshot review 2026-11-25, non-blocking for wave 1: recipe page on/off works (owner) |
| CQ-CMP-31 | PASS | owner screenshot review 2026-11-25, non-blocking for wave 1: WTHIT shows 0.43x walking through powdered sugar, which is correct (the row's 0.9 expectation is stale) (owner) |
| CQ-CMP-32 | PASS | owner screenshot review 2026-11-25, non-blocking for wave 1: Clark wine tooltip looks good (owner) |
| CQ-CMP-33 | FAIL | owner screenshot review 2026-11-25, non-blocking for wave 1: mixed cookie jars and the Sample Syringe tab look good; both corpses are named Corpse, not Ancient Corpse / Ancient Remains (owner) |
| CQ-CMP-36 | PASS | owner screenshot review 2026-11-25, non-blocking for wave 1: trash can works; owner: remove '(deleted on close)' from the label (owner) |
| CQ-CMP-37 | FAIL | owner screenshot review 2026-11-25, non-blocking for wave 1: sneaking on the trash can opens the old menu (owner) |
| CQ-RPS-02 | PASS | text: 'Unknown recipe: solapplepie:food_book' (Apple Pie recipe gone); book + food tooltips read Diet Log; drink gave solraspberrypie:liquid_diet_log; Controls entry not read here |
| CQ-RPS-03 | PASS | owner screenshot review 2026-11-25, non-blocking for wave 1: Sol book (Diet Log) looks good (owner) |
| CQ-RPS-05 | PASS | owner screenshot review 2026-11-25, non-blocking for wave 1: respec drops correctly; the vanilla ladder does not need 5 foods to activate (fine) (owner) |
| CQ-RPS-09 | FAIL | owner screenshot review 2026-11-25, non-blocking for wave 1: the food adjustment hover does not match the diversity it applies (owner) |
| CQ-RPS-14 | BATCH-FAULT | reclassified from FAIL: runner-pub, 2026-11-25: as r1124w7 (BATCH-FAULT): the change picker is empty (only Regeneration I unlocked, already in slot 1), so no Confirm exists; needs a rewrite with more foods (not simple); click_widget: no widget labeled "Confirm"; open look 1: after_drop3: slots 1 and 2 keep their effects, slot 3 empty and grayed; drop3_confirm lists only slot 3 and its effect as lost; changed pages: the 5 oldest of the 12 foods gone from the Last meals grid and the history, E1 - E2 = what they gave (change1_confirm); death pages: grid and history empty; E3 = apple's full 1.00 (an aged-out food counts in full again) |
| CQ-RPS-15 | INCONCLUSIVE | owner screenshot review 2026-11-25, non-blocking for wave 1: food dict inconclusive (owner) |
| CQ-RPS-12 | PASS | owner screenshot review 2026-11-25, non-blocking for wave 1: liquid Diet Log looks good (owner) |

### 7.5 Owner screenshot review (2026-11-25)

The owner reviewed the client screenshots (`test_captures/judgement/` folders listed in 7.4) on 2026-11-25. Output of the
review, in the owner's words: "ice has saltable, looks good. salt melt should have 'usable on ice and snow' tooltip, as well as
the standard salt dust (the 'the salt' salt dust item is shows the removed item tooltip. nausea doesnt show a lvl. composters look
good. CQ-MELT-02 shows nothing. haste applies from the pumped tank, and shows on the in world ui. weathered cardboard box looks
good. corpses render correctly. all curios and cosmetic armor show in the cropse. the corpses iron helmet shows once the gold helmet
is removed. necklace renders on corpse, belt and elytra inconclusive. skeleton wears armor correctly. recipe page on/off works.
wthit powdered sugar shows .43x walking through, which is correct. clark wine tooltip looks good. mixed cookie jars look good,
sample syringe looks good, both corpses are named corpse. trash can works correctly, but remove (deleted on close) from label.
sneaking on trashcan opens old menu. fleetfooted needs in game eval still but screenshot looks good. sol book looks good. respec
drops correctly, and vanilla ladder doesnt need 5 foods to activate (thats fine). food adjustment hover doesnt match the diversity
it applies. liquid diet log looks good. food dict is inconclusive."

Ruling (owner, 2026-11-25): none of these findings blocks the wave 1 publish.

Verdicts recorded with `qrun.py judge ... --by owner` (RES dirs `cli_cc13`, `cli_cen`, `cli_cmp`, `cli_cmp_r`, `cli_cpp`, `cli_melt`,
`cli_rpi94`, `pair_rps`, `pair_rps12`, `pair_rps15`):

- PASS: CQ-CC13-03, -04, CQ-CPP-01, CQ-CEN-02, CQ-CMP-14, -18, -20, -22, -30, -31, -32, -36, CQ-RPI-94, CQ-RPS-03, -05, -12.
- FAIL (non-blocking): CQ-CC13-02 (salt tooltips), CQ-CMP-33 (corpse names), CQ-CMP-37 (sneak opens the old menu), CQ-RPS-09
  (food adjustment hover vs applied diversity).
- INCONCLUSIVE: CQ-MELT-02 (empty shot), CQ-CMP-21 (belt and elytra), CQ-RPS-15 (food dict).
- Not covered, stays LOOK: CQ-CMP-26 (wings).

Follow-ups: TODO rows and row fixes are logged in the TODO rows citing "owner screenshot review 2026-11-25".

## 8. r1125blk: wave 1 blocker reruns

Owner request (chat 2026-11-25): run the rows left before the wave 1 publish: CQ-CMP-19 (`creative-compat-publish #21`),
the Compat client boot (`#25`, covered by the CQ-CMP-19 client launch), SQ-CM-43 (`item-physics #8`), SQ-IP-20 (`#9`),
SQ-IP-21 (`#10`), and the Raspberry Pie isolation rows (`raspberry-pie-publish #1`: SQ-RPS-01, -04, -10, -11 server;
CQ-RPS-02, -03, -09, -12 isolated pair; SQ-RPS-08 superseded). Targeted run, perf capture skipped.

### 8.1 Jars and preflight

- Installed jars (NOSWAP=1, `perf/runs/r1125blk/env.sh`): Common 1.3.0+ce5a48182.dirty-f76642, Compat
  1.0.0+5f9fb5197.dirty-94c18b, Raspberry Pie 1.0.0+ce5a48182.dirty-99714f, Devtools 1.0.0+8321c7e04.dirty-9c6649. These are
  the fix builds, not release jars (W-P6 rebuild from a clean commit still to do).
- Creative Delight: installed 1.1.0+bfe2cde04.dirty-0f95d5 still fails every full-pack boot (`mod-integration #27`);
  OVERRIDEJARS = r1125pub's cd71f1db5 copy, as in section 7.
- `check_all.py --fast`: 1 FAIL, tab_indent in two scratch tools (`cmp_mixin_check.py`, `shot_sheet.py`), fixed with
  `tab_indent.py --apply` (run default 2).
- Pre-screen: BF-FIX SQ-IP-20, -21: their pads lay outside every forceload when run without SQ-IP-18 (the section's
  forceload line is there; SQ-IP-21's x 358 to 362 is outside it even then): each row now forceloads its own pad and
  removes it (IP.qb); lint clean. SQ-RPS-01, -04, -10, -11 stale only on client `DietLogPages.java`: run as written.

### 8.2 Run notes

- 22:32 server drive `r1125blk` started (user unit `r1125blk-drive`, 6 steps, 7 rows).
- 22:41 drive done 6/6 (22:32 to 22:41). Every check passed; LOOKs judged from text by the runner: SQ-CM-43 PASS (floats
  n 7616 holds all 12 Creative Delight wood composters), SQ-IP-20 PASS (leaves -59.625, planks -59.875), SQ-IP-21 PASS
  (rocket popped, ice burned, iron kept, campfire intact), SQ-RPS-01, -04, -10, -11 PASS.
- 22:41 full-pack capture client launched (`start_client.sh`, user scope `r1125blk-client`; 4 unlisted jars dropped,
  Creative Delight cd71f1db5 override) for CQ-CMP-19; its start also checks `creative-compat-publish #25`.
- 22:47 CQ-CMP-19 FAIL (product, Compat 5f9fb5197.dirty-94c18b): no widgets on the sectioned CorpseInventoryScreen. Cause: the Corpse mod's updateButtons runs every containerTick and its all-empty branch clears widgets without nulling takeItems; CorpseInventoryScreenMixin gates on takeItems != null, so it adds the button on the first tick only. TODO creative-compat-publish #21 back to Bug. Client start: no IllegalClassLoadError or mixin failure in the client log (creative-compat-publish #25 OK). Client stopped. rpsA, rpsB built (NOSWAP, no CD override needed), rps12 table in the rpsB copy, re-pinned; client drops 418 jars.
- 22:47 to 22:54 Raspberry Pie isolated pair (`pair_rps.sh`): `pair_rps` CQ-RPS-02, -03, -09 and `pair_rps12` CQ-RPS-12 (rpsB): every check passes (205). CQ-RPS-02 PASS from text; -03, -09, -12 LOOK on shots (`test_captures/judgement/qrun_pair_rps*`, owner). Both JVMs stopped by qrun pair; game_jvms.sh empty.

### 8.3 Verdicts

| ID | Result | Evidence |
|---|---|---|
| SQ-CM-43 | PASS | rdetail: 7 spruce slabs -> spruce composter; creativedelight:composters n=13, creativecommon:composters n=0, no creativecommon composter item or block; physics/floats n=7616 holds all 12 creativedelight wood composters; empty spruce composter drops itself 20/20 (runner-blk) |
| SQ-IP-20 | PASS | leaves -59.625, planks -59.875 exactly as documented (runner-blk) |
| SQ-IP-21 | PASS | rocket gone, ice burned, iron survives; campfire still lit at 360 -60 300 after the pop, no block damage (runner-blk) |
| SQ-RPS-01 | PASS | grep -c 'Diet ladder:' = 1; line reads 'Diet ladder: 44 rungs, 4 slots, 8 pool effects' (runner-blk) |
| SQ-RPS-10 | PASS | 6 checks passed |
| SQ-RPS-04 | PASS | srv/mods has solapplepie-1.19.2-2.2.0.jar beside solRaspberryPie-1.0.0.jar; one 'Diet ladder:' line, Done, no duplicate error (runner-blk) |
| SQ-RPS-11 | PASS | recipe loads clean (no parse or ingredient error); crafting covered by CQ-RPS-12 in this run (runner-blk) |
| CQ-CMP-19 | FAIL | click_widget: no widgets (screen CorpseInventoryScreen); slot_item: slot_item: no line matches /golden_helmet/; open look 1: (a) the slot_item checks show the shift-clicked, dragged and hotbar-swapped items left their section slots and sit in the inventory with no tag (no nbt on the dragged ring and the swapped helmet); the shift-clicked dodge ring is in the first player line. (b) second player line: ring slot 0 holds aura_ring (put there after death), ring slot 1 mana_ring (its own index), dodge_ring in Inventory (its slot was taken), backpack in back, travel belt in belt, cloud pendant in necklace; the cosmetic helmet is back in its cosmetic slot. Hand: the extra Additional Items stack (no real-death source in this kit) |
| CQ-RPS-02 | PASS | 45 checks pass; 'Unknown recipe: solapplepie:food_book' (Apple Pie's book recipe gone); book + potato crafted the Diet Log, book + potion the Liquid Diet Log with its tooltip; Controls entry not read (runner-blk) |
| CQ-RPS-03 | LOOK | open look 1: the Diet Log diversity page shows the same total as `solrp diversity get` (bread 0.80 plus golden apple 4.00 at Apple Pie's decay weights) and the meal list shows bread and golden apple; cake has no item tooltip value (a placed block; Apple Pie counts its slices when eaten), so the cake read only shows its lines |
| CQ-RPS-09 | LOOK | open look 1: pickers: Regeneration I at 5 and 9 (gone from 13, flat Regeneration at 10), Jump Boost I, Luck I (gone from 17.5 up), Night Vision, Water Breathing, Fire Resistance, Jump Boost II as they unlock; Speed, Haste and Strength in no picker shot; nothing_eaten pages: the diversity icon is a vanilla seed (or rotten flesh / spider eye); div50 pages (Overview, Diet Ladder, Milestones): unlock icon an awkward potion, permanent-buff icon a diamond, slot icon an item frame; owner by hand on the div50 Overview page: hovering the Adjustment meal reads "This meal: 50" (its Full meal line the entry's own value), the same as the current diversity (raspberry-pie-publish #35, fixed 2026-11-25) |
| CQ-RPS-12 | LOOK | open look 1: liquid_log: the drinks newest first with the third drink (potion) on top, milk below it, still listed after the bread was eaten (the state sync without a drink list kept the client's list) |

Counts: PASS 8, LOOK 3, FAIL 1

Wave 1 state after r1125blk: item-physics #8 to #10 and the Raspberry Pie isolation rows are clear (owner shots left on CQ-RPS-03, -09, -12); creative-compat-publish #21 is a Bug again (cause above) and blocks Compat 1.0.0; #25 boot clean.

## 9. r1125blk2: fix check for creative-compat-publish #21 and mod-integration #27

Owner request (chat 2026-11-25): run the tests for the two fixes built after section 8 (commit c432549b2): Compat
1.0.0+ce1c1a033.dirty-d93d5b (`CorpseInventoryScreenMixin` gates on the corpse), Creative Delight
1.1.0+ce1c1a033.dirty-99c878 (`RabbitTrapCatches` GSON before INSTANCE). Installed jars, NOSWAP=1, no Creative Delight
override. Owner judged the section 8 Raspberry Pie shots (CQ-RPS-03, -09, -12) good: PASS by owner.

- 23:32 to 23:35 drive `r1125blk2` (SQ-CM-43, full pack group A): boot `Done (10.504s)`, no `Failed to load datapacks`;
  SQ-CM-43 PASS (12 checks).
- 23:37 full-pack capture client (`start_client.sh`, 4 unlisted jars dropped, no `--jar` override), `cli_cmp19`:
  CQ-CMP-19 PASS (45 checks; Transfer Items on the sectioned screen, cosmetic helmet back in slot 46). Client stopped,
  game_jvms.sh empty. Perf capture skipped.

| ID | Result | Evidence |
|---|---|---|
| SQ-CM-43 | PASS | 12 checks on Creative Delight ce1c1a033 without the override; full-pack boot Done |
| CQ-CMP-19 | PASS | 45 checks; Transfer Items clicked, helmet in cosmetic slot 46, curios back in their slots |
| CQ-RPS-03 | PASS | owner shots (section 8 run) |
| CQ-RPS-09 | PASS | owner shots (section 8 run) |
| CQ-RPS-12 | PASS | owner shots (section 8 run) |

## 10. r1126gp: untested gameplay fixes before the wave 1 upload

Owner request (chat 2026-11-26): run the Testing rows whose gameplay fix had no passing test: SQ-CMP-39, -40, CQ-CMP-41
(`creative-compat-publish #13`), CQ-CMP-37 (`#16`), CQ-RPS-14 (`raspberry-pie-publish #24`, `#26`), SQ-IP-15
(`items/item-physics #3`). Targeted run, perf capture skipped.

### 10.1 Jars and preflight

- Installed release jars, NOSWAP=1 (`perf/runs/r1126gp/env.sh`): Common 1.3.0+f16c9ef00, Compat 1.0.0+f16c9ef00,
  Raspberry Pie 1.0.0+f16c9ef00 (clean, the wave 1 upload jars). DROPJARS: the 4 unlisted jars as r1125blk.
- `check_all.py --fast`: 1 FAIL, test_queue_rows (rows edited before status_index re-rendered them); fixed by
  `status_index.py`, `--fast --changed` clean.
- Row fixes before the run (run default 11 and owner request): BF-FIX SQ-IP-15: the two volume selectors had no
  `at @s` (r1125pub note), now `execute as @e[tag=..] at @s if entity @s[y=..,dy=..]`. CQ-RPS-14 rewritten: 12 vanilla
  foods gave 7.12 diversity, only Regeneration I unlocked, so the change picker was empty; 5 more foods (cooked
  porkchop, cooked mutton, golden carrot, pumpkin pie, rabbit stew) to pass Jump Boost I at 8.8. CQ-CMP-41 steps written
  (was draft): capture client, Nether start and warped forest shots with the switch on, off and on again in the capture
  game's own config copy. CQ-CMP-37, CQ-RPS-14 stale only on doc and hover-fix sources: `@reviewed 2026-11-26`.
- Pre-screen: 2 steps, 0 findings.

### 10.2 Run notes

- 00:42 server drive r1126gp started (user unit r1126gp-drive, 2 steps, 3 rows).
- 00:47 server drive done 2/2 (00:42 to 00:47): SQ-CMP-39, -40, SQ-IP-15 every check passed, LOOKs judged PASS from text. 00:47 Raspberry Pie isolated pair for CQ-RPS-14 (`qmodset.py build` rps only, `pair_rps.sh`, 418 client drops as r1125blk).
- 00:57 CQ-RPS-14 pair done: every check passed, PASS (text plus runner-read shots). A `run_captures.py serve --help` launched a client by mistake (pid 1463980, no drops, no row run); it exited when its shell was stopped. 00:57 full-pack capture client (`start_client.sh`, user scope r1126gp-client, 4 unlisted jars dropped).
- 00:58 client up (pid 1468957, Compat 1.0.0+f16c9ef00 in GAME/mods). `cli_cmp`: CQ-CMP-37 LOOK (every check passed).
  01:00:33 CQ-CMP-41 ABORT: the client died natively on its first step, `/execute in minecraft:the_nether run tp`:
  SIGSEGV in libc from `GL11C.nglDrawElements` <- `BufferUploader` <- `RenderTarget` blit <- `LevelRenderer`, during the
  dimension change while Distant Horizons 3.0.2 shut its overworld render state down. Same stack as the DH End-entry
  crash (resource pack bench; archived `pack/server #33`, "not reproduced") and `gameplay/tnt-and-portal #38`
  (Immersive Portals). Evidence: `perf/runs/r1126gp/crash_cmp41/` (hs_err, client log). Treated as an environment fault
  for the fog row: client relaunched with `--drop "DistantHorizons-*.jar"`, CQ-CMP-41 rerun alone. Finding for the owner.
- 01:05 client relaunched without Distant Horizons (pid 1482985): `cli_cmp41` CQ-CMP-41 every check passed, the
  Nether teleport worked; the switch applied live from the capture game's config copy. Client stopped 01:07,
  game_jvms.sh empty. Row text fixes: CQ-CMP-41 "teal-blue" -> the warped forest's dark purple fog (vanilla 0x1A051A);
  CQ-RPS-14 E3 is the apple's own value (0.51), not 1.00.

### 10.3 Verdicts

| ID | Result | Evidence |
|---|---|---|
| SQ-CMP-39 | PASS | the three moved script lines once each; moved recipes present; no flower tag strays; 0 moved script paths in the jar |
| SQ-CMP-40 | PASS | no `mixin/...$` class, `corpse/LooseAdditionalItems.class` present, `[nether_fog] enabled = true` |
| SQ-IP-15 | PASS | Ascension sword rose from y -55 to -30.71; Fleeting pushed the golem 40.5/40.5 -> 42.58/40.26; no mixin errors |
| CQ-RPS-14 | PASS | 27.49 after the slot 3 drop, slots 1 and 2 kept; change to Luck I ages out the 5 oldest foods (15.56 -> 13.96); death 0.00; apple counts in full again |
| CQ-CMP-37 | PASS | sneak on the Item Trash Can opens the mod's filter screen; the other three cans their usual screens, with and without sneak |
| CQ-CMP-41 | PASS | red (#3F0905) in Nether Wastes and the warped forest with the switch on, the biome's own fog with it off, red again; client without Distant Horizons |

Counts: PASS 6, FAIL 0. Finding: Distant Horizons 3.0.2 crashed the full-pack client on a `/tp` into the Nether
(TODO row below). Wave 1: every row with an untested gameplay fix now passes.
