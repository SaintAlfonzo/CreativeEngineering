#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Frozen corpse kit judge from `/cdevtest entities ... type=corpse:corpse nbt` lines in a log (run r1218, row CWG-17;
creative_worldgen.md 4, Kit; Creative Worldgen FrozenCorpse.kit).

    corpse_kit_judge.py LOG --mark TEXT [--wood spruce] [--min N]

The corpse lines read are those after the last line that contains `] TEXT` (a `say TEXT` mark sent right before the
entities read) and before the next `verb=entities n=` line. Per corpse, from Death.MainInventory and
Death.OffHandInventory: food stacks (bread, potato, beetroot, dried kelp, apple), torches, worn tools (wooden, stone or
copper, with Damage), logs and saplings (of --wood), filled waterskins; the offhand item; the main hand (Equipment[0]).
Must hold for every corpse (else exit 1): 1 to 3 food items and 2 to 6 torches (main and offhand: the offhand takes
the food or the torches when it holds no shield), 1 to 5 tools, all worn, at least one
log and one sapling of the wood, exactly one cold_sweat:filled_waterskin. Exit 2 when fewer than --min corpses (default
3) were read. Prints one line per corpse and a summary with the offhand kinds (copper shield, iron shield, torches,
food) and the share of corpses with a tool in the main hand, for the row's LOOK.
"""
import collections
import re
import sys

FOOD = ('minecraft:bread', 'minecraft:potato', 'minecraft:beetroot', 'minecraft:dried_kelp', 'minecraft:apple')
TOOL = re.compile(r'^(minecraft:wooden_|minecraft:stone_|everythingcopper:copper_)(sword|pickaxe|axe|shovel|hoe)$')
STACK = re.compile(r'\{([^{}]*?(?:\{[^{}]*\}[^{}]*?)*)\}')


def arg(name, argv, default=None):
	if name not in argv:
		if default is None:
			sys.exit('missing ' + name)
		return default
	return argv[argv.index(name) + 1]


def section(nbt, key):
	"""The text of the list KEY:[...] (bracket matched)."""
	i = nbt.find(key + ':[')
	if i < 0:
		return ''
	i += len(key) + 2
	depth, j = 1, i
	while j < len(nbt) and depth:
		if nbt[j] == '[':
			depth += 1
		elif nbt[j] == ']':
			depth -= 1
		j += 1
	return nbt[i:j - 1]


def stacks(text):
	out = []
	for m in STACK.finditer(text):
		s = m.group(1)
		idm = re.search(r'id:\W*([a-z0-9_.-]+:[a-z0-9_/.-]+)', s)
		cm = re.search(r'Count:(\d+)b', s)
		if idm:
			out.append((idm.group(1), int(cm.group(1)) if cm else 1, 'Damage:' in s))
	return out


def main(argv):
	if len(argv) < 2:
		sys.exit(__doc__)
	log, mark = argv[1], arg('--mark', argv)
	wood, need = arg('--wood', argv, 'spruce'), int(arg('--min', argv, '3'))
	lines = open(log, encoding='utf-8', errors='replace').read().splitlines()
	start = None
	for k, ln in enumerate(lines):
		if ('] ' + mark) in ln and 'verb=' not in ln:
			start = k
	if start is None:
		print('corpse_kit no mark', mark)
		return 2
	corpses = []
	for ln in lines[start + 1:]:
		if 'verb=entities n=' in ln:
			break
		if 'verb=entities type=corpse:corpse' in ln and 'nbt=' in ln:
			corpses.append(ln.split('nbt=', 1)[1].replace('\\"', '"'))
	bad, off_kinds, main_tool = 0, collections.Counter(), 0
	for n, nbt in enumerate(corpses):
		main = stacks(section(nbt, 'MainInventory'))
		off = stacks(section(nbt, 'OffHandInventory'))
		equip = stacks(section(nbt, 'Equipment'))
		food = sum(c for i, c, _ in main + off if i in FOOD)
		torch = sum(c for i, c, _ in main + off if i == 'minecraft:torch')
		tools = [(i, d) for i, c, d in main if TOOL.match(i)]
		logs = sum(c for i, c, _ in main if i == 'minecraft:%s_log' % wood)
		saps = sum(c for i, c, _ in main if i == 'minecraft:%s_sapling' % wood)
		skins = sum(c for i, c, _ in main if i == 'cold_sweat:filled_waterskin')
		o = off[0][0] if off else 'none'
		kind = ('copper shield' if o == 'creativeequipment:copper_shield' else 'iron shield' if o == 'minecraft:shield'
				else 'torches' if o == 'minecraft:torch' else 'food' if o in FOOD else o)
		off_kinds[kind] += 1
		held = equip[0][0] if equip else 'minecraft:air'
		if TOOL.match(held):
			main_tool += 1
		ok = (1 <= food <= 3 and 2 <= torch <= 6 and 1 <= len(tools) <= 5 and all(d for _, d in tools)
			  and logs >= 1 and saps >= 1 and skins == 1)
		bad += 0 if ok else 1
		print('corpse_kit %d food=%d torches=%d tools=%d worn=%s %s_log=%d %s_sapling=%d waterskins=%d offhand=%s main=%s ok=%s'
			% (n, food, torch, len(tools), all(d for _, d in tools), wood, logs, wood, saps, skins, o, held, ok))
	print('corpse_kit summary corpses=%d bad=%d offhand=%s main_hand_tool=%d of %d'
		% (len(corpses), bad, dict(off_kinds), main_tool, len(corpses)))
	if len(corpses) < need:
		return 2
	return 0 if bad == 0 else 1


if __name__ == '__main__':
	sys.exit(main(sys.argv))
