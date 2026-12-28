#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Verdicts of a drive with the failed checks of each row that did not pass.

	results.py DRIVE [--all] [ID ...]     --all also lists passed rows
"""
import glob
import json
import sys
from pathlib import Path

INST = Path(__file__).resolve().parents[4]


def main(argv):
	ids = [a for a in argv[1:] if not a.startswith('--')]
	for f in sorted(glob.glob(str(INST / 'perf/runs' / argv[0] / '*_res/verdicts/*.json'))):
		v = json.load(open(f))
		got = v.get('verdict') or v.get('result')
		if ids and v['id'] not in ids or not ids and got == 'PASS' and '--all' not in argv:
			continue
		print('%s %s %s' % (Path(f).parts[-3], v['id'], got))
		if got == 'PASS':
			continue
		if v.get('crash'):
			print('    crash: ' + str(v['crash'])[:200])
		for c in v.get('checks', []):
			if not c.get('ok'):
				print('    %s %s | %s' % (c.get('step'), str(c.get('arg'))[:170], str(c.get('detail'))[:230]))
		for x in v.get('looks', []):
			if isinstance(x, dict) and x.get('verdict') in (None, '', 'LOOK'):
				print('    look: ' + str(x.get('text') or x)[:260])


if __name__ == '__main__':
	main(sys.argv[1:])
