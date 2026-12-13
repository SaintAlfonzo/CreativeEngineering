#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Courier Spawn Point candidates: the Wares delivery table (top, front, side) palette-swapped to spruce and birch.
Plank areas take the vanilla planks palette, stripped-wood areas the vanilla stripped log palette; non-wood pixels
(legs, drawer handles) stay as they are (owner, 2026-12-10). Run from the instance root. Writes out/ and a sheet."""
import glob, io, math, os, subprocess, sys, tempfile, zipfile
from PIL import Image, ImageDraw

HERE = 'feature_writeup/renders/courier_spawn'
OUT = os.path.join(HERE, 'out')
SWAP, COMB = 'textureswapper/palette_swap.py', 'textureswapper/combine_tex.py'
TMP = tempfile.mkdtemp()
W = zipfile.ZipFile(glob.glob('mods/wares-*.jar')[0])
V = zipfile.ZipFile('../../libraries/net/minecraft/client/1.19.2/client-1.19.2.jar')


def img(z, p):
	return Image.open(io.BytesIO(z.read(p))).convert('RGBA')


def region(face, x, y, a):
	"""'p' plank, 's' stripped, 'n' non-wood, None transparent."""
	if a == 0:
		return None
	if face == 'top':
		return 's' if 2 <= x <= 13 and 2 <= y <= 13 else 'p'
	if y >= 14:
		return 'n'                                    # legs
	if face == 'front' and x in (7, 8) and y in (5, 6, 10, 11):
		return 'n'                                    # drawer handles
	if face == 'front' and 3 <= x <= 12 and 4 <= y <= 13:
		return 's'                                    # drawer fronts
	return 'p'


def run(*a):
	subprocess.run(['python3', '-I', *a], check=True, capture_output=True)


os.makedirs(OUT, exist_ok=True)
src = {f: img(W, f'assets/wares/textures/block/delivery_table_{f}.png') for f in ('top', 'front', 'side')}
pal = {}
for wood in ('spruce', 'birch'):
	for k, n in (('p', f'{wood}_planks'), ('s', f'stripped_{wood}_log')):
		p = os.path.join(TMP, n + '.png')
		img(V, f'assets/minecraft/textures/block/{n}.png').save(p)
		pal[(wood, k)] = p
masks = {}
for f, im in src.items():
	layers = {k: Image.new('RGBA', (16, 16), (0, 0, 0, 0)) for k in 'psn'}
	mask = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
	for y in range(16):
		for x in range(16):
			q = im.getpixel((x, y))
			r = region(f, x, y, q[3])
			if r:
				layers[r].putpixel((x, y), q)
				mask.putpixel((x, y), {'p': (200, 60, 60, 255), 's': (60, 110, 220, 255), 'n': (140, 140, 140, 255)}[r])
	masks[f] = mask
	for k in 'psn':
		layers[k].save(os.path.join(TMP, f'{f}_{k}.png'))
	for wood in ('spruce', 'birch'):
		sp, ss = os.path.join(TMP, f'{f}_{wood}_p.png'), os.path.join(TMP, f'{f}_{wood}_s.png')
		run(SWAP, os.path.join(TMP, f'{f}_p.png'), pal[(wood, 'p')], sp)
		if any(px[3] for px in layers['s'].getdata()):
			run(SWAP, os.path.join(TMP, f'{f}_s.png'), pal[(wood, 's')], ss)
			mid = os.path.join(TMP, f'{f}_{wood}_ps.png')
			run(COMB, sp, ss, mid)
		else:
			mid = sp
		run(COMB, mid, os.path.join(TMP, f'{f}_n.png'), os.path.join(OUT, f'courier_spawn_{wood}_{f}.png'))

# sheet: iso blocks, original / spruce / birch / region mask
S = 56; c = math.cos(math.radians(30)) * S; s = math.sin(math.radians(30)) * S


def P(x, y, z, ox, oy):
	return (ox + (x - z) * c, oy + (x + z) * s - y * S)


def face(d, im, corner, du, dv, sh, ox, oy):
	for v in range(16):
		for u in range(16):
			r, g, b, a = im.getpixel((u, v))
			if a < 128:
				continue
			pts = [P(*[corner[i] + du[i] * a1 / 16 + dv[i] * b1 / 16 for i in range(3)], ox, oy) for a1, b1 in ((u, v), (u + 1, v), (u + 1, v + 1), (u, v + 1))]
			d.polygon(pts, fill=(int(r * sh), int(g * sh), int(b * sh)))


sets = [('original (Wares, oak)', src), ('spruce', {f: Image.open(os.path.join(OUT, f'courier_spawn_spruce_{f}.png')).convert('RGBA') for f in src}),
	('birch', {f: Image.open(os.path.join(OUT, f'courier_spawn_birch_{f}.png')).convert('RGBA') for f in src}),
	('regions: red plank, blue stripped, gray kept', masks)]
CW = 250
sheet = Image.new('RGBA', (CW * len(sets), 360), (48, 48, 48, 255)); d = ImageDraw.Draw(sheet)
for i, (l, t) in enumerate(sets):
	ox, oy = i * CW + CW // 2, 30 + S
	face(d, t['front'], (0, 1, 1), (1, 0, 0), (0, -1, 0), 0.85, ox, oy)
	face(d, t['side'], (1, 1, 1), (0, 0, -1), (0, -1, 0), 0.65, ox, oy)
	face(d, t['top'], (0, 1, 0), (1, 0, 0), (0, 0, 1), 1.0, ox, oy)
	for j, f in enumerate(('top', 'front', 'side')):
		sheet.alpha_composite(t[f].resize((64, 64), Image.NEAREST), (i * CW + 18 + j * 74, 230))
	d.text((i * CW + 10, 8), l, fill='white')
	d.text((i * CW + 18, 300), 'top      front    side', fill='white')
sheet.save(os.path.join(HERE, 'courier_spawn_wood_swaps.png'))
print('ok')
