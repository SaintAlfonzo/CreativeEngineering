<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Plan: pack 1.3.1 (the next update after 1.3.0)

**Type:** plan ([layout.md](todo/layout.md)). The running record of this update: scope, rulings, order, what was built
and run. Several agents add to it; each adds a line to section 13.

- **Status of a change:** only in its TODO row (`python3 tools/todo.py find --plan plan_1.3.1.md --open`).
- **Open decisions:** only in [plan_1.3.1_decisions.md](plan_1.3.1_decisions.md). An answer becomes a ruling here and leaves that file.
- **Separate:** [plan_combined_other_jars.md](old_plans_need_execute/plan_combined_other_jars.md) (Delight, Brewing, Engineering, Equipment, Worldgen, Oxidation, Flesh), [plan_flesh_2.md](plan_flesh_2.md), [plan_creative_worldgen_snow.md](plan_creative_worldgen_snow.md), [plan_scratch_testing.md](plan_scratch_testing.md) (scratch test tool rows of Generators and Tests, moved there 2026-12-04).

## Contents

| Section | Holds |
|---|---|
| 0 | Owner rulings and settled decisions |
| 1 | Bugs moved from 1.3.0, other open bugs, 1.3.0 leftovers |
| 2 | Publish errors E1 to E37 |
| 3 | Wave 1 update: Common, Compat, Raspberry Pie jars |
| 4 to 7 | Rows of the merged plans, by id |
| 8 | Raspberry Pie 2.0.0: XP from new foods |
| 10 | Snow rules |
| 11 | Execution order and scratch results |
| 13 | History |

Sections 9 and 12 moved to the decisions doc; the numbers stay because row logs cite them.

## 0. Owner rulings


| # | Item (owner's words) | Class | Ruling | Date | Source |
|---|---|---|---|---|---|
| R1 | "none of these block and will go in 1.3.01" | clear | The upgrade test, the client crash bugs, the corpse and curios item loss and the knife go to 1.3.1 | 2026-12-01 | AskUserQuestion 2026-12-01 |
| R2 | "knife vanish is in creative mod" | open | Recorded on `cooking/kitchen #35`; read as "happens in creative mode", to confirm when the row is worked | 2026-12-01 | AskUserQuestion 2026-12-01 |
| R3 | SNOW-D0, SNOW-D1: "pin snow behavior, undergoing review" | open | `mod-integration #59` Pinned; snow behavior in owner review; unpinned the same day by section 10 | 2026-12-02 | AskUserQuestion 2026-12-02 |
| R4 | F1-U5: "bell peppers coffee and cotton only spawn in hot dry grassy biomes" | conflict | All three wild crops only in hot dry grassy biomes (`farming/wild-crops #10`) | 2026-12-02 | AskUserQuestion 2026-12-02 |
| R5 | CMP-D3: "owner palette on reenabled vanilla fog, disable dh nether fog until after recolored fog is evaluated" | conflict | Owner palette on vanilla Nether fog re-enabled; Distant Horizons Nether fog off until evaluated; replaces the `creative-compat-publish #26` ruling (`#49`) | 2026-12-02 | AskUserQuestion 2026-12-02 |
| R6 | SNOW-D7: "pin, in review" | conflict | `blockrunner #24` Pinned; unpinned the same day by section 10 | 2026-12-02 | AskUserQuestion 2026-12-02 |

### 0.1. Settled decisions

Questions from the old decision lists that no longer need an answer.

| Id | Settled by |
|---|---|
| RP-1, RP-H1 | Allay gives Harmony (owner, 2026-11-22; `food-tuning #58`) |
| CR-D5, CP-2 | Portal crash rows stay pinned until seen again (owner, 2026-11-29) |
| SNOW-D0, D1, D7 | Section 10, SN-1, SN-5, SN-3 |
| F1-U5 | R4 |
| CMP-D3, P8 | R5 |
| CR-D1 | Built: `spawnRadius 0` in the test config; the 1.2.02 boot passes (r1203) |
| F2-D5 | The rabbit trap works; the test setup removed the animals (`mod-integration #44` Complete) |
| F2-D1 | Test rewritten as recommended; SQ-SPF-51 still fails, so it is a bug to diagnose (section 11.3) |
| F1-D11 | Built: `/place` skips the parts' biome checks; SQ-CWG-06 still fails, cause unproven (section 11.3) |
| SR-D7 | SQ-CGE-06 passes with Creative Compat, no change needed |
| BUG-N1 | Row added: `server-stability #5` |
| BF1 | Product fault, same cause as F1-D10 |
| RP-2, RP-3 | Closed by `raspberry-pie-publish #10` |
| CP-3 | Same as SNOW-D4 (`creative-compat-publish #35`) |
| CM-4 | Dropped, `performance-and-server #27` Complete |
| CP-1 | Stays pinned until the loot overhaul |
| RP-4, RP-5 | Order notes only: the hand-made sort (`food-tuning #15`) waits for the JEI food order |
| OJ9 | Ruled earlier (R28, R31), built later |
| OJ10, OJ11 | Closed, nothing left |
| FX-2 | 1.3.0 was copied out after the changelog reword (owner, 2026-12-04), so the record matches the machines; `--snapshot` repeated (`releases #3`) |

Prompts P1 to P7 and P9 of the wave 1 update live on as RP-D1 to RP-D5, CMP-D1, CMP-D2 and CR-D4 in the decisions doc.

## 1. Moved from 1.3.0 and other open Bug rows

### 1.1. Moved from the 1.3.0 blocker candidates

| Row or rows | What | Note |
|---|---|---|
| UPG.qb (SQ-UPG-01 to -16) | 1.2.02 world boots on the new jars with ids, items, block entities, dimensions and configs carried | r1130w2 step 77 (2026-12-01): 11 FAIL, 2 LOOK; boot 1 on the 1.2.02 jars timed out at the manifest step, so most FAILs are likely a batch fault (judge first). Players on the live server meet this on 1.3.0 |
| `performance-and-server #8` | Client SIGSEGV on a teleport into the Nether with Distant Horizons | |
| `tooling/scratch-1115-follow-ups #2` | AMD portal SIGSEGV | Pinned by the owner until seen again (2026-11-29) |
| `cooking/kitchen #35` | Knife disappears on pickup from a cutting board | R2 |
| `creative-compat-publish #36` to `#38` | Corpse and curios item loss (section 2) | |

### 1.2. Other open Bug rows

`pack/server #25` (generated falling blocks fall on first tick), `pack/server #37` (boot ERROR baseline),
`performance-and-server #19` (swap scan unpacks loot chests), `jei/jei-coverage #8` (flower crown JEI freeze),
`farming/crops #42` (grass crop season lang), `gameplay/time #4` (clock frozen while sleeping), `creative-calendar #2`
(grass does not spread), `mobs/tweaks #2` (MCA villagers glitch while sleeping), `items/jars #7` (Create pump and
Supplementaries jar), `gear-tuning #1` (Equipment NCH errors off the full pack), `hearth-and-harvest #2` and `#7`
(scratch FAILs). Any of them fixed before 1.3.0 staging simply ships in 1.3.0.

### 1.3. Left over from 1.3.0

| Item | Where |
|---|---|
| Cleanup warnings over their limit: 26 stalled In Progress rows, 1 Testing row with every tier passed, 125 rows with status words in `details`, 2 finished plans still open | [cleanup_2026-12-01.md](status/cleanup_2026-12-01.md) |

## 2. Publish errors intake (scratchpad 2026-12-01, PUBLISH ERRORS FOUND)


The update jars for Common, Compat and Raspberry Pie are planned in [plan_wave1_update.md](plans_archive/plan_wave1_update.md)
(phases U-P1 to U-P5; its in-game checks in section 2). Every item below is a row with `plan_wave1_update.md` and
source `scratchpad 2026-12-01 PUBLISH ERRORS FOUND`; the class and the owner's words are in the row details.
Open items are asked before anything that depends on them is built (skill `intake`).

| # | Row | Item | Class |
|---|---|---|---|
| E1 | `mod-integration #59` | 8 snow layers turn into a snow block | clear |
| E2 | `mod-integration #60` | No snow overlay on full snow blocks | clear |
| E3 | `mod-integration #61` | Snow layers place on ice and packed ice | clear |
| E4 | `creative-compat-publish #35` | Fleet-Footed view shift halved (fov 0.125 [0.25]) | clear |
| E5 | `raspberry-pie-publish #40` | Ladder view: 4+ unlocks on one point as 2x2, then 2x3 | open |
| E6 | `raspberry-pie-publish #41` | Vanilla diet ladder unlock order (Speed, Strength, Haste, Regeneration later; Jump Boost, Night Vision, Luck, Water Breathing earlier) | open |
| E7 | `raspberry-pie-publish #42` | Drop panel names the source: permanent, slot, this slot | clear |
| E8 | `raspberry-pie-publish #43` | Effect window docking and movable state | open |
| E9 | `raspberry-pie-publish #44` | Drop panel sums lost hearts and stats | clear |
| E10 | `raspberry-pie-publish #45` | Lost effects wrap into 2nd and 3rd columns | clear |
| E11 | `raspberry-pie-publish #46` | Effect hover tips in the diet bonus selection screens | clear |
| E12 | `raspberry-pie-publish #47` | Adjustment icon: bread instead of paper | clear 2026-12-02: bread by model reference, no texture (RP-D4) |
| E13 | `raspberry-pie-publish #48` | Carrot eaten filters on the not-eaten tab | clear |
| E14 | `raspberry-pie-publish #49` | Test: Carrot Edition history clear | clear |
| E15 | `raspberry-pie-publish #50` | Liquid Diet Log overview page, new inside texture | open (texture source) |
| E16 | `raspberry-pie-publish #51` | Diet effects in the inventory in creative mode | clear |
| E17 | `raspberry-pie-publish #52` | Inventory effects in two rows (permanent, temporary), icons closer | clear |
| E18 | `creative-compat-publish #36` | Corpse matches the player's curios layout; rings not dumped or duplicated | clear |
| E19 | `creative-compat-publish #37` | Head curio stays on the player after death | clear |
| E20 | `creative-compat-publish #38` | Elytra pops off the back curio slot on reload | clear |
| E21 | `creative-compat-publish #39` | Back-slot elytra ignores the visibility button | clear |
| E22 | `creative-compat-publish #40` | Curios face and hands slots: render and names | premise |
| E23 | `creative-compat-publish #41` | Audit: rings without the Curios ring slot (MCA and others) | clear |
| E24 | `creative-compat-publish #42` | Curios columns grow leftward with the scroll bar | clear |
| E25 | `creative-compat-publish #43` | Armor auto-fills cosmetic armor while its window is open | open |
| E26 | `creative-compat-publish #44` | Engineer's GUI on the Curios, Cosmetic Armor and Attributes screens | open |
| E27 | `creative-compat-publish #45` | Remove Team Manager and notifications buttons from the inventory | clear |
| E28 | `creative-compat-publish #46` | Cosmetic Armor and Curios buttons toggle between the two screens | clear |
| E29 | `creative-compat-publish #47` | Attributes screen collapsed by default, short descriptions, shift expands | premise |
| E30 | `creative-compat-publish #48` | Empty corpses attackable: skeleton, then broken | clear |
| E31 | `creative-compat-publish #49` | Nether fog per biome without portals, own palette, distance cap 12 chunks | conflict + premise (creative-compat-publish #26, owner 2026-11-28) |
| E32 | `blockrunner #22` | No lip between same-depth soft and sticky blocks | clear |
| E33 | `blockrunner #23` | Unripe crops show walk-through speed | clear |
| E34 | `blockrunner #24` | One snow layer: walk speed and slowdown | premise |
| E35 | `blockrunner #25` | Surrounded cobweb horizontal speed | clear |
| E36 | `generators-and-tests #43` | Client capture pipeline for mod page shots | clear |
| E37 | `generators-and-tests #44` | New Raspberry Pie page shots (missing list) | clear |

Not taken in (outside the PUBLISH ERRORS block): "pack needs to be able to ship default keybinds" and the log
warning piping (`known.log`) notes.

## 3. Wave 1 update (Creative Common, Creative Compat, Raspberry Pie)

Jars built from [plan_wave1_update.md](plans_archive/plan_wave1_update.md) (merged here). Release row: `publish-readiness #10`. Phases U-P1 to U-P5.

### 3.1. Owner rulings

| # | Item (owner's words) | Class | Ruling | Date | Source |
|---|---|---|---|---|---|
| U1 | "fold gate 2 into a future 3-jar update plan" | clear | The section 8 in-game checks no longer hold the wave 1 upload; they gate the next Common, Compat and Raspberry Pie update, on that update's jars | 2026-12-01 | chat 2026-12-01 |
| U2 | "mark any nonblocking bugs/tweaks as part of 1.3.1, along with the PUBLISH ERRORS FOUND" | clear | This update ships in pack 1.3.1; the error notes are rows E1 to E37 in plan_1.3.1.md section 3 | 2026-12-01 | chat 2026-12-01 |
| U3 | Weak Stomach vs the Nausea cap (SQ-FGD-01, -10) | open | Cap at I stays; probe and two docs say "Nausea I" | 2026-12-01 | AskUserQuestion 2026-12-01 |
| U4 | Iron door on a fan lane (SQ-OXD-14) | open | Oxidation owns it. Any Immersive Weathering exposed stage of iron can be hand-crafted into its Dustrial Decor rusty version; find the rusty blocks that have no such recipe | 2026-12-01 | AskUserQuestion 2026-12-01 |
| U5 | Wild crops (SQ-RD-26) | open | Build the 2026-11-29 ruling now (no jungle bell peppers, coffee, savanna cotton) | 2026-12-01 | AskUserQuestion 2026-12-01 |
| U6 | Flower pot drops (SQ-POT-04, -04v) | open | Diagnose first, then classify | 2026-12-01 | AskUserQuestion 2026-12-01 |
| U7 | SQ-MELT-01 | open | Rerun with the snow read before the ice melts; diagnose only if it still fails | 2026-12-01 | AskUserQuestion 2026-12-01 |
| U8 | SQ-FCB-01 | open | Clear the `recipes_to_remove.txt` backlog (45 output refs); the row stays strict | 2026-12-01 | AskUserQuestion 2026-12-01 |
| U9 | SQ-SPF-61 | open | `creativeengineering:steel_plate_block` gets a recipe; it must be the only steel plate block; a compressed steel plate block is wanted | 2026-12-01 | AskUserQuestion 2026-12-01 |
| U10 | Test infra (capture-client Xmx, teleport-acking bot, SQ-UPG Hearth boot, `/dumpall` baselines, SQ-FGD-15 forced spawn) | open | All five taken | 2026-12-01 | AskUserQuestion 2026-12-01 |
| U11 | SQ-CWG-06, SQ-IP-15 | open | Investigate both: CWG-06 a product fix (`/place` should succeed at a located desert), IP-15 one rerun | 2026-12-01 | AskUserQuestion 2026-12-01 |
| U12 | SQ-VDF-04, CQ-PS15B-01 | open | Not asked: agent default, unconfirmed. VDF-04 diagnosed batch vs product; the `wthit_snow_3` shot stays an owner look | 2026-12-01 | agent default |

### 3.2. In-game checks (moved from plan_wave1_rebuild.md section 8)

Run on the update's release jars. "Seen 2026-12-01" is the owner's in-game pass on the pre-release jars (chat
2026-12-01, the PUBLISH GOOD list in todo/scratchpad.md); it is evidence, not the verdict on the update jars.

| Rows | In-game check | Setup | Seen 2026-12-01 |
|---|---|---|---|
| CQ-CMP-14, -20 | Corpse armor and held item disappear as taken; Nether corpse is a wither skeleton; the corpse wears its own cosmetic armor, not yours | Full pack; die in creative with `/kill` (NumaRevive downs a survival player) | not covered |
| CQ-CMP-15, -19 | Cosmetic armor and curios return to their own slots by click, shift-click and Transfer Items; extra items show under Additional Items | Same | problems reported (ring slots, a head curio kept on the player); owner notes not yet taken in (skill `intake`) |
| CQ-CMP-18 | Corpse screen: armor row, curio side panel, second column past 12, slot-type tooltip on hover | Same | not covered |
| CQ-CMP-21, -22 | Player and skeleton corpses show belt, necklace and elytra until taken | Same; look from several sides | rendering good on both; taking items and the Nether skeleton not covered |
| CQ-CMP-26 | Skeleton wings show the Customizable Elytra dye and banner; vanilla elytra shows vanilla wings | Same | elytra on the skeleton good; dye and banner not named |
| CQ-CMP-41 | Through a Nether portal: clear near the portal, full fog by about 32 blocks, in the far biome's color | Full pack | not covered |
| CQ-RPI-94 | Fleet-Footed view shift follows Compat `[fleet_footed] fov`; the old Raspberry Pie value carries over | Full pack; the carry-over line is already checked in the log | not covered |
| CQ-RPS-05, -14 | Eating, respec, drop and death change diversity and the Last meals grid and history as the rows say | Raspberry Pie standalone defaults, not the pack config | not covered |
| CQ-RPS-09 | Effect picker offers the right effects per diversity level; Adjustment meal hover | Same | unlocking and Adjustment good; the hover not named |
| CQ-RPS-12 | A dedicated server's diversity table reaches the client; Liquid Diet Log order | Prepared server and client pair (server jar carries a test table) | not covered |
| CQ-RPS-15 | Food Dictionary Hardest and Easiest order the uneaten foods; Diet Log width | Standalone defaults | sort works and is remembered |

Also seen good 2026-12-01 (supporting, not section 8 rows): milestone icon switching (`raspberry-pie-publish #21`),
diet effect slot snapping and look, dense wheat slowdown, pigs on wool and honey at one height (CQ-SINK-02), dropped
items on wool, sand and slime lie on top (first half of CQ-SINK-03), 6 and 7 snow layers stop a one-block jump, cobwebs
(except the horizontal speed in a fully surrounded cell).

### 3.3. Phases

| Phase | Work | Needs |
|---|---|---|
| U-P1 | Intake of the owner's 2026-12-01 error notes for the three jars (skill `intake`): split and classified 2026-12-01 into rows E1 to E37 ([plan_1.3.1.md](plan_1.3.1.md) section 3); the open, conflict and premise items are asked before their builds | owner |
| U-P2 | Fixes, one code session | U-P1 |
| U-P3 | Release builds from a clean commit, checks on, installed | U-P2 |
| U-P4 | Section 2 checks in game on the U-P3 jars, plus the scratch rows the fixes add | U-P3 |
| U-P5 | Release (skill `release`), order Common, Compat, Raspberry Pie | U-P4 clean |

### 3.3b. Scratch run r1201 / r1130w2 fixes

Written 2026-12-01, kept as the record. Current test results: section 11.3.

Source: [scratch_run_2026-12-01.md](testing/scratch_run_2026-12-01.md) sections 1.6 to 1.8 (the owner stopped the run
2026-12-01 15:17); rulings U3 to U12. Several items live in jars outside this update (Creative Delight, Engineering,
Worldgen); they ship with their own jars, and this section sequences the work inside U-P2. Run order: cheap and certain
first; every code phase ends with a build, install and queue rows (no scratch boot unless the owner asks). Failed rows
are rerun through `rerun.txt`. Steps F0 to F5 below are the work of U-P2.


#### F0: housekeeping (doc-pass)

- Spelling FAIL: "licence" -> "license" at `feature_writeup/project_pages/creative_compat.md:201` (the file already has an uncommitted edit; check it first). Then `check_all.py --fast`.
- Add TODO rows for items without one (steel plate block, FCB backlog, Weak Stomach docs, test-infra items); log the rulings on the existing rows named below.
- Add the "no jungle bell peppers, coffee, savanna cotton" check to the SQ-RD-26 row text only if the row's expect needs the new tag names.

#### F1: rulings that are already clear

| Item | Rows | Work | TODO row |
|---|---|---|---|
| Weak Stomach | SQ-FGD-01, -10 | Change the probe and the two docs to "Nausea I"; no code | new (docs) |
| Wild crops | SQ-RD-26 | Placement is `kubejs/data/creativedelight/kubejs/_worldgen/wild_crops.json` (not Rustic `has_*` tags, not `tools/generators.json`): bell pepper moves to warm dry grassy; regenerate with `gen_crop_worldgen_table.py`; rewrite SQ-RD-26. Scope question F1-U5 (F1-U5, ruled R4); rebuild Creative Delight | `farming/wild-crops #10` |
| Iron door | SQ-OXD-14 | Delete `iron_door_to_rusty_iron_door_by_splashing` in `misc_metal_crafts.js`; fan lane then gives `exposed_iron_door`. Add the hand-craft rule: each IW exposed iron stage -> the matching Dustrial Decor rusty block (through NCH). Audit: list every Dustrial Decor rusty block in the dumps and report those with no source recipe. Tighten the row regex | `mod-integration #34` |
| Steel plate block | SQ-SPF-61 | First dump-check that `creativeengineering:steel_plate_block` is the only steel plate block (the dict also lists `davebuildingmod:*_steel_plate`; those are colored plates, not blocks, confirm). Add a compressed recipe (9 steel plates -> 1 block, and back) through NCH; update the row to check steel | `recipes/engineering #10` family, new row |
| Recipe-removal backlog | SQ-FCB-01 | Walk the 45 output refs in `recipes_to_remove.txt`: for each, either drop the item from the removal list or remove the recipe that outputs a removed item; no row relaxation | new |

#### F2: product FAILs with a known row (code)

| Fail | TODO row | Work |
|---|---|---|
| SQ-CORN-07 | `largecontent/mod-additions #24` | Read the row log in `perf/runs/r1130w2/`, fix in Corn Delight member |
| SQ-FDB-07 | `largecontent/mod-additions #18` | same |
| SQ-VTD4-04 | `creativedelight/members #37` | same (Vintage Delight member) |
| SQ-SPF-51 | `recipes/engineering #10` | recipe fix in Engineering; share the build with steel plate |
| SQ-SHB-08, -09 | `mod-integration #44` | read log, fix |
| SQ-FTH-59 | `mod-integration #39` | read log, fix |
| SQ-PF-01, -02 | `pack/server #9` | read log, fix |
| SQ-FF-26 | `baking/baked-goods #2` | read log, fix |
| SQ-FN-02, -03 | `dishes/ocean #1` | read log, fix |

Each starts by reading `perf/runs/r1130w2/sNN_res/rows/<ROW>.log` (the run doc lists the step) and states cause before editing.
One agent per member jar, never two on the same jar; Creative Delight and Common builds go through `:creativeDelight:` / `:creativeCommon:`.

#### F3: diagnoses (no edit until the cause is read)

- **SQ-POT-04, -04v** (`blocks/framed-and-decor #6`): read `s62_res/rows/SQ-POT-04.log` against SQ-POT-09; decide product vs scratch-environment (likely gamerule or loot-context difference); then fix the code or the row.
- **SQ-MELT-01** (`creative-compat-publish #34`): reorder the row to read the snow cells before the ice melts, rerun; if the Salt Block is still absent, diagnose the melting recipes in Compat.
- **SQ-CWG-06** (`structures/metas #12`): reproduce `/place creativeworldgen:meta/meteorite_desert_pyramid` at a located desert, read the template-pool and biome check; fix in Worldgen.
- **SQ-IP-15**: one rerun; if Fleeting golem still ends at 40.5/-60/40.5, classify the earlier 42.58/40.26 as the row baseline fault.
- **SQ-VDF-04**: stuffed_zucchini_boat lookup shows no sequenced assembly though `recipes.js:106` and the 2026-11-19 dump have it. Check whether the lookup reads a stale dump (batch) or the recipe is dropped on load (product).
- **Not-simple batch faults** SQ-AR-01, SQ-WCD-04, SQ-VDF-04, SQ-FCB-01 and second-fault rows (SQ-SPF-40, -52): fix the row text per the skill's run default 11.

#### F4: test infrastructure

| Item | Work |
|---|---|
| Capture-client Xmx | Lower the heap in `eval_client.py` / launcher args (9.4 GB RSS, 2.3 GB available); re-measure on the next client block |
| Teleport-acking bot | Extend the perfBot (see `perf-suite-bot-players.md`) so SQ-CWG-09 and SQ-SPF-72 can read chunks after a teleport (`misc-gameplay #3`) |
| SQ-UPG Hearth | Boot 1 crashes in Hearth's crow nest check on the old release jars: pin a Hearth jar with the crow fix for boot 1, or change the dimension step; choose by what the old-save test needs |
| `/dumpall` baselines | Run `/dumpall` in the next game session so SQ-RFX -02, -03, -08, -11, -19 and the held rows SQ-CDJ-09, SQ-MDP-05, SQ-CDFW-02, SQ-DCM-02 get fresh baselines |
| SQ-FGD-15 | Replace natural spawns with a forced-spawn setup so the mooshroom ratios can be read |

#### F5: closing the run

- Rerun list `perf/runs/r1130w2/rerun.txt` (SQ-SVA-05, SQ-RE-40, SQ-NSM-08, SQ-FF-07) plus every row touched above.
- Resume the drive: `python3 tools/scratch_query/qrun.py drive resume r1130w2` (step 205 MELT section 1 onward through 284, client block of 83 rows, end `/dumpall`), then tiers 3 and 4.
- Owner hand checks left: CQ-SINK-02, -03, CQ-PS15B-01 shots (including `wthit_snow_3` showing stone under the crosshair); client halves of SQ-MG-16, SQ-CP-04, SQ-PG-01b, SQ-NSM-10, SQ-OXD-12; OWNER-verdict rows not rerun (CQ-CMP-14, -15, -18 to -22, -26, -41, CQ-RPS-05, -09, -12, -14, -15, CQ-RPI-94).

#### TODO rows for 3b (added 2026-12-01)

New: `engineering-recipes #3` (steel plate block), `mod-integration #62` (iron door and rusty hand-craft), `effect-text #3` (Weak Stomach docs),
`generators-and-tests #45` (capture client heap), `#46` (SQ-UPG Hearth boot), `#47` (`/dumpall` baselines), `#48` (SQ-FGD-15 forced spawn), `#49` (SQ-VDF-04),
`#50` (SQ-IP-15). Existing rows now pointing at this plan: `tooling/generators-and-tests #3` (SQ-FCB-01 backlog), `generators-and-tests #33`
(teleport-acking bot, also in plan_batch_faults_perf_1129.md A2: build it once), `#40` (not-simple batch faults).

#### Changelog and docs

Player-visible changes get bullets in `kubejs/assets/creativecommon/changelog/unreleased.md` (iron door fan result and rusty
hand-craft, steel plate block recipe, wild-crop biomes, any recipe removal that changes a player recipe); test-only and
doc-only items get none. Writeups and test lists for each touched feature are updated in the same phase; run
`python3 tools/status_index.py` and `python3 tools/changelog_lint.py`.

#### Hand-over format

Per phase: files changed, jars built and pending install (`jarstamp.py pending`), the exact row ids to run, and whether a
changelog bullet was added.

## 4. Bug fixes, scratch-test faults and tooling rows (by origin plan)

#### From [plan_batch_faults_perf_1129.md](old_plans_need_execute/plan_batch_faults_perf_1129.md)

`generators-and-tests #32`, `generators-and-tests #34`, `generators-and-tests #35`, `generators-and-tests #36`, `generators-and-tests #37`, `generators-and-tests #38`, `generators-and-tests #39`, `hearth-and-harvest #7`, `new-blocks #1`, `performance-and-server #19`, `performance-and-server #20`, `performance-and-server #21`, `performance-and-server #23`, `performance-and-server #25`, `performance-and-server #26`, `seasoning #30`

#### From [plan_bugfix_r1118.md](old_plans_need_execute/plan_bugfix_r1118.md)

`conventions #38`, `creative-delight-members #1`, `crops #58`, `generators-and-tests #19`, `performance-and-server #1`, `recipes/metal #3`

#### From [plan_bugfix_r1118.md](old_plans_need_execute/plan_bugfix_r1118.md), [plan_scratch_fixes_r1126q.md](old_plans_need_execute/plan_scratch_fixes_r1126q.md)

`terrain-adaptation #1`

#### From [plan_post_scratch_1115.md](old_plans_need_execute/plan_post_scratch_1115.md)

`gameplay/tnt-and-portal #38`, `tooling/scratch-1115-follow-ups #18`, `tooling/scratch-1115-follow-ups #19`, `tooling/scratch-1115-follow-ups #20`

#### From [plan_process_overhaul.md](old_plans_need_execute/plan_process_overhaul.md)

`tooling/process #3`, `tooling/process #5`, `tooling/process #7`, `tooling/process #8`

#### From [plan_process_overhaul.md](old_plans_need_execute/plan_process_overhaul.md), [plan_scratch_fixes_r1126q.md](old_plans_need_execute/plan_scratch_fixes_r1126q.md)

`tooling/process #2`

#### From [plan_remainder_buffer_old.md](old_plans_need_execute/plan_remainder_buffer_old.md)

`alcohol/brewinport #6`, `food/drinks #2`

#### From [plan_rowfix_r1118.md](plans_archive/plan_rowfix_r1118.md)

`generators-and-tests #23`, `generators-and-tests #24`, `generators-and-tests #26`

#### From [plan_rules_fixes.md](old_plans_need_execute/plan_rules_fixes.md)

`conventions #14`, `conventions #15`, `conventions #16`, `conventions #17`, `conventions #18`, `conventions #20`, `conventions #22`, `conventions #23`, `conventions #24`, `conventions #25`, `conventions #26`, `conventions #27`, `conventions #28`, `conventions #29`, `conventions #30`, `conventions #32`, `tooling/conventions #11`, `tooling/design-rules #2`

#### From [plan_scratch_fixes_r1126q.md](old_plans_need_execute/plan_scratch_fixes_r1126q.md)

`blocks/framed-and-decor #6`, `conventions #40`, `conventions #41`, `decor-and-framed-blocks #1`, `food/seasoning #1`, `generators-and-tests #31`, `hearth-and-harvest #2`, `hearth-and-harvest #3`, `item-physics #11`, `jars #15`, `locate #7`, `meta-structures #1`, `misc-gameplay #3`, `mob-spawns #1`, `mod-integration #44`, `publish-readiness #8`

#### From [plan_wave1_rebuild.md](old_plans_need_execute/plan_wave1_rebuild.md)

`generators-and-tests #30`

## 5. Creative Common rows (by origin plan)

#### From [plan_creative_tips.md](old_plans_need_execute/plan_creative_tips.md), [plan_loading_tips_screens.md](old_plans_need_execute/plan_loading_tips_screens.md)

`ui/loadingtips #5`

#### From [plan_crop_yields_wave2.md](old_plans_need_execute/plan_crop_yields_wave2.md)

`farming/crops #24`

#### From [plan_food_batch_1119.md](old_plans_need_execute/plan_food_batch_1119.md)

`dishes/meals #5`, `food/seasoning #3`

#### From [plan_hearth_crow_swap.md](old_plans_need_execute/plan_hearth_crow_swap.md)

`farming/crops #32`, `gameplay/misc #18`, `ui/names #11`

#### From [plan_load_tick_perf.md](old_plans_need_execute/plan_load_tick_perf.md)

`performance-and-server #10`, `performance-and-server #12`, `performance-and-server #13`, `performance-and-server #14`, `performance-and-server #15`, `performance-and-server #16`, `performance-and-server #17`, `performance-and-server #18`, `performance-and-server #9`

#### From [plan_remainder_buffer_old.md](old_plans_need_execute/plan_remainder_buffer_old.md)

`cooking/kitchen #1`, `cooking/kitchen #13`, `cooking/kitchen #14`, `cooking/kitchen #3`, `cooking/kitchen #4`

#### From [plan_scratch_fixes_r1126q.md](old_plans_need_execute/plan_scratch_fixes_r1126q.md)

`largecontent/mod-additions #30`, `largecontent/mod-additions #80`, `pack/server #19`, `pack/server #25`

#### From [plan_small_fixes_1116.md](old_plans_need_execute/plan_small_fixes_1116.md)

`jei/jei-ordering #7`

#### From [plan_smoothies.md](old_plans_need_execute/plan_smoothies.md)

`sweets #9`

#### From [plan_wave1_publish.md](plans_archive/plan_wave1_publish.md)

`creative-common-publish #22`

#### From [plan_wave1_rebuild.md](old_plans_need_execute/plan_wave1_rebuild.md)

`creative-common-publish #24`

## 6. Creative Compat rows (by origin plan)

#### From [plan_batch_faults_perf_1129.md](old_plans_need_execute/plan_batch_faults_perf_1129.md)

`tooltips #21`

#### From [plan_cd_namespace.md](old_plans_need_execute/plan_cd_namespace.md), [plan_owner_ids.md](old_plans_need_execute/plan_owner_ids.md)

`creativesplit/ids #23`, `creativesplit/namespace #13`

#### From [plan_corpses.md](old_plans_need_execute/plan_corpses.md)

`corpses #1`, `corpses #2`, `corpses #3`, `corpses #4`, `corpses #5`, `corpses #6`, `corpses #7`, `corpses #8`

#### From [plan_load_tick_perf.md](old_plans_need_execute/plan_load_tick_perf.md)

`performance-and-server #11`

#### From [plan_post_scratch_1115.md](old_plans_need_execute/plan_post_scratch_1115.md)

`tooling/scratch-1115-follow-ups #1`, `tooling/scratch-1115-follow-ups #2`, `tooling/scratch-1115-follow-ups #22`, `tooling/scratch-1115-follow-ups #23`

#### From [plan_scratch_fixes_r1126q.md](old_plans_need_execute/plan_scratch_fixes_r1126q.md)

`mod-integration #26`

#### From [plan_small_fixes_1116.md](old_plans_need_execute/plan_small_fixes_1116.md)

`gameplay/blockrunner #12`, `mobs/tweaks #27`

#### From [plan_wave1_publish.md](plans_archive/plan_wave1_publish.md)

`creative-compat-publish #22`, `creative-compat-publish #23`, `creative-compat-publish #8`

#### From [plan_wave1_rebuild.md](old_plans_need_execute/plan_wave1_rebuild.md)

`creative-compat-publish #26`, `creative-compat-publish #27`, `creative-compat-publish #29`

## 7. Raspberry Pie rows (by origin plan)

#### From [plan_batch_faults_perf_1129.md](old_plans_need_execute/plan_batch_faults_perf_1129.md)

`raspberry-pie-publish #39`

#### From [plan_diet_books.md](old_plans_need_execute/plan_diet_books.md)

`food-tuning #10`, `food-tuning #11`, `food-tuning #13`, `food-tuning #14`, `food-tuning #15`, `food-tuning #2`, `food-tuning #3`, `food-tuning #4`, `food-tuning #5`, `food-tuning #6`, `food-tuning #7`, `food-tuning #8`, `food-tuning #9`

#### From [plan_post_scratch_1115.md](old_plans_need_execute/plan_post_scratch_1115.md)

`tooling/scratch-1115-follow-ups #24`

#### From [plan_rp_standalone.md](old_plans_need_execute/plan_rp_standalone.md)

`food-tuning #39`, `food-tuning #41`, `food-tuning #44`, `food-tuning #46`, `food-tuning #47`, `food-tuning #48`, `food-tuning #49`, `food-tuning #50`, `food-tuning #51`, `food-tuning #52`, `food-tuning #53`, `food-tuning #54`, `food-tuning #55`, `food-tuning #56`, `food-tuning #57`, `food-tuning #58`, `food-tuning #63`, `food-tuning #65`

#### From [plan_wave1_publish.md](plans_archive/plan_wave1_publish.md)

`raspberry-pie-publish #21`, `raspberry-pie-publish #22`, `raspberry-pie-publish #23`

#### From [plan_wave1_rebuild.md](old_plans_need_execute/plan_wave1_rebuild.md)

`raspberry-pie-publish #37`, `raspberry-pie-publish #38`

## 8. Raspberry Pie 2.0.0: XP from new foods (2026-11-28)

### 8.1. Intake

| # | Item (owner's words) | Class | Notes |
|---|---|---|---|
| X1 | "xp value added scaled on (saturation, hunger, diversity value, and effect count/length/strength)" | open | which meals pay, scale, how effects count: rulings R1, R2, R4 |
| X2 | "soft exponential increasing xp(raw, not lvs) added for each new food eaten and added to carrot food dict" | open | curve, cap, how it meets X1: R3, R5; premise: Carrot's list is cleared only by command or `resetOnDeath` (pack and Carrot 1.14.0 default: false, `SOLCarrotConfig$Server` bytecode `iconst_0`) |
| X3 | "notes in food dict describing behavior" | open | where in the Food Dictionary: R7 |
| X4 | "in world message like diet bonus message for xp gained from new food, dont state amount" | clear | the diet message line and queue ([MessageQueue.java](../development/solRaspberryPie/src/main/java/com/SaintAlfonzo/solraspberrypie/client/MessageQueue.java)); color R8 |
| X5 | "collapse multiple messages together when in queue and put to back of queue on queue updates" | clear | a waiting copy is removed and one copy is added at the back |
| X6 | "'You got experience from eating a new food'" | clear | the exact text |

### 8.2. Owner rulings

| # | Item (owner's words) | Class | Ruling | Date | Source |
|---|---|---|---|---|---|
| R1 | X1 which meals | open | **New foods only**: XP is paid only when a food is added to Carrot's eaten list (the Food Dictionary); repeat meals pay nothing | 2026-11-28 | AskUserQuestion 2026-11-28 |
| R2 | X1 scale | open | **Large**: food XP about 4 for bread, 10 for steak, 25 for the best foods (before the growth factor); every weight a config value | 2026-11-28 | AskUserQuestion 2026-11-28 |
| R3 | X2 curve | open | **Gentle exponential, capped, configurable**: factor 1.003^n (n = foods in the Food Dictionary) | 2026-11-28 | AskUserQuestion 2026-11-28 |
| R4 | X1 harmful effects | open | **Harmful subtract**: beneficial effects add, harmful ones subtract, the meal floors at 0 XP | 2026-11-28 | AskUserQuestion 2026-11-28 |
| R5 | X1 + X2 combine | open | **Multiply, cap the total at 1000 XP** (replaces the 500 cap from R3): XP = food XP x 1.003^n, at most 1000 | 2026-11-28 | AskUserQuestion 2026-11-28 |
| R6 | X2 pay once | open | **XP follows Carrot's list**: a food re-added after a clear pays again; Raspberry Pie pins Carrot's `resetOnDeath` default to false beside its other Carrot default overrides | 2026-11-28 | AskUserQuestion 2026-11-28 |
| R7 | X3 notes location | open | **Own page after the stats page**: an "Experience" page between the stats page and the eaten foods | 2026-11-28 | AskUserQuestion 2026-11-28 |
| R8 | X4 color | open | **XP green** `#80FF20` (vanilla XP bar lime) | 2026-11-28 | AskUserQuestion 2026-11-28 |
| A1 | food XP formula | - | food XP = 0.5 x hunger + 0.25 x saturation points + 1.0 x diversity value + effect term; effect term = sum over the food's effects of +/-(amplifier + 1) x seconds / 20 x chance (+ beneficial, - harmful, neutral 0); weights are config values | 2026-11-28 | confirmed (owner, 2026-11-29) |
| A2 | n | - | n = size of Carrot's list before the food is added (first food: factor 1) | 2026-11-28 | confirmed (owner, 2026-11-29) |
| A3 | rounding, zero | - | round to whole XP after the cap; 0 XP pays nothing and queues no message | 2026-11-28 | confirmed (owner, 2026-11-29) |
| A4 | delivery | - | `Player.giveExperiencePoints` on the server: no orbs, no pickup sound, Mending does not take it | 2026-11-28 | confirmed (owner, 2026-11-29) |
| A5 | what counts | - | anything Carrot adds to its list pays: eaten food, drinks Carrot records, placed pie and cake bites (`PlacedFoodSol$CarrotBridge`), lunchbox foods | 2026-11-28 | confirmed (owner, 2026-11-29) |
| A6 | switch | - | server config `[newFoodXp] enabled = true`; off: no XP, no message, Experience page hidden (state synced in `S2CState`) | 2026-11-28 | confirmed (owner, 2026-11-29) |
| A7 | merged text | - | merged lines keep the singular text exactly as the owner wrote it (no plural form) | 2026-11-28 | confirmed (owner, 2026-11-29) |

#### Level equivalents (from level 0, vanilla formula)

| XP | Level |
|---|---|
| 323 | 15.2 (level 15 = 315 XP) |
| 500 | 19.1 (level 19 = 493 XP) |
| 1000 | 26.0 (level 26 = 997 XP) |

#### Example values (A1 weights, R5)

Food XP before the factor: Bread 6.1 (hunger 5, saturation 6.0, diversity 2.09), Steak 9.4 (8, 12.8, 2.20),
Golden Apple 15.5 (4, 9.6, 4.57; Regeneration II 5 s, Absorption 120 s), Rotten Flesh 1.8 (4, 0.8, 0.84; Hunger 30 s at
80 %).

| n | factor | Bread | Steak | Golden Apple | Rotten Flesh |
|---|---|---|---|---|---|
| 0 | 1.00 | 6 | 9 | 15 | 2 |
| 100 | 1.35 | 8 | 13 | 21 | 2 |
| 500 | 4.47 | 27 | 42 | 69 | 8 |
| 1000 | 20.0 | 122 | 188 | 309 | 37 |
| 1697 | 161 | 982 | 1000 | 1000 | 297 |

Every one of the pack's 1697 foods at a 6 XP average adds up to about 320k XP (about level 285). The cap is reached by
average foods only near the end of the pack's list; packs with more foods hit it sooner.

### 8.3. Phases

| Phase | Work | TODO row |
|---|---|---|
| P1 | Server: hook Carrot's `FoodList.addFood` when the food is new ([CarrotFoodListMixin.java](../development/solRaspberryPie/src/main/java/com/SaintAlfonzo/solraspberrypie/mixin/CarrotFoodListMixin.java) already sees that moment); compute A1 x R3, cap R5, pay A4; config section `[newFoodXp]` (enabled, hungerWeight, saturationWeight, diversityWeight, effectWeight, growthRate 1.003, cap 1000); `resetOnDeath` default pinned false in [CarrotConfigDefaultsMixin.java](../development/solRaspberryPie/src/main/java/com/SaintAlfonzo/solraspberrypie/mixin/CarrotConfigDefaultsMixin.java) | food-tuning #70 |
| P2 | Message: new `S2CMessage` kind, lang key `solraspberrypie.msg.new_food_xp` = "You got experience from eating a new food", `#80FF20`; queue rule X5 (remove the waiting copy, add one at the back) | food-tuning #71 |
| P3 | Food Dictionary "Experience" page after the stats page (R7, text in section 4), lang keys, hidden when A6 is off; `mod_version` 2.0.0 | food-tuning #72 |
| P4 | Writeup section 12.17 to built, changelog bullet, queue rows CQ-RPI-94 and up / SQ-RPI-09 and up in `rows/RPI.qb` | rows above |

### 8.4. Experience page text (draft, lang keys)

> **Experience**
> The first time you eat a food you gain experience.
> - Filling and saturating foods give more.
> - Foods unlike the rest of your diet give more.
> - Good effects add more, bad effects take some away.
> - Each new food in this book gives a little more than the last.

### 8.5. Tests (ids renumbered 2026-12-02: SQ-RPI-09 and CQ-RPI-94 collided; the rows carry them: `food-tuning #70` to `#72`)

- [ ] **RPI-53:** first meal of a new food pays the computed XP (bread at n = 0 gives 6); a second meal of it pays 0.
- [ ] **RPI-54:** growth factor and cap: `/solrp` or Carrot list set to n = 1000 and 1697, steak pays 188 and 1000.
- [ ] **RPI-55:** harmful effects subtract; a food whose total is 0 or less pays nothing and sends no message.
- [ ] **RPI-56:** Carrot clear then re-eat pays again (R6); `resetOnDeath` absent from a fresh `solcarrot-server.toml` defaults false.
- [ ] **RPI-57:** `[newFoodXp] enabled = false` pays nothing.
- [ ] **RPI-58:** message text, color, no amount; three new foods eaten quickly show one line, moved to the back of the queue.
- [ ] **RPI-59:** Experience page sits after the stats page and is hidden when the feature is off.

## 9. Moved

Open decisions: [plan_1.3.1_decisions.md](plan_1.3.1_decisions.md).

## 10. Snow rules (2026-12-02)

Owner request (chat 2026-12-02): set new rules for snow layers in this plan. Replaces the full-layer rule of `creative-compat-publish #31` (8 layers stood on by anyone) and answers SNOW-D0, SNOW-D1 and SNOW-D7 (rulings R3, R6). Ruling R5 of [snow_real_magic.md](snow_real_magic.md) holds for the block (8 layers stay `minecraft:snow`), not for the storm cap.

### 10.1. Terms and depth table

A **pile** is a column of snow layers; 8 layers fill one block. **Stand height** is where a player without leather boots stands: pile layers / 2, rounded down, in 2 px layers above the pile's base. **Depth** is the number used for slowdown and armor: the same halved value, capped at 16. The **sink** below the surface keeps growing to 3 blocks (48 layers).

| Pile layers | Stand height (layers) | Depth | Walk speed | Leather armor against frost |
|---|---|---|---|---|
| 1 | 0 (the ground) | 0 | 1.00x | none (no frost) |
| 2-3 | 1 | 1 | 0.95x | none |
| 4-5 | 2 | 2 | 0.91x | none |
| 6-7 | 3 | 3 | 0.86x | none |
| 8 (1 block) | 4 | 4 | 0.81x | boots |
| 16 (2 blocks) | 8 (1 block) | 8 | 0.63x | boots, leggings |
| 24 (3 blocks) | 12 | 12 | 0.44x | boots, leggings, chestplate |
| 32 (4 blocks) | 16 (2 blocks) | 16 | 0.25x | all four |
| 40 (5 blocks) | 20 (sink 2.5 blocks) | 16 | 0.25x | all four |
| 48 (6 blocks) | 24 (sink 3 blocks) | 16 | 0.25x | all four |
| over 48 | pile height minus 3 blocks | 16 | 0.25x | all four |

Walk speed is `1 - 0.75 x depth / 16` (equal steps; agent default, unconfirmed).

### 10.2. Decision log

| # | Item (owner's words) | Class | Ruling | Date | Source |
|---|---|---|---|---|---|
| SN-1 | "8 layer snow blocks turn into a 'snow layer block' shown identically to a snow block in wthit/in_game" | open | Keep `minecraft:snow[layers=8]`; it looks and reads (name, WTHIT) like a snow block, drops unchanged | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-2 | "snow layers should have a real depth of about half the layer depth" (with the 1 to 32 layer examples) | clear | Table 10.1; layers between 8 and 32 interpolate the same way | 2026-12-02 | chat 2026-12-02 |
| SN-3 | "1 layer is the same as walking across the ground" | clear | One layer: stand on the ground, no slowdown (answers SNOW-D7) | 2026-12-02 | chat 2026-12-02 |
| SN-4 | Piles over 32 layers; later "a mob can fall up to 3 blocks below snow at 6+ blocks of layers" | conflict | Sink grows to half the pile, at most 3 blocks (48 layers and up); slowdown and armor still cap at 2 blocks deep (before the same day: sink stopped at 2 blocks) | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-5 | Natural piling (replaces SNOW-D1) | open | Storms pile to 32 layers | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-6 | "2 blocks sunk in snow layer blocks and powdered snow have a slowdown of .25"; later "powderred snow fall speed should be vanilla fall speed, and horizontal walk speed .25" | clear | Layer piles reach 0.25x at depth 16; powder snow walks at 0.25x horizontally at any depth and keeps the vanilla powder snow fall speed (the later message) | 2026-12-02 | chat 2026-12-02 |
| SN-7 | "the snow block layer and any layers higher than 8 apply the frost effect" | open | Full vanilla freezing, its own slowdown included (stacks on the depth slowdown) | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-8 | "4 layers deep needs boots, 8 ... leggings, 12 ... chest, 16 ... full leather" | open | Each value is a threshold: depth 4-7 boots; 8-11 boots and leggings; 12-15 adds the chestplate; 16 all four | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-9 | Armor in powder snow | open | "powdered snow is only a full block, so 1 block needs boots/leggings and 2+ blocks needs a full set": 1 block of powder snow needs boots and leggings, 2 or more blocks deep need all four | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-10 | Which armor counts | open | Any item in vanilla `freeze_immune_wearables`, counted per slot; "audit clothing/armor and add freeze immune tags" | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-11 | Mobs | open | Mobs freeze too: same sink, slowdown and frost; light mobs still stand on top; snow-adapted mobs immune | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-12 | "leather boots allow standing on top of all snow layers and powdered snow blocks, falling when crouching ... standing ... at each 0.5 block interval, and quick crouches dropping to the next half block" | clear | As quoted: hold crouch falls at the powder snow rate, a quick crouch drops to the next half block | 2026-12-02 | chat 2026-12-02 |
| SN-13 | "climbing up powdered snow at the falling rate" in layer piles | open | Same in layer piles | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-14 | Ordinary snow block | open | "stays solid, 1 layer visual sink" (2 px camera and model sink) | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-15 | "snow block now crafted from 9 snowballs"; "drop 4-8 snowballs, need 9 to craft" | clear | 9 snowballs craft a snow block (the 2x2 recipe goes); mined without silk touch it drops 4 to 8 snowballs | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-16 | "any warm shoes should allow walking on snow (check for snow shoes ...)" | clear | Any freeze-immune footwear walks on snow layers and powder snow (replaces "leather boots" in SN-12). No snowshoe item turned up in the item dumps; no new item, tag existing boots (`wardrobe:snowy_boots` and the audit's finds) | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-17 | "3 snow blocks as 'xxx' craft to 24 layers" | clear | Replaces the 3 snow blocks -> 6 layers recipe | 2026-12-02 | chat 2026-12-02 |
| SN-18 | "a layer can be crafted to a snowball" | clear | 1 snow layer -> 1 snowball | 2026-12-02 | chat 2026-12-02 |
| SN-19 | "add freezing immunity to all mobs that makes sense" | clear | Every mob that sensibly resists cold gets freeze immunity; the audit lists them | 2026-12-02 | chat 2026-12-02 |
| SN-20 | "the rest of the defaults are good" | clear | Confirmed: equal speed steps, both pieces for one block of powder snow, equal drop chances 4 to 8, WTHIT 1.00x line on one layer | 2026-12-02 | chat 2026-12-02 |

Walk speed steps and the other defaults are confirmed (SN-20). Deep drifts in worldgen: [design_creative_worldgen_snow.md](design_creative_worldgen_snow.md); boot loot goes to the loot review (`loot-tables #4`).

Open questions SN-H1 to SN-H17: [plan_1.3.1_decisions.md](plan_1.3.1_decisions.md).

### 10.3. Rows

| Row | Covers | Jar or target |
|---|---|---|
| `mod-integration #59` | SN-1 | Creative Compat |
| `mod-integration #63` | SN-5; needs code, since Snow! Real Magic does not stack on a full 8-layer cell (snow_real_magic.md R5) | Creative Compat, SRM config |
| `blockrunner #24` | SN-3 | Creative Compat |
| `blockrunner #26` | SN-2, SN-4, SN-6 (layers), SN-11 | Creative Compat |
| `blockrunner #27` | SN-6 (powder snow) | Creative Compat |
| `blockrunner #28` | SN-12, SN-13, SN-16 | Creative Compat |
| `blockrunner #29` | SN-7 to SN-9, SN-11 | Creative Compat |
| `blockrunner #30` | SN-10, SN-16, SN-19 audit; items are tagged from the audit, the list is reported at hand-over | KubeJS tags |
| `blockrunner #31` | SN-14 | KubeJS tags |
| `mod-integration #64` | SN-15, SN-17, SN-18, with other recipes that make or unpack a snow block | KubeJS recipes and loot |
| `loot-tables #4` | Note for the loot review: cold equipment table with warm boots (not a 1.3.1 build step) | Creative Loot |

Snow drift worldgen is not part of 1.3.1: pinned in [plan_creative_worldgen_snow.md](plan_creative_worldgen_snow.md) (`biomes #18` to `#20`). Other snow rows keep their section 2 and 11 steps: `mod-integration #60` and `#61` (open decisions SNOW-D2, SNOW-D3), `blockrunner #22`, `#23`, `#25`.

Order: `#26` first (depth rule), then `#59`, `#27`, `#28`, `#29`, `#63`; `#30`, `#31` and `#64` need no jar.

## 11. Execution order (2026-12-02)

Investigations of 2026-12-01 and 2026-12-02 are in eight briefs; every row cited here carries an "investigated" log line. Rows are not copied: open the row. One code (`impl`) session at a time; Creative Delight and Creative Common build through `:creativeDelight:` and `:creativeCommon:` ([pack-layout](agent_notes/pack-layout.md)). Common goes first among the jars because Compat (E2) and Raspberry Pie (E17) read its keys and layout, and Compat B4 needs a Common and Equipment rebuild.

### 11.1. Briefs

| Brief | Covers | Plan section |
|---|---|---|
| [plan131_crashes_upgrade.md](briefs/plan131_crashes_upgrade.md) | SQ-UPG Hearth boot, AMD draw crash, cutting board in creative, pinned portal rows | 1, 3.3b F4 |
| [plan131_raspberry_pie.md](briefs/plan131_raspberry_pie.md) | E5 to E17 and the Raspberry Pie 2.0.0 XP rows | 7, 8 |
| [plan131_snow_blockrunner.md](briefs/plan131_snow_blockrunner.md) | E1 to E4, E32 to E35 (snow, walk-through, fov) | 2 |
| [plan131_creative_compat.md](briefs/plan131_creative_compat.md) | E18 to E31 (corpse, curios, elytra, fog, buttons) | 2, 6 |
| [plan131_bug_rows.md](briefs/plan131_bug_rows.md) | open Bug rows, falling block hold, item merges, Hearth and Harvest | 1.2, 4 |
| [plan131_scratch_product_fails.md](briefs/plan131_scratch_product_fails.md) | r1130w2 product FAILs (F2) | 3.3b F2 |
| [plan131_tooling_decisions.md](briefs/plan131_tooling_decisions.md) | tooling rows, stale decisions, other-jars questions | 3.3b F4, 9 |
| [plan131_scratch_rulings_diagnoses.md](briefs/plan131_scratch_rulings_diagnoses.md) | F1 rulings and F3 diagnoses (iron door, plate blocks, wild crops, backlog) | 3.3b F1, F3 |

### 11.2. Steps

New rows from this pass: `generators-and-tests #51` (perfBot use fallback, kill clearfx), `creative-delight-members #6` (fluid-tag fill drops assemblies). Decision ids are in [plan_1.3.1_decisions.md](plan_1.3.1_decisions.md), settled ones in section 0.1; a step starts only when the ids it names are answered (recommended answers are the default when the owner says "go with the recommendations").

| Step | Rows | Jar or target | Who | Blocked by |
|---|---|---|---|---|
| 0 Crashes first (2026-12-04) | `server-stability #1` (felsic armor), `#2` (trader and elephant), `#6` (milk bottle), then `#3` and `#4` (causes unproven, diagnose) | by owning jar: `#6` Creative Brewing; `#1`, `#2` pick when built | agent (impl) | none |
| 0a Config, text and row fixes (no jar) | `generators-and-tests #46` (Hearth `spawnRadius 0`, freeze 1.2.02 set, drop netherite lunchbox from SQ-UPG-02); `creative-compat-publish #35` (fov 0.125, with `configs_edited/`); `creative-compat-publish #37` (Simple Hats config); `effect-text #3` (Weak Stomach text) | config, lang, docs | agent (doc-pass) | CR-D2, SNOW-D4 |
| 0b Row and test fixes (no jar) | `dishes/ocean #1`, `largecontent/mod-additions #18`, `pack/server #9`, `pack/server #37`, `blocks/framed-and-decor #6`, `creative-compat-publish #34`, `generators-and-tests #50`, `seasoning #30`, `items/jars #7`, `jars #15`, `hearth-and-harvest #2` (1232 probe), `mod-integration #34`, `farming/wild-crops #10` (rewrite SQ-RD-26), `tooling/generators-and-tests #3` (recipes_to_remove.txt, dead_recipe_removal.js: 43 remove, 1 re-point), `generators-and-tests #45` (eval_client xmx) | pack scripts, run rows, tools | agent (doc-pass or general-purpose for scripts) | F1-D7 to F1-D9, BUG-D2 |
| 0c Tooling-only work | rows #32, #36, #37 (qrun), #34 (tool) of Generators and Tests, `generators-and-tests #48` (ratios from spawns.json) | `tools/` | agent (general-purpose) | none |
| 1 Creative Common | `mod-integration #61` (block_dict keys, tag), `performance-and-server #19` (ItemMerges loot accessor), `raspberry-pie-publish #52` (effect column layout), fluid-fill fix if placed in NCH | `:creativeCommon:` build, install, restart | agent (impl) | SNOW-D3, RP-D9 |
| 2 Creative Equipment | `gear-tuning #1` (`global.has` guards), `creative-compat-publish #40` (slot names, worn-item drawing), `creative-compat-publish #41` (five MCA rings) | `:creativeEquipment:` | agent (impl) | BUG-D6, CMP-D4, CMP-D6 |
| 3 Creative Compat | B2 `#36`, `#48`; B3 `#38`, `#39`; B5 `#45`, `#46`, `#43`, `#42`; B6 `#47`; B7 `#49`; snow `mod-integration #60`, `blockrunner #22`, `#23`, `#24`, `#25` and section 10 (`blockrunner #26` to `#31`, `mod-integration #59`, `#63`, `#64`); T1 `#44` textures | `:creativeCompat:` | agent (impl); textures: owner palette, agent runs `palette_swap.py` | CMP-D1, D2, D5, D7 to D9, SNOW-D2, D5, D6, SN-H1 to H17 |
| 4 Raspberry Pie | S1 `raspberry-pie-publish #47`, `#41`; S2 `#42`, `#44`, `#45`; S3 `#40`, `#48`, `#43`, `#51`, `#46`; S4 `food-tuning #70` then `#71` (net 6 to 7, jar 2.0.0), `#72`; S5 `#50` | `:raspberryPie:` | agent (impl) | RP-D1 to D8, PL-1 |
| 5 Creative Delight | `hearth-and-harvest #2` (HH-1273 isMature), `hearth-and-harvest #7` (diagnostic row), `farming/wild-crops #10` (wild_crops.json, generator), `baking/baked-goods #2` and `creative-delight-members #6` (fluid-tag fill), `mod-integration #44` (rabbit trap after chicken diagnostic), `cooking/kitchen #35` (cutting board), Corn, Vintage Delight diagnostics | `:creativeDelight:` | agent (impl) | CR-D4, BUG-D7 |
| 6 Creative Engineering | `engineering-recipes #3` (plate blocks, steel block 9<->1), `mod-integration #62` (iron door, trapdoor, rusty crafts) | `:creativeEngineering:` | agent (impl) | F1-D1 to D2c, D5, D6 |
| 7 Creative Worldgen | `pack/server #25` (FallingBlock.tick hold), `structures/metas #12` (forced-place flag) | `:creativeWorldgen:` | agent (impl) | BUG-D1, SR-D3 |
| 8 Creative Devtools and perfBot | `generators-and-tests #51`, `#33` (teleport ack), `#37` verb, `#38`, `#39`, `#43`, `#44`, `#40`, AR-01 | `:creativeDevtools:` | agent (impl) | T-CM1 |
| 9 Doc pass | writeups, test lists (RPI-40 to RPI-59), changelog bullet per family, `status_index.py`, `changelog_lint.py` | docs | agent (doc-pass) | steps 1 to 8 |
| 10 Scratch and client checks | reruns, owner looks (`wthit_snow_3`, warped forest spill), RP and Compat UI checks | game | owner asks, scratch-test skill | step 9 |

Build rules: after each jar step `installToMods` (dialog if the game runs), then `jarstamp.py pending` must list nothing before the doc pass; no scratch boot inside steps 1 to 8.

### 11.3. Scratch results (as of 2026-12-04)

Runs r1201d, r1203 and r1204 ([2026-12-02](testing/scratch_run_2026-12-02.md), [2026-12-03](testing/scratch_run_2026-12-03.md), [2026-12-03b](testing/scratch_run_2026-12-03b.md)). r1204 was still running when this was written; its other findings reach the rows through its own write-back. Of the batch faults listed here on 2026-12-02, all but SQ-FTH-36 have passed since.

**Still failing from the 2026-12-02 list:**

| Test | Row | State |
|---|---|---|
| SQ-FTH-33, -37 | `mod-integration #38`, `#40` | Death by a flesh mob is credited to the void, so no conversion |
| SQ-FTH-36 | `mod-integration #40` | Cow becomes a Pincher, not a Flesh Animal |
| SQ-FTH-42 | `mod-integration #41` | One spawned mob keeps its incubator record after unloading |
| SQ-CWG-06, SQ-TER-04 | `structures/metas #12`, `structures/terrain #1` | `/place` fits no satellite parts; the 2026-12-02 fix did not help |
| SQ-SPF-51 | `creativesplit/regression #14` | Empty wooden bucket does not pick its water up again |
| SQ-FGD-12m | `ports/fungiport #2` | Too few huge mushrooms; may be the test terrain |
| SQ-FTH-64d | `mod-integration #51` | Decision SR-D4 |
| SQ-BLC-02 | `pack/server #19` | Decision SR-D3 |
| SQ-FCB-01 | `tooling/generators-and-tests #3` | 34 of the recipes removed; the rest wait on F1-D7 to F1-D9 |

**New bug rows from r1204 (2026-12-04):** `server-stability #1` to `#4` and `#6`, `seasoning #31`, `hostile-delight #2`, `#3`, `gear-tuning #3`, `item-physics #18`, `mob-and-block-tweaks #5`, `mod-integration #100`.

**Known gaps:**

- Rusty hand-crafts (`mod-integration #62`) cover the Exposed Iron Door and Trapdoor only; the rest waits on F1-D1 and F1-D2c.
- A new recipe that passes a fluid-tag fill step straight to NCH would still be dropped on first boot (none today).
- Tests that need a bot to acknowledge teleports (SQ-CWG-09, Forgiving Void) wait on `generators-and-tests #33`.

Doc pass (step 9): `vintage_delight.md` 2.3 hopper wording is older than `remainder_buffer.md` 3.8 (every face inserts; top 7 slots, sides and bottom 10).

## 12. Moved

Open decisions: [plan_1.3.1_decisions.md](plan_1.3.1_decisions.md). Settled ones: section 0.1.

## 13. History

- 2026-12-02: section 10 (snow rules, SN-1 to SN-15) added; later the same day SN-16 to SN-20 and the 3-block sink (SN-4 changed); SNOW-D0, D1 and D7 answered; rows `blockrunner #26` to `#31`, `mod-integration #63`, `#64` added, `#59` and `blockrunner #24` unpinned; snow flip removed from step 0a.

- 2026-12-02: scratch run r1201d carry-over added (section 11.3: open batch faults, product FAILs; section 12.9: SR-D1 to SR-D7; F2-D3 and F2-D6 marked as already applied in row text).

- 2026-12-01: plan written; rows E1 to E37 added; rulings R1, R2.
- 2026-12-01: merged plan_wave1_update, plan_combined_bugfixes, plan_combined_common, plan_combined_compat, plan_combined_rp, plan_rp_2_0 and open_decisions_2026-12-01 into this plan (owner request, chat 2026-12-01); open rows retargeted here. Earlier history stays in the closed plans.
- 2026-12-02: eight investigation briefs applied (`briefs/plan131_*.md`), investigated log lines added to the rows; sections 11 (execution order) and 12 (decisions to prompt) added; corrections to sections 3.3b F1, 8.5 and 9; History renumbered 13.
- 2026-12-04: consolidated (owner request). Sections 3.3c, 9 and 12 moved to [plan_1.3.1_decisions.md](plan_1.3.1_decisions.md), settled items to section 0.1; sections 4 to 7 reduced to row ids; 11.3 refreshed from r1203 and r1204; 14 bug rows added; 1.3.0 leftovers in 1.3. The five merged plans and the old decision list are in `plans_archive/`.
