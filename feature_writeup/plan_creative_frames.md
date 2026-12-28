# Creative Frames plan (2026-12-27)

**Type:** plan ([layout.md](todo/layout.md) type b). The mod that merges FramedBlocks and Create copycats. Open decisions:
[plan_creative_frames_decisions.md](plan_creative_frames_decisions.md) (none open). Block lists (step 2):
[creative_frames_blocks.csv](creative_frames_blocks.csv) and
[creative_frames_special_blocks.csv](creative_frames_special_blocks.csv). Older block map (jar facts only):
[copycat_framed_map.md](investigations_1.4.0/copycat_framed_map.md). Sheets:
[framed and copycat look](renders/creative_frames/framed_vs_copycat.png),
[all 38 doubles with their pieces](renders/creative_frames/doubles_38.png),
[tall and short doors](renders/creative_frames/tall_short_doors.png), [JEI order](renders/creative_frames/jei_order.png), [recolor preview](renders/creative_frames/new_block_recolor.png), [steel plate textures](renders/creative_frames/steel_plate_textures.png),
[overlap](renders/investigations_1.4.0/copycat_framed_iso_1_overlap.png),
[framed slopes](renders/investigations_1.4.0/copycat_framed_iso_2_framed_slopes.png),
[framed other](renders/investigations_1.4.0/copycat_framed_iso_3_framed_other.png),
[double blocks, superseded](renders/investigations_1.4.0/copycat_framed_iso_4_doubles.png) (4 missing, some corner pieces wrong). Conversion mechanics (mapping superseded):
[step6b_design.md](todo/build_1_4_0/step6b_design.md).

