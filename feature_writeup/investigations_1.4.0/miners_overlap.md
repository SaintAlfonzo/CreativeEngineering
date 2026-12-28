<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Miner's Delight overlap review (2026-12-27)

**Type:** investigation report for `largecontent/mod-additions #7` (check `MND-40` of
[miners_delight.md](../miners_delight.md)), ruling B40 of
[plan_1.4.0_investigations.md](../plan_1.4.0_investigations.md). Nothing in the pack was changed.

Every item with its values, source, counterpart and recommendation: [miners_overlap.csv](miners_overlap.csv) (50 rows).
Values are hunger / saturation points. Cave carrot rates are ruled already and left out.

## Findings

- **The count in the row is old.** The port now registers 50 items, not 69
  ([MDItems.java](../../development/creativeDelight/members/miners/src/main/java/com/sammy/minersdelight/registry/MDItems.java)):
  the Copper Cup and its 18 filled cups left on 2026-11-02 (`dishes/meals #53`). Three of the 50 (the tentacle items)
  are already removed and hidden. The 10 blocks are unchanged; there are 6 potions, not 4.
- **Most of the mod does not overlap.** The bat foods, insect foods, spider foods, Squid Sandwich and Baked Cave Carrot
  have no counterpart.
- **Four overlaps are left to decide:** Moss, the patty cut, Takoyaki and Glow Ink Pasta. The last two are in
  [ocean_merges_left.md](ocean_merges_left.md), choices 1 and 2.

### Overlaps that need a change

| Item | Values and source | Counterpart | Recommendation |
|---|---|---|---|
| Moss | 1 / 0.1; a moss block cut with shears on the cutting board gives 4 (`miners_delight:cutting/moss`); no recipe uses it | Moss Clump (Immersive Weathering) 1 / 0.4; a moss block gives 4 by hand; 20 recipes use it | merge into `immersive_weathering:moss_clump` |
| Vegan Patty | 3 / 0.9; knife on a baked cave carrot gives 2 | Cooked Veggie Patty 6 / 9.6; the pack added the same cut, also 2 | one cut only |
| Takoyaki | 12 / 13.2, Comfort 240 s | Oceanic Delight's Takoyaki 9 / 9 | merge, Miner's stays |
| Glow Ink Pasta | 14 / 30.8, Glowing 60 s, Comfort 240 s | Hostile Delight's Glowing Ink Pasta 9 / 16.2 | keep both, rename Hostile's |

**The patty cut.** Two cutting recipes take exactly the same input and tool: `miners_delight:cutting/vegan_patty` and
`creativedelight:farmersdelightcutting/cooked_veggie_patty_from_baked_cave_carrot`
([veggiesdelight/recipes.js](../../kubejs/data/creativedelight/kubejs/veggiesdelight/recipes.js), line 114). A cutting
board can only do one of them, so one patty cannot be made that way. The pack's cut is also generous: one Baked Cave
Carrot (5 / 4.5) becomes two patties worth 12 / 19.2. The cut from a raw cave carrot into two raw veggie patties does
not clash.

### Overlaps to keep

| Item | Counterpart | Why both stay |
|---|---|---|
| Copper Pot | Farmer's Delight Cooking Pot | copper, 4 slots against iron and brick, 6 slots; separate recipe page in JEI |
| Sticky Basket | Farmer's Delight Basket | same job, but 3 cobwebs and 4 sticks instead of bamboo and canvas: the cave route |
| Cave Carrot and its crate | Carrot and Carrot Crate | its own crop with 37 recipe uses |
| Gossypium | Rustic Delight Cotton | cave flower (2 string) against a farm crop (1 string) |
| Cave Soup 10 / 8 | Mushroom Stew 6 / 7.2 | pot meal with a cave carrot |
| Pasta with Veggieballs 12 / 24 | Pasta with Meatballs 12 / 19.2 | vegetable version, different pot input |
| Vegan Steak and Potatoes 12 / 14.4 | Steak and Potatoes 12 / 19.2 | in the dump both could match the same items; the uncommitted cooking work makes Farmer's Delight's take cooked beef |
| Vegan Wrap 10 / 14, Insect Wrap 12 / 13.2 | Mutton Wrap 10 / 16 | different filling; tortilla change is `breads-and-dough #5` |
| Improvised Skewer 7 / 9.8 | Barbecue Skewer 8 / 14.4, Vegetable Skewer 5 / 5 | part of the skewer family |
| Nutritional Bar 10 / 11, golden 10 / 16 | Biomancy Nutrient Bar 9 / 32.4 | only the names are close |
| Weird Caviar 5 / 1.5 | Caviar 3 / 4.8 | silverfish eggs, not fish eggs |
| Stuffed Squid 10 / 16 a bowl | Cooked Stuffed Cod 6 / 9.6 | different animal |

### Settled elsewhere, not asked again

- Vegan Hamburger and Cave Hamburger: the owner picks the burgers in game (`merges/dishes #13`, `dish-merges #1`).
- Fake Meatloaf: renamed Veggie Meatloaf, baked cave carrot only (`dishes/meals #68`, `#70`).
- Copper Carrot brewing and the two haste potions (`effects #25`, `potions/effects #17`).
- Squid, Glow Squid, Baked Squid and the calamari chain (`dishes/ocean #3`).

## Choices for the owner

1. **Moss.** Miner's Moss does nothing but give half a hunger icon; Moss Clump is the same thing with 20 uses.
   - Recommended: merge Moss into Moss Clump. The cutting board cut (moss block, shears) then gives 4 Moss Clumps.
   - Alternative: keep both, and let recipes that take a Moss Clump also take Moss.
   - Adds to the build: one merge list file, and one restart. Stacks in worlds convert by themselves.
2. **Patty from a baked cave carrot.** Two cuts compete for the same input.
   - Recommended: a baked cave carrot cuts only into the Vegan Patty (to be named Cave Carrot Patty). The Cooked Veggie
     Patty is still made by cooking the raw one, which a raw cave carrot cuts into.
   - Alternative A: only the Cooked Veggie Patty stays, and the Cave Carrot Patty merges into it. The Cave Hamburger and
     Vegan Hamburger then take the Cooked Veggie Patty.
   - Adds to the build: one line removed (alternative A: a merge file and two burger recipes), and the test
     `SQ-OB-05` changes with it.
3. **Meal type of two insect dishes.** The approved meals sheet
   ([meals.csv](../todo/food_drafts/meals.csv)) lists Weird Caviar and Seasoned Arthropods as fish meals, but both are
   made only of insects.
   - Recommended: make them meat meals, like the other insect dishes.
   - Alternative: leave them as fish.
   - Adds to the build: two cells in the sheet, before the meal types are built.
4. **Shared insect tag.** Only the Arthropod and Spider Leg count as raw insect meat. The tag is used in the Insect Wrap.
   - Recommended: add Maggot (Alex's Mobs) and Mite Crust (Ender's Delight), so they work in that wrap.
   - Alternative: leave the tag as is.
   - Adds to the build: one tag line.

## Rulings

Owner, 2026-12-27: [build plan](../plan_1.4.0_build.md) B94 and B95. Moss is disabled and pinned to the cave update, not merged.

## Not verified

- Nothing was looked at in game, and sprites were not compared, which `MND-40` also asks for.
- Which of the two patty cuts the cutting board picks was not tested.
- Values and recipes come from the dump of 2026-12-27 02:08. The uncommitted cooking work in the tree is newer: it was
  read as code only.
- That stacks convert after a merge is inferred from how the existing merge lists work.
