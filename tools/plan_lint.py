#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Plan lint (plan_process_overhaul.md P3.4 l; doc types: feature_writeup/todo/layout.md). WARN only, exit 0.

Files: feature_writeup/plan_*.md and design_*.md. Creation date: the commit that added the file, or today when
untracked. A file whose head (first 10 lines) carries the `**Superseded by` marker is a kept record and is skipped.
  - created after 2026-11-16 up to 2026-12-01: needs an "Owner rulings" table (skill `intake`).
  - created after 2026-12-01: needs a `**Type:**` line (plan, decisions doc or design doc, from todo/templates/); a design doc
    needs a decision log; no file copies TODO row text (a row's `change` of 40 or more characters, verbatim): link
    the row id instead.
Usage: python3 tools/plan_lint.py
"""
import datetime as dt
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / 'tools'))
SINCE = '2026-11-16'
SLIM = '2026-12-01'
RULINGS_RE = re.compile(r'^#+ .*owner rulings|^\|[^\n]*\bruling\b', re.I | re.M)
SUPERSEDED_RE = re.compile(r'\*\*Superseded by\b')
TYPE_RE = re.compile(r'^\*\*Type:\*\* *(small plan|plan|decisions doc|design doc)\b', re.I | re.M)
LOG_RE = re.compile(r'^#+ .*decision log', re.I | re.M)
MIN_COPY = 40


def created(path):
	r = subprocess.run(['git', 'log', '--diff-filter=A', '--format=%as', '--', str(path.relative_to(ROOT))],
					   cwd=ROOT, capture_output=True, text=True)
	days = [l for l in r.stdout.split() if l]
	return days[-1] if days else dt.date.today().isoformat()


def row_texts():
	try:
		import todo_rows
		return {r['id']: r['change'].strip() for r in todo_rows.load() if len(r.get('change', '').strip()) >= MIN_COPY}
	except (OSError, ImportError):
		return {}


def main():
	n = 0
	texts = None
	fw = ROOT / 'feature_writeup'
	for p in sorted(list(fw.glob('plan_*.md')) + list(fw.glob('design_*.md'))):
		day = created(p)
		if day <= SINCE:
			continue
		text = p.read_text(errors='replace')
		if SUPERSEDED_RE.search('\n'.join(text.split('\n')[:10])):
			continue
		n += 1
		rel = p.relative_to(ROOT)
		if day <= SLIM:
			if not RULINGS_RE.search(text):
				print('WARN %s (created %s): no "Owner rulings" table; intake records the rulings (skill intake)'
					  % (rel, day))
			continue
		m = TYPE_RE.search(text)
		if not m:
			print('WARN %s (created %s): no `**Type:**` line; start from feature_writeup/todo/templates/' % (rel, day))
		elif m.group(1).lower() == 'design doc' and not LOG_RE.search(text):
			print('WARN %s (created %s): design doc with no "Decision log" section' % (rel, day))
		if texts is None:
			texts = row_texts()
		copied = [rid for rid, t in texts.items() if t in text]
		if copied:
			print('WARN %s: copies TODO row text (%s); link the row id instead' % (rel, ', '.join(sorted(copied)[:5])))
	print('plan_lint: %d plan(s) created after %s checked' % (n, SINCE))
	return 0


if __name__ == '__main__':
	sys.exit(main())
