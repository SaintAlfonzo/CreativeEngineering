<!-- SPDX-License-Identifier: GPL-3.0-only -->
# 1.4.0 leftovers 2: open decisions

**Type:** decisions doc for [plan_1.4.0_leftovers_2.md](plan_1.4.0_leftovers_2.md). Only questions still waiting on the
owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

## L2-D1 Mushroom colonies on cave stone (M35, `wild-crops #27`)

Counted in 12,996 new chunks (run r1231, FGD-43), next to 1,955 chunks with a cave carrot patch:

| Where | Colony | Chunks with one | If stone floors held them too |
|---|---|---|---|
| Caves | red, brown | 9 | about 115 |
| Caves | inky cap, morel | 53 | about 915 |
| Lush caves | red, brown | 26 | unchanged |
| Lush caves | inky cap, morel | 8 | unchanged |

Cave colonies stand almost only on moss and gravel. The generation file does try stone floors, but a colony needs light below 13 there, and a chunk
has no light data yet while it generates (likely cause, not proven in a game). So your order of the two pairs holds, but both are far rarer than
"1 in 40" and "1 in 5" sound: your first wish (M10) was red and brown at a quarter of cave carrots, which would be about 490 chunks.

- **A:** leave it as counted: cave colonies stay a rare find.
- **B (rec):** let colonies generate on stone at the numbers of M35 (the last column, about 17 times as many as now): what the numbers you gave mean.
- **C:** let them generate on stone and lower the numbers so that the count stays as it is now.

Agent default until answered: A, nothing changed. Answer:

## Agent defaults (unconfirmed)

Say so to change one:

- **AD1** (M7; other mods' heat was answered in M38 and is lowered): lightning, potion and magic damage, wither and dragon breath are not lowered by cold (that group was not picked),
  and neither is any environment damage (suffocation, cramming, berry bushes, drying out, freezing, the void). Cactus is lowered (M15). Other
  mods' damage is lowered only if it is an attack, projectile, explosion or heat.
- **AD2** (`cooking-recipes #4`): the other empty-tag recipes (the Item Vault stonecut and 3 placeholders) are removed.
- **AD4** (M24, M27): only the six flavors are switched off (no flavor crafts, effects or overlays). The seasoning items, their recipes
  and butcher trades stay in the game, and remaining flavors with no recipe keep or get a butcher trade like the current ones.
- **AD5** (M39): contents above 128 KiB are not sent with an item, because the game disconnects a player at 2 MB. Such an item behaves as today: safe in
  survival, contents lost when moved in the creative menu.
- **AD6** (M1): harmful effects are listed too (Rotten Flesh); suspicious stew keeps its secret.
- **AD7** (M20): the frost icon marks armor from any effect, not only frost; armor from curios keeps the plain icon.
