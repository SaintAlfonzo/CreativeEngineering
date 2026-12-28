# Creative Frames: open decisions

**Type:** decisions doc for [plan_creative_frames.md](plan_creative_frames.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

- **D1** (mod shape): Copycats+ is "All Rights Reserved" (its `mods.toml`), FramedBlocks is LGPL v3, so copycat code and
  textures cannot be copied into our jar. Rec: an add-on that needs both mods, hides the replaced blocks and registers only
  what is missing. Alt: standalone mod built from FramedBlocks code alone, with the copycat-only shapes written from
  scratch and both mods removed. Answer:
- **D2** (which block survives where both mods have the shape; CF9 against B110): Rec: the framed block survives, the
  copycat twin is hidden and converted. Alt: the copycat block survives with framed name and look, as B110 said. Answer:
- **D3** (divided panels, CF7 and CF8): "panel" now means the thin trapdoor shape, but the two existing Divided Panels are
  half-block-thick vertical slabs split in two. Rec: keep their shape, rename them Divided Vertical Slab (two). Alt: new
  thin divided panels; keep the name Divided Panel on the thick shape. Answer:
- **D4** (the other double blocks, such as double slope, double prism, double slope panel): Rec: placing a second piece
  into the first makes the double form, and the separate double items are hidden. Alt: stacking only for the pairs you
  named (slab, board, half slope, half stairs); other double blocks keep their own items. Answer:
- **D5** (rotating the block itself, CF4): the Create wrench takes removal, so rotation needs a tool. Rec: IE Engineer's
  Hammer. Alt: Create wrench rotates on right-click and removes on sneak right-click; keep the Framed Wrench. Answer:
- **D6** (CF12, cogs and pipes): Rec: 8 cogwheels, large cogwheels or fluid pipes around a Framed Block, 8 out. Alt: the
  same around a Beam, like the shaft. Answer:
- **D7** (release): Rec: Creative Frames moves out of 1.4.0 into its own later update; 1.4.0 step 6b is dropped. Alt: it
  stays in 1.4.0 and 1.4.0 waits for it. Answer:
