<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Oxidation: open decisions

**Type:** decisions doc for [plan_creative_oxidation.md](plan_creative_oxidation.md). Only questions still waiting on
the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

D1 to D5 answered (2026-12-10: D1, D2 by R25, D3 by R26, D4 by R27, D5 by R30). D6 is an agent reading of
2026-12-11 (unattended fix of SQ-OXD-19), built as described.

## D6. Everything Copper's nugget in "any edible item" recipes (`metal-and-materials #2`, SQ-OXD-19)

Finding: the two recipes that still list `everythingcopper:copper_nugget` (Biomancy
`digesting/nutrient_paste_from_digesting_poor_food`, Raspberry Pie `diet_log`) take a predicate ingredient (any food
with nutrition 0 to 1; any edible item outside `#solraspberrypie:diet_log_excluded`), not the nugget or a tag, so an
input swap to Create's nugget would replace the whole ingredient. The Diet Log exclude tag already names the nugget,
but the pack strips every tag of a removed item. Reading built: the merged nugget loses its food properties at startup
(`kubejs/startup_scripts/removed/merged_nugget_food.js`), like Create's nugget, so neither recipe lists it; SQ-OXD-19
stays as written. Options: keep; keep it edible and accept the two listings (drop that check).
