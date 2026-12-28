<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Copycat and framed blocks: shape mapping for the merge (2026-12-27)

**Type:** investigation report for rulings B102 and B110 of [plan_1.4.0_build.md](../plan_1.4.0_build.md). Read from the installed
jars and the dump; nothing was built, run or changed. One row per block: [copycat_framed_map.csv](copycat_framed_map.csv).

Reading of B110 used here: copycat blocks stay as the working blocks and get the framed look, names and recipes. A FramedBlocks
block whose shape exists as a copycat is dropped. The FramedBlocks blocks that remain get the Schematicannon, wrench and extend
behavior.

## 1. Result

| Group | Blocks |
|---|---|
| Framed blocks a copycat takes over | 38 |
| Framed blocks that stay, no copycat of that shape | 98 |
| Framed blocks that stay, shape only possible by building it from copycat bytes | 6 (half, divided and double stairs) |
| Framed blocks that stay, half a twin | 1 (slope slab: its raised position has no copycat) |
| Copycat blocks without a framed twin, only renamed and recolored | 17 |

- Not counted: the FramedBlocks tools and the framing saw, which stay, and four internal copycat blocks.
- Copycat Box and Copycat Catwalk are items that place boards, and the Steam 'n' Rails headstocks are one block with styles.
- **Create: Framed is not part of this.** It adds only stained and tiled glass, no block that takes another block inside.
- **Schematics mostly work already.** Create 0.5.1.i saves and pays for the block inside a FramedBlocks block (section 4). The pack
  tooltip that says it does not is wrong by the code; not yet seen in game (CT-154).
- **Both families already look the same in the pack.** The enabled resource pack "Copycat Framed Block" recolors FramedBlocks to the
  copycat colors, with exactly the same six colors (section 6).

## 2. What is taken over

Full slab, panel, step, corner post, byte, stairs, vertical stairs, slope, pillar, boards, panes, ladder, fence, gate, wall, doors,
trapdoors, buttons and pressure plates; also the double and divided slabs and panels. State maps are in the CSV.

- The four waterloggable pressure plates become copycat plates, which cannot hold water.
- For slopes and vertical stairs the two mods count facings differently. The builder should derive the table by comparing the
  hitboxes of every state in a headless check, not by hand.

## 3. Converting placed blocks

| Mod | Block entity data |
|---|---|
| FramedBlocks | `camo` and, on double blocks, `camo_two` (each `state` or `fluid`); `glowing`, `intangible`, `reinforced`; `updated` |
| Create copycats (`copycat_step`, `copycat_panel`) | `Material` (block state), `Item` (the block put in) |
| Copycats+, one slot | the same plus `EnableCT` |
| Copycats+, several slots | `material_data`, per slot `material`, `consumedItem`, `enableCT` |

- **An id swap is not enough:** it would leave every converted block empty.
- **Trap:** on load a copycat checks `Item` against `Material` and empties itself if the item is missing or not accepted. Both must
  be written.
- **Accepted blocks differ.** Copycats refuse blocks with a block entity, stairs, and blocks that are not a full cube, unless
  tagged `create:copycat_allow`. FramedBlocks also takes everything in `#framedblocks:frameable`, honey blocks among them. That tag
  should join `create:copycat_allow` before converting.
- **Lost on conversion:** fluids inside a frame, added glowstone light, walk-through (phantom membrane), reinforcement, locked shapes and
  the alternate frame skin. A block that glows by itself still glows inside a copycat. The items used for these can be dropped as
  a refund.
- **Way to do it:** Copycats+ converts its own old blocks when a chunk loads (`MigrationManager.migrateBlockEntity`) and inside moving
  contraptions (`migrateStructure`). The same two places work here. The 38 framed blocks stay registered but hidden and
  without recipe, so old chunks and saved schematics keep loading.
- Stacks in inventories go through the existing merge lists.
- No structure in the jars or in `kubejs/data` uses a FramedBlocks block.

## 4. Schematicannon

Create decides it in two places: `FramedBlocksInSchematics` (what is saved and what the block inside costs) and
`ItemRequirement.defaultOf` (a block without an item is skipped). Of the 105 that stay, 95 work by the code.

| Block | Today |
|---|---|
| Collapsible block | loses its bent shape |
| Flower pot | loses the plant |
| Sign, wall sign | lose the text |
| Target | loses the marker color |
| Item frame, glowing item frame | lose the item |
| Waterloggable obsidian pressure plate | skipped, it has no item |
| Chest, secret storage | come out empty, as every container does; leave |

Java: one mixin on `FramedBlocksInSchematics` that keeps the missing keys and charges the plant and the framed item, and one item
link for the plate. Fluids inside a frame are left out on purpose by Create; leave.

## 5. Create wrench and extend preview

**Wrench today:** a right-click rotates a framed block, because the Create wrench is in `#forge:tools/wrench`. Sneak and right-click picks up
only the 12 rail kinds (`create:wrench_pickup`). On a copycat a right-click takes the inner block out, and sneak and right-click takes
out both.

- Java: one right-click handler for all 105. FramedBlocks already removes a camo and gives it back for the Framed Hammer, so the
  handler can call that path. Rotating stays on the Framed Wrench.

**Preview today:** FramedBlocks shows a ghost of the block about to be placed. What it lacks is Create's extend preview: aim at a placed
block with the same item, and the next one lines up with it. In Create it is one registered placement helper per shape group.

| Group | Blocks | Extends |
|---|---|---|
| Slopes, prisms, stairs | 31 | in a row to both sides |
| Full cubes | 8 | to any side |
| Post, half pillar, lattice | 3 | along their axis |
| Bars | 1 | sideways and up |
| Corner and tip pieces, rails, torches, signs, levers, buttons, doors, containers | 62 | nothing sensible to line up |

Java: about four helper classes and one handler. No mixin needed.

## 6. Look

Sheet: [the four looks side by side](../renders/investigations_1.4.0/copycat_framed_palettes.png). It shows existing textures only.

| | Asset | Colors |
|---|---|---|
| Source | `create:textures/block/copycat_base.png` | 6 |
| Source | `copycats:textures/block/copycat_base_0.png`, `copycat_slope.png`, `copycat_slope_layer.png`, `large_cogwheel.png` | the same 6 (slope layer 5) |
| Palette 1 | `framedblocks:textures/block/framed_block.png` | 6, dark wood |
| Palette 2 | `framedblocks:textures/block/framed_block_alt.png` | 6, light wood |

- With a wood palette, the resource pack "Copycat Framed Block" must be turned off, or the framed blocks that stay keep the zinc look.
- `glass_fluid_pipe.png`, `copycat_base_1.png` and `copycat_base_2.png` use other colors and are not part of the swap.
- Copycat item icons were not checked for textures of their own.

## 7. Recipes

Copycats come from zinc ingots in the stonecutter (39 recipes) or by hand. Framed blocks start from the Framed Cube (4 planks and 4
sticks give 4) and are cut in the framing saw or by hand.

- The 38 takeovers can reuse the recipe of the framed block they replace, with the copycat as result. That the framing saw accepts
  another mod's block as result was not checked.

## 8. Choices for the owner

1. **Look.** Recommended: palette 1, dark wood, and the resource pack off. Alternatives: palette 2; or keep the zinc look both
   families share today, which needs no new texture.
2. **Create wrench on framed blocks.** Recommended: as on copycats, right-click takes the inner block out; rotating moves to the Framed
   Wrench. Alternative: right-click keeps rotating, and only sneak and right-click changes.
3. **Slope slab and the six built-from-bytes stairs.** Recommended: they stay framed blocks. Alternative: drop them too; raised slope slabs
   could then not be converted, and each stair piece would have to be built by hand from bytes.
4. **Recipes.** Recommended: every takeover uses the framed recipe and the zinc stonecutter recipes go; copycats without a twin
   (cogwheels, pipes, shafts, layers, slices) take a Framed Cube in place of zinc. Alternative: the zinc recipes stay as a second way.

## 9. Not verified

- Nothing was tried in game: not the Schematicannon, the wrench or a conversion.
- Twins were matched by the hitboxes in the code. Door, ladder and board slots were matched by name and state, not compared.
- How many framed blocks are placed in the live world is not known.
