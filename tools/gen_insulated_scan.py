#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Recipe scan for the item tag creativeengineering:insulated (plan_shocked_electrified.md R109, TODO
electrified-blocks #8): held items that never start the live hold on an electrified row or pylon.

An item is insulated when an insulated material is the most common input of one of its crafting-table recipes: the
insulated ingredient filling the most slots fills more than any other ingredient (a tie does not count). Insulated
materials are kubejs/generation_scripts/electrified/insulated_materials.csv plus the 'add' rows of
insulated_overrides.csv, minus its 'remove' rows; the scan repeats until nothing new is found (bricks -> brick slab
-> brick vertical slab). An ingredient with alternatives (a tag or a list) is insulated when every alternative is.
A material's 'scan' column: yes (default) as described; direct: what is crafted from it counts, but does not count in
turn (glass bottle -> honey bottle, but not honey bottle -> sugar); no: in the tag, never a recipe's insulated input.
insulated_materials.csv keeps 'family' as its first column: a line starting with '#' is a comment here and in
global.genCsv, so a '#tag' entry in the first column was dropped (electrified-blocks #13).

Reads:  kubejs/exported/tags/item_tags.json and item_tags_by_item.json (the /dumptags dump: tag members, item ids),
        the crafting_shaped / crafting_shapeless recipe JSONs in the vanilla jar (tools/pack_paths.py), mods/*.jar
        and kubejs/data/*/recipes/.
        Recipes KubeJS scripts add, change or remove at load are not seen: an item the scan gets wrong goes in
        insulated_overrides.csv.
Writes: kubejs/generation_scripts/electrified/insulated_scan.csv (item,via,recipe), read by the Engineering tag script
        data/creativeengineering/kubejs/tags/conductive_tags.js and shipped in the Creative Engineering jar.

Run: python3 tools/gen_insulated_scan.py [--check]   (--check: exit 1 when the CSV would change)
Then /reload (the instance file wins over the jar copy); rebuild Creative Engineering before a release.
"""
import argparse
import csv
import glob
import io
import json
import os
import re
import sys
import zipfile

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import pack_paths  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DIR = os.path.join(ROOT, 'kubejs', 'generation_scripts', 'electrified')
MATERIALS = os.path.join(DIR, 'insulated_materials.csv')
OVERRIDES = os.path.join(DIR, 'insulated_overrides.csv')
OUT = os.path.join(DIR, 'insulated_scan.csv')
TAGS = os.path.join(ROOT, 'kubejs', 'exported', 'tags', 'item_tags.json')
BY_ITEM = os.path.join(ROOT, 'kubejs', 'exported', 'tags', 'item_tags_by_item.json')
CRAFTING = {'minecraft:crafting_shaped', 'minecraft:crafting_shapeless'}
RECIPE_PATH = re.compile(r'^data/[^/]+/recipes/.+\.json$')


def read_csv(path):
	if not os.path.exists(path):
		return []
	with open(path, newline='', encoding='utf-8') as f:
		return [r for r in csv.DictReader(f) if not next(iter(r.values()), '').startswith('#')]


def glob_re(entry):
	full = entry if ':' in entry else 'minecraft:' + entry
	return re.compile('^' + re.escape(full).replace(r'\*', '[^:]*').replace(r'\?', '[^:]') + '$')


def resolve(entry, items, tags):
	"""Item ids of one materials or overrides entry: an id, '#tag' or a '*' glob."""
	entry = entry.strip()
	if not entry:
		return set()
	if entry.startswith('#'):
		return set(tags.get(entry[1:], ())) & items
	if '*' in entry or '?' in entry:
		r = glob_re(entry)
		return {i for i in items if r.match(i)}
	return {entry} & items


def ingredient_key(ing):
	"""A hashable key for an ingredient: ('i', id) / ('t', tag) alternatives, or None for an empty one."""
	if isinstance(ing, list):
		parts = []
		for sub in ing:
			k = ingredient_key(sub)
			if k:
				parts.extend(k)
		return tuple(sorted(set(parts))) or None
	if not isinstance(ing, dict):
		return None
	if 'item' in ing:
		return (('i', ing['item']),)
	if 'tag' in ing:
		return (('t', ing['tag']),)
	return None


def recipe_counts(data):
	"""Ingredient key -> slots filled, for a shaped or shapeless crafting recipe."""
	counts = {}
	if data.get('type') == 'minecraft:crafting_shaped':
		key = data.get('key') or {}
		for row in data.get('pattern') or []:
			for ch in row:
				if ch == ' ' or ch not in key:
					continue
				k = ingredient_key(key[ch])
				if k:
					counts[k] = counts.get(k, 0) + 1
	else:
		for ing in data.get('ingredients') or []:
			k = ingredient_key(ing)
			if k:
				counts[k] = counts.get(k, 0) + 1
	return counts


def result_id(data):
	res = data.get('result')
	if isinstance(res, str):
		return res
	if isinstance(res, dict):
		return res.get('item')
	return None


def load_recipes():
	"""Recipe id -> (result, ingredient counts). kubejs/data wins over a jar's recipe of the same id."""
	out = {}

	def take(rid, raw):
		try:
			data = json.loads(raw)
		except (ValueError, UnicodeDecodeError):
			return
		if not isinstance(data, dict) or data.get('type') not in CRAFTING:
			return
		res = result_id(data)
		if res:
			out[rid] = (res, recipe_counts(data))

	vanilla = pack_paths.vanilla_jar()
	if vanilla is None:
		print('warning: no vanilla client jar found (tools/pack_paths.py), vanilla recipes are not scanned')
	jars = ([str(vanilla)] if vanilla else []) + sorted(glob.glob(os.path.join(ROOT, 'mods', '*.jar')))
	for jar in jars:
		try:
			with zipfile.ZipFile(jar) as z:
				for name in z.namelist():
					if RECIPE_PATH.match(name):
						ns = name.split('/')[1]
						take(ns + ':' + name.split('/recipes/', 1)[1][:-5], z.read(name))
		except zipfile.BadZipFile:
			continue
	base = os.path.join(ROOT, 'kubejs', 'data')
	for path in glob.glob(os.path.join(base, '*', 'recipes', '**', '*.json'), recursive=True):
		rel = os.path.relpath(path, base).replace(os.sep, '/')
		ns, rest = rel.split('/recipes/', 1)
		with open(path, 'rb') as f:
			take(ns + ':' + rest[:-5], f.read())
	return out


def scan(recipes, seeds, removed, items, tags):
	"""Items found insulated by their recipes: item -> (main input, recipe id). seeds: item -> True when what is
	crafted from it counts in turn ('yes'), False when only the direct product counts ('direct')."""
	insulated = dict(seeds)
	found = {}

	def members(key):
		out = []
		for kind, value in key:
			out.extend([value] if kind == 'i' else tags.get(value, []))
		return out

	def alt_insulated(key):
		ms = members(key)
		# a material, or a product of a 'yes' material
		return bool(ms) and all(m in seeds or insulated.get(m) for m in ms)

	changed = True
	while changed:
		changed = False
		for rid in sorted(recipes):
			res, counts = recipes[rid]
			if res in insulated or res in found or res in removed or res not in items or not counts:
				continue
			best_ins, best_ins_key, best_other = 0, None, 0
			for key, n in counts.items():
				if alt_insulated(key):
					if n > best_ins:
						best_ins, best_ins_key = n, key
				else:
					best_other = max(best_other, n)
			if best_ins > best_other:
				insulated[res] = all(insulated[m] for m in members(best_ins_key))
				found[res] = (' '.join(('#' if k == 't' else '') + v for k, v in best_ins_key), rid)
				changed = True
	return found


def main():
	ap = argparse.ArgumentParser(description=__doc__.split('\n')[0])
	ap.add_argument('--check', action='store_true', help='exit 1 when the CSV would change')
	args = ap.parse_args()
	for need in (TAGS, BY_ITEM, MATERIALS):
		if not os.path.exists(need):
			sys.exit('missing ' + os.path.relpath(need, ROOT) + ' (run /dumptags in game for the dumps)')
	with open(TAGS, encoding='utf-8') as f:
		tags = json.load(f)
	with open(BY_ITEM, encoding='utf-8') as f:
		items = {i for per_mod in json.load(f).values() for i in per_mod}
	seeds, tagged = {}, set()
	removed = set()
	for row in read_csv(OVERRIDES):
		if row.get('action', '').strip() == 'remove':
			removed |= resolve(row['entry'], items, tags)
	for row in read_csv(MATERIALS) + [r for r in read_csv(OVERRIDES) if r.get('action', '').strip() == 'add']:
		ids = resolve(row['entry'], items, tags) - removed
		tagged |= ids
		mode = (row.get('scan') or 'yes').strip()
		for i in ids:
			if mode != 'no':
				seeds[i] = seeds.get(i, False) or mode == 'yes'
	recipes = load_recipes()
	found = {k: v for k, v in scan(recipes, seeds, removed, items, tags).items() if k not in tagged}
	buf = io.StringIO()
	w = csv.writer(buf, lineterminator='\n')
	w.writerow(['item', 'via', 'recipe'])
	for item in sorted(found):
		w.writerow([item, found[item][0], found[item][1]])
	text = buf.getvalue()
	old = open(OUT, encoding='utf-8').read() if os.path.exists(OUT) else None
	print('insulated scan: %d materials, %d crafting recipes, %d items found by recipe' % (len(tagged), len(recipes), len(found)))
	if args.check:
		if old != text:
			print('insulated_scan.csv is out of date: rerun tools/gen_insulated_scan.py')
			return 1
		return 0
	if old != text:
		os.makedirs(DIR, exist_ok=True)
		with open(OUT, 'w', encoding='utf-8', newline='') as f:
			f.write(text)
		print('wrote ' + os.path.relpath(OUT, ROOT))
	return 0


if __name__ == '__main__':
	sys.exit(main())
