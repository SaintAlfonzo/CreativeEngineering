#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Judge of the random lunchbox (rows LB-18, LB-21): each meal must eat the slot the seed before it names.

    lb_random.py LOG BOT MEALS      reads the `[zp9] held BOT solapplepie:lunchbox` lines of LOG, the last run of
                                    MEALS + 1 random boxes with a seed; exit 1 when a meal took another slot
"""
import re
import sys

LINE = re.compile(r"\[zp9\] held (\S+) solapplepie:lunchbox x1 nbt=\{([^}]*)\} slots=\d+ \[([^\]]*)\]")


def boxes(path, bot):
	for line in open(path, encoding="utf-8", errors="replace"):
		m = LINE.search(line)
		seed = m and m.group(1) == bot and re.search(r"CELunchboxSeed:(-?\d+)", m.group(2))
		if seed:
			yield int(seed.group(1)), dict(re.findall(r"(\d+):(\S+?x\d+)(?:, |$)", m.group(3)))


def main():
	path, bot, meals = sys.argv[1], sys.argv[2], int(sys.argv[3])
	runs = list(boxes(path, bot))[-(meals + 1):]
	if len(runs) != meals + 1:
		sys.exit(f"lb_random: {len(runs)} boxes with a seed, {meals + 1} needed")
	bad = 0
	for (seed, before), (_, after) in zip(runs, runs[1:]):
		slots = sorted(before, key=int)
		want = slots[seed % len(slots)]
		eaten = [s for s in slots if before[s] != after.get(s)]
		ok = eaten == [want]
		bad += not ok
		print(f"seed {seed} of {len(slots)}: slot {want} named, {','.join(eaten) or 'none'} eaten {'OK' if ok else 'BAD'}")
	sys.exit(1 if bad else 0)


if __name__ == "__main__":
	main()
