#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Review sheets for the block cut list (performance-and-server #29): every wall of the list as a 2x2 wall, and each
duplicate of three groups beside the block it duplicates. Renders only compose the jars' own art.

    python3 tools/render_block_review.py        # writes feature_writeup/renders/block_cut/{walls,dupes}/*.png
"""
import csv, sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import structure_render as S  # noqa: E402

ROOT = S.R.ROOT
OUT = ROOT / 'feature_writeup' / 'renders' / 'block_cut'
IDS = list(csv.DictReader(open(ROOT / 'feature_writeup/audits/2026-12-24/block_states_ids.csv')))
DUP = {r['block id']: r['duplicate of'] for r in csv.DictReader(open(ROOT / 'feature_writeup/block_state_cut_list.csv'))}
GROUPS = {'twigs: duplicates': 'twigs', 'architects_palette: duplicates': 'architects_palette', 'design_decor: duplicates': 'design_decor'}


def state(name):
	n = name.split(':')[1]
	if n.endswith('_wall') or n.endswith('_catwalk'):
		d = {'north': 'none', 'south': 'none', 'east': 'none', 'west': 'none', 'up': 'true'} if n.endswith('_wall') else {}
	elif n.endswith('vertical_slab'):
		d = {'facing': 'south', 'type': 'half'}
	elif n.endswith('slab'):
		d = {'type': 'bottom'}
	elif n.endswith('stairs'):
		d = {'facing': 'west', 'half': 'bottom', 'shape': 'straight'}
	elif n.endswith('pillar'):
		d = {'axis': 'y'}
	else:
		d = {'lit': 'false', 'axis': 'y'}
	return (name, tuple(d.items()))


JOINED = ('_wall', '_pane', '_bars', '_bars_overlay')  # drawn as a 2x2 run, so the face of the texture shows


def wall(name):
	"""A wall, pane or bars block as it looks in a run two wide and two high."""
	pane = not name.endswith('_wall')

	def st(side, height):
		on = 'true' if pane else height
		off = 'false' if pane else 'none'
		d = {'north': off, 'south': off, 'east': off, 'west': off, **({} if pane else {'up': 'true'}), side: on}
		return (name, tuple(d.items()))
	return {(0, 0, 0): st('east', 'tall'), (1, 0, 0): st('west', 'tall'), (0, 1, 0): st('east', 'low'), (1, 1, 0): st('west', 'low')}


def main():
	look = S.Look(32, 'plains', 0)
	walls = {}
	for r in IDS:
		if r['block id'].endswith('_wall') and not r['block id'].startswith('securitycraft:'):
			walls.setdefault(r['block id'].split(':')[0], []).append(r['block id'])
	for mod, names in walls.items():
		cells = [(S.draw(wall(n), look), n.split(':')[1]) for n in sorted(names)]
		S.sheet(cells, f'{mod}: {len(names)} walls', OUT / 'walls' / f'{mod}.png', cols=6)
	for line, mod in GROUPS.items():
		pairs = [(r['block id'], DUP[r['block id']]) for r in IDS if r['line id'] == line]
		cells = []
		for a, b in pairs:
			left = S.draw(wall(a) if a.endswith(JOINED) else {(0, 0, 0): state(a)}, look)
			right = S.draw(wall(b) if b.endswith(JOINED) else {(0, 0, 0): state(b)}, look)
			both = S.Image.new('RGBA', (left.width + right.width + 60, max(left.height, right.height)))
			both.alpha_composite(left, (0, both.height - left.height))
			both.alpha_composite(right, (left.width + 60, both.height - right.height))
			S.ImageDraw.Draw(both).line([(left.width + 30, 0), (left.width + 30, both.height)], fill=(150, 150, 150, 255), width=2)
			cells.append((both, f'{a.split(":")[1]}  |  {b}'))
		S.sheet(cells, f'{mod} duplicates: left = {mod} (to cut), right = the block kept', OUT / 'dupes' / f'{mod}.png', cols=3)


if __name__ == '__main__':
	main()
