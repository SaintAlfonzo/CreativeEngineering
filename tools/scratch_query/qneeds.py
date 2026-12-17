#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""What a planned row needs from earlier rows of its section (generators-and-tests #32): the drive adds those rows to the
step as setup only, so a rerun of one row does not fail on a capture, bot, marker, forceload or config edit another row
made. Found by tracing; `@needs SQ-X SQ-Y` on the row names what tracing misses.

    needs(rows, want)   rows: the section's rows of one boot, in file order (qrun.parse); want: the planned ids.
                        Returns {setup row id: why}.

A row made for a lint code is picked by asking the linter again: the latest earlier row that makes the finding go away.
"""
import re
import sys
from functools import lru_cache
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import qlint  # noqa: E402
import qprecheck  # noqa: E402
import qrun  # noqa: E402

MAKES = re.compile(r"\bforceload add\b|\btag \S+ add\b|Tags:\[|\bpbot spawn\b")
EDIT = re.compile(r"qrun\.py\"? toml (\S+) (\"[^\"]*\"|'[^']*'|\S+) (\S+) ")


def _plain(r):
	return [(w.rpartition(":")[2], a) for w, a, _ in r["steps"]]


def _makes(r):
	return any(w == "capture" or (w == "cmd" and MAKES.search(a)) for w, a in _plain(r))


def _findings(sel, rows):
	out = []
	for sev, code, rid, ln, msg in qlint.lint_rows(sel, rows):
		if code in ("marker", "unloaded") or (code == "var" and sev == "E"):
			out.append((rid, code, ln, msg))
	return out


def _bots(r, names):
	"""Bots the row uses before spawning them (a restart removes bots)."""
	alive, miss = set(), []
	for w, a in _plain(r):
		if w == "restart":
			alive = set()
		if w != "cmd":
			continue
		alive.update(re.findall(r"\bpbot spawn (\w+)", a))
		if "pbot spawn" in a:
			continue
		for m in qprecheck.BOT_USE.finditer(a.strip().lstrip("/")):
			b = next(g for g in m.groups() if g)
			if b in names and b not in alive:
				miss.append(b)
	return dict.fromkeys(miss)


def _edits(r):
	return {m.group(3) for w, a in _plain(r) if w in ("edit", "shell") for m in EDIT.finditer(a)}


def needs(rows, want):
	if not hasattr(qrun.probe_map, "cache_info"):
		qrun.probe_map = lru_cache(maxsize=1)(qrun.probe_map)
	pos = {r["id"]: i for i, r in enumerate(rows)}
	by = {r["id"]: r for r in rows}
	names = {b for r in rows for w, a in _plain(r) if w == "cmd" for b in re.findall(r"\bpbot spawn (\w+)", a)}
	got, why = [i for i in want if i in by], {}

	def add(rid, reason):
		if rid in by and rid not in got:
			got.append(rid)
			why[rid] = reason

	def ordered(ids):
		return [by[i] for i in sorted(ids, key=pos.get)]

	dead, done = set(), set()
	while True:
		todo = [i for i in got if i not in done]
		for rid in todo:
			done.add(rid)
			r = by[rid]
			for x in re.split(r"[\s,;]+", r["meta"].get("needs", "")):  # any id shape: PF-43, SQ-ZN-04
				add(x, "@needs of " + rid)
			for b in _bots(r, names):
				hit = next((p["id"] for p in reversed(rows[:pos[rid]]) if any(
					w == "cmd" and re.search(r"\bpbot spawn %s\b" % re.escape(b), a) for w, a in _plain(p))), None)
				if hit:
					add(hit, "bot %s of %s" % (b, rid))
			text = " ".join(a for _, a in _plain(r)) + " " + " ".join(r["meta"].values())
			own = _edits(r)
			for key in {k for p in rows[:pos[rid]] for k in _edits(p)} - own:
				if len(key) > 3 and re.search(r"\b%s\b" % re.escape(key), text):
					add(next(p["id"] for p in reversed(rows[:pos[rid]]) if key in _edits(p)), "config %s of %s" % (key, rid))
		f = next((x for x in _findings(ordered(got), rows) if x not in dead), None)
		if f is None:
			if all(i in done for i in got):
				return why
			continue
		for p in reversed(rows[:pos[f[0]]]):
			if p["id"] in got or not _makes(p):
				continue
			if f not in _findings(ordered(got + [p["id"]]), rows):
				add(p["id"], "%s of %s" % ({"var": "capture", "unloaded": "forceload"}.get(f[1], f[1]), f[0]))
				break
		else:
			dead.add(f)
