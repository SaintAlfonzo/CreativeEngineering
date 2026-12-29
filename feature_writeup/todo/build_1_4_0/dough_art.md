<!-- SPDX-License-Identifier: GPL-3.0-only -->
# 1.4.0 build step 7d: dough textures and blocks

Owner picks of 2026-12-28 (chat), ruling B150 of [plan_1.4.0_build.md](../../plan_1.4.0_build.md). Row `baking/baked-goods #27`.
Approved look: [full grid](../../renders/dough_review/full_grid.png), [isometric row](../../renders/dough_review/iso_row.png).

## Textures

The approved pixels are the files in [renders/dough_review](../../renders/dough_review) named below. Build them by copying
those files, or by rerunning the command; add one `sources.csv` row each. Tool: `textureswapper/palette_swap.py
<arguments> source palette output`. Shorthand: `W` = the wheat dough block
(`kubejs/assets/create_compressed/textures/block/dough_block.png` before this step), `D` = the wheat dough item
(`kubejs/assets/create/textures/item/dough.png`), `soft F` = `--drop-darkest 1 --drop-lightest 1 --preserve F X X out`.
The softened blocks take the current block as `X`: keep a copy of each under `textureswapper/baking/dough/src/` before
overwriting it, so the source row can name it.

| Texture | Approved file | Command |
|---|---|---|
| Wheat block | `level1_wheat.png` | soft 0.75, X = W |
| Oat block | `level2_oat.png` | soft 0.5, X = oat block |
| Sweet potato block | `level1_sweet.png` | soft 0.75 |
| Veggie (cucumber) block | `level1_veggie.png` | soft 0.75 |
| Cookie block | `level1_cookie.png` | soft 0.75 |
| Sourdough block | `level2_sourdough.png` | soft 0.5 |
| Potato item | `potato_x0_item.png` | no options; D, palette Moar Delight `moredelight:item/diced_potatoes` |
| Potato block (new) | `potato_x1_c3.png` | (a) `--drop-darkest 1` D + diced potatoes; (b) `--mode even` W + a; (c) `--val-shift 0.1 --preserve 0.3` source `level1_wheat.png`, palette b |
| Nut dough item | `pick_nut_item.png` | `--palette-exclude '#6d4a23,#566d3c,#6e8b4d,#8aae61,#b4e380,#897258,#b69672,#cbb193'` source Delightful `nut_dough`, palette Vintage Delight `peanut` |
| Nut block (new) | `nut_grid_C3.png` | (a) `--mode even --drop-darkest 2` W + nut item; (b) `--val-shift 0.1 --preserve 0.3` source `level1_wheat.png`, palette a |
| Ginger dough item | `ginger_A2_item.png` | `--drop-lightest 1` source cookie dough item, palette Create Confectionery's own `gingerdough` (from its jar) |
| Ginger block | `ginger_A2_block.png` | (a) `--mode even` W + ginger item; soft 0.75, X = a |
| Nether sourdough dough item | `nether_dough_item.png` | no options; source `textureswapper/baking/dough/src/sourdough.png`, palette Farmer's Respite `nether_wart_sourdough` |
| Nether sourdough block (new) | `nether_dough_50.png` | (a) `--mode even` W + nether item; soft 0.5, X = a |
| Nether Sourdough Loaf item (new) | `nether_wart_sourdough_src.png` | unchanged copy of Farmer's Respite `nether_wart_sourdough` |

Wheat, oat, sweet potato, veggie, cookie and sourdough items are unchanged.

## Game changes

- New blocks: potato, nut and nether sourdough dough blocks, like the six existing ones (9 dough <-> 1 block, shovel,
  storage block tags).
- New item: Nether Sourdough Loaf. The nether wart sourdough item stays as the dough.
- Ginger and cookie dough are for sweet baking only: keep them out of `#forge:dough` (no script adds them today).
- JEI order, dough items and dough blocks alike: wheat, oat, potato, sweet potato, nut, veggie, cookie, ginger,
  sourdough, nether sourdough.

## Agent defaults (stated to the owner before the approval)

- The nether dough bakes into the loaf in a furnace, smoker and campfire; the loaf slices like the other loaves. Recipes
  that used the nether wart sourdough as bread (slicing, food values, can) move to the loaf.
- No nether bread block. Potato and nut dough blocks smoke into the Bread Block (family rule, plan_food_farming.md 4.15
  R3); whether the nether dough block does too is not ruled: follow R3 and say so at hand-over.
