<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Brief: plan 1.3.1, Raspberry Pie work (investigation and execution plan)

> The rows are in [plan_raspberry_pie.md](../plan_raspberry_pie.md) since 2026-12-04. Section 3 below is the background of its
> open decisions RP-D1 to RP-D9; answers go in the decisions doc, not here.

Written 2026-12-01 by an investigation agent (session role `plan`, read-only on code). Scope:
[plan_1.3.1.md](../plan_1.3.1.md) section 2 rows E5 to E17 (`raspberry-pie-publish #40` to `#52`) with prompts P1 to P5
(section 3.3c), section 8 (Raspberry Pie 2.0.0, `food-tuning #70` to `#72`) and section 9 decisions RP-1 to RP-5.
Writeup: [raspberry_pie.md](../raspberry_pie.md). Row text is not copied here: `python3 tools/todo.py show "<id>"`.

Code root: `development/solRaspberryPie/src/main/java/com/SaintAlfonzo/solraspberrypie/` (paths below are relative to
it). Gradle project `:solRaspberryPie:` (`./gradlew :solRaspberryPie:build --offline`, then `:solRaspberryPie:installToMods`;
jar `solRaspberryPie-<mod_version>.jar`, `gradle.properties` `mod_version=1.0.0`). One item (E17) may belong to
`:creativeCommon:` (see below).

## 0. Findings that change the plan

1. **Test ids collide.** Section 8.5 plans SQ-RPI-09 to -13, CQ-RPI-94 and CQ-RPI-98; SQ-RPI-09 is already used
   (raspberry_pie.md 12.5, 2026-11-17) and CQ-RPI-94 is the Fleet-Footed view shift check (plan_wave1_rebuild). The
   scratch queue was removed 2026-12-01, so new tests are writeup tests: `RPI-` continues from RPI-39 (highest writeup
   id in raspberry_pie.md 14). This brief assigns RPI-40 to RPI-59; rows `food-tuning #70` to `#72` need their
   `tests` field reset (commands at the end).
2. **E12 (`#47`) needs no texture.** `assets/solraspberrypie/models/item/diet_adjustment.json` already points at a
   vanilla sprite by reference (`layer0: minecraft:item/paper`); bread is `minecraft:item/bread`. No file is copied or
   altered, so no `sources.csv` row. P4 reduces to a confirmation; class clear.
3. **E16 (`#51`) premise.** In the pack, creative players open the survival `InventoryScreen` (Creative Common
   `CreativeMenuDisableMixin`, `[creative_menu] disabled = true` in `config/creativecommon-common.toml`), the same
   screen where `InventoryWidget` draws. The missing-effects symptom only follows from code in standalone use (vanilla
   `CreativeModeInventoryScreen`: `ClientSetup` hooks `InventoryScreen` only, while `EffectRenderingInventoryScreenMixin`
   still hides diet effects from the list, so nothing shows). The pack case needs a look first.
4. **E17 (`#52`) premise.** The HUD's two rows are vanilla's split (beneficial row, harmful row), not permanent and
   temporary. The inventory effect list's split is Creative Common's `mixin/EffectColumnsMixin.java` (two side-by-side
   wide columns, timed then permanent, `CC_COLUMN = 120`). A rows layout there is a Creative Common change, not
   Raspberry Pie's.
5. **E8 (`#43`) state today.** The pack client config already docks the widget left of the inventory
   (`config/solraspberrypie-client.toml` and its `configs_edited/root_config/` copy: `[widget] x = -24, y = -28`); the jar
   default is `x = 178` (right side, over the vanilla effect list). Lock state is persisted by Shift+T
   (`RpKeys.LOCK`, `InventoryWidget.toggleLock`), and nothing re-locks on close.
