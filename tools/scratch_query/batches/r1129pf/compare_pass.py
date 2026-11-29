#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""r1129pf: timings and tooltip readback from client logs of the CQ-PF-04 / CQ-PF-01 passes.

    compare_pass.py times LOG...            per log: server start -> start region -> join (s), ingredient filter,
                                            Starting JEI (s); one CSV row each
    compare_pass.py reads LOG OUT           tooltip_text READ lines of LOG -> OUT (sorted, timestamps dropped)
    compare_pass.py diff A B                lines only in A / only in B
"""
import csv
import re
import sys
from datetime import datetime, timedelta


def t(line):
	m = re.match(r'\[(\d\d:\d\d:\d\d)\]', line)
	return datetime.strptime(m.group(1), '%H:%M:%S') if m else None


def times(path):
	r = {'log': path}
	start = prep = join = None
	for line in open(path, errors='replace'):
		if start is None and 'Starting integrated minecraft server' in line:
			start = t(line)
		elif prep is None and 'Preparing start region for dimension minecraft:overworld' in line:
			prep = t(line)
		elif join is None and 'joined the game' in line:
			join = t(line)
		m = re.search(r'Building ingredient filter took ([\d.]+) s', line)
		if m:
			r['filter_s'] = m.group(1)
		m = re.search(r'Starting JEI took ([\d.]+) s', line)
		if m:
			r['jei_s'] = m.group(1)
	d = lambda a, b: ((b - a) % timedelta(days=1)).seconds if a and b else ''
	r['start_to_region_s'] = d(start, prep)
	r['start_to_join_s'] = d(start, join)
	return r


def main(a):
	if a[0] == 'times':
		w = csv.DictWriter(sys.stdout, ['log', 'start_to_region_s', 'start_to_join_s', 'filter_s', 'jei_s'])
		w.writeheader()
		for p in a[1:]:
			w.writerow(times(p))
	elif a[0] == 'reads':
		lines = sorted(set(re.sub(r'^.*?\[cdevcapture\] READ ', '', l.rstrip('\n'))
						   for l in open(a[1], errors='replace') if '[cdevcapture] READ tooltip_text' in l))
		open(a[2], 'w').write('\n'.join(lines) + '\n')
		print(len(lines), 'lines')
	elif a[0] == 'diff':
		A, B = (set(open(p).read().splitlines()) for p in a[1:3])
		for l in sorted(A - B):
			print('<', l)
		for l in sorted(B - A):
			print('>', l)
		print('only A %d, only B %d, common %d' % (len(A - B), len(B - A), len(A & B)))
	else:
		sys.exit(__doc__)


if __name__ == '__main__':
	main(sys.argv[1:])
