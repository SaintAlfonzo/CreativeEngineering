#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Every recipe of Creative Frames against its block list (plan_creative_frames.md step 4a, decor-and-framed-blocks #16).

Runs the real script kubejs/data/creativeframes/kubejs/recipes/frame_recipes.js with the real neoCraftHelper.js and
item_dict.js in the pack's Rhino (stubs in tools/frame_recipes_test/), adds FramedBlocks' own recipes that stay (read from its jar) and,
when the dump exists, every other recipe of the pack, and checks:
  list      each shown row of creative_frames_blocks.csv has the crafting and saw recipe its columns say, and no other
  hidden    no recipe gives or takes a block that left JEI or was dropped
  material  no recipe gives more framed material than went in. The value of an item is its saw recipe's material divided by the
            result count: sawing keeps it, so if no craft raises it, no chain of crafts and saws can
  saw       one recipe per item, at most 3 additives, never a result above one stack
  clash     no two recipes take the same grid
  switch    with the saw mixin off, no recipe has a result FramedBlocks alone refuses

    python3 tools/frame_recipes_check.py [-v] [--csv FILE]
"""
import argparse
import csv
import glob
import json
import os
import re
import subprocess
import sys
import tempfile
import zipfile
from fractions import Fraction
from math import gcd
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
os.chdir(ROOT)
COMMON = 'development/creativeCommon/src/main/resources/kubejs_startup/creativecommon'
SCRIPT = 'kubejs/data/creativeframes/kubejs/recipes/frame_recipes.js'
TABLE = 'development/creativeFrames/src/main/resources/creativeframes/blocks.json'
BLOCK = 6144
STACK = 64
FRAMED_BLOCK = 'copycats:copycat_block'
# blocks of FramedBlocks' kind (IFramedBlock) that the saw takes without the mixin; the layer item places a copycat block
ALONE = re.compile(r'^(framedblocks:|creativeframes:(?!horizontal_layer$))')
fails = []


def fail(group, text):
	fails.append(f'{group}: {text}')


def run_script(items, tags, any_result):
	"""The recipes, removals and errors of the real script."""
	rhino = sorted(glob.glob('mods/rhino-forge-*.jar'))[0]
	gson = os.path.expanduser('~/.local/share/atlauncher/libraries/com/google/code/gson/gson/2.8.9/gson-2.8.9.jar')
	cp = f'{rhino}:{gson}'
	with tempfile.TemporaryDirectory() as tmp:
		data = Path(tmp) / 'data.js'
		data.write_text('var __ITEMS = %s, __TAGS = %s, __ANY_RESULT = %s;' % (
			json.dumps(dict.fromkeys(sorted(items), 1)), json.dumps(dict.fromkeys(sorted(tags), 1)), 'true' if any_result else 'false'), encoding='utf-8')
		subprocess.run(['javac', '-proc:none', '-cp', cp, '-d', tmp, 'tools/nch_test/NchRun.java'], check=True)
		files = ['tools/nch_test/prelude.js', str(data), 'tools/frame_recipes_test/stubs.js', f'{COMMON}/func/has.js', f'{COMMON}/_lib/item_dict.js',
				 f'{COMMON}/_lib/fluid_dict.js', f'{COMMON}/func/neoCraftHelper.js', SCRIPT, 'tools/frame_recipes_test/result.js']
		out = subprocess.run(['java', '-Xmx512m', '-cp', f'{tmp}:{cp}', 'NchRun', str(ROOT), *files], capture_output=True, text=True)
	if out.returncode:
		sys.exit('the script did not run:\n' + out.stderr[-2000:])
	return json.loads(out.stdout.strip().splitlines()[-1])


def options(v):
	"""One ingredient -> tuple of ids and '#tags' it takes."""
	if isinstance(v, str):
		return (v,)
	if isinstance(v, list):
		return tuple(o for x in v for o in options(x))
	return ('#' + v['tag'],) if 'tag' in v else (v['item'],) if 'item' in v else ()


def recipe(rid, kind, out, count, grid=None, slots=None, material=None, adds=(), disabled=False):
	return dict(id=rid, kind=kind, out=out, count=count, grid=grid, slots=slots or [], material=material, adds=list(adds), disabled=disabled)


def grid_of(pattern, keys):
	width = max(map(len, pattern))
	return [[options(keys[c]) if c != ' ' else None for c in line.ljust(width)] for line in pattern]


def from_json(rid, j):
	"""A recipe JSON file of a jar, or None for a type this check does not know."""
	kind = j['type'].split(':')[1]
	if kind == 'frame':
		adds = [(options(a['ingredient']), a['count']) for a in j.get('additives', [])]
		return recipe(rid, 'saw', j['result']['item'], int(j['result'].get('count', 1)), material=j['material'], adds=adds, disabled=j.get('disabled', False))
	if kind == 'crafting_shaped':
		grid = grid_of(j['pattern'], j['key'])
		return recipe(rid, 'shaped', j['result']['item'], j['result'].get('count', 1), grid, [c for line in grid for c in line if c])
	if kind == 'crafting_shapeless':
		return recipe(rid, 'shapeless', j['result']['item'], j['result'].get('count', 1), None, [options(x) for x in j['ingredients']])
	return None


def from_script(r):
	if r['type'] == 'framedblocks:frame':
		got = from_json(r['id'], r['json'])
		if got['material'] != int(got['material']):
			fail('saw', f"{r['id']}: material {got['material']} is not whole")
		got['material'] = int(got['material'])
		return got
	out, count = r['out']['item'], int(r['out']['count'])
	if r['type'] == 'shaped':
		grid = grid_of(r['pattern'], r['keys'])
		return recipe(r['id'], 'shaped', out, count, grid, [c for line in grid for c in line if c])
	return recipe(r['id'], r['type'], out, count, None, [options(x) for x in r['input']])


def removed(rid, kind, filters):
	for f in filters:
		for one in f if isinstance(f, list) else [f]:
			if all((k == 'id' and v == rid) or (k == 'mod' and v == rid.split(':')[0]) or (k == 'type' and v == kind) for k, v in one.items()):
				return True
	return False


def jar_recipes(pattern, folder):
	path = sorted(glob.glob(pattern))
	if not path:
		sys.exit(f'no {pattern}')
	with zipfile.ZipFile(path[0]) as z:
		for n in z.namelist():
			if n.startswith(folder) and n.endswith('.json'):
				yield f"{folder.split('/')[1]}:{n[len(folder):-5]}", json.loads(z.read(n))


def shape_of(lines):
	"""The filled and empty slots of a pattern, without which ingredient is where."""
	width = max(map(len, lines))
	return tuple(line.ljust(width, '.') for line in lines)


def check_list(row, entry, recipes):
	name, item = entry['name'], row['id']
	mine = [r for r in recipes if r['out'] == item and not r['disabled']]
	crafts, saws = [r for r in mine if r['kind'] != 'saw'], [r for r in mine if r['kind'] == 'saw']
	said = entry['crafting'].strip()
	if said in ('', 'none'):
		if crafts:
			fail('list', f"{name}: the list has no crafting recipe, the script has {[r['id'] for r in crafts]}")
	elif 'headstock' not in item:
		if not crafts:
			fail('list', f'{name}: no crafting recipe, the list says "{said}"')
		shapes = {(shape_of([''.join('x' if c else '.' for c in line) for line in r['grid']]), r['count']) for r in crafts if r['grid']}
		for shape, count in re.findall(r'\(([A-Z/ ]+)\)[^>]*?-> (\d+)', said):
			want = (shape_of([re.sub('[A-Z]', 'x', line).replace(' ', '.') for line in shape.split('/')]), int(count))
			if want not in shapes:
				fail('list', f'{name}: no recipe in the shape ({shape}) -> {count}; found {[(r["id"], r["count"]) for r in crafts]}')
		if 'patterns as today' not in said:
			want = sorted({int(n) for n in re.findall(r'-> (\d+)', said)} or {1})
			if sorted({r['count'] for r in crafts}) != want:
				fail('list', f"{name}: result counts {sorted({r['count'] for r in crafts})}, the list says {want}")

	said = entry['framing_saw'].strip()
	if said == 'none':
		if saws:
			fail('list', f'{name}: the list has no saw recipe')
		return
	if len(saws) != 1:
		fail('list', f'{name}: {len(saws)} saw recipes, expected 1')
		return
	saw = saws[0]
	m = re.match(r'(\d+) Framed Blocks? -> (\d+)(?: \(each craft of (\d+) also takes (.+)\))?$', said)
	if not m:
		if said != 'base material' or saw['material'] != BLOCK:
			fail('list', f'{name}: cannot read the saw column "{said}"')
		return
	if Fraction(saw['material'], saw['count']) != Fraction(int(m[1]) * BLOCK, int(m[2])):
		fail('list', f"{name}: the saw takes {saw['material']} for {saw['count']}, the list says {said}")
	need = re.sub(r'\([^)]*\)', '', m[4] or '')
	want = sum(1 for part in need.split(', ') if re.match(r'\d', part))
	if len(saw['adds']) != want:
		fail('list', f"{name}: {len(saw['adds'])} additives, the list says {m[4] or 'none'}")
	elif want:
		if int(m[3]) != saw['count']:
			fail('list', f"{name}: additives per {saw['count']}, the list says per {m[3]}")
		if sorted(n for _, n in saw['adds']) != sorted(int(n) for n in re.findall(r'(?:^|, )(\d+) ', need)):
			fail('list', f"{name}: additive counts {[n for _, n in saw['adds']]}, the list says {m[4]}")


def overlap(a, b, tag_items):
	def items(o):
		return {i for x in o for i in (tag_items.get(x[1:], [x]) if x[0] == '#' else [x])}
	return bool(items(a) & items(b))


def same_grid(a, b, tag_items):
	if a['grid'] and b['grid']:
		if (len(a['grid']), len(a['grid'][0])) != (len(b['grid']), len(b['grid'][0])):
			return False
		for other in (b['grid'], [line[::-1] for line in b['grid']]):
			if all((x is None) == (y is None) and (x is None or overlap(x, y, tag_items)) for p, q in zip(a['grid'], other) for x, y in zip(p, q)):
				return True
		return False
	if len(a['slots']) != len(b['slots']):
		return False
	taken = {}

	def place(n, seen):
		for k, slot in enumerate(b['slots']):
			if k not in seen and overlap(a['slots'][n], slot, tag_items):
				seen.add(k)
				if k not in taken or place(taken[k], seen):
					taken[k] = n
					return True
		return False
	return all(place(n, set()) for n in range(len(a['slots'])))


def main():
	ap = argparse.ArgumentParser()
	ap.add_argument('-v', action='store_true')
	ap.add_argument('--csv', default='feature_writeup/creative_frames_blocks.csv')
	args = ap.parse_args()
	rows = json.loads(Path(TABLE).read_text(encoding='utf-8'))['rows']
	entries = list(csv.DictReader(open(args.csv, encoding='utf-8')))
	if [r['name'] for r in rows] != [x['name'] for x in entries]:
		sys.exit('blocks.json does not match the list: python3 tools/gen_frame_table.py')
	hidden = {old for r in rows for old in r.get('replaces', [])} | {r['id'] for r in rows if not r.get('order')}

	# what exists: the item dump (untracked) and the rows; without the dump every id counts as there
	exported = glob.glob('kubejs/exported/items_by_mod/*.json')
	known = {i for f in exported for i in re.findall(r'"([a-z0-9_.-]+:[a-z0-9_./-]+)"', Path(f).read_text(encoding='utf-8'))} | {r['id'] for r in rows}
	dict_ids = set(re.findall(r"""['"](#?[a-z0-9_.-]+:[a-z0-9_./-]+)['"]""", Path(f'{COMMON}/_lib/item_dict.js').read_text(encoding='utf-8')))
	tag_file = Path('kubejs/exported/tags/item_tags.json')
	tag_items = json.loads(tag_file.read_text(encoding='utf-8')) if tag_file.exists() else {}
	tag_items = tag_items.get('tags', tag_items)
	items = known if exported else {i for i in dict_ids if i[0] != '#'}
	tags = {t for t, v in tag_items.items() if v} or {i[1:] for i in dict_ids if i[0] == '#'}

	full = run_script(items, tags, True)
	for text in full['errors']:
		fail('script', text)
	if full['absent']:
		fail('script', f"calls skipped for absent mods: {full['absent']}")
	script = [from_script(r) for r in full['recipes']]
	ids = [r['id'] for r in script]
	for rid in sorted({i for i in ids if ids.count(i) > 1}):
		fail('script', f'two recipes with the id {rid}')

	kept = []
	for rid, j in [*jar_recipes('mods/FramedBlocks-*.jar', 'data/framedblocks/recipes/'), *jar_recipes('mods/copycats-*.jar', 'data/copycats/recipes/')]:
		if not removed(rid, j['type'], full['removed']):
			got = from_json(rid, j)
			if got:
				kept.append(got)
			else:
				fail('list', f"{rid}: unknown recipe type {j['type']}")
	recipes = script + kept

	dump = Path('kubejs/exported/food/recipes.json')
	others = []
	if dump.exists():
		for r in json.loads(dump.read_text(encoding='utf-8'))['recipes']:
			if r['id'].split(':')[0] in ('framedblocks', 'copycats', 'creativeframes') or removed(r['id'], r['type'], full['removed']):
				continue
			parse = lambda s: options(json.loads(s)) if s else None
			grid = None
			try:
				slots = [o for o in map(parse, r.get('in', [])) if o]
				if r.get('grid') and r['type'] == 'minecraft:crafting_shaped':
					cells = [parse(c) for c in r['grid']]
					grid = [cells[y * r['w']:(y + 1) * r['w']] for y in range(r['h'])]
			except (ValueError, KeyError, TypeError):
				continue
			for out in r.get('out', []):
				others.append(recipe(r['id'], r['type'], out['id'], out['n'], grid, slots))

	for row, entry in zip(rows, entries):
		if row.get('order'):
			check_list(row, entry, recipes)

	# recipes of other scripts read live from their source: the dump holds what they were at the last /dumpall
	stale = {'creativeengineering:lasercutting/framed_bar_laser_cutting'}
	for r in recipes + [o for o in others if o['id'] not in stale]:
		if r['disabled']:
			continue
		if r['out'] in hidden:
			fail('hidden', f"{r['id']} gives {r['out']}")
		for slot in r['slots'] + [a for a, _ in r['adds']]:
			if len(slot) == 1 and slot[0] in hidden:
				fail('hidden', f"{r['id']} takes {slot[0]}")
	keys = {k: v for k, v in re.findall(r"^i\.(\w+)\s*=\s*'([^']+)'", Path(f'{COMMON}/_lib/item_dict.js').read_text(encoding='utf-8'), re.M) if v in hidden}
	word = re.compile(r'\bi\.(%s)\b' % '|'.join(sorted(keys)))
	for path in glob.glob('kubejs/data/*/kubejs/**/*.js', recursive=True) + glob.glob('kubejs/server_scripts/**/*.js', recursive=True):
		if '/tags/' in path or path == SCRIPT:
			continue
		for key in sorted(set(word.findall(Path(path).read_text(encoding='utf-8')))):
			fail('hidden', f'{path} names i.{key} ({keys[key]})')

	value, seen = {}, {}
	for r in recipes:
		if r['kind'] != 'saw':
			continue
		if r['out'] in seen:
			fail('saw', f"{r['id']} and {seen[r['out']]} both make {r['out']}: the later one sets its value")
		seen[r['out']] = r['id']
		value[r['out']] = Fraction(r['material'], r['count'])
		if value[r['out']].denominator != 1:
			fail('saw', f"{r['out']}: {r['material']} / {r['count']} is not whole")
		if len(r['adds']) > 3:
			fail('saw', f"{r['id']}: more than 3 additives")
	if value.get(FRAMED_BLOCK) != BLOCK:
		fail('saw', 'the Framed Block has no saw recipe of 6144')
	for r in recipes:
		if r['kind'] != 'saw' or r['disabled']:
			continue
		for source, v in value.items():
			crafts = (int(v) * r['material'] // gcd(int(v), r['material'])) // r['material']
			if crafts * r['count'] > STACK and all(crafts * n <= STACK for _, n in r['adds']):
				fail('saw', f"{source} -> {r['out']}: {crafts * r['count']} in one go")

	def least(slot):
		"""The smallest value an ingredient can have."""
		return min((min((value.get(i, 0) for i in tag_items.get(o[1:], ['?'])), default=0) if o[0] == '#' else value.get(o, 0)) for o in slot)
	proved = 0
	for r in recipes + others:
		if r['kind'] == 'saw' or r['out'] not in value:
			continue
		proved += 1
		put = sum(least(s) for s in r['slots'])
		if r['out'] == FRAMED_BLOCK and not put:
			continue
		if value[r['out']] * r['count'] > put:
			fail('material', f"{r['id']}: {r['count']} x {r['out']} are worth {float(value[r['out']] * r['count'] / BLOCK)} Framed Blocks, the grid {float(put / BLOCK)}")
	for r in rows:
		for old in r.get('replaces', []):
			if old in value and value.get(r['id'], 0) > value[old]:
				fail('material', f"{old} converts to {r['id']}, which is worth more")

	crafts = [r for r in script if r['kind'] in ('shaped', 'shapeless')]
	table = [o for o in others if o['kind'] in ('minecraft:crafting_shaped', 'minecraft:crafting_shapeless')]
	for n, a in enumerate(crafts):
		for b in crafts[n + 1:] + table:
			if a['out'] != b['out'] and len(a['slots']) == len(b['slots']) and same_grid(a, b, tag_items):
				fail('clash', f"{a['id']} and {b['id']} take the same grid")

	alone = run_script(items, tags, False)
	for text in alone['errors']:
		fail('switch', text)
	for r in map(from_script, alone['recipes']):
		if r['kind'] == 'saw' and not ALONE.match(r['out']):
			fail('switch', f"{r['id']} gives {r['out']} with the saw mixin off")

	for text in fails if args.v else fails[:40]:
		print('FAIL', text)
	shown = sum(1 for r in rows if r.get('order'))
	print(f"frame_recipes_check: {shown} shown rows, {len(script)} recipes of the script, {len(kept)} kept of FramedBlocks, {len(others)} others from "
		  f"the dump{'' if others else ' (no dump)'}, {proved} crafts without gain, {len(fails)} failed")
	return 1 if fails else 0


if __name__ == '__main__':
	sys.exit(main())
