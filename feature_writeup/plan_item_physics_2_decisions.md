<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Item physics 2: open decisions

**Type:** decisions file of [plan_item_physics_2.md](plan_item_physics_2.md). Each item is an agent reading, built as
described until the owner answers; delete it when answered; the file stays when empty, with a note saying so.

- **Q1. Loose gems in lava.** P7 makes gem blocks burn in lava. Reading: only the blocks; a diamond, emerald or other
  gem item keeps its family (diamond stays lavaproof, so lava-salvaged diamonds survive).
- **Q2. Bowl foods in water.** P9 gives them ash in fire. Reading: they keep the food family (float).
- **Q3. Light lava mobs.** P10. Reading: an entity type tag `creativecommon:lava_walkers` (small magma cube by width;
  striders already walk on lava); other fire-immune mobs swim at water speed.
- **Q4. R29 taken literally.** Code fire-resistant non-block items float: 290 Simple Hats float instead of skimming;
  446 SecurityCraft reinforced blocks are lavaproof.
- **Q5. Relics and stones.** Lavaproof relics that floated before go to `lavaproof_float`, the rest sink; scoria and
  scorchia count as nether stone (lavaproof); Delightful fire knives (kiwano, blazing, fiery) lavaproof; the living
  knife is wood (guess); AE2 quartz glass stays lavaproof by the R6 quartz override.
- **Q6. Glint and renamed items.** Glint changes lava behavior only (water unchanged); potions do not count as glint;
  only `lava_sinks` blocks dip and rise, so an enchanted iron block skims. Renamed drinks and glass survive fire.
- **Q7. Tool salvage scope.** Every digger or sword below tier 4 that is not diamond, with no stick-handle check.
- **Q8. Glass paths.** The dirty or shard path is rolled once per stack, not per item. Clayworks' clean glass recipe
  is removed along with Quark's.
