<!-- SPDX-License-Identifier: GPL-3.0-only -->
**The block mapping is superseded by [plan_creative_frames.md](../../plan_creative_frames.md) (CF1 to CF16, owner, 2026-12-27).** This file
keeps only the mechanics that hold whatever blocks survive. No mapping, recipe, yield or JEI order is given here.

# Step 6b: converting framed and copycat blocks, mechanics only (2026-12-27)

Read from the installed jars (`copycats-2.2.2+mc.1.19.2-forge`, `FramedBlocks-6.8.6`) by decompiling them, and from the pack's own code. Nothing was
built, changed or run in a game. **[read]** = seen in the code, **[unverified]** = proposal or from general knowledge, check first. The work stopped
before the saw, wrench, placement helpers and textures were looked at.

## 1. What each block entity stores [read]

| Block | Keys |
|---|---|
| FramedBlocks, one block inside | `camo` = `{type, state: {Name, Properties}}` or `{type, fluid: {...}}`, empty = `type` only; `glowing`, `intangible`, `reinforced`; `updated` = 2 |
| FramedBlocks, double block | the same plus `camo_two` |
| FramedBlocks, older saves | `camo_state` / `camo_stack` (and `_two`), updated by `FramedBlocksAPI.updateCamoNbt` on load; a converter that reads raw NBT must handle them |
| Copycats+, one slot (`CCCopycatBlockEntity`) | `Material` (block state), `Item` (stack), `EnableCT` |
| Copycats+, several slots (`MultiStateCopycatBlockEntity`) | `material_data`: per slot name `material`, `consumedItem`, `enableCT` |

- The inside block's tint is not stored in either mod; Copycats+ takes the color from the material.
- FramedBlocks keeps no item for the inside block: `BlockCamoContainer.toItemStack` makes one from the block. Copycats+ gives back the stored
  item, so a converter must write the item too, or the player loses it.
- FramedBlocks reads `reinforced` from the block entity; glow gives light 15, reinforcement obsidian blast resistance.

## 2. Traps when writing copycat data [read]

- **One slot, load check:** `ICopycatBlockEntity.read` empties the block when `Item` is missing or not accepted for `Material`. It runs on every
  non-client read. With no level yet the full-cube shape test is skipped; with a level (a structure being placed) it is not. The same block can
  therefore survive a chunk load and be emptied by a schematic.
- **Acceptance** (`ICopycatBlock.getAcceptedBlockState`): `create:copycat_allow` wins over everything; else refused are `create:copycat_deny`, any
  `EntityBlock`, any `StairBlock`, and shapes whose bounds are not a full cube. FramedBlocks accepts solid-rendering blocks and
  `#framedblocks:frameable`.
- **Several slots:** `read` makes no acceptance check. The camo must go into the slot of the part that exists: a slab of type `bottom` uses slot
  `bottom`, while the block's default slot is `top`. Written to the default slot it is invisible.
- **One camo over several parts:** put the item in one slot only and leave `consumedItem` empty in the rest, as `migrateData` does; else breaking
  the block gives extra items.
- **FramedBlocks has the same trap:** `FramedBlockEntity.load` drops a camo that is no longer valid and only logs a warning. A tag or config change
  before converting can lose blocks, so convert from the raw NBT, not from a loaded block entity.

## 3. How Copycats+ converts its own old blocks [read]

`foundation/copycat/MigrationManager`, off with `disableMigration` in `config/copycats-common.toml` (now `false`).

| Place | Mixin (`mixin/foundation/copycat/migration/`) | Hook |
|---|---|---|
| Placed blocks | `LevelChunkMixin` | `LevelChunk.setBlockEntity`, HEAD: replaces the block entity |
| Contraptions | `ContraptionMixin` | `Contraption.readStructureBlockInfo` and `legacyReadStructureBlockInfo`, RETURN |
| Schematics, structures | `StructureTemplateMixin` | `StructureTemplate.loadPalette`, wraps the creation of each `StructureBlockInfo` |

It changes only the block entity; the block stays the same. A change of block needs the state changed as well, so its chunk hook cannot be
copied as is. The contraption and structure hooks carry state and NBT together and can be.

