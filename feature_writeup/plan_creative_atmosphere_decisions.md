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

CA-Q4 to CA-Q7 are rulings CA-28 to CA-31, CA-Q1 is CA-32 and CA-Q3 is CA-33, all in plan section 16.2 (owner, 2026-12-16).

The last open item, CA-Q2 (snow shoes art), moved 2026-12-16 into the decisions field of `temperature #99`.

Asked 2026-12-17, from [the build brief](briefs/atmosphere_2026-12-17.md). The build starts on each "Rec".

- **CA-Q8** (`temperature #136`): how much air does a campfire or furnace heat at full strength? Cold Sweat gives room sizes
  only for its machines (Hearth 12000 blocks, Boiler and Icebox 2000). Today it is 200. Rec: 2000, so a 20 x 5 x 20 hall with
  one campfire is as warm as a hut. Alt: keep 200 for plain heaters, so big halls need several fires or a machine. Answer:
- **CA-Q9** (`temperature #136`): how big may a room be? Today 2000 blocks of air; bigger ones count as outdoors. Rec: 12000,
  the Hearth's volume in Cold Sweat (about 34 x 10 x 34), with a config value up to 65536. Alt: larger by default, at more
  server time for caves and open halls. Answer:
- **CA-Q10** (`temperature #130`): the icon picked for Frost Immunity
  ([ice_resistance.png](cold_sweat/ice_resistance.png)) is the same picture the Chilled effect already uses. Rec: use it as
  picked, both effects look alike. Alt: another icon for Chilled; another icon for Frost Immunity. Answer:
- **CA-Q11** (`temperature #130`): does Spicy still cancel the penalties of the warm, hot and burning levels (CS-63)? CA-15
  does not say. Rec: keep. Alt: no, only fire immunity and the burn. Answer:
- **CA-Q12** (`temperature #160`): the two stacked icons are "off by default, on while debugging". Rec: the config option is
  off, and the stack also shows while F3 is open. Alt: the config option only. Answer:
- **CA-Q13** (`temperature #150`): does the wall thermometer show a number? Rec: in the look-at tooltip, nothing drawn in the
  world. Alt: a number drawn on the block; no number. Answer:

## Defaults of the unattended run (agent default, 2026-12-17)

The owner is away and asked for no prompts, so plan 2 is built with the safest default of each open item above. Each stays open for the owner:
CA-Q8 2000 blocks; CA-Q9 12000, config up to 65536; CA-Q10 the owner's picked icon stays; CA-Q11 Spicy keeps canceling heat-level penalties;
CA-Q12 config off, also shown while F3 is open; CA-Q13 number in the look-at tooltip only.

Built on these defaults 2026-12-17; tested 2026-12-17, r1218a (server rows PASS, client looks with the owner). A different answer changes only the config value, the icon or one rule named in the item.

Smaller choices the brief left open, also (agent default, 2026-12-17):

- `temperature #136`: a space that is only too big is read again after 60 s; one tick reads at most 12000 blocks for mobs and kegs,
  players never wait.
- `temperature #150`: the number in the look-at tooltip is the surroundings where the player stands, the same as the gauge's.
- `temperature #130`: Spicy first burns 3 s in and can kill; the Protection enchantment and Resistance still weaken it, as only
  armor and shields are ruled out (CA-15).
- `temperature #130`: burning hearts show during Spicy, at the burning level and while on fire without Fire Resistance; poison and
  wither hearts stay.
- `temperature #130`: Frost Immunity lasts 3:00, 6:00 with redstone (Cold Sweat's lengths). Without Neapolitan it is brewed from
  Fire Resistance and a fermented spider eye.
- `temperature #130`: Cold Sweat's two old potions are no longer registered, where the brief had them renamed and hidden in JEI;
  old bottles load through the swap list like every other old id.
- `temperature #130`: "instead of giving Fire Resistance" (CA-15) covers every dish that gives Spicy: each loses its own Fire
  Resistance (Blazing Chili and its can, for example), other effects stay (agent default, 2026-12-17; found by CSW-80).
