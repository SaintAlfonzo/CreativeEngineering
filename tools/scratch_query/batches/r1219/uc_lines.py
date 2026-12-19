#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""r1219 runner F: user_checks.md lines for open client LOOKs (one per id, runner D's r1218c format).
    uc_lines.py IDS_FILE RESDIR [RESDIR ...]   (newest verdict per id wins: later RESDIRs and later ended_at)
Prints `- **ID** title ([shot](../../test_captures/...), ...) -> look text` for the ids in IDS_FILE."""
import glob
import json
import os
import re
import sys

ids = [l.strip() for l in open(sys.argv[1]) if l.strip()]
best = {}
for res in sys.argv[2:]:
	for p in glob.glob(os.path.join(res, 'verdicts', '*.json')):
		v = json.load(open(p))
		if v['id'] in ids and (v['id'] not in best or v.get('ended_at', '') >= best[v['id']].get('ended_at', '')):
			best[v['id']] = v


def title(v):
	if v.get('title'):
		return v['title']
	txt = open(v['batch']).read().split('\n')
	for k, line in enumerate(txt):
		if re.match(r'^## ' + re.escape(v['id']) + r'(\s|$)', line):
			if ' | ' in line:
				return line.split(' | ', 1)[1].strip()
			for l2 in txt[k + 1:k + 30]:
				if l2.startswith('@commands'):
					return l2[9:].strip()
	return ''


for i in ids:
	v = best.get(i)
	if not v:
		print('- **%s** (no verdict found)' % i)
		continue
	shots = ', '.join('[%s](../../%s)' % (os.path.splitext(os.path.basename(s))[0].split('_', 1)[-1], s) for s in v.get('shots') or [])
	look = '; '.join(l['text'] for l in v.get('looks') or [] if not l.get('verdict'))
	t = title(v).rstrip('.')
	print('- **%s** %s%s -> %s' % (i, t, ' (%s)' % shots if shots else ' (hand look, no shot)', look))
