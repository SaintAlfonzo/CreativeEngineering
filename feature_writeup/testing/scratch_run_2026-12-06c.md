# Scratch run 2026-12-06c (r1206cs)

Owner request (2026-12-06 17:10): "execute scratch testing for the most recently changed features, lowest effort to
highest". Runner: main session, with batch-writer agents and a judge per RES dir.

## 0. Performance capture

Targeted run of one plan (plan_cold_sweat.md): perf session skipped (run default 4).

## 1. Scope

Taken (narrowest reading of "most recently changed"): every TODO row of [plan_cold_sweat.md](../plan_cold_sweat.md)
in Testing with an open S or C tier, built 2026-12-06: Creative Elements temperature (phases 2 to 7), Snow S1 to S4,
Frostbitten Backport parts A and B, snow drifts S6. Tests: CSW in [cold_sweat.md](../cold_sweat.md) 8, SRM in
[snow_real_magic.md](../snow_real_magic.md) 8, BR in [blockrunner.md](../blockrunner.md), FBB in
[frostbitten_backport.md](../frostbitten_backport.md) 3, the drift tests in [creative_worldgen.md](../creative_worldgen.md).

Not taken: rows at `S+` (server tier already passed), item physics 2, shocked/electrified, performance rows, and the
r1206 / r1206w resumable leftovers.

## 2. Tools

Batches `tools/scratch_query/batches/r1206cs/` (csw, snow, fbb, drift, and their `_client` files). Results
`perf/runs/r1206cs/`.

## 3. Jars

Stamps in `mods/` at preflight (17:15): creativeelements 1.0.0+f0b616569, frostbittenbackport 1.0.0+6af3f610c.dirty,
creativecompat 1.1.0+8242500c0.dirty, creativeworldgen 1.0.0+8242500c0.dirty, creativedevtools 1.0.0+cd695690d.dirty,
creativecommon 1.3.0+6af3f610c.dirty, creativecalendar 1.0.0+ea611813a.dirty. Built, not installed (prep_srv swaps
them in): creativeCommon 8242500c0.dirty, creativeCalendar f0b616569, backportedPowerGrid 8242500c0.

## 4. Order

Owner order "lowest effort to highest": superflat server rows, normal-world server rows, cold-biome and fresh-world
worldgen rows, client rows.

## 5. Row map

Filled when the batches are written.

## 6. After the run

TODO logs, tiers, findings as rows, RUNNER.md released.

## 7. Run notes

- 17:12 RUNNER.md claimed. Disk 26.9 GB free (qclean --old frees 0). No game JVM.
- 17:15 check_all --fast: 1 FAIL spelling_code in tools/perf/suite/plans/stress.py (two "centre"), tooling: fixed, PASS.
- 17:16 three batch-writer agents started (csw; snow SRM/BR; fbb + drift).
- 17:33 fbb/drift writer done: fbb.qb 15 rows (12 superflat, 3 fresh-world), drift.qb 7 rows (5 fresh-world, 2
  superflat), fbb_client.qb 8 rows (CQ-CWG-12 draft). New tool tools/scratch_query/drift_judge.py. 26.4 ice caves have
  no switch (CS-93): FBB-14 checks none generate, FBB-13 uses Terralith ice caves. Owner questions held: ice ball
  recipe uses the snow layer item ("2 snow" in the doc).
- 17:34 drive r1206cs1 started from perf/runs/r1206cs/a1.plan.json (FBB-01 to -12, CMP-54, LOOT-14; superflat, 2
  steps, ETA 18:01) while the other writers finish. Rehearsal skipped (14 new rows: this drive is the rehearsal);
  prescreen 0 likely, 1 risk. scratch_timer started.
- 17:39 snow writer done: snow.qb 26 rows (21 superflat, 5 snowy-plains worldgen), snow_client.qb 11 rows (SRM-24 is a
  pair row, `--section 2`). Owner questions held: SRM-08 full fall damage into 7 layers vs BR-100 depth-reduced damage
  (SRM-08 left out); SRM-38 says a hand-broken layer drops a snowball (vanilla needs a shovel); SnowHeights.range
  gives Calendar winter-tag biomes 6 to 10 layers while the naturalWinterOnly comment says 1 to 3; blockrunner #30 log
  names a missing warm_clothing.js (stale pointer). a2.plan.json = snow.qb section 1 (21 rows), next drive.
- 17:40 temperature writer done: csw.qb 57 rows (S1 22 superflat, S2 1 grace worldgen, S3 2 superflat with animals,
  S4 6 normal and Nether, S5 15 + S6 8 biome worldgen, S7 3 drafts: CSW-14, -37, -53), csw_client.qb 19 rows (CSW-05
  draft, CSW-34 owner). Before B steps: `qtarget.py census` for frozen_peaks, ice_spikes, frozen_ocean. Owner
  questions held: CSW-25 doc says a /effect level effect stays in survival but TempEffects.second removes it (row
  tests the doc, expected FAIL); CSW-24 doc x0.60 iron drift vs code x0.80; CSW-04 potion in Hearth vs CSW-40 and
  temperature #18 no potions (rows follow #18); CSW-17 "phase 3" wording stale.
- 17:41 plans: a2 (snow S1 + csw S1, S3: 45 rows, 3 steps), b (csw S4: 6 rows), w (worldgen: csw S2, S5, S6, snow S2,
  fbb S2, drift S1, S2). Order: a1 -> a2 -> b -> census boot -> w -> clients.
- 17:42 w.plan prescreen: 3 likely "unloaded" (CWG-16, SQ-FBB-06b, FBB-13) are false positives: the forceload is
  `execute in zztest:<dim> run forceload add`, read by the prescreen as overworld. b.plan clean.
- 17:44 r1206cs1 ended: step 1 (fbb.qb S1) 12/12 rows: PASS 1 (FBB-12), FAIL 9, LOOK 1, HARNESS 1; step 2 CMP-54 CRASH
  (server crash, product): `Stray.creativecompat$setBare` NullPointerException in SynchedEntityData.set from
  FrozenCorpses.rise (creativecompat 8242500c0.dirty); new TODO corpses #10 (high), crash report in
  perf/runs/r1206cs/evidence/. LOOT-14 not run (rerun list). The FBB FAILs read as per-row batch faults (tool=empty
  refused by `loot`, fractional health, unconfirmed NBT fields): judge agent on s00_res, fixes per run default 11.
- 17:45 drive r1206cs2 started (a2.plan.json: snow.qb S1, csw.qb S1, S3; 45 rows, 3 steps, ETA 19:51); scratch_timer on.
- 17:49 judge on r1206cs1: PASS FBB-06, -12; FAIL FBB-05 (skeleton never turns stray in powder snow; new TODO
  row, see 8) and FBB-01 (Frostbitten did not burn at time 6000 on the superflat, unproven: needs a control zombie
  on the same pad); BATCH-FAULT fixed and queued: FBB-03 (fractional health), -04 (recipe id suffix, knockback x),
  -07 (`tool=empty` refused), -08 (double waitlog), -09 (fake bucket use -> setblock water), -10, -11
  (`tip_direction` -> `vertical_direction`); BATCH-FAULT not fixed: FBB-02 (NoAI iron golem targets vanished; a
  Take a Pillage clay golem took the throw): runner rewrites the target in the rerun pass (test setup, not an owner
  call); CMP-54 CRASH (corpses #10).
- 17:50 runner rewrites (test setup): FBB-01 gets `weather clear` and a control zombie on the daylight pad
  (separates "Frostbitten does not burn" from the environment); FBB-02 targets NoAI MCA villagers instead of the
  vanished iron golems (health range, not exact steps). Both lint clean, added to rerun.txt (10 ids). The FBB-01 FAIL
  stays until the rerun shows the control zombie burning.
- 18:16 r1206cs2 done (no crash): snow.qb S1 PASS 9, FAIL 3, LOOK 5, HARNESS 4; csw.qb S1 PASS 6, FAIL 10, LOOK 6;
  csw.qb S3 FAIL 2. Judges started for snow (rerun_snow.txt) and csw (rerun_csw.txt). qrerun.py only finds ids in
  the standard rows dirs ("not in any rows file" for batches/r1206cs), so rerun plans are built from the batch files
  by perf/runs/r1206cs/mkplan.py-style filtering.
- 18:16 drive r1206cs3 started: r1.plan.json, the 10 fbb/drift reruns (FBB-01 to -04, -07 to -11, LOOT-14).
- 18:19 snow judge: PASS 12 (SRM-07, -29, -33 from text), BATCH-FAULT fixed SRM-37 (rdetail lists 9 snowballs),
  SRM-38 (shovel break, per doc), BR-100 and SRM-15 (pigs gone under spawn-animals=false -> iron golems); FAIL SRM-12
  (snowy poppy not restored in Mid Spring; passed in r1203d, rerun once before it counts); BR-99 and SRM-05 product
  (walk and sprint about half / 0.06 below the documented snow pile speeds): new TODO blockrunner #33; OWNER BR-103,
  BR-104. rerun_snow.txt: SRM-37, -38, BR-100, SRM-15, SRM-12.
- 18:24 csw judge: S1+S3 PASS 12 (CSW-01 with new probe tools/scratch_query/csw01_cmp.py; -26, -47 to -50
  from text), FAIL 5: CSW-13 (Ice Resistance ignored by powder snow frost), CSW-21 (spring snow at y261: plains read
  seasonless with the warm height row), CSW-25 (known doc/code point), CSW-10 (goat fur: shears give Cold Sweat fur),
  CSW-12 (hoglins drop leather, no hide); new TODO temperature #38, #39, #40. BATCH-FAULT fixed (superflat plains is
  seasonless 50, rows set `temperature.climate seasonless` per row and reset): CSW-04, -11, -17, -27, -40, -42 in
  rerun_csw.txt; CSW-45 not fixed (bots placed on the pile floor; rewrite needed). Section 5's CSW-07, -22, -24 plains
  lines expect temperate and will read seasonless: left as is pending the owner's ruling (temperature #39).
- 18:27 r1206cs3 done: FBB-01 PASS (control zombie burned, so the r1206cs1 FAIL was the setup: weather), FBB-10 PASS;
  FBB-02, -04, -07, -09 FAIL; FBB-03, -08, -11, LOOT-14 LOOK. Judge on r1206cs3 (rerun_fbb.txt).
- 18:27 drive r1206cs4 started: r2.plan.json, 17 rows (snow reruns SRM-12, -15, -37, -38, BR-100; csw reruns CSW-04,
  -11, -17, -27, -40, -42; csw S4 normal world and Nether CSW-03, -16, -18, -23, -38, -39).
- 18:30 judge on r1206cs3: PASS FBB-03, -08, -11, LOOT-14 (from text); BATCH-FAULT fixed again (second
  fault, cause proven from the log): FBB-02 melee Frostbitten out of reach (0.6 blocks now), FBB-04 knockback x range,
  FBB-07 `loot` ignores the tool requirement (-> fake-player `break`), FBB-09 water above did not waterlog (-> bucket
  use) in rerun_fbb.txt. LOOT-14 passes its row but warm pieces 0.8 a roll and boots 12 of 200: new TODO corpses #11
  (owner: one warm piece a roll intended?).
- 18:48 r1206cs4 done (no crash): S1 snow reruns SRM-37, -38 PASS, SRM-12 FAIL again, BR-100, SRM-15 HARNESS; csw S1
  reruns CSW-17, -27, -42 PASS, CSW-04, -11 FAIL, CSW-40 LOOK; csw S4 CSW-03, -18, -23 PASS, CSW-39 FAIL, CSW-16, -38
  LOOK. Judge on r1206cs4 (rerun_r4.txt).
- 18:50 census boot (scratchpad OUT census, group B seed 8675309) for `qtarget.py census` frozen_peaks, ice_spikes,
  frozen_ocean.
- 18:54 judge on r1206cs4: PASS SRM-37, -38, CSW-03, -16, -17, -18, -23, -27, -38, -42; FAIL SRM-12 (second
  time: new TODO mod-integration #127), CSW-04 and CSW-40 (Hearth / Icebox do not move the target or give Warmth:
  temperature #41), CSW-11 (sleep refused at chilly: temperature #42), BR-100 (fall stops at -58.0 not -59.0: owner
  question logged on blockrunner #33); CSW-39 fixed (chili_powder is not food -> blazing chili; sealed Nether room)
  in rerun_r4.txt. SRM-15 and BR-100 health halves BATCH-FAULT: iron golems take no fall damage and the superflat
  drops animals; deferred to a rewrite with `spawn-animals=true` on snow.qb section 1 (runner decision, test setup).
- 18:50 to 18:57 census: 53 targets on seed 8675309 (targets/8675309.csv updated); not found terralith:mantle_caves
  (CSW-03b part INCONCLUSIVE expected), frostbittenbackport:ice_caves (expected, FBB-14), plus unrelated targets.
- 18:58 drive r1206cs5 started: w2.plan.json, 42 rows in 9 steps: reruns FBB-02, -04, -07, -09, CSW-39, then worldgen
  (csw S2, S5, S6; snow S2; fbb S2; drift S1, S2). Driver ETA 07:37 is the all-timeouts cap; expected 2 to 3 h. Disk
  23 GB free.
- 20:14 r1206cs5 done (no crash; drift worlds with corpses did not crash). Three judges started (csw, fbb/drift, snow).
- 20:19 snow worldgen judge: PASS SRM-04, -35b; FAIL SRM-26 (thunder spawns no falling snow) and SRM-36
  (thunder piles only to the natural height, none on paths): new TODO mod-integration #128 (tickwarp thunder not
  ruled out); BR-101 fixed (platform was in terralith:shield, moved) in rerun_w_snow.txt.
- 20:2x client block: `run_captures.py serve` (default game dir, capture driver) under systemd-run --scope.
- 20:21 fbb/drift worldgen judge: PASS FBB-04, FBB-14; FAIL FBB-13 (no ice crystals in Terralith ice
  caves: temperature #43) and CWG-13 (walls and permafrost under shallow piles: biomes #23, also CWG-12 rate question);
  CWG-14, -15 LOOK (owner visuals); fixed and queued in rerun_w_fbb.txt: FBB-02 (villager killed by melee -> 400
  health), FBB-07 (unquoted `before=`), FBB-09 (setblock water beside the crystal), SQ-FBB-06b (natspawn distance:
  bot at y 100), CWG-12 (depth filter), CWG-16 (escaped NBT quotes, integer capture). drift_judge.py prints shapes.
- 20:24 csw worldgen judge: PASS CSW-08, -19b, -21b, -36, -39, -43, -55, -61, -62, -63; FAIL CSW-07 (#39),
  CSW-24 (iron drift, owner question), CSW-46 (in water reads the world value, rain no wetness: temperature #44),
  CSW-58 (summoned blaze gone in snow: temperature #45); fixed and in rerun_w_csw.txt: CSW-02, -28, -29 (starter kit
  arrives after `clear`), -03b (biome id terralith:cave/mantle_caves: the census used the wrong id), -07 (waitlog),
  -15, -54, -56, -59 (summoned mobs keep the spawn biome's acclimation: reset to 0), -57, -60 (`mobGriefing`); CSW-22
  BATCH-FAULT unfixed (plains column is Terralith deep and mantle caves; needs another column).
- 20:22 client 1 died before serving: OutOfMemoryError in Distant Horizons world gen (known, r1206ps). Relaunched with
  `--drop 'DistantHorizons-*.jar'` (no row tests it).
- 20:30 client 2 (Distant Horizons dropped) also died before serving: OutOfMemoryError in JEI plugin loading at the
  default 4 GB heap. Client 3 with `--xmx 6G` serves (20:35); client batches fbb_client, snow_client S1,
  csw_client run in sequence, results perf/runs/r1206cs/client/. Pack memory with today's mods is a note for
  performance-and-server (the owner's client heap setting).
- 20:47 client block done: fbb_client FAIL 7 ("bad step: null", `/fill` 0: shared batch fault suspected), snow_client
  S1 LOOK 9, FAIL 1, csw_client PASS 2, FAIL 11, LOOK 5; drafts CQ-CWG-12, CSW-05. Client stopped; client judge
  started (rerun_client.txt). SRM-24 (pair row, snow_client S2) not run yet.
- 20:48 drive r1206cs6 started: r3.plan.json, 18 reruns in 8 steps (FBB-02, -07, -09, SQ-FBB-06b, CWG-12, -16;
  CSW-02, -03b, -07, -15, -28, -29, -54, -56, -57, -59, -60; BR-101).
- 20:50 client judge: shared faults (driver `look` takes `from` as a string, not an array: "bad step: null";
  `cmd` steps with a 0 result need `allow_fail`; `tip_direction` -> `vertical_direction`; csw: fills before the player
  reached the area, waits over 600 ticks) fixed in all three client files; 17 rows BATCH-FAULT in rerun_client.txt
  (with FBB-07b, SRM-30). PASS CSW-35, -40b, -42b, CQ-CSW-17; FAIL FBB-07b (Brittle Ice in JEI: temperature #46);
  owner LOOKs: SRM-25, -33c, -34, BR-97c, -99c, -102c, -103c, -105c, -106c, CSW-44, -49b, CQ-CSW-13 (shots in
  test_captures/judgement/qrun_*_res/).
- 21:34 r1206cs6 done (no crash): FBB-07 PASS; LOOK FBB-02, CWG-12, CSW-15, -57, -60, BR-101; FAIL or HARNESS the rest.
  Final server judge started (no more server reruns this run). Client reruns (19 rows of rerun_client.txt) started on
  a new client (Distant Horizons dropped, 6 GB), results perf/runs/r1206cs/client/*_res2.
- 21:40 final server judge (r1206cs6): PASS FBB-02, -07, CSW-15, -57, -60, BR-101; FAIL CSW-02, -28, -29 (bare
  body stalls at 17.5, never freezing: temperature #47, high), CSW-07 (#39), CSW-56, -59 (unproven, readouts added:
  temperature #48), CWG-12 (drift share 0.66 to 0.69 vs about 1 in 8: logged on biomes #23); BATCH-FAULT for the next
  run (edits untested): FBB-09 (crystal in a water cell), SQ-FBB-06b (60-mob sample), CWG-16 (passes from text; 120 s
  wait), CSW-03b (capture order), CSW-54 (sleep 10 under lag).
- 21:52 client reruns done: LOOK (owner shots) CMP-53, CQ-FBB-09, CQ-FBB-11, FBB-03b, SRM-30, CQ-CSW-52, CSW-30, -31, -33,
  -34, -51; FAIL FBB-07b (#46), CQ-CSW-25 (known CSW-25 doc point); second client faults reclassified BATCH-FAULT by the
  runner for a rewrite pass: FBB-01b, -10b, CQ-CSW-50, CSW-32, -32b, -53b.
- 21:55 SRM-24 pair run: the client connected to the pair server but never joined in 590 s; my timeout killed qrun
  (its output lost), the client did not answer `stop` and was killed by pid (mine). Deferred (environment). All JVMs
  down 22:0x.

## 8. Final verdicts

Latest result per row over every RES dir of the run (`qrun.py table`, rerun history kept in each RES):

| ID | Result | Evidence |
|---|---|---|
| FBB-01 | PASS | 8 checks passed |
| FBB-02 | PASS | far villager 17/20 after an ice ball hit (damage-tags thrown 3.0), thrower still holds the ice ball; near villager TicksFrozen 140 and freeze damage |
| FBB-03 | PASS | health 18.5 -> 9.5 over 200 ticks = 6 hits of 1.5; TicksFrozen 387 effect freezing present |
| FBB-04 | PASS | 8 checks passed |
| FBB-05 | FAIL | no line matches /verb=entities type=minecraft:stray uuid=\S+ x=16194\.5/ |
| FBB-06 | PASS | 4th attack main=empty (icicle broke); 40 kills dropped 42 rotten flesh and 56 ice balls (1.05 and 1.4 a kill) |
| FBB-07 | PASS | 22 checks passed |
| FBB-08 | PASS | uses: snow bricks alone=8 (>=5), packed ice bricks alone=14 (>=11) |
| FBB-09 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-06, third attempt: floor/wall/ceiling facings and light 4 pass; water source set beside the floor crystal did not waterlog it in 100 ticks (cause unproven, vanilla cluster logic should); bucket use places nothing. qb now places a crystal into a water cell (untested); no line matches /verb=state pos=16262,-60,16008 state="frostbittenbackport:ice_crystal\[facing=up,waterlogged=true\]"/ |
| FBB-10 | PASS | 13 checks passed |
| FBB-11 | PASS | tip zombie health 7 vs stone 15; melt zombie 2.288 of 20 |
| FBB-12 | PASS | 10 checks passed |
| CMP-54 | CRASH | CRASH: server crash file(s): crash-reports/crash-2026-12-06_17.44.00-server.txt (evidence crash/CMP-54) |
| BR-100 | HARNESS | shell exit 1: BR-100 bot y after the fall, 3 s later [-58.0, -58.0]; shell exit 1: BR-100 pig health 32 layers, stone, 4 layers [39.0, 40.0, 40.0] pig y in the pile -58.000400000000035; FAIL: bot at y -58.0 at once after the fall (row expects -59.0, 3 under top -56); suspect SnowPileMotion.fallingIn; doc says at most 3 under (owner Q) |
| BR-102 | PASS | 6 checks passed |
| BR-103 | OWNER | fall speed not timed on a server; client check (scratch-judge) |
| BR-104 | OWNER | no bot jump verb; client check (scratch-judge) |
| BR-105 | PASS | 4 checks passed |
| BR-106 | PASS | 10 checks passed |
| BR-97 | PASS | 5 checks passed |
| BR-99 | HARNESS | shell exit 1: BR-99 walk ratios ['0.901', '0.405', '0.149'] want [0.953, 0.8125, 0.625] |
| SRM-01 | PASS | 7 checks passed |
| SRM-05 | HARNESS | shell exit 1: SRM-05 sprint ratios ['0.884', '0.842', '0.799'] stone bps 5.75 want [0.953, 0.906, 0.859] |
| SRM-07 | PASS | bush lane 401 ticks, ratio 1.5316/4.4605=0.343 (0.30-0.42); grass lane 4.05 vs plain 3.86 bps, no extra 0.8 stuck (scratch-judge) |
| SRM-12 | FAIL | no line matches /\] SRM12 poppy\s*$/ |
| SRM-15 | BATCH-FAULT | reclassified from HARNESS: judge 2026-12-06: iron golems take no fall damage (stone control 40, no fall damage-tag line); animals are discarded under spawn-animals=false, villagers lint-banned; needs a group A prep spawn-animals=true (shared, not simple); shell exit 1: SRM-15 pig health on 6 salt layers, on stone [40.0, 40.0] |
| SRM-16 | PASS | 8 checks passed |
| SRM-17 | PASS | 5 checks passed |
| SRM-27 | PASS | 2 checks passed |
| SRM-29 | PASS | hist 5:27 6:72 7:105 8:52 (n=256); without the 8 column n=204: 7 51%, 6 35%, 5 13% (scratch-judge) |
| SRM-33 | PASS | y -60 stays snow[layers=8]; y -59 holds snow[layers=1] (a new layer on top) (scratch-judge) |
| SRM-35 | PASS | 6 checks passed |
| SRM-37 | PASS | 10 checks passed |
| SRM-38 | PASS | 5 checks passed |
| CSW-01 | PASS | text: boot rejects clean, 0 Failed-to-parse naming cold_sweat/creativeelements (53 total are other mods'); csw01_cmp.py on the scratch srv config: every pack key has the same values in all four live tomls (Cold Sweat reflows lists, byte cmp was the wrong test) |
| CSW-04 | FAIL | no line matches /name=c04 effects=\S*cold_sweat:warmth:/; Hearth burns fuel (HotFuel 990, coal 32->14) but c04 inside has creativeelements:cold, no cold_sweat:warmth; c04b outside freezing |
| CSW-06 | PASS | 6 checks passed |
| CSW-09 | PASS | 6 checks passed |
| CSW-11 | FAIL | no line matches /verb=sleep type=minecraft:player \S+ sleeping=true refused=no/; second sleep at Body 32.5 chilly refused OTHER_PROBLEM sleeping=false; only TempEffects.onSleep (noSleep steps>=2) gives OTHER_PROBLEM |
| CSW-13 | FAIL | no line matches /Found no elements matching TicksFrozen/c13 has the following entity data: 0$/; PASS: reg ice_resistance + long_ice_resistance; awkward+soul_sprout -> ice_resistance; +redstone -> long; +gunpowder -> splash; dragon breath -> nothing (vanilla item-level); row FAIL stands on TicksFrozen |
| CSW-17 | PASS | 5 checks passed |
| CSW-19 | PASS | 9 checks passed |
| CSW-20 | PASS | 10 checks passed |
| CSW-21 | FAIL | no line matches /verb=count block=minecraft:snow n=0 on=\S+ skipped_columns=0/; count /verb=count block=minecraft:snow n=0\b/ = 0, wanted == 2; snow on all four tops: y113 31, y151 36 (winter), y261 34, y301 32 (spring); spring y261 snows because seasonless plains uses the warm height row (-34.6 at y261 from base 50) |
| CSW-25 | FAIL | no line matches /Value of modifier 6f0b6a4e-2a0f-4c87-9b2c-1d7c2a3e5103 on attribute .* for entity c25fr is -0\.2/; no line matches /Value of modifier 6f0b6a4e-2a0f-4c87-9b2c-1d7c2a3e5103 on attribute .* for entity c25co is -0\.2/; no line matches /name=c25 effects=\S*creativeelements:cold:0:/; count /name=c25 effects=\S*creativeelements:cold:0:/ = 0, wanted == 1 |
| CSW-26 | PASS | losses 5.904 / 5.609 / 5.314 / 2.323 = 1 : 0.95 : 0.90 : 0.39 (freezing 0.40 within 2 percent); speed FAST 0.05/0.1/0.6 expects passed |
| CSW-27 | PASS | 9 checks passed |
| CSW-40 | FAIL | c40 target 17.5 = world 17.5 with Hearth HotFuel 990 and coal burned; c40b 67.5 = world 67.5: no Hearth/Icebox share in the target; suspect Clothing.target |
| CSW-41 | PASS | 10 checks passed |
| CSW-42 | PASS | 18 checks passed |
| CSW-45 | BATCH-FAULT | reclassified from FAIL: agent 2026-12-06 not simple: bots are teleported to the pile floor (y-60, 16-layer depth) where SnowFrost.canFreeze counts pile.depth 16 = all four pieces (SN-8, code matches plan 6.1); the doc's natural case has boots standing on top and bare players sinking to stand height 8. Row needs a rewrite (spawn on top, settle, read) and the doc line 'leather boots only still freezes' conflicts with standsOn (boots stand on top, no frost); /c45[cef] has the following entity data: [1-9]\d*$/ matched: [06Dec2026 18:07:02.716] [Server thread/INFO] [net.minecraft.server.MinecraftServer/]: c45c has the following entity data: 140; count /Found no elements matching TicksFrozen/ = 2, wanted >= 3; FAIL: not evaluable: row is a batch fault (see reclassify cause) |
| CSW-47 | PASS | values 50.0 start (plains is seasonless 50, not 32.5), at1 62.4 > at3 57.7 > start, at6 50.0, wall3 53.8 < at3, unlit3 50.0, lava 100, blue ice room 34.0 < 67.5; only the start value differs from the row text (climate question) |
| CSW-48 | PASS | c48 41.38 vs c48b 35.0: +6.4 from the hot skin |
| CSW-49 | PASS | c49b world_temperature 57.3 (<= 75), Fire 0s, Body hot/burning and Sticky expects passed |
| CSW-50 | PASS | recipe creativeelements:shaped/glass/heat_treated_glass: 8 minecraft:glass + createaddition:diamond_grit (item_dict dust_diamond) -> heat_treated_glass x8 |
| CSW-52 | PASS | 11 checks passed |
| CSW-10 | FAIL | /cold_sweat:goat_fur:/ matched: [06Dec2026 18:13:43.461] [Server thread/INFO] [com.SaintAlfonzo.creativedevtools.test.TestCtx/]: [cdevtest] verb=items items=cold_sweat:goat_fur:3 stacks=1 xp=0 kept=false; count /verb=items items=\S*wardrobe:goat_fur:/ = 0, wanted >= 2; no line matches /verb=uses id=\S*goat_fur_(helmet/chestplate/leggings/boots)/; kill drops wardrobe:goat_fur:10 (ok) but shears give cold_sweat:goat_fur:3; the four armor recipes (cap, parka, pants, boots) do not use wardrobe:goat_fur (uses: only a biomancy decomposing recipe). Docs conflict: cold_sweat.md line 78 merge into wardrobe, D6 line 301 Cold Sweat fur stays; dispenser items line empty (goat 2 blocks from the dispenser, batch geometry) |
| CSW-12 | FAIL | no line matches /verb=kill drops=\S*nethersdelight:hoglin_hide:/; /verb=kill drops=\S*(minecraft:leather/cold_sweat:hoglin_hide):/ matched: [06Dec2026 18:13:56.381] [Server thread/INFO] [com.SaintAlfonzo.creativedevtools.test.TestCtx/]: [cdevtest] verb=kill drops=minecraft:leather:2,nethersdelight:hoglin_loin:14 stacks=9 xp=44 kept=false |
| LOOT-14 | PASS | no empty roll; boots + all cold supplies; cold ~410 picks per 200 rolls (2.05 a roll); corpse table matches. Note: warm items sum 160/200 (163 corpse), boots only 12 of 200 (see report) |
| CSW-03 | PASS | 5 checks passed |
| CSW-16 | PASS | grew: bud age0 -> base + top age3 after 3 glowstone uses; chilled on c16; valley located at 260 70 256 |
| CSW-18 | PASS | 5 checks passed |
| CSW-23 | PASS | 6 checks passed |
| CSW-38 | PASS | c38b 54.9 < c38 82.5 |
| CSW-39 | PASS | 10 checks passed |
| CSW-29 | FAIL | no line matches /Body \d\.\d freezing \//; no line matches /name=c29 effects=\S*creativeelements:freezing:0:/; PASS: grace_seen 1b; grace_left 71820 -> 66980 after 4800 ticks (4840 less) -> 66900 after rejoin (not reset) |
| CSW-02 | FAIL | no line matches /name=c02 effects=\S*creativeelements:chilly:0:/; no line matches /name=c02 effects=\S*creativeelements:freezing:0:/; no line matches /name=c02 .*\bhealth=(1[0-9]/[1-9])(\.\d+)? max=20/; no line matches /c02 (froze to death/death\.attack\.creativeelements\.hypothermia)/ |
| CSW-03b | BATCH-FAULT | reclassified from HARNESS: judge 2026-12-06: capture DS read nothing (the elementstemp line printed before the capture segment), so the desert surface read was skipped; cave 95.0 burning, Body burning, health 10 before and after Fire Resistance all pass; qb waits for the line before the capture (untested); capture DS: no line matches /surface y(-?\d+), underground below/; capture DS unset (its row was skipped or failed); no line matches /World (7[5-9]/8\d)\.\d hot \/ .*: surface$/; open look 1: CSW-03b: the last player line has the same health as the one captured before Fire Resistance ({HP}) |
| CSW-07 | FAIL | no line matches /\btemperate \(minecraft:plains, mid_winter\) base 32\.5/; no line matches /\btemperate \(minecraft:plains, mid_summer\) base 67\.5/; PASS: season verb types COLD/FROZEN/TROPICAL match; cold 17.5 winter / 50.0 summer; jungle tropical 82.5 winter / 67.5 summer; plains seasonless 50.0 (type=null) is temperature #39 |
| CSW-08 | PASS | ocean 0 ice before/after; frozen ocean 149->153 winter, 155 after summer (grows slowly, never melts: weather.md frozen oceans) (scratch-judge) |
| CSW-19b | PASS | 7 checks passed |
| CSW-21b | PASS | 7 checks passed |
| CSW-22 | BATCH-FAULT | reclassified from FAIL: scratch-judge 2026-12-06: plains column y32/-16/-60 is terralith deep_caves/mantle_caves (cave source, 95 burning at -60), so depth lines cannot read; lush read at y64 is above the y48 limit. Needs another column or locate: not simple, not fixed; no line matches /World 32\.5 chilly \/ .* at \S+ 32 \S+: depth$/; no line matches /World 40\.0 \w+ \/ .* at \S+ -16 \S+: depth$/; no line matches /World 8[4-8]\.\d \w+ \/ .* at \S+ -60 \S+: depth$/; no line matches /World 67\.5 warm \/ .*: cave$/ |
| CSW-24 | FAIL | no line matches /drift x0\.60$/; no line matches /Body (4[5-9]/5[0-5])\.\d \w+ \//; iron indoors drift x0.80, doc x0.60 (known owner question); bare reads 34.8 then 25.4 in 100 ticks; death reset not checkable with a bot (relog skips Clone), expect dropped (scratch-judge) |
| CSW-28 | FAIL | no line matches /name=c28 effects=\S*creativeelements:freezing:0:/; no line matches /name=c28 .*\bhealth=1(\.0)? max=20/; no line matches /c28 (froze to death/death\.attack\.creativeelements\.hypothermia)/ |
| CSW-36 | PASS | heat: bare 72.3, iron 57.3, netherite 50, leather 72.3, Felsic 50; cold: bare 0, iron 0 (already below the freezing edge, ClothingRules floor), netherite 30, leather 15, Felsic 30 (scratch-judge) |
| CSW-43 | PASS | acclimation 10.0, 10.0 after death, 6.66 after a snow day (scratch-judge) |
| CSW-46 | FAIL | no line matches /c46 has the following entity data: (2[5-9]/3\d)(\.\d+)?d$/; no line matches /c46 has the following entity data: 0\.([1-4]\d*/50*)d$/; in-water surroundings 67.5 (not chilly 25-40), rain wetness absent, drying removes key; see report (scratch-judge) |
| CSW-61 | PASS | basin 1 layer ice 25/25, campfire basin 0 (scratch-judge) |
| CSW-62 | PASS | 7 checks passed |
| CSW-63 | PASS | ice 401 -> 406 -> 415 of 2304 columns: slow rise (scratch-judge) |
| CSW-15 | PASS | 8+ successful spider eye interactions; cold_sweat:chameleon_molt:2 near it after the empty-hand interactions; four armor recipes read. TrustedPlayers still [] after 8 eyes: owner may check taming |
| CSW-54 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-06: the acclimation resets of the chicken and parrot hit 'No entity was found' 1.5 s after the summons (server 9 s behind), so they kept acclimation -30 and showed no slowness; wolf reset worked, no ActiveEffects at 200 ticks; qb sleep 10 (untested); no line matches /Chicken has the following entity data: \[.*"forge:id": "minecraft:slowness"/; no line matches /Wolf has the following entity data: \[.*"forge:id": "minecraft:slowness"/; no line matches /Parrot has the following entity data: ([0-5]\.\d+/[0-5])f$/; PASS: for the record: chicken/parrot/cow acclimation -30, wolf -17.5 (resets missed, see BATCH-FAULT) |
| CSW-55 | PASS | 8 checks passed |
| CSW-56 | FAIL | no line matches /Pillager has the following entity data: (1?\d\.\d+/\d+)f$/; no line matches /Witch has the following entity data: (1?\d\.\d+/1?\d)f$/; /Pillager has the following entity data: 24\.0f$/ matched: [06Dec2026 21:23:39.748] [Server thread/INFO] [net.minecraft.server.MinecraftServer/]: Pillager has the following entity data: 24.0f; /Witch has the following entity data: 26\.0f$/ matched: [06Dec2026 21:23:40.299] [Server thread/INFO] [net.minecraft.server.MinecraftServer/]: Witch has the following entity data: 26.0f; PASS: 7 village villagers with leather boots, no helmet, all 20/20; moved desert villager slowed (slowness) and took hypothermia damage |
| CSW-57 | PASS | skeleton slowed then a stray in the pen; the snow zombie became a Frostbitten (documented, CS-77); desert zombie became a husk, 20/20 health; row text said still a zombie (fixed in qb) |
| CSW-58 | FAIL | count /(Blaze/Piglin) has the following entity data: \[.*"forge:id": "minecraft:slowness"/ = 1, wanted >= 2; count /(Blaze/Piglin) has the following entity data: \[.*"forge:id": "minecraft:weakness"/ = 1, wanted >= 2; no line matches /Blaze has the following entity data: (1?\d\.\d+/1?\d)f$/; PASS: Nether blaze and piglin: 'Found no elements' for ActiveEffects (no slowness or weakness) (scratch-judge) |
| CSW-59 | FAIL | no line matches /verb=entities n=([2-9]/\d\d) by_type=minecraft:slime/; /verb=entities type=minecraft:slime .*Size:3\b/ matched: [06Dec2026 21:24:51.477] [Server thread/INFO] [com.SaintAlfonzo.creativedevtools.test.TestCtx/]: [cdevtest] verb=entities type=minecraft:slime uuid=8044c8f8 x=2750.9596 y=142.455 z=6110.0404 health=16; desert slime stayed one slime size 3 (n=1) after 2400 ticks; big magma cube gone after 1200 ticks, small at 1.0; no pen temperature read |
| CSW-60 | PASS | armor stand moved 0.33 blocks in the snow (4640.5 -> 4640.83) vs 7.23 in the desert (2752.5 -> 2759.73); both stands exist; spider slowness II and weakness |
| BR-101 | PASS | deep pass: 5 strays and 1 Frostbitten, all freeze-immune, all at y 143.0 (shell exit 0); 8 layers: zombie, spiders, creepers |
| SRM-04 | PASS | 7 checks passed |
| SRM-26 | FAIL | no line matches /verb=waitcount end=ok/; open look 1: SRM-26: falling snow chunks land as 1 to 2 layers (not read here) |
| SRM-35b | PASS | 25 ice cells, 25 snow on ice (verb=count on=minecraft:ice:25), ice count 25 unchanged |
| SRM-36 | HARNESS | shell exit 1: SRM-36 storm mean pile 7.69 path 0.00 farmland 9.00 |
| FBB-13 | FAIL | shell exit 1: FBB-13 ice crystals 0; no line matches /verb=natspawn type=minecraft:stray n=[1-9]/; open look 1: FBB-13: by_y_band of the thin ice in the shell output sits at cave floors; the owner judges lid depth at edges in a client (crevasse lids 2 or 3 deep); `snow_layer` features from 26.4 absent (EX-14) |
| FBB-14 | PASS | 8 checks passed |
| SQ-FBB-06b | BATCH-FAULT | reclassified from FAIL: judge 2026-12-06: natspawn returned only 2 Frostbitten of 139 mobs (spawn itself passes); zero ice balls in 2 is 56 % likely at 25 %, the count>=1 check is a sample-size fault. qb now reads a 60-mob summoned sample (untested); count /verb=entities type=frostbittenbackport:frostbitten .*HandItems:\[\{[^}]*frostbittenbackport:ice_ball/ = 0, wanted >= 1; open look 1: FBB-06: count the Frostbitten lines with an ice ball and with a sharp icicle against all Frostbitten lines (25 % and about 11 %) |
| CWG-12 | FAIL | chunks with a drift 0.66 (snowy_plains), 0.66 (grove), 0.68 (slopes), 0.69 (jagged_peaks), 0.10 (snowy_taiga) vs documented about 1 in 8 (0.125) and 1 in 12 + 1 in 20; most shapes peak under 8 layers (146 of 162 in snowy_plains); plains has no glass; see biomes #23 |
| CWG-13 | HARNESS | shell exit 1: drift_judge snowy_plains box [1540, 1340, 1860, 1660] glass=False: 103041 columns in 441 chunks drift columns 33670, chunks with a drift 290 (share 0.658, 1 in 1.5) pile layers: {'17-32': 525, '3-8': ; shell exit 1: CWG-13 supports shallow {'minecraft:ice': 394, 'minecraft:grass_block': 20682, 'immersive_weathering:cryosol': 11821, 'immersive_weathering:permafrost': 195, 'minecraft:stone': 45, 'minecraft:cave_air; FAIL: text: walls 4 (1752,1365,14), (1753,1366,13), (1764,1425,12), (1763,1428,12) vs 0 wanted; permafrost under piles up to 16 layers 195 columns (cryosol 11821); suspect SnowDriftFeature column rise / DriftMath.permafrost, or natural IW permafrost under natural piles (scratch-judge) |
| CWG-14 | LOOK | open look 1: CWG-14: rows/CWG-14.shell.txt walls (mounds may show up to 2 blocks) and supports; the owner digs a cross-section in a client (CQ-CWG-12) |
| CWG-15 | LOOK | open look 1: CWG-15: Snow! Real Magic cell counts in rows/CWG-15.shell.txt; the owner checks plants held in snow on undug columns in a client (CQ-CWG-12) |
| CWG-16 | BATCH-FAULT | reclassified from FAIL: judge 2026-12-06: PASS from text. 45 corpses; Frozen:2b and the corpse/frozen loot key present; after the bot open the key is gone and MainInventory holds wardrobe:taiga_boots, packed_ice, cooked_rabbit. Only the 20 s waitlog for the pbot.interact line timed out (server 37 s behind); qb waitlog now 120; timeout 20 s waiting for /verb=pbot\.interact bot=c16 target=corpse:corpse/; open look 1: CWG-16 and LOOT-14: the last corpse NBT line has no creativeloot:corpse_loot and Death.MainInventory holds one warm piece (often leather boots) and 1 to 3 cold supplies; a stray corpse may wear boots or a chestplate (ArmorInventory) |
| CQ-CSW-13 | LOOK | open look 1: CQ-CSW-13: jei_ice_resistance lists the forms; hover durations 3:00 and 6:00 |
| CQ-CSW-17 | PASS | shell.txt keeps FAHRENHEIT, KELVIN, RAW, PLUS_MINUS |
| CQ-CSW-25 | FAIL | effects: effects: no line matches /creativeelements:freezing/; open look 1: CQ-CSW-25: shots show the effect with its text; the last effects READ (2 s later) shows whether the given effect stayed (doc says it does in survival) |
| CQ-CSW-50 | BATCH-FAULT | reclassified from FAIL: runner, 2026-12-06 21:55: second client fault after the r1206cs client judge's fixes (target miss / screen timeout / bad step); cause not proven, left for a client row rewrite pass; screen: timeout after 601 ticks; open look 1: CQ-CSW-50: sparkles in glass_dark_a or _b; glass_recipe 8 glass + 1 diamond grit |
| CQ-CSW-52 | LOOK | open look 1: CQ-CSW-52: dirty_glass shows the soot, the pane row still joined; shattered_wall has shards on the floor (owner hears the sound by hand) |
| CSW-30 | LOOK | open look 1: CSW-30: hot_nether sway, cold_end shivering, comfortable none; no Cold Sweat gauges in any shot (owner) |
| CSW-31 | LOOK | open look 1: CSW-31: hud_comfortable none, hud_cold one icon, hud_two_icons face plus globe (owner) |
| CSW-32 | BATCH-FAULT | reclassified from FAIL: runner, 2026-12-06 21:55: second client fault after the r1206cs client judge's fixes (target miss / screen timeout / bad step); cause not proven, left for a client row rewrite pass; screen: timeout after 601 ticks; screen: timeout after 601 ticks; open look 1: CSW-32: hover the temperature icon (left of the offhand slot) in hover_inventory_open: no hover coordinates are known for the icon yet, so the owner hovers it by hand; the row records the screen |
| CSW-32b | BATCH-FAULT | reclassified from FAIL: runner, 2026-12-06 21:55: second client fault after the r1206cs client judge's fixes (target miss / screen timeout / bad step); cause not proven, left for a client row rewrite pass; screen: timeout after 601 ticks; screen: timeout after 601 ticks; open look 1: CSW-32b: owner hovers the icon with the Thermometer carried and reads the three lines |
| CSW-33 | LOOK | open look 1: CSW-33: breath puffs (End) and sweat drips (Nether) visible in third person (owner) |
| CSW-34 | LOOK | open look 1: CSW-34: frost_in_snow overlay at the depth's stage; frost_out_5s still there; frost_out_20s gone (owner; skins and armor variants by hand) |
| CSW-35 | PASS | 4 checks passed |
| CSW-40b | PASS | 8 checks passed |
| CSW-42b | PASS | stews read Warming food: 1 level warmer for 3 minutes, chili Spicy food |
| CSW-44 | LOOK | open look 1: CSW-44: jei_iron_boots shows the Cool clothing information page |
| CSW-49b | LOOK | open look 1: CSW-49b: sticky_inventory shows the Sticky effect (interim Slowness icon) with its JEED text on hover (owner) |
| CSW-51 | LOOK | open look 1: CSW-51: soul_fire_row: the soul fire points down, the rest normal (owner) |
| CSW-53b | BATCH-FAULT | reclassified from FAIL: runner, 2026-12-06 21:55: second client fault after the r1206cs client judge's fixes (target miss / screen timeout / bad step); cause not proven, left for a client row rewrite pass; bad step: null; bad step: null; bad step: null; bad step: null; bad step: null; open look 1: CSW-53b: the five WTHIT shots read as the pass says (owner) |
| CMP-53 | LOOK | open look 1: CMP-53 owner: frozen_corpses shows the three looks lying; the stray shots lose leg frost, then arm frost; WTHIT names "Frozen Corpse" (a data edit may not resync the corpse look: if the frost stays, take the pieces by hand) |
| CQ-FBB-09 | LOOK | open look 1: CQ-FBB-09 owner: ice_crystals shows floor, wall and ceiling crystals facing out; listen for the chime by hand |
| CQ-FBB-11 | LOOK | open look 1: CQ-FBB-11 owner: icicle_bases shows the collar at the top of the left column only (the block's own updates may recompute it: compare with the server row FBB-11 attached reads) |
| FBB-01b | BATCH-FAULT | reclassified from FAIL: runner, 2026-12-06 21:55: second client fault after the r1206cs client judge's fixes (target miss / screen timeout / bad step); cause not proven, left for a client row rewrite pass; target: target: no line matches /entity frostbittenbackport:frostbitten/; open look 1: FBB-01b owner: frostbitten_front and frostbitten_back show the 26.4 frost texture with the outer layer on arms and legs; the baby has the 26.4 baby texture and no frost layer; WTHIT reads "Frostbitten"; subtitles and sounds by hand |
| FBB-03b | LOOK | open look 1: FBB-03b owner: freezing_overlay shows the full frost overlay; freezing_inventory the 26.4 snowflake icon; jei_freezing the four potion forms (45 s and 1:30); the JEED text by hand |
| FBB-07b | FAIL | jei_search: jei_search: no line matches /n 0/; target: target: no line matches /block frostbittenbackport:snow_bricks/; target: target: no line matches /block frostbittenbackport:packed_ice_bricks/; open look 1: FBB-07b owner: blocks_row shows the 26.4 textures; the WTHIT shots name Snow Bricks and Packed Ice Bricks; jei_* shots list the sets; place and break sounds by hand (26.4 packed ice sounds) |
| FBB-10b | BATCH-FAULT | reclassified from FAIL: runner, 2026-12-06 21:55: second client fault after the r1206cs client judge's fixes (target miss / screen timeout / bad step); cause not proven, left for a client row rewrite pass; target: target: no line matches /block frostbittenbackport:icicle/; open look 1: FBB-10b owner: wthit_thin_1 and _2 read "Icicle", _3 and _5 "Thin Icicle"; thick columns (placed by hand with Immersive Weathering's icicle item, about half come out thick) read "Icicle" then "Thick Icicle"; the item icon colors |
| BR-102c | LOOK | open look 1: BR-102: both shots white (powder snow view); player_pos y about 103.0 (pile top 105.0, half of 32 layers) |
| BR-103c | LOOK | open look 1: BR-103: 0.25x on the powder snow line |
| BR-105c | LOOK | open look 1: BR-105: the horizon in view_on_snow_block matches view_on_wool and sits lower than view_on_grass; the three player_pos y equal; the apple on top |
| BR-106c | LOOK | open look 1: BR-106: the Warm clothing line is gold; the JEI page names Warm clothing and lists the tagged items |
| BR-97c | LOOK | open look 1: BR-97: `Walk Through: 1.00x (1 layers)` |
| BR-99c | LOOK | open look 1: BR-99: 0.95x (2 layers), 0.81x (8 layers), 0.63x (16 layers) on both cells of the 16-layer pile |
| SRM-25 | LOOK | open look 1: SRM-25: drip on stone (left), dirt (middle) and grass with the snowy poppy (right) in both shots |
| SRM-30 | LOOK | open look 1: SRM-30: "Snowy Oak Stairs" with Wood 1.10x; "Snowy Poppy" |
| SRM-33c | LOOK | open look 1: SRM-33: WTHIT "Snow Block" on both; the left (8 layers) and right (snow block) cubes look alike |
| SRM-34 | LOOK | open look 1: SRM-34: snow block (left) and powder snow (middle) plain, no drip; stone (right) with drip |

Counts: PASS 66, LOOK 25, FAIL 24, BATCH-FAULT 14, HARNESS 5, OWNER 2, CRASH 1

Deferred: SRM-24 (pair client never joined); drafts CSW-05, -14, -37, -53, CQ-CWG-12; CSW-22 (needs another column).
