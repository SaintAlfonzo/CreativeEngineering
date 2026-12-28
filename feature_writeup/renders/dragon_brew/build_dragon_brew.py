#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Dragon Brew candidates (mod-integration #107, B-2): Brewin' and Chewin' tankard brews palette-swapped to the vanilla
dragon's breath bottle (owner, 2026-12-10). Drink only: pixels that differ from the empty tankard are swapped, the
tankard is kept. Palette: the bottle without every empty glass bottle color (glass, outline, stopper); one row per
palette_swap option set (owner, 2026-12-10). textureswapper/palette_swap.py and combine_tex.py only."""
import io, os, subprocess, tempfile, zipfile
from PIL import Image, ImageDraw

HERE = 'feature_writeup/renders/dragon_brew'
OUT = os.path.join(HERE, 'out')
SWAP, COMB = 'textureswapper/palette_swap.py', 'textureswapper/combine_tex.py'
BC = 'development/creativeBrewing/members/brewin/src/main/resources/assets/brewinandchewin/textures/item/'
TMP = tempfile.mkdtemp()
V = zipfile.ZipFile('../../libraries/net/minecraft/client/1.19.2/client-1.19.2.jar')
pal = os.path.join(TMP, 'dragon_breath.png')
open(pal, 'wb').write(V.read('assets/minecraft/textures/item/dragon_breath.png'))
# palette: the dragon's breath bottle without every color of the empty glass bottle (glass, outline and stopper), so
# only the potion's pinks feed the swap, as the owner picked
gb = Image.open(io.BytesIO(V.read('assets/minecraft/textures/item/glass_bottle.png'))).convert('RGBA')
BOTTLE = sorted({'#%02x%02x%02x' % q[:3] for q in gb.getdata() if q[3] == 255})
EX = ['--palette-exclude', ','.join(BOTTLE), '--palette-tol', '0']
VARIANTS = [  # key, label, extra palette_swap options
	('rank', 'rank (default)', []),
	('interp', '--interpolate', ['--interpolate']),
	('even', '--even', ['--even']),
	('ramp', '--mode ramp', ['--mode', 'ramp']),
	('lab', 'interp always, lab', ['--interp', 'always', '--interp-space', 'lab']),
	('purple', '--hue-shift -25', ['--hue-shift', '-25']),
	('dark', '--val-shift -0.15', ['--val-shift', '-0.15']),
	('preserve', '--preserve 0.25', ['--preserve', '0.25']),
]
BASES = ['beer', 'mead', 'rice_wine', 'kombucha', 'glittering_grenadine', 'red_rum', 'saccharine_rum', 'dread_nog']


def run(*a):
	subprocess.run(['python3', '-I', *a], check=True, capture_output=True)


os.makedirs(OUT, exist_ok=True)
empty = Image.open(BC + 'tankard.png').convert('RGBA')
rows = []
for b in BASES:
	src = BC + b + '.png'
	im = Image.open(src).convert('RGBA')
	drink, keep = Image.new('RGBA', im.size, (0, 0, 0, 0)), Image.new('RGBA', im.size, (0, 0, 0, 0))
	for y in range(im.size[1]):
		for x in range(im.size[0]):
			q = im.getpixel((x, y))
			(keep if q == empty.getpixel((x, y)) else drink).putpixel((x, y), q)
	dp, kp = os.path.join(TMP, f'{b}_drink.png'), os.path.join(TMP, f'{b}_keep.png')
	drink.save(dp); keep.save(kp)
	outs = [src]
	for v, _, opt in VARIANTS:
		ds = os.path.join(TMP, f'{b}_{v}_sw.png')
		run(SWAP, dp, pal, ds, *EX, *opt)
		o = os.path.join(OUT, f'dragon_brew_{b}_{v}.png')
		run(COMB, kp, ds, o)
		outs.append(o)
	rows.append((b, *outs))
X = 6; C = 16 * X; LW = 160
labels = ['original'] + [l for _, l, _ in VARIANTS]
sheet = Image.new('RGBA', (len(rows) * (C + 16) + LW, len(labels) * (C + 12) + 70), (48, 48, 48, 255)); d = ImageDraw.Draw(sheet)
d.text((8, 8), "Dragon Brew: drink only, palette = dragon's breath minus every empty glass bottle color", fill='white')
for j, l in enumerate(labels):
	d.text((8, 30 + j * (C + 12) + C // 2), l, fill='white')
for i, r in enumerate(rows):
	x = LW + i * (C + 16)
	d.text((x, 30 + len(labels) * (C + 12)), r[0][:18], fill='white')
	for j, p in enumerate(r[1:]):
		sheet.alpha_composite(Image.open(p).convert('RGBA').resize((C, C), Image.NEAREST), (x, 30 + j * (C + 12)))
sheet.save(os.path.join(HERE, 'dragon_brew_candidates.png'))
print('ok')
