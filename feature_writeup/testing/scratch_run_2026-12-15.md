<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2026-12-15 (r1215)

Owner request 2026-12-15: "execute scratch testing without any input on the stalest/never run client checks and most
recent changes. monitor system resources". No perf session (client rows). Results: `perf/runs/r1215/client/<batch>_res`.

## 1. Scope

- Newest change: [plan_curios_inventory.md](../plan_curios_inventory.md), new rows `batches/r1215/curios.qb` (CQ-CS-03 to -22, CQ-CMP-57 to -66).
- Client rows touched by changes since 2026-12-13 (`qlatest.py`) and r1214a's unrun client rows.
- Never-run client rows, then those last run by 2026-12-01, that the shared capture client can run (`perf/runs/r1215/client_list.txt`).
- Not taken: rows without driver steps, drafts, pair rows and rows that need their own launch settings (counts in section 4).

## 2. Jars

Installed pack plus the four built, not installed jars (Power Grid, Calendar, Elements, Loot), in the throwaway client only.
Distant Horizons dropped, client heap 6 GB.

## 3. Preflight and tool fixes

- `check_all.py --fast`: FAIL `comment_dates`, `iso_dates_docs`, `test_perf_gen`, `test_perf_hooks`; none touches these rows.
- `prep_srv.sh`: swap lines for Creative Elements and the current Creative Compat jar name (`generators-and-tests #75`, ruling R7).

## 4. Run notes

- 07:54 claimed; resource watch on. 08:00 client serving.
- 08:03 to 08:16 curios rows: 16 rows, text checks all pass after row fixes. BF-FIX CQ-CS-03, -18, CQ-CMP-57 to -64: a screen left open
  by the row before -> close step at the start; CQ-CMP-58: NumaRevive downs a survival player 30 s -> creative before
  `/kill`; CQ-CMP-60: Curios keeps the held stack on the cursor -> put it down before counting; CQ-CMP-64: aim at head and chest height.
- Finding, CQ-CMP-65: the backpack arrows work but are drawn almost black on the dimmed world, hard to see.
- 08:17 client list started.
- 09:00 launch 1 lost at batch 27 of 64 (CQ-EN-27): heap exhausted after 60 minutes and 3 extra resource reloads, old generation 99.7 %,
  full GCs back to back. Histogram in `perf/runs/r1215/client/oom1/`: 2.9 M Rhino `NativeJavaMethod` and 3.2 M `Method`
  objects, as if each reload keeps the scripts of the one before (suspect, not proven). Environment fix: new
  `tools/scratch_query/client_chunks.py`, a fresh client every 12 batches.
- 09:02 remaining 39 batches started with `client_chunks.py`. BF-FIX (agent triage of the first 27 batches, 17 rows queued in
  `perf/runs/r1215/rerun.txt`): eye set at floor height (CQ-FX-04, CQ-CIC-01, CQ-SHB-04; also FBB-33 to -38 and CQ-CB-01
  before their first run), removed item ids (CQ-SN-01, -02, CQ-TL-01, CQ-EF-03), the old Face slot (CQ-CS-08), `[surface]` now in the
  Creative Elements config (CQ-BR-02, -05, -06), command and log forms (CQ-ELB-01, CQ-CMP-42, CQ-CL-14), icicle aim (FBB-10b).
- Product findings so far: CQ-EF-01 removed effects Restfulness and Insomnia still found in JEI; CQ-AL-01 green tea says
  "Placeable on a coaster", against the alcohol writeup's AL-93.
- 09:17 launch 2 of the client (chunk launch 1) also lost, 15 minutes old: the third `/reload` of that client (CQ-JC-07 two, CQ-AV-08
  two) left the old generation at 99.5 % of 6 GB with 276 s of full GC. Same cause as 09:00. Per-reload growth is measured in its own launch (below).
- 09:30 CQ-ST-02 to -09 ran on the flat capture world by a planning fault of this run (the file wants a normal world, own launch):
  void, moved to `client/void/`. CQ-ST-15 to rerun. 09:41 client lost a third time (heap, after two `/reload`s).
- 10:02 second triage (agent): 25 rows repaired and queued. Shared causes: expects written with the read's name in front
  (`player_pos`, `held`, `effects`), which never match; eye height; NumaRevive before `/kill`. Also: the driver lowercases `press` names,
  so `key.togglePerspective` and `key.swapOffhand` never matched a key; rows now use Shift+V (the pack's camera key) and `f`.
- 10:27 main list done. Third triage: 6 rows repaired and queued. Void (`client/void/`): FBB-33 to -38, CQ-RPI-94 (wrong launch).
  The pack's camera key is Shift+V, not F5: rows corrected, camera rows requeued.
- 10:30 to 10:40 heap readings in a fresh client (live old generation after a forced full GC, 6 GB heap): 4258 MB with no reload, 4684 MB after one
  `/reload`, 5114 MB after two: about +430 MB each, not freed. Rhino `NativeJavaMethod` 5.6 M and `Method` 6.1 M objects after two
  (`client/histo_2reloads.txt`). Suspect: KubeJS server scripts of earlier reloads stay referenced (not traced to a holder).
- 10:45 third reading: 5555 MB after three `/reload`s (+441 MB). Growth is linear, about +430 MB per reload.
- 10:58 launches fbb1 to fbb4 (Frostbitten Backport alone) failed before the game started: the drop list named the devtools jar twice. Corrected copy queued after the reruns (`perf/runs/r1215/fbb.sh`). CQ-CMP-56b, CQ-CS-19, CQ-TO-03, CQ-TO-04: text checks pass, shots for the owner.
- 11:01 repaired rows started (`client_rerun/`), then the Frostbitten launches, then a second list (`client_rerun2/`).
- 11:04 final ruling (agent, partly rechecked) on 24 failed rows without a queued rerun:
  - Row fault, fixed and queued: CQ-GR-47 (40 armor is right, owner 2026-11-23; gear_tuning.md still says 36), CQ-TI-02, CQ-EN-27, CQ-SB-08.
  - Cannot run on this client: CQ-TT-04 (`paletteDemo`), CQ-BM-16, -17 (baby mob model settings), CQ-WL-12 (`/pbot` missing), CQ-CL-15 (driver caps the `/reload` wait at 601 ticks).
  - Likely product: CQ-EF-01, CQ-FO-76, CQ-SH-03, CQ-JC-08.
  - Unresolved: CQ-PA-03, CQ-FX-03, CQ-LB-02, CQ-MT-02, CQ-MT-03, CQ-MB-10, CQ-GR-50, CQ-CB-02, CSW-05, FBB-01b, CQ-JO-04 (its `/reload` ran and the client lived; the expected log lines never came).
- 11:38 first rerun list done (one launch retried: the client before it took longer to exit than the runner waits).
- Rerun list 1: LOOK 35, PASS 6, FAIL 17. Second faults, not fixed again: CQ-SHB-04 (bin used, no screen), CQ-VS-10, CQ-BR-05, CQ-STL-03, -04, CQ-CB-04,
  CQ-SB-07, CQ-EF-03, CQ-EX-02, FBB-10b (aim, position, timing or stale text; none proven to be the pack). CQ-CS-08 hit a harness read error here
  and passes in the curios batch. Confirmed again: CQ-AL-01, CQ-JC-04, CQ-WL-03. Open: CQ-WL-04, CQ-WL-14, CQ-YMB-11.
- 11:38 to 11:42 Frostbitten Backport alone (4 launches): FBB-33, CQ-FBB-33b, FBB-34, FBB-38 LOOK (text passes); FBB-37 FAIL at the target read (shots taken);
  FBB-35 and CQ-FBB-35b FAIL. Product bug, proven: `FBAssets.build()` reads `offline` and `localJar` before Forge loads the client config
  (fetch 11:40:38, config 11:40:48), so `offline = true` still downloads from Mojang; the retry row then had nothing to retry.
- Scope slip of this run: `creative-split #15` pins this flow until the owner asks for it; it was started as part of "never run client checks" without
  reading that row. Seven client rows ran, two launches downloaded the 26.4 client jar; no server row ran. Nothing more of it is run here.
- 11:46 second rerun list done; all client launches finished. Server drive r1215s chained.
- 11:46 second rerun list: CQ-SB-08 PASS, CQ-GR-47, CQ-TI-02, CQ-EN-27 LOOK. Rows with text-only looks judged from the logs: CQ-BR-01, CQ-CB-05, CQ-CC13-01, CQ-CMP-15,
  CQ-CMP-19, CQ-EF-05, CQ-FBB-33b PASS. Open finding: CQ-GR-48, with the air brake the glide loses speed (2.93 -> 0.47) but still climbs 49 blocks in 40 ticks, against the row's
  "does not climb" (a plain glide climbs 69).
- 11:46 server drive r1215s started; prep swapped in the Elements, Calendar and Loot builds (`generators-and-tests #75`).
- 12:27 server steps 1 to 4 on the current Elements build: CSW-25 PASS. SQ-PS15B-23 FAIL (adult cow bobs, nine other mobs right), SRM-40 FAIL (held snow stops at 7 of 8),
  BR-100 FAIL (4-layer pile takes no fall damage off a pig); the first two go to a builder by R9. Structure rows CQ-ST-01 to -13 chained after the drive on a normal world.
- 13:14 server steps 5 and 6: SQ-WGE-04b PASS; SQ-EFB-03 text checks pass, side look open; SQ-EFB-09 FAIL: snow passes, two badlands starts on foreign ground (watchtower on dirt,
  jungle outpost on dirt and gravel), and the known gravel ruin cluster in volcanic peaks (owner question from r1213b6).
- 13:37 server drive done. ST-240 not decided (one castle generated, kept; the row needs two). Structure client started on the drive's last world.
- 13:40 structure rows: CQ-ST-01 checks hold except a stale one (`[worldgen.mass_place]` moved to the Devtools config on 2026-11-17; row corrected, structure_tuning.md ST-33 still lists it).
- 14:30 structures client stopped by the runner: `/locate` runs on the server thread (31 to 120 s, the world stands still meanwhile), longer than the driver's 30 s command limit, and each miss then cost a 900 s wait. Rows read the `[locate]` log line now; CQ-ST-03 to -13 restarted on a clean copy of the world.
- 14:32 to 15:05 structure rows on the normal world. CQ-ST-09's only failed check is the driver's 30 s command limit on one locate. CQ-ST-03, -07, -08, -12 partly unanswered: a
  structure was not found within the pack's 120 s search, or no ground-match line came; not fixed a second time.

## 5. Results

Newest verdict per row; CQ-CS-08 counts by its curios run.

| Where | Rows | PASS | Text passes, owner look open | FAIL | Not answered |
|---|---|---|---|---|---|
| Client | 223 | 29 | 151 | 24 | 19 |
| Server (r1215s) | 8 | 2 | 1 | 4 | 1 |

- FAIL, client, pack fault likely or proven (9): CQ-AL-01, CQ-EF-01, CQ-FO-76, CQ-JC-04, CQ-JC-08, CQ-SH-03, CQ-WL-03, FBB-35, CQ-FBB-35b.
- FAIL, client, cause not proven (15): CQ-PA-03, CQ-FX-03, CQ-LB-02, CQ-MT-02, CQ-MT-03, CQ-MB-10, CQ-GR-50, CQ-CB-02, CSW-05, FBB-01b, CQ-JO-04, CQ-WL-04, CQ-WL-14,
  CQ-YMB-11, FBB-37.
- Not answered, client (19): second row fault CQ-SHB-04, CQ-VS-10, CQ-BR-05, CQ-STL-03, CQ-STL-04, CQ-CB-04, CQ-SB-07, CQ-EF-03, CQ-EX-02, FBB-10b; this client cannot run
  CQ-BM-16, CQ-BM-17, CQ-CL-15, CQ-TT-04, CQ-WL-12; structure not found CQ-ST-03, CQ-ST-07, CQ-ST-08, CQ-ST-12.
- FAIL, server: SQ-PS15B-23, SRM-40, BR-100, SQ-EFB-09. Not answered: ST-240.
- Owner looks: [scratch_run_2026-12-15_looks.md](scratch_run_2026-12-15_looks.md), one sheet per row.

## 6. Findings

New TODO rows: `performance-and-server #48` (heap per `/reload`), `creative-split #21` (offline setting ignored), `jei-coverage #40` to `#42`, `seasoning #38`, `alcohol #1`,
`wthit #20`, `generators-and-tests #78`. Logged on existing rows: `mod-integration #163` (SRM-40), `tooling/scratch-1115-follow-ups #23` (SQ-PS15B-23), `blockrunner #26` (BR-100),
`earth-fill #1` (SQ-EFB-09), `storage-and-item-loss #19` (arrow visibility).

Also: a Gear Tuning row for CQ-GR-48 (glide climbs with the air brake on); `locate #1` for `/locate` holding the server thread 20 to 120 s (known, locate.md LO-05). Old values, not corrected: in
gear_tuning.md (dragon set 36, now 40) and structure_tuning.md ST-33 (`[worldgen.mass_place]`).

## 7. Not run

Rows without driver steps (147), drafts (10), server and client pairs (9), CQ-ST-14 (owner flies), FBB-36 (needs a 26.4 client jar), CQ-RPI-94 (needs an old config), the rest of
the pinned flow `creative-split #15`.

## 8. Resources

No alert from the watch in seven hours. Lowest available memory about 1.8 GB, swap steady at 3.4 GB, disk 47 GB free at the start and 36 GB at the end. Four capture clients ran out
of heap (section 4).
