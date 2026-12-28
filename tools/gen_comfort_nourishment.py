#!/usr/bin/env python3
"""Comfort / Nourishment split (feature_writeup/comfort_nourishment.md section 9 and appendix C): resolve the rules
below into kubejs/generation_scripts/food/comfort_nourishment.json.

Creative Delight's creativedelight/comfort_nourishment.js reads that file on ItemEvents.modification (startup)
and sets Farmer's Delight's Comfort / Nourishment on every food. Other effects, hunger and flags are not touched.

Ruled forms: foods that hand back a bowl, a mason jar or a shulker bowl. First match wins:
  4+ inputs, input hunger 8+, output hunger 10+   Nourishment
  3+ inputs, input hunger 5+                      Comfort
  output hunger 10+                               Comfort
  otherwise                                       neither
Length: output hunger under 10 -> 120 s, 10 and up -> 240 s; Comfort at output hunger 7 or less -> 60 s.
  Inputs = ingredient slots of the food's recipe, the container left out. Recipe: the cooking pot recipe, else
  shapeless, else shaped crafting (first id); a feast serving uses its feast block's recipe. A slot counts its lowest
  hunger food member; a slot with no food member takes the cheapest recipe value of its items (two levels deep),
  else 0 (CN-D9: base value 0). (Copper cup meals were ruled too until the pack dropped the cups, dishes/meals #53.)
  A ruled food with no recipe found keeps its effects (listed under `keep`, hand check: appendix B.2).
Golden foods (the members of `golden.foods` in food_tuning.json, plus GOLDEN_EXTRA) override every rule and every pin:
Nourishment only, for the seconds of their family's golden or gilded set. A food that only has the golden food type
(Blazing Apple, Glowing Apple, Copper Carrot) is no golden food here.
Bottles (glass bottle remainder): both effects removed. Every other food: Nourishment removed, Comfort kept (the
applier does that at runtime for every food not listed here); a kept Comfort at output hunger 7 or less is set to
60 s. Cans are skipped: they copy their source food through
tools/gen_can_types.py, which applies this file to the source's effects.

Form fallback (comfort_nourishment.md section 11): where neither the rules nor a pin set an effect, the food type decides.
It covers every bowl form, and the other foods that gave Nourishment before the split (FORM_CARRIERS); it does not give an
effect to every sandwich or cake. Soups, salads, sweets and bars Comfort; meals and handheld food Nourishment; rice and
curry dishes and meaty stews as named in FORM_NAMED. Same lengths as above, on the hunger tools/gen_dish_values.py sets.
Mushroom Stew, Beetroot Soup and Rabbit Stew: Comfort 30 s. Formless foods (pickles, sauces, ingredient jars: NEEDS_EFFECT)
get neither and are listed as `needs_effect`.

Jellies (id ending in _jelly) never give Comfort or Nourishment (owner, 2026-11-21).
Pins: every food listed in comfort_nourishment_pins.csv keeps the treatment written there
(set effect and seconds, keep, strip, or default = not listed), whatever the rules above say, so a rerun on a newer
dump never moves an existing food. The rules decide only foods that are not pinned (a newly added mod's foods).
--pin-current rewrites the pin table from the JSON as it is now plus every other food of the dump (as default),
leaving out the namespaces named with --unpinned.

The rules never look at a food's current Comfort / Nourishment, so the output does not shift after the game has
applied it. Restart the game after a run.

    python3 tools/gen_comfort_nourishment.py            write the JSON, print a summary
    python3 tools/gen_comfort_nourishment.py --list     also print every ruled food with its inputs
    python3 tools/gen_comfort_nourishment.py --pin-current [--unpinned NS ...]   rewrite the pin table, then exit

Source data (all under kubejs/exported/, from /dumpall): food/foods.json, food/recipes.json, food/food_blocks.json,
tags/item_tags.json; kubejs/generation_scripts/food/food_types.json, food_tuning.json (golden sets, new hunger). Run
tools/gen_dish_values.py first.
"""
import argparse
import json
import sys
from collections import OrderedDict
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import pack_paths  # noqa: E402
import table_io  # noqa: E402

INSTANCE = pack_paths.INSTANCE
EXPORT = INSTANCE / 'kubejs/exported'
OUT = INSTANCE / 'kubejs/generation_scripts/food/comfort_nourishment.json'
FOOD_TYPES = INSTANCE / 'kubejs/generation_scripts/food/food_types.json'
TUNING = INSTANCE / 'kubejs/generation_scripts/food/food_tuning.json'
PINS = INSTANCE / 'kubejs/generation_scripts/food/comfort_nourishment_pins.csv'
PIN_HEADER = ['key', 'treatment', 'seconds']
PIN_TREATMENTS = ('comfort', 'nourishment', 'none', 'keep', 'strip', 'default')
COMFORT = 'farmersdelight:comfort'
NOURISHMENT = 'farmersdelight:nourishment'

# ── rules (comfort_nourishment.md 9.0, CN-D6 recommended numbers) ──
NOURISH_INPUTS, NOURISH_HUNGER, NOURISH_OUTPUT = 4, 8, 10
COMFORT_INPUTS, COMFORT_HUNGER = 3, 5
FALLBACK_OUTPUT = 10
LONG_FROM, SHORT_SECONDS, LONG_SECONDS = 10, 120, 240
SHORT_COMFORT_UP_TO, SHORT_COMFORT_SECONDS = 7, 60     # Comfort on a food restoring 7 or less
# Golden foods outside the sets of food_tuning.json, ruled as golden (plan_scratch_bugfix_1103 5.4): food id -> Nourishment seconds
GOLDEN_EXTRA = {'farmersdelight:gleaming_salad': 120}
# ── form fallback (section 11); item_dict keys ──
FORM_EFFECT = {'soup': 'comfort', 'salad': 'comfort', 'sweet': 'comfort', 'meal': 'nourishment', 'meal/feast': 'nourishment',
			   'handheld': 'nourishment', 'handheld/skewer': 'nourishment'}
# what a food type cannot say: plain rice and curry, stews and rice with meat (Nourishment from 10 hunger), bars
MEATY = 'meaty'
FORM_NAMED = {'cooked_rice': 'comfort', 'ender_paella': 'comfort', 'ender_paella_wood': 'comfort',
			  'veil_of_flames_risotto': 'comfort', 'amberveiled_curry': 'comfort', 'chicken_curry': 'comfort',
			  'coconut_curry': 'comfort', 'nutritional_bar': 'comfort', 'insect_stew': MEATY, 'strider_moss_stew': MEATY,
			  'ender_bamboo_rice': MEATY}
MEATY_FROM = 10
# not a bowl form, but gave Nourishment before the split (appendix C.5)
FORM_CARRIERS = ('deluxe_cheeseburger', 'deluxe_burger', 'stuffed_burrito',
				 'cheese_pizza_slice', 'meat_pizza_slice', 'tropical_pizza_slice', 'street_corn', 'tamale',
				 'grilled_potato_skewer', 'smore', 'pumpkin_cake_slice', 'cider_donut', 'nutritional_bar', 'turnip_cake',
				 'ender_bamboo_rice')
# feast bowls that keep the effect of their mod
FORM_KEEPS = ('plate_of_stuffed_hoglin_ham', 'plate_of_stuffed_hoglin_roast', 'plate_of_stuffed_hoglin_snout',
			  'dragon_leg_with_sauce', 'stuffed_shulker_bowl', 'glow_berry_jam_jar', 'sweet_berry_jam_jar')
VANILLA_SOUPS, VANILLA_SOUP_SECONDS = ('mushroom_stew', 'beetroot_soup', 'rabbit_stew'), 30
# no form: neither effect, to get another one later
NEEDS_EFFECT = ('pickle', 'pickled_beetroot', 'pickled_egg', 'pickled_onion', 'pickled_pepper', 'pickled_carrots',
				'pickled_potatoes', 'century_egg', 'tomato_sauce', 'chorus_sauce', 'batter', 'apple_sauce_jar', 'nut_mash_jar',
				'vinegar_jar', 'honey_jar', 'nut_milk_jar', 'mulberry_jam_bottle', 'cooked_nether_wart', 'scrambled_eggs',
				'pale_jane', 'rice_wine', 'miners_delight_moss', 'relish_bottle', 'relish_jar', 'dog_food', 'cat_food')
BASE_VALUE = 0          # CN-D9: a non-food input with no recipe value
CRAFT_DEPTH = 2         # crafted non-food inputs: cheapest recipe, two levels deep

