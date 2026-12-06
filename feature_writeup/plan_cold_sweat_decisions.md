<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Cold Sweat and snow: open decisions

**Type:** decisions doc for [plan_cold_sweat.md](plan_cold_sweat.md). Only questions still waiting on the owner.

Answer by id in chat ("CS-33 rec") or after `Answer:`; "rec" takes the recommended option. An answered item becomes a
ruling in the plan and leaves this file. The file is deleted when it is empty. Every recommendation is an agent
proposal.

## Effects (`temperature #27`)

- **CS-33**: the trade-off for the penalties, from the owner's note "hotter temps should give speed and colder temps
  should give resistance". Open: which levels, how much, and what "resistance" means. Rec: speed as a movement-speed
  bonus on warm +5%, hot +10%, burning +15% (burning has no sprinting, so there the bonus is walking speed only); resistance as damage reduction on chilly 5%, cold 10%, freezing 15%, not
  applying to the frost damage of freezing itself or to fire and lava damage from the hot side. Shown in the level's
  tooltip like every other effect. Alt: a Speed or Resistance potion effect (levels 1 to 3) instead of a flat bonus;
  only at the two extremes. Answer:

## Snow (plan section 6)

- **SN-H18** (`blockrunner #29`, `temperature #8`): does snow frost and its armor tiers wait for Cold Sweat? Both are
  now in one plan, but the order was not answered. Rec: build `#29` now on vanilla freezing and rework it to the
  temperature scale in phase 4. Alt: hold `#29` until phases 2 and 4 are built, and build it once. Answer:
- **SN-H19** (`blockrunner #29`, `temperature #9`): pets in deep snow. SN-H7 says all freeze; the animal rules of plan
  2.8 say pets never take damage. Rec: deep snow frost is the exception and damages pets. Alt: pets are slowed but never
  damaged. Answer:
- **SN-H20** (`mod-integration #63`): how snow reaches a biome's natural height (1-3 up to 12-18 layers). Vanilla
  snowfall places only 1 layer. Rec: ordinary snowfall builds up to the natural height, storms go on to 32. Alt: only
  storms add layers and the natural height is just what they melt back to; or worldgen also places it in new chunks.
  Answer:
- **WD-H7** (`biomes #21`): sources and palette for the frozen corpse texture (a Frostbitten and ice skeleton mix made
  with the owner's tools). Open: which ice skeleton art, the palette, and the mix (`combine_tex.py` mask). Rec: after
  `temperature #20` brings in the 26.4 Frostbite texture, the agent lists candidate ice skeleton sources on a sheet and
  you pick sources and palette. Alt: you name the sources now, or draw it. Answer:
