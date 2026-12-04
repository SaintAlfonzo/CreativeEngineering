# Creative Flesh 2 design (2026-12-02)

> **Superseded by [plan_flesh_2.md](plan_flesh_2.md)** (2026-12-04). Kept as a record; do not edit.

**Type:** design doc ([layout.md](todo/layout.md) type d). Guides decisions before code is written; archived once built.
Rows: `python3 tools/todo.py find --plan plan_flesh_2.md` (status lives there, not here). Order: [plan_flesh_2.md](plan_flesh_2.md).
Earlier flesh work and rulings R1 to R68: [plan_creative_flesh.md](old_plans_need_execute/plan_creative_flesh.md).

## 1. Goal

A second pass on the Visceral Heap and its mods: passable Entrails, Biomancy's acid as Bile with its own conversions, Dead
and Rotten Flesh block sets, Biomancy blocks and blobs fitted to the pack, new Heap features and mosquito behavior.

## 2. Constraints

- Third-party jars (Biomancy, Flesh That Hates, Biomes O' Plenty, Architects Palette) stay untouched.
- Textures: human art or the owner's tools only, a sources.csv row each. Architects Palette is All Rights Reserved.
- Recipes and tags through `global.NCH` and `global.tags`; new ids follow the owning jar.

## 3. Owner notes (verbatim, moved from the scratchpad 2026-12-02)

```text
- flesh notes
    - entrails
        - more veins
        - veins dont replace features, only walls/floors/celings
        - veins continue from floor/wall/celing
        - wider (3x)
    - flesh burn
        - all flesh/entrails burn to rotten flesh on lava contact
            - on worldgen as well
    - biomancy
        - decode all tooltips by default
        - drop 
            - flesh block
        - remove 'special' slab placement, force slabs as top/bottom, add a vertical slab variant for each slab 
            - generate flesh slabs and stairs in flesh heap biome (on curves in wall/floor/ceiling)
        - packed flesh is 9 raw flesh slice storage, usable for packed flesh blocks
        - recolor flesh stairs, slabs, walls, packed slab/stair/wall/block to flesh block color
        - remove '2' from mod display name
        - replace item tooltips and rendering w/ pack default
        - decomposer review
            - define all biomancy intermediate products conceptually
            - then review all inputs and outputs
            - biotic matter, merge with organic matter/mash/waste
        - replace raw meat input in biomancy crafting station recipes w/ porus flesh 
        - blob
            - keep flesh and hungry blobs, need a recolor to flesh palette
                - exclude teeth/mouth/boneshards/eye, recolor the rest to flesh block
            - remove legacy, both primordial
        - permeable membrane rendering like leaves, slowdown/climbing
    - blood/lava interaction
        - flesh block?
    - flesh ladder
        - rename to spine ladder
        - supports its own weight
    - flesh structures?
        - tendon chain, spine ladder
    - bile
        - adapt acid to bile
            - acid places in nether
            - bile/lava, bile/blood interaction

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
```

| Note | Class | Row |
|---|---|---|
| entrails: more veins; veins dont replace features; continue from floor/wall/ceiling; wider (3x) | clear | `mod-integration #69` |
| flesh burn: all flesh/entrails burn to rotten flesh on lava contact, on worldgen as well | conflict -> FL12 | `mob-and-block-tweaks #3` |
| biomancy: decode all tooltips by default; remove "2" from mod display name; replace item tooltips and rendering w/ pack default | clear | `mod-integration #89` |
| biomancy: drop flesh block; recolor flesh stairs, slabs, walls | open -> FL3 | `mod-integration #71` |
| remove "special" slab placement, vertical slab variant for each slab | clear | `mod-integration #72` |
| generate flesh slabs and stairs in flesh heap biome (on curves) | clear | `mod-integration #73` |
| packed flesh is 9 raw flesh slice storage; recolor packed slab/stair/wall/block | clear | `mod-integration #74` |
| decomposer review | clear | `mod-integration #90` |
| biotic matter, merge with organic matter/mash/waste | open D6 | `mod-integration #91` |
| replace raw meat input in biomancy crafting station recipes w/ porus flesh | clear | `mod-integration #92` |
| blob: keep flesh and hungry, recolor; remove legacy, both primordial | open -> FL18 | `mod-integration #88` |
| permeable membrane rendering like leaves, slowdown/climbing | open D3 | `mod-integration #93` |
| blood/lava interaction, flesh block? | open -> FL13 | `mod-integration #76` |
| flesh ladder: rename to spine ladder, supports its own weight | open D4 | `mod-integration #94` |
| flesh structures? tendon chain, spine ladder | open D5 | `mod-integration #95` |
| bile: adapt acid to bile; acid places in nether; bile/lava, bile/blood interaction | open -> FL4, FL13 | `mod-integration #77` |
| flesh 2.0: entrails as passable block (speed, sink/rise, pathing) | conflict -> FL1 | `mod-integration #65` |
| flesh 2.0: inside rendering and scrolling overlay | clear | `mod-integration #66` |
| flesh 2.0: falling through slows and reduces fall damage | clear | `mod-integration #67` |
| flesh 2.0: bile fluid block in flesh heap, acid damage | open -> FL4 | `mod-integration #84` |
| flesh 2.0: some fth mobs spit bile | open -> FL5 | `mod-integration #82` |
| flesh 2.0: crimson mosquitos in flesh heap | open -> FL15 | `mod-integration #83` |
| flesh 2.0: huge bone pillars, more bone features | open -> FL17 | `mod-integration #85` |

Rows that come from rulings and marked notes rather than a single note line:

| Source | Row |
|---|---|
| Entrails family shapes and wall (FL1) | `mod-integration #68` |
| Rotten Flesh shapes (FL2) | `mod-integration #70` |
| Dead Flesh set (FL12) | `mod-integration #75` |
| Bile on blocks (FL7, FL11) | `mod-integration #78` |
| Bile on items (FL8, FL9) | `mod-integration #79` |
| Deadwood (FL10) | `mod-integration #80` |
| JEI pages (FL14) | `mod-integration #81` |
| Rotten Flesh at bedrock (marked note) | `mod-integration #86` |
| Rotten Flesh patches (marked note) | `mod-integration #87` |
| Redstone acid (marked note) | `mod-integration #96` |
| Biomancy bone block review (marked note) | `mod-integration #97` |

Overlaps noted before the rulings (answered by section 5 where a ruling exists):

| Note | Meets | Question |
|---|---|---|
| Passable Entrails | Part F 3.7 / R11: Entrails takes Porous Flesh's block values (hand-breakable, wall slide, very_sticky tier, jump factor 0.5, slab, stairs, vertical slab, veins and globs in worldgen) | Replace the solid block, add a second passable block, or make only the veins and globs passable; the slab, stairs and vertical slab have no passable form |
| Passable Entrails | Part F F5.10 (floating Big Incubators) and worldgen globs inside flesh | Globs are inside flesh and never touch air, so only veins on surfaces matter |
| Bile fluid | Part A 6.3 (Bile Gland stays) and B-g (Biomancy acid: orifices make unlimited sources, Corrosive ignores hurt immunity); `tooling/scratch-1115-follow-ups #18` | One acid system or two; Biomancy bile and acid are D8's containment topic |
| FTH mobs spit bile | Part F 3.3 (no infection effect) and the mob roster | A new attack on kept mobs; which ones |
| Bone pillars | Heap Ancient Remains (`corpses #7`), Part A bone items | Same bone-item loot set or new |
| Mosquitos | Part F R5 and the spawn pool | A new mob, so needs its own plan rows |

## 4. Decisions to make

Pinned 2026-12-02 (owner: "put a pin in the rest for now"). Nothing here is ruled.

| # | Question | Who decides | Needed before |
|---|---|---|---|
| D7 | Bile audit open questions ([bile_audit.md](flesh_that_hates/bile_audit.md)): cauldrons, Biomancy builds under lava and the pin, other water, mob and wooden buckets, organic blocks and items, heads, clothing and magic fiber, tickets and cartridges, mossy and prismarine coral without a twin, Engineer's Decor wood, wooden windows, food vessels, and the proposed readings in its section 4 | owner | Bile rows |
| D10 | Which items besides Biotic Matter join Organic Mash (Biomass and the rest of the [sheet](flesh_that_hates/organic_matter_compare.png)) | owner | merge |

D1 to D6, D8 and D9 were ruled (FL40 to FL42, FL45 to FL50). The audit CSV applies rulings up to FL46; FL47 to FL50 are not
yet applied to it.

## 5. Decision log

AskUserQuestion 2026-12-02 unless the topic names another source.

| # | Topic | Ruling |
|---|---|---|
| FL1 | Entrails | The existing Entrails block and every block of its family (block, slab, vertical slab, stairs, wall; the set mirrors the flesh blocks) are passable the same way (flesh 2.0 behavior). Slabs and stairs are used in worldgen as flesh should. Replaces the solid-block values of Part F R11 where they conflict |
| FL2 | Rotten Flesh set | Mirrors the same shapes, solid |
| FL3 | Solid flesh family | BOP Flesh with Biomancy's flesh slab, stairs and wall (plus a vertical slab), recolored; Biomancy's full flesh block is dropped |
| FL4 | Bile | Biomancy acid is the Heap's Bile |
| FL5 | Bile spit | Cradle, Drifter, Herpad, Stretcher, Scuttler |
| FL6 | Biomancy behavior (E1) | Owner plays it first; D8 and D9 stay waiting |
| FL7 | Bile on blocks | Melts culinary and confectionary blocks; clears Display Delight plates and coasters. Flesh is converted, not immune: BOP Flesh, Porous Flesh and Entrails turn to Dead Flesh. Bones are immune. Rotten Flesh dissolves |
| FL8 | Bile and food | Food dissolved in an incubator's chunk (item form included) adds to that incubator's lifeforce |
| FL9 | Bile and organics | Wood, paper, fabric and other pure organics dissolve slow or fast, add no lifeforce; items dissolve after a short or longer time and can be picked up before. Fast: paper and cardboard, fabric and fiber, dried plant matter, fresh plant items, leather and hides, bamboo and wicker. Slow: the rest (mushrooms and fungi among them) |
| FL10 | Deadwood | The whole Driftwood set is renamed Deadwood, existing sources unchanged; wood sets do not dissolve, they convert to Deadwood |
| FL11 | Other Bile conversions | Corals to dead coral; grass, nylium and mycelium to dirt or netherrack; podzol and rooted dirt to dirt; mossy stone loses its moss; moss dissolves; wart blocks and leaves under Bile break; crops next to Bile break; other plants next to Bile become Dead Bush |
| FL12 | Dead Flesh | New block and block set: the Rotten Flesh texture, palette-swapped brown or black. Every flesh type block (Entrails family and Biomancy flesh builds included) burns to it on lava. Rotten Flesh stays as it is in lava. Flesh plants are destroyed by lava and by Bile. Replaces "burn to rotten flesh" (`mob-and-block-tweaks #3`, flesh notes) |
| FL13 | Blood, lava, Bile | Blood touching flowing or source lava, or lava touching blood: the contacting blood source becomes Dead Flesh. Bile and blood touching: the blood becomes Dead Flesh |
| FL14 | JEI | Pages for every lava interaction and every Bile interaction and conversion |
| FL15 | Crimson Mosquitos | Spawn from the air on top of blood source blocks, stay near blood; when under half full and not in combat, land on a block next to blood, face it and fill until full. Without blood they perch on the sides of Porous Flesh (model rotates; existing or new). Blood pools become a flesh biome feature like Bile pools. Flesh mobs attack them and they flee |
| FL16 | Natural spawn pool (D10) | Agent drafts: single mobs, low rates (Flesh Humanoids, Flesh Animals, Pincher, Snatcher, Drifter); owner edits |
| FL17 | Bone pillars | Terrain only, plain bone blocks |
| FL18 | Biomancy blobs | Legacy Blob and both primordial blobs removed; Flesh Blob and Hungry Flesh Blob kept and recolored |
| FL19 | Dead Flesh palette (chat 2026-12-02) | Finalists 02 blackstone, 09 netherite block, 11 soul soil, 12 soul sand, 15 coarse dirt; the final pick follows a comparison beside the current flesh blocks |
| FL20 | Dead Flesh and Bile (chat 2026-12-02) | Dead Flesh is immune to acid |
| FL21 | Item physics (chat 2026-12-02) | Items skim, float or sink in acid exactly as in water |
| FL22 | Dropped wooden items (chat 2026-12-02) | Convert, at the slow time (FL10) |
| FL23 | Dissolve times (chat 2026-12-02) | Fast 3, slow 10, configurable (read as seconds: agent default, unconfirmed) |
| FL24 | Wood without a Deadwood twin (AskUserQuestion 2026-12-02) | Dissolves slowly |
| FL25 | Wood with no species (AskUserQuestion 2026-12-02) | Dissolves slowly |
| FL26 | Containers (AskUserQuestion 2026-12-02) | Bile does not touch a container holding items; empty ones convert or dissolve |
| FL27 | Proposed conversions (audit section 4) (AskUserQuestion 2026-12-02) | Accepted: coralstone and coral to dead, infested to clean, soils to dirt, brick cracking (upstream erosion pairs included), copper oxidation and iron rust |
| FL28 | Nether and bamboo wood (AskUserQuestion 2026-12-02) | Crimson, Warped and bamboo wood sets convert; loose fungi dissolve slowly, loose bamboo fast |
| FL29 | Bone items (AskUserQuestion 2026-12-02) | Bone, bone furniture, teeth, claws, horns and shells immune; marrow food and broth dissolve as food |
| FL30 | Glass and packaging (AskUserQuestion 2026-12-02) | All glass is acid proof; cans, jars and bottles are immune in Bile |
| FL31 | Player data (AskUserQuestion 2026-12-02) | Written, mapped, photographed or enchanted items are immune |
| FL32 | Other plants (AskUserQuestion 2026-12-02) | Vines, water plants, cactus, cane, bamboo plant, chorus, mushroom and fungus plants become Dead Bush where one fits, else break |
| FL33 | Pots and flowers (AskUserQuestion 2026-12-02) | Potted plants become a potted Dead Bush; Botania functional flowers immune |
| FL34 | Biomancy blocks in Bile (AskUserQuestion 2026-12-02) | Pinned until more Biomancy play (lava burning of flesh builds, FL12, stands) |
| FL35 | Golden food, potions, buckets (AskUserQuestion 2026-12-02) | Golden food and potions immune. Buckets follow the water item physics. A lava bucket in water or Bile becomes an empty bucket and obsidian; a water bucket in Bile becomes a Bile bucket; culinary buckets empty in Bile and add their value to lifeforce where they can |
| FL36 | Speeds (AskUserQuestion 2026-12-02) | Culinary blocks and food fast; Rotten Flesh blocks slow |
| FL37 | Produce blocks and crates (AskUserQuestion 2026-12-02) | Dissolve fast as food |
| FL38 | Display Delight plates and coasters (AskUserQuestion 2026-12-02) | The food goes, the plate or coaster stays |
| FL39 | Treated wood (AskUserQuestion 2026-12-02) | Immersive Engineering treated wood and SecurityCraft reinforced blocks immune; Botania wood converts |
| FL40 | Dead Flesh (replaces the FL12 source and FL19) (AskUserQuestion 2026-12-02) | Three blocks, one each for Flesh, Porous Flesh and Entrails (none for Rotten Flesh), deepslate palette; block, slab, vertical slab, wall, stairs ([renders](flesh_that_hates/dead_flesh_renders.png)) |
| FL41 | Membranes (AskUserQuestion 2026-12-02) | Slow and climbable; inside rendering as leaf layers are handled |
| FL42 | Spine Ladder (AskUserQuestion 2026-12-02) | Holds when connected to support above or below |
| FL43 | Bucket additions (AskUserQuestion 2026-12-02) | Blood bucket in lava or Bile -> empty bucket and Dead Flesh; fish, axolotl and tadpole buckets in Bile -> mob dies, bucket empties; powder snow bucket in Bile or water -> empty bucket; buckets burn in lava, mob and powder snow buckets without their extra rules there (owner: "buckets burn in lava, exclude from mob and powdered snow rule") |
| FL44 | Biotic Matter merge (AskUserQuestion 2026-12-02) | Identify organic mash, plant matter and paste items of the engineering mods too and compare textures ([sheet](flesh_that_hates/organic_matter_compare.png)); survivor open |
| FL45 | Structures (AskUserQuestion 2026-12-02) | Tendon chain and ladder structures pinned; make flesh conversions of existing Nether and Overworld structures |
| FL46 | Dead Flesh art (AskUserQuestion 2026-12-02) | Recolored at runtime from the installed jars; our jar ships the palette mapping, no copied art |
| FL47 | Biotic Matter merge (AskUserQuestion 2026-12-02) | Merge into Vintage Delight Organic Mash in the pack when Vintage Delight and the flesh mods are loaded; otherwise Biotic Matter stands (owner: "use and merge into vintage oranic mash in pack and when delight and flesh are loaded, otherwise just biotic matter") |
| FL48 | Buckets in lava (settles FL43) (AskUserQuestion 2026-12-02) | All dropped buckets burn, mob and powder snow buckets included; the blood bucket still leaves Dead Flesh |
| FL49 | Dissolve time unit (settles FL23) (AskUserQuestion 2026-12-02) | Seconds: fast 3, slow 10 |
| FL50 | Dropped flesh block items (AskUserQuestion 2026-12-02) | In Bile or lava they become the matching Dead Flesh items, which are lava proof and float on lava |

Notes the owner asked to mark:

- Redstone acid should later be integrated as another acid: stronger, industrial, eats through more, deoxidizes blocks.
- Rotten Flesh spawns 3 to 5 blocks above and below bedrock where flesh biomes touch the world top and bottom.
- Some sections of the Heap get Rotten Flesh patches 1 to 4 deep on walls, ceiling and floor, placed over Entrails.
- After the Biomancy play review: review Biomancy bone blocks and spawning them in the biome.

## 6. Build steps handed over

The rows in section 3; order in [plan_flesh_2.md](plan_flesh_2.md).
