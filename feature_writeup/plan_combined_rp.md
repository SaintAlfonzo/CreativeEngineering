<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Combined plan: Raspberry Pie

> **Status 2026-12-01: closed, merged into [plan_1.3.1.md](plan_1.3.1.md).** Content and open rows moved there (owner request, chat 2026-12-01); this file is kept for history.

Raspberry Pie rows (the standalone mod, the Diet Log, the Food Dictionary, the ladder and its effects) from the closed plans below. Release gate checks: [plan_wave1_update.md](plan_wave1_update.md) section 2.

Written 2026-12-01 from the plan consolidation: every open row (Planned, In Progress, Bug, Pinned and Testing) of the closed plans below moved here by its `plan` field; the old plans carry a status note and are closed. Ledger: [plan_consolidation_2026-12-01.csv](plan_consolidation_2026-12-01.csv). Open owner decisions: [open_decisions_2026-12-01.md](open_decisions_2026-12-01.md) (section "Raspberry Pie").

## 0. Rows (38 moved)

<!-- generated:status_index begin open_work sha1=bf4b0d4cb8d4 -->
**Open work** (generated from `todo/rows/*.csv` by `tools/status_index.py`; change a row with `tools/todo.py`). Status: 38 open TODO rows (Planned 2, Testing 36), 0 Complete.

| Id | Status | Tests | Change |
|---|---|---|---|
| `food-tuning #15` | Planned |  | Food Dictionary: hand-made type sort mirroring the JEI food family order (after that is done) |
| `food-tuning #58` | Planned | S C | Harmony: a new source (not adzuki, not the diet ladder), e.g. a rare passive mob; applies Emptiness and hostile mob flee |
| `food-tuning #2` | Testing | S+ P | Diet window 30 meals (endDecay 32 -> 30), respec ages out 5 (was 8) |
| `food-tuning #3` | Testing | S C | Diet Log: Apple Pie food history pages removed; last 30 meals list (duplicates shown) |
| `food-tuning #4` | Testing | C | Diversity shown rounded down (4.97 showed 5 before milestone 5) |
| `food-tuning #5` | Testing | C | Diet Log: per-page x, y, scale config; ladder and milestones one line lower |
| `food-tuning #6` | Testing | C | Diet Log: book background stretched by repeating its center strip, configurable width |
| `food-tuning #7` | Testing | C | Diet Log: mouse wheel flips pages |
| `food-tuning #8` | Testing | C | Diet Ladder bar: even spacing, last achieved milestone + next 4 |
| `food-tuning #9` | Testing | C | Diet Log icons: locked unlocks and unreached permanent buffs alternate their icon and the effect; unlocked effect gray with colored frame; slot rungs metal frame, no effect; active buffs green in Milestones |
| `food-tuning #10` | Testing | C | Gate text: N more unique food(s) to activate diet |
| `food-tuning #11` | Testing | C | Effect screen: smaller Change/Drop label text (buttons unchanged); hover shows how many foods age out |
| `food-tuning #13` | Testing | C | Food Dictionary: uneaten sort configurable (mod+name, name, easiest, hardest) |
| `food-tuning #14` | Testing | S C | Food Dictionary: eaten list 3-state sort button (newest unlock, latest eaten, uneaten order) |
| `food-tuning #39` | Testing | S+ C | RP standalone P2: default ladder = Apple Pie's ladder plus 10 vanilla unlockables and slots |
| `food-tuning #41` | Testing | S C | RP standalone P4: move Diet Log rename, recipe removal and item_dict keys out of the pack into Raspberry Pie |
| `food-tuning #44` | Testing | S C | RP standalone P7: pack ladder from the scratchpad (toggles, tick markers, hover taglines, new effect ids) |
| `food-tuning #46` | Testing | S~ C~ | RP standalone P9: isolation tests RPS-01 to -07 and RPI rerun |
| `food-tuning #47` | Testing | S+ C | Wither Immunity effect for the Raspberry Pie pack ladder (reserved unlock 22 at 47.1) |
| `food-tuning #48` | Testing | S C | Satiated (minecraft:saturation) as the RP pack ladder's final permanent buff at 100: V10 exception for flat rungs |
| `food-tuning #49` | Testing | S C | RP ladder: a later unlock replaces its parts (Clinging hides Climbing; Recovering hides Poison Immunity and Wither Immunity) |
| `food-tuning #50` | Testing | S C | RP ladder: once a permanent buff of an effect is active, a slot holding that effect grays out with a free respec |
| `food-tuning #51` | Testing | S C | Steady (Astringent): stops every slip effect (ice, soap), not dripleaf or pressure plates; JEI description |
| `food-tuning #52` | Testing | S C | Leaf Piercing: leaf particles of the pierced block trailing the arrow, a leaf poof where it enters |
| `food-tuning #53` | Testing | S C | Prickly II: tamed and passive mobs exempt (level I: tamed only); JEI description |
| `food-tuning #54` | Testing | S C | Lava Walker: crouch to drop into lava |
| `food-tuning #55` | Testing | S C | Fleet-Footed: lower field-of-view shift while its speed applies |
| `food-tuning #56` | Testing | S C | Display names: Astringent -> Steady, Poison Resistance -> Poison Immunity, Fire Resistance -> Fire Immunity |
| `food-tuning #57` | Testing | S C | Emptiness holds Patrol Nullifier and Phantom Bane as sub-effects |
| `food-tuning #63` | Testing | CQ-RPI-83 to CQ-RPI-91 | Raspberry Pie tweaks 2026-11-23: steady reached permanent icons, no level numeral on single-level effects, /solrp diversity and ladder commands, Stimulation back on the ladder |
| `food-tuning #65` | Testing | CQ-RPI-93 | Fleet-Footed holds Feather Feet as a sub-effect (applied hidden, listed in tooltips, JEI and JEED) |
| `raspberry-pie-publish #21` | Testing | C | Permanent buff icon keeps cycling diamond and effect while the buff is active: find and fix (rule unchanged: cycle until reached, effect alone while active) |
| `raspberry-pie-publish #22` | Testing | C | Steady text: Diet Log tagline 'No slipping; does not trigger plates, tripwires or dripleaf'; full effect description lists all three SteadyRules rules |
| `raspberry-pie-publish #23` | Testing | C | Hover taglines for the 19 ladder effects that have none: agent drafts, owner reviews the list before it is written |
| `raspberry-pie-publish #37` | Testing | CQ-RPS-14 | Drop confirm panel counts the lowered Adjustment entry and shows its icon, marked as lowered (it said 0 foods age out) |
| `raspberry-pie-publish #38` | Testing | SQ-RPS-16 | Raspberry Pie jar turns Carrot Edition hearts and milestones off by default |
| `raspberry-pie-publish #39` | Testing | CQ-RPS-15 | Already Tasted page hover: verify and fix |
| `tooling/scratch-1115-follow-ups #24` | Testing | S C | Raspberry Pie: single page, book scale 125%, horizontal buff slots and progress bar, icon swaps |
<!-- generated:status_index end open_work -->

## 1. Rows by origin plan

### From [plan_batch_faults_perf_1129.md](plan_batch_faults_perf_1129.md)

| Id | Status | Change |
|---|---|---|
| `raspberry-pie-publish #39` | Testing | Already Tasted page hover: verify and fix |

### From [plan_diet_books.md](plan_diet_books.md)

| Id | Status | Change |
|---|---|---|
| `food-tuning #10` | Testing | Gate text: N more unique food(s) to activate diet |
| `food-tuning #11` | Testing | Effect screen: smaller Change/Drop label text (buttons unchanged); hover shows how many foods age ou |
| `food-tuning #13` | Testing | Food Dictionary: uneaten sort configurable (mod+name, name, easiest, hardest) |
| `food-tuning #14` | Testing | Food Dictionary: eaten list 3-state sort button (newest unlock, latest eaten, uneaten order) |
| `food-tuning #15` | Planned | Food Dictionary: hand-made type sort mirroring the JEI food family order (after that is done) |
| `food-tuning #2` | Testing | Diet window 30 meals (endDecay 32 -> 30), respec ages out 5 (was 8) |
| `food-tuning #3` | Testing | Diet Log: Apple Pie food history pages removed; last 30 meals list (duplicates shown) |
| `food-tuning #4` | Testing | Diversity shown rounded down (4.97 showed 5 before milestone 5) |
| `food-tuning #5` | Testing | Diet Log: per-page x, y, scale config; ladder and milestones one line lower |
| `food-tuning #6` | Testing | Diet Log: book background stretched by repeating its center strip, configurable width |
| `food-tuning #7` | Testing | Diet Log: mouse wheel flips pages |
| `food-tuning #8` | Testing | Diet Ladder bar: even spacing, last achieved milestone + next 4 |
| `food-tuning #9` | Testing | Diet Log icons: locked unlocks and unreached permanent buffs alternate their icon and the effect; un |

### From [plan_post_scratch_1115.md](plan_post_scratch_1115.md)

| Id | Status | Change |
|---|---|---|
| `tooling/scratch-1115-follow-ups #24` | Testing | Raspberry Pie: single page, book scale 125%, horizontal buff slots and progress bar, icon swaps |

### From [plan_rp_standalone.md](plan_rp_standalone.md)

| Id | Status | Change |
|---|---|---|
| `food-tuning #39` | Testing | RP standalone P2: default ladder = Apple Pie's ladder plus 10 vanilla unlockables and slots |
| `food-tuning #41` | Testing | RP standalone P4: move Diet Log rename, recipe removal and item_dict keys out of the pack into Raspb |
| `food-tuning #44` | Testing | RP standalone P7: pack ladder from the scratchpad (toggles, tick markers, hover taglines, new effect |
| `food-tuning #46` | Testing | RP standalone P9: isolation tests RPS-01 to -07 and RPI rerun |
| `food-tuning #47` | Testing | Wither Immunity effect for the Raspberry Pie pack ladder (reserved unlock 22 at 47.1) |
| `food-tuning #48` | Testing | Satiated (minecraft:saturation) as the RP pack ladder's final permanent buff at 100: V10 exception f |
| `food-tuning #49` | Testing | RP ladder: a later unlock replaces its parts (Clinging hides Climbing; Recovering hides Poison Immun |
| `food-tuning #50` | Testing | RP ladder: once a permanent buff of an effect is active, a slot holding that effect grays out with a |
| `food-tuning #51` | Testing | Steady (Astringent): stops every slip effect (ice, soap), not dripleaf or pressure plates; JEI descr |
| `food-tuning #52` | Testing | Leaf Piercing: leaf particles of the pierced block trailing the arrow, a leaf poof where it enters |
| `food-tuning #53` | Testing | Prickly II: tamed and passive mobs exempt (level I: tamed only); JEI description |
| `food-tuning #54` | Testing | Lava Walker: crouch to drop into lava |
| `food-tuning #55` | Testing | Fleet-Footed: lower field-of-view shift while its speed applies |
| `food-tuning #56` | Testing | Display names: Astringent -> Steady, Poison Resistance -> Poison Immunity, Fire Resistance -> Fire I |
| `food-tuning #57` | Testing | Emptiness holds Patrol Nullifier and Phantom Bane as sub-effects |
| `food-tuning #58` | Planned | Harmony: a new source (not adzuki, not the diet ladder), e.g. a rare passive mob; applies Emptiness  |
| `food-tuning #63` | Testing | Raspberry Pie tweaks 2026-11-23: steady reached permanent icons, no level numeral on single-level ef |
| `food-tuning #65` | Testing | Fleet-Footed holds Feather Feet as a sub-effect (applied hidden, listed in tooltips, JEI and JEED) |

### From [plan_wave1_publish.md](plan_wave1_publish.md)

| Id | Status | Change |
|---|---|---|
| `raspberry-pie-publish #21` | Testing | Permanent buff icon keeps cycling diamond and effect while the buff is active: find and fix (rule un |
| `raspberry-pie-publish #22` | Testing | Steady text: Diet Log tagline 'No slipping; does not trigger plates, tripwires or dripleaf'; full ef |
| `raspberry-pie-publish #23` | Testing | Hover taglines for the 19 ladder effects that have none: agent drafts, owner reviews the list before |

### From [plan_wave1_rebuild.md](plan_wave1_rebuild.md)

| Id | Status | Change |
|---|---|---|
| `raspberry-pie-publish #37` | Testing | Drop confirm panel counts the lowered Adjustment entry and shows its icon, marked as lowered (it sai |
| `raspberry-pie-publish #38` | Testing | Raspberry Pie jar turns Carrot Edition hearts and milestones off by default |

## 2. History

- 2026-12-01: created by the plan consolidation (owner request, chat 2026-12-01); 38 rows moved.
