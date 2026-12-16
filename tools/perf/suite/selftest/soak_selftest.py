#!/usr/bin/env python3
"""Offline check of the soak loop, the feature selector and the bundle (feature_writeup/perf_suite.md 2.1): no server, no
Minecraft; perf_suite.execute is replaced by one that writes result rows.

  python3 tools/perf/suite/selftest/soak_selftest.py
"""
import json
import os
import sys
import tempfile
import types
import zipfile

HERE = os.path.dirname(os.path.abspath(__file__))
SUITE = os.path.dirname(HERE)
sys.path.insert(0, SUITE)

import perf_suite  # noqa: E402

PLAN = types.ModuleType("soak_plan")
PLAN.GROUPS = [
	dict(id="A", title="mobs", world="flat", scenarios=[dict(id="A1", title="crows on wires"),
														dict(id="A2", title="200 cows", features=["farm"])]),
	dict(id="B", title="machines", world="flat", scenarios=[dict(id="B1", title="hoppers")]),
]
sys.modules["soak_plan"] = PLAN
calls, checks = [], []


def check(name, ok, detail=""):
	checks.append(bool(ok))
	print(("PASS " if ok else "FAIL ") + name + (f"  [{detail}]" if not ok else ""))


def fake_execute(run):
	opts = run.state["options"]
	calls.append((run.name, opts["groups"]))
	n = len(calls)
	for g in perf_suite.plan_groups(run.state["plan"], opts):
		srv = os.path.join(run.dir, g["id"], "srv")
		os.makedirs(srv, exist_ok=True)
		open(os.path.join(srv, "world.dat"), "w").write("x")
		open(os.path.join(run.dir, g["id"], "rcon.secret"), "w").write("secret")
		for sc in g["scenarios"]:
			if not perf_suite.selected(sc, opts):
				continue
			if MODE == "dead" or MODE == "one" and n == 2:
				run.result({"id": sc["id"], "title": sc["title"], "status": "server_died", "ending": {"cause": "crash", "found": ["boom"]}})
			else:
				run.result({"id": sc["id"], "title": sc["title"], "status": "ok",
							"window": {"mspt_mean": 10 + n, "mspt_p95": 20 + n, "heap_floor_mb": 1000 * n}})
	run.log("in " + os.path.expanduser("~") + "/somewhere")
	run.state["status"] = "done"
	run.save()


def soak(*args):
	sys.argv = ["perf_suite.py", "soak", "soak_plan", *args]
	perf_suite.main()


perf_suite.execute = fake_execute
TMP = tempfile.TemporaryDirectory(prefix="soak-selftest-")
perf_suite.RUNS = TMP.name

MODE = "one"
soak("s1", "--feature", "FARM,hopper", "--rounds", "3")
check("three rounds, only groups with a chosen scenario", [c[0] for c in calls] == ["s1/r01", "s1/r02", "s1/r03"] and calls[0][1] == ["A", "B"], calls)
text = open(os.path.join(perf_suite.RUNS, "s1", "soak.md")).read()
check("A1 not chosen, A2 found by its features list, B1 by its title", "| A1 |" not in text and "| A2 |" in text and "| B1 |" in text, text)
check("first, last and worst over the rounds", "| A2 | 200 cows | 2 | 1 | 11 | 13 | 13 | 23 | 1000 | 3000 |" in text, text)
check("the failed round names its cause", "| 2 | A2 | crash | boom |" in text, text)
names = zipfile.ZipFile(os.path.join(perf_suite.RUNS, "s1.zip")).namelist()
check("bundle has the reports", {"s1/soak.md", "s1/soak.json", "s1/r01/results.jsonl", "s1/r03/summary.md"} <= set(names), names)
check("bundle leaves out the server, the RCON secret", not any("/srv/" in x or "secret" in x for x in names), names)
log = zipfile.ZipFile(os.path.join(perf_suite.RUNS, "s1.zip")).read("s1/r01/runner.log").decode()
check("home path shown as ~", os.path.expanduser("~") not in log and "~/somewhere" in log, log)
calls.clear()
soak("s1", "--feature", "FARM,hopper", "--rounds", "4")
check("the same command goes on with round 4", [c[0] for c in calls] == ["s1/r04"], calls)

MODE, calls[:] = "dead", []
soak("s2", "--feature", "crows", "--hours", "1")
state = json.load(open(os.path.join(perf_suite.RUNS, "s2", "soak.json")))
check("three dead rounds end the soak", len(calls) == 3 and "three rounds" in state.get("stopped", ""), state)
try:
	soak("s3", "--feature", "nothing", "--rounds", "1")
	check("no match refused", False)
except SystemExit as e:
	check("no match refused", "no scenario matches" in str(e), e)

print(f"{sum(checks)}/{len(checks)} PASS")
sys.exit(0 if all(checks) else 1)
