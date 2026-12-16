<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Atmosphere: open decisions

**Type:** decisions doc for [plan_creative_atmosphere.md](plan_creative_atmosphere.md). Only questions still waiting on
the owner.

Answer by id in chat ("CA-1 rec") or after `Answer:`; "rec" takes the recommended option. An answered item becomes a
ruling in the plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and
fixes. Every recommendation is an agent proposal.

Former Cold Sweat and snow questions (CS-n) are all answered and are rulings in plan sections 9 to 11.

## Open

CA-1 to CA-27 are rulings in plan section 16.

**CA-Q4. Falling snow piles in always-frozen biomes** (`temperature #153`). Piles fall only in blizzards, and by the
ruling of 2026-12-13 (plan 11.19) a snowy thunderstorm is a blizzard only in winter in a biome with seasonal snow (taiga
for example), not in always-frozen ones such as snowy plains or snowy taiga.
- a) Keep the rule. **built**
- b) Falling piles in every snowy thunderstorm; only winter in seasonal biomes keeps the higher storm snow.
- Answer:

**CA-Q5. Icicle landings** (`temperature #139`). The row says both "always inflicts fall damage after 1 to 4 icicles
break by fall speed" and "breaks limited to the top icicle".
- a) A landing breaks 1 segment from the tip (under 3 blocks of fall), 2 (under 8), 3 (under 15) or 4, and every
  landing from half a block up hurts. **built**
- b) Only the top segment ever breaks; the fall speed changes the damage alone.
- Answer:

**CA-Q6. Numbers of the rooms** (`temperature #136`, agent's numbers, D7 of the
[rooms design](design_temperature_rooms.md)). On a winter night (17.5, cold) a closed hut is 34 (chilly), with one campfire 64 (warm).
A heater adds its distance from comfortable (campfire 32, furnace 25, Hearth 37), whole up to 200 blocks of air (Hearth
1000) and less in bigger rooms.
- a) Keep them. **built**
- b) Weaker heaters: whole worth only up to 100 blocks of air.
- c) Other numbers (all in `[temperature.rooms]`).
- Answer:

**CA-Q7. Fall damage in the End** (`misc-gameplay #14`, ruling CA-12: 5 more safe blocks, half damage). Create: Gravity
already shrinks the counted fall in the End by 7.5% every tick. The ruled numbers come on top of that, so a fall there now
hurts by 1 at most (SQ-ATM-28). Worked out from the code (health lost, 20 is a full bar):

| Fall (blocks) | Before the plan | a) now | b) ruled numbers alone | Overworld |
|---|---|---|---|---|
| 14 | 3 | 0 | 3 | 11 |
| 30 | 5 | 0 | 11 | 27 |
| 50 | 6 | 1 | 21 | 47 |
| 120 | 7 | 1 | 56 | 117 |

- a) Keep it: the End hardly hurts. **built**
- b) Take out Create: Gravity's shrinking, so only the ruled numbers count; long falls then hurt more than before the plan.
- c) Keep the shrinking and drop the 5 safe blocks, so a fall costs half of "before the plan".
- Answer:

## Pinned by the owner (2026-12-16, "pin for later")

The rows are Pinned and nothing is built for them. Pictures: [temperature.png](renders/opening_1216/temperature.png).

**CA-Q1. Frost Immunity and Ice Resistance** (`temperature #130`). Cold Sweat's Ice Resistance (awkward potion + soul
sprout) already blocks frost damage, so Frost Immunity would nearly duplicate it.
- a) Merge: old potions become Frost Immunity, the soul sprout recipe goes; Cold Sweat's icon (A). **rec**
- b) Merge, with the Fire Resistance icon in the blue ice palette (B) or packed ice palette (C).
- c) Keep both effects.
- Answer:

**CA-Q2. Snow shoes art** (`temperature #99`). No jar has a snowshoe texture.
- a) Cold Sweat goat fur boots. **rec**
- b) Alex's Mobs roadrunner boots.
- c) Immersive Armors wooden boots.
- d) The owner supplies a file.
- Answer:

**CA-Q3. Thermometer art** (`temperature #160` item, `temperature #150` wall block;
[states](cold_sweat/thermometer_levels.png)).
- a) Cold Sweat's thermometer for both, warm = its state 1. **rec**
- b) Item as in a, wall block with Power Grid's thermometer texture.
- c) Item as in a, wall block with Create's boiler gauge (All Rights Reserved art).
- d) Item only.
- Answer:
