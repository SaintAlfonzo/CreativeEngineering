<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Structure placement: open decisions

**Type:** decisions doc for [plan_structure_placement.md](plan_structure_placement.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

Pinned (owner, 2026-12-31), until their family is tuned: D5, D14, D16, D21 to D24. New: D40 to D49.

**STP-D40. Craters: meteorite, depth, place.** An AE2 meteorite is 4 to 16 blocks across, a dot in a crater of 700 to 1,000 blocks. The three seeds have no crater that reaches into shallow sea, because the deepest places are far from it. [Map](seed_preview/meteorites_35.png), plan section 5.12.

- a) (rec) The crater floor 15 blocks under the deep floor around it, with a low rim and a slope of 60 to 80 blocks. In the middle a broken meteorite of 30 to 40 blocks, half sunk, made of several AE2 spheres, with sky stone rubble over the floor. One crater per world is put at the edge of the deep sea, so that it cuts into the shallows.
- b) The same, all craters at the deepest places.
- c) One normal AE2 meteorite in the middle.

Answer:

**STP-D41. What may stand in a crater.** Everything comes after the crater, so ruins could stand in it as if the impact never happened.

- a) (rec) No ruins, towns, monuments, fossils or cabins inside or within 100 blocks. Kelp and seagrass thin at the rim, none in the middle. Magma and bubble columns around the meteorite.
- b) Everything as elsewhere, only deeper.

Answer:

**STP-D42. Ruins around volcanoes.** Ruins with magma: plan section 5.14. All volcanoes stand in lukewarm or warm sea, where vanilla's warm ruins belong; 8 of those 12 have magma.

- a) (rec) Vanilla's warm ruins with magma (4 big, 4 small), 10 to 20 in the sea within 500 blocks of each volcano, on top of the normal small ruins.
- b) Cold stone ruins with magma as well, as an exception to the climate rule: darker, closer to basalt.

Answer:

**STP-D43. Number of treasures, and their maps.** Wrecks and sea ruins hold maps to the nearest buried treasure, searched up to about 800 blocks away. 60 treasures: 14 % of the sea has one that close; 150: 27 %; 300: 35 %. The rest of the maps would stay blank.

- a) (rec) 150 per world, and maps search 4,000 blocks, so that nearly every map leads somewhere, often far.
- b) 60 per world, and maps search the same 4,000 blocks.
- c) About 550 as today, moved to the new places.

Answer:

**STP-D44. Number of ravines.** Upgrade Aquatic cuts one in every 30 chunks, about 43,800 per world or one every 90 blocks, each about 25 blocks deep with a quarter of its floor magma (from its code). Monuments and towns can end up over one.

- a) (rec) One in 30 chunks within 150 blocks of the border between deep and shallow sea, one in 200 elsewhere, deep warm sea included: about 15,000. Half of the floor magma. None under monuments, fortresses, towns, or in craters.
- b) As many as today, with more magma.
- c) Only at the border.

Answer:

**STP-D45. Boulders, and whirlpools.** A magma block under open water makes a column that pulls boats down, up to the surface. Under floating islands stand merchants and driftwood.

- a) (rec) Boulders 6 to 14 blocks wide, sunk by a third to a half, in clumps of 3 to 7. Per world: 12 clumps around each volcano, 1 to 3 under each floating island, 60 in the deep. Whirlpools stay, but none within 100 blocks of ship groups, ports, or straits.
- b) The same, with whirlpools everywhere.
- c) No whirlpools over boulders: magma only on their sides.

Answer:

**STP-D46. Number of corpses.** Today about 37,400 per world, one every 100 blocks of sea floor and 30 times as many as small ruins.

- a) (rec) About 3,700, one every 300 blocks.
- b) As today.
- c) About 1,200, as many as small ruins.

Answer:

**STP-D47. Where the five kelps grow.** Four of them grow nowhere today and cannot be had in survival. Plan section 5.15.

- a) (rec) Polar in frozen and cold sea, vanilla in cold and normal, ochre in normal, thorny in lukewarm, tongue in lukewarm and warm away from reefs; forests of one kind, mixed at their edges. All five in one tag for every recipe but their own blocks.
- b) Vanilla everywhere as today, the others as rare patches.
- c) Decide with the kelp review.

Answer:

**STP-D48. Left from last round.** Not in your last answers.

- a) (rec) Sunken towns 300 blocks from ship graveyards; no ruins on coral reefs; no ruins in lakes and rivers until the lakes and rivers are finished.
- b) Towns and reefs without a rule; one small stone ruin in lakes of 0.1 km² or more.

Answer:

**STP-D49. Which features get onto the maps.** All icons are square. Small features would cover the sea.

- a) (rec) Three maps of seed 35: ruins, towns, monuments and fortresses; fossils, cabins, corpses, treasure and geodes; sea floor with reefs, ravines, boulders, craters and kelp as tinted areas. Icebergs, pickles, shells and icicles only as numbers. Drawn together with the ship maps.
- b) Every feature on a map of its own.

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
