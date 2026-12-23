#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""TODO rows as data: one file, feature_writeup/todo/todo.csv (process slim-down session 2, 2026-12-01).

A TODO row is the only unit of work and the only place its status is written. Edit rows with tools/todo.py; the
doc types around a row are in feature_writeup/todo/layout.md. Columns: COLS. `category` holds the row's old rows file
name (feature_writeup/todo/rows_old/<category>.csv; `archive` for the legacy rows without a family). A family's
category is the one its rows already carry; a family exists while it has a row.

Library: COLS, load(), save(), row_key(), next_id(), families(), validate(), cell(), PRIORITIES, STATUS_ORDER.
"""
import re
import sys
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / 'tools'))
import table_io  # noqa: E402

FW = ROOT / 'feature_writeup'
TODO_DIR = FW / 'todo'
TODO_CSV = TODO_DIR / 'todo.csv'
LAYOUT = TODO_DIR / 'layout.md'
ARCHIVE_CATEGORY = 'archive'

COLS = ['id', 'family', 'category', 'status', 'feature', 'work', 'change', 'details', 'tests', 'decisions',
		'writeup', 'source', 'log', 'updated', 'queue', 'plan', 'priority', 'table', 'version']
STATUS_ORDER = ('Bug', 'Planned', 'Pinned', 'In Progress', 'Testing', 'Complete')
PRIORITIES = ('high', 'normal', 'low', '')
# target version, set only by owner triage (never by `add`): empty, a pack version `1.4.0`, `1.4.0+` (that or later),
# or an owner-defined plan key such as `cave` (a future version whose number is not set yet)
VERSION_RE = re.compile(r'^(\d+\.\d+\.\d+\+?|[a-z][a-z0-9_]*)?$')
ID_RE = re.compile(r'^(.+) #(\d+)([a-z]?)$')
CATEGORY_RE = re.compile(r'^[a-z0-9_]+$')


def slug(text):
	return re.sub(r'[^a-z0-9]+', '_', text.lower()).strip('_')


def id_parts(rid):
	m = ID_RE.match(rid or '')
	return (m.group(1), int(m.group(2)), m.group(3)) if m else (rid or '', 0, '')


def row_key(r):
	"""Stable order inside a category: status rank, then id prefix, then number."""
	st = r.get('status', '')
	rank = STATUS_ORDER.index(st) if st in STATUS_ORDER else len(STATUS_ORDER)
	return (rank,) + id_parts(r.get('id'))


def file_key(r):
	"""Order of the file: category, then row_key."""
	return (r.get('category', ''),) + row_key(r)


def load(path=None):
	"""[row dict] of todo.csv, each with '_line' (file line)."""
	return table_io.read_dicts(path or TODO_CSV)


def save(rows, path=None):
	rows = sorted(rows, key=file_key)
	table_io.write(path or TODO_CSV, COLS, [[r.get(c, '') for c in COLS] for r in rows])


def families(rows):
	"""{family: category} of every family that has a row."""
	return {r['family']: r.get('category', '') for r in rows if r.get('family')}


def next_id(rows, family_heading):
	"""D17: a new row takes the slug of its family, numbered per family."""
	s = re.sub(r'[^a-z0-9]+', '-', family_heading.lower()).strip('-')
	# numbers continue the family's old ids too: `tooling/process #10` -> the next Process row is `process #11`
	n = max([id_parts(r['id'])[1] for r in rows if id_parts(r['id'])[0].split('/')[-1] == s] + [0])
	return '%s #%d' % (s, n + 1)


def cell(text):
	return (text or '').replace('|', '\\|').replace('\n', ' ').strip()


def validate(rows):
	"""[(line, id, message)] schema problems."""
	errs = []
	ids = Counter(r['id'] for r in rows)
	old_nums = Counter((id_parts(r['id'])[0].split('/')[-1], id_parts(r['id'])[1]) for r in rows)
	fam_cat = {}
	for r in rows:
		where = (r.get('_line', 0), r.get('id', ''))
		pre, num, _ = id_parts(r.get('id'))
		if '/' not in pre and old_nums[(pre, num)] > 1:
			errs.append(where + ('number %d is already used by an old `.../%s` id (D17: numbers continue)' % (num, pre),))
		if not ID_RE.match(r.get('id', '')):
			errs.append(where + ('id is not `family #n`',))
		if ids[r['id']] > 1:
			errs.append(where + ('id on %d rows' % ids[r['id']],))
		if r.get('status') not in STATUS_ORDER:
			errs.append(where + ('status %r not in the legend' % r.get('status'),))
		if not VERSION_RE.match(r.get('version', '')):
			errs.append(where + ('version %r is not empty, X.Y.Z, X.Y.Z+ or a lower-case key' % r.get('version'),))
		if r.get('priority', '') not in PRIORITIES:
			errs.append(where + ('priority %r not high / normal / low' % r.get('priority'),))
		if not CATEGORY_RE.match(r.get('category', '')):
			errs.append(where + ('category %r is not a lower-case file-name stem' % r.get('category'),))
		if r.get('family'):
			if r['category'] == ARCHIVE_CATEGORY:
				errs.append(where + ('a row with a family is not in category archive',))
			cat = fam_cat.setdefault(r['family'], r.get('category'))
			if cat != r.get('category'):
				errs.append(where + ('family %r is in category %r and %r' % (r['family'], cat, r.get('category')),))
		if r.get('plan') and not all((FW / p.split()[0]).exists() for p in r['plan'].split(',') if p.strip()):
			errs.append(where + ('plan %r: no such file in feature_writeup/' % r['plan'],))
	for a, b in zip(rows, rows[1:]):
		if file_key(b) < file_key(a):
			errs.append((b.get('_line', 0), b.get('id', ''),
						 'row out of order (category, status rank, then id); any todo.py edit writes the file sorted'))
			break
	return errs
