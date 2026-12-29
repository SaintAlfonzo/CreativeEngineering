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

- pack rename
    - delightful engineering

- server 'mailbox' for players that can deliver announcements, game updates, gifts/rewards, player communication, guide books on updates
    - could be a chat line tool '/mail', less cool but easier
    - through wares system?

- slime jar/bucket
    - serve same purpose, can transfer a slime between a bucket and jar
    - slime jar can fit in curios info slot that renders compass on the hotbar, bucket cant. add altimeter and clock in slot too, investigate other informational items that could fit, idealy if they change sprite

- slime enemies apply sticky of slime/magma cream with sticky color
- need a magma cream block, try honey and slime block recolors with different versions of the magma cream sprite as source palette

- animals that die with poision or wither drop an equal amount of rotten flesh instead of their meat

- wear wooden, iron buckets on head
    - give defense, set bonuses (only show set bonus tooltip when equipped)

- use iso renders for game icons, button art, previews, pack showcases

- animals killed by other animals for food drop less meat and bones in place of those that dont drop

- steel cauldron holds 

- humanoid enemies break down doors by opening them in normal, require door rienforcement and add door locks to all doors
- securitycraft
    - reiforcemnt
        - hopefully a block state, totally remove otherwise
        - dont dim, show in wthit and on break attempts
    - modules
        - tedious, count cost in original device craft and allow all functions on placements

- water flows through partial blocks like fence and gates, similar to original update aquatic waterlogging snapshot behavior

- soaping (through wet sponge next to soap) is a create fan recipe
- bellows as simplified slower create fan, can soap items and blocks in front of it, smokes/washs/soaps/freezes but doesnt smelt/blast/superheat, processes 1 item at a time
    - jei page parity, ponder scene

- washing and dyeing containers/storage blocks item retention audits

- rename flint and steel to fire striker, keep flint and steel and jei lookup key
- cook any soup or stew in a cauldron
- stem tooltips while wearing goggles
    - existing, physical properties of materials and stem jokes
    - vacuum tube, ic functionality and history
    - electron tube: a primative charge cell that functions similar to a vacuum tube. rename to redstone tube?

- industrial heat sources
    - should heat rooms
    - allows boosting heat up to hot or burning, depending on room size and machine type and count


- day linked mechanics, 'stardew' progression
    - add interactable widget screen for calendar item
        - render 28 days
        - allow players to set repeating reminders, on days of the week or number of days
        - event reminders on serrver
    - potential features tied to days passing
        - single growth step at dawn
            - cheese production and aging
            - brewing and alcohol aging
            - fruit tree 
            - cow milk tank refill
            - crop growth
                - growth % value is stored with crop and stage reflects to update it after certain milestones
                - this allows more granular growth behavior
            - animal breeding cooldowns
        - variety per day
            - trades changing, server events/sales cycling
            - weather (rain/thunder/clear all day)
            - daily luck variation
        - new restrictions and features
            - bonemeal a crop once per day to give it a growth boost that night, emits particles when bonemealed and shows in wthit, never instanly grows crops. applies to all fertilizers, some are better than others
            - watering can gives watered state to crops each day
                - boosts growth in temperate and cold
                - provides a very small boost in warm wet biomes
                - avoids a small growth penalty in warm dry
                - avoids a large penalty in arid
                - provides a large penalty in frozen or winter 
                - fertilizing watering can waters and fertilizes crops at the same time
            - shorten days down again to compensate, still longer than vanilla
            - weather totems
    - other notes
        - magic bonemeal, behaves as vanilla bonemeal without limits

- shit
    - monkeys and gorillas throw manure brick
    - horses drop manure slowly, more rapidly when being ridden
    - large animals drop manure
    - mooshrooms poop mushrooms and mushroom colonies (planted), turn grasses to podzol and podzol to mycelium
    - mooblooms poop their flowers on the ground (planted)
    - animals drop manure layers when they are cramped, manure layers have low chance to poision 1 for 15 seconds when walking through, increasing as layers increase
- horses can kick the player if they walk behind an untamed horse, unique death message
- mud fluid
    - slow moving like lava
    - half hitbox, so 1 mud fluid block can only be submerged to knees 1/2 a block
- other stardew mechanics
    - bundles as quests, wares delivery bundle mechanic
    - moss growing on trees
        - can be tied to daily growth
    - mushroooms, mushroom colonies, and moss growing on stumps on grass near other mushrooms/moss/greenery

- disable auto emptying bottles when using for air underwater with heat in offhand

- drop outline tints on special framed blocks, like sticky, target, pressure plates and doors (intake 2026-12-28 -> plan_creative_frames.md)

- death to freezing leaves corps vertically frozen in place
    - add frost overlay and capture player arm/leg/head positions upon death and set corpse articultiono to be the same
    - corpse changes to frostbitten when emptied and despawns after timer just like other corpses
    - integrate with bleedout mod, can be thawed by others in this time

- greenhouse rooms
    - require at least a partial glass ceiling
    - allow non rectangle rooms
    - crops in room without sky access have slight penalty

- no canned bell pepper medleys, stuffed bell peppers
- kegs and wine aging should be affected by room temp, audit current aging/temp checks and merge into primary room temp check 

- finish tipsy and intoxicated merge