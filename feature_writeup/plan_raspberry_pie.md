<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Raspberry Pie plan (2026-12-04)

**Type:** plan ([layout.md](todo/layout.md) type b). The one running record for Spice of Life: Raspberry Pie Edition: the
Diet Log, the Food Dictionary, the diet ladder and its effects, food diversity, food values, and XP from new foods. Row
status and text stay in `todo.csv`.

Rows: `python3 tools/todo.py find --plan plan_raspberry_pie.md --open`. Open decisions:
[plan_raspberry_pie_decisions.md](plan_raspberry_pie_decisions.md).

**Holds:** every open row of the Raspberry Pie Publish and Food Tuning families, and five rows of other families that are
about Raspberry Pie. Merged on 2026-12-04 from the docs in section 7.

**Release:** steps 1 to 6 were part of pack 1.3.1 and still are, except that decision PL-1 asks about step 5.

**Ruling ids** are the old ids with a prefix per source plan; section 4 names the prefixes. The `W2-` and `N` ids are unchanged.

## 1. Order

31 rows are Planned, 4 In Progress and 1 Pinned. 90 are built and wait on in-game checks. The order of steps 7 to 11 is an
agent default.

| Step | Work | Rows | Target | Waits on |
|---|---|---|---|---|
| 1 | Inventory effect list in two rows | `raspberry-pie-publish #52` | Creative Common | RP-D9 |
| 2 | Bread icon, vanilla ladder order | `raspberry-pie-publish #47`, `#41` | Raspberry Pie | RP-D4, RP-D2 |
| 3 | Drop panel: sources, sums, columns | `raspberry-pie-publish #42`, `#44`, `#45` | Raspberry Pie | nothing |
| 4 | Ladder view, uneaten sorts, effect window, creative inventory, hover tips, in this order | `raspberry-pie-publish #40`, `#48`, `#43`, `#51`, `#46` | Raspberry Pie | RP-D1, RP-D7, RP-D3, RP-D8, RP-D6 |
| 5 | XP from new foods (section 3), jar 2.0.0 | `food-tuning #70`, then `#71`, `#72` | Raspberry Pie | PL-1 |
| 6 | Liquid Diet Log overview page | `raspberry-pie-publish #50` | Raspberry Pie | RP-D5 |
| 7 | Effects: Harmony from the Allay; Steady on slime | `food-tuning #58`; `food-tuning #68` | Creative Common | nothing; EF1 |
| 8 | Food values: the tuning system first, then golden foods, soups, cultures, skewers | `food/types-and-tuning #1`, then `#3`, `#8`, `#9`, `#19` | Creative Delight | `#1`: nothing; then FV1 to FV4 |
| 9 | Food effects: dragon audit, high-value meals, seafood, golden families, formless foods | `food-tuning #1`; `food/types-and-tuning #18`, `#20`, `#24`, `#25` | Creative Delight | `food-tuning #1`: nothing; then FE1 to FE4 |
| 10 | Food families, golden crates | `food/types-and-tuning #13`, `#17` | Creative Delight | FF1, FF2 |
| 11 | Food Dictionary order by food family | `food-tuning #15` | Raspberry Pie config | the JEI food family order |
| any | Test only: clearing the Carrot Edition history (RPI-49) | `raspberry-pie-publish #49` | game | any install |
| any | In-game checks on the built rows | `find --plan plan_raspberry_pie.md --status Testing` | game | owner asks for a run |
| - | Waiting on owner art: Liquid Diet Log item texture | `food/types-and-tuning #35` | art | owner |
| - | Pinned until errors show: smelting and seasoning in diversity | `food-tuning #64` | Creative Delight | owner |
| - | Probably nothing left to build | `food-tuning #16`, `#31`, `#69`, `raspberry-pie-publish #34` | none | CL1 to CL4 |

Code findings and file positions for steps 1 to 6: [plan131_raspberry_pie.md](briefs/plan131_raspberry_pie.md) (its D1 to D9
are RP-D1 to RP-D9 here). For steps 8 to 10: [food_types-and-tuning.md](briefs/food_types-and-tuning.md), parts of it older
than the rows.

## 2. Holes

### 2.1 Rulings that replaced each other

| Subject | Standing ruling | Replaced |
|---|---|---|
| Diet window | 32 meals, 8 x 4 grid on the first page (DL2-14) | 30 meals (DL1-11, ON-8) |
| Printed diversity | Two decimals, rounded down (DL2-4) | One decimal (DL1-10) |
| Diet Log extra width | 48 px (`raspberry-pie-publish #28`) | 40, then half the book, then 47 |
| Diversity icon | The eaten food closest to the window's average value (DL2-10) | Bands by diversity (ON-12) |
| Hardest sort | Back in the uneaten sorts (`raspberry-pie-publish #27`) | Folded into "highest diversity" (DL2-17) |
| Aged-out foods | Removed from memory (`raspberry-pie-publish #26`) | Kept |
| Reached permanent buff icons | Steady effect icon (`food-tuning #63`) | Icon keeps alternating |
| Best possible diet | 100 (FD-R15) | 120 (FD-R14), 138 before it. The tier tops in the title of `food-tuning #33` are older still |
| Diversity table | Ships in Creative Delight (SA-A7) | In the Raspberry Pie jar (FD-R1) |
| Default unlocks | The 2026-11-22 list (SA-P6); RP-D2 asks for new levels | SA-D2 |
| Stimulation | On the pack ladder, replaces Refreshing and Sweetening | Left off |
| Fleet-Footed fix and view setting | Creative Compat (W2-3) | Raspberry Pie (SA-A8, `food-tuning #55`) |
| Project page layout | [page_format.md](project_pages/page_format.md) | W2-6 |

### 2.2 Rows that overlap

- Vanilla ladder levels: `raspberry-pie-publish #41` and the ladder redesign `#34`.
- Liquid Diet Log art: `raspberry-pie-publish #50` (inside of the book) and `food/types-and-tuning #35` (the item).
- Effects on good meals: `food/types-and-tuning #18` and the dragon audit `food-tuning #1`.
- Can values (`cans/canning #1`, food and farming plan) follow step 8.

## 3. XP from new foods (Raspberry Pie 2.0.0)

Not built. `food-tuning #70` to `#72`.

### 3.1 Intake

| # | Item (owner's words) | Class | Notes |
|---|---|---|---|
| X1 | "xp value added scaled on (saturation, hunger, diversity value, and effect count/length/strength)" | open | which meals pay, scale, how effects count: rulings XP-R1, XP-R2, XP-R4 |
| X2 | "soft exponential increasing xp(raw, not lvs) added for each new food eaten and added to carrot food dict" | open | curve, cap, how it meets X1: XP-R3, XP-R5; premise: Carrot's list is cleared only by command or `resetOnDeath` (pack and Carrot 1.14.0 default: false, `SOLCarrotConfig$Server` bytecode `iconst_0`) |
| X3 | "notes in food dict describing behavior" | open | where in the Food Dictionary: XP-R7 |
| X4 | "in world message like diet bonus message for xp gained from new food, dont state amount" | clear | the diet message line and queue ([MessageQueue.java](../development/solRaspberryPie/src/main/java/com/SaintAlfonzo/solraspberrypie/client/MessageQueue.java)); color XP-R8 |
| X5 | "collapse multiple messages together when in queue and put to back of queue on queue updates" | clear | a waiting copy is removed and one copy is added at the back |
| X6 | "'You got experience from eating a new food'" | clear | the exact text |

### 3.2 Owner rulings

| # | Item (owner's words) | Class | Ruling | Date | Source |
|---|---|---|---|---|---|
| XP-R1 | X1 which meals | open | **New foods only**: XP is paid only when a food is added to Carrot's eaten list (the Food Dictionary); repeat meals pay nothing | 2026-11-28 | AskUserQuestion 2026-11-28 |
| XP-R2 | X1 scale | open | **Large**: food XP about 4 for bread, 10 for steak, 25 for the best foods (before the growth factor); every weight a config value | 2026-11-28 | AskUserQuestion 2026-11-28 |
| XP-R3 | X2 curve | open | **Gentle exponential, capped, configurable**: factor 1.003^n (n = foods in the Food Dictionary) | 2026-11-28 | AskUserQuestion 2026-11-28 |
| XP-R4 | X1 harmful effects | open | **Harmful subtract**: beneficial effects add, harmful ones subtract, the meal floors at 0 XP | 2026-11-28 | AskUserQuestion 2026-11-28 |
| XP-R5 | X1 + X2 combine | open | **Multiply, cap the total at 1000 XP** (replaces the 500 cap from XP-R3): XP = food XP x 1.003^n, at most 1000 | 2026-11-28 | AskUserQuestion 2026-11-28 |
| XP-R6 | X2 pay once | open | **XP follows Carrot's list**: a food re-added after a clear pays again; Raspberry Pie pins Carrot's `resetOnDeath` default to false beside its other Carrot default overrides | 2026-11-28 | AskUserQuestion 2026-11-28 |
| XP-R7 | X3 notes location | open | **Own page after the stats page**: an "Experience" page between the stats page and the eaten foods | 2026-11-28 | AskUserQuestion 2026-11-28 |
| XP-R8 | X4 color | open | **XP green** `#80FF20` (vanilla XP bar lime) | 2026-11-28 | AskUserQuestion 2026-11-28 |
| XP-A1 | food XP formula | - | food XP = 0.5 x hunger + 0.25 x saturation points + 1.0 x diversity value + effect term; effect term = sum over the food's effects of +/-(amplifier + 1) x seconds / 20 x chance (+ beneficial, - harmful, neutral 0); weights are config values | 2026-11-28 | confirmed (owner, 2026-11-29) |
| XP-A2 | n | - | n = size of Carrot's list before the food is added (first food: factor 1) | 2026-11-28 | confirmed (owner, 2026-11-29) |
| XP-A3 | rounding, zero | - | round to whole XP after the cap; 0 XP pays nothing and queues no message | 2026-11-28 | confirmed (owner, 2026-11-29) |
| XP-A4 | delivery | - | `Player.giveExperiencePoints` on the server: no orbs, no pickup sound, Mending does not take it | 2026-11-28 | confirmed (owner, 2026-11-29) |
| XP-A5 | what counts | - | anything Carrot adds to its list pays: eaten food, drinks Carrot records, placed pie and cake bites (`PlacedFoodSol$CarrotBridge`), lunchbox foods | 2026-11-28 | confirmed (owner, 2026-11-29) |
| XP-A6 | switch | - | server config `[newFoodXp] enabled = true`; off: no XP, no message, Experience page hidden (state synced in `S2CState`) | 2026-11-28 | confirmed (owner, 2026-11-29) |
| XP-A7 | merged text | - | merged lines keep the singular text exactly as the owner wrote it (no plural form) | 2026-11-28 | confirmed (owner, 2026-11-29) |

#### Level equivalents (from level 0, vanilla formula)

| XP | Level |
|---|---|
| 323 | 15.2 (level 15 = 315 XP) |
| 500 | 19.1 (level 19 = 493 XP) |
| 1000 | 26.0 (level 26 = 997 XP) |

#### Example values (XP-A1 weights, XP-R5)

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

### 3.3 Phases

| Phase | Work | TODO row |
|---|---|---|
| P1 | Server: hook Carrot's `FoodList.addFood` when the food is new ([CarrotFoodListMixin.java](../development/solRaspberryPie/src/main/java/com/SaintAlfonzo/solraspberrypie/mixin/CarrotFoodListMixin.java) already sees that moment); compute XP-A1 x XP-R3, cap XP-R5, pay XP-A4; config section `[newFoodXp]` (enabled, hungerWeight, saturationWeight, diversityWeight, effectWeight, growthRate 1.003, cap 1000); `resetOnDeath` default pinned false in [CarrotConfigDefaultsMixin.java](../development/solRaspberryPie/src/main/java/com/SaintAlfonzo/solraspberrypie/mixin/CarrotConfigDefaultsMixin.java) | `food-tuning #70` |
| P2 | Message: new `S2CMessage` kind, lang key `solraspberrypie.msg.new_food_xp` = "You got experience from eating a new food", `#80FF20`; queue rule X5 (remove the waiting copy, add one at the back) | `food-tuning #71` |
| P3 | Food Dictionary "Experience" page after the stats page (XP-R7, text in section 3.4), lang keys, hidden when XP-A6 is off; `mod_version` 2.0.0 | `food-tuning #72` |
| P4 | Writeup section 12.17 to built, changelog bullet, the tests of section 3.5 | rows above |

### 3.4 Experience page text (draft, lang keys)

> **Experience**
> The first time you eat a food you gain experience.
> - Filling and saturating foods give more.
> - Foods unlike the rest of your diet give more.
> - Good effects add more, bad effects take some away.
> - Each new food in this book gives a little more than the last.

