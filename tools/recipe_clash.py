#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Crafting-grid clash check: does any other crafting-table recipe accept a grid that one of the target recipes
also accepts? Two recipes that match the same grid make one of them unreachable (the game takes the first it finds).

Source data (all from the live RecipeManager, so every mod, datapack and KubeJS script recipe and every removal is
already applied):
  kubejs/exported/recipes/crafting_audit.json   /dumpcraftingaudit: every RecipeType minecraft:crafting recipe,
                                                its class, isSpecial, result, slot count and blank slots
  kubejs/exported/food/recipes.json             /dumpfood: each recipe's ingredient JSON (blanks dropped); newer
                                                dumps also keep a shaped recipe's grid (w, h, grid)
  kubejs/exported/tags/item_tags.json           /dumptags: tag -> items, to resolve tag ingredients

Rules (vanilla and Forge matching):
  shapeless vs any   same number of filled slots and a one-to-one pairing of slots whose item sets overlap
  shaped vs shaped   with grids: same width and height and every cell overlaps (blank only with blank), the other
                     recipe also mirrored; without a grid: same slot and blank counts and a pairing as above,
                     reported as "layout unknown" (check the two patterns by hand, or rerun /dumpfood)
  special recipes (isSpecial: repair, dyeing, map copy...) match in code and are skipped and counted.
A clash with the same result item is reported as harmless and does not fail the check.

    python3 tools/recipe_clash.py --id creativedelight:shaped/oven --id 'creativedelight:shapeless/*_hammering'
    python3 tools/recipe_clash.py --output creativedelight:oven
    --check   exit 1 when a target clashes with a recipe making something else, or a target is missing from the dump
"""
import argparse
import fnmatch
import json
import sys
from pathlib import Path

INSTANCE = Path(__file__).resolve().parent.parent
AUDIT = INSTANCE / 'kubejs/exported/recipes/crafting_audit.json'
RECIPES = INSTANCE / 'kubejs/exported/food/recipes.json'
TAGS = INSTANCE / 'kubejs/exported/tags/item_tags.json'
SHAPED_IFACE = 'net.minecraftforge.common.crafting.IShapedRecipe'


def load(path):
	if not path.exists():
		# the dumps are not tracked: a checkout without them has nothing to check, which is not a failure
		print(f'skipped: no {path.relative_to(INSTANCE)} (run /dumpall in game)')
		sys.exit(0)
	return json.loads(path.read_text(encoding='utf-8'))


class Items:
	"""Ingredient JSON -> frozenset of item ids (None when the form is not understood)."""

	def __init__(self, tags):
		self.tags = tags
		self.cache = {}

	def of(self, raw):
		if raw in self.cache:
			return self.cache[raw]
		try:
			out = self._walk(json.loads(raw))
		except (ValueError, TypeError):
			out = None
		res = frozenset(out) if out is not None else None
		self.cache[raw] = res
		return res

	def _walk(self, j):
		if isinstance(j, list):
			acc = set()
			for x in j:
				sub = self._walk(x)
				if sub is None:
					return None
				acc |= sub
			return acc
		if not isinstance(j, dict):
			return None
		kind = j.get('type', '')
		if kind in ('forge:compound',):
			return self._walk(j.get('children', []))
		if kind in ('forge:difference', 'forge:intersection'):
			return self._walk(j.get('base', j.get('children', [])))   # a superset: may over-report
		if isinstance(j.get('item'), str):
			return {j['item']}
		if isinstance(j.get('tag'), str):
			return set(self.tags.get(j['tag'], []))
		return None


def matching(a, b):
	"""Perfect one-to-one pairing between item-set lists a and b (same length) where paired sets overlap."""
	if len(a) != len(b):
		return False
	pair = [-1] * len(b)

	def augment(i, seen):
		for k, sb in enumerate(b):
			if k in seen or not (a[i] & sb):
				continue
			seen.add(k)
			if pair[k] < 0 or augment(pair[k], seen):
				pair[k] = i
				return True
		return False
	return all(augment(i, set()) for i in range(len(a)))


def grid_overlap(r, o):
	w, h = r['w'], r['h']
	if (w, h) != (o['w'], o['h']):
		return False

	def same(cells_o):
		for x, y in zip(r['cells'], cells_o):
			if (x is None) != (y is None):
				return False
			if x is not None and not (x & y):
				return False
		return True
	if same(o['cells']):
		return True
	mirrored = [o['cells'][row * w + (w - 1 - col)] for row in range(h) for col in range(w)]
	return same(mirrored)


def build(audit, dump, items):
	"""Recipe rows: id, result, shaped, filled (item sets of non-blank slots), n, blank, and w/h/cells with a grid."""
	classes = audit.get('classes', {})
	by_id = {r['id']: r for r in dump['recipes']}
	rows, skipped = [], {'special': 0, 'no_ingredients': 0, 'unreadable': 0}
	for a in audit['recipes']:
		if a.get('special') is True or a.get('error'):
			skipped['special'] += 1
			continue
		d = by_id.get(a['id'])
		if not d or not d.get('in'):
			skipped['no_ingredients'] += 1
			continue
		filled = [items.of(s) for s in d['in']]
		if any(f is None for f in filled):
			skipped['unreadable'] += 1
			continue
		row = {
			'id': a['id'], 'result': (a.get('result') or '').split(' x')[0], 'filled': filled,
			'shaped': SHAPED_IFACE in classes.get(a.get('cls'), []),
			'n': a.get('ingredients') if isinstance(a.get('ingredients'), int) else len(filled),
			'blank': a.get('blank', 0) or 0,
		}
		if row['shaped'] and d.get('grid') and d.get('w') and d.get('h'):
			row['w'], row['h'] = d['w'], d['h']
			row['cells'] = [items.of(s) if s else None for s in d['grid']]
		rows.append(row)
	return rows, skipped


def clash(t, o):
	"""None, 'exact' or 'layout unknown'."""
	if len(t['filled']) != len(o['filled']) or any(not s for s in o['filled']):
		return None
	if t['shaped'] and o['shaped']:
		if 'cells' in t and 'cells' in o:
			return 'exact' if grid_overlap(t, o) else None
		if (t['n'], t['blank']) != (o['n'], o['blank']):
			return None
		return 'layout unknown' if matching(t['filled'], o['filled']) else None
	return 'exact' if matching(t['filled'], o['filled']) else None


def main():
	ap = argparse.ArgumentParser(description=__doc__.split('\n')[0])
	ap.add_argument('--id', action='append', default=[], help='target recipe id (glob), repeatable')
	ap.add_argument('--output', action='append', default=[], help='target: every crafting recipe making this item')
	ap.add_argument('--check', action='store_true', help='exit 1 on a clash with another result or a missing target')
	args = ap.parse_args()
	if not args.id and not args.output:
		ap.error('give --id or --output')

	audit, dump, tags = load(AUDIT), load(RECIPES), load(TAGS)
	rows, skipped = build(audit, dump, Items(tags))
	targets = [r for r in rows if any(fnmatch.fnmatchcase(r['id'], p) for p in args.id) or r['result'] in args.output]
	bad = 0
	for p in args.id:
		if not any(fnmatch.fnmatchcase(r['id'], p) for r in targets):
			print(f'MISSING  {p}: no readable crafting recipe with this id in the dump')
			bad += 1
	for t in targets:
		hits = [(o, clash(t, o)) for o in rows if o['id'] != t['id']]
		hits = [(o, k) for o, k in hits if k]
		kind = 'shaped' if t['shaped'] else 'shapeless'
		print(f'{t["id"]} ({kind}, {len(t["filled"])} filled) -> {t["result"]}: {len(hits)} clash(es)')
		for o, k in hits:
			same = o['result'] == t['result']
			if not same:
				bad += 1
			note = 'same result, harmless' if same else k
			print(f'  {"OK  " if same else "CLASH"} {o["id"]} -> {o["result"]} [{note}]')
	no_grid = sum(1 for r in rows if r['shaped'] and 'cells' not in r)
	print(f'checked {len(rows)} crafting recipes; skipped {skipped["special"]} special, '
		  f'{skipped["no_ingredients"]} without ingredient data, {skipped["unreadable"]} with an unreadable ingredient; '
		  f'{no_grid} shaped without a grid in the dump')
	if args.check and bad:
		sys.exit(1)


if __name__ == '__main__':
	main()
