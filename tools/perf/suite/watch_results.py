#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""One short line per perf suite result: id, status, window mean / max tick, max entities, heap floor, ramp stop.

  watch_results.py RUN            print every result so far, then exit
  watch_results.py RUN --follow   print only new results as they land, until the runner pid in --pid ends
"""
import json
import os
import sys
import time

INST = os.path.dirname(os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))))


def line(d):
	w = d.get("window") or {}
	extra = " ".join(f"{k}={d[k]}" for k in ("ramp_stop", "contended") if d.get(k))
	return (f"{d.get('id')} {d.get('status')} mspt={w.get('mspt_mean')} max={w.get('mspt_max')} "
			f"over50={w.get('over_50ms')} ent={w.get('entities_max')} heapfloor={w.get('heap_floor_mb')} {extra}").strip()


def main():
	run = sys.argv[1]
	path = os.path.join(INST, "perf/suite", run, "results.jsonl")
	follow = "--follow" in sys.argv
	pid = int(sys.argv[sys.argv.index("--pid") + 1]) if "--pid" in sys.argv else None
	pos = 0
	if follow and os.path.exists(path):
		pos = os.path.getsize(path)
	while True:
		if os.path.exists(path):
			with open(path) as fh:
				fh.seek(pos)
				for raw in fh:
					try:
						print(line(json.loads(raw)), flush=True)
					except ValueError:
						pass
				pos = fh.tell()
		if not follow:
			return 0
		if pid is not None:
			try:
				os.kill(pid, 0)
			except OSError:
				print(f"runner {pid} ended", flush=True)
				return 0
		time.sleep(15)


if __name__ == "__main__":
	sys.exit(main())