Extends rulings B102 and B110 to B112 of [plan_1.4.0_build.md](plan_1.4.0_build.md) (step 6b). Nothing is built.

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| CF1 | "the framed copycat merge should be a mod called creative frames" | Own mod, id `creativeframes` (no underscore) | 2026-12-27 | chat |
| CF2 | "stone, gold and iron framed pressure plates should be crafted with a framed pressure plate and a real pressure plate of the same type. this should apply to all other pressure plate variations, like obsidian or other modded versions" | Every special pressure plate: Framed Pressure Plate + the real plate of that type | 2026-12-27 | chat |
| CF3 | "framed stone buttons require a stone button and a framed button, and all other modded buttons/doors/trapdoors with new behavior should have a framed block+item recipe and framed block as well" | Same pattern for buttons, doors and trapdoors with their own behavior; a framed version is added where missing | 2026-12-27 | chat |
| CF4 | "the framed tools should be merged into existing tools and functionality applied to copycat as well, create wrench for texture removal and ie screwdriver for texture rotation (identify third tool use)" | Create wrench removes the inner block; IE screwdriver rotates its texture; both work on copycat shapes too. Third use: D5 | 2026-12-27 | chat |
| CF5 | "framed slabs behave like copycat in that they can be placed vertically or horizontally, and behave like framed in that they accept 2 different materials when stacked, so 1 blockitem covers 4 blocks. boards also behave this way, assuming floorboard and wallboard positions" | One slab item: horizontal, vertical, and both double forms with two materials. One board item: floor and wall positions | 2026-12-27 | chat |
| CF6 | "slopes and vertical slopes both exist as blocks and items, dont place from the same item" | Separate items. The same for the other pairs: stairs and vertical stairs, step and vertical step, layer and horizontal layer | 2026-12-27 | chat |
| CF7 | "some of the chosen language is vertical step, and framed block ... beam ... step and vertical step ... horizontal and vertical pane ... horizontal and vertical panel ... layer and horizontal layer" | Names: Framed Block, Beam, Step, Vertical Step, Pane, Horizontal Pane, Panel, Horizontal Panel, Layer, Horizontal Layer | 2026-12-27 | chat |
| CF8 | "divided panels are both their own blocks, and divided slab is its own block. half layer, vertical half layer, and 'stacked' (rename to horizontal) half layer are their own blocks not overlapped by the panels and slabs" | Divided Panel (two), Divided Slab, Half Layer, Vertical Half Layer, Horizontal Half Layer are each their own block; none replaces another | 2026-12-27 | chat |
| CF9 | "use the framed textures and shapes when possible, palette swap the copycat, with the exceptions of fence, fence gate, ladder, all beams and steps, bytes, and walls, which should palette swap the framed wood onto the copycat shape for a preview to choose" | Framed shape and texture where one exists; copycat-only shapes get palette-swapped textures; for the listed shapes the owner picks from a preview of both | 2026-12-27 | chat |
| CF10 | "item tooltips should be applied to every framed block, noting if it supports more than 1 input block (special note for byte), if the block can be stacked to accept more than 1 block, and orientation notes" | As written | 2026-12-27 | chat |
| CF11 | "note these are the shape of trapdoors but cant be moved, and mark a row to allow any trapdoor to fit in a panel easily and update the tooltip when built" | Panel tooltip says it does not open; the trapdoor work is its own row | 2026-12-27 | chat |
| CF12 | "8 copycat shaft can be crafted with 8 shafts around a copycat beam. cogs and pipes should be created in a similar way with framed blocks" | 8 shafts around a Beam -> 8 framed shafts; cogs and pipes: D6 | 2026-12-27 | chat |
| CF13 | "vertical and horizontal stairs are their own blocks like the slopes. elevated slope slab is its own block. slop slab should be used to line up with the elevated slope slab, slope layer is its own block" | Stairs, Vertical Stairs, Slope Slab, Elevated Slope Slab and Slope Layer are each their own block; Slope Slab is the partner of Elevated Slope Slab | 2026-12-27 | chat |
| CF14 | "jei ordering should order from least to most complex, and group similar blocks together, slopelayer-slopeslab-elevatedslopeslab are together for example" | As written | 2026-12-27 | chat |
| CF15 | "half slope can be stacked to divided slope. slope slab and slope panel are distinct blocks. half stairs and vertical half stairs can be stacked to divided stairs and vertical divided stairs" | As written. The shapes allow it: the mod builds a divided slope from two half slopes and divided stairs from two half stairs | 2026-12-27 | chat |
| CF16 | "the rest of the copycat and framed blocks are added as their own framed blocks" | Every other block of both mods gets a framed block of its own | 2026-12-27 | chat |
| CF17 | "addon for both" (D1) | Creative Frames needs FramedBlocks and Copycats+ installed and copies neither | 2026-12-27 | AskUserQuestion |
| CF18 | "use copycat with framed textures, copycat schematicannon compatability and 'visualization' prebuild outline are desired on all framed blocks so starting from a copycat block is probably easier, but the only textures using copycat shapes have already been noted" (D2) | Where both mods have a shape, the copycat block survives with framed textures. Every framed block gets Schematicannon support and the placement outline. Textures on copycat shapes only as CF9 lists | 2026-12-27 | AskUserQuestion |
| CF19 | "Keep shape, rename" (D3) | The two thick Divided Panels become Divided Vertical Slab | 2026-12-27 | AskUserQuestion |
| CF20 | "All stack" (D4) | Every double block is made by placing the second piece into the first; the 34 double items leave JEI ([sheet](renders/investigations_1.4.0/copycat_framed_iso_4_doubles.png)) | 2026-12-27 | AskUserQuestion |
| CF21 | "framed wood when present, framed block texture on copycat shape when not, give me a render to preview comparing the versions" (D8) | Framed block and its texture where one exists; else the framed block texture on the copycat shape. No recolored copycat art. [Preview](renders/investigations_1.4.0/copycat_framed_iso_5_wood_on_copycat.png) | 2026-12-27 | AskUserQuestion |
| CF22 | "stays 1.4.0, build session doesnt touch it now" (D7) | Part of 1.4.0; the build session leaves step 6b alone | 2026-12-27 | AskUserQuestion |
| CF23 | "create wrench rotates, engineers hammer removes, engineers screwdriver rotates texture, add loading tip and tooltip on the tools and a tool guide tooltip on the framed block" (D5) | As written, on framed and copycat shapes alike. Replaces CF4's wrench use | 2026-12-27 | AskUserQuestion |
| CF24 | "Wood on copycat, all" (D9) | Fence, fence gate, ladder, beam, step, vertical step, byte, byte panel and wall use the copycat shape with the framed block texture | 2026-12-27 | AskUserQuestion |
| CF25 | "Framed Block" (D6) | 8 cogwheels, large cogwheels or fluid pipes around a Framed Block give 8 framed ones | 2026-12-27 | AskUserQuestion |
| CF26 | "framed when empty, copycat look when filled. stairs and vertical stairs seem to look wrong in the copycat shape in the render" | Blocks that exist in both mods (not the CF24 ones) draw the framed model while empty and the copycat model once filled. The render had used the item icon; it now shows the placed stairs | 2026-12-27 | AskUserQuestion |
| CF27 | "Keep framed ones" | Exception to CF18: the FramedBlocks versions of the wooden, stone, light and heavy weighted pressure plate, stone button, iron door and iron trapdoor survive, with their stone, gold and iron look and water in plates. The copycat ones convert to them | 2026-12-27 | AskUserQuestion |
| CF28 | "determine how many of these have unique behavior compared to existing block types. iron and gold button, gold doors and trapdoor should, check the other simple redstone, none of the other suggestions should be framed" | New framed blocks: iron and gold button; gold, silver, lead and tooth door and trapdoor (10). Checked in the code: silver, lead and tooth each do something no framed block does yet. No framed version for weathering, owner and lock, or own-shape blocks | 2026-12-27 | AskUserQuestion |
| CF29 | "panel and panes are placable on any face, layers are split between layer and horizontal layer"; "to be clear, panes are panels centered on a block like glass and iron bars? if so these should be 2 different items" | One Panel item for any side (no Horizontal Panel; changes CF7). Pane and Horizontal Pane stay two items; both sit in the middle of the block | 2026-12-27 | AskUserQuestion |
| CF30 | "Layer is flat" | Layer goes on floor and ceiling, Horizontal Layer stands against walls. Both place the same block | 2026-12-27 | AskUserQuestion |
| CF31 | "Full height" | Slope and Vertical Slope get collision as high as they are drawn; the copycat ones reach half | 2026-12-27 | AskUserQuestion |
| CF32 | "Test, then tooltip only" (CF11) | Create's panel already takes vanilla-style trapdoors by its code. Row `decor-and-framed-blocks #17` becomes a live test over the pack's trapdoors, code only for refused ones | 2026-12-27 | AskUserQuestion |
| CF33 | "all special blocks accepted should get a behavior description on the framed block and the block with the original behavior. stone, iron, gold, and all 4 copper stages should have framed versions [buttons]. iron, gold, silver, lead, tooth, netherite, (define waxed iron door behavior deeper), short, and tall doors ... stone, light, heavy, obsidian, copper (any stage, no weathered framed versions), and steel ... pressure plates ... iron, gold, silver, lead, tooth, (define wated iron),netherite trapdoors" | Widens CF28: also framed copper buttons (4 stages), one framed copper pressure plate made from any stage, netherite door and trapdoor. The behavior is described on the framed block and on the original. Steel: CF35, short and tall: CF34, waxed iron: CF37 | 2026-12-27 | chat |
| CF34 | "framed gate and framed iron gate are gates. render dramatic doors tall framed doors and ensure they behave the same as expected. the dramatic doors short doors should have a framed version. dramatic doors should only have wood and iron framed versions" | The gates keep their names. The two tall framed doors of Dramatic Doors stay; Short Framed Door and Short Framed Iron Door are new. No short or tall version of the others. [Render](renders/creative_frames/tall_short_doors.png), check below | 2026-12-27 | AskUserQuestion |
| CF35 | "use the immersive steel block texture and mirror the iron pressure plate recipe for the steel pressure plate recipe. dont add a framed steel pressure plate if it behaves the same as wood" | It does behave like wood, so no framed one. The normal steel plate: 2 pack steel ingots -> 1, Immersive steel block texture. Not part of this mod: row `metal-and-materials #5` | 2026-12-27 | AskUserQuestion |
| CF36 | "None of these" | No framed large metal buttons, iron hatch or fleshkin plate | 2026-12-27 | AskUserQuestion |
| CF37 | "All three stages" | Framed Exposed, Weathered and Rusted Iron Door and Trapdoor (6), made from the waxed or unwaxed one. Waxed Iron works like an iron door and can make the Framed Iron Door | 2026-12-27 | AskUserQuestion |
| CF38 | "apply the copycat style texture applying to the tall framed door, and fix the offhand placement bug and placement preview" | Tall Framed Door and Tall Framed Iron Door follow CF26: framed while empty, copycat style when filled, with the border around the whole door over all three blocks. Two fixes: a block in the other hand fills all three parts, and the preview shows the top part. [Render](renders/creative_frames/tall_short_doors.png) | 2026-12-28 | chat |
| CF39 | "the framed gate and framed short door are not the same" | They are two blocks and both stay; the tooltips say how they differ (compared under Jar findings) | 2026-12-28 | chat |
| CF40 | "allow the copper pressure plate to be crafted into the light weighted framed plate" | Framed Pressure Plate + a copper plate of any stage, waxed or not -> Framed Light Weighted Pressure Plate. No framed copper plate (changes CF33) | 2026-12-28 | chat |
| CF41 | "drop the unweatehred copper button" | No Framed Copper Button; the exposed, weathered and oxidized ones stay (changes CF33) | 2026-12-28 | chat |
| CF42 | "change steel pressure plate in building ypdate" | Row `metal-and-materials #5` belongs to the building update ([plan_update_building.md](plan_update_building.md)) | 2026-12-28 | chat |
| CF43 | "ordering by simplest means the closest to existing vanilla block stapes. step, thin, layer, stairs, fence and wall families are too broad and need to be broken up into smaller item sibling pairs" | Changes CF14: shapes vanilla has come first, then cuts of a block, then slopes, then machines and tools; 53 small sibling groups ([grid](renders/creative_frames/jei_order.png)) | 2026-12-28 | chat |
| CF44 | "show all double blocks in the jei and group them in the correct family and order" | Replaces the JEI part of CF20: the 35 double items stay in JEI, each after the pieces it is made of. Placing the second piece still works | 2026-12-28 | chat |
| CF45 | "framed doors trapdoors buttons etc should palette swap the base texture to match the provided behavior item" | The new metal blocks get their texture from `palette_swap.py`, with the real block as palette. Which texture is recolored: D10 ([preview](renders/creative_frames/new_block_recolor.png)) | 2026-12-28 | chat |
| CF46 | "move all double blocks to the end in their current order"; "the jei order should be block, slab, beam, half pillar (rename half beam), mini cube, step, byte, byte panel, panel, half panel, pane, bars, layer, half layer, board, slice, corner slice; horizontal, then vertical version next to it if present. then stairs then half stairs should be grouped, then post, wall, fence, gate, lattices, then slopes then half slopes, special cubes then storage, rails then rail slopes, buttons, large buttons, item frames, lever, torches, sign, flowerpot, pressure plates, trapdoors, doors, tall doors, ladder, shafts, cogs, pipes, headstock, 112-161 in order (skippin the doubles), then the doubles" | Replaces CF43 and the places in CF44 (112 to 161 are the numbers of that older sheet: Slope Layer to the flat corners). Half Pillar becomes Framed Half Beam. Items not named are yellow in the [grid](renders/creative_frames/jei_order.png) until checked | 2026-12-28 | chat |
| CF47 | "use the wood frame with the metal behind it recolored for the doors and trapdoors and pressure plates, use option b for the framed buttons" (D10) | Doors, trapdoors, plates: wood frame, recolored metal behind it. Buttons: the frame itself recolored. [Preview](renders/creative_frames/new_block_recolor.png) | 2026-12-28 | chat |
| CF48 | "add tooltips for the framed blueprint, framed key, and framed reinforcement. these, like the new framed tools, should work on all framed blocks in creative frames" (D11) | As written; the copycat blocks need new code for all three | 2026-12-28 | chat |
| CF49 | "add a framed iron fence gate" | Framed Fence Gate + an Iron Fence Gate (Gates or Metal Fences, both open by redstone only) -> Framed Iron Fence Gate, redstone only | 2026-12-28 | chat |
| CF50 | "use the framed short door instead of framed gates outside fence gates" | Framed Gate and Framed Iron Gate go; placed ones and items become the Short Framed Door and Short Framed Iron Door (same facing, hinge, open and powered values). Replaces the gates in CF34 and CF39; the fence gates stay | 2026-12-28 | chat |
| CF51 | "forget the water feature" (D12) | No flowing water through partial blocks | 2026-12-28 | chat |
| CF52 | "move tools and materials to the end. rest of order is approved" | Saw, Reinforcement, Key and Blueprint come after the doubles. The JEI order of CF46 is approved with that change ([grid](renders/creative_frames/jei_order.png)) | 2026-12-28 | chat |
| CF53 | "move short doors before normal doors. the order is approved itherwise" | Short doors come after the trapdoors and before the normal doors; the order is final | 2026-12-28 | chat |

