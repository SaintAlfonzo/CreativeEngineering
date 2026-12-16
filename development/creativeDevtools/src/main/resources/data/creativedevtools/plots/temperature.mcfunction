# SPDX-License-Identifier: GPL-3.0-only
# Written by tools/test_world/gen_temperature_plots.py; do not edit.
#box -2 -2 125 62
fill ~-2 ~0 ~-2 ~61 ~0 ~62 minecraft:smooth_stone
fill ~62 ~0 ~-2 ~125 ~0 ~62 minecraft:smooth_stone
setblock ~2 ~1 ~0 oak_sign[rotation=0]{Text1:'{"text":"TEMPERATURE"}',Text2:'{"text":"click the signs"}',Text3:'{"text":"below to change"}',Text4:'{"text":"the weather"}'}
setblock ~5 ~1 ~0 oak_sign[rotation=0]{Text1:'{"text":"[ Mid winter ]","clickEvent":{"action":"run_command","value":"/season set MID_WINTER"},"color":"dark_blue"}'}
setblock ~7 ~1 ~0 oak_sign[rotation=0]{Text1:'{"text":"[ Mid spring ]","clickEvent":{"action":"run_command","value":"/season set MID_SPRING"},"color":"dark_blue"}'}
setblock ~9 ~1 ~0 oak_sign[rotation=0]{Text1:'{"text":"[ Mid summer ]","clickEvent":{"action":"run_command","value":"/season set MID_SUMMER"},"color":"dark_blue"}'}
setblock ~11 ~1 ~0 oak_sign[rotation=0]{Text1:'{"text":"[ Mid autumn ]","clickEvent":{"action":"run_command","value":"/season set MID_AUTUMN"},"color":"dark_blue"}'}
setblock ~13 ~1 ~0 oak_sign[rotation=0]{Text1:'{"text":"[ Noon ]","clickEvent":{"action":"run_command","value":"/time set noon"},"color":"dark_blue"}'}
setblock ~15 ~1 ~0 oak_sign[rotation=0]{Text1:'{"text":"[ Midnight ]","clickEvent":{"action":"run_command","value":"/time set midnight"},"color":"dark_blue"}'}
setblock ~17 ~1 ~0 oak_sign[rotation=0]{Text1:'{"text":"[ Clear ]","clickEvent":{"action":"run_command","value":"/weather clear"},"color":"dark_blue"}'}
setblock ~19 ~1 ~0 oak_sign[rotation=0]{Text1:'{"text":"[ Rain or snow ]","clickEvent":{"action":"run_command","value":"/weather rain"},"color":"dark_blue"}'}
setblock ~21 ~1 ~0 oak_sign[rotation=0]{Text1:'{"text":"[ Thunder ]","clickEvent":{"action":"run_command","value":"/weather thunder"},"color":"dark_blue"}'}
setblock ~25 ~1 ~0 oak_sign[rotation=0]{Text1:'{"text":"[ Survival ]","clickEvent":{"action":"run_command","value":"/gamemode survival @p"},"color":"dark_blue"}'}
setblock ~27 ~1 ~0 oak_sign[rotation=0]{Text1:'{"text":"[ Creative ]","clickEvent":{"action":"run_command","value":"/gamemode creative @p"},"color":"dark_blue"}'}
setblock ~29 ~1 ~0 oak_sign[rotation=0]{Text1:'{"text":"[ Thermometer ]","clickEvent":{"action":"run_command","value":"/give @p cold_sweat:thermometer"},"color":"dark_blue"}'}
setblock ~31 ~1 ~0 oak_sign[rotation=0]{Text1:'{"text":"[ Show the room ]","clickEvent":{"action":"run_command","value":"/elementstemp room"},"color":"dark_blue"}'}
setblock ~33 ~1 ~0 oak_sign[rotation=0]{Text1:'{"text":"[ Read here ]","clickEvent":{"action":"run_command","value":"/elementstemp"},"color":"dark_blue"}'}
setblock ~35 ~1 ~0 oak_sign[rotation=0]{Text1:'{"text":"[ Spicy ]","clickEvent":{"action":"run_command","value":"/effect give @p creativeatmosphere:spicy 60"},"color":"dark_blue"}'}
setblock ~37 ~1 ~0 oak_sign[rotation=0]{Text1:'{"text":"[ Clear effects ]","clickEvent":{"action":"run_command","value":"/effect clear @p"},"color":"dark_blue"}'}
setblock ~39 ~1 ~0 oak_sign[rotation=0]{Text1:'{"text":"[ Goat fur coat ]","clickEvent":{"action":"run_command","value":"/give @p cold_sweat:goat_fur_chestplate"},"color":"dark_blue"}'}
setblock ~41 ~1 ~0 oak_sign[rotation=0]{Text1:'{"text":"[ Waterskin ]","clickEvent":{"action":"run_command","value":"/give @p cold_sweat:filled_waterskin"},"color":"dark_blue"}'}
setblock ~2 ~1 ~14 oak_sign[rotation=0]{Text1:'{"text":"SNOW PILES"}',Text2:'{"text":"1 to 8 layers,"}',Text3:'{"text":"then 2, 3 and 6"}',Text4:'{"text":"blocks deep"}'}
setblock ~2 ~1 ~11 minecraft:snow[layers=1]
setblock ~3 ~1 ~11 minecraft:snow[layers=2]
setblock ~4 ~1 ~11 minecraft:snow[layers=3]
setblock ~5 ~1 ~11 minecraft:snow[layers=4]
setblock ~6 ~1 ~11 minecraft:snow[layers=5]
setblock ~7 ~1 ~11 minecraft:snow[layers=6]
setblock ~8 ~1 ~11 minecraft:snow[layers=7]
setblock ~9 ~1 ~11 minecraft:snow[layers=8]
fill ~2 ~1 ~5 ~5 ~2 ~8 minecraft:snow[layers=8]
fill ~7 ~1 ~5 ~10 ~3 ~8 minecraft:snow[layers=8]
fill ~12 ~1 ~5 ~15 ~6 ~8 minecraft:snow[layers=8]
setblock ~16 ~1 ~12 oak_sign[rotation=0]{Text1:'{"text":"Without warm boots"}',Text2:'{"text":"you stand at half"}',Text3:'{"text":"the pile; boots"}',Text4:'{"text":"keep you on top"}'}
setblock ~18 ~1 ~12 oak_sign[rotation=0]{Text1:'{"text":"A fall of over"}',Text2:'{"text":"7 blocks goes in"}',Text3:'{"text":"deeper; under it"}',Text4:'{"text":"you stop on top"}'}
setblock ~22 ~1 ~14 oak_sign[rotation=0]{Text1:'{"text":"POWDER SNOW"}',Text2:'{"text":"walk sideways,"}',Text3:'{"text":"climb slowly on"}',Text4:'{"text":"a side, low jumps"}'}
fill ~22 ~-1 ~9 ~25 ~0 ~12 minecraft:powder_snow
fill ~27 ~1 ~9 ~30 ~1 ~12 minecraft:powder_snow
fill ~32 ~1 ~9 ~32 ~1 ~12 minecraft:powder_snow
fill ~33 ~1 ~9 ~33 ~2 ~12 minecraft:powder_snow
fill ~34 ~1 ~9 ~34 ~3 ~12 minecraft:powder_snow
setblock ~40 ~1 ~14 oak_sign[rotation=0]{Text1:'{"text":"WATER"}',Text2:'{"text":"warmer over heat,"}',Text3:'{"text":"colder by ice;"}',Text4:'{"text":"wet stays cold"}'}
fill ~40 ~-1 ~8 ~43 ~0 ~11 minecraft:smooth_stone
fill ~41 ~-2 ~9 ~42 ~-2 ~10 minecraft:smooth_stone
fill ~41 ~-1 ~9 ~42 ~0 ~10 minecraft:water
setblock ~41 ~1 ~12 oak_sign[rotation=0]{Text1:'{"text":"Water"}',Text2:'{"text":"plain"}'}
fill ~45 ~-1 ~8 ~48 ~0 ~11 minecraft:smooth_stone
fill ~46 ~-2 ~9 ~47 ~-2 ~10 minecraft:smooth_stone
fill ~46 ~-2 ~9 ~47 ~-2 ~10 minecraft:magma_block
fill ~46 ~-1 ~9 ~47 ~0 ~10 minecraft:water
setblock ~46 ~1 ~12 oak_sign[rotation=0]{Text1:'{"text":"Water"}',Text2:'{"text":"over magma"}'}
fill ~50 ~-1 ~8 ~53 ~0 ~11 minecraft:smooth_stone
fill ~51 ~-2 ~9 ~52 ~-2 ~10 minecraft:smooth_stone
fill ~51 ~-2 ~9 ~52 ~-2 ~10 minecraft:campfire[lit=true]
fill ~51 ~-1 ~9 ~52 ~0 ~10 minecraft:water
setblock ~51 ~1 ~12 oak_sign[rotation=0]{Text1:'{"text":"Water"}',Text2:'{"text":"over a campfire"}'}
fill ~55 ~-1 ~8 ~58 ~0 ~11 minecraft:smooth_stone
fill ~56 ~-2 ~9 ~57 ~-2 ~10 minecraft:smooth_stone
fill ~56 ~0 ~8 ~57 ~0 ~8 minecraft:blue_ice
fill ~56 ~-1 ~9 ~57 ~0 ~10 minecraft:water
setblock ~56 ~1 ~12 oak_sign[rotation=0]{Text1:'{"text":"Water"}',Text2:'{"text":"beside blue ice"}'}
fill ~60 ~-1 ~8 ~63 ~0 ~11 minecraft:smooth_stone
fill ~61 ~-2 ~9 ~62 ~-2 ~10 minecraft:smooth_stone
fill ~61 ~-3 ~9 ~62 ~-3 ~10 minecraft:lava
fill ~61 ~-2 ~9 ~62 ~-2 ~10 minecraft:stone
fill ~61 ~-1 ~9 ~62 ~0 ~10 minecraft:water
setblock ~61 ~1 ~12 oak_sign[rotation=0]{Text1:'{"text":"Water"}',Text2:'{"text":"over lava"}'}
setblock ~62 ~1 ~14 oak_sign[rotation=0]{Text1:'{"text":"WETNESS"}',Text2:'{"text":"any water 25%"}',Text3:'{"text":"one block 50%"}',Text4:'{"text":"eyes under 100%"}'}
setblock ~68 ~1 ~14 oak_sign[rotation=0]{Text1:'{"text":"HEATED FLOORS"}',Text2:'{"text":"magma under 0, 1"}',Text3:'{"text":"2 and 3 blocks:"}',Text4:'{"text":"hot warm mild off"}'}
fill ~68 ~-5 ~8 ~71 ~0 ~11 minecraft:stone
fill ~68 ~-1 ~8 ~71 ~-1 ~11 minecraft:magma_block
setblock ~69 ~1 ~12 oak_sign[rotation=0]{Text1:'{"text":"0 between"}'}
fill ~73 ~-5 ~8 ~76 ~0 ~11 minecraft:stone
fill ~73 ~-2 ~8 ~76 ~-2 ~11 minecraft:magma_block
setblock ~74 ~1 ~12 oak_sign[rotation=0]{Text1:'{"text":"1 between"}'}
fill ~78 ~-5 ~8 ~81 ~0 ~11 minecraft:stone
fill ~78 ~-3 ~8 ~81 ~-3 ~11 minecraft:magma_block
setblock ~79 ~1 ~12 oak_sign[rotation=0]{Text1:'{"text":"2 between"}'}
fill ~83 ~-5 ~8 ~86 ~0 ~11 minecraft:stone
fill ~83 ~-4 ~8 ~86 ~-4 ~11 minecraft:magma_block
setblock ~84 ~1 ~12 oak_sign[rotation=0]{Text1:'{"text":"3 between"}'}
setblock ~92 ~1 ~14 oak_sign[rotation=0]{Text1:'{"text":"MAGMA AIR"}',Text2:'{"text":"on it burning,"}',Text3:'{"text":"beside hot, then"}',Text4:'{"text":"warm to 5 blocks"}'}
setblock ~93 ~1 ~11 minecraft:magma_block
setblock ~93 ~0 ~9 minecraft:magma_block
setblock ~94 ~0 ~11 minecraft:red_concrete
setblock ~95 ~0 ~11 minecraft:orange_concrete
setblock ~96 ~0 ~11 minecraft:yellow_concrete
setblock ~97 ~0 ~11 minecraft:yellow_concrete
setblock ~98 ~0 ~11 minecraft:lime_concrete
setblock ~99 ~0 ~11 minecraft:light_gray_concrete
setblock ~104 ~1 ~14 oak_sign[rotation=0]{Text1:'{"text":"GLASS"}',Text2:'{"text":"frosts in cold,"}',Text3:'{"text":"fast in freezing;"}',Text4:'{"text":"honeycomb stops it"}'}
fill ~104 ~1 ~10 ~105 ~2 ~10 minecraft:glass
fill ~107 ~1 ~10 ~108 ~2 ~10 minecraft:red_stained_glass
fill ~110 ~1 ~10 ~111 ~2 ~10 minecraft:light_blue_stained_glass
fill ~113 ~1 ~10 ~115 ~2 ~10 minecraft:glass_pane[east=true,west=true]
setblock ~104 ~1 ~6 oak_sign[rotation=0]{Text1:'{"text":"ICICLES"}',Text2:'{"text":"landing hurts and"}',Text3:'{"text":"breaks 1 to 4 by"}',Text4:'{"text":"the fall"}'}
setblock ~104 ~1 ~3 immersive_weathering:icicle[vertical_direction=up,thickness=base]
setblock ~104 ~2 ~3 immersive_weathering:icicle[vertical_direction=up,thickness=middle]
setblock ~104 ~3 ~3 immersive_weathering:icicle[vertical_direction=up,thickness=frustum]
setblock ~104 ~4 ~3 immersive_weathering:icicle[vertical_direction=up,thickness=tip]
setblock ~106 ~1 ~3 immersive_weathering:icicle[vertical_direction=up,thickness=base]
setblock ~106 ~2 ~3 immersive_weathering:icicle[vertical_direction=up,thickness=middle]
setblock ~106 ~3 ~3 immersive_weathering:icicle[vertical_direction=up,thickness=frustum]
setblock ~106 ~4 ~3 immersive_weathering:icicle[vertical_direction=up,thickness=tip]
setblock ~108 ~1 ~3 immersive_weathering:icicle[vertical_direction=up,thickness=base]
setblock ~108 ~2 ~3 immersive_weathering:icicle[vertical_direction=up,thickness=middle]
setblock ~108 ~3 ~3 immersive_weathering:icicle[vertical_direction=up,thickness=frustum]
setblock ~108 ~4 ~3 immersive_weathering:icicle[vertical_direction=up,thickness=tip]
setblock ~111 ~1 ~3 frostbittenbackport:ice_crystal[facing=up]
setblock ~112 ~1 ~3 frostbittenbackport:ice_crystal[facing=up]
setblock ~2 ~1 ~20 oak_sign[rotation=0]{Text1:'{"text":"CLOTHING"}',Text2:'{"text":"right click a"}',Text3:'{"text":"stand to take"}',Text4:'{"text":"its armor"}'}
summon minecraft:armor_stand ~4 ~1 ~17 {ShowArms:1b,ArmorItems:[{id:"minecraft:leather_boots",Count:1b},{id:"minecraft:leather_leggings",Count:1b},{id:"minecraft:leather_chestplate",Count:1b},{id:"minecraft:leather_helmet",Count:1b}]}
setblock ~4 ~1 ~19 oak_sign[rotation=0]{Text1:'{"text":"Warm"}',Text2:'{"text":"(leather)"}'}
summon minecraft:armor_stand ~7 ~1 ~17 {ShowArms:1b,ArmorItems:[{id:"cold_sweat:goat_fur_boots",Count:1b},{id:"cold_sweat:goat_fur_leggings",Count:1b},{id:"cold_sweat:goat_fur_chestplate",Count:1b},{id:"cold_sweat:goat_fur_helmet",Count:1b}]}
setblock ~7 ~1 ~19 oak_sign[rotation=0]{Text1:'{"text":"Very warm"}',Text2:'{"text":"(goat fur)"}'}
summon minecraft:armor_stand ~10 ~1 ~17 {ShowArms:1b,ArmorItems:[{id:"minecraft:iron_boots",Count:1b},{id:"minecraft:iron_leggings",Count:1b},{id:"minecraft:iron_chestplate",Count:1b},{id:"minecraft:iron_helmet",Count:1b}]}
setblock ~10 ~1 ~19 oak_sign[rotation=0]{Text1:'{"text":"Cool"}',Text2:'{"text":"(iron)"}'}
summon minecraft:armor_stand ~13 ~1 ~17 {ShowArms:1b,ArmorItems:[{id:"minecraft:diamond_boots",Count:1b},{id:"minecraft:diamond_leggings",Count:1b},{id:"minecraft:diamond_chestplate",Count:1b},{id:"minecraft:diamond_helmet",Count:1b}]}
setblock ~13 ~1 ~19 oak_sign[rotation=0]{Text1:'{"text":"Cool, strong"}',Text2:'{"text":"(diamond)"}'}
summon minecraft:armor_stand ~16 ~1 ~17 {ShowArms:1b,ArmorItems:[{id:"minecraft:netherite_boots",Count:1b},{id:"minecraft:netherite_leggings",Count:1b},{id:"minecraft:netherite_chestplate",Count:1b},{id:"minecraft:netherite_helmet",Count:1b}]}
setblock ~16 ~1 ~19 oak_sign[rotation=0]{Text1:'{"text":"Temperate"}',Text2:'{"text":"(netherite)"}'}
summon minecraft:armor_stand ~19 ~1 ~17 {ShowArms:1b,ArmorItems:[{id:"felsic_gear:felsic_boots",Count:1b},{id:"felsic_gear:felsic_leggings",Count:1b},{id:"felsic_gear:felsic_chestplate",Count:1b},{id:"felsic_gear:felsic_helmet",Count:1b}]}
setblock ~19 ~1 ~19 oak_sign[rotation=0]{Text1:'{"text":"Temperate"}',Text2:'{"text":"(felsic)"}'}
summon minecraft:armor_stand ~22 ~1 ~17 {ShowArms:1b,ArmorItems:[{id:"dragonloot:dragon_boots",Count:1b},{id:"dragonloot:dragon_leggings",Count:1b},{id:"dragonloot:dragon_chestplate",Count:1b},{id:"dragonloot:dragon_helmet",Count:1b}]}
setblock ~22 ~1 ~19 oak_sign[rotation=0]{Text1:'{"text":"Immune"}',Text2:'{"text":"(dragon)"}'}
summon minecraft:armor_stand ~25 ~1 ~17 {ShowArms:1b,ArmorItems:[{id:"immersive_armors:slime_boots",Count:1b},{id:"immersive_armors:slime_leggings",Count:1b},{id:"immersive_armors:slime_chestplate",Count:1b},{id:"immersive_armors:slime_helmet",Count:1b}]}
setblock ~25 ~1 ~19 oak_sign[rotation=0]{Text1:'{"text":"Slime, warm"}',Text2:'{"text":"(slime)"}'}
summon minecraft:armor_stand ~28 ~1 ~17 {ShowArms:1b,ArmorItems:[{id:"immersive_armors:prismarine_boots",Count:1b},{id:"immersive_armors:prismarine_leggings",Count:1b},{id:"immersive_armors:prismarine_chestplate",Count:1b},{id:"immersive_armors:prismarine_helmet",Count:1b}]}
setblock ~28 ~1 ~19 oak_sign[rotation=0]{Text1:'{"text":"Less rain cold"}',Text2:'{"text":"(prismarine)"}'}
summon minecraft:armor_stand ~31 ~1 ~17 {ShowArms:1b,ArmorItems:[{id:"immersive_armors:bone_boots",Count:1b},{id:"immersive_armors:bone_leggings",Count:1b},{id:"immersive_armors:bone_chestplate",Count:1b},{id:"immersive_armors:bone_helmet",Count:1b}]}
setblock ~31 ~1 ~19 oak_sign[rotation=0]{Text1:'{"text":"Slightly cool"}',Text2:'{"text":"(bone)"}'}
setblock ~2 ~1 ~60 oak_sign[rotation=0]{Text1:'{"text":"ROOMS"}',Text2:'{"text":"read one with"}',Text3:'{"text":"/elementstemp room"}',Text4:'{"text":"walls show blue"}'}
fill ~2 ~0 ~50 ~8 ~4 ~56 minecraft:stone hollow
setblock ~5 ~1 ~56 minecraft:oak_door[half=lower,facing=north]
setblock ~5 ~2 ~56 minecraft:oak_door[half=upper,facing=north]
setblock ~6 ~1 ~57 oak_sign[rotation=0]{Text1:'{"text":"Closed hut"}',Text2:'{"text":"no heater:"}',Text3:'{"text":"1.25 levels"}',Text4:'{"text":"milder"}'}
fill ~11 ~0 ~50 ~17 ~4 ~56 minecraft:stone hollow
setblock ~14 ~1 ~56 minecraft:oak_door[half=lower,facing=north]
setblock ~14 ~2 ~56 minecraft:oak_door[half=upper,facing=north]
setblock ~12 ~1 ~51 minecraft:campfire[lit=true]
setblock ~15 ~1 ~57 oak_sign[rotation=0]{Text1:'{"text":"One campfire"}',Text2:'{"text":"warm in winter"}'}
fill ~20 ~0 ~50 ~26 ~4 ~56 minecraft:stone hollow
setblock ~23 ~1 ~56 minecraft:oak_door[half=lower,facing=north]
setblock ~23 ~2 ~56 minecraft:oak_door[half=upper,facing=north]
setblock ~21 ~1 ~51 minecraft:blue_ice
setblock ~22 ~1 ~51 minecraft:blue_ice
setblock ~24 ~1 ~57 oak_sign[rotation=0]{Text1:'{"text":"Blue ice"}',Text2:'{"text":"cools a warm"}',Text3:'{"text":"room"}'}
fill ~29 ~0 ~50 ~35 ~4 ~56 minecraft:stone hollow
fill ~30 ~4 ~51 ~34 ~4 ~55 minecraft:glass
setblock ~32 ~1 ~56 minecraft:oak_door[half=lower,facing=north]
setblock ~32 ~2 ~56 minecraft:oak_door[half=upper,facing=north]
setblock ~33 ~1 ~57 oak_sign[rotation=0]{Text1:'{"text":"Glass roof"}',Text2:'{"text":"still a room"}'}
fill ~38 ~0 ~50 ~44 ~4 ~56 minecraft:stone hollow
fill ~39 ~4 ~51 ~43 ~4 ~55 minecraft:oak_leaves[persistent=true]
setblock ~41 ~1 ~56 minecraft:oak_door[half=lower,facing=north]
setblock ~41 ~2 ~56 minecraft:oak_door[half=upper,facing=north]
setblock ~42 ~1 ~57 oak_sign[rotation=0]{Text1:'{"text":"Leaves roof"}',Text2:'{"text":"no room"}'}
fill ~2 ~0 ~29 ~19 ~7 ~44 minecraft:stone hollow
setblock ~10 ~1 ~44 minecraft:oak_door[half=lower,facing=north]
setblock ~10 ~2 ~44 minecraft:oak_door[half=upper,facing=north]
setblock ~4 ~1 ~31 minecraft:campfire[lit=true]
setblock ~11 ~1 ~45 oak_sign[rotation=0]{Text1:'{"text":"Hall, one campfire"}',Text2:'{"text":"1344 blocks:"}',Text3:'{"text":"a seventh of"}',Text4:'{"text":"its heat"}'}
fill ~22 ~0 ~27 ~39 ~10 ~44 minecraft:stone hollow
setblock ~30 ~1 ~44 minecraft:oak_door[half=lower,facing=north]
setblock ~30 ~2 ~44 minecraft:oak_door[half=upper,facing=north]
setblock ~24 ~1 ~29 minecraft:campfire[lit=true]
setblock ~31 ~1 ~45 oak_sign[rotation=0]{Text1:'{"text":"Too big"}',Text2:'{"text":"2304 blocks:"}',Text3:'{"text":"over the limit,"}',Text4:'{"text":"only a roof"}'}
fill ~41 ~4 ~36 ~48 ~4 ~43 minecraft:oak_planks
fill ~41 ~1 ~36 ~41 ~3 ~36 minecraft:oak_fence
fill ~48 ~1 ~36 ~48 ~3 ~36 minecraft:oak_fence
fill ~41 ~1 ~43 ~41 ~3 ~43 minecraft:oak_fence
fill ~48 ~1 ~43 ~48 ~3 ~43 minecraft:oak_fence
setblock ~45 ~1 ~45 oak_sign[rotation=0]{Text1:'{"text":"Only a roof"}',Text2:'{"text":"half a level"}',Text3:'{"text":"milder, dry"}'}
fill ~56 ~0 ~49 ~63 ~5 ~56 minecraft:stone hollow
setblock ~59 ~1 ~56 minecraft:oak_door[half=lower,facing=north]
setblock ~59 ~2 ~56 minecraft:oak_door[half=upper,facing=north]
setblock ~60 ~1 ~57 oak_sign[rotation=0]{Text1:'{"text":"Hearth"}',Text2:'{"text":"heats its room"}',Text3:'{"text":"lever: off"}'}
setblock ~59 ~2 ~50 cold_sweat:hearth_top[facing=south]
setblock ~59 ~1 ~50 cold_sweat:hearth_bottom[facing=south]
setblock ~60 ~1 ~50 hopper[facing=west]{Items:[{Slot:0b,id:"minecraft:coal",Count:64b},{Slot:1b,id:"minecraft:coal",Count:64b},{Slot:2b,id:"minecraft:coal",Count:64b}]}
setblock ~58 ~1 ~50 minecraft:lever[face=floor,facing=north]
fill ~66 ~0 ~49 ~73 ~5 ~56 minecraft:stone hollow
setblock ~69 ~1 ~56 minecraft:oak_door[half=lower,facing=north]
setblock ~69 ~2 ~56 minecraft:oak_door[half=upper,facing=north]
setblock ~70 ~1 ~57 oak_sign[rotation=0]{Text1:'{"text":"Boiler"}',Text2:'{"text":"heats its room"}',Text3:'{"text":"lever: off"}'}
setblock ~69 ~1 ~50 cold_sweat:boiler[facing=south]
setblock ~70 ~1 ~50 hopper[facing=west]{Items:[{Slot:0b,id:"minecraft:coal",Count:64b},{Slot:1b,id:"minecraft:coal",Count:64b},{Slot:2b,id:"minecraft:coal",Count:64b}]}
setblock ~68 ~1 ~50 minecraft:lever[face=floor,facing=north]
fill ~76 ~0 ~49 ~83 ~5 ~56 minecraft:stone hollow
setblock ~79 ~1 ~56 minecraft:oak_door[half=lower,facing=north]
setblock ~79 ~2 ~56 minecraft:oak_door[half=upper,facing=north]
setblock ~80 ~1 ~57 oak_sign[rotation=0]{Text1:'{"text":"Icebox"}',Text2:'{"text":"cools its room"}',Text3:'{"text":"lever: off"}'}
setblock ~79 ~1 ~50 cold_sweat:icebox[facing=south]
setblock ~80 ~1 ~50 hopper[facing=west]{Items:[{Slot:0b,id:"minecraft:snow_block",Count:64b},{Slot:1b,id:"minecraft:snow_block",Count:64b},{Slot:2b,id:"minecraft:snow_block",Count:64b}]}
setblock ~78 ~1 ~50 minecraft:lever[face=floor,facing=north]
