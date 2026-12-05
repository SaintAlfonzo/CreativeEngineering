# Scratch run 2026-12-03 b (r1204)

> Open questions, failures and looks moved to [plan_dated_fixes.md](../plan_dated_fixes.md) (2026-12-04).

## 1. Scope

Owner request 2026-12-03: unsupervised scratch testing and batch-fault fixing with subagents, with the parameters and
priorities of r1203 ([scratch_run_2026-12-03.md](scratch_run_2026-12-03.md)). Order:

1. Batch faults first, with reruns, post-fix retests and rebuilt rows.
2. Other tests of 1.3.0 and 1.3.1 behavior.
3. Tests that never ran.
4. Stalest tests first.

Pack code and content are not changed to pass a row; product bugs go to their TODO rows.

| Drive | Plan | Content |
|---|---|---|
| r1203c | resumed | last 5 steps: repaired rows |
| r1204a | `perf/runs/r1204/a.plan.json` | 15 repaired rows (`rerun_next.txt`) |
| r1204b | added when ready | rows repaired during this run |
| r1203d | `perf/runs/r1203/d.plan.json` | 76 rows, 1.3.0 and 1.3.1 |
| r1203e | `perf/runs/r1203/e.plan.json` | 21 food rows covering 86 tests |

Queue: `perf/runs/r1204/queue.txt`, read again after every drive (`tools/scratch_query/drive_chain.sh`).

## 2. Jars and setup

As r1203 (its section 1.2): no change under `development/` since. Common, Calendar and Loot come from build/libs.
Perf session r1204. Rows dir for every qrun call: `QROWS_DIR=$PWD/tools/scratch_query/batches/r1201d/rows`.

Start or resume: `systemd-run --user --unit=r1204-drive --collect -p OOMPolicy=continue -E PATH="$PATH" -E
QROWS_DIR="$PWD/tools/scratch_query/batches/r1201d/rows" -E JFR_MAX=300m --working-directory="$PWD" bash
tools/scratch_query/drive_chain.sh perf/runs/r1204/queue.txt`. Stop: write `perf/runs/<drive>/drive/STOP`.

## 3. Run notes

- 2026-12-03 17:03 preflight: `check_all.py --fast` 53 run, 1 failed (`spelling_docs`, two words in the r1203 doc; fixed).
- 2026-12-03 17:07 tool fix: `bootexpect` / `bootreject` before a `restart` now read the boot they stand in (27 rows;
  offline tests 25 of 25).
