#!/usr/bin/env python3
"""Scratch run planner (plan_process_overhaul.md P2.2, P2.3): which queue rows a run needs, from what changed.

Row state (every row of feature_writeup/testing/rows/*.qb, metadata after section defaults):
  current      last result PASS, every jar of the row unchanged since (the stamp the verdict file recorded, or, for
               results from before jar pinning, no install / rebuild of the jar after the PASS day), sources unchanged
  jar-changed  last PASS, but a jar of the row changed since, and the row's code changed too or is not mapped (no
               @code / @@code)
  jar-only     last PASS, a jar of the row changed since, but none of the row's mapped code did: left out in verify mode
  code-changed last PASS, jars unchanged, but mapped code outside development/ (scripts, datapack files) changed after
               the PASS day; code under development/ reaches a test only through a new jar
  stale        last PASS, jars unchanged, but a source changed after the row was reviewed (qrowlint.py): the row text
               is rewritten before it runs again
  rewritten    last PASS, jars and sources unchanged, but the row text was rewritten (@reviewed after the PASS day):
               it needs a rerun, the old PASS is history; low priority (owner ruling 2026-11-16), left out of the
               default plan, added by --rewritten or --all
  failed       last result not PASS (FAIL, BATCH-FAULT, CRASH, LOOK, ...)
  never        no result in any run doc or verdict file
  draft        no runnable steps yet (@draft); owner rows (@owner true) go to the playtest list instead
A PASSed row whose text was rewritten later (@reviewed after the PASS day) is rewritten, not stale: the PASS was for the
old text, but nothing it tests changed, so it waits for --rewritten. A source change after the review still makes it stale.

Jar change: the jar in mods/ (client_mods/ for client rows) has a different build stamp than the run recorded, or,
without a recorded stamp, its last jar_archive/installed.csv row (else its file time) is after the PASS day.

Mapped code changed: a file under a path of the row's code (markdown aside) differs in content (git diff, uncommitted
edits included) from what the last PASS tested, or the path no longer exists. Tested content: for a file built into an
own jar, the commit of that jar's recorded stamp; otherwise (live scripts and configs, or no stamp) the commit at the
PASS time (the verdict's end time, else the start of the PASS day). Each path is compared against its own jar.

Accepted rows: `qrun.py accept` records a passed row a reviewer judged unaffected by the changes since its PASS
(feature_writeup/testing/rows/_accepted.csv: id, time, the own jar stamps installed then, reason). The planner then
compares the row's jars and code against that point instead of the PASS: a later result still wins.

Code keys (check mode only): a code entry PATH#KEY,KEY counts a change under PATH only when a changed line contains one of
the KEYs (a config key, tag name, lang key prefix): for shared files where most edits are other features'. --verify and
--full count every change under PATH.

Check mode (--check) also ignores the central files of tools/scratch_query/central_files.csv (dicts, shared helpers,
mixin lists, config and entry classes, build files: edited by most work, so they re-plan nearly every row), except the
ones a row lists in @owns / @@owns (the central files the rows test directly). A row whose code changed only in
central files, or only in lines naming none of an entry's KEYs, is central-only: planned by --verify and --full, left out by --check.

    qrun.py plan [--check | --verify | --full] [--jars a,b] [--all] [--never] [--failed] [--rewritten] [--tier T1,T2]
                 [--code MELT,..] [--client] [--json]
        --verify (default): T1 rows of every changed own jar plus the T2 rows in state jar-changed, code-changed or stale;
        --check: as --verify, without the central-only rows (the less strict mode);
        --full: those plus the jar-only rows (every passed row not yet run on the current jar);
        rewritten rows are left out; --jars: treat these jars as changed (a planned rebuild); --never / --failed /
        --rewritten add those rows; --all: every runnable row, rewritten ones included (only when the owner asks).
        Prints one qrun command per rows file, section and phase in run order (qrows.PHASES, scratch-test skill step 6:
        priority, server, longwait, worldgen, client, long; longwait = a long row cited in the queue column of a
        Testing TODO row), the drafts that need steps first, the stale rows that need
        rewriting first, a count of the rewritten rows left out, and a time estimate.
    qrun.py accept ID ... [--from FILE] --reason TEXT
                                  record passed rows as reviewed on the jars installed now (a row whose latest result
                                  is not PASS is refused); FILE: ids, one per line or space-separated
    qrun.py plan --release        T3: T3 rows, T1 of every own jar, the owner playtest list (see playtest)
    qrun.py playtest [--out FILE] the owner playtest checklist: @owner rows and client rows nobody automates
    qrun.py states [--code C]     per rows file: counts by state
    qrun.py archive [--apply]     sections whose rows are all current (P2.5); --apply marks them @@archived, then
                                  status_index.py moves them to scratch_queue_archive.md with their verdict history;
                                  archived sections with a row no longer current lose @@archived (back to the queue)
    qrun.py never [--out FILE]    never-run rows per section (runnable / draft / client), for the owner (P2.5)
"""
import collections
import json
import os
import re
import sys
import time
from functools import lru_cache
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent))
import jarstamp  # noqa: E402
import qrows  # noqa: E402
import qrowlint  # noqa: E402

