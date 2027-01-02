<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Structure placement: open decisions

**Type:** decisions doc for [plan_structure_placement.md](plan_structure_placement.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

Pinned (owner, 2026-12-31), until their family is tuned: D5, D14, D16, D21 to D24. New: D50 to D57.

**STP-D50. An impact crater that reaches into shallow sea.** You wanted them to sometimes overlap into shallows. They look for the deepest places far from shores, so on three seeds none does, 780 blocks is the nearest. [Map](seed_preview/meteorites_35.png).

- a) (rec) One crater per world is put at the edge of the deep sea, so that it cuts a bay of deep sea into the shallows; the others stay.
- b) All stay at the deepest places.

Answer:

**STP-D51. Ravines at the border of deep and shallow sea.** At 1 in 30 chunks they cover about 13 % of the floor there and often cross. [Close-ups](seed_preview/sea_35_close.png).

- a) (rec) 1 in 60: 7 % of the floor, about 10,500 per world.
- b) Stay at 1 in 30, about 16,000.
- c) 1 in 120: single ravines, about 7,500.

Answer:

**STP-D52. Ravines through coral reefs.** About 350 cut into reefs on seed 35, which puts magma and whirlpools between the corals. [Close-ups](seed_preview/sea_35_close.png), second picture.

- a) (rec) No ravines in reefs; they end 20 blocks before one.
- b) Ravines cut through reefs, without magma there.
- c) As drawn.

Answer:

**STP-D53. Sunken wrecks and ravines.** Your rule names ruins and boats, not wrecks.

- a) (rec) As drawn: partial and full wrecks keep 30 blocks from ravines, debris may lie in them.
- b) A few full wrecks per world hang across a ravine or lie broken in it, as a find.
- c) No rule for wrecks.

Answer:

**STP-D54. How much kelp.** The maps give kelp to 35 % of the sea, 20 % of the warm sea. [Sea floor](seed_preview/sea_35_floor.png).

- a) (rec) 35 %, and thinner in the deep: half as many forests there.
- b) 35 % everywhere, as drawn.
- c) 20 %: kelp forests as a place to look for.

Answer:

**STP-D55. The other treasure and explorer maps.** Villagers' monument maps search 1,600 blocks; of 122 coastal villages on seed 35 13 % have a monument that near, 93 % within 5,000. Hopo's chests also hold maps to shipwrecks, sea ruins and mineshafts.

- a) (rec) Monument maps search 5,000 blocks; Hopo's maps work like treasure maps: unread, 2,500 blocks, the same message.
- b) All maps 2,500 blocks.
- c) Only treasure maps change.

Answer:

**STP-D56. Two maps, one treasure.** A player with two unread maps uses both at the same place. The nearest unopened treasure is the same.

- a) (rec) The second map skips a treasure this player already holds a read map to, and shows the message when no other is near.
- b) Both lead to the same chest.

Answer:

**STP-D57. What to build now.** The clustered world is not in the game yet (`biomes #34`); placement waits for it. These parts do not need it: unread treasure maps with message and Lootr (`lootr #3`), the kelp tag in all recipes (`ocean-foods #6`), frozen monuments (`structures/new #6`), sand and gravel of the local seabed (`terrain-adaptation #3`).

- a) (rec) Treasure maps and the kelp tag now, the rest with the placement.
- b) All four now.
- c) Nothing until the placement rules are final.

Answer:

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
