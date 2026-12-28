#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Claim feature_writeup/testing/RUNNER.md again for the next drive of run r1224 (a drive that ends sets it to idle).

	claim.py DRIVE_ID "phase text"
"""
import datetime
import sys
from pathlib import Path

F = Path(__file__).resolve().parents[4] / 'feature_writeup/testing/RUNNER.md'


def main():
	run, phase = sys.argv[1], sys.argv[2]
	lines = F.read_text(encoding='utf-8').split('\n')
	new = {
		'Updated': datetime.datetime.now().strftime('%Y-%m-%d %H:%M'),
		'State': 'running',
		'Runner': 'session "Fix bugs and scratch test 1.4.0"',
		'ETA': 'wave by wave, unattended',
		'Phase': phase,
		'Run': f'{run}, r1224 ([scratch_run_2026-12-23b.md](scratch_run_2026-12-23b.md))',
	}
	state = next(x for x in lines if x.startswith('State:'))
	runner = next(x for x in lines if x.startswith('Runner:'))
	if 'idle' not in state and '1.4.0' not in runner:
		sys.exit('another session holds the claim: ' + runner)
	old = next(x for x in lines if x.startswith('Run:'))
	out = [f'{k}: {new[k]}' if (k := x.split(':', 1)[0]) in new else x for x in lines]
	if 'finished' in old:
		i = next(i for i, x in enumerate(out) if x.startswith('Previous:'))
		out.insert(i, old.replace('Run: ', 'Previous: ', 1))
	F.write_text('\n'.join(out), encoding='utf-8')
	print(new['Run'])


if __name__ == '__main__':
	main()
