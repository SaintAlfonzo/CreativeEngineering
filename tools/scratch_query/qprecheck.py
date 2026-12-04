#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Write-time checks of batch rows against what the server really accepts and prints (generators-and-tests #36).

`qrun.py lint` and qprescreen.py run these through qlint.lint(); `qrun.py run` and the drive do not, so a fault here
never stops a running drive. Knowledge is read from the source and from saved runs, never from a hand-kept list:
/cdevtest verbs, options and the box cap from creativeDevtools' Java; reply fields from perf/runs/*/sNN_res/rows/*.log
(cached in jar_archive/reply_shapes.json, rebuilt after 2 days); boot and KubeJS lines from the newest saved servers.

Codes (E = the row will fault, W = probably):
  E verb       /cdevtest verb or option the source does not have, or stand= / sneak together with as=
  W command    a command that vanilla, our source, the probes and the rows that passed in the last 30 days do not have
               (renamed or removed)
  E box        /cdevtest box scan over the block cap
  E reply      a check on `verb=X` names a field that verb never prints
  W reply      a value followed by a space or $ where real replies go on (`*1{Damage:0}`), or $ after a field that is
               never the last one
  E kjslog     kjsexpect for a line only startup scripts print (they go to startup.log, use bootexpect)
  W noise      bootreject / kjsreject, or a reject / waitlog after a restart, that matches a line every recent boot prints
  E bot        a bot is used but no selected row before this step spawned it (a restart removes bots)
  E brace      {NAME} of a capture in a check: only commands, shell and waitlog are substituted
  W toml       a config edit writes a whole number to a decimal key, or names a section the file does not have
  W world      a shell step reads the folder `world`: the drive's level-name differs, read it from server.properties
  W look       a look with no step before it that prints anything
  W echo       a reject that matches the row's own command
  W modset     a command names a mod whose jar the row's mod set leaves out
  villager     the row summons or selects minecraft:villager, or switches Minecraft Comes Alive's villagers off (ST-1): the
               pack's villagers are MCA's. Summon mca:male_villager or mca:female_villager, select #zq:villagers. E in
               sections dated SELF_FROM or later, else W; not with a mod set without MCA, or `@absent minecraft:villager`
  E odds       @odds P N: the chance that N tries at P all miss is over 1%
  self         the row leans on a bot, capture, marker or forceload of another row. E in sections dated SELF_FROM or
               later, else W. Rows of @boot 2 and up are exempt: the drive always brings the lower boots' rows along