- 2026-12-03 17:09 r1203c resumed; server up 17:12.
- Batch-fault repairs for r1204b (untested until it runs; a subagent's report, causes from row logs and saved files):
  - BF-FIX SQ-UPG-06, -09, -11: the boot-2 mod set switch deleted the edited configs -> saved and put back in the section prep.
  - BF-FIX SQ-UPG-02: reject matched `weathered_cardboard_box`, Engineering's again -> excluded.
  - BF-FIX SQ-UPG-15: compare allows only the documented canned hamimelon merge; its exit code now counts.
  - BF-FIX SQ-FCK-20: water washed the neighbor cells away -> glass around the rice.
  - BF-FIX SQ-LOOT-03: baseline older than a loot fix -> namespaces edited after the dump are listed and not compared.
  - BF-FIX SQ-RD-26: fails only on a jungle-surface chunk. BF-FIX SQ-HH-439: reads at 600 ticks, before carried loot drops.
  - SQ-SALT-05: already rewritten, rerun only. Superseded, not run: SQ-CFR-02, SQ-CGE-15, SQ-CIF-01, SQ-DEP-02 (rerun),
    SQ-EDL-02, SQ-PS15B-09, SQ-PSD-05, SQ-PTH-16. Client rows, not run: CQ-CEN-02, CQ-CMP-30, CQ-MELT-02, SQ-AC-04,
    SQ-TSY-01, SQ-WE-02.
- Keep `jar_archive/release_1202/` until r1204b has ended.
- Queued r1204f (39 new rows for 152 never-run tests, `batches/r1204/`, map `perf/runs/r1204/f_map.csv`) and r1204g1 (first
  150 of the stalest rows; the rest is `g_rest.plan.json`). Next tranche of new rows: after r1204f has run once.
- 2026-12-03 18:22 STALL on r1203c step 38 (finding 5); 18:53 own server pid 112840 killed (the Chunky task could not be
  canceled), then the row's own wait shell. SQ-EFB-04 to -07 are in r1204b, on a fresh world.
- 2026-12-03 18:54 r1204a started.
- 2026-12-03 20:38 r1204a done (9 of 9 steps), r1204b started. r1204c (reruns the judges fixed, and SQ-FGD-15c with a typed
  census) is queued before r1203d.
- 2026-12-03 21:38 STALL on r1204b step 8 (finding 5 again); the row is left to its own wait cap, then the server is stopped.
  SQ-EFB-07 is in r1204c for one rerun.
- 2026-12-03 22:00 r1204b step 8: server killed after Chunky refused a new task; r1204c next (15 rows). BF-FIX SQ-EFB-04:
  `gone` with 0 lines to check exits 1 -> the row judges `contradictions: 0` itself. SQ-EFB-05 awk skips 0/0 lines.
- 2026-12-04 00:11: r1204c done 2026-12-03 23:54 (PASS 9, BATCH-FAULT 4, FAIL 1, OWNER 1). BF-FIX SQ-SALT-01, SQ-SALT-04,
  SQ-FDB-07, SQ-MOB-N6: queued as r1204d (`perf/runs/r1204/d.plan.json`), after r1203d and before r1203e. SQ-MOB-N6
  judging: 3 or more of 10 outposts with allays PASS, 0 FAIL, 1 or 2 reported as under the rate in MS-31; fewer than 8
  "Generated structure" lines is a batch fault.
- 2026-12-04 02:08: r1203d step 18 (WG30) ended early: the row id of SQ-WG30-A03 is over the 255 byte file name limit.
  `fsid` in `qrun.py` and `qverdict.py` now shortens such names. SQ-WG30-A03 is in the r1204d plan. The same
  step logged `Failed to store chunk` once (01:39, ConcurrentModificationException); the server went on.
- 2026-12-04 02:13: r1203d steps 1 to 18 judged (PASS 36, FAIL 13, BATCH-FAULT 9). BF-FIX SQ-HH-1563, SQ-WO-18, SQ-WO-34,
  SQ-WG30-A01 (judge), SQ-PS15-03 (chance 1.0 set by a restart in the row), SQ-WO-14 (2 s wait before the first read):
  all added to r1204d with SQ-WG30-A03, now 11 rows. Not rerun: SQ-CS2-02, -03 (stale rows), SQ-CWG-09 (perf bot never
  acknowledges teleports, tool change).
- 2026-12-04 03:05: r1203d step 19 (EFB) deadlocked at 02:50 in SQ-EFB-09, and r1204e step 2 the same way at 07:48 in
  SQ-EFB-10 (noted 08:06). Worker thread: a structure piece adds a wandering trader while its chunk generates; Alex's
  Mobs (`ServerEvents.onEntityJoinWorld`, special spawn event) may add an elephant, and `EntityElephant.canSpawnWithTraderHere` reads
  a block of the live level, so the chunk waits for itself. A player's world freezes the same way. Evidence: two jstacks
  and the log in `perf/runs/r1203d/s18_res/crash/` and `perf/runs/r1204e/s01_res/crash/`. PRODUCT FINDING. The MCA
  `ReaperSpawner` frame in the first dump is only where the server thread happened to wait. Own servers killed, cut-off
  rows queued again. Workaround on scratch servers only: `tools/scratch_query/srv_scripts/zz_am_trader_deadlock.js`
  (copied by `prep_srv.sh`, sets the trader elephant chance to 0); remove it when the pack fixes the bug.
- 2026-12-04 08:30: r1204e done 08:24. Step 3 (WGE) crashed again at 08:08 in SQ-WGE-05b, the same ConcurrentModificationException
  as r1203d step 20, both times 0.2 s after `forceload remove` at the desert village near [-704, 2512] (seed 8675309).
  REPRODUCIBLE: PRODUCT FINDING, do not rerun the row until it is fixed. Rows -09, -11 and -14 queued as r1204e3.
- 2026-12-04 08:31: disk 43 GB free, `qclean.py --old --need 62 --apply` removed perf parse caches and old recordings only.
- 2026-12-04 10:25: r1204e2 and r1204e3 judged. BF-FIX SQ-WGE-14 (wider box), SQ-WO-09 (the tree woke, then slept again
  before the read), SQ-EFB-16 (a square with known hard cases; its pass rule now also takes water deeper than 2 under a
  kept start): queued as r1204e4, after r1203e. SQ-WGE-11 PARTIAL from saved worlds (`tools/scratch_query/meta_shares.py`):
  27 meta starts, 0 wrong; the "within 15 %" comparison has no baseline. OWNER: drop it?
- 2026-12-04 10:33: r1203e (food) judged: 86 test ids, PASS 71, FAIL 3 (HTD-24, HTD-27, HTD-20), 12 awaiting the rerun of
  SQ-W2FP-02, -05, -06 (BF-FIX, queued as r1204e5).
- 2026-12-04 10:55: r1204e4 and r1204e5 judged. HTD-11 is a PRODUCT FINDING and not a wait that was too short: Hostile
  Delight's `DioxideOnEffectActiveTickProcedure` sets air to 2 every tick, so a player under water never drowns;
  hostile_delight.md promises drowning damage within a second. BF-FIX SQ-WGE-14 (count in slices), SQ-W2FP-02 (one regex),
  SQ-WO-09 (runs with SQ-WO-08, whose tree it reads): queued as r1204e6, after r1204f. SQ-EFB-16: third fault, left;
  with earth fill off the pruned village pieces are back (133 saved, 101 with it on), no flooded start found.
- 2026-12-04 11:05: r1204f step 2 (w2_gameplay) crashed the server at 10:58 in SQ-W2E-06: "Ticking player", NullPointerException
  in `PlayerAdvancements`. PRODUCT FINDING, high priority: Felsic Gear's `BowDownToTheRulerAdvancemntProcedure` runs in the
  player tick and awards `felsic_gear:bow_down_to_the_ruler` to a player who carries all four felsic armor pieces; the
  pack drops all advancements at load, so it is null. Any player with a full felsic set crashes the server, and again
  after each login. No guard in pack code. Other mods may award advancements the same way (not scanned). The felsic part
  (AE-06) is now the draft row SQ-W2E-06F; the 21 cut-off rows are queued as r1204f2, after r1204e6.
- 2026-12-04 11:12: r1204e6 judged: SQ-WO-08, SQ-WO-09 and SQ-W2FP-02 PASS (the last 8 food test ids: 82 of 86 pass, 4 fail).
  SQ-WGE-14: all 4 waystone ruins have a waystone (log evidence, PASS for that half), the count rule was wrong and is fixed;
  distance from the center stays an open owner question. r1204f2 (26 rows) started 11:10. A second batch of never-run
  tests (`w3_*.qb`, drive r1204h) is being written.
- 2026-12-04 11:26: r1204h queued after r1204f2: 23 rows (`batches/r1204/w3_data.qb`, `w3_play.qb`) for 145 never-run test
  ids, map `perf/runs/r1204/h_map.csv`. A PASS covers only the recipe or server half of the 44 ids in
  `perf/runs/r1204/h_partial.txt`. Up to 492 server-writable tests remain. Expected FAIL: CR-47 (5 biomes match no rule).
  Doc conflicts the writer found: CR-05, -09, -16, -17, -21, -36, AL-01, -32, -60, -62, FO-57; HTD-13, -16, -17, -25, -29 test
  removed items.
- 2026-12-04 11:28: r1204f2 done 11:23. r1204g1 had started before r1204h was queued: stopped at 1 of 28 steps, chain
  restarted with r1204h first, then r1204g1 (resume). `queue.txt` holds only those two; the older lines are in
  `queue_done_1128.txt` and must not go back, since a new chain would resume the incomplete drives.
- 2026-12-04 11:33: r1204f2 judged: 26 rows, PASS 14, FAIL 3, BATCH-FAULT 9. Corrections by the orchestrator: SQ-W2G-14 (FX-01)
  is BATCH-FAULT and not a product failure, because the perf bot never acknowledges teleports and Forgiving Void skips it
  (same as SQ-CWG-09, TODO misc-gameplay #3). SQ-W2D-02 PASS from its saved log (0 gated arrow recipes among the 880 uses of
  a stick); the check is now its own row SQ-W2D-02S. The 8 repaired rows are queued as r1204f3, before r1204g1.
- 2026-12-04 11:41: r1204h step 2 (w3_play) crashed the server at 11:37 in SQ-W3G-06: IllegalClassLoadError. PRODUCT FINDING, high
  priority: Brewin' and Chewin's `PreventTaggedEffectRemovalMixin` (Creative Brewing) calls a static helper in its own outer
  class, which lies in the mixin package and may not be loaded. Drinking a Farmer's Delight milk bottle with any effect that
  milk cures crashes the server; hot cocoa calls the same helper. `TipsySignRendererMixin` has the same mistake (client:
  looking at a sign while Tipsy enough; by code, not seen). Fix: move the helpers out of the mixin package. No other mixin
  source in `development/` has the pattern. AL-27 is now the draft row SQ-W3G-06M; SQ-W3G-06 to -10 are queued as r1204h2.
- 2026-12-04 11:56: r1204h, r1204f3 and r1204h2 judged. BF-FIX, 13 rows in r1204i, with r1204g1 paused for it and resuming
  after: SQ-W3D-04, -07, -08, -12; SQ-W3G-01, -02, -03 (tobacco block id); SQ-W2E-11, SQ-W2G-01, -13; SQ-W3G-07, -08, -09.
  Product findings: N-05, CR-47, DY-10, DY-12, HTD-31, HTD-12.
- 2026-12-04, write-back: the 1.3.1 planning session adds the TODO rows (plan `plan_1.3.1.md`, source "scratch run r1204") for
  the felsic armor crash, the trader elephant deadlock, "Failed to store chunk", the SQ-WGE-05b crash, SQ-SALT-04, HTD-11,
  HTD-24, SQ-W2E-08, SQ-W2E-10, SQ-WO-20 and SQ-MT-07. It was also asked to add the milk bottle crash (check that the row
  exists before the write-back ends). Do not add them again; log evidence on them
  (`tools/todo.py find "r1204" --plan plan_1.3.1.md`).
- 2026-12-04 04:36: r1203d done at 04:31. Step 20 (WGE) crashed the server at 03:34 in SQ-WGE-05b: "Exception ticking
  world", ConcurrentModificationException in `PersistentEntitySectionManager` while a chunk's entities start ticking; no
  mod named (`perf/runs/r1203d/s19/srv/crash-reports/`). PRODUCT FINDING, cause unproven. SQ-WGE-05b, -09, -11, -14 added
  to r1204e. r1204d (11 reruns) started.
- 2026-12-04 04:45: r1203d steps 19 to 23 judged (PASS 24, FAIL 11, BATCH-FAULT 5, OWNER 2, CRASH 2). SQ-RPI-102,
  SQ-RFX-34a and -34 repaired and added to r1204e (now 18 rows; `perf/runs/r1204/mkplan.py` merges `batches/r1203` rows,
  which `qrerun.py` does not search). With a repair agent: SQ-BOT-07, SQ-MT-03, SQ-EFB-07, SQ-TN-11, -12, SQ-OM-01,
  SQ-RFX-20.
- 2026-12-04 04:57: BF-FIX, all 7 of them, added to r1204e (25 rows). SQ-EFB-07: the judge script missed water one block
  below a raised floor; the swamp hut is fine, so the r1204c FAIL is withdrawn (new `efb_judge.py stilts`). SQ-OM-01 and
  SQ-RFX-20: campfires were out (likely rain), and OM-01 used a bark outside the recipe's tag. SQ-MT-03: MCA replaced
  villagers, It Takes a Pillage replaces golems summoned with NBT. SQ-BOT-07: pots filled by `data merge`. SQ-TN-11, -12:
  larger sample, faster count. SQ-W2FP-07, -08, -12 (r1203e) get `weather clear`.
- 2026-12-04 06:24: r1204d judged. BF-FIX SQ-WO-14: polled for 5 minutes, because the tired roll runs on the tile's own
  random timer (about 24 s) and not on random ticks. BF-FIX SQ-WG30-A03: reject narrowed to `village_plains`. Both queued
  as r1204e2, after r1204e.
  PRODUCT FINDING SQ-SALT-04: salt patches place Vintage's own `salt_block` instead of raw rock salt. Commit f40aa3809
  (2026-11-06, Creative split) deleted `kubejs/data/vintagedelight/worldgen/configured_feature/patch_salt.json`.

### Findings without a run (for the write-back)

1. Crows may duplicate a thrown item (code reading, not reproduced): `CrowSeekShinyGoal.chaseThrown` never checks that the
   item still exists. SQ-HH-439 with a sum over 30 again would be this bug.
2. SQ-BLC-02: `biome_layout_cache.json.gz` has the "updated stats in" note again since the 1.3.0 deploy commit 125934758.
3. Owner question: the 1.3.0 payload deletes `creative_labels-common.toml`, `baby_mobs-common.toml` and
   `more_mooblooms-common.toml` and ships new-named files, so a player's edited values are lost on update. Intended?
4. Test texts older than later rulings or code: SH-31 (diamond shield in lava), MG-42 (9 slices, now 8), MG-41 (mini cantaloupe recipe),
   SH-17 (zombie poison), AE-22 (old effect id).
5. **Possible chunk data loss** (product, cause unproven): 2026-12-03 18:08:09, r1203c step 38 (SQ-EFB-04), `Failed to store chunk
   [-65, -84]` with a `ConcurrentModificationException` in `CompoundTag.write` on an IO-Worker (the chunk's NBT was changed while
   it was written), then `Failed to read chunk [-65, -84]` (`EOFException`), then Chunky stood still at 492 of 1521 chunks with
   the server thread idle. Evidence: `perf/runs/r1203c/s37_res/crash/SQ-EFB-04/` (logs, jstack, region file). Suspect: something
   that hands a live tag to the chunk save (block entity, structure start or capability).
   The same `Failed to store chunk` + `ConcurrentModificationException` is in 7 earlier server logs, the first on 2026-11-21
   (r1120nv s138, s146; r1130w2 s65; r1201d s63, s89; r1203a s47, s50; 8 chunks). No TODO row yet: add one, high priority.
   Second hang of this run: 2026-12-03 21:26:54, r1204b step 8 (SQ-EFB-07), chunk [116, -124], same two log lines, then Chunky stood
   still. Evidence: `perf/runs/r1204b/s07_res/crash/SQ-EFB-07/`. About one hang per EFB terrain run in this run.

## 4. Verdicts

### r1203c steps 34-38

Result dirs `perf/runs/r1203c/s33_res` to `s37_res` (7 rows). Judged by the scratch judge, 2026-12-03.

| ID | Result | Evidence |
|---|---|---|
| SQ-CM-09 | PASS | `delightful:cantaloupe` n=43, all 43 on sand, `skipped_columns=0` (no melon on air); the reg line names `delightful:cantaloupe` as the Mini Cantaloupe block; the earlier `$` anchor fault is fixed |
| SQ-FGD-15c | HARNESS | the mushroom fields half and the summoned and egg halves pass (MF 30 mooshrooms, 7 brown = 23 %, inky 25, morel 10; summoned all red); dark forest: 0 mooshrooms in 30 rounds of 1200 ticks (the round counted 47 to 99 other entities) so the 50 % brown share cannot be read; mangrove swamp: 0 Fungi cows. Cause not proven (batch spot, or no dark forest mooshroom spawns, rule `mooshroom_dark_forests` in `mob_spawns.json`); not simple by run default 11, no fix. Suspect, if a typed census in the row shows 0 mooshrooms again: `mooshrooms_spawnable_on` ground tag or the spawn rule |
| SQ-MG-18 | PASS | 31 checks passed (gorillas under jungle leaves) |
| SQ-WCD-04 | PASS | `block_census.py` of the radius-400 world: `farmersdelight:wild_cabbages` 2 in 1 chunk (chunk 124 103, y 146) |
| SQ-EFB-02 (air) | PASS | 10 checks passed; `over6 0` on every piece kind with `--level` |
| SQ-EFB-03 (air, mounds) | OWNER | all checks pass (`over6 0`, `gone`: 0 contradictions, mound-cancelled starts have no probe line); the side look at two kept mound starts is a client look |
| SQ-EFB-04 (air, earthless pieces) | INCONCLUSIVE | was CRASH: the server hung at 18:08 (finding 5: chunk store `ConcurrentModificationException`, Chunky stalled) and the orchestrator killed it; no product verdict; rerun is in r1204b |

Counts (7 rows): PASS 4, HARNESS 1, OWNER 1, INCONCLUSIVE 1; FAIL 0, BATCH-FAULT 0. No batch fix this pass, `rerun_c.txt` not created.

### r1204a

Result dirs `perf/runs/r1204a/s00_res` to `s08_res` (15 rows, reruns of the r1203 fixes). Judged by the scratch judge, 2026-12-03.

| ID | Result | Evidence |
|---|---|---|
| SQ-VTD8-02 (new, I2) | PASS | (b) merged inventories unchanged (4 cloves + 1 honey; 2 + 2 cloves + 1 honey), nothing in slot 7; (c) slot 7 = 3 fermented garlic honey, slot 9 = 64 glass bottles, `verb=items` radius 3 reads glass_bottle:3 on the jar |
| SQ-POT-04v | PASS | `potted_gossypium` and `potted_hemp` hold the plant; breaks drop flower_pot + gossypium and seed + flower_pot (no item loss); the explosion half is not automated |
| SQ-CORN-07 | PASS | farmer L1 corn trades and L2 expects passed (80 rolls); wanderer lines hold `corn_delight:corn` (1) and `corn_delight:popcorn_box` (2) |
| SQ-FDB-07 | BATCH-FAULT | 64 seeds, rich-on wheat 14, mulch-on 0 again: the secondary-poi sensor scans 4 blocks (2 vertically) around the farmer and the mulch patch (z-26..-22) lay 5 blocks beyond the Rich Soil patch (z-16..-12), out of reach; mulch moved to z-23..-19; rerun queued |
| SQ-HOP-06 | INCONCLUSIVE | hops 0 chunks, carrots 8 of 512 (r1203: 4 and 3); crops_by_biome.md expects about 5.3 hops chunks before trunk-search failures; zero here with the feature placed in r1203 is not provable as a product fault from the log; not fixed. Suspect `wild_hops.json` / `TrunkVineFeature` if it stays 0 |
| SQ-META31-02 | LOOK | all four locates answered (cloud_cluster, balloon_fleet, cloud_balloons, sky_village_islands); counts and heights are a client look |
| SQ-META31-03 | LOOK | witch_cart_caravan, pillager_caravan, trader_caravan located; hut and way sign are a client look |
| SQ-META31-06 | LOOK | meteor_shower and struck_monument located; craters and sky stone sphere are a client look |
| SQ-SB-04 | BATCH-FAULT | locate positioned 2500 east returned the same forest tower [-375, 44] (the siege meta anchor; 152 + 12 `meta_tower_siege` lines); lone tower now the vanilla pillager outpost (same pool); rerun queued |
| SQ-SB-06 | LOOK | checks pass (evoker natspawn n=1 at the birch tower); the mansion evoker half is a client check |
| SQ-SB-07 | BATCH-FAULT | 12 located ships (9 distinct), all `no box`: one layout in four is the pillager pirate ship (7.5 % chance of none in 9); six more origins; rerun queued; none again = product finding (`requires_piece` ids match the jar) |
| SQ-SB-08 | BATCH-FAULT | the wagon is a part of `meta/witch_cart_caravan` (36 `witch_huts_full ... part eugene:witch_wagon -> witch 1` lines), the expect named only the coven; regex takes both; rerun queued |
| SQ-VH-07 | PASS | 6 checks passed |
| SQ-MOB-N6 | BATCH-FAULT | grove list allay 3 (1-2), 1 allay in the grove, `allay_temples` box answered; outposts POA and POB were the same outpost [3632, -784], so 0 allays at 2 distinct outposts; origins widened to 5; rerun queued |
| SQ-MDL-04 | PASS | 33 checks passed |

Counts (15 rows): PASS 5, BATCH-FAULT 5, INCONCLUSIVE 1, LOOK 4 (SQ-META31-02, -03, -06, SQ-SB-06: client halves); FAIL 0.

BF-FIX SQ-FDB-07: mulch patch out of the secondary-poi sensor range -> mulch z-26..-22 to z-23..-19 (`RD.qb`); lint clean; `rerun_c.txt`.
BF-FIX SQ-SB-04: locate returned the meta anchor again -> lone tower is `minecraft:pillager_outpost`, expect accepts both ids (`SB.qb`); `rerun_c.txt`.
BF-FIX SQ-SB-07: no pillager ship in 9 -> six more origins +-9000 (`SB.qb`); `rerun_c.txt`.
BF-FIX SQ-SB-08: wagon expect names `meta/witch_(coven|cart_caravan)` (`SB.qb`); `rerun_c.txt`.
BF-FIX SQ-MOB-N6: duplicate outpost origin -> POB 6000 0, two more origins, five outposts (`WGE.qb`); `rerun_c.txt`.

### r1204b

Result dirs `perf/runs/r1204b/s00_res` to `s06_res` and the finished rows of `s07_res` (14 rows; SQ-EFB-07 still running, not judged). Judged by the scratch judge, 2026-12-03.

| ID | Result | Evidence |
|---|---|---|
| SQ-FCK-20 | BATCH-FAULT | stopped row `block_ticks=0`, growing row 8 (expected 7): the rice tick grew panicles at y -59 and the same scan ticked them (`changed=2`); box of the growing row cut to y -60; rerun queued |
| SQ-HH-439 | PASS | 30 diamonds thrown, 18 in the bot's inventory, 0 on the floor, 12 carried by crows (tally carrying=12): sum 30, no duplication (finding 1 not reproduced) |
| SQ-LOOT-03 | PASS | 5 checks passed |
| SQ-UPG-01 | PASS | 6 checks passed |
| SQ-UPG-02 | PASS | no unresolved remap; chest, ground items, Curios and offhand read back under `creativeequipment:` / `creativemagic:`; `creativemagic:dark_fire`; the only `creativeengineering:` id left is Engineering's weathered cardboard box |
| SQ-UPG-06 | PASS | three notes keep text, color and special; label keeps its diamond; `noteLength 20`, `textDistance 10` carried, old files 0 (the payload question, finding 3, does not show: the fixed prep keeps the edited configs) |
| SQ-UPG-09 | PASS | 3 checks passed |
| SQ-UPG-11 | PASS | 3 checks passed |
| SQ-UPG-14 | PASS | fixture built, 0 `[cdnsfix] MISSING` lines; 24 holders, 26 moved block ids, 599 ids under `creativeengineering` |
| SQ-UPG-15 | PASS | compare differs only by the documented canned hamimelon -> cantaloupe merge; caps under `creativedelight`; 63 `creativeengineering` strings stay in the scan (not enumerable from the logs; the row allows undecoded stacks) |
| SQ-RD-26 | BATCH-FAULT | jungle box: by-biome line holds 19 plants, all `terralith:savanna_badlands`, none jungle; the chunk-surface line (`minecraft:jungle=1/21`, center column of one chunk) failed the shell; pass is the by-biome line again; rerun queued |
| SQ-EFB-04 (air, earthless pieces) | BATCH-FAULT | `over6 0` passes; `gone --id camp\|ruin` checked 0 lines (no camp or ruin air-cancel in the world, `efb_judge.py gone` exits 1 on 0 checked), contradictions 0; fix needs an `EFB.qb` edit (not allowed this pass); the side look at a camp and a ruin is a client look |
| SQ-EFB-05 (water, lakes) | PASS | `over6`, deepwater, basewater 0; gone: 5 CANCELLED, contradictions 0; kept over 60:40: 0. Recorded: the awk line reads "kept 50:50 to 60:40: 526", but those are all 0 water / 0 ground lines (0 >= 0); with ground above 0 the count is 0 |
| SQ-EFB-06 (water, coast) | PASS | 11 checks passed |

Counts (14 rows): PASS 11, BATCH-FAULT 3 (SQ-FCK-20, SQ-RD-26, SQ-EFB-04), LOOK 1 (SQ-EFB-04 side look; the row is also BATCH-FAULT); FAIL 0. SQ-EFB-07 not judged.

BF-FIX SQ-FCK-20: growing row `block_ticks=8` (7 crops plus the panicles the rice grew in the same scan) -> randomtick box of the growing row y -60 only (`FCK.qb`); lint clean; `rerun_c.txt`.
BF-FIX SQ-RD-26: surface-biome line counted a jungle-center chunk with savanna plants -> pass is the by-biome line (`RD.qb`); lint clean (one warning: the jungle locate point is forceloaded at run time); `rerun_c.txt`.
Unfixed SQ-EFB-04: `EFB.qb` last shell should accept 0 checked lines, for example write the output to a file and `grep -q '^contradictions: 0'`. SQ-EFB-05's awk should skip 0/0 lines (`$2 > 0`).

### r1204c

Result dirs `perf/runs/r1204c/s00_res` to `s08_res` (15 rows, reruns of the r1204a and r1204b fixes). Judged by the scratch judge, 2026-12-04. No `Failed to store chunk` or `Failed to read chunk` line in any step's `latest.log` or `debug.log` (steps 1 to 9, including SQ-EFB-04 and -07).

| ID | Result | Evidence |
|---|---|---|
| SQ-FCK-20 | PASS | first randomtick line `block_ticks=0` (stopped row), second `block_ticks=7` (growing row); 35 rules on 33 blocks, no skipped line |
| SQ-FDB-07 | BATCH-FAULT | second fault after one fix: mulch moved to z-23..-19, rich-on wheat 18, mulch-on wheat 0 again (list empty: 0); the farmer's job-site memory is the composter only; cause not proven (farmer may not reach the mulch patch within 120 s plus a 600-tick warp, or `VillagersTargetFarmlandMixin` does not take a non-FarmBlock mulch); not simple, left. The `zcount` line is no command ("Incorrect argument") |
| SQ-SB-04 | PASS | `meta_tower_siege` box at the tower and the siege weapons part of `creativeworldgen:meta/pillager_tower_siege`; natspawn pillager 441, evoker 1 |
| SQ-SB-07 | PASS | `unwrecked_pillager_ships` box (pillager 3, vindicator 1, evoker 1) at the ship near [-2832, 10240]; every other located ship site `no box`; so `requires_piece` works |
| SQ-SB-08 | PASS | 15 checks passed |
| SQ-MOB-N6 | BATCH-FAULT | second fault after one fix: the five outpost locates still repeat (3632 -784 three times, -1408 -3920 twice): 2 distinct outposts, 0 allays at both; grove list allay 3 (1-2), 1 allay in the grove, `allay_temples` box answered; not simple, left |
| SQ-SALT-01 | BATCH-FAULT | `kjsexpect` reads `logs/kubejs/server.log`, but the `[itemMerges]` lines are KubeJS Startup lines (`startup.log` and `latest.log`; the three lines exist); the other 14 checks passed; fixed |
| SQ-SALT-02 | PASS | 5 checks passed |
| SQ-SALT-04 | BATCH-FAULT | 10 of 10 `place feature` calls printed "Failed to place feature" (counts 0); the placed feature has `rarity_filter` chance 10, so 10 tries give none 35 % of the time; repeat 10 -> 40; fixed |
| SQ-SALT-05 | PASS | 3 checks passed |
| SQ-SALT-07 | PASS | 2 checks passed |
| SQ-FGD-15c | PASS | dark forest 16 red, 18 brown (53 % brown), inky 8, morel 12 (rules: mooshroom 8, inky 2, morel 2); mushroom fields 21 red, 5 brown, inky 16, morel 25; mangrove swamp morel 30, no mooshroom |
| SQ-EFB-04 (air, earthless pieces) | OWNER | checks pass (kept pieces `over6 0`, 14 excepted; gone: 0 contradictions); the camp and ruin side look is a client look |
| SQ-EFB-07 (water kept on purpose) | FAIL | `swamp_hut` chunk [114, -90]: over6 21, gap 8, water-below 0, base water 0, no earth-fill line (floating, no water under it); `aquacultures_common` chunk [3, -96]: base water 0, water-below 1, foreign coarse_dirt and dirt, 106 earth kept; no witch hut or mangrove tower in the square; side look is a client look. Suspect `earth_fill.js` `wet_ok` huts and the template water trim |
| SQ-RD-26 | PASS | 15 checks passed |

Counts (15 rows): PASS 9 (SQ-FCK-20, SQ-SB-04, -07, -08, SQ-FGD-15c, SQ-RD-26, SQ-SALT-02, -05, -07), BATCH-FAULT 4 (SQ-FDB-07, SQ-MOB-N6, SQ-SALT-01, -04), FAIL 1 (SQ-EFB-07), OWNER 1 (SQ-EFB-04).

BF-FIX SQ-SALT-01: `kjsexpect` read the wrong log -> `bootexpect` and `bootreject` (`SALT.qb`); lint clean; rerun queued.
BF-FIX SQ-SALT-04: 10 tries against a 1-in-10 rarity filter -> 40 tries (`SALT.qb`); lint clean; rerun queued.

### r1203d (steps 1 to 18)

Result dirs `perf/runs/r1203d/s00_res` to `s17_res` (58 rows; SQ-WG30-A03 of step 18 is not judged, it is in `perf/runs/r1204/rerun_e.txt`). Judged by the scratch judge, 2026-12-04. `Failed to store chunk` (ConcurrentModificationException in `CompoundTag.write`, IO-Worker, chunk [130, -176], 01:39:54) in step 18 (`s17`) only; no `Failed to read chunk` in any step; the rows of step 18 are not affected.

| ID | Result | Evidence |
|---|---|---|
| SQ-MND-18 | PASS | both execute lines Test passed, count 1 |
| SQ-FF-23 | PASS | the three incomplete muffin and cupcake items exist (SequencedAssemblyItem) |
| SQ-SALT-01 | BATCH-FAULT | `kjsexpect` read the wrong log (the `[itemMerges]` lines are Startup lines); fixed as BF-FIX SQ-SALT-01 in r1204c, this step ran before it; rerun in r1204c |
| SQ-LGM-07 | FAIL | full omurice block drops block and bowl (2 stacks), row wants 1; known (TODO mod-updates #1, r1126q) |
| SQ-ROLL-11 | FAIL | golden roll eaten at full hunger (`useair` CONSUME, using=true); 5 / 10 / 20 hunger values pass. `roll_delight.md` ROLL-25 (not eaten at full hunger) and `golden_food.md` (always edible from its input) disagree: owner question |
| SQ-HH-1232 | PASS | 2 checks passed |
| SQ-HH-1273 | FAIL | expected FAIL, bug reported: young hemp (`growth=bottom0`) drops straw 152 (`PitchforkStraw.isMature` has no `age`) |
| SQ-HH-1563 | BATCH-FAULT | 4 x `That position is not loaded` (504 -60 530 never forceloaded); fixed (forceload plus sleep in `HH.qb`), lint clean |
| SQ-HH-227 | FAIL | count 2 after the 600-tick warp, no calf (trough use PASS); failed in r1121, r1124 too |
| SQ-HH-262 | FAIL | tank empty (0 of 8000), stomp from a 3-block drop; known PEAK sampling (`entityInside` y below 0.75) |
| SQ-FCB-01 | PASS | rdetail inputs as written (taco onion or roasted pepper, stuffing baked or sweet potato, vinegar 3 apple mash plus a mushroom, Caesar); removed items are only listed as inputs |
| SQ-VTD8-03 | FAIL | jar (c) makes one batch of 5 pickles in 3600 ticks (slots 3 to 2 each), 15 wanted; same as r1121, product finding |
| SQ-CS2-02 | BATCH-FAULT | stale 1.1.06 migration row (owner superseded 2026-11-18): now 40 swap lists, 5 namespace moves; needs a rewrite or `@superseded` |
| SQ-CS2-03 | BATCH-FAULT | same stale row; H1 to H3 captures come from the superseded CS2-01 boot |
| SQ-PS15-01 | PASS | click: ice -> water, packed ice -> ice, snow 1 and 3 -> air, dust 4 -> 3, no layer; unchanged after the ticks |
| SQ-PS15-03 | BATCH-FAULT | config stayed at `SaltLayerVanishChance` 0.05 (no 1.0 config or restart in the row); L1 20 of 20 melted with 20 dust drops, L2 20 salt blocks kept, L3 19 layers left (default rate); needs a restart step, not simple |
| SQ-PS15-14 | FAIL | finished board waits on the belt at 9.75; a loose wire_connector took the end depot; known (Power Grid port owner, `ArmInteractionPointMixin` belt fallback) |
| SQ-WO-01, -03 to -07, -10 to -13, -15 to -17, -19, -21 to -25, -27, -29, -31, -32, -37 | PASS | checks passed (24 rows) |
| SQ-WO-02 | PASS | one record, trust 50 for G, none for H |
| SQ-WO-08 | PASS | angry at 23846, `angry_until` 24405 = click 23805 + 600 |
| SQ-WO-09 | PASS | `sleep_until` 36702 = 24687 + 12000 + 15, same after `time add`; final state none |
| SQ-WO-14 | FAIL | state none at the first read (42680), `sleep_until` 42811 set about 31 ticks later (sleep began after the read); passed in r1202; timing race, cause not proven |
| SQ-WO-18 | BATCH-FAULT | 5 s anger timer was over at the second click (3 commands at 2 s), trust read 55; fixed (pace 0.2, noon, own forceload and bot), lint clean |
| SQ-WO-20 | FAIL | second hit 1.2 s after the first: state angry at 44 ticks from the first hit (restart would hold blowing to 58); `wise_oak.md` says a hit during the blow restarts the 34 ticks; first run of the row |
| SQ-WO-26 | PASS | none at trust 65, spruce sapling at 70, red blossom sapling at 100 |
| SQ-WO-28 | PASS | three none lines, last line one gift (`lychee_sapling:1`) |
| SQ-WO-30 | PASS | Item NBT relationship trust 80, no timer keys |
| SQ-WO-34 | BATCH-FAULT | reload line seen, inotify 65 of 512, gift `oak_sapling:3` (boot-4 prep `saplingCount 3`); regex wanted `:1`; fixed, lint clean |
| SQ-CWG-09 | BATCH-FAULT | perf bot never acks teleports so Forgiving Void skips it (fell to y -522); known, TODO misc-gameplay #3; witch wears copper diving gear, pillager died of the fall |
| SQ-DNR-E-02 | FAIL | `end_house` locate timed out after 120 s (4321 misses); known; the place half passed |
| SQ-HH-307 | FAIL | mums sum 3 (red, pink, light blue) against 8; known (largecontent/mod-additions #71) |
| SQ-VH-06c | FAIL | flesh outside the Heap: crimson_forest flesh 257, porous 4; warped_forest flesh 3168, porous 67 (interior flesh 339); nether_wastes, soul_sand_valley, basalt_deltas flesh 0, quartz and gold ore above 0 |
| SQ-FTH-34b | PASS | 5 checks passed |
| SQ-GFB-02 | FAIL | falling_block 96 (61 sand, 35 gravel) against near 0; gravel 35 against under 21; same as r1203 |
| SQ-WG30-A01 | BATCH-FAULT | `village` regex also matched mod houses `villager_fish_shop` and `oldvillagerstatue` (limit 24, cancelled); the 26 village-type lines are all kept, 0 cancelled; regex narrowed (`WG30.qb`), lint clean |

Counts (58 rows): PASS 36, FAIL 13, BATCH-FAULT 9.

BF-FIX SQ-HH-1563: position not loaded -> `forceload add 500 526 508 534` plus sleep (`HH.qb`); lint clean; rerun open.
BF-FIX SQ-WO-18: 5 s anger over at the second click -> `pace 0.2`, noon, own forceload and bot G, `pace 2` after (`WO.qb`); lint clean; rerun open.
BF-FIX SQ-WO-34: expect `oak_sapling:1` -> `:3` (prep `saplingCount 3`) (`WO.qb`); lint clean; rerun open.
BF-FIX SQ-WG30-A01: reject and expect narrowed to village-type ids (`WG30.qb`); lint clean; rerun open.

### r1203d (steps 19 to 23)

Step 19 (EFB.qb) ended in a deadlock in SQ-EFB-09 and step 20 (WGE.qb) in a server crash in SQ-WGE-05b: those rows are not judged (CRASH), they and the unfinished rows are in `perf/runs/r1204/rerun_e.txt`. No `Failed to store chunk` or `Failed to read chunk` line in any of the five step logs.

| ID | Result | Evidence |
|---|---|---|
| SQ-EFB-01 | PASS | verb ran, starts listed (cabins, mineshaft); no failed check |
| SQ-EFB-02 (air) | PASS | 10 checks passed |
| SQ-EFB-03 (air, mounds) | OWNER | side view of kept mound starts needs a client or spectator bot |
| SQ-EFB-04 (air, earthless pieces) | OWNER | side view needed; text half: camp and ruin over6 0, 9 CANCELLED, 0 contradictions |
| SQ-EFB-05 (water, lakes) | PASS | recorded: kept over 60:40 0; kept 50:50 to 60:40 0 |
| SQ-EFB-06 (water, coast) | PASS | 11 checks passed |
| SQ-EFB-07 (water kept on purpose) | BATCH-FAULT | one dry swamp hut (over6 21, water below 0), no mangrove tower in the squares: `--need waterbelow` has no sample; not simple |
| SQ-EFB-08 (earth, desert) | FAIL | grass on sand: `grass n=56 on=...sand:15`; foreign gravel under `pillager_outpost_oriental` chunk -56 -90 |
| SQ-EFB-09 | CRASH | deadlock (not judged), rerun |
| SQ-WGE-01b (A1) | FAIL | nearest shadowlands 2447, 1565, 32, 1357 blocks: two above the 1500 limit; End share look has no verb |
| SQ-WGE-04b (A4) | FAIL | census 5 and 4 false negatives (prediction bug, `falseNegativeAt`) |
| SQ-WGE-05b (A5) | CRASH | server crash, `ConcurrentModificationException` in `PersistentEntitySectionManager` (not judged), rerun |
| SQ-BOT-07 | BATCH-FAULT | GrowthTime -1 in every pot incl. the Overworld wheat control: `cdevtest use` filled nothing (Botany Pots opens its GUI); refill as SQ-BOT-03 (`pbot hold`/`use`, a bot per dimension); not simple |
| SQ-MT-03 | BATCH-FAULT | MCA replaced the summoned villagers: no golem at control bell 2, no cooldown file; needs MCA conversion off in a section prep; not simple |
| SQ-MT-07 | FAIL | all three boats stop at x 3003.15 (moved 0.65): no lane difference, no slide |
| SQ-OM-01 | FAIL | keg beside a lit campfire: no Pale Jane, FluidTank still rice_wine after 5000 ticks |
| SQ-PS15B-24 | FAIL | `snowMobClimb = false`, reloaded: the cow still ends at x 3245.74, y -59 (out of the trench) |
| SQ-RFX-20 | FAIL | jerky keg beside a lit campfire FermentTime 0 (ice keg 366 ok); same symptom as SQ-OM-01 |
| SQ-RPI-102 | BATCH-FAULT | tamed wolf is healed to 20 on load, `Health:8f` check never matched; `20f` now; lint clean |
| SQ-TN-11 | FAIL | zombie look "Test failed": no zombie hit, no shrapnel damage line |
| SQ-TN-12 | FAIL | no shrapnel seen in any of three counts (all "Test failed") |
| SQ-SRM-07 | FAIL | snow within 3 of magma: 36 columns (whole platform 610) |
| SQ-SRM-13 | FAIL | rain: `minecraft:snow` n=0 (thunder: falling snow seen) |
| SQ-RFX-34 | BATCH-FAULT | boot-2 modset switch deleted the boot-1 configs (as SQ-UPG-06): carry reads defaults; prep now saves and restores; lint clean |
| SQ-DEP-09b | PASS | no `upgrade_aquatic` ERROR line |
| SQ-RPI-99 | PASS | highest 0.00 then 7.42 |
| SQ-RPI-103 | PASS | y -56.01 standing, -59.0 sneaking |
| SQ-SRM-14 | PASS | 7 53%, 6 34%, 5 13% (n 201) |
| SQ-LOOT-08 | PASS | 34 corpses in 1024 chunks, all y 16 or below |
| SQ-LOOT-11 | PASS | 34 corpses: sword or pickaxe 20, offhand 6, none empty |
| (other PASS rows) | PASS | AR-19, SQ-AV-02/-03/-04, SQ-FO-18, SQ-LOOT-05, SQ-PS15B-17, SQ-RFX-17, SQ-RPI-100/-101, SQ-SRM-06/-15, YMB-10, SQ-RFX-34a |

BF-FIX SQ-RPI-102: wolf Health 8f -> 20f (summon and check, both rounds) (`w1_gameplay.qb`); lint clean; rerun open.
BF-FIX SQ-RFX-34: boot-2 modset switch deleted the configs -> `config_b1` saved before it, `creativedelight-common.toml` and `enders_additions-common.toml` copied back after (`w1_upgrade.qb`); lint clean; rerun open with SQ-RFX-34a (same step).

### r1204d

Result dirs `perf/runs/r1204d/s00_res` to `s07_res` (11 rerun rows; the WO.qb step also ran 34 rows of its section). Judged by the scratch judge, 2026-12-04. The 23 other WO rows keep their r1203d verdicts (SQ-WO-02, -08, -09, -26, -28, -30 were LOOKs, now PASS as before; the gift ids of SQ-WO-26 and -28 differ from r1203d, the row only wants a none line first and one gift last).

| ID | Result | Evidence |
|---|---|---|
| SQ-SALT-01 | PASS | 15 checks passed (`bootexpect` reads the whole log) |
| SQ-SALT-04 | FAIL | the feature now places (17 of 40 tries) but the placed `patch_salt` is Vintage's own: `vintagedelight:salt` 0, `vintagedelight:salt_block` 17 (stone 10, on salt_block 5, coal ore 2), raw rock salt 4 (natural). `item_merges.md` and `gen_soil_compat.py` `STATE_SWAPS` say raw rock salt under the layers; no `kubejs/data` override of `patch_salt` exists (r1028 PASS had it). Product finding |
| SQ-FDB-07 | PASS | mulch-on wheat 11 on mulch, rich-on wheat 18 on Rich Soil Farmland, empty list wheat 0; both farmers had a job site |
| SQ-MOB-N6 | PASS | 8 `Generated structure` lines; allays at 5 of 10 outposts (3, 9, 3, 3, 3; the 2 natural ones 0), 3 needed; grove list allay 3 (1-2), 1 allay; `allay_temples` box answered |
| SQ-HH-1563 | FAIL | both lines Test failed (position loaded now, Mid Summer, noon, 15 s at tick speed 3000); known product bug (`hearth-and-harvest #7`); passed in r1120nv, failed in r1126q2a and r1128q |
| SQ-WO-14 | FAIL | state none at 42755 and 42995, `sleep_until` absent after the same 12 talks (r1203d: set 131 ticks after the first read); cause not proven (tree 160 blocks from the bots at simulation distance 4, sleep may need a random tick) |
| SQ-WO-18 | PASS | 4 checks passed (BF-FIX held) |
| SQ-WO-20 | FAIL | second punch 1.2 s after the first (state blowing both times), angry at 44 ticks from the first hit, as r1203d; `wise_oak.md` 2.6 says a hit during the blow restarts the 34 ticks. Product or docs finding |
| SQ-WO-34 | PASS | reload line 1, inotify 66 of 512, gift `oak_sapling:3` |
| SQ-PS15-03 | PASS | config 1.0 live after boot 2 (the two in-row restarts, boot lines did not trip `reject`): L1 layers 0, water 20; L2 Salt Block 20 kept; L3 layers 0; default 0.05 restored for boot 3 |
| SQ-WG30-A01 | PASS | every village-type line `-> kept`, none CANCELLED or too wet |
| SQ-WG30-A03 | BATCH-FAULT | `reject` matched `village_savanna` [184, -128] CANCELLED (84 over water, limit 24): only village_plains is set to -1; `village_plains` lines limit -1, kept; reject narrowed to plains; rerun queued (`perf/runs/r1204/rerun_g.txt`) |

Counts (12 rows with WO changes): PASS 7 (SQ-SALT-01, SQ-FDB-07, SQ-MOB-N6, SQ-WO-18, SQ-WO-34, SQ-PS15-03, SQ-WG30-A01), FAIL 4 (SQ-SALT-04, SQ-HH-1563, SQ-WO-14, SQ-WO-20), BATCH-FAULT 1 (SQ-WG30-A03).

BF-FIX SQ-WG30-A03: reject regex took the unexempted village_savanna -> `village_plains` only (`WG30.qb`); lint clean; rerun queued (`rerun_g.txt`).

### r1204e

Result dirs `perf/runs/r1204e/s00_res` to `s04_res` (5 steps). Judged by the scratch judge, 2026-12-04. SQ-EFB-10 (server deadlock, finding above) and SQ-WGE-05b (server crash, reproducible) are not judged; the rows after them are queued again. No `Failed to store chunk` or `Failed to read chunk` line in any step log. OWNER = every text check passes, the side or below-sea-level look is a client look.

| ID | Result | Evidence |
|---|---|---|
| SQ-EFB-10 (earth, the beard band) | OWNER | plains box: dirt 848 (on dirt 549); desert box: sand 148 on sandstone 138, sandstone 64094, grass block 0; edge look from below sea level is a client look. (The step-1 run; the step-2 run of the same row deadlocked, not judged.) |
| SQ-EFB-11 (log vs world) | PASS | 7 pairs, 0 flagged (logged water/air 0/0, one 0/6; probe 0/0) |
| SQ-EFB-12 (canceled really gone) | PASS | 9 checks passed |
| SQ-EFB-13 (pruned pieces gone) | OWNER | was BATCH-FAULT: `efb_judge.py gone` did not know meta structures (fixed). Run again on the saved world: 0 contradictions, `fortified_desert_village` chunk -21 -112 is a part of `meta/fortified_camps` with 78 pieces (85 - 7). The dead-street-end look is a client look. The verdict file keeps BATCH-FAULT (`qrun.py judge` cannot lift it) |
| SQ-EFB-14 (undead castle, new air limit) | OWNER | castle [306, 277] kept: air_max 5, over6 0 (limit 800), vslog 0 flagged (ST-240 record); side look is a client look |
| SQ-EFB-15 (meta parts) | PASS | `village_towers` [179, -115] dropped 1 of 3 parts; box under: deepwater 0, basewater 0, over6 0 |
| SQ-EFB-18 (water reach, config) | PASS | 3 checks passed |
| SQ-EFB-20 (sand base, tags) | PASS | 4 checks passed |
| SQ-EFB-01 | PASS | 6 starts probed (underground kinds, so the verb ran), line format ok |
| SQ-EFB-02 (air) | PASS | 10 checks passed |
| SQ-EFB-03 (air, mounds) | OWNER | text checks pass; side look at two mound starts is a client look |
| SQ-EFB-04 (air, earthless pieces) | OWNER | text checks pass; side look at a camp and a ruin is a client look |
| SQ-EFB-05 (water, lakes) | PASS | recorded: kept 50:50 to 60:40 = 0, kept over 60:40 = 0; gone 5 CANCELLED, 0 contradictions |
| SQ-EFB-06 (water, coast) | PASS | 11 checks passed |
| SQ-EFB-07 (water kept on purpose) | PASS | `stilts`: swamp hut floor 44, over water 40 (max 4 deep), ring in water 52 of 52; witch hut double over water 22; 2 pieces, 0 filled. No mangrove tower line: the tower half is untested; pond fullness and rim are a client look |
| SQ-EFB-08 (earth, desert) | FAIL | grass n=61 with 17 on sand (and 12 coarse dirt, 11 moss, 18 grass block), as in r1203; foreign gravel under `towns_and_towers:exclusives/pillager_outpost_oriental` [-56, -90]; `village_temple` base water 4. Also `meta/sunken_ruin_cluster` is not in the `--except` list (batch, secondary). Suspect `GroundMatch` |
| SQ-EFB-09 (earth, other grounds) | INCONCLUSIVE | was BATCH-FAULT: no biome filter (fixed, `under --biome`). Run again on the saved world: snowy plains 1 surface start, `foreign: none`; `minecraft:badlands` no start in the square; volcanic peaks 1 start (`meta/ruin_cluster` chunk 3 -110), exit 1 on foreign gravel: grass and dirt were swapped for basalt, 17 gravel of the `ancient_ruin_1` template stayed (gravel is not in `ground_match/grass`). FAIL if gravel should be swapped. Needs that ruling and a badlands sample |
| SQ-BOT-07, SQ-MT-03, SQ-OM-01, SQ-RFX-20, SQ-RPI-102, SQ-TN-11, SQ-TN-12 | PASS | 9, 21, 6, 6, 6, 5, 3 checks passed; SQ-TN-11 `TN11 zombie hit` seen (24 zombies), the repairs hold |
| SQ-RFX-34, SQ-RFX-34a | PASS | 8 and 5 checks passed |

Counts (26 rows judged): PASS 19, OWNER 5 (SQ-EFB-10, -14, -03, -04, -13), FAIL 1 (SQ-EFB-08), INCONCLUSIVE 1 (SQ-EFB-09). SQ-EFB-13 and -09 were BATCH-FAULT until `efb_judge.py` was repaired (2026-12-04).

### r1204e2 and r1204e3

Result dirs `perf/runs/r1204e2/s00_res`, `s02_res`, `s03_res` and `perf/runs/r1204e3/s00_res`. Judged by the scratch judge, 2026-12-04. Of the other WO rows of boots 1 and 2 only SQ-WO-09 changed against r1204d. No tracked file was written by these rows (the shell lines run in the scratch server folder; no generator ran from the instance root).

| ID | Result | Evidence |
|---|---|---|
| SQ-WO-14 | PASS | first `state=sleeping` read at game 42849, `sleep_until` 42926 (77 ahead); `none` again 4.9 s later (game 42946); 200 reads over 5 minutes |
| SQ-WO-02, SQ-WO-08 | PASS | one record trust 50 for G, none for H; angry at 23917, `angry_until` 24477 = click about 23877 + 600 |
| SQ-WO-09 | FAIL | was PASS in r1204d: `sleep_until` 36771 = 24771 + 12000, same after `time add`; after `zwo skip 12000` (game 37060) the state still `sleeping` at 37160 (r1204d: `none` at 37080). Cause not proven (wake needs day and expired timers, wise_oak.md 4.1; nothing in the row log shows night or weather) |
| SQ-WG30-A03 | PASS | `village_plains` limit -1 kept; 23 `ancient_ruins` lines limit 0, all kept, none with water or air (cancel path unexercised, as in r1030); the narrowed reject held |
| SQ-EFB-21 (sand base, counted) | FAIL | verdict file says HARNESS (shell exit 1 only). The final judge `--fail over6` flags `towns_and_towers:village_badlands` [-227, 263]: recount over6 5 (live 65), gap 7, foreign clay and rooted dirt; the log line is kept at 212 over air under the huge limit 320 (the open ruling of r1103 item 3). Earth counts pass (4475; badlands pueblo pruned 32 of 311 pieces), temple water-below max 1. The village stands in `terralith:bryce_canyon`, so it does not answer the open `minecraft:badlands` half of SQ-EFB-09 (`--biome minecraft:badlands`: 0 of 114 starts) |
| SQ-EFB-16 (switch off) | BATCH-FAULT | second fault after the r1203 BF-FIX: `earthFill = false`, river square [-352, -288] has 140 starts, all but 3 underground or ocean kinds the `--except` list drops; both `--need` calls exit 1 (no `over6`, no `base water`). Needs a coast or wider square with surface starts; coordinates unknown, left |
| SQ-WGE-09 (A7) | PASS | four Overworld locates `Could not find` first, then Nether city [-576, -528], dungeon [-384, 32], rare ruin [-208, 4352], start ruin [-176, 320]; ruin_cluster found |
| SQ-WGE-11 (C4, C5) | BATCH-FAULT | the census holds slots and built per structure (metas and anchors 64 slots each, built 0 to 2), no meta shares; open since r1103, needs a meta-start count probe (not simple) |
| SQ-WGE-14 (A6) | BATCH-FAULT | all four counts n=0: the count box was 16 blocks around the locate point, the waystone pieces sit 16 to 21 blocks off (saved-world boxes -466 -210, 2557 -512, -237 3166, -3234 -3232). Fixed, rerun queued |

Counts (10 rows): PASS 5 (SQ-WO-14, SQ-WO-02, SQ-WO-08, SQ-WG30-A03, SQ-WGE-09), FAIL 2 (SQ-WO-09, SQ-EFB-21), BATCH-FAULT 3 (SQ-EFB-16, SQ-WGE-11, SQ-WGE-14).

BF-FIX SQ-WGE-14: count and forceload box 16 -> 32 blocks around each locate point, sleep 10 -> 20 (`WGE.qb`); lint clean; rerun queued (`perf/runs/r1204/rerun_h.txt`, which now holds only this row). Product note: the waystone piece lies 14 to 21 blocks from the meta index piece, while `4 to 12 blocks from its center` in the row's pass line is not met on four of four (a client look decides what counts as the centre).

### r1203e (food drive, 21 rows, 2026-12-04 judged)

| ID | Result | Test ids | Evidence |
|---|---|---|---|
| SQ-W2FR-01 | PASS | RC-04 RC-05 RC-06 RC-07 RC-08 RC-09 RC-10 RC-11 RC-12 RC-13 RC-14 | all checks passed |
| SQ-W2FR-02 | PASS | RC-18 RC-53 RC-54 RC-175 | all checks passed |
| SQ-W2FR-03 | PASS | OV-01 OV-06 OV-17 OV-19 OV-27 OV-28 OV-30 OV-31 VD-12 VD-23 HTD-23 | all checks passed |
| SQ-W2FR-04 | PASS | VTD-08 VTD-08b VTD-14 VTD-21 VTD-23 VTD-33 VTD-57 VTD-66 VTD-72 | all checks passed |
| SQ-W2FR-05 | PASS | VD-08 VD-09 VD-11 VD-13 VD-16 VD-18 VD-20 VD-22 VD-24 VD-46 | all checks passed |
| SQ-W2FR-06 | PASS | HTD-06 HTD-08 HTD-28 FGD-22 FGD-25 | all checks passed |
| SQ-W2FR-07 | FAIL | HTD-24 | enderpoprecp and slimepoprecp still list minecraft:ice, no ice_cubes (HTD-24 FAIL; product finding: no ice swap for the two Hostile popsicles in hostiledelight/recipes.js) |
| SQ-W2FR-08 | FAIL | HTD-27 | dragontonic max_stack=32; row and hostile_delight.md HTD-27 say 16, stack_sizes.md (and generated stack_sizes.json) say 32 (HTD-27 FAIL; docs disagree) |
| SQ-W2FP-01 | PASS | VTD-01 VD-01 | all checks passed |
| SQ-W2FP-02 | BATCH-FAULT | VTD-01 VTD-08 VTD-09 VTD-54 VD-01 VD-07 FGD-22 HTD-28 | BATCH-FAULT: tool= regex missed the stack suffix `*1{Damage:0}`; log shows straw:300, raw_oats:300, mature_dandelion:100 with shears. Fixed, rerun queued (r1204e4 rerun.txt) |
| SQ-W2FP-03 | PASS | VTD-04 VTD-76 | all checks passed |
| SQ-W2FP-04 | PASS | VTD-08a VTD-12 VTD-75 VTD-81 | all checks passed |
| SQ-W2FP-05 | BATCH-FAULT | VTD-14 VTD-70 RC-184 | BATCH-FAULT: `cdevtest use as=BOT sneak` does not shift a bot (only the FakePlayer), so FdJamJars did not place; `pbot sneak w2jar on/off` added; empty-jar part passed. Rerun queued |
| SQ-W2FP-06 | FAIL | VTD-67 HTD-11 HTD-18 HTD-20 | FAIL (HTD-20): Blazing Apple gives Fire Resistance I (amp 0) 30 s, hostile_delight.md table says II; Absorption III ok. Also batch: Dioxide check ran at air=2, before drowning damage (sleep 8 -> 14, rerun queued for HTD-11) |
| SQ-W2FP-07 | PASS | OV-04 OV-06 | all checks passed |
| SQ-W2FP-08 | PASS | RB-10 OV-08 OV-10 OV-12 OV-29 MND-19 | all checks passed |
| SQ-W2FP-09 | PASS | BBQ-18 BBQ-19 BBQ-30 | all checks passed |
| SQ-W2FP-10 | PASS | BBQ-29 HTD-05 | all checks passed |
| SQ-W2FP-13 | PASS | VTD-74 | all checks passed |
| SQ-W2FP-11 | PASS | VTD-73 | all checks passed |
| SQ-W2FP-12 | PASS | RB-02 RB-04 RB-08 | all checks passed |

Rows: PASS 16 (counted from the runner), FAIL 3 (FR-07, FR-08, FP-06), BATCH-FAULT 2 (FP-02, FP-05; fixed, rerun queued). Test ids: {'PASS': 69, 'BATCH-FAULT': 11, 'FAIL': 6}.
BF-FIX SQ-W2FP-02: tool= regex lacked the stack suffix -> `\S*` added; rerun queued. BF-FIX SQ-W2FP-05: sneak flag ignored for bots -> pbot sneak on/off; rerun queued. SQ-W2FP-06: sleep 14 for Dioxide; rerun queued.
Test id counts (86, before the r1204e5 rerun below): PASS 71, FAIL 3 (HTD-24, HTD-27, HTD-20), BATCH-FAULT awaiting rerun 12 (VTD-01, VTD-08, VTD-09, VTD-54, VD-01, VD-07, FGD-22, HTD-28 from FP-02; VTD-14, VTD-70, RC-184 from FP-05; HTD-11 from FP-06). VTD-67 and HTD-18 passed in FP-06 (the table above counts the row as FAIL for HTD-20).

### r1204e4 and r1204e5 (reruns, 2026-12-04 judged)

SQ-EFB-01 ran only to give boot 1 a row (it has a verdict already). All five repaired rows hit a further batch fault; the rows are left as they are for the rewrite pass.

| ID | Result | Test ids | Evidence |
|---|---|---|---|
| SQ-WO-09 | BATCH-FAULT | | the tree at 30060 -60 30020 is absent (`state=minecraft:air`, "not a block entity"): the row reads the tree that SQ-WO-08 places, and the rerun drive did not run WO-08. Make the row place its own tree and bot, as WO-08 does |
| SQ-EFB-16 (switch off) | BATCH-FAULT | | `earthFill = false`, square 244 -60: 1 start (`village_siege_ring` 245 -62, 133 pieces). Criteria: pruned pieces back MET (133 against 101 kept plus 31 pruned); `over6` > 0 NOT met (0); base water > 0 NOT met (live line 10, recount 0); water-below over 2 NOT met by the recount (live line 5, recount 2). `drum_tower` 243 -59 not in the starts. The log line and the recount disagree on water, so the original criteria did not hold either; shell exit 1. Needs a square with a start the recount shows as flooded |
| SQ-WGE-14 (A6) | BATCH-FAULT | | all four counts `error="box over 262144 blocks"` (n=0): the 32-block box is 65 x 65 x 384. Needs y slices of at most 64. Locates: waystones 14 to 21 blocks from the located point; "centre" for the 4 to 12 block rule is an open owner question |
| SQ-W2FP-02 | BATCH-FAULT | VTD-01 VTD-08 VTD-09 VTD-54 VD-01 VD-07 FGD-22 HTD-28 | the oat and straw checks pass now; the smooth salt block expect still wants `tool=minecraft:iron_pickaxe ` plus a space, the log has `...iron_pickaxe*1{Damage:0}` and `drops=smooth_salt_block:10` (product right) |
| SQ-W2FP-05 | PASS | VTD-14 VTD-70 RC-184 | all checks passed (bot sneak) |
| SQ-W2FP-06 | FAIL | VTD-67 HTD-18 HTD-20 HTD-11 | HTD-20 FAIL: Fire Resistance `0:532` (level I), doc says II (docs and code disagree, not fixed); VTD-67 and HTD-18 PASS. HTD-11 FAIL (product): Dioxide sets air to 2 every tick, so a player under water never drowns; the doc promises drowning damage within a second |

Test id counts (86): PASS 74 (+VTD-14, VTD-70, RC-184; VTD-67 and HTD-18 were already counted), FAIL 4 (HTD-24, HTD-27, HTD-20, HTD-11), awaiting the rerun of SQ-W2FP-02 8 (VTD-01, VTD-08, VTD-09, VTD-54, VD-01, VD-07, FGD-22, HTD-28).

### r1204f (recipes and shields, 2026-12-04 judged)

| ID | Result | Test ids | Evidence |
|---|---|---|---|
| SQ-W2D-01 | PASS | PO-01 RE-01 | all checks passed |
| SQ-W2D-02 | BATCH-FAULT | AR-02 AR-03 AR-06 AR-16 | `cdevtest uses` has no options (`max=3000` refused: unknown option); max removed from the 6 uses calls; rerun queued |
| SQ-W2D-03 | PASS | AR-04 AR-08 AR-09 AR-10 AR-11 AR-12 | all checks passed |
| SQ-W2D-04 | PASS | PO-02 PO-03 PO-04 PO-05 PO-06 PO-07 | all checks passed |
| SQ-W2D-05 | PASS | PB-11 PB-12 PB-13 PB-14 PB-15 PB-16 PB-18 PB-19 | all checks passed |
| SQ-W2D-06 | PASS | RE-07 RE-09 RE-10 RE-11 RE-13 | all checks passed |
| SQ-W2D-07 | PASS | RE-14 RE-15 RE-18 RE-19 RE-20 | all checks passed |
| SQ-W2D-08 | PASS | RM-05 RM-06 RM-08 RM-09 RM-10 RM-12 RM-13 RM-14 | all checks passed |
| SQ-W2D-09 | BATCH-FAULT | RW-01 RW-02 RW-05 RW-06 RW-07 RW-09 RW-10 | `cdevtest makes` has no `max=`; removed; rerun queued |
| SQ-W2D-10 | BATCH-FAULT | EN-07 EN-15 EN-16 GR-07 GR-10 GR-11 | same (`makes felsic_gear:felsic_ingot max=3000`); removed; rerun queued |
| SQ-W2D-11 | BATCH-FAULT | CP-11 CP-12 CP-13 CP-14 CP-25 CP-28 CP-29 | same (`makes fruitsdelight:durian_pie max=3000`); removed; rerun queued |
| SQ-W2D-12 | PASS | MG-11 MG-41 MG-42 EX-07 EX-46 | all checks passed |
| SQ-PO-01 | PASS | SQ-PO-01 | all checks passed |
| SQ-W2E-01 | BATCH-FAULT | SH-38 | she 18.08 and shf 19.1 against expected 17.6 and 18.5: the Resistance echo (I) and felsic (II) grant on block cuts the same hit (6 x 0.4 x 0.8, 6 x 0.25 x 0.6; shields.md 2.4, SH-44). Expects fixed; rerun queued |
| SQ-W2E-02 | PASS | SH-14 SH-15 SH-37 SH-41 | all checks passed |
| SQ-W2E-03 | PASS | SH-10 SH-12 SH-34 SH-39 | all checks passed |
| SQ-W2E-04 | PASS | SH-17 | all checks passed |
| SQ-W2E-05 | PASS | AE-22 AE-23 AE-29 | all checks passed |

Rows: PASS 13, BATCH-FAULT 5 (W2D-02, -09, -10, -11, W2E-01; fixed, rerun in `perf/runs/r1204f/rerun.txt`), FAIL 0. SQ-W2E-06 not judged (server crash, queued as r1204f2).
BF-FIX SQ-W2D-02/-09/-10/-11: `max=3000` on `cdevtest uses`/`makes` (no options, same as 2026-11-24 SQ-EN-25, SQ-RE-46) -> removed from 9 calls in `w2_recipes.qb`. BF-FIX SQ-W2E-01: echo and felsic health expects now include Resistance on block.

### r1204f2 (gameplay rows cut off by the SQ-W2E-06 crash, 2026-12-04 judged)

| ID | Result | Test ids | Evidence |
|---|---|---|---|
| SQ-W2E-01 | PASS | SH-38 | rerun: all checks passed |
| SQ-W2E-06 | PASS | AE-03 AE-05 AE-08 AE-10 | all checks passed; AE-06 (felsic) not tested, now draft row SQ-W2E-06F |
| SQ-W2E-07 | BATCH-FAULT | AE-11 | the mount-effect pass skips a dimension with no player (`armor_effects.js`); no ActiveEffects on the horse. Bot added; rerun queued |
| SQ-W2E-08 | FAIL | AE-15 AE-17 AE-18 (AE-14 AE-16 AE-21 PASS) | held Soul Cross and Slow Falling at amplifier 0, shovel Nausea, Trippy, Earthquake at 0; `gear_effects.js` and armor_effects.md say II (amplifier 1). Product finding. Row also expected Weakness on the shovel (not in the list): expect removed |
| SQ-W2E-09 | PASS | GR-19 SH-28 | all checks passed |
| SQ-W2E-10 | FAIL | IP-07 IP-08 (GR-03 SH-31 IP-06 IP-10 IP-14 PASS) | 64 planks in lava left no ash, 8 glass in fire left no dirty glass (rules loaded: 3 id + 5 tag); both stacks simply gone. Product finding |
| SQ-W2E-11 | BATCH-FAULT | PB-05 PB-10 | `use ... as=pba stand=` refused (`stand=` moves only the fake player). Replaced by `tp`; rerun queued |
| SQ-W2G-01 | BATCH-FAULT | NP-01 NP-02 NP-03 NP-04 | same `stand=` with `as=`; fixed, rerun queued |
| SQ-W2G-02 | BATCH-FAULT | NP-07 NP-08 NP-09 NP-10 | same; fixed, rerun queued |
| SQ-W2G-03 | PASS | CR-01 CR-08 CR-14 CR-19 CR-32 | all checks passed |
| SQ-W2G-04 | PASS | CR-07 CR-29 | all checks passed |
| SQ-W2G-05 | PASS | MB-21 MB-26 MB-29 MB-31 MB-41 MB-80 | all checks passed |
| SQ-W2G-06 | PASS | AL-12 AL-73 | all checks passed |
| SQ-W2G-07 | PASS | AL-18 AL-19 AL-29 AL-58 | all checks passed |
| SQ-W2G-08 | PASS | WT-12 WT-13 WT-14 | all checks passed |
| SQ-W2G-09 | BATCH-FAULT | DY-05 DY-10 DY-12 | same `stand=` with `as=`; fixed, rerun queued |
| SQ-W2G-10 | PASS | TN-02 TN-07 TN-09 | all checks passed |
| SQ-W2G-11 | BATCH-FAULT | MT-34 | no mobs 15 s after the spawn (zombie and cave spider seen at 3 s; daylight, suffocation). Night set and count moved to 5 s; rerun queued |
| SQ-W2G-12 | BATCH-FAULT | MG-02 MG-25 MG-32 MG-40 | row expected `vintagedelight:salt_block`; item_merges.md 2.9 merges it to `salt:salt_block` (got it). Expect fixed; rerun queued |
| SQ-W2G-13 | BATCH-FAULT | VN-09 VN-13 VN-14 | same `stand=` with `as=`; fixed, rerun queued (the lattice stage look is judged on the rerun) |
| SQ-W2G-14 | BATCH-FAULT | FX-01 | bot at 1000.5, 1000.5 falls to y -1495 in 20 s, never caught; bot was set invulnerable (`pbot vulnerable off`), which may stop the catch: unproven, treated as product |
| SQ-W2G-15 | PASS | SQ-PS15B-25 | all checks passed |
| SQ-W2D-02 | BATCH-FAULT | AR-02 AR-03 AR-06 AR-16 | second fault: the `reject` of the echoing, teleportation, drill and dousing recipes reads the whole log and matches the aluminum rod's own `uses` list (the stick list is clean). Left: needs a per-command scope |
| SQ-W2D-09 | PASS | RW-01 RW-02 RW-05 RW-06 RW-07 RW-09 RW-10 | rerun: all checks passed |
| SQ-W2D-10 | PASS | EN-07 EN-15 EN-16 GR-07 GR-10 GR-11 | rerun: all checks passed |
| SQ-W2D-11 | PASS | CP-11 CP-12 CP-13 CP-14 CP-25 CP-28 CP-29 | rerun: all checks passed |

Rows (26): PASS 14, BATCH-FAULT 9 (W2E-07, W2E-11, W2G-01, -02, -09, -11, -12, -13 repaired and queued; W2D-02 left), FAIL 3 (W2E-08, W2E-10, W2G-14).
Test ids (94): PASS 61, FAIL 6 (AE-15 AE-17 AE-18 IP-07 IP-08 FX-01), awaiting rerun 26 (the BATCH-FAULT rows, W2D-02 included), not tested 1 (AE-06).

### r1204h (never-run data and play rows, 2026-12-04 judged; SQ-W3G-06 crashed the server and is judged in r1204h2)

| ID | Result | Test ids | Evidence |
|---|---|---|---|
| SQ-W3D-01 | PASS | RA-01 RA-02 RA-03 RA-04 RA-05 (PASS (server half)) RA-06 RA-08 RA-07 (PASS (record only)) | all checks passed |
| SQ-W3D-02 | PASS | RE-03 RE-04 RE-05 RE-06 RE-17 RE-21 (PASS (server half)) RE-08 (PASS (record only)) | all checks passed |
| SQ-W3D-03 | PASS | RM-07 RM-11 RW-08 EN-13 (PASS (server half)) EN-14 N-07 N-08 | all checks passed |
| SQ-W3D-04 | BATCH-FAULT | RC-82 (PASS (server half)) RC-19 FO-58 (BATCH-FAULT) VD-44 (BATCH-FAULT) VD-45 (PASS (server half)) TL-16 | reject of wheat in batter read the whole row log and hit later batter lines (the wheat list itself is clean; pot slots are flour/cornmeal/rice); S&D cutting id is `sliceanddice:creativedelight_farmersdelightcutting/...` live (rdetail n=0). Fixed, rerun r1204h3 |
| SQ-W3D-05 | PASS | LGM-24 VTD-20a VTD-15 VTD-71 BBQ-41 HTD-22 | all checks passed |
| SQ-W3D-06 | PASS | MG-01 (PASS (server half)) MG-08 (PASS (server half)) MG-09 MG-12 MG-27 (PASS (server half)) | all checks passed |
| SQ-W3D-07 | BATCH-FAULT | ROLL-13 (BATCH-FAULT) ROLL-15 ROLL-20 OV-15 (PASS (server half)) OV-16 (PASS (server half)) OV-25 (PASS (server half)) OV-26 (PASS (server half)) | reject of iron in golden roll read the whole log (hit the gold nugget uses list); now rdetail of the recipes. Fixed, rerun r1204h3 |
| SQ-W3D-08 | FAIL | PO-10 PO-18 (BATCH-FAULT) PO-24 PO-25 PO-26 N-05 (FAIL) N-06 (PASS (server half)) HTD-09 (PASS (server half)) HTD-10 (PASS (server half)) | N-05: `potion minecraft:luck + glowstone` gives `buzzier_bees:strong_luck` (writeup: no strong route). PO-18: reject `immersiveengineering:potion` matched `potion_bullet_fill` (revolver bullet), regex narrowed, rerun r1204h3 |
| SQ-W3D-09 | PASS | AL-57 (PASS (server half)) AL-59 AL-61 AL-63 (PASS (server half)) AL-56 (PASS (server half)) | all checks passed |
| SQ-W3D-10 | PASS | GR-01 GR-06 GR-12 GR-31 (PASS (server half)) | all checks passed |
| SQ-W3D-11 | PASS | SH-21 (PASS (server half)) SH-25 AR-05 AR-15 CB-01 (PASS (server half)) CB-03 (PASS (server half)) | all checks passed |
| SQ-W3D-12 | BATCH-FAULT | NE-01 NE-02 NE-14 (PASS (server half)) MT-10 POT-13 (PASS (server half)) HTD-30 HTD-32 MB-54 MB-53 (BATCH-FAULT) EX-06 (PASS (server half)) | `reg mob_effect` invalid kind (is `effect`); fixed, rerun r1204h3 |
| SQ-W3D-13 | FAIL | CORN-10 MND-42 (PASS (server half)) BN-01 CR-47 (FAIL) AL-37 (PASS (server half)) AL-42 (PASS (server half)) AR-17 (PASS (server half)) | CR-47: 5 overworld biomes match no rule (terralith cave/crystal_caves, cave/desert_caves, cave/ice_caves, mountain_steppe, skylands); real finding |
| SQ-W3G-01 | BATCH-FAULT | CR-02 (BATCH-FAULT) CR-03 CR-04 CR-11 CR-35 (PASS (server half)) | block `the_dirty_stuff:tobacco` unknown (is `tobacco_seeds[blockstate=N]`); wheat, rice, blueberry pass. Not fixed: w3_play.qb step running |
| SQ-W3G-02 | BATCH-FAULT | CR-05 CR-06 CR-21 (BATCH-FAULT) CR-22 (BATCH-FAULT) CR-27 CR-28 CR-30 | same tobacco block; CR-21 and CR-22 void (CR-22 count passed on empty air); other ids PASS. Not fixed: step running |
| SQ-W3G-03 | BATCH-FAULT | CR-10 CR-12 CR-15 CR-18 CR-23 (BATCH-FAULT) CR-25 (BATCH-FAULT) | same tobacco block; CR-23 fails (no tobacco placed), CR-25 reject passes vacuously; other ids PASS. Not fixed: step running |
| SQ-W3G-04 | PASS | MB-30 MB-47 MB-48 MB-68 MB-76 (PASS (server half)) MB-88 (PASS (server half)) MB-35 (PASS (server half)) EN-17 | all checks passed |
| SQ-W3G-05 | PASS | AL-01 (PASS (server half)) AL-03 AL-04 AL-07 (PASS (server half)) AL-08 AL-09 AL-10 AL-14 AL-17 | all checks passed |

Rows: BATCH-FAULT 6, FAIL 2, PASS 10. Test ids: BATCH-FAULT 10, FAIL 2, PASS 73, PASS (record only) 2, PASS (server half) 35.

r1204h notes: the `reject` / `expect` checks read the whole row log, so a reject on one command's list cannot be told from a
later command printing the same recipe (SQ-W3D-04, -07; same as SQ-W2D-02): checks moved to `rdetail` lines. Rerun list
`perf/runs/r1204/rerun_h3.txt` (plan `h3.plan.json`, rows SQ-W3D-04 -07 -08 -12; build the plan with `QROWS_DIR=batches/r1204`). Docs
that disagree: `veggies_delight.md` names the S&D cutting id in the old `cutting/<mod>/...` form; `crops.md` CR-47 expects
46 crop modifiers (log: 69); `potions.md` PO-25 (long Luck) vs `fixes_compat.md` N-05 (no Buzzier Bees duplicate: the pack gives `buzzier_bees:long_luck`).

### r1204f3 and r1204h2 (reruns of the gameplay rows and the first run of SQ-W3G-06 to -10, 2026-12-04 judged)

| ID | Result | Test ids | Evidence |
|---|---|---|---|
| SQ-W2E-07 | PASS | AE-11 | all checks passed |
| SQ-W2E-11 | BATCH-FAULT | PB-05 (BATCH-FAULT) PB-10 | the bucket bursts from the item's right-click event, which `use` only sends with `hand=client`; the block use alone returned PASS and the bucket stayed in hand (no cloud, no Speed). Fixed (`hand=client`, bot looks down), rerun queued |
| SQ-W2G-01 | BATCH-FAULT | NP-01 NP-02 (BATCH-FAULT) NP-03 (BATCH-FAULT) NP-04 (BATCH-FAULT) | the first portal of the world: Immersive Portals builds the Nether side first (log 11:40:05 attempted, 11:40:08 generated; `Broke NetherPortalEntity` at cleanup), the count ran at once and read 0. Sleeps added. NP-02 (no crying frame after the dispenser) has no proven cause: sleep 4 and evidence lines added, rerun queued |
| SQ-W2G-02 | PASS | NP-07 NP-08 NP-09 NP-10 | all checks passed |
| SQ-W2G-09 | FAIL | DY-05 DY-10 (FAIL) DY-12 (FAIL) | DY-10: soap on a red `createframed` stained framed glass gives `createframed:white_stained_framed_glass`, not `create:framed_glass` (vanilla and Quark glass give clear glass). DY-12: blue dye turns `botania:red_mystical_flower` into `botania:blue_mystical_flower` in world. DY-05 passes (white toolbox and valve handle) |
| SQ-W2G-11 | PASS | MT-34 | all checks passed |
| SQ-W2G-12 | PASS | MG-02 MG-25 MG-32 MG-40 | all checks passed |
| SQ-W2G-13 | BATCH-FAULT | VN-09 VN-13 (BATCH-FAULT) VN-14 | the lattice was set with nothing behind it and was air at the first state line (`vinery.md` 2.5: needs a full face behind); stone added behind it, second fix of this row, rerun queued (the stage look stays) |
| SQ-W3G-06 | FAIL | AL-27 (moved to SQ-W3G-06M, not run here) AL-28 AL-31 HTD-31 (FAIL) HTD-12 (FAIL) EF-14 (PASS (server half)) GR-18 | HTD-31: Ghast Brew at 8 of 40 health heals to 40 (effects line `instant_health:1:26`: the duration effect applies every tick, B12 in `hostile_delight.md`; expected 16). HTD-12: Instant Damage 6 plus Collapsing takes 20 to 11 (expected 14: the extra 3 of the B4 handler is still there) |
| SQ-W3G-07 | BATCH-FAULT | SH-05 (BATCH-FAULT) SH-07 (BATCH-FAULT) SH-16 (BATCH-FAULT) SH-18 | the bare hand does 1 damage, 0.8 left is under 1 and the round-down rule (`shields.md`) blocks it fully (sva 20, expected 19.2). Wooden sword (4) now: 16.8 front, 16 behind. SH-16 (position check) failed with no state line: a `cdevtest player sva` line added. Rerun queued |
| SQ-W3G-08 | BATCH-FAULT | DY-08 DY-09 DY-11 DY-13 (all BATCH-FAULT) | the Forge fake player's `use` returned PASS for soap, glow ink, dye, shears and hoe alike (blocks unchanged); a bot (`as=`) does the same in SQ-W2G-09. Row now spawns a bot, `tp` instead of `stand=`. Rerun queued |
| SQ-W3G-09 | BATCH-FAULT | MT-08 (BATCH-FAULT) MJ-09 IP-09 | no dandelion at 7005 after the dispenser, cause not provable from the log (no flower or dispenser state was read): `cdevtest state` and the dispenser items added, sleep 3, rerun queued. MJ-09 and IP-09 pass |
| SQ-W3G-10 | PASS | LT-15 LT-23 LT-25 TI-23 MG-47 (all PASS (server half)) | all checks passed |

Rows: BATCH-FAULT 6, FAIL 2, PASS 5. Test ids: BATCH-FAULT 13, FAIL 4 (DY-10 DY-12 HTD-31 HTD-12), PASS 21, PASS (server half) 6, not tested 1 (AL-27; 45 ids in all).

Rerun list `perf/runs/r1204h2/rerun.txt`, plan `perf/runs/r1204h2/rerun.plan.json` (6 rows; built with `QROWS_DIR=batches/r1204`). Docs that disagree: `hostile_delight.md`
lists Ghast Brew as removed (#44) while HTD-31 tests it and the pack still has it; `dyeing.md` DY-05 expects white toolbox and valve handle,
section 3 (soap table) says brown toolbox and copper valve handle.

### r1204i (reruns of the repaired r1204f and r1204h rows, 2026-12-04 judged)

| ID | Result | Test ids | Evidence |
|---|---|---|---|
| SQ-W2E-11 | PASS | PB-05 PB-10 | all checks passed |
| SQ-W2G-01 | BATCH-FAULT | NP-01 (PASS) NP-02 NP-03 NP-04 (all BATCH-FAULT) | third fault, left open. NP-01 passes (10 crying obsidian). NP-03: count of portal blocks read 0 at 5 s (`Portal Generation Attempted` 11:57:50, `Cannot find normal portal placement` 11:57:54) yet the `Broke NetherPortalEntity` pair for the frame appears at cleanup, so the blocks arrive later than the sleep. NP-04: `Portal Generation Attempted` 11:58:04, count 0 at 3.6 s and no portal entity at cleanup either. NP-02: no `PortalSpawnEvent` line for the dispenser, no crying obsidian, and the dispenser held 0 items after (`inv filled=0`; vanilla keeps the damaged flint and steel); not provable whether the dispenser fired, the NBT took, or another mod consumes it. Needs a longer wait (waitlog on a portal line) plus a `cdevtest state` of the dispenser; the cause of NP-02 may be a product finding |
| SQ-W2G-13 | PASS | VN-09 VN-13 VN-14 | lattice `age=1` then `age=2` after bone meal (look met); 2 stem blocks; taiga bush planted |
| SQ-W3D-04 | PASS | RC-82 RC-19 FO-58 VD-44 VD-45 TL-16 | all checks passed |
| SQ-W3D-07 | PASS | ROLL-13 ROLL-15 ROLL-20 OV-15 OV-16 OV-25 OV-26 | all checks passed |
| SQ-W3D-08 | FAIL | PO-10 PO-18 PO-24 PO-25 PO-26 N-06 HTD-09 HTD-10 (PASS) N-05 (FAIL) | N-05: `potion minecraft:luck + glowstone_dust` gives `buzzier_bees:strong_luck` (read from the log). The code does it on purpose (`potions.js` line 100 and 105) and `effects.md` F6 says "Strong luck / bad luck brew with glowstone", while `fixes_compat.md` N-05 and `effects.md` EF-05 say "no strong luck recipe". Docs and code disagree: not fixed, owner decides. Luck + fermented spider eye gives nothing (passes) |
| SQ-W3D-12 | BATCH-FAULT | NE-01 NE-02 NE-14 MT-10 POT-13 HTD-30 HTD-32 MB-54 EX-06 (PASS (server half)) MB-53 (BATCH-FAULT) | `reg effect .*sunny.*` finds `buzzier_bees:sunny` (n=1): the effect is not unregistered; `disableSunny` denies it and `jeed-client.toml` `hidden_effects` hides it (`mooblooms.md` 4.11). The step expected n=0 against the docs. Now expects the one registered effect; the JEI and JEED search stays the client half. Fixed, rerun in rerun_i |
| SQ-W3G-01 | PASS | CR-02 CR-03 CR-04 CR-11 CR-35 (PASS (server half)) | all checks passed |
| SQ-W3G-02 | PASS | CR-05 CR-06 CR-21 CR-22 CR-27 CR-28 CR-30 | all checks passed |
| SQ-W3G-03 | BATCH-FAULT | CR-10 CR-12 CR-15 CR-18 CR-25 (PASS) CR-23 (BATCH-FAULT) | tobacco and tobacco soil now work (CR-25 drops seeds and rich soil). CR-23: the tobacco farmland is kept, but bare dry farmland at 7008 did not become dirt after 40 random-tick rounds (`changed=1`); vanilla and `FarmBlockUnderCropsMixin` (only counts a crop above) say it must, unless water is within 4 blocks. Not provable from the log: water count and states of both soils added as evidence, rerun in rerun_i |
| SQ-W3G-07 | PASS | SH-05 SH-07 SH-16 SH-18 | all checks passed |
| SQ-W3G-08 | BATCH-FAULT | DY-08 DY-09 DY-11 DY-13 (all BATCH-FAULT) | not a product fault: the bot still got `result=PASS` for every soap, dye, shears and hoe use with `off=creativeequipment:copper_shield` in its offhand (the starter kit), while the passing SQ-W2G-09 bot had `clear` run first (`off=empty`, `result=CONSUME`). `clear dyb` and `effect clear dyb` added as in SQ-W2G-09. Rerun in rerun_i |
| SQ-W3G-09 | BATCH-FAULT | MT-08 (BATCH-FAULT) MJ-09 IP-09 | the dispenser fired (7 of 8 bone meal left) and the dandelion became `flowerpatch:dandelion_patch[flowers=2]`, which is what `mob_block_tweaks.md` 2.2 and `bushier-flowers-disabled.md` expect (vanilla and Flower Patch); the old check wanted a plain dandelion. Now rejects `bushierflowers:grown_dandelion`, expects the dandelion or Flower Patch patch and the used bone meal. MJ-09 and IP-09 pass. Rerun in rerun_i |

Rows (13): PASS 7, FAIL 1, BATCH-FAULT 5 (W2G-01 left open at its third fault; W3D-12, W3G-03, W3G-08, W3G-09 repaired and queued as `perf/runs/r1204/rerun_i.txt`). FAIL is the N-05 doc-versus-code conflict, not a pack malfunction by the code's own intent.

Notes (orchestrator, 2026-12-04): MB-53 is a JEI and JEED search, so SQ-W3D-12 can only prove its server half; the test stays open. The four repaired rows run together with the third batch of never-run tests (r1204k), ahead of r1204g1.

### r1204g1 steps 1 to 10 (judged 2026-12-04)

| ID | Result | Test ids | Evidence |
|---|---|---|---|
| SQ-HT-01 | PASS | | no script error, no tick-event error |
| SQ-HT-03 | BATCH-FAULT | | the summoned horse was gone for every later selector ("Summoned new Horse", then "No entity was found"): the scratch server has `spawn-animals=false`, which discards summoned animals (the HT-02 row already boots with true). Fixed: HT-03 now does the same edit, restart and revert; rerun in rerun_g1 |
| SQ-SALT-02 | PASS | | tag lines hold `vintagedelight:salt_dust`, no `salt:salt` |
| SQ-SALT-03 | PASS | | dust 3 and salt block 1 in the bot inventory, no plain salt |
| SQ-SALT-04 | BATCH-FAULT | | left open: 40 of 40 `place feature` failed, so nothing was placed at all (`vintagedelight:salt` n=0 as well as raw rock salt n=0, salt block n=0). That does not show TODO `Seasoning #31` (override deleted in f40aa3809, vintage salt placed instead of raw rock salt): the row never reached it. The feature is placed at fixed y 63 and the beach locate gives `~` for y; the surface y is not read, no probe for it exists (new probe = not simple). Needs the surface y (or a heightmap-positioned place) before the product question can be judged |
| SQ-SALT-06 | PASS | | rain, layer, evaporator, brick cases pass; raw rock salt "FAIL ... now hearthandharvest:placed_rock_salt_block" is the documented placed twin (row comment, `salt.md` 8) |
| SQ-SALT-07 | PASS | | brick random tick under 0.1 % at 10 000 bricks |
| SQ-SALT-08 | PASS | | rain dissolving off: all stay in rain, layer and block beside water dissolve |
| SQ-WG30-A04 | PASS | | `clip = true` in the server toml; lava at 24,31,24; air (no stone) at End 1208,47,8 |
| SQ-WG30-B01 | PASS | | `[template-swaps] 1521 block swap(s) in 123 template(s)`: equals r1202's PASS (older counts 1412/105 and 1514/117 are outdated, `nether_worldgen.md` 3 still says 1412: stale doc); no `bad entry` |
| SQ-WG30-C01 | BATCH-FAULT | | the shell grep matched the long group rows and `head -12` cut the output before flower house, witch wagon, cats, statues, bastille, so the weights were never printed; `## Test overrides` absent (line 9 would have printed first). The report file was rewritten by the next boot, so no later read counts. Fixed (anchored on each member's table row, test-overrides count printed); rerun in rerun_g1 |
| SQ-WG30-C03 | PASS | | one `TEST OVERRIDES ACTIVE` line, `TEST OVERRIDES (33)`, report has `## Test overrides`, no REFUSED |
| SQ-WG30-D01 | PASS | | `13 structures tagged (clearance 8, reach 4)` (7 Terralith + 6 Subterrestrial per the row text) |
| SQ-WG30-E03 | BATCH-FAULT | | no `override minecraft:the_end` line: the boot read the shipped solver cache and logged `inputs unchanged, reusing the last solve (disk)`, the documented hit line (`biome_tuning.md`), which never prints override or note lines. Finds: crystal peaks 1361 / 1620, void barrens 906 / 1330 (0 0 / 3000 0). Fixed (cache deleted in the scratch copy, restart); rerun in rerun_g1 |
| SQ-LB-01 | PASS | | Test passed |
| SQ-LB-02 | PASS | | no recipe parse or script error |
| SQ-STL-01 | PASS | | no mixin or script error |
| SQ-STL-02 | PASS | | 16 stepstools in the tag, recipes counted, curios feet tag holds them |
| SQ-AC-01 | PASS | | no mixin error |
| SQ-AC-02 | PASS | | armor 40, toughness 18 |
| SQ-AC-03 | PASS | | armor 50 (capped) |
| SQ-WC-01 | PASS | | no `watering_can` error, no "Potentially Dangerous alternative prefix" line (the look allows at most that warning). The recipe half is not read by the row; the item itself is used in WC-03 |
| SQ-WC-02 | PASS | | tag holds bone meal |
| SQ-WC-03 | PASS | | BonemealLevel 3, 3 uses |
| SQ-WC-05 | PASS | | 9 farmland at moisture 7, can 15; mulch reads `mulch_block[moisture=7]` at two corners (soaked like farmland). The step replaced mulch at `moisture=1` and filled 0 (wrong value, not a product fault): fixed to 7 with two state expects; rerun in rerun_g1 |
| SQ-TD-01 | PASS | | reset to Year 1, Early Spring, day 1 |
| SQ-TD-02 | PASS | | order Mid Spring, Late Spring, Early Summer day 1 6:00 am, Early Spring day 1, day 4, day 1 |
| SQ-TD-03 | PASS | | Year 3, Mid Autumn, day 5 (world day 253), no double step |
| SQ-TD-04 | BATCH-FAULT | | not simple, left open: the console prints `/wine time` as bare lang keys (`command.vinerybackport.wine.time.clock`) without values, so "8 days, then about 0" cannot be read. The calendar lines say `(+8.0 days; wine clock follows)` and `(-8.0 days; wine clock moved back)`, no WARN. Needs a clock probe or the client chat; not weakened to the calendar's own report |
| SQ-TD-05 | PASS | | at least 8 `[time] /ccaltime date` lines |
| SQ-SVA-01 | PASS | | no skyvillages error |
| SQ-SVA-02 | LOOK | | server half passes: 17 templates loaded, keg n=1, wine press n=6, no `done=0`; the block-entity reads (keg, press, shelf, cabinet) need positions from a client fly-by |
| SQ-SVA-04 | LOOK | | Lootr chest loot tables in the client block: owner look |

Rows (33): PASS 26, BATCH-FAULT 5 (HT-03, WG30-C01, WG30-E03 repaired and queued as `perf/runs/r1204/rerun_g1.txt` with WC-05; SALT-04 and TD-04 left open), LOOK 2 (SVA-02, SVA-04, owner). No product failure confirmed. Stale doc: `nether_worldgen.md` swap count.

Note (orchestrator, 2026-12-04): SQ-SALT-04 keeps its FAIL from r1204d (17 of 40 patches placed, all with Vintage's salt block; TODO `seasoning #31`). The r1204g1 try placed nothing at its site and proves neither way. r1204l: SQ-W3G-09 and SQ-W3D-12 PASS (MB-53 server half only), SQ-W3G-03 and SQ-W3G-08 fault again.

Notes (orchestrator, 2026-12-04, after r1204l):

- PRODUCT FINDING (no TODO row yet): Tinted Campfires 1.2.9 replaces the dispenser behavior of flint and steel. Unless the dispenser faces an unlit tinted campfire or a Supplementaries lightable block, it throws the item out, so it no longer lights fire, TNT, candles or vanilla campfires (decompiled `CampfireDispenseBehavior`; in SQ-W2G-01 of r1204i the dispenser was empty and there was no fire). Owner question: restore the vanilla behavior?
- BF-FIX SQ-W2G-01: Immersive Portals places its own portal block (`nether_portal.md` section 3) and NP-02 uses a fire charge. SQ-W3G-03: grass spread onto the new dirt; the soils now sit in stone. SQ-W3G-08: the soap features of `dyeing.md` are not built; only the shovel half of DY-09 stays, the rest is the draft row SQ-W3G-08U. Reruns in r1204m, with the four of `rerun_g1.txt`.

### r1204k steps 1 and 2 (data and play rows, 2026-12-04 judged; step 3 stopped during its boot, not judged)

| ID | Result | Test ids | Evidence |
|---|---|---|---|
| SQ-W4D-01 | PASS | CORN-01 CORN-02 CORN-07 AR-01 ABD-05 MG-06 MG-15 (partial) | all checks passed |
| SQ-W4D-02 | BATCH-FAULT | ABD-02 ABD-03 ABD-04 (partial) | BATCH-FAULT, repaired and queued in `rerun_k.txt`: the row-wide `reject` matched the expected `uses roasted_adzuki_beans` line (`adzuki_curry_cooked_manual_only`, 12:40:42.710); the raw-beans `uses` printed no curry line. Now `count == 1` |
| SQ-W4D-03 | PASS | RM-02 RM-03 RM-04 (partial) RW-04 RW-03 RE-02 RP-05 RC-03 | all checks passed |
| SQ-W4D-04 | PASS | ROLL-06 (partial) HTD-14 (partial) HTD-15 (partial) EN-18 (partial) FF-15 FF-17 | all checks passed |
| SQ-W4D-05 | PASS | CS-02 (partial) CS-04 CS-06 (partial) BR-52 (partial) MS-15 (partial) | all checks passed |
| SQ-W4D-06 | PASS | CM-01 SWP-01 BOT-01 WE-01 (partial) WT-11 WT-15 AL-96 (partial) RM-01 | all checks passed |
| SQ-W4D-07 | PASS | MS-01 MS-03 MS-04 MS-11 (partial) MS-13 MS-14 | all checks passed |
| SQ-W4D-08 | FAIL | HTD-01 | FAIL, product (HTD-01, expected): boot log `Failed to parse recipe hostiledelight:grollrecp[minecraft:crafting_shapeless]`, `ingredients` component missing; two such recipes (grollrecp, grolllrecp) |
| SQ-W4D-09 | BATCH-FAULT | RP-08 | BATCH-FAULT, repaired and queued: the row probed `immersiveengineering:crafting/craftingtable` (the Engineer's Crafting Table: treated wood and a crafting table, no steel); the Workbench is `crafting/workbench`, steel-locked in `process.js`. Docs (`recipes_engineering.md` RE-06, `recipe_progression.md` RP-08) and code agree; no product bug |
| SQ-W4G-01 | PASS | CM-02 CM-03 CM-04 CM-05 CM-07 CORN-03 MB-58 | all checks passed |
| SQ-W4G-02 | BATCH-FAULT | BR-09 BR-10 BR-28 BR-34 (partial) BR-35 (partial) BR-36 (partial) BR-37 BR-38 (partial) BR-40 | BATCH-FAULT, repaired and queued: only w4r1 (white concrete, BR-10) read "no modifier"; it spawned at y -59.9375, above the block, so its landing was not read. The other 18 blocks match (cinder block and reinforced white concrete 0.04, asphalt 0.05, bricks 0.025, bed -0.012, sand -0.015). Spawn y now -60 |
| SQ-W4G-03 | BATCH-FAULT | SWP-03 SWP-04 SWP-05 SWP-07 (partial) MG-07 | BATCH-FAULT, repaired and queued: the 64 vinegar bottles became one jar stack of 64 (no bottle left, none lost); `item_merges.md` SWP-04 allows "the survivor's stack size", the row wanted four stacks of 16. SWP-03, -05, -07 and MG-07 pass |
| SQ-W4G-04 | BATCH-FAULT | MB-22 MB-65 MB-73 (partial) MB-86 MB-87 (partial) MB-90 | BATCH-FAULT, left open: MB-86 counted rose bush 0, poppy 18, red tulip 5 of 20 roseblooms by `Flowers` nbt; the same row's shears dropped 13 rose bushes, so the pool works and the rose_bush nbt match likely differs (blockstate form, not proven). Needs a `data get entity` probe of one rosebloom. The other MB checks in the row pass |
| SQ-W4G-05 | PASS | PB-03 PB-06 PB-07 PB-08 PB-09 PB-24 | all checks passed |
| SQ-W4G-06 | PASS | TI-02 TI-24 TI-09 (partial) TI-26 | all checks passed |
| SQ-W4G-07 | BATCH-FAULT | MT-01 MT-02 MT-03 MT-04 (partial) MT-06 MT-07 | BATCH-FAULT, repaired and queued: the MT-07 `reject` saw an item entity within 3 blocks of the grown poppy after five bone meals, type not read (`MT07STAYS` passes). Row now prints the item entities first; could be a real popped poppy (product, MT-07) |
| SQ-W4G-08 | PASS | SH-11 (partial) SH-35 (partial) | all checks passed |
| SQ-W4G-09 | PASS | IP-02 IP-13 TN-05 | all checks passed |
| SQ-W4G-10 | PASS | CORN-04 LGM-06 LGM-10 SHB-11 (partial) MG-10 (partial) | all checks passed |
| SQ-W4G-11 | BATCH-FAULT | WT-03 WT-09 WT-10 | BATCH-FAULT, repaired and queued: WT-10 shell found no `data/vinery_winemaker_spawner.dat`; the row ran with `doMobSpawning` false and custom spawners only tick with it on (`wandering_trader.md` 1). Row now sets it true around the tickwarp. WT-09 nine offers and the no-repeat reject passed |
| SQ-W4G-12 | PASS | DY-01 DY-02 DY-06 SRM-02 SRM-10 (partial) | all checks passed |

Rows (21): PASS 13, FAIL 1 (SQ-W4D-08, product HTD-01), BATCH-FAULT 7 (six repaired and queued as `perf/runs/r1204/rerun_k.txt`, not rerun because the run was wound down; SQ-W4G-04 left open). No other product failure confirmed. "(partial)" marks ids whose PASS covers only the recipe, tag, data or server half (`k_partial.txt`).

## 5. Wind-down and hand-over (owner, 2026-12-04 12:57; last server stopped 12:58)

Latest verdict per row since 2026-12-03 17:00: 284 rows, PASS 215, FAIL 30, BATCH-FAULT 24, OWNER 5, LOOK 5, CRASH 2, INCONCLUSIVE 2, HARNESS 1. Per row: `perf/runs/r1204/latest_verdicts.json`.
Perf summary: `perf/sessions/r1204/summary.md`.

Performance (162 boots, 1.13 million ticks; 3 recordings could not be parsed; test servers with bots only, so not a picture of normal play):

| | r1203 | r1204 |
|---|---|---|
| launch to ready, superflat (median) | 77.3 s | 76.2 s |
| launch to ready, normal world (median) | 161.8 s | 162.1 s |
| recipe event (median) | 5.2 s | 5.2 s |
| tick time (median over the measured segments) | 9.4 ms | 8.6 ms |
| ticks over 50 ms | 10,026 of 633,046 | 5,410 of 1,125,451 |
| most memory used, one server | 8.1 GB | 8.3 GB |

The runs have different rows, so only the boot times compare directly. Most of the time in slow ticks is in ticks right after test commands that load or generate chunks (`forceload`, `tp`, `locate`).
The longest are `/locate structure minecraft:pillager_outpost` (68 to 72 s, the server stands still, all three runs of SQ-MOB-N6) and one `forceload` (76 s). `/dumpall` took 33 s, `/reload` up to 15.5 s.
The largest measured cost is waiting for chunks, about 2.2 ms per tick.

- BATCH-FAULT (24): SQ-CS2-02, SQ-CS2-03, SQ-CWG-09, SQ-EFB-13, SQ-EFB-16, SQ-HT-03, SQ-SALT-04, SQ-TD-04, SQ-W2D-02, SQ-W2G-01, SQ-W2G-14, SQ-W3G-03, SQ-W3G-08, SQ-W4D-02, SQ-W4D-09, SQ-W4G-02, SQ-W4G-03, SQ-W4G-04, SQ-W4G-07, SQ-W4G-11, SQ-WG30-C01, SQ-WG30-E03, SQ-WGE-11, SQ-WGE-14
- FAIL (30): SQ-DNR-E-02, SQ-EFB-08, SQ-GFB-02, SQ-HH-1273, SQ-HH-1563, SQ-HH-227, SQ-HH-262, SQ-HH-307, SQ-LGM-07, SQ-MT-07, SQ-PS15-14, SQ-PS15B-24, SQ-ROLL-11, SQ-SRM-07, SQ-SRM-13, SQ-VH-06c, SQ-VTD8-03, SQ-W2E-08, SQ-W2E-10, SQ-W2FP-06, SQ-W2FR-07, SQ-W2FR-08, SQ-W2G-09, SQ-W3D-08, SQ-W3D-13, SQ-W3G-06, SQ-W4D-08, SQ-WGE-01b, SQ-WGE-04b, SQ-WO-20
- LOOK (5): SQ-EFB-01, SQ-META31-02, SQ-META31-03, SQ-META31-06, SQ-SB-06
- OWNER (5): SQ-EFB-03, SQ-EFB-04, SQ-EFB-14, SQ-SVA-02, SQ-SVA-04
- INCONCLUSIVE (2): SQ-EFB-09, SQ-HOP-06
- CRASH (2): SQ-EFB-10, SQ-WGE-05b
- HARNESS (1): SQ-EFB-21

### Not run

- r1204k step 3: 7 wild crop, flower and animal rows (`w4_world.qb`), never booted fully.
- r1204g1 steps 11 to 28: about 115 of the 150 stalest rows. `perf/runs/r1204/g_rest.plan.json` has 2,224 more stale rows.
- Reruns of repaired rows: `perf/runs/r1204/m.plan.json` (7 rows) and `perf/runs/r1204/rerun_k.txt` (6 rows).
- Up to 442 never-run tests that a server could run have no row yet.

### Resume

1. Claim RUNNER.md and open a new perf session.
2. `QROWS_DIR=$PWD/tools/scratch_query/batches/r1204 python3 tools/scratch_query/qrerun.py perf/runs/r1204/rerun_k.txt --out perf/runs/r1204/n.plan.json`
3. Put `r1204n perf/runs/r1204/n.plan.json`, then the r1204m, r1204k and r1204g1 lines of `perf/runs/r1204/queue_left_1204.txt` into `perf/runs/r1204/queue.txt` (reruns first; r1204k and r1204g1 resume).
4. `systemd-run --user --unit=r1204-drive --collect -p OOMPolicy=continue -E PATH="$PATH" -E QROWS_DIR="$PWD/tools/scratch_query/batches/r1201d/rows" -E JFR_MAX=300m --working-directory="$PWD" bash tools/scratch_query/drive_chain.sh perf/runs/r1204/queue.txt`

### Owner questions

1. 1.3.0 replaces `creative_labels-common.toml`, `baby_mobs-common.toml` and `more_mooblooms-common.toml` with renamed files, so values players edited are lost. Intended?
2. Dispensers with flint and steel throw the item out (Tinted Campfires 1.2.9) instead of lighting fire, TNT, candles and vanilla campfires. Restore the vanilla behavior?
3. Crow nests are in about 1 in 10 forest chunks, the docs say 1 in 6. Which is right?
4. Golden roll: edible at full hunger?
5. Retire SQ-CS2-02 and -03 (outdated)?
6. Wise oak, second hit (SQ-WO-20): change the docs or the behavior?
7. Should ground matching also replace gravel in structures (SQ-EFB-09)?
8. Is the over-air limit of 320 for huge structures right for villages (SQ-EFB-21)?
9. Which point is the center of a waystone ruin (SQ-WGE-14)?
10. Drop the 15 % comparison in SQ-WGE-11?
11. Dragon Tonic: stack of 16 or 32?
12. Blazing Apple: Fire Resistance I or II?
13. Strong Luck potion from glowstone (N-05): `effects.md` F6 says yes, N-05 and EF-05 say no.
14. Wild crops in the 5 Terralith biomes that match no rule (CR-47)?
15. Ghast Brew: kept or removed?
16. Soap on a dyed toolbox and valve handle: white, or brown and copper?
17. Dragon tool effects at level I instead of II (SQ-W2E-08): intended?
18. The questions in [scratch_run_2026-12-02.md](scratch_run_2026-12-02.md) "Owner questions" are open except 2.

SQ-EFB-16 now accepts water deeper than 2 blocks; say if that is wrong.

### Open looks

SQ-EFB-03, -04, -10, -13 (dead street ends), -14, SQ-META31-02, -03, -06, SQ-SB-06 mansion half, SQ-SVA-02, -04 (client), and the list in [scratch_run_2026-12-03.md](scratch_run_2026-12-03.md) section 5.

## 6. Targeted run r1204w (owner, 2026-12-04, chat)

58 rows the owner named, in two drives: `r1204w1` (27 rows: wild crops and animals, baselines, villagers, structure
groups, gameplay and recipe repairs) and `r1204w2` (31 rows: crop yields, crows and nests, flesh recipes, raspberries,
watering cans). Plans and id list: `perf/runs/r1204w/`. All 31 rows of the second list were stale at preflight
(their sources changed after the last review), so they are checked against the current docs and code before they run.
Perf summary: `perf/sessions/r1204w/summary.md`.

### Run notes

- 15:56 drive r1204w1 started (unit r1204w-drive).
- 16:04 HCS and FLR rows of `r1204w2` refreshed (13 rows, lint clean, not run yet). Found while reading: `RoofNests.java` accepts only starts in `#minecraft:village`, so villages inside meta structures may get no roof nests (not proven; owner question). SQ-HCS-04 may come out under the documented 25 %: 3 of 27 houses in the r1204e world.
- 16:07 SY, HR and WCT rows refreshed (18 rows, lint clean, not run yet); `r1204w2` (31 rows) queued behind `r1204w1`. Docs to correct at write-back: hearth_and_harvest.md 530 (26 raspberry biomes, other places say 44) and 437 (Golden can also takes rose gold); crop_yields.md 8 and 14; "not installed" lines in visceral_heap.md 6 and hearth_and_harvest.md 4.7.
- 16:59 steps 1 to 4 of `r1204w1` done, with a judge agent; the three META31 rows miss the same `[meta-structures]` log line.
- 17:01 judged steps 1 to 4: SQ-RFX-02, -04 PASS; SQ-SVA-03 FAIL (village C); BF-FIX SQ-META31-02, -03, -06: `meta_structures.log` is off by default -> switched on in the row; BF-FIX SQ-CWG-09: pillager died of the fall before its gear was read -> invulnerable. Reruns: `perf/runs/r1204w/rerun.txt`.
- 17:02 SQ-SVA-03 FAIL explained: the village at [-2496, 2752] (seed 8675309, stony peaks) has its start in the chunk data with pieces at y 314 to 367, so almost all of it is above the build limit of 320. Cause: start height is surface + 150. Addon houses themselves are present in the 4 other villages. TODO row added under Sky Villages.
- 17:09 steps 5 to 8 done, 7 rows PASS: SQ-W2G-01, -14, SQ-W2D-02, SQ-W3G-03, -08, SQ-W4D-02, -09.
- 17:49 stall in SQ-W4W-03: a chunk failed to save (known bug, `server-stability #3`), so Chunky never finished `zztest:highlands`. Server thread healthy, not killed; the row ends at its own 1800 s cap (about 18:05). Rerun queued.
- 17:50 step 9: SQ-W4G-02, -03, -04, -11 PASS; SQ-W4G-07 FAIL (4 items near the bone-mealed grown poppy, type not read; `mob-and-block-tweaks #6`): row now reads the item ids, rerun queued. SQ-W4W-01 PASS; SQ-W4W-02 looks like a batch fault (no cows spawn in snowy plains), judged after the step.
- 18:24 owner: wrap up gently. Drive stopped at 18:25, cutting off SQ-W4W-07; `r1204w2` not started.

### Stopped (owner, 2026-12-04 18:25)

`r1204w1` stopped after 9 of 11 steps. 25 of its 27 rows have a result; `r1204w2` (31 rows) was never started. Verdicts
(open reruns and repairs below):

| ID | Result | Evidence |
|---|---|---|
| SQ-RFX-02 | PASS | qbaseline diff vs pack-2026-12-04: RECIPES_SAME (33205/33205), TAGS_SAME (0 differ in 4 tag files), FOOD_SAME (1732/1732); no differences to attribute (rows/SQ-RFX-02.she |
| SQ-RFX-04 | PASS | 3 checks passed |
| SQ-CWG-09 | BATCH-FAULT | safv pulled y 3.9 -> 478 in the_end, x 210 -> 190, alive (rows/SQ-CWG-09.log 16:02:11-16:02:43); donor line present; witch wears copper boots/backtank/helmet (line 58); p |
| SQ-META31-02 | BATCH-FAULT | reclassified from FAIL: agent r1204w 2026-12-04: worldgen.meta_structures log defaults false (CWGConfig MetaStructures.log), setup edit of the row never turned it on; Met |
| SQ-META31-03 | BATCH-FAULT | reclassified from FAIL: agent r1204w 2026-12-04: worldgen.meta_structures log defaults false (CWGConfig MetaStructures.log), setup edit of the row never turned it on; Met |
| SQ-META31-06 | BATCH-FAULT | reclassified from FAIL: agent r1204w 2026-12-04: worldgen.meta_structures log defaults false (CWGConfig MetaStructures.log), setup edit of the row never turned it on; Met |
| SQ-SVA-03 | FAIL | villages A,B,D,E: beds+bell 11/17/23/29, addon house blocks 5/43/20/88, villager checks 'Test passed' (log 16:44,16:48,16:55,16:59). Village C [-2496,~,2752]: addon 0, be |
| SQ-W2G-01 | PASS | 10 checks passed |
| SQ-W2G-14 | PASS | moved from (1000.5, 1000.5) to (985.69, 985.69), 20.9 blocks toward 0,0; y -60 is the superflat surface; health 20 |
| SQ-W2D-02 | PASS | 12 checks passed |
| SQ-W3G-03 | PASS | 12 checks passed |
| SQ-W3G-08 | PASS | 2 checks passed |
| SQ-W4D-02 | PASS | 27 checks passed |
| SQ-W4D-09 | PASS | 3 checks passed |
| SQ-W4G-02 | PASS | 22 checks passed |
| SQ-W4G-03 | PASS | 8 checks passed |
| SQ-W4G-04 | PASS | 25 checks passed |
| SQ-W4G-07 | FAIL | /\] W4P MT07\s*$/ matched: [04Dec2026 17:14:15.801] [Server thread/INFO] [net.minecraft.server.MinecraftServer/]: [Not Secure] [Server] W4P MT07 |
| SQ-W4G-11 | PASS | 10 checks passed |
| SQ-W4W-01 | PASS | 35 checks passed |
| SQ-W4W-02 | BATCH-FAULT | reclassified from FAIL: 2026-12-04 r1204w1: no cow spawns in snowy plains (natspawn gave rabbit, bison, moose, raccoon, tusklin), so the rare-roll share has nothing to me |
| SQ-W4W-03 | FAIL | timeout 1800 s waiting for /Task finished for zztest:highlands/; shell exit 1: CR-52 jungle: wild rice: False |
| SQ-W4W-04 | PASS | 17 checks passed |
| SQ-W4W-05 | PASS | 17 checks passed |
| SQ-W4W-06 | HARNESS | shell exit 1: CR-48 beach: sugar cane: False |

- SQ-SVA-03: real bug, sky villages over high mountains generate above the build limit (TODO `sky-villages #1`).
- SQ-META31-02, -03, -06, SQ-CWG-09: batch faults, repaired. SQ-W4G-07: row now reads the item ids. All in `rerun.txt`.
- SQ-W4W-02: batch fault, needs a biome that has cows and few flowers; not repaired. SQ-W4W-03: timed out on a known chunk save bug (`server-stability #3`); no wild rice in the jungle sample. SQ-W4W-06: no sugar cane on the beach sample. Both zeros may be the sample size (676 chunks), not read further (TODO `farming/wild-crops #1`).
- Not run: SQ-W4W-07 (cut off at the stop), SQ-MT-03, and the 31 rows of `r1204w2` (refreshed today, lint clean, never run).

### Resume

1. `rm -f perf/runs/r1204w/queue.txt.stop`; open a perf session.
2. `queue.txt` holds `r1204w1` (resumes with SQ-W4W-07, SQ-MT-03) and `r1204w2`. Add the line `r1204w3 perf/runs/r1204w/rerun.plan.json` for the 6 reruns.
3. Start: `systemd-run --user --unit=r1204w-drive --collect -p OOMPolicy=continue -E PATH="$PATH" -E QROWS_DIR="$PWD/tools/scratch_query/batches/r1201d/rows" -E JFR_MAX=300m --working-directory="$PWD" bash tools/scratch_query/drive_chain.sh perf/runs/r1204w/queue.txt`

### Owner questions

1. Sky villages over high mountains are cut off at the build limit: cap their height, or keep them out of high mountain biomes?
2. Should villages inside meta structures get crow nests on the roofs? `RoofNests.java` only accepts `#minecraft:village` (not proven).
3. `crop_yields.md` says Fortune is stripped from 77 crop tables, the boot log says 71: which is right?

## 7. Targeted run r1204y: Yuushya Modelling backport phase A (owner, 2026-12-04, chat)

Owner request: run the phase A tests (YMB-01 to -13), fix what fails, then build phase B. Batches
`tools/scratch_query/batches/r1204y/ymb_server.qb` and `ymb_client.qb`; results `perf/runs/r1204y/srv_res` and
`cli_res`; jar `backportedYuushyaModelling-2.4.1-ce-19.2-02`, installed jars only (NOSWAP), superflat, no perf session.
The client joined the run's own dedicated server (Power Grid dropped on both sides).

| ID | Result | Evidence |
|---|---|---|
| YMB-01 | PASS | a world made and saved by 2.2.0 loads in the fork: two layers, positions, rotations, scales as saved; shapes none, AO and full block off |
| YMB-02 | PARTIAL | shapes set by blockstate, not by the screen's button: an armor stand rests at the named height on all 5 shapes; three shapes read again after a restart |
| YMB-03 | PASS | typed 90.5 rotation and 2.05 offset stored on the server (sent when the screen closes) |
| YMB-04 | PASS | a canceled value is not stored; the share code carries a layer to a second block |
| YMB-05 | PASS | owner (2026-12-04): shows 6 for one log (drawn beside the button, as upstream) |
| YMB-06 | PASS | the drop keeps its layer; owner (2026-12-04): passes, the Entity Block is seen on the ground; the hotbar part of the shot is a batch fault |
| YMB-07 | PASS | Entity Block items only: item wrapper count unchanged over 40 inventory reopenings |
| YMB-08 | PASS | added and copied layers, color, AO and full block reach the server; suffocation follows full_block on a dedicated server (B3); owner (2026-12-04): both shots look good |
| YMB-09 | PARTIAL | JEI lists all 55 items; placing a primitive into an Item Block was not run |
| YMB-11 | PASS | color stored; History List restores the layer; owner (2026-12-04): shot looks good |
| YMB-12 | PASS | success message, no client error |
| YMB-13 | PARTIAL | the server boots without client classes, a client joins and edits; a second client was not run (one client JVM) |

YMB-10 passed before (r1204). 2.2.0 throws on `/setblock` of its own block (its `updateShape` reads the block entity
before it exists); the fork does not. Shots: `test_captures/judgement/qrun_cli_res/`.

### Text Block font spike (phase B step B2, jar build 03)

Batch `tools/scratch_query/batches/r1204y/ymb_text.qb`, results `perf/runs/r1204y/txt_res`, single-player client with
`--xmx 6G` (the 4G default ended in OutOfMemoryError, `generators-and-tests #45`). No render error in the log.

| ID | Result | Evidence |
|---|---|---|
| CQ-YMB-01 | PASS | two text layers in two fonts, drawn from the front and mirrored from behind; owner (2026-12-04): shots look good |
| CQ-YMB-02 | PASS | no NBT on the three plain items after the inventory drew them; the filled Text Block item shows its text mirrored in the slot (item model `gui` rotation), fixed in stage 2 |

Shots: `test_captures/judgement/qrun_txt_res/`.

### Text Block screens and phase A leftovers (builds 04 and 05)

Batch `tools/scratch_query/batches/r1204y/ymb_phase_b.qb`, results `perf/runs/r1204y/pb_res`, single-player client
(`--xmx 6G`). Batch faults fixed in-run: the first look aimed above the block, the label "×" matched a slider's cancel
button (clicked by position now), the mirror flag is stored as `Mirrored`, the preset colors show only after the color
button opens them, a reject pattern matched `TextLines`.

| ID | Result | Evidence |
|---|---|---|
| YMB-14 | PASS (single client) | two lines typed with Enter, the second selected, red and bold, mirror on: the block holds `Line one\n` and a bold red `Line two`, `Mirrored: 1b`; drawn as two rows. A second client and relog not run (one client JVM) |
| CQ-YMB-03 | PASS | share code copied from one Text Block and pasted into a fresh one carries the text |
| CQ-YMB-04 | PASS | deleting all text leaves `TextLines: []` on the block |
| CQ-YMB-05 | PASS | removing a layer right after typing: slot 1 cleared and hidden (REMOVE clears a slot, as upstream for all three blocks), the typed text not restored |
| CQ-YMB-06 | PASS | owner (2026-12-04): shots look good. Build 05: "Hi" reads from the front in the slot, both hands and an item frame on a wall |
| CQ-YMB-07, -08 | diagnostic | build 04 drew a framed item's text behind the frame's backing; a scratch-only model override found `fixed` translation z -4.5, built as 05 |
| YMB-02 | PASS | the screen's shape button turns No Collision into Fence on the block |
| YMB-09 | PASS | owner (2026-12-04): shot looks good. `cube_0` added from the offhand as an Item Block layer is stored and renders as a white cube |

Shots: `test_captures/judgement/qrun_pb_res/`. The font list opens and lists the pack's fonts; picking one by click is
not in the rows (owner check).
