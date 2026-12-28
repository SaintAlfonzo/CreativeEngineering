<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Caviar recipes (2026-12-27)

**Type:** investigation report for `dishes/ocean #6`, ruling B43 of
[plan_1.4.0_investigations.md](../plan_1.4.0_investigations.md), under the owner's rule of 2026-12-26 (OC2): caviar is
an option beside other fish eggs in sushi rolls and cold fish dishes. Nothing in the pack was changed.

## Findings

The pack has two fish egg items: Caviar (`oceanic_delight:salmon_eggs`, 3 / 4.8 hunger / saturation points) and Ancient
Fish Eggs (7 / 42, Conduit Power 45 s, buried treasure only). Silverfish Eggs and Weird Caviar are insect foods. A third
fish egg dish, the Tobiko Roll, is made from Frogspawn.

### Recipes that take caviar today

| Recipe id | Dish | Slot | Also takes Ancient Fish Eggs | Intended |
|---|---|---|---|---|
| `oceanic_delight:fish_egg_roll` | Caviar Roll, 11 / 19.8 | caviar or ancient fish eggs | yes | yes |
| `oceanic_delight:caviar_toast` | Caviar Toast, 4 / 7.2, makes 2 | caviar | no | yes |
| `oceanic_delight:fish_egg_noodle_soup` | Caviar Noodle Soup, 12 / 21.6 | caviar | no | yes |
| `creativedelight:farmersdelightcooking/fish_and_chips` | Fish and Chips | any raw fish food | yes | no, through a wide tag |
| `farmersdelight:cooking/cabbage_rolls` | Cabbage Rolls | any cabbage roll filling | yes | no, through a wide tag |
| `creativedelight:shapeless/cabbage_rolls_manual_only` | Cabbage Rolls, hand craft | any cabbage roll filling | yes | no, through a wide tag |

The pot recipes also have a mixer copy that takes the same items.

### Already in the build

From the approved sheet [caviar.csv](../todo/food_drafts/caviar.csv) ([plan_food_farming.md](../plan_food_farming.md)
4.19, `food-tuning #83`). One slot only in each craft; the assemblies stay on slices.

| Recipe id | Dish | Slot today | With the build |
|---|---|---|---|
| `oceanic_delight:sea_pickle_roll` | Sea Pickle Roll | calamari or squid | or caviar |
| `farmersdelight:salmon_roll` | Salmon Roll | 2 salmon slices | one may be caviar |
| `farmersdelight:cod_roll` | Cod Roll | 2 cod slices | one may be caviar |
| `oceanic_delight:shrimp_roll` | Shrimp Roll | 2 shrimp | one may be caviar |
| `oceanic_delight:sea_salad` | Sea Salad | kelp and seagrass | one may be caviar |

The sheet also rules out Kelp Roll, Spiked Tartare, Squid Salad and Kelp Encrusted Cod.

### Candidates not on the sheet

| Recipe id | Dish | Slot today | Proposed | Recommendation |
|---|---|---|---|---|
| `creativedelight:shapeless/tobiko_roll` and its assembly | Tobiko Roll, 7 / 8.4, makes 3 | Frogspawn | Frogspawn, or caviar | **yes** |
| `creativedelight:shaped/amazing_salmon_roll` and its assembly | Salmon Maki Roll, 13 / 15.6 | 4 salmon slices | one slice may be caviar (hand craft only) | optional |
| `oceanic_delight:caviar_toast` | Caviar Toast | caviar | or ancient fish eggs | no, wastes a treasure food |
| `oceanic_delight:fish_egg_noodle_soup` | Caviar Noodle Soup | caviar | or ancient fish eggs | no, served hot |
| Seagrass Salad | Seagrass Salad | 2 seagrass | one may be caviar | no, too close to Sea Salad |
| Rice Roll | Rice Roll | rice and kelp | add caviar | no, that is the Caviar Roll |
| Calamari Roll, Glowing Calamari Roll | same | calamari slices | none | no, named after calamari |
| Fugu Roll, Elder Guardian Roll, Guardian Roll, Guardian Sashimi | same | fugu, guardian | none | no, named after their fish |
| Egg Roll | Egg Roll | fried eggs | none | no, chicken eggs |
| Mushroom, bell pepper, cherry blossom, ancient, golden and nether rolls | same | no fish | none | no fish in them |
| The three roll medleys | same | whole rolls | none | no, ruled B53 |
| Squid Sandwich, Stuffed Cod, Crab Rangoon, Black Cod, Grilled Salmon, fish pastas, soups and stews | same | cooked or hot fish | none | no, served hot or cooked |

Tobiko is the roe of flying fish, so it is the one roll that is about fish eggs and cannot be made from any. The roll
gives 21 hunger from 3 rice roll slices plus the eggs; caviar in the slot does not add a cheaper way to hunger. The
medleys that use the Tobiko Roll stay as they are.

## Choices for the owner

1. **Tobiko Roll takes caviar.** Its only egg slot is Frogspawn
   ([roll_delight/recipes.js](../../kubejs/data/creativedelight/kubejs/roll_delight/recipes.js), lines 45 to 48).
   - Recommended: Frogspawn or Caviar, in the craft and in the assembly.
   - Alternative: also accept Ancient Fish Eggs, as the Caviar Roll does.
   - Adds to the build: two recipe lines.
2. **Salmon Maki Roll takes caviar.** It uses 4 salmon slices; the smaller Salmon Roll already gets the option.
   - Recommended: yes, for one slice of the hand craft, so both salmon rolls behave the same.
   - Alternative: no, it stays pure salmon.
   - Adds to the build: one recipe line.
3. **Caviar in hot dishes by accident.** Fish and Chips and Cabbage Rolls accept Caviar and Ancient Fish Eggs, because
   both count as raw fish food. Your rule keeps caviar to cold dishes, and one fried Ancient Fish Eggs is a wasted
   treasure.
   - Recommended: stop both dishes from taking either egg.
   - Alternative: leave them; nobody has to use caviar there.
   - Adds to the build: the two raw fish slots move to a tag without fish eggs. The simplest is `#forge:raw_fishes`, but
     only with choice 3 of [ocean_merges_left.md](ocean_merges_left.md); shrimp and crab would then stop working too, so
     a tag of raw fish food without eggs is safer.

## Not verified

- Nothing was tested in game. The "today" table is from the recipe dump of 2026-12-27 02:08.
- Assembly inputs are empty in the dump and were read from the scripts. That an assembly step accepts two items was not
  tried for this roll.
- Whether the build's caviar options clash with another recipe was only checked against the dump, not in game.
