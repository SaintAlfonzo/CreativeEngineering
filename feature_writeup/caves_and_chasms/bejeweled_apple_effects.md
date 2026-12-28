# Bejeweled apple effect pool: include and exclude lists (review draft)

Written 2026-12-06 for plan_caves_and_chasms.md, decision D19/R36, updated 2026-12-06 after the owner drops. The apple gives 2 random positive effects, no instant ones. Generated from `kubejs/exported/mob_effects.json` (beneficial and not instant = include), minus the owner drops and the effects the pack already dropped (`config/creativecommon-common.toml` [effects] remap and removed, `config/jeed-client.toml` hidden_effects). The final lists become a tag in Creative Equipment.

## Include (61)

| Effect id | Name |
|---|---|
| `alexsmobs:bug_pheromones` | Bug Pheromones |
| `alexsmobs:clinging` | Clinging |
| `alexsmobs:fleet_footed` | Fleet-Footed |
| `alexsmobs:knockback_resistance` | Knockback Resistance |
| `alexsmobs:lava_vision` | Lava Swimmer |
| `alexsmobs:poison_resistance` | Poison Immunity |
| `alexsmobs:soulsteal` | Soulsteal |
| `better_beacons:long_reach` | Long Reach |
| `better_beacons:patrol_nullifier` | Patrol Nullifier |
| `better_beacons:phantom_bane` | Phantom Bane |
| `brewinandchewin:raging` | Raging |
| `brewinandchewin:sweet_heart` | Sweet Heart |
| `create_confectionery:rest` | Rest |
| `create_confectionery:stimulation` | Stimulation |
| `creativecommon:magic_resistance` | Magic Resistance |
| `creativecommon:wither_immunity` | Wither Immunity |
| `farmersrespite:caffeinated` | Caffeinated |
| `fruitsdelight:alienating` | Alienating |
| `fruitsdelight:appetizing` | Appetizing |
| `fruitsdelight:brightening` | Brightening |
| `fruitsdelight:cycling` | Cycling |
| `fruitsdelight:digesting` | Digesting |
| `fruitsdelight:heal_aura` | Heal Aura |
| `fruitsdelight:leaf_piercing` | Leaf Piercing |
| `fruitsdelight:lozenge` | Lozenge |
| `fruitsdelight:recovering` | Recovering |
| `fruitsdelight:refreshing` | Refreshing |
| `fruitsdelight:shrinking` | Shrinking |
| `fruitsdelight:sweetening` | Sweetening |
| `fungidelight:burrowing` | Burrowing |
| `hearthandharvest:clarity` | Clarity |
| `hearthandharvest:horse_boost` | Horse Boost |
| `hearthandharvest:prickly` | Prickly |
| `hearthandharvest:tempting` | Tempting |
| `immersivepetroleum:anti_fire` |  |
| `minecraft:conduit_power` | Conduit Power |
| `minecraft:fire_resistance` | Fire Immunity |
| `minecraft:haste` | Haste |
| `minecraft:health_boost` | Health Boost |
| `minecraft:invisibility` | Invisibility |
| `minecraft:jump_boost` | Jump Boost |
| `minecraft:luck` | Luck |
| `minecraft:night_vision` | Night Vision |
| `minecraft:regeneration` | Regeneration |
| `minecraft:resistance` | Resistance |
| `minecraft:slow_falling` | Slow Falling |
| `minecraft:speed` | Speed |
| `minecraft:strength` | Strength |
| `minecraft:water_breathing` | Water Breathing |
| `neapolitan:berserking` | Berserking |
| `neapolitan:harmony` | Harmony |
| `neapolitan:vanilla_scent` | Vanilla Scent |
| `untitledduckmod:intimidation` | Intimidation |
| `vinery:armor_effect` | Armor |
| `vinery:climbing_effect` | Climbing |
| `vinery:double_jump` | Double Jump |
| `vinery:experience_effect` | Experience |
| `vinery:lava_walker` | Lava Walker |
| `vinery:magnet` | Magnet |
| `vinery:party_effect` | Partystarter |
| `vinery:water_walker` | Water Walker |

## Exclude (103)

