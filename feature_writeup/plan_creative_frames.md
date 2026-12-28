# Creative Frames plan (2026-12-27)

**Type:** plan ([layout.md](todo/layout.md) type b). The mod that merges FramedBlocks and Create copycats. Open decisions:
[plan_creative_frames_decisions.md](plan_creative_frames_decisions.md) (none open; D13 to D27 are CF64 to CF78, later rulings run to CF90). Block lists (step 2):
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

Extends rulings B102 and B110 to B112 of [plan_1.4.0_build.md](plan_1.4.0_build.md) (step 6b). Steps 1 to 5 are built and tested; step 6 is [written down only](#next-steps-step-6).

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
| CF54 | "build a plan and prompt to execute the rest of the creative frames plan, put the prompt in the plan, and pin the plan as a high priority 1.4.0 item" | Steps 3 to 5 have a [build plan](#build-plan-steps-3-to-5) and a [prompt](#execution-prompt-steps-3-to-5); row `decor-and-framed-blocks #16` is high priority, version 1.4.0 | 2026-12-28 | chat |
| CF55 | "Always drop both" | Every framed block, copycat shapes included, drops itself and its inner block whatever tool breaks it | 2026-12-28 | AskUserQuestion |
| CF56 | "All burn like the inner block" | Copycat shapes burn like their inner block, as FramedBlocks blocks do today; Framed Reinforcement protects | 2026-12-28 | AskUserQuestion |
| CF57 | "Remove the zip" | The resource pack "Copycat Framed Block" leaves the pack, so the next update removes it for every player; the backup in `configs_edited/resourcepacks` stays | 2026-12-28 | AskUserQuestion |
| CF58 | "drop outline tints on special framed blocks, like sticky, target, pressure plates and doors" | Filled special blocks show only their inner block, no colored marks. Changes the button part of CF47 (metal corner posts on filled buttons). The empty look: D13 | 2026-12-28 | chat |
| CF59 | "all framed blocks (meaning from framed and copycat mods) should accept fluids ... if they dont" | Every framed and copycat shape takes a fluid. What it costs: D14 | 2026-12-28 | chat |
| CF60 | "... and transparent blocks if they dont" | Every framed and copycat shape takes see-through full blocks | 2026-12-28 | chat |
| CF61 | "all the blocks should use Creative Frames as the display mod name" | All blocks of the set, also those with a Create, Dramatic Doors or Railways id | 2026-12-28 | chat |
| CF62 | "define any other restrictions between the copycat and frames block types for me to address if they need to be expanded or accepted" | Listed as D15 to D27; only what the owner expands is built | 2026-12-28 | chat |
| CF63 | "write these notes up for the next steps of the framed plan, not executed now" | Step 6 waits for the owner's go | 2026-12-28 | chat |
| CF64 | "Only filled ones" (D13) | Filled blocks lose their marks; the empty look of CF47 stays | 2026-12-28 | AskUserQuestion |
| CF65 | "costs a bucket, disable collision on framed blocks or block sections filled with water (and disable any interactions, like pressure plates, button, bouncy and redtsone blocks)"; "only water and lava for now, it acts" (D14) | Filling empties the bucket, an empty bucket takes the fluid back, breaking loses it. Water or lava inside: that block or part is walk-through, its function is off, and the fluid acts on whoever is in it. Other fluids are a look only: solid, function on | 2026-12-28 | AskUserQuestion |
| CF66 | "expand, blueprint and schematicannon consume fluid in buckets and return empty buckets for fluids in frames" (D15) | As written | 2026-12-28 | AskUserQuestion |
| CF67 | "Expand" (D16) | Metal doors, trapdoors and buttons, all plates and the bars take the real block of their type and look like it | 2026-12-28 | AskUserQuestion |
| CF68 | "One shared list" (D17) | Barrels, pistons and full climbable blocks go into every shape; other blocks that store data stay out | 2026-12-28 | AskUserQuestion |
| CF69 | "Accept" (D18) | Blocks that are not full stay out, apart from CF67 | 2026-12-28 | AskUserQuestion |
| CF70 | "Expand" (D19) | A solid block inside a full copycat shape stops light | 2026-12-28 | AskUserQuestion |
| CF71 | "As normal blocks" (D20) | Mobs spawn on copycat shapes as on framed ones and normal blocks | 2026-12-28 | AskUserQuestion |
| CF72 | "As the inner block" (D21) | Every shape is mined as fast as the block inside it. Drops stay as in CF55 | 2026-12-28 | AskUserQuestion |
| CF73 | "enchanting power is roughly tied to the overall block size (wthit needs an enchantment power tooltip), so slabs are half and steps are 1/4, etc, tiny blocks dont give any epower. soft landing only applies on the top face. map color shows the top/majority/oldest inserted block in that order. only beacon beams passing through an entire face of the same color glass vertically or horizontally tints or colors it, passing through partial faces does nothing" (D22) | All four effects on both kinds, with these rules | 2026-12-28 | AskUserQuestion |
| CF74 | "All as wood" (D23) | Every dropped framed or copycat item floats and burns | 2026-12-28 | AskUserQuestion |
| CF75 | "Expand" (D24) | Slope Layer is solid as high as it is drawn (replaces the 3f default) | 2026-12-28 | AskUserQuestion |
| CF76 | "2nd block of the same kind is always free for framed and copycat, including bytes. breaking drops 1 of each input block type, which sould be everything input" (D25) | One of each kind of inner block pays for all parts of a block; breaking gives one of each kind back | 2026-12-28 | AskUserQuestion |
| CF77 | "Expand" (D26) | Doors, buttons and fence gates can be waterlogged | 2026-12-28 | AskUserQuestion |
| CF78 | "Refusal message, Click again to turn, Joined texture switch, Reinforcement look, add loading tips and tooltips for all of these features" (D27) | All four on both kinds; tooltips and loading tips for all of step 6 | 2026-12-28 | AskUserQuestion |
| CF79 | "put this in 1.4.1+" | Step 6 (rows `decor-and-framed-blocks #18` to `#25`) is for 1.4.1 or later; steps 1 to 5 stay in 1.4.0 | 2026-12-28 | chat |
| CF80 | "move these and all frames plans in to a frames update plan"; light fix: "Keep in 1.4.1+" | Step 6 is keyed `frames` in [plan_update_frames.md](plan_update_frames.md) (replaces the 1.4.1+ of CF79); the light fix (CF70) stays with it, so 1.4.0 ships without it | 2026-12-28 | AskUserQuestion |
| CF81 | "layer and horizontal layer should be distinct blocks that dont place as each other, one acts as a normal layer that can also be placed upside down, and the other extends out from a horizontal block face into a full block" | Two blocks. Layer: floor or ceiling. Horizontal Layer: from a wall face, up to a full block. Neither adds to the other, each drops itself (replaces the 3e default and the Layer part of CF30) | 2026-12-28 | AskUserQuestion |
| CF82 | "key message should be 'this block doesnt change shape with its neighbors', successful locking/unlocking shows 'this blocks shape is locked/unlocked'" | Messages: "This block doesn't change shape with its neighbors", "This block's shape is locked", "This block's shape is unlocked" | 2026-12-28 | AskUserQuestion |
| CF83 | "standard items in item frames, standard armor on armor stands etc can be requested and stored in a schematic, and saving a schematic on items like named swords and started maps will strip nbt ... dont bother with niche or admin things like signs with click actions" | A framed item frame saves its item without data and the Schematicannon requests the plain item (today it prints empty). Sign click actions stay as they are | 2026-12-28 | AskUserQuestion |
| CF84 | "non right angle regular shaped frames dont support liquids, blacklist torches chests rails cogs ladders fences gates" | Fluids only go into right-angle shapes; none into slopes and other slanted shapes, torches, chests, rails, cogwheels, ladders, fences and gates (narrows CF59). Other exclusions: open | 2026-12-28 | AskUserQuestion |
| CF85 | "buttons/pressureplates/largebuttons accept fluid but dont function, doors accept fluid and function (still no collision)" | Buttons and plates with a fluid do not work; doors with one still open and close, without collision (changes CF65 for doors) | 2026-12-28 | AskUserQuestion |
| CF86 | "allow swapping between framed and copycat door style with the screwdriver or another input" | A filled door switches between the two looks with the Engineer's Screwdriver. Agent defaults, unconfirmed: metal and short doors start in the framed look, the input is a plain right-click on the door (sneak keeps the texture turn), saved per door, both halves together | 2026-12-28 | chat |
| CF87 | "Secret storage, flower pot, sign, lever, shaft, fluid pipe, bars, panes Target, bouncy cube and redstone block  should not accept fluids" | No fluids in these, beside the ones of CF84. Item frames, the collapsible block, lattices, walls, posts, box, catwalk, headstocks, the one-way window and the ghost block take them. Agent default, unconfirmed: trapdoors behave as doors (CF85) | 2026-12-28 | chat |
| CF88 | "keep all the headstocks. refuesed second piece sounds good. nether lock behavior approved. large old stacks sounds good." | All 7 headstock styles stay; the refused second piece, the netherite lock and the large old stacks stay as built | 2026-12-28 | chat |
| CF89 | "do no converstions as today" | Conversion stays as built: blocks the set does not replace are never touched and keep their names | 2026-12-28 | chat |
| CF90 | "all this goes into the frame update" | Rows `decor-and-framed-blocks #26` to `#29` are keyed `frames`; 1.4.0 does not change | 2026-12-28 | chat |

## Earlier rulings this replaces

| Earlier | Replaced by |
|---|---|
| B110: copycat blocks stay, framed twins are dropped | Stands (CF18), inside the new mod |
| Map section 8: elevated slope slab taken over by the copycat slope layer | CF13: both stay |
| Map: divided slab and divided panels taken over by the three half layers | CF8: all stay |
| B111: rotating stays on the Framed Wrench; wrench takes the block out "Same as copycats" | CF23: Create wrench rotates, Engineer's Hammer removes |

## Agent defaults, unconfirmed

The main ones were listed to the owner on 2026-12-28; the owner answered with the go for a build plan (CF54) and no objection.

- CF19: now that both show in JEI (CF44), they are Divided Vertical Slab (Horizontal) and (Vertical), the endings FramedBlocks uses.
- CF44: double items keep today's recipes (their two pieces, or the Framing Saw) and drop themselves when broken.
- Crafting patterns only where the block is made straight from Framed Blocks (or by CF2, CF3, CF12, CF25); pairs such as Stairs and
  Vertical Stairs turn into each other 1 to 1; every other shape is made in the Framing Saw only. Trapdoor: 6 Framed Slabs -> 1 (6 Framed Blocks in that shape are the Wall).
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
- 3b: conversion of blocks and stacks is off in the code (`Conversion.READY`) until step 3f has plant support and slope collision; step 3f turned it on (2026-12-28).
  A jar with it on goes into `mods/` only after the scratch runs of 5b passed.
- 3b: a structure with several palettes keeps its old blocks, which convert once placed. Files on disk are never rewritten.
- 3b: old stacks with a `BlockStateTag`, and filled door stacks, stay as they are.
- 3c: the tool clicks run after FTB Chunks' claim check (priority HIGH, registered last), not at HIGHEST, which would work inside claims.
- 3c: the wrench turns a copycat shape around the clicked side, else around the next axis that changes it, and its inner blocks turn along. It never
  makes another block of it (Stairs do not become Vertical Stairs). Fence, wall and pane turn only when locked. Shafts, cogwheels and pipes keep
  Create's own wrench use, now without losing the inner block.
- 3c: the hammer leaves a fluid inside a framed block to the bucket. On a collapsible block it collapses; the split line is the wrench's.
- 3c: glowstone dust makes copycat shapes glow, as it does framed ones. A reinforced copycat shape looks no different.
- 3c: a Blueprint copy of a shape made of parts (slab, board, byte, half layers) keeps the exact place of its parts; other shapes turn as placed.
- 3d: which double block results is decided by the clicked spot (the new piece has to fill it), then by the way the player stands. Only the
  clicked block takes a second piece; sneaking places the new block next to it.
- 3d: a second piece is refused with a message when the inner block of the placed one cannot move into a framed block without loss (it has
  no own item, or framed blocks do not take it). A block in the other hand is not applied to the new piece.
- 3d: FramedBlocks draws the notch of a sideways inner prism on one side and has it in the click box on the other; the box is corrected.
- 3e: a late closing iron door or trapdoor follows the signal at the moment its delay ends, so it never stays shut while powered. A tooth one closes
  by itself only when open and unpowered.
- 3e: a click with any Supplementaries key locks an unlocked netherite door or trapdoor to that key; sneak-click with the matching key unlocks it. An
  unlocked one opens by hand, also without Supplementaries.
- 3e: two metal doors side by side open together through Quark, as all doors do. Villagers open and close the Short Framed Door, not the iron one.
- 3e: the Layer and the Horizontal Layer make the same block, so each adds to any layer; a broken one drops the Layer. The Layer goes on floors and
  ceilings, the Horizontal Layer on walls.
- 3e: a Blueprint copy of a door costs the inner blocks of every part and never copies the lock.
- 3f: a click with the same item on a placed block goes on with its row (Create's placement help, its range setting, sneaking places next to it) for the
  33 rows of the list and copycat stairs. A row runs along the axis on which the shape does not change; full blocks, fences, walls, panes and shapes
  that grow by parts or layers only get the preview, since a click on them already does something else or the same.
- 3f: only one preview shows: the second piece of a double block, else the next block of a row, else the block itself. Copycat blocks use
  FramedBlocks' preview, which its setting `showGhostBlocks` turns off.
- 3f: the Schematicannon prints the inner blocks of all door parts by the lowest part, and a tall framed door as one door. A framed item frame
  stays empty when its item carries data (a map, a filled bag), a sign loses lines with a click action, chests come out empty.
- 3f: half shapes go on in a row one block further, so their gaps repeat. A row of sloped stairs runs across the way they face.
- 3f: a dropped stack of more than 32 double blocks, and one in a cart or chest boat without free slots, stays old; it changes in the inventory of the
  player who takes it. Blueprints written before the update that hold a replaced block have to be copied again.
- 4a: the Framed Trapdoor takes 6 Framed Slabs, as today. No recipe takes zinc; every framed block comes from the Framed Block.
- 4a: double blocks that needed the Framed Hammer use the same pattern without it. The Framed Wrench's rotation recipes are gone.
- 4a: a waxed Iron Door or Trapdoor also makes the framed iron one.
- 4a: the saw makes the plain Framed Headstock; the 6 other styles only go in, at the same value. The 23 old shapes still go in at their old value.
- 4a: with the switch `sawRecipe` off, the script leaves out what FramedBlocks' own saw refuses and logs one warning. Both saw switches have to be the
  same on server and client. A saw recipe takes 3 extra items at most.
- 4b: the corner shapes of Vertical Stairs keep the copycat shape with the framed texture while empty (FramedBlocks has no equal shape). A filled metal
  button shows four corner posts in its metal. Metal and short doors keep FramedBlocks' look when filled; tall doors keep Dramatic Doors' icons.
- 4b: the zinc resource pack (CF57) was moved to `jar_archive/removed/`; `options.txt` still names it, which the game ignores.
- 4c: the 7 headstocks are "Framed Headstock (style)". Hidden old items keep their old names, so a block that stayed old can be told apart.
- 4c: Copycats+' "Hold Shift" lines stay, reworded. The Schematicannon line stands on the Framed Block and in a loading tip only.
- 4c: the new blocks count as wood when dropped (they float and burn), as FramedBlocks' do; copycat shapes stay metal, as before.
- 5b: a hand counts as the right tool for every framed block, so the look-at tooltip shows a check mark; breaking copycat shapes by hand is about
  three times as fast as before, like the other framed shapes.
- 4d: the shown list and the hidden items come from the block table (`tools/gen_frame_jei.py`). Old items hide whenever the mod is there, also with
  the conversion switched off.
- 3f: Slope Layer keeps Copycats+' half-high collision: CF31 names only Slope and Vertical Slope.
- 3f: plants stand on a full side of a copycat block whose inner blocks there are in FramedBlocks' soil tag.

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

Steps 3 to 5 are high priority for 1.4.0 (owner, 2026-12-28), row `decor-and-framed-blocks #16`. Do them in this order: each step uses the
one before. They finish before steps 7 (JEI order), 9 (runs) and 10 (hand-over) of [plan_1.4.0_build.md](plan_1.4.0_build.md); that session holds those steps until its row 6b says done.

| Step | Work | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | Previews for CF9 and CF47 | agent | done 2026-12-28 | not run | none |
| 2 | Block lists and JEI order | agent / owner | done 2026-12-28 | not run | none |
| 3a | Mod skeleton, block table, registry, switches | agent | done 2026-12-28 | not run | none |
| 3b | Extra data on copycat blocks; conversion of placed blocks, stacks, contraptions, schematics | agent | done 2026-12-28, switched off until 3f (`Conversion.READY`) | headless, 5b runs | none |
| 3c | Tools: Create wrench, Engineer's Hammer, Engineer's Screwdriver, Key, Reinforcement, Blueprint | agent | done 2026-12-28 | headless, 5b runs | 3b |
| 3d | Stacking: 38 double blocks by placement | agent | done 2026-12-28 | headless, 5b runs | 3b |
| 3e | New blocks: 24, the Horizontal Layer item, the tall door fixes | agent | done 2026-12-28, models follow in 4b | headless, 5b runs | 3b |
| 3f | Placement outline, Schematicannon, slope collision, rails on slopes | agent | done 2026-12-28 | headless, 5b runs | 3d, 3e |
| 4a | Framing Saw change, recipes | agent | done 2026-12-28 | headless, 5b runs | 3e |
| 4b | Textures, models, item icons | agent | done 2026-12-28 | headless, 5b runs | 3e |
| 4c | Names, tooltips, tool guide, loading tip | agent | done 2026-12-28 | headless, 5b runs | 3c, 3e |
| 4d | JEI: hidden items, order; old recipes off | agent | done 2026-12-28 | headless, 5b runs | 4a |
| 5a | Headless checks complete, `check_all` | agent | done 2026-12-28 | headless | 4d |
| 5b | Server run, then client run, fix and rerun | agent | done 2026-12-28 | FRM-01 to FRM-18, FRM-20 to FRM-25 pass | 5a, no other run |
| 5c | Writeup, test list, user checks, changelog bullet, hand-over | agent | done 2026-12-28 | owner checks FRM-31 to FRM-40 open | 5b |
| 6a | No marks on filled special blocks: `decor-and-framed-blocks #18` | agent | no | not run | owner's go |
| 6b | Fluids and see-through blocks, one list of allowed blocks: `decor-and-framed-blocks #19` | agent | no | not run | owner's go |
| 6c | Mod name: `decor-and-framed-blocks #20` | agent | no | not run | owner's go |
| 6d | Water and lava inside act: `decor-and-framed-blocks #22` | agent | no | not run | owner's go; 6b |
| 6e | Matching real blocks inside: `decor-and-framed-blocks #23` | agent | no | not run | owner's go; 6b |
| 6f | Shared rules: `decor-and-framed-blocks #21` | agent | no | not run | owner's go; 6b |
| 6g | Waterlogged doors, buttons, gates: `decor-and-framed-blocks #24` | agent | no | not run | owner's go |
| 6h | Tooltips, loading tips, enchanting power line: `decor-and-framed-blocks #25` | agent | no | not run | owner's go; 6a to 6g |
| 6i | Two separate layers: `decor-and-framed-blocks #26` | agent | no | not run | owner's go |
| 6j | Framed Key messages: `decor-and-framed-blocks #27` | agent | no | not run | owner's go |
| 6k | Item data stripped in schematics: `decor-and-framed-blocks #28` | agent | no | not run | owner's go |
| 6l | Door look switch: `decor-and-framed-blocks #29` | agent | no | not run | owner's go |

Trapdoor in a panel (CF11, CF32): row `decor-and-framed-blocks #17`, tested in 5b; code only for trapdoors the panel refuses.

## Build plan (steps 3 to 5)

The CSV lists are the source from now on: the script that wrote them is gone, so change a row by hand and keep the pair column right. A
column `new_code` names what each block needs. Everything below was read from code, not run. The premises were checked on 2026-12-28:
[step6b_premises.md](todo/build_1_4_0/step6b_premises.md) holds the corrections, the conversion table, the hooks and the loss risks, and is right where it differs from this section.

### 3a Skeleton

- `development/creativeFrames`, id `creativeframes`, package `com.SaintAlfonzo.creativeframes`, GPL-3.0-only. Model: `development/creativePaths`
  (`ce.forge-mod`, `settings.gradle`, `IN_TREE_MODS` in `tools/build_deploy.py`), the sides row as in skill `add-mod`.
- Needs `framedblocks` [6.8.6,6.9), `copycats` [2.2.2+mc.1.19.2-forge,2.3), `create`, `creativecommon`, `creativecompat`. Optional: `dramaticdoors`,
  `railways`, `supplementaries`, `immersive_weathering`, `upgrade_aquatic`, `quark`, `everythingcopper`, `gates`, `metalfences`.
- Compile jars: most are in `development/creativeCommon/libs`; Dramatic Doors is missing there (add its row to `build_jars.csv`).
- A mixin plugin with one switch per mixin and version ranges, as `CompatMixinPlugin`. With a switch off, the old behavior is back.
- A small tool turns `creative_frames_blocks.csv` into a JSON in the jar (old id, new id, kind, pieces, group order) and a `check_all` entry fails
  when the two differ. Code, JEI order and hiding read that JSON, so ids are written once.

### 3b Data and conversion

- Copycat blocks need four more values: reinforced, glow, walk-through, locked shape. Store them beside the block entity data and sync them.
- Conversion follows [step6b_design.md](todo/build_1_4_0/step6b_design.md) sections 1 to 5: one pure function (old state, old data) -> (new state, new data) or
  "leave", tested without the game. It reads raw NBT, writes the item as well as the block for copycats, and picks the slot of the part that exists.
- **Nothing is lost:** if the target cannot hold something (a fluid inside, an inner block the copycat refuses), the old block stays and is counted
  in the log. Old ids stay registered, never go under `replaces`, and never get an `ItemMerges` entry that drops their data.
- Order: chunk load first (the event `ItemMerges` uses; check thread and that the tag is the one read later), then stacks (`BlockEntityTag`, count
  factor for a double slab), then contraptions and structure templates. Pressed buttons and plates convert only at rest.
- State maps that need care: upright framed slopes -> Vertical Slope; `framed_vertical_half_slope` -> Half Slope; gates -> short doors (values are the same);
  copycat plates, stone button, iron door and iron trapdoor -> the framed ones (CF27), the opposite direction of the rest.

### 3c Tools (CF23, CF48)

- Create wrench rotates, sneak and right-click still picks up. Engineer's Hammer takes the inner block out. Engineer's Screwdriver turns the texture.
- Left-click modes of the framed tools move over: hammer modes (water in plates, collapsible split line, item frame background, prism offset) to the
  Engineer's Hammer; wrench modes (see-through side, sloped face direction) to the Create wrench. FramedBlocks' hint texts name the old tools: change them.
- Key: fence, wall, pane, bars, stairs, vertical stairs, lattice. Reinforcement: every block; explosion, fire and mob griefing as in `FramedBlockEntity`.
  Blueprint: copycat blocks need a copy behavior for one slot, for several slots and for layers (one item per layer).

### 3d Stacking (CF20, CF44)

- `AbstractFramedDoubleBlock.getStatePair` gives the two pieces of every double state: build the reverse map from it at start, do not write 38 cases.
- Second piece on the slanted side fills the block, on the flat side it makes the inverted form. A copycat first piece carries its inner block over.
- Only straight stairs take a second piece. Slab on slab stays Copycats+ behavior.

### 3e New blocks (CF28, CF33 to CF37, CF47, CF49, CF50)

- Behavior per block: `tooltip` column and [creative_frames_special_blocks.csv](creative_frames_special_blocks.csv). Write it from the behavior; FramedBlocks (LGPL) classes may be
  extended, Copycats+ (all rights reserved) classes called or extended but never copied.
- Late closing iron doors: a signal that returns before the delay ends must not leave the door shut while powered (the original does).
- Tall framed doors: `TallForgeFramedDoorBlock.setPlacedBy` fills two of three parts, `TallDoorGhostRenderBehaviour` draws two of three; fix both.

### 3f Placement, printing, shape

- Outline: Copycats+ has it on 9 blocks and Create on 2 (`PlacementHelpers.register`); add it as the `new_code` column says.
- Schematicannon: `FramedBlocksInSchematics` is not needed; use Create's `ItemRequirement`. Chest, secret storage, item frames, target, collapsible block, sign
  and flower pot lose data today: the column says what.
- Slope and Vertical Slope collide as high as they are drawn (CF31); their rail slopes keep working.

### 4 Recipes, look, text, JEI

- **Saw:** `FramingSawRecipeSerializer.findResultType` refuses blocks of other mods; one mixin there and in the sorting. Recipes through `global.NCH`, ids
  in the dicts (Creative Common rebuild: one, together with what the 1.4.0 build still needs there).
- **Textures:** only the runs in the table below. Each output gets a `sources.csv` row with the full arguments, in the same session.

| Output | Source | Palette |
|---|---|---|
| Metal behind the frame, 8 doors and trapdoors | `minecraft:block/iron_block` | trapdoor texture of that metal |
| Frame of the iron, gold, exposed, weathered and oxidized copper button | `framedblocks:block/framed_block` | `minecraft:block/iron_block`; the Gold Trapdoor; `minecraft:block/<stage>_copper` |
| Frame of the Stone and Large Stone Button | `framedblocks:block/framed_block` | `minecraft:block/stone` |

  Default mode of `palette_swap.py`, as in the [approved preview](renders/creative_frames/new_block_recolor.png). The preview's gold button used the gold
  trapdoor palette too.
- **Models:** `create:block/copycat_base` is overridden once to the framed block texture. The 11 "framed while empty" blocks draw the FramedBlocks
  model until filled. Forge serves only the first jar's copy of a shared asset: put the override where the pack wins. The resource pack
  "Copycat Framed Block" leaves the pack (CF57).
- **Tooltips:** `tooltip` column on every block; behavior lines on the original blocks marked `yes` in the special list; tool guide on the Framed Block
  and on the three tools; tooltips for Blueprint, Key, Reinforcement; one loading tip; tip CT-154 rewritten.
- **JEI:** the order of the CSV as a custom list in `building_sets`; hide the 35 old items; both double and single items as listed.

### 5 Checks

- Headless: conversion per pair and every "leave" case, old NBT keys, stack counts, the reverse pair map against all states, CSV against the
  registry, a recipe for every visible item, no recipe that gives a hidden one.
- Server run: old world with every old block, filled, in chunks, chests, a contraption and a schematic; count of inner blocks before and after must match.
  Then stacking, tools, doors and buttons timing, saw, Schematicannon print, panel with every trapdoor (`#17`).
- Client run: grid shots of all blocks empty and filled, tall door, new buttons, JEI order against [the grid](renders/creative_frames/jei_order.png), tooltips.
  No look at motion or field of view: that is the owner's live play.
- Must keep working: walk speed and camo sounds in Creative Atmosphere (`surface/FramedCamo`, `CopycatsPlusCamo`, `CamoSpeed` and two mixins), Creative
  Compat's `FramedFlowerPotUnframedMixin` and WTHIT rows, `kubejs/server_scripts/tags/blocktags.js`.
- Writeup `feature_writeup/creative_frames.md`, tests with prefix `FRM-` (free on 2026-12-28; add it to the index), one changelog bullet.

### Safe defaults for open points

An agent that meets an open point takes the default, writes it under "Agent defaults" and goes on. Never take one that can lose a block or item.

| Point | Default |
|---|---|
| Conversion cannot carry something | old block stays, logged |
| A mixin target differs from this plan | switch off that one feature, log it, go on |
| Contraption or schematic conversion proves unsafe | leave old blocks there; placed blocks and stacks still convert |
| An optional mod is missing | its framed versions are not registered into JEI or recipes, ids stay |

## Next steps (step 6)

**Not started; in the [frames update](plan_update_frames.md) (CF80), waits for the owner's go (CF63).** Everything here was read from the code of FramedBlocks 6.8.6, Copycats+ 2.2.2, Create 0.5.1.i and
the tooltip mods, and from the pictures of the client run. Nothing was tried in game. "Copycat shapes" are the surviving Copycats+, Create and
Railways blocks, "framed shapes" the FramedBlocks ones and the new metal ones; the `shape` column of the block list says which is which.

### 6a No marks on filled special blocks (CF58)

Pictures: [filled](../test_captures/judgement/qrun_r1228_frames_client_res/FRM-21_filled_2b.png),
[empty](../test_captures/judgement/qrun_r1228_frames_client_res/FRM-22_doors_empty.png).

| Block | Mark when filled today | Drawn by |
|---|---|---|
| Bouncy Cube, Redstone Block | green or red corners | `FramedMarkedCubeModel` |
| Target | rings over every face, in a color a dye can change | `FramedTargetModel` |
| Stone, Light Weighted, Heavy Weighted, Obsidian Pressure Plate | corners in the material | `FramedMarkedPressurePlateModel` |
| Stone Button, Large Stone Button | corners in stone | `FramedStoneButtonModel`, `FramedLargeStoneButtonModel` |
| 5 metal buttons | corner posts in the metal | `FrameModels` (ours, step 4b) |
| Metal doors and trapdoors | none: only the empty ones show metal, which stays (CF64) | |

- Build: one client mixin with its own switch that skips the extra quads of the four FramedBlocks models once the block is filled, and the corner part left out in `FrameModels`. No texture changes.
- Agent defaults, unconfirmed: the target's rings go too, since the owner names it; its dye color stays saved but a dye is no longer used up. The
  Glowing Cube keeps drawing its inner block at full brightness, which is not a mark. Torch flames, rails, the lever base and the chest latch are parts of the block and stay.
- Consequence: a filled special block looks like a plain one. The look-at tooltip still names it.
- Test: FRM-21 and FRM-22 again; target hit and dye.

### 6b Fluids and see-through blocks (CF59, CF60, CF65, CF66, CF68, CF69)

| | Framed shapes today | Copycat shapes today |
|---|---|---|
| Fluid | yes, by bucket or any container with 1000 mB; an empty one takes it back | no |
| See-through full block | only those in the tag `framedblocks:frameable` (169 blocks). Of 200 blocks tagged as glass, ice or leaves 33 are refused, without a message: 18 reinforced glasses, 9 windows, `botania:bifrost`, 5 Biomancy membranes. Crystal Clear's glass casings are refused too | yes, every full block |

Counts are from the tag dump. SecurityCraft's glass saves its owner, so it stays refused (CF68).

- **See-through:** framed shapes use the copycat rule: full shape and full collision, no look at solidity (`FramedBlockEntity.isValidBlock`).
- **Fluid in copycat shapes:** stored as the fluid's block state plus a mark in the Forge data (as glow and lock are), without a consumed item.
  FramedBlocks' `FluidModel` gives a full cube with the still texture, which the copycat models can cut like any other block; vanilla has no model for a fluid.
  Shaft, cogwheels, sliding and folding door have renderers of their own and need a look each.
- **Tools:** the hammer leaves a fluid to the bucket, as on framed shapes (3c). Stacking, conversion, the Schematicannon and Blueprint must carry the fluid. The Blueprint takes a filled bucket from the inventory and the Schematicannon from its chests; both give the empty one back (CF66).
- **Old blocks:** those that stayed old because they hold a fluid convert afterwards, so does an inner block refused only for being see-through.
- **Loss risks:** FramedBlocks deletes an inner block its rule refuses when the chunk loads (`FramedBlockEntity.load`). Once the rule is wider, turning its switch
  off would delete every glass casing placed since. The load check therefore stays wide even with the switch off.
- **Check first:** a fluid without a block of its own (Create's teas and potions) may crash the framed code, which sets a level on that block. Both kinds must refuse it.
- Test: each shape with water, lava, a modded fluid, glass, ice, leaves and a window; break, reload, stack, move on a contraption, print.

**Which shapes take a fluid (CF84, CF87; narrows CF59).** None in slopes and other slanted shapes, torches, chests, secret storage, rails, cogwheels, shafts, fluid pipes, ladders,
fences, gates, bars, panes, flower pot, sign, lever, target, bouncy cube or redstone block. Item frames, the collapsible block, lattices, walls, posts, box, catwalk, headstocks,
the one-way window, the ghost block and the other right-angle shapes take one, as do plates, buttons and doors.

### 6c Mod name (CF61)

- Today the name follows the id: "Framed Blocks", "Create: Copycats+", "Create", "Dramatic Doors", "Railways" or "Creative Frames".
- JEI, Mod Name Tooltip and WTHIT's item tooltips ask the item through Forge's `getCreatorModId`; one mixin that answers `creativeframes` for the items of the block table covers them all.
  WTHIT's look-at tooltip reads the block id instead (`BlockProvider`) and needs a second one.
- Not used: the pack's `[mod_names]` list. It renames whole mods, so it cannot reach the 11 blocks from Create, Dramatic Doors and Railways, and the Mods screen would show three mods called Creative Frames.
- Agent defaults, unconfirmed: the Mods screen keeps the real names of FramedBlocks and Copycats+ and their authors. The Framing Saw, Reinforcement, Key and
  Blueprint get the name too. Hidden old items keep theirs, so a block that stayed old can be told apart.
- Check: JEI `@creative frames` finds all, and what `@framedblocks` and `@copycats` still find. Test: FRM-25 and a look-at row.

### 6d Water and lava inside act (CF65)

- Water or lava inside makes the block, or only that part of a block with parts, walk-through. Its outline stays, so a bucket still takes the fluid out and the block can be broken.
- Whoever is inside swims, stops burning and drowns as in water, or burns as in lava. This needs the entity's fluid check to see the drawn shape of the part; the block must not
  report a real fluid to the world, else it flows out to its neighbors.
- Off while filled: plates and buttons (CF85). A pressed or powered one is released first. Doors, and trapdoors like them (agent default, unconfirmed), still open and close by hand or signal and have no collision (CF85).
- Agent defaults, unconfirmed: a filled item frame still opens; the fluid never spreads, sets nothing around it on fire and cannot be pumped; a block with one part of water keeps its other parts solid; plants and torches on a filled block fall off as from any block without a full side. Chests and rails take no fluid (CF84).
  fire and cannot be pumped; a block with one part of water keeps its other parts solid; plants, torches and rails on a filled block fall off as from any block without a full side.
- Loss risk: a torch or rail on the block drops as an item, never vanishes.
- Test: each shape with parts, half water and half stone; a player, a mob, an item and a boat in water and in lava; a door filled while open; a plate filled while pressed.

### 6e Matching real blocks inside (CF67)

- The copycat shapes already do this with a type check per block (`isAcceptedRegardless`). The FramedBlocks models cut full cubes and cannot show a door, so a filled metal door,
  trapdoor, button, plate or bars needs a second model that draws the inner block in the state (facing, hinge, open, pressed) of the outer one.
- `TallDoorModel` in `creativeFrames` already switches between two models that way. FramedBlocks' check on load has to accept these blocks too (see loss risks in 6b).
- The behavior stays that of the framed block: a gold door with an oak door inside opens like a gold door.

### 6f Shared rules

| Rule | What to build | Agent default, unconfirmed |
|---|---|---|
| Allowed blocks (CF68, CF69) | one check for both kinds, with barrels, pistons and full climbable blocks | cauldrons, saplings and the composter stay out: not full |
| Light (CF70) | full copycat shapes stop light while a solid block is inside; relight on filling and emptying, and once for blocks already placed | a glowing one lets light through, as framed ones do |
| Spawning (CF71) | the copycat shapes' fixed "never" goes | an empty block counts as wood; safe copycat floors now need light, so this gets a changelog line |
| Mining (CF72) | framed shapes take the inner block's speed | several inner blocks: the slowest counts; empty: as wood |
| Enchanting power (CF73) | inner block's power times the share of the block the part fills: full 1, slab 1/2, step 1/4 | below 1/4 nothing. Filled copycat panels and slabs give full power today and lose it |
| Soft landing (CF73) | from the inner block at the top face where the entity lands | |
| Map color (CF73) | the block on top, else the one that fills most, else the one put in first | "put in first" is the order of the parts, as no time is saved. Xaero's maps are `decor-and-framed-blocks #2` |
| Beacon (CF73) | tint only when the side the beam enters is a full face of glass of one color; else no effect | sideways beams are Quark's beacon redirection, which is on |
| Dropped items (CF74) | the copycat items join the wood group of item physics | |
| Slope Layer (CF75) | collision as drawn | |
| One pays for all (CF76) | framed double blocks take a second part of the same block for free, as copycat ones do | see below |
| Handling (CF78) | refusal message with a reason, click again to turn, joined texture switch by sneaking with an empty hand, reinforcement shown on empty copycat shapes | the switch on framed shapes is saved per block |

CF76, loss and copy risks: a framed double block placed before this paid for both parts, so it must still give two back; what was paid is saved per part, as Copycats+ does.
The hammer gives a block back only when the last part with that kind is emptied, else take out, fill again and break would copy it.

Middle click is `decor-and-framed-blocks #5`.

The same on both kinds, so not asked: a framed or copycat block never goes into another; a block needs an item of its own; one fire rule,
drops, tools, Key, Reinforcement and glow (steps 3b to 3f).

Different by shape, not by kind, so not asked: the Key only on shapes that change with neighbors; the texture direction of sloped sides, collapsing, prism corners
and the see-through side of the One-Way Window; the cogwheel's wooden rim.

### 6g Waterlogged doors, buttons and gates (CF77)

- The blocks get a `waterlogged` value through a mixin on their state list; blocks saved without it load as dry. Turning the switch off later only dries them.
- Each half of a door holds water on its own. An underwater door no longer keeps an air pocket in its own block; the changelog says so.
- Agent default, unconfirmed: includes the metal, tall, sliding and folding doors and the large buttons. Plates keep the hammer's left click.

### 6h Tooltips and loading tips (CF78)

- Lines go into the `tooltip` column of the block list and through `tools/gen_frame_text.py`; loading tips beside the three of step 4c. Topics: fluids by bucket, water and lava act, matching
  blocks inside, one block pays for all parts, click again to turn, joined texture switch, enchanting power by size, waterlogging.
- The look-at tooltip shows the enchanting power of a block that has any. No mod in the pack does this today; which blocks give power is audited in [enchant_power.md](enchant_power.md).
  Agent default, unconfirmed: it shows on every such block, bookshelves included, not only on framed ones.

### 6i to 6l (CF81 to CF83, CF86)

- **Layers (CF81):** Horizontal Layer becomes a block of its own, on wall faces, up to a full block; the Layer keeps floor and ceiling. Neither adds to the other, each drops
  itself. Wall layers already placed must become the new block with their inner block and layer count kept (loss risk).
- **Key messages (CF82):** "This block's shape is locked", "This block's shape is unlocked", "This block doesn't change shape with its neighbors".
- **Schematics (CF83):** a framed item frame saves its item without data and the Schematicannon asks for the plain item. Sign click actions stay.
- **Door look (CF86):** a filled metal or short door switches between the framed and the copycat look, both halves together, saved per door. Needs the second model, as 6e does.
  Sketch of the two looks (approximate): [filled metal doors](renders/creative_frames/filled_metal_doors.png).

## Execution prompt (steps 3 to 5)

Paste into a new session at any time: it asks the 1.4.0 build session for the go-ahead and waits for it before building. Close the game before it builds. Pasting it also allows the server and client runs of step 5b.

```text
Execute feature_writeup/plan_creative_frames.md, steps 3a to 5c: build the Creative Frames mod. High priority 1.4.0 work, row
decor-and-framed-blocks #16.

Start
1. python3 tools/session_role.py plan. Then message the session "*Plan 1.4.0 build" (ListAgents for the name, SendMessage): say you are the agent
   for this plan, ready to build, and ask it for the go-ahead as soon as the code slot is free (its step 6 done, committed and installed, no
   other session in role impl). Ask for a short reply: go, or what is still running, and then a message when it is free. Until its go
   arrives, do only steps 2 and 4, which read and ask; write no code, run no Gradle and no check_all. If you are done with those, tell me you are waiting
   and end your turn: its message wakes you. Do not poll it.
   On its go: check that row 6 of the Order table in feature_writeup/plan_1.4.0_build.md says done, run python3 tools/session_role.py impl, tell it
   that you start (it holds its steps 7 to 10 for you), and begin. If that session is not listed, start only when row 6 says done and no
   other session is in role impl; otherwise ask me.
2. Read CLAUDE.md, the whole plan (the rulings CF1 to CF57 win over B110 to B112 and over the older map), its decisions doc, both CSV lists,
   todo/build_1_4_0/step6b_design.md and step6b_premises.md (premise check done 2026-12-28), item_merges.md, texture_sources.md, jei_ordering.md, and the skills port, add-mod and scratch-test with
   its gotchas.
3. No game JVM (redacted ps, CLAUDE.md) and testing/RUNNER.md idle before any Gradle run or boot.
4. Check the plan's premises against the jars and code, then ask me every question in one round. After that never prompt me again: use the
   plan's safe defaults, write them down, go on. Never do anything that can lose a placed block, an inner block or an item.

Work the Order table top to bottom. One code-writing agent at a time; other agents only for reading, docs and judging runs. For each step:
build, installToMods, headless checks, log on row #16 with tools/todo.py, update the Order table, commit that step's files by path with the
Co-Authored-By trailer, git push origin HEAD:agent_staging (never main; if it is not a fast-forward, stop and ask me). Leave my uncommitted
files alone (config/, textures, texturetools/, tools/ files you did not write). feature_writeup/todo/todo.csv holds other
sessions' uncommitted rows: commit only your own rows, never the whole file.

Rules: the rulings are settled, do not ask them again. Copy no Copycats+ code or art. Textures only from the plan's table with
palette_swap.py, each with a sources.csv row; never draw or pixel-edit. No old id is unregistered. Recipes through global.NCH, tags
through global.tags, ids in the dicts. Link every image in reply text.

Step 5b: claim the runner, one game JVM at a time, server before client, scratch copies only, never my worlds. Fix what fails and rerun until
nothing fails. Step 5c: writeup, FRM- tests, user checks, changelog bullet, python3 tools/check_all.py --docs.

When 5c is done, tell "*Plan 1.4.0 build" so it can update its row 6b and go on.

Finish with: what was built, what was tested and what not, blocks that stay unconverted and why, open questions, the test ids for me to
run in game, and any jar not installed. If context runs low, stop at a step boundary with the Order table up to date; a new session
continues with this same prompt.
```
