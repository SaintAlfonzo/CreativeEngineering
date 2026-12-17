<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Plan: pack 1.3.1 (the next update after 1.3.0)

**Type:** plan ([layout.md](todo/layout.md)). The running record of this update: scope, rulings, order, what was built
and run. Several agents add to it; each adds a line to section 13.

- **Status of a change:** only in its TODO row (`python3 tools/todo.py find --plan plan_1.3.1.md --open`).
- **Open decisions:** only in [plan_1.3.1_decisions.md](plan_1.3.1_decisions.md). An answer becomes a ruling here and leaves that file.
- **Separate:** [plan_flesh_2.md](plan_flesh_2.md), [plan_cold_sweat.md](plan_cold_sweat.md) section 6 (snow), [plan_raspberry_pie.md](plan_raspberry_pie.md) (Raspberry Pie), [plan_scratch_testing.md](plan_scratch_testing.md) (scratch test tool rows of Generators and Tests, moved there 2026-12-04).

## Contents

| Section | Holds |
|---|---|
| 0 | Owner rulings and settled decisions |
| 1 | Bugs moved from 1.3.0, other open bugs, 1.3.0 leftovers |
| 2 | Publish errors E1 to E37 |
| 3 | Wave 1 update: Common, Compat, Raspberry Pie jars |
| 4 to 6 | Rows of the merged plans, by id |
| 7, 8 | Raspberry Pie: moved to [plan_raspberry_pie.md](plan_raspberry_pie.md) |
| 10 | Snow rules: moved to [plan_cold_sweat.md](plan_cold_sweat.md) |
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
| SNOW-D0, D1, D7 | SN-1, SN-5, SN-3 in [plan_cold_sweat.md](plan_cold_sweat.md) 6.3 |
| F1-U5 | R4 |
| CMP-D3, P8 | R5 |
| CR-D1 | Built: `spawnRadius 0` in the test config; the 1.2.02 boot passes (r1203) |
| OC1 | Toxin effect: 25% raw, 0.5% cooked or in a dish, pufferfish included (owner, 2026-12-05; `ocean-foods #2`) |
| WC1 | Caves (crystal, desert, ice) and mountain steppe stay bare, accepted; skylands gets the common crops of biomes with similar temperatures, owner reviews the result (owner, 2026-12-05; `wild-crops #15`) |
| HH1 | Salt lick: replace the wear stages with three shrinking layers, then an empty block (owner, 2026-12-05; `largecontent/mod-additions #59`) |
| CK1 | Oven patterns kept, after a clash check against every mod's recipes (owner, 2026-12-05; `oven #9`) |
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
| REL-1 | Accept the loss: no carry-over of baby_mobs, creative_labels and more_mooblooms values (owner, 2026-12-05; `releases #2`) |
| CONF (FX-3, SR-D1, SR-D2, SR-D5, SR-D6, F2-D2, F2-D3, F2-D4, F2-D6, F1-D10, F1-D3) | Confirmed as built (owner, 2026-12-05); `structure_group_estimates.md` still to be committed as generated output |
| R4-1 | Fix the docs: crow nests stay about 1 in 10 forest chunks (owner, 2026-12-05; `largecontent/mod-additions #73`) |
| R4-2 | All golden and gilded food can be eaten at full hunger (owner, 2026-12-05); audit every golden and gilded food, fix `roll_delight.md` (`largecontent/mod-additions #39`) |
| R4-3 | Dragon Tonic -> Dragon Brew: a 2-step Brewin' and Chewin' style keg brew (first fluid dragon breath, second Dragon Tonic), keg only, stack 32, texture review against the other brews (owner, 2026-12-05); needs its own row |
| R4-4 | Blazing Apple stays Fire Resistance I; the pack caps effects that gain nothing above I; fix `hostile_delight.md` (owner, 2026-12-05; `#45`) |
| R4-5, R4-6 | R4-5: drop the 15 % comparison (`structures/metas #13`). R4-6: owner looks at one waystone ruin in game, then the test text follows (owner, 2026-12-05) |
| DC-1 | Investigate placeable dreamcatcher models or textures in jars not installed; +5 levels from 0 on every sleep, hand rule kept (owner, 2026-12-05; `gameplay/misc #18`) |
| FX-1, CR-D2, SNOW-D4 | Keep wagon witch spawns and fix ST-317; keep the 1.2.02 set and add a 1.3.0 boot-1 set after 1.3.0 ships; skip a carried FOV 0.25 (owner, 2026-12-05) |
| F1-D7, F1-D8, F1-D9 | Remove the microblock recipe. Electrum mixing: the only Create mixing recipe makes Create Additions electrum, so re-point it to `i.ingot_electrum`. Netherite plate (`vintageimprovements:netherite_sheet`) only by the existing 3-blow helve hammer recipe; remove the pressing recipe and any other source (owner, 2026-12-05; `tooling/generators-and-tests #3`) |
| CMP-D4 | Face slot had raw item and slot names, hands slot missing; full Curios slot audit: dump every slot, add items that logically fit, disable slots nothing fits (owner, 2026-12-05; `creative-compat-publish #40`) |
| CMP-D6, CMP-D1, CMP-D5, CMP-D7, CMP-D8 | All five MCA rings fit the ring slot; shift-click armor fills cosmetic slots; Lightman's Currency buttons removed from both inventories (Team Manager kept reachable another way); Curios columns fit screen height; agent drafts attribute descriptions (owner, 2026-12-05) |
| CMP-D2 | Palette swap the outlines and borders to the Engineer's GUI borders, paint the treated wood texture on the blank areas; previews first (owner, 2026-12-05; `creative-compat-publish #44`); sources.csv rows. Built as copied Engineer's pieces instead of a swap; Curios multi-column design approved (owner, 2026-12-05), see the brief E26 |
| CMP-D9 | Empty corpse: 2 hits to a skeleton, 2 hits to destroy it, never any drops (owner, 2026-12-05; `creative-compat-publish #48`) |
| SNOW-D5, SNOW-D6 | D5: camera smoothing only. D6: no Walk Through line on unripe crops (they walk at 1.00x) (owner, 2026-12-05; `blockrunner #22`, `#23`) |
| CR-D4, BUG-D7 | Creative Delight mixin hands the knife back in creative; split items 1273, 1232 and 307 out of `hearth-and-harvest #2` (owner, 2026-12-05) |
| F1-D1, F1-D2, F1-D2b, F1-D2c, F1-D5, F1-D6 | Delete the rusty trapdoor splashing recipe; no hand-craft for cut and plate iron; add rusty ingot, nugget and sheet metal to the removed list; door and trapdoor stages exposed, weathered, rusted hand-craft to rusty; compressed steel plate block is the same block with 9 to 1; add the four missing plate block recipes now (owner, 2026-12-05) |
| T-CM1, CR-D3 | Build the persistent JEI tooltip and color cache now (`performance-and-server #13`); AMD draw-call crash stays pinned (`#8`) (owner, 2026-12-05) |
| BUG-C1, T-CLOSE, BUG-D5, T-BF4, T-CM2 | Apply the held status changes (owner, 2026-12-05) |
| BUG-D3, BUG-D4 | Audit all armor textures and models, allow trims only on standard vanilla-shaped armor that takes trims in later versions. Grass, ferns, flowers and other pass-through plants with no growth stages show no WTHIT season line (owner, 2026-12-05) |
| T-CM3, T-BF3, T-BF5 | Review all 199 loading tip drafts; fold R7 into the F5 rerun; the 91 failed compat recipes are done in U-P2 (owner, 2026-12-05) |
| T-OJ2, T-OJ5, T-OJ6, T-OJ1, SR-D4 | Cauldron recipe helper, folding in the sap and salt cauldron tweaks; no adzuki replant mixin; hanging pots: owner looks, then remove, include in the flower test world; T-OJ1 goes to the food plan's decisions; flesh mobs: Harvesting is only an extra Looting level, no roll of its own (owner, 2026-12-05) |
| Rusty sets | Quark rusty iron plate dropped; Dustrial Decor rusty blocks and the Dramatic Doors rusty doors built from them are named Old; Immersive Weathering rusted stages keep their name (owner, 2026-12-05; `mod-integration #106`) |
| RUSTY-1 | Display names read Old <base name>, ids unchanged (owner, 2026-12-05; `mod-integration #106`) |
| T-BF2, T-BF6 | T-BF2: stone under the crosshair is correct, no bug (owner, 2026-12-05). T-BF6: flesh spilling into a biome that is not a flesh Heap turns to rotten flesh blocks (`i.rotten_flesh_block`) at world generation (owner, 2026-12-05; `tooling/scratch-1115-follow-ups #16`, new Biomes row) |

Oxidation and rust work (`mod-integration #62`, `#106`) moved 2026-12-15 to [plan_creative_oxidation.md](old_plans_need_execute/plan_creative_oxidation.md) (R62 to R64); do not build it from this plan.

Prompts P1 to P7 and P9 of the wave 1 update live on as CMP-D1, CMP-D2 and CR-D4 in the decisions doc, and
RP-D1 to RP-D5 in [plan_raspberry_pie_decisions.md](plan_raspberry_pie_decisions.md).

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
| E26 | `creative-compat-publish #44` | Engineer's GUI on the Curios, Cosmetic Armor and Attributes screens | built (Cosmetic Armor, Curios sheet); multi-column panel code goes with E24; Attributes open |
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
2026-12-01, the owner's PUBLISH GOOD list, summarized under the table); it is evidence, not the verdict on the update jars.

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

None left: `mod-integration #26` is in [plan_cold_sweat.md](plan_cold_sweat.md).

#### From [plan_small_fixes_1116.md](old_plans_need_execute/plan_small_fixes_1116.md)

`gameplay/blockrunner #12`, `mobs/tweaks #27`

#### From [plan_wave1_publish.md](plans_archive/plan_wave1_publish.md)

`creative-compat-publish #22`, `creative-compat-publish #23`, `creative-compat-publish #8`

