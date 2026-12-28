#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Review sheets for new-blocks #5 (D65): the white asbestos palettes applied to blob-like item shapes.

    python3 tools/asbestos_blob_render.py [--work DIR]

For each shape (coal, charcoal, the dyes, clay, slime, nuggets, raw ore chunks, dusts, Create and Immersive Engineering
items) the original item texture is recolored with each of the 11 white palettes by the owner's
textureswapper/palette_swap.py (default arguments), then laid out one row per shape: original first, then the palettes.
Writes feature_writeup/renders/asbestos_blob_shapes.png (vanilla blobs), _dyes.png and _mods.png. A render for review, not a
texture: item art is copied as the pack stacks it (render_recipe's source order) and recolored only by the owner's tool;
the intermediate files go to --work (default: a temp folder) and nothing is written into an assets folder.
"""
import argparse
import subprocess
import sys
import tempfile
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
import render_recipe as R  # noqa: E402

ROOT = R.ROOT
OUT = ROOT / 'feature_writeup/renders'

PALETTES = [  # (column label, texture id)
	('calcite', 'minecraft:block/calcite'),
	('diorite', 'minecraft:block/diorite'),
	('p.diorite', 'minecraft:block/polished_diorite'),
	('limestone', 'create:block/palettes/stone_types/limestone'),
	('cut lime', 'create:block/palettes/stone_types/cut/limestone_cut'),
	('cut calc', 'create:block/palettes/stone_types/cut/calcite_cut'),
	('dolomite', 'create_dd:block/dolomite'),
	('quartz', 'minecraft:block/quartz_block_side'),
	('q.bricks', 'minecraft:block/quartz_bricks'),
	('bone blk', 'minecraft:block/bone_block_side'),
	('snow', 'minecraft:block/snow'),
]

M = 'minecraft:item/'
DYES = ['white', 'light_gray', 'gray', 'black', 'brown', 'red', 'orange', 'yellow', 'lime', 'green', 'cyan', 'light_blue',
	'blue', 'purple', 'magenta', 'pink']
SHEETS = {
	'asbestos_blob_shapes': [
		('coal', M + 'coal'), ('charcoal', M + 'charcoal'), ('bone meal', M + 'bone_meal'), ('clay ball', M + 'clay_ball'),
		('slimeball', M + 'slime_ball'), ('flint', M + 'flint'), ('iron nugget', M + 'iron_nugget'),
		('gold nugget', M + 'gold_nugget'), ('raw iron', M + 'raw_iron'), ('raw copper', M + 'raw_copper'),
		('raw gold', M + 'raw_gold'), ('lapis', M + 'lapis_lazuli'), ('netherite scrap', M + 'netherite_scrap'),
		('brick', M + 'brick'), ('nether brick', M + 'nether_brick'), ('quartz', M + 'quartz'),
		('amethyst shard', M + 'amethyst_shard'), ('glowstone dust', M + 'glowstone_dust'),
		('gunpowder', M + 'gunpowder'), ('sugar', M + 'sugar'), ('redstone', M + 'redstone'),
		('blaze powder', M + 'blaze_powder'), ('snowball', M + 'snowball'),
	],
	'asbestos_blob_shapes_dyes': [(d.replace('_', ' ') + ' dye', M + d + '_dye') for d in DYES],
	'asbestos_blob_shapes_mods': [
		('CR zinc nugget', 'create:item/zinc_nugget'), ('CR raw zinc', 'create:item/raw_zinc'),
		('CR crushed iron', 'create:item/crushed_raw_iron'), ('CR crushed zinc', 'create:item/crushed_raw_zinc'),
		('CR crushed gold', 'create:item/crushed_raw_gold'), ('CR obsidian dust', 'create:item/powdered_obsidian'),
		('CR cinder flour', 'create:item/cinder_flour'), ('CR wheat flour', 'create:item/wheat_flour'),
		('IE coal coke', 'immersiveengineering:item/material_coal_coke'),
		('IE coke dust', 'immersiveengineering:item/material_dust_coke'),
		('IE iron dust', 'immersiveengineering:item/metal_dust_iron'),
		('IE lead nugget', 'immersiveengineering:item/metal_nugget_lead'),
	],
}


def swap(src, pal, out):
	subprocess.run([sys.executable, str(ROOT / 'textureswapper/palette_swap.py'), str(src), str(pal), str(out)], check=True,
		stdout=subprocess.DEVNULL)


def text(im, s, x, y, col=(215, 215, 215)):
	R.draw_text(im, s, x, y, col)


def sheet(name, rows, work, ppx=3):
	cell, art, lab, head = 64, 16 * ppx, 110, 30
	cols = ['original'] + [p[0] for p in PALETTES]
	pals = {}
	for label, tid in PALETTES:
		pf = work / ('pal_' + tid.replace(':', '_').replace('/', '_') + '.png')
		R.texture(tid).save(pf)
		pals[label] = pf
	im = Image.new('RGBA', (lab + len(cols) * cell, head + len(rows) * cell), (40, 40, 44, 255))
	text(im, 'asbestos white palettes on blob item shapes (review only)', 4, 3)
	for i, c in enumerate(cols):
		text(im, c, lab + i * cell + 2, 14 + (i % 2) * 8)
	for r, (label, tid) in enumerate(rows):
		y = head + r * cell
		text(im, label, 4, y + art // 2 - 3)
		src = work / ('src_' + tid.replace(':', '_').replace('/', '_') + '.png')
		R.texture(tid).save(src)
		tiles = [Image.open(src).convert('RGBA')]
		for plabel, _ in PALETTES:
			o = work / (src.stem[4:] + '__' + plabel.replace('.', '').replace(' ', '_') + '.png')
			swap(src, pals[plabel], o)
			tiles.append(Image.open(o).convert('RGBA'))
		for i, t in enumerate(tiles):
			x = lab + i * cell
			bg = Image.new('RGBA', (art, art), (118, 118, 124, 255))
			bg.alpha_composite(t.resize((art, art), Image.NEAREST))
			im.alpha_composite(bg, (x, y))
	OUT.mkdir(parents=True, exist_ok=True)
	p = OUT / (name + '.png')
	im.save(p)
	print(p.relative_to(ROOT))


def main():
	ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
	ap.add_argument('--work', default=None)
	a = ap.parse_args()
	work = Path(a.work) if a.work else Path(tempfile.mkdtemp(prefix='asbestos_blob_'))
	work.mkdir(parents=True, exist_ok=True)
	for name, rows in SHEETS.items():
		sheet(name, rows, work)


if __name__ == '__main__':
	main()
