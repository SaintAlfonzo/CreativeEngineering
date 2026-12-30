#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Checks of the JEI order report for run r1230 (row JO-20 and its neighbors): python3 jei_order_check.py [REPORT] [--only WORD | --skip WORD].
REPORT = kubejs/exported/jei_order.json of the client (creativecompat-common.toml [jei] orderReport = true, then a JEI start).
One "ok" or "BAD" line per check; exit 1 when one is BAD. Rulings: feature_writeup/plan_jei_order.md section 2, B31 and B69."""
import json
import sys

a = sys.argv[1:]
word = a.pop() if len(a) > 1 else ''
mode = a.pop() if word else ''
j = json.load(open(a[0] if a else 'kubejs/exported/jei_order.json', encoding='utf-8'))
E = sorted((e for e in j['entries'] if 'position' in e), key=lambda e: e['position'])
cls = {(e['type'], e['id']): e['class'] for e in j['entries']}
bad = 0


def check(name, good, detail=''):
	global bad
	if mode and (word in name) != (mode == '--only'):
		return
	bad += not good
	print('%s %s%s' % ('ok ' if good else 'BAD', name, '' if good and not detail else ': ' + str(detail)))


def runs(items):
	out = []
	for x in items:
		if not out or out[-1] != x:
			out.append(x)
	return out


SECTIONS = ('gear arrows guns wood resources metal nether_materials end_materials pets music_discs exposure spawn_eggs bubbles '
	'utility engineering farming food environment vegetation earth nether_earth end_earth building_sets decor train_decor '
	'oxidized cosmetics simple_magic magic_mods botania flesh potions effects technical').split()
sec = runs(e['path'].split('/')[0] for e in E)
check('sections in order, each in one run', sec == SECTIONS, len(sec))
p = j['problems']
check('no conflicts, undefined paths, empty nodes, dead list entries', not any(p[k] for k in ('conflicts', 'undefinedPaths', 'emptyNodes',
	'missingListEntries')), {k: len(v) for k, v in p.items()})
check('every shown entry has a place', all(e.get('path') for e in E), len(E))


def part(s):
	return [(e['type'], e['id']) for e in E if e['path'].split('/')[0] == s]


check('resources start with the buckets, then the fluids', part('resources')[:4] == [('item', 'minecraft:water_bucket'),
	('item', 'minecraft:lava_bucket'), ('fluid', 'minecraft:water'), ('fluid', 'minecraft:lava')])
f = part('food')
check('food starts with its first bucket', f[0] == ('item', 'minecraft:milk_bucket'))
check('the milk fluid follows its bucket', f[1] == ('fluid', 'minecraft:milk'), 'second is %s; milk fluid is %s' % (f[1][1],
	cls.get(('fluid', 'minecraft:milk'))))
eng = runs((e['type'], e['mod']) for e in E if e['path'].split('/')[0] == 'engineering')
at = [eng.index(k) for k in (('item', 'immersiveengineering'), ('multiblock', 'immersiveengineering'), ('item', 'pneumaticcraft'))]
check('Immersive Engineering, its multiblocks, PneumaticCraft', at == sorted(at), at)
check('no block of fluids at the end', all(e['type'] != 'fluid' for e in E[-60:]))
ox = [i for _, i in part('oxidized')]
check('exposed, weathered, oxidized per block', ox[:6] == ['minecraft:%s_%s' % (s, b) for b in ('copper', 'cut_copper') for s in ('exposed',
	'weathered', 'oxidized')], ox[:3])
check('clean copper is not in the oxidized section', not {'minecraft:cut_copper', 'create:copper_casing', 'everythingcopper:copper_grate'} & set(ox))
check('no waxed copper is listed', not [e['id'] for e in E if 'waxed' in e['id'] and 'copper' in e['id']])
g = runs(e['path'] for e in E if e['path'].startswith('gear/'))
MAT = ['gear/' + m for m in ('wood leather stone copper chainmail iron gold rose_gold diamond netherite echo felsic dragon turtle shulker '
	'immersive_armors steel faraday').split()]
check('gear by material', [x for x in g if x in MAT] == MAT, len(g))
check('Minecraft Comes Alive in one run', runs(e['mod'] for e in E if e['path'].split('/')[0] == 'bubbles').count('mca') == 1)
check('arrows, Old Guns, Immersive Engineering guns', runs(e['mod'] for e in E if e['path'].split('/')[0] == 'guns')[:2] == ['oldguns',
	'immersiveengineering'])
check('technical items last', E[-1]['path'].startswith('technical'), len(part('technical')))
pot = [i for _, i in part('potions')]
check('potion forms', pot[:7] == ['minecraft:potion', 'minecraft:splash_potion', 'minecraft:lingering_potion', 'potionbundles:potion_bundle',
	'potionbundles:splash_potion_bundle', 'potionbundles:lingering_potion_bundle', 'create:potion'], pot[7:])
hid = ['buzzier_bees:sunny', 'quark:resilience', 'createaddition:shocking']
check('Sunny, Resilience and Shocking hidden', all(cls.get(('effect', i)) == 'hidden_pack' for i in hid))
check('no Power Outage effect', not [k for k in cls if 'power_outage' in k[1]])
sys.exit(1 if bad else 0)
