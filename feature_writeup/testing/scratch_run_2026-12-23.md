# Scratch run 2026-12-23 (r1223): fixes and retests of the r1222 leftovers

Owner request 2026-12-23: fix every batch fault and real failure left from r1222
([scratch_run_2026-12-22.md](scratch_run_2026-12-22.md) section 8), then retest them, unattended.

## 0. Performance capture

Perf session `r1223`, JFR on (SQ-MELT-P2 needs its recording).

## 1. Causes and fixes

| Item | Cause | Fix |
|---|---|---|
| SQ-OM-05, AL-41 | One source beside the target pulls the reading only 42 % of the way, so a furnace or magma block reached Warm only at a base of 49.3 or more; a keg was also cooled by its own water | `BlockHeat.kegAt`: outdoors at a comfortable base one source beside a keg or wine rack is enough for Warm (or Chilly); its own contents do not count |
| MND-42 | The two extra drop pools are Creative Atmosphere's goat fur and hoglin hide (CS-47), intended; the doc number was old | Knifeless bat wing removed, 28 pools expected, MND-30 and MND-42 updated |
| CQ-ATC-02 | The page took its armor from a config list that knows nothing of what the smithing table trims | The page lists exactly the trimmable armor |
| MB-97 | No product bug: `natspawn` counted the cow the swap throws away (the saved world holds a moobloom there) | Verb counts mobs that joined the level |
| SQ-NW-05 | No product bug: the castle anchors `creativeworldgen:meta/town_villages` | Row accepts any meta that holds the castle |
| FBB-35 | The magenta is the missing texture of the offline fallback, not fire | None; the row shoots the mob unburnt and burning |
| Counters, ovens (kitchen #46) | Test setup: `facing=south` seen from the north | Rows face the camera; SQ-KT-36 places ten blocks as a player from four sides |
| SQ-MELT-P2, MB-98, SQ-EF-08, SQ-TER-06, CQ-FTW-01 | Fixed coordinates or surface sampling | `/cdevtest spot`, `natspawn y=`, `metaparts`, `cavespot`; geode origins deeper under the floor |
| RW-18 | The swap runs on `PlayerEvents.inventoryChanged` (give, pickup), not in a grid | Row rewritten |
| RC-70 | `rdetail` could not read arc furnace input and additives | Verb extended, row rewritten for the ingot |
| CQ-GAP-02 | Judged in the creative menu | Search and hover in JEI, tooltip read as text |

Also done: PF-43 state counts recorded in [perf.md](../perf.md) 11.4.

## 2. Scope and order

1. Server drive `r1223s` (`perf/runs/r1223/server.plan.json`): SQ-OM-05, AL-41, AL-80, MND-42, SQ-KT-36, RW-18, RC-70,
   SQ-MDL-02, SQ-MDL-03, MB-97, MB-98, SQ-NW-05, SQ-EF-08, SQ-TER-06, ST-133, SQ-MELT-P2.
2. Client [client_r1223.sh](../../tools/scratch_query/batches/r1223/client_r1223.sh): CQ-ATC-02, CQ-CBW-01, CQ-CFS-01,
   CQ-GAP-02; FBB-35 on its own launch; pair CQ-FTW-01.

## 3. Run notes

- 11:39 `qclean.py --old --apply --need 20`: 99 parse caches (7.4 GB), 20 GB free.
- 12:04 preflight: `check_all --fast --changed --code` 32 run, 0 failed; all row files lint 0 errors; prescreen 13 steps,
  0 likely.
- 12:05 to 12:08 build: 8 jars from d43b9944a. `:backportedVinery:jar` and `:backportedVintage:jar` failed first (refmap
  missing after an incremental compile); `compileJava --rerun` on both fixed it.
- 12:08 drive `r1223s` started (unit `r1223s-drive`, 13 steps, 16 rows, ETA 17:02; SQ-MELT-P2 last), timer started.
- 13:50 Drive `r1223s` done, 13 of 13 steps: 13 PASS, SQ-EF-08 one open look (closed PASS: no "dropped K of N parts" line),
  SQ-KT-36, SQ-TER-06 and SQ-MELT-P2 failed.
- BF-FIX SQ-KT-36: Handcrafted places `oak_counter_1`, the check read `oak_counter[`; all facings in the log were right ->
  regex; rerun in `r1223sr`.
- BF-FIX SQ-MELT-P2: it ran all four windows, but counted at 0 and 10 minutes, when every window had melted out (397 to 401
  snow left of about 480), window G8 waited 40 s for a reload that never came, and the ice fixture held 8 blocks -> rewritten:
  3-minute windows, counts every 10 s from the moment the heat is placed, a full ice sheet, table by
  `tools/scratch_query/batches/r1201d/melt_p2_table.py`. Tick times of the first run: G8 19.53 ms, control 19.54, (a) 19.49,
  (b) 26.74 (the cost half of the pass text holds).
- **Product bug SQ-TER-06 (ST-305), fixed:** 27 of 27 geodes placed; at the two on an undersea cliff (16 18 16 and -16 44 48)
  13 and 41 blocks of basalt and calcite showed. `OceanGeodes.beforePlace` skipped every column whose old floor lay below the
  geode's box, so the part hanging over the drop kept its shell. Now those columns are patched too, and the lowest block of a
  hanging sand or gravel mound is stone (deepslate under y 0) so it does not fall. OceanGeodesTest +4 checks (17 pass);
  Creative Worldgen built 13:59, not installed.
- 13:56 Client launch `r1223c`: CQ-ATC-02, CQ-CBW-01, CQ-CFS-01, CQ-GAP-02 ran with every check passed, looks open. FBB-35: the
  driver reads a command result of 0 as a failure, and `Fire` 0 was the value wanted -> `allow_fail`; rerun.
- 14:03 FBB-35 failed on the row's own first read only (above); both shots are there and show the same missing-texture mob.
- 14:12 Pair CQ-FTW-01: the camera stands in open cave air and water flows down the wall (row fault fixed), but
  `cdevtest items` counted 2 loose moss carpets within 32 blocks. New server row SQ-FTW-06
  (`batches/r1223/ftw_items.qb`) reads their position and age.
- 14:12 The rerun drive refused to start (RUNNER.md still read running, set by this session); it follows the pair CQ-TER-06
  and the FBB-35 rerun instead (unit `r1223-chain2`, plan SQ-FTW-06, SQ-KT-36, SQ-TER-06, SQ-MELT-P2).
- 14:21 Pair CQ-TER-06 with the fixed jar: both cliff geodes placed and are gravel mounds, no basalt or calcite toward the
  water (looks open for the owner). FBB-35 rerun: every check passed, look open.
- 14:24 Drive `r1223sr2` started (4 steps: SQ-FTW-06, SQ-KT-36, SQ-TER-06, SQ-MELT-P2; `r1223sr` never ran, its folder was
  left by the refused start).
- 14:55 Drive `r1223sr2` done, 4 of 4. SQ-KT-36 PASS. SQ-TER-06 checks pass, 0 of 27 geodes show shell. SQ-FTW-06: the 2 moss
  carpets were 2667 ticks old seconds after the chunk loaded: Terralith's underground witch hut (`witchhut_01.nbt`) saves
  them as loose items, so nothing came from settling water; both rows now allow exactly those two. SQ-MELT-P2 measured
  (section 5).
- 15:05 Perf session stopped and reported: `perf/sessions/r1223/summary.md`.

## 4. Verdicts

Results: `perf/runs/r1223s/`, `perf/runs/r1223sr2/`, `perf/runs/r1223c/`. Shots: `test_captures/judgement/`.

| ID | Result | Evidence |
|---|---|---|
| SQ-OM-05 | PASS | open warm wine spot reads warm, x0.75, at base 42.4 |
| AL-41, AL-80 | PASS | keg by a lit furnace or bonfire reads Warm and ferments; the four-campfire keg as before |
| MND-42 | PASS | 28 drop pools, no knifeless bat wing |
| MB-97 | PASS | 111 mooblooms, 0 cows in skylands_spring, 7 variants 10 to 21 each |
| MB-98 | PASS | azaleablooms spawn on lush cave moss |
| SQ-NW-05 | PASS | castle found as the anchor of `creativeworldgen:meta/town_villages` |
| SQ-EF-08 | PASS | metas keep off the coast, same counts after the restart |
| SQ-KT-36 | PASS | rerun; every counter and oven placed by a player faces the player |
| RW-18 | PASS | river items turn to oak in the inventory, not in a chest |
| RC-70 | PASS | gold and rose gold in the grid, mixer, arc furnace and assembly |
| ST-133, SQ-MDL-02, SQ-MDL-03 | PASS | regression rows |
| SQ-TER-06 | checks PASS, look open | rerun after the fix: 27 placed, 0 show basalt or calcite (first run 2); prismarine geodes keep their height |
| CQ-TER-06 | PASS (owner, 2026-12-24) | both cliff geodes are gravel mounds |
| CQ-ATC-02 | PASS (owner, 2026-12-24) | 54 trimmable pieces on the page, every result slot filled in 8 shots |
| CQ-CBW-01, CQ-CFS-01 | PASS (owner, 2026-12-24) | shot from the door side |
| CQ-GAP-02 | PASS (owner, 2026-12-24) | every hovered JEI entry shows its line once; no seasoning line on the seed |
| FBB-35 | PASS (owner, 2026-12-24) | rerun; missing texture with Fire 0 and with Fire 151 |
| CQ-FTW-01 | look PASS (owner, 2026-12-24) | camera in open lush cave air, water flowing; the item rule was wrong (Terralith's 2 moss carpets), corrected, not rerun |
| SQ-MELT-P2 | FAIL, needs a ruling | cost holds; speed and CPU share miss their limits (section 5) |

## 5. SQ-MELT-P2 numbers

Counts every 10 s after the heat is placed (`r1223sr2`); rate over the first 10 s, snow and ice together.

| Window | Snow | Ice | Melts per minute | Mean tick |
|---|---|---|---|---|
| G8 (scheduled, interval 100) | 367, 332, 307, 299, 295, 290 | 911, 875, 819, 802, 787, 779 | 426 | 21.2 ms |
| Control (random ticks only) | 365, 355, 337, 333, 321, 312 | 914, 855, 838, 817, 795, 781 | 414 | 21.2 ms |
| (a) chances 1.0 | 359, 339, 325, 317, 306, 299 | 886, 809, 770, 744, 729, 717 | 582 | 20.3 ms |
| (b) five times the random ticks | 341, 304, 290, 287, 281, 281 | 871, 778, 722, 701, 691, 682 | 780 | 28.1 ms |

JFR of the first run (`r1223s`), share of server samples: `onScheduledTick` 0.2 percent or less; `onRandomTick` 5.6 (G8), 6.4
(control), 7.4 (a), 11.6 (b) percent, about four fifths of it in `sourceTick`. Likely reason for the missing speed: most of the
targets are single layers, so the wait is for the first random tick that finds them, which both methods share. Not
tested. Options in TODO `performance-and-server #52`.

## 6. For the owner

- **Rulings:** SQ-MELT-P2 (above); wine and kegs in a chilly or colder place still read Normal beside one heat source; water in
  kegs and tanks still cools a sealed room, the keg's own included; AL-41 says a snow layer does not count, alcohol.md 10.13
  has snow layers in the cold tag.
- **Looks:** all seven passed (owner, 2026-12-24); the magenta of FBB-35 stays. The rulings above are answered in
  [scratch_run_2026-12-23b.md](scratch_run_2026-12-23b.md) sections 8 and 8.4.
- **In game after installing:** VB-76, AL-41, MND-30, KT-36, ST-305 (new chunks), the JEI Armor Trimming page.
- **Built, not installed:** `python3 tools/jarstamp.py pending`.
