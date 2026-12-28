# Draft server rows for 1.4.0 build steps 1, 2a, 2b and 2c

Written 2026-12-27 against commit 5b2f839ac, linted and dry-run only: no row has run. Later build steps can change the
expected values; the ones to recheck are the CSVs named below.

- **Boots.** A1: `a_data.qb` and `a_live.qb`, one superflat world, no restart; it must be a new world (`SQ-FP-02`). B1:
  `b_world.qb`, a fresh normal world on seed 8675309 (with its section 2: README_step6.md, boot B1). B2: `b_crops.qb`, a fresh world whose prep line adds 15 fixed-biome
  dimensions. B1 and B2 stay apart because their preps differ.
- **Long rows.** `ST-339` about 14 minutes; `MND-61` and every row of `b_crops.qb` pregenerate chunks (about 25000 in B2).
- **To run.** Copy the four `.qb` files to `tools/scratch_query/batches/r<MMDD>/`. The helper scripts and CSVs stay here: the rows
  call them through `$INST`.
- **Helpers.** `recipe_check.py` + `expected_recipes.csv` (703 recipe checks), `crop_check.py` + `expected_crops.csv` (562 crop and biome
  pairs), `structure_check.py`, `census_check.py`, `kit_check.py`. All read only; `recipe_check.py` (6 of
  its 13 sets), `structure_check.py` and `census_check.py` were run on data from before the change and reported BAD where they should.
  `crop_check.py` had only its counting tried on an old world, `kit_check.py` was never run.
- **Old rows.** [rows_to_correct.csv](rows_to_correct.csv) lists the rows and writeup tests found to assert the old state,
  with the recipe ids to swap; `(check)` marks a suspicion. The
  corrected copies here keep the old id, so take the old one out of the run plan.
- `SQ-BS-41`'s script prints one BAD line of its own in `MND-61` (the old 4 times rule); only the ratio line counts.

| Test id | TODO row | What it proves | Boot group | Existing row it corrects |
|---|---|---|---|---|
| RC-193 | breads-and-dough #1, dish-merges #1, hostile-delight #1, meals #70, mod-integration #255 | Scripts load clean and every removed recipe is gone | A1 |  |
| RC-194 | breads-and-dough #4, #5, dish-merges #1, dishes/meals #14 | Sandwiches, burgers and wraps: loaf and slices grids, one assembly each | A1 | SQ-MDP-13, SQ-W3D-09, RC-60, VTD-48, VTD-85, SQ-W2FR-02, RC-170, HTD-25 |
| RC-195 | baking/baked-goods #1, breads-and-dough #2, #3 | Doughs: bread from furnace, smoker and campfire, bread blocks by smoking, pie crust and cake base | A1 | VD-50, VTD-51, SQ-W2FR-01 |
| RC-196 | dishes/meals #15, #21, #24, #29, meals #68, #70, dishes/ingredients #22, sweeteners-and-syrups #2, sweets #13, pizza-pasta-and-pancakes #2, ocean-foods #5, food-tuning #1 | Meals: opened slots, tags in the pots, honeycomb, gelatin, Oven lasagna and waffle, rolls | A1 | SQ-W2FR-05, SQ-FF-08, -20, -25, SQ-LE-02, SQ-RC-22, SQ-FDB-09, SQ-W4D-02, SQ-ABD-03, VTD-35, RC-56 |
| RC-197 | drinks #25, food/drinks #7 | Kettle: 14 new brews | A1 |  |
| RC-198 | cooking-recipes #2 | Assemblies: outputs, and first steps that tell foods on one base apart | A1 | SQ-FF-23, SQ-FF-29, SQ-BBQ-09 |
| VD-55 | dishes/meals #15, #21, #29, dishes/ocean #6, mod-integration #254 | Vegetable, fruit and salad tags: members and the ones left out | A1 |  |
| VTD-88 | dishes/pickles-and-ferments #5, ingredients #47 | Enzymes and vinegar recipes: crusher, millstone, mortar, two richer vinegar starters | A1 | SQ-FF-28 |
| VTD-89 | ports/vintageport #6 | Magic Peanut: rare Wandering Trader offer, 48 emeralds, 3 uses | A1 |  |
| RW-35 | structures/contents #2, recipes/wood #5 | Driftwood: 76 washing recipes, one per form, no item in two forms, the set craftable | A1 |  |
| RW-36 | recipes/wood #5, wood-recipes #3 | Cherry, ancient, azalea, blossom and twisted: saw, bark, board and cupboard recipes | A1 |  |
| RM-23 | engineering-recipes #3, #5, recipes/materials #7 | Plate blocks: 9 plates to a block and back; the water wheel takes 8 water wheel segments | A1 |  |
| RE-49 | recipes/engineering #9, recipes/materials #7 | Wooden water bucket and interchangeable grass and leaves in recipes | A1 |  |
| SQ-PSU-02 | gear/tuning #14, #16 | curios face tag; 38 trimmable armors: no leather, chainmail, steel or compressed iron | A1 | SQ-PSU-02, SQ-ATC-02 |
| SH-47 | gear/shields #4 | Shield values: physical block by tier | A1 | SQ-SH-01, SQ-TN-41 (value) |
| IP-71 | item-physics #30, potions/enchanting #8 | Golden egg and Floral Enchantment bushes: physics and passthrough tags | A1 |  |
| MG-69 | dish-merges #1, hostile-delight #1, dishes/ingredients #22 | Merged foods of 1.4.0: stacks in a chest, an ender chest and on the ground become the kept item | A1 | SQ-VDF-05 |
| RC-199 | cooking-recipes #2 | Live Deployers: 14 assemblies on four shared bases each start as their own food | A1 |  |
| RC-200 | breads-and-dough #1, #2, #3 | Dough bakes in a furnace, a smoker and on a campfire | A1 |  |
| RW-37 | structures/contents #2 | Encased Fan washing turns wood into driftwood, form by form | A1 |  |
| VTD-90 | dishes/pickles-and-ferments #5, ingredients #47 | Millstone grinds mushrooms into enzymes; the Fermenting Jar makes 6 vinegar from mash or jam with enzymes | A1 |  |
| HTD-48 | hostile-delight #1 | Endermites drop Mite Crust to a knife and no meat without one | A1 |  |
| HTD-49 | largecontent/mod-additions #6 | Magical Butter gives 55 experience points, its cookie 7, at level 0 and at level 20 | A1 |  |
| SQ-OM-06 | misc-gameplay #19 | Rain puts out a campfire on stone or a rice bale; on the 18 fuel blocks it stays lit; a soul campfire stays lit | A1 | SQ-OM-06 |
| SQ-CFR-09 | misc-gameplay #19 | A campfire over any of the 18 fuel blocks is a signal fire; over stone or a rice bale it is not | A1 | SQ-CFR-09 |
| SQ-W3G-07 | gear/shields #4 | Raised shields let 60, 50, 40, 30 and 20 % of a hit through from the front: copper, gold, iron, diamond, netherite | A1 | SQ-W3G-07 |
| SQ-FP-02 | items/starter-kit #1 | Starter kit: each new player gets one of the two kits with one Animal Dictionary and one Diet Log; a returning one gets nothing | A1, new world | SQ-FP-02 |
| ST-338 | structures/rates-and-groups #2, #4, structures/sky #3, structures/metas #3 | Structure sets as loaded: jungle temple group, sky, flotilla, clouds off the peaks | B1 |  |
| MB-106 | worldgen/biomes #3 | Skylands of spring, summer and autumn: cow weight 24, pack of 4 (three times the mooblooms) | B1 |  |
| MND-61 | largecontent/mod-additions #7 | Wild cave carrots: lush moss holds about as many per open floor as other caves | B1 | SQ-BS-41 |
| ST-339 | structures/rates-and-groups #2, #4, #8, structures/rates #1, structures/sky #1, #4, structures/metas #3, structure-contents #1 | Structure census of 257 x 257 chunks: refineries, shipwrecks, temples, sieges and meteorites rarer, flotillas more common | B1 |  |
| CR-120 | wild-crops #23, #24, farming/wild-crops #1 | Wild crops of forest, birch forest, taiga and beach: the listed crops at the listed rates, none else | B2 |  |
| CR-121 | wild-crops #23, #24, farming/wild-crops #1 | Wild crops of jungle, swamp, savanna and desert: the listed crops at the listed rates, none else | B2 |  |
| CR-122 | wild-crops #24, #25, farming/wild-crops #2 | Snowy biomes grow only berries, trees and mint; no cactus in Snowy Badlands | B2 |  |
| SQ-FGD-12m | wild-crops #23, farming/wild-crops #1 | Mushrooms: huge morel and inky cap 1 in 40 chunks each, colonies a quarter as common, dark forest and mushroom fields | B2 | SQ-FGD-12m |
