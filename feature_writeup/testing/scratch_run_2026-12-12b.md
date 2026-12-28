# Scratch run 2026-12-12b (r1212L): tests of the latest changes

Owner request 2026-12-12: build a scratch test list for the latest pack changes. It takes tests with no PASS, and tests
whose last PASS came before a change to their own system. The batch-fault fixer session ("Batch test fault fixes")
fixes its rows in the order the runner reaches them. The runner skips a group whose fix has not landed and comes back
to it later.

State: **list built, not run** (no boot asked for). The run starts when the owner asks (skill `scratch-test` part B).

## 1. Scope

Tool: `python3 tools/scratch_query/qlatest.py r1212L --likely perf/runs/r1212L/latest/prescreen_likely.txt
[--fixed perf/runs/r1212L/latest/bf_fixed.txt]` (selection rules in its docstring). Rerun it whenever fixes land: it
reorders, and it drops ids that passed in the meantime.

- **Baseline**: changes on or after 2026-12-10, the line r1212 already used for "up to date".
- **todo source**: open-tier TODO rows (Testing, In Progress, Bug) whose log shows a code change on or after the
  baseline (132 rows). Their test ids are taken unless they passed after the change day.
- **code source**: rows whose own narrow code mapping (at most 25 files, shared by at most 12 rows) holds a file
  changed since the baseline and since the row's last PASS. Wide or shared entries (whole jar trees, tag files mapped
  by 600 rows) are left out. With them, `qrun.py plan --check` marks 2,164 rows changed, nearly every row.
- **Not taken**: `hold` rows (a non-PASS with nothing changed since: a rerun repeats it). The r1212 rewrite list
  (scratch_run_2026-12-12.md 3.2) is in only where its row falls in scope. Ids named by a changed TODO row with no
  runnable batch row: 112 ids, `perf/runs/r1212L/latest/not_found.txt` (writeup-only tests: part A writes their rows
  before a later run).

Result (2026-12-12 21:55): **452 ids**: 367 server in 124 groups (about 15.2 h of drive), 85 client. 88 never run,
98 last not PASS, 266 stale PASS.

## 2. Files

All in `perf/runs/r1212L/latest/`: `ids.csv` (one line per id: order, group, kind, bf state, source, TODO row,
change day, last verdict, phase, file), `groups.csv` (a group is one rows-file section within one phase, with its
batch-fault ids and time estimate), `plan.json` (server drive plan in order), `client_ids.txt`, `bf_order.txt` (the
fixer's queue), `prescreen.txt` (`qprescreen.py --plan-json`: 29 likely findings on 12 rows, 75 risk, 229 stale).

## 3. Order

Phase order (run default 6): server (groups 1 to 98, 302 ids, about 9.5 h), worldgen (99 to 117, 50 ids, about
3.6 h), client (118 to 170, 85 ids, about 5.7 h, capture driver or pair after the drive), long (171 to 177, 15 ids,
about 2 h). Inside a phase, groups with no row waiting for a fix come first, cheapest per row first. Groups holding a
waiting row (bf_open: last BATCH-FAULT, not rewritten since; likely: a prescreen likely fault) come last in their
phase. This gives the fixer about 260 rows (about 10 h) of drive time before the first of its rows comes up. Inside
a group, the waiting rows run last.

Fixer queue, `bf_order.txt` (position in the run, id, state, group; earliest first):

| Pos | Id | State | Group | Batch |
|---|---|---|---|---|
| 261 | SQ-CS2-02 | bf_open | 82 | r1201d/rows/CS2.qb (superseded: retire) |
| 262 | SQ-RE-16 | bf_open | 83 | r1201d/rows/SSP.qb |
| 264 | SQ-CEN-03 | likely | 84 | r1201d/rows/CEN.qb (dead @@code) |
| 265 | SQ-EF-14 | bf_open | 85 | r1205/S1_effects.qb (needs a real client row) |
| 266 | SQ-IP-35 | bf_open | 86 | r1206/ip2.qb |
| 269, 270 | SQ-ELB-17, -18 | bf_open | 87 | r1206/shock.qb (fixed in r1212, rerun pending?) |
| 272 | SQ-SPF-51 | bf_open | 88 | r1201d/rows/SPF.qb |
| 273, 274 | SQ-CMP-28, -29 | likely | 89 | r1201d/rows/CMP.qb (dead @@code) |
| 285, 286 | FBB-04, FBB-09 | bf_open | 90 | r1206cs/fbb.qb |
| 287 | SQ-CMP-38 | likely | 91 | r1201d/rows/CMP.qb (dead @@code) |
| 291 | SQ-EDL-07 | likely | 92 | r1201d/rows/EN.qb (unloaded the_end 1600 64 0) |
| 292 | SQ-OM-01 | bf_open | 93 | r1203/w1_gameplay.qb |
| 293 | SQ-PTH-02 | bf_open | 94 | r1201d/rows/PTH.qb |
| 297 | SQ-NP-03 | likely | 95 | r1205/S1_portal.qb (unloaded) |
| 298 | SQ-SRM-19 | likely | 96 | r1205/S1_snow.qb (dead @@code) |
| 299 to 301 | SQ-CMP-43, -44, -45 | likely | 97 | r1201d/rows/CMP.qb (dead @@code) |
| 302 | SQ-SRM-06 | bf_open | 98 | r1201d/rows/SRM.qb (fixed in r1212, rerun pending?) |
| 344 | SQ-FBB-15b | likely | 116 | r1211/csw_new.qb (unloaded) |
| 351, 352 | CSW-54, -55 | bf_open | 117 | r1206cs/csw.qb (CSW-55 also an owner question) |
| 437 | YMB-09 | bf_open | 170 | r1204y/ymb_client.qb (client row) |
| 452 | SQ-EF-06 | likely | 177 | r1201d/rows/EF.qb (unloaded) |

The other r1212 3.2 rewrites (SQ-MELT-12, SQ-PS15B-*, SQ-FGD-12 to -14, CSW-07, CSW-22, ...) are outside this run's
scope. They come after this queue.

## 4. Fixer and runner protocol

- **Fixer**: works down `bf_order.txt` from the top. A fix follows run default 11 (row steps only, the documented
  behavior, `qrun.py lint FILE --rows ID` clean) and sets the row's `@reviewed` to the fix day. Then the fixer
  appends `ID` to `perf/runs/r1212L/latest/bf_fixed.txt`; a row retired with `@superseded` goes there too, as
  `ID retired`. A row it cannot fix goes to `bf_blocked.txt` as `ID cause`. It never edits a file whose drive step
  is running (`state.json` status `running`), and it messages the runner before any `@modset`, `@@phase`, `@group`
  or shared `@@prep` change.
- **Runner**: at drive start, it writes every id of each group that still has a waiting row missing from
  `bf_fixed.txt` into `perf/runs/r1212L/drive/skip.txt`, and the same ids into `comeback.txt`. At each check-in it
  removes from `skip.txt` the groups whose waiting rows are all fixed now (the drive reads `skip.txt` at each step
  start). At the end of the server phase, and again at the end of the drive, it runs the groups in `comeback.txt` that
  are fixed by then (`qrerun.py comeback.txt`, drive `r1212Lr`). Groups still unfixed at the end are deferred and named
  in the hand-over. A blocked row skips only itself; the rest of its group runs.

## 5. Run notes

- 2026-12-12 21:55 list built (qlatest.py r1212L), prescreen run, fixer queue sent to the "Batch test fault fixes"
  session. No boot.
- 2026-12-12 22:10 fixer reply: SQ-CS2-02, SQ-EF-14 retired (EF-14 replaced by client row CQ-EF-06, r1205/C3_movement.qb);
  SQ-IP-35, SQ-SPF-51, SQ-OM-01, SQ-PTH-02 fixed (@reviewed 2026-12-12); 18 more r1206/ip2.qb rows had IP-35's floor
  fill fixed (y -65 -> -64); CSW-54, -55 in progress. The fixer does not take the other ids (outside its request). They
  go to the runner's preflight (B1 prescreen, run default 11): the 12 likely rows (dead @@code is metadata only,
  unloaded coordinates need a forceload); SQ-ELB-17, -18, FBB-04, SQ-SRM-06 were fixed in r1212 (3.1) and only need
  the rerun; SQ-RE-16, FBB-09 need a fix or deferral; YMB-09 runs in the client block. List rebuilt with `--fixed`:
  9 bf_open, 12 likely, 10 bf_fixed.
- 2026-12-12 22:30 owner widened the fixer's scope to the whole r1212L queue; the fixer accepted (three agents). Fixed
  since: CSW-54, -55, SQ-FGD-12 to -14, SQ-META31-03, SQ-W4W-02. List rebuilt: 463 ids (378 server in 128 groups,
  about 16.3 h; 85 client), 11 bf_open, 12 likely, 16 bf_fixed. RD.qb section 1 has a new group-B `@@prep B: run`
  (writes ten fixed-biome `zztest` dimension files): it does reach r1212L, whose group-B step of that section runs
  SQ-FGD-12, SQ-LE-06, SQ-WCD-01 and SQ-DW-03 (long). The extra dimensions only add boot time for the other three;
  check the boot log of that step for dimension load errors.
- 2026-12-12 22:40 (batch-fault fixer, generators-and-tests #69): row-level `@modset` change on SQ-CMP-43 (CMP.qb
  section 10): now `cpp_chain compat +creativeelements-* +geckolib-forge-*`, because the BlockRunner tiers and
  `creativecompat:sinking` are filled by Creative Elements' `surface_tags.js` since the 2026-12-06 split (empty
  without it). Section `@@code` lines re-pointed to Creative Elements in CEN.qb section 1 and CMP.qb sections 4, 5
  and 10 (paths only). `qlint.py` now reads `pbot spawn ... DIM` and `dim=` as the line's dimension and skips
  `locate` origins in the unloaded check (false "likely unloaded" on SQ-EDL-07, SQ-EF-06, SQ-FBB-15b).
- 2026-12-12 21:57 runner session started (unattended, skill `scratch-test` part B); session role `test`; RUNNER.md
  claimed 22:05.
- 2026-12-12 22:02 B1 preflight: `check_all.py --fast` 72 run, 1 FAIL `comment_dates` (2 dated comment sentences in
  `feature_writeup/renders/dragon_brew/build_dragon_brew.py:18` and `tools/test_frostbitten_assets.sh:4`, other
  sessions' files; not run tooling, finding for the hand-over); `game_jvms.sh` empty; `jarstamp.py pending` 0 built,
  not installed. Disk 24 GB free; `qclean.py --old --apply --need 40` freed 1.9 GB (26 GB free). Drive steps here are
  about 0.1 GB each and the timer trims finished steps, so 26 GB covers the run; `--all` not run.
- 2026-12-12 22:04 jar snapshot: a throwaway prep (no boot) pinned 23 own jars (creativecalendar build 21:22 swapped
  in, the rest the installed ones); copied to `perf/runs/r1212L/jars/` (sha1 list `SHA1.txt`); every drive of this run
  starts with `OVERRIDEJARS` = those 23 paths (`perf/runs/r1212L/override_jars.txt`). No perf session (targeted
  latest-changes run, as r1212).
- 2026-12-12 22:04 list rebuilt (`qlatest.py r1212L --likely ... --fixed ...`): **488 ids**, 401 server in 133 groups
  (about 17.2 h), 87 client; never 98, notpass 109, stale 281; bf_open 5, likely 0, bf_fixed 35. Fixer had 31 ids in
  `bf_fixed.txt` and 1 in `bf_blocked.txt` (SQ-SRM-06: ice half has 1-in-3 odds, needs 16 ice blocks in a chunk).
  `qprescreen.py --plan-json`: 122 steps, 0 likely, 87 risk, 228 stale (prescreen.txt).
- 2026-12-12 22:05 skip and come back: `drive/skip.txt` 11 ids: groups 104 (MELT.qb section 3: SQ-MELT-12), 106
  (PS15B.qb section 1: SQ-PS15B-09 to -11), 126 (csw.qb section 5: CSW-36, -43, -61, -62, -07, -22), plus SQ-SRM-06
  (blocked, skips only itself); `latest/comeback.txt` the 10 group ids. Same skip.txt copied to the rehearsal drive.
- 2026-12-12 22:05 rehearsal drive **r1212Lreh** started (`qrehearse.py`: 74 of 401 rows in 46 sections, never-PASS
  rows under 5 min), user unit `r1212Lreh-drive`, timer `scratch-check-r1212Lreh`.
- 2026-12-12 22:05 first start of r1212Lreh refused by its own claim check (`Run:` must name the drive id); claim's
  `Run:` set to r1212Lreh. Fixer message 22:05: SQ-SRM-06, SQ-CMP-24, -05, CQ-YMB-11 fixed; planner fix d51666fa8
  (22:05, after the 22:04 list). List rebuilt 22:06: **498 ids**, 406 server in 135 groups (about 17.4 h), 92 client;
  bf_open 4. Added BR-107, BR-108, SQ-CMP-03, SRM-16, YMB-08; of the 37 moved-row ids in `moved_rows_check.txt` only
  SQ-SRM-06 is in qlatest's scope. Prescreen 124 steps, 0 likely. Skip 10 ids: groups 107 (MELT.qb 3), 108 (PS15B.qb
  1), 128 (csw.qb 5); comeback.txt the same 10.
- 2026-12-12 22:07 rehearsal drive **r1212Lreh** started: 76 of 406 rows in 47 sections, ETA about 02:21; step 1's
  23 own jars checked against the snapshot sha1s (all match).
- 2026-12-12 22:10 fixer: SQ-MELT-12, SQ-PS15B-09, -10, CSW-07, -22 fixed (3f9bdcc1a, in bf_fixed.txt). Every skipped
  group is fixed: skip.txt emptied (r1212L and r1212Lreh), comeback.txt empty. The timer's first event (DRIVER-DEAD
  pid 638720) was the refused 22:05 start, not the running driver.
- 2026-12-12 22:12 list session (b347767aa) wrote 31 never-run rows in `tools/scratch_query/batches/r1212L/`. Taken as
  suggested: drive r1212Lreh2 (`new_rows.plan.rehearse.json`, 16 rows, 6 sections, about 50 min) right after
  r1212Lreh; the 8 rows of `new_rows.main.plan.json` go after the last row of their own phase in the r1212L plan
  (merged before that drive starts); the 7 ids of `new_rows.client.txt` after client_ids.txt in the client block.
- 2026-12-13 00:03 r1212Lreh finished 47/47 (about 2 h, ETA was 02:21). Raw: PASS 32, LOOK 18, FAIL 17, HARNESS 4
  (71 rows; PS15B.qb section 1 ran 0 rows). Disk 22 GB.
- 2026-12-13 00:04 drive **r1212Lreh2** started (new rows, 6 steps, 16 rows). 10 of its 16 ids already ran in
  r1212Lreh (the 22:06 rebuild took them in): BR-107, -108, SQ-ELB-46 to -48, PL-12, -13, -16, -17, -18 went to its
  skip.txt (step 1 had already started and runs as planned). New only: SQ-CSW-211, -212, MS-27, -29, -31, -34.
- 2026-12-13 00:06 three scratch-judge agents judge r1212Lreh (slices s00-s15, s16-s26, s28-s45).
- 2026-12-13 00:10 RD.qb section 1 group B prep check (r1212Lreh s05, SQ-WCD-01): ten `zztest` dimension files
  written, each initialized at boot (`Global portal storage initialized zztest:...`), no dimension load error; the
  only ERROR is Immersive Portals' usual duplicate codec line (third party, every boot).
