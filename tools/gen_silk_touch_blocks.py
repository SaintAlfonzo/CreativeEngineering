#!/usr/bin/env python3
"""List the blocks that only drop themselves with Silk Touch, for the WTHIT Silk Touch icon.

Reads the loot dump (kubejs/exported/loot_tables/<namespace>.json, written by /dumploot) and writes
kubejs/generation_scripts/wthit/silk_touch_blocks.json. kubejs/data/creativecommon/kubejs/tags/wthittags.js reads it into the
block tag creativecommon:wthit/needs_silk_touch, which patcherMod compat/WthitSilkTouch shows on the client
(block tags are synced; loot tables are not).

A block is listed when its loot table "blocks/<id>" can give the block's own item and every path that gives it
needs Silk Touch: a minecraft:match_tool condition naming minecraft:silk_touch on the pool, the entry or a parent
entry, not under minecraft:inverted. A path that also works without Silk Touch (leaves: shears OR Silk Touch;
a minecraft:alternative with any non-Silk term) counts as a non-Silk path, so the block is not listed. A table
that never gives the block's own item (spawners) is not listed either.

Budding blocks whose table gives nothing at all go in the third list, "never" (WTHIT "Doesn't drop"). Only blocks named
budding_*: many other empty tables belong to blocks that drop from code (Fairy Lights, Create's clipboard, chopped logs).

The pack's own tables (kubejs/data/<ns>/loot_tables/blocks) are laid over the dump, so an override counts before the
next /dumploot.

Not seen: global loot modifiers (they change drops outside the table) and code-only drops.

  python3 tools/gen_silk_touch_blocks.py [--dry-run] [--list]

Apply: /reload (the tag), then the client sees it at once. feature_writeup/wthit_lines.md 2.11.
"""
import argparse
import glob
import json
import sys
from pathlib import Path

INSTANCE = Path(__file__).resolve().parent.parent
DUMP = INSTANCE / 'kubejs/exported/loot_tables'
OUT = INSTANCE / 'kubejs/generation_scripts/wthit/silk_touch_blocks.json'
OVERRIDES = INSTANCE / 'kubejs/data'
SILK = 'minecraft:silk_touch'


def is_silk(cond):
	"""True when this condition can only pass with Silk Touch on the tool."""
	kind = cond.get('condition')
	if kind == 'minecraft:match_tool':
		return SILK in json.dumps(cond.get('predicate', {}))
	if kind == 'minecraft:alternative':
		terms = cond.get('terms', [])
		return bool(terms) and all(is_silk(t) for t in terms)
	return False


def own_item_paths(entry, item, conds, out):
	"""Collects, per entry that gives `item`, whether its condition chain needs Silk Touch."""
	chain = conds + entry.get('conditions', [])
	kind = entry.get('type')
	if kind in ('minecraft:alternatives', 'minecraft:group', 'minecraft:sequence'):
		for child in entry.get('children', []):
			own_item_paths(child, item, chain, out)
	elif kind == 'minecraft:item' and entry.get('name') == item:
		out.append(any(is_silk(c) for c in chain))


def other_free_drop(entry, item, conds):
	"""True when an entry gives something other than `item` without needing Silk Touch."""
	chain = conds + entry.get('conditions', [])
	kind = entry.get('type')
	if kind in ('minecraft:alternatives', 'minecraft:group', 'minecraft:sequence'):
		return any(other_free_drop(c, item, chain) for c in entry.get('children', []))
	if kind in ('minecraft:item', 'minecraft:tag', 'minecraft:loot_table', 'minecraft:dynamic'):
		return entry.get('name') != item and not any(is_silk(c) for c in chain)
	return False


def classify(table, item):
	"""'required' (nothing drops without Silk Touch), 'differs' (something else drops) or None."""
	paths = []
	for pool in table.get('pools', []):
		for entry in pool.get('entries', []):
			own_item_paths(entry, item, pool.get('conditions', []), paths)
	if not (paths and all(paths)):
		return None
	for pool in table.get('pools', []):
		for entry in pool.get('entries', []):
			if other_free_drop(entry, item, pool.get('conditions', [])):
				return 'differs'
	return 'required'


def never_drops(table, block):
	"""True for a budding block whose table has no entry at all."""
	return block.split(':')[1].startswith('budding_') and not any(p.get('entries') for p in table.get('pools', []))


def scan():
	blocks = {'required': [], 'differs': [], 'never': []}
	for path in sorted(glob.glob(str(DUMP / '*.json'))):
		namespace = Path(path).stem
		with open(path) as f:
			tables = json.load(f)
		for own in (OVERRIDES / namespace / 'loot_tables/blocks').rglob('*.json'):
			key = own.relative_to(OVERRIDES / namespace / 'loot_tables').with_suffix('').as_posix()
			if key in tables:
				tables[key] = json.loads(own.read_text())
		for key, table in tables.items():
			if not key.startswith('blocks/') or table.get('type') != 'minecraft:block':
				continue
			block = namespace + ':' + key[len('blocks/'):]
			kind = 'never' if never_drops(table, block) else classify(table, block)
			if kind:
				blocks[kind].append(block)
	return {k: sorted(v) for k, v in blocks.items()}


def main():
	ap = argparse.ArgumentParser()
	ap.add_argument('--dry-run', action='store_true', help='print the count, write nothing')
	ap.add_argument('--list', action='store_true', help='print every block')
	args = ap.parse_args()
	if not DUMP.is_dir():
		sys.exit(f'no loot dump at {DUMP}: run /dumploot first')
	blocks = scan()
	if args.list:
		for k, v in blocks.items():
			print(k + ':\n' + '\n'.join(v))
	print(f"{len(blocks['required'])} blocks drop nothing without Silk Touch, "
		  f"{len(blocks['differs'])} drop something else (Silk Touch gives the block itself), "
		  f"{len(blocks['never'])} budding blocks never drop")
	if args.dry_run:
		return
	OUT.parent.mkdir(parents=True, exist_ok=True)
	doc = {
		'_readme': [
			'Generated by tools/gen_silk_touch_blocks.py from the loot dump (/dumploot). Do not edit:',
			'rerun /cdevgen run silk_touch_blocks. Read by kubejs/data/creativecommon/kubejs/tags/wthittags.js into',
			'creativecommon:wthit/needs_silk_touch, wthit/silk_touch_differs and wthit/doesnt_drop (WTHIT Silk Touch line, wthit_lines.md 2.11).',
		],
		'required': blocks['required'],
		'differs': blocks['differs'],
		'never': blocks['never'],
	}
	with open(OUT, 'w') as f:
		json.dump(doc, f, indent='\t')
		f.write('\n')
	print(f'wrote {OUT.relative_to(INSTANCE)}')


if __name__ == '__main__':
	main()
