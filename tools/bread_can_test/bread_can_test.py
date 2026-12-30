#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Checks of tools/test_bread_can.sh: one bread can (dishes/jams #3, rulings L41 and L46 of plan_1.4.0_leftovers.md).

    bread_can_test.py ROOT FULL_LOG VANILLA_LOG    the recipe calls of canning.js with every mod, and with Creative
                                                   Delight's own mods only
"""
import json
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(sys.argv[1])
BREAD = 'canned_goods:canned_bread'
MERGED = ['banana_bread', 'cantaloupe_bread', 'cauliflower_bread', 'cornbread', 'garlic_bread', 'honey_bread',
		  'nether_wart_sourdough', 'sourdough_bread', 'mulberry_bread']
LOAVES = {'minecraft:bread', 'neapolitan:banana_bread', 'delightful:cantaloupe_bread', 'veggiesdelight:cauliflower_bread',
		  'corn_delight:cornbread', 'veggiesdelight:garlic_bread', 'buzzier_bees:honey_bread',
		  'creativedelight:nether_sourdough_loaf', 'pneumaticcraft:sourdough_bread'}
OWN = ['canned_golden_bread', 'canned_enchanted_golden_bread', 'canned_adzuki_bun', 'canned_sweet_roll']
bad = []
checks = 0


def check(ok, what):
	global checks
	checks += 1
	if not ok:
		bad.append(what)


def cans_made(log):
	"""can id -> list of ingredient slots, from the recorded shapeless calls."""
	out = {}
	for line in Path(log).read_text(encoding='utf-8').splitlines():
		m = re.match(r'shapeless\(([^|]+) \| \[(.*)\] \| e \|', line)
		if m:
			slots = [set(s.strip('[]').split(', ')) for s in re.findall(r'\[[^\]]*\]|[^,\[\]\s][^,\[\]]*', m.group(2))]
			out.setdefault(m.group(1).strip(), []).append(slots)
	return out


full, vanilla = cans_made(sys.argv[2]), cans_made(sys.argv[3])
for name, made, loaves in (('all mods', full, LOAVES), ('no other food mod', vanilla, {x for x in LOAVES if x.split(':')[0] in ('minecraft', 'creativedelight')})):
	rows = made.get(BREAD, [])
	check(len(rows) == 1, f'{name}: {len(rows)} recipes make Canned Bread')
	if rows:
		check(rows[0][0] == {'canned_goods:empty_can'}, f'{name}: first slot {rows[0][0]}')
		check(rows[0][1:] == [loaves] * 6, f'{name}: bread slots {rows[0][1:]}')
for can in OWN:
	check(len(full.get('creativedelight:' + can, [])) == 1, f'{can} has its own recipe')
for name in MERGED:
	check('creativedelight:canned_' + name not in full, f'canned_{name} still has a recipe')

cans = json.loads((ROOT / 'kubejs/generation_scripts/food/can_types.json').read_text(encoding='utf-8'))['cans']
b = cans['canned_bread']
check((b['hunger'], b['modifier'], b['servings'], b['effects'], b.get('acts')) == (10, 0.6, 4, [], None), f'Canned Bread values {b}')
check(set(cans) >= set(OWN), 'the cans that stay')

# swap lists: every id the merged cans ever had goes straight to Canned Bread, once
replaces = {}
for f in subprocess.run(['git', 'ls-files', 'development/*/swaps/*.json'], cwd=ROOT, capture_output=True, text=True, check=True).stdout.split():
	data = json.loads((ROOT / f).read_text(encoding='utf-8'))
	for kind in ('replaces', 'merges'):
		for new, olds in data.get(kind, {}).items():
			for old in olds:
				replaces.setdefault(old, []).append((new, f))
for name in MERGED:
	for ns in ('creativedelight', 'creativeengineering'):
		old = f'{ns}:canned_{name}'
		check([n for n, _ in replaces.get(old, [])] == [BREAD], f'{old} -> {replaces.get(old)}')
		check(not any(n == old for rows in replaces.values() for n, _ in rows), f'an older swap still ends at {old}')
check(BREAD not in replaces, 'Canned Bread itself is swapped')

# nothing else names a merged can
names = re.compile(r'\bcan(?:ned)?_(?:%s)\b' % '|'.join(MERGED))
files = subprocess.run(['git', 'ls-files', 'kubejs', 'config', 'configs_edited', 'development/creativeCommon/src', 'development/creativeDelight/src',
						'development/creativeCompat/src', 'development/creativeAtmosphere/src'],
					   cwd=ROOT, capture_output=True, text=True, check=True).stdout.splitlines()
for f in files:
	path = ROOT / f
	if '/swaps/' in f or path.suffix not in ('.js', '.json', '.toml', '.java', '.csv') or not path.is_file():
		continue
	m = names.search(path.read_text(encoding='utf-8', errors='replace'))
	check(m is None, f'{f} names {m and m.group(0)}')

for x in bad:
	print('FAIL ' + x)
print(f'{len(bad)} FAILED of {checks}' if bad else f'ALL {checks} OK')
sys.exit(1 if bad else 0)
