#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Block and wood cuts (performance-and-server #42, #44, #53, perf.md 11.4): write the cut ids and their save swaps.

    python3 tools/gen_block_cuts.py           # write the four outputs
    python3 tools/gen_block_cuts.py --check   # check_all lint: exit 1 when an output is out of date or a survivor is bad
    python3 tools/gen_block_cuts.py --check --blocks perf/runs/<run>/srv/logs/cdev_block_state_ranges_server.txt
        # also check survivors and state counts against a block state range dump (see "State counts" below)

Inputs:
  feature_writeup/block_state_cut_list.csv, rows whose `mark` starts with `cut` (the owner's marks, 615 ids)
  feature_writeup/todo/build_1_4_0/step3c_cuts.csv, every row (wood removals, plan_1.4.0_build.md B92 and B160, 553 ids)
Outputs (Creative Common):
  src/main/resources/creativecommon/block_cuts.csv   ids EveryCompatCutMixin keeps from registering
  src/main/resources/data/creativecommon/swaps/block_cuts.json   `replaces`: every cut Every Compat id -> its survivor;
      `block_entities`: Every Compat's own block entity types -> the base mod's (swap/BlockEntityRetype)
  src/main/resources/creativecommon/mod_block_cuts.csv   ids of other mods: every block and item id that goes with a cut
      wood; read by the D&D, Railways, Lightman's Currency, Dramatic Doors, tag, recipe and loot mixins
  src/main/resources/data/creativecommon/swaps/mod_block_cuts.json   their `replaces`
The three `creativedelight:` ids of step3c_cuts.csv are in neither list: Creative Delight no longer registers them, and
their swap is in its own swaps/compartments.json (checked here).

Survivor rule (plan_1.4.0_build.md A19): the oak block of the mod Every Compat copied the block from. The twin of a
block kind is read from the smoked wood's rows of step3c_cuts.csv (one per kind), plus EXTRA_TWINS. OWN_SURVIVORS are the
exceptions: a cut block our own jar registers in the same wood. Every Compat gives its Quark chests, Storage Drawers and
Handcrafted furniture block entity types of their own; BLOCK_ENTITIES moves a saved one to the base mod's type, so
contents carry over.

Survivor validity (performance-and-server #45): never a cut id of any jar's swap list, registered on the current jars
(the item dump; one of OWN_SURVIVORS counts when its block state file is in our sources, a Handcrafted numbered block
when its item does; with --blocks, a block state range dump too), no id swapped twice, and no swap list of any jar
points at a cut id (lists are not followed in a chain).

State counts: a block state carries over by property name, so old and new block need the same number of states
(STATES_DIFFER excepted). With --blocks, every old block the dump holds is compared with its survivor, so the dump has to
be from before the cut: before 2026-12-11 for the 613 marked ids, before 3c is installed for the others. A dump lists an
id its world knows but no mod registers with one state; those are skipped.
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
# block kinds the smoked wood never had: (Every Compat module, name with {w} for the wood) -> oak twin
EXTRA_TWINS = {
	('q', '{w}_hedge'): 'quark:oak_hedge',
	('q', '{w}_leaf_carpet'): 'quark:oak_leaf_carpet',
}
# cut blocks of a wood that stays, made by our own jar instead (plan_wood_kitchen.md R15): Creative Delight registers both
# with the mods Every Compat needed for them (Vinery and Quark, compat/CherryWood)
OWN_SURVIVORS = {
	'everycomp:q/vinery/cherry_bookshelf': 'creativedelight:cherry_bookshelf',
	'everycomp:q/vinery/cherry_ladder': 'creativedelight:cherry_ladder',
}
OWN_BLOCKSTATES = ROOT / 'development' / 'creativeDelight' / 'src' / 'main' / 'resources' / 'assets' / 'creativedelight' / 'blockstates'
STEP3C = ROOT / 'feature_writeup' / 'todo' / 'build_1_4_0' / 'step3c_cuts.csv'
CD_SWAPS = ROOT / 'development' / 'creativeDelight' / 'src' / 'main' / 'resources' / 'data' / 'creativedelight' / 'swaps'
# oak door has no `visible`, a property only the sliding door reads
STATES_DIFFER = {'create_dd:rose_door', 'create_dd:smoked_door', 'create_dd:spirit_door'}
# Every Compat's own block entity types -> the type the base mod's block has. Read from Every Compat 2.5.36
# (SimpleEntrySet.registerTiles names them <module>_<set>), Handcrafted 2.0.6, Storage Drawers 11.4.1 and Quark 3.4-418;
# the saved data has the same layout (the Every Compat classes extend or copy the base classes).
BLOCK_ENTITIES = {
	'quark:variant_chest': ['everycomp:q_chest'],
	'quark:variant_trapped_chest': ['everycomp:q_trapped_chest'],
	'storagedrawers:standard_drawers_1': ['everycomp:sd_full_drawers_1', 'everycomp:sd_half_drawers_1'],
	'storagedrawers:standard_drawers_2': ['everycomp:sd_full_drawers_2', 'everycomp:sd_half_drawers_2'],
	'storagedrawers:standard_drawers_4': ['everycomp:sd_full_drawers_4', 'everycomp:sd_half_drawers_4'],
	'handcrafted:storage': ['everycomp:hc_cupboard_1'],  # cupboards and drawers
	'handcrafted:counter': ['everycomp:hc_counter_1'],
	'handcrafted:shelf': ['everycomp:hc_shelf_1'],
	'handcrafted:desk': ['everycomp:hc_desk'],
	'handcrafted:nightstand': ['everycomp:hc_nightstand'],
	'handcrafted:side_table': ['everycomp:hc_side_table'],
	'handcrafted:table': ['everycomp:hc_table'],
	'handcrafted:chair': ['everycomp:hc_chair'],
	'handcrafted:couch': ['everycomp:hc_couch'],
	'handcrafted:dining_bench': ['everycomp:hc_dining_bench'],
	'handcrafted:fancy_bed': ['everycomp:hc_fancy_bed'],
	'handcrafted:wooden_bench': ['everycomp:hc_bench'],  # handcrafted:bench is the metal one
}


# Whole woods of other mods cut by a Creative Common mixin (performance-and-server #44, perf.md 11.4, decision DF45).
# Create: Dreams & Desires' own blocks of the wood (the mixin reads `create_dd:<wood>_planks` to know the wood), the
# Steam 'n' Rails tracks built on it (`railways:track_create_dd_<wood>`), and the ids other mods build from the wood
# type, which vanish with it. Survivor: the oak twin; Railways tracks go to its oak tracks of the same gauge. The rows of
# step3c_cuts.csv that belong to other mods are added to this table (load_mod_cuts).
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
	'suppsquared:create_dd/item_shelf_rose': 'supplementaries:item_shelf',
	'immersive_weathering:create_dd/rose_bark': 'immersive_weathering:oak_bark',
	'everycomp:hc/create_dd/rose_board': 'handcrafted:oak_board',
	'everycomp:hc/create_dd/rose_counter': 'handcrafted:oak_counter',
	'everycomp:hc/create_dd/rose_cupboard': 'handcrafted:oak_cupboard',
	'everycomp:hc/create_dd/rose_drawer': 'handcrafted:oak_drawer',
	'everycomp:hc/create_dd/rose_shelf': 'handcrafted:oak_shelf',
}
DUMPS = ROOT / 'kubejs' / 'exported' / 'items_by_mod'
# Handcrafted (Every Compat `hc`) item-only sets: items with no block of their own, so not in the cut list. Counter,
# cupboard, drawer and shelf skip registering when their wood's base block set is cut (their conditions read
# counter_1, cupboard_1, shelf_1); board has no condition and still registers for a wood that keeps its planks
# (decision DF47): the boards are cut ids of step3c_cuts.csv. The others get a save swap only (never a cut id). Rose is in
# MOD_CUTS (whole wood gone).
HC_ITEM_ONLY = ['board', 'counter', 'cupboard', 'drawer', 'shelf']
OUT_MOD_IDS = COMMON / 'creativecommon' / 'mod_block_cuts.csv'
OUT_MOD_SWAPS = COMMON / 'data' / 'creativecommon' / 'swaps' / 'mod_block_cuts.json'


_DUMP_CACHE = {}
BLOCK_DUMP = set()  # filled from --blocks
HC_NUMBERED = {'counter': 3, 'cupboard': 2, 'drawer': 4, 'shelf': 1}


def dumped_ids(ns):
	"""Item ids of one mod in the item dump (2026-12-10); None when the mod has no dump file."""
	if ns in _DUMP_CACHE:
		return _DUMP_CACHE[ns]
	p = DUMPS / f'{ns}.json'
	out = None
	if p.exists():
		d = json.loads(p.read_text(encoding='utf-8'))
		items = d.get('items', []) if isinstance(d, dict) else d
		out = {i if isinstance(i, str) else i.get('id') for i in items}
	_DUMP_CACHE[ns] = out
	return out


def registered(rid):
	"""True when the current jars register this id: in the item dump, a Handcrafted numbered block whose item is
	there, one of OWN_SURVIVORS with its block state file, or in the --blocks dump. None when its mod has no item dump and no --blocks dump was given."""
	if rid in BLOCK_DUMP:
		return True
	ns, path = rid.split(':', 1)
	if rid in OWN_SURVIVORS.values():
		return (OWN_BLOCKSTATES / f'{path}.json').exists()
	ids = dumped_ids(ns)
	if ids is None:
		return None if not BLOCK_DUMP else False
	if rid in ids:
		return True
	if ns == 'handcrafted':
		base, _, n = path.rpartition('_')
		kind = base.rsplit('_', 1)[-1]
		return n.isdigit() and kind in HC_NUMBERED and int(n) <= HC_NUMBERED[kind] and f'{ns}:{base}' in ids
	if path.startswith('hc/'):
		# Handcrafted numbered blocks have no item of their own: they count when their wood has a Handcrafted item
		# (the drawer item can be missing while drawer_1 to _4 register, r1211w2 fresh dump)
		base, _, n = path.rpartition('_')
		kind = base.rsplit('_', 1)[-1]
		if n.isdigit() and kind in HC_NUMBERED and int(n) <= HC_NUMBERED[kind]:
			wood_prefix = f'{ns}:{base[:-len(kind)]}'
			if any(f'{wood_prefix}{k}' in ids for k in HC_ITEM_ONLY):
				return True
	return False


def cut_planks_woods():
	"""(namespace, wood) of every wood whose planks MOD_CUTS cuts: nothing of that wood registers."""
	out = set()
	for old in MOD_CUTS:
		ns, path = old.split(':', 1)
		if path.endswith('_planks') and '/' not in path:
			out.add((ns, path[:-len('_planks')]))
	return out


def survivor_problem(rid, cut_ids):
	"""Why rid cannot be a survivor, or None when it can (performance-and-server #45)."""
	if rid in cut_ids or rid in MOD_CUTS:
		return 'is cut itself'
	ns, path = rid.split(':', 1)
	for w_ns, wood in cut_planks_woods():
		# the wood's own ids, Every Compat's `<module>/<ns>/<wood>_x`, Railways' `..._<ns>_<wood>[_x]`, and
		# Supplementaries-style `<ns>/x_<wood>`
		own = ns == w_ns and (path.startswith(wood + '_') or f'_{wood}_' in path)
		other = (f'{w_ns}/{wood}_' in path or f'_{w_ns}_{wood}' in path + '_'
				 or (f'{w_ns}/' in path and path.endswith('_' + wood)))
		if own or other:
			return f'its wood {w_ns}:{wood} is cut'
	if ns == 'everycomp':
		parts = path.split('/')
		if len(parts) == 3:
			module, wood_ns, name = parts
			base = None
			if module == 'q' and name.endswith('_trapped_chest'):
				base = name[:-len('_trapped_chest')] + '_chest'
			elif module == 'hc':
				for kind in HC_NUMBERED:
					if name.endswith('_' + kind):
						base = name + '_1'
			if base and f'everycomp:{module}/{wood_ns}/{base}' in cut_ids:
				return f'its set base everycomp:{module}/{wood_ns}/{base} is cut'
	reg = registered(rid)
	if reg is False:
		return 'not registered on the current jars (item dump' + (', block dump' if BLOCK_DUMP else '') + ')'
	return None


def step3c_rows():
	with open(STEP3C, newline='', encoding='utf-8') as fh:
		return [(r['old id'], r['new id']) for r in csv.DictReader(fh)]


def load_mod_cuts():
	"""Adds the other mods' rows of step3c_cuts.csv to MOD_CUTS (once, at start)."""
	for old, new in step3c_rows():
		if old.startswith(('everycomp:', 'creativedelight:')):
			continue
		if old in MOD_CUTS:
			sys.exit(f'{old} is cut twice (MOD_CUTS and step3c_cuts.csv)')
		MOD_CUTS[old] = new


def every_compat_step3c():
	return {old: new for old, new in step3c_rows() if old.startswith('everycomp:')}


def build_mod_cuts():
	bad = []
	cut_ids = set(load_cut_ids())
	for old, new in MOD_CUTS.items():
		why = survivor_problem(new, cut_ids)
		if why:
			bad.append(f'{old} -> {new}: {why}')
	if bad:
		sys.exit('mod cuts, bad survivors: ' + '; '.join(bad[:5]))
	ids_text = '\n'.join(['id'] + sorted(MOD_CUTS)) + '\n'
	replaces = {}
	for old in sorted(MOD_CUTS):
		replaces.setdefault(MOD_CUTS[old], []).append(old)
	doc = {
		'_comment': ('Whole woods of other mods cut (performance-and-server #44, #53, perf.md 11.4; generated by '
					 'tools/gen_block_cuts.py, never hand-edited): Create: Dreams & Desires rose, smoked, rubber and spirit '
					 'wood with their Steam \'n\' Rails tracks, the Biomes O\' Plenty woods of Lightman\'s Currency, Steam \'n\' '
					 'Rails and Dramatic Doors, the Quark woods of Lightman\'s Currency, and the ids other mods build from a cut wood type. Each loads as its oak twin. '
					 'Never prune.'),
		'replaces': {k: replaces[k] for k in sorted(replaces)},
	}
	return ids_text, json.dumps(doc, indent=2, ensure_ascii=False) + '\n', len(MOD_CUTS), len(replaces)


def marked_rows():
	with open(CUT_LIST, newline='', encoding='utf-8') as fh:
		return [r for r in csv.DictReader(fh) if r['mark'].strip().startswith('cut')]


def load_cut_ids():
	return [r['block id'] for r in marked_rows()] + sorted(every_compat_step3c())


def twins():
	"""(Every Compat module, name with {w} for the wood) -> oak twin, from the smoked rows and EXTRA_TWINS."""
	out = dict(EXTRA_TWINS)
	for old, new in every_compat_step3c().items():
		module, wood_ns, name = old.split(':', 1)[1].split('/')
		if wood_ns == 'create_dd' and 'smoked' in name:
			out[(module, name.replace('smoked', '{w}', 1))] = new
	return out


def survivor(old, table):
	"""What a cut Every Compat id loads as: OWN_SURVIVORS, else the oak twin of its cut wood, or None."""
	if old in OWN_SURVIVORS:
		return OWN_SURVIVORS[old]
	module, wood_ns, name = old.split(':', 1)[1].split('/')
	for token in CUT_WOODS.get(wood_ns, []):
		if token in name:
			return table.get((module, name.replace(token, '{w}', 1)))
	return None


def build():
	marked = [r['block id'] for r in marked_rows()]
	step3c = every_compat_step3c()
	twice = sorted(set(marked) & set(step3c))
	if twice:
		sys.exit(f'cut twice (cut list and step3c_cuts.csv): {twice[:3]}')
	ids = sorted(marked + list(step3c))
	bad = [i for i in ids if not i.startswith('everycomp:')]
	if bad:
		sys.exit(f'only Every Compat ids are handled here, found {bad[:3]}')
	ids_text = '\n'.join(['id'] + ids) + '\n'
	cut_ids = set(ids)
	table = twins()
	pairs = dict(step3c)
	for old in marked + hc_item_ids(cut_ids):
		target = survivor(old, table)
		if target is None:
			sys.exit(f'no oak twin for {old}')
		pairs[old] = target
	bad = [f'{t}: {survivor_problem(t, cut_ids)}' for t in sorted(set(pairs.values())) if survivor_problem(t, cut_ids)]
	if bad:
		sys.exit(f'block cuts, {len(bad)} bad survivor(s): ' + '; '.join(bad[:5]))
	replaces = {}
	for old in sorted(pairs):
		replaces.setdefault(pairs[old], []).append(old)
	doc = {
		'_comment': ('Every Compat block cut (performance-and-server #42, #53, perf.md 11.4; generated by '
					 'tools/gen_block_cuts.py, never hand-edited). Each cut block and item loads as the oak block of the mod it '
					 'was copied from, or as our own block of the same wood (the cherry ladder and bookshelf); block_entities moves the saved block entity along, so contents carry over. Never prune.'),
		'replaces': {k: replaces[k] for k in sorted(replaces)},
		'block_entities': BLOCK_ENTITIES,
	}
	return ids_text, json.dumps(doc, indent=2, ensure_ascii=False) + '\n', len(ids), len(replaces)


def hc_item_ids(cut_ids):
	"""The Handcrafted item-only ids of every wood whose Handcrafted blocks are cut (HC_ITEM_ONLY), cut ids left out."""
	out = []
	for wood_ns, tokens in CUT_WOODS.items():
		for token in tokens:
			prefix = f'everycomp:hc/{wood_ns}/{token}_'
			for name in HC_ITEM_ONLY:
				old = prefix + name
				# its `_1` block on the cut list says the item existed (the dump is of jars where it is gone)
				if f'{old}_1' in cut_ids and old not in MOD_CUTS and old not in cut_ids:
					out.append(old)
	return out


def swap_files():
	"""(repo path, document) of every swap list of every jar, the two outputs of this tool left out."""
	for p in sorted(ROOT.glob('development/**/src/main/resources/data/*/swaps/*.json')):
		if 'build' not in p.relative_to(ROOT).parts and p not in (OUT_SWAPS, OUT_MOD_SWAPS):
			yield p.relative_to(ROOT), json.loads(p.read_text(encoding='utf-8'))


def list_problems(pairs, files):
	"""Problems between our cut ids (old -> new) and the swap lists of every jar."""
	out = []
	for path, doc in files:
		for section in ('replaces', 'merges'):
			for target, olds in doc.get(section, {}).items():
				if target in pairs:
					out.append(f'{path}: {section} target {target} is cut (an alias to it is skipped; use {pairs[target]})')
				for old in olds:
					if old in pairs and not (section == 'replaces' and target == pairs[old]):
						out.append(f'{path}: {old} is also swapped by tools/gen_block_cuts.py')
		for old in doc.get('removed', []):
			if old in pairs:
				out.append(f'{path}: {old} is listed as removed and is cut with a survivor')
	return out


def state_problems(pairs, counts):
	"""Old blocks whose state count differs from their survivor's (counts: block -> states of a dump), and how many blocks
	were compared."""
	out, compared = [], 0
	for old, new in sorted(pairs.items()):
		a, b = counts.get(old), counts.get(new)
		if a is None or b is None or old in STATES_DIFFER or (a == 1 and b != 1):
			continue
		compared += 1
		if a != b:
			out.append(f'{old} has {a} states, {new} has {b}')
	return out, compared


def lost_swaps(old_text, new_text):
	"""Old ids a written list names and the new one does not ("never prune")."""
	def olds(text):
		return {o for v in json.loads(text).get('replaces', {}).values() for o in v}
	return sorted(olds(old_text) - olds(new_text))


def main():
	counts = {}
	if '--blocks' in sys.argv:
		path = Path(sys.argv[sys.argv.index('--blocks') + 1])
		for line in path.read_text(encoding='utf-8').splitlines():
			if line.startswith('#') or not line.strip():
				continue
			_, n, block = line.split('\t')
			counts[block.strip()] = int(n)
		BLOCK_DUMP.update(counts)
	load_mod_cuts()
	ids_text, swaps_text, n, targets = build()
	mod_ids_text, mod_swaps_text, mn, mtargets = build_mod_cuts()
	outs = [(OUT_IDS, ids_text), (OUT_SWAPS, swaps_text), (OUT_MOD_IDS, mod_ids_text), (OUT_MOD_SWAPS, mod_swaps_text)]
	pairs = {o: t for text in (swaps_text, mod_swaps_text) for t, v in json.loads(text)['replaces'].items() for o in v}
	cd = {old: new for old, new in step3c_rows() if old.startswith('creativedelight:')}
	problems = list_problems({**pairs, **cd}, swap_files())
	cd_replaces = json.loads((CD_SWAPS / 'compartments.json').read_text(encoding='utf-8'))['replaces']
	problems += [f'compartments.json: {old} is not swapped to {new}' for old, new in cd.items() if old not in cd_replaces.get(new, [])]
	if counts:
		bad, compared = state_problems({**pairs, **cd}, counts)
		problems += bad
		print(f'state counts: {compared} old blocks compared with their survivor, {len(bad)} differ')
	if problems:
		print('\n'.join(problems[:20]))
		sys.exit(f'{len(problems)} problem(s)')
	if '--check' in sys.argv:
		stale = [str(p.relative_to(ROOT)) for p, t in outs if not p.exists() or p.read_text(encoding='utf-8') != t]
		if stale:
			print('out of date (run python3 tools/gen_block_cuts.py):', ', '.join(stale))
			sys.exit(1)
		print(f'block cuts: {n} ids, {targets} survivors; other mods: {mn} ids, {mtargets} survivors; outputs current')
		return
	for p, t in outs:
		if p.suffix == '.json' and p.exists():
			gone = lost_swaps(p.read_text(encoding='utf-8'), t)
			if gone:
				sys.exit(f'{p.name}: {len(gone)} swap(s) would be lost, nothing more written: {gone[:5]}')
		p.parent.mkdir(parents=True, exist_ok=True)
		p.write_text(t, encoding='utf-8')
	print(f'wrote {n} cut ids, {targets} survivors; other mods: {mn} ids, {mtargets} survivors')


if __name__ == '__main__':
	main()