- 2026-12-13 00:14 judge slice 2 (s16-s26): PASS 9, FAIL product 2 (SQ-ELB-32 known electrified-blocks #15;
  SQ-AL-20 new: keg 2 blocks from a running air compressor stays FermentTime 0, coke oven and heater kegs ferment),
  HARNESS 2 (BR-99, BR-100, known blockrunner #33), OWNER 2 (BR-103, BR-104 need a client jump / fall check),
  BATCH-FAULT 1 (PF-124: `@needs PF-43` not pulled in by qrehearse, states files missing; PF-43 + PF-124 on
  `perf/runs/r1212L/rerun.txt`). Tooling gap: qrehearse.py drops a row's `@needs` setup row.
- 2026-12-13 00:14 judge slice 1 (s00-s15): PASS 3 (SQ-RW-23, SQ-FO-21, CSW-45), FAIL product 6: SQ-W3D-13 and
  SQ-WCD-01 (removed feature `minecraft:rubber_tree_placement` still in 23 biomes; W3D-13 also reads 29 drop pools
  where row and MND-42 say 27), SQ-NE-08 (known incubation-nests #1), SQ-RPI-110 (Lava Walker bot stands on the pool
  floor y -59, effect applied; new), CSW-04 (known temperature #41), SQ-HTD-05 (ghast tentacles still drop, 60 from
  10 kills; related hostile-delight #9). BATCH-FAULT 2, fixed:
  BF-FIX SQ-FO-26: `cdevtest food` shows no flavor effects (applied at the eat event) -> garlic popcorn eat step and a
  `player effects` check (r1205/S3_b_play.qb); rerun queued.
  BF-FIX CMP-54: risen stray walked off its corpse spot before the radius-1 read -> radius-24 entities read
  (r1206cs/drift.qb); rerun queued.
- 2026-12-13 00:14 judge slice 3 (s28-s45): PASS 10, BATCH-FAULT 11, product FAIL 0. Fixed (rerun queued):
  BF-FIX BR-108: section difficulty peaceful despawned the summoned mobs -> `difficulty easy` around the kills (r1212L/BR.qb).
  BF-FIX SQ-ELB-47: regex `Amplifier:1b` vs log `Amplifier: 1b` -> `Amplifier: ?1b` (r1212L/SE.qb).
  BF-FIX PL-12: stew take-back filled the empty hand -> popsicle clicked first (r1212L/placeable_food.qb).
  BF-FIX PL-13: hamburgers plate one per plate (SimplePlatedFoodBlock max 1) -> three cabbage rolls, `stacks=3`
  (r1212L/placeable_food.qb; the writeup says hamburgers: owner question).
  BF-FIX SQ-NP-02: stale 1 x 1 expectation -> no portal, per the 2026-12-10 ruling NP-06 (r1205/S1_portal.qb).
  BF-FIX SQ-SRM-06: baselines read 246/247 of 256 just after the fill -> `n=2[0-5]\d` (r1203/w1_gameplay.qb).
  Not simple, deferred (r1212L skip.txt): SQ-NP-01 (fake player cannot cross a portal), BR-107 (perfBot fall
  distance), SQ-ELB-48 (NumaRevive downs instead of killing; needs a row `@modset` dropping numarevive, asked of the
  list session). PF-124 skipped in the main drive, runs with PF-43 from rerun.txt.
- 2026-12-13 00:14 rehearsal 1 totals (71 rows): PASS 32 + 22 judged = 54 incl. owner/known, product FAIL 8
  (CSW-04, SQ-AL-20, SQ-ELB-32, SQ-HTD-05, SQ-NE-08, SQ-RPI-110, SQ-W3D-13, SQ-WCD-01), HARNESS 2 (BR-99, -100,
  blockrunner #33), OWNER 2 (BR-103, -104), BATCH-FAULT 14 (9 fixed in-run, 4 deferred, PF-124 needs PF-43).
  `qrehearse.py --rest r1212Lreh`: 349 of 406 rows in 110 sections; the 8 rows of `new_rows.main.plan.json` placed
  after the last row of their phase (all 8 were already in the rest plan from the 22:06 rebuild) ->
  `latest/plan.main.json`, 356 rows (server 280, worldgen 59, long 17). The 9 fixed batch-fault rows run inside it.
- 2026-12-13 00:14 list session changed and committed SQ-ELB-48 (row `@modset nonumarevive`, own step) and BR-107 (cows drop, health within 0.5); skips lifted. It also committed the judge fixes in r1212L/BR.qb, SE.qb, placeable_food.qb.
- 2026-12-13 00:15 long drive **r1212L** started: `latest/plan.main.json`, 140 steps, 360 rows (sections bring
  their lower-boot rows along), drive ETA 19:30; disk 24.6 GB after `qclean --old` (2.8 GB). r1212Lreh2 finished
  00:12 (6/6): MS-27, -29, -34 PASS; BR-107, -108 ran there on their old versions (skip came after step 1 started;
  the fixed rows run in r1212L).
- 2026-12-13 00:16 r1212Lreh2 judged: MS-31 PASS (8 of 10 outposts hold allays, above the 4 to 5 the @pass text
  expects; weight 3 applied). BF-FIX SQ-CSW-211: cave-entry shell counted the `_readme` key -> skip `_` keys; BF-FIX
  SQ-CSW-212: reject regex matched the expected ice_hot 17.5 -> reject removed, the relation shell asserts values
  (both r1212L/CS.qb). `rerun.txt` trimmed to the rows the main drive does not run: PF-43, PF-124, SQ-CSW-211, -212
  (the other 9 fixed rows are in plan.main.json).
- 2026-12-13 03:48 check-in (owner asked status): r1212L 68/140 steps done, step 69 crops.qb section 1 group B
  running; no timer event; disk 17 GB. Raw on steps 1 to 68: PASS 113, LOOK 68, FAIL 11, HARNESS 5. Three
  scratch-judge agents judge s00-s30, s31-s49, s50-s67.
- 2026-12-13 03:51 judge slice B (r1212L s31-s49): PASS 47, product FAIL 4: SQ-AL-16 (keg with full slot 8 no
  longer overflows to slot 7 and a stalled keg does not resume; passed r1209ff; suspect e364c6f30 keg heat
  checkpoints, KegBlockEntity.java; new), CMP-54 (risen stray wears a Wardrobe fletchers_hat_helmet; r1212w6 read it
  bare, random spawn equipment; new), CSW-40 and CSW-67 (known Hearth lit=false, mod-integration #127). SQ-FO-26
  PASS after the in-run fix. Owner questions: SQ-CP-05 salmon/cod half moot (CP-31 removed the items); SQ-OXD-08 has
  no self-ticking oxidizing target.
- 2026-12-13 03:55 judge slice C (r1212L s50-s67): PASS 46, product FAIL 0, HARNESS 3 known (BR-99, -100
  blockrunner #33; SRM-05 walk ratios 0.80/0.76/0.72), LOOK 1 owner (SQ-MG-20 JEI search). BATCH-FAULT 9, fixed
  (rerun.txt): BF-FIX SQ-IP-19 stale sink-to-floor -> P8 surface rest (r1201d/rows/IP.qb); BF-FIX SQ-OXD-13 reject
  regex hit Quark glass splashing -> narrowed (OXD.qb); BF-FIX SQ-OXD-06 retired key keepStageOnBreak -> breakDrops
  (OXD.qb); BF-FIX SQ-STC-01, -02 plains now TEMPERATE since 8894f4661 (GFB.qb); BF-FIX SQ-DDP-08 bot picked the
  dropped plate up -> read the bot inventory (r1205/C2_display.qb). **Deferred**: blockcut group PF-43, PF-44,
  PF-123, PF-124: boot 1 needs the pruned Workspace copy (level ws) on the installed old Creative Common (NOSWAP),
  which a drive step does not prepare (hand run as r1211w2, perf/runs/r1211w2/bc_run2.txt, or a drive prep: tooling
  question for the hand-over). PF-43, PF-124 dropped from rerun.txt.
- 2026-12-13 03:56 judge slice A (r1212L s00-s30): 41 open rows -> PASS 37, product FAIL 1 (SQ-INV-02:
  startup prints `[stack_sizes] no item_dict key for: hanging_sign_rose` since the 2026-12-11 rose-wood cut; new),
  BATCH-FAULT 2 fixed: BF-FIX SQ-RFX-28 stale config path -> creativeelements-common.toml (r1201d/rows/RFX.qb); BF-FIX
  SQ-VP-02 look asked for an rdetail the row never ran -> rdetail step added (RD.qb); SQ-LE-00 PASS, its grep updated
  to the reworded `[jeiRemove] N removed items registered` line (RD.qb). Owner questions: SQ-FO-01 canned sources
  352 (358 in r1208fr); stale @pass bounds in SQ-CMG-01 and SQ-LE-00.
- Steps 1 to 68 judged in full: about 245 rows; product FAILs SQ-AL-16, CMP-54, SQ-INV-02 new, CSW-40, -67 known;
  17 batch faults fixed in-run (rerun.txt 10 ids at the server-phase end), blockcut group deferred.
- RD.qb fixes (SQ-VP-02, SQ-LE-00) left uncommitted: the file also holds another session's uncommitted edits.
- 2026-12-13 08:02 check-in (owner asked status): r1212L 118/140 steps done, step 121 running; disk 13 GB. Steps 110
  (EFB.qb 1/2) and 120 (WGE.qb 0/8) incomplete: qrun ran nothing for 9 rows. Cause (environment, run default 1):
  headers in the form `## SQ-WGE-00 (all)` (no `|`) parse as id `SQ-WGE-00 (all)`, so `--rows SQ-WGE-00` matches
  nothing; qlatest's bare-id aliases (b347767aa) planned them anyway. Bare `## ID` headers parse fine. Also hits
  pending steps 136 (EFB.qb, 4 rows) and 137 (WGE.qb, 5 rows).
- 2026-12-13 08:05 BF-FIX header form: EFB.qb 21 headers `## ID (note)` -> `## ID | (note)` (lint 0 E, dry selects
  all 5 planned rows); SQ-EFB-14 to rerun.txt. WGE.qb (25 headers, holds another session's uncommitted 2026-12-12
  waystone-threshold edit, untouched) waits until step 121, a WGE.qb step, ends.
- 2026-12-13 08:15 step 121 ended; BF-FIX header form in WGE.qb: 25 headers -> `## ID | (note)` (only header lines changed; lint 0 E; dry selects all 13 planned rows incl. pending step 137). The 8 rows of step 120 added to rerun.txt (19 ids). Tooling follow-up for the hand-over: qrun should accept `## ID (note)` or qrowlint should flag it, since qlatest aliases bare ids.
- 2026-12-13 10:08 disk 9.5 GB free (step 129 running); qclean --old freed 0 (live runs protected); by-hand step 3: deleted srv/ data except logs and crash-reports of r1212Lreh, r1212Lreh2 and r1212L s00-s67 (all judged), list perf/runs/r1212L/cleanup_2026-12-13.txt; 9.5 -> 15 GB.
- 2026-12-13 10:09 committed bd3b3e620 (EFB/WGE header fixes, WGE header hunks only; the waystone edit stays unstaged). Judge agents started on s68-s98 and s99-s128; drive at step 129 (csw.qb section 5), 11 steps left.
- 2026-12-13 10:16 note: drive folder sNN = step NN+1 (step 129 runs in s128). Judge slice E (s99-s127, steps 100-128): PASS 31, FAIL 6 (+2 shown HARNESS whose LOOK is FAIL), BATCH-FAULT 7, OWNER 4, HARNESS 2. Product FAIL new: SQ-MELT-12 (blue ice by Nether lava never melts, randomtick changed=0; melting.md), CSW-56 (villagers wear helmets, pass says none; MobTemperature villager gear), SQ-FGD-13 (only morel colonies, 3 in 8640 chunks; mushroom_spawns.json). Known: SQ-NE-01 (incubation-nests #1), MS-28 (mob-spawns #1), CWG-13 (biomes #23), CR-119 (wild-crops #19), CSW-55 (temperature #110). BF-FIX (queued): SQ-IP-16 (pack_paths copy, IP.qb), SQ-WGE-13 (awk field $(NF-2), WGE.qb line 737), CSW-54 (waitlog before FS capture, csw.qb). Runner tool fix: tools/scratch_query/zpth_probe.js lines 158-161 class package creativecompat -> creativeelements (classes moved), SQ-PS15B-11 queued. Unfixed BF: SQ-PS15B-10 (second fault: Frostbitten present with powderSnow toggled false; possible product), SQ-TER-04 (ruin_cluster no satellite fitted at that spot), CSW-15 (c15c chameleon not found 6 s after summon). Owner questions: SQ-NSM-08 (657 creativeengineering: refs in level.dat vs pass 0), CWG-12 drift shares 0.64-0.69 vs 1/8-1/12, SQ-FGD-12 mushroom_fields huge forms 22 percent, SRM-26 and SQ-SCAT-06 rows do not read what the pass names. rerun.txt 26 ids.
- 2026-12-13 10:16 judge slice D (s68-s98, steps 69-99; folders 85/87/89 absent): PASS 58, product FAIL 5 (BR-108 verdict file still HARNESS since --reclassify cannot set FAIL; runner records it as FAIL here), BATCH-FAULT 5. Product FAIL: BR-108 (zombie stays at y -60.0 in the powder-snow hole, stray fine; SnowPileMotion, blockrunner #36; bound may ignore the 0.25x walk, blockrunner #27), CMP-55 (risen stray dressed: leather leggings, top hat; same cause as CMP-54, mob-clothes commits 2f6e03373/5ced90550), PL-13 (stew lost with a full inventory, no item dropped; PlacedFoodPickup.java giveItemToPlayer; same in r1212Lreh s30; new), SQ-MELT-06 (snow 4 blocks from a sconce did not melt; passed r1201d 2026-12-02; new regression), FBB-05 (husk and drowned not converted in powder snow; passed r1211w3d; suspect freeze-immune clothing from the mob-clothes commits; new regression). BF-FIX (queued): SQ-PS15-27 (randomTickSpeed 0 around probe, PS15.qb), BR-107 (integer entity positions, r1212L/BR.qb), SQ-ELB-48 (each line read after its own cast, r1212L/SE.qb), FBB-07 (regex (_stonecutting)?, fbb.qb). Unfixed: FBB-06 (stale: icicle now immersive_weathering:icicle, +2.5 damage, 8 uses; row needs a rewrite). Owner questions: BR-108 tick bound; FBB-06 values; SQ-BREED-03 control hive passed loosely. rerun.txt 27 ids.
- 2026-12-13 10:29 PRODUCT FAIL (new, server hang): step 129 (s128, csw.qb section 5) stalled in CSW-43 from 09:52 (server log silent; r1212w6 took 17 min for the same tickwarp 72000). Two jcmd thread dumps 5 s apart, identical: Server thread parked in ServerChunkCache.getChunk <- Level.getBiome <- SeasonTypes.resolve (creativecalendar, SeasonTypes.java:490) <- UndeadClothes.onJoin (creativeelements, UndeadClothes.java:36) <- PersistentEntitySectionManager.addEntity <- ChunkMap post-load of a chunk's saved entities. A biome read for an undead mob joining during chunk promotion asks for a chunk the server thread itself must load: deadlock. Came with the mob-clothes commits 2f6e03373 / 5ced90550 (UndeadClothes.java). Dump saved: perf/runs/r1212L/s128_res/server_thread_dump_csw43.txt. Killed own server pid 1804727 at 10:27 (stall ladder); the drive marked step 129 incomplete (CSW-36, -07, -22 ran) and went on to step 130 at 10:28. CSW-43, CSW-61, CSW-62 added to rerun.txt (CSW-43 rerun once; a second hang defers it). Any remaining step can hit the same hang when a chunk with undead loads; stall watch stays on.
- 2026-12-13 12:19 second UndeadClothes deadlock: step 138 (s137, EF.qb, SQ-EF-06), log silent from 12:05; same stack (UndeadClothes.onJoin:36 -> SeasonTypes.resolve -> getBiome -> getChunk inside chunk entity post-load). Dump perf/runs/r1212L/s137_res/server_thread_dump_ef06.txt. Killed own pid 1925760, SQ-EF-06 added to rerun.txt (31 ids). No config key gates UndeadClothes (the dressed list is hard-coded in MobRules.undeadDresses), so no srv-only workaround; each hang costs one stall-watch cycle. The event check (loadedFromDisk) does not cover entities added at chunk post-load from worldgen.
- 2026-12-13 12:36 owner ruling: no client block this run. Finish the server drive and the rerun of fixed batch faults (r1212Lr), then the write-up and hand-over. Client ids stay open for a later run.
- 2026-12-13 12:54 third UndeadClothes deadlock: step 140 (s139, ST.qb, ST-240), log silent from 12:39, same stack; dump perf/runs/r1212L/s139_res/server_thread_dump_st240.txt; killed own pid 1952542; ST-240 added to rerun.txt.
- 2026-12-13 12:57 r1212L main drive ended 12:55: 137/140 steps done, incomplete 110 and 120 (header form, rows queued) and 129 (deadlock); 138 and 140 lost their only row to the deadlock (queued). bf_fixed.txt unchanged since 2026-12-12 22:07 (before the drive), comeback.txt empty. Tool fix: tools/scratch_query/qrerun.py index() now never lets a superseded copy hide a live row (SALT.qb's superseded SQ-EF-06 run-log copy hid EF.qb's row). rerun.txt 32 ids -> perf/runs/r1212L/rerun.plan.json 28 rows / 20 steps (SQ-WGE-03b, -06b, -08, -15 left out: superseded; qlatest planned them, a tooling note for #70). qprescreen 0 likely. RUNNER.md re-claimed (Run: r1212Lr). Rerun drive r1212Lr started (unit r1212Lr-drive, OVERRIDEJARS = the run's jar snapshot), timer scratch-check-r1212Lr. Judge agent on s128-s139 (steps 129-140). Client block dropped (owner ruling above).
- 2026-12-13 12:58 TODO row temperature #113 added (high): the UndeadClothes deadlock.
- 2026-12-13 13:05 judge slice F (s128-s139, steps 129-140; 27 rows): PASS 11 (CSW-07, SQ-FBB-211, SQ-GFB-01/-02/-04, SQ-STC-01/-02, SQ-HRU-01, SQ-DW-03, SQ-SCAT-08, SQ-LOOT-09), product FAIL 0, BATCH-FAULT 12, not-run 4 (deadlock: CSW-36, CSW-43, SQ-EF-06, ST-240). CSW-36 is the step-129 deadlock trigger: server silent from 09:51:55, right after its 6286-block snowy_plains locate and far forceload; its rerun may hang again. Second header-form effect: the old `## ID (note)` header also made the drive read those rows' `@group B` as group A, so SQ-EFB-03/-04/-08/-21 and SQ-WGE-01b/-04b/-05b/-11/-14 ran on a flat world (s135, s136, planned before bd3b3e620): rerun only. BF-FIX: MS-30 (barrier roof passes skylight -> time set midnight before the covered read), MS-35 (@group A -> B; End locate needs the normal world, as ST-80), r1212L/MS.qb. Unfixed: CSW-22 (located lush_caves point stores terralith:cave/deep_caves; sampling needs a redesign). rerun2.txt 12 ids -> perf/runs/r1212L/rerun2.plan.json (5 steps), driven as r1212Lr2 after r1212Lr.
- 2026-12-13 14:15 owner ruling: fix the deadlock by dressing after the chunks are generated. Done in UndeadClothes.java (join only marks and queues; level tick END dresses the queued mobs whose chunk is loaded; mark survives a save) plus the listener in CreativeElements.java; temperature #113 -> Testing. Built creativeelements-1.0.0.jar, not installed in mods/ (run rule). Test route: perf/runs/r1212L/jars_fix = the run's snapshot with only that jar swapped (SHA1.txt), OVERRIDEJARS list perf/runs/r1212L/override_jars_fix.txt. r1212Lr keeps the old snapshot and skips CSW-43, -61, -62, SQ-EF-06, ST-240 (its drive/skip.txt); those plus CSW-36 (trigger) run in r1212Lr2 on jars_fix. rerun2.txt 17 ids -> rerun2.plan.json 17 rows / 7 steps. check_all --fast --changed: my dated comment fixed; remaining FAILs are other sessions' (comment_dates in build_dragon_brew.py and test_frostbitten_assets.sh, iso_dates_docs and test_lines in todo.csv owner lines, test_perf_gen).
- 2026-12-13 14:19 r1212Lr done 14:19 (21/21; CSW-43, -61, -62, SQ-EF-06, ST-240 skipped to r1212Lr2). RUNNER.md Run: r1212Lr2. r1212Lr2 started (unit r1212Lr2-drive, OVERRIDEJARS = override_jars_fix.txt), timer scratch-check-r1212Lr2.
- 2026-12-13 14:22 r1212Lr2 start refused twice (14:19, 14:20): 'a game JVM is up'. The JVMs were another session's single-file perf parses (java PerfParse.java ..., seconds each, cwd instance root), not games. Tool fix: tools/scratch_query/game_jvms.sh skips single-file source launches (java X.java). Third start: unit r1212Lr2-drive3.
- 2026-12-13 14:28 judge r1212Lr (21 steps, 23 rows): PASS 15 (SQ-STC-01/-02, SQ-OXD-06/-13, FBB-07, SQ-CSW-211/-212, SQ-ELB-48, SQ-WGE-10, SQ-IP-19, SQ-PS15-27, SQ-VP-02, SQ-RFX-28, SQ-IP-16, SQ-WGE-13), FAIL 1 (SQ-WGE-00: configs_edited/root_config/creativeworldgen-common.toml lacks the 58-line [worldgen.snow_drifts] section the jar now writes; stale backup, conventions #40, biomes #18/#19), OWNER 1 (SQ-WGE-06d piece lists), BATCH-FAULT 6 deferred after one in-run fix each: SQ-PS15B-11 (probe works now; bare-feet pass-through -0.094 and y -59.75 vs LOOK -0.343 / -60.0: stale numbers after the snow-walk commits or a regression), SQ-DDP-08 (plate not picked up yet at the inventory read; product looks fine), BR-107 (fill over the 32768 limit; 0 cows at radius 3), SQ-EFB-14 (no lines after the capture; commands not delivered?), SQ-WGE-12 (capture D unset though the locate line is in the log; qrun capture after restart+waitlog), CSW-54 (elementstemp reply printed before the waitlog started).

## 6. Hand-over (B6)

Written 2026-12-13 at the owner's wrap-up call. Drives: rehearsals r1212Lreh (47 steps) and r1212Lreh2 (6), main drive r1212L (140 steps, 2026-12-13 00:15 to 12:55), rerun r1212Lr (21 steps, done 14:19). Rerun r1212Lr2 (17 rows, deadlock fix check on the fixed Creative Elements jar) was stopped at the owner's finish-up call during its first step: 6.7. Client block dropped by the owner (2026-12-13); no client or shot rows ran.

### 6.1 Counts (latest verdict per row, 410 rows)

| Verdict | Rows |
|---|---|
| PASS | 341 |
| Product FAIL | 27 (24 FAIL, plus BR-108, CR-119, CWG-13 whose verdict file reads HARNESS because the shell exits 1 but whose LOOK is FAIL) |
| HARNESS (tooling) | 3: BR-99, BR-100, SRM-05 (blockrunner #33) |
| OWNER | 7: BR-103, BR-104 (need a client), CWG-12, SQ-FGD-12, SQ-NSM-08, SQ-WGE-06d, SRM-26 |
| LOOK left | 1: SQ-MG-20 (owner JEI check) |
| BATCH-FAULT, in r1212Lr2 | 11: MS-30, MS-35, SQ-EFB-03, -04, -08, -21, SQ-WGE-01b, -04b, -05b, -11, -14 |
| BATCH-FAULT, deferred | 16 (6.3) |
| Not run (deadlock), in r1212Lr2 | 4 + 2: CSW-36, CSW-43, SQ-EF-06, ST-240, CSW-61, CSW-62 |

### 6.2 Product FAILs (one line each; rows in todo.csv after the write-back)

- Server deadlock, UndeadClothes.onJoin reads the biome during chunk promotion (three hangs: steps 129, 138, 140). Fixed this session by owner ruling (dressing moved to the level tick), temperature #113, commit 41f7027a0; jar built, not installed; check in r1212Lr2.
- CMP-54, CMP-55: risen strays spawn dressed (mob-clothes commits 2f6e03373 / 5ced90550).
- FBB-05: husk and drowned no longer convert in powder snow (passed 2026-12-11; suspect the same clothing as freeze-immune armor).
- SQ-MELT-06: a sconce no longer melts snow 4 blocks away (passed 2026-12-02).
- SQ-MELT-12: blue ice next to Nether lava never melts (randomtick changed=0).
- SQ-AL-16: keg overflow and resume regression (suspect KegBlockEntity.java, e364c6f30). SQ-AL-20: compressor keg (rerun with a longer wait suggested).
- PL-13: stew taken from a placed food with a full inventory is lost, no item drops (PlacedFoodPickup.java giveItemToPlayer).
- CSW-56: villagers wear helmets; the pass says none.
- SQ-FGD-13: only morel mushroom colonies generate, 3 in 8640 chunks.
- SQ-WCD-01, SQ-W3D-13: rubber_tree_placement in 23 biomes; W3D-13 also 29 vs 27 drop pools.
- SQ-RPI-110: Lava Walker bot stands on the pool floor.
- SQ-HTD-05: ghast tentacles (close to hostile-delight #9).
- SQ-INV-02: `[stack_sizes] no item_dict key for: hanging_sign_rose` after the rose-wood cut.
- BR-108: zombie stays at the bottom of a powder-snow hole (blockrunner #36).
- SQ-WGE-00: configs_edited/root_config/creativeworldgen-common.toml lacks the [worldgen.snow_drifts] section the jar writes (stale backup).
- Known, already in open rows: CSW-04, CSW-40, CSW-67 (Hearth lit=false, mod-integration #127), CSW-55 (temperature #110), MS-28 (mob-spawns #1), SQ-NE-01, SQ-NE-08 (incubation-nests #1), SQ-ELB-32 (electrified-blocks #15), CR-119 (wild-crops #19), CWG-13 (biomes #23).

### 6.3 Deferred, and why

- Blockcut group PF-43, PF-44, PF-123, PF-124: needs the pruned Workspace copy on the old installed Creative Common (NOSWAP), a hand run as in perf/runs/r1211w2/bc_run2.txt.
- SQ-NP-01: a fake player cannot cross a portal.
- Second fault after one in-run fix (run default 11), cause in the run notes: BR-107, CSW-54, SQ-DDP-08, SQ-EFB-14, SQ-PS15B-11, SQ-WGE-12.
- Not simple: CSW-15 (chameleon not found after summon), CSW-22 (located lush_caves point stores a terralith cave biome; sampling redesign), FBB-06 (stale: the icicle is now Immersive Weathering's, +2.5 damage, 8 uses), SQ-PS15B-10 (Frostbitten present with powderSnow off; possible product bug), SQ-TER-04 (ruin cluster has no room for satellites at that spot).

### 6.4 Steps left for the owner

- Client and shot rows: none ran (owner ruling). client_ids.txt (92) plus new_rows.client.txt stay open for a later run; BR-103, BR-104 need a client.
- Jar not in mods/: creativeelements-1.0.0.jar with the deadlock fix (built from 41f7027a0, copy in perf/runs/r1212L/jars_fix/). `python3 tools/jarstamp.py pending` lists it. Install with `./gradlew :creativeElements:installToMods`.
- In-game test IDs for the fix: CSW-43, SQ-EF-06, ST-240 (any new-chunk exploration with undead; the server must not freeze).

### 6.5 Questions held back (behavior and feature decisions)

1. FBB-06: rewrite the row on the pack icicle values (+2.5 attack damage, 8 uses)?
2. BR-108: is the 100-tick bound right given the 0.25x powder-snow walk (blockrunner #27)? The stuck zombie is a product signal either way.
3. BR-107, BR-108 pass text (freeze damage, 100-tick guess) and PL-13 (writeup says hamburgers, row now uses cabbage rolls): confirm.
4. SQ-PS15B-11: are bare-feet pass-through -0.094 and y -59.75 for 5 layers correct now (expected -0.343 / -60.0)?
5. SQ-NSM-08: level.dat holds 657 `creativeengineering:` refs (573 ids), the pass says 0. Saved registry ids Forge keeps: should the pass be 0?
6. CWG-12: drift shares 0.64 to 0.69 against 1 in 8 to 1 in 12; SQ-FGD-12: mushroom_fields huge forms on 22 percent of land chunks; SQ-WGE-13: meteorite split 20/53/27 against about 40/30/30: acceptable?
7. MS-31: 8 of 10 outposts have allays against an expected 4 to 5.
8. SQ-NP-03: Flint and Terrasteel on an End frame makes no portal: intended?
9. SQ-FO-01: 352 canned sources against 358.
10. SQ-CP-05: salmon and cod half moot after CP-31; SQ-OXD-08: no self-ticking target exists; SQ-BBQ-16: Strength amplifier not proven; SQ-BREED-03: control hive bees recorded the carrot, passed loosely.
11. Stale @pass bounds in SQ-CMG-01 and SQ-LE-00; SRM-26 and SQ-SCAT-06 do not read what their pass names.
12. SQ-WGE-00: refresh configs_edited/root_config/creativeworldgen-common.toml from the current config?
13. CSW-36 locate stays at 6286 blocks (it found the deadlock), and CSW-22: drop the lush and dripstone reads, or sample differently?
14. SQ-MG-20 (JEI "chimpanzee") and SQ-WGE-06d (piece lists after restart): owner looks.

### 6.6 Refused commands, tooling notes

- No command was refused by the permission mode.
- Tool fixes this run: qrerun.py (a superseded copy no longer hides the live row), zpth_probe.js (class package creativecompat -> creativeelements), game_jvms.sh (single-file `java X.java` launches are no games).
- Tooling follow-ups (TODO rows in the write-back): qrun should accept `## ID (note)` headers or qrowlint flag them (the form skipped 9 rows and put 9 on the wrong world group); qrehearse drops a row's `@needs` setup row; qlatest planned superseded rows; check_all comment_dates FAIL in two other sessions' files.
- Join-handler audit (2026-12-13): only UndeadClothes read the world from EntityJoinLevelEvent; Creative Compat's SquidsAndWhales only adds AI goals (safe). Cause and rule: feature_writeup/agent_notes/entity-join-world-read-deadlock.md.
- Disk: by-hand cleanup at 10:07 (9.5 -> 15 GB, perf/runs/r1212L/cleanup_2026-12-13.txt).

### 6.7 r1212Lr2 (deadlock fix check)

Stopped by the runner at the owner's "finish up" (2026-12-13 14:46), during step 1 of 7. On the fixed Creative Elements jar (sha1 b8db6457, perf/runs/r1212L/jars_fix):
- CSW-36, the row that froze the old jar at its 6286-block snowy_plains locate and far forceload, passed that point (14:28:38) and finished its row at 14:35.
- CSW-43 was mid-way through its 72000-tick warp (started 14:29) when stopped; two thread dumps 3 s apart show the server thread RUNNABLE in normal ticking (goal selector, chunk map), no UndeadClothes frame (perf/runs/r1212Lr2/s00_res/server_thread_dump_fixcheck.txt). The old jar was frozen 10 minutes into the same row.
- Not run (stay open): CSW-43 (unfinished), CSW-61, CSW-62, MS-30, MS-35, SQ-EF-06, SQ-EFB-03, -04, -08, -21, SQ-WGE-01b, -04b, -05b, -11, -14, ST-240. Their plan is perf/runs/r1212L/rerun2.plan.json (drive it with OVERRIDEJARS from perf/runs/r1212L/override_jars_fix.txt, or on the installed pack once the fixed jar is in mods/).
- Reading: about 17 minutes of fresh-world play past the old trigger with no hang. That is good evidence, not proof; the in-game test IDs in 6.4 confirm it.
- 2026-12-13 14:36 r1212Lr2 step 1 on the fixed jar: CSW-36 passed the 6286-block snowy_plains locate and far forceload (14:28:38) where the old jar froze, finished at 14:35, server still logging; CSW-43 running. Hand-over section 6 written (owner wrap-up call); TODO write-back delegated to a doc-pass agent.
- 2026-12-13 14:46 owner: finish up. r1212Lr2 stopped (own unit r1212Lr2-drive3 and own server pid 2195259) after a thread dump showed normal ticking in CSW-43; results in 6.7. Check-in timers stopped. game_jvms.sh empty. RUNNER.md released.
- 2026-12-13 14:50 docs wrap-up (owner: wrap up = documentation): agent note feature_writeup/agent_notes/entity-join-world-read-deadlock.md (indexed in agent_notes/README.md), ruling line in plan_cold_sweat.md (CS-177 block), scratch-test gotchas section 'Silent servers, headers and JVM checks (r1212L)', SquidsAndWhales audit (safe). Changelog: no bullet; the mob-clothes feature is unreleased and not yet in unreleased.md, so its plan-finish bullet covers the fix. Cold sweat writeup and test list update stays at plan finish (CLAUDE.md).
