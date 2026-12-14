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
- 2026-12-13: lane E Creative Common edit done (`i.t_loot_cold_warm_wear`, 6dc710967), creativecommon-1.3.0 installed with -PskipChecks (FAILs in other files: comment_dates, iso_dates_docs todo.csv, test_lines plan_cold_sweat.md 11.11; to clear at wrap-up); Common slot free.
- 2026-12-13: lane B: `electrified-blocks #16` built (b2e87f9d8, creativeengineering-2.0.0 installed, -PskipChecks for other lanes FAILs); `#11` R122 already built, R123 is a Creative Common LineShocks edit, slot given to lane B.
- 2026-12-13: lane B done: `electrified-blocks #11` R123 in Creative Common (0ccda585e), tests ELB-43, SQ-ELB-43, ELB-45.
- 2026-12-13: lane E done (c58d269b6): `temperature #43`, `#105`, `biomes #23`, `corpses #11`, `#13`, `loot-tables #6`, `mod-integration #165`, `#168` at Testing; Creative Loot, Worldgen installed. Handed to lane A: `mod-integration #128` (Elements farmland snow), `biomes #26` (Compat thin ice mixin). New defaults CS-190 to CS-193.
- 2026-12-13: lane A1 done (ff8f374be, 9fa7c9a1f, 7bb859d6e): `jei-coverage #39`, `temperature #26`, `#7`, `#112`, `#42`, `#52`, `#54`, `#70`, `#8`, `#50`, `#41`, `#58`, `#53` at Testing; left `#55`, `#56`, `#106`, `#57`, `#102`, `#49`. Lane C done (2f4eede09, f1b3fccc2): scratch fixes rows, `crops #65`, `#66`, `seasons #4`, `generators-and-tests #54`, `performance-and-server #24`, `mod-integration #172` (D7 asked); DF42 to DF48 need an intake (not built); DF50 moved to lane A2.
- 2026-12-13: owner answered CS-190 (thicker ice), CS-191 (add jagged peaks, snowy slopes), CS-192 (no golden apple), CS-193 (as built) -> lane E follow-up; CS-188 (aprons like leather; warm/cool clothing 1.5x leather's one-sided pull), CS-189 (keep art, flag for release) -> lane A2 (started, holds the Common slot: insulation kind keys, family keys, DF50 key). Lane C: Creative Engineering install for `performance-and-server #24`.
- 2026-12-13: lane C follow-up (05004dcad): Creative Engineering installed with `performance-and-server #24`; D7 -> R48, `mod-integration #172` Complete; license checklist started in the release skill. Lane E follow-up (02c8bbe3b): CS-190 to CS-192 built (plan 11.13), Worldgen and Loot installed; the corpse pool copies vanilla igloo weights (no Vinery apple bag).
- 2026-12-13: lane A2 done (d0c697b2e, 48f3a5791, c78032dd1): `temperature #55`, `#56`, `#106`, `#57`, `#102`, `#49`, `blockrunner #37` at Testing; Common, Elements, Worldgen, Loot installed. Lane A3 started (world temperature, heat, water rows).
- 2026-12-13: owner answered CS-194: leather stays as before (+1.5 warmer, chilly-weather clothing); "neutral pull" meant comfortable equipment, a family that pulls toward comfortable at 1.0 from either side (the Wardrobe aprons of CS-188 and the CS-186 hats explorerhat, fez, fishing_hat, bandana, bandanargb). CS-195: levels as built; the soul sprout pull runs over 15 s instead of at once. Queued for lane A4 (Elements busy with A3).
- 2026-12-13: lane A3 done (ff67a806b): `temperature #65`, `#66`, `#108`, `#107`, `#77`, `#88`, `#104`, `#73` at Testing; `#74` left. New defaults CS-196 to CS-199. Lane A4 started (CS-194, CS-195, `#74`, CS-199 checklist line).
- 2026-12-13: owner answered CS-196 to CS-199. CS-196: fluctuation share 0.25 (was 0.45); show high/low cases across biomes and seasons. CS-197: precipitation redesign, built in this run: rain or snow is one bool from the biome's season + time of day + gradient + fluctuation, applied to all ground above y48 up to the first height snowline (a warm winter does not remove intended height snowlines; a cold spring fills snow from the ground up to them); height temperature never affects snow, only mobs; snow height only from snowlines. Owner asks whether any other world temperature effect decides rain (view: biome only through its season type). Also asks for positives and negatives of merging Creative Calendar and Creative Elements into "Creative Environment". CS-198: snowball 3 points, ice ball, icicle, ice shard, stray arrow 6 points toward mid cold (Parched mirror 6 toward warm); cooldowns snowball 5 ticks, ice ball 10 ticks. CS-199: render the LowOnFire lowered fire beside the vanilla fire overlay lowered, to see whether the art is custom. Lane A4 holds the Common slot (comfortable family key, CS-186 hat ids).
