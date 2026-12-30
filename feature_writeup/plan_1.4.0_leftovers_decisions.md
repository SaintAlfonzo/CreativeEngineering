<!-- SPDX-License-Identifier: GPL-3.0-only -->
# 1.4.0 leftovers: open decisions

**Type:** decisions doc for [plan_1.4.0_leftovers.md](plan_1.4.0_leftovers.md). Only questions still waiting on the
owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

Open (2026-12-29):

| Id | Row | Question | Options | Answer |
|---|---|---|---|---|
| LD5 | `interface #32` (L19) | At what size do the eight title panoramas ship? They are 4096 x 4096 a side, 459 MB. Shrinking them needs your OK for an ordinary smooth picture scaler. [Sheet](renders/panorama_picks_2026-12-29.png) | **1024 a side, 46 MB (rec)**, the size of Minecraft's own. 2048, 156 MB. Fewer pictures. Keep today's static picture for 1.4.0 (applies until answered) | |

## Agent defaults (unconfirmed)

- `structures/rates-and-groups #1`: the bunker's high ground is a hard limit (surface y 100 or higher), none under lower ground.
- `potions/potions #7`: Magnet brews from a Thick Potion (Awkward + iron block is Resistance). Both walkers keep Vinery's
  orange-red bottle color.
- `mod-integration #264`: the Rock Salt item still adds a lick layer as before (B166 names only the block, which costs four).
  An empty tray takes Rock Salt Blocks only; sneaking places the block.
- `dishes/jams #3`: the Mulberry Bread can becomes Canned Bread (10 / 12 per serving, was 18 / 14.4).
- `ports/fungiport #2`: six Fungi foods just outside the type bands keep their values.
- `cans/canning #20`: Canned Chorus Fruit no longer drops random blocks, it teleports; golden chorus cans teleport only as far as the
  plain fruit; nausea is capped at level I; soda effects unchanged and not in the tooltip. Seasoning on a canned food is still lost.
- `misc-gameplay #7`: Nether starts at Y 128 (on top of the roof); Nether and Overworld do half a heart every 2 s after 30 s; End void
  hits below Y 0 are vanilla's 2 hearts. Create: Gravity's own End oxygen rule is off where void air applies.
- `food-tuning #91`: a removed food that was already eaten stays in the eaten list.
- `ui/tooltips #2`: the new lines ship as drafts; every text is listed in [step5b_results.md](todo/leftovers_1_4_0/step5b_results.md).
- `items/storage-and-item-loss #5`: a hung Crafting Blueprint now crafts what its icon shows, not the first matching recipe.
