<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Continents: open decisions

**Type:** decisions doc for [plan_continents.md](plan_continents.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

## CNT-D1: C or D?

C was liked on the first seed. Both on the same six seeds, 80,000 x 80,000 blocks each: [C](seed_preview/continent_wide_C.png), [D](seed_preview/continent_wide_D.png).

- **a:** C. 50 % land, landmasses of about 52 square kilometers; half of them have a neighbor less than 400 blocks away.
- **b (rec):** D. 44 % land, about 41 square kilometers, at least 1,000 blocks of sea between them. Needs one more step in the code.
- **c:** between the two: C's size and land with D's distance of 1,000 blocks.

Answer:

## CNT-D2: how strongly are the islands clumped?

Compare in [continent_islands.png](seed_preview/continent_islands.png). Small and medium islands stay in both; coasts of the landmasses do not change.

- **a:** gentle. About 10 % fewer small and 17 % fewer medium islands than now; clumps keep the present shapes more.
- **b (rec):** strong. About 14 % fewer small and 23 % fewer medium islands; clearer clumps and emptier sea between them.
- **c:** stronger still: I draw a third step with fewer small islands and larger clumps.

Answer:
