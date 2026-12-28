#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Food values and food effects that follow from a food's ingredients or its family (feature_writeup/food.md 3.5).

Writes the `rows` section of kubejs/generation_scripts/food/food_tuning.json, which Creative Delight's
creativedelight/dish_values.js turns into rows of global.foodValueCopies, and the review table
kubejs/generation_scripts/food/dish_values.csv.

  soups      the `soup` food type: 1.5 x the hunger of the ingredients, held between 6 and 14. A slot that takes several
             foods counts their median ("typical"), a slot without a food its cheapest recipe, else 0. The root vegetable
             slot counts whole vegetables only: its two kinds of slices would halve every stew.
  skewers    everything the Grill makes from a raw skewer: 1.2 x the hunger of the raw ingredients, at most 20; the raw
             skewer half of that. A slot counts its whole piece (the highest member: raw beef, not minced beef), a slot of
             any raw meat the median.
  cultures   raw chicken's values.
  raw meat   Hunger 30 s with a 30 % chance (families meat/raw and meat/raw_cut, the meat cultures, raw skewers with meat);
             raw chicken in every form also Poison I 5 s with 10 %.
  raw fish   Hunger removed (families fish/raw and fish/raw_cut). Pufferfish keeps its vanilla effects.
Only hunger changes on soups and cooked skewers: their saturation modifier and effects stay.

Base values. The dump shows the values this tool set in the last run, so the value a food had before is kept in the base_*
columns of dish_values.csv, written once and never again. A changed food counts as an ingredient with its base value, and
one that was no food (raw skewers, cultures) as nothing. So a rerun, on the same or a newer dump, does not compound.
Never delete the table; a dish whose upstream value really changed gets its base_* cells emptied by hand.

Recipes and tags come from the last dump with today's scripts on top (the script runner of tools/assembly_clash.py), so a
recipe edit counts before the next dump. A listed food that the dump lacks is reported and keeps the row it had.

    python3 tools/gen_dish_values.py            write, print what is missing and the outliers
    python3 tools/gen_dish_values.py --list     also print every soup and skewer with its inputs
    python3 tools/gen_dish_values.py --check    write nothing; exit 1 when the files would change
    python3 tools/gen_dish_values.py --foods FILE   read this foods.json instead of the dump (tests)

Source data (kubejs/exported/, from /dumpall): food/foods.json, food/recipes.json, tags/item_tags.json; and
kubejs/generation_scripts/food/food_types.json, food_families.json. Restart the game after a run.
"""
import argparse
import json
import math
import re
import sys
from collections import OrderedDict
from pathlib import Path
from statistics import median

sys.path.insert(0, str(Path(__file__).resolve().parent))
import assembly_clash  # noqa: E402  (runs the pack's scripts without the game)
import pack_paths  # noqa: E402
import table_io  # noqa: E402
from gen_comfort_nourishment import BOWL, RECIPE_ORDER, pick_recipe  # noqa: E402

INSTANCE = pack_paths.INSTANCE
EXPORT = INSTANCE / 'kubejs/exported'
GEN = INSTANCE / 'kubejs/generation_scripts/food'
TUNING = GEN / 'food_tuning.json'
TABLE = GEN / 'dish_values.csv'
HEADER = ['key', 'item', 'kind', 'base_hunger', 'base_modifier', 'input_hunger', 'hunger', 'modifier', 'effects',
		  'outlier', 'recipe', 'inputs']

SOUP_FACTOR, SOUP_MIN, SOUP_MAX = 1.5, 6, 14
SKEWER_FACTOR, SKEWER_MAX = 1.2, 20
RAW_SHARE = 0.5
RAW_MODIFIER = 0.3          # raw skewers: raw meat's saturation modifier
OUTLIER = 5                 # a change of this much hunger is marked in the table
CRAFT_DEPTH = 2             # an ingredient that is no food counts its cheapest recipe, two levels deep

HUNGER = OrderedDict(effect='hunger', ticks=600, chance=0.3)
POISON = OrderedDict(effect='poison', ticks=100, chance=0.1)

# hunger set by hand: no recipe to read (stew), ingredients that are no foods (mushrooms), two slots that take nearly every
# vegetable and fruit (vegetable skewer)
FIXED = {'minecraft:suspicious_stew': 6, 'barbequesdelight:grilled_mushroom_skewer': 6, 'barbequesdelight:grilled_vegetable_skewer': 10}
# the same dish in another bowl
SAME_DISH = {'endersdelight:chorus_stew_wood': 'endersdelight:chorus_stew',
			 'endersdelight:endermite_stew_wood': 'endersdelight:endermite_stew'}
# skewer slots where the highest member is not the ingredient the skewer is named after
SKEWER_SLOTS = {'#creativedelight:skewering/potato': 'minecraft:potato', '#forge:raw_fishes/calamari': 'rusticdelight:calamari'}
MEDIAN_SLOTS = ('#creativedelight:food_type/raw/meat', '#creativedelight:skewering/vegetables', '#creativedelight:skewering/fruit')
# a slot that takes all of these is a root vegetable slot: slices do not count
ROOT_VEGETABLES = {'minecraft:carrot', 'minecraft:potato', 'minecraft:beetroot'}

CULTURES = ['culture_beef', 'culture_pork', 'culture_mutton', 'culture_poultry', 'culture_rabbit', 'culture_cod', 'culture_salmon']
FISH_CULTURES = ('culture_cod', 'culture_salmon')
CHICKEN = ('chicken', 'chicken_cuts')     # paths of raw chicken, whole and cut
MEAT_FAMILIES, FISH_FAMILIES = ('meat/raw', 'meat/raw_cut'), ('fish/raw', 'fish/raw_cut')
# in a raw meat family, but not raw meat to a player: why
NOT_RAW_MEAT = {'creativedelight:cat_food': 'prepared', 'hostiledelight:ghasttentacle': 'removed from the pack',
				'flesh_that_hates:flesh': 'has its own stronger Hunger (80 %)'}


def half_up(x):
	return int(math.floor(x + 0.5 + 1e-9))


def num(x):
	"""12.0 -> 12, 4.50 -> 4.5"""
	return int(x) if x == int(x) else round(x, 2)


def load(path):
	return json.loads(Path(path).read_text(encoding='utf-8'))


# ---- recipes and tags of today's scripts over the dump -----------------------------------------------------------------

class Live:
	"""The dumped recipes and item tags with the pack's scripts, as they are now, on top."""

	# recipe ids the pack's helpers write (creativedelight:shapeless/...): in the dump but in no script any more = gone
	SCRIPT_ID = re.compile(r'^creative\w+:(shapeless|shaped|farmersdelightcooking|skewering|grilling)/')

	def __init__(self):
		try:
			rows = assembly_clash.run_scripts()
		except SystemExit as err:
			sys.exit(err.code or 'gen_dish_values: the scripts cannot be run here (see the line above)')
		self.tags = assembly_clash.Tags(load(EXPORT / 'tags/item_tags.json'))
		assembly_clash.own_tag_files(self.tags, 'items')
		assembly_clash.script_tags(rows, 'item', self.tags)
		self.memo = {}
		dumped = load(EXPORT / 'food/recipes.json')['recipes']
		wanted = [r for r in dumped if r['type'] in RECIPE_ORDER]
		gone = assembly_clash.removed_by(rows, wanted)
		live = {r['id']: r for r in wanted if r['id'] not in gone and not self.SCRIPT_ID.match(r['id'])}
		self.replace(rows, live)
		self.grills = []            # (raw skewer, cooked skewer)
		self.skewering = {}         # raw skewer -> slots
		for r in rows:
			if r.get('kind') == 'recipes':
				got = self.read(r['rec'])
				if got:
					live[got['id']] = got
		self.by_out = {}
		for r in live.values():
			for o in r['out']:
				self.by_out.setdefault(o['id'], []).append(r)

	def replace(self, rows, live):
		"""e.replaceInput on dumped recipes named by id: an edit newer than the dump."""
		for r in rows:
			rec = r.get('rec', {})
			if r.get('kind') != 'recipes' or rec.get('call') != 'e.replaceInput' or len(rec['args']) < 3:
				continue
			flt, old, new = rec['args'][:3]
			for f in flt if isinstance(flt, list) else [flt]:
				rid = f.get('id') if isinstance(f, dict) else f
				hit = live.get(rid) if isinstance(rid, str) else None
				if hit:
					want = self.members(old)
					hit['in'] = [new if self.members(s) == want else s for s in hit['in']]

	def read(self, rec):
		"""A recorded recipe call as a dump row (type, in, out), or None."""
		call, args = rec['call'], rec.get('args', [])
		chain = {c['call']: c.get('args', []) for c in rec.get('chain', [])}
		rid = str((chain.get('id') or ['?%d' % id(rec)])[0])
		if call == 'e.custom' and isinstance(args[0], dict):
			j = args[0]
			t = j.get('type')
			if t == 'barbequesdelight:grilling':
				self.grills.append((j['ingredient'].get('item'), j['output']['item']))
			elif t == 'barbequesdelight:skewering':
				self.skewering[j['output']['item']] = ([j['ingredient']] * j.get('ingredientCount', 1)
													   + ([j['side']] * j.get('sideCount', 1) if j.get('side') else []))
			elif t == 'farmersdelight:cooking':
				return self.row(rid, t, j.get('ingredients', []), j.get('result'), j.get('container', {}).get('item'))
			return None
		if call == 'e.recipes.farmersdelight.cooking':
			return self.row(rid, 'farmersdelight:cooking', args[0], args[1], args[4] if len(args) > 4 else None)
		if call == 'e.shapeless':
			return self.row(rid, 'minecraft:crafting_shapeless', args[1], args[0])
		if call == 'e.shaped':
			slots = [args[2][c] for line in args[1] for c in line if c in args[2]]
			return self.row(rid, 'minecraft:crafting_shaped', slots, args[0])
		return None

	@staticmethod
	def row(rid, kind, slots, out, container=None):
		if isinstance(out, str):
			m = re.match(r'^(?:(\d+)x )?(.+)$', out)
			out = {'id': m.group(2), 'count': int(m.group(1) or 1)}
		if not isinstance(out, dict) or not (out.get('id') or out.get('item')):
			return None
		each = []
		for s in slots if isinstance(slots, list) else [slots]:
			n = s.get('count', 1) if isinstance(s, dict) else 1
			each += [s] * (n if isinstance(n, int) else 1)
		return dict(id=rid, type=kind, container=container, out=[dict(id=out.get('id') or out['item'], n=out.get('count') or 1)],
					**{'in': each})

	def members(self, v):
		"""Item ids an ingredient accepts: a dumped JSON string, or an id, '#tag', choices or ingredient JSON of a script."""
		if isinstance(v, str) and v[:1] in '{[':
			v = json.loads(v)
		if isinstance(v, list):
			return frozenset().union(*(self.members(x) for x in v))
		if isinstance(v, str):
			v = re.sub(r'^\d+x ', '', v)
			return self.tag(v[1:]) if v.startswith('#') else frozenset([v])
		if isinstance(v, dict):
			if isinstance(v.get('tag'), str):
				return self.tag(v['tag'])
			for k in ('ing', 'id', 'item', 'base', 'children', 'ingredients', 'ingredient'):
				if v.get(k):
					return self.members(v[k])
		return frozenset()

	def tag(self, name):
		if name not in self.memo:
			self.memo[name] = frozenset(self.tags.of(name))
		return self.memo[name]

	def show(self, v):
		if isinstance(v, str) and v[:1] in '{[':
			v = json.loads(v)
		if isinstance(v, list):
			return ' or '.join(self.show(x) for x in v)
		if isinstance(v, dict):
			if isinstance(v.get('tag'), str):
				return '#' + v['tag']
			for k in ('ing', 'id', 'item', 'base', 'children', 'ingredients', 'ingredient'):
				if v.get(k):
					return self.show(v[k])
			return '?'
		return v


