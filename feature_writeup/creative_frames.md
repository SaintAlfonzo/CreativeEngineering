<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Frames: one set of framed blocks

Written 2026-12-28 from the code of the mod, its scripts and generators, and the plan. The mod merges FramedBlocks and the Create copycats
(Copycats+, Create's Copycat Step and Panel) into one set of blocks: one item per shape, one set of tools, pieces that
stack into double blocks, and new framed doors, trapdoors and buttons. It needs both mods installed and copies no code
or art of either. Status and run state: row `decor-and-framed-blocks #16` in [todo/todo.csv](todo/todo.csv). Plan and
rulings (CF1 to CF57): [plan_creative_frames.md](plan_creative_frames.md). Block lists:
[creative_frames_blocks.csv](creative_frames_blocks.csv) and
[creative_frames_special_blocks.csv](creative_frames_special_blocks.csv). Mechanics that cost time:
[agent_notes/creative-frames.md](agent_notes/creative-frames.md). Test prefix `FRM-`.

What a run has shown is on the row, not here.

## 1. Parts and switches

| Part | Where |
|---|---|
| Mod (id `creativeframes`) | [development/creativeFrames](../development/creativeFrames/) |
| Block table, generated from the CSV | [blocks.json](../development/creativeFrames/src/main/resources/creativeframes/blocks.json), by `tools/gen_frame_table.py` |
| JEI list, generated from the table | `kubejs/startup_scripts/jei/frames.js`, by `tools/gen_frame_jei.py` |
| Recipes | [frame_recipes.js](../kubejs/data/creativeframes/kubejs/recipes/frame_recipes.js) |
| Framing Saw | `saw/` in the mod and the `Saw*` mixins |
| Models and icons, generated | `tools/gen_frame_models.py`; put in place by `client/FrameModels` |
| Names and tooltips, generated from the two CSV lists | `tools/gen_frame_text.py` -> `_frame_text.js`, the mod's `en_us.json`; `names.js` and `tooltips.js` in `kubejs/assets/creativeframes/kubejs/` |
| Headless tests | `tools/test_frames.sh` (table, switches, conversion), `tools/test_frame_text.sh`, `tools/frame_recipes_check.py`, `tools/test_jei_order.sh` |
| Config | `config/creativeframes-common.toml` |

Config keys: `[conversion] placedBlocks` and `items`, `[tools] enabled`, `[stacking] enabled`, and one key per mixin in
`[mixins]` (the list with a comment each is `FramesSwitches`). A mixin also stays off when a mod it needs is missing or
outside its tested version range (FramedBlocks 6.8.6, Copycats+ 2.2.2, Create 0.5.1.i, Dramatic Doors 3.2.7), so an
updated jar turns that one feature off. A change applies on the next game start.

## 2. What the set is

The CSV has one row per shape with its JEI place, the old ids it replaces, its tooltip text and its recipes.

- Where both mods had a shape, the Copycats+ block stays. It draws framed wood while empty and the copycat look once
  filled (CF26); shapes that only copycats had draw the framed wood texture on the copycat shape (CF24). Section 10.
- Exception (CF27): the framed wooden, stone, light and heavy weighted pressure plates, stone button, iron door and iron
  trapdoor stay, and the copycat ones turn into them.
- 24 new blocks and the Horizontal Layer item are registered by the mod (section 7).
- 35 old items leave JEI: 32 whose block another one took over and the Framed Hammer, Wrench and Screwdriver. No old id
  is unregistered.
- All double blocks stay in JEI, after the other blocks.
- Names that changed their meaning: **Panel** is one item for any side, **Layer** (floor and ceiling) and **Horizontal
  Layer** (walls) place the same block, **Step** and **Vertical Step**, **Pane** and **Horizontal Pane** are two items
  each.

## 3. Tools

One tool set for framed and copycat shapes (CF23). All clicks respect FTB Chunks claims.

| Click | Item | Does |
|---|---|---|
| Right | Create wrench | turns the block around the clicked side, or around another axis when that changes nothing; inner blocks turn along |
| Sneak + right | Create wrench | picks the block up |
| Right | Engineer's Hammer | takes the inner block out |
| Right | Engineer's Screwdriver | turns the inner block's texture |
| Right | Framed Key | locks or unlocks the shape of a fence, wall, pane, stairs or vertical stairs (framed bars and lattice as before) |
| Right | Framed Reinforcement | one is used up: the block resists explosions like obsidian and does not burn |
| Right | pickaxe that mines obsidian | takes the reinforcement off and returns it |
| Right | glowstone dust | the block gives light |
| Left | Engineer's Hammer | chest latch, water in plates, item frame background, collapsing a Collapsible Block, moving a prism corner |
| Left | Create wrench | see-through side of the One-Way Window, texture direction of a sloped side |

- The wrench never turns a block into another one (Stairs do not become Vertical Stairs) and refuses a turn that would
  change the number of parts or leave the block without support. Fence, wall and pane turn only when locked. Shafts,
  cogwheels and pipes keep Create's own wrench use and keep their inner block.
- The Framed Hammer, Wrench and Screwdriver keep working for whoever still has one.
- **Framed Blueprint:** sneak + right-click copies a block with its inner blocks, glow, walk-through and
  reinforcement; right-click places a copy and takes every part from the inventory; sneak + right-click in the air
  clears it. A shape made of parts (slab, board, byte, half layers) keeps the exact place of its parts; other shapes turn
  as placed. A door copy costs the inner blocks of every part and never copies a lock. Fluids are not copied.

## 4. Stacking, rows and the preview

- A second piece placed into the free part of a framed or copycat block makes the double block, with everything the first
  one held (inner block, glow, reinforcement, walk-through). The clicked spot decides which double: the new piece has to
  fill it, then the way the player stands decides. On the slanted side of a sloped piece it fills the block, on the flat
  side it makes the inverted form.
- Only straight stairs take a second piece.
- Sneaking places the new block next to the clicked one instead.
- A second piece is refused with a message when the inner block of the placed one cannot move into a framed block without
  loss (it has no item of its own, or framed blocks do not take it). Nothing changes then.
- A block held in the other hand is not put into the second piece.
- A rail on the slanted side of an upright copycat Slope makes the rail slope, as on a framed slope.
- A click with the same item on a placed block goes on with its row (Create's placement help, its range setting) for
  the shapes the CSV marks and copycat stairs; the row runs along the axis on which the shape does not change. Half
  shapes go on one block further, so their gaps repeat; a row of sloped stairs runs across the way they face. Full
  blocks, fences, walls, panes and shapes that grow by parts or layers only get the preview.
- Only one preview shows: the second piece of a double block, else the next block of a row, else the block itself.
  Copycat blocks use FramedBlocks' preview, which its setting `showGhostBlocks` turns off.
- A tall framed door previews all three blocks, and a block in the other hand fills all three.

## 5. Rules on copycat shapes

Copycat blocks behave like framed blocks:

- They drop themselves and every inner block, whatever tool breaks them (CF55). Framed iron doors, trapdoors and special
  pressure plates drop by hand too.
- They burn like their inner block, an empty one like framed wood; reinforced ones do not burn (CF56).
- A plant stands on a full side when the inner blocks there are in FramedBlocks' soil tag.
- Glow, reinforcement, walk-through and the locked shape are stored in the block entity's Forge data.
- Slope and Vertical Slope are solid as high as they are drawn (CF31). Slope Layer keeps Copycats+' half height.
- The notch of the framed Inner Prism's click box is on the side where it is drawn (FramedBlocks had it opposite).

## 6. New blocks

Recipes in section 9, textures in section 10. When dropped they count as wood (they float and burn).

| Block | Behavior |
|---|---|
| Framed Iron, Gold, Exposed, Weathered and Oxidized Copper Button | pressed for 5, 0.2, 1.75, 2 and 2.25 seconds; the copper ones do not weather |
| Framed Exposed / Weathered Iron Door and Trapdoor | redstone only, close 0.5 / 1 second after the signal ends; a signal that returns in between keeps them open |
| Framed Rusted Iron Door and Trapdoor | redstone only, each new signal flips it |
| Framed Gold Door and Trapdoor | opens by hand; a signal locks it and never moves it |
| Framed Silver Door and Trapdoor | opens by hand only while it has a signal; the signal alone never moves it |
| Framed Lead Door and Trapdoor | opens or closes after 3 quick clicks; ignores redstone |
| Framed Tooth Door and Trapdoor | opens by hand or signal, closes after 1 second when open and unpowered |
| Framed Netherite Door and Trapdoor | a click with any Supplementaries key locks an unlocked one to that key; sneak-click with the matching key unlocks it; a locked one opens only with that key in the inventory; an unlocked one opens by hand, also without Supplementaries; ignores redstone |
| Short Framed Door, Short Framed Iron Door | one block high; opens together with a matching door beside it (iron: redstone only); lies flat against the wall it is placed on; holds water; villagers open and close the wooden one. Takes over the Framed Gate and Framed Iron Gate |
| Framed Iron Fence Gate | opens by redstone only; takes fence gates as inner block |
| Horizontal Layer (item) | stands against walls; adds to any layer block; a broken layer drops the Layer |

## 7. Schematicannon

The printed block keeps its inner blocks, as copycats already did:

- all framed blocks of every mod, with the upper parts of doors (a tall framed door prints as one door);
- glow, walk-through and reinforcement of copycat blocks;
- sign text (without click actions), flower pot plant, item frame item, target color and collapsed corners. The plant and
  the framed item are asked for.

A framed item frame stays empty when its item carries data (a map, a filled bag), a sign loses lines with a click action,
and chests come out empty.

## 8. Conversion of old blocks

Old placed blocks change when their chunk loads; old blocks on saved contraptions and in structures and schematics
change as they are read (files are not rewritten); old items in inventories, containers and on the ground change too.
The log sums it up every 10 seconds: `[creativeframes] old framed blocks: {...}`, with the number converted and each
reason for one that stays.

| Old | Becomes |
|---|---|
| Framed Cube, Slab, Panel, Double Slab, Double Panel | copycat Block or Slab (flat, upright or doubled), same inner blocks |
| Framed Pillar, Slab Edge, Corner Pillar, Slab Corner, Horizontal Pane | Beam, Step, Vertical Step, Byte, Horizontal Pane |
| Framed Floor Board, Wall Board | Board |
| Framed Pane, Wall, Fence, Stairs, Vertical Stairs, Fence Gate, Trapdoor, Door, Button, Ladder | the copycat one, with its shape and lock |
| Framed Slope | Slope, or Vertical Slope when it stood upright |
| Framed Gate, Iron Gate | Short Framed Door, Short Framed Iron Door (same facing, hinge, open and powered) |
| Copycat pressure plates, Stone Button, Iron Door, Iron Trapdoor | the framed one (CF27) |

The Framed Cube's alternate skin is lost.

**What stays unconverted**, and keeps working as before:

| Old block or item | Why |
|---|---|
| A block that holds a fluid | the new block cannot hold it |
| An inner block without an item of its own | it could not be given back |
| An inner block the new block refuses (tested as strictly as on placement; FramedBlocks deletes one it does not accept) | it would be lost at the next load |
| Vertical stairs in a corner form | no copycat state has that shape |
| A slope whose face was turned by hand with the wrench | copycat slopes have no such value |
| A pressed button or pressure plate | converts later, once at rest and its chunk loads again |
| Copycat plate, button or iron door or trapdoor that holds an item without a block, a block whose item does not match it, an item with data, or has connected textures switched off | the framed block could not give the same back |
| A door whose other half stays | both halves convert or neither |
| A stack with a block state saved on the item | left as it is |
| A stack with block data that would become a slab, board, byte or door | the slot is only known once placed |
| A stack of double slabs or panels in a slot inside another item, when twice the count is over 64 | converts once taken out |
| A dropped stack of more than 32 double slabs or panels, or one in a minecart or chest boat without free slots | the doubled count does not fit; it changes in the inventory of the player who takes it |
| A structure with several palettes | converts once its blocks are placed |

Also left: blocks in chunks that are still generating (they convert when loaded as full chunks), and the rest of a chunk
when the conversion of it throws an error (logged). The waterloggable plates, wall torches, the wall sign, the upright
half slope and the glass fluid pipe have no item and are never converted on their own.

A Framed Blueprint written before the update that holds a replaced block has to be copied again. The old items are
hidden from JEI whenever the mod is there, also with conversion switched off; they keep their old names, so a block
that stayed can be told apart.

Switches: `[conversion] placedBlocks` and `items`. The jar with conversion on goes into `mods/` only after the scratch
runs of the plan's step 5b passed (plan, agent defaults).

## 9. Recipes and the Framing Saw

[frame_recipes.js](../kubejs/data/creativeframes/kubejs/recipes/frame_recipes.js) removes the crafting recipes of
FramedBlocks, every Copycats+ recipe, Create's two zinc stonecutting recipes and the two tall door recipes, then adds its
own. Amounts are the `crafting` and `framing_saw` columns of the CSV (`tools/frame_recipes_check.py` compares them). No
recipe takes zinc; everything comes from the Framed Block (4 planks and 4 sticks make 4).

- **Crafted:** standard shapes from Framed Blocks. The Trapdoor takes 6 Framed Slabs (6 Framed Blocks in that pattern
  are the Wall). Shafts, cogwheels and pipes: 8 around a Framed Beam or Framed Block.
- **1 to 1:** sibling shapes turn into each other (Step and Vertical Step, the two panes, the two layers, slices, stairs,
  slopes, sliding and folding door, the inverted double forms); the three half layers go round in a circle.
- **Framed shape + real block:** the metal buttons, pressure plates, doors, trapdoors and iron fence gate. A waxed Iron
  Door or Trapdoor also makes the framed iron one; the rust stages take waxed or unwaxed ones, the Framed Light Weighted
  Pressure Plate also any copper plate.
- **Double blocks:** their two pieces in FramedBlocks' old patterns without its hammer, or by placement.
- **Framing Saw:** cuts every shape out of Framed Blocks, copycat ones included, at most 3 extra items. It makes the plain
  Framed Headstock; the 6 other styles only go in, at the same value. The 23 replaced framed blocks still go in at their
  old value and do not come out. The empty saw and its JEI page show the Framed Block as input; the list is in JEI order.
- Switches `sawRecipe` and `sawOrder` in `[mixins]`, both the same on server and client (the client sends a place in the
  list). With `sawRecipe` off the script leaves out the results FramedBlocks' own saw refuses and logs one warning.

## 10. Textures and models

- `create:block/copycat_base` is overridden to the framed block texture, so no empty copycat shape shows zinc. The zinc
  resource pack "Copycat Framed Block" is gone (CF57; a copy lies in `jar_archive/removed/`, the name left in
  `options.txt` is ignored).
- Shapes both mods had draw the framed model while empty and the copycat model once filled. The corner forms of
  Vertical Stairs have no framed equal and keep the copycat shape with the framed texture.
- A tall framed door is framed while empty; filled, one border of the inner block runs around the whole door.
- The metal doors and trapdoors are the wooden frame with that metal behind it, and keep FramedBlocks' look when filled;
  the metal buttons have a recolored frame and show four corner posts in their metal when filled. The two framed stone
  buttons take the stone frame, the Framed Iron Fence Gate iron behind its wood while empty
  ([preview](renders/creative_frames/new_block_recolor.png)). Textures come from `palette_swap.py` only.
- Item icons show framed wood; tall doors keep Dramatic Doors' icons.
- The models are set after the other mods have made theirs, so a resource pack does not change them.

## 11. Names, tooltips and text

- Copycat shapes are called Framed (Framed Step, Framed Panel, the 7 headstocks "Framed Headstock (style)").
- Every shown framed block has its lines from the `tooltip` column; the Framed Block carries the tool guide and the
  schematic line. The Key, Reinforcement and Blueprint have theirs the same way.
- The Create wrench, Engineer's Hammer and Engineer's Screwdriver say what they do on framed blocks.
- The blocks whose behavior the new ones copy (metal doors, trapdoors, buttons, plates, iron fence gates) get a behavior
  line. The older framed and copycat lines and the iron and gold button, gold door and plate lines of Creative Compat are
  removed ([tooltips.md](tooltips.md)).
- The hints beside the crosshair and Copycats+' "Hold Shift" lines name the new tools.
- Three loading tips: tools, second piece, schematics.

## 12. JEI order and hiding

- `tools/gen_frame_jei.py` writes the shown list and the hidden items from the block table: 179 rows in the order of the
  `jei` column: block shapes, stairs, posts, walls and fences, slopes, special cubes, storage, rails, buttons, item
  frames to plates, trapdoors, doors, ladder, shafts to headstocks, the slope family, then all double blocks, then Framing
  Saw, Reinforcement, Key and Blueprint ([approved grid](renders/creative_frames/jei_order.png)).
- The 35 old items are hidden without a "removed item" tooltip.
- The mod's own items have their own creative tab, Creative Frames. FramedBlocks sorts its tab and throws on an item that
  is none of its blocks (the iron fence gate, the layer): JEI then drops the whole tab and opening it crashes the game.

## 13. Tests

One id means one thing. FRM-01 to FRM-18 (server) and FRM-20 to FRM-25 (client) are the scratch rows of
[frames_server.qb](../tools/scratch_query/batches/r1228/frames_server.qb) and
[frames_client.qb](../tools/scratch_query/batches/r1228/frames_client.qb); their pass conditions are there. FRM-31 on are
hand checks of what those rows do not cover.

Results of 2026-12-28 (runs r1228f, r1228g, r1228h and the client on their worlds): all rows pass. 1062 old blocks with 945
inner blocks converted, 0 lost, 90 stayed old by the rules of section 8, the same after one more restart; 176 blocks through
place, fill, tools and break; 134 stacking cases; 82 ways of breaking a filled door; 33 Schematicannon cases. Two bugs were
found and fixed: a tall framed door with a block in its lowest part was lost when broken (an error in Dramatic Doors), and
waterlogged old iron doors came out dry.

| Id | Scratch row covers |
|---|---|
| FRM-01 | old content built with conversion off |
| FRM-02 | conversion on load: nothing lost, the listed blocks stay |
| FRM-03 | a schematic saved with old blocks prints the new ones |
| FRM-04 | every framed block: place, fill, reinforce, glow, tools, break |
| FRM-05 | reinforced layers, slabs and boards taken off piece by piece |
| FRM-06 | metal doors, trapdoors, short doors, iron gate, buttons: hand, signal, delays |
| FRM-07 | every double block by placement |
| FRM-08 | rows |
| FRM-09 | slopes, plants, fire, explosions |
| FRM-10 | every trapdoor of the pack in a Framed Panel (`decor-and-framed-blocks #17`) |
| FRM-11 | each shown item has a recipe, no old item has one |
| FRM-12, FRM-13 | Schematicannon: cost and content; a door printed over a standing one |
| FRM-14 | plant in an empty framed pot, walk speed of the inner block |
| FRM-15 | the converted world after one more restart |
| FRM-16 | the gallery the client rows look at |
| FRM-17 | each trapdoor on a Framed Panel, floor and wall: accepted or refused, with the reason: 125 fit, only the two copycat trapdoors do not |
| FRM-18 | tall, short, metal and copycat doors with each part filled, broken by a player, TNT or a removed floor |
| FRM-20, FRM-21 | look of every block, empty and filled |
| FRM-22 | tall and short doors, metal doors, trapdoors and buttons from near |
| FRM-23 | previews: row and second piece |
| FRM-24 | JEI order and the saw page |
| FRM-25 | old items gone from JEI, tooltips of the new blocks |

Hand checks, in a creative test world:

- [ ] **FRM-31 Left click:** Engineer's Hammer on a Framed Chest (latch), a plate (water), an item frame (background), a Collapsible Block; Create wrench on a One-Way Window and a sloped side -> each mode changes, and the hints beside the crosshair name the new tools.
- [ ] **FRM-32 Key and pickaxe:** lock a copycat fence and stairs with the Framed Key, then place and break neighbors -> shape unchanged. A pickaxe that mines obsidian on a reinforced copycat slab -> the reinforcement comes back.
- [ ] **FRM-33 Blueprint:** copy a doubled copycat slab with two materials and paste it -> same two, each taken once; copy a door -> every part paid, no lock.
- [ ] **FRM-34 Refused second piece:** first piece with an inner block that framed blocks do not take -> the message "No second piece fits here: the block inside this one would be lost", nothing used up.
- [ ] **FRM-35 Rail:** a rail on the slanted side of a copycat Slope -> rail slope with the same inner block.
- [ ] **FRM-36 Netherite lock:** lock a Framed Netherite Door with a named key, try without it, unlock by sneak-click with it; reload while locked -> still locked.
- [ ] **FRM-37 Short doors:** two side by side, one against a wall, one under water, a villager at a wooden one -> as section 6.
- [ ] **FRM-38 Tall doors and layers:** place a tall framed door with a block in the other hand -> all three filled, preview shows all three. Layer on a floor, Horizontal Layer on a wall, add each to the other -> one block, broken it drops Layers.
- [ ] **FRM-39 Saw screen:** open a Framing Saw -> the empty input shows the Framed Block; cut a copycat shape and a framed one -> you get the one you picked.
- [ ] **FRM-40 Tool tooltips:** hover the Create wrench, Engineer's Hammer, Engineer's Screwdriver, and a Copycats+ block with Shift -> framed-block lines, no old tool or "Copycat" wording.

Looks of motion and field of view are the owner's live play, not screenshots.

## 14. Known limits

- A Framed Item Frame with a map or a filled bag, sign click actions and chest contents do not print.
- Slope Layer collides at half its drawn height.
- Old stacks and blocks of section 8 that stay keep their old form until the reason is gone.
