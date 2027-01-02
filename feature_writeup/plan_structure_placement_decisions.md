<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Structure placement: open decisions

**Type:** decisions doc for [plan_structure_placement.md](plan_structure_placement.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

Pinned (owner, 2026-12-31), until their family is tuned: D5, D14, D21 to D24. Open from the sea round of 2027-01-02, for the next ocean session: D58 to D63.

**STP-D5. Village sizes for the dots.** The map knows where a village starts, not how many houses it gets; the game builds that from random pieces.

- a) (rec) One scratch run places every village kind about 50 times and writes down houses, villagers and width. The dots use the average per kind; the final seed gets its real sizes later.
- b) No run: three fixed sizes (house, village, town).

Answer:

**STP-D14. Judging closeness by traveling.** The clustered world is not in the game yet (`biomes #34`).

- a) (rec) Wait for it, then you travel seed 35 on foot, by horse and by ship along routes the map draws, and note too close, right or too far.
- b) Now, on a normal world with the trial rates, for a first feeling of distances only.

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

**STP-D58. Polar kelp in the frozen sea.** STP-236 says "only in deep oceans of cold" and names no kelp for the frozen band. The [sea floor map](seed_preview/sea_35_floor.png) has polar kelp there, shallow and deep, as STP-217 ruled.

- a) (rec) Keep it in the whole frozen sea. It is the only kelp there.
- b) Only in the deep frozen sea; the shallow one has no kelp.
- c) None in the frozen sea; polar grows in the deep cold sea alone.

Answer:

**STP-D59. Shallow sea of the hot band.** By STP-236 no kelp but thorny grows there; a fishing net in a warm ocean gives no kelp. Coral reefs cover a third of it.

- a) (rec) Leave it to reefs, seagrass and sea pickles.
- b) Tongue kelp in the hot shallows too, as before.

Answer:

**STP-D60. What one sea grape in a kelp patch is.** The [textures](renders/structures/sea_grapes.png) show both plants.

- a) (rec) The whole plant, three stem blocks with the fruit on top: 3 kelp and 1 sea grape.
- b) The small wild plant, one block: 1 kelp and 1 sea grape.

Answer:

**STP-D61. Rafts in the frozen sea.** STP-247 says 0.35 times the ships and rafts; STP-109 left rafts out of frozen seas, so the [map of ships](seed_preview/ships_35_inhabited.png) has none of their own there.

- a) (rec) None until frozen rafts exist (`structure-rates-and-groups #23`).
- b) 0.35 times the rate of open water now.

Answer:

**STP-D62. Treasure chests with three Hearts of the Sea.** Three times the yield (STP-245) makes three of the one rare item too.

- a) (rec) Keep it until treasure gets its own loot (`loot-tables #13`).
- b) One heart, everything else three times.

Answer:

**STP-D63. Numbers the agent picked.** They show on the [close-ups](seed_preview/sea_35_close.png), the [meteorites](seed_preview/meteorites_35.png) and the [wrecks](seed_preview/ships_35_wrecks.png).

| What | Number |
|---|---|
| Magma rocks in an impact crater | one about every 35 blocks |
| Rocks near another meteorite | 3 to 7, to one side |
| Large wrecks within 250 blocks of cliffs, against other coasts | 11.6 and 1.7 per km² |
| Kelp patch that counts as large | 140 x 140 blocks |
| Straits with a blockade | 35 %, 9 on seed 35 |

- a) (rec) Keep them and judge in the game.
- b) Name the ones to change.

Answer:
