#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Simulate applying a staged deploy payload to a dedicated server, in OUT/srv (run by `@@prep run`; SQ-PROC-14).

    update_sim.py [PAYLOAD]        PAYLOAD defaults to $INST/deploy/latest
    update_sim.py --base-only [--keep GLOB ...] [PAYLOAD]
                                   stop after the base set: srv/mods = the base version's server jars (rebuilt and
                                   verified as below, every jar found: no SUBST placeholder), then the srv/mods jars
                                   matching a --keep GLOB (default cdevperfbot-*.jar, prep_srv.sh's dev perfBot) put
                                   back; no removals, no payload copy. For a world built on the old release (boot 1 of
                                   SQ-UPG), the update then comes by `@@prep boot=2: modset pack` or a plain run.
                                   verify/server.sha1 leaves out the base jars the payload overwrites under the same
                                   name (the own jars), so they come from deploy/history/<base version>.json, by sha1
                                   too (1.2.02: kept in jar_archive/release_1202/).

Install payload (no verify/server.sha1): srv/mods becomes the payload's mods/.
Update payload: srv/mods is rebuilt as the base version's server set (verify/server.sha1, jars found by sha1 in the
instance's mods/, server_mods/, jar_archive/ and development/*/jar_archive/), checked with the payload's verify.sh,
then the steps of the payload's apply.sh: delete removals_server.txt, copy mods/ kubejs/ config/ defaultconfigs/ over,
verify.sh --installed. Paths under a symlinked srv folder (the *_upstream links point into the instance) are skipped,
never written. A base jar not found by sha1 is allowed only when the update deletes it (an empty placeholder stands in,
named SUBST). Exit 1 on any other gap or a failed verify.
"""
import fnmatch
import hashlib
import json
import os
import shutil
import subprocess
import sys
from pathlib import Path

INST = Path(os.environ.get('INST') or Path(__file__).resolve().parents[2])
SRV = Path.cwd()


def sha1(p):
	h = hashlib.sha1()
	with open(p, 'rb') as f:
		for b in iter(lambda: f.read(1 << 20), b''):
			h.update(b)
	return h.hexdigest()


def pool_dirs():
	yield INST / 'mods'
	yield INST / 'server_mods'
	yield INST / 'jar_archive'
	yield from sorted(INST.glob('development/*/jar_archive'))


def link_or_copy(src, dst):
	try:
		os.link(src, dst)
	except OSError:
		shutil.copy2(src, dst)


def verify(payload, *extra):
	r = subprocess.run(['sh', str(payload / 'verify.sh'), 'server', '.', *extra], cwd=SRV, capture_output=True, text=True)
	return r.returncode, (r.stdout + r.stderr).strip().split('\n')


def main(argv):
	base_only, keep, rest = False, [], []
	it = iter(argv)
	for a in it:
		if a == '--base-only':
			base_only = True
		elif a == '--keep':
			keep.append(next(it))
		else:
			rest.append(a)
	keep = keep or ['cdevperfbot-*.jar']
	payload = Path(rest[0]).resolve() if rest else INST / 'deploy' / 'latest'
	base_list = payload / 'verify' / 'server.sha1'
	mods = SRV / 'mods'
	if base_only and not base_list.exists():
		print('--base-only needs an update payload (no %s)' % base_list)
		return 1
	if not base_list.exists():
		shutil.rmtree(mods, ignore_errors=True)
		shutil.copytree(payload / 'mods', mods)
		print('install payload: srv/mods = payload mods/ (%d jars)' % len(list(mods.glob('*.jar'))))
		return 0
	removals = [l.strip() for l in (payload / 'removals_server.txt').read_text().split('\n') if l.strip()] \
		if (payload / 'removals_server.txt').exists() else []
	want = []
	for line in base_list.read_text().split('\n'):
		if line.strip():
			s, path = line.split(None, 1)
			want.append((s, path.strip()))
	base = (payload / 'verify' / 'server.version').read_text().strip()
	overwritten = set()   # base jars server.sha1 omits because the payload ships the same name (build_deploy.py write_scripts)
	if base_only:
		listed = {path for _, path in want}
		snap = json.loads((INST / 'deploy' / 'history' / (base + '.json')).read_text())
		for name, s in sorted(snap['files']['mods'].items()):
			if 'mods/' + name not in listed:
				want.append((s, 'mods/' + name))
				overwritten.add('mods/' + name)
	# by name first (cheap), then a full sha1 index of the pool for the rest
	found, index = {}, None
	for s, path in want:
		for d in pool_dirs():
			for c in d.rglob(Path(path).name) if d.exists() else ():
				if c.is_file() and sha1(c) == s:
					found[path] = c
					break
			if path in found:
				break
	for s, path in want:
		if path in found:
			continue
		if index is None:
			index = {}
			for d in pool_dirs():
				for c in d.rglob('*.jar') if d.exists() else ():
					if c.is_file():
						index.setdefault(sha1(c), c)
		if s in index:
			found[path] = index[s]
	subst = [p for _, p in want if p not in found]
	gap = subst if base_only else [p for p in subst if p not in removals]
	if gap:
		print('base jar(s) not found by sha1%s: %s' % ('' if base_only else ' and not removed by the update', ' '.join(gap)))
		return 1
	kept = {}
	if base_only:
		for j in sorted(mods.glob('*.jar')) if mods.is_dir() else ():
			if any(fnmatch.fnmatch(j.name, g) for g in keep):
				kept[j.name] = j.read_bytes()
	shutil.rmtree(mods, ignore_errors=True)
	mods.mkdir()
	for _, path in want:
		dst = SRV / path
		if path in found:
			link_or_copy(found[path], dst)
		else:
			dst.write_bytes(b'')
	print('base %s: %d jars rebuilt; SUBST (deleted by the update, not found): %s' % (
		base, len(want), ' '.join(subst) or 'none'))
	rc, out = verify(payload)
	bad = [l for l in out if l.startswith(('MISSING', 'CHANGED', 'EXTRA'))
		   and not (l.startswith('EXTRA') and l.split(None, 1)[1].strip() in overwritten)]
	rc = rc if bad or not overwritten else 0
	if rc and not all(l.startswith('CHANGED') and l.split(None, 1)[1].strip() in subst for l in bad):
		print('\n'.join(out))
		return 1
	print('verify base: %s' % ('OK' if not rc else 'OK but the %d SUBST placeholder(s)' % len(bad)))
	if base_only:
		for name, data in kept.items():
			(mods / name).write_bytes(data)
		# qpin verify accepts release jars without a mod_sides.md row only when modset.json lists them (unlisted_ok)
		ms_file = SRV.parent / 'modset.json'
		if ms_file.exists():
			ms = json.loads(ms_file.read_text())
			ms['from_source'] = sorted(set(ms.get('from_source', [])) | {Path(path).name for _, path in want})
			ms_file.write_text(json.dumps(ms, indent=1))
		print('base only: kept %s; no removals, no payload copy' % (' '.join(kept) or 'nothing'))
		return 0
	# apply.sh steps (server target), never through a symlinked srv folder
	def linked(rel):
		return (SRV / Path(rel).parts[0]).is_symlink()
	n, skipped = 0, []
	for p in removals:
		if p.startswith('/') or '..' in Path(p).parts:
			continue
		if linked(p):
			skipped.append(p)
			continue
		if (SRV / p).exists():
			(SRV / p).unlink()
			n += 1
	print('deleted %d path(s) of removals_server.txt%s' % (n, '; skipped (symlinked): ' + ' '.join(skipped)
															 if skipped else ''))
	for cat in ('mods', 'kubejs', 'config', 'defaultconfigs'):
		src = payload / cat
		if not src.is_dir():
			continue
		if linked(cat):
			print('skipped %s/ (symlinked)' % cat)
			continue
		files = [f for f in src.rglob('*') if f.is_file()]
		for f in files:
			dst = SRV / cat / f.relative_to(src)
			dst.parent.mkdir(parents=True, exist_ok=True)
			if dst.exists():
				dst.unlink()   # never write through a hard link into the instance
			shutil.copy2(f, dst)
		print('copied %s/ (%d files)' % (cat, len(files)))
	rc, out = verify(payload, '--installed')
	print('\n'.join(out[-3:]))
	return 1 if rc else 0


if __name__ == '__main__':
	sys.exit(main(sys.argv[1:]))
