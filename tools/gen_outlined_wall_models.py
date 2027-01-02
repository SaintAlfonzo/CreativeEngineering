#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Wall model templates whose pillars carry the texture's outline on their outer edges only, and whose panels carry none
(plan_block_dedup.md D14), the way Copycats+ builds its door from a material: pieces of the texture are taken so that
its outline lands on the outside of the assembled shape and the joins take its middle. UVs only, no pixels changed.
Texture variable #wall. A post part is picked by whether the wall continues below or above (single, bottom, middle,
top). `_dark` mirrors the right column and bottom row onto the left and top, for textures outlined on one side.

    python3 tools/gen_outlined_wall_models.py
"""
import json
from pathlib import Path

OUT = Path(__file__).resolve().parents[1] / 'kubejs/assets/creativecommon/models/block'


def quad(face, a, b, uv):
	return {'from': list(a), 'to': list(b), 'faces': {face: {'uv': list(uv), 'texture': '#wall'}}}


# pieces of a post from its foot up: (from y, to y, texture rows from top to bottom)
POSTS = {'single': ((0, 8, (8, 16)), (8, 16, (0, 8))), 'bottom': ((0, 12, (4, 16)), (12, 16, (6, 10))),
	'middle': ((0, 8, (4, 12)), (8, 16, (4, 12))), 'top': ((0, 4, (6, 10)), (4, 16, (0, 12)))}


def post(pieces, dark):
	"""Post 8 wide: the texture's left 4 columns and its right 4, so its outline runs along both edges."""
	cols = ((0, 4, (16, 12) if dark else (0, 4)), (4, 8, (12, 16)))  # from, to (seen from outside), texture columns
	row = lambda v: (16 - v[0], 16 - v[1]) if dark and v[0] == 0 else v  # the top rows: the bottom ones mirrored
	out = []
	for y0, y1, v in pieces:
		v0, v1 = row(v)
		for a, b, (u0, u1) in cols:
			uv = (u0, v0, u1, v1)
			out += [quad('south', (4 + a, y0, 12), (4 + b, y1, 12), uv), quad('north', (12 - b, y0, 4), (12 - a, y1, 4), uv),
				quad('west', (4, y0, 4 + a), (4, y1, 4 + b), uv), quad('east', (12, y0, 12 - b), (12, y1, 12 - a), uv)]
	for a, b, (u0, u1) in cols:  # the caps: the four corners of the texture
		for c, d, (v0, v1) in ((0, 4, row((0, 4))), (4, 8, (12, 16))):
			uv = (u0, v0, u1, v1)
			out.append(quad('up', (4 + a, 16, 4 + c), (4 + b, 16, 4 + d), uv))
			out.append(quad('down', (4 + a, 0, 12 - d), (4 + b, 0, 12 - c), uv))
	return out


def side(height):
	"""The arm to the north, from the block edge to the post: inside of the texture only."""
	out = []
	for y0, y1, v in ((0, 14, (1, 15)), (14, height, (1, 1 + height - 14))):
		if y1 > y0:
			out += [quad('west', (5, y0, 0), (5, y1, 4), (6, v[0], 10, v[1])), quad('east', (11, y0, 0), (11, y1, 4), (6, v[0], 10, v[1])),
				quad('north', (5, y0, 0), (11, y1, 0), (5, v[0], 11, v[1]))]
	return out + [quad('up', (5, height, 0), (11, height, 4), (5, 6, 11, 10)), quad('down', (5, 0, 0), (11, 0, 4), (5, 6, 11, 10))]


for suffix, dark in (('', False), ('_dark', True)):
	parts = {f'post_{n}': post(p, dark) for n, p in POSTS.items()} | {'side': side(14), 'side_tall': side(16)}
	for part, elements in parts.items():
		path = OUT / f'template_outlined_wall{suffix}_{part}.json'
		path.parent.mkdir(parents=True, exist_ok=True)
		path.write_text(json.dumps({'parent': 'block/block', 'textures': {'particle': '#wall'}, 'elements': elements}) + '\n')
