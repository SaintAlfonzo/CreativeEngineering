<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Continents: open decisions

**Type:** decisions doc for [plan_continents.md](plan_continents.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

## CNT-D1: how strongly are the continents separated?

Size and coasts stay as today; land strips that join two bodies become sea ([by landmass](seed_preview/continent_bodies.png),
[second seed](seed_preview/continent_bodies_seed2.png), [what is cut](seed_preview/continent_links_what_goes.png)). Today 81 % of all land is one piece.

- **a:** A: 55 % land, links under 800 blocks cut. 3 % of the map changes, largest piece 36 %. Some straits are very narrow.
- **b (rec):** B: as A, each cut widened by 300 blocks on every side. 4 % changes, largest piece 36 %; the pieces are clearly apart.
- **c:** C: 53 % land, links under 1,000 blocks cut and widened. 7 % changes, largest piece 24 %; more sea to cross.
- **d:** another cell of [the grid](seed_preview/continent_links.png).

Answer:
