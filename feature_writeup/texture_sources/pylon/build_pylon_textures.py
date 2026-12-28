#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Rebuilds the pylon side and top textures (LV copper, MV electrum, HV steel) from their source jars and the
owner's texture tools. Run from the instance root: python3 feature_writeup/texture_sources/pylon/build_pylon_textures.py
Steps and sources: feature_writeup/texture_sources/pylon_textures.md. Needs Pillow."""
import glob, io, os, subprocess, tempfile, zipfile
from PIL import Image

OUT = 'development/creativeEngineering/src/main/resources/assets/creativeengineering/textures/block/pylon'
SWAP = 'textureswapper/palette_swap.py'
COMB = 'textureswapper/combine_tex.py'
PACK = 'resourcepacks/Updated_Engineering_v1.7.zip'
TMP = tempfile.mkdtemp()


def jar(prefix):
	return zipfile.ZipFile(sorted(glob.glob(f'mods/{prefix}*.jar'))[0])


def get(z, path, name):
	p = os.path.join(TMP, name)
	open(p, 'wb').write(z.read(path))
	return p


def colors(p):
	im = Image.open(p).convert('RGBA')
	return {'#%02x%02x%02x' % q[:3] for q in im.getdata() if q[3] == 255}


def run(*a):
	subprocess.run(['python3', '-I', *a], check=True, capture_output=True)


def swap(src, pal, out, exclude=None):
	a = [SWAP, src, pal, out]
	if exclude:
		a += ['--palette-exclude', ','.join(sorted(exclude)), '--palette-tol', '0']
	run(*a)


IE, AP, QK, DD = jar('ImmersiveEngineering'), jar('Architects-Palette'), jar('Quark-3'), jar('Create-DnDesire')
PK = zipfile.ZipFile(PACK)
I = 'assets/immersiveengineering/textures/'
METALS = [('lv', 'copper', PK), ('mv', 'electrum', PK), ('hv', 'steel', IE)]
coil = {(t, m): get(z, I + f'item/wirecoil_{m}.png', f'coil_{t}_{z is IE}.png') for t, m, z in METALS}
# the spool colors are the ones every coil of one source shares
spool_pack = set.intersection(*[colors(get(PK, I + f'item/wirecoil_{m}.png', f'pk_{m}.png')) for m in ('copper', 'electrum', 'steel')])
spool_ie = set.intersection(*[colors(get(IE, I + f'item/wirecoil_{m}.png', f'ie_{m}.png')) for m in ('copper', 'electrum', 'steel')])

# 1. rubber recolor of the mud pillar top (Quark) with the D&D rubber item
rubber = get(DD, 'assets/create_dd/textures/item/rubber.png', 'rubber.png')
mud_top = get(QK, 'assets/quark/textures/block/mud_pillar_top.png', 'mud_top.png')
mud_rub = os.path.join(TMP, 'mud_rub.png')
run(SWAP, mud_top, rubber, mud_rub)
mud = Image.open(mud_rub).convert('RGBA')

# 2. side: nether brass pillar, border = the mud strip (3 px, rows 4 to 11 repeated every 8 rows, mirrored right)
base = Image.open(get(AP, 'assets/architects_palette/textures/block/nether_brass_pillar.png', 'side.png')).convert('RGBA')
ov = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
vis = base.copy()
for y in range(16):
	for x in range(16):
		if x < 3 or x >= 13:
			ov.putpixel((x, y), mud.getpixel((x if x < 3 else 15 - x, 4 + (y % 8))))
			vis.putpixel((x, y), (0, 0, 0, 0))      # the metal swap is limited to the part that stays visible
ov_p, vis_p = os.path.join(TMP, 'side_ov.png'), os.path.join(TMP, 'side_vis.png')
ov.save(ov_p); vis.save(vis_p)

# 3. top: IE coil_mv_top, 3 px mud ring, center 6x6 from the IE LV capacitor face with its outer ring turned brown
top_base = Image.open(get(IE, I + 'block/metal_decoration/coil_mv_top.png', 'top.png')).convert('RGBA')
cap = Image.open(get(IE, I + 'block/metal_device/capacitor_lv_down_in.png', 'cap.png')).convert('RGBA')
c6 = cap.copy()
for y in range(5, 11):
	for x in range(5, 11):
		if x in (5, 10) or y in (5, 10):
			c6.putpixel((x, y), cap.getpixel((4 if x == 5 else 11 if x == 10 else x, 4 if y == 5 else 11 if y == 10 else y)))
ring = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
for y in range(16):
	for x in range(16):
		if min(x, y, 15 - x, 15 - y) < 3:
			ring.putpixel((x, y), mud.getpixel((x, y)))
ring_p = os.path.join(TMP, 'ring.png'); ring.save(ring_p)
tvis = top_base.copy()
for y in range(5, 11):
	for x in range(5, 11):
		tvis.putpixel((x, y), (0, 0, 0, 0))
tvis_p = os.path.join(TMP, 'top_vis.png'); tvis.save(tvis_p)

os.makedirs(OUT, exist_ok=True)
for t, m, z in METALS:
	ex = spool_ie if z is IE else spool_pack
	sw = os.path.join(TMP, f'side_sw_{t}.png')
	swap(vis_p, coil[(t, m)], sw, ex)
	run(COMB, sw, ov_p, f'{OUT}/pylon_{t}_side.png')
	tsw = os.path.join(TMP, f'top_sw_{t}.png')
	swap(tvis_p, coil[(t, m)], tsw, ex)
	im = Image.open(tsw).convert('RGBA')
	for y in range(5, 11):
		for x in range(5, 11):
			im.putpixel((x, y), c6.getpixel((x, y)))
	im.save(tsw)
	run(COMB, tsw, ring_p, f'{OUT}/pylon_{t}_top.png')
# 4. rubber-covered face (R68): the LV side swapped to the rubber palette, then the same 3 px border as the metal
# sides laid back over it, so the border is not darkened by the swap
rsw = os.path.join(TMP, 'side_sw_rubber.png')
run(SWAP, f'{OUT}/pylon_lv_side.png', rubber, rsw)
run(COMB, rsw, ov_p, f'{OUT}/pylon_rubber_side.png')
print('wrote', sorted(os.listdir(OUT)))
