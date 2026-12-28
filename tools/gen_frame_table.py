#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""The block table of Creative Frames: feature_writeup/creative_frames_blocks.csv -> creativeframes/blocks.json in the jar.

The CSV is the source (edited by hand); the mod, its JEI order and its hidden items read the JSON, so ids are written once.

  python3 tools/gen_frame_table.py           write the JSON
  python3 tools/gen_frame_table.py --check   exit 1 when the JSON is not what the CSV gives (check_all `frame_table`)
"""
import csv
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
CSV = ROOT / 'feature_writeup/creative_frames_blocks.csv'
OUT = ROOT / 'development/creativeFrames/src/main/resources/creativeframes/blocks.json'
ID = re.compile(r'[a-z0-9_]+:[a-z0-9_/]+')
KINDS = {'block', 'double', 'item', 'dropped'}
# survivor_id of an item that places the block of another row
NEW_ITEM = re.compile(r'^(\S+) \(new item (\S+)\)$')
# Block ids in `replaces` that belong to the row and have no item: the block of a wall torch or wall sign, a plate with
# water in it, the upright half slope, the glass pipe. They are never converted (step6b_premises.md L3).
SIBLINGS = {
	'framedblocks:framed_wall_torch', 'framedblocks:framed_soul_wall_torch', 'framedblocks:framed_redstone_wall_torch',
	'framedblocks:framed_wall_sign', 'framedblocks:framed_waterloggable_pressure_plate',
	'framedblocks:framed_waterloggable_stone_pressure_plate', 'framedblocks:framed_waterloggable_gold_pressure_plate',
	'framedblocks:framed_waterloggable_iron_pressure_plate', 'framedblocks:framed_waterloggable_obsidian_pressure_plate',
	'framedblocks:framed_vertical_half_slope', 'copycats:copycat_glass_fluid_pipe',
}


def table():
	rows, errors, seen, siblings, orders = [], [], {}, set(), []
	with open(CSV, encoding='utf-8', newline='') as f:
		for line, r in enumerate(csv.DictReader(f), 2):
			new_item = NEW_ITEM.match(r['survivor_id'])
			ids = [new_item.group(2)] if new_item else r['survivor_id'].split()
			replaces = r['replaces'].split()
			for i in ids + replaces + ([new_item.group(1)] if new_item else []):
				if not ID.fullmatch(i):
					errors.append(f'line {line}: not an id: {i}')
			for i in ids + replaces:
				if i in seen:
					errors.append(f'line {line}: {i} is also in line {seen[i]}')
				seen[i] = line
			if r['kind'] not in KINDS:
				errors.append(f'line {line}: kind {r["kind"]}')
			tool = r['kind'] == 'dropped' or r['family'] == 'tool and material' and ids[0] != 'framedblocks:framing_saw'
			row = {'id': ids[0]}
			if not tool:
				row['block'] = new_item.group(1) if new_item else ids[0]
			if ids[1:]:
				row['also'] = ids[1:]
			row.update(name=r['name'], kind=r['kind'], family=r['family'])
			if r['jei'].isdigit():
				row['order'] = int(r['jei'])
				orders.append(int(r['jei']))
			elif r['kind'] != 'dropped':
				errors.append(f'line {line}: no place in JEI')
			for key, part in (('replaces', [i for i in replaces if i not in SIBLINGS]),
							  ('siblings', [i for i in replaces if i in SIBLINGS])):
				if part:
					row[key] = part
			siblings.update(i for i in replaces if i in SIBLINGS)
			if r['shape'].startswith('framed while empty'):
				row['empty'] = 'framed'
			if re.search(r'outline: add: (row|line) ', r['new_code']):
				row['line'] = True
			rows.append(row)
	if orders != list(range(1, len(orders) + 1)):
		errors.append('the jei column is not 1, 2, 3, ... from top to bottom')
	if siblings != SIBLINGS:
		errors.append(f'siblings missing in the CSV: {sorted(SIBLINGS - siblings)}')
	if errors:
		sys.exit('FAIL creative_frames_blocks.csv\n' + '\n'.join(errors))
	body = ',\n'.join('\t\t' + json.dumps(r, ensure_ascii=False) for r in rows)
	return '{\n\t"generated_by": "tools/gen_frame_table.py from feature_writeup/creative_frames_blocks.csv",\n\t"rows": [\n' + body + '\n\t]\n}\n'


def main():
	text = table()
	if '--check' in sys.argv[1:]:
		if not OUT.is_file() or OUT.read_text(encoding='utf-8') != text:
			sys.exit(f'FAIL {OUT.relative_to(ROOT)} is out of date: python3 tools/gen_frame_table.py')
		print('OK')
		return
	OUT.parent.mkdir(parents=True, exist_ok=True)
	OUT.write_text(text, encoding='utf-8')
	print(f'wrote {OUT.relative_to(ROOT)}: {text.count(chr(10)) - 5} rows')


if __name__ == '__main__':
	main()
