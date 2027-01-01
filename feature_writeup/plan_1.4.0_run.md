<!-- SPDX-License-Identifier: GPL-3.0-only -->
# 1.4.0 unattended run plan (2027-01-01)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of this run; any agent working on it adds to it.
Row status and row text stay in `todo.csv`: link row ids.

Rows: [rows.csv](todo/run_1_4_0/rows.csv), a snapshot of 2027-01-01 (columns: id, group, test ids). Open questions and
agent defaults: [plan_1.4.0_run_decisions.md](plan_1.4.0_run_decisions.md). Earlier testing of these versions:
[1.4 open testing](plan_1.4_open_testing.md), [leftovers 2](plan_1.4.0_leftovers_2.md).

## Scope

Rows of version `1.4.0` exactly, without world gen.

| Group | Rows | Work |
|---|---|---|
| tick | 5 | Recorded passes cover the open tier: check that they do, then tick |
| run | 16 | A named test never ran, failed or faulted: fix it and run it |
| write | 62 | An open server or client tier has no runnable test: write one, then run it |
| build | 7 | Build or check without the owner |

Out: world gen; rows that wait only for a look (44) or hand play and tuning (71); rows without a test tier (9); the
investigations `performance-and-server #66` and `#48`; the rows that need the owner's marks (decisions doc); release-time
rows (`releases #9`, `#12`, `interface #43`, `electrified-blocks #6`, publishing, `items/storage-and-item-loss #5`,
`ui/loadingtips #3`).

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| U1 | "build a plan and prompt for Recorded passes cover the open tier, never ticked, Has a test that never ran, failed or faulted , Open server or client tier with no runnable test , Can build or check unattended (7)" | The four groups above | 2027-01-01 | owner, chat |
| U2 | "marks will come later before 1.4.0 is complete" | The marks rows are left out of this run and stay in 1.4.0 | 2027-01-01 | owner, chat |
| U3 | "allow the agent to run scratch servers and clients" | Throwaway servers and clients without asking | 2027-01-01 | owner, chat |
| U4 | `decor-and-framed-blocks #9`: which blocks | Create Deco train hulls and Design n' Decor boilers (normal and large), per metal; Steam 'n' Rails and Dave's Building boilers keep their own recipes | 2027-01-01 | AskUserQuestion |
| U5 | `decor-and-framed-blocks #9`: which recipe | 4 ingots -> 2 hulls is the one recipe; the stonecutter converts hull, boiler and large boiler 1:1; the metal block -> large boiler recipe is removed | 2027-01-01 | AskUserQuestion |
| U6 | `mobs/spawns #6`: "move to 1.4.1+" | Catching fireflies in a jar is its own row, `mob-spawns #3`, for 1.4.1+; the bush check stays here | 2027-01-01 | AskUserQuestion |
| U7 | Disk space | The r1228b test servers and the step 5b work files of two closed sessions may be deleted; the continent map cache too if it can be rebuilt | 2027-01-01 | AskUserQuestion |

## Build rows

| Row | What | Done when |
|---|---|---|
| `potions/enchanting #7` | Floral planter block: small flowers inside, tall flowers grow on top; recipe is the Supplementaries flower box shape with terracotta for the planks; how the 30 hidden `large_*_pot` blocks are kept follows the row (old placed pots keep working) | Built, installed, client test passes; its look goes to the owner |
| `decor-and-framed-blocks #8`, `#9` | Train hulls and boilers as one family: hitboxes follow the model; one shared recipe, the stonecutter converts between them. Both were pinned until this merge (R48, R49), which the owner put in 1.4.0 (2026-12-17) | Built, installed, server and client tests pass |
| `potions/effects #7` | Faraday armor blocks shock and electric damage | Measured on a server; fixed if it does not |
| `mobs/spawns #6` | Fireflies: check the loaded Firefly Bush port and jar catching (`CQ-WGE-18`) | Test run and findings on the row. Do not enable a mod from `disabledmods/`: that is the owner's choice |
| `pack/release #5` | `/dumpall` and the steps left on the row | Dumps current and catalogs match them; the `SQ-PROC-14` staging boot is release time and stays open |
| `publish-readiness #5` | Project records and docs | Docs done; nothing is published or uploaded |

## Order

| Step | Work | Who | State |
|---|---|---|---|
| 1 Select | Rebuild the groups with `tools/scratch_query/qopen.py OUT.csv --versions 1.4.0`; check each tick row's passes are current and cover the row (a stale or partial pass moves the row to run or write); mark each write row server, client with a text or count check, or look only | `scratch-judge`, then `doc-pass` for ticks | done 2027-01-01: 1 of 5 tick rows ticked, 4 moved to write |
| 2 Build | The build rows, data and scripts before Java; each jar built once where possible | `general-purpose`, one code writer at a time | done 2027-01-01: planter, hull shapes, hull recipes, five descriptions; 8 jars installed 04:05 |
| 3 Write tests | Batch rows for the write group and the build rows; `qrun.py lint`, `qrun.py dry`, `qprescreen.py`, `qrehearse.py` | `general-purpose` | done 2027-01-01: batches in `tools/scratch_query/batches/r0101/` |
| 4 Server runs | Run and write groups, cheapest first | runner | done 2027-01-01 04:21: 13 rows, all PASS (B1 to B3) |
| 5 Client runs | Same; client and pair runs | runner | done 2027-01-01 06:03: 72 tests in 7 boots, 35 PASS, 37 pass their checks and wait for a look |
| 6 Fix and rerun | Product and test faults fixed, rerun until no FAIL is left | `general-purpose`, runner | done 2027-01-01 06:03: no FAIL left, 6 product faults fixed ([scratch_run_2027-01-01.md](testing/scratch_run_2027-01-01.md) section 3) |
| 7 Close | Verdicts on the rows, writeups, test lists, changelog bullet, `user_checks.md`, one picture list of looks, `check_all.py` and `--docs` | `doc-pass`, runner | done 2027-01-01: rows, test lists, picture list, dumps, reports; full checks pass |

## Snapshot of the testing rows

**tick (5):** `creative-compat-publish #35`, `jei-coverage #34`, `jei-ordering #15`, `jei/jei-ordering #2`, `pack/server #38`.

**run (16):** `creative-compat-publish #49`, `creative-compat-publish #66`, `raspberry-pie-publish #40`, `raspberry-pie-publish #42`, `raspberry-pie-publish #44`, `raspberry-pie-publish #45`, `raspberry-pie-publish #48`, `raspberry-pie-publish #50`, `raspberry-pie-publish #51`, `dairy-fats-and-batter #10`, `food/seasoning #3`, `interface #46`, `ui/effects #10`, `largecontent/mod-additions #7`, `largecontent/mod-additions #43`, `ports/fungiport #2`.

**write (62):** `baking/baked-goods #2`, `baking/baked-goods #10`, `baking/baked-goods #13`, `baking/baked-goods #14`, `cakes-and-pies #3`, `merges/baking #1`, `creative-compat-publish #48`, `creative-compat-publish #67`, `dish-merges #1`, `dishes/ingredients #22`, `dishes/meals #13`, `dishes/meals #14`, `dishes/meals #15`, `dishes/meals #21`, `dishes/meals #24`, `dishes/meals #29`, `dishes/meals #35`, `dishes/meals #37`, `dishes/ocean #6`, `dishes/pickles-and-ferments #2`, `dishes/pickles-and-ferments #5`, `dishes/pickles-and-ferments #9`, `ingredients #45`, `food/drinks #7`, `farming/crops #33`, `farming/crops #50`, `food-tuning #15`, `food/seasoning #20`, `food/types-and-tuning #35`, `gear-tuning #12`, `gear/tuning #16`, `interface #33`, `interface #45`, `interface #47`, `interface #48`, `jei/jei-coverage #31`, `jei/jei-coverage #32`, `tooltips #26`, `ui/loadingtips #2`, `blocks/dyeing #1`, `blocks/framed-and-decor #14`, `items/jars #2`, `items/jars #11`, `items/jars #14`, `canning #27`, `gameplay/blockrunner #5`, `gameplay/misc #9`, `misc-gameplay #5`, `largecontent/mod-additions #42`, `mod-integration #254`, `ports/vintageport #6`, `potions/effects #6`, `recipes/progression #1`, `recipes/wood #5`, `wood-recipes #4`, `wood-recipes #7`, `wood-recipes #8`, `engineering/dreams-and-desires #9`, `performance-and-server #67`, `releases #10`, `releases #11`, `texture-tooling #15`.

## Execution prompt

Paste into a new main session.