#### From [plan_wave1_rebuild.md](old_plans_need_execute/plan_wave1_rebuild.md)

`creative-compat-publish #26`, `creative-compat-publish #27`, `creative-compat-publish #29`

## 7. Raspberry Pie rows: moved

Moved to [plan_raspberry_pie.md](plan_raspberry_pie.md) on 2026-12-04, with E5 to E17 of section 2. They still ship with 1.3.1
(steps 1 and 4).

## 8. Raspberry Pie 2.0.0: moved

XP from new foods is section 3 of [plan_raspberry_pie.md](plan_raspberry_pie.md). Whether it ships in 1.3.1 is decision PL-1 there.

## 9. Moved

Open decisions: [plan_1.3.1_decisions.md](plan_1.3.1_decisions.md).

## 10. Snow rules: moved

Moved to [plan_cold_sweat.md](plan_cold_sweat.md) on 2026-12-04: the rules and rulings SN-1 to SN-20 (its section 2), rows
`blockrunner #24`, `#26` to `#31` and `mod-integration #26`, `#59`, `#60`, `#61`, `#63`, `#64`. They still ship with 1.3.1
(steps 1 and 3).

## 11. Execution order (2026-12-02)

Investigations of 2026-12-01 and 2026-12-02 are in eight briefs; every row cited here carries an "investigated" log line. Rows are not copied: open the row. One code (`impl`) session at a time; Creative Delight and Creative Common build through `:creativeDelight:` and `:creativeCommon:` ([pack-layout](agent_notes/pack-layout.md)). Common goes first among the jars because Compat (E2) and Raspberry Pie (E17) read its keys and layout, and Compat B4 needs a Common and Equipment rebuild.

### 11.1. Briefs

| Brief | Covers | Plan section |
|---|---|---|
| [plan131_crashes_upgrade.md](briefs/plan131_crashes_upgrade.md) | SQ-UPG Hearth boot, AMD draw crash, cutting board in creative, pinned portal rows | 1, 3.3b F4 |
| [plan131_raspberry_pie.md](briefs/plan131_raspberry_pie.md) | E5 to E17 and the Raspberry Pie 2.0.0 XP rows | [plan_raspberry_pie.md](plan_raspberry_pie.md) |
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
| 1 Creative Common | snow: [plan_cold_sweat.md](plan_cold_sweat.md) step S2 (`mod-integration #61`), `performance-and-server #19` (ItemMerges loot accessor), Raspberry Pie: [plan_raspberry_pie.md](plan_raspberry_pie.md) step 1 (`raspberry-pie-publish #52`), fluid-fill fix if placed in NCH | `:creativeCommon:` build, install, restart | agent (impl) | RP-D9 (see its plan); snow: SNOW-D3 |
| 2 Creative Equipment | `gear-tuning #1` (`global.has` guards), `creative-compat-publish #40` (slot names, worn-item drawing), `creative-compat-publish #41` (five MCA rings) | `:creativeEquipment:` | agent (impl) | BUG-D6, CMP-D4, CMP-D6 |
| 3 Creative Compat | B2 `#36`, `#48`; B3 `#38`, `#39`; B5 `#45`, `#46`, `#43`, `#42`; B6 `#47`; B7 `#49`; `blockrunner #22`, `#23`, `#25`; snow: [plan_cold_sweat.md](plan_cold_sweat.md) steps S3 and S4; T1 `#44` textures | `:creativeCompat:` | agent (impl); textures: owner palette, agent runs `palette_swap.py` | CMP-D1, D2, D5, D7 to D9, SNOW-D5, D6; snow: see its plan |
| 4 Raspberry Pie | [plan_raspberry_pie.md](plan_raspberry_pie.md) steps 2 to 6 | `:solRaspberryPie:` | agent (impl) | see its plan |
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

- 2026-12-05: from [plan_combined_other_jars.md](old_plans_need_execute/plan_combined_other_jars.md) (owner, 2026-12-05): Creative Split
  `creativesplit/audit #1`, `deps #26`, `deps #27`, `ids #24`, `ids #25`, `regression #14`; loading tips
  `ui/loadingtips #1` to `#4`. T-OJ7 and the parked art list left the decisions doc for the dated fixes and food and
  farming plans.

- 2026-12-04: crash, worldgen and gameplay Bug rows of step 0, 1, 2, 5 and 7 (the `server-stability`, `earth-fill`, `seasoning #31`, `gear-tuning`, `hostile-delight #2`, `#3`, `pack/server #19`, `#25`, `#37` rows and others) moved to [plan_serious_fixes.md](plan_serious_fixes.md); `python3 tools/todo.py find --plan plan_serious_fixes.md` lists them. Their decisions stay here.

- 2026-12-02: section 10 (snow rules, SN-1 to SN-15) added; later the same day SN-16 to SN-20 and the 3-block sink (SN-4 changed); SNOW-D0, D1 and D7 answered; rows `blockrunner #26` to `#31`, `mod-integration #63`, `#64` added, `#59` and `blockrunner #24` unpinned; snow flip removed from step 0a.

- 2026-12-02: scratch run r1201d carry-over added (section 11.3: open batch faults, product FAILs; section 12.9: SR-D1 to SR-D7; F2-D3 and F2-D6 marked as already applied in row text).

- 2026-12-01: plan written; rows E1 to E37 added; rulings R1, R2.
- 2026-12-01: merged plan_wave1_update, plan_combined_bugfixes, plan_combined_common, plan_combined_compat, plan_combined_rp, plan_rp_2_0 and open_decisions_2026-12-01 into this plan (owner request, chat 2026-12-01); open rows retargeted here. Earlier history stays in the closed plans.
- 2026-12-02: eight investigation briefs applied (`briefs/plan131_*.md`), investigated log lines added to the rows; sections 11 (execution order) and 12 (decisions to prompt) added; corrections to sections 3.3b F1, 8.5 and 9; History renumbered 13.
- 2026-12-04: consolidated (owner request). Sections 3.3c, 9 and 12 moved to [plan_1.3.1_decisions.md](plan_1.3.1_decisions.md), settled items to section 0.1; sections 4 to 7 reduced to row ids; 11.3 refreshed from r1203 and r1204; 14 bug rows added; 1.3.0 leftovers in 1.3. The five merged plans and the old decision list are in `plans_archive/`.
- 2026-12-04: snow rules, rows and questions moved to [plan_cold_sweat.md](plan_cold_sweat.md) (owner request).
- 2026-12-04: Raspberry Pie rows, rulings and questions moved to [plan_raspberry_pie.md](plan_raspberry_pie.md) (owner request).
- 2026-12-05: every open decision answered by the owner (section 0.1); only the owner looks T-BF2 and T-BF6 remain in the decisions doc.
- 2026-12-05: rows added from the answers: `mod-integration #106` to `#109` (rusty sets, Dragon Brew, golden food audit, flesh Looting), `hearth-and-harvest #10` to `#12` (BUG-D7 split), `creative-compat-publish #50`, `#51` (Curios audit, LC buttons), `jei-coverage #35` (armor trims), `dairy-fats-and-batter #4` (cauldron helper). Dreamcatcher stays on `gameplay/misc #18`.
- 2026-12-05: all decisions answered (section 0.1); the decisions doc is kept for the build-time items B-1 to B-8 (owner).
- 2026-12-14: Creative Compat step 3 rows `creative-compat-publish #36` to `#47`, `#50`, `#51` (the Curios and inventory screen work) moved to [plan_curios_inventory.md](plan_curios_inventory.md); `#48` (corpse attacks) and `#49` (Nether fog) stay here.
