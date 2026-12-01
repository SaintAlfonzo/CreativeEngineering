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

feature_writeup/item_physics.md

feature_writeup/plan_shocked_electrified.md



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



- PUBLISH ERRORS FOUND (intake 2026-12-01 -> plan_1.3.1.md)
    - found before publish, will be fixed after publish
        - 8 snow layers turn to snow block
        - snow overlay is applied on snow blocks, disable
        - snow layers wont place on ice or packed ice
        - fleet footed fov needs to be halved
        - bunch 4+ unlocks on raspberry pie ladder view into 2x2 on unlock point, then up to 2x3 (3 high)
        - vanilla diet ladder has speed/strength/haste/regen unlock too early, jump boost/nightvision/luck/water_breathing not unlocked realy enough
        - when dropping will drop an effect, note 'permanant', 'slot' or 'this slot' for where the effect is is dropping from
        - rp effect window auto aligns on left of inventory, disables movable when the inventory is closed in the shortcut was used
        - sum lost hearts and stats on drops
        - wrap lost effects when they reach the bottom of widget, add 2nd and 3rd column to the right of the first effect loss column if needed
        - curios face/honds not rendered in curios slots or named correctly on face items
        - some rings missing curios ring slots (mca, compat handles curios integration, schedule an audit)
        - head curios slot (not cosmetic slot) stayed on player after death
        - expand curios slots horizontally to extra columns when scroll bar is present, expand leftward so right column is always fullest 
        - only 1 ring lands in curios slot on corpse 
            - need to match players curios setup exactly, dont dump back into inventory
            - rings sometimes duplicate?
        - elytra on curios back slot not hidden by visibility button
        - auto fill armor to cosmetic armor when its window is open
        - add engineers gui to curios, cosmetic armor, attributes tab screens
        - remove team manager and open notifications from main inventory screen
        - keep cosmetic armor and curios button present when the other is open, pressing it toggles between the 2 screens
        - attribute screen says 'shift to show details' and expands to nothing (tip just hides), attirbutes already in detail mode and need to be collapsed by default
            - add a brief description of what each stat is, shift to expand shows all the current stats
        - double row of permanant vs temp effects on hud work, id like the same in the main inventory and effect icons closer together
        - elytra pops off back curios slot on reload
        - empty corpses should be attackable to degrade to skeleton and then destroy 
        - show diet effects in inventory in creative
        - no nether fog is visible w/o portals, nether fog should
            - be biome color dependant (biome player is in), put colors on immersive portals too
                - dark red for wastes
                - black for basalt
                - lighter red/orange for crimson
                - dark cyan-ish for warped
                - brown for soul sand
            - configurable, but hard limit at 12 chunks with soft exponenntial starting at 6 chunks
        - lip between soft and sticky blockrunner blocks of the same sink depth (honey and wool), remove lip for different block types with the same sink amount
        - unripe wheat crops, other crops dont show walk through speed  
        - 1st layer of snow doesnt show walk speed wthit or slow down
        - cobwebs fully surrounded horizontal web speed isnt working, acts faster than 5/6 neighbor webs of the same horizontal speed 
        - no raspberry pie effect hover tips show within the diet bonus selection screens
        - swap rp adjustment paper texture for bread
        - add carrot eaten filters to not eaten tab yet as well, excluding unlocked/eaten order sorts
        - test carrot history clear
        - fluid log overview page like food dict, change inside texture
        - build client capture pipeline for mod preview screenshots
            - eat certain foods, clear inventory, open to page on diet log, {move cursor to correct position, capture, move to next screen}
            - open diet buffs, follow {mouse cursor position-> capture-> next action} loop until complete
            - open carrot food dict, follow {mouse cursor position-> capture-> next action} loop until complete
            - clear rp diet and carrot diet, reset player position and camera angle, clear inventory
            - follow this loop for every set of foods and instructions that come with it
        - new rp page shots
            - ladder and diet bonuses after diversity goes up then down
            - Missing shots:
                - the inventory diet bar
                - full diet (use vanilla)
                - carrot dict hover over eaten/uneaten
                - a grayed slot that kept its choice
                - a readable action bar message (the ones in the Jump Boost shots are faded)
                - the Drop confirm panel
                - a slot covered by a permanent buff
                - the gate line plus a drink's tooltip
                - the Diet Log and Liquid Diet Log recipes in Just Enough Items
                - the Liquid Diet Log open
                - Could use more: the Overview gate line, and the Food Dictionary's uneaten page and custom order.


- PUBLISH GOOD
    - vanilla rp milestone icon switching 
    - effect unlocking works and looks good
    - diet effects snapping and look
    - adjustment works
    - food dictionary sort works and remembers
    - curios/elytra/cos armor on corpse renders correctly
    - skeleton curios/elytra/cosmetic/hands worked perfect
    - dense wheat slowdown works
    - pigs on wool and honey are the same height
    - dropped items on wool, sand, and slime lie on top of the block
    - 6 and 7 layers of snow prevent jumping up a block
    - cobwebs work almost entirely (horizontal speed in fully surrounded blocks)

- pack needs to be able to ship default keybinds
- log warning/error piping
    - known.log file for known trivial log noise, hidden from latest.log
    - error.log, file for known breaking/adressable bugs, copied from logs for known failure patterns w/ previous log lines

- blockrunner fall reduction
    - passthrough layers by height
        - not snow/sand
    - soft, dust, spongy, other material types

- 'And finally, a wafer-thin mint' tooltip/jei joke language on satiated
- cat morning gift audit
- automatic panorama advancement each game start
    - each mod can add its own panoramas to the folder to cycle through, pack adds its own too

- texture tool gui
    - generate log of all user actions on given file when saved, use to build texture source docs
    - generate cmd tools that can take a list of texture tool steps and execute them to achieve existing textures, minus hand tweaked

- grappling hooks
- identify what can be moved from common to compat
- rotate double flower pot based on direction looking while placing

- fallout
    - chems
        - prewar only
        - create/immersive_engineering-like textures
        - expensive late game crafts
        - types
            - mentats- long significant xp boost
            - buffout- strength
            - day dripper- luck, trade prices
            - jet- speed, jump boost
                - time slow in single player? check other mods time slow
            - stimpack- instant health, health boost, strong short regen
            - medx- resistance
            - radiation
                - investigate mods w/ radiation sources, add meds if present
                - radx, rad-away            
    - nuka cola
        - bottles
            - expensive bottle craft
            - 'Proprietary intellectual property of Nuka-Cola Corporation.\n Not designed for unauthorized reuse.'
        - cola
            - bottled
            - fluid
            - variants
            - sugar rush, caffinated, other effects from cola and varients
        - complex mid game crafts
    - tech?

- ponder expansion
    - check other ponder mods
    - audit current ponders
        - textures loading
        - accurate/up to date info
        - scene or text changes
    - new ponders
        - quark
        - supps
        - immersive weathering
        - melting, freezing, temperature mechanics
        - salt mechanics
        - immersive engineering/petrol
        - pneumaticcraft
        - beacon, conduit, wither summoning, dragon respawning, other vanilla mechanics
        - enchanting
            - enchanting layout
            - enchanting power
            - other magic behavior

- camo
    - middle click creative
        - first click picks camo, middle click w/ camo block in hand picks framed/copycat block
    - framed blocks have 'cheap but don't work in the schematicanon' tooltip, drop copycat on framed blocks resource pack
        - allow placing filled frames into schematics?
            - if so, merge into copycat blocks, copycat palette on kept framed blocks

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
    - nuggents
        - semi common
        - copper, iron, gold, zinc


- move brain freeze to delight? used by anything else?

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
    - crimson mosquitos in flesh heap
    - huge bone pillars, more bone features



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
