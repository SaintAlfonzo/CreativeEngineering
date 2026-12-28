# Creative Frames: open decisions

**Type:** decisions doc for [plan_creative_frames.md](plan_creative_frames.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

D1 to D9 are rulings CF17 to CF25 in the plan; the block list questions are CF26 to CF53 (D10 is CF47, D11 is CF48, D12 is CF51).
The questions of the premise check are CF55 to CF57.
D13 to D27 belong to [step 6](plan_creative_frames.md#next-steps-step-6), which is not started. Read from code, not tried in game.

"Copycat shapes" are those from Copycats+, Create and Railways (block, slab, stairs, slope, step, panel, layer, fence, wall, wooden door, ...).
"Framed shapes" are those from FramedBlocks and the new metal ones (corners, prisms, pyramids, slope slabs, half stairs, rails, plates, metal doors, ...).
"Expand" makes both kinds behave the same, "accept" leaves the difference.

## Marks (`decor-and-framed-blocks #18`)

- **D13** The empty look. Filled doors and trapdoors already show no metal ([filled](../test_captures/judgement/qrun_r1228_frames_client_res/FRM-22_doors_filled.png));
  empty ones show it behind the wood frame ([empty](../test_captures/judgement/qrun_r1228_frames_client_res/FRM-22_doors_empty.png)), as do plates, and buttons are
  metal all over. You chose that in CF47. Your note names doors, so: does the empty look go too?
  Rec: no, only filled blocks lose their marks, so an empty gold door can be told from an iron one.
  Alt: also empty; all doors, trapdoors, plates and buttons are then plain wood frames, told apart by name only (replaces CF47). Answer:

## Fluids (`decor-and-framed-blocks #19`)

- **D14** What a fluid costs. Framed shapes today: filling empties the bucket, an empty bucket takes the fluid back, breaking the block loses it.
  Rec: the same on every shape.
  Alt: the fluid is only a look; the bucket stays full and nothing comes back. Answer:
- **D15** Blueprint copies of a block with a fluid are refused today. Rec: expand, the copy uses up a filled bucket and leaves the empty one.
  Alt: accept. Answer:

## What goes inside (`decor-and-framed-blocks #21`)

- **D16** The real block of the same type. The wooden door, trapdoor, wooden button, fence, fence gate, wall, ladder, pane and shaft (copycat) take any door,
  trapdoor, button and so on, and look like it; the Panel takes trapdoors and bars. The metal doors, trapdoors and buttons, all plates and the bars (framed) take full blocks only.
  Rec: expand to doors, trapdoors, buttons, plates and bars, so a Framed Gold Door can look like an oak door. This is the largest item of the list: these shapes need a second model.
  Alt: accept. Answer:
- **D17** Blocks with special treatment. Blocks that store data (chests, machines, reinforced glass) are refused by both, except that copycat shapes take a barrel. Pistons
  go into copycat shapes and not into framed ones; blocks one can climb go into framed shapes and not into copycat ones.
  Rec: expand to one list for both: barrels, pistons and full climbable blocks go in, other blocks with data stay out.
  Alt: accept; or also allow all full blocks with data, as a look only (they do not work inside). Answer:
- **D18** Blocks that are not full (stairs, slabs, carpets, plants) are refused by both, apart from D16.
  Rec: accept, since a shape cut from them would have holes. Alt: expand. Answer:

## How the filled block behaves (`decor-and-framed-blocks #21`)

- **D19** Light. Framed full shapes stop light when a solid block is inside. Copycat shapes let it through, the plain Framed Block included, and
  old Framed Cubes now turn into that one, so a dark room built from them can get brighter.
  Rec: expand, a solid inner block stops light on full copycat blocks too. Alt: accept. Answer:
- **D20** Mob spawning. Mobs never spawn on copycat shapes; on framed shapes they do as on normal blocks. Rec: never on either.
  Alt: accept; or as on normal blocks on both. Answer:
- **D21** Mining speed. A copycat shape is mined as fast as its inner block (obsidian: very slow), a framed one always like wood.
  Rec: always like wood. Alt: as the inner block on both; or accept. Answer:
- **D22** Effects of the inner block. Only copycat shapes: bookshelves inside count for enchanting, hay or slime inside softens a fall.
  Only framed shapes: the inner block's color on vanilla maps, and glass inside tints a beacon beam where the shape covers it.
  Rec: expand all four to both. Alt: accept. Answer:
- **D23** Dropped items. Copycat shapes count as metal (they sink and do not burn), framed ones as wood (they float and burn).
  Rec: all as wood. Alt: accept. Answer:
- **D24** Slope Layer is solid only up to half its drawn height. Slope and Vertical Slope got full height in CF31, the framed slopes have it.
  Rec: expand. Alt: accept. Answer:
- **D25** Two parts, same block. In a copycat shape with several parts (slab, byte, board) the second part takes the same block for free; each part of a framed double block costs one.
  Rec: accept, nothing is lost or gained since only paid blocks drop. Alt: every part costs one. Answer:
- **D26** Water. The normal framed doors, buttons and fence gates hold no water, as in vanilla; trapdoors and short doors do, plates after a left click with the hammer.
  Rec: accept. Alt: expand to doors, buttons and gates. Answer:
- **D27** Small handling differences. Only copycat shapes: a click with the same block again turns the inner block, and sneaking with an empty hand switches its joined
  texture on or off (framed shapes follow one client setting). Only framed shapes: a message says why a block with data or a listed block is refused, and an empty reinforced block shows its reinforcement.
  Rec: expand the refusal message to both kinds and every reason, accept the rest. Alt: expand all; or accept all. Answer:
