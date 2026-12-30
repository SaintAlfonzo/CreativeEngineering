#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Headless check of the world-interaction JEI tabs (feature_writeup/jei_coverage.md 4), run by tools/test_jei_world.sh.

For every row of every tab: the tab, its title and icon exist, slots are well formed, use slots are outputs, linked slots
have equal length and no row repeats another. For the tabs in STRICT also: every item, block, fluid, entity and tag is
in the dumps, none is a removed, merged or swapped-away id, the notes fit in the three drawn lines, and the generated
files match their generators. Every dumped recipe type has a JEI category or a line in recipe_type_pages.csv.
Info pages written in scripts must not repeat the first line of what a STRICT tab shows (INFO_MOVED).
"""
import csv
import json
import re
import sys
from pathlib import Path

TOOLS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(TOOLS))
import render_recipe  # noqa: E402
from jei_world import tab_machines, tab_soil_yield  # noqa: E402
from jei_world.common import EXPORTED, OUT, ROOT, Context, removed_items  # noqa: E402

STRICT = {'hoe_shovel', 'rich_soil', 'pouring', 'harvesting', 'machine_fuel', 'reservoirs'}
INFO_MOVED = ['Mushroom colonies']
COMPAT = ROOT / 'development/creativeCompat/src/main'
WIDTH, LINES = 160, 3
SINGLE = {'item': 'item', 'block': 'block', 'fluid': 'fluid', 'entity': 'entity'}
MANY = {'items': 'item', 'blocks': 'block', 'fluids': 'fluid', 'entities': 'entity'}
TAGS = {'tag': 'item', 'block_tag': 'block'}
EXTRA = {'count', 'nbt', 'chance', 'label', 'amount', 'use'}
fails = []


def fail(text):
	fails.append(text)
	print(f'FAIL {text}')


def names():
	entries = json.loads((EXPORTED / 'display_names.json').read_text(encoding='utf-8'))['entries']
	return {kind: {e['id'] for e in found} for kind, found in entries.items()}


def slot_ids(slot):
	"""[(kind, id)] of a slot; tags as (kind + '_tag', id)."""
	out = [(k, slot[f]) for f, k in SINGLE.items() if f in slot]
	for f, k in MANY.items():
		out += [(k, i) for i in slot.get(f, [])]
	out += [('item', s['item']) for s in slot.get('stacks', [])]
	out += [(k + '_tag', slot[f].lstrip('#')) for f, k in TAGS.items() if f in slot]
	return out


def lines(notes):
	text = ''
	for n in notes:
		if text:
			text += ' ' if text[-1] in '.!?:;,' else '. '
		text += n.strip()
	count, line = 1, ''
	for word in text.split(' '):
		new = f'{line} {word}'.strip()
		if render_recipe.text_width(new) + 1 > WIDTH and line:
			count, line = count + 1, word
		else:
			line = new
	return count


def main():
	java = (COMPAT / 'java/com/SaintAlfonzo/creativecompat/compat/jei/world/WorldTab.java').read_text(encoding='utf-8')
	tabs = {m.group(1): (re.findall(r'"([^"]+)"', m.group(2)), re.findall(r'"([^"]+)"', m.group(3)))
			for m in re.finditer(r'^\t[A-Z_]+\("(\w+)", List\.of\(([^)]*)\), List\.of\(([^)]*)\)\)', java, re.M)}
	lang = json.loads((COMPAT / 'resources/assets/creativecompat/lang/en_us.json').read_text(encoding='utf-8'))
	known = names()
	tags = {k: json.loads((EXPORTED / f'tags/{k}_tags.json').read_text(encoding='utf-8')) for k in ('item', 'block')}
	gone = removed_items()
	seen, total = {}, 0
	for tab in tabs:
		if f'creativecommon.jei.world.{tab}' not in lang:
			fail(f'{tab}: no title in the lang file')
		if tab in STRICT:
			for i in tabs[tab][0] + tabs[tab][1]:
				if not (tags['item'].get(i[1:]) if i.startswith('#') else i in known['item']):
					fail(f'{tab}: icon or catalyst {i} unknown')
	for tab in STRICT - set(tabs):
		fail(f'{tab}: not in WorldTab')
	for f in sorted(OUT.glob('*/*.json')):
		tab, where = f.parent.name, f'{f.parent.name}/{f.name}'
		if tab not in tabs:
			fail(f'{where}: tab not in WorldTab')
			continue
		data = json.loads(f.read_text(encoding='utf-8'))
		for n, r in enumerate(data['rows']):
			total += 1
			at = f'{where} row {n}'
			if not 1 <= len(r['inputs']) <= 3 or not 1 <= len(r['outputs']) <= 6:
				fail(f'{at}: {len(r["inputs"])} inputs, {len(r["outputs"])} outputs')
			slots = r['inputs'] + ([r['action']] if 'action' in r else []) + r['outputs']
			for s in slots:
				extra = set(s) - set(SINGLE) - set(MANY) - set(TAGS) - EXTRA - {'stacks', 'effect'}
				if extra:
					fail(f'{at}: unknown field {sorted(extra)}')
				if s.get('use') and not any(s is o for o in r['outputs']):
					fail(f'{at}: "use" on a slot that is no output')
			key = json.dumps([[sorted(slot_ids(s)) + [s.get('nbt'), [x.get('nbt') for x in s.get('stacks', [])]] for s in part]
							  for part in (r['inputs'], [r['action']] if 'action' in r else [], r['outputs'])])
			if tab in STRICT and key in seen:
				fail(f'{at}: same slots as {seen[key]}')
			seen.setdefault(key, at)
			if tab not in STRICT:
				continue
			if r.get('linked') and len(slot_ids(r['inputs'][0])) != len(slot_ids(r['outputs'][0])):
				fail(f'{at}: linked slots of different length')
			if (count := lines(r.get('notes', []))) > LINES:
				fail(f'{at}: notes take {count} lines: {r["notes"]}')
			needs = set(r.get('requires', []))
			for s in slots:
				ids = slot_ids(s)
				if not ids:
					fail(f'{at}: empty slot {s}')
				for kind, i in ids:
					if kind.endswith('_tag'):
						if not tags[kind[:-4]].get(i):
							fail(f'{at}: {kind} {i} missing or empty')
					elif i not in known[kind]:
						fail(f'{at}: {kind} {i} not in the dump')
					elif kind in ('item', 'block') and i in gone:
						fail(f'{at}: {i} is a removed item')
				# a slot whose items are all missing drops out; the row must go with it unless it was the only slot
				# (bookshelf: the library Botany Pots needs)
				mods = {i.split(':')[0] for kind, i in ids}
				alone = [s] in (r['inputs'], r['outputs'])
				if not alone and not mods & (needs | {'minecraft', 'forge', 'bookshelf'}):
					fail(f'{at}: none of {sorted(mods)} in requires')
	ctx = Context()
	made = {}
	for mod in (tab_machines, tab_soil_yield):
		for tab, rows in mod.build(ctx).items():
			made.setdefault(tab, []).extend(rows)
	for tab, rows in made.items():
		f = OUT / tab / 'generated.json'
		if not f.exists() or json.loads(f.read_text(encoding='utf-8'))['rows'] != rows:
			fail(f'{tab}/generated.json is stale: python3 tools/gen_jei_world.py')
	for w in ctx.warnings:
		fail(w)
	for f in ROOT.glob('kubejs/assets/*/kubejs/**/*.js'):
		text = f.read_text(encoding='utf-8')
		for title in INFO_MOVED:
			if f"Text.of('{title}')" in text:
				fail(f'{f.relative_to(ROOT)}: "{title}" is a tab row now')
	types = json.loads((EXPORTED / 'recipes/recipe_types.json').read_text(encoding='utf-8'))
	cats = {line.strip() for line in (ROOT / 'config/jei/recipe-category-sort-order.ini').read_text().splitlines()}
	cats |= {f'creativecompat:world/{t}' for t in tabs}
	with open(TOOLS / 'jei_world/recipe_type_pages.csv', encoding='utf-8', newline='') as f:
		pages = {r['type']: r for r in csv.DictReader(f)}
	for t in types:
		if t not in cats and t not in pages:
			fail(f'recipe type {t} has no JEI category: add a page, or a line in tools/jei_world/recipe_type_pages.csv')
	for t, r in pages.items():
		if t not in types:
			fail(f'recipe_type_pages.csv: {t} is not in the dump')
		if r['page'] and r['page'] not in cats:
			fail(f'recipe_type_pages.csv: {t}: no category {r["page"]}')
		if not r['page'] and not r['note']:
			fail(f'recipe_type_pages.csv: {t}: no page and no reason')
	print(f'{len(fails)} FAILED' if fails else f'OK: {total} rows in {len(tabs)} tabs, {len(types)} recipe types')
	return 1 if fails else 0


if __name__ == '__main__':
	sys.exit(main())
