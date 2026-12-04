#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Lists the rows with a known issue, for a rewrite pass (plan_scratch_testing.md).

    qissues.py BATCH.qb|DIR ... [--out FILE.csv]     default: counts only; a row in two files counts in the last one given

Issues (one line per row and issue):
  verdict    latest verdict is BATCH-FAULT, HARNESS, INCONCLUSIVE, CRASH or an open LOOK
  lint       an error of the batch lint, or a likely fault (qprescreen.py)
  mca_off    the row turns Minecraft Comes Alive's villagers off, so it does not test the pack
  villager   the row summons or selects minecraft:villager, which MCA replaces: check that it still tests something
  empty      latest verdict PASS, but a command found no entity or an unloaded position and no check expects that, and
             cleanup of things the row had not made yet does not account for it: read the log
Superseded and draft rows are left out.
"""
import csv
import glob
import json
import os
import re
import sys
from collections import Counter
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
sys.path.insert(0, str(HERE))
import qlint  # noqa: E402
import qprecheck  # noqa: E402
import qprescreen  # noqa: E402
import qrehearse  # noqa: E402
import qrun  # noqa: E402

OPEN = ("BATCH-FAULT", "HARNESS", "INCONCLUSIVE", "CRASH", "LOOK")
NOTHING = re.compile(r"No entity was found|That position is not loaded")


def early_cleanup(steps):
	"""Cleanup commands that may find nothing: they name no mob or tag the row summoned before them."""
	made, n = set(), 0
	for word, arg, _ in steps:
		if word.split(":")[-1] != "cmd":
			continue
		m = re.search(r"\bsummon (\S+)", arg)
		if m:
			made |= {m.group(1).split(":")[-1]} | set(re.findall(r'"(\w+)"', arg))
		if re.match(r"/?(execute .*run )?(kill|effect clear|clear|tag \S+ remove|forceload remove|pbot remove)\b", arg):
			names = {k for t in re.findall(r"type=!?#?(?:\w+:)?(\w+)|tag=(\w+)", arg) for k in t if k}
			n += not names & made
	return n


def log_of(d):
	p = Path(d["_path"]).parents[1] / (d.get("log") or "-")
	return p.read_text(errors="replace") if p.is_file() else ""


def issues(files):
	last, where, out = {}, {}, []
	for p in glob.glob(str(qrehearse.RUNS / "**/verdicts/*.json"), recursive=True):
		try:
			d = json.loads(Path(p).read_text())
		except (OSError, ValueError):
			continue
		if isinstance(d, dict) and d.get("id") and str(d.get("started")) >= str(last.get(d["id"], {}).get("started", "")):
			last[d["id"]] = dict(d, _path=p)
	parsed = {f: qrun.parse(f, errors=[]) for f in files}
	for f, rows in parsed.items():
		where.update({r["id"]: f for r in rows})
	for f, rows in parsed.items():
		live = {r["id"]: r for r in rows if where[r["id"]] == f and not {"draft", "superseded"} & set(r["meta"])}
		base = qlint.lint_rows(rows, rows)
		for sev, code, rid, _, msg in base + qprecheck.lint(rows, rows, f, False, base):
			if rid in live and code != "self" and qprescreen.classify(sev, code, msg) == "likely":
				out.append((rid, f, "lint", "%s: %s" % (code, msg)))
		for rid, r in live.items():
			d = last.get(rid) or {}
			text = "\n".join(a for _, a, _ in r["steps"])
			if d.get("verdict") in OPEN:
				why = (d.get("reclassified") or {}).get("cause") or "; ".join(x["detail"] for x in d["checks"] if not x["ok"])
				out.append((rid, f, "verdict", "%s %s: %s" % (d["verdict"], d["started"][:10], why[:240])))
			if re.search(r'overwriteOriginalVillagers": false', text):
				out.append((rid, f, "mca_off", "turns MCA villagers off"))
			elif re.search(r"summon (minecraft:)?villager\b|type=(minecraft:)?villager\b", text):
				out.append((rid, f, "villager", "latest verdict %s" % d.get("verdict", "none")))
			if d.get("verdict") == "PASS" and not NOTHING.search(text.replace("\\", "")):
				n = len(NOTHING.findall(log_of(d)))
				if n > early_cleanup(r["steps"]):
					out.append((rid, f, "empty", "%d command(s) found nothing" % n))
	return sorted(set(out), key=lambda x: (x[2], x[0]))


def main(argv):
	dest = argv[argv.index("--out") + 1] if "--out" in argv else None
	files = []
	for a in argv:
		if a == "--out" or a == dest:
			continue
		files += sorted(glob.glob(os.path.join(a, "**/*.qb"), recursive=True)) if os.path.isdir(a) else [a]
	if not files:
		sys.exit(__doc__)
	got = issues([os.path.abspath(f) for f in files])
	if dest:
		with open(dest, "w", newline="") as fh:
			w = csv.writer(fh, lineterminator="\n")
			w.writerow(("id", "file", "issue", "detail"))
			w.writerows((i, os.path.relpath(f, ROOT), k, re.sub(r"\s+", " ", m).replace("%s/" % ROOT, "")) for i, f, k, m in got)
	print("%d rows: %s" % (len({x[0] for x in got}), ", ".join("%s %d" % kv for kv in Counter(x[2] for x in got).items())))
	return 0


if __name__ == "__main__":
	sys.exit(main(sys.argv[1:]))
