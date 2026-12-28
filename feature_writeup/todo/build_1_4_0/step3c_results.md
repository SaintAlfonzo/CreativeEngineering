<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 3c: wood removals (B92), results

Built 2026-12-27 from [step3c_design.md](step3c_design.md). Nothing here was run in game. Build and check results are in the
hand-over report.

## Ids cut

| List | Before | Now | Added |
|---|---|---|---|
| `creativecommon/block_cuts.csv` (Every Compat) | 613 | 698 | 85: smoked 70, boards 7, Lightman's twisted and cherry 8 |
| `creativecommon/mod_block_cuts.csv` (other mods) | 28 | 409 | 381, table below |
| Creative Delight `RackWoods` (no longer registered) | - | - | 3 smoked racks, swap in `swaps/compartments.json` |

| Added to `mod_block_cuts.csv` | Ids |
|---|---|
| Create: Dreams & Desires smoked, rubber, spirit | 39 |
| Their Steam 'n' Rails tracks | 18 |
| Their hanging signs, sign posts, item shelves, bark | 12 |
| River hanging sign, sign post, item shelf, bark | 4 |
| Lightman's Currency Biomes O' Plenty | 220 |
| Steam 'n' Rails Biomes O' Plenty tracks | 66 |
| Dramatic Doors Biomes O' Plenty | 22 |

All 469 ids of the cut list are in a list; none was left registered.

Swaps in `swaps/block_cuts.json`: 656 -> 734, all to oak. The five rose Handcrafted items and the rose item shelf in
`swaps/mod_block_cuts.json` pointed at cherry and azalea; they are oak now too, like the rose blocks.

## Differences from the design

- **`handcrafted:storage` does not list drawers as valid blocks.** Handcrafted 2.0.6 registers the type with `CUPBOARDS`
  only, and its `DRAWERS` are a separate set. With the design's test ("target valid for the state") every Handcrafted drawer would
  have kept its old type and lost its contents. The retype also accepts a type the block itself makes
  (`EntityBlock.newBlockEntity`). A headless test covers it.
- The Dramatic Doors mixin cannot use a string target: the Mixin annotation processor fails the build without the class. The jar was
  copied from `mods/` into `development/creativeCommon/libs/` (git-ignored, as for the other jars). Another checkout needs that copy.
- The `states` column of `block_state_cut_list.csv` is out of date (Another Furniture blocks have twice as many states now), so the state
  check reads a block state range dump instead (`gen_block_cuts.py --check --blocks <dump>`).
- 104 swap targets, not 84 + 30, pointed at ids of the cut list (driftwood stays). All of them are oak now.

## Mixin targets, checked against the jars in `mods/`

`javap` on the class, then `tools/mixin_audit.py creativeCommon` ("ok" for all five).

| Mixin | Target | Gate |
|---|---|---|
| `BlockEntityRetypeMixin` | `BlockEntity.m_155241_(BlockPos, BlockState, CompoundTag)` (`loadStatic`), argument at head | none (vanilla) |
| `TrackMaterialCutMixin` | `TrackMaterial.deserialize(String)`, argument at head | `create` [0.5.1.i,0.5.2) |
| `RailwaysBopTrackCutMixin` | `BiomesOPlentyTrackCompat.register()`, the one call of `register(String[])` | `railways` (range as before) |
| `LightmansBopCutMixin` | `IntegrationUtil.SafeRunIfLoaded(String, Runnable, String)`, head | `lightmanscurrency` [1.19.2-2.2.1.3g,1.19.2-2.3) |
| `DramaticDoorsBopCutMixin` | `forge.compat.registries.BiomesOPlentyCompat.registerCompat()`, head | `dramaticdoors` [1.19.2-3.2.7,1.19.2-3.3) |

- Only `BOPCustomWoodTypes` uses `biomesoplenty` in Lightman's Currency, through one call in the mod's constructor.
- CodeChicken Multipart also mixes into `BlockEntity.loadStatic`; Steam 'n' Rails also mixes into `TrackMaterial.deserialize` (old names
  without a namespace). Neither touches the same argument.
- Every Compat does not step in for the cut blocks: its Lightman's and Dramatic Doors modules list `biomesoplenty` as already supported.
- Moonlight 2.3.7 runs `BlockSetAPI.addBlockTypeRemover` after it has searched for wood types, so the river remover goes to
  `WoodTypeRegistry.INSTANCE` directly, during mod construction.
- State counts: 405 blocks against the r1222fx dump (2026-12-23) and 931 against the r1211w2 dump from before the first cut, 0 differ.
  The sliding doors are left out (`visible` is dropped).
- Recipes: every jar recipe that names a cut id also makes one, so the recipe filter takes nothing else away.

## Scripts and dictionary

- 95 keys removed from `item_dict.js`: 81 of cut ids, 13 `t_smokable_*`, `t_unsmoked_planks`.
- `tags/smokable_tags.js` and `tags/wood_tags.js` had nothing left and are deleted. `wood/smoked_wood.js` holds only the treated wood
  recipes now and is `wood/treated_wood.js`.
- `jei/order.js`: rubber, smoked and spirit left the wood list.

## Still to do after the next dump (section 5 step 6)

1. Regenerate the physics families (`kubejs/generation_scripts/physics/item_physics_families.json` and
   `kubejs/data/creativeatmosphere/tags/items/physics/family/*.json`; every entry is optional, so nothing breaks before).
