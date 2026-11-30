# Scratch run 2026-11-29: r1129pf, perf plan verification

Targeted run (skill `scratch-test` B2): [plan_load_tick_perf.md](../plan_load_tick_perf.md) section 4, rows SQ-PF-07 to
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
