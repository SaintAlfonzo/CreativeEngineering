#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Offline check of the perf suite's ramps (plan_performance.md PFR-3 to PFR-5), no server, no ports, a few seconds:

  python3 tools/perf/suite/selftest/ramp_selftest.py

Runs the real perf_suite.run_group with Server and run_scenario stubbed: scripted step results (an MSPT fault, a
server death, a heap floor climb, a minute over 50 ms inside a calm window, a clean ramp to its cap, a plain
scenario), a runner "killed" mid-ramp and resumed from state.json, then the stress plan's dry expansion (every step
builds, every command under the RCON limit). Prints PASS/FAIL per expectation; exit 1 on any FAIL.
"""
import json
import os
import sys
import tempfile
import time

HERE = os.path.dirname(os.path.abspath(__file__))
SUITE = os.path.dirname(HERE)
sys.path.insert(0, SUITE)
sys.path.insert(0, os.path.join(SUITE, "plans"))

import perf_suite  # noqa: E402
from rcon import MAX_COMMAND  # noqa: E402

checks = []


def check(name, ok, detail=""):
	checks.append(bool(ok))
	print(("PASS " if ok else "FAIL ") + name + (f"  [{detail}]" if detail and not ok else ""))


class StubServer:
	def __init__(self, out, log, stop, hang_s=120):
		self.out, self.srv, self.up = out, os.path.join(out, "srv"), False
		os.makedirs(self.srv, exist_ok=True)

	def setup(self, *a, **k):
		return {"stub": True}

	def alive(self):
		return self.up

	def boot(self):
		self.up = True
		return {"wall_s": 1.0, "done": "Done (1.0s)!"}

	def cmd(self, c, timeout=None):
		return "spawned spawnprobe at 0 -60 0 in minecraft:overworld" if c.startswith("pbot spawn") else ""

	def stop(self):
		self.up = False

	def watch(self, s):
		pass

	def take_events(self):
		return [], False


class RunnerKilled(Exception):
	pass


def window(mean, floor=1000):
	return {"ticks": 2400, "mspt_mean": mean, "mspt_p95": mean, "heap_floor_mb": floor}


def slices(means, floors):
	return [{"from_s": i * 30, "mspt_mean": m, "mspt_p95": m, "mspt_max": m, "heap_floor_mb": f}
			for i, (m, f) in enumerate(zip(means, floors))]


SEEN = []
KILL = {"armed": True}


def fake_run_scenario(run, srv, gid, sc, ctx, attempt):
	SEEN.append((sc["id"], attempt, ctx.scale, ctx.site(0)))
	row = {"id": sc["id"], "title": sc.get("title"), "group": gid, "kind": "window", "attempt": attempt,
		   "status": "ok", "scale": ctx.scale}
	base, step = sc.get("ramp_of", sc["id"]), sc.get("ramp_step")
	calm = slices([10, 10, 10, 10], [900, 950, 920, 940])
	if base == "A":  # MSPT mean over 50 for the window at x4
		row.update(window=window(60 if step == 4 else 10), slices=calm)
	elif base == "B":  # the server dies at x2 (retries 0: no second attempt)
		if step == 2:
			srv.up = False
			row.update(status="server_died", ending={"cause": "watchdog", "found": []})
		else:
			row.update(window=window(10), slices=calm)
	elif base == "C":  # clean to the cap; the runner is killed during x2
		if step == 2 and KILL["armed"]:
			KILL["armed"] = False
			raise RunnerKilled()
		row.update(window=window(10), slices=calm)
	elif base == "D":  # heap floor up every slice at x2
		row.update(window=window(12), slices=slices([12] * 4, [1000, 1300, 1600, 1900] if step == 2 else
														   [1000, 1100, 1050, 1080]))
	elif base == "E":  # window mean 30 but two 30 s slices (one minute) over 50 at x1
		row.update(window=window(30), slices=slices([55, 58, 5, 2], [1000] * 4))
	else:  # plain scenario
		row.update(window=window(5))
	return row


GROUP = dict(id="T", title="ramp selftest", world="flat", level="t", scenarios=[
	dict(id="P0", title="plain, not a ramp", settle=1, measure=1),
	dict(id="A", title="mspt fault", ramp=dict(start=1, factor=2, cap=8)),
	dict(id="B", title="server dies", ramp=dict(start=1, factor=2, cap=4)),
	dict(id="C", title="clean to cap, runner killed mid-ramp", ramp=dict(start=1, factor=2, cap=4)),
	dict(id="D", title="heap climb", ramp=dict(start=1, factor=2, cap=8)),
	dict(id="E", title="a minute over 50", ramp=dict(start=1, factor=2, cap=2)),
])


def main():
	work = tempfile.mkdtemp(prefix="perfsuite-ramp-")
	perf_suite.RUNS = work
	perf_suite.Server = StubServer
	perf_suite.run_scenario = fake_run_scenario
	run = perf_suite.Run("r")
	os.makedirs(run.dir)
	run.state = {"plan": "-", "created": int(time.time()), "status": "running", "groups": {}, "scenarios": {},
				 "options": {"scale": 1}}
	run.save()
	opts = {"keep_srv": False}
	killed = False
	try:
		perf_suite.run_group(run, GROUP, opts)
	except RunnerKilled:
		killed = True
	check("runner killed during C@2", killed and run.state["scenarios"]["C@2"]["attempts"] == 1,
		  str(run.state["scenarios"].get("C@2")))
	# resume: a new Run object from state.json, as `perf_suite.py resume` does
	run2 = perf_suite.Run("r")
	run2.load()
	perf_suite.run_group(run2, GROUP, opts)
	st = run2.state["scenarios"]
	ramps = run2.state.get("ramps", {})
	rows = [json.loads(l) for l in open(os.path.join(run2.dir, "results.jsonl"))]

	check("expansion: A has steps @1 @2 @4 @8", [s["id"] for s in perf_suite.expand(GROUP["scenarios"])
												  if s.get("ramp_of") == "A"] == ["A@1", "A@2", "A@4", "A@8"])
	p0 = [x for x in SEEN if x[0] == "P0"]
	check("plain scenario unchanged: scale 1, site (2000, 0)", p0 and p0[0][2] == 1 and p0[0][3] == (2000, 0), str(p0))
	a4 = [x for x in SEEN if x[0] == "A@4"]
	check("step x4: scale 4, site row 2 (z 4000)", a4 and a4[0][2] == 4 and a4[0][3] == (2000, 4000), str(a4))
	check("A stops at x4 on MSPT, last good x2", ramps.get("A", {}).get("fault_step") == 4
		  and ramps["A"]["last_good"] == 2 and "MSPT" in ramps["A"]["reason"], str(ramps.get("A")))
	check("A@8 skipped, never run", st["A@8"]["status"] == "skipped_ramp_stop" and not any(x[0] == "A@8" for x in SEEN))
	check("B stops at x2 on the server ending, one attempt", ramps.get("B", {}).get("fault_step") == 2
		  and "watchdog" in ramps["B"]["reason"] and st["B@2"]["attempts"] == 1 and st["B@2"]["status"] == "failed",
		  str((ramps.get("B"), st.get("B@2"))))
	check("B@4 skipped", st["B@4"]["status"] == "skipped_ramp_stop")
	check("C resumed mid-ramp: C@2 second attempt ok, C@4 ran", st["C@2"]["status"] == "ok"
		  and st["C@2"]["attempts"] == 2 and st["C@4"]["status"] == "ok", str((st.get("C@2"), st.get("C@4"))))
	check("C@1 not rerun after resume", sum(1 for x in SEEN if x[0] == "C@1") == 1)
	check("C reaches the cap: ramp_stop reason cap, last good x4", ramps.get("C") == {"reason": "cap",
		  "fault_step": None, "last_good": 4}, str(ramps.get("C")))
	check("D stops at x2 on the heap floor", ramps.get("D", {}).get("fault_step") == 2
		  and "heap" in ramps["D"]["reason"] and ramps["D"]["last_good"] == 1, str(ramps.get("D")))
	check("E stops at x1 on a minute over 50 ms (window mean 30)", ramps.get("E", {}).get("fault_step") == 1
		  and ramps["E"]["last_good"] is None, str(ramps.get("E")))
	a4row = [r for r in rows if r["id"] == "A@4"]
	check("fault row carries ramp_stop and ramp_of", a4row and a4row[-1].get("ramp_stop", {}).get("fault_step") == 4
		  and a4row[-1].get("ramp_of") == "A")
	summary = open(os.path.join(run2.dir, "summary.md")).read()
	check("summary.md names the ramp stops", summary.count("RAMP STOP") == 5, str(summary.count("RAMP STOP")))
	check("group done", run2.state["groups"]["T"]["status"] == "done")
	check("--only by ramp id picks all its steps", [s["id"] for s in perf_suite.expand(GROUP["scenarios"])
		  if perf_suite.selected(s, {"only": ["B"]})] == ["B@1", "B@2", "B@4"])

	# the stress plan: every step builds, commands under the RCON limit
	import stress
	gs = {"spawn": [0, -60, 0]}
	n_steps, longest, errors = 0, 0, []
	for sc in perf_suite.expand(stress.R["scenarios"]):
		ctx = perf_suite.Ctx(gs, sc["ramp_step"], sc["ramp_i"], sc["ramp_step"])
		try:
			for ph in ("prep", "setup", "start", "teardown"):
				for c in perf_suite.as_list(sc.get(ph), ctx):
					longest = max(longest, len(c))
		except Exception as e:
			errors.append(f"{sc['id']}: {e!r}")
		n_steps += 1
	check("stress plan: every step builds", not errors, "; ".join(errors[:3]))
	check(f"stress plan: longest command {longest} <= {MAX_COMMAND}", longest <= MAX_COMMAND)
	check("stress plan: ids STRS-10 upward, all ramps", all(s["id"].startswith("STRS-") and s.get("ramp")
															for s in stress.R["scenarios"]), str(n_steps))
	print(f"{sum(checks)}/{len(checks)} PASS ({n_steps} stress steps); work dir {work}")
	sys.exit(0 if all(checks) else 1)


if __name__ == "__main__":
	main()
