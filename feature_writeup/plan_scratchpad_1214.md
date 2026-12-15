# Scratchpad batch 2026-12-14 plan (2026-12-14)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of this batch of changes; any agent working on it
adds to it. Row status and row text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --plan plan_scratchpad_1214.md --open`. Open decisions:
[plan_scratchpad_1214_decisions.md](plan_scratchpad_1214_decisions.md).

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| R1 | player config "force/dont_override push options" | Add a force option (per-file version) | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R2 | "reduce long lint checks, dont scan documentation" | Install gate runs code checks only | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R3 | "thunder in desert" / "disable sand winds on rain" | Sand winds during thunder only, taller and wider | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R4 | "backport 2.0 features" (Via Romana) | 2.0 features before desire paths; both as an addon on 1.1.3 with the 2.0 jar as optional donor; no backport jar | 2026-12-14 | chat 2026-12-14 |
| R5 | "snowy conversion ... sooner than layers" | Layer-by-layer melting applies to snowy-turning blocks; removing snowy is one more step after all layers are gone; mining the snow skips it (replaces the D9 default in plan_scratch_fixes_1213) | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R6 | "all copper building grouped in jei" | Every oxidized block has washing or acid etching recipes; all listed except waxed; new oxidized group (reverses plan_creative_oxidation.md R16, R17) | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R7 | "more uses for rose gold" | Own shaped recipes for gear; golden recipes stop accepting rose gold (reverses recipes/metal #7) | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R8 | "witch hats ... new tier" | Two tiers for now: novice (default) and master (all others); new hats pinned for later; hats move to Creative Magic then | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R9 | "freezing immunity" | A new Cold Immunity effect and potion; dragon armor unchanged | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R10 | "mca needs better ... armor system" | File the armor overwrite as a bug now, ahead of the rework | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R11 | "cannon ball into existing" | Backport the Supplementaries cannon first; investigate Old Guns cannonballs and merge or cut; widen the brazier search | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R12 | "temperate clothes" / "fix terrible naming" | Names used everywhere: Warm clothing, Very warm clothing, Cool clothing, Temperate clothing | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R13 | "range around cradle" | Awareness is held by the main mob claiming the colony chunks: only the large one if a large exists, the last small one if the rest are destroyed | 2026-12-14 | AskUserQuestion 2026-12-14 |

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `releases #7`, `process #17`, `temperature #124` | agent | no | not run | none |
| 2 | `mod-integration #211` | agent | no | not run | none |
| 3 | `mod-integration #212` | agent | no | not run | design doc |
| 4 | `mod-integration #213`, `mod-integration #214` | agent | no | not run | after step 3 |
| 5 | `feature-porting #2`, `mod-integration #202` | agent | no | not run | none |

The other rows have no order between them.

## Before building

- Design doc first: MCA villager inventory, cooking minigames, the Via Romana addon (its comparison row comes first),
  flesh colony awareness (in [plan_flesh_2.md](plan_flesh_2.md)).
- Via Romana license: the installed 1.1.3 jar says All Rights Reserved; the author's current
  [Responsive Source License](https://github.com/RasaNovum/responsive-source-license/blob/main/LICENSE.md) allows
  addons that do not bundle its code or assets, and needs permission to distribute a backport (read through a
  summarizing fetch; reread the text before publishing).
- Already covered, no new row: temperature GUI and thermometer widget (plan_cold_sweat.md 11.1), the freezing potion
  (Potion of Frost), trial chambers as their own backport (plan_caves_and_chasms.md R20), client settings store
  (`releases #6`).

## Running changes

- 2026-12-14: intake of the human scratchpad; rows added, nothing built.

## Owner notes (verbatim, 2026-12-14)

```text
- reduce long lint checks, dont scan documentation or different scan levels
- what other pack tooling/processes can be sped up? what is executed too often and slows development?

- prevent baby mobs from spawning w/ clothing

- swap unneeded/duplicate philips ruins blocks

- enforce floating island tree/biome type by surface biome, lower frequency

- sandstorms
    - thunder in desert
        - currently renders sand winds? investigate, increase vertical render height by 1.5x and wider particle range 
            - disable sand winds on rain
    - deposit sand piles 

- magma blocks should give burning on contact, (heat water to burning on contact, heat water to hot 1 block out from that, and heat water to warm 1 block out from that), and (heat air to hot on contact, warm 1 block out from that)
    - magma blockw ater seems to work, 

- curios double row
    - remove 'cosmetic head' slot
    - put 2nd/3rd row in same spot as cosmetic head slot, not a new widget
    - icons and icon slots are now unaligned, check dev screenshot 12/14 5:48pm

- clothing that pulls towards center should be 'temperate' clothes

- distant horizions oceans render as empty before generation

- cobblestone snowy walls, and other snowloggable and snowy conversion blocks
    - execute snowy conversion like usual, sooner than layers
    - then fill with layers like usual
    - layer-by-layer removal doesnt turn the snowy block back to normal, mining the snow turns the snowy block back to normal

- show villager heat on mca interact screen

- mca needs better villager inventory and armor system
    - access items in inventory, armor equipped
    - split clothing and armor slots like players, render any armor over worn clothing
    - automatically wear temp appropriate clothing from inventory
    - keep 'armor all the time/only when under attack' options for armor, store armor in inventory

- crows rest on insulated wires, any wires in advanced mode

- convert philips ruins spawners for spawn boxes

- trial chamber backport
- change all ingots to new vanilla ingot shape w/ palette swap (some already look good, review feature_writeup/caves_and_chasms/all_metals.png)

- water splash particles from moving water should have less vertical lift

- hide cold sweat config on pause screen
    - also tweaked controllers, create, quark, vintage improvements
    - add a pause screen button like the whats new that brings up creates 'access config of other mods' screen

- copper shield oxidation?

- rename item stockpile to item silo
    - investigate shipping container item vault mod source

- unified colors on tooltips for information
    - clothing/temp info seems random

- temp icons shouldnt show in creative and temp effects shouldnt apply
    - show w/ thermometer
- flip description of body and environment on hover

- merge blocky siege brazier, cannon ball into existing in pack (supps cannonball)

- blocky siege ships need more/better pillagers

- water wetness only applies if slab depth or greater water is stepped in, 1 second grace period. wetness amount is based on water exposure. walking in 1 block of water causes 50% wetness, brief exposure to water or walking through 1/2-1 blocks of water cause 25% wetness, rain starts at 25% wetness and increases to 50% wetness the longer outside, up to 3 minutes. fully submerged will give full wetness. droplet opacity is based on wetness %

- make train hull, boiler hitbox more accurate? extra width, sloped corners
    - train hull and boiler share recipe, stonecutting converts
    - review boilers/train hulls, design and decor large boilers

- oxidized
    - all copper building grouped in jei
        - all clean copper
        - exposed/weathered/oxidized families in the same order as clean, when availible
        - no waxed shown in jei
    - creative item pick grabs oxidation/waxed state
    - locked copper doors only show as half in copper test world
    - remove waterlogged states from copper test world
    - 'Oxidizes' tooltip on every item that undergoes oxidation, iron rust 
    - exposed (encased pipe, pump, fluid valve, hose pulley, item drain, spout, portable fluid interface, steam motor) has green dark inside of pipe, use non-encased pipe_inside_palette on these as well 
    - new fluid valve guage isnt rendering
    - wthit renders oxidized in their current state
    - copper door hitbox is tiny and unaligned
    - coin stacks and decorative coins need to be drops still
    - floodlight has no hood

- unified 'jukebox line' notification handler, never required but mediates multiple messages from difference sources with priority, shipped in creative compat
    - raspberry pie diet
    - cozy cats pet death, respawn, lost, and found

- water skin usable to convert lava to obsidian, even in nether
    - water skin has 4 fill/pour uses
- lava waterfalls in nether

- soapy bellowing/fan_blowing (instantly?) cleans dirty glass items/blocks, dyed items/blocks

- freezing potion
- freezing immunity
    - dragon armor
    - prevents body temp from dropping below chilly

- asbestos
    - 'mountain leather' in mountain biomes
    - smelted into asbestos
    - used as clothing insulation 
    - more uses

- lilypad regrowth
    - cut lilypad into lilypad clipping (1/4 texture of lily pad)
    - plant lilypad clipping on 2+ block underwater dirt
    - give base recolored sea grass texture and stem/bud when growing up
    - breaking lily pad leaves the stem with a bud directly below it

- make cranberries plantable underwater for better yield
    - grows like connected stem 'lily pad' plant idea in notes

- shrink rain overlay size, increase transparancy, set a higher driplet rate in thunder

- temp gui
    - center icon centered between hearts and food, 2nd icon centered between 2nd row if temps differ
    - with thermometer equiped in curios or in hotbar/slot, the default thermometer widget shows in the same place
        - only 3 borders for hot/cold temps, drop 2nd to last cold and 3rd to last warm

- witch hats
    - new tier smithed with high tier magic (sculk, end, nether materials), botania
    - diamond and gold should give defenses similar to their counterpart helmet but slightly lower, amethyst is slightly lower than iron, novice is slightly lower than copper. novice, apprentice, mage, master. novice is first, apprentice is existing, mage is echo, nether, misc materials, master is end materials. defense is still based on armor helmet. 

- flesh heap structures
    - teeth, sharp and round mostly vertical pillars from the floor and ceiling
    - bile lakes and ponds, bile-falls
    - twisted structures
        - flesh villager structures
            - manual built swaps of some common villager structures w/ flesh and biomancy blocks
            - frequently found hanging upside down from the ceiling or sticking sideways out of the wall
            - flesh pillager can spawn here
        - fleshy greenhouse
            - floor only
            - greenhouse made of flesh hosting flesh plants
        - bone shipwrecks
            - small pieces from every shipwreck shape mod swapped for bone
            - found in bile lakes
    - flesh bed, which allows sleeping upside down from the ceiling or sideways on a wall
        - bed 'hugs' you
    - flesh heap awareness
        - wider chunk range around cradle that alerts all flesh mobs of the cradle if too many flesh blocks are touched or if flesh mobs are attacked within the range
        - remember location and prioritize investigation/resources spent on spawning mobs close to spot
        - will continue to follow player if they touch more flesh blocks, making more awareness updates 
        - awareness is tied to a y-level chunk (chunklet?), and only updates if another awareness event happens in a different 32x32x32
        - hotbar message when made aware 

- audit all warm/chilly, warm/cold, cool clothing bonuses
    - fix terrible naming

- via romana
    - backport 2.0 features, check later jar
    - path traffic/size/surface (however actually tracked in mod) impacts snow forming on paths, better paths have a lower chance of forming snow layers
    - add desire path system
        - new secondary path system utilizes via romana systems
        - activated by wearing any boots and manually toggling (somehow)
            - keeps track of when player(player only system) is walking on via romana paths
        - coordinates are noted on the path when a player leaves the path onto fresh ground (grasses, dirt, snow (up to 3 layers), others). discard coords if player continues on original path
        - after enough coordinate notes in a specfic area, a desire point is create 
        - desire points are rough approximations of the start of a desire path
            - using the desire point (doesnt return to main path) 
                - determine destination
                    - track where players rejoin paths
                    - enough return destinations creates another desire point in the same way as the first
                    - desire path tracking works for entering or leaving at both points now
                    - first step, more specific tracking doesnt occur until destination is found
                - keep track of the specific non-path blocks that players walk on as leaving and returning to the path
                    - refine the desire point position, and ensure the behavior is valid for a desire path. config options can prevent path generation if enter and leave points are too far apart, wandering through 1 chunk field strip in a roughly random place starting and ending each time shouldnt count
                - concurrently keep track of the world-path of players, ensure using a fast way to compare similarities of players world paths
                    - total/max/average variation from each other 
                - enough similar paths forms desire paths, and path blocks start forming
                - players turn fresh ground to path blocks when stepping on them on newly defined paths
                - path starts as conversions of the fork point according to the enter and leave paths players take, with high detail
                - after split points are at least partially eroded by players, 'bread crumb' trail can be blueprinted on the average path, with lower detail
                - bread crumb trail becomes a shaky path, then a small footpath, then something resembling a village path in size/thickness, and a large path slightly bigger than this (requires a lot of traffic in its wide area)
                - path can amended if the players split off from the blueprinted path, return, and/or complete the path without converting blueprinted blocks when many remain uneroded 
                    - if significant enough conversion exists on the existing path, like in the case of a path upgrading but players redirecting, new path is used and old path becomes seperate branch off the desire path
                    - this assumes the desire points are still being traversed to and fro, and the new path decision happens far enough away from the fork points. attempted ammended paths that go near other unrelated paths without a desire point or too close to its own desire point are not created. these cases are handled by desire branches and desire point refining
        - desire paths are 'dormant' when players dont walk outside the path, and blocks are not converted/weathered
        
        - desire paths can branch off of dormant desire paths
            - notes coords when leaving desire path, discard coords if player continues on original desire path
        - desire paths can be manually deleted with a tool
            - used for destroying or maintaining the current size of a desire path without relying on dormant
            - desire path will not form over other final stage desire path blocks
        - max chunk length and time from original path/desire path before canceling search/tracking

- mod to store some players keybinds/resolutions/settings/client_configs on the server they join? (intake 2026-12-13 -> releases #6, plan_update_pipeline.md)
    - restore command allows reloading game with new settings, if pack needs fresh install for example. can apply stored diffs of configs after updates to client configs resets intented configs. requries a push from players, specification/select list?
    - require player to accept w/ command?

- nether portal failure
    - soul audio, purple particles in the would-be frame shape, 1/4 flint and steel damage
    - no damage explosion shortly (1/2 second) after w/ no particles, coming from the light point. dispels the purple particles into white on explosion and then nothing in 1 second
    - player gains flat bonus from first failed light (permanant enchantability bonus? other magic effect? display in stats tab)

- fall damage reduced by 50% in the end, scale to match fall speed, boost height required to take damage

- disable immersive portals nether portals on client-of-server's side? enable for low end machines, still requires loading screen?

- afk captcha test 'click the boats/minecarts/bells'
    - seen existing mod
    - dont kick if failed
    - make player invisible to mobs when in captcha

- end dead coral biome
    - check existing end biome mods in and out of pack

- immersive cooking minigames
    - minigames that take longer to cook food at existing stations
    - make optionally craftable for as many foods as possible on as many stations as possible
        - creating minigames is low priority in doing this, reusing minigames is also low but slightly higher
    - cooks in batches single minigame food craft, configurable rate per station
    - adds home-cooked flavor
        - lengthens comfort/nurishment, adds flavor slots
        - grilled should also lengthen comfort/nourishment when home-cooked is added, but for a shorter time
    - mods
        - cuisine delight
        - hands on delight
        - hands on series?
        - investigate others

- more mca clothes
    - mix and match some? as variant skins in dropdown style or multiple selectable cloths parts as an outfit style, and baking parts into a skin at selection?
    - in game clothing editor? out of game clothing on villager renderer?
    - remove ugly ones/tweaked outfits?

- item physics further
    - every non-standard item needs a weight
    - bouncy
        - heavier items bounce less
        - lighter items bounce more
        - sticky items, very light items dont bounce, and stick to the side (feathers, paper)
    - slippery
        - heavier items slide further, light items less far, sticky items dont slide
    - very light
        - item type
            - paper, feather, blueprint, maps
            - drops at low constant rate, item physics makes items rock back and forth, flip sometimes, like a falling feather/paper irl

- killing a chicken causes any feather drops to individually pop off with vertical and horizontal force in opposite directions, feather 'poof' noise, chicken feather drop chance

- more uses for rose gold
    - decorative
    - armor, weapons, tools
        - best of both toolsets

- soak test machine
    - currently controlled server usually idles
    - design scripts that can start a server, build/maintain load of desired features, measure performance and capture logs, restart upon failure, and export a result for owner and agent to analyze/debug and execute optimizations

- turbo for distant horizions, investigate
- supplementaries cannon balls?
    - should spawn in groups on beaches, underwater near shipwrecks, islands, randomly in ocean but more rare in warmer oceans
    - check newest jar in decompiled mods
    - investigate other features not in current version


- URGENT!!!!!!!!!!!!!! update pipeline for real players
    - how do players get the latest jars, configs, other tools/data/assets from updates?
    - atlauncher update push
        - investigate how this currently works in other packs
        - requires atlauncher for pack server (fine for private)
        - config force/dont_override push options
    
```
