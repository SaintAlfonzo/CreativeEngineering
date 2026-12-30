<!-- SPDX-License-Identifier: GPL-3.0-only -->
# 1.4.0 leftovers 2: open decisions

**Type:** decisions doc for [plan_1.4.0_leftovers_2.md](plan_1.4.0_leftovers_2.md). Only questions still waiting on the
owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

No open questions (2026-12-30). This file stays for reuse.

## Agent defaults (unconfirmed)

Say so to change one:

- **AD1** (M7): lightning, potion and magic damage, wither and dragon breath are not lowered by cold (that group was not picked),
  and neither is any environment damage (suffocation, cramming, berry bushes, drying out, freezing, the void). Cactus is lowered (M15). Other
  mods' damage is lowered only if it is an attack, projectile or explosion.
- **AD2** (`cooking-recipes #4`): the other empty-tag recipes (the Item Vault stonecut and 3 placeholders) are removed.
- **AD3** (`tooltips #45`): the note in [loading_tips.md](investigations_1.4.0/loading_tips.md) stops at "each"; the view is
  built from the sentences before it.
- **AD4** (M24, M27): only the six flavors are switched off (no flavor crafts, effects or overlays). The seasoning items, their recipes
  and butcher trades stay in the game, and remaining flavors with no recipe keep or get a butcher trade like the current ones.
