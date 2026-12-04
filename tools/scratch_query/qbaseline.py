#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Dated dump baselines for rows that compare a server's /dumpall output (generators-and-tests #34).

    qbaseline.py refresh NAME SRV     after /dumpall on a gate boot: copy SRV's dumps to perf/baselines/NAME-<date>/ with
                                      the mod list and jar stamps
    qbaseline.py diff KIND NAME SRV [dump_diff.py options]
                                      dump_diff.py KIND (recipes, tags, trades, food) of the newest NAME against SRV's
                                      dumps; mods the baseline had and SRV lacks are left out
    qbaseline.py path NAME            the newest folder of NAME
    qbaseline.py list

SRV is a scratch OUT/srv folder (a row's shell step runs in it: `.`). A row names the baseline, never a dated folder:
    shell python3 "$INST/tools/scratch_query/qbaseline.py" diff recipes pack .
"""
import json
import shutil
import subprocess
import sys
import time
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
DIR = ROOT / "perf/baselines"
PARTS = ("recipes", "tags", "food", "loot_tables", "loot_runtime_additions.json", "villager_trades.json", "worldgen")
sys.path.insert(0, str(HERE))
import qprecheck  # noqa: E402


def newest(name):
	hits = sorted(p for p in DIR.glob(name + "-*") if p.name[len(name) + 1:][:4].isdigit())
	return hits[-1] if hits else None


def mods(srv):
	return set().union(*qprecheck.jar_mods(str(Path(srv) / "mods")).values())


def refresh(name, srv):
	exp = Path(srv) / "kubejs/exported"
	if not (exp / "recipes/all.csv").exists():
		sys.exit("no /dumpall output in %s" % exp)
	to = DIR / ("%s-%s" % (name, time.strftime("%Y-%m-%d")))
	shutil.rmtree(to, ignore_errors=True)
	to.mkdir(parents=True)
	for p in PARTS:
		src = exp / p
		if src.is_dir():
			shutil.copytree(src, to / p)
		elif src.exists():
			shutil.copy2(src, to / p)
	pinned = Path(srv).resolve().parent / "pinned.json"
	(to / "mods.json").write_text(json.dumps({"mods": sorted(mods(srv)),
		"pinned": json.loads(pinned.read_text()) if pinned.exists() else None}, indent=1))
	print("%s: %s" % (to.relative_to(ROOT), ", ".join(p for p in PARTS if (to / p).exists())))


def diff(kind, name, srv, rest):
	base = newest(name)
	if base is None:
		sys.exit("no baseline %r: qbaseline.py refresh %s SRV on a gate boot first" % (name, name))
	absent = set(json.loads((base / "mods.json").read_text())["mods"]) - mods(srv)
	cmd = [sys.executable, str(ROOT / "tools/dump_diff.py"), kind, str(base), str(Path(srv) / "kubejs/exported")] + rest
	if absent and kind != "trades":
		cmd += ["--skip-ns", ",".join(sorted(absent))]
	print("baseline %s%s" % (base.name, "; absent mods left out: " + ", ".join(sorted(absent)) if absent else ""))
	sys.stdout.flush()
	return subprocess.run(cmd).returncode


def main(a):
	if a[:1] == ["refresh"] and len(a) == 3:
		return refresh(a[1], a[2])
	if a[:1] == ["diff"] and len(a) >= 4:
		return diff(a[1], a[2], a[3], a[4:])
	if a[:1] == ["path"] and len(a) == 2:
		p = newest(a[1])
		return print(p) if p else sys.exit("no baseline " + a[1])
	if a[:1] == ["list"]:
		return print("\n".join(p.name for p in sorted(DIR.glob("*-*"))) or "none")
	sys.exit(__doc__)


if __name__ == "__main__":
	sys.exit(main(sys.argv[1:]) or 0)
