# Creative Frames plan (2026-12-27)

**Type:** plan ([layout.md](todo/layout.md) type b). The mod that merges FramedBlocks and Create copycats. Open decisions:
[plan_creative_frames_decisions.md](plan_creative_frames_decisions.md) (none open). Block map:
[copycat_framed_map.md](investigations_1.4.0/copycat_framed_map.md). Sheets:
[overlap](renders/investigations_1.4.0/copycat_framed_iso_1_overlap.png),
[framed slopes](renders/investigations_1.4.0/copycat_framed_iso_2_framed_slopes.png),
[framed other](renders/investigations_1.4.0/copycat_framed_iso_3_framed_other.png),
[double blocks](renders/investigations_1.4.0/copycat_framed_iso_4_doubles.png). Conversion mechanics (mapping superseded):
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

## Earlier rulings this replaces

| Earlier | Replaced by |
|---|---|
| B110: copycat blocks stay, framed twins are dropped | Stands (CF18), inside the new mod |
| Map section 8: elevated slope slab taken over by the copycat slope layer | CF13: both stay |
| Map: divided slab and divided panels taken over by the three half layers | CF8: all stay |
| B111: rotating stays on the Framed Wrench; wrench takes the block out "Same as copycats" | CF23: Create wrench rotates, Engineer's Hammer removes |

## Agent defaults, unconfirmed

- CF6 pairs: horizontal layer is a new item; the copycat layer can already face sideways, so no new shape is needed.
- Where two pieces can make more than one double block, the way the second piece is placed decides (half slope: onto the
  opposite half gives the Double Half Slope, onto the side half the Divided Slope).
- Recipe method stays as B111 and B112 of the build plan (crafting patterns for standard shapes, the Framing Saw for all).
- The Framed Hammer, Wrench and Screwdriver are dropped; the Framed Key and Blueprint are not part of the merge. Sneak and
  right-click with the Create wrench still picks the block up. The Framed Wrench's special modes move with rotation.
- Modded buttons, doors and trapdoors with their own behavior (CF3): the build lists them from the dump for the owner
  before making any.

## Order

| Step | Work | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | Previews for CF9: palette swaps outside the shipped assets, sheet for the listed shapes | agent | wood preview 2026-12-27; recolor dropped (CF21) | not run | none |
| 2 | Block list: one line per final block (name, source shape, inputs, orientations, recipe, JEI place), with the CF3 list | agent / owner | no | not run | step 1 |
| 3 | Mod: blocks, stacking, conversion of placed blocks and stacks, tools, placement preview, Schematicannon | agent | no | not run | step 2 |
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