class Hunger:
	"""Hunger of an ingredient slot, on the values foods had before this tool."""

	def __init__(self, live, hunger):
		self.live, self.hunger, self.memo = live, hunger, {}

	def slot(self, v, container=None, depth=CRAFT_DEPTH, pick=median):
		ms = [m for m in self.live.members(v) if m != container]
		if ROOT_VEGETABLES <= set(ms):
			ms = [m for m in ms if 'slice' not in m]
		food = [self.hunger[m] for m in ms if m in self.hunger]
		if food:
			return pick(food)
		made = [x for x in (self.crafted(m, depth) for m in ms) if x is not None]
		return min(made) if made else 0

	def crafted(self, item, depth):
		if depth <= 0:
			return None
		key = (item, depth)
		if key not in self.memo:
			self.memo[key] = None     # cycle guard
			best = None
			for r in self.live.by_out.get(item, []):
				if len(r['out']) != 1:
					continue
				total = sum(self.slot(s, r.get('container'), depth - 1) for s in r['in']) / (r['out'][0].get('n') or 1)
				best = total if best is None else min(best, total)
			self.memo[key] = best
		return self.memo[key]


# ---- the rows ----------------------------------------------------------------------------------------------------------

def build(foods, notes):
	first_key = pack_paths.item_dict_first_keys(pack_paths.item_dict_text(), tags=False, skip_keys=('na', 'none'))
	_, by_key, _ = pack_paths.parse_item_dict()
	key = lambda fid: first_key.get(fid, fid)
	fid_of = lambda k: k if ':' in k else by_key.get(k)
	types, families = load(GEN / 'food_types.json')['types'], load(GEN / 'food_families.json')['families']
	dump = {f['id']: f for f in foods}
	old = OrderedDict((r['item'], r) for r in (table_io.read_dicts(TABLE) if TABLE.exists() else []))
	merged = merged_ids()
	live = Live()

	soups = [fid_of(k) or k for k in types['soup']]
	skewers = [(raw, cooked) for raw, cooked in live.grills if raw in live.tag('barbequesdelight:raw_skewers')]
	cultures = [by_key[k] for k in CULTURES]
	raws = [raw for raw, _ in skewers]

	# base values: the table's once it has the food, else the dump's; '' = it was no food
	base = {}
	for fid in [*soups, *(c for _, c in skewers), *raws, *cultures]:
		if fid in old:
			base[fid] = (old[fid]['base_hunger'], old[fid]['base_modifier'])
		elif fid in dump and fid not in raws and fid not in cultures:
			base[fid] = (num(dump[fid]['nutrition']), num(dump[fid]['saturationModifier']))
		else:
			base[fid] = ('', '')
	hunger = {f['id']: f['nutrition'] for f in foods}
	for fid, (h, _) in base.items():
		if h == '':
			hunger.pop(fid, None)
		else:
			hunger[fid] = float(h)
	value = Hunger(live, hunger)

	table = OrderedDict()

	def put(fid, kind, **more):
		row = dict.fromkeys(HEADER, '')
		row.update(key=key(fid), item=fid, kind=kind, base_hunger=base.get(fid, ('', ''))[0], base_modifier=base.get(fid, ('', ''))[1])
		row.update(more)
		if row['hunger'] != '' and row['base_hunger'] != '' and abs(row['hunger'] - float(row['base_hunger'])) >= OUTLIER:
			row['outlier'] = 'yes'
		table[fid] = row
		return row

	def waiting(fid, kind, why):
		"""A listed food without the data to compute it: the row of the last run stays, and it is said."""
		if fid in old and old[fid]['hunger'] != '':
			table[fid] = {k: v for k, v in old[fid].items() if k in HEADER}
			table[fid]['hunger'] = int(old[fid]['hunger'])
			notes.append('%s %s: %s; the row of the last run stays' % (kind, fid, why))
		else:
			notes.append('%s %s: %s; no row' % (kind, fid, why))

	# soups
	for fid in soups:
		if fid in merged:
			notes.append('soup %s: merged into %s, no row' % (fid, merged[fid]))
		elif fid not in dump:
			waiting(fid, 'soup', 'not in the food dump')
		elif fid in FIXED:
			put(fid, 'soup', hunger=FIXED[fid], recipe='set by hand')
		elif fid not in SAME_DISH:
			r = pick_recipe(fid, live.by_out)
			if r is None:
				waiting(fid, 'soup', 'no pot or grid recipe')
				continue
			box = r.get('container')
			slots = [s for s in r['in'] if not live.members(s) <= {box, BOWL}]
			got = sum(value.slot(s, box) for s in slots) / (r['out'][0].get('n') or 1)
			put(fid, 'soup', input_hunger=num(got), hunger=max(SOUP_MIN, min(SOUP_MAX, half_up(SOUP_FACTOR * got))), recipe=r['id'],
				inputs=' + '.join('%s=%s' % (live.show(s), num(value.slot(s, box))) for s in slots))
	for fid, twin in SAME_DISH.items():
		if fid in soups and fid in dump and twin in table:
			put(fid, 'soup', hunger=table[twin]['hunger'], recipe='as ' + twin)

	# raw meat and raw fish
	meat = {}
	for fam in MEAT_FAMILIES:
		for fid in families[fam]:
			if fid in raws or fid in cultures:
				continue
			if fid in NOT_RAW_MEAT:
				notes.append('raw meat %s: left out (%s)' % (fid, NOT_RAW_MEAT[fid]))
			else:
				meat[fid] = fid.split(':')[1] in CHICKEN
	for fid in [f for fam in FISH_FAMILIES for f in families[fam] if f not in cultures]:
		if fid not in dump:
			notes.append('raw fish %s: not in the food dump, row written' % fid)
		put(fid, 'raw fish', effects='no Hunger')
	for fid, chicken in meat.items():
		if fid not in dump:
			notes.append('raw meat %s: not in the food dump, row written' % fid)
		put(fid, 'raw meat', effects=effects_text(chicken))

	# cultures: raw chicken's values
	ck = dump['minecraft:chicken']
	for k in CULTURES:
		fish = k in FISH_CULTURES
		put(by_key[k], 'culture', hunger=int(ck['nutrition']), modifier=num(ck['saturationModifier']),
			effects='' if fish else effects_text(k == 'culture_poultry'))

	# skewers
	for raw, cooked in skewers:
		slots = live.skewering.get(raw)
		if slots is None:
			r = pick_recipe(raw, live.by_out)
			slots = r and [s for s in r['in'] if not live.members(s) <= {'minecraft:stick', 'minecraft:blaze_rod'}]
		if cooked not in dump or not slots:
			for fid in (cooked, raw):
				waiting(fid, 'skewer', 'not in the food dump' if cooked not in dump else 'no recipe of its raw skewer')
			continue
		each = []
		for s in slots:
			name = live.show(s)
			each.append((name, value.slot(SKEWER_SLOTS.get(name, s), pick=median if name in MEDIAN_SLOTS else max)))
		got = sum(v for _, v in each)
		done = FIXED[cooked] if cooked in FIXED else min(SKEWER_MAX, half_up(SKEWER_FACTOR * got))
		inputs = ' + '.join('%s=%s' % (s, num(v)) for s, v in each)
		put(cooked, 'skewer', input_hunger=num(got), hunger=done, inputs=inputs,
			recipe='set by hand' if cooked in FIXED else 'as ' + raw)
		# a slot is raw meat when a food of the families above fits it; mixed vegetable and fruit slots hold none
		fits = [m for s in slots for m in live.members(s)]
		meaty = any(m in meat for m in fits)
		put(raw, 'raw skewer', hunger=half_up(RAW_SHARE * done), modifier=RAW_MODIFIER, inputs=inputs, recipe='half of ' + cooked,
			effects=effects_text('chicken' in raw) if meaty else '')
	return table


