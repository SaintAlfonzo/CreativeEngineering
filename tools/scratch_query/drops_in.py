#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Range check of a summed drops string ("id:n,id:n", as `cdevtest kill|loot|items` print it) for a batch row's shell step.

	drops_in.py DROPS ID=MIN..MAX [ID=N ...]

An id that is not in DROPS counts 0. Exit 1 when a count is outside its range (both ends allowed)."""
import sys


def main():
	have = {}
	for part in sys.argv[1].strip('"').split(","):
		item, _, n = part.rpartition(":")
		if item and n.isdigit():
			have[item] = have.get(item, 0) + int(n)
	bad = 0
	for want in sys.argv[2:]:
		item, _, rng = want.partition("=")
		lo, _, hi = rng.partition("..")
		n = have.get(item, 0)
		ok = int(lo) <= n <= int(hi or lo)
		bad += not ok
		print(f"{'ok' if ok else 'BAD'} {item} {n} (want {rng})")
	return 1 if bad or len(sys.argv) < 3 else 0


sys.exit(main())