"""
import glob
import json
import os
import re
import sys
import time
import zipfile
from collections import Counter, defaultdict
from functools import lru_cache
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
RUNS = ROOT / "perf/runs"
JAVA = ROOT / "development/creativeDevtools/src/main/java/com/SaintAlfonzo/creativedevtools/test"
SHAPES = ROOT / "jar_archive/reply_shapes.json"
SELF_FROM = "2026-12-05"
CHECKS = ("expect", "reject", "count", "bootexpect", "bootreject", "kjsexpect", "kjsreject")


# ---------------------------------------------------------------- what the source accepts

@lru_cache(maxsize=1)
def verbs():
	"""({verb: {'opts', 'flags', 'box', 'keys'}}, box cap) from the TestCommand.add calls and the methods they name."""
	out, cap, body, adds = {}, 0, {}, []
	for f in sorted(JAVA.glob("*.java")):
		t = f.read_text(errors="replace")
		m = re.search(r"long MAX_BOX = ([\d_]+)", t)
		if m:
			cap = int(m.group(1).replace("_", ""))
		for m in re.finditer(r"^\t(?:(?:public|private|protected|static|final) )*[\w<>\[\], .?]+ (\w+)\([^;{]*\)[^;{]*\{(.*?)^\t\}",
							 t, re.M | re.S):
			body[f.stem, m.group(1)] = body.get((f.stem, m.group(1)), "") + m.group(2)
		for m in re.finditer(r'\badd\("(\w+)", *(?:(\w+)::(\w+)|c ->)((?: *, *"\w+")*)', t):
			adds.append((f.stem, m.group(1), m.group(2), m.group(3), re.findall(r'"(\w+)"', m.group(4) or "")))

	def closure(cls, name, seen):
		if (cls, name) in seen or (cls, name) not in body:
			return ""
		seen.add((cls, name))
		b = body[cls, name]
		for m in re.finditer(r"(?:\b(Test\w+)\.)?\b(\w+)\(", b):
			b += closure(m.group(1) or cls, m.group(2), seen)
		return b
	for cls, verb, c2, meth, flags in adds:
		if not meth:
			out[verb] = {"opts": None, "flags": flags, "box": False, "keys": set()}
			continue
		b = closure(c2, meth, set())
		known = re.findall(r"checkOpts\(([^)]*)\)", b)
		# a verb that waits prints its end line from the class's tick method, which the verb never calls
		b += "".join(v for (c, m), v in body.items() if c == c2 and m.startswith("tick"))
		out[verb] = {"opts": set(re.findall(r'"(\w+)"', " ".join(known))) if known else None, "flags": flags,
					 "box": "MAX_BOX" in b, "keys": set(re.findall(r'kv\("(\w+)"', b))}
	return out, cap


# ---------------------------------------------------------------- what real runs printed

def _fields(rest):
	"""[(key, value)] of a reply line; a value runs to the next ` key=` outside brackets and quotes."""
	return re.findall(r'(?:^| )(\w+)=((?:"(?:[^"\\]|\\.)*"|\{.*?\}(?= \w+=|$)|[^ ])*)', rest)


@lru_cache(maxsize=1)
def shapes():
	"""{verb: {'n', 'keys': {key: [lines, values with a *N suffix, plain id values]}, 'last': {key: lines}}, '_nbt':
	{item ids that are always printed with NBT after the count}}"""
	try:
		if time.time() - SHAPES.stat().st_mtime < 2 * 86400:
			return json.loads(SHAPES.read_text())
	except (OSError, ValueError):
		pass
	out, ids = {}, {}
	old = time.time() - 14 * 86400
	for p in glob.glob(str(RUNS / "*/*_res/rows/*.log")):
		try:
			if os.path.getmtime(p) < old:
				continue
			text = open(p, errors="replace").read()
		except OSError:
			continue
		for verb, rest in re.findall(r"\[cdevtest\] verb=(\w+) (.*)", text):
			if "error=" in rest:
				continue
			v = out.setdefault(verb, {"n": 0, "keys": {}, "last": {}})
			v["n"] += 1
			fs = _fields(rest.strip())
			for k in set(re.findall(r"\b(\w+)=", rest)):
				v["keys"].setdefault(k, [0, 0, 0])[0] += 1
			for i, n, nbt in re.findall(r"\b([a-z0-9_.]+:[a-z0-9_/.]+)\*(\d+)(\{)?", rest):
				ids.setdefault(i, [0, 0])[bool(nbt)] += 1
			for k, val in fs:
				if re.match(r"[a-z0-9_.]+:[a-z0-9_/.]+\*\d", val):
					v["keys"][k][1] += 1
				elif re.fullmatch(r"[a-z0-9_.]+:[a-z0-9_/.]+", val):
					v["keys"][k][2] += 1
			if fs:
				v["last"][fs[-1][0]] = v["last"].get(fs[-1][0], 0) + 1
	out["_nbt"] = {i: 1 for i, (plain, nbt) in ids.items() if nbt and not plain}
	try:
		tmp = SHAPES.with_suffix(".tmp%d" % os.getpid())
		tmp.write_text(json.dumps(out))
		os.replace(tmp, SHAPES)
	except OSError:
		pass
	return out


@lru_cache(maxsize=1)
def boots():
	"""[(boot lines, startup.log lines, server.log lines)] of the three newest finished full-pack boots."""
	out = []
	logs = sorted(glob.glob(str(RUNS / "*/s*/srv/logs/latest.log")), key=os.path.getmtime, reverse=True)
	for p in logs[:40]:
		d = Path(p).parent
		if (d.parent.parent / "modset.json").exists():
			continue
		lines = open(p, errors="replace").read().splitlines()
		done = next((i for i, l in enumerate(lines) if "Done (" in l), None)
		if done is None:
			continue

		def rd(name):
			try:
				return (d / "kubejs" / name).read_text(errors="replace").splitlines()
			except OSError:
				return []
		out.append((lines[:done + 1], rd("startup.log"), rd("server.log")))
		if len(out) == 3:
			break
	return out


def _in_all(rx, which):
	bs = boots()
	return len(bs) >= 2 and all(any(rx.search(l) for l in b[which]) for b in bs)


VANILLA = set("""advancement attribute ban ban-ip banlist bossbar clear clone data datapack debug defaultgamemode deop
difficulty effect enchant execute experience fill forceload function gamemode gamerule give help item jfr kick kill list
locate loot me msg op pardon pardon-ip particle perf place playsound publish recipe reload save-all save-off save-on say
schedule scoreboard seed setblock setidletimeout setworldspawn spawnpoint spectate spreadplayers stop stopsound summon tag
team teammsg teleport tell tellraw time title tm tp trigger w warden_spawn_tracker weather whitelist worldborder xp
forge kubejs""".split())
ROOTS = ROOT / "jar_archive/command_roots.json"


def roots_of(cmd):
	"""Command names of one console line: its own and the one an execute chain runs."""
	c = cmd.strip().lstrip("/")
	m = re.match(r"execute\b.* run /?(\S+)", c)
	return [x for x in (c.split(" ", 1)[0], m and m.group(1)) if x and re.fullmatch(r"[A-Za-z][\w:-]*", x)]


@lru_cache(maxsize=1)
def known_roots():
	"""Command names that exist: vanilla, every literal in our Java and KubeJS source, the probes, and third-party ones learned from
	rows that passed in the last 30 days without an "Unknown or incomplete command" in their log."""
	import qrun
	out = set(VANILLA) | set(qrun.probe_map())
	for top in [*(ROOT / "development").glob("*/src"), *(ROOT / "development").glob("*/members/*/src"), ROOT / "kubejs"]:
		for d, _, names in os.walk(top):
			for n in names:
				if n.endswith((".java", ".js")):
					t = open(os.path.join(d, n), errors="replace").read()
					if "literal(" in t:
						out.update(re.findall(r"""literal\(['"]([\w-]+)['"]\)""", t))
	try:
		if time.time() - ROOTS.stat().st_mtime < 2 * 86400:
			return out | set(json.loads(ROOTS.read_text()))
	except (OSError, ValueError):
		pass
	steps, learned = {}, set()
	for p in glob.glob(str(RUNS / "*/*_res/verdicts/*.json")):
		if os.path.getmtime(p) < time.time() - 30 * 86400:
			continue
		try:
			d = json.loads(Path(p).read_text())
			if d.get("verdict") != "PASS" or not os.path.exists(d["batch"]):
				continue
			log = (Path(p).parents[1] / d["log"]).read_text(errors="replace")
		except (OSError, ValueError, KeyError, TypeError):
			continue
		if "Unknown or incomplete command" in log:
			continue
		if d["batch"] not in steps:
			steps[d["batch"]] = {r["id"]: r for r in qrun.parse(d["batch"], errors=[])}
		for w, a, _ in steps[d["batch"]].get(d["id"], {"steps": ()})["steps"]:
			if w.rpartition(":")[2] == "cmd":
				learned.update(roots_of(a))
	try:
		ROOTS.write_text(json.dumps(sorted(learned)))
	except OSError:
		pass
	return out | learned


# ---------------------------------------------------------------- config files and mod sets

@lru_cache(maxsize=None)
def toml_keys(name):
	"""{section: {key: value text}} of an instance config file, or None."""
	p = ROOT / (name if "/" in name else "config/" + name)
	if not p.is_file():
		return None
	out, sec = {"": {}}, ""
	for l in p.read_text(errors="replace").splitlines():
		m = re.match(r"\s*\[([^\[\]]+)\]\s*$", l)
		if m:
			sec = m.group(1).replace('"', "").strip()
			out.setdefault(sec, {})
			continue
		m = re.match(r'\s*"?([^"=#]+?)"?\s*=\s*(.+)', l)
		if m:
			out[sec][m.group(1)] = m.group(2).split("#")[0].strip()
	return out


def toml_edit(name, sec, key, val):
	"""(sev, message) of one config edit, or None."""
	t = toml_keys(name)
	if t is None or not name.endswith(".toml"):
		return None
	sec = "" if sec in ("-", "") else sec.replace('"', "").strip()
	if sec not in t:
		return "W", "%s has no section [%s]" % (name, sec)
	have = t[sec].get(key)
	if have and re.fullmatch(r"-?\d+\.\d+", have) and re.fullmatch(r"-?\d+", val.strip()):
		return "W", "%s %s is a decimal (%s): write %s.0, Forge may reset a whole number" % (name, key, have, val.strip())
	return None


