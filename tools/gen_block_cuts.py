#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Every Compat block cut (performance-and-server #42, perf.md 11.4): write the cut ids and their save swaps.

    python3 tools/gen_block_cuts.py           # write both outputs
    python3 tools/gen_block_cuts.py --check   # check_all lint: exit 1 when an output is out of date

Input: feature_writeup/block_state_cut_list.csv, rows whose `mark` starts with `cut` (the owner's marks).
Outputs (Creative Common):
  src/main/resources/creativecommon/block_cuts.csv   ids EveryCompatCutMixin keeps from registering
  src/main/resources/data/creativecommon/swaps/block_cuts.json   `replaces`: every cut id -> its survivor
  src/main/resources/creativecommon/mod_block_cuts.csv   whole woods of other mods (performance-and-server #44):
      every block and item id that goes with the wood; read by the D&D, Railways, tag, recipe and loot mixins
  src/main/resources/data/creativecommon/swaps/mod_block_cuts.json   their `replaces` (decision DF45)

Survivor rule (decision DF42 in plan_dated_fixes_decisions.md): the same Every Compat block in a wood that stays,
so the block kind and its block entity type carry over (Every Compat's Quark chests, Storage Drawers and Handcrafted
furniture have block entity types of their own: a vanilla or base-mod target would leave the saved block entity on
the wrong block). The kept wood is the cut wood's nearest color first, then a fixed fallback order; with no kept
wood for that block, the block the cut list's note names as its base (`states: ref <id>`).
"""
import csv
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
CUT_LIST = ROOT / 'feature_writeup' / 'block_state_cut_list.csv'
COMMON = ROOT / 'development' / 'creativeCommon' / 'src' / 'main' / 'resources'
OUT_IDS = COMMON / 'creativecommon' / 'block_cuts.csv'
OUT_SWAPS = COMMON / 'data' / 'creativecommon' / 'swaps' / 'block_cuts.json'

# cut wood token per wood namespace, longest first so cactus_extra wins over cactus
CUT_WOODS = {
	'botania': ['dreamwood', 'livingwood'],
	'create_dd': ['rubber', 'spirit', 'rose'],
	'domum_ornamentum': ['cactus_extra', 'cactus'],
	'myrtrees': ['rubberwood'],
	'quark': ['bamboo'],
	'upgrade_aquatic': ['river'],
}
# nearest kept wood by color, tried before the fallback order
NEAREST = {
	'rose': ('vinery', 'cherry'),
	'rubber': ('create_dd', 'smoked'),
	'spirit': ('architects_palette', 'twisted'),
	'dreamwood': ('quark', 'ancient'),
	'livingwood': ('quark', 'ancient'),
	'cactus': ('quark', 'azalea'),
	'cactus_extra': ('quark', 'azalea'),
	'bamboo': ('quark', 'azalea'),
	'rubberwood': ('upgrade_aquatic', 'driftwood'),
	'river': ('upgrade_aquatic', 'driftwood'),
}
FALLBACK = [('vinery', 'cherry'), ('quark', 'azalea'), ('upgrade_aquatic', 'driftwood'),
			('architects_palette', 'twisted'), ('create_dd', 'smoked'), ('quark', 'ancient'), ('quark', 'blossom')]


# Whole woods of other mods cut by a Creative Common mixin (performance-and-server #44, perf.md 11.4, decision DF45).
# Create: Dreams & Desires' own blocks of the wood (the mixin reads `create_dd:<wood>_planks` to know the wood), the
# Steam 'n' Rails tracks built on it (`railways:track_create_dd_<wood>`), and the ids other mods build from the wood
# type, which vanish with it. Survivor: the oak twin the pack already merges the wood into
# (kubejs/startup_scripts/removed/removed_woods.js, recipes_wood.md 2.6); Every Compat items follow DF42 (same block,
# kept wood), Railways tracks go to its oak tracks (same track block kind).
MOD_CUTS = {
	# D&D rose wood (owner: rose removed entirely)
	'create_dd:rose_planks': 'minecraft:oak_planks',
	'create_dd:rose_slab': 'minecraft:oak_slab',
	'create_dd:rose_stairs': 'minecraft:oak_stairs',
	'create_dd:rose_log': 'minecraft:oak_log',
	'create_dd:stripped_rose_log': 'minecraft:stripped_oak_log',
	'create_dd:rose_wood': 'minecraft:oak_wood',
	'create_dd:stripped_rose_wood': 'minecraft:stripped_oak_wood',
	'create_dd:rose_fence': 'minecraft:oak_fence',
	'create_dd:rose_fence_gate': 'minecraft:oak_fence_gate',
	'create_dd:rose_pressure_plate': 'minecraft:oak_pressure_plate',
	'create_dd:rose_button': 'minecraft:oak_button',
	'create_dd:rose_trapdoor': 'minecraft:oak_trapdoor',
	'create_dd:rose_door': 'minecraft:oak_door',
	'railways:track_create_dd_rose': 'railways:track_oak',
	'railways:track_create_dd_rose_wide': 'railways:track_oak_wide',
	'railways:track_create_dd_rose_narrow': 'railways:track_oak_narrow',
	'railways:track_incomplete_create_dd_rose': 'railways:track_incomplete_oak',
	'railways:track_incomplete_create_dd_rose_wide': 'railways:track_incomplete_oak_wide',
	'railways:track_incomplete_create_dd_rose_narrow': 'railways:track_incomplete_oak_narrow',
	# built from the rose wood type by other mods (Moonlight finds no rose wood once the planks are gone)
	'supplementaries:create_dd/hanging_sign_rose': 'supplementaries:hanging_sign_oak',
	'supplementaries:create_dd/sign_post_rose': 'supplementaries:sign_post_oak',
	'suppsquared:create_dd/item_shelf_rose': 'suppsquared:vinery/item_shelf_cherry',
	'immersive_weathering:create_dd/rose_bark': 'immersive_weathering:oak_bark',
	'everycomp:hc/create_dd/rose_board': 'everycomp:hc/vinery/cherry_board',
	'everycomp:hc/create_dd/rose_counter': 'everycomp:hc/vinery/cherry_counter',
	'everycomp:hc/create_dd/rose_cupboard': 'everycomp:hc/vinery/cherry_cupboard',
	'everycomp:hc/create_dd/rose_drawer': 'everycomp:hc/quark/azalea_drawer',
	'everycomp:hc/create_dd/rose_shelf': 'everycomp:hc/vinery/cherry_shelf',
}
DUMPS = ROOT / 'kubejs' / 'exported' / 'items_by_mod'
# Handcrafted (Every Compat `hc`) item-only sets: items with no block of their own, so not in the cut list. Counter,
# cupboard, drawer and shelf skip registering when their wood's base block set is cut (their conditions read
# counter_1, cupboard_1, shelf_1); board has no condition and still registers for a wood that keeps its planks
# (decision DF47). Each gets a save swap only (never a cut id): the same item in a kept wood, DF42's wood order, checked
# against the item dump. Rose is in MOD_CUTS (whole wood gone).
HC_ITEM_ONLY = ['board', 'counter', 'cupboard', 'drawer', 'shelf']
OUT_MOD_IDS = COMMON / 'creativecommon' / 'mod_block_cuts.csv'
OUT_MOD_SWAPS = COMMON / 'data' / 'creativecommon' / 'swaps' / 'mod_block_cuts.json'


def dumped_ids(ns):
	"""Item ids of one mod in the item dump (2026-12-10); None when the mod has no dump file."""
	p = DUMPS / f'{ns}.json'
	if not p.exists():
		return None
	d = json.loads(p.read_text(encoding='utf-8'))
	items = d.get('items', []) if isinstance(d, dict) else d
	return {i if isinstance(i, str) else i.get('id') for i in items}


def build_mod_cuts():
	bad = []
	for old, new in MOD_CUTS.items():
		ids = dumped_ids(new.split(':', 1)[0])
		if ids is not None and new not in ids:
			bad.append(f'{old} -> {new} (survivor not in the item dump)')
		if old.startswith('create_dd:') and new in MOD_CUTS:
			bad.append(f'{old} -> {new} (survivor is cut too)')
	if bad:
		sys.exit('mod cuts: ' + '; '.join(bad[:5]))
	ids_text = '\n'.join(['id'] + sorted(MOD_CUTS)) + '\n'
	replaces = {}
	for old in sorted(MOD_CUTS):
		replaces.setdefault(MOD_CUTS[old], []).append(old)
	doc = {
		'_comment': ('Whole woods of other mods cut (performance-and-server #44, perf.md 11.4; generated by tools/gen_block_cuts.py '
					 'from its MOD_CUTS table, never hand-edited): Create: Dreams & Desires rose wood, the Steam \'n\' Rails rose '
					 'tracks and the ids other mods build from that wood type. Each loads as its oak twin (decision DF45). Never prune.'),
		'replaces': {k: replaces[k] for k in sorted(replaces)},
	}
	return ids_text, json.dumps(doc, indent=2, ensure_ascii=False) + '\n', len(MOD_CUTS), len(replaces)


def load():
	with open(CUT_LIST, newline='', encoding='utf-8') as fh:
		rows = list(csv.DictReader(fh))
	cut = [r for r in rows if r['mark'].strip().startswith('cut')]
	kept = {r['block id'] for r in rows if not r['mark'].strip().startswith('cut')}
	return cut, kept


def survivor(row, kept):
	ns, path = row['block id'].split(':', 1)
	module, wood_ns, name = path.split('/')
	for token in CUT_WOODS.get(wood_ns, []):
		if token not in name:
			continue
		for k_ns, k_wood in [NEAREST[token]] + FALLBACK:
			cand = f'{ns}:{module}/{k_ns}/{name.replace(token, k_wood, 1)}'
			if cand in kept:
				return cand
		break
	note = row['note']
	if 'ref ' in note:
		return note.split('ref ', 1)[1].split()[0].strip(';,')
	return None


def build():
	cut, kept = load()
	ids = sorted(r['block id'] for r in cut)
	bad = [i for i in ids if not i.startswith('everycomp:')]
	if bad:
		sys.exit(f'only Every Compat ids are handled here, found {bad[:3]}')
	lines = ['id'] + ids
	ids_text = '\n'.join(lines) + '\n'
	replaces = {}
	for r in sorted(cut, key=lambda r: r['block id']):
		target = survivor(r, kept)
		if target is None:
			sys.exit(f'no survivor for {r["block id"]}')
		replaces.setdefault(target, []).append(r['block id'])
	doc = {
		'_comment': ('Every Compat block cut (performance-and-server #42, perf.md 11.4; generated by tools/gen_block_cuts.py '
					 'from the owner marks in feature_writeup/block_state_cut_list.csv, never hand-edited). Each cut block and '
					 'item loads as the same Every Compat block in a kept wood, so its block entity type carries over '
					 '(decision DF42). Never prune.'),
		'replaces': {k: replaces[k] for k in sorted(replaces)},
	}
	for old, target in hc_item_swaps(ids):
		replaces.setdefault(target, []).append(old)
	for k in replaces:
		replaces[k].sort()
	doc['replaces'] = {k: replaces[k] for k in sorted(replaces)}
	swaps_text = json.dumps(doc, indent=2, ensure_ascii=False) + '\n'
	return ids_text, swaps_text, len(ids), len(replaces)


def hc_item_swaps(cut_ids):
	"""(old, survivor) for the Handcrafted item-only ids of every wood whose Handcrafted blocks are cut (HC_ITEM_ONLY)."""
	dumped = dumped_ids('everycomp')
	if dumped is None:
		sys.exit('hc items: no everycomp item dump')
	cut = set(cut_ids)
	out = []
	for wood_ns, tokens in CUT_WOODS.items():
		for token in tokens:
			prefix = f'everycomp:hc/{wood_ns}/{token}_'
			if not any(i.startswith(prefix) for i in cut):
				continue
			for name in HC_ITEM_ONLY:
				old = prefix + name
				if old not in dumped or old in MOD_CUTS or old in cut:
					continue
				for k_ns, k_wood in [NEAREST[token]] + FALLBACK:
					cand = f'everycomp:hc/{k_ns}/{k_wood}_{name}'
					if cand in dumped and cand not in cut:
						out.append((old, cand))
						break
				else:
					sys.exit(f'hc items: no survivor for {old}')
	return out


def main():
	ids_text, swaps_text, n, targets = build()
	mod_ids_text, mod_swaps_text, mn, mtargets = build_mod_cuts()
	outs = [(OUT_IDS, ids_text), (OUT_SWAPS, swaps_text), (OUT_MOD_IDS, mod_ids_text), (OUT_MOD_SWAPS, mod_swaps_text)]
	if '--check' in sys.argv:
		stale = [str(p.relative_to(ROOT)) for p, t in outs if not p.exists() or p.read_text(encoding='utf-8') != t]
		if stale:
			print('out of date (run python3 tools/gen_block_cuts.py):', ', '.join(stale))
			sys.exit(1)
		print(f'block cuts: {n} ids, {targets} survivors; other mods: {mn} ids, {mtargets} survivors; outputs current')
		return
	for p, t in outs:
		p.parent.mkdir(parents=True, exist_ok=True)
		p.write_text(t, encoding='utf-8')
	print(f'wrote {n} cut ids, {targets} survivors; other mods: {mn} ids, {mtargets} survivors')


if __name__ == '__main__':
	main()
