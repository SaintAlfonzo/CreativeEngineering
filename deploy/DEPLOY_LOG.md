# Deploy log

Every version staged by `tools/build_deploy.py`, newest first. Each entry lists what changed since the
version before it and which files the other machines must delete. The full file list of a version is in
`history/<version>.json`.

<!-- deploy:1.3.0 -->
## 1.3.0 - 2026-12-01 23:49

- Minecraft 1.19.2, Forge 43.3.9
- Commit: 8ce5436ac
- Since: 1.2.02
- Deployed: server, client 2026-12-02 00:13; server, client 2026-12-04 12:53
- Contents: 381 server+client mods, 43 client-only mods, 29 resource pack files, 16 shader pack files
- Payload: update from 1.2.02, config functional: 402 files, 61.8 MB (mods 27, kubejs 314, config 40, defaultconfigs 3, resourcepacks 1, blockheads_upstream 1, server 3, world_serverconfig 13)
- Notes: Pack 1.3.0: major update from 1.2.02; content freeze ships what is built; open bugs and publish errors move to 1.3.1.
- Built with warnings:
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 9: bullet is 1128 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 20: bullet is 360 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 27: bullet is 301 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 29: bullet is 326 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 38: bullet is 567 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 46: bullet is 956 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 55: bullet is 951 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 61: bullet is 327 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 66: bullet is 859 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 73: bullet is 345 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 81: bullet is 367 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 105: bullet is 371 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 115: bullet is 640 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 123: bullet is 700 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 181: bullet is 396 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 213: bullet is 1090 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 226: bullet is 501 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 240: bullet is 399 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 281: bullet is 839 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 305: bullet is 390 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 317: bullet is 465 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 501: bullet is 426 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 542: bullet is 451 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 547: bullet is 452 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 633: bullet is 430 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 21: bullet is 484 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 30: bullet is 306 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 33: bullet is 404 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 63: bullet is 425 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 76: bullet is 437 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 95: bullet is 358 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 110: bullet is 593 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 116: bullet is 453 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 124: bullet is 386 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 132: bullet is 427 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 139: bullet is 360 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 146: bullet is 497 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 198: bullet is 458 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 201: bullet is 331 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 203: bullet is 484 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 206: bullet is 412 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 214: bullet is 362 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 230: bullet is 316 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 273: bullet is 726 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 291: bullet is 483 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 304: bullet is 325 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 305: bullet is 491 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 349: bullet is 320 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 384: bullet is 447 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.03.md: line 49: bullet is 437 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.03.md: line 58: bullet is 317 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.03.md: line 64: bullet is 542 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.03.md: line 264: bullet is 614 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.04.md: line 66: bullet is 394 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.2.02.md: line 190: bullet is 880 characters (over 300: split it or use a sub-bullet)
  - check_all: WARN  changelog_lint           NG kubejs/assets/creativecommon/changelog/1.0.0.md: line 9: bullet is 1128 characters (over 300: split it or use a sub-bullet)
  - check_all: WARN  changelog_lint           NG kubejs/assets/creativecommon/changelog/1.0.0.md: line 20: bullet is 360 characters (over 300: split it or use a sub-bullet)
  - check_all: WARN  changelog_lint           NG kubejs/assets/creativecommon/changelog/1.0.0.md: line 27: bullet is 301 characters (over 300: split it or use a sub-bullet)
  - check_all: WARN  changelog_lint           NG kubejs/assets/creativecommon/changelog/1.0.0.md: line 29: bullet is 326 characters (over 300: split it or use a sub-bullet)
  - check_all: WARN  changelog_lint           NG kubejs/assets/creativecommon/changelog/1.0.0.md: line 38: bullet is 567 characters (over 300: split it or use a sub-bullet)
  - check_all: WARN  cleanup                  todo_in_progress_days: 26 (limit 0 rows over 30 days; an In Progress row untouched this long has stalled or is done): baking/baked-goods #4, baking/baked-goods 
  - check_all: WARN  cleanup                  todo_testing_passed: 1 (limit 0.0; Testing rows whose tiers all passed should be Complete): creativecommon/publish #5
  - check_all: WARN  cleanup                  todo_details_status_words: 125 (limit 0.0; status and install words belong in the row log (P3.5 item 6)): alcohol/brewinport #1, alcohol/vineryport #1, alcohol/
  - check_all: WARN  cleanup                  agent_notes_status_words: 1 (limit 0.0; status lives in the repo docs; a note with status words is stale): status_pass_2026-11-16.md
  - check_all: WARN  cleanup                  plans_all_complete_open: 1 (limit 0.0; a plan whose rows are all Complete is closed): snow_real_magic.md
  - check_all: WARN  test_changelog           NG kubejs/assets/creativecommon/changelog/1.0.0.md: line 9: bullet is 1128 characters (over 300: split it or use a sub-bullet)
  - check_all: WARN  test_changelog           NG kubejs/assets/creativecommon/changelog/1.0.0.md: line 20: bullet is 360 characters (over 300: split it or use a sub-bullet)
  - check_all: WARN  test_changelog           NG kubejs/assets/creativecommon/changelog/1.0.0.md: line 27: bullet is 301 characters (over 300: split it or use a sub-bullet)
  - check_all: WARN  test_changelog           NG kubejs/assets/creativecommon/changelog/1.0.0.md: line 29: bullet is 326 characters (over 300: split it or use a sub-bullet)
  - check_all: WARN  test_changelog           NG kubejs/assets/creativecommon/changelog/1.0.0.md: line 38: bullet is 567 characters (over 300: split it or use a sub-bullet)
  - check_all: KNOWN test_crop_growth           2.0  Hops vine has no crop growth rule; tracked as largecontent/mod-additions #64 (WTHIT growth line)

### Changes

Mods added (14):

- Biomancy 2.3.2.0 `biomancy-forge-1.19.2-2.3.2.0.jar` (both)
- Biomes O' Plenty 1.19.2-17.1.2.544 `BiomesOPlenty-1.19.2-17.1.2.544.jar` (both)
- Chest Bubbles Revived chestbubblesrevived-forge-1.19.2-1.0.4 `chestbubblesrevived-forge-1.19.2-1.0.4.jar` (both)
- creativeflesh `creativeflesh-1.0.0.jar` (both)
- creativelabels `creativeLabels-1.0.1.jar` (both)
- creativeloot `creativeloot-1.0.0.jar` (both)
- Debugify Reforged [Forge 1.19.2] 1.1.0 `debugify-1.1.0-forge-1.19.2.jar` (both)
- KleeSlabs `kleeslabs-forge-1.19.2-12.3.0.jar` (both)
- NC's Revive 1.19-1.2-RELEASE `numarevive-1.19-1.2-RELEASE.jar` (both)
- Packet Fixer 3.3.2 `packetfixer-3.3.2-1.18-1.20.4-merged.jar` (both)
- Pretty Beaches `prettybeaches-forge-1.19-8.0.0.jar` (both)
- SCP-610, Flesh that Hates 1.0.0 `FleshThatHates-forge-1.19.2-1.0.1.jar` (both)
- Snow! Real Magic! ⛄ (Neo/Forge) 6.5.4 `SnowRealMagic-1.19.2-forge-6.5.4.jar` (both)
- solraspberrypie `solRaspberryPie-1.0.0.jar` (both)

Mods updated (13):

- creativebrewing: `creativebrewing-1.0.0.jar` -> `creativebrewing-1.0.0.jar`
- creativecalendar: `creativecalendar-1.0.0.jar` -> `creativecalendar-1.0.0.jar`
- creativecommon: `creativecommon-1.1.0.jar` -> `creativecommon-1.3.0.jar`
- creativecompat: `creativecompat-1.0.0.jar` -> `creativecompat-1.0.0.jar`
- creativedelight: `creativedelight-1.1.0.jar` -> `creativedelight-1.1.0.jar`
- creativeengineering: `creativeengineering-2.0.0.jar` -> `creativeengineering-2.0.0.jar`
- creativeequipment: `creativeequipment-1.0.0.jar` -> `creativeequipment-1.0.0.jar`
- creativemagic: `creativemagic-1.0.0.jar` -> `creativemagic-1.0.0.jar`
- creativeworldgen: `creativeworldgen-1.0.0.jar` -> `creativeworldgen-1.0.0.jar`
- exposure: `exposureBackport-1.9.19-ce-19.2-04.jar` -> `exposureBackport-1.9.19-ce-19.2-04.jar`
- storagedelight: `repackedStorage-25.12.09-1.19-forge-ce-19.2-01.jar` -> `repackedStorage-25.12.09-1.19-forge-ce-19.2-03.jar`
- tempad: `backportedTempad-3.0.4-ce-19.2-01.jar` -> `backportedTempad-3.0.4-ce-19.2-01.jar`
- yuushya_modelling: `yuushya-modelling-1.19.2-forge-2.2.0.jar` -> `backportedYuushyaModelling-2.4.1-ce-19.2-02.jar`

Mods removed (3):

- Create: Oxidized 0.1.1 `create_oxidized-1.19.2-0.1.1.jar` (was both)
- creative_labels `creativeLabels-1.0.1.jar` (was both)
- Spice of Life: Apple Pie Edition `solapplepie-1.19.2-2.2.0.jar` (was both)

<details><summary>kubejs/: 182 added, 132 changed, 110 removed</summary>

*added (182)*

- `assets/creativecommon/changelog/1.3.0.md`
- `assets/creativedelight/models/item/netherite_lunchbox.json`
- `assets/creativedelight/textures/entity/canned_golem/` (15 files)
- `assets/creativeengineering/kubejs/engineering/jei_info.js`
- `assets/creativeflesh/kubejs/enchantment_text.js`
- `assets/creativetips/loading_tips/tips.json`
- `assets/hostiledelight/textures/items/rotten_pie.png`
- `assets/solraspberrypie/lang/en_us.json`
- `data/creativecompat/paintings/minecraft/` (60 files)
- `data/creativecompat/recipes/botanypots/crop/` (39 files)
- `data/creativecompat/tags/items/botany_pots/end_only.json`
- `data/creativecompat/tags/items/botany_pots/nether_only.json`
- `data/creativecompat/tags/items/physics/lava_sinks.json`
- `data/creativecompat/tags/items/physics/family/` (24 files)
- `data/creativeflesh/kubejs/alexsmobs.js`
- `data/creativeflesh/kubejs/flesh_slices.js`
- `data/creativelabels/kubejs/other/creative_labels.js`
- `data/creativeworldgen/tags/worldgen/biome/wise_oak_biomes.json`
- `data/eugene/functions/check.mcfunction`
- `data/immersive_weathering/block_growths/block_snowcover.json`
- `data/moonlight/moonlight/soft_fluids/beetroot_soup.json`
- `data/moonlight/moonlight/soft_fluids/mushroom_stew.json`
- `data/moonlight/moonlight/soft_fluids/rabbit_stew.json`
- `data/moonlight/moonlight/soft_fluids/suspicious_stew.json`
- `data/mysticaloaktree/forge/biome_modifier/wise_oak.json`
- `data/neapolitan/worldgen/placed_feature/patch_adzuki_sprouts.json`
- `data/supplementaries/moonlight/soft_fluids/baked_cod_stew.json`
- `data/supplementaries/moonlight/soft_fluids/beef_stew.json`
- `data/supplementaries/moonlight/soft_fluids/chicken_soup.json`
- `data/supplementaries/moonlight/soft_fluids/fish_stew.json`
- `data/supplementaries/moonlight/soft_fluids/pumpkin_soup.json`
- `data/supplementaries/moonlight/soft_fluids/sopa_de_macaco.json`
- `data/supplementaries/moonlight/soft_fluids/vegetable_soup.json`
- `generation_scripts/worldgen/misc_block_swaps.json`
- `server_scripts/economy/coin.js`
- `server_scripts/other/dead_recipe_removal.js`
- `server_scripts/other/feature_ports.js`
- `server_scripts/other/flowers.js`
- `server_scripts/other/misc_mods.js`
- `server_scripts/other/power_grid.js`
- `server_scripts/other/starter_kit.js`
- `server_scripts/other/storage_delight.js`
- `server_scripts/tags/animal_tags.js`
- `server_scripts/tags/flower_tags.js`
- `server_scripts/tags/removed_item_tags.js`
- `startup_scripts/removed/item_merges.js`
- `startup_scripts/removed/removed_items.js`
- `startup_scripts/removed/removed_woods.js`

*changed (132)*

- `assets/creativecommon/jei_world/jar_interaction/generated.json`
- `assets/creativecommon/jei_world/jar_storage/generated.json`
- `assets/creativeengineering/lang/en_us.json`
- `assets/displaydelight/lang/en_us.json`
- `assets/kubejs/lang/en_us.json`
- `assets/minecraft/texts/splashes.txt`
- `assets/solapplepie/models/item/golden_lunchbox.json`
- `assets/solapplepie/models/item/lunchbag.json`
- `assets/solapplepie/models/item/lunchbox.json`
- `client_scripts/jeichanges.js`
- `client_scripts/namechanges.js`
- `client_scripts/plantable_tooltip.js`
- `client_scripts/tooltips.js`
- `data/eugene/functions/` (10 files)
- `data/fruitsdelight/worldgen/configured_feature/blueberry_bush.json`
- `data/fruitsdelight/worldgen/configured_feature/cranberry_bush.json`
- `data/fruitsdelight/worldgen/configured_feature/lemon_tree.json`
- `data/geophilic_reforged/worldgen/configured_feature/grass/deciduous_forest.json`
- `data/geophilic_reforged/worldgen/configured_feature/grass/plains.json`
- `data/minecraft/worldgen/configured_feature/patch_berry_bush.json`
- `data/minecraft/worldgen/configured_feature/patch_melon.json`
- `data/minecraft/worldgen/configured_feature/patch_pumpkin.json`
- `data/miners_delight/loot_tables/blocks/potted_gossypium.json`
- `data/neapolitan/worldgen/configured_feature/patch_adzuki_sprouts.json`
- `data/neapolitan/worldgen/configured_feature/patch_strawberry_bush.json`
- `data/terralith/worldgen/configured_feature/alpha/flowers.json`
- `data/terralith/worldgen/configured_feature/alpha/flowers_2.json`
- `data/terralith/worldgen/configured_feature/birch/fallen_tree_base.json`
- `data/terralith/worldgen/configured_feature/brushland/grass.json`
- `data/terralith/worldgen/configured_feature/brushland/grass_extra.json`
- `data/terralith/worldgen/configured_feature/flower/blue/orchid.json`
- `data/terralith/worldgen/configured_feature/flower/white/flowers.json`
- `data/terralith/worldgen/configured_feature/highlands/patch_pumpkin.json`
- `data/terralith/worldgen/configured_feature/highlands/alpine/grass.json`
- `data/terralith/worldgen/configured_feature/highlands/alpine/grass_extra.json`
- `data/terralith/worldgen/configured_feature/jungle/patch_melon.json`
- `data/terralith/worldgen/configured_feature/plains/patch_grass.json`
- `data/terralith/worldgen/configured_feature/plains/patch_tall_grass.json`
- `data/terralith/worldgen/configured_feature/skylands/patch_grass.json`
- `data/terralith/worldgen/configured_feature/skylands/winter/patch_grass.json`
- `data/terralith/worldgen/placed_feature/birch/fallen_tree.json`
- `data/terralith/worldgen/placed_feature/birch/trees_forest.json`
- `data/terralith/worldgen/placed_feature/birch/trees_forest_negative.json`
- `data/terralith/worldgen/placed_feature/canyon/red_sandstone/scattered_palms.json`
- `data/terralith/worldgen/placed_feature/canyon/sandstone/scattered_palms.json`
- `data/terralith/worldgen/placed_feature/cherry/birch.json`
- `data/terralith/worldgen/placed_feature/cherry/birch_sparse.json`
- `data/terralith/worldgen/placed_feature/coastal/trees_hawaii.json`
- `data/terralith/worldgen/placed_feature/dark/patch_mushroom.json`
- `data/terralith/worldgen/placed_feature/dark/trees.json`
- `data/terralith/worldgen/placed_feature/desert/lush/grass.json`
- `data/terralith/worldgen/placed_feature/enchanted/shrooms.json`
- `data/terralith/worldgen/placed_feature/enchanted/shrooms_brown.json`
- `data/terralith/worldgen/placed_feature/enchanted/small_shrooms.json`
- `data/terralith/worldgen/placed_feature/enchanted/small_shrooms_brown.json`
- `data/terralith/worldgen/placed_feature/enchanted/trees.json`
- `data/terralith/worldgen/placed_feature/flower/blue/amethysts.json`
- `data/terralith/worldgen/placed_feature/flower/blue/orange_tulips.json`
- `data/terralith/worldgen/placed_feature/flower/blue/trees.json`
- `data/terralith/worldgen/placed_feature/grove/alpine/trees_tiny.json`
- `data/terralith/worldgen/placed_feature/grove/mid/trees_mid.json`
- `data/terralith/worldgen/placed_feature/grove/small/trees_small.json`
- `data/terralith/worldgen/placed_feature/grove/tall/trees_tall.json`
- `data/terralith/worldgen/placed_feature/grove/tiny/trees_tiny.json`
- `data/terralith/worldgen/placed_feature/highlands/temperate/trees_neg.json`
- `data/terralith/worldgen/placed_feature/highlands/temperate/trees_pos.json`
- `data/terralith/worldgen/placed_feature/jungle/mega_tree.json`
- `data/terralith/worldgen/placed_feature/jungle/mega_tree_2.json`
- `data/terralith/worldgen/placed_feature/jungle/vanilla/trees_jungle.json`
- `data/terralith/worldgen/placed_feature/savanna/baobabs.json`
- `data/terralith/worldgen/placed_feature/shrubland/cold/cone_trees.json`
- `data/terralith/worldgen/placed_feature/skylands/trees.json`
- `data/terralith/worldgen/placed_feature/skylands/summer/trees.json`
- `data/terralith/worldgen/placed_feature/swamp/orchid/flowers.json`
- `data/vinery/worldgen/configured_feature/red_grape_bush.json`
- `data/vinery/worldgen/configured_feature/savanna_red_grape_bush.json`
- `data/vinery/worldgen/configured_feature/savanna_white_grape_bush.json`
- `data/vinery/worldgen/configured_feature/taiga_red_grape_bush.json`
- `data/vinery/worldgen/configured_feature/taiga_white_grape_bush.json`
- `data/vinery/worldgen/configured_feature/white_grape_bush.json`
- `generation_scripts/food/comfort_nourishment.json`
- `generation_scripts/food/food_families.json`
- `generation_scripts/food/placed_food_slices.json`
- `generation_scripts/names/name_fixes.json`
- `generation_scripts/stacks/stack_sizes.json`
- `generation_scripts/worldgen/` (15 files)
- `generation_scripts/worldgen/biome_baselines/minecraft__the_nether.json`
- `generation_scripts/worldgen/climate/minecraft__overworld.caves.json.gz`
- `generation_scripts/worldgen/climate/minecraft__overworld.json.gz`
- `generation_scripts/worldgen/climate/minecraft__the_end.json.gz`
- `generation_scripts/worldgen/climate/minecraft__the_nether.json.gz`
- `server_scripts/cooking/cooking.js`
- `server_scripts/economy/trades.js`
- `server_scripts/economy/wandering_trades.js`
- `server_scripts/other/botany_pots.js`
- `server_scripts/other/item_merges.js`
- `server_scripts/tags/blocktags.js`
- `server_scripts/tags/cookingtags.js`
- `server_scripts/tags/cropseasontags.js`
- `server_scripts/tags/curiostags.js`
- `server_scripts/tags/feature_port_tags.js`
- `server_scripts/tags/misctags.js`
- `server_scripts/tags/seasontags.js`
- `server_scripts/tags/tradetags.js`
- `server_scripts/wood/removed_woods.js`
- `startup_scripts/changes/block_properties.js`
- `startup_scripts/changes/pnc_tooltips.js`
- `startup_scripts/items/decor_blocks.js`
- `startup_scripts/jei/order.js`

*removed (110)*

- `assets/creative_tips/loading_tips/tips.json`
- `assets/creativeengineering/textures/entity/canned_golem/` (15 files)
- `assets/rusticdelight/textures/item/cherry_blossom_pancake.png`
- `assets/rusticdelight/textures/item/chocolate_pancake.png`
- `assets/rusticdelight/textures/item/coffee_pancake.png`
- `assets/rusticdelight/textures/item/honey_pancake.png`
- `assets/rusticdelight/textures/item/pumpkin_pancake.png`
- `assets/rusticdelight/textures/item/vegetable_pancake.png`
- `assets/solapplepie/models/item/netherite_lunchbox.json`
- `data/creativeengineering/paintings/minecraft/` (60 files)
- `data/immersive_weathering/block_growths/` (11 files)
- `data/rusticdelight/worldgen/configured_feature/wild_bell_peppers_feature.json`
- `data/rusticdelight/worldgen/configured_feature/wild_coffee_feature.json`
- `data/rusticdelight/worldgen/configured_feature/wild_cotton_feature.json`
- `data/supplementaries/moonlight/soft_fluids/strawberry_banana_smoothie.json`
- `data/upgrade_aquatic/worldgen/configured_feature/river_tree.json`
- `data/upgrade_aquatic/worldgen/placed_feature/driftwood_beach.json`
- `data/upgrade_aquatic/worldgen/placed_feature/driftwood_extra.json`
- `data/upgrade_aquatic/worldgen/placed_feature/driftwood_ocean.json`
- `data/upgrade_aquatic/worldgen/placed_feature/driftwood_river.json`
- `data/upgrade_aquatic/worldgen/placed_feature/driftwood_swamp.json`
- `data/upgrade_aquatic/worldgen/placed_feature/trees_river.json`
- `server_scripts/magic/dragon_breathing.js`
- `server_scripts/other/creative_labels.js`
- `server_scripts/tags/jei_order_tags.js`
- `server_scripts/tags/plantabletags.js`
- `server_scripts/tags/wthittags.js`

</details>

<details><summary>config/: 17 added, 23 changed, 5 removed, 2 no longer shipped</summary>

*added (17)*

- `/` (15 files)
- `biomesoplenty/biome_toggles.json`
- `biomesoplenty/generation.toml`

*changed (23)*

- `/` (18 files)
- `jei/ingredient-list-mod-sort-order.ini`
- `jei/recipe-category-sort-order.ini`
- `trades/lightmanscurrency/custom_banker_trades.json`
- `trades/lightmanscurrency/custom_cashier_trades.json`
- `worldedit/worldedit.properties`

*removed (5)*

- `baby_mobs-common.toml`
- `creative_labels-common.toml`
- `enders_additions-common.toml`
- `exposure_extras-common.toml`
- `more_mooblooms-common.toml`

*no longer shipped (player settings, left in place) (2)*

- `simplehats_hatdl/simplehats_hatdl.zip`
- `simplehats_hatdl/uuids.json`

</details>

defaultconfigs/: 2 added, 1 changed, 0 removed:

*added (2)*

- `solcarrot-server.toml`
- `solraspberrypie/ladder.json`

*changed (1)*

- `solapplepie-server.toml`

resourcepacks/: 0 added, 1 changed, 0 removed:

*changed (1)*

- `Copycat Framed Block.zip`

blockheads_upstream/: 1 added, 0 changed, 0 removed:

*added (1)*

- `farmingforblockheads-neoforge-26.3-26.3.0.2.jar`

server/: 1 added, 2 changed, 0 removed:

*added (1)*

- `perf/ce-deep.jfc`

*changed (2)*

- `perf/README.md`
- `perf/ce-server.jfc`

### Removals (from 1.2.02)

<details><summary>Delete on the server (121, also in removals_server.txt)</summary>

- `config/baby_mobs-common.toml`
- `config/creative_labels-common.toml`
- `config/enders_additions-common.toml`
- `config/exposure_extras-common.toml`
- `config/more_mooblooms-common.toml`
- `kubejs/assets/creative_tips/loading_tips/tips.json`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/black.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/blue.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/brown.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/cyan.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/gray.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/green.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/light_blue.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/light_gray.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/lime.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/magenta.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/orange.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/pink.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/purple.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/white.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/yellow.png`
- `kubejs/assets/rusticdelight/textures/item/cherry_blossom_pancake.png`
- `kubejs/assets/rusticdelight/textures/item/chocolate_pancake.png`
- `kubejs/assets/rusticdelight/textures/item/coffee_pancake.png`
- `kubejs/assets/rusticdelight/textures/item/honey_pancake.png`
- `kubejs/assets/rusticdelight/textures/item/pumpkin_pancake.png`
- `kubejs/assets/rusticdelight/textures/item/vegetable_pancake.png`
- `kubejs/assets/solapplepie/models/item/netherite_lunchbox.json`
- `kubejs/data/creativeengineering/paintings/minecraft/alban.json`
- `kubejs/data/creativeengineering/paintings/minecraft/alban.png`
- `kubejs/data/creativeengineering/paintings/minecraft/aztec.json`
- `kubejs/data/creativeengineering/paintings/minecraft/aztec.png`
- `kubejs/data/creativeengineering/paintings/minecraft/aztec2.json`
- `kubejs/data/creativeengineering/paintings/minecraft/aztec2.png`
- `kubejs/data/creativeengineering/paintings/minecraft/bomb.json`
- `kubejs/data/creativeengineering/paintings/minecraft/bomb.png`
- `kubejs/data/creativeengineering/paintings/minecraft/burning_skull.json`
- `kubejs/data/creativeengineering/paintings/minecraft/burning_skull.png`
- `kubejs/data/creativeengineering/paintings/minecraft/bust.json`
- `kubejs/data/creativeengineering/paintings/minecraft/bust.png`
- `kubejs/data/creativeengineering/paintings/minecraft/courbet.json`
- `kubejs/data/creativeengineering/paintings/minecraft/courbet.png`
- `kubejs/data/creativeengineering/paintings/minecraft/creebet.json`
- `kubejs/data/creativeengineering/paintings/minecraft/creebet.png`
- `kubejs/data/creativeengineering/paintings/minecraft/donkey_kong.json`
- `kubejs/data/creativeengineering/paintings/minecraft/donkey_kong.png`
- `kubejs/data/creativeengineering/paintings/minecraft/earth.json`
- `kubejs/data/creativeengineering/paintings/minecraft/earth.png`
- `kubejs/data/creativeengineering/paintings/minecraft/fighters.json`
- `kubejs/data/creativeengineering/paintings/minecraft/fighters.png`
- `kubejs/data/creativeengineering/paintings/minecraft/fire.json`
- `kubejs/data/creativeengineering/paintings/minecraft/fire.png`
- `kubejs/data/creativeengineering/paintings/minecraft/graham.json`
- `kubejs/data/creativeengineering/paintings/minecraft/graham.png`
- `kubejs/data/creativeengineering/paintings/minecraft/kebab.json`
- `kubejs/data/creativeengineering/paintings/minecraft/kebab.png`
- `kubejs/data/creativeengineering/paintings/minecraft/match.json`
- `kubejs/data/creativeengineering/paintings/minecraft/match.png`
- `kubejs/data/creativeengineering/paintings/minecraft/pigscene.json`
- `kubejs/data/creativeengineering/paintings/minecraft/pigscene.png`
- `kubejs/data/creativeengineering/paintings/minecraft/plant.json`
- `kubejs/data/creativeengineering/paintings/minecraft/plant.png`
- `kubejs/data/creativeengineering/paintings/minecraft/pointer.json`
- `kubejs/data/creativeengineering/paintings/minecraft/pointer.png`
- `kubejs/data/creativeengineering/paintings/minecraft/pool.json`
- `kubejs/data/creativeengineering/paintings/minecraft/pool.png`
- `kubejs/data/creativeengineering/paintings/minecraft/sea.json`
- `kubejs/data/creativeengineering/paintings/minecraft/sea.png`
- `kubejs/data/creativeengineering/paintings/minecraft/skeleton.json`
- `kubejs/data/creativeengineering/paintings/minecraft/skeleton.png`
- `kubejs/data/creativeengineering/paintings/minecraft/skull_and_roses.json`
- `kubejs/data/creativeengineering/paintings/minecraft/skull_and_roses.png`
- `kubejs/data/creativeengineering/paintings/minecraft/stage.json`
- `kubejs/data/creativeengineering/paintings/minecraft/stage.png`
- `kubejs/data/creativeengineering/paintings/minecraft/sunset.json`
- `kubejs/data/creativeengineering/paintings/minecraft/sunset.png`
- `kubejs/data/creativeengineering/paintings/minecraft/void.json`
- `kubejs/data/creativeengineering/paintings/minecraft/void.png`
- `kubejs/data/creativeengineering/paintings/minecraft/wanderer.json`
- `kubejs/data/creativeengineering/paintings/minecraft/wanderer.png`
- `kubejs/data/creativeengineering/paintings/minecraft/wasteland.json`
- `kubejs/data/creativeengineering/paintings/minecraft/wasteland.png`
- `kubejs/data/creativeengineering/paintings/minecraft/water.json`
- `kubejs/data/creativeengineering/paintings/minecraft/water.png`
- `kubejs/data/creativeengineering/paintings/minecraft/wind.json`
- `kubejs/data/creativeengineering/paintings/minecraft/wind.png`
- `kubejs/data/creativeengineering/paintings/minecraft/wither.json`
- `kubejs/data/creativeengineering/paintings/minecraft/wither.png`
- `kubejs/data/immersive_weathering/block_growths/ua_acan_coral.json`
- `kubejs/data/immersive_weathering/block_growths/ua_branch_coral.json`
- `kubejs/data/immersive_weathering/block_growths/ua_chrome_coral.json`
- `kubejs/data/immersive_weathering/block_growths/ua_finger_coral.json`
- `kubejs/data/immersive_weathering/block_growths/ua_moss_coral.json`
- `kubejs/data/immersive_weathering/block_growths/ua_petal_coral.json`
- `kubejs/data/immersive_weathering/block_growths/ua_pillow_coral.json`
- `kubejs/data/immersive_weathering/block_growths/ua_prismarine_coral.json`
- `kubejs/data/immersive_weathering/block_growths/ua_rock_coral.json`
- `kubejs/data/immersive_weathering/block_growths/ua_silk_coral.json`
- `kubejs/data/immersive_weathering/block_growths/ua_star_coral.json`
- `kubejs/data/rusticdelight/worldgen/configured_feature/wild_bell_peppers_feature.json`
- `kubejs/data/rusticdelight/worldgen/configured_feature/wild_coffee_feature.json`
- `kubejs/data/rusticdelight/worldgen/configured_feature/wild_cotton_feature.json`
- `kubejs/data/supplementaries/moonlight/soft_fluids/strawberry_banana_smoothie.json`
- `kubejs/data/upgrade_aquatic/worldgen/configured_feature/river_tree.json`
- `kubejs/data/upgrade_aquatic/worldgen/placed_feature/driftwood_beach.json`
- `kubejs/data/upgrade_aquatic/worldgen/placed_feature/driftwood_extra.json`
- `kubejs/data/upgrade_aquatic/worldgen/placed_feature/driftwood_ocean.json`
- `kubejs/data/upgrade_aquatic/worldgen/placed_feature/driftwood_river.json`
- `kubejs/data/upgrade_aquatic/worldgen/placed_feature/driftwood_swamp.json`
- `kubejs/data/upgrade_aquatic/worldgen/placed_feature/trees_river.json`
- `kubejs/server_scripts/magic/dragon_breathing.js`
- `kubejs/server_scripts/other/creative_labels.js`
- `kubejs/server_scripts/tags/jei_order_tags.js`
- `kubejs/server_scripts/tags/plantabletags.js`
- `kubejs/server_scripts/tags/wthittags.js`
- `mods/create_oxidized-1.19.2-0.1.1.jar`
- `mods/creativecommon-1.1.0.jar`
- `mods/repackedStorage-25.12.09-1.19-forge-ce-19.2-01.jar`
- `mods/solapplepie-1.19.2-2.2.0.jar`
- `mods/yuushya-modelling-1.19.2-forge-2.2.0.jar`
- `rustic_upstream/rusticdelight-forge-1.20.1-1.7.0.jar`

</details>

<details><summary>Delete on the client (121, also in removals_client.txt)</summary>

- `config/baby_mobs-common.toml`
- `config/creative_labels-common.toml`
- `config/enders_additions-common.toml`
- `config/exposure_extras-common.toml`
- `config/more_mooblooms-common.toml`
- `kubejs/assets/creative_tips/loading_tips/tips.json`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/black.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/blue.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/brown.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/cyan.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/gray.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/green.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/light_blue.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/light_gray.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/lime.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/magenta.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/orange.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/pink.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/purple.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/white.png`
- `kubejs/assets/creativeengineering/textures/entity/canned_golem/yellow.png`
- `kubejs/assets/rusticdelight/textures/item/cherry_blossom_pancake.png`
- `kubejs/assets/rusticdelight/textures/item/chocolate_pancake.png`
- `kubejs/assets/rusticdelight/textures/item/coffee_pancake.png`
- `kubejs/assets/rusticdelight/textures/item/honey_pancake.png`
- `kubejs/assets/rusticdelight/textures/item/pumpkin_pancake.png`
- `kubejs/assets/rusticdelight/textures/item/vegetable_pancake.png`
- `kubejs/assets/solapplepie/models/item/netherite_lunchbox.json`
- `kubejs/data/creativeengineering/paintings/minecraft/alban.json`
- `kubejs/data/creativeengineering/paintings/minecraft/alban.png`
- `kubejs/data/creativeengineering/paintings/minecraft/aztec.json`
- `kubejs/data/creativeengineering/paintings/minecraft/aztec.png`
- `kubejs/data/creativeengineering/paintings/minecraft/aztec2.json`
- `kubejs/data/creativeengineering/paintings/minecraft/aztec2.png`
- `kubejs/data/creativeengineering/paintings/minecraft/bomb.json`
- `kubejs/data/creativeengineering/paintings/minecraft/bomb.png`
- `kubejs/data/creativeengineering/paintings/minecraft/burning_skull.json`
- `kubejs/data/creativeengineering/paintings/minecraft/burning_skull.png`
- `kubejs/data/creativeengineering/paintings/minecraft/bust.json`
- `kubejs/data/creativeengineering/paintings/minecraft/bust.png`
- `kubejs/data/creativeengineering/paintings/minecraft/courbet.json`
- `kubejs/data/creativeengineering/paintings/minecraft/courbet.png`
- `kubejs/data/creativeengineering/paintings/minecraft/creebet.json`
- `kubejs/data/creativeengineering/paintings/minecraft/creebet.png`
- `kubejs/data/creativeengineering/paintings/minecraft/donkey_kong.json`
- `kubejs/data/creativeengineering/paintings/minecraft/donkey_kong.png`
- `kubejs/data/creativeengineering/paintings/minecraft/earth.json`
- `kubejs/data/creativeengineering/paintings/minecraft/earth.png`
- `kubejs/data/creativeengineering/paintings/minecraft/fighters.json`
- `kubejs/data/creativeengineering/paintings/minecraft/fighters.png`
- `kubejs/data/creativeengineering/paintings/minecraft/fire.json`
- `kubejs/data/creativeengineering/paintings/minecraft/fire.png`
- `kubejs/data/creativeengineering/paintings/minecraft/graham.json`
- `kubejs/data/creativeengineering/paintings/minecraft/graham.png`
- `kubejs/data/creativeengineering/paintings/minecraft/kebab.json`
- `kubejs/data/creativeengineering/paintings/minecraft/kebab.png`
- `kubejs/data/creativeengineering/paintings/minecraft/match.json`
- `kubejs/data/creativeengineering/paintings/minecraft/match.png`
- `kubejs/data/creativeengineering/paintings/minecraft/pigscene.json`
- `kubejs/data/creativeengineering/paintings/minecraft/pigscene.png`
- `kubejs/data/creativeengineering/paintings/minecraft/plant.json`
- `kubejs/data/creativeengineering/paintings/minecraft/plant.png`
- `kubejs/data/creativeengineering/paintings/minecraft/pointer.json`
- `kubejs/data/creativeengineering/paintings/minecraft/pointer.png`
- `kubejs/data/creativeengineering/paintings/minecraft/pool.json`
- `kubejs/data/creativeengineering/paintings/minecraft/pool.png`
- `kubejs/data/creativeengineering/paintings/minecraft/sea.json`
- `kubejs/data/creativeengineering/paintings/minecraft/sea.png`
- `kubejs/data/creativeengineering/paintings/minecraft/skeleton.json`
- `kubejs/data/creativeengineering/paintings/minecraft/skeleton.png`
- `kubejs/data/creativeengineering/paintings/minecraft/skull_and_roses.json`
- `kubejs/data/creativeengineering/paintings/minecraft/skull_and_roses.png`
- `kubejs/data/creativeengineering/paintings/minecraft/stage.json`
- `kubejs/data/creativeengineering/paintings/minecraft/stage.png`
- `kubejs/data/creativeengineering/paintings/minecraft/sunset.json`
- `kubejs/data/creativeengineering/paintings/minecraft/sunset.png`
- `kubejs/data/creativeengineering/paintings/minecraft/void.json`
- `kubejs/data/creativeengineering/paintings/minecraft/void.png`
- `kubejs/data/creativeengineering/paintings/minecraft/wanderer.json`
- `kubejs/data/creativeengineering/paintings/minecraft/wanderer.png`
- `kubejs/data/creativeengineering/paintings/minecraft/wasteland.json`
- `kubejs/data/creativeengineering/paintings/minecraft/wasteland.png`
- `kubejs/data/creativeengineering/paintings/minecraft/water.json`
- `kubejs/data/creativeengineering/paintings/minecraft/water.png`
- `kubejs/data/creativeengineering/paintings/minecraft/wind.json`
- `kubejs/data/creativeengineering/paintings/minecraft/wind.png`
- `kubejs/data/creativeengineering/paintings/minecraft/wither.json`
- `kubejs/data/creativeengineering/paintings/minecraft/wither.png`
- `kubejs/data/immersive_weathering/block_growths/ua_acan_coral.json`
- `kubejs/data/immersive_weathering/block_growths/ua_branch_coral.json`
- `kubejs/data/immersive_weathering/block_growths/ua_chrome_coral.json`
- `kubejs/data/immersive_weathering/block_growths/ua_finger_coral.json`
- `kubejs/data/immersive_weathering/block_growths/ua_moss_coral.json`
- `kubejs/data/immersive_weathering/block_growths/ua_petal_coral.json`
- `kubejs/data/immersive_weathering/block_growths/ua_pillow_coral.json`
- `kubejs/data/immersive_weathering/block_growths/ua_prismarine_coral.json`
- `kubejs/data/immersive_weathering/block_growths/ua_rock_coral.json`
- `kubejs/data/immersive_weathering/block_growths/ua_silk_coral.json`
- `kubejs/data/immersive_weathering/block_growths/ua_star_coral.json`
- `kubejs/data/rusticdelight/worldgen/configured_feature/wild_bell_peppers_feature.json`
- `kubejs/data/rusticdelight/worldgen/configured_feature/wild_coffee_feature.json`
- `kubejs/data/rusticdelight/worldgen/configured_feature/wild_cotton_feature.json`
- `kubejs/data/supplementaries/moonlight/soft_fluids/strawberry_banana_smoothie.json`
- `kubejs/data/upgrade_aquatic/worldgen/configured_feature/river_tree.json`
- `kubejs/data/upgrade_aquatic/worldgen/placed_feature/driftwood_beach.json`
- `kubejs/data/upgrade_aquatic/worldgen/placed_feature/driftwood_extra.json`
- `kubejs/data/upgrade_aquatic/worldgen/placed_feature/driftwood_ocean.json`
- `kubejs/data/upgrade_aquatic/worldgen/placed_feature/driftwood_river.json`
- `kubejs/data/upgrade_aquatic/worldgen/placed_feature/driftwood_swamp.json`
- `kubejs/data/upgrade_aquatic/worldgen/placed_feature/trees_river.json`
- `kubejs/server_scripts/magic/dragon_breathing.js`
- `kubejs/server_scripts/other/creative_labels.js`
- `kubejs/server_scripts/tags/jei_order_tags.js`
- `kubejs/server_scripts/tags/plantabletags.js`
- `kubejs/server_scripts/tags/wthittags.js`
- `mods/create_oxidized-1.19.2-0.1.1.jar`
- `mods/creativecommon-1.1.0.jar`
- `mods/repackedStorage-25.12.09-1.19-forge-ce-19.2-01.jar`
- `mods/solapplepie-1.19.2-2.2.0.jar`
- `mods/yuushya-modelling-1.19.2-forge-2.2.0.jar`
- `rustic_upstream/rusticdelight-forge-1.20.1-1.7.0.jar`

</details>

<!-- deploy:1.2.02 -->
## 1.2.02 - 2026-11-09 17:46

- Minecraft 1.19.2, Forge 43.3.9
- Commit: 40ed32be + 44 uncommitted file(s)
- Since: 1.2.01
- Deployed: client 2026-11-09 17:46; server 2026-11-09 17:59
- Contents: 370 server+client mods, 43 client-only mods, 29 resource pack files, 16 shader pack files
- Payload: update from 1.2.01, config functional: 191 files, 32.9 MB (mods 14, kubejs 142, config 21, tempad_upstream 1, server 2, world_serverconfig 11)
- Notes: 1.2.02: Immersive Portals and Portal Gun, loading tips, Creative Common publish changes, structure data refresh
- Built with warnings:
  - pack/manifest.json is out of date with mods/: run tools/gen_pack_manifest.py and commit pack/
  - 44 uncommitted change(s) in shipped folders (commit 40ed32be + working tree)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 9: bullet is 1128 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 20: bullet is 360 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 27: bullet is 301 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 29: bullet is 326 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 38: bullet is 567 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 46: bullet is 956 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 55: bullet is 951 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 61: bullet is 327 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 66: bullet is 859 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 73: bullet is 345 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 81: bullet is 367 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 105: bullet is 371 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 115: bullet is 640 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 123: bullet is 700 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 181: bullet is 396 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 213: bullet is 1090 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 226: bullet is 501 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 240: bullet is 399 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 281: bullet is 839 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 305: bullet is 390 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 317: bullet is 465 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 501: bullet is 426 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 542: bullet is 451 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 547: bullet is 452 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.0.0.md: line 633: bullet is 430 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 21: bullet is 484 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 30: bullet is 306 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 33: bullet is 404 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 63: bullet is 425 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 76: bullet is 437 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 95: bullet is 358 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 110: bullet is 593 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 116: bullet is 453 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 124: bullet is 386 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 132: bullet is 427 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 139: bullet is 360 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 146: bullet is 497 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 198: bullet is 458 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 201: bullet is 331 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 203: bullet is 484 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 206: bullet is 412 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 214: bullet is 362 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 230: bullet is 316 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 273: bullet is 726 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 291: bullet is 483 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 304: bullet is 325 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 305: bullet is 491 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 349: bullet is 320 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.01.md: line 384: bullet is 447 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.03.md: line 49: bullet is 437 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.03.md: line 58: bullet is 317 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.03.md: line 64: bullet is 542 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.03.md: line 264: bullet is 614 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/1.1.04.md: line 66: bullet is 394 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativecommon/changelog/unreleased.md: line 189: bullet is 880 characters (over 300: split it or use a sub-bullet)

### Changes

Mods added (6):

- creativecommon `creativecommon-1.1.0.jar` (both)
- creativeequipment `creativeequipment-1.0.0.jar` (both)
- creativemagic `creativemagic-1.0.0.jar` (both)
- Immersive Portal Gun (Forge) `portalgun-1.19.2-5.0.0.jar` (both)
- Immersive Portals (for Forge) 2.3.7 `immersive-portals-2.3.7-mc1.19.2-forge.jar` (both)
- tempad `backportedTempad-3.0.4-ce-19.2-01.jar` (both)

Mods updated (8):

- creative_labels: `creativeLabels-1.0.1.jar` -> `creativeLabels-1.0.1.jar`
- creativebrewing: `creativebrewing-1.0.0.jar` -> `creativebrewing-1.0.0.jar`
- creativecalendar: `creativecalendar-1.0.0.jar` -> `creativecalendar-1.0.0.jar`
- creativecompat: `creativecompat-1.0.0.jar` -> `creativecompat-1.0.0.jar`
- creativedelight: `creativedelight-1.0.0.jar` -> `creativedelight-1.1.0.jar`
- creativeengineering: `creativeengineering-1.1.08.jar` -> `creativeengineering-2.0.0.jar`
- creativeworldgen: `creativeworldgen-1.0.0.jar` -> `creativeworldgen-1.0.0.jar`
- exposure: `exposureBackport-1.9.19-ce-19.2-04.jar` -> `exposureBackport-1.9.19-ce-19.2-04.jar`

<details><summary>kubejs/: 114 added, 28 changed, 863 removed</summary>

*added (114)*

- `assets/creative_tips/loading_tips/tips.json`
- `assets/creativecommon/changelog/` (18 files)
- `assets/creativecommon/jei_world/block_growth/generated.json`
- `assets/creativecommon/jei_world/block_growth/manual.json`
- `assets/creativecommon/jei_world/budding/generated.json`
- `assets/creativecommon/jei_world/concrete_hardening/manual.json`
- `assets/creativecommon/jei_world/dyeing/generated.json`
- `assets/creativecommon/jei_world/dyeing/manual.json`
- `assets/creativecommon/jei_world/grass_drops/generated.json`
- `assets/creativecommon/jei_world/jar_interaction/generated.json`
- `assets/creativecommon/jei_world/jar_interaction/manual.json`
- `assets/creativecommon/jei_world/jar_storage/generated.json`
- `assets/creativecommon/jei_world/jar_storage/manual.json`
- `assets/creativecommon/jei_world/knife_drops/generated.json`
- `assets/creativecommon/jei_world/lava_generation/generated.json`
- `assets/creativecommon/jei_world/lava_generation/manual.json`
- `assets/creativecommon/jei_world/lightning/generated.json`
- `assets/creativecommon/jei_world/lightning/manual.json`
- `assets/creativecommon/jei_world/mob_bottling/generated.json`
- `assets/creativecommon/jei_world/mob_bottling/manual.json`
- `assets/creativecommon/jei_world/mob_transformation/manual.json`
- `assets/creativecommon/jei_world/salt/manual.json`
- `assets/creativecommon/jei_world/soaping/generated.json`
- `assets/creativecommon/jei_world/soaping/manual.json`
- `assets/creativecommon/jei_world/stripping/generated.json`
- `assets/creativecommon/jei_world/waxing/generated.json`
- `assets/creativecommon/jei_world/waxing/manual.json`
- `assets/minecraft/textures/gui/title/background/panorama_0.png`
- `assets/minecraft/textures/gui/title/background/panorama_1.png`
- `assets/minecraft/textures/gui/title/background/panorama_2.png`
- `assets/minecraft/textures/gui/title/background/panorama_3.png`
- `assets/minecraft/textures/gui/title/background/panorama_4.png`
- `assets/minecraft/textures/gui/title/background/panorama_5.png`
- `data/creativeengineering/paintings/minecraft/` (60 files)
- `data/fruitsdelight/recipes/botanypots/lemon.json`
- `data/minecraft/worldgen/configured_feature/glow_lichen.json`
- `data/minecraft/worldgen/placed_feature/glow_lichen.json`
- `server_scripts/other/botany_pots.js`

*changed (28)*

- `assets/creativeengineering/lang/en_us.json`
- `assets/displaydelight/lang/en_us.json`
- `assets/kubejs/lang/en_us.json`
- `client_scripts/jeichanges.js`
- `client_scripts/namechanges.js`
- `client_scripts/tooltips.js`
- `generation_scripts/food/comfort_nourishment.json`
- `generation_scripts/food/food_families.json`
- `generation_scripts/stacks/stack_sizes.json`
- `generation_scripts/worldgen/` (9 files)
- `generation_scripts/worldgen/climate/minecraft__overworld.caves.json.gz`
- `generation_scripts/worldgen/climate/minecraft__overworld.json.gz`
- `generation_scripts/worldgen/climate/minecraft__the_end.json.gz`
- `generation_scripts/worldgen/climate/minecraft__the_nether.json.gz`
- `generation_scripts/wthit/silk_touch_blocks.json`
- `server_scripts/tags/curiostags.js`
- `server_scripts/tags/jei_order_tags.js`
- `server_scripts/tags/wthittags.js`
- `server_scripts/wood/removed_woods.js`
- `startup_scripts/items/end.js`

*removed (863)*

- `assets/creativedelight/textures/block/treated_stick.png`
- `assets/creativedelight/textures/block/treated_stick_cross.png`
- `assets/creativeengineering/blockstates/` (51 files)
- `assets/creativeengineering/brewinandchewin/coaster/` (206 files)
- `assets/creativeengineering/changelog/` (17 files)
- `assets/creativeengineering/jei_world/block_growth/generated.json`
- `assets/creativeengineering/jei_world/block_growth/manual.json`
- `assets/creativeengineering/jei_world/budding/generated.json`
- `assets/creativeengineering/jei_world/concrete_hardening/manual.json`
- `assets/creativeengineering/jei_world/dyeing/generated.json`
- `assets/creativeengineering/jei_world/dyeing/manual.json`
- `assets/creativeengineering/jei_world/grass_drops/generated.json`
- `assets/creativeengineering/jei_world/jar_interaction/generated.json`
- `assets/creativeengineering/jei_world/jar_interaction/manual.json`
- `assets/creativeengineering/jei_world/jar_storage/generated.json`
- `assets/creativeengineering/jei_world/jar_storage/manual.json`
- `assets/creativeengineering/jei_world/knife_drops/generated.json`
- `assets/creativeengineering/jei_world/lava_generation/generated.json`
- `assets/creativeengineering/jei_world/lava_generation/manual.json`
- `assets/creativeengineering/jei_world/lightning/generated.json`
- `assets/creativeengineering/jei_world/lightning/manual.json`
- `assets/creativeengineering/jei_world/mob_bottling/generated.json`
- `assets/creativeengineering/jei_world/mob_bottling/manual.json`
- `assets/creativeengineering/jei_world/mob_transformation/manual.json`
- `assets/creativeengineering/jei_world/salt/manual.json`
- `assets/creativeengineering/jei_world/soaping/generated.json`
- `assets/creativeengineering/jei_world/soaping/manual.json`
- `assets/creativeengineering/jei_world/stripping/generated.json`
- `assets/creativeengineering/jei_world/waxing/generated.json`
- `assets/creativeengineering/jei_world/waxing/manual.json`
- `assets/creativeengineering/models/block/` (51 files)
- `assets/creativeengineering/models/item/` (90 files)
- `assets/creativeengineering/models/item/seasoned/cheese.json`
- `assets/creativeengineering/models/item/seasoned/garlic.json`
- `assets/creativeengineering/models/item/seasoned/onion.json`
- `assets/creativeengineering/models/item/seasoned/sugar.json`
- `assets/creativeengineering/models/item/seasoned/void_pepper.json`
- `assets/creativeengineering/textures/block/dark_fire_0.png`
- `assets/creativeengineering/textures/block/dark_fire_0.png.mcmeta`
- `assets/creativeengineering/textures/block/dark_fire_1.png`
- `assets/creativeengineering/textures/block/dark_fire_1.png.mcmeta`
- `assets/creativeengineering/textures/block/prepared_flesh_block.png`
- `assets/creativeengineering/textures/block/coil_block/` (20 files)
- `assets/creativeengineering/textures/block/culture_block/beef_culture_block.png`
- `assets/creativeengineering/textures/block/culture_block/cod_culture_block.png`
- `assets/creativeengineering/textures/block/culture_block/mutton_culture_block.png`
- `assets/creativeengineering/textures/block/culture_block/pork_culture_block.png`
- `assets/creativeengineering/textures/block/culture_block/poultry_culture_block.png`
- `assets/creativeengineering/textures/block/culture_block/rabbit_culture_block.png`
- `assets/creativeengineering/textures/block/culture_block/salmon_culture_block.png`
- `assets/creativeengineering/textures/block/dough_block/cookie_dough_block.png`
- `assets/creativeengineering/textures/block/dough_block/cucumber_dough_block.png`
- `assets/creativeengineering/textures/block/dough_block/gingerdough_block.png`
- `assets/creativeengineering/textures/block/dough_block/oat_dough_block.png`
- `assets/creativeengineering/textures/block/dough_block/sourdough_block.png`
- `assets/creativeengineering/textures/block/dough_block/sweet_potato_dough_block.png`
- `assets/creativeengineering/textures/block/dust_pile/` (16 files)
- `assets/creativeengineering/textures/block/plate_block/` (11 files)
- `assets/creativeengineering/textures/entity/shield/` (14 files)
- `assets/creativeengineering/textures/item/` (127 files)
- `assets/creativeengineering/textures/item/seasoned/cheese.png`
- `assets/creativeengineering/textures/item/seasoned/garlic.png`
- `assets/creativeengineering/textures/item/seasoned/onion.png`
- `assets/creativeengineering/textures/item/seasoned/sugar.png`
- `assets/creativeengineering/textures/item/seasoned/void_pepper.png`
- `assets/creativeengineering/textures/mob_effect/magic_resistance.png`
- `assets/jrftl/textures/item/prepared_flesh.png`
- `client_scripts/fluid_jei.js`
- `client_scripts/jei_order.js`
- `data/creativeengineering/forge/biome_modifier/` (12 files)
- `data/creativeengineering/forge/biome_modifier/nether_worldgen/scarlet_mountains_crimson.json`
- `data/creativeengineering/moonlight/soft_fluids/` (51 files)
- `data/creativeengineering/worldgen/configured_feature/felsic_ore.json`
- `data/creativeengineering/worldgen/configured_feature/wild/brown_mushroom_colonies.json`
- `data/creativeengineering/worldgen/configured_feature/wild/cave_carrots.json`
- `data/creativeengineering/worldgen/configured_feature/wild/inky_cap_mushroom_colonies.json`
- `data/creativeengineering/worldgen/configured_feature/wild/morel_mushroom_colonies.json`
- `data/creativeengineering/worldgen/configured_feature/wild/red_mushroom_colonies.json`
- `data/creativeengineering/worldgen/placed_feature/felsic_ore_crystal_peaks.json`
- `data/creativeengineering/worldgen/placed_feature/felsic_ore_end_barrens.json`
- `data/creativeengineering/worldgen/placed_feature/felsic_ore_end_highlands.json`
- `data/creativeengineering/worldgen/placed_feature/felsic_ore_end_midlands.json`
- `data/creativeengineering/worldgen/placed_feature/felsic_ore_shadowlands.json`
- `data/creativeengineering/worldgen/placed_feature/felsic_ore_void_barrens.json`
- `data/creativeengineering/worldgen/placed_feature/driftwood_land/beach.json`
- `data/creativeengineering/worldgen/placed_feature/driftwood_land/extra.json`
- `data/creativeengineering/worldgen/placed_feature/driftwood_land/swamp.json`
- `data/creativeengineering/worldgen/placed_feature/meta/` (13 files)
- `data/creativeengineering/worldgen/placed_feature/wild/brown_mushroom_colonies.json`
- `data/creativeengineering/worldgen/placed_feature/wild/red_mushroom_colonies.json`
- `data/creativeengineering/worldgen/placed_feature/wild/cave_carrots/core.json`
- `data/creativeengineering/worldgen/placed_feature/wild/cave_carrots/deep.json`
- `data/creativeengineering/worldgen/placed_feature/wild/cave_carrots/high.json`
- `data/creativeengineering/worldgen/placed_feature/wild/mushrooms/` (18 files)
- `data/creativeengineering/worldgen/structure/sky_island.json`
- `data/creativeengineering/worldgen/structure/waystone_ruin_part.json`
- `data/creativeengineering/worldgen/template_pool/sky_island.json`
- `data/creativeengineering/worldgen/template_pool/waystone_ruin_part.json`
- `data/endersdelight/loot_modifiers/scavenging_shulker_mollusk_from_shulker.json`
- `data/felsic_gear/loot_tables/blocks/felsic_block.json`
- `data/vintagedelight/worldgen/configured_feature/patch_salt.json`
- `server_scripts/_lib/export_io.js`
- `server_scripts/_lib/java_guard.js`
- `server_scripts/_lib/removed_item_tags.js`
- `server_scripts/engineering/` (22 files)
- `server_scripts/equipment/archery.js`
- `server_scripts/equipment/bullets.js`
- `server_scripts/equipment/camera_bag.js`
- `server_scripts/equipment/dragon_autorepair.js`
- `server_scripts/equipment/end_gear.js`
- `server_scripts/equipment/shield.js`
- `server_scripts/equipment/stepstool.js`
- `server_scripts/magic/enchants.js`
- `server_scripts/magic/progression.js`
- `server_scripts/magic/sculk.js`
- `server_scripts/magic/storage.js`
- `server_scripts/magic/xp.js`
- `server_scripts/metal/metal_base_materials.js`
- `server_scripts/metal/metal_building.js`
- `server_scripts/metal/misc_metal_crafts.js`
- `server_scripts/other/backpack_skins.js`
- `server_scripts/tags/engineeringtags.js`
- `server_scripts/tags/equipmenttags.js`
- `server_scripts/tags/fluidtags.js`
- `server_scripts/tags/metaltags.js`
- `server_scripts/tags/storageblocktags.js`
- `server_scripts/tags/wood_tags.js`
- `server_scripts/wood/ash.js`
- `server_scripts/wood/bark.js`
- `server_scripts/wood/compost.js`
- `server_scripts/wood/sawdust.js`
- `server_scripts/wood/smoked_wood.js`
- `server_scripts/wood/wood_types.js`
- `startup_scripts/_lib/` (12 files)
- `startup_scripts/changes/transition_items.js`
- `startup_scripts/func/jei_order.js`
- `startup_scripts/func/trade_helper.js`
- `startup_scripts/func/tune_armor.js`
- `startup_scripts/func/tune_tools.js`
- `startup_scripts/items/` (9 files)

</details>

config/: 9 added, 12 changed, 4 removed:

*added (9)*

- `creativecommon-common.toml`
- `creativecommon-swaps.toml`
- `creativeequipment-common.toml`
- `creativemagic-common.toml`
- `hearthandharvest-common.toml`
- `immersive_portals_forge.json`
- `tempad-common.toml`
- `tempad.json`
- `creativeengineering/changelog_seen.txt`

*changed (12)*

- `/` (9 files)
- `jei/ingredient-list-mod-sort-order.ini`
- `jei/recipe-category-sort-order.ini`
- `worldedit/worldedit.properties`

*removed (4)*

- `blockheads_additions-common.toml`
- `creativeengineering-common.toml`
- `creativeengineering-swaps.toml`
- `incubation_additions-common.toml`

tempad_upstream/: 1 added, 0 changed, 0 removed:

*added (1)*

- `tempad-1.21.1-3.0.4-all.jar`

server/: 0 added, 2 changed, 0 removed:

*changed (2)*

- `perf/README.md`
- `perf/ce-server.jfc`

### Removals (from 1.2.01)

<details><summary>Delete on the server (869, also in removals_server.txt)</summary>

- `config/blockheads_additions-common.toml`
- `config/creativeengineering-common.toml`
- `config/creativeengineering-swaps.toml`
- `config/incubation_additions-common.toml`
- `kubejs/assets/creativedelight/textures/block/treated_stick.png`
- `kubejs/assets/creativedelight/textures/block/treated_stick_cross.png`
- `kubejs/assets/creativeengineering/blockstates/aluminum_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/aluminum_plate_block.json`
- `kubejs/assets/creativeengineering/blockstates/beef_culture_block.json`
- `kubejs/assets/creativeengineering/blockstates/brass_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/cast_iron_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/cast_iron_plate_block.json`
- `kubejs/assets/creativeengineering/blockstates/cod_culture_block.json`
- `kubejs/assets/creativeengineering/blockstates/coil_aluminum.json`
- `kubejs/assets/creativeengineering/blockstates/coil_brass.json`
- `kubejs/assets/creativeengineering/blockstates/coil_constantan.json`
- `kubejs/assets/creativeengineering/blockstates/coil_gold.json`
- `kubejs/assets/creativeengineering/blockstates/coil_iron.json`
- `kubejs/assets/creativeengineering/blockstates/coil_lead.json`
- `kubejs/assets/creativeengineering/blockstates/coil_nickel.json`
- `kubejs/assets/creativeengineering/blockstates/coil_silver.json`
- `kubejs/assets/creativeengineering/blockstates/coil_steel.json`
- `kubejs/assets/creativeengineering/blockstates/coil_zinc.json`
- `kubejs/assets/creativeengineering/blockstates/constantan_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/constantan_plate_block.json`
- `kubejs/assets/creativeengineering/blockstates/cookie_dough_block.json`
- `kubejs/assets/creativeengineering/blockstates/copper_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/cucumber_dough_block.json`
- `kubejs/assets/creativeengineering/blockstates/diamond_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/electrum_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/electrum_plate_block.json`
- `kubejs/assets/creativeengineering/blockstates/gingerdough_block.json`
- `kubejs/assets/creativeengineering/blockstates/gold_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/iron_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/lead_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/lead_plate_block.json`
- `kubejs/assets/creativeengineering/blockstates/mutton_culture_block.json`
- `kubejs/assets/creativeengineering/blockstates/netherite_plate_block.json`
- `kubejs/assets/creativeengineering/blockstates/nickel_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/nickel_plate_block.json`
- `kubejs/assets/creativeengineering/blockstates/oat_dough_block.json`
- `kubejs/assets/creativeengineering/blockstates/pork_culture_block.json`
- `kubejs/assets/creativeengineering/blockstates/poultry_culture_block.json`
- `kubejs/assets/creativeengineering/blockstates/prepared_flesh_block.json`
- `kubejs/assets/creativeengineering/blockstates/rabbit_culture_block.json`
- `kubejs/assets/creativeengineering/blockstates/rose_gold_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/salmon_culture_block.json`
- `kubejs/assets/creativeengineering/blockstates/silver_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/silver_plate_block.json`
- `kubejs/assets/creativeengineering/blockstates/sourdough_block.json`
- `kubejs/assets/creativeengineering/blockstates/steel_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/steel_plate_block.json`
- `kubejs/assets/creativeengineering/blockstates/sweet_potato_dough_block.json`
- `kubejs/assets/creativeengineering/blockstates/uranium_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/uranium_plate_block.json`
- `kubejs/assets/creativeengineering/blockstates/zinc_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/zinc_plate_block.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__adzuki_cake_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__banana_cake_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__cherry_cookie.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__chocolate_cake_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__duck_noodles.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__escargot.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__maple_cookie.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__mint_cake_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__mulberry_cookie.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__perch_with_mushrooms.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__pickerelweed_juice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__pike_with_beetroot.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__slabdish.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__strawberry_cake_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__vanilla_cake_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__acacia_blossom_soup.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__bison_burger.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__bunfungus_sandwich.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__gongylidia_bruschetta.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__kangaroo_pasta.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__kangaroo_stew.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__lobster_pasta.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__maggot_salad.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/brewinandchewin__cheesy_pasta.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/brewinandchewin__ham_and_cheese_sandwich.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/brewinandchewin__horror_lasagna.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/brewinandchewin__quiche_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/brewinandchewin__scarlet_pierogi.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/brewinandchewin__vegetable_omelet.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__classic_corn_dog.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__corn_soup.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__cornbread_stuffing.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__creamed_corn.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__creamy_corn_drink.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__grilled_corn.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__nachos_bowl.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__taco.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/create_central_kitchen__pumpkin_pie_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__berry_matcha_latte.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__cheeseburger.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__cooked_marshmallow_stick.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__deluxe_cheeseburger.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__ender_nectar.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__field_salad.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__matcha_ice_cream.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__matcha_latte.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__nut_butter_and_jelly_sandwich.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__pumpkin_pie_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__salmonberry_ice_cream.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__salmonberry_pie_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__sinigang.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__smore.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/endersdelight__chorus_juice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/endersdelight__chorus_pie_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/endersdelight__chorus_stew.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/endersdelight__crawling_sandwich.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/endersdelight__crispy_skewer.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/endersdelight__ender_paella.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/endersdelight__endermite_stew.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/endersdelight__pearl_pasta.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/endersdelight__strange_eclair.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/endersdelight__stuffed_shulker_bowl.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/endersdelight__twisted_cereal.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/endersdelight__uncanny_cookies.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__assorted_salad.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__bubble_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__chorus_flower_pie.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__chorus_flower_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__chorus_fruit_milk_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__chorus_fruit_pie_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__chorus_fruit_popsicle.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__chorus_fruit_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__dragon_breath_and_chorus_soup.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__dragon_breath_soda.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__dragon_leg_with_sauce.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__dragon_meat_stew.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__end_barbecue_stick.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__end_mixed_salad.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__ender_bamboo_rice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__ender_congee.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__ender_noodle.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__enderman_gristle_stew.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__grilled_shulker.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__roasted_dragon_steak.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__shulker_soup.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__steamed_dragon_egg.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__stir_fried_shulker_meat.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__stuffed_rice_cake.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__apple_pie_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__bacon_and_eggs.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__bacon_sandwich.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__barbecue_stick.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__cabbage_rolls.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__cake_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__chicken_sandwich.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__chocolate_pie_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__dumplings.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__egg_sandwich.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__grilled_salmon.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__hamburger.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__honey_glazed_ham.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__mushroom_rice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__mutton_wrap.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__pasta_with_meatballs.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__pasta_with_mutton_chop.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__ratatouille.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__roast_chicken.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__roasted_mutton_chops.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__shepherds_pie.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__squid_ink_pasta.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__steak_and_potatoes.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__stuffed_potato.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__sweet_berry_cheesecake_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__vegetable_noodles.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__black_cod.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__black_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__blazing_chili.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__coffee.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__coffee_cake_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__dandelion_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__gamblers_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__green_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__green_tea_cookie.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__long_apple_cider.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__long_black_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__long_coffee.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__long_dandelion_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__long_gamblers_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__long_green_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__long_purulent_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__long_rose_hip_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__long_yellow_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__purulent_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__rose_hip_pie_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__rose_hip_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__strong_apple_cider.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__strong_black_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__strong_coffee.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__strong_gamblers_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__strong_green_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__strong_purulent_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__strong_rose_hip_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__strong_yellow_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__tea_curry.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__yellow_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/goldenfood__enchanted_golden_carrot.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/miners_delight__bowl_of_stuffed_squid.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/miners_delight__cave_hamburger.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/miners_delight__cave_soup.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/miners_delight__glow_ink_pasta.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/miners_delight__pasta_with_veggieballs.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/miners_delight__plate_of_fake_meatloaf.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/miners_delight__plate_of_glazed_arachnid_limbs.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/miners_delight__squid_sandwich.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/miners_delight__takoyaki.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/miners_delight__vegan_hamburger.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/miners_delight__vegan_steak_and_potatoes.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/miners_delight__vegan_wrap.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/nethersdelight__grilled_strider.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/nethersdelight__nether_skewer.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/nethersdelight__plate_of_stuffed_hoglin_ham.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/nethersdelight__plate_of_stuffed_hoglin_roast.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/nethersdelight__plate_of_stuffed_hoglin_snout.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/nethersdelight__strider_moss_stew.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/nethersdelight__warped_moldy_meat.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/oceansdelight__baked_tentacle_on_a_stick.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/oceansdelight__bowl_of_guardian_soup.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/oceansdelight__braised_sea_pickle.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/oceansdelight__cooked_stuffed_cod.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/oceansdelight__elder_guardian_roll.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/oceansdelight__fugu_roll.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/oceansdelight__honey_fried_kelp.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/oceansdelight__seagrass_salad.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/oceansdelight__squid_rings.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__aegis_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__apple_cider.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__apple_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__bolvar_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__bottle_mojang_noir.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__chenet_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__cherry_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__chorus_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__clark_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__creepers_crush.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__cristel_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__eiswein.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__glowing_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__jellie_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__jo_special_mixture.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__kelp_cider.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__lilitu_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__magnetic_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__mellohi_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__noir_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__praetorian_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__red_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__solaris_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__stal_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__strad_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__villagers_fright.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vintagedelight__apple_sauce_jar.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vintagedelight__honey_jar.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vintagedelight__nut_mash_jar.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vintagedelight__pepper_jam_jar.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vintagedelight__relish_jar.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vintagedelight__vinegar_jar.json`
- `kubejs/assets/creativeengineering/changelog/1.0.0.md`
- `kubejs/assets/creativeengineering/changelog/1.0.1.md`
- `kubejs/assets/creativeengineering/changelog/1.0.2.md`
- `kubejs/assets/creativeengineering/changelog/1.0.3.md`
- `kubejs/assets/creativeengineering/changelog/1.0.4.md`
- `kubejs/assets/creativeengineering/changelog/1.0.6.md`
- `kubejs/assets/creativeengineering/changelog/1.0.7.md`
- `kubejs/assets/creativeengineering/changelog/1.0.8.md`
- `kubejs/assets/creativeengineering/changelog/1.0.9.md`
- `kubejs/assets/creativeengineering/changelog/1.1.01.md`
- `kubejs/assets/creativeengineering/changelog/1.1.02.md`
- `kubejs/assets/creativeengineering/changelog/1.1.03.md`
- `kubejs/assets/creativeengineering/changelog/1.1.04.md`
- `kubejs/assets/creativeengineering/changelog/1.1.05.md`
- `kubejs/assets/creativeengineering/changelog/1.1.06.md`
- `kubejs/assets/creativeengineering/changelog/1.2.00.md`
- `kubejs/assets/creativeengineering/changelog/1.2.01.md`
- `kubejs/assets/creativeengineering/jei_world/block_growth/generated.json`
- `kubejs/assets/creativeengineering/jei_world/block_growth/manual.json`
- `kubejs/assets/creativeengineering/jei_world/budding/generated.json`
- `kubejs/assets/creativeengineering/jei_world/concrete_hardening/manual.json`
- `kubejs/assets/creativeengineering/jei_world/dyeing/generated.json`
- `kubejs/assets/creativeengineering/jei_world/dyeing/manual.json`
- `kubejs/assets/creativeengineering/jei_world/grass_drops/generated.json`
- `kubejs/assets/creativeengineering/jei_world/jar_interaction/generated.json`
- `kubejs/assets/creativeengineering/jei_world/jar_interaction/manual.json`
- `kubejs/assets/creativeengineering/jei_world/jar_storage/generated.json`
- `kubejs/assets/creativeengineering/jei_world/jar_storage/manual.json`
- `kubejs/assets/creativeengineering/jei_world/knife_drops/generated.json`
- `kubejs/assets/creativeengineering/jei_world/lava_generation/generated.json`
- `kubejs/assets/creativeengineering/jei_world/lava_generation/manual.json`
- `kubejs/assets/creativeengineering/jei_world/lightning/generated.json`
- `kubejs/assets/creativeengineering/jei_world/lightning/manual.json`
- `kubejs/assets/creativeengineering/jei_world/mob_bottling/generated.json`
- `kubejs/assets/creativeengineering/jei_world/mob_bottling/manual.json`
- `kubejs/assets/creativeengineering/jei_world/mob_transformation/manual.json`
- `kubejs/assets/creativeengineering/jei_world/salt/manual.json`
- `kubejs/assets/creativeengineering/jei_world/soaping/generated.json`
- `kubejs/assets/creativeengineering/jei_world/soaping/manual.json`
- `kubejs/assets/creativeengineering/jei_world/stripping/generated.json`
- `kubejs/assets/creativeengineering/jei_world/waxing/generated.json`
- `kubejs/assets/creativeengineering/jei_world/waxing/manual.json`
- `kubejs/assets/creativeengineering/models/block/aluminum_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/aluminum_plate_block.json`
- `kubejs/assets/creativeengineering/models/block/beef_culture_block.json`
- `kubejs/assets/creativeengineering/models/block/brass_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/cast_iron_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/cast_iron_plate_block.json`
- `kubejs/assets/creativeengineering/models/block/cod_culture_block.json`
- `kubejs/assets/creativeengineering/models/block/coil_aluminum.json`
- `kubejs/assets/creativeengineering/models/block/coil_brass.json`
- `kubejs/assets/creativeengineering/models/block/coil_constantan.json`
- `kubejs/assets/creativeengineering/models/block/coil_gold.json`
- `kubejs/assets/creativeengineering/models/block/coil_iron.json`
- `kubejs/assets/creativeengineering/models/block/coil_lead.json`
- `kubejs/assets/creativeengineering/models/block/coil_nickel.json`
- `kubejs/assets/creativeengineering/models/block/coil_silver.json`
- `kubejs/assets/creativeengineering/models/block/coil_steel.json`
- `kubejs/assets/creativeengineering/models/block/coil_zinc.json`
- `kubejs/assets/creativeengineering/models/block/constantan_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/constantan_plate_block.json`
- `kubejs/assets/creativeengineering/models/block/cookie_dough_block.json`
- `kubejs/assets/creativeengineering/models/block/copper_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/cucumber_dough_block.json`
- `kubejs/assets/creativeengineering/models/block/diamond_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/electrum_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/electrum_plate_block.json`
- `kubejs/assets/creativeengineering/models/block/gingerdough_block.json`
- `kubejs/assets/creativeengineering/models/block/gold_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/iron_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/lead_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/lead_plate_block.json`
- `kubejs/assets/creativeengineering/models/block/mutton_culture_block.json`
- `kubejs/assets/creativeengineering/models/block/netherite_plate_block.json`
- `kubejs/assets/creativeengineering/models/block/nickel_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/nickel_plate_block.json`
- `kubejs/assets/creativeengineering/models/block/oat_dough_block.json`
- `kubejs/assets/creativeengineering/models/block/pork_culture_block.json`
- `kubejs/assets/creativeengineering/models/block/poultry_culture_block.json`
- `kubejs/assets/creativeengineering/models/block/prepared_flesh_block.json`
- `kubejs/assets/creativeengineering/models/block/rabbit_culture_block.json`
- `kubejs/assets/creativeengineering/models/block/rose_gold_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/salmon_culture_block.json`
- `kubejs/assets/creativeengineering/models/block/silver_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/silver_plate_block.json`
- `kubejs/assets/creativeengineering/models/block/sourdough_block.json`
- `kubejs/assets/creativeengineering/models/block/steel_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/steel_plate_block.json`
- `kubejs/assets/creativeengineering/models/block/sweet_potato_dough_block.json`
- `kubejs/assets/creativeengineering/models/block/uranium_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/uranium_plate_block.json`
- `kubejs/assets/creativeengineering/models/block/zinc_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/zinc_plate_block.json`
- `kubejs/assets/creativeengineering/models/item/aluminum_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/aluminum_plate_block.json`
- `kubejs/assets/creativeengineering/models/item/amethyst_dust.json`
- `kubejs/assets/creativeengineering/models/item/amethyst_lens.json`
- `kubejs/assets/creativeengineering/models/item/beef_culture_block.json`
- `kubejs/assets/creativeengineering/models/item/brass_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/cast_iron_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/cast_iron_plate_block.json`
- `kubejs/assets/creativeengineering/models/item/cob_pipe.json`
- `kubejs/assets/creativeengineering/models/item/cob_pipe_3d.json`
- `kubejs/assets/creativeengineering/models/item/cod_culture_block.json`
- `kubejs/assets/creativeengineering/models/item/coil_aluminum.json`
- `kubejs/assets/creativeengineering/models/item/coil_brass.json`
- `kubejs/assets/creativeengineering/models/item/coil_constantan.json`
- `kubejs/assets/creativeengineering/models/item/coil_gold.json`
- `kubejs/assets/creativeengineering/models/item/coil_iron.json`
- `kubejs/assets/creativeengineering/models/item/coil_lead.json`
- `kubejs/assets/creativeengineering/models/item/coil_nickel.json`
- `kubejs/assets/creativeengineering/models/item/coil_silver.json`
- `kubejs/assets/creativeengineering/models/item/coil_steel.json`
- `kubejs/assets/creativeengineering/models/item/coil_zinc.json`
- `kubejs/assets/creativeengineering/models/item/component_aluminum.json`
- `kubejs/assets/creativeengineering/models/item/component_brass.json`
- `kubejs/assets/creativeengineering/models/item/component_constantan.json`
- `kubejs/assets/creativeengineering/models/item/component_copper.json`
- `kubejs/assets/creativeengineering/models/item/component_diamond.json`
- `kubejs/assets/creativeengineering/models/item/component_electrum.json`
- `kubejs/assets/creativeengineering/models/item/component_gold.json`
- `kubejs/assets/creativeengineering/models/item/component_lead.json`
- `kubejs/assets/creativeengineering/models/item/component_netherite.json`
- `kubejs/assets/creativeengineering/models/item/component_nickel.json`
- `kubejs/assets/creativeengineering/models/item/component_silver.json`
- `kubejs/assets/creativeengineering/models/item/component_uranium.json`
- `kubejs/assets/creativeengineering/models/item/component_zinc.json`
- `kubejs/assets/creativeengineering/models/item/constantan_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/constantan_plate_block.json`
- `kubejs/assets/creativeengineering/models/item/cookie_dough_block.json`
- `kubejs/assets/creativeengineering/models/item/copper_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/cucumber_dough_block.json`
- `kubejs/assets/creativeengineering/models/item/culture_beef.json`
- `kubejs/assets/creativeengineering/models/item/culture_cod.json`
- `kubejs/assets/creativeengineering/models/item/culture_mutton.json`
- `kubejs/assets/creativeengineering/models/item/culture_pork.json`
- `kubejs/assets/creativeengineering/models/item/culture_poultry.json`
- `kubejs/assets/creativeengineering/models/item/culture_rabbit.json`
- `kubejs/assets/creativeengineering/models/item/culture_salmon.json`
- `kubejs/assets/creativeengineering/models/item/diamond_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/electrum_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/electrum_plate_block.json`
- `kubejs/assets/creativeengineering/models/item/felsic_scrap.json`
- `kubejs/assets/creativeengineering/models/item/gingerdough_block.json`
- `kubejs/assets/creativeengineering/models/item/gold_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/iron_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/lead_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/lead_plate_block.json`
- `kubejs/assets/creativeengineering/models/item/lingering_potion_bucket.json`
- `kubejs/assets/creativeengineering/models/item/mutton_culture_block.json`
- `kubejs/assets/creativeengineering/models/item/netherite_plate_block.json`
- `kubejs/assets/creativeengineering/models/item/nickel_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/nickel_plate_block.json`
- `kubejs/assets/creativeengineering/models/item/oat_dough_block.json`
- `kubejs/assets/creativeengineering/models/item/pork_culture_block.json`
- `kubejs/assets/creativeengineering/models/item/potion_bucket.json`
- `kubejs/assets/creativeengineering/models/item/poultry_culture_block.json`
- `kubejs/assets/creativeengineering/models/item/prepared_flesh_block.json`
- `kubejs/assets/creativeengineering/models/item/rabbit_culture_block.json`
- `kubejs/assets/creativeengineering/models/item/rose_gold_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/salmon_culture_block.json`
- `kubejs/assets/creativeengineering/models/item/sample_syringe.json`
- `kubejs/assets/creativeengineering/models/item/seasoned/cheese.json`
- `kubejs/assets/creativeengineering/models/item/seasoned/garlic.json`
- `kubejs/assets/creativeengineering/models/item/seasoned/onion.json`
- `kubejs/assets/creativeengineering/models/item/seasoned/sugar.json`
- `kubejs/assets/creativeengineering/models/item/seasoned/void_pepper.json`
- `kubejs/assets/creativeengineering/models/item/silver_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/silver_plate_block.json`
- `kubejs/assets/creativeengineering/models/item/sourdough_block.json`
- `kubejs/assets/creativeengineering/models/item/splash_potion_bucket.json`
- `kubejs/assets/creativeengineering/models/item/steel_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/steel_plate_block.json`
- `kubejs/assets/creativeengineering/models/item/sweet_potato_dough_block.json`
- `kubejs/assets/creativeengineering/models/item/uranium_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/uranium_plate_block.json`
- `kubejs/assets/creativeengineering/models/item/wirecoil_aluminum.json`
- `kubejs/assets/creativeengineering/models/item/wirecoil_brass.json`
- `kubejs/assets/creativeengineering/models/item/wirecoil_constantan.json`
- `kubejs/assets/creativeengineering/models/item/wirecoil_gold.json`
- `kubejs/assets/creativeengineering/models/item/wirecoil_iron.json`
- `kubejs/assets/creativeengineering/models/item/wirecoil_lead.json`
- `kubejs/assets/creativeengineering/models/item/wirecoil_nickel.json`
- `kubejs/assets/creativeengineering/models/item/wirecoil_silver.json`
- `kubejs/assets/creativeengineering/models/item/wirecoil_zinc.json`
- `kubejs/assets/creativeengineering/models/item/wood_pellets.json`
- `kubejs/assets/creativeengineering/models/item/zinc_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/zinc_plate_block.json`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_aluminum_side.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_aluminum_top.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_brass_side.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_brass_top.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_constantan_side.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_constantan_top.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_gold_side.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_gold_top.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_iron_side.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_iron_top.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_lead_side.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_lead_top.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_nickel_side.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_nickel_top.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_silver_side.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_silver_top.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_steel_side.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_steel_top.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_zinc_side.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_zinc_top.png`
- `kubejs/assets/creativeengineering/textures/block/culture_block/beef_culture_block.png`
- `kubejs/assets/creativeengineering/textures/block/culture_block/cod_culture_block.png`
- `kubejs/assets/creativeengineering/textures/block/culture_block/mutton_culture_block.png`
- `kubejs/assets/creativeengineering/textures/block/culture_block/pork_culture_block.png`
- `kubejs/assets/creativeengineering/textures/block/culture_block/poultry_culture_block.png`
- `kubejs/assets/creativeengineering/textures/block/culture_block/rabbit_culture_block.png`
- `kubejs/assets/creativeengineering/textures/block/culture_block/salmon_culture_block.png`
- `kubejs/assets/creativeengineering/textures/block/dark_fire_0.png`
- `kubejs/assets/creativeengineering/textures/block/dark_fire_0.png.mcmeta`
- `kubejs/assets/creativeengineering/textures/block/dark_fire_1.png`
- `kubejs/assets/creativeengineering/textures/block/dark_fire_1.png.mcmeta`
- `kubejs/assets/creativeengineering/textures/block/dough_block/cookie_dough_block.png`
- `kubejs/assets/creativeengineering/textures/block/dough_block/cucumber_dough_block.png`
- `kubejs/assets/creativeengineering/textures/block/dough_block/gingerdough_block.png`
- `kubejs/assets/creativeengineering/textures/block/dough_block/oat_dough_block.png`
- `kubejs/assets/creativeengineering/textures/block/dough_block/sourdough_block.png`
- `kubejs/assets/creativeengineering/textures/block/dough_block/sweet_potato_dough_block.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/aluminum_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/brass_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/cast_iron_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/constantan_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/copper_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/diamond_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/electrum_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/gold_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/iron_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/lead_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/nickel_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/rose_gold_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/silver_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/steel_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/uranium_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/zinc_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/plate_block/aluminum_plate_block.png`
- `kubejs/assets/creativeengineering/textures/block/plate_block/cast_iron_plate_block.png`
- `kubejs/assets/creativeengineering/textures/block/plate_block/constantan_plate_block.png`
- `kubejs/assets/creativeengineering/textures/block/plate_block/electrum_plate_block.png`
- `kubejs/assets/creativeengineering/textures/block/plate_block/lead_plate_block.png`
- `kubejs/assets/creativeengineering/textures/block/plate_block/netherite_plate_block.png`
- `kubejs/assets/creativeengineering/textures/block/plate_block/nickel_plate_block.png`
- `kubejs/assets/creativeengineering/textures/block/plate_block/silver_plate_block.png`
- `kubejs/assets/creativeengineering/textures/block/plate_block/steel_plate_block.png`
- `kubejs/assets/creativeengineering/textures/block/plate_block/uranium_plate_block.png`
- `kubejs/assets/creativeengineering/textures/block/plate_block/zinc_plate_block.png`
- `kubejs/assets/creativeengineering/textures/block/prepared_flesh_block.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/copper_shield_base.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/copper_shield_base_nopattern.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/diamond_shield_base.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/diamond_shield_base_nopattern.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/dragon_shield_base.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/dragon_shield_base_nopattern.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/echo_shield_base.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/echo_shield_base_nopattern.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/felsic_shield_base.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/felsic_shield_base_nopattern.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/gold_shield_base.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/gold_shield_base_nopattern.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/netherite_shield_base.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/netherite_shield_base_nopattern.png`
- `kubejs/assets/creativeengineering/textures/item/air_brake.png`
- `kubejs/assets/creativeengineering/textures/item/amethyst_dust.png`
- `kubejs/assets/creativeengineering/textures/item/amethyst_lens.png`
- `kubejs/assets/creativeengineering/textures/item/arrow_fletching.png`
- `kubejs/assets/creativeengineering/textures/item/baking_sheet.png`
- `kubejs/assets/creativeengineering/textures/item/bayberry_tea.png`
- `kubejs/assets/creativeengineering/textures/item/brass_grit.png`
- `kubejs/assets/creativeengineering/textures/item/brass_wire.png`
- `kubejs/assets/creativeengineering/textures/item/cake_pan.png`
- `kubejs/assets/creativeengineering/textures/item/canned_apple.png`
- `kubejs/assets/creativeengineering/textures/item/canned_banana.png`
- `kubejs/assets/creativeengineering/textures/item/canned_beetroot.png`
- `kubejs/assets/creativeengineering/textures/item/canned_bell_pepper.png`
- `kubejs/assets/creativeengineering/textures/item/canned_cabbage.png`
- `kubejs/assets/creativeengineering/textures/item/canned_cantaloupe.png`
- `kubejs/assets/creativeengineering/textures/item/canned_carrot.png`
- `kubejs/assets/creativeengineering/textures/item/canned_cherry.png`
- `kubejs/assets/creativeengineering/textures/item/canned_cranberry.png`
- `kubejs/assets/creativeengineering/textures/item/canned_glow_berry.png`
- `kubejs/assets/creativeengineering/textures/item/canned_gongylidia.png`
- `kubejs/assets/creativeengineering/textures/item/canned_melon.png`
- `kubejs/assets/creativeengineering/textures/item/canned_mulberry.png`
- `kubejs/assets/creativeengineering/textures/item/canned_onion.png`
- `kubejs/assets/creativeengineering/textures/item/canned_potato.png`
- `kubejs/assets/creativeengineering/textures/item/canned_pumpkin.png`
- `kubejs/assets/creativeengineering/textures/item/canned_raw_beef.png`
- `kubejs/assets/creativeengineering/textures/item/canned_raw_cod.png`
- `kubejs/assets/creativeengineering/textures/item/canned_raw_mutton.png`
- `kubejs/assets/creativeengineering/textures/item/canned_raw_pork.png`
- `kubejs/assets/creativeengineering/textures/item/canned_raw_salmon.png`
- `kubejs/assets/creativeengineering/textures/item/canned_salmonberry.png`
- `kubejs/assets/creativeengineering/textures/item/canned_strawberry.png`
- `kubejs/assets/creativeengineering/textures/item/canned_sweet_berry.png`
- `kubejs/assets/creativeengineering/textures/item/canned_tomato.png`
- `kubejs/assets/creativeengineering/textures/item/carrot_tea.png`
- `kubejs/assets/creativeengineering/textures/item/cast_iron_grit.png`
- `kubejs/assets/creativeengineering/textures/item/cheese_toast.png`
- `kubejs/assets/creativeengineering/textures/item/cob_pipe.png`
- `kubejs/assets/creativeengineering/textures/item/cob_pipe_uv.png`
- `kubejs/assets/creativeengineering/textures/item/component_aluminum.png`
- `kubejs/assets/creativeengineering/textures/item/component_brass.png`
- `kubejs/assets/creativeengineering/textures/item/component_constantan.png`
- `kubejs/assets/creativeengineering/textures/item/component_copper.png`
- `kubejs/assets/creativeengineering/textures/item/component_diamond.png`
- `kubejs/assets/creativeengineering/textures/item/component_electrum.png`
- `kubejs/assets/creativeengineering/textures/item/component_gold.png`
- `kubejs/assets/creativeengineering/textures/item/component_lead.png`
- `kubejs/assets/creativeengineering/textures/item/component_netherite.png`
- `kubejs/assets/creativeengineering/textures/item/component_nickel.png`
- `kubejs/assets/creativeengineering/textures/item/component_silver.png`
- `kubejs/assets/creativeengineering/textures/item/component_uranium.png`
- `kubejs/assets/creativeengineering/textures/item/component_zinc.png`
- `kubejs/assets/creativeengineering/textures/item/constantan_wire.png`
- `kubejs/assets/creativeengineering/textures/item/cookie_dough.png`
- `kubejs/assets/creativeengineering/textures/item/corn_delight_art_notice.txt`
- `kubejs/assets/creativeengineering/textures/item/corn_popsicle.png`
- `kubejs/assets/creativeengineering/textures/item/corncob.png`
- `kubejs/assets/creativeengineering/textures/item/cornmeal.png`
- `kubejs/assets/creativeengineering/textures/item/culture_beef.png`
- `kubejs/assets/creativeengineering/textures/item/culture_cod.png`
- `kubejs/assets/creativeengineering/textures/item/culture_mutton.png`
- `kubejs/assets/creativeengineering/textures/item/culture_pork.png`
- `kubejs/assets/creativeengineering/textures/item/culture_poultry.png`
- `kubejs/assets/creativeengineering/textures/item/culture_rabbit.png`
- `kubejs/assets/creativeengineering/textures/item/culture_salmon.png`
- `kubejs/assets/creativeengineering/textures/item/drink_rules_art_notice.txt`
- `kubejs/assets/creativeengineering/textures/item/echo_axe.png`
- `kubejs/assets/creativeengineering/textures/item/echo_axe.png.mcmeta`
- `kubejs/assets/creativeengineering/textures/item/echo_hoe.png`
- `kubejs/assets/creativeengineering/textures/item/echo_hoe.png.mcmeta`
- `kubejs/assets/creativeengineering/textures/item/echo_pickaxe.png`
- `kubejs/assets/creativeengineering/textures/item/echo_pickaxe.png.mcmeta`
- `kubejs/assets/creativeengineering/textures/item/echo_shovel.png`
- `kubejs/assets/creativeengineering/textures/item/echo_shovel.png.mcmeta`
- `kubejs/assets/creativeengineering/textures/item/felsic_scrap.png`
- `kubejs/assets/creativeengineering/textures/item/frosting.png`
- `kubejs/assets/creativeengineering/textures/item/glowing_calamari.png`
- `kubejs/assets/creativeengineering/textures/item/glowing_calamari_art_notice.txt`
- `kubejs/assets/creativeengineering/textures/item/glowing_calamari_roll.png`
- `kubejs/assets/creativeengineering/textures/item/glowing_calamari_slice.png`
- `kubejs/assets/creativeengineering/textures/item/gold_wire.png`
- `kubejs/assets/creativeengineering/textures/item/hamimelon_tea.png`
- `kubejs/assets/creativeengineering/textures/item/hawberry_juice.png`
- `kubejs/assets/creativeengineering/textures/item/iron_wire.png`
- `kubejs/assets/creativeengineering/textures/item/kelp_encrusted_cod.png`
- `kubejs/assets/creativeengineering/textures/item/kelp_encrusted_cod_art_notice.txt`
- `kubejs/assets/creativeengineering/textures/item/kiwi_tea.png`
- `kubejs/assets/creativeengineering/textures/item/lemon_tea.png`
- `kubejs/assets/creativeengineering/textures/item/lingering_potion_bucket.png`
- `kubejs/assets/creativeengineering/textures/item/lingering_potion_bucket_liquid.png`
- `kubejs/assets/creativeengineering/textures/item/lychee_juice.png`
- `kubejs/assets/creativeengineering/textures/item/mango_juice.png`
- `kubejs/assets/creativeengineering/textures/item/mangosteen_juice.png`
- `kubejs/assets/creativeengineering/textures/item/melon_tea.png`
- `kubejs/assets/creativeengineering/textures/item/more_delight_art_notice.txt`
- `kubejs/assets/creativeengineering/textures/item/mortar_and_pestle.png`
- `kubejs/assets/creativeengineering/textures/item/nickel_wire.png`
- `kubejs/assets/creativeengineering/textures/item/orange_tea.png`
- `kubejs/assets/creativeengineering/textures/item/peach_juice.png`
- `kubejs/assets/creativeengineering/textures/item/pear_tea.png`
- `kubejs/assets/creativeengineering/textures/item/pickled_sea_pickle.png`
- `kubejs/assets/creativeengineering/textures/item/pie_tin.png`
- `kubejs/assets/creativeengineering/textures/item/potion_bucket.png`
- `kubejs/assets/creativeengineering/textures/item/potion_bucket_liquid.png`
- `kubejs/assets/creativeengineering/textures/item/powdered_sugar.png`
- `kubejs/assets/creativeengineering/textures/item/rose_gold_nugget.png`
- `kubejs/assets/creativeengineering/textures/item/rose_gold_rod.png`
- `kubejs/assets/creativeengineering/textures/item/sample_syringe.png`
- `kubejs/assets/creativeengineering/textures/item/seasoned/cheese.png`
- `kubejs/assets/creativeengineering/textures/item/seasoned/garlic.png`
- `kubejs/assets/creativeengineering/textures/item/seasoned/onion.png`
- `kubejs/assets/creativeengineering/textures/item/seasoned/sugar.png`
- `kubejs/assets/creativeengineering/textures/item/seasoned/void_pepper.png`
- `kubejs/assets/creativeengineering/textures/item/silver_wire.png`
- `kubejs/assets/creativeengineering/textures/item/splash_potion_bucket.png`
- `kubejs/assets/creativeengineering/textures/item/splash_potion_bucket_liquid.png`
- `kubejs/assets/creativeengineering/textures/item/spool.png`
- `kubejs/assets/creativeengineering/textures/item/transmitter.png`
- `kubejs/assets/creativeengineering/textures/item/turnip_tea.png`
- `kubejs/assets/creativeengineering/textures/item/wirecoil_aluminum.png`
- `kubejs/assets/creativeengineering/textures/item/wirecoil_brass.png`
- `kubejs/assets/creativeengineering/textures/item/wirecoil_constantan.png`
- `kubejs/assets/creativeengineering/textures/item/wirecoil_gold.png`
- `kubejs/assets/creativeengineering/textures/item/wirecoil_iron.png`
- `kubejs/assets/creativeengineering/textures/item/wirecoil_lead.png`
- `kubejs/assets/creativeengineering/textures/item/wirecoil_nickel.png`
- `kubejs/assets/creativeengineering/textures/item/wirecoil_silver.png`
- `kubejs/assets/creativeengineering/textures/item/wirecoil_zinc.png`
- `kubejs/assets/creativeengineering/textures/item/wood_pellets.png`
- `kubejs/assets/creativeengineering/textures/item/zinc_grit.png`
- `kubejs/assets/creativeengineering/textures/item/zinc_plate.png`
- `kubejs/assets/creativeengineering/textures/item/zinc_wire.png`
- `kubejs/assets/creativeengineering/textures/mob_effect/magic_resistance.png`
- `kubejs/assets/jrftl/textures/item/prepared_flesh.png`
- `kubejs/client_scripts/fluid_jei.js`
- `kubejs/client_scripts/jei_order.js`
- `kubejs/data/creativeengineering/forge/biome_modifier/azaleabloom_lush_caves.json`
- `kubejs/data/creativeengineering/forge/biome_modifier/driftwood_land_beach.json`
- `kubejs/data/creativeengineering/forge/biome_modifier/driftwood_land_extra.json`
- `kubejs/data/creativeengineering/forge/biome_modifier/driftwood_land_swamp.json`
- `kubejs/data/creativeengineering/forge/biome_modifier/felsic_ore_crystal_peaks.json`
- `kubejs/data/creativeengineering/forge/biome_modifier/felsic_ore_end_barrens.json`
- `kubejs/data/creativeengineering/forge/biome_modifier/felsic_ore_end_highlands.json`
- `kubejs/data/creativeengineering/forge/biome_modifier/felsic_ore_end_midlands.json`
- `kubejs/data/creativeengineering/forge/biome_modifier/felsic_ore_shadowlands.json`
- `kubejs/data/creativeengineering/forge/biome_modifier/felsic_ore_void_barrens.json`
- `kubejs/data/creativeengineering/forge/biome_modifier/moobloom_cows.json`
- `kubejs/data/creativeengineering/forge/biome_modifier/nether_worldgen/scarlet_mountains_crimson.json`
- `kubejs/data/creativeengineering/forge/biome_modifier/vintage_wild_ghost_peppers.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/acacia_blossom_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/adzuki_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/aurorasoup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/bat_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/bayberry_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/bell_pepper_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/blazing_chili.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/bone_broth.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/broccoli_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/cacciatore.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/carrot_juice.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/carrot_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/cauliflower_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/cave_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/cavern_explorer_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/chorus_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/corn_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/creamy_morel_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/creamy_onion_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/dandelion_juice.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/dragon_breath_and_chorus_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/enchanted_golden_beetroot_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/enchanted_golden_mushroom_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/enchanted_golden_rabbit_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/enderman_gristle_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/endermite_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/fermented_garlic_honey.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/fig_chicken_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/fish_egg_noodle_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/garlic_chicken_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/ghostly_chili.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/glimmeringchowder.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/glow_squid_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/golden_beetroot_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/golden_mushroom_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/golden_rabbit_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/guardiansoup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/insect_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/kangaroo_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/miso_with_bamboo_sprouts.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/noodle_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/nut_milk.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/oatmeal.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/pickle_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/shrimp_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/shulker_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/sinigang.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/slimestew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/strider_moss_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/turnip_beef_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/turnip_water.json`
- `kubejs/data/creativeengineering/worldgen/configured_feature/felsic_ore.json`
- `kubejs/data/creativeengineering/worldgen/configured_feature/wild/brown_mushroom_colonies.json`
- `kubejs/data/creativeengineering/worldgen/configured_feature/wild/cave_carrots.json`
- `kubejs/data/creativeengineering/worldgen/configured_feature/wild/inky_cap_mushroom_colonies.json`
- `kubejs/data/creativeengineering/worldgen/configured_feature/wild/morel_mushroom_colonies.json`
- `kubejs/data/creativeengineering/worldgen/configured_feature/wild/red_mushroom_colonies.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/driftwood_land/beach.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/driftwood_land/extra.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/driftwood_land/swamp.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/felsic_ore_crystal_peaks.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/felsic_ore_end_barrens.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/felsic_ore_end_highlands.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/felsic_ore_end_midlands.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/felsic_ore_shadowlands.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/felsic_ore_void_barrens.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/meta/deadwood_fallen_log_acacia.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/meta/deadwood_fallen_log_birch.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/meta/deadwood_fallen_log_cherry.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/meta/deadwood_fallen_log_jungle.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/meta/deadwood_fallen_log_oak.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/meta/deadwood_fallen_log_spruce.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/meta/deadwood_stump_acacia.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/meta/deadwood_stump_birch.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/meta/deadwood_stump_cherry.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/meta/deadwood_stump_jungle.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/meta/deadwood_stump_oak.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/meta/deadwood_stump_spruce.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/meta/flotilla_driftwood.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/brown_mushroom_colonies.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/cave_carrots/core.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/cave_carrots/deep.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/cave_carrots/high.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/brown_colonies_cave.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/huge_inky_cap_fields.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/huge_inky_cap_sparse.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/huge_morel_fields.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/huge_morel_sparse.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/inky_cap_colonies_cave.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/inky_cap_colonies_fields.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/inky_cap_colonies_sparse.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/inky_cap_patch_cave.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/inky_cap_patch_fields.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/inky_cap_patch_sparse.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/morel_colonies_cave.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/morel_colonies_fields.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/morel_colonies_sparse.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/morel_patch_cave.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/morel_patch_fields.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/morel_patch_sparse.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/red_colonies_cave.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/red_mushroom_colonies.json`
- `kubejs/data/creativeengineering/worldgen/structure/sky_island.json`
- `kubejs/data/creativeengineering/worldgen/structure/waystone_ruin_part.json`
- `kubejs/data/creativeengineering/worldgen/template_pool/sky_island.json`
- `kubejs/data/creativeengineering/worldgen/template_pool/waystone_ruin_part.json`
- `kubejs/data/endersdelight/loot_modifiers/scavenging_shulker_mollusk_from_shulker.json`
- `kubejs/data/felsic_gear/loot_tables/blocks/felsic_block.json`
- `kubejs/data/vintagedelight/worldgen/configured_feature/patch_salt.json`
- `kubejs/server_scripts/_lib/export_io.js`
- `kubejs/server_scripts/_lib/java_guard.js`
- `kubejs/server_scripts/_lib/removed_item_tags.js`
- `kubejs/server_scripts/engineering/blueprints.js`
- `kubejs/server_scripts/engineering/components.js`
- `kubejs/server_scripts/engineering/computing.js`
- `kubejs/server_scripts/engineering/create_utilities.js`
- `kubejs/server_scripts/engineering/crystal.js`
- `kubejs/server_scripts/engineering/dreams_desires.js`
- `kubejs/server_scripts/engineering/dust.js`
- `kubejs/server_scripts/engineering/end.js`
- `kubejs/server_scripts/engineering/fabric.js`
- `kubejs/server_scripts/engineering/health.js`
- `kubejs/server_scripts/engineering/laser_cutting.js`
- `kubejs/server_scripts/engineering/mechanisms.js`
- `kubejs/server_scripts/engineering/mob_resources.js`
- `kubejs/server_scripts/engineering/music.js`
- `kubejs/server_scripts/engineering/oil.js`
- `kubejs/server_scripts/engineering/pneumatic.js`
- `kubejs/server_scripts/engineering/power.js`
- `kubejs/server_scripts/engineering/process.js`
- `kubejs/server_scripts/engineering/redstone.js`
- `kubejs/server_scripts/engineering/resource_blocks.js`
- `kubejs/server_scripts/engineering/transport.js`
- `kubejs/server_scripts/engineering/vibrating.js`
- `kubejs/server_scripts/equipment/archery.js`
- `kubejs/server_scripts/equipment/bullets.js`
- `kubejs/server_scripts/equipment/camera_bag.js`
- `kubejs/server_scripts/equipment/dragon_autorepair.js`
- `kubejs/server_scripts/equipment/end_gear.js`
- `kubejs/server_scripts/equipment/shield.js`
- `kubejs/server_scripts/equipment/stepstool.js`
- `kubejs/server_scripts/magic/enchants.js`
- `kubejs/server_scripts/magic/progression.js`
- `kubejs/server_scripts/magic/sculk.js`
- `kubejs/server_scripts/magic/storage.js`
- `kubejs/server_scripts/magic/xp.js`
- `kubejs/server_scripts/metal/metal_base_materials.js`
- `kubejs/server_scripts/metal/metal_building.js`
- `kubejs/server_scripts/metal/misc_metal_crafts.js`
- `kubejs/server_scripts/other/backpack_skins.js`
- `kubejs/server_scripts/tags/engineeringtags.js`
- `kubejs/server_scripts/tags/equipmenttags.js`
- `kubejs/server_scripts/tags/fluidtags.js`
- `kubejs/server_scripts/tags/metaltags.js`
- `kubejs/server_scripts/tags/storageblocktags.js`
- `kubejs/server_scripts/tags/wood_tags.js`
- `kubejs/server_scripts/wood/ash.js`
- `kubejs/server_scripts/wood/bark.js`
- `kubejs/server_scripts/wood/compost.js`
- `kubejs/server_scripts/wood/sawdust.js`
- `kubejs/server_scripts/wood/smoked_wood.js`
- `kubejs/server_scripts/wood/wood_types.js`
- `kubejs/startup_scripts/_lib/block_dict.js`
- `kubejs/startup_scripts/_lib/effect_dict.js`
- `kubejs/startup_scripts/_lib/fluid_dict.js`
- `kubejs/startup_scripts/_lib/food_dict.js`
- `kubejs/startup_scripts/_lib/food_grammar.js`
- `kubejs/startup_scripts/_lib/item_dict.js`
- `kubejs/startup_scripts/_lib/item_merges.js`
- `kubejs/startup_scripts/_lib/misc_dict.js`
- `kubejs/startup_scripts/_lib/multiblock_dict.js`
- `kubejs/startup_scripts/_lib/removed_items.js`
- `kubejs/startup_scripts/_lib/removed_woods.js`
- `kubejs/startup_scripts/_lib/tool_dict.js`
- `kubejs/startup_scripts/changes/transition_items.js`
- `kubejs/startup_scripts/func/jei_order.js`
- `kubejs/startup_scripts/func/trade_helper.js`
- `kubejs/startup_scripts/func/tune_armor.js`
- `kubejs/startup_scripts/func/tune_tools.js`
- `kubejs/startup_scripts/items/air_brake.js`
- `kubejs/startup_scripts/items/coil_blocks.js`
- `kubejs/startup_scripts/items/components.js`
- `kubejs/startup_scripts/items/dust_piles.js`
- `kubejs/startup_scripts/items/echo_tools.js`
- `kubejs/startup_scripts/items/misc_items.js`
- `kubejs/startup_scripts/items/plate_blocks.js`
- `kubejs/startup_scripts/items/stepstools.js`
- `kubejs/startup_scripts/items/wood.js`
- `mods/creativedelight-1.0.0.jar`
- `mods/creativeengineering-1.1.08.jar`

</details>

<details><summary>Delete on the client (869, also in removals_client.txt)</summary>

- `config/blockheads_additions-common.toml`
- `config/creativeengineering-common.toml`
- `config/creativeengineering-swaps.toml`
- `config/incubation_additions-common.toml`
- `kubejs/assets/creativedelight/textures/block/treated_stick.png`
- `kubejs/assets/creativedelight/textures/block/treated_stick_cross.png`
- `kubejs/assets/creativeengineering/blockstates/aluminum_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/aluminum_plate_block.json`
- `kubejs/assets/creativeengineering/blockstates/beef_culture_block.json`
- `kubejs/assets/creativeengineering/blockstates/brass_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/cast_iron_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/cast_iron_plate_block.json`
- `kubejs/assets/creativeengineering/blockstates/cod_culture_block.json`
- `kubejs/assets/creativeengineering/blockstates/coil_aluminum.json`
- `kubejs/assets/creativeengineering/blockstates/coil_brass.json`
- `kubejs/assets/creativeengineering/blockstates/coil_constantan.json`
- `kubejs/assets/creativeengineering/blockstates/coil_gold.json`
- `kubejs/assets/creativeengineering/blockstates/coil_iron.json`
- `kubejs/assets/creativeengineering/blockstates/coil_lead.json`
- `kubejs/assets/creativeengineering/blockstates/coil_nickel.json`
- `kubejs/assets/creativeengineering/blockstates/coil_silver.json`
- `kubejs/assets/creativeengineering/blockstates/coil_steel.json`
- `kubejs/assets/creativeengineering/blockstates/coil_zinc.json`
- `kubejs/assets/creativeengineering/blockstates/constantan_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/constantan_plate_block.json`
- `kubejs/assets/creativeengineering/blockstates/cookie_dough_block.json`
- `kubejs/assets/creativeengineering/blockstates/copper_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/cucumber_dough_block.json`
- `kubejs/assets/creativeengineering/blockstates/diamond_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/electrum_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/electrum_plate_block.json`
- `kubejs/assets/creativeengineering/blockstates/gingerdough_block.json`
- `kubejs/assets/creativeengineering/blockstates/gold_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/iron_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/lead_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/lead_plate_block.json`
- `kubejs/assets/creativeengineering/blockstates/mutton_culture_block.json`
- `kubejs/assets/creativeengineering/blockstates/netherite_plate_block.json`
- `kubejs/assets/creativeengineering/blockstates/nickel_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/nickel_plate_block.json`
- `kubejs/assets/creativeengineering/blockstates/oat_dough_block.json`
- `kubejs/assets/creativeengineering/blockstates/pork_culture_block.json`
- `kubejs/assets/creativeengineering/blockstates/poultry_culture_block.json`
- `kubejs/assets/creativeengineering/blockstates/prepared_flesh_block.json`
- `kubejs/assets/creativeengineering/blockstates/rabbit_culture_block.json`
- `kubejs/assets/creativeengineering/blockstates/rose_gold_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/salmon_culture_block.json`
- `kubejs/assets/creativeengineering/blockstates/silver_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/silver_plate_block.json`
- `kubejs/assets/creativeengineering/blockstates/sourdough_block.json`
- `kubejs/assets/creativeengineering/blockstates/steel_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/steel_plate_block.json`
- `kubejs/assets/creativeengineering/blockstates/sweet_potato_dough_block.json`
- `kubejs/assets/creativeengineering/blockstates/uranium_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/uranium_plate_block.json`
- `kubejs/assets/creativeengineering/blockstates/zinc_dust_pile.json`
- `kubejs/assets/creativeengineering/blockstates/zinc_plate_block.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__adzuki_cake_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__banana_cake_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__cherry_cookie.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__chocolate_cake_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__duck_noodles.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__escargot.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__maple_cookie.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__mint_cake_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__mulberry_cookie.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__perch_with_mushrooms.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__pickerelweed_juice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__pike_with_beetroot.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__slabdish.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__strawberry_cake_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/abnormals_delight__vanilla_cake_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__acacia_blossom_soup.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__bison_burger.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__bunfungus_sandwich.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__gongylidia_bruschetta.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__kangaroo_pasta.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__kangaroo_stew.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__lobster_pasta.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__maggot_salad.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/brewinandchewin__cheesy_pasta.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/brewinandchewin__ham_and_cheese_sandwich.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/brewinandchewin__horror_lasagna.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/brewinandchewin__quiche_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/brewinandchewin__scarlet_pierogi.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/brewinandchewin__vegetable_omelet.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__classic_corn_dog.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__corn_soup.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__cornbread_stuffing.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__creamed_corn.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__creamy_corn_drink.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__grilled_corn.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__nachos_bowl.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__taco.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/create_central_kitchen__pumpkin_pie_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__berry_matcha_latte.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__cheeseburger.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__cooked_marshmallow_stick.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__deluxe_cheeseburger.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__ender_nectar.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__field_salad.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__matcha_ice_cream.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__matcha_latte.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__nut_butter_and_jelly_sandwich.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__pumpkin_pie_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__salmonberry_ice_cream.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__salmonberry_pie_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__sinigang.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__smore.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/endersdelight__chorus_juice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/endersdelight__chorus_pie_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/endersdelight__chorus_stew.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/endersdelight__crawling_sandwich.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/endersdelight__crispy_skewer.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/endersdelight__ender_paella.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/endersdelight__endermite_stew.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/endersdelight__pearl_pasta.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/endersdelight__strange_eclair.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/endersdelight__stuffed_shulker_bowl.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/endersdelight__twisted_cereal.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/endersdelight__uncanny_cookies.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__assorted_salad.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__bubble_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__chorus_flower_pie.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__chorus_flower_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__chorus_fruit_milk_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__chorus_fruit_pie_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__chorus_fruit_popsicle.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__chorus_fruit_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__dragon_breath_and_chorus_soup.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__dragon_breath_soda.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__dragon_leg_with_sauce.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__dragon_meat_stew.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__end_barbecue_stick.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__end_mixed_salad.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__ender_bamboo_rice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__ender_congee.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__ender_noodle.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__enderman_gristle_stew.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__grilled_shulker.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__roasted_dragon_steak.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__shulker_soup.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__steamed_dragon_egg.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__stir_fried_shulker_meat.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/ends_delight__stuffed_rice_cake.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__apple_pie_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__bacon_and_eggs.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__bacon_sandwich.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__barbecue_stick.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__cabbage_rolls.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__cake_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__chicken_sandwich.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__chocolate_pie_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__dumplings.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__egg_sandwich.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__grilled_salmon.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__hamburger.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__honey_glazed_ham.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__mushroom_rice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__mutton_wrap.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__pasta_with_meatballs.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__pasta_with_mutton_chop.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__ratatouille.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__roast_chicken.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__roasted_mutton_chops.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__shepherds_pie.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__squid_ink_pasta.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__steak_and_potatoes.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__stuffed_potato.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__sweet_berry_cheesecake_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__vegetable_noodles.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__black_cod.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__black_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__blazing_chili.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__coffee.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__coffee_cake_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__dandelion_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__gamblers_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__green_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__green_tea_cookie.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__long_apple_cider.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__long_black_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__long_coffee.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__long_dandelion_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__long_gamblers_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__long_green_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__long_purulent_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__long_rose_hip_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__long_yellow_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__purulent_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__rose_hip_pie_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__rose_hip_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__strong_apple_cider.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__strong_black_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__strong_coffee.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__strong_gamblers_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__strong_green_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__strong_purulent_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__strong_rose_hip_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__strong_yellow_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__tea_curry.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersrespite__yellow_tea.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/goldenfood__enchanted_golden_carrot.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/miners_delight__bowl_of_stuffed_squid.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/miners_delight__cave_hamburger.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/miners_delight__cave_soup.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/miners_delight__glow_ink_pasta.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/miners_delight__pasta_with_veggieballs.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/miners_delight__plate_of_fake_meatloaf.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/miners_delight__plate_of_glazed_arachnid_limbs.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/miners_delight__squid_sandwich.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/miners_delight__takoyaki.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/miners_delight__vegan_hamburger.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/miners_delight__vegan_steak_and_potatoes.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/miners_delight__vegan_wrap.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/nethersdelight__grilled_strider.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/nethersdelight__nether_skewer.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/nethersdelight__plate_of_stuffed_hoglin_ham.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/nethersdelight__plate_of_stuffed_hoglin_roast.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/nethersdelight__plate_of_stuffed_hoglin_snout.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/nethersdelight__strider_moss_stew.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/nethersdelight__warped_moldy_meat.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/oceansdelight__baked_tentacle_on_a_stick.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/oceansdelight__bowl_of_guardian_soup.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/oceansdelight__braised_sea_pickle.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/oceansdelight__cooked_stuffed_cod.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/oceansdelight__elder_guardian_roll.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/oceansdelight__fugu_roll.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/oceansdelight__honey_fried_kelp.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/oceansdelight__seagrass_salad.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/oceansdelight__squid_rings.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__aegis_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__apple_cider.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__apple_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__bolvar_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__bottle_mojang_noir.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__chenet_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__cherry_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__chorus_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__clark_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__creepers_crush.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__cristel_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__eiswein.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__glowing_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__jellie_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__jo_special_mixture.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__kelp_cider.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__lilitu_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__magnetic_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__mellohi_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__noir_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__praetorian_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__red_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__solaris_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__stal_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__strad_wine.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vinery__villagers_fright.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vintagedelight__apple_sauce_jar.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vintagedelight__honey_jar.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vintagedelight__nut_mash_jar.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vintagedelight__pepper_jam_jar.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vintagedelight__relish_jar.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/vintagedelight__vinegar_jar.json`
- `kubejs/assets/creativeengineering/changelog/1.0.0.md`
- `kubejs/assets/creativeengineering/changelog/1.0.1.md`
- `kubejs/assets/creativeengineering/changelog/1.0.2.md`
- `kubejs/assets/creativeengineering/changelog/1.0.3.md`
- `kubejs/assets/creativeengineering/changelog/1.0.4.md`
- `kubejs/assets/creativeengineering/changelog/1.0.6.md`
- `kubejs/assets/creativeengineering/changelog/1.0.7.md`
- `kubejs/assets/creativeengineering/changelog/1.0.8.md`
- `kubejs/assets/creativeengineering/changelog/1.0.9.md`
- `kubejs/assets/creativeengineering/changelog/1.1.01.md`
- `kubejs/assets/creativeengineering/changelog/1.1.02.md`
- `kubejs/assets/creativeengineering/changelog/1.1.03.md`
- `kubejs/assets/creativeengineering/changelog/1.1.04.md`
- `kubejs/assets/creativeengineering/changelog/1.1.05.md`
- `kubejs/assets/creativeengineering/changelog/1.1.06.md`
- `kubejs/assets/creativeengineering/changelog/1.2.00.md`
- `kubejs/assets/creativeengineering/changelog/1.2.01.md`
- `kubejs/assets/creativeengineering/jei_world/block_growth/generated.json`
- `kubejs/assets/creativeengineering/jei_world/block_growth/manual.json`
- `kubejs/assets/creativeengineering/jei_world/budding/generated.json`
- `kubejs/assets/creativeengineering/jei_world/concrete_hardening/manual.json`
- `kubejs/assets/creativeengineering/jei_world/dyeing/generated.json`
- `kubejs/assets/creativeengineering/jei_world/dyeing/manual.json`
- `kubejs/assets/creativeengineering/jei_world/grass_drops/generated.json`
- `kubejs/assets/creativeengineering/jei_world/jar_interaction/generated.json`
- `kubejs/assets/creativeengineering/jei_world/jar_interaction/manual.json`
- `kubejs/assets/creativeengineering/jei_world/jar_storage/generated.json`
- `kubejs/assets/creativeengineering/jei_world/jar_storage/manual.json`
- `kubejs/assets/creativeengineering/jei_world/knife_drops/generated.json`
- `kubejs/assets/creativeengineering/jei_world/lava_generation/generated.json`
- `kubejs/assets/creativeengineering/jei_world/lava_generation/manual.json`
- `kubejs/assets/creativeengineering/jei_world/lightning/generated.json`
- `kubejs/assets/creativeengineering/jei_world/lightning/manual.json`
- `kubejs/assets/creativeengineering/jei_world/mob_bottling/generated.json`
- `kubejs/assets/creativeengineering/jei_world/mob_bottling/manual.json`
- `kubejs/assets/creativeengineering/jei_world/mob_transformation/manual.json`
- `kubejs/assets/creativeengineering/jei_world/salt/manual.json`
- `kubejs/assets/creativeengineering/jei_world/soaping/generated.json`
- `kubejs/assets/creativeengineering/jei_world/soaping/manual.json`
- `kubejs/assets/creativeengineering/jei_world/stripping/generated.json`
- `kubejs/assets/creativeengineering/jei_world/waxing/generated.json`
- `kubejs/assets/creativeengineering/jei_world/waxing/manual.json`
- `kubejs/assets/creativeengineering/models/block/aluminum_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/aluminum_plate_block.json`
- `kubejs/assets/creativeengineering/models/block/beef_culture_block.json`
- `kubejs/assets/creativeengineering/models/block/brass_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/cast_iron_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/cast_iron_plate_block.json`
- `kubejs/assets/creativeengineering/models/block/cod_culture_block.json`
- `kubejs/assets/creativeengineering/models/block/coil_aluminum.json`
- `kubejs/assets/creativeengineering/models/block/coil_brass.json`
- `kubejs/assets/creativeengineering/models/block/coil_constantan.json`
- `kubejs/assets/creativeengineering/models/block/coil_gold.json`
- `kubejs/assets/creativeengineering/models/block/coil_iron.json`
- `kubejs/assets/creativeengineering/models/block/coil_lead.json`
- `kubejs/assets/creativeengineering/models/block/coil_nickel.json`
- `kubejs/assets/creativeengineering/models/block/coil_silver.json`
- `kubejs/assets/creativeengineering/models/block/coil_steel.json`
- `kubejs/assets/creativeengineering/models/block/coil_zinc.json`
- `kubejs/assets/creativeengineering/models/block/constantan_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/constantan_plate_block.json`
- `kubejs/assets/creativeengineering/models/block/cookie_dough_block.json`
- `kubejs/assets/creativeengineering/models/block/copper_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/cucumber_dough_block.json`
- `kubejs/assets/creativeengineering/models/block/diamond_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/electrum_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/electrum_plate_block.json`
- `kubejs/assets/creativeengineering/models/block/gingerdough_block.json`
- `kubejs/assets/creativeengineering/models/block/gold_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/iron_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/lead_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/lead_plate_block.json`
- `kubejs/assets/creativeengineering/models/block/mutton_culture_block.json`
- `kubejs/assets/creativeengineering/models/block/netherite_plate_block.json`
- `kubejs/assets/creativeengineering/models/block/nickel_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/nickel_plate_block.json`
- `kubejs/assets/creativeengineering/models/block/oat_dough_block.json`
- `kubejs/assets/creativeengineering/models/block/pork_culture_block.json`
- `kubejs/assets/creativeengineering/models/block/poultry_culture_block.json`
- `kubejs/assets/creativeengineering/models/block/prepared_flesh_block.json`
- `kubejs/assets/creativeengineering/models/block/rabbit_culture_block.json`
- `kubejs/assets/creativeengineering/models/block/rose_gold_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/salmon_culture_block.json`
- `kubejs/assets/creativeengineering/models/block/silver_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/silver_plate_block.json`
- `kubejs/assets/creativeengineering/models/block/sourdough_block.json`
- `kubejs/assets/creativeengineering/models/block/steel_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/steel_plate_block.json`
- `kubejs/assets/creativeengineering/models/block/sweet_potato_dough_block.json`
- `kubejs/assets/creativeengineering/models/block/uranium_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/uranium_plate_block.json`
- `kubejs/assets/creativeengineering/models/block/zinc_dust_pile.json`
- `kubejs/assets/creativeengineering/models/block/zinc_plate_block.json`
- `kubejs/assets/creativeengineering/models/item/aluminum_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/aluminum_plate_block.json`
- `kubejs/assets/creativeengineering/models/item/amethyst_dust.json`
- `kubejs/assets/creativeengineering/models/item/amethyst_lens.json`
- `kubejs/assets/creativeengineering/models/item/beef_culture_block.json`
- `kubejs/assets/creativeengineering/models/item/brass_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/cast_iron_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/cast_iron_plate_block.json`
- `kubejs/assets/creativeengineering/models/item/cob_pipe.json`
- `kubejs/assets/creativeengineering/models/item/cob_pipe_3d.json`
- `kubejs/assets/creativeengineering/models/item/cod_culture_block.json`
- `kubejs/assets/creativeengineering/models/item/coil_aluminum.json`
- `kubejs/assets/creativeengineering/models/item/coil_brass.json`
- `kubejs/assets/creativeengineering/models/item/coil_constantan.json`
- `kubejs/assets/creativeengineering/models/item/coil_gold.json`
- `kubejs/assets/creativeengineering/models/item/coil_iron.json`
- `kubejs/assets/creativeengineering/models/item/coil_lead.json`
- `kubejs/assets/creativeengineering/models/item/coil_nickel.json`
- `kubejs/assets/creativeengineering/models/item/coil_silver.json`
- `kubejs/assets/creativeengineering/models/item/coil_steel.json`
- `kubejs/assets/creativeengineering/models/item/coil_zinc.json`
- `kubejs/assets/creativeengineering/models/item/component_aluminum.json`
- `kubejs/assets/creativeengineering/models/item/component_brass.json`
- `kubejs/assets/creativeengineering/models/item/component_constantan.json`
- `kubejs/assets/creativeengineering/models/item/component_copper.json`
- `kubejs/assets/creativeengineering/models/item/component_diamond.json`
- `kubejs/assets/creativeengineering/models/item/component_electrum.json`
- `kubejs/assets/creativeengineering/models/item/component_gold.json`
- `kubejs/assets/creativeengineering/models/item/component_lead.json`
- `kubejs/assets/creativeengineering/models/item/component_netherite.json`
- `kubejs/assets/creativeengineering/models/item/component_nickel.json`
- `kubejs/assets/creativeengineering/models/item/component_silver.json`
- `kubejs/assets/creativeengineering/models/item/component_uranium.json`
- `kubejs/assets/creativeengineering/models/item/component_zinc.json`
- `kubejs/assets/creativeengineering/models/item/constantan_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/constantan_plate_block.json`
- `kubejs/assets/creativeengineering/models/item/cookie_dough_block.json`
- `kubejs/assets/creativeengineering/models/item/copper_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/cucumber_dough_block.json`
- `kubejs/assets/creativeengineering/models/item/culture_beef.json`
- `kubejs/assets/creativeengineering/models/item/culture_cod.json`
- `kubejs/assets/creativeengineering/models/item/culture_mutton.json`
- `kubejs/assets/creativeengineering/models/item/culture_pork.json`
- `kubejs/assets/creativeengineering/models/item/culture_poultry.json`
- `kubejs/assets/creativeengineering/models/item/culture_rabbit.json`
- `kubejs/assets/creativeengineering/models/item/culture_salmon.json`
- `kubejs/assets/creativeengineering/models/item/diamond_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/electrum_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/electrum_plate_block.json`
- `kubejs/assets/creativeengineering/models/item/felsic_scrap.json`
- `kubejs/assets/creativeengineering/models/item/gingerdough_block.json`
- `kubejs/assets/creativeengineering/models/item/gold_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/iron_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/lead_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/lead_plate_block.json`
- `kubejs/assets/creativeengineering/models/item/lingering_potion_bucket.json`
- `kubejs/assets/creativeengineering/models/item/mutton_culture_block.json`
- `kubejs/assets/creativeengineering/models/item/netherite_plate_block.json`
- `kubejs/assets/creativeengineering/models/item/nickel_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/nickel_plate_block.json`
- `kubejs/assets/creativeengineering/models/item/oat_dough_block.json`
- `kubejs/assets/creativeengineering/models/item/pork_culture_block.json`
- `kubejs/assets/creativeengineering/models/item/potion_bucket.json`
- `kubejs/assets/creativeengineering/models/item/poultry_culture_block.json`
- `kubejs/assets/creativeengineering/models/item/prepared_flesh_block.json`
- `kubejs/assets/creativeengineering/models/item/rabbit_culture_block.json`
- `kubejs/assets/creativeengineering/models/item/rose_gold_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/salmon_culture_block.json`
- `kubejs/assets/creativeengineering/models/item/sample_syringe.json`
- `kubejs/assets/creativeengineering/models/item/seasoned/cheese.json`
- `kubejs/assets/creativeengineering/models/item/seasoned/garlic.json`
- `kubejs/assets/creativeengineering/models/item/seasoned/onion.json`
- `kubejs/assets/creativeengineering/models/item/seasoned/sugar.json`
- `kubejs/assets/creativeengineering/models/item/seasoned/void_pepper.json`
- `kubejs/assets/creativeengineering/models/item/silver_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/silver_plate_block.json`
- `kubejs/assets/creativeengineering/models/item/sourdough_block.json`
- `kubejs/assets/creativeengineering/models/item/splash_potion_bucket.json`
- `kubejs/assets/creativeengineering/models/item/steel_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/steel_plate_block.json`
- `kubejs/assets/creativeengineering/models/item/sweet_potato_dough_block.json`
- `kubejs/assets/creativeengineering/models/item/uranium_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/uranium_plate_block.json`
- `kubejs/assets/creativeengineering/models/item/wirecoil_aluminum.json`
- `kubejs/assets/creativeengineering/models/item/wirecoil_brass.json`
- `kubejs/assets/creativeengineering/models/item/wirecoil_constantan.json`
- `kubejs/assets/creativeengineering/models/item/wirecoil_gold.json`
- `kubejs/assets/creativeengineering/models/item/wirecoil_iron.json`
- `kubejs/assets/creativeengineering/models/item/wirecoil_lead.json`
- `kubejs/assets/creativeengineering/models/item/wirecoil_nickel.json`
- `kubejs/assets/creativeengineering/models/item/wirecoil_silver.json`
- `kubejs/assets/creativeengineering/models/item/wirecoil_zinc.json`
- `kubejs/assets/creativeengineering/models/item/wood_pellets.json`
- `kubejs/assets/creativeengineering/models/item/zinc_dust_pile.json`
- `kubejs/assets/creativeengineering/models/item/zinc_plate_block.json`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_aluminum_side.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_aluminum_top.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_brass_side.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_brass_top.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_constantan_side.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_constantan_top.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_gold_side.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_gold_top.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_iron_side.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_iron_top.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_lead_side.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_lead_top.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_nickel_side.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_nickel_top.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_silver_side.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_silver_top.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_steel_side.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_steel_top.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_zinc_side.png`
- `kubejs/assets/creativeengineering/textures/block/coil_block/coil_zinc_top.png`
- `kubejs/assets/creativeengineering/textures/block/culture_block/beef_culture_block.png`
- `kubejs/assets/creativeengineering/textures/block/culture_block/cod_culture_block.png`
- `kubejs/assets/creativeengineering/textures/block/culture_block/mutton_culture_block.png`
- `kubejs/assets/creativeengineering/textures/block/culture_block/pork_culture_block.png`
- `kubejs/assets/creativeengineering/textures/block/culture_block/poultry_culture_block.png`
- `kubejs/assets/creativeengineering/textures/block/culture_block/rabbit_culture_block.png`
- `kubejs/assets/creativeengineering/textures/block/culture_block/salmon_culture_block.png`
- `kubejs/assets/creativeengineering/textures/block/dark_fire_0.png`
- `kubejs/assets/creativeengineering/textures/block/dark_fire_0.png.mcmeta`
- `kubejs/assets/creativeengineering/textures/block/dark_fire_1.png`
- `kubejs/assets/creativeengineering/textures/block/dark_fire_1.png.mcmeta`
- `kubejs/assets/creativeengineering/textures/block/dough_block/cookie_dough_block.png`
- `kubejs/assets/creativeengineering/textures/block/dough_block/cucumber_dough_block.png`
- `kubejs/assets/creativeengineering/textures/block/dough_block/gingerdough_block.png`
- `kubejs/assets/creativeengineering/textures/block/dough_block/oat_dough_block.png`
- `kubejs/assets/creativeengineering/textures/block/dough_block/sourdough_block.png`
- `kubejs/assets/creativeengineering/textures/block/dough_block/sweet_potato_dough_block.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/aluminum_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/brass_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/cast_iron_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/constantan_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/copper_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/diamond_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/electrum_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/gold_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/iron_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/lead_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/nickel_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/rose_gold_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/silver_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/steel_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/uranium_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/dust_pile/zinc_dust_pile.png`
- `kubejs/assets/creativeengineering/textures/block/plate_block/aluminum_plate_block.png`
- `kubejs/assets/creativeengineering/textures/block/plate_block/cast_iron_plate_block.png`
- `kubejs/assets/creativeengineering/textures/block/plate_block/constantan_plate_block.png`
- `kubejs/assets/creativeengineering/textures/block/plate_block/electrum_plate_block.png`
- `kubejs/assets/creativeengineering/textures/block/plate_block/lead_plate_block.png`
- `kubejs/assets/creativeengineering/textures/block/plate_block/netherite_plate_block.png`
- `kubejs/assets/creativeengineering/textures/block/plate_block/nickel_plate_block.png`
- `kubejs/assets/creativeengineering/textures/block/plate_block/silver_plate_block.png`
- `kubejs/assets/creativeengineering/textures/block/plate_block/steel_plate_block.png`
- `kubejs/assets/creativeengineering/textures/block/plate_block/uranium_plate_block.png`
- `kubejs/assets/creativeengineering/textures/block/plate_block/zinc_plate_block.png`
- `kubejs/assets/creativeengineering/textures/block/prepared_flesh_block.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/copper_shield_base.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/copper_shield_base_nopattern.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/diamond_shield_base.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/diamond_shield_base_nopattern.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/dragon_shield_base.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/dragon_shield_base_nopattern.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/echo_shield_base.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/echo_shield_base_nopattern.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/felsic_shield_base.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/felsic_shield_base_nopattern.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/gold_shield_base.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/gold_shield_base_nopattern.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/netherite_shield_base.png`
- `kubejs/assets/creativeengineering/textures/entity/shield/netherite_shield_base_nopattern.png`
- `kubejs/assets/creativeengineering/textures/item/air_brake.png`
- `kubejs/assets/creativeengineering/textures/item/amethyst_dust.png`
- `kubejs/assets/creativeengineering/textures/item/amethyst_lens.png`
- `kubejs/assets/creativeengineering/textures/item/arrow_fletching.png`
- `kubejs/assets/creativeengineering/textures/item/baking_sheet.png`
- `kubejs/assets/creativeengineering/textures/item/bayberry_tea.png`
- `kubejs/assets/creativeengineering/textures/item/brass_grit.png`
- `kubejs/assets/creativeengineering/textures/item/brass_wire.png`
- `kubejs/assets/creativeengineering/textures/item/cake_pan.png`
- `kubejs/assets/creativeengineering/textures/item/canned_apple.png`
- `kubejs/assets/creativeengineering/textures/item/canned_banana.png`
- `kubejs/assets/creativeengineering/textures/item/canned_beetroot.png`
- `kubejs/assets/creativeengineering/textures/item/canned_bell_pepper.png`
- `kubejs/assets/creativeengineering/textures/item/canned_cabbage.png`
- `kubejs/assets/creativeengineering/textures/item/canned_cantaloupe.png`
- `kubejs/assets/creativeengineering/textures/item/canned_carrot.png`
- `kubejs/assets/creativeengineering/textures/item/canned_cherry.png`
- `kubejs/assets/creativeengineering/textures/item/canned_cranberry.png`
- `kubejs/assets/creativeengineering/textures/item/canned_glow_berry.png`
- `kubejs/assets/creativeengineering/textures/item/canned_gongylidia.png`
- `kubejs/assets/creativeengineering/textures/item/canned_melon.png`
- `kubejs/assets/creativeengineering/textures/item/canned_mulberry.png`
- `kubejs/assets/creativeengineering/textures/item/canned_onion.png`
- `kubejs/assets/creativeengineering/textures/item/canned_potato.png`
- `kubejs/assets/creativeengineering/textures/item/canned_pumpkin.png`
- `kubejs/assets/creativeengineering/textures/item/canned_raw_beef.png`
- `kubejs/assets/creativeengineering/textures/item/canned_raw_cod.png`
- `kubejs/assets/creativeengineering/textures/item/canned_raw_mutton.png`
- `kubejs/assets/creativeengineering/textures/item/canned_raw_pork.png`
- `kubejs/assets/creativeengineering/textures/item/canned_raw_salmon.png`
- `kubejs/assets/creativeengineering/textures/item/canned_salmonberry.png`
- `kubejs/assets/creativeengineering/textures/item/canned_strawberry.png`
- `kubejs/assets/creativeengineering/textures/item/canned_sweet_berry.png`
- `kubejs/assets/creativeengineering/textures/item/canned_tomato.png`
- `kubejs/assets/creativeengineering/textures/item/carrot_tea.png`
- `kubejs/assets/creativeengineering/textures/item/cast_iron_grit.png`
- `kubejs/assets/creativeengineering/textures/item/cheese_toast.png`
- `kubejs/assets/creativeengineering/textures/item/cob_pipe.png`
- `kubejs/assets/creativeengineering/textures/item/cob_pipe_uv.png`
- `kubejs/assets/creativeengineering/textures/item/component_aluminum.png`
- `kubejs/assets/creativeengineering/textures/item/component_brass.png`
- `kubejs/assets/creativeengineering/textures/item/component_constantan.png`
- `kubejs/assets/creativeengineering/textures/item/component_copper.png`
- `kubejs/assets/creativeengineering/textures/item/component_diamond.png`
- `kubejs/assets/creativeengineering/textures/item/component_electrum.png`
- `kubejs/assets/creativeengineering/textures/item/component_gold.png`
- `kubejs/assets/creativeengineering/textures/item/component_lead.png`
- `kubejs/assets/creativeengineering/textures/item/component_netherite.png`
- `kubejs/assets/creativeengineering/textures/item/component_nickel.png`
- `kubejs/assets/creativeengineering/textures/item/component_silver.png`
- `kubejs/assets/creativeengineering/textures/item/component_uranium.png`
- `kubejs/assets/creativeengineering/textures/item/component_zinc.png`
- `kubejs/assets/creativeengineering/textures/item/constantan_wire.png`
- `kubejs/assets/creativeengineering/textures/item/cookie_dough.png`
- `kubejs/assets/creativeengineering/textures/item/corn_delight_art_notice.txt`
- `kubejs/assets/creativeengineering/textures/item/corn_popsicle.png`
- `kubejs/assets/creativeengineering/textures/item/corncob.png`
- `kubejs/assets/creativeengineering/textures/item/cornmeal.png`
- `kubejs/assets/creativeengineering/textures/item/culture_beef.png`
- `kubejs/assets/creativeengineering/textures/item/culture_cod.png`
- `kubejs/assets/creativeengineering/textures/item/culture_mutton.png`
- `kubejs/assets/creativeengineering/textures/item/culture_pork.png`
- `kubejs/assets/creativeengineering/textures/item/culture_poultry.png`
- `kubejs/assets/creativeengineering/textures/item/culture_rabbit.png`
- `kubejs/assets/creativeengineering/textures/item/culture_salmon.png`
- `kubejs/assets/creativeengineering/textures/item/drink_rules_art_notice.txt`
- `kubejs/assets/creativeengineering/textures/item/echo_axe.png`
- `kubejs/assets/creativeengineering/textures/item/echo_axe.png.mcmeta`
- `kubejs/assets/creativeengineering/textures/item/echo_hoe.png`
- `kubejs/assets/creativeengineering/textures/item/echo_hoe.png.mcmeta`
- `kubejs/assets/creativeengineering/textures/item/echo_pickaxe.png`
- `kubejs/assets/creativeengineering/textures/item/echo_pickaxe.png.mcmeta`
- `kubejs/assets/creativeengineering/textures/item/echo_shovel.png`
- `kubejs/assets/creativeengineering/textures/item/echo_shovel.png.mcmeta`
- `kubejs/assets/creativeengineering/textures/item/felsic_scrap.png`
- `kubejs/assets/creativeengineering/textures/item/frosting.png`
- `kubejs/assets/creativeengineering/textures/item/glowing_calamari.png`
- `kubejs/assets/creativeengineering/textures/item/glowing_calamari_art_notice.txt`
- `kubejs/assets/creativeengineering/textures/item/glowing_calamari_roll.png`
- `kubejs/assets/creativeengineering/textures/item/glowing_calamari_slice.png`
- `kubejs/assets/creativeengineering/textures/item/gold_wire.png`
- `kubejs/assets/creativeengineering/textures/item/hamimelon_tea.png`
- `kubejs/assets/creativeengineering/textures/item/hawberry_juice.png`
- `kubejs/assets/creativeengineering/textures/item/iron_wire.png`
- `kubejs/assets/creativeengineering/textures/item/kelp_encrusted_cod.png`
- `kubejs/assets/creativeengineering/textures/item/kelp_encrusted_cod_art_notice.txt`
- `kubejs/assets/creativeengineering/textures/item/kiwi_tea.png`
- `kubejs/assets/creativeengineering/textures/item/lemon_tea.png`
- `kubejs/assets/creativeengineering/textures/item/lingering_potion_bucket.png`
- `kubejs/assets/creativeengineering/textures/item/lingering_potion_bucket_liquid.png`
- `kubejs/assets/creativeengineering/textures/item/lychee_juice.png`
- `kubejs/assets/creativeengineering/textures/item/mango_juice.png`
- `kubejs/assets/creativeengineering/textures/item/mangosteen_juice.png`
- `kubejs/assets/creativeengineering/textures/item/melon_tea.png`
- `kubejs/assets/creativeengineering/textures/item/more_delight_art_notice.txt`
- `kubejs/assets/creativeengineering/textures/item/mortar_and_pestle.png`
- `kubejs/assets/creativeengineering/textures/item/nickel_wire.png`
- `kubejs/assets/creativeengineering/textures/item/orange_tea.png`
- `kubejs/assets/creativeengineering/textures/item/peach_juice.png`
- `kubejs/assets/creativeengineering/textures/item/pear_tea.png`
- `kubejs/assets/creativeengineering/textures/item/pickled_sea_pickle.png`
- `kubejs/assets/creativeengineering/textures/item/pie_tin.png`
- `kubejs/assets/creativeengineering/textures/item/potion_bucket.png`
- `kubejs/assets/creativeengineering/textures/item/potion_bucket_liquid.png`
- `kubejs/assets/creativeengineering/textures/item/powdered_sugar.png`
- `kubejs/assets/creativeengineering/textures/item/rose_gold_nugget.png`
- `kubejs/assets/creativeengineering/textures/item/rose_gold_rod.png`
- `kubejs/assets/creativeengineering/textures/item/sample_syringe.png`
- `kubejs/assets/creativeengineering/textures/item/seasoned/cheese.png`
- `kubejs/assets/creativeengineering/textures/item/seasoned/garlic.png`
- `kubejs/assets/creativeengineering/textures/item/seasoned/onion.png`
- `kubejs/assets/creativeengineering/textures/item/seasoned/sugar.png`
- `kubejs/assets/creativeengineering/textures/item/seasoned/void_pepper.png`
- `kubejs/assets/creativeengineering/textures/item/silver_wire.png`
- `kubejs/assets/creativeengineering/textures/item/splash_potion_bucket.png`
- `kubejs/assets/creativeengineering/textures/item/splash_potion_bucket_liquid.png`
- `kubejs/assets/creativeengineering/textures/item/spool.png`
- `kubejs/assets/creativeengineering/textures/item/transmitter.png`
- `kubejs/assets/creativeengineering/textures/item/turnip_tea.png`
- `kubejs/assets/creativeengineering/textures/item/wirecoil_aluminum.png`
- `kubejs/assets/creativeengineering/textures/item/wirecoil_brass.png`
- `kubejs/assets/creativeengineering/textures/item/wirecoil_constantan.png`
- `kubejs/assets/creativeengineering/textures/item/wirecoil_gold.png`
- `kubejs/assets/creativeengineering/textures/item/wirecoil_iron.png`
- `kubejs/assets/creativeengineering/textures/item/wirecoil_lead.png`
- `kubejs/assets/creativeengineering/textures/item/wirecoil_nickel.png`
- `kubejs/assets/creativeengineering/textures/item/wirecoil_silver.png`
- `kubejs/assets/creativeengineering/textures/item/wirecoil_zinc.png`
- `kubejs/assets/creativeengineering/textures/item/wood_pellets.png`
- `kubejs/assets/creativeengineering/textures/item/zinc_grit.png`
- `kubejs/assets/creativeengineering/textures/item/zinc_plate.png`
- `kubejs/assets/creativeengineering/textures/item/zinc_wire.png`
- `kubejs/assets/creativeengineering/textures/mob_effect/magic_resistance.png`
- `kubejs/assets/jrftl/textures/item/prepared_flesh.png`
- `kubejs/client_scripts/fluid_jei.js`
- `kubejs/client_scripts/jei_order.js`
- `kubejs/data/creativeengineering/forge/biome_modifier/azaleabloom_lush_caves.json`
- `kubejs/data/creativeengineering/forge/biome_modifier/driftwood_land_beach.json`
- `kubejs/data/creativeengineering/forge/biome_modifier/driftwood_land_extra.json`
- `kubejs/data/creativeengineering/forge/biome_modifier/driftwood_land_swamp.json`
- `kubejs/data/creativeengineering/forge/biome_modifier/felsic_ore_crystal_peaks.json`
- `kubejs/data/creativeengineering/forge/biome_modifier/felsic_ore_end_barrens.json`
- `kubejs/data/creativeengineering/forge/biome_modifier/felsic_ore_end_highlands.json`
- `kubejs/data/creativeengineering/forge/biome_modifier/felsic_ore_end_midlands.json`
- `kubejs/data/creativeengineering/forge/biome_modifier/felsic_ore_shadowlands.json`
- `kubejs/data/creativeengineering/forge/biome_modifier/felsic_ore_void_barrens.json`
- `kubejs/data/creativeengineering/forge/biome_modifier/moobloom_cows.json`
- `kubejs/data/creativeengineering/forge/biome_modifier/nether_worldgen/scarlet_mountains_crimson.json`
- `kubejs/data/creativeengineering/forge/biome_modifier/vintage_wild_ghost_peppers.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/acacia_blossom_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/adzuki_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/aurorasoup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/bat_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/bayberry_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/bell_pepper_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/blazing_chili.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/bone_broth.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/broccoli_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/cacciatore.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/carrot_juice.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/carrot_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/cauliflower_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/cave_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/cavern_explorer_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/chorus_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/corn_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/creamy_morel_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/creamy_onion_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/dandelion_juice.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/dragon_breath_and_chorus_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/enchanted_golden_beetroot_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/enchanted_golden_mushroom_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/enchanted_golden_rabbit_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/enderman_gristle_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/endermite_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/fermented_garlic_honey.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/fig_chicken_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/fish_egg_noodle_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/garlic_chicken_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/ghostly_chili.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/glimmeringchowder.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/glow_squid_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/golden_beetroot_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/golden_mushroom_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/golden_rabbit_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/guardiansoup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/insect_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/kangaroo_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/miso_with_bamboo_sprouts.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/noodle_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/nut_milk.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/oatmeal.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/pickle_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/shrimp_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/shulker_soup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/sinigang.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/slimestew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/strider_moss_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/turnip_beef_stew.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/turnip_water.json`
- `kubejs/data/creativeengineering/worldgen/configured_feature/felsic_ore.json`
- `kubejs/data/creativeengineering/worldgen/configured_feature/wild/brown_mushroom_colonies.json`
- `kubejs/data/creativeengineering/worldgen/configured_feature/wild/cave_carrots.json`
- `kubejs/data/creativeengineering/worldgen/configured_feature/wild/inky_cap_mushroom_colonies.json`
- `kubejs/data/creativeengineering/worldgen/configured_feature/wild/morel_mushroom_colonies.json`
- `kubejs/data/creativeengineering/worldgen/configured_feature/wild/red_mushroom_colonies.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/driftwood_land/beach.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/driftwood_land/extra.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/driftwood_land/swamp.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/felsic_ore_crystal_peaks.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/felsic_ore_end_barrens.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/felsic_ore_end_highlands.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/felsic_ore_end_midlands.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/felsic_ore_shadowlands.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/felsic_ore_void_barrens.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/meta/deadwood_fallen_log_acacia.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/meta/deadwood_fallen_log_birch.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/meta/deadwood_fallen_log_cherry.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/meta/deadwood_fallen_log_jungle.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/meta/deadwood_fallen_log_oak.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/meta/deadwood_fallen_log_spruce.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/meta/deadwood_stump_acacia.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/meta/deadwood_stump_birch.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/meta/deadwood_stump_cherry.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/meta/deadwood_stump_jungle.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/meta/deadwood_stump_oak.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/meta/deadwood_stump_spruce.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/meta/flotilla_driftwood.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/brown_mushroom_colonies.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/cave_carrots/core.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/cave_carrots/deep.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/cave_carrots/high.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/brown_colonies_cave.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/huge_inky_cap_fields.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/huge_inky_cap_sparse.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/huge_morel_fields.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/huge_morel_sparse.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/inky_cap_colonies_cave.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/inky_cap_colonies_fields.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/inky_cap_colonies_sparse.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/inky_cap_patch_cave.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/inky_cap_patch_fields.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/inky_cap_patch_sparse.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/morel_colonies_cave.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/morel_colonies_fields.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/morel_colonies_sparse.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/morel_patch_cave.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/morel_patch_fields.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/morel_patch_sparse.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/mushrooms/red_colonies_cave.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/red_mushroom_colonies.json`
- `kubejs/data/creativeengineering/worldgen/structure/sky_island.json`
- `kubejs/data/creativeengineering/worldgen/structure/waystone_ruin_part.json`
- `kubejs/data/creativeengineering/worldgen/template_pool/sky_island.json`
- `kubejs/data/creativeengineering/worldgen/template_pool/waystone_ruin_part.json`
- `kubejs/data/endersdelight/loot_modifiers/scavenging_shulker_mollusk_from_shulker.json`
- `kubejs/data/felsic_gear/loot_tables/blocks/felsic_block.json`
- `kubejs/data/vintagedelight/worldgen/configured_feature/patch_salt.json`
- `kubejs/server_scripts/_lib/export_io.js`
- `kubejs/server_scripts/_lib/java_guard.js`
- `kubejs/server_scripts/_lib/removed_item_tags.js`
- `kubejs/server_scripts/engineering/blueprints.js`
- `kubejs/server_scripts/engineering/components.js`
- `kubejs/server_scripts/engineering/computing.js`
- `kubejs/server_scripts/engineering/create_utilities.js`
- `kubejs/server_scripts/engineering/crystal.js`
- `kubejs/server_scripts/engineering/dreams_desires.js`
- `kubejs/server_scripts/engineering/dust.js`
- `kubejs/server_scripts/engineering/end.js`
- `kubejs/server_scripts/engineering/fabric.js`
- `kubejs/server_scripts/engineering/health.js`
- `kubejs/server_scripts/engineering/laser_cutting.js`
- `kubejs/server_scripts/engineering/mechanisms.js`
- `kubejs/server_scripts/engineering/mob_resources.js`
- `kubejs/server_scripts/engineering/music.js`
- `kubejs/server_scripts/engineering/oil.js`
- `kubejs/server_scripts/engineering/pneumatic.js`
- `kubejs/server_scripts/engineering/power.js`
- `kubejs/server_scripts/engineering/process.js`
- `kubejs/server_scripts/engineering/redstone.js`
- `kubejs/server_scripts/engineering/resource_blocks.js`
- `kubejs/server_scripts/engineering/transport.js`
- `kubejs/server_scripts/engineering/vibrating.js`
- `kubejs/server_scripts/equipment/archery.js`
- `kubejs/server_scripts/equipment/bullets.js`
- `kubejs/server_scripts/equipment/camera_bag.js`
- `kubejs/server_scripts/equipment/dragon_autorepair.js`
- `kubejs/server_scripts/equipment/end_gear.js`
- `kubejs/server_scripts/equipment/shield.js`
- `kubejs/server_scripts/equipment/stepstool.js`
- `kubejs/server_scripts/magic/enchants.js`
- `kubejs/server_scripts/magic/progression.js`
- `kubejs/server_scripts/magic/sculk.js`
- `kubejs/server_scripts/magic/storage.js`
- `kubejs/server_scripts/magic/xp.js`
- `kubejs/server_scripts/metal/metal_base_materials.js`
- `kubejs/server_scripts/metal/metal_building.js`
- `kubejs/server_scripts/metal/misc_metal_crafts.js`
- `kubejs/server_scripts/other/backpack_skins.js`
- `kubejs/server_scripts/tags/engineeringtags.js`
- `kubejs/server_scripts/tags/equipmenttags.js`
- `kubejs/server_scripts/tags/fluidtags.js`
- `kubejs/server_scripts/tags/metaltags.js`
- `kubejs/server_scripts/tags/storageblocktags.js`
- `kubejs/server_scripts/tags/wood_tags.js`
- `kubejs/server_scripts/wood/ash.js`
- `kubejs/server_scripts/wood/bark.js`
- `kubejs/server_scripts/wood/compost.js`
- `kubejs/server_scripts/wood/sawdust.js`
- `kubejs/server_scripts/wood/smoked_wood.js`
- `kubejs/server_scripts/wood/wood_types.js`
- `kubejs/startup_scripts/_lib/block_dict.js`
- `kubejs/startup_scripts/_lib/effect_dict.js`
- `kubejs/startup_scripts/_lib/fluid_dict.js`
- `kubejs/startup_scripts/_lib/food_dict.js`
- `kubejs/startup_scripts/_lib/food_grammar.js`
- `kubejs/startup_scripts/_lib/item_dict.js`
- `kubejs/startup_scripts/_lib/item_merges.js`
- `kubejs/startup_scripts/_lib/misc_dict.js`
- `kubejs/startup_scripts/_lib/multiblock_dict.js`
- `kubejs/startup_scripts/_lib/removed_items.js`
- `kubejs/startup_scripts/_lib/removed_woods.js`
- `kubejs/startup_scripts/_lib/tool_dict.js`
- `kubejs/startup_scripts/changes/transition_items.js`
- `kubejs/startup_scripts/func/jei_order.js`
- `kubejs/startup_scripts/func/trade_helper.js`
- `kubejs/startup_scripts/func/tune_armor.js`
- `kubejs/startup_scripts/func/tune_tools.js`
- `kubejs/startup_scripts/items/air_brake.js`
- `kubejs/startup_scripts/items/coil_blocks.js`
- `kubejs/startup_scripts/items/components.js`
- `kubejs/startup_scripts/items/dust_piles.js`
- `kubejs/startup_scripts/items/echo_tools.js`
- `kubejs/startup_scripts/items/misc_items.js`
- `kubejs/startup_scripts/items/plate_blocks.js`
- `kubejs/startup_scripts/items/stepstools.js`
- `kubejs/startup_scripts/items/wood.js`
- `mods/creativedelight-1.0.0.jar`
- `mods/creativeengineering-1.1.08.jar`

</details>

<!-- deploy:1.2.01 -->
## 1.2.01 - 2026-11-04 00:48

- Minecraft 1.19.2, Forge 43.3.9
- Commit: 6b4c6b85 + 47 uncommitted file(s)
- Since: 1.2.00
- Deployed: client 2026-11-04 22:15; server 2026-11-04 22:15
- Contents: 364 server+client mods, 43 client-only mods, 29 resource pack files, 16 shader pack files
- Payload: update from 1.2.00, config functional: 65 files, 15.9 MB (mods 6, kubejs 48, world_serverconfig 11)
- Notes: Barbeque's Delight wood variants and skewering fixes, new jam art, Corn, Cutting Boards, JEI fixes
- Built with warnings:
  - kubejs/exported/items_by_mod/displaydelight.json is older than mods/creativedelight-1.0.0.jar: run `/dumpitemsbymod displaydelight`, then tools/gen_display_delight_models.py
  - 47 uncommitted change(s) in shipped folders (commit 6b4c6b85 + working tree)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 9: bullet is 1128 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 20: bullet is 360 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 27: bullet is 301 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 29: bullet is 326 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 38: bullet is 567 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 46: bullet is 956 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 55: bullet is 951 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 61: bullet is 327 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 66: bullet is 859 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 73: bullet is 345 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 81: bullet is 367 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 105: bullet is 371 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 115: bullet is 640 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 123: bullet is 700 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 181: bullet is 396 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 213: bullet is 1090 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 226: bullet is 501 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 240: bullet is 399 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 281: bullet is 839 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 305: bullet is 390 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 317: bullet is 465 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 501: bullet is 426 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 542: bullet is 451 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 547: bullet is 452 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 633: bullet is 430 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 21: bullet is 484 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 30: bullet is 306 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 33: bullet is 404 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 63: bullet is 425 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 76: bullet is 437 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 95: bullet is 358 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 110: bullet is 593 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 116: bullet is 453 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 124: bullet is 386 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 132: bullet is 427 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 139: bullet is 360 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 146: bullet is 497 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 198: bullet is 458 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 201: bullet is 331 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 203: bullet is 484 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 206: bullet is 412 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 214: bullet is 362 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 230: bullet is 316 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 273: bullet is 726 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 291: bullet is 483 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 304: bullet is 325 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 305: bullet is 491 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 349: bullet is 320 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 384: bullet is 447 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.03.md: line 49: bullet is 437 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.03.md: line 58: bullet is 317 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.03.md: line 64: bullet is 542 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.03.md: line 264: bullet is 614 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.04.md: line 66: bullet is 394 characters (over 300: split it or use a sub-bullet)

### Changes

Mods updated (6):

- creativebrewing: `creativebrewing-1.0.0.jar` -> `creativebrewing-1.0.0.jar`
- creativecalendar: `creativecalendar-1.0.0.jar` -> `creativecalendar-1.0.0.jar`
- creativecompat: `creativecompat-1.0.0.jar` -> `creativecompat-1.0.0.jar`
- creativedelight: `creativedelight-1.0.0.jar` -> `creativedelight-1.0.0.jar`
- creativeengineering: `creativeengineering-1.1.08.jar` -> `creativeengineering-1.1.08.jar`
- creativeworldgen: `creativeworldgen-1.0.0.jar` -> `creativeworldgen-1.0.0.jar`

<details><summary>kubejs/: 13 added, 35 changed, 1 removed</summary>

*added (13)*

- `assets/creativeengineering/changelog/1.2.01.md`
- `assets/mason_jar_new/new_jar/honey_jar.png`
- `assets/mason_jar_new/new_jello_block/` (10 files)
- `assets/mason_jar_new/new_mason_jar_interior/honey_jar_interior_texture.png`

*changed (35)*

- `assets/mason_jar_new/new_jam_block/` (10 files)
- `assets/mason_jar_new/new_jar/banana_jam.png`
- `assets/mason_jar_new/new_jar/cherry_jam.png`
- `assets/mason_jar_new/new_jar/green_grape_jam.png`
- `assets/mason_jar_new/new_jar/mulberry_jam.png`
- `assets/mason_jar_new/new_jar/pepper_jam.png`
- `assets/mason_jar_new/new_jar/raspberry_jam.png`
- `assets/mason_jar_new/new_jar/red_grape_jam.png`
- `assets/mason_jar_new/new_jar/salmonberry_jam.png`
- `assets/mason_jar_new/new_jello_bowl/banana_jello_bowl.png`
- `assets/mason_jar_new/new_jello_bowl/cherry_jello_bowl.png`
- `assets/mason_jar_new/new_jello_bowl/green_grape_jello_bowl.png`
- `assets/mason_jar_new/new_jello_bowl/mulberry_jello_bowl.png`
- `assets/mason_jar_new/new_jello_bowl/raspberry_jello_bowl.png`
- `assets/mason_jar_new/new_jello_bowl/red_grape_jello_bowl.png`
- `assets/mason_jar_new/new_jello_bowl/salmonberry_jello_bowl.png`
- `assets/mason_jar_new/new_jello_bowl/strawberries_jello_bowl.png`
- `assets/mason_jar_new/new_mason_jar_interior/banana_jam_interior_texture.png`
- `assets/mason_jar_new/new_mason_jar_interior/cherry_jam_interior_texture.png`
- `assets/mason_jar_new/new_mason_jar_interior/green_grape_jam_interior_texture.png`
- `assets/mason_jar_new/new_mason_jar_interior/mulberry_jam_interior_texture.png`
- `assets/mason_jar_new/new_mason_jar_interior/raspberry_jam_interior_texture.png`
- `assets/mason_jar_new/new_mason_jar_interior/red_grape_jam_interior_texture.png`
- `assets/mason_jar_new/new_mason_jar_interior/salmonberry_jam_interior_texture.png`
- `startup_scripts/_lib/block_dict.js`
- `startup_scripts/_lib/item_dict.js`

*removed (1)*

- `assets/creativeengineering/textures/slot/empty_face_slot.png`

</details>

### Removals (from 1.2.00)

Delete on the server (1, also in removals_server.txt):

- `kubejs/assets/creativeengineering/textures/slot/empty_face_slot.png`

Delete on the client (1, also in removals_client.txt):

- `kubejs/assets/creativeengineering/textures/slot/empty_face_slot.png`

<!-- deploy:1.2.00 -->
## 1.2.00 - 2026-11-03 20:38

- Minecraft 1.19.2, Forge 43.3.9
- Commit: 9848e5cb + 67 uncommitted file(s)
- Since: 1.1.06
- Deployed: client 2026-11-03 20:40; server 2026-11-03 20:55
- Contents: 364 server+client mods, 43 client-only mods, 29 resource pack files, 16 shader pack files
- Payload: install, config functional: 2870 files, 549.2 MB (mods 364, client_mods 43, kubejs 2015, config 362, defaultconfigs 11, resourcepacks 29, shaderpacks 16, vinery_upstream 2, miners_upstream 2, rustic_upstream 1, roll_upstream 1, largemeals_upstream 1, farmers_upstream 1, oceanic_upstream 1, enders_upstream 1, goldenfood_upstream 1, server 8, world_serverconfig 11)
- Notes: 1.2.00 full install payload (Creative Split): all in-tree mods rebuilt from source 2026-11-03
- Built with warnings:
  - kubejs/exported/items_by_mod/displaydelight.json is older than mods/creativedelight-1.0.0.jar: run `/dumpitemsbymod displaydelight`, then tools/gen_display_delight_models.py
  - 67 uncommitted change(s) in shipped folders (commit 9848e5cb + working tree)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 9: bullet is 1128 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 20: bullet is 360 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 27: bullet is 301 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 29: bullet is 326 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 38: bullet is 567 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 46: bullet is 956 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 55: bullet is 951 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 61: bullet is 327 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 66: bullet is 859 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 73: bullet is 345 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 81: bullet is 367 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 105: bullet is 371 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 115: bullet is 640 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 123: bullet is 700 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 181: bullet is 396 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 213: bullet is 1090 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 226: bullet is 501 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 240: bullet is 399 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 281: bullet is 839 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 305: bullet is 390 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 317: bullet is 465 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 501: bullet is 426 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 542: bullet is 451 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 547: bullet is 452 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.0.0.md: line 633: bullet is 430 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 21: bullet is 484 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 30: bullet is 306 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 33: bullet is 404 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 63: bullet is 425 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 76: bullet is 437 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 95: bullet is 358 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 110: bullet is 593 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 116: bullet is 453 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 124: bullet is 386 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 132: bullet is 427 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 139: bullet is 360 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 146: bullet is 497 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 198: bullet is 458 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 201: bullet is 331 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 203: bullet is 484 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 206: bullet is 412 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 214: bullet is 362 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 230: bullet is 316 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 273: bullet is 726 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 291: bullet is 483 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 304: bullet is 325 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 305: bullet is 491 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 349: bullet is 320 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 384: bullet is 447 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.03.md: line 49: bullet is 437 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.03.md: line 58: bullet is 317 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.03.md: line 64: bullet is 542 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.03.md: line 264: bullet is 614 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.04.md: line 66: bullet is 394 characters (over 300: split it or use a sub-bullet)

### Changes

Mods added (8):

- creativebrewing `creativebrewing-1.0.0.jar` (both)
- creativecalendar `creativecalendar-1.0.0.jar` (both)
- creativecompat `creativecompat-1.0.0.jar` (both)
- creativedelight `creativedelight-1.0.0.jar` (both)
- creativeworldgen `creativeworldgen-1.0.0.jar` (both)
- FTB Chunks (NeoForge) `ftb-chunks-forge-1902.4.7-build.420.jar` (both)
- FTB Essentials (Forge & Fabric) `ftb-essentials-forge-1902.3.5-build.120.jar` (both)
- FTB Quests Optimizer 1.2.1-1.19.2 `FTBQuestsOptimizer-forge-1.2.1-1.19.2.jar` (both)

Mods updated (2):

- creative_labels: `creativeLabels-1.0.0.jar` -> `creativeLabels-1.0.1.jar`
- creativeengineering: `creativeengineering-1.1.04.jar` -> `creativeengineering-1.1.08.jar`

Mods removed (15):

- baby_mobs `babyMobs-1.0.0.jar` (was both)
- Canned Goods :| 1.0.3 `CannedGoods-1.19.2-3.jar` (was both)
- Create : The Salt 1.1.0 `create_salt 1.19.2-1.1.0.jar` (was both)
- creative_brewing `creative_brewing-1.0.0.jar` (was both)
- creative_delight `creative_delight-1.0.0.jar` (was both)
- displaydelight `backportedDisplay-1.7.0-ce-19.2-01.jar` (was both)
- fungidelight `backportedFungi-1.3-ce-19.2-01.jar` (was both)
- Golden Foods! 1.19.2-2.0.0 `goldenfood-1.19.2-2.0.0.jar` (was both)
- incubation_additions `incubationAdditions-1.1.0.jar` (was both)
- miners_delight `backportedMiners-1.4.5-ce-19.2-01.jar` (was both)
- more_mooblooms `moreMooblooms-1.1.0.jar` (was both)
- Nether's Delight 1.19-3.1 `NethersDelight-1.19-3.1.jar` (was both)
- The Salt 1.2.4.1 `salt-1.19.2-1.2.4.1.jar` (was both)
- veggiesdelight `backportedVeggies-1.9.2-ce-19.2-03.jar` (was both)
- vintagedelight `backportedVintage-0.1.6-ce-19.2-09.jar` (was both)

<details><summary>kubejs/: 140 added, 77 changed, 1080 removed</summary>

*added (140)*

- `assets/creativedelight/textures/block/treated_stick.png`
- `assets/creativedelight/textures/block/treated_stick_cross.png`
- `assets/creativeengineering/changelog/1.0.0.md`
- `assets/creativeengineering/changelog/1.2.00.md`
- `assets/creativeengineering/textures/item/` (17 files)
- `assets/farmersdelight/textures/item/` (11 files)
- `assets/fruitsdelight/blockstates/attached_hamimelon_stem.json`
- `assets/mason_jar_new/new_jam_block/` (10 files)
- `assets/mason_jar_new/new_jar/` (16 files)
- `assets/mason_jar_new/new_jello_bowl/` (10 files)
- `assets/mason_jar_new/new_jelly_block/` (10 files)
- `assets/mason_jar_new/new_mason_jar_interior/` (41 files)
- `assets/minecraft/blockstates/attached_melon_stem.json`
- `assets/minecraft/blockstates/attached_pumpkin_stem.json`
- `assets/vintagedelight/textures/item/cucumber_dough.png`
- `client_scripts/plantable_tooltip.js`
- `data/creativeengineering/worldgen/structure/waystone_ruin_part.json`
- `data/creativeengineering/worldgen/template_pool/waystone_ruin_part.json`
- `data/endersdelight/loot_modifiers/scavenging_shulker_mollusk_from_shulker.json`
- `data/fruitsdelight/loot_tables/blocks/lemon_tree.json`
- `data/immersiveengineering/loot_tables/blocks/potted_hemp.json`
- `data/miners_delight/loot_tables/blocks/potted_gossypium.json`
- `data/philipsruins/worldgen/structure/lost_soul_city.json`
- `data/philipsruins/worldgen/structure/lost_soul_dungeon.json`
- `data/philipsruins/worldgen/structure/rare_ruin.json`
- `data/philipsruins/worldgen/structure/start_nether_ruin.json`
- `data/upgrade_aquatic/separated_leaves/river.json`
- `generation_scripts/food/food_tuning.json`
- `server_scripts/_lib/removed_item_tags.js`
- `server_scripts/tags/plantabletags.js`
- `startup_scripts/_lib/misc_dict.js`
- `startup_scripts/_lib/tool_dict.js`

*changed (77)*

- `assets/creativeengineering/jei_world/jar_interaction/generated.json`
- `assets/creativeengineering/jei_world/jar_storage/generated.json`
- `assets/creativeengineering/lang/en_us.json`
- `assets/creativeengineering/textures/block/dough_block/cucumber_dough_block.png`
- `assets/creativeengineering/textures/item/seasoned/cheese.png`
- `assets/creativeengineering/textures/item/seasoned/garlic.png`
- `assets/creativeengineering/textures/item/seasoned/onion.png`
- `assets/creativeengineering/textures/item/seasoned/sugar.png`
- `assets/creativeengineering/textures/item/seasoned/void_pepper.png`
- `assets/displaydelight/lang/en_us.json`
- `assets/pneumaticcraft/lang/en_us.json`
- `assets/salt/textures/item/salted_overlay.png`
- `client_scripts/fluid_jei.js`
- `client_scripts/namechanges.js`
- `client_scripts/tooltips.js`
- `data/creativeengineering/forge/biome_modifier/moobloom_cows.json`
- `data/creativeengineering/moonlight/soft_fluids/nut_milk.json`
- `data/salt/loot_tables/cauldron_evaporation/salt_full.json`
- `data/salt/loot_tables/cauldron_evaporation/salt_level_1.json`
- `data/salt/loot_tables/cauldron_evaporation/salt_level_2.json`
- `generation_scripts/food/comfort_nourishment.json`
- `generation_scripts/food/food_families.json`
- `generation_scripts/stacks/stack_sizes.json`
- `generation_scripts/worldgen/` (14 files)
- `server_scripts/_lib/export_io.js`
- `server_scripts/_lib/java_guard.js`
- `server_scripts/cooking/cooking.js`
- `server_scripts/economy/trades.js`
- `server_scripts/economy/wandering_trades.js`
- `server_scripts/engineering/dust.js`
- `server_scripts/engineering/fabric.js`
- `server_scripts/equipment/end_gear.js`
- `server_scripts/magic/enchants.js`
- `server_scripts/other/item_merges.js`
- `server_scripts/tags/` (12 files)
- `server_scripts/wood/bark.js`
- `server_scripts/wood/wood_types.js`
- `startup_scripts/_lib/block_dict.js`
- `startup_scripts/_lib/fluid_dict.js`
- `startup_scripts/_lib/food_dict.js`
- `startup_scripts/_lib/food_grammar.js`
- `startup_scripts/_lib/item_dict.js`
- `startup_scripts/_lib/item_merges.js`
- `startup_scripts/_lib/removed_items.js`
- `startup_scripts/_lib/removed_woods.js`
- `startup_scripts/changes/pnc_tooltips.js`
- `startup_scripts/changes/transition_items.js`
- `startup_scripts/func/trade_helper.js`
- `startup_scripts/func/tune_tools.js`
- `startup_scripts/items/decor_blocks.js`
- `startup_scripts/items/dust_piles.js`
- `startup_scripts/items/echo_tools.js`
- `startup_scripts/items/plate_blocks.js`

*removed (1080)*

- `assets/prepared_flesh.png`
- `assets/creative_delight/textures/block/treated_stick.png`
- `assets/creative_delight/textures/block/treated_stick_cross.png`
- `assets/creativeengineering/blockstates/weathered_cardboard_box.json`
- `assets/creativeengineering/models/block/weathered_cardboard_box.json`
- `assets/creativeengineering/models/item/weathered_cardboard_box.json`
- `assets/creativeengineering/textures/block/weathered_cardboard_box.png`
- `client_scripts/armor_effects_tooltip.js`
- `client_scripts/potion_buckets.js`
- `client_scripts/texture_tool.js`
- `client_scripts/tool_effects_tooltip.js`
- `data/creativeengineering/curios/entities/player_hands_face.json`
- `data/creativeengineering/curios/slots/face.json`
- `data/creativeengineering/curios/slots/feet.json`
- `data/creativeengineering/curios/slots/hands.json`
- `data/creativeengineering/loot_tables/gameplay/fishing_net/coral.json`
- `data/creativeengineering/loot_tables/gameplay/fishing_net/junk.json`
- `data/creativeengineering/loot_tables/gameplay/fishing_net/ocean_treasure.json`
- `data/creativeengineering/loot_tables/misc/monster_box_reward.json`
- `data/creativeengineering/moonlight/soft_fluids/` (15 files)
- `data/creativeengineering/paintings/alexsmobs/dog_poker.json`
- `data/creativeengineering/paintings/alexsmobs/dog_poker.png`
- `data/creativeengineering/paintings/alexsmobs/nft.json`
- `data/creativeengineering/paintings/alexsmobs/nft.png`
- `data/creativeengineering/paintings/buzzier_bees/candle.json`
- `data/creativeengineering/paintings/buzzier_bees/candle.png`
- `data/creativeengineering/paintings/cccbridge/funny_redrouters.json`
- `data/creativeengineering/paintings/cccbridge/funny_redrouters.png`
- `data/creativeengineering/paintings/clayworks/baked.json`
- `data/creativeengineering/paintings/clayworks/baked.png`
- `data/creativeengineering/paintings/create_things_and_misc/create_2022.json`
- `data/creativeengineering/paintings/create_things_and_misc/create_2022.png`
- `data/creativeengineering/paintings/darkpaintings/` (60 files)
- `data/creativeengineering/paintings/handcrafted/` (56 files)
- `data/creativeengineering/paintings/minecraft/` (60 files)
- `data/creativeengineering/paintings/minecraft_style_paintings/` (24 files)
- `data/creativeengineering/paintings/neapolitan/cone.json`
- `data/creativeengineering/paintings/neapolitan/cone.png`
- `data/creativeengineering/paintings/neapolitan/dawn.json`
- `data/creativeengineering/paintings/neapolitan/dawn.png`
- `data/creativeengineering/paintings/neapolitan/scream.json`
- `data/creativeengineering/paintings/neapolitan/scream.png`
- `data/creativeengineering/paintings/paintings_pack1/` (98 files)
- `data/creativeengineering/paintings/rebirth_paintings/` (500 files)
- `data/creativeengineering/paintings/supplementaries/bombs.json`
- `data/creativeengineering/paintings/supplementaries/bombs.png`
- `data/creativeengineering/paintings/toomanypaintings/` (130 files)
- `data/creativeengineering/paintings/upgrade_aquatic/sightless.json`
- `data/creativeengineering/paintings/upgrade_aquatic/sightless.png`
- `data/more_mooblooms/moobloom_spawns/creativeengineering.json`
- `data/oceanic_delight/loot_tables/gameplay/fishing_net_on_kelp.json`
- `data/oceanic_delight/loot_tables/gameplay/fishing_net_on_sea_grass.json`
- `data/vintagedelight/moonlight/soft_fluids/pepper_jam.json`
- `data/vintagedelight/moonlight/soft_fluids/relish.json`
- `data/watchtower_building/advancements/watchtower_found.json`
- `generation_scripts/food/can_servings.json`
- `generation_scripts/food/can_types.json`
- `generation_scripts/food/food_types.json`
- `generation_scripts/food/mortar_catalog.json`
- `generation_scripts/food/placeable.json`
- `server_scripts/_lib/` (30 files)
- `server_scripts/cooking/alcohol.js`
- `server_scripts/economy/coin.js`
- `server_scripts/engineering/potion_bottling.js`
- `server_scripts/engineering/potion_buckets.js`
- `server_scripts/engineering/sample_syringe.js`
- `server_scripts/equipment/tipped_arrows.js`
- `server_scripts/loot/` (13 files)
- `server_scripts/magic/armor_effects.js`
- `server_scripts/magic/lava_vision.js`
- `server_scripts/magic/tool_effects.js`
- `server_scripts/other/dead_recipe_removal.js`
- `server_scripts/other/feature_ports.js`
- `server_scripts/other/flowers.js`
- `server_scripts/other/harvest.js`
- `server_scripts/other/jeed_providers.js`
- `server_scripts/other/misc_mods.js`
- `server_scripts/other/removed_mobs.js`
- `server_scripts/other/starter_kit.js`
- `server_scripts/tags/entitytags.js`
- `server_scripts/tags/item_physics_tags.js`
- `server_scripts/tags/loottags.js`
- `server_scripts/worldgen/` (11 files)
- `startup_scripts/cooking/alcohol_drinks.js`
- `startup_scripts/cooking/food_values.js`
- `startup_scripts/cooking/potions.js`
- `startup_scripts/func/armor_effects.js`
- `startup_scripts/func/item_physics.js`
- `startup_scripts/func/potion_area.js`
- `startup_scripts/func/sample_syringe.js`
- `startup_scripts/func/tool_effects.js`
- `startup_scripts/items/potion_buckets.js`
- `startup_scripts/items/sample_syringe.js`
- `startup_scripts/magic/magic_resistance.js`

</details>

config/: 12 added, 13 changed, 5 removed:

*added (12)*

- `/` (12 files)

*changed (13)*

- `/` (10 files)
- `jei/ingredient-list-mod-sort-order.ini`
- `jei/recipe-category-sort-order.ini`
- `worldedit/worldedit.properties`

*removed (5)*

- `creative_brewing-common.toml`
- `creative_delight-common.toml`
- `displaydelight-common.toml`
- `salt-common.toml`
- `vintagedelight-common.toml`

defaultconfigs/: 3 added, 0 changed, 0 removed:

*added (3)*

- `ftbessentials-server.snbt`
- `ftbchunks/client-config.snbt`
- `ftbchunks/ftbchunks-world.snbt`

miners_upstream/: 1 added, 0 changed, 0 removed:

*added (1)*

- `miners_delight-1.19.2-1.1.2.jar`

roll_upstream/: 1 added, 0 changed, 0 removed:

*added (1)*

- `roll_delight-1.3.1-forge-1.20.1.jar`

largemeals_upstream/: 1 added, 0 changed, 0 removed:

*added (1)*

- `largemeals-1.20.1-1.3.0.jar`

oceanic_upstream/: 1 added, 0 changed, 0 removed:

*added (1)*

- `oceanic_delight-1.0.1-forge-1.19.2.jar`

enders_upstream/: 1 added, 0 changed, 0 removed:

*added (1)*

- `endersdelight-1.1.4.jar`

goldenfood_upstream/: 1 added, 0 changed, 0 removed:

*added (1)*

- `goldenfood-1.19.2-2.0.0.jar`

### Removals

<details><summary>Delete on the server (1102, also in removals_server.txt)</summary>

- `config/creative_brewing-common.toml`
- `config/creative_delight-common.toml`
- `config/displaydelight-common.toml`
- `config/salt-common.toml`
- `config/vintagedelight-common.toml`
- `kubejs/assets/creative_delight/textures/block/treated_stick.png`
- `kubejs/assets/creative_delight/textures/block/treated_stick_cross.png`
- `kubejs/assets/creativeengineering/blockstates/weathered_cardboard_box.json`
- `kubejs/assets/creativeengineering/models/block/weathered_cardboard_box.json`
- `kubejs/assets/creativeengineering/models/item/weathered_cardboard_box.json`
- `kubejs/assets/creativeengineering/textures/block/weathered_cardboard_box.png`
- `kubejs/assets/prepared_flesh.png`
- `kubejs/client_scripts/armor_effects_tooltip.js`
- `kubejs/client_scripts/potion_buckets.js`
- `kubejs/client_scripts/texture_tool.js`
- `kubejs/client_scripts/tool_effects_tooltip.js`
- `kubejs/data/creativeengineering/curios/entities/player_hands_face.json`
- `kubejs/data/creativeengineering/curios/slots/face.json`
- `kubejs/data/creativeengineering/curios/slots/feet.json`
- `kubejs/data/creativeengineering/curios/slots/hands.json`
- `kubejs/data/creativeengineering/loot_tables/gameplay/fishing_net/coral.json`
- `kubejs/data/creativeengineering/loot_tables/gameplay/fishing_net/junk.json`
- `kubejs/data/creativeengineering/loot_tables/gameplay/fishing_net/ocean_treasure.json`
- `kubejs/data/creativeengineering/loot_tables/misc/monster_box_reward.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/baked_cod_stew_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/bat_soup_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/beef_stew_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/beetroot_soup_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/bone_broth_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/cave_soup_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/chicken_soup_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/fish_stew_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/insect_stew_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/mushroom_stew_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/noodle_soup_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/onion_soup_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/pumpkin_soup_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/rabbit_stew_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/vegetable_soup_cup.json`
- `kubejs/data/creativeengineering/paintings/alexsmobs/dog_poker.json`
- `kubejs/data/creativeengineering/paintings/alexsmobs/dog_poker.png`
- `kubejs/data/creativeengineering/paintings/alexsmobs/nft.json`
- `kubejs/data/creativeengineering/paintings/alexsmobs/nft.png`
- `kubejs/data/creativeengineering/paintings/buzzier_bees/candle.json`
- `kubejs/data/creativeengineering/paintings/buzzier_bees/candle.png`
- `kubejs/data/creativeengineering/paintings/cccbridge/funny_redrouters.json`
- `kubejs/data/creativeengineering/paintings/cccbridge/funny_redrouters.png`
- `kubejs/data/creativeengineering/paintings/clayworks/baked.json`
- `kubejs/data/creativeengineering/paintings/clayworks/baked.png`
- `kubejs/data/creativeengineering/paintings/create_things_and_misc/create_2022.json`
- `kubejs/data/creativeengineering/paintings/create_things_and_misc/create_2022.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/a_distant_light.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/a_distant_light.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/afternoon_volcano.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/afternoon_volcano.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/antler_maze.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/antler_maze.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/bubbles.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/bubbles.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/cottage_by_the_river.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/cottage_by_the_river.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/crimson_taiga.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/crimson_taiga.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/daybreak.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/daybreak.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/enderman.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/enderman.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/in_the_air.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/in_the_air.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/kerstball.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/kerstball.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/last_dreams_at_candyland.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/last_dreams_at_candyland.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/lumberjack.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/lumberjack.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/mr_moon.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/mr_moon.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/oceanic_view.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/oceanic_view.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/planets.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/planets.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/santa_moon.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/santa_moon.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/seavibe.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/seavibe.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/sir_ramfrez_yarn_paradise.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/sir_ramfrez_yarn_paradise.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/skyblock.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/skyblock.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/snowman_scenery.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/snowman_scenery.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/summer_heat.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/summer_heat.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/tetromino.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/tetromino.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/the_most_sweet_candy.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/the_most_sweet_candy.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/the_secret_neighborhood.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/the_secret_neighborhood.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/the_tower.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/the_tower.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/the_wheel.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/the_wheel.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/turkey.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/turkey.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/village.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/village.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/watching_the_sunset.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/watching_the_sunset.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/whale_dream.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/whale_dream.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/ad_astra.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/ad_astra.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/apple.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/apple.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/beach_sunrise_left.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/beach_sunrise_left.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/beach_sunrise_mid.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/beach_sunrise_mid.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/beach_sunrise_right.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/beach_sunrise_right.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/broken_birches.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/broken_birches.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/broken_birches_left_sidepanel.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/broken_birches_left_sidepanel.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/broken_birches_right_sidepanel.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/broken_birches_right_sidepanel.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/cookies_on_a_plate.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/cookies_on_a_plate.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/coral_depths.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/coral_depths.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/desert_plateau.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/desert_plateau.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/flower_in_the_darkness.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/flower_in_the_darkness.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/green_woods.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/green_woods.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/lava_puddles.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/lava_puddles.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/love_flowers.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/love_flowers.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/marigold_meadows.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/marigold_meadows.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/misty_mountain_left_sidepanel.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/misty_mountain_left_sidepanel.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/misty_mountain_right_sidepanel.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/misty_mountain_right_sidepanel.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/misty_mountains.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/misty_mountains.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/my_man_diorite.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/my_man_diorite.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/mysterious_mangroves.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/mysterious_mangroves.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/nian_cat.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/nian_cat.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/pride_steve.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/pride_steve.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/rocky_beach.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/rocky_beach.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/safari_sunset.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/safari_sunset.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/small_safari_sunset.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/small_safari_sunset.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/terrarium.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/terrarium.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/the_cat_and_the_cup.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/the_cat_and_the_cup.png`
- `kubejs/data/creativeengineering/paintings/minecraft/alban.json`
- `kubejs/data/creativeengineering/paintings/minecraft/alban.png`
- `kubejs/data/creativeengineering/paintings/minecraft/aztec.json`
- `kubejs/data/creativeengineering/paintings/minecraft/aztec.png`
- `kubejs/data/creativeengineering/paintings/minecraft/aztec2.json`
- `kubejs/data/creativeengineering/paintings/minecraft/aztec2.png`
- `kubejs/data/creativeengineering/paintings/minecraft/bomb.json`
- `kubejs/data/creativeengineering/paintings/minecraft/bomb.png`
- `kubejs/data/creativeengineering/paintings/minecraft/burning_skull.json`
- `kubejs/data/creativeengineering/paintings/minecraft/burning_skull.png`
- `kubejs/data/creativeengineering/paintings/minecraft/bust.json`
- `kubejs/data/creativeengineering/paintings/minecraft/bust.png`
- `kubejs/data/creativeengineering/paintings/minecraft/courbet.json`
- `kubejs/data/creativeengineering/paintings/minecraft/courbet.png`
- `kubejs/data/creativeengineering/paintings/minecraft/creebet.json`
- `kubejs/data/creativeengineering/paintings/minecraft/creebet.png`
- `kubejs/data/creativeengineering/paintings/minecraft/donkey_kong.json`
- `kubejs/data/creativeengineering/paintings/minecraft/donkey_kong.png`
- `kubejs/data/creativeengineering/paintings/minecraft/earth.json`
- `kubejs/data/creativeengineering/paintings/minecraft/earth.png`
- `kubejs/data/creativeengineering/paintings/minecraft/fighters.json`
- `kubejs/data/creativeengineering/paintings/minecraft/fighters.png`
- `kubejs/data/creativeengineering/paintings/minecraft/fire.json`
- `kubejs/data/creativeengineering/paintings/minecraft/fire.png`
- `kubejs/data/creativeengineering/paintings/minecraft/graham.json`
- `kubejs/data/creativeengineering/paintings/minecraft/graham.png`
- `kubejs/data/creativeengineering/paintings/minecraft/kebab.json`
- `kubejs/data/creativeengineering/paintings/minecraft/kebab.png`
- `kubejs/data/creativeengineering/paintings/minecraft/match.json`
- `kubejs/data/creativeengineering/paintings/minecraft/match.png`
- `kubejs/data/creativeengineering/paintings/minecraft/pigscene.json`
- `kubejs/data/creativeengineering/paintings/minecraft/pigscene.png`
- `kubejs/data/creativeengineering/paintings/minecraft/plant.json`
- `kubejs/data/creativeengineering/paintings/minecraft/plant.png`
- `kubejs/data/creativeengineering/paintings/minecraft/pointer.json`
- `kubejs/data/creativeengineering/paintings/minecraft/pointer.png`
- `kubejs/data/creativeengineering/paintings/minecraft/pool.json`
- `kubejs/data/creativeengineering/paintings/minecraft/pool.png`
- `kubejs/data/creativeengineering/paintings/minecraft/sea.json`
- `kubejs/data/creativeengineering/paintings/minecraft/sea.png`
- `kubejs/data/creativeengineering/paintings/minecraft/skeleton.json`
- `kubejs/data/creativeengineering/paintings/minecraft/skeleton.png`
- `kubejs/data/creativeengineering/paintings/minecraft/skull_and_roses.json`
- `kubejs/data/creativeengineering/paintings/minecraft/skull_and_roses.png`
- `kubejs/data/creativeengineering/paintings/minecraft/stage.json`
- `kubejs/data/creativeengineering/paintings/minecraft/stage.png`
- `kubejs/data/creativeengineering/paintings/minecraft/sunset.json`
- `kubejs/data/creativeengineering/paintings/minecraft/sunset.png`
- `kubejs/data/creativeengineering/paintings/minecraft/void.json`
- `kubejs/data/creativeengineering/paintings/minecraft/void.png`
- `kubejs/data/creativeengineering/paintings/minecraft/wanderer.json`
- `kubejs/data/creativeengineering/paintings/minecraft/wanderer.png`
- `kubejs/data/creativeengineering/paintings/minecraft/wasteland.json`
- `kubejs/data/creativeengineering/paintings/minecraft/wasteland.png`
- `kubejs/data/creativeengineering/paintings/minecraft/water.json`
- `kubejs/data/creativeengineering/paintings/minecraft/water.png`
- `kubejs/data/creativeengineering/paintings/minecraft/wind.json`
- `kubejs/data/creativeengineering/paintings/minecraft/wind.png`
- `kubejs/data/creativeengineering/paintings/minecraft/wither.json`
- `kubejs/data/creativeengineering/paintings/minecraft/wither.png`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/american_gothic.json`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/american_gothic.png`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/creatione_di_adamo.json`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/creatione_di_adamo.png`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/de_sterrennacht.json`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/de_sterrennacht.png`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/gioconda.json`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/gioconda.png`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/la_jovendelaperla.json`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/la_jovendelaperla.png`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/la_ultima_cena.json`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/la_ultima_cena.png`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/lefillsdelhomme.json`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/lefillsdelhomme.png`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/olas.json`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/olas.png`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/persistenciadelamemoria.json`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/persistenciadelamemoria.png`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/sunflowers.json`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/sunflowers.png`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/the_scream.json`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/the_scream.png`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/van_goh.json`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/van_goh.png`
- `kubejs/data/creativeengineering/paintings/neapolitan/cone.json`
- `kubejs/data/creativeengineering/paintings/neapolitan/cone.png`
- `kubejs/data/creativeengineering/paintings/neapolitan/dawn.json`
- `kubejs/data/creativeengineering/paintings/neapolitan/dawn.png`
- `kubejs/data/creativeengineering/paintings/neapolitan/scream.json`
- `kubejs/data/creativeengineering/paintings/neapolitan/scream.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1banksy_1.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1banksy_1.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_12.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_12.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_13.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_13.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_15.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_15.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_16.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_16.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_17.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_17.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_25.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_25.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_27.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_27.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_28.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_28.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_3.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_3.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_30.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_30.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_33.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_33.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_4.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_4.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_5.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_5.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1vinci_1.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1vinci_1.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_10.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_10.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_14.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_14.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_18.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_18.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_22.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_22.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_23.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_23.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_26.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_26.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_29.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_29.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_32.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_32.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_6.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_6.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2garden_1.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2garden_1.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_3salvador_2.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_3salvador_2.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_1garden_2.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_1garden_2.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_1monet_1.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_1monet_1.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_1vinci_3.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_1vinci_3.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_2bek_1.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_2bek_1.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_2bek_19.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_2bek_19.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_2bek_2.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_2bek_2.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_2bek_20.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_2bek_20.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_2bek_21.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_2bek_21.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_2salvador_1.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_2salvador_1.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_3bek_7.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_3bek_7.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_3vici_2.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_3vici_2.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_4bek_34.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_4bek_34.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_3x_2gogh_1.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_3x_2gogh_1.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_3x_3bek_31.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_3x_3bek_31.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_3x_3bek_9.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_3x_3bek_9.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_3x_3garden_3.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_3x_3garden_3.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_3x_3rothko_2.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_3x_3rothko_2.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_4x_2bek_24.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_4x_2bek_24.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_4x_2ryb_3.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_4x_2ryb_3.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_4x_3matejko_1.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_4x_3matejko_1.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_4x_4bek_11.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_4x_4bek_11.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_4x_4bek_8.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_4x_4bek_8.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_4x_4munch_1.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_4x_4munch_1.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/abandon_all_hope.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/abandon_all_hope.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/abandoned.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/abandoned.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/abyss.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/abyss.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/amber.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/amber.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/amethyst.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/amethyst.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/amythest_mountains.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/amythest_mountains.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ancient_building.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ancient_building.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ancient_ruins.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ancient_ruins.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ancient_sculpture.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ancient_sculpture.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/angels.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/angels.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/apollyon.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/apollyon.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/apple_enjoyer.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/apple_enjoyer.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/arid_desert.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/arid_desert.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/aura.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/aura.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/banana_crab.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/banana_crab.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/bananas.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/bananas.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/bartending.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/bartending.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/beautiful_spot.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/beautiful_spot.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/beheaded.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/beheaded.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/birth.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/birth.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/blue_hue.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/blue_hue.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/broken.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/broken.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/builder.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/builder.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/calm.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/calm.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/calm_day.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/calm_day.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/calming.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/calming.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/canine.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/canine.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/caramel_milkyway.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/caramel_milkyway.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cascade.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cascade.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cast_away.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cast_away.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/castle.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/castle.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cavanna.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cavanna.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cellar.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cellar.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/clip.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/clip.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/collage.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/collage.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/collection.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/collection.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/colosseum.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/colosseum.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/columns.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/columns.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/composition.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/composition.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cotton_candy.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cotton_candy.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/courage.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/courage.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cove.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cove.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/creek.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/creek.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cropped.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cropped.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/curious_felines.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/curious_felines.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cursed_forest.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cursed_forest.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dancing_bears.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dancing_bears.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/danger.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/danger.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/death_follows.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/death_follows.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/deaths_requiem.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/deaths_requiem.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/decay.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/decay.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/deity.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/deity.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/demons.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/demons.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dense_forest.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dense_forest.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dense_woods.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dense_woods.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/desert.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/desert.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/deserted.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/deserted.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/devil_incarnate.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/devil_incarnate.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/devouring_man.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/devouring_man.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/divine_clam.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/divine_clam.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/divine_touch.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/divine_touch.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/down_under.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/down_under.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dramatic_snow.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dramatic_snow.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dream_land.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dream_land.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dressed.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dressed.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/drowning.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/drowning.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dry_lands.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dry_lands.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dry_mountains.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dry_mountains.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dunes.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dunes.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dust_2.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dust_2.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dwarf.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dwarf.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dystopia.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dystopia.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/empty_forest.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/empty_forest.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/endless_desert.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/endless_desert.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/endless_forest.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/endless_forest.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/entering_danger.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/entering_danger.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/eruption.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/eruption.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/euphoria.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/euphoria.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/explosive_sight.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/explosive_sight.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/extinction.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/extinction.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/extravagance.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/extravagance.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/fall.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/fall.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/fallen_angel.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/fallen_angel.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/false_hike.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/false_hike.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/familiar_island.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/familiar_island.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/family.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/family.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/famous_painting.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/famous_painting.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/fauna_basket.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/fauna_basket.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/field.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/field.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/field_landscape.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/field_landscape.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/fiery_sunset.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/fiery_sunset.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/fiji_water.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/fiji_water.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/flesh_cavern.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/flesh_cavern.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/flower_head.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/flower_head.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/flowers.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/flowers.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/flute.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/flute.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/flying_woman.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/flying_woman.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/forest.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/forest.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/forested_mountains.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/forested_mountains.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/foresty_hill.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/foresty_hill.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/foresty_hills.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/foresty_hills.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/foresty_plateau.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/foresty_plateau.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/freezing_horse.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/freezing_horse.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/friend.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/friend.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/fruit_man.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/fruit_man.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/funny_monkey.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/funny_monkey.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/gambling_canines.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/gambling_canines.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/gentleman.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/gentleman.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ghost_and_witches.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ghost_and_witches.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/gingerbread_home.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/gingerbread_home.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/glaciers.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/glaciers.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/golden_arches.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/golden_arches.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/grapes.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/grapes.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/graveyard.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/graveyard.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/great_waves.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/great_waves.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/green_dungeon.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/green_dungeon.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ground_control.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ground_control.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hallows_eve.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hallows_eve.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hard_headed.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hard_headed.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/haunted_mansion.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/haunted_mansion.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/have_you_seen_chef.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/have_you_seen_chef.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/heartbroken.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/heartbroken.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hell.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hell.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hells_fire.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hells_fire.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hells_pit.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hells_pit.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hells_tennents.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hells_tennents.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hole.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hole.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/horse.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/horse.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hunter_gatherer.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hunter_gatherer.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ice_cape.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ice_cape.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/icy_peaks.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/icy_peaks.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/incoming_danger.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/incoming_danger.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/incoming_fog.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/incoming_fog.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/intestine_worms.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/intestine_worms.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/isle_of_demise.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/isle_of_demise.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ivory.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ivory.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/lady.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/lady.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/leafs.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/leafs.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/liminal.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/liminal.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/lions_might.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/lions_might.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/madness.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/madness.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/masks.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/masks.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/meat_man.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/meat_man.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/meeting_place.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/meeting_place.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/metropolitan.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/metropolitan.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/misfortune.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/misfortune.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/modern_artist.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/modern_artist.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/moors.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/moors.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mortice.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mortice.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mount_snow.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mount_snow.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mountain_top.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mountain_top.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mountains.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mountains.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mushrooms.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mushrooms.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/musician.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/musician.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mysterious_rocks.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mysterious_rocks.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mythology.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mythology.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/nature.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/nature.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/oasis.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/oasis.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/observing.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/observing.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ocean_breeze.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ocean_breeze.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ocean_surface.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ocean_surface.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/old_bay.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/old_bay.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/old_structure.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/old_structure.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ominous_clouds.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ominous_clouds.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ominous_stones.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ominous_stones.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/orange_feline.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/orange_feline.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/oranges.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/oranges.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/out_of_place_painting.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/out_of_place_painting.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/outdoors.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/outdoors.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/painted_stars.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/painted_stars.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/painter.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/painter.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/pancakes.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/pancakes.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/passing_storm.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/passing_storm.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/peak.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/peak.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/plains.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/plains.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/planktons.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/planktons.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/plateau.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/plateau.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/portrait.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/portrait.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/princess.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/princess.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/produce.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/produce.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/puffer_fish.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/puffer_fish.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/pyramids.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/pyramids.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/reef.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/reef.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/remains.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/remains.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/river.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/river.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/rocky_desert.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/rocky_desert.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/rocky_storm.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/rocky_storm.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/royalty.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/royalty.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ruined.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ruined.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ruins.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ruins.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sacred_angel_from_above.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sacred_angel_from_above.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sakura.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sakura.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sakura_mountain.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sakura_mountain.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sand_castle.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sand_castle.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/scarecrow.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/scarecrow.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/scattering.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/scattering.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/scholars_death.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/scholars_death.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sculpture.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sculpture.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sea_rocks.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sea_rocks.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sea_salt.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sea_salt.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/shepards.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/shepards.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/shiny_earing.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/shiny_earing.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sight.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sight.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/skeleton.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/skeleton.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/smile.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/smile.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/snoot.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/snoot.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/snowed_in.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/snowed_in.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/snowscape.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/snowscape.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/snowy_forest.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/snowy_forest.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/snowy_mountain.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/snowy_mountain.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/snowy_mountain_peak.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/snowy_mountain_peak.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sour_joke.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sour_joke.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/space.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/space.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/starved.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/starved.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/still_life.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/still_life.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/strange_room.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/strange_room.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/stripes.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/stripes.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/summit.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/summit.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sunset_valley.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sunset_valley.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sunsetting.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sunsetting.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sunsetting_alps.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sunsetting_alps.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/supper_time.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/supper_time.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/taiga.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/taiga.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/thalassophobia.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/thalassophobia.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/the_fog.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/the_fog.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/three_heads_are_better_than_two.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/three_heads_are_better_than_two.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/tides.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/tides.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/timeline.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/timeline.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/tropics.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/tropics.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/twigs.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/twigs.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/twins.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/twins.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/underwater.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/underwater.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/unidentified_object.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/unidentified_object.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/uranium.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/uranium.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/vase.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/vase.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/volcano.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/volcano.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/war_face.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/war_face.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/war_horse.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/war_horse.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/warming.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/warming.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/warning.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/warning.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/waves.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/waves.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/west_spring.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/west_spring.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/western_forest.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/western_forest.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/wheat_field.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/wheat_field.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/winder_wonderland.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/winder_wonderland.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/windmill.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/windmill.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/winter_night.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/winter_night.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/woodlands.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/woodlands.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/wrangler.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/wrangler.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/zone.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/zone.png`
- `kubejs/data/creativeengineering/paintings/supplementaries/bombs.json`
- `kubejs/data/creativeengineering/paintings/supplementaries/bombs.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/afternoon.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/afternoon.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/allay.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/allay.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/american.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/american.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/ancient_days.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/ancient_days.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/arthemis.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/arthemis.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/ateneah.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/ateneah.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/automat.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/automat.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/axperty.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/axperty.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/balcony.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/balcony.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/bee.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/bee.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/benda.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/benda.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/cafe.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/cafe.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/clocks.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/clocks.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/cow.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/cow.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/creation.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/creation.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/desperate.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/desperate.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/drowned.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/drowned.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/earth_far_away.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/earth_far_away.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/earth_rise.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/earth_rise.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/enderman.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/enderman.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/false_mirror.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/false_mirror.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/federico.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/federico.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/french.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/french.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/frida.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/frida.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/garden.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/garden.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/ghast.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/ghast.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/giorgio.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/giorgio.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/karma.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/karma.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/lady.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/lady.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/lisa.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/lisa.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/lovers.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/lovers.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/meninas.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/meninas.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/milkmaid.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/milkmaid.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/morning.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/morning.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/narcissus.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/narcissus.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/night.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/night.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/not_reproduced.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/not_reproduced.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/piazza.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/piazza.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/pig.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/pig.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/pillars.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/pillars.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/rain.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/rain.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/renibond.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/renibond.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/rider.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/rider.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/ring.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/ring.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/school.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/school.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/scream.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/scream.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/self_portrait.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/self_portrait.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/sheep.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/sheep.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/skeleton.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/skeleton.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/slime.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/slime.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/snow_golem.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/snow_golem.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/son.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/son.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/spider.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/spider.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/squares.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/squares.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/starry_night.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/starry_night.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/steve.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/steve.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/stray.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/stray.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/swing.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/swing.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/takeamuke.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/takeamuke.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/villager.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/villager.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/wave.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/wave.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/wheat_field.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/wheat_field.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/wither_skeleton.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/wither_skeleton.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/zombie.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/zombie.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/zombie_pigman.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/zombie_pigman.png`
- `kubejs/data/creativeengineering/paintings/upgrade_aquatic/sightless.json`
- `kubejs/data/creativeengineering/paintings/upgrade_aquatic/sightless.png`
- `kubejs/data/more_mooblooms/moobloom_spawns/creativeengineering.json`
- `kubejs/data/oceanic_delight/loot_tables/gameplay/fishing_net_on_kelp.json`
- `kubejs/data/oceanic_delight/loot_tables/gameplay/fishing_net_on_sea_grass.json`
- `kubejs/data/vintagedelight/moonlight/soft_fluids/pepper_jam.json`
- `kubejs/data/vintagedelight/moonlight/soft_fluids/relish.json`
- `kubejs/data/watchtower_building/advancements/watchtower_found.json`
- `kubejs/generation_scripts/food/can_servings.json`
- `kubejs/generation_scripts/food/can_types.json`
- `kubejs/generation_scripts/food/food_types.json`
- `kubejs/generation_scripts/food/mortar_catalog.json`
- `kubejs/generation_scripts/food/placeable.json`
- `kubejs/server_scripts/_lib/dump_all.js`
- `kubejs/server_scripts/_lib/dump_bee_nests.js`
- `kubejs/server_scripts/_lib/dump_biome.js`
- `kubejs/server_scripts/_lib/dump_climate.js`
- `kubejs/server_scripts/_lib/dump_compost.js`
- `kubejs/server_scripts/_lib/dump_crafting_audit.js`
- `kubejs/server_scripts/_lib/dump_crop_growth.js`
- `kubejs/server_scripts/_lib/dump_flower_pots.js`
- `kubejs/server_scripts/_lib/dump_fluid.js`
- `kubejs/server_scripts/_lib/dump_food.js`
- `kubejs/server_scripts/_lib/dump_gear.js`
- `kubejs/server_scripts/_lib/dump_items.js`
- `kubejs/server_scripts/_lib/dump_names.js`
- `kubejs/server_scripts/_lib/dump_paintings.js`
- `kubejs/server_scripts/_lib/dump_physics.js`
- `kubejs/server_scripts/_lib/dump_placeable.js`
- `kubejs/server_scripts/_lib/dump_potions.js`
- `kubejs/server_scripts/_lib/dump_recipes.js`
- `kubejs/server_scripts/_lib/dump_spawns.js`
- `kubejs/server_scripts/_lib/dump_stacks.js`
- `kubejs/server_scripts/_lib/dump_structuregen.js`
- `kubejs/server_scripts/_lib/dump_tags.js`
- `kubejs/server_scripts/_lib/flower_world.js`
- `kubejs/server_scripts/_lib/loot_dump.js`
- `kubejs/server_scripts/_lib/metal_test_recipes.js`
- `kubejs/server_scripts/_lib/recipe_scan.js`
- `kubejs/server_scripts/_lib/sequence_assembly_processes.js`
- `kubejs/server_scripts/_lib/structure_dump.js`
- `kubejs/server_scripts/_lib/villager_trades_dump.js`
- `kubejs/server_scripts/_lib/wood_test_recipes.js`
- `kubejs/server_scripts/cooking/alcohol.js`
- `kubejs/server_scripts/economy/coin.js`
- `kubejs/server_scripts/engineering/potion_bottling.js`
- `kubejs/server_scripts/engineering/potion_buckets.js`
- `kubejs/server_scripts/engineering/sample_syringe.js`
- `kubejs/server_scripts/equipment/tipped_arrows.js`
- `kubejs/server_scripts/loot/00_lib.js`
- `kubejs/server_scripts/loot/05_tuning.js`
- `kubejs/server_scripts/loot/06_dead_maps.js`
- `kubejs/server_scripts/loot/07_rules.js`
- `kubejs/server_scripts/loot/08_leaf_apples.js`
- `kubejs/server_scripts/loot/10_removals.js`
- `kubejs/server_scripts/loot/20_frequency.js`
- `kubejs/server_scripts/loot/30_redistribute.js`
- `kubejs/server_scripts/loot/40_targeted.js`
- `kubejs/server_scripts/loot/95_tag_capture.js`
- `kubejs/server_scripts/loot/99_debug.js`
- `kubejs/server_scripts/loot/loot_config.json`
- `kubejs/server_scripts/loot/loot_index.json`
- `kubejs/server_scripts/magic/armor_effects.js`
- `kubejs/server_scripts/magic/lava_vision.js`
- `kubejs/server_scripts/magic/tool_effects.js`
- `kubejs/server_scripts/other/dead_recipe_removal.js`
- `kubejs/server_scripts/other/feature_ports.js`
- `kubejs/server_scripts/other/flowers.js`
- `kubejs/server_scripts/other/harvest.js`
- `kubejs/server_scripts/other/jeed_providers.js`
- `kubejs/server_scripts/other/misc_mods.js`
- `kubejs/server_scripts/other/removed_mobs.js`
- `kubejs/server_scripts/other/starter_kit.js`
- `kubejs/server_scripts/tags/entitytags.js`
- `kubejs/server_scripts/tags/item_physics_tags.js`
- `kubejs/server_scripts/tags/loottags.js`
- `kubejs/server_scripts/worldgen/_biome_rules.js`
- `kubejs/server_scripts/worldgen/bee_nests.js`
- `kubejs/server_scripts/worldgen/biome_overrides.js`
- `kubejs/server_scripts/worldgen/earth_fill.js`
- `kubejs/server_scripts/worldgen/ground_match.js`
- `kubejs/server_scripts/worldgen/mob_spawns.js`
- `kubejs/server_scripts/worldgen/mushroom_spawns.js`
- `kubejs/server_scripts/worldgen/structure_overrides.js`
- `kubejs/server_scripts/worldgen/terrain_adaptation.js`
- `kubejs/server_scripts/worldgen/water_fill.js`
- `kubejs/server_scripts/worldgen/wild_flowers.js`
- `kubejs/startup_scripts/cooking/alcohol_drinks.js`
- `kubejs/startup_scripts/cooking/food_values.js`
- `kubejs/startup_scripts/cooking/potions.js`
- `kubejs/startup_scripts/func/armor_effects.js`
- `kubejs/startup_scripts/func/item_physics.js`
- `kubejs/startup_scripts/func/potion_area.js`
- `kubejs/startup_scripts/func/sample_syringe.js`
- `kubejs/startup_scripts/func/tool_effects.js`
- `kubejs/startup_scripts/items/potion_buckets.js`
- `kubejs/startup_scripts/items/sample_syringe.js`
- `kubejs/startup_scripts/magic/magic_resistance.js`
- `mods/CannedGoods-1.19.2-3.jar`
- `mods/NethersDelight-1.19-3.1.jar`
- `mods/babyMobs-1.0.0.jar`
- `mods/backportedDisplay-1.7.0-ce-19.2-01.jar`
- `mods/backportedFungi-1.3-ce-19.2-01.jar`
- `mods/backportedMiners-1.4.5-ce-19.2-01.jar`
- `mods/backportedVeggies-1.9.2-ce-19.2-03.jar`
- `mods/backportedVintage-0.1.6-ce-19.2-09.jar`
- `mods/create_salt 1.19.2-1.1.0.jar`
- `mods/creativeLabels-1.0.0.jar`
- `mods/creative_brewing-1.0.0.jar`
- `mods/creative_delight-1.0.0.jar`
- `mods/creativeengineering-1.1.04.jar`
- `mods/goldenfood-1.19.2-2.0.0.jar`
- `mods/incubationAdditions-1.1.0.jar`
- `mods/moreMooblooms-1.1.0.jar`
- `mods/salt-1.19.2-1.2.4.1.jar`

</details>

<details><summary>Delete on the client (1102, also in removals_client.txt)</summary>

- `config/creative_brewing-common.toml`
- `config/creative_delight-common.toml`
- `config/displaydelight-common.toml`
- `config/salt-common.toml`
- `config/vintagedelight-common.toml`
- `kubejs/assets/creative_delight/textures/block/treated_stick.png`
- `kubejs/assets/creative_delight/textures/block/treated_stick_cross.png`
- `kubejs/assets/creativeengineering/blockstates/weathered_cardboard_box.json`
- `kubejs/assets/creativeengineering/models/block/weathered_cardboard_box.json`
- `kubejs/assets/creativeengineering/models/item/weathered_cardboard_box.json`
- `kubejs/assets/creativeengineering/textures/block/weathered_cardboard_box.png`
- `kubejs/assets/prepared_flesh.png`
- `kubejs/client_scripts/armor_effects_tooltip.js`
- `kubejs/client_scripts/potion_buckets.js`
- `kubejs/client_scripts/texture_tool.js`
- `kubejs/client_scripts/tool_effects_tooltip.js`
- `kubejs/data/creativeengineering/curios/entities/player_hands_face.json`
- `kubejs/data/creativeengineering/curios/slots/face.json`
- `kubejs/data/creativeengineering/curios/slots/feet.json`
- `kubejs/data/creativeengineering/curios/slots/hands.json`
- `kubejs/data/creativeengineering/loot_tables/gameplay/fishing_net/coral.json`
- `kubejs/data/creativeengineering/loot_tables/gameplay/fishing_net/junk.json`
- `kubejs/data/creativeengineering/loot_tables/gameplay/fishing_net/ocean_treasure.json`
- `kubejs/data/creativeengineering/loot_tables/misc/monster_box_reward.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/baked_cod_stew_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/bat_soup_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/beef_stew_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/beetroot_soup_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/bone_broth_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/cave_soup_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/chicken_soup_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/fish_stew_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/insect_stew_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/mushroom_stew_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/noodle_soup_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/onion_soup_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/pumpkin_soup_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/rabbit_stew_cup.json`
- `kubejs/data/creativeengineering/moonlight/soft_fluids/vegetable_soup_cup.json`
- `kubejs/data/creativeengineering/paintings/alexsmobs/dog_poker.json`
- `kubejs/data/creativeengineering/paintings/alexsmobs/dog_poker.png`
- `kubejs/data/creativeengineering/paintings/alexsmobs/nft.json`
- `kubejs/data/creativeengineering/paintings/alexsmobs/nft.png`
- `kubejs/data/creativeengineering/paintings/buzzier_bees/candle.json`
- `kubejs/data/creativeengineering/paintings/buzzier_bees/candle.png`
- `kubejs/data/creativeengineering/paintings/cccbridge/funny_redrouters.json`
- `kubejs/data/creativeengineering/paintings/cccbridge/funny_redrouters.png`
- `kubejs/data/creativeengineering/paintings/clayworks/baked.json`
- `kubejs/data/creativeengineering/paintings/clayworks/baked.png`
- `kubejs/data/creativeengineering/paintings/create_things_and_misc/create_2022.json`
- `kubejs/data/creativeengineering/paintings/create_things_and_misc/create_2022.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/a_distant_light.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/a_distant_light.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/afternoon_volcano.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/afternoon_volcano.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/antler_maze.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/antler_maze.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/bubbles.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/bubbles.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/cottage_by_the_river.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/cottage_by_the_river.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/crimson_taiga.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/crimson_taiga.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/daybreak.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/daybreak.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/enderman.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/enderman.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/in_the_air.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/in_the_air.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/kerstball.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/kerstball.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/last_dreams_at_candyland.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/last_dreams_at_candyland.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/lumberjack.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/lumberjack.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/mr_moon.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/mr_moon.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/oceanic_view.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/oceanic_view.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/planets.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/planets.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/santa_moon.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/santa_moon.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/seavibe.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/seavibe.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/sir_ramfrez_yarn_paradise.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/sir_ramfrez_yarn_paradise.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/skyblock.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/skyblock.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/snowman_scenery.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/snowman_scenery.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/summer_heat.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/summer_heat.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/tetromino.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/tetromino.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/the_most_sweet_candy.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/the_most_sweet_candy.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/the_secret_neighborhood.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/the_secret_neighborhood.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/the_tower.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/the_tower.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/the_wheel.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/the_wheel.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/turkey.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/turkey.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/village.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/village.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/watching_the_sunset.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/watching_the_sunset.png`
- `kubejs/data/creativeengineering/paintings/darkpaintings/whale_dream.json`
- `kubejs/data/creativeengineering/paintings/darkpaintings/whale_dream.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/ad_astra.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/ad_astra.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/apple.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/apple.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/beach_sunrise_left.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/beach_sunrise_left.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/beach_sunrise_mid.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/beach_sunrise_mid.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/beach_sunrise_right.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/beach_sunrise_right.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/broken_birches.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/broken_birches.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/broken_birches_left_sidepanel.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/broken_birches_left_sidepanel.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/broken_birches_right_sidepanel.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/broken_birches_right_sidepanel.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/cookies_on_a_plate.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/cookies_on_a_plate.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/coral_depths.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/coral_depths.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/desert_plateau.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/desert_plateau.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/flower_in_the_darkness.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/flower_in_the_darkness.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/green_woods.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/green_woods.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/lava_puddles.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/lava_puddles.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/love_flowers.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/love_flowers.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/marigold_meadows.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/marigold_meadows.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/misty_mountain_left_sidepanel.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/misty_mountain_left_sidepanel.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/misty_mountain_right_sidepanel.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/misty_mountain_right_sidepanel.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/misty_mountains.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/misty_mountains.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/my_man_diorite.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/my_man_diorite.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/mysterious_mangroves.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/mysterious_mangroves.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/nian_cat.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/nian_cat.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/pride_steve.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/pride_steve.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/rocky_beach.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/rocky_beach.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/safari_sunset.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/safari_sunset.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/small_safari_sunset.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/small_safari_sunset.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/terrarium.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/terrarium.png`
- `kubejs/data/creativeengineering/paintings/handcrafted/the_cat_and_the_cup.json`
- `kubejs/data/creativeengineering/paintings/handcrafted/the_cat_and_the_cup.png`
- `kubejs/data/creativeengineering/paintings/minecraft/alban.json`
- `kubejs/data/creativeengineering/paintings/minecraft/alban.png`
- `kubejs/data/creativeengineering/paintings/minecraft/aztec.json`
- `kubejs/data/creativeengineering/paintings/minecraft/aztec.png`
- `kubejs/data/creativeengineering/paintings/minecraft/aztec2.json`
- `kubejs/data/creativeengineering/paintings/minecraft/aztec2.png`
- `kubejs/data/creativeengineering/paintings/minecraft/bomb.json`
- `kubejs/data/creativeengineering/paintings/minecraft/bomb.png`
- `kubejs/data/creativeengineering/paintings/minecraft/burning_skull.json`
- `kubejs/data/creativeengineering/paintings/minecraft/burning_skull.png`
- `kubejs/data/creativeengineering/paintings/minecraft/bust.json`
- `kubejs/data/creativeengineering/paintings/minecraft/bust.png`
- `kubejs/data/creativeengineering/paintings/minecraft/courbet.json`
- `kubejs/data/creativeengineering/paintings/minecraft/courbet.png`
- `kubejs/data/creativeengineering/paintings/minecraft/creebet.json`
- `kubejs/data/creativeengineering/paintings/minecraft/creebet.png`
- `kubejs/data/creativeengineering/paintings/minecraft/donkey_kong.json`
- `kubejs/data/creativeengineering/paintings/minecraft/donkey_kong.png`
- `kubejs/data/creativeengineering/paintings/minecraft/earth.json`
- `kubejs/data/creativeengineering/paintings/minecraft/earth.png`
- `kubejs/data/creativeengineering/paintings/minecraft/fighters.json`
- `kubejs/data/creativeengineering/paintings/minecraft/fighters.png`
- `kubejs/data/creativeengineering/paintings/minecraft/fire.json`
- `kubejs/data/creativeengineering/paintings/minecraft/fire.png`
- `kubejs/data/creativeengineering/paintings/minecraft/graham.json`
- `kubejs/data/creativeengineering/paintings/minecraft/graham.png`
- `kubejs/data/creativeengineering/paintings/minecraft/kebab.json`
- `kubejs/data/creativeengineering/paintings/minecraft/kebab.png`
- `kubejs/data/creativeengineering/paintings/minecraft/match.json`
- `kubejs/data/creativeengineering/paintings/minecraft/match.png`
- `kubejs/data/creativeengineering/paintings/minecraft/pigscene.json`
- `kubejs/data/creativeengineering/paintings/minecraft/pigscene.png`
- `kubejs/data/creativeengineering/paintings/minecraft/plant.json`
- `kubejs/data/creativeengineering/paintings/minecraft/plant.png`
- `kubejs/data/creativeengineering/paintings/minecraft/pointer.json`
- `kubejs/data/creativeengineering/paintings/minecraft/pointer.png`
- `kubejs/data/creativeengineering/paintings/minecraft/pool.json`
- `kubejs/data/creativeengineering/paintings/minecraft/pool.png`
- `kubejs/data/creativeengineering/paintings/minecraft/sea.json`
- `kubejs/data/creativeengineering/paintings/minecraft/sea.png`
- `kubejs/data/creativeengineering/paintings/minecraft/skeleton.json`
- `kubejs/data/creativeengineering/paintings/minecraft/skeleton.png`
- `kubejs/data/creativeengineering/paintings/minecraft/skull_and_roses.json`
- `kubejs/data/creativeengineering/paintings/minecraft/skull_and_roses.png`
- `kubejs/data/creativeengineering/paintings/minecraft/stage.json`
- `kubejs/data/creativeengineering/paintings/minecraft/stage.png`
- `kubejs/data/creativeengineering/paintings/minecraft/sunset.json`
- `kubejs/data/creativeengineering/paintings/minecraft/sunset.png`
- `kubejs/data/creativeengineering/paintings/minecraft/void.json`
- `kubejs/data/creativeengineering/paintings/minecraft/void.png`
- `kubejs/data/creativeengineering/paintings/minecraft/wanderer.json`
- `kubejs/data/creativeengineering/paintings/minecraft/wanderer.png`
- `kubejs/data/creativeengineering/paintings/minecraft/wasteland.json`
- `kubejs/data/creativeengineering/paintings/minecraft/wasteland.png`
- `kubejs/data/creativeengineering/paintings/minecraft/water.json`
- `kubejs/data/creativeengineering/paintings/minecraft/water.png`
- `kubejs/data/creativeengineering/paintings/minecraft/wind.json`
- `kubejs/data/creativeengineering/paintings/minecraft/wind.png`
- `kubejs/data/creativeengineering/paintings/minecraft/wither.json`
- `kubejs/data/creativeengineering/paintings/minecraft/wither.png`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/american_gothic.json`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/american_gothic.png`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/creatione_di_adamo.json`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/creatione_di_adamo.png`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/de_sterrennacht.json`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/de_sterrennacht.png`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/gioconda.json`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/gioconda.png`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/la_jovendelaperla.json`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/la_jovendelaperla.png`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/la_ultima_cena.json`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/la_ultima_cena.png`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/lefillsdelhomme.json`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/lefillsdelhomme.png`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/olas.json`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/olas.png`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/persistenciadelamemoria.json`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/persistenciadelamemoria.png`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/sunflowers.json`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/sunflowers.png`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/the_scream.json`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/the_scream.png`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/van_goh.json`
- `kubejs/data/creativeengineering/paintings/minecraft_style_paintings/van_goh.png`
- `kubejs/data/creativeengineering/paintings/neapolitan/cone.json`
- `kubejs/data/creativeengineering/paintings/neapolitan/cone.png`
- `kubejs/data/creativeengineering/paintings/neapolitan/dawn.json`
- `kubejs/data/creativeengineering/paintings/neapolitan/dawn.png`
- `kubejs/data/creativeengineering/paintings/neapolitan/scream.json`
- `kubejs/data/creativeengineering/paintings/neapolitan/scream.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1banksy_1.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1banksy_1.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_12.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_12.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_13.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_13.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_15.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_15.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_16.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_16.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_17.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_17.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_25.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_25.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_27.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_27.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_28.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_28.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_3.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_3.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_30.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_30.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_33.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_33.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_4.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_4.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_5.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1bek_5.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1vinci_1.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_1vinci_1.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_10.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_10.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_14.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_14.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_18.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_18.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_22.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_22.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_23.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_23.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_26.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_26.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_29.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_29.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_32.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_32.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_6.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2bek_6.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2garden_1.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_2garden_1.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_3salvador_2.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_1x_3salvador_2.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_1garden_2.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_1garden_2.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_1monet_1.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_1monet_1.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_1vinci_3.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_1vinci_3.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_2bek_1.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_2bek_1.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_2bek_19.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_2bek_19.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_2bek_2.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_2bek_2.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_2bek_20.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_2bek_20.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_2bek_21.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_2bek_21.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_2salvador_1.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_2salvador_1.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_3bek_7.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_3bek_7.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_3vici_2.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_3vici_2.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_4bek_34.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_2x_4bek_34.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_3x_2gogh_1.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_3x_2gogh_1.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_3x_3bek_31.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_3x_3bek_31.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_3x_3bek_9.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_3x_3bek_9.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_3x_3garden_3.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_3x_3garden_3.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_3x_3rothko_2.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_3x_3rothko_2.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_4x_2bek_24.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_4x_2bek_24.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_4x_2ryb_3.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_4x_2ryb_3.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_4x_3matejko_1.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_4x_3matejko_1.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_4x_4bek_11.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_4x_4bek_11.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_4x_4bek_8.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_4x_4bek_8.png`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_4x_4munch_1.json`
- `kubejs/data/creativeengineering/paintings/paintings_pack1/s_4x_4munch_1.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/abandon_all_hope.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/abandon_all_hope.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/abandoned.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/abandoned.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/abyss.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/abyss.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/amber.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/amber.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/amethyst.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/amethyst.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/amythest_mountains.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/amythest_mountains.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ancient_building.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ancient_building.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ancient_ruins.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ancient_ruins.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ancient_sculpture.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ancient_sculpture.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/angels.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/angels.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/apollyon.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/apollyon.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/apple_enjoyer.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/apple_enjoyer.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/arid_desert.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/arid_desert.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/aura.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/aura.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/banana_crab.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/banana_crab.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/bananas.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/bananas.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/bartending.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/bartending.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/beautiful_spot.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/beautiful_spot.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/beheaded.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/beheaded.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/birth.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/birth.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/blue_hue.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/blue_hue.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/broken.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/broken.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/builder.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/builder.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/calm.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/calm.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/calm_day.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/calm_day.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/calming.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/calming.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/canine.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/canine.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/caramel_milkyway.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/caramel_milkyway.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cascade.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cascade.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cast_away.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cast_away.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/castle.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/castle.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cavanna.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cavanna.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cellar.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cellar.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/clip.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/clip.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/collage.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/collage.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/collection.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/collection.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/colosseum.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/colosseum.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/columns.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/columns.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/composition.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/composition.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cotton_candy.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cotton_candy.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/courage.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/courage.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cove.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cove.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/creek.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/creek.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cropped.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cropped.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/curious_felines.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/curious_felines.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cursed_forest.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/cursed_forest.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dancing_bears.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dancing_bears.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/danger.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/danger.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/death_follows.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/death_follows.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/deaths_requiem.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/deaths_requiem.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/decay.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/decay.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/deity.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/deity.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/demons.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/demons.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dense_forest.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dense_forest.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dense_woods.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dense_woods.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/desert.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/desert.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/deserted.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/deserted.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/devil_incarnate.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/devil_incarnate.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/devouring_man.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/devouring_man.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/divine_clam.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/divine_clam.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/divine_touch.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/divine_touch.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/down_under.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/down_under.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dramatic_snow.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dramatic_snow.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dream_land.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dream_land.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dressed.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dressed.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/drowning.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/drowning.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dry_lands.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dry_lands.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dry_mountains.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dry_mountains.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dunes.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dunes.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dust_2.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dust_2.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dwarf.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dwarf.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dystopia.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/dystopia.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/empty_forest.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/empty_forest.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/endless_desert.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/endless_desert.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/endless_forest.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/endless_forest.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/entering_danger.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/entering_danger.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/eruption.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/eruption.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/euphoria.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/euphoria.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/explosive_sight.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/explosive_sight.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/extinction.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/extinction.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/extravagance.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/extravagance.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/fall.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/fall.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/fallen_angel.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/fallen_angel.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/false_hike.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/false_hike.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/familiar_island.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/familiar_island.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/family.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/family.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/famous_painting.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/famous_painting.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/fauna_basket.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/fauna_basket.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/field.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/field.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/field_landscape.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/field_landscape.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/fiery_sunset.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/fiery_sunset.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/fiji_water.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/fiji_water.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/flesh_cavern.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/flesh_cavern.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/flower_head.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/flower_head.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/flowers.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/flowers.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/flute.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/flute.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/flying_woman.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/flying_woman.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/forest.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/forest.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/forested_mountains.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/forested_mountains.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/foresty_hill.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/foresty_hill.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/foresty_hills.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/foresty_hills.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/foresty_plateau.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/foresty_plateau.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/freezing_horse.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/freezing_horse.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/friend.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/friend.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/fruit_man.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/fruit_man.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/funny_monkey.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/funny_monkey.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/gambling_canines.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/gambling_canines.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/gentleman.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/gentleman.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ghost_and_witches.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ghost_and_witches.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/gingerbread_home.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/gingerbread_home.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/glaciers.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/glaciers.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/golden_arches.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/golden_arches.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/grapes.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/grapes.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/graveyard.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/graveyard.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/great_waves.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/great_waves.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/green_dungeon.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/green_dungeon.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ground_control.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ground_control.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hallows_eve.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hallows_eve.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hard_headed.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hard_headed.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/haunted_mansion.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/haunted_mansion.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/have_you_seen_chef.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/have_you_seen_chef.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/heartbroken.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/heartbroken.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hell.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hell.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hells_fire.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hells_fire.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hells_pit.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hells_pit.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hells_tennents.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hells_tennents.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hole.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hole.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/horse.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/horse.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hunter_gatherer.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/hunter_gatherer.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ice_cape.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ice_cape.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/icy_peaks.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/icy_peaks.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/incoming_danger.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/incoming_danger.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/incoming_fog.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/incoming_fog.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/intestine_worms.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/intestine_worms.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/isle_of_demise.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/isle_of_demise.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ivory.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ivory.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/lady.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/lady.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/leafs.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/leafs.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/liminal.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/liminal.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/lions_might.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/lions_might.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/madness.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/madness.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/masks.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/masks.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/meat_man.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/meat_man.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/meeting_place.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/meeting_place.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/metropolitan.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/metropolitan.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/misfortune.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/misfortune.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/modern_artist.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/modern_artist.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/moors.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/moors.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mortice.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mortice.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mount_snow.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mount_snow.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mountain_top.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mountain_top.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mountains.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mountains.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mushrooms.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mushrooms.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/musician.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/musician.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mysterious_rocks.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mysterious_rocks.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mythology.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/mythology.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/nature.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/nature.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/oasis.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/oasis.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/observing.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/observing.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ocean_breeze.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ocean_breeze.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ocean_surface.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ocean_surface.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/old_bay.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/old_bay.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/old_structure.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/old_structure.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ominous_clouds.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ominous_clouds.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ominous_stones.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ominous_stones.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/orange_feline.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/orange_feline.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/oranges.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/oranges.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/out_of_place_painting.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/out_of_place_painting.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/outdoors.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/outdoors.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/painted_stars.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/painted_stars.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/painter.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/painter.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/pancakes.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/pancakes.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/passing_storm.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/passing_storm.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/peak.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/peak.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/plains.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/plains.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/planktons.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/planktons.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/plateau.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/plateau.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/portrait.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/portrait.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/princess.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/princess.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/produce.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/produce.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/puffer_fish.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/puffer_fish.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/pyramids.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/pyramids.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/reef.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/reef.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/remains.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/remains.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/river.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/river.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/rocky_desert.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/rocky_desert.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/rocky_storm.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/rocky_storm.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/royalty.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/royalty.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ruined.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ruined.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ruins.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/ruins.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sacred_angel_from_above.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sacred_angel_from_above.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sakura.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sakura.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sakura_mountain.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sakura_mountain.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sand_castle.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sand_castle.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/scarecrow.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/scarecrow.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/scattering.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/scattering.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/scholars_death.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/scholars_death.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sculpture.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sculpture.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sea_rocks.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sea_rocks.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sea_salt.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sea_salt.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/shepards.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/shepards.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/shiny_earing.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/shiny_earing.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sight.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sight.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/skeleton.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/skeleton.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/smile.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/smile.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/snoot.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/snoot.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/snowed_in.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/snowed_in.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/snowscape.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/snowscape.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/snowy_forest.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/snowy_forest.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/snowy_mountain.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/snowy_mountain.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/snowy_mountain_peak.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/snowy_mountain_peak.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sour_joke.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sour_joke.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/space.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/space.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/starved.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/starved.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/still_life.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/still_life.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/strange_room.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/strange_room.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/stripes.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/stripes.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/summit.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/summit.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sunset_valley.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sunset_valley.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sunsetting.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sunsetting.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sunsetting_alps.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/sunsetting_alps.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/supper_time.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/supper_time.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/taiga.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/taiga.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/thalassophobia.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/thalassophobia.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/the_fog.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/the_fog.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/three_heads_are_better_than_two.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/three_heads_are_better_than_two.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/tides.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/tides.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/timeline.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/timeline.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/tropics.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/tropics.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/twigs.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/twigs.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/twins.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/twins.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/underwater.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/underwater.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/unidentified_object.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/unidentified_object.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/uranium.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/uranium.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/vase.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/vase.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/volcano.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/volcano.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/war_face.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/war_face.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/war_horse.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/war_horse.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/warming.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/warming.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/warning.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/warning.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/waves.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/waves.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/west_spring.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/west_spring.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/western_forest.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/western_forest.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/wheat_field.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/wheat_field.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/winder_wonderland.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/winder_wonderland.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/windmill.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/windmill.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/winter_night.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/winter_night.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/woodlands.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/woodlands.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/wrangler.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/wrangler.png`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/zone.json`
- `kubejs/data/creativeengineering/paintings/rebirth_paintings/zone.png`
- `kubejs/data/creativeengineering/paintings/supplementaries/bombs.json`
- `kubejs/data/creativeengineering/paintings/supplementaries/bombs.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/afternoon.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/afternoon.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/allay.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/allay.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/american.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/american.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/ancient_days.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/ancient_days.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/arthemis.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/arthemis.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/ateneah.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/ateneah.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/automat.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/automat.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/axperty.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/axperty.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/balcony.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/balcony.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/bee.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/bee.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/benda.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/benda.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/cafe.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/cafe.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/clocks.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/clocks.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/cow.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/cow.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/creation.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/creation.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/desperate.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/desperate.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/drowned.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/drowned.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/earth_far_away.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/earth_far_away.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/earth_rise.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/earth_rise.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/enderman.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/enderman.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/false_mirror.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/false_mirror.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/federico.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/federico.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/french.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/french.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/frida.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/frida.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/garden.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/garden.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/ghast.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/ghast.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/giorgio.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/giorgio.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/karma.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/karma.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/lady.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/lady.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/lisa.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/lisa.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/lovers.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/lovers.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/meninas.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/meninas.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/milkmaid.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/milkmaid.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/morning.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/morning.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/narcissus.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/narcissus.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/night.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/night.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/not_reproduced.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/not_reproduced.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/piazza.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/piazza.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/pig.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/pig.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/pillars.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/pillars.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/rain.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/rain.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/renibond.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/renibond.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/rider.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/rider.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/ring.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/ring.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/school.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/school.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/scream.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/scream.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/self_portrait.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/self_portrait.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/sheep.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/sheep.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/skeleton.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/skeleton.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/slime.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/slime.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/snow_golem.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/snow_golem.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/son.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/son.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/spider.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/spider.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/squares.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/squares.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/starry_night.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/starry_night.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/steve.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/steve.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/stray.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/stray.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/swing.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/swing.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/takeamuke.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/takeamuke.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/villager.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/villager.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/wave.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/wave.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/wheat_field.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/wheat_field.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/wither_skeleton.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/wither_skeleton.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/zombie.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/zombie.png`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/zombie_pigman.json`
- `kubejs/data/creativeengineering/paintings/toomanypaintings/zombie_pigman.png`
- `kubejs/data/creativeengineering/paintings/upgrade_aquatic/sightless.json`
- `kubejs/data/creativeengineering/paintings/upgrade_aquatic/sightless.png`
- `kubejs/data/more_mooblooms/moobloom_spawns/creativeengineering.json`
- `kubejs/data/oceanic_delight/loot_tables/gameplay/fishing_net_on_kelp.json`
- `kubejs/data/oceanic_delight/loot_tables/gameplay/fishing_net_on_sea_grass.json`
- `kubejs/data/vintagedelight/moonlight/soft_fluids/pepper_jam.json`
- `kubejs/data/vintagedelight/moonlight/soft_fluids/relish.json`
- `kubejs/data/watchtower_building/advancements/watchtower_found.json`
- `kubejs/generation_scripts/food/can_servings.json`
- `kubejs/generation_scripts/food/can_types.json`
- `kubejs/generation_scripts/food/food_types.json`
- `kubejs/generation_scripts/food/mortar_catalog.json`
- `kubejs/generation_scripts/food/placeable.json`
- `kubejs/server_scripts/_lib/dump_all.js`
- `kubejs/server_scripts/_lib/dump_bee_nests.js`
- `kubejs/server_scripts/_lib/dump_biome.js`
- `kubejs/server_scripts/_lib/dump_climate.js`
- `kubejs/server_scripts/_lib/dump_compost.js`
- `kubejs/server_scripts/_lib/dump_crafting_audit.js`
- `kubejs/server_scripts/_lib/dump_crop_growth.js`
- `kubejs/server_scripts/_lib/dump_flower_pots.js`
- `kubejs/server_scripts/_lib/dump_fluid.js`
- `kubejs/server_scripts/_lib/dump_food.js`
- `kubejs/server_scripts/_lib/dump_gear.js`
- `kubejs/server_scripts/_lib/dump_items.js`
- `kubejs/server_scripts/_lib/dump_names.js`
- `kubejs/server_scripts/_lib/dump_paintings.js`
- `kubejs/server_scripts/_lib/dump_physics.js`
- `kubejs/server_scripts/_lib/dump_placeable.js`
- `kubejs/server_scripts/_lib/dump_potions.js`
- `kubejs/server_scripts/_lib/dump_recipes.js`
- `kubejs/server_scripts/_lib/dump_spawns.js`
- `kubejs/server_scripts/_lib/dump_stacks.js`
- `kubejs/server_scripts/_lib/dump_structuregen.js`
- `kubejs/server_scripts/_lib/dump_tags.js`
- `kubejs/server_scripts/_lib/flower_world.js`
- `kubejs/server_scripts/_lib/loot_dump.js`
- `kubejs/server_scripts/_lib/metal_test_recipes.js`
- `kubejs/server_scripts/_lib/recipe_scan.js`
- `kubejs/server_scripts/_lib/sequence_assembly_processes.js`
- `kubejs/server_scripts/_lib/structure_dump.js`
- `kubejs/server_scripts/_lib/villager_trades_dump.js`
- `kubejs/server_scripts/_lib/wood_test_recipes.js`
- `kubejs/server_scripts/cooking/alcohol.js`
- `kubejs/server_scripts/economy/coin.js`
- `kubejs/server_scripts/engineering/potion_bottling.js`
- `kubejs/server_scripts/engineering/potion_buckets.js`
- `kubejs/server_scripts/engineering/sample_syringe.js`
- `kubejs/server_scripts/equipment/tipped_arrows.js`
- `kubejs/server_scripts/loot/00_lib.js`
- `kubejs/server_scripts/loot/05_tuning.js`
- `kubejs/server_scripts/loot/06_dead_maps.js`
- `kubejs/server_scripts/loot/07_rules.js`
- `kubejs/server_scripts/loot/08_leaf_apples.js`
- `kubejs/server_scripts/loot/10_removals.js`
- `kubejs/server_scripts/loot/20_frequency.js`
- `kubejs/server_scripts/loot/30_redistribute.js`
- `kubejs/server_scripts/loot/40_targeted.js`
- `kubejs/server_scripts/loot/95_tag_capture.js`
- `kubejs/server_scripts/loot/99_debug.js`
- `kubejs/server_scripts/loot/loot_config.json`
- `kubejs/server_scripts/loot/loot_index.json`
- `kubejs/server_scripts/magic/armor_effects.js`
- `kubejs/server_scripts/magic/lava_vision.js`
- `kubejs/server_scripts/magic/tool_effects.js`
- `kubejs/server_scripts/other/dead_recipe_removal.js`
- `kubejs/server_scripts/other/feature_ports.js`
- `kubejs/server_scripts/other/flowers.js`
- `kubejs/server_scripts/other/harvest.js`
- `kubejs/server_scripts/other/jeed_providers.js`
- `kubejs/server_scripts/other/misc_mods.js`
- `kubejs/server_scripts/other/removed_mobs.js`
- `kubejs/server_scripts/other/starter_kit.js`
- `kubejs/server_scripts/tags/entitytags.js`
- `kubejs/server_scripts/tags/item_physics_tags.js`
- `kubejs/server_scripts/tags/loottags.js`
- `kubejs/server_scripts/worldgen/_biome_rules.js`
- `kubejs/server_scripts/worldgen/bee_nests.js`
- `kubejs/server_scripts/worldgen/biome_overrides.js`
- `kubejs/server_scripts/worldgen/earth_fill.js`
- `kubejs/server_scripts/worldgen/ground_match.js`
- `kubejs/server_scripts/worldgen/mob_spawns.js`
- `kubejs/server_scripts/worldgen/mushroom_spawns.js`
- `kubejs/server_scripts/worldgen/structure_overrides.js`
- `kubejs/server_scripts/worldgen/terrain_adaptation.js`
- `kubejs/server_scripts/worldgen/water_fill.js`
- `kubejs/server_scripts/worldgen/wild_flowers.js`
- `kubejs/startup_scripts/cooking/alcohol_drinks.js`
- `kubejs/startup_scripts/cooking/food_values.js`
- `kubejs/startup_scripts/cooking/potions.js`
- `kubejs/startup_scripts/func/armor_effects.js`
- `kubejs/startup_scripts/func/item_physics.js`
- `kubejs/startup_scripts/func/potion_area.js`
- `kubejs/startup_scripts/func/sample_syringe.js`
- `kubejs/startup_scripts/func/tool_effects.js`
- `kubejs/startup_scripts/items/potion_buckets.js`
- `kubejs/startup_scripts/items/sample_syringe.js`
- `kubejs/startup_scripts/magic/magic_resistance.js`
- `mods/CannedGoods-1.19.2-3.jar`
- `mods/NethersDelight-1.19-3.1.jar`
- `mods/babyMobs-1.0.0.jar`
- `mods/backportedDisplay-1.7.0-ce-19.2-01.jar`
- `mods/backportedFungi-1.3-ce-19.2-01.jar`
- `mods/backportedMiners-1.4.5-ce-19.2-01.jar`
- `mods/backportedVeggies-1.9.2-ce-19.2-03.jar`
- `mods/backportedVintage-0.1.6-ce-19.2-09.jar`
- `mods/create_salt 1.19.2-1.1.0.jar`
- `mods/creativeLabels-1.0.0.jar`
- `mods/creative_brewing-1.0.0.jar`
- `mods/creative_delight-1.0.0.jar`
- `mods/creativeengineering-1.1.04.jar`
- `mods/goldenfood-1.19.2-2.0.0.jar`
- `mods/incubationAdditions-1.1.0.jar`
- `mods/moreMooblooms-1.1.0.jar`
- `mods/salt-1.19.2-1.2.4.1.jar`

</details>

<!-- deploy:1.1.06 -->
## 1.1.06 - 2026-10-31 17:30

- Minecraft 1.19.2, Forge 43.3.9
- Commit: ffa47cf + 67 uncommitted file(s)
- Since: 1.1.05
- Deployed: client 2026-10-31 17:58
- Contents: 371 server+client mods, 43 client-only mods, 29 resource pack files, 16 shader pack files
- Payload: install, config functional: 3798 files, 547.9 MB (mods 371, client_mods 43, kubejs 2955, config 355, defaultconfigs 8, resourcepacks 29, shaderpacks 16, vinery_upstream 2, miners_upstream 1, rustic_upstream 1, farmers_upstream 1, server 8, world_serverconfig 8)
- Notes: 1.1.06: WTHIT silk touch line, powdered sugar texture, raspberries, copper watering can, Creative Brewing bundle (full install payload, forced modlist refresh)
- Built with warnings:
  - mods/creativeengineering-1.1.04.jar differs from development/patcherMod/build/libs/creativeengineering-1.1.04.jar (built but not installed? ./gradlew :patcherMod:installToMods)
  - development/patcherMod/src has changes newer than mods/creativeengineering-1.1.04.jar (rebuild + install the jar?)
  - development/creativeDelight/src has changes newer than mods/creative_delight-1.0.0.jar (rebuild + install the jar?)
  - development/creativeBrewing/src has changes newer than mods/creative_brewing-1.0.0.jar (rebuild + install the jar?)
  - pack/manifest.json is out of date with mods/: run tools/gen_pack_manifest.py and commit pack/
  - 67 uncommitted change(s) in shipped folders (commit ffa47cf + working tree)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 21: bullet is 484 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 30: bullet is 306 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 33: bullet is 404 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 63: bullet is 425 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 76: bullet is 437 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 95: bullet is 358 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 110: bullet is 593 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 116: bullet is 453 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 124: bullet is 386 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 132: bullet is 427 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 139: bullet is 360 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 146: bullet is 497 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 198: bullet is 458 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 201: bullet is 331 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 203: bullet is 484 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 206: bullet is 412 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 214: bullet is 362 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 230: bullet is 316 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 273: bullet is 726 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 291: bullet is 483 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 304: bullet is 325 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 305: bullet is 491 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 349: bullet is 320 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 384: bullet is 447 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.03.md: line 49: bullet is 437 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.03.md: line 58: bullet is 317 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.03.md: line 64: bullet is 542 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.03.md: line 264: bullet is 614 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.04.md: line 66: bullet is 394 characters (over 300: split it or use a sub-bullet)

### Changes

Mods added (1):

- creative_brewing `creative_brewing-1.0.0.jar` (both)

Mods updated (2):

- creative_delight: `creative_delight-1.0.0.jar` -> `creative_delight-1.0.0.jar`
- creativeengineering: `creativeengineering-1.1.04.jar` -> `creativeengineering-1.1.04.jar`

Mods removed (2):

- brewinandchewin `backportedBrewin-4.5.0-ce-19.2-04.jar` (was both)
- vinery `backportedVinery-1.5.5-ce-19.2-06.jar` (was both)

<details><summary>kubejs/: 78 added, 20 changed, 2 removed</summary>

*added (78)*

- `assets/beautify/textures/blocks/hanging_pot.png`
- `assets/beautify/textures/blocks/pots/` (50 files)
- `assets/creative_delight/textures/block/treated_stick.png`
- `assets/creative_delight/textures/block/treated_stick_cross.png`
- `assets/creativeengineering/changelog/` (9 files)
- `assets/vintagedelight/blockstates/oat_crop.json`
- `assets/vintagedelight/models/block/oat_stage7.json`
- `assets/vintagedelight/models/block/oat_stage7a.json`
- `assets/vintagedelight/models/block/oat_stage7b.json`
- `assets/vintagedelight/models/block/tall_oat_crop.json`
- `assets/vintagedelight/textures/block/` (10 files)
- `server_scripts/_lib/flower_world.js`

*changed (20)*

- `assets/creativeengineering/changelog/1.1.01.md`
- `assets/creativeengineering/changelog/1.1.02.md`
- `assets/creativeengineering/changelog/1.1.03.md`
- `assets/creativeengineering/changelog/1.1.04.md`
- `client_scripts/namechanges.js`
- `client_scripts/tooltips.js`
- `data/skyvillages/structures/letsdo_brewery/sky_village_letsdo_brewery_0.nbt`
- `data/skyvillages/structures/letsdo_brewery/sky_village_letsdo_brewery_1.nbt`
- `generation_scripts/food/food_types.json`
- `generation_scripts/worldgen/crop_seasons.json`
- `generation_scripts/wthit/silk_touch_blocks.json`
- `server_scripts/cooking/cooking.js`
- `server_scripts/other/flowers.js`
- `server_scripts/tags/blocktags.js`
- `server_scripts/tags/cookingtags.js`
- `server_scripts/tags/misctags.js`
- `server_scripts/tags/wthittags.js`
- `startup_scripts/_lib/block_dict.js`
- `startup_scripts/_lib/item_dict.js`
- `startup_scripts/_lib/removed_items.js`

*removed (2)*

- `assets/cookingforblockheads/models/block/fridge_large_upper.json`
- `server_scripts/equipment/watering_can.js`

</details>

config/: 2 added, 5 changed, 1 removed:

*added (2)*

- `blockheads_additions-common.toml`
- `creative_brewing-common.toml`

*changed (5)*

- `creative_delight-common.toml`
- `creativeengineering-common.toml`
- `rare-ice.properties`
- `jei/ingredient-list-mod-sort-order.ini`
- `worldedit/worldedit.properties`

*removed (1)*

- `jrftl-common.toml`

### Removals

Delete on the server (5, also in removals_server.txt):

- `config/jrftl-common.toml`
- `kubejs/assets/cookingforblockheads/models/block/fridge_large_upper.json`
- `kubejs/server_scripts/equipment/watering_can.js`
- `mods/backportedBrewin-4.5.0-ce-19.2-04.jar`
- `mods/backportedVinery-1.5.5-ce-19.2-06.jar`

Delete on the client (5, also in removals_client.txt):

- `config/jrftl-common.toml`
- `kubejs/assets/cookingforblockheads/models/block/fridge_large_upper.json`
- `kubejs/server_scripts/equipment/watering_can.js`
- `mods/backportedBrewin-4.5.0-ce-19.2-04.jar`
- `mods/backportedVinery-1.5.5-ce-19.2-06.jar`

<!-- deploy:1.1.05 -->
## 1.1.05 - 2026-10-31 12:42

- Minecraft 1.19.2, Forge 43.3.9
- Commit: 463d234 + 137 uncommitted file(s)
- Since: 1.1.04
- Deployed: client 2026-10-31 12:51; server, client 2026-10-31 12:52
- Contents: 372 server+client mods, 43 client-only mods, 29 resource pack files, 16 shader pack files
- Payload: update from 1.1.04, config functional: 108 files, 18.8 MB (mods 10, kubejs 78, config 12, world_serverconfig 8)
- Notes: Pack as it exists 2026-10-31: in-tree jars current, structure data regenerated, 3 new mods (Botany Pots, Cozy's Improved Cats, Room for Two)
- Built with warnings:
  - 137 uncommitted change(s) in shipped folders (commit 463d234 + working tree)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 8: bullet is 484 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 14: bullet is 306 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 39: bullet is 404 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 59: bullet is 425 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 84: bullet is 437 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 105: bullet is 358 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 118: bullet is 497 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 132: bullet is 593 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 142: bullet is 453 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 147: bullet is 491 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 155: bullet is 386 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 173: bullet is 427 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 207: bullet is 325 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 221: bullet is 360 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 240: bullet is 458 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 246: bullet is 331 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 249: bullet is 484 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 254: bullet is 412 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 266: bullet is 316 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 272: bullet is 320 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 367: bullet is 362 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 394: bullet is 447 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 408: bullet is 726 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 425: bullet is 483 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.03.md: line 23: bullet is 437 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.03.md: line 159: bullet is 614 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.03.md: line 219: bullet is 317 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.03.md: line 287: bullet is 542 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.04.md: line 40: bullet is 394 characters (over 300: split it or use a sub-bullet)

### Changes

Mods added (3):

- Botany Pots 9.0.44 `BotanyPots-Forge-1.19.2-9.0.44.jar` (both)
- Cozy's Improved Cats 2.1.0-Forge-1.19.2 `cozys-improved-cats-2.1.0-forge-1.19.2.jar` (both)
- Room For Two 0.2.0 `roomfortwo-forge-1.19.2-0.2.0.jar` (both)

Mods updated (7):

- brewinandchewin: `backportedBrewin-4.5.0-ce-19.2-03.jar` -> `backportedBrewin-4.5.0-ce-19.2-04.jar`
- creative_delight: `creative_delight-1.0.0.jar` -> `creative_delight-1.0.0.jar`
- creativeengineering: `creativeengineering-1.1.04.jar` -> `creativeengineering-1.1.04.jar`
- storagedelight: `repackedStorage-25.12.09-1.19-forge-ce-19.2-01.jar` -> `repackedStorage-25.12.09-1.19-forge-ce-19.2-01.jar`
- veggiesdelight: `backportedVeggies-1.9.2-ce-19.2-03.jar` -> `backportedVeggies-1.9.2-ce-19.2-03.jar`
- vinery: `backportedVinery-1.5.5-ce-19.2-05.jar` -> `backportedVinery-1.5.5-ce-19.2-06.jar`
- vintagedelight: `backportedVintage-0.1.6-ce-19.2-08.jar` -> `backportedVintage-0.1.6-ce-19.2-09.jar`

Mods removed (1):

- Just Another Rotten Flesh to Leather Mod 1.4.3 `JRFTL [1.19.1]-1.4.3.jar` (was both)

<details><summary>kubejs/: 43 added, 35 changed, 0 removed</summary>

*added (43)*

- `assets/brewinandchewin/textures/item/kimchi.png`
- `assets/creativeengineering/changelog/1.1.05.md`
- `assets/felsic_gear/textures/blocks/felsic_block.png`
- `assets/jrftl/textures/item/prepared_flesh.png`
- `assets/myrtrees/blockstates/filled_rubberwood_log.json`
- `assets/myrtrees/blockstates/rubberwood_log.json`
- `assets/rusticdelight/textures/item/cherry_blossom_pancake.png`
- `assets/rusticdelight/textures/item/chocolate_pancake.png`
- `assets/rusticdelight/textures/item/coffee_pancake.png`
- `assets/rusticdelight/textures/item/honey_pancake.png`
- `assets/rusticdelight/textures/item/pumpkin_pancake.png`
- `assets/rusticdelight/textures/item/vegetable_pancake.png`
- `data/creativeengineering/loot_tables/misc/monster_box_reward.json`
- `data/creativeengineering/recipes/sawmill/recycle_wooden_door.json`
- `data/creativeengineering/recipes/sawmill/recycle_wooden_slab.json`
- `data/creativeengineering/recipes/sawmill/recycle_wooden_stairs.json`
- `data/creativeengineering/worldgen/structure/sky_island.json`
- `data/creativeengineering/worldgen/template_pool/sky_island.json`
- `data/fireflybushport/forge/biome_modifier/firefly_bush_biome_modifier.json`
- `data/fruitsdelight/forge/biome_modifier/apple.json`
- `data/skyvillages/structures/farmersdelight/sky_village_farmersdelight_farm_0.nbt`
- `data/skyvillages/structures/farmersdelight/sky_village_farmersdelight_farm_1.nbt`
- `data/skyvillages/structures/farmersdelight/sky_village_farmersdelight_farm_2.nbt`
- `data/skyvillages/structures/letsdo_brewery/` (11 files)
- `data/skyvillages/structures/letsdo_vinery/sky_village_letsdo_vinery_0.nbt`
- `data/skyvillages/structures/letsdo_vinery/sky_village_letsdo_vinery_1.nbt`
- `data/skyvillages/structures/letsdo_vinery/sky_village_letsdo_vinery_2.nbt`
- `generation_scripts/worldgen/crop_seasons.json`
- `generation_scripts/worldgen/spawn_boxes.json`
- `generation_scripts/worldgen/structure_test_overrides.json`
- `server_scripts/equipment/watering_can.js`
- `server_scripts/other/removed_mobs.js`
- `server_scripts/tags/cropseasontags.js`

*changed (35)*

- `assets/creativeengineering/lang/en_us.json`
- `client_scripts/namechanges.js`
- `client_scripts/tooltips.js`
- `data/creativeengineering/paintings/rebirth_paintings/fall.json`
- `data/skyvillages/worldgen/template_pool/skyvillage_deco.json`
- `data/skyvillages/worldgen/template_pool/skyvillage_houses.json`
- `generation_scripts/worldgen/biome_config.json`
- `generation_scripts/worldgen/biome_layout_cache.json.gz`
- `generation_scripts/worldgen/meta_structures.json`
- `generation_scripts/worldgen/nether_block_swaps.json`
- `generation_scripts/worldgen/pool_config.json`
- `generation_scripts/worldgen/structure_config.json`
- `generation_scripts/worldgen/structure_groups.json`
- `generation_scripts/worldgen/structure_tags.json`
- `server_scripts/_lib/dump_crop_growth.js`
- `server_scripts/engineering/mob_resources.js`
- `server_scripts/engineering/redstone.js`
- `server_scripts/magic/armor_effects.js`
- `server_scripts/other/jeed_providers.js`
- `server_scripts/tags/blocktags.js`
- `server_scripts/wood/removed_woods.js`
- `server_scripts/worldgen/earth_fill.js`
- `server_scripts/worldgen/structure_overrides.js`
- `server_scripts/worldgen/terrain_adaptation.js`
- `startup_scripts/_lib/block_dict.js`
- `startup_scripts/_lib/effect_dict.js`
- `startup_scripts/_lib/item_dict.js`
- `startup_scripts/_lib/removed_items.js`
- `startup_scripts/_lib/removed_woods.js`
- `startup_scripts/changes/block_properties.js`
- `startup_scripts/cooking/food_values.js`
- `startup_scripts/cooking/potions.js`
- `startup_scripts/func/armor_effects.js`
- `startup_scripts/func/tune_tools.js`
- `startup_scripts/items/misc_items.js`

</details>

config/: 1 added, 11 changed, 0 removed, 1 no longer shipped:

*added (1)*

- `cozys_improved_cats-common.toml`

*changed (11)*

- `betterdungeons-forge-1_19.toml`
- `creativeengineering-common.toml`
- `neapolitan-common.toml`
- `nock_enough_arrows-common.toml`
- `quark-common.toml`
- `rare-ice.properties`
- `vinery-common.toml`
- `jei/ingredient-list-mod-sort-order.ini`
- `jei/recipe-category-sort-order.ini`
- `sereneseasons/fertility.toml`
- `worldedit/worldedit.properties`

*no longer shipped (player settings, left in place) (1)*

- `DistantHorizons.toml`

### Removals (from 1.1.04)

Delete on the server (4, also in removals_server.txt):

- `mods/JRFTL [1.19.1]-1.4.3.jar`
- `mods/backportedBrewin-4.5.0-ce-19.2-03.jar`
- `mods/backportedVinery-1.5.5-ce-19.2-05.jar`
- `mods/backportedVintage-0.1.6-ce-19.2-08.jar`

Delete on the client (4, also in removals_client.txt):

- `mods/JRFTL [1.19.1]-1.4.3.jar`
- `mods/backportedBrewin-4.5.0-ce-19.2-03.jar`
- `mods/backportedVinery-1.5.5-ce-19.2-05.jar`
- `mods/backportedVintage-0.1.6-ce-19.2-08.jar`

<!-- deploy:1.1.04 -->
## 1.1.04 - 2026-10-30 00:49

- Minecraft 1.19.2, Forge 43.3.9
- Commit: 463d234 + 72 uncommitted file(s)
- Since: 1.1.03
- Deployed: client 2026-10-29 17:16; server 2026-10-31 12:42
- Contents: 370 server+client mods, 43 client-only mods, 29 resource pack files, 16 shader pack files
- Payload: update from 1.1.03, config functional: 410 files, 16.2 MB (mods 12, kubejs 379, config 10, defaultconfigs 1, world_serverconfig 8)
- Notes: 1.1.04 as an update from 1.1.03 (server); re-staged from the client instance state actually deployed
- Built with warnings:
  - mods/creativeengineering-1.1.04.jar differs from development/patcherMod/build/libs/creativeengineering-1.1.04.jar (built but not installed? ./gradlew :patcherMod:installToMods)
  - development/patcherMod/src has changes newer than mods/creativeengineering-1.1.04.jar (rebuild + install the jar?)
  - development/backportedVintage/src has changes newer than mods/backportedVintage-0.1.6-ce-19.2-08.jar (rebuild + install the jar?)
  - mods/creative_delight-1.0.0.jar differs from development/creativeDelight/build/libs/creative_delight-1.0.0.jar (built but not installed? ./gradlew :creativeDelight:installToMods)
  - development/creativeDelight/src has changes newer than mods/creative_delight-1.0.0.jar (rebuild + install the jar?)
  - pack/manifest.json is out of date with mods/: run tools/gen_pack_manifest.py and commit pack/
  - 72 uncommitted change(s) in shipped folders (commit 463d234 + working tree)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 8: bullet is 484 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 14: bullet is 306 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 39: bullet is 404 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 59: bullet is 425 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 84: bullet is 437 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 105: bullet is 358 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 118: bullet is 497 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 132: bullet is 593 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 142: bullet is 453 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 147: bullet is 491 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 155: bullet is 386 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 173: bullet is 427 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 207: bullet is 325 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 221: bullet is 360 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 240: bullet is 458 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 246: bullet is 331 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 249: bullet is 484 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 254: bullet is 412 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 266: bullet is 316 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 272: bullet is 320 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 367: bullet is 362 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 394: bullet is 447 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 408: bullet is 726 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 425: bullet is 483 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.03.md: line 23: bullet is 437 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.03.md: line 159: bullet is 614 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.03.md: line 219: bullet is 317 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.03.md: line 287: bullet is 542 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.04.md: line 40: bullet is 394 characters (over 300: split it or use a sub-bullet)
  - FORCED past: kubejs/assets/creativeengineering/changelog/1.1.04.md already exists: 1.1.04 is staged from unreleased.md, not from a version file
  - FORCED past: 1.1.04 is already deployed (DEPLOYED.json): rebuilding it would change the snapshot the machines are checked against. Build a new version (omit --version to bump the patch).

### Changes

Mods added (1):

- ModernFix 5.18.1+mc1.19.2 `modernfix-forge-5.18.1+mc1.19.2.jar` (both)

Mods updated (10):

- brewinandchewin: `backportedBrewin-4.5.0-ce-19.2-03.jar` -> `backportedBrewin-4.5.0-ce-19.2-03.jar`
- creative_delight: `creative_delight-1.0.0.jar` -> `creative_delight-1.0.0.jar`
- creative_labels: `creativeLabels-1.0.0.jar` -> `creativeLabels-1.0.0.jar`
- creativeengineering: `creativeengineering-1.1.03.jar` -> `creativeengineering-1.1.04.jar`
- displaydelight: `backportedDisplay-1.7.0-ce-19.2-01.jar` -> `backportedDisplay-1.7.0-ce-19.2-01.jar`
- incubation_additions: `incubationAdditions-1.1.0.jar` -> `incubationAdditions-1.1.0.jar`
- miners_delight: `backportedMiners-1.4.5-ce-19.2-01.jar` -> `backportedMiners-1.4.5-ce-19.2-01.jar`
- more_mooblooms: `moreMooblooms-1.1.0.jar` -> `moreMooblooms-1.1.0.jar`
- vinery: `backportedVinery-1.5.5-ce-19.2-04.jar` -> `backportedVinery-1.5.5-ce-19.2-05.jar`
- vintagedelight: `backportedVintage-0.1.6-ce-19.2-07.jar` -> `backportedVintage-0.1.6-ce-19.2-08.jar`

Mods removed (1):

- ConnectedTexturesMod CTM - 1.19.2-1.1.6+8 `CTM-1.19.2-1.1.6+8.jar` (was client)

Mods whose side changed (1):

- Pretty Rain `Pretty Rain-1.19.2-Forge-1.1.1.jar`: client -> both

<details><summary>kubejs/: 292 added, 87 changed, 17 removed</summary>

*added (292)*

- `assets/cherry_pie.png`
- `assets/outline.png`
- `assets/creativeengineering/blockstates/weathered_cardboard_box.json`
- `assets/creativeengineering/brewinandchewin/coaster/` (206 files)
- `assets/creativeengineering/changelog/1.1.04.md`
- `assets/creativeengineering/models/block/weathered_cardboard_box.json`
- `assets/creativeengineering/models/item/weathered_cardboard_box.json`
- `assets/creativeengineering/textures/block/weathered_cardboard_box.png`
- `assets/salt/textures/block/` (16 files)
- `assets/salt/textures/item/raw_rock_salt.png`
- `assets/salt/textures/item/salt.png`
- `assets/salt/textures/item/salted_overlay.png`
- `assets/solapplepie/models/item/golden_lunchbox.json`
- `assets/solapplepie/models/item/lunchbag.json`
- `assets/solapplepie/models/item/lunchbox.json`
- `assets/solapplepie/models/item/netherite_lunchbox.json`
- `assets/solapplepie/models/item/lunchbox_look/copper.json`
- `assets/solapplepie/models/item/lunchbox_look/copper_dyed.json`
- `assets/solapplepie/models/item/lunchbox_look/iron.json`
- `assets/solapplepie/models/item/lunchbox_look/iron_dyed.json`
- `assets/solapplepie/models/item/lunchbox_look/lunchbag.json`
- `assets/solapplepie/models/item/lunchbox_look/lunchbag_dyed.json`
- `assets/solapplepie/models/item/lunchbox_look/netherite.json`
- `assets/solapplepie/models/item/lunchbox_look/netherite_dyed.json`
- `assets/solapplepie/textures/items/copper_lunchbox.png`
- `assets/solapplepie/textures/items/iron_lunchbox.png`
- `assets/solapplepie/textures/items/iron_lunchbox_outline.png`
- `assets/solapplepie/textures/items/netherite_lunchbox.png`
- `assets/solapplepie/textures/items/netherite_lunchbox_outline.png`
- `assets/solapplepie/textures/items/lunchbox_dye/copper_base.png`
- `assets/solapplepie/textures/items/lunchbox_dye/copper_overlay.png`
- `assets/solapplepie/textures/items/lunchbox_dye/iron_base.png`
- `assets/solapplepie/textures/items/lunchbox_dye/iron_overlay.png`
- `assets/solapplepie/textures/items/lunchbox_dye/lunchbag_base.png`
- `assets/solapplepie/textures/items/lunchbox_dye/lunchbag_overlay.png`
- `assets/solapplepie/textures/items/lunchbox_dye/netherite_base.png`
- `assets/solapplepie/textures/items/lunchbox_dye/netherite_overlay.png`
- `assets/vintagedelight/textures/block/salt.png`
- `assets/vintagedelight/textures/item/cucumber_noodles.png`
- `assets/wares/textures/block/cardboard_box.png`
- `assets/wares/textures/block/package_side.png`
- `assets/wares/textures/block/package_top_bottom.png`
- `assets/wares/textures/item/cardboard_box.png`
- `assets/wares/textures/item/package.png`
- `data/creativeengineering/curios/slots/feet.json`
- `data/immersive_weathering/block_growths/` (11 files)
- `data/salt/loot_tables/cauldron_evaporation/salt_level_1.json`
- `data/salt/loot_tables/cauldron_evaporation/salt_level_2.json`
- `data/tectonic/worldgen/density_function/overworld/legacy/cliffs.json`
- `data/vintagedelight/moonlight/soft_fluids/pepper_jam.json`
- `data/vintagedelight/moonlight/soft_fluids/relish.json`
- `generation_scripts/food/comfort_nourishment.json`
- `generation_scripts/worldgen/biome_layout_cache.json.gz`
- `generation_scripts/wthit/silk_touch_blocks.json`
- `server_scripts/_lib/dump_flower_pots.js`
- `server_scripts/_lib/dump_physics.js`
- `server_scripts/engineering/dreams_desires.js`
- `server_scripts/equipment/stepstool.js`
- `server_scripts/tags/wthittags.js`
- `server_scripts/wood/compost.js`
- `server_scripts/wood/smoked_wood.js`
- `startup_scripts/items/stepstools.js`

*changed (87)*

- `assets/cookingforblockheads/models/block/fridge_large_upper.json`
- `assets/creativeengineering/jei_world/budding/generated.json`
- `assets/creativeengineering/jei_world/concrete_hardening/manual.json`
- `assets/creativeengineering/jei_world/grass_drops/generated.json`
- `assets/creativeengineering/jei_world/jar_interaction/generated.json`
- `assets/creativeengineering/jei_world/jar_storage/generated.json`
- `assets/creativeengineering/jei_world/knife_drops/generated.json`
- `assets/creativeengineering/jei_world/salt/manual.json`
- `assets/creativeengineering/lang/en_us.json`
- `assets/kubejs/lang/en_us.json`
- `client_scripts/namechanges.js`
- `client_scripts/tooltips.js`
- `data/creativeengineering/curios/entities/player_hands_face.json`
- `data/creativeengineering/paintings/rebirth_paintings/fall.json`
- `data/salt/loot_tables/cauldron_evaporation/salt_full.json`
- `data/vintagedelight/worldgen/configured_feature/patch_salt.json`
- `generation_scripts/food/can_types.json`
- `generation_scripts/food/food_families.json`
- `generation_scripts/food/food_types.json`
- `generation_scripts/food/placeable.json`
- `generation_scripts/stacks/stack_sizes.json`
- `generation_scripts/worldgen/climate/minecraft__overworld.json.gz`
- `server_scripts/_lib/dump_all.js`
- `server_scripts/_lib/dump_bee_nests.js`
- `server_scripts/_lib/dump_placeable.js`
- `server_scripts/_lib/dump_spawns.js`
- `server_scripts/_lib/dump_structuregen.js`
- `server_scripts/_lib/metal_test_recipes.js`
- `server_scripts/_lib/recipe_scan.js`
- `server_scripts/cooking/cooking.js`
- `server_scripts/economy/coin.js`
- `server_scripts/engineering/` (10 files)
- `server_scripts/equipment/archery.js`
- `server_scripts/equipment/dragon_autorepair.js`
- `server_scripts/equipment/shield.js`
- `server_scripts/equipment/tipped_arrows.js`
- `server_scripts/magic/armor_effects.js`
- `server_scripts/magic/storage.js`
- `server_scripts/other/harvest.js`
- `server_scripts/other/item_merges.js`
- `server_scripts/other/jeed_providers.js`
- `server_scripts/other/misc_mods.js`
- `server_scripts/other/starter_kit.js`
- `server_scripts/tags/` (9 files)
- `server_scripts/wood/ash.js`
- `server_scripts/wood/bark.js`
- `server_scripts/wood/sawdust.js`
- `server_scripts/worldgen/bee_nests.js`
- `server_scripts/worldgen/biome_overrides.js`
- `server_scripts/worldgen/mob_spawns.js`
- `server_scripts/worldgen/mushroom_spawns.js`
- `server_scripts/worldgen/structure_overrides.js`
- `server_scripts/worldgen/wild_flowers.js`
- `startup_scripts/_lib/block_dict.js`
- `startup_scripts/_lib/fluid_dict.js`
- `startup_scripts/_lib/food_dict.js`
- `startup_scripts/_lib/item_dict.js`
- `startup_scripts/_lib/item_merges.js`
- `startup_scripts/_lib/removed_items.js`
- `startup_scripts/_lib/removed_woods.js`
- `startup_scripts/changes/transition_items.js`
- `startup_scripts/cooking/potions.js`
- `startup_scripts/func/jei_order.js`
- `startup_scripts/func/sample_syringe.js`
- `startup_scripts/func/tune_tools.js`
- `startup_scripts/items/decor_blocks.js`
- `startup_scripts/items/misc_items.js`
- `startup_scripts/items/sample_syringe.js`
- `startup_scripts/jei/order.js`
- `startup_scripts/magic/magic_resistance.js`

*removed (17)*

- `assets/creativeengineering/textures/block/fridge_top_fill.png`
- `client_scripts/seasoning_lang.js`
- `data/creativeengineering/recipes/blueprint/` (12 files)
- `server_scripts/loot/09_crop_drops.js`
- `server_scripts/tags/placeabletags.js`
- `startup_scripts/items/cultures.js`

</details>

config/: 3 added, 7 changed, 0 removed:

*added (3)*

- `DistantHorizons.toml`
- `modernfix-common.toml`
- `modernfix-mixins.properties`

*changed (7)*

- `armor_trims.toml`
- `creativeengineering-common.toml`
- `everycomp-wood_types.toml`
- `rare-ice.properties`
- `salt-common.toml`
- `vinery-common.toml`
- `worldedit/worldedit.properties`

defaultconfigs/: 0 added, 1 changed, 0 removed:

*changed (1)*

- `solapplepie-server.toml`

### Removals (from 1.1.03)

Delete on the server (20, also in removals_server.txt):

- `kubejs/assets/creativeengineering/textures/block/fridge_top_fill.png`
- `kubejs/client_scripts/seasoning_lang.js`
- `kubejs/data/creativeengineering/recipes/blueprint/precision_sawblade_button.json`
- `kubejs/data/creativeengineering/recipes/blueprint/precision_sawblade_door.json`
- `kubejs/data/creativeengineering/recipes/blueprint/precision_sawblade_fence.json`
- `kubejs/data/creativeengineering/recipes/blueprint/precision_sawblade_fence_gate.json`
- `kubejs/data/creativeengineering/recipes/blueprint/precision_sawblade_ladder.json`
- `kubejs/data/creativeengineering/recipes/blueprint/precision_sawblade_pressure_plate.json`
- `kubejs/data/creativeengineering/recipes/blueprint/precision_sawblade_railing.json`
- `kubejs/data/creativeengineering/recipes/blueprint/precision_sawblade_sign.json`
- `kubejs/data/creativeengineering/recipes/blueprint/precision_sawblade_stairs.json`
- `kubejs/data/creativeengineering/recipes/blueprint/precision_sawblade_trapdoor.json`
- `kubejs/data/creativeengineering/recipes/blueprint/precision_sawblade_vertical_planks.json`
- `kubejs/data/creativeengineering/recipes/blueprint/precision_sawblade_vertical_slab.json`
- `kubejs/server_scripts/loot/09_crop_drops.js`
- `kubejs/server_scripts/tags/placeabletags.js`
- `kubejs/startup_scripts/items/cultures.js`
- `mods/backportedVinery-1.5.5-ce-19.2-04.jar`
- `mods/backportedVintage-0.1.6-ce-19.2-07.jar`
- `mods/creativeengineering-1.1.03.jar`

Delete on the client (21, also in removals_client.txt):

- `kubejs/assets/creativeengineering/textures/block/fridge_top_fill.png`
- `kubejs/client_scripts/seasoning_lang.js`
- `kubejs/data/creativeengineering/recipes/blueprint/precision_sawblade_button.json`
- `kubejs/data/creativeengineering/recipes/blueprint/precision_sawblade_door.json`
- `kubejs/data/creativeengineering/recipes/blueprint/precision_sawblade_fence.json`
- `kubejs/data/creativeengineering/recipes/blueprint/precision_sawblade_fence_gate.json`
- `kubejs/data/creativeengineering/recipes/blueprint/precision_sawblade_ladder.json`
- `kubejs/data/creativeengineering/recipes/blueprint/precision_sawblade_pressure_plate.json`
- `kubejs/data/creativeengineering/recipes/blueprint/precision_sawblade_railing.json`
- `kubejs/data/creativeengineering/recipes/blueprint/precision_sawblade_sign.json`
- `kubejs/data/creativeengineering/recipes/blueprint/precision_sawblade_stairs.json`
- `kubejs/data/creativeengineering/recipes/blueprint/precision_sawblade_trapdoor.json`
- `kubejs/data/creativeengineering/recipes/blueprint/precision_sawblade_vertical_planks.json`
- `kubejs/data/creativeengineering/recipes/blueprint/precision_sawblade_vertical_slab.json`
- `kubejs/server_scripts/loot/09_crop_drops.js`
- `kubejs/server_scripts/tags/placeabletags.js`
- `kubejs/startup_scripts/items/cultures.js`
- `mods/CTM-1.19.2-1.1.6+8.jar`
- `mods/backportedVinery-1.5.5-ce-19.2-04.jar`
- `mods/backportedVintage-0.1.6-ce-19.2-07.jar`
- `mods/creativeengineering-1.1.03.jar`

<!-- deploy:1.1.03 -->
## 1.1.03 - 2026-10-26 18:11

- Minecraft 1.19.2, Forge 43.3.9
- Commit: ebb0648 + 13 uncommitted file(s)
- Since: 1.1.02
- Deployed: server, client 2026-10-26 19:04
- Contents: 368 server+client mods, 45 client-only mods, 29 resource pack files, 16 shader pack files
- Payload: update from 1.1.02, config functional: 267 files, 22.0 MB (mods 8, kubejs 234, config 12, miners_upstream 1, rustic_upstream 1, farmers_upstream 1, server 2, world_serverconfig 8)
- Notes: 1.1.03: Delight ports (Creative Delight bundle, Vintage, Fungi, Miner's, Display), patcherMod 1.1.03, perf tooling, Exposure -04
- Built with warnings:
  - kubejs/exported/items_by_mod/displaydelight.json is older than mods/backportedDisplay-1.7.0-ce-19.2-01.jar: run `/dumpitemsbymod displaydelight`, then tools/gen_display_delight_models.py
  - 13 uncommitted change(s) in shipped folders (commit ebb0648 + working tree)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 8: bullet is 484 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 14: bullet is 306 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 39: bullet is 404 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 59: bullet is 425 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 84: bullet is 437 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 105: bullet is 358 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 118: bullet is 497 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 132: bullet is 593 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 142: bullet is 453 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 147: bullet is 491 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 155: bullet is 386 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 173: bullet is 427 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 207: bullet is 325 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 221: bullet is 360 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 240: bullet is 458 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 246: bullet is 331 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 249: bullet is 484 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 254: bullet is 412 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 266: bullet is 316 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 272: bullet is 320 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 367: bullet is 362 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 394: bullet is 447 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 408: bullet is 726 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 425: bullet is 483 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 22: bullet is 437 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 158: bullet is 614 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 218: bullet is 317 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 286: bullet is 542 characters (over 300: split it or use a sub-bullet)

### Changes

Mods added (1):

- creative_delight `creative_delight-1.0.0.jar` (both)

Mods updated (7):

- creativeengineering: `creativeengineering-1.1.02.jar` -> `creativeengineering-1.1.03.jar`
- displaydelight: `displaydelight-1.2.0.jar` -> `backportedDisplay-1.7.0-ce-19.2-01.jar`
- incubation_additions: `incubationAdditions-1.1.0.jar` -> `incubationAdditions-1.1.0.jar`
- miners_delight: `miners_delight-1.19.2-1.1.2.jar` -> `backportedMiners-1.4.5-ce-19.2-01.jar`
- storagedelight: `storagedelight-25.12.09-1.19-forge.jar` -> `repackedStorage-25.12.09-1.19-forge-ce-19.2-01.jar`
- veggiesdelight: `backportedVeggies-1.9.2-ce-19.2-02.jar` -> `backportedVeggies-1.9.2-ce-19.2-03.jar`
- vintagedelight: `backportedVintage-0.1.6-ce-19.2-03.jar` -> `backportedVintage-0.1.6-ce-19.2-07.jar`

Mods removed (6):

- Delightful 3.4.1-1.19.2 `Delightful-1.19.2-3.4.1.jar` (was both)
- End's Delight 1.19.2-2.1 `ends_delight-1.19.2-2.1.jar` (was both)
- Farmer's Delight 1.19.2-1.2.4 `FarmersDelight-1.19.2-1.2.4.jar` (was both)
- Ocean's Delight 1.0.2-1.19.2 `oceansdelight-1.0.2-1.19.2.jar` (was both)
- Oceanic Delight 1.0.1 `oceanic_delight-1.0.1-forge-1.19.2.jar` (was both)
- Rustic Delight 1.3.0 `rusticdelight-forge-1.19.2-1.3.0.jar` (was both)

<details><summary>kubejs/: 154 added, 80 changed, 193 removed</summary>

*added (154)*

- `assets/frosting.png`
- `assets/create/textures/item/dough.png`
- `assets/create_compressed/textures/block/dough_block.png`
- `assets/create_confectionery/textures/items/gingerdough.png`
- `assets/creativeengineering/blockstates/cookie_dough_block.json`
- `assets/creativeengineering/blockstates/cucumber_dough_block.json`
- `assets/creativeengineering/blockstates/gingerdough_block.json`
- `assets/creativeengineering/blockstates/oat_dough_block.json`
- `assets/creativeengineering/blockstates/sourdough_block.json`
- `assets/creativeengineering/blockstates/sweet_potato_dough_block.json`
- `assets/creativeengineering/changelog/1.1.03.md`
- `assets/creativeengineering/jei_world/mob_bottling/generated.json`
- `assets/creativeengineering/models/block/cookie_dough_block.json`
- `assets/creativeengineering/models/block/cucumber_dough_block.json`
- `assets/creativeengineering/models/block/gingerdough_block.json`
- `assets/creativeengineering/models/block/oat_dough_block.json`
- `assets/creativeengineering/models/block/sourdough_block.json`
- `assets/creativeengineering/models/block/sweet_potato_dough_block.json`
- `assets/creativeengineering/models/item/cob_pipe.json`
- `assets/creativeengineering/models/item/cob_pipe_3d.json`
- `assets/creativeengineering/models/item/cookie_dough_block.json`
- `assets/creativeengineering/models/item/cucumber_dough_block.json`
- `assets/creativeengineering/models/item/gingerdough_block.json`
- `assets/creativeengineering/models/item/oat_dough_block.json`
- `assets/creativeengineering/models/item/sourdough_block.json`
- `assets/creativeengineering/models/item/sweet_potato_dough_block.json`
- `assets/creativeengineering/models/item/seasoned/cheese.json`
- `assets/creativeengineering/models/item/seasoned/garlic.json`
- `assets/creativeengineering/models/item/seasoned/onion.json`
- `assets/creativeengineering/models/item/seasoned/sugar.json`
- `assets/creativeengineering/models/item/seasoned/void_pepper.json`
- `assets/creativeengineering/textures/block/fridge_top_fill.png`
- `assets/creativeengineering/textures/block/dough_block/cookie_dough_block.png`
- `assets/creativeengineering/textures/block/dough_block/cucumber_dough_block.png`
- `assets/creativeengineering/textures/block/dough_block/gingerdough_block.png`
- `assets/creativeengineering/textures/block/dough_block/oat_dough_block.png`
- `assets/creativeengineering/textures/block/dough_block/sourdough_block.png`
- `assets/creativeengineering/textures/block/dough_block/sweet_potato_dough_block.png`
- `assets/creativeengineering/textures/item/` (15 files)
- `assets/creativeengineering/textures/item/seasoned/cheese.png`
- `assets/creativeengineering/textures/item/seasoned/garlic.png`
- `assets/creativeengineering/textures/item/seasoned/onion.png`
- `assets/creativeengineering/textures/item/seasoned/sugar.png`
- `assets/creativeengineering/textures/item/seasoned/void_pepper.png`
- `assets/creativeengineering/textures/slot/empty_face_slot.png`
- `assets/endersdelight/textures/item/` (13 files)
- `assets/farmersrespite/lang/en_us.json`
- `client_scripts/seasoning_lang.js`
- `data/creativeengineering/curios/entities/player_hands_face.json`
- `data/creativeengineering/curios/slots/face.json`
- `data/creativeengineering/curios/slots/hands.json`
- `data/creativeengineering/loot_tables/gameplay/fishing_net/coral.json`
- `data/creativeengineering/loot_tables/gameplay/fishing_net/junk.json`
- `data/creativeengineering/loot_tables/gameplay/fishing_net/ocean_treasure.json`
- `data/creativeengineering/moonlight/soft_fluids/` (29 files)
- `data/creativeengineering/worldgen/configured_feature/wild/cave_carrots.json`
- `data/creativeengineering/worldgen/placed_feature/meta/` (12 files)
- `data/creativeengineering/worldgen/placed_feature/wild/cave_carrots/core.json`
- `data/creativeengineering/worldgen/placed_feature/wild/cave_carrots/deep.json`
- `data/creativeengineering/worldgen/placed_feature/wild/cave_carrots/high.json`
- `data/geophilic_reforged/worldgen/placed_feature/fallen_trees/mc/acacia.json`
- `data/geophilic_reforged/worldgen/placed_feature/fallen_trees/mc/birch.json`
- `data/geophilic_reforged/worldgen/placed_feature/fallen_trees/mc/cherry.json`
- `data/geophilic_reforged/worldgen/placed_feature/fallen_trees/mc/jungle.json`
- `data/geophilic_reforged/worldgen/placed_feature/fallen_trees/mc/oak.json`
- `data/geophilic_reforged/worldgen/placed_feature/fallen_trees/mc/spruce.json`
- `data/geophilic_reforged/worldgen/placed_feature/tree_stumps/mc/acacia.json`
- `data/geophilic_reforged/worldgen/placed_feature/tree_stumps/mc/birch.json`
- `data/geophilic_reforged/worldgen/placed_feature/tree_stumps/mc/cherry.json`
- `data/geophilic_reforged/worldgen/placed_feature/tree_stumps/mc/jungle.json`
- `data/geophilic_reforged/worldgen/placed_feature/tree_stumps/mc/oak.json`
- `data/geophilic_reforged/worldgen/placed_feature/tree_stumps/mc/spruce.json`
- `data/moonlight/moonlight/soft_fluids/lava.json`
- `data/moonlight/moonlight/soft_fluids/milk.json`
- `data/oceanic_delight/loot_tables/gameplay/fishing_net_on_kelp.json`
- `data/oceanic_delight/loot_tables/gameplay/fishing_net_on_sea_grass.json`
- `data/supplementaries/moonlight/soft_fluids/adzuki_milkshake.json`
- `data/supplementaries/moonlight/soft_fluids/banana_milkshake.json`
- `data/supplementaries/moonlight/soft_fluids/chocolate_milkshake.json`
- `data/supplementaries/moonlight/soft_fluids/mint_milkshake.json`
- `data/supplementaries/moonlight/soft_fluids/strawberry_banana_smoothie.json`
- `data/supplementaries/moonlight/soft_fluids/strawberry_milkshake.json`
- `data/supplementaries/moonlight/soft_fluids/vanilla_milkshake.json`
- `generation_scripts/food/food_families.json`
- `generation_scripts/worldgen/biome_traits.json`
- `server_scripts/tags/curiostags.js`
- `startup_scripts/_lib/food_dict.js`
- `startup_scripts/_lib/food_grammar.js`
- `startup_scripts/changes/pnc_tooltips.js`

*changed (80)*

- `assets/cookingforblockheads/models/block/fridge_large_upper.json`
- `assets/creativeengineering/jei_world/dyeing/generated.json`
- `assets/creativeengineering/jei_world/grass_drops/generated.json`
- `assets/creativeengineering/jei_world/jar_interaction/generated.json`
- `assets/creativeengineering/jei_world/jar_storage/generated.json`
- `assets/creativeengineering/jei_world/knife_drops/generated.json`
- `assets/creativeengineering/jei_world/soaping/generated.json`
- `assets/creativeengineering/jei_world/stripping/generated.json`
- `assets/creativeengineering/jei_world/waxing/generated.json`
- `assets/creativeengineering/lang/en_us.json`
- `assets/displaydelight/lang/en_us.json`
- `assets/pneumaticcraft/lang/en_us.json`
- `client_scripts/namechanges.js`
- `client_scripts/tooltips.js`
- `data/creativeengineering/moonlight/soft_fluids/bayberry_soup.json`
- `data/creativeengineering/moonlight/soft_fluids/bell_pepper_soup.json`
- `generation_scripts/food/can_servings.json`
- `generation_scripts/food/can_types.json`
- `generation_scripts/food/food_types.json`
- `generation_scripts/food/mortar_catalog.json`
- `generation_scripts/food/placeable.json`
- `generation_scripts/names/name_fixes.json`
- `generation_scripts/worldgen/biome_config.json`
- `generation_scripts/worldgen/meta_structures.json`
- `generation_scripts/worldgen/mushroom_spawns.json`
- `generation_scripts/worldgen/pool_config.json`
- `generation_scripts/worldgen/structure_config.json`
- `generation_scripts/worldgen/structure_groups.json`
- `generation_scripts/worldgen/structure_tags.json`
- `generation_scripts/worldgen/climate/minecraft__overworld.caves.json.gz`
- `generation_scripts/worldgen/climate/minecraft__overworld.json.gz`
- `generation_scripts/worldgen/climate/minecraft__the_end.json.gz`
- `generation_scripts/worldgen/climate/minecraft__the_nether.json.gz`
- `server_scripts/_lib/dump_compost.js`
- `server_scripts/_lib/dump_crop_growth.js`
- `server_scripts/_lib/recipe_scan.js`
- `server_scripts/cooking/alcohol.js`
- `server_scripts/cooking/cooking.js`
- `server_scripts/economy/trades.js`
- `server_scripts/economy/wandering_trades.js`
- `server_scripts/engineering/potion_bottling.js`
- `server_scripts/engineering/potion_buckets.js`
- `server_scripts/engineering/process.js`
- `server_scripts/engineering/redstone.js`
- `server_scripts/engineering/transport.js`
- `server_scripts/equipment/tipped_arrows.js`
- `server_scripts/loot/07_rules.js`
- `server_scripts/loot/08_leaf_apples.js`
- `server_scripts/loot/loot_config.json`
- `server_scripts/loot/loot_index.json`
- `server_scripts/other/item_merges.js`
- `server_scripts/other/jeed_providers.js`
- `server_scripts/other/misc_mods.js`
- `server_scripts/other/starter_kit.js`
- `server_scripts/tags/blocktags.js`
- `server_scripts/tags/cookingtags.js`
- `server_scripts/tags/fluidtags.js`
- `server_scripts/tags/loottags.js`
- `server_scripts/tags/placeabletags.js`
- `server_scripts/tags/storageblocktags.js`
- `server_scripts/wood/bark.js`
- `server_scripts/wood/wood_types.js`
- `server_scripts/worldgen/_biome_rules.js`
- `server_scripts/worldgen/bee_nests.js`
- `server_scripts/worldgen/earth_fill.js`
- `server_scripts/worldgen/mob_spawns.js`
- `server_scripts/worldgen/mushroom_spawns.js`
- `server_scripts/worldgen/structure_overrides.js`
- `server_scripts/worldgen/terrain_adaptation.js`
- `server_scripts/worldgen/wild_flowers.js`
- `startup_scripts/_lib/block_dict.js`
- `startup_scripts/_lib/fluid_dict.js`
- `startup_scripts/_lib/item_dict.js`
- `startup_scripts/_lib/removed_items.js`
- `startup_scripts/cooking/food_values.js`
- `startup_scripts/cooking/potions.js`
- `startup_scripts/func/potion_area.js`
- `startup_scripts/func/sample_syringe.js`
- `startup_scripts/func/tune_tools.js`
- `startup_scripts/items/cultures.js`

*removed (193)*

- `assets/cookingforblockheads/models/block/fridge_large_door_lower.json`
- `assets/cookingforblockheads/models/block/fridge_large_door_lower_flipped.json`
- `assets/cookingforblockheads/models/block/fridge_large_door_upper.json`
- `assets/cookingforblockheads/models/block/fridge_large_door_upper_flipped.json`
- `assets/cookingforblockheads/models/block/fridge_large_lower.json`
- `assets/creativeengineering/brewinandchewin/coaster/` (56 files)
- `assets/displaydelight/models/block/df_cactus_soup.json`
- `assets/displaydelight/models/block/lm_pufferfish_broth.json`
- `assets/displaydelight/models/block/pumpkin_soup.json`
- `assets/displaydelight/models/item/` (89 files)
- `client_scripts/jei_info.js`
- `client_scripts/placeable_tooltip.js`
- `data/creativeengineering/worldgen/configured_feature/wild/beetroots.json`
- `data/creativeengineering/worldgen/configured_feature/wild/cabbages.json`
- `data/creativeengineering/worldgen/configured_feature/wild/hamimelon.json`
- `data/creativeengineering/worldgen/configured_feature/wild/rubber_tree.json`
- `data/creativeengineering/worldgen/placed_feature/wild/` (11 files)
- `generation_scripts/worldgen/wild_crops.json`
- `server_scripts/cooking/baking.js`
- `server_scripts/cooking/canning.js`
- `server_scripts/cooking/chocolate.js`
- `server_scripts/cooking/cultivated_meat.js`
- `server_scripts/cooking/golden.js`
- `server_scripts/cooking/milk_jar.js`
- `server_scripts/cooking/mortar.js`
- `server_scripts/cooking/salt.js`
- `server_scripts/tags/cantags.js`
- `server_scripts/tags/foodtypetags.js`
- `server_scripts/tags/jartags.js`
- `server_scripts/worldgen/wild_crops.js`
- `startup_scripts/compost/compost_rules.js`
- `startup_scripts/compost/compost_values.js`
- `startup_scripts/cooking/bakeware.js`
- `startup_scripts/cooking/baking_ingredients.js`
- `startup_scripts/cooking/cornmeal.js`
- `startup_scripts/cooking/fluids.js`
- `startup_scripts/func/compost.js`
- `startup_scripts/func/neoCraftHelper.js`
- `startup_scripts/func/tag_helper.js`
- `startup_scripts/items/cans.js`

</details>

config/: 3 added, 9 changed, 0 removed:

*added (3)*

- `creative_delight-common.toml`
- `enders_additions-common.toml`
- `farmersdelight-ce-common.toml`

*changed (9)*

- `create_central_kitchen-common.toml`
- `creativeengineering-common.toml`
- `delightful-common.toml`
- `displaydelight-common.toml`
- `rare-ice.properties`
- `upgrade_aquatic-common.toml`
- `vintagedelight-common.toml`
- `jei/ingredient-list-mod-sort-order.ini`
- `worldedit/worldedit.properties`

resourcepacks/: 0 added, 0 changed, 1 removed:

*removed (1)*

- `Exposure-CreateCompatibility.zip`

miners_upstream/: 1 added, 0 changed, 0 removed:

*added (1)*

- `miners_delight-1.20.1-1.4.5-backport.jar`

rustic_upstream/: 1 added, 0 changed, 0 removed:

*added (1)*

- `rusticdelight-forge-1.20.1-1.7.0.jar`

farmers_upstream/: 1 added, 0 changed, 0 removed:

*added (1)*

- `FarmersStructures-1.0.6-1.21.1_neoforge.jar`

server/: 0 added, 2 changed, 0 removed:

*changed (2)*

- `perf/README.md`
- `perf/ce-server.jfc`

### Removals (from 1.1.02)

<details><summary>Delete on the server (205, also in removals_server.txt)</summary>

- `kubejs/assets/cookingforblockheads/models/block/fridge_large_door_lower.json`
- `kubejs/assets/cookingforblockheads/models/block/fridge_large_door_lower_flipped.json`
- `kubejs/assets/cookingforblockheads/models/block/fridge_large_door_upper.json`
- `kubejs/assets/cookingforblockheads/models/block/fridge_large_door_upper_flipped.json`
- `kubejs/assets/cookingforblockheads/models/block/fridge_large_lower.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__acacia_blossom_soup.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__bison_burger.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__bunfungus_sandwich.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__gongylidia_bruschetta.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__kangaroo_pasta.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__kangaroo_stew.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__lobster_pasta.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__maggot_salad.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__classic_corn_dog.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__corn_soup.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__cornbread_stuffing.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__creamed_corn.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__creamy_corn_drink.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__grilled_corn.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__nachos_bowl.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__taco.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__berry_matcha_latte.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__cheeseburger.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__cooked_marshmallow_stick.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__deluxe_cheeseburger.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__ender_nectar.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__field_salad.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__matcha_ice_cream.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__matcha_latte.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__nut_butter_and_jelly_sandwich.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__pumpkin_pie_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__salmonberry_ice_cream.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__salmonberry_pie_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__sinigang.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__smore.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__apple_pie_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__bacon_and_eggs.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__bacon_sandwich.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__barbecue_stick.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__cabbage_rolls.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__cake_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__chicken_sandwich.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__chocolate_pie_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__dumplings.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__egg_sandwich.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__grilled_salmon.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__hamburger.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__honey_glazed_ham.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__mushroom_rice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__mutton_wrap.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__pasta_with_meatballs.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__pasta_with_mutton_chop.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__ratatouille.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__roast_chicken.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__roasted_mutton_chops.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__shepherds_pie.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__squid_ink_pasta.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__steak_and_potatoes.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__stuffed_potato.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__sweet_berry_cheesecake_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__vegetable_noodles.json`
- `kubejs/assets/displaydelight/models/block/df_cactus_soup.json`
- `kubejs/assets/displaydelight/models/block/lm_pufferfish_broth.json`
- `kubejs/assets/displaydelight/models/block/pumpkin_soup.json`
- `kubejs/assets/displaydelight/models/item/ad_acacia_blossom_soup.json`
- `kubejs/assets/displaydelight/models/item/ad_kangaroo_pasta.json`
- `kubejs/assets/displaydelight/models/item/ad_kangaroo_stew.json`
- `kubejs/assets/displaydelight/models/item/ad_lobster_pasta.json`
- `kubejs/assets/displaydelight/models/item/ad_maggot_salad.json`
- `kubejs/assets/displaydelight/models/item/beetroot_soup.json`
- `kubejs/assets/displaydelight/models/item/cd_corn_soup.json`
- `kubejs/assets/displaydelight/models/item/cd_cornbread_stuffing.json`
- `kubejs/assets/displaydelight/models/item/cd_creamed_corn.json`
- `kubejs/assets/displaydelight/models/item/cd_creamy_corn_drink.json`
- `kubejs/assets/displaydelight/models/item/cd_nachos_bowl.json`
- `kubejs/assets/displaydelight/models/item/ctd_creamed_corn.json`
- `kubejs/assets/displaydelight/models/item/ctd_fried_eggplant_pasta.json`
- `kubejs/assets/displaydelight/models/item/ctd_hearty_salad.json`
- `kubejs/assets/displaydelight/models/item/ctd_spicy_curry.json`
- `kubejs/assets/displaydelight/models/item/df_berry_matcha_latte.json`
- `kubejs/assets/displaydelight/models/item/df_cactus_chili.json`
- `kubejs/assets/displaydelight/models/item/df_cactus_soup.json`
- `kubejs/assets/displaydelight/models/item/df_ender_nectar.json`
- `kubejs/assets/displaydelight/models/item/df_field_salad.json`
- `kubejs/assets/displaydelight/models/item/df_matcha_ice_cream.json`
- `kubejs/assets/displaydelight/models/item/df_matcha_latte.json`
- `kubejs/assets/displaydelight/models/item/df_matcha_milkshake.json`
- `kubejs/assets/displaydelight/models/item/df_salmonberry_ice_cream.json`
- `kubejs/assets/displaydelight/models/item/df_salmonberry_milkshake.json`
- `kubejs/assets/displaydelight/models/item/df_sinigang.json`
- `kubejs/assets/displaydelight/models/item/df_stuffed_cantaloupe.json`
- `kubejs/assets/displaydelight/models/item/ed_apple_juice.json`
- `kubejs/assets/displaydelight/models/item/ed_asparagus_and_bacon_cheesy.json`
- `kubejs/assets/displaydelight/models/item/ed_asparagus_soup.json`
- `kubejs/assets/displaydelight/models/item/ed_asparagus_soup_creamy.json`
- `kubejs/assets/displaydelight/models/item/ed_cinnamon_apples.json`
- `kubejs/assets/displaydelight/models/item/ed_cinnamon_rice.json`
- `kubejs/assets/displaydelight/models/item/ed_glow_berry_juice.json`
- `kubejs/assets/displaydelight/models/item/ed_mac_and_cheese.json`
- `kubejs/assets/displaydelight/models/item/ed_peanut_honey_soup.json`
- `kubejs/assets/displaydelight/models/item/ed_peanut_salad.json`
- `kubejs/assets/displaydelight/models/item/ed_peperonata.json`
- `kubejs/assets/displaydelight/models/item/ed_sweet_berry_juice.json`
- `kubejs/assets/displaydelight/models/item/ed_sweet_potato_salad.json`
- `kubejs/assets/displaydelight/models/item/fd_christmas_tea.json`
- `kubejs/assets/displaydelight/models/item/fd_festive_chicken.json`
- `kubejs/assets/displaydelight/models/item/fd_salmon_verrines.json`
- `kubejs/assets/displaydelight/models/item/lm_chicken_curry.json`
- `kubejs/assets/displaydelight/models/item/lm_cod_deluxe.json`
- `kubejs/assets/displaydelight/models/item/lm_hearty_lunch.json`
- `kubejs/assets/displaydelight/models/item/lm_mushroom_pot_pie.json`
- `kubejs/assets/displaydelight/models/item/lm_omurice.json`
- `kubejs/assets/displaydelight/models/item/lm_pasta_with_mushroom_sauce.json`
- `kubejs/assets/displaydelight/models/item/lm_potato_soup.json`
- `kubejs/assets/displaydelight/models/item/lm_pufferfish_broth.json`
- `kubejs/assets/displaydelight/models/item/lm_red_soup.json`
- `kubejs/assets/displaydelight/models/item/lm_rice_pudding.json`
- `kubejs/assets/displaydelight/models/item/lm_roasted_mutton_rack.json`
- `kubejs/assets/displaydelight/models/item/lm_sweet_berry_custard.json`
- `kubejs/assets/displaydelight/models/item/lm_tomato_egg_soup.json`
- `kubejs/assets/displaydelight/models/item/mushroom_stew.json`
- `kubejs/assets/displaydelight/models/item/od_bowl_of_guardian_soup.json`
- `kubejs/assets/displaydelight/models/item/od_braised_sea_pickle.json`
- `kubejs/assets/displaydelight/models/item/od_seagrass_salad.json`
- `kubejs/assets/displaydelight/models/item/od_squid_rings.json`
- `kubejs/assets/displaydelight/models/item/pd_pineapple_fried_rice.json`
- `kubejs/assets/displaydelight/models/item/pd_pineapple_ice_cream.json`
- `kubejs/assets/displaydelight/models/item/pd_pineapple_juice.json`
- `kubejs/assets/displaydelight/models/item/pd_pineapple_milk_shake.json`
- `kubejs/assets/displaydelight/models/item/plated_bacon_sandwich.json`
- `kubejs/assets/displaydelight/models/item/plated_barbecue_stick.json`
- `kubejs/assets/displaydelight/models/item/plated_cabbage_rolls.json`
- `kubejs/assets/displaydelight/models/item/plated_chicken_sandwich.json`
- `kubejs/assets/displaydelight/models/item/plated_cod_roll.json`
- `kubejs/assets/displaydelight/models/item/plated_dumplings.json`
- `kubejs/assets/displaydelight/models/item/plated_egg_sandwich.json`
- `kubejs/assets/displaydelight/models/item/plated_hamburger.json`
- `kubejs/assets/displaydelight/models/item/plated_kelp_roll.json`
- `kubejs/assets/displaydelight/models/item/plated_kelp_roll_slice.json`
- `kubejs/assets/displaydelight/models/item/plated_melon_popsicle.json`
- `kubejs/assets/displaydelight/models/item/plated_mutton_wrap.json`
- `kubejs/assets/displaydelight/models/item/plated_salmon_roll.json`
- `kubejs/assets/displaydelight/models/item/plated_stuffed_potato.json`
- `kubejs/assets/displaydelight/models/item/rabbit_stew.json`
- `kubejs/assets/displaydelight/models/item/small_plated_apple_pie_slice.json`
- `kubejs/assets/displaydelight/models/item/small_plated_cabbage_rolls.json`
- `kubejs/assets/displaydelight/models/item/small_plated_cake_slice.json`
- `kubejs/assets/displaydelight/models/item/small_plated_chocolate_pie_slice.json`
- `kubejs/assets/displaydelight/models/item/small_plated_cod_roll.json`
- `kubejs/assets/displaydelight/models/item/small_plated_kelp_roll_slice.json`
- `kubejs/assets/displaydelight/models/item/small_plated_salmon_roll.json`
- `kubejs/assets/displaydelight/models/item/small_plated_stuffed_potato.json`
- `kubejs/assets/displaydelight/models/item/small_plated_sweet_berry_cheesecake_slice.json`
- `kubejs/client_scripts/jei_info.js`
- `kubejs/client_scripts/placeable_tooltip.js`
- `kubejs/data/creativeengineering/worldgen/configured_feature/wild/beetroots.json`
- `kubejs/data/creativeengineering/worldgen/configured_feature/wild/cabbages.json`
- `kubejs/data/creativeengineering/worldgen/configured_feature/wild/hamimelon.json`
- `kubejs/data/creativeengineering/worldgen/configured_feature/wild/rubber_tree.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/beetroots.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/cabbages.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/cocoa_jungle_tree.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/hamimelon.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/melon.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/pumpkin.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/rooted_dirt_blob.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/rubber_tree.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/sugar_cane.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/sweet_berries.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/truffle_dirt_ore.json`
- `kubejs/generation_scripts/worldgen/wild_crops.json`
- `kubejs/server_scripts/cooking/baking.js`
- `kubejs/server_scripts/cooking/canning.js`
- `kubejs/server_scripts/cooking/chocolate.js`
- `kubejs/server_scripts/cooking/cultivated_meat.js`
- `kubejs/server_scripts/cooking/golden.js`
- `kubejs/server_scripts/cooking/milk_jar.js`
- `kubejs/server_scripts/cooking/mortar.js`
- `kubejs/server_scripts/cooking/salt.js`
- `kubejs/server_scripts/tags/cantags.js`
- `kubejs/server_scripts/tags/foodtypetags.js`
- `kubejs/server_scripts/tags/jartags.js`
- `kubejs/server_scripts/worldgen/wild_crops.js`
- `kubejs/startup_scripts/compost/compost_rules.js`
- `kubejs/startup_scripts/compost/compost_values.js`
- `kubejs/startup_scripts/cooking/bakeware.js`
- `kubejs/startup_scripts/cooking/baking_ingredients.js`
- `kubejs/startup_scripts/cooking/cornmeal.js`
- `kubejs/startup_scripts/cooking/fluids.js`
- `kubejs/startup_scripts/func/compost.js`
- `kubejs/startup_scripts/func/neoCraftHelper.js`
- `kubejs/startup_scripts/func/tag_helper.js`
- `kubejs/startup_scripts/items/cans.js`
- `mods/Delightful-1.19.2-3.4.1.jar`
- `mods/FarmersDelight-1.19.2-1.2.4.jar`
- `mods/backportedVeggies-1.9.2-ce-19.2-02.jar`
- `mods/backportedVintage-0.1.6-ce-19.2-03.jar`
- `mods/creativeengineering-1.1.02.jar`
- `mods/displaydelight-1.2.0.jar`
- `mods/ends_delight-1.19.2-2.1.jar`
- `mods/miners_delight-1.19.2-1.1.2.jar`
- `mods/oceanic_delight-1.0.1-forge-1.19.2.jar`
- `mods/oceansdelight-1.0.2-1.19.2.jar`
- `mods/rusticdelight-forge-1.19.2-1.3.0.jar`
- `mods/storagedelight-25.12.09-1.19-forge.jar`

</details>

<details><summary>Delete on the client (206, also in removals_client.txt)</summary>

- `kubejs/assets/cookingforblockheads/models/block/fridge_large_door_lower.json`
- `kubejs/assets/cookingforblockheads/models/block/fridge_large_door_lower_flipped.json`
- `kubejs/assets/cookingforblockheads/models/block/fridge_large_door_upper.json`
- `kubejs/assets/cookingforblockheads/models/block/fridge_large_door_upper_flipped.json`
- `kubejs/assets/cookingforblockheads/models/block/fridge_large_lower.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__acacia_blossom_soup.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__bison_burger.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__bunfungus_sandwich.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__gongylidia_bruschetta.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__kangaroo_pasta.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__kangaroo_stew.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__lobster_pasta.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/alexsdelight__maggot_salad.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__classic_corn_dog.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__corn_soup.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__cornbread_stuffing.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__creamed_corn.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__creamy_corn_drink.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__grilled_corn.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__nachos_bowl.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/corn_delight__taco.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__berry_matcha_latte.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__cheeseburger.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__cooked_marshmallow_stick.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__deluxe_cheeseburger.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__ender_nectar.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__field_salad.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__matcha_ice_cream.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__matcha_latte.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__nut_butter_and_jelly_sandwich.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__pumpkin_pie_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__salmonberry_ice_cream.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__salmonberry_pie_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__sinigang.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/delightful__smore.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__apple_pie_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__bacon_and_eggs.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__bacon_sandwich.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__barbecue_stick.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__cabbage_rolls.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__cake_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__chicken_sandwich.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__chocolate_pie_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__dumplings.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__egg_sandwich.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__grilled_salmon.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__hamburger.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__honey_glazed_ham.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__mushroom_rice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__mutton_wrap.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__pasta_with_meatballs.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__pasta_with_mutton_chop.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__ratatouille.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__roast_chicken.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__roasted_mutton_chops.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__shepherds_pie.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__squid_ink_pasta.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__steak_and_potatoes.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__stuffed_potato.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__sweet_berry_cheesecake_slice.json`
- `kubejs/assets/creativeengineering/brewinandchewin/coaster/farmersdelight__vegetable_noodles.json`
- `kubejs/assets/displaydelight/models/block/df_cactus_soup.json`
- `kubejs/assets/displaydelight/models/block/lm_pufferfish_broth.json`
- `kubejs/assets/displaydelight/models/block/pumpkin_soup.json`
- `kubejs/assets/displaydelight/models/item/ad_acacia_blossom_soup.json`
- `kubejs/assets/displaydelight/models/item/ad_kangaroo_pasta.json`
- `kubejs/assets/displaydelight/models/item/ad_kangaroo_stew.json`
- `kubejs/assets/displaydelight/models/item/ad_lobster_pasta.json`
- `kubejs/assets/displaydelight/models/item/ad_maggot_salad.json`
- `kubejs/assets/displaydelight/models/item/beetroot_soup.json`
- `kubejs/assets/displaydelight/models/item/cd_corn_soup.json`
- `kubejs/assets/displaydelight/models/item/cd_cornbread_stuffing.json`
- `kubejs/assets/displaydelight/models/item/cd_creamed_corn.json`
- `kubejs/assets/displaydelight/models/item/cd_creamy_corn_drink.json`
- `kubejs/assets/displaydelight/models/item/cd_nachos_bowl.json`
- `kubejs/assets/displaydelight/models/item/ctd_creamed_corn.json`
- `kubejs/assets/displaydelight/models/item/ctd_fried_eggplant_pasta.json`
- `kubejs/assets/displaydelight/models/item/ctd_hearty_salad.json`
- `kubejs/assets/displaydelight/models/item/ctd_spicy_curry.json`
- `kubejs/assets/displaydelight/models/item/df_berry_matcha_latte.json`
- `kubejs/assets/displaydelight/models/item/df_cactus_chili.json`
- `kubejs/assets/displaydelight/models/item/df_cactus_soup.json`
- `kubejs/assets/displaydelight/models/item/df_ender_nectar.json`
- `kubejs/assets/displaydelight/models/item/df_field_salad.json`
- `kubejs/assets/displaydelight/models/item/df_matcha_ice_cream.json`
- `kubejs/assets/displaydelight/models/item/df_matcha_latte.json`
- `kubejs/assets/displaydelight/models/item/df_matcha_milkshake.json`
- `kubejs/assets/displaydelight/models/item/df_salmonberry_ice_cream.json`
- `kubejs/assets/displaydelight/models/item/df_salmonberry_milkshake.json`
- `kubejs/assets/displaydelight/models/item/df_sinigang.json`
- `kubejs/assets/displaydelight/models/item/df_stuffed_cantaloupe.json`
- `kubejs/assets/displaydelight/models/item/ed_apple_juice.json`
- `kubejs/assets/displaydelight/models/item/ed_asparagus_and_bacon_cheesy.json`
- `kubejs/assets/displaydelight/models/item/ed_asparagus_soup.json`
- `kubejs/assets/displaydelight/models/item/ed_asparagus_soup_creamy.json`
- `kubejs/assets/displaydelight/models/item/ed_cinnamon_apples.json`
- `kubejs/assets/displaydelight/models/item/ed_cinnamon_rice.json`
- `kubejs/assets/displaydelight/models/item/ed_glow_berry_juice.json`
- `kubejs/assets/displaydelight/models/item/ed_mac_and_cheese.json`
- `kubejs/assets/displaydelight/models/item/ed_peanut_honey_soup.json`
- `kubejs/assets/displaydelight/models/item/ed_peanut_salad.json`
- `kubejs/assets/displaydelight/models/item/ed_peperonata.json`
- `kubejs/assets/displaydelight/models/item/ed_sweet_berry_juice.json`
- `kubejs/assets/displaydelight/models/item/ed_sweet_potato_salad.json`
- `kubejs/assets/displaydelight/models/item/fd_christmas_tea.json`
- `kubejs/assets/displaydelight/models/item/fd_festive_chicken.json`
- `kubejs/assets/displaydelight/models/item/fd_salmon_verrines.json`
- `kubejs/assets/displaydelight/models/item/lm_chicken_curry.json`
- `kubejs/assets/displaydelight/models/item/lm_cod_deluxe.json`
- `kubejs/assets/displaydelight/models/item/lm_hearty_lunch.json`
- `kubejs/assets/displaydelight/models/item/lm_mushroom_pot_pie.json`
- `kubejs/assets/displaydelight/models/item/lm_omurice.json`
- `kubejs/assets/displaydelight/models/item/lm_pasta_with_mushroom_sauce.json`
- `kubejs/assets/displaydelight/models/item/lm_potato_soup.json`
- `kubejs/assets/displaydelight/models/item/lm_pufferfish_broth.json`
- `kubejs/assets/displaydelight/models/item/lm_red_soup.json`
- `kubejs/assets/displaydelight/models/item/lm_rice_pudding.json`
- `kubejs/assets/displaydelight/models/item/lm_roasted_mutton_rack.json`
- `kubejs/assets/displaydelight/models/item/lm_sweet_berry_custard.json`
- `kubejs/assets/displaydelight/models/item/lm_tomato_egg_soup.json`
- `kubejs/assets/displaydelight/models/item/mushroom_stew.json`
- `kubejs/assets/displaydelight/models/item/od_bowl_of_guardian_soup.json`
- `kubejs/assets/displaydelight/models/item/od_braised_sea_pickle.json`
- `kubejs/assets/displaydelight/models/item/od_seagrass_salad.json`
- `kubejs/assets/displaydelight/models/item/od_squid_rings.json`
- `kubejs/assets/displaydelight/models/item/pd_pineapple_fried_rice.json`
- `kubejs/assets/displaydelight/models/item/pd_pineapple_ice_cream.json`
- `kubejs/assets/displaydelight/models/item/pd_pineapple_juice.json`
- `kubejs/assets/displaydelight/models/item/pd_pineapple_milk_shake.json`
- `kubejs/assets/displaydelight/models/item/plated_bacon_sandwich.json`
- `kubejs/assets/displaydelight/models/item/plated_barbecue_stick.json`
- `kubejs/assets/displaydelight/models/item/plated_cabbage_rolls.json`
- `kubejs/assets/displaydelight/models/item/plated_chicken_sandwich.json`
- `kubejs/assets/displaydelight/models/item/plated_cod_roll.json`
- `kubejs/assets/displaydelight/models/item/plated_dumplings.json`
- `kubejs/assets/displaydelight/models/item/plated_egg_sandwich.json`
- `kubejs/assets/displaydelight/models/item/plated_hamburger.json`
- `kubejs/assets/displaydelight/models/item/plated_kelp_roll.json`
- `kubejs/assets/displaydelight/models/item/plated_kelp_roll_slice.json`
- `kubejs/assets/displaydelight/models/item/plated_melon_popsicle.json`
- `kubejs/assets/displaydelight/models/item/plated_mutton_wrap.json`
- `kubejs/assets/displaydelight/models/item/plated_salmon_roll.json`
- `kubejs/assets/displaydelight/models/item/plated_stuffed_potato.json`
- `kubejs/assets/displaydelight/models/item/rabbit_stew.json`
- `kubejs/assets/displaydelight/models/item/small_plated_apple_pie_slice.json`
- `kubejs/assets/displaydelight/models/item/small_plated_cabbage_rolls.json`
- `kubejs/assets/displaydelight/models/item/small_plated_cake_slice.json`
- `kubejs/assets/displaydelight/models/item/small_plated_chocolate_pie_slice.json`
- `kubejs/assets/displaydelight/models/item/small_plated_cod_roll.json`
- `kubejs/assets/displaydelight/models/item/small_plated_kelp_roll_slice.json`
- `kubejs/assets/displaydelight/models/item/small_plated_salmon_roll.json`
- `kubejs/assets/displaydelight/models/item/small_plated_stuffed_potato.json`
- `kubejs/assets/displaydelight/models/item/small_plated_sweet_berry_cheesecake_slice.json`
- `kubejs/client_scripts/jei_info.js`
- `kubejs/client_scripts/placeable_tooltip.js`
- `kubejs/data/creativeengineering/worldgen/configured_feature/wild/beetroots.json`
- `kubejs/data/creativeengineering/worldgen/configured_feature/wild/cabbages.json`
- `kubejs/data/creativeengineering/worldgen/configured_feature/wild/hamimelon.json`
- `kubejs/data/creativeengineering/worldgen/configured_feature/wild/rubber_tree.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/beetroots.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/cabbages.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/cocoa_jungle_tree.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/hamimelon.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/melon.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/pumpkin.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/rooted_dirt_blob.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/rubber_tree.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/sugar_cane.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/sweet_berries.json`
- `kubejs/data/creativeengineering/worldgen/placed_feature/wild/truffle_dirt_ore.json`
- `kubejs/generation_scripts/worldgen/wild_crops.json`
- `kubejs/server_scripts/cooking/baking.js`
- `kubejs/server_scripts/cooking/canning.js`
- `kubejs/server_scripts/cooking/chocolate.js`
- `kubejs/server_scripts/cooking/cultivated_meat.js`
- `kubejs/server_scripts/cooking/golden.js`
- `kubejs/server_scripts/cooking/milk_jar.js`
- `kubejs/server_scripts/cooking/mortar.js`
- `kubejs/server_scripts/cooking/salt.js`
- `kubejs/server_scripts/tags/cantags.js`
- `kubejs/server_scripts/tags/foodtypetags.js`
- `kubejs/server_scripts/tags/jartags.js`
- `kubejs/server_scripts/worldgen/wild_crops.js`
- `kubejs/startup_scripts/compost/compost_rules.js`
- `kubejs/startup_scripts/compost/compost_values.js`
- `kubejs/startup_scripts/cooking/bakeware.js`
- `kubejs/startup_scripts/cooking/baking_ingredients.js`
- `kubejs/startup_scripts/cooking/cornmeal.js`
- `kubejs/startup_scripts/cooking/fluids.js`
- `kubejs/startup_scripts/func/compost.js`
- `kubejs/startup_scripts/func/neoCraftHelper.js`
- `kubejs/startup_scripts/func/tag_helper.js`
- `kubejs/startup_scripts/items/cans.js`
- `mods/Delightful-1.19.2-3.4.1.jar`
- `mods/FarmersDelight-1.19.2-1.2.4.jar`
- `mods/backportedVeggies-1.9.2-ce-19.2-02.jar`
- `mods/backportedVintage-0.1.6-ce-19.2-03.jar`
- `mods/creativeengineering-1.1.02.jar`
- `mods/displaydelight-1.2.0.jar`
- `mods/ends_delight-1.19.2-2.1.jar`
- `mods/miners_delight-1.19.2-1.1.2.jar`
- `mods/oceanic_delight-1.0.1-forge-1.19.2.jar`
- `mods/oceansdelight-1.0.2-1.19.2.jar`
- `mods/rusticdelight-forge-1.19.2-1.3.0.jar`
- `mods/storagedelight-25.12.09-1.19-forge.jar`
- `resourcepacks/Exposure-CreateCompatibility.zip`

</details>

<!-- deploy:1.1.02 -->
## 1.1.02 - 2026-10-23 17:38

- Minecraft 1.19.2, Forge 43.3.9
- Commit: 1b1d45f + 48 uncommitted file(s)
- Since: 1.1.01
- Deployed: server, client 2026-10-23
- Contents: 373 server+client mods, 45 client-only mods, 30 resource pack files, 16 shader pack files
- Payload: update from 1.1.01, config functional: 98 files, 8.2 MB (mods 11, kubejs 71, config 8, world_serverconfig 8)
- Notes: Vintage Delight, Veggies Delight, Fungi Delight ports, mooshroom breeding, Sky Structures, spawn and worldgen tuning; fix worlds failing to load
- Built with warnings:
  - 48 uncommitted change(s) in shipped folders (commit 1b1d45f + working tree)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 8: bullet is 484 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 14: bullet is 306 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 39: bullet is 404 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 59: bullet is 425 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 84: bullet is 437 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 105: bullet is 358 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 118: bullet is 497 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 132: bullet is 593 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 142: bullet is 453 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 147: bullet is 491 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 155: bullet is 386 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 173: bullet is 427 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 207: bullet is 325 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 221: bullet is 360 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 240: bullet is 458 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 246: bullet is 331 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 249: bullet is 484 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 254: bullet is 412 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 266: bullet is 316 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 272: bullet is 320 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 367: bullet is 362 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 394: bullet is 447 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 408: bullet is 726 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/1.1.01.md: line 425: bullet is 483 characters (over 300: split it or use a sub-bullet)

### Changes

Mods added (8):

- End's Delight 1.19.2-2.1 `ends_delight-1.19.2-2.1.jar` (both)
- fungidelight `backportedFungi-1.3-ce-19.2-01.jar` (both)
- Miner's Delight + `miners_delight-1.19.2-1.1.2.jar` (both)
- Ocean's Delight 1.0.2-1.19.2 `oceansdelight-1.0.2-1.19.2.jar` (both)
- Oceanic Delight 1.0.1 `oceanic_delight-1.0.1-forge-1.19.2.jar` (both)
- Sky Structures 1.0.0 `Sky Structures 1.0.0 - 1.19.2.jar` (both)
- Unusual Delight (Hostile Delight) `Hostile_Delight_0.2.2_1.19.2.jar` (both)
- vintagedelight `backportedVintage-0.1.6-ce-19.2-03.jar` (both)

Mods updated (3):

- creativeengineering: `creativeengineering-1.1.01.jar` -> `creativeengineering-1.1.02.jar`
- incubation_additions: `incubationAdditions-1.0.0.jar` -> `incubationAdditions-1.1.0.jar`
- veggiesdelight: `backportedVeggies-1.9.2-ce-19.2-01.jar` -> `backportedVeggies-1.9.2-ce-19.2-02.jar`

<details><summary>kubejs/: 37 added, 34 changed, 0 removed</summary>

*added (37)*

- `assets/creativeengineering/changelog/1.1.02.md`
- `client_scripts/jei_info.js`
- `data/creativeengineering/forge/biome_modifier/vintage_wild_ghost_peppers.json`
- `data/creativeengineering/moonlight/soft_fluids/carrot_juice.json`
- `data/creativeengineering/moonlight/soft_fluids/dandelion_juice.json`
- `data/creativeengineering/moonlight/soft_fluids/fermented_garlic_honey.json`
- `data/creativeengineering/moonlight/soft_fluids/ghostly_chili.json`
- `data/creativeengineering/moonlight/soft_fluids/nut_milk.json`
- `data/creativeengineering/moonlight/soft_fluids/oatmeal.json`
- `data/creativeengineering/moonlight/soft_fluids/pickle_soup.json`
- `data/creativeengineering/moonlight/soft_fluids/turnip_water.json`
- `data/creativeengineering/worldgen/configured_feature/wild/inky_cap_mushroom_colonies.json`
- `data/creativeengineering/worldgen/configured_feature/wild/morel_mushroom_colonies.json`
- `data/creativeengineering/worldgen/placed_feature/wild/rooted_dirt_blob.json`
- `data/creativeengineering/worldgen/placed_feature/wild/truffle_dirt_ore.json`
- `data/creativeengineering/worldgen/placed_feature/wild/mushrooms/` (18 files)
- `data/vintagedelight/worldgen/configured_feature/patch_salt.json`
- `generation_scripts/worldgen/mushroom_spawns.json`
- `server_scripts/worldgen/_biome_rules.js`
- `server_scripts/worldgen/mushroom_spawns.js`

*changed (34)*

- `assets/creativeengineering/lang/en_us.json`
- `client_scripts/namechanges.js`
- `client_scripts/tooltips.js`
- `data/vinery/worldgen/configured_feature/savanna_red_grape_bush.json`
- `data/vinery/worldgen/configured_feature/savanna_white_grape_bush.json`
- `data/vinery/worldgen/configured_feature/taiga_white_grape_bush.json`
- `data/vinery/worldgen/configured_feature/white_grape_bush.json`
- `generation_scripts/food/can_servings.json`
- `generation_scripts/food/can_types.json`
- `generation_scripts/food/food_types.json`
- `generation_scripts/stacks/stack_sizes.json`
- `generation_scripts/worldgen/biome_config.json`
- `generation_scripts/worldgen/mob_spawns.json`
- `generation_scripts/worldgen/wild_crops.json`
- `server_scripts/_lib/recipe_scan.js`
- `server_scripts/cooking/alcohol.js`
- `server_scripts/cooking/baking.js`
- `server_scripts/cooking/cooking.js`
- `server_scripts/cooking/mortar.js`
- `server_scripts/other/starter_kit.js`
- `server_scripts/tags/blocktags.js`
- `server_scripts/tags/cookingtags.js`
- `server_scripts/tags/item_physics_tags.js`
- `server_scripts/worldgen/mob_spawns.js`
- `server_scripts/worldgen/wild_crops.js`
- `startup_scripts/_lib/block_dict.js`
- `startup_scripts/_lib/item_dict.js`
- `startup_scripts/_lib/item_merges.js`
- `startup_scripts/_lib/removed_items.js`
- `startup_scripts/changes/transition_items.js`
- `startup_scripts/compost/compost_values.js`
- `startup_scripts/cooking/fluids.js`
- `startup_scripts/func/neoCraftHelper.js`
- `startup_scripts/items/misc_items.js`

</details>

config/: 2 added, 6 changed, 0 removed:

*added (2)*

- `incubation_additions-common.toml`
- `vintagedelight-common.toml`

*changed (6)*

- `creativeengineering-common.toml`
- `rare-ice.properties`
- `simplehats.json`
- `jei/ingredient-list-mod-sort-order.ini`
- `jei/recipe-category-sort-order.ini`
- `worldedit/worldedit.properties`

### Removals (from 1.1.01)

Delete on the server (3, also in removals_server.txt):

- `mods/backportedVeggies-1.9.2-ce-19.2-01.jar`
- `mods/creativeengineering-1.1.01.jar`
- `mods/incubationAdditions-1.0.0.jar`

Delete on the client (3, also in removals_client.txt):

- `mods/backportedVeggies-1.9.2-ce-19.2-01.jar`
- `mods/creativeengineering-1.1.01.jar`
- `mods/incubationAdditions-1.0.0.jar`

<!-- deploy:1.1.01 -->
## 1.1.01 - 2026-10-22 21:46

- Minecraft 1.19.2, Forge 43.3.9
- Commit: a0aeb14 + 105 uncommitted file(s)
- Since: 1.0.9
- Deployed: server, client 2026-10-22 22:39
- Contents: 365 server+client mods, 45 client-only mods, 30 resource pack files, 16 shader pack files
- Payload: update from 1.0.9, config functional: 245 files, 11.2 MB (mods 8, kubejs 208, config 16, defaultconfigs 5, world_serverconfig 8)
- Notes: 1.1.01: big changes, changelog implementation
- Built with warnings:
  - 105 uncommitted change(s) in shipped folders (commit a0aeb14 + working tree)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 7: bullet is 484 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 13: bullet is 306 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 38: bullet is 404 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 58: bullet is 425 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 83: bullet is 437 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 104: bullet is 358 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 117: bullet is 497 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 131: bullet is 593 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 141: bullet is 453 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 146: bullet is 491 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 154: bullet is 386 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 172: bullet is 427 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 206: bullet is 325 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 220: bullet is 360 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 239: bullet is 458 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 245: bullet is 331 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 248: bullet is 484 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 253: bullet is 412 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 265: bullet is 316 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 271: bullet is 320 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 366: bullet is 362 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 393: bullet is 447 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 407: bullet is 726 characters (over 300: split it or use a sub-bullet)
  - changelog lint, kubejs/assets/creativeengineering/changelog/unreleased.md: line 424: bullet is 483 characters (over 300: split it or use a sub-bullet)

### Changes

Mods added (4):

- baby_mobs `babyMobs-1.0.0.jar` (both)
- Carry cats! 2.5+mc1.19.2-forge `Carry Cats 2.5 1.19.2.jar` (both)
- creative_labels `creativeLabels-1.0.0.jar` (both)
- veggiesdelight `backportedVeggies-1.9.2-ce-19.2-01.jar` (both)

Mods updated (4):

- brewinandchewin: `backportedBrewin-4.5.0-ce-19.2-02.jar` -> `backportedBrewin-4.5.0-ce-19.2-03.jar`
- creativeengineering: `creativeengineering-1.0.9.jar` -> `creativeengineering-1.1.01.jar`
- more_mooblooms: `moreMooblooms-1.0.0.jar` -> `moreMooblooms-1.1.0.jar`
- vinery: `backportedVinery-1.5.5-ce-19.2-02.jar` -> `backportedVinery-1.5.5-ce-19.2-04.jar`

Mods removed (12):

- AE2 QoL Recipes `ae2qolrecipes-forge-1.18-1.20.1-1.3.0.jar` (was both)
- Bottled Air 1.19.2-2.3-fabric+forge+neo `bottledair-1.19.2-2.3.jar` (was both)
- Comfortable Campfires 1.1.2+1.19.2 `comfortable-campfires-1.1.2+1.19.2.jar` (was both)
- Copper Drops 1.1 - 1.19-1.21+ `CopperDrops-1.1.jar` (was both)
- Create Waystone Recipes 1.19 / 1.20 `Create_Waystone_Recipes_1.19_v2.jar` (was both)
- Create: Copper Splashing `Create_Copper_Splashing_v2.jar` (was both)
- Create: Easy Stone Generators 1.0.0 `create_generators-1.0.0-forge-1.19.2.jar` (was both)
- Fast Leaf Decay `FastLeafDecay-30.jar` (was both)
- Furnace Recycle 1.19.2-2.2-fabric+forge+neo `furnacerecycle-1.19.2-2.2.jar` (was both)
- Glowing Illagers 1.0.0 `glowingraidillagers-1.19.2-1.0.0.jar` (was both)
- Nametag Crafting 1.0+mod `name-tag-crafting-recipe-mod-1.0 (3).jar` (was both)
- Starter Kit 1.19.2-7.0-fabric+forge `starterkit-1.19.2-7.0.jar` (was both)

<details><summary>kubejs/: 148 added, 60 changed, 1 removed</summary>

*added (148)*

- `assets/cookingforblockheads/models/block/fridge_large_door_lower.json`
- `assets/cookingforblockheads/models/block/fridge_large_door_lower_flipped.json`
- `assets/cookingforblockheads/models/block/fridge_large_door_upper.json`
- `assets/cookingforblockheads/models/block/fridge_large_door_upper_flipped.json`
- `assets/cookingforblockheads/models/block/fridge_large_lower.json`
- `assets/cookingforblockheads/models/block/fridge_large_upper.json`
- `assets/creativeengineering/brewinandchewin/coaster/` (56 files)
- `assets/creativeengineering/changelog/1.1.01.md`
- `assets/creativeengineering/jei_world/block_growth/generated.json`
- `assets/creativeengineering/jei_world/block_growth/manual.json`
- `assets/creativeengineering/jei_world/budding/generated.json`
- `assets/creativeengineering/jei_world/concrete_hardening/manual.json`
- `assets/creativeengineering/jei_world/dyeing/generated.json`
- `assets/creativeengineering/jei_world/dyeing/manual.json`
- `assets/creativeengineering/jei_world/grass_drops/generated.json`
- `assets/creativeengineering/jei_world/jar_interaction/generated.json`
- `assets/creativeengineering/jei_world/jar_interaction/manual.json`
- `assets/creativeengineering/jei_world/jar_storage/generated.json`
- `assets/creativeengineering/jei_world/jar_storage/manual.json`
- `assets/creativeengineering/jei_world/knife_drops/generated.json`
- `assets/creativeengineering/jei_world/lava_generation/generated.json`
- `assets/creativeengineering/jei_world/lava_generation/manual.json`
- `assets/creativeengineering/jei_world/lightning/generated.json`
- `assets/creativeengineering/jei_world/lightning/manual.json`
- `assets/creativeengineering/jei_world/mob_bottling/manual.json`
- `assets/creativeengineering/jei_world/mob_transformation/manual.json`
- `assets/creativeengineering/jei_world/salt/manual.json`
- `assets/creativeengineering/jei_world/soaping/generated.json`
- `assets/creativeengineering/jei_world/soaping/manual.json`
- `assets/creativeengineering/jei_world/stripping/generated.json`
- `assets/creativeengineering/jei_world/waxing/generated.json`
- `assets/creativeengineering/jei_world/waxing/manual.json`
- `assets/creativeengineering/textures/item/mortar_and_pestle.png`
- `client_scripts/name_fixes.js`
- `data/creativeengineering/moonlight/soft_fluids/` (29 files)
- `data/minecraft/loot_tables/blocks/copper_ore.json`
- `data/minecraft/loot_tables/blocks/deepslate_copper_ore.json`
- `data/rusticdelight/worldgen/configured_feature/wild_bell_peppers_feature.json`
- `data/rusticdelight/worldgen/configured_feature/wild_coffee_feature.json`
- `data/rusticdelight/worldgen/configured_feature/wild_cotton_feature.json`
- `data/salt/loot_tables/cauldron_evaporation/salt_full.json`
- `data/upgrade_aquatic/worldgen/configured_feature/river_tree.json`
- `data/upgrade_aquatic/worldgen/placed_feature/trees_river.json`
- `generation_scripts/food/mortar_catalog.json`
- `generation_scripts/food/placed_food_slices.json`
- `generation_scripts/names/name_fixes.json`
- `server_scripts/cooking/milk_jar.js`
- `server_scripts/cooking/mortar.js`
- `server_scripts/cooking/salt.js`
- `server_scripts/loot/09_crop_drops.js`
- `server_scripts/other/backpack_skins.js`
- `server_scripts/other/creative_labels.js`
- `server_scripts/other/feature_ports.js`
- `server_scripts/other/item_merges.js`
- `server_scripts/other/jeed_providers.js`
- `server_scripts/other/starter_kit.js`
- `server_scripts/tags/feature_port_tags.js`
- `server_scripts/tags/jartags.js`
- `server_scripts/wood/removed_woods.js`
- `startup_scripts/_lib/item_merges.js`
- `startup_scripts/_lib/removed_woods.js`
- `startup_scripts/cooking/alcohol_drinks.js`
- `startup_scripts/cooking/baking_ingredients.js`
- `startup_scripts/cooking/fluids.js`
- `startup_scripts/cooking/food_values.js`

*changed (60)*

- `assets/creativeengineering/lang/en_us.json`
- `assets/displaydelight/lang/en_us.json`
- `client_scripts/jei_order.js`
- `client_scripts/jeichanges.js`
- `client_scripts/namechanges.js`
- `client_scripts/tooltips.js`
- `generation_scripts/food/can_servings.json`
- `generation_scripts/food/can_types.json`
- `generation_scripts/food/food_types.json`
- `generation_scripts/food/placeable.json`
- `generation_scripts/stacks/stack_sizes.json`
- `generation_scripts/worldgen/flower_features.json`
- `generation_scripts/worldgen/pool_config.json`
- `generation_scripts/worldgen/pool_tags.json`
- `generation_scripts/worldgen/wild_crops.json`
- `generation_scripts/worldgen/wild_flowers.json`
- `generation_scripts/worldgen/climate/minecraft__overworld.caves.json.gz`
- `generation_scripts/worldgen/climate/minecraft__overworld.json.gz`
- `generation_scripts/worldgen/climate/minecraft__the_end.json.gz`
- `generation_scripts/worldgen/climate/minecraft__the_nether.json.gz`
- `server_scripts/_lib/dump_all.js`
- `server_scripts/_lib/dump_gear.js`
- `server_scripts/_lib/recipe_scan.js`
- `server_scripts/cooking/alcohol.js`
- `server_scripts/cooking/baking.js`
- `server_scripts/cooking/canning.js`
- `server_scripts/cooking/cooking.js`
- `server_scripts/cooking/golden.js`
- `server_scripts/economy/trades.js`
- `server_scripts/economy/wandering_trades.js`
- `server_scripts/engineering/resource_blocks.js`
- `server_scripts/engineering/sample_syringe.js`
- `server_scripts/equipment/archery.js`
- `server_scripts/equipment/bullets.js`
- `server_scripts/loot/07_rules.js`
- `server_scripts/loot/08_leaf_apples.js`
- `server_scripts/magic/tool_effects.js`
- `server_scripts/other/misc_mods.js`
- `server_scripts/tags/blocktags.js`
- `server_scripts/tags/cookingtags.js`
- `server_scripts/tags/equipmenttags.js`
- `server_scripts/tags/fluidtags.js`
- `server_scripts/tags/item_physics_tags.js`
- `server_scripts/tags/placeabletags.js`
- `server_scripts/worldgen/wild_flowers.js`
- `startup_scripts/_lib/block_dict.js`
- `startup_scripts/_lib/fluid_dict.js`
- `startup_scripts/_lib/item_dict.js`
- `startup_scripts/_lib/removed_items.js`
- `startup_scripts/changes/transition_items.js`
- `startup_scripts/compost/compost_values.js`
- `startup_scripts/cooking/cornmeal.js`
- `startup_scripts/func/armor_effects.js`
- `startup_scripts/func/item_physics.js`
- `startup_scripts/func/neoCraftHelper.js`
- `startup_scripts/func/sample_syringe.js`
- `startup_scripts/func/tool_effects.js`
- `startup_scripts/items/cans.js`
- `startup_scripts/items/misc_items.js`
- `startup_scripts/magic/magic_resistance.js`

*removed (1)*

- `startup_scripts/func/config.js`

</details>

<details><summary>config/: 3 added, 13 changed, 13 removed</summary>

*added (3)*

- `baby_mobs-common.toml`
- `creative_labels-common.toml`
- `shouldercats.json`

*changed (13)*

- `/` (10 files)
- `jei/ingredient-list-mod-sort-order.ini`
- `jei/recipe-category-sort-order.ini`
- `worldedit/worldedit.properties`

*removed (13)*

- `bottledair.json5`
- `comfortable_campfires.json`
- `starterkit.json5`
- `starterkit/descriptions/Archer.txt`
- `starterkit/descriptions/Default.txt`
- `starterkit/descriptions/Engineer.txt`
- `starterkit/descriptions/Lumberjack.txt`
- `starterkit/descriptions/Witch.txt`
- `starterkit/kits/Default.txt`
- `starterkit/kits/Engineer.txt`
- `starterkit/kits/inactive/Archer.txt`
- `starterkit/kits/inactive/Lumberjack.txt`
- `starterkit/kits/inactive/Witch.txt`

</details>

defaultconfigs/: 4 added, 1 changed, 0 removed:

*added (4)*

- `create-server.toml`
- `solapplepie-server.toml`
- `sophisticatedbackpacks-server.toml`
- `stardew_fishing-server.toml`

*changed (1)*

- `unlitcampfire-server.toml`

### Removals (from 1.0.9)

Delete on the server (30, also in removals_server.txt):

- `config/bottledair.json5`
- `config/comfortable_campfires.json`
- `config/starterkit.json5`
- `config/starterkit/descriptions/Archer.txt`
- `config/starterkit/descriptions/Default.txt`
- `config/starterkit/descriptions/Engineer.txt`
- `config/starterkit/descriptions/Lumberjack.txt`
- `config/starterkit/descriptions/Witch.txt`
- `config/starterkit/kits/Default.txt`
- `config/starterkit/kits/Engineer.txt`
- `config/starterkit/kits/inactive/Archer.txt`
- `config/starterkit/kits/inactive/Lumberjack.txt`
- `config/starterkit/kits/inactive/Witch.txt`
- `kubejs/startup_scripts/func/config.js`
- `mods/CopperDrops-1.1.jar`
- `mods/Create_Copper_Splashing_v2.jar`
- `mods/Create_Waystone_Recipes_1.19_v2.jar`
- `mods/FastLeafDecay-30.jar`
- `mods/ae2qolrecipes-forge-1.18-1.20.1-1.3.0.jar`
- `mods/backportedBrewin-4.5.0-ce-19.2-02.jar`
- `mods/backportedVinery-1.5.5-ce-19.2-02.jar`
- `mods/bottledair-1.19.2-2.3.jar`
- `mods/comfortable-campfires-1.1.2+1.19.2.jar`
- `mods/create_generators-1.0.0-forge-1.19.2.jar`
- `mods/creativeengineering-1.0.9.jar`
- `mods/furnacerecycle-1.19.2-2.2.jar`
- `mods/glowingraidillagers-1.19.2-1.0.0.jar`
- `mods/moreMooblooms-1.0.0.jar`
- `mods/name-tag-crafting-recipe-mod-1.0 (3).jar`
- `mods/starterkit-1.19.2-7.0.jar`

Delete on the client (30, also in removals_client.txt):

- `config/bottledair.json5`
- `config/comfortable_campfires.json`
- `config/starterkit.json5`
- `config/starterkit/descriptions/Archer.txt`
- `config/starterkit/descriptions/Default.txt`
- `config/starterkit/descriptions/Engineer.txt`
- `config/starterkit/descriptions/Lumberjack.txt`
- `config/starterkit/descriptions/Witch.txt`
- `config/starterkit/kits/Default.txt`
- `config/starterkit/kits/Engineer.txt`
- `config/starterkit/kits/inactive/Archer.txt`
- `config/starterkit/kits/inactive/Lumberjack.txt`
- `config/starterkit/kits/inactive/Witch.txt`
- `kubejs/startup_scripts/func/config.js`
- `mods/CopperDrops-1.1.jar`
- `mods/Create_Copper_Splashing_v2.jar`
- `mods/Create_Waystone_Recipes_1.19_v2.jar`
- `mods/FastLeafDecay-30.jar`
- `mods/ae2qolrecipes-forge-1.18-1.20.1-1.3.0.jar`
- `mods/backportedBrewin-4.5.0-ce-19.2-02.jar`
- `mods/backportedVinery-1.5.5-ce-19.2-02.jar`
- `mods/bottledair-1.19.2-2.3.jar`
- `mods/comfortable-campfires-1.1.2+1.19.2.jar`
- `mods/create_generators-1.0.0-forge-1.19.2.jar`
- `mods/creativeengineering-1.0.9.jar`
- `mods/furnacerecycle-1.19.2-2.2.jar`
- `mods/glowingraidillagers-1.19.2-1.0.0.jar`
- `mods/moreMooblooms-1.0.0.jar`
- `mods/name-tag-crafting-recipe-mod-1.0 (3).jar`
- `mods/starterkit-1.19.2-7.0.jar`

<!-- deploy:1.0.9 -->
## 1.0.9 - 2026-10-19 15:54

- Minecraft 1.19.2, Forge 43.3.9
- Commit: bb67d68 + 37 uncommitted file(s)
- Since: 1.0.8
- Deployed: server, client 2026-10-19 15:54
- Contents: 373 server+client mods, 45 client-only mods, 30 resource pack files, 16 shader pack files
- Payload: update from 1.0.8, config functional: 35 files, 5.5 MB (mods 1, kubejs 34)
- Built with warnings:
  - pack/manifest.json is out of date with mods/: run tools/gen_pack_manifest.py and commit pack/
  - 37 uncommitted change(s) in shipped folders (commit bb67d68 + working tree)

### Changes

Mods updated (1):

- creativeengineering: `creativeengineering-1.0.8.jar` -> `creativeengineering-1.0.9.jar`

Mods removed (1):

- Rain should extinguish campfires 1.0-1.19.2-forge `rsec-1.0-1.19.2-forge.jar` (was both)

<details><summary>kubejs/: 8 added, 26 changed, 0 removed</summary>

*added (8)*

- `data/create_dd/worldgen/configured_feature/striated_eroded_overworld.json`
- `data/creativeengineering/forge/biome_modifier/nether_worldgen/scarlet_mountains_crimson.json`
- `data/minecraft/worldgen/noise_settings/large_biomes.json`
- `data/minecraft/worldgen/noise_settings/overworld.json`
- `data/terralith/worldgen/configured_feature/enchanted/enchanted_oak.json`
- `data/terralith/worldgen/configured_feature/flower/blue/flowers.json`
- `data/terralith/worldgen/configured_feature/flower/blue/nylium_disk.json`
- `generation_scripts/worldgen/climate/minecraft__overworld.caves.json.gz`

*changed (26)*

- `client_scripts/potion_buckets.js`
- `data/campsite_structures/worldgen/structure/armorer_campsite.json`
- `data/campsite_structures/worldgen/structure/butcher_campsite.json`
- `data/campsite_structures/worldgen/structure/cartographer_campsite.json`
- `data/campsite_structures/worldgen/structure/cleric_campsite.json`
- `data/campsite_structures/worldgen/structure/farmer_campsite.json`
- `data/campsite_structures/worldgen/structure/fisher_campsite.json`
- `generation_scripts/worldgen/biome_config.json`
- `generation_scripts/worldgen/biome_fits.json`
- `generation_scripts/worldgen/flower_features.json`
- `generation_scripts/worldgen/nether_block_swaps.json`
- `generation_scripts/worldgen/structure_tags.json`
- `generation_scripts/worldgen/climate/minecraft__overworld.json.gz`
- `server_scripts/_lib/dump_all.js`
- `server_scripts/_lib/dump_climate.js`
- `server_scripts/cooking/cooking.js`
- `server_scripts/equipment/tipped_arrows.js`
- `server_scripts/metal/metal_base_materials.js`
- `server_scripts/metal/misc_metal_crafts.js`
- `server_scripts/tags/equipmenttags.js`
- `server_scripts/wood/sawdust.js`
- `server_scripts/worldgen/terrain_adaptation.js`
- `startup_scripts/_lib/item_dict.js`
- `startup_scripts/func/armor_effects.js`
- `startup_scripts/func/potion_area.js`
- `startup_scripts/items/air_brake.js`

</details>

### Removals (from 1.0.8)

Delete on the server (2, also in removals_server.txt):

- `mods/creativeengineering-1.0.8.jar`
- `mods/rsec-1.0-1.19.2-forge.jar`

Delete on the client (2, also in removals_client.txt):

- `mods/creativeengineering-1.0.8.jar`
- `mods/rsec-1.0-1.19.2-forge.jar`

<!-- deploy:1.0.8 -->
## 1.0.8 - 2026-10-19 10:06

- Minecraft 1.19.2, Forge 43.3.9
- Commit: 2e8687f + 4 uncommitted file(s)
- Since: 1.0.7
- Deployed: server, client 2026-10-19 10:20
- Contents: 374 server+client mods, 45 client-only mods, 30 resource pack files, 16 shader pack files
- Payload: update from 1.0.7, config functional: 41 files, 5.5 MB (mods 3, kubejs 28, config 8, defaultconfigs 2)
- Notes: Restaged 2026-10-19 (replaces the 01:16 staging): patcherMod 1.0.8 rebuilt with the dedicated-server boot fix (Serene Seasons clock mixin split into server + client), flat worlds stay flat (RegistryLoaderPresetOverworldMixin), /ceplace templates lists per pack, /dumpstructuregen reads the protected placement fields (PlacementInfo); type/* structure tags are real tags so earth-fill pruning runs on villages; town companion villages 64-96 blocks out
- Built with warnings:
  - 4 uncommitted change(s) in shipped folders (commit 2e8687f + working tree)

### Changes

Mods updated (3):

- brewinandchewin: `BrewinAndChewin-1.19-2.0.jar` -> `backportedBrewin-4.5.0-ce-19.2-02.jar`
- creativeengineering: `creativeengineering-1.0.7.jar` -> `creativeengineering-1.0.8.jar`
- vinery: `backportedVinery-1.5.5-ce-19.2-01.jar` -> `backportedVinery-1.5.5-ce-19.2-02.jar`

<details><summary>kubejs/: 6 added, 22 changed, 1 removed</summary>

*added (6)*

- `assets/creativeengineering/textures/item/baking_sheet.png`
- `assets/creativeengineering/textures/item/cake_pan.png`
- `assets/creativeengineering/textures/item/cornmeal.png`
- `assets/creativeengineering/textures/item/pie_tin.png`
- `server_scripts/cooking/alcohol.js`
- `startup_scripts/cooking/cornmeal.js`

*changed (22)*

- `assets/creativeengineering/lang/en_us.json`
- `client_scripts/placeable_tooltip.js`
- `client_scripts/tooltips.js`
- `generation_scripts/food/food_types.json`
- `generation_scripts/food/placeable.json`
- `generation_scripts/stacks/stack_sizes.json`
- `generation_scripts/worldgen/biome_config.json`
- `generation_scripts/worldgen/meta_structures.json`
- `server_scripts/_lib/dump_structuregen.js`
- `server_scripts/cooking/baking.js`
- `server_scripts/cooking/cooking.js`
- `server_scripts/tags/blocktags.js`
- `server_scripts/tags/cookingtags.js`
- `server_scripts/tags/metaltags.js`
- `server_scripts/tags/placeabletags.js`
- `server_scripts/worldgen/structure_overrides.js`
- `startup_scripts/_lib/block_dict.js`
- `startup_scripts/_lib/fluid_dict.js`
- `startup_scripts/_lib/item_dict.js`
- `startup_scripts/changes/transition_items.js`
- `startup_scripts/cooking/bakeware.js`
- `startup_scripts/func/neoCraftHelper.js`

*removed (1)*

- `assets/cornmeal.png`

</details>

config/: 0 added, 8 changed, 0 removed:

*changed (8)*

- `brewinandchewin-common.toml`
- `creativeengineering-common.toml`
- `rare-ice.properties`
- `vinery-common.toml`
- `ftbquests/quests/chapters/progression.snbt`
- `jei/ingredient-list-mod-sort-order.ini`
- `jei/recipe-category-sort-order.ini`
- `worldedit/worldedit.properties`

defaultconfigs/: 0 added, 2 changed, 0 removed:

*changed (2)*

- `seasonhud-server.toml`
- `sereneseasons-server.toml`

### Removals (from 1.0.7)

Delete on the server (5, also in removals_server.txt):

- `kubejs/assets/cornmeal.png`
- `mods/BrewinAndChewin-1.19-2.0.jar`
- `mods/backportedBrewin-4.5.0-ce-19.2-01.jar`
- `mods/backportedVinery-1.5.5-ce-19.2-01.jar`
- `mods/creativeengineering-1.0.7.jar`

Delete on the client (5, also in removals_client.txt):

- `kubejs/assets/cornmeal.png`
- `mods/BrewinAndChewin-1.19-2.0.jar`
- `mods/backportedBrewin-4.5.0-ce-19.2-01.jar`
- `mods/backportedVinery-1.5.5-ce-19.2-01.jar`
- `mods/creativeengineering-1.0.7.jar`

<!-- deploy:1.0.7 -->
## 1.0.7 - 2026-10-18 19:29

- Minecraft 1.19.2, Forge 43.3.9
- Commit: 908e831 + 3 uncommitted file(s)
- Since: 1.0.6
- Deployed: server, client 2026-10-18 19:43
- Contents: 375 server+client mods, 45 client-only mods, 30 resource pack files, 16 shader pack files
- Payload: update from 1.0.6, config functional: 51 files, 15.0 MB (mods 6, kubejs 34, config 7, resourcepacks 2, vinery_upstream 2)
- Notes: hotfix: backportedVinery grass slab bonemeal crash with Immersive Weathering (fertile property)
- Built with warnings:
  - pack/manifest.json is out of date with mods/: run tools/gen_pack_manifest.py and commit pack/
  - 3 uncommitted change(s) in shipped folders (commit 908e831 + working tree)

### Changes

Mods added (2):

- Create : The Salt 1.1.0 `create_salt 1.19.2-1.1.0.jar` (both)
- Storage Labels 1.19.2-1.10 `labels-1.19.2-1.10.jar` (both)

Mods updated (3):

- creativeengineering: `creativeengineering-1.0.6.jar` -> `creativeengineering-1.0.7.jar`
- exposure: `exposureBackport-1.9.19-ce-19.2-03.jar` -> `exposureBackport-1.9.19-ce-19.2-04.jar`
- vinery: `letsdo-vinery-forge-1.3.10.jar` -> `backportedVinery-1.5.5-ce-19.2-01.jar`

Mods removed (1):

- [Let's Do] API  1.1.0b-forge `doapi-1.1.0b.jar` (was both)

Mods whose side changed (14):

- Async Locator `async-locator-forge-1.19.2-1.3.0.jar`: server -> both
- Block Runner `BlockRunner-v4.2.2-1.19.2-Forge.jar`: server -> both
- Cherished Items `CherishedItems-Forge-1.19.2-1.0.2.jar`: server -> both
- Chunky (Forge/NeoForge) `Chunky-1.3.38.jar`: server -> both
- Create: Fast SchematicCannon `CreateFastSchematicCannon-2.6.1-0.5.1i-forge-1.19.2.jar`: server -> both
- Create: Liquid Fuel `createliquidfuel-2.1.1-1.19.2.jar`: server -> both
- Death Knell `DeathKnell-Forge-1.19.2-6.0.3.jar`: server -> both
- Glowing Illagers `glowingraidillagers-1.19.2-1.0.0.jar`: server -> both
- Ice Prevents Crop Growth `icepreventscropgrowth-1.19.2-3.2.jar`: server -> both
- Lightman's Discord Integration `lightmansdiscord-1.19.2-0.2.0.3-server.jar`: server -> both
- Loading Protection `loadingprotection-1.0.2-forge-1.19.2.jar`: server -> both
- Rain should extinguish campfires `rsec-1.0-1.19.2-forge.jar`: server -> both
- Simple Backups `SimpleBackups-1.19.1-2.1.12.jar`: server -> both
- Tax Free Levels `TaxFreeLevels-1.4.23-forge-1.20.1.jar`: server -> both

<details><summary>kubejs/: 10 added, 24 changed, 0 removed</summary>

*added (10)*

- `assets/cornmeal.png`
- `assets/prepared_flesh.png`
- `client_scripts/jei_order.js`
- `server_scripts/cooking/baking.js`
- `server_scripts/tags/jei_order_tags.js`
- `startup_scripts/_lib/effect_dict.js`
- `startup_scripts/_lib/multiblock_dict.js`
- `startup_scripts/cooking/bakeware.js`
- `startup_scripts/func/jei_order.js`
- `startup_scripts/jei/order.js`

*changed (24)*

- `assets/creativeengineering/lang/en_us.json`
- `assets/minecraft/texts/splashes.txt`
- `client_scripts/fluid_jei.js`
- `data/upgrade_aquatic/worldgen/placed_feature/driftwood_beach.json`
- `data/upgrade_aquatic/worldgen/placed_feature/driftwood_extra.json`
- `data/upgrade_aquatic/worldgen/placed_feature/driftwood_river.json`
- `data/upgrade_aquatic/worldgen/placed_feature/driftwood_swamp.json`
- `generation_scripts/worldgen/biome_fits.json`
- `generation_scripts/worldgen/pool_config.json`
- `generation_scripts/worldgen/structure_tags.json`
- `generation_scripts/worldgen/climate/minecraft__overworld.json.gz`
- `generation_scripts/worldgen/climate/minecraft__the_end.json.gz`
- `generation_scripts/worldgen/climate/minecraft__the_nether.json.gz`
- `server_scripts/_lib/villager_trades_dump.js`
- `server_scripts/cooking/cooking.js`
- `server_scripts/engineering/fabric.js`
- `server_scripts/other/misc_mods.js`
- `server_scripts/tags/blocktags.js`
- `server_scripts/tags/cookingtags.js`
- `server_scripts/worldgen/earth_fill.js`
- `startup_scripts/_lib/block_dict.js`
- `startup_scripts/_lib/item_dict.js`
- `startup_scripts/compost/compost_values.js`
- `startup_scripts/func/neoCraftHelper.js`

</details>

config/: 2 added, 5 changed, 0 removed:

*added (2)*

- `brewinandchewin-common.toml`
- `vinery-common.toml`

*changed (5)*

- `creativeengineering-common.toml`
- `rare-ice.properties`
- `jei/ingredient-list-mod-sort-order.ini`
- `jei/recipe-category-sort-order.ini`
- `worldedit/worldedit.properties`

resourcepacks/: 2 added, 0 changed, 0 removed:

*added (2)*

- `Fancy Crops v1.2.zip`
- `Fancy_Beds-v4.2.zip`

vinery_upstream/: 2 added, 0 changed, 0 removed:

*added (2)*

- `letsdo-vinery-fabric-1.5.5.jar`
- `letsdo-vinery-forge-1.3.10.jar`

### Removals (from 1.0.6)

Delete on the server (4, also in removals_server.txt):

- `mods/creativeengineering-1.0.6.jar`
- `mods/doapi-1.1.0b.jar`
- `mods/exposureBackport-1.9.19-ce-19.2-03.jar`
- `mods/letsdo-vinery-forge-1.3.10.jar`

Delete on the client (4, also in removals_client.txt):

- `mods/creativeengineering-1.0.6.jar`
- `mods/doapi-1.1.0b.jar`
- `mods/exposureBackport-1.9.19-ce-19.2-03.jar`
- `mods/letsdo-vinery-forge-1.3.10.jar`

<!-- deploy:1.0.6 -->
## 1.0.6 - 2026-10-14 12:52

- Minecraft 1.19.2, Forge 43.3.9
- Commit: 52b2c63 + 111 uncommitted file(s)
- Since: 1.0.5
- Deployed: server, client 2026-10-14 13:01
- Contents: 373 server+client mods, 45 client-only mods, 28 resource pack files, 16 shader pack files
- Payload: update from 1.0.4, config functional: 1255 files, 23.2 MB (mods 28, client_mods 4, kubejs 1205, config 16, defaultconfigs 1, resourcepacks 1)
- Notes: 1.0.6: everything since the 1.0.4 deploy, folding in the undistributed 1.0.5 (nests mod, stack sizes, cans, mooblooms, seasons/snow line, mob spawns, wild flowers/crops) plus 23 new mods (painting packs, Witch Mobility, Unlit Campfire...). STRUCTURE TUNING IS INCOMPLETE in this release: structure_tuning 7.1-7.4 (groups, replacements, earth fill 7.3, locate 7.3.2, block swaps, CCC 2.3.4 port, new structure mods) ships mid-test, scratch phases 1-3 + M2 run, phases 4-10 pending, known open bugs listed in plan_1.0.6.md.
- Built with warnings:
  - 111 uncommitted change(s) in shipped folders (commit 52b2c63 + working tree)

### Changes

<details><summary>Mods added (23)</summary>

- Atmospheric Paintings Pack for FORGE and FABRIC 1.19.2 `FORGE_PaintingPack_1.19.2.jar` (both)
- Bottled Air 1.19.2-2.3-fabric+forge+neo `bottledair-1.19.2-2.3.jar` (both)
- Campsite Structures 1.0.3 `campsite_structures-1.19.2-FORGE-1.0.3.jar` (both)
- Cycle Paintings 1.19.2-3.5-fabric+forge+neo `cyclepaintings-1.19.2-3.5.jar` (both)
- Dark Paintings 13.1.5 `DarkPaintings-Forge-1.19.2-13.1.5.jar` (both)
- Dimensional Paintings 1.4.1 `Dimensional-Paintings-1.19.2-1.4.1.jar` (both)
- Firefly Bush  [1.18+1.21++ Backport] `fireflybush-1.19.2.jar` (both)
- Fortune on Netherite `fortune_on_netherite_1.1.0_forge_1.19.2.jar` (both)
- Just Enough Painting Previews (JEPP) `jepp-1.19.2-1.1.0.jar` (client)
- Lava Clear View `LavaClearView-1.19.2-forge-5.0.0.jar` (client)
- MC style paintings 1.19.2 v2. `MC style paintings 1.19.2 v2.jar` (both)
- Neko's Enchanted Books 1.19-2.0.3 `NekosEnchantedBooks-1.19-2.0.3.jar` (client)
- Rain should extinguish campfires 1.0-1.19.2-forge `rsec-1.0-1.19.2-forge.jar` (server)
- REBIRTH: Paintings 5.0.0 |Minecon Live Update|1.19.2| `REBIRTH Paintings 5.0.0 Backport 1.19.2.jar` (both)
- RestApi 0.7-1.19.2-forge `restApi - 0.7 - 1.19.2 - Forge.jar` (both)
- Sticky It! `sticky_it-1.2.1-forge-1.19.2.jar` (both)
- Subterrestrial 2.0.0-forge `subterrestrial-forge-1.19.2-2.0.0.jar` (both)
- The Splash Milk 1.4.0 `splash_milk-1.19.2-1.4.0.jar` (both)
- Too Many Paintings! 26.08.16-1.19-forge `toomanypaintings-26.08.16-1.19-forge.jar` (both)
- Underground Bunkers `UndergroundBunkers-1.0.4-1.19.2-1.20.4-forge.jar` (both)
- Unlit Campfire `unlitcampfire-forge-1.19-1.7.1.0.jar` (both)
- Volcanic Caverns 1.2.2 `volcanic_caverns-1.19.2-1.2.2.jar` (both)
- Witch Mobility [Forge & Fabric] witchmobility-1.3.2-1.19.2-FORGE `witchmobility-1.3.2-1.19.2.jar` (both)

</details>

Mods updated (1):

- creativeengineering: `creativeengineering-1.0.5.jar` -> `creativeengineering-1.0.6.jar`

Mods whose side changed (1):

- Breedable Killer Rabbit `breedablekillerrabbit-1.19.2-3.5.jar`: server -> both

<details><summary>kubejs/: 1086 added, 26 changed, 13 removed</summary>

*added (1086)*

- `assets/canned_goods/textures/items/` (9 files)
- `assets/creativeengineering/textures/item/` (25 files)
- `assets/eugene/lang/en_us.json`
- `assets/eugene/lang/zh_cn.json`
- `data/campsite_structures/forge/biome_modifier/armorer_campsite_biome_modifier.json`
- `data/campsite_structures/forge/biome_modifier/butcher_campsite_biome_modifier.json`
- `data/campsite_structures/forge/biome_modifier/cartographer_campsite_biome_modifier.json`
- `data/campsite_structures/forge/biome_modifier/cleric_campsite_biome_modifier.json`
- `data/campsite_structures/forge/biome_modifier/farmer_campsite_biome_modifier.json`
- `data/campsite_structures/forge/biome_modifier/fisher_campsite_biome_modifier.json`
- `data/campsite_structures/worldgen/structure/armorer_campsite.json`
- `data/campsite_structures/worldgen/structure/butcher_campsite.json`
- `data/campsite_structures/worldgen/structure/cartographer_campsite.json`
- `data/campsite_structures/worldgen/structure/cleric_campsite.json`
- `data/campsite_structures/worldgen/structure/farmer_campsite.json`
- `data/campsite_structures/worldgen/structure/fisher_campsite.json`
- `data/campsite_structures/worldgen/structure_set/armorer_campsite.json`
- `data/campsite_structures/worldgen/structure_set/butcher_campsite.json`
- `data/campsite_structures/worldgen/structure_set/cartographer_campsite.json`
- `data/campsite_structures/worldgen/structure_set/cleric_campsite.json`
- `data/campsite_structures/worldgen/structure_set/farmer_campsite.json`
- `data/campsite_structures/worldgen/structure_set/fisher_campsite.json`
- `data/campsite_structures/worldgen/template_pool/armorer_campsite.json`
- `data/campsite_structures/worldgen/template_pool/butcher_campsite.json`
- `data/campsite_structures/worldgen/template_pool/cartographer_campsite.json`
- `data/campsite_structures/worldgen/template_pool/cleric_campsite.json`
- `data/campsite_structures/worldgen/template_pool/farmer_campsite.json`
- `data/campsite_structures/worldgen/template_pool/fisher_campsite.json`
- `data/creativeengineering/paintings/alexsmobs/dog_poker.json`
- `data/creativeengineering/paintings/alexsmobs/dog_poker.png`
- `data/creativeengineering/paintings/alexsmobs/nft.json`
- `data/creativeengineering/paintings/alexsmobs/nft.png`
- `data/creativeengineering/paintings/buzzier_bees/candle.json`
- `data/creativeengineering/paintings/buzzier_bees/candle.png`
- `data/creativeengineering/paintings/cccbridge/funny_redrouters.json`
- `data/creativeengineering/paintings/cccbridge/funny_redrouters.png`
- `data/creativeengineering/paintings/clayworks/baked.json`
- `data/creativeengineering/paintings/clayworks/baked.png`
- `data/creativeengineering/paintings/create_things_and_misc/create_2022.json`
- `data/creativeengineering/paintings/create_things_and_misc/create_2022.png`
- `data/creativeengineering/paintings/darkpaintings/` (60 files)
- `data/creativeengineering/paintings/handcrafted/` (56 files)
- `data/creativeengineering/paintings/minecraft/` (60 files)
- `data/creativeengineering/paintings/minecraft_style_paintings/` (24 files)
- `data/creativeengineering/paintings/neapolitan/cone.json`
- `data/creativeengineering/paintings/neapolitan/cone.png`
- `data/creativeengineering/paintings/neapolitan/dawn.json`
- `data/creativeengineering/paintings/neapolitan/dawn.png`
- `data/creativeengineering/paintings/neapolitan/scream.json`
- `data/creativeengineering/paintings/neapolitan/scream.png`
- `data/creativeengineering/paintings/paintings_pack1/` (98 files)
- `data/creativeengineering/paintings/rebirth_paintings/` (500 files)
- `data/creativeengineering/paintings/supplementaries/bombs.json`
- `data/creativeengineering/paintings/supplementaries/bombs.png`
- `data/creativeengineering/paintings/toomanypaintings/` (130 files)
- `data/creativeengineering/paintings/upgrade_aquatic/sightless.json`
- `data/creativeengineering/paintings/upgrade_aquatic/sightless.png`
- `data/eugene/functions/` (11 files)
- `data/eugene/loot_tables/chests/carriage_chest.json`
- `data/eugene/loot_tables/chests/piglin_camp_chest.json`
- `data/eugene/loot_tables/chests/trader_camp_chest.json`
- `data/eugene/loot_tables/chests/undead_castle_chest.json`
- `data/eugene/loot_tables/chests/watch_tower_chest.json`
- `data/eugene/loot_tables/entities/pig_ranger.json`
- `data/eugene/predicates/chance_1.json`
- `data/eugene/predicates/ranger_spawn.json`
- `data/eugene/structures/` (16 files)
- `data/eugene/tags/worldgen/biome/has_structure/camp.json`
- `data/eugene/tags/worldgen/biome/has_structure/castle.json`
- `data/eugene/tags/worldgen/biome/has_structure/piglin_camp.json`
- `data/eugene/tags/worldgen/biome/has_structure/pillager_loot_carriage.json`
- `data/eugene/tags/worldgen/biome/has_structure/witch_wagon.json`
- `data/eugene/worldgen/structure/` (10 files)
- `data/eugene/worldgen/structure_set/camp.json`
- `data/eugene/worldgen/structure_set/castle.json`
- `data/eugene/worldgen/structure_set/piglin_camp.json`
- `data/eugene/worldgen/structure_set/pillager_loot_carriage.json`
- `data/eugene/worldgen/structure_set/witch_wagon.json`
- `data/eugene/worldgen/template_pool/` (14 files)
- `data/minecraft/structures/pillager_outpost/feature_tent1.nbt`
- `data/minecraft/structures/pillager_outpost/feature_tent2.nbt`
- `data/minecraft/tags/functions/load.json`
- `data/minecraft/tags/functions/tick.json`
- `generation_scripts/worldgen/meat_block_swaps.json`
- `generation_scripts/worldgen/nether_block_swaps.json`
- `server_scripts/_lib/dump_paintings.js`

*changed (26)*

- `client_scripts/namechanges.js`
- `generation_scripts/food/can_servings.json`
- `generation_scripts/food/can_types.json`
- `generation_scripts/food/food_types.json`
- `generation_scripts/worldgen/biome_config.json`
- `generation_scripts/worldgen/biome_fits.json`
- `generation_scripts/worldgen/meta_structures.json`
- `generation_scripts/worldgen/pool_config.json`
- `generation_scripts/worldgen/season_types.json`
- `generation_scripts/worldgen/structure_config.json`
- `generation_scripts/worldgen/structure_groups.json`
- `generation_scripts/worldgen/structure_tags.json`
- `generation_scripts/worldgen/climate/minecraft__overworld.json.gz`
- `generation_scripts/worldgen/climate/minecraft__the_end.json.gz`
- `generation_scripts/worldgen/climate/minecraft__the_nether.json.gz`
- `server_scripts/_lib/dump_all.js`
- `server_scripts/cooking/canning.js`
- `server_scripts/tags/cantags.js`
- `server_scripts/tags/seasontags.js`
- `server_scripts/worldgen/earth_fill.js`
- `server_scripts/worldgen/mob_spawns.js`
- `server_scripts/worldgen/structure_overrides.js`
- `server_scripts/worldgen/wild_crops.js`
- `server_scripts/worldgen/wild_flowers.js`
- `startup_scripts/_lib/item_dict.js`
- `startup_scripts/items/cans.js`

*removed (13)*

- `assets/` (11 files)
- `generation_scripts/worldgen/biome_merges.json`
- `server_scripts/worldgen/biome_merges.js`

</details>

config/: 3 added, 11 changed, 0 removed:

*added (3)*

- `bottledair.json5`
- `cyclepaintings.json5`
- `dimpaintings-common.toml`

*changed (11)*

- `betterdeserttemples-forge-1_19.toml`
- `betterjungletemples-forge-1_19_2.toml`
- `betterwitchhuts-forge-1_19.toml`
- `create_central_kitchen-common.toml`
- `creativeengineering-common.toml`
- `prettyrain.json5`
- `rare-ice.properties`
- `Advancedperipherals/world.toml`
- `jei/ingredient-list-mod-sort-order.ini`
- `jei/recipe-category-sort-order.ini`
- `worldedit/worldedit.properties`

defaultconfigs/: 1 added, 0 changed, 0 removed:

*added (1)*

- `unlitcampfire-server.toml`

### Removals (from 1.0.4)

Delete on the server (5, also in removals_server.txt):

- `kubejs/generation_scripts/worldgen/biome_merges.json`
- `kubejs/server_scripts/worldgen/biome_merges.js`
- `kubejs/startup_scripts/changes/item_properties.js`
- `mods/creativeengineering-1.0.4.jar`
- `mods/exposureBackport-1.9.19-ce-19.2-02.jar`

Delete on the client (5, also in removals_client.txt):

- `kubejs/generation_scripts/worldgen/biome_merges.json`
- `kubejs/server_scripts/worldgen/biome_merges.js`
- `kubejs/startup_scripts/changes/item_properties.js`
- `mods/creativeengineering-1.0.4.jar`
- `mods/exposureBackport-1.9.19-ce-19.2-02.jar`

<!-- deploy:1.0.5 -->
## 1.0.5 - 2026-10-11 20:42

- Minecraft 1.19.2, Forge 43.3.9
- Commit: 52b2c63 + 25 uncommitted file(s)
- Since: 1.0.4
- Contents: 353 server+client mods, 42 client-only mods, 28 resource pack files, 16 shader pack files
- Payload: update from 1.0.4, config functional: 146 files, 13.7 MB (mods 8, client_mods 1, kubejs 126, config 10, resourcepacks 1)
- Notes: 1.0.5: everything since the 1.0.4 deploy (nests mod, stack sizes, per-type cans, worldgen: meta structures, biome fits, terrain adaptation, wild flowers/crops, bee nests, mob spawns, season types; More Mooblooms; Cool Rain, Pretty Rain, MEED, Breedable Killer Rabbit)
- Built with warnings:
  - 25 uncommitted change(s) in shipped folders (commit 52b2c63 + working tree)

### Changes

Mods added (6):

- Breedable Killer Rabbit 1.19.2-3.5-fabric+forge `breedablekillerrabbit-1.19.2-3.5.jar` (server)
- Cool Rain Reforged 1.0.2 `coolrain-1.19.2-Forge-1.0.2.jar` (both)
- incubation_additions `incubationAdditions-1.0.0.jar` (both)
- Moderately Enough Effect Descriptions (MEED) MEED-1.19.2-7.1.1 (Ars & Relics Reupdate) `MEED-1.19.2-7.1.1.jar` (both)
- more_mooblooms `moreMooblooms-1.0.0.jar` (both)
- Pretty Rain 1.19.2 `Pretty Rain-1.19.2-Forge-1.1.1.jar` (client)

Mods updated (2):

- creativeengineering: `creativeengineering-1.0.4.jar` -> `creativeengineering-1.0.5.jar`
- exposure: `exposureBackport-1.9.19-ce-19.2-02.jar` -> `exposureBackport-1.9.19-ce-19.2-03.jar`

Mods whose side changed (1):

- Just Enough Effect Descriptions (JEED) `jeed-1.19.2-2.1.4.jar`: client -> both

<details><summary>kubejs/: 104 added, 22 changed, 1 removed</summary>

*added (104)*

- `assets/` (11 files)
- `client_scripts/placeable_tooltip.js`
- `data/creativeengineering/forge/biome_modifier/azaleabloom_lush_caves.json`
- `data/creativeengineering/forge/biome_modifier/moobloom_cows.json`
- `data/creativeengineering/worldgen/placed_feature/meta/flotilla_driftwood.json`
- `data/fruitsdelight/worldgen/configured_feature/blueberry_bush.json`
- `data/fruitsdelight/worldgen/configured_feature/cranberry_bush.json`
- `data/fruitsdelight/worldgen/configured_feature/lemon_tree.json`
- `data/geophilic_reforged/worldgen/configured_feature/grass/deciduous_forest.json`
- `data/geophilic_reforged/worldgen/configured_feature/grass/plains.json`
- `data/minecraft/worldgen/configured_feature/patch_berry_bush.json`
- `data/minecraft/worldgen/configured_feature/patch_melon.json`
- `data/minecraft/worldgen/configured_feature/patch_pumpkin.json`
- `data/more_mooblooms/moobloom_spawns/creativeengineering.json`
- `data/neapolitan/worldgen/configured_feature/patch_adzuki_sprouts.json`
- `data/neapolitan/worldgen/configured_feature/patch_strawberry_bush.json`
- `data/terralith/worldgen/configured_feature/alpha/flowers.json`
- `data/terralith/worldgen/configured_feature/alpha/flowers_2.json`
- `data/terralith/worldgen/configured_feature/birch/fallen_tree_base.json`
- `data/terralith/worldgen/configured_feature/brushland/grass.json`
- `data/terralith/worldgen/configured_feature/brushland/grass_extra.json`
- `data/terralith/worldgen/configured_feature/flower/blue/orchid.json`
- `data/terralith/worldgen/configured_feature/flower/white/flowers.json`
- `data/terralith/worldgen/configured_feature/highlands/patch_pumpkin.json`
- `data/terralith/worldgen/configured_feature/highlands/alpine/grass.json`
- `data/terralith/worldgen/configured_feature/highlands/alpine/grass_extra.json`
- `data/terralith/worldgen/configured_feature/jungle/patch_melon.json`
- `data/terralith/worldgen/configured_feature/plains/patch_grass.json`
- `data/terralith/worldgen/configured_feature/plains/patch_tall_grass.json`
- `data/terralith/worldgen/configured_feature/skylands/patch_grass.json`
- `data/terralith/worldgen/configured_feature/skylands/winter/patch_grass.json`
- `data/terralith/worldgen/placed_feature/birch/fallen_tree.json`
- `data/terralith/worldgen/placed_feature/birch/trees_forest.json`
- `data/terralith/worldgen/placed_feature/birch/trees_forest_negative.json`
- `data/terralith/worldgen/placed_feature/canyon/red_sandstone/scattered_palms.json`
- `data/terralith/worldgen/placed_feature/canyon/sandstone/scattered_palms.json`
- `data/terralith/worldgen/placed_feature/cherry/birch.json`
- `data/terralith/worldgen/placed_feature/cherry/birch_sparse.json`
- `data/terralith/worldgen/placed_feature/coastal/trees_hawaii.json`
- `data/terralith/worldgen/placed_feature/dark/patch_mushroom.json`
- `data/terralith/worldgen/placed_feature/dark/trees.json`
- `data/terralith/worldgen/placed_feature/desert/lush/grass.json`
- `data/terralith/worldgen/placed_feature/enchanted/shrooms.json`
- `data/terralith/worldgen/placed_feature/enchanted/shrooms_brown.json`
- `data/terralith/worldgen/placed_feature/enchanted/small_shrooms.json`
- `data/terralith/worldgen/placed_feature/enchanted/small_shrooms_brown.json`
- `data/terralith/worldgen/placed_feature/enchanted/trees.json`
- `data/terralith/worldgen/placed_feature/flower/blue/amethysts.json`
- `data/terralith/worldgen/placed_feature/flower/blue/orange_tulips.json`
- `data/terralith/worldgen/placed_feature/flower/blue/trees.json`
- `data/terralith/worldgen/placed_feature/grove/alpine/trees_tiny.json`
- `data/terralith/worldgen/placed_feature/grove/mid/trees_mid.json`
- `data/terralith/worldgen/placed_feature/grove/small/trees_small.json`
- `data/terralith/worldgen/placed_feature/grove/tall/trees_tall.json`
- `data/terralith/worldgen/placed_feature/grove/tiny/trees_tiny.json`
- `data/terralith/worldgen/placed_feature/highlands/temperate/trees_neg.json`
- `data/terralith/worldgen/placed_feature/highlands/temperate/trees_pos.json`
- `data/terralith/worldgen/placed_feature/jungle/mega_tree.json`
- `data/terralith/worldgen/placed_feature/jungle/mega_tree_2.json`
- `data/terralith/worldgen/placed_feature/jungle/vanilla/trees_jungle.json`
- `data/terralith/worldgen/placed_feature/savanna/baobabs.json`
- `data/terralith/worldgen/placed_feature/shrubland/cold/cone_trees.json`
- `data/terralith/worldgen/placed_feature/skylands/trees.json`
- `data/terralith/worldgen/placed_feature/skylands/summer/trees.json`
- `data/terralith/worldgen/placed_feature/swamp/orchid/flowers.json`
- `data/vinery/worldgen/configured_feature/red_grape_bush.json`
- `data/vinery/worldgen/configured_feature/savanna_red_grape_bush.json`
- `data/vinery/worldgen/configured_feature/savanna_white_grape_bush.json`
- `data/vinery/worldgen/configured_feature/taiga_red_grape_bush.json`
- `data/vinery/worldgen/configured_feature/taiga_white_grape_bush.json`
- `data/vinery/worldgen/configured_feature/white_grape_bush.json`
- `generation_scripts/food/can_types.json`
- `generation_scripts/food/placeable.json`
- `generation_scripts/stacks/stack_sizes.json`
- `generation_scripts/worldgen/bee_nests.json`
- `generation_scripts/worldgen/biome_fits.json`
- `generation_scripts/worldgen/flower_features.json`
- `generation_scripts/worldgen/meta_structures.json`
- `generation_scripts/worldgen/mob_spawns.json`
- `generation_scripts/worldgen/season_types.json`
- `generation_scripts/worldgen/wild_flowers.json`
- `server_scripts/_lib/dump_bee_nests.js`
- `server_scripts/_lib/dump_crop_growth.js`
- `server_scripts/_lib/dump_placeable.js`
- `server_scripts/_lib/dump_spawns.js`
- `server_scripts/tags/entitytags.js`
- `server_scripts/tags/placeabletags.js`
- `server_scripts/tags/seasontags.js`
- `server_scripts/worldgen/bee_nests.js`
- `server_scripts/worldgen/mob_spawns.js`
- `server_scripts/worldgen/terrain_adaptation.js`
- `server_scripts/worldgen/water_fill.js`
- `server_scripts/worldgen/wild_flowers.js`
- `startup_scripts/changes/stack_sizes.js`

*changed (22)*

- `data/creativeengineering/worldgen/configured_feature/wild/hamimelon.json`
- `generation_scripts/food/can_servings.json`
- `generation_scripts/food/food_types.json`
- `generation_scripts/worldgen/biome_config.json`
- `generation_scripts/worldgen/pool_config.json`
- `generation_scripts/worldgen/structure_config.json`
- `generation_scripts/worldgen/structure_groups.json`
- `generation_scripts/worldgen/structure_tags.json`
- `generation_scripts/worldgen/wild_crops.json`
- `generation_scripts/worldgen/climate/minecraft__overworld.json.gz`
- `generation_scripts/worldgen/climate/minecraft__the_end.json.gz`
- `generation_scripts/worldgen/climate/minecraft__the_nether.json.gz`
- `server_scripts/_lib/dump_all.js`
- `server_scripts/cooking/canning.js`
- `server_scripts/other/misc_mods.js`
- `server_scripts/tags/blocktags.js`
- `server_scripts/worldgen/structure_overrides.js`
- `startup_scripts/_lib/block_dict.js`
- `startup_scripts/_lib/item_dict.js`
- `startup_scripts/compost/compost_values.js`
- `startup_scripts/func/sample_syringe.js`
- `startup_scripts/items/cans.js`

*removed (1)*

- `startup_scripts/changes/item_properties.js`

</details>

config/: 3 added, 7 changed, 0 removed, 1 no longer shipped:

*added (3)*

- `breedablekillerrabbit.json5`
- `more_mooblooms-common.toml`
- `prettyrain.json5`

*changed (7)*

- `create_central_kitchen-common.toml`
- `creativeengineering-common.toml`
- `quark-common.toml`
- `rare-ice.properties`
- `jei/ingredient-list-mod-sort-order.ini`
- `jei/recipe-category-sort-order.ini`
- `worldedit/worldedit.properties`

*no longer shipped (player settings, left in place) (1)*

- `DistantHorizons.toml`

resourcepacks/: 1 added, 0 changed, 0 removed:

*added (1)*

- `SquirmingSilverfish [1.13 - 26.3]   (v2).zip`

### Removals (from 1.0.4)

Delete on the server (3, also in removals_server.txt):

- `kubejs/startup_scripts/changes/item_properties.js`
- `mods/creativeengineering-1.0.4.jar`
- `mods/exposureBackport-1.9.19-ce-19.2-02.jar`

Delete on the client (3, also in removals_client.txt):

- `kubejs/startup_scripts/changes/item_properties.js`
- `mods/creativeengineering-1.0.4.jar`
- `mods/exposureBackport-1.9.19-ce-19.2-02.jar`

<!-- deploy:1.0.4 -->
## 1.0.4 - 2026-10-04 13:54

- Minecraft 1.19.2, Forge 43.3.9
- Commit: 334c76b + 1 uncommitted file(s)
- Since: 1.0.3
- Deployed: server, client 2026-10-04 13:54
- Contents: 347 server+client mods, 42 client-only mods, 27 resource pack files, 16 shader pack files
- Payload: update from 1.0.3, config functional: 398 files, 12.8 MB (mods 6, kubejs 377, config 15)
- Notes: 1.0.4: Exposure Extras camera bags (dyeable) + join-kick/refmap fixes, crop parity + hoe harvest areas, wild crop placement, canned golem dye, Display Delight icons, Wandering Trader/Winemaker rework, earth fill + IPO + driftwood + banks worldgen, perf throttles for Quark/Serene Seasons/Create Gravity/Fruits Delight/horse armor, Vinery barrel stacking, loot (Golden Food book removed, Lootr fixed containers), 4 new mods, Dimensional Gravity removed
- Built with warnings:
  - 1 uncommitted change(s) in shipped folders (commit 334c76b + working tree)

### Changes

Mods added (4):

- Blue Flame Burning 5 `blueflame-1.19.2-0.1.0.2.jar` (both)
- Fruits Delight `fruitsdelight-0.5.11.jar` (both)
- Improved Pillager Outpost 5 `ImprovedPillagerOutpost-v5.jar` (both)
- Just a Well 1.0.0 `well-1.19.2-1.0.0.jar` (both)

Mods updated (2):

- creativeengineering: `creativeengineering-1.0.3.jar` -> `creativeengineering-1.0.4.jar`
- exposure: `exposureBackport-1.9.19-ce-19.2-01.jar` -> `exposureBackport-1.9.19-ce-19.2-02.jar`

Mods removed (1):

- Dimensional Gravity `Dimensional Gravity 1.0.1 - 1.19.2.jar` (was both)

<details><summary>kubejs/: 301 added, 76 changed, 0 removed</summary>

*added (301)*

- `assets/dyable.png`
- `assets/leatheroutline.png`
- `assets/creativeengineering/textures/entity/canned_golem/` (15 files)
- `assets/displaydelight/models/block/df_cactus_soup.json`
- `assets/displaydelight/models/block/lm_pufferfish_broth.json`
- `assets/displaydelight/models/block/pumpkin_soup.json`
- `assets/displaydelight/models/item/` (89 files)
- `data/ancient_enchantment_temple/loot_tables/chests/fixed/55d6fe4433.json`
- `data/animal_barn/loot_tables/chests/fixed/346e177d20.json`
- `data/animal_barn/loot_tables/chests/fixed/3639e1f658.json`
- `data/animal_barn/loot_tables/chests/fixed/76f93e87de.json`
- `data/animal_barn/loot_tables/chests/fixed/c328cc64f4.json`
- `data/animal_barn/loot_tables/chests/fixed/df216b2369.json`
- `data/animal_barn/loot_tables/chests/fixed/ee30b37967.json`
- `data/antiquetradingship/loot_tables/chests/fixed/` (22 files)
- `data/bighorsestable/loot_tables/chests/fixed/01a2b6c5b7.json`
- `data/bighorsestable/loot_tables/chests/fixed/18ccb86b19.json`
- `data/bighorsestable/loot_tables/chests/fixed/1f8543df4e.json`
- `data/bighorsestable/loot_tables/chests/fixed/6b30f5527e.json`
- `data/bighorsestable/loot_tables/chests/fixed/c8ef58641f.json`
- `data/bighorsestable/loot_tables/chests/fixed/ed1a64f478.json`
- `data/creativeengineering/forge/biome_modifier/driftwood_land_beach.json`
- `data/creativeengineering/forge/biome_modifier/driftwood_land_extra.json`
- `data/creativeengineering/forge/biome_modifier/driftwood_land_swamp.json`
- `data/creativeengineering/worldgen/configured_feature/wild/beetroots.json`
- `data/creativeengineering/worldgen/configured_feature/wild/brown_mushroom_colonies.json`
- `data/creativeengineering/worldgen/configured_feature/wild/cabbages.json`
- `data/creativeengineering/worldgen/configured_feature/wild/hamimelon.json`
- `data/creativeengineering/worldgen/configured_feature/wild/red_mushroom_colonies.json`
- `data/creativeengineering/worldgen/configured_feature/wild/rubber_tree.json`
- `data/creativeengineering/worldgen/placed_feature/driftwood_land/beach.json`
- `data/creativeengineering/worldgen/placed_feature/driftwood_land/extra.json`
- `data/creativeengineering/worldgen/placed_feature/driftwood_land/swamp.json`
- `data/creativeengineering/worldgen/placed_feature/wild/` (11 files)
- `data/desert_village_temple/loot_tables/chests/fixed/1d30e06aa9.json`
- `data/desert_village_temple/loot_tables/chests/fixed/70abde37ea.json`
- `data/desert_village_temple/loot_tables/chests/fixed/799090db68.json`
- `data/desert_village_temple/loot_tables/chests/fixed/8ceac6a077.json`
- `data/desert_village_temple/loot_tables/chests/fixed/a415bd50d9.json`
- `data/desert_village_temple/loot_tables/chests/fixed/f3bdf01ab8.json`
- `data/desert_watchtower/loot_tables/chests/fixed/2ca75e3c4d.json`
- `data/forest_ruins/loot_tables/chests/fixed/62dc2f051e.json`
- `data/forest_ruins/loot_tables/chests/fixed/9952d57750.json`
- `data/forest_ruins/loot_tables/chests/fixed/d1eed4af72.json`
- `data/forest_watchtower/loot_tables/chests/fixed/85432f6caa.json`
- `data/forest_watchtower/loot_tables/chests/fixed/e7cdc49063.json`
- `data/forgotten_church/loot_tables/chests/fixed/46779e895a.json`
- `data/forgotten_church/loot_tables/chests/fixed/76668b036a.json`
- `data/gothic_church/loot_tables/chests/fixed/22960186d8.json`
- `data/gothic_church/loot_tables/chests/fixed/7ebc591a05.json`
- `data/illager_siege_weapons/loot_tables/chests/fixed/5757e9f7bf.json`
- `data/illager_viking_longship/loot_tables/chests/fixed/4c461f6c6a.json`
- `data/illagerwarship/loot_tables/chests/fixed/` (11 files)
- `data/ipo/structures/pillager_outpost/base_plate.nbt`
- `data/ipo/worldgen/template_pool/pillager_outpost/top_variants.json`
- `data/ipo/worldgen/template_pool/pillager_outpost/top_variants_damaged.json`
- `data/ipo/worldgen/template_pool/pillager_outpost/top_variants_overgrown.json`
- `data/ipo/worldgen/template_pool/pillager_outpost/top_variants_overgrown_damaged.json`
- `data/ipo/worldgen/template_pool/pillager_outpost/towers.json`
- `data/llama_stable/loot_tables/chests/fixed/bc4f7a2ef4.json`
- `data/minecraft/structures/pillager_outpost/base_plate.nbt`
- `data/minecraft/worldgen/template_pool/pillager_outpost/base_plates.json`
- `data/mini_clock_tower/loot_tables/chests/fixed/f922b639fd.json`
- `data/mysticrift_pillagers_towers_aris/loot_tables/chests/fixed/` (23 files)
- `data/oldvillagerstatue/loot_tables/chests/fixed/20693cf08a.json`
- `data/plains_villager_tents/loot_tables/chests/fixed/8f3056188d.json`
- `data/plains_villager_tents/loot_tables/chests/fixed/b49b524504.json`
- `data/saloon/loot_tables/chests/fixed/` (14 files)
- `data/small_viking_villager_house/loot_tables/chests/fixed/d6a8a7d110.json`
- `data/small_viking_villager_house/loot_tables/chests/fixed/e675137442.json`
- `data/small_villager_greenhouse/loot_tables/chests/fixed/120d23465a.json`
- `data/smallhorsestable/loot_tables/chests/fixed/6d452ae496.json`
- `data/smallhorsestable/loot_tables/chests/fixed/e91b103738.json`
- `data/snowy_tents/loot_tables/chests/fixed/0856ca91df.json`
- `data/snowy_tents/loot_tables/chests/fixed/7665f2ac77.json`
- `data/upgrade_aquatic/worldgen/placed_feature/driftwood_beach.json`
- `data/upgrade_aquatic/worldgen/placed_feature/driftwood_extra.json`
- `data/upgrade_aquatic/worldgen/placed_feature/driftwood_ocean.json`
- `data/upgrade_aquatic/worldgen/placed_feature/driftwood_river.json`
- `data/upgrade_aquatic/worldgen/placed_feature/driftwood_swamp.json`
- `data/villager_archer_camp/loot_tables/chests/fixed/8b21ddcb7f.json`
- `data/villager_butcher_house/loot_tables/chests/fixed/09fc8e99e5.json`
- `data/villager_butcher_house/loot_tables/chests/fixed/94920ed781.json`
- `data/villager_cartographer_house/loot_tables/chests/fixed/c610fb2dc6.json`
- `data/villager_circus_tent/loot_tables/chests/fixed/5afa0421bc.json`
- `data/villager_circus_tent/loot_tables/chests/fixed/87198d005e.json`
- `data/villager_cleric_house/loot_tables/chests/fixed/b50fc670ad.json`
- `data/villager_country_house/loot_tables/chests/fixed/0acd0b4993.json`
- `data/villager_country_house/loot_tables/chests/fixed/6ef82b7be1.json`
- `data/villager_country_house/loot_tables/chests/fixed/7fb77f72bf.json`
- `data/villager_country_house/loot_tables/chests/fixed/9572f885c2.json`
- `data/villager_farmer_house/loot_tables/chests/fixed/69db62953d.json`
- `data/villager_farmer_house/loot_tables/chests/fixed/6d9792742d.json`
- `data/villager_farmer_house/loot_tables/chests/fixed/752ac63222.json`
- `data/villager_fish_shop/loot_tables/chests/fixed/110911a70f.json`
- `data/villager_fish_shop/loot_tables/chests/fixed/161c4cd512.json`
- `data/villager_fishermans_hut/loot_tables/chests/fixed/018b921ab0.json`
- `data/villager_fishermans_hut/loot_tables/chests/fixed/47d7750151.json`
- `data/villager_fishermans_hut/loot_tables/chests/fixed/a15c906c2d.json`
- `data/villager_fishermans_hut/loot_tables/chests/fixed/a8f937c914.json`
- `data/villager_fletcher_house/loot_tables/chests/fixed/588ebff9b4.json`
- `data/villager_forge/loot_tables/chests/fixed/50834b4402.json`
- `data/villager_forge/loot_tables/chests/fixed/c240b7e40a.json`
- `data/villager_rafts/loot_tables/chests/fixed/07f6f1903c.json`
- `data/villager_rafts/loot_tables/chests/fixed/540848abac.json`
- `data/villager_rafts/loot_tables/chests/fixed/7b1027d4d0.json`
- `data/villager_rafts/loot_tables/chests/fixed/9cd6548b25.json`
- `data/villager_rafts/loot_tables/chests/fixed/9f0d58b7d7.json`
- `data/villager_rafts/loot_tables/chests/fixed/da5f8ab305.json`
- `data/villager_rafts/loot_tables/chests/fixed/e403a43512.json`
- `data/villager_tannery/loot_tables/chests/fixed/40d7ed31f9.json`
- `data/villager_windmill/loot_tables/chests/fixed/9c743ef286.json`
- `data/villager_windmill/loot_tables/chests/fixed/a03487dc71.json`
- `data/watchtower_building/loot_tables/chests/fixed/06161c8193.json`
- `data/watchtower_building/loot_tables/chests/fixed/7f048c032e.json`
- `generation_scripts/worldgen/wild_crops.json`
- `server_scripts/_lib/dump_stacks.js`
- `server_scripts/economy/wandering_trades.js`
- `server_scripts/loot/08_leaf_apples.js`
- `server_scripts/tags/tradetags.js`
- `server_scripts/worldgen/earth_fill.js`
- `server_scripts/worldgen/wild_crops.js`
- `startup_scripts/func/trade_helper.js`

*changed (76)*

- `data/ancient_enchantment_temple/structures/jungle_overgrown_temple.nbt`
- `data/animal_barn/structures/barn.nbt`
- `data/antiquetradingship/structures/shipo.nbt`
- `data/bighorsestable/structures/big_horsestable.nbt`
- `data/desert_village_temple/structures/villager_desert_temple.nbt`
- `data/desert_watchtower/structures/desert_watch_tower.nbt`
- `data/forest_ruins/structures/ruin_1.nbt`
- `data/forest_ruins/structures/ruin_4.nbt`
- `data/forest_ruins/structures/ruin_6.nbt`
- `data/forest_watchtower/structures/forest_watchtower.nbt`
- `data/forgotten_church/structures/church_ruin.nbt`
- `data/gothic_church/structures/church.nbt`
- `data/illager_siege_weapons/structures/siegetower.nbt`
- `data/illager_viking_longship/structures/longship_modded.nbt`
- `data/illagerwarship/structures/illager-warship.nbt`
- `data/llama_stable/structures/llama_stable.nbt`
- `data/mini_clock_tower/structures/mini_clock_tower.nbt`
- `data/mysticrift_pillagers_towers_aris/structures/acacia_pillager_tower_new.nbt`
- `data/mysticrift_pillagers_towers_aris/structures/birch_pillager_tower_new.nbt`
- `data/mysticrift_pillagers_towers_aris/structures/cherry_pillager_tower_new.nbt`
- `data/mysticrift_pillagers_towers_aris/structures/desert_pillager_tower_new.nbt`
- `data/mysticrift_pillagers_towers_aris/structures/jungle_pillager_tower.nbt`
- `data/mysticrift_pillagers_towers_aris/structures/mangrove_pillager_tower_new.nbt`
- `data/mysticrift_pillagers_towers_aris/structures/oak_wood_pillager_tower_new.nbt`
- `data/oldvillagerstatue/structures/oldvillagerstatue.nbt`
- `data/plains_villager_tents/structures/villager_plains_tent.nbt`
- `data/saloon/structures/saloon.nbt`
- `data/small_viking_villager_house/structures/villagervikinghouse.nbt`
- `data/small_villager_greenhouse/structures/smallvillagergreenhouse.nbt`
- `data/smallhorsestable/structures/horsestable.nbt`
- `data/snowy_tents/structures/snowy-tent.nbt`
- `data/villager_archer_camp/structures/villagerarchercamp.nbt`
- `data/villager_butcher_house/structures/butcher.nbt`
- `data/villager_cartographer_house/structures/carto.nbt`
- `data/villager_circus_tent/structures/circus_tent.nbt`
- `data/villager_cleric_house/structures/villagerclerichouse.nbt`
- `data/villager_country_house/structures/country_house.nbt`
- `data/villager_farmer_house/structures/farmer_house.nbt`
- `data/villager_fish_shop/structures/smallfishinshop.nbt`
- `data/villager_fishermans_hut/structures/villagerfisherman.nbt`
- `data/villager_fletcher_house/structures/villager_archery_house.nbt`
- `data/villager_forge/structures/villager-forge.nbt`
- `data/villager_rafts/structures/raft1.nbt`
- `data/villager_rafts/structures/raft2.nbt`
- `data/villager_rafts/structures/raft3.nbt`
- `data/villager_tannery/structures/villager_tannery.nbt`
- `data/villager_windmill/structures/windmill.nbt`
- `data/watchtower_building/structures/a_wt_r3_4p.nbt`
- `data/watchtower_building/structures/ab_watchtower_big_tower.nbt`
- `data/watchtower_building/structures/ab_watchtower_small_tower.nbt`
- `data/watchtower_building/structures/fr_watchtower_big_tower.nbt`
- `data/watchtower_building/structures/fr_watchtower_small_tower.nbt`
- `generation_scripts/food/food_types.json`
- `generation_scripts/worldgen/biome_config.json`
- `generation_scripts/worldgen/pool_config.json`
- `generation_scripts/worldgen/pool_tags.json`
- `generation_scripts/worldgen/structure_groups.json`
- `generation_scripts/worldgen/structure_tags.json`
- `generation_scripts/worldgen/climate/minecraft__overworld.json.gz`
- `generation_scripts/worldgen/climate/minecraft__the_end.json.gz`
- `generation_scripts/worldgen/climate/minecraft__the_nether.json.gz`
- `server_scripts/_lib/dump_all.js`
- `server_scripts/_lib/dump_food.js`
- `server_scripts/_lib/villager_trades_dump.js`
- `server_scripts/engineering/dust.js`
- `server_scripts/equipment/camera_bag.js`
- `server_scripts/loot/07_rules.js`
- `server_scripts/loot/loot_config.json`
- `server_scripts/loot/loot_index.json`
- `server_scripts/magic/armor_effects.js`
- `server_scripts/tags/blocktags.js`
- `server_scripts/tags/equipmenttags.js`
- `server_scripts/worldgen/structure_overrides.js`
- `startup_scripts/_lib/item_dict.js`
- `startup_scripts/compost/compost_values.js`
- `startup_scripts/func/armor_effects.js`

</details>

config/: 4 added, 11 changed, 0 removed, 1 no longer shipped:

*added (4)*

- `exposure_extras-common.toml`
- `fruitsdelight-common.toml`
- `starterkit/descriptions/Engineer.txt`
- `starterkit/kits/Engineer.txt`

*changed (11)*

- `DistantHorizons.toml`
- `alexsmobs.toml`
- `create_central_kitchen-common.toml`
- `creativeengineering-common.toml`
- `everycomp-wood_types.toml`
- `quark-common.toml`
- `rare-ice.properties`
- `jei/ingredient-list-mod-sort-order.ini`
- `jei/recipe-category-sort-order.ini`
- `vinery/config.json5`
- `worldedit/worldedit.properties`

*no longer shipped (player settings, left in place) (1)*

- `trashslot-common.toml`

### Removals (from 1.0.3)

Delete on the server (3, also in removals_server.txt):

- `mods/Dimensional Gravity 1.0.1 - 1.19.2.jar`
- `mods/creativeengineering-1.0.3.jar`
- `mods/exposureBackport-1.9.19-ce-19.2-01.jar`

Delete on the client (3, also in removals_client.txt):

- `mods/Dimensional Gravity 1.0.1 - 1.19.2.jar`
- `mods/creativeengineering-1.0.3.jar`
- `mods/exposureBackport-1.9.19-ce-19.2-01.jar`

<!-- deploy:1.0.3 -->
## 1.0.3 - 2026-10-02 15:41

- Minecraft 1.19.2, Forge 43.3.9
- Commit: ffdda7e + 11 uncommitted file(s)
- Since: 1.0.2
- Deployed: server, client 2026-10-02 15:55
- Contents: 344 server+client mods, 42 client-only mods, 27 resource pack files, 16 shader pack files
- Payload: update from 1.0.1, config functional: 105 files, 10.4 MB (mods 10, kubejs 76, config 11, server 8)
- Notes: server catch-up from 1.0.1 (crash fixes, JFR launch scripts) + 1.0.3: exposure backport, camera bags, Vinery JEI, food mods, trash slot, join protection, LC + Cloud Storage map trades via Async Locator; config functional
- Built with warnings:
  - 11 uncommitted change(s) in shipped folders (commit ffdda7e + working tree)

### Changes

Mods added (4):

- Corn Delight[Forge] 1.0.3-1.19.2 `corn_delight-1.0.3-1.19.2.jar` (both)
- Farmer's Respite 1.19-2.0 `FarmersRespite-1.19-2.0.jar` (both)
- More Delight (Forge & Neoforge) 25.07.28-1.19-forge `moredelight-25.07.28-1.19-forge.jar` (both)
- Mysterious Mountain Lib 1.2.3-1.19.2 `mysterious_mountain_lib-1.2.3-1.19.2.jar` (both)

Mods updated (2):

- creativeengineering: `creativeengineering-1.0.2.jar` -> `creativeengineering-1.0.3.jar`
- exposure: `exposure-1.19.2-1.6.0-forge.jar` -> `exposureBackport-1.9.19-ce-19.2-01.jar`

<details><summary>kubejs/: 35 added, 16 changed, 235 removed</summary>

*added (35)*

- `assets/creativeengineering/blockstates/beef_culture_block.json`
- `assets/creativeengineering/blockstates/cod_culture_block.json`
- `assets/creativeengineering/blockstates/mutton_culture_block.json`
- `assets/creativeengineering/blockstates/pork_culture_block.json`
- `assets/creativeengineering/blockstates/poultry_culture_block.json`
- `assets/creativeengineering/blockstates/rabbit_culture_block.json`
- `assets/creativeengineering/blockstates/salmon_culture_block.json`
- `assets/creativeengineering/models/block/beef_culture_block.json`
- `assets/creativeengineering/models/block/cod_culture_block.json`
- `assets/creativeengineering/models/block/mutton_culture_block.json`
- `assets/creativeengineering/models/block/pork_culture_block.json`
- `assets/creativeengineering/models/block/poultry_culture_block.json`
- `assets/creativeengineering/models/block/rabbit_culture_block.json`
- `assets/creativeengineering/models/block/salmon_culture_block.json`
- `assets/creativeengineering/models/item/beef_culture_block.json`
- `assets/creativeengineering/models/item/cod_culture_block.json`
- `assets/creativeengineering/models/item/mutton_culture_block.json`
- `assets/creativeengineering/models/item/pork_culture_block.json`
- `assets/creativeengineering/models/item/poultry_culture_block.json`
- `assets/creativeengineering/models/item/rabbit_culture_block.json`
- `assets/creativeengineering/models/item/salmon_culture_block.json`
- `assets/creativeengineering/textures/block/culture_block/beef_culture_block.png`
- `assets/creativeengineering/textures/block/culture_block/cod_culture_block.png`
- `assets/creativeengineering/textures/block/culture_block/mutton_culture_block.png`
- `assets/creativeengineering/textures/block/culture_block/pork_culture_block.png`
- `assets/creativeengineering/textures/block/culture_block/poultry_culture_block.png`
- `assets/creativeengineering/textures/block/culture_block/rabbit_culture_block.png`
- `assets/creativeengineering/textures/block/culture_block/salmon_culture_block.png`
- `assets/displaydelight/lang/en_us.json`
- `generation_scripts/worldgen/climate/minecraft__overworld.json.gz`
- `generation_scripts/worldgen/climate/minecraft__the_end.json.gz`
- `generation_scripts/worldgen/climate/minecraft__the_nether.json.gz`
- `server_scripts/_lib/dump_crafting_audit.js`
- `server_scripts/_lib/dump_names.js`
- `server_scripts/equipment/camera_bag.js`

*changed (16)*

- `client_scripts/namechanges.js`
- `client_scripts/tooltips.js`
- `generation_scripts/worldgen/biome_config.json`
- `generation_scripts/worldgen/pool_config.json`
- `server_scripts/_lib/dump_all.js`
- `server_scripts/_lib/dump_climate.js`
- `server_scripts/cooking/canning.js`
- `server_scripts/cooking/cultivated_meat.js`
- `server_scripts/tags/blocktags.js`
- `server_scripts/tags/equipmenttags.js`
- `server_scripts/tags/storageblocktags.js`
- `server_scripts/worldgen/structure_overrides.js`
- `startup_scripts/_lib/item_dict.js`
- `startup_scripts/func/neoCraftHelper.js`
- `startup_scripts/items/cultures.js`
- `startup_scripts/magic/magic_resistance.js`

*removed (235)*

- `README.txt`
- `exported/worldgen/climate/minecraft__overworld.json`
- `exported/worldgen/climate/minecraft__the_end.json`
- `exported/worldgen/climate/minecraft__the_nether.json`
- `generation_scripts/sawmill.js`
- `generation_scripts/recipes/sawmill/` (211 files)
- `generation_scripts/worldgen/` (9 files)
- `recipes/food/bonemeal_broth.json`
- `recipes/recycle/sawmill_recycle_door.json`
- `recipes/recycle/sawmill_recycle_slab.json`
- `recipes/recycle/sawmill_recycle_stairs.json`
- `server_scripts/loot/README.md`
- `server_scripts/loot/loot_census.md`
- `startup_scripts/todo/create_ie_dict_additions.txt`
- `startup_scripts/todo/not_in_dict.txt`
- `startup_scripts/todo/recipes_to_remove.txt`
- `startup_scripts/todo/remove_list.txt`

</details>

<details><summary>config/: 3 added, 7 changed, 0 removed, 123 no longer shipped</summary>

*added (3)*

- `corn_delight-common.toml`
- `farmersrespite-common.toml`
- `mysterious_mountain_lib-common.toml`

*changed (7)*

- `creativeengineering-common.toml`
- `exposure-common.toml`
- `loadingprotection-common.toml`
- `rare-ice.properties`
- `jei/ingredient-list-mod-sort-order.ini`
- `jei/recipe-category-sort-order.ini`
- `worldedit/worldedit.properties`

*no longer shipped (player settings, left in place) (123)*

- `/` (81 files)
- `better_beacons/better_beacons-client.toml`
- `jei/jei-client.ini`
- `jei/jei-colors.ini`
- `jei/jei-debug.ini`
- `jei/jei-mod-id-format.ini`
- `jei/world/local/New_World/bookmarks.ini`
- `jei/world/local/Schematics/bookmarks.ini`
- `jei/world/local/Workspace/bookmarks.ini`
- `jei/world/local/WorldA/bookmarks.ini`
- `jei/world/server/Creative_Engineering_30/bookmarks.ini`
- `jei/world/server/Creative_Engineering_6768b59c/bookmarks.ini`
- `jei/world/server/Creative_Engineering_85adfa7b/bookmarks.ini`
- `jei/world/server/<private-server>_30/bookmarks.ini`
- `jei/world/server/Minecraft_Server_30/bookmarks.ini`
- `jei/world/server/Minecraft_Server_85adf6b1/bookmarks.ini`
- `jei/world/server/Minecraft_Server_85adfa7b/bookmarks.ini`
- `jei/world/server/Schematics_2_6768b657/bookmarks.ini`
- `jei/world/server/Schematics_2_85adfa7b/bookmarks.ini`
- `jei/world/server/Schematics_30/bookmarks.ini`
- `pneumaticcraft/PneumaticArmorHUDLayout.cfg`
- `presencefootsteps/userconfig.json`
- `spyglass-improvements/settings.json`
- `waila/blacklist.json5`
- `waila/blacklist.json5_2026.04.25.19.42.11`
- `waila/blacklist.json_2024.04.05.18.43.03`
- `waila/debug.json5`
- `waila/plugin_toggle.json5`
- `waila/waila.json5`
- `waila/waila_plugins.json5`
- `waila/extra/energy_blacklist.json5`
- `waila/extra/fluid_blacklist.json5`
- `waila/extra/item_blacklist.json5`
- `waila/extra/progress_blacklist.json5`
- `xaero/lib/client.cfg`
- `xaero/lib/profiles/default.cfg`
- `xaero/minimap/client.cfg`
- `xaero/minimap/default_radar_categories_client.json`
- `xaero/minimap/profiles/default.cfg`
- `xaero/minimap/profiles/entity_radar_categories/default.cfg.json`
- `xaero/minimap/profiles/info_display_config/default.cfg.txt`
- `xaero/world-map/client.cfg`
- `xaero/world-map/profiles/default.cfg`

</details>

server/: 1 added, 3 changed, 0 removed:

*added (1)*

- `perf/report.sh`

*changed (3)*

- `LaunchServer.bat`
- `LaunchServer.sh`
- `perf/README.md`

### Removals (server from 1.0.1, client from 1.0.2)

<details><summary>Delete on the server (240, also in removals_server.txt)</summary>

- `config/nohostilesaroundcampfire.json5`
- `kubejs/README.txt`
- `kubejs/exported/worldgen/climate/minecraft__overworld.json`
- `kubejs/exported/worldgen/climate/minecraft__the_end.json`
- `kubejs/exported/worldgen/climate/minecraft__the_nether.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_log-acacia_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_planks-acacia_button.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_planks-acacia_door.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_planks-acacia_fence.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_planks-acacia_fence_gate.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_planks-acacia_ladder.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_planks-acacia_pressure_plate.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_planks-acacia_railing.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_planks-acacia_sign.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_planks-acacia_stairs.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_planks-acacia_trapdoor.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_planks-acacia_vertical_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_planks-vertical_acacia_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_wood-acacia_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_log-ancient_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_planks-ancient_button.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_planks-ancient_door.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_planks-ancient_fence.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_planks-ancient_fence_gate.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_planks-ancient_ladder.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_planks-ancient_planks_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_planks-ancient_planks_stairs.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_planks-ancient_planks_vertical_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_planks-ancient_pressure_plate.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_planks-ancient_sign.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_planks-ancient_trapdoor.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_planks-ap_quark_ancient_railing.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_planks-vertical_ancient_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_wood-ancient_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_log-azalea_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_planks-ap_quark_azalea_railing.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_planks-azalea_button.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_planks-azalea_door.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_planks-azalea_fence.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_planks-azalea_fence_gate.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_planks-azalea_ladder.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_planks-azalea_planks_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_planks-azalea_planks_stairs.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_planks-azalea_planks_vertical_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_planks-azalea_pressure_plate.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_planks-azalea_sign.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_planks-azalea_trapdoor.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_planks-vertical_azalea_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_wood-azalea_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_log-birch_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_planks-birch_button.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_planks-birch_door.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_planks-birch_fence.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_planks-birch_fence_gate.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_planks-birch_ladder.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_planks-birch_pressure_plate.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_planks-birch_railing.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_planks-birch_sign.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_planks-birch_stairs.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_planks-birch_trapdoor.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_planks-birch_vertical_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_planks-vertical_birch_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_wood-birch_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_log-blossom_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_planks-ap_quark_blossom_railing.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_planks-blossom_button.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_planks-blossom_door.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_planks-blossom_fence.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_planks-blossom_fence_gate.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_planks-blossom_ladder.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_planks-blossom_planks_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_planks-blossom_planks_stairs.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_planks-blossom_planks_vertical_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_planks-blossom_pressure_plate.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_planks-blossom_sign.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_planks-blossom_trapdoor.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_planks-vertical_blossom_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_wood-blossom_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_hyphae-crimson_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_planks-crimson_button.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_planks-crimson_door.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_planks-crimson_fence.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_planks-crimson_fence_gate.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_planks-crimson_ladder.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_planks-crimson_pressure_plate.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_planks-crimson_railing.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_planks-crimson_sign.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_planks-crimson_stairs.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_planks-crimson_trapdoor.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_planks-crimson_vertical_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_planks-vertical_crimson_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_stem-crimson_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_log-dark_oak_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_planks-dark_oak_button.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_planks-dark_oak_door.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_planks-dark_oak_fence.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_planks-dark_oak_fence_gate.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_planks-dark_oak_ladder.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_planks-dark_oak_pressure_plate.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_planks-dark_oak_railing.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_planks-dark_oak_sign.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_planks-dark_oak_stairs.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_planks-dark_oak_trapdoor.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_planks-dark_oak_vertical_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_planks-vertical_dark_oak_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_wood-dark_oak_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_log-jungle_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_planks-jungle_button.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_planks-jungle_door.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_planks-jungle_fence.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_planks-jungle_fence_gate.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_planks-jungle_ladder.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_planks-jungle_pressure_plate.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_planks-jungle_railing.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_planks-jungle_sign.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_planks-jungle_stairs.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_planks-jungle_trapdoor.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_planks-jungle_vertical_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_planks-vertical_jungle_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_wood-jungle_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_log-mangrove_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_planks-mangrove_button.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_planks-mangrove_door.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_planks-mangrove_fence.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_planks-mangrove_fence_gate.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_planks-mangrove_ladder.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_planks-mangrove_pressure_plate.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_planks-mangrove_railing.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_planks-mangrove_sign.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_planks-mangrove_stairs.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_planks-mangrove_trapdoor.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_planks-mangrove_vertical_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_planks-vertical_mangrove_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_wood-mangrove_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_log-oak_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_planks-ladder.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_planks-oak_button.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_planks-oak_door.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_planks-oak_fence.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_planks-oak_fence_gate.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_planks-oak_pressure_plate.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_planks-oak_railing.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_planks-oak_sign.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_planks-oak_stairs.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_planks-oak_trapdoor.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_planks-oak_vertical_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_planks-vertical_oak_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_wood-oak_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_log-spruce_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_planks-spruce_button.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_planks-spruce_door.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_planks-spruce_fence.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_planks-spruce_fence_gate.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_planks-spruce_ladder.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_planks-spruce_pressure_plate.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_planks-spruce_railing.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_planks-spruce_sign.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_planks-spruce_stairs.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_planks-spruce_trapdoor.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_planks-spruce_vertical_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_planks-vertical_spruce_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_wood-spruce_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_acacia_log-acacia_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_acacia_wood-acacia_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_ancient_log-ancient_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_ancient_wood-ancient_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_azalea_log-azalea_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_azalea_wood-azalea_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_birch_log-birch_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_birch_wood-birch_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_blossom_log-blossom_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_blossom_wood-blossom_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_crimson_hyphae-crimson_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_crimson_stem-crimson_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_dark_oak_log-dark_oak_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_dark_oak_wood-dark_oak_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_jungle_log-jungle_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_jungle_wood-jungle_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_mangrove_log-mangrove_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_mangrove_wood-mangrove_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_oak_log-oak_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_oak_wood-oak_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_spruce_log-spruce_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_spruce_wood-spruce_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_twisted_log-twisted_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_twisted_wood-twisted_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_warped_hyphae-warped_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_warped_stem-warped_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_log-twisted_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_planks-q_architects_palette_twisted_ladder.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_planks-q_architects_palette_vertical_twisted_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_planks-twisted_button.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_planks-twisted_door.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_planks-twisted_fence.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_planks-twisted_fence_gate.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_planks-twisted_pressure_plate.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_planks-twisted_railing.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_planks-twisted_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_planks-twisted_stairs.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_planks-twisted_trapdoor.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_planks-twisted_vertical_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_wood-twisted_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_hyphae-warped_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_planks-vertical_warped_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_planks-warped_button.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_planks-warped_door.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_planks-warped_fence.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_planks-warped_fence_gate.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_planks-warped_ladder.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_planks-warped_pressure_plate.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_planks-warped_railing.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_planks-warped_sign.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_planks-warped_stairs.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_planks-warped_trapdoor.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_planks-warped_vertical_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_stem-warped_planks.json`
- `kubejs/generation_scripts/sawmill.js`
- `kubejs/generation_scripts/worldgen/README.md`
- `kubejs/generation_scripts/worldgen/biome_merge_proposals.json`
- `kubejs/generation_scripts/worldgen/biome_merge_proposals.md`
- `kubejs/generation_scripts/worldgen/biome_merge_suggestions.md`
- `kubejs/generation_scripts/worldgen/loot_container_audit.md`
- `kubejs/generation_scripts/worldgen/pool_tag_report.md`
- `kubejs/generation_scripts/worldgen/structure_group_estimates.md`
- `kubejs/generation_scripts/worldgen/structure_group_migration.md`
- `kubejs/generation_scripts/worldgen/structure_tag_report.md`
- `kubejs/recipes/food/bonemeal_broth.json`
- `kubejs/recipes/recycle/sawmill_recycle_door.json`
- `kubejs/recipes/recycle/sawmill_recycle_slab.json`
- `kubejs/recipes/recycle/sawmill_recycle_stairs.json`
- `kubejs/server_scripts/loot/README.md`
- `kubejs/server_scripts/loot/loot_census.md`
- `kubejs/startup_scripts/todo/create_ie_dict_additions.txt`
- `kubejs/startup_scripts/todo/not_in_dict.txt`
- `kubejs/startup_scripts/todo/recipes_to_remove.txt`
- `kubejs/startup_scripts/todo/remove_list.txt`
- `mods/creativeengineering-1.0.1.jar`
- `mods/exposure-1.19.2-1.6.0-forge.jar`
- `mods/nohostilesaroundcampfire-1.19.2-5.9.jar`
- `mods/snowundertrees-1.19.2-1.3.1.jar`

</details>

<details><summary>Delete on the client (237, also in removals_client.txt)</summary>

- `kubejs/README.txt`
- `kubejs/exported/worldgen/climate/minecraft__overworld.json`
- `kubejs/exported/worldgen/climate/minecraft__the_end.json`
- `kubejs/exported/worldgen/climate/minecraft__the_nether.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_log-acacia_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_planks-acacia_button.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_planks-acacia_door.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_planks-acacia_fence.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_planks-acacia_fence_gate.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_planks-acacia_ladder.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_planks-acacia_pressure_plate.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_planks-acacia_railing.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_planks-acacia_sign.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_planks-acacia_stairs.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_planks-acacia_trapdoor.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_planks-acacia_vertical_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_planks-vertical_acacia_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/acacia_wood-acacia_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_log-ancient_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_planks-ancient_button.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_planks-ancient_door.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_planks-ancient_fence.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_planks-ancient_fence_gate.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_planks-ancient_ladder.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_planks-ancient_planks_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_planks-ancient_planks_stairs.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_planks-ancient_planks_vertical_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_planks-ancient_pressure_plate.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_planks-ancient_sign.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_planks-ancient_trapdoor.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_planks-ap_quark_ancient_railing.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_planks-vertical_ancient_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/ancient_wood-ancient_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_log-azalea_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_planks-ap_quark_azalea_railing.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_planks-azalea_button.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_planks-azalea_door.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_planks-azalea_fence.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_planks-azalea_fence_gate.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_planks-azalea_ladder.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_planks-azalea_planks_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_planks-azalea_planks_stairs.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_planks-azalea_planks_vertical_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_planks-azalea_pressure_plate.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_planks-azalea_sign.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_planks-azalea_trapdoor.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_planks-vertical_azalea_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/azalea_wood-azalea_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_log-birch_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_planks-birch_button.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_planks-birch_door.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_planks-birch_fence.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_planks-birch_fence_gate.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_planks-birch_ladder.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_planks-birch_pressure_plate.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_planks-birch_railing.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_planks-birch_sign.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_planks-birch_stairs.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_planks-birch_trapdoor.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_planks-birch_vertical_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_planks-vertical_birch_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/birch_wood-birch_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_log-blossom_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_planks-ap_quark_blossom_railing.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_planks-blossom_button.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_planks-blossom_door.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_planks-blossom_fence.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_planks-blossom_fence_gate.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_planks-blossom_ladder.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_planks-blossom_planks_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_planks-blossom_planks_stairs.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_planks-blossom_planks_vertical_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_planks-blossom_pressure_plate.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_planks-blossom_sign.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_planks-blossom_trapdoor.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_planks-vertical_blossom_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/blossom_wood-blossom_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_hyphae-crimson_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_planks-crimson_button.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_planks-crimson_door.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_planks-crimson_fence.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_planks-crimson_fence_gate.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_planks-crimson_ladder.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_planks-crimson_pressure_plate.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_planks-crimson_railing.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_planks-crimson_sign.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_planks-crimson_stairs.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_planks-crimson_trapdoor.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_planks-crimson_vertical_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_planks-vertical_crimson_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/crimson_stem-crimson_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_log-dark_oak_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_planks-dark_oak_button.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_planks-dark_oak_door.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_planks-dark_oak_fence.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_planks-dark_oak_fence_gate.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_planks-dark_oak_ladder.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_planks-dark_oak_pressure_plate.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_planks-dark_oak_railing.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_planks-dark_oak_sign.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_planks-dark_oak_stairs.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_planks-dark_oak_trapdoor.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_planks-dark_oak_vertical_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_planks-vertical_dark_oak_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/dark_oak_wood-dark_oak_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_log-jungle_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_planks-jungle_button.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_planks-jungle_door.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_planks-jungle_fence.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_planks-jungle_fence_gate.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_planks-jungle_ladder.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_planks-jungle_pressure_plate.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_planks-jungle_railing.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_planks-jungle_sign.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_planks-jungle_stairs.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_planks-jungle_trapdoor.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_planks-jungle_vertical_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_planks-vertical_jungle_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/jungle_wood-jungle_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_log-mangrove_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_planks-mangrove_button.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_planks-mangrove_door.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_planks-mangrove_fence.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_planks-mangrove_fence_gate.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_planks-mangrove_ladder.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_planks-mangrove_pressure_plate.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_planks-mangrove_railing.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_planks-mangrove_sign.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_planks-mangrove_stairs.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_planks-mangrove_trapdoor.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_planks-mangrove_vertical_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_planks-vertical_mangrove_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/mangrove_wood-mangrove_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_log-oak_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_planks-ladder.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_planks-oak_button.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_planks-oak_door.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_planks-oak_fence.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_planks-oak_fence_gate.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_planks-oak_pressure_plate.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_planks-oak_railing.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_planks-oak_sign.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_planks-oak_stairs.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_planks-oak_trapdoor.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_planks-oak_vertical_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_planks-vertical_oak_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/oak_wood-oak_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_log-spruce_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_planks-spruce_button.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_planks-spruce_door.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_planks-spruce_fence.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_planks-spruce_fence_gate.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_planks-spruce_ladder.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_planks-spruce_pressure_plate.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_planks-spruce_railing.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_planks-spruce_sign.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_planks-spruce_stairs.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_planks-spruce_trapdoor.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_planks-spruce_vertical_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_planks-vertical_spruce_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/spruce_wood-spruce_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_acacia_log-acacia_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_acacia_wood-acacia_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_ancient_log-ancient_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_ancient_wood-ancient_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_azalea_log-azalea_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_azalea_wood-azalea_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_birch_log-birch_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_birch_wood-birch_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_blossom_log-blossom_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_blossom_wood-blossom_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_crimson_hyphae-crimson_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_crimson_stem-crimson_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_dark_oak_log-dark_oak_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_dark_oak_wood-dark_oak_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_jungle_log-jungle_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_jungle_wood-jungle_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_mangrove_log-mangrove_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_mangrove_wood-mangrove_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_oak_log-oak_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_oak_wood-oak_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_spruce_log-spruce_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_spruce_wood-spruce_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_twisted_log-twisted_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_twisted_wood-twisted_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_warped_hyphae-warped_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/stripped_warped_stem-warped_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_log-twisted_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_planks-q_architects_palette_twisted_ladder.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_planks-q_architects_palette_vertical_twisted_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_planks-twisted_button.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_planks-twisted_door.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_planks-twisted_fence.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_planks-twisted_fence_gate.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_planks-twisted_pressure_plate.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_planks-twisted_railing.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_planks-twisted_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_planks-twisted_stairs.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_planks-twisted_trapdoor.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_planks-twisted_vertical_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/twisted_wood-twisted_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_hyphae-warped_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_planks-vertical_warped_planks.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_planks-warped_button.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_planks-warped_door.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_planks-warped_fence.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_planks-warped_fence_gate.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_planks-warped_ladder.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_planks-warped_pressure_plate.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_planks-warped_railing.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_planks-warped_sign.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_planks-warped_stairs.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_planks-warped_trapdoor.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_planks-warped_vertical_slab.json`
- `kubejs/generation_scripts/recipes/sawmill/warped_stem-warped_planks.json`
- `kubejs/generation_scripts/sawmill.js`
- `kubejs/generation_scripts/worldgen/README.md`
- `kubejs/generation_scripts/worldgen/biome_merge_proposals.json`
- `kubejs/generation_scripts/worldgen/biome_merge_proposals.md`
- `kubejs/generation_scripts/worldgen/biome_merge_suggestions.md`
- `kubejs/generation_scripts/worldgen/loot_container_audit.md`
- `kubejs/generation_scripts/worldgen/pool_tag_report.md`
- `kubejs/generation_scripts/worldgen/structure_group_estimates.md`
- `kubejs/generation_scripts/worldgen/structure_group_migration.md`
- `kubejs/generation_scripts/worldgen/structure_tag_report.md`
- `kubejs/recipes/food/bonemeal_broth.json`
- `kubejs/recipes/recycle/sawmill_recycle_door.json`
- `kubejs/recipes/recycle/sawmill_recycle_slab.json`
- `kubejs/recipes/recycle/sawmill_recycle_stairs.json`
- `kubejs/server_scripts/loot/README.md`
- `kubejs/server_scripts/loot/loot_census.md`
- `kubejs/startup_scripts/todo/create_ie_dict_additions.txt`
- `kubejs/startup_scripts/todo/not_in_dict.txt`
- `kubejs/startup_scripts/todo/recipes_to_remove.txt`
- `kubejs/startup_scripts/todo/remove_list.txt`
- `mods/creativeengineering-1.0.2.jar`
- `mods/exposure-1.19.2-1.6.0-forge.jar`

</details>

<!-- deploy:1.0.2 -->
## 1.0.2 - 2026-09-30 00:14

- Minecraft 1.19.2, Forge 43.3.9
- Commit: 81421be + 31 uncommitted file(s)
- Since: 1.0.1
- Deployed: client 2026-09-30
- Contents: 340 server+client mods, 42 client-only mods, 27 resource pack files, 16 shader pack files
- Notes: Crash fixes from external-server logs: thread-safe Level.random (Regrowth RNG crash), No Hostiles Around Campfire removed (spawn-scan hang), DH threads 6->2, Async Locator added, JEI now on server; loot-tuning + villager-trade script fixes; multi-serving cans; compost framework; Bushier Flowers growth/worldgen off (Flower Patch instead, 4 loose -> grown recipe); emu nest (Incubation); Untitled Duck Mod + Fuel Goes Here added
- Built with warnings:
  - 31 uncommitted change(s) in shipped folders (commit 81421be + working tree)

### Changes

Mods added (3):

- Async Locator 1.19.2-1.3.0 `async-locator-forge-1.19.2-1.3.0.jar` (server)
- Fuel Goes Here 1 `fuelgoeshere-1.19.2-0.1.0.0.jar` (both)
- Untitled Duck Mod (Forge) 0.6.1-forge-1.19.2 `untitledduckmod-0.6.1-1.19.2-forge.jar` (both)

Mods updated (1):

- creativeengineering: `creativeengineering-1.0.1.jar` -> `creativeengineering-1.0.2.jar`

Mods removed (2):

- No Hostiles Around Campfire 1.19.2-5.9-fabric+forge `nohostilesaroundcampfire-1.19.2-5.9.jar` (was both)
- Snow Under Trees v1.3.1 `snowundertrees-1.19.2-1.3.1.jar` (was both)

Mods whose side changed (1):

- Just Enough Items (JEI) `jei-1.19.2-forge-11.8.1.1034.jar`: client -> both

<details><summary>kubejs/: 18 added, 20 changed, 0 removed</summary>

*added (18)*

- `data/bushierflowers/forge/biome_modifier/add_grown_flower_default.json`
- `data/bushierflowers/forge/biome_modifier/add_grown_flower_flower_forest.json`
- `data/bushierflowers/forge/biome_modifier/add_grown_flower_meadow.json`
- `data/bushierflowers/forge/biome_modifier/add_grown_flower_plain.json`
- `data/bushierflowers/forge/biome_modifier/add_grown_flower_swamp.json`
- `generation_scripts/food/can_servings.json`
- `generation_scripts/food/food_types.json`
- `server_scripts/_lib/dump_compost.js`
- `server_scripts/_lib/dump_food.js`
- `server_scripts/cooking/canning.js`
- `server_scripts/other/flowers.js`
- `server_scripts/tags/cantags.js`
- `server_scripts/tags/foodtypetags.js`
- `startup_scripts/changes/item_properties.js`
- `startup_scripts/compost/compost_rules.js`
- `startup_scripts/compost/compost_values.js`
- `startup_scripts/func/compost.js`
- `startup_scripts/items/cans.js`

*changed (20)*

- `client_scripts/namechanges.js`
- `exported/worldgen/climate/minecraft__overworld.json`
- `exported/worldgen/climate/minecraft__the_end.json`
- `exported/worldgen/climate/minecraft__the_nether.json`
- `generation_scripts/worldgen/biome_config.json`
- `generation_scripts/worldgen/pool_config.json`
- `generation_scripts/worldgen/pool_tag_report.md`
- `generation_scripts/worldgen/structure_groups.json`
- `generation_scripts/worldgen/structure_tag_report.md`
- `server_scripts/_lib/dump_all.js`
- `server_scripts/cooking/cooking.js`
- `server_scripts/economy/trades.js`
- `server_scripts/loot/05_tuning.js`
- `server_scripts/other/misc_mods.js`
- `server_scripts/tags/blocktags.js`
- `server_scripts/tags/cookingtags.js`
- `startup_scripts/_lib/block_dict.js`
- `startup_scripts/_lib/item_dict.js`
- `startup_scripts/func/item_physics.js`
- `startup_scripts/func/neoCraftHelper.js`

</details>

config/: 0 added, 6 changed, 1 removed:

*changed (6)*

- `DistantHorizons.toml`
- `creativeengineering-common.toml`
- `rare-ice.properties`
- `jei/ingredient-list-mod-sort-order.ini`
- `jei/world/local/Workspace/bookmarks.ini`
- `worldedit/worldedit.properties`

*removed (1)*

- `nohostilesaroundcampfire.json5`

server/: 7 added, 0 changed, 0 removed:

*added (7)*

- `LaunchServer.bat`
- `LaunchServer.sh`
- `perf/README.md`
- `perf/ce-server.jfc`
- `perf/dump.bat`
- `perf/dump.ps1`
- `perf/dump.sh`

### Removals

Delete on the server (4, also in removals_server.txt):

- `config/nohostilesaroundcampfire.json5`
- `mods/creativeengineering-1.0.1.jar`
- `mods/nohostilesaroundcampfire-1.19.2-5.9.jar`
- `mods/snowundertrees-1.19.2-1.3.1.jar`

Delete on the client (4, also in removals_client.txt):

- `config/nohostilesaroundcampfire.json5`
- `mods/creativeengineering-1.0.1.jar`
- `mods/nohostilesaroundcampfire-1.19.2-5.9.jar`
- `mods/snowundertrees-1.19.2-1.3.1.jar`

<!-- deploy:1.0.1 -->
## 1.0.1 - 2026-09-28 17:50

- Minecraft 1.19.2, Forge 43.3.9
- Commit: c566438
- Since: 1.0.0
- Deployed: server 2026-09-28 18:00
- Contents: 338 server+client mods, 43 client-only mods, 27 resource pack files, 16 shader pack files

### Changes

<details><summary>Mods added (41)</summary>

- Abnormals Delight 4.1.2 `abnormals_delight-1.19.2-4.1.2.jar` (both)
- Alex's Abnormalities `alexsabnormalities-1.3.jar` (both)
- AstikorCarts [Horse Carts] 1.1.2 `astikorcarts-1.19.2-1.1.2.jar` (both)
- Berry Good 6.1.0 `berry_good-1.19.2-6.1.0.jar` (both)
- Blocky Siege `blocky_siege-6.1.91-1.19.2.jar` (both)
- Boat Item View (Forge/Neoforge) 1.19.x-0.0.4 `Boat-Item-View-Forge-1.19.x-0.0.4.jar` (client)
- Boatload 4.2.2 `boatload-1.19.2-4.2.2.jar` (both)
- BoatView360 v1.0.4-mc1.17-1.20.1-forge `boatview360-v1.0.4-mc1.17-1.20.1-forge.jar` (client)
- Breezy 1.0.8 `breezy-1.19.2-1.0.8.jar` (both)
- Bushier Flowers 0.0.2-1.19.2 `bushierflowers-0.0.2-1.19.2.jar` (both)
- Canned Goods :| 1.0.3 `CannedGoods-1.19.2-3.jar` (both)
- ColoredWater 1.19.2-1.3.7 `Colored Water-1.19.2-1.3.7.jar` (both)
- Create: Fast SchematicCannon 1.19.2-2.6.1-0.5.1i `CreateFastSchematicCannon-2.6.1-0.5.1i-forge-1.19.2.jar` (server)
- Floral Enchantment 1.19.2-1.4.3 `Floral Enchantment-1.19.2-1.4.3.jar` (both)
- Glow Ink Plus 1.2.0 `(Forge)GlowInkPlus-1.19.2-1.2.0.jar` (both)
- Glowing Illagers 1.0.0 `glowingraidillagers-1.19.2-1.0.0.jar` (server)
- Golden Foods! 1.19.2-2.0.0 `goldenfood-1.19.2-2.0.0.jar` (both)
- Greek Villager House `greek_villager_house-1.0.0-forge-1.19.2.jar` (both)
- Hobbit House `hobbit_house_-1.0.1-forge-1.19.2.jar` (both)
- Hopo Better Underwater Ruins 1.1.1 `HopoBetterUnderwaterRuins-[1.19-1.19.3]-1.1.1.jar` (both)
- Ice Boat Nerf - Reforged  [Forge 1.17 - 1.20.5] Ice Boat Nerf `iceboatnerf-1.1.1.jar` (both)
- Ice Prevents Crop Growth 1.19.2-3.2-fabric+forge+neo `icepreventscropgrowth-1.19.2-3.2.jar` (server)
- It Takes a Pillage 1.0.3 `takesapillage-1.0.3-1.19.2.jar` (both)
- Make Bubbles Pop [Client] [Fabric/Forge] 0.3.0-forge `make_bubbles_pop-0.3.0-forge-mc1.19-1.19.3.jar` (client)
- Neapolitan 4.1.0 `neapolitan-1.19.2-4.1.0.jar` (both)
- No Hostiles Around Campfire 1.19.2-5.9-fabric+forge `nohostilesaroundcampfire-1.19.2-5.9.jar` (both)
- Old fisherman swamp house `old_swamp_fisherman_house-1.0.2-forge-1.19.2.jar` (both)
- Rare Ice (Forge/Fabric) 0.5.1 `rare-ice-0.5.1.jar` (both)
- Re:Deco - Vanilla Furniture 1.5.0 `redeco-1.5.0-1.19.2.jar` (both)
- Revamped Shipwrecks (Mod) 1.1.0 `Revamped Shipwrecks 1.1.0.jar` (both)
- Sawmill House 1.3.0 `sawmillhouse-1.3.0-forge-1.19.2.jar` (both)
- Shulker Box Slot (Fabric/Forge/Quilt) 5.0.0-beta.2+1.19.2 `shulkerboxslot-forge-5.0.0-beta.2+1.19.2.jar` (both)
- Simply Houses [FORGE] SimplyHouses-1.1.3-1.19-forge `SimplyHouses-1.1.3-1.19-forge.jar` (both)
- Starter Kit 1.19.2-7.0-fabric+forge `starterkit-1.19.2-7.0.jar` (both)
- The Dirty Stuff (Cigarettes) `the_dirty_stuff-2.1-forge-1.19.2.jar` (both)
- The Salt 1.2.4.1 `salt-1.19.2-1.2.4.1.jar` (both)
- Tinted Campfires 1.19.2-1.2.9 `Tinted Campfires-1.19.2-1.2.9.jar` (both)
- Unwrecked Ships (Forge) Unwrecked Ships - 1.19-1.0.4 [Plus] `Unwrecked Ships Plus 1.19-1.0.4 Forge.jar` (both)
- Upgrade Aquatic 5.1.0 `upgrade_aquatic-1.19.2-5.1.0.jar` (both)
- Villages&Pillages forge-mc1.19.2-1.0.2 `villagesandpillages-forge-mc1.19.2-1.0.2.jar` (both)
- XP Tome v2.1.7 `xptome-1.19-2.1.7.jar` (both)

</details>

Mods updated (1):

- creativeengineering: `creativeengineering-1.0.0.jar` -> `creativeengineering-1.0.1.jar`

Mods removed (1):

- The Missing Villages 3.0.0-1.19.2 `themissingvillages-3.0.0-1.19.2-beta.jar` (was both)

<details><summary>kubejs/: 411 added, 43 changed, 0 removed</summary>

*added (411)*

- `assets/prettypipes/lang/en_us.json`
- `assets/watchtower_building/lang/en_us.json`
- `data/ancient_enchantment_temple/structures/jungle_overgrown_temple.nbt`
- `data/ancient_enchantment_temple/worldgen/structure/temple.json`
- `data/ancient_enchantment_temple/worldgen/structure_set/temple.json`
- `data/ancient_enchantment_temple/worldgen/template_pool/temple.json`
- `data/animal_barn/structures/barn.nbt`
- `data/animal_barn/worldgen/structure/barn.json`
- `data/animal_barn/worldgen/structure_set/barn.json`
- `data/animal_barn/worldgen/template_pool/barn.json`
- `data/antiquetradingship/structures/shipo.nbt`
- `data/antiquetradingship/worldgen/structure/antique_trading_ship.json`
- `data/antiquetradingship/worldgen/structure_set/antique_trading_ship.json`
- `data/antiquetradingship/worldgen/template_pool/antique_trading_ship.json`
- `data/bighorsestable/structures/big_horsestable.nbt`
- `data/bighorsestable/worldgen/structure/big_horse_stable.json`
- `data/bighorsestable/worldgen/structure_set/big_horse_stable.json`
- `data/bighorsestable/worldgen/template_pool/big_horse_stable.json`
- `data/creativeengineering/forge/biome_modifier/felsic_ore_crystal_peaks.json`
- `data/creativeengineering/forge/biome_modifier/felsic_ore_end_barrens.json`
- `data/creativeengineering/forge/biome_modifier/felsic_ore_end_highlands.json`
- `data/creativeengineering/forge/biome_modifier/felsic_ore_end_midlands.json`
- `data/creativeengineering/forge/biome_modifier/felsic_ore_shadowlands.json`
- `data/creativeengineering/forge/biome_modifier/felsic_ore_void_barrens.json`
- `data/creativeengineering/recipes/blueprint/` (12 files)
- `data/creativeengineering/recipes/sawmill/layered_obsidian_sawing.json`
- `data/creativeengineering/recipes/sawmill/rose_quartz_sawing.json`
- `data/creativeengineering/worldgen/configured_feature/felsic_ore.json`
- `data/creativeengineering/worldgen/placed_feature/felsic_ore_crystal_peaks.json`
- `data/creativeengineering/worldgen/placed_feature/felsic_ore_end_barrens.json`
- `data/creativeengineering/worldgen/placed_feature/felsic_ore_end_highlands.json`
- `data/creativeengineering/worldgen/placed_feature/felsic_ore_end_midlands.json`
- `data/creativeengineering/worldgen/placed_feature/felsic_ore_shadowlands.json`
- `data/creativeengineering/worldgen/placed_feature/felsic_ore_void_barrens.json`
- `data/desert_village_temple/structures/villager_desert_temple.nbt`
- `data/desert_village_temple/worldgen/structure/village_temple.json`
- `data/desert_village_temple/worldgen/structure_set/village_temple.json`
- `data/desert_village_temple/worldgen/template_pool/village_temple.json`
- `data/desert_watchtower/structures/desert_watch_tower.nbt`
- `data/desert_watchtower/worldgen/structure/watchtower.json`
- `data/desert_watchtower/worldgen/structure_set/watchtower.json`
- `data/desert_watchtower/worldgen/template_pool/watchtower.json`
- `data/felsic_gear/loot_tables/blocks/felsic_block.json`
- `data/forest_ruins/structures/ruin_1.nbt`
- `data/forest_ruins/structures/ruin_2.nbt`
- `data/forest_ruins/structures/ruin_3.nbt`
- `data/forest_ruins/structures/ruin_4.nbt`
- `data/forest_ruins/structures/ruin_5.nbt`
- `data/forest_ruins/structures/ruin_6.nbt`
- `data/forest_ruins/structures/ruin_7.nbt`
- `data/forest_ruins/worldgen/structure/ruin_1.json`
- `data/forest_ruins/worldgen/structure/ruin_2.json`
- `data/forest_ruins/worldgen/structure/ruin_3.json`
- `data/forest_ruins/worldgen/structure/ruin_4.json`
- `data/forest_ruins/worldgen/structure/ruin_5.json`
- `data/forest_ruins/worldgen/structure/ruin_6.json`
- `data/forest_ruins/worldgen/structure/ruin_7.json`
- `data/forest_ruins/worldgen/structure_set/ruin_1.json`
- `data/forest_ruins/worldgen/structure_set/ruin_2.json`
- `data/forest_ruins/worldgen/structure_set/ruin_3.json`
- `data/forest_ruins/worldgen/structure_set/ruin_4.json`
- `data/forest_ruins/worldgen/structure_set/ruin_5.json`
- `data/forest_ruins/worldgen/structure_set/ruin_6.json`
- `data/forest_ruins/worldgen/structure_set/ruin_7.json`
- `data/forest_ruins/worldgen/template_pool/ruin_1.json`
- `data/forest_ruins/worldgen/template_pool/ruin_2.json`
- `data/forest_ruins/worldgen/template_pool/ruin_3.json`
- `data/forest_ruins/worldgen/template_pool/ruin_4.json`
- `data/forest_ruins/worldgen/template_pool/ruin_5.json`
- `data/forest_ruins/worldgen/template_pool/ruin_6.json`
- `data/forest_ruins/worldgen/template_pool/ruin_7.json`
- `data/forest_watchtower/structures/forest_watchtower.nbt`
- `data/forest_watchtower/worldgen/structure/forest_watchtower.json`
- `data/forest_watchtower/worldgen/structure_set/forest_watchtower.json`
- `data/forest_watchtower/worldgen/template_pool/forest_watchtower.json`
- `data/forgotten_church/structures/church_ruin.nbt`
- `data/forgotten_church/worldgen/structure/forgotten_church.json`
- `data/forgotten_church/worldgen/structure_set/forgotten_church.json`
- `data/forgotten_church/worldgen/template_pool/forgotten_church.json`
- `data/gothic_church/structures/church.nbt`
- `data/gothic_church/worldgen/structure/church.json`
- `data/gothic_church/worldgen/structure_set/church.json`
- `data/gothic_church/worldgen/template_pool/church.json`
- `data/illager_siege_weapons/structures/ballista.nbt`
- `data/illager_siege_weapons/structures/betteringram.nbt`
- `data/illager_siege_weapons/structures/catapult.nbt`
- `data/illager_siege_weapons/structures/reforcedbatteringram.nbt`
- `data/illager_siege_weapons/structures/siegetower.nbt`
- `data/illager_siege_weapons/structures/trebuchet.nbt`
- `data/illager_siege_weapons/worldgen/structure/ballista.json`
- `data/illager_siege_weapons/worldgen/structure/battering_ram.json`
- `data/illager_siege_weapons/worldgen/structure/catapult.json`
- `data/illager_siege_weapons/worldgen/structure/reinforced_battering_ram.json`
- `data/illager_siege_weapons/worldgen/structure/siege_tower.json`
- `data/illager_siege_weapons/worldgen/structure/trebuchet.json`
- `data/illager_siege_weapons/worldgen/structure_set/ballista.json`
- `data/illager_siege_weapons/worldgen/structure_set/battering_ram.json`
- `data/illager_siege_weapons/worldgen/structure_set/catapult.json`
- `data/illager_siege_weapons/worldgen/structure_set/reinforced_battering_ram.json`
- `data/illager_siege_weapons/worldgen/structure_set/siege_tower.json`
- `data/illager_siege_weapons/worldgen/structure_set/trebuchet.json`
- `data/illager_siege_weapons/worldgen/template_pool/ballista.json`
- `data/illager_siege_weapons/worldgen/template_pool/battering_ram.json`
- `data/illager_siege_weapons/worldgen/template_pool/catapult.json`
- `data/illager_siege_weapons/worldgen/template_pool/reinforced_battering_ram.json`
- `data/illager_siege_weapons/worldgen/template_pool/siege_tower.json`
- `data/illager_siege_weapons/worldgen/template_pool/trebuchet.json`
- `data/illager_viking_longship/loot_tables/chests/longship.json`
- `data/illager_viking_longship/structures/longship_modded.nbt`
- `data/illager_viking_longship/worldgen/structure/illager_longship.json`
- `data/illager_viking_longship/worldgen/structure_set/illager_longship.json`
- `data/illager_viking_longship/worldgen/template_pool/illager_longship.json`
- `data/illagerwarship/structures/illager-warship.nbt`
- `data/illagerwarship/worldgen/structure/warship.json`
- `data/illagerwarship/worldgen/structure_set/warship.json`
- `data/illagerwarship/worldgen/template_pool/warship.json`
- `data/immersiveengineering/structures/multiblocks/arcfurnace.nbt`
- `data/immersiveengineering/structures/multiblocks/bucket_wheel.nbt`
- `data/immersivepetroleum/structures/multiblocks/cokerunit.nbt`
- `data/immersivepetroleum/structures/multiblocks/pumpjack.nbt`
- `data/lightmanscurrency/loot_tables/loot_addons/boss/tier1.json`
- `data/lightmanscurrency/loot_tables/loot_addons/boss/tier2.json`
- `data/lightmanscurrency/loot_tables/loot_addons/boss/tier3.json`
- `data/lightmanscurrency/loot_tables/loot_addons/entity/tier1.json`
- `data/lightmanscurrency/loot_tables/loot_addons/entity/tier2.json`
- `data/lightmanscurrency/loot_tables/loot_addons/entity/tier3.json`
- `data/lightmanscurrency/loot_tables/loot_addons/entity/tier4.json`
- `data/lightmanscurrency/loot_tables/loot_addons/entity/tier5.json`
- `data/lightmanscurrency/loot_tables/loot_addons/entity/tier6.json`
- `data/llama_stable/structures/llama_stable.nbt`
- `data/llama_stable/worldgen/structure/llama_stable.json`
- `data/llama_stable/worldgen/structure_set/llama_stable.json`
- `data/llama_stable/worldgen/template_pool/llama_stable.json`
- `data/mini_clock_tower/structures/mini_clock_tower.nbt`
- `data/mini_clock_tower/worldgen/structure/mini_clock_tower.json`
- `data/mini_clock_tower/worldgen/structure_set/mini_clock_tower.json`
- `data/mini_clock_tower/worldgen/template_pool/mini_clock_tower.json`
- `data/mysticrift_pillagers_towers_aris/structures/acacia_pillager_tower_new.nbt`
- `data/mysticrift_pillagers_towers_aris/structures/birch_pillager_tower_new.nbt`
- `data/mysticrift_pillagers_towers_aris/structures/cherry_pillager_tower_new.nbt`
- `data/mysticrift_pillagers_towers_aris/structures/desert_pillager_tower_new.nbt`
- `data/mysticrift_pillagers_towers_aris/structures/end_new_pillager_tower.nbt`
- `data/mysticrift_pillagers_towers_aris/structures/jungle_pillager_tower.nbt`
- `data/mysticrift_pillagers_towers_aris/structures/mangrove_pillager_tower_new.nbt`
- `data/mysticrift_pillagers_towers_aris/structures/oak_wood_pillager_tower_new.nbt`
- `data/mysticrift_pillagers_towers_aris/worldgen/structure/acacia_pillager_tower.json`
- `data/mysticrift_pillagers_towers_aris/worldgen/structure/birch_pillager_tower.json`
- `data/mysticrift_pillagers_towers_aris/worldgen/structure/cherry_pillager_tower.json`
- `data/mysticrift_pillagers_towers_aris/worldgen/structure/desert_pillager_tower.json`
- `data/mysticrift_pillagers_towers_aris/worldgen/structure/end_pillager_tower.json`
- `data/mysticrift_pillagers_towers_aris/worldgen/structure/jungle_pillager_tower.json`
- `data/mysticrift_pillagers_towers_aris/worldgen/structure/mangrove_pillager_tower.json`
- `data/mysticrift_pillagers_towers_aris/worldgen/structure/oak_wood_pillager_tower.json`
- `data/mysticrift_pillagers_towers_aris/worldgen/structure_set/acacia_pillager_tower.json`
- `data/mysticrift_pillagers_towers_aris/worldgen/structure_set/birch_pillager_tower.json`
- `data/mysticrift_pillagers_towers_aris/worldgen/structure_set/cherry_pillager_tower.json`
- `data/mysticrift_pillagers_towers_aris/worldgen/structure_set/desert_pillager_tower.json`
- `data/mysticrift_pillagers_towers_aris/worldgen/structure_set/end_pillager_tower.json`
- `data/mysticrift_pillagers_towers_aris/worldgen/structure_set/jungle_pillager_tower.json`
- `data/mysticrift_pillagers_towers_aris/worldgen/structure_set/mangrove_pillager_tower.json`
- `data/mysticrift_pillagers_towers_aris/worldgen/structure_set/oak_wood_pillager_tower.json`
- `data/mysticrift_pillagers_towers_aris/worldgen/template_pool/acacia_pillager_tower.json`
- `data/mysticrift_pillagers_towers_aris/worldgen/template_pool/birch_pillager_tower.json`
- `data/mysticrift_pillagers_towers_aris/worldgen/template_pool/cherry_pillager_tower.json`
- `data/mysticrift_pillagers_towers_aris/worldgen/template_pool/desert_pillager_tower.json`
- `data/mysticrift_pillagers_towers_aris/worldgen/template_pool/end_pillager_tower.json`
- `data/mysticrift_pillagers_towers_aris/worldgen/template_pool/jungle_pillager_tower.json`
- `data/mysticrift_pillagers_towers_aris/worldgen/template_pool/mangrove_pillager_tower.json`
- `data/mysticrift_pillagers_towers_aris/worldgen/template_pool/oak_wood_pillager_tower.json`
- `data/old_illager_statue/structures/old_illager_statue.nbt`
- `data/old_illager_statue/worldgen/structure/old_illager_statue.json`
- `data/old_illager_statue/worldgen/structure_set/old_illager_statue.json`
- `data/old_illager_statue/worldgen/template_pool/old_illager_statue.json`
- `data/oldvillagerstatue/structures/oldvillagerstatue.nbt`
- `data/oldvillagerstatue/worldgen/structure/old_villager_statue.json`
- `data/oldvillagerstatue/worldgen/structure_set/old_villager_statue.json`
- `data/oldvillagerstatue/worldgen/template_pool/old_villager_statue.json`
- `data/plains_villager_tents/structures/villager_plains_tent.nbt`
- `data/plains_villager_tents/worldgen/structure/big_villager_tent.json`
- `data/plains_villager_tents/worldgen/structure_set/big_villager_tent.json`
- `data/plains_villager_tents/worldgen/template_pool/big_villager_tent.json`
- `data/saloon/structures/saloon.nbt`
- `data/saloon/worldgen/structure/saloon.json`
- `data/saloon/worldgen/structure_set/saloon.json`
- `data/saloon/worldgen/template_pool/saloon.json`
- `data/skyvillages/loot_tables/chests/` (11 files)
- `data/skyvillages/loot_tables/chests/supplementaries/sky_village_supplementaries_urn.json`
- `data/skyvillages/structures/` (20 files)
- `data/skyvillages/tags/worldgen/biome/has_structure/skyvillage.json`
- `data/skyvillages/worldgen/processor_list/house_processor.json`
- `data/skyvillages/worldgen/structure/skyvillage.json`
- `data/skyvillages/worldgen/structure_set/skyvillage.json`
- `data/skyvillages/worldgen/template_pool/skyvillage.json`
- `data/skyvillages/worldgen/template_pool/skyvillage_bridges.json`
- `data/skyvillages/worldgen/template_pool/skyvillage_deco.json`
- `data/skyvillages/worldgen/template_pool/skyvillage_houses.json`
- `data/skyvillages/worldgen/template_pool/skyvillage_terminator.json`
- `data/skyvillages/worldgen/template_pool/skyvillage_villager.json`
- `data/small_cat_statues/structures/cat1.nbt`
- `data/small_cat_statues/structures/cat2.nbt`
- `data/small_cat_statues/structures/cat3.nbt`
- `data/small_cat_statues/worldgen/structure/cat_1.json`
- `data/small_cat_statues/worldgen/structure/cat_2.json`
- `data/small_cat_statues/worldgen/structure/cat_3.json`
- `data/small_cat_statues/worldgen/structure_set/cat_1.json`
- `data/small_cat_statues/worldgen/structure_set/cat_2.json`
- `data/small_cat_statues/worldgen/structure_set/cat_3.json`
- `data/small_cat_statues/worldgen/template_pool/cat_1.json`
- `data/small_cat_statues/worldgen/template_pool/cat_2.json`
- `data/small_cat_statues/worldgen/template_pool/cat_3.json`
- `data/small_viking_villager_house/structures/villagervikinghouse.nbt`
- `data/small_viking_villager_house/worldgen/structure/small_viking_house.json`
- `data/small_viking_villager_house/worldgen/structure_set/small_viking_house.json`
- `data/small_viking_villager_house/worldgen/template_pool/small_viking_house.json`
- `data/small_villager_greenhouse/structures/smallvillagergreenhouse.nbt`
- `data/small_villager_greenhouse/worldgen/structure/small_villager_greenhouse.json`
- `data/small_villager_greenhouse/worldgen/structure_set/small_villager_greenhouse.json`
- `data/small_villager_greenhouse/worldgen/template_pool/small_villager_greenhouse.json`
- `data/smallhorsestable/structures/horsestable.nbt`
- `data/smallhorsestable/worldgen/structure/horse_stable.json`
- `data/smallhorsestable/worldgen/structure_set/horse_stable.json`
- `data/smallhorsestable/worldgen/template_pool/horse_stable.json`
- `data/snowy_tents/structures/snowy-tent.nbt`
- `data/snowy_tents/worldgen/structure/snowy_tent.json`
- `data/snowy_tents/worldgen/structure_set/snowy_tent.json`
- `data/snowy_tents/worldgen/template_pool/snowy_tent.json`
- `data/villager_archer_camp/structures/villagerarchercamp.nbt`
- `data/villager_archer_camp/worldgen/structure/villager_archer_camp.json`
- `data/villager_archer_camp/worldgen/structure_set/villager_archer_camp.json`
- `data/villager_archer_camp/worldgen/template_pool/villager_archer_camp.json`
- `data/villager_butcher_house/structures/butcher.nbt`
- `data/villager_butcher_house/worldgen/structure/butcher_house.json`
- `data/villager_butcher_house/worldgen/structure_set/butcher_house.json`
- `data/villager_butcher_house/worldgen/template_pool/butcher_house.json`
- `data/villager_cartographer_house/structures/carto.nbt`
- `data/villager_cartographer_house/worldgen/structure/villager_cartographer_house.json`
- `data/villager_cartographer_house/worldgen/structure_set/villager_cartographer_house.json`
- `data/villager_cartographer_house/worldgen/template_pool/villager_cartographer_house.json`
- `data/villager_circus_tent/structures/circus_tent.nbt`
- `data/villager_circus_tent/worldgen/structure/villager_circus_tent.json`
- `data/villager_circus_tent/worldgen/structure_set/villager_circus_tent.json`
- `data/villager_circus_tent/worldgen/template_pool/villager_circus_tent.json`
- `data/villager_cleric_house/structures/villagerclerichouse.nbt`
- `data/villager_cleric_house/worldgen/structure/villager_cleric_house.json`
- `data/villager_cleric_house/worldgen/structure_set/villager_cleric_house.json`
- `data/villager_cleric_house/worldgen/template_pool/villager_cleric_house.json`
- `data/villager_country_house/structures/country_house.nbt`
- `data/villager_country_house/worldgen/structure/country_house.json`
- `data/villager_country_house/worldgen/structure_set/country_house.json`
- `data/villager_country_house/worldgen/template_pool/country_house.json`
- `data/villager_farmer_house/structures/farmer_house.nbt`
- `data/villager_farmer_house/worldgen/structure/villager_farmer_house.json`
- `data/villager_farmer_house/worldgen/structure_set/villager_farmer_house.json`
- `data/villager_farmer_house/worldgen/template_pool/villager_farmer_house.json`
- `data/villager_fish_shop/structures/smallfishinshop.nbt`
- `data/villager_fish_shop/worldgen/structure/fish_shop.json`
- `data/villager_fish_shop/worldgen/structure_set/fish_shop.json`
- `data/villager_fish_shop/worldgen/template_pool/fish_shop.json`
- `data/villager_fishermans_hut/structures/villagerfisherman.nbt`
- `data/villager_fishermans_hut/worldgen/structure/villager_fishermans_hut.json`
- `data/villager_fishermans_hut/worldgen/structure_set/villager_fishermans_hut.json`
- `data/villager_fishermans_hut/worldgen/template_pool/villager_fishermans_hut.json`
- `data/villager_fletcher_house/structures/villager_archery_house.nbt`
- `data/villager_fletcher_house/worldgen/structure/villager_fletcher_house.json`
- `data/villager_fletcher_house/worldgen/structure_set/villager_fletcher_house.json`
- `data/villager_fletcher_house/worldgen/template_pool/villager_fletcher_house.json`
- `data/villager_flower_house/structures/villager_flower_house.nbt`
- `data/villager_flower_house/worldgen/structure/flower_house.json`
- `data/villager_flower_house/worldgen/structure_set/flower_house.json`
- `data/villager_flower_house/worldgen/template_pool/flower_house.json`
- `data/villager_forge/structures/villager-forge.nbt`
- `data/villager_forge/worldgen/structure/villager_forge.json`
- `data/villager_forge/worldgen/structure_set/villager_forge.json`
- `data/villager_forge/worldgen/template_pool/villager_forge.json`
- `data/villager_gold_washing_facility/loot_tables/chests/villager_gold_washing_facility_loot_table.json`
- `data/villager_gold_washing_facility/structures/villager_gold_washing_facility_lt.nbt`
- `data/villager_gold_washing_facility/worldgen/structure/villager_gold_washing_facility.json`
- `data/villager_gold_washing_facility/worldgen/structure_set/villager_gold_washing_facility.json`
- `data/villager_gold_washing_facility/worldgen/template_pool/villager_gold_washing_facility.json`
- `data/villager_rafts/structures/raft1.nbt`
- `data/villager_rafts/structures/raft2.nbt`
- `data/villager_rafts/structures/raft3.nbt`
- `data/villager_rafts/worldgen/structure/raft_1.json`
- `data/villager_rafts/worldgen/structure/raft_2.json`
- `data/villager_rafts/worldgen/structure/raft_3.json`
- `data/villager_rafts/worldgen/structure_set/raft_1.json`
- `data/villager_rafts/worldgen/structure_set/raft_2.json`
- `data/villager_rafts/worldgen/structure_set/raft_3.json`
- `data/villager_rafts/worldgen/template_pool/raft_1.json`
- `data/villager_rafts/worldgen/template_pool/raft_2.json`
- `data/villager_rafts/worldgen/template_pool/raft_3.json`
- `data/villager_tannery/structures/villager_tannery.nbt`
- `data/villager_tannery/worldgen/structure/tannery.json`
- `data/villager_tannery/worldgen/structure_set/tannery.json`
- `data/villager_tannery/worldgen/template_pool/tannery.json`
- `data/villager_windmill/structures/windmill.nbt`
- `data/villager_windmill/worldgen/structure/windmill.json`
- `data/villager_windmill/worldgen/structure_set/windmill.json`
- `data/villager_windmill/worldgen/template_pool/windmill.json`
- `data/watchtower_building/advancements/watchtower_found.json`
- `data/watchtower_building/loot_tables/chests/fresh_towerloot.json`
- `data/watchtower_building/loot_tables/chests/towerloot.json`
- `data/watchtower_building/structures/` (33 files)
- `data/watchtower_building/worldgen/structure/abandoned_watchtower.json`
- `data/watchtower_building/worldgen/structure/fresh_watchtower.json`
- `data/watchtower_building/worldgen/structure_set/abandoned_watchtower.json`
- `data/watchtower_building/worldgen/structure_set/fresh_watchtower.json`
- `data/watchtower_building/worldgen/template_pool/` (12 files)
- `exported/worldgen/climate/minecraft__overworld.json`
- `exported/worldgen/climate/minecraft__the_end.json`
- `exported/worldgen/climate/minecraft__the_nether.json`
- `generation_scripts/worldgen/loot_container_audit.md`
- `generation_scripts/worldgen/loot_container_swaps.json`
- `generation_scripts/worldgen/pool_config.json`
- `generation_scripts/worldgen/pool_tag_report.md`
- `generation_scripts/worldgen/pool_tags.json`
- `generation_scripts/worldgen/structure_group_estimates.md`
- `generation_scripts/worldgen/structure_group_migration.md`
- `generation_scripts/worldgen/structure_groups.json`
- `server_scripts/_lib/export_io.js`
- `server_scripts/_lib/java_guard.js`
- `server_scripts/loot/06_dead_maps.js`
- `server_scripts/loot/07_rules.js`
- `server_scripts/loot/95_tag_capture.js`
- `server_scripts/loot/loot_census.md`
- `server_scripts/tags/loottags.js`
- `server_scripts/worldgen/ground_match.js`
- `startup_scripts/changes/block_properties.js`

*changed (43)*

- `client_scripts/fluid_jei.js`
- `client_scripts/tooltips.js`
- `generation_scripts/worldgen/` (9 files)
- `server_scripts/_lib/` (13 files)
- `server_scripts/loot/` (9 files)
- `server_scripts/tags/blocktags.js`
- `server_scripts/worldgen/biome_merges.js`
- `server_scripts/worldgen/structure_overrides.js`
- `startup_scripts/_lib/block_dict.js`
- `startup_scripts/_lib/fluid_dict.js`
- `startup_scripts/_lib/item_dict.js`
- `startup_scripts/cooking/potions.js`
- `startup_scripts/func/item_physics.js`
- `startup_scripts/func/potion_area.js`
- `startup_scripts/func/tag_helper.js`

</details>

<details><summary>config/: 162 added, 28 changed, 0 removed</summary>

*added (162)*

- `/` (101 files)
- `better_beacons/better_beacons-client.toml`
- `chunky/tasks/minecraft/overworld.properties`
- `chunky/tasks/minecraft/the_end.properties`
- `com.yuushya/client_config.json`
- `doapi/recipebook.json5`
- `jei/blacklist.cfg`
- `jei/ingredient-list-type-sort-order.ini`
- `jei/jei-client.ini`
- `jei/jei-colors.ini`
- `jei/jei-debug.ini`
- `jei/jei-mod-id-format.ini`
- `jei/world/local/New_World/bookmarks.ini`
- `jei/world/local/Schematics/bookmarks.ini`
- `jei/world/local/Workspace/bookmarks.ini`
- `jei/world/local/WorldA/bookmarks.ini`
- `jei/world/server/Creative_Engineering_30/bookmarks.ini`
- `jei/world/server/Creative_Engineering_6768b59c/bookmarks.ini`
- `jei/world/server/Creative_Engineering_85adfa7b/bookmarks.ini`
- `jei/world/server/<private-server>_30/bookmarks.ini`
- `jei/world/server/Minecraft_Server_30/bookmarks.ini`
- `jei/world/server/Minecraft_Server_85adf6b1/bookmarks.ini`
- `jei/world/server/Minecraft_Server_85adfa7b/bookmarks.ini`
- `jei/world/server/Schematics_2_6768b657/bookmarks.ini`
- `jei/world/server/Schematics_2_85adfa7b/bookmarks.ini`
- `jei/world/server/Schematics_30/bookmarks.ini`
- `konkrete/locals/de_de.local`
- `konkrete/locals/en_us.local`
- `konkrete/locals/pl_pl.local`
- `konkrete/locals/pt_br.local`
- `pneumaticcraft/ArmorFeatureStatus.cfg`
- `presencefootsteps/userconfig.json`
- `simplehats_hatdl/simplehats_hatdl.zip`
- `simplehats_hatdl/uuids.json`
- `spyglass-improvements/settings.json`
- `starterkit/descriptions/Archer.txt`
- `starterkit/descriptions/Default.txt`
- `starterkit/descriptions/Lumberjack.txt`
- `starterkit/descriptions/Witch.txt`
- `starterkit/kits/Default.txt`
- `starterkit/kits/inactive/Archer.txt`
- `starterkit/kits/inactive/Lumberjack.txt`
- `starterkit/kits/inactive/Witch.txt`
- `waila/blacklist.json5_2026.04.25.19.42.11`
- `waila/blacklist.json_2024.04.05.18.43.03`
- `waila/waila.json5`
- `xaero/lib/client.cfg`
- `xaero/lib/common.cfg`
- `xaero/lib/profiles/default.cfg`
- `xaero/lib/server_profiles/default.cfg`
- `xaero/minimap/client.cfg`
- `xaero/minimap/common.cfg`
- `xaero/minimap/default_radar_categories_client.json`
- `xaero/minimap/default_radar_categories_server.json`
- `xaero/minimap/profiles/default.cfg`
- `xaero/minimap/profiles/entity_radar_categories/default.cfg.json`
- `xaero/minimap/profiles/info_display_config/default.cfg.txt`
- `xaero/minimap/server_profiles/default.cfg`
- `xaero/world-map/client.cfg`
- `xaero/world-map/common.cfg`
- `xaero/world-map/profiles/default.cfg`
- `xaero/world-map/server_profiles/default.cfg`

*changed (28)*

- `/` (15 files)
- `YungsExtras/forge-1_19/wishing_wells.json`
- `betterdeserttemples/forge-1_19/armorstands.json`
- `betterdeserttemples/forge-1_19/itemframes.json`
- `betterfortresses/forge-1_19/itemframes.json`
- `betterstrongholds/forge-1_19/armorstands.json`
- `betterstrongholds/forge-1_19/itemframes.json`
- `betterstrongholds/forge-1_19/ores.json`
- `betterstrongholds/forge-1_19/rareblocks.json`
- `jei/ingredient-list-mod-sort-order.ini`
- `jei/recipe-category-sort-order.ini`
- `waila/plugin_toggle.json5`
- `waila/waila_plugins.json5`
- `worldedit/worldedit.properties`

</details>

defaultconfigs/: 2 added, 1 changed, 0 removed:

*added (2)*

- `seasonhud-server.toml`
- `sereneseasons-server.toml`

*changed (1)*

- `brickhopper-server.toml`

### Removals

Delete on the server (2, also in removals_server.txt):

- `mods/creativeengineering-1.0.0.jar`
- `mods/themissingvillages-3.0.0-1.19.2-beta.jar`

Delete on the client (2, also in removals_client.txt):

- `mods/creativeengineering-1.0.0.jar`
- `mods/themissingvillages-3.0.0-1.19.2-beta.jar`

<!-- deploy:1.0.0 -->
## 1.0.0 - 2026-09-26 15:39

- Minecraft 1.19.2, Forge 43.3.9
- Commit: none (before the git repo)
- Since: nothing (first deployment: everything is new)
- Contents: 301 server+client mods, 40 client-only mods, 27 resource pack files, 16 shader pack files
- Notes: Deployed when the server started running (world winecraft created 2026-09-26 15:39). Recorded 2026-09-28: server files hashed from the CreEngServer folder as deployed; client = the same server files + client-only jars and packs from pack/manifest.json at 609cd21 (2026-09-27), the earliest record of the client side

### Changes

<details><summary>Mods added (341)</summary>

- Advanced Peripherals `AdvancedPeripherals-1.19.2-0.7.37r.jar` (both)
- AE2 QoL Recipes `ae2qolrecipes-forge-1.18-1.20.1-1.3.0.jar` (both)
- Alex's Delight `alexsdelight-1.4.1.jar` (both)
- Alex's Mobs 1.21.1 `alexsmobs-1.21.1.jar` (both)
- Allurement 3.2.1 `allurement-1.19.2-3.2.1.jar` (both)
- Another Furniture 1.19.2-2.1.4 `another_furniture-forge-1.19.2-2.1.4.jar` (both)
- AppleSkin forge-mc1.19-2.4.2 `appleskin-forge-mc1.19-2.4.2.jar` (both)
- Applied Botanics Addon 1.4.6-forge `Applied-Botanics-forge-1.4.6.jar` (both)
- Applied Cooking 2.0.3 `appliedcooking-2.0.3.jar` (both)
- Applied Energistics 2 AE2 12.9.12 [FORGE] `appliedenergistics2-forge-12.9.12.jar` (both)
- Architect's Palette 1.3.5 `Architects-Palette-1.19.2-1.3.5.jar` (both)
- Architectury API 6.6.92+forge `architectury-6.6.92-forge.jar` (both)
- Armor Trims Backport 1.3.3 `armortrims-1.19.2-1.3.3.jar` (both)
- AutoRegLib 1.8.2-55 `AutoRegLib-1.8.2-55.jar` (both)
- bad packets forge-0.2.3 `badpackets-forge-0.2.3.jar` (both)
- Balm `balm-forge-1.19.2-4.6.0.jar` (both)
- Beautify! 1.4.3 `beautify-1.4.3.jar` (both)
- Bedspreads 6.0.0+1.19.2 `bedspreads-forge-6.0.0+1.19.2.jar` (both)
- Better Days 1.19.2-3.3.4.3-FORGE `betterdays-1.19.2-3.3.4.3-FORGE.jar` (both)
- Better Third Person BetterThirdPerson - Forge - 1.19 - 1.9.0 `BetterThirdPerson-Forge-1.19-1.9.0.jar` (client)
- BetterF3 4.0.1 `BetterF3-4.0.1-Forge-1.19.2.jar` (client)
- Block Runner v4.2.2-1.19.2-Forge `BlockRunner-v4.2.2-1.19.2-Forge.jar` (server)
- Blueprint 6.2.0 `blueprint-1.19.2-6.2.0.jar` (both)
- Book Fishing 1.0.0 `Book Fishing 1.0.0 - 1.19.2.jar` (both)
- Bookshelf 16.3.20 `Bookshelf-Forge-1.19.2-16.3.20.jar` (both)
- Botania 1.19.2-440.2-forge `Botania-1.19.2-440.2-FORGE.jar` (both)
- Brewin' And Chewin' 1.19-2.0 `BrewinAndChewin-1.19-2.0.jar` (both)
- Brick Hopper `brickhopper-1.19-1.4.2.1.jar` (both)
- Buzzier Bees 5.0.1 `buzzier_bees-1.19.2-5.0.1.jar` (both)
- Caelus API 1.19.2-3.0.0.6 `caelus-forge-1.19.2-3.0.0.6.jar` (both)
- Cat Loaf [Forge] Cat Loaf 1.1.1 - 1.19.2 `catloaf-1.1.1-1.19.x-FORGE.jar` (both)
- CB Multipart 3.2.0.139 `CBMultipart-1.19.2-3.2.0.139-universal.jar` (both)
- CC: Tweaked `cc-tweaked-1.19.2-1.101.4.jar` (both)
- CC:C Bridge 1.5.1-forge `cccbridge-mc1.19.2-forge-v1.5.1.jar` (both)
- CERBON's Better Beacons [Forge | Fabric | NeoForge] `CerbonsBetterBeacons-Forge-1.19.2-1.0.2.jar` (both)
- Chalk 1.6.4 `chalk-1.19.2-1.6.4.jar` (both)
- Charm of Undying (Fabric/Forge/Quilt) 6.2.1+1.19.2 `charmofundying-forge-6.2.1+1.19.2.jar` (both)
- Chef's Delight [Forge] - Farmer's Delight Villagers 1.0.3-forge-1.19.2 `chefsdelight-1.0.3-forge-1.19.2.jar` (both)
- Cherished Items `CherishedItems-Forge-1.19.2-1.0.2.jar` (server)
- Cherished Worlds `cherishedworlds-forge-6.0.5+1.19.4.jar` (client)
- Chimes v2.0.1-1.19.2-Forge `Chimes-v2.0.1-1.19.2.jar` (both)
- Chunky (Forge/NeoForge) 1.3.38 `Chunky-1.3.38.jar` (server)
- Citadel 2.1.4-1.19 `citadel-2.1.4-1.19.jar` (both)
- Clayworks 2.1.0 `clayworks-1.19.2-2.1.0.jar` (both)
- Clear Void 1.3.0 `clearvoid-forge-1.3.0.jar` (client)
- Cloth Config API (Fabric/Forge/NeoForge) 8.3.134+forge `cloth-config-8.3.134-forge.jar` (both)
- Cloud  Storage 1.3.4 `cloudstorage-1.3.4-1.19.2.jar` (both)
- Clumps 9.0.0+14 `Clumps-forge-1.19.2-9.0.0+14.jar` (both)
- CodeChicken Lib 1.8.+ 4.3.2.490 `CodeChickenLib-1.19.2-4.3.2.490-universal.jar` (both)
- Collective 1.19.2-7.64-fabric+forge `collective-1.19.2-7.64.jar` (both)
- Comfortable Campfires 1.1.2+1.19.2 `comfortable-campfires-1.1.2+1.19.2.jar` (both)
- Comforts 6.0.7+1.19.2 `comforts-forge-6.0.7+1.19.2.jar` (both)
- Compressed Creativity 1.19.2-0.1.8 `compressedcreativity-1.19.2-0.1.8.jar` (both)
- Compressed Engineering `compressedengineering-1.3.5.jar` (both)
- ConnectedTexturesMod CTM - 1.19.2-1.1.6+8 `CTM-1.19.2-1.1.6+8.jar` (client)
- Connectible Chains [FORGE] Connectible Chains-forge-1.19.2-2.1.4 `Connectible Chains-forge-1.19.2-2.1.4.jar` (both)
- Construction Wand 1.19.2-2.10 `constructionwand-1.19.2-2.10.jar` (both)
- Control Engineering 0.2.0 `ControlEngineering-0.2.0.jar` (both)
- Controlling 10.0+7 `Controlling-forge-1.19.2-10.0+7.jar` (client)
- Cooking for Blockheads `cookingforblockheads-forge-1.19.2-13.3.4.jar` (both)
- Copper Drops 1.1 - 1.19-1.21+ `CopperDrops-1.1.jar` (both)
- Corpse [FORGE][1.19.2] Corpse 1.19.2-1.0.17 `corpse-forge-1.19.2-1.0.17.jar` (both)
- Corpse x Cosmetic Armor Reworked Compat 1.0.0 `cosmeticcorpsecompat-1.19.x-1.20.x-Forge-1.0.0.jar` (both)
- Corpse x Curios API Compat 1.20.4 `corpsecurioscompat-1.18.x-1.20.x-Forge-2.2.2.jar` (both)
- Cosmetic Armor Reworked `CosmeticArmorReworked-1.19.2-v1a.jar` (both)
- Create 1.19.2-0.5.1.i `create-1.19.2-0.5.1.i.jar` (both)
- Create : Gravity 1.2.0 `create_gravity-1.19.2-1.2.0-all.jar` (both)
- Create : Misc & Things 4.0A `create_misc_and_things_ 1.19.2_4.0A.jar` (both)
- Create Compact Exp `nocube's_create_compact_exp_1.0.4_forge_1.19.2.jar` (both)
- Create Compressed 2.0.0 `create_compressed-2.0.0-forge-1.19.2.jar` (both)
- Create Confectionery `create-confectionery1.19.2_v1.0.9.jar` (both)
- Create Crafts & Additions createaddition-forge-1.19.2-1.2.3 `createaddition-1.19.2-1.2.3.jar` (both)
- Create Deco `createdeco-1.3.3-1.19.2.jar` (both)
- Create Goggles (Create Plus) 0.5.5.g `creategoggles-1.19.2-0.5.5.g-[FORGE].jar` (both)
- Create Guardian Beam Defense 1.2.3b `Create-Guardian-Beam-Defense-1.2.3b.jar` (both)
- Create Mechanical Extruder 1.19.2-1.5.7.e-44 `create_mechanical_extruder-1.19.2-1.5.7.e-44.jar` (both)
- Create Questing 1.0.0 `Create_Questing-FORGE-1.19.2-1.0.0.jar` (client)
- Create Recycle Everything `create_recycle_1.0.2_forge_1.19.2.jar` (both)
- Create Slice & Dice 2.4.0 `sliceanddice-forge-2.4.0.jar` (both)
- Create Waystone Recipes 1.19 / 1.20 `Create_Waystone_Recipes_1.19_v2.jar` (both)
- Create: Applied Kinetics 1.4-1.19.2 `createappliedkinetics-1.4-1.19.2.jar` (both)
- Create: Bells & Whistles 0.4.4-1.19.2-forge `bellsandwhistles-v0.4.4-1.19.2.jar` (both)
- Create: Central Kitchen 1.3.11.c `create_central_kitchen-1.19.2-for-create-0.5.1.f-1.3.11.c.jar` (both)
- Create: Copper Splashing `Create_Copper_Splashing_v2.jar` (both)
- Create: Copycats+ 2.2.2+mc.1.19.2-forge `copycats-2.2.2+mc.1.19.2-forge.jar` (both)
- Create: Crystal Clear 1.19.2-0.2.a `create_crystal_clear-0.2.1-1.19.2.jar` (both)
- Create: Deep Dark 1.7.0 `create_deep_dark-1.7.0-forge-1.19.2.jar` (both)
- Create: Design n' Decor 0.4.0 `design_decor-0.4-1.19.2.jar` (both)
- Create: Dreams n' Desires 1.2cBetaMidDev `Create-DnDesire-1.19.2-1.2c.Beta Mid-Dev.jar` (both)
- Create: Dynamic Village 0.4-1.19.2 `dynamicvillage-v0.4-1.19.2.jar` (both)
- Create: Easy Stone Generators 1.0.0 `create_generators-1.0.0-forge-1.19.2.jar` (both)
- Create: Enchantment Industry 1.2.9.e `create_enchantment_industry-1.19.2-for-create-0.5.1.f-1.2.9.e.jar` (both)
- Create: Extended Cogwheels  2.1.1-1.19.2-0.5.1.f-forge `extendedgears-2.1.1-1.19.2-0.5.1.f-forge.jar` (both)
- Create: Factory 0.0.2-1.19.2 `create_factory-0.0.2-1.19.2.jar` (both)
- Create: Fishing Bobber Detector | Automatic Fishing with Create `bobberdetector-0.1.9-1.19.2.jar` (both)
- Create: Framed 1.4.5.1+1.19.2-forge `createframed-1.19.2-1.4.5.1.jar` (both)
- Create: Interiors 0.5.6+forge-mc1.19.2 `interiors-0.5.6+forge-mc1.19.2-build.105.jar` (both)
- Create: Liquid Fuel 2.1.1-1.19.2 `createliquidfuel-2.1.1-1.19.2.jar` (server)
- Create: Netherless (Forge) 1.3.0 `create_netherless-1.19.2-1.3.jar` (both)
- Create: Oxidized 0.1.1 `create_oxidized-1.19.2-0.1.1.jar` (both)
- Create: Power Loader 1.5.0-mc1.19.2 `create_power_loader-1.5.0-mc1.19.2.jar` (both)
- Create: Steam 'n' Rails 1.6.6+forge-mc1.19.2 `Steam_Rails-1.6.6+forge-mc1.19.2.jar` (both)
- Create: Tweaked Controllers 1.19.2-1.2.4 `create_tweaked_controllers-1.19.2-1.2.4.jar` (both)
- Create: Ultimate Factory 1.9.0 `create_ultimate_factory-1.9.0-forge-1.19.2.jar` (both)
- Create: Vintage Improvements 1.19.2-0.2.0.3 `vintageimprovements-1.19.2-0.2.0.3.jar` (both)
- CreativeCore 2.11.28 `CreativeCore_FORGE_v2.11.28_mc1.19.2.jar` (both)
- creativeengineering `creativeengineering-1.0.0.jar` (both)
- Curios API (Forge/NeoForge) `curios-forge-1.19.2-5.1.6.4.jar` (both)
- Customizable Elytra forge-1.7.4-1.19.0 `customizableelytra-1.19.0-1.7.4.jar` (both)
- Dave's Building Extended `dbExtended-1.19.2-6.0.1.jar` (both)
- Death Knell 6.0.3 `DeathKnell-Forge-1.19.2-6.0.3.jar` (server)
- Decorative Blocks `Decorative Blocks-forge-1.19.2-3.0.0.jar` (both)
- Delightful 3.4.1-1.19.2 `Delightful-1.19.2-3.4.1.jar` (both)
- Detail Armor Bar [Forge] 2.6.4+1.19.2-forge `DetailArmorBar-2.6.4+1.19.2-forge.jar` (client)
- Dimensional Gravity `Dimensional Gravity 1.0.1 - 1.19.2.jar` (both)
- Display Delight 1.2.0 `displaydelight-1.2.0.jar` (both)
- Distant Horizons: A Level of Detail mod 3.0.2-b-1.19.2 `DistantHorizons-3.0.2-b-1.19.2-fabric-forge.jar` (both)
- Do a Barrel Roll 2.6.2+1.19-forge `do-a-barrel-roll-2.6.2+1.19.2-forge.jar` (both)
- Domestication Innovation 1.6.1 `domesticationinnovation-1.6.1-1.19.2.jar` (both)
- Don't void Arrows 1.1.0 `don't void arrows V.1.1-1.19.2.jar` (both)
- Dramatic Doors 1.19.2-3.2.7 `DramaticDoors-QuiFabrge-1.19.2-3.2.7.jar` (both)
- Durability Tooltip 1.1.6a-forge-mc1.19 `durabilitytooltip-1.1.6a-forge-mc1.19.jar` (client)
- 'Dustrial Decor `DustrialDecor-1.3.3-1.19.2.jar` (both)
- Dynamic Villager Trades `dynamicvillagertrades-1.2.3-forge-1.19.2.jar` (both)
- Easy Elytra Takeoff 1.19.2-4.2-fabric+forge+neo `easyelytratakeoff-1.19.2-4.2.jar` (both)
- Easy Magic v4.3.3-1.19.2-Forge `EasyMagic-v4.3.3-1.19.2-Forge.jar` (both)
- Effective (Forge) `effective_fg-1.3.4.jar` (client)
- Effishiency 1.19.2-1.1.1 `effishiency-1.19.2-1.1.1.jar` (both)
- Elytra Bombing [Forge] `ElytraBombing-Forge-1.19.2-1.0.0.jar` (both)
- Elytra Slot 6.1.2+1.19.2 `elytraslot-forge-6.1.2+1.19.2.jar` (both)
- Embeddium (Rubidium) Extra 0.4.19+mc1.19.2-build.105 `rubidium-extra-0.4.19+mc1.19.2-build.105.jar` (client)
- Enchantment Descriptions `EnchantmentDescriptions-Forge-1.19.2-13.0.20.jar` (client)
- Ender Crop `endercrop-1.19.2-1.7.0-beta.jar` (both)
- Ender Storage 1.8.+ 2.10.1.181 `EnderStorage-1.19.2-2.10.1.181-universal.jar` (both)
- Ender's Delight 1.19-1.2.2 `endersdelight-1.19-1.2.2.jar` (both)
- Enderdragon Loot `dragonloot-1.1.15-1.19.2-forge.jar` (both)
- Engineer's Decor `engineersdecor-1.19.2-forge-1.3.29.jar` (both)
- Engineers Delight TMTED 1.19.2 R.1.3 `Engineers Delight 1.19.2 R.1.3.jar` (both)
- Entity Culling Fabric/Forge 1.6.1 `entityculling-forge-1.6.1-mc1.19.2.jar` (client)
- Etched [Forge 1.19.2] Etched 2.3.2 `etched-forge-2.3.2.jar` (both)
- Every Compat (Wood Good) 1.19.2-2.5.36 `everycomp-1.19.2-2.5.36.jar` (both)
- Everything is Copper `everythingcopper-1.19.2-2.3.4.jar` (both)
- Explorer's Compass 1.19.2-1.3.0-forge `ExplorersCompass-1.19.2-1.3.0-forge.jar` (both)
- Exposure 1.6.0 `exposure-1.19.2-1.6.0-forge.jar` (both)
- Fairy Lights fairylights-6.0.1-1.19.2 `fairylights-6.0.1-1.19.2.jar` (both)
- Fantasy's Furniture 6.7.0 `fantasyfurniture-1.19.2-6.7.0.jar` (both)
- Farmer's Delight 1.19.2-1.2.4 `FarmersDelight-1.19.2-1.2.4.jar` (both)
- Farmers Structures `FarmersStructures-1.0.0-1.19.2.jar` (both)
- Fast Leaf Decay `FastLeafDecay-30.jar` (both)
- FastFurnace `FastFurnace-1.19.2-7.0.0.jar` (both)
- FastWorkbench `FastWorkbench-1.19.2-7.1.4.jar` (both)
- Felsic Gear 1.0.0 `Felsic Gear 1.0.0  - 1.19.2.jar` (both)
- FerriteCore ((Neo)Forge) 5.0.3-forge `ferritecore-5.0.3-forge.jar` (both)
- Fish On The Line 1.19.2-3.2-fabric+forge+neo `fishontheline-1.19.2-3.2.jar` (both)
- Flower Patch `FlowerPatch-forge-1.19.2-2.0.3.jar` (both)
- Forgiving Void `forgivingvoid-forge-1.19-7.0.0.jar` (both)
- FramedBlocks 6.8.6 `FramedBlocks-6.8.6.jar` (both)
- Friendly Griefing 1.19-1.0.2 `FriendlyGriefing-1.19-1.0.2.jar` (both)
- FTB Library (NeoForge) `ftb-library-forge-1902.4.1-build.236.jar` (both)
- FTB Quests (NeoForge) `ftb-quests-forge-1902.5.10-build.497.jar` (both)
- FTB Teams (NeoForge) `ftb-teams-forge-1902.2.14-build.123.jar` (both)
- Fullblock Energistics forge-1.7.1-1.19.2 `fulleng-forge-1.7.1-1.19.2.jar` (both)
- Furnace Recycle 1.19.2-2.2-fabric+forge+neo `furnacerecycle-1.19.2-2.2.jar` (both)
- GeckoLib 3.1.40 `geckolib-forge-1.19-3.1.40.jar` (both)
- Geode+ [Forge 1.19.2] 1.1.8 `geodeforge-1.1.8-1.19.2.jar` (both)
- Geophilic Reforged – Biome Additions 1.2.0 `GeophilicReforged-v1.2.0.jar` (both)
- Golems Are Friends Not Fodder 3 `golemsarefriends-1.19.2-0.1.0.1.jar` (both)
- Handcrafted 2.0.6 `handcrafted-forge-1.19.2-2.0.6.jar` (both)
- Hearths v1.0.0-mc1.19u1.19.3 `hearths-v1.0.0-mc1.19u1.19.3.jar` (both)
- Heartstone 1.19.2-1.1.2 `heartstone-1.19.2-1.1.2.jar` (both)
- HT's TreeChop 0.19.1 `TreeChop-1.19.2-forge-0.19.1.jar` (both)
- Iceberg [Neo/Forge] 1.1.4 `Iceberg-1.19.2-forge-1.1.4.jar` (client)
- ImmediatelyFast 1.4.0+1.19.2-forge `ImmediatelyFast-Forge-1.4.0+1.19.2.jar` (client)
- Immersive Armors [Fabric/Forge] 1.5.6+1.19.2 `immersive_armors-1.5.6+1.19.2-forge.jar` (both)
- Immersive Engineering 1.19.2-9.2.4-170 `ImmersiveEngineering-1.19.2-9.2.4-170.jar` (both)
- Immersive Paintings [Fabric/Forge] 0.6.7+1.19.2 `immersive_paintings-0.6.7+1.19.2-forge.jar` (both)
- Immersive Petroleum `ImmersivePetroleum-1.19.2-4.2.0-29b.jar` (both)
- Immersive Posts 4.3.0-8 `ImmersivePosts-1.19.2-4.3.0-8.jar` (both)
- Immersive Weathering [FORGE] `immersive_weathering-1.19.2-1.2.10-forge.jar` (both)
- Incubation 3.0.1 `incubation-1.19.2-3.0.1.jar` (both)
- Iron Fishing Rods 1.0.0 `Iron Fishing Rods 1.0.0 - 1.19.2.jar` (both)
- Item Filters 1902.2.9-build.51 `item-filters-forge-1902.2.9-build.51.jar` (both)
- Item Highlighter [Neo/Forge] 1.1.4 `Highlighter-1.19.1-1.1.4.jar` (client)
- ItemPhysic Full 1.6.7 `ItemPhysic_FORGE_v1.6.7_mc1.19.2.jar` (both)
- Just Another Rotten Flesh to Leather Mod 1.4.3 `JRFTL [1.19.1]-1.4.3.jar` (both)
- Just Enough Beacons Reforged [Forge | Fabric | NeoForge] `JustEnoughBeacons-Forge-1.19+-1.1.2.jar` (client)
- Just Enough Breeding (JEBr) `justenoughbreeding-forge-1.19.2-1.4.0.jar` (client)
- Just Enough Effect Descriptions (JEED) 1.19.2-2.1.4 `jeed-1.19.2-2.1.4.jar` (client)
- Just Enough Immersive Multiblocks 1.19.2-0.0.3 `jeimultiblocks-1.19.2-0.0.3.jar` (client)
- Just Enough Items (JEI) 11.8.1.1034 `jei-1.19.2-forge-11.8.1.1034.jar` (client)
- Just Enough Professions (JEP) 2.0.2 `JustEnoughProfessions-forge-1.19.2-2.0.2.jar` (client)
- Just Enough Repair Materials (JERM) 1.19.2-1.2 `jerm-1.19.2-1.2.jar` (client)
- Just Enough Resources (JER) 1.2.3.243 `JustEnoughResources-1.19.2-1.2.3.243.jar` (client)
- Just Enough Sculk Sensor `jess-1.19.2-forge-1.0.0.jar` (client)
- Kiwi 🥝 (Neo/Forge) 8.3.6 `Kiwi-1.19.2-forge-8.3.6.jar` (both)
- Konkrete 1.8.0-1.19-1.19.2-forge `konkrete_forge_1.8.0_MC_1.19-1.19.2.jar` (client)
- Kotlin for Forge 3.12.0 `kotlinforforge-3.12.0-all.jar` (both)
- KubeJS 1902.6.2-build.73+forge `kubejs-forge-1902.6.2-build.73.jar` (both)
- KubeJS + CC: Tweaked 1902-1.0.2-beta `kjscc-1902-1.0.2-beta.jar` (both)
- KubeJS Botania `kubejs_botania-1.3.1-forge.jar` (both)
- KubeJS Create 1902.2.4-build.36+forge `kubejs-create-forge-1902.2.4-build.36.jar` (both)
- KubeJS CSV `kubejs_csv-1.18.2~1.20.1-1.0.0.jar` (both)
- KubeJS Delight 1.19.2-1.1.2 `kubejsdelight-1.19.2-1.1.2.jar` (both)
- KubeJS Immersive Engineering 1902.2.3-build.18 `kubejs-immersive-engineering-1902.2.3-build.18.jar` (both)
- Legendary Tooltips [Neo/Forge] `LegendaryTooltips-1.19.2-forge-1.4.0.jar` (client)
- [Let's Do] API  1.1.0b-forge `doapi-1.1.0b.jar` (both)
- [Let's Do] Vinery Vinery - 1.3.10 - FORGE - 1.19.2 `letsdo-vinery-forge-1.3.10.jar` (both)
- Lightman's Currency 1.19.2-2.2.1.3g `lightmanscurrency-1.19.2-2.2.1.3g.jar` (both)
- Lightman's Discord Integration 1.19.2-0.2.0.3 `lightmansdiscord-1.19.2-0.2.0.3-server.jar` (server)
- Little Contraptions [Forge] 1.19.2.2 `littlecontraptions-forge-1.19.2.2.jar` (both)
- Little Logistics 1.4.0 `littlelogistics-mc1.19.2-v1.4.0.jar` (both)
- Loading Protection `loadingprotection-1.0.2-forge-1.19.2.jar` (server)
- LootJS: KubeJS Addon 1.19.2-2.9.1+forge `lootjs-forge-1.19.2-2.9.1.jar` (both)
- Lootr (Forge & NeoForge) 0.4.28.75 `lootr-forge-1.19-0.4.29.76.jar` (both)
- Lucky's Wardrobe `wardrobe-1.0.3-1.19.2.jar` (both)
- MCA Reborn [Fabric/Forge] 7.5.20+1.19.2 `minecraft-comes-alive-7.5.20+1.19.2-universal.jar` (both)
- MemoryLeakFix v1.0.0 `memoryleakfix-forge-1.17+-1.0.0.jar` (both)
- MES - Moog's End Structures 1.3.1-1.19.2-forge `mes-1.3.1-1.19.2-forge.jar` (both)
- Metal Fences 1.0.1 `MetalFences-FORGE-1.19.2-1.0.1.jar` (both)
- MmmMmmMmmMmm (Target Dummy) MmmMmmMmmMmm-1.19.2-1.7.1 `dummmmmmy-1.19.2-1.7.1.jar` (both)
- Mod Name Tooltip `modnametooltip-1.20.1-1.20.0.jar` (client)
- Momentum Protection Enchantment [Forge] 1.19.2-0.0.1 `momentumprotection-1.19.2-0.0.1.jar` (both)
- Monobank 1.1.3 `monobank-1.19.2-1.1.3.jar` (both)
- Moonlight Lib 1.19.2-2.3.7 `moonlight-1.19.2-2.3.7-forge.jar` (both)
- More Immersive Wires 1.19-1.1.3 `more-immersive-wires-1.19.2-1.1.3.jar` (both)
- More Mob Variants 1.3.0 `moremobvariants-forge+1.19.2-1.3.0.1.jar` (both)
- MoreJS 1.19.2-0.3.0+forge `morejs-forge-1.19.2-0.3.0.jar` (both)
- Mosaic Masonry 1.1 `mosaic_masonry-1.1.jar` (both)
- Mouse Tweaks 1.19-2.23-forge `MouseTweaks-forge-mc1.19-2.23.jar` (client)
- Moyai 1.19.2-2.0.1 `moyai-1.19.2-2.0.1.jar` (both)
- Myrtrees `myrtrees-forge-1.2.0-build.32.jar` (both)
- Mystical Oak Tree `mysticaloaktree-1.19.2-1.10.jar` (both)
- Nametag Crafting 1.0+mod `name-tag-crafting-recipe-mod-1.0 (3).jar` (both)
- Nature's Compass 1.19.2-1.10.0-forge `NaturesCompass-1.19.2-1.10.0-forge.jar` (both)
- Nether's Delight 1.19-3.1 `NethersDelight-1.19-3.1.jar` (both)
- Nethered End Portal End Portal 1.19.2 ver1.2 `endportal-1.19.2-ver1.2.jar` (both)
- NetherPortalFix `netherportalfix-forge-1.19-10.0.1.jar` (both)
- Nock Enough Arrows 1.19.2 - 1.2.0 `nock_enough_arrows-1.19.2-1.2.0.jar` (both)
- Not Enough Animations 1.12.2 `notenoughanimations-forge-1.12.2-mc1.19.2.jar` (client)
- Not Enough Recipe Book [NERB] 0.3 `nerb-1.19.2-0.3-FORGE.jar` (both)
- Nullscape 1.2.2 `Nullscape_1.19.3_v1.2.2.jar` (both)
- Old Guns Mod `oldguns-1.19.2-3.7.3-47.jar` (both)
- Ore Excavation `OreExcavation-1.11.166.jar` (both)
- Panorama [1.19.2] [Forge] Panorama 1.3.0 `panorama-1.3.0 - 1.19.2.jar` (client)
- Patchouli 1.19.2-77-forge `Patchouli-1.19.2-77.jar` (both)
- Per-Dimension Game Rules `PerDimensionGameRules-1.19.2-forge-1.2.0.jar` (both)
- Philip's Ruins 1.19.2-10.8 `PhilipsRuins1.19.2-10.8.jar` (both)
- Pierce Arrow `piercearrow-1.19.2-2.0.0.jar` (both)
- Placebo `Placebo-1.19.2-7.4.1.jar` (both)
- PneumaticCraft: Repressurized pneumaticcraft-repressurized v1.19.2-4.3.15 `pneumaticcraft-repressurized-1.19.2-4.3.15-52.jar` (both)
- Pollen [Forge 1.19.2] Pollen 2.1.0 `pollen-forge-2.1.0.jar` (both)
- Polymorph (Fabric/Forge/Quilt) 0.46.6+1.19.2 `polymorph-forge-0.46.6+1.19.2.jar` (both)
- Polymorphic Energistics forge-0.1.1-1.19.2 `polyeng-forge-0.1.1-1.19.2.jar` (both)
- Ponder for KubeJS 1.19.2-1.2.0+forge `ponderjs-1.19.2-1.2.0.jar` (client)
- Portable Mobs 1.2.1 for Forge 1.19 `portablemobs-1.2.1-forge-mc1.19.jar` (both)
- Portable Wardrobes (Easy Armor Swap) `portablewardrobearmorswap-1.0.2-forge-1.19.2.jar` (both)
- Potion Bundles 1.6 `potionbundles-1.19.1-1.6.jar` (both)
- Presence Footsteps (Forge) 1.19.2-1.6.4.1 `PresenceFootsteps-1.19.2-1.6.4.1-forge.jar` (client)
- Pretty Pipes 1.13.6 `PrettyPipes-1.13.6.jar` (both)
- Pretty Pipes: Fluids `ppfluids-1.19.2-2.0.1.jar` (both)
- Prism [Neo/Forge] 1.0.2 `Prism-1.19.1-1.0.2.jar` (client)
- Project Red - Core 4.19.0-beta+33 `ProjectRed-1.19.2-4.19.0-beta+33-core.jar` (both)
- Project Red - Fabrication 4.19.0-beta+33 `ProjectRed-1.19.2-4.19.0-beta+33-fabrication.jar` (both)
- Project Red - Illumination 4.19.0-beta+33 `ProjectRed-1.19.2-4.19.0-beta+33-illumination.jar` (both)
- Project Red - Integration 4.19.0-beta+33 `ProjectRed-1.19.2-4.19.0-beta+33-integration.jar` (both)
- Project Red - Transmission 4.19.0-beta+33 `ProjectRed-1.19.2-4.19.0-beta+33-transmission.jar` (both)
- Puzzles Lib v4.4.3-1.19.2-Forge `PuzzlesLib-v4.4.3-1.19.2-Forge.jar` (both)
- Quark 1.19.2-3.4-418 `Quark-3.4-418.jar` (both)
- Quark Delight `quark_delight_1.0.0_forge_1.19.2.jar` (both)
- Quark Engineering `QuarkEngineering.jar` (both)
- Quark Oddities 1.18 `QuarkOddities-1.18.jar` (both)
- Quests Additions (Forge) `questsadditions-1.19.2-1.4.2.jar` (both)
- Redstone Gates `gates-1.8.0.jar` (both)
- Regrowth `Regrowth-1.19-41.1.31.1.jar` (both)
- Resourceful Lib 1.1.24 `resourcefullib-forge-1.19.2-1.1.24.jar` (both)
- Responsive Shields 2.3 `responsiveshields-2.3-mc1.18-19-20.x.jar` (both)
- Rhino 1902.2.3-build.284+forge `rhino-forge-1902.2.3-build.284.jar` (both)
- Rubidium 0.6.2c `rubidium-mc1.19.2-0.6.2c.jar` (client)
- Rustic Delight 1.3.0 `rusticdelight-forge-1.19.2-1.3.0.jar` (both)
- Scholar Unofficial Backport `scholar-1.19.2-1.0.0-forge.jar` (both)
- Sculk Transporting v1.1 `sculktransporting-1.19.2-1.1.jar` (both)
- SeasonHud 1.19.2-2.0.4 `seasonhud-forge-1.19.2-2.0.4.jar` (both)
- SebastrnLib 2.0.2 `sebastrnlib-2.0.2.jar` (both)
- Second Chance (Forge) Release 1.5.1 for Minecraft 1.19 `secondchanceforge-1.19-1.5.1.jar` (both)
- Security Craft v1.9.6.1 `[1.19.2] SecurityCraft v1.9.6.1.jar` (both)
- Separated Leaves 2.4.0-forge-1.19.2 `separatedleaves-2.4.0-forge-1.19.2.jar` (both)
- Serene Seasons 8.1.0.24 `SereneSeasons-1.19.2-8.1.0.24.jar` (both)
- Simple Backups 1.19.1-2.1.12 `SimpleBackups-1.19.1-2.1.12.jar` (server)
- Simple Hats 1.19.2-0.3.2 `simplehats-forge-1.19.2-0.3.2.jar` (both)
- Simple Netherite Horse Armor 1.19-1.0.4 `netherite_horse_armor-forge-1.19-1.0.4.jar` (both)
- Sit v1.3.3 `sit-1.19-1.3.3.jar` (both)
- Smaller Nether Portals 1.19.2-3.6-fabric+forge+neo `smallernetherportals-1.19.2-3.6.jar` (both)
- Snow Under Trees v1.3.1 `snowundertrees-1.19.2-1.3.1.jar` (both)
- Sooty Chimneys 1.2.1 `sootychimneys-1.19.2-1.2.1.jar` (both)
- Sophisticated Backpacks 1.19.2-3.20.2.1035 `sophisticatedbackpacks-1.19.2-3.20.2.1035.jar` (both)
- Sophisticated Core 1.19.2-0.6.4.730 `sophisticatedcore-1.19.2-0.6.4.730.jar` (both)
- Spice of Life: Apple Pie Edition `solapplepie-1.19.2-2.2.0.jar` (both)
- Spyglass Improvements: Zoom, Quick Access... [Fabric/NeoForge] 1.5.12+mc1.19+forge `spyglass_improvements-forge-1.5.12+mc1.19+forge.jar` (client)
- Stardew Fishing v1.3 (1.19.2) `stardew_fishing-1.19.2-1.3-all.jar` (both)
- Storage Delight (Forge & Neoforge) 25.12.09-1.19-forge `storagedelight-25.12.09-1.19-forge.jar` (both)
- Storage Drawers 11.4.1 `StorageDrawers-1.19.2-11.4.1.jar` (both)
- SuperMartijn642's Config Lib 1.1.8-forge-mc1.19 `supermartijn642configlib-1.1.8-forge-mc1.19.jar` (both)
- SuperMartijn642's Core Lib 1.1.21-forge-mc1.19.2 `supermartijn642corelib-1.1.21-forge-mc1.19.2.jar` (both)
- Supplementaries 1.19.2-2.4.20 `supplementaries-1.19.2-2.4.20.jar` (both)
- Supplementaries Squared `suppsquared-1.19.2-1.1.1.jar` (both)
- Survivality 1.2.4 `survivality-1.19.2-1.2.4-forge.jar` (both)
- SwingThroughGrass `swingthroughgrass-1.19.2-1.10.0.jar` (both)
- Tactical Fishing 1.2 `TacticalFishing-1.19.x2-v1.2.jar` (both)
- Tax Free Levels 1.4.23 `TaxFreeLevels-1.4.23-forge-1.20.1.jar` (server)
- Tectonic 2.3.5a `tectonic-forge-1.19-2.3.5a.jar` (both)
- Terralith 2.3.12 `Terralith_1.19.3_v2.3.12.jar` (both)
- The Dreamcatcher 1.0.0 `dreamcatcher mod.jar` (both)
- The Missing Villages 3.0.0-1.19.2 `themissingvillages-3.0.0-1.19.2-beta.jar` (both)
- Towns and Towers 1.10.0 `Towns-and-Towers-v.1.10-_FORGE-1.19.2_.jar` (both)
- Trade Cycling [FORGE][1.19.2] Trade Cycling 1.19.2-1.0.15 `trade-cycling-forge-1.19.2-1.0.15.jar` (both)
- Trash Cans 1.0.18-forge-mc1.19 `trashcans-1.0.18-forge-mc1.19.jar` (both)
- TrashSlot `trashslot-forge-1.19.2-12.1.0.jar` (both)
- Twigs 3.0.1 `twigs-forge-1.19.2-3.0.1.jar` (both)
- Via Romana: Infrastructure-Driven Fast Travel 1.1.3 `Via_Romana-1.19.2-1.1.3.jar` (both)
- Villagers Sell Animals [NoCube's Mods] `nocube's_villagers_sell_animals_1.2.1_forge_1.19.2.jar` (both)
- Vintage KubeJS 1.19.2-1.0.0rc-2 `vintage_kubejs-1.19.2-1.0.0rc-2.jar` (both)
- Wares 1.2.9 `wares-1.19.2-1.2.9.jar` (both)
- Waystones `waystones-forge-1.19.2-11.4.2.jar` (both)
- Waystones Teleport Pets 1.2 `WaystonesTeleportPets-1.19.2-1.19.4--1.2.jar` (both)
- WorldEdit 7.2.12 (Forge/Fabric for MC 1.19.2) `worldedit-mod-7.2.12.jar` (both)
- WTHIT Forge Edition forge-5.36.1 `wthit-1.19.2-forge-5.36.1.jar` (both)
- WTHIT Harvestability 2.1.0 `wthitharvestability-mc1.19.2-2.1.0.jar` (client)
- Xaero Zoomout 1.1.0 `XaeroZoomout-Forge-1.19-1.1.0.jar` (client)
- Xaero's Minimap forge-1.19.2-25.3.10 `xaerominimap-forge-1.19.2-25.3.10.jar` (client)
- Xaero's Minimap & World Map - Waystones Compatibility [Forge & NeoForge] 1.1 `xaeros_waystones_compatibility-1.1 - 1.19.2.jar` (both)
- Xaero's World Map forge-1.19.2-1.40.11 `xaeroworldmap-forge-1.19.2-1.40.11.jar` (client)
- YUNG's API (Forge/NeoForge) 1.19.2-Forge-3.8.10 `YungsApi-1.19.2-Forge-3.8.10.jar` (both)
- YUNG's Better Desert Temples (Forge/NeoForge) 1.19.2-Forge-2.2.2 `YungsBetterDesertTemples-1.19.2-Forge-2.2.2.jar` (both)
- YUNG's Better Dungeons (Forge/NeoForge) 1.19.2-Forge-3.2.2 `YungsBetterDungeons-1.19.2-Forge-3.2.2.jar` (both)
- YUNG's Better End Island (Forge/NeoForge) 1.19.2-Forge-1.0 `YungsBetterEndIsland-1.19.2-Forge-1.0.jar` (both)
- YUNG's Better Jungle Temples (Forge/NeoForge) 1.19.2-Forge-1.0.1 `YungsBetterJungleTemples-1.19.2-Forge-1.0.1.jar` (both)
- YUNG's Better Nether Fortresses (Forge/NeoForge) 1.19.2-Forge-1.0.6 `YungsBetterNetherFortresses-1.19.2-Forge-1.0.6.jar` (both)
- YUNG's Better Strongholds (Forge/NeoForge) 1.19.2-Forge-3.2.0 `YungsBetterStrongholds-1.19.2-Forge-3.2.0.jar` (both)
- YUNG's Better Witch Huts (Forge/NeoForge) 1.19.2-Forge-2.1.0 `YungsBetterWitchHuts-1.19.2-Forge-2.1.0.jar` (both)
- YUNG's Extras (Forge/NeoForge) 1.19.2-Forge-3.1.0 `YungsExtras-1.19.2-Forge-3.1.0.jar` (both)
- Yuushya Modelling 2.2.0 `yuushya-modelling-1.19.2-forge-2.2.0.jar` (both)

</details>

<details><summary>kubejs/: 687 added, 0 changed, 0 removed</summary>

*added (687)*

- `README.txt`
- `assets/create/textures/block/redstone_antenna.png`
- `assets/create/textures/block/redstone_antenna_powered.png`
- `assets/create/textures/block/redstone_bridge.png`
- `assets/create/textures/block/redstone_bridge_powered.png`
- `assets/create/textures/item/crushed_raw_aluminum.png`
- `assets/create_compressed/textures/block/crushed_aluminium_pile.png`
- `assets/creativeengineering/blockstates/` (39 files)
- `assets/creativeengineering/lang/en_us.json`
- `assets/creativeengineering/models/block/` (39 files)
- `assets/creativeengineering/models/item/` (76 files)
- `assets/creativeengineering/textures/block/dark_fire_0.png`
- `assets/creativeengineering/textures/block/dark_fire_0.png.mcmeta`
- `assets/creativeengineering/textures/block/dark_fire_1.png`
- `assets/creativeengineering/textures/block/dark_fire_1.png.mcmeta`
- `assets/creativeengineering/textures/block/layered_obsidian.png`
- `assets/creativeengineering/textures/block/prepared_flesh_block.png`
- `assets/creativeengineering/textures/block/coil_block/` (20 files)
- `assets/creativeengineering/textures/block/dust_pile/` (16 files)
- `assets/creativeengineering/textures/block/plate_block/` (11 files)
- `assets/creativeengineering/textures/entity/shield/` (14 files)
- `assets/creativeengineering/textures/item/` (65 files)
- `assets/creativeengineering/textures/mob_effect/magic_resistance.png`
- `assets/dragonloot/textures/item/dragon_scale.png`
- `assets/kubejs/lang/en_us.json`
- `assets/kubejs/textures/block/example_block.png`
- `assets/kubejs/textures/item/example_item.png`
- `assets/lightmanscurrency/textures/item/coin_copper.png`
- `assets/lightmanscurrency/textures/item/coin_diamond.png`
- `assets/lightmanscurrency/textures/item/coin_emerald.png`
- `assets/lightmanscurrency/textures/item/coin_gold.png`
- `assets/lightmanscurrency/textures/item/coin_iron.png`
- `assets/lightmanscurrency/textures/item/coin_netherite.png`
- `assets/minecraft/texts/minecraftsplashes.txt`
- `assets/minecraft/texts/splashes.txt`
- `assets/nock_enough_arrows/textures/item/redstone_torch_arrow.png`
- `assets/nock_enough_arrows/textures/item/soul_torch_arrow.png`
- `assets/pneumaticcraft/lang/en_us.json`
- `assets/pneumaticcraft/textures/block/compressed_iron_block.png`
- `assets/ponderjs_generated/lang/en_us.json`
- `assets/supplementaries/blockstates/speaker_block.json`
- `assets/supplementaries/models/block/speaker_block.json`
- `assets/supplementaries/models/custom/speaker.json`
- `assets/vintageimprovements/textures/item/aluminum_spring.png`
- `assets/vintageimprovements/textures/item/constantan_spring.png`
- `assets/vintageimprovements/textures/item/small_aluminum_spring.png`
- `assets/vintageimprovements/textures/item/small_constantan_spring.png`
- `client_scripts/armor_effects_tooltip.js`
- `client_scripts/fluid_jei.js`
- `client_scripts/jeichanges.js`
- `client_scripts/namechanges.js`
- `client_scripts/potion_buckets.js`
- `client_scripts/texture_tool.js`
- `client_scripts/tool_effects_tooltip.js`
- `client_scripts/tooltips.js`
- `config/client.properties`
- `config/common.properties`
- `config/dev.properties`
- `generation_scripts/sawmill.js`
- `generation_scripts/recipes/sawmill/` (211 files)
- `generation_scripts/worldgen/` (9 files)
- `generation_scripts/worldgen/biome_baselines/minecraft__overworld.json`
- `generation_scripts/worldgen/biome_baselines/minecraft__the_end.json`
- `generation_scripts/worldgen/biome_baselines/minecraft__the_nether.json`
- `recipes/food/bonemeal_broth.json`
- `recipes/recycle/sawmill_recycle_door.json`
- `recipes/recycle/sawmill_recycle_slab.json`
- `recipes/recycle/sawmill_recycle_stairs.json`
- `server_scripts/_lib/` (17 files)
- `server_scripts/cooking/chocolate.js`
- `server_scripts/cooking/cooking.js`
- `server_scripts/cooking/cultivated_meat.js`
- `server_scripts/cooking/golden.js`
- `server_scripts/economy/coin.js`
- `server_scripts/economy/trades.js`
- `server_scripts/engineering/` (24 files)
- `server_scripts/equipment/archery.js`
- `server_scripts/equipment/bullets.js`
- `server_scripts/equipment/dragon_autorepair.js`
- `server_scripts/equipment/end_gear.js`
- `server_scripts/equipment/shield.js`
- `server_scripts/equipment/tipped_arrows.js`
- `server_scripts/loot/` (10 files)
- `server_scripts/magic/` (9 files)
- `server_scripts/metal/metal_base_materials.js`
- `server_scripts/metal/metal_building.js`
- `server_scripts/metal/misc_metal_crafts.js`
- `server_scripts/other/dead_recipe_removal.js`
- `server_scripts/other/harvest.js`
- `server_scripts/other/misc_mods.js`
- `server_scripts/tags/` (10 files)
- `server_scripts/wood/ash.js`
- `server_scripts/wood/bark.js`
- `server_scripts/wood/sawdust.js`
- `server_scripts/wood/wood_types.js`
- `server_scripts/worldgen/biome_merges.js`
- `server_scripts/worldgen/biome_overrides.js`
- `server_scripts/worldgen/structure_overrides.js`
- `startup_scripts/_lib/block_dict.js`
- `startup_scripts/_lib/fluid_dict.js`
- `startup_scripts/_lib/item_dict.js`
- `startup_scripts/_lib/removed_items.js`
- `startup_scripts/changes/transition_items.js`
- `startup_scripts/cooking/potions.js`
- `startup_scripts/func/` (10 files)
- `startup_scripts/items/` (13 files)
- `startup_scripts/magic/magic_resistance.js`
- `startup_scripts/todo/create_ie_dict_additions.txt`
- `startup_scripts/todo/not_in_dict.txt`
- `startup_scripts/todo/recipes_to_remove.txt`
- `startup_scripts/todo/remove_list.txt`

</details>

<details><summary>config/: 305 added, 0 changed, 0 removed</summary>

*added (305)*

- `/` (140 files)
- `Advancedperipherals/general.toml`
- `Advancedperipherals/metaphysics.toml`
- `Advancedperipherals/peripherals.toml`
- `Advancedperipherals/world.toml`
- `YungsExtras/README.txt`
- `YungsExtras/forge-1_19/README.txt`
- `YungsExtras/forge-1_19/wishing_wells.json`
- `ae2/client.json`
- `ae2/common.json`
- `alexsmobs/` (88 files)
- `better_beacons/better_beacons-common.toml`
- `betterdeserttemples/README.txt`
- `betterdeserttemples/forge-1_19/README.txt`
- `betterdeserttemples/forge-1_19/armorstands.json`
- `betterdeserttemples/forge-1_19/itemframes.json`
- `betterfortresses/README.txt`
- `betterfortresses/forge-1_19/README.txt`
- `betterfortresses/forge-1_19/itemframes.json`
- `betterstrongholds/README.txt`
- `betterstrongholds/forge-1_19/README.txt`
- `betterstrongholds/forge-1_19/armorstands.json`
- `betterstrongholds/forge-1_19/itemframes.json`
- `betterstrongholds/forge-1_19/ores.json`
- `betterstrongholds/forge-1_19/rareblocks.json`
- `chunky/config.json`
- `ftbquests/quests/chapter_groups.snbt`
- `ftbquests/quests/data.snbt`
- `ftbquests/quests/chapters/` (10 files)
- `ftbquests/quests/reward_tables/` (12 files)
- `jei/ingredient-list-mod-sort-order.ini`
- `jei/recipe-category-sort-order.ini`
- `lightmanscurrency/MasterCoinList.json`
- `lightmanscurrency/PersistentTraders.json`
- `oreexcavation/block_groups.json`
- `oreexcavation/shapes.json`
- `oreexcavation/tool_overrides.json`
- `pneumaticcraft/MicromissileDefaults.cfg`
- `pneumaticcraft/PneumaticArmorHUDLayout.cfg`
- `pneumaticcraft/ProgrammingPuzzleBlacklist.cfg`
- `pneumaticcraft/thirdparty.cfg`
- `sereneseasons/fertility.toml`
- `sereneseasons/seasons.toml`
- `towns_and_towers/structure_enable_or_disable.json5`
- `towns_and_towers/structure_rarity.json5`
- `towns_and_towers/resources/t_and_t_waystones_patch_1.19.2.zip`
- `trades/lightmanscurrency/custom_banker_trades.json`
- `trades/lightmanscurrency/custom_cashier_trades.json`
- `trades/lightmanscurrency/custom_wandering_trader_trades.json`
- `vinery/config.json5`
- `waila/blacklist.json5`
- `waila/debug.json5`
- `waila/plugin_toggle.json5`
- `waila/waila_plugins.json5`
- `waila/extra/energy_blacklist.json5`
- `waila/extra/fluid_blacklist.json5`
- `waila/extra/item_blacklist.json5`
- `waila/extra/progress_blacklist.json5`
- `worldedit/worldedit.properties`

</details>

defaultconfigs/: 1 added, 0 changed, 0 removed:

*added (1)*

- `brickhopper-server.toml`

resourcepacks/: 27 added, 0 changed, 0 removed:

*added (27)*

- `/` (27 files)

shaderpacks/: 16 added, 0 changed, 0 removed:

*added (16)*

- `/` (14 files)
- `presets/BSL_v8.2.01-custom-high.txt`
- `presets/ComplementaryReimagined_r1.4-custom.txt`

### Removals

None.