### 3.5 Tests

- [ ] **RPI-53:** first meal of a new food pays the computed XP (bread at n = 0 gives 6); a second meal of it pays 0.
- [ ] **RPI-54:** growth factor and cap: `/solrp` or Carrot list set to n = 1000 and 1697, steak pays 188 and 1000.
- [ ] **RPI-55:** harmful effects subtract; a food whose total is 0 or less pays nothing and sends no message.
- [ ] **RPI-56:** Carrot clear then re-eat pays again (XP-R6); `resetOnDeath` absent from a fresh `solcarrot-server.toml` defaults false.
- [ ] **RPI-57:** `[newFoodXp] enabled = false` pays nothing.
- [ ] **RPI-58:** message text, color, no amount; three new foods eaten quickly show one line, moved to the back of the queue.
- [ ] **RPI-59:** Experience page sits after the stats page and is hidden when the feature is off.

## 4. Owner rulings

The merged plans' rulings, shortened. Replaced ones are only in section 2.1. Rulings on single Food Tuning rows are in the
rows' `decisions` fields. How the built parts work: [raspberry_pie.md](raspberry_pie.md) section 12,
[food_dictionary.md](food_dictionary.md), [tooltips.md](tooltips.md).

### 4.1 Diet Log and Food Dictionary

`DL1-` from [plan_diet_books.md](old_plans_need_execute/plan_diet_books.md) (2026-11-18 and 2026-11-19), `DL2-` from
[plan_diet_books_r2.md](old_plans_need_execute/plan_diet_books_r2.md) (2026-11-19 and 2026-11-20), `ON-` from
[plan_owner_notes_1119.md](old_plans_need_execute/plan_owner_notes_1119.md) (2026-11-19).

- **DL1-1, DL1-2**: each page type has its own x, y and scale in the client config; Ladder and Milestones sit one line lower.
- **DL1-3**: the book is widened by repeating a strip of its center when drawn; no texture is edited.
- **DL1-4**: gate text "N more unique food(s) to activate diet".
- **DL1-5, DL1-6**: a locked unlock alternates lock and effect icon; a reached one is its effect icon, gray, in a colored frame.
- **DL1-7**: the ladder bar spaces milestones evenly: the last reached and the next 4, or the first 5.
- **DL1-8**: the mouse wheel turns pages.
- **DL1-9, DL1-13**: smaller Change and Drop text, same buttons; hover shows only how many foods age out.
- **DL1-12**: a respec ages out the oldest 5 meals.
- **DL1-14**: effects chosen in slots show only on the effect screen and the inventory widget, not in the Diet Log.
- **DL1-15, ON-7**: Apple Pie's food history pages and the "Newest first" list are gone.
- **DL1-16**: uneaten foods have configurable sorts. The code is in Raspberry Pie.
- **DL1-17**: the eaten pages have one sort button. Foods eaten before the update have no unlock order and sort last.
- **ON-6, ON-11**: a reached unlock is struck through in Milestones (black at or above its diversity, gray below) and left off
  the ladder bar.
- **ON-9**: a meal shows only while its food is in the diet window.
- **DL2-3**: the diversity and gate lines on the first page shrink to fit, one line each.
- **DL2-4**: diversity prints with two decimals, rounded down, label "Diversity:". Each Diet Log open also writes a timing line
  to the log; that log decides further caching.
- **DL2-5**: opening the Liquid Diet Log pauses a single-player game.
- **DL2-6, DL2-7**: meal hover: food total first, only when it differs from this meal, then this meal (struck through if so).
- **DL2-8**: food tooltips have the line "Diversity: 1.40 (contributes 0.85)", between the shanks and the saturation word.
- **DL2-9**: unlocks and their messages wait until the unique-food gate has opened once.
- **DL2-10**: the diversity icon is the eaten food, never a drink, whose value is closest to the window's average; with nothing
  eaten, a food from your list of seeds, moss, rotten flesh, spider eye and dandelion leaf.
- **DL2-14**: the diet window is 32 meals, shown 8 by 4.
- **DL2-15**: pancakes and other foods eaten in the world: skipped.
- **DL2-17, DL2-18**: both sort lists get highest food, saturation and diversity, and custom, which stays hidden until it is set
  up (`food-tuning #15`).
- **DL2-19**: in the inventory effect list, permanent effects (beacon, conduit, gear, diet) sit in a second column to the right;
  alone, they use the first. RP-D9 may change this layout.
- **DL2-20, DL2-21**: tooltip order: name, AppleSkin row, diversity line, saturation word, the rest. Quark's shank row is off.

### 4.2 Food diversity

`FD-` from [plan_food_diversity_1121.md](old_plans_need_execute/plan_food_diversity_1121.md) (2026-11-21). Agent defaults R5, R6,
R9, R14 and D1 to D6 were confirmed on 2026-11-22.

- **FD-R1**: every food's value comes from a generated table; members of a food family share one diet entry.
- **FD-R3**: Create filling recipes also work in the Cooking Pot, with about 1.5x the coating, in whole items.
- **FD-R4**: a can scores 80% of its food and stays its own entry.
- **FD-R5, FD-R10**: peppers count by color group (red, yellow, green; pink, white, orange; black, purple, blue) and by form: 18
  families. Rolls follow the same rule.
- **FD-R6**: all chocolate coverings on one base food are one food; honey, caramel and others are separate. Candies are two
  entries: chocolate-filled and caramel-filled.
- **FD-R7, FD-R13**: baking and cooked crafts get about the Cooking Pot's boost, at most one tier above the food's own.
- **FD-R8**: Apple Pie's own override list is empty; the table sets every food.
- **FD-R9**: non-food inputs count a little (0.1 to 0.25); a dish never scores below its best food ingredient.
- **FD-R11**: golden food is worth at least the average high-tier meal, gilded food at least the average feast.
- **FD-R12**: coated foods and candies are capped at the mid tier.
- **FD-R15**: the best diet reachable by tier: low 20, mid 36.7, high 53.3, golden 60, feasts 72, gilded 84, dragon 100.
- **FD-I5**: brewed, fermented and wine drinks give no diversity and go in the Liquid Diet Log only.
- **FD-I15**: chocolate coins do not count in the diet.
- **FD-D1 to FD-D6**: value curve, golden multipliers, cooked dragon meat at 6.84 before the ceiling scaling, input values, family
  value = its best member, and family meals shown as the family's head food. Numbers are in the source plan and
  [food_diversity_audit.md](food_diversity_audit.md).

### 4.3 Standalone mod and the ladders

`SA-` from [plan_rp_standalone.md](old_plans_need_execute/plan_rp_standalone.md) (2026-11-21, SA-P on 2026-11-22).

- **SA-A1, SA-D6**: Apple Pie and Carrot Edition (both LGPL-2.1, checked at the source) ship unmodified inside the jar; Carrot
  stays optional.
- **SA-A2**: the Liquid Diet Log keeps its copy of Apple Pie's book texture for now.
- **SA-A4, SA-D3**: the standalone ladder is Apple Pie's own, halved to a top of 50, with ten vanilla unlocks and four slots.
- **SA-A5**: the pack has its own ladder, built by `tools/gen_rp_ladder.py`.
- **SA-A6, SA-A7**: table entries of missing mods are skipped. Raspberry Pie does not change Apple Pie's values; the pack does.
- **SA-D4**: Apple Pie's settings file stays in the pack's `defaultconfigs`.
- **SA-D5**: Raspberry Pie owns the names Diet Log and Food Dictionary.
- **SA-D10**: effects are twice as dense at the start of a ladder as at its end. Hearts, toughness and knockback are even.
- **SA-O3, SA-O4**: missing effects keep a reserved place on the ladder. Permanent effects start at 25 and end with Satiated at
  100.
- **SA-P5**: each GitHub release attaches the source of both nested mods.
- **SA-P6**: the four default unlocks that could never be used were replaced.
- **SA-P8**: Harmony comes from the Allay (full ruling in `food-tuning #58`).
- **N2, N4, N10** (wave 1 rebuild, 2026-11-28): the Drop panel shows a lowered Adjustment entry; Raspberry Pie turns Carrot Edition's
  hearts off, with one unreachable milestone.

### 4.4 Wave 2 publish

From [plan_wave2_publish.md](old_plans_need_execute/plan_wave2_publish.md) (2026-11-23). All built; its Common and Compat rows are
Complete.

- **W2-1, W2-5**: Creative Common keeps the pack switches, chat reporting, orphan item tabs, interface features, performance,
  stability, bug fixes, KubeJS helpers and every effect.
