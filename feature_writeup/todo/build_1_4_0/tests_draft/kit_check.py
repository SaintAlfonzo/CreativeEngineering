#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Compares bot inventories in logs/latest.log with the starter kit each bot was logged to get (row SQ-FP-02).

    kit_check.py BOT [BOT ...]      run from OUT/srv after `say FP02 first` and one `pbot inv BOT get` each

Exits 1 when an inventory differs from its kit. Reads only.
"""
import re, sys

BOOKS = ['alexsmobs:animal_dictionary*1', 'solapplepie:food_book*1']
KITS = {
	'Default': ['minecraft:wooden_sword*1', 'minecraft:bread*9'] + BOOKS,
	'Engineer': ['everythingcopper:copper_pickaxe*1', 'everythingcopper:copper_axe*1', 'minecraft:bread*8'] + BOOKS,
}
OFFHAND = {'Default': 'minecraft:shield*1', 'Engineer': 'creativeequipment:copper_shield*1'}

log = open('logs/latest.log', errors='replace').read()
given = {bot: kit for kit, bot in re.findall(r'\[starter-kit\] (\w+) kit given to (\w+)', log)}
after = log.rsplit('FP02 first', 1)[-1]
bad = 0
for bot in sys.argv[1:]:
	kit = given.get(bot)
	want = dict(enumerate(KITS.get(kit, [])))
	want.update({36: 'minecraft:leather_boots*1', 40: OFFHAND.get(kit)})
	have = {}
	for slot, item in re.findall(r'verb=pbot\.inv bot=%s slot=(\d+) item="?([a-z_0-9.-]+:[a-z_0-9/.-]+(?:\*\d+)?)' % bot, after):
		have[int(slot)] = item if '*' in item else item + '*1'
	ok = kit is not None and have == want
	bad += not ok
	print('ok   %s %s' % (bot, kit) if ok else 'BAD  %s %s\n  have %s\n  want %s' % (bot, kit, have, want))
print('kits seen: %s' % sorted(set(given.get(b, '-') for b in sys.argv[1:])))
sys.exit(1 if bad else 0)