ROOT = qrows.ROOT
LEDGER = ROOT / 'jar_archive/installed.csv'


def _day_end(day):
	try:
		return time.mktime(time.strptime(day[:10], '%Y-%m-%d')) + 86400
	except ValueError:
		return 0


def jar_state():
	"""{own jar key (lowercase mod id): {'id' (stamp, or sha1:<12> unstamped, as qpin.py pins), 'changed' (epoch),
    'name', 'side'}} for mods/ and client_mods/."""
	import qpin
	ledger = {}
	if LEDGER.exists():
		sys.path.insert(0, str(ROOT / 'tools'))
		import table_io
		for c in table_io.read(LEDGER)[2]:
			if len(c) >= 6 and c[5] in ('installed', 'on-exit'):
				try:
					ledger[c[1]] = time.mktime(time.strptime(c[0], '%Y-%m-%dT%H:%M:%S'))
				except ValueError:
					pass
	out = {}
	for folder, side in (('mods', 'server'), ('client_mods', 'client')):
		d = ROOT / folder
		for j in sorted(d.glob('*.jar')) if d.is_dir() else ():
			info = qpin.own_info(j)
			if not info:
				continue
			t = ledger.get(j.name) or j.stat().st_mtime
			prev = out.get(info[0])
			if not prev or t > prev['changed']:
				out[info[0]] = {'id': info[1], 'changed': t, 'name': j.name, 'side': side}
	return out


def history():
	"""row id -> newest (day, run, word, stamps or None)."""
	import status_index
	runs = status_index.read_runs()
	out = {}
	when = {}
	for rid, run in runs.items():
		for row, word in run['results'].items():
			cur = out.get(row)
			t = run.get('times', {}).get(row, '')
			# same day: the row's later verdict wins (a rerun in another run), not the dict order
			if not cur or run['date'] > cur[0] or (run['date'] == cur[0] and t > when.get(row, '')):
				out[row] = (run['date'], rid, word, None)
				when[row] = t
	# verdict files written since jar pinning (P2.4) carry the stamps of the jars the run used
	vroot = ROOT / 'perf/runs'
	for p in vroot.glob('*/**/verdicts/*.json'):
		try:
			d = json.loads(p.read_text())
		except (OSError, ValueError):
			continue
		if not d.get('stamps'):
			continue
		row = d.get('id') or p.stem
		day = (d.get('ended_at') or d.get('started') or '')[:10]
		cur = out.get(row)
		try:
			ended = time.mktime(time.strptime((d.get('ended_at') or '')[:19], '%Y-%m-%d %H:%M:%S'))
		except ValueError:
			ended = 0
		# same day: the later verdict wins (a rerun after a batch-fault fix), not the glob order
		if not cur or day > cur[0] or (day == cur[0] and ended >= (cur[4] if len(cur) > 4 else 0)):
			out[row] = (day, p.relative_to(vroot).parts[0], (d.get('verdict') or d.get('result') or '').upper(),
						d['stamps'], ended)
	for a in accepted():
		cur = out.get(a['id'])
		if cur and cur[2] == 'PASS' and a['epoch'] > _pass_epoch(cur):
			out[a['id']] = (a['at'][:10], 'accepted', 'PASS', a['stamps'], a['epoch'])
	return out


ACCEPT_COLS = ['id', 'accepted_at', 'stamps', 'reason']


def accepted_file():
	return qrows.ROWS / '_accepted.csv'


def accepted():
	"""[{id, at, epoch, stamps, reason}] from _accepted.csv; the newest entry per id."""
	import csv
	f = accepted_file()
	if not f.exists():
		return []
	got = {}
	with open(f, newline='', encoding='utf-8') as fh:
		for r in csv.DictReader(fh):
			try:
				ep = time.mktime(time.strptime(r['accepted_at'], '%Y-%m-%d %H:%M:%S'))
				st = json.loads(r['stamps'])
			except (ValueError, KeyError):
				continue
			if r['id'] not in got or ep >= got[r['id']]['epoch']:
				got[r['id']] = {'id': r['id'], 'at': r['accepted_at'], 'epoch': ep, 'stamps': st, 'reason': r.get('reason', '')}
	return list(got.values())


def accept(argv):
	import csv
	opt = lambda k: argv[argv.index(k) + 1] if k in argv else None  # noqa: E731
	reason = opt('--reason')
	if not reason:
		print('accept: --reason TEXT is required (who reviewed, why the changes do not affect the rows)', file=sys.stderr)
		return 2
	skip = {i for k in ('--reason', '--from') if k in argv for i in (argv.index(k), argv.index(k) + 1)}
	ids = [a for i, a in enumerate(argv) if i not in skip and not a.startswith('--')]
	if opt('--from'):
		ids += Path(opt('--from')).read_text().split()
	ids = list(dict.fromkeys(ids))
	hist = history()
	stamps = {j: v['id'] for j, v in jar_state().items()}
	now = time.strftime('%Y-%m-%d %H:%M:%S')
	ok = [i for i in ids if hist.get(i) and hist[i][2] == 'PASS']
	bad = [i for i in ids if i not in ok]
	f = accepted_file()
	new = not f.exists()
	with open(f, 'a', newline='', encoding='utf-8') as fh:
		w = csv.writer(fh)
		if new:
			w.writerow(ACCEPT_COLS)
		for i in ok:
			w.writerow([i, now, json.dumps(stamps, sort_keys=True), reason])
	print('accept: %d row(s) recorded in %s%s' % (len(ok), os.path.relpath(f, ROOT), '' if not bad else
		'; refused (latest result not PASS, or unknown): ' + ', '.join(bad)))
	return 1 if bad else 0


def jars_of(meta):
	return [j.lower() for j in (meta.get('jars') or '').split()]


def code_jars(paths):
	"""Own jars (mod ids, lowercase) built from the development/ projects among the paths (a member: its bundle)."""
	out = []
	for src in paths:
		parts = src.partition('#')[0].split('/')
		props = ROOT / 'development' / parts[1] / 'gradle.properties' if parts[0] == 'development' and len(parts) > 1 else None
		if props and props.is_file():
			p = jarstamp._props(props)
			if p.get('bundled_in') or p.get('mod_id'):
				out.append((p.get('bundled_in') or p['mod_id']).lower())
	return out


def _git(*args):
	import subprocess
	return subprocess.run(['git', *args], cwd=ROOT, capture_output=True, text=True).stdout


@lru_cache(maxsize=None)
def _commit_ok(sha):
	return bool(sha) and _git('cat-file', '-t', sha).strip() == 'commit'


@lru_cache(maxsize=None)
def _commit_at(epoch):
	"""The HEAD-line commit at the epoch (the tree a run saw), or '' before history."""
	return _git('rev-list', '-1', '--before=@%d' % int(epoch), 'HEAD').strip()


@lru_cache(maxsize=None)
def _diff_files(commit):
	"""Files whose content differs between the commit and the working tree (commits and uncommitted edits)."""
	return frozenset(l for l in _git('diff', '--name-only', '--no-renames', commit).split('\n') if l)


