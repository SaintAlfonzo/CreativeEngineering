#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""The fishing net's kelp by biome (ocean_delight.md, STP-230): reads the biome tags from fishing_net_tags.js and the
table any_kelp.json and compares what each biome gives with the rule. No game needed."""
import json, re, sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CD = ROOT / 'kubejs/data/creativedelight'
NET = 'creativedelight:fishing_net/'
WANT = {
	'frozen_ocean': 'polar', 'deep_frozen_ocean': 'polar', 'cold_ocean': 'kelp polar', 'deep_cold_ocean': 'kelp polar',
	'ocean': 'kelp ochre', 'deep_ocean': 'kelp polar', 'lukewarm_ocean': 'kelp ochre tongue',
	'deep_lukewarm_ocean': 'kelp ochre tongue', 'warm_ocean': 'tongue', 'deep_warm_ocean': 'tongue',
	'mangrove_swamp': 'thorny', 'terralith:volcanic_peaks': 'thorny', 'terralith:volcanic_crater': 'thorny',
	'terralith:scarlet_mountains': 'thorny', 'terralith:emerald_peaks': 'thorny', 'river': 'kelp', 'plains': 'kelp', 'beach': 'kelp',
}


def tags():
	src = re.sub(r'//[^\n]*', '', (CD / 'kubejs/oceanic_delight/fishing_net_tags.js').read_text(encoding='utf-8'))
	raw = {m[1]: re.findall(r"'([^']+)'", m[2]) for m in re.finditer(r"t\.add\(e, '" + NET + r"(\w+)',\s*\[([^\]]*)\]", src[src.index("'worldgen/biome'"):])}
	def members(name):
		out = set()
		for v in raw[name]:
			out |= members(v[len(NET) + 1:]) if v.startswith('#' + NET) else {v}
		return out
	return {k: members(k) for k in raw}


def passes(cond, biome, t):
	if cond['condition'] == 'minecraft:inverted':
		return not passes(cond['term'], biome, t)
	assert cond['condition'] == 'creativedelight:biome_tag', cond
	return biome in t[cond['tag'][len(NET):]]


def main():
	t, bad = tags(), 0
	entries = json.loads((CD / 'loot_tables/gameplay/fishing_net/any_kelp.json').read_text(encoding='utf-8'))['pools'][0]['entries']
	for biome, want in WANT.items():
		rid = biome if ':' in biome else 'minecraft:' + biome
		got = {re.split('[:/]', e['name'])[-1].replace('_kelp', '') for e in entries if all(passes(c, rid, t) for c in e['conditions'])}
		if got != set(want.split()):
			bad += 1
			print(f'FAIL {rid}: {sorted(got)}, want {want}')
	print(f'{len(WANT)} biomes, {bad} wrong')
	return 1 if bad else 0


if __name__ == '__main__':
	sys.exit(main())
