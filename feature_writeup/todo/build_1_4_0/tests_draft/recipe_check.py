#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Compares the recipes a scratch server loaded with expected_recipes.csv (1.4.0 build steps 1 to 2c).

    recipe_check.py SET [SET ...] [--dump FILE]      run from OUT/srv after /dumpfood

SET is a value of the CSV's `set` column. `present`: the recipe exists, its first sure output has the id and count, every
`needs` entry is named in its inputs and no `gone` entry is. `absent`: no such id. `no_output`, `no_input`: no recipe
makes or takes the item. Assemblies have no inputs in the dump, so only id and output are read (first steps: the rdetail
rows). Prints one line per problem and exits 1 on any. Reads only.
"""
import csv, json, os, re, sys

HERE = os.path.dirname(os.path.abspath(__file__))


def names(recipe):
	text = json.dumps([recipe.get('in'), recipe.get('fin'), recipe.get('grid')]).replace('\\', '')
	return {'#' + t for t in re.findall(r'"tag": ?"([^"]+)"', text)} | set(re.findall(r'"(?:item|fluid|id)": ?"([^"]+)"', text))


def main(argv):
	dump = 'kubejs/exported/food/recipes.json'
	if '--dump' in argv:
		at = argv.index('--dump')
		dump = argv[at + 1]
		del argv[at:at + 2]
	table = list(csv.DictReader(open(os.path.join(HERE, 'expected_recipes.csv'), encoding='utf-8')))
	known = {r['set'] for r in table}
	if not argv or set(argv) - known:
		sys.exit(__doc__ + '\nsets: ' + ' '.join(sorted(known)))
	data = json.load(open(dump, encoding='utf-8'))
	recipes = {r['id']: r for r in data['recipes']}
	print('recipes in the dump: %d, unreadable: %s' % (len(recipes), data.get('unreadable')))
	bad = 0
	for name in argv:
		rows = [r for r in table if r['set'] == name]
		problems = []
		for row in rows:
			rid, expect, got = row['id'], row['expect'], recipes.get(row['id'])
			if expect.startswith('absent'):
				if got: problems.append('%s is still there (%s)' % (rid, row['script']))
			elif expect in ('no_output', 'no_input'):
				item = rid.split('=', 1)[1]
				hits = [i for i, r in recipes.items()
						if (item in names(r) if expect == 'no_input' else any(o['id'] == item for o in r.get('out') or []))]
				if hits: problems.append('%s: %s' % (rid, ', '.join(hits[:5])))
			elif not got:
				problems.append('%s is missing (%s)' % (rid, row['script']))
			else:
				if row['result'] and not any(o['id'] == row['result'] and str(o.get('n', 1)) == row['count'] for o in got['out']):
					problems.append('%s gives %s, expected %s*%s' % (rid, got['out'], row['result'], row['count']))
				if got['type'] == 'create:sequenced_assembly': continue
				have = names(got)
				lost = [n for n in row['needs'].split() if n not in have]
				left = [n for n in row['gone'].split() if n in have]
				if lost: problems.append('%s lacks %s' % (rid, ' '.join(lost)))
				if left: problems.append('%s still takes %s' % (rid, ' '.join(left)))
		print('%s %s: %d rows, %d problem(s)' % ('BAD' if problems else 'ok', name, len(rows), len(problems)))
		for p in problems: print('  ' + p)
		bad += len(problems)
	sys.exit(1 if bad else 0)


main(sys.argv[1:])