@lru_cache(maxsize=1)
def jar_mods(folder=None):
	"""{jar name: {mod ids}} of mods/ (or FOLDER)."""
	out = {}
	for j in Path(folder or ROOT / "mods").glob("*.jar"):
		try:
			with zipfile.ZipFile(j) as z:
				t = z.read("META-INF/mods.toml").decode("utf-8", "replace")
			t = re.split(r"^\s*\[\[dependencies", t, flags=re.M)[0]
			out[j.name] = set(re.findall(r'^\s*modId\s*=\s*"([^"]+)"', t, re.M))
		except (OSError, KeyError, zipfile.BadZipFile):
			pass
	return out


@lru_cache(maxsize=None)
def left_out(spec):
	"""Mod ids whose jar the mod set SPEC drops."""
	if not spec or spec == "none":
		return frozenset()
	import qmodset
	try:
		r = qmodset.resolve(qmodset.parse_spec(spec))
	except Exception:  # noqa: BLE001  a bad spec is qlint's E modset
		return frozenset()
	gone, kept = set(), set()
	for jar, ids in jar_mods().items():
		keep = r["keep"] is None or qmodset._match(jar, r["keep"])
		keep = (keep and not qmodset._match(jar, r["drop"])) or qmodset._match(jar, r["add"])
		(kept if keep else gone).update(ids)
	return frozenset(gone - kept)


# ---------------------------------------------------------------- the checks

def _pat(w, a):
	if w == "capture":
		return a.partition(" ")[2]
	if w == "waitlog":
		return re.sub(r" \d+$", "", a)
	if w == "count":
		return re.sub(r"\s+(==|>=|<=|>|<)\s+\d+$", "", a)
	return a


def _rx(p):
	try:
		return re.compile(p)
	except re.error:
		return None


def _span(a, b):
	"""Blocks between two coordinates ('5', '{X-16}'), or None when they are not comparable."""
	def one(s):
		m = re.fullmatch(r"\{(\w+?)([+-]\d+)?\}", s)
		if m:
			return m.group(1), int(m.group(2) or 0)
		return ("", int(float(s))) if re.fullmatch(r"-?\d+(\.\d+)?", s) else (None, 0)
	(va, na), (vb, nb) = one(a), one(b)
	return None if va is None or va != vb else abs(na - nb) + 1


def check_verb(rc):
	"""[(sev, code, message)] of one `cdevtest ...` command."""
	vs, cap = verbs()
	flat = re.sub(r"\[[^\]]*\]|\"(?:[^\"\\]|\\.)*\"", "", rc)
	prev = None
	while prev != flat:     # nested SNBT, keeping {VAR+N}
		prev, flat = flat, re.sub(r"\{(?![A-Za-z_]\w*(?:[+-]\d+)?\})[^{}]*\}", "", flat)
	w = flat.split()
	if len(w) < 2 or not vs or "{" in w[1]:
		return []
	v = vs.get(w[1])
	if v is None:
		return [("E", "verb", "/cdevtest has no verb %s" % w[1])]
	out = []
	opts = {x.split("=", 1)[0] for x in w[2:] if re.match(r"[a-z_]+=", x)}
	bare = {x for x in w[2:] if x in v["flags"]}
	if v["opts"] is not None:
		for o in sorted(opts - v["opts"]):
			out.append(("E", "verb", "%s has no option %s= (it takes: %s)" % (w[1], o, " ".join(sorted(v["opts"])) or "none")))
	if "as" in opts and "stand" in opts:
		out.append(("E", "verb", "stand= is refused with as=: tp the bot first"))
	if "as" in opts and "sneak" in opts | bare:
		out.append(("E", "verb", "sneak is ignored with as=: use `pbot sneak NAME on`"))
	if v["box"] and cap and len(w) >= 8:
		sp = [_span(w[2 + i], w[5 + i]) for i in range(3)]
		if None not in sp and sp[0] * sp[1] * sp[2] > cap:
			out.append(("E", "box", "box of %dx%dx%d is over the %d block cap: split it" % (*sp, cap)))
	return out


