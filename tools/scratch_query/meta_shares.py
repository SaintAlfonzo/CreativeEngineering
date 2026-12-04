#!/usr/bin/env python3
"""Checks the shares of meta structures on the starts a world saved (SQ-WGE-11; run r1204). Pure reader.

    meta_shares.py LEVEL [LEVEL ...] [--id REGEX] [--share META=S]... [--was META=S]...

Which anchor slot becomes which meta is no chance per world: MetaSlots.conversion rolls a hash of seed, chunk and anchor id and
looks it up in the share intervals of the anchor's metas (id order). This tool repeats that roll for every saved meta and every
saved plain anchor, so each start checks the shares exactly. A census saves starts in all of its slot chunks (about 5 pillager
camps per radius 128 census, too few to compare counts). Shares and anchor tags are read from LEVEL's server folder
(kubejs/generation_scripts/worldgen/meta_structures.json, structure_tags.json), else from the instance.
META is an id after creativeworldgen:meta/. --id keeps the anchors of matching metas (Python regex, searched).
built     the roll names the meta and the start is that meta
fallback  the roll names the meta and the start is the plain anchor (too few parts fit, or not the meta's biome: allowed)
plain     the roll names no meta and the start is the plain anchor
WRONG     a meta the roll does not name: the game used other shares (or a test override was on, SQ-META31-06)
--share META=S  the share the documents give: exit 1 when the table holds another value
--was META=S    the share before the change: each start whose outcome the old shares do not give is listed as "decides". A plain
                start there is weaker evidence than a meta (it could be a fallback under the old share), and none
                for a meta with its own biomes (meteor_shower: deserts only) unless the spot is in them.
Exit 1 also on a WRONG start or when no start is left to judge. Replacements (replaces, structure_groups.json) are not read.
"""
import collections
import fnmatch
import glob
import gzip
import json
import os
import re
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import region_blocks as rb  # noqa: E402

INST = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '../..'))
NS, META = 'creativeworldgen:', 'creativeworldgen:meta/'
M64 = (1 << 64) - 1


def mix(z):
	z &= M64
	z = ((z ^ (z >> 30)) * 0xBF58476D1CE4E5B9) & M64
	z = ((z ^ (z >> 27)) * 0x94D049BB133111EB) & M64
	return z ^ (z >> 31)


def roll(seed, cx, cz, anchor):
	"""StructureFrequencies.roll with MetaSlots' rollHash (LegacyIds.seed keeps the old namespace in the hash)."""
	h = 0
	for c in 'meta-share:' + anchor.replace(NS, 'creativeengineering:'):
		h = (h * 31 + ord(c)) & 0xFFFFFFFF
	if h >> 31: h -= 1 << 32
	r = mix(seed ^ 0x6A09E667F3BCC909)
	for v in (cx * 0x9E3779B97F4A7C15, cz * 0xC2B2AE3D27D4EB4F, h * 0x165667B19E3779F9):
		r = mix(r + v)
	return (r >> 11) * 2.0 ** -53


class Shares:
	"""The metas with an anchor, their shares and anchor tags."""

	def __init__(self, folder):
		def load(name):
			p = os.path.join(folder, 'kubejs/generation_scripts/worldgen', name)
			return json.load(open(p if os.path.exists(p) else os.path.join(INST, 'kubejs/generation_scripts/worldgen', name)))
		self.tags, self.metas = load('structure_tags.json')['tags'], {}
		todo = [load('meta_structures.json')]
		while todo:
			for k, v in todo.pop().items():
				if isinstance(v, dict) and 'anchor' in v: self.metas[k] = v
				elif isinstance(v, dict): todo.append(v)

	def has(self, sid, entry, seen=()):
		if not entry.startswith('#'): return fnmatch.fnmatchcase(sid, entry)
		name = entry.split(':', 1)[-1]
		return name in self.tags and name not in seen and any(
			self.has(sid, v if isinstance(v, str) else v.get('id', ''), seen + (name,)) for v in self.tags[name]['values'])

	def intervals(self, anchor, over=None):
		at, out = 0.0, []
		for m in sorted(self.metas):
			a = self.metas[m]['anchor']
			if any(self.has(anchor, e) for e in (a if isinstance(a, list) else [a])):
				to = min(1.0, at + (over or {}).get(m, self.metas[m].get('share', 0)))
				out.append((m, at, to))
				at = to
		return out


def named(intervals, u):
	return next((m for m, lo, hi in intervals if lo <= u < hi), None)


def starts(level):
	"""(structure id, chunk x, chunk z, anchor of a meta start or None) of every saved start."""
	for f in sorted(glob.glob(os.path.join(level, 'region', '*.mca'))):
		for d in rb.chunks(f):
			for sid, v in (((d.get('structures') or {}).get('starts')) or {}).items():
				if not isinstance(v, dict) or v.get('id') == 'INVALID': continue
				parts = [p.get('structure') for c in v.get('Children') or [] if c.get('id') == 'creativeworldgen:meta_index'
						 for p in c.get('parts') or []]
				yield sid, d.get('xPos', 0), d.get('zPos', 0), parts[0] if parts else None


def seed_of(level):
	b = gzip.open(os.path.join(level, 'level.dat')).read()
	i = b.find(b'\x04\x00\x04seed')
	if i < 0: sys.exit('%s: no seed in level.dat' % level)
	return int.from_bytes(b[i + 7:i + 15], 'big', signed=True)


def main():
	a, levels, rx, share, was = sys.argv[1:], [], None, {}, {}
	while a:
		k = a.pop(0)
		if k == '--id': rx = a.pop(0)
		elif k in ('--share', '--was'):
			m, s = a.pop(0).split('=')
			(share if k == '--share' else was)[META + m] = float(s)
		elif k.startswith('--'): sys.exit(__doc__)
		else: levels.append(k)
	if not levels: sys.exit(__doc__)
	count, seen, wrong, total = collections.defaultdict(collections.Counter), set(), 0, 0
	for level in levels:
		seed, t = seed_of(level), Shares(os.path.dirname(os.path.abspath(level)))
		for m, s in share.items():
			has = t.metas.get(m, {}).get('share')
			if has != s:
				print('share of %s: %s, the documents give %s' % (m, has, s))
				wrong += 1
		for sid, cx, cz, anchor in starts(level):
			got = sid if sid in t.metas else None
			if got and not anchor: continue
			anchor = anchor if got else sid
			iv = t.intervals(anchor)
			if not iv or (rx and not any(re.search(rx, m) for m, _, _ in iv)) or (seed, sid, cx, cz) in seen: continue
			seen.add((seed, sid, cx, cz))
			u = roll(seed, cx, cz, anchor)
			want, total = named(iv, u), total + 1
			what = 'built' if got and got == want else 'WRONG' if got else 'fallback' if want else 'plain'
			count[got or want or '(no meta)'][what] += 1
			line = '%s chunk %d %d, roll %.3f: %s' % (anchor, cx, cz, u, got or 'plain')
			if what == 'WRONG':
				wrong += 1
				print('WRONG %s, the shares give %s' % (line, want or 'plain'))
			elif was and what != 'fallback' and named(t.intervals(anchor, was), u) != got:
				print('decides: %s; the old shares give %s' % (line, named(t.intervals(anchor, was), u) or 'plain'))
	for m in sorted(count):
		print('  %-50s %s' % (m, ', '.join('%s %d' % kv for kv in sorted(count[m].items()))))
	print('meta shares: %d starts, %d wrong' % (total, wrong))
	sys.exit(1 if wrong or not total else 0)


if __name__ == '__main__':
	main()
