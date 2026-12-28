#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Spawn shares of the last /cdevtest natspawn call (or calls, --last N, summed) in logs/latest.log against a pool's weights (SQ-SB-09).

	python3 compat_shares.py [--last N] REF WEIGHT TYPE=WEIGHT ...

Each TYPE's count over REF's has to lie within 0.5 and 1.7 times its weight ratio; REF needs 100 mobs or more.
"""
import re
import sys

LINE = re.compile(r'verb=natspawn type=(\S+) n=(\d+) ')


def last_calls(want):
	counts, done = {}, []
	with open('logs/latest.log', encoding='utf-8', errors='replace') as fh:
		for line in fh:
			m = LINE.search(line)
			if m:
				counts[m.group(1)] = int(m.group(2))
			elif 'verb=natspawn calls=' in line:
				done.append(counts)
				counts = {}
	total = {}
	for call in done[-want:]:
		for kind, n in call.items():
			total[kind] = total.get(kind, 0) + n
	return total


def main():
	args = sys.argv[1:]
	last = 1
	if args[0] == '--last':
		last, args = int(args[1]), args[2:]
	ref, weight = args[0], float(args[1])
	n = last_calls(last)
	base = n.get(ref, 0)
	print(f'{ref} n={base}')
	ok = base >= 100
	for arg in args[2:]:
		kind, w = arg.split('=')
		want, got = float(w) / weight, n.get(kind, 0) / max(base, 1)
		good = 0.5 * want <= got <= 1.7 * want
		ok &= good
		print(f'{kind} n={n.get(kind, 0)} ratio={got:.3f} expected={want:.3f} {"ok" if good else "OFF"}')
	return 0 if ok else 1


if __name__ == '__main__':
	sys.exit(main())
