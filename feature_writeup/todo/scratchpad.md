# Scratchpad

## Open plans, dont touch

- next steps on 1.4.0: continue update tagging on features, complete 1.4.0 fold in

### 1.4.0

- main
    - feature_writeup/plan_finish_off.md
    - feature_writeup/plan_finish_off_decisions.md

### Building

- *curios inv- gameplay checks
    - feature_writeup/plan_curios_inventory.md
    - feature_writeup/plan_curios_inventory_decisions.md

- *Atmosphere- building
    - feature_writeup/plan_creative_atmosphere.md
    - feature_writeup/plan_creative_atmosphere_decisions.md

- *Oxidation- building
    - feature_writeup/old_plans_need_execute/plan_creative_oxidation.md
    - feature_writeup/old_plans_need_execute/plan_creative_oxidation_decisions.md

- *Pet- building
    - feature_writeup/plan_pet_overhaul.md
    - feature_writeup/plan_pet_overhaul_decisions.md

- *Misc- building
    - feature_writeup/plan_scratchpad_1214.md
    - feature_writeup/plan_scratchpad_1214_decisions.md
    - feature_writeup/plan_bug_session_1216.md
    - feature_writeup/plan_bug_session_1216_decisions.md
    - feature_writeup/plan_dated_fixes.md
    - feature_writeup/plan_dated_fixes_decisions.md
    - feature_writeup/testing/scratch_run_2026-12-17b.md
    - feature_writeup/testing/scratch_run_2026-12-18.md

### To do

- 1.3.1
    - feature_writeup/plan_1.3.1.md
    - feature_writeup/plan_1.3.1_decisions.md

- flesh 
    - feature_writeup/plan_flesh_2.md
    - feature_writeup/plan_flesh_2_decisions.md

- food/farming 
    - feature_writeup/plan_food_farming.md
    - feature_writeup/plan_food_farming_decisions.md

- raspberry pie 
    - feature_writeup/plan_raspberry_pie.md
    - feature_writeup/plan_raspberry_pie_decisions.md

- performance 
    - feature_writeup/plan_performance.md
    - feature_writeup/plan_performance_decisions.md

- golden buffs 
    - feature_writeup/plan_golden_buffs.md
    - feature_writeup/plan_golden_buffs_decisions.md

- caves and chasms
    - plan_caves_and_chasms.md
    - plan_caves_and_chasms_decisions.md

- feature_writeup/testing/orchestration_2026-12-11.md
- feature_writeup/plan_scratch_fixes_1210_decisions.md


### In progress

- 26.4 backport publish, Standalone Gradle build
    - feature_writeup/plan_frostbitten_standalone.md
    - feature_writeup/design_standalone_gradle.md

- fixes
    - feature_writeup/plan_scratch_fixes_1213.md
    - feature_writeup/testing/orchestration_2026-12-13b.md

- publishing
    - feature_writeup/publish_readiness.md

- updating
    - feature_writeup/plan_update_pipeline.md

- playtesting
    - feature_writeup/testing/user_checks.md

- *electrified- build started
    - feature_writeup/old_plans_need_execute/plan_shocked_electrified.md
    - feature_writeup/plan_shocked_electrified_decisions.md

- *item physics 3:
    - feature_writeup/plan_item_physics_3.md
    - feature_writeup/plan_item_physics_3_decisions.md

- *yuushya: build started
    - feature_writeup/old_plans_need_execute/plan_yuushya_backport.md
    - feature_writeup/old_plans_need_execute/plan_yuushya_backport_decisions.md

### Testing

### Scratch testing

- feature_writeup/testing/orchestration_2026-12-13b.md
- feature_writeup/plan_scratch_fixes_1213.md
- feature_writeup/plan_scratch_fixes_1213_decisions.md
- feature_writeup/testing/scratch_run_2026-12-13.md
- feature_writeup/testing/scratch_run_2026-12-14.md

### Single

93 unsourced textures
feature_writeup/texture_sources/source_unknown.csv

## Prompt scratchpad, dont touch

## Idea, Notes, Changes (Human scratchpad, don't write up or add to plans unless directed) 

- slimes have small chance to spawn in different colors, dependent on the surface biome then spawn in on slime chunks, color set per biome, swamp is normal, light purple, and dark green. underground can be gray, white, black, red, yellow, orange, blue, pink, dark purple. all drop the same slime item
    - slimes and blue slimes rarely spawn as medium cubes in the world at night in normal mob pool, similar to witches in 
    
- different world border in end, square and smaller, cut after amplified biomes if added at edges

- mirage isles false dh data?
    - keep as data even though its simply water, replace if terrain changes their, show distant island with same look as a mirage isle

- sugar cube is 2x2 sugar, block of sugar cubes is 3x3 of sugar cubes, horses eat sugar cubes, sugar cubes and blocks of sugar not transferable in any way unless through sugar

- map wraparound
    - minimap curve rendering

- patches of thin ice in large open frozen water, small to huge, cant support boats or players or most mobs, passive mobs cant pathfind thin ice while hostile and villagers can, add ice and snow mounds, icicles on large generated ice sheets, slows traversal, sliding into icicles on boat has decent chance to break the boat based on speed 

- normal fall speed from diving boots in end deals identical fall damage

- trash slot engineer recolor
    - trash slot explanation hover 'place items here to trash them'
    - trash slot should not allow trashing named or enchanted items (config), add option for '3 press' of new item overtop to delete these items

- dynamic villager trades (reroll every day), so 1 villager cant be relied on

- recall potion, magic mirror to return to spawnpoint. only one /home so spawn point could be different for utility. use magic mirror to go to spawn/hub buy crouch click through to cycle modes?

- automated test suite run in server to evaluate stability after update in development stage, fake player bots

- find a way to merge jei info pages into a scrollable/tababble within jei for long notes (dont change tab, also allows scrolling)

- hub 
    - tokens
        - purchased w/ coins
            - cap per daily buy
        - found in loot
        - found in loot boxes when opened
            - loot boxes
                - found in loot and dropped by mobs, rock theme
                - item that must be brough somewhere else/do a process to open, like using mechanical press, asking a smith to smash it open for an emerald trade
                - randomized output, ore, gems, scrap, etc
                - stardew mechanic, geode or cobblestone encased item?
                    - different tiers of encased, cobblestone vs deepslate vs obsidian
                    - cobblestone requires cutting board hammering or hammering manual craft
                    - deepslate requires mechanical press
                    - obsidian requires helve hammer
                    - each can be opened by a villager trade for an emerald cost unlocked at certain levels
                    - trade or craft for 'cracked' item that can be used like xp nugget to open for random reward
        - used for all novelty/gambling/cosmetic economy 
        - 100x multiplier , so values are much cheaper than coins
        - coins buy resources, unlocks, food, etc
        - shops take coins and tokens, shows exchange rate and is always exact for convinence
    - viewports
        - take tokens
        - puts the player in spectator, teleports them to a structrue/biome in the world, chunkloads the area, and gives them 30s/60s to fly around and see things. chat command to exit, count down at 15, 5, 3,2,1