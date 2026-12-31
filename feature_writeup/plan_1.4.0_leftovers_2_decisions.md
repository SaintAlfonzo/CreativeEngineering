<!-- SPDX-License-Identifier: GPL-3.0-only -->
# 1.4.0 leftovers 2: open decisions

**Type:** decisions doc for [plan_1.4.0_leftovers_2.md](plan_1.4.0_leftovers_2.md). Only questions still waiting on the
owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

## L2-D1 Mushroom colonies on cave stone (M35, `wild-crops #27`)

In three saved worlds no cave colony stands on stone or deepslate: 22 blocks on moss, 5 on rooted dirt, 1 on blackstone. The generation file does
try stone floors. Likely cause, not proven in a game: a colony needs light below 13 on stone, and a chunk has no light data yet while it generates.
So "1 in 40" and "1 in 5" give far fewer cave colonies than the numbers say. With stone floors working there would be about 12 times as many.

- **A (rec):** leave it until the count of the r1231 test world is in, then decide with real numbers.
- **B:** let colonies generate on stone at the numbers of M35 (about 12 times as many as now).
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
