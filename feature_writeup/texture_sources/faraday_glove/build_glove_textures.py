#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Builds the two Faraday Glove item textures and the shared worn-model texture. Run from the instance root:
python3 feature_writeup/texture_sources/faraday_glove/build_glove_textures.py
  original = Alex's Mobs falconry_glove.png palette swapped with the IE Faraday feet palette, no manual tuning
  feet     = the owner's hand-edited glove (owner_edit.png) palette swapped with the same palette, then the feet's
             outline shades copied onto the outline (top and left edges #2d2d2d; right and bottom edges alternate
             #191919 and #212121 per row or column)
Steps and sources: feature_writeup/texture_sources/faraday_glove.md. Needs Pillow."""
import glob, os, subprocess, tempfile, zipfile
from PIL import Image

OUT = 'development/creativeEquipment/src/main/resources/assets/creativeequipment/textures/item'
HERE = os.path.dirname(os.path.abspath(__file__))
tmp = tempfile.mkdtemp()


def extract(prefix, path, name):
    p = os.path.join(tmp, name)
    open(p, 'wb').write(zipfile.ZipFile(sorted(glob.glob(f'mods/{prefix}*.jar'))[0]).read(path))
    return p


def swap(src, pal, out):
    subprocess.run(['python3', '-I', 'textureswapper/palette_swap.py', src, pal, out], check=True, capture_output=True)


feet_pal = extract('ImmersiveEngineering', 'assets/immersiveengineering/textures/item/armor_faraday_feet.png', 'feet.png')
falcon = extract('alexsmobs', 'assets/alexsmobs/textures/item/falconry_glove.png', 'falcon.png')
swap(falcon, feet_pal, f'{OUT}/faraday_glove_original.png')

swapped = os.path.join(tmp, 'edit_feet.png')
swap(os.path.join(HERE, 'owner_edit.png'), feet_pal, swapped)
im = Image.open(swapped).convert('RGBA'); px = im.load(); out = im.copy(); o = out.load(); w, h = im.size
M, D, N = (0x2d, 0x2d, 0x2d, 255), (0x19, 0x19, 0x19, 255), (0x21, 0x21, 0x21, 255)
T = lambda x, y: x < 0 or y < 0 or x >= w or y >= h or px[x, y][3] == 0
for y in range(h):
    for x in range(w):
        if px[x, y][3] != 255:
            continue
        r, b, l, t = T(x + 1, y), T(x, y + 1), T(x - 1, y), T(x, y - 1)
        if not (r or b or l or t):
            continue
        o[x, y] = (D if y % 2 == 0 else N) if r else (D if x % 2 == 0 else N) if b else M
out.save(f'{OUT}/faraday_glove_feet.png')

# worn model texture: Alex's Mobs falconry_glove_model.png (32x32 UV layout of the 5x5x6 hand cuboid) recolored with
# the ORIGINAL glove texture as the palette (default rank mode); used for both glove variants, whatever the switch says
model = extract('alexsmobs', 'assets/alexsmobs/textures/item/falconry_glove_model.png', 'model.png')
swap(model, f'{OUT}/faraday_glove_original.png', f'{OUT}/faraday_glove_model.png')
print('wrote faraday_glove_original.png, faraday_glove_feet.png, faraday_glove_model.png')
