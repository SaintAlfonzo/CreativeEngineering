<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Plan: batch faults and performance (2026-11-29)

Source: owner chat 2026-11-29, "build a plan to fix the known batch test failures and opportunities for performance
improvements". Plan only, nothing built. Intake by an orchestrator subagent; the owner questions are in section 1b.

Batch fault sources: r1126q latest-per-id table `perf/runs/r1126q/final_table.md` (BATCH-FAULT 144, HARNESS 13,
INCONCLUSIVE 16) and run doc [scratch_run_2026-11-26.md](testing/scratch_run_2026-11-26.md) 7.3 (judges' not-simple
faults); [plan_scratch_fixes_r1126q.md](plan_scratch_fixes_r1126q.md) 6 and its row `generators-and-tests #31` (rows
rewritten in 37 `.qb` files 2026-11-28; left open: the writer pre-check idea and SQ-UPG-06/-09/-10/-11);
[scratch_run_2026-11-28.md](testing/scratch_run_2026-11-28.md) 8.1 to 8.4 and the r1128q verdicts of steps 5 to 58
(`perf/runs/r1128q/s04_res` to `s57_res`, commit 0b317afc8); [scratch_run_2026-11-29.md](testing/scratch_run_2026-11-29.md)
(r1129pf); [plan_wave1_rebuild.md](plan_wave1_rebuild.md) 7 "Noted for later"; skill `scratch-test` gotchas.md.
Perf sources: [plan_load_tick_perf.md](plan_load_tick_perf.md) 4.1 and 5, reports in `perf/reports/` (untracked):
baseline `sp-20261128-234030-exit.md`, client `sp-20261129-0436-pf06-shallow.md`, `-pf07-deep-exit.md`, server
`server-20261129-054549-srvshallow.md`, `-054704-srvdeep.md` (four walking bots, fresh world), `-052937-t2.md`,
`-053106-t2deep.md` (flat world, mobs), `-053844-t3.md`, `-054229-t3deep.md` (worldgen), `-055555-t5boot.md` (boot).

## 0. Intake

<!-- generated:status_index begin open_work sha1=0dde2f7ce7c5 -->
**Open work** (generated from `todo/rows/*.csv` by `tools/status_index.py`; change a row with `tools/todo.py`). Status: 22 open TODO rows (Bug 3, Planned 16, Testing 3), 1 Complete.

| Id | Status | Tests | Change |
|---|---|---|---|
| `hearth-and-harvest #7` | Bug | S | Scratch FAIL SQ-HH-1563 (r1128q step 28): judged FAIL, cause not read yet |
| `performance-and-server #19` | Bug | S P | Swap scan of new chunks: ItemMerges reads every container slot, which unpacks unopened loot chests and stalls the server tick |
| `raspberry-pie-publish #39` | Bug | CQ-RPS-15 | Already Tasted page hover: verify and fix |
| `generators-and-tests #32` | Planned | S | Reruns pull in what a row depends on: captures, bots, forceloads and toml edits made by earlier rows of its section |
| `generators-and-tests #33` | Planned | S | perfBot bots acknowledge teleports as a client does |
| `generators-and-tests #34` | Planned | S | Dated test baselines refreshed from a gate boot, diffs ignore absent mods |
| `generators-and-tests #35` | Planned | S | Target finder for rows that need a biome or structure: located fixture coordinates per seed |
| `generators-and-tests #36` | Planned | S | Row lint pre-checks: ids and commands against the dumps, namespaces against the modset, looks without a read, rejects matching the row's own echo, random-tick odds |
| `generators-and-tests #37` | Planned | S | qrun reads a row's log across the midnight log rotation; wait-until-state verb instead of fixed tick warps |
| `generators-and-tests #38` | Planned | S | Devtools verbs for mechanics rows: real villager sleep in a bed, read trade offers |
| `generators-and-tests #39` | Planned | C | Capture driver: clicks on scaled screens, JEI search by API with a result count, sp.sh wait outside the instance, capture jars copied not hard-linked |
| `generators-and-tests #40` | Planned | S C | Rewrite pass of the r1126q, r1128q and r1129pf not-simple batch faults after the tool fixes |
| `performance-and-server #20` | Planned | C P | JEI start 1 to 2 s slower on the perf jars: A/B the loading hooks (JEI stages, filter parts) |
| `performance-and-server #21` | Planned | S C P | Perf hook overhead: entity and block entity hooks time every call; per-call counting; reload listener split and chunk wait totals in the report |
| `performance-and-server #23` | Planned | S P | Creative Calendar season lookup loads chunks during random ticks |
| `performance-and-server #24` | Planned | S P | Creative Oxidation property check per random tick: cache per block state |
| `performance-and-server #25` | Planned | C P | Entity costs in Workspace: Quark glass frames, Cloud Storage balloons and every water-pathing mob (deep capture, then a fix per mob) |
| `performance-and-server #26` | Planned | C P | Serene Seasons melt interval: A/B 4, 8, 16 |
| `performance-and-server #27` | Planned | C P | Render distance 8 in the dev instance; pack default stays vanilla 12 for new installs (owner, 2026-11-29) |
| `new-blocks #1` | Testing | S | Scratch FAIL SQ-PS15-27 (r1128q step 44): stick use on ice gives no use line; dragon armor values read 9/12/11/8 |
| `seasoning #30` | Testing | S | Scratch FAIL SQ-PS15-07 (r1128q step 42): Salt Melt use on ice, use-count line missing (0 of 1) |
| `tooltips #21` | Testing | C | Duplicate mod name line in item tooltips (Sapling / Minecraft / Pottable / Minecraft) |
<!-- generated:status_index end open_work -->

State of the r1126q faults now: of the 173 BATCH-FAULT, HARNESS and INCONCLUSIVE ids, 83 ran again in r1128q steps
1 to 58 (PASS 56, BATCH-FAULT 16, FAIL 6, INCONCLUSIVE 2, HARNESS 1, OWNER 1), 43 sit in r1128q steps 59 to 87 (running),
47 were never rerun (r1126q R1 or R2a rows outside the r1128q list). Fixed in-run and only waiting for a rerun
(`perf/runs/r1128q/rerun.txt`): SQ-BREED-03, SQ-FCK-14, SQ-SWP-06, SQ-FO-13, -15, SQ-HH-1502, -439, SQ-NDM-05,
SQ-PS15-17, -18, SQ-PS15B-10, SQ-PST-11b, SQ-MDP-06, SQ-RFX-15, SQ-CDNS-11 (product fix ec8b35ea0).

| # | Item (owner's words / finding) | Class | Finding |
|---|---|---|---|
| I1 | "fix the known batch test failures" | open -> ruled (R1) | Two readings: batch faults only (harness, row text, mod sets, timing), or also the product FAILs of the same runs. Product FAILs open now: SQ-HH-1563, SQ-PS15-07, SQ-PS15-27 (no TODO row), SQ-JFP-01b (`jars #15`), SQ-MND-18 (`blocks/framed-and-decor #6`), SQ-FDB-07 (`creativedelight/members #53`), SQ-ROLL-11 (owner ruling on `food/types-and-tuning #3`). Ruled R1: faults only; new Bug rows `hearth-and-harvest #7`, `seasoning #30`, `new-blocks #1` for the three without a row |
| I2 | Reruns lose setup made by an earlier row of the section | premise, confirmed | Captures and bots come from sibling rows: SQ-HH-1502 relied on SQ-HH-1500's bot, SQ-RB-22 on captures S5JA / S5JT, SQ-PS15-18 on L0, SQ-HH-439 on FL; SQ-HH-322 needed SQ-HH-321 added by hand (run doc 2026-11-28 7). `qrerun.py` takes ids only |
| I3 | Bots cannot do what a client does | premise, confirmed | Forgiving Void needs `connection.awaitingPositionFromClient == null`; perfBot never answers a teleport (`misc-gameplay #3` log, C4). SQ-TSY-01 needs the lazy first-player datapack sync. NumaRevive turns `/kill` into a critical state (r1129g 8.3) |
| I4 | Rows diff against old baselines | premise, confirmed | SQ-RFX-33 (2026-11-21 dump: 335 `canned_goods:*` CHANGED, `powergrid:zap_projectile` lost in a set without Power Grid), SQ-LOOT-03 (2026-11-17 loot baseline), SQ-TIE-01 (`wgp_new` 2026-10-27, before the namespace move), SQ-SLT-04 (285 vs 290), SQ-FO-01 (358 vs 368), SQ-GLD-11 (milk removed 2026-11-22) |
| I5 | The scratch world has no target near the row | premise, confirmed | `Could not find a biome of type minecraft:mushroom_fields` (SQ-FGD-15, s51), jungle without banana stalks (SQ-MG-19), no jungle source (SQ-MG-18), sky_village_islands only on a W2 boot (SQ-META31-02), hut far from the coven (SQ-META31-07), probe stand at y 300 (SQ-PSM-03), SQ-PSM-05, SQ-SVA-03 (5 villages), SQ-FGD-12m, -15c (mooshroom specks). 1.19.2 has no `/fillbiome` |
| I6 | Mod set or prep misses what the row uses | premise, confirmed | SQ-SALT2-14 (Power Grid), SQ-UPG-14 (Storage Delight in `release_1202`), SQ-WCD-04 (never sets `wildCrops=false`), SQ-HT-02 (`spawn-animals=false` discards summoned horses) |
| I7 | Timing, random odds, log rotation | premise, confirmed | Fixed in-run: SQ-PS15-17 (N=30 drops all layers), SQ-RFX-15 (warp 170 < 320-tick cook), SQ-MELT-20 (5% roll, 24000 ticks), SQ-FCK-14. Open: SQ-BREED-03 (latest.log rotated at midnight inside the row), SQ-UC-02 (nothing ticked), SQ-EF-05 (server 40 to 48 s behind), SQ-PS15B-10 (airborne sample), SQ-PS15B-23 (9 of 10 mobs gone, unproven), SQ-MELT-11, -18 (same 6000-tick flake risk as -20) |
| I8 | Row text vs verb output; looks without a read | premise, confirmed | Fixed in-run: SQ-FO-13, -15 (tail mixing), SQ-SWP-06 (reject over the whole log), SQ-OXD-07 (reject matches its own echo), SQ-PST-11b, SQ-NDM-05. Open: SQ-AR-01 (`rdetail` prints `ingredients=-` for IE blueprints; `note_block`), SQ-MDL-02, SQ-VH-07, SQ-SHB-03 (no forceload), SQ-OB-10 (no bot), SQ-OXD-01, -08, SQ-OXD-13, SQ-FSD-04, -08, SQ-CDFO-03, SQ-BOT-08, SQ-FCK-09 (looks with no log line) |
| I9 | Row names removed or renamed things | premise, confirmed | SQ-MDP-06 (cups removed; fixed), SQ-MOB-N6 (`cespawnbox` -> `cwgspawnbox`), SQ-LE-06 (structure set, not tag), SQ-MDP-14 (unproven). This is `#31`'s writer pre-check idea |
| I10 | Mechanics the harness cannot drive | premise, confirmed | SQ-PF-13 (a vanilla villager summoned with sleep NBT wakes in 2 s, also on the release Compat: needs a real `startSleeping`), SQ-CMP-45 (no trade verb, uses `execute if data`), SQ-IPO-02 (Immersive Posts truss), SQ-OXD-06 (break drop not found), CQ-PF-02 (no batch) |
| I11 | Client capture gaps | premise, confirmed | `cdevcapture/Widgets.java` `click_widget` misses on the scaled Diet Log screen (plan_wave1_rebuild.md 7; CQ-RPS-14, -15 scroll instead); JEI search is not typed, so CQ-PF-04 compared no search counts and SQ-MG-20 is an owner look; CQ-PF-03: `sp.sh wait` attaches only to a JVM whose cwd is the instance; CQ-CMP-41 crashed when another session installed a jar under the capture client (GAME/mods holds hard links) |
| I12 | Steps 59 to 87 of r1128q | open (pending) | Running in another session; raw so far steps 60 to 74: LOOK 16, PASS 8, FAIL 6. Slot in section 3.2 |
| P1 | Swap scan stalls (`performance-and-server #19`) | premise, confirmed | `ItemMerges.java:197-200` reads slots with `Container.getItem`, which unpacks a `RandomizableContainerBlockEntity` loot table; `:264` takes every Container block entity; `:378-402` scans queued chunks with no budget. 1.63 ms/tick (7.2%), calls to 3.56 s, ticks to 6.67 s (srvshallow). Also a gameplay side effect: loot rolled at chunk load, without the opener |
| P2 | JEI search cache (P5, `#13`) | clear | Search strings 8.5 s of the 12.8 s filter (tooltips 6.08 s, colors 2.15 s; pf06 `JeiFilterPart`); designed in plan_load_tick_perf.md Phase 3, rulings R4 to R6 |
| P3 | P4 part 1b (`#12`) | premise, confirmed | `kubejs/assets/creativedelight/kubejs/_qol/placeable_tooltip.js` still runs `addAdvancedToAll` (strip 5 keys, 5 tag checks per item); Java hook ready: `AllItemTooltips.register(order, ...)`, Creative Delight's slot is 200 (`AllItemTooltips.java` javadoc). Cost not measured |
| P4 | JEI start 1 to 2 s slower on the perf jars | premise, open | Create registration 1.8 -> 2.7 s in paired joins; T5 hooks (`JeiStage`, `JeiFilterPart` timing 25% of 24,693 calls per part) suspected, not A/B'd |
| P5 | Entity and block entity hooks time every call (perf.md 3.6) | premise, confirmed | perf.md: about 2.4 us per entity tick on this HPET machine; Workspace ticks 1,950 entities per tick, so about 4.7 ms per tick while a recording runs (estimate). Remaining 0.95 ms of SQ-PF-16 is per-call counting. Recording only: off, one static boolean per hook |
| P6 | Render distance 32 | open -> ruled (R3) | Workspace (8,600 loaded chunks): chunk-count costs `tickChunks` 8.9, ModernFix `getTickingChunk` 3.9, `purgeStaleTickets` 3.0, `sortContainersToTick` 2.8, Immersive Portals `EntitySync` 2.7, `NaturalSpawner.createState` 2.0 ms/tick (pf06, sampled): about 23 of 48.5 ms. The owner's `options.txt` has 32 / simulation 5 |
| P7 | Quark glass frames, Cloud Storage balloons, hammerhead sharks | open -> ruled (R7, R8) | Glass frames: 1,536 ticked, 2.17 ms/tick server, renderer 5.65 ms/frame (488 per frame). Balloons: 61, 1.18 ms/tick, 0.67 ms/frame. Hammerhead shark: 2.08 ms/tick and slow ticks to 986 ms in the baseline, a path search of 1,450 ms (pf06). Upstream; deep capture not yet taken |
| P8 | Serene Seasons random updates | premise | Already throttled: Creative Calendar `SereneSeasonsMeltThrottleMixin`, `seasonsMeltIntervalTicks = 4`; still 2.03 ms sampled, 1.57 ms measured (pf06) |
| P9 | Creative Calendar season lookup | premise, confirmed | `SeasonTypes#resolve` waited on chunks 5 times, 4.19 s, longest 2.38 s, inside random ticks (srvshallow chunk waits) |
| P10 | Creative Oxidation property check | premise, confirmed | `OxidationProperties#hasProperties` 0.68 ms/tick (srvshallow) to 1.25 ms/tick (srvdeep), sampled, in random ticks |
| P11 | Immersive Portals chunk waits under walking bots | premise | 9.62 ms/tick (42%), the collision redirect is where an entity first touches an ungenerated chunk: world generation on the server thread, not portal code. Remedy is pregeneration (Chunky in the pack) |
| P12 | Report readings | premise, confirmed | Reload listeners show prepare 0.0 s and about 10 s apply for every listener in reload 1 (pf06 Loading): barrier wall time read as CPU. t2 top causes list `StructureSpawnBoxes#lookup` chunk waits at 2.17 ms/tick while its chunk wait table holds one 6 ms wait |
| P13 | Small upstream items | clear | Blueprint `getNoiseBiome` 1.08 ms (tasks between ticks), MCA `ReaperSpawner` one 8.5 s chunk wait, Cozy's Improved Cats `PotentialSpawns` 0.18 ms (Workspace; 2.18 ms in the spawn-heavy flat test), Lightman's Currency thread 13.6 s CPU during join (off the main thread), Alex's Mobs and Hearth and Harvest crow `AllowDespawn` listeners 0.55, 0.52 ms (mean 1.4 us, near the clock floor). No action; rechecked after P5 |

