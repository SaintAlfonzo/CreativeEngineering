<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Frames: premise check before the build (2026-12-28)

**For:** the agents that build [plan_creative_frames.md](../../plan_creative_frames.md) steps 3a to 5c. Where this file and the plan's build
section differ, this file is right (read from the jars and pack code on 2026-12-28; nothing was run in a game). Owner rulings are not changed here.
FB = FramedBlocks 6.8.6, CC = Copycats+ 2.2.2, DD = Dramatic Doors 3.2.7, BE = block entity.

## 1. Never lose or duplicate anything

| # | Risk | Do |
|---|---|---|
| L1 | FB deletes an inner block it does not accept at the next chunk load (`FramedBlockEntity:680`); copycats accept more | Test the material before stacking, rail slopes and copycat -> framed conversion; refused: do not stack, leave the block |
| L2 | Replacing a copycat block drops its stored item (`ICopycatBlock.onRemove`, `IMultiStateCopycatBlock`, Create `CopycatBlock`) | Read the data, clear the item, then set the block |
| L3 | 11 ids in the CSV column `replaces` are sibling blocks without an item: 3 wall torches, wall sign, 5 waterloggable plates, `framed_vertical_half_slope`, `copycat_glass_fluid_pipe` | Mark them "sibling, never convert" in the generated JSON |
| L4 | Each door half has its own BE and inner block; one converted half makes the other turn to air | Convert both or neither |
| L5 | Copycat refusal is stricter with a level (contraption disassembly, schematics) than at chunk load | The converter applies the strict test itself |
| L6 | Copycats have no `canSustainPlant`; slope collision is half height, so plants, torches and ladders on converted blocks can pop off | Plant support and CF31 (3f) go in before conversion is switched on; until then such blocks stay |
| L7 | FB Blueprint takes 64 when two parts hold the same block: `FramedBlueprintItem:281` has `Math.max`, must be `min` | Fix with the Blueprint work |
| L8 | Blueprint on copycats: only the first part of a material holds an item, removal drops all of them | Cost = number of stored items pasted; strip absent parts; paste only into a fresh position; set state (layers, bytes, boards, half layers) and take one item per piece |
| L9 | `onSneakWrenched` calls `onWrenched` for refunds | Never turn `onWrenched` into rotation; own listener instead |
| L10 | Create's default wrench rotation runs a neighbor update; copycat doors revert silently | Check `canSurvive`, compute the state, set it directly, then the BE's `transform` |
| L11 | `requiresCorrectToolForDrops` loses the door and its inner block when broken by hand | Do not set it on new blocks |
| L12 | Quark double doors plus an own double-door call toggles the partner twice | One mechanism only |
| L13 | Reinforcement drops from FB blocks as an item | The same on copycats, also on wrench pickup |

## 2. Conversion (3b)

`ChunkDataEvent.Load` is confirmed: main thread, sections built, block entities not yet made for full chunks, and the tag is the one read later. Edit
the entries of `block_entities` in place, write to the section directly, mark the chunk unsaved. Proto chunks wait until they load as full chunks.
Rewrite the BE `id` too. Every slot written needs `material`; leave unused slots out. A framed camo with state air counts as empty.

| Old | Target state | Data |
|---|---|---|
| cube | none (`alt` lost, known) | one |
| slab | axis y, type from `top` | multi, slot = type |
| panel | N z/bottom, S z/top, W x/bottom, E x/top | multi, slot = type |
| double slab | y/double | camo -> bottom, camo_two -> top |
| double panel | N z/double, E x/double | N: camo bottom, two top; E: camo top, two bottom |
| pillar, horizontal pane (axis y) | same axis | one |
| slab edge | same facing, half from `top` | one, `create:copycat` |
| corner pillar | same facing | one |
| slab corner | N northwest, E northeast, S southeast, W southwest, with `top_` / `bottom_` | multi, slot = property name |
| pane, wall, fence, stairs | same + lock | one |
| fence gate (`framed_gate`), wooden button, trapdoor | same | one |
| floor board, wall board | up/down from `top`; side = facing | multi, slot = side |
| vertical stairs, type `vertical` | same facing, side left, shape straight + lock | one |
| slope, bottom/top; horizontal | same facing, half; `copycat_vertical_slope`, same facing | one |
| door | same, ct true | one per half |
| ladder | opposite facing, rails and steps true | one |
| gate, iron gate (`framed_gate_door`, `framed_iron_gate_door`) | same 4 properties, waterlogged false | framed keys |
| copycat plates, stone button, iron trapdoor, iron door | same (light -> gold, heavy -> iron) | `Material` -> `camo`, id `framedblocks:framed_tile` |

"One" = `Material`, `Item`, `EnableCT`; "multi" = `material_data`. `waterlogged` carries over where the old block has it.

**Leave the old block when:** it is a sibling (L3); a vertical stairs corner (no copycat state has that shape); it holds a fluid; its inner block has no
item of its own; the target refuses the inner block; a copycat's stored item has NBT or `EnableCT` is false; a button or plate is pressed; the other door
half stays; a slope has `y_slope` true (set by hand with the wrench, no copycat property). **Stacks to leave:** `BlockEntityTag` going to slab, board or byte (slot unknown
until placed), and double slab or panel stacks where 1 -> 2 does not fit.

**Extra values:** no common copycat BE class exists (`copycats:copycat`, `copycats:multistate_copycat`, five kinetic, pipe and sliding ones, `create:copycat`,
`railways:copycat_headstock`), but all are `SmartBlockEntity`; Forge `getPersistentData()` should cover save, sync and schematics for all (check in a run). Light needs a
thread-safe read, as `CopycatMaterialStore`. Walk-through is off in FB's server config: carry the value, no tooltip.

## 3. Tools (3c)

- One `RightClickBlock` listener at HIGHEST for wrench, hammer and screwdriver, canceled when handled. Copycat texture rotation exists: `cycleMaterial`.
- Sneak pickup of framed blocks does not work today: add them to `#create:wrench_pickup`.
- Mixin 0.8.5 cannot inject into interface default methods: events or class mixins.
- Left-click modes. Hammer: collapsible deform, chest latch, plate water, item frame background, prism offset. Wrench: slope texture direction, one-way
  window side, collapsible split line. The IE hammer is in `#forge:tools/wrench`, so the split line test must exclude it.
- Key: FB bars already lock. Copycat fence, wall, pane, stairs: `updateShape`; vertical stairs has its own.

## 4. Stacking, outline, printing (3d, 3f)

- `getStatePair` works for all 38 without a level, after FB's common setup. 36 need new code. Ignore y_slope, glowing, solid and waterlogged in the key.
- Hook: `RightClickBlock`, both sides. Stack only when the click point, moved slightly out of the hit face, lies in the block's cell, outside the first piece and
  inside the second; else line extension or a neighbor. Sneaking places a neighbor. Check `mayBuild`, post `EntityPlaceEvent`.
- Slab first, then a slope slab, slope panel or flat corner has 4 rotations: use the look direction. 38 same-shape pairs exist with the pieces swapped: take the state whose
  first piece is the placed one. Pairs with a copycat piece: slab (6 stacked blocks), step (Divided Slab, Horizontal Divided Panel, Double Stairs), vertical step (Vertical
  Divided Panel, Vertical Double Stairs), slope or vertical slope (Double Slope).
- An empty framed block swallows a click with a copycat item (`setBlockCamo:219`): return FAIL there for copycat items.
- FB already previews its own items, so cancel its ghost while a placement helper or a stacking target is active. CC's slope helper drops HALF. Outline work: 28 copycat rows,
  the headstocks, 33 line rows.
- Slopes: change `getShape`, not only collision. Rail slopes: repeat `FramedSlopeBlock:111` for `copycat_slope`; two ghost behaviors and the crafting recipes name `framed_slope`.
- **Schematicannon:** the CSV's "works" is wrong for the 24 `creativeframes:` blocks and both tall doors (Create keeps data only for namespace `framedblocks`). They need
  `IPartialSafeNBT` and `ISpecialBlockEntityItemRequirement`. Framed doors lose the upper inner block (`shouldIgnoreBlockState`). For FB ids extend Create's
  `FramedBlocksInSchematics` keys: `overlay_color`; `offsets`, `face`; `item`, `rotation`; `flower`; `text0` to `text3`, `color`, `glowingText` (filter click events). Require item and plant.

## 5. New blocks (3e)

- FB door, trapdoor and gate classes cannot be extended (private constructors). Own `IBlockType`, vanilla door and trapdoor classes with `IFramedBlock`, own BE type. Register
  colors, ghost, blueprint, loot, tags and skip predicate by hand. Buttons extend `FramedStoneButtonBlock`. Short doors: own class (DD stays optional).
- Tall doors: `setPlacedBy` fills 2 of 3 parts; the ghost behavior is never registered (1 of 3 shown) and the renderer has two passes. Block colors are missing too.
- Horizontal Layer: `registerBlocks` must do nothing; `CopycatLayerBlock.canBeReplaced` needs to accept the new item. Broken layers drop Layer.
- **Behavior text corrections.** Netherite: a click with a key on an unlocked door assigns it, sneak-click with the matching key clears it, an unlocked one opens by hand. Lead:
  closing takes 3 clicks too. Tooth: redstone opens it as well; it closes after 1 second when open and unpowered. The 133-id Dramatic Doors row has the netherite text by mistake.

## 6. Recipes, look, text, JEI (4a to 4d)

- Saw: `findResultType` (also runs in `fromNetwork`), a total order in `sortRecipes` (the client sends the list index), and `FramingSawScreen:73` and `FramingSawRecipeCategory:107`,
  which show the Framed Cube as input. The Framed Block needs its own saw recipe (material 6144); old ids keep theirs with `"disabled": true`. No `global.NCH` saw helper exists: add one.
- `metal_building.js:77` takes `framed_cube` as input: change it. 47 copycats ids, the headstock, all `creativeframes:` ids, the Metal Fences gate and the tooth door and trapdoor have no dict key.
- The model override covers placed blocks; 92 CC block models, 15 headstock models and Create's panel and step name the texture directly, so icons get own models. No other mod in the pack uses `copycat_base`.
- Palettes: Supplementaries' folder is `textures/blocks`. Flat output names: a folder called `exposed`, `weathered` or `oxidized` fails `texture_rows`.
- Names through `ClientEvents.lang`. Tip CT-154 was never shipped, so it is new. Texts that go wrong: Compat `tips.json:93`, `tooltips.js:225-240`.
- JEI: a child node of `building_sets` with a generated list file beside `mod_homes.js`; `JeiOrderTest` must accept ids from the generated JSON until the next dump. Hide with an own
  `JEIEvents.hideItems` list, not `global.removedItems` (that adds a "removed item" tooltip). Headstock styles share one row.
- Creative Atmosphere's `surface_tags.js` and `item_physics_audit.py` need the new namespace.
- `survivor_id` is not unique (Layer) and holds text or two ids in two rows: the CSV reader must handle both.
