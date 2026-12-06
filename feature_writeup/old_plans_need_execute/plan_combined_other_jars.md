<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Combined plan: other jars

> **Superseded** (2026-12-05): the last open rows moved to [plan_dated_fixes.md](../plan_dated_fixes.md),
> [plan_food_farming.md](../plan_food_farming.md) and [plan_1.3.1.md](../plan_1.3.1.md). Kept as a record; do not edit.

> Its food and farming rows moved to [plan_food_farming.md](../plan_food_farming.md) and its rows from dated fix batches to [plan_dated_fixes.md](../plan_dated_fixes.md), its Snow! Real Magic rows
> to [plan_cold_sweat.md](../plan_cold_sweat.md) section 6 (2026-12-04). The other rows stay here.

Rows for jars outside wave 1 (Creative Delight and its members, Creative Brewing, Engineering, Equipment, Worldgen, Oxidation, Flesh) from the closed plans below (second pass 2026-12-01: the food and cooking batch, farming and cooking batch, misc 1117, Texture Tools GUI, Structure Catalog, Farming for Blockheads and Snow! Real Magic plans and reports).

Written 2026-12-01 from the plan consolidation: every open row (Planned, In Progress, Bug, Pinned and Testing) of the closed plans below moved here by its `plan` field; the old plans carry a status note and are closed. Ledger: [plan_consolidation_2026-12-01.csv](plan_consolidation_2026-12-01.csv). Open owner decisions: [open_decisions_2026-12-01.md](open_decisions_2026-12-01.md) (section "other jars").

## 0. Rows (145 moved)

## 1. Rows by origin plan

### From [plan_batch_faults_perf_1129.md](plan_batch_faults_perf_1129.md)

| Id | Status | Change |
|---|---|---|
| `performance-and-server #24` | Planned | Creative Oxidation property check per random tick: cache per block state |

### From [plan_cb_publish.md](plan_cb_publish.md)

| Id | Status | Change |
|---|---|---|
| `creativebrewing/publish #18` | Testing | All effects into Creative Common: frameworks, rules, categories, Magic Resistance, potion registrati |
| `creativebrewing/publish #3` | In Progress | Publish Creative Brewing on CurseForge |
| `creativedelight/framework #14` | Testing | Culture and dough blocks show the missing texture outside the pack |
| `creativeengineering/carve #1` | Testing | Non-engineering content out of Creative Engineering |

### From [plan_cd_namespace.md](plan_cd_namespace.md), [plan_owner_ids.md](plan_owner_ids.md)

| Id | Status | Change |
|---|---|---|
| `creativesplit/audit #1` | Testing | Audit patcherMod and the pack folders for the split: carve Engineering, Equipment, Worldgen, Compat, |
| `creativesplit/deps #26` | Testing | Data that names an optional mod sits behind a guard (audit) |
| `creativesplit/deps #27` | Planned | Audit leftovers: soft Java references, assets, pack files naming Creative jars |
| `creativesplit/ids #24` | Testing | Creative Delight content to the `creativedelight` namespace |
| `creativesplit/ids #25` | Testing | Other jars to their own namespaces |
| `creativesplit/regression #14` | Testing | Feature regression of every Creative jar after the split |

### From [plan_creative_tips.md](plan_creative_tips.md), [plan_loading_tips_screens.md](plan_loading_tips_screens.md)

| Id | Status | Change |
|---|---|---|
| `ui/loadingtips #1` | Testing | Loading screen tip bar and tip packs |
| `ui/loadingtips #2` | Planned | Tip announcements in chat |
| `ui/loadingtips #3` | In Progress | Creative Tips: the pack's own tips |
| `ui/loadingtips #4` | Testing | Audit Loading Tips against pack changes |

### From [plan_crop_yields_wave2.md](plan_crop_yields_wave2.md)

| Id | Status | Change |
|---|---|---|
| `farming/crops #23` | Testing | Better soils raise crop yield |
| `farming/crops #53` | Testing | Soil yield wave 2: rounded bases, no Fortune |
| `farming/crops #54` | Testing | Own picks use soil yield |
| `farming/crops #55` | Testing | Nether soil yield |
| `farming/crops #56` | In Progress | Adzuki, bush, peanut and mini cantaloupe soils |
| `farming/crops #57` | Testing | Cave carrot growth soils |
| `largecontent/mod-additions #35` | Testing | Integrate Botany Pots, slowed down |

### From [plan_food_batch_1119.md](plan_food_batch_1119.md)

