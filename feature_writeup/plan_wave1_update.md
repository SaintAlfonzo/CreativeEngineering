# Plan: wave 1 update (Creative Common, Creative Compat, Raspberry Pie, after 1.3.0 / 1.0.0 / 1.0.0)

> **Status 2026-12-01: closed, merged into [plan_1.3.1.md](plan_1.3.1.md).** Content and open rows moved there (owner request, chat 2026-12-01); this file is kept for history.

<!-- generated:status_index begin open_work sha1=d95e0569bc0d -->
**Open work** (generated from `todo/rows/*.csv` by `tools/status_index.py`; change a row with `tools/todo.py`). Status: 50 open TODO rows (Planned 50), 0 Complete.

| Id | Status | Tests | Change |
|---|---|---|---|
| `blockrunner #22` | Planned | C | No lip between soft and sticky blocks of the same sink depth (honey next to wool) |
| `blockrunner #23` | Planned | C | Unripe wheat and other crops show their walk-through speed in WTHIT |
| `blockrunner #24` | Planned | S C | One snow layer: walk speed in WTHIT and its slowdown |
| `blockrunner #25` | Planned | S | Cobweb fully surrounded horizontally: horizontal speed matches the 5 and 6 neighbor case |
| `creative-compat-publish #35` | Planned | C | Fleet-Footed view shift halved: [fleet_footed] fov 0.125 [0.25] |
| `creative-compat-publish #36` | Planned | S C | Corpse keeps the player's exact curios layout: every ring lands in its own slot, nothing dumped back into the inventory, no ring duplication |
| `creative-compat-publish #37` | Planned | S | Head curio slot item stayed on the player after death |
| `creative-compat-publish #38` | Planned | S C | Elytra in the back curio slot pops off on reload |
| `creative-compat-publish #39` | Planned | C | Elytra in the back curio slot is not hidden by the visibility button |
| `creative-compat-publish #40` | Planned | C | Curios face and hands slots: rendered in their slots and named on face items |
| `creative-compat-publish #41` | Planned | S | Audit: ring items missing the Curios ring slot (MCA rings and others) |
| `creative-compat-publish #42` | Planned | C | Curios screen: extra slot columns grow leftward when the scroll bar shows, right column always fullest |
| `creative-compat-publish #43` | Planned | C | Armor goes to the cosmetic armor slots automatically while the cosmetic armor window is open |
| `creative-compat-publish #44` | Planned | C | Engineer's GUI button on the Curios, Cosmetic Armor and Attributes screens |
| `creative-compat-publish #45` | Planned | C | Remove the Team Manager and notifications buttons from the main inventory screen |
| `creative-compat-publish #46` | Planned | C | Cosmetic Armor and Curios buttons stay on both screens; pressing one toggles between them |
| `creative-compat-publish #47` | Planned | C | Attributes screen: collapsed by default with a short description per stat; shift expands to every current stat |
| `creative-compat-publish #48` | Planned | S C | Empty corpses can be attacked: they degrade to a skeleton, then break |
| `creative-compat-publish #49` | Planned | C | Nether fog visible without portals, colored per biome (wastes dark red, basalt black, crimson light red-orange, warped dark cyan, soul sand brown), the same colors through Immersive Portals; distance configurable, soft exponential from 6 chunks, hard limit 12 |
| `effect-text #3` | Planned | SQ-FGD-01 SQ-FGD-10 | Weak Stomach Nausea stays capped at I: probe and two docs say Nausea I |
| `engineering-recipes #3` | Planned | SQ-SPF-61 | Steel plate block recipe: the only steel plate block, compressed (nine plates to one block and back) |
| `generators-and-tests #33` | Planned | S | perfBot bots acknowledge teleports as a client does |
| `generators-and-tests #40` | Planned | S C | Rewrite pass of the r1126q, r1128q, r1129pf and r1129cmr not-simple batch faults after the tool fixes |
| `generators-and-tests #43` | Planned | C | Client capture pipeline for mod page screenshots: scripted food sets, cursor positions and screens per shot, reset between sets |
| `generators-and-tests #44` | Planned | C | Raspberry Pie page shots: diversity up then down, inventory diet bar, full diet (vanilla), carrot dict hover, grayed kept slot, readable action bar, Drop confirm panel, slot under a permanent buff, gate line plus drink tooltip, Diet Log and Liquid Diet Log in JEI, Liquid Diet Log open, more Overview gate line and Food Dictionary uneaten page and custom order |
| `generators-and-tests #45` | Planned | none | Lower the capture client heap (9.4 GB resident, 2.3 GB free) in eval_client.py and the launcher args |
| `generators-and-tests #46` | Planned | SQ-UPG | SQ-UPG boot 1 crashes in Hearth's crow nest check on the old release jars: pin a Hearth jar with the crow fix, or change the dimension step |
| `generators-and-tests #47` | Planned | SQ-RFX-02 SQ-RFX-03 SQ-RFX-08 SQ-RFX-11 SQ-RFX-19 | Refresh the pack dump with /dumpall for the SQ-RFX dump-diff baselines (-02, -03, -08, -11, -19) and the held rows SQ-CDJ-09, SQ-MDP-05, SQ-CDFW-02, SQ-DCM-02 |
| `generators-and-tests #48` | Planned | SQ-FGD-15 | SQ-FGD-15: forced-spawn setup so the mooshroom ratios can be read (natural spawns too sparse) |
| `generators-and-tests #49` | Planned | SQ-VDF-04 | SQ-VDF-04: stuffed_zucchini_boat lookup shows no sequenced assembly though recipes.js:106 and the 2026-11-19 dump have it: batch fault or product |
| `generators-and-tests #50` | Planned | SQ-IP-15 | SQ-IP-15 inconclusive: Fleeting golem end position 40.5/-60/40.5 vs 42.58/40.26 earlier; one rerun, classify |
| `mod-integration #59` | Planned | S C | Snow: 8 snow layers turn into a snow block |
| `mod-integration #60` | Planned | C | Snow: no snow overlay on full snow blocks |
| `mod-integration #61` | Planned | S | Snow: snow layers can be placed on ice and packed ice |
| `mod-integration #62` | Planned | SQ-OXD-14 | Iron door: oxidation owns the fan result (drop the pack splashing recipe); every Immersive Weathering exposed iron stage hand-crafts into its Dustrial Decor rusty block; list rusty blocks with no such recipe |
| `publish-readiness #10` | Planned | C | Wave 1 update: the in-game checks moved from the wave 1 gate (corpse, portal fog, Fleet-Footed, Raspberry Pie standalone and paired rows) and the owner's 2026-12-01 error notes, then a Common, Compat and Raspberry Pie update |
| `raspberry-pie-publish #40` | Planned | C | Diet ladder view: bunch 4+ unlocks on one point into a 2x2, then up to 2x3 (3 high) |
| `raspberry-pie-publish #41` | Planned | S C | Vanilla diet ladder: Speed, Strength, Haste, Regeneration unlock later; Jump Boost, Night Vision, Luck, Water Breathing earlier |
| `raspberry-pie-publish #42` | Planned | C | Drop panel names where each dropped effect comes from: permanent, slot or this slot |
| `raspberry-pie-publish #43` | Planned | C | Effect window docks to the left of the inventory; opened by the shortcut it is movable, and stops being movable when the inventory closes |
| `raspberry-pie-publish #44` | Planned | C | Drop panel sums the hearts and stats lost |
| `raspberry-pie-publish #45` | Planned | C | Drop panel: lost effects wrap into a 2nd and 3rd column to the right when they reach the bottom |
| `raspberry-pie-publish #46` | Planned | C | Raspberry Pie effect hover tips in the diet bonus selection screens |
| `raspberry-pie-publish #47` | Planned | C | Adjustment icon: bread instead of paper |
| `raspberry-pie-publish #48` | Planned | C | Carrot Edition: eaten filters on the not-eaten tab too (not for the unlocked and eaten order sorts) |
| `raspberry-pie-publish #49` | Planned | C | Test: Carrot Edition history clear |
| `raspberry-pie-publish #50` | Planned | C | Liquid Diet Log overview page like the Food Dictionary; new inside texture |
| `raspberry-pie-publish #51` | Planned | C | Show diet effects in the inventory in creative mode |
| `raspberry-pie-publish #52` | Planned | C | Inventory effect list: permanent and temporary effects in two rows like the HUD, icons closer together |
| `tooling/generators-and-tests #3` | Planned | S | Removed items keep their recipes |
<!-- generated:status_index end open_work -->

<!-- SPDX-License-Identifier: GPL-3.0-only -->

Owner request (chat 2026-12-01): the in-game checks that gated the wave 1 upload
([plan_wave1_rebuild.md](plan_wave1_rebuild.md) section 8) move here and gate the next update of all three jars
instead. The wave 1 jars upload without them. Row: `publish-readiness #10`. Versions of the update are set when it is cut (skill `release`).

## 1. Owner rulings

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

## 2. In-game checks (moved from plan_wave1_rebuild.md section 8)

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

## 3. Phases

| Phase | Work | Needs |
|---|---|---|
| U-P1 | Intake of the owner's 2026-12-01 error notes for the three jars (skill `intake`): split and classified 2026-12-01 into rows E1 to E37 ([plan_1.3.1.md](plan_1.3.1.md) section 3); the open, conflict and premise items are asked before their builds | owner |
| U-P2 | Fixes, one code session | U-P1 |
| U-P3 | Release builds from a clean commit, checks on, installed | U-P2 |
| U-P4 | Section 2 checks in game on the U-P3 jars, plus the scratch rows the fixes add | U-P3 |
| U-P5 | Release (skill `release`), order Common, Compat, Raspberry Pie | U-P4 clean |

## 3b. Scratch run r1201 / r1130w2 fixes

Source: [scratch_run_2026-12-01.md](testing/scratch_run_2026-12-01.md) sections 1.6 to 1.8 (the owner stopped the run
2026-12-01 15:17); rulings U3 to U12. Several items live in jars outside this update (Creative Delight, Engineering,
Worldgen); they ship with their own jars, and this section sequences the work inside U-P2. Run order: cheap and certain
first; every code phase ends with a build, install and queue rows (no scratch boot unless the owner asks). Failed rows
are rerun through `rerun.txt`. Steps F0 to F5 below are the work of U-P2.


### F0: housekeeping (doc-pass)

- Spelling FAIL: "licence" -> "license" at `feature_writeup/project_pages/creative_compat.md:201` (the file already has an uncommitted edit; check it first). Then `check_all.py --fast`.
- Add TODO rows for items without one (steel plate block, FCB backlog, Weak Stomach docs, test-infra items); log the rulings on the existing rows named below.
- Add the "no jungle bell peppers, coffee, savanna cotton" check to the SQ-RD-26 row text only if the row's expect needs the new tag names.

### F1: rulings that are already clear

| Item | Rows | Work | TODO row |
|---|---|---|---|
| Weak Stomach | SQ-FGD-01, -10 | Change the probe and the two docs to "Nausea I"; no code | new (docs) |
| Wild crops | SQ-RD-26 | Remove jungle from bell pepper and coffee tags and savanna from cotton in the wild-crop biome tags; check the generator that writes them (`tools/generators.json`), not just the output; rebuild Creative Delight | `farming/wild-crops #10` |
| Iron door | SQ-OXD-14 | Delete `iron_door_to_rusty_iron_door_by_splashing` in `misc_metal_crafts.js`; fan lane then gives `exposed_iron_door`. Add the hand-craft rule: each IW exposed iron stage -> the matching Dustrial Decor rusty block (through NCH). Audit: list every Dustrial Decor rusty block in the dumps and report those with no source recipe. Tighten the row regex | `mod-integration #34` |
| Steel plate block | SQ-SPF-61 | First dump-check that `creativeengineering:steel_plate_block` is the only steel plate block (the dict also lists `davebuildingmod:*_steel_plate`; those are colored plates, not blocks, confirm). Add a compressed recipe (9 steel plates -> 1 block, and back) through NCH; update the row to check steel | `recipes/engineering #10` family, new row |
| Recipe-removal backlog | SQ-FCB-01 | Walk the 45 output refs in `recipes_to_remove.txt`: for each, either drop the item from the removal list or remove the recipe that outputs a removed item; no row relaxation | new |

### F2: product FAILs with a known row (code)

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

### F3: diagnoses (no edit until the cause is read)

- **SQ-POT-04, -04v** (`blocks/framed-and-decor #6`): read `s62_res/rows/SQ-POT-04.log` against SQ-POT-09; decide product vs scratch-environment (likely gamerule or loot-context difference); then fix the code or the row.
- **SQ-MELT-01** (`creative-compat-publish #34`): reorder the row to read the snow cells before the ice melts, rerun; if the Salt Block is still absent, diagnose the melting recipes in Compat.
- **SQ-CWG-06** (`structures/metas #12`): reproduce `/place creativeworldgen:meta/meteorite_desert_pyramid` at a located desert, read the template-pool and biome check; fix in Worldgen.
- **SQ-IP-15**: one rerun; if Fleeting golem still ends at 40.5/-60/40.5, classify the earlier 42.58/40.26 as the row baseline fault.
- **SQ-VDF-04**: stuffed_zucchini_boat lookup shows no sequenced assembly though `recipes.js:106` and the 2026-11-19 dump have it. Check whether the lookup reads a stale dump (batch) or the recipe is dropped on load (product).
- **Not-simple batch faults** SQ-AR-01, SQ-WCD-04, SQ-VDF-04, SQ-FCB-01 and second-fault rows (SQ-SPF-40, -52): fix the row text per the skill's run default 11.

### F4: test infrastructure

| Item | Work |
|---|---|
| Capture-client Xmx | Lower the heap in `eval_client.py` / launcher args (9.4 GB RSS, 2.3 GB available); re-measure on the next client block |
| Teleport-acking bot | Extend the perfBot (see `perf-suite-bot-players.md`) so SQ-CWG-09 and SQ-SPF-72 can read chunks after a teleport (`misc-gameplay #3`) |
| SQ-UPG Hearth | Boot 1 crashes in Hearth's crow nest check on the old release jars: pin a Hearth jar with the crow fix for boot 1, or change the dimension step; choose by what the old-save test needs |
| `/dumpall` baselines | Run `/dumpall` in the next game session so SQ-RFX -02, -03, -08, -11, -19 and the held rows SQ-CDJ-09, SQ-MDP-05, SQ-CDFW-02, SQ-DCM-02 get fresh baselines |
| SQ-FGD-15 | Replace natural spawns with a forced-spawn setup so the mooshroom ratios can be read |

### F5: closing the run

- Rerun list `perf/runs/r1130w2/rerun.txt` (SQ-SVA-05, SQ-RE-40, SQ-NSM-08, SQ-FF-07) plus every row touched above.
- Resume the drive: `python3 tools/scratch_query/qrun.py drive resume r1130w2` (step 205 MELT section 1 onward through 284, client block of 83 rows, end `/dumpall`), then tiers 3 and 4.
- Owner hand checks left: CQ-SINK-02, -03, CQ-PS15B-01 shots (including `wthit_snow_3` showing stone under the crosshair); client halves of SQ-MG-16, SQ-CP-04, SQ-PG-01b, SQ-NSM-10, SQ-OXD-12; OWNER-verdict rows not rerun (CQ-CMP-14, -15, -18 to -22, -26, -41, CQ-RPS-05, -09, -12, -14, -15, CQ-RPI-94).

### TODO rows for 3b (added 2026-12-01)

New: `engineering-recipes #3` (steel plate block), `mod-integration #62` (iron door and rusty hand-craft), `effect-text #3` (Weak Stomach docs),
`generators-and-tests #45` (capture client heap), `#46` (SQ-UPG Hearth boot), `#47` (`/dumpall` baselines), `#48` (SQ-FGD-15 forced spawn), `#49` (SQ-VDF-04),
`#50` (SQ-IP-15). Existing rows now pointing at this plan: `tooling/generators-and-tests #3` (SQ-FCB-01 backlog), `generators-and-tests #33`
(teleport-acking bot, also in plan_batch_faults_perf_1129.md A2: build it once), `#40` (not-simple batch faults).

### Changelog and docs

Player-visible changes get bullets in `kubejs/assets/creativecommon/changelog/unreleased.md` (iron door fan result and rusty
hand-craft, steel plate block recipe, wild-crop biomes, any recipe removal that changes a player recipe); test-only and
doc-only items get none. Writeups and test lists for each touched feature are updated in the same phase; run
`python3 tools/status_index.py` and `python3 tools/changelog_lint.py`.

### Hand-over format

Per phase: files changed, jars built and pending install (`jarstamp.py pending`), the exact row ids to run, and whether a
changelog bullet was added.

## 3c. To prompt the owner (U-P1 open items)

Asked with AskUserQuestion (skill `intake`, up to 4 per call, recommended option first) before the row's build; the
answer goes into section 1 as a ruling and the row's `decisions`. Rows and the owner's words: [plan_1.3.1.md](plan_1.3.1.md)
section 3.

| # | Row | Class | Question to prompt | Options to offer |
|---|---|---|---|---|
| P1 | E5 `raspberry-pie-publish #40` | open | Ladder view: how do 5 and 6+ unlocks on one point lay out? | 5 = 2x3 with one empty cell, 6 = full 2x3, 7+ adds a column (recommended); 5 = 2x2 plus one below; ASCII preview of each |
| P2 | E6 `raspberry-pie-publish #41` | open | New diversity level for each of Speed, Strength, Haste, Regeneration (later) and Jump Boost, Night Vision, Luck, Water Breathing (earlier) | Swap the two groups' current levels pairwise (recommended); owner gives a level per effect; fold into the ladder redesign `raspberry-pie-publish #34` |
| P3 | E8 `raspberry-pie-publish #43` | open | 'rp effect window auto aligns on left of inventory, disables movable when the inventory is closed in the shortcut was used': is this the bug seen or the wanted behavior? | Wanted: docks left of the inventory, movable only when opened by the shortcut (recommended); bug: it should stay where the player put it |
| P4 | E12 `raspberry-pie-publish #47` | open (texture) | Source for the Adjustment bread icon | Copy the vanilla bread item texture (recommended); another bread (owner names it); sources.csv row either way |
| P5 | E15 `raspberry-pie-publish #50` | open (texture) | Liquid Diet Log overview page: source and palette of the new inside texture | Owner names the source and palette (no default: textures are never picked by the agent) |
| P6 | E25 `creative-compat-publish #43` | open | 'auto fill armor to cosmetic armor when its window is open': which behavior? | Shift-click armor goes to the cosmetic slots while that screen is open (recommended); worn armor is copied into empty cosmetic slots on opening |
| P7 | E26 `creative-compat-publish #44` | open | 'add engineers gui to curios, cosmetic armor, attributes tab screens': which button or screen is the engineer's GUI? | Premise check first (find the button on the inventory screen and name its mod), then confirm with a screenshot |
| P8 | E31 `creative-compat-publish #49` | conflict + premise | Nether fog: the owner palette (wastes dark red, basalt black, crimson light red-orange, warped dark cyan, soul sand brown) replaces the 2026-11-28 ruling of vanilla per-biome fog (`creative-compat-publish #26`)? | Owner palette, vanilla fog off in the Nether, same colors through portals, soft from 6 chunks, hard cap 12 (recommended, as written); vanilla biome colors with only the distance cap. Ask after the premise check of why no fog shows |
| P9 | `cooking/kitchen #35` | open | 'knife vanish is in creative mod': read as 'happens in creative mode'? | Creative mode only: low priority, survival check (recommended); it is in a Creative mod's code |

Premise checks before their builds, prompted only when the finding leaves two readings: E22 `creative-compat-publish #40`
(which mod registers the face and hands slots, their icons and names), E29 `creative-compat-publish #47` (which mod draws
the Attributes screen and its shift tip), E34 `blockrunner #24` (whether one snow layer is excluded on purpose).

## 4. History

- 2026-12-01: plan written (U1); section 2 moved from plan_wave1_rebuild.md section 8.
- 2026-12-01: wave 1 published (owner). The update needs new version numbers in the three `gradle.properties` before
  its first release build; 1.3.0 and 1.0.0 are now published versions.
- 2026-12-01: U-P1 split and classification done (U2); the update ships in pack 1.3.1.
- 2026-12-01: scratch run r1201 / r1130w2 fix plan folded in as section 3b (U3 to U12); the separate plan_r1201_fixes.md was removed.
- 2026-12-01: section 3c lists the open items to prompt (P1 to P9) and the premise checks.
