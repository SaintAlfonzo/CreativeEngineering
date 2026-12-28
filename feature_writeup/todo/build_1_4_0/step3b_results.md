<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 3b results: loading tips (2026-12-27)

Plan: [plan_1.4.0_build.md](../../plan_1.4.0_build.md). Rows: `interface #33`, `#44`, `#45`, `#47`, `#48`, `ui/loadingtips #2`, `#3`.

## 1. Tip fields

Tip files are read by `loadingtips/TipFiles` (Creative Common). All fields are optional; an override replaces the whole tip, fields included.

| Field | Meaning |
|---|---|
| `{key:key.sneak}` in the text | the key bound to that action. On the loading bar an unbound key shows the action's name; in chat it shows "Not Bound", with the action's name on hover |
| `weight` (tip or file, 0 to 100, default 1) | how often the tip comes, compared with weight 1 |
| `admin` | operators only (level 2) |
| `config`: `file:key.path`, or a list | hidden while a switch is false or 0; shown when it cannot be read |
| `dimension` | only after the player has been in that dimension |
| `values`: name to `file:key.path`, with `fallback` | `{name}` in the text shows the config value; the fallback shows when it cannot be read |

Loading screens answer from this game folder: configs, plus dimensions visited and operator level of earlier worlds, kept in
`config/creativecommon/loading_tips_seen.csv` (git-ignored). Chat asks the server, per player (player data). Players who were in the
Nether or the End before this build see those tips after their next visit.

## 2. Config and command

| File, section | Key | Default |
|---|---|---|
| creativecommon-common.toml `[chat_tips]` | `enabled` | true |
| | `minutes` | 20 |

`/playersettings tips`, `tips on`, `tips off`: each player's own switch, in single player too.

## 3. Held tips

| Tip | Why |
|---|---|
| CT-023 | B16, lunchbox button, not built |
| CT-121 | waits for the Harvestable review (B101) |
| CT-154 | waits for its review and Creative Frames; the framed block tooltip about schematics is unchanged for the same reason |
| CT-231 | text changes with B116 (step 6) |
| CT-233, CT-261, CT-268 | to be confirmed in game |
| CT-247 | B83, heavy stomping in the basin, not built |

Never shipped: CT-028, CT-062, CT-116, CT-200. CT-062, CT-261 and CT-268 also belong to jars that wait for the owner.

CT-208 (`creativecompat:jar_capacity`) and CT-238 (`creativedelight:fruit_tree_branches`) were added after the step: their work is built.

## 4. Shipped tips that later steps must update

| Tip | When |
|---|---|
| CT-021 "up to two flavors" | B51: the limit becomes 3 (step 4) |
| CT-129 grill skewers | B51, B103: Grill any meat (step 4) |
| CT-236 soils, CT-237 stems | B52 (step 4) |
| CT-102, CT-271 knife drops | B70, B71 |
| CT-152, CT-197, CT-274 dyeing | B63 |
| CT-241 "The brick Oven" | B105 oven names |

## 5. Shipped tips

Text changed from the approved one only where a key name replaces an action word: CT-025, CT-145, CT-172, CT-191, CT-228,
CT-248 and CT-249 ("Hold [key]", "[key] + right-click").

| Tip | Id | Fields |
|---|---|---|
| CT-052 | `creativecompat:fill_a_silt_pot_with_rooted_dirt_and_any` |  |
| CT-053 | `creativecompat:flower_boxes_can_hang_on_walls` |  |
| CT-055 | `creativecompat:shear_a_vine_to_stop_it_from_growing` | `creativecompat-common:vine_shearing.enabled` |
| CT-096 | `creativecompat:operators_can_look_at_barriers_structure` | admin, `creativecompat-common:wthit.operatorBlocks` |
| CT-099 | `creativecompat:glide_over_a_campfire_on_a_hay_bale_coal_or` | End |
| CT-100 | `creativecompat:animals_have_no_sex_or_gender_so_any_two_of` |  |
| CT-118 | `creativecompat:a_poisonous_potato_has_a_1_in_10_chance_to` |  |
| CT-120 | `creativecompat:shear_a_grass_block_to_stop_it_spreading_or` |  |
| CT-122 | `creativecompat:some_blocks_drop_nothing_or_something_else` | `creativecompat-common:wthit.silkTouch` |
| CT-131 | `creativecompat:an_me_kitchen_station_must_be_linked_to_an` |  |
| CT-134 | `creativecompat:stack_up_to_8_pancakes_and_top_them_with` |  |
| CT-140 | `creativecompat:a_quiver_holds_up_to_9_kinds_of_arrow_hold_r` |  |
| CT-141 | `creativecompat:corundum_clusters_bend_and_tint_beacon_beams` |  |
| CT-144 | `creativecompat:right_click_a_ladder_with_another_ladder_to` |  |
| CT-145 | `creativecompat:sneak_in_front_of_a_hollow_log_to_crawl` |  |
| CT-146 | `creativecompat:you_can_place_a_sponge_straight_onto_water` |  |
| CT-148 | `creativecompat:mud_brick_lattices_hold_water_without` |  |
| CT-149 | `creativecompat:land_on_a_feather_block_to_take_no_fall` |  |
| CT-150 | `creativecompat:light_crying_obsidian_for_a_soul_fire_that` |  |
| CT-151 | `creativecompat:put_a_creeper_skeleton_or_zombie_head_on_a` |  |
| CT-152 | `creativecompat:dye_item_frames_quivers_books_lunchboxes_and` |  |
| CT-153 | `creativecompat:place_a_second_framed_slab_or_panel_into_the` |  |
| CT-157 | `creativecompat:a_sleeping_bag_skips_the_night_without` |  |
| CT-158 | `creativecompat:a_natures_compass_guides_you_to_any_biome` |  |
| CT-159 | `creativecompat:give_your_pet_a_pet_bed_if_it_dies_it_comes` |  |
| CT-160 | `creativecompat:use_a_deed_of_ownership_on_your_pet_then_let` |  |
| CT-161 | `creativecompat:hook_a_mob_with_a_feather_on_a_stick_and` | `creativecompat-common:cats.featherHooksMobs` |
| CT-162 | `creativecompat:a_rotten_apple_turns_a_horse_into_a_zombie` |  |
| CT-163 | `creativecompat:bind_a_flute_to_your_horse_and_play_it_to` |  |
| CT-167 | `creativecompat:piles_of_books_near_an_enchanting_table` |  |
| CT-168 | `creativecompat:an_end_crystal_on_a_pedestal_where_a` | End |
| CT-170 | `creativecompat:make_your_own_music_discs_at_the_etching` |  |
| CT-171 | `creativecompat:an_album_cover_holds_nine_discs_and_an_album` |  |
| CT-172 | `creativecompat:a_boombox_plays_its_disc_while_you_carry_it` |  |
| CT-177 | `creativecompat:lay_gunpowder_as_a_fuse_trail_to_set_off_tnt` |  |
| CT-179 | `creativecompat:honeycomb_and_tallow_wax_copper_iron_and` |  |
| CT-180 | `creativecompat:hold_two_matchmakers_rings_and_use_one_on_a` |  |
| CT-181 | `creativecompat:catch_a_small_slime_in_a_bucket_it_jiggles` |  |
| CT-182 | `creativecompat:a_storage_crate_holds_640_items_of_any_kind` |  |
| CT-183 | `creativecompat:fill_a_feeding_trough_and_nearby_animals` |  |
| CT-184 | `creativecompat:pistons_can_push_chests_and_other_storage` |  |
| CT-185 | `creativecompat:obsidian_pressure_plates_only_trigger_for` |  |
| CT-187 | `creativecompat:an_ender_watcher_gives_a_redstone_signal` |  |
| CT-188 | `creativecompat:animals_wont_cross_grates_and_items_fall` |  |
| CT-189 | `creativecompat:cog_blocks_carry_analog_redstone_signals_in` |  |
| CT-190 | `creativecompat:a_powered_gold_door_or_trapdoor_locks_as_it` |  |
| CT-191 | `creativecompat:hold_shulker_shells_in_both_hands_and_sneak` | End |
| CT-192 | `creativecompat:wrap_items_in_a_present_with_a_note_only_the` |  |
| CT-193 | `creativecompat:sacks_keep_their_contents_when_picked_up_but` |  |
| CT-194 | `creativecompat:rename_a_key_to_set_its_code_then_lock_safes` |  |
| CT-195 | `creativecompat:a_faucet_empties_the_cauldron_jar_tank_hive` |  |
| CT-196 | `creativecompat:bellows_speed_up_furnaces_smokers_kilns_and` |  |
| CT-197 | `creativecompat:soap_washes_dye_wax_rust_and_oxidation_off` |  |
| CT-198 | `creativecompat:right_click_bamboo_spikes_with_a_lingering` |  |
| CT-199 | `creativecompat:right_click_a_globe_to_read_your_x_and_z` | `supplementaries-client:blocks.globe.show_coordinates` |
| CT-201 | `creativecompat:catch_small_animals_and_most_babies_in_a` |  |
| CT-202 | `creativecompat:push_a_flint_block_past_an_iron_block_with_a` |  |
| CT-203 | `creativecompat:bombs_hurt_mobs_but_break_only_fragile` |  |
| CT-204 | `creativecompat:a_trowel_places_a_random_block_from_your` |  |
| CT-206 | `creativecompat:a_warp_stone_teleports_you_to_your_waystones` |  |
| CT-226 | `creativecompat:when_you_die_your_corpse_keeps_your_items` | `creativecompat-common:corpses.enabled` |
| CT-227 | `creativecompat:a_village_that_loses_5_iron_golems_within_10` | `creativecompat-common:golems.enabled` |
| CT-228 | `creativecompat:kill_everything_a_monster_box_spawns_for_a` | `creativecompat-common:monster_box.vaultMode` |
| CT-229 | `creativecompat:drop_an_item_on_the_trash_slot_beside_your` |  |
| CT-230 | `creativecompat:press_shift_t_over_an_item_or_while_looking` |  |
| CT-232 | `creativecompat:lost_a_pet_or_its_bed_place_wear_or_hold_a` |  |
| CT-273 | `creativecompat:banners_can_hang_under_blocks_and_from_rope` |  |
| CT-274 | `creativecompat:right_click_a_belt_sail_seat_toolbox_fridge` |  |
| CT-275 | `creativecompat:a_faucet_on_a_water_source_or_a_waterlogged` |  |
| CT-276 | `creativecompat:blow_air_through_a_wet_sponge_next_to_soap` |  |
| CT-277 | `creativecompat:mix_treats_of_one_family_in_a_jar_such_as` |  |
| CT-280 | `creativecompat:feed_a_horse_sugar_cubes_for_30_seconds_of` |  |
| CT-020 | `creativedelight:a_placeable_line_on_a_food_means_it_can_go` | `creativedelight-common:qol.placeableTooltips` |
| CT-021 | `creativedelight:a_food_takes_up_to_two_flavors_seasonings_or` |  |
| CT-022 | `creativedelight:a_can_holds_several_servings_its_tooltip` | `creativedelight-common:canning.enabled` |
| CT-024 | `creativedelight:cooking_stations_put_empty_bottles_bowls_and` | `creativedelight-common:cooking.stallWhenFull`, `creativedelight-common:cooking.remainderBuffer` |
| CT-025 | `creativedelight:left_click_a_cooking_pot_or_kettle_with_an` |  |
| CT-026 | `creativedelight:cooking_pots_kettles_jars_sacks_safes` | `creativedelight-common:qol.cookwareKeepContents` |
| CT-029 | `creativedelight:hold_chopsticks_and_eat_a_roll_or_fish_dish` |  |
| CT-030 | `creativedelight:farmer_villagers_tend_crops_on_rich_farmland` |  |
| CT-031 | `creativedelight:use_a_fishing_net_on_kelp_or_seagrass_shrimp` |  |
| CT-034 | `creativedelight:jam_and_jello_blocks_of_the_same_fruit_stick` |  |
| CT-036 | `creativedelight:up_to_four_mason_jars_of_the_same_kind_place` |  |
| CT-037 | `creativedelight:salt_grows_on_a_salt_dust_block_beside_water` |  |
| CT-039 | `creativedelight:frogspawn_can_only_be_picked_up_by_breaking` |  |
| CT-040 | `creativedelight:ghost_peppers_grow_only_on_soul_soil_rich` | Nether |
| CT-046 | `creativedelight:right_click_ripe_crops_to_harvest_and` |  |
| CT-048 | `creativedelight:watering_cans_come_in_six_tiers_copper_to` |  |
| CT-049 | `creativedelight:load_fertilizer_from_your_off_hand_into_a` |  |
| CT-050 | `creativedelight:refill_a_watering_can_from_any_water_source` |  |
| CT-075 | `creativedelight:rain_puts_a_campfire_out_unless_coal` | `creativedelight-common:campfire.rainDouses` |
| CT-076 | `creativedelight:soul_campfires_keep_burning_in_the_rain` |  |
| CT-102 | `creativedelight:kill_mobs_with_a_knife_for_extra_drops_ender` | End |
| CT-103 | `creativedelight:kill_sheep_with_a_knife_for_a_chance_at_a` |  |
| CT-104 | `creativedelight:guardians_drop_a_shell_you_can_cut_into` |  |
| CT-105 | `creativedelight:wild_sea_grapes_grow_on_the_floor_of_warm` |  |
| CT-106 | `creativedelight:place_a_mushroom_on_rich_soil_and_it_slowly` |  |
| CT-107 | `creativedelight:pigs_dig_truffles_out_of_podzol_mud_rooted` |  |
| CT-109 | `creativedelight:breed_pigs_with_truffles_for_a_chance_at` | `hearthandharvest-common:animals.truffleLitterBoost` |
| CT-110 | `creativedelight:inky_cap_dishes_give_weak_stomach_for_a` |  |
| CT-111 | `creativedelight:fertile_soil_needs_no_tilling_and_cant_be` |  |
| CT-112 | `creativedelight:a_basket_picks_up_items_dropped_in_front_of` |  |
| CT-113 | `creativedelight:some_foods_taste_so_good_that_you` |  |
| CT-114 | `creativedelight:mixed_seeds_grow_into_a_random_crop` |  |
| CT-117 | `creativedelight:strawberries_grown_above_y_192_turn_white` |  |
| CT-129 | `creativedelight:cook_skewers_of_meat_fish_or_vegetables_on_a` |  |
| CT-132 | `creativedelight:a_kitchen_sink_is_an_endless_water_source` |  |
| CT-234 | `creativedelight:light_a_campfire_with_flint_and_steel_a_fire` | `creativedelight-common:campfire.torchLights` |
| CT-235 | `creativedelight:rest_within_3_blocks_of_a_lit_campfire_to` | `creativedelight-common:campfire.comfort` |
| CT-236 | `creativedelight:crops_give_about_a_third_more_on_rich_soil` |  |
| CT-237 | `creativedelight:melon_pumpkin_and_cantaloupe_stems_can_carry` | `creativedelight-common:stem_fruit.enabled` |
| CT-239 | `creativedelight:fill_a_shipping_bin_with_crops_to_sell_them` |  |
| CT-240 | `creativedelight:leave_a_rabbit_trap_alone_for_20_minutes_and` |  |
| CT-241 | `creativedelight:the_brick_oven_needs_a_fire_campfire_lava_or` |  |
| CT-242 | `creativedelight:a_whale_oil_lamp_burns_through_a_full_tank` |  |
| CT-243 | `creativedelight:a_field_sprinkler_waters_farmland_within_7` |  |
| CT-244 | `creativedelight:fill_a_water_trough_with_water_and_nearby` |  |
| CT-245 | `creativedelight:crows_eat_crops_and_steal_shiny_items_a` | `hearthandharvest-common:crow.eatCrops` |
| CT-246 | `creativedelight:put_a_tree_tapper_on_a_spruce_birch_or_dark` |  |
| CT-248 | `creativedelight:sneak_and_right_click_a_chicken_to_pluck_a` | `hearthandharvest-common:animals.chickenPlucking` |
| CT-249 | `creativedelight:with_the_tilling_enchantment_sneak_and_use_a` |  |
| CT-250 | `creativedelight:a_wooden_bucket_needs_only_3_planks_and` |  |
| CT-251 | `creativedelight:smoothies_ice_cream_and_other_cold_foods` | `creativecommon-common:brain_freeze.enabled` |
| CT-252 | `creativedelight:a_dispenser_plants_the_seeds_of_a_seed_pouch` |  |
| CT-271 | `creativedelight:kill_salmon_with_a_knife_for_a_chance_at` |  |
| CT-272 | `creativedelight:kill_an_elder_guardian_with_a_knife_to_get_a` |  |
| CT-278 | `creativedelight:soul_torches_light_only_soul_campfires_and` | End, `creativedelight-common:campfire.soulflameRule`, `creativedelight-common:campfire.endUnlightable` |
| CT-279 | `creativedelight:put_food_in_a_water_trough_instead_of_water` |  |