def check_reply(p):
	"""[(sev, message)] of a check regex that names verb=X, against that verb's real replies."""
	m = re.search(r"verb=(\w+)(?![\w|(\[\\*+?])", p)
	if not m or p.count("verb=") > 1:
		return []
	verb, rest = m.group(1), p[m.end():]
	s, v = shapes().get(verb), verbs()[0].get(verb)
	if not s or s["n"] < 20 or not v:
		return []
	out = []
	plain = re.sub(r"\\?\[.*?\]|\\?\{.*?\}", "", rest)
	for k in sorted(set(re.findall(r"(?<![\w.\\:])([a-z_]+)=", plain))):
		if k not in s["keys"] and k not in v["keys"] and k not in ("done", "error"):
			out.append(("E", "%s never prints %s= (it prints: %s)" % (verb, k, " ".join(
				k2 for k2, _ in sorted(s["keys"].items(), key=lambda kv: -kv[1][0])[:8]))))
	for k, val in re.findall(r"(?<!\w)(\w+)=([a-z0-9_.]+:[a-z0-9_/.]+)(?= |\\s|\$|\\b )", rest):
		c = s["keys"].get(k)
		if c and c[1] >= 10 and c[1] > 20 * c[2]:
			out.append(("W", "%s prints %s=%s*1... : allow the count after the id (\\S*)" % (verb, k, val)))
	for i in re.findall(r"([a-z0-9_.]+:[a-z0-9_/.]+)\\\*\d+(?= |\\s|\$)", rest):
		if i in shapes()["_nbt"]:
			out.append(("W", "%s is always printed with NBT after the count (*1{Damage:0}): allow \\S* there" % i))
	if p.endswith("$") and not p.endswith("\\$"):
		ks = re.findall(r"(?<!\w)(\w+)=", plain)
		if ks and ks[-1] in s["keys"] and not s["last"].get(ks[-1]) and not re.search(r"\.[*+]\$$", p):
			out.append(("W", "$ after %s=, which is never the last field of a %s reply" % (ks[-1], verb)))
	return out


VILLAGER = re.compile(r"\bsummon (?:minecraft:)?villager\b|type=!?(?:minecraft:)?villager\b|"
					  r"cdevtest kill (?:minecraft:)?villager\b|overwriteOriginalVillagers\b.*false")
BOT_USE = re.compile(r"\bas=(\w+)|\bpbot (?!spawn\b|list\b|census\b|status\b|remove\b|ack\b)[a-z]+ (\w+)|"
					 r"^(?:tp|teleport|give|clear|effect give|item replace entity) (\w+)\b|"
					 r"\bexecute (?:.* )?(?:at|as) (\w+)\b")
READS = re.compile(r"cdevtest|data get|locate|\bsay\b|\brun (say|data get)|pbot (inv|status|use|eat|interact|attack)|list|"
				   r"dump|structure|time query|seed|place|forge tps|ccaltime|cdevperf|^(give|enchant|setblock) |\bz[a-z]+\d* |"
				   r"^execute (?!.* run ).*\b(if|unless) ")


