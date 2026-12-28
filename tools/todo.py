#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Edit TODO rows: feature_writeup/todo/todo.csv, the only place a change's status is written (doc types:
feature_writeup/todo/layout.md).

  todo.py show ID                         every field of a row
  todo.py find TEXT [--status S] [--family F] [--plan P] [--version V] [--open]   (--version none = untriaged)
  todo.py add --family F --change TEXT [--category C] [--status Planned] [--tests "S P"] [--work W] [--details D]
              [--decisions D] [--writeup W] [--feature K] [--plan P] [--source S] [--priority high|normal|low]
                                          new row; id = the family slug and its next number (D17). A new family
                                          needs --category (an existing category; `todo.py families` lists them)
  todo.py set ID field=value ...          set fields (status, priority, tests, work, change, details, decisions,
                                          writeup, feature, plan, source, queue, version). `version` is the target
                                          the owner set: 1.4.0, 1.4.0+, or a key like cave; `add` never sets it
  todo.py log ID TEXT                     add a dated log entry (newest first): what was built, run, installed
  todo.py move ID --family F [--category C]   to another family (the row takes that family's category)
  todo.py families                        every family with its category and row counts
  todo.py lint [--changed]                schema check of todo.csv; with --changed, new or changed Details text with
                                          status or install words FAILs (they belong in `log`). Exit 1 on a problem.
Every edit writes `updated` (today) and keeps the file in stable order (category, status rank, then id).
--file PATH works on another copy of the table (tests).
"""
import argparse
import datetime as dt
import re
import subprocess
import sys
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / 'tools'))
import table_io  # noqa: E402
import todo_rows as tr  # noqa: E402

EDITABLE = ('status', 'priority', 'tests', 'work', 'change', 'details', 'decisions', 'writeup', 'feature', 'plan',
			'source', 'queue', 'table', 'version')
PROSE_STATUS_RE = re.compile(r'not installed|\binstalled\b|\*\*BUILT|\*\*Built|Status was', re.I)


def today():
	return dt.date.today().isoformat()


def find_row(rows, rid):
	hit = [r for r in rows if r['id'] == rid]
	if not hit:
		sys.exit('no row %r (todo.py find TEXT)' % rid)
	return hit[0]


def check_value(field, value):
	if field == 'status' and value not in tr.STATUS_ORDER:
		sys.exit('status must be one of: %s' % ', '.join(tr.STATUS_ORDER))
	if field == 'version' and not tr.VERSION_RE.match(value):
		sys.exit('version must be empty, X.Y.Z, X.Y.Z+ or a lower-case key (1.4.0, 1.4.0+, cave)')
	if field == 'priority' and value not in tr.PRIORITIES:
		sys.exit('priority must be high, normal or low')
	if field == 'plan' and value:
		# a comma list of plans, each "file.md [section]", paths under feature_writeup/
		for part in (x.strip() for x in value.split(',') if x.strip()):
			if not (tr.FW / part.split()[0]).exists():
				sys.exit('plan %r: no such file in feature_writeup/' % part)
	if field == 'details' and PROSE_STATUS_RE.search(value):
		sys.exit('details carry no status or install words (%r): use `todo.py log`' % PROSE_STATUS_RE.search(value).group(0))


def category_for(rows, family, category):
	"""The category a row of `family` goes to: the family's own, else --category (an existing one)."""
	fams = tr.families(rows)
	if family in fams:
		if category and category != fams[family]:
			sys.exit('family %r is in category %r' % (family, fams[family]))
		return fams[family]
	cats = sorted(set(fams.values()))
	if not category:
		sys.exit('family %r is new: pass --category (one of: %s)' % (family, ', '.join(cats)))
	if category not in cats:
		sys.exit('category %r has no rows; use one of: %s' % (category, ', '.join(cats)))
	return category


def head_rows(path):
	"""Rows of the committed copy of the table, or None when it is not committed yet."""
	try:
		rel = str(path.resolve().relative_to(ROOT))
	except ValueError:
		return None
	r = subprocess.run(['git', 'show', 'HEAD:' + rel], cwd=ROOT, capture_output=True, text=True)
	if r.returncode != 0:
		return None
	tmp = ROOT / 'jar_archive' / '.todo_lint_head.csv'
	tmp.write_text(r.stdout)
	try:
		return table_io.read_dicts(tmp)
	finally:
		tmp.unlink()


def cmd_lint(changed, path):
	rows = tr.load(path)
	probs = ['line %s %s: %s' % e for e in tr.validate(rows)]
	hdr = table_io.read(path)[1]
	if hdr != tr.COLS:
		probs.append('%s: header is not %s' % (path.name, ','.join(tr.COLS)))
	if changed:
		head = head_rows(path)
		old = {d['id']: d.get('details', '') for d in head} if head is not None else None
		for d in rows if old is not None else ():   # an uncommitted table (the merge itself) is the baseline
			if d.get('details', '') != old.get(d['id']) and PROSE_STATUS_RE.search(d.get('details', '')):
				if old.get(d['id']) and PROSE_STATUS_RE.search(old[d['id']]) and \
						len(PROSE_STATUS_RE.findall(d['details'])) <= len(PROSE_STATUS_RE.findall(old[d['id']])):
					continue   # the words were there before this change
				probs.append('line %d %s: details has %r; write it with `todo.py log`' % (
					d['_line'], d['id'], PROSE_STATUS_RE.search(d['details']).group(0)))
		# briefs are design notes for rows: status words in new brief text are a warning (P3.5 item 5)
		r = subprocess.run(['git', 'diff', '-U0', 'HEAD', '--', 'feature_writeup/briefs/'], cwd=ROOT,
						   capture_output=True, text=True)
		f = None
		for l in r.stdout.split('\n'):
			if l.startswith('+++ '):
				f = l[6:]
			elif l.startswith('+') and not l.startswith('+++') and PROSE_STATUS_RE.search(l):
				print('WARN %s: status words in a brief (%r); status lives in the TODO row' % (
					f, PROSE_STATUS_RE.search(l).group(0)))
	for x in probs:
		print('FAIL ' + x)
	print('todo lint: %d row(s), %d famil%s, %d problem(s)' % (
		len(rows), len(tr.families(rows)), 'y' if len(tr.families(rows)) == 1 else 'ies', len(probs)))
	return 1 if probs else 0


def main(argv):
	ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
	ap.add_argument('cmd', choices=['show', 'find', 'add', 'set', 'log', 'move', 'lint', 'families'])
	ap.add_argument('args', nargs='*')
	for f in ('family', 'category', 'change', 'status', 'tests', 'work', 'details', 'decisions', 'writeup', 'feature',
			  'plan', 'source', 'priority', 'version'):
		ap.add_argument('--' + f)
	ap.add_argument('--open', action='store_true')
	ap.add_argument('--changed', action='store_true')
	ap.add_argument('--file', type=Path, default=tr.TODO_CSV, help=argparse.SUPPRESS)
	a = ap.parse_args(argv)
	path = a.file

	if a.cmd == 'lint':
		return cmd_lint(a.changed, path)
	if a.cmd in ('add', 'set', 'log', 'move'):
		# read, edit and write under one lock, so parallel sessions never drop each other's edits (process #15)
		with table_io.locked(path):
			return run(a, path)
	return run(a, path)


def run(a, path):
	rows = tr.load(path)

	if a.cmd == 'families':
		n = Counter(r['family'] for r in rows if r.get('family'))
		o = Counter(r['family'] for r in rows if r.get('family') and r['status'] != 'Complete')
		for fam, cat in sorted(tr.families(rows).items(), key=lambda kv: (kv[1], kv[0])):
			print('%-24s %-36s %4d rows, %4d open' % (cat, fam, n[fam], o[fam]))
		return 0
	if a.cmd == 'show':
		r = find_row(rows, ' '.join(a.args))
		for c in tr.COLS:
			print('%-10s %s' % (c, r.get(c, '')))
		print('%-10s %s' % ('line', r['_line']))
		return 0
	if a.cmd == 'find':
		text = ' '.join(a.args).lower()
		for r in sorted(rows, key=tr.row_key):
			blob = ' '.join(r.get(c, '') for c in tr.COLS).lower()
			if text and text not in blob:
				continue
			if (a.status and r['status'] != a.status) or (a.family and r.get('family') != a.family) or \
					(a.plan and a.plan not in r.get('plan', '')) or (a.open and r['status'] == 'Complete') or \
					(a.version and r.get('version', '') != ('' if a.version == 'none' else a.version)):
				continue
			print('%-40s %-11s %-28s %s' % (r['id'], r['status'], (r.get('family') or '-')[:28], r['change'][:70]))
		return 0
	if a.cmd == 'add':
		if not a.family or not a.change:
			sys.exit('add needs --family and --change')
		r = {c: '' for c in tr.COLS}
		r.update(id=tr.next_id(rows, a.family), family=a.family, status=a.status or 'Planned', updated=today(),
				 category=category_for(rows, a.family, a.category))
		for f in ('change', 'tests', 'work', 'details', 'decisions', 'writeup', 'feature', 'plan', 'source', 'priority'):
			v = getattr(a, f)
			if v is not None:
				check_value(f, v)
				r[f] = v
		check_value('status', r['status'])
		rows.append(r)
		tr.save(rows, path)
		print('added %s (%s)' % (r['id'], r['category']))
		return 0
	if not a.args:
		sys.exit('which row?')
	# the id has a space ("family #n"): take words until one starts with '#'
	k = next((i for i, w in enumerate(a.args) if w.startswith('#')), None)
	if k is None:
		sys.exit('row id like "food/salt #3"')
	rid, rest = ' '.join(a.args[:k + 1]), a.args[k + 1:]
	r = find_row(rows, rid)
	if a.cmd == 'set':
		if not rest:
			sys.exit('set ID field=value ...')
		for kv in rest:
			f, _, v = kv.partition('=')
			if f not in EDITABLE:
				sys.exit('field %r is not editable (%s)' % (f, ', '.join(EDITABLE)))
			check_value(f, v)
			r[f] = v
	elif a.cmd == 'log':
		entry = '%s %s' % (today(), ' '.join(rest).strip())
		r['log'] = entry + ('; ' + r['log'] if r.get('log') else '')
	else:
		if not a.family:
			sys.exit('move needs --family')
		cat = category_for([x for x in rows if x is not r], a.family, a.category)
		r['family'], r['category'] = a.family, cat
	r['updated'] = today()
	tr.save(rows, path)
	print('%s %s' % (a.cmd, rid))
	return 0


if __name__ == '__main__':
	sys.exit(main(sys.argv[1:]))
