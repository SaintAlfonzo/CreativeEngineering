<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Dreamcatcher model and texture: investigation (B-3, `gameplay/misc #18`)

Pinned by the owner 2026-12-11; no pick yet. Preview: [dreamcatcher_candidates.png](dreamcatcher_candidates.png)
(the model panel is a flat front-view draw of the north faces, not an in-game render).

## Search (2026-12-10)

Every jar under the ATLauncher folder except `libraries/` (about 102,000 files, mostly duplicate copies across
instances and backups), entries matching `dreamcatcher` / `dream_catcher` under `models/`, `textures/`, `geo/`,
`blockstates/`. Three sources:

| Source | Content | License | Notes |
|---|---|---|---|
| Hexalia 1.2.6 (Fabric 1.20.1, Grapes Studios), `downloads/hexalia-1.2.6-1.20.1+fabric.jar` | `blockstates/dreamcatcher.json` (facing north/east/south/west, y rotations), `models/block/dreamcatcher.json` (Blockbench, 8 elements: frame left/right/top/bottom, center mesh, two bead strings, feathers; flat against the block's south face at z 15.5 to 16; `render_type: cutout`), `models/item/dreamcatcher.json`, `textures/block/dreamcatcher.png` (32x32), `textures/item/dreamcatcher.png` | MIT | The only real model. Vanilla model format, loads on Forge 1.19.2 unchanged. Copy needs credit and a sources.csv row. |
| Nomadic Tents 21.1.0 (skyjay1, Chanicle, KiriCattus), `downloads/nomadictents-21.1.0.jar` | `dreamcatcher_tepee_wall` block: a full-cube tepee wall texture with a painted dreamcatcher | GPL-3.0 | A wall pattern, not a model. |
| Dreamcatcher mod (dooli, MCreator), installed `mods/dreamcatcher mod.jar` | `textures/items/stickkk.png` item sprite, item model only | AFL-3.0 | Already in the pack; no block model, so nothing to place. |

## Options shown to the owner

1. Hexalia model, texture and item sprite as is.
2. Hexalia model and texture recolored with `textureswapper/palette_swap.py` to an owner-picked palette.
3. Hexalia block model and texture; the item keeps the installed mod's sprite.
