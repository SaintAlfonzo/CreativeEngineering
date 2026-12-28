#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Free disk space from scratch and perf test artifacts (skill scratch-test, "Disk space and cleanup").

    qclean.py --old [--apply] [--need GB]   finished, judged, processed data only
    qclean.py --all [--apply] [--need GB]   also unjudged, unprocessed and resumable data
    options: --root DIR (instance, default this checkout), --quiet (totals only)

Without --apply it is a dry run: it prints what it would delete and the space it would free. With --apply it deletes,
then writes perf/cleanup/<YYYY-MM-DD_HHMM>_<mode>.csv (path, category, bytes, reason) and prints free space before
and after. --need GB stops once / has GB free (candidates go in the category order below, oldest first).

Categories, in order (the mode each needs):
  parsed     perf/parsed/<name>/ parse caches. --old: the session boot it came from has ticks.tsv and its report.
             --all: every other cache (unprocessed boots, perf_report caches of perf/recordings or incoming).
  recording  *.jfr and repo/ under perf/sessions/<closed session>/boots/<boot>/. --old: boot processed (ticks.tsv)
             and the session has summary.md. --all: unprocessed boots of closed sessions too.
  srv        perf/runs/<run>/<out>/srv/ contents except logs/, crash-reports/ and top-level files. --old: the step
             (a drive step, or the whole run without a drive) is finished and every row of it judged (no verdict
             LOOK, at least one verdict); srv/perf is kept when no perf session holds that step's recording, and
             srv/kubejs/exported is kept. --all: unjudged steps, steps without verdicts, failed / pending / stopped
             steps of runs that are not live; their row ids are appended to perf/runs/<run>/rerun.txt (a resume needs
             their boot 1 again), and srv/perf and kubejs/exported go too.

Never touched in either mode: anything a live game JVM has as its cwd, the run RUNNER.md names while running, a drive
whose state is running with a live pid, the open perf session (perf/sessions/CURRENT), an OUT dir that a rows file or
a tool in tools/scratch_query names by path, perf/suite, perf/wgp, perf/incoming, perf/recordings, perf/reports,
perf/overall, and every *_res dir, verdict, row log, drive state, plan, list and run doc. Symlinks are unlinked, never
followed.
"""
import argparse
import csv
import datetime
import glob
import json
import os
import re
import shutil
import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
ORDER = ('parsed', 'recording', 'srv')
SRV_KEEP = {'logs', 'crash-reports'}
REF = re.compile(r'perf/runs/([A-Za-z0-9_.-]+)/([A-Za-z0-9_.-]+)')


def size(p):
	"""Bytes removing p would free: each inode once, and a hard-linked file only when all its links are under p
	(a pinned jar hard-linked to mods/ frees nothing)."""
	seen, tot = {}, 0
	stack = [str(p)]
	while stack:
		cur = stack.pop()
		try:
			st = os.lstat(cur)
		except OSError:
			continue
		key = (st.st_dev, st.st_ino)
		if key in seen:
			seen[key][0] += 1
			continue
		seen[key] = [1, 1 if os.path.isdir(cur) else st.st_nlink, st.st_blocks * 512]
		if os.path.isdir(cur) and not os.path.islink(cur):
			try:
				stack.extend(os.path.join(cur, n) for n in os.listdir(cur))
			except OSError:
				pass
	for cnt, nlink, b in seen.values():
		tot += b if cnt >= nlink or nlink == 1 else 0
	return tot


def remove(p):
	p = str(p)
	if os.path.islink(p) or not os.path.isdir(p):
		os.remove(p)
	else:
		shutil.rmtree(p)


def live_cwds():
	"""cwd of every running java process (pids only, never command lines).

	A JVM whose cwd is the instance root (a javac/java logic harness, Gradle) is not a game JVM: game JVMs run in a
	srv/ or client folder. Counting it would hold every path in the instance (r1208fr, 2026-12-08)."""
	out = []
	root = os.path.realpath(str(HERE.parent.parent))
	try:
		pids = subprocess.run(['pgrep', '-x', 'java'], capture_output=True, text=True).stdout.split()
	except OSError:
		pids = []
	for pid in pids:
		try:
			cwd = os.path.realpath(os.readlink('/proc/%s/cwd' % pid).replace(' (deleted)', ''))
			if cwd != root:
				out.append(cwd)
		except OSError:
			pass
	return out


def pid_alive(pid):
	try:
		os.kill(int(pid), 0)
		return True
	except (OSError, TypeError, ValueError):
		return False


class Cleaner:
	def __init__(self, root, mode):
		self.root = Path(root).resolve()
		self.perf = self.root / 'perf'
		self.mode = mode
		self.cands = []  # (category, path, reason, mtime, rerun (run, ids) or None)
		self.held = []  # (path, why) skipped by a protection
		self.cwds = live_cwds()
		self.live_runs = self._live_runs()
		self.refs = self._refs()
		cur = self.perf / 'sessions/CURRENT'
		self.open_session = cur.read_text().strip() if cur.exists() else None

	def _live_runs(self):
		live = set()
		rf = self.root / 'feature_writeup/testing/RUNNER.md'
		if rf.exists():
			t = rf.read_text(errors='replace')
			st = re.search(r'^State:\s*(\S+)', t, re.M)
			run = re.search(r'^Run:\s*(\S+)', t, re.M)
			if st and st.group(1) != 'idle' and run:
				live.add(run.group(1))
		for f in glob.glob(str(self.perf / 'runs/*/drive/state.json')):
			try:
				d = json.load(open(f, encoding='utf8'))
			except (OSError, ValueError):
				continue
			if d.get('status') == 'running' and pid_alive(d.get('pid')):
				live.add(Path(f).parent.parent.name)
		return live

	def _refs(self):
		"""OUT dirs (run, out) that a rows file or a scratch tool reads by path."""
		refs = set()
		files = glob.glob(str(self.root / 'feature_writeup/testing/rows/*.qb'))
		files += [f for f in glob.glob(str(self.root / 'tools/scratch_query/*')) if os.path.isfile(f)]
		for f in files:
			if os.path.basename(f) == 'qclean.py':
				continue
			try:
				t = open(f, encoding='utf8', errors='replace').read()
			except OSError:
				continue
			refs.update(REF.findall(t))
		return refs

	def is_live(self, path):
		rp = os.path.realpath(path)
		return any(c == rp or c.startswith(rp + os.sep) or rp.startswith(c + os.sep) for c in self.cwds)

	def run_live(self, run):
		return any(run == r or r.startswith(run + ' ') or run.startswith(r) for r in self.live_runs)

	def add(self, cat, path, reason, rerun=None):
		try:
			mt = os.lstat(path).st_mtime
		except OSError:
			return
		if self.is_live(path):
			self.held.append((path, 'a live game JVM runs in it'))
			return
		self.cands.append((cat, Path(path), reason, mt, rerun))

	# perf sessions and parse caches
	def sessions(self):
		closed, processed = {}, set()
		for s in sorted(glob.glob(str(self.perf / 'sessions/*/'))):
			name = Path(s).name
			if name == self.open_session:
				self.held.append((s, 'open perf session'))
				continue
			closed[name] = Path(s)
			for b in glob.glob(os.path.join(s, 'boots', '*')):
				if os.path.exists(os.path.join(b, 'ticks.tsv')):
					processed.add('sess_%s_%s' % (name, os.path.basename(b)))
		return closed, processed

	def scan_parsed(self, closed, processed):
		for p in sorted(glob.glob(str(self.perf / 'parsed/*/'))):
			name = Path(p).name
			if self.open_session and name.startswith('sess_%s_' % self.open_session):
				continue
			if name in processed:
				self.add('parsed', p, 'cache of a processed session boot')
			elif self.mode == 'all':
				self.add('parsed', p, 'cache without a processed session boot (--all)')

	def scan_recordings(self, closed):
		for name, s in closed.items():
			summary = (s / 'summary.md').exists()
			for b in sorted(glob.glob(str(s / 'boots/*'))):
				done = os.path.exists(os.path.join(b, 'ticks.tsv'))
				recs = glob.glob(os.path.join(b, '*.jfr')) + glob.glob(os.path.join(b, 'repo'))
				if not recs:
					continue
				if done and summary:
					why = 'recording of a processed boot, session summarized'
				elif self.mode == 'all':
					why = 'recording not processed (--all)'
				else:
					continue
				for r in recs:
					self.add('recording', r, why)

	# run server folders
	def recorded_steps(self):
		"""(run, out) pairs a perf session holds or already processed (boot dirs NN_<run>_<out>)."""
		got = set()
		for b in glob.glob(str(self.perf / 'sessions/*/boots/*')):
			m = re.match(r'\d+_(.+)_(s\d+)$', os.path.basename(b))
			if m and (glob.glob(os.path.join(b, '*.jfr')) or os.path.exists(os.path.join(b, 'ticks.tsv'))):
				got.add((m.group(1), m.group(2)))
		return got

	@staticmethod
	def judged(res_dirs):
		"""'judged' (verdicts, none LOOK), 'open' (a LOOK left), 'none' (no verdicts)."""
		n = 0
		for r in res_dirs:
			for f in glob.glob(os.path.join(r, 'verdicts', '*.json')):
				try:
					v = json.load(open(f, encoding='utf8')).get('verdict')
				except (OSError, ValueError):
					return 'open'
				n += 1
				if v in (None, 'LOOK'):
					return 'open'
		return 'judged' if n else 'none'

	def scan_runs(self):
		recorded = self.recorded_steps()
		for rd in sorted(glob.glob(str(self.perf / 'runs/*/'))):
			run = Path(rd).name
			if self.run_live(run):
				self.held.append((rd, 'live run (RUNNER.md or a running drive)'))
				continue
			outs = sorted(Path(s).parent for s in glob.glob(os.path.join(rd, '*', 'srv')) if os.path.isdir(s))
			if not outs:
				continue
			state, steps = Path(rd) / 'drive/state.json', {}
			if state.exists():
				try:
					for st in json.load(open(state, encoding='utf8')).get('steps', []):
						steps[os.path.basename(str(st.get('out', '')).rstrip('/'))] = st
				except (OSError, ValueError):
					self.held.append((rd, 'drive state unreadable'))
					continue
			run_judged = None
			for out in outs:
				if (run, out.name) in self.refs:
					self.held.append((str(out), 'named by path in a rows file or tool'))
					continue
				st = steps.get(out.name)
				if st is not None:
					finished = st.get('status') == 'done'
					res = [st['res']] if st.get('res') else [str(out) + '_res']
					j = self.judged(res)
					ids = list(st.get('rows') or [])
				else:
					finished = not steps  # an OUT outside the drive plan of a drive run: treat as unfinished
					if run_judged is None:
						run_judged = self.judged(sorted({os.path.dirname(v) for v in glob.glob(os.path.join(rd, '**', 'verdicts'), recursive=True)}))
					j, ids = run_judged, []
				old_ok = finished and j == 'judged'
				if not old_ok and self.mode != 'all':
					continue
				if old_ok:
					why = 'step finished and judged'
				else:
					why = 'step %s, verdicts %s (--all)' % (st.get('status') if st else 'outside a drive', j)
				rerun = (run, ids) if (st is not None and not finished and ids) else None
				keep = set(SRV_KEEP)
				if old_ok:
					keep.add('kubejs/exported')
					if (run, out.name) not in recorded:
						keep.add('perf')
				self.add_srv(out / 'srv', why, keep, rerun)

	def add_srv(self, srv, why, keep, rerun):
		for c in sorted(srv.iterdir()):
			if c.name in keep or (not c.is_dir() and not c.is_symlink()):
				continue
			if c.is_symlink():
				self.add('srv', c, why, rerun)
				rerun = None
				continue
			inner = {k.split('/', 1)[1] for k in keep if k.startswith(c.name + '/')}
			if inner:
				for g in sorted(c.iterdir()):
					if g.name not in inner:
						self.add('srv', g, why, rerun)
						rerun = None
			else:
				self.add('srv', c, why, rerun)
				rerun = None

	def scan(self):
		closed, processed = self.sessions()
		self.scan_parsed(closed, processed)
		self.scan_recordings(closed)
		self.scan_runs()
		self.cands.sort(key=lambda c: (ORDER.index(c[0]), c[3]))
		return self.cands


def free_gb(root):
	return shutil.disk_usage(str(root)).free / 1e9


def main(argv=None):
	ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
	g = ap.add_mutually_exclusive_group(required=True)
	g.add_argument('--old', action='store_true')
	g.add_argument('--all', action='store_true')
	ap.add_argument('--apply', action='store_true')
	ap.add_argument('--need', type=float)
	ap.add_argument('--root', default=str(HERE.parent.parent))
	ap.add_argument('--quiet', action='store_true')
	a = ap.parse_args(argv)
	mode = 'all' if a.all else 'old'
	cl = Cleaner(a.root, mode)
	cands = cl.scan()
	start = free_gb(cl.root)
	rows, totals, reruns = [], {}, {}
	freed, groups = 0, {}
	for cat, p, why, _, rerun in cands:
		if a.need is not None and start + freed / 1e9 >= a.need:
			break
		b = size(p)
		freed += b
		if a.apply:
			try:
				remove(p)
			except OSError as e:
				print('error: %s: %s' % (p, e), file=sys.stderr)
				continue
			if rerun:
				reruns.setdefault(rerun[0], []).extend(rerun[1])
		rows.append((os.path.relpath(p, cl.root), cat, b, why))
		totals[cat] = totals.get(cat, (0, 0))
		totals[cat] = (totals[cat][0] + 1, totals[cat][1] + b)
		shown = p.parent if cat == 'recording' else p
		while cat == 'srv' and shown.name != 'srv' and shown != cl.root:
			shown = shown.parent
		k = (cat, os.path.relpath(shown, cl.root), why)
		groups[k] = groups.get(k, 0) + b
	if not a.quiet:
		for (cat, path, why), b in groups.items():
			print('%s %-9s %8.1f MB  %s  (%s)' % ('rm' if a.apply else '..', cat, b / 1e6, path, why))
	for run, ids in reruns.items():
		lst = cl.perf / 'runs' / run / 'rerun.txt'
		have = set(lst.read_text().split()) if lst.exists() else set()
		new = [i for i in dict.fromkeys(ids) if i not in have]
		if new:
			with open(lst, 'a', encoding='utf8') as fh:
				fh.write(''.join(i + '\n' for i in new))
			print('rerun list %s: +%d ids (steps whose boot data went)' % (os.path.relpath(lst, cl.root), len(new)))
	for p, why in cl.held:
		if not a.quiet:
			print('kept %s (%s)' % (os.path.relpath(p, cl.root), why))
	for cat in ORDER:
		if cat in totals:
			print('%s: %d paths, %.1f GB' % (cat, totals[cat][0], totals[cat][1] / 1e9))
	tot = sum(b for _, _, b, _ in rows)
	if a.apply:
		log = cl.perf / 'cleanup' / ('%s_%s.csv' % (datetime.datetime.now().strftime('%Y-%m-%d_%H%M'), mode))
		log.parent.mkdir(parents=True, exist_ok=True)
		with open(log, 'w', newline='', encoding='utf8') as fh:
			w = csv.writer(fh)
			w.writerow(['path', 'category', 'bytes', 'reason'])
			w.writerows(rows)
		print('qclean --%s: deleted %d paths, %.1f GB; free %.1f -> %.1f GB; list %s' % (
			mode, len(rows), tot / 1e9, start, free_gb(cl.root), os.path.relpath(log, cl.root)))
	else:
		print('qclean --%s (dry run): %d paths, %.1f GB would go; free now %.1f GB; add --apply to delete' % (
			mode, len(rows), tot / 1e9, start))
	return 0


if __name__ == '__main__':
	sys.exit(main())
