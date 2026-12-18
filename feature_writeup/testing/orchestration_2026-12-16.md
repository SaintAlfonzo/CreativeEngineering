<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Orchestration 2026-12-16: five plans, unattended

Running record for the orchestrator session (role `impl`). Status of rows lives in `todo.csv`; this file holds only where the
run stands and how to resume. The owner is away: no prompts; defaults go in each plan's decisions doc as "(agent default, date)".

## Order

| # | Plan | State |
|---|---|---|
| 1 | [Bugs](../plan_bug_session_1216.md) | done 2026-12-17; D1 waits for the owner |
| 2 | [Atmosphere](../plan_creative_atmosphere.md) | done 2026-12-17 (looks for the owner): `temperature #130`, `#136` (CA-30), `#150`, `#153` (CA-28), `#160`, `#165`; `misc-gameplay #14` moves to plan 1 step 5 |
| 3 | [Oxidation](../old_plans_need_execute/plan_creative_oxidation.md) done 2026-12-17 (looks for the owner): phase O8 (R76 to R91), all server rows PASS, `mod-integration #223` (item hatch) stays at Testing for its look rerun |
| 4 | [Pets](../plan_pet_overhaul.md) | done 2026-12-17 (docs f92c7f3e3, share passed r1221dc); looks for the owner in user_checks.md |
| 5 | [Misc](../plan_scratchpad_1214.md) | parts 1 to 11 built, installed and tested (run doc sections 13 to 17); part 12 (desire paths, `mod-integration #213`, `#214`) not started; plan-finish docs not done |

## Standing choices

- One code owner at a time; agents do not push, the orchestrator pushes to `agent_staging`.
- The owner's uncommitted files in `config/`, `kubejs/generation_scripts/worldgen/`, `tools/.nested_jars/`, `tools/perf/` and
  `tools/scratch_query/batches/r1201d/` are never committed or changed.
- Pinned rows stay pinned; `mod-integration #210` is not built (R86); `interface #43` waits for the next release.
- A row that still fails after 3 real fix attempts is logged as blocked with its evidence and skipped.

## Log

- 2026-12-16 23:40: owner's 12 questions answered (R88 to R91, R98 to R102, CA-34, PET-58, PET-59); plan 1 started.
- 2026-12-17 00:20: plan 1 steps 1 and 2 built, installed, pushed (`986f0162d`, `a7a2c4618`, `e28ded99b`); server drive r1217 running.
- 2026-12-17: step 5 written, compiled only (`211098a8b` to `91f49531e`). After r1217: apply `tools/scratch_query/batches/r1217/step5_held.patch`,
  build and install Worldgen, Atmosphere, Magic and Delight, set `wild-crops #19`, `#22`, `fungi-delight-port #3` to Testing, then run `run2_server.qb`, `run2_client.qb`.
- 2026-12-17 02:41: run 1 done and judged ([run doc](scratch_run_2026-12-17.md)). Baseline STRS-35 (old jars, same machine boot as the retest must be,
  up since 2026-12-13 15:04): run `r1217strs`, stop at x4, mean 74.81 ms, max 8051.97 ms; x2 mean 27.16 ms.
- 2026-12-17: step 4 committed (`79d8dd642` to `29a392f63`). Waiting for the owner: D1 (Nether loot, plan 1 decisions doc). Next: client fixes,
  held patches, install, run 2 (`run2.plan.json`, `run2_client_list.txt`, `run2_bare.sh` in `batches/r1217/`), STRS-35 again, then plan finish.
- 2026-12-17 04:55: run 2 (r1217b) judged, server and client (run doc sections 3 and 4). Carrot rate raised and installed (`b2b3a1e5e`). Server rerun
  r1217br runs (`perf/runs/r1217b/rerun.plan.json`); client rerun list `perf/runs/r1217b/client_rerun.txt`; then STRS-35 against baseline `r1217strs`.
- 2026-12-17 10:30: plan 1 finished (run doc sections 5 to 7, stall fix `c9438db5a`). Leftover for any later client: `/cdevdumpicons` and `/dumpsurface` (`wthit #20`).
  Plan 2 starts from [the brief](../briefs/atmosphere_2026-12-17.md); batch r1218a holds its rows. The machine sleeps when the lid closes; a drive goes on after it.
- 2026-12-17 12:20: plan 2 finished (run doc sections 8 and 9): 13 server rows PASS, 6 client rows owner looks, rows `temperature #153, #136, #160, #150,
  #130` Complete. Plan 3 starts from [the brief](../briefs/oxidation_2026-12-17.md), batch r1219a, in two builds: orders 1 to 9, then 10 to 16.
- 2026-12-17 13:00: Oxidation orders 1 to 9 built and installed (A to H, up to 0fb5016b8); drive r1219a runs on them, then the client rows, CQ-CSIX-11 first
  (`JAVA_TOOL_OPTIONS=-Dcreativeengineering.donorjars.nofetch=true`, donor jar not in the capture game yet). Orders 10 to 15 are being written. Briefs ready:
  [pets](../briefs/pets_2026-12-17.md) (r1220a), [misc](../briefs/misc_2026-12-17.md) (r1221a, 12 parts).
- 2026-12-17: plan 3 closed in the docs (writeups, test lists, rows set Complete except `mod-integration #223`); plan 4 (Pets) in progress.
- 2026-12-17 17:10: owner asked to wrap up (client testing stopped, server testing finished). Resume:
  1. Pets: find why shift+T still shares nothing (CQ-PET-10, run doc section 14), then the docs pass (writeups, user_checks, changelog bullet,
     rows `mod-integration #133`, `#6`, `mob-and-block-tweaks #9`, `#10`, `largecontent/mod-additions #34`), and `mod-integration #223` Complete (hatch shows, section 12).
  2. Misc: rerun the row-fixed ids from run doc section 15; client looks of section 14 for the owner; CQ-PRT-10 Nether arrival line;
     part 9 session 2 from the findings in the `mob-and-block-tweaks #11` log (next default D142); Creative Paths sessions (`mod-integration #212`), desire paths last.
  3. Pending jars: `python3 tools/jarstamp.py pending` (Common and PowerGrid are dependency rebuilds with no source change; creativeLoot from 782f5aa91; none of the three has a source change since its installed jar).
- 2026-12-17 19:30: resumed run. Pets finished. Misc: AFK chunk hold, villager inventory session 2 and its screen layout (Engineers GUIs plaques, D155),
  Creative Paths parts 11 sessions 1 and 2 (D150 to D154) built and tested; all server rows PASS. Next: part 12 desire paths (needs Atmosphere for `#214`),
  then plan 5 finish (writeups, user_checks, changelog bullet from the agents' changelog facts in the run doc and reports, rows to Complete, `check_all --docs`).
