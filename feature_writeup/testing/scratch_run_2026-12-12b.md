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
