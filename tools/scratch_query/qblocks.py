#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Scratch queue rendering and run history (moved here from the removed status index generator, process slim-down
session 2, 2026-12-01).

  read_runs()     {run id: {'date', 'results': {row id: word}, 'src', 'times'}} from the run docs' verdict tables
                  (feature_writeup/testing/scratch_run_*.md, scratch_queue_run_*.md: `| ID | Result | ...`) and qrun's
                  verdict files (perf/runs/<run>/**/verdicts/*.json; a verdict file wins over the run doc)
  render_rows()   writes every .qb section as a block between `<!-- generated:qrows begin rows_<CODE>_<KEY> sha1=... -->`
                  and `<!-- generated:qrows end ... -->` in scratch_queue.md (scratch_queue_archive.md for @@archived
                  sections, with their verdict history). Run: python3 tools/scratch_query/qrows.py render
"""
import hashlib
import json
import os
import re
from collections import defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
FW = ROOT / 'feature_writeup'
RUNDOCS = FW / 'testing'
QUEUE = RUNDOCS / 'scratch_queue.md'
ARCHIVE = RUNDOCS / 'scratch_queue_archive.md'
VERDICT_ROOT = ROOT / 'perf' / 'runs'
MARK = 'generated:qrows'
BEGIN = re.compile(r'^<!-- %s begin (\w+) sha1=([0-9a-f]+) -->$' % MARK)
RESULT_RE = re.compile(r'^[*~ ]*(PASS|FAIL|INCONCLUSIVE|BATCH[- ]FAULT|OPEN|SKIP\w*|CRASH|LOOK|OWNER|BLOCKED|'
					   r'NOT RUN|DEFERRED|N/A|PARTIAL)', re.I)
ARCHIVE_HEAD = ['# Scratch queue archive', '',
				'Queue sections whose rows all PASSed on the jars still installed (`qrun.py archive`, plan_process_overhaul.md '
				'P2.5), with their verdict history. Generated from `feature_writeup/testing/rows/*.qb` (`@@archived`) by '
				'`python3 tools/scratch_query/qrows.py render`; never hand-edited. The rows stay data: `qrun.py plan` plans '
				'them again when a jar or source changes.', '']


def sha(lines):
	return hashlib.sha1('\n'.join(lines).encode()).hexdigest()[:12]


def empty_block(name, content=()):
	content = list(content)
	return ['<!-- %s begin %s sha1=%s -->' % (MARK, name, sha(content))] + content + ['<!-- %s end %s -->' % (MARK, name)]


def block_spans(lines):
	"""{name: (begin index, end index, stored sha)}"""
	out = {}
	for i, l in enumerate(lines):
		m = BEGIN.match(l)
		if m:
			end = next((j for j in range(i + 1, len(lines))
						if lines[j] == '<!-- %s end %s -->' % (MARK, m.group(1))), None)
			out[m.group(1)] = (i, end, m.group(2))
	return out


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


def rows_views(runs):
	"""({block name: lines}, {block name: QUEUE or ARCHIVE})"""
	import qrows
	hist = defaultdict(list)
	for rid, run in runs.items():
		for row, word in run['results'].items():
			hist[row].append((run['date'], rid, word))
	views, where = {}, {}
	for name, (_, sec) in qrows.sections_by_block().items():
		lines = qrows.render(sec)
		if sec['meta'].get('archived'):
			lines += ['', '**Verdict history** (archived %s):' % sec['meta']['archived'], '']
			for kind, r in sec['items']:
				if kind == 'row':
					h = sorted(hist.get(r['id'], ()), reverse=True)[:5]
					lines.append('- %s: %s' % (r['id'], '; '.join('%s %s (%s)' % (w, run, d) for d, run, w in h) or 'none'))
			where[name] = ARCHIVE
		else:
			where[name] = QUEUE
		views[name] = lines
	return views, where


def rows_spans(path):
	if not path.exists():
		return [], {}
	lines = path.read_text().split('\n')
	return lines, {n: v for n, v in block_spans(lines).items() if n.startswith('rows_')}


def render_rows(check=False):
	"""Regenerate each rows block in its file (queue, or the archive for @@archived sections); a block in the wrong
    file is removed there and appended to the right one; a section without a block is appended at the end.
    Returns the files that changed (check=True: would change; nothing is written)."""
	views, where_of = rows_views(read_runs())
	changed = []
	for path in (QUEUE, ARCHIVE):
		lines, spans = rows_spans(path)
		if not lines and path == ARCHIVE:
			if not any(w == ARCHIVE for w in where_of.values()):
				continue
			lines = list(ARCHIVE_HEAD)
		orig = list(lines)
		for name, (b0, e, _) in sorted(((k, v) for k, v in spans.items() if v[1] is not None), key=lambda kv: -kv[1][0]):
			if where_of.get(name) != path:
				del lines[b0:e + 2 if e + 1 < len(lines) and not lines[e + 1].strip() else e + 1]
			elif lines[b0:e + 1] != empty_block(name, views[name]):
				lines[b0:e + 1] = empty_block(name, views[name])
		have = set(spans)
		for name in sorted((k for k, w in where_of.items() if w == path and k not in have),
						   key=lambda k: (k.rsplit('_', 1)[0], int(k.rsplit('_', 1)[1]))):
			while lines and not lines[-1].strip():
				lines.pop()
			lines += [''] + empty_block(name, views[name]) + ['']
		if lines != orig:
			changed.append(path)
			if not check:
				path.write_text('\n'.join(lines))
	return changed
