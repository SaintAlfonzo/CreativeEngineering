<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 5c results: four rulings over earlier defaults (2026-12-29)

Built with `--offline`, not installed; nothing run in a game. Plan: [plan_1.4.0_leftovers.md](../../plan_1.4.0_leftovers.md).

| Ruling | Row | State | What |
|---|---|---|---|
| L35 | `structures/rates-and-groups #1` | built | the underground bunker prefers high ground; under lower ground 15 % of its slots start |
| L36 | `cans/canning #20` | built | golden and gilded chorus cans teleport as far as their fruit |
| L38 | `potions/potions #7` | built | Water Walker is blue, `0x3296E6` (was `0xCC3300`) |
| L43 | `food-tuning #91` | built | removed foods also leave the Food Dictionary's eaten pages and its count |

## L35, bunker

- `surface_min` in `structure_groups.json` takes `lower_chance` (0 when left out). The bunker: `y` 100, `lower_chance` 0.15.
- Ground at y 100 or higher: as before, 1 per 26 x 26 chunks (its mod: 25 x 25). Ground at y 63 to 99: a roll from world seed,
  chunk and structure, about 1 per 67 x 67. Ground below y 63 (sea floor, river bed): never. The mod's own list has no ocean.
- Generation and `/locate` call the same method (`StructureBiomeRules.surfaceAllows`), so they agree. A refused slot goes to the next pick.
- **Share under high ground**, from saved worlds: the widest has 15 % high and 40 % lower dry ground -> 71 %. Nine smaller
  ones have 23 to 37 % high -> 82 to 94 %. A few small ones are nearly all mountain (up to 96 %) or all lowland (8 %). One fixed
  chance cannot give 3 of 4 everywhere; 0.2 would give 65 % in the widest and 78 to 92 % in the nine.
- Limit: only the first piece is tested. Rooms reach up to 106 blocks, so a bunker near a coast can run out under the sea.

## L36, chorus cans

| Can | First teleport, to each side | Second | Up / down of the second |
|---|---|---|---|
| plain | 8 blocks | none | 7 / 8 (the first) |
| golden | 8 | 16 (the fruit's reach 32) | 23 / 8 |
| gilded | 8 | 32 (reach 64) | 55 / 8 |

The golden can rule keeps a third: reach 32 -> 10.7, or 5.3 blocks to each side, less than the plain 8. So the reach is not scaled. The
gilded one would pass (10.7 blocks) but fall behind the golden can, so it is not scaled either. The cooldown stays 1 s for all three (the
fruits have 0.5 and 0.25 s). Tooltip of the two: "Teleports you a long way".

## L38, Water Walker

Vinery is in-tree (Creative Brewing member), so the change is the one value in `WaterWalkerEffect`. Bottles, tipped arrow, particles,
HUD and Create's potion fluid compute their color from the effect. Water Breathing is `0x2E5299`, Night Vision `0x1F1FA1`; no effect in
the pack has the new color. Lava Walker keeps `0xCC3300`.

## L43, Food Dictionary

- Lists and total: `CarrotFoodItemsMixin` drops every removed food. "Foods tasted" and the progress label: `TastedCount`.
- **Nothing earned can drop.** Carrot's hearts and milestones come from the server, from the saved list (`MaxHealthHandler`,
  `ProgressInfo`), which is not touched; the pack sets 0 hearts per milestone anyway. Diet benefits come from Apple Pie's own record
  and Raspberry Pie's ladder; neither reads the dictionary's lists. The book's "hearts gained" and milestone line keep Carrot's number.
- `/foodlist size` still prints the saved number, removed foods included.

## Files

- Creative Worldgen: `worldgen/StructureBiomeRules.java`, `worldgen/LocatePrediction.java`, `mixin/ChunkGeneratorStructureBiomeRulesMixin.java`
- `kubejs/data/creativeworldgen/kubejs/worldgen/structure_overrides.js`, `kubejs/generation_scripts/worldgen/structure_groups.json`,
  `structure_group_estimates.md` (generated)
- Creative Delight: `food/CanActs.java`, `assets/creativedelight/lang/en_us.json`, `kubejs_startup/goldenfood/can_types.js` (generated);
  `kubejs/generation_scripts/food/can_types.json` (generated)
- Creative Brewing: `members/vinery/.../core/effect/WaterWalkerEffect.java`
- Raspberry Pie: `client/TastedCount.java`, `mixin/client/CarrotStatListMixin.java`, `mixin/client/CarrotProgressGraphMixin.java` (new);
  `compat/PackRemoved.java`, `mixin/client/CarrotFoodItemsMixin.java`, `RpMixinPlugin.java`, `solraspberrypie.mixins.json`
- `tools/`: `gen_structure_groups.py`, `structure_tuning_sim.js`, `gen_can_types.py`, `mixin_audit.py` (it never found constructors),
  `test_worldgen_tools.sh`, `test_food_tooltips.sh`, `worldgen_test/.../SurfaceMinTest.java`, `can_effects_test/.../CanActsTest.java`,
  `food_tooltip_test/.../FoodTooltipTest.java`, `effect_rules_test/potion_mixes_test.js`
- Corrected: `step2_results.md`, `step3_results.md` (its two color lines), `step4b_results.md`, `step5a_results.md`

**Jars to install:** Creative Worldgen, Creative Delight, Creative Brewing, Raspberry Pie; then a full restart. Creative Worldgen goes in before
the next start: the old jar cannot read the new `surface_min`, logs an error and lets bunkers start under any ground.

## Tests

Headless, passed 2026-12-29: `test_worldgen_tools.sh` (step 7b: 20, with 250,000 slots compared), `test_structure_groups.sh`,
`test_can_effects.sh` (2077), `test_effect_rules.sh`, `test_food_tooltips.sh` (21 and the mixin targets), `test_void_air.sh`.
`check_all.py --fast --changed --code`: 47 run, 0 failed, 3 skipped as slow (frames, queue rows, texture tools).

| Test | Setup | Action | Expected | Kind |
|---|---|---|---|---|
| Bunker | new world | `/cwglocate census 128`; `OCEAN_FLOOR` height above each start's first piece | about 3 of 4 at y 100 or higher, the rest y 63 to 99, none lower; 0 false negatives | server |
| Bunker, `/locate` | the same | `/locate structure underground_bunkers:underground_bunker` | answers within 120 s; a bunker is there | server |
| Chorus cans | open flat ground | eat one serving of each, 10 times | plain within 8 blocks to each side, golden within 24, gilded within 40; no error | server |
| Chorus can tooltips | - | hover the three | "a short way", "a long way" twice | client look |
| Water Walker | bottle, splash, lingering, arrow, Create tank with the potion | look; drink | all blue, particles too; Lava Walker beside it orange-red | client look |
| Removed foods | player who ate a removed food (`/give`, Kippers) and two others | open the Food Dictionary | eaten pages and "foods tasted" show 2; the book opens without a crash | client look |
| Record kept | the same | `/foodlist size`; relog | 3 before and after; hearts and diet unchanged | server |

## Writeup lines to change

- `structure_tuning.md`: the lines listed in step 2, with `lower_chance`.
- `cans.md` 2.2, `food.md` 3.18: the golden and gilded chorus cans. `effects.md`: Water Walker's color, where one is named.
- `food_dictionary.md`: removed foods left out, eaten ones too; the saved record keeps them.

## Changelog values

- Underground bunkers now generate, rarely, mostly under high ground (never before). Replaces step 2's line.
- Canned Golden and Gilded Chorus Fruit teleport up to 24 and 40 blocks to each side (no teleport).
- Potion of Water Walker is new in 1.4.0: no line for its color.
- Food Dictionary: removed foods gone from both lists and the count (listed).

## Not verified

- Nothing ran in a game: bunker counts, the two new mixins applying, the colors on screen, the teleports.
- The shares of high ground come from the center columns of saved chunks, not from bunkers.