def lint(rows, all_rows, path, client=False, full=()):
	"""Findings [(sev, code, row id, line, message)]. full: qlint's own findings of the same selection."""
	out = []
	rows = [dict(r, steps=[(w.rpartition(":")[2], a, p) for w, a, p in r["steps"]]) for r in rows]
	names, caps = set(), set()
	for r in all_rows:
		for w, a, _ in r["steps"]:
			w = w.rpartition(":")[2]
			names.update(re.findall(r"\bpbot spawn (\w+)", a) if w == "cmd" else ())
			if w == "capture":
				caps.add(a.partition(" ")[0])
	date, prep = _sections(path)
	for n, text in prep:
		m = re.match(r"(?:[AB]: *)?(?:boot=\d+: *)?toml (\S+) (\"[^\"]*\"|'[^']*'|\S+) (\S+) (.+)", text)
		hit = m and toml_edit(m.group(1), m.group(2).strip("'"), m.group(3), m.group(4))
		if hit:
			out.append((hit[0], "toml", "", n, hit[1]))
	alive, key = {}, None          # bot -> row that spawned it
	seen = {(x[2], x[1], x[4]) for x in full}
	for r in rows:
		rid, meta = r["id"], r.get("meta", {})
		is_client = client or rid.startswith("CQ-") or meta.get("client") == "true"
		if meta.get("draft") or meta.get("superseded"):
			continue
		boot = meta.get("boot", "1")
		k = (r.get("section"), boot)
		if k != key:
			alive, key = {}, k
		sev_self = "E" if date.get(r.get("section"), "") >= SELF_FROM else "W"
		leans, told = [], set()
		spec = (meta.get("modset") or r.get("section_modset") or "").strip()
		gone = left_out(spec)
		restarted = printed = False
		tests_errors = any(w in ("expect", "waitlog", "count") and re.search(r"error=|done=0|Unknown", a) for w, a, _ in r["steps"])
		cmds = [a for w, a, _ in r["steps"] if w == "cmd"]
		m = re.match(r"(0?\.\d+) +(\d+)", meta.get("odds", ""))
		if m and (1 - float(m.group(1))) ** int(m.group(2)) > 0.01:
			out.append(("E", "odds", rid, r["line"], "%s tries at %s all miss in %.0f%% of runs" % (
				m.group(2), m.group(1), 100 * (1 - float(m.group(1))) ** int(m.group(2)))))
		for (w, a, _), ln in zip(r["steps"], r["lines"]):
			def f(sev, code, msg):
				if (ln, code, msg) not in told:
					told.add((ln, code, msg))
					out.append((sev, code, rid, ln, msg))
			if w in ("cmd", "shell", "edit") and VILLAGER.search(a) and "mca" not in gone \
					and "minecraft:villager" not in meta.get("absent", ""):
				f(sev_self, "villager", "not the pack's villagers (Minecraft Comes Alive): %s" % VILLAGER.search(a).group(0))
			if w == "restart":
				alive, restarted = {}, True
			elif w in ("shell", "edit"):
				printed = True
				for m in re.finditer(r"qrun\.py\"? toml (\S+) (\"[^\"]*\"|'[^']*'|\S+) (\S+) (\S+)", a):
					hit = toml_edit(re.sub(r"^config/", "", m.group(1)), m.group(2).strip("'"), m.group(3), m.group(4))
					if hit:
						f(hit[0], "toml", hit[1])
				if re.search(r"(?<![\w/$}.-])(?:srv/)?world/(region|level\.dat|data|dimensions|poi)\b", a):
					f("W", "world", "reads the folder `world`: take level-name from server.properties")
			elif w == "cmd":
				c = a.strip().lstrip("/")
				rc = re.sub(r"^execute .* run (?=\w)", "", c)
				printed = printed or bool(READS.search(c))
				for x in () if is_client or tests_errors else roots_of(c):
					if x not in known_roots():
						f("W", "command", "/%s: no such command in vanilla, our source, the probes or a recent passed row" % x)
				if rc.startswith("cdevtest "):
					for x in check_verb(rc):
						if not tests_errors:
							f(*x)
				for m in re.finditer(r"\bpbot spawn (\w+)", c):
					alive[m.group(1)] = rid
				m = re.search(r"\bpbot remove (\w+)", c)
				if m:
					alive = {} if m.group(1) == "all" else {b: x for b, x in alive.items() if b != m.group(1)}
				if not is_client and "pbot spawn" not in c:
					for m in BOT_USE.finditer(c):
						b = next(g for g in m.groups() if g)
						sure = m.group(1) or m.group(2)
						if not sure and b not in names:
							continue
						if b not in alive:
							f("E", "bot", "%s is not spawned here (no spawn before this step, or a restart or remove since)" % b)
							alive[b] = rid          # once per bot
						elif alive[b] != rid:
							leans.append((ln, "bot %s of %s" % (b, alive[b])))
				m = re.match(r"(?:setblock \S+ \S+ \S+|summon|give \S+) ([a-z0-9_.-]+):", rc)
				for ns in {m.group(1)} & gone if m else ():
					f("W", "modset", "%s is not in mod set %s" % (ns, spec))
			elif w == "look":
				if not printed and not is_client and not re.search(r"rows/SQ-|client", a):   # another row's log, a client look
					f("W", "look", "nothing before this look prints what it judges")
			if w in CHECKS + ("waitlog", "capture"):
				printed = True
				p = _pat(w, a)
				for sev, msg in check_reply(p):
					f(sev, "reply", msg)
				rx = _rx(p)
				if w in CHECKS:
					for m in re.finditer(r"(?<!\\)\{([A-Za-z_]\w*?)(\d*)([+-]\d+)?\}", p):
						if m.group(1) in caps or m.group(1) + m.group(2) in caps:
							f("E", "brace", "%s is not substituted in a check: write the pattern without it" % m.group(0))
				if rx is None or is_client:
					continue
				if w == "kjsexpect" and _in_all(rx, 1) and not any(rx.search(l) for b in boots() for l in b[2]):
					f("E", "kjslog", "a startup-script line: it is in startup.log, use bootexpect")
				# a boot changed on purpose (@@prep, edit) may lack a line the normal boots print
				changed = r.get("section_prep") or any(x[0] == "edit" for x in r["steps"])
				if not spec and (w == "bootreject" and not changed or restarted and w in ("reject", "waitlog")
								 and "nearest" not in p) and _in_all(rx, 0) and not _benign(rx, w):
					if not (w == "waitlog" and "Done" in p):
						f("W", "noise", "matches a line every recent boot prints: %s" % next(
							l for l in boots()[0][0] if rx.search(l))[-110:])
				if not spec and w == "kjsreject" and _in_all(rx, 2) and not _benign(rx, w, 2):
					f("W", "noise", "matches a line every recent KubeJS log has")
				if w == "reject" and "Unknown" not in p:
					hit = next((c for c in cmds if re.match(r"(cdevtest|cflesh|pbot|ccaltime|z\w+) ", c) and rx.search(c)), None)
					if hit:
						f("W", "echo", "matches the row's own command, which its reply may repeat: %s" % hit[:80])
		if boot == "1" and not is_client:
			leans += _alone(r, all_rows, seen)
			if leans:
				leans.sort()
				out.append((sev_self, "self", rid, leans[0][0], "leans on other rows (%s): make it in this row" % "; ".join(
					dict.fromkeys(x for _, x in leans[:4]))))
	return out


