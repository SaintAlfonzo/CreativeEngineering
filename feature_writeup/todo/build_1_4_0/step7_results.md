<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 7: food families, dumps, can types, JEI order

Built 2026-12-28 for [plan_1.4.0_build.md](../../plan_1.4.0_build.md). Two full client dumps (`perf/runs/r1228dump`, `r1228dump2`): the first full
game starts with steps 1 to 6 and Creative Frames, 0 failed recipes, no script error, no new item without a name.

## 1. Built

| Row or ruling | State | Main file |
|---|---|---|
| Family rules of food plan 4.15, 4.16, 4.18, 4.22 | built: 1672 foods, 0 unsorted | `tools/food_families.py`, [food_families.md](../../food_families.md) |
| Food values against the game | 0 of 1758 foods differ | `tools/food_values.py --check` |
| Golden can effects 0.333 of the food (was 0.25) | built | `tools/gen_can_types.py` |
| Cans: Red Mushroom Cheese, Warped Cheese, Cherry and Blueberry Pie Filling, Hops Salad | built, with existing sprites | same |
| `canning #23` Canned Stuffed Bell Peppers out | built, old stacks become Canned Bell Pepper Medley | `data/creativedelight/swaps/cans.json` |
| `canning #29` Caviar and Shrimp cans | rows ready, wait for a label (`canned_caviar.png`, `canned_shrimp.png` in `assets/creativedelight/textures/item/`) | `tools/gen_can_types.py` |
| JEI order, steps 3 to 6 of [plan_jei_order.md](../../plan_jei_order.md) (B31, B69) | built: 20879 entries placed, no conflict | `kubejs/startup_scripts/jei/order.js` |
| JEI world tabs | regenerated from the dump, no vault in the soap tab | `tools/gen_jei_world.py` |
| Item physics, stack sizes, Silk Touch list, diversity values | regenerated, 0 items without a physics rule | their `tools/` generators |

New family paths: `pie/sweet/*`, `pie/savory/*`, `sandwich` with `sandwich/wrap`, `meal/meat`, `fish`, `veggie`, `fruit` and `other`, `drink/smoothie`,
`drink/lemonade`.

## 2. Bugs of earlier steps, found by the first starts and fixed

| Bug | Cause | Fix |
|---|---|---|
| The game did not start (step 4c) | `foodValueCopies.absolute` was defined after its first user | own file `food_value_absolute.js`, loaded first (Creative Frames session, 1b1504f79) |
| Cherry Pie and Blueberry Pie had no item, 10 recipes failed (step 4b) | the scripts asked for the block before blocks are registered | check removed |
| Mango Tea and Mango Milkshake kept Rage Aura, Sea Pickle Tea had no Water Breathing (step 4d, 4b) | `drinks.js` replaced the rows of the two other scripts | both merge with `absolute()` |
| `test_perf_gen` failed on a busy machine | one long timed loop | fastest of 20 short batches |

## 3. Defaults taken

- Scones, Croissant and the Hearth and Harvest Waffle get no can. Patties stay a tag, not a family.
- Escargot, Slabdish and Coconut Curry have no meal type in the reviewed sheet: they are in `meal/other`.
- JEI guesses G10 to G18: [plan_jei_order.md](../../plan_jei_order.md).

## 4. Not built, not verified

- `cans/canning #20`, the suspicious stew can with 3 random effects, is not in this plan's list and needs Java.
- The dump lists no inputs for sequenced assemblies, so family recipe rules only check that an assembly exists.
- JEI order: seen in tests off the game only. Load time in the game is to be measured (the definition grew from 68 to 843 KB).

## 5. Tests for step 9

| Row | Setup | Action | Expected | Kind |
|---|---|---|---|---|
| Families | current world | read item tags | Ice Sickle in `food_family/frozen/popsicle` and not in `brain_freeze`; Apple Pie in `pie/sweet/whole`; no `meal/plate`, no `sandwich/burger` | server |
| Golden can | Canned Golden Apple | eat | Regeneration II 33 ticks, Absorption 800 ticks | server |
| New cans | 4 Red Mushroom or Warped Cheese wedges; 4 Cherry Pie slices; each with an Empty Can | Cooking Pot | their can | server |
| Pies | filling and Pie Crust | craft | Cherry Pie | server |
| Drinks | Mango Tea, Mango Milkshake, Sea Pickle Tea | drink | no Rage Aura; Water Breathing 90 s | server |
| Swap | world with Canned Stuffed Bell Peppers | load | Canned Bell Pepper Medley | server, old world |
| JEI order | full restart, default grouping | scroll the list | arrows, old guns, Immersive Engineering guns; Oak Planks to Ladder; copper first in metal; Allay to Parched; White Wool first in building sets; potions together per effect; Technical last, from Barrier | client look |
| JEI log | same | read `latest.log` | no `global.jeiOrder` warning; JEI start time against the r1228dump2 log | client |
