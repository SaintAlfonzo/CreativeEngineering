# Scratch run 2026-12-14: r1214a, step 6 fixes and r1213b9 leftovers

<!-- SPDX-License-Identifier: GPL-3.0-only -->

Targeted run (skill `scratch-test` part B). Owner request (2026-12-14): "run scratch testing for the most recent fixed
batches and bugfixes".

## 1. Scope

Taken:

- The rerun list of [plan_scratch_fixes_1213.md](../plan_scratch_fixes_1213.md) step 6 (commit 8b0889286): CSW-44,
  SQ-PS15B-23, FBB-41, SRM-40, CSW-25, BR-100, SQ-TN-13, FBB-01b, FBB-10b, FBB-03b, CQ-RE-01, IP-64, SQ-FGD-13,
  CR-119, SQ-WGE-04b, SQ-INV-02. Product fix meant to be under test: blockrunner #33 (BR-100, Creative Elements build
  2612141747, not installed in `mods/`; not swapped in after all, see run notes 20:40).
- The 8 ids the stopped drive r1213b9 never ran (steps 4 to 9): CSW-02, CSW-24, CSW-54, FBB-13, MS-30, SQ-EFB-03,
  SQ-EFB-09, ST-240. They run in r1214a instead of `drive resume r1213b9` (one drive, current jars).

Not taken: CQ-IP-64 (pair run), CQ-JT-01 (no row), BR-107 (O5, owner), CWG-13, CSW-22 (held), the 34 wave 5 owner
looks, step 5 item 5 (89 stored FAIL ids).

## 2. Tools

- Server: `qrun.py drive start r1214a --plan-json perf/runs/r1214a/rerun.plan.json` (18 rows, 16 sections), id list
  `perf/runs/r1214a/rerun.txt`; check-ins by `scratch_timer.py`.
- Client: capture driver block for CSW-44, FBB-01b, FBB-03b, FBB-10b, CQ-RE-01; IP-64 on its own launch.
- No perf session (short targeted rerun, run default 4). No rehearsal drive: every row is a rerun of a fixed row.

## 3. Jars

Built, not installed at preflight (`jarstamp.py pending`), all swapped in by prep_srv.sh: backportedPowerGrid,
creativeCalendar, creativeCommon, creativeCompat (1.1.0+2eb40b7fe), creativeLoot. Correction (run notes 20:40):
creativeElements (1.0.0+2eb40b7fe.dirty-ddd563.2612141747, holds blockrunner #33) was NOT swapped in: prep_srv.sh
has no Elements entry; the servers ran the installed 2612141536 jar.

## 4. Preflight

- `check_all.py --fast`: first pass 1 FAIL (not repeated on the second pass: flaky), then clean.
- Disk 47 GB free; no game JVM.
- `qprescreen.py`: 3 likely findings. CSW-44 is a client row that `qrerun.py` put in the server plan (dropped from the
  plan, runs in the client block). FBB-13 and MS-30 "unloaded" are false positives (bots spawn inside their own
  dimension's forceload).

## 6. After the run

Owner rulings 2026-12-14 (R7 to R10 in [plan_scratch_fixes_1213.md](../plan_scratch_fixes_1213.md)), next steps in its
step 7 and queue Q7:

- R7: add the creativeelements SWAPS line to `prep_srv.sh` (`generators-and-tests #75`), then rerun `BR-100`.
- R8: `CSW-54` peaks pen: animals feel height and may freeze; frost damage only in extreme-cold biomes
  (`temperature #132`, decisions D10). The row is rewritten to the new rule after it is built.
- R9: `SQ-PS15B-23` and `SRM-40` rerun on the current Elements build before any fix.
- R10: row fixes `CSW-25` (sleep 11), `FBB-13` (summed natspawn runs); `SQ-TN-13` investigation; finish r1214a
  (`drive resume r1214a` after the swap line: `SQ-EFB-03`, `SQ-EFB-09`, `SQ-WGE-04b`, `ST-240`) and the client block.

## 7. Run notes

- 2026-12-14 19:05: RUNNER.md claimed, preflight done, plan written.
- 2026-12-14 19:11: drive r1214a started (16 steps); scratch_timer on.
- 2026-12-14 20:31: owner asked to wrap up gently: `qrun.py drive stop r1214a`. Step 14 (EFB.qb, group B) was booting
  and shut down cleanly ("server not ready" in drive.out is the stop, not a fault). Drive stopped 13/16 steps,
  resumable (`qrun.py drive resume r1214a`): SQ-EFB-03, SQ-EFB-09, SQ-WGE-04b, ST-240 not run. Client block not run
  (list in `perf/runs/r1214a/client_list.txt`: CSW-44, FBB-01b, FBB-03b, FBB-10b, CQ-RE-01; IP-64 own launch).
- 2026-12-14 20:40: ENVIRONMENT FINDING (judge, confirmed): every step ran creativeelements
  `1.0.0+aca45dd93.dirty-774a5e.2612141536` (installed jar). `prep_srv.sh` SWAPS has no creativeelements entry, so
  the 17:47 build with blockrunner #33 was never used; section 3 above was wrong. TODO generators-and-tests #75.
  Rows touching Elements changes after 15:36 (BR-100) are untested.
- 2026-12-14 20:45: judged (scratch-judge, no edits to rows); TODO rows logged; RUNNER released.

## 8. Final verdicts

| ID | Result | Evidence |
|---|---|---|
| SQ-INV-02 | PASS | 12 real gaps (everycomp ids), 10 biome keys in block_dict; no load-order fault |
| FBB-41 | PASS | 16 checks; thin ice rule as intended (no regression) |
| SQ-FGD-13 | PASS | 4 checks |
| CSW-02 | PASS | 12 checks |
| CSW-24 | PASS | body 37.4 -> 28.1 over 120 ticks (x1.56), iron x0.60 |
| CR-119 | PASS | 17 checks |
| MS-30 | PASS | allay n=56 of 222 in the open chunk; box clear |
| SQ-PS15B-23 | FAIL | cow 1116 and zombie 1119 rise above -59.75 and bounce (suspect SnowPileMotion.motion mob climb) |
| SQ-TN-13 | FAIL | 20 of 24 shrapnel at three reads, gap 175 to 255 degrees; cause open |
| SRM-40 | FAIL (qrun HARNESS) | 5 posts stall at 7 layers over 12000 storm ticks, 0 snow above; doc and SrmHeldSnow.MAX say 8 |
| FBB-13 | FAIL (inconclusive) | 0 stray in 50000 natspawn calls (enderman, same weight, 2); census PASS |
| BR-100 | BATCH-FAULT (env) | old Elements jar (no blockrunner #33); rerun with the 17:47 build |
| CSW-25 | BATCH-FAULT | creative read 3 s after /effect, swapCooldown 9 s; fix: sleep 11 |
| CSW-54 | BATCH-FAULT | ActiveEffects read empty while nbt lines are right; peaks pen expectation vs plan_cold_sweat.md 2.8 (owner) |

Counts: PASS 7, FAIL 4, BATCH-FAULT 3; not run 4 server + 6 client.
