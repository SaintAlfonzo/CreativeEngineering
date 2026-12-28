#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Scratch run history (moved here from the removed status index generator, process slim-down session 2, 2026-12-01).
The queue rendering that lived here (scratch_queue.md blocks) was removed with the standing queue in session 3.

  read_runs()     {run id: {'date', 'results': {row id: word}, 'src', 'times'}} from the run docs' verdict tables
                  (feature_writeup/testing/scratch_run_*.md, scratch_queue_run_*.md: `| ID | Result | ...`) and qrun's
                  verdict files (perf/runs/<run>/**/verdicts/*.json; a verdict file wins over the run doc)
"""
import json
import os
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
FW = ROOT / 'feature_writeup'
RUNDOCS = FW / 'testing'
VERDICT_ROOT = ROOT / 'perf' / 'runs'
RESULT_RE = re.compile(r'^[*~ ]*(PASS|FAIL|INCONCLUSIVE|BATCH[- ]FAULT|OPEN|SKIP\w*|CRASH|LOOK|OWNER|BLOCKED|'
					   r'NOT RUN|DEFERRED|N/A|PARTIAL)', re.I)


def cells_of(line):
	return [c.strip() for c in re.split(r'(?<!\\)\|', line.strip())[1:-1]]


def expand_ids(cell):
	"""'SQ-PWG-14, -16, -26 to -34' -> ids. Plain ids anywhere in the cell, '-NN' continuations use the last code."""
	out = []
	code = None
	for part in re.split(r',|/|;| and ', cell.replace('**', '').replace('~~', '')):
		part = part.strip()
		m = re.match(r'((?:SQ|CQ)-[A-Za-z][A-Za-z0-9]*)-([A-Za-z0-9.]+)(?:\s+to\s+-?([A-Za-z0-9.]+))?', part)
		if m:
			code = m.group(1)
			out.extend(_range(code, m.group(2), m.group(3)))
			continue
		m = re.match(r'-([A-Za-z0-9.]+)(?:\s+to\s+-?([A-Za-z0-9.]+))?$', part)
		if m and code:
			out.extend(_range(code, m.group(1), m.group(2)))
	return out


def _range(code, a, b):
	if b and a.isdigit() and b.isdigit() and int(b) >= int(a) and int(b) - int(a) < 200:
		w = len(a)
		return ['%s-%0*d' % (code, w, n) for n in range(int(a), int(b) + 1)]
	return ['%s-%s' % (code, a)] + (['%s-%s' % (code, b)] if b else [])


def result_word(cell):
	m = RESULT_RE.match(cell)
	if not m:
		return 'OTHER'
	w = m.group(1).upper().replace(' ', '-')
	return 'BATCH-FAULT' if w.startswith('BATCH') else w


def read_runs():
	"""{run id: {'date': 'YYYY-MM-DD', 'results': {row id: word}, 'src': ...}}"""
	runs = {}
	for p in sorted(RUNDOCS.glob('scratch*_run_*.md')):
		m = re.search(r'_run_(\d{4})-(\d{2})-(\d{2})(\w*)\.md$', p.name)
		if not m:
			continue
		rid = 'r%s%s%s' % (m.group(2), m.group(3), m.group(4))
		run = runs.setdefault(rid, {'date': '%s-%s-%s' % m.group(1, 2, 3), 'results': {}, 'src': p.name})
		in_table = None
		for l in p.read_text(errors='replace').split('\n'):
			if l.startswith('|'):
				c = cells_of(l)
				if len(c) >= 2 and c[0] in ('ID', 'Id', 'Row') and c[1].startswith('Result'):
					in_table = 'rows'          # | ID | Result | Evidence |
					continue
				if len(c) >= 2 and c[0] == 'Verdict' and c[1] == 'Rows':
					in_table = 'verdicts'      # | Verdict | Rows | Note | (r1031)
					continue
				if not in_table or len(c) < 2 or set(c[0]) <= set('-: '):
					continue
				idcell, word = (c[0], result_word(c[1])) if in_table == 'rows' else (c[1], result_word(c[0]))
				for i in expand_ids(idcell):
					run['results'][i] = word
			else:
				in_table = None
	for dirpath, dirnames, filenames in os.walk(VERDICT_ROOT):
		if os.path.basename(dirpath) != 'verdicts':
			continue
		rid = Path(dirpath).relative_to(VERDICT_ROOT).parts[0]
		for fn in filenames:
			if not fn.endswith('.json'):
				continue
			try:
				d = json.load(open(os.path.join(dirpath, fn)))
			except (OSError, ValueError):
				continue
			date = (d.get('started') or d.get('ended') or '')[:10]
			run = runs.setdefault(rid, {'date': date, 'results': {}, 'src': 'perf/runs/%s' % rid})
			if date and (not run['date'] or date > run['date']):
				run['date'] = date
			row = d.get('id') or fn[:-5]
			# a run with several RES dirs (reruns): the later verdict wins, not the walk order
			when = d.get('started') or ''
			times = run.setdefault('times', {})
			if row in times and times[row] > when:
				continue
			times[row] = when
			run['results'][row] = (d.get('verdict') or d.get('result') or 'OTHER').upper()
	return runs
