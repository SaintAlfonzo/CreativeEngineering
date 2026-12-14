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
- 2026-12-13: lane A4 done (0b345f3d8, 9edf0887a, a0df0aaaa): CS-194 comfortable family, CS-195 15 s sprout, `temperature #74` at Testing; new default CS-200. Lane A5 started (mob rows with CS-185, CS-186). Precipitation redesign (CS-197) waits for the analysis report.
- 2026-12-13: owner answered CS-200: add a slime-green drip for slime blocks (one more palette swap, slime block texture as palette); queued for the precipitation agent. Analysis done (f33ccf60c): design_creative_environment.md (merge: recommends no merge now, boundary redraw), precipitation gaps, fluctuation_cases.csv, LowOnFire is vanilla fire_1 shifted 5 px. Lane A5 holds the Common slot (4 sun hat keys).
- 2026-12-13: owner answered: merge Calendar and Elements at the next release (new row above; name to pick; boundary redraw built now with CS-197). Precipitation: all four gap proposals (no-rain biomes dry, season types for mountain_steppe and skylands, which should already have them, cave biomes use the surface season, winter-only tags dropped, season config synced on join, the 25 edge fixed). First height snowline = the warmest season's line, using the owner's fixed snowlines for each climate's warm seasons. CS-199: vanilla-derived, off the license checklist. Lane A5 Common done (72e713b43).
- 2026-12-13: owner: caves take the cave climate type (not the surface season); rain or snow falling at y48 keeps falling in pits down to y16 and places snow layers down to y32; merged mod name Creative Atmosphere (`creative-split #20`).
- 2026-12-13: lane A5 done (72e713b43, e92979707, 881d30cf3): `temperature #76`, `#78`, `#79`, `#80`, `#85`, `#103` at Testing; new defaults CS-201 to CS-204. Lane A6 started (precipitation redesign CS-197 with boundary redraw, CS-196, CS-198, CS-200, CS-199 unflag); lane F started (Compat, `biomes #26`).
- 2026-12-13: lane F done (e4417c81c): `biomes #26` at Testing, Compat installed. Lane A6 done (1f76cd169, 30a764576, 237971f5d): precipitation redesign `temperature #117`, CS-196, CS-198, CS-200, CS-199 built; Calendar and Elements installed as a pair; new defaults CS-206 to CS-210.
- 2026-12-13: owner answered CS-201: flesh mobs (biomancy blobs, flesh_that_hates) +1 level: comfortable in warm, warm in hot, hot in burning, burn in lava or fire, chilly in temperate, freezing in cold; piglins and the other Nether heat mobs: comfortable at burning and hot, chilly at warm, cold at temperate, freezing below; flesh-heap biomes read warm, the rest of the Nether hot; the older notes for these mobs stand, the CS-201 build reading is dropped. CS-202: warm bugs comfortable from mid comfortable to mid hot, felt heat scales up to max burning from mid hot; chilly from mid comfortable down to mid chilly, cold from mid chilly to the end of cold, freezing beyond; no spawns below chilly; no sweat or shiver; Slowness I at chilly, Slowness II and Weakness I at cold and below; burning gives no slowness. CS-203 as built. CS-204: no icicle logic in Frostbitten Backport (it always registers its sharp icicle); icicle selection is pack behavior. CS-205 as built.
- 2026-12-13: owner answered CS-206 (the fixed plan 2.4 snowlines match the owner's "fixed snowlines" answer), CS-207 as built, CS-208 every cave biome joins the cave climate list (ice caves included), CS-209 a stray's icicle melee hit cools 6 like the ice projectiles, CS-210 rewrite gen_weather_table.py to the new rule now. Lane A7 done (f30d26aca): CS-201, CS-202, CS-204, `mod-integration #128` built; Elements, Frostbitten, Compat installed; `#162`, `#163` left; new defaults CS-211 to CS-213. Lane A8 (Elements) and lane G (weather table tooling) started.
- 2026-12-13: owner answered CS-211 (flesh and heat mobs get the player level effects at their scale level), CS-212 (no bug spawns below mid chilly; hot side compressed so burning effects come in a short band near the top), CS-213 (gap filler for a single layer only); sent to lane A8.
- 2026-12-13: lane G done (1f70c27a5, 3d9b5d668): weather_by_biome generator runs the Elements precipitation Java (PrecipTable harness); found 6 Terralith caves missing from the live cave list (sent to A8) and terralith:rocky_mountains frozen but declaring no precipitation (snow settles in storms, none drawn; for the owner).
- 2026-12-13: owner: night snow / day rain at season borders is intended; blizzards (snow with thunder) only in winter in places with seasonal snow; terralith:rocky_mountains and other frozen-typed biomes snow even when the biome declares no precipitation. Lane A8 done (e092e1ef5, 64ddaf298): `mod-integration #162`, `#163`, CS-208, CS-209, CS-211 to CS-213 built; Elements, Worldgen installed; new defaults CS-214 to CS-217; gen_weather_table.py must accept the `depth` cave value (lane G).
- 2026-12-13: owner answered CS-214 (fungal caves temperate; the surface season answer reaches down in chunks with sky access at y48), CS-215 as built, CS-216 rare ice in worldgen only (no freezing-water rare ice), CS-217 (find out whether the burning level effect slows; report). Owner asked that the final_preview icons be in this build: checked, the installed Elements jar carries all seven level icons and the globe byte for byte, HUD and inventory draw them; the 18 px mob_effect level icons are still old copies: owner: scale the final set to them with scale_tex.py, show a preview, list everywhere they are visible. Lane A9 started.
- 2026-12-13: owner: frozen biomes without precipitation get snowfall declared in their biome data (simpler), not a code override; sent to lane A9.
- 2026-12-13: lane A9 done (0030d9bad, ab712329d): CS-214, blizzards, frozen snowfall by biome modifier (terralith:rocky_mountains), CS-216, effect icons scaled from the final set (JEI via JEED is the only place they show), weather table; CS-217 finding: burning applies -15% and +60% movement speed (net x1.36), no Slowness effect.
- 2026-12-13: owner answered CS-217: burning allows sprinting; heat levels give no movement slowness (the -15% "temperature slowness" goes); the positive heat effect is the burning speed; bugs follow the same. Effect icons: show two variants before choosing: without the badges, and with the badges scaled on their own then combined. Lane A10 started.
- 2026-12-13: lane A10 done (d4968cfa3): CS-217 built (no heat slowness, burning sprints at normal cost, bugs follow; Elements installed). Icon variants not made: the owner's art has no badge-free freezing/burning icon or separate badge (CS-218 open).

## State at session break (2026-12-13)

Left for the next session: CS-218 (icon variants: rebuild bases and badges with palette_swap.py from the recorded recipe, owner art, or keep); `creative-split #5` rename (creativecompat ids moved to Creative Elements, swap lists; run alone, nothing else in Elements/Compat); plan_cold_sweat finish (writeup and test list pass, changelog bullet in unreleased.md, `changelog_lint.py`); then the hand-over test list. Check FAILs seen, not this run's: tab_indent on creativeWorldgen frozen_snowfall.json (lane A9, ours: fix), iso_dates_docs design_standalone_gradle.md:76, test_perf_gen timing. Every build jar is installed; restart the game before testing.
- 2026-12-13: owner: `creative-split #5` waits for the Creative Atmosphere merge (`creative-split #20`; ids rename once, to the merged namespace), row Pinned; finish plan_cold_sweat and every other doc and test list of this run (doc-pass lane H started).
- 2026-12-13: CS-218 rebuild done (0cac0463a): both icons match final/ exactly; variants a and b previewed; owner pick open.
- 2026-12-13: owner pick CS-218: ship the badge variant with the heart downscaled to about the same share as on the 112 px icon (about 6 px), still heart shaped; icon agent building it into Elements.
- 2026-12-13: owner: ship badge candidate b (effect_icons_badge_sizes.png) with a player (client) config to show or hide the badge on the effect icons in JEI.
- 2026-12-13: CS-218 shipped (02d977831, c39a58073): candidate B (6 px heart badge) on freezing and burning effect icons, badge-free copies beside them, client key `temperature.effectIconBadges` (default true) picks the JEI sprite; user check CSW-245; Elements installed. Run complete; restart the game before testing.
