#!/usr/bin/env python3
"""Pinned jars for a scratch run (plan_process_overhaul.md P2.4 item 2).

A run tests the jars it was prepared with, and records which ones. prep_srv.sh calls `pin` after its swaps:
  - every own jar in OUT/srv/mods becomes a real copy (a symlink or hard link is replaced by a copy), so a parallel
    session's installToMods or Gradle build cannot change it under the run (scratch-test gotchas, 10-21 to 2026-11-01);
  - OUT/pinned.json records each own jar's identity: its build stamp, or sha1 for a jar built before stamping.
`qrun.py run` calls verify before the first row and refuses to start when:
  - OUT/pinned.json is missing (the server was not prepared by prep_srv.sh / pin);
  - an own jar is a link again, or its identity differs from pinned.json (swapped after prep);
  - a jar in srv/mods has no mod_sides.md row (another session's work in progress; extras below are allowed; so are
    the jars a modset with unlisted_ok took from its source, OUT/modset.json).
Every verdict file then carries `stamps` (pinned identities), which qplan.py compares with mods/ to judge a row current.

    qpin.py pin OUT            copy-pin the own jars and write OUT/pinned.json
    qpin.py verify OUT         print the problems; exit 1 when there are any
    qpin.py show OUT           the pinned identities
"""
import hashlib
import json
import os
import re
import shutil
import sys
import time
from functools import lru_cache
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))
import jarstamp  # noqa: E402

ROOT = HERE.parent.parent
MOD_SIDES = ROOT / 'mod_sides.md'
# jars prep_srv.sh or a row's @@prep adds on purpose that have no mod_sides.md row (dev-only; the loose Apple Pie jar is
# SQ-RPS-04's fixture from jar_archive/displaced/, r1123rp; Creative Calendar and Creative Elements are
# SQ-ATM-01's, batches/r1224/atm_oldsave.sh; Rare Ice 0.5.1 is SWP-29's, copied from disabledmods/ into the before boot by
# the @@prep of batches/r1228b/d_wood_before.qb)
EXTRAS = (re.compile(r'cdevperfbot-.*\.jar$'), re.compile(r'backportedPowerGrid-.*\.jar$'),
		re.compile(r'solapplepie-1\.19\.2-2\.2\.0\.jar$'),
		re.compile(r'creative(calendar|elements)-1\.0\.0\.jar$'), re.compile(r'rare-ice-0\.5\.1\.jar$'))


@lru_cache(maxsize=1)
def listed():
	"""(jar names, mod ids) from mod_sides.md."""
	names, ids = set(), set()
	for l in MOD_SIDES.read_text(errors='replace').split('\n'):
		if not re.match(r'^\| (both|server|client|[a-z-]+) \|', l):
			continue
		ticks = l.split('`')
		if len(ticks) >= 4:
			ids.add(ticks[1].strip().lower())
			names.add(ticks[3].strip())
		# rows whose id cell is bare (no-mod-id jars such as kotlinforforge, r1118): any backticked jar name counts
		names.update(t.strip() for t in ticks[1::2] if t.strip().endswith('.jar'))
		cells = [c.strip() for c in l.split('|')]
		if len(cells) > 2 and re.fullmatch(r'[a-z0-9_.-]+', cells[2]):
			ids.add(cells[2])
	return names, ids


@lru_cache(maxsize=1)
def own_names():
	"""{jar_name: mod_id} for every own project (development/*/gradle.properties)."""
	out = {}
	for gp in jarstamp.DEV.glob('*/gradle.properties'):
		p = jarstamp._props(gp)
		if 'mod_id' in p:
			out[p.get('jar_name', p['mod_id'])] = p['mod_id']
	return out


def own_info(path):
	"""(key, identity) for an own jar, else None. key: the project's mod id (lowercase); identity: the build stamp
    (META-INF/ce-build.json), or sha1:<12> for an own jar built before stamping."""
	path = Path(path)
	hits = [n for n in own_names() if path.name.startswith(n + '-')]
	own, _members = jarstamp.stamp_info(path)
	if own and own.get('mod_id') and own.get('stamp'):
		return own['mod_id'].lower(), own['stamp']
	if not hits:
		return None
	h = hashlib.sha1()
	with open(path, 'rb') as f:
		for chunk in iter(lambda: f.read(1 << 20), b''):
			h.update(chunk)
	return own_names()[max(hits, key=len)].lower(), 'sha1:' + h.hexdigest()[:12]


def linked(p):
	return os.path.islink(p) or os.stat(p).st_nlink > 1


def pin(out):
	mods = Path(out) / 'srv' / 'mods'
	pinned = {}
	copied = 0
	for j in sorted(mods.glob('*.jar')):
		info = own_info(j)
		if not info:
			continue
		if linked(j):
			src = os.path.realpath(j)
			tmp = j.with_name(j.name + '.pin')
			shutil.copy2(src, tmp)
			os.replace(tmp, j)
			copied += 1
		pinned[info[0]] = {'jar': j.name, 'id': info[1]}
	doc = {'pinned_at': time.strftime('%Y-%m-%d %H:%M:%S'), 'jars': pinned}
	(Path(out) / 'pinned.json').write_text(json.dumps(doc, indent=1))
	print('pin: %d own jars (%d link(s) replaced by copies) -> %s' % (len(pinned), copied, Path(out) / 'pinned.json'))
	return doc


def load(out):
	try:
		return json.loads((Path(out) / 'pinned.json').read_text())
	except (OSError, ValueError):
		return None


def verify(out):
	"""[problem text]; empty when the run may start."""
	mods = Path(out) / 'srv' / 'mods'
	doc = load(out)
	probs = []
	if doc is None:
		return ['%s/pinned.json missing: prepare the server with prep_srv.sh (or run qpin.py pin OUT)' % out]
	names, ids = listed()
	# a modset whose manifest sets unlisted_ok (deploy: owner ruling 3 of plan_rowfix_r1118; CEPortTesting: plan_rowfix_r1118
	# section 5 B1) brings jars without a mod_sides.md row: those it took from its source pass (qmodset.py)
	try:
		ms = json.loads((Path(out) / 'modset.json').read_text())
	except (OSError, ValueError):
		ms = {}
	from_source = set(ms.get('from_source', [])) if ms.get('unlisted_ok') else set()
	seen = {}
	for j in sorted(mods.glob('*.jar')):
		info = own_info(j)
		if info:
			seen[info[0]] = (j, info[1])
			if linked(j):
				probs.append('%s is a link, not a copy (pin it: qpin.py pin OUT)' % j.name)
		if j.name not in names and not (info and info[0] in ids) and not any(x.search(j.name) for x in EXTRAS) \
				and j.name not in from_source:
			probs.append('%s has no mod_sides.md row (another session\'s jar?); remove it or add the row' % j.name)
	for key, p in doc['jars'].items():
		if key not in seen:
			probs.append('%s (%s) pinned but gone from srv/mods' % (key, p['jar']))
		elif seen[key][1] != p['id']:
			probs.append('%s changed since prep: pinned %s, now %s (%s)' % (key, p['id'], seen[key][1],
																		seen[key][0].name))
	for key in sorted(set(seen) - set(doc['jars'])):
		probs.append('%s (%s) is an own jar added after prep (not pinned)' % (key, seen[key][0].name))
	return probs


def stamps(out):
	doc = load(out)
	return {k: v['id'] for k, v in doc['jars'].items()} if doc else None


def main(argv):
	if len(argv) < 2:
		print(__doc__)
		return 2
	cmd, out = argv[0], argv[1]
	if cmd == 'pin':
		pin(out)
		return 0
	if cmd == 'verify':
		probs = verify(out)
		for p in probs:
			print('REFUSE ' + p)
		print('qpin: %s' % ('%d problem(s)' % len(probs) if probs else 'OK'))
		return 1 if probs else 0
	if cmd == 'show':
		print(json.dumps(load(out), indent=1))
		return 0
	print(__doc__)
	return 2


if __name__ == '__main__':
	sys.exit(main(sys.argv[1:]))
