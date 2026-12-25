#!/usr/bin/env python3
"""CSV tables of the pack's tools (plan_process_overhaul.md P3.3, owner ruling D14: CSV is the default format).

Format: UTF-8, `\\n` line ends, Python `csv` dialect (comma, double quotes only where needed). Optional leading comment
lines start with `#` and are kept on write; the first non-comment line is the header.

  read(path)                  -> (comments, header, rows as lists, padded to the header length)
  read_dicts(path)            -> [dict] keyed by header, each with '_line' (1-based file line)
  write(path, header, rows, comments=())
  append(path, header, row)   adds one row; writes the header first when the file is new or empty
  locked(path)                context manager: one process at a time between read and write of a shared table
                              (several sessions edit todo.csv, sources.csv, installed.csv, RUNNER.md at once;
                              process #15). An flock on the file's folder, so no lock file is left behind and a
                              killed process frees it. Reentrant inside one process
  replace_text(path, text)    whole-file write through a temp file and a rename: a reader never sees half a file
"""
import contextlib
import csv
import fcntl
import io
import os
import sys
import tempfile
import time
from pathlib import Path

LOCK_WAIT_S = 60
_held = {}


@contextlib.contextmanager
def locked(path, wait=LOCK_WAIT_S):
	folder = str(Path(path).resolve().parent)
	if folder in _held:
		_held[folder] += 1
		try:
			yield
		finally:
			_held[folder] -= 1
		return
	os.makedirs(folder, exist_ok=True)
	fd = os.open(folder, os.O_RDONLY)
	try:
		end = time.monotonic() + wait
		while True:
			try:
				fcntl.flock(fd, fcntl.LOCK_EX | fcntl.LOCK_NB)
				break
			except BlockingIOError:
				if time.monotonic() > end:
					sys.exit('%s: another process has held the lock for %d s; nothing written' % (path, wait))
				time.sleep(0.05)
		_held[folder] = 1
		try:
			yield
		finally:
			del _held[folder]
	finally:
		os.close(fd)


def replace_text(path, text):
	p = Path(path).resolve()
	p.parent.mkdir(parents=True, exist_ok=True)
	fd, tmp = tempfile.mkstemp(prefix='.' + p.name + '.', dir=p.parent)
	try:
		with os.fdopen(fd, 'w', encoding='utf-8', newline='') as f:
			f.write(text)
		os.chmod(tmp, p.stat().st_mode & 0o777 if p.exists() else 0o664)
		os.replace(tmp, p)
	except BaseException:
		if os.path.exists(tmp):
			os.unlink(tmp)
		raise


def _parse(path):
	p = Path(path)
	if not p.exists():
		return [], [], [], []
	lines = p.read_text(encoding='utf-8').split('\n')
	comments = []
	while lines and lines[0].startswith('#'):
		comments.append(lines.pop(0))
	rdr = csv.reader(io.StringIO('\n'.join(lines)))
	header, rows, nums = [], [], []
	start = 1
	for r in rdr:
		line, start = start + len(comments), rdr.line_num + 1
		if not header:
			header = r
			continue
		if not r or (len(r) == 1 and not r[0]):
			continue
		rows.append(r + [''] * (len(header) - len(r)))
		nums.append(line)
	return comments, header, rows, nums


def read(path):
	comments, header, rows, _ = _parse(path)
	return comments, header, rows


def read_dicts(path):
	_, header, rows, nums = _parse(path)
	out = []
	for r, n in zip(rows, nums):
		d = dict(zip(header, r))
		d['_line'] = n
		out.append(d)
	return out


def dumps(header, rows, comments=()):
	buf = io.StringIO()
	for c in comments:
		buf.write(c.rstrip('\n') + '\n')
	w = csv.writer(buf, lineterminator='\n')
	w.writerow(header)
	for r in rows:
		w.writerow(['' if v is None else v for v in r])
	return buf.getvalue()


def write(path, header, rows, comments=()):
	replace_text(path, dumps(header, rows, comments))


def append(path, header, row):
	p = Path(path)
	with locked(p), open(p, 'a', encoding='utf-8', newline='') as f:
		new = p.stat().st_size == 0
		w = csv.writer(f, lineterminator='\n')
		if new:
			w.writerow(header)
		w.writerow(row)
