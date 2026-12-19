#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Share of loot rolls that carry an item of given tags, from `/cdevtest lootroll` and `/cdevtest tag` lines in a log
(run r1218, rows LOOT-15 and LOOT-16; creative_loot.md 2c).

    lootroll_share.py LOG --mark TEXT --table ID --tags TAG[,TAG...] --min F --max F

LOG is a server log (logs/latest.log in a row's shell step; cwd OUT/srv). The tag members are read from the last
`[cdevtest] verb=tag kind=item tag=TAG ... ids=a,b,...` line of each TAG. The roll line is the first
`[cdevtest] verb=lootroll table=ID rolls=N ... items=id:n,...` after the last line that contains `] TEXT` (a `say TEXT`
mark the row sends right before the roll), so several rolls of one table in one log are told apart. Hits = the summed
counts of the tag members in the roll's items; share = hits / N (each clothing pool adds at most one piece a roll, and the
tables these rows roll hold no clothing of their own). Exit 0 when MIN <= share <= MAX, 1 when outside, 2 when a line
is missing. Prints `lootroll_share table=ID mark=TEXT rolls=N hits=H share=S min= max= ok=`.

    lootroll_share.py LOG ... --base-mark TEXT2 --scale K

Difference check (r1219 rewrite of LOOT-15, LOOT-16, 2026-12-18): the igloo chest also holds tag pieces from sources
outside the clothing pool (other mods' entries in the table, about +0.115 a roll at every difficulty), so the plain share
is not the pool's. With --base-mark the same table is read a second time after TEXT2 (rolled at another difficulty) and
the pool share is K x (share - share at TEXT2): the foreign part is the same at both difficulties and cancels. K = m / (m
- m2) for the difficulty multipliers m (this roll) and m2 (the base roll), e.g. easy against hard 1 / (1 - 0.5) = 2. The
range check applies to that pool share; both raw shares are printed.
"""
import re
import sys


def arg(name, argv):
	if name not in argv:
		sys.exit('missing ' + name)
	return argv[argv.index(name) + 1]


def main(argv):
	if len(argv) < 2:
		sys.exit(__doc__)
	log = argv[1]
	mark, table = arg('--mark', argv), arg('--table', argv)
	tags = [t for t in arg('--tags', argv).split(',') if t]
	lo, hi = float(arg('--min', argv)), float(arg('--max', argv))
	lines = open(log, encoding='utf-8', errors='replace').read().splitlines()
	members = set()
	for tag in tags:
		rx = re.compile(r'\[cdevtest\] verb=tag kind=item tag=' + re.escape(tag) + r' n=\d+ ids=(\S*)')
		found = None
		for ln in lines:
			m = rx.search(ln)
			if m:
				found = m.group(1)
		if found is None:
			print('lootroll_share no tag line for', tag)
			return 2
		members.update(x for x in found.split(',') if x and x != '-')
	rx = re.compile(r'\[cdevtest\] verb=lootroll table=' + re.escape(table) + r' rolls=(\d+) .*?items=(\S*)')

	def read(mk):
		"""(rolls, hits) of the first roll of the table after the last mark line, or a message string."""
		start = None
		for k, ln in enumerate(lines):
			if ('] ' + mk) in ln and 'verb=' not in ln:
				start = k
		if start is None:
			return 'no mark ' + mk
		for ln in lines[start:]:
			m = rx.search(ln)
			if not m:
				continue
			hits = 0
			for part in m.group(2).split(','):
				idn = part.rsplit(':', 1)
				if len(idn) == 2 and idn[0] in members and idn[1].isdigit():
					hits += int(idn[1])
			return int(m.group(1)), hits
		return 'no lootroll line for %s after mark %s' % (table, mk)

	got = read(mark)
	if isinstance(got, str):
		print('lootroll_share', got)
		return 2
	rolls, hits = got
	share = hits / rolls if rolls else 0.0
	extra = ''
	if '--base-mark' in argv:
		base, k = arg('--base-mark', argv), float(arg('--scale', argv))
		bg = read(base)
		if isinstance(bg, str):
			print('lootroll_share', bg)
			return 2
		braw = bg[1] / bg[0] if bg[0] else 0.0
		extra = ' raw=%.3f base=%s base_raw=%.3f scale=%s' % (share, base, braw, k)
		share = k * (share - braw)
	ok = lo <= share <= hi
	print('lootroll_share table=%s mark=%s rolls=%d hits=%d share=%.3f min=%s max=%s members=%d ok=%s%s'
		% (table, mark, rolls, hits, share, lo, hi, len(members), ok, extra))
	return 0 if ok else 1


if __name__ == '__main__':
	sys.exit(main(sys.argv))
