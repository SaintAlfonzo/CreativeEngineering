#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Rehearsal of a run: its new and repaired rows first, in a short drive (generators-and-tests #36).

    qrehearse.py PLAN.json [--max-min 5]     PLAN is a drive plan (`qrun.py plan --json`, qrerun.py). Writes
                                             PLAN.rehearse.json: the rows whose last verdict is missing or not a PASS,
                                             server phases only, each estimated under --max-min minutes
    qrehearse.py PLAN.json --rest RUN        after the rehearsal drive RUN is judged and its faults are fixed: writes
                                             PLAN.rest.json, the plan without the rows RUN settled (PASS, FAIL, OWNER).
                                             Refuses while RUN has an open LOOK, and lists the FAILs it drops: an
                                             automatic FAIL nobody judged yet looks the same as a product FAIL
Both start with `qrun.py drive start NAME --plan-json FILE`. A rehearsal verdict is a real verdict: a row that passed is
not run again.
"""
import glob
import json
import os
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
RUNS = Path(os.environ.get("QDRIVE_RUNS", ROOT / "perf/runs"))
sys.path.insert(0, str(HERE))


def verdicts(run="*"):
	"""{row id: newest verdict dict} of one run or all."""
	out = {}
	for p in glob.glob(str(RUNS / run / "**/verdicts/*.json"), recursive=True):
		try:
			d = json.loads(Path(p).read_text())
		except (OSError, ValueError):
			continue
		if isinstance(d, dict) and d.get("id") and str(d.get("started")) >= str(out.get(d["id"], {}).get("started", "")):
			out[d["id"]] = d
	return out


def pick(plan, last, max_min):
	import qlint
	import qrun
	est, out = {}, []
	for x in plan:
		if x.get("client") or x.get("phase", "server") not in ("priority", "server"):
			continue
		if last.get(x["id"], {}).get("verdict") == "PASS":
			continue
		if x["file"] not in est:
			est[x["file"]] = {r["id"]: sum(qlint._est(r)) / 2 for r in qrun.parse(str(ROOT / x["file"]), errors=[])}
		if est[x["file"]].get(x["id"], 0) <= max_min * 60:
			out.append(x)
	return out


def main(argv):
	if not argv or argv[0].startswith("-"):
		sys.exit(__doc__)
	src = Path(argv[0])
	plan = json.loads(src.read_text())
	if "--rest" in argv:
		got = verdicts(argv[argv.index("--rest") + 1])
		if not got:
			sys.exit("no verdicts in that run")
		looks = sorted(i for i, d in got.items() if d["verdict"] == "LOOK")
		if looks:
			sys.exit("judge these first (qrun.py judge): " + " ".join(looks))
		fails = sorted(i for i, d in got.items() if d["verdict"] == "FAIL")
		if fails:
			print("dropped as product FAILs (reclassify batch faults first): " + " ".join(fails))
		settled = {i for i, d in got.items() if d["verdict"] in ("PASS", "FAIL", "OWNER")}
		rows, out = [x for x in plan if x["id"] not in settled], src.with_suffix(".rest.json")
	else:
		mm = float(argv[argv.index("--max-min") + 1]) if "--max-min" in argv else 5
		rows, out = pick(plan, verdicts(), mm), src.with_suffix(".rehearse.json")
	out.write_text(json.dumps(rows, indent=1))
	print("%s: %d of %d rows in %d sections" % (out, len(rows), len(plan), len({(x["file"], x.get("section")) for x in rows})))
	return 0


if __name__ == "__main__":
	sys.exit(main(sys.argv[1:]))