## Earlier rulings this replaces

| Earlier | Replaced by |
|---|---|
| B110: copycat blocks stay, framed twins are dropped | Stands (CF18), inside the new mod |
| Map section 8: elevated slope slab taken over by the copycat slope layer | CF13: both stay |
| Map: divided slab and divided panels taken over by the three half layers | CF8: all stay |
| B111: rotating stays on the Framed Wrench; wrench takes the block out "Same as copycats" | CF23: Create wrench rotates, Engineer's Hammer removes |

## Agent defaults, unconfirmed

- CF19: now that both show in JEI (CF44), they are Divided Vertical Slab (Horizontal) and (Vertical), the endings FramedBlocks uses.
- CF44: double items keep today's recipes (their two pieces, or the Framing Saw) and drop themselves when broken.
- Crafting patterns only where the block is made straight from Framed Blocks (or by CF2, CF3, CF12, CF25); pairs such as Stairs and
  Vertical Stairs turn into each other 1 to 1; every other shape is made in the Framing Saw only. Trapdoor: 6 Framed Blocks -> 2.
- The saw gives as much as today, or as Copycats+ gives per zinc for shapes only it has. For slabs, bouncy and glowing cubes that equals crafting.
- A second piece on the slanted side fills the block; on the flat side it makes the inverted form.
- Where two pieces can make more than one double block, the way the second piece is placed decides (half slope: onto the
  opposite half gives the Double Half Slope, onto the side half the Divided Slope).
