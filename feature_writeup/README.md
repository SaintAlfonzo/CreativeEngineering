# Feature writeups

One file per finished (or nearly finished) pack feature, for two readers: you, when you come back to
test or retune something, and Claude, at the start of a later session. Each writeup is the single
up-to-date reference for its feature. The code and config stay the source of truth for values; the
writeup explains how the pieces fit and how to prove they work.

What is still left across every writeup: one TODO row per change, with its status, work, decisions and pending tests,
in [todo/todo.csv](todo/todo.csv) (edit with `python3 tools/todo.py`; doc types in [todo/layout.md](todo/layout.md)).
New ideas go in [todo/scratchpad.md](todo/scratchpad.md) first.

Plans (since 2026-12-01): closed plans are in [plans_archive/](plans_archive/); plans written before 2026-12-01 that
still have open work are in [old_plans_need_execute/](old_plans_need_execute/README.md). Both moved unedited.

## Index

One row per feature writeup (hand-kept since 2026-12-01; status is in the TODO rows, not here). Test prefixes: every
prefix, its owner doc and the renamed ones are in
[testing/test_prefix_index.md](testing/test_prefix_index.md); a new prefix gets its row there before its first test.

| Feature | File | Test prefix |
|---|---|---|
| BlockRunner walk speed by surface | [blockrunner.md](blockrunner.md) | `BR-` |
| Tooltips | [tooltips.md](tooltips.md) | `TT-` |
| Structure tuning | [structure_tuning.md](structure_tuning.md) | `ST-` |
| Structure testing log | [00_plan.md](testing/structures/00_plan.md) | `ST-`, `LO-` |
| Structures by biome | [structures_by_biome.md](structures_by_biome.md) | none |
| Biome fits | [biome_fits.md](biome_fits.md) | none |
| Locate | [locate.md](locate.md) | `LO-` |
| Loot | [loot.md](loot.md) | `LT-` |
| Loot catalog | [loot_catalog/README.md](loot_catalog/README.md) | none |
| Food | [food.md](food.md) | `FO-` |
| Performance | [perf.md](perf.md) | `PF-` |
| Perf suite | [perf_suite.md](perf_suite.md) | `PFS-`, `G`, `C`, `W` |
| Resource pack bench | [perf_rpack.md](perf_rpack.md) | `RPB-` |
| Curios slots | [curios_slots.md](curios_slots.md) | `CS-` |
| Stepstools | [stepstool.md](stepstool.md) | `STL-` |
| Shocked, electrified blocks and Faraday gear | [electrified_blocks.md](electrified_blocks.md) | `ELB-` |
| Feature porting | [feature_porting.md](feature_porting.md) | `FP-` |
| Baby mobs | [baby_mobs.md](baby_mobs.md) | `BM-` |
| Trash slot | [trashslot.md](trashslot.md) | `TS-` |
| Fridge sort item loss | [plan.md](testing/fridge_sort/plan.md) | `FS-` |
| Deploy pipeline | [deploy.md](deploy.md) | `DP-`, `PLU-` |
| Server updates, restarts and load guard (design) | [design_server_updates.md](design_server_updates.md) | none |
| Vinery JEI pages | [vinery_jei.md](vinery_jei.md) | `VJ-` |
| Vinery | [vinery.md](vinery.md) | `VN-` |
| Food catalog | [food_catalog.md](food_catalog.md) | none |
| Food families | [food_families.md](food_families.md) | `FF-` |
| Can parity worksheet | [can_parity.md](can_parity.md) | `CP-` |
| Placeable food | [placeable_food.md](placeable_food.md) | `PL-` |
| Plantable items | [plantable.md](plantable.md) | `PT-` |
| Dyeing | [dyeing.md](dyeing.md) | `DY-` |
| Furniture storage | [furniture_storage.md](furniture_storage.md) | `NS-` |
| Creative Frames (merged framed and copycat blocks) | [creative_frames.md](creative_frames.md) | `FRM-` |
| Train hulls and boilers | [train_hulls.md](train_hulls.md) | `HUL-` |
| Placed treated sticks | [treated_sticks.md](treated_sticks.md) | `TSK-` |
| Gold panning | [gold_panning.md](gold_panning.md) | none |
| Mixed jars | [mixed_jars.md](mixed_jars.md) | `MJ-` |
| Placeable food catalog | [placeable_catalog.md](placeable_catalog.md) | none |
| Coaster model candidates | [coaster_model_candidates.md](coaster_model_candidates.md) | none |
| Oven | [oven.md](oven.md) | `OV-` |
| Remainder buffer | [remainder_buffer.md](remainder_buffer.md), [plan_remainder_buffer_old.md](old_plans_need_execute/plan_remainder_buffer_old.md) | `RB-` |
| Item merges | [item_merges.md](item_merges.md) | `MG-` |
| Texture sources | [texture_sources.md](texture_sources.md) | none |
| Texture reuse | [texture_reuse.md](texture_reuse.md) | none |
| Kitchen | [kitchen.md](kitchen.md) | `KT-` |
| Stack sizes | [stack_sizes.md](stack_sizes.md) | none |
| Exposure cameras and photographs | [exposure.md](exposure.md) | `EX-` |
| Alcohol: Brewin' and Chewin' backport | [alcohol.md](alcohol.md) | `AL-` |
| Alcohol: Vinery backport | [alcohol_part_b.md](alcohol_part_b.md) | `VB-` |
| Veggies Delight backport and implementation description | [veggies_delight.md](veggies_delight.md) | `VD-` |
| Vintage Delight backport and integration plan | [vintage_delight.md](vintage_delight.md) | `VTD-` |
| Miner's Delight merged backport | [miners_delight.md](miners_delight.md) | `MND-` |
| Creative Delight | [creative_delight.md](creative_delight.md) | `CDT- (19.2)`, `CDQ- (22.4)` |
| Creative Brewing | [creative_brewing.md](creative_brewing.md) | `CBR-` |
| Creative Brewing publish prep | [plan_cb_publish.md](old_plans_need_execute/plan_cb_publish.md), [plan_cb_polish.md](plans_archive/plan_cb_polish.md) | `SQ-DCM-`, `SQ-CBS-`, `SQ-CDFO-`, `CQ-CBS-`, `CQ-CDFO-`, `SQ-CBA-`, `CQ-CBA-`, `SQ-CBO-`, `CQ-CBO-`, `SQ-CBP-`, `CQ-CBP-`, `SQ-CDFL-` |
| Creative Atmosphere | [creative_atmosphere.md](creative_atmosphere.md); calendar [creative_calendar.md](creative_calendar.md), temperature and world physics [creative_elements.md](creative_elements.md) | `ATM-`, `SQ-CAL`, `CAL-`, `CSW-`, `BR-`, `SRM-` |
| Void air (Nether roof, below the Overworld, the End) | [void_air.md](void_air.md) | `VOID-` |
| Creative Compat | [creative_compat.md](creative_compat.md) | `SQ-CMP`, `CMP-`, `AFK-` |
| Creative Paths (Via Romana addon) | [creative_paths.md](creative_paths.md) | `CPT-` |
| Vibrant Vaults | [vibrant_vaults.md](vibrant_vaults.md) | `VBV-` |
| MCA villager inventory | [design_mca_villager_inventory.md](design_mca_villager_inventory.md) | tests `CMP-70` to `CMP-74` in creative_compat.md |
| Creative Devtools | [creative_devtools.md](creative_devtools.md) | `CDV-` |
| Structure Catalog world type | [plan_structure_catalogue.md](old_plans_need_execute/plan_structure_catalogue.md) | `SCAT-` |
| Creative Flesh | [creative_flesh.md](creative_flesh.md) | `FTH-` |
| Creative Worldgen | [creative_worldgen.md](creative_worldgen.md) | `SQ-CWG`, `CWG-` |
| Creative Loot | [creative_loot.md](creative_loot.md) | `SQ-LOOT`, `LOOT-` |
| Creative Magic | [creative_magic.md](creative_magic.md) | `SQ-CMG (tests in nether_portal.md NP-`, `recipes_magic.md RA-)` |
| Creative Equipment | [creative_equipment.md](creative_equipment.md) | `SQ-CEQ`, `CQ-CEQ` |
| Creative Engineering and Creative Common | [creative_engineering.md](creative_engineering.md) | `SQ-CEN`, `CQ-CEN`, `SQ-CC`, `SQ-CPP` |
| Creative Split | [creative_split.md](creative_split.md), [plan_owner_ids.md](old_plans_need_execute/plan_owner_ids.md), [plan_cd_namespace.md](old_plans_need_execute/plan_cd_namespace.md), [namespace_move.md](namespace_move.md), [split/README.md](split/README.md), [creative_magic.md](creative_magic.md), [creative_computers.md](creative_computers.md) | none |
| End's Delight and Ender's Delight | [ends_delight.md](ends_delight.md) | `EDL-` |
| Salt and Create: The Salt as Creative Delight repack members | [salt.md](salt.md) | `SLT-` |
| Melting | [melting.md](melting.md) | `SQ-MELT-` |
| Golden Food as a Creative Delight donor member | [golden_food.md](golden_food.md) | `GLD-` |
| Ocean's Delight and Oceanic Delight | [ocean_delight.md](ocean_delight.md) | `DA-` |
| Mineral Delight 2.9 | [mineral_delight.md](archive/mineral_delight.md) | `MIN-` |
| Roll Delight 1.3.1 | [roll_delight.md](roll_delight.md) | `ROLL-` |
| Large Meals 1.3.0 | [large_meals.md](large_meals.md) | `LGM-01..20 drafted; scratch SQ-LGM-01..10` |
| Seasonings and sauces catalog | [seasonings.md](seasonings.md) | none |
| Seasoning effects, one row per flavor | [seasoning_effects.md](seasoning_effects.md) | none |
| Barbeque's Delight 1.3.0 | [barbeques_delight.md](barbeques_delight.md) | `BBQ-` |
| Carnivore 1.5.0 | [carnivore.md](archive/carnivore.md) | `CRN-` |
| Nether's Delight 4.0 update | [nethers_delight.md](nethers_delight.md) | none |
| Farmer's Delight 1.3.4 update | [farmers_delight.md](farmers_delight.md) | none |
| Comfort vs Nourishment audit | [comfort_nourishment.md](comfort_nourishment.md) | `CNS-` |
| Rustic Delight 1.7.0 backport in Creative Delight | [rustic_delight.md](rustic_delight.md) | `RD-` |
| Fruits Delight 1.1.3 fixes on the installed 0.5.11 | [fruits_delight.md](fruits_delight.md) | `FR-` |
| Fruit reference | [fruit.md](fruit.md) | none |
| Smoothies and brain freeze | [smoothies.md](smoothies.md) | `SMO-` |
| Farmer's Respite 2.1.2 update | [farmers_respite.md](farmers_respite.md) | `RSP-` |
| Drink rules: juice, tea, latte and coffee | [creative_delight_drinks.md](creative_delight_drinks.md) | `SQ-DRK-` |
| Food and cooking batch 2026-11-02 | [plan_food_cooking_batch.md](old_plans_need_execute/plan_food_cooking_batch.md) | `SQ-FCB-` |
| Large Meals, Roll Delight and Barbeque's Delight changes 2026-11-04 | [plan_meals_rolls_bbq.md](old_plans_need_execute/plan_meals_rolls_bbq.md) | `SQ-LGM-11..14`, `SQ-ROLL-10..12`, `SQ-BBQ2-`, `CQ-BBQ2-01` |
| Display Delight 1.7.0 port | [display_delight.md](display_delight.md) | `DDP-` |
| Delightful 3.8.1 update | [delightful.md](delightful.md) | none |
| Corn Delight 1.2.11 update | [corn_delight.md](corn_delight.md) | `CORN-` |
| More Delight 26.05.20 update | [more_delight.md](more_delight.md) | none |
| Abnormals Delight 6.0.3 update | [abnormals_delight.md](abnormals_delight.md) | `ABD-` |
| Storage Delight 26.10.05 update | [storage_delight.md](storage_delight.md) | none |
| Farmer's Structures 1.0.6 donor | [farmers_structures.md](farmers_structures.md) | none |
| Sky Village addon houses | [sky_village_addons.md](sky_village_addons.md) | `SVA-` |
| devmods evaluation | [devmods_evaluation.md](devmods_evaluation.md) | none |
| Hostile Delight integration plan | [hostile_delight.md](hostile_delight.md) | `HTD-` |
| Unusual Delight overlap survey | [unusual_delight.md](unusual_delight.md) | `UD-` |
| Create: Oxidized (createoxidized) integration report | [creative_oxidation.md](creative_oxidation.md) | `OXD-` |
| Create 6 backport survey (nothing built) | [create_6.md](create_6.md) | `CSIX-` |
| Create: Waxed Up overlap and integration report (nothing built) | [create_waxed_up.md](create_waxed_up.md) | `WXU-` |
| Cuisine Delight and other cooking minigame mods: overlap and integration report (nothing built) | [cuisine_delight.md](cuisine_delight.md) | `CUD-` |
| Yuushya Modelling 2.4.1 backport report | [yuushya_modelling.md](yuushya_modelling.md) | `YMB-` |
| Flesh That Hates (flesh_that_hates) integration report | [flesh_that_hates.md](flesh_that_hates.md) | `FTH-` |
| Hearth and Harvest plan | [hearth_and_harvest.md](hearth_and_harvest.md), [plan_hearth_crow_swap.md](old_plans_need_execute/plan_hearth_crow_swap.md) | `HNH-` |
| Create: Power Grid overlap, port and integration report | [power_grid.md](power_grid.md) | `PWG-` |
| Cold Sweat (cold_sweat) overlap and integration report | [cold_sweat.md](cold_sweat.md) | `CSW-` |
| Frostbitten Backport (frostbittenbackport): Minecraft 26.4 backports | [frostbitten_backport.md](frostbitten_backport.md) | `FBB-` |
| Energy basic mode | [energy_basic.md](energy_basic.md) | none |
| Energy advanced mode | [energy_advanced.md](energy_advanced.md) | `(tests in power_grid.md PWG-)` |
| Cozy's Improved Cats and Domestication Innovation overlap and integration report | [cozy_cats.md](cozy_cats.md) | `CIC-` |
| Pets: beds that revive, Wayward Lantern safety net, cat sleep and morning gifts, mount beds, pet card | [pets.md](pets.md) | `PETS-` |
| Extra Delight overlap and integration report | [extra_delight.md](extra_delight.md) | `EXD-` |
| Fungi Delight backport | [fungi_delight.md](fungi_delight.md) | `FGD-` |
| Storage audit | [storage_audit.md](storage_audit.md) | none |
| Backpack skins | [backpack_skins.md](backpack_skins.md) | `BP-` |
| Lunchboxes | [lunchboxes.md](lunchboxes.md) | `LB-` |
| Raspberry Pie | [raspberry_pie.md](raspberry_pie.md) | `RPI-` |
| Unused textures | [unused_textures.md](unused_textures.md) | none |
| Crops | [crops.md](crops.md) | `CR-` |
| Crop yields | [crop_yields.md](crop_yields.md), [plan_crop_yields_wave2.md](old_plans_need_execute/plan_crop_yields_wave2.md) | `SY-` |
| Crops by biome | [crops_by_biome.md](crops_by_biome.md) | none |
| Crop growth seasons audit | [crop_seasons_audit.md](crop_seasons_audit.md) | none |
| Botany Pots | [botany_pots.md](botany_pots.md) | `BOT-` |
| Wild flowers | [flowers.md](flowers.md) | `FL-` |
| Flowers by biome | [flowers_by_biome.md](flowers_by_biome.md) | none |
| Flower pots and planters | [flower_pots.md](flower_pots.md), [flower_pots_matrix.md](flower_pots_matrix.md) | `POT-` |
| Weather: season types for Serene Seasons | [weather.md](weather.md) | `WE-` |
| Weather by biome | [weather_by_biome.md](weather_by_biome.md) | none |
| Time system | [time.md](time.md) | `TI-` |
| Advancements switched off | [advancements.md](advancements.md) | `AV-` |
| Player changelog | [changelog.md](changelog.md) | `CL-` |
| Loading screen tips | [loading_tips.md](loading_tips.md), [plan_creative_tips.md](old_plans_need_execute/plan_creative_tips.md), [plan_loading_tips_screens.md](old_plans_need_execute/plan_loading_tips_screens.md), [loading_tips_audit.md](loading_tips_audit.md) | `LTP-` |
| Toasts | [toasts.md](toasts.md) | `TO-` |
| Creative Labels: sticky notes and labels as face paper | [sticky_notes.md](sticky_notes.md) | `SN-` |
| Names | [names.md](names.md) | `NM-` |
| JEI coverage gaps | [jei_coverage.md](jei_coverage.md) | `JC-` |
| JEI world-interaction tabs | [jei_world_tabs.md](jei_world_tabs.md) | `JW-` |
| Wandering Trader + Wandering Winemaker | [wandering_trader.md](wandering_trader.md) | `WT-` |
| Trade sync | [trade_sync.md](trade_sync.md) | `TS-` |
| Wandering Trader catalog | [wandering_trader_catalog.md](wandering_trader_catalog.md) | none |
| Shields | [shields.md](shields.md) | `SH-` |
| Armor and tool effects | [armor_effects.md](armor_effects.md) | `AE-` |
| Gear tuning | [gear_tuning.md](gear_tuning.md) | `GR-` |
| Potions and brewing | [potions.md](potions.md) | `PO-` |
| Potion buckets and tipped arrows | [potion_buckets.md](potion_buckets.md) | `PB-` |
| Effects | [effects.md](effects.md) | `EF-` |
| Enchantment power | [enchant_power.md](enchant_power.md) | `EP-` |
| Wise Oak | [wise_oak.md](wise_oak.md) | `WO-` |
| Visceral Heap | [visceral_heap.md](visceral_heap.md) | `VH-` |
| Archery and bullets | [archery.md](archery.md) | `AR-` |
| Pack tooling | [pack_tooling.md](pack_tooling.md) | `TL-` |
| Client capture | [client_capture.md](client_capture.md) | `CC-` |
| WTHIT lines | [wthit_lines.md](wthit_lines.md) | `WL-` |
| Nether portal ignition | [nether_portal.md](nether_portal.md) | `NP-` |
| Portals | [immersive_portals.md](immersive_portals.md) | `PRT-` |
| Mob and block tweaks | [mob_block_tweaks.md](mob_block_tweaks.md) | `MT-` |
| Vine shearing | [vine_shearing.md](vine_shearing.md) | `VS-` |
| Immersive Paintings | [immersive_paintings.md](immersive_paintings.md) | `PA-` |
| JEI ordering | [jei_ordering.md](jei_ordering.md) | `JO-` |
| JEI craftable-first port map | [jei_craftable_first_port.md](jei_craftable_first_port.md) | none |
| Loot table islands | [loot_islands.md](loot_islands.md) | none |
| Loot tuning system | [loot_tiers.md](loot_tiers.md) | none |
| Nests and egg crates | [nests.md](nests.md) | `NE-` |
| Mooblooms | [mooblooms.md](mooblooms.md) | `MB-` |
| Mob spawns by biome | [mob_spawns.md](mob_spawns.md) | `MS-` |
| Animal breeding item and bee flower audit | [breeding_audit.md](breeding_audit.md) | `SQ-BREED-` |
| Bee nests | [bee_nests.md](bee_nests.md) | `BN-` |
| Bee nests by biome | [bee_nests_by_biome.md](bee_nests_by_biome.md) | none |
| Spawns by biome | [spawns_by_biome.md](spawns_by_biome.md) | none |
| Monkeys and apes | [monkeys.md](monkeys.md) | none |
| Terrain adaptation scan | [terrain_adaptation_scan.md](terrain_adaptation_scan.md) | none |
| Engineering | [engineering.md](engineering.md) | `EN-` |
| Item physics | [item_physics.md](item_physics.md) | `IP-` |
| Biome tuning | [biome_tuning.md](biome_tuning.md) | `WG-` |
| Nether blocks in Overworld generation | [nether_worldgen.md](nether_worldgen.md) | `NW-` |
| Nether worldgen scan | [nether_worldgen_scan.md](nether_worldgen_scan.md) | none |
| Nether blocks in Overworld structures | [nether_blocks_scan.md](nether_blocks_scan.md) | none |
| Nether block swaps | [nether_swaps.md](nether_swaps.md) | `ST-` |
| Meat blocks | [meat_blocks.md](meat_blocks.md) | `ST-` |
| Wood mismatch | [wood_mismatch.md](wood_mismatch.md) | none |
| Pack hygiene | [pack_hygiene.md](pack_hygiene.md) | `PH-` |
| Design rules | [design_rules.md](design_rules.md) | `DR-` |
| Privacy rules | [privacy.md](privacy.md) | `PRV-` |
| Fixes and compat | [fixes_compat.md](fixes_compat.md) | `FX-` |
| Third-party bug fixes | [thirdparty_fixes.md](thirdparty_fixes.md) | `SQ-TPF`, `CQ-TPF` |
| Jar handle leak | [jar_handle_leak.md](jar_handle_leak.md) | `CQ-FDR-` |
| Log warnings | [log_warnings.md](log_warnings.md), [log_warnings_lists.md](log_warnings_lists.md) | `LW-` |
| Cans | [cans.md](cans.md) | `CN-` |
| Composting | [composting.md](composting.md) | `CM-` |
| Camera bags | [camera_bags.md](camera_bags.md) | `CB-` |
| TNT shrapnel | [tnt_shrapnel.md](tnt_shrapnel.md) | `TN-` |
| Engineering recipes | [recipes_engineering.md](recipes_engineering.md) | `RE-` |
| Metal recipes | [recipes_metal.md](recipes_metal.md) | `RM-` |
| Wood recipes | [recipes_wood.md](recipes_wood.md) | `RW-` |
| Cooking recipes | [recipes_cooking.md](recipes_cooking.md) | `RC-` |
| Magic recipes | [recipes_magic.md](recipes_magic.md) | `RA-` |
| Recipe progression hub | [recipe_progression.md](recipe_progression.md) | `RP-` |
| Bugfix run from the 2026-11-11 to 2026-11-14 scratch runs | [plan_bugfix_1114.md](old_plans_need_execute/plan_bugfix_1114.md) | `rows named in the plan` |
| Rules violation fix plan | [plan_rules_fixes.md](old_plans_need_execute/plan_rules_fixes.md), [test_prefix_index.md](testing/test_prefix_index.md) | `SQ-RFX`, `CQ-RFX`, `RFX-` |
| Process review and overhaul plan | [process_review.md](process_review.md), [plan_process_overhaul.md](old_plans_need_execute/plan_process_overhaul.md) | `PROC-` |
| Random-tick audit | [random_tick_audit.md](random_tick_audit.md) | none |
| Unassigned queue sections | [features_audit_2026-11-16.md](status/features_audit_2026-11-16.md) | none |
| Glass shards | [glass_shards.md](glass_shards.md) | `GSH-` |
| Texture Tools | [texture_tools.md](texture_tools.md) | none |
| Farming for Blockheads Shipping Bin port and integration report | [farming_for_blockheads.md](farming_for_blockheads.md) | `SHB-` |
| Snow! Real Magic integration report | [snow_real_magic.md](snow_real_magic.md) | `SRM-` |

