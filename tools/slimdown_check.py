#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Acceptance checks of the process slim-down (feature_writeup/todo/prompt_process_slimdown.md).

Usage: python3 tools/slimdown_check.py rules|todo|plans|textures
  rules  CLAUDE.md length, every link in CLAUDE.md resolves, every agent note is linked from the table of contents
         (feature_writeup/agent_notes/README.md), and no skill or agent file names a CLAUDE.md section that is gone.
  todo   session 2: todo.csv holds every row of todo/rows_old/*.csv once with every field unchanged and `category` =
         the old file name; no tool, skill, agent, hook or CLAUDE.md still names a removed file or generator; no
         `generated:status_index` block is left; a todo.py round trip (add, set, log, move, lint) on a scratch copy;
         check_all has no status_index step.
  plans  session 3: every `plan` field of todo.csv resolves; no plan_*.md left in feature_writeup/ is on the closed list
         (todo/slimdown_plans.csv); each moved plan is in its folder, gone from the old place and byte-identical to
         the hash taken before the move; old_plans_need_execute/README.md lists every file of its folder; the scratch
         queue (.qb rows, scratch_queue.md, its rendering) is gone. Prints the count of broken relative links inside the
         moved plans (not fixed by rule).
  textures  session 4: `texture_provenance.py --commits` passes; the ledger lists every own texture on disk; the
         backlog (own textures with no sources.csv row that are not pixel copies) is empty apart from
         texture_sources/source_unknown.csv, whose files exist and have no row; every backfill row names a source that
         exists on disk; every check in testing/user_checks.md carries a TODO row id or a link that resolves, and no
         run result; CLAUDE.md "Done means" points at texture_sources.md; the scratch-test skill has no queue-row steps.
Exit 0 when every check passes, 1 otherwise.
"""
import re
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
CLAUDE = ROOT / 'CLAUDE.md'
NOTES = ROOT / 'feature_writeup' / 'agent_notes'
TOC = NOTES / 'README.md'
MAX_CLAUDE_LINES = 120
LINK = re.compile(r'\[[^\]]*\]\(([^)\s]+)\)')


def slug(text):
	text = re.sub(r'[`*_]', '', text.strip().lower())
	return re.sub(r'\s+', '-', re.sub(r'[^\w\s-]', '', text))


def links(path):
	"""(line number, target) of every relative markdown link in a file."""
	out = []
	for n, line in enumerate(path.read_text(encoding='utf-8').splitlines(), 1):
		for target in LINK.findall(line):
			if not re.match(r'[a-z]+:', target):
				out.append((n, target))
	return out


def resolve(src, target):
	"""(path, anchor) of a relative link, or None when the file is missing."""
	file_part, _, anchor = target.partition('#')
	path = (src.parent / file_part).resolve() if file_part else src.resolve()
	return (path, anchor) if path.exists() else None


def anchors(path):
	return {slug(m.group(1)) for m in re.finditer(r'^#+\s+(.*)$', path.read_text(encoding='utf-8'), re.M)}


def claude_sections():
	"""Headings and bold labels of CLAUDE.md, lower case: the names other files may cite."""
	text = CLAUDE.read_text(encoding='utf-8')
	names = {m.group(1).strip().lower() for m in re.finditer(r'^#+\s+(.*)$', text, re.M)}
	names |= {m.group(1).strip(' .').lower() for m in re.finditer(r'\*\*([^*]+)\*\*', text)}
	return names


def check_rules():
	errors = []
	lines = CLAUDE.read_text(encoding='utf-8').splitlines()
	if len(lines) > MAX_CLAUDE_LINES:
		errors.append('CLAUDE.md has %d lines (limit %d)' % (len(lines), MAX_CLAUDE_LINES))
	for src in (CLAUDE, TOC):
		for n, target in links(src):
			hit = resolve(src, target)
			if hit is None:
				errors.append('%s:%d: link does not resolve: %s' % (src.relative_to(ROOT), n, target))
			elif hit[1] and hit[0].suffix == '.md' and hit[1] not in anchors(hit[0]):
				errors.append('%s:%d: anchor not found: %s' % (src.relative_to(ROOT), n, target))
	if not any(resolve(CLAUDE, t) and resolve(CLAUDE, t)[0] == TOC.resolve() for _, t in links(CLAUDE)):
		errors.append('CLAUDE.md does not link the table of contents %s' % TOC.relative_to(ROOT))
	linked = {resolve(TOC, t)[0] for _, t in links(TOC) if resolve(TOC, t)}
	for note in sorted(NOTES.glob('*.md')):
		if note.name != 'README.md' and note.resolve() not in linked:
			errors.append('note not reachable from the table of contents: %s' % note.relative_to(ROOT))
	sections = claude_sections()
	cite = re.compile(r'CLAUDE\.md[^"\n]{0,3}"([^"]+)"|CLAUDE\.md#([\w-]+)')
	claude_anchors = anchors(CLAUDE)
	for md in sorted((ROOT / '.claude').rglob('*.md')):
		for n, line in enumerate(md.read_text(encoding='utf-8').splitlines(), 1):
			for name, anchor in cite.findall(line):
				if name and name.strip(' .').lower() not in sections:
					errors.append('%s:%d: cites a CLAUDE.md section that is gone: "%s"' % (md.relative_to(ROOT), n, name))
				if anchor and anchor not in claude_anchors:
					errors.append('%s:%d: CLAUDE.md anchor not found: #%s' % (md.relative_to(ROOT), n, anchor))
			for target in LINK.findall(line):
				if 'CLAUDE.md' in target or 'agent_notes/README.md' in target:
					if resolve(md, target) is None:
						errors.append('%s:%d: link does not resolve: %s' % (md.relative_to(ROOT), n, target))
	print('rules: CLAUDE.md %d lines, %d notes, %d linked from the table of contents'
		% (len(lines), len(list(NOTES.glob('*.md'))) - 1, len(linked)))
	return errors


TODO = ROOT / 'feature_writeup' / 'todo'
REMOVED_RE = re.compile(r'status_index|features\.csv|status/features|feature_status|todo/rows(?!_old)\b|\bTODO\.md'
						r'|todo_migrate|status_seed|status_normalise_todo|migrate_tsv_csv')
READER_GLOBS = [('tools', ('*.py', '*.sh')), ('.claude', ('*',))]


def check_todo():
	sys.path.insert(0, str(ROOT / 'tools'))
	import table_io
	import todo_rows
	errors = []
	old = []
	for p in sorted((TODO / 'rows_old').glob('*.csv')):
		for d in table_io.read_dicts(p):
			d['_cat'] = p.stem
			old.append(d)
	new = todo_rows.load()
	ids = [r['id'] for r in new]
	dup = sorted({i for i in ids if ids.count(i) > 1})
	if dup:
		errors.append('ids on more than one row: %s' % ', '.join(dup[:10]))
	if len(old) != len(new):
		errors.append('row count: %d in rows_old, %d in todo.csv' % (len(old), len(new)))
	by_id = {r['id']: r for r in new}
	diff = 0
	for o in old:
		n = by_id.get(o['id'])
		if n is None:
			errors.append('row %s (%s.csv) missing from todo.csv' % (o['id'], o['_cat']))
			continue
		bad = [c for c in todo_rows.COLS if c != 'category' and o.get(c, '') != n.get(c, '')]
		if n.get('category') != o['_cat']:
			bad.append('category')
		if bad:
			diff += 1
			if diff <= 10:
				errors.append('row %s: fields differ: %s' % (o['id'], ', '.join(bad)))
	# order: the merge kept each old file's order, files in name order
	if [r['id'] for r in new] != [o['id'] for o in old]:
		errors.append('todo.csv order is not the old files in name order, each in its own order')
	print('todo: %d rows in rows_old (%d files), %d in todo.csv, %d unique ids, %d rows with a changed field'
		  % (len(old), len(list((TODO / 'rows_old').glob('*.csv'))), len(new), len(set(ids)), diff))

	readers = []
	files = [ROOT / 'CLAUDE.md', ROOT / '.claude' / 'settings.json']
	for top, pats in READER_GLOBS:
		for pat in pats:
			files += [f for f in (ROOT / top).rglob(pat) if f.is_file()]
	for f in sorted(set(files)):
		rel = str(f.relative_to(ROOT))
		if rel == 'tools/slimdown_check.py' or '/batches/' in rel or '__pycache__' in rel:
			continue
		for n, line in enumerate(f.read_text(encoding='utf-8', errors='replace').splitlines(), 1):
			if REMOVED_RE.search(line):
				readers.append('%s:%d: %s' % (rel, n, REMOVED_RE.search(line).group(0)))
	errors += ['still names a removed file or tool: ' + r for r in readers]
	gone = [p for p in ('feature_writeup/todo/TODO.md', 'feature_writeup/status/features.csv', 'tools/status_index.py',
						'tools/feature_status.py', 'feature_writeup/todo/rows') if (ROOT / p).exists()]
	errors += ['not removed: ' + p for p in gone]
	r = subprocess.run(['git', 'grep', '-l', '-e', '^<!-- generated:status_index begin', '--', '*.md'], cwd=ROOT,
					   capture_output=True, text=True)
	errors += ['generated:status_index block left: ' + l for l in r.stdout.split()]
	print('todo: %d files scanned for readers of removed files, %d hit(s)' % (len(set(files)), len(readers)))

	errors += round_trip()
	r = subprocess.run([sys.executable, 'tools/check_all.py', '--list'], cwd=ROOT, capture_output=True, text=True)
	if r.returncode != 0 or re.search(r'^status_index\b', r.stdout, re.M):
		errors.append('check_all --list failed or still lists status_index')
	return errors


def round_trip():
	"""add, set, log, move, families, lint on a scratch copy of todo.csv."""
	errs = []
	tmp = Path(tempfile.mkdtemp(prefix='slimdown_todo_'))
	try:
		copy = tmp / 'todo.csv'
		shutil.copy(TODO / 'todo.csv', copy)

		def run(*a):
			r = subprocess.run([sys.executable, 'tools/todo.py', *a, '--file', str(copy)], cwd=ROOT,
							   capture_output=True, text=True)
			return r.returncode, (r.stdout + r.stderr).strip()
		import todo_rows
		rows = todo_rows.load(copy)
		fam = next(r['family'] for r in rows if r.get('family'))
		other = next(r['family'] for r in rows if r.get('family') and r.get('category') != todo_rows.families(rows)[fam])
		rc, out = run('add', '--family', fam, '--change', 'slimdown round trip probe', '--tests', 'none')
		m = re.match(r'added (.+ #\d+) ', out)
		if rc or not m:
			return ['round trip: add failed: %s' % out]
		rid = m.group(1)
		steps = [('set',) + tuple(rid.split()) + ('status=In Progress', 'priority=low'),
				 ('log',) + tuple(rid.split()) + ('probe log entry',),
				 ('move',) + tuple(rid.split()) + ('--family', other)]
		for s in steps:
			rc, out = run(*s)
			if rc:
				errs.append('round trip: %s failed: %s' % (s[0], out))
		rc, out = run('add', '--family', 'Slimdown Probe Family', '--change', 'new family probe')
		if rc == 0:
			errs.append('round trip: add of a new family without --category was accepted')
		rc, out = run('add', '--family', 'Slimdown Probe Family', '--category', 'tooling', '--change', 'new family probe')
		if rc:
			errs.append('round trip: add of a new family with --category failed: %s' % out)
		rc, out = run('lint')
		if rc:
			errs.append('round trip: lint failed: %s' % out.splitlines()[-1])
		after = {r['id']: r for r in todo_rows.load(copy)}
		r = after.get(rid, {})
		want = {'status': 'In Progress', 'priority': 'low', 'family': other,
				'category': todo_rows.families(rows)[other]}
		if any(r.get(k) != v for k, v in want.items()) or 'probe log entry' not in r.get('log', ''):
			errs.append('round trip: row %s ended as %s' % (rid, {k: r.get(k) for k in list(want) + ['log']}))
		if len(after) != len(rows) + 2:
			errs.append('round trip: %d rows after two adds to %d' % (len(after), len(rows)))
		untouched = [i for i, o in ((x['id'], x) for x in rows) if any(after[i].get(c) != o.get(c) for c in todo_rows.COLS)]
		if untouched:
			errs.append('round trip: other rows changed: %s' % ', '.join(untouched[:5]))
		print('todo: round trip on a scratch copy (add %s, set, log, move, new family, lint): %s'
			  % (rid, 'OK' if not errs else 'FAIL'))
	finally:
		shutil.rmtree(tmp, ignore_errors=True)
	return errs


def check_plans():
	import csv
	import hashlib
	fw = ROOT / 'feature_writeup'
	errs = []
	with open(fw / 'todo' / 'todo.csv', newline='', encoding='utf-8') as fh:
		rows = list(csv.DictReader(fh))
	for r in rows:
		for part in (x.strip() for x in r.get('plan', '').split(',') if x.strip()):
			if not (fw / part.split()[0]).is_file():
				errs.append('todo.csv %s: plan %r does not resolve' % (r['id'], part))
	with open(fw / 'todo' / 'slimdown_plans.csv', newline='', encoding='utf-8') as fh:
		placed = list(csv.DictReader(fh))
	closed = {p['plan'] for p in placed if p['placement'] == 'plans_archive'}
	for f in sorted(fw.glob('plan_*.md')):
		if f.name in closed:
			errs.append('feature_writeup/%s is on the closed list but was not archived' % f.name)
	moved = 0
	for p in placed:
		where = fw / p['plan'] if p['placement'] == 'kept' else fw / p['placement'] / p['plan']
		if not where.is_file():
			errs.append('%s: missing at %s' % (p['plan'], where.relative_to(ROOT)))
			continue
		if p['placement'] != 'kept':
			moved += 1
			if (fw / p['plan']).exists():
				errs.append('%s: still at the old place too' % p['plan'])
		if hashlib.sha1(where.read_bytes()).hexdigest() != p['sha1']:
			errs.append('%s: content changed (hash differs from before the move)' % p['plan'])
	old = fw / 'old_plans_need_execute'
	listed = set(re.findall(r'^\| \[([^\]]+)\]\(', (old / 'README.md').read_text(encoding='utf-8'), re.M))
	files = {f.name for f in old.iterdir() if f.name != 'README.md'}
	for f in sorted(files - listed):
		errs.append('old_plans_need_execute/%s is not listed in its README' % f)
	for f in sorted(listed - files):
		errs.append('old_plans_need_execute/README.md lists %s, which is not in the folder' % f)
	qb = list((fw / 'testing').rglob('*.qb'))
	if qb:
		errs.append('%d .qb rows files left under feature_writeup/testing/' % len(qb))
	for gone in ('testing/scratch_queue.md', 'testing/scratch_queue_archive.md', 'testing/rows'):
		if (fw / gone).exists():
			errs.append('feature_writeup/%s still exists' % gone)
	pat = re.compile(r"qrows\.py render|render_rows\(|'queue_rows'")
	for f in [ROOT / 'CLAUDE.md'] + sorted((ROOT / '.claude').rglob('*.md')) + sorted((ROOT / 'tools').glob('*.py')) + \
			sorted((ROOT / 'tools' / 'scratch_query').glob('q*.py')):
		if f.name == 'slimdown_check.py':
			continue
		for n, line in enumerate(f.read_text(encoding='utf-8', errors='replace').splitlines(), 1):
			if pat.search(line) and 'removed' not in line and 'went with' not in line:
				errs.append('%s:%d still names the queue rendering' % (f.relative_to(ROOT), n))
	broken = 0
	for p in placed:
		if p['placement'] == 'kept':
			continue
		src = fw / p['placement'] / p['plan']
		if src.is_file():
			broken += sum(1 for _, t in links(src) if not t.startswith('#') and resolve(src, t) is None)
	print('plans: %d moved (%d archived), %d kept; %d broken relative links inside moved plans (not fixed by rule)'
		  % (moved, len(closed), len(placed) - moved, broken))
	return errs


def source_exists(label):
	import io
	import zipfile
	parts = label.split('!')
	if len(parts) == 1:
		return (ROOT / label).is_file()
	try:
		z = zipfile.ZipFile(ROOT / parts[0])
		for inner in parts[1:-1]:
			z = zipfile.ZipFile(io.BytesIO(z.read(inner)))
		z.getinfo(parts[-1])
		return True
	except (KeyError, zipfile.BadZipFile, OSError):
		return False


def check_textures():
	import csv
	import fnmatch
	sys.path.insert(0, str(ROOT / 'tools'))
	import table_io
	import texture_provenance as tp
	errs = []
	r = subprocess.run([sys.executable, 'tools/texture_provenance.py', '--commits'], cwd=ROOT, capture_output=True,
					   text=True)
	if r.returncode:
		errs.append('texture_provenance.py --commits: ' + r.stdout.strip().splitlines()[-1])
	ledger = table_io.read(tp.LEDGER)[2]
	on_disk = {str(p.relative_to(ROOT)) for base in ('development', 'kubejs/assets')
			   for p in (ROOT / base).glob('**/textures/**/*.png') if tp.own_texture(str(p.relative_to(ROOT)))}
	in_ledger = {x[0] for x in ledger}
	if on_disk != in_ledger:
		errs.append('ledger.csv is stale (%d on disk not in it, %d in it not on disk): run texture_provenance.py --write'
					% (len(on_disk - in_ledger), len(in_ledger - on_disk)))
	src = tp.load_sources()
	open_, listed = tp.backlog(ledger, src)
	for x in open_:
		errs.append('backlog: %s has no sources.csv row and is not listed in source_unknown.csv' % x[0])
	for p in sorted(tp.unknown_list()):
		if not (ROOT / p).is_file():
			errs.append('source_unknown.csv: %s does not exist' % p)
		elif tp.covered(p, src):
			errs.append('source_unknown.csv: %s now has a sources.csv row; drop it from the list' % p)
	backfill = [x for x in src if x[6].startswith('backfill 2026-12-01')]
	for x in backfill:
		if not x[2] or not source_exists(x[2]):
			errs.append('sources.csv backfill row %s: source %r not found on disk' % (x[0], x[2]))
		if not any(fnmatch.fnmatch(p, x[0]) for p in on_disk):
			errs.append('sources.csv backfill row %s matches no texture' % x[0])
	with open(ROOT / 'feature_writeup' / 'todo' / 'todo.csv', newline='', encoding='utf-8') as fh:
		ids = {row['id'] for row in csv.DictReader(fh)}
	uc = ROOT / 'feature_writeup' / 'testing' / 'user_checks.md'
	n = 0
	for ln, line in enumerate(uc.read_text(encoding='utf-8').splitlines(), 1):
		if not line.startswith('- **'):
			continue
		n += 1
		ref = line.rsplit(' | ', 1)[-1] if ' | ' in line else ''
		m = re.fullmatch(r'`([^`]+)`', ref.strip())
		lm = LINK.fullmatch(ref.strip())
		if m:
			if m.group(1) not in ids:
				errs.append('user_checks.md:%d row id %s is not in todo.csv' % (ln, m.group(1)))
		elif lm:
			if resolve(uc, lm.group(1)) is None:
				errs.append('user_checks.md:%d link %s does not resolve' % (ln, lm.group(1)))
		else:
			errs.append('user_checks.md:%d has no row id or writeup link at the end' % ln)
		if re.search(r'\b(PASSED|FAILED) 20\d\d-', line):
			errs.append('user_checks.md:%d holds a run result' % ln)
	for _, t in links(uc):
		if not t.startswith('#') and resolve(uc, t) is None:
			errs.append('user_checks.md: link %s does not resolve' % t)
	claude = CLAUDE.read_text(encoding='utf-8')
	done = claude[claude.find('## Done means'):]
	if 'texture_sources.md' not in done:
		errs.append('CLAUDE.md "Done means" has no pointer to texture_sources.md')
	skill = (ROOT / '.claude' / 'skills' / 'scratch-test' / 'SKILL.md').read_text(encoding='utf-8')
	for pat in ('Part A: queue', 'testing/rows/<CODE>.qb', 'qrun.py plan', 'Index it.'):
		if pat in skill:
			errs.append('scratch-test skill still has the queue-row step %r' % pat)
	print('textures: %d backfill rows, backlog %d open, %d source not found; user_checks.md %d checks'
		  % (len(backfill), len(open_), len(listed), n))
	return errs


def main(argv):
	checks = {'rules': check_rules, 'todo': check_todo, 'plans': check_plans, 'textures': check_textures}
	if len(argv) != 2 or argv[1] not in checks:
		print(__doc__.strip())
		return 2
	errors = checks[argv[1]]()
	for e in errors:
		print('FAIL ' + e)
	print('%s: %s' % (argv[1], 'FAIL (%d)' % len(errors) if errors else 'OK'))
	return 1 if errors else 0


if __name__ == '__main__':
	sys.exit(main(sys.argv))
