# Plan: Raspberry Pie 2.0.0, XP from new foods (2026-11-28)

> **Status 2026-12-01: closed, merged into [plan_1.3.1.md](plan_1.3.1.md).** Content and open rows moved there (owner request, chat 2026-12-01); this file is kept for history.

<!-- generated:status_index begin open_work sha1=cac16261c1cc -->
**Open work** (generated from `todo/rows/*.csv` by `tools/status_index.py`; change a row with `tools/todo.py`). Status: 3 open TODO rows (Planned 3), 0 Complete.

| Id | Status | Tests | Change |
|---|---|---|---|
| `food-tuning #70` | Planned | SQ-RPI-09 to SQ-RPI-13 | Raspberry Pie 2.0 P1: XP from new foods (hunger, saturation, diversity, effects; x 1.003^n, cap 1000; config; Carrot resetOnDeath default pinned false) |
| `food-tuning #71` | Planned | CQ-RPI-94 | Raspberry Pie 2.0 P2: 'You got experience from eating a new food' message, XP green, waiting copies merge and move to the back |
| `food-tuning #72` | Planned | CQ-RPI-98 | Raspberry Pie 2.0 P3: Food Dictionary Experience page after the stats page; mod version 2.0.0 |
<!-- generated:status_index end open_work -->

Owner notes from `todo/scratchpad.md` (block "xp from eating food?"), taken in 2026-11-28 with the intake skill.
Target: the next major version of Spice of Life: Raspberry Pie Edition (`development/solRaspberryPie`, `mod_version`
1.0.0 -> 2.0.0). Feature writeup: [raspberry_pie.md](raspberry_pie.md) section 12.17. Nothing built yet.

## 1. Intake

| # | Item (owner's words) | Class | Notes |
|---|---|---|---|
| X1 | "xp value added scaled on (saturation, hunger, diversity value, and effect count/length/strength)" | open | which meals pay, scale, how effects count: rulings R1, R2, R4 |
| X2 | "soft exponential increasing xp(raw, not lvs) added for each new food eaten and added to carrot food dict" | open | curve, cap, how it meets X1: R3, R5; premise: Carrot's list is cleared only by command or `resetOnDeath` (pack and Carrot 1.14.0 default: false, `SOLCarrotConfig$Server` bytecode `iconst_0`) |
| X3 | "notes in food dict describing behavior" | open | where in the Food Dictionary: R7 |
| X4 | "in world message like diet bonus message for xp gained from new food, dont state amount" | clear | the diet message line and queue ([MessageQueue.java](../development/solRaspberryPie/src/main/java/com/SaintAlfonzo/solraspberrypie/client/MessageQueue.java)); color R8 |
| X5 | "collapse multiple messages together when in queue and put to back of queue on queue updates" | clear | a waiting copy is removed and one copy is added at the back |
| X6 | "'You got experience from eating a new food'" | clear | the exact text |

## 2. Owner rulings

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

### Level equivalents (from level 0, vanilla formula)

| XP | Level |
|---|---|
| 323 | 15.2 (level 15 = 315 XP) |
| 500 | 19.1 (level 19 = 493 XP) |
| 1000 | 26.0 (level 26 = 997 XP) |

### Example values (A1 weights, R5)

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

## 3. Phases

| Phase | Work | TODO row |
|---|---|---|
| P1 | Server: hook Carrot's `FoodList.addFood` when the food is new ([CarrotFoodListMixin.java](../development/solRaspberryPie/src/main/java/com/SaintAlfonzo/solraspberrypie/mixin/CarrotFoodListMixin.java) already sees that moment); compute A1 x R3, cap R5, pay A4; config section `[newFoodXp]` (enabled, hungerWeight, saturationWeight, diversityWeight, effectWeight, growthRate 1.003, cap 1000); `resetOnDeath` default pinned false in [CarrotConfigDefaultsMixin.java](../development/solRaspberryPie/src/main/java/com/SaintAlfonzo/solraspberrypie/mixin/CarrotConfigDefaultsMixin.java) | food-tuning #70 |
| P2 | Message: new `S2CMessage` kind, lang key `solraspberrypie.msg.new_food_xp` = "You got experience from eating a new food", `#80FF20`; queue rule X5 (remove the waiting copy, add one at the back) | food-tuning #71 |
| P3 | Food Dictionary "Experience" page after the stats page (R7, text in section 4), lang keys, hidden when A6 is off; `mod_version` 2.0.0 | food-tuning #72 |
| P4 | Writeup section 12.17 to built, changelog bullet, queue rows CQ-RPI-94 and up / SQ-RPI-09 and up in `rows/RPI.qb` | rows above |

## 4. Experience page text (draft, lang keys)

> **Experience**
> The first time you eat a food you gain experience.
> - Filling and saturating foods give more.
> - Foods unlike the rest of your diet give more.
> - Good effects add more, bad effects take some away.
> - Each new food in this book gives a little more than the last.

## 5. Tests (planned ids, written as queue rows in P4)

- SQ-RPI-09: first meal of a new food pays the computed XP (bread at n = 0 gives 6); a second meal of it pays 0.
- SQ-RPI-10: growth factor and cap: `/solrp` or Carrot list set to n = 1000 and 1697, steak pays 188 and 1000.
- SQ-RPI-11: harmful effects subtract; a food whose total is 0 or less pays nothing and sends no message.
- SQ-RPI-12: Carrot clear then re-eat pays again (R6); `resetOnDeath` absent from a fresh `solcarrot-server.toml` defaults false.
- SQ-RPI-13: `[newFoodXp] enabled = false` pays nothing.
- CQ-RPI-94: message text, color, no amount; three new foods eaten quickly show one line, moved to the back of the queue.
- CQ-RPI-98: Experience page sits after the stats page and is hidden when the feature is off.

## History

- 2026-11-28: intake of the scratchpad block; rulings R1 to R8 (AskUserQuestion), defaults A1 to A7.
