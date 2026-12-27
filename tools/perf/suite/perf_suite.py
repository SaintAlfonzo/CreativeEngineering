#!/usr/bin/env python3
"""Scratch-server performance suite runner (feature_writeup/perf_suite.md).

  perf_suite.py run PLAN RUN [--groups S,N] [--only G03a,G04] [--scale N] [--include-disabled]
  perf_suite.py resume RUN          continue after a runner kill, a signal or a reboot of the machine
  perf_suite.py status RUN
  perf_suite.py report RUN [--baseline OTHER_RUN]
  perf_suite.py soak PLAN RUN [--feature WORD,WORD] [--hours H] [--rounds N]
                                    unattended loop: the chosen scenarios round after round, each on a fresh server,
                                    until the time or the rounds are over; ends with RUN/soak.md and RUN.zip
  perf_suite.py features PLAN       every scenario with the words --feature finds it by
  perf_suite.py bundle RUN [--jfr]  pack a run or a soak into perf/suite/RUN.zip
  perf_suite.py plan PLAN [--only ID] [--scale N] [--full] [--check-ids]
                                    dry print of every scenario's commands (ramps expanded into steps), no server;
                                    exit 1 if a command is over the RCON limit

A scenario with ramp=dict(start=, factor=, cap=) runs as steps ID@start, ID@start*factor ... until a PFR-3 fault or
the cap (see "ramps" below; plans/stress.py). --only takes a ramp's id (all its steps) or one step (ID@4).

Small extras a plan may use (2026-12-26, plans/followup.py): a command "@wait N" in any command list pauses N seconds
(in `start` the pause comes on top of `measure`); a group's probes=[repo-relative .js] are copied into the scratch
server's kubejs/server_scripts; a scenario with parts=True gets one stats row per `pbot mark part:NAME` piece.

PLAN is a module in plans/ (general, ...). RUN is a name; everything lands in perf/suite/RUN/ (untracked): state.json,
results.jsonl (one line per scenario attempt, written as soon as it ends), runner.log, <group>/srv (the scratch
server, deleted when the group is done), <group>/ticks/ (tick logs), jfr/, census/, <group>/endings/ (triage of every
server that ended unasked). Start it detached so the session can end:
  setsid nohup python3 tools/perf/suite/perf_suite.py run general g1 > /dev/null 2>&1 &

A server that ends without warning (crash, watchdog, OOM kill, kill -9, hung tick) is triaged, its partial window is
kept, the server is rebooted on the same world and the scenario retried (retries per scenario, default 1); a group
whose server can't boot 3 times in a row is skipped. A runner that is killed resumes with `resume`.
"""
import argparse
import glob
import importlib
import json
import os
import re
import shutil
import signal
import subprocess
import sys
import time
import zipfile

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
sys.path.insert(0, os.path.join(HERE, "plans"))

import ticklog  # noqa: E402
from server import Server, ServerEnded, Aborted, INST  # noqa: E402

RUNS = os.path.join(INST, "perf/suite")
MIN_FREE_GB = 5
STOP = {"flag": False}


def on_signal(signum, _frame):
	STOP["flag"] = True


class Run:
	def __init__(self, name):
		self.name = name
		self.dir = os.path.join(RUNS, name)
		self.state_path = os.path.join(self.dir, "state.json")
		self.state = None

	def load(self):
		with open(self.state_path) as fh:
			self.state = json.load(fh)

	def save(self):
		tmp = self.state_path + ".tmp"
		with open(tmp, "w") as fh:
			json.dump(self.state, fh, indent=1)
		os.replace(tmp, self.state_path)

	def log(self, text):
		line = time.strftime("%Y-%m-%d %H:%M:%S ") + text
		with open(os.path.join(self.dir, "runner.log"), "a") as fh:
			fh.write(line + "\n")

	def result(self, row):
		row["logged"] = int(time.time())
		with open(os.path.join(self.dir, "results.jsonl"), "a") as fh:
			fh.write(json.dumps(row) + "\n")
			fh.flush()
			os.fsync(fh.fileno())
		try:
			write_summary(self.dir, self.name)
		except Exception as e:  # a report bug must not stop the run
			self.log(f"summary.md not written: {e!r}")

	def lock(self):
		p = os.path.join(self.dir, "runner.pid")
		if os.path.exists(p):
			with open(p) as fh:
				old = fh.read().strip()
			if old.isdigit() and os.path.exists(f"/proc/{old}"):
				with open(f"/proc/{old}/cmdline", "rb") as fh:
					if b"perf_suite.py" in fh.read():
						sys.exit(f"run {self.name} already has a runner (pid {old})")
		with open(p, "w") as fh:
			fh.write(str(os.getpid()))

	def unlock(self):
		p = os.path.join(self.dir, "runner.pid")
		if os.path.exists(p):
			os.remove(p)


class Ctx:
	"""What scenario builders may read. A ramp step (ID@N) gets scale N x --scale and its own site row."""

	def __init__(self, gs, scale, ramp_i=0, step=None):
		self.spawn = tuple(gs.get("spawn") or (0, 64, 0))
		self.scale = scale
		self.ramp_i = ramp_i
		self.step = step

	def site(self, k):
		# flat lab sites 2000 blocks apart, away from the always-loaded spawn chunks; ramp step i of a scenario sits
		# 2000 * i blocks south of step 0, so every step builds on fresh ground and earlier steps unload
		return (2000 * (k + 1), 2000 * self.ramp_i)


# ---------------------------------------------------------------- ramps (plan_performance.md PFR-3 to PFR-5)
# A scenario with ramp=dict(start=1, factor=2, cap=32) runs as steps ID@1, ID@2, ID@4 ... ID@32, each with ctx.scale =
# step (times --scale). After each step's final attempt, a PFR-3 fault (the server ended: crash, watchdog, OOM, hang;
# MSPT mean over 50 ms for the window or for 60 s of it; the heap floor rising across every slice) stops the ramp:
# the step's row gets ramp_stop {reason, fault_step, last_good}, state.json ramps[ID] keeps it, and the remaining steps
# are marked skipped_ramp_stop (resume reads that). The last step reaching the cap records ramp_stop reason "cap".
RAMP_DEFAULTS = dict(settle=20, measure=120, slices=30, retries=0)
FAULT_MSPT = 50.0
FAULT_MINUTE_S = 60
FAULT_HEAP_RISE_MB = 512


def ramp_steps(r):
	start, factor, cap = r.get("start", 1), r.get("factor", 2), r["cap"]
	if start < 1 or factor < 2 or cap < start:
		raise ValueError(f"bad ramp {r}")
	out, s = [], start
	while s <= cap:
		out.append(s)
		s *= factor
	return out


def expand(scenarios):
	"""Scenario list with every ramp replaced by its steps (other scenarios unchanged, same objects)."""
	out = []
	for sc in scenarios:
		r = sc.get("ramp")
		if not r:
			out.append(sc)
			continue
		steps = ramp_steps(r)
		for i, step in enumerate(steps):
			st = dict(RAMP_DEFAULTS)
			st.update({k: v for k, v in sc.items() if k != "ramp"})
			st.update(id=f"{sc['id']}@{step}", ramp_of=sc["id"], ramp_step=step, ramp_i=i,
					  ramp_prev=steps[i - 1] if i else None, ramp_last=(i == len(steps) - 1),
					  title=f"{sc.get('title', '')} [x{step}]")
			out.append(st)
	return out


