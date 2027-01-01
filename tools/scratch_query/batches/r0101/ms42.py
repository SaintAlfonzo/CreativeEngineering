#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""MS-42: ms per tick of the tickwarps after each `MS42 LABEL` line of a server log; fails when bushes cost over 1 ms more than poppies."""
import re
import sys

ms, label = {}, None
for line in open(sys.argv[1], encoding='utf-8', errors='replace'):
	m = re.search(r'MS42 (\w+)$', line.rstrip())
	if m:
		label = m[1]
	m = re.search(r'verb=tickwarp end=done ticks=(\d+) .*?\bms=(\d+)', line)
	if m and label:
		ms.setdefault(label, []).append(int(m[2]) / int(m[1]))
if len(ms.get('poppy', [])) < 2 or len(ms.get('bush', [])) < 2:
	sys.exit('MS42 no numbers: %s' % ms)
# the first warp of each block warms up; the second is the measure
d = ms['bush'][-1] - ms['poppy'][-1]
print('MS42 ms per tick: poppies %s, bushes %s, 256 bushes cost %.3f ms' % (
	['%.3f' % x for x in ms['poppy']], ['%.3f' % x for x in ms['bush']], d))
sys.exit(1 if d > 1 else 0)
