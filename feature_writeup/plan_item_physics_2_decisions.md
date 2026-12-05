<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Item physics 2: open decisions

Plan: [plan_item_physics_2.md](plan_item_physics_2.md). Each item is an agent reading built as described until the
owner answers; delete it when answered.

- **Q1. Loose gems in lava.** P7 makes gem blocks burn in lava. Reading: only the blocks; a diamond, emerald or other
  gem item keeps its family (diamond stays lavaproof, so lava-salvaged diamonds survive).
- **Q2. Bowl foods in water.** P9 gives them ash in fire. Reading: they keep the food family (float).
- **Q3. Light lava mobs.** P10. Reading: an entity type tag `creativecommon:lava_walkers` (small magma cube by size 1,
  striders already walk on lava); other fire-immune mobs swim at water speed.