2. Regenerate `kubejs/generation_scripts/stacks/stack_sizes.json` and `kubejs/generation_scripts/wthit/silk_touch_blocks.json`.
3. Regenerate `kubejs/assets/creativecommon/jei_world/stripping/generated.json` (18 rows name cut ids).
4. Remove the rubber and spirit board lines from `tools/item_physics_overrides.csv` (396 and 397).

Scratch rows that name cut ids: `r1201d` CC12, CC13, GF31, LCA, RW; `r1211/blockcut.qb`; `r1222/c5_client.qb`;
`r1223/woods_gold_cave.qb`; `r1224/client/food_looks.qb`.

## In-game checks

Before world (jars from `jar_archive/pre_3c/`): place and fill each row, note the contents, save, install 3c, load, compare, save, reload,
compare again.

| Place before | Expected after |
|---|---|
| Smoked Quark chest, double chest, trapped chest, each with items | Quark oak chests, same slots; the double chest is still one 54-slot chest |
| Smoked Handcrafted cupboard and all four drawers, each with items | Handcrafted oak ones, same slots |
| Smoked Handcrafted counter, shelf, desk, nightstand, side table and table, each with an item or sheet | oak, item or sheet kept |
| Smoked Handcrafted chair, couch, bench, dining bench with cushions, bed with sheets | oak, cushions and sheets kept |
| Smoked Storage Drawers, full and half, 1, 2 and 4 slots, filled, one with an upgrade and a lock | Storage Drawers oak, counts, upgrade and lock kept |
| An azalea or ancient chest, cupboard and drawer with items (kept woods) | unchanged block, contents kept |
| Smoked cabinet, bookshelf trader, spice rack, tool rack and fruit basket with items | oak, contents kept |
| Lightman's shelf and card display in a Biomes O' Plenty wood and a smoked shelf, with stock, price and money | oak trader, stock, price and money kept |
| Hanging sign and sign post in smoked and river with text, item shelf with an item | oak, text and item kept |
| Tall and short Biomes O' Plenty doors, one open; a smoked sliding door | oak doors, same facing and state |
| Straight and curved standard, wide and narrow track in smoked and in fir, with a train on each | Steam 'n' Rails oak tracks, same gauge, train still on the track and drives |
| A stack of each kind in a chest and in the inventory, one picked-up filled drawer | oak items; the drawer keeps its contents when placed |

Boot log lines:

- `698 Every Compat blocks listed as cut`, `409 block and item ids of cut woods of other mods listed`, `1 woods merged into oak`.
- `Create: Dreams & Desires <wood> wood left out` for Rose, Smoked, Rubber and Spirit; `Lightman's Currency Biomes O' Plenty woods left out`;
  `Dramatic Doors Biomes O' Plenty doors left out`; `Upgrade Aquatic river left out of Moonlight's wood types`.
- On the old world, one line per type: `[swaps] saved block entity everycomp:q_chest on quark:oak_chest loads as quark:variant_chest`.
- None of: `survivor is not registered`, `Failed to locate serialized track material`, `[item_dict] Missing`, new recipe, tag or loot errors.

Other checks: `create_dd:rubber` still comes from sap, mixing and smoking; treated wood from any planks and 125 mB creosote (Spout and IE
Bottling Machine); washing still makes driftwood; Banker trades at levels 2 to 4 have no missing item; JEI search "smoked" shows food only;
stripping a river log gives no bark (it gave river bark before).

## Files changed (commit list)

- Creative Common, under `development/creativeCommon/src/main/`:
  - `java/com/SaintAlfonzo/creativecommon/`: `CreativeCommon.java`, `compat/BlockCuts.java`, `perf/CommonMixinPlugin.java`,
    `swap/SwapLists.java`; new `swap/BlockEntityRetype.java` and `mixin/` `BlockEntityRetypeMixin.java`, `TrackMaterialCutMixin.java`,
    `RailwaysBopTrackCutMixin.java`, `LightmansBopCutMixin.java`, `DramaticDoorsBopCutMixin.java`
  - `resources/`: `creativecommon.mixins.json`, `creativecommon/block_cuts.csv`, `creativecommon/mod_block_cuts.csv`,
    `data/creativecommon/swaps/block_cuts.json`, `data/creativecommon/swaps/mod_block_cuts.json`,
    `kubejs_startup/creativecommon/_lib/item_dict.js`
- Creative Delight, under `development/creativeDelight/src/main/`:
  - `java/com/SaintAlfonzo/creativedelight/compat/`: `art/ArtRecipes.java`, `cookingforblockheads/rack/RackWoods.java`
  - `resources/`: `data/creativedelight/swaps/compartments.json`, `kubejs_startup/immersive_weathering/compost_values.js`, and in
    `packs/cookingforblockheads/` the `en_us.json` and 12 deleted `smoked_*` files
- `kubejs/`:
  - changed: `data/creativedelight/kubejs/cookingforblockheads/kitchen.js`, `data/creativeengineering/kubejs/_engineering_core.js`,
    `data/creativeengineering/kubejs/wood/driftwood.js`, `server_scripts/other/dead_recipe_files.js`,
    `server_scripts/wood/removed_woods.js`, `startup_scripts/jei/order.js`, `startup_scripts/removed/removed_woods.js`
  - renamed: `data/creativeengineering/kubejs/wood/smoked_wood.js` -> `treated_wood.js`
  - deleted: `data/creativecommon/kubejs/tags/smokable_tags.js`, `data/creativeengineering/kubejs/tags/wood_tags.js`
- `tools/`: `gen_block_cuts.py`, `gen_cfb_racks.py`, `check_all.py`; new `test_block_cuts.sh` and `block_cuts_test/`
- `feature_writeup/todo/build_1_4_0/step3c_results.md`
