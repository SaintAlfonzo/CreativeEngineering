<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Flesh plan (2026-12-02, all flesh plans merged 2026-12-04)

**Type:** plan ([layout.md](todo/layout.md) type b). The one running record for everything flesh: Creative Flesh, Flesh
That Hates, Biomancy, the Visceral Heap (the Heap), Entrails, Bile and Dead Flesh. Row status and text stay in `todo.csv`.

Rows: `python3 tools/todo.py find --plan plan_flesh_2.md --open`. Open decisions:
[plan_flesh_2_decisions.md](plan_flesh_2_decisions.md).

How built features work: [creative_flesh.md](creative_flesh.md), [visceral_heap.md](visceral_heap.md). Approved tables:
[flesh_loot.csv](flesh_that_hates/flesh_loot.csv), [harvest_matrix.csv](flesh_that_hates/harvest_matrix.csv),
[decomposer_yields.csv](flesh_that_hates/decomposer_yields.csv), [bile_audit.csv](flesh_that_hates/bile_audit.csv).

Merged from, each kept as a record only: [plan_creative_flesh.md](old_plans_need_execute/plan_creative_flesh.md),
[plan_flesh_that_hates.md](old_plans_need_execute/plan_flesh_that_hates.md), [design_flesh_2.md](design_flesh_2.md).

**Ruling ids** are unchanged, so code comments and rows still match. `R` and `A`: plan_creative_flesh.md Part A. `FR` and
`FA`: plan_flesh_that_hates.md (its R1 is FR1 here). `FL`: design_flesh_2.md.

## 1. Order

Rows are `mod-integration` unless named. The order is an agent default (decision ORD).

| Step | Work | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|---|
| 1 | Mod, Flesh That Hates trim, items and merges, Harvesting, flesh mobs and loot, conversions, incubators | `#38` to `#41`, `#47` to `#49`, `#51` to `#56` | agent | 2026-11-29 | partly passed | none |
| 2 | Fix the run failures (section 2) | `#38`, `#40`, `#41`, `tooling/scratch-1115-follow-ups #16` | agent | no | FAIL (r1203, r1204) | none |
| 3 | Small leftovers: Cradle glands, tendon growth, Eyebulb animation | `#58`, `worldgen/biomes #14`, `worldgen/biomes #13` | agent | no | not run | EYE |
| 4 | Decomposer review | `#90` | agent, then owner | no | not run | none |
| 5 | Flesh block families | `#71`, `#72`, `#74`, `#70`, `#68` | agent | no | not run | H1, H2, H8 |
| 6 | Dead Flesh; lava and blood contact | `#75`, `mob-and-block-tweaks #3`, `#76` | agent | no | not run | D7.3 |
| 7 | Apply FL47 to FL50 to bile_audit.csv; Bile: fluid, buckets, conversions, dissolving, Deadwood, JEI | `#98`, `#77` to `#81` | agent | no | not run | step 6; H3, H7, D7 |
| 8 | Passable Entrails | `#65` to `#67` | agent | no | not run | step 5; H9 |
| 9 | Heap worldgen | `#99`, `#69`, `#73`, `#84` to `#87` | agent | no | not run | steps 5 to 7; H5, VEIN |
| 10 | Mobs: Bile spit, mosquitos, natural spawns | `#82`, `#83`, `#42` | agent drafts `#42`, owner edits | no | not run | step 7 |
| 11 | Biomancy fitting: blobs, tooltips, recipes, Organic Mash, membranes, Spine Ladder | `#88`, `#89`, `#92`, `#91`, `#93`, `#94` | agent | no | not run | H4, H6, H8, D10 |
| 12 | Biomancy play review, then containment and Heap features | `#30` | owner plays, then agent | no | not run | B-a to B-m |
| 13 | Play and tune | `#101` | owner | no | not run | steps 1 to 12 |
| 14 | Release | `#102` | agent | no | not run | step 13 |
| pinned | Second acid; bone blocks; flesh structures; engineering integration; blob drops; Sausage Casing | `#96`, `#97`, `#95`, `#50`, `#57`, `creative-delight-members #5` | owner unpins | no | not run | section 6 |
| pinned | Biomes O' Plenty extras (Creative Worldgen, not flesh) | `biomes #17`, `mob-and-block-tweaks #2`, `wild-flowers #1` | owner unpins | no | not run | section 6 |

Related rows in other plans: `corpses #7` (Ancient Remains), `tooling/scratch-1115-follow-ups #18` (Power Grid acid),
`worldgen/biomes #15` (bone recipes), `gameplay/blockrunner #8` (walk speeds), `largecontent/mod-additions #44` (Frozen Flesh).

## 2. Holes

Failures in what is built:

| Test | Row | Hole |
|---|---|---|
| SQ-FTH-33, -37 | `#38`, `#40` | A player killed by a flesh mob is credited to the void: wrong death message, no Flesh Humanoid. Suspected: the revive mod's bleed-out kill |
| SQ-FTH-36 | `#40` | A killed cow becomes a Pincher, not a Flesh Animal. `FleshConversions.targetOf` compares the cow's float width (0.89999998) with 0.9. The cow also left no items, cause unknown |
| SQ-FTH-42 | `#41` | One spawned mob keeps its incubator record after it unloads, so it is not refunded |
| SQ-FTH-64d | `#51` | Test fault, not a product bug: the Pincher's parts come from its own loot table, whose chances Harvesting multiplies (R37). Fix the test's expectation |
| SQ-VH-06c | `tooling/scratch-1115-follow-ups #16` | Flesh outside the Heap: 3168 blocks in the warped forest, 257 in the crimson forest |

Conflicts between rulings, or between a ruling and the mods. Each is a decision:

| Id | Row | Hole |
|---|---|---|
| H1 | `#71` | Biomancy makes its flesh block from 2 slices. If that becomes Biomes O' Plenty Flesh (FL3), cutting it returns 4: free slices |
| H2 | `#74` | Packed Flesh as storage returns 9 slices, but Biomancy makes it from 4 slices and a Tough Fiber: free slices |
| H3 | `#77` | Biomancy already has an item named Bile, so the renamed acid would share its name |
| H4 | `#88` | The Primordial Cradle makes the three blobs that FL18 removes |
| H5 | `#77`, `#78` | A Bile pool in the Heap turns the flesh around it to Dead Flesh (FL7) |
| H6 | `#92` | No Bio-Forge recipe takes raw meat; six crafting table recipes do |
| H7 | `#79` | FL8 and FL35 turn food into lifeforce, with no amount |
| H8 | `#71`, `#74`, `#88` | Recolors need a palette from the owner |
| H9 | `#66` | The Entrails overlay needs art from the owner |

## 3. Owner notes (verbatim, 2026-12-02)

FL1 makes the "flesh 2.0" part the specification for passable Entrails. Rulings in section 4 win over these notes.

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

| Note | Row |
|---|---|
| entrails: more veins; veins dont replace features; continue from floor/wall/ceiling; wider (3x) | `mod-integration #69` |
| flesh burn: all flesh/entrails burn to rotten flesh on lava contact, on worldgen as well | `mob-and-block-tweaks #3` |
| biomancy: decode all tooltips by default; remove "2" from mod display name; replace item tooltips and rendering w/ pack default | `mod-integration #89` |
| biomancy: drop flesh block; recolor flesh stairs, slabs, walls | `mod-integration #71` |
| remove "special" slab placement, vertical slab variant for each slab | `mod-integration #72` |
| generate flesh slabs and stairs in flesh heap biome (on curves) | `mod-integration #73` |
| packed flesh is 9 raw flesh slice storage; recolor packed slab/stair/wall/block | `mod-integration #74` |
| decomposer review | `mod-integration #90` |
| biotic matter, merge with organic matter/mash/waste | `mod-integration #91` |
| replace raw meat input in biomancy crafting station recipes w/ porus flesh | `mod-integration #92` |
| blob: keep flesh and hungry, recolor; remove legacy, both primordial | `mod-integration #88` |
| permeable membrane rendering like leaves, slowdown/climbing | `mod-integration #93` |
| blood/lava interaction, flesh block? | `mod-integration #76` |
| flesh ladder: rename to spine ladder, supports its own weight | `mod-integration #94` |
| flesh structures? tendon chain, spine ladder | `mod-integration #95` |
| bile: adapt acid to bile; acid places in nether; bile/lava, bile/blood interaction | `mod-integration #77` |
| flesh 2.0: entrails as passable block (speed, sink/rise, pathing) | `mod-integration #65` |
| flesh 2.0: inside rendering and scrolling overlay | `mod-integration #66` |
| flesh 2.0: falling through slows and reduces fall damage | `mod-integration #67` |
| flesh 2.0: bile fluid block in flesh heap, acid damage | `mod-integration #84` |
| flesh 2.0: some fth mobs spit bile | `mod-integration #82` |
| flesh 2.0: crimson mosquitos in flesh heap | `mod-integration #83` |
| flesh 2.0: huge bone pillars, more bone features | `mod-integration #85` |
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

Marked for later by the owner:

- Redstone acid should later be integrated as another acid: stronger, industrial, eats through more, deoxidizes blocks.
- Rotten Flesh spawns 3 to 5 blocks above and below bedrock where flesh biomes touch the world top and bottom.
- Some sections of the Heap get Rotten Flesh patches 1 to 4 deep on walls, ceiling and floor, placed over Entrails.
- After the Biomancy play review: review Biomancy bone blocks and spawning them in the biome.

## 4. Owner rulings

A ruling marked "Replaced" stays as the record; the one it names applies.

### 4.1 Flesh 2: Entrails, Dead Flesh, Bile, Biomancy (FL, 2026-12-02)

| # | Topic | Ruling |
|---|---|---|
| FL1 | Entrails | The existing Entrails block and every block of its family (block, slab, vertical slab, stairs, wall; the set mirrors the flesh blocks) are passable the same way (flesh 2.0 behavior). Slabs and stairs are used in worldgen as flesh should. Replaces the solid-block values of FR11 where they conflict |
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
| FL12 | Dead Flesh | **Replaced by FL40 (art and blocks).** New block and block set: the Rotten Flesh texture, palette-swapped brown or black. Every flesh type block (Entrails family and Biomancy flesh builds included) burns to it on lava. Rotten Flesh stays as it is in lava. Flesh plants are destroyed by lava and by Bile. Replaces "burn to rotten flesh" (`mob-and-block-tweaks #3`, flesh notes) |
| FL13 | Blood, lava, Bile | Blood touching flowing or source lava, or lava touching blood: the contacting blood source becomes Dead Flesh. Bile and blood touching: the blood becomes Dead Flesh |
| FL14 | JEI | Pages for every lava interaction and every Bile interaction and conversion |
| FL15 | Crimson Mosquitos | Spawn from the air on top of blood source blocks, stay near blood; when under half full and not in combat, land on a block next to blood, face it and fill until full. Without blood they perch on the sides of Porous Flesh (model rotates; existing or new). Blood pools become a flesh biome feature like Bile pools. Flesh mobs attack them and they flee |
| FL16 | Natural spawn pool (D10) | Agent drafts: single mobs, low rates (Flesh Humanoids, Flesh Animals, Pincher, Snatcher, Drifter); owner edits |
| FL17 | Bone pillars | Terrain only, plain bone blocks |
| FL18 | Biomancy blobs | Legacy Blob and both primordial blobs removed; Flesh Blob and Hungry Flesh Blob kept and recolored |
| FL19 | Dead Flesh palette | **Replaced by FL40.** Finalists 02 blackstone, 09 netherite block, 11 soul soil, 12 soul sand, 15 coarse dirt; the final pick follows a comparison beside the current flesh blocks |
| FL20 | Dead Flesh and Bile | Dead Flesh is immune to acid |
| FL21 | Item physics | Items skim, float or sink in acid exactly as in water |
| FL22 | Dropped wooden items | Convert, at the slow time (FL10) |
| FL23 | Dissolve times | **Replaced by FL49.** Fast 3, slow 10, configurable (read as seconds: agent default, unconfirmed) |
| FL24 | Wood without a Deadwood twin | Dissolves slowly |
| FL25 | Wood with no species | Dissolves slowly |
| FL26 | Containers | Bile does not touch a container holding items; empty ones convert or dissolve |
| FL27 | Proposed conversions (bile_audit.md section 4) | Accepted: coralstone and coral to dead, infested to clean, soils to dirt, brick cracking (upstream erosion pairs included), copper oxidation and iron rust |
| FL28 | Nether and bamboo wood | Crimson, Warped and bamboo wood sets convert; loose fungi dissolve slowly, loose bamboo fast |
| FL29 | Bone items | Bone, bone furniture, teeth, claws, horns and shells immune; marrow food and broth dissolve as food |
| FL30 | Glass and packaging | All glass is acid proof; cans, jars and bottles are immune in Bile |
| FL31 | Player data | Written, mapped, photographed or enchanted items are immune |
| FL32 | Other plants | Vines, water plants, cactus, cane, bamboo plant, chorus, mushroom and fungus plants become Dead Bush where one fits, else break |
| FL33 | Pots and flowers | Potted plants become a potted Dead Bush; Botania functional flowers immune |
| FL34 | Biomancy blocks in Bile | Pinned until more Biomancy play (lava burning of flesh builds, FL12, stands) |
| FL35 | Golden food, potions, buckets | Golden food and potions immune. Buckets follow the water item physics. A lava bucket in water or Bile becomes an empty bucket and obsidian; a water bucket in Bile becomes a Bile bucket; culinary buckets empty in Bile and add their value to lifeforce where they can |
| FL36 | Speeds | Culinary blocks and food fast; Rotten Flesh blocks slow |
| FL37 | Produce blocks and crates | Dissolve fast as food |
| FL38 | Display Delight plates and coasters | The food goes, the plate or coaster stays |
| FL39 | Treated wood | Immersive Engineering treated wood and SecurityCraft reinforced blocks immune; Botania wood converts |
| FL40 | Dead Flesh (replaces the FL12 source and FL19) | Three blocks, one each for Flesh, Porous Flesh and Entrails (none for Rotten Flesh), deepslate palette; block, slab, vertical slab, wall, stairs ([renders](flesh_that_hates/dead_flesh_renders.png)) |
| FL41 | Membranes | Slow and climbable; inside rendering as leaf layers are handled |
| FL42 | Spine Ladder | Holds when connected to support above or below |
| FL43 | Bucket additions | **Replaced by FL48 (buckets in lava).** Blood bucket in lava or Bile -> empty bucket and Dead Flesh; fish, axolotl and tadpole buckets in Bile -> mob dies, bucket empties; powder snow bucket in Bile or water -> empty bucket; buckets burn in lava, mob and powder snow buckets without their extra rules there (owner: "buckets burn in lava, exclude from mob and powdered snow rule") |
| FL44 | Biotic Matter merge | **Replaced by FL47.** Identify organic mash, plant matter and paste items of the engineering mods too and compare textures ([sheet](flesh_that_hates/organic_matter_compare.png)); survivor open |
| FL45 | Structures | Tendon chain and ladder structures pinned; make flesh conversions of existing Nether and Overworld structures |
| FL46 | Dead Flesh art | Recolored at runtime from the installed jars; our jar ships the palette mapping, no copied art |
| FL47 | Biotic Matter merge | Merge into Vintage Delight Organic Mash in the pack when Vintage Delight and the flesh mods are loaded; otherwise Biotic Matter stands (owner: "use and merge into vintage oranic mash in pack and when delight and flesh are loaded, otherwise just biotic matter") |
| FL48 | Buckets in lava (settles FL43) | All dropped buckets burn, mob and powder snow buckets included; the blood bucket still leaves Dead Flesh |
| FL49 | Dissolve time unit (settles FL23) | Seconds: fast 3, slow 10 |
| FL50 | Dropped flesh block items | In Bile or lava they become the matching Dead Flesh items, which are lava proof and float on lava |

### 4.2 Items, loot, Harvesting, Biomancy merges (R)

| # | Item | Ruling | Source |
|---|---|---|---|
| R1 | "examine the licenses to determine if both can be shipped under creative flesh" | FTH and Biomancy are required dependencies of CF: untouched jars from their official pages, neither nested | AskUserQuestion 2026-11-29 |
| R2 | Which item the mobs' "flesh" is | Flesh Slice | AskUserQuestion 2026-11-29 |
| R3 | Tendons; "no flesh block, porus flesh block, or entrails blocks" | Mobs drop BOP Flesh Tendons; they drop no Flesh, Porous Flesh or Entrails block | AskUserQuestion 2026-11-29 |
| R4 | Elastic Tendon swap | **Replaced by R59 (whip half).** With CF: the Tendon Whip takes Elastic Fibers, the Murmur drops Elastic Fibers in place of the tendon, Elastic Tendon is hidden. Without CF: unchanged | AskUserQuestion 2026-11-29 |
| R5 | "items should be flesh slice and cooked flesh slice. flesh slice should have values like rotten flesh, and cooked flesh slice should have the typical hunger boost but no saturation boost" | **Replaced by R58 (cooked values).** Names and values: creative_flesh.md 7 | AskUserQuestion 2026-11-29 |
| R6 | Slicing tools | Farmer's Delight cutting board with a knife, and the Create mechanical saw | AskUserQuestion 2026-11-29 |
| R7 | BOP extras in Creative Worldgen | **Replaced by R11 (pinned).** Webs in infested caves, large lily pads, lotus and swamp flowers | AskUserQuestion 2026-11-29 |
| R8 | Biomancy's engineering integration | Pinned for later | AskUserQuestion 2026-11-29 |
| R9 | Biomancy mob parts from FTH mobs | Each mob's loot table drops parts normally; Despoil adds extra rolls through Biomancy's entity tags | AskUserQuestion 2026-11-29 |
| R10 | What to build first | **Replaced by R57.** Nothing yet: plan and proposed loot table for the owner's review | AskUserQuestion 2026-11-29 |
| R11 | "pin the bop expansion as part of worldgen" | The BOP extras (section 6) are Creative Worldgen's and Pinned | chat 2026-11-29 |
| R12 | "add a full break down of biomancy behavior before further merging" | No Biomancy merge beyond the rulings here until the owner has read the breakdown | chat 2026-11-29 |
| R13 | How far the rename goes | Harvesting enchantment, Harvesting effect, Harvesting Sickle | AskUserQuestion 2026-11-29 |
| R14 | What makes parts drop | Enchantment, sickle and effect; no empty-hand roll | AskUserQuestion 2026-11-29 |
| R15 | Which items take it; semicommon | Uncommon weight; swords, axes, knives and Biomancy claws, as upstream; table, loot and books | AskUserQuestion 2026-11-29 |
| R16 | Vanilla mobs drop the common parts | Vanilla mobs that make sense drop fangs, claws, marrow, bone fragments and other common parts with Harvesting; the matrix decides which | chat 2026-11-29 |
| R17 | Roll model | Each part has its own chance per mob, raised by level and Looting, in tunable tables | AskUserQuestion 2026-11-29 |
| R18 | "flesh slice: b" | Flesh Slice: Flesh palette, even | AskUserQuestion 2026-11-29 |
| R19 | "living flesh: b, but keep the 2x2 pixel 'eye' from the original texture" | **Replaced by R56.** Living Flesh: Flesh palette, even, the four eye pixels unchanged | AskUserQuestion 2026-11-29 |
| R20 | "elastic fiber: d" | Elastic Fibers: Porous Flesh palette, even | AskUserQuestion 2026-11-29 |
| R21 | "drop flesh bits and merge all uses/sources into raw flesh slice" | Flesh Slice replaces Flesh Bits everywhere | AskUserQuestion 2026-11-29 |
| R22 | "meat gives 1, break down other decompose recipes and yields" | **Replaced by R53 (fish).** A raw meat decomposes to at most 1 Flesh Slice; the other yields are in decomposer_yields.csv | AskUserQuestion 2026-11-29 |
| R23 | "merge all sinew sources and uses into elastic fibers" | Elastic Fibers replace Sinew everywhere; Sinew is hidden and gets no recolor | chat 2026-11-29 |
| R24 | Elastic Fibers a mob drops in Sinew's place | 1 to 3 | AskUserQuestion 2026-11-29 |
| R25 | "mark heads for a future change to decomposition, but keep at flesh slices now" | **Replaced by R46.** Zombie, creeper, player and dragon heads keep their upstream Flesh Slice yields; their change is pinned as `mod-integration #55` | chat 2026-11-29 |
| R26 | "all biomancy behavior not already tweaked waits on analysis in game" | Behavior without a ruling here stays upstream until the owner has analyzed it in game with the flesh mods | chat 2026-11-29 |
| R27 | "the license published w/ the jar takes priority" | Flesh That Hates is used under the jar's Academic Free License 3.0; the Flesh Slice recolor ships | chat 2026-11-29 |
| R28 | "bile gland remains the same color" | The Bile Gland keeps its upstream art | chat 2026-11-29 |
| R29 | Loot, mobs 1 to 4 | Pincher approved; Drifter, Humanoid and Pillager lists replaced (flesh_loot.csv) | AskUserQuestion 2026-11-29 |
| R30 | "add slash damage to attacks" (Pillager) | Its melee hits count as the pack's `cutting` damage type; same damage | AskUserQuestion 2026-11-29 |
| R31 | "bone rolls always include the seperate marrow roll" | A bone roll is one bone item (weights Bone 30, Broken Bone 20, Bone Chunk 15, Bone Fragments 40 for 1 to 3) plus a separate 10 % Bone Marrow chance | AskUserQuestion 2026-11-29 |
| R32 | Loot, mobs 5 to 12 | As flesh_loot.csv; the Herpad keeps only Flesh Slice from its old list | AskUserQuestion 2026-11-29 |
| R33 | "4x all flesh slice drops for existing drops and going forward" | Flesh mob Flesh Slice drops are 4x; cutting and Decomposer yields keep their numbers | AskUserQuestion 2026-11-29 |
| R34 | "+2, harvesting enchant/effect acts as extra looting lvs on top of looting" | Per level, Flesh Slice +2 and other counts +1; Harvesting levels count as Looting levels on parts and flesh mobs only | AskUserQuestion 2026-11-29 |
| R35 | "add a 2.5% chance of living flesh from every flesh mob" | Every flesh mob without a Living Flesh entry gets 2.5 %; no extra Harvesting roll on flesh mobs; their parts drop without Harvesting | AskUserQuestion 2026-11-29 |
| R36 | Harvesting formula | Vanilla and modded mobs: chance = matrix value x Harvesting level; Harvesting plus Looting levels raise counts | AskUserQuestion 2026-11-29 |
| R37 | Flesh table percentages | Also multiplied by the Harvesting level | AskUserQuestion 2026-11-29 |
| R38 | Elastic Fibers and Bile Gland mobs | Fibers: spiders and phantoms 30 %, creepers and zombie types (zoglin included) 15 %, livestock 10 %. Bile Gland 15 %: zombie types and spiders | AskUserQuestion 2026-11-29 |
| R39 | Fang, claw, toxin, volatile, withered marrow | As proposed, plus spider 15 % toxin and magma cube volatile | AskUserQuestion 2026-11-29 |
| R40 | "1 bone roll, extra roll for 0-2 bones on livestock" | Vanilla bone mobs: 40 % x level bone item, 10 % x level marrow per roll; livestock also 0 to 2 Bones. Skeleton horse 4 rolls; skeleton, stray, wither skeleton 2 | AskUserQuestion 2026-11-29 |
| R41 | Alex's Mobs | Fang and claw additions without cachalot whale and bone serpent (fang) and mantis shrimp (claw); new toxin and volatile mobs; meat animals 20 % fibers; centipede head 40 % fibers, 20 % Bile, 40 % Toxin; skelewag and bone serpent 4 bone rolls | AskUserQuestion 2026-11-29 |
| R42 | "just on the passive alexs mobs that were listed to get an extra bone roll" | Bison, moose, gazelle, kangaroo, tusklin: one bone roll plus 0 to 2 extra rolls | AskUserQuestion 2026-11-29 |
| R43 | Slice sources | **Replaced by R53 (fish).** Raw meats give only 1 Flesh Slice; Living Flesh unchanged; glands give no slices; spider eyes and pufferfish give only Toxin Extract 1 to 3; Flesh Tendons only Elastic Fibers; Rabbit's Foot, Lost Tentacle and Raccoon Tail are not inputs | AskUserQuestion 2026-11-29 |
| R44 | Toxin inputs | Komodo Spit Toxin 2 to 4; Centipede Leg adds Toxin 1 to 2 | AskUserQuestion 2026-11-29 |
| R45 | Teeth and claws; Tendon Whip | Modded teeth and claws decompose into Sharp Fang or Sharp Claw by size; any claw works in the Tendon Whip | AskUserQuestion 2026-11-29 |
| R46 | Heads (replaces R25) | No slices: Bone Fragments and Exotic Dust; the wither skull gives Withering Ooze in place of dust | AskUserQuestion 2026-11-29 |
| R47 | Bones | Bones 3 to 6; fish bones, Broken Bone and Bone Chunk 2 to 4; no Bone Meal input | AskUserQuestion 2026-11-29 |
| R48 | Animal materials | No mineral from feathers; shulker shell no fibers, both dusts low; no string input; ink and blood sacs fibers and Bile; void worm eye and glow ink fibers and goo; slime Bile and little Regenerative Fluid; frogspawn Biotic Matter; ghast tear Volatile Fluid only | AskUserQuestion 2026-11-29 |
| R49 | Minerals and plants | No goo from redstone; no golden food or cooked food inputs (melon slice and kelp block included); blaze items add Volatile Fluid | AskUserQuestion 2026-11-29 |
| R50 | "halk wing and wing fragment decompose to tough fibers" | Both are inputs, with hides, furs, cockroach wings, dragon scales, straw, bark and hemp fiber | AskUserQuestion 2026-11-29 |
| R51 | Tough Fibers from mobs | With Harvesting, 1 to 3: heavy hides 30 %, leather stock 15 %, large Alex's Mobs 20 % | AskUserQuestion 2026-11-29 |
| R52 | New yield amounts | Approved as in decomposer_yields.csv | AskUserQuestion 2026-11-29 |
| R53 | "drop fish from counting as a flesh slice conversion" | Fish give no Flesh Slice (replaces the fish in A8 and R43): cod, salmon, tropical fish, raw catfish and blobfish give Bone Fragments 1 to 2 only; pufferfish unchanged | AskUserQuestion 2026-11-29 |
| R54 | "ensure withered bones give weathered ooze" | Withered Bone: Bone Fragments 3 to 6 and Withering Ooze 3 to 5 ("weathered" read as Withering Ooze); wither skull and Withered Bone Marrow already give it | AskUserQuestion 2026-11-29 |
| R55 | "drop frozen flesh from the pack" | Frozen Flesh is removed now: hidden, no tags, recipe removed (`largecontent/mod-additions #44`, test HTD-32) | AskUserQuestion 2026-11-29 |
| R56 | "ive updated the living flesh, apply this in the mod" | The owner's edited Living Flesh replaces the R19 file; copied into the Creative Flesh source folder only, no build setup yet | AskUserQuestion 2026-11-29 |
| R57 | Build run | Build D1 to D7 now; Flesh That Hates 1.0.1 and Biomancy 2.3.2.0 go into the pack's `mods/` (add-mod) in D1; one code agent per phase, scratch rows queued, no boots | AskUserQuestion 2026-11-29 |
| R58 | A1 to A5 | A1 to A4 confirmed. A5 replaced: Cooked Flesh Slice gives 4 hunger (saturation modifier 0.1, no effect); 1 slice cooks to 1 in furnace, smoker and campfire | AskUserQuestion 2026-11-29 |
| R59 | A6 (Murmur and whip) | The Murmur drops 3 to 6 Elastic Fibers before Looting (Looting +1). The Tendon Whip takes 2 BOP Flesh Tendons (not Elastic Fibers) and any claw (R45); replaces the whip half of R4 | AskUserQuestion 2026-11-29 |
| R60 | Whip art | The whip item's cream tendon loop is recolored with `palette_swap.py` on the BOP Flesh Tendons palette (owner's pick); handle and claw stay; the code-drawn tendon in flight stays upstream | AskUserQuestion 2026-11-29 |
| R61 | A9 to A12 | A9, A10, A11 confirmed. A12 stays for now (blobs give no parts); Biomancy blob drops are pinned for a later look together with Biomancy crafting | AskUserQuestion 2026-11-29 |
| R62 | A13 to A15 | A13 plus horse, donkey, mule and llama in the vanilla livestock with 0 to 2 extra Bones; A14, A15 confirmed | AskUserQuestion 2026-11-29 |
| R63 | Agent defaults of D1 to D7 (Cradle 6 to 18 slices, Warden Echo Shard 10 %, no level bonus on extra Bones, summons outside claims give nothing, egg Big Incubators keep their spot, Entrails and hazard numbers) | Approved. Small mains: 5 counted subs and stop spawning incubators at 5 (was 2 and 4); the sixth incubator is a Big Incubator by promotion, `promoteCost` 500 (D7 had 300); a small main's full tank is 700 | chat 2026-11-29 |
| R64 | Flesh items without Creative Flesh | Creative Worldgen hides the BOP Heap blocks and items (JEI, creative tabs) unless `creativeflesh` is loaded | chat 2026-11-29 |
| R65 | Cradle Flesh Slice (open since D5) | 6 to 18 stays | AskUserQuestion 2026-11-29 |
| R66 | "boost gland drops" | Cradle only, 2x: Bile Gland 100 % 0 to 4, Toxin Gland 40 % 1 (`flesh_loot.csv` changes with the build) | AskUserQuestion 2026-11-29 |
| R67 | Warden Echo Shard (A13 value) | 10 % per the Harvesting formula, as built | AskUserQuestion 2026-11-29 |
| R68 | Canned Flesh Slice | Not canned | AskUserQuestion 2026-11-29 |

### 4.3 Flesh mobs, conversions, incubators, Entrails (FR)

| # | Item | Ruling | Source |
|---|---|---|---|
| FR1 | "flesh mob conversion on death only happens if the death occured in the flesh heap" | Only a death whose killer is a flesh mob, inside the Heap; deaths while burning never convert. Other deaths in a claimed chunk give lifeforce | AskUserQuestion 2026-11-25 |
| FR2 | "flesh mobs will only drop bop flesh items" | **Replaced by R2, R3.** Pinned for a drop review; for now BOP Flesh and Porous Flesh blocks only. Replaced 2026-11-29: Flesh Slice, Flesh Tendons, Hair, Pus Bubble and Biomancy items, no blocks (R2, R3) | AskUserQuestion 2026-11-25 |
| FR3 | "large animals ... small animals turn into the pincher" | Hitbox width 0.9 or more = large (cow, pig, sheep, goat, horse, llama, hoglin); smaller = Pincher (chicken, rabbit, cat, fox, wolf, parrot, frog); two override tags | AskUserQuestion 2026-11-25 |
| FR4 | "the extra fire damage should be applied through this mob type" | Fire, burning and lava damage x3 for the flesh type (config) | AskUserQuestion 2026-11-25 |
| FR5 | "flesh mobs only spawn in the flesh heap" (natural vs incubator spawning) | Natural spawns only in chunks no incubator claims, at a low chance, from their own skewed solo-oriented pool (built later); in claimed chunks only incubators spawn | AskUserQuestion 2026-11-25 |
| FR6 | "large incubators, assuming they float" | Big Incubators float (no gravity), hover 1 to 3 blocks over the floor away from walls, legs dangle; up to 1 block nudge on chunk load and unload when the path is clear | AskUserQuestion 2026-11-25 |
| FR7 | "give recommendations for the small incubator" | Small: a red-dust pulse every ~2 s (heartbeat) and rare BOP dripping blood under it; large incubators get the same on top of their blood and chunk drips. Main marker: a slow ring of dark-red dust at mid height | AskUserQuestion 2026-11-25 |
| FR8 | FTH Flesh and Cooked Flesh (lose their only source under FR2) | **Replaced by R5.** Pinned with the drop review. Replaced 2026-11-29: Flesh Slice and Cooked Flesh Slice (R5) | AskUserQuestion 2026-11-25 |
| FR9 | Which victims count as humanoid (was FA1) | Player, villager, wandering trader, witch, pillager, plus zombies and their humanoid forms (zombie, husk, drowned, zombie villager) and piglins with theirs (piglin, piglin brute, zombified piglin). Zombified piglins are the Heap's main spawn (weight 100), so flesh-mob kills of them are expected to be the main flesh source | chat 2026-11-26 |
| FR10 | Standing conversion when the mob steps off flesh (was FA2) | Leaving flesh (or the Heap) cancels the conversion; standing on flesh again starts a new 10 s | chat 2026-11-26 |
| FR11 | "entrails should have the same block properties as porus flesh" | **Replaced by FL1 (where they conflict).** The whole Architects Palette Entrails set (block, slab, stairs, vertical slab) takes Porous Flesh's values; the drip stays, as BOP blood drips instead of water | AskUserQuestion 2026-11-26 |
| FR12 | "spawn as long thin veins accross the flesh landscape like calcite lines on mountains and in large globs replacing flesh where not exposed to the air" | Veins on every flesh surface: floors, ceilings and cave walls | AskUserQuestion 2026-11-26 |
| FR13 | "a source from porus flesh" | A cultivation mixing recipe that consumes Porous Flesh; its ingredient set must not overlap the Porous Flesh and Flesh Tendons recipes | AskUserQuestion 2026-11-26 |
| FR14 | "most likely a weaker blood mixing" | Heated mixing: Entrails -> 100 mB blood | AskUserQuestion 2026-11-26 |
| FR15 | "sausage casing cutting?" | A Sausage Casing cut from Entrails, required by sausage recipes; pinned as a Creative Delight TODO (which sausage families, the casing art) | AskUserQuestion 2026-11-26 |
| FR16 | "removing the elastic tendon from the murmur and moving it to flesh mob loot" | **Replaced by R4.** Murmur drops no Elastic Tendon; which flesh mobs drop it is decided with the loot (FR17). Replaced 2026-11-29: with Creative Flesh the Murmur drops Biomancy Elastic Fibers and the tendon is hidden (R4) | chat 2026-11-26 |
| FR17 | "determinging flesh mob loot, as a plan for phase 2 to be implemented at the same time" | The drop review (old P6, FR2, FR8) moves into P2 and is built with it; the table itself is still pinned | AskUserQuestion 2026-11-26 |

### 4.4 Agent defaults, with the owner's answer

A1 to A4, A9 to A11 and A13 to A15 were confirmed by R58 to R62.

| # | Default |
|---|---|
| A1 | Mod id `creativeflesh`, folder `development/creativeFlesh`, GPL-3.0-only; new data ids use `creativeflesh` |
| A2 | CF also requires BOP and Architects Palette (Heap, Entrails); Alex's Mobs and CE stay optional |
| A3 | BOP containment (registry and file allowlist) stays in Creative Worldgen; Heap entries, biome, surface rule and flesh recipes switch on only when `creativeflesh` loads. FTH and Biomancy mixins and data live in CF  |
| A4 | Raw Flesh Slice keeps rotten flesh's Hunger effect (80 %, 30 s); the cooked slice has no effect |
| A5 | **Replaced by R58.** Cooked Flesh Slice is 8 hunger (as Steak); 1 slice cooks to 1 in furnace, smoker and campfire |
| A6 | **Replaced by R59.** The Murmur's Elastic Fibers keep the tendon's count (0 to 2, Looting +1); the whip keeps 2 |
| A7 | Withdrawn 2026-11-29 (R26): trades and cat gifts stay upstream until the in-game analysis; they hand out the merged items |
| A8 | (list confirmed by R43) "Raw meat" for R22: beef, porkchop, chicken, mutton, rabbit, rotten flesh, and Alex's Mobs kangaroo meat, moose ribs, maggot (stays 0 to 1); fish left the list (R53) |
| A9 | Flesh Slice takes Flesh Bits' Primordial Cradle tribute values and does not join `#biomancy:raw_meats`; Elastic Fibers keep their own tribute values (Sinew's are dropped) |
| A10 | The Sinew decomposer recipe is removed, with its 1 to 2 slices |
| A11 | Replaced 2026-11-29 by R34, R36, R37. Remaining default: with no Harvesting a flesh table's percentages apply once; capped at 100 % |
| A12 | Replaced 2026-11-29 by R38 to R42: only the mobs in harvest_matrix.csv give parts (Biomancy blobs and the other Alex's Mobs give no fibers or bile) |
| A13 | The Warden keeps Bone Marrow 20 % and its Echo Shard; vanilla livestock extra Bones: cow, mooshroom, pig, sheep, goat, hoglin |
| A14 | Heads and skulls lose their other outputs (Skeleton Skull, fibers); the dragon head gives 50 Bone Fragments and 50 Exotic Dust |
| A15 | Void worm eye goo 3 to 5; slime block Bile 9 to 18 and Regenerative Fluid 0 to 9; hemolymph sac unchanged; new inputs take nutrient cost and time from the closest upstream recipe |
| FA6 | Entrails cultivation recipe (confirmed 2026-11-29 (AskUserQuestion)): Porous Flesh + Flesh Tendons + 250 mB blood -> 2 Entrails, unheated |
| FA7 | Entrails veins and globs: density and size (confirmed 2026-11-29 (AskUserQuestion), tuned in the eval): Values in creative_flesh.md 10; tuned in the eval like FA4 |
| FA3 | Lifeforce from flesh mob deaths (confirmed 2026-11-26 (chat)): A killed flesh mob gives 50 % of its spawn cost to the claimer of the chunk; a despawn returns 100 % to its own incubator |
| FA4 | Every incubator, conversion and fire number (owner evaluates (chat 2026-11-26)): Config values; first guesses to tune in the eval instance |
| FA5 | How FTH content is removed (confirmed 2026-11-26 (chat)): Registry allowlist (the `HeapDeferredRegisterMixin` pattern): left-out ids are never registered, so they cannot appear in saves, JEI or commands. Each upstream procedure that names a left-out id is canceled first |

## 5. Constraints

- Biomancy, Flesh That Hates, Biomes O' Plenty and Architects Palette jars stay untouched and are not nested (R1).
- Flesh That Hates: used under the jar's Academic Free License 3.0 (R27). Its art recolors keep notices, say they were
  modified and point to the source.
- Biomancy: code MIT, art CC BY-NC 4.0. Recolors carry the same license and credit. Earnings from a project page could
  count as commercial use.
- Architects Palette is All Rights Reserved: no copied art. Dead Entrails is recolored at runtime (FL46).
- Project pages credit Flesh That Hates, Biomancy and the SCP Wiki (CC BY-SA 3.0).
- Biomancy play review: instance `CEPortTesting` has both mods unedited. It lacks `nerb`, Alex's Mobs and Architects
  Palette. Setup: plan_creative_flesh.md, heading F10.

## 6. Pinned work: what is known

| Row | Known | Open |
|---|---|---|
| `biomes #17`, `mob-and-block-tweaks #2` | The jar has `webbing`, `spider_egg`, `stringy_cobweb`, `hanging_cobweb`, `hanging_cobweb_strand`; webs spawn in infested caves (owner, 2026-11-23) | Which of the five, densities, what Spider Egg does when broken |
| `wild-flowers #1` | The jar has no large lily pad and no lotus. It has `wilted_lily`, `pink_hibiscus`, `pink_daffodil`, `orange_cosmos` | Another source for lily pad and lotus, or drop them; which flowers, biomes, rates |
| `creative-delight-members #5` | Cut from Entrails, required by sausage recipes (FR15) | Which sausage families, the casing art |
| `#95` | Tendon Chain and Spine Ladder structures (FL45) | Design |
| `#96` | Until Bile is built | Design |
| `#97` | Until the Biomancy play review | Which bone blocks |
| `#50`, `#57` | R8, R61 | Design, with Biomancy crafting |

## 7. Flesh colony awareness design (2026-12-16)

Row: `mod-integration #200`. Waits for the owner's approval; no code before it. Rulings R13 and R43 of
[plan_scratchpad_1214.md](plan_scratchpad_1214.md). Read in the Creative Flesh source; nothing was run.

**Goal.** A player who damages a colony is noticed. The colony remembers where, sends its mobs there and spawns there.

**What exists.** A main incubator claims chunks around it (small 3 x 3, big 5 x 5), holds the lifeforce tank and pays for
spawns ([creative_flesh.md](creative_flesh.md) section 12). Its position stays known while its chunk is unloaded. Every
200 ticks each loaded incubator tries one spawn on a random flesh face within 16 blocks and inside the claim, if a player
is within 64 blocks. Nothing reacts to broken flesh.

| Part | How it works |
|---|---|
| Who notices | The main claiming the chunk. Outside every claim, the nearest main in range. With a big main in range the small ones do not react; when it dies, the last small main does (R13) |
| Range | 70 blocks from a small main, 210 from a big one (R43). The claims are far smaller (about 24 and 40 blocks), so a spot can lie outside the claim |
| Trigger | 10 different flesh blocks broken or stepped on by one player, or 1 attack on a flesh mob (R43). Counts `#creativeflesh:conversion_ground`. Creative and spectator players do not count |
| Spot | The 32 x 32 x 32 cube of the last trigger. A new message and update only from a different cube (owner notes); more damage in the same cube only renews it |
| Forgetting | 3 days after the last trigger (R43) |
| Mobs | Loaded flesh mobs in range without a target walk to the spot, look around, then return to normal. Floating Big Incubators and avoiding fire, lava and danger are unaffected |
| Spawns | Of the valid flesh faces in the claim, the one nearest the spot. While the spot is fresh and a player is near, spawn tries come twice as often, until the spending limit (D81). The mob cap does not change |
| Saving | With the incubator data: spot, time, player counters. Config section `[awareness]`; `/cflesh incubators` also prints the spot |

Flesh with no incubator in range, such as most natural flesh of the Heap, does nothing. `mod-integration #200` comes after
step 2, because the unload fault of `#41` also affects which mobs belong to a colony.

**Owner questions** (full options: [plan_scratchpad_1214_decisions.md](plan_scratchpad_1214_decisions.md)):

| # | Question | Recommended |
|---|---|---|
| D80 | Do living mobs walk to the spot, or do only new spawns favor it? | Both |
| D81 | How much lifeforce may go into extra spawns near a spot? | At most half the tank |
| D82 | Hotbar wording? | "The flesh has noticed you." |

## 8. Running changes

- 2026-12-16: section 7 written for `mod-integration #200`; nothing built.
- 2026-12-05: scratchpad intake: rows `mod-integration #118` to `#120` (bone structures, fleshy villager houses, flesh pillager conversion), unordered.
- 2026-12-04: all flesh plans merged here. Their rows now name this plan. Holes H1 to H9 found by checking the rulings
  against each other and the Biomancy jar. Nothing built.
- 2026-12-03: r1203 and r1204 ran the FTH tests ([2026-12-03](testing/scratch_run_2026-12-03.md),
  [2026-12-03b](testing/scratch_run_2026-12-03b.md)); failures in section 2.
- 2026-12-02: flesh notes taken in, FL1 to FL50 ruled, Bile audit written (rulings to FL46 applied, FL47 to FL50 not yet).
- 2026-11-30: R63 and R64 built.
- 2026-11-29: R1 to R68 ruled; step 1 built (Creative Flesh 1.0.0).
- 2026-11-25 to 2026-11-26: Flesh That Hates notes taken in, FR1 to FR17 ruled.
