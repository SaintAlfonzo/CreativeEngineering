<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Oxidation: open decisions

**Type:** decisions doc for [plan_creative_oxidation.md](plan_creative_oxidation.md). Only questions still waiting on
the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

- **D1** (`mod-integration #149`, `#150`, `#151`): how to make the hose pulley (top, hose, rope, magnet), the item drain
  top corners and the spout tip age, given that upstream's aged sprites follow Create 6 layouts and the pack runs Create
  0.5.1. Owner asked first for a render: Create 5 clean vs Create 6 clean + aged (`mod-integration #155`). Rec: rebuild
  each stage from Create 0.5.1 art with `palette_swap.py --copper` (as the item drain fix). Alt: port Create 6 clean art
  (and model if needed) so upstream's aged sprites fit; mix per block. Render:
  [d1_hose_drain_spout.png](../renders/oxidation_compare/d1_hose_drain_spout.png) (pack hose pulley 2/6 textures aged,
  magnet and rope 0/1; drain 3/4, `item_drain_top` has no aged copy; spout pieces age on the 0.5.1 model but their
  faces do not line up; on Create 6 models the member's sprites cover hose pulley 0/3, drain 1/2, spout 2/3). Answer:
- **D2** (`mod-integration #154`, R21): the renders show the member's aged sprites for copper sheet metal (CQ-OXD-39)
  and the Design n' Decor copper light (CQ-OXD-43) follow the pack's current clean art, not the newest upstream clean
  art (Create Deco 2.1.3 sheet metal is a framed plate; Design n' Decor 2.2b `dndecor:copper_lamp` a different grid).
  Porting the new clean art alone would make those two mismatch their aged stages. Catwalk (-34) and support (-40) age
  either way. Rec: port new clean only for catwalk, support and the locked door; keep sheet metal and copper light as
  they are. Alt: port new clean for all five and rebuild the aged stages of 39 and 43 from it with `palette_swap.py
  --copper`. Sheets: [targets_2.png](../renders/oxidation_compare/targets_2.png),
  [targets_3.png](../renders/oxidation_compare/targets_3.png). Answer:
