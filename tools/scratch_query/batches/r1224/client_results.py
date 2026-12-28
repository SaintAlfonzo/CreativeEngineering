#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Client rows of run r1224: the rows that did not pass, with the failed checks and open looks.
	client_results.py RESROOT [--looks] [ID ...]
RESROOT: the client_chunks.py results folder (perf/runs/r1224c). Without --looks the open looks are only counted."""
import collections
import glob
import json
import sys


def main(argv):
	looks = '--looks' in argv
	args = [a for a in argv if not a.startswith('--')]
	ids = set(args[1:])
	n = collections.Counter()
	for f in sorted(glob.glob(args[0] + '/*_res/verdicts/*.json')):
		v = json.load(open(f))
		got = v.get('verdict') or v.get('result')
		if 'RESET' in v['id'] or ids and v['id'] not in ids:
			continue
		n[got] += 1
		bad = [c for c in v.get('checks', []) if not c.get('ok')]
		if got == 'PASS' or got == 'LOOK' and not looks:
			continue
		print('%s %s | %s' % (v['id'], got, str(v.get('title'))[:110]))
		for c in bad[:6]:
			print('    %s %s | %s' % (c.get('step'), str(c.get('arg'))[:200], str(c.get('detail'))[:260]))
		for x in v.get('looks', []) if looks else []:
			if x.get('verdict') in (None, '', 'LOOK'):
				print('    look: ' + str(x.get('text'))[:300])
		if looks and v.get('shots'):
			print('    shots: ' + ' '.join(str(s) for s in v['shots'])[:300])
	print(dict(n))


if __name__ == '__main__':
	main(sys.argv[1:])