## 4. Proposed conversion

- **Pure function** (old state, old NBT) -> (new state, new NBT) or "leave", without a level, shared by all places and testable headless.
- **Placed blocks [unverified]:** `ChunkDataEvent.Load`, which `swap/ItemMerges` already uses to read a chunk's stamp: change the state in the section and
  the entry in the `block_entities` list before the block entities are made, so no `onRemove` or neighbor update runs. Check in 1.19.2 that the
  event's tag is the one read later, that the chunk is writable then, and which thread it is on.
- **Lossless or not at all.** The safe default: when a block holds something the target cannot (a fluid, an inside block the target refuses,
  glowstone light, walk-through, reinforcement, water in a block that cannot hold it, a locked shape), leave the old block standing, count it in the log,
  and never drop anything silently. This needs the old blocks to stay registered. The map's alternative, converting and
  refunding the items, changes builds and has no ruling.
- **Pressed buttons and plates [unverified]:** a scheduled tick is saved under the block id. After a change of block it would not fire and the button
  could stay pressed. Convert these only at rest, else on a later load.
- **Code off:** old ids still registered -> the old blocks load unchanged and convert on a later load. Old ids gone -> `SwapRemapper` remaps the id
  only, so states and camos are lost. So never unregister a framed id and never list one under `replaces`.
- **Not converted back:** a world saved after conversion keeps the new blocks when the code is removed.

## 5. Stacks [read, except where marked]

- `development/creativeCommon/.../swap/ItemMerges` with a jar's `swaps/merges_*.json` (`requires`, `merges`) handles two items that both stay registered:
  players, ender chests, containers, container entities, opened menus, dropped items, nested stacks. Rules: [item_merges.md](../../item_merges.md) section 6.
- **It changes the id only.** NBT is kept as it is, so a stack with a `BlockEntityTag` keeps framed keys under a copycat id. `ItemMergeCore` needs a hook that runs the
  section 4 function on that tag.
- **It is 1 to 1.** An item worth several of the new one (a double slab; layer blocks, whose loot drops one item per layer) needs a count factor. A factor on
  nested stacks can overflow the slot; leave those until they are taken out [unverified proposal].
- **Not covered today:** item frames, armor stands, Curios, read-only handlers, unloaded chunks. An item frame needs a case in `ItemMerges.entity`.
- **[unverified]** AE2 cells (keys without a `Count`), Framed Blueprints that name a dropped block, blocks carried by other mods, the item inside a framed
  item frame. With the old items registered, the player inventory swap catches a stack once it is taken out.

## 6. Framing Saw and Schematicannon

- **Saw: not checked.** Whether the recipe type takes another mod's block as result, and what its additive and material values mean, is
  open. Check it before any recipe is written.
- **Schematicannon:** nothing beyond section 4 of [copycat_framed_map.md](../../investigations_1.4.0/copycat_framed_map.md) (`FramedBlocksInSchematics`, `ItemRequirement.defaultOf`).
  Added [read]: copycats ask for their stored item through `getRequiredItems`, and `writeSafe` strips that item's NBT; layer blocks ask for one item per
  layer (`ICopycatBlock.getRequiredItemsForLayer`).

## 7. Hitboxes

- **[read, not confirmed by a run]** In `CCShapes`, `SLOPE`, `VERTICAL_SLOPE` and `SLOPE_LAYER` use collision steps that reach half the drawn slope (a slope rises to 8 of 16), while the
  outline is full size. A converted slope would collide differently.
- **No state table exists.** The hitbox comparison was stopped before its first result. Both mods' block classes do load
  headless: `texturetools/core/framed_shapes.py` has the classpath and `texturetools/core/framed_dump/FramedDump.java` the FramedBlocks start-up. Add Create and its nested
  Registrate and Flywheel jars, call the copycat constructors directly, and replace `OutlinedVoxelShape`, which needs its accessor mixin.

## 8. Checks to write

- Headless: the section 4 function per surviving pair (camo, second camo, item, slot), every "leave" case, old NBT keys, `BlockEntityTag` stacks.
- Live only: a real chunk load, a moving contraption, a schematic print, light after conversion, the look beside unconverted blocks.
