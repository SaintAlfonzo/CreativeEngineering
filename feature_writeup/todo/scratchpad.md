# Scratchpad

## Open plans, dont touch


feature_writeup/plan_load_tick_perf.md

feature_writeup/plan_scratch_fixes_r1126q.md
feature_writeup/plan_wave1_publish.md

feature_writeup/plan_wave1_rebuild.md



feature_writeup/project_pages/page_audit_2026-11-26.md







feature_writeup/plan_flesh_that_hates.md
feature_writeup/plan_creative_flesh.md

feature_writeup/plan_yuushya_backport.md
feature_writeup/plan_rp_2_0.md



- feature_writeup/farming_for_blockheads.md
    - Courier Spawn Point texture and recipe are still temporary. The wider rabbit trap mob list is pinned
- feature_writeup/plan_creative_oxidation.md
    - P5 (render cache limit, keeping the stage across Create block swaps). It waits on tests SQ-OXD-09 and -10.
- feature_writeup/snow_real_magic.md
    - the snowed grass pad bug (mod-integration #37). The umbrella row #13 is still Planned although its fold-in rows are in Testing 

## Prompt scratchpad, dont touch

id like you to use subagents to execute "feature_writeup/plan_load_tick_perf.md

feature_writeup/plan_scratch_fixes_r1126q.md
feature_writeup/plan_wave1_publish.md

feature_writeup/plan_wave1_rebuild.md". prioritize building over running the tests. run performance captures, shallow and deep for testing and some eval. leave testing for the end, and then test both client and server. 


## Idea, Notes, Changes (Human scratchpad, don't write up or add to plans unless directed)

- pack needs to be able to ship default keybinds
- log warning/error piping
    - known.log file for known trivial log noise, hidden from latest.log
    - error.log, file for known breaking/adressable bugs, copied from logs

- blockrunner fall reduction
    - passthrough layers by height
        - not snow/sand
    - soft, dust, spongy, other material types

- 'And finally, a wafer-thin mint' tooltip/jei joke language on satiated
- cat morning gift audit

- rare ice
    - configurable frequency dials affects how often rare ice appears, below dials affect loot table chosen only
    - 2 types
        - world gen: only spawned when chunks generate, larger more valuable loot table
        - regen: can spawn when ice is formed in a biome under the right conditions, smaller loot table
    - fish
        - most common
        - follow the biome of ice spawn
        - low chance for spawn when ice generates in world, makes up vast majority of regen table
    - lily pads
        - lily pads and other plants on top of water have high chance of moving into rare ice when water underneith freezes, doesnt drop item in world
    - tools
        - sword,pick,axe,shovel,hoe,knife
        - semi common 
        - never full durability (below 75%, configurable)
        - rare enchantment chance, more common on better materials (material rolled first)
        - wood, copper, stone are common, iron and gold are rarer

- inside leaf layers
    - render leaf texture cross (like fire orientation) with normal transparancy to prevent seeing through easily

- lily pad 'seed' planted underwater that spawns lily pads above it?

- flesh 2.0
    - entrails as passable block?
        - very slow honey-like speed
        - render inside entrails texture on faces and cross like fire/leaf layers
        - scrolling entrail low tranparancy overlay
            - forward and backward scrolls up and down
                - falling scrolls up, raising scrolls down
            - left and right scrolls left and right
        - crouch to slowly sink, hold space to slowly rise while fully in entrails, gravity unaffected otherwise
        - mobs wont path through
        - falling through slows player and reduces fall damage by speed
            - all configurable values
            - single entrails block 
                - stops fall damage without bouncing player up to a height/entrance_speed
                - slows player down and stops momentum when when player's bottom half is fully in entrails, 'standing' on block below entrails, no fall damage up to certain height/entrance_speed
                - slows player fall speed by certain amount and passes player to next block past last height/entrance_speed limit
                    - another entrails block will continue this calculation with new player height/entrance_speed
                    - a solid block will cause fall damage at height/entrance_speed
            - works for vertical or horizontal (elytra) momentum
    - bile  
        - bile fluid, spawns as block in flesh heap, acid damage
        - some fth mobs spit bile


- loading tip
    - ensure tooltips can be weighed
    - jei search shortcuts, high weight
        - ^ for color
        - \# for mod
        - $ for tag?

## Golden Buffs, WIP Dont move

- golden food buffs
    - all effects and saturation/hunger are identical within family
    - fruit
        - golden: regen 2 5s,  speed 2 30s, nourishment 1 30s
        - gilded: regen 3 20s, speed 3 60s, nourishment 1 60s
    - veggie
        - golden: regen 2 5s,  jump boost 2 30s, nourishment 1 30s
        - gilded: regen 3 20s, jump boost 3 60s, nourishment 1 60s
    - meat/fish
        - golden: absorption 2 60s,  resistance 2 15s, nourishment 1 60s
        - gilded: absorption 4 120s, resistance 4 60s, nourishment 1 120s
    - sweets
        - golden: regen 2 5s,  speed 2 15s, nourishment 1 30s
        - gilded: 
    - meals
        - golden: regen 2 5s,  speed 2 15s, nourishment 1 30s
        - gilded: 

    - exceptions
        - golden carrot: jump boost to night vision (60/120s)

- current gold food buffs

    - Current effects (from kubejs/exported/food/foods.json dump, 2026-11-07). Hunger shown as golden / gilded.

    - Standard golden effects: 
            Regeneration II 5s, Absorption I 120s, Nourishment I 120s

    - Standard gilded (enchanted) effects: 
            Regeneration II 20s, Resistance I 300s, Fire Resistance I 300s, Absorption IV 120s, Nourishment I 240s

    - Every item below has the standard effects unless a note says otherwise.

    - fruit
        - Golden / Gilded Apple (8 / 16)
        - Golden / Gilded Melon Slice (4 / 8)
        - Glistering Melon Slice (4): Nourishment I 120s only (pack item, no gilded form)
        - Golden / Gilded Sweet Berries (4 / 8)
        - Golden / Gilded Glow Berries (4 / 8)
        - Golden / Gilded Chorus Fruit (8 / 16)
    - veggie
        - Golden / Gilded Carrot (6 / 12)
        - Golden / Gilded Beetroot (2 / 4)
        - Golden / Gilded Baked Potato (10 / 20)
        - Golden / Gilded Dried Kelp (2 / 4)
        - Golden Moss Clump (4): Regeneration II 10s, Nourishment I 120s (no absorption)
        - Gilded Moss Clump (6): Absorption III 80s, Regeneration II 15s, Water Breathing III 80s, Nourishment I 240s (not the standard gilded set)
    - meat/fish
        - Golden / Gilded Cooked Beef (16 / 20)
        - Golden / Gilded Cooked Porkchop (16 / 20)
        - Golden / Gilded Cooked Mutton (12 / 20)
        - Golden / Gilded Cooked Salmon (12 / 20)
        - Golden / Gilded Cooked Chicken (12 / 20)
        - Golden / Gilded Cooked Rabbit (10 / 20)
        - Golden / Gilded Cooked Cod (10 / 20)
    - sweets
        - Golden / Gilded Cookie (4 / 8)
        - Golden / Gilded Honey Bottle (12 / 20)
        - Golden / Gilded Pumpkin Pie (4 / 8 in the dump; golden_food.md 3.6 expects 16 / 20 from the pie's input, check whether the dump is stale)
        - Golden Cake slice (Java, GoldenCakeBlock): 4 hunger, Regeneration II 5s, Absorption II 120s
        - Enchanted Golden Cake slice: 8 hunger, Regeneration II 20s, Resistance I 300s, Fire Resistance I 300s, Absorption IV 120s
        - Golden Roll / Golden Roll Slice (Roll Delight): no effects
    - meals/prepared
        - Golden / Gilded Bread (10 / 20)
        - Golden Nutritional Bar (10): Nourishment I 120s only (Miner's Delight, no gilded form)
    - not sorted into a family
        - Golden Coffee Beans (Rustic Delight): no effects
        - Golden / Gilded Milk Bucket: listed with the standard effects but they never apply (milk clears effects, never "eats")
    - NO SOUPS OR STEWS, these are removed. Still present in the dump with the standard effects: Golden / Gilded Beetroot Soup (12 / 20), Mushroom Stew (12 / 20), Rabbit Stew (20 / 20)
    - Canned versions (CE canned goods) carry scaled-down effects: Regeneration II 1.25s, Absorption I 30s, Nourishment I 30s (moss can: Regeneration II 2.5s, Nourishment I 30s; nutritional bar can: Nourishment I 30s). Canned Golden Apples (canned_goods) has no effects in the dump.
