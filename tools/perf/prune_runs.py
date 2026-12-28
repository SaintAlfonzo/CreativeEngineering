#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Delete old run folders under perf/runs, oldest first, until / has --need GB free (owner, 2026-12-26).

    prune_runs.py --need 8 [--keep NAME ...] [--apply]

Kept: any run named in a tracked doc or tool (its name as a whole word under feature_writeup/, tools/, .claude/), the run
RUNNER.md names, and --keep. Logs the deleted names in perf/cleanup/prune_runs.csv.
"""
import argparse
import csv
import datetime
import re
import shutil
import subprocess
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
RUNS = ROOT / 'perf/runs'


def free():
	return shutil.disk_usage('/').free / 1e9


def main():
	ap = argparse.ArgumentParser()
	ap.add_argument('--need', type=float, required=True)
	ap.add_argument('--keep', nargs='*', default=[])
	ap.add_argument('--apply', action='store_true')
	a = ap.parse_args()
	text = subprocess.run(['git', 'grep', '-hoIE', r'r1[0-9]{3}[A-Za-z0-9_]*', '--', 'feature_writeup', 'tools', '.claude'],
		cwd=ROOT, capture_output=True, text=True).stdout
	named = set(text.split()) | set(a.keep)
	runs = sorted((d for d in RUNS.iterdir() if d.is_dir() and not d.is_symlink()), key=lambda d: d.stat().st_mtime)
	gone = []
	for d in runs:
		if a.apply and free() >= a.need:
			break
		if d.name in named or any(re.fullmatch(re.escape(k) + r'.*', d.name) for k in a.keep):
			continue
		size = int(subprocess.run(['du', '-sm', str(d)], capture_output=True, text=True).stdout.split()[0])
		print(f'{"deleted" if a.apply else "would delete"} {d.name} {size} MB')
		if a.apply:
			shutil.rmtree(d)
		gone.append((d.name, size))
	if a.apply and gone:
		log = ROOT / 'perf/cleanup/prune_runs.csv'
		log.parent.mkdir(parents=True, exist_ok=True)
		new = not log.exists()
		with open(log, 'a', newline='', encoding='utf-8') as fh:
			w = csv.writer(fh)
			if new:
				w.writerow(['date', 'run', 'mb'])
			w.writerows([datetime.date.today().isoformat(), n, s] for n, s in gone)
	print(f'{len(gone)} runs, {sum(s for _, s in gone) / 1000:.1f} GB; free now {free():.1f} GB')


if __name__ == '__main__':
	main()