def effects_text(chicken):
	return 'Hunger 30 s 30 %' + (', Poison 5 s 10 %' if chicken else '')


def merged_ids():
	"""Items the swap lists merged into another item: their recipes and stacks follow the survivor."""
	out = {}
	for p in sorted((INSTANCE / 'development/creativeDelight/src/main/resources/data/creativedelight/swaps').glob('merges*.json')):
		for new, olds in load(p).get('merges', {}).items():
			for o in olds:
				out[o] = new
	return out


def tuning_rows(table):
	"""item key -> fields of a global.foodValueCopies absolute row."""
	rows = OrderedDict()
	for r in table.values():
		f = OrderedDict()
		if r['hunger'] != '':
			f['nutrition'] = int(r['hunger'])
		if r['modifier'] != '':
			f['saturationMod'] = float(r['modifier'])
		if r['effects']:
			f['keepEffects'] = True
			f['dropEffects'] = ['hunger'] + (['poison'] if 'Poison' in r['effects'] else [])
		if 'Hunger 30' in r['effects']:
			f['effects'] = [HUNGER] + ([POISON] if 'Poison' in r['effects'] else [])
			f['meat'] = True
		if r['kind'] in ('raw fish', 'raw meat') and 'meat' in f:
			del f['meat']                  # an existing food keeps its own flag
		rows[r['key']] = f
	return OrderedDict(sorted(rows.items()))


def main():
	ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
	ap.add_argument('--list', action='store_true', help='print every soup and skewer with its inputs')
	ap.add_argument('--check', action='store_true', help='write nothing; exit 1 when a file would change')
	ap.add_argument('--foods', type=Path, default=EXPORT / 'food/foods.json', help='foods.json to read')
	args = ap.parse_args()

	notes = []
	table = build(load(args.foods)['foods'], notes)
	order = {k: n for n, k in enumerate(('soup', 'skewer', 'raw skewer', 'culture', 'raw meat', 'raw fish'))}
	lines = sorted(table.values(), key=lambda r: (order[r['kind']], r['item']))
	text = table_io.dumps(HEADER, [[r[h] for h in HEADER] for r in lines], comments=(
		'# Generated by tools/gen_dish_values.py; the rules are there. base_hunger and base_modifier are the values before this',
		'# tool, recorded once: a rerun reads them back, so never delete this file or a base cell of a dish.'))
	tuning = json.loads(TUNING.read_text(encoding='utf-8'), object_pairs_hook=OrderedDict)
	tuning['rows'] = tuning_rows(table)
	tuning_text = dump_tuning(tuning)

	changed = [p for p, t in ((TABLE, text), (TUNING, tuning_text))
			   if not p.exists() or p.read_text(encoding='utf-8') != t]
	if not args.check:
		for p, t in ((TABLE, text), (TUNING, tuning_text)):
			if p in changed:
				table_io.replace_text(p, t)

	count = OrderedDict()
	for r in lines:
		count[r['kind']] = count.get(r['kind'], 0) + 1
	print('%d rows: %s' % (len(lines), ', '.join('%d %s' % (n, k) for k, n in count.items())))
	for n in notes:
		print('  note: ' + n)
	for r in lines:
		if args.list and r['kind'] in ('soup', 'skewer') or r['outlier']:
			print('  %-7s %-44s %4s -> %2s%s   %s' % (r['kind'], r['item'], r['base_hunger'], r['hunger'],
													  ' !' if r['outlier'] else '  ', r['inputs'] or r['recipe']))
	print('%s: %s' % ('would change' if args.check else 'wrote', ', '.join(str(p.relative_to(INSTANCE)) for p in changed) or 'nothing'))
	sys.exit(1 if args.check and changed else 0)


def dump_tuning(tuning):
	"""food_tuning.json: hand-written sections with tabs, one line per generated row and per golden set or food."""
	def lines(node, depth, flat):
		pad = '\t' * depth
		body = ['%s\t%s: %s' % (pad, json.dumps(k), lines(v, depth + 1, flat - 1) if isinstance(v, dict) and flat > 1
								else json.dumps(v, ensure_ascii=False)) for k, v in node.items()]
		return '{\n' + ',\n'.join(body) + '\n' + pad + '}'
	out = []
	for k, v in tuning.items():
		out.append('\t%s: %s' % (json.dumps(k), lines(v, 1, {'golden': 3}.get(k, 1)) if isinstance(v, dict) else json.dumps(v, ensure_ascii=False)))
	return '{\n' + ',\n'.join(out) + '\n}\n'


if __name__ == '__main__':
	main()
