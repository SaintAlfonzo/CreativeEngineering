#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Client list of run r1224: `BATCH ID,ID,...` lines for client_chunks.py, from the run's own client rows and older open ids.

	mkclient.py OUT.txt [ID ...]     own launch and pair rows are printed and left out; the newest copy of an older id counts
"""
import os
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
INST = HERE.parents[3]
sys.path.insert(0, str(HERE.parent.parent))
import qbacklog  # noqa: E402
import qrows  # noqa: E402

ORDER = ['food_names', 'food_tooltips', 'food_recipes', 'ui_jei', 'world_jei', 'food_effects', 'food_looks', 'ui_looks', 'world_blocks',
		 'world_play', 'sleep_villagers']


def main(argv):
	out, extra = Path(argv[0]), argv[1:]
	lines, seen = [], set()
	files = [HERE / 'client' / (n + '.qb') for n in ORDER if (HERE / 'client' / (n + '.qb')).exists()] + [HERE / 'sleep_villagers.qb']

	def take(path, r, m, i):
		g = (m.get('group') or '').lower()
		if 'own launch' in g or g.startswith('pair') or 'pair' in path.stem:
			print('left out (own launch or pair): %s %s' % (i, path.name))
			return False
		return qrows.runnable(r) and not m.get('draft') and not m.get('superseded')

	for p in files:
		ids = []
		for sec in qrows.load(p)['sections']:
			for kind, r in sec['items']:
				if kind == 'row' and take(p, r, qrows.effective(sec, r), r['id']):
					ids.append(r['id'])
		seen |= set(ids)
		if ids:
			lines.append((os.path.relpath(p, INST), ids))
	lib, old = qbacklog.library(), {}
	for i in extra:
		if i in seen:
			continue
		hit = lib.get(i)
		if not hit:
			print('unknown: ' + i)
			continue
		p, sec, r, m = hit[:4]
		if take(Path(p), r, m, i):
			old.setdefault(os.path.relpath(p, INST), []).append(r['id'])
		else:
			print('not runnable here: ' + i)
	lines += sorted(old.items())
	out.write_text(''.join('%s %s\n' % (p, ','.join(ids)) for p, ids in lines))
	print('%d ids in %d lines -> %s' % (sum(len(x) for _, x in lines), len(lines), out))


if __name__ == '__main__':
	main(sys.argv[1:])
