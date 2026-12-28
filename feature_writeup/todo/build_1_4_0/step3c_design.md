<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 3c: wood removals (B92), design and build brief

Prepared 2026-12-27 by reading code, dumps and logs. Nothing is built and nothing here was seen in game.
Ruling: B92 in [plan_1.4.0_build.md](../../plan_1.4.0_build.md). Rows: `wood-recipes #2`, `performance-and-server #53`.
Findings behind the ruling: [wood_types.md](../../investigations_1.4.0/wood_types.md). Cut list: [step3c_cuts.csv](step3c_cuts.csv).

**Runner, 2026-12-27: this overrides the text below.** The four driftwood Lightman's items stay (B78: "the entire set stays"), so the
cut list has 469 ids (407 blocks) and D1 covers only twisted and cherry. Lists that point at `everycomp:lc/*driftwood*` still get the
oak target (D4). D2 to D5 are taken as written. The test world of section 6 is built later with
the pack's own jars from before 3c, saved in `jar_archive/pre_3c/` (local only; a jar replaced under the same name is not archived by
`installToMods`), so 3c does not wait for it. Scripts of the same state: commit 0cdd02ed5.

"Default, unconfirmed" marks a choice nobody has ruled on. Java paths are under
`development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/` unless said otherwise.

## 1. Which ids go

473 ids: 411 blocks (12,742 block states) and 463 items. 62 ids are item only, 10 are block only.

| Group | Ids | Blocks | States |
|---|---|---|---|
| Create: Dreams & Desires (D&D) smoked, rubber, spirit: 13 own blocks each | 39 | 39 | 1,495 |
| Steam 'n' Rails tracks of those three, with incomplete tracks | 18 | 9 | 684 |
| Hanging sign, sign post, item shelf, bark of those three | 12 | 6 | 468 |
| Every Compat smoked (65 blocks, 5 item only) | 70 | 65 | 3,713 |
| Leftover Handcrafted boards: rubber, spirit, dreamwood, livingwood, rubberwood, bamboo, river | 7 | 0 | 0 |
| Every Compat Lightman's Currency of twisted, cherry, driftwood | 12 | 12 | 39 |
| River hanging sign, item shelf, sign post, bark | 4 | 2 | 156 |
| Creative Delight smoked fruit basket, spice rack, tool rack | 3 | 3 | 16 |
| Lightman's Currency BOP: 11 woods x 20 | 220 | 220 | 847 |
| Steam 'n' Rails BOP tracks: 11 woods x 3 gauges, with incomplete tracks | 66 | 33 | 2,508 |
| Dramatic Doors BOP: short and tall door x 11 woods | 22 | 22 | 2,816 |

**Already cut today** (`logs/latest.log`, 2026-12-27):
- 613 Every Compat ids (`creativecommon/block_cuts.csv`), which includes every rubber, spirit, rose, dreamwood,
  livingwood, bamboo, cactus, river and rubberwood Every Compat **block**.
- D&D rose wood whole, 28 ids (`creativecommon/mod_block_cuts.csv`).
- Smoked, rubber and spirit wood, all BOP variants and the seven boards are still registered.
- `removed_woods.js` only merges river, rubber and spirit into oak in recipes; the ids still exist.

**Stays:** treated wood (B92 pins it to the building update), the driftwood set (B78) except its four
Lightman's items, ancient, azalea, blossom, twisted and cherry sets (B93 needs them), `myrtrees:rubberwood_*`,
river's own Upgrade Aquatic blocks (still merged by script), and the 8 plain Biomes O' Plenty blocks.

Defaults, unconfirmed:
- D1. The 12 Every Compat Lightman's items of twisted, cherry and driftwood go. They are among the 16 without a recipe
  that wood_types.md choice 10 calls leftovers; the other 4 are smoked. B78's "driftwood set stays" could be read
  the other way.
- D2. River's sign post and bark go with its hanging sign and shelf. One Moonlight call removes all of them; B92 does not
  name these two.
