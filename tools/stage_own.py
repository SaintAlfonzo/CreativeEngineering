#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Stage only this session's own changes in files that other sessions also left uncommitted.

  stage_own.py snapshot DIR                 save `git diff HEAD` and the HEAD commit as the session's baseline
  stage_own.py rows DIR IDS_FILE            stage todo.csv = HEAD rows, with the rows named in IDS_FILE (one id a
                                            line) taken from the working copy (new ones added, in working order)
  stage_own.py merge DIR FILE [FILE ...]    stage each FILE = HEAD + (working - baseline), by `git merge-file`
                                            (base: the file as it was at the snapshot); a file with no baseline
                                            change is staged whole; a conflict stages nothing and says so

Only the index changes; the working tree is never written. Check with `git diff --cached` before committing.
"""
import csv, io, os, subprocess, sys, tempfile

TODO = 'feature_writeup/todo/todo.csv'


def git(*a, inp=None):
	return subprocess.run(['git', *a], input=inp, capture_output=True, check=True).stdout


def stage_bytes(path, data):
	h = git('hash-object', '-w', '--stdin', inp=data).decode().strip()
	mode = '100755' if os.access(path, os.X_OK) else '100644'
	git('update-index', '--add', '--cacheinfo', '%s,%s,%s' % (mode, h, path))


def show(rev, path):
	try:
		return git('show', '%s:%s' % (rev, path))
	except subprocess.CalledProcessError:
		return b''


def snapshot(d):
	os.makedirs(d, exist_ok=True)
	open(os.path.join(d, 'base_commit'), 'w').write(git('rev-parse', 'HEAD').decode())
	open(os.path.join(d, 'base.diff'), 'wb').write(git('diff', '--binary', 'HEAD'))
	print('snapshot in', d)


def base_version(d, path):
	"""The file as it was at the snapshot: base commit plus that file's part of base.diff."""
	rev = open(os.path.join(d, 'base_commit')).read().strip()
	full = open(os.path.join(d, 'base.diff'), 'rb').read()
	parts = full.split(b'\ndiff --git ')
	mine = [p for i, p in enumerate(parts) if (p if i == 0 else b'diff --git ' + p).startswith(
		('diff --git a/%s b/' % path).encode())]
	orig = show(rev, path)
	if not mine:
		return orig, False
	patch = mine[0] if mine[0].startswith(b'diff --git') else b'diff --git ' + mine[0]
	with tempfile.TemporaryDirectory() as t:
		os.makedirs(os.path.join(t, os.path.dirname(path) or '.'), exist_ok=True)
		open(os.path.join(t, path), 'wb').write(orig)
		subprocess.run(['git', 'apply', '--unsafe-paths', '--directory=', '-'], cwd=t,
			input=patch + b'\n', capture_output=True, check=True)
		return open(os.path.join(t, path), 'rb').read(), True


def merge(d, paths):
	for p in paths:
		base, changed = base_version(d, p)
		work = open(p, 'rb').read() if os.path.exists(p) else b''
		if not changed:
			stage_bytes(p, work)
			print('whole  ', p)
			continue
		head = show('HEAD', p)
		with tempfile.TemporaryDirectory() as t:
			fo, fb, fw = (os.path.join(t, n) for n in ('ours', 'base', 'theirs'))
			open(fo, 'wb').write(head); open(fb, 'wb').write(base); open(fw, 'wb').write(work)
			r = subprocess.run(['git', 'merge-file', '-p', fo, fb, fw], capture_output=True)
		if r.returncode != 0:
			print('CONFLICT', p, '(nothing staged)')
			continue
		stage_bytes(p, r.stdout)
		print('own part', p)


def rows(d, ids_file):
	want = {l.strip() for l in open(ids_file, encoding='utf-8') if l.strip()}
	head = list(csv.reader(io.StringIO(show('HEAD', TODO).decode('utf-8'))))
	work = list(csv.reader(open(TODO, encoding='utf-8', newline='')))
	hrow = {r[0]: r for r in head[1:]}
	out, seen = [work[0]], set()
	for r in work[1:]:
		if r[0] in want:
			out.append(r); seen.add(r[0])
		elif r[0] in hrow:
			out.append(hrow[r[0]]); seen.add(r[0])
	out += [r for r in head[1:] if r[0] not in seen]
	b = io.StringIO()
	csv.writer(b, lineterminator='\n').writerows(out)
	stage_bytes(TODO, b.getvalue().encode('utf-8'))
	print('rows staged:', len(want & {r[0] for r in work[1:]}), 'of', len(want))


if __name__ == '__main__':
	a = sys.argv[1:]
	if not a or a[0] not in ('snapshot', 'rows', 'merge'):
		sys.exit(__doc__)
	{'snapshot': lambda: snapshot(a[1]), 'rows': lambda: rows(a[1], a[2]), 'merge': lambda: merge(a[1], a[2:])}[a[0]]()
