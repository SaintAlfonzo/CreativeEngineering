#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Offline tests of qprecheck.py, the dead-id gate in qlint.lint() and qrehearse.py (tools/test_qprecheck.sh)."""
import json
import os
import sys
import tempfile
from pathlib import Path

_T = tempfile.TemporaryDirectory()
TMP = Path(_T.name)
os.environ["QDRIVE_RUNS"] = str(TMP / "runs")
sys.path.insert(0, str(Path(__file__).resolve().parent))
import qlint  # noqa: E402
import qprecheck as q  # noqa: E402
import qrehearse  # noqa: E402

q.shapes = lambda: {"_nbt": {"minecraft:iron_pickaxe": 1},
					"uses": {"n": 99, "keys": {k: [99, 0, 0] for k in ("id", "alone", "shared", "item")}, "last": {"shared": 9}}}
q.known_roots = lambda: q.VANILLA | {"cdevtest", "pbot", "cwgspawnbox", "chunky"}
q.boots = lambda: [(["mixin ERROR noise", "Done (1s)!"], ["[itemMerges] 3 merged"], ["server line"])] * 3
HEAD = "@@section 1\n@@title t\n@@date %s\n@@jars creativecommon\n\n## SQ-ZZ-01 | a\n%s\n"


def codes(steps, date="2026-12-05"):
	p = TMP / "t.qb"
	p.write_text(HEAD % (date, steps))
	return {(x[0], x[1], x[2]) for x in qlint.lint(str(p), {})}


def has(steps, sev, code, rid="SQ-ZZ-01", date="2026-12-05"):
	got = codes(steps, date)
	assert (sev, code, rid) in got, "%r: no %s %s in %s" % (steps, sev, code, got)


def clean(steps, code):
	got = codes(steps)
	assert not any(x[1] == code for x in got), "%r: false %s in %s" % (steps, code, got)


SPAWN = "> pbot spawn qa 1 -60 1 minecraft:overworld survival\n"
has("> setblock 0 -60 0 farmersdelight:does_not_exist", "E", "dead-id")
has("> cespawnboxx 1 2 3", "W", "command")
has("> execute positioned 0 0 0 run cespawnboxx", "W", "command")
clean("> execute positioned 0 0 0 run cwgspawnbox", "command")
clean("> chunky radius 400", "command")
has("> cdevtest nosuch 1 2 3", "E", "verb")
has("> cdevtest uses minecraft:stick max=3000", "E", "verb")
clean("> cdevtest recipes stick max=3000", "verb")
has(SPAWN + "> cdevtest use 1 -60 1 as=qa stand=1,-60,1", "E", "verb")
has(SPAWN + "> cdevtest use 1 -60 1 as=qa sneak", "E", "verb")
clean("> cdevtest nosuch 1 2 3\nexpect error=", "verb")
has("> cdevtest count 0 -60 0 112 -10 112 minecraft:dirt", "E", "box")
has("> cdevtest count {P-32} -64 {P-32} {P+32} 319 {P+32} minecraft:dirt", "E", "box")
clean("> cdevtest count 0 -60 0 9 -50 9 minecraft:dirt", "box")
has("> cdevtest uses minecraft:stick\nexpect verb=uses .*n=0", "E", "reply")
clean("> cdevtest uses minecraft:stick\nexpect verb=uses .*alone=0 shared=0", "reply")
has("> cdevtest uses minecraft:stick\nexpect verb=uses item=minecraft:iron_pickaxe\\*1 alone", "W", "reply")
has("> cdevtest use 1 -60 1 as=qa", "E", "bot")
has(SPAWN + "restart\n> cdevtest use 1 -60 1 as=qa", "E", "bot")
clean(SPAWN + "> cdevtest use 1 -60 1 as=qa", "bot")
has("kjsexpect \\[itemMerges\\]", "E", "kjslog")
has("bootreject ERROR noise", "W", "noise")
has("> say x\ncapture F (\\d+)\nexpect pos={F}", "E", "brace")
has("look all fine", "W", "look")
has("@odds 0.1 10\n> say x", "E", "odds")
clean("@odds 0.1 60\n> say x", "odds")
has("> summon villager 0 -60 0", "E", "villager")
has("> execute if entity @e[type=minecraft:villager]", "E", "villager")
has("> summon villager 0 -60 0", "W", "villager", date="2026-12-01")
clean("> summon mca:male_villager 0 -60 0", "villager")
clean("@absent minecraft:villager (converts)\n> summon villager 0 -60 0", "villager")
two = SPAWN + "\n## SQ-ZZ-02 | b\n> cdevtest use 1 -60 1 as=qa"
has(two, "E", "self", "SQ-ZZ-02")
has(two, "W", "self", "SQ-ZZ-02", "2026-12-01")
assert q.verbs()[1] == 262144 and len(q.verbs()[0]) > 30, "verbs not read from the source"

# rehearsal: never-passed short rows first, then the plan without what the rehearsal settled
(TMP / "runs/old/s0_res/verdicts").mkdir(parents=True)
(TMP / "runs/reh/s0_res/verdicts").mkdir(parents=True)


def verdict(run, rid, v):
	(TMP / "runs" / run / "s0_res/verdicts" / (rid + ".json")).write_text(json.dumps({"id": rid, "verdict": v, "started": run}))


qb = TMP / "r.qb"
qb.write_text(HEAD % ("2026-12-05", "> say x\n## SQ-ZZ-02 | b\n> say x\n## SQ-ZZ-03 | c\nsleep 9999\n## SQ-ZZ-04 | d\n> say x"))
verdict("old", "SQ-ZZ-01", "PASS")
verdict("old", "SQ-ZZ-02", "BATCH-FAULT")
plan = TMP / "p.json"
plan.write_text(json.dumps([{"id": "SQ-ZZ-0%d" % i, "file": str(qb), "section": 1, "phase": "server"} for i in (1, 2, 3, 4)]))
qrehearse.main([str(plan)])
ids = [x["id"] for x in json.loads((TMP / "p.rehearse.json").read_text())]
assert ids == ["SQ-ZZ-02", "SQ-ZZ-04"], ids
verdict("reh", "SQ-ZZ-02", "PASS")
verdict("reh", "SQ-ZZ-04", "BATCH-FAULT")
qrehearse.main([str(plan), "--rest", "reh"])
ids = [x["id"] for x in json.loads((TMP / "p.rest.json").read_text())]
assert ids == ["SQ-ZZ-01", "SQ-ZZ-03", "SQ-ZZ-04"], ids
print("qprecheck tests: all passed")
