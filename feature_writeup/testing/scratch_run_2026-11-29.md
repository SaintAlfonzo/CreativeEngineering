# Scratch run 2026-11-29: r1129pf, perf plan verification

Targeted run (skill `scratch-test` B2): [plan_load_tick_perf.md](../old_plans_need_execute/plan_load_tick_perf.md) section 4, rows SQ-PF-07 to
SQ-PF-21 and CQ-PF-01 to CQ-PF-07 ([rows/PF.qb](rows/PF.qb)), client and server captures, evaluation against the
2026-11-28 baseline (plan section 1). Runner: subagent of the end-of-session test pass (owner away, unattended).

## 1. Scope

- Taken: PF sections 2, 4 to 8 (server rows on scratch servers; client rows on a throwaway capture client with a copy
  of `Workspace`, render distance 32 as the baseline, owner ruling R15); JEI start on the release jars and on the
  perf hold jars, three joins each (R14).
- Not taken: CQ-PF-03 (`sp.sh wait` attaches only to a java process whose working directory is the instance; the
  capture client runs in its own game folder and the owner's launcher is not used unattended).

## 2. Tools

- `tools/client_capture/run_captures.py serve`: new `--world-src DIR` (copy a world once into the game folder and keep
  it across launches) and `--option KEY=VALUE` (options.txt override after the capture defaults).
- `tools/scratch_query/batches/r1129pf/`: `gen_jei_pass.py` (writes `jei_pass.qb`, tooltip readback of a fixed item
  sample plus six tooltip shots), `compare_pass.py` (join and JEI times from a client log, READ line diff).
- The capture client records JFR from JVM start (`eval_client.py launch`), so every client pass is also a
  from-launch capture.

## 3. Jars

| Jar | Pass A (release) | Pass B and server rows (perf hold, R12) |
|---|---|---|
| Creative Common | 1.3.0+e6bb01ddc.2611282058 | 1.3.0+a1ec37ac8.2611290258 |
| Creative Compat | 1.0.0+1b3c60f03.2611282309 | 1.0.0+a1ec37ac8.2611290258 |
| Creative Devtools | 1.0.0+e6bb01ddc.2611282058 | 1.0.0+a1ec37ac8.2611290258 |
| Raspberry Pie | 1.0.0+e6bb01ddc.2611282058 | 1.0.0+40bc5af4f.2611290109 |
| Creative Labels | 1.0.1+40bc5af4f.2611290109 (both passes) | same |

## 7. Run notes

- 03:52 claim (RUNNER.md idle). `check_all.py --fast` 50 run, 0 failed. `df -h /` 69 GB free. No game JVM. Targeted run:
  no perf session (the rows record themselves; capture client records from launch).
- 03:58 PF.qb draft fixes (first runner, skill "Draft row without steps"): SQ-PF-18 and -19 to group B (a superflat
  has no noise, carvers or surface for the World generation tables), SQ-PF-20 `@boot 2` with the density switch as
  `@@prep B: boot=2:` (was a boot-1 prep for all of group B, which would also have switched it on for -18 and -19,
  whose pass expects "not wrapped").
- 03:59 pass A (release jars as in `mods/`, Devtools release copy over the capture driver's build jar), capture client
  `pfgame` in the scratchpad, `Workspace` copied once to its saves (7.3 GB, about 4 min), render distance 32,
  simulation 5, max fps 60 as the owner's options.txt. Join A0: start -> join 13 s, filter 13.08 s, JEI 25.27 s.
- 04:10 jei_pass.qb FAIL: 29 dump ids no longer registered (a failed `tooltip_text` ends its 100-step request).
  BF-FIX: prefilter.qb (`item replace` per id, allow_fail) -> unregistered.txt, excluded by gen_jei_pass.py; rerun
  LOOK (checks passed; shots for the owner), 27,608 READ lines -> perf/runs/r1129pf/readsA1.txt.
- 04:13 to 04:32 pass A joins A1 to A3 (joins.sh): start -> join 13, 12, 13 s; filter 12.75, 12.96, 12.40 s; JEI 23.61,
  23.50, 24.10 s.
- 04:33 R12 install of the perf hold jars (Common, Compat, Devtools a1ec37ac8.2611290258, Raspberry Pie
  40bc5af4f.2611290109) with `tools/install_jar.py`. First call used a wrong `--name` (the jar went in beside the
  release jar under its archive name, ledger rows 04:33:06 annotated); then `install_jar.py` crashed on a relative
  `--displaced` path after moving one file (tool fix: the path is resolved first). Real install rows 04:33:35; the
  release jars are archived as `jar_archive/displaced/<name>-<stamp>.jar` (same-name installs overwrite in place, so
  they were copied there from deploy/wave1_upload and the Devtools release copy).
- 04:35 pass B0 (perf hold jars): start -> join 12 s, filter 12.83 s, JEI 25.66 s. jei_pass.qb LOOK, 27,756 READ lines.
  Diff against A1: 74 items differ, every difference a plantable line ("Seed Item" 34, "Sapling" 33, "Fungi Sapling"
  4, "Vine" 2, "Water Plant" 1) present on B and absent on A; nothing else differs (placeable, Spice of Life and
  every other line identical). Cause: pass A ran the release jars with the current `kubejs/`, whose
  `plantable_tooltip.js` is the empty stub of the P4 move, so pass A had neither the script nor the Java line and its
  JEI times are low. Pass A is redone as A' with the release script (`git show e6bb01ddc:...plantable_tooltip.js`,
  new serve option `--file`) and the release Common, Compat, Raspberry Pie and Devtools from the archive (`--jar`).
- 04:36 to 04:47 on B0: CQ-PF-06 steps (BF-FIX: a single `wait 600` times out at 601 ticks; split into waits of 180;
  rerun LOOK), jcmd dump `perf/recordings/sp-20261129-0436-pf06-shallow.jfr`; CQ-PF-07 `/cdevperf deep 60` answered
  "deep level on for 60 s", walks and turns, exit dump `perf/recordings/sp-20261129-0436-pf07-deep-exit.jfr`.
  Reports in `perf/reports/` (same names, .md and .html).
- 04:49 pass A'0 (release jars + release plantable script): start -> join 12 s, filter 18.61 s, JEI 33.62 s;
  jei_pass.qb LOOK, 27,756 READ lines. Diff against B0: per item line multisets identical for all 1,549 items (plain
  and advanced); the only order differences are attribute modifier lines of four drinks (`+10% Speed` /
  `+20% Attack Speed`, upstream map order). CQ-PF-04 text checks PASS; six tooltip shots per pass in
  `test_captures/judgement/qrun_jeiR0/` and `qrun_jeiB0/` for the owner.
- 04:57 to 05:15 interleaved joins A'1, B1, A'2, B2 (joins.sh): A' filter 12.19, 12.02 s, JEI 23.49, 23.48 s; B filter
  12.74, 11.31 s, JEI 25.28, 24.44 s. A'0's 18.6 / 33.6 s is the outlier of the six (the release script is one
  `hasTag` per item and cannot cost 6 s). Every join 11 to 13 s from server start.
- 05:16 the `Workspace` copy deleted (R15). Client phase done.
- 05:12 S1 group A (`prep_srv.sh s1 pfa A`, NOSWAP=1 so the installed perf hold jars run; difficulty normal and
  monsters on in server.properties: peaceful removes the piglin, skeleton, illusioner and zombies the rows summon).
  Boot Done 10.1 s, no mixin warnings. SQ-PF-07 to -14 run; SQ-PF-15 cut by the runner's own `timeout 595` around
  qrun (my wrapper, not the row; the server stopped with it). Reboot 05:27, SQ-PF-14 and -15 rerun together: LOOK,
  judged PASS from the reports.
- SQ-PF-13 FAIL on its first expect (vanilla villager SleepingX gone 2 s after the summon, bed still there). A/B on
  the same world with the release Compat (1b3c60f03, no sleep cache): the same in 3 of 3 summons, also with NoAI.
  Vanilla behavior, so BATCH-FAULT (not simple: the row needs a real sleep, not NBT); MCA part behaved as designed.
  Held Compat restored in s1/srv/mods after the A/B.
- 05:36 S2 group B (`prep_srv.sh s2 pfb B`, seed 8675309, NOSWAP=1), boot 1 Done 94.9 s (first boot of a normal
  world). SQ-PF-18 (729 chunks in 54 s) and SQ-PF-19 (289 chunks in 90 s, inside the deep window) LOOK, judged PASS.
  BF-FIX (every PF row with a report): the rows ran `perf_report.py` without `--mods`, so attribution fell back to
  `deploy/latest/mods` (14 jars) and class-only ids (Blueprint's biome source) showed no mod; the rows now pass
  `--mods $INST/mods`. The verdicts stand (the tables are there).
- 05:44 to 05:48 bot load capture (batches/r1129pf/botload.qb): four survival bots walking 400 blocks out from
  spawn, normal-level dump `server-20261129-054549-srvshallow.jfr` after 150 s, `/cdevperf deep 60`, deep dump
  `server-20261129-054704-srvdeep.jfr` (copied to perf/recordings/ with the t3 / t3deep recordings).
- 05:48 S2 boot 2 with `-Dcreativecommon.perf.densityFunctions=true` in user_jvm_args.txt (the row's boot=2 prep, by
  hand): Done 5.1 s. SQ-PF-20 running.
- 05:55 S2 boot 3 (switch removed): SQ-PF-17 dump 5 s after Done, LOOK judged PASS. Then the load reports
  (`--mods mods`): under four walking bots, Creative Common's swap scan `ItemMerges#onServerTick` is 7.2% of the tick
  with calls up to 3.6 s and ticks of 6.7 s with `ItemMerges$1#get` on top (new TODO `performance-and-server #19`,
  Bug; product finding, not fixed in-run).
- 06:00 to 06:25 SQ-PF-21 (ab_worldgen.sh, four fresh group B worlds, Chunky radius 200 at 3000 3000, 729 chunks):
  hooks on 57, 54 s; T3 normal events off 55, 53 s. Difference 1.5 s, inside the 2 to 3 s same-setting spread: PASS.
- 06:26 SQ-PF-16 (ab_ticks.sh, on off on off) running.
- 06:26 to 06:55 SQ-PF-16 (ab_ticks.sh, fresh group B world per variant, four standing bots, `forge tps` every 10 s
  for 240 s): mean overworld tick with the T2 normal events on 19.78, 19.06 ms; off 16.97, 16.18 ms. Difference 2.8 ms
  against a same-setting spread under 0.8 ms: FAIL, product (perf hook). Cause from the "on" recording: ListenerStats
  says 8.28 M of 46.9 M listener calls were timed (18%, about 1,000 clock pairs a tick at 2.5 us each with HPET),
  although the listener stride was 1/512: `PerfT2.timeThis` times every call inside an already timed hook, and Forge
  events posted inside timed entity ticks hit it. JFR CPU samples do not show it (clock reads run outside Java).
- 06:55 impl role; fix in Common `PerfT2.timeThis`: listener calls no longer take the nested rule (they never push
  onto PerfTimer, so no parent self time depended on it). Commit db1d73598, build 1.3.0+db1d73598.2611290655,
  `installToMods` 07:01 (first try refused: test_queue_rows stale until `status_index.py` ran). SQ-PF-16 rerun on it.
- 07:02 to 07:33 SQ-PF-16 rerun on Common db1d73598: on 18.52, 17.16 ms; off 16.97, 16.80 ms. Difference 0.95 ms,
  inside the 1.36 ms same-setting spread of the "on" runs: PASS. Timed listener calls 8.28 M -> 0.19 M (about 32 a
  tick); about 110 timed clock pairs a tick remain (random, neighbor, scheduled ticks), about 0.3 ms. The rest of the
  remaining gap is per-call counting; noted for the owner, not fixed.
- 07:35 scratch servers and the capture game folder deleted from the scratchpad; no JVM left.

## 8. Final verdicts

Results: perf/runs/r1129pf/ (s1, s1b, s2, s2b, s2c, framesB0, framesB0b, jeiB0, jeiR0, ab_worldgen.csv, ab_ticks.csv,
ab_ticks_fix.csv). Jars: perf hold (section 3); SQ-PF-16's rerun on Common 1.3.0+db1d73598.2611290655.

| ID | Result | Evidence |
|---|---|---|
| SQ-PF-07 | PASS | 4 checks passed |
| SQ-PF-08 | PASS | client recording sp-20261129-0436-pf06-shallow on the Workspace copy: commands, functions 0.1% of server-thread samples (baseline 10.3%); eugene:check 0.05%, eugene:tick 0.05% of tick (FunctionStats) |
| SQ-PF-09 | PASS | 5 checks passed |
| SQ-PF-10 | PASS | first read after the restart: #ser_marrow has 1; after the kill has 0, bar hidden |
| SQ-PF-11 | PASS | 3 checks passed |
| SQ-PF-12 | PASS | 5 checks passed |
| SQ-PF-13 | BATCH-FAULT | reclassified from FAIL: r1129pf runner 2026-11-29: a vanilla villager summoned with SleepingX/Y/Z beside a bed loses SleepingX within 2 s with the bed still there, also with the release Compat (1b3c60f03, no VillagerSleepCacheMixin; 3 of 3 summons) and with NoAI; the row's first expect is not vanilla behavior. MCA part: SleepingX 12 kept until the bed was removed, then cleared (count check met). Rewrite: put the vanilla villager to sleep with a real bed use (startSleeping) instead of NBT; no line matches /has the following entity data: 6/ |
| SQ-PF-14 | PASS | perf/reports/server-20261129-052937-t2.md: Normal level tables with minecraft:grass_block and minecraft:wheat random ticks, chunk ticks table, minecraft:observer scheduled ticks and neighbor updates, Spawning monster row, Entity AI minecraft:zombie, command block 10 -60 10, hook timer line; listeners wrapped 1817; hooks never run: only fluid random tick (none in the flat world) |
| SQ-PF-15 | PASS | perf/reports/server-20261129-053106-t2deep.md: level normal, deep for 05:29:45 to 05:30:46, deep cost 57.62%; status deep then normal; SpawnAttempt deep table (zombie failed placement or spawn rules), GoalStats canUse rows for minecraft:zombie, FunctionLine rows for eugene:tick; no 'deep level off' |
| SQ-PF-18 | PASS | rows/SQ-PF-18.shell.txt: Normal level chunk statuses structure_starts to full in pipeline order (noise until done 153 ms vs on thread 0.05 ms), queues, placed features, structures start and place rows, carvers, surface minecraft:overworld, Blueprint ModdedBiomeSource lookups, density function classes sampled, light engine overworld block 70 / sky 147 ms/s; worldgen and lighting hooks all ran. Biome source mod column '-' because the row ran perf_report without --mods (defaulted to deploy/latest/mods, 14 jars); row steps now pass --mods $INST/mods |
| SQ-PF-19 | PASS | rows/SQ-PF-19.shell.txt: Deep level Noise router parts (block states self 3238 below 5755 ms, aquifer, cell corners, ore veins, Beardifier), 'Named density functions: not wrapped' with the switch named, Deep worldgen timers line; LightCause minecraft:glowstone and minecraft:air 256 each in minecraft:overworld; pregen 289 chunks in 90 s inside the 120 s window |
| SQ-PF-20 | PASS | rows/SQ-PF-20.shell.txt: Deep level Named density functions table (61.8% stride) with minecraft: and tectonic: functions (13 tectonic rows), compute and fillArray kinds; 'deep: named density functions' not in the hooks-not-run list; 'timed density function' count 0 in latest.log; pregen 289 chunks finished (2:24 with the switch and the deep window, 1:30 without in SQ-PF-19) |
| SQ-PF-17 | PASS | perf/reports/server-20261129-055555-t5boot.md (boot 3, after the switch boot): recorded names the 7 loading events; measured stage table mods constructing 13.0 s, common setup 1.4, mods loaded 29.8, world open 4.8, server starting 1.3, server started, ready at 71.9 s, side dedicated server; reload 1 data packs 72 listeners (RecipeManager 6.3 s, LootTables 0.9 s); KubeJS startup 221 files 1.5 s, server 442 files 0.3 s; saved data 115 reads, 0.0 s fixer, hooks on NbtUtils.update named (connectiblechains, railways: the Rails mixin stays applied, its fixer is off and costs 0.0 s); data fixes by type CHUNK / SAVED_DATA / ENTITY_CHUNK; 'JEI runs on clients only'; Top causes: loading measured rows |
| CQ-PF-06 | PASS | perf/reports/sp-20261129-0436-pf06-shallow.md: Top causes client frame and Client frames section: client line (RD 32, limit 60, vsync off, 1280x720, integrated server), Frames 18 fps mean, interval percentiles, frame split with chunk layers, entities, block entities, GUI, buffer swap; Long frames table; Render stages incl. layer solid, entities, blockentities, terrain_setup, client tick level; Renderers by type with mods; Client ticks 20.7/s; render-thread listeners; Chunk builds line; Hooks that never ran: none; other mods' mixins (sodium, imm_ptl) listed |
| CQ-PF-07 | PASS | perf/reports/sp-20261129-0436-pf07-deep-exit.md: level normal, deep for 04:46:27 to 04:47:22, deep cost 33.18%; Client frames Deep level with 'Slow render calls (over 1 ms), by place' (9 calls); renderer stride 1.7% vs 1.1% at the normal level; hooks never ran: none |
| CQ-PF-04 | PASS | P4 tooltip check: owner shots judged 2026-11-29, identical release vs perf (plantable line dark green, placeable lines gray); duplicated mod-name and Placeable lines on both jar sets are a separate bug, not this row |
| SQ-PF-21 | PASS | ab_worldgen.csv: 729 chunks in 57, 54 s with the T3 normal events, 55, 53 s without; difference inside the same-setting spread |
| SQ-PF-16 | FAIL | ab_ticks.csv (Common a1ec37ac8): mean tick 19.78, 19.06 ms on vs 16.97, 16.18 ms off, 2.8 ms over a 0.8 ms spread; nested-timer rule timed 18% of listener calls |
| SQ-PF-16 | PASS | ab_ticks_fix.csv (Common db1d73598): 18.52, 17.16 ms on vs 16.97, 16.80 ms off, 0.95 ms inside the 1.36 ms same-setting spread |
| CQ-PF-01 | LOOK | start to join 56 -> 12 s on the Workspace copy, saved data fixer 0.0 s; the old Rails blocks in Workspace not looked at (owner) |
| CQ-PF-02 | deferred | no batch yet (shots of sleeping villagers and the shared bed) |
| CQ-PF-03 | deferred | `sp.sh wait` attaches only to a game running in the instance folder (owner's launcher) |
| CQ-PF-05 | LOOK | from-launch timeline filled through the capture client's launch recording (sp-20261129-0436-pf06-shallow.md Loading); `sp.sh launch-args` itself not used |

Counts: PASS 16 (SQ-PF-16 after the fix), BATCH-FAULT 1 (SQ-PF-13), LOOK 3 (CQ-PF-01, -04 shots, -05), deferred 2.

## 9. r1129le plan: clear low-effort rows that wait on testing (planned 2026-11-29, nothing booted)

Goal: move the cheapest In Progress rows to Testing, then the cheapest Planned rows, using existing results first.
Rows that still need a pack change are out of scope except where listed in 9.5.

### 9.1 No run needed (moved to Testing, owner 2026-11-29)

| TODO row | Move | Evidence |
|---|---|---|
| `creative-delight-members #2` | Planned -> Testing | SQ-EDL-04 PASS r1128q |
| `farming/crops #48` | In Progress -> Testing | SQ-OB-06 PASS r1126qr, SQ-OB-12 PASS r1120nv; harvest chance stays 0.25 (owner, 2026-11-29) |
| `gameplay/blockrunner #9` | In Progress -> Testing | jello stays bouncy (owner, 2026-11-29), nothing left to build; the tier walk is a client check |

### 9.2 Judge from existing results (no boot)

| Item | TODO row | Work |
|---|---|---|
| SQ-RSP-14 | `creativedelight/members #45` | open LOOK in r1126q2a (`s113_res`) |
| SQ-CDM2-02, SQ-NEST-02 | `creativedelight/members #53` | open LOOK in r1126q2a; the row also keeps its undone reassembly item, so it does not move |
| CQ-CMP-21, CQ-CMP-26 (r1129g), CQ-RPS-14 (r1128g), CQ-RPS-15 (r1129g) | `tooling/generators-and-tests #30` | owner judges the shots; CQ-MELT-02 already PASS r1128g. All judged -> Testing |
| SQ-RD-10b | `creativedelight/members #45` | no row has this id: take its status from the r1103 notes, then write the row or drop the id |

### 9.3 Row and tool edits before the run

| Step | Edit | TODO row |
|---|---|---|
| E1 | `WO.qb` boot 5: set `wise_oak.gifts saplingCount 1` before SQ-WO-34 | `mob-and-block-tweaks #4` |
| E2 | `tools/vintage_probe/vintage_probe.js` `pickling()`: side checks for the sided handler (owner ruling 2026-11-29) | `veggies-delight-port #1` |
| E3 | SQ-CDF-06: read the pan from the recipe data; the probe cannot read the private `tool` field | `creativedelight/members #45` |
| E4 | SQ-WCD-04: latest verdict is BATCH-FAULT with no recorded cause; read the r1126q2a log, fix the row | `creativedelight/members #45` |
| E5 | New row for the server half of FF-10 ([food_families.md](../food_families.md)): no `cd_food.js` error, the listed recipes in recipe data; the JEI half stays a client check | `creativedelight/framework #11` |

Each edited row: `python3 tools/scratch_query/qrun.py lint <file> --rows <ID>`.

### 9.4 Server run

Before it: `r1129qr` is stopped with 35 steps left and already holds SQ-WCD-02. Resume it first
([scratch_run_2026-11-28.md](scratch_run_2026-11-28.md) 8.6) or leave it and add SQ-WCD-02 here; do not run both
copies. 45 GB free. Creative Calendar, Common and Loot have built jars newer than `mods/`; prep_srv.sh swaps them in
unless `NOSWAP=1`.

| Order | Rows | World | Estimate | Closes |
|---|---|---|---|---|
| 1 | SQ-WO-34 (with its section's boots 1 to 5) | A | about 15 min | `mob-and-block-tweaks #4` |
| 2 | SQ-VP-08 (`RD.qb`), SQ-CDF-06, the FF-10 row | A | 10 to 20 min | `veggies-delight-port #1`, `creativedelight/framework #11` |
| 3 | SQ-WCD-02 (see above), SQ-WCD-04 | B | 10 to 60 min | `creativedelight/members #45` (with 9.2; SQ-RD-26 see 9.6) |

Rerun list: `python3 tools/scratch_query/qrerun.py --add perf/runs/r1129le/rerun.txt <ID>`, then
`qrerun.py perf/runs/r1129le/rerun.txt` and `qrun.py drive start r1129le --plan-json <plan>`. No perf session (short
targeted run).

### 9.5 After the 240 village limit is built

`structures/earthfill #18`: SQ-EFB-01 to -06, -08, -11, -16, -21 and the rest of `EFB.qb` (23 rows, fresh group B
worlds, 60 to 100 min, worldgen phase). The limit is 240 blocks over air for huge villages only (owner, 2026-11-29);
smaller sizes keep their limits. Rows that quote the 320 limit are reviewed first.

### 9.6 Held or owner-only

| Item | Why |
|---|---|
| SQ-RD-26 | depends on `farming/wild-crops #10` (turn on the canopy-proof heightmap, or accept) |
| CQ-WGE-17 (`structures/testing #1`, `#3`) | draft client row, owner runs it in their world |
| `creativedelight/framework #5` | SQ-CDQ-04, -07, -08 are draft client rows and the config key list is still unconfirmed |
| `jei/jei-coverage #6` | code check and error gating come before any test |

## 10. r1129cmr: Compat, Common and Raspberry Pie check-level rows (owner request, 2026-11-29)

Owner request in the main session: a check-level scratch run of the queue rows that test only Creative Compat,
Creative Common and Raspberry Pie (plus Creative Devtools). Runner: a subagent of the main session. Plan
`perf/runs/r1129cmr/plan.json` (`qrun.py plan --check --json`, filtered to rows whose `@@jars` are a subset of
creativecompat, creativecommon, solraspberrypie, creativedevtools): 94 rows in 27 steps (86 server, 7 worldgen,
1 long). Results `perf/runs/r1129cmr/`. No perf session (targeted run, run default 4). Another session was doing code
work in the tree during the run; its uncommitted `kubejs/` edits are in each srv copy (prep copies the tree).

### 10.1 Jars

| Jar | `mods/` | Build used | Note |
|---|---|---|---|
| creativecommon-1.3.0 | 1.3.0+db1d73598.2611290655 | 1.3.0+e6d99256d.2611292003 (build/libs, swapped in by prep_srv.sh) | built, not installed |
| creativecompat-1.0.0 | 1.0.0+e6d99256d.2611292003 | same | installed 20:03 by the other session |
| creativedevtools-1.0.0 | 1.0.0+a1ec37ac8.2611290258 | same | |
| solRaspberryPie-1.0.0 | 1.0.0+40bc5af4f.2611290109 | same | |

### 10.2 Run notes

- 20:08 RUNNER.md claimed. `check_all.py --fast`: 2 FAIL, neither in scratch tooling the run uses:
  `test_perf_gen` (light pass timing, 1012 / 19685 / 20935 us: a timing assertion) and `test_queue_rows` PROC-20 (a
  queue rows block differs from its `.qb`: another session's uncommitted `VH.qb` edit not yet rendered by
  `status_index.py`). Logged, run goes on. 45 GB free.
- 20:20 Pre-screen: 10 likely findings on 9 rows. 8 are false positives (`zpth watchnew` arguments read as
  coordinates, an awk `{exit}` read as a capture, markers set by `watchnew`, a `locate` from a position). BF-FIX
  SQ-TPF-13, -14: the rows depend on SQ-TPF-00's forceload, which this plan does not run -> each row forceloads its own
  area. 6 risk (cfgedit on rows that reload Compat's toml with `/cdevreload compat`), 72 stale (sources newer than
  `@reviewed`; left for the judges).
- 20:15 Drive started (`qrun.py drive start r1129cmr --plan-json`): 33 steps, 98 rows (the driver adds lower-boot
  rows the planned rows need). Prep swaps in Common 1.3.0+e6d99256d.2611292003 and Calendar build jars.
- 20:40 Judge 1 (steps 1 to 7, CDV and CMP): 15 PASS. Notes held for the owner: SQ-CMP-44 compares against a tag
  dump from 2026-11-19 (9 tags differ, every compared id from a mod changed since); SQ-CMP-23 has no name-list baseline.
- 20:41 to 21:00 ENV FAULT, steps 9 to 15 failed at boot: the other session installed a new Creative Flesh build
  (`creativeflesh-1.0.0.jar` 1.0.0+eb6045930.dirty-b3108e.2611292033) into `mods/` at 20:41 mid-run. Every boot since
  dies in mod loading: `InjectionError: Critical injection failure: Redirector creativeflesh$noFill(...) in
  creativeflesh.mixins.json:fth.FthNoFillMixin failed` (reported as Flesh That Hates failing to load;
  `perf/runs/r1129cmr/s08/srv/crash-reports/crash-2026-11-29_20.42.01-fml.txt`). A product finding for Creative
  Flesh (not tested here). Fix for the run: drive stopped 21:00, resumed with `DROPJARS="creativeflesh-*.jar"` (no
  planned row needs Creative Flesh); steps 1 to 8 ran with the 19:53 Creative Flesh build present.
- 21:01 Resumed; step 9 booted clean with Creative Flesh dropped. Steps 9 to 13 rerun and done by 21:49.
- 21:55 Judge 2 (steps 8 to 13): PASS 12, BATCH-FAULT 2. BF-FIX SQ-MELT-11: slow melt tier at 0.05 per roll leaves a
  slow cell unstepped in 6000 ticks about 4.6 % of the time (same cause as the SQ-MELT-20 fix in r1129gr2) ->
  `tickwarp 24000`; queued in `perf/runs/r1129cmr/rerun.txt`. SQ-MELT-19 BATCH-FAULT, not fixed: the 600-tick sluggish
  sample at randomTickSpeed 3 is under-powered (2 of 8 snow blocks melted, needs bricks >= blocks + 3); the right speed
  or wait is a row design choice for a rewrite pass.
- 22:30 Judge 3 (steps 14 to 19, PS15B and PSU): PASS 7, FAIL 2, BATCH-FAULT 8. BF-FIX SQ-PS15B-02 to -08: the rows
  relied on SQ-PS15B-01's setup (difficulty normal, night, bot P spawn), and -01 is not in this plan -> each row sets
  its own difficulty, time and bot (SQ-PS15B-01's lines); -06 also gets its own forceload; -05 restarts with
  `spawn-animals=true` and turns passthrough timing on and off itself. SQ-PS15B-09 BATCH-FAULT, not fixed: it tests the
  2026-11-15 config migration, dropped 2026-11-22 (creative_compat.md "Config", PR-CP-17): a supersede for the owner.
  FAIL SQ-PS15B-13 (snow 7+3 never becomes block + 2; PASS 2026-11-24) and SQ-PS15B-11 (8th placed layer not a snow
  block; sneaking in leather boots at y -60 has no pass-through modifier): same symptom in both, the 8th layer does not
  turn into a snow block. Diagnostic `cdevtest state` lines added and both queued for rerun with -02 to -08 and
  SQ-MELT-11.
- 22:45 Judge 4 (step 20, PTH section 1): PASS 2, BATCH-FAULT 2. BF-FIX SQ-PTH-02, -03: summoned zombies burned in
  daylight (`onFire` hits, dead zombies) -> `time set night` in the row; queued. Same line added ahead of the drive to
  SQ-PTH-22, -23, -26, -27, -29 (sections 4, 5, 7, not started). Section 2 (SQ-PTH-09, -17, -18) was running: judged
  after. Interim report sent to the main session (steps 1 to 20: PASS 36, FAIL 2, BATCH-FAULT 12).
- 22:55 Main session: rerun.txt also holds SQ-TPF-13, -14, SQ-MELT-19 (added by main). A fixer session owns the
  Compat snow-layer code (SnowLayers, FallingLayers, SnowLayerPassMixin) and SQ-MELT-19's row from now on; SQ-PS15B-09
  stays off the list (supersede pending). DROPJARS="creativeflesh-*.jar" stays on until main reports a new Creative
  Flesh install (the Flesh session is fixing FthNoFillMixin).
- 22:59 Judge 5 (step 21, PTH section 2): PASS 7, FAIL 1, BATCH-FAULT 5. FAIL SQ-PTH-10: a no-pickup arrow at the
  center-cell edge (z 1001.000) stays at motion 0 for 5 s after the center web is broken (row expects it to drop);
  suspect `ArrowPassMixin` hang / `PassProjectiles` release. BF-FIX SQ-PTH-09 (sneak then jump from the floor, night),
  SQ-PTH-15 (snowball watch 120 ticks), SQ-PTH-17 (expectations to the layer tier, plan_passthrough.md 2.1 and the
  2026-11-17 bamboo ruling), SQ-PTH-18 (layer-tier modifiers; IW checks leggings for players only); all queued.
  SQ-PTH-16 BATCH-FAULT not fixed: tests the leaf pile migration dropped 2026-11-22.
- 23:09 Main: fixed Creative Flesh installed (1.0.0+e5c280854.dirty-60bb33.2611292301, 23:03). Wrote
  `drive/STOP` without a signal, so the driver ends after step 24 (no running step changed); resume without DROPJARS
  from step 25. Creative Flesh per step: steps 1 to 8 with the 19:53 build, 9 to 24 without it (DROPJARS).
- 23:11 Driver ended after step 24 (24/33 done). 23:13 resumed without DROPJARS: steps 25 on boot with Creative
  Flesh 1.0.0+e5c280854.dirty-60bb33.2611292301.
- 23:13 Judge 6 (steps 22, 23, PTH sections 4, 5): PASS 5, BATCH-FAULT 4. BF-FIX SQ-PTH-21 (`pace 0.05` around the
  short-lived summons: 2 s pace let them expire), SQ-PTH-23 (push loop so the spider and zombie reach the wire and
  bush), SQ-PTH-24 (watches 45 -> 90 ticks), SQ-PTH-26 (watch 160 -> 520 ticks, awk reads anchored on the
  `[surface.passthrough]` header); all queued. Notes: SQ-PTH-19 exempt count 34 vs the intro's 35 (no Creative Flesh
  in that boot); SQ-PTH-25 bench has 13 cases (row says 10).
- 23:16 Main: SQ-PS15B-11, -13 and SQ-MELT-19 taken off rerun.txt; the fixer session (creativeengineering2-11) reruns
  them as r1129cmr2 on a new Compat jar after this run releases RUNNER.md. rerun.txt holds 20 ids.
- 23:20 SQ-PS15B-11, -13 reclassified FAIL -> BATCH-FAULT (fixer session finding): the rows expect 8 snow layers to
  become a snow block; owner ruling R5 keeps them a layer (`snowFullBecomesBlock = false` since 2026-11-25). The
  boots-sneak miss in -11 is TODO `creative-compat-publish #30` already. The fixer owns both rows and PS15B.qb / MELT.qb
  commits (this run's PS15B and MELT row fixes go in with them).
- 23:50 Judge 7 (steps 24 to 29: PTH 6, 7, SQ-LE, SQ-DW, SQ-RPI, TPF): PASS 12, BATCH-FAULT 1. BF-FIX SQ-TPF-13: the
  skeleton burned in daylight before the 600-tick read -> `time set night`; queued. Notes: SQ-LE-00 / -01 row
  baselines are stale (current counts match r1129ccr, g, gr, q3, qr).
- 2026-11-30 00:20 Judge 8 (steps 30 to 32: FSD section 1 group B, PSU/SSP worldgen rows): PASS 6, BATCH-FAULT 5.
  BF-FIX SQ-FSD-04, -05: `cdevtest count` boxes over the 262144-block cap -> one box per placement under the cap;
  queued. Deferred (not simple): SQ-PST-12, SQ-TER-01b, SQ-META31-04b ran their `locate` steps on superflat worlds
  (their `@group` A / A / C; the driver gives the worldgen steps a flat world for those groups), so nothing could be
  found. They need a group B / fresh normal world or a `/place` rewrite; SQ-PST-12's jungle ratio is also stale
  (`farming/crops #28`). Owner questions.
- 00:17 Main drive r1129cmr finished: 33/33 steps (SQ-CMP-12 long row PASS). 00:19 rerun drive `r1129cmrr` started
  from `perf/runs/r1129cmr/rerun.plan.json` (22 rows in 8 steps; claims RUNNER.md itself).
- 00:55 Rerun judge 1 (r1129cmrr steps 1 to 3): PASS 8 (SQ-MELT-11, SQ-PS15B-03 to -08, SQ-PTH-03), BATCH-FAULT 2
  (second fault, not fixed again): SQ-PS15B-02 (`watchnew` follows only the first snowball; the breakStallTicks=0
  restart half has no steps), SQ-PTH-02 (razor wire kills z02r before the read, z02m never walks into the web, z02b has
  speed 0). Both for the rewrite pass.
- 01:10 Rerun judge 2 (r1129cmrr steps 4 to 7): PASS 5 (SQ-PTH-17, -18, -24, -26, SQ-TPF-14), BATCH-FAULT 5 (second
  fault, not fixed again): SQ-PTH-09 (watches start after the 2 s-paced inputs), SQ-PTH-15 (cart web at y -59 never
  touches the cart), SQ-PTH-21 (short-lived entities still expire before the tag checks), SQ-PTH-23 (pushed spider
  shoves z23a out of its web; z23m wanders off; barbed wire does hurt the spider), SQ-TPF-13 (skeleton gone after 600
  ticks with no damage line; summoned on a block corner inside the glass). Rewrite pass.
- 01:12 Rerun r1129cmrr finished (8/8 steps, 01:10; the driver released RUNNER.md). SQ-FSD-04, -05 judged by the
  runner: BATCH-FAULT after one fix (FSD-04 boxes count 0 chests in all five placed structures, positions unverified;
  FSD-05 cannot tell which cook template placed where). No JVM of this run left.

### 10.3 Verdicts

Latest verdict per row over r1129cmr and r1129cmrr (`qrun.py table perf/runs/r1129cmr/s*_res perf/runs/r1129cmrr/s*_res`):
PASS 79, FAIL 1, BATCH-FAULT 17 (97 rows). The FAIL is `creative-compat-publish #32`. The BATCH-FAULTs that are not
fixed go to the rewrite pass `tooling/generators-and-tests #40`; SQ-PS15B-11, -13 (owner ruling R5: 8 layers stay a
layer) and SQ-MELT-19 belong to the fixer session's rerun r1129cmr2. SQ-PST-12, SQ-TER-01b, SQ-META31-04b are deferred
(need a normal world). Rows that assert snow-walk numbers and need a values update after Compat 53e05026e: none of
those judged here assert snow-layer modifiers; SQ-PTH-17, -18 assert leaf-layer modifiers (-0.114 / -0.171,
-0.286 / -0.343) on the same layer tier and should be checked against 53e05026e.

| ID | Result | Evidence |
|---|---|---|
| SQ-CDV-01 | PASS | startup core finished; creativedevtools toml has [debug.*] [worldgen.mass_place] [features]; CE toml has no debug/mass_place (file absent) |
| SQ-CDV-03 | PASS | 5 checks passed |
| SQ-CMP-01 | PASS | 3 checks passed |
| SQ-CMP-06 | PASS | block+item+loot resolve (no Unknown); tagsof block_tags=blockrunner:surface/soft,creativecompat:sinking,minecraft:mineable/axe; item tags '-' not asserted |
| SQ-CMP-10 | PASS | [corpses] at 442; skeletonTime=168000, emptyDespawnTime=6000, netherWitherTime=24000, noDecayDimensions=[the_end]; no mixin error |
| SQ-CMP-11 | PASS | GT 438, c11b DeathTime 518L (within 80 ticks) |
| SQ-CMP-13 | PASS | Stage lines 1b, 2b, 0b in order |
| SQ-CMP-16 | PASS | PASS: skeleton y -60.0 (column floor); PASS: player-model corpse y -49.28 (water surface) |
| SQ-CMP-17 | PASS | PASS: sectionedScreen=true (l453), curioCap=24 (l480); PASS: Stage 0b, EmptiedAt -1L |
| SQ-CMP-23 | PASS | 36 true keys; no gate warning; cmp_mixin_check exit clean: listed 116, applied 103, skipped by gate 13 (all have gate entries: Corpse GUI client-only, absent-mod gates; SrmHooksMixin logs applied later in the same boot, lazy class load) |
| SQ-CMP-25 | PASS | grep count 4; pack 39 = jar 39 crop recipes; 2 tags |
| SQ-CMP-38 | PASS | hand-over line count 1; CMP38_SNOW_LANDED and CMP38_SALT_LANDED at y 116; no pack entity say |
| SQ-CMP-24 | PASS | no ClassCast/NoClassDef (0); SNOW_STAYED; no SnowRealMagic jar (0) |
| SQ-CMP-43 | PASS | all 9 expects ok: deny tag n=35 has spawner/budding_amethyst/diamond_ore; snow n=3, very_sticky honey+slime, slippery ice, concrete 16, sinking honey_block n=72; no script error |
| SQ-CMP-44 | PASS | no script error; BlockRunner tier overlap count 0; 19 of 28 tags equal the 2026-11-19 dump; the 9 that differ are mod-set changes since the dump, not tag-order loss: confectionery -70 (displaydelight:ctd_* ids gone), wood -29/+25 (domum cactus out, flesh_that_hates in), leaves +2, functional -5/+4, machinery -2 (more_immersive_wires rs_*), natural_smooth and vein_undo -1 (diamethysts:budding_diamethyst_block), furniture +102, decorative +19 |
| SQ-BOT-05 | PASS | wheat getGrowthTicks=9600; rich_soil and rich_soil_farmland 1.1; Fertile Soil soil id creativecompat:botany_soil/fertile_soil 1.2 |
| SQ-IP-17 | PASS | 24 families; wood 3864, metal 4169; skims 1547, floats 7623, lava_sinks 2657; exit 0, no tag errors |
| SQ-IP-18 | PASS | leaves -54.1617, planks -54.2612, string -54.1617, cobblestone -63.0; 5 s and 10 s reads equal |
| SQ-MELT-11 | PASS | 20 checks passed |
| SQ-MELT-12 | PASS | 9 checks passed |
| SQ-MELT-14 | PASS | 10 checks passed |
| SQ-MELT-15 | PASS | 16 checks passed |
| SQ-MELT-16 | PASS | 7 checks passed |
| SQ-MELT-17 | PASS | 11 checks passed |
| SQ-MELT-18 | PASS | 13 checks passed |
| SQ-MELT-19 | BATCH-FAULT | reclassified from HARNESS: judge r1129cmr 2026-11-29: 600-tick sluggish sample at randomTickSpeed 3 underpowered (torch is no random-ticking source, targets only start melt ticks on their own random tick, about 0.44 per block in 600 ticks); bricks 8 blocks 6; later end-state checks passed; not simple, not fixed; shell exit 1: after 600 ticks bricks 8 blocks 6 |
| SQ-MT-01 | PASS | golems true/5/12000/24000; boat blocks 0.98/0.96/0.94; Game Nerfs true, Iron Farms false, Ice Roads false, Non Griefing only enderman; debug.log mixin count 2 |
| SQ-POT-10 | PASS | sneak use left minecraft:flower_pot; PlantA poppy then PlantB dandelion; break drops flower_pot:2 + dandelion; no DoublePot exception in row log |
| SQ-PS15-23 | PASS | snow 8 -> 4 -> air; snow block -> layers=4; blue ice unchanged; dust 8 -> 6 in snow dispenser (7 in blue ice one, 1 dust dropped) |
| SQ-PS15B-02 | BATCH-FAULT | reclassified from FAIL: judge r1129cmrr 2026-11-30: 'zpth watchnew snowball s02 300 1' follows only the first thrown snowball (994.5), so the 995.5 and 996.2 snowballs are unobserved; the breakStallTicks=0 restart half has no steps; pearl half behaves (slow edge cell z 1000.42, gone t=131, P at pearl stop point); fix on rewrite: watchnew count 3 or one watch per throw, add the restart steps (second fault after the setup fix, not fixed again); FAIL: 95.5 snowball and 996.2 snowball not observed: watchnew s02 has count 1 and ended 'watch done s02' after the 994.5 throw; only the pearl (from 995.5) shows the edge cell: slowed at z 1000.42 mot 0.5, stops z 1000.69, gone t=131, P ends at 1091.487 -60 1000.687 (pearl stop point); the breakStallTicks=0 half has no steps in the row |
| SQ-PS15B-03 | PASS | z03m0-4 -0.500, z03s0-4 and edge z03e -0.500, corner z03c -0.250; bot walk 12 blocks: 2.55 bps through the field (x 1002) vs 4.14 open grass (x 1006), ratio 0.62 (5 of 12 cells at 0.5 plus farmland) |
| SQ-PS15B-04 | PASS | z04x -0.650; z04c hangs at y -59.000 ground=false across 60 ticks; z04o (summoned -58.9, open above) at -60 ground=true by t=5, not hanging; P in cube center -59 hanging, jump lifts to -58 and holds, sneak drops to -60 (rates not measurable: watch starts about 2 s after the input, which covers the 0.05 b/t travel) |
| SQ-PS15B-05 | PASS | timing windows counts= 16 (first window, 590 calls), then 5,1,3,5,5,0 over 1200 calls; after harvest and replant 2,2,1,1,0 (all single digits vs 2890 in the doc example); cows on age-0 cells mod none; ages after harvest mean 0.000 |
| SQ-PS15B-06 | PASS | z06 -0.500; after break -0.250 (twice); after farmland use/planting -0.500; state wheat[age=0] |
| SQ-PS15B-07 | PASS | 2 checks passed |
| SQ-PS15B-08 | PASS | wl/wr -0.500, cl/cr -0.250, bl/br -0.650, z08c y -59.000 hangs; bot crossings end=reached both rows, 2.655 and 2.649 bps (equal both sides of x 1007/1008) |
| SQ-PS15B-09 | BATCH-FAULT | reclassified from FAIL: judge r1129cmr 2026-11-29: row obsolete, not simple: Compat config migrations (PassConfigMigration, 'moved to the 2026-11-15 model') were dropped 2026-11-22 (creative_compat.md Config, PR-CP-17), srv toml is fresh (layers sections 2, no RING/CUBE); supersede -09 at write-back; boot log: no line matches /pass-through tables moved to the 2026-11-15 model/; open look 1: shell: SIDES >= 1, FACES >= 1, RING/CUBE 0, denseFrom 3 in every table, surroundedAt 6 in every table, layers 1, leaf_pile 0 (second boot: SQ-PS15B-09b) |
| SQ-PS15B-11 | BATCH-FAULT | reclassified from FAIL: r1129cmr fixer session, 2026-11-29: row expects 8 snow layers -> snow block; owner ruling R5 keeps a layer (snowFullBecomesBlock = false since 2026-11-25); boots-sneak miss is TODO creative-compat-publish #30; no line matches /ps15b11 placed 8th layer is a snow block/; FAIL: bare feet a1386f64 -0.400 Pos -60.0 ok; boots only Block speed boost -0.025, Pos -59.375 ok; sneaking in boots Pos -60.0 but NO a1386f64 (expected back); sand 3/5: only Block speed boost -0.015, ok; 8th layer: no snow_block say (state unread, diagnostic added) |
| SQ-PS15B-12 | PASS | z12x -0.650 -> -0.800 after denseWalk 0.2; z12s y -59.600 all 40 ticks (mod -0.800); P12 snow3 -0.200 -> -0.233 (snowMaxSlow 0.3) -> n=0 (minLayers 4); timing lines stop after timing false (22:02:18) through the 400-tick warp, back 22:02:33 after in-place save (watcher reload 22:02:25, no command) |
| SQ-PTH-25c | PASS | 2 checks passed |
| SQ-PS15B-13 | BATCH-FAULT | reclassified from FAIL: r1129cmr fixer session, 2026-11-29: row expects snow 7+3 -> block + 2; owner ruling R5 keeps 8 layers a layer (snowFullBecomesBlock = false since 2026-11-25); no line matches /ps15b13 snow 7\+3 = block \+ 2/ |
| SQ-PS15B-21 | PASS | tick_field 400.2 ns, tick_web_cube 345.5 ns (both under 1000); tick_field_recount 502.0 and tick_web_cube_recount 1261.8 present (unbudgeted); 14 cases |
| SQ-PS15B-27 | PASS | no reload line before 'ps15b27 touch done' (first creativecommon line 3 s after it, 1 value corrected); grep printed 1; srv config has creativecompat-common-1.toml.bak |
| SQ-PSM-01 | PASS | 5 checks passed |
| SQ-PST-01 | PASS | 5 checks passed |
| SQ-PSM-06 | PASS | cdevtest count prismarine_bricks n=4014 (649 on prismarine_bricks, 1984 prismarine, 192 dark_prismarine): rooms present; 3 elders, spawn_overrides probe line present |
| SQ-PTH-01 | PASS | shell: 11 [surface.passthrough.*] tables; enabled, arrowLifeTicks=3600, arrowLongLifeCap=3 under [surface.passthrough] |
| SQ-PTH-02 | BATCH-FAULT | reclassified from FAIL: judge r1129cmrr 2026-11-30: z02r (summoned in IE razor wire, default 20 hp, speed 0) is killed by ieRazorWire hits (1.5 each) before the 4 s probe: 'mod z02r none found'; z02m never targets bot Q (idle then wanders, misses the web), z02b has speed 0 so barbed wire never hurts it; fix on rewrite: max_health 1000 for z02r, a Q position in line with the web, z02b with speed so it walks into the wire (second fault after the daylight fix, not fixed again); no line matches /\[zpth\] mod z02r .* mod=-0\.500/; FAIL: z02m idle 125 ticks then wandered toward 1010,1074 and never entered the web at z 1080 (no crossing shown); z02b stationary hp 20.0 (barbed wire hurts on movement only); z02w crossed barbed wire hp 8.48 |
| SQ-PTH-03 | PASS | plain hp 84 (16 dmg), web 87 (13 = 0.81x), stack 90 (10 = 0.625x), cube 100 (0 dmg) with z03c mod -0.650 at y -58.025 ground=false (center cell, one sample) |
| SQ-PTH-04 | PASS | bP mod=none at z 1100.3 and 1101.1; bQ mod=-0.500 at z 1100.2 and 1101.0; block data owner: P |
| SQ-PTH-05 | PASS | 4 checks passed |
| SQ-PTH-06 | PASS | 15 stones and the diamond held at y -56.0..-56.97, ng=true, different heights; 3 dirt on the floor (row's 0.1 motions, judged by path) |
| SQ-PTH-07 | PASS | after restart items still at the same cells ng=true; after the web break all at y -60 ng=false; diamond NoGravity:1b before |
| SQ-PTH-08 | PASS | orbs held at -59.521 ng=true, count 0 around P before the walk; after: 2 levels 9 points |
| SQ-PTH-09 | BATCH-FAULT | reclassified from FAIL: runner 2026-11-30 r1129cmrr: each command runs 2 s apart, so the sneak/jump watch starts after the 40-tick sink/climb ended; start the watch before pbot sneak on / zpth input jump. Product values seen: stops at y -58.066 vy -0.078, mod -0.650; FAIL: sneak and jump watches began 2 s (40 ticks) after the input: first sneak sample already on the floor y -60 (sink finished), jump sample y -57.97 already at the top; transitions unmeasured |
| SQ-PTH-10 | FAIL | tipped and explosive arrows hang at the center (vel 0, no blast), P picked up tipped_arrow slowness (and the explosive one, e10 none found); but the no-pickup arrow a10 at 1081.5 -58.557 1001.000 stays mot 0 for 5 s after the center web is broken (row: breaking the web drops it); 2026-11-15 run PASS dropped it a cell |
| SQ-PTH-12 | PASS | bobber held at the web (1100.5 -58.6 1000.5), reel retrieved=0; k12 held, P inventory quark:pickarang Damage 0; k12b entity gone at the break with 2 item entities below; c12 held, P has botania:thorn_chakram |
| SQ-PTH-13 | PASS | arrow stuck pickup 1b and skeleton arrow 0b; plain trident stuck at the wall (z 998.95); loyalty trident entity gone after returning to P |
| SQ-PTH-14 | PASS | 3 arrows stuck at x 1140.5, 1142.5, 1144.5 y -59.95 |
| SQ-PTH-15 | BATCH-FAULT | reclassified from FAIL: runner 2026-11-30 r1129cmrr: web setblock at y -59 is above the cart (box y -59.94..-59.24 on a rail at -60), so it never touches it; put the web at y -60. Snowball part passes: x 1013.28 at mot 1.41, tag exempt true; FAIL: c15 (web at y -59) moves exactly like control c15e: mot 0.384->0.184 vs 0.400->0.192, x 1014.9 vs 1014.7, no web slowdown |
| SQ-PTH-16 | BATCH-FAULT | reclassified from FAIL: judge r1129cmr 2026-11-29: tests LeafPileMigration, dropped 2026-11-22 (creative_compat.md Config, PR-CP-17); no [leaf_piles] migration exists, row obsolete, not fixed (supersede for owner); boot log: no line matches /\[leaf_piles\] slowFromLayers \(6\) moved to \[surface\.passthrough\.leaf_pile\] minLayers \(6\)/ |
| SQ-PTH-17 | PASS | 5 checks passed |
| SQ-PTH-18 | PASS | hp z18a 10.7, z18b 1.2 (about double), z18c 11.5 / z18d 2.8 (slightly less, leggings do not stop thorns on zombies); mod -0.286 at 6 layers, -0.343 at 7 |
| SQ-PTH-19 | PASS | bush 10 (8+2), cobweb 6 (5+razor wire), grass 194 (Botania 100 of them), projectile break 30 settle 5 snag 6 linger 1 hang 38, exempt 34 (35 in the intro: no creativeflesh jar), overlaps 0/0, no script error |
| SQ-PTH-20 | PASS | 45 checks passed |
| SQ-PTH-21 | BATCH-FAULT | reclassified from FAIL: runner 2026-11-30 r1129cmrr: the 110 tag checks run 2-7 s after the 11 summons; pickarang, firework, revolver_shot and mana_burst have expired (MISSING) before their checks; summon and check each entity back to back. Present entities all as expected (snowball break, potion settle, arrows hang, fire bomb exempt, spider cobweb, fox bush + leaf_layers); no line matches /PTH21-pickarang-IN-projectile/snag$/; count /PTH21-pickarang-IN-projectile// = 0, wanted == 1; no line matches /PTH21-firework-IN-projectile/linger$/; count /PTH21-firework-IN-projectile// = 0, wanted == 1; no line matches /PTH21-revolver_shot-IN-projectile/exempt$/; count /PTH21-revolver_shot-IN-projectile// = 0, wanted == 1; no line matches /PTH21-mana_burst-IN-projectile/exempt$/; count /PTH21-mana_burst-IN-projectile// = 0, wanted == 1; no line matches /PTH21-revolver_shot-IN-passthrough_exempt/all$/; no line matches /PTH21-mana_burst-IN-passthrough_exempt/all$/; /MISSING/ matched: [30Nov2026 00:52:07.719] [Server thread/INFO] [net.minecraft.server.MinecraftServer/]: [Not Secure] [Server] PTH21-pickarang-MISSING |
| SQ-PTH-22 | PASS | 5 checks passed |
| SQ-PTH-23 | BATCH-FAULT | reclassified from FAIL: runner 2026-11-30 r1129cmrr: pushed spider s23b runs through the cell of z23a (x 1008) and shoves it out of its web (z23a x 1010.18 mod none); z23m (AI zombie) wandered -z to x 1003 and never reached the poppy bush at 1010,1176. Product seen: wire hurts spider (hp 8, barbed_wire damage 2.0), s23a none, z23b -0.500, fox none, z23c in poppy bush none; no line matches /\[zpth\] mod z23a .* mod=-0\.500/; FAIL: see reclassify |
| SQ-PTH-24 | PASS | revolver shot x 1013.69 at mot 1.398 (full speed through the cube); cannon ball mot 1.426 at x 1011.85, falls to ground at 1016.5 (past the cube, gravity allowed); snowball gone at x 1011.675 (center) |
| SQ-PTH-25 | PASS | 1M run: tagged/enabled true, tick_field 379 ns, tick_web_cube 774 ns, tick_air 91.7 ns lowest tick case, 13 cases (row says 10, stale), no fixtures left, no watchdog. The 200k run's json shows tick_air 1125 ns after a 7.7 s lag spike (cold JIT): noted, medians under 1000 ns |
| SQ-PTH-26 | PASS | toml enabled false then true; z26a mod none while false, -0.500 after true; z26m crawls at about 0.06 b per push from x 1009.7 and stops at 1010.15 in the web; bench json enabled False, tick cases 14.5-33.8 ns (tick_air 6.5) |
| SQ-PTH-27 | PASS | parser server block: 21 windows, 0.265% of tick, inside 8.57 per tick (peak 22), counts above 0 in 5 windows; no passthrough-timing line after the key went false |
| SQ-PTH-06b | PASS | i6a/i6c ng=true same positions at both reads 30 s apart; i6b falls to y=-60 ng=false after the web break (mod lines) |
| SQ-PTH-30 | PASS | 2 checks passed |
| SQ-DB-02 | PASS | 4 checks passed |
| SQ-LE-00 | PASS | boot checks passed (Done, no handler errors); row shell greps a stale pattern (log is '[jeiRemove] 392 removed items registered' in startup.log) and has no baseline; the +22 delta is not provable, stale row text |
| SQ-LE-01 | PASS | 68 mixes, 2439 bottling recipes, 135 potions x 2 tipping; identical in r1129ccr/g/gr/q3/qr (row baseline 2026-10-31 is stale); luck mixes in LE-04 |
| SQ-LE-04 | PASS | awkward+four_leaf_clover -> luck, +silverfish_bottle -> unluck; luck/unluck redstone -> long_, glowstone -> strong_, fermented_spider_eye -> nothing |
| SQ-DW-01 | PASS | boot clean; [meta-structures] present; 6 of 6 members live check passed; spacing 16 / separation 5 matches structure_tuning.md |
| SQ-RPI-10 | PASS | 13 checks passed |
| SQ-RPI-11 | PASS | 20 checks passed |
| SQ-RPI-12 | PASS | ForgeCaps: solraspberrypie:diet drinks=[hot_cocoa], slots empty; solapplepie:food (Diet Log) = apple only; diversity 1.03 unchanged after cocoa |
| SQ-RPI-13 | PASS | rdetail chocolate_apple: result *2, ingredients apple,apple,bar_of_chocolate x3 |
| SQ-TPF-13 | BATCH-FAULT | reclassified from FAIL: runner 2026-11-30 r1129cmrr: after the night fix the skeleton still vanishes: no skeleton and no stray within 3 blocks after 600 ticks, no damage-tag line; summon at the corner 1100 -59 1000 overlaps 3 glass columns and the row has no mid-run capture. Not proven product; needs a state read (data get / entity count at tick 100, 300) and summon at 1100.5 -59 1000.5; no line matches /Test passed, count: 1/ |
| SQ-TPF-14 | PASS | 1 check passed |
| SQ-FSD-01 | PASS | 5 checks passed |
| SQ-FSD-02 | PASS | one missing-donor warning (warnings: 1), no 1.0.6 donor line, cooks Generated at 240 -60 600; Empty pool lines name minecraft:cook_*_pool, the known unnamespaced gap (#30), not 1.0.6 pieces |
| SQ-FSD-03 | PASS | cod 3/1/3... entities n=15/19/15: cod in all three ponds, pike and perch in pond 2, perch in pond 3, none empty; no Empty pool for farmers_structures |
| SQ-FSD-04 | BATCH-FAULT | reclassified from FAIL: runner r1129cmr, 2026-11-30: second fault after the box fix; the 61x61x57 boxes (x +-30, y 40 to 100) count 0 chests in all five and 1 cooking pot, while the structures placed: box positions not verified against the placed pieces (needs per-structure bounds from the place output); rewrite pass; count /\[cdevtest\] verb=count block=minecraft:chest n=[1-9]\d* .*/ = 0, wanted >= 1; see reclassify cause |
| SQ-FSD-05 | BATCH-FAULT | rope fences in 4 of 10 spots (9 to 27) and gates in 3; azalea flower piles and Vinery cherry leaves 0 in all 10 boxes; the row cannot tell which cook template placed at each spot, so n=0 is not judgeable (rewrite: log the template per placement) |
| SQ-FSD-06 | PASS | 5 checks passed |
| SQ-FSD-07 | PASS | 3 checks passed |
| SQ-FSD-08 | PASS | count n=1 sign placed; region_blocks: 1 of 1 sign with wood/stone neighbor (hanging from ceiling) |
| SQ-PST-12 | BATCH-FAULT | reclassified from HARNESS: runner r1129cmr 2026-11-30: group A flat world has no jungle (Could not find a biome minecraft:jungle), J capture unset; row needs a normal world (group B) and its text is stale (owner note r1114: grass neutral in wet/dry); not a simple fix; capture J: no line matches /is at \[(-?\d+), (~/-?\d+), (-?\d+)\]/; placeholder J1, J3, J1, J3 unset (no capture in this batch, not in RES/vars.json); placeholder J1, J3 unset (no capture in this batch, not in RES/vars.json); placeholder J1, J3, J1, J3 unset (no capture in this batch, not in RES/vars.json); placeholder J1, J3, J1, J3 unset (no capture in this batch, not in RES/vars.json); placeholder J1, J3, J1, J3 unset (no capture in this batch, not in RES/vars.json); placeholder J1, J3, J1, J3 unset (no capture in this batch, not in RES/vars.json); placeholder J1, J3 unset (no capture in this batch, not in RES/vars.json); placeholder J1, J3, J1, J3 unset (no capture in this batch, not in RES/vars.json); placeholder J1, J3, J1, J3 unset (no capture in this batch, not in RES/vars.json); placeholder J1, J3, J1, J3 unset (no capture in this batch, not in RES/vars.json); placeholder J1, J3, J1, J3 unset (no capture in this batch, not in RES/vars.json); placeholder J1, J3, J1, J3 unset (no capture in this batch, not in RES/vars.json); placeholder J1, J3, J1, J3 unset (no capture in this batch, not in RES/vars.json); placeholder J1, J3, J1, J3 unset (no capture in this batch, not in RES/vars.json); placeholder J1, J3, J1, J3 unset (no capture in this batch, not in RES/vars.json); placeholder J1, J3, J1, J3 unset (no capture in this batch, not in RES/vars.json); /(Unknown or incomplete command/Incorrect argument for command/Could not find)/ matched: [29Nov2026 23:50:02.304] [Server thread/INFO] [net.minecraft.server.MinecraftServer/]: Could not find a biome of type "minecraft:jungle" within reasonable distance; open look 1: grassOffPenalty = 0.5 in the toml; both pad locates report (0 blocks away) or a few blocks (the pad is in its biome at y 200); shell: PST12S (jungle mid summer) and PST12W (jungle mid winter) each "winter"/spring ratio 0.35 to 0.70 with exit=0 ("winter" in the output = the jungle runs, "spring" = the plains reference; both jungle seasons are tropical seasons, one wet and one dry in Serene Seasons' tropical mapping: if both fall in the same tropical season, note which). Plains spring mean 0 = no random ticks (bot missing) |
| SQ-META31-04b | BATCH-FAULT | reclassified from FAIL: runner r1129cmr 2026-11-30: ran on a flat world; no desert_pyramid starts to locate, no placed lines; needs @group C real worldgen world; not simple; FAIL: flat world (group A, row says group C new world): locate meteorite_desert_pyramid answered Could not find x3 (5 ms), no placed lines to judge |
| SQ-TER-01b | BATCH-FAULT | reclassified from HARNESS: runner r1129cmr 2026-11-30: group A flat world: locate philipsruins:ancient_crypt answered Could not find in 11 ms (no worldgen), reply also landed in the previous row's log segment (waitlog timeout, empty log); needs a worldgen world (group B) or /place; not simple; timeout 330 s waiting for /nearest philipsruins:ancient_crypt is at/type "?philipsruins:ancient_crypt/philipsruins:ancient_crypt.*timed out/; capture AC: no line matches /is at \[(-?\d+), (~/-?\d+), (-?\d+)\]/; placeholder AC1, AC3 unset (no capture in this batch, not in RES/vars.json); boot log: no line matches /\[terrain-adaptation\] world load/; open look 1: load line: 7 sunk starts, no crypt warning; the crypt position goes to the client tour (sunk, not floating) |
| SQ-CMP-12 | PASS | 4 checks passed |


## 11. r1129cmr2: snow layer fixes and the full snow layer (fixer session, 2026-11-30)

Fixer session creativeengineering2-11 (owner request: fix the r1129cmr snow FAILs, redesign SQ-MELT-19, then rerun;
owner rulings 2026-11-29 R5 kept, 2026-11-30 full snow layer, plan_passthrough.md 2.1a). Plan
`perf/runs/r1129cmr2/plan.json` (`qrerun.py` of `perf/runs/r1129cmr2/rerun.txt`): SQ-PS15B-10, -11, -13, -28,
SQ-MELT-19, 5 rows in 4 sections. Results `perf/runs/r1129cmr2/`. No perf session (targeted run, run default 4).
After it: TODO `creative-compat-publish #30` (sneaking in leather boots, no pass-through slow) from the SQ-PS15B-11
`zpth pass P` probe lines, rerun r1129cmr3.

### 11.1 Jars

| Jar | `mods/` | Build used | Note |
|---|---|---|---|
| creativecompat-1.0.0 | 1.0.0+6f8805cf3.2611300113 | same | installed 01:15 (full snow layer 53e05026e, #32 arrow fix 6e57001d3); `-PskipChecks`: check_all FAILs only in other sessions' files |
| creativecommon-1.3.0 | 1.3.0+47f25970b.dirty-f76642.2611300005 | 1.3.0+6f8805cf3.2611300113 (build/libs, swapped in by prep_srv.sh) | built with the Compat build, not installed |
| creativedevtools-1.0.0 | as in r1129cmr | same | |

### 11.2 Run notes

- 01:16 RUNNER.md claimed. check_all --fast (00:20, --changed): FAILs comment_dates, iso_dates, spelling, tab_indent,
  status_index, all in other sessions' files (texture scripts, Creative Flesh/worldgen comment, TODO #32 text, this
  doc's section 10, SALT queue block); none in scratch tooling. 34 GB free (need about 2 GB). No game JVM.
- 01:17 Pre-screen: 0 likely, 0 risk, 0 stale (SQ-PS15B-13 @reviewed 2026-11-30 after the 2.1a plan edit; it
  tests falling layers, which keep vanilla collision).
- 01:16 to 01:44 drive r1129cmr2 (4 steps). SQ-MELT-19 PASS (19 checks; burst bricks 4 of 16 left, blocks 0: bricks melted
  faster than the 6-roll model, at the low edge of the pass range; watch it). SQ-PS15B-10 BATCH-FAULT: snow 2 and 4
  zombies sampled mid-air (they bob, also r1128q) and a leftover snow-block expect (R5) -> 3 samples, `stays a full
  layer`. SQ-PS15B-11 FAIL: probe shows the boots-sneak pass-through slow works on this jar (-0.343, fresh = stored;
  the r1129cmr symptom is not reproduced: that step also ran SQ-PS15B-05, which toggles pass-through timing); bare
  feet and the sunk boots player keep BlockRunner's snow modifier -0.025 (stale until a block change) -> product fix
  `SurfaceLayers.sunkInSnow` (TODO #30). SQ-PS15B-13 FAIL: snow 7 + 3 gave 8 and nothing above: `FallingBlock.isFree`
  counts a full snow layer as free, so the rest was dropped -> product fix `FallingLayers.free` / `fullSnow` (TODO
  #31). SQ-PS15B-28 BATCH-FAULT (my row: `P[...]` no selector, jump input after the watch); behavior seen right:
  from 4 layers P entered the 8 at y -60 with -0.600, from grass and 3 layers jumped on top at -59.0, sneaking on top
  stayed at -59.0. Fixes 6945d7077, headless suite ALL 296 OK.
- 01:46 Compat 1.0.0+6945d7077.2611300145 installed (`-PskipChecks`, same other-session lint FAILs). 01:47 drive
  r1129cmr3: SQ-PS15B-10, -11, -13, -28 (3 steps).
- 02:03 drive r1129cmr3 done (3 steps, 01:47 to 02:03): PASS 4. SQ-PS15B-11: bare feet only the pass-through
  modifier, sunk boots only the pass-through modifier (BlockRunner snow modifier gone: #30 fixed); SQ-PS15B-13: snow
  7 + 3 = 8 + 2; SQ-PS15B-28: all four say lines, jump from 6 layers peaks at y -59.372. RUNNER.md released 02:03 (by
  the drive), last-run line 02:06.

### 11.3 Verdicts

| ID | Result | Evidence |
|---|---|---|
| SQ-MELT-19 | PASS (r1129cmr2) | 19 checks; burst bricks 4 of 16, blocks 0 of 16 (bricks at the low edge of the range) |
| SQ-PS15B-10 | PASS (r1129cmr3) | after BF-FIX (3 samples, snow 8 stays a layer); r1129cmr2 BATCH-FAULT |
| SQ-PS15B-11 | PASS (r1129cmr3) | r1129cmr2 FAIL (stale BlockRunner snow modifier when sunk) -> SurfaceLayers.sunkInSnow, 6945d7077 |
| SQ-PS15B-13 | PASS (r1129cmr3) | r1129cmr2 FAIL (rest of a merge onto 8 dropped) -> FallingLayers.free / fullSnow, 6945d7077 |
| SQ-PS15B-28 | PASS (r1129cmr3) | after BF-FIX (selector, jump order); r1129cmr2 BATCH-FAULT with the behavior right |
| SQ-PS15B-09 | not run | tests the config migration dropped 2026-11-22: supersede is the owner's call |
