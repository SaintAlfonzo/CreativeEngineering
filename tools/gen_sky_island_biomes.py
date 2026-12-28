#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Which floating island belongs over which biome: the island with the biome's most common tree (row sky-structures #1).

    python3 tools/gen_sky_island_biomes.py

Writes creativeWorldgen's biome tags data/creativeworldgen/tags/worldgen/biome/sky_island/<wood>.json and the table
feature_writeup/sky_islands_by_biome.csv. A biome in no tag gets the plain grass island; the table says why (no trees,
or a wood that Sky Structures has no island for) and names the island that could go there. Uses the biome and tree walker
of tools/gen_bee_nests.py, like tools/gen_wise_oak_biomes.py. SET holds the hand exceptions.
"""
import csv
import json
import re
import sys
from collections import defaultdict
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import gen_bee_nests as bn  # noqa: E402
import gen_crop_worldgen_table as g  # noqa: E402
import gen_wild_flowers as gw  # noqa: E402
import gen_wise_oak_biomes as wo  # noqa: E402

TAGS = g.INSTANCE / 'development/creativeWorldgen/src/main/resources/data/creativeworldgen/tags/worldgen/biome/sky_island'
TABLE = g.INSTANCE / 'feature_writeup/sky_islands_by_biome.csv'
WOODS = ('oak', 'birch', 'spruce', 'dark_oak', 'acacia', 'jungle')
# trees per chunk below this are strays (an oak on a river bank), not the biome's own
MIN_TREES = 0.2
# hand exceptions: biome -> wood, or None for the plain island
# vanilla's plains and meadow trees are placed from code and are oaks
SET = {'minecraft:plains': 'oak', 'minecraft:sunflower_plains': 'oak', 'minecraft:meadow': 'oak'}
# Biomes O' Plenty registers its trees in code, so the walker cannot read them: the island whose tree comes closest to what
# grows there, from knowledge of the mod. Suggestions only (could_take), no biome gets an island from this list
BOP = {'auroral_garden': 'spruce', 'bayou': 'oak', 'bog': 'spruce', 'cherry_blossom_grove': 'birch', 'clover_patch': 'oak',
	   'coniferous_forest': 'spruce', 'field': 'spruce', 'fir_clearing': 'spruce', 'floodplain': 'jungle', 'forested_field': 'spruce',
	   'fungal_jungle': 'jungle', 'highland_moor': 'oak', 'jade_cliffs': 'spruce', 'lavender_forest': 'oak', 'lush_desert': 'acacia',
	   'lush_savanna': 'acacia', 'maple_woods': 'spruce', 'marsh': 'oak', 'mediterranean_forest': 'spruce', 'muskeg': 'spruce',
	   'mystic_grove': 'oak', 'old_growth_woodland': 'dark_oak', 'ominous_woods': 'dark_oak', 'orchard': 'oak', 'origin_valley': 'oak',
	   'pasture': 'oak', 'prairie': 'oak', 'pumpkin_patch': 'dark_oak', 'rainforest': 'jungle', 'redwood_forest': 'spruce',
	   'rocky_rainforest': 'jungle', 'rocky_shrubland': 'oak', 'scrubland': 'acacia', 'seasonal_forest': 'oak',
	   'seasonal_orchard': 'oak', 'shrubland': 'oak', 'snowy_coniferous_forest': 'spruce', 'snowy_fir_clearing': 'spruce',
	   'snowy_maple_woods': 'spruce', 'tropics': 'jungle', 'wetland': 'spruce', 'wooded_scrubland': 'acacia', 'woodland': 'oak'}
# never over ground a floating island can meet
UNDERGROUND = {'minecraft:deep_dark', 'minecraft:dripstone_caves', 'minecraft:lush_caves', 'quark:glimmering_weald',
			   'biomesoplenty:glowing_grotto', 'biomesoplenty:spider_nest'}
# the nearest island for woods Sky Structures lacks, by look
NEAR = {'fir': 'spruce', 'redwood': 'spruce', 'pine': 'spruce', 'palm': 'jungle', 'mahogany': 'jungle', 'willow': 'oak',
		'mangrove': 'jungle', 'cherry': 'birch', 'umbran': 'dark_oak', 'hellbark': 'acacia', 'jacaranda': 'oak',
		'maple': 'oak', 'banana': 'jungle', 'wisteria': 'birch', 'dead': 'acacia', 'magic': 'birch'}
OTHER = ' with other leaves'
LOG = re.compile(r'"(?:[a-z0-9_.-]+:)?([a-z0-9_]+?)_(?:log|wood|trunk)"')


class WoodWalker(bn.Walker):
	"""A feature's trees by wood: {wood: trees per placement}."""

	def walk(self, v, seen):
		cfg = v.get('config') if isinstance(v, dict) else None
		if isinstance(cfg, dict):
			trunk = cfg.get('trunk_provider') or cfg.get('log_provider') or cfg.get('trunk') or cfg.get('log')
			if trunk is not None:
				out = defaultdict(float)
				woods = set(LOG.findall(json.dumps(trunk)))
				if 'trunk_placer' in cfg and bn.tree_nest_chance(cfg)[1]:
					return out
				leaves = json.dumps(cfg.get('foliage_provider') or cfg.get('leaves') or '')
				for w in woods:
					w = re.sub(r'^stripped_', '', w)
					own = f'{w}_leaves' in leaves.replace('minecraft:dark_oak', 'minecraft:DARK' if w == 'oak' else 'minecraft:dark_oak')
					out[w if own or len(leaves) < 3 else w + OTHER] += 1.0 / len(woods)
				return out
		return super().walk(v, seen)


def main():
	world = gw.load_world()
	for fid, data in wo.JAVA_FEATURES.items():
		world['placed'].setdefault(fid, ('Java (modeled)', data))
	for fid, picks in wo.JAVA_CONFIGURED.items():
		world['configured'].setdefault(fid, ('Java (modeled)', {'type': 'minecraft:random_selector', 'config': {
			'features': [{'chance': c, 'feature': f} for f, c in picks], 'default': wo.JAVA_DEFAULT[fid]}}))
	walker = WoodWalker(world)
	wt = (world['tags'], world['biome_files'], world['placed'], world['configured'], world['modifiers'],
		  world['bdata'], world['cache'])
	features, _ = g.feature_map(wt, lambda f: bool(walker.feature(f)), g.load_wild_crops())
	trees = defaultdict(lambda: defaultdict(float))
	for f, biomes in features.items():
		for wood, n in walker.feature(f).items():
			if isinstance(wood, str):
				for b in biomes:
					trees[b][wood] += n
	overworld = sorted(g.resolve_tag('minecraft:is_overworld', world['tags'], world['cache']))
	pick, rows = defaultdict(list), []
	for b in overworld:
		if b in UNDERGROUND or b.startswith('terralith:cave/'):
			continue
		counts = {w: n for w, n in trees[b].items() if n >= MIN_TREES}
		best = max(counts, key=counts.get) if counts else None
		known = {w: n for w, n in counts.items() if w in WOODS}
		wood = SET[b] if b in SET else best if best in WOODS else None
		if wood:
			pick[wood].append(b)
		best_wood = (best or '').replace(OTHER, '')
		bop = b.startswith('biomesoplenty:')
		could = BOP.get(b.split(':')[1], '') if bop else '' if wood else best_wood if best_wood in WOODS else NEAR.get(best_wood, max(known, key=known.get) if known else '')
		rows.append([b, wood or 'grass', ' '.join(f'{w}:{n:.2f}' for w, n in sorted(counts.items(), key=lambda x: -x[1])[:4]),
					 'set by hand' if b in SET else '' if wood else 'trees registered in code, not read' if bop else 'no trees' if not counts else f'no island with {best}', could])
	TAGS.mkdir(parents=True, exist_ok=True)
	for w in WOODS:
		(TAGS / f'{w}.json').write_text(json.dumps({'replace': False, 'values': [
			{'id': b, 'required': False} for b in pick[w]]}, indent=2) + '\n')
	with TABLE.open('w', newline='', encoding='utf-8') as f:
		out = csv.writer(f, lineterminator='\n')
		out.writerow(['biome', 'island', 'trees_per_chunk', 'why_plain', 'could_take'])
		out.writerows(rows)
	print(f'{len(rows)} biomes: ' + ', '.join(f'{w} {len(pick[w])}' for w in WOODS)
		  + f', plain grass {sum(r[1] == "grass" for r in rows)}')


if __name__ == '__main__':
	main()
