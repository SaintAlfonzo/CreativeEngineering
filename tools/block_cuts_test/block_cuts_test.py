#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Wood removals (plan_1.4.0_build.md B92): gen_block_cuts.py's own checks on made-up lists, and no script reads a dict key
whose item is cut. Run by tools/test_block_cuts.sh."""
import csv
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
sys.path.insert(0, str(ROOT / 'tools'))
import gen_block_cuts as G  # noqa: E402

RES = ROOT / 'development/creativeCommon/src/main/resources'
DICTS = RES / 'kubejs_startup/creativecommon/_lib'
SCRIPTS = ['kubejs/startup_scripts', 'kubejs/server_scripts', 'kubejs/client_scripts', 'kubejs/data', 'kubejs/assets']
failed = 0


def check(name, ok, detail=''):
	global failed
	failed += not ok
	print(('ok   ' if ok else 'FAIL ') + name + ('' if ok or not detail else f': {detail}'))


def read(path):
	return path.read_text(encoding='utf-8')


def lists():
	pairs = {'a:cut': 'minecraft:oak_planks', 'a:cut2': 'minecraft:oak_log'}
	check('a list that points at a cut id is reported',
		  len(G.list_problems(pairs, [('x.json', {'replaces': {'a:cut': ['b:old']}})])) == 1)
	check('a merge into a cut id is reported', len(G.list_problems(pairs, [('x.json', {'merges': {'a:cut': ['b:old']}})])) == 1)
	check('a cut id swapped elsewhere is reported',
		  len(G.list_problems(pairs, [('x.json', {'replaces': {'c:other': ['a:cut']}})])) == 1)
	check('a cut id listed as removed is reported', len(G.list_problems(pairs, [('x.json', {'removed': ['a:cut']})])) == 1)
	check('an unrelated list passes', G.list_problems(pairs, [('x.json', {'replaces': {'c:new': ['c:old']}})]) == [])
	check('different state counts are reported',
		  G.state_problems(pairs, {'a:cut': 4, 'minecraft:oak_planks': 1, 'a:cut2': 3, 'minecraft:oak_log': 3})
		  == (['a:cut has 4 states, minecraft:oak_planks has 1'], 2))
	check('a swap that would be lost is reported',
		  G.lost_swaps('{"replaces": {"x:n": ["x:a", "x:b"]}}', '{"replaces": {"x:m": ["x:a"]}}') == ['x:b'])
	G.load_mod_cuts()
	twins = G.twins()
	for old, new in (('everycomp:q/create_dd/rose_chest', 'quark:oak_chest'), ('everycomp:sd/botania/dreamwood_trim', 'storagedrawers:oak_trim'),
					 ('everycomp:hc/domum_ornamentum/cactus_extra_drawer_3', 'handcrafted:oak_drawer_3'),
					 ('everycomp:q/quark/bamboo_ladder', 'minecraft:ladder'), ('everycomp:q/myrtrees/rubberwood_hedge', 'quark:oak_hedge'),
					 ('everycomp:q/vinery/cherry_ladder', 'creativedelight:cherry_ladder')):
		check(f'{old} -> {new}', G.survivor(old, twins) == new, str(G.survivor(old, twins)))


def every_cut_is_swapped():
	with open(G.STEP3C, newline='', encoding='utf-8') as fh:
		want = {r['old id']: r['new id'] for r in csv.DictReader(fh)}
	have = {}
	for p in (G.OUT_SWAPS, G.OUT_MOD_SWAPS, G.CD_SWAPS / 'compartments.json'):
		have.update({o: t for t, v in json.loads(read(p))['replaces'].items() for o in v})
	bad = [o for o, n in want.items() if have.get(o) != n]
	check(f'all {len(want)} ids of step3c_cuts.csv load as their target', not bad, str(bad[:5]))
	cut = set(read(G.OUT_IDS).split()[1:]) | set(read(G.OUT_MOD_IDS).split()[1:])
	bad = [o for o in want if o not in cut and not o.startswith('creativedelight:')]
	check('each is in the list its mixin reads', not bad, str(bad[:5]))
	keep = re.compile(r'driftwood|treated_wood|padded|^create_dd:(raw_)?rubber(_block)?$|^myrtrees:')
	bad = [o for o in want if keep.search(o) and not o.startswith('everycomp:lc/')]
	check('rubber items, driftwood, treated wood and Myrtrees rubberwood stay', not bad, str(bad))
	woods = 'oak|spruce|birch|jungle|acacia|dark_oak|mangrove|crimson|warped'
	kind = re.compile(r'(?:auction_stand|bookshelf_trader|card_display|shelf_2x2|shelf)_(.+)$')
	left = []
	for mod in ('lightmanscurrency', 'everycomp'):
		for rid in G.dumped_ids(mod) or ():
			m = kind.match(rid.split(':', 1)[1].split('/')[-1]) if mod == 'lightmanscurrency' or ':lc/' in rid else None
			if m and rid not in cut and not (mod == 'lightmanscurrency' and re.match(rf'(?:{woods})(?:_[a-z_]+)?$', m.group(1))):
				left.append(rid)
	check("Lightman's Currency keeps the nine vanilla woods only (B160)", not left, str(left[:5]))
	entities = json.loads(read(G.OUT_SWAPS))['block_entities']
	olds = [o for v in entities.values() for o in v]
	check('no block entity type is listed twice or on both sides', len(olds) == len(set(olds)) and not set(olds) & set(entities))


def dict_keys():
	"""Every `i.<key>` / `item.<key>` a script reads that no dict file assigns, limited to keys a cut wood had."""
	gone = re.compile(r"\b(?:i|item|global\.item)\.((?:smoked_(?!ham|salmon|dragon|bat|pork|bacon)|cdd_(?:stripped_)?(?:rubber|spirit|smoked)_|t_smokable_|t_unsmoked_|"
					  r"track_(?:incomplete_)?create_dd_|create_dd_\w+_bark|(?:hanging_sign|sign_post|item_shelf)_(?:river|rubber|spirit|smoked)|"
					  r"(?:auction_stand|bookshelf_trader|shelf_2x2|shelf)_(?:twisted|cherry)\b|(?:auction_stand|bookshelf_trader|card_display|shelf_2x2|shelf)_quark_|(?:river|rubber|spirit|smoked|dreamwood|livingwood|bamboo)_board\b|"
					  r"upgrade_aquatic_river_bark)\w*)|\bglobal\.(removedWoodTracks)\b")
	defined = set(re.findall(r'^\s*i\.([\w$]+)\s*=', read(DICTS / 'item_dict.js'), re.M))
	trees = [ROOT / s for s in SCRIPTS] + sorted(ROOT.glob('development/**/src/main/resources/kubejs_startup'))
	uses, files = [], 0
	for tree in trees:
		for p in sorted(tree.rglob('*.js')):
			files += 1
			for m in gone.finditer(read(p)):
				if (m.group(1) or m.group(2)) not in defined:
					uses.append(f'{p.relative_to(ROOT)}: {m.group(0)}')
	check(f'no script of {files} reads a dict key of a cut id', files > 100 and not uses, '; '.join(uses[:5]))
	want = {r[0] for r in G.step3c_rows()}
	ids = re.findall(r"""['"]([a-z_0-9]+:[a-z_0-9/]+)['"]""", '\n'.join(read(p) for p in DICTS.glob('*_dict.js')))
	bad = sorted(want & set(ids))
	check('no dict file names a cut id', not bad, str(bad[:5]))


lists()
every_cut_is_swapped()
dict_keys()
sys.exit(1 if failed else 0)
