<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Structure placement: open decisions

**Type:** decisions doc for [plan_structure_placement.md](plan_structure_placement.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

Pinned (owner, 2026-12-31), until their family is tuned: D5, D14, D16, D21 to D24. New: D27 to D31.

**STP-D5. Village sizes for the dots.** The map knows where a village starts, not how many houses it gets; the game builds that from random pieces.

- a) (rec) One scratch run places every village kind about 50 times and writes down houses, villagers and width. The dots use the average per kind; the final seed gets its real sizes later.
- b) No run: three fixed sizes (house, village, town).

Answer:

**STP-D14. Judging closeness by traveling.** The clustered world is not in the game yet (`biomes #34`).

- a) (rec) Wait for it, then you travel seed 35 on foot, by horse and by ship along routes the map draws, and note too close, right or too far.
- b) Now, on a normal world with the trial rates, for a first feeling of distances only.

Answer:

**STP-D16. Thinner still.** With half at sea there are about 6,900 sea ruins and 310 ships per world ([before and after](seed_preview/structure_compare_aquatic.png)); on land about 1,500 ruins and 750 dungeons ([before and after](seed_preview/structure_compare_land.png)).

- a) (rec) A quarter of today for sea ruins and for ruins on land, a third for ships and dungeons.
- b) Stay at half until you have traveled a world.
- c) A quarter for everything but monuments.

Answer:

**STP-D21. Ruins by land.** Table: plan section 5.5.

- a) (rec) Many in jungle, swamp and dark forest; medium in forest, savanna, mesa and desert; few in plains, cold and flower; very few in mountains and frozen land.
- b) Many in all wilderness, few in all settled land, whatever the biome.
- c) Both: a by biome, then doubled in wilderness.

Answer:

**STP-D22. Houses and camps by land.** 

- a) (rec) Most in forest, cold and savanna, some in plains and along coasts, few in desert, mountain and frozen, almost none in jungle and swamp; none inside settled regions.
- b) The same, but also inside settled regions.
- c) Even everywhere, only fewer.

Answer:

**STP-D23. Sky villages.** About 125 per world today, counting those with small islands around them.

- a) (rec) About 20 per world: 14 over sea, 200 to 1,000 blocks from a shore, 6 over land; 1,500 blocks or more from the border and 2,000 from each other.
- b) About 40 with the same rules.
- c) About 8, as rare landmarks.

Answer:

**STP-D24. Order of tuning.** 

- a) (rec) Wilderness, ships and sea, ruins, houses and camps, sky, pillagers, dungeons, then settled regions, settlements, way signs. You approve each one on the six seeds before the next.
- b) All families at once, then corrections.

Answer:

**STP-D27. Graveyard islands per world.** Each world has 7 or 8 unique islands that would do ([close up](seed_preview/ship_graveyards.png)).

- a) (rec) 3 per world, at least 4,000 blocks apart.
- b) 1 per world, as a landmark.
- c) Every unique island.

Answer:

**STP-D28. Ships in total.** About 625 per world today. Table: plan section 5.6.

- a) (rec) As on the [trial map](seed_preview/ship_trial.png): about 270 to 310 starts at sea, plus 34 to 36 pillager boats in rivers and off villages.
- b) About 150 at sea.
- c) As many as today.

Answer:

**STP-D29. Share of the wreck states.**

- a) (rec) Full 15 %, partial 45 %, debris 40 %: a whole wreck is a find.
- b) A third each.
- c) Full 40 %, partial 40 %, debris 20 %.

Answer:

**STP-D30. Driftwood flotillas.** 1,120 to 1,200 per world with half of today's starts, against 270 to 310 ships and rafts at sea ([map](seed_preview/ship_trial.png)).

- a) (rec) A quarter of what is drawn, about 300.
- b) As drawn.
- c) A quarter, and mostly within 600 blocks of a coast like the wrecks.

Answer:

**STP-D31. Patches of wrecks and debris.** Groups of 3 to 8 wrecks exist already and stand at random, 57 to 93 per world as drawn.

- a) (rec) These are the patches; their places stay random.
- b) Fewer of them, in places you name.
- c) Both: these, and patches in places you name.

Answer:
