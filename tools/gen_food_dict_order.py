#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""The Food Dictionary's CUSTOM sort from the pack's JEI food order (food-tuning #15, plan_1.4.0_leftovers.md L29).

Writes [foodDictionary] customOrder in config/solraspberrypie-client.toml and in its backup
configs_edited/root_config/solraspberrypie-client.toml; no other key is touched (the key is added when missing).

Order: JEI's food section first (kubejs/startup_scripts/jei/order.js, node food/...), then the edible items JEI lists in
other sections (raw crops, bubbles), both in JEI's order. Only edible items (/dumpfood's foods.json), no fluids, no
removed or merged items. Foods missing here still show in the dictionary, after these.

Rerun after a change of the JEI food order or of the foods (after a fresh /dumpfood):

    python3 tools/gen_food_dict_order.py            write both files
    python3 tools/gen_food_dict_order.py --check    exit 1 if a file is stale
"""
import argparse
import json
import re
import subprocess
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import food_catalog  # noqa: E402  (ids the swap lists replaced)
import food_dict  # noqa: E402  (removed and merged items)
import pack_paths as P  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent
FOODS = ROOT / 'kubejs/exported/food/foods.json'
FILES = [ROOT / 'config/solraspberrypie-client.toml', ROOT / 'configs_edited/root_config/solraspberrypie-client.toml']
COMMENT = ['#The CUSTOM sort: item ids in the order wanted; foods not listed follow in the uneatenSort order',
		'#(MOD_NAME when that is CUSTOM too). Empty = the CUSTOM sort is hidden.']


def jei_order():
	"""(node, id) of every ingredient in JEI's order, from the pack's own definition (tools/test_jei_order.sh)."""
	run = subprocess.run(['bash', str(ROOT / 'tools/test_jei_order.sh'), 'order'], capture_output=True, text=True)
	rows = [line.split('\t') for line in run.stdout.splitlines() if line.count('\t') == 2]
	if run.returncode or not rows:
		raise SystemExit(f'tools/test_jei_order.sh order failed:\n{(run.stdout + run.stderr)[-2000:]}')
	return [(node, item) for _, node, item in rows]


def pick(rows, edible, removed):
	"""The wanted ids: the food section's first, then the rest; each once, edible and not removed."""
	inside, outside = [], []
	for node, item in rows:
		if item in edible and item not in removed:
			(inside if node.split(' ')[0].split('/')[0] == 'food' else outside).append(item)
	return list(dict.fromkeys(inside + outside))


def fill(text, ids):
	"""text with customOrder set to ids inside [foodDictionary]."""
	section = re.search(r'^\[foodDictionary\]\n(?:(?!\[).*\n?)*', text, re.M)
	if not section:
		raise SystemExit('no [foodDictionary] section')
	body, line = section.group(0), '\tcustomOrder = [' + ', '.join(f'"{i}"' for i in ids) + ']'
	if re.search(r'^\tcustomOrder = ', body, re.M):
		body = re.sub(r'^\tcustomOrder = .*$', lambda _: line, body, flags=re.M)
	else:
		body = body.rstrip('\n') + '\n' + ''.join(f'\t{c}\n' for c in COMMENT) + line + '\n\n'
	return text[:section.start()] + body + text[section.end():]


def main():
	ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
	ap.add_argument('--check', action='store_true', help='write nothing, exit 1 if a file is stale')
	args = ap.parse_args()
	_, key_val, _ = P.parse_item_dict()
	edible = {f['id'] for f in json.loads(FOODS.read_text(encoding='utf-8'))['foods']}
	gone = food_catalog.replaced_ids() - set(key_val.values())   # a dump older than the swap still names them
	ids = pick(jei_order(), edible, food_dict.removed_ids(key_val) | P.jar_removed_ids(key_val) | gone)
	stale = 0
	for path in FILES:
		if not path.exists():
			continue  # config/ is the running game's; a fresh checkout has only the backup
		old = path.read_text(encoding='utf-8')
		new = fill(old, ids)
		if new == old:
			continue
		stale += 1
		if args.check:
			print(f'STALE {path.relative_to(ROOT)}: customOrder is not the JEI food order; rerun tools/gen_food_dict_order.py')
		else:
			path.write_text(new, encoding='utf-8')
			print(f'wrote {path.relative_to(ROOT)}')
	print(f'{len(ids)} foods in the order, of {len(edible)} edible items')
	return 1 if args.check and stale else 0


if __name__ == '__main__':
	sys.exit(main())
