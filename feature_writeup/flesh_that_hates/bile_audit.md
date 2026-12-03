<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Bile and flesh lava audit (2026-12-02)

List: [bile_audit.csv](bile_audit.csv), 15,857 rows, one per id and kind. Ruling ids (FL..) and D8, D9 are in
[design_flesh_2.md](../design_flesh_2.md); this audit is its open item D7 (rows `mod-integration #77` to `#80`).
Rulings through FL43 are applied. Nothing is built.

## 1. How to read and edit

- `action` is the Bile action. Where lava differs it is said in `note` (the Rotten Flesh block: lava leaves it
  unchanged, so `unchanged_lava` has no row of its own). Flesh and blood rows apply to Bile and lava alike.
- `basis` is a ruling id, `<id> (... proposed)` where the ruling does not state that detail, or `proposed`.
  `undecided` rows are candidates; where a target is known, `result_id` already holds it.
- A container that holds items is never touched (FL26); the action is for the empty one.
- Edit by `family`; most families take one answer. Ids not listed are untouched.

Sources: block list `kubejs/exported/surface_audit.json` (2026-12-02), item list `physics/item_physics.json` and resolved
block and item tags (`exported/tags/`, 2026-12-01), the Creative Compat physics families, food dumps; names from
`display_names.json` (2026-10-20) and jar lang files. 545 rows have an empty name (built at runtime, mostly Lightman card
displays and some Creative Delight items). Matching is by tag, block class and id text, then spot-checked; expect stray
rows, most likely in `*_unmatched`, `*_other*` and the `wood_*` families.

Not existing yet, so not listed: the three Dead block sets (FL40; targets named in `note`, colors FL46; immune per FL20),
further Rotten Flesh shapes (FL2), Entrails wall (FL1), the flesh vertical slab (FL3). Bile is `biomancy:acid_fluid_block`
(FL4). Flesh That Hates registers no blocks in this pack.

## 2. Counts per action

| Action | Block | Item | Total |
|---|---|---|---|
| convert | 2,547 | 1,788 | 4,335 |
| dissolve_fast | 1,224 | 3,133 | 4,357 |
| dissolve_slow | 1,673 | 1,874 | 3,547 |
| break | 267 | 0 | 267 |
| to_dead_bush | 381 | 0 | 381 |
| destroy | 7 | 7 | 14 |
| immune | 820 | 1,365 | 2,185 |
| unchanged_lava | 0 | 0 | 0 |
| undecided | 278 | 493 | 771 |

## 3. Families (rows, block + item)

| Action | Families |
|---|---|
| convert | wood 2,697; wood_magic 308, wood_nether 296, wood_bamboo 140, wood_trader_block 72; cracking 196; mossy 185; coralstone 108; oxidation_copper 102; coral 60; coral_item 45; bucket 41; rusting_iron 36; soil 8, soil_grassy 8, soil_other 10; infested 6; erosion_upstream 6; flesh 6; flesh_solid 4; blood 1 |
| dissolve_fast | food 1,378; fabric 750; fresh_plant 514; display_delight 442; paper 285; confectionery 248, confectionery_build 47, culinary 73; produce_storage 166, produce_block 50; dried_plant 111; sack_bale 104; bed 76; bamboo_wicker 60; leather 32; drink 11; moss 5; food_meat 3; bone_marrow 2 |
| dissolve_slow | wood_trader_block 890; wood_no_target 883; wood_untyped 597; wood_themed_set 304; wood_framed 256; wood_nether 232; wood_item_no_target 147; wood_bamboo 86; wood_magic 48; fungi 46, fungi_block 9; organic_animal 42; wood_treated 3 (vanilla gear); rotten_flesh 2; wart items 2 |
| break | leaf_derived 107; crop 57; leaves 37; vine_hanging 34; water_plant 26; plant_special 4; wart 2 |
| to_dead_bush | plant 193; potted_plant 128 (potted Dead Bush); fungi_plant 37; wild_crop 17; plant_special 6 |
| destroy | flesh_plant 14 |
| immune | glass 470; food_canned 295; botania_functional_flower 236; securitycraft_reinforced 192; deadwood 190; food_bottled 184; culinary_in_container 164; bone_furniture 138, bone 71, tooth_horn_shell 25; food_golden 91; wood_treated 69; player_data 26; potion 9; packaging 9; display_delight 6 (plates, coasters); produce_storage 4; bucket 4; confectionery 2 |
| undecided | filled_cauldron 201; organic_other 89; bucket 79; flesh_item_biomancy 59, flesh_functional 27, flesh_build 26, flesh_item 6; fabric_family_unmatched 55; organic_other_item 52; clothing 44; mossy 35; wood_glass_window 27; paper 22; wood_treated 18; coral 9, coral_item 8; fabric 6; mob_head 5; wooden_bucket 3 |

## 4. Conflicts and proposed readings to confirm

| Rulings | Point | CSV holds |
|---|---|---|
| FL3, FL7 vs FL34 | Biomancy flesh slab, stairs, wall belong to the solid flesh family but are Biomancy blocks | convert (question 2) |
| FL39 vs FL24 | Botania wood "converts", but 48 rows have no twin | dissolve_slow |
| FL30 vs FL10 | Wooden windows are both glass and a wood shape (27); wooden doors and cabinets with panes follow wood | windows undecided |
| FL30 vs FL36 | Jam and jelly in jar form is immune; jello and other culinary blocks dissolve | as stated |
| FL35 vs FL24 | Culinary wooden buckets empty to a wooden bucket, which is itself wood | wooden bucket undecided |
| FL30 (reading) | Any bottled or jarred food or drink item counts (id, or glass bottle or mason jar remainder), `food_bottled` | immune |
| FL35 (proposed) | Potion buckets count as potions; golden food blocks and crates count as golden food | immune |
| FL31 (proposed) | Instant photo slides count as photographs; blank writable books do not | immune; fast |
| FL39 (proposed) | Immersive Engineering treated-wood machines and crate, Creative Delight treated racks | immune |
| FL25 (proposed) | Framed Blocks frames, mangrove roots, Vintage Delight magic vine wood, generic Quark and Hearth and Harvest crates | dissolve_slow |
| FL27 (targets proposed) | Rich soil, humus, mulch -> `dirt`; rich soul soil -> `soul_soil`; muddy mangrove roots -> `mud` | convert |
| FL32 (reading) | Cactus, sugar cane, bamboo, propagule, mushrooms: Dead Bush, break where it cannot stand; water plants and vines break | as stated |
| FL12 (proposed) | Dropped flesh plant items are destroyed like the blocks | destroy |
| FL12, FL40 | The full `biomancy:flesh` block is dropped by FL3 but still registered | block convert, item undecided |

## 5. Missing Deadwood targets

Wood with no twin dissolves slowly (FL24), so these rows are `dissolve_slow`, not blocked.

Shapes the Deadwood (driftwood) set has:

| Source | Shapes |
|---|---|
| Upgrade Aquatic | log, wood, stripped log, stripped wood, planks, vertical planks, boards, slab, vertical slab, stairs, fence, fence gate, door, trapdoor, button, pressure plate, sign, wall sign, post, stripped post, ladder, bookshelf, chest, trapped chest, beehive; boat, chest boat, furnace boat, large boat |
| Every Compat | af: bench, chair, drawer, planter box, shelf, shutter, table; ap: boards, board slab, board stairs, board wall, railing; bd: blinds, picture frame, trellis; c: window, window pane; db: beam, palisade, seat, support; hc: bench, chair, corner trim, couch, counter 1 to 3, cupboard 1 and 2, desk, dining bench, drawer 1 to 4, fancy bed, nightstand, pillar trim, shelf 1, side table, table; lc: auction stand, bookshelf trader, shelf, 2x2 shelf; q: bookshelf, chest, trapped chest, ladder, post, stripped post, hollow log, vertical planks; sd: full drawers 1/2/4, half drawers 1/2/4, trim; tw: table |
| Other | Abnormals Delight cabinet; Creative Delight fruit basket, spice rack, tool rack; Dramatic Doors short and tall door; Supplementaries hanging sign; Supplementaries Squared item shelf |

Shapes in other woods with no twin (`wood_no_target`, 448 blocks):

| Mod | Blocks | Missing shapes |
|---|---|---|
| Storage Delight | 161 | cabinets, half cabinets, drawers and bookshelves with stone countertops; plain drawer, single-door and glass cabinets, small drawers |
| Redeco | 147 | 21 shapes: bench, cabinet, chair, table set, counter, drawers, display case, lattice, pedestal, plank fence and gate, shelf, stool, sword mount, polished planks, slab, stairs |
| Vinery | 29 | wine racks (3 sizes), barrel, beam, cabinet, drawer, floorboard |
| Quark | 20 | Lootr chests and trapped chests |
| Architects Palette | 13 | board vertical slab, totems |
| Barbeque's Delight | 12 | basin, tray |
| Supplementaries, Suppsquared | 23 | some hanging sign and item shelf id forms |
| SecurityCraft | 12 | secret signs |
| Others | 31 | composter (Creative Delight), cutting board (Farmer's Delight), half cabinet (Hearth and Harvest), Twigs table, filled rubberwood log, Wise Oak |

Also without a twin: `wood_item_no_target` 147 items (tools, bows, arrows, bark, carts, sign posts, parts), `wood_nether`
232 rows, `wood_bamboo` 86, `wood_magic` 48 (so FL39 "converts" holds only where a twin exists), Lightman trade blocks 890.
Lootr, Villagers Sell Animals crates and metal-cased doors and ladders were left out.

## 6. Open questions

1. Filled cauldrons (201): (a) empty to a plain cauldron, add lifeforce (as FL35 buckets); (b) untouched (FL26); (c) dissolve whole.
2. Biomancy under Bile (FL34 pin; 112 rows): (a) stay pinned, slab, stairs, wall still convert (CSV); (b) pin those three too; (c) decide builds now, pin functional blocks.
3. Lava on Biomancy builds (FL12) now that FL40 has three sources: (a) all burn to Dead Flesh shapes; (b) shaped ones convert, others are destroyed; (c) wait with the FL34 pin.
4. D9, dropped BOP Flesh, Porous Flesh, Entrails items (6): (a) convert to the matching Dead item; (b) dissolve; (c) leave.
5. D9, FL23 unit: (a) seconds; (b) random ticks for blocks, seconds for items; (c) other numbers.
6. D8, buckets in lava (FL43): (a) every bucket item burns, except blood bucket -> empty bucket and Dead Flesh and lava bucket in water -> bucket and obsidian (CSV); (b) all culinary buckets empty instead of burning; (c) only mob and powder snow buckets burn.
7. Non-plain water buckets (colored, SecurityCraft, wooden): (a) become Bile bucket, wooden ones empty; (b) empty; (c) untouched.
8. Non-fish mob buckets (13: squid, jellyfish, nautilus, lobster, platypus, crab, slime and others): (a) mob dies, bucket empties; (b) untouched; (c) aquatic ones as fish, rest untouched.
9. Empty wooden buckets (2 ids): (a) immune; (b) dissolve slow, wooden culinary buckets then vanish.
10. Other organic blocks (89 rows: eggs, froglights, honey, slime, honeycomb, sponge, petal blocks, manure, ant hills, target): (a) dissolve slow; (b) immune; (c) eggs and sponges immune, rest slow.
11. Other organic items (52): (a) dissolve slow; (b) leave; (c) animal parts slow, equipment immune.
12. Mob heads and skulls (5): (a) all immune (FL29); (b) skeleton skull immune, flesh heads dissolve.
13. Wardrobe clothing (44) and unmatched fiber items (55): (a) dissolve fast as fabric; (b) worn gear immune, materials fast; (c) all immune.
14. Magic or part-metal fiber (6): (a) dissolve fast; (b) immune.
15. Gold tickets and paper cartridges (22): (a) immune; (b) dissolve fast; (c) tickets immune, cartridges fast.
16. Mossy stones with no clean twin (35: 34 Floralench, 1 Create Deco slab): (a) convert to the plain host shape; (b) leave; (c) break.
17. Prismarine corals with no dead form (17): (a) immune; (b) break or dissolve; (c) convert to a vanilla dead coral.
18. Engineer's Decor treated and old industrial wood (18): (a) immune like Immersive Engineering (FL39); (b) dissolve slow.
19. Wooden windows (27): (a) immune (FL30); (b) convert to Deadwood windows where a twin exists.
20. Vessel of dissolved food (bowl, tankard, shulker bowl, stick): (a) vanishes with the food; (b) drops, like plates (FL38).
