<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Structure placement: open decisions

**Type:** decisions doc for [plan_structure_placement.md](plan_structure_placement.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

**STP-D5. Village sizes for the dots.** The map knows where a village starts, not how many houses it gets; the game builds that from random pieces.

- a) (rec) One scratch run places every village kind about 50 times and writes down houses, villagers and width. The dots use the average per kind; the final seed gets its real sizes later.
- b) No run: three fixed sizes (house, village, town).

Answer:

**STP-D7. How the rules get into the game.** Distances to coast, river and ridge and the regions are known to the map tool, not to the game.

- a) (rec) The tool writes one small file per seed with regions, distances and fixed places; the game looks them up. Exactly what the map shows, but a world with another seed has only the simple rules.
- b) The game works everything out itself for any seed. More Java, slower world creation, and rivers and ridges only roughly.

Answer:

**STP-D8. Kinds that are still missing.** Six or seven kinds per seed get no start by chance, such as the cherry pillager tower, the snowy beach outpost and the fisher campsite.

- a) (rec) Best random grid first; what is still missing gets one fixed place in a fitting biome.
- b) Best random grid only; a kind may be missing.
- c) Fixed places for everything rare, chosen by you on the map.

Answer:

**STP-D9. Structures that cannot generate.** List with reasons: plan section 1.1.

- a) (rec) Give the seven Towns and Towers members, the five botanist houses and the moss house a fitting biome of this world (iberian to savanna and dry hills, nilotic to desert rivers, rustic to forest, classic to plains, moss house to lush valley); leave the rest off.
- b) Take them out of the structure sets.
- c) Leave them as they are.

Answer:

**STP-D10. More wilderness biomes.** Settlements may stand in these today, but they are rough or strange: eroded badlands, bryce canyon, desert spires, dunes, gravel desert, caldera, yellowstone, amethyst canyon, white cliffs, ice marsh, warped mesa, mirage isles, swamps, jungle mountains. Dark forest and stony shore accept none today and are not in the list.

- a) (rec) Add dark forest, eroded badlands, bryce canyon, desert spires, caldera, yellowstone, amethyst canyon, white cliffs, warped mesa and jungle mountains.
- b) Add all of them, swamps and dunes too.
- c) Keep the list as it is.

Answer:

**STP-D11. Settled regions.** Now 8 to 12 per world, 2 to 7 km² each, 15 to 17 % of the land ([seeds 34 to 36](seed_preview/structure_regions_34_36.png), [47 to 49](seed_preview/structure_regions_47_49.png)). Every climate band has at least one, the frozen north and the desert too.

- a) (rec) Keep number and size.
- b) Fewer and larger: about 6, 5 to 10 km².
- c) More and smaller: about 18, 1 to 3 km².
- d) As now, but none in the frozen north and at most one in the desert.

Answer:

**STP-D12. Floating islands.** You named them as wilderness, but the pack has sky villages, which float by themselves.

- a) (rec) The four skyland biomes stay empty; sky villages keep floating over other land.
- b) Sky villages may also be over skylands.
- c) No sky villages over any wilderness.

Answer:

**STP-D13. What else follows the regions.** The map can make any group rarer or more common in settled land and in wilderness.

- a) (rec) Ruins, dungeons and pillager forts more in the wilderness; way signs and lone houses more near settled land.
- b) Only settlements follow the regions.
- c) Pillagers around the edge of settled land, everything else even.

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