| Id | Status | Change |
|---|---|---|
| `baking/baked-goods #19` | Testing | Quiche baking type |
| `baking/baked-goods #20` | Pinned | Pizza textures |
| `baking/baked-goods #21` | Testing | Lasagna baking type |
| `dairy-fats-and-batter #2` | Planned | Whale oil cauldron route |
| `dishes/ingredients #10` | Testing | Fats and oils: animal fat, blubber, cooking oil |
| `dishes/ingredients #33` | Testing | Rename cucumber dough to veggie dough |
| `dishes/ingredients #40` | Testing | Edible seed family: sunflower, pumpkin, oat, mixed, corn seeds |
| `dishes/meals #27` | Testing | Pineapple pizza |
| `dishes/meals #44` | Testing | Unify the two stuffed pumpkin recipes |
| `dishes/meals #45` | Testing | Broccoli soup: milk to cheese |
| `dishes/meals #54` | Testing | Onion soup and creamy onion soup placeable |
| `dishes/meals #60` | Testing | Cucumber salad |
| `food/drinks #14` | Testing | Hot cocoa and apple cider review |
| `food/types-and-tuning #6` | Testing | Vanilla egg -> `#forge:eggs` in recipes |
| `fruit #3` | Testing | Fruit slice yields and reassembly |
| `pickles-and-ferments #17` | Testing | Pickled garlic item |
| `seasoning #25` | Testing | Rename the seasoning mechanic to Flavor |
| `seasoning #26` | Testing | Flavor pairs: garlic + onion, salt + pepper, sugar + ghost pepper |
| `seasoning #27` | Testing | Sauce flavors: chorus sauce, glowing sauce, ardent sauce, relish |
| `seasoning #28` | Testing | Onion, garlic and ghost pepper powders, milled |

### From [plan_hearth_crow_swap.md](plan_hearth_crow_swap.md)

| Id | Status | Change |
|---|---|---|
| `blocks/new #19` | Testing | H&H scarecrow, salt lick, crow mechanics (on the H&H crow since 2026-11-10) |
| `blocks/new #21` | Testing | Pitchfork: Pinned rules (3 s on players; bosses, flying and swimming mobs exempt) |
| `blocks/new #22` | Planned | Manure buildup system |
| `farming/crops #8` | Testing | Watering can |
| `gameplay/misc #17` | Planned | Feather fluff |
| `largecontent/mod-additions #10` | Testing | Examine Hearth and Harvest in full |
| `locate #6` | Testing | Corn maze cannot be located within the 120 s search deadline |

### From [plan_owner_rows_1120.md](plan_owner_rows_1120.md)

| Id | Status | Change |
|---|---|---|
| `baking-types-and-bakeware #1` | Testing | Gingerbread block recipes |
| `baking/baked-goods #39` | Testing | Baked families: croissant to misc baked, plain donut beside the cider donut |
| `conventions #39` | Testing | Creative Compat config comments: British spelling of color (CompatConfig.java lines 112, 1426) |
| `crops #59` | Testing | Botany Pots rules |
| `dishes/ocean #11` | Testing | Guardian Shell: guardian drop and cutting |
| `dishes/ocean #12` | Testing | Guardian Soup recipe |
| `farming/composting #5` | Testing | Expand organic compost |
| `farming/composting #6` | Testing | Merge the organic mash compost recipe |
| `farming/crops #3` | In Progress | Harvest and replant audit for new crops |
| `farming/crops #36` | Testing | Every seed in the Botany Pots |
| `gear/tuning #12` | Testing | End gear recipes configurable |
| `items/jars #6` | Testing | Reword the Jar Storage "one kind per jar" JEI row (hyperxp and toast) |
| `jei/jei-coverage #29` | Testing | Maple bacon and cookies missing from JEI |
| `largecontent/mod-additions #46` | Testing | Hostile Delight: Magma and Slime Brownies |
| `largecontent/mod-additions #48` | Testing | Hostile Delight: rotten foods hunger type, not saltable |
| `largecontent/mod-additions #49` | Testing | Hostile Delight: Suspicious Bacon and Eggs assembly |
| `licence/cd #4` | Testing | Rewrite the Miner's Delight potted gossypium loot table |
| `loot/tables #18` | Testing | Remove Lexica Botania from loot |
| `loot/trader #2` | Testing | Fewer Wares trades |
| `potions/enchanting #1` | Testing | Enchanted books out of villager trades |
| `recipes/metal #5` | Testing | Polished iron bars stonecutting removed |
| `recipes/wood #1` | Testing | Twisted wood duplicate |
| `rice-egg-and-sushi #1` | Testing | Bird eggs fry into the fried egg; parrot, turtle and reptile eggs do not |

### From [plan_owner_rows_1120.md](plan_owner_rows_1120.md), [plan_scratch_fixes_r1126q.md](plan_scratch_fixes_r1126q.md)

| Id | Status | Change |
|---|---|---|
| `dishes/ingredients #36` | Testing | Bone broth as a fluid |

### From [plan_post_scratch_1115.md](plan_post_scratch_1115.md)

| Id | Status | Change |
|---|---|---|
| `tooling/scratch-1115-follow-ups #13` | Testing | Fix wild hops trunk search |
| `tooling/scratch-1115-follow-ups #14` | Testing | Investigate missing wild crop placements and missing crops |
| `tooling/scratch-1115-follow-ups #16` | Planned | Heap spill into warped forest: look in game |
| `tooling/scratch-1115-follow-ups #21` | Testing | Salt redesign: rock salt names, rock salt lick root and refill, water-salt recipe swap, lamp recipe, |
| `tooling/scratch-1115-follow-ups #5` | Testing | Salt layer may vanish when it melts a frozen block |
| `tooling/scratch-1115-follow-ups #8` | Testing | New item: Salt Melt |
| `tooling/scratch-1115-follow-ups #9` | Testing | Investigate frozen decor melting |

### From [plan_scratch_fixes_r1126q.md](plan_scratch_fixes_r1126q.md)

| Id | Status | Change |
|---|---|---|
| `engineering-recipes #1` | Testing | Goat milk and nut milk in wooden buckets and cauldrons |
| `largecontent/mod-additions #71` | Testing | Mums missing from the small flowers item tag; wild hops never generate |

### From [plan_small_fixes_1116.md](plan_small_fixes_1116.md)

| Id | Status | Change |
|---|---|---|
| `blocks/flower-pots #10` | In Progress | Hanging pots place as wall lanterns: remove |
| `blocks/flower-pots #9` | Testing | Exclude melon, moss and pumpkin blocks from the flower pot world |
| `dishes/ingredients #18` | Testing | Cutting banana bunch |
| `dishes/meals #23` | Testing | Fried egg and omelette batches |
| `dishes/pickles-and-ferments #6` | Testing | Vinegar craft |
| `farming/crops #52` | Testing | Red jungle grapes cannot be bonemealed |
| `farming/wild-crops #11` | Testing | Wild crop table generator misses Rustic Delight's JSON placed features |
| `food/types-and-tuning #27` | Testing | Arc Furnace gilding: at most 4 gold |
| `ingredients #47` | Testing | Vinegar rework: apple mash or jam, mushroom enzyme |
| `items/jars #12` | Testing | Glass bottle and mason jar crafts make 4 |
| `largecontent/mod-additions #63` | Testing | Straw rug: break overlay extends over 4 adjacent blocks |
| `mobs/bees #4` | Testing | Flower tag removals empty the tags that include them |
| `mobs/tweaks #25` | Testing | Quark endermen block pickup nerf enabled |
| `recipes/engineering #3` | Testing | Smaller findings |
| `structures/contents #9` | Testing | Waystone structure glowstone -> yellow corundum |
| `tooling/conventions #7` | Testing | `NCH.ieBlueprint`: repeated inputs never match |
| `ui/misc #7` | Testing | Splash text 'Stience!' |

### From [plan_smoothies.md](plan_smoothies.md)

| Id | Status | Change |
|---|---|---|
| `sweets #10` | Planned | Smoothie sprites: set up a mass swap from the strawberry banana placeholder to per-flavor sprites |
| `sweets #8` | Testing | Smoothie line: 16 fruit smoothies (2 + 1 fruit or slices + bottle), always edible, honey drink sound |

### From [plan_unblocked_batch_1121.md](plan_unblocked_batch_1121.md)

| Id | Status | Change |
|---|---|---|
| `baking/baked-goods #18` | Testing | Brownie and cupcake baking types |
| `baking/baked-goods #2` | In Progress | Muffins as a decent food source |
| `baking/baked-goods #22` | Testing | Chorus cookie from the uncanny cookie |
| `baking/baked-goods #23` | Testing | Oatmeal cookies from oat dough |
| `baking/baked-goods #30` | Testing | Baking dish bakeware |
| `baking/baked-goods #35` | Testing | Investigate brownie tray and adzuki bun family |
| `baking/baked-goods #36` | Pinned | Dessert cookware and recipe treatments |
| `baking/baked-goods #40` | Testing | Fruit scones: a new baked family, one item per fruit |
| `blocks/flower-pots #1` | Testing | Flower pots placeable like candles |
| `dairy-fats-and-batter #1` | Testing | Whale oil lamp |
| `dairy-fats-and-batter #3` | Testing | Whale oil lamp fuel: oil tank, burn rate, refill, config |
| `dishes/ingredients #17` | Testing | Tofu from mushrooms |
| `dishes/ingredients #21` | Testing | Potato and sweet potato compatibility |
| `dishes/ingredients #27` | Testing | Potato dough |
| `dishes/ingredients #35` | Testing | Nut milk usable in most milk recipes |
| `dishes/ingredients #7` | Pinned | Batter uses |
| `dishes/ingredients #8` | Testing | Produce fixes |
| `dishes/ingredients #9` | In Progress | Cheese |
| `food/placeable #6` | Testing | Coaster and small plate compatibility |
| `placeable-food #1` | Pinned | List other mods' non-food plates and coasters for review and possible removal |
| `textures/food #10` | Testing | Palette swap overhaul before the swapper goes in a GUI |

### From the second pass (2026-12-01)

Seven more plans and reports folded in; every open row they name moved here.

#### From [plan_food_cooking_batch.md](plan_food_cooking_batch.md)

| Row | Status | Change |
|---|---|---|
| `dishes/meals #40` | Pinned | New sushi roll medleys |

#### From [plan_farming_cooking_batch.md](plan_farming_cooking_batch.md)

| Row | Status | Change |
|---|---|---|
| `farming/crops #4` | Testing | Weeds behavior |

#### From [plan_misc_1117.md](plan_misc_1117.md)

| Row | Status | Change |
|---|---|---|
| `dishes/ingredients #32` | Testing | Shulker Mollusk is the shulker meat (End's meat merged onto it) |

#### From [plan_texture_tools_gui.md](plan_texture_tools_gui.md)

| Row | Status | Change |
|---|---|---|
| `texture-tooling #1` | Testing | Texture Tools GUI (Kivy): swap, combine, painter, editor, packaged for Linux |

#### From [plan_structure_catalogue.md](plan_structure_catalogue.md)

| Row | Status | Change |
|---|---|---|
| `tooling/generators-and-tests #13` | Testing | Structure Catalog world type: flat world laying out every structure by family |

#### From [farming_for_blockheads.md](farming_for_blockheads.md)

| Row | Status | Change |
|---|---|---|
| `mod-integration #10` | Testing | Farming for Blockheads: port the rabbit trap (pack catch list, biome catch tables, tooltip) |
| `mod-integration #12` | Pinned | Rabbit trap: review the biome catch list; add more Alex's Mobs and other catchable mobs by biome |
| `mod-integration #7` | Testing | Farming for Blockheads: port the Shipping Bin only (ARR, 26.3 donor art, own code) |
| `mod-integration #8` | Planned | Courier Spawn Point: final texture (temporary: vanilla cartography table look) |
| `mod-integration #9` | Planned | Courier Spawn Point: final recipe (temporary: chest surrounded by 8 trapdoors of any kind) |

#### From [snow_real_magic.md](snow_real_magic.md)

| Row | Status | Change |
|---|---|---|
| `mod-integration #13` | Testing | Snow! Real Magic integration: fold-in per rulings R1-R19 |
| `mod-integration #14` | Testing | Snow! Real Magic: melting tags and products for the 7 SRM blocks; light-melt hook dropped |
| `mod-integration #15` | Testing | Snow! Real Magic: magma within fireRange stops SRM snowfall |
| `mod-integration #16` | Testing | Snow! Real Magic: walk-through, falling and held-block speed |
| `mod-integration #17` | Testing | Snow! Real Magic: Immersive Weathering guard |
| `mod-integration #18` | Testing | Snow! Real Magic: one pack grass spread tick; no spread from snowed grass |
| `mod-integration #19` | Testing | Snow! Real Magic: Serene Seasons melt kept while SRM melting is off |
| `mod-integration #20` | Testing | Snow! Real Magic: hand scoop 1 layer, shovel scoop 2 layers |
| `mod-integration #21` | Testing | Snow! Real Magic: snow overlay on every snow layer |
| `mod-integration #22` | Testing | Snow! Real Magic: WTHIT names snowed blocks Snowy <Block> |
| `mod-integration #23` | Testing | Snow! Real Magic: thunder-only blizzards and ice from snow in water |
| `mod-integration #24` | Testing | Snow! Real Magic: salt melts snow faster; salt layers do not fall or give snowballs |
| `mod-integration #25` | Testing | Snow! Real Magic: right-click turns off a block's snowy look |

## 2. History

- 2026-12-01: created by the plan consolidation (owner request, chat 2026-12-01); 122 rows moved.
- 2026-12-01: second pass (owner request, chat 2026-12-01); 23 rows moved from seven plans and reports (listed in section 1).
