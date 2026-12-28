#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Compares a `/cwglocate census 128 -1712 1488` with the same census before the rate changes (1.4.0 build step 2a).

    census_check.py [FILE]      run from OUT/srv; FILE defaults to kubejs/exported/worldgen/locate_census.json

BEFORE holds the built counts of run r1224w2 (2026-12-24, seed 8675309, same center and radius). The bounds are the
expected count (before x rate change) with room for chance; small counts cannot be judged one by one, so the siege members
are summed. Exits 1 on any BAD. Reads only.
"""
import json, sys

# name, structures, built before, factor of the new rate, low, high
CHECKS = [
	('old refinery, half as common', ['terralith:underground/old_refinery'], 77, 0.5, 24, 55),
	('shipwreck, 40 %', ['revamped_shipwrecks:shipwreck'], 19, 0.4, 2, 14),
	('beached shipwreck, 40 %', ['revamped_shipwrecks:shipwreck_beached'], 20, 0.4, 2, 15),
	('driftwood flotilla, 1.8 times', ['creativeworldgen:meta/driftwood_flotilla'], 9, 1.78, 8, 27),
	('jungle temples, all three', ['betterjungletemples:jungle_temple', 'minecraft:jungle_pyramid', 'creativeworldgen:meta/jungle_temple_ruins'], 23, 0.18, 0, 12),
	('sieges, half as common', ['creativeworldgen:meta/' + m for m in ('pillager_tower_siege', 'pillager_great_tower_siege', 'pillager_stronghold_siege', 'pillager_camp_siege', 'village_siege_ring', 'village_siege_camp')], 9, 0.5, 0, 10),
	('meteorite, about 1 per 600 x 600 chunks', ['ae2:meteorite'], 2, 0.04, 0, 1),
	('floating island, a third', ['creativeworldgen:sky_island'], 1, 0.3, 0, 2),
]


def main():
	data = json.load(open(sys.argv[1] if len(sys.argv) > 1 else 'kubejs/exported/worldgen/locate_census.json'))
	built = {r['structure']: r['built'] for r in data['structures']}
	print('center %s, radius %s, false negatives %s, errors %s, cancelled %s' % (data['centerChunk'], data['radiusChunks'],
		data['falseNegatives'], data['errors'], data['cancelled']))
	bad = data['cancelled'] or data['falseNegatives'] or data['errors']
	if bad: print('BAD census itself')
	if list(data['centerChunk']) != [-107, 93] or data['radiusChunks'] != 128:
		print('BAD other center or radius than the census before: the bounds do not hold')
		bad = 1
	for name, ids, before, factor, low, high in CHECKS:
		n = sum(built.get(i, 0) for i in ids)
		ok = low <= n <= high
		bad = bad or not ok
		print('%s %s: %d built, %d before, about %.0f expected, bounds %d to %d' % ('ok ' if ok else 'BAD', name, n, before, before * factor, low, high))
	gone = sorted(k for k in built if k.startswith('advancedperipherals:'))
	print('built counts, all: ' + json.dumps(dict(sorted(built.items()))))
	if gone: print('BAD Advanced Peripherals structures: %s' % gone)
	sys.exit(1 if bad or gone else 0)


main()