@lru_cache(maxsize=None)
def _diff_sorted(commit):
	"""_diff_files(commit) sorted once, for prefix lookups by bisect (one git diff per commit, never per path)."""
	return tuple(sorted(_diff_files(commit)))


def under(sorted_paths, src):
	"""The paths of a sorted tuple equal to src or below it (src/...), in order, found by bisect."""
	import bisect
	s = src.rstrip('/')
	i = bisect.bisect_left(sorted_paths, s)
	while i < len(sorted_paths) and sorted_paths[i].startswith(s):
		f = sorted_paths[i]
		if f == s or f.startswith(s + '/'):
			yield f
		i += 1


def _pass_epoch(last):
	"""When the row passed: the verdict's end time, else the start of the PASS day."""
	if len(last) > 4 and last[4]:
		return last[4]
	return _day_end(last[0]) - 86400


@lru_cache(maxsize=None)
def jar_of_path(src):
	"""The own jar a code path is built into (development/<project>, Common's kubejs helpers), else None (live files
    the run read from the instance: kubejs scripts, configs)."""
	src = src.partition('#')[0]
	if src.startswith(('kubejs/data/creativecommon/', 'kubejs/assets/creativecommon/')):
		return 'creativecommon'
	got = code_jars([src])
	return got[0] if got else None


def tested_commit(last, src):
	"""The commit whose content of src the row's last PASS tested: the git sha of the recorded stamp of the jar that
    holds src, else the commit at the PASS time."""
	jar = jar_of_path(src)
	m = re.search(r'\+([0-9a-f]{7,40})', str((last[3] or {}).get(jar) or '')) if jar and last[3] else None
	if m and _commit_ok(m.group(1)):
		return m.group(1)
	return _commit_at(_pass_epoch(last))


CENTRAL = HERE / 'central_files.csv'


def _glob_re(pat):
	"""A path glob as a regex: ** spans directories, * and ? stay inside one."""
	out, i = '', 0
	while i < len(pat):
		if pat.startswith('**', i):
			out, i = out + '.*', i + 2
		elif pat[i] == '*':
			out, i = out + '[^/]*', i + 1
		elif pat[i] == '?':
			out, i = out + '[^/]', i + 1
		else:
			out, i = out + re.escape(pat[i]), i + 1
	return re.compile(out + '$')


@lru_cache(maxsize=1)
def central_patterns():
	import csv
	if not CENTRAL.exists():
		return ()
	with open(CENTRAL, newline='', encoding='utf-8') as fh:
		return tuple(_glob_re(r['pattern'].strip()) for r in csv.DictReader(fh) if r.get('pattern', '').strip())


def is_central(path):
	return any(p.match(path) for p in central_patterns())


def code_changes(paths, last, central=False, owns=()):
	"""Per path, a file under it whose content differs from what the row's last PASS tested (tested_commit; markdown
    such as port notes is not code), and the paths that no longer exist. central: leave out central files
    (central_files.csv) other than the ones under a path in owns."""
	keep = tuple(o.partition('#')[0].rstrip('/') for o in owns)
	out = []
	for entry in paths:
		src, _, keys = entry.partition('#')
		keys = [k for k in keys.split(',') if k] if central else []
		if not (ROOT / src).exists():
			out.append(src + ' (gone)')
			continue
		base = tested_commit(last, src)
		if not base:
			out.append(src + ' (no commit before the PASS)')
			continue
		for f in under(_diff_sorted(base), src):
			if f.endswith('.md'):
				continue
			if central and is_central(f) and not any(f == o or f.startswith(o + '/') for o in keep):
				continue
			if keys and not any(k in l for l in _changed_lines(base, f) for k in keys):
				continue
			out.append(f)
			break
	return out


@lru_cache(maxsize=None)
def _changed_lines(commit, path):
	"""The added and removed lines of a file since the commit (whitespace ignored)."""
	d = _git('diff', '-U0', '-w', commit, '--', path)
	return tuple(l[1:] for l in d.split('\n') if l[:1] in '+-' and not l.startswith(('+++', '---')))


def row_states(changed_jars=(), check=False):
	"""[{file, code, sec, row, meta, state, why, last}]; check: central files do not count (central-only)"""
	jars = jar_state()
	hist = history()
	forced = {j.lower() for j in changed_jars}
	out = []
	for p in qrows.all_files():
		f = qrows.load(p)
		for sec in f['sections']:
			for kind, r in sec['items']:
				if kind != 'row':
					continue
				m = qrows.effective(sec, r)
				last = hist.get(r['id'])
				x = {'file': p, 'code': f['code'], 'sec': sec, 'row': r, 'meta': m, 'last': last, 'why': ''}
				if m.get('superseded'):
					x['state'] = 'superseded'
				elif m.get('owner') == 'true':
					x['state'] = 'owner'
				elif not qrows.runnable(r):
					x['state'] = 'draft'
				elif not last:
					x['state'] = 'never'
				elif last[2] != 'PASS':
					x['state'], x['why'] = 'failed', '%s in %s (%s)' % (last[2], last[1], last[0])
				else:
					code = (m.get('code') or '').split()
					# a rebuild of a jar that owns mapped code counts even when @jars does not name it
					watched = list(dict.fromkeys(jars_of(m) + code_jars(code)))
					moved = []
					for j in watched:
						js = jars.get(j)
						if j in forced:
							moved.append(j + ' (--jars)')
						elif not js:
							continue
						elif last[3] is not None:
							if last[3].get(j) != js['id']:
								moved.append('%s %s -> %s' % (j, last[3].get(j), js['id']))
						elif js['changed'] > _day_end(last[0]):
							moved.append('%s installed %s' % (j, time.strftime('%Y-%m-%d', time.localtime(js['changed']))))
					stale, rewritten = [], ''
					day = qrowlint.reviewed(sec, r)
					for src in (m.get('sources') or '').split():
						hit = qrowlint.changed_after(src, max(day, last[0]))
						if hit:
							stale.append(hit[1])
					if day and day > last[0]:
						# the row text was rewritten (@reviewed) after its last PASS: that PASS was for the old text
						rewritten = 'row rewritten %s, after its last PASS (%s)' % (day, last[0])
					forced_here = bool(forced & set(watched))
					outside = [c for c in code if not c.startswith('development/')]
					owns = (m.get('owns') or '').split()
					if moved:
						x['state'], x['why'] = 'jar-changed', ', '.join(moved)
						if code and not forced_here:
							hit = code_changes(code, last)
							if not hit:
								x['state'] = 'jar-only'
							elif check and not code_changes(code, last, True, owns):
								x['state'] = 'central-only'
								x['why'] += ', only central files changed: ' + ', '.join(hit)
							else:
								x['why'] += ', code changed: ' + ', '.join(code_changes(code, last, check, owns) or hit)
					elif code_changes(outside, last, check, owns):
						x['state'] = 'code-changed'
						x['why'] = 'code changed: ' + ', '.join(code_changes(outside, last, check, owns))
					elif stale:
						x['state'], x['why'] = 'stale', 'source changed: ' + ', '.join(stale + ([rewritten] if rewritten else []))
					elif rewritten:
						x['state'], x['why'] = 'rewritten', rewritten
					else:
						x['state'] = 'current'
					x['stale'] = stale
				out.append(x)
	return out


def estimate(selected):
	"""(lo, hi) seconds for the selected rows (qlint's per-row estimate)."""
	import qlint
	import qrun
	by_file = collections.defaultdict(set)
	for x in selected:
		by_file[x['file']].add(x['row']['id'])
	lo = hi = 0.0
	for p, ids in by_file.items():
		for r in qrun.parse(str(p), errors=[]):
			if r['id'] in ids:
				a, b = qlint._est(r)
				lo += a
				hi += b
	return lo, hi


TODO_ROWS = ROOT / 'feature_writeup/todo/rows'


def waited_ids():
	"""Queue row ids cited in the queue column of a TODO row in Testing (a built change waiting on its test)."""
	import csv
	import re
	out = set()
	for f in sorted(TODO_ROWS.glob('*.csv')):
		if f.name == 'archive.csv':
			continue
		with open(f, newline='', encoding='utf-8') as fh:
			for r in csv.DictReader(fh):
				if r.get('status') == 'Testing':
					out.update(re.findall(r'\b[SC]Q-[A-Za-z0-9]+-[A-Za-z0-9]+\b', r.get('queue') or ''))
	return out


def phase_of(x, waited):
	ph = x['meta'].get('phase') or 'server'
	return 'longwait' if ph == 'long' and x['row']['id'] in waited else ph


def plan(argv):
	opt = lambda k: argv[argv.index(k) + 1] if k in argv else None  # noqa: E731
	forced = (opt('--jars') or '').split(',') if '--jars' in argv else []
	forced = [j for j in forced if j]
	tiers = set((opt('--tier') or '').split(',')) - {''}
	codes = set((opt('--code') or '').split(',')) - {''}
	release = '--release' in argv
	full = '--full' in argv
	check = '--check' in argv
	if full + check + ('--verify' in argv) > 1:
		print('plan: --check, --verify and --full exclude each other', file=sys.stderr)
		return 2
	states = row_states(forced, check)
	jars = jar_state()
	# jars that changed: forced, or any jar some PASSed row of it saw change
	changed = {j.lower() for j in forced}
	for x in states:
		if x['state'] in ('jar-changed', 'jar-only', 'central-only'):
			changed.update(j for j in jars_of(x['meta']) if any(w.startswith(j + ' ') for w in x['why'].split(', ')))
	sel, drafts, stale, owner = [], [], [], []
	for x in states:
		m, st = x['meta'], x['state']
		if codes and x['code'] not in codes:
			continue
		if tiers and m['tier'] not in tiers:
			continue
		if '--client' not in argv and m.get('client') == 'true' and not release:
			continue
		want = False
		if '--all' in argv:
			want = st not in ('owner',)
		elif release:
			want = m['tier'] in ('T1', 'T3')
		else:
			if m['tier'] == 'T1':
				want = bool(set(jars_of(m)) & changed) and st not in ('current', 'rewritten')
			elif st in ('jar-changed', 'code-changed', 'stale') or full and st == 'jar-only':
				want = True
			if '--never' in argv and (st == 'never' or st == 'draft' and not x['last']):
				want = True
			if '--failed' in argv and st == 'failed':
				want = True
			if '--rewritten' in argv and st == 'rewritten':
				want = True
		if st == 'owner':
			owner.append(x)
			continue
		if st == 'superseded':
			continue
		if not want:
			continue
		if st == 'draft':
			drafts.append(x)
		elif st == 'stale':
			stale.append(x)
			sel.append(x)
		else:
			sel.append(x)
	waited = waited_ids()
	order = {ph: i for i, ph in enumerate(qrows.PHASES)}
	for x in sel + drafts:
		x['phase'] = phase_of(x, waited)
	sel.sort(key=lambda x: order.get(x['phase'], len(order)))   # stable: file and section order inside a phase
	if '--json' in argv:
		print(json.dumps([{'id': x['row']['id'], 'file': os.path.relpath(x['file'], ROOT), 'section': x['sec']['key'],
						   'state': x['state'], 'why': x['why'], 'tier': x['meta']['tier'], 'phase': x['phase'],
						   'client': x['meta'].get('client') == 'true'} for x in sel + drafts], indent=1))
		return 0
	print('mode: %s' % ('full' if full else 'check' if check else 'verify'))
	print('changed jars: %s' % (', '.join(sorted(changed)) or 'none'))
	lo, hi = estimate(sel)
	print('planned: %d rows (%s), about %d to %d min; %d drafts need steps first; %d owner rows (playtest)' % (
		len(sel), ', '.join('%s %d' % kv for kv in sorted(collections.Counter(x['state'] for x in sel).items())),
		lo // 60, hi // 60, len(drafts), len(owner)))
	groups = collections.OrderedDict()
	for x in sel:
		k = (x['phase'], x['file'], x['sec']['key'], x['meta'].get('client') == 'true')
		groups.setdefault(k, []).append(x)
	last = None
	for (ph, p, key, client), xs in groups.items():
		if ph != last:
			n = sum(len(v) for k, v in groups.items() if k[0] == ph)
			lo_, hi_ = estimate(sum((v for k, v in groups.items() if k[0] == ph), []))
			print('phase %s: %d rows, about %d to %d min' % (ph, n, lo_ // 60, hi_ // 60))
			last = ph
		rel = os.path.relpath(p, ROOT)
		ids = ','.join(x['row']['id'] for x in xs)
		grp = sorted({x['meta'].get('group', '').split(',')[0].strip() for x in xs})
		print('  %s section %d (%d rows, group %s, %s):' % (rel, key, len(xs), '/'.join(grp) or '-',
														 'client' if client else 'server'))
		print('    qrun.py %s OUT %s RES --rows %s' % ('client' if client else 'run', rel, ids))
	if stale:
		print('rewrite before running (sources changed after the row was reviewed; set @reviewed after):')
		for x in stale[:40]:
			print('  %s (%s): %s' % (x['row']['id'], x['file'].name, x['why']))
		if len(stale) > 40:
			print('  ... %d more (--json for all)' % (len(stale) - 40))
	if drafts:
		print('drafts (write the steps into the .qb once, then they run like any row):')
		for x in drafts[:40]:
			print('  %s (%s section %d)' % (x['row']['id'], x['file'].name, x['sec']['key']))
		if len(drafts) > 40:
			print('  ... %d more (--json for all)' % (len(drafts) - 40))
	left = [x for x in states if x['state'] == 'rewritten' and x not in sel and (not codes or x['code'] in codes)]
	if left:
		print('%d rewritten rows left out (passed before the rewrite; low priority): --rewritten adds them' % len(left))
	picked = {x['row']['id'] for x in sel}
	skipped = [x for x in states if x['state'] == 'jar-only' and x['row']['id'] not in picked
			   and (not codes or x['code'] in codes)]
	if skipped:
		print('%d jar-only rows left out (new jar, mapped code unchanged): --full adds them' % len(skipped))
	cen = [x for x in states if x['state'] == 'central-only' and (not codes or x['code'] in codes)]
	if cen:
		print('%d central-only rows left out (only central files or unkeyed lines changed): --verify adds them' % len(cen))
	unmapped = sum(1 for x in sel if x['state'] == 'jar-changed' and not x['meta'].get('code'))
	if unmapped:
		print('%d planned jar-changed rows have no @@code, so any new build plans them' % unmapped)
	if release:
		print('owner playtest list: qrun.py playtest')
	return 0


def playtest(argv):
	"""Owner rows (@owner true) as a markdown checklist. Client rows are not on it: agents run them with their own
    server and client (owner ruling 2026-11-16)."""
	states = row_states()
	xs = [x for x in states if x['state'] == 'owner']
	lines = ['# Owner playtest checklist', '',
			 'Generated by `python3 tools/scratch_query/qrun.py playtest` on %s from feature_writeup/testing/rows/: '
			 'rows marked @owner (design feel only the owner judges). %d rows.' % (time.strftime('%Y-%m-%d'), len(xs)), '']
	by = collections.OrderedDict()
	for x in xs:
		by.setdefault(x['sec']['meta'].get('title', x['code']), []).append(x)
	for title, rows in by.items():
		lines += ['## ' + title, '']
		for x in rows:
			m = x['meta']
			lines.append('- [ ] **%s** %s. Pass: %s' % (x['row']['id'], m.get('commands', ''), m.get('pass', '')))
		lines.append('')
	text = '\n'.join(lines)
	out = argv[argv.index('--out') + 1] if '--out' in argv else None
	if out:
		Path(out).write_text(text)
		print('playtest: %d rows -> %s' % (len(xs), out))
	else:
		print(text)
	return 0


def states_cmd(argv):
	codes = set(argv[argv.index('--code') + 1].split(',')) if '--code' in argv else None
	per = collections.defaultdict(collections.Counter)
	for x in row_states():
		if codes and x['code'] not in codes:
			continue
		per[x['code']][x['state']] += 1
	cols = ('current', 'jar-changed', 'jar-only', 'central-only', 'code-changed', 'stale', 'rewritten', 'failed', 'never', 'draft', 'owner', 'superseded')
	print('%-10s ' % 'code' + ' '.join('%12s' % c for c in cols))
	tot = collections.Counter()
	for code in sorted(per):
		tot.update(per[code])
		print('%-10s ' % code + ' '.join('%12d' % per[code][c] for c in cols))
	print('%-10s ' % 'total' + ' '.join('%12d' % tot[c] for c in cols))
	return 0


def archive(argv):
	"""P2.5: sections whose rows (superseded ones aside) are all current get @@archived (with --apply)."""
	by = collections.OrderedDict()
	for x in row_states():
		by.setdefault((x['file'], x['sec']['key']), []).append(x)
	elig, back = [], []
	for (p, key), xs in by.items():
		live = [x for x in xs if x['state'] != 'superseded']
		cur = live and all(x['state'] == 'current' for x in live)
		if cur and not xs[0]['sec']['meta'].get('archived'):
			elig.append((p, key, len(live)))
		elif not cur and xs[0]['sec']['meta'].get('archived'):
			back.append((p, key, sum(1 for x in live if x['state'] != 'current')))
	for p, key, n in back:
		print('  back to the queue: %s section %d (%d rows no longer current)' % (os.path.relpath(p, ROOT), key, n))
	for p, key, n in elig:
		print('  %s section %d (%d rows current)' % (os.path.relpath(p, ROOT), key, n))
	print('archive: %d section(s) eligible%s' % (len(elig), '' if '--apply' in argv or not elig else
												 '; --apply marks them @@archived'))
	if '--apply' in argv and (elig or back):
		day = time.strftime('%Y-%m-%d')
		for p in sorted({e[0] for e in elig + back}):
			f = qrows.load(p)
			keys = {k for q, k, _ in elig if q == p}
			unkeys = {k for q, k, _ in back if q == p}
			for sec in f['sections']:
				if sec['key'] in keys:
					sec['meta']['archived'] = day
				if sec['key'] in unkeys:
					sec['meta'].pop('archived', None)
			hdr = [l for l in p.read_text().split('\n')[:3] if l.startswith('#')]
			qrows.write_qb(p, f['code'], f['sections'], hdr)
		print('marked; run python3 tools/status_index.py to move them to scratch_queue_archive.md')
	return 0


def never(argv):
	"""P2.5 item 3: never-run rows per section, runnable or draft, as a markdown list for the owner."""
	by = collections.OrderedDict()
	for x in row_states():
		if x['state'] in ('never', 'draft') and not (x['state'] == 'draft' and x['last']):
			by.setdefault((x['file'], x['sec']['key']), []).append(x)
	tot = collections.Counter()
	lines = ['| Rows file | Section | Never run, runnable | Never run, draft | Client | First rows |', '|---|---|---|---|---|---|']
	for (p, key), xs in by.items():
		c = collections.Counter(x['state'] for x in xs)
		cl = sum(1 for x in xs if x['meta'].get('client') == 'true')
		tot.update(c)
		tot['client'] += cl
		title = xs[0]['sec']['meta'].get('title', '')[:70].replace('|', '/')
		lines.append('| %s | %d: %s | %d | %d | %d | %s |' % (p.name, key, title, c['never'], c['draft'], cl,
															', '.join(x['row']['id'] for x in xs[:3])))
	lines.append('')
	lines.append('Total: %d never-run rows with steps, %d drafts (no steps yet), %d of them client rows.' % (
		tot['never'], tot['draft'], tot['client']))
	text = '\n'.join(lines)
	out = argv[argv.index('--out') + 1] if '--out' in argv else None
	if out:
		Path(out).write_text(text + '\n')
		print('never: %d sections -> %s' % (len(by), out))
	else:
		print(text)
	return 0


def main(argv):
	if not argv:
		print(__doc__)
		return 2
	cmd, rest = argv[0], argv[1:]
	if cmd == 'plan':
		return plan(rest)
	if cmd == 'playtest':
		return playtest(rest)
	if cmd == 'states':
		return states_cmd(rest)
	if cmd == 'archive':
		return archive(rest)
	if cmd == 'never':
		return never(rest)
	if cmd == 'accept':
		return accept(rest)
	print(__doc__)
	return 2


if __name__ == '__main__':
	sys.exit(main(sys.argv[1:]))
