#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Judge of row LB-22: each food the tooltip named is the one that left the server's box in that meal.

    lb_named.py SERVERLOG MARK NAME...      after the last line with MARK, SERVERLOG holds one SelectedItem line before
                                            the first meal and one after each; exit 1 when a name and a meal differ
"""
import re
import sys
from collections import Counter

FOOD = re.compile(r'\{(?=[^{}]*\bSlot: \d+)(?=[^{}]*\bCount: (\d+)b)[^{}]*\bid: "minecraft:(\w+)"')

# names that are not the id in words
IDS = {"steak": "cooked_beef"}


def main():
	path, mark, names = sys.argv[1], sys.argv[2], sys.argv[3:]
	text = open(path, encoding="utf-8", errors="replace").read()
	lines = [l for l in text[text.rfind(mark):].splitlines() if "entity data:" in l and "solapplepie:lunchbox" in l]
	boxes = [Counter({food: int(n) for n, food in FOOD.findall(l)}) for l in lines][:len(names) + 1]
	if mark not in text or len(boxes) != len(names) + 1:
		sys.exit(f"lb_named: {len(boxes)} boxes after {mark!r}, {len(names) + 1} needed")
	bad = 0
	for name, before, after in zip(names, boxes, boxes[1:]):
		eaten = list((before - after).elements())
		want = name.strip().lower().replace(" ", "_")
		ok = eaten == [IDS.get(want, want)] and not after - before
		bad += not ok
		print(f"named {name}, eaten {','.join(eaten) or 'none'} {'OK' if ok else 'BAD'}")
	sys.exit(1 if bad else 0)


if __name__ == "__main__":
	main()
