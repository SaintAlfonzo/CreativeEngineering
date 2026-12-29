<!-- SPDX-License-Identifier: GPL-3.0-only -->
# 1.4.0 leftovers: open decisions

**Type:** decisions doc for [plan_1.4.0_leftovers.md](plan_1.4.0_leftovers.md). Only questions still waiting on the
owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

Open (2026-12-29; the owner answers these through another session). Until answered, the rows named wait and the rest goes on.

| Id | Row | Question | Options | Answer |
|---|---|---|---|---|
| LD1 | `structures/rates-and-groups #1` (L15) | How many underground structures? Today 54 per 1000 chunks, lush caves 122. Table: [underground_rates.md](todo/leftovers_1_4_0/underground_rates.md) | **B, a third fewer (rec):** 35 in all, lush caves 27, rare dungeons as rare as today. A, same totals: 54, lush caves 99. C, about half: 26, lush caves 20, long empty tunnels | |
| LD2 | same row | The underground bunker never generates today (0 of 331 grid slots; its biome list has only surface biomes). Let it? | **Leave it out (rec).** Let it generate: about one per 25 x 25 chunks, its mod's rate | |
| LD3 | `misc-gameplay #7` (L17, L18) | Does running out of air hurt everywhere in the End, islands and End cities included? | Everywhere: 45 s of air, then 1 heart every 3 s on any End trip without a diving helmet and filled backtank. Only below Y 0: bubbles run down everywhere, an empty bar does no damage on the islands | |
| LD4 | `tooltips #29` (L8) | Are the 17 tip families right? List with examples: [tip_families.md](todo/leftovers_1_4_0/tip_families.md). 17 is the most that fits the book's first page | **Use the list (rec).** Or 12 broader families (Caves with Travel, Potions with Cooking, Villages with Monsters, Tools with Combat, Storage with Building) | |

## Agent defaults (unconfirmed)

- `tooltips #29`: Nether and End tips stay hidden in the book until the first visit, as on the loading screen; the book is no
  librarian gift; loot chance 20% per library chest, 30% per librarian house chest, 2% per dungeon chest.
