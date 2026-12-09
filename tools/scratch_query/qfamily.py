#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Test families: a tree tag and feature tags on every scratch row (plan_test_families.md, TF-1 to TF-12).

A row's family is one path: side (server / client), then how the row tests (server: data, load, blocks, player,
entities, jarsets, worldgen, nether, end, perf, setup; client: jei, tooltips, world, screens, input, load), then the
domain (food, farming, effects, ...) or, under worldgen, what it checks; Nether and End rows take the method third.
The tree is tools/scratch_query/families.csv; feature -> domain and code -> feature maps are family_maps.csv. Rows
carry `@@family PATH` / `@@feature NAME ...` on the section (or, in a file without sections, before the first row)
and `@family` / `@feature` on a row to override. Features are writeup doc names without .md (raspberry_pie).

    qfamily.py tree [--counts]                          the tree; --counts adds the tagged rows per node
    qfamily.py select [--family P] [--feature F] [--open] [--side server|client] [--out FILE]
                                                        rows across every batch (newest copy of each id; superseded
                                                        left out); P is a path or glob, a path also matches below it
                                                        (server/player matches server/player/food); --open: latest
                                                        result not PASS; prints one qrun line per batch file; --out
                                                        writes the ids, one per line (qrerun.py FILE makes a drive plan)
    qfamily.py suggest BATCH [--rows ID,...] [--fresh]  the family and feature the classifier gives each row, and the
                                                        tag it has; --fresh ignores the tag (after a draft got steps)
    qfamily.py fill BATCH|DIR ... [--apply] [--skip FILE ...] [--out CSV]
                                                        write the suggested @@family / @family and feature tags into
                                                        rows that have none (a section tag when every live row of the
                                                        section gets the same one); existing tags are kept; dry run
                                                        without --apply; --out writes the edits as CSV
    qfamily.py check [BATCH|DIR ...]                    every live row (newest copy) has a known family: exit 1 if not

The lint (qrun.py lint, qlint.py) reports `family` E for a live row with no family or one outside the tree, and
`feature` W for a missing or unknown feature (setup rows need none). A new row: write its tags, or run fill.
"""
import collections
import csv
import fnmatch
import glob
import os
import re
import sys
from functools import lru_cache
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
BATCHES = HERE / 'batches'
TREE = HERE / 'families.csv'
MAPS = HERE / 'family_maps.csv'
sys.path.insert(0, str(HERE))


# ---------------------------------------------------------------- tree and maps

@lru_cache(maxsize=None)
def tree():
	"""{'sides': set, 'branches': {path: children list or [] }, 'domains', 'methods', 'leaves', 'desc': {name: text}}"""
	t = {'sides': set(), 'branches': {}, 'domains': [], 'methods': [], 'leaves': [], 'desc': {}}
	with open(TREE, newline='', encoding='utf-8') as fh:
		for r in csv.DictReader(fh):
			k, name = r['kind'], r['name']
			t['desc'][name] = r['description']
			if k == 'side':
				t['sides'].add(name)
			elif k == 'branch':
				t['branches'][name] = r['children'].split()
			elif k == 'domain':
				t['domains'].append(name)
			elif k == 'method':
				t['methods'].append(name)
			elif k == 'leaf':
				t['leaves'].append(name)
	return t


def children(branch):
	t = tree()
	kids = t['branches'].get(branch)
	if kids is None:
		return None
	if kids == ['domains']:
		return list(t['domains'])
	if kids == ['methods']:
		return list(t['methods'])
	return kids


def valid(path):
	"""'' when PATH is a node of the tree, else the reason."""
	parts = (path or '').strip().split('/')
	t = tree()
	if not parts[0]:
		return 'empty'
	if parts[0] not in t['sides']:
		return 'side %r is not server or client' % parts[0]
	if len(parts) < 2:
		return 'a family needs at least side/branch'
	branch = '/'.join(parts[:2])
	kids = children(branch)
	if kids is None:
		return 'no branch %s in families.csv' % branch
	if len(parts) == 2:
		return '' if not kids else '%s needs a third level: %s' % (branch, ' '.join(kids))
	if len(parts) > 3:
		return 'deeper than three levels'
	return '' if parts[2] in kids else '%s is not under %s (%s)' % (parts[2], branch, ' '.join(kids))


@lru_cache(maxsize=None)
def maps():
	fd, cf = {}, {}
	with open(MAPS, newline='', encoding='utf-8') as fh:
		for r in csv.DictReader(fh):
			(fd if r['kind'] == 'feature_domain' else cf)[r['key']] = r['value']
	return fd, cf


@lru_cache(maxsize=None)
def feature_names():
	"""Writeup doc names a feature tag may use."""
	skip = ('plan_', 'scratch_run', 'README', 'todo', 'user_checks', 'layout', 'changelog_', 'unreleased')
	return frozenset(os.path.basename(p)[:-3] for p in glob.glob(str(ROOT / 'feature_writeup/**/*.md'), recursive=True)
					 if not os.path.basename(p).startswith(skip))


def matches(family, pattern):
	"""A family path matches PATTERN when equal, below it (pattern a path prefix) or fnmatch-equal (globs)."""
	if not pattern:
		return True
	family = family or ''
	if any(c in pattern for c in '*?['):
		return fnmatch.fnmatchcase(family, pattern) or fnmatch.fnmatchcase(family, pattern.rstrip('/') + '/*')
	p = pattern.rstrip('/')
	return family == p or family.startswith(p + '/')


def row_matches(meta, family=None, feature=None):
	"""qrun.parse row meta (section defaults included) against --family / --feature."""
	if meta.get('superseded'):
		return False
	if family and not matches(meta.get('family', ''), family):
		return False
	if feature and feature not in (meta.get('feature') or '').split():
		return False
	return True


# ---------------------------------------------------------------- reading batches

def code_of(rid):
	p = rid.split('-')
	return p[1] if p[0] in ('SQ', 'CQ', 'XQ') and len(p) > 2 else p[0]


def scan(path):
	"""Rows of a batch with section meta merged in: [{id, title, line, steps, meta, sec (title), section, file}]."""
	import qrun
	secmeta, cur = collections.defaultdict(dict), None
	with open(path, errors='replace') as fh:
		for raw in fh:
			if raw.startswith('@@'):
				w, _, rest = raw[2:].strip().partition(' ')
				if w == 'section':
					cur = rest.strip()
				elif w not in ('text', 'table', 'prep'):
					secmeta[cur].setdefault(w, rest.strip())
	out = []
	for r in qrun.parse(str(path), errors=[]):
		sm = secmeta.get(r['section'], {})
		m = {k: v for k, v in sm.items() if k not in ('title', 'family', 'feature')}
		m.update(r['meta'])
		out.append(dict(r, meta=m, sec=sm.get('title', ''), file=str(path)))
	return out


def batch_files(args=()):
	files = []
	for a in args or [str(BATCHES)]:
		files += sorted(glob.glob(os.path.join(a, '**/*.qb'), recursive=True)) if os.path.isdir(a) else [a]
	return files


def newest(files):
	"""{id: row} keeping the copy in the last file given (batch dirs sort by date: r1031 < r1201d < r1208)."""
	out = {}
	for f in files:
		for r in scan(f):
			out[r['id']] = r
	return out


# ---------------------------------------------------------------- classifier

DATA_CMDS = {'cdevtest recipes', 'cdevtest tag', 'cdevtest makes', 'cdevtest uses', 'cdevtest reg', 'cdevtest rdetail',
			 'cdevtest items', 'cdevtest food', 'cdevtest item', 'loot', 'data', 'item', 'give', 'dumpall', 'dumpcompost'}
FARM_W = (r'crop|grow|seed|sapling|bush|vine|farmland|soil|bone ?meal|harvest|plant|compost|\bbees?\b|nest|hops|flower|'
		  r'\btree|leaves|leaf|wheat|berr|\bpot\b|watering|fertil|lattice|stomp')
FOOD_W = (r'recipe|cook|\beat|food|meal|dish|\bjar|\bcans?\b|drink|juice|kettle|stew|soup|bowl|knife|cutting|skewer|'
		  r'plate|serv|feast|hunger|syrup|bread|dough|cheese|jam\b|\bpie\b|keg|wine|brew')
GEAR_W = r'armor|sword|\btools?\b|pitchfork|cleaver|shield|helmet|boots\b|gear|curio|backpack'
MOB_W = r'\bmobs?\b|crow|villager|\bcows?\b|\bpigs?\b|sheep|chicken|spawn|golem|zombie|\bcats?\b|goat|horse|squid'
WG_W = r'structure|locate|census|village|biome|terrain|worldgen|chunk|pregen|\bmeta|geode|earth fill|beard'
SETUP_T = (r'not a (test|queue) row|^setup\b|^gamerules|^area, gamerules|^forceload|^/reload|^bot$|^boot clean|'
		   r'^reboot clean|^restart clean|^boot, bot')
PERF_FEATURES = {'perf', 'perf_stress', 'perf_suite'}


def _cmds(r):
	out = set()
	for w, a, _ in r['steps']:
		if w.rpartition(':')[2] != 'cmd':
			continue
		a = a.lstrip('/')
		m = re.match(r'(cdevtest|pbot) (\S+)', a) or re.match(r'execute .*? run (\S+)', a) or re.match(r'(\S+)', a)
		if m:
			out.add(' '.join(m.groups()))
	return out


def _words(r):
	return {w.rpartition(':')[2] for w, _, _ in r['steps']}


def features_of(r, code_majority=None):
	m = r['meta']
	if m.get('feature'):
		return m['feature'].split()
	text = ' '.join((m.get('sources', ''), r.get('sec', ''), r.get('title', '')))
	names = feature_names()
	got = sorted({x for x in re.findall(r'([a-z0-9_]+)\.md', text) if x in names})
	if got:
		return got
	c = code_of(r['id'])
	if code_majority and code_majority.get(c):
		return [code_majority[c]]
	f = maps()[1].get(c)
	return [f] if f else []


def domain_of(r, feats):
	fd = maps()[0]
	mixed = {'hearth_and_harvest', 'creative_delight', 'creative_split', 'creative_brewing', 'creative_compat',
			 'creative_common', 'creative_worldgen'}
	dm = next((fd[f] for f in feats if f in fd), None)
	if dm and not set(feats) & mixed:
		return dm
	m = r['meta']
	for t in (r.get('title', ''), '%s %s' % (m.get('commands', ''), m.get('pass', '')), r.get('sec', '')):
		t = t.lower()
		for name, rx in (('farming', FARM_W), ('food', FOOD_W), ('gear', GEAR_W), ('mobs', MOB_W), ('worldgen', WG_W)):
			if re.search(rx, t):
				return name
	return dm or 'pack'


def _dimension(r):
	if 'nether' in r['meta'].get('group', '').lower() or re.search(r'the_nether|\bNether\b(?! portal)', r['title']):
		return 'nether'
	if re.search(r"the_end\b|\bEnd\b(?!'s)", r['title']):
		return 'end'
	return ''


def _server_method(r):
	m, cmds, words = r['meta'], _cmds(r), _words(r)
	text = (r['title'] + ' ' + r.get('sec', '')).lower()
	if not any(True for _ in r['steps']):
		return 'worldgen' if re.search(WG_W, text) else 'blocks'
	group = m.get('group', '')
	if cmds & {'chunky', 'locate', 'celocate'} or m.get('phase') == 'worldgen' or \
			(group.startswith('B') and 'nether' not in group.lower()):
		return 'worldgen'
	if m.get('modset') or 'restart' in words or m.get('boot', '1') != '1' or 'edit' in words or \
			re.search(r'old (save|world|jars)|chain|absent|without', r['title'] + ' ' + group):
		return 'jarsets'
	if {c for c in cmds if c.startswith('pbot') and c not in ('pbot spawn', 'pbot remove')} or \
			cmds & {'cdevtest use', 'cdevtest break'}:
		return 'player'
	if cmds & {'summon', 'cdevtest entities', 'cdevtest kill'}:
		return 'entities'
	if cmds & {'setblock', 'fill', 'place', 'cdevtest place', 'cdevtest tickwarp', 'cdevtest randomtick'}:
		return 'blocks'
	if cmds & DATA_CMDS:
		return 'data'
	if any(re.fullmatch(r'z\w+', c) for c in cmds):
		return 'blocks'
	return 'load'


def _client_area(r):
	t = (r['title'] + ' ' + r.get('sec', '')).lower()
	for name, rx in (('jei', r'\bjei\b|recipe page|search'), ('tooltips', r'tooltip|wthit|\bnames?\b|\blang\b|rename'),
					 ('screens', r'screen|\bgui\b|menu|\bhud\b|config|toast|loading|title|what.s new|panorama|\bmap\b'),
					 ('input', r'\bkeys?\b|jump|walk|sneak|elytra|stepstool|movement|slow|speed|swim|climb'),
					 ('load', r'\bboot|\bjoin|mod list|\bloads?\b|\blog\b|launch')):
		if re.search(rx, t):
			return name
	return 'world'


def _worldgen_leaf(r):
	t = (r['title'] + ' ' + r.get('sec', '')).lower()
	if re.search(r'structure|village|census|meta|ruin|house|temple|crypt|castle|locate|earth fill|beard|sunk', t):
		return 'structures'
	if re.search(r'weather|snow|rain|storm|season', t):
		return 'weather'
	if re.search(r'biome|skylands|terrain|noise|ocean', t):
		return 'biomes'
	return 'features'


def suggest(r, code_majority=None, fresh=False):
	"""(family, [features]) for a scanned row; existing tags win unless fresh (the family from the steps alone)."""
	m = r['meta']
	feats = features_of(r, code_majority)
	if m.get('family') and not fresh:
		return m['family'], feats
	client = m.get('client') == 'true' or r['id'].startswith('CQ-')
	dm = domain_of(r, feats)
	if client:
		return 'client/%s/%s' % (_client_area(r), dm), feats
	if re.search(SETUP_T, r['title'], re.I) and len(r['title']) < 90:
		return 'server/setup', feats
	if set(feats) & PERF_FEATURES or maps()[1].get(code_of(r['id'])) in PERF_FEATURES:
		return 'server/perf', feats
	meth, dim = _server_method(r), _dimension(r)
	if dim:
		return 'server/%s/%s' % (dim, meth), feats
	if meth == 'worldgen':
		return 'server/worldgen/' + _worldgen_leaf(r), feats
	return 'server/%s/%s' % (meth, dm), feats


def code_majority(rows):
	"""code -> its most common linked feature, for rows of that code that link none."""
	c = collections.defaultdict(collections.Counter)
	names = feature_names()
	for r in rows:
		text = ' '.join((r['meta'].get('sources', ''), r.get('sec', ''), r.get('title', '')))
		for x in set(re.findall(r'([a-z0-9_]+)\.md', text)) & names:
			c[code_of(r['id'])][x] += 1
	return {k: v.most_common(1)[0][0] for k, v in c.items()}


# ---------------------------------------------------------------- lint

def lint_rows(rows):
	"""qlint findings [(sev, code, id, line, msg)] for qrun.parse rows (meta holds the section tags)."""
	out = []
	names = feature_names()
	for r in rows:
		m = r['meta']
		if m.get('superseded'):
			continue
		fam = (m.get('family') or '').strip()
		if not fam:
			out.append(('E', 'family', r['id'], r['line'], 'no @family / @@family (qfamily.py fill BATCH --apply '
							'writes the suggested one; tree: tools/scratch_query/families.csv)'))
			continue
		why = valid(fam)
		if why:
			out.append(('E', 'family', r['id'], r['line'], 'family %s: %s' % (fam, why)))
		if fam == 'server/setup':
			continue
		feats = (m.get('feature') or '').split()
		if not feats:
			out.append(('W', 'feature', r['id'], r['line'], 'no @feature (a writeup doc name, e.g. raspberry_pie)'))
		for f in feats:
			if f not in names:
				out.append(('W', 'feature', r['id'], r['line'], 'feature %s is no feature_writeup doc' % f))
	return out


# ---------------------------------------------------------------- fill

def plan_fill(path, cm):
	"""Edits for one file: [(after_line, text, kind, target)]; kind section|row, target section key or row id."""
	rows = scan(path)
	edits = []
	with open(path, errors='replace') as fh:
		lines = fh.read().split('\n')
	has_sections = any(l.startswith('@@section') for l in lines)
	sec_has = collections.defaultdict(set)   # section -> tag words set at section level
	sec_line = {}
	cur = None
	for n, l in enumerate(lines, 1):
		if l.startswith('@@section'):
			cur = l.split(' ', 1)[1].strip() if ' ' in l else ''
			sec_line[cur] = n
		elif l.startswith('@@') and cur is not None:
			w = l[2:].split(' ', 1)[0]
			if w in ('family', 'feature'):
				sec_has[cur].add(w)
			if w == 'title':
				sec_line[cur] = n
	by_sec = collections.defaultdict(list)
	for r in rows:
		if r['meta'].get('superseded'):
			continue
		fam, feats = suggest(r, cm)
		by_sec[r['section']].append((r, fam, feats))
	for sec, items in by_sec.items():
		for word, value_of in (('family', lambda x: x[1]), ('feature', lambda x: ' '.join(x[2]))):
			need = [x for x in items if not x[0]['meta'].get(word) and word not in sec_has[sec]]
			if not need:
				continue
			# the section takes the most common value when no row of it is tagged yet; the other rows override it
			top = ''
			if has_sections and sec in sec_line and len(need) == len(items):
				top = collections.Counter(value_of(x) for x in need).most_common(1)[0][0]
				if top:
					edits.append((sec_line[sec], '@@%s %s' % (word, top), 'section', sec))
			for x in need:
				v = value_of(x)
				if v and v != top:
					edits.append((x[0]['line'], '@%s %s' % (word, v), 'row', x[0]['id']))
				elif not v and top and word == 'feature':
					edits.append((x[0]['line'], '@feature', 'row', x[0]['id']))   # no feature: keep the section's off
	return edits


def apply_edits(path, edits):
	with open(path, errors='replace') as fh:
		lines = fh.read().split('\n')
	add = collections.defaultdict(list)
	for after, text, _, _ in edits:
		add[after].append(text)
	out = []
	for n, l in enumerate(lines, 1):
		out.append(l)
		out += sorted(add.get(n, []), key=lambda t: (not t.lstrip('@').startswith('family'), t))
	with open(path, 'w') as fh:
		fh.write('\n'.join(out))


def cmd_fill(argv):
	apply = '--apply' in argv
	skip, outp, args, i = set(), None, [], 0
	while i < len(argv):
		a = argv[i]
		if a == '--skip':
			i += 1
			while i < len(argv) and not argv[i].startswith('--'):
				skip.add(os.path.abspath(argv[i]))
				i += 1
			continue
		if a == '--out':
			outp = argv[i + 1]
			i += 2
			continue
		if not a.startswith('--'):
			args.append(a)
		i += 1
	files = batch_files(args)
	cm = code_majority([r for f in batch_files() for r in scan(f)])
	total, wrote, rec = 0, 0, []
	for f in files:
		edits = plan_fill(f, cm)
		if not edits:
			continue
		rel = os.path.relpath(f, ROOT)
		rec += [(rel, k, t, text) for _, text, k, t in edits]
		total += len(edits)
		if os.path.abspath(f) in skip:
			continue
		if apply:
			apply_edits(f, edits)
			wrote += 1
	if outp:
		with open(outp, 'w', newline='') as fh:
			w = csv.writer(fh, lineterminator='\n')
			w.writerow(('file', 'kind', 'target', 'line'))
			w.writerows(rec)
	print('fill: %d tag lines in %d files%s' % (total, len({x[0] for x in rec}),
											   (', written to %d files' % wrote) if apply else ' (dry run; --apply writes)'))
	return 0


# ---------------------------------------------------------------- select, tree, check

def latest_results():
	"""row id -> newest result word: run docs (qblocks), then verdict files. qplan.history() walks all of perf/runs,
    worlds included (minutes); verdicts sit at perf/runs/RUN/[STEP/]*_res/verdicts/, so only those depths are read."""
	import json
	sys.path.insert(0, str(ROOT / 'tools'))
	import qblocks
	best = {}
	for rid, run in qblocks.read_runs().items():
		for row, word in run['results'].items():
			key = (run['date'], run.get('times', {}).get(row, ''))
			if row not in best or key >= best[row][0]:
				best[row] = (key, word)
	pats = ('perf/runs/*/*_res/verdicts/*.json', 'perf/runs/*/*/*_res/verdicts/*.json')
	for p in (q for pat in pats for q in glob.glob(str(ROOT / pat))):
		try:
			d = json.loads(Path(p).read_text())
		except (OSError, ValueError):
			continue
		row = d.get('id') or Path(p).stem
		when = str(d.get('ended_at') or d.get('started') or '')
		key = (when[:10], when[11:19])
		if row not in best or key >= best[row][0]:
			best[row] = (key, (d.get('verdict') or d.get('result') or '').upper())
	return {k: v[1] for k, v in best.items()}


def cmd_select(argv):
	opt = lambda k: argv[argv.index(k) + 1] if k in argv else None  # noqa: E731
	fam, feat, side = opt('--family'), opt('--feature'), opt('--side')
	rows = newest(batch_files())
	res = latest_results() if '--open' in argv else {}
	picked = []
	for rid, r in rows.items():
		m = r['meta']
		if not row_matches(m, fam, feat):
			continue
		if side and not (m.get('family') or '').startswith(side + '/'):
			continue
		if '--open' in argv and res.get(rid) == 'PASS':
			continue
		picked.append(r)
	by = collections.OrderedDict()
	for r in sorted(picked, key=lambda r: (r['file'], r['line'])):
		by.setdefault(r['file'], []).append(r['id'])
	for f, ids in by.items():
		client = all(rows[i]['meta'].get('family', '').startswith('client/') for i in ids)
		print('qrun.py %s %s %s RES --rows %s' % ('client' if client else 'run', 'GAME' if client else 'OUT',
												  os.path.relpath(f, ROOT), ','.join(ids)))
	print('select: %d rows in %d files' % (len(picked), len(by)))
	if opt('--out'):
		Path(opt('--out')).write_text(''.join(r['id'] + '\n' for r in picked))
	return 0


def cmd_tree(argv):
	t = tree()
	counts = collections.Counter()
	if '--counts' in argv:
		for r in newest(batch_files()).values():
			f = r['meta'].get('family')
			if f and not r['meta'].get('superseded'):
				p = f.split('/')
				for k in range(1, len(p) + 1):
					counts['/'.join(p[:k])] += 1
	for side in sorted(t['sides'], reverse=True):
		print('%s%s' % (side, ('  %d' % counts[side]) if counts else ''))
		for b, kids in t['branches'].items():
			if not b.startswith(side + '/'):
				continue
			print('  %-18s %s%s' % (b.split('/')[1], ('%5d  ' % counts[b]) if counts else '', t['desc'][b]))
			for k in children(b):
				p = b + '/' + k
				if not counts or counts[p]:
					print('    %-16s %s' % (k, ('%5d' % counts[p]) if counts else ''))
	return 0


def cmd_check(argv):
	rows = newest(batch_files([a for a in argv if not a.startswith('--')]))
	bad = []
	for rid, r in rows.items():
		m = r['meta']
		if m.get('superseded'):
			continue
		why = 'no family' if not m.get('family') else valid(m['family'])
		if why:
			bad.append('%s:%d: %s: %s' % (os.path.relpath(r['file'], ROOT), r['line'], rid, why))
	for b in bad[:40]:
		print(b)
	if len(bad) > 40:
		print('... %d more' % (len(bad) - 40))
	print('family check: %d live rows, %d without a valid family' % (
		sum(1 for r in rows.values() if not r['meta'].get('superseded')), len(bad)))
	return 1 if bad else 0


def cmd_suggest(argv):
	opt = lambda k: argv[argv.index(k) + 1] if k in argv else None  # noqa: E731
	only = set(opt('--rows').split(',')) if opt('--rows') else None
	files = [a for a in argv if not a.startswith('--') and a != opt('--rows')]
	cm = code_majority([r for f in batch_files() for r in scan(f)])
	for f in files:
		for r in scan(f):
			if (only and r['id'] not in only) or r['meta'].get('superseded'):
				continue
			fam, feats = suggest(r, cm, '--fresh' in argv)
			print('%s\t%s\t%s\t(tagged: %s)' % (r['id'], fam, ' '.join(feats), r['meta'].get('family', '-')))
	return 0


def main(argv):
	if not argv or argv[0] not in ('tree', 'select', 'suggest', 'fill', 'check'):
		sys.exit(__doc__)
	return {'tree': cmd_tree, 'select': cmd_select, 'suggest': cmd_suggest, 'fill': cmd_fill,
			'check': cmd_check}[argv[0]](argv[1:])


if __name__ == '__main__':
	sys.exit(main(sys.argv[1:]))