| Effect id | Name | Category | Instant | Why |
|---|---|---|---|---|
| `alexsmobs:debilitating_sting` | Debilitating Sting | harmful | no |  |
| `alexsmobs:earthquake` | Earthquake | harmful | no |  |
| `alexsmobs:ender_flu` | Ender Flu | harmful | no |  |
| `alexsmobs:exsanguination` | Exsanguination | harmful | no |  |
| `alexsmobs:fear` | Scared Still | harmful | no | pack-dropped, already excluded (harmful or remapped) |
| `alexsmobs:power_down` | Power Outage | harmful | no | pack-dropped, already excluded (harmful or remapped) |
| `alexsmobs:sunbird_curse` | Sunbird's Curse | harmful | no |  |
| `biomancy:adrenal_fatigue` | Adrenal Fatigue (name unresolved) | harmful | no |  |
| `biomancy:armor_shred` | Armor Shred | harmful | no |  |
| `biomancy:bleed` | Bleed | harmful | no |  |
| `biomancy:corrosive` | Corrosive Acid | harmful | no |  |
| `biomancy:drowsy` | Drowsy | neutral | no |  |
| `biomancy:essence_anemia` | Essence Anemia (name unresolved) | harmful | no |  |
| `biomancy:libido` | Fertility | neutral | no |  |
| `botania:clear` | Absolution | neutral | yes |  |
| `brewinandchewin:intoxication` | Intoxication | harmful | no |  |
| `brewinandchewin:tipsy` | Tipsy | neutral | no |  |
| `createaddition:shocking` | Shocked | harmful | no | pack-dropped, already excluded (harmful or remapped) |
| `creativedelight:brain_freeze` | Brain Freeze | harmful | no |  |
| `creativecommon:shocked` | Shocked | harmful | no |  |
| `everythingcopper:copper_poisoning` | Copper Poisoning | harmful | yes |  |
| `flesh_that_hates:shake` | Shake | neutral | no |  |
| `fruitsdelight:astringent` | Steady | neutral | no |  |
| `fruitsdelight:chorus` | Chorus | neutral | no | pack-dropped, already excluded (harmful or remapped) |
| `fruitsdelight:disgusted` | Disgusted | harmful | no |  |
| `fruitsdelight:rage_aura` | Rage Aura | neutral | no |  |
| `fruitsdelight:sliding` | Sliding | neutral | no |  |
| `fungidelight:weak_stomach` | Weak Stomach | harmful | no |  |
| `hearthandharvest:pinned` | Pinned | harmful | no |  |
| `hearthandharvest:pungent` | Pungent | harmful | no |  |
| `hostiledelight:collapsing` | Collapsing | harmful | no |  |
| `hostiledelight:dioxide` | Dioxide | harmful | no |  |
| `immersiveengineering:concrete_feet` | Concrete Feet | harmful | no |  |
| `immersiveengineering:conductive` | Conductive | harmful | no |  |
| `immersiveengineering:flammable` | Flammable | harmful | no |  |
| `immersiveengineering:flashed` | Flashed | harmful | no |  |
| `immersiveengineering:slippery` | Slippery | harmful | no |  |
| `immersiveengineering:sticky` | Sticky | harmful | no |  |
| `immersiveengineering:stunned` | Stunned | harmful | no |  |
| `minecraft:bad_omen` | Bad Omen | neutral | no |  |
| `minecraft:blindness` | Blindness | harmful | no |  |
| `minecraft:darkness` | Darkness | harmful | no |  |
| `minecraft:glowing` | Glowing | neutral | no |  |
| `minecraft:hunger` | Hunger | harmful | no |  |
| `minecraft:instant_damage` | Instant Damage | harmful | yes |  |
| `minecraft:instant_health` | Instant Health | beneficial | yes |  |
| `minecraft:levitation` | Levitation | harmful | no |  |
| `minecraft:mining_fatigue` | Mining Fatigue | harmful | no |  |
| `minecraft:nausea` | Nausea | harmful | no |  |
| `minecraft:poison` | Poison | harmful | no |  |
| `minecraft:saturation` | Satiated | beneficial | yes |  |
| `minecraft:slowness` | Slowness | harmful | no |  |
| `minecraft:unluck` | Bad Luck | harmful | no |  |
| `minecraft:weakness` | Weakness | harmful | no |  |
| `minecraft:wither` | Wither | harmful | no |  |
| `monobank:thief` | Thief | harmful | no |  |
| `neapolitan:agility` | Agility | neutral | no | pack-dropped, already excluded (harmful or remapped) |
| `neapolitan:slipping` | Slipping | harmful | no |  |
| `neapolitan:sugar_rush` | Sugar Rush | neutral | no |  |
| `numarevive:second_wind` | Second wind | neutral | no |  |
| `oceanic_delight:instant_breath` | Instant Breath | beneficial | yes |  |
| `supplementaries:overencumbered` | Overencumbered | harmful | no |  |
| `upgrade_aquatic:insomnia` | Insomnia | harmful | yes | pack-dropped, already excluded (harmful or remapped) |
| `upgrade_aquatic:repellence` | Repellence | neutral | no |  |
| `upgrade_aquatic:restfulness` | Restfulness | beneficial | yes | pack-dropped, already excluded (harmful or remapped) |
| `upgrade_aquatic:vibing` | Vibing | neutral | no |  |
| `via_romana:travellers_fatigue` | Travel Fatigue | harmful | yes |  |
| `vinery:creeper_effect` | Explosion | harmful | yes |  |
| `vinery:frosty_armor` | Frosty Armor | neutral | no |  |
| `vinery:teleport` | Teleport | beneficial | yes |  |
| `vinery:trippy` | Sensory Perception | harmful | no |  |
| `xaerominimap:no_cave_maps` | No Cave Maps | neutral | no |  |
| `xaerominimap:no_cave_maps_harmful` | No Cave Maps | harmful | no |  |
| `xaerominimap:no_entity_radar` | No Entity Radar | neutral | no |  |
| `xaerominimap:no_entity_radar_harmful` | No Entity Radar | harmful | no |  |
| `xaerominimap:no_minimap` | No Minimap | neutral | no |  |
| `xaerominimap:no_minimap_harmful` | No Minimap | harmful | no |  |
| `xaerominimap:no_waypoints` | No Waypoints | neutral | no |  |
| `xaerominimap:no_waypoints_harmful` | No Waypoints | harmful | no |  |
| `xaeroworldmap:no_cave_maps` | No WM Cave Maps | neutral | no |  |
| `xaeroworldmap:no_cave_maps_harmful` | No WM Cave Maps | harmful | no |  |
| `xaeroworldmap:no_world_map` | No World Map | neutral | no |  |
| `xaeroworldmap:no_world_map_harmful` | No World Map | harmful | no |  |
| `alexsmobs:oiled` | Oiled | beneficial | no | owner drop 2026-12-06 |
| `alexsmobs:orcas_might` | Orca's Might | beneficial | no | owner drop 2026-12-06 |
| `alexsmobs:sunbird_blessing` | Sunbird's Blessing | beneficial | no | owner drop 2026-12-06 |
| `alexsmobs:tigers_blessing` | Tiger's Blessing | beneficial | no | owner drop 2026-12-06 |
| `biomancy:adrenaline_rush` | Adrenaline Rush (name unresolved) | beneficial | no | owner drop 2026-12-06 (whole mod) |
| `biomancy:despoil` | Harvesting | beneficial | no | owner drop 2026-12-06 (whole mod) |
| `botania:allure` | Allure | beneficial | no | owner drop 2026-12-06 (whole mod) |
| `botania:bloodthirst` | Bloodthirst | beneficial | no | owner drop 2026-12-06 (whole mod) |
| `botania:emptiness` | Emptiness | beneficial | no | owner drop 2026-12-06 (whole mod) |
| `botania:feather_feet` | Feather Feet | beneficial | no | owner drop 2026-12-06 (whole mod) |
| `botania:soul_cross` | Soul Cross | beneficial | no | owner drop 2026-12-06 (whole mod) |
| `buzzier_bees:sunny` | Sunny | beneficial | no | owner drop 2026-12-06; hidden and removed from JEED already |
| `endersdelight:phasing` | Ender Phasing | beneficial | no | owner drop 2026-12-06 |
| `farmersdelight:comfort` | Comfort | beneficial | no | owner drop 2026-12-06 |
| `farmersdelight:nourishment` | Nourishment | beneficial | no | owner drop 2026-12-06 |
| `fruitsdelight:suspicious_smell` | Suspicious Smell | beneficial | no | pack drop planned (effects #27) |
| `minecraft:absorption` | Absorption | beneficial | no | owner drop 2026-12-06 |
| `minecraft:dolphins_grace` | Dolphin's Grace | beneficial | no | owner drop 2026-12-06 |
| `minecraft:hero_of_the_village` | Hero of the Village | beneficial | no | owner drop 2026-12-06 (upstream also excludes it) |
| `quark:resilience` | Resilience | beneficial | no | pack-dropped: remapped to Knockback Resistance (potions/effects #9) |
