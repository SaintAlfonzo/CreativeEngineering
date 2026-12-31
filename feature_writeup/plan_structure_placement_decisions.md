<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Structure placement: open decisions

**Type:** decisions doc for [plan_structure_placement.md](plan_structure_placement.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

All of these are pinned (owner, 2026-12-31): they wait until their family is tuned.

**STP-D5. Village sizes for the dots.** The map knows where a village starts, not how many houses it gets; the game builds that from random pieces.

- a) (rec) One scratch run places every village kind about 50 times and writes down houses, villagers and width. The dots use the average per kind; the final seed gets its real sizes later.
- b) No run: three fixed sizes (house, village, town).

Answer:

**STP-D9. Structures that cannot generate.** List with reasons: plan section 1.1.

- a) (rec) Give the seven Towns and Towers members, the five botanist houses and the moss house a fitting biome of this world (iberian to savanna and dry hills, nilotic to desert rivers, rustic to forest, classic to plains, moss house to lush valley); leave the rest off.
- b) Take them out of the structure sets.
- c) Leave them as they are.

Answer:

**STP-D11. Settled regions.** Now 7 to 10 per world, 2 to 7 km² each, 12 to 13 % of the land ([seeds 34 to 36](seed_preview/structure_regions_34_36.png)). Every climate band but the frozen one has at least one.

- a) (rec) Keep number and size.
- b) Fewer and larger: about 6, 5 to 10 km².
- c) More and smaller: about 18, 1 to 3 km².

Answer:

**STP-D14. Judging closeness by traveling.** The clustered world is not in the game yet (`biomes #34`).

- a) (rec) Wait for it, then you travel seed 35 on foot, by horse and by ship along routes the map draws, and note too close, right or too far.
- b) Now, on a normal world with the trial rates, for a first feeling of distances only.

Answer:

**STP-D15. Mushroom islands.** Two per world, 1.0 to 1.5 and 0.3 to 0.8 km², purple at the edges of [seeds 34 to 36](seed_preview/structure_regions_34_36.png) and [47 to 49](seed_preview/structure_regions_47_49.png). They take the emptiest sea, often a corner in the frozen north. The change also alters 3 to 5 % of the map of your reference seeds 34 to 36, mostly one biome for a similar one.

- a) (rec) Take it over, the smaller island at least 0.6 km² so that it can hold a village too, and save the references again.
- b) The same, but not in the frozen sea.
- c) Only for new seeds; 34 to 36 stay exactly as they are, with their one small mushroom island.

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
