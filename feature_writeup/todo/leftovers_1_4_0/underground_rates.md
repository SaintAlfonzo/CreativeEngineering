<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Underground structure rates: before and after (ruling L15, 2026-12-29)

Row `structures/rates-and-groups #1`, [plan](../../plan_1.4.0_leftovers.md) L15,
[brief](../../briefs/structures_rates-and-groups.md) "#1". Nothing is built. The owner picks A, B or C; section 5 builds it.

## 1. The pick

Structures per 1000 chunks (an area of about 506 x 506 blocks). "Gap" = the least distance between two starts of the group.

| Option | Dungeon grid (spacing / separation, gap) | Cabin grid | Dungeons: typical ground / most crowded | Cabins: typical / most crowded (lush caves) | All land and sea together |
|---|---|---|---|---|---|
| Today | none | none | 20 / 33 | 29 / 122 | 54 |
| A same totals | 6 / 3, 64 blocks | 3 / 1, 32 blocks | 21 / 24 | 31 / 99 | 54 |
| **B a third fewer** | 8 / 4, 80 blocks | 6 / 3, 64 blocks | 14 / 15 | 22 / 27 | 35 |
| C about half | 9 / 5, 96 blocks | 7 / 4, 80 blocks | 11 / 12 | 16 / 20 | 26 |

Typical ground: dungeons = land with no local dungeon; cabins = Terralith's deep caves, the commonest cave biome. Most
crowded for dungeons = frostfire caves (under 1 % of caves).

**What a player notices**
- **A:** almost the same number of finds. Two of the same group can still stand wall to wall. Lush caves stay packed.
- **B:** lush caves stop being a village: one building per 6 x 6 chunks instead of one per 3 x 3. Elsewhere the ancient dungeon
  goes from one about every 115 blocks to one every 140, the deepslate cabin from 128 to 146. The rare dungeons stay as rare.
- **C:** long tunnels with nothing in them happen. Ancient dungeon every 160 blocks, deepslate cabin every 175; the bone
  dungeon and the crypts at half of today, which is their mod's own rate.

**Recommended: B.** Two structures make up most of the total (ancient dungeon 19 and deepslate cabin 16 of the 54), and lush
caves hold the only real crowding. B cuts those and leaves the rare dungeons alone. Against the mods' own rates: ancient
dungeon 1.3x (today 1.9x), deepslate cabin 0.8x (1.0x), and the four lush-cave buildings about 2.5x to 4x (today 6x to 13x; C
about 2x). That is above the 1x to 2x the brief suggests for the lush caves, so take C if they should be near the mod's own
rate. A needs grids so small that the group hardly separates anything.

## 2. Every member

"1 per N" = one per N x N chunks **in biomes where it can start**. In brackets: per 1000 chunks of the whole Overworld.

| Dungeon | Mod's own grid | Today | A | B | C |
|---|---:|---:|---:|---:|---:|
| Ancient dungeon `philipsruins:ancient_dungeon` | 10 | 7.2 (19.5) | 7.2 (19.4) | 8.8 (12.9) | 10 (9.7) |
| Small dungeon `betterdungeons:small_dungeon` | 10 | 10 (0.55) | 10 | 10 | 10 |
| Bone dungeon `philipsruins:bone_dungeon` | 61 | 44 (0.42) | 44 | 44 | 63 (0.21) |
| Skeleton dungeon `betterdungeons:skeleton_dungeon` | 46 | 48 (0.34) | 50 | 48 | 48 |
| Ancient crypt `philipsruins:ancient_crypt` | 80 | 58 (0.10) | 55 | 58 | 80 (0.05) |
| Antiquus crypta `philipsruins:antiquus_crypta` | 90 | 67 (0.08) | 62 | 69 | 98 (0.04) |
| Frosted dungeon `terralith:underground/frosted_dungeon` | 9 | 9.1 (0.06) | 9.1 | 9.1 | 9.3 |
| Sculk dungeon `philipsruins:sculk_dungeon` | 104 | 106 (0.01) | 106 | 106 | 108 |
| Underground bunker `underground_bunkers:underground_bunker` | 25 | **never** | never | never | never |

