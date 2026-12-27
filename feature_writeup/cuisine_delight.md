<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Cuisine Delight and other cooking minigame mods: overlap and integration report

Written 2026-12-16; **closed: install nothing** (D93 a, owner, 2026-12-16, R88 in
[plan_scratchpad_1214.md](plan_scratchpad_1214.md)). TODO row `mod-integration #209`; the wish behind it is
`kitchen #45` (optional minigames at the existing stations, pinned by R54). Main jar: `cuisinedelight-1.0.1.jar` (mod id
`cuisinedelight`, Forge 1.19.2, 2023-09-06), LGPL-2.1 on [GitHub](https://github.com/Minecraft-LightLand/Cuisine-Delight), Modrinth and
CurseForge; the jar itself still says "All rights reserved". No port is needed to load it. Short names: **Cuisine** and, for Hands-On
Delight, **Hands-On**. Test prefix `CUD-`.

Scope rule: integration adds no recipe or mechanic that is not in the mod or defined by a pack rule unless the owner
asks by name; upstream bugs are fixed.

## 0. At a glance

**Answer:** no mod should be installed as it is. Cuisine has a small, good skillet game with 1.19.2 code, but its 18 dishes live
outside the pack's food rules. Hands-On is the closest to the wish (it works at stations we already have and can be
switched off), but it is for 1.20.1 and newer and a port would be very large. Recommended: keep both as references for `kitchen #45`.

| Part | Where | Status |
|---|---|---|
| Cuisine inventory: 1 block, 20 items, 21 recipes, 49 ingredients with cooking times | 1, 3 | read from the jar |
| Other mods compared: 14 | 3.4 | read from their pages; Hands-On also from its jar |
| Overlap: fried rice, pasta, skillet | 2 | 6 rows |
| Conflicts with pack systems: food values, cans, flavors, comfort | 2 | 4 |
| Fold-in steps, only if Cuisine is installed | 4 | 9 steps |
| Decision | 5 | D93 answered: a, no new mod; the `kitchen #45` design starts from Cuisine's skillet rules when unpinned |
| Tests | 8 | CUD-01 to CUD-06 drafted |

- Dependencies: Farmer's Delight 1.2.3 or newer and L2 Library 1.9.4 or newer. The pack has both (L2 Library 1.9.7 inside Fruits
  Delight), so it should load; not run.
- Pack references: none.

## 1. Overview

The player puts ingredients into a hot Cuisine Skillet one after the other. Each ingredient has its own shortest and longest
cooking time and burns unless it is stirred with a spatula. A plate takes the dish out with a score from 0 to 100 %. What went in
decides which of the 18 dishes it is.

| Field | Value |
|---|---|
| Items | Cuisine Skillet (block), Plate, Spatula, 18 dishes |
| Recipes | 21: 18 dish rules (`cuisinedelight:plate_cuisine`), skillet (Farmer's Delight skillet and a brick), 16 plates from planks and 1 spatula from an iron ingot on the stonecutter |
| Ingredient data | 49 entries: Twilight Forest 16, vanilla 16, Farmer's Delight 9, End's Delight 8 |
| Effects, entities, worldgen, trades | none; a good dish gives Farmer's Delight's Nourishment |
| Loot, tags | 1 block table, 1 item tag (utensils) |
| Advancements | 21 recipe unlocks (the pack drops all) |
| Tooltips | cooking times on every ingredient it knows |
| Config | base servings 4, base nutrition 0.1, variety bonus 0.2, perfection bonus 0.5, 9 ingredients at most, Nourishment time |
| Code | 46 classes, about 3,000 lines |
| Newer versions | 1.1.20 (1.20.1) and 1.2.11 (1.21.1) add a JEI page, 4 dishes and ingredients that change when cooked |

## 2. Overlap

| Thing | Overlaps with | Problem | Proposal |
|---|---|---|---|
| Fried Rice | `farmersdelight:fried_rice` *overlaps w/ Farmer's Delight*; also Pineapple Fried Rice (Fruits Delight) and Shrimp-Fried Rice (Alex's Mobs) | same name, two items | merge or leave out |
| 5 other fried rices | same family | near copies | leave out |
| Fried, meat, mixed, seafood and vegetable pasta | about 20 pasta dishes of Farmer's, Quark, More, Alex's and Rustic Delight, Brewin' | generic versions of dishes we have by name | leave out |
| Cuisine Skillet | `farmersdelight:skillet` *overlaps w/ Farmer's Delight* | a second skillet that does other things | one skillet with both uses |
| Plate, Spatula | nothing | none | only with D93 c |
| 4 platters, 3 mixed dishes, Suspicious Mix | nothing by name | no flavor of their own | leave out |

| Pack system | Conflict |
|---|---|
| Food values and cans | nutrition is stored in each dish and eaten in servings, so food types, value rules, cans and the Food Dictionary do not see it |
| Flavors and seasonings ([seasonings.md](seasonings.md)) | a dish does not carry the flavor of what is in it |
| Comfort and Nourishment ([comfort_nourishment.md](comfort_nourishment.md)) | it gives Nourishment by its own rule (5 s for each food type at a full score) |
| Pack ingredients | only vanilla, Farmer's and End's Delight foods work; every other food needs an entry |

## 3. New content

### 3.1 The skillet game

- Heat: a stove or any Farmer's Delight heat source below, or Fire Aspect when held. Efficiency adds more of an item at once.
- Score: raw or burnt ingredients lower it by their own penalty; under 60 % the dish cannot be eaten.
- Bonus: 20 % for each extra food type, up to 50 % for a perfect dish.
- It is a game of timing for one player, and it makes one batch of servings. It is not optional: the dishes have no other recipe.

### 3.2 Upstream limits in 1.0.1

No JEI page, so nothing shows which ingredients make which dish.

### 3.3 Hands-On Delight

[Modrinth](https://modrinth.com/mod/handson-delight), [GitHub](https://github.com/Pocky-l/handson-delight), MIT, 1.9.0 (2026-12-12), Minecraft 1.20.1 to 26.3.

- The Farmer's Delight cooking pot, cutting board and skillet are used in the world instead of in a menu: items are put in
  by hand, the pot is stirred, sandwiches are built on the board. Stirring well gives up to 3 stars, which add servings.
- Recipes, items and dishes stay the same. Hoppers and autocrafters keep working. Each station can be switched off.
- It supports stations of addons the pack has: Barbeque's, End's, Miner's, Nether's and Vintage Delight, Brewin' and Chewin', Farmer's Respite,
  Hearth and Harvest, Cooking for Blockheads.
- Port: about 42,700 lines and its library Diegesis (MIT) about 74,300, both written for the 1.20 drawing code, and it
  expects Farmer's Delight 1.3.1 (the pack has 1.2.4).

### 3.4 Others

| Mod | Minecraft | License | What it has |
|---|---|---|---|
| Hands-On Let's Do, Vanilla, Furniture, Fishing | 1.20.1 and newer | MIT | the same idea for other stations |
| No GUI FD | **1.19.2** | MIT | cooking pot without a menu; no game |
| Kaleidoscope Cookery | 1.20.1, 1.21.1 | code BSD-3, art CC BY-NC-SA 4.0 | its own wok, pot and dishes, cooked in the world |
| Kaleidoscope: Interactive Kitchen | 1.20.1 | not read | addon to the above; CurseForge only |
| Definitive Cooking | 1.20.1 and newer | not read | flipping food at the right time; CurseForge only |
| Gensokyo Delight: Youkai's Feasts | 1.20.1 and newer | LGPL-2.1 | sushi built step by step, pots |
| Realistic Dining, Cinematic Cookery | 1.20.1 and newer | MIT | eating from the table; cooking animations |
| Quality Food | 1.18.2 to 26.1.2, also **1.19.2** | MIT | quality levels on food, no game; an example for a "home-cooked" mark |
| Chef's Workbench, CuisineCraft, Campfire Creations | **1.19.2** | All Rights Reserved | stations and knife cuts; no game seen |

## 4. Fold-in, in build order

Only for D93 c (install Cuisine). For D93 a nothing is folded in; b needs its own plan.

1. `/dumpall` with the jar in (current name dump: 2026-10-20), `mod_sides.md` row (both sides).
2. `item_dict.js` keys for the 20 items; the stonecutter recipes through `NCH`.
3. Ingredient entries for the pack's foods, made by a generator from `food_types.json` (Creative Delight).
4. Food values: a bridge so that [food.md](food.md) rules, food types and the Food Dictionary read the stored values; cans ([cans.md](cans.md)) refuse the dishes.
5. Merge Fried Rice ([item_merges.md](item_merges.md)); decide on the pasta family (`tools/food_families.py --check`).
6. Comfort and Nourishment by the pack's rule instead of its own.
7. Flavors: the dish takes the flavors of its ingredients.
8. JEI page (missing in 1.0.1), tooltips by [tooltips.md](tooltips.md), stack sizes ([stack_sizes.md](stack_sizes.md)).
9. Changelog bullet.

None (no such content): mob loot, potions, crops, seasons, worldgen, trades, structures.
Order: 1 before 2 to 8; 4 before 6 and 7. All code and scripts go to Creative Delight.

## 5. Decisions for the owner

Options and answer: [plan_scratchpad_1214_decisions.md](plan_scratchpad_1214_decisions.md).

| # | Question | Recommendation | Default if not answered |
|---|---|---|---|
| D93 | What `kitchen #45` starts from | no new mod; Cuisine's skillet rules as the base | nothing installed, `kitchen #45` stays pinned |

## 6. File map (planned)

None: D93 a installs nothing. A skillet game would live in Creative Delight, with Cuisine's LGPL-2.1 notice on any code taken from it.

## 7. Offline checks (once built)

A headless test of the score: raw, in time, burnt, not stirred, 1 to 9 ingredients.

## 8. In-game test suite (drafted)

For D93 c; with D93 a the design of `kitchen #45` writes its own.

- [ ] **CUD-01 Loads:** start server and client with the jar -> no errors that name `cuisinedelight`.
- [ ] **CUD-02 Cook:** Cuisine Skillet on a lit stove, add 2 ingredients, stir, use a plate -> a dish with a score in its tooltip.
- [ ] **CUD-03 Burn:** the same without stirring -> a lower score; under 60 % the dish cannot be eaten.
- [ ] **CUD-04 Pack food:** use a Fruits Delight fruit -> it is accepted.
- [ ] **CUD-05 Values:** look the dish up in the Food Dictionary and put it in a can -> values match the tooltip; the can refuses it.
- [ ] **CUD-06 Old skillet:** cook on the Farmer's Delight skillet -> unchanged.

## 9. History

- 2026-12-26: D93 answered (R88): install nothing; status lines corrected.
- 2026-12-16: investigation written, nothing built (`mod-integration #209`).