```
Execute feature_writeup/plan_1.4.0_run.md without my input. Read CLAUDE.md, the plan (Scope, rulings U1 to U3, Build
rows, Order) and feature_writeup/plan_1.4.0_run_decisions.md first, then skill scratch-test and its gotchas.

You have my permission to run throwaway servers and throwaway clients, server and client together, and the dumps and jar
installs that testing needs, without asking. Never run on my saves.

1. Other sessions share this machine and repo. Run ListAgents and ask each session what it holds (state, Gradle, game or
   dump, uncommitted files). Also check git status, feature_writeup/testing/RUNNER.md and the redacted process list.
   Declare python3 tools/session_role.py plan; declare impl only when no other session holds it. Never stop a process you
   did not start, and never stage or revert another session's files.
2. Do not prompt me. Where a choice is needed, take the safest default, record it in the decisions doc and go on. A row
   that cannot go on without a behavior or feature choice of mine is left open with the question in that doc.
3. Follow the Order table. Before installing, run python3 tools/jarstamp.py pending: jars built from other sessions'
   commits may go in with a rebuild; say which in the hand-over. Never draw or recolor a texture; a new texture comes
   only from human art, with its sources.csv row. Never delete an item id without a swap entry. Never take an action that
   loses data, publish anything or upload anything.
4. A test passes only on a check that could have failed: confirm the screen, item or state it reads was really there. A
   row only a look can judge is not passed: take the screenshot and list it for me. Tiers P and T stay open.
5. Testing: one game JVM at a time (a server and client pair counts as one). Fix each FAIL and rerun until none is left.
   A bug outside the rows in scope gets its own TODO row and is not fixed, unless it blocks the run.
6. Watch memory, swap, load, free disk and log age with a Monitor that prints only when a limit is crossed: under 8 GB
   free on / (write reports, then delete old perf/runs recordings; never saves/, simplebackups/, perf/baselines or
   anything a run doc links), under 1.5 GB memory available (stop your own game or build), load above the core count for
   5 minutes (start nothing new), no log output for 10 minutes (stop your own game, diagnose, rerun).
7. After each step: log the rows with tools/todo.py, update the Order table and Running changes, commit that step's files
   with git commit -- <paths> (the index may hold other changes), push with git push origin HEAD:agent_staging. If the
   push is not a fast-forward, stop pushing and say so.
8. Hand over with: rows ticked, built, passed, failed and left open with the reason; test ids for me to run; the picture
   list of looks as links; jars built but not installed; what was deleted; files left uncommitted. If context runs short,
   commit, write where to resume into the plan, and say so; this same prompt resumes it.
```

## Running changes

- 2027-01-01: plan written. Nothing built or run.
- 2027-01-01 03:25: run r0101 started. The other four sessions hold nothing. Of the five `tick` rows only `jei/jei-ordering #2` is covered
  by its passes (JO-25, JO-16); `creative-compat-publish #35`, `jei-ordering #15`, `jei-coverage #34` and `pack/server #38` move to `write`
  because their passes did not read the change itself.
- 2027-01-01 03:25: deleted 6.1 GB: the two folders of U7 (list: `perf/cleanup/2027-01-01_owner_approved.txt`) and 2.2 GB of old servers and
  caches by `qclean.py --all` (`perf/cleanup/2027-01-01_0322_all.csv`). The stopped runs r1226 and r1226c lost the boot data of 41 rows
  (on their rerun lists).
- 2027-01-01 04:05: the build rows are in: Floral Planter, hull and boiler hitboxes, one hull recipe with stonecutter conversions. Eight jars
  rebuilt from clean commits and installed: Common, Compat, Atmosphere, Engineering, Loot, Delight, Brewing, Power Grid. Compat also
  carries an earlier commit of another session (cb1f88487, stored End terrain), and Engineering the commits since 2026-12-28.
- 2027-01-01 03:54: a capture client was started by mistake (`run_captures.py serve` ignores `--help`) and stopped at 03:58. It touched the
  capture world only; nothing from it counts.
- 2027-01-01 05:11: product faults found by the client boots and fixed: sack and safe tooltips, Dragon Egg and Slice of Blueberry Pie missing from JEI,
  recipe keys over the Kettle's bar (and the hull corners in step 4). Creative Compat (45c19fed6) and Creative Delight (866f79529) installed again.
- 2027-01-01 06:10: client step done. Two Dioxide brews left in JEI were the last product fault (190fbf023). Ten rows are Complete; the other passed rows
  still have a look or a play test open. Looks: `testing/user_checks.md`, "1.4.0 run r0101".
- 2027-01-01 06:30: dumps from a normal world, 28 of 28, installed; 20 reports refreshed from them. Eight lists the game reads could be taken over, RN-D11.
- 2027-01-01 07:05: all 147 checks pass (three failed first, all from the new dumps: the Food Dictionary order, the report of a removed mod, and two
  structure counts that lacked the 12 wrecks of another session). RUNNER.md released. Left for the owner: RN-D1 to RN-D11 and the looks.
- 2027-01-01: the owner answered RN-D5 to RN-D9 and RN-D11; the work goes on in [plan_1.4.0_followup.md](plan_1.4.0_followup.md).
  Correction to 03:25: the 41 rows of r1226 and r1226c had already run again in r1226b to r1226i, so none needs a rerun.
