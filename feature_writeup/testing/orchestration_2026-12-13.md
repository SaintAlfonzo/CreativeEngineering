<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Orchestration 2026-12-13: build rows of six plans

**Type:** running record of the orchestrator session (owner request 2026-12-13 16:50: "use subagents to execute all
of the build rows in these plans"). Row status lives in `todo.csv`; this file holds scope, lanes, agent rules and the
log. Rules carried over from [orchestration_2026-12-11.md](orchestration_2026-12-11.md). No scratch runs (none asked).

## Scope rulings (owner, 2026-12-13, start of run)

- Cold sweat: every open rework row is built. `creative-compat-publish #59`, `#60`, `storage-and-item-loss #19`,
  `creative-brewing #5` are not cold sweat work: they leave plan_cold_sweat.md and stay TODO rows (not built here).
  `temperature #109` and `mod-integration #169` stay in the plan, not built (their rows say later). `temperature #99`
  stays pinned.
- `temperature #74` dripping overlay: `textureswapper/palette_swap.py` on the existing wet-droplet overlay, palette from
  each sticky fluid's own still texture; one overlay per fluid, each with a sources.csv row.
- CS-185, CS-186: an agent writes the bug mob list (`temperature #103`) and the desert or heat hats and hoods list
  first; the orchestrator asks the owner mid-run; those two changes are built after the answer.
- In: `performance-and-server #24` (Creative Oxidation cache), `mod-integration #172` (Design n' Decor license split),
  `creative-split #5` (creativecompat -> creativeelements rename; CS-34 hold cleared, no other session's item physics
  files uncommitted). Out: `performance-and-server #29`, and the owner-only rows (publish, pinned, looks, `/dumpall`,
  Distant Horizons crash).
- Rows at Testing whose 2026-12-13 ruling asks for a rebuild are build rows too: `jei-coverage #39` (R51 Q6),
  `electrified-blocks #11` (R123), `#16` (R124), dated fixes section 4.24 (DF36 to DF51), oxidation D6,
  `hearth-and-harvest #20` (D1).

## Lanes

| Lane | Mods it may edit and build | Rows |
|---|---|---|
| A (sequential agents) | Creative Elements, Frostbitten Backport, Creative Worldgen, Creative Equipment, Creative Compat, Creative Loot, cold sweat KubeJS | `jei-coverage #39`, then plan_cold_sweat open rows by area, `creative-split #5` last |
| B | Creative Engineering | `electrified-blocks #11`, `#16` rebuilds |
| C | Creative Delight, Raspberry Pie, Creative Oxidation, Creative Calendar, dated fixes KubeJS | dated fixes rebuilds, plan_scratch_fixes_1210 open rows, oxidation D6, `performance-and-server #24`, `mod-integration #172` |
| D (doc-pass) | docs only | scope rulings above into the plans and rows |

Creative Common (shared helpers, dicts) is edited only after announcing it to the orchestrator.

## Rules for every agent

- Edit and build only your lane's mods. Gradle under `flock jar_archive/session_roles/orch_gradle.lock`.
- Install with `:<mod>:installToMods` when `bash tools/scratch_query/game_jvms.sh` prints nothing (a check harness JVM
  under `/tmp/tmp.*` is a false positive).
- No game JVMs, no scratch runs. Rulings exist for every row; a new open item gets the safe default, goes into the
  plan's decisions doc, and the agent reports it.
- Git: stage, commit and push under `flock jar_archive/session_roles/orch_git.lock`; stage only your own files by path;
  check `git diff --cached --name-only` inside the lock. Push `HEAD:agent_staging`. Files other sessions left modified
  before the run (config/coldsweat/*.toml, tools/perf/*, kubejs/generation_scripts/worldgen/*, scratch_query batches)
  are not staged unless your row edits them.
- Rows via `tools/todo.py` only (status Testing and a `log` line when built).

## Log

- 2026-12-13 16:55: scope rulings asked and answered (above). Lanes A1, B, C, D started.
- 2026-12-13: owner answered CS-185 and CS-186 (plan_cold_sweat.md 11.12): bug and hat rulings recorded, builds owed on `temperature #103` and `#79`; new pinned row `temperature #116` (firefly).
