<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Dated fixes: open decisions

**Type:** decisions doc for [plan_dated_fixes.md](plan_dated_fixes.md). Only questions still waiting on the owner.

Answer by id in chat ("DF1 rec, DF3 alt") or after `Answer:`; "rec" takes the recommended option. An answered item
becomes a ruling in the plan and leaves this file. The file is deleted when it is empty. Every recommendation is an
agent proposal.

## Blocks a fix


## Only tests, docs or cleanup

- **DF8** (`generators-and-tests #40`): tests SQ-CS2-02 and SQ-CS2-03 check an old world migration. Rec: retire them.
  Alt: rewrite them for today's migration. Answer:
- **DF9** (`structures/terrain #2`): test SQ-EFB-16 now accepts water deeper than 2 blocks under a structure. Rec: fine.
  Alt: limit it to 2. Answer:
- **DF10** (`structures/terrain #2`): should ground under villages and outposts that the fill misses today count toward
  the limit on huge dirt mounds? It would cancel more of them. Rec: leave it off. Alt: turn it on. Answer:
- **DF11** (`pack/server #21`): the pack has about 764,000 block states, which slows joining. What can go? Rec: the
  agent lists the Every Compat blocks nobody can tell apart, and you mark them. Alt: cut nothing. Answer:
- **DF12** (no row): Organic Mash works like 3 bone meals per use, but grows hops by only one stage. An agent chose
  that; you never confirmed it. Rec: confirm. Alt: one stage everywhere. Answer:
- **DF13** (`structures/rates-and-groups #13`): test SQ-WG30-C02 checks that structures of one group appear about equally
  often. Its 400 block radius finds only 6 settlements, too few to judge. Rec: 1,600 blocks, about 100 settlements, but
  16 times the area to generate. Alt: drop the test. Answer:

## Moved from older plans

- **T-OJ7** (`creativebrewing/publish #3`): brewing publish sign-offs. Rec: the agent rechecks against later runs,
  then asks. Answer:
- **YM-Q1** (`mod-integration #36`): The Text Block has no recipe and no loot table (breaking it by hand drops nothing; the Destroy item returns it). Rec: keep, as upstream. Answer:
- **YM-Q2** (`mod-integration #36`): `isShown` does not hide a layer's text. Rec: keep, as upstream. Answer:
- **YM-Q3** (`mod-integration #36`): The hex color field is built but never shown. Rec: keep, as upstream. Answer:
- **YM-Q4** (`mod-integration #36`): Picking a color or font with nothing selected does not affect the next typed text. Rec: keep, as upstream. Answer:
- **YM-Q5** (`mod-integration #29`): The Item Block screen probably queues REMOVE behind pending edits, as the Text Block screen did before its fix; fix it too? Rec: no, keep upstream until seen. Answer:
- **YM-Q6** (`mod-integration #29`): The "No Collision" label is wider than its button. Rec: keep. Answer:

## For you to do

- `process #11`: run `/dumpall` in your game; three tests compare against a list from 2026-11-17.
- Looks in game: section 3.2 of the plan.

## Asked in another doc

- [plan_1.3.1_decisions.md](plan_1.3.1_decisions.md): REL-1 (settings lost on update), R4-3 (Dragon Tonic stack), R4-4
  (Blazing Apple), R4-5 and R4-6 (structure tests), SR-D3, SR-D4, CR-D3 (`performance-and-server #8`), T-OJ6
  (`blocks/flower-pots #10`), CR-D2 (tests SQ-UPG-01 to -16 need the old 1.2 jars; new option: retire them, as both
  machines run 1.3.0).
- [plan_food_farming_decisions.md](plan_food_farming_decisions.md): WC1 (wild crops in five biomes).
- Already answered: R4-1 (crow nests, 1 in 6 forest chunks) and R4-2 (golden roll, always edible).
