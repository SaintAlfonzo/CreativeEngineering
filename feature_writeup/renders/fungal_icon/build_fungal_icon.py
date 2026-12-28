#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Fungal season icon candidates (seasons #4), shown next to the SeasonHUD season icons (9x9).
Sources: vanilla mushrooms and fungi, mycelium top, Farmer's Delight colonies, modded mushrooms and spores, and the
SeasonHUD icons palette-swapped to the mycelium top. Fitting to 9x9 uses textureswapper/scale_tex.py only
(--trim, then --canvas 9 when it fits, else --down 2 on the whole sprite, then --trim). Run from the instance root."""
import glob, io, os, subprocess, tempfile, zipfile
from PIL import Image, ImageDraw

HERE = 'feature_writeup/renders/fungal_icon'
OUT = os.path.join(HERE, 'out')
SCALE, SWAP = 'textureswapper/scale_tex.py', 'textureswapper/palette_swap.py'
TMP = tempfile.mkdtemp()


def J(p):
	return zipfile.ZipFile(glob.glob(p)[0])


V = J('../../libraries/net/minecraft/client/1.19.2/client-1.19.2.jar')
SH = J('mods/seasonhud*.jar')
CD = J('mods/creativedelight-*.jar')
FD = zipfile.ZipFile(io.BytesIO(CD.read([n for n in CD.namelist() if 'jarjar/repackedFarmers' in n][0])))
JARS = {'v': V, 'fd': FD, 'bop': J('mods/BiomesOPlenty*.jar'), 'qk': J('mods/Quark-3*.jar'), 'bot': J('mods/Botania*.jar'),
	'am': J('mods/alexsmobs-*.jar'), 'ad': J('mods/alexsdelight-*.jar'), 'sh': SH}


def get(k, path, name):
	p = os.path.join(TMP, name + '.png')
	Image.open(io.BytesIO(JARS[k].read(path))).convert('RGBA').save(p)
	return p


def run(*a):
	subprocess.run(['python3', '-I', *a], check=True, capture_output=True)


def fit9(src, name):
	t = os.path.join(TMP, name + '_t.png')
	run(SCALE, src, t, '--trim', '--factor', '1')
	w, h = Image.open(t).size
	if max(w, h) > 9:
		d = os.path.join(TMP, name + '_d.png')        # too big: halve the whole sprite, then trim again
		run(SCALE, src, d, '--down', '2')
		t = os.path.join(TMP, name + '_dt.png')
		run(SCALE, d, t, '--trim', '--factor', '1')
	o = os.path.join(OUT, name + '.png')
	run(SCALE, t, o, '--canvas', '9', '--anchor', 'center')
	return o


os.makedirs(OUT, exist_ok=True)
seasons = ['spring', 'summer', 'autumn', 'winter', 'wet', 'dry']
icons = {s: get('sh', f'assets/seasonhud/textures/season/{s}.png', 'season_' + s) for s in seasons}
B = 'assets/minecraft/textures/block/'
cands = [  # name, jar, path, group
	('red_mushroom', 'v', B + 'red_mushroom.png', 'vanilla'),
	('brown_mushroom', 'v', B + 'brown_mushroom.png', 'vanilla'),
	('crimson_fungus', 'v', B + 'crimson_fungus.png', 'vanilla'),
	('warped_fungus', 'v', B + 'warped_fungus.png', 'vanilla'),
	('mushroom_stew', 'v', 'assets/minecraft/textures/item/mushroom_stew.png', 'vanilla'),
	('mycelium_top', 'v', B + 'mycelium_top.png', 'vanilla'),
	('red_colony', 'fd', 'assets/farmersdelight/textures/block/red_mushroom_colony_stage3.png', 'colony'),
	('brown_colony', 'fd', 'assets/farmersdelight/textures/block/brown_mushroom_colony_stage3.png', 'colony'),
	('toadstool', 'bop', 'assets/biomesoplenty/textures/block/toadstool.png', 'modded'),
	('bop_glowshroom', 'bop', 'assets/biomesoplenty/textures/block/glowshroom.png', 'modded'),
	('quark_glow_shroom', 'qk', 'assets/quark/textures/block/glow_shroom.png', 'modded'),
	('botania_purple', 'bot', 'assets/botania/textures/block/purple_mushroom.png', 'modded'),
	('botania_magenta', 'bot', 'assets/botania/textures/block/magenta_mushroom.png', 'modded'),
	('mycelium_seeds', 'bot', 'assets/botania/textures/item/mycelium_seeds.png', 'modded'),
	('mungal_spores', 'am', 'assets/alexsmobs/textures/item/mungal_spores.png', 'modded'),
	('leafcutter_fungus', 'am', 'assets/alexsmobs/textures/block/leafcutter_ant_chamber_fungus.png', 'modded'),
	('raw_bunfungus', 'ad', 'assets/alexsdelight/textures/item/raw_bunfungus.png', 'modded'),
]
cells = []
for n, k, p, g in cands:
	try:
		src = get(k, p, n)
	except KeyError:
		print('missing', n); continue
	cells.append((n, g, fit9(src, n)))
myc = get('v', B + 'mycelium_top.png', 'myc_pal')
for s in seasons:
	o = os.path.join(OUT, f'recolor_{s}.png')
	run(SWAP, icons[s], myc, o)
	cells.append((f'{s} icon -> mycelium', 'recolor', o))

# sheet: the six SeasonHUD icons, then each candidate beside them at 8x
X = 8; C = 9 * X + 14
rows = [('SeasonHUD icons today', [(s, icons[s]) for s in seasons])]
for g in ('vanilla', 'colony', 'modded', 'recolor'):
	rows.append((g, [(n, p) for n, gg, p in cells if gg == g]))
W = max(len(r[1]) for r in rows) * (C + 30) + 140
H = sum(((len(r[1]) - 1) // 9 + 1) * (C + 30) for r in rows) + 20
sheet = Image.new('RGBA', (W, H), (48, 48, 48, 255)); d = ImageDraw.Draw(sheet)
y = 10
for label, items in rows:
	d.text((8, y + 30), label, fill='white')
	for i, (n, p) in enumerate(items):
		x = 140 + (i % 9) * (C + 30); yy = y + (i // 9) * (C + 30)
		sheet.alpha_composite(Image.open(p).convert('RGBA').resize((9 * X, 9 * X), Image.NEAREST), (x, yy))
		d.text((x, yy + 9 * X + 2), n[:16], fill='white')
	y += ((len(items) - 1) // 9 + 1) * (C + 30)
sheet.save(os.path.join(HERE, 'fungal_icon_candidates.png'))
print('ok', len(cells))