## 1. Owner rulings

| # | Item (owner's words) | Class | Ruling | Date | Source |
|---|---|---|---|---|---|
| D1 | I2 to I11 order | clear | Fix each root cause in the tools first, then one rewrite pass of the rows it covers | 2026-11-29 | agent default, unconfirmed |
| D2 | P1 to P13 | clear | Our code is fixed; config and upstream items are measured first and wait for a ruling; no Compat mixin on a third-party mod without one | 2026-11-29 | agent default, unconfirmed |
| D3 | P8 | clear | A/B intervals 4, 8, 16 on a Workspace copy before changing `seasonsMeltIntervalTicks` | 2026-11-29 | agent default, unconfirmed |
| D4 | I12 | clear | Steps 59 to 87 fold into the groups of section 3 when judged; no new group without a new root cause | 2026-11-29 | agent default, unconfirmed |
| D5 | Capture world | clear | As plan_load_tick_perf.md R15: a throwaway copy of `Workspace`, same render distance as the baseline, deleted after | 2026-11-29 | agent default, unconfirmed (R15 carried over) |
| R1 | I1 scope | open | Faults only; product FAILs stay on their rows; add TODO rows for SQ-HH-1563, SQ-PS15-07, SQ-PS15-27 | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R2 | P1 swap scan fix | open | Skip containers with an unrolled loot table, plus a 2 ms per-tick scan budget | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R3 | P6 render distance | open | "set pack default to 12, set dev instance to 8"; no A/B (replaces B7 `#22`). Perf baselines from now on compare at the new distance (the 2026-11-28 Workspace baseline was 32) | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R4 | P2 JEI cache timing | open | After the Creative Delight tooltip move (B5) and the JEI hook A/B (B6) | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R5 | I5 targets | open | Target finder: census boot, a CSV per seed (no saved fixture worlds) | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R6 | P5 hook stride | open | Entity and block entity hooks stride at the normal level, every call at the deep level | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R7 | P7 glass frames | open | Deep capture first, then decide | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R8 | P7 sharks | open | "deep capture, then chose fix. expand to other water pathfinders": the capture covers every water-pathing mob, fix chosen after | 2026-11-29 | AskUserQuestion 2026-11-29 |
| D6 | R3 route | clear | The pack ships no `options.txt` (build_deploy.py trees: kubejs, config, defaultconfigs, server; JEI, Rubidium and Sodium Extra option files are player files), so "pack default 12" is a Creative Common client first-launch default: applied once when the game writes a new `options.txt` (no player setting overwritten), switch and value in `creativecommon-client.toml` | 2026-11-29 | agent default, unconfirmed |
| R9 | D6 follow-up: pack default for existing installs | open | "Only new installs": no code and no bullet; vanilla's 12 covers new installs, existing settings are left alone; B7 is the dev instance only | 2026-11-29 | AskUserQuestion 2026-11-29 |

### 1b. Owner questions

Asked 2026-11-29 (Q1 to Q8); answers are R1 to R8 above.

## 2. Rows

| Phase | Row | New / existing |
|---|---|---|
| A1 | `generators-and-tests #32` (rerun dependencies) | new |
| A2 | `generators-and-tests #33` (perfBot teleport ack); cites `misc-gameplay #3` | new |
| A3 | `generators-and-tests #34` (dated baselines) | new |
| A4 | `generators-and-tests #35` (target finder) | new |
| A5 | `generators-and-tests #36` (row lint pre-checks; `#31` writer idea) | new |
| A6 | `generators-and-tests #37` (log rotation, wait-until verb) | new |
| A7 | `generators-and-tests #38` (Devtools verbs) | new |
| A8 | `generators-and-tests #39` (capture driver) | new |
| A9 | `generators-and-tests #40` (rewrite pass); `#31` open items moved here | new |
| B1 | `performance-and-server #19` (swap scan) | existing (plan set) |
| B2 | `performance-and-server #21` (hook overhead, report readings) | new |
| B3 | `performance-and-server #23` (Calendar season lookup) | new |
| B4 | `performance-and-server #24` (Oxidation property cache) | new |
| B5 | `performance-and-server #12` part 1b (placeable tooltip to Java) | existing (log) |
| B6 | `performance-and-server #20` (JEI hooks A/B) | new |
| B7 | `performance-and-server #27` (render distance 12 pack default, 8 dev); `#22` closed as superseded | new |
| B8 | `performance-and-server #25` (entity costs: glass frames, balloons, sharks) | new |
| B9 | `performance-and-server #26` (Serene Seasons interval A/B) | new |
| B10 | `performance-and-server #13` (JEI cache, P5) | existing, design in plan_load_tick_perf.md |
| R1 | `hearth-and-harvest #7` (SQ-HH-1563), `seasoning #30` (SQ-PS15-07), `new-blocks #1` (SQ-PS15-27) | new (Bug) |
| - | Tooltip bug "Duplicate mod-name and Placeable tooltip lines": another agent adds its row and fixes it; cite its id here when it exists (B5 touches the same placeable lines) | reference |

## 3. Part A: batch faults by root cause

### 3.1 Groups

Rows covered: open ids (fixed in-run ids waiting for a rerun are in section 0 and not counted).

| Group | Root cause | Fix | Owner | Row | Rows covered (open) |
|---|---|---|---|---|---|
| A1 | Rerun drops what a sibling row set up | `qrerun.py` / `qrun.py plan`: a row's `capture` names, `pbot spawn` names, `forceload` and `toml` steps are traced to the row that makes them; reruns pull that row in (marked setup-only, its own verdict not recorded). New row directive `@needs SQ-X` for what tracing misses; lint: a row that reads a capture or bot no earlier row of its file makes | tool + row text | #32 | 8: SQ-RB-22, SQ-OB-10, SQ-HH-301, SQ-HOP-15, SQ-UPG-06, -09, -10, -11 |
| A2 | perfBot is not a client | perfBot `BotConnection` answers each `teleport` with the accept-teleport handling a client sends (clears `awaitingPositionFromClient`), on by default, `pbot ack off` for rows that test the wait; SQ-TSY-01 moves to a client row (lazy first-player sync); NumaRevive drop stays a row note | tool (Devtools) + row text | #33 | 3: SQ-CWG-09, SQ-SPF-72, SQ-TSY-01 |
| A3 | Baselines older than the pack | `tools/scratch_query/qbaseline.py refresh NAME`: re-dumps a baseline (tags, loot, recipes, worldgen census, foods) from a gate boot into `perf/baselines/NAME-<date>/` with the jar stamps; rows name a baseline, not a date; diffs drop namespaces absent from the row's mod set (Power Grid, Snow! Real Magic). Counts come from the doc table, not a literal. SQ-RFX-33's 335 `canned_goods` CHANGED lines get one product premise check before the refresh hides them | tool + row text | #34 | 6: SQ-RFX-33, SQ-LOOT-03, SQ-TIE-01, SQ-SLT-04, SQ-FO-01, SQ-GLD-11 |
| A4 | The world has no target near the row | `tools/scratch_query/qtarget.py`: for a seed, locate each biome and structure the queue names (from a census boot with Chunky), store `perf/fixtures/targets-<seed>.csv` (target, x, z, distance); rows use `@target minecraft:mushroom_fields` which fills `$TX $TZ` and forceloads; a target missing within the cap makes the row INCONCLUSIVE with the reason, never a timeout. Structures that `/cdevplace` can place keep doing that | tool + row text | #35 | 11: SQ-FGD-15, -15c, -12m, SQ-MG-18, -19, SQ-META31-02, -07, SQ-PSM-03, -05, SQ-SVA-03, SQ-HCS-03 |
| A5 | Row text that cannot match the product or the verbs | One lint pass in `qlint` (writer pre-check, `#31` idea): every `namespace:id` against the item, block, entity and structure dumps plus the swap and removed lists; every command root against the command tree dump; namespaces against the row's mod set; a `look` with no read step before it (no verb, no `data get`, no `expect`); a reject that matches the row's own command text; `randomtick N` and odds annotations (`@odds p rolls`) warn when the miss chance is over 1% | tool | #36 | 13: SQ-AR-01, SQ-MDL-02, SQ-VH-07, SQ-SHB-03, SQ-OXD-01, -08, -13, SQ-FSD-04, -08, SQ-CDFO-03, SQ-BOT-08, SQ-FCK-09, SQ-MOB-N6 (and as a guard: SQ-UPG-14, SQ-WCD-04, SQ-HT-02, SQ-SALT2-14) ; note 2026-11-29 (r1129ccr, owner ruling): `qrun.py plan --jars` marks every row of a jar stale after any rebuild; replace the forced --jars with a per-row changed-code check like perf/runs/r1129ccr/select/stale_check.py (sources and code paths a row tests, diffed between its last PASS stamp and HEAD): 247 jar-changed rows -> 72 kept |
| A6 | Timing | `qrun.py` reads a row's segment across a midnight rotation (`logs/*.log.gz` of the boot plus `latest.log`); Devtools `cdevtest waituntil POS STATE TIMEOUT` (and an entity count form) replaces fixed tick warps for slow random rolls; a place or locate step waits on the server's tick rate, not a fixed 120 s | tool (qrun, Devtools) | #37 | 6: SQ-BREED-03, SQ-UC-02, SQ-EF-05, SQ-PS15B-23, SQ-MELT-11, -18 (flake risk) ; done 2026-11-29 (r1128q runner, owner request): SQ-FN-02 rolls each of its 10 table and biome bursts at `pace 0.02` (was the batch default pace 2: 5000 spawns, 2.8 h; now about 5 to 30 min), lint clean; the r1128q step 80 run was stopped at 3715 of 5000 and the row reruns at the end of r1128q |
| A7 | Mechanics the harness cannot drive | Devtools verbs: `cdevtest sleep ENTITY BEDPOS` (real `startSleeping`, villager and player), `cdevtest trades ENTITY` (offers as lines), `cdevtest drops POS` (break drops with their entity ids, for SQ-OXD-06); SQ-IPO-02 uses Immersive Posts' own use path through a bot | tool (Devtools) + row text | #38 | 5: SQ-PF-13, SQ-CMP-45, SQ-OXD-06, SQ-IPO-02, CQ-PF-02 ; note 2026-11-29 (SQ-FN-02): a loot table sampler, `cdevtest lootroll TABLE N [origin=X,Y,Z]` rolling any loot table N times with an origin and printing counts by item, without item entities (`cdevtest loot` rolls block drops only) |
| A8 | Client capture driver | `click_widget` maps through the screen's own scale (Diet Log); `jei_search TEXT` sets the filter through JEI's runtime and prints the result count and first ids; `sp.sh wait --pid PID` for a JVM outside the instance; `run_captures.py serve` copies own jars into GAME/mods instead of hard links | tool (Devtools, client_capture) | #39 | 5: CQ-PF-04, SQ-MG-20 (to a client row), CQ-RPS-14, -15 (back to clicks), CQ-PF-03 |
| A9 | Rewrite pass | doc-pass agent rewrites the rows of A1 to A8 on the new tools; `.qb` lint 0 errors; product questions found in the pass go to their rows | row text | #40 | all of the above |

Not in this plan (product FAILs, on their rows, R1): SQ-HH-1563 (`hearth-and-harvest #7`), SQ-PS15-07 (`seasoning #30`), SQ-PS15-27 (`new-blocks #1`), SQ-JFP-01b, SQ-MND-18,
SQ-FDB-07, SQ-ROLL-11.

### 3.2 Slot: r1128q steps 59 to 87 (pending)

Another session runs these steps; fold their verdicts in when judged (D4). r1126q fault ids in the slot (43):
SQ-SALT2-10, -12, -14, -16, -17, -19, SQ-SPF-14, -51, -70, SQ-STN-04, SQ-UPG-01, SQ-NEST-01, SQ-BLC-01, -02, -03,
SQ-EF-02, -06, -10, SQ-FSD-03, -06, SQ-HH-303, -314, -318, -322, SQ-HOP-06, SQ-META31-05, SQ-MIN-03, SQ-MT-06,
SQ-PSD-07, SQ-PSM-02, SQ-DW-02, -03, SQ-FGD-12, SQ-LE-06, SQ-RD-27, SQ-VP-15, -16, SQ-WCD-02, -06, SQ-SB-05, -06, -07,
-08.

| Step range | Judged | New batch faults | Group | Notes |
|---|---|---|---|---|
| 59 to 74 | pending | | | |
| 75 to 87 | pending | | | |

## 4. Part B: performance

### 4.1 Ranked

Ranked by measured cost to a player; ms/tick on the owner's `Workspace` unless marked "bots" (fresh world, four
walking bots). Sampled values are shares times the mean tick.

| Rank | Item | Cost | Ours / config / upstream | Measure first | Row |
|---|---|---|---|---|---|
| 1 | Loaded-chunk costs at render distance 32 | about 23 ms/tick of 48.5 (six chunk-count items, P6) | config | no: ruled R3 (12 pack default, 8 dev) | #27 |
| 2 | JEI search strings at every join | 8.5 s of the 12.8 s filter; JEI start 23.5 to 25.7 s | ours (Common) | no (measured) | #13 |
| 3 | Quark glass frames | 2.17 ms/tick + 5.65 ms/frame (18 fps mean, frame 52 ms) | upstream / world content | yes: deep capture of its tick and renderer | #25 |
| 4 | Swap scan of new chunks | bots: 1.63 ms/tick, ticks to 6.67 s; loot rolled at load | ours (Common) | no | #19 |
| 5 | Water-pathing mobs (hammerhead shark first) | 2.08 ms/tick, ticks to 986 ms (baseline, sharks) | upstream (Alex's Mobs and others, R8) | yes: deep path table for every water pather | #25 |
| 6 | Serene Seasons random updates | 1.57 ms measured, 2.03 sampled, at interval 4 | config (Calendar) | yes: 4, 8, 16 | #26 |
| 7 | Cloud Storage balloons | 1.18 ms/tick + 0.67 ms/frame | upstream / world content | yes | #25 |
| 8 | Creative Oxidation property check | bots: 0.68 to 1.25 ms/tick | ours | no | #24 |
| 9 | Creative Calendar season lookup | bots: 4.19 s of chunk waits, longest 2.38 s | ours | no | #23 |
| 10 | JEI start slower on perf jars | 1 to 2 s per join | ours (perf hooks) | yes: A/B hooks on/off | #20 |
| 11 | Entity hooks while recording | about 4.7 ms/tick on Workspace (estimate), plus 0.95 ms counting | ours (tool; recordings only) | after B2 | #21 |
| 12 | Placeable tooltip script | unmeasured, expected under 1 s | ours (Creative Delight) | measured by B6 | #12 |
| - | Immersive Portals chunk waits | bots: 9.62 ms/tick | upstream; world generation | no action: pregenerate servers | - |
| - | P13 small items | 0.2 to 1.1 ms each | upstream | recheck after B2 | - |

### 4.2 B1 to B5: our code (one impl session)

| Phase | Row | Fix | Jar | Tests | Changelog |
|---|---|---|---|---|---|
| B1 | `#19` | `ItemMerges`: skip a `RandomizableContainerBlockEntity` whose loot table is still set (read the field through an accessor, never `getItem`); those are rewritten on open by `onContainerOpen` (`ItemMerges.java:313`). Queued chunk scan gets a per-tick budget of 2 ms (R2, config key) and carries the rest to the next tick. Same for container entities (`:291`, chest minecarts with loot) | Common | SQ-SWP new row (loot chest in a fresh chunk keeps its `LootTable` tag until opened, merged stacks still rewritten in opened chests), SQ-PF new bot-load row (no tick over 1 s from `ItemMerges`) | yes: fixed server stalls and early loot rolls when new chunks with chests load (R2) |
| B2 | `#21` | Entity and block entity hooks take a stride like the T2 kinds (normal level), every call at the deep level (R6); counting stays per call but in a plain int array per hook kind; report: reload listeners show CPU per listener from `prepare` and `apply` events, not the barrier wall time; the chunk wait total in Top causes equals the chunk wait table | Common, tools/perf | SQ-PF-16 A/B again (on minus off inside the spread), CQ-PF-06 report rows | no (tooling) |
| B3 | `#23` | `SeasonTypes.resolve`: read the biome with `getChunkNow` / a loaded check, fall back to the cached type of the chunk; never load a neighbor chunk from a random tick | Calendar | SQ-CAL new row (bot load: no chunk wait under `SeasonTypes`), existing season rows | yes: fixed short server freezes while exploring |
| B4 | `#24` | `OxidationProperties.hasProperties`: answer from a per-`BlockState` cache (identity map, cleared on tag and config reload) | Oxidation | SQ-OXD existing rows (behavior), SQ-PF bot-load row | no (same behavior) |
| B5 | `#12` 1b | Creative Delight client `PlaceableTooltip.register(200, ...)` through `AllItemTooltips`: `TagKey`s resolved once, strip by `TranslatableContents` key (the 5 keys of the script), lines in the `text` color role as `PlantableTooltip` does, behind `[qol] placeableTooltips`; the script becomes an empty stub (as plantable did) | CD | CQ-PF-04 rerun (tooltip lines of 1,549 items identical to pass B0, `readsB0.txt`), CQ-PF JEI join times | no (same lines) |

### 4.3 B6 to B9: measurement pass (one client and one server capture block)

On a throwaway `Workspace` copy (D5), three joins per variant, interleaved. JFR from launch.

| Phase | Row | Measure | Decides |
|---|---|---|---|
| B6 | `#20` | JEI start and Create registration with the T5 JEI mixins on and off (system property switch added in B2 if missing) | whether the JEI hooks become deep-only |
| B8 | `#25` | Deep window on the glass frame wall, the balloons and the water-pathing mobs (R8): tick and renderer split, path search nodes and time per type. Candidates (class scan of `mods/` 2026-11-29 for `WaterBoundPathNavigation`: Alex's Mobs, Upgrade Aquatic, Domestication Innovation, Little Logistics; plus each mod's own navigation subclasses and vanilla fish, squid, dolphin, guardian, turtle, axolotl, frog, drowned; nested Creative Delight members not scanned) | glass frames (R7) and a fix per water pather (R8) |
| B9 | `#26` | `seasonsMeltIntervalTicks` 4, 8, 16: listener ms/tick and a melt-rate read (snow layers melted per hour on a fixed patch) | D3 value |

### 4.3b B7: render distance (R3, config; not while a scratch run is running)

| Phase | Row | Change | Files | Tests | Changelog |
|---|---|---|---|---|---|
| B7 | `#27` | Pack default (R9): no change, vanilla 1.19.2 already defaults new installs to 12; no code, no config, no changelog bullet. Dev instance: the instance's own `options.txt` `renderDistance:8` (player file, never tracked or shipped). The capture defaults (client_capture.md, `renderDistance:6`) stay | Common (client), config | CQ-PF new row: fresh game folder reads 12; existing `options.txt` unchanged | open premise: vanilla 1.19.2 already defaults to 12 on a 64-bit JVM (`Options` constructor), so a first-launch default changes nothing for new installs; only a one-time lowering of existing `options.txt` values above 12 would. Ask before building (which installs, bullet then "Render distance lowered to 12 [kept]") |

Perf baselines from R3 on compare at the new distance: B6, B8, B9 run at render distance 8 on the Workspace copy; the 2026-11-28 baseline (32) stays the old reference only.

### 4.4 B10: JEI cache

`#13` as designed in plan_load_tick_perf.md Phase 3 (rulings R4 to R6), after B5 and B6 so its gain is measured
against the final tooltip code (R4).

## 5. Verification

Queue rows take these prefixes (test_prefix_index.md): `PROC-` offline qtests for the qrun, qrerun, qlint,
qbaseline and qtarget changes (from PROC-43); `SQ-CDV-` for the Devtools verbs and the perfBot ack (A2, A6, A7);
`CQ-CC-` for the capture driver (A8); `SQ-PF-` / `CQ-PF-` for B2, B6 to B9 (from SQ-PF-22, CQ-PF-08); `SQ-SWP-` for
B1; `SQ-CAL-` for B3; `SQ-OXD-` for B4. Every A group closes with a rerun drive of its covered ids on the new tools
(qrun drive, NOSWAP=1). Product checks: SQ-CWG-09, SQ-SPF-72 pass with the ack on (Forgiving Void lifts the bot).

## 6. Order and commits

1. A1, A5, A6 (qrun part), A3 tool parts: tools only, no game; offline PROC qtests. Commit per row.
2. One Devtools build for A2, A6 (verb), A7, A8; install (`installToMods`).
3. B1 to B5 in one impl session: Common (B1, B2), Calendar (B3), Oxidation (B4), Creative Delight (B5); one build and
   install per jar. Changelog bullets for B1 and B3 in `unreleased.md` with the build.
4. A4 target census boot and the B6, B8, B9 measurement pass (at render distance 8) (scratch runs, when the owner says to run; queue rows written in
   steps 1 to 3).
5. A9 rewrite pass (doc-pass agent) once the r1128q slot (3.2) is judged and the tools are in; then the rerun drive.
6. B10 JEI cache (`#13`) after B5 and B6 (R4).
7. B7 render distance (`#27`) once the running scratch rerun has ended; before the B6 to B9 measurements so they run at the new distance.

Commits: by path, generated output in its own commit, push `git push origin HEAD:agent_staging`.
