<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Train hulls and boilers

One family of round metal blocks (owner, 2027-01-01): Create Deco's train hulls, the pack's rose gold hull, and Design
n' Decor's boilers, normal and large. Steam 'n' Rails' and Dave's Building's boilers are not part of it and keep their own
recipes. Status and run state: rows `decor-and-framed-blocks #8` and `#9` in [todo/todo.csv](todo/todo.csv). Rulings U4 and
U5: [plan_1.4.0_run.md](plan_1.4.0_run.md). Test prefix `HUL-`.

## 1. Members

| Metal | Hull | Boiler | Large boiler |
|---|---|---|---|
| Andesite, brass, copper, zinc, gold, cast iron | `createdeco:<metal>_hull` | `design_decor:<metal>_boiler` | `design_decor:<metal>_boiler_large` |
| Industrial iron | `createdeco:iron_hull` | `design_decor:industrial_iron_boiler` | `design_decor:industrial_iron_boiler_large` |
| Aluminum, capitalism | none | `design_decor:<metal>_boiler` | `design_decor:<metal>_boiler_large` |
| Netherite | `createdeco:netherite_hull` | none | none |
| Rose gold | `creativeengineering:rose_gold_hull` | none | none |

## 2. Recipes

Script: [train_hulls.js](../kubejs/data/creativeengineering/kubejs/metal/train_hulls.js).

- 4 ingots in a ring make 2 hulls. This is the only crafting recipe of a metal that has a hull.
- The stonecutter turns a metal's hull, boiler and large boiler into each other, one for one (46 recipes).
- Design n' Decor's stonecutting from the metal block is removed for the 7 metals with a hull: block -> 4 boilers and
  block -> large boiler. Aluminum and capitalism have no hull and keep both.
- Rose gold ingots make the rose gold hull only, never the gold one
  ([rose_gold_interchange.js](../kubejs/data/creativeengineering/kubejs/metal/rose_gold_interchange.js)).
- An aged copper hull or boiler comes out of the stonecutter unaged.

## 3. Shape

The models are prisms wider than a block: an octagon 2 blocks wide (hull, boiler), a 16-sided one 4 blocks wide (large
boiler). Outline and collision follow them in steps and stay within 1 px of the model. Code:
[HullShapes.java](../development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/compat/HullShapes.java) and
four mixins of Creative Compat (`TrainHullShapeMixin`, `DecorBoilerShapeMixin`, `LargeBoilerStructureShapeMixin`,
`WideBlockEdgeCollisionMixin`).

- A large boiler is a middle block and 8 invisible structure blocks; each carries its part of the shape.
- The game asks only blocks that share a face with a moving player for their collision, except moving pistons. The
  sloped corners reach into the block diagonally next to a hull, so `WideBlockEdgeCollisionMixin` lets hulls and boilers
  through as well. It has `require = 0`: if it ever stops applying, only the corners lose their collision (HUL-01).
- Torches and ladders attach as to a full block. Mobs walk around.
- Placing a hull needs half a block free of players and mobs around it. Normal boilers no longer conduct redstone or
  suffocate.
- The part outside a hull's own block can be targeted only while the line of sight also crosses that block.

## 4. Tests

Offline: `bash tools/test_hull_shapes.sh` (shape against the model's corners). Batches:
[s_build.qb](../tools/scratch_query/batches/r0101/s_build.qb), [k_build.qb](../tools/scratch_query/batches/r0101/k_build.qb).

- [x] **HUL-01:** (server, PASS r0101 2027-01-01) no room inside the model beside and diagonally next to a hull, boiler and large boiler; room
  past the slope, the side and the end; a torch stays on a hull's side.
- [x] **HUL-02:** (server, PASS r0101 2027-01-01) 46 conversions one for one; the ring recipe is the only crafting recipe; no metal comes back.
- [ ] **CQ-HUL-01** (client, look) the outline follows the round model.
- [ ] **HUL-03:** (play) walk around and along a hull and a large boiler, and stand on top of each: no catching on the
  steps, no standing in the air.