def ramp_fault(row, sc):
	"""PFR-3 fault reason for a step's final row, or None."""
	if row.get("status") != "ok":
		e = row.get("ending") or {}
		return f"server ended: {e.get('cause', row.get('status'))}"
	lim = sc.get("fault_mspt", FAULT_MSPT)
	w = row.get("window") or {}
	if w.get("mspt_mean") is not None and w["mspt_mean"] > lim:
		return f"MSPT mean {w['mspt_mean']} > {lim} over the window"
	sl = row.get("slices") or []
	need = max(1, -(-sc.get("fault_minute_s", FAULT_MINUTE_S) // max(1, sc.get("slices", 30))))
	run_n = 0
	for s in sl:
		run_n = run_n + 1 if (s.get("mspt_mean") or 0) > lim else 0
		if run_n >= need:
			return f"MSPT mean > {lim} for {run_n} slices of {sc.get('slices')} s (from {s['from_s']} s)"
	rise = sc.get("fault_heap_rise_mb", FAULT_HEAP_RISE_MB)
	a, b = row.get("live_heap_start_mb"), row.get("live_heap_end_mb")
	if a is not None and b is not None:
		# forced-GC live heap at the window's start and end decides when both were read (r1206ps)
		if b - a >= rise:
			return f"live heap after GC rose {a} -> {b} MB over the window"
		return None
	floors = [s.get("heap_floor_mb") for s in sl if s.get("heap_floor_mb") is not None]
	if len(floors) >= 3 and all(b > a for a, b in zip(floors, floors[1:])) and floors[-1] - floors[0] >= rise:
		return f"heap floor rising every slice, {floors[0]} -> {floors[-1]} MB"
	return None


def live_heap_mb(srv):
	"""Live heap after a forced full GC (jcmd GC.run, then GC.heap_info 'used'), in MB, or None. r1206ps: the
	slice heap floor is the lowest in-use reading, which follows G1's headroom and flagged cheap scenes as leaks."""
	if not getattr(srv, "pid", None):
		return None
	try:
		subprocess.run(["jcmd", str(srv.pid), "GC.run"], capture_output=True, timeout=120)
		out = subprocess.run(["jcmd", str(srv.pid), "GC.heap_info"], capture_output=True, text=True, timeout=60).stdout
		m = re.search(r"garbage-first heap\s+total \d+K, used (\d+)K", out)
		return round(int(m.group(1)) / 1024) if m else None
	except (OSError, subprocess.SubprocessError):
		return None


def ramp_after_step(run, sc, ss, row):
	"""Called once a ramp step has its final status: record a stop and mark the rest skipped."""
	rid = sc["ramp_of"]
	reason = ramp_fault(row, sc)
	if reason is None and not sc.get("ramp_last"):
		return
	if reason is None:
		stop = {"reason": "cap", "fault_step": None, "last_good": sc["ramp_step"]}
	else:
		stop = {"reason": reason, "fault_step": sc["ramp_step"], "last_good": sc.get("ramp_prev")}
	row["ramp_stop"] = stop
	run.state.setdefault("ramps", {})[rid] = stop
	ss["ramp_stop"] = stop
	run.log(f"ramp {rid} stopped at x{sc['ramp_step']}: {stop['reason']} (last good x{stop['last_good']})")


def as_list(v, ctx):
	if v is None:
		return []
	return list(v(ctx) if callable(v) else v)


def wait_s(cmd):
	"""Seconds of an "@wait N" entry in a command list, None for a real command."""
	return float(cmd[6:]) if cmd.startswith("@wait ") else None


def send_all(srv, cmds, run, sid):
	for c in cmds:
		if wait_s(c) is not None:
			srv.watch(wait_s(c))
			continue
		out = srv.cmd(c)
		low = out.lower()
		if "unknown" in low or "incorrect argument" in low or "error" in low or "no such" in low:
			run.log(f"{sid}: '{c[:100]}' -> {out[:160]}")


def wait_log_quiet(srv, quiet_s, max_s):
	"""Seconds until latest.log stopped growing for quiet_s (watching liveness meanwhile)."""
	t0, last, same = time.time(), -1, 0
	while time.time() - t0 < max_s:
		srv.watch(1)
		try:
			n = os.path.getsize(srv.latest_log())
		except OSError:
			n = -1
		if n == last:
			same += 1
			if same >= quiet_s:
				return round(time.time() - t0 - quiet_s, 1)
		else:
			same, last = 0, n
	return None


def boot_with_retries(run, srv, gid, gs, tries=3):
	for i in range(1, tries + 1):
		try:
			info = srv.boot()
			gs.setdefault("boots", []).append(dict(info, t=int(time.time())))
			run.save()
			return info
		except ServerEnded as e:
			run.result({"id": f"{gid}-boot", "group": gid, "status": "boot_failed", "attempt": i, "ending": e.info})
			run.log(f"{gid}: boot {i} failed: {e.info.get('cause')} {e.info.get('found')}")
			time.sleep(10)
	return None


def init_world(run, srv, group, gs, ctx_scale):
	"""Runs every boot: gamerules etc. (idempotent). First boot only: spawn lookup and pregen."""
	if not gs.get("spawn"):
		out = srv.cmd("pbot spawn spawnprobe ~ ~ ~")
		srv.cmd("pbot remove spawnprobe")
		try:
			at = out.split(" at ", 1)[1].split(" in ", 1)[0].split()
			gs["spawn"] = [int(at[0]), int(at[1]), int(at[2])]
		except (IndexError, ValueError):
			raise RuntimeError("spawn lookup failed: " + out[:200])
		run.save()
	ctx = Ctx(gs, ctx_scale)
	send_all(srv, as_list(group.get("init"), ctx), run, group["id"])
	if group.get("pregen") and not gs.get("pregen_done"):
		for i, (cx, cz, rx, rz) in enumerate(as_list(group["pregen"], ctx)):
			if i < gs.get("pregen_areas_done", 0):
				continue
			with open(srv.latest_log(), errors="replace") as fh:
				n0 = fh.read().count("Task finished")
			for c in ("chunky world minecraft:overworld", "chunky shape rectangle", f"chunky center {cx} {cz}",
					  f"chunky radius {rx} {rz}", "chunky start"):
				srv.cmd(c)
			t0 = time.time()
			run.log(f"{group['id']}: pregen {cx} {cz} r {rx}x{rz}")
			while not srv.log_has("Task finished", n0 + 1):
				if time.time() - t0 > 3600:
					raise RuntimeError("pregen over 60 min (corrupt chunk? perf.md 10.9 problem 1)")
				srv.watch(5)
			gs["pregen_areas_done"] = i + 1
			gs.setdefault("pregen_s", []).append(round(time.time() - t0))
			run.save()
		gs["pregen_done"] = True
		srv.cmd("save-all flush", timeout=600)
		run.save()


def run_scenario(run, srv, gid, sc, ctx, attempt):
	sid = sc["id"]
	label = f"{sid}#{attempt}"
	kind = sc.get("kind", "window")
	row = {"id": sid, "title": sc.get("title"), "group": gid, "kind": kind, "attempt": attempt, "status": "ok",
		   "scale": ctx.scale, "t_start": int(time.time())}
	tick_file = None
	try:
		if kind == "restart":
			boots = []
			for _ in range(sc.get("repeat", 1)):
				srv.stop()
				info = srv.boot()
				boots.append(info)
				send_all(srv, as_list(run.group_init, ctx), run, sid)
			row["boots"] = boots
			return row
		if not sc.get("keep_bots"):
			srv.cmd("pbot remove-all")
		if sc.get("prep"):
			# e.g. bot spawn + forceload of the build area, then a wait so the chunks are loaded before setup's fills
			send_all(srv, as_list(sc["prep"], ctx), run, sid)
			srv.watch(sc.get("prep_wait", 10))
		send_all(srv, as_list(sc.get("setup"), ctx), run, sid)
		srv.take_events()
		srv.watch(sc.get("settle", 60))
		tick_file = ticklog.newest(os.path.join(srv.srv, "perf/bot"))
		if sc.get("ramp_of") or sc.get("live_heap"):
			row["live_heap_start_mb"] = live_heap_mb(srv)
		srv.cmd(f"pbot mark start:{label}")
		t0 = time.time()
		row["load_start"] = round(os.getloadavg()[0], 2)
		send_all(srv, as_list(sc.get("start"), ctx), run, sid)
		measure = sc.get("measure", 120)
		if kind == "save":
			t = time.time()
			out = srv.cmd("save-all flush", timeout=900)
			row["save_flush_s"] = round(time.time() - t, 2)
			row["save_output"] = out[:200]
			srv.watch(max(0, measure - (time.time() - t0)))
		elif kind == "reload":
			t = time.time()
			srv.cmd("reload", timeout=600)
			row["reload_cmd_s"] = round(time.time() - t, 2)
			row["reload_log_quiet_s"] = wait_log_quiet(srv, 10, measure)
			srv.watch(max(0, measure - (time.time() - t0)))
		else:
			srv.watch(measure)
		srv.cmd(f"pbot mark end:{label}")
		if sc.get("ramp_of") or sc.get("live_heap"):
			row["live_heap_end_mb"] = live_heap_mb(srv)
		if sc.get("probe"):
			# scene checks after the window (round 2, r1207): each command's reply kept, first 1500 chars
			row["probe"] = [[c, srv.cmd(c).strip()[:1500]] for c in as_list(sc["probe"], ctx)]
			# fu_probe jobs that did not run, did not finish or failed: the MSPT then measures an idle scene (fucheck, 2026-12-27)
			bad = [m.group(0) for _, r in row["probe"] for m in re.finditer(r"^\S+ \S+ n=(\d+)/(\d+) fails=(\d+)", r, re.M)
				   if m.group(1) != m.group(2) or m.group(3) != "0"]
			if bad:
				row["probe_warn"] = bad
				run.log(f"{sid}: PROBE WARNING {'; '.join(bad)}")
		row["load_end"] = round(os.getloadavg()[0], 2)
		row["window"] = ticklog.window(tick_file, f"start:{label}", f"end:{label}")
		if sc.get("slices"):
			row["slices"] = ticklog.slices(tick_file, f"start:{label}", f"end:{label}", sc["slices"])
		if sc.get("parts"):
			row["parts"] = ticklog.parts(tick_file, f"start:{label}", f"end:{label}")
		if sc.get("jfr", True):
			os.makedirs(os.path.join(run.dir, "jfr"), exist_ok=True)
			row["jfr"] = srv.jfr_dump(os.path.join(run.dir, "jfr", f"{sid}-{attempt}.jfr"), time.time() - t0 + 5)
		if sc.get("census", True):
			# pbot's argument parser stops at '@' (ramp step ids STRS-10@4), so the census tag spells it "_x" (r1206ps)
			ctag = sid.replace("@", "_x")
			row["census"] = srv.cmd(f"pbot census {ctag}").strip()
			src = os.path.join(srv.srv, f"perf/bot/census-{ctag}.json")
			if os.path.exists(src):
				os.makedirs(os.path.join(run.dir, "census"), exist_ok=True)
				shutil.copy2(src, os.path.join(run.dir, "census", f"{sid}-{attempt}.json"))
		send_all(srv, as_list(sc.get("teardown"), ctx), run, sid)
		return row
	except ServerEnded as e:
		row["status"] = "server_died"
		row["ending"] = e.info
		if tick_file:
			row["window"] = ticklog.window(tick_file, f"start:{label}")
		return row
	finally:
		ev, contended = srv.take_events()
		row["contended"] = contended
		if contended:
			row["machine"] = [x for x in ev if "load" not in x][:20]
		row["t_end"] = int(time.time())


def copy_group_logs(srv, gdir):
	d = os.path.join(gdir, "ticks")
	os.makedirs(d, exist_ok=True)
	for p in glob.glob(os.path.join(srv.srv, "perf/bot/ticks-*.csv")):
		shutil.copy2(p, d)
	for p in ("logs/latest.log", "console.log"):
		q = os.path.join(srv.srv, p)
		if os.path.exists(q):
			shutil.copy2(q, os.path.join(gdir, os.path.basename(p)))


def run_group(run, group, opts):
	gid = group["id"]
	gs = run.state["groups"].setdefault(gid, {"status": "pending"})
	if gs["status"] in ("done", "boot_failed"):
		return
	gdir = os.path.join(run.dir, gid)
	os.makedirs(gdir, exist_ok=True)
	srv = Server(gdir, lambda t: run.log(f"{gid}: {t}"), lambda: STOP["flag"], hang_s=opts.get("hang_s", 120))
	run.group_init = group.get("init")
	if not gs.get("setup_done"):
		free = shutil.disk_usage(run.dir).free / 2 ** 30
		if free < MIN_FREE_GB:
			raise Aborted(f"only {free:.1f} GB free (need {MIN_FREE_GB})")
		info = srv.setup(f"{group['level']}_{run.name}", group["world"], props=group.get("props"),
						 watchdog=group.get("watchdog", True))
		for p in group.get("probes", []):
			shutil.copy2(os.path.join(INST, p),
						 os.path.join(srv.srv, "kubejs/server_scripts", "zz_" + os.path.basename(p)))
		gs.update(setup_done=True, setup=info)
		run.save()
		run.log(f"{gid}: setup {info}")
	scale = run.state["options"].get("scale", 1)
	fails_in_row = 0
	scenarios = [s for s in expand(group["scenarios"]) if selected(s, run.state["options"])]
	i = 0
	while i < len(scenarios):
		sc = scenarios[i]
		ss = run.state["scenarios"].setdefault(sc["id"], {"status": "pending", "attempts": 0})
		if ss["status"] in ("ok", "failed", "skipped_ramp_stop"):
			i += 1
			continue
		if sc.get("ramp_of") and sc["ramp_of"] in run.state.get("ramps", {}):
			ss["status"] = "skipped_ramp_stop"
			run.save()
			run.log(f"{gid}: {sc['id']} skipped, ramp stopped")
			i += 1
			continue
		if not srv.alive():
			first = not gs.get("boots")
			info = boot_with_retries(run, srv, gid, gs)
			if info is None:
				gs["status"] = "boot_failed"
				for s in scenarios[i:]:
					run.state["scenarios"].setdefault(s["id"], {"attempts": 0})["status"] = "skipped_boot_failed"
				run.save()
				copy_group_logs(srv, gdir)
				return
			if first:
				run.result({"id": f"G01-{gid}", "title": "boot, new world", "group": gid, "status": "ok", **info})
			try:
				init_world(run, srv, group, gs, scale)
			except ServerEnded as e:
				run.result({"id": f"{gid}-init", "group": gid, "status": "server_died", "ending": e.info})
				fails_in_row += 1
				if fails_in_row >= 3:
					gs["status"] = "boot_failed"
					run.save()
					return
				continue
		if sc.get("ramp_of"):
			ctx = Ctx(gs, scale * sc["ramp_step"], sc["ramp_i"], sc["ramp_step"])
		else:
			ctx = Ctx(gs, scale)
		ss["attempts"] += 1
		run.save()
		run.log(f"{gid}: {sc['id']} attempt {ss['attempts']} ({sc.get('title')})")
		row = run_scenario(run, srv, gid, sc, ctx, ss["attempts"])
		if sc.get("ramp_of"):
			row.update(ramp_of=sc["ramp_of"], ramp_step=sc["ramp_step"])
		final = row["status"] == "ok" or ss["attempts"] > sc.get("retries", 1)
		if final and sc.get("ramp_of"):
			ramp_after_step(run, sc, ss, row)
		run.result(row)
		if row["status"] == "ok":
			ss["status"] = "ok"
			fails_in_row = 0
			i += 1
		else:
			fails_in_row += 1
			if final:
				ss["status"] = "failed"
				i += 1
		run.save()
	srv.stop()
	copy_group_logs(srv, gdir)
	if not opts.get("keep_srv"):
		shutil.rmtree(srv.srv, ignore_errors=True)
	gs["status"] = "done"
	run.save()
	run.log(f"{gid}: done")


def feature_words(sc):
	"""What --feature searches: the id, the title and the scenario's own features=[...] list."""
	return " ".join([sc["id"], sc.get("title", "")] + list(sc.get("features", []))).lower()


def selected(sc, options):
	only = options.get("only")
	words = options.get("feature")
	if words and not any(w.lower() in feature_words(sc) for w in words):
		return False
	if only:
		# a ramp is picked whole by its id (STRS-20) or one step at a time (STRS-20@4)
		return sc["id"] in only or sc.get("ramp_of") in only
	return sc.get("enabled", True) or options.get("include_disabled")


def plan_groups(plan, options):
	mod = importlib.import_module(plan)
	groups = mod.GROUPS
	if options.get("groups"):
		groups = [g for g in groups if g["id"] in options["groups"]]
	return groups


def execute(run):
	run.lock()
	for s in (signal.SIGTERM, signal.SIGINT, signal.SIGHUP):
		signal.signal(s, on_signal)
	opts = run.state["options"]
	try:
		for group in plan_groups(run.state["plan"], opts):
			run_group(run, group, opts)
		run.state["status"] = "done"
		run.log("run done")
	except Aborted as e:
		run.state["status"] = f"aborted: {e}"
		run.log(f"aborted: {e} (resume with: perf_suite.py resume {run.name})")
	except Exception as e:  # keep the state resumable whatever broke
		run.state["status"] = f"error: {e!r}"
		run.log(f"error: {e!r}")
		raise
	finally:
		run.save()
		# never leave our JVM behind after an abort or a runner error
		for gid in run.state["groups"]:
			s = Server(os.path.join(run.dir, gid), run.log, lambda: False)
			s.pid = s.find_pid()
			if s.pid:
				s._try_rcon()
				s.stop()
		run.unlock()


def cmd_run(a):
	run = Run(a.run)
	if os.path.exists(run.state_path):
		sys.exit(f"run {a.run} exists; use resume, or pick a new name")
	os.makedirs(run.dir, exist_ok=True)
	importlib.import_module(a.plan)  # fail early on a bad plan
	run.state = new_state(a)
	run.save()
	execute(run)


def new_options(a):
	return {"groups": a.groups.split(",") if a.groups else None, "only": a.only.split(",") if a.only else None,
			"feature": a.feature.split(",") if a.feature else None, "scale": a.scale,
			"include_disabled": a.include_disabled, "hang_s": a.hang_s, "keep_srv": a.keep_srv}


def new_state(a):
	return {"plan": a.plan, "created": int(time.time()), "status": "running", "groups": {}, "scenarios": {},
			"options": new_options(a)}


# ---------------------------------------------------------------- soak (performance-and-server #46)
# A soak is a folder of ordinary runs, RUN/r01, RUN/r02 ...: every round boots a fresh server, so a failed round costs
# only itself, and `resume RUN/r03` still works. soak.json keeps the plan, the deadline and the rounds done.

def picked_groups(a, options):
	"""Groups of the plan that still hold a chosen scenario, so a round never boots a server for nothing."""
	return [g["id"] for g in plan_groups(a.plan, options) if any(selected(sc, options) for sc in expand(g["scenarios"]))]


def cmd_soak(a):
	base = os.path.join(RUNS, a.run)
	soak_path = os.path.join(base, "soak.json")
	groups = picked_groups(a, new_options(a))
	if not groups:
		sys.exit("no scenario matches; see: perf_suite.py features " + a.plan)
	a.groups = ",".join(groups)
	if os.path.exists(soak_path):
		with open(soak_path) as fh:
			soak = json.load(fh)
	else:
		os.makedirs(base, exist_ok=True)
		soak = {"plan": a.plan, "started": int(time.time()), "hours": a.hours, "rounds": a.rounds, "done": []}
	deadline = time.time() + a.hours * 3600 if a.hours else None
	failed_in_row = 0
	while not STOP["flag"]:
		n = len(soak["done"]) + 1
		if a.rounds and n > a.rounds or deadline and time.time() >= deadline:
			break
		if failed_in_row >= 3:
			soak["stopped"] = "three rounds in a row without one good scenario"
			break
		run = Run(f"{a.run}/r{n:02d}")
		if os.path.exists(run.state_path):  # the runner was killed inside this round
			run.load()
			run.state["status"] = "running"
			run.log("resume")
		else:
			os.makedirs(run.dir, exist_ok=True)
			run.state = new_state(a)
			run.save()
		try:
			execute(run)
		except Exception as e:  # recorded in the round's state; the next round starts clean
			run.log(f"round ended with {e!r}")
		if STOP["flag"]:
			break  # the round stays open: the same soak command goes on with it
		good = any(r.get("status") == "ok" for r in read_results(run.dir))
		failed_in_row = 0 if good else failed_in_row + 1
		soak["done"].append({"round": n, "ended": int(time.time()), "status": run.state["status"]})
		with open(soak_path, "w") as fh:
			json.dump(soak, fh, indent=1)
		write_soak(base, a.run, soak)
	with open(soak_path, "w") as fh:
		json.dump(soak, fh, indent=1)
	print(write_soak(base, a.run, soak))
	print(bundle(a.run))


def write_soak(base, name, soak):
	"""soak.md: each scenario across the rounds, first against last, and every server that ended unasked."""
	per, endings = {}, []
	for d in soak["done"]:
		for r in read_results(os.path.join(base, f"r{d['round']:02d}")):
			per.setdefault(r["id"], []).append((d["round"], r))
			if r.get("ending"):
				endings.append((d["round"], r))
	out = [f"# Soak {name}", "", f"Plan {soak['plan']}, {len(soak['done'])} rounds."]
	if soak.get("stopped"):
		out.append(f"Stopped early: {soak['stopped']}.")
	out += ["", "| ID | Scenario | OK | Failed | MSPT mean first | last | worst | p95 worst | heap floor first | last |",
			"|---|---|---|---|---|---|---|---|---|---|"]
	for sid, rows in per.items():
		ok = [r.get("window") or {} for _, r in rows if r.get("status") == "ok"]
		means = [w["mspt_mean"] for w in ok if w.get("mspt_mean") is not None]
		p95 = [w["mspt_p95"] for w in ok if w.get("mspt_p95") is not None]
		heap = [w["heap_floor_mb"] for w in ok if w.get("heap_floor_mb") is not None]
		out.append(f"| {sid} | {rows[0][1].get('title', '')} | {len(ok)} | {len(rows) - len(ok)} | "
				   f"{means[0] if means else ''} | {means[-1] if means else ''} | {max(means) if means else ''} | "
				   f"{max(p95) if p95 else ''} | {heap[0] if heap else ''} | {heap[-1] if heap else ''} |")
	if endings:
		out += ["", "## Servers that ended unasked", "", "| Round | ID | Cause | Found |", "|---|---|---|---|"]
		for n, r in endings:
			e = r["ending"]
			out.append(f"| {n} | {r['id']} | {e.get('cause')} | {'; '.join(e.get('found', []))} |")
	path = os.path.join(base, "soak.md")
	with open(path, "w") as fh:
		fh.write("\n".join(out) + "\n")
	return path


TEXT_EXT = (".md", ".json", ".jsonl", ".log", ".txt", ".csv", ".tsv")


def bundle(name, jfr=False):
	"""RUN.zip beside the run: reports, results, logs, endings and tick logs. Never the server folder, the RCON secret or
	the pid file; recordings only with --jfr. The home folder's path becomes ~ in text files."""
	base = os.path.join(RUNS, name)
	if not os.path.isdir(base):
		sys.exit(f"no run {name}")
	out = base.rstrip("/") + ".zip"
	home = os.path.expanduser("~").encode()
	with zipfile.ZipFile(out + ".tmp", "w", zipfile.ZIP_DEFLATED) as z:
		for d, subdirs, files in os.walk(base):
			subdirs[:] = sorted(x for x in subdirs if x != "srv" and (jfr or x != "jfr"))
			for f in sorted(files):
				if f in ("rcon.secret", "runner.pid") or f.endswith(".zip") or not jfr and f.endswith(".jfr"):
					continue
				path = os.path.join(d, f)
				arc = os.path.join(os.path.basename(base), os.path.relpath(path, base))
				if f.endswith(TEXT_EXT):
					with open(path, "rb") as fh:
						z.writestr(arc, fh.read().replace(home, b"~"))
				else:
					z.write(path, arc)
	os.replace(out + ".tmp", out)
	return out


def cmd_bundle(a):
	print(bundle(a.run, a.jfr))


def cmd_features(a):
	for group in importlib.import_module(a.plan).GROUPS:
		print(f"== group {group['id']}: {group.get('title')}")
		for sc in group["scenarios"]:
			off = "" if sc.get("enabled", True) else "  (off; --include-disabled)"
			more = f"  [{', '.join(sc['features'])}]" if sc.get("features") else ""
			print(f"   {sc['id']:8} {sc.get('title', '')}{more}{off}")


def cmd_resume(a):
	run = Run(a.run)
	run.load()
	run.state["status"] = "running"
	run.log("resume")
	execute(run)


def cmd_status(a):
	run = Run(a.run)
	run.load()
	st = run.state
	print(f"{a.run}: plan {st['plan']}, {st['status']}")
	for gid, g in st["groups"].items():
		print(f"  group {gid}: {g['status']}, boots {len(g.get('boots', []))}, pregen {g.get('pregen_s')}")
	for sid, s in st["scenarios"].items():
		print(f"  {sid}: {s['status']} ({s['attempts']} attempts)")
	for rid, r in st.get("ramps", {}).items():
		print(f"  ramp {rid}: stopped, {r['reason']} (fault x{r['fault_step']}, last good x{r['last_good']})")


ID_RE = None
VANILLA_ENTITIES = {"minecraft:item", "minecraft:tnt", "minecraft:zombie", "minecraft:skeleton", "minecraft:spider",
					"minecraft:creeper", "minecraft:villager"}
VANILLA_DIMENSIONS = {"minecraft:overworld", "minecraft:the_nether", "minecraft:the_end"}


def known_ids():
	"""Every id the dumps in kubejs/exported show (items by mod, block / entity / fluid tags, effects,
	biomes, loot tables, tag names, the entities spawn eggs name)."""
	ids = VANILLA_ENTITIES | VANILLA_DIMENSIONS
	ex = os.path.join(INST, "kubejs/exported")
	for p in glob.glob(os.path.join(ex, "items_by_mod/*.json")):
		with open(p) as fh:
			ids.update(json.load(fh).get("items", []))
	for name in ("block_tags_by_block", "entity_type_tags_by_entity_type"):
		p = os.path.join(ex, "tags", name + ".json")
		if os.path.exists(p):
			with open(p) as fh:
				for per_ns in json.load(fh).values():
					ids.update(per_ns)
	for name in ("fluids.json", "biome_data.json", "tags/block_tags.json", "tags/entity_type_tags.json", "tags/item_tags.json"):
		p = os.path.join(ex, name)
		if os.path.exists(p):
			with open(p) as fh:
				ids.update(json.load(fh))
	p = os.path.join(ex, "mob_effects.json")
	if os.path.exists(p):
		with open(p) as fh:
			for per_ns in json.load(fh).values():
				ids.update(per_ns)
	# entities in no entity tag: NS:spawn_egg_X and NS:X_spawn_egg name them
	for x in list(ids):
		ns, _, path = x.partition(":")
		if path.startswith("spawn_egg_"):
			ids.add(f"{ns}:{path[10:]}")
		elif path.endswith("_spawn_egg"):
			ids.add(f"{ns}:{path[:-10]}")
	for p in glob.glob(os.path.join(ex, "loot_tables/*.json")):
		with open(p) as fh:
			ids.update(f"{os.path.basename(p)[:-5]}:{k}" for k in json.load(fh))
	return ids


def ids_in(cmd):
	import re
	global ID_RE
	if ID_RE is None:
		# namespaced ids, not inside selectors' tag= values or JSON keys like "creativecompat:corpse":{...}
		ID_RE = re.compile(r'(?<![\w":/.-])([a-z][a-z0-9_.-]*:[a-z_][a-z0-9_/.-]*)(?![\w"]*":)')
	return set(ID_RE.findall(cmd))


def cmd_plan(a):
	"""Dry print: every (expanded) scenario's commands as the runner would send them, no server."""
	from rcon import MAX_COMMAND
	options = {"groups": a.groups.split(",") if a.groups else None, "only": a.only.split(",") if a.only else None,
			   "include_disabled": a.include_disabled}
	gs = {"spawn": [0, -60, 0]}
	ids = known_ids() if a.check_ids else None
	too_long, unknown, total = [], {}, 0
	for group in plan_groups(a.plan, options):
		print(f"== group {group['id']}: {group.get('title')} (world {group['world']})")
		for c in as_list(group.get("init"), Ctx(gs, a.scale)):
			print(f"   init  {c}")
		for sc in expand(group["scenarios"]):
			if not selected(sc, options):
				continue
			if sc.get("ramp_of"):
				ctx = Ctx(gs, a.scale * sc["ramp_step"], sc["ramp_i"], sc["ramp_step"])
			else:
				ctx = Ctx(gs, a.scale)
			head = (f"-- {sc['id']}: {sc.get('title')}  kind {sc.get('kind', 'window')}, settle {sc.get('settle', 60)} s, "
					f"measure {sc.get('measure', 120)} s, scale {ctx.scale}")
			if sc.get("ramp_of"):
				head += f", ramp {sc['ramp_of']} step x{sc['ramp_step']}, site row {sc['ramp_i']}"
			print(head)
			for phase in ("prep", "setup", "start", "probe", "teardown"):
				cmds = as_list(sc.get(phase), ctx)
				total += 0 if phase == "probe" else len(cmds)
				longest = max((len(c) for c in cmds), default=0)
				if cmds:
					print(f"   {phase}: {len(cmds)} commands, longest {longest} chars")
				shown = cmds if a.full or len(cmds) <= 2 * a.head else cmds[:a.head] + [None] + cmds[len(cmds) - a.head:]
				for c in shown:
					print(f"     ... {len(cmds) - 2 * a.head} more" if c is None else f"     {c}")
				for c in cmds:
					if len(c) > MAX_COMMAND:
						too_long.append((sc["id"], len(c), c[:80]))
					if ids is not None:
						for x in ids_in(c):
							if x not in ids:
								unknown.setdefault(x, set()).add(sc.get("ramp_of", sc["id"]))
	print(f"\n{total} commands in all")
	for sid, n, c in too_long:
		print(f"TOO LONG {sid}: {n} chars > {MAX_COMMAND}: {c}...")
	if ids is not None:
		for x, where in sorted(unknown.items()):
			print(f"NOT IN DUMPS {x} ({', '.join(sorted(where))})")
		print(f"id check: {len(unknown)} ids not found in kubejs/exported")
	if too_long:
		sys.exit(1)


def read_results(run_dir):
	rows = []
	p = os.path.join(run_dir, "results.jsonl")
	if os.path.exists(p):
		with open(p) as fh:
			rows = [json.loads(l) for l in fh if l.strip()]
	return rows


def cmd_report(a):
	run = Run(a.run)
	path, out = write_summary(run.dir, a.run, a.baseline)
	print(path)
	print("\n".join(out[:60]))


def write_summary(run_dir, name, baseline=None):
	"""summary.md from every row of results.jsonl; the runner rewrites it after each result."""
	rows = read_results(run_dir)
	base = {}
	if baseline:
		for r in read_results(os.path.join(RUNS, baseline)):
			if r.get("status") == "ok" and r.get("window"):
				base[r["id"]] = r["window"]
	out = [f"# Perf suite run {name}", "", "| ID | Scenario | Status | MSPT mean | p95 | p99 | max | >50 ms | TPS | "
		   "entities | heap floor MB | extra | vs baseline (mean / p95) |", "|---|---|---|---|---|---|---|---|---|---|---|---|---|"]
	for r in rows:
		w = r.get("window") or {}
		extra = []
		for k in ("wall_s", "save_flush_s", "reload_cmd_s", "reload_log_quiet_s"):
			if k in r and k != "wall_s":
				extra.append(f"{k} {r[k]}")
		if r.get("done"):
			extra.append(f"boot {r.get('wall_s')} s, {r['done'][:40]}")
		if r.get("boots"):
			extra.append("restarts " + ", ".join(f"{b.get('wall_s')} s" for b in r["boots"]))
		if r.get("contended"):
			extra.append("CONTENDED")
		if r.get("ramp_stop"):
			rs = r["ramp_stop"]
			extra.append(f"RAMP STOP: {rs['reason']} (last good x{rs['last_good']})")
		if w.get("cut_short"):
			extra.append("window cut short")
		if r.get("ending"):
			extra.append("ended: " + str(r["ending"].get("cause")) + " " + "; ".join(r["ending"].get("found", [])))
		b = base.get(r["id"])
		vs = ""
		if b and w.get("mspt_mean") is not None and b.get("mspt_mean"):
			vs = f"{w['mspt_mean'] - b['mspt_mean']:+.2f} / {(w.get('mspt_p95') or 0) - (b.get('mspt_p95') or 0):+.2f} ms"
		out.append(f"| {r['id']} | {r.get('title', '')} | {r['status']} | {w.get('mspt_mean', '')} | "
				   f"{w.get('mspt_p95', '')} | {w.get('mspt_p99', '')} | {w.get('mspt_max', '')} | "
				   f"{w.get('over_50ms', '')} | {w.get('tps', '')} | {w.get('entities_mean', '')} | "
				   f"{w.get('heap_floor_mb', '')} | {'; '.join(extra)} | {vs} |")
	for r in rows:
		if r.get("parts"):
			out += ["", f"## {r['id']} parts ({r.get('title')})", "", "| part | wall s | MSPT mean | p95 | max | over 50 ms |",
					"|---|---|---|---|---|---|"]
			for s in r["parts"]:
				out.append(f"| {s['part']} | {s['wall_s']} | {s['mspt_mean']} | {s['mspt_p95']} | {s['mspt_max']} | "
						   f"{s['over_50ms']} |")
		if r.get("slices"):
			out += ["", f"## {r['id']} slices ({r.get('title')})", "", "| from s | MSPT mean | p95 | max | heap floor MB | entities |",
					"|---|---|---|---|---|---|"]
			for s in r["slices"]:
				out.append(f"| {s['from_s']} | {s['mspt_mean']} | {s['mspt_p95']} | {s['mspt_max']} | "
						   f"{s.get('heap_floor_mb', '')} | {s.get('entities_mean', '')} |")
	path = os.path.join(run_dir, "summary.md")
	with open(path + ".tmp", "w") as fh:
		fh.write("\n".join(out) + "\n")
	os.replace(path + ".tmp", path)
	return path, out


def main():
	ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
	sub = ap.add_subparsers(dest="what", required=True)
	for name, fn in (("run", cmd_run), ("soak", cmd_soak)):
		r = sub.add_parser(name)
		r.add_argument("plan")
		r.add_argument("run")
		r.add_argument("--groups")
		r.add_argument("--only")
		r.add_argument("--feature", help="words; a scenario with one of them in its id, title or features list is chosen")
		r.add_argument("--scale", type=int, default=1)
		r.add_argument("--include-disabled", action="store_true")
		r.add_argument("--hang-s", type=int, default=120)
		r.add_argument("--keep-srv", action="store_true")
		if name == "soak":
			r.add_argument("--hours", type=float, help="no new round after this time; the round under way finishes")
			r.add_argument("--rounds", type=int)
		r.set_defaults(fn=fn)
	p = sub.add_parser("features")
	p.add_argument("plan")
	p.set_defaults(fn=cmd_features)
	p = sub.add_parser("bundle")
	p.add_argument("run")
	p.add_argument("--jfr", action="store_true", help="with the flight recordings")
	p.set_defaults(fn=cmd_bundle)
	for name, fn in (("resume", cmd_resume), ("status", cmd_status)):
		p = sub.add_parser(name)
		p.add_argument("run")
		p.set_defaults(fn=fn)
	p = sub.add_parser("plan", help="dry print of a plan's commands (ramps expanded), no server")
	p.add_argument("plan")
	p.add_argument("--groups")
	p.add_argument("--only")
	p.add_argument("--scale", type=int, default=1)
	p.add_argument("--include-disabled", action="store_true")
	p.add_argument("--full", action="store_true", help="every command (default: first and last --head per phase)")
	p.add_argument("--head", type=int, default=3)
	p.add_argument("--check-ids", action="store_true", help="list namespaced ids missing from kubejs/exported dumps")
	p.set_defaults(fn=cmd_plan)
	p = sub.add_parser("report")
	p.add_argument("run")
	p.add_argument("--baseline")
	p.set_defaults(fn=cmd_report)
	a = ap.parse_args()
	if a.what == "soak" and not a.hours and not a.rounds:
		ap.error("soak needs --hours or --rounds")
	a.fn(a)


if __name__ == "__main__":
	main()
