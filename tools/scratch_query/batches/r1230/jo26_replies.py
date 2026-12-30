#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""JO-26: the last two jei_search replies for "oak" and for "@minecraft concrete" in the client log list the same count in another order.
python3 jo26_replies.py LOG; exit 1 when one pair is empty or equal."""
import re
import sys

log = open(sys.argv[1], encoding='utf-8', errors='replace').read()
bad = 0
for w in ('oak', '@minecraft concrete'):
	r = re.findall(r'READ jei_search "%s" n (\d+) first (\S*)' % w, log)[-2:]
	good = len(r) == 2 and r[0][0] != '0' and r[0][0] == r[1][0] and r[0][1] != r[1][1]
	bad += not good
	print("ok " if good else "BAD", w, *('\n   n %s: %s' % x for x in r))
sys.exit(1 if bad else 0)