- **W2-2**: the wandering trader settings went to Creative Loot.
- **W2-3**: the Fleet-Footed fix and its view setting went to Creative Compat.
- **W2-4**: Create: Gravity's low gravity went to Creative Compat; its per-dimension limit stays in Creative Common.
- **W2-7**: commands on project pages use square brackets: `/solrp reset [players]`.
- **W2-8, W2-9**: moved settings keep the player's values. The 12 composters have Creative Delight ids.

### 4.5 Diet gate

- **GATE-1** (owner, 2026-12-08): the diet turns on at 5 unique foods (`minFoodsToActivate` 5, as in
  `defaultconfigs/`). The 10 in user check CQ-RPI-54 was out of date. Existing worlds keep their own `serverconfig/`
  value ([raspberry_pie.md](raspberry_pie.md), top).

## 5. Constraints

- Raspberry Pie is one jar (`:solRaspberryPie:`) and steps 2 to 6 edit the same files: one code session, in order.
- Step 5 changes the network version, so client and server need the same jar.
- Step 1 is a Creative Common change and goes with that jar's 1.3.1 step.
- The diversity table is generated: `tools/food_diversity.py`, then a Creative Delight build and a restart.
- A release attaches the zips from `python3 tools/rp_libs.py sources DIR`.

## 6. Related rows in other plans

| Row | Raspberry Pie part |
|---|---|
| `publish-readiness #10` | In-game checks on the next Common, Compat and Raspberry Pie jars ([plan_1.3.1.md](plan_1.3.1.md) section 3.2) |
| `generators-and-tests #43`, `#44` | Project page shots ([plan_scratch_testing.md](plan_scratch_testing.md)) |
| `creative-compat-publish #35` | Fleet-Footed view shift (1.3.1) |
| `cans/canning #1` | Can values ([plan_food_farming.md](plan_food_farming.md)) |

## 7. Merged from

Records only, not edited any more: the plans linked in 4.1 to 4.4 (except the owner notes plan, which also holds other
subjects), [plan_rp_2_0.md](old_plans_need_execute/plan_rp_2_0.md), and sections 7 and 8 of [plan_1.3.1.md](plan_1.3.1.md).

## 8. Running changes

- 2026-12-04: plan made from the old Raspberry Pie plans (owner request); rows retargeted here. Nothing built.
- 2026-12-05: scratchpad intake: rows `raspberry-pie-publish #53`, `#54`, unordered.
- 2026-12-08: scratch run r1208fr and ruling GATE-1 (section 9).

## 9. Test findings (r1208fr, 2026-12-08)

Run record: [scratch_run_2026-12-08.md](testing/scratch_run_2026-12-08.md). Stopped by the owner after 9 of 34 drive
steps; resume steps are in its section 8. No client row ran. No product fault was found in a Raspberry Pie row.

| What | State |
|---|---|
| SQ-CF-02, SQ-FO-01, SQ-FO-02, SQ-GLD-17 | PASS. Server tier closed on `food/types-and-tuning #4` and `#11` |
| SQ-GLD-03 (`food/types-and-tuning #26`), SQ-RPI-01, SQ-RPS-01 (`food-tuning #46`) | not reached |
| New server rows in `batches/r1208/server_tail.qb` (SQ-RPI-104 to -111, SQ-FDI-07) | written, not run |
| New client rows in `batches/r1208/client_tail.qb` | written, not run |
| Client ids that already had rows (`perf/runs/r1208fr/backlog/client_ids.txt`) | not run |

Earlier results the planner missed (the row titles name no TODO id), from r1203d and r1204e: SQ-RPI-100, -101, -102
PASS; SQ-RPI-99, -103 LOOK, still to be judged.

Rows the harness cannot check, so they need a hand check or another method:

| Row | Why |
|---|---|
| `raspberry-pie-publish #22`, `#23` | hovers on picker entries and slot icons (CQ-RPI-67) |
| `food/types-and-tuning #2` | the per-can values are written down nowhere a client read can check |
| `food-tuning #50` | a slot can only be filled from the client screen: no server row |
| `food-tuning #55`, `#56` | client only (field of view; names from a client lang script): no server row |

Watch when the client rows run: CQ-RPI-101, -107, -108, CQ-FDI-11 and -12 edit the client config while the game is up;
if their shots show no change, rerun them with `run_captures.py serve --config`.