- Recipe method stays as B111 and B112 of the build plan (crafting patterns for standard shapes, the Framing Saw for all).
- The Framed Hammer, Wrench and Screwdriver are dropped. Sneak and
  right-click with the Create wrench still picks the block up. The Framed Wrench's
  left-click modes go to the Create wrench, the Framed Hammer's to the Engineer's Hammer.
- CF47: the wooden, stone, light, heavy and obsidian plates already look like this today, so nothing is recolored there. The Stone Button and Large
  Stone Button follow the button rule too. Palettes: the trapdoor of each metal for its door and trapdoor (the doors have black hinges).
- CF46: "horizontal, then vertical" puts Horizontal Pane before Pane and Horizontal Half Layer before Vertical Half Layer.
- CF48: the Key does nothing on shapes that never change with their neighbors.

## Jar findings (step 2, 2026-12-27)

Read from the code of FramedBlocks 6.8.6, Copycats+ 2.2.2 and Create 0.5.1.i, the pieces also from a headless run. Nothing was tested in game.

- **Doubles:** 38 exist, not 34, and every one can be made by placement. Only straight stairs take a second piece. FramedBlocks stacks only
  slab on slab and panel on panel by itself; the rest is new code. Where the first piece is a copycat, its inner block must be carried over.
- **Two results from the same pieces:** Step + Step, Half Slope, Slope Slab, Slope Panel, and flat inner + flat corner. The clicked side decides.
- **Framing Saw:** `FramingSawRecipeSerializer.findResultType` refuses results that are not FramedBlocks blocks. A small mixin is needed there
  and in the recipe sorting; menu, screen and JEI page need nothing.
- **Wood on copycat shapes:** every empty copycat draws `create:block/copycat_base`; one model override to the framed block texture changes all, no
  art copied. Item icons: own models that take the copycat model as parent and replace its textures. The slope icons need another model.
- **Resource pack "Copycat Framed Block"** must be off, else framed wood turns to zinc.
- **Lost on conversion:** the alternate skin of the Framed Cube. The locked shape of fence, pane, stairs and wall can be kept, since the Key will work
  on the copycat blocks too (CF48).
- **Rust stages (Immersive Weathering):** wax only stops rusting; no stage opens by hand. Waxed iron: as an iron door. Exposed and weathered: close 0.5
  and 1 second after the signal ends; a signal that returns before that can leave the door closed while powered. Rusted: each new signal flips it.
- **Tall framed doors (Dramatic Doors 3.2.7):** hold a block in each of the 3 parts, open like the normal framed doors (wood by hand, iron by redstone
  only), and use the same model code. Two differences: placed with a block in the other hand, only the lower 2 parts are filled, and
  the FramedBlocks preview misses the top part. The mod ships names and icons for short framed doors but no such blocks.
- **Framed Gate (not the fence gate; dropped, CF50):** a door one block high and 3 pixels thick at the edge of its block. It stands on the side nearest to you, turns
  on a left or right hinge (by its neighbors, else by where you click) and swings by 90 degrees. The wooden one opens by hand or redstone, the iron
  one by redstone only. It needs no floor, opens alone, holds no water, and is broken by pistons. Villagers do not open it.
- **Short door (Dramatic Doors):** same size and opening. It opens together with a matching door beside it, lies flat against a wall it is placed
  on, holds water, is opened by villagers (wood), and can be pushed by pistons, since its method against that does not take effect in the jar.
- **Flowing water through partial blocks:** no mod in the pack does it. All 427 jars, nested ones included, were searched for code that changes how
  fluids flow; what exists covers water wheels, thin ice, worldgen, own fluids and similar. Vanilla rule: fences and slabs take a full
  source, flowing water stops at them (stays so, CF51).
- **Outline:** Copycats+ has it on 9 blocks and Create on 2; the lists say where it must be added.

## JEI: what leaves, what stays

[Grid of all items in order](renders/creative_frames/jei_order.png). FramedBlocks, Copycats+, Create's two copycats and the seven headstocks
show 193 items today. 35 leave: 23 framed items whose shape the copycat block takes over, 2 gates (CF50), 7 copycat items whose framed version stays
(CF27), 3 tools. 27 are new: 24 blocks, the Horizontal Layer item, and the two tall framed doors, counted here because they move over from
Dramatic Doors. Result: 185 items in 179 list rows. Hidden items keep working until converted.

The three items that stay (read from the code):

| Item | Use today | After the merge |
|---|---|---|
| Framed Blueprint | Sneak and right-click a framed block copies its type, inner block, glow, walk-through and reinforcement; right-click places a copy and takes every part from the inventory; sneak and right-click in the air clears it. No fluids inside, does not copy the direction | all framed blocks (CF48) |
| Framed Key | Right-click locks the shape of a fence, wall, pane, stairs, vertical stairs or lattice, so new neighbors no longer change it; again unlocks | those shapes, copycat ones too, and bars (CF48) |
| Framed Reinforcement | Right-click uses one up: the block resists explosions like obsidian and does not burn; a pickaxe that can mine obsidian takes it off again | all framed blocks (CF48) |

## Order

| Step | Work | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | Previews for CF9: palette swaps outside the shipped assets, sheet for the listed shapes | agent | wood preview 2026-12-27; recolor dropped (CF21) | not run | none |
| 2 | Block list: one line per final block (name, source shape, inputs, orientations, recipe, JEI place), with the CF3 list | agent / owner | lists written 2026-12-27, changed 2026-12-28 | not run | JEI order approved 2026-12-28 (CF53); owner go for step 3 |
| 3 | Mod: blocks, stacking, conversion of placed blocks and stacks, tools, placement preview, Schematicannon | agent | no | not run | step 2 approval |
| 4 | Textures, names, recipes, tooltips (tool guide, CF23), loading tip, JEI order | agent | no | not run | step 3 |
| 5 | Tests, writeup, changelog | agent | no | not run | step 4 |

Trapdoor in a panel (CF11): its own row, built after step 3.

## Execution prompt (step 2)

```text
Start the Creative Frames work in this repo: step 2 of feature_writeup/plan_creative_frames.md, the block list. Do not build
the mod yet.

Read first: CLAUDE.md; the plan (rulings CF1 to CF25 win over B110 to B112 of plan_1.4.0_build.md and over the older block
map); feature_writeup/todo/build_1_4_0/step6b_design.md (conversion mechanics; its block mapping is superseded);
feature_writeup/investigations_1.4.0/copycat_framed_map.md and .csv (jar facts; verdicts superseded); the sheets the plan
links.

Deliver feature_writeup/creative_frames_blocks.csv, one row per final block: name (CF7 words), survivor id, ids it replaces,
shape and texture source, orientations, inputs (materials held; byte noted), how a double is stacked (both pieces), recipe
(crafting pattern or Framing Saw, ingredients, output count), JEI position (CF14: simple to complex, families together),
new code needed (Schematicannon, outline, stacking, tools), tooltip facts (CF10), open question. Plus a second list: modded
pressure plates, buttons, doors and trapdoors with their own behavior (CF2, CF3), read from kubejs/exported/.

Check against the jars instead of assuming: that each double in CF20 can be made by placement; where CF9 (framed shapes when
possible) and CF18 (copycat block survives) would look different in game; how framed textures can be put on copycat models
without copying Copycats+ art (CF17, CF21); whether the Framing Saw can output another mod's block (not verified).

Rules: FramedBlocks is LGPL v3; Copycats+ is all rights reserved, so copy none of its code or art. Textures follow the
CLAUDE.md texture rule. Offline renders use texturetools/core/iso.py, which is uncommitted and belongs to the owner's tool
work: do not commit it. Declare session_role plan. Another session ("*Plan 1.4.0 build") edits plan_1.4.0_build.md and
todo.csv: ask it before writing either, and before declaring impl later.

Finish by linking the two lists in a reply, asking the owner the open questions (skill intake), recording the answers in the
plan, and committing your own files by path (push to agent_staging). Stop there for approval of the list before step 3.
```
