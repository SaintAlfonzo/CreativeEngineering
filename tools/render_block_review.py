#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Review sheets for the block cut list (performance-and-server #29): every wall of the list as a 2x2 wall, and each
duplicate of three groups beside the block it duplicates. Renders only compose the jars' own art.

    python3 tools/render_block_review.py        # writes feature_writeup/renders/block_cut/{walls,dupes}/*.png
"""
import math
import csv, sys
import numpy as np
from PIL import Image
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


def wall(name, posts=True):
	"""A 2 by 2 patch of a wall, pane or bars block: a run of two with a post (pillar) on each end, so the sides of the
	pillar and of the panel both show; without posts, the middle of a longer run."""
	pane = not name.endswith('_wall')

	def st(sides, height):
		on = 'true' if pane else height
		off = 'false' if pane else 'none'
		d = {'north': off, 'south': off, 'east': off, 'west': off, **({} if pane else {'up': 'true' if posts else 'false'}),
			**{side: on for side in sides}}
		if 'sandy_' in name:
			d['sandiness'] = '0'
		return (name, tuple(d.items()))
	ends = (('east',), ('west',)) if posts or pane else (('east', 'west'),) * 2
	return {(x, y, 0): st(ends[x], 'tall' if y == 0 else 'low') for x in (0, 1) for y in (0, 1)}


def patch(blocks, look):
	"""A small group of blocks drawn as one picture with a depth test per pixel, as the game does: faces that cross or
	meet paint correctly across the blocks."""
	ss, size = 3, look.px * 8
	centre = size * ss / 2, size * ss * .65
	color = np.zeros((size * ss, size * ss, 4), np.uint8)
	depth = np.full((size * ss, size * ss), -np.inf)
	ys, xs = np.mgrid[0:size * ss, 0:size * ss] + .5
	for p, st in blocks.items():
		for ps, t, uv, turn, tinted in look.quads(st):
			o, u, v = ps = [tuple(q[i] + 16 * p[i] for i in range(3)) for q in ps]
			e1, e2 = [u[i] - o[i] for i in range(3)], [v[i] - o[i] for i in range(3)]
			n = np.cross(e2, e1)
			n = n / (np.linalg.norm(n) or 1)
			if n.sum() <= 1e-3:
				continue  # faces away from the viewer
			tx = S.R.texture(t)
			u1, v1, u2, v2 = (c * tx.width / 16 for c in uv)
			left, top = int(min(u1, u2)), int(min(v1, v2))
			crop = tx.crop((left, top, max(left + 1, math.ceil(max(u1, u2))), max(top + 1, math.ceil(max(v1, v2)))))
			if u2 < u1:
				crop = crop.transpose(Image.FLIP_LEFT_RIGHT)
			if v2 < v1:
				crop = crop.transpose(Image.FLIP_TOP_BOTTOM)
			if turn:
				crop = crop.transpose({90: Image.ROTATE_270, 180: Image.ROTATE_180, 270: Image.ROTATE_90}[turn])
			tex = np.array(crop.convert('RGBA'))
			shade = min(1, .6 * n[0] ** 2 + n[1] ** 2 + .8 * n[2] ** 2)
			tint = look.tint(st[0]) if tinted else (255, 255, 255)
			tex[..., :3] = tex[..., :3] * (shade * np.array(tint) / 255)
			pts = np.array([look.scr(q) for q in ps]) * ss + centre
			# screen position -> how far along the face's two edges
			back = np.linalg.inv(np.column_stack((pts[1] - pts[0], pts[2] - pts[0])))
			dx, dy = xs - pts[0][0], ys - pts[0][1]
			a = back[0, 0] * dx + back[0, 1] * dy
			b = back[1, 0] * dx + back[1, 1] * dy
			inside = (a >= -1e-3) & (a <= 1 + 1e-3) & (b >= -1e-3) & (b <= 1 + 1e-3)
			toward = np.array((1, 1 / 1.22, 1))  # the direction of the viewer
			d = np.dot(o, toward) + a * np.dot(e1, toward) + b * np.dot(e2, toward)
			texel = tex[np.clip((b * tex.shape[0]).astype(int), 0, tex.shape[0] - 1), np.clip((a * tex.shape[1]).astype(int), 0, tex.shape[1] - 1)]
			front = inside & (d > depth) & (texel[..., 3] > 0)
			color[front], depth[front] = texel[front], d[front]
	im = Image.fromarray(color, 'RGBA').resize((size, size), Image.BOX)
	return im.crop(im.getbbox())


def picture(name, look):
	return patch(wall(name), look) if name.endswith(JOINED) else S.draw({(0, 0, 0): state(name)}, look)


def main():
	look = S.Look(32, 'plains', 0)
	walls = {}
	for r in IDS:
		if r['block id'].endswith('_wall') and not r['block id'].startswith('securitycraft:'):
			walls.setdefault(r['block id'].split(':')[0], []).append(r['block id'])
	for mod, names in walls.items():
		cells = [(patch(wall(n), look), n.split(':')[1]) for n in sorted(names)]
		S.sheet(cells, f'{mod}: {len(names)} walls', OUT / 'walls' / f'{mod}.png', cols=6)
	for line, mod in GROUPS.items():
		pairs = [(r['block id'], DUP[r['block id']]) for r in IDS if r['line id'] == line]
		cells = []
		for a, b in pairs:
			left = patch(wall(a) if a.endswith(JOINED) else {(0, 0, 0): state(a)}, look)
			right = patch(wall(b) if b.endswith(JOINED) else {(0, 0, 0): state(b)}, look)
			both = S.Image.new('RGBA', (left.width + right.width + 60, max(left.height, right.height)))
			both.alpha_composite(left, (0, both.height - left.height))
			both.alpha_composite(right, (left.width + 60, both.height - right.height))
			S.ImageDraw.Draw(both).line([(left.width + 30, 0), (left.width + 30, both.height)], fill=(150, 150, 150, 255), width=2)
			cells.append((both, f'{a.split(":")[1]}  |  {b}'))
		S.sheet(cells, f'{mod} duplicates: left = {mod} (to cut), right = the block kept', OUT / 'dupes' / f'{mod}.png', cols=3)


if __name__ == '__main__':
	main()