- D3. Signs, shelves and barks of dreamwood, livingwood, bamboo and rubberwood stay. Only their boards go.

## 2. How the swap works, per group

Two parts do the general work and exist already:
- `swap/SwapRemapper`: every id in `replaces` becomes a permanent registry alias. Chunk palettes, item stacks, villager
  offers and `NbtUtils.readBlockState` then resolve to the new id.
- Block state properties carry over by name. Each part of a two-part block has its own palette entry, so doors, tall
  doors (three parts), beds and double chests carry over as they are.

State counts of old and new block are equal for all 411 blocks except two sliding doors (checked by script against
the block list of run r1222fx, 2026-12-23).

| Case | What happens with aliases alone | Loss-free way |
|---|---|---|
| Plain blocks, short and tall doors, planks, posts | carries over | nothing to add |
| Smoked and spirit sliding doors | `visible` is dropped; the block entity holds nothing | accept |
| Hanging signs, item shelves | same block entity type, text and item stay | nothing to add |
| Placed sign posts | the post stores the wood name; an unknown name reads as oak, text stays | nothing to add |
| Lightman's traders, shelves, card displays | same type; stock and money are in world data under the trader id | nothing to add |
| Another Furniture, Farmer's Delight cabinet, Creative Delight racks | same type, contents stay | nothing to add |
| **Every Compat Handcrafted, Storage Drawers, Quark chests** | **contents out of reach**, see 2.1 | block entity retype |
| **Track curves** | **wide and narrow curves become standard andesite**, see 2.2 | material map |
| **Lists that already point at a cut id** | **old ids go missing**, see 2.3 | re-point to oak |

### 2.1 Block entities with their own Every Compat type (27 smoked blocks)

Every Compat gives these blocks its own types, for example `everycomp:q_chest`. `BlockEntity.loadStatic` builds the type
named in the save and never checks it against the block. The new oak block would hold an `everycomp:q_chest`, the oak
chest would not find it, and the contents could not be opened. An alias cannot fix this: the types stay registered
because the kept woods use them.

Fix: a mixin at the head of `BlockEntity.loadStatic`. When the saved type is in the table, is **not** valid for the block
state, and its target type **is** valid, load a copy of the tag with the target `id`. A block of a kept wood has a valid
type and is never touched. The saved data has the same layout on both sides (the Every Compat classes extend or copy
the base classes).

| Saved type `everycomp:` | Target type | Holds |
|---|---|---|
| `q_chest`, `q_trapped_chest` | `quark:variant_chest`, `quark:variant_trapped_chest` | 27 slots |
| `sd_full_drawers_1/2/4`, `sd_half_drawers_1/2/4` | `storagedrawers:standard_drawers_1/2/4` | drawers, upgrades |
| `hc_cupboard_1` (cupboards and all drawers) | `handcrafted:storage` | 27 slots |
| `hc_counter_1`, `hc_shelf_1` | `handcrafted:counter`, `handcrafted:shelf` | one item |
| `hc_desk`, `hc_nightstand`, `hc_side_table`, `hc_table` | the same name under `handcrafted:` | one item or a sheet |
| `hc_chair`, `hc_couch`, `hc_dining_bench`, `hc_fancy_bed` | the same name under `handcrafted:` | cushion, sheet |
| `hc_bench` | `handcrafted:wooden_bench` (`handcrafted:bench` is the metal one) | cushion |

Put the table in the swap list format as a new section `"block_entities": {"<target>": ["<old>"]}` in
`swaps/block_cuts.json`, read by `swap/SwapLists`, so it is data like every other swap. This also repairs the 613 blocks cut
earlier once they point at oak.

Stacks that carry `BlockEntityTag` (picked-up drawers) need nothing: placing them loads the tag without looking at its `id`.

### 2.2 Track curves

Track blocks have the same 76 states and the shared type `create:track`. Curves are different: each stores its material as
text, in the track block entity and in the train network's world data. `TrackMaterial.deserialize` returns andesite
for an unknown name, so a wide or narrow curve would also lose its gauge.

Fix: a mixin at the head of `TrackMaterial.deserialize` that maps `create_dd:<wood>` and `biomesoplenty:<wood>`, each with an
optional `_wide` or `_narrow`, to `railways:oak` with the same suffix. Include rose: its earlier cut has this gap today.

### 2.3 Swap lists that point at ids now cut

An alias is skipped when its target is not registered, and lists are not followed in a chain. These need a new target:
- `swaps/block_cuts.json`: 84 old ids point at `everycomp:*/create_dd/smoked_*`, 30 at `everycomp:lc/*`.
- `swaps/compartments.json` of Creative Delight, lines 112 to 120: three `cookingforblockheads:smoked_*` ids point at
  `creativedelight:smoked_*`. Point them at `creativedelight:oak_*` and add the three `creativedelight:smoked_*` ids.

Default, unconfirmed (D4): all 656 ids in `block_cuts.json` move to the oak block, as the redesign in
[plan_dated_fixes.md](../../plan_dated_fixes.md) (DF42 to DF48) says, not only the 114 broken ones. A world that was already
converted keeps its cherry or azalea blocks; only worlds not opened since then see oak. I computed an oak target for all
656: each one is registered with the same state count as its present target.

## 3. How the ids stop existing

| Group | Mechanism | New code |
|---|---|---|
| Every Compat blocks and boards | add to `block_cuts.csv` (`EveryCompatCutMixin`; it also covers item-only entries) | none |
| D&D smoked, rubber, spirit | add to `mod_block_cuts.csv` (`DesiresWoodCutMixin`) | none |
| Their tracks | same list (`RailwaysDesiresTrackCutMixin`) | none |
| Their signs, shelves, bark | vanish with the wood type; list them so tags and recipes are cleaned | none |
| River leftovers | `WoodTypeRegistry.INSTANCE.addRemover(new ResourceLocation("upgrade_aquatic", "river"))` when Common is constructed | one call |
| Lightman's BOP | cancel `IntegrationUtil.SafeRunIfLoaded` for mod id `biomesoplenty` | mixin |
| Railways BOP tracks | same `@ModifyArg` filter on `BiomesOPlentyTrackCompat.register()` | mixin |
| Dramatic Doors BOP | cancel `forge.compat.registries.BiomesOPlentyCompat.registerCompat()` at its head | mixin |
| Creative Delight smoked racks | remove from `RackWoods.java` | edit |

Traps:
- Every Compat's own config does **not** stop registration; only recipes, tags and tabs read it. The redesign text (DF43)
  says otherwise and is wrong.
- Lightman's: canceling `BOPCustomWoodTypes.setupWoodTypes` is too late. Loading that class already adds the 11 woods.
- River: `BlockSetAPI.addBlockTypeRemover` throws once Moonlight's registry is frozen. Call the registry directly, during
  mod construction. River leaves then use the oak wood type; the leaf pile stays.
- `TagLoaderBlockCutsMixin` and `JsonReloadBlockCutsMixin` read only `mod_block_cuts.csv`. Every id outside Every Compat
  belongs there, including river's four, so its tags, recipes and loot tables are cleaned.

What still names a cut id:

| Kind | Found | Action |
|---|---|---|
| Recipes | own crafting, smoking, track and rack recipes; no unrelated recipe uses a cut id | cleaned by the mixin, scripts in section 5 |
| Tags | own mods' files, `kubejs/data/creativeatmosphere/tags/items/physics/family/*.json` | the mixin; physics entries are optional |
| Loot | only the blocks' own tables | the mixin |
| Structures, worldgen | none (all jars, nested jars and `kubejs/data` scanned) | none |
| Trades | the Lightman's **Banker** sells random items from four Lightman's tags at levels 2 to 4, BOP ones included | tag cleaning removes them; saved offers become oak |
| Dict keys | about 81 in `item_dict.js` | remove, section 5 |
| JEI | `kubejs/assets/creativecommon/jei_world/stripping/generated.json` rows | skips unknown ids; regenerate |

