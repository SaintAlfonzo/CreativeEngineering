#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""SQ-OXD-20 judge (creative_oxidation.md OXD-20, generators-and-tests #66): compares the Oxidized Test world's report
with the row's `/cdevtest count` replies.

Usage (cwd = the scratch server folder, as a qrun `shell` step): python3 -I oxd20_check.py [LOG] [REPORT]
  LOG     default logs/latest.log
  REPORT  default kubejs/exported/oxidized_test_report.json

The row counts each of the seven set boxes of every target id over the whole field (x1 = 4 + 35 * set, 31 wide, y -59 to
-57, z 4 to 1023), in id order then set order, so the last seven `verb=count block=ID` lines of an id are its sets.
A line with `set_ids` (the iron blocks, one block id per stage) is counted once per id in its own set box.
Checks: 48 lines (37 copper, 11 iron), no `skipped`, report y in -59..-57 and every line inside z 1023 (the row's box), each set count equals
the report's per_set, total equals the sum, the plain count equals each of the other six, no skipped column.
Exit 0 when all hold; prints one line per failed check and a summary.
"""
import json
import re
import sys


def main():
	log = sys.argv[1] if len(sys.argv) > 1 else 'logs/latest.log'
	rep = sys.argv[2] if len(sys.argv) > 2 else 'kubejs/exported/oxidized_test_report.json'
	text = open(log, errors='replace').read()
	report = json.load(open(rep))
	bad = []
	lines = report.get('lines', [])
	sets = report.get('sets', [])
	if len(lines) != 48:
		bad.append('lines %d, expected 48' % len(lines))
	if report.get('skipped'):
		bad.append('skipped: %s' % report['skipped'])
	y = report.get('y')
	if y is None or not -59 <= y <= -57:
		bad.append('report y %s outside the counted band -59..-57 (row box fault, not product)' % y)
	counts = {}
	for m in re.finditer(r'verb=count block=(\S+) n=(\d+)\b[^\n]*?skipped_columns=(\d+)', text):
		counts.setdefault(m.group(1), []).append(int(m.group(2)))
		if int(m.group(3)):
			bad.append('count of %s skipped %s columns (forceload missing)' % (m.group(1), m.group(3)))
	for line in lines:
		bid = line['id']
		if line.get('z2', 0) > 1023:
			bad.append('%s z2 %s past the counted z 1023 (row box fault)' % (bid, line['z2']))
		if line.get('set_ids'):
			got = [n for s in line['set_ids'] for n in counts.get(s, [])[-1:]]
		else:
			got = counts.get(bid, [])[-len(sets):]
		if len(got) != len(sets):
			bad.append('%s: %d count replies, expected %d' % (bid, len(got), len(sets)))
			continue
		want = [line['per_set'][s] for s in sets]
		if got != want:
			bad.append('%s: counted %s, report per_set %s' % (bid, got, want))
		if sum(want) != line.get('total'):
			bad.append('%s: per_set sum %d != total %s' % (bid, sum(want), line.get('total')))
		if any(c != got[0] for c in got[1:]):
			bad.append('%s: plain %d differs from another set %s' % (bid, got[0], got))
	for b in bad:
		print('FAIL', b)
	print('SQ-OXD-20: %d lines, %d failed checks' % (len(lines), len(bad)))
	return 0 if not bad else 1


if __name__ == '__main__':
	sys.exit(main())
