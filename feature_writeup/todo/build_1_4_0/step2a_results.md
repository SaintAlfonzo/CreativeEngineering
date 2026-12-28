<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 2a results: structure rates, single-leaf crafts kept, driftwood washing

Built 2026-12-27 by the step 2a agent of [plan_1.4.0_build.md](../../plan_1.4.0_build.md). Rulings: B6 to B11, B13, B78, B80.

## 1. Structure rates before and after

Estimates of `tools/gen_structure_groups.py` in N: one structure per N x N chunks of a biome it fits (a smaller N is more
common). `structure_group_estimates.md` holds the full list. Not measured in a world.

| Ruling | Structure | Before | After | Change made |
|---|---|---|---|---|
| B6 | Ballista, battering ram, reinforced battering ram, catapult, siege tower, trebuchet (each) | 165 | 245 | frequency 1.0 -> 0.5 |
| B6 | Pillager tower siege | 88 | 131 | share 0.35 -> 0.175 |
| B6 | Pillager great tower siege | 276 | 410 | share 0.30 -> 0.15 |
| B6 | Pillager stronghold siege | 105 | 157 | share 0.40 -> 0.20 |
| B6 | Pillager camp siege | 138 | 205 | share 0.20 -> 0.10 |
| B6 | Village siege ring, village siege camp (each) | 294 | 415 | share 0.04 -> 0.02 |
| B7 | Shipwreck | 20 | 31 | frequency 1.0 -> 0.4 |
| B7 | Beached shipwreck | 12 | 19 | frequency 0.4444 -> 0.1778 |
| B7 | Shipwreck debris, shipwreck graveyard | 35, 53 | 55, 84 | follow the shipwreck |
| B7 | Jungle temple (YUNG's) | 19 | 45 | own group, 32/20 |
| B7 | Jungle pyramid (vanilla) | 58 | 135 | same group |
| B7 | Jungle temple ruins | 31 | 72 | same group |
| B7 | Watchtower (Fresh) | 80 | 67 | weight 160 -> 245 |
| B9 | AE2 meteorite | 125 | 600 | frequency 0.985 -> 0.04 |
| B9 | Sky island (the structure) | 218 | 401 | frequency 0.985 -> 0.293 |
| B9 | Big balloon, sky temple | 125 | 126 | now off the peak biomes |
| B10 | Driftwood flotilla | 32 | 24 | spacing 32 -> 24 |
| B11 | Old refinery | 14 | 20 | frequency 0.1166 -> 0.0583 |

B8 moves no rate: landmarks now rank above the hostile structures beside them.

Side effects, all small:

- B6 (`pillager_settlements` and `vehicles` keep 8 chunks from settlements instead of 4): pillager outposts 66 -> 70, Take a
  Pillage camps 78 -> 82, bastille 124 -> 131, trader camps 78 -> 81, pillager caravan 269 -> 282, witch cart caravan
  158 -> 166, loot carriage 159 -> 167, witch wagon 86 -> 91.
- B7 (heavier watchtower): the other members of the `remote` group lose 1 to 10 %, most of all the fisher campsite
  (168 -> 178), the fish shop (65 -> 69) and the beach farm (371 -> 392).

The floating islands of the nine older sky features are not in this table: thinning them is the Worldgen jar's step.

## 2. Cave carrots (B80)

The 5.2 % was measured on open moss of lush caves only (60 tries a chunk); stone floors of other caves were at 1.1 % already.
Only the lush rule changes: 60 -> 6 tries, estimated at about 1.1 % of the moss (20 tries gave 3.0 %, 60 gave 5.2 %). Needs
the Creative Worldgen jar and one count.

## 3. Single-leaf and single-grass crafts (B13)

Widened: duck nest and goose nest (grass or fern, tall grass or large fern), Yuushya Sprouting Dirt (any leaves),
Botania Redstone Root (any of the four grasses). Most other leaf recipes already took `#minecraft:leaves`.

Kept on one plant, because the result is that plant's own form or color:

- Quark hedges (16) and Every Compat hedges (17); river hedge
- Immersive Weathering leaf piles (35), flowering azalea leaves, frosty grass
- Architect's Palette acacia totem wing
- Botania leaf duplication, fern to dead bush, grass to fern, grass seeds, drum of the canopy
- Create milling of grass and fern; Biomancy digesting of the four grasses
- Redeco grass, fern and dripleaf terrariums
- Twigs bamboo thatch and azalea flowers from flowering azalea leaves
- Neapolitan mint; Farmer's Respite tea leaves and sacks, azalea tea, lavender tea, dandelion juice and tea
- Cherry blossom foods (cheesecake, cookie, coffee, pancakes, roll: pink blossom or cherry leaves)

Left to the food step: the Hostile Delight salad with two ferns (greens tag, `dishes/meals #15`).

## 4. Driftwood washing (B78)

76 forms, 1188 items: one item tag (`creativeengineering:washes_to_driftwood/<form>`) and one washing recipe per form, checked
against the item dump of the live pack. No item is in two forms, no driftwood item is an input, and no existing washing
recipe takes a wooden item.

- Not washed: storage drawers (contents), beehives (bees), Lightman's Currency traders and shelves, Redeco and Storage Delight
  furniture (no driftwood version of their mod). A washed item loses its own name or other item data.
- Recipes added for members without one: Handcrafted board (Create saw, 4 at 10 %, as for the other woods), Handcrafted cupboard,
  beehive (Architect's Palette driftwood boards and honeycomb, since the planks pattern is the vanilla beehive's), and the
  Upgrade Aquatic boards and Every Compat posts, 1 to 1 from their twin and back.
- Still without a recipe: the four Lightman's Currency items (switched off, B92 takes them out).