def _benign(rx, w, which=0):
	"""Every boot line the pattern hits is one qrun's rejects skip anyway."""
	if w == "waitlog":
		return False
	import qrun
	return all(qrun.benign(l) for b in boots() for l in b[which] if rx.search(l))


def _alone(r, all_rows, seen):
	"""What qlint misses when the row runs by itself but not in its place: captures, markers, forceloads."""
	import qlint
	import qrun
	if not hasattr(qrun.probe_map, "cache_info"):
		qrun.probe_map = lru_cache(maxsize=1)(qrun.probe_map)      # globs the tools tree: once per lint, not per row
	out = []
	for sev, code, rid, ln, msg in qlint.lint_rows([r], all_rows):
		if code in ("var", "marker", "unloaded") and (rid, code, msg) not in seen:
			if code == "var" and sev != "E":
				continue
			what = {"var": "capture ", "marker": "marker ", "unloaded": "forceload for "}[code]
			out.append((ln, what + re.split(r" is captured| selected| \(| used", msg)[0]))
	return out


def _sections(path):
	"""({section key: date}, [(line, @@prep text)])"""
	date, prep, sec = {}, [], None
	for n, l in enumerate(open(path, errors="replace"), 1):
		m = re.match(r"@@(section|date|prep) +(.*\S)", l)
		if m and m.group(1) == "section":
			sec = m.group(2)
		elif m and m.group(1) == "date":
			date[sec] = m.group(2)
		elif m:
			prep.append((n, m.group(2)))
	return date, prep


if __name__ == "__main__":
	sys.exit(__doc__)
