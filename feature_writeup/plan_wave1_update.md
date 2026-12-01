# Plan: wave 1 update (Creative Common, Creative Compat, Raspberry Pie, after 1.3.0 / 1.0.0 / 1.0.0)

<!-- generated:status_index begin open_work sha1=94fa20ae7811 -->
**Open work** (generated from `todo/rows/*.csv` by `tools/status_index.py`; change a row with `tools/todo.py`). Status: 38 open TODO rows (Planned 38), 0 Complete.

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
| `generators-and-tests #43` | Planned | C | Client capture pipeline for mod page screenshots: scripted food sets, cursor positions and screens per shot, reset between sets |
| `generators-and-tests #44` | Planned | C | Raspberry Pie page shots: diversity up then down, inventory diet bar, full diet (vanilla), carrot dict hover, grayed kept slot, readable action bar, Drop confirm panel, slot under a permanent buff, gate line plus drink tooltip, Diet Log and Liquid Diet Log in JEI, Liquid Diet Log open, more Overview gate line and Food Dictionary uneaten page and custom order |
| `mod-integration #59` | Planned | S C | Snow: 8 snow layers turn into a snow block |
| `mod-integration #60` | Planned | C | Snow: no snow overlay on full snow blocks |
| `mod-integration #61` | Planned | S | Snow: snow layers can be placed on ice and packed ice |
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
- 2026-12-01: section 3c lists the open items to prompt (P1 to P9) and the premise checks.
