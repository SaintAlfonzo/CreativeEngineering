#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Pairs of unclean blocks and their clean twins for soap, shears and hoe (feature_writeup/dyeing.md 3.6, 3.7).

Reads the block ids and block state properties of kubejs/exported/display_names.json (from /dumpnames) and writes
development/creativeCompat/src/main/resources/data/creativecompat/dyeing/unclean_blocks.csv (from,to,state,tool), read by
Creative Compat's dyeing.UncleanBlocks. A twin is found by name; one that is not a block, or that lacks a property the
unclean block has (so a slab would lose its half), is an error unless the property is listed in DROPPED.

  python3 tools/gen_unclean_blocks.py           write the file
  python3 tools/gen_unclean_blocks.py --check   exit 1 when the file is not what the dump gives
"""
import csv
import io
import json
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DUMP = os.path.join(ROOT, 'kubejs/exported/display_names.json')
OUT = os.path.join(ROOT, 'development/creativeCompat/src/main/resources/data/creativecompat/dyeing/unclean_blocks.csv')

# (state, id pattern, twin ids to try in order, tool)
RULES = [
	# Create Deco has no plain red bricks: its mossy ones go with the vanilla set
	('mossy', r'createdeco:mossy_red_bricks', [r'minecraft:bricks'], ''),
	('mossy', r'createdeco:mossy_red_bricks_(slab|stairs|wall)', [r'minecraft:brick_\1'], ''),
	('mossy', r'createdeco:mossy_red_bricks_slab_vert', [r'createdeco:red_bricks_slab_vert', r'quark:brick_vertical_slab'], ''),
	('mossy', r'(minecraft|createdeco|twigs|quark|philipsruins|redeco|waystones):mossy_(.+)', [r'\1:\2', r'minecraft:\2'], ''),
	('mossy', r'minecraft:infested_mossy_stone_bricks', [r'minecraft:infested_stone_bricks'], ''),
	('mossy', r'botania:mossy_(.+)', [r'botania:\1'], ''),
	('mossy', r'architects_palette:heavy_mossy_stone_bricks', [r'architects_palette:heavy_stone_bricks'], ''),
	('mossy', r'securitycraft:reinforced_mossy_(.+)', [r'securitycraft:reinforced_\1'], ''),
	('mossy', r'immersive_weathering:mossy_(.+)', [r'immersive_weathering:\1', r'minecraft:\1', r'quark:\1', r'twigs:\1'], ''),
	('overgrown', r'architects_palette:overgrown_(.+)', [r'architects_palette:\1'], 'shears'),
	('rusty', r'(dustrial_decor|quark):rusty_(.+)', [r'\1:\2', r'minecraft:\2'], ''),
	('rusty', r'dramaticdoors:(short|tall)_(?:rusty|rusted)_(.+)', [r'dramaticdoors:\1_\2'], ''),
	('rusty', r'immersive_weathering:rusted_(.+)', [r'immersive_weathering:\1', r'minecraft:\1'], ''),
	('dirty', r'quark:dirty_(.+)', [r'minecraft:\1'], ''),
	('sooty', r'sootychimneys:dirty_(.+)', [r'sootychimneys:\1'], ''),
	('sandy', r'immersive_weathering:sandy_(.+)', [r'immersive_weathering:\1', r'minecraft:\1', r'quark:\1'], ''),
	('ashen', r'supplementaries:ashen_basalt', [r'minecraft:basalt'], ''),
	('muddy', r'minecraft:muddy_mangrove_roots', [r'minecraft:mangrove_roots'], 'hoe'),
	('floral', r'floralench:.+_mossy_cobblestone', [r'minecraft:mossy_cobblestone'], 'shears'),
	('floral', r'floralench:.+_mossy_stone_brick', [r'minecraft:mossy_stone_bricks'], 'shears'),
]
# properties the clean twin has no use for
DROPPED = {'sandiness', 'sand_age', 'axis:muddy_mangrove_roots'}


def pairs(blocks):
	out, bad = [], []
	for bid in sorted(blocks):
		for state, pattern, twins, tool in RULES:
			m = re.fullmatch(pattern, bid)
			if not m:
				continue
			twin = next((t for t in (m.expand(x) for x in twins) if t in blocks), None)
			if twin is None:
				bad.append(f'{bid}: no clean twin ({", ".join(m.expand(x) for x in twins)})')
				break
			lost = [p for p in blocks[bid] if p not in blocks[twin] and p not in DROPPED
					and f'{p}:{bid.split(":")[1]}' not in DROPPED]
			if lost:
				bad.append(f'{bid} -> {twin}: loses {", ".join(lost)}')
			else:
				out.append((bid, twin, state, tool))
			break
	return out, bad


def main():
	if '--check' in sys.argv[1:] and not os.path.exists(DUMP):
		print('unclean_blocks.csv not checked: no', os.path.relpath(DUMP, ROOT))
		return 0
	with open(DUMP, encoding='utf-8') as f:
		blocks = {b['id']: b.get('props', []) for b in json.load(f)['entries']['block']}
	rows, bad = pairs(blocks)
	for line in bad:
		print('SKIPPED', line)
	text = io.StringIO()
	w = csv.writer(text, lineterminator='\n')
	w.writerow(('from', 'to', 'state', 'tool'))
	w.writerows(rows)
	if '--check' in sys.argv[1:]:
		same = os.path.exists(OUT) and open(OUT, encoding='utf-8').read() == text.getvalue()
		print('unclean_blocks.csv', 'OK' if same else 'STALE: run python3 tools/gen_unclean_blocks.py')
		return 0 if same else 1
	os.makedirs(os.path.dirname(OUT), exist_ok=True)
	with open(OUT, 'w', encoding='utf-8') as f:
		f.write(text.getvalue())
	counts = {}
	for r in rows:
		counts[r[2]] = counts.get(r[2], 0) + 1
	print(len(rows), 'pairs', counts)
	return 0


if __name__ == '__main__':
	sys.exit(main())