No guide or tooltip text names a cut id. wood_types.md says the BOP Lightman's items cannot be obtained; the Banker trade is the exception.

## 4. Rubber stays as an item

- Sap comes from any stripped wood (`#forge:stripped_logs`, `#forge:stripped_wood`), not from rubber wood.
- Sap -> `create_dd:raw_rubber` (mixing or hydraulic compacting) -> smoking -> `create_dd:rubber`.
- Keep `create_dd:rubber`, `raw_rubber`, `rubber_block`, `raw_rubber_block` and every `*padded*rubber*` block. The pack's
  insulated blocks, coils and temperature and conductive tags use them.
- List cut ids one by one. A pattern such as `create_dd:rubber*` would remove the rubber item.
- `myrtrees:rubberwood_*` is another wood and stays; only its board goes.

## 5. Build steps

Creative Common and Creative Delight must be installed **together**. The plan has 3c as Creative Common only, with
Creative Delight's jar in step 4. Default, unconfirmed (D5): build the small Creative Delight edit in 3c.

1. **Generator**, `tools/gen_block_cuts.py`.
   - Use step3c_cuts.csv as the source for the 473 ids: Every Compat ids to `block_cuts.csv`, others to `mod_block_cuts.csv`.
   - The three Creative Delight ids go in neither; their swap is in `compartments.json`.
   - Replace `NEAREST` and `FALLBACK` with oak targets. The `ref` notes in `block_state_cut_list.csv` are state-count
     references, not always twins. Wrong as targets: bookshelf and ladder (use `minecraft:`), trapped chest, dining
     bench, side table, `shelf_2x2`.
   - Let survivors be ids outside `everycomp:`.
   - Checks to add: target registered, target not itself cut in **any** jar's swap list, equal state count (two sliding doors
     excepted), no duplicate old id.
   - Emit the `block_entities` section.
2. **Creative Common Java.**
   - `swap/SwapLists.java`: read `block_entities`. New `BlockEntityRetypeMixin`.
   - `compat/BlockCuts.java`: helpers for BOP tracks, Lightman's BOP, Dramatic Doors BOP and the track material map. A
     BOP mixin acts only when its ids are listed, as the D&D one does.
   - New mixins: `RailwaysBopTrackCutMixin`, `LightmansBopCutMixin`, `DramaticDoorsBopCutMixin`, `TrackMaterialCutMixin`.
   - River remover call in the `CreativeCommon` constructor, guarded by Moonlight being loaded.
     The loading tips work has uncommitted edits in that file.
   - `perf/CommonMixinPlugin.java`: `NEEDS_MOD` rows for the mod-specific mixins and `MOD_RANGE` rows starting at
     `lightmanscurrency` 1.19.2-2.2.1.3g, `dramaticdoors` 1.19.2-3.2.7 and `create` 0.5.1.i.
   - Dramatic Doors is not in `development/creativeCommon/libs`: use a string target.
3. **`item_dict.js`** (Creative Common, `_lib/`). Remove the keys of cut ids: smoked set (2125 to 2137), Lightman's twisted
   and cherry (9090 to 9097), boards (9024, 9025, 9058, 14866, 14887, 14904), smoked racks (14066 to 14068), barks (14239
   to 14241, 14258), river sign, post and shelf (14867 to 14869), rubber and spirit sets (14874 to 14907), tracks (14908 to
   14919). Match by id, line numbers move. Then grep every removed key: a missing one is `undefined` in scripts.
4. **Scripts** in `kubejs/`.
   - `startup_scripts/removed/removed_woods.js` and `server_scripts/wood/removed_woods.js`: drop the rubber and spirit sets,
     `global.removedWoodTracks` with its loop, and river's board, bark, hanging sign, sign post and item shelf pairs.
   - `data/creativeengineering/kubejs/wood/smoked_wood.js`: drop the 13 smoking recipes and the 100 mB creosote recipes on
     smoked planks. Left in, the aliases would make them oak -> oak. **Keep** the 125 mB treated wood recipes.
   - `data/creativeengineering/kubejs/tags/wood_tags.js` line 16: `unsmoked_planks` excludes smoked planks. Point the
     treated wood recipes at the planks tag and drop the tag.
   - `data/creativecommon/kubejs/tags/smokable_tags.js` and the `i.t_smokable_*` keys: unused afterwards, remove.
   - `data/creativeengineering/kubejs/wood/driftwood.js` line 12: take `smoked` out of the wood pattern.
   - `data/creativedelight/kubejs/cookingforblockheads/kitchen.js` line 16: smoked slab.
   - `server_scripts/other/dead_recipe_files.js`: the 33 BOP track recipes no longer need disabling.
5. **Creative Delight.** `compat/cookingforblockheads/rack/RackWoods.java`, `compat/art/ArtRecipes.java` line 27, the
   smoked assets, lang lines and loot tables under `packs/cookingforblockheads`, `tools/gen_cfb_racks.py` line 52,
   `swaps/compartments.json` (2.3), and the barks of cut woods in `kubejs_startup/immersive_weathering/compost_values.js`.
6. **After the next dump:** regenerate physics families, `stack_sizes.json`, JEI stripping rows, and
   `tools/item_physics_overrides.csv` lines 396 and 397.
7. **Docs** by the runner: [perf.md](../../perf.md) 11.4 and [recipes_wood.md](../../recipes_wood.md) 2.6.

2.1, 2.2 and 2.3 must ship together with the cut: without 2.3 old blocks vanish, and a curve saved once after the cut
has lost its gauge for good.

## 6. Tests

Headless:
- `gen_block_cuts.py --check` with the new checks.
- Retype function: listed and invalid -> changed; valid type (kept wood) -> unchanged; unlisted -> unchanged; the input
  tag is never edited in place.
- Track map: each wood with no suffix, `_wide` and `_narrow`; unknown names pass through.
- No swap list of any jar has a cut id as its target; `node --check` on each edited script; no removed dict key is still used.

Game run (rows PF-42 to PF-45, PF-121 to PF-124, RW-28 need new numbers):
- Boot log: no "survivor is not registered", no failed recipe, tag or loot table, no new `[item_dict] Missing` id.
- Log lines to update: 613 -> 702 Every Compat ids, 28 -> 409 ids of other mods, "3 woods merged" -> 1.
- State total about 751,000 (763,791 less 12,742).
- A world **saved before the cut**, holding: filled smoked chest, double chest, trapped chest, cupboard, drawers (Handcrafted
  and Storage Drawers), shelf, desk; a bed and a couch with cushions; a stocked smoked and BOP trader; a hanging sign and
  sign post with text; a tall BOP door; wide and narrow curves of a smoked and a BOP track with a train on them.
  Compare contents, then save, reload and compare again.
- Banker trades at levels 2 to 4, JEI search for "smoked", treated wood from creosote, sap -> rubber.

The local `saves/` hold only one kind of cut block (smoked Another Furniture drawer, two chunks in `Workspace`), so the test
world must be built on the present jars **before** 3c is installed.

## 7. Unverified

- Every mixin target was read from decompiled jars, none was applied.
- `create_dd:sliding_door` may be left with no valid block once all D&D sliding wood doors are cut.
- River removal: other mods that ask Moonlight for the river wood type during load.
- Storage Drawers, Quark and Handcrafted data after the retype: layouts match in code only.

## 8. What players lose

- The look of smoked and spirit wood. Spirit wood did not burn; oak does.
- The cheaper creosote recipe (100 mB on smoked planks instead of 125 mB).
- The redesign accepted losing chest and drawer contents. With 2.1 that loss does not happen.
