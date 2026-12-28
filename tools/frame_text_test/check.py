#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Compares what the scripts of Creative Frames set (JSON on stdin) with the mods' own lang files and the block table."""
import json
import re
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
JARS = {'copycats': 'copycats-*.jar', 'framedblocks': 'FramedBlocks-*.jar', 'create': 'create-1.19.2-*.jar', 'dramaticdoors': 'DramaticDoors-*.jar',
		'railways': 'Steam_Rails-*.jar'}
# The jars have no text for these: the block of a wall torch
NEW = re.compile(r'^block\.framedblocks\.framed_(soul_|redstone_)?wall_torch$')
faults, checks = [], 0


def check(ok, text):
	global checks
	checks += 1
	if not ok:
		faults.append(text)


out = json.loads(sys.stdin.read())
check(not out['errors'], f'the scripts report {out["errors"]}')
lang = {}
for ns, pattern in JARS.items():
	jar = sorted((ROOT / 'mods').glob(pattern))[0]
	with zipfile.ZipFile(jar) as z:
		lang[ns] = json.loads(z.read(f'assets/{ns}/lang/en_us.json'))
own = json.loads((ROOT / 'development/creativeFrames/src/main/resources/assets/creativeframes/lang/en_us.json').read_text(encoding='utf-8'))
names, seen = {}, set()
for ns, key, name in out['names']:
	check((ns, key) not in seen, f'{key} is set twice')
	seen.add((ns, key))
	names[key] = name
	there = lang.get(ns, {}).get(key)
	check(there is not None or NEW.match(key), f'{key}: no such key in {ns}')
	check(there is None or there.count('%') == name.count('%'), f'{key}: other placeholders than "{there}"')
names.update(own)
# What the jars still say about the tools that are gone
gone = re.compile(r'framed (hammer|wrench|screwdriver)|(?<!item)copycat', re.I)
for ns in ('copycats', 'framedblocks'):
	for key, text in lang[ns].items():
		if key.startswith(('tooltip.', 'msg.', 'desc.', 'keyinfo.')) and gone.search(text):
			check(key in names, f'{key} still says "{text}"')

table = json.loads((ROOT / 'development/creativeFrames/src/main/resources/creativeframes/blocks.json').read_text(encoding='utf-8'))
tips = {}
for ids, lines in out['tooltips']:
	for i in ids:
		check(i is not None, f'a row without an item: {lines}')
		check(i not in tips, f'{i} has two rows')
		check(lines and all(line.strip() for line in lines), f'{i}: empty line')
		tips[i] = lines
hidden = set()
for row in table['rows']:
	hidden |= set(row.get('replaces', []))
	i = row['id']
	if not row.get('order'):
		hidden.add(i)
		continue
	key = i.replace(':', '.')
	name = names.get('block.' + key) or names.get('item.' + key)
	check(name and row['name'].startswith(name), f'{i}: named {name}, the table says {row["name"]}')
	check(i in tips, f'{i}: no tooltip')
check(not hidden & set(tips), f'tooltips on hidden items: {sorted(hidden & set(tips))}')
exported = {i['id'] if isinstance(i, dict) else i for f in (ROOT / 'kubejs/exported/items_by_mod').glob('*.json')
			for i in (lambda d: d if isinstance(d, list) else d.get('items', []))(json.loads(f.read_text(encoding='utf-8')))}
new = {r['id'] for r in table['rows'] if r['id'].startswith('creativeframes:')}
for i in tips:
	check(i in exported or i in new, f'{i} is not an item of the pack')

for fault in faults:
	print('FAIL', fault)
print(f'{len(faults)} FAILED' if faults else f'ALL {checks} OK')
sys.exit(bool(faults))