6. **RP 2.0 hook.** Carrot's `FoodList` has no player field. Every caller (Carrot `FoodTracker.onFoodEaten`,
   Creative Delight `PlacedFoodSol$CarrotBridge.record`, lunchboxes) goes through `FoodList.get(player).addFood(item)`,
   whose boolean result is true only for a new food that `shouldCount` (Carrot 1.14.0 bytecode). Plan: stamp the owner
   on the instance at `FoodList.get` RETURN (a `@Unique` field in `mixin/CarrotFoodListMixin.java`), pay at `addFood`
   RETURN when true and the owner is a `ServerPlayer`. `n` = `getEatenFoodCount()` captured at HEAD (A2).
   `resetOnDeath` in `SOLCarrotConfig$Server.<init>` is the first `define(String, boolean)` call (`iconst_0`, already
   false); pin it with a `@ModifyArg` ordinal 0 in `mixin/CarrotConfigDefaultsMixin.java` (R6).
7. **RP-2 and RP-3 need no rows.** Both were built and closed in `raspberry-pie-publish #10` (Complete, closed
   2026-11-26: SQ-RPS-11, SQ-RPS-13 PASS, CQ-RPS-12 PASS; raspberry_pie.md 12.15). Strike them from section 9.

## 1. Rows

Tiers: S server, C client. "Bullet" = a player changelog bullet is due at plan finish, family **Diet Bonuses**
(`kubejs/assets/creativecommon/changelog/unreleased.md` line 109). Raspberry Pie itself is still a `New:` bullet in
`unreleased.md` (line 111); if 1.3.0 ships before this work, these become `Changed:` bullets in the next file, else the
release review folds them into the existing New bullets.

| Row | Now (file:line) | Cause or premise | Fix | Tests | Bullet | Class |
|---|---|---|---|---|---|---|
| E5 `raspberry-pie-publish #40` | `client/DietLogPages.java:409-418` (`ProgressPage`): rungs on one point stack straight up, `iy = barY - 3 - ICON - n * (ICON + 2)`, ICON 9; BAR_DY 72 leaves room for 3 | 4+ icons run into the "max" line | Two passes: count rungs per point, then place per D1 (grid of 2 columns, up to 3 high, centered on the point); the `Hover` children use the same spots | RPI-40 (C) | yes | open (D1) |
| E6 `raspberry-pie-publish #41` | `resources/solraspberrypie/default_ladder.json` (jar default, standalone only; the pack uses `defaultconfigs/solraspberrypie/ladder.json`): Speed I flat 1, Haste I flat 3.5, Strength I flat 5, Regeneration unlock 5; Jump Boost unlock 8.8, Luck 12.8, Night Vision 17.1, Water Breathing 21.5 | owner wants the first group later, the second earlier | Edit thresholds per D2. `LadderLoader` replaces unedited world copies by hash (`ladder.json.seeded`), edited ones keep a warning. Overlap: `raspberry-pie-publish #34` (pack ladder redesign, owner list lost) stays separate | RPI-41 (S, C); `tools/test_rp_ladder.sh` | yes | open (D2) |
| E7 `raspberry-pie-publish #42` | `logic/SlotActions.java:157-180` `Sim.lostLines`: flat rungs and slot effects listed by name only | no source shown | Server builds the source into each line: FLAT -> "(permanent)", slot effect -> "(slot N)", the slot being changed or dropped (`Sim.slot`) -> "(this slot)"; slot index from `sBefore`'s slots (the `slotEffects` map loses it). New lang keys. Text only, no packet change | RPI-42 (C) | yes | clear |
| E8 `raspberry-pie-publish #43` | `client/InventoryWidget.java` (`rect`, `toggleLock`), `client/RpKeys.java`, `RpConfig.java:124-130` | see finding 5 | Per D3 (recommended): jar default `x = -24` like the pack; unlocking by Shift+T is session-only: a `ScreenEvent.Closing` (or `Opening` of a non-inventory screen) on `InventoryScreen` re-locks and saves | RPI-43 (C) | yes | open (D3) |
| E9 `raspberry-pie-publish #44` | `SlotActions.java:161-167`: one line per HEALTH and ATTRIBUTE rung | no total | Sum HEALTH amounts into one hearts line (`hearts(sum)`) and ATTRIBUTE amounts per attribute (`attribute(id, sum)`) before adding lines; same for change and drop previews | RPI-44 (C) | yes | clear |
| E10 `raspberry-pie-publish #45` | `client/EffectScreen.java:432-435` `drawConfirm`: lines drawn while `y < top + height0 - 30`, the rest dropped | overflow hidden | Column layout: column width `(panelW - 16) / 3`, text cut with `font.plainSubstrByWidth`, wrap to column 2 and 3 at the bottom limit; a full hover tooltip on a cut line | RPI-45 (C) | yes | clear |
| E11 `raspberry-pie-publish #46` | `EffectScreen.java:368-374` (picker), `:313-319` (slots), `:255-260` (flat), `InventoryWidget.tooltip`: name, tagline (`Ladder.tagline`), cost | premise: taglines already show (CQ-RPI-67, `#22`, `#23` Testing). The note may come from the published jar or mean the long effect description | Look first (which jar the owner ran: `python3 tools/jarstamp.py`). Then per D6 (recommended): add the effect's description line (`effect.<ns>.<path>.description`, the JEED key, when `I18n.exists`) under the tagline in all four tooltips | RPI-46 (C), CQ-RPI-67 | yes | premise (D6) |
| E12 `raspberry-pie-publish #47` | `resources/assets/solraspberrypie/models/item/diet_adjustment.json` `layer0: minecraft:item/paper` | finding 2 | `layer0: minecraft:item/bread` | RPI-47 (C) | yes | clear (D4 confirm) |
| E13 `raspberry-pie-publish #48` | `mixin/client/CarrotBookScreenMixin.java:66-77` sort button only on eaten pages (`solrp$eatenFrom/To`); uneaten order is client config `uneatenSort` only (`client/FoodDictionarySort.java:35-49`, applied in `mixin/client/CarrotFoodDataMixin.java:37`) | no in-book control on uneaten pages | Track `uneaten_foods` page range the same way; second button state cycles `uneatenSort` (D7), saves, re-inits the book on the same page; icons per mode (reuse `solrp$icon` items, new ones for MOD_NAME, NAME, EASIEST, HARDEST) | RPI-48 (C) | yes | clear (D7 default) |
| E14 `raspberry-pie-publish #49` | `command/RpCommands.java:64,103-126`, `compat/CarrotReset.java` (`clearFood`, sync, hearts); `CarrotFoodListMixin.solrp$clearOrder` clears the unlock order | test only | No code | RPI-49 (C): `/solrp reset <player> carrot` -> Food Dictionary shows 0 eaten, eaten sort NEWEST_UNLOCK list empty, Diet Log and ladder untouched; re-eating relists | no | clear |
| E15 `raspberry-pie-publish #50` | `client/LiquidDietLogScreen.java:52-74`: flat fills (`0xFF4A6A8A` border, `0xFFF2EAD3` inside), 10x8 grid, no overview | new page and inside texture | Page 0 = overview (D5 content), drinks from page 1; inside drawn from the texture the owner names (D5) | RPI-50 (C) | yes | open (D5, texture) |
| E16 `raspberry-pie-publish #51` | `client/ClientSetup.java:30-40` hooks `InventoryScreen` only; `client/EffectFilter.java:43-54` hides diet effects whenever the widget is on | finding 3 | Look in the pack first (`/gamemode creative`, eat to an active slot, E). Standalone fix per D8 (recommended): draw and drive the widget on `CreativeModeInventoryScreen` too (inventory tab only), else `EffectFilter.inventory` returns all effects on that screen | RPI-51 (C) | yes | premise (D8) |
| E17 `raspberry-pie-publish #52` | Creative Common `mixin/EffectColumnsMixin.java` (two columns); RP only filters (`EffectFilter.inventory`) and registers the permanent source (`EffectFilter.registerPermanentSource`) | finding 4 | Per D9: Creative Common work (`:creativeCommon:` build, install, restart); row family stays, or move with `todo.py move` | RPI-52 (C), or a Common test id | yes | premise (D9) |
| `food-tuning #70` | `mixin/CarrotFoodListMixin.java:40-45` sees the new-food moment, no player; `mixin/CarrotConfigDefaultsMixin.java` | finding 6 | New `logic/NewFoodXp.java`: A1 food XP (hunger, saturation points = nutrition x modifier x 2, diversity value via `logic/Diversity`, effect term from `FoodProperties.getEffects` with beneficial/harmful sign), x `growthRate^n`, cap, round, 0 pays nothing (A3), `ServerPlayer.giveExperiencePoints` (A4). `RpConfig` server `[newFoodXp]` (enabled, 4 weights, growthRate 1.003, cap 1000). Owner stamp per finding 6. `resetOnDeath` pin | RPI-53 to RPI-57 (S); headless javac harness for the formula (plan 8.2 example table) | yes (one bullet for 2.0.0) | clear |
| `food-tuning #71` | `net/S2CMessage.java:20` kinds GAINED, LOST, LINE, AMOUNT, CLEAR; `client/MessageQueue.java:31-43` merges AMOUNT only | new kind | Append kind `NEW_FOOD_XP` (enum read by ordinal, so at the end); queue: remove a waiting copy, add at the back (X5); color `#80FF20`; lang `solraspberrypie.msg.new_food_xp`. `net/RpNetwork.java:16` VERSION 6 -> 7 (also covers the A6 flag in `S2CState`) | RPI-58 (C) | with #70 | clear |
| `food-tuning #72` | `CarrotBookScreenMixin` (shared with E13) | new page | "Experience" page after Carrot's stats page (text plan 8.4), hidden when `S2CState` says off; `mod_version=2.0.0` | RPI-59 (C) | with #70 | clear |

New tests (to write into raspberry_pie.md 14 at plan finish, UI ones also in `testing/user_checks.md` under
"Raspberry Pie Publish"): RPI-40 ladder grid, RPI-41 vanilla order, RPI-42 drop sources, RPI-43 dock and re-lock,
RPI-44 sums, RPI-45 wrap, RPI-46 picker descriptions, RPI-47 bread icon, RPI-48 uneaten sort button, RPI-49 Carrot clear,
RPI-50 liquid overview, RPI-51 creative, RPI-52 inventory rows, RPI-53 first meal pays and repeat pays 0 (bread at n = 0
gives 6), RPI-54 growth and cap (steak 188 at n = 1000, 1000 at n = 1697), RPI-55 harmful subtract and zero sends
nothing, RPI-56 clear then re-eat pays again and fresh `solcarrot-server.toml` has `resetOnDeath = false`, RPI-57 switch
off, RPI-58 message text, color, merge to back, RPI-59 Experience page and hidden when off.

## 2. Ordered build steps

All Raspberry Pie steps are one jar: one code session (`impl`), in this order, one build and install at the end of each
step. Shared files force the order: `lang/en_us.json` (every step), `logic/SlotActions.java` (S2), `client/EffectScreen.java`
(S2, S3), `client/InventoryWidget.java` and `RpConfig.java` (S3, S4), `mixin/client/CarrotBookScreenMixin.java` (S3 E13,
then S4 #72), `net/RpNetwork.java` VERSION (S4 only; client and server jars must match after it).

| Step | Jar | Rows | Gate |
|---|---|---|---|
| S1 | Raspberry Pie | E12 `#47`, E6 `#41` | D2 numbers, D4 confirm |
| S2 | Raspberry Pie | E7 `#42`, E9 `#44`, E10 `#45` (confirm panel) | none |
| S3 | Raspberry Pie | E5 `#40`, E13 `#48`, E8 `#43`, E16 `#51`, E11 `#46` | D1, D3, D7, D8 look, D6 look |
| S4 | Raspberry Pie 2.0.0 | `food-tuning #70` -> `#71` -> `#72` | none (rulings R1-R8, A1-A7 done) |
| S5 | Raspberry Pie | E15 `#50` | D5 (owner names texture source and palette) |
| S6 | Creative Common | E17 `#52` | D9; separate code session, `:creativeCommon:` rebuild, install, restart |
| S7 | docs (doc-pass) | writeup 12.17 to built and a new 12.18, tests RPI-40 to -59, user checks, one Diet Bonuses bullet per finished group, `changelog_lint.py` | after S4 (milestone) and plan finish |

E14 `#49` is a test only: run RPI-49 with any step's install.

## 3. Decisions (recommended option first)

**D1 (P1, E5) ladder point with 4+ icons.** Recommended: 4 = 2x2, 5 and 6 = 2x3 filled bottom row first (5 leaves the
top-right cell empty), 7+ = 2x3 with the sixth cell a "+N" mark whose hover lists the rest (a third column would touch
the neighbor point). Alternatives: 7+ adds a third column; 5 = 2x2 plus one centered above.

```
 recommended          5 icons              7+ icons             alt: 5 = 2x2 + 1
 . .   . .            [ ] .                [e][+2]                [e]
 [c][d]               [c][d]               [c][d]               [c][d]
 [a][b]               [a][b]               [a][b]               [a][b]
 ==|====              ==|====              ==|====              ==|====
```

**D2 (P2, E6) new thresholds.** Recommended, a pairwise swap that keeps every level II after its level I and the
Regeneration unlock before its flat rung: Jump Boost I unlock 1 (was 8.8), Luck I unlock 3.5 (12.8), Night Vision
unlock 5 (17.1), Water Breathing unlock 5 (21.5); Speed I flat 8.8 (1), Haste I flat 12.8 (3.5), Strength I flat 17.1
(5), Regeneration unlock 10 (5), Regeneration flat 21.5 (10). Alternatives: owner gives a level per effect; fold into
the ladder redesign `raspberry-pie-publish #34`.

**D3 (P3, E8) widget docking.** Recommended: the note is the wanted behavior: docked left (jar default `x = -24`,
matching the pack), Shift+T unlock lasts until the inventory closes, then it re-locks. Alternative: it is a bug report
and the widget should stay where dragged and stay unlocked (no code; only the jar default changes).

**D4 (P4, E12) bread icon.** Recommended: the vanilla bread sprite by model reference (no file, no sources row).
Alternative: another bread the owner names (a copied file then needs a `sources.csv` row).

**D5 (P5, E15) Liquid Diet Log.** Owner names the inside texture's source (and palette, if a palette swap): candidates
the owner may pick from or replace: Apple Pie's book background (a hard dependency, usable by reference), Carrot's
Food Dictionary background (optional mod, not available standalone), or owner art. No default. Page content,
recommended: "Drinks tasted: N of M" (M = items in `#solraspberrypie:drinks`), the last drink, counts per drink type;
alternative: the count only.

**D6 (E11) which hover tip.** Recommended: look first; if taglines show, add the effect description line in the picker,
slots, permanent icons and widget. Alternatives: the tagline only (close as already built by `#23`); the description
only in the picker.

**D7 (E13) uneaten sorts in the cycle.** Recommended: every uneaten mode (mod and name, name, easiest, hardest, highest
food, saturation, diversity, custom when configured), saved to `uneatenSort`. Alternative: only the eaten tab's food,
saturation, diversity and custom modes plus the configured default.

**D8 (E16) creative.** Recommended: look in the pack first; for standalone, the widget also on the creative inventory
tab. Alternative: in creative, diet effects show in the vanilla list (filter off, no widget).

**D9 (E17) inventory effect rows.** Recommended: Creative Common's list as two rows of compact icons right of the
inventory, permanent row on top, timed below, 20 px apart, hover for name and time. Alternatives: keep two columns and
tighten spacing; the request is about Raspberry Pie's own widget (permanent gold cells, then slot cells) in two rows.

```
 recommended (rows)               current (columns)
 +---------+ [P][P][P]            +---------+ [timed  0:30][perm  **:**]
 |inventory| [T][T][T][T]         |inventory| [timed  1:00][perm  **:**]
 +---------+                      +---------+
```

**Section 9.** RP-1 (`food-tuning #58`, mob for Harmony): open; design doc `harmony_allay_design.md` recommends the
allay; nothing to build until the owner picks. RP-2, RP-3: closed by `raspberry-pie-publish #10` (finding 7), no rows.
RP-4 (`food-tuning #15`): sequencing only, waits on the JEI food family order. RP-5 (`tooling/scratch-1115-follow-ups
#24`, Testing since 2026-11-17): recommended keep the row and close it by its tests; no merged UI list.

## 4. Proposed row edits

Logged by the coordinating agent (`todo.py` writes are serial). Listed in the hand-over, not repeated here.
