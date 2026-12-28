#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Reads the loaded structure sets and spawners after the rate changes of 1.4.0 build steps 2a to 2c.

    structure_check.py sets        after /dumpstructuregen (kubejs/exported/worldgen/structuregen.json)
    structure_check.py cows        after /dumpspawns (kubejs/exported/spawns.json)

Run from OUT/srv. Exits 1 on any BAD. Reads only.
"""
import json, sys

bad = 0


def check(ok, text):
	global bad
	bad += not ok
	print(('ok   ' if ok else 'BAD  ') + text)


def sets():
	data = json.load(open('kubejs/exported/worldgen/structuregen.json'))
	groups, structures = data['structure_sets'], data['structures']
	members = lambda name: {s['structure'] for s in groups.get(name, {}).get('structures', [])}
	grid = lambda name: tuple(groups.get(name, {}).get('placement', {}).get(k) for k in ('spacing', 'separation'))
	jungle, surface, sky = ('creativeworldgen:group/' + n for n in ('jungle_temples', 'surface_dungeons', 'sky'))
	temples = {'betterjungletemples:jungle_temple', 'minecraft:jungle_pyramid', 'creativeworldgen:meta/jungle_temple_ruins'}
	check(grid(jungle) == (32, 20), 'jungle temple grid %s, wanted 32/20' % (grid(jungle),))
	check(members(jungle) == temples, 'jungle temple members %s' % sorted(members(jungle)))
	check(members(surface) and not members(surface) & temples, 'surface dungeons hold no jungle temple')
	check(grid(sky) == (64, 12), 'sky grid %s, wanted 64/12' % (grid(sky),))
	check({'ae2:meteorite', 'cloudstorage:big_balloon', 'cloudstorage:sky_temple'} <= members(sky), 'sky members %s' % sorted(members(sky)))
	flotsam = 'creativeworldgen:group/flotsam'
	check(grid(flotsam)[0] == 24, 'flotilla grid %s, wanted spacing 24' % (grid(flotsam),))
	for name in ('cloudstorage:big_balloon', 'cloudstorage:sky_temple'):
		biomes = set(structures[name]['biomes']['resolved'])
		peaks = sorted(b for b in biomes if b.split(':')[1] in ('frozen_peaks', 'jagged_peaks', 'stony_peaks'))
		check(biomes and not peaks, '%s: %d biomes, peaks among them %s' % (name, len(biomes), peaks))


def cows():
	biomes = json.load(open('kubejs/exported/spawns.json'))['biomes']
	for season in ('spring', 'summer', 'autumn'):
		name = 'terralith:skylands_' + season
		rows = [(s['weight'], s['min'], s['max']) for s in biomes[name]['spawners'].get('creature', []) if s['type'] == 'minecraft:cow']
		check(rows == [(24, 4, 4)], '%s cow weight, pack %s, wanted 24, 4 to 4' % (name, rows))
	for name in ('terralith:skylands', 'terralith:skylands_winter'):
		rows = [s['weight'] for s in biomes.get(name, {}).get('spawners', {}).get('creature', []) if s['type'] == 'minecraft:cow']
		check(24 not in rows, '%s cow weight %s, not raised' % (name, rows))


if __name__ == '__main__':
	mode = sys.argv[1] if len(sys.argv) > 1 else ''
	if mode not in ('sets', 'cows'): sys.exit(__doc__)
	sets() if mode == 'sets' else cows()
	sys.exit(1 if bad else 0)
