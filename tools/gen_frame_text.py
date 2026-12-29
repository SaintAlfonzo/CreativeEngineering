#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Names and tooltip lines of Creative Frames, from the two CSV lists of plan_creative_frames.md:

  feature_writeup/creative_frames_blocks.csv          columns name and tooltip, one row per framed block
  feature_writeup/creative_frames_special_blocks.csv  column behavior, for the original blocks whose row says yes

A cell holds the lines of a tooltip, separated by "; ". Writes:

  development/creativeFrames/src/main/resources/assets/creativeframes/lang/en_us.json   names of the mod's own items, its messages
  kubejs/assets/creativeframes/kubejs/_frame_text.js   names of the other mods' blocks and all lines (names.js, tooltips.js)

  python3 tools/gen_frame_text.py           write both files
  python3 tools/gen_frame_text.py --check   check the texts, exit 1 on a fault or when a file is not what the CSVs give

The checks: every item JEI shows has a name of its own and at least one line, every message key in the mod's code has a
text, and no text (the hand-written ones and the loading tips included) names a tool or block that is gone.
"""
import argparse
import csv
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
BLOCKS = ROOT / 'feature_writeup/creative_frames_blocks.csv'
SPECIAL = ROOT / 'feature_writeup/creative_frames_special_blocks.csv'
TABLE = ROOT / 'development/creativeFrames/src/main/resources/creativeframes/blocks.json'
MOD = ROOT / 'development/creativeFrames/src/main'
LANG = MOD / 'resources/assets/creativeframes/lang/en_us.json'
TIPS = MOD / 'resources/assets/creativeframes/loading_tips/tips.json'
SCRIPTS = ROOT / 'kubejs/assets/creativeframes/kubejs'
JS = SCRIPTS / '_frame_text.js'
OWN = 'creativeframes'

# The mod's messages: Component.translatable keys in its code, and the name of its creative tab
MESSAGES = {
	'itemGroup.creativeframes': 'Creative Frames',
	'message.creativeframes.stack_refused': 'No second piece fits here: the block inside this one would be lost',
}
# Items whose name is an item key although they place a block
ITEM_KEYS = {'copycats:copycat_box', 'copycats:copycat_catwalk', 'creativeframes:horizontal_layer'}
# The headstock row stands for 7 items; the block has a key of its own
HEADSTOCK = 'railways:copycat_headstock'
HEADSTOCKS = {'': '', '_buffer': ' (Buffer)', '_knuckle_coupler': ' (Knuckle Coupler)', '_link_and_pin': " (Link 'n Pin)",
			  '_link_and_pin_linkless': " (Linkless Link 'n Pin)", '_screwlink_coupler': ' (Screwlink Coupler)',
			  '_split_knuckle_coupler': ' (Split Knuckle Coupler)'}
# Names of things that are gone or renamed. "Copycat" alone is one: every shape is a framed block now
GONE = re.compile(r'copycat|framed (hammer|wrench|screwdriver|cube|gate|iron gate|half pillar|pillar|floor board|wall board|'
				  r'slab edge|double slab|double panel|horizontal panel)\b|walk-through|position only|\bcamo\b', re.I)


def rows(path):
	with open(path, encoding='utf-8', newline='') as f:
		return list(csv.DictReader(f))


def lines(cell):
	return [part[0].upper() + part[1:] for part in (p.strip() for p in cell.split('; ')) if part]


def key(id_, item):
	return ('item.' if item else 'block.') + id_.replace(':', '.').replace('/', '.')


def texts(blocks_csv, special_csv):
	"""([[lang key, name]], [[ids, lines]] framed, [[ids, lines]] originals, faults)"""
	table = json.loads(TABLE.read_text(encoding='utf-8'))['rows']
	cells = rows(blocks_csv)
	names, framed, originals, faults = [], [], [], []
	if len(cells) != len(table):
		sys.exit('FAIL blocks.json and creative_frames_blocks.csv differ: python3 tools/gen_frame_table.py')
	for r, cell in zip(table, cells):
		if not r.get('order'):
			continue
		id_, name = r['id'], cell['name']
		if id_ == HEADSTOCK:
			base = name.split(' (')[0]
			names += [[key(id_, False), base], [key(id_ + '_bars', False), base + ' Bars']]
			ids = [id_ + style for style in HEADSTOCKS]
			names += [[key(id_ + style, True), base + end] for style, end in HEADSTOCKS.items()]
		else:
			ids = [id_]
			names.append([key(id_, 'block' not in r or id_ in ITEM_KEYS), name])
			names += [[key(i, False), name] for i in r.get('also', []) + r.get('siblings', [])]
		out = lines(cell['tooltip'])
		if not out:
			faults.append(f'{name}: no tooltip')
		framed.append([ids, out])
	for r in rows(special_csv):
		if r['original_gets_tooltip'] == 'yes':
			out = lines(r['behavior'])
			if not out:
				faults.append(f'{r["name"]}: no behavior')
			originals.append([r['ids'].split(), out])
	seen = {}
	for k, name in names:
		if not name:
			faults.append(f'{k}: no name')
		if seen.setdefault(k, name) != name:
			faults.append(f'{k}: two names')
	shown = [n['name'] for n in table if n.get('order')]
	faults += [f'two items are called {n}' for n in sorted({n for n in shown if shown.count(n) > 1})]
	where = {}
	for ids, _ in framed + originals:
		for i in ids:
			if i in where:
				faults.append(f'{i} has two tooltips')
			where[i] = True
	return names, framed, originals, faults


def lang_text(names):
	own = {k: n for k, n in names if k.split('.')[1] == OWN}
	return json.dumps(dict(sorted({**own, **MESSAGES}.items())), ensure_ascii=False, indent=2) + '\n'


def js_text(names, framed, originals):
	def table(entries):
		return '[\n' + ''.join('\t\t' + json.dumps(e, ensure_ascii=False) + ',\n' for e in entries) + '\t]'
	other = [[k.split('.')[1], k, n] for k, n in names if k.split('.')[1] != OWN]
	return ('// requires: creativeframes\n// priority: 100\n'
			'// GENERATED by tools/gen_frame_text.py from feature_writeup/creative_frames_blocks.csv and creative_frames_special_blocks.csv: do not edit.\n'
			'// SPDX-License-Identifier: GPL-3.0-only\n'
			'global.frameText = {\n'
			'\t// [namespace, lang key, name], for names.js\n'
			f'\tnames: {table(other)},\n'
			'\t// [item ids, tooltip lines], for tooltips.js: the framed blocks, then the blocks their behavior comes from\n'
			'\t// G5 begin: tooltips.js hands every row to global.tooltips, which skips the items of absent mods\n'
			f'\tframed: {table(framed)},\n'
			f'\toriginals: {table(originals)},\n'
			'\t// G5 end\n'
			'}\n')


def text_faults(names, framed, originals):
	"""Faults in what a player reads, generated or written by hand."""
	out = []

	def look(where, text):
		if hit := GONE.search(text):
			out.append(f'{where}: names "{hit.group(0)}", which is gone: {text}')
		if not text.isascii():
			out.append(f'{where}: special characters: {text}')
	for k, name in names:
		look(k, name)
	for ids, ls in framed + originals:
		for line in ls:
			look(ids[0], line)
	for k, text in MESSAGES.items():
		look(k, text)
	for tip in json.loads(TIPS.read_text(encoding='utf-8'))['tips']:
		look(tip['id'], tip['text'])
	for file in ('names.js', 'tooltips.js'):
		code = re.sub(r'(?m)^\s*//.*$|\s// .*$', '', (SCRIPTS / file).read_text(encoding='utf-8'))
		for text in re.findall(r"'((?:[^'\\\n]|\\.)*)'", code):
			if ' ' in text:
				look(file, text.replace("\\'", "'"))
	used = set()
	for file in (MOD / 'java').rglob('*.java'):
		code = file.read_text(encoding='utf-8')
		used |= set(re.findall(r'"((?:message|tooltip|msg|desc)\.creativeframes\.[a-z0-9_.]+)"', code))
		if 'new CreativeModeTab(CreativeFrames.ID)' in code:
			used.add('itemGroup.creativeframes')
	out += [f'{k}: used in the code, without a text' for k in sorted(used - set(MESSAGES))]
	out += [f'{k}: has a text, but nothing uses it' for k in sorted(set(MESSAGES) - used)]
	return out


def main():
	ap = argparse.ArgumentParser(description=__doc__.split('\n')[0])
	ap.add_argument('--check', action='store_true')
	ap.add_argument('--blocks', type=Path, default=BLOCKS, help='another copy of the block list')
	ap.add_argument('--special', type=Path, default=SPECIAL, help='another copy of the special list')
	args = ap.parse_args()
	names, framed, originals, faults = texts(args.blocks, args.special)
	want = {LANG: lang_text(names), JS: js_text(names, framed, originals)}
	if not args.check:
		for path, text in want.items():
			path.parent.mkdir(parents=True, exist_ok=True)
			path.write_text(text, encoding='utf-8')
			print(f'wrote {path.relative_to(ROOT)}')
	faults += text_faults(names, framed, originals)
	if args.check:
		faults += [f'{p.relative_to(ROOT)} is out of date: python3 tools/gen_frame_text.py' for p, t in want.items()
				   if not p.is_file() or p.read_text(encoding='utf-8') != t]
	for fault in faults:
		print('FAIL', fault)
	print(f'{len(names)} names, {len(framed)} framed rows, {len(originals)} rows of original blocks')
	if faults:
		sys.exit(1)
	print('OK')


if __name__ == '__main__':
	main()
