<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Structure placement: open decisions

**Type:** decisions doc for [plan_structure_placement.md](plan_structure_placement.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

Pinned (owner, 2026-12-31), until their family is tuned: D5, D11, D14, D16, D21 to D24. New: D9, D25, D26.

**STP-D5. Village sizes for the dots.** The map knows where a village starts, not how many houses it gets; the game builds that from random pieces.

- a) (rec) One scratch run places every village kind about 50 times and writes down houses, villagers and width. The dots use the average per kind; the final seed gets its real sizes later.
- b) No run: three fixed sizes (house, village, town).

Answer:

**STP-D9. Structures you asked to see.** All pictures and what they are built of: plan section 1.6. None of them can spawn today.

| Structure | rec |
|---|---|
| Iberian [village](renders/structures/exclusives_village_iberian.png), [outpost](renders/structures/exclusives_pillager_outpost_iberian.png) | savanna and warm dry hills |
| Nilotic [village](renders/structures/exclusives_village_nilotic.png) | savanna and oases by a river |
| Rustic [village](renders/structures/exclusives_village_rustic.png), [outpost](renders/structures/exclusives_pillager_outpost_rustic.png) | forest and birch |
| [Moss house](renders/structures/farmers_moss_house_pieces.png) | flower biomes, with the floral houses |
| [Carp house](renders/structures/farmers_carp_house_pieces.png) | with the other fish ponds of the same mod |
| [Eugene's castle](renders/structures/castle.png), 45 x 42 blocks, 55 high | plains and forest, about one per world |
| [Aether](renders/structures/farmers_aether_pieces.png) and [Undergarden](renders/structures/farmers_undergarden_pieces.png) houses | stay off: 96 to 97 % of their blocks are not in the pack |

- a) (rec) All as in the table.
- b) Name the ones you want, with another biome where you like.

Answer:

**STP-D11. Settled regions.** Now 5 to 7 per world, 2 to 6 km² each, 7 to 8 % of the land, less than before because wilderness grew ([seeds 34 to 36](seed_preview/structure_regions_34_36.png)). Every climate band but the frozen one has at least one.

- a) (rec) Keep number and size.
- b) Fewer and larger: about 6, 5 to 10 km².
- c) More and smaller: about 18, 1 to 3 km².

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

**STP-D25. Badlands villages and savanna.** The [badlands village](renders/structures/village_badlands.png) is orange terracotta, the [wooded badlands village](renders/structures/village_wooded_badlands.png) four tents of wool and dark oak. Both may stand in deserts now.

- a) (rec) The tents to savanna as well and out of the desert, the terracotta village in badlands and desert.
- b) Both in badlands, desert and savanna.
- c) Both in badlands and savanna, not in the desert.

Answer:

**STP-D26. Villages without settled land.** Swamp villages have no settled land on any of the three worlds, mushroom villages neither, the vanilla snowy village none on seed 34 (plan section 1.4).

- a) (rec) They spawn as remote or extreme settlements, at least one of each kind per world.
- b) Each gets a small settled area of its own.
- c) They may be missing from a world.

Answer:
