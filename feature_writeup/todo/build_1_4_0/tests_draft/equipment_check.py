# SPDX-License-Identifier: GPL-3.0-only
"""Numbers of i_equipment_server.qb. Reads logs/latest.log of the working folder (the server).

  equipment_check.py shields PREFIX NAME KIND=ROW ...   the last `/zeq table` called NAME: bots PREFIX0 to 7 hold copper to
                             dragon, PREFIX8 nothing. What got through (`cdevtest hurts`, before armor and Resistance) against
                             the table of step6_3a_results.md section 2. ROW: a key of TABLE below
  equipment_check.py ratio WHO BARE SOURCE LOW HIGH   strongest hit of SOURCE (a regex) on WHO over the one on BARE
"""
import re
import sys

LOG = open('logs/latest.log', encoding='utf-8', errors='replace').read().splitlines()
TIERS = 'copper gold iron diamond netherite echo felsic dragon'.split()
# percent blocked, by tier
TABLE = {
	'physical': (40, 50, 60, 70, 80, 90, 95, 100),
	'contact': (0, 0, 0, 70, 80, 90, 95, 100),
	'fire': (0, 50, 25, 65, 100, 100, 100, 100),
	'burning': (0, 0, 0, 0, 100, 100, 100, 100),
	'half': (20, 50, 42.5, 67.5, 90, 95, 97.5, 100),
	'magic': (0, 30, 0, 25, 50, 60, 75, 100),
	'electric': (50, 30, 0, 0, 0, 50, 75, 100),
	'cold': (0, 0, 0, 0, 0, 50, 75, 100),
	'chemical': (0, 30, 0, 0, 0, 50, 75, 100),
	'none': (0,) * 8,
}
bad = []


def check(ok, text):
	print(('ok   ' if ok else 'BAD  ') + text)
	if not ok:
		bad.append(text)


def shields(prefix, name, *pairs):
	got, raised, current = {}, {}, None
	for line in LOG:
		mark = re.search(r'\[zeq\] (?:hit (\S+) (\S+) (\S+) (\S+) blocking=(\w+)|table (\S+) done)', line)
		if mark:
			current = None
			if mark[1] == name and mark[3][:-1] == prefix:
				current = (mark[2], int(mark[3][-1]))
				got[current] = 0.0
				raised[current] = mark[5] == 'true'
			continue
		hurt = re.search(r'verb=hurts who=(\S+) t=\d+ source=\S+ amount=([\d.]+)', line)
		if hurt and current and hurt[1] == f'{prefix}{current[1]}':
			got[current] = float(hurt[2])
			current = None
	for pair in pairs:
		kind, row = pair.split('=')
		bare = got.get((kind, 8), 0)
		check(bare > 0, f'{kind}: the bot without a shield is hurt ({bare:g})')
		if not bare:
			continue
		wrong = []
		shown = []
		for i, tier in enumerate(TIERS):
			left = got.get((kind, i))
			want = bare * (1 - TABLE[row][i] / 100)
			want = 0 if want < 1 else want
			shown.append('?' if left is None else f'{left:g}')
			if left is None or not raised[kind, i] or abs(left - want) > max(.02 * bare, .02):
				wrong.append(f'{tier} {shown[-1]} not {want:g}' + ('' if raised.get((kind, i)) else ' (shield not raised: setup)'))
		check(not wrong, f'{kind} ({row}) of {bare:g} left {" ".join(shown)}' + (': ' + ', '.join(wrong) if wrong else ''))


def amounts(who, source):
	return [float(m[1]) for line in LOG for m in [re.search(rf'verb=hurts who={who} t=\d+ source={source} amount=([\d.]+)', line)] if m]


def ratio(who, bare, source, low, high):
	"""The strongest hit of SOURCE on WHO over the strongest on BARE."""
	hit, full = max(amounts(who, source), default=0), max(amounts(bare, source), default=0)
	check(full > 0, f'{bare} is hurt by {source} ({full:g})')
	if full:
		check(float(low) <= hit / full <= float(high), f'{who} takes {hit:g} of {full:g}, {hit / full:.2f}, wanted {low} to {high}')


mode, args = sys.argv[1], sys.argv[2:]
{'shields': shields, 'ratio': ratio}[mode](*args)
sys.exit(1 if bad else 0)
