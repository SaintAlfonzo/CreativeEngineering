#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Skylands cows and moobloom swap shares (SQ-WGE-16).

    skylands_spawns.py SPAWNS.json MOOBLOOM_RULES.json

SPAWNS is a /dumpspawns dump, RULES the pack's moobloom_spawns file. Each Skylands biome must list cows; in spring,
summer and autumn the biome's rule must swap (nearly) every cow, in equal shares, into the variants below; winter has no
exact rule and also lists goats and sheep. Exit 1 on a difference.
"""
import json
import sys

WANT = {
	'spring': {'moobloom', 'sunbloom', 'rosebloom', 'peonybloom', 'onionbloom', 'bluebloom', 'lilybloom'},
	'summer': {'sunbloom', 'moobloom', 'oxeyebloom'},
	'autumn': {'moobloom', 'sunbloom', 'rosebloom'},
	'winter': set(),
}


def main(argv):
	if len(argv) != 2:
		print(__doc__.strip())
		return 2
	biomes = json.load(open(argv[0]))['biomes']
	rules = {b: r['replace'] for r in json.load(open(argv[1]))['rules'] for b in r['biomes']}
	bad = 0
	for season, want in WANT.items():
		biome = 'terralith:skylands_' + season
		mobs = {s['type']: s['weight'] for s in (biomes.get(biome, {}).get('spawners') or {}).get('creature', [])}
		shares = {e['variant'].split(':')[1]: e['percent'] for e in rules.get(biome, [])}
		ok = 'minecraft:cow' in mobs and set(shares) == want
		if want:
			ok = ok and sum(shares.values()) >= 99 and max(shares.values()) - min(shares.values()) < 1
		else:
			ok = ok and 'minecraft:goat' in mobs and 'minecraft:sheep' in mobs
		bad += not ok
		print('%s %s: cow weight %s, swap %s' % ('ok  ' if ok else 'FAIL', biome, mobs.get('minecraft:cow'), shares or '-'))
	return 1 if bad else 0


if __name__ == '__main__':
	sys.exit(main(sys.argv[1:]))
