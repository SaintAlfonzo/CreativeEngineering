<!-- SPDX-License-Identifier: GPL-3.0-only -->
# 1.4.0 build step 7e: Courier Spawn Point and salt lick art

Owner picks of 2026-12-28 (chat), rulings B151 and B152 of [plan_1.4.0_build.md](../../plan_1.4.0_build.md).

## Courier Spawn Point (`mod-integration #8`)

Approved look: [option B](../../renders/art_preview/courier_small_package.png) (middle row). Replaces the temporary
cartography table look of `farmingforblockheads:courier_spawn` (Creative Delight), block and item.

- Model: Wares `delivery_table` elements without `Ink`, `Quill` and `Agreement`.
- Textures: front and side = `renders/courier_spawn/out/courier_spawn_spruce_{front,side}.png`
  (`build_courier_spawn.py`). Top, two commands on vanilla `cartography_table_top`:
  `palette_swap.py --keep-only '#856e36,#bca160,#f9e8bf,#fcfcf2,#be2633,#686868,#72796e,#9c9c9c,#abacab,#c5c5c5'
  --mode nearest top top cut`, then `combine_tex.py courier_spawn_spruce_top.png cut out`. The result is
  `renders/art_preview/courier_top2.png`. One `sources.csv` row per shipped texture.
- One Wares package on top at 80 % size: 6.4 x 4.8 x 8 px (x, y, z) before turning, standing on y = 16, center x 10.9,
  z 11.5, turned 67.5 degrees clockwise seen from above (a 90 degree turn of the element plus element rotation +22.5).
  Wares package textures referenced in place, its own UVs. It stays within the table and covers no chart or compass pixel.
- Recipe (B154), shaped `PPP` / `PTP` / `PCP`: P = `#minecraft:planks`, T = cartography table, C = chest.

## Salt lick (`largecontent/mod-additions #59`)

Approved look: [layers](../../renders/art_preview/salt_lick_layers.png). One plain full-width block that lowers a layer
at a time, no new model shape: 3 layers 16 px, 2 layers 11 px, 1 layer 6 px, then the empty tray.

| Layers | Texture |
|---|---|
| 3 | rock salt block, `kubejs/assets/salt/textures/block/raw_rock_salt_block.png` as is |
| 2 | `palette_swap.py --drop-darkest 3 --drop-lightest 4 --preserve 0.75 X X out`, X = that block |
| 1 | the same with `--preserve 0.5` |

**Tray (B153), all states:** the bottom 2 px, full width. Sides = rows 14 to 15 of `salt:block/salt_lamp_side` (the pack's
recolor), top and bottom = `salt:block/salt_lamp_bottom`, referenced in place. The salt sits on it from y = 2, so the total
heights stay 16, 11 and 6; empty is the 2 px tray alone. Approved (B155): [tray render](../../renders/art_preview/salt_lick_tray.png).

- Recipe: shaped `SS` / `SS` / `WW`, S = Rock Salt Block (`salt:raw_rock_salt_block`; agent reading of "salt blocks"),
  W = spruce slab, output one salt lick.
- Breaking the empty tray drops 2 spruce slabs.
- Behavior while it has salt (wear, salt drops) follows the row and ruling HH1 of 2026-12-05.
- **Rock Salt Blocks are no longer licks (B155):** only the crafted Salt Lick is. Remove the placed-versus-generated
  machinery of [salt.md](../../salt.md) section 8 (the `onPlace` swap to a twin block, `FeaturePlaceMixin` depth counting,
  `SaltEvents.afterPlace`, the "Animals lick this" line and the placement text on the JEI page), and retire its tests.
- Saves: `hearthandharvest:placed_rock_salt_block` and the worn and waxed stages exist in worlds. Swap them to the new
  Salt Lick ids (agent default, stated to the owner: placed licks become full Salt Licks); generated blocks were never
  swapped and stay plain Rock Salt Blocks.
