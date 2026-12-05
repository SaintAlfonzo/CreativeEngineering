<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Dated fixes: open decisions

**Type:** decisions doc for [plan_dated_fixes.md](plan_dated_fixes.md). Only questions still waiting on the owner.

Answer by id in chat ("DF1 rec, DF3 alt") or after `Answer:`; "rec" takes the recommended option. An answered item
becomes a ruling in the plan and leaves this file. The file is deleted when it is empty. Every recommendation is an
agent proposal.

## Blocks a fix

- **DF1** (`misc-gameplay #4`): a dispenser with flint and steel throws the item out instead of lighting fire, TNT,
  candles and campfires, because of the Tinted Campfires mod. Rec: restore the vanilla behavior. Alt: leave it. Answer:
- **DF2** (`dyeing #7`): soap turns a dyed toolbox and valve handle white. Rec: back to the undyed look, brown and
  copper. Alt: keep white. Answer:
- **DF3** (`earth-fill #1`): the ground under a structure is changed to match its surroundings, but gravel that belongs
  to the structure stays. Rec: leave structure gravel alone and fix only the grass left on sand. Alt: replace gravel
  too. Answer:
- **DF4** (`gear-tuning #3`): some held gear, such as the shovel and the Soul Cross, gives its effects at level I, while
  its scripts and docs say level II. Rec: make it level II. Alt: keep level I and fix the docs. Answer:
- **DF5** (`mob-and-block-tweaks #5`): hitting a Wise Oak again while it blows does not restart the blow, as the docs
  say it should. Rec: keep the game, fix the docs. Alt: restart it. Answer:
- **DF6** (`worldgen/biomes #9`): the End's shadowlands have the right share, but from some spots the nearest is about
  2,500 blocks away (the test allows 1,500). Rec: accept it and raise the limit. Alt: spread them out, new worlds only.
  Answer:

## Only tests, docs or cleanup

- **DF7** (`potions/potions #5`): Luck with glowstone brews a strong Luck potion. The pack adds that recipe on purpose,
  but two tests say it must not exist. Rec: keep the potion, fix the tests. Alt: remove it. Answer:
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