BOWL = 'minecraft:bowl'
RULED_CONTAINERS = {BOWL, 'vintagedelight:empty_mason_jar', 'endersdelight:shulker_bowl'}
BOTTLE = 'minecraft:glass_bottle'
# foods that hand back their container in code (no crafting remainder, so the dump shows none): Oceanic Delight's
# OceanicFood bowls (creativeDelight members/oceanic OceanicItems, `container(BOWL)`), dishes/ocean #8
CODE_CONTAINERS = {'oceanic_delight:' + n: BOWL for n in (
	'bowl_of_paella', 'caesar_salad', 'fish_egg_noodle_soup', 'globular_rice', 'glow_squid_stew', 'pasta_with_eyeball',
	'plate_of_stuffed_pufferfish', 'potato_salad', 'sea_salad', 'shrimp_rice', 'shrimp_stew', 'squid_and_pickles',
	'squid_salad')}
# feast servings the food_blocks dump does not link (Oceanic's own plate blocks): serving -> feast block item
CODE_FEASTS = {'oceanic_delight:bowl_of_paella': 'oceanic_delight:paella_plate',
			   'oceanic_delight:plate_of_stuffed_pufferfish': 'oceanic_delight:stuffed_pufferfish'}
CAN_NAMESPACES = ('creativedelight', 'canned_goods')
RECIPE_ORDER = ('farmersdelight:cooking', 'minecraft:crafting_shapeless', 'minecraft:crafting_shaped')
# recipes a crafted non-food input is valued through
VALUE_TYPES = set(RECIPE_ORDER)


def load(rel):
	with open(EXPORT / rel, encoding='utf-8') as fh:
		return json.load(fh)


class Values:
	def __init__(self, foods, recipes, tags):
		self.hunger = {f['id']: f['nutrition'] for f in foods}
		self.tags = tags
		self.makes = {}
		for r in recipes:
			if r['type'] in VALUE_TYPES and len(r['out']) == 1:
				self.makes.setdefault(r['out'][0]['id'], []).append(r)
		self.memo = {}

	def members(self, raw):
		"""Item ids an ingredient slot accepts."""
		ing = json.loads(raw) if isinstance(raw, str) else raw
		if isinstance(ing, list):
			return [m for part in ing for m in self.members(part)]
		if 'item' in ing:
			return [ing['item']]
		if 'tag' in ing:
			return list(self.tags.get(ing['tag'], []))
		for k in ('children', 'ingredients'):
			if k in ing:
				return [m for part in ing[k] for m in self.members(part)]
		if 'base' in ing:
			return self.members(ing['base'])
		return []

	def crafted(self, item, depth):
		if depth <= 0:
			return None
		key = (item, depth)
		if key not in self.memo:
			self.memo[key] = None   # cycle guard
			best = None
			for r in self.makes.get(item, []):
				n = r['out'][0].get('n') or 1
				total = sum(self.slot(s, depth - 1, drop=r.get('container')) for s in r['in'])
				v = total / n
				best = v if best is None else min(best, v)
			self.memo[key] = best
		return self.memo[key]

	def slot(self, raw, depth=CRAFT_DEPTH, drop=None):
		ms = [m for m in self.members(raw) if m != drop]
		food = [self.hunger[m] for m in ms if m in self.hunger]
		if food:
			return min(food)
		made = [v for v in (self.crafted(m, depth) for m in ms) if v is not None]
		return min(made) if made else BASE_VALUE


def is_slot(raw, container):
	ing = json.loads(raw) if isinstance(raw, str) else raw
	return not (isinstance(ing, dict) and ing.get('item') in (container, BOWL))


def pick_recipe(item, recipes_by_out):
	rs = recipes_by_out.get(item, [])
	for t in RECIPE_ORDER:
		hits = sorted((r for r in rs if r['type'] == t), key=lambda r: r['id'])
		if hits:
			return hits[0]
	return None


def decide(inputs, in_hunger, out_hunger):
	if inputs >= NOURISH_INPUTS and in_hunger >= NOURISH_HUNGER and out_hunger >= NOURISH_OUTPUT:
		effect = 'nourishment'
	elif inputs >= COMFORT_INPUTS and in_hunger >= COMFORT_HUNGER:
		effect = 'comfort'
	elif out_hunger >= FALLBACK_OUTPUT:
		effect = 'comfort'
	else:
		return None, 0
	return effect, length(effect, out_hunger)


def length(effect, out_hunger):
	if effect == 'comfort' and out_hunger <= SHORT_COMFORT_UP_TO:
		return SHORT_COMFORT_SECONDS
	return LONG_SECONDS if out_hunger >= LONG_FROM else SHORT_SECONDS


def tuning():
	with open(TUNING, encoding='utf-8') as fh:
		return json.load(fh)


def golden_foods():
	"""food id -> Nourishment seconds of the golden and gilded foods (food_tuning.json `golden`)."""
	_, key_val, _ = pack_paths.parse_item_dict()
	golden, out = tuning()['golden'], {}
	for family, rows in golden['foods'].items():
		seconds = [next(fx['seconds'] for fx in golden['sets'][family][tier] if fx['effect'] == 'nourishment')
				   for tier in ('golden', 'gilded')]
		for row in rows:
			for k, n in zip(row[1:], seconds):
				if k:
					out[key_val[k]] = n
	out.update(GOLDEN_EXTRA)
	return out


def form_fallback(ruled, keep, bottles, by_id, key):
	"""Section 11: an effect by food type where nothing else set one. Changes the three lists; returns (needs_effect, notes)."""
	_, key_val, _ = pack_paths.parse_item_dict()
	with open(FOOD_TYPES, encoding='utf-8') as fh:
		types = json.load(fh)['types']
	type_of = {}
	for t in FORM_EFFECT:
		for k in types.get(t, []):
			type_of[k if ':' in k else key_val.get(k)] = t
	golden = golden_foods()
	notes, marked = [], []
	fid_of = lambda k: k if ':' in k else key_val.get(k)
	for k in (*FORM_NAMED, *FORM_CARRIERS, *FORM_KEEPS, *VANILLA_SOUPS, *NEEDS_EFFECT):
		if fid_of(k) not in by_id:
			notes.append('%s: %s' % (k, 'not in the food dump' if fid_of(k) else 'no item_dict key'))

	def give(fid, effect, seconds, why):
		f = by_id[fid]
		if fid in keep:
			keep.remove(fid)
		if fid in bottles:
			bottles.remove(fid)
		ruled[fid] = dict(effect=effect, seconds=seconds, inputs=0, input_hunger=0, output=f['nutrition'], now=current(f),
						  recipe=why, feast=False, name=f.get('name'))

	for fid, f in by_id.items():
		k = key(fid)
		if k in NEEDS_EFFECT:
			marked.append(fid)
			if fid not in bottles:
				give(fid, None, 0, 'formless')
			continue
		if fid.split(':')[0] in CAN_NAMESPACES or fid in golden or fid.endswith('_jelly') or k in FORM_KEEPS:
			continue
		if k in VANILLA_SOUPS:
			give(fid, 'comfort', VANILLA_SOUP_SECONDS, 'vanilla soup')
			continue
		if fid in bottles or (ruled.get(fid) or {}).get('effect'):
			continue
		bowl = (f.get('remainder') or CODE_CONTAINERS.get(fid)) in RULED_CONTAINERS
		if not bowl and k not in FORM_CARRIERS:
			continue
		effect = FORM_NAMED.get(k) or FORM_EFFECT.get(type_of.get(fid))
		if effect is None:
			notes.append('%s: no form for its food type, left as it is' % k)
			continue
		if effect == MEATY:
			effect = 'nourishment' if f['nutrition'] >= MEATY_FROM else 'comfort'
		give(fid, effect, length(effect, f['nutrition']), 'form')
	return sorted(marked), notes


def current(f):
	ids = {e['effect'] for e in f.get('effects') or []}
	c, n = COMFORT in ids, NOURISHMENT in ids
	return 'both' if c and n else 'comfort' if c else 'nourishment' if n else None


def build():
	foods = load('food/foods.json')['foods']
	recipes = load('food/recipes.json')['recipes']
	blocks = load('food/food_blocks.json')['blocks']
	tags = load('tags/item_tags.json')
	values = Values(foods, recipes, tags)
	# the hunger the next start sets, for the lengths; ingredients keep the dump's
	first_key = pack_paths.item_dict_first_keys(pack_paths.item_dict_text(), tags=False, skip_keys=('na', 'none'))
	tuned = tuning().get('rows', {})
	for f in foods:
		f['nutrition'] = tuned.get(first_key.get(f['id'], f['id']), {}).get('nutrition', f['nutrition'])
	by_out = {}
	for r in recipes:
		for o in r['out']:
			by_out.setdefault(o['id'], []).append(r)
	feast_of = dict(CODE_FEASTS)
	feast_of.update({b['serving']: b['id'] for b in blocks if b.get('serving')})
	by_id = {f['id']: f for f in foods}

	def inputs_of(fid, container):
		src = feast_of.get(fid, fid)
		r = pick_recipe(src, by_out)
		if r is None and src != fid:
			r = pick_recipe(fid, by_out)
		if r is None:
			return None
		slots = [s for s in r['in'] if is_slot(s, container)]
		drop = r.get('container')
		return len(slots), sum(values.slot(s, drop=drop) for s in slots), r, src != fid

	golden = golden_foods()
	ruled, keep, bottles = OrderedDict(), [], []
	for f in sorted(foods, key=lambda f: f['id']):
		fid, rem = f['id'], f.get('remainder') or CODE_CONTAINERS.get(f['id'])
		if fid.split(':')[0] in CAN_NAMESPACES:
			continue
		if fid in golden:
			ruled[fid] = dict(effect='nourishment', seconds=golden[fid], inputs=0, input_hunger=0,
							  output=f['nutrition'], now=current(f), recipe='golden', feast=False, name=f.get('name'))
			continue
		if fid.split(':')[1].endswith('_jelly'):
			ruled[fid] = dict(effect=None, seconds=0, inputs=0, input_hunger=0, output=f['nutrition'],
							  now=current(f), recipe='jelly', feast=False, name=f.get('name'))
			continue
		if rem == BOTTLE:
			bottles.append(fid)
			continue
		if rem not in RULED_CONTAINERS:
			# every other food keeps only its Comfort; a light one gets the short Comfort
			if current(f) in ('comfort', 'both') and f['nutrition'] <= SHORT_COMFORT_UP_TO:
				ruled[fid] = dict(effect='comfort', seconds=SHORT_COMFORT_SECONDS, inputs=0, input_hunger=0,
								  output=f['nutrition'], now=current(f), recipe='kept Comfort', feast=False,
								  name=f.get('name'))
			continue
		got = inputs_of(fid, rem)
		if got is None:
			keep.append(fid)
			continue
		n, hunger, r, feast = got
		effect, seconds = decide(n, hunger, f['nutrition'])
		ruled[fid] = dict(effect=effect, seconds=seconds, inputs=n, input_hunger=hunger, output=f['nutrition'],
						  now=current(f), recipe=r['id'], feast=feast, name=f.get('name'))
	return ruled, keep, bottles, by_id


def read_pins():
	"""key -> (treatment, seconds) from the pin table; empty when there is none."""
	pins = OrderedDict()
	for row in table_io.read_dicts(PINS):
		t = row['treatment']
		if t not in PIN_TREATMENTS:
			sys.exit('%s line %d: unknown treatment %r' % (PINS.name, row['_line'], t))
		pins[row['key']] = (t, int(row['seconds'] or 0))
	return pins


def pin_current(by_id, key, unpinned):
	"""Write the pin table from the JSON as it is now; dump foods not in it are pinned as default."""
	cur = json.loads(OUT.read_text(encoding='utf-8'))
	rows = OrderedDict()
	for k, v in cur['set'].items():
		rows[k] = [k, v['effect'], v['seconds']]
	for k in cur['keep']:
		rows[k] = [k, 'keep', 0]
	for k in cur['strip']:
		rows[k] = [k, 'strip', 0]
	for fid in sorted(by_id):
		ns = fid.split(':')[0]
		if ns in CAN_NAMESPACES or ns in unpinned:
			continue
		rows.setdefault(key(fid), [key(fid), 'default', 0])
	for k in list(rows):
		fid = k if ':' in k else None
		if fid and fid.split(':')[0] in unpinned:
			del rows[k]
	table_io.write(PINS, PIN_HEADER, list(rows.values()), comments=(
		'# Comfort / Nourishment pins (owner, 2026-11-21): tools/gen_comfort_nourishment.py gives each listed food this',
		'# treatment instead of its rules. treatment: comfort | nourishment | none (set, with seconds) | keep | strip |',
		'# default (not listed: the runtime removes Nourishment, keeps Comfort). Keys as in comfort_nourishment.json.'))
	print('wrote %s: %d pins (unpinned namespaces: %s)' % (PINS.relative_to(INSTANCE), len(rows),
														   ', '.join(sorted(unpinned)) or 'none'))