| Cabin | Mod's own grid | Today | A | B | C |
|---|---:|---:|---:|---:|---:|
| Deepslate cabin `subterrestrial:deepslate_cabin` | 8 | 8.0 (15.5) | 8.0 | 9.1 (12.0) | 11 (8.4) |
| Oak cabin `terralith:underground/oak_cabin` | 16 | 4.1 (4.3) | 4.1 | 9.7 (0.76) | 11 (0.61) |
| Cave witch hut `terralith:underground/witch_hut` | 23 | 5.5 (4.7) | 5.5 | 10 (1.4) | 13 (0.79) |
| Sunken tower `terralith:underground/sunken_tower` | 22 | 8.6 (1.6) | 8.7 | 13 (0.72) | 16 (0.49) |
| Giant bee hive `terralith:underground/giant_bee_hive` | 35 | 13 (0.79) | 13 | 17 (0.41) | 20 (0.31) |
| Mining outpost `terralith:underground/mining_outpost` | 13 | 11 (1.5) | 11 | 13 (1.2) | 14 (1.0) |
| Old refinery `terralith:underground/old_refinery` | 18 | 18 (0.86) | 18 | 18 | 18 |
| Default cabin `subterrestrial:default_cabin` | 8 | 8.4 (0.66) | 8.4 | 9.0 (0.57) | 11 (0.39) |
| Jungle cabin `subterrestrial:jungle_cabin` | 7 | 7.7 (1.1) | 7.7 | 9.9 (0.63) | 11 (0.52) |
| Desert cabin `subterrestrial:desert_cabin` | 7 | 8.9 (0.30) | 8.9 | 9.5 (0.26) | 12 (0.18) |
| Ice cabin `subterrestrial:ice_cabin` | 6 | 7.2 (0.37) | 7.2 | 8.0 (0.30) | 9.3 (0.22) |
| Taiga cabin `subterrestrial:taiga_cabin` | 7 | 9.0 (0.12) | 9.0 | 9.7 (0.11) | 12 (0.07) |
| Mesa cabin `subterrestrial:mesa_cabin` | 6 | 8.5 (0.03) | 8.5 | 9.3 (0.02) | 11 (0.02) |
| Ocean cabin `subterrestrial:ocean_cabin` | 10 | 16 (1.4) | 16 | 18 (1.2) | 21 (0.82) |
| Buried ruins `philipsruins:underground_structures` | 104 | about 230 (0.00) | same | same | same |

## 3. Odd rates and changes since the brief (2026-10-21)

- **Old multiplier leftovers** (rate against the mod's own): oak cabin and cave witch hut 13.4x, bee hive and sunken tower
  5.7x, sculk dungeon and buried ruins 6.7x, ancient dungeon, bone dungeon and both crypts 2x. The "15.6x" of Philip's
  underground set was the older figure; 6.7x is today's.
- **Underground bunker never starts:** 0 of 331 grid slots in the census. It starts at y -20, where the biome is a cave biome,
  and its list holds only surface biomes. Extra question below.
- **Sculk dungeon and buried ruins** have a high rate on paper but only 3 starts in 198,000 chunks: deep dark only, and most
  tries there find no start. The groups do not change that.
- **Out of the groups:** lost soul dungeon (already in `nether_ruins`) and lost soul city (Nether now, waits for
  `structure-rates-and-groups #2`). Farmer's Structures' ratatouille and squid houses are tagged underground but are in
  `remote`. Mineshafts, strongholds, ancient city and buried treasure stay on their own grids, as in the brief.
- **Old refinery** was halved by the owner for 1.4.0; every option keeps that rate.

**Extra question: let the underground bunker generate?** Adding it to the `land/any/deep` biome fit makes it start, about one
per 25 x 25 chunks (its mod's rate; weight 110 in B). Default if not answered: no, it stays absent as it is now.

## 4. Where the numbers come from

- **Today** is measured: `/cwglocate census` of 3 squares of 257 x 257 chunks, 2026-12-15 and 2026-12-24
  (`perf/runs/r1215s/s05/wge04b_census_*.json`, `perf/runs/r1224/evidence/w2_locate_census.json`). The refinery was measured
  before its cut, so its number is worked out from the new frequency.
- **A, B, C** are calculated from the measured chance that each member fits a slot. The same calculation gives 33.2 cabins
  per 1000 chunks for today; the census found 32.9, or 32.1 with the refinery cut. Expect up to 20 % off per member, more for the rare ones.
- **`structure_group_estimates.md` will show other numbers after the build.** It counts the small dungeon and the surface-biome
  cabins as able to start under all of their biomes; the census shows the small dungeon fits about 1 slot in 17. So for B it
  prints the ancient dungeon as 1 per 10 and the skeleton dungeon as 1 per 75. Do not retune to that file; check with a census.
- The plain sync (`gen_structure_groups.py` without the values below) would pick grids 5 / 2 and 2 / 1: too small to be useful.

## 5. Build (the same steps for every option)

Run from the repo root with `O` set to the pick. It edits three places; the sync then removes the old standalone entries.

```python
import json, collections
O = 'B'
W = 'kubejs/generation_scripts/worldgen/'
GRID = {'A': ((6, 3), (3, 1)), 'B': ((8, 4), (6, 3)), 'C': ((9, 5), (7, 4))}
P, B, T, S = 'philipsruins:', 'betterdungeons:', 'terralith:underground/', 'subterrestrial:'
# weight per option A, B, C; frequency is 1.0 except the two in FREQ
DUNGEONS = {P+'ancient_dungeon': (1000, 1000, 1000), B+'small_dungeon': (490, 1600, 3500), P+'bone_dungeon': (4, 20, 10),
	B+'skeleton_dungeon': (3, 17, 20), P+'ancient_crypt': (3, 13, 7), P+'antiquus_crypta': (2, 8, 4), P+'sculk_dungeon': (11, 40, 50),
	T+'frosted_dungeon': (720, 3600, 20000), 'underground_bunkers:underground_bunker': (4, 20, 20)}
CABINS = {S+'deepslate_cabin': (1000, 100, 100), T+'oak_cabin': (4450, 1000, 800), T+'witch_hut': (1520, 600, 300),
	T+'sunken_tower': (750, 500, 300), T+'giant_bee_hive': (330, 250, 170), T+'mining_outpost': (92, 48, 61),
	T+'old_refinery': (34, 22, 33), S+'default_cabin': (180, 140, 120), S+'jungle_cabin': (720, 800, 800),
	S+'desert_cabin': (260, 300, 240), S+'ice_cabin': (390, 1000, 900), S+'taiga_cabin': (260, 300, 240),
	S+'mesa_cabin': (390, 1000, 900), S+'ocean_cabin': (107, 60, 57), P+'underground_structures': (6, 5, 5)}
FREQ = {P+'ancient_dungeon': (0.74, 0.92, 0.87), S+'deepslate_cabin': (0.167, 0.62, 0.6)}
TAGS = {'underground_dungeons': ('Underground dungeons, all mods, on one grid (rates-and-groups #1).',
		[B+'skeleton_dungeon', B+'small_dungeon', '#dungeon/underground_modded', 'underground_bunkers:underground_bunker']),
	'underground_cabins': ('Underground cabins and other cave buildings on one grid (rates-and-groups #1).',
		['#type/underground', '!minecraft:buried_treasure', '!farmers_structures:ratatouilles', '!farmers_structures:squids'])}
read = lambda f: json.load(open(W + f), object_pairs_hook=collections.OrderedDict)
tags, groups, n = read('structure_tags.json'), read('structure_groups.json'), 'ABC'.index(O)
for i, (g, members, salt, rank) in enumerate((('underground_dungeons', DUNGEONS, 551109497, 55), ('underground_cabins', CABINS, 768482474, 50))):
	note, values = TAGS[g]
	tags['tags']['group/' + g] = {'note': note, 'values': values}
	groups['groups'][g] = {'note': note, 'placement': {'spacing': GRID[O][i][0], 'separation': GRID[O][i][1], 'salt': salt},
		'structures': {m: {'weight': w[n], 'frequency': FREQ[m][n] if m in FREQ else 1.0, 'fit_keep': False,
			'tuned': 'owner pick ' + O + ' (L15), from the measured census'} for m, w in members.items()}}
	groups['priority']['groups'][g] = rank
for f, d in (('structure_tags.json', tags), ('structure_groups.json', groups)):
	open(W + f, 'w').write(json.dumps(d, indent=2) + '\n')
```

Then `python3 tools/gen_structure_groups.py` (sync and estimates), `node tools/structure_tuning_sim.js` (expect 20 groups, 293
ranked structures, no error) and `tools/test_structure_groups.sh`. New chunks only. Risk to watch: ranks make the game predict
these small grids around every lower-ranked structure, so compare a pregen time before and after; without the two rank lines
the grids still work, only the overlap check between the groups is off.
