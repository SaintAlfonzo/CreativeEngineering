<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Plan: pack 1.3.1 (non-blocking bugs and tweaks after 1.3.0)

Owner request (chat 2026-12-01): non-blocking bugs and tweaks go in pack 1.3.1, with the PUBLISH ERRORS FOUND notes
from the wave 1 publish playtest (Creative Common 1.3.0, Creative Compat 1.0.0, Raspberry Pie 1.0.0, published
2026-12-01). Blocking work and rulings R1 to R3: [plan_1.3.0.md](plan_1.3.0.md). Nothing here holds 1.3.0.

## 0. Owner rulings

<!-- generated:status_index begin open_work sha1=b764b57067c9 -->
**Open work** (generated from `todo/rows/*.csv` by `tools/status_index.py`; change a row with `tools/todo.py`). Status: 1 open TODO row (Planned 1), 0 Complete.

| Id | Status | Tests | Change |
|---|---|---|---|
| `releases #2` | Planned | none | Pack 1.3.1: non-blocking bugs and tweaks after 1.3.0, the wave 1 publish errors, the Common, Compat and Raspberry Pie update jars |
<!-- generated:status_index end open_work -->

| # | Item (owner's words) | Class | Ruling | Date | Source |
|---|---|---|---|---|---|
| R1 | "none of these block and will go in 1.3.01" | clear | The upgrade test, the client crash bugs, the corpse and curios item loss and the knife go to 1.3.1 | 2026-12-01 | AskUserQuestion 2026-12-01 |
| R2 | "knife vanish is in creative mod" | open | Recorded on `cooking/kitchen #35`; read as "happens in creative mode", to confirm when the row is worked | 2026-12-01 | AskUserQuestion 2026-12-01 |

## 1. Moved from the 1.3.0 blocker candidates

| Row or rows | What | Note |
|---|---|---|
| UPG.qb (SQ-UPG-01 to -16) | 1.2.02 world boots on the new jars with ids, items, block entities, dimensions and configs carried | r1130w2 step 77 (2026-12-01): 11 FAIL, 2 LOOK; boot 1 on the 1.2.02 jars timed out at the manifest step, so most FAILs are likely a batch fault (judge first). Players on the live server meet this on 1.3.0 |
| `performance-and-server #8` | Client SIGSEGV on a teleport into the Nether with Distant Horizons | |
| `tooling/scratch-1115-follow-ups #2` | AMD portal SIGSEGV | Pinned by the owner until seen again (2026-11-29) |
| `cooking/kitchen #35` | Knife disappears on pickup from a cutting board | R2 |
| `creative-compat-publish #36` to `#38` | Corpse and curios item loss (section 3) | |

## 2. Other open Bug rows

`pack/server #25` (generated falling blocks fall on first tick), `pack/server #37` (boot ERROR baseline),
`performance-and-server #19` (swap scan unpacks loot chests), `jei/jei-coverage #8` (flower crown JEI freeze),
`farming/crops #42` (grass crop season lang), `gameplay/time #4` (clock frozen while sleeping), `creative-calendar #2`
(grass does not spread), `mobs/tweaks #2` (MCA villagers glitch while sleeping), `items/jars #7` (Create pump and
Supplementaries jar), `gear-tuning #1` (Equipment NCH errors off the full pack), `hearth-and-harvest #2` and `#7`
(scratch FAILs). Any of them fixed before 1.3.0 staging simply ships in 1.3.0.

## 3. Publish errors intake (scratchpad 2026-12-01, PUBLISH ERRORS FOUND)

The update jars for Common, Compat and Raspberry Pie are planned in [plan_wave1_update.md](plan_wave1_update.md)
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
| E12 | `raspberry-pie-publish #47` | Adjustment icon: bread instead of paper | open (texture source) |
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

## 4. History

- 2026-12-01: plan written; rows E1 to E37 added; rulings R1, R2.