def main():
	ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
	ap.add_argument('--list', action='store_true', help='print every ruled food with its inputs')
	ap.add_argument('--pin-current', action='store_true', help='rewrite the pin table from the current JSON, then exit')
	ap.add_argument('--unpinned', nargs='*', default=[], help='with --pin-current: namespaces left to the rules')
	args = ap.parse_args()

	ruled, keep, bottles, by_id = build()
	first_key = pack_paths.item_dict_first_keys(pack_paths.item_dict_text(), tags=False, skip_keys=('na', 'none'))
	key = lambda fid: first_key.get(fid, fid)
	if args.pin_current:
		pin_current(by_id, key, set(args.unpinned))
		return

	# pins win over the rules (jellies excepted: never Comfort or Nourishment)
	pins, golden = read_pins(), golden_foods()
	pinned = 0
	for fid in list(by_id):
		k = key(fid)
		if k not in pins or fid in golden or fid.split(':')[1].endswith('_jelly'):
			continue
		t, seconds = pins[k]
		ruled.pop(fid, None)
		if fid in keep:
			keep.remove(fid)
		if fid in bottles:
			bottles.remove(fid)
		if t in ('comfort', 'nourishment', 'none'):
			ruled[fid] = dict(effect=None if t == 'none' else t, seconds=seconds, inputs=0, input_hunger=0,
							  output=by_id[fid]['nutrition'], now=current(by_id[fid]), recipe='pinned', feast=False,
							  name=by_id[fid].get('name'))
		elif t == 'keep':
			keep.append(fid)
		elif t == 'strip':
			bottles.append(fid)
		pinned += 1
	needs, notes = form_fallback(ruled, keep, bottles, by_id, key)
	ruled = OrderedDict(sorted(ruled.items()))
	keep.sort()
	bottles.sort()

	out = OrderedDict()
	out['_readme'] = ('Generated by python3 tools/gen_comfort_nourishment.py; edit the rules there, not this file. '
					  'set: food -> Comfort / Nourishment and seconds ("none" = neither); keep: ruled foods with no '
					  'recipe found, left as they are; strip: both effects removed (bottles); needs_effect: formless foods without either effect, to '
					  'get another one later (a list for that pass, read by nothing). Every other food loses '
					  'Nourishment at runtime. Keys are item_dict keys, raw ids where the item has no key. Read by '
					  'Creative Delight creativedelight/comfort_nourishment.js and tools/gen_can_types.py; restart '
					  'to apply.')
	out['set'] = OrderedDict((key(fid), OrderedDict([('effect', d['effect'] or 'none'), ('seconds', d['seconds'])]))
							 for fid, d in ruled.items())
	out['keep'] = [key(fid) for fid in keep]
	out['strip'] = [key(fid) for fid in bottles]
	out['needs_effect'] = [key(fid) for fid in needs]
	OUT.parent.mkdir(parents=True, exist_ok=True)
	text = json.dumps(out, indent='\t', ensure_ascii=False) + '\n'
	old = OUT.read_text(encoding='utf-8') if OUT.exists() else None
	OUT.write_text(text, encoding='utf-8')

	counts = OrderedDict()
	for d in ruled.values():
		k = (d['now'] or '-', d['effect'] or '-')
		counts[k] = counts.get(k, 0) + 1
	print('%d ruled foods (%d unchanged), %d kept (no recipe found), %d bottles stripped, %d pinned'
		  % (len(ruled), sum(1 for d in ruled.values() if d['now'] == d['effect']), len(keep), len(bottles), pinned))
	for (now, rule), n in sorted(counts.items()):
		print('  %-11s -> %-11s %3d' % (now, rule, n))
	others = [f for f in by_id.values() if f['id'] not in ruled and f['id'] not in keep and f.get('remainder') != BOTTLE
			  and f['id'].split(':')[0] not in CAN_NAMESPACES and current(f) in ('nourishment', 'both')]
	print('%d other foods lose Nourishment at runtime' % len(others))
	for n in notes:
		print('  note: ' + n)
	if keep:
		print('kept, hand check (no recipe found): ' + ', '.join(keep))
	if args.list:
		for fid, d in ruled.items():
			print('  %-11s %-11s %3d s  in %d / %2d  out %2d  %s  (%s%s)' % (
				d['now'] or '-', d['effect'] or '-', d['seconds'], d['inputs'], d['input_hunger'], d['output'],
				fid, d['recipe'], ', feast' if d['feast'] else ''))
	print('wrote %s%s' % (OUT.relative_to(INSTANCE), '' if old != text else ' (unchanged)'))


if __name__ == '__main__':
	main()
