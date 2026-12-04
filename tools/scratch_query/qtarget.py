#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Where a test seed has the biome or structure a row needs (generators-and-tests #35), so rows do not search for it.

    qtarget.py need [BATCH_DIR]        targets the rows name (locate commands and @target), with their dimension
    qtarget.py census OUT [ID ...]     asks the running normal-world server OUT for each one not in the seed's list yet
                                       (or for the IDs given) and writes targets/<seed>.csv
    qtarget.py get SEED ID             the stored place

A row with `@target ID` gets {TX} and {TZ} (blocks) and {TDIM}, and that chunk force-loaded, before its first step; with
no stored place it ends INCONCLUSIVE at once. Biomes and structures both work; ID is looked up as the rows write it.
"""
import csv
import re
import sys
import time
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
STORE = HERE / "targets"
HEAD = ["id", "kind", "dim", "x", "z", "found"]
LOCATE = re.compile(r"(?:execute in (\S+) .*?)?\blocate (biome|structure) (#?[a-z0-9_.-]+:[a-z0-9_./-]+)")
REPLY = re.compile(r"The nearest (\S+)(?: \([^)]*\))? is at \[(-?\d+), [^,]+, (-?\d+)\]")
MISS = re.compile(r"Could not find (?!parent)|There is no (?:structure|biome)|Can't find element|Unknown or incomplete|Incorrect argument")


def seed_of(out):
	p = Path(out) / "srv/server.properties"
	m = re.search(r"^level-seed=(.+)$", p.read_text(), re.M) if p.exists() else None
	return m.group(1).strip() if m else ""


def load(seed):
	p = STORE / f"{seed}.csv"
	return {r["id"]: r for r in csv.DictReader(p.open())} if p.exists() else {}


def save(seed, rows):
	STORE.mkdir(exist_ok=True)
	with (STORE / f"{seed}.csv").open("w", newline="") as f:
		w = csv.DictWriter(f, HEAD, lineterminator="\n")
		w.writeheader()
		w.writerows(rows[k] for k in sorted(rows))


def find(seed, tid):
	"""(x, z, dim) or None."""
	r = load(seed).get(tid)
	return (int(r["x"]), int(r["z"]), r["dim"]) if r and r["found"] == "yes" else None


def need(root=None):
	"""{id: (kind, dim)}; the dimension is the one a row's own `execute in` names, else the overworld."""
	out = {}
	for p in sorted(x for d in ([Path(root)] if root else (HERE / "batches").glob("r12*")) for x in d.rglob("*.qb")):   # r12*: the live rows
		for line in p.read_text(errors="replace").splitlines():
			if line.startswith("> "):
				for dim, kind, tid in LOCATE.findall(line):
					old = out.get(tid)
					if old is None or (dim and old[1] == "minecraft:overworld"):
						out[tid] = (kind, dim or "minecraft:overworld")
			m = re.match(r"@target (\S+)(?: (biome|structure))?(?: (\S+:\S+))?", line)
			if m:
				out.setdefault(m.group(1), (m.group(2) or "structure", m.group(3) or "minecraft:overworld"))
	return out


def census(out, ids, cap=200):
	import qrun
	seed = seed_of(out)
	if not seed:
		sys.exit("no level-seed in server.properties")
	srv, rows, want = qrun.Server(out), load(seed), need()
	todo = ids or [t for t in want if t not in rows]
	print(f"seed {seed}: {len(todo)} to find", flush=True)
	for i, tid in enumerate(todo, 1):
		kind, dim = want.get(tid, ("structure", "minecraft:overworld"))
		off, t0, got, missed, told = srv.log.size(), time.time(), None, False, False
		srv.cmd(f"execute in {dim} positioned 0 80 0 run locate {kind} {tid}")
		while time.time() - t0 < cap and not got and not missed:
			time.sleep(0.5)
			new = srv.log.since(off)
			got = next((m for m in map(REPLY.search, new) if m and (told or m.group(1) in (tid, tid.lstrip('#')) or tid[0] == '#')), None)
			missed = any(MISS.search(l) for l in new)
			to = next((m.group(1) for m in (re.search(r"Use /locate structure (\S+) instead", l) for l in new) if m), None)
			if to and not told and to != tid:   # Better Fortresses and the like rename the vanilla structure
				told = True
				srv.cmd(f"execute in {dim} positioned 0 80 0 run locate {kind} {to}")
		rows[tid] = {"id": tid, "kind": kind, "dim": dim, "x": got.group(2) if got else "", "z": got.group(3) if got else "",
					 "found": "yes" if got else "no" if missed else "timeout"}
		save(seed, rows)   # after each one: a stopped census keeps what it has
		print(f"{i}/{len(todo)} {tid} {rows[tid]['found']} {rows[tid]['x']} {rows[tid]['z']} {time.time() - t0:.0f}s", flush=True)


def main(a):
	if a[:1] == ["need"]:
		for t, (k, d) in sorted(need(*a[1:2]).items()):
			print(k, t, d)
	elif a[:1] == ["census"] and len(a) > 1:
		census(a[1], a[2:])
	elif a[:1] == ["get"] and len(a) == 3:
		print(find(a[1], a[2]))
	else:
		sys.exit(__doc__)


if __name__ == "__main__":
	main(sys.argv[1:])
