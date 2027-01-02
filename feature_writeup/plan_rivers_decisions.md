<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Rivers and streams: open decisions

**Type:** decisions doc for [plan_rivers.md](plan_rivers.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

**For the next rivers session** (notes of 2027-01-02, [plan section 12](plan_rivers.md))

- **RIV-D16** (`biomes #35`): lush tunnels only under ground at y 100 or higher and at very high mouths (RIV-171), but forks are first choice for lush (RIV-210). What about a fork under lower ground? Rec: no lush there, only the deeper water and the
  higher roof. Alt: forks are lush at any height. Answer:
- **RIV-D17** (`biomes #35`): "reduce ... and regular vines to lush underground rivers". Rec: read as "regular vines only in lush tunnels, and fewer". Alt: fewer vines everywhere, also in tunnels that are not lush. Answer:
- **RIV-D18** (`biomes #35`): driftwood comes from Upgrade Aquatic, which the preview instance lacks (it also needs Blueprint). Rec: add both, most sunken logs become driftwood logs, in cold and jungle biomes one in four stays the local wood. Alt: stripped
  oak stands in until the real generation. Answer:
- **RIV-D19** (`biomes #35`): how deep are lakes in the middle? Today 4 to 9. Rec: a tenth of the width, 6 to 30 (150 wide: 15, 300 wide: 30), mountain lakes half as deep again, up to 40. Alt: half of that. Answer:
- **RIV-D20** (`biomes #35`): how do you want to review the block palettes? Rec: one picture per biome family with its bed, edge and shore as built in the game and the block list beside it; you write changes per family. Alt: you edit the table
  [palettes.csv](../development/creativePreview/src/main/resources/creativepreview/palettes.csv) yourself. Answer:
- **RIV-D21** (`biomes #35`): "freeflows should have some variation in shore width/shape along their length, especially in straight portions, but not with a lot of ..." stops there. A lot of what? Rec: read as "not a lot of change in width", about 15 % on each
  side, half of what continental rivers get. Answer:

**Later: can wait for the first trial picture**

- **RIV-D5** (`biomes #35`): the settlement maps of seeds 34 to 36 start towns at river junctions, so new rivers move towns. Rec: redraw them once, when the river rules are settled. Alt: keep the old rivers for
  the structure maps. Answer:
- **RIV-D9** (`biomes #39`): what does a builder tool change when it hits water? Rec: the whole connected body at that height, up to a limit of blocks, and the current runs where the player looks. Alt: only the
  blocks near the hit. Answer:

Answered: RIV-D1 (RIV-8), RIV-D2 (RIV-19, RIV-22 to RIV-24), RIV-D3 (RIV-20), RIV-D4 (RIV-9 to RIV-11, RIV-13), RIV-D7 (RIV-14, RIV-16, RIV-17), RIV-D8 (RIV-36), RIV-D10 (RIV-54), RIV-D11 (RIV-115), RIV-D6 (RIV-160), RIV-D12 (RIV-157), RIV-D13 (RIV-158), RIV-D14 (RIV-155), RIV-D15 (RIV-159).