## Release plans

| Release | File | Status |
|---|---|---|
| 1.0.3: deploy install/update modes, server performance report, render desync, item-loss monitor, trash slot, join protection; plus everything else added during development (section 0.1) | [plan_1.0.3.md](plans_archive/plan_1.0.3.md) | DEPLOYED 2026-10-02 (server + clients) |
| 1.0.4: fixes for the 1.0.3 join kick and client crash, camera bags moved to Exposure Extras, crop parity, per-hoe harvest areas, dyeable canned golem, new mods, data refresh | [plan_1.0.4.md](plans_archive/plan_1.0.4.md) | DEPLOYED 2026-10-04 (server + clients) |
| 1.0.5: Incubation Additions (emu/duck/goose nests), More Mooblooms, stack size policy, generated cans, wild flowers, bee nests, mob spawn tuning, season types, water fill, terrain adaptation, meta structures, biome fits, shield gates, tooltip/JEI fixes, new mods (Cool Rain, Pretty Rain, MEED, Breedable Killer Rabbit) | [plan_1.0.5.md](plans_archive/plan_1.0.5.md) | never deployed: folded whole into 1.0.6 |
| 1.0.6: all of 1.0.5, seasons snow line / cold type / permanent skylands seasons, can parity, Immersive Paintings variants, 23 new mods; **structure tuning 7.1 to 7.4 shipped INCOMPLETE** (built, scratch test run partly done, open bugs listed) | [plan_1.0.6.md](plans_archive/plan_1.0.6.md) | DEPLOYED 2026-10-14 (server + clients) |
| 1.0.7: structure and locate fixes from the scratch run, Quark sort fix, remainder buffer, the oven, JEI ordering steps 1 to 3, Vinery port `-01` (replaces 1.3.10), Brewin port `-01` (beside the 2.0 jar), Exposure `-04`, Create: The Salt, Storage Labels | [plan_1.0.7.md](plans_archive/plan_1.0.7.md) | DEPLOYED 2026-10-18 (server + clients); plan written after the fact 2026-10-19 |
| 1.0.8: time master, advancements off, Brewin port `-02` (replaces both 1.0.7 jars) and Vinery port `-02` with the third change lists, baking update (37 oven recipes, hammered bakeware, cornmeal), coaster placeables | [plan_1.0.8.md](plans_archive/plan_1.0.8.md) | DEPLOYED 2026-10-19 10:20 (server + clients; restaged 10:06 with the dedicated-server boot fix and the scratch-run worldgen fixes); server time preset still open (TODO `pack/release #2`) |
| 1.0.9: bug fixes from the old TODO section 3 (oven JEI [+], NEA loot enchantments, felsic shield config, air brake config, two class-load crashes, potion bucket tooltip, recipe and dict fixes), rsec removed, duplicate-jar preflight, nether blocks in Overworld generation, biome rarity floor, Quark spire teleport hook, earth fill on water + camp plinths + `avoidCoasts`; ports `-03` set | [plan_1.0.9.md](plans_archive/plan_1.0.9.md) | DEPLOYED 2026-10-19 15:54 (server + clients); fix checks in game: TODO `pack/release #4` |
| 1.1.01: player changelog, Brewing Update (every change since 1.0.9; notes in `changelog/1.1.01.md`) | [deploy log](../deploy/DEPLOY_LOG.md) | DEPLOYED 2026-10-22 22:39 (server + clients) |
| 1.1.02: Vintage Delight, Veggies Delight and Fungi Delight ports, mooshroom breeding, Sky Structures, spawn and worldgen tuning (notes in `changelog/1.1.02.md`); **does not load** (Vintage placed features), hotfix 1.1.03 built and installed 2026-10-26, not yet staged | [deploy log](../deploy/DEPLOY_LOG.md) | DEPLOYED 2026-10-23 (server + clients; time not recorded) |
| 1.1.03: Vintage load hotfix, Creative Delight member jars, Corn / Miner's / Veggies / Vintage additions and fixes, golden goose egg, patcherMod 1.1.03 (working notes in `kubejs/assets/creativecommon/changelog/unreleased.md`) | [deploy log](../deploy/DEPLOY_LOG.md) | NOT STAGED: all jars built and installed 2026-10-26, game not started since 2026-10-24; boot check `SQ-VP-00` first (TODO `pack/release`) |

## Plans and reference docs

Docs with no index row of their own: batch plans that span features, and plans, audits and reports of one feature.
Status is in each doc's header and in the TODO rows, not here.

| Doc | File | Feature |
|---|---|---|
| Server world: seed preview, seed trial, pregeneration, Distant Horizons on the server (plan, 2026-12-30) | [plan_server_world.md](plan_server_world.md), [decisions](plan_server_world_decisions.md) | nothing built |
| Seed preview tool (build plan with pictures, 2026-12-30) | [plan_seed_preview.md](plan_seed_preview.md), [decisions](plan_seed_preview_decisions.md) | nothing built |
| Rivers and streams that follow the ground (plan with maps and mod research, 2026-12-31) | [plan_rivers.md](plan_rivers.md), [decisions](plan_rivers_decisions.md) | nothing built |
| Continents: size, distance, offset for the chosen seed (plan with previews, 2026-12-30) | [plan_continents.md](plan_continents.md), [decisions](plan_continents_decisions.md) | nothing built |
| Structure placement: maps and tuning (plan with trial maps, 2026-12-31) | [plan_structure_placement.md](plan_structure_placement.md), [decisions](plan_structure_placement_decisions.md) | map tool built (`tools/structure_map.py`), nothing in the pack changed; settlements on hold |
| Distant Horizons threads and generator plans, test plan (2026-12-27; pinned, high priority, 1.4.0) | [plan_dh_threads.md](plan_dh_threads.md) | [perf.md](perf.md) 21 |
| Batch plan: pre-scratch fix pass (2026-11-02) | [plan_prescratch_fixes.md](old_plans_need_execute/plan_prescratch_fixes.md) | several |
| Batch plan: fixes from the 2026-11-02/03 scratch runs | [plan_scratch_bugfix_1103.md](old_plans_need_execute/plan_scratch_bugfix_1103.md) | several |
| Batch plan: farming, cooking and homesteading (2026-11-07) | [plan_farming_cooking_batch.md](old_plans_need_execute/plan_farming_cooking_batch.md) | several |
| Batch plan: after scratch run r1115 | [plan_post_scratch_1115.md](old_plans_need_execute/plan_post_scratch_1115.md) | several |
| Batch plan: small fixes (2026-11-16) | [plan_small_fixes_1116.md](old_plans_need_execute/plan_small_fixes_1116.md) | several |
| Scratch testing expansion (inventory, hurdles, proposals) | [plan_scratch_testing_expansion.md](old_plans_need_execute/plan_scratch_testing_expansion.md) | [client_capture.md](client_capture.md) |
| Batch plan: fixes from the 2026-12-12 and 2026-12-13 scratch runs | [plan_scratch_fixes_1213.md](plan_scratch_fixes_1213.md) | several |
| Bug session plan 2026-12-16: open bugs, lowest effort first, rulings R1 to R13 | [plan_bug_session_1216.md](plan_bug_session_1216.md) | several |
| BlockRunner audit | [plan_blockrunner_audit.md](old_plans_need_execute/plan_blockrunner_audit.md) | [blockrunner.md](blockrunner.md) |
| Pass-through blocks | [plan_passthrough.md](plans_archive/plan_passthrough.md) | [blockrunner.md](blockrunner.md) |
| Pass-through rework after r1115 | [plan_post_scratch_1115b.md](old_plans_need_execute/plan_post_scratch_1115b.md) | [blockrunner.md](blockrunner.md) |
| Animal breeding item audit | [plan_breeding_audit.md](old_plans_need_execute/plan_breeding_audit.md) | [breeding_audit.md](breeding_audit.md) |
| Creative Delight execution plan (2026-11-02) | [plan_creative_delight.md](old_plans_need_execute/plan_creative_delight.md) | [creative_delight.md](creative_delight.md) |
| Rustic Delight baked into its member | [plan_rustic_fold_in.md](old_plans_need_execute/plan_rustic_fold_in.md) | [rustic_delight.md](rustic_delight.md) |
| Extra Delight texture comparison | [extra_delight_textures.md](extra_delight_textures.md) | [extra_delight.md](extra_delight.md) |
| Flesh recipes | [plan_flesh_recipes.md](old_plans_need_execute/plan_flesh_recipes.md) | [visceral_heap.md](visceral_heap.md) |
| Dated fixes | [plan_dated_fixes.md](plan_dated_fixes.md) | rows named in the plan |
| Food and farming | [plan_food_farming.md](plan_food_farming.md) | [creative_delight.md](creative_delight.md) |
| Creative Atmosphere (temperature, Cold Sweat, snow, seasons, weather, physics) | [plan_creative_atmosphere.md](plan_creative_atmosphere.md) | [cold_sweat.md](cold_sweat.md), [snow_real_magic.md](snow_real_magic.md) |
| Raspberry Pie | [plan_raspberry_pie.md](plan_raspberry_pie.md) | [raspberry_pie.md](raspberry_pie.md) |
| Creative Flesh | [plan_flesh_2.md](plan_flesh_2.md) | [flesh_that_hates.md](flesh_that_hates.md) |
| Visceral Heap | [plan_visceral_heap.md](old_plans_need_execute/plan_visceral_heap.md) | [visceral_heap.md](visceral_heap.md) |
| Hearth and Harvest: crow and salt lick (crow part superseded) | [plan_hearth_crow_salt.md](old_plans_need_execute/plan_hearth_crow_salt.md) | [hearth_and_harvest.md](hearth_and_harvest.md) |
| Food Dictionary and Diet Tracker | [food_dictionary.md](food_dictionary.md) | [food.md](food.md) |
| Item physics family audit | [item_physics_audit.md](item_physics_audit.md) | [item_physics.md](item_physics.md) |
| Loading screen tips, by pack | [loading_tips_list.md](loading_tips_list.md) | [loading_tips.md](loading_tips.md) |
| Custom JEI tab tweaks | [plan_jei_tab_tweaks.md](old_plans_need_execute/plan_jei_tab_tweaks.md) | [jei_world_tabs.md](jei_world_tabs.md) |
| Immersive Portals changes | [plan_portal_changes.md](old_plans_need_execute/plan_portal_changes.md) | [immersive_portals.md](immersive_portals.md) |
| Portal Gun fixes and portal color dyeing | [plan_portal_gun.md](old_plans_need_execute/plan_portal_gun.md) | [immersive_portals.md](immersive_portals.md) |
| Create: Power Grid backport, plan per phase | [plan_power_grid.md](old_plans_need_execute/plan_power_grid.md) | [power_grid.md](power_grid.md) |
| Worldgen edit plan (2026-11-01) | [plan_worldgen_edit.md](old_plans_need_execute/plan_worldgen_edit.md) | [creative_worldgen.md](creative_worldgen.md) |
| Structure Catalog: family map and its preview | [structure_catalogue_map.md](structure_catalogue_map.md), [structure_catalogue_map_preview.md](structure_catalogue_map_preview.md) | [plan_structure_catalogue.md](old_plans_need_execute/plan_structure_catalogue.md) |
| Comment rewrites for owner review | [history_extract_review.md](history_extract_review.md) | [plan_rules_fixes.md](old_plans_need_execute/plan_rules_fixes.md) |
| Namespace report (generated) | [namespace_report.md](namespace_report.md) | [plan_rules_fixes.md](old_plans_need_execute/plan_rules_fixes.md) |

## Backlog: the rest of the pack, one small chunk at a time

All 21 rows written as of 2026-10-18; each row links its writeup and the index above has a row for each. New
chunks go here as they come up: one writeup-sized chunk per line, prefixes are proposals.

| # | Chunk | Covers | Prefix |
|---|---|---|---|
| 1 | ~~Shields~~ | done: [shields.md](shields.md) | `SH-` |
| 2 | ~~Armor and tool effects~~ | done: [armor_effects.md](armor_effects.md) | `AE-` |
| 3 | ~~Gear tuning~~ | done: [gear_tuning.md](gear_tuning.md) | `GR-` |
| 4 | ~~Potions and brewing~~ | done: [potions.md](potions.md) | `PO-` |
| 5 | ~~Potion buckets and tipped arrows~~ | done: [potion_buckets.md](potion_buckets.md) | `PB-` |
| 6 | ~~Engineering recipes~~ | done: [engineering.md](engineering.md) | `EN-` |
| 7 | ~~Item physics~~ | done: [item_physics.md](item_physics.md) | `IP-` |
| 8 | ~~Loot~~ | done: [loot.md](loot.md) | `LT-` |
| 9 | ~~Biome tuning~~ | done: [biome_tuning.md](biome_tuning.md) | `WG-` |
| 10 | ~~Fixes and compat~~ | done: [fixes_compat.md](fixes_compat.md) | `FX-` |
| 11 | ~~Pack tooling~~ | done: [pack_tooling.md](pack_tooling.md) | `TL-` |
| 12 | ~~Nests~~ | done: [nests.md](nests.md) | `NE-` |
| 13 | ~~Cans~~ | done: [cans.md](cans.md) | `CN-` |
| 14 | ~~Composting~~ | done: [composting.md](composting.md) | `CM-` |
| 15 | ~~Camera bags~~ | done: [camera_bags.md](camera_bags.md) | `CB-` |
| 16 | ~~WTHIT lines~~ | done: [wthit_lines.md](wthit_lines.md) | `WL-` |
| 17 | ~~TNT shrapnel~~ | done: [tnt_shrapnel.md](tnt_shrapnel.md) | `TN-` |
| 18 | ~~Nether portal ignition~~ | done: [nether_portal.md](nether_portal.md) | `NP-` |
| 19 | ~~Mob and block tweaks~~ | done: [mob_block_tweaks.md](mob_block_tweaks.md) | `MT-` |
| 20 | ~~Recipe progression~~ | done: hub [recipe_progression.md](recipe_progression.md), per folder [recipes_engineering.md](recipes_engineering.md), [recipes_metal.md](recipes_metal.md), [recipes_wood.md](recipes_wood.md), [recipes_cooking.md](recipes_cooking.md), [recipes_magic.md](recipes_magic.md) | `RP-` (`RE-`, `RM-`, `RW-`, `RC-`, `RA-`) |
| 21 | ~~Archery and bullets~~ | done: [archery.md](archery.md) | `AR-` |

## Layout every writeup follows

0. **At a glance**: status per part, the files to open, the config knobs. Read this first.
1. **Overview**: what the feature (or the underlying mod) does out of the box.
2. **Reference**: the values and tags, with examples.
3. **What the pack changes**: each customization, how it's wired and why it was done that way.
4. **Limits and decisions**: known gaps and the options that were rejected, with reasons, so they don't get re-proposed.
5. **File map**
6. **Offline checks**: what can be verified without launching the game.
7. **In-game test suite**: numbered tests (`PREFIX-NN`) with setup, action and expected result.
8. **History**: dated changes.

## Reporting test results

Tick the box in the file, or just tell Claude the ID and what happened. For example:
`BR-12 fail: extended plain piston head still slows me`. Claude updates the checkboxes, the status
block and the History section, and sets the TODO row's status with `python3 tools/todo.py set ID status=...`. The
feature status words (VERIFIED, DEPLOYED, BUILT) and their generated index were removed 2026-12-01: a row's status is
the only status.

## Keeping them current

A change is a TODO row (status and log written with `tools/todo.py`). The writeup (values, file map, new or retired
tests (retire an ID rather than renumbering it) and a History line) is updated when the plan finishes or reaches a
milestone, or when a feature outside a plan finishes. A new writeup gets a row in the Index above. Tooltip changes always go in
[tooltips.md](tooltips.md), with a cross-link from the feature they belong to. Memory entries stay short and
point here instead of repeating the details.
