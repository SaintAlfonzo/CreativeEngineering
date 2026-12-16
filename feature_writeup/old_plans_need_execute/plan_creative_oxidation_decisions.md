<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Oxidation: open decisions

**Type:** decisions doc for [plan_creative_oxidation.md](plan_creative_oxidation.md). Only questions still waiting on
the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

D1 to D9 are answered (R25 to R32, R48, R65, R67).

## O7 investigations (2026-12-16)

Two reports, nothing built: [create_6.md](../create_6.md) (Create 6 content, sizes in its section 2) and
[create_waxed_up.md](../create_waxed_up.md). Until an answer, the default holds. Several letters may be picked in D16.

**D16. Small parts of Create 6** (`mod-integration #171`): gaps in the pack (deployers already scrape placed
blocks, not items). P1 to P5 need no reserved art except one sprite sheet for the map.
- a) P1 train map on Xaero's and FTB Chunks maps, P2 wrench menu to pick a block's facing, P3 copying written
  clipboards, filters and schedules by crafting, P4 spouts fill cauldrons, wet farmland and make mud, P5 deployers with an axe
  scrape copper items. Five rows, P4 and P5 as scripts. **rec**
- b) Also A1 item hatch: right-click puts the held stack, sneak right-click the main inventory, into any container.
- c) Also A2 cardboard stealth: sneaking in full Dustrial Decor cardboard hides from mobs.
- d) Also A3 ComputerCraft control of creative motor, nixie tube, signal, sticker and track observer.
- e) Only the ones you name.
- Default: nothing built.
- Answer:

**D17. Package logistics of Create 6** (`mod-integration #171`): packagers, frogports, postboxes, chain conveyors, stock
network, factory gauges. One system of 124 files and 18,662 lines; Applied Energistics 2, Pretty Pipes, Lightman's Currency and
Wares cover its uses.
- a) Skip. **rec**
- b) Its own plan and jar, with about 120 reserved textures to copy.
- Default: a.
- Answer:

**D18. Iron windows** (`mod-integration #171`): industrial iron window and pane, and a weathered iron block, window and pane
made by fan washing. Immersive Weathering already uses "Weathered Iron" for a rust stage.
- a) Skip. **rec**
- b) Industrial iron window and pane only: 2 blocks, no name clash.
- c) All five, the weathered ones under another name.
- Default: a.
- Answer:

**D19. Remaining Create 6 looks** (`mod-integration #171`): 39 textures and 75 models still differ: sheets, item vault, basin,
contraption and train controls, rope pulley, wood windows, potato cannon, linked controller.
- a) Keep Create 0.5.1's look; its art is MIT, Create 6's is All Rights Reserved. **rec**
- b) Render old against new per family first, then pick.
- c) Copy all, as the copper set was (R25); every file goes on the release license checklist.
- Default: a.
- Answer:

**D20. Copper sprays from Create: Waxed Up** (`mod-integration #188`, MIT): a coating spray waxes and an oxidizer spray ages one
stage, 128 uses each, also from the off hand while placing. Waxing is covered by honeycomb; aging a placed block by
hand is new.
- a) Both sprays in Creative Oxidation with upstream's crafting recipes (3 honeycomb and a slime ball, or 3 spider eyes and
  a copper ingot, with a glass bottle); no fluids. Waxing gets about 43 times cheaper in honeycomb. **rec**
- b) Only the oxidizer spray; honeycomb stays the only wax.
- c) Both sprays and the two mixer fluids with spout filling, as upstream.
- d) Skip.
- Default: d.
- Answer:

## Pinned by the owner (2026-12-16, "pin for later")

The rows are Pinned and nothing is built for them. Pictures: [copper.png](../renders/opening_1216/copper.png).

**D10. Aged copper shield** (`shields #7`): today's texture in each stage's `copper_casing.png` palette.
- a) Install as shown. **rec**
- b) The shield ages in code and keeps the clean look until art is picked.
- Answer:

**D11. Copper cauldron** (`blocks/new #16`): a new block; Everything Copper's unused art has no aged stages.
- a) Vanilla cauldron in the four vanilla copper palettes; weathered and oxidized hold only water and leak; clean, exposed
  and waxed also take lava and powder snow. **rec**
- b) Same art, water only at every stage.
- c) Drop the row.
- Answer:

**D12. Wax icon** (`interface #31`): vanilla honeycomb scaled down.
- a) Top right corner, on every waxed item from any mod, with a client list for other corners per item. **rec**
- b) Only Creative Oxidation items and copper gear.
- c) One corner setting for all items, no list.
- Answer:

**D13. Copper in JEI** (`jei-ordering #12`): plain copper has no place in the order list; the aged family is last.
- a) One group at the end: clean, exposed, weathered, oxidized, each in the same block order. **rec**
- b) The same group beside the building blocks.
- c) Only the aged families grouped; clean copper stays where it is.
- Answer:

**D14. Washing recipes** (`jei-ordering #12`): 27 of 38 aged block ids have no washing recipe; the pack has no acid etching.
- a) Fan washing, one stage per wash, for all but the SecurityCraft reinforced blocks; acid stays pinned. **rec**
- b) The reinforced blocks too.
- Answer:

**D15. Copper door hitbox** (`mod-integration #206`): by code only the test world's impossible door states have it.
- a) Fix the test world, then check one hand-placed door. **rec**
- b) Also make the open folding door's hitbox match its panels (andesite and copper doors everywhere).
- Answer:
